package com.example.weather.domain.port.output;

import com.example.weather.domain.model.WeatherReading;

import java.util.List;
import java.util.Optional;

/** Output port: where readings are saved. Cities are matched using {@link com.example.weather.domain.model.CityKey}. */
public interface WeatherRepositoryPort {

    /** Saves a new reading and returns it with its id. */
    WeatherReading save(WeatherReading reading);

    /** Most recent first; empty list if none. */
    List<WeatherReading> findByCity(String cityName);

    Optional<WeatherReading> findLatestByCity(String cityName);
}
