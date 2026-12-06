package gameState;

import java.util.ArrayList;
import entity.EnemyFactory;

public class GameStateManager {

	private ArrayList<GameState> gameStates;
	private int currentState;

	public static final int MENUSTATE = 0;
	public static final int LEVEL1STATE = 1;
	public static final int NUM_LEVELS = 10;

	public GameStateManager() {
		gameStates = new ArrayList<GameState>();
		currentState = MENUSTATE;
		
		MenuState menuState = new MenuState(this);
		gameStates.add(menuState);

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
					30, 250, "/Sprites/NPC/owl2.png", 4, 100, 250, new String[] {"Chào cậu!", "Cậu mới vào trường đúng không?", "Nghe nói ở cuối map sẽ có thứ cậu cần...", "Lấy rồi mang lại cho tớ nhé!"})
					.withItem("/Props/book1.png", "Giải tích 1", 2700, 288)
					.withCompletionDialogue("Giỏi quá! Cậu tìm được rồi", "Đến màn tiếp theo thôi!")
					.addSound("/Music/backround_music_normal.wav"),
					//.withNpcPortal(),
			new LevelData("/Maps/level1-2.map", "/Tilesets/sunny_tileset.png", "/Backgrounds/lvl3_bg.png",
					50, 190, "/Sprites/NPC/npc_rabbit.png", 4, 100, 190, new String[] {"Ngoài kia nhiều quái quá!", "Cậu có thể xử lý chúng không?", "Tớ sẽ trả công cho cậu..."})
					.withEnemies(
						new LevelData.EnemyData(EnemyFactory.ENEMY1, 320, 240),
						new LevelData.EnemyData(EnemyFactory.ENEMY1, 448, 240),
						new LevelData.EnemyData(EnemyFactory.ENEMY1, 592, 240),
						new LevelData.EnemyData(EnemyFactory.ENEMY2, 336, 140),
						new LevelData.EnemyData(EnemyFactory.ENEMY2, 464, 190),
						new LevelData.EnemyData(EnemyFactory.ENEMY2, 592, 140),
						new LevelData.EnemyData(EnemyFactory.ENEMY3, 330, 90),
						new LevelData.EnemyData(EnemyFactory.ENEMY3, 450, 90),
						new LevelData.EnemyData(EnemyFactory.ENEMY3, 588, 90)
					)
					.withNpcPortalRequiresAllEnemiesDead()
					.withNpcReward("/Props/book2.png", "Giải tích 2")
					.withCompletionDialogue("Cậu bá khí vậy!!", "Cho cậu nè")
					.addSound("/Music/backround_music_normal.wav"),
					//.withNpcPortal(),
			new LevelData("/Maps/level1-3.map", "/Tilesets/sunny_tileset.png", "/Backgrounds/lvl4_bgg.png",
					60, 190, "/Sprites/NPC/npc_elephant.png", 4, 170, 220, new String[] {"Web đăng kí tín lại bị sập rồi", "Không biết giải quyết như nào đây...", "Cậu làm được không?"})
					.withLever(136, 192, "Question 1?", true, "/Props/question1.png")
					.withLever(328, 192, "Question 2?", false, "/Props/question2.png")
					.withLever(168, 48, "Question 3?", true, "/Props/question3.png")
					.withNpcPortalRequiresAllLeversOn()
					.withNpcReward("/Props/book3.png", "Giải tích 3")
					.withCompletionDialogue("Ấu mài gót!", "Ôi không hết lớp đại cương rồi :(", "Thôi thì tớ cũng cảm ơn, tớ nghĩ cậu sẽ cần thứ này")
					.addSound("/Music/backround_music_lowhealth.wav"),
					//.withNpcPortal(),
			new LevelData("/Maps/level1-0.map", "/Tilesets/sunny_tileset.png", "/Backgrounds/lvl4_bgg.png",
					50, 190, "/Sprites/NPC/npc_mr_turtle.png", 4, 100, 190, new String[] {"Chào em, thầy là thầy rùa", "Thầy đã theo dõi hành trình của em", "Em đã đủ khả năng trở thành một Bá Khí Bách Khoa", "Em chỉ còn một nhiệm vụ...", "Bước qua cánh cửa đó nếu em sẵn sàng"})
					.withProps(
						new LevelData.PropData("/Props/door.png", 1, 300, 210)
					)
					.withDoor(300, 210),
			new LevelData("/Maps/level1-4.map", "/Tilesets/sunny_tileset.png", "/Backgrounds/lvl5_bg.png",
					50, 90)
					.withEnemies(
						new LevelData.EnemyData(EnemyFactory.BOSS, 300, 90)
					)
					.addSound("/Music/boss_fight_music.wav"),
			new LevelData("/Maps/level1-0.map", "/Tilesets/sunny_tileset.png", "/Backgrounds/menubg.png",
					50, 90, "/Sprites/NPC/npc_mr_turtle_clapping.png", 4, 300, 160, new String[] {"Chúc mừng em", "Thầy đã luôn tin tường vào em", "Em đã trở thành một Bá Khí Bách Khoa","Để chuẩn bị cho hành trình tiếp theo...", "Em sẽ cần thứ này"})		
					.withNpc("/Sprites/NPC/npc_elephant_clapping.png", 4, 50, 160, "Cậu bá khí quá!!!!", "Chúc mừng!!")
					.withNpc("/Sprites/NPC/npc_owl_clapping.png", 4, 150, 160, "Cậu muốn 1 chai sting hay lốc xoáy đây")
					.withNpc("/Sprites/NPC/npc_rabbit_clapping.png", 4, 250, 160, "Đã bảo cắn nửa đề thôi mà", "Bá khí như này ai chịu được")
					.withNpcReward("/Props/prize.png", "Lăn nách")
					.withNpcPortal()
					.withReturnToMenu()
					.addSound("/Music/background_music_happy.wav")
		};
		for (LevelData d : levels){
			gameStates.add(new LevelState(this, d));
		}
		menuState.init();
	}

	public void nextLevel() {
	if (currentState < NUM_LEVELS) {
		setState(currentState + 1);
	} else {
		setState(MENUSTATE); // finished the game
	}
}

	public void setState(int state) {
		GameState previousState = gameStates.get(currentState);
		if (previousState instanceof LevelState) {
			((LevelState) previousState).stopSoundtrack();
		} else if (previousState instanceof MenuState) {
			((MenuState) previousState).stopMusic();
		}
		currentState = state;
		GameState nextState = gameStates.get(currentState);
		nextState.init();
		if (nextState instanceof LevelState) {
			((LevelState) nextState).startSoundtrack();
		}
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