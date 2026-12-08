package com.mycompany.shotmasterfxml;

/**
 * Provides projectile motion formulas for calculating total flight time,
 * horizontal displacement, and maximum height.
 */
public final class Physics {

    public static final double GRAVITY = 9.81;
    public static final double PIXELS_PER_METER = 10.0;

    private Physics() {
    }

    /**
     * Calculates total flight time on level ground in seconds.
     *
     * @param velocity       initial launch speed in meters per second
     * @param angleInDegrees launch angle in degrees above horizontal
     * @return total flight time in seconds
     */
    public static double getTotalTime(double velocity, double angleInDegrees) {
        double angleInRadians = Math.toRadians(angleInDegrees);
        return (2.0 * velocity * Math.sin(angleInRadians)) / GRAVITY;
    }

    /**
     * Calculates horizontal range on level ground in meters.
     *
     * @param velocity       initial launch speed in meters per second
     * @param angleInDegrees launch angle in degrees above horizontal
     * @return horizontal displacement in meters
     */
    public static double getTotalDisplacement(double velocity, double angleInDegrees) {
        double angleInRadians = Math.toRadians(angleInDegrees);
        return (Math.pow(velocity, 2.0) * Math.sin(angleInRadians * 2.0)) / GRAVITY;
    }

    /**
     * Calculates peak vertical height reached during flight in meters.
     *
     * @param velocity       initial launch speed in meters per second
     * @param angleInDegrees launch angle in degrees above horizontal
     * @return maximum height in meters
     */
    public static double getMaxHeight(double velocity, double angleInDegrees) {
        double angleInRadians = Math.toRadians(angleInDegrees);
        return (Math.pow(velocity, 2.0) * Math.pow(Math.sin(angleInRadians), 2.0)) / (2.0 * GRAVITY);
    }
}
