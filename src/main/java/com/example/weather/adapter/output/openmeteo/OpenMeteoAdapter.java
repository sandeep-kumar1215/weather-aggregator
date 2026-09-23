package com.example.weather.adapter.output.openmeteo;

import com.example.weather.domain.model.City;
import com.example.weather.domain.model.RawWeatherObservation;
import com.example.weather.domain.model.WeatherProviderException;
import com.example.weather.domain.port.output.WeatherProviderPort;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

/**
 * Talks to the Open-Meteo geocoding and forecast APIs. Uses the JDK HttpClient, so tests can
 * point it at any URL (Pact mock server, WireMock) just by calling the constructor.
 * Every failure is turned into a WeatherProviderException, so the domain never sees HTTP errors.
 */
@ApplicationScoped
public class OpenMeteoAdapter implements WeatherProviderPort {

    private final ObjectMapper objectMapper;
    private final String geocodingUrl;
    private final String forecastUrl;
    private final Duration timeout;
    private final HttpClient httpClient;

    public OpenMeteoAdapter(ObjectMapper objectMapper,
                            @ConfigProperty(name = "weather-provider.geocoding-api.url") String geocodingUrl,
                            @ConfigProperty(name = "weather-provider.forecast-api.url") String forecastUrl,
                            @ConfigProperty(name = "weather-provider.timeout", defaultValue = "10s") Duration timeout) {
        this.objectMapper = objectMapper;
        this.geocodingUrl = geocodingUrl;
        this.forecastUrl = forecastUrl;
        this.timeout = timeout;
        this.httpClient = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    @Override
    public Optional<City> resolveCity(String cityName) {
        String url = geocodingUrl + "/v1/search?name=" + URLEncoder.encode(cityName, StandardCharsets.UTF_8)
                + "&count=1&language=en&format=json";
        GeocodingResponse response = get(url, GeocodingResponse.class);

        // For an unknown city Open-Meteo leaves out "results" completely.
        if (response.results() == null || response.results().isEmpty()) {
            return Optional.empty();
        }
        GeocodingResult first = response.results().get(0);
        return Optional.of(new City(first.name(), first.latitude(), first.longitude()));
    }

    @Override
    public RawWeatherObservation getCurrentWeather(City city) {
        String url = forecastUrl + "/v1/forecast?latitude=" + city.latitude() + "&longitude=" + city.longitude()
                + "&current_weather=true&wind_speed_unit=kmh";
        ForecastResponse response = get(url, ForecastResponse.class);

        CurrentWeather current = response.currentWeather();
        if (current == null) {
            throw new WeatherProviderException("Open-Meteo returned no current_weather for " + city.name());
        }
        return new RawWeatherObservation(current.temperature(), current.windspeed(), current.weathercode());
    }

    private <T> T get(String url, Class<T> responseType) {
        HttpResponse<String> response;
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(timeout).GET().build();
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new WeatherProviderException("Could not reach Open-Meteo: " + url, e);
        }

        if (response.statusCode() != 200) {
            throw new WeatherProviderException("Open-Meteo returned HTTP " + response.statusCode() + " for " + url);
        }
        try {
            return objectMapper.readValue(response.body(), responseType);
        } catch (Exception e) {
            throw new WeatherProviderException("Could not read Open-Meteo response from " + url, e);
        }
    }

    // The parts of Open-Meteo's JSON we use. Everything else in the response is ignored.

    @JsonIgnoreProperties(ignoreUnknown = true)
    record GeocodingResponse(List<GeocodingResult> results) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record GeocodingResult(String name, double latitude, double longitude) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ForecastResponse(@JsonProperty("current_weather") CurrentWeather currentWeather) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record CurrentWeather(double temperature, double windspeed, int weathercode) {
    }
}
