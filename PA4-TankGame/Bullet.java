import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.image.Image;

public class Bullet {

    private int bulletSize = 4;
    private int speed = 5;

    private double posX, posY;
    private Tank.Direction bulletDirection;
    private boolean isDestroyed;
    private boolean isPlayerBullet;

    public Bullet(double x, double y, Tank.Direction dir, boolean fromPlayer) {
        this.posX = x;
        this.posY = y;
        this.bulletDirection = dir;
        this.isDestroyed = false;
        this.isPlayerBullet = fromPlayer;
    }

    public void update() {
        if (isDestroyed == true) {
            return;
        }

        // Move bullet in direction
        posX = posX + bulletDirection.dx * speed;
        posY = posY + bulletDirection.dy * speed;
    }

    public void render(GraphicsContext gc) {
        if (isDestroyed == true) {
            return;
        }

        if (TankGame.bulletImage != null) {
            gc.drawImage(TankGame.bulletImage, posX - bulletSize, posY - bulletSize, bulletSize * 2, bulletSize * 2);
        } else {
            // Draw simple bullet if no image
            if (isPlayerBullet == true) {
                gc.setFill(Color.YELLOW);
            } else {
                gc.setFill(Color.RED);
            }
            gc.fillOval(posX - bulletSize/2, posY - bulletSize/2, bulletSize, bulletSize);
        }
    }

    public boolean checkHit(Object target) {
        if (target instanceof Tank) {
            Tank tank = (Tank) target;
            if (posX >= tank.getX() && posX <= tank.getX() + Tank.TANK_SIZE &&
                    posY >= tank.getY() && posY <= tank.getY() + Tank.TANK_SIZE) {
                return true;
            }
        } else if (target instanceof Wall) {
            Wall wall = (Wall) target;
            if (posX >= wall.getX() && posX <= wall.getX() + wall.getWidth() &&
                    posY >= wall.getY() && posY <= wall.getY() + wall.getHeight()) {
                return true;
            }
        }
        return false;
    }

    public double getX() {
        return posX;
    }

    public double getY() {
        return posY;
    }

    public boolean isDestroyed() {
        return isDestroyed;
    }

    public void setDestroyed(boolean destroyed) {
        this.isDestroyed = destroyed;
    }

    public boolean isFromPlayer() {
        return isPlayerBullet;
    }
}