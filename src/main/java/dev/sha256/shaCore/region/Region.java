package dev.sha256.shaCore.region;

import org.bukkit.Location;
import org.bukkit.block.Block;

public record Region(String name, String world, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {

    public Region {
        if (minX > maxX || minY > maxY || minZ > maxZ) {
            throw new IllegalArgumentException("Region " + name + " has its corners the wrong way round");
        }
    }

    public static Region between(String name, String world, int x1, int y1, int z1, int x2, int y2, int z2) {
        return new Region(name, world,
                Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2),
                Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2));
    }

    public static Region between(String name, Block first, Block second) {
        return between(name, first.getWorld().getName(),
                first.getX(), first.getY(), first.getZ(), second.getX(), second.getY(), second.getZ());
    }

    public Region withHeight(int bottom, int top) {
        return new Region(name, world, minX, bottom, minZ, maxX, top, maxZ);
    }

    public boolean contains(Location location) {
        return location.getWorld() != null && location.getWorld().getName().equals(world)
                && contains(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    public boolean contains(int x, int y, int z) {
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }

    public int width() {
        return maxX - minX + 1;
    }

    public int height() {
        return maxY - minY + 1;
    }

    public int length() {
        return maxZ - minZ + 1;
    }

    public String size() {
        return width() + "x" + height() + "x" + length();
    }
}
