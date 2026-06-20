package com.wayfinder.waypoint;

import com.wayfinder.WayfinderPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Loads, stores and persists the global route list to waypoints.yml. */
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
                plugin.getLogger().warning("Route '" + key + "' references unknown world '"
                        + worldName + "', skipping.");
                continue;
            }

            List<Location> nodes = new ArrayList<>();
            if (s.isList("nodes")) {
                for (String token : s.getStringList("nodes")) {
                    Location parsed = parseNode(world, token);
                    if (parsed != null) nodes.add(parsed);
                }
            } else if (s.contains("x")) {
                // Legacy single-point format.
                nodes.add(new Location(world, s.getDouble("x"), s.getDouble("y"), s.getDouble("z"),
                        (float) s.getDouble("yaw"), (float) s.getDouble("pitch")));
            }

            if (nodes.isEmpty()) continue;
            String name = s.getString("name", key);
            waypoints.put(key.toLowerCase(Locale.ROOT), new Waypoint(name, nodes));
        }
    }

    private Location parseNode(World world, String token) {
        String[] p = token.split(",");
        if (p.length < 3) return null;
        try {
            double x = Double.parseDouble(p[0]);
            double y = Double.parseDouble(p[1]);
            double z = Double.parseDouble(p[2]);
            float yaw = p.length > 3 ? Float.parseFloat(p[3]) : 0f;
            float pitch = p.length > 4 ? Float.parseFloat(p[4]) : 0f;
            return new Location(world, x, y, z, yaw, pitch);
        } catch (NumberFormatException ex) {
            plugin.getLogger().warning("Bad node '" + token + "' skipped.");
            return null;
        }
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        for (Map.Entry<String, Waypoint> e : waypoints.entrySet()) {
            Waypoint wp = e.getValue();
            World w = wp.world();
            String path = "waypoints." + e.getKey() + ".";
            cfg.set(path + "name", wp.name());
            cfg.set(path + "world", w != null ? w.getName() : "world");

            List<String> serialized = new ArrayList<>();
            for (Location l : wp.nodes()) {
                serialized.add(l.getX() + "," + l.getY() + "," + l.getZ()
                        + "," + l.getYaw() + "," + l.getPitch());
            }
            cfg.set(path + "nodes", serialized);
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

    /** Creates an empty route so nodes can be appended to it. Returns false if it already exists. */
    public boolean create(String name) {
        String key = name.toLowerCase(Locale.ROOT);
        if (waypoints.containsKey(key)) return false;
        waypoints.put(key, new Waypoint(name, Collections.emptyList()));
        save();
        return true;
    }

    /** Appends a node to a route, creating the route if it doesn't exist yet. Returns the new node count. */
    public int addNode(String name, Location loc) {
        String key = name.toLowerCase(Locale.ROOT);
        Waypoint existing = waypoints.get(key);
        List<Location> nodes = existing == null ? new ArrayList<>() : new ArrayList<>(existing.nodes());
        nodes.add(loc);
        waypoints.put(key, new Waypoint(existing == null ? name : existing.name(), nodes));
        save();
        return nodes.size();
    }

    /** Removes the last node of a route (undo). Deletes the route if it becomes empty. */
    public int removeLastNode(String name) {
        String key = name.toLowerCase(Locale.ROOT);
        Waypoint existing = waypoints.get(key);
        if (existing == null || existing.nodeCount() == 0) return -1;
        List<Location> nodes = new ArrayList<>(existing.nodes());
        nodes.remove(nodes.size() - 1);
        if (nodes.isEmpty()) {
            waypoints.remove(key);
            save();
            return 0;
        }
        waypoints.put(key, new Waypoint(existing.name(), nodes));
        save();
        return nodes.size();
    }

    public boolean remove(String name) {
        if (waypoints.remove(name.toLowerCase(Locale.ROOT)) != null) {
            save();
            return true;
        }
        return false;
    }
}
