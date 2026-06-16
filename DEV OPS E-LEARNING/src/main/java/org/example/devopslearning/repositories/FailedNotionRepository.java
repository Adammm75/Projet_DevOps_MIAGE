package org.example.devopslearning.repositories;

import org.example.devopslearning.entities.FailedNotion;
import org.example.devopslearning.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FailedNotionRepository extends JpaRepository<FailedNotion, Long> {
    List<FailedNotion> findByStudentAndRevisedFalse(User student);
    List<FailedNotion> findByTentativeId(Long tentativeId);

    @Query("SELECT fn.notion, COUNT(fn) as failCount FROM FailedNotion fn WHERE fn.tentative.qcm.id = :qcmId GROUP BY fn.notion ORDER BY failCount DESC")
    List<Object[]> countFailsByNotionForQcm(@Param("qcmId") Long qcmId);

    @Query("SELECT fn.notion, COUNT(fn) as failCount FROM FailedNotion fn WHERE fn.student = :student AND fn.revised = false GROUP BY fn.notion ORDER BY failCount DESC")
    List<Object[]> topUnrevisedNotionsForStudent(@Param("student") User student);
}
