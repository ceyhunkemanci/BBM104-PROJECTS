import javafx.scene.paint.Color;
import java.util.List;
import java.util.Random;

public class EnemyTank extends Tank {

    private Random randomGen;
    private long lastTimeDirectionChanged;
    private long timeToWaitBeforeDirectionChange = 2000000000L; // 2 seconds

    public EnemyTank(double x, double y) {
        super(x, y, Color.RED, TankGame.whiteTank1Image, TankGame.whiteTank2Image);
        this.randomGen = new Random();
        this.lastTimeDirectionChanged = System.nanoTime();
        Direction[] allDirections = Direction.values();
        this.direction = allDirections[randomGen.nextInt(4)];
    }

    public void update(List<Wall> wallList) {
        if (destroyed == true) {
            return;
        }

        long currentTime = System.nanoTime();

        // Check if time has passed to change direction
        if (currentTime - lastTimeDirectionChanged > timeToWaitBeforeDirectionChange) {
            changeMyDirection();
            lastTimeDirectionChanged = currentTime;
        }

        // Move tank
        double oldPosX = x;
        double oldPosY = y;
        move(direction, wallList);

        // If can't move, change direction
        if (x == oldPosX && y == oldPosY) {
            changeMyDirection();
        }
    }

    private void changeMyDirection() {
        Direction[] allDirections = Direction.values();
        Direction newDirection;

        // Don't go backwards
        do {
            newDirection = allDirections[randomGen.nextInt(4)];
        } while (newDirection == getOppositeDirection(direction));

        direction = newDirection;
    }

    private Direction getOppositeDirection(Direction currentDir) {
        if (currentDir == Direction.UP) {
            return Direction.DOWN;
        } else if (currentDir == Direction.DOWN) {
            return Direction.UP;
        } else if (currentDir == Direction.LEFT) {
            return Direction.RIGHT;
        } else if (currentDir == Direction.RIGHT) {
            return Direction.LEFT;
        } else {
            return Direction.UP;
        }
    }
}