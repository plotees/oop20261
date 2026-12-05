package gameState;

import java.util.ArrayList;
import entity.EnemyFactory;

public class GameStateManager {

	private ArrayList<GameState> gameStates;
	private int currentState;

	public static final int MENUSTATE = 0;
	public static final int LEVEL1STATE = 5;
	public static final int NUM_LEVELS = 10;

	public GameStateManager() {
		gameStates = new ArrayList<GameState>();
		currentState = MENUSTATE;
		
		gameStates.add(new MenuState(this));

		LevelData[] levels = {
			new LevelData("/Maps/level1-0.map", "/Tilesets/sunny_tileset.png", "/Backgrounds/lvl1_bgg.png",
					50, 90)
					.withProps(
						new LevelData.PropData("/Props/hust_gate.png", 1, 300, 210),
						new LevelData.PropData("/Props/wall.png", 1, 218, 210),
						new LevelData.PropData("/Props/wall.png", 1, 184, 210),
						new LevelData.PropData("/Props/wall.png", 1, 150, 210),
						new LevelData.PropData("/Props/wall.png", 1, 116, 210),
						new LevelData.PropData("/Props/wall.png", 1, 82, 210),
						new LevelData.PropData("/Props/wall.png", 1, 48, 210),
						new LevelData.PropData("/Props/wall.png", 1, 14, 210),
						new LevelData.PropData("/Props/wall.png", 1, 382, 210),
						new LevelData.PropData("/Props/wall.png", 1, 416, 210),
						new LevelData.PropData("/Props/wall.png", 1, 450, 210),
						new LevelData.PropData("/Props/wall.png", 1, 484, 210),
						new LevelData.PropData("/Props/wall.png", 1, 518, 210)
					)
					.withDoor(300, 210),
			new LevelData("/Maps/level1-1.map", "/Tilesets/sunny_tileset.png", "/Backgrounds/lvl2_bg.png",
					30, 250, "/Sprites/NPC/owl2.png", 4, 2800, 250, new String[] {"Hello! I'm Duowlingo!"})
					.withEnemies(
						new LevelData.EnemyData(EnemyFactory.ENEMY2, 1200, 150)
					)
					.withNpcPortal(),
			new LevelData("/Maps/level1-2.map", "/Tilesets/sunny_tileset.png", "/Backgrounds/grassbg1.png",
					50, 190, "/Sprites/NPC/npc_rabbit.png", 4, 100, 190, new String[] {"Chadak Baka will not see you if you doesn't beat all enemies"})
					.withEnemies(
						new LevelData.EnemyData(EnemyFactory.ENEMY1, 200, 90)
						/*new LevelData.EnemyData(EnemyFactory.ENEMY1, 380, 90),
						new LevelData.EnemyData(EnemyFactory.ENEMY1, 450, 90),
						new LevelData.EnemyData(EnemyFactory.ENEMY2, 170, 90),
						new LevelData.EnemyData(EnemyFactory.ENEMY2, 250, 90),
						new LevelData.EnemyData(EnemyFactory.ENEMY2, 400, 90),
						new LevelData.EnemyData(EnemyFactory.ENEMY3, 220, 50),
						new LevelData.EnemyData(EnemyFactory.ENEMY3, 340, 30),
						new LevelData.EnemyData(EnemyFactory.ENEMY3, 360, 40)*/
					)
					.withNpcPortalRequiresAllEnemiesDead(),
			new LevelData("/Maps/level1-3.map", "/Tilesets/sunny_tileset.png", "/Backgrounds/grassbg1.png",
					60, 190, "/Sprites/NPC/npc_elephant.png", 4, 170, 220, new String[] {"H-hi... I'm Tylieu Hoost"})
					.withLever(128, 192, "Question 1?", true)
					.withLever(320, 192, "Question 2?", false)
					.withLever(160, 48, "Question 3?", true)
					.withNpcPortalRequiresAllLeversOn(),
			new LevelData("/Maps/level1-5.map", "/Tilesets/sunny_tileset.png", "/Backgrounds/grassbg1.png",
					50, 190, "/Sprites/NPC/owl2.png", 4, 100, 190, new String[] {"It's Giai Tich time!"})
					.withNpcPortal(),
			new LevelData("/Maps/level1-4.map", "/Tilesets/sunny_tileset.png", "/Backgrounds/grassbg1.png",
					50, 90)
					.withEnemies(
						new LevelData.EnemyData(EnemyFactory.BOSS, 300, 90)
					)
			
		};
		for (LevelData d : levels){
			gameStates.add(new LevelState(this, d));
		}
	}

	public void nextLevel() {
	if (currentState < NUM_LEVELS) {
		setState(currentState + 1);
	} else {
		setState(MENUSTATE); // finished the game
	}
}

	public void setState(int state) {
		currentState = state;
		gameStates.get(currentState).init();
	}

	public int getAliveEnemyCount() {
		if (currentState < LEVEL1STATE || !(gameStates.get(currentState) instanceof LevelState)) {
			return 0;
		}
		return ((LevelState) gameStates.get(currentState)).getAliveEnemyCount();
	}

	public void update() {
		gameStates.get(currentState).update();
	}

	public void draw(java.awt.Graphics2D g) {
		gameStates.get(currentState).draw(g);
	}

	public void keyPressed(int k) {
		gameStates.get(currentState).keyPressed(k);
	}

	public void keyReleased(int k) {
		gameStates.get(currentState).keyReleased(k);
	}

}