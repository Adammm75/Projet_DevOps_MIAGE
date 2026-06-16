package org.example.devopslearning.repositories;

import org.example.devopslearning.entities.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {

    @Query("SELECT e FROM Exam e WHERE e.course.id = :courseId ORDER BY e.dateExam ASC")
    List<Exam> findByCourseIdOrderByDateExamAsc(@Param("courseId") Long courseId);

    @Query("SELECT e FROM Exam e WHERE e.createdBy.id = :teacherId ORDER BY e.dateExam ASC")
    List<Exam> findByCreatedByIdOrderByDateExamAsc(@Param("teacherId") Long teacherId);

    @Query("SELECT e FROM Exam e WHERE e.course.id = :courseId AND e.createdBy.id = :teacherId ORDER BY e.dateExam ASC")
    List<Exam> findByCourseIdAndCreatedByIdOrderByDateExamAsc(@Param("courseId") Long courseId,
                                                               @Param("teacherId") Long teacherId);

    @Query("SELECT e FROM Exam e WHERE e.course.id = :courseId AND e.dateExam BETWEEN :from AND :to ORDER BY e.dateExam ASC")
    List<Exam> findUpcomingByCourse(@Param("courseId") Long courseId,
                                    @Param("from") LocalDateTime from,
                                    @Param("to") LocalDateTime to);

    @Query("SELECT e FROM Exam e JOIN e.chapters c WHERE c.id = :chapterId ORDER BY e.dateExam ASC")
    List<Exam> findByChapterId(@Param("chapterId") Long chapterId);

    @Query("SELECT e FROM Exam e WHERE e.course.id IN :courseIds AND e.dateExam BETWEEN :from AND :to ORDER BY e.dateExam ASC")
    List<Exam> findUpcomingByCourseIds(@Param("courseIds") List<Long> courseIds,
                                       @Param("from") LocalDateTime from,
                                       @Param("to") LocalDateTime to);
}
