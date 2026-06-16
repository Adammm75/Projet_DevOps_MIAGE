package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.dto.NewsArticle;
import org.example.devopslearning.dto.WeatherResult;
import org.example.devopslearning.entities.Chapter;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.entities.StudySession;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.enums.CollaborationMode;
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
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SessionGeneratorService {

    private final CoursRepository coursRepository;
    private final ChapterRepository chapterRepository;
    private final StudySessionRepository studySessionRepository;
    private final PriorityScoreService priorityScoreService;
    private final SpacedRepetitionService spacedRepetitionService;
    private final GoogleCalendarEventService googleCalendarEventService;

    // ── Intégrations AWRO externes ───────────────────────────────────────────
    private final WeatherService weatherService;
    private final NewsApiService newsApiService;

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
     * Génère des sessions de travail planifiées pour l'étudiant.
     *
     * Étape 1 — Appel unique OpenWeatherMap AVANT la boucle :
     *   Détermine location et placeMode communs à toutes les sessions.
     *
     * Étape 2 — Boucle sur les N chapitres les plus prioritaires :
     *   - Crée chaque StudySession avec type / durée / lieu issus de l'étape 1
     *   - Pour les sessions WORK uniquement : appelle NewsAPI pour enrichir
     *     la session avec un article de veille technologique pertinent.
     *
     * Étape 3 — Synchronisation Google Calendar (optionnelle).
     *
     * Toutes les intégrations externes sont dans des try/catch ; une erreur
     * API ne bloque jamais la génération des sessions.
     */
    @Transactional
    public List<StudySession> generateSessions(User student, int maxSessions) {
        List<ChapterPriority> priorities = computePriorities(student);
        List<StudySession> created = new ArrayList<>();

        // ── ÉTAPE 1 : Météo — un seul appel avant la boucle ─────────────────
        WeatherResult weather = weatherService.getWeatherResult();

        LocalDateTime nextSlot = nextAvailableSlot();

        // ── ÉTAPE 2 : Génération des sessions ────────────────────────────────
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

            // Lieu et placeMode déterminés par la météo
            session.setPlaceMode(weather.placeMode());
            session.setLocation(weather.location());

            session.setScheduledFor(nextSlot);
            session.setDurationMinutes(resolveDuration(type));
            session.setLearningObjective("Etude : " + chapter.getTitle());
            session.setMissed(false);
            session.setReplanificationCount(0);

            // ── Enrichissement NewsAPI (uniquement pour sessions WORK) ────────
            if (type == SessionType.WORK) {
                enrichWithNewsArticle(session, chapter.getTitle());
            }

            created.add(studySessionRepository.save(session));
            nextSlot = nextSlot.plusDays(1);
            count++;
        }

        // ── ÉTAPE 3 : Synchronisation Google Calendar (optionnelle) ──────────
        try {
            googleCalendarEventService.createMissingCalendarEventsForStudent(student);
        } catch (Exception ignored) {}

        return created;
    }

    /**
     * Appelle NewsAPI et injecte le meilleur article dans la session WORK.
     * N'arrête jamais la génération en cas d'erreur.
     */
    private void enrichWithNewsArticle(StudySession session, String chapterTitle) {
        try {
            Optional<NewsArticle> article = newsApiService.findBestArticle(chapterTitle);
            article.ifPresent(a -> {
                session.setNewsArticleTitle(a.title());
                session.setNewsArticleUrl(a.url());
                session.setNewsArticleSource(a.source());
                session.setNewsRelevanceScore(a.score());
            });
        } catch (Exception ignored) {
            // Fallback silencieux : session créée sans article
        }
    }

    /** Premier créneau disponible : demain à 18h00. */
    private LocalDateTime nextAvailableSlot() {
        return LocalDateTime.now()
                .plusDays(1)
                .withHour(18)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);
    }

    /**
     * Détermine le type de session selon le priorityScore.
     * score > 0.7  → WORK     (90 min)
     * score > 0.4  → REVISION (45 min)
     * score <= 0.4 → MICRO    (20 min)
     */
    private SessionType resolveSessionType(double score, Chapter chapter) {
        if (score > 0.7) return SessionType.WORK;
        if (score > 0.4) return SessionType.REVISION;
        return SessionType.MICRO;
    }

    private int resolveDuration(SessionType type) {
        return switch (type) {
            case MICRO    -> 20;
            case REVISION -> 45;
            case WORK     -> 90;
        };
    }

    public record ChapterPriority(Chapter chapter, double score, boolean shouldReviseNow) {}
}
