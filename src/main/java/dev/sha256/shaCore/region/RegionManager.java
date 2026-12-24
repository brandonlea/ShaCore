package dev.sha256.shaCore.region;

import dev.sha256.shaCore.config.ConfigManager;
import dev.sha256.shaCore.core.CoreConfig;
import dev.sha256.shaCore.menu.MenuRegistry;
import dev.sha256.shaCore.player.PlayerDataManager;
import dev.sha256.shaCore.region.event.RegionEnterEvent;
import dev.sha256.shaCore.region.event.RegionLeaveEvent;
import dev.sha256.shaCore.util.Placeholders;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class RegionManager {

    private static final long TICKS = 10;

    private final JavaPlugin plugin;
    private final CoreConfig config;
    private final MenuRegistry menus;
    private final RegionStorage storage;
    private final RegionSelections selections;
    private final RegionCooldowns cooldowns;
    private final RegionDisplay display;
    private final Map<UUID, Map<String, Region>> inside = new HashMap<>();

    public RegionManager(JavaPlugin plugin, ConfigManager configManager, CoreConfig config, MenuRegistry menus,
                         PlayerDataManager playerData) {
        this.plugin = plugin;
        this.config = config;
        this.menus = menus;
        this.storage = configManager.register(new RegionStorage(plugin));
        this.selections = new RegionSelections(plugin);
        this.cooldowns = new RegionCooldowns(playerData);
        this.display = new RegionDisplay(this::outlineColor, selections);
    }

    public void start() {
        refresh();
        Bukkit.getScheduler().runTaskTimer(plugin, this::tick, TICKS, TICKS);
    }

    private void tick() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.isInsideVehicle()) {
                update(player, player.getLocation());
            }
            display.draw(player);
        }
    }

    public Optional<Region> get(String name) {
        return Optional.ofNullable(storage.get(name));
    }

    public Collection<Region> getRegions() {
        return storage.all();
    }

    public List<String> getNames() {
        return storage.all().stream().map(Region::name).toList();
    }

    public List<Region> at(Location location) {
        return storage.all().stream().filter(region -> region.contains(location)).toList();
    }

    public void save(Region region) {
        get(region.name()).ifPresent(display::hide);
        storage.put(region);
        refresh();
    }

    public Optional<Region> redefine(Player player, String name, boolean full) {
        Region old = storage.get(name);
        Region region = old == null ? null : selections.get(player, old.name(), full).orElse(null);
        if (region == null) {
            return Optional.empty();
        }
        save(region);
        selections.clear(player);
        return Optional.of(region);
    }

    public boolean delete(String name) {
        Region region = storage.remove(name);
        if (region == null) {
            return false;
        }
        display.hide(region);
        refresh();
        return true;
    }

    public List<String> getActions(String name, RegionTrigger trigger) {
        return storage.actions(name, trigger);
    }

    public void setActions(String name, RegionTrigger trigger, List<String> actions) {
        storage.setActions(name, trigger, actions);
    }

    private void runActions(Player player, Region region, RegionTrigger trigger) {
        List<String> actions = getActions(region.name(), trigger);
        if (!actions.isEmpty() && cooldowns.tryStart(player, region, trigger, getCooldown(region.name()))) {
            menus.runActions(Placeholders.apply(player, actions), player);
        }
    }

    public long getCooldown(String name) {
        return storage.setting(name, "cooldown") instanceof Number seconds ? Math.max(0, seconds.longValue()) : 0;
    }

    public void setCooldown(String name, long seconds) {
        storage.setSetting(name, "cooldown", seconds <= 0 ? null : seconds);
    }

    public String getColor(String name) {
        return storage.setting(name, "color") instanceof String hex && RegionColor.parse(hex) != null ? hex : null;
    }

    public void setColor(String name, String hex) {
        storage.setSetting(name, "color", hex);
    }

    private Color outlineColor(Region region) {
        Color color = RegionColor.parse(getColor(region.name()));
        return color == null ? config.getRegionColor() : color;
    }

    public boolean isOutlineShown(String name) {
        return storage.setting(name, "show-on-enter") instanceof Boolean shown ? shown : config.isRegionShownOnEnter();
    }

    public void setOutlineShown(String name, boolean shown) {
        storage.setSetting(name, "show-on-enter", shown);
    }

    public void show(Player player, Region region, int seconds) {
        display.show(player, region, seconds);
    }

    public void hide(Player player) {
        display.hide(player);
    }

    public RegionSelections getSelections() {
        return selections;
    }

    public void refresh() {
        Bukkit.getOnlinePlayers().forEach(player -> update(player, player.getLocation()));
    }

    void update(Player player, Location location) {
        Map<String, Region> before = inside.getOrDefault(player.getUniqueId(), Map.of());
        Map<String, Region> now = new LinkedHashMap<>();
        at(location).forEach(region -> now.put(region.name(), region));
        if (before.equals(now)) {
            return;
        }
        inside.put(player.getUniqueId(), now);

        before.forEach((name, region) -> {
            if (!now.containsKey(name)) {
                Bukkit.getPluginManager().callEvent(new RegionLeaveEvent(player, region));
                runActions(player, region, RegionTrigger.LEAVE);
            }
        });
        now.forEach((name, region) -> {
            if (!before.containsKey(name)) {
                Bukkit.getPluginManager().callEvent(new RegionEnterEvent(player, region));
                runActions(player, region, RegionTrigger.ENTER);
                if (isOutlineShown(region.name())) {
                    display.show(player, region, config.getRegionShowSeconds());
                }
            }
        });
    }

    void quit(Player player) {
        Map<String, Region> before = inside.remove(player.getUniqueId());
        if (before != null) {
            before.values().forEach(region ->
                    Bukkit.getPluginManager().callEvent(new RegionLeaveEvent(player, region)));
        }
        display.hide(player);
        selections.clear(player);
    }
}
