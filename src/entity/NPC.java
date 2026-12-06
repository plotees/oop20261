package entity;

import main.Sound;
import tilemap.*;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class NPC extends MapObject {

	private BufferedImage[] frames;
	private String[] dialogue;
	private int dialogueIndex;
	private boolean talking;
	private Sound dialogueSound;

	private int wanderDir; 
	private long wanderTimer;

	public NPC(TileMap tm, String spritePath, int numFrames, String[] dialogue) {
		super(tm);
		this.dialogue = dialogue;

		width = 32;
		height = 32;
		cwidth = 20;
		cheight = 20;

		moveSpeed = 0.3;
		maxSpeed = 0.3;
		fallSpeed = 0.15;
		maxFallSpeed = 4.0;
		facingRight = true;

		try {
			BufferedImage sheet = ImageIO.read(getClass().getResourceAsStream(spritePath));
			frames = new BufferedImage[numFrames];
			for (int i = 0; i < numFrames; i++) {
				frames[i] = sheet.getSubimage(i * width, 0, width, height);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		animation = new Animation();
		animation.setFrames(frames);
		animation.setDelay(200);

		wanderTimer = System.nanoTime();
	}


	public boolean isNear(Player p) {
		return Math.abs(p.getx() - x) < 30 && Math.abs(p.gety() - y) < 30;
	}

	public boolean isTalking() {
		return talking;
	}

	public void setDialogueSound(Sound dialogueSound) {
		this.dialogueSound = dialogueSound;
	}

	public void interact() {
		if (!talking) {
			talking = true;
			dialogueIndex = 0;
		} else {
			dialogueIndex++;
			if (dialogueIndex >= dialogue.length) {
				talking = false; // conversation finished
				return;
			}
		}
		if (dialogueSound != null) {
			dialogueSound.play();
		}
	}

	public void setDialogue(String[] dialogue) {
		this.dialogue = dialogue;
		dialogueIndex = 0;
		talking = false;
	}

	public void faceTowards(Player p) {
		facingRight = p.getx() > x;
	}


	private void getNextPosition() {

		if (!talking) {
			long elapsed = (System.nanoTime() - wanderTimer) / 1000000;
			if (elapsed > 2000) {
				wanderDir = (int) (Math.random() * 3) - 1;
				wanderTimer = System.nanoTime();
			}
		} else {
			wanderDir = 0;
		}

		left = wanderDir == -1;
		right = wanderDir == 1;

		if (left) {
			dx = -moveSpeed;
			facingRight = false;
		} else if (right) {
			dx = moveSpeed;
			facingRight = true;
		} else {
			dx = 0;
		}

		// gravity
		if (falling) {
			dy += fallSpeed;
			if (dy > maxFallSpeed)
				dy = maxFallSpeed;
		}
	}

    public void update() {
        getNextPosition();
        checkTileMapCollision();

        // hit a wall while wandering: turn around
        if (!talking && wanderDir != 0 && dx == 0) {
            wanderDir = -wanderDir;
        }

        setPosition(xtemp, ytemp);
        keepInBounds();
        animation.update();
    }

    private void keepInBounds() {
        double minX = cwidth / 2.0;
        double maxX = tileMap.getWidth() - cwidth / 2.0;

        if (x < minX) {
            x = minX;
            wanderDir = 1;   // head back right
        }
        if (x > maxX) {
            x = maxX;
            wanderDir = -1;  // head back left
        }
    }


	public void draw(Graphics2D g) {
		setMapPosition();
		if (notOnScreen())
			return;

		int drawX = (int) (x + xmap - width / 2);
		int drawY = (int) (y + ymap - height / 2);

		if (facingRight) {
			g.drawImage(animation.getImage(), drawX, drawY, null);
		} else {
			g.drawImage(animation.getImage(), drawX + width, drawY, -width, height, null);
		}
	}

    public void drawDialogueBox(Graphics2D g) {
        if (!talking)
            return;

        int bx = 10, by = 180, bw = 300, bh = 50;
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(bx, by, bw, bh);
        g.setColor(Color.WHITE);
        g.drawRect(bx, by, bw, bh);
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.drawString(dialogue[dialogueIndex], bx + 8, by + 22);
        g.drawString("[E] continue", bx + bw - 75, by + bh - 6);
    }
}