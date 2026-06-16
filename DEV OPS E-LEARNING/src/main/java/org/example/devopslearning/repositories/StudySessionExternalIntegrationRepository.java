package org.example.devopslearning.repositories;

import org.example.devopslearning.entities.StudySessionExternalIntegration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudySessionExternalIntegrationRepository
        extends JpaRepository<StudySessionExternalIntegration, Long> {

    Optional<StudySessionExternalIntegration> findBySessionId(Long sessionId);
}