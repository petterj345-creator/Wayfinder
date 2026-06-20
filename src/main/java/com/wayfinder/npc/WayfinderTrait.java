package com.wayfinder.npc;

import net.citizensnpcs.api.persistence.Persist;
import net.citizensnpcs.api.trait.Trait;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Citizens trait that turns an NPC into a wayfinder guide.
 * An empty waypoint list means the NPC offers ALL global waypoints (the default).
 */
public class WayfinderTrait extends Trait {

    @Persist("waypoints")
    private List<String> waypoints = new ArrayList<>();

    public WayfinderTrait() {
        super("wayfinder");
    }

    /** True if this NPC should offer the given waypoint. */
    public boolean offers(String name) {
        if (waypoints.isEmpty()) return true;
        String key = name.toLowerCase(Locale.ROOT);
        for (String w : waypoints) {
            if (w.toLowerCase(Locale.ROOT).equals(key)) return true;
        }
        return false;
    }

    public List<String> getWaypoints() {
        return waypoints;
    }

    public void add(String name) {
        if (waypoints.stream().noneMatch(w -> w.equalsIgnoreCase(name))) {
            waypoints.add(name);
        }
    }

    public void remove(String name) {
        waypoints.removeIf(w -> w.equalsIgnoreCase(name));
    }

    public void clear() {
        waypoints.clear();
    }
}
