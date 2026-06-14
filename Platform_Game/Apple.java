// TO DO:

// Implement Apple Class.
// It should inherit from GameObject.
// You should define attributes if needed.
// It must also override the update() method and call the animate() method inside it because it has an animation.
public class Apple extends GameObject{
    public Apple(String path, double w, double h){
        super(path, w, h);
    }
    @Override
    public void update(){
        animate(17, 10);
    }
}