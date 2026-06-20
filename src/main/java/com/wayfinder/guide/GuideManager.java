package com.wayfinder.guide;

import com.wayfinder.WayfinderPlugin;
import com.wayfinder.waypoint.Waypoint;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Tracks who is being guided where, and draws a breadcrumb trail toward the target each tick. */
public final class GuideManager {

    private static final double ARRIVE_DISTANCE = 3.0;
    private static final double TRAIL_LENGTH = 16.0;

    private final WayfinderPlugin plugin;
    private final Map<UUID, Waypoint> active = new ConcurrentHashMap<>();
    private final Particle.DustOptions trailDust =
            new Particle.DustOptions(Color.fromRGB(0, 200, 255), 1.0f);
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
            Location target = wp.location();

            if (!player.getWorld().equals(target.getWorld())) {
                player.sendActionBar(Component.text(wp.name() + " is in another world",
                        NamedTextColor.GRAY));
                continue;
            }

            double dist = player.getLocation().distance(target);
            if (dist <= ARRIVE_DISTANCE) {
                player.sendActionBar(Component.text("You've arrived at " + wp.name() + "!",
                        NamedTextColor.GREEN));
                player.sendMessage(Component.text("You've arrived at ", NamedTextColor.GREEN)
                        .append(Component.text(wp.name(), NamedTextColor.AQUA))
                        .append(Component.text("!", NamedTextColor.GREEN)));
                active.remove(entry.getKey());
                continue;
            }

            drawTrail(player, target);
            player.sendActionBar(Component.text("→ " + wp.name() + " • " + (int) dist + "m",
                    NamedTextColor.AQUA));
        }
    }

    private void drawTrail(Player player, Location target) {
        Location start = player.getLocation();
        Vector flat = target.toVector().subtract(start.toVector());
        flat.setY(0);
        double horizontal = flat.length();
        if (horizontal < 0.1) return;
        flat.normalize();

        double max = Math.min(horizontal, TRAIL_LENGTH);
        for (double d = 1.0; d <= max; d += 1.5) {
            double x = start.getX() + flat.getX() * d;
            double z = start.getZ() + flat.getZ() * d;
            int y = player.getWorld().getHighestBlockYAt((int) Math.floor(x), (int) Math.floor(z));
            player.spawnParticle(Particle.DUST, x, y + 1.2, z, 1, trailDust);
        }
    }
}
