package entity;

import main.Sound;
import tilemap.TileMap;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import javax.imageio.ImageIO;

public abstract class Enemy extends MapObject {

	// actions = rows in the sprite sheet, in this order
	protected static final int IDLE = 0;
	protected static final int MOVE = 1;
	protected static final int SLASH = 2;
	protected static final int DAMAGE = 3;
	protected static final int PERISH = 4;

	// sheets are loaded once and shared
	private static final HashMap<String, BufferedImage> cache = new HashMap<String, BufferedImage>();

	protected BufferedImage[][] sprites; // [action][frame]
	protected long[] delays = { 150, 120, 80, 100, 120 }; // ms per frame, per action

	// stats: subclasses override these in their constructor
	protected int health;
	protected int maxHealth;
	protected int attackDamage;
	protected boolean flying;
	private Sound attackSound;

	// AI tuning
	protected int damageAction = DAMAGE;
	protected int perishAction = PERISH;
	protected double sightRange = 120; // horizontal distance at which it notices the player
	protected double sightHeight = 40; // vertical tolerance
	protected double attackRange = 28; // distance at which it starts a slash
	protected int slashRange = 36; // reach of the slash hitbox
	protected int slashHitFrame = 3; // slash frame on which damage is applied
	protected long attackCooldown = 1000; // ms between slashes

	private boolean dead;
	private boolean remove;
	protected boolean flinching;
	private boolean slashing;
	private boolean slashHit;
	private boolean patrolling;

	private long lastSlashTime;
	private int wanderDir;
	private long wanderTimer;

	public Enemy(TileMap tm, String spritePath, int[] numFrames, int frameWidth, int frameHeight) {
		super(tm);

		width = frameWidth;
		height = frameHeight;
		facingRight = true;

		try {
			BufferedImage sheet = cache.get(spritePath);
			if (sheet == null) {
				sheet = ImageIO.read(Enemy.class.getResourceAsStream(spritePath));
				cache.put(spritePath, sheet);
			}
			sprites = new BufferedImage[numFrames.length][];
			for (int i = 0; i < numFrames.length; i++) {
				sprites[i] = new BufferedImage[numFrames[i]];
				for (int j = 0; j < numFrames[i]; j++) {
					sprites[i][j] = sheet.getSubimage(j * width, i * height, width, height);
				}
			}
		} catch (Exception e) {
			System.err.println("Could not load enemy: " + spritePath);
			e.printStackTrace();
		}

		animation = new Animation();
		currentAction = -1;
		setAction(IDLE);
		wanderTimer = System.nanoTime();
	}

	// ---------- state ----------

	public boolean isDead() {
		return dead;
	}

	public boolean shouldRemove() {
		return remove;
	}

	public void setAttackSound(Sound attackSound) {
		this.attackSound = attackSound;
	}

	protected void playAttackSound() {
		if (attackSound != null) {
			attackSound.play();
		}
	}

	protected void setAction(int action) {
		if (currentAction == action)
			return;
		currentAction = action;
		animation.setFrames(sprites[action]);
		animation.setDelay(delays[action]);
	}

	// called by the player's attacks
	public void hit(int damage) {
		if (dead)
			return;

		health -= damage;
		cancelAttack();
		dx = 0;

		if (health <= 0) {
			health = 0;
			dead = true;
			flinching = false;
			setAction(perishAction);
		} else {
			flinching = true;
			currentAction = -1; // force the animation to restart if hit again
			setAction(damageAction);
		}
	}

	protected void cancelAttack() {
		slashing = false;
	}

	// ---------- AI ----------

	// override this in a subclass for completely different behaviour
	protected void updateAI(Player p) {
		dx = 0;

		if (dead || flinching)
			return;

		if (slashing) {
			// deal damage once, on the chosen frame of the swing
			if (!slashHit && animation.getFrame() >= slashHitFrame) {
				slashHit = true;
				if (getSlashRectangle().intersects(p.getRectangle())) {
					p.hit(attackDamage);
				}
			}
			return;
		}

		boolean sees = Math.abs(p.getx() - x) <= sightRange && Math.abs(p.gety() - y) <= sightHeight;

		if (sees) {
			facingRight = p.getx() > x;
			double dist = Math.abs(p.getx() - x);

			if (dist <= attackRange) {
				long sinceSlash = (System.nanoTime() - lastSlashTime) / 1000000;
				if (sinceSlash >= attackCooldown) {
					slashing = true;
					slashHit = false;
					setAction(SLASH);
					playAttackSound();
				} else {
					setAction(IDLE);
				}
			} else {
				dx = facingRight ? moveSpeed : -moveSpeed;
				setAction(MOVE);
			}
		} else {
			wander();
		}
	}

	protected void wander() {
		patrolling = true;

		long elapsed = (System.nanoTime() - wanderTimer) / 1000000;
		if (elapsed > 2000) {
			wanderDir = (int) (Math.random() * 3) - 1;
			wanderTimer = System.nanoTime();
		}

		if (wanderDir == 0) {
			setAction(IDLE);
			return;
		}
		facingRight = wanderDir == 1;
		dx = wanderDir * moveSpeed * 0.5;
		setAction(MOVE);
	}

	private Rectangle getSlashRectangle() {
		int rx = facingRight ? (int) x : (int) x - slashRange;
		return new Rectangle(rx, (int) y - cheight / 2, slashRange, cheight);
	}

	// ---------- update / draw ----------

	public void update(Player p) {
		patrolling = false;
		updateAI(p);

		if (falling && !flying) {
			dy += fallSpeed;
			if (dy > maxFallSpeed)
				dy = maxFallSpeed;
		}

		checkTileMapCollision();

		// hit a wall while patrolling: turn around
		if (patrolling && wanderDir != 0 && dx == 0) {
			wanderDir = -wanderDir;
		}

		setPosition(xtemp, ytemp);
		animation.update();

		// check whether the current action has finished
		if (dead) {
			if (animation.hasPlayedOnce())
				remove = true;
		} else if (flinching) {
			if (animation.hasPlayedOnce()) {
				flinching = false;
				setAction(IDLE);
			}
		} else if (slashing) {
			if (animation.hasPlayedOnce()) {
				slashing = false;
				lastSlashTime = System.nanoTime();
				setAction(IDLE);
			}
		}
	}

	public void draw(Graphics2D g) {
		setMapPosition();
		if (notOnScreen())
			return;

		int drawX = (int) (x + xmap - width / 2);
		int drawY = (int) (y + ymap - height / 2);

		if (facingRight) {
			g.drawImage(animation.getImage(), drawX, drawY, null);
		} else {
			g.drawImage(animation.getImage(), drawX + width, drawY, -width, height, null);
		}
	}
}