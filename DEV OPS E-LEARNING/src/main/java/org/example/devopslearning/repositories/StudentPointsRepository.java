package org.example.devopslearning.repositories;

import org.example.devopslearning.entities.StudentPoints;
import org.example.devopslearning.entities.StudentPoints.AcademicLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentPointsRepository extends JpaRepository<StudentPoints, Long> {

    Optional<StudentPoints> findByStudentIdAndCourseId(Long studentId, Long courseId);

    /** Classement par points décroissants pour un cours */
    @Query("SELECT sp FROM StudentPoints sp WHERE sp.course.id = :courseId ORDER BY sp.totalPoints DESC")
    List<StudentPoints> findByCourseIdOrderByPointsDesc(@Param("courseId") Long courseId);

    /** Étudiants par niveau pour un cours */
    List<StudentPoints> findByCourseIdAndAcademicLevel(Long courseId, AcademicLevel level);

    /** Répartition des niveaux pour un cours */
    @Query("SELECT sp.academicLevel, COUNT(sp) FROM StudentPoints sp WHERE sp.course.id = :courseId GROUP BY sp.academicLevel")
    List<Object[]> countByLevelForCourse(@Param("courseId") Long courseId);

    /** Moyenne des points d'un cours */
    @Query("SELECT AVG(sp.totalPoints) FROM StudentPoints sp WHERE sp.course.id = :courseId")
    Double avgPointsForCourse(@Param("courseId") Long courseId);

    /** Points totaux cumulés de l'étudiant sur tous ses cours */
    @Query("SELECT SUM(sp.totalPoints) FROM StudentPoints sp WHERE sp.student.id = :studentId")
    Integer sumPointsByStudent(@Param("studentId") Long studentId);
}