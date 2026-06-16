package org.example.devopslearning.controllers;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.Assignment;
import org.example.devopslearning.entities.Notification;
import org.example.devopslearning.entities.StudySession;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.enums.CollaborationSessionStatus;
import org.example.devopslearning.repositories.NotificationRepository;
import org.example.devopslearning.repositories.StudySessionRepository;
import org.example.devopslearning.services.SessionGeneratorService;
import org.example.devopslearning.services.SpacedRepetitionService;
import org.example.devopslearning.services.StudentAssignmentService;
import org.example.devopslearning.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/student/planning")
@RequiredArgsConstructor
public class StudentPlanningController {

    private final StudySessionRepository studySessionRepository;
    private final StudentAssignmentService studentAssignmentService;
    private final UserService userService;
    private final SessionGeneratorService sessionGeneratorService;
    private final SpacedRepetitionService spacedRepetitionService;
    private final NotificationRepository notificationRepository;

    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(PARIS);

    @GetMapping
    public String planning(Authentication auth, Model model) {
        User student = userService.findByEmail(auth.getName());

        List<StudySession> sessions = studySessionRepository
                .findByStudentAIdOrStudentBIdOrderByScheduledForDesc(student.getId(), student.getId());

        long planned = sessions.stream()
                .filter(s -> s.getStatus() == CollaborationSessionStatus.PLANNED)
                .count();
        long completed = sessions.stream()
                .filter(s -> s.getStatus() == CollaborationSessionStatus.DONE)
                .count();

        List<Assignment> upcoming = studentAssignmentService.getAssignmentsForStudent(student.getId())
                .stream()
                .filter(a -> a.getDueDate() != null && a.getDueDate().isAfter(Instant.now()))
                .sorted(Comparator.comparing(Assignment::getDueDate))
                .limit(5)
                .collect(Collectors.toList());

        model.addAttribute("totalSessions", sessions.size());
        model.addAttribute("plannedSessions", planned);
        model.addAttribute("completedSessions", completed);
        model.addAttribute("upcomingDeadlines", upcoming);

        return "student/planning";
    }

    @GetMapping("/events")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getEvents(Authentication auth) {
        User student = userService.findByEmail(auth.getName());
        List<Map<String, Object>> events = new ArrayList<>();

        for (StudySession s : studySessionRepository
                .findByStudentAIdOrStudentBIdOrderByScheduledForDesc(student.getId(), student.getId())) {

            Map<String, Object> ev = new HashMap<>();
            ev.put("id", "s-" + s.getId());

            String partner;
            if (s.getStudentB() == null) {
                partner = "Révision solo";
            } else if (s.getStudentA().getId().equals(student.getId())) {
                partner = s.getStudentB().getFirstName();
            } else {
                partner = s.getStudentA().getFirstName();
            }

            String courseCode = s.getCourse() != null ? s.getCourse().getCode() : "Session";
            ev.put("title", courseCode + " — " + partner);
            ev.put("start", s.getScheduledFor().toString());
            ev.put("end", s.getScheduledFor().plusMinutes(s.getDurationMinutes()).toString());

            // Couleur par statut puis par type
            String color;
            if (s.getStatus() == CollaborationSessionStatus.DONE) {
                color = "#198754"; // vert = terminée
            } else if (s.getStatus() == CollaborationSessionStatus.CANCELLED) {
                color = "#6c757d"; // gris = annulée
            } else if (Boolean.TRUE.equals(s.getMissed())) {
                color = "#dc3545"; // rouge = manquée (priorité sur le type)
            } else if (s.getType() != null) {
                color = switch (s.getType()) {
                    case REVISION -> "#fd7e14"; // orange = révision
                    case MICRO    -> "#6f42c1"; // violet = micro-session
                    default       -> "#0d6efd"; // bleu = WORK
                };
            } else {
                color = "#0d6efd"; // bleu par défaut
            }
            ev.put("backgroundColor", color);
            ev.put("borderColor", color);
            ev.put("textColor", "#ffffff");

            Map<String, Object> props = new HashMap<>();
            props.put("type", "session");
            props.put("status", s.getStatus().name());
            props.put("missed", Boolean.TRUE.equals(s.getMissed()));
            props.put("replanificationCount", s.getReplanificationCount() != null ? s.getReplanificationCount() : 0);
            props.put("objective", s.getLearningObjective());
            props.put("location", s.getLocation());
            props.put("placeMode", s.getPlaceMode() != null ? s.getPlaceMode().name() : null);
            props.put("durationMinutes", s.getDurationMinutes());
            props.put("sessionType", s.getType() != null ? s.getType().name() : null);
            props.put("chapter", s.getChapter() != null ? s.getChapter().getTitle() : null);
            props.put("sessionDbId", s.getId());
            props.put("newsArticleTitle", s.getNewsArticleTitle());
            props.put("newsArticleUrl", s.getNewsArticleUrl());
            props.put("newsArticleSource", s.getNewsArticleSource());
            props.put("newsRelevanceScore", s.getNewsRelevanceScore());
            ev.put("extendedProps", props);

            events.add(ev);
        }

        for (Assignment a : studentAssignmentService.getAssignmentsForStudent(student.getId())) {
            if (a.getDueDate() == null) continue;

            Map<String, Object> ev = new HashMap<>();
            ev.put("id", "d-" + a.getId());
            ev.put("title", "⏰ " + a.getTitle());
            ev.put("start", DATE_FMT.format(a.getDueDate()));
            ev.put("allDay", true);

            long days = java.time.Duration.between(Instant.now(), a.getDueDate()).toDays();
            String color = days < 0 ? "#6c757d" : days <= 2 ? "#dc3545" : days <= 7 ? "#fd7e14" : "#198754";
            ev.put("backgroundColor", color);
            ev.put("borderColor", color);

            Map<String, Object> props = new HashMap<>();
            props.put("type", "deadline");
            props.put("course", a.getCourse() != null ? a.getCourse().getCode() : "");
            ev.put("extendedProps", props);

            events.add(ev);
        }

        return ResponseEntity.ok(events);
    }

