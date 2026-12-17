# Set spatial reference

Specify a map's spatial reference.

![Image of set spatial reference](set-spatial-reference.png)

## Use case

Choosing the correct spatial reference is important for ensuring accurate projection of data points to a map.

## How to use the sample

Pan and zoom around the map. Observe how the map is displayed using the World Bonne spatial reference.

## How it works

1. Instantiate an `ArcGISMap` object using a spatial reference e.g. `ArcGISMap(SpatialReference(54024))`.
2. Instantiate a `Basemap` object using an `ArcGISMapImageLayer` object.
3. Set the base map to the map.
4. Set the map to the `MapView`.

The ArcGIS map image layer will now use the spatial reference set to the ArcGIS map (World Bonne (WKID: 54024)) and not it's default spatial reference.

## Relevant API

* [ArcGISMap](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-arc-g-i-s-map/index.html)
* [ArcGISMapImageLayer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.layers/-arc-g-i-s-map-image-layer/index.html)
* [Basemap](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-basemap/index.html)
* [MapView](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-map-view/index.html)
* [SpatialReference](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.geometry/-spatial-reference/index.html)

## Additional information

Operational layers will automatically project to this spatial reference when possible.

## Tags

project, WKID
