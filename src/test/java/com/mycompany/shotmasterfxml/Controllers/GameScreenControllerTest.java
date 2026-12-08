package com.mycompany.shotmasterfxml.Controllers;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class GameScreenControllerTest {

    @BeforeAll
    static void initJavaFx() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException alreadyStarted) {
            latch.countDown();
        }
        assertTrue(latch.await(5, TimeUnit.SECONDS));
    }

    @Test
    void initializeBindsSlidersAndUpdatesLabels() throws Exception {
        Slider angleSlider = new Slider(0.0, 90.0, 35.0);
        Slider velocitySlider = new Slider(0.0, 50.0, 20.0);
        Label goalLabel = new Label("0");
        Label levelLabel = new Label();

        GameScreenController controller = createInitializedController(
                angleSlider, velocitySlider, goalLabel, levelLabel);

        CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
            controller.updateGoalLabel(3);
            assertEquals("35.00", controller.getAngleTextField().getText());
            assertEquals("20.00", controller.getVelocityTextField().getText());
            assertEquals("3", goalLabel.getText());
            assertEquals("Level 1", levelLabel.getText());
            assertNotNull(controller.getVictoryLabel());
            done.countDown();
        });
        assertTrue(done.await(5, TimeUnit.SECONDS));
    }

    @Test
    void onResetButtonPressedResetsShotCountersAndEnablesStart() throws Exception {
        Slider angleSlider = new Slider(0.0, 90.0, 45.0);
        Slider velocitySlider = new Slider(0.0, 50.0, 25.0);
        Label goalLabel = new Label("0");
        Label levelLabel = new Label();
        Label distanceLabel = new Label("12.34");
        Label timeLabel = new Label("2.50");
        Label heightLabel = new Label("6.10");
        Label shotsLabel = new Label("0 / 3");
        Button startButton = new Button("Start");
        startButton.setDisable(true);

        GameScreenController controller = new GameScreenController();
        setField(controller, "mainContainer", new BorderPane());
        setField(controller, "angleSlider", angleSlider);
        setField(controller, "velocitySlider", velocitySlider);
        setField(controller, "angleTextField", new TextField());
        setField(controller, "velocityTextField", new TextField());
        setField(controller, "distanceLabel", distanceLabel);
        setField(controller, "timeLabel", timeLabel);
        setField(controller, "heightLabel", heightLabel);
        setField(controller, "goalLabel", goalLabel);
        setField(controller, "victoryLabel", new Label());
        setField(controller, "shotsLabel", shotsLabel);
        setField(controller, "summaryLabel", new Label());
        setField(controller, "levelLabel", levelLabel);
        setField(controller, "winOverlay", new VBox());
        setField(controller, "winTitleLabel", new Label());
        setField(controller, "winStarsLabel", new Label());
        setField(controller, "winSummaryLabel", new Label());
        setField(controller, "loseOverlay", new VBox());
        setField(controller, "loseTitleLabel", new Label());
        setField(controller, "loseSummaryLabel", new Label());
        setField(controller, "nextLevelButton", new Button());
        setField(controller, "startButton", startButton);

        CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
            controller.initialize();
            try {
                invokeMethod(controller, "onResetButtonPressed",
                        new Class<?>[]{ActionEvent.class}, new Object[]{new ActionEvent()});
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
            assertEquals("0.00", distanceLabel.getText());
            assertEquals("0.00", timeLabel.getText());
            assertEquals("0.00", heightLabel.getText());
            assertEquals("3 / 3", shotsLabel.getText());
            assertFalse(startButton.isDisabled());
            done.countDown();
        });
        assertTrue(done.await(5, TimeUnit.SECONDS));
    }

    private static GameScreenController createInitializedController(
            Slider angleSlider,
            Slider velocitySlider,
            Label goalLabel,
            Label levelLabel) throws Exception {
        GameScreenController controller = new GameScreenController();
        setField(controller, "mainContainer", new BorderPane());
        setField(controller, "angleSlider", angleSlider);
        setField(controller, "velocitySlider", velocitySlider);
        setField(controller, "angleTextField", new TextField());
        setField(controller, "velocityTextField", new TextField());
        setField(controller, "distanceLabel", new Label("0.00"));
        setField(controller, "timeLabel", new Label("0.00"));
        setField(controller, "heightLabel", new Label("0.00"));
        setField(controller, "goalLabel", goalLabel);
        setField(controller, "victoryLabel", new Label());
        setField(controller, "shotsLabel", new Label("3 / 3"));
        setField(controller, "summaryLabel", new Label());
        setField(controller, "levelLabel", levelLabel);
        setField(controller, "winOverlay", new VBox());
        setField(controller, "winTitleLabel", new Label());
        setField(controller, "winStarsLabel", new Label());
        setField(controller, "winSummaryLabel", new Label());
        setField(controller, "loseOverlay", new VBox());
        setField(controller, "loseTitleLabel", new Label());
        setField(controller, "loseSummaryLabel", new Label());
        setField(controller, "nextLevelButton", new Button());
        setField(controller, "startButton", new Button());

        CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
            controller.initialize();
            done.countDown();
        });
        assertTrue(done.await(5, TimeUnit.SECONDS));
        return controller;
    }

    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static Object invokeMethod(Object target, String methodName, Class<?>[] paramTypes, Object[] args)
            throws Exception {
        Method method = target.getClass().getDeclaredMethod(methodName, paramTypes);
        method.setAccessible(true);
        return method.invoke(target, args);
    }
}
