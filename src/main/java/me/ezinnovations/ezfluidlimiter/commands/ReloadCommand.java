package me.ezinnovations.ezfluidlimiter.commands;

import me.ezinnovations.ezfluidlimiter.config.ConfigManager;
import me.ezinnovations.ezfluidlimiter.worldguard.WorldGuardHook;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

/**
 * Handles /ezfluidlimiter reload.
 */
public final class ReloadCommand implements CommandExecutor {

    private static final String ADMIN_PERMISSION = "ezfluidlimiter.admin";

    private final ConfigManager configManager;
    private final WorldGuardHook worldGuardHook;

    public ReloadCommand(ConfigManager configManager, WorldGuardHook worldGuardHook) {
        this.configManager = configManager;
        this.worldGuardHook = worldGuardHook;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(ADMIN_PERMISSION)) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
            return true;
        }

        if (args.length != 1 || !args[0].equalsIgnoreCase("reload")) {
            sender.sendMessage(ChatColor.YELLOW + "Usage: /" + label + " reload");
            return true;
        }

        configManager.reload();
        worldGuardHook.reloadState();

        sender.sendMessage(ChatColor.GREEN + "EZFluidLimiter configuration reloaded.");
        return true;
    }
}
