package com.mycompany.shotmasterfxml;

public final class LevelConfig {

    private final int maxShots;

    public LevelConfig(int maxShots) {
        this.maxShots = maxShots;
    }

    public int getMaxShots() {
        return maxShots;
    }

    public static LevelConfig forLevel(int level) {
        return new LevelConfig(3);
    }
}
