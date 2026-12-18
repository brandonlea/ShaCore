package dev.sha256.shaCore.player;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerPlaceholdersTest {

    private final long millis = LocalDate.of(2026, 12, 18).atTime(15, 30)
            .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();

    @Test
    void formatsWithThePattern() {
        assertEquals("18/12/2026", PlayerPlaceholders.format(millis, "dd/MM/yyyy"));
        assertEquals("2026-12-18 15:30", PlayerPlaceholders.format(millis, "yyyy-MM-dd HH:mm"));
    }

    @Test
    void fallsBackToIsoForABadPattern() {
        assertEquals("2026-12-18", PlayerPlaceholders.format(millis, "{{bad"));
    }
}
