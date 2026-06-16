package org.example.devopslearning.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.devopslearning.enums.CollaborationMode;
import org.example.devopslearning.enums.CollaborationPlaceMode;
import org.example.devopslearning.enums.CollaborationSessionStatus;
import org.example.devopslearning.enums.SessionType;

import java.time.Instant;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "study_sessions", indexes = {
        @Index(name = "idx_study_session_course", columnList = "course_id"),
        @Index(name = "idx_study_session_status", columnList = "status")
})
public class StudySession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "suggestion_id", unique = true)
    private StudyMatchSuggestion suggestion;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Cours course;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_a_id", nullable = false)
    private User studentA;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_b_id")
    private User studentB;

    @Column(name = "solo_revision", nullable = false)
    private boolean soloRevision = false;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "mode", nullable = false, length = 40)
    private CollaborationMode mode;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "place_mode", nullable = false, length = 20)
    private CollaborationPlaceMode placeMode;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private CollaborationSessionStatus status = CollaborationSessionStatus.PLANNED;

    @NotNull
    @Column(name = "scheduled_for", nullable = false)
    private LocalDateTime scheduledFor;

    @Min(15)
    @Column(name = "duration_minutes", nullable = false)
    private int durationMinutes = 60;

    @Size(max = 255)
    @Column(name = "location")
    private String location;

    @Size(max = 255)
    @Column(name = "meeting_link")
    private String meetingLink;

    @Size(max = 1000)
    @Column(name = "learning_objective", length = 1000)
    private String learningObjective;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 20)
    private SessionType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id")
    private Chapter chapter;

    @Column(name = "priority_score")
    private Double priorityScore;

    @Column(name = "missed")
    private Boolean missed = false;

    @Column(name = "replanification_count", columnDefinition = "INT DEFAULT 0")
    private Integer replanificationCount = 0;

    // ── Enrichissement AWRO via NewsAPI ──────────────────────────────────────

    @Size(max = 400)
    @Column(name = "news_article_title", length = 400)
    private String newsArticleTitle;

    @Size(max = 300)
    @Column(name = "news_article_url", length = 300)
    private String newsArticleUrl;

    @Size(max = 100)
    @Column(name = "news_article_source", length = 100)
    private String newsArticleSource;

    @Column(name = "news_relevance_score")
    private Double newsRelevanceScore;

    // ─────────────────────────────────────────────────────────────────────────

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
        if (status == null) {
            status = CollaborationSessionStatus.PLANNED;
        }
    }
}
