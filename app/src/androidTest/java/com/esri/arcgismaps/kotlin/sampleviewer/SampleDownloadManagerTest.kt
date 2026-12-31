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
package com.esri.arcgismaps.kotlin.sampleviewer

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import com.arcgismaps.ArcGISEnvironment
import com.arcgismaps.httpcore.ArcGISHttpClient
import com.arcgismaps.httpcore.FileDownloadTask
import com.arcgismaps.httpcore.authentication.NetworkCredentialStore.Companion
import com.arcgismaps.httpcore.authentication.NetworkCredentialStore.Companion.createWithPersistence
import com.arcgismaps.mapping.PortalItem
import com.arcgismaps.portal.Portal
import com.esri.arcgismaps.sample.sampleslib.download.DownloadUiState
import com.esri.arcgismaps.sample.sampleslib.download.SampleDataDownloadManager
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkConstructor
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.apache.commons.io.FileUtils
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.milliseconds

/**
 * Tests sample download completion, refresh/deletion synchronization, and cancellation/retry behavior.
 * Queue tests use controlled SDK mocks while exercising the real manager's queue and status updates.
 */
class SampleDownloadManagerTest {
    private lateinit var context: Context
    private lateinit var manager: SampleDataDownloadManager
    private lateinit var sampleId: String
    private lateinit var sampleName: String
    private lateinit var destination: File
    private lateinit var manifest: File
    private val itemIds = listOf("test-item")

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        manager = SampleDataDownloadManager.getInstance(context)
        sampleId = "download-test-${UUID.randomUUID()}"
        sampleName = sampleId
        destination = File(requireNotNull(context.getExternalFilesDir(null)), sampleName)
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(sampleId.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(byte) }
        manifest = File(context.filesDir, "sample_download_metadata/$digest.json")
    }

    @After
    fun tearDown() {
        destination.deleteRecursively()
        manifest.delete()
    }

    /**
     * Given downloaded sample data file
     * When the content was altered
     * Then the status of sample data stays the same
     * @since 300.2.0
     */
    @Test
    fun editedFileStillCountsAsDownloaded() = runBlocking {
        writeCompletedDownload()
        File(destination, "data.bin").appendText(" edited data")

        manager.refreshStatus(sampleId, sampleName, itemIds)

        assertEquals(DownloadUiState.Downloaded, manager.statuses.value[sampleId])
    }

    /**
     * Given sample data is downloaded
     * When delete action happens before the next refresh completes
     * Then the status remains correct
     * @since 300.2.0
     */
    @Test
    fun staleRefreshCannotOverwriteDeletion() = runBlocking(Dispatchers.IO) {
        // write complete data and check completion
        writeCompletedDownload()
        manager.refreshStatus(sampleId, sampleName, itemIds)
        assertEquals(DownloadUiState.Downloaded, manager.statuses.value[sampleId])


        // completionChecker from downloadManager
        val checkerField = SampleDataDownloadManager::class.java.getDeclaredField("completionChecker")
        checkerField.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val originalChecker = checkerField.get(manager) as (String, List<String>, File) -> Boolean

        // Create two synchronization signals to time the refreshing process
        // Signal the completion of refresh
        val checked = CountDownLatch(1)
        // Signal the refresh to resume
        val resumeRefresh = CountDownLatch(1)

        // Custom status checker
        val pausingChecker: (String, List<String>, File) -> Boolean = { id, ids, directory ->
            // Get the result from real checker in downLoadManager
            val result = originalChecker(id, ids, directory)
            if (id == sampleId) {
                // Signal the check is completed
                checked.countDown()
                // Wait for signal before post the result
                check(resumeRefresh.await(5, TimeUnit.SECONDS))
            }
            result
        }

        // Replace the check to custom pausingChecker
        checkerField.set(manager, pausingChecker)

        try {
            val refresh = async { manager.refreshStatus(sampleId, sampleName, itemIds) }
            // Wait for the checked Signal before deletion
            check(checked.await(5, TimeUnit.SECONDS))

            // Start deletion while pausingChecker is waiting for resume signal
            val deletion = async(start = CoroutineStart.UNDISPATCHED) {
                manager.deleteDownloadedData(sampleId, sampleName)
            }

            // Signal resumeRefresh to return
            resumeRefresh.countDown()

            // wait for both refresh and deletion to complete
            withTimeout(5_000.milliseconds) {
                refresh.await()
                deletion.await()
            }
            // Assert the file status is correct
            assertEquals(DownloadUiState.NotDownloaded, manager.statuses.value[sampleId])
            assertFalse(destination.exists())
        } finally {
            resumeRefresh.countDown()
            checkerField.set(manager, originalChecker)
        }
    }

    /**
     * Given a refresh that has checked incomplete data,
     * When a download is requested before the refresh finishes,
     * Then the stale refresh does not overwrite the download status.
     * @since 300.2.0
     */
    @Test
    fun staleRefreshCannotOverwriteDownloads() = runBlocking(Dispatchers.IO) {
        val checkerField = SampleDataDownloadManager::class.java.getDeclaredField("completionChecker")
        checkerField.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val originalChecker = checkerField.get(manager) as (String, List<String>, File) -> Boolean
        val checked = CountDownLatch(1)
        val resumeRefresh = CountDownLatch(1)
        val pausingChecker: (String, List<String>, File) -> Boolean = { id, ids, directory ->
            val result = originalChecker(id, ids, directory)
            if (id == sampleId) {
                check(!result) { "Expected incomplete data before starting the download." }
                checked.countDown()
                check(resumeRefresh.await(5, TimeUnit.SECONDS))
            }
            result
        }
        checkerField.set(manager, pausingChecker)

        try {
            val downloads = InitMockDownloads(itemIds.single())
            val refresh = async {
                manager.refreshStatus(sampleId, sampleName, itemIds)
            }
            check(checked.await(5, TimeUnit.SECONDS))

            val download = manager.requestDownload(sampleId, sampleName, itemIds)
            //Make sure the download start by check the status is set to Queued
            assertEquals(DownloadUiState.Queued, manager.statuses.value[sampleId])

            // Resume the custom checker
            resumeRefresh.countDown()

            // Wait for both refresh and downloads to finish
            withTimeout(5_000.milliseconds) {
                refresh.await()
                // Check if the download started
                val status = manager.statuses.first { statuses ->
                    statuses[sampleId] is DownloadUiState.Downloading ||
                        statuses[sampleId] is DownloadUiState.Failed
                }[sampleId]
                assertTrue("Expected an active download, got $status", status is DownloadUiState.Downloading)
                downloads[sampleId].complete()
                download.await()
            }

            assertEquals(DownloadUiState.Downloaded, manager.statuses.value[sampleId])
            assertTrue(File(destination, "data.bin").isFile)
            assertTrue(manifest.isFile)
        } finally {
            resumeRefresh.countDown()
            try {
                withContext(NonCancellable) {
                    withTimeout(5_000.milliseconds) { manager.cancelDownload(sampleId) }
                }
            } finally {
                checkerField.set(manager, originalChecker)
                unmockkConstructor(PortalItem::class)
                unmockkObject(ArcGISEnvironment)
                deleteTestData(sampleId)
            }
        }
    }

    /**
     * Given sample data is deleted
     * When refresh happens at the same time
     * Then the result should be correct
     * @since 300.2.0
     */
    @Test
    fun refreshAfterQueuedDeletionShowCorrectStatus() = runBlocking(Dispatchers.IO) {
        writeCompletedDownload()
        manager.refreshStatus(sampleId, sampleName, itemIds)
        assertEquals(DownloadUiState.Downloaded, manager.statuses.value[sampleId])

        val deletionStarted = CountDownLatch(1)
        val resumeDeletion = CountDownLatch(1)
        mockkStatic(FileUtils::class)
        try {
            every { FileUtils.deleteDirectory(any()) } answers {
                if (firstArg<File>() == destination) {
                    deletionStarted.countDown()
                    check(resumeDeletion.await(5, TimeUnit.SECONDS))
                }
                callOriginal()
            }
            val deletion = async {
                manager.deleteDownloadedData(sampleId, sampleName)
            }
            try {
                check(deletionStarted.await(5, TimeUnit.SECONDS))
                val refresh = async(start = CoroutineStart.UNDISPATCHED) {
                    manager.refreshStatus(sampleId, sampleName, itemIds)
                }
                resumeDeletion.countDown()
                withTimeout(5_000.milliseconds) {
                    deletion.await()
                    refresh.await()
                }

                assertEquals(DownloadUiState.NotDownloaded, manager.statuses.value[sampleId])
                assertFalse(destination.exists())
                assertFalse(manifest.exists())
            } finally {
                resumeDeletion.countDown()
                withContext(NonCancellable) {
                    withTimeout(5_000.milliseconds) { deletion.join() }
                }
            }
        } finally {
            unmockkStatic(FileUtils::class)
        }
    }

    /**
     * Given a queued download is canceled,
     * when it is retried,
     * then the retry completes successfully.
     * @since 300.2.0
     */
    @Test
    fun canceledQueuedDownloadCanBeRetried() = runBlocking {
        val queueField = SampleDataDownloadManager::class.java.getDeclaredField("queue")
        queueField.isAccessible = true
        val queue = queueField.get(manager) as Semaphore

        var ownsQueue = false
        try {
            InitMockDownloads(itemIds.single(), completeImmediately = true)
            // Acquire key to hold the download in queue
            withTimeout(5_000.milliseconds) { queue.acquire() }
            ownsQueue = true

            val first = manager.requestDownload(sampleId, sampleName, itemIds)
            assertEquals(DownloadUiState.Queued, manager.statuses.value[sampleId])
            withTimeout(5_000.milliseconds) { manager.cancelDownload(sampleId) }
            assertTrue(first.isCancelled)
            assertEquals(DownloadUiState.NotDownloaded, manager.statuses.value[sampleId])

            val retry = manager.requestDownload(sampleId, sampleName, itemIds)
            assertNotSame(first, retry)
            assertEquals(DownloadUiState.Queued, manager.statuses.value[sampleId])
            queue.release()
            ownsQueue = false

            withTimeout(5_000.milliseconds) { retry.await() }
            assertEquals(DownloadUiState.Downloaded, manager.statuses.value[sampleId])
            assertTrue(File(destination, "data.bin").isFile)
            assertTrue(manifest.isFile)
        } finally {
            if (ownsQueue) queue.release()
            try {
                withContext(NonCancellable) {
                    withTimeout(5_000.milliseconds) { manager.cancelDownload(sampleId) }
                }
            } finally {
                unmockkConstructor(PortalItem::class)
                unmockkObject(ArcGISEnvironment)
                deleteTestData(sampleId)
            }
        }
    }

    /**
     * Given multiple downloading tasks to download
     * When status of one task changes
     * Then the rest will continue / Queued properly
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun queueTest() = runTest {
        val ids = listOf("A", "B", "C").map { "$sampleId-$it" }
        val (a, b, c) = ids

        // Isolate this test from the application-wide singleton and its existing jobs.
        val constructor = SampleDataDownloadManager::class.java.getDeclaredConstructor(Context::class.java)
        constructor.isAccessible = true
        val queueManager = constructor.newInstance(context)

        // Keep all queue and progress coroutines on one scheduler without changing production code.
        val scopeField = SampleDataDownloadManager::class.java.getDeclaredField("scope")
        scopeField.isAccessible = true
        scopeField.set(queueManager, backgroundScope)
        val downloading = DownloadUiState.Downloading(progress = 25, itemIndex = 0, itemCount = 1)

        // Helper to check the status of three mock task
        fun assertStates(vararg states: DownloadUiState, batchIds: List<String> = ids) {
            val expected = ids.zip(states.toList()).toMap()
            assertEquals("Persistent statuses", expected, queueManager.statuses.value)
            assertEquals(
                "Current batch statuses",
                expected.filterKeys { it in batchIds },
                queueManager.currentDownloadBatchStatuses.value
            )
        }

        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val downloads = InitMockDownloads(itemIds.single())
            fun assertStarted(vararg expected: String) {
                assertEquals("Download order", expected.toList(), downloads.startedSamples)
            }

            // Hold A's fake download open so B and C must wait in the real manager's queue.
            val firstA = queueManager.requestDownload(a, a, itemIds)
            runCurrent()
            val downloadB = queueManager.requestDownload(b, b, itemIds)
            val downloadC = queueManager.requestDownload(c, c, itemIds)
            runCurrent()
            assertStarted(a)
            assertStates(downloading, DownloadUiState.Queued, DownloadUiState.Queued)

            // Progress for A must not change the queued states of B or C.
            downloads[a].reportProgress(50)
            runCurrent()
            assertStates(downloading.copy(progress = 50), DownloadUiState.Queued, DownloadUiState.Queued)

            // Cancelling A frees the queue for B, while C continues to wait.
            queueManager.cancelDownload(a)
            runCurrent()

            assertTrue(firstA.isCancelled)
            assertStarted(a, b)
            assertStates(DownloadUiState.NotDownloaded, downloading, DownloadUiState.Queued)

            // Finish B and C in order, and verify neither was canceled with A.
            downloads[b].complete()
            runCurrent()
            downloadB.await()
            assertStarted(a, b, c)
            assertStates(DownloadUiState.NotDownloaded, DownloadUiState.Downloaded, downloading)

            downloads[c].complete()
            runCurrent()
            downloadC.await()
            assertStates(
                DownloadUiState.NotDownloaded,
                DownloadUiState.Downloaded,
                DownloadUiState.Downloaded
            )

            // Retrying A creates a new job and batch without losing B and C's downloaded states.
            val retryA = queueManager.requestDownload(a, a, itemIds)
            assertNotSame(firstA, retryA)
            assertEquals(mapOf(a to DownloadUiState.Queued), queueManager.currentDownloadBatchStatuses.value)
            runCurrent()
            assertStarted(a, b, c, a)
            assertStates(
                downloading,
                DownloadUiState.Downloaded,
                DownloadUiState.Downloaded,
                batchIds = listOf(a)
            )

            downloads[a].complete()
            runCurrent()
            retryA.await()
            assertStates(
                DownloadUiState.Downloaded,
                DownloadUiState.Downloaded,
                DownloadUiState.Downloaded,
                batchIds = listOf(a)
            )
            assertStarted(a, b, c, a)
        } finally {
            try {
                // Stop any remaining jobs before removing the SDK mocks and test files.
                withContext(NonCancellable) {
                    queueManager.cancelDownloads(ids)
                }
            } finally {
                unmockkConstructor(PortalItem::class)
                unmockkObject(ArcGISEnvironment)
                Dispatchers.resetMain()
                ids.forEach(::deleteTestData)
            }
        }
    }

    /**
     * Mock download for individual task
     */
    private class FakeDownload(file: File, completeImmediately: Boolean, onStart: () -> Unit) {
        val task = mockk<FileDownloadTask>()
        private val finish = CompletableDeferred<Unit>().apply {
            if (completeImmediately) complete(Unit)
        }
        private val progress = MutableStateFlow(progressInfo(25))

        init {
            every { task.progress } returns progress
            every { task.start() } answers {
                onStart()
                // The real manager requires a file before it can mark a download complete.
                file.writeText("sample data")
                true
            }
            every { task.cancel() } returns true
            coEvery { task.result() } coAnswers {
                finish.await()
                Result.success(Unit)
            }
        }

        fun reportProgress(percent: Int) {
            require(percent in 0..100)
            progress.value = progressInfo(percent)
        }

        fun complete() {
            finish.complete(Unit)
        }

        private fun progressInfo(percent: Int): FileDownloadTask.ProgressInfo {
            val info = mockk<FileDownloadTask.ProgressInfo>()
            every { info.totalBytes } returns 100L
            every { info.bytesRead } returns percent.toLong()
            return info
        }
    }

    /**
     * Mock download controller
     * Holds all the fake downloads
     */
    private class InitMockDownloads(itemId: String, completeImmediately: Boolean = false) {
        val startedSamples = mutableListOf<String>()
        private val downloads = mutableMapOf<String, FakeDownload>()

        init {
            val client = mockk<ArcGISHttpClient>()
            val portal = mockk<Portal>()
            mockkObject(ArcGISEnvironment)
            mockkConstructor(PortalItem::class)
            every { ArcGISEnvironment.arcGISHttpClient } returns client
            every { portal.url } returns "https://example.invalid"
            every { anyConstructed<PortalItem>().portal } returns portal
            every { anyConstructed<PortalItem>().name } returns "data.bin"
            every { anyConstructed<PortalItem>().itemId } returns itemId
            coEvery { anyConstructed<PortalItem>().load() } returns Result.success(Unit)
            every { client.downloadWithTask(any(), any(), any()) } answers {
                val file = secondArg<File>()
                val id = requireNotNull(file.parentFile).name.removeSuffix(".partial")
                val download = FakeDownload(file, completeImmediately) { startedSamples.add(id) }
                downloads[id] = download
                download.task
            }
        }

        operator fun get(sampleId: String): FakeDownload = downloads.getValue(sampleId)
    }

    private fun deleteTestData(id: String) {
        check(dataFile(id).deleteRecursively())
        check(dataFile("$id.partial").deleteRecursively())
        val metadata = manifestFor(id)
        check(!metadata.exists() || metadata.delete())
    }

    private fun dataFile(path: String) =
        File(requireNotNull(context.getExternalFilesDir(null)), path)

    private fun manifestFor(id: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(id.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(byte) }
        return File(context.filesDir, "sample_download_metadata/$digest.json")
    }

    /**
     * Write mock manifest for download data
     */
    private fun writeCompletedDownload() {
        check(destination.mkdirs() || destination.isDirectory)
        File(destination, "data.bin").writeText("original")
        check(manifest.parentFile?.let { it.mkdirs() || it.isDirectory } == true)
        manifest.writeText(
            JSONObject()
                .put("itemIds", JSONArray(itemIds))
                .put("files", JSONArray().put(JSONObject().put("path", "data.bin").put("length", 8)))
                .toString()
        )
    }
}