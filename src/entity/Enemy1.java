package entity;

import tilemap.TileMap;

public class Enemy1 extends Enemy {

	// IDLE, MOVE, SLASH, DAMAGE, PERISH
	private static final int[] FRAMES = { 4, 4, 6, 2, 4 };

	public Enemy1(TileMap tm) {
		super(tm, "/Sprites/Enemies/enemy1.png", FRAMES, 32, 32);

		cwidth = 20;
		cheight = 20;

		moveSpeed = 0.8;
		fallSpeed = 0.15;
		maxFallSpeed = 4.0;

		health = maxHealth = 40;
		attackDamage = 15;
		attackCooldown = 1200;
	}
}
