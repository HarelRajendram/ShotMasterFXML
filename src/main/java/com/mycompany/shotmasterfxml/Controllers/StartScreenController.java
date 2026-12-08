package com.mycompany.shotmasterfxml.Controllers;

import com.mycompany.shotmasterfxml.App;
import java.io.IOException;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.AnchorPane;

public class StartScreenController {
    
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

    @FXML
    private void onPlayButtonPressed(ActionEvent event) throws IOException {
        App.setRootAndGetLoader("LevelScreen");
        
    }
    
    @FXML
    private void onExitGameButtonPressed(ActionEvent event) {
        Platform.exit();
        System.exit(0);
    }
}
