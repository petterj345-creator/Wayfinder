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

import java.util.ArrayList;
import java.util.List;

public final class WayfinderCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBS = List.of("wand", "list", "remove", "tp", "stop", "reload");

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
            player.getInventory().addItem(WandItem.create(plugin));
            player.sendMessage(Component.text("You received the Wayfinder Wand.", NamedTextColor.GOLD));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "list" -> {
                if (plugin.waypoints().all().isEmpty()) {
                    sender.sendMessage(Component.text("No waypoints yet.", NamedTextColor.GRAY));
                    return true;
                }
                sender.sendMessage(Component.text("Waypoints:", NamedTextColor.GOLD));
                for (Waypoint wp : plugin.waypoints().all()) {
                    Location l = wp.location();
                    sender.sendMessage(Component.text(" • " + wp.name() + " ("
                            + l.getWorld().getName() + " " + (int) l.getX() + ", "
                            + (int) l.getY() + ", " + (int) l.getZ() + ")", NamedTextColor.GRAY));
                }
            }
            case "remove" -> {
                if (args.length < 2) {
                    sender.sendMessage(Component.text("Usage: /wayfinder remove <name>", NamedTextColor.RED));
                    return true;
                }
                if (plugin.waypoints().remove(args[1])) {
                    sender.sendMessage(Component.text("Removed '" + args[1] + "'.", NamedTextColor.GREEN));
                } else {
                    sender.sendMessage(Component.text("No waypoint named '" + args[1] + "'.", NamedTextColor.RED));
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
                if (wp == null) {
                    sender.sendMessage(Component.text("No waypoint named '" + args[1] + "'.", NamedTextColor.RED));
                    return true;
                }
                player.teleport(wp.location());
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
                sender.sendMessage(Component.text("Waypoints reloaded.", NamedTextColor.GREEN));
            }
            default -> sendHelp(sender);
        }
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(Component.text("Wayfinder commands:", NamedTextColor.GOLD));
        sender.sendMessage(Component.text("/wayfinder - get the wand", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/wayfinder list - list waypoints", NamedTextColor.GRAY));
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
        } else if (args.length == 2
                && (args[0].equalsIgnoreCase("remove") || args[0].equalsIgnoreCase("tp"))) {
            for (String n : plugin.waypoints().names()) {
                if (n.toLowerCase().startsWith(args[1].toLowerCase())) out.add(n);
            }
        }
        return out;
    }
}
