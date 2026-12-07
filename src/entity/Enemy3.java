package entity;

import tilemap.TileMap;

import java.awt.Graphics2D;
import java.util.ArrayList;

public class Enemy3 extends Enemy {

	// IDLE/FLIGHT, FIREBALL, DAMAGED, PERISH
	private static final int[] FRAMES = { 5, 2, 3, 4 };

	// Row 0 (idle AND flight share it) is Enemy.IDLE. The other rows don't match the base
	// class numbering, so use these instead of Enemy.MOVE / SLASH / DAMAGE / PERISH.
	private static final int FIREBALL = 1;
	private static final int DAMAGED = 2;
	private static final int PERISHED = 3;

	// flight tuning
	private double hoverDistance = 70; // horizontal distance it keeps from the player
	private double hoverHeight = 28; // how far above the player it hovers
	private double patrolRadiusX = 50; // wander area around its spawn point
	private double patrolRadiusY = 20;

	// fireball tuning
	private double fireRange = 150; // distance at which it starts shooting
	private long fireCooldown = 2500; // ms between shots
	private double fireSpeed = 2.5; // player's fireball is 3.8, so this one can be dodged
	private double aimLead = 24; // aims this many px ahead of the way the player faces
	private double aimSpread = 0.1; // random aim error in radians (about 6 degrees)

	private boolean firing;
	private long lastFireTime;
	private ArrayList<EnemyFireBall> fireBalls = new ArrayList<EnemyFireBall>();

	// patrol state (home is captured on the first update, after the level has positioned it)
	private boolean homeSet;
	private double homeX;
	private double homeY;
	private double patrolX;
	private double patrolY;
	private boolean patrolPaused = true;
	private long patrolTimer;

	public Enemy3(TileMap tm) {
		super(tm, "/Sprites/Enemies/enemy3.png", FRAMES, 32, 32);

		cwidth = 20;
		cheight = 20;

		flying = true; // no gravity
		moveSpeed = 1.0;

		health = maxHealth = 30;
		attackDamage = 30; // fireball damage

		sightRange = 180;
		sightHeight = 140; // it's usually above the player, so be generous vertically

		// ms per frame, per action: FLIGHT, FIREBALL (slow = readable wind-up), DAMAGED, PERISH
		delays = new long[] { 100, 200, 100, 120 };
		damageAction = DAMAGED;
		perishAction = PERISHED;

		// the base constructor already started IDLE with the default delays, so restart it
		currentAction = -1;
		setAction(IDLE);

		lastFireTime = System.nanoTime(); // short grace period before the first shot
		patrolTimer = System.nanoTime();
	}

	// ---------- AI ----------

	@Override
	protected void updateAI(Player p) {
		dx = 0;
		dy = 0;

		if (!homeSet) {
			homeX = x;
			homeY = y;
			homeSet = true;
		}

		if (isDead() || flinching)
			return;

		// winding up a shot: hover in place, keep facing the player
		if (firing) {
			facingRight = p.getx() > x;
			return;
		}

		boolean sees = Math.abs(p.getx() - x) <= sightRange && Math.abs(p.gety() - y) <= sightHeight;
		if (!sees) {
			patrol();
			return;
		}

		facingRight = p.getx() > x;
		setAction(IDLE);

		double dist = Math.hypot(p.getx() - x, p.gety() - y);
		long sinceFire = (System.nanoTime() - lastFireTime) / 1000000;

		if (dist <= fireRange && sinceFire >= fireCooldown) {
			firing = true;
			setAction(FIREBALL);
			return;
		}

		// otherwise hover above and to the side of the player (stays on whichever side it is already on)
		double side = x >= p.getx() ? 1 : -1;
		double targetX = p.getx() + side * hoverDistance;
		double targetY = Math.max(p.gety() - hoverHeight, cheight);
		flyToward(targetX, targetY, moveSpeed);
	}

	// lazy drifting around the spawn point, with pauses
	private void patrol() {
		setAction(IDLE);

		long elapsed = (System.nanoTime() - patrolTimer) / 1000000;
		if (elapsed > 2500) {
			patrolTimer = System.nanoTime();
			patrolPaused = Math.random() < 0.3;
			patrolX = homeX + (Math.random() * 2 - 1) * patrolRadiusX;
			patrolY = homeY + (Math.random() * 2 - 1) * patrolRadiusY;
		}

		if (patrolPaused)
			return;

		flyToward(patrolX, patrolY, moveSpeed * 0.5);
		if (dx != 0)
			facingRight = dx > 0;
	}

	// sets dx/dy to move toward a point; slows down near it so it doesn't jitter
	private void flyToward(double tx, double ty, double speed) {
		double ddx = tx - x;
		double ddy = ty - y;
		double dist = Math.hypot(ddx, ddy);
		if (dist < 2)
			return;

		double s = Math.min(speed, dist);
		dx = ddx / dist * s;
		dy = ddy / dist * s;
	}

	private void spawnFireBall(Player p) {
		playAttackSound();

		// aim at the player, a bit ahead of the direction they're facing
		double targetX = p.getx() + (p.isFacingRight() ? aimLead : -aimLead);
		double targetY = p.gety();

		double angle = Math.atan2(targetY - y, targetX - x);
		angle += (Math.random() * 2 - 1) * aimSpread;

		EnemyFireBall fb = new EnemyFireBall(tileMap, Math.cos(angle) * fireSpeed, Math.sin(angle) * fireSpeed);
		// start a little out from the bird, along the shot direction
		fb.setPosition(x + Math.cos(angle) * 14, y + Math.sin(angle) * 14);
		fireBalls.add(fb);
	}

	// ---------- update / draw ----------

	@Override
	public void update(Player p) {
		super.update(p);

		// fireball animation finished: shoot
		if (firing && animation.hasPlayedOnce()) {
			firing = false;
			lastFireTime = System.nanoTime();
			spawnFireBall(p);
			setAction(IDLE);
		}

		// fireballs keep flying even while the bird is dying
		for (int i = fireBalls.size() - 1; i >= 0; i--) {
			EnemyFireBall fb = fireBalls.get(i);
			fb.update();
			if (!fb.isHit() && fb.intersects(p)) {
				p.hit(attackDamage);
				fb.setHit();
			}
			if (fb.shouldRemove())
				fireBalls.remove(i);
		}
	}

	// getting hit interrupts the shot and resets the cooldown
	@Override
	protected void cancelAttack() {
		super.cancelAttack();
		if (firing) {
			firing = false;
			lastFireTime = System.nanoTime();
		}
	}

	// don't get removed from the level while its fireballs are still in the air
	@Override
	public boolean shouldRemove() {
		return super.shouldRemove() && fireBalls.isEmpty();
	}

	@Override
	public void draw(Graphics2D g) {
		for (EnemyFireBall fb : fireBalls)
			fb.draw(g);

		// perish animation finished: the body is gone, only fireballs may remain
		if (!super.shouldRemove())
			super.draw(g);
	}
}
