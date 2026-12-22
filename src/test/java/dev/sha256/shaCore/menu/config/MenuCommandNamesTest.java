package dev.sha256.shaCore.menu.config;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuCommandNamesTest {

    @Test
    void normalizesCaseSlashAndSpaces() {
        assertEquals("shop", MenuCommandNames.normalize("shop"));
        assertEquals("shop", MenuCommandNames.normalize(" /Shop "));
        assertEquals("my_shop-2", MenuCommandNames.normalize("My_Shop-2"));
    }

    @Test
    void rejectsInvalidNames() {
        assertNull(MenuCommandNames.normalize(null));
        assertNull(MenuCommandNames.normalize(""));
        assertNull(MenuCommandNames.normalize("/"));
        assertNull(MenuCommandNames.normalize("my shop"));
        assertNull(MenuCommandNames.normalize("shacore:shop"));
        assertNull(MenuCommandNames.normalize("a".repeat(33)));
    }

    @Test
    void noneAndBlankMeanNoCommand() {
        assertTrue(MenuCommandNames.isNone(null));
        assertTrue(MenuCommandNames.isNone(" "));
        assertTrue(MenuCommandNames.isNone("NONE"));
        assertFalse(MenuCommandNames.isNone("shop"));
    }

    @Test
    void aliasesAreNormalizedDedupedAndSkipTheCommand() {
        assertEquals(List.of("store", "market"),
                MenuCommandNames.aliases("shop", List.of("Store", "/store", "shop", "market", "bad alias")));
    }

    @Test
    void listsInvalidAliases() {
        assertEquals(List.of("bad alias", "x:y"), MenuCommandNames.invalid(List.of("store", "bad alias", "x:y")));
    }

    @Test
    void permissionIsTrimmedAndNoneMeansEveryone() {
        assertEquals("server.shop", MenuCommandNames.permission(" server.shop "));
        assertNull(MenuCommandNames.permission(null));
        assertNull(MenuCommandNames.permission(""));
        assertNull(MenuCommandNames.permission("none"));
    }
}
