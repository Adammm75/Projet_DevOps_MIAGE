package org.example.devopslearning.dto;

/**
 * Article NewsAPI sélectionné par le NewsRelevanceScorer.
 * Immuable (record Java).
 */
public record NewsArticle(
        String title,
        String url,
        String source,
        double score
) {}
