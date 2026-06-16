package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.entities.Exam;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.services.ChapterService;
import org.example.devopslearning.services.CoursService;
import org.example.devopslearning.services.ExamService;
import org.example.devopslearning.services.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/teacher/exams")
@RequiredArgsConstructor
public class TeacherExamController {

    private final ExamService examService;
    private final CoursService coursService;
    private final ChapterService chapterService;
    private final UserService userService;

    // ========================================
    // LIST
    // ========================================

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails,
                       @RequestParam(required = false) Long courseId,
                       Model model) {
        User teacher = userService.findByUsername(userDetails.getUsername());

        List<Exam> exams;
        if (courseId != null) {
            exams = examService.getByCourseAndTeacher(courseId, teacher.getId());
            model.addAttribute("selectedCourse", coursService.getById(courseId));
        } else {
            exams = examService.getByTeacher(teacher.getId());
        }

        model.addAttribute("exams", exams);
        model.addAttribute("courses", coursService.getCoursesByTeacher(teacher));
        model.addAttribute("courseId", courseId);
        return "teacher/exams/list";
    }

    // ========================================
    // CREATE FORM
    // ========================================

    @GetMapping("/new")
    public String createForm(@AuthenticationPrincipal UserDetails userDetails,
                             @RequestParam(required = false) Long courseId,
                             Model model) {
        User teacher = userService.findByUsername(userDetails.getUsername());
        List<Cours> courses = coursService.getCoursesByTeacher(teacher);

        model.addAttribute("courses", courses);
        model.addAttribute("preselectedCourseId", courseId);

        if (courseId != null) {
            model.addAttribute("chapters", chapterService.findByCourseId(courseId));
        }
        return "teacher/exams/form";
    }

    // ========================================
    // CHAPTERS API (AJAX) — retourne un DTO léger {id, title}
    // ========================================

    @GetMapping("/chapters-for-course")
    @ResponseBody
    public List<Map<String, Object>> chaptersForCourse(@RequestParam Long courseId) {
        return chapterService.findByCourseId(courseId).stream()
                .map(ch -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", ch.getId());
                    m.put("title", ch.getTitle());
                    return m;
                })
                .collect(Collectors.toList());
    }

    // ========================================
    // CREATE
    // ========================================

    @PostMapping
    public String create(@AuthenticationPrincipal UserDetails userDetails,
                         @RequestParam String title,
                         @RequestParam(required = false) String description,
                         @RequestParam Long courseId,
                         @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime dateExam,
                         @RequestParam(required = false) Integer durationMinutes,
                         @RequestParam(required = false) List<Long> chapterIds,
                         RedirectAttributes ra) {
        User teacher = userService.findByUsername(userDetails.getUsername());
        try {
            examService.createExam(title, description, courseId, dateExam, durationMinutes, chapterIds, teacher);
            ra.addFlashAttribute("success", "Examen créé avec succès !");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erreur lors de la création : " + e.getMessage());
            return "redirect:/teacher/exams/new?courseId=" + courseId;
        }
        return "redirect:/teacher/exams";
    }

    // ========================================
    // EDIT FORM
    // ========================================

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails userDetails,
                           Model model) {
        User teacher = userService.findByUsername(userDetails.getUsername());
        Exam exam = examService.getById(id);

        if (!exam.getCreatedBy().getId().equals(teacher.getId())) {
            return "redirect:/teacher/exams?error=acces_interdit";
        }

        List<Cours> courses = coursService.getCoursesByTeacher(teacher);

        Set<Long> selectedChapterIds = exam.getChapters().stream()
                .map(ch -> ch.getId())
                .collect(Collectors.toSet());

        model.addAttribute("exam", exam);
        model.addAttribute("courses", courses);
        model.addAttribute("chapters", chapterService.findByCourseId(exam.getCourse().getId()));
        model.addAttribute("selectedChapterIds", selectedChapterIds);
        return "teacher/exams/form";
    }

    // ========================================
    // UPDATE
    // ========================================

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         @RequestParam String title,
                         @RequestParam(required = false) String description,
                         @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime dateExam,
                         @RequestParam(required = false) Integer durationMinutes,
                         @RequestParam(required = false) List<Long> chapterIds,
                         RedirectAttributes ra) {
        User teacher = userService.findByUsername(userDetails.getUsername());
        try {
            examService.update(id, title, description, dateExam, durationMinutes, chapterIds, teacher);
            ra.addFlashAttribute("success", "Examen mis à jour !");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/exams";
    }

    // ========================================
    // DELETE
    // ========================================

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes ra) {
        User teacher = userService.findByUsername(userDetails.getUsername());
        try {
            examService.delete(id, teacher);
            ra.addFlashAttribute("success", "Examen supprimé.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/teacher/exams";
    }
}
