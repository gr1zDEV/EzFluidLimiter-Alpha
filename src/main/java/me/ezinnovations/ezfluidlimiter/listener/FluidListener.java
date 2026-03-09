package me.ezinnovations.ezfluidlimiter.listener;

import me.ezinnovations.ezfluidlimiter.config.ConfigManager;
import me.ezinnovations.ezfluidlimiter.util.LocationKey;
import me.ezinnovations.ezfluidlimiter.worldguard.WorldGuardHook;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Levelled;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles fluid spread limiting using BlockFromToEvent with constant-time checks.
 */
public final class FluidListener implements Listener {

    private static final String PERMISSION_BYPASS_LAVA = "ezfluidlimiter.bypass.lava";
    private static final String PERMISSION_BYPASS_WATER = "ezfluidlimiter.bypass.water";

    private final JavaPlugin plugin;
    private final ConfigManager configManager;
    private final WorldGuardHook worldGuardHook;

    private final Set<LocationKey> bypassFluidSources = ConcurrentHashMap.newKeySet();

    public FluidListener(JavaPlugin plugin, ConfigManager configManager, WorldGuardHook worldGuardHook) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.worldGuardHook = worldGuardHook;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        Material bucket = event.getBucket();
        boolean isLava = bucket == Material.LAVA_BUCKET;
        boolean isWater = bucket == Material.WATER_BUCKET;

        if (!isLava && !isWater) {
            return;
        }

        Player player = event.getPlayer();
        if (isLava && !player.hasPermission(PERMISSION_BYPASS_LAVA)) {
            return;
        }
        if (isWater && !player.hasPermission(PERMISSION_BYPASS_WATER)) {
            return;
        }

        Block sourceBlock = event.getBlockClicked().getRelative(event.getBlockFace());
        bypassFluidSources.add(LocationKey.from(sourceBlock.getLocation()));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFluidSpread(BlockFromToEvent event) {
        Block from = event.getBlock();
        Material type = from.getType();

        if (type != Material.WATER && type != Material.LAVA) {
            return;
        }

        String worldName = from.getWorld().getName().toLowerCase();
        if (!isWorldAllowed(worldName)) {
            return;
        }

        Location fromLocation = from.getLocation();
        if (!worldGuardHook.isAllowedByRegion(configManager, fromLocation)) {
            return;
        }

        if (bypassFluidSources.contains(LocationKey.from(fromLocation))) {
            return;
        }

        final boolean isLava = type == Material.LAVA;
        if (isLava && !configManager.isLavaEnabled()) {
            return;
        }
        if (!isLava && !configManager.isWaterEnabled()) {
            return;
        }

        int maxDistance = isLava ? configManager.getLavaMaxDistance() : configManager.getWaterMaxDistance();
        if (maxDistance < 0) {
            return;
        }

        BlockData blockData = from.getBlockData();
        if (!(blockData instanceof Levelled levelled)) {
            return;
        }

        // For fluid blocks, level 0 is a source block and 1-7 are increasing spread distance.
        // The lower 3 bits represent lateral spread distance in a lightweight, constant-time way.
        int distance = levelled.getLevel() & 0x7;
        if (distance >= maxDistance) {
            event.setCancelled(true);
            if (configManager.isDebugEnabled()) {
                plugin.getLogger().info(String.format(
                        "Cancelled %s flow at %s (%d, %d, %d)",
                        isLava ? "lava" : "water",
                        from.getWorld().getName(),
                        from.getX(),
                        from.getY(),
                        from.getZ()
                ));
            }
        }
    }

    private boolean isWorldAllowed(String worldNameLowerCase) {
        if (configManager.getIgnoredWorlds().contains(worldNameLowerCase)) {
            return false;
        }

        Set<String> activeWorlds = configManager.getActiveWorlds();
        if (activeWorlds.isEmpty()) {
            return true;
        }

        return activeWorlds.contains(worldNameLowerCase);
    }
}
