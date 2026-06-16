package org.example.devopslearning.services;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.*;
import org.example.devopslearning.enums.ChapterProgressStatus;
import org.example.devopslearning.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeacherDashboardService {

    private final CoursRepository coursRepository;
    private final ChapterRepository chapterRepository;
    private final ChapterProgressRepository chapterProgressRepository;
    private final CoursClassRepository coursClassRepository;
    private final InscriptionsClassRepository inscriptionsClassRepository;
    private final UserRepository userRepository;
    private final QcmRepository qcmRepository;
    private final AssignmentSubmissionRepository assignmentSubmissionRepository;
    private final AssignmentRepository assignmentRepository;

    @Getter
    @AllArgsConstructor
    public static class ChapterStatDTO {
        private final Chapter chapter;
        private final long totalEnrolled;
        private final long completed;
        private final double avgMastery;
        private final long notStarted;

        public double getCompletionRate() {
            return totalEnrolled > 0 ? (double) completed / totalEnrolled * 100.0 : 0.0;
        }

        public double getNotStartedRate() {
            return totalEnrolled > 0 ? (double) notStarted / totalEnrolled * 100.0 : 0.0;
        }

        public String getMasteryLabel() {
            if (avgMastery >= 0.75) return "Bonne";
            if (avgMastery >= 0.50) return "Moyenne";
            if (avgMastery >= 0.25) return "Faible";
            return "Très faible";
        }

        public String getMasteryColorClass() {
            if (avgMastery >= 0.75) return "success";
            if (avgMastery >= 0.50) return "warning";
            return "danger";
        }
    }

    @Getter
    @AllArgsConstructor
    public static class StudentDifficultyDTO {
        private final User student;
        private final long chaptersInDifficulty;
        private final double avgMastery;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getStats(Long teacherId) {
        User teacher = userRepository.findById(teacherId).orElseThrow();
        List<Cours> courses = coursRepository.findByCreatedBy(teacher);

        Map<String, Object> stats = new HashMap<>();

        if (courses.isEmpty()) {
            stats.put("chapterStats", List.of());
            stats.put("topFailedChapters", List.of());
            stats.put("neverOpenedChapters", List.of());
            stats.put("studentsInDifficulty", List.of());
            stats.put("publishedQcm", 0L);
            stats.put("pendingSubmissions", 0L);
            return stats;
        }

        List<Long> courseIds = courses.stream().map(Cours::getId).toList();

        // Tous les chapitres de tous les cours de l'enseignant
        List<Chapter> allChapters = courseIds.stream()
                .flatMap(cid -> chapterRepository.findByCourseIdOrderByOrdreAsc(cid).stream())
                .toList();

        // Statistiques par chapitre
        List<ChapterStatDTO> chapterStats = allChapters.stream().map(ch -> {
            long totalEnrolled = coursClassRepository.findByCoursId(ch.getCourse().getId()).stream()
                    .mapToLong(cc -> inscriptionsClassRepository.countByClasseId(cc.getClasse().getId()))
                    .sum();
            long completed = chapterProgressRepository.countCompletedForChapter(ch.getId());
            Double avgMastery = chapterProgressRepository.avgMasteryForChapter(ch.getId());
            long notStarted = chapterProgressRepository.countByChapterIdAndStatus(
                    ch.getId(), ChapterProgressStatus.NOT_STARTED);
            return new ChapterStatDTO(ch, totalEnrolled, completed,
                    avgMastery != null ? avgMastery : 0.0, notStarted);
        }).toList();

        // Top 3 chapitres les plus échoués (maîtrise moyenne la plus faible parmi ceux avec inscrits)
        List<ChapterStatDTO> topFailed = chapterStats.stream()
                .filter(cs -> cs.getTotalEnrolled() > 0)
                .sorted(Comparator.comparingDouble(ChapterStatDTO::getAvgMastery))
                .limit(3)
                .toList();

        // Chapitres jamais ouverts (> 30% des inscrits en NOT_STARTED)
        List<ChapterStatDTO> neverOpened = chapterStats.stream()
                .filter(cs -> cs.getTotalEnrolled() > 0 && cs.getNotStartedRate() > 30.0)
                .toList();

        // Étudiants en difficulté : maîtrise < 0.4 sur 2+ chapitres du cours de l'enseignant
        List<ChapterProgress> allLowMastery = allChapters.stream()
                .flatMap(ch -> chapterProgressRepository.findByChapterId(ch.getId()).stream())
                .filter(cp -> cp.getMasteryLevel() != null && cp.getMasteryLevel() < 0.4)
                .toList();

        // Grouper par ID étudiant (évite le problème de hashCode/equals sur entité JPA)
        Map<Long, List<ChapterProgress>> byStudentId = allLowMastery.stream()
                .collect(Collectors.groupingBy(cp -> cp.getStudent().getId()));

        List<StudentDifficultyDTO> studentsInDifficulty = byStudentId.entrySet().stream()
                .filter(e -> e.getValue().size() >= 2)
                .map(e -> {
                    User stu = e.getValue().get(0).getStudent();
                    double avg = e.getValue().stream()
                            .mapToDouble(cp -> cp.getMasteryLevel() != null ? cp.getMasteryLevel() : 0.0)
                            .average().orElse(0.0);
                    return new StudentDifficultyDTO(stu, e.getValue().size(), avg);
                })
                .sorted(Comparator.comparingDouble(StudentDifficultyDTO::getAvgMastery))
                .limit(10)
                .toList();

        // QCM publiés de l'enseignant
        long publishedQcm = qcmRepository.countByCreeeParIdAndPublieTrue(teacherId);

        // Devoirs en attente de correction (soumis mais non notés)
        long pendingSubmissions = assignmentRepository.findByTeacherId(teacherId).stream()
                .mapToLong(a -> assignmentSubmissionRepository.countPendingByAssignmentId(a.getId()))
                .sum();

        stats.put("chapterStats", chapterStats);
        stats.put("topFailedChapters", topFailed);
        stats.put("neverOpenedChapters", neverOpened);
        stats.put("studentsInDifficulty", studentsInDifficulty);
        stats.put("publishedQcm", publishedQcm);
        stats.put("pendingSubmissions", pendingSubmissions);

        return stats;
    }
}
