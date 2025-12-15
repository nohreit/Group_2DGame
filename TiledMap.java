import org.json.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.List;

public class TiledMap extends JPanel {

    private Map<String, List<Rect>> objectLayers = new HashMap<>();

    // -- Internal tileset representation --
    private static abstract class Tileset {
        int firstgid;
        abstract boolean containsGid(int gid);
        abstract void drawTile(Graphics g, int gid, int col, int row, int tileWidth, int tileHeight);
    }

    // ✅ Tileset using sprite sheet (like oak_tileset)
    private static class SheetTileset extends Tileset {
        BufferedImage image;
        int tileWidth, tileHeight, columns;

        SheetTileset(int firstgid, String jsonPath, String imagePath) throws Exception {
            this.firstgid = firstgid;
            String content = Files.readString(Paths.get(jsonPath));
            JSONObject json = new JSONObject(content);

            tileWidth = json.getInt("tilewidth");
            tileHeight = json.getInt("tileheight");
            image = ImageIO.read(new File(imagePath));
            columns = json.getInt("columns");
        }

        @Override
        boolean containsGid(int gid) {
            int maxGid = firstgid + columns * (image.getHeight() / tileHeight);
            return gid >= firstgid && gid < maxGid;
        }

        @Override
        void drawTile(Graphics g, int gid, int col, int row, int tileWidth, int tileHeight) {
            int localId = gid - firstgid;
            int sx = (localId % columns) * tileWidth;
            int sy = (localId / columns) * tileHeight;

            g.drawImage(
                    image,
                    col * tileWidth, row * tileHeight,
                    col * tileWidth + tileWidth, row * tileHeight + tileHeight,
                    sx, sy, sx + tileWidth, sy + tileHeight,
                    null
            );
        }
    }

    // ✅ Tileset using image-per-tile (like decorations.json)
    private static class ImageTileset extends Tileset {
        Map<Integer, BufferedImage> tileImages = new HashMap<>();
        Map<Integer, Dimension> tileSizes = new HashMap<>();

        ImageTileset(int firstgid, String jsonPath) throws Exception {
            this.firstgid = firstgid;
            String content = Files.readString(Paths.get(jsonPath));
            JSONObject json = new JSONObject(content);
            JSONArray tiles = json.getJSONArray("tiles");

            for (int i = 0; i < tiles.length(); i++) {
                JSONObject tile = tiles.getJSONObject(i);
                int id = tile.getInt("id");
                String imagePath = tile.getString("image").replace("../", "res/");
                BufferedImage img = ImageIO.read(new File(imagePath));
                tileImages.put(firstgid + id, img);
                tileSizes.put(firstgid + id, new Dimension(img.getWidth(), img.getHeight()));
            }
        }

        @Override
        boolean containsGid(int gid) {
            return tileImages.containsKey(gid);
        }

        @Override
        void drawTile(Graphics g, int gid, int col, int row, int tileWidth, int tileHeight) {
            BufferedImage img = tileImages.get(gid);
            if (img != null) {
                int drawX = col * tileWidth;
                int drawY = (row + 1) * tileHeight - img.getHeight(); // anchor bottom
                g.drawImage(img, drawX, drawY, null);
            }
        }
    }

    private int mapWidth, mapHeight, tileWidth, tileHeight;
    private List<Tileset> tilesets = new ArrayList<>();
    private List<int[][]> tileLayers = new ArrayList<>();
    private List<BufferedImage> imageLayers = new ArrayList<>();
    private List<Point> imageOffsets = new ArrayList<>();

