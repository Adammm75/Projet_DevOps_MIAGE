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
@RequestMapping("/student/timetable")
@RequiredArgsConstructor
public class StudentTimetableController {

    private final TimetableService timetableService;
    private final UserService userService;

    @GetMapping
    public String view(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User student = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("schedule", timetableService.getScheduleForStudent(student.getId()));
        model.addAttribute("jours", timetableService.getJoursOrdre());
        return "student/timetable/view";
    }
}
