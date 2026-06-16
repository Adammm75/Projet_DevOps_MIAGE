package org.example.devopslearning.repositories;

import org.example.devopslearning.entities.StudyMatchSuggestion;
import org.example.devopslearning.enums.CollaborationSuggestionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface StudyMatchSuggestionRepository extends JpaRepository<StudyMatchSuggestion, Long> {

        List<StudyMatchSuggestion> findByRequesterIdOrSuggestedStudentIdOrderByCreatedAtDesc(
                        Long requesterId,
                        Long suggestedStudentId);

        List<StudyMatchSuggestion> findByCourseIdOrderByMatchScoreDesc(Long courseId);

        List<StudyMatchSuggestion> findTop20ByCourse_CreatedBy_IdOrderByCreatedAtDesc(Long teacherId);

        List<StudyMatchSuggestion> findByStatusOrderByCreatedAtDesc(CollaborationSuggestionStatus status);

        Optional<StudyMatchSuggestion> findByCourseIdAndRequesterIdAndSuggestedStudentIdAndStatus(
                        Long courseId,
                        Long requesterId,
                        Long suggestedStudentId,
                        CollaborationSuggestionStatus status);

        boolean existsByCourseIdAndRequesterIdAndSuggestedStudentIdAndStatus(
                        Long courseId,
                        Long requesterId,
                        Long suggestedStudentId,
                        CollaborationSuggestionStatus status);

        @Query("""
                        SELECT COUNT(s) > 0
                        FROM StudyMatchSuggestion s
                        WHERE s.course.id = :courseId
                          AND s.status IN :statuses
                          AND (
                                (s.requester.id = :studentAId AND s.suggestedStudent.id = :studentBId)
                                OR
                                (s.requester.id = :studentBId AND s.suggestedStudent.id = :studentAId)
                          )
                        """)
        boolean existsActiveSuggestionBetween(
                        @Param("courseId") Long courseId,
                        @Param("studentAId") Long studentAId,
                        @Param("studentBId") Long studentBId,
                        @Param("statuses") Collection<CollaborationSuggestionStatus> statuses);
}