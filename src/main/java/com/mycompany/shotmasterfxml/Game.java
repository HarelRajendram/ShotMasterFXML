package com.mycompany.shotmasterfxml;

/**
 * Stores global game progression: earned stars per level, level unlock status,
 * and summary details from the most recently completed level.
 */
public final class Game {

    public static final int LEVEL_COUNT = 12;

    private static final int[] stars = new int[LEVEL_COUNT + 1];

    private static int lastLevel;
    private static int lastStars;
    private static int lastShots;
    private static double lastDistance;

    private Game() {
    }

    /**
     * Returns the classpath FXML resource path for the specified level number.
     *
     * @param level 1-based level index
     * @return FXML resource path for the level
     */
    public static String levelFxml(int level) {
        return "/com/mycompany/shotmasterfxml/level" + level + ".fxml";
    }

    /**
     * Returns the configuration for a valid level, or {@code null} if invalid.
     *
     * @param level 1-based level index
     * @return level configuration or {@code null}
     */
    public static LevelConfig getConfig(int level) {
        return isValid(level) ? LevelConfig.forLevel(level) : null;
    }

    /**
     * Returns the maximum shots allowed for a level, or {@code 0} if invalid.
     *
     * @param level 1-based level index
     * @return maximum shot count for the level
     */
    public static int getMaxShots(int level) {
        LevelConfig config = getConfig(level);
        return config != null ? config.getMaxShots() : 0;
    }

    /**
     * Returns the highest star rating earned on the given level.
     *
     * @param level 1-based level index
     * @return stars earned (0 if unplayed or invalid)
     */
    public static int getStars(int level) {
        return isValid(level) ? stars[level] : 0;
    }

    /**
     * Returns the sum of best star ratings across all levels.
     *
     * @return total stars collected
     */
    public static int getTotalStars() {
        int total = 0;
        for (int i = 1; i <= LEVEL_COUNT; i++) {
            total += stars[i];
        }
        return total;
    }

    /**
     * Returns whether the given level is playable.
     *
     * @param level 1-based level index
     * @return true if the level is valid and unlocked
     */
    public static boolean isUnlocked(int level) {
        if (!isValid(level)) {
            return false;
        }
        return level == 1 || stars[level - 1] > 0;
    }

    /**
     * Updates the stored star rating for a level if the new rating is higher.
     *
     * @param level       1-based level index
     * @param earnedStars stars achieved on the winning shot
     */
    public static void recordWin(int level, int earnedStars) {
        if (isValid(level) && earnedStars > stars[level]) {
            stars[level] = earnedStars;
        }
    }

    private static boolean isValid(int level) {
        return level >= 1 && level <= LEVEL_COUNT && LevelConfig.forLevel(level) != null;
    }

    /**
     * Records summary statistics for the most recently finished level.
     *
     * @param level          level number finished
     * @param earnedStars    stars earned on the win
     * @param shots          number of shots taken
     * @param distanceMeters horizontal displacement in meters
     */
    public static void setLastResult(int level, int earnedStars, int shots, double distanceMeters) {
        lastLevel = level;
        lastStars = earnedStars;
        lastShots = shots;
        lastDistance = distanceMeters;
    }

    /**
     * Returns the level number from the last recorded result.
     *
     * @return last completed level number
     */
    public static int getLastLevel() {
        return lastLevel;
    }

    /**
     * Returns the star count from the last recorded result.
     *
     * @return stars earned in the last completed level
     */
    public static int getLastStars() {
        return lastStars;
    }

    /**
     * Returns the number of shots used in the last recorded result.
     *
     * @return shots used in the last completed level
     */
    public static int getLastShots() {
        return lastShots;
    }

    /**
     * Returns the shot displacement in meters from the last recorded result.
     *
     * @return distance in meters
     */
    public static double getLastDistance() {
        return lastDistance;
    }
}
