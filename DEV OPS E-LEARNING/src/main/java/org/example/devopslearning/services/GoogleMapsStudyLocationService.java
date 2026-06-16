package org.example.devopslearning.services;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.example.devopslearning.config.GoogleIntegrationProperties;
import org.example.devopslearning.entities.StudySession;
import org.example.devopslearning.entities.StudySessionExternalIntegration;
import org.example.devopslearning.enums.CollaborationMode;
import org.example.devopslearning.enums.CollaborationPlaceMode;
import org.example.devopslearning.repositories.StudySessionExternalIntegrationRepository;
import org.example.devopslearning.repositories.StudySessionRepository;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GoogleMapsStudyLocationService {

    private static final String PLACES_TEXT_SEARCH_ENDPOINT = "https://places.googleapis.com/v1/places:searchText";

    private static final String ROUTES_ENDPOINT = "https://routes.googleapis.com/directions/v2:computeRoutes";

    private final GoogleIntegrationProperties googleProperties;
    private final StudySessionExternalIntegrationRepository externalIntegrationRepository;
    private final StudySessionRepository studySessionRepository;

    private final RestTemplate restTemplate = new RestTemplate();

    @Transactional
    public StudySessionExternalIntegration enrichSessionLocation(StudySession session) {
        StudySessionExternalIntegration integration = getOrCreateIntegration(session);
        integration.setMapsEnabled(googleProperties.isMapsEnabled());

        if (session.getPlaceMode() == CollaborationPlaceMode.REMOTE) {
            integration.setMapsStatus("SKIPPED_REMOTE_SESSION");
            integration.setMapsLastError(null);
            return externalIntegrationRepository.save(integration);
        }

        if (!googleProperties.mapsReady()) {
            integration.setMapsStatus("SKIPPED_MAPS_DISABLED");
            integration.setMapsLastError(null);
            return externalIntegrationRepository.save(integration);
        }

        try {
            StudyPlace place = findBestStudyPlace(session);

            if (place == null) {
                integration.setMapsStatus("SKIPPED_NO_PLACE_FOUND");
                integration.setMapsLastError("Aucun lieu adapté trouvé par Google Places.");
                return externalIntegrationRepository.save(integration);
            }

            integration.setSuggestedPlaceName(place.name());
            integration.setSuggestedPlaceAddress(place.address());

            session.setLocation(place.name() + " - " + place.address());
            studySessionRepository.save(session);

            RouteInfo routeInfo = computeRouteFromCampus(place.address());

            if (routeInfo != null) {
                integration.setRouteDurationMinutes(routeInfo.durationMinutes());
                integration.setRouteDistanceMeters(routeInfo.distanceMeters());
            }

            integration.setMapsStatus("SUCCESS");
            integration.setMapsLastError(null);

            return externalIntegrationRepository.save(integration);

        } catch (HttpStatusCodeException e) {
            integration.setMapsStatus("ERROR");
            integration.setMapsLastError("Google Maps HTTP " + e.getStatusCode() + " : " + e.getResponseBodyAsString());
            return externalIntegrationRepository.save(integration);

        } catch (Exception e) {
            integration.setMapsStatus("ERROR");
            integration.setMapsLastError(e.getMessage());
            return externalIntegrationRepository.save(integration);
        }
    }

    private StudySessionExternalIntegration getOrCreateIntegration(StudySession session) {
        return externalIntegrationRepository.findBySessionId(session.getId())
                .orElseGet(() -> {
                    StudySessionExternalIntegration integration = new StudySessionExternalIntegration();
                    integration.setSession(session);
                    return externalIntegrationRepository.saveAndFlush(integration);
                });
    }

    private StudyPlace findBestStudyPlace(StudySession session) {
        String query = buildPlaceQuery(session);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Goog-Api-Key", googleProperties.getMapsApiKey());
        headers.set("X-Goog-FieldMask", "places.displayName,places.formattedAddress,places.location");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("textQuery", query);
        payload.put("languageCode", "fr");
        payload.put("regionCode", "FR");

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

        ResponseEntity<JsonNode> response = restTemplate.exchange(
                PLACES_TEXT_SEARCH_ENDPOINT,
                HttpMethod.POST,
                request,
                JsonNode.class);

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            return null;
        }

        JsonNode places = response.getBody().path("places");

        if (!places.isArray() || places.isEmpty()) {
            return null;
        }

        JsonNode first = places.get(0);

        String name = first.path("displayName").path("text").asText("Lieu d'étude");
        String address = first.path("formattedAddress").asText(null);

        if (address == null || address.isBlank()) {
            return null;
        }

        return new StudyPlace(name, address);
    }

    private RouteInfo computeRouteFromCampus(String destinationAddress) {
        if (destinationAddress == null || destinationAddress.isBlank()) {
            return null;
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Goog-Api-Key", googleProperties.getMapsApiKey());
        headers.set("X-Goog-FieldMask", "routes.duration,routes.distanceMeters");

        Map<String, Object> origin = new LinkedHashMap<>();
        origin.put("address", googleProperties.getDefaultCampusAddress());

        Map<String, Object> destination = new LinkedHashMap<>();
        destination.put("address", destinationAddress);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("origin", origin);
        payload.put("destination", destination);
        payload.put("travelMode", "WALK");
        payload.put("languageCode", "fr-FR");
        payload.put("units", "METRIC");

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

        ResponseEntity<JsonNode> response = restTemplate.exchange(
                ROUTES_ENDPOINT,
                HttpMethod.POST,
                request,
                JsonNode.class);

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            return null;
        }

        JsonNode route = response.getBody().path("routes").isArray()
                && !response.getBody().path("routes").isEmpty()
                        ? response.getBody().path("routes").get(0)
                        : null;

        if (route == null) {
            return null;
        }

        int distanceMeters = route.path("distanceMeters").asInt(0);
        int durationMinutes = parseGoogleDurationToMinutes(route.path("duration").asText(null));

        return new RouteInfo(durationMinutes, distanceMeters);
    }

    private int parseGoogleDurationToMinutes(String duration) {
        if (duration == null || duration.isBlank()) {
            return 0;
        }

        String cleaned = duration.replace("s", "").trim();

        try {
            int seconds = Integer.parseInt(cleaned);
            return Math.max(1, (int) Math.ceil(seconds / 60.0));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String buildPlaceQuery(StudySession session) {
        String campus = googleProperties.getDefaultCampusAddress();

        if (session.getMode() == CollaborationMode.FLASH_SESSION) {
            return "café calme pour étudier près de " + campus;
        }

        if (session.getMode() == CollaborationMode.PEER_TUTORING) {
            return "bibliothèque universitaire calme près de " + campus;
        }

        if (session.getMode() == CollaborationMode.TARGETED_GROUP) {
            return "espace de coworking étudiant près de " + campus;
        }

        return "bibliothèque ou salle d'étude près de " + campus;
    }

    private record StudyPlace(String name, String address) {
    }

    private record RouteInfo(int durationMinutes, int distanceMeters) {
    }
}