# Add point scene layer

View a point scene layer from a scene service.

![Screenshot of Add point scene layer sample](add-point-scene-layer.png)

## Use case

Point scene layers can efficiently display large amounts of point features. While point cloud layers can only display simple symbols, point scene layers can display any type of billboard symbol or even 3D models, as long as the location of the symbol can be described by a point. Points are cached and automatically thinned when zoomed out to improve performance.

## How to use the sample

Pan around the scene and zoom in. Notice how many thousands of additional features appear at each successive zoom scale.

## How it works

1. Create an `ArcGISScene`.
2. Create an `ArcGISSceneLayer` with the URL to a point scene layer service.
3. Add the layer to the scene's operational layers.
4. Add an elevation source to the scene's base surface.
5. Display the scene in a `SceneView`.

## Relevant API

* [ArcGISScene](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-arc-g-i-s-scene/index.html)
* [ArcGISSceneLayer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.layers/-arc-g-i-s-scene-layer/index.html)
* [ArcGISTiledElevationSource](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-arc-g-i-s-tiled-elevation-source/index.html)
* [SceneView](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-scene-view/index.html)

## About the data

This dataset contains more than 40,000 points representing world airports. Points are retrieved on demand by the scene layer as the user navigates the scene.

## Additional information

Point scene layers can also be retrieved from scene layer packages (.slpk) and mobile scene packages (.mspk).

## Tags

3D, layers, point scene layer
