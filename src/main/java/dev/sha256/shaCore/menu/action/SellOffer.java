package dev.sha256.shaCore.menu.action;

import dev.sha256.shaCore.menu.requirement.ItemAmount;

public record SellOffer(String material, double price, int limit) {

    public static SellOffer parse(String text) {
        String[] parts = text.trim().split("\\s+");
        if (parts.length < 2 || parts.length > 3 || ItemAmount.parse(parts[0]) == null) {
            return null;
        }
        try {
            double price = Double.parseDouble(parts[1]);
            int limit = parts.length > 2 ? Integer.parseInt(parts[2]) : Integer.MAX_VALUE;
            return price > 0 && Double.isFinite(price) && limit > 0 ? new SellOffer(parts[0], price, limit) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public int amount(int carried) {
        return Math.min(carried, limit);
    }

    public double total(int amount) {
        return amount * price;
    }
}
