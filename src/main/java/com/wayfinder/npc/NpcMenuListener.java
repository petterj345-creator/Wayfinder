package com.wayfinder.npc;

import com.wayfinder.WayfinderPlugin;
import com.wayfinder.waypoint.Waypoint;
import net.citizensnpcs.api.event.NPCRightClickEvent;
import net.citizensnpcs.api.npc.NPC;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

/** Opens the guide menu on NPC right-click and routes menu clicks to the guide manager. */
public final class NpcMenuListener implements Listener {

    private final WayfinderPlugin plugin;

    public NpcMenuListener(WayfinderPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onNpcRightClick(NPCRightClickEvent event) {
        NPC npc = event.getNPC();
        if (!npc.hasTrait(WayfinderTrait.class)) return;
        WayfinderTrait trait = npc.getTraitNullable(WayfinderTrait.class);
        GuideMenu.open(plugin, event.getClicker(), trait);
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof GuideMenu menu)) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!(event.getClickedInventory() != null
                && event.getClickedInventory().getHolder() instanceof GuideMenu)) {
            return;
        }

        String name = menu.waypointAt(event.getSlot());
        if (name == null) return;
        Waypoint wp = plugin.waypoints().get(name);
        if (wp == null) return;

        player.closeInventory();
        plugin.guides().startGuiding(player, wp);
    }
}
