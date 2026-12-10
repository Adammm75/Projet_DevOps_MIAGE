package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.CourseProgress;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.services.CourseProgressService;
import org.example.devopslearning.web.ApiAccessGuard;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/progress")
public class CourseProgressController {

    private final CourseProgressService progressService;

    @PostMapping("/{userId}/{courseId}")
    public CourseProgress updateProgress(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long userId,
            @PathVariable Long courseId
    ) {
        ApiAccessGuard.requireSelfOrStaff(currentUser, userId);

        User user = new User();
        user.setId(userId);

        Cours course = new Cours();
        course.setId(courseId);

        return progressService.updateProgress(user, course);
    }
}