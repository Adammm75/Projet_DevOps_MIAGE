package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.StudyMatchSuggestion;
import org.example.devopslearning.entities.StudySession;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.enums.CollaborationSessionStatus;
import org.example.devopslearning.enums.CollaborationSuggestionStatus;
import org.example.devopslearning.repositories.StudyMatchSuggestionRepository;
import org.example.devopslearning.repositories.StudySessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudySessionService {

    private final StudyMatchSuggestionRepository suggestionRepository;
    private final StudySessionRepository studySessionRepository;
    private final CollaborationNotificationService collaborationNotificationService;
    private final GoogleCalendarEventService googleCalendarEventService;
    private final GoogleMapsStudyLocationService googleMapsStudyLocationService;

    @Transactional
    public StudySession acceptSuggestion(User student, Long suggestionId) {
        StudyMatchSuggestion suggestion = suggestionRepository.findById(suggestionId)
                .orElseThrow(() -> new IllegalArgumentException("Suggestion introuvable."));

        if (!suggestion.getSuggestedStudent().getId().equals(student.getId())) {
            throw new IllegalArgumentException("Seul l'étudiant proposé peut accepter cette suggestion.");
        }

        StudySession existingSession = studySessionRepository.findBySuggestionId(suggestion.getId())
                .orElse(null);

        if (existingSession != null) {
            suggestion.setStatus(CollaborationSuggestionStatus.ACCEPTED);
            suggestion.setRespondedAt(Instant.now());
            suggestionRepository.save(suggestion);
            return existingSession;
        }

        suggestion.setStatus(CollaborationSuggestionStatus.ACCEPTED);
        suggestion.setRespondedAt(Instant.now());
        suggestionRepository.save(suggestion);

        StudySession createdSession = createSessionFromSuggestion(suggestion);

        googleMapsStudyLocationService.enrichSessionLocation(createdSession);
        googleCalendarEventService.createEventForSession(createdSession);

        collaborationNotificationService.notify(
                suggestion.getRequester(),
                suggestion.getCourse(),
                "Suggestion acceptée",
                suggestion.getSuggestedStudent().getFirstName() + " a accepté ta proposition de collaboration.");

        collaborationNotificationService.notify(
                suggestion.getSuggestedStudent(),
                suggestion.getCourse(),
                "Session d'étude créée",
                "Une session d'étude a été créée pour le cours " + suggestion.getCourse().getTitle() + ".");

        return createdSession;
    }

    @Transactional
    public void rejectSuggestion(User student, Long suggestionId) {
        StudyMatchSuggestion suggestion = suggestionRepository.findById(suggestionId)
                .orElseThrow(() -> new IllegalArgumentException("Suggestion introuvable."));

        if (!suggestion.getSuggestedStudent().getId().equals(student.getId())) {
            throw new IllegalArgumentException("Seul l'étudiant proposé peut refuser cette suggestion.");
        }

        if (suggestion.getStatus() != CollaborationSuggestionStatus.PENDING) {
            return;
        }

        suggestion.setStatus(CollaborationSuggestionStatus.REJECTED);
        suggestion.setRespondedAt(Instant.now());
        suggestionRepository.save(suggestion);

        collaborationNotificationService.notify(
                suggestion.getRequester(),
                suggestion.getCourse(),
                "Suggestion refusée",
                suggestion.getSuggestedStudent().getFirstName() + " a refusé ta proposition de collaboration.");
    }

    @Transactional
    public StudySession cancelSession(User student, Long sessionId) {
        StudySession session = studySessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session introuvable."));

        if (!isParticipant(student, session)) {
            throw new IllegalArgumentException("Tu ne peux pas annuler cette session.");
        }

        if (session.getStatus() == CollaborationSessionStatus.DONE) {
            throw new IllegalArgumentException("Une session terminée ne peut plus être annulée.");
        }

        session.setStatus(CollaborationSessionStatus.CANCELLED);
        StudySession saved = studySessionRepository.save(session);

        notifyBothStudents(
                saved,
                "Session annulée",
                "La session d'étude pour le cours " + saved.getCourse().getTitle() + " a été annulée.");

        return saved;
    }

    @Transactional
    public StudySession markSessionDone(User student, Long sessionId) {
        StudySession session = studySessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session introuvable."));

        if (!isParticipant(student, session)) {
            throw new IllegalArgumentException("Tu ne peux pas terminer cette session.");
        }

        if (session.getStatus() == CollaborationSessionStatus.CANCELLED) {
            throw new IllegalArgumentException("Une session annulée ne peut pas être terminée.");
        }

        session.setStatus(CollaborationSessionStatus.DONE);
        StudySession saved = studySessionRepository.save(session);

        notifyBothStudents(
                saved,
                "Session terminée",
                "La session d'étude pour le cours " + saved.getCourse().getTitle() + " a été marquée comme terminée.");

        return saved;
    }

    @Transactional
    public void createMissingSessionsForStudent(User student) {
        List<StudyMatchSuggestion> suggestions = suggestionRepository
                .findByRequesterIdOrSuggestedStudentIdOrderByCreatedAtDesc(student.getId(), student.getId());

        for (StudyMatchSuggestion suggestion : suggestions) {
            if (suggestion.getStatus() == CollaborationSuggestionStatus.ACCEPTED
                    && studySessionRepository.findBySuggestionId(suggestion.getId()).isEmpty()) {
                StudySession createdSession = createSessionFromSuggestion(suggestion);
                googleMapsStudyLocationService.enrichSessionLocation(createdSession);
                googleCalendarEventService.createEventForSession(createdSession);
            }
        }
    }

    public List<StudySession> mySessions(User student) {
        return studySessionRepository.findByStudentAIdOrStudentBIdOrderByScheduledForDesc(
                student.getId(),
                student.getId());
    }

    public List<StudySession> teacherSessions(User teacher) {
        return studySessionRepository.findByCourse_CreatedBy_IdOrderByScheduledForDesc(
                teacher.getId());
    }

    private StudySession createSessionFromSuggestion(StudyMatchSuggestion suggestion) {
        StudySession session = new StudySession();

        session.setSuggestion(suggestion);
        session.setCourse(suggestion.getCourse());
        session.setStudentA(suggestion.getRequester());
        session.setStudentB(suggestion.getSuggestedStudent());
        session.setMode(suggestion.getMode());
        session.setPlaceMode(suggestion.getPlaceMode());
        session.setStatus(CollaborationSessionStatus.PLANNED);
        session.setDurationMinutes(resolveDuration(suggestion));
        session.setScheduledFor(resolveScheduledDateTime(suggestion));
        session.setLocation(resolveLocation(suggestion));
        session.setMeetingLink(resolveMeetingLink(suggestion));
        session.setLearningObjective(buildLearningObjective(suggestion));

        return studySessionRepository.saveAndFlush(session);
    }

    private boolean isParticipant(User student, StudySession session) {
        return session.getStudentA().getId().equals(student.getId())
                || session.getStudentB().getId().equals(student.getId());
    }

    private void notifyBothStudents(StudySession session, String title, String content) {
        collaborationNotificationService.notify(
                session.getStudentA(),
                session.getCourse(),
                title,
                content);

        collaborationNotificationService.notify(
                session.getStudentB(),
                session.getCourse(),
                title,
                content);
    }

    private int resolveDuration(StudyMatchSuggestion suggestion) {
        if (suggestion.getProposedDurationMinutes() >= 15) {
            return suggestion.getProposedDurationMinutes();
        }

        return 60;
    }

    private LocalDateTime resolveScheduledDateTime(StudyMatchSuggestion suggestion) {
        DayOfWeek proposedDay = suggestion.getProposedDayOfWeek();
        LocalTime proposedTime = suggestion.getProposedStartTime();

        if (proposedTime == null) {
            proposedTime = LocalTime.of(18, 0);
        }

        if (proposedDay == null) {
            return LocalDateTime.now()
                    .plusDays(1)
                    .withHour(proposedTime.getHour())
                    .withMinute(proposedTime.getMinute())
                    .withSecond(0)
                    .withNano(0);
        }

        LocalDate today = LocalDate.now();
        int daysToAdd = proposedDay.getValue() - today.getDayOfWeek().getValue();

        if (daysToAdd <= 0) {
            daysToAdd += 7;
        }

        return today.plusDays(daysToAdd).atTime(proposedTime);
    }

    private String resolveLocation(StudyMatchSuggestion suggestion) {
        if (suggestion.getProposedLocation() != null && !suggestion.getProposedLocation().isBlank()) {
            return suggestion.getProposedLocation();
        }

        return switch (suggestion.getPlaceMode()) {
            case CAMPUS -> "Bibliothèque ou salle calme du campus";
            case BOTH -> "Campus ou session distante";
            case REMOTE -> "Session distante";
        };
    }

    private String resolveMeetingLink(StudyMatchSuggestion suggestion) {
        return switch (suggestion.getPlaceMode()) {
            case REMOTE, BOTH -> "À définir avec le partenaire";
            case CAMPUS -> null;
        };
    }

    private String buildLearningObjective(StudyMatchSuggestion suggestion) {
        String courseTitle = suggestion.getCourse() != null ? suggestion.getCourse().getTitle() : "le cours";

        if (suggestion.getReason() != null && !suggestion.getReason().isBlank()) {
            return "Objectif : travailler ensemble sur " + courseTitle + ". " + suggestion.getReason();
        }

        return "Objectif : réviser ensemble le cours " + courseTitle + " avec un partenaire compatible.";
    }
}