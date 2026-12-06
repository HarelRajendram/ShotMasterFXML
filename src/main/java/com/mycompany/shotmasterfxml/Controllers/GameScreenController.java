package com.mycompany.shotmasterfxml.Controllers;

import com.mycompany.shotmasterfxml.App;
import com.mycompany.shotmasterfxml.BallAnimator;
import com.mycompany.shotmasterfxml.MusicManager;
import com.mycompany.shotmasterfxml.Physics;
import com.mycompany.shotmasterfxml.Score;
import java.io.IOException;
import javafx.animation.Animation;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;


public class GameScreenController {
    
   
    
    private double levelWidth = 800;
    private double levelHeight = 400;
    
    @FXML
    private BorderPane mainContainer;
    @FXML
    private Slider angleSlider;
    @FXML
    private Slider velocitySlider;
    @FXML
    private TextField velocityTextField;
    @FXML
    private TextField angleTextField;
    
    @FXML
    private VBox goalStats;
    @FXML
    private Label distanceLabel;
    @FXML
    private Label timeLabel;
    @FXML
    private Label heightLabel;
    @FXML
    private Label goalLabel;
    @FXML
    private Label victoryLabel;
    
    @FXML
    private Button startButton;
    @FXML
    private Button backButton;

    private Score score;
    @FXML
    private ImageView ballSphere;
    @FXML
    private ImageView soccerNet;
    @FXML
    private Rectangle rectObstacle;

    
    private double angle = 0;
    private double velocity = 0;
    
    private double initialBallX;
    private double initialBallY;
    
    private Line aimLine;
    
    private BallAnimator animator;
            
    
   

    public void initialize() {
        this.score = new Score(this);
        
        angleSlider.valueProperty().addListener((obs, oldValue, newValue) -> {
            angle = newValue.doubleValue();
            updateAimLine();
        });
        
        velocitySlider.valueProperty().addListener((obs, oldValue, newValue) -> {
            velocity = newValue.doubleValue();
            
            if (velocity == 0 && animator != null) {
                animator.stop();
            }
        });
        
        angleTextField.textProperty().bind(angleSlider.valueProperty().asString("%.2f"));
        velocityTextField.textProperty().bind(velocitySlider.valueProperty().asString("%.2f"));
        
        angle = angleSlider.getValue();
        velocity = velocitySlider.getValue();
    }

