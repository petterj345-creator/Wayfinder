package com.wayfinder;

import com.wayfinder.command.WayfinderCommand;
import com.wayfinder.guide.GuideManager;
import com.wayfinder.npc.NpcMenuListener;
import com.wayfinder.npc.WayfinderTrait;
import com.wayfinder.path.RouteEditor;
import com.wayfinder.waypoint.WaypointManager;
import com.wayfinder.wand.WandListener;
import com.wayfinder.wand.WandVisualizer;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.trait.TraitInfo;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class WayfinderPlugin extends JavaPlugin {

    private WaypointManager waypointManager;
    private GuideManager guideManager;
    private RouteEditor routeEditor;
    private NamespacedKey wandKey;

    @Override
    public void onEnable() {
        this.wandKey = new NamespacedKey(this, "wayfinder_wand");
        this.routeEditor = new RouteEditor();

        this.waypointManager = new WaypointManager(this);
        this.waypointManager.load();

        this.guideManager = new GuideManager(this);
        this.guideManager.start();

        getServer().getPluginManager().registerEvents(new WandListener(this), this);
        getServer().getPluginManager().registerEvents(new NpcMenuListener(this), this);

        new WandVisualizer(this).runTaskTimer(this, 20L, 10L);

        WayfinderCommand command = new WayfinderCommand(this);
        getCommand("wayfinder").setExecutor(command);
        getCommand("wayfinder").setTabCompleter(command);

        registerTrait();
        getLogger().info("Wayfinder enabled.");
    }

    @Override
    public void onDisable() {
        if (guideManager != null) guideManager.shutdown();
        if (waypointManager != null) waypointManager.save();
    }

    private void registerTrait() {
        if (getServer().getPluginManager().getPlugin("Citizens") == null) {
            getLogger().warning("Citizens not found - NPC guide trait disabled.");
            return;
        }
        CitizensAPI.getTraitFactory().registerTrait(
                TraitInfo.create(WayfinderTrait.class).withName("wayfinder"));
        getLogger().info("Registered Citizens trait 'wayfinder'.");
    }

    public WaypointManager waypoints() {
        return waypointManager;
    }

    public GuideManager guides() {
        return guideManager;
    }

    public RouteEditor editor() {
        return routeEditor;
    }

    public NamespacedKey wandKey() {
        return wandKey;
    }
}
