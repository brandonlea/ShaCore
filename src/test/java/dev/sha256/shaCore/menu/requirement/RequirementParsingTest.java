package dev.sha256.shaCore.menu.requirement;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequirementParsingTest {

    @Test
    void labelsAreOptional() {
        assertEquals(new RequirementLine("has-money", "100", null), RequirementLine.parse("Has-Money: 100"));
        assertEquals(new RequirementLine("has-permission", "rank.vip", "&6VIP rank"),
                RequirementLine.parse("has-permission:rank.vip | &6VIP rank"));
    }

    @Test
    void comparesNumbers() {
        assertTrue(Comparison.test("10 >= 10"));
        assertTrue(Comparison.test("9<10"));
        assertTrue(Comparison.test("1,500 > 1000"));
        assertFalse(Comparison.test("9 >= 10"));
        assertFalse(Comparison.test("10 != 10.0"));
    }

    @Test
    void comparesText() {
        assertTrue(Comparison.test("VIP = vip"));
        assertTrue(Comparison.test("default != vip"));
        assertFalse(Comparison.test("%mine_level% >= 10"));
        assertFalse(Comparison.isValid("ten"));
    }

    @Test
    void readsItems() {
        assertEquals(new ItemAmount(Material.DIAMOND, 2), ItemAmount.parse("DIAMOND 2"));
        assertEquals(new ItemAmount(Material.IRON_INGOT, 1), ItemAmount.parse("iron_ingot"));
        assertEquals("iron ingot", ItemAmount.parse("iron_ingot").itemName());
        assertNull(ItemAmount.parse("DIAMOND 0"));
        assertNull(ItemAmount.parse("NOT_AN_ITEM 2"));
    }
}
