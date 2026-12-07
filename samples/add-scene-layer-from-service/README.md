# Add scene layer from service

Display an ArcGIS scene layer from a URL.

![Screenshot of add scene layer from service](add-scene-layer-from-service.png)

## Use case

Adding a scene layer from a URL allows you to author the scene layer elsewhere in the platform, such as with ArcGIS Pro or CityEngine, and then add that scene layer to a scene in ArcGIS Maps SDK for Kotlin. Loading a scene layer from a URL also permits the layer source to change dynamically without updating the code. Each scene layer added to a scene can assist in performing helpful visual analysis. For example, if presenting the results of a shadow analysis of a major metropolitan downtown area in 3D, adding a scene layer of 3D buildings to the scene that could be toggled on/off would help to better contextualize the source of the shadows.

## How to use the sample

Pan and zoom to explore the scene.

## How it works

1. Create an `ArcGISSceneLayer` by passing in the URL to a scene layer service.
2. Create an `ArcGISScene` and add the scene layer to its operational layers.
3. Create a `Surface` and add an `ArcGISTiledElevationSource` to it.
4. Set the surface as the scene's base surface.
5. Set the scene's initial viewpoint to center the scene view on the scene layer.
6. Display the scene in a `SceneView` composable.

## Relevant API

* [ArcGISScene](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-arc-g-i-s-scene/index.html)
* [ArcGISSceneLayer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.layers/-arc-g-i-s-scene-layer/index.html)
* [ArcGISTiledElevationSource](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-arc-g-i-s-tiled-elevation-source/index.html)
* [SceneView](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-scene-view/index.html)
* [Surface](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-surface/index.html)

## About the data

This sample shows data from [Esri 3D Buildings](https://www.arcgis.com/home/item.html?id=b8fec5af7dfe4866b1b8ac2d2800f282) in Portland, Oregon.

## Tags

3D, buildings, model, scene, service, URL
