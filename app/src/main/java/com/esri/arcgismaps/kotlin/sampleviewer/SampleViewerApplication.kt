/* Copyright 2024 Esri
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

import android.app.Application
import com.esri.arcgismaps.kotlin.sampleviewer.model.DefaultSampleInfoRepository
import com.esri.arcgismaps.sample.sampleslib.download.SampleDownloadManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SampleViewerApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            // Load the repository once at app launch
            DefaultSampleInfoRepository.load(applicationContext)
            val downloadManager = SampleDownloadManager.getInstance(applicationContext)
            DefaultSampleInfoRepository.getAllSamples().first()
                .filter { it.metadata.offlineDataIDs.isNotEmpty() }
                .forEach { sample ->
                    downloadManager.refreshStatus(
                        sample.mainActivity,
                        sample.name,
                        sample.metadata.offlineDataIDs
                    )
                }
        }
    }
}
