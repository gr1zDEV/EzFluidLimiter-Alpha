package me.ezinnovations.ezfluidlimiter;

import me.ezinnovations.ezfluidlimiter.commands.ReloadCommand;
import me.ezinnovations.ezfluidlimiter.config.ConfigManager;
import me.ezinnovations.ezfluidlimiter.listener.FluidListener;
import me.ezinnovations.ezfluidlimiter.worldguard.WorldGuardHook;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main plugin entry point for EZFluidLimiter.
 *
 * This class intentionally only handles startup/shutdown orchestration,
 * dependency wiring, and registration.
 */
public final class EZFluidLimiter extends JavaPlugin {

    private ConfigManager configManager;
    private WorldGuardHook worldGuardHook;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.configManager = new ConfigManager(this);
        this.worldGuardHook = new WorldGuardHook(this);

        getServer().getPluginManager().registerEvents(
                new FluidListener(this, configManager, worldGuardHook),
                this
        );

        PluginCommand command = getCommand("ezfluidlimiter");
        if (command != null) {
            command.setExecutor(new ReloadCommand(configManager, worldGuardHook));
        } else {
            getLogger().severe("Command 'ezfluidlimiter' is missing from plugin.yml");
        }

        getLogger().info("EZFluidLimiter enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("EZFluidLimiter disabled.");
    }
}
