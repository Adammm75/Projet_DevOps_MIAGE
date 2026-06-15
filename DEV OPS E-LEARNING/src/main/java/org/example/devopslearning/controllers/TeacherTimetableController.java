package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.services.TimetableService;
import org.example.devopslearning.services.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/teacher/timetable")
@RequiredArgsConstructor
public class TeacherTimetableController {

    private final TimetableService timetableService;
    private final UserService userService;

    @GetMapping
    public String view(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User teacher = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("schedule", timetableService.getScheduleForTeacher(teacher.getId()));
        model.addAttribute("jours", timetableService.getJoursOrdre());
        return "teacher/timetable/view";
    }
}
