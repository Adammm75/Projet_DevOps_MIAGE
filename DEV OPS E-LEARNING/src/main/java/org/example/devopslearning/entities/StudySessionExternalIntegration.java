package org.example.devopslearning.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "study_session_external_integrations", uniqueConstraints = {
        @UniqueConstraint(name = "uk_study_session_external_integration_session", columnNames = "session_id")
})
public class StudySessionExternalIntegration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private StudySession session;

    @Column(name = "calendar_enabled", nullable = false)
    private boolean calendarEnabled = false;

    @Column(name = "calendar_event_created", nullable = false)
    private boolean calendarEventCreated = false;

    @Column(name = "calendar_event_id")
    private String calendarEventId;

    @Column(name = "calendar_html_link", length = 1000)
    private String calendarHtmlLink;

    @Column(name = "maps_enabled", nullable = false)
    private boolean mapsEnabled = false;

    @Column(name = "suggested_place_name")
    private String suggestedPlaceName;

    @Column(name = "suggested_place_address", length = 1000)
    private String suggestedPlaceAddress;

    @Column(name = "route_duration_minutes")
    private Integer routeDurationMinutes;

    @Column(name = "integration_status", nullable = false)
    private String integrationStatus = "PENDING";

    @Column(name = "last_error", length = 2000)
    private String lastError;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @Column(name = "maps_status", nullable = false)
    private String mapsStatus = "PENDING";

    @Column(name = "maps_last_error", length = 2000)
    private String mapsLastError;

    @Column(name = "route_distance_meters")
    private Integer routeDistanceMeters;

    @PrePersist
    public void prePersist() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = Instant.now();
    }
}
