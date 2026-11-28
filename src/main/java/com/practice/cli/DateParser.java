package com.practice.cli;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

import com.practice.domain.exception.InvalidTaskException;

/** Fechas como las escribiría una persona: "hoy", "mañana", "+3", "2026-12-01" o "01/12/2026". */
final class DateParser {

    // STRICT: "31/02/2026" es un error, no el 28 de febrero (el modo por defecto lo ajustaría en silencio).
    private static final DateTimeFormatter SLASHED = DateTimeFormatter.ofPattern("d/M/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private DateParser() {
    }

    static LocalDate parse(String text, LocalDate today) {
        String value = text.strip().toLowerCase(Locale.ROOT);
        switch (value) {
            case "hoy", "today" -> {
                return today;
            }
            case "mañana", "manana", "tomorrow" -> {
                return today.plusDays(1);
            }
            default -> {
                // sigue abajo
            }
        }
        try {
            if (value.startsWith("+")) {
                return today.plusDays(Long.parseLong(value.substring(1)));
            }
            if (value.contains("/")) {
                return LocalDate.parse(value, SLASHED);
            }
            return LocalDate.parse(value);
        } catch (DateTimeParseException | NumberFormatException e) {
            throw new InvalidTaskException("Fecha no válida: '" + text + "' (usa hoy, mañana, +3, 2026-12-01 o 01/12/2026)");
        }
    }
}
