package com.wayfinder.waypoint;

import com.wayfinder.WayfinderPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Loads, stores and persists the global waypoint list to waypoints.yml. */
public final class WaypointManager {

    private final WayfinderPlugin plugin;
    private final File file;
    private final Map<String, Waypoint> waypoints = new LinkedHashMap<>();

    public WaypointManager(WayfinderPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "waypoints.yml");
    }

    public void load() {
        waypoints.clear();
        if (!file.exists()) return;

        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = cfg.getConfigurationSection("waypoints");
        if (root == null) return;

        for (String key : root.getKeys(false)) {
            ConfigurationSection s = root.getConfigurationSection(key);
            if (s == null) continue;

            String worldName = s.getString("world", "world");
            World world = Bukkit.getWorld(worldName);
            if (world == null) {
                plugin.getLogger().warning("Waypoint '" + key + "' references unknown world '"
                        + worldName + "', skipping.");
                continue;
            }

            Location loc = new Location(world,
                    s.getDouble("x"), s.getDouble("y"), s.getDouble("z"),
                    (float) s.getDouble("yaw"), (float) s.getDouble("pitch"));
            String name = s.getString("name", key);
            waypoints.put(key.toLowerCase(Locale.ROOT), new Waypoint(name, loc));
        }
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        for (Map.Entry<String, Waypoint> e : waypoints.entrySet()) {
            Location l = e.getValue().location();
            String path = "waypoints." + e.getKey() + ".";
            cfg.set(path + "name", e.getValue().name());
            cfg.set(path + "world", l.getWorld().getName());
            cfg.set(path + "x", l.getX());
            cfg.set(path + "y", l.getY());
            cfg.set(path + "z", l.getZ());
            cfg.set(path + "yaw", l.getYaw());
            cfg.set(path + "pitch", l.getPitch());
        }
        try {
            if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            cfg.save(file);
        } catch (IOException ex) {
            plugin.getLogger().severe("Failed to save waypoints: " + ex.getMessage());
        }
    }

    public boolean exists(String name) {
        return waypoints.containsKey(name.toLowerCase(Locale.ROOT));
    }

    public Waypoint get(String name) {
        return waypoints.get(name.toLowerCase(Locale.ROOT));
    }

    public Collection<Waypoint> all() {
        return Collections.unmodifiableCollection(waypoints.values());
    }

    public Set<String> names() {
        Set<String> out = new LinkedHashSet<>();
        for (Waypoint w : waypoints.values()) out.add(w.name());
        return out;
    }

    public boolean add(String name, Location location) {
        String key = name.toLowerCase(Locale.ROOT);
        if (waypoints.containsKey(key)) return false;
        waypoints.put(key, new Waypoint(name, location));
        save();
        return true;
    }

    public boolean remove(String name) {
        if (waypoints.remove(name.toLowerCase(Locale.ROOT)) != null) {
            save();
            return true;
        }
        return false;
    }
}
