package org.example.devopslearning.services;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.Chapter;
import org.example.devopslearning.entities.ChapterProgress;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.enums.ChapterProgressStatus;
import org.example.devopslearning.repositories.ChapterProgressRepository;
import org.example.devopslearning.repositories.ChapterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChapterProgressService {

    private final ChapterProgressRepository chapterProgressRepository;
    private final ChapterRepository chapterRepository;

    @Getter
    public static class ChapterRow {
        private final Chapter chapter;
        private final ChapterProgress progress;

        public ChapterRow(Chapter chapter, ChapterProgress progress) {
            this.chapter = chapter;
            this.progress = progress;
        }

        public String getStatus() {
            if (progress == null) return "NOT_STARTED";
            return progress.getStatus().name();
        }

        public int getMasteryPercent() {
            if (progress == null || progress.getMasteryLevel() == null) return 0;
            return (int) (progress.getMasteryLevel() * 100);
        }

        public boolean isCompleted() {
            return progress != null && progress.getStatus() == ChapterProgressStatus.COMPLETED;
        }

        public boolean isInProgress() {
            return progress != null && progress.getStatus() == ChapterProgressStatus.IN_PROGRESS;
        }

        public boolean isNotStarted() {
            return progress == null || progress.getStatus() == ChapterProgressStatus.NOT_STARTED;
        }
    }

    @Getter
    public static class ChapterStat {
        private final Chapter chapter;
        private final long totalStudents;
        private final long completedCount;
        private final double completionRate;
        private final double avgMastery;

        public ChapterStat(Chapter chapter, long totalStudents, long completedCount, double avgMastery) {
            this.chapter = chapter;
            this.totalStudents = totalStudents;
            this.completedCount = completedCount;
            this.completionRate = totalStudents > 0 ? (completedCount * 100.0 / totalStudents) : 0.0;
            this.avgMastery = avgMastery;
        }

        public int getCompletionPercent() { return (int) completionRate; }
        public int getAvgMasteryPercent() { return (int) (avgMastery * 100); }
    }

    public List<ChapterRow> getChapterRowsForCourse(User student, Long courseId) {
        List<Chapter> chapters = chapterRepository.findByCourseIdOrderByOrdreAsc(courseId);
        List<ChapterProgress> progresses = chapterProgressRepository.findByStudent(student);
        Map<Long, ChapterProgress> byChapterId = progresses.stream()
                .filter(p -> p.getChapter().getCourse().getId().equals(courseId))
                .collect(Collectors.toMap(p -> p.getChapter().getId(), p -> p));
        return chapters.stream()
                .map(c -> new ChapterRow(c, byChapterId.get(c.getId())))
                .collect(Collectors.toList());
    }

    public List<ChapterStat> getChapterStatsForCourse(Long courseId) {
        List<Chapter> chapters = chapterRepository.findByCourseIdOrderByOrdreAsc(courseId);
        return chapters.stream().map(ch -> {
            List<ChapterProgress> progresses = chapterProgressRepository.findByChapterId(ch.getId());
            long total = progresses.size();
            long completed = progresses.stream()
                    .filter(p -> p.getStatus() == ChapterProgressStatus.COMPLETED)
                    .count();
            Double avg = chapterProgressRepository.avgMasteryForChapter(ch.getId());
            return new ChapterStat(ch, total, completed, avg != null ? avg : 0.0);
        }).collect(Collectors.toList());
    }

    @Transactional
    public ChapterProgress markAccessed(User student, Chapter chapter) {
        ChapterProgress cp = chapterProgressRepository
                .findByStudentAndChapterId(student, chapter.getId())
                .orElseGet(() -> {
                    ChapterProgress p = new ChapterProgress();
                    p.setStudent(student);
                    p.setChapter(chapter);
                    return p;
                });
        if (cp.getFirstAccessDate() == null) cp.setFirstAccessDate(Instant.now());
        cp.setLastAccessDate(Instant.now());
        if (cp.getStatus() == ChapterProgressStatus.NOT_STARTED) {
            cp.setStatus(ChapterProgressStatus.IN_PROGRESS);
        }
        return chapterProgressRepository.save(cp);
    }

    @Transactional
    public ChapterProgress markCompleted(User student, Long chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new IllegalArgumentException("Chapitre introuvable : " + chapterId));
        ChapterProgress cp = chapterProgressRepository
                .findByStudentAndChapterId(student, chapterId)
                .orElseGet(() -> {
                    ChapterProgress p = new ChapterProgress();
                    p.setStudent(student);
                    p.setChapter(chapter);
                    return p;
                });
        cp.setStatus(ChapterProgressStatus.COMPLETED);
        if (cp.getFirstAccessDate() == null) cp.setFirstAccessDate(Instant.now());
        cp.setLastAccessDate(Instant.now());
        return chapterProgressRepository.save(cp);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateMastery(User student, Long chapterId, double score) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new IllegalArgumentException("Chapitre introuvable : " + chapterId));
        ChapterProgress cp = chapterProgressRepository
                .findByStudentAndChapterId(student, chapterId)
                .orElseGet(() -> {
                    ChapterProgress p = new ChapterProgress();
                    p.setStudent(student);
                    p.setChapter(chapter);
                    return p;
                });
        double current = cp.getMasteryLevel() != null ? cp.getMasteryLevel() : 0.0;
        cp.setMasteryLevel(Math.max(current, score));
        if (score >= 0.7 && cp.getStatus() != ChapterProgressStatus.COMPLETED) {
            cp.setStatus(ChapterProgressStatus.COMPLETED);
        }
        chapterProgressRepository.save(cp);
    }
}
