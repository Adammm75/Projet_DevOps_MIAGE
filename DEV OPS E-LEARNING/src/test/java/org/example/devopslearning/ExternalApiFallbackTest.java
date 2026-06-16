package org.example.devopslearning;

import com.fasterxml.jackson.databind.JsonNode;
import org.example.devopslearning.dto.WeatherResult;
import org.example.devopslearning.services.NewsApiService;
import org.example.devopslearning.services.NewsRelevanceScorer;
import org.example.devopslearning.services.WeatherFeasibilityCalculator;
import org.example.devopslearning.services.WeatherService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExternalApiFallbackTest {

    @Test
    void weatherServiceShouldFallbackWhenOpenWeatherFails() {
        RestTemplate restTemplate = mock(RestTemplate.class);
        WeatherService weatherService = new WeatherService(restTemplate, new WeatherFeasibilityCalculator());
        ReflectionTestUtils.setField(weatherService, "enabled", true);
        ReflectionTestUtils.setField(weatherService, "apiKey", "test-key");
        ReflectionTestUtils.setField(weatherService, "city", "Paris");

        when(restTemplate.getForObject(anyString(), eq(JsonNode.class)))
                .thenThrow(new RuntimeException("OpenWeather unavailable"));

        WeatherResult result = weatherService.getWeatherResult();

        assertEquals("A domicile", normalize(result.location()));
        assertEquals(0.5, result.weatherScore());
    }

    @Test
    void newsApiServiceShouldReturnEmptyWhenNewsApiFails() {
        RestTemplate restTemplate = mock(RestTemplate.class);
        NewsApiService newsApiService = new NewsApiService(restTemplate, new NewsRelevanceScorer());
        ReflectionTestUtils.setField(newsApiService, "enabled", true);
        ReflectionTestUtils.setField(newsApiService, "apiKey", "test-key");
        ReflectionTestUtils.setField(newsApiService, "language", "fr");
        ReflectionTestUtils.setField(newsApiService, "pageSize", 5);

        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(JsonNode.class)))
                .thenThrow(new RuntimeException("NewsAPI unavailable"));

        assertTrue(newsApiService.findBestArticle("Spring Boot REST").isEmpty());
    }

    private String normalize(String text) {
        return text
                .replace("À", "A")
                .replace("Ã€", "A");
    }
}
