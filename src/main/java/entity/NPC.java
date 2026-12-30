package entity;

import java.awt.Rectangle;
import java.util.Random;
import world.GameMap;
import world.Waypoint;

/**
 * Living overworld NPC / visible regional encounter with autonomous strolling & patrolling.
 * Story anchors (bar counter, infirmary, bosses) stay anchored; townspeople stroll naturally
 * within their work zone and regional foes patrol 1-tile choke points without ever blocking doorways or Bram.
 */
public final class NPC extends Entity {
    public final String id;
    public final String name;
    public final String roleTag;
    public final String spriteKey;
    public final boolean femaleVoice;
    public final boolean triggersCombat;
    public final String combatEnemyId;
    public boolean removed = false;

    public final int homeCol;
    public final int homeRow;
    public final int wanderRadius;
    public boolean moving = false;
    public float walkAnimTime = 0f;
    private int targetX, targetY;
    private float pauseTimer;
    private final Random rng;

    public NPC(String id, String name, String roleTag, String spriteKey,
               int col, int row, int tileSize, boolean femaleVoice,
               boolean triggersCombat, String combatEnemyId) {
        this.id = id;
        this.name = name;
        this.roleTag = roleTag;
        this.spriteKey = spriteKey;
        this.homeCol = col;
        this.homeRow = row;
        this.worldX = col * tileSize;
        this.worldY = row * tileSize;
        this.targetX = this.worldX;
        this.targetY = this.worldY;
        this.femaleVoice = femaleVoice;
        this.triggersCombat = triggersCombat;
        this.combatEnemyId = combatEnemyId;
        this.direction = Direction.DOWN;
        this.wanderRadius = defaultWanderRadius(id, triggersCombat);
        this.rng = new Random(id.hashCode() * 31L + col * 17L + row * 13L);
        this.pauseTimer = 1.2f + rng.nextFloat() * 2.6f;
    }

    private static int defaultWanderRadius(String id, boolean triggersCombat) {
        // Stationary narrative anchors (behind bars, clinic cot, collapsed courier, 4 main boss choke points)
        if ("tavern_barkeep".equals(id) || "clinic_patient".equals(id) || "courier_npc".equals(id)
            || "hana_keep".equals(id) || "soren_warroom".equals(id) || "soren_final".equals(id)
            || "voss_npc".equals(id) || "marta_npc".equals(id) || "dain_npc".equals(id)) {
            return 0;
        }
        return triggersCombat ? 1 : 2;
    }

    public void faceToward(int px, int py) {
        int dx = px - this.worldX;
        int dy = py - this.worldY;
        if (Math.abs(dx) >= Math.abs(dy)) {
            this.direction = (dx < 0) ? Direction.LEFT : Direction.RIGHT;
        } else {
            this.direction = (dy < 0) ? Direction.UP : Direction.DOWN;
        }
    }

    public void updateWander(float dt, GameMap map, Player player, int tileSize) {
        if (removed || wanderRadius <= 0 || map == null) {
            moving = false;
            return;
        }
        if (moving) {
            // Abort step cleanly if Bram steps into our destination so NPC never overlaps/pushes Bram
            if (player != null) {
                Rectangle destBox = new Rectangle(targetX + solidArea.x, targetY + solidArea.y, solidArea.width, solidArea.height);
                Rectangle pBox = new Rectangle(player.worldX + player.solidArea.x, player.worldY + player.solidArea.y,
                    player.solidArea.width, player.solidArea.height);
                if (destBox.intersects(pBox)) {
                    moving = false;
                    targetX = worldX;
                    targetY = worldY;
                    pauseTimer = 1.4f + rng.nextFloat() * 1.4f;
                    return;
                }
            }
            float step = Math.max(1f, (triggersCombat ? 48f : 56f) * dt);
            int dx = targetX - worldX;
            int dy = targetY - worldY;
            if (Math.abs(dx) <= step && Math.abs(dy) <= step) {
                worldX = targetX;
                worldY = targetY;
                moving = false;
                pauseTimer = (triggersCombat ? 1.8f : 2.2f) + rng.nextFloat() * 2.6f;
            } else {
                int movePx = Math.max(1, Math.round(step));
                if (dx != 0) worldX += (dx > 0) ? Math.min(movePx, dx) : Math.max(-movePx, dx);
                if (dy != 0) worldY += (dy > 0) ? Math.min(movePx, dy) : Math.max(-movePx, dy);
                walkAnimTime += dt;
            }
            return;
        }

        pauseTimer -= dt;
        if (pauseTimer > 0f) return;

        int curCol = Math.round(worldX / (float) tileSize);
        int curRow = Math.round(worldY / (float) tileSize);
        int[][] dirs = { {1, 0}, {-1, 0}, {0, 1}, {0, -1} };
        int start = rng.nextInt(4);
        for (int i = 0; i < 4; i++) {
            int[] d = dirs[(start + i) % 4];
            int nc = curCol + d[0];
            int nr = curRow + d[1];
            if (Math.abs(nc - homeCol) + Math.abs(nr - homeRow) > wanderRadius) continue;
            if (canStepTo(nc, nr, map, player, tileSize)) {
                targetX = nc * tileSize;
                targetY = nr * tileSize;
                if (d[0] < 0) direction = Direction.LEFT;
                else if (d[0] > 0) direction = Direction.RIGHT;
                else if (d[1] < 0) direction = Direction.UP;
                else direction = Direction.DOWN;
                moving = true;
                return;
            }
        }
        pauseTimer = 1.6f + rng.nextFloat() * 1.8f;
    }

    private boolean canStepTo(int nc, int nr, GameMap map, Player player, int tileSize) {
        if (map.isSolid(nc, nr)) return false;
        Rectangle box = new Rectangle(nc * tileSize + solidArea.x, nr * tileSize + solidArea.y, solidArea.width, solidArea.height);
        if (map.intersectsSolidProp(box)) return false;
        // Never block doorways, stairs/waypoints, save pedestals, or inspectable clues
        for (Waypoint wp : map.waypoints) {
            if (Math.abs(wp.col - nc) <= 1 && Math.abs(wp.row - nr) <= 1) return false;
        }
        for (GameMap.SavePoint sp : map.savePoints) {
            if (sp.col == nc && sp.row == nr) return false;
        }
        for (GameMap.WorldClue cl : map.clues) {
            if (cl.col == nc && cl.row == nr) return false;
        }
        if (player != null) {
            Rectangle pBox = new Rectangle(player.worldX + player.solidArea.x - 6, player.worldY + player.solidArea.y - 6,
                player.solidArea.width + 12, player.solidArea.height + 12);
            if (box.intersects(pBox)) return false;
        }
        for (NPC other : map.npcs) {
            if (other == this || other.removed) continue;
            Rectangle oCur = new Rectangle(other.worldX + other.solidArea.x, other.worldY + other.solidArea.y,
                other.solidArea.width, other.solidArea.height);
            Rectangle oDst = new Rectangle(other.targetX + other.solidArea.x, other.targetY + other.solidArea.y,
                other.solidArea.width, other.solidArea.height);
            if (box.intersects(oCur) || box.intersects(oDst)) return false;
        }
        return true;
    }
}
