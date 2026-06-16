package org.example.devopslearning.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.devopslearning.dto.CourseCreateRequest;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.services.CoursService;
import org.example.devopslearning.services.UserService;
import org.example.devopslearning.services.S3StorageService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.example.devopslearning.repositories.AttendanceReportRepository;
import org.example.devopslearning.repositories.CourseSessionRepository;
import org.example.devopslearning.repositories.CourseResourceRepository;
import org.example.devopslearning.repositories.ResourceConsultationRepository;
import org.example.devopslearning.repositories.UserCourseCompletionRepository;
import org.example.devopslearning.entities.CourseRessource;
import org.example.devopslearning.services.CourseAccessService;

import java.io.IOException;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/teacher/courses")
@RequiredArgsConstructor
public class CoursController {

    private final CoursService coursService;
    private final UserService userService;
    private final S3StorageService s3StorageService;
    private final CourseSessionRepository courseSessionRepository;
    private final AttendanceReportRepository attendanceReportRepository;
    private final CourseResourceRepository courseResourceRepository;
    private final ResourceConsultationRepository consultationRepository;
    private final CourseAccessService courseAccessService;
    private final UserCourseCompletionRepository completionRepository;

    // ✅ LISTE DES COURS DE L'ENSEIGNANT
    @GetMapping
    public String list(Authentication auth, Model model) {
        User teacher = userService.findByEmail(auth.getName());
        model.addAttribute("courses", coursService.getCoursesByTeacher(teacher));
        return "courses/teacher-course-list";
    }

    // ✅ FORMULAIRE DE CRÉATION
    @GetMapping("/new")
    public String newCourse(Model model) {
        model.addAttribute("courseForm", new CourseCreateRequest());
        return "courses/course-form";
    }

    // ✅ CRÉER UN NOUVEAU COURS
    @PostMapping
    public String create(@ModelAttribute("courseForm") CourseCreateRequest form,
                         @RequestParam(value = "file", required = false) MultipartFile file,
                         Principal principal,
                         RedirectAttributes ra) throws IOException {
        User teacher = userService.getUserFromPrincipal(principal);

        // 1️⃣ Création du cours
        Cours cours = coursService.createCourse(form, teacher);

        // 2️⃣ Upload fichier → S3 (optionnel)
        if (file != null && !file.isEmpty()) {
            String fileUrl = s3StorageService.uploadFile(file);
            // 3️⃣ Enregistrement en base
            coursService.addResourceToCourse(
                    cours.getId(),
                    file.getOriginalFilename(),
                    fileUrl);
        }

        ra.addFlashAttribute("success", "Cours créé avec succès");
        return "redirect:/teacher/courses";
    }

