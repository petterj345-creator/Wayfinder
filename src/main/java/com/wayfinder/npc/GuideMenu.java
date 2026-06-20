package com.wayfinder.npc;

import com.wayfinder.WayfinderPlugin;
import com.wayfinder.waypoint.Waypoint;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/** The chest GUI a wayfinder NPC opens: one compass per offered waypoint. */
public final class GuideMenu implements InventoryHolder {

    private final List<String> slotWaypoints = new ArrayList<>();
    private Inventory inventory;

    public static void open(WayfinderPlugin plugin, Player player, WayfinderTrait trait) {
        List<Waypoint> offered = new ArrayList<>();
        for (Waypoint wp : plugin.waypoints().all()) {
            if (wp.destination() == null) continue;
            if (trait == null || trait.offers(wp.name())) offered.add(wp);
        }
        if (offered.isEmpty()) {
            player.sendMessage(Component.text("This guide has no destinations yet.", NamedTextColor.GRAY));
            return;
        }

        GuideMenu holder = new GuideMenu();
        int size = Math.min(54, ((offered.size() - 1) / 9 + 1) * 9);
        Inventory inv = Bukkit.createInventory(holder, size,
                Component.text("Where to?", NamedTextColor.DARK_AQUA));
        holder.inventory = inv;

        for (Waypoint wp : offered) {
            if (holder.slotWaypoints.size() >= size) break;
            ItemStack icon = new ItemStack(Material.COMPASS);
            ItemMeta meta = icon.getItemMeta();
            meta.displayName(Component.text(wp.name(), NamedTextColor.AQUA)
                    .decoration(TextDecoration.ITALIC, false));

            Component lore;
            if (player.getWorld().equals(wp.world())) {
                int dist = (int) player.getLocation().distance(wp.destination());
                lore = Component.text("Click to be guided • " + dist + "m away", NamedTextColor.GRAY);
            } else {
                lore = Component.text("Click to be guided", NamedTextColor.GRAY);
            }
            meta.lore(List.of(lore.decoration(TextDecoration.ITALIC, false)));
            icon.setItemMeta(meta);

            inv.setItem(holder.slotWaypoints.size(), icon);
            holder.slotWaypoints.add(wp.name());
        }

        player.openInventory(inv);
    }

    public String waypointAt(int slot) {
        return slot >= 0 && slot < slotWaypoints.size() ? slotWaypoints.get(slot) : null;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
