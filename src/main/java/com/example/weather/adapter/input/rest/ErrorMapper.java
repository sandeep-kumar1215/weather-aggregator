package com.example.weather.adapter.input.rest;

import com.example.weather.adapter.input.rest.dto.ErrorResponse;
import com.example.weather.domain.model.CityNotFoundException;
import com.example.weather.domain.model.WeatherProviderException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response.Status;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

/** Turns exceptions into HTTP responses. Every error body looks like {"error": "..."}. */
public class ErrorMapper {

    @ServerExceptionMapper
    public RestResponse<ErrorResponse> cityNotFound(CityNotFoundException e) {
        return RestResponse.status(Status.NOT_FOUND, new ErrorResponse(e.getMessage()));
    }

    // The problem is upstream (Open-Meteo), not in the client's request, hence 502 Bad Gateway.
    @ServerExceptionMapper
    public RestResponse<ErrorResponse> providerFailed(WeatherProviderException e) {
        return RestResponse.status(Status.BAD_GATEWAY, new ErrorResponse(e.getMessage()));
    }

    // BadRequestException (400) and NotFoundException (404) thrown by WeatherResource.
    @ServerExceptionMapper
    public RestResponse<ErrorResponse> httpError(WebApplicationException e) {
        return RestResponse.status(e.getResponse().getStatusInfo(), new ErrorResponse(e.getMessage()));
    }
}
