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
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pact consumer test for geocoding: we describe what we need from Open-Meteo, run the adapter
 * against Pact's mock server, and Pact writes the contract to src/test/resources/pacts.
 */
@ExtendWith(PactConsumerTestExt.class)
class OpenMeteoGeocodingConsumerPactTest {

    @Pact(consumer = "weather-aggregator", provider = "open-meteo-geocoding-api")
    V4Pact geocodingFound(PactDslWithProvider builder) {
        DslPart body = new PactDslJsonBody()
                .minArrayLike("results", 1)
                .stringType("name", "Timișoara")
                .numberType("latitude", 45.75372)
                .numberType("longitude", 21.22571)
                .closeArray();

        return builder
                .given("the city Timisoara is known to the geocoder")
                .uponReceiving("a geocoding search for Timisoara")
                .path("/v1/search")
                .query("name=Timisoara&count=1&language=en&format=json")
                .method("GET")
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(body)
                .toPact(V4Pact.class);
    }

    /**
     * Open-Meteo answers an unknown name with 200 and no "results" key at all, so the
     * consumer only requires a JSON object here. Requiring {@code "results": []} would be
     * an assumption the real provider breaks.
     */
    @Pact(consumer = "weather-aggregator", provider = "open-meteo-geocoding-api")
    V4Pact geocodingNotFound(PactDslWithProvider builder) {
        return builder
                .given("no city matches the search term")
                .uponReceiving("a geocoding search for an unknown city")
                .path("/v1/search")
                .query("name=Nowhereville&count=1&language=en&format=json")
                .method("GET")
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody())
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "geocodingFound")
    void resolveCity_whenGeocoderKnowsTheCity_mapsFirstResult(MockServer mockServer) {
        Optional<City> result = adapterPointedAt(mockServer).resolveCity("Timisoara");

        assertThat(result).isPresent();
        assertThat(result.get().name()).isEqualTo("Timișoara");
        assertThat(result.get().latitude()).isEqualTo(45.75372);
        assertThat(result.get().longitude()).isEqualTo(21.22571);
    }

    @Test
    @PactTestFor(pactMethod = "geocodingNotFound")
    void resolveCity_whenGeocoderHasNoResults_returnsEmpty(MockServer mockServer) {
        assertThat(adapterPointedAt(mockServer).resolveCity("Nowhereville")).isEmpty();
    }

    private static OpenMeteoAdapter adapterPointedAt(MockServer mockServer) {
        return new OpenMeteoAdapter(
                new ObjectMapper(), mockServer.getUrl(), mockServer.getUrl(), Duration.ofSeconds(5));
    }
}
