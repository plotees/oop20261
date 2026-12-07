package entity;

import tilemap.TileMap;

public class Enemy2 extends Enemy {

	// IDLE, MOVE, DASH_ATTACK, DAMAGE, PERISH
	private static final int[] FRAMES = { 4, 6, 5, 2, 5 };

	// DASH_ATTACK uses row 2 of the sheet, same slot SLASH uses in the base class
	private static final int DASH_ATTACK = 2;

	// dash tuning
	private double dashSpeed = 5;
	private double dashTriggerRange = 80; // distance at which it starts charging
	private int dashMoveFrame = 2; // frames before this are the wind-up (it stays still)
	private long dashCooldown = 2000; // ms between dashes

	private boolean dashing;
	private boolean dashMoving;
	private boolean dashHit;
	private long lastDashTime;

	public Enemy2(TileMap tm) {
		super(tm, "/Sprites/Enemies/enemy2.png", FRAMES, 32, 32);

		cwidth = 20;
		cheight = 20;

		moveSpeed = 1.0;
		fallSpeed = 0.15;
		maxFallSpeed = 4.0;

		health = maxHealth = 60;
		attackDamage = 20;

		// ms per frame, per action: IDLE, MOVE, DASH_ATTACK, DAMAGE, PERISH
		delays = new long[] { 150, 100, 110, 100, 120 };

		lastDashTime = System.nanoTime(); // short grace period before the first dash
	}

	@Override
	protected void updateAI(Player p) {
		dx = 0;

		if (isDead() || flinching)
			return;

		// mid-dash: direction is locked, it can't turn or stop
		if (dashing) {
			dashMoving = animation.getFrame() >= dashMoveFrame;
			if (dashMoving) {
				dx = facingRight ? dashSpeed : -dashSpeed;

				// charges THROUGH the player: damage once per dash, no blocking
				if (!dashHit && intersects(p)) {
					dashHit = true;
					p.hit(attackDamage);
				}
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
		long sinceDash = (System.nanoTime() - lastDashTime) / 1000000;

		if (dist <= dashTriggerRange && sinceDash >= dashCooldown) {
			dashing = true;
			dashHit = false;
			dashMoving = false;
			setAction(DASH_ATTACK);
			playAttackSound();
		} else if (dist > dashTriggerRange) {
			dx = facingRight ? moveSpeed : -moveSpeed;
			setAction(MOVE);
		} else {
			setAction(IDLE); // in range but recovering: face the player and wait
		}
	}

	@Override
	public void update(Player p) {
		super.update(p);

		// dash ends when the animation finishes or it slams into a wall
		if (dashing && (animation.hasPlayedOnce() || (dashMoving && dx == 0))) {
			endDash();
		}
	}

	private void endDash() {
		dashing = false;
		dashMoving = false;
		lastDashTime = System.nanoTime();
		setAction(IDLE);
	}

	// getting hit interrupts the dash
	@Override
	protected void cancelAttack() {
		super.cancelAttack();
		if (dashing) {
			dashing = false;
			dashMoving = false;
			lastDashTime = System.nanoTime();
		}
	}
}
