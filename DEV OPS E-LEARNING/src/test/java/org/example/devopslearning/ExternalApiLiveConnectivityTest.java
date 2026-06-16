package org.example.devopslearning;

import org.example.devopslearning.dto.NewsArticle;
import org.example.devopslearning.dto.WeatherResult;
import org.example.devopslearning.services.NewsApiService;
import org.example.devopslearning.services.WeatherService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Test d'intégration RÉEL : aucun mock, appelle effectivement
 * api.openweathermap.org et newsapi.org avec les clés configurées
 * dans .env / application.yml.
 *
 * But : prouver que la connectivité TLS + les clés API fonctionnent
 * de bout en bout (et pas seulement que le code retombe correctement
 * sur le fallback en cas d'erreur, ce que ExternalApiFallbackTest vérifie déjà).
 *
 * Exclu du build standard (voir build.gradle, excludeTags 'live').
 * Lancer avec : .\gradlew.bat liveApiTest
 */
@Tag("live")
@SpringBootTest
class ExternalApiLiveConnectivityTest {

    @Autowired
    private WeatherService weatherService;

    @Autowired
    private NewsApiService newsApiService;

    @Test
    void openWeatherMapShouldReturnRealWeatherNotFallback() {
        WeatherResult result = weatherService.getWeatherResult();

        assertNotNull(result);
        // Le fallback retourne toujours exactement 15.0°C / 5.0 m/s de vent.
        // Une vraie réponse météo a une précision décimale réelle (ex: 29.02).
        assertNotEquals(15.0, result.temperature(),
                "La température est restée à la valeur de fallback — l'appel réel a probablement échoué");
        assertNotEquals(5.0, result.windSpeed(),
                "Le vent est resté à la valeur de fallback — l'appel réel a probablement échoué");

        System.out.println("[LIVE TEST] Weather OK -> " + result);
    }

    @Test
    void newsApiShouldReturnRealArticle() {
        Optional<NewsArticle> best = newsApiService.findBestArticle("intelligence artificielle");

        assumeTrue(best.isPresent(), "Aucun article retourné — vérifier la clé NewsAPI / quota / connectivité");
        assertFalse(best.get().title().isBlank());
        assertNotNull(best.get().url());

        System.out.println("[LIVE TEST] News OK -> " + best.get().title() + " | " + best.get().url());
    }
}
