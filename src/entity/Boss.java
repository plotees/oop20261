package entity;

import main.Sound;
import tilemap.Tile;
import tilemap.TileMap;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;

public class Boss extends Enemy {

	// rows: 0-5 normal (IDLE, MOVE, SLASH, DASH, SHOOT, HURT), 6 ENRAGE,
	//       7-12 the same six actions enraged, 13 FALL, 14 DEAD
	private static final int[] FRAMES = { 4, 6, 4, 4, 3, 3, 4, 4, 6, 4, 4, 3, 3, 4, 4 };

	// IDLE, MOVE and SLASH (0, 1, 2) are inherited from Enemy
	private static final int DASH = 3;
	private static final int SHOOT = 4;
	private static final int HURT = 5;
	private static final int ENRAGE = 6;
	private static final int FALL = 13;
	private static final int DEAD = 14;
	private static final int ENRAGED_OFFSET = 7; // normal action + 7 = enraged action

	// shift the drawing down (positive) if the sprite has empty space under its feet
	private static final int SPRITE_Y_OFFSET = 10;

	// stats (enraged = x2 on damage, speeds and attack rate)
	private static final int MAX_HEALTH = 500;
	private static final double MOVE_SPEED = 1.0;
	private static final double DASH_SPEED = 5;
	private static final double FIRE_SPEED = 3;
	private static final int SLASH_DAMAGE = 10;
	private static final int DASH_DAMAGE = 15;
	private static final int SHOOT_DAMAGE = 30;

	// cooldowns in ms (divided by 2 when enraged)
	private static final long SLASH_COOLDOWN = 1000;
	private static final long DASH_COOLDOWN = 3000;
	private static final long SHOOT_COOLDOWN = 500;
	private static final long FLINCH_GUARD = 700; // min ms between DAMAGE animations

	// attack choice by horizontal distance
	private static final double SLASH_TRIGGER = 55;
	private static final double DASH_TRIGGER = 140;
	// beyond DASH_TRIGGER (up to sightRange) it shoots

	private static final int SLASH_REACH = 60;
	private static final int SLASH_HIT_FRAME = 2;
	private static final int DASH_MOVE_FRAME = 1; // frame 0 is the wind-up
	private static final int SHOOT_FIRE_FRAME = 2; // muzzle-flash frame

	private static final double MUZZLE_X = 34;
	private static final double MUZZLE_Y = -8;
	private static final double AIM_LEAD = 24;
	private static final double AIM_SPREAD = 0.1;

	// state
	private boolean enraged;
	private boolean enraging;
	private boolean defeated;
	private boolean hurt;
	private boolean slashing;
	private boolean slashHit;
	private boolean dashing;
	private boolean dashMoving;
	private boolean dashHit;
	private boolean shooting;
	private boolean shotFired;

	private long lastSlashTime;
	private long lastDashTime;
	private long lastShotTime;
	private long lastFlinchTime;

	private ArrayList<EnemyFireBall> fireBalls = new ArrayList<EnemyFireBall>();
	private Sound dashAttackSound;
	private Sound fireballSound;

	public Boss(TileMap tm) {
		super(tm, "/Sprites/Enemies/boss.png", FRAMES, 96, 96);

		cwidth = 40;
		cheight = 60;

		moveSpeed = MOVE_SPEED;
		fallSpeed = 0.15;
		maxFallSpeed = 4.0;

		health = maxHealth = MAX_HEALTH;

		sightRange = 400;
		sightHeight = 100;

		// ms per frame, per action (same timing normal and enraged)
		delays = new long[] { 150, 100, 90, 110, 200, 100, 150, 150, 100, 90, 110, 200, 100, 150, 200 };

		// the base constructor started IDLE with the default delays, so restart it
		currentAction = -1;
		setAction(IDLE);

		long now = System.nanoTime();
		lastSlashTime = now; // short grace period before the first attacks
		lastDashTime = now;
		lastShotTime = now;
		lastFlinchTime = now - FLINCH_GUARD * 1000000L;
	}

	public void setAttackSounds(Sound dashAttackSound, Sound fireballSound) {
		this.dashAttackSound = dashAttackSound;
		this.fireballSound = fireballSound;
	}

	// ---------- helpers ----------

	private int power() {
		return enraged ? 2 : 1;
	}

	private boolean ready(long last, long cooldown) {
		return msSince(last) >= cooldown / power();
	}

	private long msSince(long t) {
		return (System.nanoTime() - t) / 1000000;
	}

	// the base class (wander) asks for IDLE/MOVE; the enraged rows are used once enraged
	@Override
	protected void setAction(int action) {
		if (enraged && action <= HURT)
			action += ENRAGED_OFFSET;
		super.setAction(action);
	}

