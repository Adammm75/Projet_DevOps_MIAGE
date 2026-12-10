package org.example.devopslearning.controllers;

import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.repositories.CourseEnrollmentRepository;
import org.example.devopslearning.repositories.CourseResourceRepositoryy;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Recherche de cours à partir des mots-clés de leurs ressources.
 * Chaque utilisateur ne voit que les cours auxquels il a accès :
 * étudiant = cours où il est inscrit, enseignant = ses cours, administrateur = tous.
 */
@RestController
@RequestMapping("/api/v1/resources")
public class SearchController {

    private final CourseResourceRepositoryy resourceRepository;
    private final CourseEnrollmentRepository enrollmentRepository;

    public SearchController(CourseResourceRepositoryy resourceRepository,
                            CourseEnrollmentRepository enrollmentRepository) {
        this.resourceRepository = resourceRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @GetMapping("/search")
    public ResponseEntity<List<Map<String, Object>>> search(@RequestParam String q,
                                                            @AuthenticationPrincipal User user) {
        String keyword = q == null ? "" : q.trim();
        if (keyword.isEmpty() || user == null) {
            return ResponseEntity.ok(List.of());
        }

        Map<Long, Map<String, Object>> courses = new LinkedHashMap<>();
        resourceRepository.searchByKeyword(keyword).stream()
                .map(r -> r.getCourse())
                .filter(Objects::nonNull)
                .filter(c -> canSee(user, c))
                .forEach(c -> courses.putIfAbsent(c.getId(), Map.of(
                        "id", c.getId(),
                        "code", c.getCode() != null ? c.getCode() : "",
                        "title", c.getTitle() != null ? c.getTitle() : "")));

        return ResponseEntity.ok(List.copyOf(courses.values()));
    }

    private boolean canSee(User user, Cours course) {
        if (user.hasRole("ROLE_ADMIN")) {
            return true;
        }
        if (user.hasRole("ROLE_TEACHER")) {
            return course.getCreatedBy() != null && course.getCreatedBy().getId().equals(user.getId());
        }
        return enrollmentRepository.existsByCourseIdAndStudentId(course.getId(), user.getId());
    }
}
