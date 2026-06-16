package org.example.devopslearning.repositories;

import org.example.devopslearning.entities.GoogleCalendarConnection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GoogleCalendarConnectionRepository extends JpaRepository<GoogleCalendarConnection, Long> {

    Optional<GoogleCalendarConnection> findByUserId(Long userId);

    boolean existsByUserIdAndConnectedTrue(Long userId);
}