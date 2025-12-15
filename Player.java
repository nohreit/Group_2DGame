import java.awt.*;
import java.util.HashMap; // To store different animations

public class Player extends Rect {
    private double velocityY = 0;
    private boolean onGround = false;
    private boolean facingRight = true; // To flip sprites

    // Input flags
    private boolean moveLeftInput, moveRightInput, jumpInput;

    // Animation related fields
    private HashMap<String, Animation> animations;
    private Animation currentAnimation;
    private String currentAnimationName;

    // Constants for animation names (good practice)
    public static final String ANIM_IDLE = "idle";
    public static final String ANIM_WALK = "walk";
    public static final String ANIM_JUMP = "jump";
    // Add more animation states as needed (e.g., ANIM_FALL)

    public Player(int x, int y, int w, int h) {
        super(x, y, w, h); // w and h will now be the collision box, not necessarily sprite size
        loadAnimations();
        setCurrentAnimation(ANIM_IDLE, false); // Set initial animation
    }

    private void loadAnimations() {
        animations = new HashMap<>();
        // Arguments for Animation: base file name (without _0.png), number of frames, frame duration
        // Ensure you have these image files in your project's root or specify the correct path.
        // Example: "player_idle_0.png", "player_idle_1.png", etc.
        animations.put(ANIM_IDLE, new Animation("sprites/player/idle", 5, 10));
        animations.put(ANIM_WALK, new Animation("sprites/player/walk", 8, 5));
        animations.put(ANIM_JUMP, new Animation("sprites/player/jump", 3, 15));
    }

    public void setCurrentAnimation(String name, boolean forceReset) {
        if (currentAnimationName == null || !currentAnimationName.equals(name) || forceReset) {
            if (animations.containsKey(name)) {
                currentAnimation = animations.get(name);
                currentAnimationName = name;
                currentAnimation.resetAnimation();
            } else {
                System.err.println("Animation: " + name + " not found for player!");
                currentAnimation = animations.get(ANIM_IDLE);
                currentAnimationName = ANIM_IDLE;
                if (currentAnimation != null) currentAnimation.resetAnimation();
            }
        }
    }


    public void setInput(boolean left, boolean right, boolean jump) {
        this.moveLeftInput = left;
        this.moveRightInput = right;
        this.jumpInput = jump;
    }

    public double getVelocityY() {
        return velocityY;
    }

    public void setVelocityY(double velocityY) {
        this.velocityY = velocityY;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public void respawn(int x, int y) {
        this.x = x;
        this.y = y;
        velocityY = 0;
        onGround = true;
        setCurrentAnimation(ANIM_IDLE, true);
    }


    public void update() {
        // Horizontal movement
        if (moveLeftInput) {
            x -= Physics.MOVE_SPEED;
            facingRight = false;
        }
        if (moveRightInput) {
            x += Physics.MOVE_SPEED;
            facingRight = true;
        }

        // Vertical movement (jumping and gravity)
        if (jumpInput && onGround) {
            velocityY = Physics.JUMP_STRENGTH;
            onGround = false;
        }

        velocityY += Physics.GRAVITY;
        y += (int) velocityY;

        // Update animation
        if (!onGround) {
            setCurrentAnimation(ANIM_JUMP, false);
        } else {
            if (moveLeftInput || moveRightInput) {
                setCurrentAnimation(ANIM_WALK, false);
            } else {
                setCurrentAnimation(ANIM_IDLE, false);
            }
        }
    }

    @Override
    public void draw(Graphics g) {
        if (currentAnimation != null) {
            Image frameToDraw = currentAnimation.nextImage();

            int imgWidth = frameToDraw.getWidth(null);
            int imgHeight = frameToDraw.getHeight(null);

            int drawY = (this.y + this.h) - imgHeight;
            int drawX = this.x + (this.w / 2) - (imgWidth / 2);

            if (facingRight) {
                g.drawImage(frameToDraw, drawX, drawY, imgWidth, imgHeight, null);
            } else {
                // Flip the image horizontally:
                // Draw at drawX + imgWidth, and use a negative width.
                g.drawImage(frameToDraw, drawX + imgWidth, drawY, -imgWidth, imgHeight, null);
            }
        }
    }
}