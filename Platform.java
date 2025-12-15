import java.awt.*;
public class Platform extends Rect {
    public Platform(int x, int y, int w, int h) {
        super(x, y, w, h);
    }

    public void draw(Graphics g) {
        g.setColor(Color.GRAY);
        super.draw(g);
    }
}