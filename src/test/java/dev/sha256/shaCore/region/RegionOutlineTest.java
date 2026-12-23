package dev.sha256.shaCore.region;

import org.bukkit.util.Vector;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegionOutlineTest {

    @Test
    void goesRoundTheOutsideOfTheBlocks() {
        Region block = new Region("one", "world", 0, 0, 0, 0, 0, 0);
        List<Vector> points = RegionOutline.points(block, new Vector(0.5, 0, 0.5));

        assertTrue(points.contains(new Vector(0, 0, 0)));
        assertTrue(points.contains(new Vector(1, 1, 1)));
        for (Vector point : points) {
            long onSide = List.of(point.getX(), point.getY(), point.getZ()).stream()
                    .filter(value -> value == 0 || value == 1).count();
            assertTrue(onSide >= 2, point + " is not on an edge");
        }
    }

    @Test
    void tallRegionsHaveALineAtThePlayersHeight() {
        Region tall = new Region("claim", "world", 0, -64, 0, 99, 319, 99);
        List<Vector> points = RegionOutline.points(tall, new Vector(50, 70, 3));

        assertTrue(points.contains(new Vector(50, 71, 0)));
    }

    @Test
    void onlyDrawsNearThePlayer() {
        Region huge = new Region("huge", "world", -5000, 0, -5000, 5000, 100, 5000);
        Vector viewer = new Vector(5001, 50, 0);
        List<Vector> points = RegionOutline.points(huge, viewer);

        assertFalse(points.isEmpty());
        assertTrue(points.size() < 200, points.size() + " points");
        points.forEach(point -> assertTrue(point.distance(viewer) <= RegionOutline.RANGE));
    }

    @Test
    void drawsNothingFromFarAway() {
        Region region = new Region("far", "world", 0, 0, 0, 10, 10, 10);
        assertEquals(List.of(), RegionOutline.points(region, new Vector(500, 5, 500)));
    }
}
