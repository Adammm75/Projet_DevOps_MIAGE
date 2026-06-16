package org.example.devopslearning;

import org.example.devopslearning.dto.WeatherResult;
import org.example.devopslearning.enums.CollaborationPlaceMode;
import org.example.devopslearning.services.WeatherFeasibilityCalculator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeatherFeasibilityCalculatorTest {

    private final WeatherFeasibilityCalculator calculator = new WeatherFeasibilityCalculator();

    @Test
    void shouldPreferCampusWhenWeatherScoreIsGood() {
        WeatherResult result = calculator.compute("Clear", 20.0, 1.5);

        assertEquals(CollaborationPlaceMode.CAMPUS, result.placeMode());
        assertEquals("Bibliotheque", normalize(result.location()));
        assertTrue(result.weatherScore() >= 0.75);
    }

    @Test
    void shouldPreferRemoteWhenWeatherScoreIsBad() {
        WeatherResult result = calculator.compute("Thunderstorm", 3.0, 14.0);

        assertEquals(CollaborationPlaceMode.REMOTE, result.placeMode());
        assertEquals("En ligne", result.location());
        assertTrue(result.weatherScore() < 0.45);
    }

    private String normalize(String text) {
        return text
                .replace("è", "e")
                .replace("Ã¨", "e");
    }
}
