package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.repositories.CoursRepository;
import org.example.devopslearning.repositories.UserRepository;
import org.example.devopslearning.services.ProgressionService;
import org.example.devopslearning.services.ProgressionService.CourseProgressDTO;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/progression")
@RequiredArgsConstructor
public class ProgressionController {

    private final ProgressionService progressionService;
    private final CoursRepository    coursRepository;
    private final UserRepository     userRepository;

    // -----------------------------------------------------------------------
    // PAGE PRINCIPALE ÉTUDIANT — /progression/student
    //
    // Cas d'usage user story :
    //   L'étudiant voit d'un coup :  Java 65%  |  BDD 40%  |  Management 90%
    //   Il comprend immédiatement où concentrer ses efforts.
    //
    // On calcule getStudentProgression() qui retourne la liste complète
    // avec le % de chaque cours déjà calculé et trié.
    // -----------------------------------------------------------------------
    @GetMapping("/student")
    public String mesProgressions(@AuthenticationPrincipal UserDetails userDetails, Model model) {

        Long studentId = extractUserId(userDetails);

        // Liste triée (meilleure progression en premier) avec % calculé
        List<CourseProgressDTO> progressions = progressionService.getStudentProgression(studentId);

        // Moyenne globale toutes matières
        int globalProgress   = progressionService.getGlobalProgressPercent(studentId);
        BigDecimal globalAvg = progressionService.getGlobalAverage(studentId);

        model.addAttribute("progressions",   progressions);
        model.addAttribute("globalProgress", globalProgress);
        model.addAttribute("globalAverage",  globalAvg);

        return "progression/student-progression-select";
    }

    // -----------------------------------------------------------------------
    // DÉTAIL D'UN COURS — /progression/student/{courseId}
    // -----------------------------------------------------------------------
    @GetMapping("/student/{courseId}")
    public String detailCours(@PathVariable Long courseId,
                              @AuthenticationPrincipal UserDetails userDetails,
                              Model model) {

        Long studentId = extractUserId(userDetails);

        Cours course = coursRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Cours introuvable : " + courseId));

        CourseProgressDTO progression = progressionService.buildCourseProgress(studentId, course);
        int globalProgress            = progressionService.getGlobalProgressPercent(studentId);
        BigDecimal globalAvg          = progressionService.getGlobalAverage(studentId);

        model.addAttribute("course",         course);
        model.addAttribute("progression",    progression);
        model.addAttribute("globalProgress", globalProgress);
        model.addAttribute("globalAverage",  globalAvg);

        return "progression/student-progression";
    }

    // -----------------------------------------------------------------------
    private Long extractUserId(UserDetails userDetails) {
        if (userDetails == null) throw new RuntimeException("Utilisateur non authentifié");
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"))
                .getId();
    }
}