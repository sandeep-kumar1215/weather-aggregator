package com.example.weather.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * The geocoder returns canonical names ("Timișoara", "London") that users rarely
 * type exactly. CityKey defines which spellings the domain treats as the same city.
 */
class CityKeyTest {

    @Test
    void ignoresCase() {
        assertThat(CityKey.of("LONDON")).isEqualTo(CityKey.of("london"));
    }

    @Test
    void ignoresDiacritics() {
        assertThat(CityKey.of("Timișoara")).isEqualTo(CityKey.of("Timisoara"));
        assertThat(CityKey.of("Zürich")).isEqualTo(CityKey.of("zurich"));
    }

    @Test
    void ignoresSurroundingAndRepeatedWhitespace() {
        assertThat(CityKey.of("  New   York ")).isEqualTo(CityKey.of("new york"));
    }

    @Test
    void keepsDifferentCitiesDistinct() {
        assertThat(CityKey.of("Paris")).isNotEqualTo(CityKey.of("Parma"));
    }

    @Test
    void rejectsBlank() {
        assertThatThrownBy(() -> CityKey.of("  ")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CityKey.of(null)).isInstanceOf(IllegalArgumentException.class);
    }
}
