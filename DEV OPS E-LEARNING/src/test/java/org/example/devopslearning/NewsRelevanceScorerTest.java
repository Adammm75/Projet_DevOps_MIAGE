package org.example.devopslearning;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.devopslearning.dto.NewsArticle;
import org.example.devopslearning.services.NewsRelevanceScorer;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NewsRelevanceScorerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final NewsRelevanceScorer scorer = new NewsRelevanceScorer();

    @Test
    void shouldSelectArticleByKeywordsAndFreshness() throws Exception {
        String recentDate = Instant.now().minus(2, ChronoUnit.HOURS).toString();
        String oldDate = Instant.now().minus(40, ChronoUnit.DAYS).toString();

        JsonNode articles = objectMapper.readTree("""
                [
                  {
                    "title": "Spring Boot REST API: bonnes pratiques",
                    "description": "Construire une API REST robuste avec Spring Boot",
                    "url": "https://example.com/spring-rest",
                    "source": {"name": "Tech News"},
                    "publishedAt": "%s"
                  },
                  {
                    "title": "Actualite generale",
                    "description": "Un sujet sans rapport",
                    "url": "https://example.com/general",
                    "source": {"name": "General News"},
                    "publishedAt": "%s"
                  }
                ]
                """.formatted(recentDate, oldDate));

        Optional<NewsArticle> result = scorer.selectBest(articles, "Spring Boot REST");

        assertTrue(result.isPresent());
        assertEquals("Spring Boot REST API: bonnes pratiques", result.get().title());
    }
}
