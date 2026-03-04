import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.animation.AnimationTimer;
import javafx.scene.image.Image;
import java.util.Set;
import java.util.HashSet;

public class TankGame extends Application {

    // Canvas for drawing the game
    private Canvas canvas;
    // Graphics context for drawing operations
    private GraphicsContext gc;
    // Main game logic handler
    private GameEngine gameEngine;
    // Set to track which keys are currently pressed
    private Set<KeyCode> pressedKeys = new HashSet<>();

    // Static images used throughout the game
    public static Image wallImage;
    public static Image bulletImage;
    public static Image explosionImage;
    public static Image smallExplosionImage;
    public static Image yellowTank1Image;
    public static Image yellowTank2Image;
    public static Image whiteTank1Image;
    public static Image whiteTank2Image;

    @Override
    public void start(Stage primaryStage) {
        // Load all game assets first
        loadAssets();

        // Set window title
        primaryStage.setTitle("Tank 2025");

        // Create canvas with 800x800 size
        canvas = new Canvas(800, 800);
        gc = canvas.getGraphicsContext2D();

        // Create root pane and add canvas to it
        Pane root = new Pane();
        root.getChildren().add(canvas);

        // Create scene with black background
        Scene scene = new Scene(root, 800, 800);
        scene.setFill(Color.BLACK);

        // Set up key event handlers
        scene.setOnKeyPressed(e -> pressedKeys.add(e.getCode()));
        scene.setOnKeyReleased(e -> pressedKeys.remove(e.getCode()));

        // Initialize game engine
        gameEngine = new GameEngine();
        gameEngine.initializeGame();

        // Create main game loop
        AnimationTimer gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                // Update game logic
                gameEngine.update(pressedKeys);
                // Draw everything on screen
                render();
            }
        };

        // Configure and show the window
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        // Make canvas focusable for key events
        canvas.setFocusTraversable(true);
        canvas.requestFocus();

        // Start the game loop
        gameLoop.start();
    }

    // Load all game images from assets folder
    private void loadAssets() {
        try {
            wallImage = new Image("file:assets/wall.png");
            bulletImage = new Image("file:assets/bullet.png");
            explosionImage = new Image("file:assets/explosion.png");
            smallExplosionImage = new Image("file:assets/smallExplosion.png");
            yellowTank1Image = new Image("file:assets/yellowTank1.png");
            yellowTank2Image = new Image("file:assets/yellowTank2.png");
            whiteTank1Image = new Image("file:assets/whiteTank1.png");
            whiteTank2Image = new Image("file:assets/whiteTank2.png");
        } catch (Exception e) {
            System.err.println("Asset loading failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Main rendering method - draws everything on screen
    private void render() {
        // Clear screen with black background
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, 800, 800);

        // Draw border walls
        drawBorder();
        // Let game engine draw all game objects
        gameEngine.render(gc);

        // Draw UI elements (score and lives)
        gc.setFill(Color.WHITE);
        gc.fillText("Score: " + gameEngine.getScore(), 10, 20);
        gc.fillText("Lives: " + gameEngine.getLives(), 10, 40);
    }

    // Draw border walls around the game area
    private void drawBorder() {
        if (wallImage != null) {
            // Draw top border
            for (int x = 0; x < 800; x += 20) {
                gc.drawImage(wallImage, x, 0, 20, 20);
            }
            // Draw bottom border
            for (int x = 0; x < 800; x += 20) {
                gc.drawImage(wallImage, x, 780, 20, 20);
            }
            // Draw left border
            for (int y = 0; y < 800; y += 20) {
                gc.drawImage(wallImage, 0, y, 20, 20);
            }
            // Draw right border
            for (int y = 0; y < 800; y += 20) {
                gc.drawImage(wallImage, 780, y, 20, 20);
            }
        } else {
            // If wall image is not available, draw simple gray rectangles
            gc.setFill(Color.GRAY);
            gc.fillRect(0, 0, 800, 20);
            gc.fillRect(0, 780, 800, 20);
            gc.fillRect(0, 0, 20, 800);
            gc.fillRect(780, 0, 20, 800);
        }
    }

}