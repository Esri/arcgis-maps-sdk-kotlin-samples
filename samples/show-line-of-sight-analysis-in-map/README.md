# Show line of sight analysis in map

Perform a line of sight analysis in a map view between fixed observer and target positions.

![Show line of sight analysis in map sample](show-line-of-sight-analysis-in-map.png)

## Use case

Line of sight analysis determines whether a target can be seen from one or more observer locations based on elevation data. This can support planning workflows such as siting communication equipment, assessing observation coverage, or evaluating potential obstructions between known locations. In this sample, several predefined observer points are evaluated against a single fixed target to compare visibility outcomes side by side.

Note: This analysis is a form of "data-driven analysis", which means the analysis is calculated at the resolution of the data rather than the resolution of the display.

## How to use the sample

The sample loads with a map centered on the Isle of Arran, Scotland, and runs a line of sight analysis from multiple observer points (triangles) to a fixed target point (beacon icon) located at the highest point of the island. Solid green line segments represent visible portions of each line of sight result, and dashed gray segments represent not visible portions. Tap on each observer to see a callout that reports whether the target is visible and over what distance the line remains unobstructed. Use the checkbox to show only results where the target is visible from the observer.

## How it works

1. Create an `ArcGISMap` and set it on a `MapView`.
2. Create three `GraphicsOverlay`s as follows:
    * One overlay to hold the target's `Graphic`.
    * One overlay to display a `Graphic` for each observer. Observers are in a separate `GraphicsOverlay` to allow us to detect when an observer graphic is tapped.
    * One overlay to display the line of sight result graphics.
3. Create a `ContinuousField` from a raster file containing elevation data.
4. For each target (we have just one), create a list of `LineOfSightPosition` for the target and observers.
5. Configure `LineOfSightParameters` with `ObserverTargetPairs` created from the lists of observer and target line of sight positions.
6. Create a `LineOfSightFunction` from the continuous field and line of sight parameters.
7. Evaluate the function to get `LineOfSight` results.
8. Create `Graphic`s from each result, using the geometry of the result's `visibleLine` and/or `notVisibleLine` properties, and appropriate symbols.
9. Use `LineOfSight.targetVisibility` to determine if the observer position has a direct line of sight to the target position.
10. Get the length of the visible line result with `GeometryEngine.lengthGeodetic` to report result details.

## Relevant API

* [ContinuousField](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis/-continuous-field/index.html)
* [GeometryEngine](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.geometry/-geometry-engine/index.html)
* [GraphicsOverlay](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-graphics-overlay/index.html)
* [LineOfSight](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis.visibility/-line-of-sight/index.html)
* [LineOfSightFunction](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis.visibility/-line-of-sight-function/index.html)
* [LineOfSightParameters](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis.visibility/-line-of-sight-parameters/index.html)
* [LineOfSightPosition](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis.visibility/-line-of-sight-position/index.html)
* [ObserverTargetPairs](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis.visibility/-observer-target-pairs/index.html)

## Offline data

This sample uses [elevation data](https://www.arcgis.com/home/item.html?id=aa97788593e34a32bcaae33947fdc271). It is downloaded from ArcGIS Online automatically.

## About the data

The sample uses a [10m resolution digital terrain elevation raster of the Isle of Arran, Scotland](https://www.arcgis.com/home/item.html?id=aa97788593e34a32bcaae33947fdc271)
(Raster data Copyright Scottish Government and SEPA (2014)).

## Tags

analysis, elevation, line of sight, map view, spatial analysis, terrain, visibility
