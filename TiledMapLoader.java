import org.json.JSONArray;
import org.json.JSONObject;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Paths;

class TiledMapLoader {
    public static int[][] loadTileGrid(String mapPath) throws Exception {
        String content = Files.readString(Paths.get(mapPath));
        JSONObject json = new JSONObject(content);

        JSONObject layer = json.getJSONArray("layers").getJSONObject(0);
        int width = layer.getInt("width");
        int height = layer.getInt("height");
        JSONArray data = layer.getJSONArray("data");

        int[][] grid = new int[height][width];
        for (int i = 0; i < data.length(); i++) {
            int row = i / width;
            int col = i % width;
            grid[row][col] = data.getInt(i);
        }
        return grid;
    }

    public void renderMap(Graphics g, int[][] grid, BufferedImage tileset) {
        int tileWidth = 24;
        int tileHeight = 24;
        int tilesPerRow = tileset.getWidth() / tileWidth;

        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[0].length; col++) {
                int gid = grid[row][col];
                if (gid == 0) continue;

                int tileIndex = gid - 1;
                int sx = (tileIndex % tilesPerRow) * tileWidth;
                int sy = (tileIndex / tilesPerRow) * tileHeight;

                g.drawImage(
                        tileset,
                        col * tileWidth, row * tileHeight,
                        col * tileWidth + tileWidth, row * tileHeight + tileHeight,
                        sx, sy, sx + tileWidth, sy + tileHeight,
                        null
                );
            }

        }
    }
}