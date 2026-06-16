package org.example.devopslearning.services;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.devopslearning.dto.WeatherResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Appelle l'API OpenWeatherMap (data/2.5/weather) pour obtenir la météo
 * actuelle et délègue le calcul du score à WeatherFeasibilityCalculator.
 *
 * Un seul appel est effectué avant la boucle de génération des sessions AWRO.
 * En cas d'erreur, un fallback est retourné sans bloquer la génération.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherService {

    private final RestTemplate restTemplate;
    private final WeatherFeasibilityCalculator calculator;

    @Value("${openweathermap.api-key}")
    private String apiKey;

    @Value("${openweathermap.city}")
    private String city;

    @Value("${openweathermap.enabled:true}")
    private boolean enabled;

    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather";

    /**
     * Récupère la météo actuelle et retourne une décision de lieu/placeMode.
     * @return WeatherResult (jamais null — fallback si erreur)
     */
    public WeatherResult getWeatherResult() {
        if (!enabled) {
            log.info("[AWRO][Weather] API désactivée — fallback utilisé");
            return WeatherResult.fallback();
        }

        try {
            // .encode().toUri() évite que RestTemplate ré-encode une seconde fois une chaîne
            // déjà percent-encodée (cf. NewsApiService pour le détail du bug que ça cause).
            java.net.URI uri = UriComponentsBuilder.fromHttpUrl(BASE_URL)
                    .queryParam("q", city)
                    .queryParam("appid", apiKey)
                    .queryParam("units", "metric")
                    .queryParam("lang", "fr")
                    .encode()
                    .build()
                    .toUri();

            JsonNode response = restTemplate.getForObject(uri, JsonNode.class);

            if (response == null || !response.has("weather")) {
                log.warn("[AWRO][Weather] Réponse invalide ou vide — fallback utilisé");
                return WeatherResult.fallback();
            }

            String weatherMain = response.path("weather").get(0).path("main").asText("Clear");
            double temp        = response.path("main").path("temp").asDouble(15.0);
            double windSpeed   = response.path("wind").path("speed").asDouble(0.0);

            WeatherResult result = calculator.compute(weatherMain, temp, windSpeed);

            log.info("[AWRO][Weather] {} — {}°C — vent {}m/s → score={} → {} ({})",
                    weatherMain, temp, windSpeed,
                    String.format("%.2f", result.weatherScore()),
                    result.location(), result.placeMode());

            return result;

        } catch (Exception e) {
            log.warn("[AWRO][Weather] Erreur API : {} — fallback utilisé", e.getMessage());
            return WeatherResult.fallback();
        }
    }
}
