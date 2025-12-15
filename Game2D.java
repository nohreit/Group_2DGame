import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

public class Game2D extends GameBase {
    private Player player;
    private Room[] rooms;
    private Room currentRoom;
    private boolean left, right, jump;
    private int transitionCooldown = 0; // prevents instant reentry into doors
    private boolean gameWon = false;

    public Game2D() {
    	player = new Player(100, 450, 30, 50);

        rooms = new Room[10];
        for (int i = 0; i < rooms.length; i++) {
            rooms[i] = new Room(i);
        }
        for (int i = 0; i < rooms.length; i++) {
            rooms[i].initialize(rooms);
        }

        // Set current room to the first room
        currentRoom = rooms[0];
    }

    public void transitionToRoom(Room newRoom, int spawnX, int spawnY) {
        currentRoom = newRoom;
        player.x = spawnX;
        player.y = spawnY;
        player.setVelocityY(0);
        player.setOnGround(false);
        transitionCooldown = 15;
    }

    public void winGame() {
        gameWon = true;
    }

    @Override
    public void inGameLoop() {
        if (gameWon) return;

        if (transitionCooldown > 0) transitionCooldown--;

        player.setInput(left, right, jump);

        if (transitionCooldown == 0) {
            player.update();

            for (Platform p : currentRoom.getPlatforms()) {
                currentRoom.resolveCollision(player, p);
            }

            for (Door d : currentRoom.getDoors()) {
                d.checkPlayerCollision(player, this);
            }

            // Check if player fell off the screen
            if (player.y > getHeight()) {
                // Reset player to current room's starting position
                player.respawn(100, 450);
            }
            rooms = new Room[10];
            for (int i = 0; i < rooms.length; i++) {
                rooms[i] = new Room(i);
            }
            for (int i = 0; i < rooms.length; i++) {
                rooms[i].initialize(rooms);
            }
        }

    }

    @Override
    public void draw(Graphics pen) {
        if (gameWon) {
            drawWinScreen(pen);
            return;
        }

        // Clear screen with sky blue background
        pen.setColor(new Color(135, 206, 235));
        pen.fillRect(0, 0, getWidth(), getHeight());

        // Draw room number
        pen.setColor(Color.BLACK);
        pen.setFont(new Font("Arial", Font.BOLD, 20));
        for (int i = 0; i < rooms.length; i++) {
            if (currentRoom == rooms[i]) {
                pen.drawString("Room: " + (i + 1) + "/10", 20, 30);
                break;
            }
        }

        // Draw room and player
        currentRoom.draw(pen);
        player.draw(pen);
    }

    private void drawWinScreen(Graphics pen) {
        pen.setColor(Color.BLACK);
        pen.fillRect(0, 0, getWidth(), getHeight());

        pen.setColor(Color.WHITE);
        pen.setFont(new Font("Arial", Font.BOLD, 48));
        String message = "Thanks for playing!";
        FontMetrics fm = pen.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(message)) / 2;
        int y = getHeight() / 2;
        pen.drawString(message, x, y);

        pen.setFont(new Font("Arial", Font.PLAIN, 24));
        String subMessage = "Press ESC to exit";
        fm = pen.getFontMetrics();
        x = (getWidth() - fm.stringWidth(subMessage)) / 2;
        y += 50;
        pen.drawString(subMessage, x, y);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) left = true;
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) right = true;
        if (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_UP) jump = true;
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) System.exit(0);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_LEFT) left = false;
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) right = false;
        if (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_UP) jump = false;
    }
}
