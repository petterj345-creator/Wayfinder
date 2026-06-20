package com.wayfinder.path;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Tracks which route each player is currently building with the wand. */
public final class RouteEditor {

    private final Map<UUID, String> editing = new ConcurrentHashMap<>();

    public void start(UUID player, String route) {
        editing.put(player, route);
    }

    public String current(UUID player) {
        return editing.get(player);
    }

    public String stop(UUID player) {
        return editing.remove(player);
    }

    public boolean isEditing(UUID player) {
        return editing.containsKey(player);
    }
}
