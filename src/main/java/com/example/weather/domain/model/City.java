package com.example.weather.domain.model;

/** A city resolved to coordinates by the weather provider. */
public record City(String name, double latitude, double longitude) {

    public City {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("City name must not be blank");
        }
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude out of range: " + latitude);
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude out of range: " + longitude);
        }
    }
}
