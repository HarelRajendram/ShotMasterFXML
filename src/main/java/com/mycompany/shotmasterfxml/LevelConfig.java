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
        switch (level) {
            case 4:
            case 5:
                return new LevelConfig(4);
            case 10:
            case 11:
            case 12:
                return new LevelConfig(2);
            default:
                return new LevelConfig(3);
        }
    }
}