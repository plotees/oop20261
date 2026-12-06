package gameState;

public class LevelData {
	//init fields
    public String map, tileset, background, soundtrack;
	public int playerX, playerY;
	public String npcSprite;
	public int npcFrames, npcX, npcY;
	public String[] npcDialogue;
	public PropData[] props = new PropData[0];
	public boolean hasDoor;
	public int doorX, doorY;
	public boolean npcLeadsToNextLevel;
	public boolean npcRequiresAllEnemiesDead;
	public boolean npcRequiresAllLeversOn;
	public String itemSprite, itemName;
	public int itemX, itemY;
	public boolean npcGivesItem;
	public boolean npcRequiresItem;
	public String[] completionDialogue;
	public boolean returnsToMenu;

	public LevelData(String map, String tileset, String background,
			int playerX, int playerY,
			String npcSprite, int npcFrames, int npcX, int npcY, String[] npcDialogue) {
		this.map = map;
		this.tileset = tileset;
		this.background = background;
		this.playerX = playerX;
		this.playerY = playerY;
		this.npcSprite = npcSprite;
		this.npcFrames = npcFrames;
		this.npcX = npcX;
		this.npcY = npcY;
		this.npcDialogue = npcDialogue;
    }
	//no npc leveldata
	public LevelData(String map, String tileset, String background,
            int playerX, int playerY) {
        this(map, tileset, background, playerX, playerY, null, 0, 0, 0, null);
    }
	public boolean hasNpc() {
        return npcSprite != null;
    }

	//props
	public static class PropData {
		public String sprite;
		public int frames, x, y;

		public PropData(String sprite, int frames, int x, int y) {
			this.sprite = sprite;
			this.frames = frames;
			this.x = x;
			this.y = y;
		}
	}
	public LevelData withProps(PropData... props) {
		this.props = props;
		return this;
	}

	public LevelData addSound(String soundtrack) {
		this.soundtrack = soundtrack;
		return this;
	}

	public NpcData[] extraNpcs = new NpcData[0];

	public static class NpcData {
		public String sprite;
		public int frames, x, y;
		public String[] dialogue;

		public NpcData(String sprite, int frames, int x, int y, String[] dialogue) {
			this.sprite = sprite;
			this.frames = frames;
			this.x = x;
			this.y = y;
			this.dialogue = dialogue;
		}
	}

	public LevelData withNpc(String sprite, int frames, int x, int y, String... dialogue) {
		NpcData[] n = java.util.Arrays.copyOf(extraNpcs, extraNpcs.length + 1);
		n[extraNpcs.length] = new NpcData(sprite, frames, x, y, dialogue);
		extraNpcs = n;
		return this;
	}

	//next level
	public LevelData withDoor(int x, int y) {
		this.hasDoor = true;
		this.doorX = x;
		this.doorY = y;
		return this;
	}
	public LevelData withNpcPortal() {
		this.npcLeadsToNextLevel = true;
		return this;
	}
	public LevelData withNpcPortalRequiresAllEnemiesDead() {
		this.npcLeadsToNextLevel = true;
		this.npcRequiresAllEnemiesDead = true;
		return this;
	}
	public LevelData withNpcPortalRequiresAllLeversOn() {
		this.npcLeadsToNextLevel = true;
		this.npcRequiresAllLeversOn = true;
		return this;
	}
	public LevelData withItem(String sprite, String name, int x, int y) {
		this.itemSprite = sprite;
		this.itemName = name;
		this.itemX = x;
		this.itemY = y;
		this.npcLeadsToNextLevel = true;
		this.npcRequiresItem = true;
		return this;
	}
	public LevelData withNpcReward(String sprite, String name) {
		this.itemSprite = sprite;
		this.itemName = name;
		this.npcGivesItem = true;
		return this;
	}
	public LevelData withCompletionDialogue(String... lines) {
		this.completionDialogue = lines;
		return this;
	}
	public LevelData withReturnToMenu() {
		this.returnsToMenu = true;
		return this;
	}

	//lever
	public LeverData[] levers = new LeverData[0];

	public static class LeverData {
		public int x, y;
		public String question;
		public boolean answer;
		public String sprite;

		public LeverData(int x, int y, String question, boolean answer, String sprite) {
			this.x = x;
			this.y = y;
			this.question = question;
			this.answer = answer;
			this.sprite = sprite;
		}
	}
	public LevelData withLever(int x, int y, String question, boolean answer, String sprite) {
		LeverData[] n = java.util.Arrays.copyOf(levers, levers.length + 1);
		n[levers.length] = new LeverData(x, y, question, answer, sprite);
		levers = n;
		return this;
	}


	//enemies
	public EnemyData[] enemies = new EnemyData[0];

	public static class EnemyData {
		public int type, x, y;

		public EnemyData(int type, int x, int y) {
			this.type = type;
			this.x = x;
			this.y = y;
		}
	}

	public LevelData withEnemies(EnemyData... enemies) {
		this.enemies = enemies;
		return this;
	}
}
