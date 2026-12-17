# Display scene

Display a scene with a terrain surface and some imagery.

![Image of display scene](display-scene.png)

## Use case

Scene views are 3D representations of real-world areas and objects. Scene views are helpful for visualizing complex datasets where 3D relationships, topography, and elevation of elements are important factors.

## How to use the sample

When loaded, the sample will display a scene. Pan and zoom to explore the scene.

## How it works

1. Create an `ArcGISScene` object with the `BasemapStyle.ArcGISImagery` basemap.
2. Create an `ArcGISTiledElevationSource` object and add it to a `Surface`, then set the surface as the scene's base surface.
3. Create a `Camera` and use it with a bounding geometry to create a `Viewpoint`, then set it as the scene's initial viewpoint.
4. Create a `SceneView` and pass it to the scene to display.

## Relevant API

* [ArcGISScene](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-arc-g-i-s-scene/index.html)
* [ArcGISTiledElevationSource](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-arc-g-i-s-tiled-elevation-source/index.html)
* [BasemapStyle](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-basemap-style/index.html)
* [Camera](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-camera/index.html)
* [SceneView](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-scene-view/index.html)

## Tags

3d, basemap, elevation, scene, surface
