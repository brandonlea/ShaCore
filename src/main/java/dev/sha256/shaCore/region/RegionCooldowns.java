package dev.sha256.shaCore.region;

import dev.sha256.shaCore.player.PlayerData;
import dev.sha256.shaCore.player.PlayerDataManager;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

class RegionCooldowns {

    private static final String ROOT = "region-cooldowns";

    private final PlayerDataManager playerData;

    RegionCooldowns(PlayerDataManager playerData) {
        this.playerData = playerData;
    }

    boolean tryStart(Player player, Region region, RegionTrigger trigger, long seconds) {
        if (seconds <= 0) {
            return true;
        }
        PlayerData data = playerData.get(player);
        return data != null && tryStart(data.section(ROOT), region.name() + "." + trigger.key(),
                seconds, System.currentTimeMillis());
    }

    static boolean tryStart(ConfigurationSection section, String key, long seconds, long now) {
        long started = section.getLong(key, 0);
        if (started > 0 && started <= now && now - started < seconds * 1000) {
            return false;
        }
        section.set(key, now);
        return true;
    }
}
