# Control map algebra inputs with float suppliers

Use float suppliers to dynamically update numeric inputs to a map algebra expression and automatically refresh analysis results as input values change.

![Control map algebra inputs with float suppliers sample](control-map-algebra-inputs-with-float-suppliers.png)

## Use case

Many spatial analysis workflows rely on numeric parameters that control how data is filtered, classified, or evaluated. As users adjust these parameters, analysis results often need to be updated repeatedly to explore different scenarios. Float suppliers allow numeric inputs to be changed dynamically, enabling map algebra expressions to refresh automatically without rebuilding the analysis each time a value changes.

## How to use the sample

When the sample opens, the map shows the result of a slope analysis which displays slopes between 0 to 10 degrees. This range shows gentle hills and flatter areas such as roads and man-made structures in dark purple. Open the **Settings** pane and drag the range slider handles to adjust the minimum and maximum slope values between 0 and 85 degrees (the maximum slope value of the data). The analysis updates automatically to show only slopes within the selected range. An indicator in the settings pane shows when the analysis is updating. The slope results are drawn on top of an elevation field which is rendered with a surface color ramp to provide context for the data. Green areas represent lower lying terrain, and brown to white reflects higher elevations.

## How it works

1. Create a `ContinuousField` from an elevation raster file using `ContinuousField.createFromFiles`.
2. Create a `ContinuousFieldFunction` from the continuous field using `ContinuousFieldSupplier`.
3. Derive a `slope` function from the continuous field function.
4. Create two `FloatSupplier` instances and set their `value` properties to the initial minimum and maximum slope values.
5. Create a `BooleanFieldFunction` based on the minimum and maximum slope suppliers. Use the map algebra functions `isGreaterThanOrEqualTo` and `isLessThanOrEqualTo` with the `FloatSupplier` instances as inputs, and combine them using the infix function `and`.
6. Apply the boolean selection to the slope function using `mask` to retain only slopes within the selected range.
7. Create a `FieldAnalysis` for the masked slope function using the `FieldAnalysis` constructor that takes a `ContinuousFieldFunction` and a `StretchRenderer`.
8. Add the field analysis to an `AnalysisOverlay` and add the overlay to the map view.
9. Update the float suppliers' `value` properties to update the analysis result dynamically.

## Relevant API

* [AnalysisOverlay](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-analysis-overlay/index.html)
* [BooleanFieldFunction](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis/-boolean-field-function/index.html)
* [ColorRamp](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology.raster/-color-ramp/index.html)
* [ContinuousField](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis/-continuous-field/index.html)
* [ContinuousFieldFunction](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis/-continuous-field-function/index.html)
* [ContinuousFieldSupplier](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis/-continuous-field-supplier/index.html)
* [FieldAnalysis](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis.interactive/-field-analysis/index.html)
* [FloatSupplier](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.analysis/-float-supplier/index.html)
* [StretchRenderer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology.raster/-stretch-renderer/index.html)

## Offline data

The sample uses a [1m resolution digital terrain elevation raster of the area over Méribel](https://www.arcgis.com/home/item.html?id=e8fe90cd623b48dfa683f448bef65e70), in the French Alps. It is downloaded from ArcGIS Online automatically. The spatial reference of the data is UTM32N.

## Tags

elevation, map algebra, raster, slope, spatial analysis, terrain
