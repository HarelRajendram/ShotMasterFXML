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

            pngObstacle = (ImageView) subView.lookup("#pngObstacle");
            obsRect1 = (Rectangle) subView.lookup("#rectObstacle");
            obsRect2 = (Rectangle) subView.lookup("#rectObstacle1");
            obsRect3 = (Rectangle) subView.lookup("#rectObstacle2");

            layoutPlayfieldEntities();

        } catch (IOException e) {
            System.err.println("Error loading sub-FXML file: " + fxmlPath);
            e.printStackTrace();
        }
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

            if (!shotInProgress && !levelWon) {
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

        levelWidth = w;
        levelHeight = h;

        if (!shotInProgress) {
            rebuildAnimator();
        }
        updateAimLine();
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
            double grassY = getGrassSurfaceY();
            if (ballSphere != null) {
                ballSphere.setTranslateY(0);
                ballSphere.setLayoutY(Math.min(ballSphere.getLayoutY(), grassY));
            }

            double distance = Physics.getTotalDisplacement(this.velocity, this.angle);
            boolean scored = score.isAGoal();
            handleShotFinished(distance);
            if (!scored) {
                animator.reset();
            }
            setAimLineVisible(!scored && !levelWon && shotsUsed < maxShots);
            updateAimLine();
        });

        if (pngObstacle != null) {
            animator.addObstacle(pngObstacle);
        }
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

    private double getGrassSurfaceY() {
        double ballH = (ballSphere != null && ballSphere.getFitHeight() > 0) ? ballSphere.getFitHeight() : 32.0;

        if (centerStack != null && centerStack.getHeight() > 0) {
            double grassHeight = centerStack.getHeight() * 0.25;
            return centerStack.getHeight() - grassHeight - ballH;
        }

        return (initialBallY > 0) ? initialBallY : (levelHeight - ballH);
    }

    @FXML
    private void onStartButtonPressed(ActionEvent event) {
        if (levelWon || shotsUsed >= maxShots) {
            return;
        }

        System.out.println("SHOOT pressed -> shotsUsed=" + shotsUsed + "/" + maxShots + ", vel=" + velocity + ", angle=" + angle + ", animator=" + animator);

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