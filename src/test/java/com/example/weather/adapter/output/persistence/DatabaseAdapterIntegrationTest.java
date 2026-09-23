package com.example.weather.adapter.output.persistence;

import com.example.weather.domain.model.WeatherReading;
import com.example.weather.support.PostgresTestResource;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for DatabaseAdapter against a real PostgreSQL started by Testcontainers. No mocks.
 */
@QuarkusTest
@QuarkusTestResource(PostgresTestResource.class)
class DatabaseAdapterIntegrationTest {

    @Inject
    DatabaseAdapter adapter;

    @Test
    void save_persistsReading_andAssignsId() {
        String city = uniqueCity();
        WeatherReading saved = adapter.save(reading(city, 21.5, 10.0, "Clear sky", now()));

        assertThat(saved.id()).isNotNull();
        assertThat(saved.cityName()).isEqualTo(city);
        assertThat(saved.temperatureCelsius()).isEqualTo(21.5);
        assertThat(saved.windSpeedKmh()).isEqualTo(10.0);
        assertThat(saved.weatherDescription()).isEqualTo("Clear sky");
    }

    @Test
    void findByCity_returnsAllReadings_mostRecentFirst() {
        String city = uniqueCity();
        Instant older = now().minus(2, ChronoUnit.HOURS);
        Instant newer = now();

        adapter.save(reading(city, 10, 5, "Overcast", older));
        adapter.save(reading(city, 15, 8, "Clear sky", newer));

        List<WeatherReading> readings = adapter.findByCity(city);

        assertThat(readings).hasSize(2);
        assertThat(readings.get(0).fetchedAt()).isEqualTo(newer);
        assertThat(readings.get(1).fetchedAt()).isEqualTo(older);
    }

    @Test
    void findByCity_whenNoReadingsExist_returnsEmptyList() {
        assertThat(adapter.findByCity(uniqueCity())).isEmpty();
    }

    @Test
    void findLatestByCity_returnsMostRecentReadingOnly() {
        String city = uniqueCity();
        Instant older = now().minus(1, ChronoUnit.HOURS);
        Instant newer = now();

        adapter.save(reading(city, 10, 5, "Overcast", older));
        WeatherReading latest = adapter.save(reading(city, 18, 12, "Mainly clear", newer));

        Optional<WeatherReading> result = adapter.findLatestByCity(city);

        assertThat(result).isPresent();
        assertThat(result.get().id()).isEqualTo(latest.id());
        assertThat(result.get().fetchedAt()).isEqualTo(newer);
    }

    @Test
    void findByCity_matchesRegardlessOfCaseAndDiacritics() {
        String suffix = UUID.randomUUID().toString();
        adapter.save(reading("Timișoara-" + suffix, 20, 7, "Overcast", now()));

        assertThat(adapter.findByCity("timisoara-" + suffix)).hasSize(1);
        assertThat(adapter.findLatestByCity("TIMISOARA-" + suffix))
                .get().extracting(WeatherReading::cityName).isEqualTo("Timișoara-" + suffix);
    }

    @Test
    void findLatestByCity_whenNoReadingsExist_returnsEmpty() {
        assertThat(adapter.findLatestByCity(uniqueCity())).isEmpty();
    }

    private static WeatherReading reading(String city, double tempC, double windKmh,
                                           String description, Instant fetchedAt) {
        return WeatherReading.newReading(city, tempC, windKmh, description, fetchedAt);
    }

    private static String uniqueCity() {
        return "TestCity-" + UUID.randomUUID();
    }

    private static Instant now() {
        return Instant.now().truncatedTo(ChronoUnit.MICROS);
    }
}