	@Override
	public boolean isDead() {
		return defeated;
	}

	// the corpse stays on the map forever
	@Override
	public boolean shouldRemove() {
		return false;
	}
	public boolean isDeathComplete() {
		return defeated && currentAction == DEAD;
	}

	// ---------- damage ----------

	@Override
	public void hit(int damage) {
		if (defeated || enraging) // invulnerable while enraging
			return;

		health -= damage;

		if (health <= 0) {
			health = 0;
			defeated = true;
			cancelAttack();
			hurt = false;
			dx = 0;
			setAction(FALL);
			return;
		}

		if (!enraged && health < maxHealth / 2) {
			cancelAttack();
			hurt = false;
			dx = 0;
			enraging = true;
			setAction(ENRAGE);
			return;
		}

		// stun-lock guard: damage still applies, but no new flinch (and no interrupt)
		if (hurt || msSince(lastFlinchTime) < FLINCH_GUARD)
			return;

		cancelAttack();
		dx = 0;
		hurt = true;
		lastFlinchTime = System.nanoTime();
		currentAction = -1; // force the animation to restart
		setAction(HURT);
	}

	@Override
	protected void cancelAttack() {
		super.cancelAttack();
		long now = System.nanoTime();
		if (slashing)
			lastSlashTime = now;
		if (dashing)
			lastDashTime = now;
		if (shooting)
			lastShotTime = now;
		slashing = false;
		dashing = false;
		dashMoving = false;
		shooting = false;
	}

	// ---------- AI ----------

	private Rectangle slashBox() {
		int rx = facingRight ? (int) x : (int) x - SLASH_REACH;
		return new Rectangle(rx, (int) y - cheight / 2, SLASH_REACH, cheight);
	}

	private void walkToward() {
		dx = facingRight ? moveSpeed : -moveSpeed;
		setAction(MOVE);
	}

	@Override
	protected void updateAI(Player p) {
		dx = 0;

		if (defeated || hurt || enraging)
			return;

		// SLASH (like Enemy1): damage once, on the swing frame
		if (slashing) {
			if (!slashHit && animation.getFrame() >= SLASH_HIT_FRAME) {
				slashHit = true;
				if (slashBox().intersects(p.getRectangle())) {
					p.hit(SLASH_DAMAGE * power());
				}
			}
			return;
		}

		// DASH (like Enemy2): direction locked, charges through the player
		if (dashing) {
			dashMoving = animation.getFrame() >= DASH_MOVE_FRAME;
			if (dashMoving) {
				dx = facingRight ? DASH_SPEED * power() : -DASH_SPEED * power();
				if (!dashHit && intersects(p)) {
					dashHit = true;
					p.hit(DASH_DAMAGE * power());
				}
			}
			return;
		}

		// SHOOT (like Enemy3): hover in place, fire on the muzzle-flash frame
		if (shooting) {
			facingRight = p.getx() > x;
			if (!shotFired && animation.getFrame() >= SHOOT_FIRE_FRAME) {
				shotFired = true;
				spawnFireBall(p);
			}
			return;
		}

		boolean sees = Math.abs(p.getx() - x) <= sightRange && Math.abs(p.gety() - y) <= sightHeight;
		if (!sees) {
			wander();
			return;
		}

		facingRight = p.getx() > x;
		double dist = Math.abs(p.getx() - x);

		if (dist <= SLASH_TRIGGER) {
			if (ready(lastSlashTime, SLASH_COOLDOWN)) {
				slashing = true;
				slashHit = false;
				setAction(SLASH);
			} else {
				setAction(IDLE); // already on top of the player: wait for the cooldown
			}
		} else if (dist <= DASH_TRIGGER) {
			if (ready(lastDashTime, DASH_COOLDOWN)) {
				dashing = true;
				dashHit = false;
				dashMoving = false;
				setAction(DASH);
				if (dashAttackSound != null) {
					dashAttackSound.play();
				}
			} else {
				walkToward();
			}
		} else {
			if (ready(lastShotTime, SHOOT_COOLDOWN)) {
				shooting = true;
				shotFired = false;
				setAction(SHOOT);
			} else {
				walkToward();
			}
		}
	}

	private void spawnFireBall(Player p) {
		double ox = x + (facingRight ? MUZZLE_X : -MUZZLE_X);
		double oy = y + MUZZLE_Y;

		double targetX = p.getx() + (p.isFacingRight() ? AIM_LEAD : -AIM_LEAD);
		double targetY = p.gety();

		double angle = Math.atan2(targetY - oy, targetX - ox);
		angle += (Math.random() * 2 - 1) * AIM_SPREAD;

		double speed = FIRE_SPEED * power();
		EnemyFireBall fb = new EnemyFireBall(tileMap, Math.cos(angle) * speed, Math.sin(angle) * speed);
		fb.setPosition(ox, oy);
		fireBalls.add(fb);
		if (fireballSound != null) {
			fireballSound.play();
		}
	}

