package org.example.devopslearning.repositories;

import org.example.devopslearning.entities.CollaborationProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CollaborationProfileRepository extends JpaRepository<CollaborationProfile, Long> {
    Optional<CollaborationProfile> findByStudentId(Long studentId);
}
