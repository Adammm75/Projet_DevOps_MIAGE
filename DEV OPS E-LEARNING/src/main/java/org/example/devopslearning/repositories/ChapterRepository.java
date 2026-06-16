package org.example.devopslearning.repositories;

import org.example.devopslearning.entities.Chapter;
import org.example.devopslearning.entities.Cours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, Long> {
    List<Chapter> findByCourseOrderByOrdreAsc(Cours course);
    List<Chapter> findByCourseIdOrderByOrdreAsc(Long courseId);
    long countByCourse(Cours course);
}
