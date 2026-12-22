package dev.sha256.shaCore.menu.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuActionEventTest {

    @Test
    void listenersCanChangeTheValue() {
        MenuActionEvent event = new MenuActionEvent(null, "shop", "pay", "100");
        event.setValue("80");
        assertEquals("80", event.getValue());
        assertEquals("pay", event.getAction());
        assertEquals("shop", event.getMenuName());
    }

    @Test
    void startsNotCancelled() {
        MenuActionEvent event = new MenuActionEvent(null, null, "close", "");
        assertFalse(event.isCancelled());
        event.setCancelled(true);
        assertTrue(event.isCancelled());
    }

    @Test
    void eachEventHasItsOwnHandlers() {
        assertNotSame(MenuOpenEvent.getHandlerList(), MenuCloseEvent.getHandlerList());
        assertNotSame(MenuClickEvent.getHandlerList(), MenuActionEvent.getHandlerList());
    }
}
