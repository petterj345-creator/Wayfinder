package com.wayfinder.wand;

import com.wayfinder.WayfinderPlugin;
import com.wayfinder.path.PathMath;
import com.wayfinder.waypoint.Waypoint;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;

/** While a player holds the wand, shows every nearby route's line + node beams to that player only. */
public final class WandVisualizer extends BukkitRunnable {

    private static final double RANGE_SQ = 70.0 * 70.0;

    private final WayfinderPlugin plugin;
    private final Particle.DustOptions lineDust = new Particle.DustOptions(Color.fromRGB(255, 200, 0), 1.3f);
    private final Particle.DustOptions nodeDust = new Particle.DustOptions(Color.AQUA, 1.6f);
    private final Particle.DustOptions destDust = new Particle.DustOptions(Color.fromRGB(85, 255, 85), 1.8f);

    public WandVisualizer(WayfinderPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            ItemStack main = player.getInventory().getItemInMainHand();
            ItemStack off = player.getInventory().getItemInOffHand();
            if (!WandItem.isWand(plugin, main) && !WandItem.isWand(plugin, off)) continue;

            Vector eye = player.getLocation().toVector();
            for (Waypoint wp : plugin.waypoints().all()) {
                if (wp.destination() == null) continue;
                World w = wp.world();
                if (w == null || !w.equals(player.getWorld())) continue;

                // The road line.
                for (Vector v : PathMath.sample(wp.nodes(), 1.0)) {
                    if (v.distanceSquared(eye) > RANGE_SQ) continue;
                    player.spawnParticle(Particle.DUST, v.getX(), v.getY() + 0.4, v.getZ(), 1, lineDust);
                }

                // Beams at each node; the final node (destination) is taller and green.
                List<Location> ns = wp.nodes();
                for (int i = 0; i < ns.size(); i++) {
                    Location n = ns.get(i);
                    if (n.toVector().distanceSquared(eye) > RANGE_SQ) continue;
                    boolean dest = i == ns.size() - 1;
                    Particle.DustOptions opt = dest ? destDust : nodeDust;
                    double top = dest ? 3.0 : 1.5;
                    for (double y = 0; y <= top; y += 0.5) {
                        player.spawnParticle(Particle.DUST, n.getX(), n.getY() + y, n.getZ(), 1, opt);
                    }
                }
            }
        }
    }
}
