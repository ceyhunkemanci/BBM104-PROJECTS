import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class Explosion {

    private double posX, posY;
    private Image explosionPicture;
    private long timeWhenStarted;
    private long howLongToShow = 500000000L; // 0.5 seconds
    private boolean isDone;
    private int explosionSize;

    public Explosion(double x, double y, boolean isBigExplosion) {
        this.posX = x;
        this.posY = y;
        this.timeWhenStarted = System.nanoTime();
        this.isDone = false;

        if (isBigExplosion == true) {
            this.explosionPicture = TankGame.explosionImage;
            this.explosionSize = 40; // Big explosion
        } else {
            this.explosionPicture = TankGame.smallExplosionImage;
            this.explosionSize = 20; // Small explosion
        }
    }

    public void update() {
        long timeNow = System.nanoTime();
        if (timeNow - timeWhenStarted > howLongToShow) {
            isDone = true;
        }
    }

    public void render(GraphicsContext gc) {
        if (isDone == true) {
            return;
        }

        if (explosionPicture != null) {
            gc.drawImage(explosionPicture, posX - explosionSize/2, posY - explosionSize/2, explosionSize, explosionSize);
        }
    }

    public boolean isFinished() {
        return isDone;
    }
}