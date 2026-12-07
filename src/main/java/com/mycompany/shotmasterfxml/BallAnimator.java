package com.mycompany.shotmasterfxml;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import javafx.animation.AnimationTimer;
import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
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
    
    private final List<Node> obstacles = new ArrayList();
    private Runnable obstaclesHit = () -> {};

    public BallAnimator(ImageView ball, double startX, double startY,
                        double levelWidth, double levelHeight) {
        this.ball = ball;
        this.startX = startX;
        this.startY = startY;
        this.levelWidth = levelWidth;
        this.levelHeight = levelHeight;
    }
    
    public static DropShadow createShadow() {
        DropShadow shadow = new DropShadow();
        shadow.setOffsetX(-10);
        shadow.setOffsetY(10);
        return shadow;
    }

    
    public void setStopCondition(BooleanSupplier condition) { 
        this.stopCondition = condition; }

    public void setOnFinished(Runnable callback) { 
        this.onFinished = callback; }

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

                double x = vx * t;
                double y = vy * t - 0.5 * GRAVITY * t * t;

                double screenX = startX + x * METERS_TO_PIXELS;
                double screenY = startY - y * METERS_TO_PIXELS;

                ball.setLayoutX(screenX);
                ball.setLayoutY(screenY);

                if (stopCondition != null && stopCondition.getAsBoolean()) {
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
                    stop();
                    ball.setEffect(createShadow());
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
        ball.setEffect(createShadow());
        ball.setLayoutX(startX);
        ball.setLayoutY(startY);
    }

    private void finish() {
        stop();
        ball.setEffect(createShadow());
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
