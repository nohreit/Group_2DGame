import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public abstract class GameBase extends JPanel implements KeyListener {

    private Timer timer;

    public GameBase(){
        // Set up the game loop
        timer = new Timer(16, e ->{
            inGameLoop(); // Game logics
            repaint(); // Refresh or update the screen.
        });
        timer.start();

        // Set up listeners
        setFocusable(true);
        requestFocusInWindow();
        addKeyListener(this);
    }

    public abstract void inGameLoop();
    public abstract void draw(Graphics pen);

    @Override
    public void paint(Graphics pen){
        super.paint(pen);

        // Start drawing here
        draw(pen);
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {

    }

    @Override
    public void keyReleased(KeyEvent e) {

    }

}
