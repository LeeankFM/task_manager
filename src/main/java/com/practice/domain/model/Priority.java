package com.practice.domain.model;

import java.util.Locale;

import com.practice.domain.exception.InvalidTaskException;

/** Prioridad de una tarea. El orden de declaración es el orden de importancia. */
public enum Priority {
    HIGH("alta"),
    MEDIUM("media"),
    LOW("baja");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Acepta el nombre en español o en inglés: "alta", "high", "a", "h"... */
    public static Priority parse(String text) {
        if (text == null || text.isBlank()) {
            throw new InvalidTaskException("Indica una prioridad: alta, media o baja");
        }
        String value = text.strip().toLowerCase(Locale.ROOT);
        for (Priority p : values()) {
            if (value.equals(p.label) || value.equals(p.name().toLowerCase(Locale.ROOT))
                    || value.equals(p.label.substring(0, 1)) || value.equals(p.name().substring(0, 1).toLowerCase(Locale.ROOT))) {
                return p;
            }
        }
        throw new InvalidTaskException("Prioridad desconocida: '" + text + "' (usa alta, media o baja)");
    }
}
