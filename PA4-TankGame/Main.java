import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Random;
public class Main {
    public static void main(String[] args) {
        TankGame tankGame = new TankGame();
        javafx.application.Application.launch(TankGame.class, args);
    }
}