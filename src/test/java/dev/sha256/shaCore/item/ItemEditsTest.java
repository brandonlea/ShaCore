package dev.sha256.shaCore.item;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ItemEditsTest {

    @Test
    void prettyNameCapitalisesEachWord() {
        assertEquals("Sharpness", ItemEdits.prettyName("sharpness"));
        assertEquals("Fire Aspect", ItemEdits.prettyName("fire_aspect"));
        assertEquals("Curse Of Vanishing", ItemEdits.prettyName("CURSE_OF__VANISHING"));
    }
}
