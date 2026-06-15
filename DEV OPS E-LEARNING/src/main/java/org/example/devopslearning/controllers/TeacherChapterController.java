package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.Chapter;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.repositories.CoursRepository;
import org.example.devopslearning.services.ChapterService;
import org.example.devopslearning.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/teacher/courses/{courseId}/chapters")
@RequiredArgsConstructor
public class TeacherChapterController {

    private final ChapterService chapterService;
    private final CoursRepository coursRepository;
    private final UserService userService;

    @GetMapping
    public String list(@PathVariable Long courseId, Authentication auth, Model model) {
        User teacher = userService.findByEmail(auth.getName());
        Cours course = findCourseForTeacher(courseId, teacher);
        List<Chapter> chapters = chapterService.findByCourseId(courseId);

        model.addAttribute("course", course);
        model.addAttribute("chapters", chapters);
        model.addAttribute("newChapter", new Chapter());
        return "teacher/chapters/list";
    }

    @PostMapping
    public String create(@PathVariable Long courseId,
                         @RequestParam String title,
                         @RequestParam(required = false) String description,
                         @RequestParam(defaultValue = "0.5") Double coefficient,
                         @RequestParam(defaultValue = "60") Integer estimatedDurationMinutes,
                         @RequestParam(required = false) String notionsCles,
                         Authentication auth,
                         RedirectAttributes ra) {
        User teacher = userService.findByEmail(auth.getName());
        findCourseForTeacher(courseId, teacher);

        chapterService.create(courseId, title, description, coefficient, estimatedDurationMinutes, notionsCles);
        ra.addFlashAttribute("success", "Chapitre cree avec succes !");
        return "redirect:/teacher/courses/" + courseId + "/chapters";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long courseId,
                           @PathVariable Long id,
                           Authentication auth, Model model) {
        User teacher = userService.findByEmail(auth.getName());
        Cours course = findCourseForTeacher(courseId, teacher);
        Chapter chapter = chapterService.findById(id);

        model.addAttribute("course", course);
        model.addAttribute("chapter", chapter);
        return "teacher/chapters/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long courseId,
                         @PathVariable Long id,
                         @RequestParam String title,
                         @RequestParam(required = false) String description,
                         @RequestParam(defaultValue = "0.5") Double coefficient,
                         @RequestParam(defaultValue = "60") Integer estimatedDurationMinutes,
                         @RequestParam(required = false) String notionsCles,
                         Authentication auth,
                         RedirectAttributes ra) {
        User teacher = userService.findByEmail(auth.getName());
        findCourseForTeacher(courseId, teacher);

        chapterService.update(id, title, description, coefficient, estimatedDurationMinutes, notionsCles);
        ra.addFlashAttribute("success", "Chapitre mis a jour !");
        return "redirect:/teacher/courses/" + courseId + "/chapters";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long courseId,
                         @PathVariable Long id,
                         Authentication auth,
                         RedirectAttributes ra) {
        User teacher = userService.findByEmail(auth.getName());
        findCourseForTeacher(courseId, teacher);

        chapterService.delete(id);
        ra.addFlashAttribute("success", "Chapitre supprime.");
        return "redirect:/teacher/courses/" + courseId + "/chapters";
    }

    @PostMapping("/{id}/coefficient")
    @ResponseBody
    public ResponseEntity<?> updateCoefficient(@PathVariable Long courseId,
                                               @PathVariable Long id,
                                               @RequestParam Double coefficient,
                                               Authentication auth) {
        try {
            User teacher = userService.findByEmail(auth.getName());
            findCourseForTeacher(courseId, teacher);
            Chapter updated = chapterService.updateCoefficient(id, coefficient);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "coefficient", updated.getCoefficient()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/reorder")
    @ResponseBody
    public ResponseEntity<?> reorder(@PathVariable Long courseId,
                                     @RequestBody List<Map<String, Object>> items,
                                     Authentication auth) {
        try {
            User teacher = userService.findByEmail(auth.getName());
            findCourseForTeacher(courseId, teacher);
            chapterService.bulkReorder(items);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private Cours findCourseForTeacher(Long courseId, User teacher) {
        Cours course = coursRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Cours introuvable"));
        if (!course.getCreatedBy().getId().equals(teacher.getId())) {
            throw new IllegalArgumentException("Acces non autorise");
        }
        return course;
    }
}
