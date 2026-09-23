package com.example.weather.domain.model;

/** The call to the weather provider failed (network, timeout, bad response). Returned as HTTP 502. */
public class WeatherProviderException extends RuntimeException {

    public WeatherProviderException(String message) {
        super(message);
    }

    public WeatherProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}
