package com.example.weather.component;

import com.example.weather.support.OpenMeteoStubs;
import com.example.weather.support.PostgresTestResource;
import com.example.weather.support.WireMockOpenMeteoResource;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Component test: the whole app runs, Open-Meteo is replaced by WireMock and the database is a real
 * PostgreSQL. We only call our own REST endpoints, like a real client would.
 */
@QuarkusTest
@QuarkusTestResource(PostgresTestResource.class)
@QuarkusTestResource(WireMockOpenMeteoResource.class)
class WeatherComponentTest {

    @BeforeEach
    void resetStubs() {
        OpenMeteoStubs.reset();
    }

    @Test
    void fetchAndStore_thenListAndLatest_roundTripThroughRealHttpAndDb() {
        OpenMeteoStubs.stubGeocodingFound("Timisoara", "Timisoara", 45.75, 21.23);
        OpenMeteoStubs.stubForecast(45.75, 21.23, 22.4, 14.2, 3);

        given()
                .queryParam("city", "Timisoara")
                .when().post("/weather/fetch")
                .then()
                .statusCode(200)
                .body("id", notNullValue())
                .body("city", equalTo("Timisoara"))
                .body("temperatureCelsius", equalTo(22.4f))
                .body("windSpeedKmh", equalTo(14.2f))
                .body("weatherDescription", equalTo("Overcast"));

        given()
                .when().get("/weather/Timisoara")
                .then()
                .statusCode(200)
                .body("size()", greaterThanOrEqualTo(1))
                .body("[0].city", equalTo("Timisoara"));

        given()
                .when().get("/weather/Timisoara/latest")
                .then()
                .statusCode(200)
                .body("city", equalTo("Timisoara"))
                .body("weatherDescription", equalTo("Overcast"));
    }

    /**
     * The real geocoder returns a canonical name that differs from what users type
     * ("timisoara" -> "Timișoara"). Readings must still be findable by the typed name.
     */
    @Test
    void readingsAreFindableByTypedName_whenGeocoderReturnsCanonicalName() {
        OpenMeteoStubs.stubGeocodingFound("cluj-napoca", "Cluj-Napoca", 46.77, 23.6);
        OpenMeteoStubs.stubGeocodingFound("brasov", "Brașov", 45.65, 25.61);
        OpenMeteoStubs.stubForecast(46.77, 23.6, 12.0, 6.0, 61);
        OpenMeteoStubs.stubForecast(45.65, 25.61, 9.0, 4.0, 0);

        given().queryParam("city", "cluj-napoca").when().post("/weather/fetch")
                .then().statusCode(200).body("city", equalTo("Cluj-Napoca"));
        given().queryParam("city", "brasov").when().post("/weather/fetch")
                .then().statusCode(200).body("city", equalTo("Brașov"));

        given().when().get("/weather/cluj-napoca")
                .then().statusCode(200)
                .body("size()", equalTo(1))
                .body("[0].weatherDescription", equalTo("Rain: slight"));
        given().when().get("/weather/brasov/latest")
                .then().statusCode(200).body("city", equalTo("Brașov"));
    }

    @Test
    void fetch_whenCityCannotBeResolved_returns404() {
        OpenMeteoStubs.stubGeocodingNotFound("Nowhereville");

        given()
                .queryParam("city", "Nowhereville")
                .when().post("/weather/fetch")
                .then()
                .statusCode(404)
                .body("error", notNullValue());
    }

    @Test
    void fetch_whenProviderFails_returns502() {
        OpenMeteoStubs.stubGeocodingFound("Berlin", "Berlin", 52.52, 13.41);
        OpenMeteoStubs.stubForecastServerError(52.52, 13.41);

        given()
                .queryParam("city", "Berlin")
                .when().post("/weather/fetch")
                .then()
                .statusCode(502)
                .body("error", notNullValue());
    }

    /** The test profile sets weather-provider.timeout=1s (see application.properties). */
    @Test
    void fetch_whenProviderIsTooSlow_returns502_andStoresNothing() {
        OpenMeteoStubs.stubGeocodingFound("Oslo", "Oslo", 59.91, 10.75);
        OpenMeteoStubs.stubForecastSlow(59.91, 10.75, 3000);

        given()
                .queryParam("city", "Oslo")
                .when().post("/weather/fetch")
                .then()
                .statusCode(502)
                .body("error", notNullValue());

        given().when().get("/weather/Oslo")
                .then().statusCode(200).body("size()", equalTo(0));
    }

    @Test
    void fetch_whenCityParamMissing_returns400() {
        given()
                .when().post("/weather/fetch")
                .then()
                .statusCode(400)
                .body("error", notNullValue());
    }

    @Test
    void getLatest_whenCityHasNoStoredReadings_returns404() {
        given()
                .when().get("/weather/NeverFetchedCity/latest")
                .then()
                .statusCode(404)
                .body("error", notNullValue());
    }
}