    // ✅ FORMULAIRE D'ÉDITION
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        Cours c = coursService.getById(id);
        CourseCreateRequest form = new CourseCreateRequest();
        form.setCode(c.getCode());
        form.setTitle(c.getTitle());
        form.setDescription(c.getDescription());
        model.addAttribute("courseForm", form);
        model.addAttribute("courseId", id);
        return "courses/course-form";
    }

    // ✅ METTRE À JOUR UN COURS
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute("courseForm") @Valid CourseCreateRequest form,
                         BindingResult bindingResult,
                         @RequestParam(value = "file", required = false) MultipartFile file,
                         RedirectAttributes ra) throws IOException {
        if (bindingResult.hasErrors()) {
            return "courses/course-form";
        }

        // 1️⃣ Mise à jour du cours
        coursService.updateCourse(id, form);

        // 2️⃣ Nouveau fichier → Upload S3
        if (file != null && !file.isEmpty()) {
            String fileUrl = s3StorageService.uploadFile(file);
            coursService.addResourceToCourse(
                    id,
                    file.getOriginalFilename(),
                    fileUrl);
        }

        ra.addFlashAttribute("success", "Cours modifié avec succès");
        return "redirect:/teacher/courses";
    }

    // ✅ DÉTAILS D'UN COURS - VERSION ENSEIGNANT
    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("cours", coursService.getById(id));
        model.addAttribute("resources", coursService.getResources(id));
        model.addAttribute("assignments", coursService.getAssignments(id));

        // Séances + indicateur appel fait/non fait
        var sessions = courseSessionRepository.findByCourseId(id);
        Map<Long, Boolean> attendanceDoneMap = new HashMap<>();
        for (var s : sessions) {
            attendanceDoneMap.put(s.getId(), attendanceReportRepository.existsBySessionId(s.getId()));
        }
        model.addAttribute("sessions", sessions);
        model.addAttribute("attendanceDoneMap", attendanceDoneMap);

        // --- Suivi des consultations de ressources ---
        List<CourseRessource> resources = courseResourceRepository.findByCourse_Id(id);
        int totalStudents = courseAccessService.countStudentsInCourse(id);

        List<Object[]> counts = consultationRepository.countStudentsPerResourceInCourse(id);
        Map<Long, Long> consultedCountMap = counts.stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],
                        row -> (Long) row[1]
                ));

        List<ResourceStatDTO> resourceStats = resources.stream().map(r -> {
            long consulted = consultedCountMap.getOrDefault(r.getId(), 0L);
            int rate = totalStudents > 0 ? (int)(consulted * 100 / totalStudents) : 0;
            return new ResourceStatDTO(r, consulted, totalStudents, rate);
        }).collect(Collectors.toList());

        int avgRate = resourceStats.isEmpty() ? 0
                : (int) resourceStats.stream().mapToInt(ResourceStatDTO::getConsultationRate).average().orElse(0);

        model.addAttribute("resourceStats", resourceStats);
        model.addAttribute("totalResources", resources.size());
        model.addAttribute("totalStudents", totalStudents);
        model.addAttribute("avgConsultationRate", avgRate);

        // --- Complétion cours (auto-déclaration étudiants) ---
        long completedCount = completionRepository.countCompletedByCourse(id);
        int completionRate = totalStudents > 0 ? (int)(completedCount * 100 / totalStudents) : 0;
        model.addAttribute("completedStudentsCount", completedCount);
        model.addAttribute("completionRate", completionRate);

        return "courses/teacher-course-details";
    }

    // ✅ AJOUTER UNE RESSOURCE AU COURS
    @PostMapping("/{id}/resources/add")
    public String addResource(@PathVariable Long id,
                              @RequestParam("title") String title,
                              @RequestParam("file") MultipartFile file,
                              RedirectAttributes ra) {
        try {
            // 1️⃣ Upload fichier → S3
            String fileUrl = s3StorageService.uploadFile(file);

            // 2️⃣ Enregistrement en base
            coursService.addResourceToCourse(id, title, fileUrl);
            ra.addFlashAttribute("success", "Ressource ajoutée avec succès");
        } catch (IOException e) {
            ra.addFlashAttribute("error", "Erreur lors de l'upload du fichier: " + e.getMessage());
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }

        return "redirect:/teacher/courses/" + id;
    }

    // ✅ MODIFIER UNE RESSOURCE (nom uniquement)
    @PostMapping("/{courseId}/resources/{resourceId}/edit")
    public String editResource(@PathVariable Long courseId,
                               @PathVariable Long resourceId,
                               @RequestParam("title") String title,
                               RedirectAttributes ra) {
        try {
            coursService.updateResourceTitle(resourceId, title);
            ra.addFlashAttribute("success", "Ressource modifiée avec succès");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }

        return "redirect:/teacher/courses/" + courseId;
    }

    // ✅ SUPPRIMER UNE RESSOURCE
    @PostMapping("/{courseId}/resources/{resourceId}/delete")
    public String deleteResource(@PathVariable Long courseId,
                                 @PathVariable Long resourceId,
                                 RedirectAttributes ra) {
        try {
            coursService.deleteResource(resourceId);
            ra.addFlashAttribute("success", "Ressource supprimée avec succès");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }

        return "redirect:/teacher/courses/" + courseId;
    }

    // ✅ SUPPRIMER UN COURS (avec confirmation)
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            Cours cours = coursService.getById(id);
            coursService.deleteCourse(id);
            ra.addFlashAttribute("success", "Le cours '" + cours.getTitle() + "' a été supprimé avec succès");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erreur lors de la suppression: " + e.getMessage());
        }
        return "redirect:/teacher/courses";
    }


    // ============================================================
    // DTO interne — suivi des consultations par ressource
    // ============================================================

    public static class ResourceStatDTO {
        private final Long id;
        private final String title;
        private final String type;
        private final long consultedCount;
        private final int totalStudents;
        private final int consultationRate;

        public ResourceStatDTO(CourseRessource r, long consultedCount, int totalStudents, int consultationRate) {
            this.id = r.getId();
            this.title = r.getTitle();
            this.type = r.getType() != null ? r.getType().toString() : "FILE";
            this.consultedCount = consultedCount;
            this.totalStudents = totalStudents;
            this.consultationRate = consultationRate;
        }

        public Long getId()              { return id; }
        public String getTitle()         { return title; }
        public String getType()          { return type; }
        public long getConsultedCount()  { return consultedCount; }
        public int getTotalStudents()    { return totalStudents; }
        public int getConsultationRate() { return consultationRate; }
    }
}