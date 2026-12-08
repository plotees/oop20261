package gameState;

import main.Sound;
import tilemap.Background;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.net.URL;

public class MenuState extends GameState {

	private Background bg;
	private Sound menuMusic;

	private int currentChoice = 0;
	private String[] options = { "Start", "Credits", "Quit" };

	private Color titleColor;
	private Font titleFont;

	private Font font;
	private boolean showingCredits = false;
	private Font creditsHeadingFont = new Font("Century Gothic", Font.PLAIN, 20);
	private Font creditsSubHeadingFont = new Font("Arial", Font.BOLD, 12);
	private static final String[] CREDITS_LINES = {
		"Nguyen Quang Tung - Game Logic",
		"Nguyen Nguyen Phong - Game Design",
		"Dinh Huu Nam - Graphics and Sounds"
	};
	private static final String[] THANKS_NAMES = {
			"Dario Amodei", "Sam Altman", "Sundar Pichai", "Mario Rodriguez", "James Gosling"
	};

	public MenuState(GameStateManager gsm) {

		this.gsm = gsm;

		try {

			bg = new Background("/Backgrounds/menubg.png", 0);

			titleColor = new Color(0, 0, 0);
			titleFont = new Font("Century Gothic", Font.PLAIN, 28);

			font = new Font("Arial", Font.PLAIN, 12);

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void init() {
		if (menuMusic == null) {
			URL resource = getClass().getResource("/Music/background_music_happy.m4a");
			if (resource == null) {
				throw new IllegalStateException("Missing menu soundtrack: /Music/background_music_happy.m4a");
			}
			try {
				menuMusic = new Sound(resource);
			} catch (IOException e) {
				throw new IllegalStateException("Could not load menu soundtrack", e);
			}
		}
		menuMusic.loop();
	}

	public void stopMusic() {
		if (menuMusic != null) {
			menuMusic.stop();
		}
	}

	public void update() {
		bg.update();
	}

	public void draw(Graphics2D g) {

		// draw bg
		bg.draw(g);
		if (showingCredits) {
			drawCredits(g);
			return;
		}

		// draw title
		g.setColor(titleColor);
		g.setFont(titleFont);
		g.drawString("BAKI BAKA!", 80, 70);

		// draw menu options
		g.setFont(font);
		for (int i = 0; i < options.length; i++) {
			if (i == currentChoice) {
				g.setColor(Color.WHITE);
			} else {
				g.setColor(Color.BLACK);
			}
			g.drawString(options[i], 145, 140 + i * 15);
		}

	}

	private void select() {
		if (currentChoice == 0) {
			gsm.setState(GameStateManager.LEVEL1STATE);
		}
		if (currentChoice == 1) {
			showingCredits = true;
		}
		if (currentChoice == 2) {
			System.exit(0);
		}
	}

	private void drawCredits(Graphics2D g) {
		g.setFont(creditsHeadingFont);
		drawCentered(g, "CREDITS", 40, Color.WHITE);

		g.setFont(font);
		int y = 70;
		for (String line : CREDITS_LINES) {
			drawCentered(g, line, y, Color.WHITE);
			y += 14;
		}

		y += 14; 
		g.setFont(creditsSubHeadingFont);
		drawCentered(g, "WITH SPECIAL THANKS TO", y, Color.WHITE);
		y += 18;

		g.setFont(font);
		for (String name : THANKS_NAMES) {
			drawCentered(g, name, y, Color.WHITE);
			y += 14;
		}
		drawCentered(g, "Back", 225, Color.WHITE);
	}

	private void drawCentered(Graphics2D g, String s, int y, Color fill) {
		int x = (320 - g.getFontMetrics().stringWidth(s)) / 2;

		g.setColor(Color.BLACK);
		for (int ox = -1; ox <= 1; ox++) {
			for (int oy = -1; oy <= 1; oy++) {
				if (ox != 0 || oy != 0) {
					g.drawString(s, x + ox, y + oy);
				}
			}
		}
		g.setColor(fill);
		g.drawString(s, x, y);
	}

	public void keyPressed(int k) {
		if (showingCredits) {
			if (k == KeyEvent.VK_ENTER) {
				showingCredits = false;
			}
			return;
		}
		if (k == KeyEvent.VK_ENTER) {
			select();
		}
		if (k == KeyEvent.VK_UP) {
			currentChoice--;
			if (currentChoice == -1) {
				currentChoice = options.length - 1;
			}
		}
		if (k == KeyEvent.VK_DOWN) {
			currentChoice++;
			if (currentChoice == options.length) {
				currentChoice = 0;
			}
		}
	}

	public void keyReleased(int k) {
	}

}
