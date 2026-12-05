package gameState;

import main.GamePanel;

import java.awt.*;
import java.awt.image.BufferedImage;

public class AcquireAnimation {

	private static final long DURATION = 2500; // ms, then closes by itself
	private static final long SKIP_DELAY = 600; // ms before E can skip it
	private static final long POP_TIME = 400; // ms of the pop-in bounce
	private static final double SCALE = 3;
	private static final double MAX_SIZE = 120; // the scaled sprite never exceeds this, in px

	private BufferedImage image;
	private String name;
	private long startTime;
	private boolean active;

	public void start(BufferedImage image, String name) {
		this.image = image;
		this.name = name;
		startTime = System.nanoTime();
		active = true;
	}

	public boolean isActive() {
		return active;
	}

	private long elapsed() {
		return (System.nanoTime() - startTime) / 1000000;
	}

	public void skip() {
		if (active && elapsed() >= SKIP_DELAY)
			active = false;
	}

	public void update() {
		if (active && elapsed() >= DURATION)
			active = false;
	}

	private static double easeOutBack(double t) {
		double c1 = 1.70158;
		double c3 = c1 + 1;
		return 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2);
	}

	public void draw(Graphics2D g) {
		if (!active || image == null)
			return;

		// dim the screen
		g.setColor(new Color(0, 0, 0, 170));
		g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);

		// item pops in at the center
		double t = Math.min(1.0, elapsed() / (double) POP_TIME);
		double base = Math.min(SCALE, MAX_SIZE / Math.max(image.getWidth(), image.getHeight()));
		double s = base * easeOutBack(t);
		int dw = (int) (image.getWidth() * s);
		int dh = (int) (image.getHeight() * s);
		g.drawImage(image, GamePanel.WIDTH / 2 - dw / 2, GamePanel.HEIGHT / 2 - dh / 2, dw, dh, null);

		// "<name> Acquired!" at the top
		g.setFont(new Font("Arial", Font.BOLD, 18));
		drawCentered(g, name + " Acquired!", 40);

		if (elapsed() >= SKIP_DELAY) {
			g.setFont(new Font("Arial", Font.PLAIN, 11));
			drawCentered(g, "[E] Continue", GamePanel.HEIGHT - 20);
		}
	}

	private void drawCentered(Graphics2D g, String s, int y) {
		int x = (GamePanel.WIDTH - g.getFontMetrics().stringWidth(s)) / 2;
		g.setColor(Color.BLACK);
		g.drawString(s, x + 1, y + 1);
		g.setColor(Color.WHITE);
		g.drawString(s, x, y);
	}
}