// TO DO:

// Implement Player Class.
// It should inherit from GameObject.
// You should define attributes if needed.
// It must also override the update() method and call the animate() method inside it because it has an animation.
public class Player extends GameObject{
    public Player(String path, double w, double h){
        super(path, w, h);
    }
    @Override
    public void update(){
        animate(11, 10);
    }
}