package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.TimetableSlot;
import org.example.devopslearning.repositories.AcademicClassRepository;
import org.example.devopslearning.repositories.CoursRepository;
import org.example.devopslearning.repositories.UserRepository;
import org.example.devopslearning.services.TimetableService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/admin/timetable")
@RequiredArgsConstructor
public class AdminTimetableController {

    private final TimetableService timetableService;
    private final AcademicClassRepository academicClassRepository;
    private final CoursRepository coursRepository;
    private final UserRepository userRepository;

    @GetMapping
    public String list(@RequestParam(required = false) Long classeId, Model model) {
        List<TimetableSlot> slots = classeId != null
                ? timetableService.getByClasse(classeId)
                : timetableService.getAll();

        model.addAttribute("slots", slots);
        model.addAttribute("classes", academicClassRepository.findAll());
        model.addAttribute("selectedClasseId", classeId);
        return "admin/timetable/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("classes", academicClassRepository.findAll());
        model.addAttribute("courses", coursRepository.findAll());
        model.addAttribute("teachers", userRepository.findByRoleName("ROLE_TEACHER"));
        model.addAttribute("jours", timetableService.getJoursOrdre());
        return "admin/timetable/form";
    }

    @PostMapping
    public String create(@RequestParam Long classeId,
                         @RequestParam Long coursId,
                         @RequestParam(required = false) Long teacherId,
                         @RequestParam String jourSemaine,
                         @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime heureDebut,
                         @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime heureFin,
                         @RequestParam(required = false) String salle,
                         @RequestParam(required = false) String typeSeance,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
                         RedirectAttributes ra) {
        try {
            timetableService.create(classeId, coursId, teacherId, jourSemaine, heureDebut,
                    heureFin, salle, typeSeance, dateDebut, dateFin);
            ra.addFlashAttribute("success", "Créneau créé avec succès.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erreur : " + e.getMessage());
        }
        return "redirect:/admin/timetable";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        TimetableSlot slot = timetableService.getById(id);
        model.addAttribute("slot", slot);
        model.addAttribute("classes", academicClassRepository.findAll());
        model.addAttribute("courses", coursRepository.findAll());
        model.addAttribute("teachers", userRepository.findByRoleName("ROLE_TEACHER"));
        model.addAttribute("jours", timetableService.getJoursOrdre());
        return "admin/timetable/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @RequestParam Long classeId,
                         @RequestParam Long coursId,
                         @RequestParam(required = false) Long teacherId,
                         @RequestParam String jourSemaine,
                         @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime heureDebut,
                         @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime heureFin,
                         @RequestParam(required = false) String salle,
                         @RequestParam(required = false) String typeSeance,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
                         RedirectAttributes ra) {
        try {
            timetableService.update(id, classeId, coursId, teacherId, jourSemaine, heureDebut,
                    heureFin, salle, typeSeance, dateDebut, dateFin);
            ra.addFlashAttribute("success", "Créneau mis à jour.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erreur : " + e.getMessage());
        }
        return "redirect:/admin/timetable";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            timetableService.delete(id);
            ra.addFlashAttribute("success", "Créneau supprimé.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erreur : " + e.getMessage());
        }
        return "redirect:/admin/timetable";
    }
}
