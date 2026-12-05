package entity;

import tilemap.TileMap;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import javax.imageio.ImageIO;

// (x, y) is the BOTTOM-CENTER of the sprite, same as Prop and Lever.
public class Item extends MapObject {

	private static final int NEAR_RANGE = 40; // horizontal reach, in px
	private static final HashMap<String, BufferedImage> cache = new HashMap<String, BufferedImage>();

	private BufferedImage image;
	private String name;

	public Item(TileMap tm, String path, String name) {
		super(tm);
		this.name = name;

		try {
			image = cache.get(path);
			if (image == null) {
				image = ImageIO.read(Item.class.getResourceAsStream(path));
				cache.put(path, image);
			}
			width = image.getWidth();
			height = image.getHeight();
		} catch (Exception e) {
			System.err.println("Could not load item: " + path);
			e.printStackTrace();
		}
	}

	public String getName() {
		return name;
	}

	public BufferedImage getImage() {
		return image;
	}

	public boolean isNear(Player p) {
		return Math.abs(p.getx() - x) <= NEAR_RANGE
				&& p.gety() >= y - height && p.gety() <= y + 8;
	}

	public void draw(Graphics2D g) {
		setMapPosition();
		if (notOnScreen() || image == null)
			return;

		int drawX = (int) (x + xmap - width / 2);
		int drawY = (int) (y + ymap - height); // bottom-anchored

		g.drawImage(image, drawX, drawY, null);
	}
}