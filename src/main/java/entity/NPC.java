package entity;

public final class NPC extends Entity {
    public final String id;
    public final String name;
    public final String roleTag;
    public final String spriteKey; // "peasant", "tavern_a", "tavern_b", "knight", "rogue", "wizzard", "orc_rogue", "skel_warrior"
    public final boolean femaleVoice;
    public final boolean triggersCombat;
    public final String combatEnemyId;
    public boolean removed = false;

    public NPC(String id, String name, String roleTag, String spriteKey,
               int col, int row, int tileSize, boolean femaleVoice,
               boolean triggersCombat, String combatEnemyId) {
        this.id = id;
        this.name = name;
        this.roleTag = roleTag;
        this.spriteKey = spriteKey;
        this.worldX = col * tileSize;
        this.worldY = row * tileSize;
        this.femaleVoice = femaleVoice;
        this.triggersCombat = triggersCombat;
        this.combatEnemyId = combatEnemyId;
        this.direction = Direction.DOWN;
    }
}
