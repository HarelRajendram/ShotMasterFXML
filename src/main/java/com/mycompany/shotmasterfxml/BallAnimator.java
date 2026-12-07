package com.mycompany.shotmasterfxml;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import javafx.animation.AnimationTimer;
import javafx.scene.Node;
import javafx.scene.effect.MotionBlur;
import javafx.scene.image.ImageView;

public class BallAnimator {

    private static final double GRAVITY = 9.81;
    private static final double METERS_TO_PIXELS = 15;

    private final ImageView ball;
    private final double startX, startY;
    private final double levelWidth, levelHeight;

    private BooleanSupplier stopCondition = () -> false;
    private Runnable onFinished = () -> {};
    private AnimationTimer timer;

    private final List<Node> obstacles = new ArrayList<>();
    private Runnable obstaclesHit = () -> {};

    public BallAnimator(ImageView ball, double startX, double startY,
                        double levelWidth, double levelHeight) {
        this.ball = ball;
        this.startX = startX;
        this.startY = startY;
        this.levelWidth = levelWidth;
        this.levelHeight = levelHeight;
    }

    public void setStopCondition(BooleanSupplier condition) {
        this.stopCondition = condition;
    }

    public void setOnFinished(Runnable callback) {
        this.onFinished = callback;
    }

    public void start(double velocity, double angleDegrees) {
        stop();

        double rad = Math.toRadians(angleDegrees);
        double vx = velocity * Math.cos(rad);
        double vy = velocity * Math.sin(rad);
        long startTime = System.nanoTime();

        MotionBlur blur = new MotionBlur();
        blur.setRadius(10.0);
        blur.setAngle(45.0);

        ball.setLayoutX(startX);
        ball.setLayoutY(startY);
        ball.setRotate(0);
        ball.setEffect(blur);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double t = (now - startTime) / 1_000_000_000.0;

                double x = vx * t;
                double y = vy * t - 0.5 * GRAVITY * t * t;
                double currentVy = vy - GRAVITY * t;

                double screenX = startX + x * METERS_TO_PIXELS;
                double screenY = startY - y * METERS_TO_PIXELS;

                if (t > 0.05 && currentVy < 0 && screenY >= startY) {
                    ball.setLayoutX(screenX);
                    ball.setLayoutY(startY);
                    ball.setEffect(null);
                    finish();
                    return;
                }

                ball.setLayoutX(screenX);
                ball.setLayoutY(screenY);

                double spinDirection = (vx >= 0) ? 1.0 : -1.0;
                double degreesPerSecond = Math.abs(velocity) * 20.0;
                ball.setRotate(t * degreesPerSecond * spinDirection);

                if (stopCondition != null && stopCondition.getAsBoolean()) {
                    ball.setEffect(null);
                    finish();
                    return;
                }

                double ballW = Math.max(1.0, ball.getBoundsInParent().getWidth());
                double ballH = Math.max(1.0, ball.getBoundsInParent().getHeight());
                double maxW = (ball.getScene() != null && ball.getScene().getWidth() > 0)
                        ? ball.getScene().getWidth() : levelWidth;
                double maxH = (ball.getScene() != null && ball.getScene().getHeight() > 0)
                        ? ball.getScene().getHeight() : levelHeight;

                boolean exitedScreen = (screenX + ballW < 0)
                        || (screenX > maxW)
                        || (screenY + ballH < 0)
                        || (screenY > maxH);

                if (exitedScreen) {
                    ball.setEffect(null);
                    stop();
                    reset();
                    if (onFinished != null) {
                        onFinished.run();
                    }
                    return;
                }

                boolean obstacleTouched = false;
                javafx.geometry.Bounds ballBounds = ball.getBoundsInParent();
                for (Node obs : obstacles) {
                    if (obs != null && ballBounds.intersects(obs.getBoundsInParent())) {
                        obstacleTouched = true;
                        break;
                    }
                }

                if (obstacleTouched) {
                    ball.setEffect(null);
                    stop();
                    if (obstaclesHit != null) {
                        obstaclesHit.run();
                    }
                }
            }
        };
        timer.start();
    }

    public void stop() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    public void reset() {
        stop();
        ball.setLayoutX(startX);
        ball.setLayoutY(startY);
        ball.setRotate(0);
        ball.setEffect(null);
    }

    private void finish() {
        stop();
        onFinished.run();
    }

    public void addObstacle(Node obstacle) {
        if (obstacles != null && !obstacles.contains(obstacle)) {
            obstacles.add(obstacle);
        }
    }

    public void setObstacle(Runnable callback) {
        this.obstaclesHit = callback;
    }
}