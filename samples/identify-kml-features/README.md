# Identify KML features

Show a callout with formatted content for a KML feature.

![Image of identify KML features](identify-kml-features.png)

## Use case

A user may wish to select a KML feature to view relevant information about it.

## How to use the sample

Tap a feature to identify it. Feature information will be displayed in a callout.

Note: the KML layer used in this sample contains a screen overlay. The screen overlay contains a legend and the logos for NOAA and the NWS. You cannot identify the screen overlay.

## How it works

1. Use the `onSingleTapConfirmed` modifier on `MapView` to get the screen point where a user tapped.
2. On tap:
* Call `MapViewProxy.identify(layer =.., screenCoordinate =.., tolerance =..)` passing in the `KMLLayer`, screen point, and tolerance.
* Await the result of the identify and then get the `KMLPlacemark` from the result.
* Create a callout at the calculated map point and populate the callout content with text from the placemark's `balloonContent`. NOTE: KML supports defining HTML for balloon content and may need to be converted from HTML to text.
* Show the callout.

Note: There are several types of KML features. This sample only identifies features of type `KMLPlacemark`.

## Relevant API

* [IdentifyLayerResult](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-identify-layer-result/index.html)
* [KmlLayer](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.layers/-kml-layer/index.html)
* [KmlPlacemark](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.kml/-kml-placemark/index.html)
* [MapViewProxy](https://developers.arcgis.com/kotlin/toolkit-api-reference/arcgis-maps-kotlin-toolkit/com.arcgismaps.toolkit.geoviewcompose/-map-view-proxy/index.html)

## About the data

This sample shows a forecast for [significant weather within the U.S. Regions](https://www.wpc.ncep.noaa.gov/kml/kmlproducts.php#sigwx) of severe thunderstorms, flooding, snowfall, and freezing rain are shown.

## Additional information

KML features can have rich HTML content, including images.

## Tags

Keyhole, KML, KMZ, NOAA, NWS, OGC, weather
