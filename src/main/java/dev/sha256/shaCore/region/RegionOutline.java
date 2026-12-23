package dev.sha256.shaCore.region;

import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

final class RegionOutline {

    static final double RANGE = 24;
    private static final double STEP = 0.5;

    private RegionOutline() {
    }

    static List<Vector> points(Region region, Vector viewer) {
        double[] min = {region.minX(), region.minY(), region.minZ()};
        double[] max = {region.maxX() + 1, region.maxY() + 1, region.maxZ() + 1};
        List<Vector> points = new ArrayList<>();

        ring(points, min, max, min[1], viewer);
        ring(points, min, max, max[1], viewer);
        double level = Math.floor(viewer.getY()) + 1;
        if (level > min[1] && level < max[1]) {
            ring(points, min, max, level, viewer);
        }

        for (double x : new double[]{min[0], max[0]}) {
            for (double z : new double[]{min[2], max[2]}) {
                line(points, new double[]{x, min[1], z}, 1, max[1], viewer);
            }
        }
        return points;
    }

    private static void ring(List<Vector> points, double[] min, double[] max, double y, Vector viewer) {
        for (double z : new double[]{min[2], max[2]}) {
            line(points, new double[]{min[0], y, z}, 0, max[0], viewer);
        }
        for (double x : new double[]{min[0], max[0]}) {
            line(points, new double[]{x, y, min[2]}, 2, max[2], viewer);
        }
    }

    private static void line(List<Vector> points, double[] start, int axis, double end, Vector viewer) {
        double[] eye = {viewer.getX(), viewer.getY(), viewer.getZ()};
        double from = Math.max(start[axis], start[axis] + STEP * Math.ceil((eye[axis] - RANGE - start[axis]) / STEP));
        double to = Math.min(end, eye[axis] + RANGE);
        double[] point = start.clone();
        for (double value = from; value <= to; value += STEP) {
            point[axis] = value;
            Vector vector = new Vector(point[0], point[1], point[2]);
            if (vector.distanceSquared(viewer) <= RANGE * RANGE) {
                points.add(vector);
            }
        }
    }
}
