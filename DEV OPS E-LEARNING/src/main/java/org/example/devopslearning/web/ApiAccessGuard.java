package org.example.devopslearning.web;

import org.example.devopslearning.entities.User;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Contrôle d'accès commun aux API qui reçoivent un identifiant d'utilisateur :
 * un étudiant ne peut agir que sur ses propres données, le personnel sur toutes.
 */
public final class ApiAccessGuard {

    private ApiAccessGuard() {
    }

    public static void requireSelfOrStaff(User current, Long targetUserId) {
        if (current == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        boolean staff = current.hasRole("ROLE_TEACHER") || current.hasRole("ROLE_ADMIN");
        if (!staff && !current.getId().equals(targetUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès refusé");
        }
    }
}
