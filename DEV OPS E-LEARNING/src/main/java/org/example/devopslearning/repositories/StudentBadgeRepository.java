package org.example.devopslearning.repositories;

import org.example.devopslearning.entities.StudentBadge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentBadgeRepository extends JpaRepository<StudentBadge, Long> {

    List<StudentBadge> findByStudentIdAndCourseId(Long studentId, Long courseId);

    List<StudentBadge> findByStudentId(Long studentId);

    List<StudentBadge> findByCourseId(Long courseId);

    boolean existsByStudentIdAndBadgeIdAndCourseId(Long studentId, Long badgeId, Long courseId);

    @Query("SELECT sb FROM StudentBadge sb WHERE sb.course.id = :courseId ORDER BY sb.earnedAt DESC")
    List<StudentBadge> findByCourseIdOrderByEarnedAtDesc(@Param("courseId") Long courseId);

    @Query("SELECT COUNT(DISTINCT sb.badge.id) FROM StudentBadge sb WHERE sb.student.id = :studentId AND sb.course.id = :courseId")
    long countDistinctBadgesByStudentAndCourse(@Param("studentId") Long studentId, @Param("courseId") Long courseId);
}