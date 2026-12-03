package entity;

import tilemap.TileMap;

public class EnemyFactory {

	public static final int ENEMY1 = 1;
	public static final int ENEMY2 = 2;
	public static final int ENEMY3 = 3;
	public static final int BOSS = 4;

	public static Enemy create(int type, TileMap tm) {
		switch (type) {
		case ENEMY1:
			return new Enemy1(tm);
		case ENEMY2:
			return new Enemy2(tm);
		case ENEMY3:
			return new Enemy3(tm);
		case BOSS:
			return new Boss(tm);
		default:
			throw new IllegalArgumentException("Unknown enemy type: " + type);
		}
	}
}