package com.example.weather.domain.model;

import java.util.Map;

/** Maps WMO weather codes to text, e.g. 3 -> "Overcast". Table: https://open-meteo.com/en/docs#weathervariables */
public final class WmoWeatherCode {

    private static final Map<Integer, String> DESCRIPTIONS = Map.ofEntries(
            Map.entry(0, "Clear sky"),
            Map.entry(1, "Mainly clear"),
            Map.entry(2, "Partly cloudy"),
            Map.entry(3, "Overcast"),
            Map.entry(45, "Fog"),
            Map.entry(48, "Depositing rime fog"),
            Map.entry(51, "Drizzle: light"),
            Map.entry(53, "Drizzle: moderate"),
            Map.entry(55, "Drizzle: dense"),
            Map.entry(56, "Freezing drizzle: light"),
            Map.entry(57, "Freezing drizzle: dense"),
            Map.entry(61, "Rain: slight"),
            Map.entry(63, "Rain: moderate"),
            Map.entry(65, "Rain: heavy"),
            Map.entry(66, "Freezing rain: light"),
            Map.entry(67, "Freezing rain: heavy"),
            Map.entry(71, "Snow fall: slight"),
            Map.entry(73, "Snow fall: moderate"),
            Map.entry(75, "Snow fall: heavy"),
            Map.entry(77, "Snow grains"),
            Map.entry(80, "Rain showers: slight"),
            Map.entry(81, "Rain showers: moderate"),
            Map.entry(82, "Rain showers: violent"),
            Map.entry(85, "Snow showers: slight"),
            Map.entry(86, "Snow showers: heavy"),
            Map.entry(95, "Thunderstorm: slight or moderate"),
            Map.entry(96, "Thunderstorm with slight hail"),
            Map.entry(99, "Thunderstorm with heavy hail")
    );

    private static final String UNKNOWN = "Unknown";

    private WmoWeatherCode() {
    }

    /** Human-readable description for a weather code, or "Unknown" if unmapped. */
    public static String describe(int code) {
        return DESCRIPTIONS.getOrDefault(code, UNKNOWN);
    }
}
