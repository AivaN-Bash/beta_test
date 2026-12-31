package entity;

import java.awt.Rectangle;
import java.util.Random;
import world.GameMap;
import world.Waypoint;

/**
 * Living overworld NPC / visible regional encounter with silky sub-pixel momentum-eased strolling.
 * Features:
 *  - Floating-point sub-pixel movement (fx, fy) with smooth ease-in acceleration & ease-out braking (ZERO choppy 1px/2px jitter!)
 *  - Natural multi-tile stroll paths (1..3 connected safe tiles) with forward-momentum bias instead of robotic 1-tile stop-and-go
 *  - Distance-locked 8-frame gait cadence (walkPhase += moved / 6.8f -> ZERO ice-skating when slowing down!)
 *  - Organic idle micro-life: subtle environmental glances & polite proximity turn when Bram walks nearby
 *  - Strict safety: never blocks doorways, waypoints, save pedestals, clues, solids, other NPCs, or Bram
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
    public final float animSeed;
    public boolean facingLeft = false;
    public float walkAnimTime = 0f;

    private final float maxSpeed;
    private float currentSpeed = 0f;
    private int targetX, targetY;
    private int lastDirCol = 0, lastDirRow = 0;
    private int stepsRemaining = 0;
    private float pauseTimer;
    private float lookTimer;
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
        setPosition(col * tileSize, row * tileSize);
        this.targetX = this.worldX;
        this.targetY = this.worldY;
        this.femaleVoice = femaleVoice;
        this.triggersCombat = triggersCombat;
        this.combatEnemyId = combatEnemyId;
        this.direction = Direction.DOWN;
        this.wanderRadius = defaultWanderRadius(id, triggersCombat);
        this.rng = new Random(id.hashCode() * 31L + col * 17L + row * 13L);
        this.animSeed = rng.nextFloat() * 5.0f;
        // Exact 60.0 px/s cruise (= 1.000 px/frame at 60 FPS -> ZERO 3:2 integer-pixel judder!)
        this.maxSpeed = 60.0f;
        this.pauseTimer = 1.0f + rng.nextFloat() * 2.4f;
        this.lookTimer = 1.4f + rng.nextFloat() * 2.2f;
    }

    private static int defaultWanderRadius(String id, boolean triggersCombat) {
        // Stationary narrative anchors (bar counter, clinic cot, collapsed courier, 4 main boss choke points)
        if ("tavern_barkeep".equals(id) || "clinic_patient".equals(id) || "courier_npc".equals(id)
            || "hana_keep".equals(id) || "soren_warroom".equals(id) || "soren_final".equals(id)
            || "voss_npc".equals(id) || "marta_npc".equals(id) || "dain_npc".equals(id)) {
            return 0;
        }
        return triggersCombat ? 1 : 2;
    }

    public void haltForDialogue(int px, int py) {
        this.moving = false;
        this.currentSpeed = 0f;
        this.stepsRemaining = 0;
        this.targetX = this.worldX;
        this.targetY = this.worldY;
        this.talkBounce = 1.0f;
        faceToward(px, py);
    }

    public void faceToward(int px, int py) {
        int dx = px - this.worldX;
        int dy = py - this.worldY;
        if (Math.abs(dx) >= Math.abs(dy)) {
            this.direction = (dx < 0) ? Direction.LEFT : Direction.RIGHT;
            this.facingLeft = (dx < 0);
        } else {
            this.direction = (dy < 0) ? Direction.UP : Direction.DOWN;
        }
    }

    public void updateWander(float dt, GameMap map, Player player, int tileSize) {
        if (removed || map == null) {
            moving = false;
            currentSpeed = 0f;
            return;
        }
        float clampedDt = Math.min(0.05f, Math.max(0f, dt));
        // Continuous 60 FPS kinematic blending (turn-flip, idle<->walk blend, greeting bounce!)
        float targetFacing = facingLeft ? -1f : 1f;
        if (facingScaleX < targetFacing) facingScaleX = Math.min(targetFacing, facingScaleX + 22.0f * clampedDt);
        else if (facingScaleX > targetFacing) facingScaleX = Math.max(targetFacing, facingScaleX - 22.0f * clampedDt);
        float targetBlend = moving ? Math.min(1f, currentSpeed / Math.max(1f, maxSpeed)) : 0f;
        if (moveBlend < targetBlend) moveBlend = Math.min(targetBlend, moveBlend + 6.5f * clampedDt);
        else if (moveBlend > targetBlend) moveBlend = Math.max(targetBlend, moveBlend - 6.0f * clampedDt);
        if (talkBounce > 0f) talkBounce = Math.max(0f, talkBounce - 3.6f * clampedDt);

        // Stationary narrative anchors still gently turn to acknowledge Bram nearby!
        if (wanderRadius <= 0) {
            moving = false;
            currentSpeed = 0f;
            if (!triggersCombat && player != null && !"clinic_patient".equals(id) && !"courier_npc".equals(id)) {
                double dist = Math.hypot(player.worldX - worldX, player.worldY - worldY);
                if (dist < tileSize * 1.85) faceToward(player.worldX, player.worldY);
            }
            return;
        }

        if (moving) {
            // Politely yield & slow down if Bram steps right in front of our destination
            if (player != null) {
                Rectangle destBox = new Rectangle(targetX + solidArea.x - 4, targetY + solidArea.y - 4,
                    solidArea.width + 8, solidArea.height + 8);
                Rectangle pBox = new Rectangle(player.worldX + player.solidArea.x, player.worldY + player.solidArea.y,
                    player.solidArea.width, player.solidArea.height);
                if (destBox.intersects(pBox)) {
                    moving = false;
                    currentSpeed = 0f;
                    stepsRemaining = 0;
                    targetX = worldX;
                    targetY = worldY;
                    if (!triggersCombat) faceToward(player.worldX, player.worldY);
                    pauseTimer = 1.6f + rng.nextFloat() * 1.4f;
                    return;
                }
            }

            float dx = targetX - fx;
            float dy = targetY - fy;
            float dist = (float) Math.hypot(dx, dy);

            // Smooth ease-in acceleration & ease-out braking (only brake on final tile of a multi-tile stroll!)
            float desiredSpeed = maxSpeed;
            if (stepsRemaining <= 1 && dist < 14f) {
                desiredSpeed = Math.max(15f, maxSpeed * (dist / 14f));
            }
            if (currentSpeed < desiredSpeed) {
                currentSpeed = Math.min(desiredSpeed, currentSpeed + 220f * clampedDt);
            } else {
                currentSpeed = Math.max(desiredSpeed, currentSpeed - 240f * clampedDt);
            }

            float step = currentSpeed * clampedDt;
            if (dist <= step + 0.35f) {
                fx = targetX;
                fy = targetY;
                worldX = targetX;
                worldY = targetY;
                walkPhase += dist / 10.5f;
                walkRad += dist * 0.135f;
                walkAnimTime += clampedDt;
                stepsRemaining--;

                // Seamlessly chain next stroll tile without halting if stepsRemaining > 0!
                if (stepsRemaining > 0 && pickNextTile(map, player, tileSize, true)) {
                    return;
                }
                moving = false;
                currentSpeed = 0f;
                stepsRemaining = 0;
                pauseTimer = (triggersCombat ? 2.4f : 2.8f) + rng.nextFloat() * 3.0f;
                lookTimer = 1.2f + rng.nextFloat() * 1.6f;
            } else {
                float nx = dx / dist;
                float ny = dy / dist;
                fx += nx * step;
                fy += ny * step;
                worldX = Math.round(fx);
                worldY = Math.round(fy);
                walkPhase += step / 10.5f; // Relaxed human gait cadence locked to ground distance!
                walkRad += step * 0.135f;
                walkAnimTime += clampedDt;
            }
            return;
        }

        // Paused idle life: subtle proximity acknowledgement + occasional relaxed glance around!
        if (!triggersCombat && player != null) {
            double distToPlayer = Math.hypot(player.worldX - worldX, player.worldY - worldY);
            if (distToPlayer < tileSize * 1.65) {
                faceToward(player.worldX, player.worldY);
                pauseTimer = Math.max(pauseTimer, 0.55f); // stay attentive while Bram stands beside them
                return;
            }
        }

        lookTimer -= clampedDt;
        if (lookTimer <= 0f) {
            lookTimer = 1.6f + rng.nextFloat() * 2.4f;
            int g = rng.nextInt(4);
            if (g == 0) { this.direction = Direction.LEFT; this.facingLeft = true; }
            else if (g == 1) { this.direction = Direction.RIGHT; this.facingLeft = false; }
            else { this.direction = Direction.DOWN; }
        }

        pauseTimer -= clampedDt;
        if (pauseTimer > 0f) return;

        stepsRemaining = triggersCombat ? (1 + rng.nextInt(2)) : (1 + rng.nextInt(3));
        if (!pickNextTile(map, player, tileSize, false)) {
            stepsRemaining = 0;
            pauseTimer = 1.8f + rng.nextFloat() * 1.8f;
        }
    }

    private boolean pickNextTile(GameMap map, Player player, int tileSize, boolean preferForward) {
        int curCol = Math.round(fx / tileSize);
        int curRow = Math.round(fy / tileSize);
        int[][] candidates = { {1, 0}, {-1, 0}, {0, 1}, {0, -1} };
        // Sort candidates gently: prefer continuing forward on multi-tile strolls, avoid instant U-turns!
        int bestIdx = -1;
        int bestScore = Integer.MIN_VALUE;
        for (int i = 0; i < 4; i++) {
            int dc = candidates[i][0], dr = candidates[i][1];
            int nc = curCol + dc, nr = curRow + dr;
            if (Math.abs(nc - homeCol) + Math.abs(nr - homeRow) > wanderRadius) continue;
            if (!canStepTo(nc, nr, map, player, tileSize)) continue;

            int score = rng.nextInt(24);
            if (preferForward && dc == lastDirCol && dr == lastDirRow) score += 52;
            if (dc == -lastDirCol && dr == -lastDirRow) score -= 34; // avoid robotic ping-pong!
            // Prefer scenic horizontal strolling lanes so real hand-drawn side-profile walk cycles shine!
            if (dc != 0) score += 34;
            if (score > bestScore) {
                bestScore = score;
                bestIdx = i;
            }
        }
        if (bestIdx < 0) return false;
        int dc = candidates[bestIdx][0], dr = candidates[bestIdx][1];
        targetX = (curCol + dc) * tileSize;
        targetY = (curRow + dr) * tileSize;
        lastDirCol = dc;
        lastDirRow = dr;
        if (dc < 0) { direction = Direction.LEFT; facingLeft = true; }
        else if (dc > 0) { direction = Direction.RIGHT; facingLeft = false; }
        else if (dr < 0) direction = Direction.UP;
        else direction = Direction.DOWN;
        moving = true;
        return true;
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
            Rectangle pBox = new Rectangle(player.worldX + player.solidArea.x - 8, player.worldY + player.solidArea.y - 8,
                player.solidArea.width + 16, player.solidArea.height + 16);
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
