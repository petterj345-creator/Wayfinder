package com.wayfinder.path;

import org.bukkit.Location;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

/** Geometry helpers for turning a route's nodes into a dense, walkable list of points. */
public final class PathMath {

    private PathMath() {
    }

    /** Samples evenly-spaced points along the polyline through the given nodes. */
    public static List<Vector> sample(List<Location> nodes, double step) {
        List<Vector> pts = new ArrayList<>();
        if (nodes.isEmpty()) return pts;
        if (nodes.size() == 1) {
            pts.add(nodes.get(0).toVector());
            return pts;
        }
        for (int i = 0; i < nodes.size() - 1; i++) {
            Vector a = nodes.get(i).toVector();
            Vector b = nodes.get(i + 1).toVector();
            Vector seg = b.clone().subtract(a);
            double len = seg.length();
            int steps = Math.max(1, (int) Math.round(len / step));
            for (int k = 0; k < steps; k++) {
                pts.add(a.clone().add(seg.clone().multiply((double) k / steps)));
            }
        }
        pts.add(nodes.get(nodes.size() - 1).toVector());
        return pts;
    }

    /** Index of the sampled point closest to the given position. */
    public static int nearestIndex(List<Vector> pts, Vector p) {
        int best = 0;
        double bestSq = Double.MAX_VALUE;
        for (int i = 0; i < pts.size(); i++) {
            double d = pts.get(i).distanceSquared(p);
            if (d < bestSq) {
                bestSq = d;
                best = i;
            }
        }
        return best;
    }
}
