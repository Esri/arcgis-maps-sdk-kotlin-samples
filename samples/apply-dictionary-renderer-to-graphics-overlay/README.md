# Apply dictionary renderer to graphics overlay

Create graphics from an XML file with key-value pairs for each graphic, and display the military symbols using a MIL-STD-2525D web style in 3D.

![Image of apply dictionary renderer to graphics overlay](apply-dictionary-renderer-to-graphics-overlay.png)

## Use case

Use a dictionary renderer on a graphics overlay to display more transient data, such as military messages coming through a local tactical network.

## How to use the sample

Run the sample and view the military symbols on the map.

## How it works

1. Create a new `DictionarySymbolStyle` object with the "mil2525d" specification type and set the style's draw rule configuration to "ORDERED ANCHOR POINTS".
2. Create a new `DictionaryRenderer` object with the dictionary symbol style.
3. Create an instance of `GraphicsOverlay`.
4. Set the dictionary renderer to the graphics overlay.
5. Parse through the local XML file creating a map of key/value pairs for each block of attributes.
6. Create an instance of `Graphic` for each attribute.
7. Use the `_wkid` key to get the geometry's spatial reference.
8. Use the `_control_points` key to get the geometry's shape.
9. Add the graphic to the graphics overlay.

## Relevant API

* [DictionaryRenderer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology/-dictionary-renderer/index.html)
* [DictionarySymbolStyle](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology/-dictionary-symbol-style/index.html)
* [GraphicsOverlay](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-graphics-overlay/index.html)

## Offline data

This sample uses [dictionary style data](https://www.arcgis.com/home/item.html?id=8776cfc26eed4485a03de6316826384c). It is downloaded from ArcGIS Online automatically.

## About the data

The sample viewer will load [MIL-STD-2525D symbol dictionary web style](https://arcgis.com/home/item.html?id=d815f3bdf6e6452bb8fd153b654c94ca) from ArcGIS Online before loading the sample. This ArcGIS Web Style is for use to build custom applications that incorporate the MIL-STD-2525D symbol dictionary. This style supports a configuration for modeling locations as ordered anchor points or full geometries.

A local XML file containing messages with MIL-STD-2525D fields for military symbology ([MIL-STD-2525D Messages 100.13.0](https://www.arcgis.com/home/item.html?id=8776cfc26eed4485a03de6316826384c)) is also used. This is downloaded from ArcGIS Online automatically.

## Tags

defense, military, situational awareness, tactical, visualization
