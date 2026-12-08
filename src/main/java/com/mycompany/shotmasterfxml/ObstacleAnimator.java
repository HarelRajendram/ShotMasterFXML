package com.mycompany.shotmasterfxml;

import java.util.ArrayList;
import java.util.List;
import javafx.animation.Animation;
import javafx.animation.AnimationTimer;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.util.Duration;

public class ObstacleAnimator {

    private final List<TranslateTransition> translateTransitions = new ArrayList<>();
    private final List<RotateTransition> rotateTransitions = new ArrayList<>();
    private final List<AnimationTimer> orbitTimers = new ArrayList<>();
    private final List<Node> animatedNodes = new ArrayList<>();

    public void moveVertical(Node obstacle, double distanceY, double durationSeconds) {
        if (obstacle != null && obstacle.isVisible()) {
            registerNode(obstacle);
            TranslateTransition transition = new TranslateTransition(Duration.seconds(durationSeconds), obstacle);
            transition.setFromY(0.0);
            transition.setByY(distanceY);
            transition.setAutoReverse(true);
            transition.setCycleCount(Animation.INDEFINITE);
            transition.play();
            translateTransitions.add(transition);
        }
    }

    public void moveGoalPlatformVertical(Node goalNode, Node platformNode, double distanceY, double durationSeconds) {
        if (goalNode != null && platformNode != null && platformNode.isVisible()) {
            registerNode(platformNode);
            registerNode(goalNode);

            TranslateTransition platformTransition = new TranslateTransition(Duration.seconds(durationSeconds), platformNode);
            platformTransition.setFromY(0.0);
            platformTransition.setByY(distanceY);
            platformTransition.setAutoReverse(true);
            platformTransition.setCycleCount(Animation.INDEFINITE);
            platformTransition.play();
            translateTransitions.add(platformTransition);

            TranslateTransition goalTransition = new TranslateTransition(Duration.seconds(durationSeconds), goalNode);
            goalTransition.setFromY(0.0);
            goalTransition.setByY(distanceY);
            goalTransition.setAutoReverse(true);
            goalTransition.setCycleCount(Animation.INDEFINITE);
            goalTransition.play();
            translateTransitions.add(goalTransition);
        }
    }

    public void moveGoalPlatformHorizontal(Node goalNode, Node platformNode, double distanceX, double durationSeconds) {
        if (goalNode != null && platformNode != null && platformNode.isVisible()) {
            registerNode(platformNode);
            registerNode(goalNode);

            TranslateTransition platformTransition = new TranslateTransition(Duration.seconds(durationSeconds), platformNode);
            platformTransition.setFromX(0.0);
            platformTransition.setByX(distanceX);
            platformTransition.setAutoReverse(true);
            platformTransition.setCycleCount(Animation.INDEFINITE);
            platformTransition.play();
            translateTransitions.add(platformTransition);

            TranslateTransition goalTransition = new TranslateTransition(Duration.seconds(durationSeconds), goalNode);
            goalTransition.setFromX(0.0);
            goalTransition.setByX(distanceX);
            goalTransition.setAutoReverse(true);
            goalTransition.setCycleCount(Animation.INDEFINITE);
            goalTransition.play();
            translateTransitions.add(goalTransition);
        }
    }

    public void moveGoalPlatformCircular(
            Node goalNode,
            Node platformNode,
            double radiusX,
            double radiusY,
            double periodSeconds) {
        if (goalNode != null && platformNode != null && platformNode.isVisible()) {
            registerNode(platformNode);
            registerNode(goalNode);

            final long startNanoTime = System.nanoTime();
            AnimationTimer orbitTimer = new AnimationTimer() {
                @Override
                public void handle(long now) {
                    double elapsedSeconds = (now - startNanoTime) / 1_000_000_000.0;
                    double angularSpeed = (2.0 * Math.PI) / periodSeconds;
                    double offsetX = Math.cos(elapsedSeconds * angularSpeed) * radiusX - radiusX;
                    double offsetY = Math.sin(elapsedSeconds * angularSpeed) * radiusY;

                    platformNode.setTranslateX(offsetX);
                    platformNode.setTranslateY(offsetY);
                    goalNode.setTranslateX(offsetX);
                    goalNode.setTranslateY(offsetY);
                }
            };
            orbitTimer.start();
            orbitTimers.add(orbitTimer);
        }
    }

    public void rotateObstacle(Node obstacle, double secondsPerRevolution) {
        if (obstacle != null && obstacle.isVisible()) {
            registerNode(obstacle);
            RotateTransition transition = new RotateTransition(Duration.seconds(secondsPerRevolution), obstacle);
            transition.setFromAngle(0.0);
            transition.setToAngle(360.0);
            transition.setCycleCount(Animation.INDEFINITE);
            transition.play();
            rotateTransitions.add(transition);
        }
    }

    public void stopAll() {
        for (TranslateTransition transition : translateTransitions) {
            if (transition != null) {
                transition.stop();
            }
        }
        
        translateTransitions.clear();

        for (RotateTransition transition : rotateTransitions) {
            if (transition != null) {
                transition.stop();
            }
        }
        
        rotateTransitions.clear();

        for (AnimationTimer timer : orbitTimers) {
            if (timer != null) {
                timer.stop();
            }
        }
        
        orbitTimers.clear();

        for (Node node : animatedNodes) {
            if (node != null) {
                node.setTranslateX(0.0);
                node.setTranslateY(0.0);
                node.setRotate(0.0);
            }
        }
        
        animatedNodes.clear();
    }

    private void registerNode(Node node) {
        if (!animatedNodes.contains(node)) {
            animatedNodes.add(node);
        }
    }
}