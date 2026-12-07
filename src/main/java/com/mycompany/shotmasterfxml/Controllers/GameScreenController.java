package com.mycompany.shotmasterfxml.Controllers;

import com.mycompany.shotmasterfxml.App;
import com.mycompany.shotmasterfxml.BallAnimator;
import com.mycompany.shotmasterfxml.Game;
import com.mycompany.shotmasterfxml.LevelConfig;
import com.mycompany.shotmasterfxml.MusicManager;
import com.mycompany.shotmasterfxml.Physics;
import com.mycompany.shotmasterfxml.Score;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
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
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;

public class GameScreenController {

    private static final double GRAVITY = 9.81;
    private static final double METERS_TO_PIXELS = 15.0;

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
    private ImageView pngObstacle;
    private Rectangle obsRect1;
    private Rectangle obsRect2;
    private Rectangle obsRect3;

    private final List<TranslateTransition> activeTransitions = new ArrayList<>();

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

        centerStack.widthProperty().addListener((obs, oldVal, newVal) -> layoutPlayfieldEntities());
        centerStack.heightProperty().addListener((obs, oldVal, newVal) -> layoutPlayfieldEntities());

        angleSlider.valueProperty().addListener((obs, oldValue, newValue) -> {
            angle = newValue.doubleValue();
            updateAimLine();
        });

