# Show viewshed calculated from geoprocessing task

Calculate a viewshed using a geoprocessing service, in this case showing what parts of a landscape are visible from points on mountainous terrain.

![Image of show viewshed calculated from geoprocessing task](show-viewshed-calculated-from-geoprocessing-task.png)

## Use case

A viewshed is used to highlight what is visible from a given point. A viewshed could be created to show what a hiker might be able to see from a given point at the top of a mountain. Equally, a viewshed could also be created from a point representing the maximum height of a proposed wind turbine to see from what areas the turbine would be visible.

Note: This analysis requires a geoprocessing service endpoint in a connected environment and processing times may vary depending on connection speeds. If fast, offline analysis is required, consider using a `ViewshedFunction` to perform a viewshed instead.

## How to use the sample

Click the map to see all areas visible from that point within a 15km radius. Clicking on an elevated and unobstructed area will highlight a larger part of the surrounding landscape. It may take a few seconds for the task to run and send back the results.

## How it works

1. Create a `GeoprocessingTask` object with the URL set to a geoprocessing service endpoint.
2. Create a `FeatureCollectionTable` object and add a new `Feature` object whose geometry is the viewshed's observer `Point`.
3. Make a `GeoprocessingParameters` and pass in the `GeoprocessingFeatures` table which contains the observation point as an `input` parameter.
4. Use the geoprocessing task to create a `GeoprocessingJob` object with the parameters.
5. Start the job and wait for it to complete and return a `GeoprocessingResult` object.
6. Get the resulting `GeoprocessingFeatures` object.
7. Iterate through the viewshed `GeoprocessingFeatures` to use their geometry or display the geometry in a new `Graphic` object.

## Relevant API

* [FeatureCollectionTable](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.data/-feature-collection-table/index.html)
* [GeoprocessingFeatures](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.tasks.geoprocessing.geoprocessingparameters/-geoprocessing-features/index.html)
* [GeoprocessingJob](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.tasks.geoprocessing/-geoprocessing-job/index.html)
* [GeoprocessingParameters](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.tasks.geoprocessing/-geoprocessing-parameters/index.html)
* [GeoprocessingResult](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.tasks.geoprocessing/-geoprocessing-result/index.html)
* [GeoprocessingTask](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.tasks.geoprocessing/-geoprocessing-task/index.html)

## Tags

geoprocessing, heat map, heatmap, viewshed
