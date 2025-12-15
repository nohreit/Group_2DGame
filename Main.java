import javax.swing.*;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
/*        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("2D Platformer");
            Game2D game = new Game2D();

            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setSize(1920, 1080);
            window.add(game);
            window.setVisible(true);
            window.setResizable(false);

            System.out.println("Platformer is Running...");
        });*/
        SwingUtilities.invokeLater(() -> {
            Map<String, String> tilesetJsonMap = Map.of(
                    "res/tilesets/oak_tileset.json", "res/tilesets/oak_tileset.json",
                    "res/tilesets/decorations.json", "res/tilesets/decorations.json"
            );

            Map<String, String> tilesetImageMap = Map.of(
                    "res/tilesets/oak_tileset.json", "res/images/tilesheets/oak_woods_tileset.png"
                    // decorations tileset doesn't need a tilesheet image
            );


            JFrame frame = new JFrame("2D Platformer");
            TiledMap mapPanel = new TiledMap("res/maps/map1.json", tilesetJsonMap, tilesetImageMap);
            frame.add(new JScrollPane(mapPanel));
            frame.pack();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}


