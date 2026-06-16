package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.Assignment;
import org.example.devopslearning.entities.AssignmentSubmission;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.services.AssignmentService;
import org.example.devopslearning.services.StudentAssignmentService;
import org.example.devopslearning.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/student/deadlines")
@RequiredArgsConstructor
public class StudentDeadlinesController {

    private final StudentAssignmentService studentAssignmentService;
    private final AssignmentService assignmentService;
    private final UserService userService;

    @GetMapping
    public String deadlines(Authentication auth, Model model) {
        User student = userService.findByEmail(auth.getName());
        Instant now = Instant.now();

        List<Assignment> all = studentAssignmentService.getAssignmentsForStudent(student.getId());

        List<AssignmentSubmission> submissions = assignmentService.submissionsForStudent(student.getId());
        Map<Long, AssignmentSubmission> submissionMap = submissions.stream()
                .collect(Collectors.toMap(
                        s -> s.getAssignment().getId(),
                        s -> s,
                        (s1, s2) -> s1.getSubmittedAt().isAfter(s2.getSubmittedAt()) ? s1 : s2
                ));

        // Filter to only non-submitted assignments
        List<Assignment> pending = all.stream()
                .filter(a -> !submissionMap.containsKey(a.getId()))
                .sorted(Comparator.comparing(a -> a.getDueDate() != null ? a.getDueDate() : Instant.MAX))
                .collect(Collectors.toList());

        Instant plus48h = now.plusSeconds(48 * 3600L);
        Instant plus7d  = now.plusSeconds(7 * 24 * 3600L);

        List<Assignment> overdue = pending.stream()
                .filter(a -> a.getDueDate() != null && a.getDueDate().isBefore(now))
                .collect(Collectors.toList());

        List<Assignment> urgent = pending.stream()
                .filter(a -> a.getDueDate() != null && !a.getDueDate().isBefore(now) && a.getDueDate().isBefore(plus48h))
                .collect(Collectors.toList());

        List<Assignment> soon = pending.stream()
                .filter(a -> a.getDueDate() != null && !a.getDueDate().isBefore(plus48h) && a.getDueDate().isBefore(plus7d))
                .collect(Collectors.toList());

        List<Assignment> ok = pending.stream()
                .filter(a -> a.getDueDate() != null && !a.getDueDate().isBefore(plus7d))
                .collect(Collectors.toList());

        model.addAttribute("overdue", overdue);
        model.addAttribute("urgent", urgent);
        model.addAttribute("soon", soon);
        model.addAttribute("ok", ok);

        return "assignments/student-deadlines";
    }
}
