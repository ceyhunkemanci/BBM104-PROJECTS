import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import java.util.List;
import java.util.Set;

public class PlayerTank extends Tank {

    public PlayerTank(double x, double y) {
        super(x, y, Color.YELLOW, TankGame.yellowTank1Image, TankGame.yellowTank2Image);
    }

    public void update(Set<KeyCode> keysPressed, List<Wall> wallList) {
        if (destroyed == true) {
            return;
        }

        // Check which key is pressed
        if (keysPressed.contains(KeyCode.UP) || keysPressed.contains(KeyCode.W)) {
            move(Direction.UP, wallList);
        }
        else if (keysPressed.contains(KeyCode.DOWN) || keysPressed.contains(KeyCode.S)) {
            move(Direction.DOWN, wallList);
        }
        else if (keysPressed.contains(KeyCode.LEFT) || keysPressed.contains(KeyCode.A)) {
            move(Direction.LEFT, wallList);
        }
        else if (keysPressed.contains(KeyCode.RIGHT) || keysPressed.contains(KeyCode.D)) {
            move(Direction.RIGHT, wallList);
        }
    }
}