package com.mycompany.shotmasterfxml;

import java.util.function.BooleanSupplier;
import javafx.animation.AnimationTimer;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.MotionBlur;
import javafx.scene.image.ImageView;

public class BallAnimator {

    private static final double GRAVITY = 9.81;
    private static final double METERS_TO_PIXELS = 10;

    private final ImageView ball;
    private final double startX, startY;
    private final double levelWidth, levelHeight;

    private double windAccelX = 0; // m/s^2, positive = pushes right
    private BooleanSupplier stopCondition = () -> false;
    private Runnable onFinished = () -> {};
    private AnimationTimer timer;

    public BallAnimator(ImageView ball, double startX, double startY,
                        double levelWidth, double levelHeight) {
        this.ball = ball;
        this.startX = startX;
        this.startY = startY;
        this.levelWidth = levelWidth;
        this.levelHeight = levelHeight;
    }

    // shared effect, replaces your 3 copy-pasted DropShadows
    public static DropShadow createShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setOffsetX(-10);
        shadow.setOffsetY(10);
        return shadow;
    }

    public void setWindAcceleration(double ax) { this.windAccelX = ax; }

    /** Return true from this to end the shot early (e.g. score::isAGoal). */
    public void setStopCondition(BooleanSupplier condition) { this.stopCondition = condition; }

    public void setOnFinished(Runnable callback) { this.onFinished = callback; }

    public void start(double velocity, double angleDegrees) {
        stop();

        double rad = Math.toRadians(angleDegrees);
        double vx = velocity * Math.cos(rad);
        double vy = velocity * Math.sin(rad);
        long startTime = System.nanoTime();

        MotionBlur blur = new MotionBlur();
        blur.setRadius(10.0);
        blur.setAngle(45.0);
        blur.setInput(createShadow());

        ball.setLayoutX(startX);
        ball.setLayoutY(startY);
        ball.setEffect(blur);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double t = (now - startTime) / 1_000_000_000.0;

                double x = vx * t + 0.5 * windAccelX * t * t;
                double y = vy * t - 0.5 * GRAVITY * t * t;

                double screenX = startX + x * METERS_TO_PIXELS;
                double screenY = startY - y * METERS_TO_PIXELS;

                ball.setLayoutX(screenX);
                ball.setLayoutY(screenY);

                boolean outOfBounds = screenX >= levelWidth + 60 || screenX <= -50
                        || screenY <= -500 || screenY >= levelHeight + 80;

                if (stopCondition.getAsBoolean() || outOfBounds) {
                    finish();
                }
            }
        };
        timer.start();
    }

    /** Halts the animation without firing onFinished. */
    public void stop() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    /** Stops and puts the ball back at the start. */
    public void reset() {
        stop();
        ball.setEffect(createShadow());
        ball.setLayoutX(startX);
        ball.setLayoutY(startY);
    }

    private void finish() {
        stop();
        ball.setEffect(createShadow());
        onFinished.run();
    }
}