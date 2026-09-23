package com.example.weather.domain.service;

import com.example.weather.domain.model.City;
import com.example.weather.domain.model.CityNotFoundException;
import com.example.weather.domain.model.RawWeatherObservation;
import com.example.weather.domain.model.WeatherReading;
import com.example.weather.domain.model.WmoWeatherCode;
import com.example.weather.domain.port.input.FetchWeatherUseCase;
import com.example.weather.domain.port.output.WeatherProviderPort;
import com.example.weather.domain.port.output.WeatherRepositoryPort;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

/**
 * The application logic. Plain Java with no framework annotations: it only knows the two
 * output ports, and config/WeatherServiceProducer creates it.
 */
public class WeatherService implements FetchWeatherUseCase {

    private final WeatherProviderPort provider;
    private final WeatherRepositoryPort repository;
    private final Clock clock;

    public WeatherService(WeatherProviderPort provider, WeatherRepositoryPort repository) {
        this(provider, repository, Clock.systemUTC());
    }

    // Tests can pass a fixed clock.
    public WeatherService(WeatherProviderPort provider, WeatherRepositoryPort repository, Clock clock) {
        this.provider = provider;
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public WeatherReading fetchAndStore(String cityName) {
        City city = provider.resolveCity(cityName)
                .orElseThrow(() -> new CityNotFoundException(cityName));

        RawWeatherObservation observation = provider.getCurrentWeather(city);

        WeatherReading reading = WeatherReading.newReading(
                city.name(),
                observation.temperatureCelsius(),
                observation.windSpeedKmh(),
                WmoWeatherCode.describe(observation.weatherCode()),
                clock.instant());

        return repository.save(reading);
    }

    @Override
    public List<WeatherReading> getReadings(String cityName) {
        return repository.findByCity(cityName);
    }

    @Override
    public Optional<WeatherReading> getLatestReading(String cityName) {
        return repository.findLatestByCity(cityName);
    }
}
