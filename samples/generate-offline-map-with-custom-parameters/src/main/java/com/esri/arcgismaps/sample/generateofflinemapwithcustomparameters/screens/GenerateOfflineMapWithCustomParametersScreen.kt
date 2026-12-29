/* Copyright 2025 Esri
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

package com.esri.arcgismaps.sample.generateofflinemapwithcustomparameters.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arcgismaps.mapping.view.MapViewInteractionOptions
import com.arcgismaps.toolkit.geoviewcompose.MapView
import com.esri.arcgismaps.sample.generateofflinemapwithcustomparameters.components.GenerateOfflineMapWithCustomParametersViewModel
import com.esri.arcgismaps.sample.sampleslib.components.JobLoadingDialog
import com.esri.arcgismaps.sample.sampleslib.components.MessageDialog
import com.esri.arcgismaps.sample.sampleslib.components.SampleTopAppBar

/**
 * Main screen layout for the sample app
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenerateOfflineMapWithCustomParametersScreen(sampleName: String) {
    // Create a ViewModel to handle MapView interactions
    val mapViewModel: GenerateOfflineMapWithCustomParametersViewModel = viewModel()

    // Set up the bottom sheet controls
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    var showBottomSheet by remember { mutableStateOf(false) }

    Scaffold(snackbarHost = { SnackbarHost(hostState = mapViewModel.snackbarHostState) },
        topBar = { SampleTopAppBar(title = sampleName) },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(it)
            ) {
                MapView(modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    // Retrieve the size of the Composable MapView
                    .onSizeChanged { size ->
                        mapViewModel.updateMapViewSize(size)
                    },
                    arcGISMap = mapViewModel.arcGISMap,
                    graphicsOverlays = listOf(mapViewModel.graphicsOverlay),
                    mapViewInteractionOptions = MapViewInteractionOptions(isRotateEnabled = false),
                    mapViewProxy = mapViewModel.mapViewProxy,
                    onLayerViewStateChanged = {
                        mapViewModel.calculateDownloadOfflineArea()
                    },
                    onViewpointChangedForCenterAndScale = {
                        mapViewModel.calculateDownloadOfflineArea()
                    })
                // Show bottom sheet with override parameter options
                if (showBottomSheet) {
                    ModalBottomSheet(
                        modifier = Modifier.wrapContentSize(),
                        onDismissRequest = { showBottomSheet = false },
                        sheetState = sheetState
                    ) {
                        OverrideParametersMenu(defineParameters = mapViewModel::defineGenerateOfflineMapParameters,
                            setBottomSheetVisibility = { showBottomSheet = it })
                    }
                }
                // Display progress dialog while generating an offline map
                if (mapViewModel.showJobProgressDialog) {
                    JobLoadingDialog(
                        title = "Generating offline map...",
                        progress = mapViewModel.offlineMapJobProgress,
                        cancelJobRequest = { mapViewModel.cancelOfflineMapJob() },
                    )
                }

                // Display a dialog if the sample encounters an error
                mapViewModel.messageDialogVM.apply {
                    if (dialogStatus) {
                        MessageDialog(
                            title = messageTitle, description = messageDescription, onDismissRequest = ::dismissDialog
                        )
                    }
                }
                if (mapViewModel.showResetButton) {
                    Button(
                        onClick = mapViewModel::reset, modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Reset to online map")
                    }
                }
            }
        },
        // Floating action button to show the parameter overrides bottom sheet
        floatingActionButton = {
            if (!showBottomSheet && !mapViewModel.showResetButton) {
                FloatingActionButton(modifier = Modifier.padding(bottom = 36.dp, end = 12.dp),
                    onClick = { showBottomSheet = true }) {
                    Icon(
                        imageVector = Icons.Filled.Settings, contentDescription = "Show parameter overrides menu"
                    )
                }
            }
        })
}

@Composable
fun OverrideParametersMenu(
    defineParameters: (Int, Int, Int, Boolean, Boolean, Int, Boolean) -> Unit,
    setBottomSheetVisibility: (Boolean) -> Unit
) {
    // Collection of parameter overrides to set in this composable
    val minScaleState = remember { SliderState(value = 15f, steps = 21, trackRange = 0f..22f) }
    val maxScaleState = remember { SliderState(value = 20f, steps = 22, trackRange = 0f..23f) }
    val extentBufferDistanceState = remember { SliderState(value = 150f, trackRange = 0f..500f) }
    var includeSystemValves by remember { mutableStateOf(false) }
    var includeServiceConnections by remember { mutableStateOf(false) }
    val minHydrantFlowRateState = remember { SliderState(value = 500f, trackRange = 0f..2000f) }
    var cropToWaterPipeExtent by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .wrapContentSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(12.dp)
    ) {
        Text(
            text = "Override parameters",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        // Adjust basemap section
        Text(text = "Adjust basemap", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = CenterVertically
        ) {
            Text(text = "Min scale level:", style = MaterialTheme.typography.labelMedium)
            Text(text = "${minScaleState.value.toInt()}")
        }
        Slider(
            state = minScaleState,
            // Don't let the min scale exceed the max scale
            onValueChange = {
                minScaleState.value = it
                if (minScaleState.value >= maxScaleState.value) {
                    maxScaleState.value = minScaleState.value + 1
                }
            },
            modifier = Modifier.padding(start = 12.dp, end = 12.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = CenterVertically
        ) {
            Text(text = "Max scale level:", style = MaterialTheme.typography.labelMedium)
            Text(text = "${maxScaleState.value.toInt()}")
        }
        Slider(
            state = maxScaleState,
            // Don't let the max scale exceed the min scale
            onValueChange = {
                maxScaleState.value = it
                if (maxScaleState.value <= minScaleState.value) {
                    minScaleState.value = maxScaleState.value - 1
                }
            },
            modifier = Modifier.padding(start = 12.dp, end = 12.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = CenterVertically,
        ) {
            Text(text = "Extent buffer distance:", style = MaterialTheme.typography.labelMedium)
            Text(text = "${extentBufferDistanceState.value.toInt()}m")
        }
        Slider(
            state = extentBufferDistanceState,
            onValueChange = { extentBufferDistanceState.value = it },
            modifier = Modifier.padding(start = 12.dp, end = 12.dp)
        )
        HorizontalDivider(modifier = Modifier.padding(8.dp))
        // Include layers section
        Text(text = "Include layers", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = CenterVertically
        ) {
            Checkbox(checked = includeSystemValves, onCheckedChange = { includeSystemValves = it })
            Text(text = "System valves")
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = CenterVertically
        ) {
            Checkbox(checked = includeServiceConnections, onCheckedChange = { includeServiceConnections = it })
            Text(text = "Service connections")
        }
        HorizontalDivider(modifier = Modifier.padding(8.dp))
        // Filter feature layer section
        Text(text = "Filter feature layer", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = CenterVertically
        ) {
            Text(text = "Min hydrant flow rate:", style = MaterialTheme.typography.labelMedium)
            Text(text = "${minHydrantFlowRateState.value.toInt()} GPM")
        }
        Slider(
            state = minHydrantFlowRateState,
            onValueChange = { minHydrantFlowRateState.value = it },
            modifier = Modifier.padding(start = 12.dp, end = 12.dp)
        )
        HorizontalDivider(modifier = Modifier.padding(8.dp))
        // Crop layers to extent section
        Text(text = "Crop layers to extent", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.wrapContentSize(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = CenterVertically
        ) {
            Checkbox(checked = cropToWaterPipeExtent, onCheckedChange = { cropToWaterPipeExtent = it })
            Text(text = "Water pipes")
        }
        Button(
            onClick = {
                // Call defineParameters in the view model with the parameter overrides
                defineParameters(
                    minScaleState.value.toInt(),
                    maxScaleState.value.toInt(),
                    extentBufferDistanceState.value.toInt(),
                    includeSystemValves,
                    includeServiceConnections,
                    minHydrantFlowRateState.value.toInt(),
                    cropToWaterPipeExtent
                )
                setBottomSheetVisibility(false)
            }, modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Generate offline map")
        }
    }
}
