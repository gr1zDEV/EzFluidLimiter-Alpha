package me.ezinnovations.ezfluidlimiter.worldguard;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import me.ezinnovations.ezfluidlimiter.config.ConfigManager;
import org.bukkit.Location;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;

/**
 * Optional WorldGuard integration.
 */
public final class WorldGuardHook {

    private final JavaPlugin plugin;
    private boolean worldGuardPresent;

    public WorldGuardHook(JavaPlugin plugin) {
        this.plugin = plugin;
        reloadState();
    }

    public void reloadState() {
        Plugin installed = plugin.getServer().getPluginManager().getPlugin("WorldGuard");
        this.worldGuardPresent = installed instanceof WorldGuardPlugin && installed.isEnabled();

        if (worldGuardPresent) {
            plugin.getLogger().info("WorldGuard detected. Region support enabled when configured.");
        }
    }

    public boolean isAllowedByRegion(ConfigManager configManager, Location location) {
        if (!configManager.isWorldGuardEnabled()) {
            return true;
        }

        if (!worldGuardPresent) {
            return true;
        }

        Set<String> configuredRegions = configManager.getWorldGuardRegions();
        if (configuredRegions.isEmpty()) {
            // Empty region list means no restriction by regions.
            return true;
        }

        ApplicableRegionSet regionSet = WorldGuard.getInstance()
                .getPlatform()
                .getRegionContainer()
                .createQuery()
                .getApplicableRegions(BukkitAdapter.adapt(location));

        boolean insideConfiguredRegion = false;
        for (ProtectedRegion region : regionSet) {
            if (configuredRegions.contains(region.getId().toLowerCase())) {
                insideConfiguredRegion = true;
                break;
            }
        }

        return switch (configManager.getWorldGuardMode()) {
            case WHITELIST -> insideConfiguredRegion;
            case BLACKLIST -> !insideConfiguredRegion;
        };
    }
}
