package com.mycompany.shotmasterfxml.Controllers;

import com.mycompany.shotmasterfxml.App;
import com.mycompany.shotmasterfxml.Game;
import com.mycompany.shotmasterfxml.MusicManager;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;

/**
 * Controls the level selection screen, including level unlock and star states,
 * navigation to gameplay or the start screen, and screen audio.
 */
public class LevelScreenController implements Initializable {

    private static final String LEVEL_SELECT_MUSIC = "/com/mycompany/shotmasterfxml/Sounds/noPole.mp3";

    private final List<Button> buttons = new ArrayList<>();

    @FXML
    private GridPane buttonGrid;
    @FXML
    private Button backButton;
    @FXML
    private AnchorPane levelRootPane;
    @FXML
    private ImageView soccerField;
    @FXML
    private Button exitGameButton;

    /**
     * Initializes level select music and configures level buttons with unlock status,
     * star ratings, and click handlers.
     *
     * @param url location used to resolve relative paths for the root object else null
     * @param rb  resources used to localize the root object or else null
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        startLevelSelectMusic();

        for (Node node : buttonGrid.getChildren()) {
            if (node instanceof Button) {
                buttons.add((Button) node);
            }
        }

        for (Button button : buttons) {
            int level = parseLevelNumber(button.getText());
            boolean unlocked = Game.isUnlocked(level);
            button.setDisable(!unlocked);

            int earned = Game.getStars(level);
            String starsVisual = "★".repeat(Math.max(0, earned)) + "☆".repeat(Math.max(0, 3 - earned));
            if (earned > 0) {
                button.setText("Level " + level + "\n" + starsVisual + " (" + earned + "/3)");
                button.setStyle("-fx-background-color: white; -fx-text-fill: black; -fx-background-radius: 10px;");
            } else {
                button.setText("Level " + level + "\n☆☆☆");
            }

            button.setOnAction(event -> openLevel(level));
        }
    }

    private void startLevelSelectMusic() {
        if (LEVEL_SELECT_MUSIC != null && !LEVEL_SELECT_MUSIC.isBlank()) {
            MusicManager.play(LEVEL_SELECT_MUSIC);
        }
    }

    private void openLevel(int level) {
        try {
            FXMLLoader loader = App.setRootAndGetLoader("GameScreen");
            GameScreenController gameController = loader.getController();
            gameController.loadLevel(level);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private int parseLevelNumber(String text) {
        if (text == null) {
            return 1;
        }
        String digits = text.replaceAll("\\D+", "");
        if (digits.isEmpty()) {
            return 1;
        }
        return Integer.parseInt(digits);
    }

    @FXML
    private void onBackButtonPressed(ActionEvent event) throws IOException {
        App.setRootAndGetLoader("StartScreen");
    }

    @FXML
    private void onExitGameButtonPressed(ActionEvent event) {
        MusicManager.stop();
        Platform.exit();
        System.exit(0);
    }
}
