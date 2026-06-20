package com.wayfinder.command;

import com.wayfinder.WayfinderPlugin;
import com.wayfinder.waypoint.Waypoint;
import com.wayfinder.wand.WandItem;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class WayfinderCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBS =
            List.of("wand", "new", "edit", "done", "list", "remove", "tp", "stop", "reload");

    private final WayfinderPlugin plugin;

    public WayfinderCommand(WayfinderPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("wand")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Only players can receive the wand.");
                return true;
            }
            giveWand(player);
            player.sendMessage(Component.text("You received the Wayfinder Wand.", NamedTextColor.GOLD));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "new" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Only players can build routes.");
                    return true;
                }
                if (args.length < 2) {
                    player.sendMessage(Component.text("Usage: /wayfinder new <name>", NamedTextColor.RED));
                    return true;
                }
                if (!plugin.waypoints().create(args[1])) {
                    player.sendMessage(Component.text("A route named '" + args[1]
                            + "' already exists. Use /wayfinder edit " + args[1] + ".", NamedTextColor.RED));
                    return true;
                }
                plugin.editor().start(player.getUniqueId(), args[1]);
                giveWand(player);
                player.sendMessage(Component.text("Building route '" + args[1]
                        + "'. Right-click along the road to drop nodes; the last one is the destination. "
                        + "Finish with /wayfinder done.", NamedTextColor.GREEN));
            }
            case "edit" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Only players can build routes.");
                    return true;
                }
                if (args.length < 2) {
                    player.sendMessage(Component.text("Usage: /wayfinder edit <name>", NamedTextColor.RED));
                    return true;
                }
                if (!plugin.waypoints().exists(args[1])) {
                    player.sendMessage(Component.text("No route named '" + args[1]
                            + "'. Create it with /wayfinder new " + args[1] + ".", NamedTextColor.RED));
                    return true;
                }
                Waypoint wp = plugin.waypoints().get(args[1]);
                plugin.editor().start(player.getUniqueId(), wp.name());
                giveWand(player);
                player.sendMessage(Component.text("Editing route '" + wp.name() + "' (" + wp.nodeCount()
                        + " nodes). Right-click to append, left-click to undo, /wayfinder done to finish.",
                        NamedTextColor.GREEN));
            }
            case "done" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Only players build routes.");
                    return true;
                }
                String route = plugin.editor().stop(player.getUniqueId());
                if (route == null) {
                    player.sendMessage(Component.text("You aren't building a route.", NamedTextColor.GRAY));
                    return true;
                }
                Waypoint wp = plugin.waypoints().get(route);
                int count = wp == null ? 0 : wp.nodeCount();
                player.sendMessage(Component.text("Finished route '" + route + "' with " + count
                        + " node(s). The last node is the destination.", NamedTextColor.GREEN));
            }
            case "list" -> {
                if (plugin.waypoints().all().isEmpty()) {
                    sender.sendMessage(Component.text("No routes yet.", NamedTextColor.GRAY));
                    return true;
                }
                sender.sendMessage(Component.text("Routes:", NamedTextColor.GOLD));
                for (Waypoint wp : plugin.waypoints().all()) {
                    Location d = wp.destination();
                    String dest = d == null ? "no destination yet"
                            : d.getWorld().getName() + " " + (int) d.getX() + ", "
                            + (int) d.getY() + ", " + (int) d.getZ();
                    sender.sendMessage(Component.text(" • " + wp.name() + " — " + wp.nodeCount()
                            + " nodes → " + dest, NamedTextColor.GRAY));
                }
            }
            case "remove" -> {
                if (args.length < 2) {
                    sender.sendMessage(Component.text("Usage: /wayfinder remove <name>", NamedTextColor.RED));
                    return true;
                }
                if (plugin.waypoints().remove(args[1])) {
                    sender.sendMessage(Component.text("Removed route '" + args[1] + "'.", NamedTextColor.GREEN));
                } else {
                    sender.sendMessage(Component.text("No route named '" + args[1] + "'.", NamedTextColor.RED));
                }
            }
            case "tp" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Only players can teleport.");
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage(Component.text("Usage: /wayfinder tp <name>", NamedTextColor.RED));
                    return true;
                }
                Waypoint wp = plugin.waypoints().get(args[1]);
                if (wp == null || wp.destination() == null) {
                    sender.sendMessage(Component.text("No usable route named '" + args[1] + "'.", NamedTextColor.RED));
                    return true;
                }
                player.teleport(wp.destination());
                sender.sendMessage(Component.text("Teleported to '" + wp.name() + "'.", NamedTextColor.GREEN));
            }
            case "stop" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Only players can be guided.");
                    return true;
                }
                plugin.guides().stopGuiding(player);
                sender.sendMessage(Component.text("Stopped guiding.", NamedTextColor.GRAY));
            }
            case "reload" -> {
                plugin.waypoints().load();
                sender.sendMessage(Component.text("Routes reloaded.", NamedTextColor.GREEN));
            }
            default -> sendHelp(sender);
        }
        return true;
    }

    private void giveWand(Player player) {
        for (ItemStack it : player.getInventory().getContents()) {
            if (WandItem.isWand(plugin, it)) return;
        }
        player.getInventory().addItem(WandItem.create(plugin));
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(Component.text("Wayfinder commands:", NamedTextColor.GOLD));
        sender.sendMessage(Component.text("/wayfinder - get the wand", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/wayfinder new <name> - start building a route", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/wayfinder edit <name> - add more nodes to a route", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/wayfinder done - finish the current route", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("   (wand) right-click = add node, left-click = undo", NamedTextColor.DARK_GRAY));
        sender.sendMessage(Component.text("/wayfinder list - list routes", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/wayfinder remove <name>", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/wayfinder tp <name>", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/wayfinder stop - stop being guided", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/wayfinder reload", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("NPC guide: /npc select, then /trait wayfinder", NamedTextColor.GRAY));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            for (String s : SUBS) {
                if (s.startsWith(args[0].toLowerCase())) out.add(s);
            }
        } else if (args.length == 2 && (args[0].equalsIgnoreCase("remove")
                || args[0].equalsIgnoreCase("tp") || args[0].equalsIgnoreCase("edit"))) {
            for (String n : plugin.waypoints().names()) {
                if (n.toLowerCase().startsWith(args[1].toLowerCase())) out.add(n);
            }
        }
        return out;
    }
}