    public TiledMap(String mapPath,
                    Map<String, String> tilesetJsonPaths,
                    Map<String, String> tilesetImagePaths) {
        try {
            String content = Files.readString(Paths.get(mapPath));
            JSONObject mapJson = new JSONObject(content);

            tileWidth = mapJson.getInt("tilewidth");
            tileHeight = mapJson.getInt("tileheight");
            mapWidth = mapJson.getInt("width");
            mapHeight = mapJson.getInt("height");

            // -- Load Tilesets --
            JSONArray tilesetsArray = mapJson.getJSONArray("tilesets");
            for (int i = 0; i < tilesetsArray.length(); i++) {
                JSONObject ts = tilesetsArray.getJSONObject(i);
                String source = ts.getString("source").replace("../", "res/");
                int firstgid = ts.getInt("firstgid");

                if (tilesetImagePaths.containsKey(source)) {
                    tilesets.add(new SheetTileset(firstgid, tilesetJsonPaths.get(source), tilesetImagePaths.get(source)));
                } else {
                    tilesets.add(new ImageTileset(firstgid, tilesetJsonPaths.get(source)));
                }
            }

            // -- Load Layers (tile + image + group) --
            JSONArray layersArray = mapJson.getJSONArray("layers");
            for (int i = 0; i < layersArray.length(); i++) {
                JSONObject layer = layersArray.getJSONObject(i);
                parseLayer(layer);
            }

            // Panel size (basic)
            this.setPreferredSize(new Dimension(mapWidth * tileWidth, mapHeight * tileHeight));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void parseLayer(JSONObject layer) throws Exception {
        String type = layer.getString("type");

        switch (type) {
            case "tilelayer" -> {
                JSONArray data = layer.getJSONArray("data");
                int width = layer.getInt("width");
                int height = layer.getInt("height");
                int[][] grid = new int[height][width];
                for (int j = 0; j < data.length(); j++) {
                    grid[j / width][j % width] = data.getInt(j);
                }
                tileLayers.add(grid);
            }
            case "imagelayer" -> {
                String imagePath = layer.getString("image").replace("../", "res/");
                imageLayers.add(ImageIO.read(new File(imagePath)));
                imageOffsets.add(new Point(layer.optInt("offsetx", 0), layer.optInt("offsety", 0)));
            }
            case "group" -> {
                JSONArray sublayers = layer.getJSONArray("layers");
                int ox = layer.optInt("offsetx", 0);
                int oy = layer.optInt("offsety", 0);
                for (int j = 0; j < sublayers.length(); j++) {
                    JSONObject sub = sublayers.getJSONObject(j);
                    if (sub.getString("type").equals("imagelayer")) {
                        String imagePath = sub.getString("image").replace("../", "res/");
                        imageLayers.add(ImageIO.read(new File(imagePath)));
                        imageOffsets.add(new Point(ox + sub.optInt("offsetx", 0), oy + sub.optInt("offsety", 0)));
                    }
                }
            }
            case "objectgroup" -> {
                JSONArray objects = layer.getJSONArray("objects");

                for (int i = 0; i < objects.length(); i++) {
                    JSONObject obj = objects.getJSONObject(i);

                    String objType = obj.optString("type", "generic");
                    int x = (int) obj.getFloat("x");
                    int y = (int) obj.getFloat("y");
                    int width = (int) obj.optFloat("width", tileWidth);
                    int height = (int) obj.optFloat("height", tileHeight);

                    Rect rect = new Rect(x, y, width, height);

                    // Optionally read custom properties
                    if (obj.has("properties")) {
                        JSONArray props = obj.getJSONArray("properties");
                        for (int p = 0; p < props.length(); p++) {
                            JSONObject prop = props.getJSONObject(p);
                            String name = prop.getString("name");
                            String value = prop.get("value").toString();
                            // You can store these in a Map if Rect supports it
                            // or extend Rect to a MapObject class later
                        }
                    }

                    objectLayers.computeIfAbsent(objType, k -> new ArrayList<>()).add(rect);
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // 🖼️ Draw image layers with offsets
        for (int i = 0; i < imageLayers.size(); i++) {
            BufferedImage img = imageLayers.get(i);
            Point offset = imageOffsets.get(i);
            g.drawImage(img, offset.x, offset.y, null);
        }

        // 🧱 Draw all tile layers
        for (int[][] layer : tileLayers) {
            for (int row = 0; row < layer.length; row++) {
                for (int col = 0; col < layer[0].length; col++) {
                    int gid = layer[row][col];
                    if (gid == 0) continue;
                    for (Tileset ts : tilesets) {
                        if (ts.containsGid(gid)) {
                            ts.drawTile(g, gid, col, row, tileWidth, tileHeight);
                            break;
                        }
                    }
                }
            }
        }
    }
}