        velocitySlider.valueProperty().addListener((obs, oldValue, newValue) -> {
            velocity = newValue.doubleValue();
            updateAimLine();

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

        stopActiveTransitions();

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
            stopActiveTransitions();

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

            if (subView instanceof Region && centerStack != null) {
                Region subRegion = (Region) subView;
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

            if (subView instanceof Pane) {
                Pane pane = (Pane) subView;

                aimLine = new Line();
                aimLine.setStroke(Color.web("#000000", 0.85));
                aimLine.setStrokeWidth(2.0);
                aimLine.setStrokeLineCap(StrokeLineCap.ROUND);
                aimLine.getStrokeDashArray().setAll(6.0, 8.0);
                aimLine.setMouseTransparent(true);
                aimLine.setManaged(false);
                pane.getChildren().add(aimLine);
            }

            pngObstacle = (ImageView) subView.lookup("#pngObstacle");
            obsRect1 = (Rectangle) subView.lookup("#rectObstacle");
            obsRect2 = (Rectangle) subView.lookup("#rectObstacle1");
            obsRect3 = (Rectangle) subView.lookup("#rectObstacle2");

            layoutPlayfieldEntities();
            configureLevelMotion(fxmlPath);

        } catch (IOException e) {
            System.err.println("Error loading sub-FXML file: " + fxmlPath);
            e.printStackTrace();
        }
    }

    private void configureLevelMotion(String fxmlPath) {
        String lower = (fxmlPath != null) ? fxmlPath.toLowerCase() : "";
        boolean isLevel10 = lower.contains("level10");
        boolean isLevel11 = lower.contains("level11");
        boolean isLevel12 = lower.contains("level12");

        if (isLevel12) {
            MusicManager.play("/com/mycompany/shotmasterfxml/FinalBoss.mp3");
            movingObstacle(obsRect1, -135, 2.4);
            movingObstacle(obsRect2, -145, 2.2);
            movingObstacle(obsRect3, -110, 1.9);
            movingObstacle(soccerNet, -55, 4.5);
        } else if (isLevel11) {
            movingObstacle(obsRect1, -110, 2.3);
            movingObstacle(obsRect2, -90, 2.7);
            movingObstacle(obsRect3, -85, 2.1);
            MusicManager.play("/com/mycompany/shotmasterfxml/bgm.mp3");
        } else if (isLevel10) {
            movingObstacle(obsRect1, -95, 2.8);
            MusicManager.play("/com/mycompany/shotmasterfxml/bgm.mp3");
        } else {
            MusicManager.play("/com/mycompany/shotmasterfxml/bgm.mp3");
        }
    }

    private void stopActiveTransitions() {
        for (TranslateTransition tt : activeTransitions) {
            if (tt != null) {
                tt.stop();
                Node node = tt.getNode();
                if (node != null) {
                    node.setTranslateX(0);
                    node.setTranslateY(0);
                }
            }
        }
        activeTransitions.clear();
    }

    private void layoutPlayfieldEntities() {
        if (centerStack == null) {
            return;
        }

        double w = centerStack.getWidth();
        double h = centerStack.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        double grassTopY = h * 0.75;
        boolean shotInProgress = (startButton != null && startButton.isDisabled() && !levelWon);

        if (ballSphere != null) {
            double ballSize = Math.max(24.0, Math.min(44.0, Math.min(w, h) * 0.065));
            ballSphere.setFitWidth(ballSize);
            ballSphere.setFitHeight(ballSize);

            double ballX = w * 0.10;
            double ballY = grassTopY - ballSize;

            initialBallX = ballX;
            initialBallY = ballY;

            if (!shotInProgress && !levelWon && shotsUsed == 0) {
                ballSphere.setLayoutX(ballX);
                ballSphere.setLayoutY(ballY);
                ballSphere.setTranslateX(0);
                ballSphere.setTranslateY(0);
            }
        }

        if (soccerNet != null) {
            double netHeight = Math.max(70.0, Math.min(150.0, h * 0.28));
            double netWidth = netHeight * 0.85;
            soccerNet.setFitWidth(netWidth);
            soccerNet.setFitHeight(netHeight);

            double netX = w * 0.76;
            double netY = grassTopY - netHeight;

            soccerNet.setLayoutX(netX);
            soccerNet.setLayoutY(netY);
            soccerNet.setTranslateX(0);
            soccerNet.setTranslateY(0);
        }

        layoutObstacles(w, h, grassTopY);

        levelWidth = w;
        levelHeight = h;

        if (!shotInProgress) {
            rebuildAnimator();
        }
        updateAimLine();
    }

    private void layoutObstacles(double w, double h, double grassTopY) {
        if (pngObstacle != null) {
            boolean showWall = (currentLevel == 9);
            pngObstacle.setVisible(showWall);
            pngObstacle.setManaged(false);
            if (showWall) {
                double wallW = Math.max(22.0, w * 0.032);
                double wallH = Math.max(85.0, grassTopY * 0.42);
                pngObstacle.setFitWidth(wallW);
                pngObstacle.setFitHeight(wallH);
                pngObstacle.setLayoutX(w * 0.48);
                pngObstacle.setLayoutY(grassTopY - wallH);
                pngObstacle.setTranslateX(0);
                pngObstacle.setTranslateY(0);
            }
        }

        switch (currentLevel) {
            case 7:
                positionObstacleRect(obsRect1, w * 0.46, grassTopY - h * 0.24, Math.max(14.0, w * 0.016), h * 0.24);
                positionObstacleRect(obsRect2, 0, 0, 0, 0);
                positionObstacleRect(obsRect3, 0, 0, 0, 0);
                break;
            case 8:
                positionObstacleRect(obsRect1, w * 0.40, grassTopY - h * 0.22, Math.max(14.0, w * 0.016), h * 0.22);
                positionObstacleRect(obsRect2, w * 0.58, grassTopY - h * 0.30, Math.max(14.0, w * 0.016), h * 0.30);
                positionObstacleRect(obsRect3, 0, 0, 0, 0);
                break;
            case 9:
                positionObstacleRect(obsRect1, w * 0.38, grassTopY - h * 0.26, Math.max(16.0, w * 0.018), h * 0.26);
                positionObstacleRect(obsRect2, w * 0.62, grassTopY - h * 0.22, Math.max(16.0, w * 0.018), h * 0.22);
                positionObstacleRect(obsRect3, 0, 0, 0, 0);
                break;
            case 10:
                positionObstacleRect(obsRect1, w * 0.50, grassTopY - h * 0.26, Math.max(16.0, w * 0.018), h * 0.26);
                positionObstacleRect(obsRect2, 0, 0, 0, 0);
                positionObstacleRect(obsRect3, 0, 0, 0, 0);
                break;
            case 11:
                positionObstacleRect(obsRect1, w * 0.38, grassTopY - h * 0.25, Math.max(16.0, w * 0.018), h * 0.25);
                positionObstacleRect(obsRect2, w * 0.54, grassTopY - h * 0.22, Math.max(16.0, w * 0.018), h * 0.22);
                positionObstacleRect(obsRect3, w * 0.68, grassTopY - h * 0.20, Math.max(16.0, w * 0.018), h * 0.20);
                break;
            case 12:
                positionObstacleRect(obsRect1, w * 0.36, grassTopY - h * 0.28, Math.max(16.0, w * 0.020), h * 0.28);
                positionObstacleRect(obsRect2, w * 0.52, grassTopY - h * 0.30, Math.max(16.0, w * 0.020), h * 0.30);
                positionObstacleRect(obsRect3, w * 0.68, grassTopY - h * 0.25, Math.max(16.0, w * 0.020), h * 0.25);
                break;
            default:
                positionObstacleRect(obsRect1, 0, 0, 0, 0);
                positionObstacleRect(obsRect2, 0, 0, 0, 0);
                positionObstacleRect(obsRect3, 0, 0, 0, 0);
                break;
        }
    }

    private void positionObstacleRect(Rectangle rect, double x, double y, double width, double height) {
        if (rect == null) {
            return;
        }
        boolean active = width > 0 && height > 0;
        rect.setVisible(active);
        rect.setManaged(false);
        rect.setLayoutX(x);
        rect.setLayoutY(y);
        rect.setWidth(Math.max(0, width));
        rect.setHeight(Math.max(0, height));
        rect.setTranslateX(0);
        rect.setTranslateY(0);
    }

    private void rebuildAnimator() {
        if (ballSphere == null) {
            return;
        }

        if (animator != null) {
            animator.stop();
        }

        animator = new BallAnimator(ballSphere, initialBallX, initialBallY, levelWidth, levelHeight);
        animator.setStopCondition(score::isAGoal);

        animator.setOnFinished(() -> {
            double distance = Physics.getTotalDisplacement(this.velocity, this.angle);
            boolean scored = score.isAGoal();
            handleShotFinished(distance);
            if (!scored) {
                animator.reset();
            }
            setAimLineVisible(!scored && !levelWon && shotsUsed < maxShots);
            updateAimLine();
        });

        if (pngObstacle != null && pngObstacle.isVisible()) {
            animator.addObstacle(pngObstacle);
        }
        if (obsRect1 != null && obsRect1.isVisible()) {
            animator.addObstacle(obsRect1);
        }
        if (obsRect2 != null && obsRect2.isVisible()) {
            animator.addObstacle(obsRect2);
        }
        if (obsRect3 != null && obsRect3.isVisible()) {
            animator.addObstacle(obsRect3);
        }

        animator.setObstacle(() -> {
            double distance = Physics.getTotalDisplacement(this.velocity, this.angle);
            boolean scored = score.isAGoal();
            handleShotFinished(distance);
            if (!scored) {
                animator.reset();
            }
            setAimLineVisible(!scored && !levelWon && shotsUsed < maxShots);
            updateAimLine();
        });
    }

    @FXML
    private void onStartButtonPressed(ActionEvent event) {
        if (levelWon || shotsUsed >= maxShots) {
            return;
        }

        shotsUsed++;
        updateShotsLabel();
        score.resetShot();

        double distance = Physics.getTotalDisplacement(this.velocity, this.angle);
        distanceLabel.setText(String.format("%.2f", distance));

        double time = Physics.getTotalTime(this.velocity, this.angle);
        timeLabel.setText(String.format("%.2f", time));

        double height = Physics.getMaxHeight(this.velocity, this.angle);
        heightLabel.setText(String.format("%.2f", height));

        if (animator != null) {
            animator.reset();
            animator.start(velocity, angle);
        }
        startButton.setDisable(true);
        setAimLineVisible(false);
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
            setAimLineVisible(false);
            showWinOverlay();
            return;
        }

        if (shotsUsed >= maxShots) {
            startButton.setDisable(true);
            victoryLabel.setText("OUT OF SHOTS");
            victoryLabel.setVisible(true);
            setAimLineVisible(false);
            showLoseOverlay();
        } else {
            startButton.setDisable(false);
            setAimLineVisible(true);
            updateAimLine();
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
            loseSummaryLabel.setText("Level " + currentLevel + " | Used " + shotsUsed + " / " + maxShots + " shots.");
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
        stopActiveTransitions();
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
        stopActiveTransitions();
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
        if (animator != null) {
            animator.reset();
        }
        layoutPlayfieldEntities();

        startButton.setDisable(false);
        setAimLineVisible(true);
        updateAimLine();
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

    private void setAimLineVisible(boolean visible) {
        if (aimLine != null) {
            aimLine.setVisible(visible);
        }
    }

    private void updateAimLine() {
        if (aimLine == null || ballSphere == null) {
            return;
        }

        double cx = initialBallX + ballSphere.getFitWidth() / 2.0;
        double cy = initialBallY + ballSphere.getFitHeight() / 2.0;

        double rad = Math.toRadians(angle);
        double vx = velocity * Math.cos(rad);
        double vy = velocity * Math.sin(rad);

        double t = 0.35;
        double x = vx * t;
        double y = vy * t - 0.5 * GRAVITY * t * t;

        aimLine.setStartX(cx);
        aimLine.setStartY(cy);
        aimLine.setEndX(cx + x * METERS_TO_PIXELS);
        aimLine.setEndY(cy - y * METERS_TO_PIXELS);
    }

    public void movingObstacle(Node obs, double distance, double durationTime) {
        if (obs != null && obs.isVisible()) {
            TranslateTransition tt = new TranslateTransition(Duration.seconds(durationTime), obs);
            tt.setFromY(0);
            tt.setByY(distance);
            tt.setAutoReverse(true);
            tt.setCycleCount(Animation.INDEFINITE);
            tt.play();
            activeTransitions.add(tt);
        }
    }
}