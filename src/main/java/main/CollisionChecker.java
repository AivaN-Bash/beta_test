package main;

import entity.Entity;
import entity.NPC;
import java.awt.Rectangle;
import world.GameMap;

/**
 * Checks tile collision, solid physical WorldProp bounding boxes (houses, trees, braziers,
 * crates, tables, benches, rocks, bollards), and solid NPC hitboxes so Bram never clips through objects.
 */
public final class CollisionChecker {
    private final int tileSize;

    public CollisionChecker(int tileSize) {
        this.tileSize = tileSize;
    }

    public void checkTile(Entity e, GameMap map) {
        Rectangle nextBox = nextSolidRect(e);
        int leftCol   = Math.floorDiv(nextBox.x, tileSize);
        int rightCol  = Math.floorDiv(nextBox.x + nextBox.width - 1, tileSize);
        int topRow    = Math.floorDiv(nextBox.y, tileSize);
        int bottomRow = Math.floorDiv(nextBox.y + nextBox.height - 1, tileSize);

        for (int c = leftCol; c <= rightCol; c++) {
            for (int r = topRow; r <= bottomRow; r++) {
                if (map.isSolid(c, r)) {
                    e.collisionOn = true;
                    return;
                }
            }
        }
        // Check ALL physical world objects (houses, trees, braziers, crates, fences, tables, winches!)
        if (map.intersectsSolidProp(nextBox)) {
            e.collisionOn = true;
        }
    }

    public NPC checkNpc(Entity e, GameMap map) {
        Rectangle nextBox = nextSolidRect(e);
        for (NPC npc : map.npcs) {
            if (npc.removed) continue;
            Rectangle npcBox = new Rectangle(
                npc.worldX + npc.solidArea.x,
                npc.worldY + npc.solidArea.y,
                npc.solidArea.width,
                npc.solidArea.height
            );
            if (nextBox.intersects(npcBox)) {
                e.collisionOn = true;
                return npc;
            }
        }
        return null;
    }

    private Rectangle nextSolidRect(Entity e) {
        Rectangle r = new Rectangle(
            e.worldX + e.solidArea.x,
            e.worldY + e.solidArea.y,
            e.solidArea.width,
            e.solidArea.height
        );
        switch (e.direction) {
            case UP -> r.y -= e.speed;
            case DOWN -> r.y += e.speed;
            case LEFT -> r.x -= e.speed;
            case RIGHT -> r.x += e.speed;
            default -> {}
        }
        return r;
    }

    /** Checks if an entity can cleanly occupy candidate (testX, testY) without hitting tiles, props, or NPCs. */
    public boolean canOccupy(Entity e, int testX, int testY, GameMap map) {
        Rectangle box = new Rectangle(
            testX + e.solidArea.x,
            testY + e.solidArea.y,
            e.solidArea.width,
            e.solidArea.height
        );
        int leftCol   = Math.floorDiv(box.x, tileSize);
        int rightCol  = Math.floorDiv(box.x + box.width - 1, tileSize);
        int topRow    = Math.floorDiv(box.y, tileSize);
        int bottomRow = Math.floorDiv(box.y + box.height - 1, tileSize);
        for (int c = leftCol; c <= rightCol; c++) {
            for (int r = topRow; r <= bottomRow; r++) {
                if (map.isSolid(c, r)) return false;
            }
        }
        if (map.intersectsSolidProp(box)) return false;
        for (NPC npc : map.npcs) {
            if (npc.removed || npc == e) continue;
            Rectangle npcBox = new Rectangle(
                npc.worldX + npc.solidArea.x,
                npc.worldY + npc.solidArea.y,
                npc.solidArea.width,
                npc.solidArea.height
            );
            if (box.intersects(npcBox)) return false;
        }
        return true;
    }

    public NPC findFacingOrNearbyNpc(Entity player, GameMap map) {
        int px = player.worldX + tileSize / 2;
        int py = player.worldY + tileSize / 2;
        int fdx = 0, fdy = 0;
        switch (player.direction) {
            case UP -> fdy = -1;
            case DOWN -> fdy = 1;
            case LEFT -> fdx = -1;
            case RIGHT -> fdx = 1;
            default -> {}
        }
        NPC best = null;
        double bestDist = Double.MAX_VALUE;
        for (NPC npc : map.npcs) {
            if (npc.removed) continue;
            int nx = npc.worldX + tileSize / 2;
            int ny = npc.worldY + tileSize / 2;
            double dx = nx - px;
            double dy = ny - py;
            double d = Math.hypot(dx, dy);
            boolean inFront = (fdx * dx + fdy * dy) > tileSize * 0.4 && Math.abs(fdx * dy - fdy * dx) < tileSize * 0.9;
            double maxReach = inFront ? tileSize * 2.35 : tileSize * 1.55;
            if (d < maxReach && d < bestDist) {
                bestDist = d;
                best = npc;
            }
        }
        return best;
    }
}
