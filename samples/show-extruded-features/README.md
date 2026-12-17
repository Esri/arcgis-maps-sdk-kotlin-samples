# Show extruded features

Extrude features based on their attributes.

![Image of show extruded features](show-extruded-features.png)

## Use case

Extrusion is the process of stretching a flat, 2D shape vertically to create a 3D object in a scene. For example, you can extrude building polygons by a height value to create three-dimensional building shapes.

## How to use the sample

Press the button to switch between using population density and total population for extrusion. Higher extrusion directly corresponds to higher attribute values.

## How it works

1. Create a `ServiceFeatureTable` from a URL.
2. Create a feature layer from the service feature table.
    * Make sure to set the rendering mode to dynamic, `statesFeatureLayer.renderingMode = FeatureRenderingMode.Dynamic`.
3. Apply a `SimpleRenderer` to the feature layer.
4. Set `ExtrusionMode` of render, `RendererSceneProperties.extrusionMode = ExtrusionMode.BaseHeight`.
5. Set extrusion expression of renderer, `RendererSceneProperties.extrusionExpression`.

## Relevant API

* [ExtrusionMode](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology/-extrusion-mode/index.html)
* [FeatureLayer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.layers/-feature-layer/index.html)
* [RendererSceneProperties](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology/-renderer-scene-properties/index.html)
* [RendererSceneProperties.extrusionExpression](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology/-renderer-scene-properties/extrusion-expression.html)
* [ServiceFeatureTable](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.data/-service-feature-table/index.html)
* [SimpleRenderer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology/-simple-renderer/index.html)

## Tags

3D, extrude, extrusion, extrusion expression, height, renderer, scene
