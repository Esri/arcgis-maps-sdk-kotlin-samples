# Set initial viewpoint

Display the map at an initial viewpoint representing a bounding geometry.

![Image of Set initial viewpoint](set-initial-viewpoint.png)

## Use case

Setting the initial viewpoint is useful when a user wishes to first load the map at a particular area of interest.

## How to use the sample

When the sample loads, note the map is opened at the initial view point that is set to it.

## How it works

1. Create an ArcGISMap and specify a basemap style (for example, BasemapStyle.ArcGISImageryStandard).
2. Define an Envelope in Web Mercator representing the bounding coordinates of the desired startup area.
3. Construct a Viewpoint using the envelope (Viewpoint(boundingGeometry = envelope)).
4. Assign the Viewpoint to the map using arcGISMap.initialViewpoint.
5. Provide the ArcGISMap to the MapView composable so the MapView opens at the configured initial viewpoint.

## Relevant API

* [ArcGISMap](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-arc-g-i-s-map/index.html)
* [Envelope](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.geometry/-envelope/index.html)
* [MapView](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-map-view/index.html)
* [SpatialReference](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.geometry/-spatial-reference/index.html)
* [Viewpoint](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-viewpoint/index.html)

## Tags

envelope, extent, initial viewpoint, zoom
