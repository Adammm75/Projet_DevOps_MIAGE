package org.example.devopslearning.web;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.repositories.MessageRepository;
import org.example.devopslearning.repositories.NotificationRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Informations affichées dans le layout commun (nom, initiales, compteurs).
 * Appelé depuis Thymeleaf via ${@layoutInfo...} : les requêtes ne sont exécutées
 * que lors du rendu d'une page HTML, jamais pour les appels d'API.
 */
@Component("layoutInfo")
@RequiredArgsConstructor
public class LayoutInfo {

    private final NotificationRepository notificationRepository;
    private final MessageRepository messageRepository;

    public User user(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof User user) {
            return user;
        }
        return null;
    }

    public String displayName(Authentication auth) {
        User u = user(auth);
        if (u == null) {
            return auth != null ? auth.getName() : "";
        }
        return (nullToEmpty(u.getFirstName()) + " " + nullToEmpty(u.getLastName())).trim();
    }

    public String firstName(Authentication auth) {
        User u = user(auth);
        return u != null && u.getFirstName() != null ? u.getFirstName() : "";
    }

    public String initials(Authentication auth) {
        User u = user(auth);
        if (u == null) {
            return "?";
        }
        String first = nullToEmpty(u.getFirstName());
        String last = nullToEmpty(u.getLastName());
        String result = (first.isEmpty() ? "" : first.substring(0, 1)) + (last.isEmpty() ? "" : last.substring(0, 1));
        return result.isEmpty() ? "?" : result.toUpperCase();
    }

    public String roleLabel(Authentication auth) {
        if (auth == null) {
            return "";
        }
        for (var authority : auth.getAuthorities()) {
            switch (authority.getAuthority()) {
                case "ROLE_ADMIN": return "Administration";
                case "ROLE_TEACHER": return "Enseignant·e";
                case "ROLE_STUDENT": return "Étudiant·e";
                default: break;
            }
        }
        return "";
    }

    public long unreadNotifications(Authentication auth) {
        User u = user(auth);
        return u == null ? 0 : notificationRepository.countByUserIdAndIsReadFalse(u.getId());
    }

    public long unreadMessages(Authentication auth) {
        User u = user(auth);
        return u == null ? 0 : messageRepository.countByRecipientIdAndIsReadFalse(u.getId());
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s.trim();
    }
}
