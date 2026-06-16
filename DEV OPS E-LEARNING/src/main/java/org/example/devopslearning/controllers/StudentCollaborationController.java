package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.enums.CollaborationPlaceMode;
import org.example.devopslearning.repositories.StudyMatchSuggestionRepository;
import org.example.devopslearning.repositories.StudySessionRepository;
import org.example.devopslearning.services.CollaborationProfileService;
import org.example.devopslearning.services.StudentAvailabilityService;
import org.example.devopslearning.services.StudyMatchingEngineService;
import org.example.devopslearning.services.StudySessionService;
import org.example.devopslearning.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.example.devopslearning.services.CourseAccessService;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.example.devopslearning.config.GoogleIntegrationProperties;
import org.example.devopslearning.services.GoogleCalendarOAuthService;
import org.example.devopslearning.entities.StudySession;
import org.example.devopslearning.repositories.StudySessionExternalIntegrationRepository;
import org.example.devopslearning.services.GoogleCalendarEventService;
import org.example.devopslearning.services.GoogleCalendarOAuthService;
import org.example.devopslearning.services.GoogleMapsStudyLocationService;

import java.util.HashMap;
import java.util.Map;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@RequestMapping("/student/collaboration")
public class StudentCollaborationController {

    private final CollaborationProfileService collaborationProfileService;
    private final StudentAvailabilityService studentAvailabilityService;
    private final StudyMatchingEngineService studyMatchingEngineService;
    private final StudySessionService studySessionService;
    private final StudyMatchSuggestionRepository studyMatchSuggestionRepository;
    private final StudySessionRepository studySessionRepository;
    private final UserService userService;
    private final CourseAccessService courseAccessService;
    private final GoogleIntegrationProperties googleIntegrationProperties;
    private final GoogleCalendarOAuthService googleCalendarOAuthService;
    private final GoogleCalendarEventService googleCalendarEventService;
    private final StudySessionExternalIntegrationRepository externalIntegrationRepository;
    private final GoogleMapsStudyLocationService googleMapsStudyLocationService;

    @GetMapping
    public String index(Authentication authentication, Model model) {
        User student = currentUser(authentication);
        studySessionService.createMissingSessionsForStudent(student);
        List<Cours> courses = courseAccessService.getCoursAccessibles(student.getId());

        model.addAttribute("profile", collaborationProfileService.getOrCreate(student));
        model.addAttribute("availabilities", studentAvailabilityService.findActive(student));
        model.addAttribute("suggestions", studyMatchSuggestionRepository
                .findByRequesterIdOrSuggestedStudentIdOrderByCreatedAtDesc(student.getId(), student.getId()));
        List<StudySession> sessions = studySessionRepository
                .findByStudentAIdOrStudentBIdOrderByScheduledForDesc(student.getId(), student.getId());

        Map<Long, String> calendarStatuses = new HashMap<>();
        Map<Long, String> calendarErrors = new HashMap<>();
        Map<Long, String> calendarLinks = new HashMap<>();
        Map<Long, String> mapsStatuses = new HashMap<>();
        Map<Long, String> mapsErrors = new HashMap<>();
        Map<Long, String> mapsPlaces = new HashMap<>();
        Map<Long, String> mapsAddresses = new HashMap<>();
        Map<Long, Integer> mapsDurations = new HashMap<>();
        Map<Long, Integer> mapsDistances = new HashMap<>();

        for (StudySession session : sessions) {
            externalIntegrationRepository.findBySessionId(session.getId()).ifPresent(integration -> {
                calendarStatuses.put(session.getId(), integration.getIntegrationStatus());

                if (integration.getLastError() != null && !integration.getLastError().isBlank()) {
                    calendarErrors.put(session.getId(), integration.getLastError());
                }

                if (integration.getCalendarHtmlLink() != null && !integration.getCalendarHtmlLink().isBlank()) {
                    calendarLinks.put(session.getId(), integration.getCalendarHtmlLink());
                }

                mapsStatuses.put(session.getId(), integration.getMapsStatus());

                if (integration.getMapsLastError() != null && !integration.getMapsLastError().isBlank()) {
                    mapsErrors.put(session.getId(), integration.getMapsLastError());
                }

                if (integration.getSuggestedPlaceName() != null && !integration.getSuggestedPlaceName().isBlank()) {
                    mapsPlaces.put(session.getId(), integration.getSuggestedPlaceName());
                }

                if (integration.getSuggestedPlaceAddress() != null
                        && !integration.getSuggestedPlaceAddress().isBlank()) {
                    mapsAddresses.put(session.getId(), integration.getSuggestedPlaceAddress());
                }

                if (integration.getRouteDurationMinutes() != null) {
                    mapsDurations.put(session.getId(), integration.getRouteDurationMinutes());
                }

                if (integration.getRouteDistanceMeters() != null) {
                    mapsDistances.put(session.getId(), integration.getRouteDistanceMeters());
                }
            });
        }
        model.addAttribute("sessions", sessions);
        model.addAttribute("calendarStatuses", calendarStatuses);
        model.addAttribute("calendarErrors", calendarErrors);
        model.addAttribute("calendarLinks", calendarLinks);
        model.addAttribute("mapsStatuses", mapsStatuses);
        model.addAttribute("mapsErrors", mapsErrors);
        model.addAttribute("mapsPlaces", mapsPlaces);
        model.addAttribute("mapsAddresses", mapsAddresses);
        model.addAttribute("mapsDurations", mapsDurations);
        model.addAttribute("mapsDistances", mapsDistances);
        model.addAttribute("googleMapsEnabled", googleIntegrationProperties.isMapsEnabled());
        model.addAttribute("googleCalendarEnabled", googleIntegrationProperties.isCalendarEnabled());
        model.addAttribute("googleCalendarConnected", googleCalendarOAuthService.isConnected(student));
        model.addAttribute("courses", courses);
        model.addAttribute("placeModes", CollaborationPlaceMode.values());
        model.addAttribute("days", DayOfWeek.values());
        model.addAttribute("currentUserId", student.getId());
        model.addAttribute("googleCalendarEnabled", googleIntegrationProperties.isCalendarEnabled());
        model.addAttribute("googleCalendarConnected", googleCalendarOAuthService.isConnected(student));

        log.debug("Google Calendar enabled={}", googleIntegrationProperties.isCalendarEnabled());

        return "student/collaboration/index";
    }

