package com.wayfinder.waypoint;

import org.bukkit.Location;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A named route: an ordered list of node locations that form a road.
 * The LAST node is the destination players are guided to.
 */
public final class Waypoint {

    private final String name;
    private final List<Location> nodes;

    public Waypoint(String name, List<Location> nodes) {
        this.name = name;
        this.nodes = new ArrayList<>(nodes.size());
        for (Location l : nodes) this.nodes.add(l.clone());
    }

    public String name() {
        return name;
    }

    /** Defensive copy of the ordered node list. */
    public List<Location> nodes() {
        List<Location> out = new ArrayList<>(nodes.size());
        for (Location l : nodes) out.add(l.clone());
        return Collections.unmodifiableList(out);
    }

    public int nodeCount() {
        return nodes.size();
    }

    /** The final node — where the player ends up. Null if the route is empty. */
    public Location destination() {
        return nodes.isEmpty() ? null : nodes.get(nodes.size() - 1).clone();
    }

    public World world() {
        return nodes.isEmpty() ? null : nodes.get(0).getWorld();
    }
}