	// ---------- collision ----------
	// MapObject's collision assumes a box of about one tile, so a 40x60 box would snap to
	// the wrong place. This version checks every tile the box overlaps and snaps exactly.

	private boolean blocked(double cx, double cy) {
		int left = (int) Math.floor((cx - cwidth / 2.0) / tileSize);
		int right = (int) Math.floor((cx + cwidth / 2.0 - 1) / tileSize);
		int top = (int) Math.floor((cy - cheight / 2.0) / tileSize);
		int bottom = (int) Math.floor((cy + cheight / 2.0 - 1) / tileSize);

		for (int r = top; r <= bottom; r++) {
			for (int c = left; c <= right; c++) {
				if (tileMap.getType(r, c) == Tile.BLOCKED)
					return true;
			}
		}
		return false;
	}

	@Override
	public void checkTileMapCollision() {
		xtemp = x;
		ytemp = y;

		// vertical
		if (dy != 0) {
			if (blocked(x, y + dy)) {
				if (dy > 0) {
					int row = (int) Math.floor((y + dy + cheight / 2.0 - 1) / tileSize);
					ytemp = row * tileSize - cheight / 2.0;
					falling = false;
				} else {
					int row = (int) Math.floor((y + dy - cheight / 2.0) / tileSize);
					ytemp = (row + 1) * tileSize + cheight / 2.0;
				}
				dy = 0;
			} else {
				ytemp += dy;
			}
		}

		// horizontal
		if (dx != 0) {
			if (blocked(x + dx, ytemp)) {
				if (dx > 0) {
					int col = (int) Math.floor((x + dx + cwidth / 2.0 - 1) / tileSize);
					xtemp = col * tileSize - cwidth / 2.0;
				} else {
					int col = (int) Math.floor((x + dx - cwidth / 2.0) / tileSize);
					xtemp = (col + 1) * tileSize + cwidth / 2.0;
				}
				dx = 0;
			} else {
				xtemp += dx;
			}
		}

		// walked off a ledge?
		if (!falling && !blocked(xtemp, ytemp + 1)) {
			falling = true;
		}
	}

	// ---------- update / draw ----------

	@Override
	public void update(Player p) {
		super.update(p); // AI, gravity, collision, position, animation

		if (defeated) {
			// FALL plays once, then DEAD loops forever
			if (currentAction == FALL && animation.hasPlayedOnce()) {
				setAction(DEAD);
			}
		} else if (hurt) {
			if (animation.hasPlayedOnce()) {
				hurt = false;
				setAction(IDLE);
			}
		} else if (enraging) {
			if (animation.hasPlayedOnce()) {
				enraging = false;
				enraged = true;
				moveSpeed = MOVE_SPEED * 2;
				setAction(IDLE); // now maps to IDLE_ENRAGED
			}
		} else if (slashing) {
			if (animation.hasPlayedOnce()) {
				slashing = false;
				lastSlashTime = System.nanoTime();
				setAction(IDLE);
			}
		} else if (dashing) {
			// ends when the animation finishes or it slams into a wall
			if (animation.hasPlayedOnce() || (dashMoving && dx == 0)) {
				dashing = false;
				dashMoving = false;
				lastDashTime = System.nanoTime();
				setAction(IDLE);
			}
		} else if (shooting) {
			if (animation.hasPlayedOnce()) {
				shooting = false;
				lastShotTime = System.nanoTime();
				setAction(IDLE);
			}
		}

		// fireballs keep flying even after the boss dies
		for (int i = fireBalls.size() - 1; i >= 0; i--) {
			EnemyFireBall fb = fireBalls.get(i);
			fb.update();
			if (!fb.isHit() && fb.intersects(p)) {
				p.hit(SHOOT_DAMAGE * power());
				fb.setHit();
			}
			if (fb.shouldRemove())
				fireBalls.remove(i);
		}
	}

	@Override
	public void draw(Graphics2D g) {
		for (EnemyFireBall fb : fireBalls)
			fb.draw(g);

		setMapPosition();
		if (notOnScreen())
			return;

		// feet of the sprite sit on the bottom of the hitbox
		int drawX = (int) (x + xmap - width / 2);
		int drawY = (int) (y + ymap + cheight / 2 - height) + SPRITE_Y_OFFSET;

		if (facingRight) {
			g.drawImage(animation.getImage(), drawX, drawY, null);
		} else {
			g.drawImage(animation.getImage(), drawX + width, drawY, -width, height, null);
		}
	}
}
