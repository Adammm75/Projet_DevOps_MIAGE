package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.repositories.CoursRepository;
import org.example.devopslearning.repositories.CourseTeacherRepository;
import org.example.devopslearning.repositories.UserRepository;
import org.example.devopslearning.services.ProgressionService;
import org.example.devopslearning.services.ProgressionService.StudentProgressDTO;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/teacher")
@RequiredArgsConstructor
public class TeacherProgressionController {

    private final ProgressionService      progressionService;
    private final CoursRepository         coursRepository;
    private final CourseTeacherRepository courseTeacherRepository;
    private final UserRepository          userRepository;

    // -----------------------------------------------------------------------
    // LISTE DES COURS DU PROF — /teacher/progression
    // Le prof choisit d'abord son cours
    // -----------------------------------------------------------------------
    @GetMapping("/progression")
    public String selectCourse(@AuthenticationPrincipal UserDetails userDetails, Model model) {

        Long teacherId = extractUserId(userDetails);

        // Cours enseignés par ce prof
        List<Cours> coursDuProf = courseTeacherRepository
                .findByTeacherId(teacherId)
                .stream()
                .map(ct -> ct.getCourse())
                .collect(Collectors.toList());

        model.addAttribute("cours",        coursDuProf);
        model.addAttribute("currentPath",  "/teacher/progression");
        return "teacher/progression";
    }

    // -----------------------------------------------------------------------
    // VUE DÉTAIL PAR COURS — /teacher/progression/{courseId}
    //
    // Pour chaque étudiant du cours :
    //   - progression % (ressources + devoirs + QCM)
    //   - devoirs manquants / en retard / notés
    //   - note du cours
    //   - statut : EN_AVANCE / EN_COURS / INACTIF / TERMINE
    //
    // Filtres disponibles : ?filtre=EN_AVANCE | EN_COURS | INACTIF | TERMINE
    // -----------------------------------------------------------------------
    @GetMapping("/progression/{courseId}")
    public String courseProgression(@PathVariable Long courseId,
                                    @RequestParam(required = false) String filtre,
                                    @AuthenticationPrincipal UserDetails userDetails,
                                    Model model) {

        Long teacherId = extractUserId(userDetails);

        Cours course = coursRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Cours introuvable : " + courseId));

        // ---- Progression de tous les étudiants pour ce cours ----
        List<StudentProgressDTO> allStudents = progressionService.getCourseProgressionForTeacher(courseId);

        // ---- Application du filtre ----
        List<StudentProgressDTO> studentsFiltered = allStudents;
        if (filtre != null && !filtre.isBlank()) {
            studentsFiltered = allStudents.stream()
                    .filter(s -> filtre.equalsIgnoreCase(s.getStatus()))
                    .collect(Collectors.toList());
        }

        // ---- Statistiques de la classe ----
        Map<String, Long> stats        = progressionService.getProgressionStats(courseId);
        int               avgProgress  = progressionService.getAverageCourseProgression(courseId);
        Double            classAverage = progressionService.getCourseClassAverage(courseId);

        // ---- Cours du prof pour le menu latéral ----
        List<Cours> coursDuProf = courseTeacherRepository
                .findByTeacherId(teacherId)
                .stream()
                .map(ct -> ct.getCourse())
                .collect(Collectors.toList());

        model.addAttribute("course",           course);
        model.addAttribute("students",         studentsFiltered);
        model.addAttribute("allStudents",      allStudents);
        model.addAttribute("stats",            stats);
        model.addAttribute("avgProgress",      avgProgress);
        model.addAttribute("classAverage",     classAverage);
        model.addAttribute("filtre",           filtre);
        model.addAttribute("coursDuProf",      coursDuProf);
        model.addAttribute("currentPath",      "/teacher/progression");

        return "teacher/progression-detail";
    }

    // -----------------------------------------------------------------------
    private Long extractUserId(UserDetails userDetails) {
        if (userDetails == null) throw new RuntimeException("Utilisateur non authentifié");
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"))
                .getId();
    }
}