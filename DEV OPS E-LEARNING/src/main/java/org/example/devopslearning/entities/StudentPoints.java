package org.example.devopslearning.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "student_points",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "course_id"}))
@Data
@NoArgsConstructor
public class StudentPoints {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Cours course;

    @Column(name = "total_points", nullable = false)
    private int totalPoints = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "academic_level", nullable = false)
    private AcademicLevel academicLevel = AcademicLevel.DECOUVERTE;

    @Column(name = "updated_at")
    private Instant updatedAt;

    public enum AcademicLevel {
        DECOUVERTE("Découverte", "secondary", "bi-seedling",   0),
        COMPREHENSION("Compréhension", "primary",  "bi-lightbulb-fill", 100),
        MAITRISE("Maîtrise",      "warning",  "bi-trophy-fill",   250);

        private final String label;
        private final String color;
        private final String icon;
        private final int minPoints;

        AcademicLevel(String label, String color, String icon, int minPoints) {
            this.label     = label;
            this.color     = color;
            this.icon      = icon;
            this.minPoints = minPoints;
        }
        public String getLabel()     { return label; }
        public String getColor()     { return color; }
        public String getIcon()      { return icon; }
        public int    getMinPoints() { return minPoints; }

        public static AcademicLevel fromPoints(int points) {
            if (points >= MAITRISE.minPoints)      return MAITRISE;
            if (points >= COMPREHENSION.minPoints) return COMPREHENSION;
            return DECOUVERTE;
        }
    }
}