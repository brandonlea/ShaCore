package dev.sha256.shaCore.region;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

class RegionDisplay {

    private static final Color SELECTION = Color.YELLOW;
    private static final float SIZE = 0.8f;

    private final Function<Region, Color> colors;
    private final RegionSelections selections;
    private final Map<UUID, Map<Region, Long>> shown = new HashMap<>();

    RegionDisplay(Function<Region, Color> colors, RegionSelections selections) {
        this.colors = colors;
        this.selections = selections;
    }

    void show(Player player, Region region, int seconds) {
        long until = System.currentTimeMillis() + seconds * 1000L;
        shown.computeIfAbsent(player.getUniqueId(), id -> new HashMap<>()).merge(region, until, Math::max);
    }

    void hide(Player player) {
        shown.remove(player.getUniqueId());
    }

    void hide(Region region) {
        shown.values().forEach(regions -> regions.remove(region));
    }

    void draw(Player player) {
        Region selection = selections.preview(player);
        if (selection != null) {
            draw(player, selection, SELECTION);
        }

        Map<Region, Long> regions = shown.get(player.getUniqueId());
        if (regions == null) {
            return;
        }
        long now = System.currentTimeMillis();
        regions.values().removeIf(until -> until <= now);
        if (regions.isEmpty()) {
            shown.remove(player.getUniqueId());
            return;
        }
        regions.keySet().forEach(region -> draw(player, region, colors.apply(region)));
    }

    private static void draw(Player player, Region region, Color color) {
        Location location = player.getLocation();
        if (!player.getWorld().getName().equals(region.world())) {
            return;
        }
        Particle.DustOptions dust = new Particle.DustOptions(color, SIZE);
        for (Vector point : RegionOutline.points(region, location.toVector())) {
            player.spawnParticle(Particle.DUST, point.getX(), point.getY(), point.getZ(), 1, 0, 0, 0, 0, dust);
        }
    }
}
