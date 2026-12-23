package dev.sha256.shaCore.region;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegionTest {

    private final Region region = Region.between("spawn", "world", 10, 70, -5, 0, 60, 5);

    @Test
    void cornersCanBeInAnyOrder() {
        assertEquals(new Region("spawn", "world", 0, 60, -5, 10, 70, 5), region);
        assertEquals("11x11x11", region.size());
    }

    @Test
    void bothCornersAreInside() {
        assertTrue(region.contains(0, 60, -5));
        assertTrue(region.contains(10, 70, 5));
        assertFalse(region.contains(11, 70, 5));
        assertFalse(region.contains(0, 59, -5));
    }

    @Test
    void fullHeightKeepsTheArea() {
        Region full = region.withHeight(-64, 319);
        assertTrue(full.contains(5, -64, 0));
        assertTrue(full.contains(5, 319, 0));
        assertEquals("11x384x11", full.size());
    }
}
