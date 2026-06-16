package org.example.devopslearning.services;

import org.example.devopslearning.dto.WeatherResult;
import org.example.devopslearning.enums.CollaborationPlaceMode;
import org.example.devopslearning.enums.WeatherCondition;
import org.springframework.stereotype.Service;

/**
 * Calcule un weatherScore pondéré (0.0 → 1.0) à partir des conditions météo,
 * de la température et de la vitesse du vent, puis détermine le lieu et le
 * placeMode de la session d'étude.
 *
 * Formule : weatherScore = 0.50 × conditionScore + 0.30 × tempScore + 0.20 × windScore
 */
@Service
public class WeatherFeasibilityCalculator {

    /**
     * Point d'entrée principal.
     * @param weatherMain  Condition météo OpenWeatherMap (ex: "Clear", "Rain")
     * @param temp         Température ressentie en °C
     * @param windSpeed    Vitesse du vent en m/s
     * @return WeatherResult avec location, placeMode et score
     */
    public WeatherResult compute(String weatherMain, double temp, double windSpeed) {
        double conditionScore = computeConditionScore(weatherMain);
        double tempScore      = computeTempScore(temp);
        double windScore      = computeWindScore(windSpeed);

        double weatherScore = 0.50 * conditionScore
                            + 0.30 * tempScore
                            + 0.20 * windScore;

        String location;
        CollaborationPlaceMode placeMode;

        if (weatherScore >= 0.75) {
            location  = "Bibliothèque";
            placeMode = CollaborationPlaceMode.CAMPUS;
        } else if (weatherScore >= 0.45) {
            location  = "À domicile";
            placeMode = CollaborationPlaceMode.REMOTE;
        } else {
            location  = "En ligne";
            placeMode = CollaborationPlaceMode.REMOTE;
        }

        WeatherCondition condition = resolveCondition(weatherMain, temp);
        return new WeatherResult(location, placeMode, weatherScore, condition, temp, windSpeed);
    }

    /**
     * Facteur 1 — Conditions météo (poids 50%).
     */
    private double computeConditionScore(String main) {
        if (main == null) return 0.6;
        return switch (main.toLowerCase()) {
            case "clear"        -> 1.0;
            case "clouds"       -> 0.85;
            case "drizzle"      -> 0.5;
            case "rain"         -> 0.2;
            case "thunderstorm" -> 0.0;
            case "snow"         -> 0.1;
            default             -> 0.6;
        };
    }

    /**
     * Facteur 2 — Température (poids 30%).
     */
    private double computeTempScore(double temp) {
        if (temp >= 15 && temp <= 25) return 1.0;   // idéal
        if (temp >= 8  && temp <  15) return 0.7;   // acceptable
        if (temp >  25 && temp <= 32) return 0.6;   // chaud
        if (temp <  8)                return 0.3;   // trop froid
        return 0.2;                                  // canicule > 32°C
    }

    /**
     * Facteur 3 — Vent (poids 20%).
     */
    private double computeWindScore(double windSpeed) {
        if (windSpeed <= 3)  return 1.0;
        if (windSpeed <= 7)  return 0.7;
        if (windSpeed <= 12) return 0.4;
        return 0.1;
    }

    /** Détermine l'enum WeatherCondition à partir des données brutes. */
    private WeatherCondition resolveCondition(String main, double temp) {
        if (main == null) return WeatherCondition.RAINY;
        return switch (main.toLowerCase()) {
            case "thunderstorm"   -> WeatherCondition.STORMY;
            case "rain", "drizzle" -> WeatherCondition.RAINY;
            case "snow"           -> WeatherCondition.COLD;
            case "clear"          -> WeatherCondition.SUNNY;
            default               -> temp < 5 ? WeatherCondition.COLD : WeatherCondition.RAINY;
        };
    }
}
