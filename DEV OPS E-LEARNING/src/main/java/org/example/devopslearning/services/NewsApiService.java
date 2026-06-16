package org.example.devopslearning.services;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.devopslearning.dto.NewsArticle;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Appelle NewsAPI (newsapi.org/v2/everything) pour récupérer les articles
 * les plus récents correspondant au titre d'un chapitre d'étude.
 *
 * Le meilleur article est sélectionné par NewsRelevanceScorer selon un
 * score combiné de pertinence mots-clés (60%) et de fraîcheur (40%).
 *
 * Appelé uniquement pour les sessions de type WORK (90 min).
 * En cas d'erreur ou d'absence de résultats, retourne Optional.empty().
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NewsApiService {

    private final RestTemplate restTemplate;
    private final NewsRelevanceScorer scorer;

    @Value("${newsapi.api-key}")
    private String apiKey;

    @Value("${newsapi.enabled:true}")
    private boolean enabled;

    @Value("${newsapi.language:fr}")
    private String language;

    @Value("${newsapi.page-size:5}")
    private int pageSize;

    private static final String BASE_URL = "https://newsapi.org/v2/everything";

    /**
     * Mots vides français à exclure de la requête NewsAPI : le titre complet
     * d'un chapitre (ex: "Sources du Droit et Hiérarchie des Normes") envoyé
     * tel quel à l'API en "q" provoque un AND implicite et retourne 0 résultat.
     */
    private static final Set<String> STOPWORDS = Set.of(
            "le", "la", "les", "un", "une", "des", "du", "de", "et", "en",
            "au", "aux", "ou", "où", "qui", "que", "quoi", "dont", "ce",
            "ces", "cet", "cette", "se", "sa", "son", "ses", "pour", "par",
            "sur", "avec", "sans", "dans", "vers", "ve", "iie", "iiie"
    );

    /**
     * Recherche le meilleur article pour un titre de chapitre donné.
     * @param chapterTitle Titre du chapitre AWRO (utilisé comme mot-clé de recherche)
     * @return Optional<NewsArticle> — vide si API désactivée, en erreur ou sans résultat
     */
    public Optional<NewsArticle> findBestArticle(String chapterTitle) {
        if (!enabled) {
            log.info("[AWRO][NewsAPI] API désactivée — ignoré pour : {}", chapterTitle);
            return Optional.empty();
        }

        if (chapterTitle == null || chapterTitle.isBlank()) {
            return Optional.empty();
        }

        try {
            // .encode().toUri() construit un URI déjà encodé : on passe un objet URI (pas une
            // String) à restTemplate.exchange pour éviter que RestTemplate ré-encode la chaîne
            // une seconde fois (ce qui transformait "%20" en "%2520" et cassait la recherche).
            URI uri = UriComponentsBuilder.fromHttpUrl(BASE_URL)
                    .queryParam("q", buildSearchQuery(chapterTitle))
                    .queryParam("language", language)
                    .queryParam("sortBy", "publishedAt")
                    .queryParam("pageSize", pageSize)
                    .encode()
                    .build()
                    .toUri();

            // La clé API est transmise uniquement via le header Authorization (Bearer token)
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            HttpEntity<Void> request = new HttpEntity<>(headers);

            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    uri, HttpMethod.GET, request, JsonNode.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                log.warn("[AWRO][NewsAPI] Réponse invalide (status={}) pour : {}",
                        response.getStatusCode(), chapterTitle);
                return Optional.empty();
            }

            JsonNode articles = response.getBody().path("articles");
            Optional<NewsArticle> best = scorer.selectBest(articles, chapterTitle);

            best.ifPresentOrElse(
                    a -> log.info("[AWRO][NewsAPI] Meilleur article pour '{}' : \"{}\" (score={})",
                            chapterTitle, a.title(), String.format("%.2f", a.score())),
                    () -> log.info("[AWRO][NewsAPI] Aucun article pertinent trouvé pour : {}", chapterTitle)
            );

            return best;

        } catch (Exception e) {
            log.warn("[AWRO][NewsAPI] Erreur pour '{}' : {} — session créée sans article",
                    chapterTitle, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Construit la requête NewsAPI à partir du titre du chapitre.
     * Envoyer le titre complet tel quel (ex: "Sources du Droit et Hiérarchie
     * des Normes") fait que NewsAPI cherche tous les mots ensemble et ne
     * retourne aucun résultat. On extrait les mots-clés significatifs
     * (hors mots vides) et on les combine avec OR pour élargir la recherche ;
     * le NewsRelevanceScorer se charge ensuite de classer les résultats par pertinence.
     */
    private String buildSearchQuery(String chapterTitle) {
        Set<String> keywords = Arrays.stream(chapterTitle.toLowerCase().split("[\\s\\-_/,;:.()\\[\\]]+"))
                .filter(w -> w.length() > 2 && !STOPWORDS.contains(w))
                .collect(Collectors.toSet());

        if (keywords.isEmpty()) {
            return chapterTitle;
        }

        return String.join(" OR ", keywords);
    }
}
