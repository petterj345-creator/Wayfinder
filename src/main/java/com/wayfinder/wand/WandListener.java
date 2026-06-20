package com.wayfinder.wand;

import com.wayfinder.WayfinderPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Wand clicks while building a route:
 *   right-click = append a node, left-click = undo the last node.
 * Start a route with /wayfinder new &lt;name&gt; (or /wayfinder edit &lt;name&gt;).
 */
public final class WandListener implements Listener {

    private final WayfinderPlugin plugin;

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
        String route = plugin.editor().current(player.getUniqueId());
        if (route == null) {
            player.sendMessage(Component.text("Start a route first: ", NamedTextColor.YELLOW)
                    .append(Component.text("/wayfinder new <name>", NamedTextColor.GOLD)));
            return;
        }

        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Location loc = block.getLocation().add(0.5, 1.0, 0.5);
            loc.setYaw(player.getLocation().getYaw());
            int count = plugin.waypoints().addNode(route, loc);
            player.sendMessage(Component.text("Added node #" + count + " to '" + route
                    + "'. Right-click for more, ", NamedTextColor.GREEN)
                    .append(Component.text("/wayfinder done", NamedTextColor.GOLD))
                    .append(Component.text(" to finish.", NamedTextColor.GREEN)));
        } else if (event.getAction() == Action.LEFT_CLICK_BLOCK) {
            int count = plugin.waypoints().removeLastNode(route);
            if (count < 0) {
                player.sendMessage(Component.text("'" + route + "' has no nodes to undo.",
                        NamedTextColor.GRAY));
            } else {
                player.sendMessage(Component.text("Removed last node (" + count + " left).",
                        NamedTextColor.RED));
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.editor().stop(event.getPlayer().getUniqueId());
    }
}
