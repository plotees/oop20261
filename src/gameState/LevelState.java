package gameState;

import main.*;
import tilemap.*;
import entity.*;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

public class LevelState extends GameState {

	private final LevelData data;

	private TileMap tileMap;
	private Background bg;
	private HUD hud;
	private Player player;
	private NPC npc;
	private ArrayList<Prop> props;
	private ArrayList<Enemy> enemies;
	private boolean jHeld, kHeld, lHeld, eHeld;
	private ArrayList<Lever> levers;
	private Lever currentLever;
	private boolean questioning;

	private boolean confirming;
	private static final int DOOR_HALF_WIDTH = 16;
	private static final int DOOR_HEIGHT = 48;

	public LevelState(GameStateManager gsm, LevelData data) {
		this.gsm = gsm;
		this.data = data;
		init();
	}

	public void init() {
		jHeld = kHeld = lHeld = eHeld = false;
		confirming = false;
		questioning = false;

		tileMap = new TileMap(16);
		tileMap.loadTiles(data.tileset);
		tileMap.loadMap(data.map);
		tileMap.setTween(1);    // X: snappy
		tileMap.setTweenY(1);

		bg = new Background(data.background, 0.1);

		player = new Player(tileMap);
		player.setPosition(data.playerX, data.playerY);
		tileMap.snapTo(GamePanel.WIDTH / 2 - data.playerX, GamePanel.HEIGHT / 2 - data.playerY);
		hud = new HUD(player);

		if (data.hasNpc()) {
			npc = new NPC(tileMap, data.npcSprite, data.npcFrames, data.npcDialogue);
			npc.setPosition(data.npcX, data.npcY);
		} else {
			npc = null; // important: reset, since init() is called again on each setState
		}

		props = new ArrayList<Prop>();
		for (LevelData.PropData pd : data.props) {
			Prop p = new Prop(tileMap, pd.sprite, pd.frames);
			p.setPosition(pd.x, pd.y);
			props.add(p);
		}

		levers = new ArrayList<Lever>();
		currentLever = null;
		for (LevelData.LeverData ld : data.levers) {
			Lever l = new Lever(tileMap, ld.question, ld.answer);
			l.setPosition(ld.x, ld.y);
			levers.add(l);
		}

		enemies = new ArrayList<Enemy>();
		for (LevelData.EnemyData ed : data.enemies) {
			Enemy e = EnemyFactory.create(ed.type, tileMap);
			e.setPosition(ed.x, ed.y);
			enemies.add(e);
		}
	}

	private boolean isAtDoor() {
		if (!data.hasDoor)
			return false;
		int px = player.getx();
		int py = player.gety();
		return Math.abs(px - data.doorX) <= DOOR_HALF_WIDTH
				&& py >= data.doorY - DOOR_HEIGHT && py <= data.doorY + 8;
	}

	private void openConfirm() {
		confirming = true;
		player.setLeft(false);
		player.setRight(false);
		player.setDown(false);
		player.setJumping(false);
	}

	private void openQuestion(Lever l) {
		questioning = true;
		currentLever = l;
		player.setLeft(false);
		player.setRight(false);
		player.setDown(false);
		player.setJumping(false);
	}

	private Lever getNearestLever() {
		Lever best = null;
		int bestDist = Integer.MAX_VALUE;
		for (Lever l : levers) {
			if (l.isOn() || !l.isNear(player))
				continue;
			int d = Math.abs(l.getx() - player.getx());
			if (d < bestDist) {
				bestDist = d;
				best = l;
			}
		}
		return best;
	}
	private boolean allLeversOn() {
		for (Lever l : levers) {
			if (!l.isOn())
				return false;
		}
		return true;
	}

	private boolean isNearLever() {
		return getNearestLever() != null;
	}

	private void interact() {
		// NPC has priority
		if (npc != null && (npc.isTalking() || npc.isNear(player))) {
			boolean wasTalking = npc.isTalking();
			npc.interact();
			// dialogue just finished -> offer the next level
			if (wasTalking && !npc.isTalking() && data.npcLeadsToNextLevel
				&& (!data.npcRequiresAllEnemiesDead || gsm.getAliveEnemyCount() == 0)
				&& (!data.npcRequiresAllLeversOn || allLeversOn())) {
				openConfirm();
			}
			return;
		}
		Lever near = getNearestLever();
		if (near != null) {
			openQuestion(near);
			return;
		}
		if (isAtDoor()) {
			openConfirm();
		}
	}
	
