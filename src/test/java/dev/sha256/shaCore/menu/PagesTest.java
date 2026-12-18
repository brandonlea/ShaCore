package dev.sha256.shaCore.menu;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PagesTest {

    private final List<Integer> entries = IntStream.range(0, 100).boxed().toList();

    @Test
    void countsPages() {
        assertEquals(1, Pages.count(0, 45));
        assertEquals(1, Pages.count(45, 45));
        assertEquals(2, Pages.count(46, 45));
        assertEquals(3, Pages.count(100, 45));
    }

    @Test
    void clampsPages() {
        assertEquals(0, Pages.clamp(-3, 3));
        assertEquals(2, Pages.clamp(9, 3));
        assertEquals(0, Pages.clamp(5, 1));
    }

    @Test
    void slicesEachPage() {
        assertEquals(IntStream.range(0, 45).boxed().toList(), Pages.slice(entries, 0, 45));
        assertEquals(IntStream.range(90, 100).boxed().toList(), Pages.slice(entries, 2, 45));
        assertTrue(Pages.slice(entries, 5, 45).isEmpty());
    }
}
