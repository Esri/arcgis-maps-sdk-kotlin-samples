# Apply hillshade renderer to raster

Apply a hillshade renderer to a raster.

![Image of apply hillshade renderer to raster](apply-hillshade-renderer-to-raster.png)

## Use case

To monitor coastal erosion, an environmental agency could analyze images of a specific area captured over a longer period of time while applying hillshade renderers for comparison.

## How to use the sample

Choose and adjust the settings to update the hillshade renderer on the raster layer. The sample allows you to change the Altitude, Azimuth, and Slope Type.

## How it works

1. Create a `Raster` from a grayscale raster file.
2. Create a `RasterLayer` from the raster.
3. Create a `Basemap` from the raster layer and set it to the map.
4. Create a `HillshadeRenderer`, specifying the slope type and other properties, `HillshadeRenderer.create(...)`.
5. Set the hillshade renderer to be used on the raster layer with `RasterLayer.renderer`.

## Relevant API

* [Basemap](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping/-basemap/index.html)
* [HillshadeRenderer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.symbology.raster/-hillshade-renderer/index.html)
* [Raster](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.raster/-raster/index.html)
* [RasterLayer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.layers/-raster-layer/index.html)

## Offline data

This sample uses [elevation raster data](https://www.arcgis.com/home/item.html?id=134d60f50e184e8fa56365f44e5ce3fb). It is downloaded from ArcGIS Online automatically.

## Tags

altitude, angle, azimuth, raster, slope, visualization
