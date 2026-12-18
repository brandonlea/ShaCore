package dev.sha256.shaCore.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VersionsTest {

    @Test
    void comparesEachNumber() {
        assertTrue(Versions.compare("1.2.0", "1.10.0") < 0);
        assertTrue(Versions.compare("2.0", "1.9.9") > 0);
        assertEquals(0, Versions.compare("1.0", "1.0.0"));
    }

    @Test
    void ignoresPrefixesAndSuffixes() {
        assertEquals(0, Versions.compare("v1.2.3", "1.2.3"));
        assertEquals(0, Versions.compare("1.2.3-SNAPSHOT", "1.2.3"));
        assertEquals(0, Versions.compare("1.2.3b", "1.2.3"));
    }

    @Test
    void checksMinimumVersions() {
        assertTrue(Versions.isAtLeast("1.0.0", "1.0.0"));
        assertTrue(Versions.isAtLeast("1.1.0", "1.0.5"));
        assertFalse(Versions.isAtLeast("1.0.0", "1.0.1"));
    }
}
