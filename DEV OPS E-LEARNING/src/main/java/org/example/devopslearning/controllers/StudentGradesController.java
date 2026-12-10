package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.NotesCour;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.services.StudentGradesService;
import org.example.devopslearning.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Map;

/**
 * Notes de l'étudiant connecté : moyenne générale et note finale par cours.
 */
@Controller
@RequestMapping("/student/grades")
@RequiredArgsConstructor
public class StudentGradesController {

    private final StudentGradesService gradesService;
    private final UserService userService;

    @GetMapping
    public String viewGrades(Authentication auth, Model model) {
        User student = userService.findByEmail(auth.getName());

        List<NotesCour> notes = gradesService.getAllGrades(student.getId());
        Map<String, Object> stats = gradesService.calculateStatistics(student.getId());
        int gradedCount = ((Number) stats.getOrDefault("totalGrades", 0)).intValue();

        model.addAttribute("notes", notes);
        model.addAttribute("stats", stats);
        // Pas de moyenne affichée tant qu'aucune note finale n'est publiée
        model.addAttribute("averageGrade", gradedCount > 0 ? stats.get("averageGrade") : null);
        model.addAttribute("totalNotes", gradedCount);

        return "grades/student-grades";
    }
}
