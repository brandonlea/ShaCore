package dev.sha256.shaCore.region;

import dev.sha256.shaCore.config.ConfigManager;
import dev.sha256.shaCore.core.CoreConfig;
import dev.sha256.shaCore.menu.MenuRegistry;
import dev.sha256.shaCore.region.event.RegionEnterEvent;
import dev.sha256.shaCore.region.event.RegionLeaveEvent;
import dev.sha256.shaCore.util.Placeholders;
import org.bukkit.Bukkit;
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
    private final RegionDisplay display;
    private final Map<UUID, Map<String, Region>> inside = new HashMap<>();

    public RegionManager(JavaPlugin plugin, ConfigManager configManager, CoreConfig config, MenuRegistry menus) {
        this.plugin = plugin;
        this.config = config;
        this.menus = menus;
        this.storage = configManager.register(new RegionStorage(plugin));
        this.selections = new RegionSelections(plugin);
        this.display = new RegionDisplay(config, selections);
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
        menus.runActions(Placeholders.apply(player, getActions(region.name(), trigger)), player);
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
        if (before.keySet().equals(now.keySet())) {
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
                if (config.isRegionShownOnEnter()) {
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
