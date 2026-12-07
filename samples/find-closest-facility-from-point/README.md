# Find closest facility from point

Find a route to the closest facility from a location.

![Image of Find Closest Facility from Point](find-closest-facility-from-point.png)

## Use case

Quickly and accurately determining the most efficient route between a location and a facility is a frequently encountered task. For example, a paramedic may need to know which hospital in the vicinity offers the possibility of getting an ambulance patient critical medical care in the shortest amount of time. Solving for the closest hospital to the ambulance's location using an impedance of "travel time" would provide this information.

## How to use the sample

Tap near any of the hospitals and a route will be displayed from that tapped location to the nearest hospital.

## How it works

1. Create a `ClosestFacilityTask` using an URL from an online network analysis service.
2. Get `ClosestFacilityParameters` from task, `closestFacilityTask.createDefaultParameters()`.
3. Add the list of facilities to parameters, `closestFacilityParameters.setFacilities(facilitiesList)`.
4. Add the incident to parameters, `closestFacilityParameters.setIncidents(listOf(incidentPoint))`.
5. Get `ClosestFacilityResult` from solving task with parameters, `closestFacilityTask.solveClosestFacility(closestFacilityParameters)`.
6. Get index list of closet facilities to incident, `closestFacilityResult.getRankedFacilityIndexes(incidentIndex)`.
7. Get index of closest facility, `rankedFacilitiesList[0]`.
8. Find closest facility route, `closestFacilityResult.getRoute(closestFacilityIndex, incidentIndex)`.
9. Display route to `MapView`:
   * Create `Graphic` from route geometry, `Graphic(geometry = route?.routeGeometry, symbol = routeSymbol)`.
   * Add graphic to a `GraphicsOverlay` and add it to the MapView's graphic overlays collection.

## Relevant API

* [ClosestFacilityParameters](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.tasks.networkanalysis/-closest-facility-parameters/index.html)
* [ClosestFacilityResult](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.tasks.networkanalysis/-closest-facility-result/index.html)
* [ClosestFacilityRoute](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.tasks.networkanalysis/-closest-facility-route/index.html)
* [ClosestFacilityTask](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.tasks.networkanalysis/-closest-facility-task/index.html)
* [Facility](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.tasks.networkanalysis/-facility/index.html)
* [Graphic](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-graphic/index.html)
* [GraphicsOverlay](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-graphics-overlay/index.html)
* [Incident](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.tasks.networkanalysis/-incident/index.html)
* [MapView](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-map-view/index.html)

## Additional information

This sample uses the GeoView-Compose Toolkit module to be able to implement a composable MapView.

## Tags

geoview-compose, incident, network analysis, route, search
