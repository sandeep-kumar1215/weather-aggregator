package com.example.weather.support;

import com.github.tomakehurst.wiremock.WireMockServer;

import java.util.Map;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;

/**
 * Starts WireMock in place of Open-Meteo and points the app at it. Shared by the component and
 * Cucumber tests. The port is also published as a system property (see RunCucumberTest for why).
 */
public class WireMockOpenMeteoResource implements QuarkusTestResourceLifecycleManager {

    public static final String PORT_PROPERTY = "test.wiremock.port";

    private WireMockServer server;

    @Override
    public Map<String, String> start() {
        server = new WireMockServer(wireMockConfig().dynamicPort());
        server.start();
        System.setProperty(PORT_PROPERTY, String.valueOf(server.port()));

        return Map.of(
                "weather-provider.geocoding-api.url", server.baseUrl(),
                "weather-provider.forecast-api.url", server.baseUrl());
    }

    @Override
    public void stop() {
        if (server != null) {
            server.stop();
            server = null;
        }
        System.clearProperty(PORT_PROPERTY);
    }
}
