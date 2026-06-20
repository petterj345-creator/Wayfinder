package com.wayfinder.waypoint;

import org.bukkit.Location;

/** A named, global location players can be guided to. */
public final class Waypoint {

    private final String name;
    private final Location location;

    public Waypoint(String name, Location location) {
        this.name = name;
        this.location = location.clone();
    }

    public String name() {
        return name;
    }

    public Location location() {
        return location.clone();
    }
}
