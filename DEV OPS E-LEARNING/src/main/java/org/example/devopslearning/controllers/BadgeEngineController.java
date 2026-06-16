package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.*;
import org.example.devopslearning.repositories.*;
import org.example.devopslearning.services.BadgeEngineService;
import org.example.devopslearning.services.CoursService;
import org.example.devopslearning.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Feature 6 — Badge Engine
 * Routes distinctes de la Feature 3 (progression pédagogique %)
 *
 *  Étudiant  : /badges/student          → sélection cours
 *              /badges/student/{courseId} → mon tableau de bord XP
 *  Enseignant: /badges/teacher/{courseId} → vue groupe niveaux+badges
 */
@Controller
@RequestMapping("/badges")
@RequiredArgsConstructor
public class BadgeEngineController {

    private final BadgeEngineService     badgeEngine;
    private final UserService            userService;
    private final CoursService           coursService;
    private final CoursRepository        coursRepository;
    private final CourseEnrollmentRepository enrollmentRepository;
    private final CoursClassRepository          coursClassRepository;
    private final InscriptionsClassRepository    inscriptionsClassRepository;
    private final CourseTeacherRepository    courseTeacherRepository;

    // =========================================================================
    // CÔTÉ ÉTUDIANT
    // =========================================================================

    /** Sélection du cours pour voir ses XP */
    @GetMapping("/student")
    public String studentSelect(Authentication auth, Model model) {
        User student = userService.findByEmail(auth.getName());

        // Chemin 1 : cours_enrollments (inscription directe)
        java.util.Set<Long> courseIds = new java.util.LinkedHashSet<>();
        java.util.List<Cours> cours   = new java.util.ArrayList<>();

        enrollmentRepository.findByStudentId(student.getId())
                .forEach(e -> { if (courseIds.add(e.getCourse().getId())) cours.add(e.getCourse()); });

        // Chemin 2 : inscriptions_classes → cours_classes (inscription via classe)
        inscriptionsClassRepository.findByEtudiantId(student.getId()).forEach(ins -> {
            Long classeId = ins.getClasse().getId();
            coursClassRepository.findByClasseId(classeId).forEach(cc -> {
                if (courseIds.add(cc.getCours().getId())) cours.add(cc.getCours());
            });
        });

        model.addAttribute("cours", cours);
        return "badges/student-badges-select";
    }

    /** Tableau de bord XP d'un étudiant pour un cours */
    @GetMapping("/student/{courseId}")
    public String studentBadges(@PathVariable Long courseId, Authentication auth, Model model) {
        User student = userService.findByEmail(auth.getName());
        Cours course = coursService.getById(courseId);

        BadgeEngineService.StudentBadgesSummaryDTO summary =
                badgeEngine.getSummaryForStudent(student.getId(), courseId);

        model.addAttribute("course",   course);
        model.addAttribute("summary",  summary);
        return "badges/student-badges";
    }

    // =========================================================================
    // CÔTÉ ENSEIGNANT
    // =========================================================================

    /** Sélection du cours pour la vue groupe */
    @GetMapping("/teacher")
    public String teacherSelect(Authentication auth, Model model) {
        User teacher = userService.findByEmail(auth.getName());

        List<Cours> cours = courseTeacherRepository.findByTeacherId(teacher.getId())
                .stream()
                .map(ct -> ct.getCourse())
                .toList();

        // Fusionner avec cours créés
        List<Cours> created = coursRepository.findByCreatedBy(teacher);
        java.util.Set<Long> ids = new java.util.HashSet<>();
        java.util.List<Cours> all = new java.util.ArrayList<>();
        for (Cours c : created)  if (ids.add(c.getId())) all.add(c);
        for (Cours c : cours)    if (ids.add(c.getId())) all.add(c);

        model.addAttribute("cours", all);
        return "badges/teacher-badges-select";
    }

    /** Vue groupe : niveaux, badges, classement, étudiants en difficulté */
    @GetMapping("/teacher/{courseId}")
    public String teacherBadges(@PathVariable Long courseId, Model model) {
        Cours course = coursService.getById(courseId);
        BadgeEngineService.TeacherBadgeOverviewDTO overview =
                badgeEngine.getOverviewForTeacher(courseId);

        model.addAttribute("course",   course);
        model.addAttribute("overview", overview);
        model.addAttribute("levels",   StudentPoints.AcademicLevel.values());
        return "badges/teacher-badges";
    }
}