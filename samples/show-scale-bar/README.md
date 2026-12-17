# Show scale bar

Add a scale bar to visually gauge distances on a map.

![Image of show scale bar](show-scale-bar.png)

## Use case

Allows a user to have a visual reference for distances when navigating the map.

## How to use the sample

Zoom in or out of the map. The scale bar will automatically display the appropriate scale based on zoom level. Units can be in metric and/or imperial based on locale/optional settings.

## How it works

1. Create an `ArcGISMap` and add it to a `MapView` composable.
2. Listen and track callback changes from `onUnitsPerDipChanged`, `onViewpointChangedForCenterAndScale`, `onSpatialReferenceChanged` using the composable `MapView`.
3. Add the `Scalebar` composable positioned on top of the `MapView`
4. Pass in the latest values of `unitsPerDip`, `viewpoint`, `spatialReference` and use a preferred `maxWidth` into the `ScaleBar`.

## Relevant API

* [ArcGISMap](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-arc-g-i-s-map/index.html)
* [MapView](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-map-view/index.html)
* [Scalebar](https://developers.arcgis.com/kotlin/toolkit-api-reference/arcgis-maps-kotlin-toolkit/com.arcgismaps.toolkit.scalebar/-scalebar.html)
* [UnitSystem](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps/-unit-system/index.html)

## Additional information

The scale will be accurate for the center of the map, and in general more accurate at larger scales (zoomed in). This means at smaller scales (zoomed out), the reading may be inaccurate at the extremes of the visible extent.

This sample uses the [Scalebar](https://github.com/Esri/arcgis-maps-sdk-kotlin-toolkit/tree/main/toolkit/scalebar#scalebar) toolkit component. For information about setting up the toolkit, as well as code for the underlying component, visit the [toolkit docs](https://developers.arcgis.com/kotlin/toolkit/).

## Tags

map, measure, scale, toolkit
