import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.image.Image;

public class Wall {

    // Position coordinates of the wall
    private double posX, posY;
    // Dimensions of the wall
    private double wallWidth, wallHeight;

    // Constructor to create a wall with position and size
    public Wall(double x, double y, double width, double height) {
        this.posX = x;
        this.posY = y;
        this.wallWidth = width;
        this.wallHeight = height;
    }

    // Render the wall on the graphics context
    public void render(GraphicsContext gc) {
        if (TankGame.wallImage != null) {
            // Draw wall by repeating the wall image in 20x20 tiles
            for (double x = 0; x < wallWidth; x = x + 20) {
                for (double y = 0; y < wallHeight; y = y + 20) {
                    // Calculate size of each piece (handle partial tiles at edges)
                    double pieceWidth = Math.min(20, wallWidth - x);
                    double pieceHeight = Math.min(20, wallHeight - y);
                    // Draw the wall image piece
                    gc.drawImage(TankGame.wallImage, posX + x, posY + y, pieceWidth, pieceHeight);
                }
            }
        } else {
            // If wall image is not available, draw simple rectangles
            gc.setFill(Color.LIGHTGRAY);
            gc.fillRect(posX, posY, wallWidth, wallHeight);

            // Draw border outline
            gc.setStroke(Color.GRAY);
            gc.strokeRect(posX, posY, wallWidth, wallHeight);
        }
    }

    // Getter methods for wall properties
    public double getX() {
        return posX;
    }

    public double getY() {
        return posY;
    }

    public double getWidth() {
        return wallWidth;
    }

    public double getHeight() {
        return wallHeight;
    }
}