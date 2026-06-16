package org.example.devopslearning.repositories;

import org.example.devopslearning.entities.StudySession;
import org.example.devopslearning.enums.CollaborationSessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface StudySessionRepository extends JpaRepository<StudySession, Long> {
    Optional<StudySession> findBySuggestionId(Long suggestionId);
    List<StudySession> findByStudentAIdOrStudentBIdOrderByScheduledForDesc(Long studentAId, Long studentBId);
    List<StudySession> findByCourse_CreatedBy_IdOrderByScheduledForDesc(Long teacherId);
    @Query("SELECT COUNT(s) FROM StudySession s WHERE (s.studentA.id = :sid OR s.studentB.id = :sid) AND s.status = :status")
    long countByStudentAndStatus(@Param("sid") Long studentId, @Param("status") CollaborationSessionStatus status);

    @Query("SELECT s FROM StudySession s WHERE (s.studentA.id = :sid OR s.studentB.id = :sid) AND s.status = :status AND s.scheduledFor >= :from ORDER BY s.scheduledFor ASC")
    List<StudySession> findUpcomingByStudent(@Param("sid") Long studentId,
                                             @Param("status") CollaborationSessionStatus status,
                                             @Param("from") LocalDateTime from);

    @Query("SELECT s FROM StudySession s WHERE (s.studentA.id = :sid OR s.studentB.id = :sid) AND s.status = :status AND s.scheduledFor < :before ORDER BY s.scheduledFor DESC")
    List<StudySession> findMissedByStudent(@Param("sid") Long studentId,
                                           @Param("status") CollaborationSessionStatus status,
                                           @Param("before") LocalDateTime before);

    @Query("SELECT s FROM StudySession s WHERE (s.studentA.id = :sid OR s.studentB.id = :sid) AND s.scheduledFor BETWEEN :from AND :to ORDER BY s.scheduledFor ASC")
    List<StudySession> findByStudentBetween(@Param("sid") Long studentId,
                                            @Param("from") LocalDateTime from,
                                            @Param("to") LocalDateTime to);
}
