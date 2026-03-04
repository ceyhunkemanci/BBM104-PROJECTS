import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.image.Image;
import java.util.List;

public abstract class Tank {

    public static final int TANK_SIZE = 30;
    protected int tankSpeed = 2;

    protected double x, y;
    protected Direction direction;
    protected Color tankColor;
    protected boolean destroyed;
    protected long timeWhenLastShot;
    protected long timeToWaitBetweenShots = 500000000; // 0.5 seconds
    protected Image tankPicture1, tankPicture2;
    protected boolean useFirstPicture = true;
    protected long timeWhenLastAnimationChanged = 0;
    protected long timeToWaitForAnimation = 200000000; // 0.2 seconds

    public enum Direction {
        UP(0, -1),
        DOWN(0, 1),
        LEFT(-1, 0),
        RIGHT(1, 0);

        public final int dx, dy;

        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }
    }

    public Tank(double x, double y, Color color, Image picture1, Image picture2) {
        this.x = x;
        this.y = y;
        this.tankColor = color;
        this.tankPicture1 = picture1;
        this.tankPicture2 = picture2;
        this.direction = Direction.UP;
        this.destroyed = false;
        this.timeWhenLastShot = 0;
    }

    public void move(Direction newDirection, List<Wall> wallList) {
        this.direction = newDirection;

        double newX = x + direction.dx * tankSpeed;
        double newY = y + direction.dy * tankSpeed;

        // Check boundaries
        if (newX < 20 || newX > 800 - 20 - TANK_SIZE ||
                newY < 20 || newY > 800 - 20 - TANK_SIZE) {
            return;
        }

        // Check wall collisions
        for (int i = 0; i < wallList.size(); i++) {
            Wall wall = wallList.get(i);
            if (willHitWall(newX, newY, wall) == true) {
                return;
            }
        }

        x = newX;
        y = newY;
    }

    private boolean willHitWall(double newX, double newY, Wall wall) {
        if (newX < wall.getX() + wall.getWidth() &&
                newX + TANK_SIZE > wall.getX() &&
                newY < wall.getY() + wall.getHeight() &&
                newY + TANK_SIZE > wall.getY()) {
            return true;
        }
        return false;
    }

    public Bullet shoot() {
        long timeNow = System.nanoTime();
        if (timeNow - timeWhenLastShot < timeToWaitBetweenShots) {
            return null;
        }

        timeWhenLastShot = timeNow;

        // Shoot bullet from tank center
        double bulletX = x + TANK_SIZE / 2;
        double bulletY = y + TANK_SIZE / 2;

        boolean isPlayerBullet = false;
        if (this instanceof PlayerTank) {
            isPlayerBullet = true;
        }

        return new Bullet(bulletX, bulletY, direction, isPlayerBullet);
    }

    public void render(GraphicsContext gc) {
        if (destroyed == true) {
            return;
        }

        // Change image for animation
        long timeNow = System.nanoTime();
        if (timeNow - timeWhenLastAnimationChanged > timeToWaitForAnimation) {
            if (useFirstPicture == true) {
                useFirstPicture = false;
            } else {
                useFirstPicture = true;
            }
            timeWhenLastAnimationChanged = timeNow;
        }

        Image currentPicture;
        if (useFirstPicture == true) {
            currentPicture = tankPicture1;
        } else {
            currentPicture = tankPicture2;
        }

        if (currentPicture != null) {
            // Draw tank image and rotate it
            gc.save();
            gc.translate(x + TANK_SIZE/2, y + TANK_SIZE/2);

            // Rotate based on direction
            if (direction == Direction.RIGHT) {
                // No rotation
            } else if (direction == Direction.LEFT) {
                gc.rotate(180);
            } else if (direction == Direction.UP) {
                gc.rotate(-90);
            } else if (direction == Direction.DOWN) {
                gc.rotate(90);
            }

            gc.drawImage(currentPicture, -TANK_SIZE/2, -TANK_SIZE/2, TANK_SIZE, TANK_SIZE);
            gc.restore();
        } else {
            // Draw simple tank if no image
            gc.setFill(tankColor);
            gc.fillRect(x, y, TANK_SIZE, TANK_SIZE);

            // Show direction
            gc.setFill(Color.BLACK);
            double centerX = x + TANK_SIZE / 2;
            double centerY = y + TANK_SIZE / 2;

            if (direction == Direction.UP) {
                gc.fillRect(centerX - 2, y, 4, 8);
            } else if (direction == Direction.DOWN) {
                gc.fillRect(centerX - 2, y + TANK_SIZE - 8, 4, 8);
            } else if (direction == Direction.LEFT) {
                gc.fillRect(x, centerY - 2, 8, 4);
            } else if (direction == Direction.RIGHT) {
                gc.fillRect(x + TANK_SIZE - 8, centerY - 2, 8, 4);
            }
        }
    }

    public boolean checkHit(Object other) {
        if (other instanceof Tank) {
            Tank otherTank = (Tank) other;
            if (x < otherTank.x + TANK_SIZE &&
                    x + TANK_SIZE > otherTank.x &&
                    y < otherTank.y + TANK_SIZE &&
                    y + TANK_SIZE > otherTank.y) {
                return true;
            }
        }
        return false;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    public void setDestroyed(boolean destroyed) {
        this.destroyed = destroyed;
    }

    public Direction getDirection() {
        return direction;
    }
}