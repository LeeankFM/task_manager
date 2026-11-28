package com.practice.support;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/** Reloj fijo: los tests de fechas ("vencida", "mañana") no dependen del día en que se ejecutan. */
public final class Fixtures {

    public static final LocalDate TODAY = LocalDate.of(2026, 11, 28);
    public static final Clock CLOCK = Clock.fixed(
            TODAY.atStartOfDay(ZoneId.of("America/Bogota")).toInstant(), ZoneId.of("America/Bogota"));

    private Fixtures() {
    }
}
