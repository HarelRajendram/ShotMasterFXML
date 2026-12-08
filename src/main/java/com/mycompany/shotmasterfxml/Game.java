package com.mycompany.shotmasterfxml;

/**
 * Global game: stars per level, which levels are unlocked,
 * and the result of the last finished level
 */
public final class Game {

    public static final int LEVEL_COUNT = 12;

    private static final int[] stars = new int[LEVEL_COUNT + 2];

    private static int lastLevel;
    private static int lastStars;
    private static int lastShots;
    private static double lastDistance;

    private Game() {}

    public static String levelFxml(int level) {
        return "/com/mycompany/shotmasterfxml/level" + level + ".fxml";
    }

    public static LevelConfig getConfig(int level) {
        return isValid(level) ? LevelConfig.forLevel(level) : null;
    }

   public static int getMaxShots(int level) {
    LevelConfig config = getConfig(level);
    return config != null ? config.getMaxShots() : 0;
} 

    public static int getStars(int level) {
        return isValid(level) ? stars[level] : 0;
    }

    public static int getTotalStars() {
        int total = 0;
        for (int i = 1; i <= LEVEL_COUNT; i++) total += stars[i];
        return total;
    }

    public static boolean isUnlocked(int level) {
        if (!isValid(level)) return false;
//        return level == 1 || stars[level - 1] > 0;
        return true;
    }

    public static void recordWin(int level, int earnedStars) {
        if (isValid(level) && earnedStars > stars[level]) {
            stars[level] = earnedStars;
        }
    }

    private static boolean isValid(int level) {
        return level >= 1 && level <= LEVEL_COUNT && LevelConfig.forLevel(level) != null;
    }

    public static void setLastResult(int level, int earnedStars, int shots, double distanceMeters) {
        lastLevel = level;
        lastStars = earnedStars;
        lastShots = shots;
        lastDistance = distanceMeters;
    }

    public static int getLastLevel() {
        return lastLevel;
    }

    public static int getLastStars() {
        return lastStars;
    }

    public static int getLastShots() {
        return lastShots;
    }

    public static double getLastDistance() {
        return lastDistance;
    }
}
