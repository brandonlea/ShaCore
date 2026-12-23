package dev.sha256.shaCore.menu.action;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ActionParsingTest {

    @Test
    void readsSounds() {
        assertEquals(new SoundEffect("entity.player.levelup", 1, 1), SoundEffect.parse("entity.player.levelup"));
        assertEquals(new SoundEffect("minecraft:block.bell.use", 0.5f, 2), SoundEffect.parse("minecraft:block.bell.use 0.5 2"));
        assertNull(SoundEffect.parse("block.bell.use loud"));
        assertNull(SoundEffect.parse(""));
    }

    @Test
    void readsSellOffers() {
        SellOffer all = SellOffer.parse("DIAMOND 10");
        assertEquals(200, all.amount(200));
        assertEquals(2000, all.total(200));
        assertEquals(64, SellOffer.parse("DIAMOND 10 64").amount(200));
        assertEquals(5, SellOffer.parse("DIAMOND 10 64").amount(5));
    }

    @Test
    void rejectsBadSellOffers() {
        assertNull(SellOffer.parse("DIAMOND"));
        assertNull(SellOffer.parse("DIAMOND -5"));
        assertNull(SellOffer.parse("DIAMOND NaN"));
        assertNull(SellOffer.parse("NOT_AN_ITEM 5"));
    }
}
