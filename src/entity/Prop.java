package entity;

import tilemap.TileMap;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import javax.imageio.ImageIO;

// (x, y) is the BOTTOM-CENTER of the sprite, so you place it by where it touches the ground.
public class Prop extends MapObject {

	// sheets are loaded once and shared, since init() rebuilds the level every time
	private static final HashMap<String, BufferedImage> cache = new HashMap<String, BufferedImage>();

	private BufferedImage[] frames;

	public Prop(TileMap tm, String path, int numFrames) {
		super(tm);

		try {
			BufferedImage sheet = cache.get(path);
			if (sheet == null) {
				sheet = ImageIO.read(Prop.class.getResourceAsStream(path));
				cache.put(path, sheet);
			}

			// frames are laid out horizontally and are all the same size
			width = sheet.getWidth() / numFrames;
			height = sheet.getHeight();

			frames = new BufferedImage[numFrames];
			for (int i = 0; i < numFrames; i++) {
				frames[i] = sheet.getSubimage(i * width, 0, width, height);
			}
		} catch (Exception e) {
			System.err.println("Could not load prop: " + path);
			e.printStackTrace();
		}

		animation = new Animation();
		animation.setFrames(frames);
		animation.setDelay(numFrames > 1 ? 150 : -1); // single image = no animation
	}

	public void update() {
		animation.update();
	}

	public void draw(Graphics2D g) {
		setMapPosition();
		if (notOnScreen())
			return;

		int drawX = (int) (x + xmap - width / 2);
		int drawY = (int) (y + ymap - height); // bottom-anchored

		g.drawImage(animation.getImage(), drawX, drawY, null);
	}
}