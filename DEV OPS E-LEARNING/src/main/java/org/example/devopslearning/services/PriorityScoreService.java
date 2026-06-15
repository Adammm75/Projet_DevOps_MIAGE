package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.Chapter;
import org.example.devopslearning.entities.ChapterProgress;
import org.example.devopslearning.entities.RevisionHistory;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.enums.ChapterProgressStatus;
import org.example.devopslearning.repositories.ChapterProgressRepository;
import org.example.devopslearning.repositories.RevisionHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * Formule : priorityScore = 0.35×urgence + 0.25×difficulte + 0.20×oubli + 0.20×coefficient
 *
 * urgence   : 1.0 si jamais etudié, sinon basé sur délai depuis dernière révision
 * difficulte: 1 - masteryLevel (0 = parfaitement maîtrisé, 1 = pas du tout)
 * oubli     : courbe d'oubli d'Ebbinghaus (1 - R), R = e^(-t/stabilite)
 * coefficient: poids pédagogique du chapitre (0.0 à 1.0)
 */
@Service
@RequiredArgsConstructor
public class PriorityScoreService {

    private static final double W_URGENCE = 0.35;
    private static final double W_DIFFICULTE = 0.25;
    private static final double W_OUBLI = 0.20;
    private static final double W_COEFFICIENT = 0.20;

    private final ChapterProgressRepository chapterProgressRepository;
    private final RevisionHistoryRepository revisionHistoryRepository;
    private final SpacedRepetitionService spacedRepetitionService;

    public double compute(User student, Chapter chapter) {
        double urgence = computeUrgence(student, chapter);
        double difficulte = computeDifficulte(student, chapter);
        double oubli = computeOubli(student, chapter);
        double coefficient = chapter.getCoefficient() != null ? chapter.getCoefficient() : 0.5;

        return W_URGENCE * urgence
                + W_DIFFICULTE * difficulte
                + W_OUBLI * oubli
                + W_COEFFICIENT * coefficient;
    }

    private double computeUrgence(User student, Chapter chapter) {
        Optional<RevisionHistory> last = revisionHistoryRepository
                .findFirstByStudentAndChapterIdOrderByRevisionDateDesc(student, chapter.getId());

        if (last.isEmpty()) {
            return 1.0;
        }

        long daysSince = ChronoUnit.DAYS.between(
                last.get().getRevisionDate(), Instant.now());

        if (daysSince <= 1) return 0.1;
        if (daysSince <= 3) return 0.3;
        if (daysSince <= 7) return 0.6;
        if (daysSince <= 14) return 0.8;
        return 1.0;
    }

    private double computeDifficulte(User student, Chapter chapter) {
        Optional<ChapterProgress> progress = chapterProgressRepository
                .findByStudentAndChapterId(student, chapter.getId());

        if (progress.isEmpty() || progress.get().getStatus() == ChapterProgressStatus.NOT_STARTED) {
            return 1.0;
        }

        double mastery = progress.get().getMasteryLevel() != null
                ? progress.get().getMasteryLevel() : 0.0;
        return 1.0 - mastery;
    }

    private double computeOubli(User student, Chapter chapter) {
        Optional<RevisionHistory> last = revisionHistoryRepository
                .findFirstByStudentAndChapterIdOrderByRevisionDateDesc(student, chapter.getId());

        if (last.isEmpty()) {
            return 1.0;
        }

        double scoreObtained = last.get().getScoreObtained() != null
                ? last.get().getScoreObtained() : 0.5;

        long daysSince = ChronoUnit.DAYS.between(
                last.get().getRevisionDate(), Instant.now());

        double retention = spacedRepetitionService.computeRetention(daysSince, scoreObtained);
        return 1.0 - retention;
    }
}
