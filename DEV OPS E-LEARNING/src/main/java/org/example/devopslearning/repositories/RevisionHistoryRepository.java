package org.example.devopslearning.repositories;

import org.example.devopslearning.entities.RevisionHistory;
import org.example.devopslearning.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface RevisionHistoryRepository extends JpaRepository<RevisionHistory, Long> {
    List<RevisionHistory> findByStudentAndChapterIdOrderByRevisionDateDesc(User student, Long chapterId);

    // findFirst... limits automatically to 1 result — avoids NonUniqueResultException
    Optional<RevisionHistory> findFirstByStudentAndChapterIdOrderByRevisionDateDesc(User student, Long chapterId);

    @Query("SELECT rh FROM RevisionHistory rh WHERE rh.student = :student AND rh.revisionDate >= :since ORDER BY rh.revisionDate DESC")
    List<RevisionHistory> findRecentRevisions(@Param("student") User student, @Param("since") Instant since);
}
