# Monitor changes to map load status

Determine the map's load status which can be: `NotLoaded`, `FailedToLoad`, `Loading`, `Loaded`.

![Image of monitor changes to map load status](monitor-changes-to-map-load-status.png)

## Use case

Knowing the map's load state may be required before subsequent actions can be executed.

## How to use the sample

Click on the button to reload the ArcGISMap. The load status of the ArcGISMap will be displayed on screen.

## How it works

The `LoadStatus` is `Loaded` when any of the following criteria are met:

* The map has a valid spatial reference.
* The map has an initial viewpoint.
* One of the map's predefined layers has been created.

## Relevant API

* [ArcGISMap](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-arc-g-i-s-map/index.html)
* [LoadStatus](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps/-load-status/index.html)
* [MapView](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-map-view/index.html)

## Tags

load status, loadable pattern, map
