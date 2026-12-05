package entity;

import main.*;
import tilemap.*;

import java.awt.Rectangle;

public abstract class MapObject {

	// tile
	protected TileMap tileMap;
	protected int tileSize;
	protected double xmap;
	protected double ymap;

	// position and vector
	protected double x;
	protected double y;
	protected double dx;
	protected double dy;

	// dimensions
	protected int width;
	protected int height;

	// collision box
	protected int cwidth;
	protected int cheight;

	// collision
	protected double xtemp;
	protected double ytemp;

	// animation
	protected Animation animation;
	protected int currentAction;
	protected int previousAction;
	protected boolean facingRight;

	// movement
	protected boolean left;
	protected boolean right;
	protected boolean up;
	protected boolean down;
	protected boolean jumping;
	protected boolean falling;

	// movement attributes
	protected double moveSpeed;
	protected double maxSpeed;
	protected double stopSpeed;
	protected double fallSpeed;
	protected double maxFallSpeed;
	protected double jumpStart;
	protected double stopJumpSpeed;

	public MapObject(TileMap tm) {
		tileMap = tm;
		tileSize = tm.getTileSize();
	}

	public boolean intersects(MapObject o) {
		Rectangle r1 = getRectangle();
		Rectangle r2 = o.getRectangle();
		return r1.intersects(r2);
	}

	public Rectangle getRectangle() {
		return new Rectangle((int) (x - cwidth / 2), (int) (y - cheight / 2), cwidth, cheight);
	}

	private boolean blocked(double cx, double cy) {
		int left = (int) Math.floor((cx - cwidth / 2.0) / tileSize);
		int right = (int) Math.floor((cx + cwidth / 2.0 - 1) / tileSize);
		int top = (int) Math.floor((cy - cheight / 2.0) / tileSize);
		int bottom = (int) Math.floor((cy + cheight / 2.0 - 1) / tileSize);

		for (int r = top; r <= bottom; r++) {
			for (int c = left; c <= right; c++) {
				if (tileMap.getType(r, c) == Tile.BLOCKED)
					return true;
			}
		}
		return false;
	}

	public void checkTileMapCollision() {

		xtemp = x;
		ytemp = y;

		// vertical
		if (dy != 0) {
			if (blocked(x, y + dy)) { 
				if (dy > 0) {
					int row = (int) Math.floor((y + dy + cheight / 2.0 - 1) / tileSize);
					ytemp = row * tileSize - cheight / 2.0;
					falling = false;
				} else {
					int row = (int) Math.floor((y + dy - cheight / 2.0) / tileSize);
					ytemp = (row + 1) * tileSize + cheight / 2.0;
				}
				dy = 0;
			} else {
				ytemp += dy;
			}
		}

		// horizontal (uses the already-resolved vertical position)
		if (dx != 0) {
			if (blocked(x + dx, ytemp)) {
				if (dx > 0) {
					int col = (int) Math.floor((x + dx + cwidth / 2.0 - 1) / tileSize);
					xtemp = col * tileSize - cwidth / 2.0;
				} else {
					int col = (int) Math.floor((x + dx - cwidth / 2.0) / tileSize);
					xtemp = (col + 1) * tileSize + cwidth / 2.0;
				}
				dx = 0;
			} else {
				xtemp += dx;
			}
		}

		// walked off a ledge? checks the full width of the box, not just the corners
		if (!falling && !blocked(xtemp, ytemp + 1)) {
			falling = true;
		}
	}

	public int getx() {
		return (int) x;
	}

	public int gety() {
		return (int) y;
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}

	public int getCWidth() {
		return cwidth;
	}

	public int getCHeight() {
		return cheight;
	}

	public void setPosition(double x, double y) {
		this.x = x;
		this.y = y;
	}

	public void setVector(double dx, double dy) {
		this.dx = dx;
		this.dy = dy;
	}

	public void setMapPosition() {
		xmap = tileMap.getx();
		ymap = tileMap.gety();
	}

	public void setLeft(boolean b) {
		left = b;
	}

	public void setRight(boolean b) {
		right = b;
	}

	public void setUp(boolean b) {
		up = b;
	}

	public void setDown(boolean b) {
		down = b;
	}

	public void setJumping(boolean b) {
		jumping = b;
	}

	public boolean isFacingRight() {
		return facingRight;
	}

	public boolean notOnScreen() {
		return x + xmap + width < 0 || x + xmap - width > GamePanel.WIDTH || y + ymap + height < 0
				|| y + ymap - height > GamePanel.HEIGHT;
	}

}
