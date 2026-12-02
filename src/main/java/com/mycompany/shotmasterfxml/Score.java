/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.shotmasterfxml;

import com.mycompany.shotmasterfxml.Controllers.GameScreenController;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.image.ImageView;

/**
 *
 * @author macos
 */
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
                bounds.getMinX() + bounds.getWidth() * 0.25,
                bounds.getMinY() + bounds.getHeight() * 0.20,
                bounds.getWidth() * 0.50,
                bounds.getHeight() * 0.60);
            
            double x = ball.getLayoutX() + ball.getLayoutBounds().getWidth() / 2;
            double y = ball.getLayoutY() + ball.getLayoutBounds().getHeight() / 2;
                
            
            if (hitBox.contains(x, y)) {
                if (!hasScored) {
                    goalCount++;
                    hasScored = true;
                    controller.getVictoryLabel().setText("YOU WIN!!!!!");
                    controller.getVictoryLabel().setVisible(true);
                    controller.updateGoalLabel(goalCount);
                }
                return true;
            }
        }
        return false;
        
    }

    public void resetShot() {
        hasScored = false;
        controller.getVictoryLabel().setText("");
        controller.getVictoryLabel().setVisible(false);
    }

    public int getGoalCount() {
        return goalCount;
    }
}
