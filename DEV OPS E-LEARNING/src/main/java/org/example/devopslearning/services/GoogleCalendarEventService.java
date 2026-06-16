package org.example.devopslearning.services;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.example.devopslearning.config.GoogleIntegrationProperties;
import org.example.devopslearning.entities.StudySession;
import org.example.devopslearning.entities.StudySessionExternalIntegration;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.enums.CollaborationSessionStatus;
import org.example.devopslearning.repositories.GoogleCalendarConnectionRepository;
import org.example.devopslearning.repositories.StudySessionExternalIntegrationRepository;
import org.example.devopslearning.repositories.StudySessionRepository;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class GoogleCalendarEventService {

    private static final String CALENDAR_EVENTS_ENDPOINT = "https://www.googleapis.com/calendar/v3/calendars/primary/events?sendUpdates=none";

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    private final GoogleIntegrationProperties googleProperties;
    private final GoogleCalendarOAuthService googleCalendarOAuthService;
    private final GoogleCalendarConnectionRepository googleCalendarConnectionRepository;
    private final StudySessionExternalIntegrationRepository externalIntegrationRepository;
    private final StudySessionRepository studySessionRepository;

    private final RestTemplate restTemplate = new RestTemplate();

    @Transactional
    public StudySessionExternalIntegration createEventForSession(StudySession session) {
        StudySessionExternalIntegration integration = getOrCreateIntegration(session);
        integration.setCalendarEnabled(googleProperties.isCalendarEnabled());

        if (!googleProperties.calendarReady()) {
            integration.setIntegrationStatus("SKIPPED_CALENDAR_DISABLED");
            integration.setLastError(null);
            return externalIntegrationRepository.save(integration);
        }

        if (integration.isCalendarEventCreated()) {
            return integration;
        }

        User calendarOwner = resolveCalendarOwner(session);

        if (calendarOwner == null) {
            integration.setIntegrationStatus("SKIPPED_NO_CONNECTED_USER");
            integration.setLastError("Aucun des deux étudiants n'a connecté Google Calendar.");
            return externalIntegrationRepository.save(integration);
        }

        try {
            String accessToken = googleCalendarOAuthService.getValidAccessToken(calendarOwner);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> eventPayload = buildEventPayload(session);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(eventPayload, headers);

            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    CALENDAR_EVENTS_ENDPOINT,
                    HttpMethod.POST,
                    request,
                    JsonNode.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                integration.setIntegrationStatus("ERROR");
                integration.setLastError("Google Calendar n'a pas retourné de réponse valide.");
                return externalIntegrationRepository.save(integration);
            }

            JsonNode body = response.getBody();

            integration.setCalendarEventCreated(true);
            integration.setCalendarEventId(body.path("id").asText(null));
            integration.setCalendarHtmlLink(body.path("htmlLink").asText(null));
            integration.setIntegrationStatus("SUCCESS");
            integration.setLastError(null);

            return externalIntegrationRepository.save(integration);

        } catch (HttpStatusCodeException e) {
            integration.setIntegrationStatus("ERROR");
            integration.setLastError("Google Calendar HTTP " + e.getStatusCode() + " : " + e.getResponseBodyAsString());
            return externalIntegrationRepository.save(integration);

        } catch (Exception e) {
            integration.setIntegrationStatus("ERROR");
            integration.setLastError(e.getMessage());
            return externalIntegrationRepository.save(integration);
        }
    }

    @Transactional
    public void createMissingCalendarEventsForStudent(User student) {
        List<StudySession> sessions = studySessionRepository.findByStudentAIdOrStudentBIdOrderByScheduledForDesc(
                student.getId(),
                student.getId());

        for (StudySession session : sessions) {
            if (session.getStatus() == CollaborationSessionStatus.PLANNED) {
                createEventForSession(session);
            }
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

    private User resolveCalendarOwner(StudySession session) {
        if (session.getStudentA() != null
                && googleCalendarConnectionRepository.existsByUserIdAndConnectedTrue(session.getStudentA().getId())) {
            return session.getStudentA();
        }

        if (session.getStudentB() != null
                && googleCalendarConnectionRepository.existsByUserIdAndConnectedTrue(session.getStudentB().getId())) {
            return session.getStudentB();
        }

        return null;
    }

    private Map<String, Object> buildEventPayload(StudySession session) {
        Map<String, Object> event = new LinkedHashMap<>();

        String courseTitle = session.getCourse() != null ? session.getCourse().getTitle() : "Cours";
        String summary = "Session d'étude - " + courseTitle;

        event.put("summary", summary);
        event.put("description", buildDescription(session));
        event.put("location", session.getLocation() == null ? "À définir" : session.getLocation());

        ZoneId zoneId = ZoneId.systemDefault();

        ZonedDateTime startDateTime = session.getScheduledFor().atZone(zoneId);
        ZonedDateTime endDateTime = startDateTime.plusMinutes(session.getDurationMinutes());

        Map<String, Object> start = new LinkedHashMap<>();
        start.put("dateTime", startDateTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        start.put("timeZone", zoneId.getId());

        Map<String, Object> end = new LinkedHashMap<>();
        end.put("dateTime", endDateTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        end.put("timeZone", zoneId.getId());

        event.put("start", start);
        event.put("end", end);

        List<Map<String, String>> attendees = new ArrayList<>();
        addAttendeeIfValid(attendees, session.getStudentA());
        addAttendeeIfValid(attendees, session.getStudentB());

        if (!attendees.isEmpty()) {
            event.put("attendees", attendees);
        }

        Map<String, Object> reminders = new LinkedHashMap<>();
        reminders.put("useDefault", false);

        List<Map<String, Object>> overrides = new ArrayList<>();

        Map<String, Object> popupReminder = new LinkedHashMap<>();
        popupReminder.put("method", "popup");
        popupReminder.put("minutes", googleProperties.getEventReminderMinutes());

        overrides.add(popupReminder);

        reminders.put("overrides", overrides);
        event.put("reminders", reminders);

        return event;
    }

    private void addAttendeeIfValid(List<Map<String, String>> attendees, User user) {
        if (user == null || user.getEmail() == null || user.getEmail().isBlank()) {
            return;
        }

        String email = user.getEmail().trim();

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return;
        }

        Map<String, String> attendee = new LinkedHashMap<>();
        attendee.put("email", email);
        attendees.add(attendee);
    }

    private String buildDescription(StudySession session) {
        StringBuilder description = new StringBuilder();

        description.append("Session générée automatiquement par ISMS.\n\n");

        if (session.getCourse() != null) {
            description.append("Cours : ").append(session.getCourse().getTitle()).append("\n");
        }

        if (session.getMode() != null) {
            description.append("Format : ").append(session.getMode().getLabel()).append("\n");
        }

        description.append("Durée : ").append(session.getDurationMinutes()).append(" minutes\n");

        if (session.getStudentA() != null && session.getStudentB() != null) {
            description.append("Participants : ")
                    .append(session.getStudentA().getFirstName()).append(" ")
                    .append(session.getStudentA().getLastName())
                    .append(" et ")
                    .append(session.getStudentB().getFirstName()).append(" ")
                    .append(session.getStudentB().getLastName())
                    .append("\n");
        }

        if (session.getLearningObjective() != null && !session.getLearningObjective().isBlank()) {
            description.append("\nObjectif :\n").append(session.getLearningObjective());
        }

        return description.toString();
    }
}