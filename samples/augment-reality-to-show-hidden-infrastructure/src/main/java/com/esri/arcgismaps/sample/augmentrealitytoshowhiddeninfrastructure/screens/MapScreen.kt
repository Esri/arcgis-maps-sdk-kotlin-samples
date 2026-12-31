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

package com.esri.arcgismaps.sample.augmentrealitytoshowhiddeninfrastructure.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arcgismaps.location.LocationDisplayAutoPanMode
import com.arcgismaps.toolkit.geoviewcompose.MapView
import com.arcgismaps.toolkit.geoviewcompose.rememberLocationDisplay
import com.esri.arcgismaps.sample.augmentrealitytoshowhiddeninfrastructure.R
import com.esri.arcgismaps.sample.augmentrealitytoshowhiddeninfrastructure.components.MapViewModel
import com.esri.arcgismaps.sample.augmentrealitytoshowhiddeninfrastructure.components.SharedRepository
import com.esri.arcgismaps.sample.sampleslib.components.SampleTopAppBar
import kotlin.math.roundToInt

/**
 * Main screen layout for the sample app
 */
@Composable
fun MapScreen(sampleName: String, locationPermissionGranted: Boolean, onNavigateToARScreen: () -> Unit) {

    val mapViewModel: MapViewModel = viewModel()

    // Initialize the location display with auto pan mode set to recenter
    val locationDisplay = rememberLocationDisplay().apply {
        setAutoPanMode(LocationDisplayAutoPanMode.Recenter)
    }
    var isViewmodelInitialized by remember { mutableStateOf(false) }
    LaunchedEffect(isViewmodelInitialized) {
        if (!isViewmodelInitialized && locationPermissionGranted) {
            mapViewModel.initialize(locationDisplay)
            isViewmodelInitialized = true
        }
    }

    val isGeometryBeingEdited by remember { mutableStateOf(mapViewModel.isGeometryBeingEdited) }
    val canUndo by mapViewModel.geometryEditor.canUndo.collectAsState()
    val showElevationDialog = mapViewModel.showElevationDialog
    val pipeInfoList = SharedRepository.pipeInfoList

    Scaffold(
        topBar = { SampleTopAppBar(title = sampleName) }, content = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(it),
            ) {
                MapView(
                    modifier = Modifier.fillMaxSize(),
                    arcGISMap = mapViewModel.arcGISMap,
                    locationDisplay = locationDisplay,
                    geometryEditor = mapViewModel.geometryEditor,
                    graphicsOverlays = listOf(mapViewModel.graphicsOverlay),
                    onSingleTapConfirmed = {
                        if (!mapViewModel.geometryEditor.isStarted.value) {
                            mapViewModel.startPolylineEditing()
                        }
                    }
                )
                if (mapViewModel.statusText != "") {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.8f))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = mapViewModel.statusText, color = Color.White
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 24.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Allow undoing of last vertex while editing geometry
                            if (canUndo) {
                                Button (onClick = { mapViewModel.geometryEditor.undo() }) {
                                    Icon(
                                        painter = painterResource(R.drawable.baseline_undo_24),
                                        contentDescription = "Close button"
                                    )
                                }
                            }
                            // Complete polyline once enough vertices have been added
                            if (isGeometryBeingEdited.value) {
                                Button(onClick = { mapViewModel.completePolyline() }) {
                                    Text("Complete polyline")
                                }
                            }
                            // Clear all polyline graphics and start over
                            if (mapViewModel.graphicsOverlay.graphics.isNotEmpty()) {
                                Button(onClick = {
                                    mapViewModel.graphicsOverlay.graphics.clear()
                                    mapViewModel.startPolylineEditing()
                                    SharedRepository.pipeInfoList.clear()
                                }) {
                                    Text("Clear polylines")
                                }
                            }
                        }
                        if (pipeInfoList.isNotEmpty()) {
                            Button(
                                onClick = onNavigateToARScreen,
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Text("Show hidden infrastructure in AR")
                            }
                        }
                    }
                }
            }
        }
    )

    if (showElevationDialog) {
        val elevationInputState = remember {
            SliderState(value = mapViewModel.elevationInput, steps = 19, trackRange = -10f..10f)
        }
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Elevation offset") },
            text = {
                Column {
                    Text("Enter a pipe elevation offset in meters between -10 and 10.")
                    Slider(
                        state = elevationInputState,
                        onValueChange = { elevationInputState.value = it }
                    )
                    Text(modifier = Modifier.align(Alignment.End), text = "${elevationInputState.value.roundToInt()} m")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    mapViewModel.onElevationConfirmed(elevationInputState.value)
                }) {
                    Text("Confirm")
                }
            },
        )
    }
}
