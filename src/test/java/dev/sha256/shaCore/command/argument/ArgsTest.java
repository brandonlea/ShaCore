package dev.sha256.shaCore.command.argument;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArgsTest {

    private enum Colour { RED, DARK_BLUE }

    @Test
    void parsesIntegersInRange() throws ArgumentException {
        assertEquals(5, Args.integer(1, 6).parse(null, "5"));
        assertEquals(-20, Args.integer().parse(null, "-20"));
    }

    @Test
    void rejectsBadIntegers() {
        assertKey("invalid-number", () -> Args.integer().parse(null, "abc"));
        assertKey("invalid-number", () -> Args.integer().parse(null, "1.5"));
        assertKey("number-too-small", () -> Args.integer(1, 6).parse(null, "0"));
        ArgumentException tooLarge = assertKey("number-too-large", () -> Args.integer(1, 6).parse(null, "7"));
        assertArrayEquals(new Object[]{"max", 6}, tooLarge.getReplacements());
    }

    @Test
    void parsesDecimals() throws ArgumentException {
        assertEquals(2.5, Args.decimal().parse(null, "2.5"));
        assertKey("invalid-number", () -> Args.decimal().parse(null, "NaN"));
        assertKey("invalid-number", () -> Args.decimal().parse(null, "Infinity"));
        assertKey("number-too-large", () -> Args.decimal(0, 1).parse(null, "1.01"));
    }

    @Test
    void parsesBooleans() throws ArgumentException {
        assertTrue(Args.bool().parse(null, "TRUE"));
        assertFalse(Args.bool().parse(null, "false"));
        assertKey("invalid-boolean", () -> Args.bool().parse(null, "yes"));
        assertEquals(List.of("true", "false"), Args.bool().suggest(null));
    }

    @Test
    void choiceIgnoresCaseAndReturnsTheOption() throws ArgumentException {
        ArgumentType<String> type = Args.choice("Spawn", "Shop");
        assertEquals("Shop", type.parse(null, "shop"));
        assertKey("invalid-choice", () -> type.parse(null, "warp"));
    }

    @Test
    void enumParsesAndSuggestsLowercase() throws ArgumentException {
        ArgumentType<Colour> type = Args.enumOf(Colour.class);
        assertEquals(Colour.DARK_BLUE, type.parse(null, "dark_blue"));
        assertEquals(List.of("red", "dark_blue"), type.suggest(null));
        assertKey("invalid-choice", () -> type.parse(null, "green"));
    }

    @Test
    void onlyTextIsGreedy() {
        assertTrue(Args.text().greedy());
        assertFalse(Args.word().greedy());
    }

    private static ArgumentException assertKey(String key, Parse parse) {
        ArgumentException error = assertThrows(ArgumentException.class, parse::run);
        assertEquals(key, error.getKey());
        return error;
    }

    @FunctionalInterface
    private interface Parse {
        void run() throws ArgumentException;
    }
}
