# Show interactive viewshed with analysis overlay

Perform an interactive viewshed analysis to determine visible and non-visible areas from a given observer position.

![Show interactive viewshed with analysis overlay sample](show-interactive-viewshed-with-analysis-overlay.png)

## Use case

A viewshed analysis calculates the visible and non-visible areas from an observer's location, based on factors such as elevation and topographic features. For example, an interactive viewshed analysis can be used to identify which areas can be seen from a helicopter moving along a given flight path for monitoring wildfires while taking parameters such as height, field of view, and heading into account to give immediate visual feedback. A user could further extend their viewshed analysis calculations by using map algebra, for example to only return viewshed results in geographical areas not covered in forest if they have an additional land cover raster dataset.

Note: This analysis is a form of "data-driven analysis", which means the analysis is calculated at the resolution of the data rather than the resolution of the display.

## How to use the sample

The sample loads with a viewshed analysis initialized from an elevation raster covering the Isle of Arran, Scotland. Translucent green shows the area visible from the observer position, and gray shows the non-visible areas. Move the observer position by long-pressing and dragging over the island to interactively evaluate the viewshed result and display it in the analysis overlay. Alternatively, tap on the map to see the viewshed from the tapped location. Use the sliders and radio buttons to explore how the viewshed analysis results change when adjusting the observer elevation, target height, maximum radius, field of view, heading and elevation sampling interval. As you move the observer and update the viewshed parameters, the analysis overlay refreshes to show the evaluated viewshed result.

## How it works

1. Create an `ArcGISMap` and set it on a `MapView`.
2. Add a `GraphicsOverlay` to draw the observer point and an `AnalysisOverlay` to the map view.
3. Create a `ContinuousField` from a raster file containing elevation data.
4. Create a `ContinuousFieldFunction` from the `ContinuousField`, using `ContinuousFieldSupplier`.
5. Create and configure `ViewshedParameters`, passing in a `Point` as the observer position for the viewshed.
6. Create a `ViewshedFunction` using the `ContinuousFieldFunction` and `ViewshedParameters`, then convert it to a `DiscreteFieldFunction`.
7. Create a `ColormapRenderer` from a `Colormap` with colors that represent visible and non-visible results.
8. Create a `FieldAnalysis` from the `DiscreteFieldFunction` and `ColormapRenderer`, then add it to the `AnalysisOverlay`'s collection of analysis objects to display the results. As parameter values change, the result is recalculated and redrawn automatically.

## Relevant API

* [AnalysisOverlay](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-analysis-overlay/index.html)
* [Colormap](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology.raster/-colormap/index.html)
* [ColormapRenderer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology.raster/-colormap-renderer/index.html)
* [ContinuousField](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis/-continuous-field/index.html)
* [ContinuousFieldFunction](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis/-continuous-field-function/index.html)
* [ContinuousFieldSupplier](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis/-continuous-field-supplier/index.html)
* [FieldAnalysis](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis.interactive/-field-analysis/index.html)
* [ViewshedFunction](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis.visibility/-viewshed-function/index.html)
* [ViewshedParameters](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis.visibility/-viewshed-parameters/index.html)

## Offline data

This sample uses [a digital terrain elevation raster](https://www.arcgis.com/home/item.html?id=aa97788593e34a32bcaae33947fdc271). It is downloaded from ArcGIS Online automatically.

## About the data

The sample uses a [10m resolution digital terrain elevation raster of the Isle of Arran, Scotland](https://www.arcgis.com/home/item.html?id=aa97788593e34a32bcaae33947fdc271)
(Data Copyright Scottish Government and SEPA (2014)).

## Tags

analysis overlay, elevation, field analysis, interactive, raster, spatial analysis, terrain, viewshed, visibility