	public void update() {
		player.update();
		for (Prop p : props) p.update();
		if (npc != null) {
			npc.update();
			if (npc.isTalking()) npc.faceTowards(player);
		}

		for (int i = enemies.size() - 1; i >= 0; i--) {
			Enemy e = enemies.get(i);
			e.update(player);
			if (e.shouldRemove())
				enemies.remove(i);
		}
		player.checkAttack(enemies);

		// player died: restart the level
		if (player.isDead()) {
			init();
			return;
		}

		tileMap.setPosition(GamePanel.WIDTH / 2 - player.getx(), GamePanel.HEIGHT / 2 - player.gety());

		//System.out.println("Player position: (" + player.getx() + ", " + player.gety() + ")");
	}

	public int getAliveEnemyCount() {
		int aliveCount = 0;
		for (Enemy enemy : enemies) {
			if (!enemy.isDead()) {
				aliveCount++;
			}
		}
		return aliveCount;
	}

	public void draw(Graphics2D g) {
		bg.draw(g);
		tileMap.draw(g);
		for (Prop p : props) p.draw(g);
		for (Lever l : levers) l.draw(g);
		for (Enemy e : enemies) e.draw(g);
		if (npc != null) npc.draw(g);
		player.draw(g);
		if (npc != null) npc.drawDialogueBox(g);
		hud.draw(g);

		if (confirming) {
			drawConfirmBox(g);
		} else if (questioning){
			drawQuestionBox(g);
		} else if (isAtDoor() && (npc == null || !npc.isTalking())) {
			// small hint above the player
			g.setFont(new Font("Arial", Font.BOLD, 11));
			String hint = "[E] Enter";
			int sx = player.getx() + tileMap.getx() - 22;
			int sy = player.gety() + tileMap.gety() - 24;
			g.setColor(Color.BLACK);
			g.drawString(hint, sx + 1, sy + 1);
			g.setColor(Color.WHITE);
			g.drawString(hint, sx, sy);
		} else if (isNearLever() && (npc == null || !npc.isTalking())) {
			drawHint(g, "[E] Pull lever", 35);
		}
	}

	private void drawConfirmBox(Graphics2D g) {
		int bx = 10, by = 180, bw = 300, bh = 50;
		g.setColor(new Color(0, 0, 0, 200));
		g.fillRect(bx, by, bw, bh);
		g.setColor(Color.WHITE);
		g.drawRect(bx, by, bw, bh);
		g.setFont(new Font("Arial", Font.PLAIN, 12));
		g.drawString("Move to the next map?", bx + 8, by + 22);
		g.drawString("[E] Yes     [Q] No", bx + 8, by + bh - 8);
	}

	private void drawQuestionBox(Graphics2D g) {
		int bx = 10, by = 180, bw = 300, bh = 50;
		g.setColor(new Color(0, 0, 0, 200));
		g.fillRect(bx, by, bw, bh);
		g.setColor(Color.WHITE);
		g.drawRect(bx, by, bw, bh);
		g.setFont(new Font("Arial", Font.PLAIN, 12));
		g.drawString(currentLever.getQuestion(), bx + 8, by + 22);
		g.drawString("[E] True     [Q] False", bx + 8, by + bh - 8);
	}

	private void drawHint(Graphics2D g, String hint, int offsetX) {
		g.setFont(new Font("Arial", Font.BOLD, 11));
		int sx = player.getx() + tileMap.getx() - offsetX;
		int sy = player.gety() + tileMap.gety() - 24;
		g.setColor(Color.BLACK);
		g.drawString(hint, sx + 1, sy + 1);
		g.setColor(Color.WHITE);
		g.drawString(hint, sx, sy);
	}

	public void keyPressed(int k) {
		if (questioning) {
			if (k == KeyEvent.VK_E && !eHeld) {
				eHeld = true;
				currentLever.answer(true);   // E = True
				questioning = false;
				currentLever = null;
			} else if (k == KeyEvent.VK_Q) {
				currentLever.answer(false);  // Q = False
				questioning = false;
				currentLever = null;
			}
			return;
		}
		if (confirming) {
			if (k == KeyEvent.VK_E && !eHeld) {
				eHeld = true;
				gsm.nextLevel();
			} else if (k == KeyEvent.VK_Q) {
				confirming = false;
			}
			return;
		}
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
		if (k == KeyEvent.VK_E && !eHeld) {
			eHeld = true;
			interact();
    	}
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
		if (k == KeyEvent.VK_E)
			eHeld = false;
	}
}