    @PostMapping("/{id}/mark-done")
    @Transactional
    public String markDone(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        User student = userService.findByEmail(auth.getName());
        StudySession session = studySessionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Session introuvable"));

        if (!isParticipant(student, session)) {
            ra.addFlashAttribute("error", "Action non autorisee.");
            return "redirect:/student/planning";
        }

        session.setStatus(CollaborationSessionStatus.DONE);
        session.setMissed(false);
        studySessionRepository.save(session);

        spacedRepetitionService.scheduleNextRevision(session, student);

        ra.addFlashAttribute("success", "Session terminée ! Prochaine révision planifiée automatiquement (SM-2).");
        return "redirect:/student/planning";
    }

    @PostMapping("/{id}/mark-missed")
    @Transactional
    public String markMissed(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        User student = userService.findByEmail(auth.getName());
        StudySession session = studySessionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Session introuvable"));

        if (!isParticipant(student, session)) {
            ra.addFlashAttribute("error", "Action non autorisee.");
            return "redirect:/student/planning";
        }

        session.setMissed(true);
        int current = session.getReplanificationCount() != null ? session.getReplanificationCount() : 0;
        session.setReplanificationCount(current + 1);
        studySessionRepository.save(session);

        // Créer une session replanifiée 3 jours plus tard
        try {
            StudySession rescheduled = new StudySession();
            rescheduled.setStudentA(session.getStudentA());
            rescheduled.setStudentB(session.getStudentB());
            rescheduled.setCourse(session.getCourse());
            rescheduled.setChapter(session.getChapter());
            rescheduled.setMode(session.getMode());
            rescheduled.setPlaceMode(session.getPlaceMode());
            rescheduled.setScheduledFor(session.getScheduledFor().plusDays(3));
            rescheduled.setDurationMinutes(session.getDurationMinutes());
            rescheduled.setLearningObjective(session.getLearningObjective());
            rescheduled.setType(session.getType());
            rescheduled.setPriorityScore(session.getPriorityScore());
            rescheduled.setSoloRevision(session.isSoloRevision());
            rescheduled.setStatus(CollaborationSessionStatus.PLANNED);
            rescheduled.setMissed(false);
            rescheduled.setReplanificationCount(0);
            studySessionRepository.save(rescheduled);

            String chapterLabel = session.getChapter() != null
                    ? "\"" + session.getChapter().getTitle() + "\""
                    : "votre session";
            notificationRepository.save(Notification.builder()
                    .user(student)
                    .type("SESSION_REPLANIFIEE")
                    .title("Session replanifiée")
                    .content("Votre session " + chapterLabel + " a été replanifiée dans 3 jours.")
                    .isRead(false)
                    .build());
        } catch (Exception ignored) {}

        ra.addFlashAttribute("success", "Session marquée comme manquée. Une nouvelle session a été planifiée dans 3 jours.");
        return "redirect:/student/planning";
    }

    @PostMapping("/{id}/reschedule")
    @Transactional
    public String reschedule(@PathVariable Long id,
                             @RequestParam("newDate") String newDate,
                             Authentication auth, RedirectAttributes ra) {
        User student = userService.findByEmail(auth.getName());
        StudySession session = studySessionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Session introuvable"));

        if (!isParticipant(student, session)) {
            ra.addFlashAttribute("error", "Action non autorisee.");
            return "redirect:/student/planning";
        }

        try {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
            LocalDateTime newScheduled = LocalDateTime.parse(newDate, fmt);
            session.setScheduledFor(newScheduled);
            int current = session.getReplanificationCount() != null ? session.getReplanificationCount() : 0;
            session.setReplanificationCount(current + 1);
            session.setStatus(CollaborationSessionStatus.PLANNED);
            studySessionRepository.save(session);
            ra.addFlashAttribute("success", "Session replanifiee avec succes !");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Format de date invalide.");
        }

        return "redirect:/student/planning";
    }

    @PostMapping("/generate")
    @Transactional
    public String generateSessions(Authentication auth, RedirectAttributes ra) {
        User student = userService.findByEmail(auth.getName());
        int created = sessionGeneratorService.generateSessions(student, 5).size();
        ra.addFlashAttribute("success", created + " session(s) planifiee(s) automatiquement !");
        return "redirect:/student/planning";
    }

    private boolean isParticipant(User student, StudySession session) {
        return session.getStudentA().getId().equals(student.getId())
                || (session.getStudentB() != null
                    && session.getStudentB().getId().equals(student.getId()));
    }
}
