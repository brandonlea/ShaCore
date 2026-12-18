package dev.sha256.shaCore.menu.config;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClickActionsTest {

    @Test
    void splitsOnSemicolonsAndTrims() {
        assertEquals(List.of("close", "command:gamemode creative", "message:&aCreative Mode&r"),
                ClickActions.split("close; command:gamemode creative;  message:&aCreative Mode&r ;"));
    }

    @Test
    void noneAndBlankMeanNoActions() {
        assertTrue(ClickActions.split("none").isEmpty());
        assertTrue(ClickActions.split("  ").isEmpty());
        assertTrue(ClickActions.split(null).isEmpty());
        assertTrue(ClickActions.parse("NONE").isEmpty());
    }

    @Test
    void keepsColonsInsideTheValue() {
        assertEquals(List.of("message:&aTime: 12:00"), ClickActions.split("message:&aTime: 12:00"));
    }

    @Test
    void parsesClickTypeTags() {
        ClickActions actions = ClickActions.parse("close; [left] command:buy 1; [shift-left] command:buy 64; [RIGHT] open:info");

        assertEquals(List.of("close"), actions.get(ClickKind.ANY));
        assertEquals(List.of("command:buy 1"), actions.get(ClickKind.LEFT));
        assertEquals(List.of("command:buy 64"), actions.get(ClickKind.SHIFT_LEFT));
        assertEquals(List.of("open:info"), actions.get(ClickKind.RIGHT));
    }

    @Test
    void fallsBackToAnyWhenClickTypeHasNoActions() {
        ClickActions actions = ClickActions.parse("close; [left] command:buy 1");

        assertEquals(List.of("command:buy 1"), actions.forClick(ClickKind.LEFT));
        assertEquals(List.of("close"), actions.forClick(ClickKind.RIGHT));
        assertEquals(List.of("close"), actions.forClick(ClickKind.SHIFT_RIGHT));
    }

    @Test
    void rejectsUnknownClickTypes() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> ClickActions.parse("[middle] close"));
        assertEquals("middle", error.getMessage());
        assertThrows(IllegalArgumentException.class, () -> ClickActions.parse("[left close"));
    }

    @Test
    void formatRoundTrips() {
        String text = "close; [left] command:buy 1; [shift-right] message:&cNo";
        ClickActions actions = ClickActions.parse(text);

        assertEquals(text, actions.format());
        assertEquals(actions.asMap(), ClickActions.parse(actions.format()).asMap());
        assertEquals("none", ClickActions.empty().format());
    }
}
