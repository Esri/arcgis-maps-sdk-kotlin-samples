/* Copyright 2026 Esri
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package com.esri.arcgismaps.sample.sampleslib.download

import android.content.Context
import com.arcgismaps.ArcGISEnvironment
import com.arcgismaps.httpcore.FileDownloadTask
import com.arcgismaps.mapping.PortalItem
import com.arcgismaps.portal.Portal
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.apache.commons.io.FileUtils
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.zip.ZipFile
import kotlin.coroutines.coroutineContext
import kotlin.math.roundToInt

internal data class DownloadProgress(
    val progress: Int?,
    val itemIndex: Int,
    val itemCount: Int
)

/**
 * Coordinates sample-data downloads shared by the sample viewer and downloader screen.
 *
 * Downloads run in an application-scoped coroutine scope and are serialized.
 * Requests for a sample that is already downloading reuse its existing job.
 *
 * Data is downloaded and extracted into a staging directory before publication.
 * A completion manifest records the required item IDs and published file paths.
 * File sizes are not validated because samples may legitimately modify the data.
 *
 * Downloads continue when a screen is closed, but do not survive process death.
 */
class SampleDownloadManager private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val queue = Semaphore(1)
    private val completionMutex = Mutex()
    private val lock = Any()
    private val jobs = mutableMapOf<String, Deferred<Unit>>()
    private var completionChecker: (String, List<String>, File) -> Boolean = ::isComplete
    private var activeSampleId: String? = null
    private var downLoadTask: FileDownloadTask? = null

    private val _statuses = MutableStateFlow<Map<String, DownloadUiState>>(emptyMap())
    val statuses: StateFlow<Map<String, DownloadUiState>> = _statuses.asStateFlow()
    private val _queueStatuses = MutableStateFlow<Map<String, DownloadUiState>>(emptyMap())
    val queueStatuses: StateFlow<Map<String, DownloadUiState>> = _queueStatuses.asStateFlow()

    fun requestDownload(sampleId: String, sampleName: String, itemIds: List<String>): Deferred<Unit> {
        require(itemIds.isNotEmpty()) { "A sample download requires at least one item ID." }

        synchronized(lock) {
            jobs[sampleId]?.takeIf { !it.isCompleted }?.let { return it }

            if (jobs.values.none { it.isActive }) {
                _queueStatuses.value = emptyMap()
            }
            _queueStatuses.update { it + (sampleId to DownloadUiState.Queued) }
            updateDownloadStatus(sampleId, DownloadUiState.Queued)
            val job = scope.async(start = CoroutineStart.LAZY) {
                val currentJob = currentCoroutineContext()[Job]
                try {
                    queue.withPermit {
                        val alreadyComplete = completionMutex.withLock {
                            val complete = isComplete(sampleId, itemIds, destinationFor(sampleName))
                            if (complete) {
                                updateDownloadStatus(sampleId, DownloadUiState.Downloaded)
                            } else {
                                clearCompletion(sampleId)
                            }
                            complete
                        }
                        if (alreadyComplete) return@withPermit

                        synchronized(lock) { activeSampleId = sampleId }
                        try {
                            download(
                                itemIds = itemIds,
                                destinationFolder = destinationFor(sampleName),
                                onProgress = { progress ->
                                    updateDownloadStatus(
                                        sampleId,
                                        DownloadUiState.Downloading(
                                            progress = progress.progress,
                                            itemIndex = progress.itemIndex,
                                            itemCount = progress.itemCount
                                        )
                                    )
                                },
                                publish = { stagingFolder ->
                                    completionMutex.withLock {
                                        currentCoroutineContext().ensureActive()
                                        replaceDestination(stagingFolder, destinationFor(sampleName))
                                        saveCompletion(sampleId, itemIds, destinationFor(sampleName))
                                        updateDownloadStatus(sampleId, DownloadUiState.Downloaded)
                                    }
                                }
                            )
                        } finally {
                            synchronized(lock) { activeSampleId = null }
                        }
                    }
                } catch (cancellation: CancellationException) {
                    synchronized(lock) {
                        if (jobs[sampleId] === currentJob && _statuses.value[sampleId] != DownloadUiState.Downloaded) {
                            updateDownloadStatus(sampleId, DownloadUiState.NotDownloaded)
                        }
                    }
                    throw cancellation
                } catch (exception: Exception) {
                    synchronized(lock) {
                        if (jobs[sampleId] === currentJob) {
                            updateDownloadStatus(
                                sampleId,
                                DownloadUiState.Failed(
                                    exception.message ?: "Unable to download sample data."
                                )
                            )
                        }
                    }
                    throw exception
                }
            }
            jobs[sampleId] = job
            job.invokeOnCompletion { cause ->
                synchronized(lock) {
                    if (jobs[sampleId] === job) {
                        if (cause is CancellationException && _statuses.value[sampleId] != DownloadUiState.Downloaded) {
                            updateDownloadStatus(sampleId, DownloadUiState.NotDownloaded)
                        }
                        jobs.remove(sampleId)
                    }
                }
            }
            job.start()
            return job
        }
    }

    private fun updateDownloadStatus(sampleId: String, status: DownloadUiState) {
        _statuses.update { it + (sampleId to status) }
        _queueStatuses.update { it + (sampleId to status) }
    }

    suspend fun refreshStatus(sampleId: String, sampleName: String, itemIds: List<String>) {
        val state = _statuses.value[sampleId]
        if (state is DownloadUiState.Downloading || state == DownloadUiState.Queued) return

        withContext(Dispatchers.IO) {
            completionMutex.withLock {
                val complete = completionChecker(sampleId, itemIds, destinationFor(sampleName))
                synchronized(lock) {
                    if (jobs[sampleId] != null) return@withLock
                    val latestState = _statuses.value[sampleId]
                    if (latestState == DownloadUiState.Queued || latestState is DownloadUiState.Downloading) return@withLock
                    _statuses.update {
                        it + (sampleId to if (complete) DownloadUiState.Downloaded else DownloadUiState.NotDownloaded)
                    }
                }
            }
        }
    }

    suspend fun cancelDownload(sampleId: String) {
        cancelDownloads(listOf(sampleId))
    }

    suspend fun cancelDownloads(sampleIds: Collection<String>) {
        val selectedIds = sampleIds.toSet()
        if (selectedIds.isEmpty()) return

        val activeJobs = synchronized(lock) {
            if (activeSampleId in selectedIds) downLoadTask?.cancel()
            selectedIds.mapNotNull { sampleId -> jobs[sampleId]?.takeIf { it.isActive } }
        }
        activeJobs.forEach { it.cancel() }
        activeJobs.forEach { it.join() }
    }

    suspend fun deleteDownloadedData(sampleId: String, sampleName: String) {
        queue.withPermit {
            withContext(Dispatchers.IO) {
                completionMutex.withLock {
                    synchronized(lock) {
                        check(jobs[sampleId] == null) {
                            "Cannot delete sample data while its download is active."
                        }
                        if (_statuses.value[sampleId] != DownloadUiState.Downloaded) return@withLock
                    }
                    clearCompletion(sampleId)
                    FileUtils.deleteDirectory(destinationFor(sampleName))
                    FileUtils.deleteDirectory(
                        File(destinationFor(sampleName).parentFile, "${sampleName}.partial")
                    )
                    synchronized(lock) {
                        if (jobs[sampleId] == null) {
                            _statuses.update { it + (sampleId to DownloadUiState.NotDownloaded) }
                        }
                    }
                }
            }
        }
    }

    private fun destinationFor(sampleName: String) =
        File(appContext.getExternalFilesDir(null), sampleName)

    private suspend fun download(
        itemIds: List<String>,
        destinationFolder: File,
        onProgress: (DownloadProgress) -> Unit,
        publish: suspend (File) -> Unit
    ) {
        val stagingFolder = File(destinationFolder.parentFile, "${destinationFolder.name}.partial")
        if (stagingFolder.exists()) {
            FileUtils.deleteDirectory(stagingFolder)
        }
        stagingFolder.mkdirs()

        try {
            itemIds.forEachIndexed { index, provisionUrl ->
                coroutineContext.ensureActive()
                downloadPortalItem(
                    itemId = provisionUrl,
                    destinationFolder = stagingFolder,
                    itemIndex = index,
                    itemCount = itemIds.size,
                    onProgress = onProgress
                )
            }
            publish(stagingFolder)
        } catch (exception: Exception) {
            FileUtils.deleteDirectory(stagingFolder)
            throw exception
        }
    }

    private suspend fun downloadPortalItem(
        itemId: String,
        destinationFolder: File,
        itemIndex: Int,
        itemCount: Int,
        onProgress: (DownloadProgress) -> Unit
    ) {
        val portalItem = PortalItem(
            portal = Portal.arcGISOnline(Portal.Connection.Anonymous),
            itemId = itemId
        )
        portalItem.load().getOrThrow()
        coroutineContext.ensureActive()
        val destinationFile = File(destinationFolder, portalItem.name)
        val downloadUrl =
            "${portalItem.portal.url}/sharing/rest/content/items/${portalItem.itemId}/data"

        val task = ArcGISEnvironment.arcGISHttpClient.downloadWithTask(
            url = downloadUrl,
            destinationFile = destinationFile
        )
        synchronized(lock) { downLoadTask = task }
        try {
            coroutineContext.ensureActive()
            val progressJob = CoroutineScope(coroutineContext).launch(Dispatchers.Main) {
                task.progress.collect { info ->
                    val overallProgress = if (info.totalBytes == null || info.totalBytes == 0L) {
                        null
                    } else {
                        val currentItemProgress = info.bytesRead.toDouble() / info.totalBytes!!.toDouble()
                        (((itemIndex + currentItemProgress) / itemCount) * 100.0).roundToInt()
                    }

                    onProgress(
                        DownloadProgress(
                            progress = overallProgress,
                            itemIndex = itemIndex,
                            itemCount = itemCount
                        )
                    )
                }
            }

            try {
                task.start()
                task.result().getOrThrow()
            } finally {
                progressJob.cancelAndJoin()
            }
        } finally {
            synchronized(lock) {
                if (downLoadTask === task) downLoadTask = null
            }
        }

        if (portalItem.name.endsWith(".zip", ignoreCase = true)) {
            unzip(destinationFile, destinationFolder)
            FileUtils.delete(destinationFile)
        }
    }

    private fun unzip(zipFile: File, destinationFolder: File) {
        val destinationPath = destinationFolder.canonicalFile.toPath()
        ZipFile(zipFile).use { zip ->
            zip.entries().asSequence().forEach { entry ->
                val outputFile = File(destinationFolder, entry.name).canonicalFile
                require(outputFile.toPath().startsWith(destinationPath)) {
                    "Invalid ZIP entry: ${entry.name}"
                }
                // Skip the duplicate named file to avoid exception
                if (outputFile.canonicalFile == zipFile.canonicalFile) {
                    return@forEach
                }
                if (entry.isDirectory) {
                    outputFile.mkdirs()
                } else {
                    outputFile.parentFile?.mkdirs()
                    zip.getInputStream(entry).use { input ->
                        FileOutputStream(outputFile).use { output -> input.copyTo(output) }
                    }
                }
            }
        }
    }

    private fun replaceDestination(stagingFolder: File, destinationFolder: File) {
        if (destinationFolder.exists()) {
            FileUtils.deleteDirectory(destinationFolder)
        }
        if (!stagingFolder.renameTo(destinationFolder)) {
            FileUtils.copyDirectory(stagingFolder, destinationFolder)
            FileUtils.deleteDirectory(stagingFolder)
        }
    }


    // Save the downloaded data info into manifest for future reference
    private fun saveCompletion(sampleId: String, itemIds: List<String>, destination: File) {
        val root = destination.canonicalFile
        val files = JSONArray()
        destination.walkTopDown().filter(File::isFile).forEach { file ->
            val canonicalFile = file.canonicalFile
            require(canonicalFile.toPath().startsWith(root.toPath())) {
                "Downloaded file escaped the sample data directory."
            }
            files.put(
                JSONObject()
                    .put("path", file.relativeTo(destination).invariantSeparatorsPath)
            )
        }
        require(files.length() > 0) { "The download completed without producing any files." }
        val record = JSONObject()
            .put("itemIds", JSONArray(itemIds))
            .put("files", files)
        val manifest = manifestFile(sampleId)
        manifest.parentFile?.mkdirs()
        val temporaryManifest = File(manifest.parentFile, "${manifest.name}.tmp")
        FileOutputStream(temporaryManifest).use { output ->
            output.write(record.toString().toByteArray(Charsets.UTF_8))
            output.fd.sync()
        }
        if (manifest.exists()) check(manifest.delete()) { "Unable to replace sample download manifest." }
        check(temporaryManifest.renameTo(manifest)) { "Unable to publish sample download manifest." }
    }

    /*
        Check if one sample already have downloaded data
        1. check if the itemId matches the recorded id in manifest
        2. check if the downloaded file is in designated place
     */
    private fun isComplete(sampleId: String, itemIds: List<String>, destination: File): Boolean {
        return try {
            val manifest = manifestFile(sampleId)
            if (!manifest.isFile) return false
            val record = JSONObject(manifest.readText())
            val manifestIds = record.getJSONArray("itemIds").let { array ->
                List(array.length()) { index -> array.getString(index) }
            }
            if (manifestIds != itemIds) return false

            val root = destination.canonicalFile
            val files = record.getJSONArray("files")
            files.length() > 0 && (0 until files.length()).all { index ->
                val fileRecord = files.getJSONObject(index)
                val file = File(root, fileRecord.getString("path")).canonicalFile
                file.toPath().startsWith(root.toPath()) &&
                    file.isFile
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun clearCompletion(sampleId: String) {
        manifestFile(sampleId).delete()
    }

    private fun manifestFile(sampleId: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(sampleId.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(byte) }
        return File(File(appContext.filesDir, MANIFEST_DIRECTORY), "$digest.json")
    }

    companion object {
        private const val MANIFEST_DIRECTORY = "sample_download_manifests"

        @Volatile
        private var instance: SampleDownloadManager? = null

        fun getInstance(context: Context): SampleDownloadManager =
            instance ?: synchronized(this) {
                instance ?: SampleDownloadManager(context.applicationContext).also { instance = it }
            }
    }
}