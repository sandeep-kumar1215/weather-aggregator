package com.example.weather.adapter.input.rest.dto;

import com.example.weather.domain.model.WeatherReading;

import java.time.Instant;

/** REST-facing representation of a {@link WeatherReading}. */
public record WeatherReadingResponse(
        Long id,
        String city,
        double temperatureCelsius,
        double windSpeedKmh,
        String weatherDescription,
        Instant fetchedAt) {

    public static WeatherReadingResponse from(WeatherReading reading) {
        return new WeatherReadingResponse(
                reading.id(),
                reading.cityName(),
                reading.temperatureCelsius(),
                reading.windSpeedKmh(),
                reading.weatherDescription(),
                reading.fetchedAt());
    }
}
