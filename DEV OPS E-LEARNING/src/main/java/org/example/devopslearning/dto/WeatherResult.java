package org.example.devopslearning.dto;

import org.example.devopslearning.enums.CollaborationPlaceMode;
import org.example.devopslearning.enums.WeatherCondition;

/**
 * Résultat de l'analyse météo : décision de lieu et placeMode pour les sessions AWRO.
 */
public record WeatherResult(
        String location,
        CollaborationPlaceMode placeMode,
        double weatherScore,
        WeatherCondition condition,
        double temperature,
        double windSpeed
) {
    /** Résultat par défaut utilisé en cas d'erreur ou d'API désactivée. */
    public static WeatherResult fallback() {
        return new WeatherResult(
                "À domicile",
                CollaborationPlaceMode.REMOTE,
                0.5,
                WeatherCondition.RAINY,
                15.0,
                5.0
        );
    }
}
