package dev.sha256.shaCore.util;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CooldownsTest {

    private final AtomicLong now = new AtomicLong(1_000);
    private final Cooldowns<String> cooldowns = new Cooldowns<>(now::get);

    @Test
    void activeUntilTheDurationPasses() {
        cooldowns.start("steve", Duration.ofSeconds(5));
        assertTrue(cooldowns.isActive("steve"));

        now.addAndGet(4_999);
        assertTrue(cooldowns.isActive("steve"));

        now.addAndGet(1);
        assertFalse(cooldowns.isActive("steve"));
    }

    @Test
    void remainingSecondsRoundsUp() {
        cooldowns.start("steve", Duration.ofSeconds(5));
        assertEquals(5, cooldowns.remainingSeconds("steve"));

        now.addAndGet(4_001);
        assertEquals(1, cooldowns.remainingSeconds("steve"));
        assertEquals(0, cooldowns.remainingSeconds("alex"));
    }

    @Test
    void tryStartOnlyStartsWhenNotActive() {
        assertTrue(cooldowns.tryStart("steve", Duration.ofSeconds(2)));
        assertFalse(cooldowns.tryStart("steve", Duration.ofSeconds(2)));

        now.addAndGet(2_000);
        assertTrue(cooldowns.tryStart("steve", Duration.ofSeconds(2)));
    }

    @Test
    void zeroDurationAndClearRemoveTheCooldown() {
        cooldowns.start("steve", Duration.ZERO);
        assertFalse(cooldowns.isActive("steve"));

        cooldowns.start("alex", Duration.ofMinutes(1));
        cooldowns.clear("alex");
        assertFalse(cooldowns.isActive("alex"));
    }
}
