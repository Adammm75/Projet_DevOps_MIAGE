package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.config.GoogleIntegrationProperties;
import org.example.devopslearning.dto.GoogleTokenResponse;
import org.example.devopslearning.entities.GoogleCalendarConnection;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.repositories.GoogleCalendarConnectionRepository;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class GoogleCalendarOAuthService {

    private static final String AUTHORIZATION_ENDPOINT = "https://accounts.google.com/o/oauth2/v2/auth";
    private static final String TOKEN_ENDPOINT = "https://oauth2.googleapis.com/token";
    private static final String CALENDAR_EVENTS_SCOPE = "https://www.googleapis.com/auth/calendar.events";

    private final GoogleIntegrationProperties googleProperties;
    private final GoogleCalendarConnectionRepository googleCalendarConnectionRepository;

    private final RestTemplate restTemplate = new RestTemplate();

    public boolean isCalendarConfigured() {
        return googleProperties.isCalendarEnabled();
    }

    public boolean isConnected(User user) {
        if (user == null || user.getId() == null) {
            return false;
        }

        return googleCalendarConnectionRepository.existsByUserIdAndConnectedTrue(user.getId());
    }

    public String buildAuthorizationUrl(User user) {
        if (!googleProperties.calendarReady()) {
            throw new IllegalStateException("Google Calendar n'est pas encore configuré.");
        }

        String state = String.valueOf(user.getId());

        return UriComponentsBuilder
                .fromUriString(AUTHORIZATION_ENDPOINT)
                .queryParam("client_id", googleProperties.getClientId())
                .queryParam("redirect_uri", googleProperties.getRedirectUri())
                .queryParam("response_type", "code")
                .queryParam("scope", CALENDAR_EVENTS_SCOPE)
                .queryParam("access_type", "offline")
                .queryParam("prompt", "consent")
                .queryParam("include_granted_scopes", "true")
                .queryParam("state", state)
                .encode(StandardCharsets.UTF_8)
                .toUriString();
    }

    @Transactional
    public GoogleCalendarConnection exchangeCodeAndConnect(User user, String code, String state) {
        if (!googleProperties.calendarReady()) {
            throw new IllegalStateException("Google Calendar n'est pas encore configuré.");
        }

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Code OAuth Google manquant.");
        }

        if (state == null || !state.equals(String.valueOf(user.getId()))) {
            throw new IllegalArgumentException("État OAuth invalide.");
        }

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", googleProperties.getClientId());
        form.add("client_secret", googleProperties.getClientSecret());
        form.add("code", code);
        form.add("grant_type", "authorization_code");
        form.add("redirect_uri", googleProperties.getRedirectUri());

        GoogleTokenResponse tokenResponse = postTokenRequest(form);

        GoogleCalendarConnection connection = googleCalendarConnectionRepository.findByUserId(user.getId())
                .orElseGet(GoogleCalendarConnection::new);

        connection.setUser(user);
        connection.setConnected(true);
        connection.setAccessToken(tokenResponse.accessToken());

        if (tokenResponse.refreshToken() != null && !tokenResponse.refreshToken().isBlank()) {
            connection.setRefreshToken(tokenResponse.refreshToken());
        }

        connection.setScope(tokenResponse.scope());
        connection.setExpiresAt(resolveExpiresAt(tokenResponse.expiresIn()));

        return googleCalendarConnectionRepository.save(connection);
    }

    @Transactional
    public String getValidAccessToken(User user) {
        GoogleCalendarConnection connection = googleCalendarConnectionRepository.findByUserId(user.getId())
                .orElseThrow(
                        () -> new IllegalStateException("Google Calendar n'est pas connecté pour cet utilisateur."));

        if (!connection.isConnected()) {
            throw new IllegalStateException("Google Calendar n'est pas connecté pour cet utilisateur.");
        }

        if (!connection.isExpiredOrAlmostExpired()) {
            return connection.getAccessToken();
        }

        if (!connection.hasRefreshToken()) {
            connection.setConnected(false);
            googleCalendarConnectionRepository.save(connection);
            throw new IllegalStateException("Session Google expirée. Reconnecte Google Calendar.");
        }

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", googleProperties.getClientId());
        form.add("client_secret", googleProperties.getClientSecret());
        form.add("refresh_token", connection.getRefreshToken());
        form.add("grant_type", "refresh_token");

        GoogleTokenResponse tokenResponse = postTokenRequest(form);

        connection.setAccessToken(tokenResponse.accessToken());
        connection.setExpiresAt(resolveExpiresAt(tokenResponse.expiresIn()));

        if (tokenResponse.scope() != null && !tokenResponse.scope().isBlank()) {
            connection.setScope(tokenResponse.scope());
        }

        googleCalendarConnectionRepository.save(connection);

        return connection.getAccessToken();
    }

    @Transactional
    public void disconnect(User user) {
        GoogleCalendarConnection connection = googleCalendarConnectionRepository.findByUserId(user.getId())
                .orElse(null);

        if (connection == null) {
            return;
        }

        connection.setConnected(false);
        connection.setAccessToken(null);
        connection.setExpiresAt(null);

        googleCalendarConnectionRepository.save(connection);
    }

    private GoogleTokenResponse postTokenRequest(MultiValueMap<String, String> form) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(form, headers);

        ResponseEntity<GoogleTokenResponse> response = restTemplate.postForEntity(
                TOKEN_ENDPOINT,
                request,
                GoogleTokenResponse.class);

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new IllegalStateException("Impossible de récupérer le token Google.");
        }

        return response.getBody();
    }

    private Instant resolveExpiresAt(Long expiresInSeconds) {
        long seconds = expiresInSeconds == null ? 3600 : expiresInSeconds;
        return Instant.now().plusSeconds(seconds);
    }
}