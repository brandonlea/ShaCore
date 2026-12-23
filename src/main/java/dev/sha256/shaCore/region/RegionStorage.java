package dev.sha256.shaCore.region;

import dev.sha256.shaCore.config.Config;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.InputStream;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.logging.Logger;

class RegionStorage extends Config {

    private static final String ROOT = "regions";

    private final Map<String, Region> regions = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    RegionStorage(JavaPlugin plugin) {
        super(plugin, "regions.yml");
    }

    RegionStorage(File folder, Function<String, InputStream> resources, Logger logger) {
        super(folder, "regions.yml", resources, logger);
    }

    @Override
    protected void loadValues() {
        regions.clear();
        ConfigurationSection root = getConfig().getConfigurationSection(ROOT);
        if (root == null) {
            return;
        }
        for (String name : root.getKeys(false)) {
            Region region = read(name, root.getConfigurationSection(name));
            if (region == null) {
                getLogger().warning("Skipped region " + name + " in regions.yml: it needs a world, and a min and max of three numbers");
            } else {
                regions.put(name, region);
            }
        }
    }

    private static Region read(String name, ConfigurationSection section) {
        if (section == null || section.getString("world") == null) {
            return null;
        }
        List<Integer> min = section.getIntegerList("min");
        List<Integer> max = section.getIntegerList("max");
        if (min.size() != 3 || max.size() != 3) {
            return null;
        }
        return Region.between(name, section.getString("world"),
                min.get(0), min.get(1), min.get(2), max.get(0), max.get(1), max.get(2));
    }

    void put(Region region) {
        String path = ROOT + "." + region.name();
        getConfig().set(path + ".world", region.world());
        getConfig().set(path + ".min", List.of(region.minX(), region.minY(), region.minZ()));
        getConfig().set(path + ".max", List.of(region.maxX(), region.maxY(), region.maxZ()));
        regions.put(region.name(), region);
        save();
    }

    Region remove(String name) {
        Region region = regions.remove(name);
        if (region != null) {
            getConfig().set(ROOT + "." + region.name(), null);
            save();
        }
        return region;
    }

    List<String> actions(String name, RegionTrigger trigger) {
        Region region = regions.get(name);
        return region == null ? List.of() : getConfig().getStringList(path(region, trigger.key()));
    }

    void setActions(String name, RegionTrigger trigger, List<String> actions) {
        setSetting(name, trigger.key(), actions.isEmpty() ? null : List.copyOf(actions));
    }

    Object setting(String name, String key) {
        Region region = regions.get(name);
        return region == null ? null : getConfig().get(path(region, key));
    }

    void setSetting(String name, String key, Object value) {
        Region region = regions.get(name);
        if (region != null) {
            getConfig().set(path(region, key), value);
            save();
        }
    }

    private static String path(Region region, String key) {
        return ROOT + "." + region.name() + "." + key;
    }

    Region get(String name) {
        return regions.get(name);
    }

    Collection<Region> all() {
        return Collections.unmodifiableCollection(regions.values());
    }
}
