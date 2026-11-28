package com.practice.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.practice.domain.exception.InvalidTaskException;

class DateParserTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);

    @ParameterizedTest
    @CsvSource({
        "hoy,2026-11-28", "today,2026-11-28", "mañana,2026-11-29", "manana,2026-11-29",
        "+3,2026-12-01", "+0,2026-11-28", "2027-01-15,2027-01-15", "5/1/2027,2027-01-05", "05/01/2027,2027-01-05"
    })
    void understandsHumanDates(String text, LocalDate expected) {
        assertEquals(expected, DateParser.parse(text, TODAY));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ayer-ish", "+x", "2026-13-01", "31/02/2026"})
    void rejectsInvalidDates(String text) {
        assertThrows(InvalidTaskException.class, () -> DateParser.parse(text, TODAY));
    }
}
