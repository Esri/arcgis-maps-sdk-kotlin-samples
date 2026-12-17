# Set atmosphere effect in scene

Changes the appearance of the atmosphere in a scene.

![Image of Set atmosphere effect in scene sample](set-atmosphere-effect-in-scene.png)

## Use case

Atmospheric effect can be used to make the scene view look more realistic.

## How to use the sample

Select one of the three available atmosphere effects. The sky will change to display the selected atmosphere effect.

## How it works

1. Create an ArcGISScene and add it to a SceneView composable.
2. Expose the selected `AtmosphereEffect` from a ViewModel and observe it in the Compose screen using `collectAsStateWithLifecycle`.
3. Pass the `AtmosphereEffect` value into the SceneView composable, so changing the selected value updates the composable SceneView.

## Relevant API

* [ArcGISScene](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-arc-g-i-s-scene/index.html)
* [ArcGISTiledElevationSource](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-arc-g-i-s-tiled-elevation-source/index.html)
* [AtmosphereEffect](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-atmosphere-effect/index.html)
* [SceneView](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-scene-view/index.html)
* [Viewpoint](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-viewpoint/index.html)

## Additional information

There are three atmosphere effect options:

* Realistic - A realistic atmosphere effect is applied over the entire surface.
* HorizonOnly - Atmosphere effect applied to the sky (horizon) only.
* None - No atmosphere effect. The sky is rendered black with a starfield consisting of randomly placed white dots.

## Tags

atmosphere, horizon, scene, sky
