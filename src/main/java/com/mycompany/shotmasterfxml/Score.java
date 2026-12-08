package com.mycompany.shotmasterfxml;

import com.mycompany.shotmasterfxml.Controllers.GameScreenController;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.image.ImageView;

public class Score {

    private int goalCount = 0;
    private GameScreenController controller;
    private boolean hasScored = false;

    public Score(GameScreenController controller) {
        this.controller = controller;
    }

    public boolean isAGoal() {
        ImageView ball = controller.getBallSphere();
        ImageView goal = controller.getBallSphere1();

        if (ball != null && goal != null) {
            Bounds bounds = goal.getBoundsInParent();
            Bounds hitBox = new BoundingBox(
                    bounds.getMinX() + bounds.getWidth() * 0.20,
                    bounds.getMinY() + bounds.getHeight() * 0.18,
                    bounds.getWidth() * 0.60,
                    bounds.getHeight() * 0.66
            );

            Bounds ballBounds = ball.getBoundsInParent();
            double x = ballBounds.getMinX() + ballBounds.getWidth() / 2.0;
            double y = ballBounds.getMinY() + ballBounds.getHeight() / 2.0;

            if (hitBox.contains(x, y)) {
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

    public void resetShot() {
        hasScored = false;
    }

    public int getGoalCount() {
        return goalCount;
    }
}
