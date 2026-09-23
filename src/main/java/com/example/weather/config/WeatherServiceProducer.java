package com.example.weather.config;

import com.example.weather.domain.port.input.FetchWeatherUseCase;
import com.example.weather.domain.port.output.WeatherProviderPort;
import com.example.weather.domain.port.output.WeatherRepositoryPort;
import com.example.weather.domain.service.WeatherService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

/**
 * Creates WeatherService for CDI, so the service itself needs no Quarkus annotations.
 * Same idea as a Spring @Bean method.
 */
public class WeatherServiceProducer {

    @Produces
    @ApplicationScoped
    public FetchWeatherUseCase fetchWeatherUseCase(WeatherProviderPort provider, WeatherRepositoryPort repository) {
        return new WeatherService(provider, repository);
    }
}
