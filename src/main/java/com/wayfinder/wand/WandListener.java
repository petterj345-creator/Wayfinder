package com.wayfinder.wand;

import com.wayfinder.WayfinderPlugin;
import com.wayfinder.waypoint.Waypoint;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Handles wand clicks: right-click sets a waypoint (named via chat), left-click removes the nearest. */
public final class WandListener implements Listener {

    private final WayfinderPlugin plugin;
    private final Map<UUID, Location> pending = new ConcurrentHashMap<>();

    public WandListener(WayfinderPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (!WandItem.isWand(plugin, event.getItem())) return;
        Block block = event.getClickedBlock();
        if (block == null) return;
        event.setCancelled(true);

        Player player = event.getPlayer();
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Location loc = block.getLocation().add(0.5, 1.0, 0.5);
            loc.setYaw(player.getLocation().getYaw());
            pending.put(player.getUniqueId(), loc);
            player.sendMessage(Component.text("Type a name for this waypoint in chat (or 'cancel').",
                    NamedTextColor.YELLOW));
        } else if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
            removeNearest(player, block.getLocation());
        }
    }

    private void removeNearest(Player player, Location at) {
        Waypoint nearest = null;
        double best = Double.MAX_VALUE;
        for (Waypoint wp : plugin.waypoints().all()) {
            if (!wp.location().getWorld().equals(at.getWorld())) continue;
            double d = wp.location().distanceSquared(at);
            if (d < best) {
                best = d;
                nearest = wp;
            }
        }
        if (nearest != null && best <= 9.0) { // within 3 blocks
            plugin.waypoints().remove(nearest.name());
            player.sendMessage(Component.text("Removed waypoint '" + nearest.name() + "'.",
                    NamedTextColor.RED));
        } else {
            player.sendMessage(Component.text("No waypoint within 3 blocks to remove.",
                    NamedTextColor.GRAY));
        }
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        Location loc = pending.remove(player.getUniqueId());
        if (loc == null) return;
        event.setCancelled(true);

        String name = PlainTextComponentSerializer.plainText().serialize(event.message()).trim();
        if (name.isEmpty() || name.equalsIgnoreCase("cancel")) {
            player.sendMessage(Component.text("Waypoint creation cancelled.", NamedTextColor.GRAY));
            return;
        }

        // Mutating waypoints + messaging must run on the main thread.
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (plugin.waypoints().exists(name)) {
                player.sendMessage(Component.text("A waypoint named '" + name + "' already exists.",
                        NamedTextColor.RED));
                return;
            }
            plugin.waypoints().add(name, loc);
            player.sendMessage(Component.text("Waypoint '" + name + "' created!", NamedTextColor.GREEN));
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        pending.remove(event.getPlayer().getUniqueId());
    }
}
