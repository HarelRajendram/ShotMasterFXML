package com.mycompany.shotmasterfxml.Controllers;

import com.mycompany.shotmasterfxml.App;
import com.mycompany.shotmasterfxml.MusicManager;
import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.AnchorPane;

/**
 * Controls the start screen, including background music playback,
 * navigation to level selection, and exiting the application.
 */
public class StartScreenController {

    private static final String START_SCREEN_MUSIC = "/com/mycompany/shotmasterfxml/Sounds/WarHero.mp3";

    @FXML
    private Label titleLabel;
    @FXML
    private Label subTitleLabel;
    @FXML
    private Button playButton;
    @FXML
    private AnchorPane rootPane;
    @FXML
    private Button exitGameButton;
    @FXML
    private TitledPane howToPlayPane;

    /**
     * Initializes the start screen and starts the title music track.
     */
    @FXML
    public void initialize() {
        startStartScreenMusic();
    }

    private void startStartScreenMusic() {
        if (START_SCREEN_MUSIC != null && !START_SCREEN_MUSIC.isBlank()) {
            MusicManager.play(START_SCREEN_MUSIC);
        }
    }

    @FXML
    private void onPlayButtonPressed(ActionEvent event) throws IOException {
        App.setRootAndGetLoader("LevelScreen");
    }

    @FXML
    private void onExitGameButtonPressed(ActionEvent event) {
        MusicManager.stop();
        Platform.exit();
        System.exit(0);
    }
}
