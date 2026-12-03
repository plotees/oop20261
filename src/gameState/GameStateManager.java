package gameState;

import java.util.ArrayList;
import entity.EnemyFactory;

public class GameStateManager {

	private ArrayList<GameState> gameStates;
	private int currentState;

	public static final int MENUSTATE = 0;
	public static final int LEVEL1STATE = 1;
	public static final int NUM_LEVELS = 6;

	public GameStateManager() {
		gameStates = new ArrayList<GameState>();
		currentState = MENUSTATE;
		
		gameStates.add(new MenuState(this));

		LevelData[] levels = {
			new LevelData("/Maps/level1-1.map", "/Tilesets/sunny_tileset.gif", "/Backgrounds/grassbg1.png",
					1600, 50) //50, 240
					.withProps(
						new LevelData.PropData("/Props/hust_gate.png", 1, 2800, 288)
					)
					.withEnemies(
						new LevelData.EnemyData(EnemyFactory.ENEMY2, 1184, 192)
					)
					.withDoor(2800, 272),
			new LevelData("/Maps/level1-2.map", "/Tilesets/sunny_tileset.gif", "/Backgrounds/grassbg1.png",
					50, 190, "/Sprites/NPC/owl2.png", 4, 100, 190, new String[] {"Khong lam het bai thi dung co gap toi!"})
					.withEnemies(
						new LevelData.EnemyData(EnemyFactory.ENEMY1, 200, 90),
						new LevelData.EnemyData(EnemyFactory.ENEMY1, 380, 90),
						new LevelData.EnemyData(EnemyFactory.ENEMY1, 450, 90),
						new LevelData.EnemyData(EnemyFactory.ENEMY2, 170, 90),
						new LevelData.EnemyData(EnemyFactory.ENEMY2, 250, 90),
						new LevelData.EnemyData(EnemyFactory.ENEMY2, 400, 90),
						new LevelData.EnemyData(EnemyFactory.ENEMY3, 220, 50),
						new LevelData.EnemyData(EnemyFactory.ENEMY3, 340, 30),
						new LevelData.EnemyData(EnemyFactory.ENEMY3, 360, 40),
						new LevelData.EnemyData(EnemyFactory.ENEMY3, 400, 20),
						new LevelData.EnemyData(EnemyFactory.ENEMY3, 500, 50)
					)
					.withNpcPortalRequiresAllEnemiesDead(),
			new LevelData("/Maps/level1-3.map", "/Tilesets/sunny_tileset.gif", "/Backgrounds/grassbg1.png",
					60, 190, "/Sprites/NPC/npc_rabbit.png", 4, 170, 190, new String[] {"H-hi... I'm Tylieu Hoost"})
					.withNpcPortal(),
			new LevelData("/Maps/level1-4.map", "/Tilesets/sunny_tileset.gif", "/Backgrounds/grassbg1.png",
					50, 190, "/Sprites/NPC/npc_elephant.png", 4, 100, 190, new String[] {"Sup vro they call me Chadar Bakuar"})
			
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
