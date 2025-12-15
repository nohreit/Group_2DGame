import java.awt.*;

public class Door extends Rect {
    private Room targetRoom;
    private int spawnX, spawnY;

    public Door(int x, int y, int w, int h) {
        super(x, y, w, h);
    }

    public Door(int x, int y, int w, int h, Room targetRoom, int spawnX, int spawnY) {
        super(x, y, w, h);
        this.targetRoom = targetRoom;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
    }

    public void setTargetRoom(Room targetRoom) {
        this.targetRoom = targetRoom;
    }

    public void checkPlayerCollision(Player player, Game2D game) {
        if (player.x + player.w > x && player.x < x + w &&
                player.y + player.h > y && player.y < y + h) {
            if (targetRoom != null) {
                game.transitionToRoom(targetRoom, spawnX, spawnY);
            }
        }
    }

    public void draw(Graphics g) {
        g.setColor(Color.GREEN);
        super.draw(g);

        // Draw door handle
        g.setColor(Color.BLACK);
        g.fillOval(x + w - 15, y + h / 2 - 5, 10, 10);
    }
}

// Special door for the final room
class FinalDoor extends Door {
    public FinalDoor(int x, int y, int w, int h, Room targetRoom, int spawnX, int spawnY) {
        super(x, y, w, h, targetRoom, spawnX, spawnY);
    }

    @Override
    public void checkPlayerCollision(Player player, Game2D game) {
        if (player.x + player.w > x && player.x < x + w &&
                player.y + player.h > y && player.y < y + h) {
            game.winGame();
        }
    }

    @Override
    public void draw(Graphics g) {
        g.setColor(new Color(255, 215, 0)); // Gold color
        super.draw(g);

        // Draw special door handle
        g.setColor(Color.BLACK);
        g.fillOval(x + w - 15, y + h / 2 - 5, 10, 10);
    }
}
