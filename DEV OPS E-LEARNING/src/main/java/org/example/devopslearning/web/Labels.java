package org.example.devopslearning.web;

import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Map;

/**
 * Libellés français pour les valeurs techniques (énumérations, jours) affichées dans les vues.
 * Utilisation dans Thymeleaf : ${@labels.of(valeur)} ou ${@labels.day(jour)}.
 */
@Component("labels")
public class Labels {

    private static final Locale FR = Locale.FRANCE;

    private static final Map<String, String> VALUES = Map.ofEntries(
            // Formats de collaboration
            Map.entry("REMOTE", "À distance"),
            Map.entry("CAMPUS", "Sur le campus"),
            Map.entry("BOTH", "Indifférent"),
            // Sessions de travail
            Map.entry("PLANNED", "Planifiée"),
            Map.entry("DONE", "Terminée"),
            // Suggestions
            Map.entry("PENDING", "En attente"),
            Map.entry("ACCEPTED", "Acceptée"),
            Map.entry("REJECTED", "Refusée"),
            Map.entry("EXPIRED", "Expirée"),
            Map.entry("CANCELLED", "Annulée")
    );

    public String of(Object value) {
        if (value == null) {
            return "—";
        }
        String key = value instanceof Enum<?> e ? e.name() : value.toString();
        return VALUES.getOrDefault(key, key);
    }

    public String day(Object value) {
        if (value instanceof DayOfWeek d) {
            String name = d.getDisplayName(TextStyle.FULL, FR);
            return Character.toUpperCase(name.charAt(0)) + name.substring(1);
        }
        return value == null ? "—" : value.toString();
    }

    /** Couleur de badge Bootstrap associée à un statut. */
    public String tone(Object value) {
        if (value == null) {
            return "secondary";
        }
        String key = value instanceof Enum<?> e ? e.name() : value.toString();
        return switch (key) {
            case "ACCEPTED", "DONE" -> "success";
            case "PENDING", "PLANNED" -> "info";
            case "REJECTED", "CANCELLED", "EXPIRED" -> "secondary";
            default -> "secondary";
        };
    }
}
