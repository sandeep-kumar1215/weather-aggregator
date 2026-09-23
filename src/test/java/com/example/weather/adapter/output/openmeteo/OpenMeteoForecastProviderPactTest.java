package com.example.weather.adapter.output.openmeteo;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Pact provider test for the forecast contract. Works like OpenMeteoGeocodingProviderPactTest.
 */
@Provider("open-meteo-forecast-api")
@PactFolder("src/test/resources/pacts")
class OpenMeteoForecastProviderPactTest {

    private static final OpenMeteoProviderStub openMeteo = new OpenMeteoProviderStub();

    @BeforeAll
    static void startStub() {
        openMeteo.start();
    }

    @AfterAll
    static void stopStub() {
        openMeteo.stop();
    }

    @BeforeEach
    void pointVerifierAtStub(PactVerificationContext context) {
        context.setTarget(new HttpTestTarget("localhost", openMeteo.port()));
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void verifyInteraction(PactVerificationContext context) {
        context.verifyInteraction();
    }

    @State("Open-Meteo has a current observation for the given coordinates")
    void currentObservationAvailable() {
        openMeteo.respondWithRecording("/v1/forecast", "forecast-timisoara.json");
    }
}
