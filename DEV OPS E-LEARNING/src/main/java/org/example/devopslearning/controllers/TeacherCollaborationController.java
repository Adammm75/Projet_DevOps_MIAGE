package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.repositories.CoursRepository;
import org.example.devopslearning.repositories.StudyMatchSuggestionRepository;
import org.example.devopslearning.repositories.StudySessionRepository;
import org.example.devopslearning.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import org.example.devopslearning.entities.StudySession;
import org.example.devopslearning.repositories.StudySessionExternalIntegrationRepository;
import org.example.devopslearning.services.GoogleCalendarOAuthService;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/teacher/collaboration")
public class TeacherCollaborationController {

    private final CoursRepository coursRepository;
    private final StudyMatchSuggestionRepository studyMatchSuggestionRepository;
    private final StudySessionRepository studySessionRepository;
    private final UserService userService;
    private final GoogleCalendarOAuthService googleCalendarOAuthService;
    private final StudySessionExternalIntegrationRepository externalIntegrationRepository;

    @GetMapping
    public String index(Authentication authentication, Model model) {
        User currentUser = currentUser(authentication);

        List<Cours> courses = coursRepository.findAll()
                .stream()
                .filter(course -> course.getCreatedBy() != null)
                .filter(course -> course.getCreatedBy().getId().equals(currentUser.getId()))
                .toList();

        model.addAttribute("courses", courses);
        model.addAttribute("suggestions", studyMatchSuggestionRepository
                .findTop20ByCourse_CreatedBy_IdOrderByCreatedAtDesc(currentUser.getId()));
        // Sessions organisées par les étudiants dans les cours de cet enseignant
        List<StudySession> sessions = studySessionRepository
                .findByCourse_CreatedBy_IdOrderByScheduledForDesc(currentUser.getId());

        Map<Long, String> calendarLinks = new HashMap<>();

        for (StudySession session : sessions) {
            externalIntegrationRepository.findBySessionId(session.getId())
                    .filter(integration -> integration.getCalendarHtmlLink() != null)
                    .ifPresent(integration -> calendarLinks.put(session.getId(), integration.getCalendarHtmlLink()));
        }

        model.addAttribute("sessions", sessions);
        model.addAttribute("calendarLinks", calendarLinks);
        model.addAttribute("googleCalendarEnabled", googleCalendarOAuthService.isCalendarConfigured());
        model.addAttribute("googleCalendarConnected", googleCalendarOAuthService.isConnected(currentUser));

        return "teacher/collaboration/index";
    }

    @GetMapping("/course")
    public String courseSuggestions(Authentication authentication,
            @RequestParam Long courseId,
            Model model) {
        User currentUser = currentUser(authentication);

        Cours course = coursRepository.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cours introuvable."));

        if (course.getCreatedBy() == null || !course.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Vous ne pouvez consulter que vos propres cours.");
        }

        model.addAttribute("course", course);
        model.addAttribute("suggestions", studyMatchSuggestionRepository.findByCourseIdOrderByMatchScoreDesc(courseId));

        return "teacher/collaboration/course-suggestions";
    }

    private User currentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("Utilisateur non authentifié.");
        }

        return userService.findByEmail(authentication.getName());
    }
}