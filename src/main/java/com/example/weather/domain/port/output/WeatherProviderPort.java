package com.example.weather.domain.port.output;

import com.example.weather.domain.model.City;
import com.example.weather.domain.model.RawWeatherObservation;

import java.util.Optional;

/**
 * Output port: what the application needs from a weather provider.
 * Implementations throw WeatherProviderException when the call itself fails.
 */
public interface WeatherProviderPort {

    /** Empty if the provider has no city with this name. */
    Optional<City> resolveCity(String cityName);

    RawWeatherObservation getCurrentWeather(City city);
}
