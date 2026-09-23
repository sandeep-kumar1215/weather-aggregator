package com.example.weather.adapter.input.rest;

import com.example.weather.adapter.input.rest.dto.WeatherReadingResponse;
import com.example.weather.domain.port.input.FetchWeatherUseCase;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/** REST API. Uses the FetchWeatherUseCase interface, never WeatherService directly. */
@Path("/weather")
@Produces(MediaType.APPLICATION_JSON)
public class WeatherResource {

    private final FetchWeatherUseCase useCase;

    public WeatherResource(FetchWeatherUseCase useCase) {
        this.useCase = useCase;
    }

    @POST
    @Path("/fetch")
    public WeatherReadingResponse fetch(@QueryParam("city") String city) {
        if (city == null || city.isBlank()) {
            throw new BadRequestException("Query parameter 'city' is required");
        }
        return WeatherReadingResponse.from(useCase.fetchAndStore(city));
    }

    @GET
    @Path("/{city}")
    public List<WeatherReadingResponse> getReadings(@PathParam("city") String city) {
        return useCase.getReadings(city).stream()
                .map(WeatherReadingResponse::from)
                .toList();
    }

    @GET
    @Path("/{city}/latest")
    public WeatherReadingResponse getLatest(@PathParam("city") String city) {
        return useCase.getLatestReading(city)
                .map(WeatherReadingResponse::from)
                .orElseThrow(() -> new NotFoundException("No readings stored for city: " + city));
    }
}
