package org.example.devopslearning.repositories;

import org.example.devopslearning.activity.StudentActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

public interface StudentActivityRepository extends JpaRepository<StudentActivity, Long> {

    @Query("select sa from StudentActivity sa where sa.student.id = :studentId order by sa.activityTime desc")
    List<StudentActivity> findByStudentOrderByActivityTimeDesc(@Param("studentId") Long studentId);

    @Query("select sa from StudentActivity sa where sa.student.id = :studentId and sa.course.id = :courseId order by sa.activityTime desc")
    List<StudentActivity> findByStudentAndCourseOrderByActivityTimeDesc(@Param("studentId") Long studentId, @Param("courseId") Long courseId);

    @Query("select max(sa.activityTime) from StudentActivity sa where sa.student.id = :studentId")
    LocalDateTime findLastActivityTimeForStudent(@Param("studentId") Long studentId);

    List<StudentActivity> findByStudent_IdAndActivityTimeAfter(Long studentId, LocalDateTime after);

    /**
     * ✅ Compte les activités sur une plage — utilise Instant car activity_time est DATETIME mappé en Instant
     */
    long countByActivityTimeBetween(Instant from, Instant to);
}