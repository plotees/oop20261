package gameState;

public class LevelData {
    public String map, tileset, background;
	public int playerX, playerY;
	public String npcSprite;
	public int npcFrames, npcX, npcY;
	public String[] npcDialogue;
	public PropData[] props = new PropData[0];
	public boolean hasDoor;
	public int doorX, doorY;
	public boolean npcLeadsToNextLevel;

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
}
