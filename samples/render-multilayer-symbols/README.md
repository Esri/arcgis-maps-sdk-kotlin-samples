# Render multilayer symbols

Show different kinds of multilayer symbols on a map.

![Image of render multilayer symbols](render-multilayer-symbols.png)

## Use case

Allows you to customize a graphic with a multilayer symbol. For example, you may want more customizable symbols than those that are provided with the API to display a unique representation of a landmark.

## How to use the sample

The sample loads with multilayer symbols displayed for points, polylines, and polygons.

## How it works

1. Create multilayer symbols for each predefined 2D simple symbol style.
    * For multilayer point symbols, use the `MultilayerPointSymbol` constructor.
    * For multilayer polyline symbols, use the `MultilayerPolylineSymbol` constructor.
    * For multilayer polygon symbols, use the `MultilayerPolygonSymbol` constructor.
2. Create `Graphic`s by passing in a `Geometry` and the associated multilayer symbol.
3. Add graphics to the graphics overlay with `graphicsOverlay.getGraphics.add(graphic)`

## Relevant API

* [Graphic](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-graphic/index.html)
* [GraphicsOverlay](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-graphics-overlay/index.html)
* [MultilayerPointSymbol](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology/-multilayer-point-symbol/index.html)
* [MultilayerPolygonSymbol](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology/-multilayer-polygon-symbol/index.html)
* [MultilayerPolylineSymbol](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology/-multilayer-polyline-symbol/index.html)
* [PictureMarkerSymbolLayer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology/-picture-marker-symbol-layer/index.html)
* [SolidFillSymbolLayer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology/-solid-fill-symbol-layer/index.html)
* [SolidStrokeSymbolLayer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology/-solid-stroke-symbol-layer/index.html)
* [VectorMarkerSymbolLayer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology/-vector-marker-symbol-layer/index.html)

## Tags

graphic, marker, multilayer, picture, symbol
