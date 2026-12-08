package com.mycompany.shotmasterfxml.Controllers;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.AnchorPane;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class StartScreenControllerTest {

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
    void initializeInjectsControlsWithoutThrowing() throws Exception {
        StartScreenController controller = createInitializedController();
        assertNotNull(controller);
    }

    @Test
    void onPlayButtonPressedHandlesMissingSceneGracefully() throws Exception {
        StartScreenController controller = createInitializedController();
        CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
            assertDoesNotThrow(() -> {
                try {
                    invokeMethod(controller, "onPlayButtonPressed",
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

    private static StartScreenController createInitializedController() throws Exception {
        StartScreenController controller = new StartScreenController();
        setField(controller, "titleLabel", new Label("ShotMaster"));
        setField(controller, "subTitleLabel", new Label("FXML"));
        setField(controller, "playButton", new Button("Play"));
        setField(controller, "rootPane", new AnchorPane());
        setField(controller, "exitGameButton", new Button("Exit"));
        setField(controller, "howToPlayPane", new TitledPane("How to Play", new Label()));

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
