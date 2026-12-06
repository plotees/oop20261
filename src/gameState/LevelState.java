package gameState;

import main.*;
import tilemap.*;
import entity.*;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class LevelState extends GameState {

	private final LevelData data;
	private static final Map<String, Sound> SOUND_CACHE = new HashMap<String, Sound>();

	private TileMap tileMap;
	private Background bg;
	private HUD hud;
	private Player player;
	private Sound clawSound;
	private Sound dashSound;
	private Sound playerFireballSound;
	private Sound playerHurtSound;
	private Sound enemy1SlashSound;
	private Sound enemy2SlashSound;
	private Sound enemy3FireballSound;
	private Sound dialogueSound;
	private Sound soundtrack;
	private NPC npc;
	private ArrayList<NPC> extraNpcs;
	private ArrayList<Prop> props;
	private ArrayList<Enemy> enemies;
	private boolean jHeld, kHeld, lHeld, eHeld;
	private ArrayList<Lever> levers;
	private Lever currentLever;
	private boolean questioning;
	private Item item;
	private Item rewardItem;    
	private boolean itemCollected;
	private boolean completionActive;
	private boolean rewardGiven;
	private boolean pendingConfirm;
	private AcquireAnimation acquire;

	private boolean confirming;
	private static final int DOOR_HALF_WIDTH = 16;
	private static final int DOOR_HEIGHT = 48;
	private static final int BOSS_DOOR_RANGE = 40;

	public LevelState(GameStateManager gsm, LevelData data) {
		this.gsm = gsm;
		this.data = data;
		init();
	}

	public void init() {
		jHeld = kHeld = lHeld = eHeld = false;
		confirming = false;
		questioning = false;
		itemCollected = false;
		completionActive = false;
		rewardGiven = false;
		pendingConfirm = false;
		acquire = new AcquireAnimation();

		tileMap = new TileMap(16);
		tileMap.loadTiles(data.tileset);
		tileMap.loadMap(data.map);
		tileMap.setTween(1);    // X: snappy
		tileMap.setTweenY(1);

		bg = new Background(data.background, 0.1);

		clawSound = loadSound("/Music/player_claw.wav");
		dashSound = loadSound("/Music/player_dash.wav");
		playerFireballSound = loadSound("/Music/player_fireball.wav");
		playerHurtSound = loadSound("/Music/player_hurt.wav");
		enemy1SlashSound = loadSound("/Music/ghost_slash.wav");
		enemy2SlashSound = loadSound("/Music/book_attack.wav");
		enemy3FireballSound = loadSound("/Music/bird_fireball.wav");
		dialogueSound = loadSound("/Music/game-text-dialogue-sound-effect.wav");

		player = new Player(tileMap);
		player.setSoundEffects(playerFireballSound, playerHurtSound);
		player.setPosition(data.playerX, data.playerY);
		tileMap.snapTo(GamePanel.WIDTH / 2 - data.playerX, GamePanel.HEIGHT / 2 - data.playerY);
		hud = new HUD(player);

		if (data.hasNpc()) {
			npc = new NPC(tileMap, data.npcSprite, data.npcFrames, data.npcDialogue);
			npc.setDialogueSound(dialogueSound);
			npc.setPosition(data.npcX, data.npcY);
		} else {
			npc = null;
		}

		extraNpcs = new ArrayList<NPC>();
		for (LevelData.NpcData nd : data.extraNpcs) {
			NPC n = new NPC(tileMap, nd.sprite, nd.frames, nd.dialogue);
			n.setDialogueSound(dialogueSound);
			n.setPosition(nd.x, nd.y);
			extraNpcs.add(n);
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
			Lever l = new Lever(tileMap, ld.question, ld.answer, ld.sprite);
			l.setPosition(ld.x, ld.y);
			levers.add(l);
		}

		enemies = new ArrayList<Enemy>();
		for (LevelData.EnemyData ed : data.enemies) {
			Enemy e = EnemyFactory.create(ed.type, tileMap);
			if (e instanceof Enemy1) {
				e.setAttackSound(enemy1SlashSound);
			} else if (e instanceof Enemy2) {
				e.setAttackSound(enemy2SlashSound);
			} else if (e instanceof Enemy3) {
				e.setAttackSound(enemy3FireballSound);
			} else if (e instanceof Boss) {
				((Boss) e).setAttackSounds(enemy2SlashSound, enemy3FireballSound);
			}
			e.setPosition(ed.x, ed.y);
			enemies.add(e);
		}

		item = null;
		rewardItem = null;
		if (data.itemSprite != null) {
			Item it = new Item(tileMap, data.itemSprite, data.itemName);
			if (data.npcGivesItem) {
				rewardItem = it;
			} else {
				it.setPosition(data.itemX, data.itemY);
				item = it;
			}
		}
	}

	private Sound loadSound(String resourcePath) {
		synchronized (SOUND_CACHE) {
			Sound sound = SOUND_CACHE.get(resourcePath);
			if (sound != null) {
				return sound;
			}
			URL resource = getClass().getResource(resourcePath);
			if (resource == null) {
				throw new IllegalStateException("Missing sound resource: " + resourcePath);
			}
			try {
				sound = new Sound(resource);
				SOUND_CACHE.put(resourcePath, sound);
				return sound;
			} catch (IOException e) {
				throw new IllegalStateException("Could not load sound resource: " + resourcePath, e);
			}
		}
	}

	public void startSoundtrack() {
		if (data.soundtrack == null) {
			return;
		}
		if (soundtrack == null) {
			soundtrack = loadSound(data.soundtrack);
		}
		soundtrack.loop();
	}

	public void stopSoundtrack() {
		if (soundtrack != null) {
			soundtrack.stop();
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
	private Boss getDeadBoss() {
		for (Enemy e : enemies) {
			if (e instanceof Boss && ((Boss) e).isDeathComplete())
				return (Boss) e;
		}
		return null;
	}
	private boolean isAtBossDoor() {
		Boss b = getDeadBoss();
		if (b == null)
			return false;
		return Math.abs(player.getx() - b.getx()) <= BOSS_DOOR_RANGE
				&& Math.abs(player.gety() - b.gety()) <= BOSS_DOOR_RANGE;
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

	private boolean objectiveDone() {
		return (!data.npcRequiresAllEnemiesDead || getAliveEnemyCount() == 0)
				&& (!data.npcRequiresAllLeversOn || allLeversOn())
				&& (!data.npcRequiresItem || itemCollected);
	}

	private boolean isNearItem() {
		return item != null && item.isNear(player);
	}

	private void startAcquire(Item it) {
		acquire.start(it.getImage(), it.getName());
		player.setLeft(false);
		player.setRight(false);
		player.setDown(false);
		player.setJumping(false);
	}

	private void pickUpItem() {
		itemCollected = true;
		startAcquire(item);
		item = null;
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

	private NPC getTalkingExtra() {
		for (NPC n : extraNpcs) {
			if (n.isTalking())
				return n;
		}
		return null;
	}

	private NPC getNearestExtra() {
		NPC best = null;
		int bestDist = Integer.MAX_VALUE;
		for (NPC n : extraNpcs) {
			if (!n.isNear(player))
				continue;
			int d = Math.abs(n.getx() - player.getx());
			if (d < bestDist) {
				bestDist = d;
				best = n;
			}
		}
		return best;
	}

	private boolean isAnyNpcTalking() {
		return (npc != null && npc.isTalking()) || getTalkingExtra() != null;
	}

	private boolean isNearAnyNpc() {
		return (npc != null && npc.isNear(player)) || getNearestExtra() != null;
	}

	private void interact() {
		NPC talkingExtra = getTalkingExtra();
		if (talkingExtra != null) {
			talkingExtra.interact();
			return;
		}
		NPC nearExtra = (npc != null && npc.isTalking()) ? null : getNearestExtra();
		if (nearExtra != null && (npc == null || !npc.isNear(player)
				|| Math.abs(nearExtra.getx() - player.getx()) < Math.abs(npc.getx() - player.getx()))) {
			nearExtra.interact();
			return;
		}
		if (npc != null && (npc.isTalking() || npc.isNear(player))) {
			if (!npc.isTalking() && data.completionDialogue != null && !completionActive && objectiveDone()) {
				npc.setDialogue(data.completionDialogue);
				completionActive = true;
			}

			boolean wasTalking = npc.isTalking();
			npc.interact();

			if (wasTalking && !npc.isTalking() && data.npcLeadsToNextLevel && objectiveDone()
					&& (data.completionDialogue == null || completionActive)) {
				if (rewardItem != null && !rewardGiven) {
					rewardGiven = true;
					pendingConfirm = true;
					startAcquire(rewardItem);
				} else {
					openConfirm();
				}
			}
			return;
		}
		if (isNearItem()) {
			pickUpItem();
			return;
		}
		Lever near = getNearestLever();
		if (near != null) {
			openQuestion(near);
			return;
		}
		if (isAtDoor() || isAtBossDoor()) {
			openConfirm();
		}
	}
	
	public void update() {
		if (acquire.isActive()) {
			acquire.update();
			if (acquire.isActive())
				return;
		}
		if (pendingConfirm) {
			pendingConfirm = false;
			openConfirm();
		}
		player.update();
		for (Prop p : props) p.update();
		if (npc != null) {
			npc.update();
			if (npc.isTalking()) npc.faceTowards(player);
		}
		for (NPC n : extraNpcs) {
			n.update();
			if (n.isTalking()) n.faceTowards(player);
		}

		for (int i = enemies.size() - 1; i >= 0; i--) {
			Enemy e = enemies.get(i);
			e.update(player);
			if (e.shouldRemove())
				enemies.remove(i);
		}
		player.checkAttack(enemies);

		// player died: restart the level
		if (player.gety() + player.getCHeight() / 2 >= tileMap.getHeight()) {
			player.setHealth(0);
		}
		if (player.isDead()) {
			init();
			startSoundtrack();
			return;
		}

		tileMap.setPosition(GamePanel.WIDTH / 2 - player.getx(), GamePanel.HEIGHT / 2 - player.gety());

		//System.out.println("Player position: (" + player.getx() + ", " + player.gety() + ")");
	}

	public void draw(Graphics2D g) {
		bg.draw(g);
		tileMap.draw(g);
		for (Prop p : props) p.draw(g);
		for (Lever l : levers) l.draw(g);
		if (item != null) item.draw(g);
		for (Enemy e : enemies) e.draw(g);
		if (npc != null) npc.draw(g);
		for (NPC n : extraNpcs) n.draw(g);
		player.draw(g);
		if (npc != null) npc.drawDialogueBox(g);
		for (NPC n : extraNpcs) n.drawDialogueBox(g);
		hud.draw(g);

		if (confirming) {
			drawConfirmBox(g);
		} else if (questioning){
			drawQuestionImage(g);
			drawQuestionBox(g);
		} else if ((isAtDoor() || isAtBossDoor()) && (npc == null || !npc.isTalking())) {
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
		} else if (isNearItem() && (npc == null || !npc.isTalking())) {
			drawHint(g, "[E] Pick up", 28);
		} else if (isNearAnyNpc() && !isAnyNpcTalking()) {
			drawHint(g, "[E] Talk", 20);
		}
		if (acquire.isActive()) acquire.draw(g);
	}

	private void drawConfirmBox(Graphics2D g) {
		int bx = 10, by = 180, bw = 300, bh = 50;
		g.setColor(new Color(0, 0, 0, 200));
		g.fillRect(bx, by, bw, bh);
		g.setColor(Color.WHITE);
		g.drawRect(bx, by, bw, bh);
		g.setFont(new Font("Arial", Font.PLAIN, 12));
		g.drawString(data.returnsToMenu ? "Return to menu?" : "Move to the next map?", bx + 8, by + 22);
		g.drawString("[E] Yes     [Q] No", bx + 8, by + bh - 8);
	}
	
	private void drawQuestionImage(Graphics2D g) {
		java.awt.image.BufferedImage img = currentLever.getQuestionImage();
		if (img == null)
			return;
		g.drawImage(img, (GamePanel.WIDTH - img.getWidth()) / 2, (GamePanel.HEIGHT - img.getHeight()) / 2, null);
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
		if (acquire.isActive()) {
			if (k == KeyEvent.VK_E && !eHeld) {
				eHeld = true;
				acquire.skip();
			}
			return;
		}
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
				if (data.returnsToMenu)
					gsm.setState(GameStateManager.MENUSTATE);
				else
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
			if (player.setDashing()) {
				dashSound.play();
			}
		}
		if (k == KeyEvent.VK_K && !kHeld) {
			kHeld = true;
			if (player.setScratching()) {
				clawSound.play();
			}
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