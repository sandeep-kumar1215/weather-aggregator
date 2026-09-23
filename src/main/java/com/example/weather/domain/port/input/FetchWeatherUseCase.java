package com.example.weather.domain.port.input;

import com.example.weather.domain.model.WeatherReading;

import java.util.List;
import java.util.Optional;

/** Input port: what the outside world (here, the REST API) can ask the application to do. */
public interface FetchWeatherUseCase {

    /** Looks up the city, gets its current weather, saves it and returns the saved reading. */
    WeatherReading fetchAndStore(String cityName);

    /** All saved readings for a city, most recent first. */
    List<WeatherReading> getReadings(String cityName);

    Optional<WeatherReading> getLatestReading(String cityName);
}
