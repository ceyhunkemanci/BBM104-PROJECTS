import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Random;

public class GameEngine {

    public enum GameState {
        PLAYING, PAUSED, GAME_OVER
    }

    private GameState gameState;
    private PlayerTank playerTank;
    private List<EnemyTank> enemyTanks;
    private List<Bullet> bullets;
    private List<Wall> walls;
    private List<Explosion> explosions;
    private int score;
    private int lives;
    private Random random;

    private long respawnStartTime;
    private boolean playerRespawning;
    private long lastEnemySpawn;
    private boolean pauseKeyPressed;

    public GameEngine() {
        enemyTanks = new ArrayList<>();
        bullets = new ArrayList<>();
        walls = new ArrayList<>();
        explosions = new ArrayList<>();
        random = new Random();
        gameState = GameState.PLAYING;
        playerRespawning = false;
    }

    public void initializeGame() {
        gameState = GameState.PLAYING;
        score = 0;
        lives = 3;
        playerRespawning = false;

        enemyTanks.clear();
        bullets.clear();
        explosions.clear();

        playerTank = new PlayerTank(400, 700);

        createWalls();
        createInitialEnemyTanks();

        lastEnemySpawn = System.nanoTime();
    }

    private void createWalls() {
        walls.clear();
        walls.add(new Wall(350, 100, 100, 20));
        walls.add(new Wall(150, 200, 20, 100));
        walls.add(new Wall(630, 200, 20, 100));
        walls.add(new Wall(300, 350, 200, 20));
        walls.add(new Wall(390, 370, 20, 100));
        walls.add(new Wall(200, 550, 100, 20));
        walls.add(new Wall(500, 550, 100, 20));
    }

    private void createInitialEnemyTanks() {
        enemyTanks.add(new EnemyTank(100, 50));
        enemyTanks.add(new EnemyTank(700, 50));
        enemyTanks.add(new EnemyTank(400, 50));
    }

    public void update(Set<KeyCode> pressedKeys) {
        handlePauseControls(pressedKeys);

        if (gameState == GameState.PAUSED) {
            handlePauseMenuControls(pressedKeys);
            return;
        }

        if (gameState == GameState.GAME_OVER) {
            handleGameOverControls(pressedKeys);
            return;
        }

        handlePlayerRespawn();
        handleEnemySpawn();

        // Update player tank
        if (playerTank != null && playerRespawning == false) {
            playerTank.update(pressedKeys, walls);

            if (pressedKeys.contains(KeyCode.X)) {
                Bullet bullet = playerTank.shoot();
                if (bullet != null) {
                    bullets.add(bullet);
                }
            }
        }

        // Update enemy tanks
        for (int i = 0; i < enemyTanks.size(); i++) {
            EnemyTank enemy = enemyTanks.get(i);
            enemy.update(walls);

            // Random shooting
            if (random.nextInt(120) == 0) {
                Bullet bullet = enemy.shoot();
                if (bullet != null) {
                    bullets.add(bullet);
                }
            }
        }

        updateBullets();
        updateExplosions();
        checkCollisions();
        cleanupObjects();
    }

    private void handlePauseControls(Set<KeyCode> pressedKeys) {
        if (pressedKeys.contains(KeyCode.P) && pauseKeyPressed == false) {
            if (gameState == GameState.PLAYING) {
                gameState = GameState.PAUSED;
            } else if (gameState == GameState.PAUSED) {
                gameState = GameState.PLAYING;
            }
            pauseKeyPressed = true;
        } else if (pressedKeys.contains(KeyCode.P) == false) {
            pauseKeyPressed = false;
        }
    }

    private void handlePauseMenuControls(Set<KeyCode> pressedKeys) {
        if (pressedKeys.contains(KeyCode.R)) {
            initializeGame();
        }
        if (pressedKeys.contains(KeyCode.ESCAPE)) {
            System.exit(0);
        }
    }

    private void handleGameOverControls(Set<KeyCode> pressedKeys) {
        if (pressedKeys.contains(KeyCode.R)) {
            initializeGame();
        }
        if (pressedKeys.contains(KeyCode.ESCAPE)) {
            System.exit(0);
        }
    }

    private void handlePlayerRespawn() {
        if (playerRespawning == true) {
            long currentTime = System.nanoTime();
            if (currentTime - respawnStartTime > 2000000000L) {
                playerTank = new PlayerTank(400, 700);
                playerRespawning = false;
            }
        }
    }

    private void handleEnemySpawn() {
        long currentTime = System.nanoTime();
        if (currentTime - lastEnemySpawn > 10000000000L && enemyTanks.size() < 6) {
            double spawnX = 20 + random.nextDouble() * (760 - Tank.TANK_SIZE);
            enemyTanks.add(new EnemyTank(spawnX, 50));
            lastEnemySpawn = currentTime;
        }
    }

    private void updateBullets() {
        for (int i = 0; i < bullets.size(); i++) {
            bullets.get(i).update();
        }
    }

    private void updateExplosions() {
        for (int i = 0; i < explosions.size(); i++) {
            explosions.get(i).update();
        }
    }

