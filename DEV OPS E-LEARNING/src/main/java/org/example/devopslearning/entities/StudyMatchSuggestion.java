package org.example.devopslearning.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.devopslearning.enums.CollaborationMode;
import org.example.devopslearning.enums.CollaborationPlaceMode;
import org.example.devopslearning.enums.CollaborationSuggestionStatus;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "study_match_suggestions", indexes = {
        @Index(name = "idx_match_course", columnList = "course_id"),
        @Index(name = "idx_match_requester", columnList = "requester_id"),
        @Index(name = "idx_match_suggested", columnList = "suggested_student_id"),
        @Index(name = "idx_match_status", columnList = "status")
})
public class StudyMatchSuggestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Cours course;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "suggested_student_id", nullable = false)
    private User suggestedStudent;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "mode", nullable = false, length = 40)
    private CollaborationMode mode;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "place_mode", nullable = false, length = 20)
    private CollaborationPlaceMode placeMode = CollaborationPlaceMode.REMOTE;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private CollaborationSuggestionStatus status = CollaborationSuggestionStatus.PENDING;

    @Min(0)
    @Max(100)
    @Column(name = "match_score", nullable = false)
    private double matchScore;

    @Min(0)
    @Max(100)
    @Column(name = "pedagogical_score", nullable = false)
    private double pedagogicalScore;

    @Min(0)
    @Max(100)
    @Column(name = "availability_score", nullable = false)
    private double availabilityScore;

    @Min(0)
    @Max(100)
    @Column(name = "logistic_score", nullable = false)
    private double logisticScore;

    @Min(0)
    @Max(100)
    @Column(name = "balance_score", nullable = false)
    private double balanceScore;

    @Size(max = 255)
    @Column(name = "common_slot_label")
    private String commonSlotLabel;

    @Enumerated(EnumType.STRING)
    @Column(name = "proposed_day_of_week", length = 20)
    private DayOfWeek proposedDayOfWeek;

    @Column(name = "proposed_start_time")
    private LocalTime proposedStartTime;

    @Column(name = "proposed_duration_minutes", nullable = false)
    private int proposedDurationMinutes = 60;

    @Size(max = 255)
    @Column(name = "proposed_location")
    private String proposedLocation;

    @Size(max = 1000)
    @Column(name = "reason", length = 1000)
    private String reason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "responded_at")
    private Instant respondedAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (status == null) {
            status = CollaborationSuggestionStatus.PENDING;
        }
        if (placeMode == null) {
            placeMode = CollaborationPlaceMode.REMOTE;
        }
    }
}
