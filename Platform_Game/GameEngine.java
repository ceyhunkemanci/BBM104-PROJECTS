import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;

public class GameEngine extends Application {
    private final Pane gameRoot = new Pane();
    private final StackPane mainRoot = new StackPane();
    private static final int GAME_WIDTH = 960, GAME_HEIGHT = 480;
    private static final int VIEWPORT_WIDTH = 480, VIEWPORT_HEIGHT = 480;
    private Label scoreLabel;
    private Label spikesLabel;
    private Label applesLabel;
    boolean wPressed;
    boolean aPressed;
    boolean dPressed;
    boolean spacePressed;
    double verticalVelocity = 0;
    boolean canJump = false;
    int score = 0;
    int eatenApples = 0;
    long lastSpawnTime = 0;
    ArrayList<Terrain> terrainList = new ArrayList<Terrain>();
    ArrayList<Block> blockList = new ArrayList<Block>();
    ArrayList<Player> playerList = new ArrayList<Player>();
    ArrayList<Spike> spikeList = new ArrayList<Spike>();
    ArrayList<Apple> appleList = new ArrayList<Apple>();
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        // Uses a StackPane to overlay the UI components atop the game world.
        gameRoot.setPrefSize(GAME_WIDTH, GAME_HEIGHT);
        mainRoot.getChildren().add(gameRoot);
        reset();

        // Initializes the background image for the game environment.
        gameRoot.setBackground(new Background(new BackgroundImage(
                new Image(new File("assets/Background(960x480x1).png").toURI().toString()), null, null, null, null)));

        Scene scene = new Scene(mainRoot, VIEWPORT_WIDTH, VIEWPORT_HEIGHT);

        // TO DO:

        // Implement keyboard controls using scene.setOnKeyPressed and
        // scene.setOnKeyReleased below to handle inputs.

        // It is enough assigning the values to attributes for now, you will handle the
        // rest in the update method. It is also enough to handle the following inputs:
        // (A or left arrow) and (D or right arrow) for horizontal movement,
        // (W or up arrow) for jump,
        // Space for spike destroyer.
        
        

        scene.setOnKeyPressed(e -> {
            // Example for KeyPressed:
            // if (e.getCode() == KeyCode.ENTER) enterPressed = true;
            if (e.getCode() == KeyCode.W){
                wPressed = true;
            }
            if (e.getCode() == KeyCode.A){
                aPressed = true;
            }
            if (e.getCode() == KeyCode.D){
                dPressed = true;
            }
            if (e.getCode() == KeyCode.SPACE){
                spacePressed = true;
            }
        });

        scene.setOnKeyReleased(e -> {
            // Example for KeyReleased:
            // if (e.getCode() == KeyCode.ENTER) enterPressed = false;
            if (e.getCode() == KeyCode.W){
                wPressed = false;
            }
            if (e.getCode() == KeyCode.A){
                aPressed = false;
            }
            if (e.getCode() == KeyCode.D){
                dPressed = false;
            }
            if (e.getCode() == KeyCode.SPACE){
                spacePressed = false;
            }
        });

        // Configures stage properties and displays the primary scene.
        stage.setTitle("BBM104 Assignment 3 Platform Game");
        stage.setScene(scene);
        stage.show();
        gameRoot.requestFocus();

