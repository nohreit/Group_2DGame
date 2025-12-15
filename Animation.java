import java.awt.*;
import java.util.HashMap; // For managing multiple animations

public class Animation {
    Image[] images;
    
    int current = 0;
    int duration;
    int delay;

    public Animation(String name, int count, int duration) {
        this.images = new Image[count];
        this.duration = duration;
        this.delay = duration;
        for (int i = 0; i < count; i++) {
        	images[i] = Toolkit.getDefaultToolkit().getImage(name + "_" + i + ".png");
        }
    }

    public Image nextImage() {
        delay--;
        if (delay <= 0) {
            current++;
            if (current >= images.length) {
                current = 0;
            }
            delay = duration;
        }
        return images[current];
    }

    public Image stillImage() {
		return images[0];
	}
    
    public void resetAnimation() {
        current = 0;
        delay = duration;
    }
    public Image getCurrentFrame() {
    	return images[current];
    }

}