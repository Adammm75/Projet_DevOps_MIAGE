package org.example.devopslearning.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.devopslearning.enums.RevisionType;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "revision_history", indexes = {
        @Index(name = "idx_rh_student_chapter", columnList = "student_id, chapter_id"),
        @Index(name = "idx_rh_revision_date", columnList = "revision_date")
})
public class RevisionHistory {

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
    @Column(name = "revision_date", nullable = false)
    private Instant revisionDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private RevisionType type;

    // Performance lors de cette révision (0.0 à 1.0)
    @Column(name = "score_obtained")
    private Double scoreObtained;

    // Nombre de jours depuis la révision précédente (pour spaced repetition)
    @Column(name = "interval_jours_depuis_precedente")
    private Integer intervalJoursDepuisPrecedente;

    @PrePersist
    protected void onCreate() {
        if (revisionDate == null) revisionDate = Instant.now();
    }
}
