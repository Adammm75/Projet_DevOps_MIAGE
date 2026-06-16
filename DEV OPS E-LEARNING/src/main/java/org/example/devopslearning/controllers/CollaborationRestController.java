package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.StudyMatchSuggestion;
import org.example.devopslearning.entities.StudySession;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.services.StudyMatchingEngineService;
import org.example.devopslearning.services.StudySessionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/collaboration")
@RequiredArgsConstructor
public class CollaborationRestController {

    private final StudyMatchingEngineService matchingEngineService;
    private final StudySessionService studySessionService;

    @PostMapping("/courses/{courseId}/generate")
    public List<Map<String, Object>> generate(@AuthenticationPrincipal User currentUser, @PathVariable Long courseId) {
        return matchingEngineService.generateSuggestions(currentUser, courseId).stream().map(this::suggestionJson).toList();
    }

    @GetMapping("/suggestions/me")
    public List<Map<String, Object>> mySuggestions(@AuthenticationPrincipal User currentUser) {
        return matchingEngineService.mySuggestions(currentUser).stream().map(this::suggestionJson).toList();
    }

    @PostMapping("/suggestions/{id}/accept")
    public Map<String, Object> accept(@AuthenticationPrincipal User currentUser, @PathVariable Long id) {
        return sessionJson(studySessionService.acceptSuggestion(currentUser, id));
    }

    @PostMapping("/suggestions/{id}/reject")
    public Map<String, Object> reject(@AuthenticationPrincipal User currentUser, @PathVariable Long id) {
        studySessionService.rejectSuggestion(currentUser, id);
        return Map.of("status", "REJECTED");
    }

    @GetMapping("/sessions/me")
    public List<Map<String, Object>> mySessions(@AuthenticationPrincipal User currentUser) {
        return studySessionService.mySessions(currentUser).stream().map(this::sessionJson).toList();
    }

    private Map<String, Object> suggestionJson(StudyMatchSuggestion suggestion) {
        return Map.of(
                "id", suggestion.getId(),
                "course", suggestion.getCourse().getTitle(),
                "requester", suggestion.getRequester().getFirstName() + " " + suggestion.getRequester().getLastName(),
                "suggestedStudent", suggestion.getSuggestedStudent().getFirstName() + " " + suggestion.getSuggestedStudent().getLastName(),
                "mode", suggestion.getMode().name(),
                "modeLabel", suggestion.getMode().getLabel(),
                "status", suggestion.getStatus().name(),
                "matchScore", suggestion.getMatchScore(),
                "commonSlot", suggestion.getCommonSlotLabel(),
                "reason", suggestion.getReason()
        );
    }

    private Map<String, Object> sessionJson(StudySession session) {
        return Map.of(
                "id", session.getId(),
                "course", session.getCourse().getTitle(),
                "studentA", session.getStudentA().getFirstName() + " " + session.getStudentA().getLastName(),
                "studentB", session.getStudentB().getFirstName() + " " + session.getStudentB().getLastName(),
                "mode", session.getMode().name(),
                "status", session.getStatus().name(),
                "scheduledFor", session.getScheduledFor().toString(),
                "durationMinutes", session.getDurationMinutes(),
                "location", session.getLocation() == null ? "" : session.getLocation()
        );
    }
}
