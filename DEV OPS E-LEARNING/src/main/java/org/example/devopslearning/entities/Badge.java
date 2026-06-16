package org.example.devopslearning.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "badges")
@Data
@NoArgsConstructor
public class Badge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String label;

    @Column(columnDefinition = "TEXT")
    private String description;

    /** Icône Bootstrap Icons (ex: "bi-award-fill") */
    @Column(name = "icon_url", length = 255)
    private String iconUrl;

    /** Couleur Bootstrap (ex: "warning", "success", "primary") */
    @Column(length = 30)
    private String color;
}