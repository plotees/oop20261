package entity;

import tilemap.TileMap;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class EnemyFireBall extends MapObject {

	// change this path to give enemy fireballs their own sprite
	private static final String SHEET = "/Sprites/Enemies/enemy_fireball.png";

	private static BufferedImage[] flySprites;
	private static BufferedImage[] popSprites;

	private double vx; // velocity (dx/dy get zeroed by tile collision, so keep our own)
	private double vy;
	private double drawAngle;
	private boolean hit;
	private boolean remove;

	private static void loadSprites() {
		if (flySprites != null)
			return;
		try {
			BufferedImage sheet = ImageIO.read(EnemyFireBall.class.getResourceAsStream(SHEET));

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

	public EnemyFireBall(TileMap tm, double vx, double vy) {
		super(tm);

		this.vx = vx;
		this.vy = vy;

		// sprite faces right; when flying left it is mirrored, then rotated to match the angle
		facingRight = vx >= 0;
		drawAngle = facingRight ? Math.atan2(vy, vx) : Math.atan2(-vy, -vx);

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
		vx = 0;
		vy = 0;
		dx = 0;
		dy = 0;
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

		dx = vx;
		dy = vy;

		// left the map: disappear without popping
		if (x + dx - cwidth / 2 < 0 || x + dx + cwidth / 2 > tileMap.getWidth() || y + dy - cheight / 2 < 0
				|| y + dy + cheight / 2 > tileMap.getHeight()) {
			remove = true;
			return;
		}

		checkTileMapCollision();
		setPosition(xtemp, ytemp);

		// collision zeroes dx or dy on the axis that ran into a blocked tile
		if ((vx != 0 && dx == 0) || (vy != 0 && dy == 0)) {
			setHit();
		}

		animation.update();
	}

	public void draw(Graphics2D g) {

		setMapPosition();

		if (notOnScreen())
			return;

		int cx = (int) (x + xmap);
		int cy = (int) (y + ymap);

		AffineTransform old = g.getTransform();
		g.rotate(hit ? 0 : drawAngle, cx, cy); // the pop animation stays upright

		if (facingRight) {
			g.drawImage(animation.getImage(), cx - width / 2, cy - height / 2, null);
		} else {
			g.drawImage(animation.getImage(), cx + width / 2, cy - height / 2, -width, height, null);
		}

		g.setTransform(old);
	}
}