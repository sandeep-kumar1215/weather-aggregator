package com.example.weather.adapter.output.openmeteo;

import com.github.tomakehurst.wiremock.WireMockServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

/**
 * Fake Open-Meteo for the Pact provider tests. Serves responses recorded from the real API
 * (src/test/resources/openmeteo), so the contract is checked against what Open-Meteo really sends.
 */
final class OpenMeteoProviderStub {

    private final WireMockServer server = new WireMockServer(wireMockConfig().dynamicPort());

    void start() {
        server.start();
    }

    void stop() {
        server.stop();
    }

    int port() {
        return server.port();
    }

    /** Puts the stub into a provider state: every GET to {@code path} returns the recorded fixture. */
    void respondWithRecording(String path, String fixture) {
        server.resetAll();
        server.stubFor(get(urlPathEqualTo(path))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json; charset=utf-8")
                        .withBody(readFixture(fixture))));
    }

    private static String readFixture(String fixture) {
        try (InputStream in = OpenMeteoProviderStub.class.getResourceAsStream("/openmeteo/" + fixture)) {
            if (in == null) {
                throw new IllegalArgumentException("Missing fixture: " + fixture);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
