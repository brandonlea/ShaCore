package dev.sha256.shaCore.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DurationsTest {

    @Test
    void readsTimes() {
        assertEquals(30, Durations.parseSeconds("30"));
        assertEquals(300, Durations.parseSeconds("5m"));
        assertEquals(129600, Durations.parseSeconds("1d 12h"));
        assertEquals(0, Durations.parseSeconds("none"));
    }

    @Test
    void rejectsAnythingElse() {
        assertEquals(-1, Durations.parseSeconds("soon"));
        assertEquals(-1, Durations.parseSeconds("-5m"));
        assertEquals(-1, Durations.parseSeconds(""));
    }

    @Test
    void writesTimes() {
        assertEquals("1d 12h", Durations.format(129600));
        assertEquals("5m 1s", Durations.format(301));
        assertEquals("none", Durations.format(0));
    }
}
