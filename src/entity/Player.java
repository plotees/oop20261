package entity;

import main.Sound;
import tilemap.*;

import java.util.ArrayList;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;

@SuppressWarnings("all")
public class Player extends MapObject {

	// player
	private double health;   // was int
	private int maxHealth;
	private double fire;     // was int
	private int maxFire;
	private boolean dead;
	private boolean flinching;
	private long flinchTimer;

	// dash
	private boolean dashing;
	private double dashSpeed;
	private int dashCost;

	// fireball
	private boolean firing;
	private int fireCost;
	private int fireBallDamage;
	private Sound fireballSound;
	private Sound hurtSound;
	private double healthRegenPerSecond = 2;
	private double fireRegenPerSecond = 6;
	private long lastRegenTime;
	private ArrayList<FireBall> fireBalls;

	// scratch
	private boolean scratching;
	private int scratchCost;
	private int scratchDamage;
	private int scratchRange;
	private ArrayList<Enemy> scratchHits = new ArrayList<Enemy>();

	// animations
	private ArrayList<BufferedImage[]> sprites;
	// IDLE, WALKING, JUMPING, FALLING, DASHING, FIREBALL, SCRATCHING
	private final int[] numFrames = { 4, 6, 1, 1, 3, 2, 5 };

	// animation actions
	private static final int IDLE = 0;
	private static final int WALKING = 1;
	private static final int JUMPING = 2;
	private static final int FALLING = 3;
	private static final int DASHING = 4;
	private static final int FIREBALL = 5;
	private static final int SCRATCHING = 6;

	private static final int SCRATCH_FRAME_WIDTH = 64;

