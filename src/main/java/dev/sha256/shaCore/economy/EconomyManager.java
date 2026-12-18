package dev.sha256.shaCore.economy;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.util.logging.Logger;

public class EconomyManager implements EconomyService {

    private final Logger logger;
    private EconomyService delegate = new NoEconomy();

    public EconomyManager(Logger logger) {
        this.logger = logger;
    }

    public void hook() {
        if (!Bukkit.getPluginManager().isPluginEnabled("Vault")) {
            logger.info("Vault not found, economy features are off");
            delegate = new NoEconomy();
            return;
        }
        EconomyService found = VaultHook.find(logger);
        delegate = found == null ? new NoEconomy() : found;
    }

    @Override
    public boolean isEnabled() {
        return delegate.isEnabled();
    }

    @Override
    public double getBalance(OfflinePlayer player) {
        return delegate.getBalance(player);
    }

    @Override
    public boolean has(OfflinePlayer player, double amount) {
        return delegate.has(player, amount);
    }

    @Override
    public boolean withdraw(OfflinePlayer player, double amount) {
        return amount >= 0 && delegate.withdraw(player, amount);
    }

    @Override
    public boolean deposit(OfflinePlayer player, double amount) {
        return amount >= 0 && delegate.deposit(player, amount);
    }

    @Override
    public String format(double amount) {
        return delegate.format(amount);
    }
}
