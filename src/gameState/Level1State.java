package gameState;

import main.*;
import tilemap.*;
import entity.*;

import java.awt.*;
import java.awt.event.KeyEvent;

public class Level1State extends GameState {

	private TileMap tileMap;
	private Background bg;
	private HUD hud;

	private Player player;
	private NPC npc;
	private boolean jHeld, kHeld, lHeld;

	public Level1State(GameStateManager gsm) {
		this.gsm = gsm;
		init();
	}

	public void init() {

		tileMap = new TileMap(16);
		tileMap.loadTiles("/Tilesets/sunny_tileset.gif");
		tileMap.loadMap("/Maps/level1-3.map");
		tileMap.setPosition(0, 0);
		tileMap.setTween(1);

		bg = new Background("/Backgrounds/grassbg1.png", 0.1);

		player = new Player(tileMap);
		player.setPosition(50, 90);
		hud = new HUD(player);

		npc = new NPC(tileMap, "/Sprites/NPC/owl2.png", 4,
        new String[] { "Chao ba khi bach khoa!" });
    	npc.setPosition(150, 90);

	}

	public void update() {
		player.update();
		npc.update();
		if (npc.isTalking()) npc.faceTowards(player);
		tileMap.setPosition(GamePanel.WIDTH / 2 - player.getx(), GamePanel.HEIGHT / 2 - player.gety());
	}

	public void draw(Graphics2D g) {
		bg.draw(g);
		tileMap.draw(g);
		npc.draw(g);
		player.draw(g);
		npc.drawDialogueBox(g);
		hud.draw(g);
	}

	public void keyPressed(int k) {
		if (k == KeyEvent.VK_A)
			player.setLeft(true);
		if (k == KeyEvent.VK_D)
			player.setRight(true);
		if (k == KeyEvent.VK_S)
			player.setDown(true);
		if (k == KeyEvent.VK_W)
			player.setJumping(true);
		if (k == KeyEvent.VK_UP)
			player.setJumping(true);
		if (k == KeyEvent.VK_RIGHT)
			player.setRight(true);
		if (k == KeyEvent.VK_DOWN)
			player.setDown(true);
		if (k == KeyEvent.VK_LEFT)
			player.setLeft(true);

		if (k == KeyEvent.VK_J && !jHeld) {
			jHeld = true;
			player.setDashing();
		}
		if (k == KeyEvent.VK_K && !kHeld) {
			kHeld = true;
			player.setScratching();
		}
		if (k == KeyEvent.VK_L && !lHeld) {
			lHeld = true;
			player.setFiring();
		}
		if (k == KeyEvent.VK_E) {
			if (npc.isTalking() || npc.isNear(player)) {
				npc.interact();
			}
			return;
    	}
		if (npc.isTalking()) return;
	}

	public void keyReleased(int k) {
		if (k == KeyEvent.VK_A)
			player.setLeft(false);
		if (k == KeyEvent.VK_D)
			player.setRight(false);
		if (k == KeyEvent.VK_S)
			player.setDown(false);
		if (k == KeyEvent.VK_W)
			player.setJumping(false);
		if (k == KeyEvent.VK_UP)
			player.setJumping(false);
		if (k == KeyEvent.VK_RIGHT)
			player.setRight(false);
		if (k == KeyEvent.VK_DOWN)
			player.setDown(false);
		if (k == KeyEvent.VK_LEFT)
			player.setLeft(false);

		if (k == KeyEvent.VK_J)
			jHeld = false;
		if (k == KeyEvent.VK_K)
			kHeld = false;
		if (k == KeyEvent.VK_L)
			lHeld = false;
	}
}