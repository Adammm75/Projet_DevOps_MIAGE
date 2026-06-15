package org.example.devopslearning.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.devopslearning.enums.ChapterProgressStatus;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "chapter_progress",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "chapter_id"}),
        indexes = {
                @Index(name = "idx_cp_student", columnList = "student_id"),
                @Index(name = "idx_cp_chapter", columnList = "chapter_id")
        })
public class ChapterProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "chapter_id", nullable = false)
    private Chapter chapter;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ChapterProgressStatus status = ChapterProgressStatus.NOT_STARTED;

    @Column(name = "first_access_date")
    private Instant firstAccessDate;

    @Column(name = "last_access_date")
    private Instant lastAccessDate;

    @Column(name = "total_time_spent_minutes")
    private Integer totalTimeSpentMinutes = 0;

    // 0.0 = aucune maîtrise, 1.0 = parfaitement maîtrisé
    // Calculé depuis les scores quiz sur ce chapitre
    @Column(name = "mastery_level")
    private Double masteryLevel = 0.0;

    // SM-2 spaced repetition state
    @Column(name = "sm2_repetitions", nullable = false)
    private int sm2Repetitions = 0;

    @Column(name = "sm2_interval_days", nullable = false)
    private int sm2Interval = 1;

    @Column(name = "sm2_easiness_factor", nullable = false)
    private double sm2EasinessFactor = 2.5;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}
