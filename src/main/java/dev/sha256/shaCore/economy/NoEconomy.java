package dev.sha256.shaCore.economy;

import org.bukkit.OfflinePlayer;

final class NoEconomy implements EconomyService {

    @Override
    public boolean isEnabled() {
        return false;
    }

    @Override
    public double getBalance(OfflinePlayer player) {
        return 0;
    }

    @Override
    public boolean has(OfflinePlayer player, double amount) {
        return false;
    }

    @Override
    public boolean withdraw(OfflinePlayer player, double amount) {
        return false;
    }

    @Override
    public boolean deposit(OfflinePlayer player, double amount) {
        return false;
    }

    @Override
    public String format(double amount) {
        return String.format("%.2f", amount);
    }
}
