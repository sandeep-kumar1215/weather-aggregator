package com.example.weather.domain.model;

import java.time.Instant;
import java.util.Objects;

/** One stored weather reading. {@code id} is null until the reading has been saved. */
public record WeatherReading(Long id,
                             String cityName,
                             double temperatureCelsius,
                             double windSpeedKmh,
                             String weatherDescription,
                             Instant fetchedAt) {

    public WeatherReading {
        if (cityName == null || cityName.isBlank()) {
            throw new IllegalArgumentException("City name must not be blank");
        }
        if (weatherDescription == null || weatherDescription.isBlank()) {
            throw new IllegalArgumentException("Weather description must not be blank");
        }
        Objects.requireNonNull(fetchedAt, "fetchedAt must not be null");
    }

    public static WeatherReading newReading(String cityName, double temperatureCelsius, double windSpeedKmh,
                                            String weatherDescription, Instant fetchedAt) {
        return new WeatherReading(null, cityName, temperatureCelsius, windSpeedKmh, weatherDescription, fetchedAt);
    }

    public WeatherReading withId(Long newId) {
        return new WeatherReading(newId, cityName, temperatureCelsius, windSpeedKmh, weatherDescription, fetchedAt);
    }
}
