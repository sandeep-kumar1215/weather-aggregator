package com.example.weather.adapter.output.persistence;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;

/** Database row for one reading. Only the persistence adapter uses this class. */
@Entity
@Table(name = "weather_reading",
        indexes = @Index(name = "idx_weather_reading_city_key_fetched_at", columnList = "city_key, fetched_at"))
public class PanacheReadingEntity extends PanacheEntity {

    @Column(name = "city_name", nullable = false)
    public String cityName;

    // CityKey.of(cityName): used for lookups, so "timisoara" finds "Timișoara".
    @Column(name = "city_key", nullable = false)
    public String cityKey;

    @Column(name = "temperature_celsius", nullable = false)
    public double temperatureCelsius;

    @Column(name = "wind_speed_kmh", nullable = false)
    public double windSpeedKmh;

    @Column(name = "weather_description", nullable = false)
    public String weatherDescription;

    @Column(name = "fetched_at", nullable = false)
    public Instant fetchedAt;
}
