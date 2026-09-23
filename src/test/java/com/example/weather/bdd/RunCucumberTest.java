package com.example.weather.bdd;

import com.example.weather.support.PostgresTestResource;
import com.example.weather.support.WireMockOpenMeteoResource;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

import java.io.PrintWriter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

/**
 * Runs the Cucumber scenarios inside a @QuarkusTest, so they call the running app, with the same
 * WireMock and PostgreSQL as WeatherComponentTest.
 *
 * Cucumber finds step classes through the thread classloader, but Quarkus tests use their own
 * classloader, so we switch to the normal one while Cucumber runs. Because the steps then live in a
 * different classloader, the app and WireMock ports are passed to them as system properties.
 */
@QuarkusTest
@QuarkusTestResource(PostgresTestResource.class)
@QuarkusTestResource(WireMockOpenMeteoResource.class)
class RunCucumberTest {

    @Test
    void runCucumberScenarios() {
        System.setProperty("test.http.port", String.valueOf(RestAssured.port));

        Launcher launcher = LauncherFactory.create();
        SummaryGeneratingListener listener = new SummaryGeneratingListener();
        launcher.registerTestExecutionListeners(listener);

        // Select CucumberSuite by name after switching, so it is loaded by the normal classloader.
        ClassLoader quarkusTestClassLoader = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(ClassLoader.getSystemClassLoader());
        try {
            LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                    .selectors(selectClass(CucumberSuite.class.getName()))
                    .build();
            launcher.execute(request);
        } finally {
            Thread.currentThread().setContextClassLoader(quarkusTestClassLoader);
        }

        TestExecutionSummary summary = listener.getSummary();
        summary.printFailuresTo(new PrintWriter(System.out), 100);
        System.out.printf("Cucumber: %d scenarios passed, %d failed%n",
                summary.getTestsSucceededCount(), summary.getTotalFailureCount());

        assertThat(summary.getTotalFailureCount())
                .as("Cucumber scenario failures")
                .isZero();
        assertThat(summary.getTestsSucceededCount())
                .as("at least one Cucumber scenario should have run")
                .isGreaterThan(0);
    }
}
