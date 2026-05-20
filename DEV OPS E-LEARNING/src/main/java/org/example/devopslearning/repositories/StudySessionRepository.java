package org.example.devopslearning.repositories;

import org.example.devopslearning.entities.StudySession;
import org.example.devopslearning.enums.CollaborationSessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudySessionRepository extends JpaRepository<StudySession, Long> {
    Optional<StudySession> findBySuggestionId(Long suggestionId);
    List<StudySession> findByStudentAIdOrStudentBIdOrderByScheduledForDesc(Long studentAId, Long studentBId);
    List<StudySession> findByCourse_CreatedBy_IdOrderByScheduledForDesc(Long teacherId);
    long countByStudentAIdOrStudentBIdAndStatus(Long studentAId, Long studentBId, CollaborationSessionStatus status);
}
