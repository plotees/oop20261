package gameState;

public class LevelData {
    public String map, tileset, background;
	public int playerX, playerY;
	public String npcSprite;
	public int npcFrames, npcX, npcY;
	public String[] npcDialogue;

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
}
