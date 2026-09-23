package com.example.weather.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class WmoWeatherCodeTest {

    @Test
    void matchesTheExamplesGivenInTheSpec() {
        assertThat(WmoWeatherCode.describe(0)).isEqualTo("Clear sky");
        assertThat(WmoWeatherCode.describe(3)).isEqualTo("Overcast");
        assertThat(WmoWeatherCode.describe(61)).isEqualTo("Rain: slight");
    }

    @Test
    void unmappedCodeIsUnknown() {
        assertThat(WmoWeatherCode.describe(42)).isEqualTo("Unknown");
    }
}
