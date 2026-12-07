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
    private Rectangle ballPlatform;
    private Rectangle goalPlatform;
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

        centerStack.widthProperty().addListener((observable, oldValue, newValue) -> layoutPlayfieldEntities());
        centerStack.heightProperty().addListener((observable, oldValue, newValue) -> layoutPlayfieldEntities());

        angleSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            angle = newValue.doubleValue();
            updateAimLine();
        });

        velocitySlider.valueProperty().addListener((observable, oldValue, newValue) -> {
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

            ImageView topBackground = (ImageView) subView.lookup("#topBgImage");
            Rectangle bottomGrass = (Rectangle) subView.lookup("#bottomGrassRect");

            if (centerStack != null && topBackground != null && bottomGrass != null) {
                topBackground.fitWidthProperty().unbind();
                topBackground.fitHeightProperty().unbind();
                topBackground.fitWidthProperty().bind(centerStack.widthProperty());
                topBackground.fitHeightProperty().bind(centerStack.heightProperty().multiply(0.75));

                bottomGrass.widthProperty().unbind();
                bottomGrass.heightProperty().unbind();
                bottomGrass.widthProperty().bind(centerStack.widthProperty());
                bottomGrass.heightProperty().bind(centerStack.heightProperty().multiply(0.25));
            }

            ballPlatform = (Rectangle) subView.lookup("#ballPlatform");
            goalPlatform = (Rectangle) subView.lookup("#goalPlatform");

            ballSphere = (ImageView) subView.lookup("#ballSphere");
            if (ballSphere != null) {
                ballSphere.setManaged(false);
                initialBallX = ballSphere.getLayoutX();
                initialBallY = ballSphere.getLayoutY();
            }

            soccerNet = (ImageView) subView.lookup("#soccerNet");

            if (subView instanceof Pane) {
                Pane levelPane = (Pane) subView;

                aimLine = new Line();
                aimLine.setStroke(Color.web("#000000", 0.85));
                aimLine.setStrokeWidth(2.0);
                aimLine.setStrokeLineCap(StrokeLineCap.ROUND);
                aimLine.getStrokeDashArray().setAll(6.0, 8.0);
                aimLine.setMouseTransparent(true);
                aimLine.setManaged(false);
                levelPane.getChildren().add(aimLine);
            }

            pngObstacle = (ImageView) subView.lookup("#pngObstacle");
            obsRect1 = (Rectangle) subView.lookup("#rectObstacle");
            obsRect2 = (Rectangle) subView.lookup("#rectObstacle1");
            obsRect3 = (Rectangle) subView.lookup("#rectObstacle2");

            layoutPlayfieldEntities();
            configureLevelMotion(fxmlPath);

        } catch (IOException exception) {
            System.err.println("Error loading sub-FXML file: " + fxmlPath);
            exception.printStackTrace();
        }
    }

    private void configureLevelMotion(String fxmlPath) {
        String lowerCasePath = (fxmlPath != null) ? fxmlPath.toLowerCase() : "";

        if (lowerCasePath.contains("level12")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/FinalBoss.mp3");
            movingObstacle(obsRect1, -135, 1.9);
            movingObstacle(obsRect2, -145, 1.7);
            movingObstacle(obsRect3, -120, 1.5);
            movingObstacle(soccerNet, -70, 3.2);
            movingObstacle(goalPlatform, -70, 3.2);
        } else if (lowerCasePath.contains("level11")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/bgm.mp3");
            movingObstacle(obsRect1, -110, 2.0);
            movingObstacle(obsRect2, -100, 2.3);
            movingObstacle(obsRect3, -95, 1.8);
            movingObstacle(soccerNet, -45, 3.8);
        } else if (lowerCasePath.contains("level10")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/bgm.mp3");
            movingObstacle(obsRect1, -115, 2.2);
            movingObstacle(obsRect2, -85, 2.6);
        } else if (lowerCasePath.contains("level8")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/bgm.mp3");
            movingObstacle(obsRect2, -75, 2.5);
        } else if (lowerCasePath.contains("level6")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/bgm.mp3");
            movingObstacle(obsRect1, -80, 2.4);
            movingObstacle(obsRect2, -80, 2.9);
        } else if (lowerCasePath.contains("level5")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/bgm.mp3");
            movingObstacle(obsRect1, -85, 2.3);
            movingObstacle(soccerNet, -40, 4.0);
        } else if (lowerCasePath.contains("level4")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/bgm.mp3");
            movingObstacle(obsRect1, -70, 2.6);
        } else if (lowerCasePath.contains("level3")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/bgm.mp3");
            movingObstacle(soccerNet, -55, 3.6);
        } else {
            MusicManager.play("/com/mycompany/shotmasterfxml/bgm.mp3");
        }
    }

    private void stopActiveTransitions() {
        for (TranslateTransition transition : activeTransitions) {
            if (transition != null) {
                transition.stop();
                Node targetNode = transition.getNode();
                if (targetNode != null) {
                    targetNode.setTranslateX(0);
                    targetNode.setTranslateY(0);
                }
            }
        }
        activeTransitions.clear();
    }

    private void layoutPlayfieldEntities() {
        if (centerStack == null) {
            return;
        }

        double stackWidth = centerStack.getWidth();
        double stackHeight = centerStack.getHeight();
        if (stackWidth <= 0 || stackHeight <= 0) {
            return;
        }

        double grassTopPositionY = stackHeight * 0.75;
        boolean shotInProgress = (startButton != null && startButton.isDisabled() && !levelWon);

        double ballSizePixels = Math.max(24.0, Math.min(44.0, Math.min(stackWidth, stackHeight) * 0.065));
        double netHeightPixels = Math.max(70.0, Math.min(150.0, stackHeight * 0.28));
        double netWidthPixels = netHeightPixels * 0.85;

        double ballPositionX = stackWidth * 0.10;
        double ballSurfaceY = grassTopPositionY;
        double netPositionX = stackWidth * 0.76;
        double netSurfaceY = grassTopPositionY;

        double platformHeight = Math.max(12.0, stackHeight * 0.025);

        switch (currentLevel) {
            case 2:
                netPositionX = stackWidth * 0.78;
                netSurfaceY = grassTopPositionY - stackHeight * 0.18;
                break;
            case 3:
                ballPositionX = stackWidth * 0.11;
                ballSurfaceY = grassTopPositionY - stackHeight * 0.22;
                netPositionX = stackWidth * 0.79;
                netSurfaceY = grassTopPositionY;
                break;
            case 4:
                ballPositionX = stackWidth * 0.10;
                ballSurfaceY = grassTopPositionY - stackHeight * 0.16;
                netPositionX = stackWidth * 0.78;
                netSurfaceY = grassTopPositionY - stackHeight * 0.24;
                break;
            case 5:
                ballPositionX = stackWidth * 0.10;
                ballSurfaceY = grassTopPositionY;
                netPositionX = stackWidth * 0.77;
                netSurfaceY = grassTopPositionY - stackHeight * 0.20;
                break;
            case 6:
                ballPositionX = stackWidth * 0.11;
                ballSurfaceY = grassTopPositionY - stackHeight * 0.25;
                netPositionX = stackWidth * 0.80;
                netSurfaceY = grassTopPositionY - stackHeight * 0.15;
                break;
            case 8:
                netPositionX = stackWidth * 0.78;
                netSurfaceY = grassTopPositionY - stackHeight * 0.16;
                break;
            case 10:
                ballPositionX = stackWidth * 0.10;
                ballSurfaceY = grassTopPositionY - stackHeight * 0.14;
                netPositionX = stackWidth * 0.80;
                netSurfaceY = grassTopPositionY - stackHeight * 0.18;
                break;
            case 11:
                ballPositionX = stackWidth * 0.09;
                ballSurfaceY = grassTopPositionY - stackHeight * 0.20;
                netPositionX = stackWidth * 0.81;
                netSurfaceY = grassTopPositionY - stackHeight * 0.12;
                break;
            case 12:
                ballPositionX = stackWidth * 0.09;
                ballSurfaceY = grassTopPositionY - stackHeight * 0.22;
                netPositionX = stackWidth * 0.82;
                netSurfaceY = grassTopPositionY - stackHeight * 0.20;
                break;
            default:
                break;
        }

        if (ballPlatform != null) {
            boolean showBallPlatform = (ballSurfaceY < grassTopPositionY - 1.0);
            ballPlatform.setVisible(showBallPlatform);
            ballPlatform.setManaged(false);
            ballPlatform.setTranslateX(0);
            ballPlatform.setTranslateY(0);
            if (showBallPlatform) {
                double platformWidth = Math.max(70.0, ballSizePixels * 2.1);
                ballPlatform.setWidth(platformWidth);
                ballPlatform.setHeight(platformHeight);
                ballPlatform.setLayoutX(ballPositionX + (ballSizePixels - platformWidth) / 2.0);
                ballPlatform.setLayoutY(ballSurfaceY);
            }
        }

        if (goalPlatform != null) {
            boolean showGoalPlatform = (netSurfaceY < grassTopPositionY - 1.0);
            goalPlatform.setVisible(showGoalPlatform);
            goalPlatform.setManaged(false);
            goalPlatform.setTranslateX(0);
            goalPlatform.setTranslateY(0);
            if (showGoalPlatform) {
                double platformWidth = Math.max(95.0, netWidthPixels * 1.15);
                goalPlatform.setWidth(platformWidth);
                goalPlatform.setHeight(platformHeight);
                goalPlatform.setLayoutX(netPositionX + (netWidthPixels - platformWidth) / 2.0);
                goalPlatform.setLayoutY(netSurfaceY);
            }
        }

        if (ballSphere != null) {
            ballSphere.setFitWidth(ballSizePixels);
            ballSphere.setFitHeight(ballSizePixels);

            double ballPositionY = ballSurfaceY - ballSizePixels;
            initialBallX = ballPositionX;
            initialBallY = ballPositionY;

            if (!shotInProgress && !levelWon && shotsUsed == 0) {
                ballSphere.setLayoutX(ballPositionX);
                ballSphere.setLayoutY(ballPositionY);
                ballSphere.setTranslateX(0);
                ballSphere.setTranslateY(0);
            }
        }

        if (soccerNet != null) {
            soccerNet.setFitWidth(netWidthPixels);
            soccerNet.setFitHeight(netHeightPixels);

            double netPositionY = netSurfaceY - netHeightPixels;
            soccerNet.setLayoutX(netPositionX);
            soccerNet.setLayoutY(netPositionY);
            soccerNet.setTranslateX(0);
            soccerNet.setTranslateY(0);
        }

        layoutObstacles(stackWidth, stackHeight, grassTopPositionY);

        levelWidth = stackWidth;
        levelHeight = stackHeight;

        if (!shotInProgress) {
            rebuildAnimator();
        }
        updateAimLine();
    }

    private void layoutObstacles(double stackWidth, double stackHeight, double grassTopPositionY) {
        if (pngObstacle != null) {
            boolean showWall = (currentLevel == 9);
            pngObstacle.setVisible(showWall);
            pngObstacle.setManaged(false);
            if (showWall) {
                double wallWidth = Math.max(22.0, stackWidth * 0.032);
                double wallHeight = Math.max(85.0, grassTopPositionY * 0.42);
                pngObstacle.setFitWidth(wallWidth);
                pngObstacle.setFitHeight(wallHeight);
                pngObstacle.setLayoutX(stackWidth * 0.48);
                pngObstacle.setLayoutY(grassTopPositionY - wallHeight);
                pngObstacle.setTranslateX(0);
                pngObstacle.setTranslateY(0);
            }
        }

        switch (currentLevel) {
            case 4:
                positionObstacleRect(obsRect1, stackWidth * 0.48, grassTopPositionY - stackHeight * 0.24, Math.max(15.0, stackWidth * 0.017), stackHeight * 0.24);
                positionObstacleRect(obsRect2, 0, 0, 0, 0);
                positionObstacleRect(obsRect3, 0, 0, 0, 0);
                break;
            case 5:
                positionObstacleRect(obsRect1, stackWidth * 0.45, grassTopPositionY - stackHeight * 0.25, Math.max(15.0, stackWidth * 0.017), stackHeight * 0.25);
                positionObstacleRect(obsRect2, 0, 0, 0, 0);
                positionObstacleRect(obsRect3, 0, 0, 0, 0);
                break;
            case 6:
                positionObstacleRect(obsRect1, stackWidth * 0.41, grassTopPositionY - stackHeight * 0.22, Math.max(15.0, stackWidth * 0.017), stackHeight * 0.22);
                positionObstacleRect(obsRect2, stackWidth * 0.59, grassTopPositionY - stackHeight * 0.26, Math.max(15.0, stackWidth * 0.017), stackHeight * 0.26);
                positionObstacleRect(obsRect3, 0, 0, 0, 0);
                break;
            case 7:
                positionObstacleRect(obsRect1, stackWidth * 0.46, grassTopPositionY - stackHeight * 0.26, Math.max(15.0, stackWidth * 0.017), stackHeight * 0.26);
                positionObstacleRect(obsRect2, 0, 0, 0, 0);
                positionObstacleRect(obsRect3, 0, 0, 0, 0);
                break;
            case 8:
                positionObstacleRect(obsRect1, stackWidth * 0.39, grassTopPositionY - stackHeight * 0.22, Math.max(15.0, stackWidth * 0.017), stackHeight * 0.22);
                positionObstacleRect(obsRect2, stackWidth * 0.58, grassTopPositionY - stackHeight * 0.28, Math.max(15.0, stackWidth * 0.017), stackHeight * 0.28);
                positionObstacleRect(obsRect3, 0, 0, 0, 0);
                break;
            case 9:
                positionObstacleRect(obsRect1, stackWidth * 0.37, grassTopPositionY - stackHeight * 0.26, Math.max(16.0, stackWidth * 0.018), stackHeight * 0.26);
                positionObstacleRect(obsRect2, stackWidth * 0.62, grassTopPositionY - stackHeight * 0.22, Math.max(16.0, stackWidth * 0.018), stackHeight * 0.22);
                positionObstacleRect(obsRect3, 0, 0, 0, 0);
                break;
            case 10:
                positionObstacleRect(obsRect1, stackWidth * 0.44, grassTopPositionY - stackHeight * 0.26, Math.max(16.0, stackWidth * 0.018), stackHeight * 0.26);
                positionObstacleRect(obsRect2, stackWidth * 0.62, grassTopPositionY - stackHeight * 0.22, Math.max(16.0, stackWidth * 0.018), stackHeight * 0.22);
                positionObstacleRect(obsRect3, 0, 0, 0, 0);
                break;
            case 11:
                positionObstacleRect(obsRect1, stackWidth * 0.36, grassTopPositionY - stackHeight * 0.25, Math.max(16.0, stackWidth * 0.018), stackHeight * 0.25);
                positionObstacleRect(obsRect2, stackWidth * 0.52, grassTopPositionY - stackHeight * 0.24, Math.max(16.0, stackWidth * 0.018), stackHeight * 0.24);
                positionObstacleRect(obsRect3, stackWidth * 0.68, grassTopPositionY - stackHeight * 0.22, Math.max(16.0, stackWidth * 0.018), stackHeight * 0.22);
                break;
            case 12:
                positionObstacleRect(obsRect1, stackWidth * 0.35, grassTopPositionY - stackHeight * 0.28, Math.max(16.0, stackWidth * 0.020), stackHeight * 0.28);
                positionObstacleRect(obsRect2, stackWidth * 0.51, grassTopPositionY - stackHeight * 0.30, Math.max(16.0, stackWidth * 0.020), stackHeight * 0.30);
                positionObstacleRect(obsRect3, stackWidth * 0.67, grassTopPositionY - stackHeight * 0.26, Math.max(16.0, stackWidth * 0.020), stackHeight * 0.26);
                break;
            default:
                positionObstacleRect(obsRect1, 0, 0, 0, 0);
                positionObstacleRect(obsRect2, 0, 0, 0, 0);
                positionObstacleRect(obsRect3, 0, 0, 0, 0);
                break;
        }
    }

    private void positionObstacleRect(Rectangle obstacleRectangle, double positionX, double positionY, double width, double height) {
        if (obstacleRectangle == null) {
            return;
        }
        boolean isActive = width > 0 && height > 0;
        obstacleRectangle.setVisible(isActive);
        obstacleRectangle.setManaged(false);
        obstacleRectangle.setLayoutX(positionX);
        obstacleRectangle.setLayoutY(positionY);
        obstacleRectangle.setWidth(Math.max(0, width));
        obstacleRectangle.setHeight(Math.max(0, height));
        obstacleRectangle.setTranslateX(0);
        obstacleRectangle.setTranslateY(0);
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

        double centerX = initialBallX + ballSphere.getFitWidth() / 2.0;
        double centerY = initialBallY + ballSphere.getFitHeight() / 2.0;

        double angleRadians = Math.toRadians(angle);
        double velocityX = velocity * Math.cos(angleRadians);
        double velocityY = velocity * Math.sin(angleRadians);

        double previewTime = 0.35;
        double displacementX = velocityX * previewTime;
        double displacementY = velocityY * previewTime - 0.5 * GRAVITY * previewTime * previewTime;

        aimLine.setStartX(centerX);
        aimLine.setStartY(centerY);
        aimLine.setEndX(centerX + displacementX * METERS_TO_PIXELS);
        aimLine.setEndY(centerY - displacementY * METERS_TO_PIXELS);
    }

    public void movingObstacle(Node obstacle, double distance, double durationSeconds) {
        if (obstacle != null && obstacle.isVisible()) {
            TranslateTransition transition = new TranslateTransition(Duration.seconds(durationSeconds), obstacle);
            transition.setFromY(0);
            transition.setByY(distance);
            transition.setAutoReverse(true);
            transition.setCycleCount(Animation.INDEFINITE);
            transition.play();
            activeTransitions.add(transition);
        }
    }
}