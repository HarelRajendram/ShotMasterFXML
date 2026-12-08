package com.mycompany.shotmasterfxml.Controllers;

import com.mycompany.shotmasterfxml.App;
import com.mycompany.shotmasterfxml.BallAnimator;
import com.mycompany.shotmasterfxml.Game;
import com.mycompany.shotmasterfxml.LevelConfig;
import com.mycompany.shotmasterfxml.MusicManager;
import com.mycompany.shotmasterfxml.ObstacleAnimator;
import com.mycompany.shotmasterfxml.Physics;
import com.mycompany.shotmasterfxml.Score;
import com.mycompany.shotmasterfxml.SoundEffectManager;
import java.io.IOException;
import javafx.application.Platform;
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

/**
 * Controls gameplay for an individual shot level, including aiming controls,
 * playfield and obstacle layout, projectile animation, scoring, overlays, and audio.
 */
public class GameScreenController {

    private static final double GRAVITY = 9.81;
    private static final double METERS_TO_PIXELS = 15.0;

    private final ObstacleAnimator obstacleAnimator = new ObstacleAnimator();

    private double levelWidth = 800.0;
    private double levelHeight = 400.0;
    private int currentLevel = 1;
    private int maxShots = 3;
    private int shotsUsed = 0;
    private boolean levelWon = false;

    private double angle;
    private double velocity;
    private double initialBallX;
    private double initialBallY;

    private ImageView ballSphere;
    private ImageView soccerNet;
    private Rectangle ballPlatform;
    private Rectangle goalPlatform;
    private ImageView pngObstacle;
    private Rectangle obsRect1;
    private Rectangle obsRect2;
    private Rectangle obsRect3;
    private Rectangle rotObstacle1;
    private Rectangle rotObstacle2;
    private Rectangle gapWallTop1;
    private Rectangle gapWallBottom1;
    private Rectangle gapWallTop2;
    private Rectangle gapWallBottom2;

    private Line aimLine;
    private BallAnimator animator;
    private StackPane centerStack;
    private Score score;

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
    private Label levelLabel;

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
    private Button nextLevelButton;
    @FXML
    private Button startButton;

    /**
     * Initializes controller state, overlay container, aim bindings, and playfield resize listeners.
     */
    @FXML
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

        angleSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            angle = newVal.doubleValue();
            updateAimLine();
        });

        velocitySlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            velocity = newVal.doubleValue();
            updateAimLine();
            if (velocity == 0 && animator != null) {
                animator.stop();
            }
        });

        angleTextField.textProperty().bind(angleSlider.valueProperty().asString("%.2f"));
        velocityTextField.textProperty().bind(velocitySlider.valueProperty().asString("%.2f"));

        angle = angleSlider.getValue();
        velocity = velocitySlider.getValue();
        updateLevelLabel();
    }

    /**
     * Loads and resets state for the specified 1-based level number.
     *
     * @param level level number to load
     */
    public void loadLevel(int level) {
        currentLevel = level;
        shotsUsed = 0;
        levelWon = false;

        obstacleAnimator.stopAll();

        LevelConfig config = Game.getConfig(level);
        maxShots = (config != null) ? config.getMaxShots() : 3;
        updateShotsLabel();
        updateLevelLabel();
        hideOverlays();

        victoryLabel.setText("");
        victoryLabel.setVisible(false);
        if (summaryLabel != null) {
            summaryLabel.setText("");
            summaryLabel.setVisible(false);
        }
        startButton.setDisable(false);

        loadSubScene(Game.levelFxml(level));
    }

    /**
     * Loads a level's sub-FXML view into the playfield container and configures entities and motion.
     *
     * @param fxmlPath classpath path to the level FXML file
     */
    public void loadSubScene(String fxmlPath) {
        try {
            obstacleAnimator.stopAll();

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent subView = loader.load();

            levelWidth = subView.prefWidth(-1);
            levelHeight = subView.prefHeight(-1);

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

            if (subView instanceof Region) {
                Region subRegion = (Region) subView;
                subRegion.setMinSize(0, 0);
                subRegion.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            }

            ImageView topBackground = (ImageView) subView.lookup("#topBgImage");
            Rectangle bottomGrass = (Rectangle) subView.lookup("#bottomGrassRect");
            if (topBackground != null && bottomGrass != null) {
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
            rotObstacle1 = (Rectangle) subView.lookup("#rotObstacle1");
            rotObstacle2 = (Rectangle) subView.lookup("#rotObstacle2");
            gapWallTop1 = (Rectangle) subView.lookup("#gapWallTop1");
            gapWallBottom1 = (Rectangle) subView.lookup("#gapWallBottom1");
            gapWallTop2 = (Rectangle) subView.lookup("#gapWallTop2");
            gapWallBottom2 = (Rectangle) subView.lookup("#gapWallBottom2");

            layoutPlayfieldEntities();
            configureLevelMotion(fxmlPath);
        } catch (IOException exception) {
            System.err.println("Error loading sub-FXML file: " + fxmlPath);
            exception.printStackTrace();
        }
    }

    /**
     * Updates the goal counter label displayed in the stats panel.
     *
     * @param count updated goal count
     */
    public void updateGoalLabel(int count) {
        goalLabel.setText(String.valueOf(count));
    }

    /**
     * Returns the text field displaying the current shot velocity.
     *
     * @return velocity text field
     */
    public TextField getVelocityTextField() {
        return velocityTextField;
    }

    /**
     * Returns the text field displaying the current shot angle.
     *
     * @return angle text field
     */
    public TextField getAngleTextField() {
        return angleTextField;
    }

    /**
     * Returns the ball image view for the active level.
     *
     * @return ball image view
     */
    public ImageView getBallSphere() {
        return ballSphere;
    }

    /**
     * Returns the soccer net image view for the active level.
     *
     * @return goal net image view
     */
    public ImageView getSoccerGoal() {
        return soccerNet;
    }

    /**
     * Returns the victory/status label shown on shot outcomes.
     *
     * @return victory label
     */
    public Label getVictoryLabel() {
        return victoryLabel;
    }

    private void configureLevelMotion(String fxmlPath) {
        String lowerCasePath = (fxmlPath != null) ? fxmlPath.toLowerCase() : "";

        if (lowerCasePath.contains("level12")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/Sounds/FinalBoss.mp3");
            obstacleAnimator.moveVertical(gapWallTop1, 24.0, 1.5);
            obstacleAnimator.moveVertical(gapWallBottom1, -24.0, 1.5);
            obstacleAnimator.moveVertical(obsRect1, -110.0, 1.3);
            obstacleAnimator.moveVertical(obsRect2, -120.0, 1.1);
            obstacleAnimator.rotateObstacle(rotObstacle1, 1.0);
            obstacleAnimator.rotateObstacle(rotObstacle2, 0.85);
            obstacleAnimator.moveGoalPlatformCircular(soccerNet, goalPlatform, 42.0, 26.0, 2.3);
        } else if (lowerCasePath.contains("level11")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/Sounds/Party.mp3");
            obstacleAnimator.moveVertical(gapWallTop1, 20.0, 1.8);
            obstacleAnimator.moveVertical(gapWallBottom1, -20.0, 1.8);
            obstacleAnimator.moveVertical(obsRect1, -95.0, 1.5);
            obstacleAnimator.moveVertical(obsRect2, -105.0, 1.9);
            obstacleAnimator.moveGoalPlatformHorizontal(soccerNet, goalPlatform, -75.0, 1.8);
        } else if (lowerCasePath.contains("level10")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/Sounds/Party.mp3");
            obstacleAnimator.moveVertical(obsRect1, -95.0, 2.3);
            obstacleAnimator.moveVertical(obsRect2, -85.0, 1.4);
            obstacleAnimator.rotateObstacle(rotObstacle1, 1.4);
            obstacleAnimator.moveGoalPlatformCircular(soccerNet, goalPlatform, 38.0, 22.0, 2.8);
        } else if (lowerCasePath.contains("level9")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/Sounds/LetsGetBack.mp3");
            obstacleAnimator.moveVertical(gapWallTop1, 20.0, 1.9);
            obstacleAnimator.moveVertical(gapWallBottom1, -20.0, 1.9);
            obstacleAnimator.moveVertical(gapWallTop2, -20.0, 2.3);
            obstacleAnimator.moveVertical(gapWallBottom2, 20.0, 2.3);
        } else if (lowerCasePath.contains("level8")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/Sounds/LetsGetBack.mp3");
            obstacleAnimator.rotateObstacle(rotObstacle1, 2.2);
            obstacleAnimator.rotateObstacle(rotObstacle2, 1.6);
            obstacleAnimator.moveGoalPlatformVertical(soccerNet, goalPlatform, -55.0, 2.2);
        } else if (lowerCasePath.contains("level7")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/Sounds/LetsGetBack.mp3");
            obstacleAnimator.moveGoalPlatformCircular(soccerNet, goalPlatform, 35.0, 20.0, 3.4);
        } else if (lowerCasePath.contains("level6")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/Sounds/lemonade.mp3");
        } else if (lowerCasePath.contains("level5")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/Sounds/lemonade.mp3");
            obstacleAnimator.rotateObstacle(rotObstacle1, 2.5);
            obstacleAnimator.moveGoalPlatformHorizontal(soccerNet, goalPlatform, -60.0, 3.0);
        } else if (lowerCasePath.contains("level4")) {
            MusicManager.play("/com/mycompany/shotmasterfxml/Sounds/lemonade.mp3");
            obstacleAnimator.moveVertical(obsRect1, -85.0, 2.2);
        } else {
            MusicManager.play("/com/mycompany/shotmasterfxml/Sounds/bgm.mp3");
        }
    }

    private void layoutPlayfieldEntities() {
        double stackWidth = centerStack.getWidth();
        double stackHeight = centerStack.getHeight();
        if (stackWidth <= 0 || stackHeight <= 0) {
            return;
        }

        double grassTopPositionY = stackHeight * 0.75;
        boolean shotInProgress = startButton.isDisabled() && !levelWon;

        double ballSizePixels = Math.max(24.0, Math.min(44.0, Math.min(stackWidth, stackHeight) * 0.065));
        double netHeightPixels = Math.max(70.0, Math.min(150.0, stackHeight * 0.28));
        double netWidthPixels = netHeightPixels * 0.85;

        double ballPositionX = stackWidth * 0.10;
        double ballSurfaceY = grassTopPositionY;
        double netPositionX = stackWidth * 0.77;
        double netSurfaceY = grassTopPositionY;
        double platformHeight = Math.max(12.0, stackHeight * 0.025);

        switch (currentLevel) {
            case 1:
                ballPositionX = stackWidth * 0.11;
                netPositionX = stackWidth * 0.75;
                break;
            case 2:
                ballPositionX = stackWidth * 0.10;
                netPositionX = stackWidth * 0.77;
                break;
            case 3:
                ballPositionX = stackWidth * 0.10;
                ballSurfaceY = grassTopPositionY - stackHeight * 0.22;
                netPositionX = stackWidth * 0.78;
                netSurfaceY = grassTopPositionY - stackHeight * 0.26;
                break;
            case 4:
                ballPositionX = stackWidth * 0.10;
                netPositionX = stackWidth * 0.78;
                break;
            case 5:
                ballPositionX = stackWidth * 0.10;
                netPositionX = stackWidth * 0.79;
                netSurfaceY = grassTopPositionY - stackHeight * 0.24;
                break;
            case 6:
                ballPositionX = stackWidth * 0.10;
                netPositionX = stackWidth * 0.79;
                break;
            case 7:
                ballPositionX = stackWidth * 0.10;
                netPositionX = stackWidth * 0.80;
                netSurfaceY = grassTopPositionY - stackHeight * 0.26;
                break;
            case 8:
                ballPositionX = stackWidth * 0.09;
                ballSurfaceY = grassTopPositionY - stackHeight * 0.26;
                netPositionX = stackWidth * 0.80;
                netSurfaceY = grassTopPositionY - stackHeight * 0.28;
                break;
            case 9:
                ballPositionX = stackWidth * 0.09;
                netPositionX = stackWidth * 0.81;
                break;
            case 10:
                ballPositionX = stackWidth * 0.09;
                ballSurfaceY = grassTopPositionY - stackHeight * 0.28;
                netPositionX = stackWidth * 0.81;
                netSurfaceY = grassTopPositionY - stackHeight * 0.30;
                break;
            case 11:
                ballPositionX = stackWidth * 0.09;
                netPositionX = stackWidth * 0.82;
                netSurfaceY = grassTopPositionY - stackHeight * 0.25;
                break;
            case 12:
                ballPositionX = stackWidth * 0.08;
                ballSurfaceY = grassTopPositionY - stackHeight * 0.30;
                netPositionX = stackWidth * 0.82;
                netSurfaceY = grassTopPositionY - stackHeight * 0.32;
                break;
            default:
                break;
        }

        layoutPlatform(ballPlatform, ballSurfaceY < grassTopPositionY - 1.0,
                Math.max(70.0, ballSizePixels * 2.1), platformHeight,
                ballPositionX + (ballSizePixels - Math.max(70.0, ballSizePixels * 2.1)) / 2.0, ballSurfaceY);

        layoutPlatform(goalPlatform, netSurfaceY < grassTopPositionY - 1.0,
                Math.max(104.0, netWidthPixels * 1.25), platformHeight,
                netPositionX + (netWidthPixels - Math.max(104.0, netWidthPixels * 1.25)) / 2.0, netSurfaceY);

        if (ballSphere != null) {
            ballSphere.setFitWidth(ballSizePixels);
            ballSphere.setFitHeight(ballSizePixels);
            initialBallX = ballPositionX;
            initialBallY = ballSurfaceY - ballSizePixels;

            if (!shotInProgress && !levelWon && shotsUsed == 0) {
                ballSphere.setLayoutX(initialBallX);
                ballSphere.setLayoutY(initialBallY);
                ballSphere.setTranslateX(0.0);
                ballSphere.setTranslateY(0.0);
            }
        }

        if (soccerNet != null) {
            soccerNet.setFitWidth(netWidthPixels);
            soccerNet.setFitHeight(netHeightPixels);
            soccerNet.setLayoutX(netPositionX);
            soccerNet.setLayoutY(netSurfaceY - netHeightPixels);
            soccerNet.setTranslateX(0.0);
            soccerNet.setTranslateY(0.0);
            soccerNet.setRotate(0.0);
        }

        layoutObstacles(stackWidth, stackHeight, grassTopPositionY, ballSizePixels);

        levelWidth = stackWidth;
        levelHeight = stackHeight;

        if (!shotInProgress) {
            rebuildAnimator();
        }
        updateAimLine();
    }

    private void layoutPlatform(Rectangle platform, boolean visible, double width, double height, double x, double y) {
        if (platform == null) {
            return;
        }
        platform.setVisible(visible);
        platform.setManaged(false);
        platform.setTranslateX(0.0);
        platform.setTranslateY(0.0);
        platform.setRotate(0.0);
        if (visible) {
            platform.setWidth(width);
            platform.setHeight(height);
            platform.setLayoutX(x);
            platform.setLayoutY(y);
        }
    }

    private void layoutObstacles(double stackWidth, double stackHeight, double grassTopPositionY, double ballSizePixels) {
        double gapOpeningHeight = Math.max(ballSizePixels * 2.6, stackHeight * 0.15);
        double wallThickness = Math.max(18.0, stackWidth * 0.022);

        if (pngObstacle != null) {
            boolean showWall = (currentLevel == 7);
            pngObstacle.setVisible(showWall);
            pngObstacle.setManaged(false);
            if (showWall) {
                double wallWidth = Math.max(85.0, stackWidth * 0.034);
                double wallHeight = Math.max(120.0, grassTopPositionY * 0.56);
                pngObstacle.setFitWidth(wallWidth);
                pngObstacle.setFitHeight(wallHeight);
                pngObstacle.setLayoutX(stackWidth * 0.42);
                pngObstacle.setLayoutY(grassTopPositionY - wallHeight);
                pngObstacle.setTranslateX(0.0);
                pngObstacle.setTranslateY(0.0);
            }
        }

        positionObstacleRect(obsRect1, 0, 0, 0, 0);
        positionObstacleRect(obsRect2, 0, 0, 0, 0);
        positionObstacleRect(obsRect3, 0, 0, 0, 0);
        positionObstacleRect(rotObstacle1, 0, 0, 0, 0);
        positionObstacleRect(rotObstacle2, 0, 0, 0, 0);
        positionObstacleRect(gapWallTop1, 0, 0, 0, 0);
        positionObstacleRect(gapWallBottom1, 0, 0, 0, 0);
        positionObstacleRect(gapWallTop2, 0, 0, 0, 0);
        positionObstacleRect(gapWallBottom2, 0, 0, 0, 0);

        switch (currentLevel) {
            case 2:
                positionObstacleRect(obsRect1, stackWidth * 0.44, grassTopPositionY - stackHeight * 0.24, wallThickness, stackHeight * 0.24);
                break;
            case 4:
                positionObstacleRect(obsRect1, stackWidth * 0.42, grassTopPositionY - stackHeight * 0.26, wallThickness, stackHeight * 0.26);
                break;
            case 5:
                positionObstacleRect(rotObstacle1, stackWidth * 0.45, grassTopPositionY - stackHeight * 0.36, wallThickness * 0.9, stackHeight * 0.20);
                break;
            case 6:
                configureFlappyGapWall(gapWallTop1, gapWallBottom1, stackWidth * 0.38, grassTopPositionY, grassTopPositionY * 0.44, gapOpeningHeight * 1.1, wallThickness);
                break;
            case 8:
                positionObstacleRect(rotObstacle1, stackWidth * 0.36, grassTopPositionY - stackHeight * 0.44, wallThickness * 0.9, stackHeight * 0.19);
                positionObstacleRect(rotObstacle2, stackWidth * 0.58, grassTopPositionY - stackHeight * 0.48, wallThickness * 0.9, stackHeight * 0.20);
                break;
            case 9:
                configureFlappyGapWall(gapWallTop1, gapWallBottom1, stackWidth * 0.29, grassTopPositionY, grassTopPositionY * 0.40, gapOpeningHeight, wallThickness);
                configureFlappyGapWall(gapWallTop2, gapWallBottom2, stackWidth * 0.55, grassTopPositionY, grassTopPositionY * 0.56, gapOpeningHeight, wallThickness);
                break;
            case 10:
                positionObstacleRect(obsRect1, stackWidth * 0.28, grassTopPositionY - stackHeight * 0.46, wallThickness, stackHeight * 0.24);
                positionObstacleRect(obsRect2, stackWidth * 0.47, grassTopPositionY - stackHeight * 0.50, wallThickness, stackHeight * 0.25);
                positionObstacleRect(rotObstacle1, stackWidth * 0.64, grassTopPositionY - stackHeight * 0.44, wallThickness * 0.9, stackHeight * 0.19);
                break;
            case 11:
                configureFlappyGapWall(gapWallTop1, gapWallBottom1, stackWidth * 0.26, grassTopPositionY, grassTopPositionY * 0.44, gapOpeningHeight * 0.95, wallThickness);
                positionObstacleRect(obsRect1, stackWidth * 0.48, grassTopPositionY - stackHeight * 0.36, wallThickness, stackHeight * 0.24);
                positionObstacleRect(obsRect2, stackWidth * 0.65, grassTopPositionY - stackHeight * 0.40, wallThickness, stackHeight * 0.24);
                break;
            case 12:
                configureFlappyGapWall(gapWallTop1, gapWallBottom1, stackWidth * 0.24, grassTopPositionY, grassTopPositionY * 0.38, gapOpeningHeight * 0.92, wallThickness);
                positionObstacleRect(obsRect1, stackWidth * 0.42, grassTopPositionY - stackHeight * 0.50, wallThickness, stackHeight * 0.25);
                positionObstacleRect(rotObstacle1, stackWidth * 0.52, grassTopPositionY - stackHeight * 0.52, wallThickness * 0.95, stackHeight * 0.20);
                positionObstacleRect(obsRect2, stackWidth * 0.61, grassTopPositionY - stackHeight * 0.48, wallThickness, stackHeight * 0.24);
                positionObstacleRect(rotObstacle2, stackWidth * 0.70, grassTopPositionY - stackHeight * 0.46, wallThickness * 0.95, stackHeight * 0.20);
                break;
            default:
                break;
        }
    }

    private void configureFlappyGapWall(
            Rectangle topWall,
            Rectangle bottomWall,
            double wallX,
            double grassTopPositionY,
            double gapCenterY,
            double gapHeight,
            double wallWidth) {
        double halfGap = gapHeight / 2.0;
        double topBottomY = Math.max(24.0, gapCenterY - halfGap);
        double bottomTopY = Math.min(grassTopPositionY - 24.0, gapCenterY + halfGap);
        double bottomHeight = Math.max(24.0, grassTopPositionY - bottomTopY);

        positionObstacleRect(topWall, wallX, 0.0, wallWidth, topBottomY);
        positionObstacleRect(bottomWall, wallX, bottomTopY, wallWidth, bottomHeight);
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
        rect.setTranslateX(0.0);
        rect.setTranslateY(0.0);
        rect.setRotate(0.0);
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

        Runnable onShotStop = () -> {
            double distance = Physics.getTotalDisplacement(velocity, angle);
            boolean scored = score.isAGoal();
            handleShotFinished(distance);
            if (!scored) {
                animator.reset();
            }
            setAimLineVisible(!scored && !levelWon && shotsUsed < maxShots);
            updateAimLine();
        };

        animator.setOnFinished(onShotStop);
        animator.setObstacle(onShotStop);

        addVisibleObstacle(pngObstacle);
        addVisibleObstacle(obsRect1);
        addVisibleObstacle(obsRect2);
        addVisibleObstacle(obsRect3);
        addVisibleObstacle(rotObstacle1);
        addVisibleObstacle(rotObstacle2);
        addVisibleObstacle(gapWallTop1);
        addVisibleObstacle(gapWallBottom1);
        addVisibleObstacle(gapWallTop2);
        addVisibleObstacle(gapWallBottom2);
    }

    private void addVisibleObstacle(Node obstacle) {
        if (obstacle != null && obstacle.isVisible()) {
            animator.addObstacle(obstacle);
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
        SoundEffectManager.playKick();

        distanceLabel.setText(String.format("%.2f", Physics.getTotalDisplacement(velocity, angle)));
        timeLabel.setText(String.format("%.2f", Physics.getTotalTime(velocity, angle)));
        heightLabel.setText(String.format("%.2f", Physics.getMaxHeight(velocity, angle)));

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
            SoundEffectManager.playGoalCelebration();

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
            SoundEffectManager.playOutOfShotsBoo();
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

    private void updateLevelLabel() {
        levelLabel.setText("Level " + currentLevel);
    }

    private void updateShotsLabel() {
        int remaining = Math.max(0, maxShots - shotsUsed);
        shotsLabel.setText(remaining + " / " + maxShots);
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

    private void stopActiveAnimationsAndMusic() {
        MusicManager.stop();
        obstacleAnimator.stopAll();
        if (animator != null) {
            animator.stop();
        }
    }

    @FXML
    private void onLoseRestartButtonPressed(ActionEvent event) throws IOException {
        onResetButtonPressed(event);
    }

    @FXML
    private void onLoseMenuButtonPressed(ActionEvent event) throws IOException {
        stopActiveAnimationsAndMusic();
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
        stopActiveAnimationsAndMusic();
        App.setRootAndGetLoader("LevelScreen");
    }

    @FXML
    private void onExitGameButtonPressed(ActionEvent event) {
        stopActiveAnimationsAndMusic();
        Platform.exit();
        System.exit(0);
    }

    @FXML
    private void onResetButtonPressed(ActionEvent event) throws IOException {
        distanceLabel.setText("0.00");
        timeLabel.setText("0.00");
        heightLabel.setText("0.00");

        shotsUsed = 0;
        levelWon = false;
        updateShotsLabel();
        updateLevelLabel();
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
}
