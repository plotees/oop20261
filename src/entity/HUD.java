package entity;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class HUD {

	private Player player;
	private BufferedImage image;
	private Font font;

	// tweak these if the numbers don't sit centered in the bars
	private static final int MARGIN = 2;
	private static final int TEXT_X = 24; // left edge of the blank part of the bar
	private static final int HEALTH_Y = 14; // text baseline, top bar
	private static final int FIRE_Y = 34; // text baseline, bottom bar

	public HUD(Player p) {
		player = p;
		try {
			image = ImageIO.read(getClass().getResourceAsStream("/HUD/hud.gif"));
			font = new Font("Arial", Font.BOLD, 11);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void draw(Graphics2D g) {
		g.drawImage(image, MARGIN, MARGIN, null);
		g.setFont(font);

		drawText(g, player.getHealth() + "/" + player.getMaxHealth(), MARGIN + TEXT_X, MARGIN + HEALTH_Y);
		drawText(g, player.getFire() + "/" + player.getMaxFire(), MARGIN + TEXT_X, MARGIN + FIRE_Y);
	}

	// white text with a dark shadow so it's readable on the green bar
	private void drawText(Graphics2D g, String s, int x, int y) {
		g.setColor(Color.BLACK);
		g.drawString(s, x + 1, y + 1);
		g.setColor(Color.WHITE);
		g.drawString(s, x, y);
	}
}