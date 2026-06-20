package com.wayfinder.guide;

import com.wayfinder.WayfinderPlugin;
import com.wayfinder.path.PathMath;
import com.wayfinder.waypoint.Waypoint;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Tracks who is being guided where, and draws a bright trail along the route's nodes each tick. */
public final class GuideManager {

    private static final double ARRIVE_DISTANCE = 3.0;
    private static final double STEP = 0.5;        // particle spacing along the path
    private static final double AHEAD = 32.0;      // how far ahead of the player to draw

    private final WayfinderPlugin plugin;
    private final Map<UUID, Waypoint> active = new ConcurrentHashMap<>();
    private final Particle.DustOptions trailDust =
            new Particle.DustOptions(Color.fromRGB(0, 255, 170), 2.0f);
    private BukkitTask task;

    public GuideManager(WayfinderPlugin plugin) {
        this.plugin = plugin;
    }

    public void start() {
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 20L, 5L);
    }

    public void shutdown() {
        if (task != null) task.cancel();
        active.clear();
    }

    public void startGuiding(Player player, Waypoint waypoint) {
        active.put(player.getUniqueId(), waypoint);
        player.sendMessage(Component.text("Now guiding you to ", NamedTextColor.GREEN)
                .append(Component.text(waypoint.name(), NamedTextColor.AQUA))
                .append(Component.text(". Follow the trail!", NamedTextColor.GREEN)));
    }

    public void stopGuiding(Player player) {
        active.remove(player.getUniqueId());
    }

    private void tick() {
        for (Map.Entry<UUID, Waypoint> entry : active.entrySet()) {
            Player player = plugin.getServer().getPlayer(entry.getKey());
            if (player == null) {
                active.remove(entry.getKey());
                continue;
            }

            Waypoint wp = entry.getValue();
            Location dest = wp.destination();
            if (dest == null) {
                active.remove(entry.getKey());
                continue;
            }

            if (!player.getWorld().equals(dest.getWorld())) {
                player.sendActionBar(Component.text(wp.name() + " is in another world",
                        NamedTextColor.GRAY));
                continue;
            }

            if (player.getLocation().distance(dest) <= ARRIVE_DISTANCE) {
                player.sendActionBar(Component.text("You've arrived at " + wp.name() + "!",
                        NamedTextColor.GREEN));
                player.sendMessage(Component.text("You've arrived at ", NamedTextColor.GREEN)
                        .append(Component.text(wp.name(), NamedTextColor.AQUA))
                        .append(Component.text("!", NamedTextColor.GREEN)));
                active.remove(entry.getKey());
                continue;
            }

            int remaining = (int) drawTrail(player, wp.nodes());
            player.sendActionBar(Component.text("➤ " + wp.name() + " • " + remaining + "m",
                    NamedTextColor.AQUA));
        }
    }

    /** Draws the trail from the player's nearest point on the route forward; returns metres remaining. */
    private double drawTrail(Player player, List<Location> nodes) {
        List<Location> path = nodes;
        if (nodes.size() == 1) {
            // Single-node route: fall back to a straight line from the player.
            path = new ArrayList<>();
            path.add(player.getLocation());
            path.add(nodes.get(0));
        }

        List<Vector> pts = PathMath.sample(path, STEP);
        if (pts.isEmpty()) return 0;

        int near = PathMath.nearestIndex(pts, player.getLocation().toVector());
        int maxAhead = (int) (AHEAD / STEP);
        int end = Math.min(pts.size(), near + maxAhead);

        for (int i = near; i < end; i++) {
            Vector v = pts.get(i);
            // Two stacked dust points make a thicker, more visible ribbon.
            player.spawnParticle(Particle.DUST, v.getX(), v.getY() + 0.3, v.getZ(), 1, trailDust);
            player.spawnParticle(Particle.DUST, v.getX(), v.getY() + 0.9, v.getZ(), 1, trailDust);
            if ((i - near) % 8 == 0) {
                player.spawnParticle(Particle.END_ROD, v.getX(), v.getY() + 0.6, v.getZ(),
                        1, 0, 0, 0, 0);
            }
        }
        return (pts.size() - 1 - near) * STEP;
    }
}
