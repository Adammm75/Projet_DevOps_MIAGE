package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.repositories.CoursRepository;
import org.example.devopslearning.services.ChapterProgressService;
import org.example.devopslearning.services.CoursService;
import org.example.devopslearning.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/teacher/chapters/stats")
@RequiredArgsConstructor
public class TeacherChapterStatsController {

    private final CoursService coursService;
    private final UserService userService;
    private final ChapterProgressService chapterProgressService;

    @GetMapping
    public String selectCourse(Authentication auth, Model model) {
        User teacher = userService.findByEmail(auth.getName());
        List<Cours> courses = coursService.getCoursesByTeacher(teacher);
        model.addAttribute("courses", courses);
        return "teacher/chapter-stats-select";
    }

    @GetMapping("/{courseId}")
    public String statsForCourse(@PathVariable Long courseId,
                                 Authentication auth,
                                 Model model,
                                 RedirectAttributes ra) {
        try {
            User teacher = userService.findByEmail(auth.getName());
            Cours course = coursService.getById(courseId);

            if (!course.getCreatedBy().getId().equals(teacher.getId())) {
                ra.addFlashAttribute("error", "Accès non autorisé");
                return "redirect:/teacher/chapters/stats";
            }

            List<ChapterProgressService.ChapterStat> stats =
                    chapterProgressService.getChapterStatsForCourse(courseId);

            long weakChapters = stats.stream()
                    .filter(s -> s.getAvgMasteryPercent() < 50 && s.getTotalStudents() > 0)
                    .count();

            model.addAttribute("course", course);
            model.addAttribute("stats", stats);
            model.addAttribute("weakChapters", weakChapters);
            model.addAttribute("courses", coursService.getCoursesByTeacher(teacher));

            return "teacher/chapter-stats";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erreur : " + e.getMessage());
            return "redirect:/teacher/chapters/stats";
        }
    }
}
