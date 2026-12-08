package com.mycompany.shotmasterfxml;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main JavaFX entry point for the ShotMasterFXML application
 */
public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        scene = new Scene(loadFXML("StartScreen"), 1500, 1500);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Stops background music when the JavaFX application shuts down
     */
    @Override
    public void stop() {
        MusicManager.stop();
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    /**
     * Replaces the current scene root with the specified FXML view and returns its loader.
     *
     * @param fxml base FXML resource name without the fxml extension
     * @return the FXMLLoader used to load the new root
     * @throws IOException if the target FXML file cannot be loaded
     */
    public static FXMLLoader setRootAndGetLoader(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        scene.setRoot(fxmlLoader.load());
        return fxmlLoader;
    }

    /**
     * Launches the JavaFX application
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch();
    }
}