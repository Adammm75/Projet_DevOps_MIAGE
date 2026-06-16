package org.example.devopslearning.services;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.extern.slf4j.Slf4j;
import org.example.devopslearning.dto.NewsArticle;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Sélectionne le meilleur article parmi une liste retournée par NewsAPI.
 *
 * Formule : articleScore = 0.60 × relevanceScore + 0.40 × freshnessScore
 *
 * - relevanceScore : proportion de mots-clés du chapitre présents dans
 *                    le titre + description de l'article
 * - freshnessScore : score décroissant selon l'ancienneté de l'article
 */
@Slf4j
@Service
public class NewsRelevanceScorer {

    /**
     * Sélectionne le meilleur article parmi les résultats NewsAPI.
     * @param articlesNode JSON array "articles" de la réponse NewsAPI
     * @param chapterTitle Titre du chapitre (source des mots-clés)
     * @return Optional contenant le meilleur NewsArticle, ou vide si aucun résultat valide
     */
    public Optional<NewsArticle> selectBest(JsonNode articlesNode, String chapterTitle) {
        if (articlesNode == null || !articlesNode.isArray() || articlesNode.isEmpty()) {
            return Optional.empty();
        }

        Set<String> keywords = extractKeywords(chapterTitle);
        if (keywords.isEmpty()) return Optional.empty();

        List<NewsArticle> scored = new ArrayList<>();

        for (JsonNode article : articlesNode) {
            String title       = article.path("title").asText("");
            String description = article.path("description").asText("");
            String url         = article.path("url").asText("");
            String source      = article.path("source").path("name").asText("");
            String publishedAt = article.path("publishedAt").asText("");

            if (url.isBlank()) continue;

            double relevance    = computeRelevance(keywords, title, description);
            double freshness    = computeFreshness(publishedAt);
            double articleScore = 0.60 * relevance + 0.40 * freshness;

            scored.add(new NewsArticle(title, url, source, articleScore));
        }

        return scored.stream()
                .max(Comparator.comparingDouble(NewsArticle::score));
    }

    /**
     * Extrait les mots-clés significatifs (> 2 caractères) du titre du chapitre.
     */
    private Set<String> extractKeywords(String chapterTitle) {
        if (chapterTitle == null || chapterTitle.isBlank()) return Set.of();
        return Arrays.stream(chapterTitle.toLowerCase().split("[\\s\\-_/,;:.()\\[\\]]+"))
                .filter(w -> w.length() > 2)
                .collect(Collectors.toSet());
    }

    /**
     * Facteur 1 — Pertinence mots-clés (poids 60%).
     * Compte les mots-clés présents dans le texte combiné title + description.
     */
    private double computeRelevance(Set<String> keywords, String title, String description) {
        String combined = (title + " " + description).toLowerCase();
        long matches = keywords.stream().filter(combined::contains).count();
        return (double) matches / keywords.size();
    }

    /**
     * Facteur 2 — Fraîcheur (poids 40%).
     * Score décroissant selon le nombre de jours depuis la publication.
     */
    private double computeFreshness(String publishedAt) {
        if (publishedAt == null || publishedAt.isBlank()) return 0.05;
        try {
            Instant published = ZonedDateTime
                    .parse(publishedAt, DateTimeFormatter.ISO_DATE_TIME)
                    .toInstant();
            long days = ChronoUnit.DAYS.between(published, Instant.now());

            if (days <= 1)  return 1.0;
            if (days <= 3)  return 0.85;
            if (days <= 7)  return 0.65;
            if (days <= 14) return 0.40;
            if (days <= 30) return 0.20;
            return 0.05;
        } catch (Exception e) {
            log.debug("[NewsRelevanceScorer] Date invalide '{}' — fraîcheur=0.05", publishedAt);
            return 0.05;
        }
    }
}
