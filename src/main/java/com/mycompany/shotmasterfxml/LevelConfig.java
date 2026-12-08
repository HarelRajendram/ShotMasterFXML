package com.mycompany.shotmasterfxml;

/**
 * Holds configuration settings for a game level, such as the maximum shots allowed.
 */
public final class LevelConfig {

    private final int maxShots;

    /**
     * Creates a level configuration with the specified shot limit.
     *
     * @param maxShots maximum number of shots allowed for the level
     */
    public LevelConfig(int maxShots) {
        this.maxShots = maxShots;
    }

    /**
     * Returns the maximum number of shots allowed for this level.
     *
     * @return maximum shot count
     */
    public int getMaxShots() {
        return maxShots;
    }

    /**
     * Returns the configuration for the given level number.
     *
     * @param level 1-based level index
     * @return level configuration instance
     */
    public static LevelConfig forLevel(int level) {
        return new LevelConfig(3);
    }
}