        // Initializes and starts the primary game loop.
        new GameLoop().start();

    }

    private void reset() {
        // Resets the game world state and reinitializes UI labels.
        gameRoot.getChildren().clear();
        gameRoot.setTranslateX(0);
        gameRoot.setTranslateY(0);

        ImageView background = new ImageView(new Image(new File("assets/Background(960x480x1).png").toURI().toString()));
        background.setFitWidth(GAME_WIDTH);
        background.setFitHeight(GAME_HEIGHT);
        gameRoot.getChildren().add(background);

        if (scoreLabel == null) {
            scoreLabel = new Label("Score: 0");
            scoreLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
            StackPane.setAlignment(scoreLabel, Pos.BOTTOM_LEFT);
            StackPane.setMargin(scoreLabel, new Insets(0, 0, 5, 10));
            mainRoot.getChildren().add(scoreLabel);

            spikesLabel = new Label("Spikes: 0");
            spikesLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
            StackPane.setAlignment(spikesLabel, Pos.BOTTOM_RIGHT);
            StackPane.setMargin(spikesLabel, new Insets(0, 10, 5, 0));
            mainRoot.getChildren().add(spikesLabel);

            applesLabel = new Label("Apples: 0");
            applesLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
            StackPane.setAlignment(applesLabel, Pos.BOTTOM_CENTER);
            StackPane.setMargin(applesLabel, new Insets(0, 0, 5, 0));
            mainRoot.getChildren().add(applesLabel);
        } else {
            scoreLabel.setText("Score: 0");
            spikesLabel.setText("Spikes: 0");
            applesLabel.setText("Apples: 0");
        }

        scoreLabel.toFront();
        spikesLabel.toFront();
        applesLabel.toFront();

        // TO DO:

        // First, you should reset all the game attributes to their initial values.
        // Don't forget to clear all the GameObject lists.

        // Read the level.txt file line by line and parse the object's information.
        // There are 3 elements for each line (object) which are separated by spaces.
        // The first element is the type of the object, a String.
        // The second element is the x coordinate of the object, a double.
        // The third element is the y coordinate of the object, a double.

        // Use these elements to create the corresponding game objects and add them to
        // the game root. You can use the following code snippet:
        // obj.setLayoutX(Double.parseDouble(p[1]));
        // obj.setLayoutY(Double.parseDouble(p[2]));
        // gameRoot.getChildren().add(obj);

        // You should also add the created objects to the appropriate GameObject lists.
        if (terrainList != null) terrainList.clear();
        
        if (blockList != null) blockList.clear();
        
        if (playerList != null) playerList.clear();

        if (spikeList != null) spikeList.clear();

        if (appleList != null) appleList.clear();

        verticalVelocity = 0;
        canJump = false;
        score = 0;
        eatenApples = 0;
        lastSpawnTime = 0;

        String terrainPath = "assets/Terrain(48x48x1).png";
        double terrainW = 48;
        double terrainH = 48;

        String blockPath = "assets/Block(20x20x1).png";
        double blockW = 20;
        double blockH = 20;

        String playerPath = "assets/Player(22x26x11).png";
        double playerW = 22;
        double playerH = 26;

        try {
            Scanner scanner = new Scanner(new File("level.txt"));
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
            
                String[] p = line.split(",");
            
                String type = p[0];
                double x = Double.parseDouble(p[1]);
                double y = Double.parseDouble(p[2]);
                if (type.equals("Terrain")){
                    Terrain terrain = new Terrain(terrainPath, terrainW, terrainH);
                    terrainList.add(terrain);
                    terrain.setLayoutX(x);
                    terrain.setLayoutY(y);
                    gameRoot.getChildren().add(terrain);

                }
                else if (type.equals("Block")){
                    Block block = new Block(blockPath, blockW, blockH);
                    blockList.add(block);
                    block.setLayoutX(x);
                    block.setLayoutY(y);
                    gameRoot.getChildren().add(block);
                }
                else if (type.equals("Player")){
                    Player player = new Player(playerPath, playerW, playerH);
                    playerList.add(player);
                    player.setLayoutX(x);
                    player.setLayoutY(y);
                    gameRoot.getChildren().add(player);
                }
                
            }
            scanner.close();
        }
        catch(FileNotFoundException e){
            System.out.println("File cannot found");
        };
    }

    private boolean isInvalid(GameObject obj) {

        // TO DO:

        // You should check if the object is out of game bounds (using GAME_WIDTH and
        // GAME_HEIGHT) or if it intersects with any game object.
        // If it is out of bounds or intersects with any game object, return true.

        // Note: You may think about (temporarily) adding or subtracting a small
        // value (like 0.1) from the coordinates (x and y) to avoid returning "true"
        // when the object is not actually intersecting but just touching the border
        // of the other object.

        // Hint: You can use
        // object1.getBoundsInParent().intersects(object2.getBoundsInParent()) to check
        // collisions.

        // Additionally, if needed, you can use:
        // object.getLayoutX() or object.getLayoutY() to get the coordinates.
        // object.getMinX(), object.getMaxX(), object.getMinY(), object.getMaxY() to
        // get the minimum and maximum x and y coordinates of the object.
        // The width and height of the object can be calculated by
        // object.getObjectWidth() and object.getObjectHeight() respectively.

        // or true;
        double oldX = obj.getLayoutX();
        double oldY = obj.getLayoutY();
        boolean invalid = false;

        obj.setLayoutX(oldX + 0.1);
        obj.setLayoutY(oldY + 0.1);

        if ((obj.getLayoutX() + obj.getObjectWidth()) > GAME_WIDTH || obj.getLayoutX() < 0 ){
            invalid = true;
        }
        if ((obj.getLayoutY() + obj.getObjectHeight()) > GAME_HEIGHT || obj.getLayoutY() < 0 ){
            invalid = true;
        }
        
        for (GameObject compare_object : terrainList){
            if(!obj.equals(compare_object) && (obj.getBoundsInParent().intersects(compare_object.getBoundsInParent())) ){
                invalid = true;
            }
        }
        for (GameObject compare_object : blockList){
            if(!obj.equals(compare_object) && (obj.getBoundsInParent().intersects(compare_object.getBoundsInParent())) ){
                invalid = true;
            }
        }
        for (GameObject compare_object : playerList){
            if(!obj.equals(compare_object) && (obj.getBoundsInParent().intersects(compare_object.getBoundsInParent())) ){
                invalid = true;
            }
        }
        obj.setLayoutX(oldX);
        obj.setLayoutY(oldY);

        return invalid;
    }

    private void spawn() {

        // TO DO:

        // You need to place a spike and 2 apples on the game screen.

        // Randomly select a platform (a terrain or a block) from the game screen
        // (You can use your GameObject lists). Check if the top of the selected
        // platform is available for spike spawning (using isInvalid() method).
        // If so, determine the x and y coordinates of newly spawned spike (You should
        // also place the spike above the platform in a random position but not outside
        // the platform horizontally) and add it to the screen and appropriate
        // GameObject list. You can use gameRoot.getChildren().add(object) to add
        // objects to the screen.

        // Randomly select 2 empty coordinates to place 2 apples. You can check if a
        // coordinate is empty by checking if it intersects with any existing object.
        // If the space is empty, place the apple there. They can fly in the air.
        // You should add them to the screen and appropriate GameObject list as well.

        // Note: Apples and Spikes can overlap each other. It means that if the game is
        // open for hours, the game must continue spawning apples and spikes. It is
        // enough only checking the collision cases for player, blocks and terrains.
        Random random = new Random();

        boolean spawned = false;
        int spikeTries = 0;
            
        while (!spawned && spikeTries < 100) {
            spikeTries++;
            GameObject platform;
        
            if (random.nextBoolean()) {
                platform = terrainList.get(random.nextInt(terrainList.size()));
            } else {
                platform = blockList.get(random.nextInt(blockList.size()));
            }
        
            Spike spike = new Spike("assets/Spike(14x7x1).png", 14, 7);
        
            double minX = platform.getLayoutX();
            double maxX = platform.getLayoutX() + platform.getObjectWidth() - spike.getObjectWidth();
        
            double spikeX = minX + random.nextDouble() * (maxX - minX);
            double spikeY = platform.getLayoutY() - spike.getObjectHeight() - 0.2;
        
            spike.setLayoutX(spikeX);
            spike.setLayoutY(spikeY);
        
            if (!isInvalid(spike)) {
                gameRoot.getChildren().add(spike);
                spikeList.add(spike);
                spawned = true;
            }
        }   
        int appleSpawned = 0;
        int tries = 0;

        while (appleSpawned < 2 && tries < 100) {
            tries++;
        
            Apple apple = new Apple("assets/Apple(16x18x17).png", 16, 18);
        
            double appleX = random.nextDouble() * (GAME_WIDTH - apple.getObjectWidth());
            double appleY = random.nextDouble() * (GAME_HEIGHT - apple.getObjectHeight());
        
            apple.setLayoutX(appleX);
            apple.setLayoutY(appleY);
        
            if (!isInvalid(apple)) {
                gameRoot.getChildren().add(apple);
                appleList.add(apple);
                appleSpawned++;
            }
        }
    }

    // --------------------------------------------------------------------
    // This update method is called automatically in every animation frame.
    // --------------------------------------------------------------------
    private void update() {

        // Updates the state of all active game entities.
        for (javafx.scene.Node node : gameRoot.getChildren()) {
            if (node instanceof GameObject) {
                ((GameObject) node).update();
            }
        }

        // TO DO:

        // Calculate horizontal change (-1 for left, 1 for right) based on the key
        // presses (You've already gotten their values in the start() method) and
        // update player's scale (direction) and position.
        // Hint: player.setScaleX(1) and player.setScaleX(-1) change the direction where
        // the player is looking.
        // Hint: player.setLayoutX(player.getLayoutX() + 1) and
        // player.setLayoutX(player.getLayoutX() - 1) move the player based on the
        // pressed keys. 1 and -1 represent the pixel value (only 1 for per frame) and
        // its direction (minus for left, plus for right).
        if (playerList.isEmpty()) {
            return;
        }

        Player player = playerList.get(0);
        int horizontalChange = 0;

        if (aPressed) {
            horizontalChange--;
        }
        if (dPressed) {
            horizontalChange++;
        }

        if (horizontalChange != 0) {
            player.setScaleX(horizontalChange);
            player.setLayoutX(player.getLayoutX() + horizontalChange);

            if (isInvalid(player)) {
                player.setLayoutX(player.getLayoutX() - horizontalChange);
            }
        }

        // Handle Vertical Movement & Gravity
        // If jump key is pressed, the player can jump only once. After jumping, it
        // must reach a top point and starts to fall down. This means player can't keep
        // jumping again and again before landing.
        // The top point which player can reach during jump should be approximately
        // 55-60 px above the ground.
        // 2. While jumping and falling, decrease vertical velocity by gravity
        // (0.1) for each frame. It means, player will slow down while going up and
        // speed up while falling down because of velocity decrease.
        // Hint: You can use a code like player.setLayoutY(player.getLayoutY() +
        // velocity)

        // IMPORTANT: After moving, use isInvalid() method to check for wall/platform
        // collisions. If it's invalid, move the player back to where it was before the
        // move!
        if (wPressed && canJump) {
            verticalVelocity = -3.4;
            canJump = false;
        }

        verticalVelocity += 0.1;
        player.setLayoutY(player.getLayoutY() + verticalVelocity);

        if (isInvalid(player)) {
            player.setLayoutY(player.getLayoutY() - verticalVelocity);
            if (verticalVelocity > 0) {
                canJump = true;
            }
            verticalVelocity = 0;
        }

        // Check for Spike Collisions (Game Over)
        // Hint: You can use
        // object1.getBoundsInParent().intersects(object2.getBoundsInParent()) to check
        // collisions between the player and all spikes. If it returns true, you
        // should call reset() method.
        for (Spike spike : spikeList) {
            if (player.getBoundsInParent().intersects(spike.getBoundsInParent())) {
                reset();
                return;
            }
        }

        // Handle Apple Collection
        // Check if player intersects with an apple with the same logic as spikes. If
        // hit, remove the corresponding apple from scene, remove it from the list and
        // decrease "Apples" label text by 1.
        // Hint: You can use gameRoot.getChildren().remove(object) to remove an object
        // from the scene. Don't forget to remove the same object from your apples list
        // as well. Because there is no apple like that anymore!
        // If you eat 2 apples, you must remove a random spike from the screen and
        // from the list with the same remove logic as apple collection. You must also
        // increase the Score Label and decrease the Spike Label by 1.

        // Hint: You can use:
        // applesLabel.setText("Apples: " + appleCount)
        // spikesLabel.setText("Spikes: " + spikeCount)
        // scoreLabel.setText("Score: " + score)
        for (int i = appleList.size() - 1; i >= 0; i--) {
            Apple apple = appleList.get(i);

            if (player.getBoundsInParent().intersects(apple.getBoundsInParent())) {
                gameRoot.getChildren().remove(apple);
                appleList.remove(i);
                eatenApples++;

                if (eatenApples == 2) {
                    score++;
                    eatenApples = 0;

                    if (!spikeList.isEmpty()) {
                        Random random = new Random();
                        int randomIndex = random.nextInt(spikeList.size());
                        Spike spike = spikeList.get(randomIndex);
                        gameRoot.getChildren().remove(spike);
                        spikeList.remove(randomIndex);
                    }
                }
            }
        }

        applesLabel.setText("Apples: " + appleList.size());
        spikesLabel.setText("Spikes: " + spikeList.size());
        scoreLabel.setText("Score: " + score);

        // Handle Spawning (Every 3 seconds)
        // Add code here to call spawn() every 3 seconds to generate new items (2 apples
        // and 1 spike). At the beginning of the game, you should spawn 2 apples and 1
        // spike. Don't forget to update the apple and spike count labels.
        // Hint: You can use System.currentTimeMillis() to check if 3 seconds have
        // passed.
        long currentTime = System.currentTimeMillis();

        if (lastSpawnTime == 0 || currentTime - lastSpawnTime >= 3000) {
            spawn();
            applesLabel.setText("Apples: " + appleList.size());
            spikesLabel.setText("Spikes: " + spikeList.size());
            lastSpawnTime = currentTime;
        }

        // Camera follow player
        // Make the game camera follow the player. The camera should move horizontally
        // with the player. The player should always be at the center of the screen,
        // and the camera (i.e., the entire map) should be scrolled accordingly.
        // Camera scrolling should stop when the window boundaries align with the
        // boundaries of the game world.
        // Hint: You can use gameRoot.setTranslateX(anyNumber) to scroll the entire game
        // screen.
        double targetX = VIEWPORT_WIDTH / 2.0 - player.getLayoutX() - player.getObjectWidth() / 2.0;
        double minX = VIEWPORT_WIDTH - GAME_WIDTH;

        if (targetX > 0) {
            targetX = 0;
        }
        if (targetX < minX) {
            targetX = minX;
        }

        gameRoot.setTranslateX(targetX);

        // Spike Destroyer Skill
        // If you have a score greater than or equal to 5, you can use a skill.
        // When the space key is pressed, remove the closest spike to the player
        // and subtract 5 points from the score label.
        // The spike also must be removed from the spikes list and the Spikes label.

        // Hint: If needed, you can use:
        // object.getLayoutX() or object.getLayoutY() to get the coordinates.
        // object.getMinX(), object.getMaxX(), object.getMinY(), object.getMaxY() to
        // get the minimum and maximum x and y coordinates of the object.
        // The width and height of the object can be calculated by
        // object.getObjectWidth() and object.getObjectHeight() respectively.
        if (spacePressed && score >= 5 && !spikeList.isEmpty()) {
            Spike closestSpike = spikeList.get(0);
            double playerCenterX = player.getLayoutX() + player.getObjectWidth() / 2.0;
            double playerCenterY = player.getLayoutY() + player.getObjectHeight() / 2.0;
            double closestDistance = Double.MAX_VALUE;

            for (Spike spike : spikeList) {
                double spikeCenterX = spike.getLayoutX() + spike.getObjectWidth() / 2.0;
                double spikeCenterY = spike.getLayoutY() + spike.getObjectHeight() / 2.0;
                double xDistance = playerCenterX - spikeCenterX;
                double yDistance = playerCenterY - spikeCenterY;
                double distance = xDistance * xDistance + yDistance * yDistance;

                if (distance < closestDistance) {
                    closestDistance = distance;
                    closestSpike = spike;
                }
            }

            gameRoot.getChildren().remove(closestSpike);
            spikeList.remove(closestSpike);
            score -= 5;
            spacePressed = false;

            spikesLabel.setText("Spikes: " + spikeList.size());
            scoreLabel.setText("Score: " + score);
        }

    }

    private class GameLoop extends AnimationTimer {
        @Override
        public void handle(long now) {
            update();
        }
    }
}
