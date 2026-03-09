package me.ezinnovations.ezfluidlimiter.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Centralized typed access to plugin configuration.
 */
public final class ConfigManager {

    public enum RegionMode {
        WHITELIST,
        BLACKLIST
    }

    private final JavaPlugin plugin;

    private boolean lavaEnabled;
    private int lavaMaxDistance;
    private boolean waterEnabled;
    private int waterMaxDistance;

    private Set<String> activeWorlds;
    private Set<String> ignoredWorlds;

    private boolean worldGuardEnabled;
    private RegionMode worldGuardMode;
    private Set<String> worldGuardRegions;

    private boolean debugEnabled;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        this.lavaEnabled = config.getBoolean("lava.enabled", true);
        this.lavaMaxDistance = Math.max(0, config.getInt("lava.max-distance", 3));

        this.waterEnabled = config.getBoolean("water.enabled", true);
        this.waterMaxDistance = Math.max(0, config.getInt("water.max-distance", 5));

        this.activeWorlds = normalizeList(config.getStringList("active-worlds"));
        this.ignoredWorlds = normalizeList(config.getStringList("ignored-worlds"));

        this.worldGuardEnabled = config.getBoolean("worldguard.enabled", false);
        this.worldGuardMode = parseMode(config.getString("worldguard.mode", "WHITELIST"));
        this.worldGuardRegions = normalizeList(config.getStringList("worldguard.regions"));

        this.debugEnabled = config.getBoolean("debug.enabled", false);
    }

    private RegionMode parseMode(String input) {
        if (input == null) {
            return RegionMode.WHITELIST;
        }

        try {
            return RegionMode.valueOf(input.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            plugin.getLogger().warning("Invalid worldguard.mode in config, defaulting to WHITELIST.");
            return RegionMode.WHITELIST;
        }
    }

    private Set<String> normalizeList(List<String> values) {
        if (values == null || values.isEmpty()) {
            return Collections.emptySet();
        }

        return values.stream()
                .filter(s -> s != null && !s.trim().isEmpty())
                .map(s -> s.toLowerCase(Locale.ROOT))
                .collect(Collectors.toCollection(HashSet::new));
    }

    public boolean isLavaEnabled() {
        return lavaEnabled;
    }

    public int getLavaMaxDistance() {
        return lavaMaxDistance;
    }

    public boolean isWaterEnabled() {
        return waterEnabled;
    }

    public int getWaterMaxDistance() {
        return waterMaxDistance;
    }

    public Set<String> getActiveWorlds() {
        return activeWorlds;
    }

    public Set<String> getIgnoredWorlds() {
        return ignoredWorlds;
    }

    public boolean isWorldGuardEnabled() {
        return worldGuardEnabled;
    }

    public RegionMode getWorldGuardMode() {
        return worldGuardMode;
    }

    public Set<String> getWorldGuardRegions() {
        return worldGuardRegions;
    }

    public boolean isDebugEnabled() {
        return debugEnabled;
    }
}
