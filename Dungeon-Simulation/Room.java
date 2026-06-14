/**
 * Represents a generic room in the dungeon.
 */
public abstract class Room {
    char roomType;
    
    Room(char roomType) {
        this.roomType = roomType;
    }
    
    /**
     * Applies the room effect to the player.
     * @param player the player entering the room
     */
    public abstract void effect(Player player);
}

class MonsterRoom extends Room {
    public MonsterRoom() {
        super('M');
    }
    @Override
    public void effect(Player player) {
        int mHP = player.getHP() + player.getShield() - 30;
        player.setShield(0);
        if (mHP < 0) {
            mHP = 0;
        }
        player.setHP(mHP);
    }
}

class TrapRoom extends Room {
    public TrapRoom() {
        super('T');
    }
    @Override
    public void effect(Player player) {
        int tHP = player.getHP() + player.getShield() - 20;
        player.setShield(0);
        if (tHP < 0) {
            tHP = 0;
        }
        player.setHP(tHP);
    }
}

class HealingRoom extends Room {
    public HealingRoom() {
        super('H');
    }
    @Override
    public void effect(Player player) {
        int newHP = player.getHP() + 15;
        if (newHP > player.getMaxHP()) {
            newHP = player.getMaxHP();
        }
        player.setHP(newHP);
    }
}

class KeyRoom extends Room {
    public KeyRoom() {
        super('K');
    }
    @Override
    public void effect(Player player) {
        player.setKeyFound(true);
    }
}

class ArtifactRoom extends Room {
    public ArtifactRoom(char roomType) {
        super(roomType);
    }
    @Override
    public void effect(Player player) {
        if (roomType == 'L') {
            int lHP = player.getHP() + 10;
            if (lHP > player.getMaxHP()) {
                lHP = player.getMaxHP();
            }
            player.setHP(lHP);
        } else if (roomType == 'A') {
            player.setShield(6);
        } else if (roomType == 'B') {
            player.setShield(4);
        }
    }
}

class EmptyRoom extends Room {
    public EmptyRoom() {
        super('E');
    }
    @Override
    public void effect(Player player) {
    }
}

class ExitRoom extends Room {
    public ExitRoom() {
        super('X');
    }
    @Override
    public void effect(Player player) {
    }
}