    private void checkCollisions() {
        // Check bullet collisions with walls and boundaries
        for (int i = 0; i < bullets.size(); i++) {
            Bullet bullet = bullets.get(i);

            for (int j = 0; j < walls.size(); j++) {
                Wall wall = walls.get(j);
                if (bullet.checkHit(wall)) {
                    bullet.setDestroyed(true);
                    explosions.add(new Explosion(bullet.getX(), bullet.getY(), false));
                }
            }

            if (bullet.getX() <= 20 || bullet.getX() >= 780 ||
                    bullet.getY() <= 20 || bullet.getY() >= 780) {
                bullet.setDestroyed(true);
                explosions.add(new Explosion(bullet.getX(), bullet.getY(), false));
            }
        }

        // Check player bullets hitting enemies
        if (playerTank != null && playerRespawning == false) {
            for (int i = 0; i < bullets.size(); i++) {
                Bullet bullet = bullets.get(i);
                if (bullet.isFromPlayer() == true) {
                    for (int j = 0; j < enemyTanks.size(); j++) {
                        EnemyTank enemy = enemyTanks.get(j);
                        if (bullet.checkHit(enemy) && enemy.isDestroyed() == false) {
                            bullet.setDestroyed(true);
                            enemy.setDestroyed(true);
                            score = score + 100;
                            explosions.add(new Explosion(enemy.getX() + Tank.TANK_SIZE/2,
                                    enemy.getY() + Tank.TANK_SIZE/2, true));
                        }
                    }
                }
            }
        }

        // Check enemy bullets hitting player
        if (playerTank != null && playerRespawning == false) {
            for (int i = 0; i < bullets.size(); i++) {
                Bullet bullet = bullets.get(i);
                if (bullet.isFromPlayer() == false && bullet.checkHit(playerTank)) {
                    bullet.setDestroyed(true);
                    lives = lives - 1;
                    explosions.add(new Explosion(playerTank.getX() + Tank.TANK_SIZE/2,
                            playerTank.getY() + Tank.TANK_SIZE/2, true));

                    if (lives <= 0) {
                        gameState = GameState.GAME_OVER;
                        playerTank = null;
                    } else {
                        playerTank = null;
                        playerRespawning = true;
                        respawnStartTime = System.nanoTime();
                    }
                }
            }
        }
    }

    private void cleanupObjects() {
        // Remove destroyed bullets
        for (int i = bullets.size() - 1; i >= 0; i--) {
            if (bullets.get(i).isDestroyed() == true) {
                bullets.remove(i);
            }
        }

        // Remove destroyed enemy tanks
        for (int i = enemyTanks.size() - 1; i >= 0; i--) {
            if (enemyTanks.get(i).isDestroyed() == true) {
                enemyTanks.remove(i);
            }
        }

        // Remove finished explosions
        for (int i = explosions.size() - 1; i >= 0; i--) {
            if (explosions.get(i).isFinished() == true) {
                explosions.remove(i);
            }
        }
    }

    public void render(GraphicsContext gc) {
        gc.setFill(Color.GRAY);
        for (int i = 0; i < walls.size(); i++) {
            walls.get(i).render(gc);
        }

        // Render player with blinking effect during respawn
        if (playerTank != null) {
            if (playerRespawning == false || (System.nanoTime() / 200000000) % 2 == 0) {
                playerTank.render(gc);
            }
        }

        for (int i = 0; i < enemyTanks.size(); i++) {
            enemyTanks.get(i).render(gc);
        }

        for (int i = 0; i < bullets.size(); i++) {
            bullets.get(i).render(gc);
        }

        for (int i = 0; i < explosions.size(); i++) {
            explosions.get(i).render(gc);
        }

        renderUI(gc);

        if (gameState == GameState.PAUSED) {
            renderPauseMenu(gc);
        }

        if (gameState == GameState.GAME_OVER) {
            renderGameOverScreen(gc);
        }
    }

    private void renderUI(GraphicsContext gc) {
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        gc.fillText("Score: " + score, 10, 20);
        gc.fillText("Lives: " + lives, 10, 40);
    }

    private void renderPauseMenu(GraphicsContext gc) {
        gc.setFill(Color.color(0, 0, 0, 0.7));
        gc.fillRect(0, 0, 800, 800);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        gc.fillText("PAUSED", 300, 350);

        gc.setFont(Font.font("Arial", FontWeight.NORMAL, 20));
        gc.fillText("Press R to Restart", 320, 420);
        gc.fillText("Press ESC to Exit", 330, 450);
        gc.fillText("Press P to Continue", 315, 480);
    }

    private void renderGameOverScreen(GraphicsContext gc) {
        gc.setFill(Color.color(0, 0, 0, 0.8));
        gc.fillRect(0, 0, 800, 800);

        gc.setFill(Color.RED);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        gc.fillText("GAME OVER", 270, 350);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        gc.fillText("Final Score: " + score, 330, 400);

        gc.setFont(Font.font("Arial", FontWeight.NORMAL, 20));
        gc.fillText("Press R to Restart", 320, 450);
        gc.fillText("Press ESC to Exit", 330, 480);
    }

    public int getScore() {
        return score;
    }

    public int getLives() {
        return lives;
    }

    public GameState getGameState() {
        return gameState;
    }
}