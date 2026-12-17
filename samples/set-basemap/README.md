# Set basemap

Change a map's basemap.

![Image of Set basemap sample](set-basemap.png)

## Use case

A basemap draws beneath all layers on a `Map` or `Scene` and is used to provide visual reference for the operational layers. Basemaps should be selected contextually. For example, in maritime applications, it would be more appropriate to use a basemap of the world's oceans as opposed to a basemap of the world's streets.

## How to use the sample

Open the sample and browse the basemap list shown in the bottom sheet. Tap a basemap to set it as the map's basemap. The map updates immediately to reflect the new style.

## How it works

1. Create a `Map` object with the `arcGISImagery` basemap style.
2. Display the map using the MapView composable from the ArcGIS Maps SDK for Kotlin Toolkit.
3. Load `BasemapStylesService` to retrieve the available basemap styles.
4. For each `BasemapStyleInfo` returned, create a `BasemapGalleryItem` and display them in the `BasemapGallery` Toolkit composable.
5. When BasemapGalleryItem is tapped, update the current map's basemap using:
    * `arcGISMap.setBasemap(Basemap(basemapStyleInfo.style))`

## Relevant API

* [ArcGISMap](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-arc-g-i-s-map/index.html)
* [Basemap](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-basemap/index.html)
* [BasemapGallery](https://developers.arcgis.com/kotlin/toolkit-api-reference/arcgis-maps-kotlin-toolkit/com.arcgismaps.toolkit.basemapgallery/-basemap-gallery.html)
* [BasemapGalleryItem](https://developers.arcgis.com/kotlin/toolkit-api-reference/arcgis-maps-kotlin-toolkit/com.arcgismaps.toolkit.basemapgallery/-basemap-gallery-item/index.html)
* [BasemapStyle](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-basemap-style/index.html)
* [BasemapStyleInfo](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-basemap-style-info/index.html)
* [BasemapStylesService](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-basemap-styles-service/index.html)
* [MapView](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-map-view/index.html)

## Additional information

Organizational basemaps are a `Portal` feature allowing organizations to specify basemaps for use throughout the organization. Customers expect that they will have access to their organization's standard basemap set when they connect to a `Portal`. Organizational basemaps are useful when certain basemaps are particularly relevant to the organization, or if the organization wants to make premium basemap content available to their workers.

This sample uses the `BasemapGallery` toolkit component, which requires the [ArcGIS Maps SDK for Kotlin Toolkit](https://github.com/Esri/arcgis-maps-sdk-kotlin-toolkit). The `BasemapGallery` toolkit component supports selecting 2D and 3D basemaps from any kind of source, such as ArcGIS Online, a user-defined portal, or a collection of Basemaps.

## Tags

basemap, map
