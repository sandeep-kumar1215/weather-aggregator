package com.example.weather.support;

import com.github.tomakehurst.wiremock.client.WireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;

/**
 * WireMock stubs for Open-Meteo, shared by the component tests and the Cucumber steps.
 * The WireMock port comes from a system property, which also works from the Cucumber classloader.
 */
public final class OpenMeteoStubs {

    private OpenMeteoStubs() {
    }

    private static void configure() {
        String port = System.getProperty(WireMockOpenMeteoResource.PORT_PROPERTY);
        if (port == null) {
            throw new IllegalStateException(
                    "WireMock port not set — is WireMockOpenMeteoResource active for this test?");
        }
        WireMock.configureFor("localhost", Integer.parseInt(port));
    }

    public static void reset() {
        configure();
        WireMock.reset();
    }

    public static void stubGeocodingFound(String cityName, String resolvedName, double lat, double lon) {
        configure();
        WireMock.stubFor(get(urlPathEqualTo("/v1/search"))
                .withQueryParam("name", equalTo(cityName))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"results":[{"name":"%s","latitude":%s,"longitude":%s}]}
                                """.formatted(resolvedName, lat, lon))));
    }

    /** Like the real API: an unknown name is a 200 with no "results" key at all. */
    public static void stubGeocodingNotFound(String cityName) {
        configure();
        WireMock.stubFor(get(urlPathEqualTo("/v1/search"))
                .withQueryParam("name", equalTo(cityName))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"generationtime_ms\":0.5}")));
    }

    public static void stubForecast(double lat, double lon, double temperature, double windSpeed, int weatherCode) {
        configure();
        WireMock.stubFor(get(urlPathEqualTo("/v1/forecast"))
                .withQueryParam("latitude", equalTo(String.valueOf(lat)))
                .withQueryParam("longitude", equalTo(String.valueOf(lon)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"current_weather":{"temperature":%s,"windspeed":%s,"weathercode":%d}}
                                """.formatted(temperature, windSpeed, weatherCode))));
    }

    /** A forecast that answers correctly, but only after {@code delayMillis}. */
    public static void stubForecastSlow(double lat, double lon, int delayMillis) {
        configure();
        WireMock.stubFor(get(urlPathEqualTo("/v1/forecast"))
                .withQueryParam("latitude", equalTo(String.valueOf(lat)))
                .withQueryParam("longitude", equalTo(String.valueOf(lon)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"current_weather\":{\"temperature\":1.0,\"windspeed\":1.0,\"weathercode\":0}}")
                        .withFixedDelay(delayMillis)));
    }

    public static void stubForecastServerError(double lat, double lon) {
        configure();
        WireMock.stubFor(get(urlPathEqualTo("/v1/forecast"))
                .withQueryParam("latitude", equalTo(String.valueOf(lat)))
                .withQueryParam("longitude", equalTo(String.valueOf(lon)))
                .willReturn(aResponse().withStatus(503)));
    }
}
