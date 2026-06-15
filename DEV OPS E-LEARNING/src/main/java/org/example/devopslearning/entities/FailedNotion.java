package org.example.devopslearning.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "failed_notions", indexes = {
        @Index(name = "idx_fn_tentative", columnList = "tentative_id"),
        @Index(name = "idx_fn_student_notion", columnList = "student_id, notion")
})
public class FailedNotion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "tentative_id", nullable = false)
    private QcmTentative tentative;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id")
    private Chapter chapter;

    @NotNull
    @Size(max = 255)
    @Column(name = "notion", nullable = false)
    private String notion;

    @Column(name = "failed_at", nullable = false)
    private Instant failedAt;

    @Column(name = "revised")
    private Boolean revised = false;

    @Column(name = "revised_at")
    private Instant revisedAt;

    @PrePersist
    protected void onCreate() {
        if (failedAt == null) failedAt = Instant.now();
        if (revised == null) revised = false;
    }
}
