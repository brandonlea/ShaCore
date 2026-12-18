package dev.sha256.shaCore.economy;

import org.bukkit.OfflinePlayer;

public interface EconomyService {

    boolean isEnabled();

    double getBalance(OfflinePlayer player);

    boolean has(OfflinePlayer player, double amount);

    boolean withdraw(OfflinePlayer player, double amount);

    boolean deposit(OfflinePlayer player, double amount);

    String format(double amount);
}
