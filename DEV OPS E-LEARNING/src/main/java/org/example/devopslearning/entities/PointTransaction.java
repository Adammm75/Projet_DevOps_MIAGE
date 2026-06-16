package org.example.devopslearning.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "point_transactions")
@Data
@NoArgsConstructor
public class PointTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Cours course;

    @Column(nullable = false)
    private int points;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PointReason reason;

    /** ID de l'entité source (soumission, tentative QCM, séance...) */
    @Column(name = "reference_id")
    private Long referenceId;

    @Column(name = "earned_at", nullable = false)
    private Instant earnedAt;

    public enum PointReason {
        ATTENDANCE(10,   "bi-person-check-fill", "Présence en séance"),
        ASSIGNMENT_SUBMITTED(15, "bi-file-earmark-check-fill", "Devoir rendu"),
        ASSIGNMENT_GRADED(20,   "bi-patch-check-fill", "Devoir noté"),
        QCM_SUCCESS(25,         "bi-check-circle-fill", "QCM réussi"),
        RESOURCE_CONSULTED(5,   "bi-book-fill", "Ressource consultée");

        private final int defaultPoints;
        private final String icon;
        private final String label;

        PointReason(int defaultPoints, String icon, String label) {
            this.defaultPoints = defaultPoints;
            this.icon          = icon;
            this.label         = label;
        }
        public int    getDefaultPoints() { return defaultPoints; }
        public String getIcon()          { return icon; }
        public String getLabel()         { return label; }
    }
}