package com.example.weather.domain.model;

/** The provider has no city with this name. Returned to clients as HTTP 404. */
public class CityNotFoundException extends RuntimeException {

    public CityNotFoundException(String cityName) {
        super("City not found: " + cityName);
    }
}