	public Player(TileMap tm) {

		super(tm);
		//size
		width = 32;
		height = 32;
		cwidth = 20;
		cheight = 20;

		//speed
		moveSpeed = 4;
		maxSpeed = 1.6;
		stopSpeed = 0.4;
		fallSpeed = 0.15;
		maxFallSpeed = 4.0;
		jumpStart = -4.0;
		stopJumpSpeed = 0.3;
		dashSpeed = 3.5;

		//main indexes
		health = maxHealth = 100;
		fire = maxFire = 100;
		fireCost = 20;
		dashCost = 10;
		fireBallDamage = 12;
		scratchCost = 1;
		scratchDamage = 10;
		scratchRange = 20;

		//misc
		facingRight = true;
		fireBalls = new ArrayList<FireBall>();
		lastRegenTime = System.nanoTime();

		// load sprites
		try {

			BufferedImage spritesheet = ImageIO
					.read(getClass().getResourceAsStream("/Sprites/Player/fox_sprite_sheett.png"));

			sprites = new ArrayList<BufferedImage[]>();
			for (int i = 0; i < 7; i++) {

				BufferedImage[] bi = new BufferedImage[numFrames[i]];

				// scratch frames are 64px wide, everything else uses the normal width
				int frameWidth = (i == SCRATCHING) ? SCRATCH_FRAME_WIDTH : width;

				for (int j = 0; j < numFrames[i]; j++) {
					bi[j] = spritesheet.getSubimage(j * frameWidth, i * height, frameWidth, height);
				}

				sprites.add(bi);

			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		animation = new Animation();
		currentAction = IDLE;
		animation.setFrames(sprites.get(IDLE));
		animation.setDelay(100);
	}

	public int getHealth() {
		return (int) health;
	}

	public int getMaxHealth() {
		return maxHealth;
	}

	public int getFire() {
		return (int) fire;
	}

	public int getMaxFire() {
		return maxFire;
	}

	private void spawnFireBall() {
		FireBall fb = new FireBall(tileMap, facingRight);
		// start a little in front of the player, at the same height
		fb.setPosition(facingRight ? x + 15 : x - 15, y);
		fireBalls.add(fb);
		if (fireballSound != null) {
			fireballSound.play();
		}
	}

	public void setSoundEffects(Sound fireballSound, Sound hurtSound) {
		this.fireballSound = fireballSound;
		this.hurtSound = hurtSound;
	}

	// only one action at a time: ignore the request if another is in progress
	private boolean isBusy() {
		return dashing || scratching || firing;
	}

	public boolean setDashing() {
		if (!isBusy() && fire >= dashCost) {
			fire -= dashCost;
			dashing = true;
			return true;
		}
		return false;
	}

	public void setFiring() {
		if (!isBusy() && fire >= fireCost) {
			fire -= fireCost;
			firing = true;
		}
	}

	public boolean setScratching() {
		if (!isBusy() && fire >= scratchCost) {
			fire -= scratchCost;
			scratching = true;
			scratchHits.clear();
			return true;
		}
		return false;
	}

	public boolean isDead() {
		return dead || health <= 0;
	}

	public void setHealth(double h) {
		health = h;
	}

	public void hit(int damage) {
		if (dead || flinching)
			return;
		health -= damage;
		if (health <= 0) {
			health = 0;
			dead = true;
		}
		flinching = true;
		flinchTimer = System.nanoTime();
		if (hurtSound != null) {
			hurtSound.play();
		}
	}

	private Rectangle getScratchRectangle() {
		int rx = facingRight ? (int) x : (int) x - scratchRange;
		return new Rectangle(rx, (int) y - cheight / 2, scratchRange, cheight);
	}

	// scratch and fireballs vs. enemies
	public void checkAttack(ArrayList<Enemy> enemies) {
		for (Enemy e : enemies) {
			if (e.isDead())
				continue;

			if (scratching && !scratchHits.contains(e) && getScratchRectangle().intersects(e.getRectangle())) {
				scratchHits.add(e);
				e.hit(scratchDamage);
			}

			for (FireBall fb : fireBalls) {
				if (e.isDead())
					break;
				if (!fb.isHit() && fb.intersects(e)) {
					e.hit(fireBallDamage);
					fb.setHit();
				}
			}
		}
	}

	private void getNextPosition() {

		// dash: fixed speed in the facing direction, no gravity while it lasts
		if (dashing) {
			dx = facingRight ? dashSpeed : -dashSpeed;
			dy = 0;
			return;
		}

		// movement
		if (left) {
			dx -= moveSpeed;
			if (dx < -maxSpeed) {
				dx = -maxSpeed;
			}
		} else if (right) {
			dx += moveSpeed;
			if (dx > maxSpeed) {
				dx = maxSpeed;
			}
		} else {
			if (dx > 0) {
				dx -= stopSpeed;
				if (dx < 0) {
					dx = 0;
				}
			} else if (dx < 0) {
				dx += stopSpeed;
				if (dx > 0) {
					dx = 0;
				}
			}
		}

		// cannot move while attacking, except in air
		if ((currentAction == SCRATCHING || currentAction == FIREBALL) && !(jumping || falling)) {
			dx = 0;
		}

		// jumping
		if (jumping && !falling) {
			dy = jumpStart;
			falling = true;
		}

		// falling
		if (falling) {

			dy += fallSpeed;

			if (dy > 0)
				jumping = false;
			if (dy < 0 && !jumping)
				dy += stopJumpSpeed;

			if (dy > maxFallSpeed)
				dy = maxFallSpeed;

		}

	}

	public void update() {

		// update position
		getNextPosition();
		checkTileMapCollision();
		setPosition(xtemp, ytemp);


		long now = System.nanoTime();
		double seconds = (now - lastRegenTime) / 1000000000.0;
		lastRegenTime = now;
		fire = Math.min(maxFire, fire + fireRegenPerSecond * seconds);
		health = Math.min(maxHealth, health + healthRegenPerSecond * seconds);

		if (flinching && (System.nanoTime() - flinchTimer) / 1000000 > 1000) {
			flinching = false;
		}

		// check whether the current action has finished
		if (currentAction == DASHING) {
			if (animation.hasPlayedOnce()) {
				dashing = false;
				dx = 0;
			}
		}
		if (currentAction == SCRATCHING) {
			if (animation.hasPlayedOnce())
				scratching = false;
		}
		if (currentAction == FIREBALL) {
			if (animation.hasPlayedOnce()) {
				firing = false;
				spawnFireBall();
			}
		}

		// set animation
		if (dashing) {
			if (currentAction != DASHING) {
				currentAction = DASHING;
				animation.setFrames(sprites.get(DASHING));
				animation.setDelay(60);
				width = 30;
			}
		} else if (scratching) {
			if (currentAction != SCRATCHING) {
				currentAction = SCRATCHING;
				animation.setFrames(sprites.get(SCRATCHING));
				animation.setDelay(50);
				width = SCRATCH_FRAME_WIDTH;
			}
		} else if (firing) {
			if (currentAction != FIREBALL) {
				currentAction = FIREBALL;
				animation.setFrames(sprites.get(FIREBALL));
				animation.setDelay(100);
				width = 30;
			}
		} else if (dy > 0) {
			if (currentAction != FALLING) {
				currentAction = FALLING;
				animation.setFrames(sprites.get(FALLING));
				animation.setDelay(100);
				width = 30;
			}
		} else if (dy < 0) {
			if (currentAction != JUMPING) {
				currentAction = JUMPING;
				animation.setFrames(sprites.get(JUMPING));
				animation.setDelay(-1);
				width = 30;
			}
		} else if (left || right) {
			if (currentAction != WALKING) {
				currentAction = WALKING;
				animation.setFrames(sprites.get(WALKING));
				animation.setDelay(40);
				width = 30;
			}
		} else {
			if (currentAction != IDLE) {
				currentAction = IDLE;
				animation.setFrames(sprites.get(IDLE));
				animation.setDelay(100);
				width = 30;
			}
		}

		animation.update();

		// set direction (locked while dashing or attacking)
		if (currentAction != SCRATCHING && currentAction != FIREBALL && currentAction != DASHING) {
			if (right)
				facingRight = true;
			if (left)
				facingRight = false;
		}

		for (int i = fireBalls.size() - 1; i >= 0; i--) {
			fireBalls.get(i).update();
			if (fireBalls.get(i).shouldRemove()) {
				fireBalls.remove(i);
			}
		}

	}

	public void draw(Graphics2D g) {

		for (int i = 0; i < fireBalls.size(); i++) {
			fireBalls.get(i).draw(g);
		}
		setMapPosition();

		// draw player
		if (flinching) {
			long elapsed = (System.nanoTime() - flinchTimer) / 1000000;
			if (elapsed / 100 % 2 == 0) {
				return;
			}
		}

		if (facingRight) {
			g.drawImage(animation.getImage(), (int) (x + xmap - width / 2), (int) (y + ymap - height / 2), null);
		} else {
			g.drawImage(animation.getImage(), (int) (x + xmap - width / 2 + width), (int) (y + ymap - height / 2),
					-width, height, null);
		}

	}

}