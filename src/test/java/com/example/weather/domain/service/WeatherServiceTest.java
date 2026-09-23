package com.example.weather.domain.service;

import com.example.weather.domain.model.City;
import com.example.weather.domain.model.CityNotFoundException;
import com.example.weather.domain.model.RawWeatherObservation;
import com.example.weather.domain.model.WeatherProviderException;
import com.example.weather.domain.model.WeatherReading;
import com.example.weather.domain.port.output.WeatherProviderPort;
import com.example.weather.domain.port.output.WeatherRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for WeatherService. Both ports are Mockito mocks: no Quarkus, no database, no HTTP.
 */
@ExtendWith(MockitoExtension.class)
class WeatherServiceTest {

    @Mock
    WeatherProviderPort provider;

    @Mock
    WeatherRepositoryPort repository;

    WeatherService service;

    @BeforeEach
    void setUp() {
        service = new WeatherService(provider, repository);
    }

    @Test
    void fetchAndStore_resolvesCity_fetchesWeather_translatesCode_andPersists() {
        City timisoara = new City("Timisoara", 45.75, 21.23);
        when(provider.resolveCity("Timisoara")).thenReturn(Optional.of(timisoara));
        when(provider.getCurrentWeather(timisoara))
                .thenReturn(new RawWeatherObservation(22.4, 14.2, 3)); // code 3 -> Overcast

        // repository echoes back the saved reading with an id assigned
        when(repository.save(any(WeatherReading.class)))
                .thenAnswer(inv -> ((WeatherReading) inv.getArgument(0)).withId(1L));

        WeatherReading result = service.fetchAndStore("Timisoara");

        ArgumentCaptor<WeatherReading> captor = ArgumentCaptor.forClass(WeatherReading.class);
        verify(repository).save(captor.capture());
        WeatherReading persisted = captor.getValue();

        assertThat(persisted.cityName()).isEqualTo("Timisoara");
        assertThat(persisted.temperatureCelsius()).isEqualTo(22.4);
        assertThat(persisted.windSpeedKmh()).isEqualTo(14.2);
        assertThat(persisted.weatherDescription()).isEqualTo("Overcast");
        assertThat(persisted.fetchedAt()).isNotNull();

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.weatherDescription()).isEqualTo("Overcast");
    }

    @Test
    void fetchAndStore_whenCityCannotBeResolved_throwsCityNotFound_andNeverPersists() {
        when(provider.resolveCity("Nowhereville")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.fetchAndStore("Nowhereville"))
                .isInstanceOf(CityNotFoundException.class)
                .hasMessageContaining("Nowhereville");

        verify(repository, never()).save(any());
    }

    @Test
    void fetchAndStore_whenProviderFails_propagatesProviderException_andNeverPersists() {
        City berlin = new City("Berlin", 52.52, 13.41);
        when(provider.resolveCity("Berlin")).thenReturn(Optional.of(berlin));
        when(provider.getCurrentWeather(berlin))
                .thenThrow(new WeatherProviderException("Open-Meteo returned 503"));

        assertThatThrownBy(() -> service.fetchAndStore("Berlin"))
                .isInstanceOf(WeatherProviderException.class)
                .hasMessageContaining("503");

        verify(repository, never()).save(any());
    }

    @Test
    void getReadings_delegatesToRepository_mostRecentFirst() {
        WeatherReading older = new WeatherReading(1L, "Paris", 10, 5, "Clear sky",
                Instant.parse("2024-06-01T10:00:00Z"));
        WeatherReading newer = new WeatherReading(2L, "Paris", 12, 6, "Overcast",
                Instant.parse("2024-06-01T14:00:00Z"));
        when(repository.findByCity("Paris")).thenReturn(List.of(newer, older));

        List<WeatherReading> readings = service.getReadings("Paris");

        assertThat(readings).containsExactly(newer, older);
    }

    @Test
    void getLatestReading_delegatesToRepository() {
        WeatherReading latest = new WeatherReading(2L, "Paris", 12, 6, "Overcast",
                Instant.parse("2024-06-01T14:00:00Z"));
        when(repository.findLatestByCity("Paris")).thenReturn(Optional.of(latest));

        Optional<WeatherReading> result = service.getLatestReading("Paris");

        assertThat(result).contains(latest);
    }
}
