package com.practice.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.practice.domain.exception.InvalidTaskException;

class PriorityTest {

    @ParameterizedTest
    @CsvSource({"alta,HIGH", "HIGH,HIGH", "a,HIGH", "h,HIGH", "media,MEDIUM", "m,MEDIUM", "Baja,LOW", "low,LOW"})
    void parsesSpanishAndEnglishNames(String text, Priority expected) {
        assertEquals(expected, Priority.parse(text));
    }

    @Test
    void rejectsUnknownOrMissingPriority() {
        assertThrows(InvalidTaskException.class, () -> Priority.parse("urgente"));
        assertThrows(InvalidTaskException.class, () -> Priority.parse(" "));
        assertThrows(InvalidTaskException.class, () -> Priority.parse(null));
    }
}
