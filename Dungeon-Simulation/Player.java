/**
 * Keeps track of the player stats like health, shield, and key status.
 */
public class Player {
    private int MaxHP;
    private int HP;
    private int shield;
    private boolean isKeyFound;

    /**
     * Creates a new player with starting health.
     * @param MaxHP the maximum health of the player
     */
    public Player(int MaxHP) {
        this.MaxHP = MaxHP;
        this.HP = MaxHP;
        this.shield = 0;
        this.isKeyFound = false;
    }

    /**
     * Copies an existing player.
     * @param other the player to copy
     */
    public Player(Player other) {
        this.MaxHP = other.MaxHP;
        this.HP = other.HP;
        this.shield = other.shield;
        this.isKeyFound = other.isKeyFound;
    }

    public int getMaxHP() {
        return MaxHP;
    }

    public int getHP() {
        return HP;
    }

    public int getShield() {
        return shield;
    }

    public boolean isKeyFound() {
        return isKeyFound;
    }

    public void setKeyFound(boolean isKeyFound) {
        this.isKeyFound = isKeyFound;
    }

    public void setHP(int HP) {
        this.HP = HP;
    }

    public void setShield(int shield) {
        this.shield = shield;
    }
}
