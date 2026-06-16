package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.*;
import org.example.devopslearning.enums.CollaborationSessionStatus;
import org.example.devopslearning.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Map;
import java.util.Comparator;

@Service
@RequiredArgsConstructor
public class StudentDashboardService {

    private final CourseAccessService courseAccessService;
    private final AssignmentRepository assignmentRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final NotesCourRepository notesCourRepository;
    private final MessageRepository messageRepository;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final TeacherCommentRepository teacherCommentRepository;
    private final SessionAttendanceRepository sessionAttendanceRepository;
    private final StudySessionRepository studySessionRepository;
    private final ExamRepository examRepository;
    private final GoogleCalendarConnectionRepository googleCalendarConnectionRepository;
    private final ChapterProgressRepository chapterProgressRepository;

    @Transactional(readOnly = true)
    public Map<String, Object> buildDashboard(Long studentId) {

        Map<String, Object> dashboard = new HashMap<>();

        User student = userRepository.findById(studentId)
                .orElseThrow();

        List<Cours> cours = courseAccessService.getCoursAccessibles(studentId);

        // Devoirs à rendre = devoirs non encore soumis par l'étudiant
        List<Assignment> devoirs = cours.stream()
                .flatMap(c -> assignmentRepository.findByCourseId(c.getId()).stream())
                .filter(a -> !submissionRepository.existsByStudentIdAndAssignmentId(studentId, a.getId()))
                .toList();

        List<NotesCour> notes = notesCourRepository.findByEtudiantId(studentId);
        List<Message> messages =
                messageRepository.findTop5ByRecipientOrderBySentAtDesc(student);

        List<Notification> notifications =
                notificationRepository.findByUserIdAndIsReadFalse(studentId);

        // Commentaires pédagogiques visibles par l'étudiant (TEACHER_ADMIN uniquement)
        List<org.example.devopslearning.entities.TeacherComment> comments =
                teacherCommentRepository.findVisibleByStudentId(studentId);
        long newCommentsCount = comments.stream()
                .filter(c -> c.getCreatedAt() != null &&
                        c.getCreatedAt().isAfter(java.time.Instant.now().minus(7, java.time.temporal.ChronoUnit.DAYS)))
                .count();

        // Moyenne générale
        Double averageGrade = notes.isEmpty() ? null :
                notes.stream()
                        .filter(n -> n.getNoteFinale() != null)
                        .mapToDouble(n -> n.getNoteFinale().doubleValue())
                        .average()
                        .stream().boxed().findFirst().orElse(null);

        // Examens à venir (7 jours)
        List<Long> courseIds = cours.stream().map(Cours::getId).toList();
        LocalDateTime now7 = LocalDateTime.now();
        List<Exam> upcomingExams = courseIds.isEmpty() ? List.of()
                : examRepository.findUpcomingByCourseIds(courseIds, now7, now7.plusDays(7));

        // Deadlines urgentes (< 48h)
        Instant urgentLimit = Instant.now().plus(48, java.time.temporal.ChronoUnit.HOURS);
        long urgentDeadlinesCount = devoirs.stream()
                .filter(a -> a.getDueDate() != null && a.getDueDate().isBefore(urgentLimit))
                .count();

        // Statut connexion Google Calendar
        boolean googleCalendarConnected = googleCalendarConnectionRepository
                .existsByUserIdAndConnectedTrue(studentId);

        // Chapitres à réviser en priorité (maîtrise < 50%, déjà ouvert)
        List<ChapterProgress> lowMasteryChapters = chapterProgressRepository.findByStudent(student).stream()
                .filter(cp -> cp.getMasteryLevel() != null && cp.getMasteryLevel() < 0.5
                        && cp.getStatus() != org.example.devopslearning.enums.ChapterProgressStatus.NOT_STARTED)
                .sorted(Comparator.comparingDouble(ChapterProgress::getMasteryLevel))
                .limit(5)
                .toList();

        dashboard.put("cours", cours);
        dashboard.put("devoirs", devoirs);
        dashboard.put("upcomingExams", upcomingExams);
        dashboard.put("urgentDeadlinesCount", urgentDeadlinesCount);
        dashboard.put("googleCalendarConnected", googleCalendarConnected);
        dashboard.put("lowMasteryChapters", lowMasteryChapters);
        dashboard.put("notes", notes);
        dashboard.put("messages", messages);
        dashboard.put("notifications", notifications);
        dashboard.put("pedagogicComments", comments);
        dashboard.put("newCommentsCount", newCommentsCount);
        dashboard.put("averageGrade", averageGrade);

        // Absences et retards récents (30 derniers jours)
        java.time.Instant since = java.time.Instant.now().minus(30, java.time.temporal.ChronoUnit.DAYS);
        List<SessionAttendance> recentAttendances = sessionAttendanceRepository
                .findRecentByStudentId(studentId, since);

        // Garder seulement ABSENT et LATE, triés par date décroissante
        List<SessionAttendance> absencesRetards = recentAttendances.stream()
                .filter(a -> a.getStatus() == SessionAttendance.AttendanceStatus.ABSENT
                        || a.getStatus() == SessionAttendance.AttendanceStatus.LATE)
                .sorted(Comparator.comparing(SessionAttendance::getMarkedAt).reversed())
                .limit(5)
                .collect(Collectors.toList());

        dashboard.put("absencesRetards", absencesRetards);
        dashboard.put("absencesCount", absencesRetards.stream()
                .filter(a -> a.getStatus() == SessionAttendance.AttendanceStatus.ABSENT).count());
        dashboard.put("retardsCount", absencesRetards.stream()
                .filter(a -> a.getStatus() == SessionAttendance.AttendanceStatus.LATE).count());

        // ── Planning ──────────────────────────────────────────────
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime weekEnd = now.plusDays(7);

        List<StudySession> upcoming = studySessionRepository.findUpcomingByStudent(
                studentId, CollaborationSessionStatus.PLANNED, now);
        List<StudySession> missed = studySessionRepository.findMissedByStudent(
                studentId, CollaborationSessionStatus.PLANNED, now);
        List<StudySession> thisWeek = studySessionRepository.findByStudentBetween(
                studentId, now, weekEnd);

        StudySession nextSession = upcoming.isEmpty() ? null : upcoming.get(0);

        dashboard.put("nextSession", nextSession);
        dashboard.put("missedSessionsCount", missed.size());
        dashboard.put("thisWeekSessions", thisWeek);
        dashboard.put("thisWeekCount", thisWeek.size());
        // ─────────────────────────────────────────────────────────

        return dashboard;
    }
}
