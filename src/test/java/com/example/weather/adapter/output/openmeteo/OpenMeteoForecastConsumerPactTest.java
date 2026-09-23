package com.example.weather.adapter.output.openmeteo;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.DslPart;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import com.example.weather.domain.model.City;
import com.example.weather.domain.model.RawWeatherObservation;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pact consumer test for the forecast: only the three current_weather fields we read.
 * numberType, not decimalType, because Open-Meteo sends whole values like 16.0.
 */
@ExtendWith(PactConsumerTestExt.class)
class OpenMeteoForecastConsumerPactTest {

    private static final City TIMISOARA = new City("Timișoara", 45.75372, 21.22571);

    @Pact(consumer = "weather-aggregator", provider = "open-meteo-forecast-api")
    V4Pact currentWeather(PactDslWithProvider builder) {
        DslPart body = new PactDslJsonBody()
                .object("current_weather")
                .numberType("temperature", 22.4)
                .numberType("windspeed", 14.2)
                .integerType("weathercode", 3)
                .closeObject();

        return builder
                .given("Open-Meteo has a current observation for the given coordinates")
                .uponReceiving("a current weather request for Timisoara's coordinates")
                .path("/v1/forecast")
                .query("latitude=45.75372&longitude=21.22571&current_weather=true&wind_speed_unit=kmh")
                .method("GET")
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(body)
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "currentWeather")
    void getCurrentWeather_mapsTemperatureWindAndWeatherCode(MockServer mockServer) {
        OpenMeteoAdapter adapter = new OpenMeteoAdapter(
                new ObjectMapper(), mockServer.getUrl(), mockServer.getUrl(), Duration.ofSeconds(5));

        RawWeatherObservation observation = adapter.getCurrentWeather(TIMISOARA);

        assertThat(observation.temperatureCelsius()).isEqualTo(22.4);
        assertThat(observation.windSpeedKmh()).isEqualTo(14.2);
        assertThat(observation.weatherCode()).isEqualTo(3);
    }
}
