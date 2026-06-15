package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.*;
import org.example.devopslearning.enums.ChapterProgressStatus;
import org.example.devopslearning.enums.CollaborationMode;
import org.example.devopslearning.enums.CollaborationPlaceMode;
import org.example.devopslearning.enums.CollaborationSessionStatus;
import org.example.devopslearning.enums.SessionType;
import org.example.devopslearning.repositories.ChapterProgressRepository;
import org.example.devopslearning.repositories.NotificationRepository;
import org.example.devopslearning.repositories.StudySessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SpacedRepetitionService {

    private final ChapterProgressRepository chapterProgressRepository;
    private final StudySessionRepository studySessionRepository;
    private final NotificationRepository notificationRepository;

    /**
     * Algorithme SM-2 : planifie la prochaine révision après qu'une session est marquée DONE.
     * Met à jour l'état SM-2 dans ChapterProgress et crée une nouvelle StudySession.
     */
    @Transactional
    public void scheduleNextRevision(StudySession session, User student) {
        try {
            Chapter chapter = session.getChapter();
            int intervalDays;

            if (chapter != null) {
                ChapterProgress cp = chapterProgressRepository
                        .findByStudentAndChapterId(student, chapter.getId())
                        .orElse(null);

                if (cp != null) {
                    double mastery = cp.getMasteryLevel() != null ? cp.getMasteryLevel() : 0.0;
                    int quality = masteryToQuality(mastery);
                    intervalDays = applySm2(cp, quality);
                    chapterProgressRepository.save(cp);
                } else {
                    intervalDays = 7;
                }
            } else {
                intervalDays = 7;
            }

            createNextSession(session, intervalDays);
        } catch (Exception e) {
            // Ne pas bloquer le mark-done si la planification échoue
        }
    }

    // ─── Rétention & décision de révision ────────────────────────────────────

    /**
     * Courbe d'oubli d'Ebbinghaus : R = e^(-t/S)
     * La stabilité S est proportionnelle au score obtenu lors de la dernière révision.
     * Score 0.0 → S = 2 jours (oubli très rapide)
     * Score 1.0 → S = 30 jours (bonne rétention)
     *
     * @param daysSince     jours écoulés depuis la dernière révision
     * @param scoreObtained score de la dernière révision (0.0 à 1.0)
     * @return taux de rétention entre 0.0 et 1.0
     */
    public double computeRetention(long daysSince, double scoreObtained) {
        double clampedScore = Math.max(0.0, Math.min(1.0, scoreObtained));
        double stability = 2.0 + 28.0 * clampedScore;
        double retention = Math.exp(-daysSince / stability);
        return Math.max(0.0, Math.min(1.0, retention));
    }

    /**
     * Détermine si un chapitre doit être révisé maintenant pour cet étudiant.
     * Retourne true si :
     *   - aucun progrès enregistré (jamais étudié)
     *   - maîtrise faible (< 40%)
     *   - l'intervalle SM-2 est dépassé depuis le dernier accès
     */
    public boolean shouldReviseNow(User student, Chapter chapter) {
        Optional<ChapterProgress> opt = chapterProgressRepository
                .findByStudentAndChapterId(student, chapter.getId());

        if (opt.isEmpty() || opt.get().getStatus() == ChapterProgressStatus.NOT_STARTED) {
            return true;
        }

        ChapterProgress cp = opt.get();

        if (cp.getMasteryLevel() != null && cp.getMasteryLevel() < 0.4) {
            return true;
        }

        if (cp.getLastAccessDate() == null) {
            return true;
        }

        long daysSince = ChronoUnit.DAYS.between(cp.getLastAccessDate(), Instant.now());
        return daysSince >= cp.getSm2Interval();
    }

    // ─── SM-2 core ────────────────────────────────────────────────────────────

    private int masteryToQuality(double mastery) {
        if (mastery >= 0.9) return 5;
        if (mastery >= 0.7) return 4;
        if (mastery >= 0.5) return 3;
        if (mastery >= 0.3) return 2;
        return 1;
    }

    private int applySm2(ChapterProgress cp, int quality) {
        int n        = cp.getSm2Repetitions();
        int interval = cp.getSm2Interval();
        double ef    = cp.getSm2EasinessFactor();

        if (quality < 3) {
            n        = 0;
            interval = 1;
        } else {
            if      (n == 0) interval = 1;
            else if (n == 1) interval = 6;
            else             interval = (int) Math.round(interval * ef);
            n++;
        }

        ef = ef + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02));
        if (ef < 1.3) ef = 1.3;

        cp.setSm2Repetitions(n);
        cp.setSm2Interval(interval);
        cp.setSm2EasinessFactor(ef);

        return interval;
    }

    // ─── Création de la session suivante ──────────────────────────────────────

    private void createNextSession(StudySession original, int intervalDays) {
        StudySession next = new StudySession();
        next.setStudentA(original.getStudentA());
        next.setStudentB(original.getStudentB());
        next.setCourse(original.getCourse());
        next.setChapter(original.getChapter());
        next.setMode(original.getMode() != null ? original.getMode() : CollaborationMode.PEER_REVISION);
        next.setPlaceMode(original.getPlaceMode() != null ? original.getPlaceMode() : CollaborationPlaceMode.REMOTE);
        next.setType(SessionType.REVISION);
        next.setScheduledFor(LocalDateTime.now().plusDays(intervalDays));
        next.setDurationMinutes(original.getDurationMinutes());
        next.setSoloRevision(original.isSoloRevision());
        next.setStatus(CollaborationSessionStatus.PLANNED);

        String chapterTitle = original.getChapter() != null ? original.getChapter().getTitle() : null;
        next.setLearningObjective(chapterTitle != null
                ? "Révision SM-2 — " + chapterTitle
                : "Révision planifiée (SM-2)");

        studySessionRepository.save(next);

        notify(original.getStudentA(), intervalDays, chapterTitle);

        if (original.getStudentB() != null
                && !original.getStudentB().getId().equals(original.getStudentA().getId())) {
            notify(original.getStudentB(), intervalDays, chapterTitle);
        }
    }

    private void notify(User user, int intervalDays, String chapterTitle) {
        String label = chapterTitle != null ? "\"" + chapterTitle + "\"" : "ce chapitre";
        notificationRepository.save(Notification.builder()
                .user(user)
                .type("REVISION_PLANIFIEE")
                .title("Prochaine révision planifiée")
                .content("Votre prochaine révision de " + label + " est planifiée dans "
                        + intervalDays + " jour(s) (algorithme SM-2).")
                .isRead(false)
                .build());
    }
}
