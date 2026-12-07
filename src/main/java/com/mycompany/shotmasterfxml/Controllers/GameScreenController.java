package com.mycompany.shotmasterfxml.Controllers;

import com.mycompany.shotmasterfxml.App;
import com.mycompany.shotmasterfxml.BallAnimator;
import com.mycompany.shotmasterfxml.Game;
import com.mycompany.shotmasterfxml.LevelConfig;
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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class GameScreenController {

    private double levelWidth = 800;
    private double levelHeight = 400;

    private int currentLevel = 1;
    private int maxShots = 3;
    private int shotsUsed = 0;
    private boolean levelWon = false;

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
    private Label shotsLabel;
    @FXML
    private Label summaryLabel;

    @FXML
    private VBox winOverlay;
    @FXML
    private Label winTitleLabel;
    @FXML
    private Label winStarsLabel;
    @FXML
    private Label winSummaryLabel;

    @FXML
    private VBox loseOverlay;
    @FXML
    private Label loseTitleLabel;
    @FXML
    private Label loseSummaryLabel;
    @FXML
    private Button loseRestartButton;
    @FXML
    private Button loseMenuButton;

    @FXML
    private Button restartLevelButton;
    @FXML
    private Button nextLevelButton;
    @FXML
    private Button startButton;
    @FXML
    private Button backButton;
    @FXML
    private Button resetButton;

    private ImageView ballSphere;
    private ImageView soccerNet;

    private double angle = 0;
    private double velocity = 0;

    private double initialBallX;
    private double initialBallY;

    private Line aimLine;
    private BallAnimator animator;
    private StackPane centerStack;
    private Score score;

    public void initialize() {
        this.score = new Score(this);

        centerStack = new StackPane();
        if (winOverlay != null) {
            centerStack.getChildren().add(winOverlay);
        }
        if (loseOverlay != null) {
            centerStack.getChildren().add(loseOverlay);
        }
        mainContainer.setCenter(centerStack);
        hideOverlays();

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

    public void loadLevel(int level) {
        this.currentLevel = level;
        this.shotsUsed = 0;
        this.levelWon = false;

        LevelConfig config = Game.getConfig(level);
        this.maxShots = (config != null) ? config.getMaxShots() : 3;
        updateShotsLabel();
        hideOverlays();

        if (victoryLabel != null) {
            victoryLabel.setText("");
            victoryLabel.setVisible(false);
        }

        if (summaryLabel != null) {
            summaryLabel.setText("");
            summaryLabel.setVisible(false);
        }

        if (startButton != null) {
            startButton.setDisable(false);
        }

        loadSubScene(Game.levelFxml(level));
    }

    public void loadSubScene(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent subView = loader.load();

            levelWidth = subView.prefWidth(-1);
            levelHeight = subView.prefHeight(-1);

            if (centerStack != null) {
                centerStack.getChildren().setAll(subView);
                if (winOverlay != null) {
                    centerStack.getChildren().add(winOverlay);
                }
                if (loseOverlay != null) {
                    centerStack.getChildren().add(loseOverlay);
                }

                Rectangle stackClip = new Rectangle();
                stackClip.widthProperty().bind(centerStack.widthProperty());
                stackClip.heightProperty().bind(centerStack.heightProperty());
                centerStack.setClip(stackClip);
            } else {
                mainContainer.setCenter(subView);
            }

            if (subView instanceof javafx.scene.layout.Region && centerStack != null) {
                javafx.scene.layout.Region subRegion = (javafx.scene.layout.Region) subView;
                subRegion.setMinSize(0, 0);
                subRegion.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            }

            ImageView topBg = (ImageView) subView.lookup("#topBgImage");
            Rectangle bottomGrass = (Rectangle) subView.lookup("#bottomGrassRect");

            if (centerStack != null && topBg != null && bottomGrass != null) {
                topBg.fitWidthProperty().unbind();
                topBg.fitHeightProperty().unbind();
                topBg.fitWidthProperty().bind(centerStack.widthProperty());
                topBg.fitHeightProperty().bind(centerStack.heightProperty().multiply(0.75));

                bottomGrass.widthProperty().unbind();
                bottomGrass.heightProperty().unbind();
                bottomGrass.widthProperty().bind(centerStack.widthProperty());
                bottomGrass.heightProperty().bind(centerStack.heightProperty().multiply(0.25));
            }

            ballSphere = (ImageView) subView.lookup("#ballSphere");
            if (ballSphere != null) {
                ballSphere.setManaged(false);
                initialBallX = ballSphere.getLayoutX();
                initialBallY = ballSphere.getLayoutY();
            }

            soccerNet = (ImageView) subView.lookup("#soccerNet");

            if (ballSphere != null) {
                animator = new BallAnimator(ballSphere, initialBallX, initialBallY, levelWidth, levelHeight);
                animator.setStopCondition(score::isAGoal);

                animator.setOnFinished(() -> {
                    double distance = Physics.getTotalDisplacement(this.velocity, this.angle);
                    handleShotFinished(distance);
                    animator.reset();
                    if (aimLine != null) {
                        aimLine.setVisible(true);
                        updateAimLine();
                    }
                });
            }

            if (subView instanceof Pane) {
                Pane pane = (Pane) subView;
                aimLine = new Line();
                aimLine.setStrokeWidth(3.0);
                aimLine.setStroke(Color.web("#38bdf8"));
                aimLine.setMouseTransparent(true);
                aimLine.setManaged(false);
                pane.getChildren().add(aimLine);
                updateAimLine();
            }

            boolean isLevel12 = fxmlPath != null && fxmlPath.toLowerCase().contains("level12");
            boolean isLevel11 = fxmlPath != null && fxmlPath.toLowerCase().contains("level11");

            Node movingObject1 = subView.lookup("#rectObstacle");
            Node movingObject2 = subView.lookup("#rectObstacle1");
            Node movingObject3 = subView.lookup("#rectObstacle2");
            Node movingGoal = subView.lookup("#soccerNet");

            if (isLevel12) {
                MusicManager.play("/com/mycompany/shotmasterfxml/FinalBoss.mp3");
                movingObstacle(movingObject1, -190, 3);
                movingObstacle(movingObject2, -200, 3);
                movingObstacle(movingObject3, -100, 2);
                movingObstacle(movingGoal, -60, 6);
            } else if (isLevel11) {
                movingObstacle(movingObject1, -100, 2.5);
                MusicManager.play("/com/mycompany/shotmasterfxml/bgm.mp3");
            } else {
                MusicManager.play("/com/mycompany/shotmasterfxml/bgm.mp3");
            }

            if (animator != null) {
                ImageView image = (ImageView) subView.lookup("#pngObstacle");
                if (image != null) {
                    animator.addObstacle(image);
                }

                Rectangle obsRect1 = (Rectangle) subView.lookup("#rectObstacle");
                Rectangle obsRect2 = (Rectangle) subView.lookup("#rectObstacle1");
                Rectangle obsRect3 = (Rectangle) subView.lookup("#rectObstacle2");

                if (obsRect1 != null) {
                    animator.addObstacle(obsRect1);
                }
                if (obsRect2 != null) {
                    animator.addObstacle(obsRect2);
                }
                if (obsRect3 != null) {
                    animator.addObstacle(obsRect3);
                }

                animator.setObstacle(() -> {
                    animator.reset();
                    handleShotFinished(Physics.getTotalDisplacement(this.velocity, this.angle));
                });
            }

        } catch (IOException e) {
            System.err.println("Error loading sub-FXML file: " + fxmlPath);
            e.printStackTrace();
        }
    }

    @FXML
    private void onStartButtonPressed(ActionEvent event) {
        if (levelWon || shotsUsed >= maxShots) {
            return;
        }

        shotsUsed++;
        updateShotsLabel();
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
        if (aimLine != null) {
            aimLine.setVisible(false);
        }
    }

    private void handleShotFinished(double distanceMeters) {
        if (score.isAGoal()) {
            levelWon = true;
            int earnedStars = calculateStars(shotsUsed, maxShots);
            Game.recordWin(currentLevel, earnedStars);
            Game.setLastResult(currentLevel, earnedStars, shotsUsed, distanceMeters);

            victoryLabel.setText("YOU WIN! (" + earnedStars + "★)");
            victoryLabel.setVisible(true);
            startButton.setDisable(true);
            if (aimLine != null) {
                aimLine.setVisible(false);
            }
            showWinOverlay();
            return;
        }

        if (shotsUsed >= maxShots) {
            startButton.setDisable(true);
            victoryLabel.setText("OUT OF SHOTS");
            victoryLabel.setVisible(true);
            if (aimLine != null) {
                aimLine.setVisible(false);
            }
            showLoseOverlay();
        } else {
            startButton.setDisable(false);
            if (aimLine != null) {
                aimLine.setVisible(true);
                updateAimLine();
            }
        }
    }

    private void showWinOverlay() {
        if (winOverlay == null) {
            return;
        }
        if (winTitleLabel != null) {
            winTitleLabel.setText("Level " + Game.getLastLevel() + " Complete!");
        }
        if (winStarsLabel != null) {
            winStarsLabel.setText("Stars: " + Game.getLastStars() + " ★");
        }
        if (winSummaryLabel != null) {
            winSummaryLabel.setText("Shots: " + Game.getLastShots()
                    + " | Distance: " + String.format("%.2f", Game.getLastDistance()) + "m");
        }
        if (nextLevelButton != null) {
            nextLevelButton.setDisable(currentLevel >= Game.LEVEL_COUNT);
        }
        winOverlay.setVisible(true);
        winOverlay.setManaged(true);
        winOverlay.toFront();
    }

    private void showLoseOverlay() {
        if (loseOverlay == null) {
            return;
        }
        if (loseTitleLabel != null) {
            loseTitleLabel.setText("Out of Shots!");
        }
        if (loseSummaryLabel != null) {
            loseSummaryLabel.setText("Level " + currentLevel + " — Used " + shotsUsed + " / " + maxShots + " shots.");
        }
        loseOverlay.setVisible(true);
        loseOverlay.setManaged(true);
        loseOverlay.toFront();
    }

    private void hideOverlays() {
        if (winOverlay != null) {
            winOverlay.setVisible(false);
            winOverlay.setManaged(false);
        }
        if (loseOverlay != null) {
            loseOverlay.setVisible(false);
            loseOverlay.setManaged(false);
        }
    }

    private void updateShotsLabel() {
        if (shotsLabel != null) {
            int remaining = Math.max(0, maxShots - shotsUsed);
            shotsLabel.setText(remaining + " / " + maxShots);
        }
    }

    public void updateGoalLabel(int count) {
        goalLabel.setText(String.valueOf(count));
    }

    private int calculateStars(int used, int limit) {
        if (used <= 1) {
            return 3;
        }
        if (used < limit) {
            return 2;
        }
        return 1;
    }

    @FXML
    private void onLoseRestartButtonPressed(ActionEvent event) throws IOException {
        onResetButtonPressed(event);
    }

    @FXML
    private void onLoseMenuButtonPressed(ActionEvent event) throws IOException {
        if (animator != null) {
            animator.stop();
        }
        App.setRootAndGetLoader("LevelScreen");
    }

    @FXML
    private void onRestartLevelButtonPressed(ActionEvent event) throws IOException {
        onResetButtonPressed(event);
    }

    @FXML
    private void onNextLevelButtonPressed(ActionEvent event) {
        if (currentLevel < Game.LEVEL_COUNT) {
            loadLevel(currentLevel + 1);
        }
    }

    @FXML
    private void onBackButtonPressed(ActionEvent event) throws IOException {
        if (animator != null) {
            animator.stop();
        }
        App.setRootAndGetLoader("LevelScreen");
    }

    @FXML
    private void onResetButtonPressed(ActionEvent event) throws IOException {
        distanceLabel.setText("0.00");
        timeLabel.setText("0.00");
        heightLabel.setText("0.00");

        shotsUsed = 0;
        levelWon = false;
        updateShotsLabel();
        hideOverlays();

        if (summaryLabel != null) {
            summaryLabel.setText("");
            summaryLabel.setVisible(false);
        }

        score.resetShot();
        animator.reset();

        if (aimLine != null) {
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

    public void movingObstacle(Node obs, double distance, double durationTime) {
        if (obs != null) {
            TranslateTransition tt = new TranslateTransition(Duration.seconds(durationTime), obs);
            tt.setFromY(0);
            tt.setByY(distance);
            tt.setAutoReverse(true);
            tt.setCycleCount(Animation.INDEFINITE);
            tt.play();
        }
    }
}