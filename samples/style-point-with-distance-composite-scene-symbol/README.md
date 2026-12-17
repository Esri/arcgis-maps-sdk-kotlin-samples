# Style point with distance composite scene symbol

Change a graphic's symbol based on the camera's proximity to it.

![Image of style point with distance composite scene symbol](style-point-with-distance-composite-scene-symbol.png)

## Use case

When showing dense datasets, it is beneficial to reduce the detail of individual points when zooming out to avoid visual clutter and to avoid data points overlapping and obscuring each other.

## How to use the sample

The sample starts looking at a plane. Zoom out from the plane to see it turn into a cone. Keeping zooming out and it will turn into a point.

## How it works

1. Create a `GraphicsOverlay` object and add it to a `SceneView`.
2. Create a `DistanceCompositeSceneSymbol` object.
3. Create `DistanceSymbolRange` objects specifying a `Symbol` and the min and max distance within which the symbol should be visible.
4. Add the ranges to the range collection of the distance composite scene symbol.
5. Create a `Graphic` object with the distance composite scene symbol at a location and add it to the graphics overlay.

## Relevant API

* [DistanceCompositeSceneSymbol](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology/-distance-composite-scene-symbol/index.html)
* [DistanceSymbolRange](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology/-distance-symbol-range/index.html)
* [OrbitGeoElementCameraController](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-orbit-geo-element-camera-controller/index.html)

## Offline data

This sample uses [scene data](https://www.arcgis.com/home/item.html?id=681d6f7694644709a7c830ec57a2d72b). It is downloaded from ArcGIS Online automatically.

## Tags

3D, data, graphic
