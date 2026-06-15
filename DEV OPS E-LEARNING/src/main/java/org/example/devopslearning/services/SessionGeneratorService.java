package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.Chapter;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.entities.StudySession;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.enums.CollaborationMode;
import org.example.devopslearning.enums.CollaborationPlaceMode;
import org.example.devopslearning.enums.CollaborationSessionStatus;
import org.example.devopslearning.enums.SessionType;
import org.example.devopslearning.repositories.ChapterRepository;
import org.example.devopslearning.repositories.CoursRepository;
import org.example.devopslearning.repositories.StudySessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SessionGeneratorService {

    private final CoursRepository coursRepository;
    private final ChapterRepository chapterRepository;
    private final StudySessionRepository studySessionRepository;
    private final PriorityScoreService priorityScoreService;
    private final SpacedRepetitionService spacedRepetitionService;
    private final GoogleCalendarEventService googleCalendarEventService;

    /**
     * Retourne les chapitres à travailler en priorité pour l'étudiant,
     * triés par score décroissant. Aucune écriture en base.
     */
    public List<ChapterPriority> computePriorities(User student) {
        List<Cours> enrolledCourses = coursRepository.findCoursesForStudent(student.getId());
        List<ChapterPriority> priorities = new ArrayList<>();

        for (Cours course : enrolledCourses) {
            List<Chapter> chapters = chapterRepository.findByCourseIdOrderByOrdreAsc(course.getId());
            for (Chapter chapter : chapters) {
                double score = priorityScoreService.compute(student, chapter);
                boolean shouldRevise = spacedRepetitionService.shouldReviseNow(student, chapter);
                priorities.add(new ChapterPriority(chapter, score, shouldRevise));
            }
        }

        priorities.sort(Comparator.comparingDouble(ChapterPriority::score).reversed());
        return priorities;
    }

    /**
     * Génère des sessions de travail planifiées pour l'étudiant
     * à partir des N chapitres les plus prioritaires.
     * Crée une session individuelle (studentA = studentB = student).
     */
    @Transactional
    public List<StudySession> generateSessions(User student, int maxSessions) {
        List<ChapterPriority> priorities = computePriorities(student);
        List<StudySession> created = new ArrayList<>();

        LocalDateTime nextSlot = nextAvailableSlot();

        int count = 0;
        for (ChapterPriority cp : priorities) {
            if (count >= maxSessions) break;

            Chapter chapter = cp.chapter();
            SessionType type = resolveSessionType(cp.score(), chapter);

            StudySession session = new StudySession();
            session.setStudentA(student);
            session.setStudentB(student);
            session.setCourse(chapter.getCourse());
            session.setChapter(chapter);
            session.setType(type);
            session.setPriorityScore(cp.score());
            session.setStatus(CollaborationSessionStatus.PLANNED);
            session.setMode(CollaborationMode.FLASH_SESSION);
            session.setPlaceMode(CollaborationPlaceMode.REMOTE);
            session.setScheduledFor(nextSlot);
            session.setDurationMinutes(resolveDuration(type));
            session.setLearningObjective("Etude : " + chapter.getTitle());
            session.setMissed(false);
            session.setReplanificationCount(0);

            created.add(studySessionRepository.save(session));
            nextSlot = nextSlot.plusDays(1);
            count++;
        }

        try {
            googleCalendarEventService.createMissingCalendarEventsForStudent(student);
        } catch (Exception ignored) {}

        return created;
    }

    private LocalDateTime nextAvailableSlot() {
        return LocalDateTime.now()
                .plusDays(1)
                .withHour(18)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);
    }

    private SessionType resolveSessionType(double score, Chapter chapter) {
        if (score > 0.7) return SessionType.WORK;
        if (score > 0.4) return SessionType.REVISION;
        return SessionType.MICRO;
    }

    private int resolveDuration(SessionType type) {
        return switch (type) {
            case MICRO -> 20;
            case REVISION -> 45;
            case WORK -> 90;
        };
    }

    public record ChapterPriority(Chapter chapter, double score, boolean shouldReviseNow) {}
}
