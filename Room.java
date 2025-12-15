import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Room extends Rect {
    private List<Platform> platforms = new ArrayList<>();
    private List<Door> doors = new ArrayList<>();
    private int roomId;
    private List<Floor> floors = new ArrayList<>();

    public Room(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    public Room(int roomId) {
        super(0, 0, 10, 10);
        this.roomId = roomId;
    }

//    public void loadMap(String pathToJson) {
//        try {
//            this.floors = TiledMapLoader.loadFloorsFromTiledJSON(pathToJson);
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }

    public void draw(Graphics g) {
        super.draw(g);
        for (Floor floor : floors) floor.draw(g);
        for (Platform p : platforms) p.draw(g);
        for (Door d : doors) d.draw(g);
    }

    private void createRoom() {
        // Add border walls for all rooms
        platforms.add(new Platform(0, 0, 20, 600));  // Left wall
        platforms.add(new Platform(780, 0, 20, 600)); // Right wall

        // Create room-specific layout
        switch (roomId) {
            case 0: // First room - simple intro
                platforms.add(new Floor(0, 500, 600, 20)); // Main floor
                platforms.add(new Floor(600, 500, 200, 20)); // Floor continues
                doors.add(new Door(750, 440, 40, 60, null, 50, 450)); // Door to next room
                break;

            case 1: // Room with a gap
                platforms.add(new Floor(0, 500, 300, 20)); // Left side
                platforms.add(new Floor(450, 500, 350, 20)); // Right side with gap
                doors.add(new Door(750, 440, 40, 60, null, 50, 450)); // Door to next room
                break;

            case 2: // Room with platforms at different heights
                platforms.add(new Floor(0, 500, 200, 20)); // Starting platform
                platforms.add(new Platform(300, 450, 100, 20)); // Middle platform
                platforms.add(new Platform(500, 400, 100, 20)); // Higher platform
                platforms.add(new Platform(700, 350, 100, 20)); // Highest platform with door
                doors.add(new Door(750, 290, 40, 60, null, 50, 450)); // Door to next room
                break;

            case 3: // Room with platforms and obstacles
                platforms.add(new Floor(0, 500, 150, 20)); // Starting platform
                platforms.add(new Floor(250, 500, 150, 20)); // Middle platform
                platforms.add(new Floor(500, 500, 300, 20)); // End platform
                platforms.add(new Platform(250, 350, 150, 20)); // Upper platform
                doors.add(new Door(750, 440, 40, 60, null, 50, 450)); // Door to next room
                break;

            case 4: // Room with vertical challenge
                platforms.add(new Floor(0, 500, 200, 20)); // Starting platform
                platforms.add(new Platform(100, 400, 100, 20)); // Platform 1
                platforms.add(new Platform(300, 350, 100, 20)); // Platform 2
                platforms.add(new Platform(500, 300, 100, 20)); // Platform 3
                platforms.add(new Platform(700, 250, 100, 20)); // Platform 4 with door
                doors.add(new Door(750, 190, 40, 60, null, 50, 70)); // Door to next room
                break;

            case 5: // Room with descending platforms
                platforms.add(new Platform(0, 300, 100, 20)); // Starting high platform
                platforms.add(new Platform(200, 350, 100, 20)); // Platform 2
                platforms.add(new Platform(400, 400, 100, 20)); // Platform 3
                platforms.add(new Floor(600, 450, 200, 20)); // Final platform with door
                doors.add(new Door(750, 390, 40, 60, null, 50, 450)); // Door to next room
                break;

            case 6: // Room with narrow platforms
                platforms.add(new Floor(0, 500, 80, 20)); // Starting platform
                platforms.add(new Platform(150, 500, 60, 20)); // Platform 1
                platforms.add(new Platform(280, 500, 60, 20)); // Platform 2
                platforms.add(new Platform(410, 500, 60, 20)); // Platform 3
                platforms.add(new Platform(540, 500, 60, 20)); // Platform 4
                platforms.add(new Floor(670, 500, 130, 20)); // Final platform with door
                doors.add(new Door(750, 440, 40, 60, null, 50, 450)); // Door to next room
                break;

            case 7: // Room with platform maze
                platforms.add(new Floor(0, 500, 100, 20)); // Starting platform
                platforms.add(new Platform(200, 450, 100, 20)); // Platform 1
                platforms.add(new Platform(400, 500, 100, 20)); // Platform 2
                platforms.add(new Platform(600, 450, 100, 20)); // Platform 3
                platforms.add(new Platform(50, 350, 100, 20)); // Platform 5
                platforms.add(new Platform(200, 300, 600, 20)); // Upper platform with door
                doors.add(new Door(250, 240, 40, 60, null, 50, 450)); // Door in upper area
                break;

            case 8: // Room with challenging jumps
                platforms.add(new Floor(0, 500, 80, 20)); // Starting platform
                platforms.add(new Platform(200, 420, 60, 20)); // Platform 1
                platforms.add(new Platform(400, 340, 60, 20)); // Platform 2
                platforms.add(new Platform(600, 260, 200, 20)); // Final platform with door
                doors.add(new Door(750, 200, 40, 60, null, 50, 450)); // Door to next room
                break;

            case 9: // Final room
                platforms.add(new Floor(0, 500, 800, 20)); // Complete floor
                // Add some decorative platforms
                platforms.add(new Platform(100, 400, 100, 20));
                platforms.add(new Platform(300, 350, 100, 20));
                platforms.add(new Platform(500, 300, 100, 20));
                // Final golden door in the center
                doors.add(new FinalDoor(400, 440, 40, 60, null, 0, 0)); // Special final door
                break;
        }

        // Connect doors between rooms
        if (roomId < 9) {
            // Get the door to next room
            Door nextDoor = doors.get(0);
            // Set the target room
            nextDoor.setTargetRoom(null); // Will be set after all rooms are created
        }
    }

    public void setupDoorConnections(Room[] allRooms) {
        // Connect doors to the appropriate target rooms
        if (roomId < 9) {
            Door door = doors.get(0);
            door.setTargetRoom(allRooms[roomId + 1]);
        }
    }

    public void addDoor(Door door) {
        doors.add(door);
    }

    public int getFloorY() {
        // Find the floor Y position in this room
        for (Platform p : platforms) {
            if (p instanceof Floor) {
                return p.y;
            }
        }
        return 500; // Default floor Y if no floor found
    }

    public List<Platform> getPlatforms() {
        return platforms;
    }

    public List<Door> getDoors() {
        return doors;
    }

    public void initialize(Room[] allRooms) {
        createRoom();
        setupDoorConnections(allRooms);
    }


    public void resolveCollision(Player player, Platform p) {
        // Check for collision from top (landing on platform)
        if (player.y + player.h >= p.y &&
                player.y + player.h <= p.y + 20 &&
                player.x + player.w > p.x &&
                player.x < p.x + p.w &&
                player.getVelocityY() >= 0) {
            player.y = p.y - player.h;
            player.setVelocityY(0);
            player.setOnGround(true);
        }

        // Check for collision from left
        if (player.x + player.w >= p.x &&
                player.x < p.x &&
                player.y + player.h > p.y &&
                player.y < p.y + p.h) {
            player.x = p.x - player.w;
        }

        // Check for collision from right
        if (player.x <= p.x + p.w &&
                player.x + player.w > p.x + p.w &&
                player.y + player.h > p.y &&
                player.y < p.y + p.h) {
            player.x = p.x + p.w;
        }

        // Check for collision from bottom (hitting head)
        if (player.y <= p.y + p.h &&
                player.y + player.h > p.y + p.h &&
                player.x + player.w > p.x &&
                player.x < p.x + p.w &&
                player.getVelocityY() < 0) {
            player.y = p.y + p.h;
            player.setVelocityY(0);
        }
    }
}
