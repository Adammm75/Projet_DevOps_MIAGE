package org.example.devopslearning.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.devopslearning.enums.CollaborationPlaceMode;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "collaboration_profiles", uniqueConstraints = {
        @UniqueConstraint(name = "uk_collaboration_profile_student", columnNames = "student_id")
})
public class CollaborationProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "matching_enabled", nullable = false)
    private boolean matchingEnabled = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_place_mode", nullable = false, length = 20)
    private CollaborationPlaceMode preferredPlaceMode = CollaborationPlaceMode.BOTH;

    @Min(2)
    @Max(5)
    @Column(name = "preferred_group_size", nullable = false)
    private int preferredGroupSize = 2;

    @Min(0)
    @Max(180)
    @Column(name = "max_travel_minutes", nullable = false)
    private int maxTravelMinutes = 30;

    @Min(0)
    @Max(10)
    @Column(name = "max_weekly_tutoring", nullable = false)
    private int maxWeeklyTutoring = 3;

    @Size(max = 500)
    @Column(name = "learning_goal", length = 500)
    private String learningGoal;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    public void touch() {
        updatedAt = Instant.now();
    }
}
