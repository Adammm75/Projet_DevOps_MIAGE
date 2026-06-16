package org.example.devopslearning.repositories;

import org.example.devopslearning.entities.ChapterProgress;
import org.example.devopslearning.entities.User;
import org.example.devopslearning.enums.ChapterProgressStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChapterProgressRepository extends JpaRepository<ChapterProgress, Long> {
    Optional<ChapterProgress> findByStudentAndChapterId(User student, Long chapterId);
    List<ChapterProgress> findByStudent(User student);
    List<ChapterProgress> findByStudentAndStatus(User student, ChapterProgressStatus status);

    List<ChapterProgress> findByChapterId(Long chapterId);

    @Query("SELECT COUNT(cp) FROM ChapterProgress cp WHERE cp.chapter.id = :chapterId AND cp.status = 'COMPLETED'")
    long countCompletedForChapter(@Param("chapterId") Long chapterId);

    @Query("SELECT AVG(cp.masteryLevel) FROM ChapterProgress cp WHERE cp.chapter.id = :chapterId")
    Double avgMasteryForChapter(@Param("chapterId") Long chapterId);

    @Query("SELECT AVG(cp.masteryLevel) FROM ChapterProgress cp WHERE cp.student = :student AND cp.chapter.course.id = :courseId")
    Double avgMasteryByCourse(@Param("student") User student, @Param("courseId") Long courseId);

    @Query("SELECT COUNT(cp) FROM ChapterProgress cp WHERE cp.chapter.id = :chapterId AND cp.status = :status")
    long countByChapterIdAndStatus(@Param("chapterId") Long chapterId,
                                   @Param("status") ChapterProgressStatus status);
}
