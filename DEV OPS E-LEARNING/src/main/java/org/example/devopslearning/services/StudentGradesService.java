package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.NotesCour;
import org.example.devopslearning.repositories.NotesCourRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class StudentGradesService {

    private final NotesCourRepository notesCourRepository;

    public List<NotesCour> getAllGrades(Long studentId) {
        return notesCourRepository.findByEtudiantId(studentId);
    }

    /**
     * Statistiques calculées uniquement sur les notes finales publiées
     * (une note "en attente" n'a pas encore de valeur et n'est pas comptée).
     */
    public Map<String, Object> calculateStatistics(Long studentId) {
        List<BigDecimal> finals = getAllGrades(studentId).stream()
                .map(NotesCour::getNoteFinale)
                .filter(Objects::nonNull)
                .toList();

        Map<String, Object> stats = new HashMap<>();
        if (finals.isEmpty()) {
            stats.put("averageGrade", BigDecimal.ZERO);
            stats.put("totalGrades", 0);
            stats.put("passedCourses", 0L);
            stats.put("failedCourses", 0L);
            return stats;
        }

        BigDecimal sum = finals.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal avg = sum.divide(BigDecimal.valueOf(finals.size()), 2, RoundingMode.HALF_UP);
        long passed = finals.stream().filter(n -> n.compareTo(BigDecimal.TEN) >= 0).count();

        stats.put("averageGrade", avg);
        stats.put("totalGrades", finals.size());
        stats.put("passedCourses", passed);
        stats.put("failedCourses", finals.size() - passed);
        stats.put("highestGrade", finals.stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
        stats.put("lowestGrade", finals.stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO));
        return stats;
    }
}