    public void loadSubScene(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent subView = loader.load();
            
            levelWidth = subView.prefWidth(-1);
            levelHeight = subView.prefHeight(-1);
            
            mainContainer.setCenter(subView); 
            
            ballSphere = (ImageView) subView.lookup("#ballSphere");  
            soccerNet = (ImageView) subView.lookup("#soccerNet");
            
            initialBallX = ballSphere.getLayoutX();
            initialBallY = ballSphere.getLayoutY();

            ballSphere.setEffect(BallAnimator.createShadow());
            animator = new BallAnimator(ballSphere, initialBallX, initialBallY, levelWidth, levelHeight);
            animator.setStopCondition(score::isAGoal);
            
            animator.setOnFinished(() -> startButton.setDisable(false));
            
            if (subView instanceof Pane) {
                Pane pane = (Pane) subView;
                aimLine = new Line();
                aimLine.setStrokeWidth(3.0);
                aimLine.setStroke(Color.web("#38bdf8"));
                aimLine.setMouseTransparent(true);
                pane.getChildren().add(aimLine);
                updateAimLine();
            }
            boolean isLevel12 = fxmlPath != null && fxmlPath.toLowerCase().contains("level12");
            boolean isLevel11 = fxmlPath != null && fxmlPath.toLowerCase().contains("level11");
            Node movingObject = subView.lookup("#rectObstacle");
           
            if(isLevel12) {
            MusicManager.play("/com/mycompany/shotmasterfxml/FinalBoss.mp3");
            
             movingObstacle(movingObject,-140,2.6);
            } else if(isLevel11) {
             movingObstacle(movingObject,-100,2.5);
            MusicManager.play("/com/mycompany/shotmasterfxml/bgm.mp3");
            }
            else {
            MusicManager.play("/com/mycompany/shotmasterfxml/bgm.mp3");
            }
            //Obstacles can be in the shape of rectangles or imported pngs to give more variety to the obstacle design
            
            ImageView image = (ImageView) subView.lookup("#pngObstacle");
            if(image != null) {
                animator.addObstacle(image);
            }
            
             Rectangle obsRect = (Rectangle) subView.lookup("#rectObstacle");
             if(obsRect != null) {
                 animator.addObstacle(obsRect);
             }
             animator.setObstacle(() -> {
             animator.reset();
             startButton.setDisable(false);
             if(aimLine != null) {
                    aimLine.setVisible(true);
                    updateAimLine();
                }
             });
            
        } catch (IOException e) {
            System.err.println("Error loading sub-FXML file: " + fxmlPath);
            e.printStackTrace();
        }
    }

    @FXML
    private void onStartButtonPressed(ActionEvent event) {
        score.resetShot();
        
        System.out.println("Angle = " + angle);
        System.out.println("Velocity = " + velocity);

        double distance = Physics.getTotalDisplacement(this.velocity, this.angle);
        distanceLabel.setText(String.format("%.2f", distance));
        
        double time = Physics.getTotalTime(this.velocity, this.angle);
        timeLabel.setText(String.format("%.2f", time));
        
        double height = Physics.getMaxHeight(this.velocity, this.angle);
        heightLabel.setText(String.format("%.2f", height));
        
        animator.start(velocity, angle);
        startButton.setDisable(true);
        if(aimLine != null) {
            aimLine.setVisible(false);
        }
    }
    
        public void updateGoalLabel(int count) {
            goalLabel.setText(String.valueOf(count));
    }

    @FXML
    private void onBackButtonPressed(ActionEvent event) throws IOException {
        if (animator != null) animator.stop();
            App.setRoot("LevelScreen");
        }
    
    @FXML
    private void onResetButtonPressed(ActionEvent event) throws IOException {
        distanceLabel.setText("0.00");
        timeLabel.setText("0.00");
        heightLabel.setText("0.00");

        score.resetShot();
        animator.reset();

        if(aimLine != null) {
            aimLine.setVisible(true);
            updateAimLine();
        }
        
        startButton.setDisable(false);
    }

    public TextField getVelocityTextField() {
        return velocityTextField;
    }

    public TextField getAngleTextField() {
        return angleTextField;
    }

    public ImageView getBallSphere() {
        return this.ballSphere;
    }

    public ImageView getBallSphere1() {
        return this.soccerNet;
    }
    
    public Label getVictoryLabel() {
        return victoryLabel;
    }
    
    private void updateAimLine() {
        if (aimLine == null || ballSphere == null) {
            return;
    }
    
    double ballWidth = ballSphere.getFitWidth();
    double ballHeight = ballSphere.getFitHeight();
    
    double centerX = initialBallX + ballWidth / 2;
    double HeightY = initialBallY + ballHeight / 2;
    double length = 40.0;
    
    double radians = Math.toRadians(-angle);
    
    aimLine.setStartX(centerX);
    aimLine.setStartY(HeightY);
    
    aimLine.setEndX(centerX + length * Math.cos(radians));
    aimLine.setEndY(HeightY + length * Math.sin(radians));
    
    }
    public void movingObstacle(Node obs,double distance, double durationTime) {
        if(obs != null) {
            TranslateTransition tt = new TranslateTransition(Duration.seconds(durationTime),obs);
            tt.setFromY(0);
            tt.setByY(distance);
            tt.setAutoReverse(true);
            tt.setCycleCount(Animation.INDEFINITE);
            tt.play();
        }
    }
}
