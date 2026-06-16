package org.example.devopslearning.enums;

public enum CollaborationMode {
    PEER_REVISION("Révision entre pairs"),
    PEER_TUTORING("Tutorat pair-à-pair"),
    TARGETED_GROUP("Groupe ciblé"),
    FLASH_SESSION("Session flash"),
    REMOTE_SESSION("Session distante");

    private final String label;

    CollaborationMode(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
