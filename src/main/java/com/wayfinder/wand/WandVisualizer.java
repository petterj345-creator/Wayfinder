package com.wayfinder.wand;

import com.wayfinder.WayfinderPlugin;
import com.wayfinder.waypoint.Waypoint;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

/** While a player holds the wand, shows a particle beam over every nearby waypoint. */
public final class WandVisualizer extends BukkitRunnable {

    private static final double RANGE_SQ = 60.0 * 60.0;

    private final WayfinderPlugin plugin;
    private final Particle.DustOptions dust = new Particle.DustOptions(Color.AQUA, 1.5f);

    public WandVisualizer(WayfinderPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            ItemStack main = player.getInventory().getItemInMainHand();
            ItemStack off = player.getInventory().getItemInOffHand();
            if (!WandItem.isWand(plugin, main) && !WandItem.isWand(plugin, off)) continue;

            for (Waypoint wp : plugin.waypoints().all()) {
                Location loc = wp.location();
                if (!loc.getWorld().equals(player.getWorld())) continue;
                if (loc.distanceSquared(player.getLocation()) > RANGE_SQ) continue;
                for (double y = 0; y <= 3.0; y += 0.5) {
                    player.spawnParticle(Particle.DUST,
                            loc.getX(), loc.getY() + y, loc.getZ(), 1, dust);
                }
            }
        }
    }
}
