package org.example.devopslearning.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.devopslearning.dto.RegisterRequest;
import org.example.devopslearning.entities.Badge;
import org.example.devopslearning.entities.Role;
import org.example.devopslearning.repositories.BadgeRepository;
import org.example.devopslearning.repositories.RoleRepository;
import org.example.devopslearning.repositories.UserRoleRepository;
import org.example.devopslearning.services.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Crée au démarrage les données de référence indispensables sur une base vide :
 * les trois rôles, le catalogue des badges et, si ISMS_ADMIN_EMAIL et
 * ISMS_ADMIN_PASSWORD sont définis, un premier compte administrateur.
 * Idempotent : rien n'est modifié si les données existent déjà.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReferenceDataInitializer implements ApplicationRunner {

    private final RoleRepository roleRepository;
    private final BadgeRepository badgeRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserService userService;

    @Value("${isms.bootstrap.admin-email:}")
    private String adminEmail;

    @Value("${isms.bootstrap.admin-password:}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ensureRole(1L, "ROLE_ADMIN");
        ensureRole(2L, "ROLE_TEACHER");
        ensureRole(3L, "ROLE_STUDENT");

        ensureBadge("PREMIER_PAS", "Premier pas", "Première ressource consultée dans le cours.", "bi-flag-fill", "info");
        ensureBadge("ASSIDU", "Assidu", "Trois présences enregistrées.", "bi-calendar-check-fill", "success");
        ensureBadge("REGULIER", "Régulier", "Cinq devoirs rendus.", "bi-journal-check", "primary");
        ensureBadge("EXPLORATEUR", "Explorateur", "Toutes les ressources du cours ont été consultées.", "bi-compass-fill", "secondary");
        ensureBadge("QUIZ_MASTER", "Quiz master", "Trois QCM réussis.", "bi-patch-check-fill", "warning");
        ensureBadge("COMPREHENSION_LV", "Compréhension", "Niveau Compréhension atteint.", "bi-lightbulb-fill", "info");
        ensureBadge("MAITRISE_LV", "Maîtrise", "Niveau Maîtrise atteint.", "bi-trophy-fill", "danger");

        bootstrapAdminIfConfigured();
    }

    private void ensureRole(Long id, String name) {
        if (roleRepository.findByName(name).isEmpty() && !roleRepository.existsById(id)) {
            Role role = new Role();
            role.setId(id);
            role.setName(name);
            roleRepository.save(role);
            log.info("Rôle créé : {}", name);
        }
    }

    private void ensureBadge(String code, String label, String description, String icon, String color) {
        if (!badgeRepository.existsByCode(code)) {
            Badge badge = new Badge();
            badge.setCode(code);
            badge.setLabel(label);
            badge.setDescription(description);
            badge.setIconUrl(icon);
            badge.setColor(color);
            badgeRepository.save(badge);
        }
    }

    private void bootstrapAdminIfConfigured() {
        if (adminEmail == null || adminEmail.isBlank() || adminPassword == null || adminPassword.isBlank()) {
            return;
        }
        boolean adminExists = userRoleRepository.findAll().stream()
                .anyMatch(ur -> "ROLE_ADMIN".equals(ur.getRole().getName()));
        if (adminExists) {
            return;
        }
        RegisterRequest request = new RegisterRequest();
        request.setEmail(adminEmail.trim());
        request.setPassword(adminPassword);
        request.setFirstName("Administrateur");
        request.setLastName("ISMS");
        userService.registerUser(request, "ROLE_ADMIN");
        log.info("Compte administrateur initial créé : {}", adminEmail);
    }
}