    @GetMapping("/availability")
    public String availabilityPage() {
        return "redirect:/student/collaboration#dispos";
    }

    @GetMapping("/profile")
    public String profilePage() {
        return "redirect:/student/collaboration#profil";
    }

    @GetMapping("/suggestions")
    public String suggestionsPage() {
        return "redirect:/student/collaboration#suggestions";
    }

    @GetMapping("/sessions")
    public String sessionsPage() {
        return "redirect:/student/collaboration#sessions";
    }

    @PostMapping("/profile")
    public String updateProfile(Authentication authentication,
            @RequestParam(defaultValue = "false") boolean matchingEnabled,
            @RequestParam(defaultValue = "BOTH") CollaborationPlaceMode preferredPlaceMode,
            @RequestParam(defaultValue = "2") int preferredGroupSize,
            @RequestParam(defaultValue = "30") int maxTravelMinutes,
            @RequestParam(defaultValue = "3") int maxWeeklyTutoring,
            @RequestParam(required = false) String learningGoal) {
        User student = currentUser(authentication);

        collaborationProfileService.update(
                student,
                matchingEnabled,
                preferredPlaceMode,
                preferredGroupSize,
                maxTravelMinutes,
                maxWeeklyTutoring,
                learningGoal);

        return "redirect:/student/collaboration";
    }

    @PostMapping("/availability")
    public String addAvailability(Authentication authentication,
            @RequestParam DayOfWeek dayOfWeek,
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam(defaultValue = "BOTH") CollaborationPlaceMode placeMode) {
        User student = currentUser(authentication);

        studentAvailabilityService.addAvailability(
                student,
                dayOfWeek,
                LocalTime.parse(startTime),
                LocalTime.parse(endTime),
                placeMode);

        return "redirect:/student/collaboration#dispos";
    }

    @PostMapping("/availability/{id}/delete")
    public String deleteAvailability(Authentication authentication,
            @PathVariable Long id) {
        User student = currentUser(authentication);
        studentAvailabilityService.deleteAvailability(student, id);

        return "redirect:/student/collaboration#dispos";
    }

    @PostMapping("/generate")
    public String generateSuggestions(Authentication authentication,
            @RequestParam Long courseId,
            RedirectAttributes redirectAttributes) {
        User student = currentUser(authentication);

        try {
            int count = studyMatchingEngineService.generateSuggestions(student, courseId).size();

            if (count == 0) {
                redirectAttributes.addFlashAttribute(
                        "success",
                        "Aucune nouvelle suggestion créée : soit il n'y a pas de partenaire compatible, soit une suggestion existe déjà.");
            } else {
                redirectAttributes.addFlashAttribute(
                        "success",
                        count + " suggestion(s) générée(s) avec succès.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/student/collaboration#suggestions";
    }

    @PostMapping("/suggestions/{id}/accept")
    public String acceptSuggestion(Authentication authentication,
            @PathVariable Long id) {
        User student = currentUser(authentication);
        studySessionService.acceptSuggestion(student, id);

        return "redirect:/student/collaboration#sessions";
    }

    @PostMapping("/suggestions/{id}/reject")
    public String rejectSuggestion(Authentication authentication,
            @PathVariable Long id) {
        User student = currentUser(authentication);
        studySessionService.rejectSuggestion(student, id);

        return "redirect:/student/collaboration#suggestions";
    }

    private User currentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("Utilisateur non authentifié.");
        }

        return userService.findByEmail(authentication.getName());
    }

    @PostMapping("/sessions/{id}/cancel")
    public String cancelSession(Authentication authentication,
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        User student = currentUser(authentication);

        try {
            studySessionService.cancelSession(student, id);
            redirectAttributes.addFlashAttribute("success", "Session annulée avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/student/collaboration#sessions";
    }

    @PostMapping("/sessions/{id}/done")
    public String markSessionDone(Authentication authentication,
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        User student = currentUser(authentication);

        try {
            studySessionService.markSessionDone(student, id);
            redirectAttributes.addFlashAttribute("success", "Session marquée comme terminée.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/student/collaboration#sessions";
    }

    @PostMapping("/google/sync")
    public String syncGoogleCalendar(Authentication authentication,
            RedirectAttributes redirectAttributes) {
        User student = currentUser(authentication);

        try {
            googleCalendarEventService.createMissingCalendarEventsForStudent(student);
            redirectAttributes.addFlashAttribute("success", "Synchronisation Google Calendar relancée.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/student/collaboration#sessions";
    }

    @PostMapping("/maps/sync")
    public String syncGoogleMaps(Authentication authentication,
            RedirectAttributes redirectAttributes) {
        User student = currentUser(authentication);

        try {
            List<StudySession> sessions = studySessionRepository
                    .findByStudentAIdOrStudentBIdOrderByScheduledForDesc(student.getId(), student.getId());

            int count = 0;

            for (StudySession session : sessions) {
                googleMapsStudyLocationService.enrichSessionLocation(session);
                count++;
            }

            redirectAttributes.addFlashAttribute("success", count + " session(s) synchronisée(s) avec Google Maps.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/student/collaboration#google-maps";
    }
}