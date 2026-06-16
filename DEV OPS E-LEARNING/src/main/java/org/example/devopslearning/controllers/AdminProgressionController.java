package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.repositories.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminProgressionController {

    private final CoursRepository                coursRepository;
    private final UserRepository                 userRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final AssignmentRepository           assignmentRepository;
    private final QcmTentativeRepository         qcmTentativeRepository;
    private final CourseEnrollmentRepository     enrollmentRepository;
    private final ResourceConsultationRepository consultationRepository;
    private final CourseResourceRepository       ressourceRepository;
    private final StudentActivityRepository      studentActivityRepository;

    @GetMapping("/progression")
    public String adminProgression(Model model) {

        // ===== COMPTEURS PRINCIPAUX =====
        long totalCourses       = coursRepository.count();
        long totalStudents      = userRepository.findByRoleName("ROLE_STUDENT").size();
        long totalTeachers      = userRepository.findByRoleName("ROLE_TEACHER").size();
        long totalSubmissions   = submissionRepository.count();
        long totalAssignments   = assignmentRepository.count();
        long totalQcmAttempts   = qcmTentativeRepository.count();
        long totalConsultations = consultationRepository.count();
        long totalResources     = ressourceRepository.count();
        long totalCompletions   = enrollmentRepository.countByStatus("COMPLETED");

        // ===== ÉTUDIANTS ACTIFS VS INACTIFS =====
        long activeStudents   = userRepository.countActiveStudents();
        long inactiveStudents = totalStudents - activeStudents;
        int  activeRate       = totalStudents > 0 ? (int)(activeStudents * 100 / totalStudents) : 0;

        // ===== TAUX DE COMPLÉTION =====
        int completionRate = totalStudents > 0
                ? (int) Math.min(totalCompletions * 100 / (totalStudents * Math.max(totalCourses, 1)), 100)
                : 0;

        // ===== TAUX DE SOUMISSION =====
        int submissionRate = totalAssignments > 0
                ? (int) Math.min(totalSubmissions * 100 / (totalAssignments * Math.max(totalStudents, 1)), 100)
                : 0;

        // ===== 📚 COURS LES PLUS SUIVIS (top 5) =====
        List<Object[]> topCoursesRaw = enrollmentRepository.findTopCoursesByEnrollment();
        List<Map<String, Object>> topCourses = new ArrayList<>();
        long maxEnrollments = topCoursesRaw.isEmpty() ? 1
                : ((Number) topCoursesRaw.get(0)[1]).longValue();

        for (int i = 0; i < Math.min(5, topCoursesRaw.size()); i++) {
            Object[] row       = topCoursesRaw.get(i);
            Cours course       = (Cours) row[0];
            long enrollCount   = ((Number) row[1]).longValue();
            int  barWidth      = maxEnrollments > 0 ? (int)(enrollCount * 100 / maxEnrollments) : 0;

            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("courseId",    course.getId());
            entry.put("courseCode",  course.getCode());
            entry.put("courseTitle", course.getTitle());
            entry.put("enrollments", enrollCount);
            entry.put("barWidth",    barWidth);
            topCourses.add(entry);
        }

        // ===== 📊 ACTIVITÉ PAR PÉRIODE (7 derniers jours) =====
        List<Map<String, Object>> activityByDay = buildActivityByDay(7);

        // ===== MODEL =====
        model.addAttribute("totalCourses",       totalCourses);
        model.addAttribute("totalStudents",      totalStudents);
        model.addAttribute("totalTeachers",      totalTeachers);
        model.addAttribute("totalSubmissions",   totalSubmissions);
        model.addAttribute("totalAssignments",   totalAssignments);
        model.addAttribute("totalQcmAttempts",   totalQcmAttempts);
        model.addAttribute("totalConsultations", totalConsultations);
        model.addAttribute("totalResources",     totalResources);
        model.addAttribute("totalCompletions",   totalCompletions);
        model.addAttribute("activeStudents",     activeStudents);
        model.addAttribute("inactiveStudents",   inactiveStudents);
        model.addAttribute("completionRate",     completionRate);
        model.addAttribute("submissionRate",     submissionRate);
        model.addAttribute("activeRate",         activeRate);
        model.addAttribute("topCourses",         topCourses);
        model.addAttribute("activityByDay",      activityByDay);

        return "progression/admin-progression";
    }

    // -----------------------------------------------------------------------
    // Activité sur les N derniers jours — utilise Instant (type réel du champ)
    // -----------------------------------------------------------------------
    private List<Map<String, Object>> buildActivityByDay(int nbDays) {
        List<Map<String, Object>> result = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM");
        ZoneId zone = ZoneId.systemDefault();

        for (int i = nbDays - 1; i >= 0; i--) {
            LocalDate day     = LocalDate.now().minusDays(i);
            LocalDate dayNext = day.plusDays(1);

            // Conversion LocalDate → Instant pour correspondre au type du champ activity_time
            Instant from = day.atStartOfDay(zone).toInstant();
            Instant to   = dayNext.atStartOfDay(zone).toInstant();

            long dayActivity = studentActivityRepository.countByActivityTimeBetween(from, to);

            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("date",    day.toString());
            entry.put("label",   day.format(fmt));
            entry.put("total",   dayActivity);
            entry.put("isToday", i == 0);
            result.add(entry);
        }

        // Calcul hauteur de barre (max = 100%)
        long max = result.stream().mapToLong(d -> (Long) d.get("total")).max().orElse(1);
        if (max == 0) max = 1;
        for (Map<String, Object> d : result) {
            int barHeight = (int)((Long) d.get("total") * 100 / max);
            d.put("barHeight", Math.max(barHeight, 2));
        }

        return result;
    }
}