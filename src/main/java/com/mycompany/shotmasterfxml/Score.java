package com.mycompany.shotmasterfxml;

import com.mycompany.shotmasterfxml.Controllers.GameScreenController;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.image.ImageView;

/**
 * Tracks goals scored and detects whether the ball center enters the goal's inner target box.
 */
public class Score {

    private int goalCount = 0;
    private final GameScreenController controller;
    private boolean hasScored = false;

    /**
     * Creates a goal tracker bound to the active game screen controller.
     *
     * @param controller controller providing ball, goal, and HUD label references
     */
    public Score(GameScreenController controller) {
        this.controller = controller;
    }

    /**
     * Checks whether the ball's center lies inside the goal hit box and records the goal once per shot.
     *
     * @return true if the ball is inside the goal target area
     */
    public boolean isAGoal() {
        if (controller == null) {
            return false;
        }

        ImageView ball = controller.getBallSphere();
        ImageView goal = controller.getSoccerGoal();

        if (ball != null && goal != null) {
            Bounds bounds = goal.getBoundsInParent();
            Bounds hitBox = new BoundingBox(
                    bounds.getMinX() + bounds.getWidth() * 0.20,
                    bounds.getMinY() + bounds.getHeight() * 0.18,
                    bounds.getWidth() * 0.60,
                    bounds.getHeight() * 0.66
            );

            Bounds ballBounds = ball.getBoundsInParent();
            double centerX = ballBounds.getMinX() + ballBounds.getWidth() / 2.0;
            double centerY = ballBounds.getMinY() + ballBounds.getHeight() / 2.0;

            if (hitBox.contains(centerX, centerY)) {
                if (!hasScored) {
                    goalCount++;
                    hasScored = true;
                    if (controller.getVictoryLabel() != null) {
                        controller.getVictoryLabel().setText("YOU WIN!!!!!");
                        controller.getVictoryLabel().setVisible(true);
                    }
                    controller.updateGoalLabel(goalCount);
                }
                return true;
            }
        }
        return false;
    }

    /**
     * Resets per-shot scoring state so a new shot can score.
     */
    public void resetShot() {
        hasScored = false;
    }

    /**
     * Returns the total number of goals scored in this session.
     *
     * @return cumulative goal count
     */
    public int getGoalCount() {
        return goalCount;
    }
}
