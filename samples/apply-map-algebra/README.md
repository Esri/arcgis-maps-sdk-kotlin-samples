# Apply map algebra

Apply map algebra to an elevation raster to floor, mask, and categorize the elevation values into discrete integer-based categories.

![Apply map algebra sample](apply-map-algebra.png)

## Use case

Categorizing raster data, such as elevation values, into distinct categories is a common spatial analysis workflow. This often involves applying threshold‑based logic or algebraic expressions to transform continuous numeric fields into discrete, integer‑based categories suitable for downstream analytical or computational operations. These operations can be specified and applied using map algebra.

## How to use the sample

When the sample opens, it displays the source elevation raster. Tap the **Categorize** button to generate a raster with three distinct ice age related geomorphological categories (raised shore line areas in blue, ice free high ground in brown and areas covered by ice in teal). After processing completes, switch between the map algebra results raster and the original elevation raster.

## How it works

1. Create a `ContinuousField` from a raster file.
2. Create a `ContinuousFieldFunction` from the continuous field, using `ContinuousFieldSupplier`, and mask values below sea level.
3. Round elevation values down to the lowest 10-meter interval with map algebra operators
   `floor(continuousFieldFunction / 10f) * 10f`, and then convert the result to a `DiscreteFieldFunction` with
   `.toDiscreteFieldFunction`.
4. Create `BooleanFieldFunction`s for each category by defining a range with map algebra operators such as
   `isGreaterThanOrEqualTo`, `and`, and `isLessThan`.
5. Create a new `DiscreteField` by chaining `replaceIf` operations into discrete category values and evaluating the result with `evaluate`.
6. Export the discrete field to files with `exportToFiles` and create a `Raster` with the result. Use it to create
   a `RasterLayer`.
7. Apply a `ColormapRenderer` to the raster and display it in the map view.

## Relevant API

* [BooleanFieldFunction](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis/-boolean-field-function/index.html)
* [Colormap](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology.raster/-colormap/index.html)
* [ColormapRenderer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology.raster/-colormap-renderer/index.html)
* [ColorRamp](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology.raster/-color-ramp/index.html)
* [ContinuousField](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis/-continuous-field/index.html)
* [ContinuousFieldFunction](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis/-continuous-field-function/index.html)
* [ContinuousFieldSupplier](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis/-continuous-field-supplier/index.html)
* [DiscreteField](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis/-discrete-field/index.html)
* [DiscreteFieldFunction](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis/-discrete-field-function/index.html)
* [Raster](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.raster/-raster/index.html)
* [RasterLayer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.layers/-raster-layer/index.html)
* [StretchRenderer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology.raster/-stretch-renderer/index.html)

## Offline data

This sample uses [elevation raster data](https://www.arcgis.com/home/item.html?id=aa97788593e34a32bcaae33947fdc271). It is downloaded from ArcGIS Online automatically.

## About the data

The sample uses a [10m resolution digital terrain elevation raster of the Isle of Arran, Scotland](https://www.arcgis.com/home/item.html?id=aa97788593e34a32bcaae33947fdc271) (Data Copyright Scottish Government and SEPA (2014)).

## Additional information

This sample requires an ArcGIS Maps SDK Analysis extension license key. Without this license, the map algebra analysis will fail at runtime.

## Tags

elevation, map algebra, raster, spatial analysis, terrain
