package dev.sha256.shaCore.economy;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.logging.Logger;

final class VaultHook {

    private VaultHook() {
    }

    static EconomyService find(Logger logger) {
        RegisteredServiceProvider<Economy> provider = Bukkit.getServicesManager().getRegistration(Economy.class);
        if (provider == null) {
            logger.warning("Vault is installed but no economy plugin is registered with it, economy features are off");
            return null;
        }
        logger.info("Using " + provider.getPlugin().getName() + " for economy");
        return new VaultEconomy(provider.getProvider());
    }
}
