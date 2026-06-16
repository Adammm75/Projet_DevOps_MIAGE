package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.devopslearning.entities.CourseRessource;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.services.BadgeEngineService;
import org.example.devopslearning.services.CourseAccessService;
import org.example.devopslearning.services.UserService;
import org.example.devopslearning.services.CoursService;
import org.springframework.security.core.Authentication;
import org.example.devopslearning.entities.PointTransaction.PointReason;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Controller
@RequestMapping("/resources")
@RequiredArgsConstructor
public class CourseResourceController {

    private final CoursService coursService;
    private final CourseAccessService courseAccessService;
    private final UserService userService;
    private final BadgeEngineService badgeEngineService;

    @GetMapping("/{resourceId}/download")
    public String download(@PathVariable Long resourceId, Authentication auth) {
        try {
            log.debug("Téléchargement ressource id={}", resourceId);

            User user = userService.findByEmail(auth.getName());
            Long courseId = coursService.getCourseIdByResource(resourceId);

            if (courseId != null && courseAccessService.isStudent(user) &&
                    !courseAccessService.canAccessCourse(user.getId(), courseId)) {
                log.warn("Accès refusé ressource id={} user={}", resourceId, user.getEmail());
                return "redirect:/dashboard?error=access-denied";
            }

            CourseRessource resource = coursService.getResourceById(resourceId);
            log.debug("Ressource trouvée: {}", resource.getTitle());

            String fileUrl = resource.getUrl();
            if (fileUrl == null || fileUrl.trim().isEmpty()) {
                fileUrl = resource.getS3AudioUrl();
            }

            if (fileUrl == null || fileUrl.trim().isEmpty()) {
                log.warn("Aucune URL pour ressource id={}", resourceId);
                return "redirect:/teacher/resources?error=no-url";
            }

            return "redirect:" + fileUrl;

        } catch (Exception e) {
            log.error("Erreur téléchargement ressource id={}", resourceId, e);
            return "redirect:/teacher/resources?error=download-failed";
        }
    }

    @GetMapping("/{resourceId}/open")
    public String open(@PathVariable Long resourceId, Authentication auth) {
        try {
            log.debug("Visualisation ressource id={}", resourceId);

            User user = userService.findByEmail(auth.getName());
            Long courseId = coursService.getCourseIdByResource(resourceId);

            if (courseId != null && courseAccessService.isStudent(user) &&
                    !courseAccessService.canAccessCourse(user.getId(), courseId)) {
                log.warn("Accès refusé ressource id={} user={}", resourceId, user.getEmail());
                return "redirect:/dashboard?error=access-denied";
            }

            CourseRessource resource = coursService.getResourceById(resourceId);

            String fileUrl = resource.getUrl();
            if (fileUrl == null || fileUrl.trim().isEmpty()) {
                fileUrl = resource.getS3AudioUrl();
            }

            if (fileUrl == null || fileUrl.trim().isEmpty()) {
                log.warn("Aucune URL pour ressource id={}", resourceId);
                return "redirect:/teacher/resources?error=no-url";
            }

            try {
                if (courseAccessService.isStudent(user) && courseId != null) {
                    org.example.devopslearning.entities.Cours course = coursService.getById(courseId);
                    badgeEngineService.awardPoints(user, course, PointReason.RESOURCE_CONSULTED, resource.getId());
                }
            } catch (Exception ignored) {}

            return "redirect:" + fileUrl;

        } catch (Exception e) {
            log.error("Erreur visualisation ressource id={}", resourceId, e);
            return "redirect:/teacher/resources?error=open-failed";
        }
    }
}
