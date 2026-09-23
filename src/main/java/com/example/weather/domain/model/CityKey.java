package com.example.weather.domain.model;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Decides when two spellings mean the same city. The provider returns "Timișoara"
 * but users type "timisoara", so we compare a key without case, accents or extra spaces.
 */
public final class CityKey {

    private CityKey() {
    }

    public static String of(String cityName) {
        if (cityName == null || cityName.isBlank()) {
            throw new IllegalArgumentException("City name must not be blank");
        }
        String withoutAccents = Normalizer.normalize(cityName.strip(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return withoutAccents.replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }
}
