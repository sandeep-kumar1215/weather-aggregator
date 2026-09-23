package com.example.weather.adapter.output.persistence;

import com.example.weather.domain.model.CityKey;
import com.example.weather.domain.model.WeatherReading;
import com.example.weather.domain.port.output.WeatherRepositoryPort;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

/** Saves and loads readings with Hibernate Panache. Converts between the domain WeatherReading and the database entity. */
@ApplicationScoped
public class DatabaseAdapter implements WeatherRepositoryPort {

    // id breaks ties between readings saved in the same instant.
    private static final Sort ORDER_MOST_RECENT_FIRST = Sort.by("fetchedAt").descending().and("id").descending();

    @Override
    @Transactional
    public WeatherReading save(WeatherReading reading) {
        PanacheReadingEntity entity = toEntity(reading);
        entity.persist();
        return toDomain(entity);
    }

    @Override
    public List<WeatherReading> findByCity(String cityName) {
        return PanacheReadingEntity
                .find("cityKey", ORDER_MOST_RECENT_FIRST, CityKey.of(cityName))
                .<PanacheReadingEntity>list()
                .stream()
                .map(DatabaseAdapter::toDomain)
                .toList();
    }

    @Override
    public Optional<WeatherReading> findLatestByCity(String cityName) {
        return PanacheReadingEntity
                .find("cityKey", ORDER_MOST_RECENT_FIRST, CityKey.of(cityName))
                .<PanacheReadingEntity>firstResultOptional()
                .map(DatabaseAdapter::toDomain);
    }

    private static PanacheReadingEntity toEntity(WeatherReading reading) {
        PanacheReadingEntity entity = new PanacheReadingEntity();
        entity.cityName = reading.cityName();
        entity.cityKey = CityKey.of(reading.cityName());
        entity.temperatureCelsius = reading.temperatureCelsius();
        entity.windSpeedKmh = reading.windSpeedKmh();
        entity.weatherDescription = reading.weatherDescription();
        entity.fetchedAt = reading.fetchedAt();
        return entity;
    }

    private static WeatherReading toDomain(PanacheReadingEntity entity) {
        return new WeatherReading(
                entity.id,
                entity.cityName,
                entity.temperatureCelsius,
                entity.windSpeedKmh,
                entity.weatherDescription,
                entity.fetchedAt);
    }
}
