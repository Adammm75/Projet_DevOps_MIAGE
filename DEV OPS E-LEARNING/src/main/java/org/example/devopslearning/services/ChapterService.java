package org.example.devopslearning.services;

import lombok.RequiredArgsConstructor;
import org.example.devopslearning.entities.Chapter;
import org.example.devopslearning.entities.Cours;
import org.example.devopslearning.repositories.ChapterRepository;
import org.example.devopslearning.repositories.CoursRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChapterService {

    private final ChapterRepository chapterRepository;
    private final CoursRepository coursRepository;

    public List<Chapter> findByCourseId(Long courseId) {
        return chapterRepository.findByCourseIdOrderByOrdreAsc(courseId);
    }

    public Chapter findById(Long id) {
        return chapterRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Chapitre introuvable : " + id));
    }

    @Transactional
    public Chapter create(Long courseId, String title, String description,
                          Double coefficient, Integer estimatedDurationMinutes, String notionsCles) {
        Cours course = coursRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Cours introuvable : " + courseId));

        int nextOrdre = (int) chapterRepository.countByCourse(course);

        Chapter chapter = new Chapter();
        chapter.setCourse(course);
        chapter.setTitle(title);
        chapter.setDescription(description);
        chapter.setOrdre(nextOrdre);
        chapter.setCoefficient(coefficient != null ? coefficient : 0.5);
        chapter.setEstimatedDurationMinutes(estimatedDurationMinutes != null ? estimatedDurationMinutes : 60);
        chapter.setNotionsCles(notionsCles);

        return chapterRepository.save(chapter);
    }

    @Transactional
    public Chapter update(Long id, String title, String description,
                          Double coefficient, Integer estimatedDurationMinutes, String notionsCles) {
        Chapter chapter = findById(id);
        chapter.setTitle(title);
        chapter.setDescription(description);
        if (coefficient != null) chapter.setCoefficient(Math.max(0.0, Math.min(1.0, coefficient)));
        if (estimatedDurationMinutes != null) chapter.setEstimatedDurationMinutes(estimatedDurationMinutes);
        chapter.setNotionsCles(notionsCles);
        return chapterRepository.save(chapter);
    }

    @Transactional
    public void delete(Long id) {
        Chapter chapter = findById(id);
        chapterRepository.delete(chapter);
    }

    @Transactional
    public void reorder(Long id, int newOrdre) {
        Chapter chapter = findById(id);
        chapter.setOrdre(newOrdre);
        chapterRepository.save(chapter);
    }

    @Transactional
    public Chapter updateCoefficient(Long id, Double coefficient) {
        Chapter chapter = findById(id);
        double clamped = Math.max(0.0, Math.min(1.0, coefficient));
        chapter.setCoefficient(clamped);
        return chapterRepository.save(chapter);
    }

    @Transactional
    public void bulkReorder(List<java.util.Map<String, Object>> items) {
        for (java.util.Map<String, Object> item : items) {
            Long chapterId = Long.valueOf(item.get("chapterId").toString());
            int ordre = Integer.parseInt(item.get("ordre").toString());
            reorder(chapterId, ordre);
        }
    }
}
