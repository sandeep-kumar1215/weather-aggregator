package com.example.weather.bdd;

import com.example.weather.support.OpenMeteoStubs;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Step definitions for weather.feature.
 */
public class WeatherSteps {

    private double lastLatitude;
    private double lastLongitude;
    private Response response;

    @Before
    public void configureHttp() {
        // RestAssured in this classloader is not set up by Quarkus, so point it at the app port.
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = Integer.getInteger("test.http.port");
        OpenMeteoStubs.reset();
    }

    @Given("Open-Meteo resolves {string} to latitude {double} and longitude {double}")
    public void openMeteoResolves(String city, double latitude, double longitude) {
        lastLatitude = latitude;
        lastLongitude = longitude;
        OpenMeteoStubs.stubGeocodingFound(city, city, latitude, longitude);
    }

    @Given("Open-Meteo resolves {string} as {string} at latitude {double} and longitude {double}")
    public void openMeteoResolvesToCanonicalName(String city, String canonicalName, double latitude, double longitude) {
        lastLatitude = latitude;
        lastLongitude = longitude;
        OpenMeteoStubs.stubGeocodingFound(city, canonicalName, latitude, longitude);
    }

    @Given("Open-Meteo has no match for {string}")
    public void openMeteoHasNoMatch(String city) {
        OpenMeteoStubs.stubGeocodingNotFound(city);
    }

    @Given("Open-Meteo reports current weather of {double} C, wind {double} kmh, code {int} for that location")
    public void openMeteoReportsCurrentWeather(double temperature, double windSpeed, int weatherCode) {
        OpenMeteoStubs.stubForecast(lastLatitude, lastLongitude, temperature, windSpeed, weatherCode);
    }

    @Given("Open-Meteo's forecast endpoint is unavailable for that location")
    public void openMeteoForecastUnavailable() {
        OpenMeteoStubs.stubForecastServerError(lastLatitude, lastLongitude);
    }

    @Given("I have already fetched the weather for {string}")
    public void iHaveAlreadyFetchedTheWeatherFor(String city) {
        fetchWeather(city);
    }

    @When("I fetch the weather for {string}")
    public void iFetchTheWeatherFor(String city) {
        fetchWeather(city);
    }

    @When("I list the stored readings for {string}")
    public void iListTheStoredReadingsFor(String city) {
        response = given().when().get("/weather/{city}", city);
    }

    @When("I request the latest reading for {string}")
    public void iRequestTheLatestReadingFor(String city) {
        response = given().when().get("/weather/{city}/latest", city);
    }

    @Then("the response status is {int}")
    public void theResponseStatusIs(int expectedStatus) {
        assertThat(response.statusCode()).isEqualTo(expectedStatus);
    }

    @Then("the response body has city {string} and weather description {string}")
    public void theResponseBodyHasCityAndWeatherDescription(String city, String weatherDescription) {
        assertThat(response.jsonPath().getString("city")).isEqualTo(city);
        assertThat(response.jsonPath().getString("weatherDescription")).isEqualTo(weatherDescription);
    }

    @Then("the most recent reading listed has weather description {string}")
    public void theMostRecentReadingListedHasWeatherDescription(String weatherDescription) {
        assertThat(response.jsonPath().getString("[0].weatherDescription")).isEqualTo(weatherDescription);
    }

    private void fetchWeather(String city) {
        response = given().queryParam("city", city).when().post("/weather/fetch");
    }
}
