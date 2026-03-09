package me.ezinnovations.ezfluidlimiter.util;

import org.bukkit.Location;

import java.util.Objects;

/**
 * Immutable block-position key for hash-based lookups.
 */
public final class LocationKey {

    private final String world;
    private final int x;
    private final int y;
    private final int z;

    private LocationKey(String world, int x, int y, int z) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static LocationKey from(Location location) {
        return new LocationKey(
                location.getWorld() == null ? "" : location.getWorld().getName(),
                location.getBlockX(),
                location.getBlockY(),
                location.getBlockZ()
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LocationKey that)) {
            return false;
        }
        return x == that.x && y == that.y && z == that.z && Objects.equals(world, that.world);
    }

    @Override
    public int hashCode() {
        return Objects.hash(world, x, y, z);
    }
}
