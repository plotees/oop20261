package entity;

import tilemap.TileMap;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class FireBall extends MapObject {

	private boolean hit;
	private boolean remove;

	// sprites are loaded once and shared by every fireball
	private static BufferedImage[] flySprites;
	private static BufferedImage[] popSprites;

	private static void loadSprites() {
		if (flySprites != null)
			return;
		try {
			BufferedImage sheet = ImageIO.read(FireBall.class.getResourceAsStream("/Sprites/Player/fireball.gif"));

			flySprites = new BufferedImage[4];
			for (int i = 0; i < flySprites.length; i++) {
				flySprites[i] = sheet.getSubimage(i * 30, 0, 30, 30);
			}

			popSprites = new BufferedImage[3];
			for (int i = 0; i < popSprites.length; i++) {
				popSprites[i] = sheet.getSubimage(i * 30, 30, 30, 30);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public FireBall(TileMap tm, boolean right) {

		super(tm);

		facingRight = right;

		moveSpeed = 3.8;
		dx = right ? moveSpeed : -moveSpeed;
		dy = 0;

		width = 30;
		height = 30;
		cwidth = 14;
		cheight = 14;

		loadSprites();

		animation = new Animation();
		animation.setFrames(flySprites);
		animation.setDelay(70);
	}

	public void setHit() {
		if (hit)
			return;
		hit = true;
		dx = 0;
		animation.setFrames(popSprites);
		animation.setDelay(70);
	}

	public boolean isHit() {
		return hit;
	}

	public boolean shouldRemove() {
		return remove;
	}

	public void update() {

		// popping: just play the animation, then remove
		if (hit) {
			animation.update();
			if (animation.hasPlayedOnce())
				remove = true;
			return;
		}

		// left the map: disappear without popping
		double nextX = x + dx;
		if (nextX - cwidth / 2 < 0 || nextX + cwidth / 2 > tileMap.getWidth() || y - cheight / 2 < 0
				|| y + cheight / 2 > tileMap.getHeight()) {
			remove = true;
			return;
		}

		checkTileMapCollision();
		setPosition(xtemp, ytemp);

		// collision zeroes dx when it runs into a blocked tile
		if (dx == 0) {
			setHit();
		}

		animation.update();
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
}
