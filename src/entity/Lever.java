package entity;

import tilemap.TileMap;
import java.util.HashMap;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

// (x, y) is the BOTTOM-CENTER of the sprite, same as Prop.
// Sheet: 192x96, frame 0 = OFF, frame 1 = ON.
public class Lever extends MapObject {

	private static final String SHEET = "/Props/lever.png";
	private static final int NEAR_RANGE = 40; // horizontal reach, in px

	// loaded once and shared by every lever
	private static BufferedImage[] frames;
	private static final HashMap<String, BufferedImage> imageCache = new HashMap<String, BufferedImage>();
	private BufferedImage questionImage;

	private boolean on;
	private String question;
	private boolean correctAnswer;

	private static void loadFrames() {
		if (frames != null)
			return;
		try {
			BufferedImage sheet = ImageIO.read(Lever.class.getResourceAsStream(SHEET));
			frames = new BufferedImage[2];
			for (int i = 0; i < frames.length; i++) {
				frames[i] = sheet.getSubimage(i * 48, 0, 48, 48);
			}
		} catch (Exception e) {
			System.err.println("Could not load lever: " + SHEET);
			e.printStackTrace();
		}
	}

	private static BufferedImage loadImage(String path) {
		if (path == null)
			return null;
		BufferedImage img = imageCache.get(path);
		if (img == null) {
			try {
				img = ImageIO.read(Lever.class.getResourceAsStream(path));
				imageCache.put(path, img);
			} catch (Exception e) {
				System.err.println("Could not load question image: " + path);
				e.printStackTrace();
			}
		}
		return img;
	}

	public Lever(TileMap tm, String question, boolean correctAnswer, String questionSprite) {
		super(tm);
		this.question = question;
		this.correctAnswer = correctAnswer;
		this.questionImage = loadImage(questionSprite);

		width = 48;
		height = 48;

		loadFrames();

		animation = new Animation();
		animation.setFrames(frames);
		animation.setDelay(-1); // fixed frame, no auto-animation
		animation.setFrame(0);
	}

	public boolean isOn() {
		return on;
	}

	public String getQuestion() {
		return question;
	}

	public BufferedImage getQuestionImage() {
		return questionImage;
	}

	public void setOn() {
		on = true;
		animation.setFrame(1);
	}

	// returns true if the answer was right (and flips the lever)
	public boolean answer(boolean playerAnswer) {
		if (playerAnswer == correctAnswer) {
			setOn();
			return true;
		}
		return false;
	}

	public boolean isNear(Player p) {
		return Math.abs(p.getx() - x) <= NEAR_RANGE
				&& p.gety() >= y - height && p.gety() <= y + 8;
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