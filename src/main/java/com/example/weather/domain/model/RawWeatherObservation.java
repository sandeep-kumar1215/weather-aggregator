package com.example.weather.domain.model;

/** Current conditions as the provider reports them, before the weather code is translated. */
public record RawWeatherObservation(double temperatureCelsius, double windSpeedKmh, int weatherCode) {
}
