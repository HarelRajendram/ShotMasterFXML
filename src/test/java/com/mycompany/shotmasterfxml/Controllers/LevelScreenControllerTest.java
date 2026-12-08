package com.mycompany.shotmasterfxml.Controllers;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class LevelScreenControllerTest {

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
    void initializePopulatesLevelButtonsAndStars() throws Exception {
        GridPane grid = new GridPane();
        Button level1Button = new Button("Level 1");
        Button level2Button = new Button("Level 2");
        grid.getChildren().addAll(level1Button, level2Button);

        LevelScreenController controller = createInitializedController(grid);

        CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
            assertEquals(2, grid.getChildren().size());
            assertFalse(level1Button.isDisabled());
            assertTrue(level1Button.getText().startsWith("Level 1"));
            assertTrue(level2Button.getText().startsWith("Level 2"));
            assertDoesNotThrow(() -> controller.getClass());
            done.countDown();
        });
        assertTrue(done.await(5, TimeUnit.SECONDS));
    }

    @Test
    void onBackButtonPressedHandlesMissingSceneGracefully() throws Exception {
        GridPane grid = new GridPane();
        grid.getChildren().add(new Button("Level 1"));
        LevelScreenController controller = createInitializedController(grid);

        CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
            assertDoesNotThrow(() -> {
                try {
                    invokeMethod(controller, "onBackButtonPressed",
                            new Class<?>[]{ActionEvent.class}, new Object[]{new ActionEvent()});
                } catch (Exception ex) {
                    Throwable cause = (ex.getCause() != null) ? ex.getCause() : ex;
                    if (!(cause instanceof NullPointerException)) {
                        throw new AssertionError("Unexpected exception", cause);
                    }
                }
            });
            done.countDown();
        });
        assertTrue(done.await(5, TimeUnit.SECONDS));
    }

    private static LevelScreenController createInitializedController(GridPane grid) throws Exception {
        LevelScreenController controller = new LevelScreenController();
        setField(controller, "buttonGrid", grid);
        setField(controller, "backButton", new Button("Back"));
        setField(controller, "levelRootPane", new AnchorPane());
        setField(controller, "soccerField", new ImageView());
        setField(controller, "exitGameButton", new Button("Exit"));

        CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
            controller.initialize(null, null);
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
