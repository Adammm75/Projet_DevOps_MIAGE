package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.services.GoogleCalendarEventService;
import org.example.devopslearning.services.GoogleCalendarOAuthService;
import org.example.devopslearning.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/student/collaboration/google")
public class GoogleCalendarController {

    private final GoogleCalendarOAuthService googleCalendarOAuthService;
    private final GoogleCalendarEventService googleCalendarEventService;
    private final UserService userService;

    @GetMapping("/connect")
    public String connect(Authentication authentication,
            RedirectAttributes redirectAttributes) {
        User user = currentUser(authentication);

        try {
            String authorizationUrl = googleCalendarOAuthService.buildAuthorizationUrl(user);
            return "redirect:" + authorizationUrl;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/student/collaboration#google-calendar";
        }
    }

    @GetMapping("/callback")
    public String callback(Authentication authentication,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String error,
            RedirectAttributes redirectAttributes) {
        User user = currentUser(authentication);

        if (error != null && !error.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Connexion Google refusée : " + error);
            return "redirect:/student/collaboration#google-calendar";
        }

        try {
            googleCalendarOAuthService.exchangeCodeAndConnect(user, code, state);
            googleCalendarEventService.createMissingCalendarEventsForStudent(user);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Google Calendar connecté. Les événements des sessions planifiées ont été synchronisés.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/student/collaboration#google-calendar";
    }

    @PostMapping("/disconnect")
    public String disconnect(Authentication authentication,
            RedirectAttributes redirectAttributes) {
        User user = currentUser(authentication);

        googleCalendarOAuthService.disconnect(user);
        redirectAttributes.addFlashAttribute("success", "Google Calendar déconnecté.");

        return "redirect:/student/collaboration#google-calendar";
    }

    private User currentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("Utilisateur non authentifié.");
        }

        return userService.findByEmail(authentication.getName());
    }
}