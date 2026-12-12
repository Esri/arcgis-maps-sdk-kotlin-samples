# Update labels and symbols to scale for visual accessibility

Scale feature labels and symbols according to the system text-size setting.

![update-labels-and-symbols-to-scale-for-visual-accessibility.png](update-labels-and-symbols-to-scale-for-visual-accessibility.png)

## Use case

Use this pattern to improve map readability for users who increase text size in their operating system’s accessibility settings. Enable GeoView.UseSystemTextScale to scale feature labels automatically. To scale feature symbols, subscribe to system text-size changes and apply the reported scaling factor to the symbol sizes.

## How to use the sample

Change the text size in the operating system's accessibility settings to see the restaurant labels and symbols resize. Use Open system text-size settings on Windows or Android. On iOS, open Settings > Accessibility > Display & Text Size > Larger Text.

Clear Apply system text size to labels to stop labels from following the system text size, then select it again to restore system text scaling. Restaurant symbols continue to follow the system text size independently of this setting. The legend and current values show how labels and symbols are scaled.

Select a restaurant to show its name and WGS 84 coordinates in a callout. Select elsewhere to clear the callout.

See [official doc](https://support.google.com/accessibility/android) for specific device instructions.

## How it works

1. Create a `Map` and add a `FeatureLayer`.
2. Create a `SimpleMarkerSymbol` and apply it to the feature layer with a `SimpleRenderer`.
3. Load the feature layer, then add a `LabelDefinition` with a `TextSymbol`.
4. To scale labels, enable `GeoView.UseSystemTextScale`.
5. To scale symbols, read `UISettings.TextScaleFactor` and observe `UISettings.TextScaleFactorChanged`.
6. Use the checkbox to toggle system text scaling for labels without changing symbol scaling.
7. Identify a restaurant with `IdentifyLayerAsync` and show its name and WGS 84 coordinates in a callout.

## Relevant API

* [GeoView.useSystemTextScale](https://developers.arcgis.com/kotlin/api-reference/arcgis-maps-kotlin/com.arcgismaps.mapping.view/-geo-view/use-system-text-scale.html)

## About the data

This sample uses a Redlands restaurants feature layer covering food establishments in Redlands, California. Each feature represents a single restaurant.

## Additional information

On WPF, use GeoView.UseSystemTextScale to control system text scaling for feature labels. Use UISettings.TextScaleFactor and UISettings.TextScaleFactorChanged to scale symbols and respond to Windows text-size changes.

## Tags

accessibility, label, readability, scale, symbol, text, visual impairment
