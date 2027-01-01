package ro.hunternetwork.huntermotd.bukkit;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class HunterMOTDBukkit extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("HunterMOTD Bukkit enabled.");
    }

    @EventHandler
    public void onServerListPing(ServerListPingEvent event) {
        String motd = getConfig().getString("motd", "&c&lHUNTER NETWORK &8| &fSMP &c&lPVP");
        if (motd != null) {
            event.setMotd(color(motd));
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("huntermotd")) {
            return false;
        }
        if (!sender.hasPermission("huntermotd.reload")) {
            sender.sendMessage(color("&cNu ai permisiunea huntermotd.reload."));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            sender.sendMessage(color("&aHunterMOTD: config.yml a fost reincarcat!"));
            return true;
        }
        sender.sendMessage(color("&eFolosire: /huntermotd reload"));
        return true;
    }

    private String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input);
    }
}
