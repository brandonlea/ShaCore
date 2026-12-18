package dev.sha256.shaCore.menu;

import org.bukkit.event.inventory.InventoryType;

import java.util.Locale;

public enum GuiType {

    CHEST(InventoryType.CHEST),
    ENDER_CHEST(InventoryType.ENDER_CHEST),
    BARREL(InventoryType.BARREL),
    SHULKER_BOX(InventoryType.SHULKER_BOX),
    HOPPER(InventoryType.HOPPER),
    DISPENSER(InventoryType.DISPENSER),
    DROPPER(InventoryType.DROPPER),
    FURNACE(InventoryType.FURNACE),
    BLAST_FURNACE(InventoryType.BLAST_FURNACE),
    SMOKER(InventoryType.SMOKER),
    BREWING(InventoryType.BREWING),
    ANVIL(InventoryType.ANVIL);

    private final InventoryType inventoryType;

    GuiType(InventoryType inventoryType) {
        this.inventoryType = inventoryType;
    }

    public InventoryType getInventoryType() {
        return inventoryType;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static GuiType from(String name) {
        if (name == null) {
            return CHEST;
        }
        try {
            return valueOf(name.trim().toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_'));
        } catch (IllegalArgumentException e) {
            return CHEST;
        }
    }
}
