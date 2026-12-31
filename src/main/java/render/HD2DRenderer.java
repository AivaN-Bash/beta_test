package render;

import entity.NPC;
import entity.Player;
import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import ui.Theme;
import world.GameMap;
import world.GameMap.PropKind;
import world.GameMap.WorldProp;
import world.MapFactory;
import world.MapId;
import world.Waypoint;

/**
 * Octopath Traveler HD-2D World & Battle Renderer with:
 *  - True Y-Sorted Painter's Algorithm (Bram walks naturally in front of south facades and behind roofs/canopies!)
 *  - Grounded contact shadows & solid architectural boundaries
 *  - Alpine snow, ice edges, Keep masonry, cast-iron coal braziers, Frost-Weir runic pillars & winches
 *  - Dynamic Visual Storytelling Shift: as Bram uses violence (`coldness` 0..1), lighting & warmth
 *    gradually strip down into cold slate-blue without ever lecturing the player.
 */
public final class HD2DRenderer {
    private final SpriteAtlas atlas;
    private final BufferedImage lanternGlow;
    private final BufferedImage coldLanternGlow;
    private final BufferedImage runeFrostGlow;
    private final BufferedImage warmSunGlow;
    private final BufferedImage barracksEmberGlow;
    private final BufferedImage sluiceChasmLeft, sluiceChasmRight, sluiceMist;
    private final BufferedImage tiltShiftTop, tiltShiftBottom;

    private static final class DrawableItem {
        final int sortY;
        final Runnable draw;
        DrawableItem(int sortY, Runnable draw) { this.sortY = sortY; this.draw = draw; }
    }

    public HD2DRenderer(SpriteAtlas atlas) {
        this.atlas = atlas;
        this.lanternGlow     = buildRadialGlow(230, new Color(255, 188, 96, 114), new Color(240, 146, 48, 0));
        this.coldLanternGlow = buildRadialGlow(210, new Color(188, 206, 224, 72), new Color(120, 152, 188, 0));
        this.runeFrostGlow   = buildRadialGlow(220, new Color(102, 186, 255, 108), new Color(64, 132, 224, 0));
        this.warmSunGlow       = buildRadialGlow(420, new Color(255, 224, 166, 56), new Color(255, 200, 120, 0));
        this.barracksEmberGlow = buildRadialGlow(260, new Color(238, 128, 60, 48), new Color(214, 102, 46, 0));
        this.sluiceChasmLeft   = buildLinearGrad(260, 4, true,  new Color(8, 16, 30, 112), new Color(8, 16, 30, 0));
        this.sluiceChasmRight  = buildLinearGrad(260, 4, true,  new Color(8, 16, 30, 0), new Color(8, 16, 30, 112));
        this.sluiceMist        = buildLinearGrad(4, 160, false, new Color(168, 212, 246, 0), new Color(152, 200, 238, 56));
        this.tiltShiftTop      = buildLinearGrad(4, 114, false, new Color(12, 13, 16, 168), new Color(12, 13, 16, 0));
        this.tiltShiftBottom   = buildLinearGrad(4, 128, false, new Color(12, 13, 16, 0), new Color(12, 13, 16, 192));
    }

    private BufferedImage buildLinearGrad(int w, int h, boolean horiz, Color c0, Color c1) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g2 = img.createGraphics();
        g2.setPaint(horiz ? new GradientPaint(0, 0, c0, w, 0, c1) : new GradientPaint(0, 0, c0, 0, h, c1));
        g2.fillRect(0, 0, w, h);
        g2.dispose();
        return img;
    }

    private BufferedImage buildRadialGlow(int size, Color inner, Color outer) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g2 = img.createGraphics();
        RadialGradientPaint rgp = new RadialGradientPaint(
            new Point2D.Float(size / 2f, size / 2f),
            size / 2f,
            new float[]{0f, 1f},
            new Color[]{inner, outer}
        );
        g2.setPaint(rgp);
        g2.fillOval(0, 0, size, size);
        g2.dispose();
        return img;
    }

    public void renderWorld(Graphics2D g2, GameMap map, Player player, ParticleSystem particles,
                            int screenW, int screenH, float timeSec, boolean drawPlayerAndTags) {
        renderWorld(g2, map, player, particles, screenW, screenH, timeSec, drawPlayerAndTags, 0f);
    }

    public void renderWorld(Graphics2D g2, GameMap map, Player player, ParticleSystem particles,
                            int screenW, int screenH, float timeSec, boolean drawPlayerAndTags, float coldness) {
        renderWorld(g2, map, player, particles, screenW, screenH, timeSec, drawPlayerAndTags, coldness, false);
    }

    public void renderWorld(Graphics2D g2, GameMap map, Player player, ParticleSystem particles,
                            int screenW, int screenH, float timeSec, boolean drawPlayerAndTags, float coldness, boolean veyrBarred) {
        int tile = MapFactory.TILE;
        int camX, camY;
        if (drawPlayerAndTags && player != null) {
            camX = Math.round(player.fx) - screenW / 2 + tile / 2;
            camY = Math.round(player.fy) - screenH / 2 + tile / 2;
        } else {
            int centerX = (map.cols * tile - screenW) / 2;
            int centerY = (map.rows * tile - screenH) / 2;
            camX = centerX + (int) Math.round(Math.sin(timeSec * 0.20) * 54);
            camY = centerY + (int) Math.round(Math.cos(timeSec * 0.15) * 20);
        }
        int worldW = map.cols * tile;
        int worldH = map.rows * tile;
        if (worldW <= screenW) {
            camX = -(screenW - worldW) / 2; // Perfectly center cozy interiors on screen!
        } else {
            camX = Math.max(0, Math.min(camX, worldW - screenW));
        }
        if (worldH <= screenH) {
            camY = -(screenH - worldH) / 2;
        } else {
            camY = Math.max(0, Math.min(camY, worldH - screenH));
        }

        if (map.interior) {
            g2.setColor(new Color(14, 12, 10)); // Clean deep black frame around cozy room (exact Tavern.png!)
            g2.fillRect(0, 0, screenW, screenH);
        } else {
            g2.setColor(map.skyBottom);
            g2.fillRect(0, 0, screenW, screenH);
        }

        int startCol = Math.max(0, Math.floorDiv(camX, tile) - 1);
        int endCol = Math.min(map.cols - 1, Math.floorDiv(camX + screenW, tile) + 1);
        int startRow = Math.max(0, Math.floorDiv(camY, tile) - 1);
        int endRow = Math.min(map.rows - 1, Math.floorDiv(camY + screenH, tile) + 1);

        // 1. Ground Terrain Tilemap + Organic Edge Transitions
        for (int r = startRow; r <= endRow; r++) {
            for (int c = startCol; c <= endCol; c++) {
                int sx = c * tile - camX;
                int sy = r * tile - camY;
                int tid = map.tiles[c][r];
                int v4 = Math.floorMod((c * 73856093) ^ (r * 19349663), 4);

                BufferedImage tImg;
                if (tid == 0 && atlas.grassVariants[v4] != null) tImg = atlas.grassVariants[v4];
                else if (tid == 1 && atlas.dirtVariants[v4] != null) tImg = atlas.dirtVariants[v4];
                else if (tid == 2) tImg = atlas.tiles[2];
                else if (tid == 3 && atlas.slateVariants[v4] != null) tImg = atlas.slateVariants[v4];
                else if ((tid == 7 || (tid == 12 && map.id == MapId.VEYR_KEEP)) && atlas.keepStoneVariants[v4] != null) tImg = atlas.keepStoneVariants[v4];
                else if (tid == 9) tImg = map.id.alpine && atlas.snowCobbleVariants[v4] != null
                    ? atlas.snowCobbleVariants[v4] : (atlas.cobbleVariants[v4] != null ? atlas.cobbleVariants[v4] : atlas.tiles[9]);
                else if (tid == 10 && atlas.snowVariants[v4] != null) tImg = atlas.snowVariants[v4];
                else if (tid == 15) tImg = atlas.tallGrassVariants[Math.floorMod((c * 73856093) ^ (r * 19349663), 3)];
                else if (tid == 16) tImg = atlas.frostBrushVariants[Math.floorMod((c * 73856093) ^ (r * 19349663), 3)];
                else if (tid == 19) {
                    BufferedImage[] floorSet = switch (map.id) {
                        case HANA_CLINIC -> atlas.clinicFloorVariants;
                        case RIVERSIDE_TAVERN -> atlas.tavernFloorVariants;
                        default -> atlas.bramFloorVariants;
                    };
                    tImg = floorSet[v4] != null ? floorSet[v4] : atlas.tiles[19];
                }
                else tImg = atlas.tiles[Math.max(0, Math.min(tid, atlas.tiles.length - 1))];

                if (tid == 14 && map.interior && map.id != MapId.VEYR_KEEP) {
                    // Cozy village interiors sit inside clean matte charcoal void with a crisp dark-oak architectural trim!
                    g2.setColor(new Color(20, 17, 15));
                    g2.fillRect(sx, sy, tile, tile);
                    Color trim = new Color(58, 44, 32);
                    Color edge = new Color(34, 25, 18);
                    if (r + 1 < map.rows && (map.tiles[c][r + 1] == 19 || map.tiles[c][r + 1] == 20)) {
                        g2.setColor(trim); g2.fillRect(sx, sy + tile - 8, tile, 8);
                        g2.setColor(edge); g2.fillRect(sx, sy + tile - 2, tile, 2);
                    }
                    if (r > 0 && (map.tiles[c][r - 1] == 19 || map.tiles[c][r - 1] == 20)) {
                        g2.setColor(trim); g2.fillRect(sx, sy, tile, 8);
                        g2.setColor(edge); g2.fillRect(sx, sy, tile, 2);
                    }
                    if (c + 1 < map.cols && (map.tiles[c + 1][r] == 19 || map.tiles[c + 1][r] == 20)) {
                        g2.setColor(trim); g2.fillRect(sx + tile - 8, sy, 8, tile);
                        g2.setColor(edge); g2.fillRect(sx + tile - 2, sy, 2, tile);
                    }
                    if (c > 0 && (map.tiles[c - 1][r] == 19 || map.tiles[c - 1][r] == 20)) {
                        g2.setColor(trim); g2.fillRect(sx, sy, 8, tile);
                        g2.setColor(edge); g2.fillRect(sx, sy, 2, tile);
                    }
                } else if (tid == 20) {
                    // 100% REAL pixel-art walls from walls_floor.png (upper plaster+stone wall on top row, stone wainscot base on lower row!)
                    boolean upperRow = (r + 1 < map.rows && map.tiles[c][r + 1] == 20);
                    BufferedImage wTile = upperRow ? atlas.interiorWallUpper : atlas.interiorWallLower;
                    g2.drawImage(wTile != null ? wTile : tImg, sx, sy, tile, tile, null);
                } else {
                    g2.drawImage(tImg, sx, sy, tile, tile, null);
                }

                // Raised Northeast Dining Loft Step in The Driftwood Tavern (aligned cleanly: stairs at col 13, fascia + balustrade across cols 14..16!)
                if (map.id == MapId.RIVERSIDE_TAVERN && tid == 19 && c >= 13 && c <= 16) {
                    if (r == 4 || r == 5) {
                        g2.setColor(new Color(255, 226, 174, 24));
                        g2.fillRect(sx, sy, tile, tile);
                    } else if (r == 6 && c >= 14) {
                        g2.setColor(new Color(62, 42, 26));
                        g2.fillRect(sx, sy + 24, tile, 12);
                        g2.setColor(new Color(98, 70, 44));
                        g2.fillRect(sx, sy + 24, tile, 3);
                        g2.setColor(new Color(14, 10, 8, 128));
                        g2.fillRect(sx, sy + 36, tile, 10);
                    }
                }

                // Soft feathered organic snowdrift / grass-curb blend where stone/cobble/dirt meets snow or grass!
                if (tid == 1 || tid == 9 || tid == 3) {
                    boolean alpineEdge = map.id.alpine;
                    Color outerCol = alpineEdge ? new Color(210, 222, 236, 148) : new Color(62, 86, 40, 118);
                    Color innerCol = alpineEdge ? new Color(190, 206, 224, 52)  : new Color(34, 30, 22, 54);
                    if (r > 0 && (map.tiles[c][r - 1] == 0 || map.tiles[c][r - 1] == 10)) {
                        g2.setColor(outerCol); g2.fillRect(sx, sy, tile, 3);
                        g2.setColor(innerCol); g2.fillRect(sx, sy + 3, tile, 5);
                    }
                    if (r < map.rows - 1 && (map.tiles[c][r + 1] == 0 || map.tiles[c][r + 1] == 10)) {
                        g2.setColor(outerCol); g2.fillRect(sx, sy + tile - 3, tile, 3);
                        g2.setColor(innerCol); g2.fillRect(sx, sy + tile - 8, tile, 5);
                    }
                    if (c > 0 && (map.tiles[c - 1][r] == 0 || map.tiles[c - 1][r] == 10)) {
                        g2.setColor(outerCol); g2.fillRect(sx, sy, 3, tile);
                        g2.setColor(innerCol); g2.fillRect(sx + 3, sy, 5, tile);
                    }
                    if (c < map.cols - 1 && (map.tiles[c + 1][r] == 0 || map.tiles[c + 1][r] == 10)) {
                        g2.setColor(outerCol); g2.fillRect(sx + tile - 3, sy, 3, tile);
                        g2.setColor(innerCol); g2.fillRect(sx + tile - 8, sy, 5, tile);
                    }
                }
                // Cast 6-8px wall-base contact AO below north walls and along interior side walls (Pass 2 ground grounding!)
                if ((tid != 4 && tid != 14 && tid != 18 && tid != 20) && r > 0
                    && (map.tiles[c][r - 1] == 4 || map.tiles[c][r - 1] == 14 || map.tiles[c][r - 1] == 18 || map.tiles[c][r - 1] == 20)) {
                    g2.setColor(new Color(10, 12, 16, 98));
                    g2.fillRect(sx, sy, tile, 4);
                    g2.setColor(new Color(10, 12, 16, 48));
                    g2.fillRect(sx, sy + 4, tile, 4);
                }
                if (map.interior && (tid == 19 || tid == 7 || tid == 12 || tid == 13)) {
                    if (c > 0 && (map.tiles[c - 1][r] == 14 || map.tiles[c - 1][r] == 20)) {
                        g2.setColor(new Color(10, 10, 12, 62));
                        g2.fillRect(sx, sy, 6, tile);
                    }
                    if (c + 1 < map.cols && (map.tiles[c + 1][r] == 14 || map.tiles[c + 1][r] == 20)) {
                        g2.setColor(new Color(10, 10, 12, 62));
                        g2.fillRect(sx + tile - 6, sy, 6, tile);
                    }
                }
                // Soft wind-sway highlight on lush fanned Tall Grass (15) & Alpine Frost-Brush (16)
                if ((tid == 15 || tid == 16) && ((c + r) % 2 == 0)) {
                    int sway = Math.round((float) Math.sin(timeSec * 2.6 + c * 0.8 + r * 0.5) * 1.8f);
                    BufferedImage tuft = (tid == 15) ? atlas.tallGrassTuft : atlas.frostScrubTuft;
                    if (tuft != null) {
                        g2.drawImage(tuft, sx + 6 + sway, sy + 14, 36, 26, null);
                    }
                }
                // Rich layered medieval riverbank & glacier shoreline (soft earth/frost lip + depth shade + rounded inner corners!)
                if (tid == 2) {
                    Color rimTop = map.id.alpine ? new Color(196, 218, 236, 195) : new Color(96, 86, 62, 190);
                    Color bankMid = map.id.alpine ? new Color(138, 168, 196, 185) : new Color(54, 68, 42, 185);
                    Color deepShade = new Color(14, 24, 38, 138);
                    boolean landN = r > 0 && map.tiles[c][r - 1] != 2 && map.tiles[c][r - 1] != 5;
                    boolean landS = r < map.rows - 1 && map.tiles[c][r + 1] != 2 && map.tiles[c][r + 1] != 5;
                    boolean landW = c > 0 && map.tiles[c - 1][r] != 2 && map.tiles[c - 1][r] != 5;
                    boolean landE = c < map.cols - 1 && map.tiles[c + 1][r] != 2 && map.tiles[c + 1][r] != 5;
                    if (landN) {
                        g2.setColor(rimTop);    g2.fillRect(sx, sy, tile, 3);
                        g2.setColor(bankMid);   g2.fillRect(sx, sy + 3, tile, 4);
                        g2.setColor(deepShade); g2.fillRect(sx, sy + 7, tile, 6);
                        g2.setColor(new Color(224, 238, 248, 56)); g2.fillRect(sx + 6, sy + 14, tile - 12, 2);
                    }
                    if (landS) {
                        g2.setColor(bankMid); g2.fillRect(sx, sy + tile - 5, tile, 5);
                        g2.setColor(rimTop);  g2.fillRect(sx, sy + tile - 2, tile, 2);
                    }
                    if (landW) {
                        g2.setColor(rimTop);    g2.fillRect(sx, sy, 3, tile);
                        g2.setColor(bankMid);   g2.fillRect(sx + 3, sy, 3, tile);
                        g2.setColor(deepShade); g2.fillRect(sx + 6, sy, 4, tile);
                    }
                    if (landE) {
                        g2.setColor(bankMid); g2.fillRect(sx + tile - 5, sy, 5, tile);
                        g2.setColor(rimTop);  g2.fillRect(sx + tile - 2, sy, 2, tile);
                    }
                    // Clean crisp inner shoreline corner caps (ZERO blurry translucent dark circle blobs!)
                    if (landN && landW) {
                        g2.setColor(bankMid); g2.fillRect(sx, sy, 6, 6);
                        g2.setColor(rimTop);  g2.fillRect(sx, sy, 3, 3);
                    }
                    if (landN && landE) {
                        g2.setColor(bankMid); g2.fillRect(sx + tile - 6, sy, 6, 6);
                        g2.setColor(rimTop);  g2.fillRect(sx + tile - 3, sy, 3, 3);
                    }
                    int wave = ((int) (timeSec * 2.1) + c + r) % 4;
                    if (wave == 0) {
                        int drift = Math.round((float) Math.sin(timeSec * 1.9 + c * 0.9 + r * 0.5) * 4f);
                        g2.setColor(map.id.alpine ? new Color(215, 235, 248, 54) : new Color(218, 232, 240, 44));
                        g2.fillRect(sx + 8 + drift, sy + 18, 22, 2);
                        g2.setColor(map.id.alpine ? new Color(235, 246, 255, 32) : new Color(246, 234, 206, 28));
                        g2.fillRect(sx + 16 - drift, sy + 32, 14, 2);
                    }
                    // Dramatic white glacier torrent foam rushing underneath the Frost-Weir dam!
                    if (map.id == MapId.SLUICE_BRIDGE && r == 5) {
                        int foamShift = Math.round((float) Math.sin(timeSec * 4.5 + c) * 3f);
                        g2.setColor(new Color(224, 240, 252, 118));
                        g2.fillRect(sx + 4, sy + 2 + Math.max(0, foamShift), tile - 8, 5);
                        g2.setColor(new Color(196, 224, 246, 62));
                        g2.fillRect(sx + 10, sy + 12 + foamShift, tile - 20, 3);
                    }
                }
                // Wooden bridge/pier handrails along open water edges
                if (tid == 5) {
                    if (c > 0 && map.tiles[c - 1][r] == 2) {
                        g2.setColor(new Color(62, 44, 30)); g2.fillRect(sx, sy, 6, tile);
                        g2.setColor(new Color(92, 68, 46)); g2.fillRect(sx, sy + 4, 8, 10);
                    }
                    if (c < map.cols - 1 && map.tiles[c + 1][r] == 2) {
                        g2.setColor(new Color(62, 44, 30)); g2.fillRect(sx + tile - 6, sy, 6, tile);
                        g2.setColor(new Color(92, 68, 46)); g2.fillRect(sx + tile - 8, sy + 4, 8, 10);
                    }
                }
                // Sluice Bridge iron safety edge curbing beside glacier chasm
                if (tid == 11 && map.id == MapId.SLUICE_BRIDGE) {
                    g2.setColor(new Color(44, 58, 76, 175));
                    if (c > 0 && (map.tiles[c - 1][r] == 8 || map.tiles[c - 1][r] == 2)) g2.fillRect(sx, sy, 5, tile);
                    if (c < map.cols - 1 && (map.tiles[c + 1][r] == 8 || map.tiles[c + 1][r] == 2)) g2.fillRect(sx + tile - 5, sy, 5, tile);
                }
                // Lush Craftpix Meadow Flora & Shoreline Moss (ZERO brown corn-dog sticks or half-cropped dots!)
                if (tid == 0 && !map.id.alpine && !map.isDecalBlocked(c, r)) {
                    int h12 = (c * 19 + r * 37) % 12;
                    boolean nearWater = (r < map.rows - 1 && map.tiles[c][r + 1] == 2);
                    if (nearWater && atlas.floraRiverMoss != null) {
                        int rh = (c * 7 + r * 13) % 5;
                        if (rh == 0) {
                            g2.setColor(new Color(18, 36, 14, 72));
                            g2.fillOval(sx + 4, sy + 28, 40, 10);
                            g2.drawImage(atlas.floraRiverMoss, sx + 2, sy + 14, 44, 20, null);
                        } else if (rh == 2 && atlas.floraAmber != null) {
                            g2.setColor(new Color(18, 36, 14, 72));
                            g2.fillOval(sx + 8, sy + 28, 32, 10);
                            g2.drawImage(atlas.floraAmber, sx + 6, sy + 12, 36, 22, null);
                        }
                    } else if (!nearWater && h12 == 0 && atlas.leafScatter != null) {
                        g2.drawImage(atlas.leafScatter, sx + 6, sy + 10, 32, 24, null);
                    } else if (!nearWater && h12 == 4 && atlas.floraGold != null && map.id == MapId.LOWLAND_PIER) {
                        int fv = (c * 3 + r) % 3;
                        BufferedImage fl = (fv == 0) ? atlas.floraGold
                            : (fv == 1 && atlas.floraRose != null ? atlas.floraRose : atlas.floraHeather);
                        if (fl != null) {
                            int fw = (fv == 1) ? 38 : 36;
                            int fh = (fv == 1) ? 18 : 22;
                            int ox = (tile - fw) / 2;
                            int oy = (tile - fh) / 2 + 2;
                            g2.setColor(new Color(20, 38, 14, 76));
                            g2.fillOval(sx + ox + 2, sy + oy + fh - 6, fw - 4, 8);
                            g2.drawImage(fl, sx + ox, sy + oy, fw, fh, null);
                        }
                    } else if (!nearWater && h12 == 9 && atlas.pebbleScatter != null) {
                        g2.drawImage(atlas.pebbleScatter, sx + 10, sy + 14, 24, 22, null);
                    }
                }
                // Sparse Alpine Frost-Star tufts & winter bramble on open snow plains (never on prop tiles!)
                if (tid == 10 && map.id.alpine && !map.interior && !map.isDecalBlocked(c, r) && map.id != MapId.SLUICE_BRIDGE) {
                    int h29 = (c * 17 + r * 31) % 29;
                    boolean nearEdge = (r <= 1 || r >= map.rows - 2 || c <= 1 || c >= map.cols - 2)
                        || (r < map.rows - 1 && map.tiles[c][r + 1] != 10)
                        || (r > 0 && map.tiles[c][r - 1] != 10);
                    if (!nearEdge && h29 == 3 && atlas.floraFrostStar != null) {
                        g2.setColor(new Color(72, 94, 114, 58));
                        g2.fillOval(sx + 8, sy + 28, 30, 9);
                        g2.drawImage(atlas.floraFrostStar, sx + 7, sy + 11, 32, 23, null);
                    } else if (!nearEdge && h29 == 19 && atlas.floraDeadBramble != null) {
                        g2.setColor(new Color(72, 86, 102, 52));
                        g2.fillOval(sx + 10, sy + 29, 26, 8);
                        g2.drawImage(atlas.floraDeadBramble, sx + 9, sy + 8, 28, 24, null);
                    }
                }
                // Subtle natural stone pebbles along dirt pass road (skip prop tiles!)
                if (tid == 1 && !map.isDecalBlocked(c, r) && ((c * 13 + r * 29) % 11 == 0) && atlas.pebbleScatter != null) {
                    g2.drawImage(atlas.pebbleScatter, sx + 10, sy + 12, 22, 20, null);
                }
            }
        }

        // 2. Flat ground decals + Ground AO + Wagon Tracks + Spilled Straw + Puddles + Floor Rugs + Window Beams!
        if (map.id == MapId.LOWLAND_PIER) {
            // Subtle worn cart tracks strictly on unblocked road tiles & damp river-spray puddles near the pier
            g2.setColor(new Color(44, 38, 30, 26));
            for (int c = 6; c <= 20; c++) {
                int t10 = map.tiles[c][10];
                if ((t10 == 9 || t10 == 1) && !map.isDecalBlocked(c, 10)) {
                    int rx = c * tile - camX;
                    int ry = 10 * tile - camY;
                    g2.fillRect(rx, ry + 12, tile, 2);
                    g2.fillRect(rx, ry + 32, tile, 2);
                }
            }
            g2.setColor(new Color(52, 74, 92, 54));
            g2.fillOval(14 * tile - camX + 6, 15 * tile - camY + 14, 30, 11);
            g2.fillOval(16 * tile - camX + 10, 16 * tile - camY + 18, 24, 9);
            g2.setColor(new Color(188, 204, 214, 28));
            g2.fillOval(14 * tile - camX + 12, 15 * tile - camY + 16, 12, 3);
        } else if (map.id == MapId.VEYR_GRANARY) {
            // Subtle pressed wagon wheel ruts strictly on unblocked cobble/slate road tiles
            g2.setColor(new Color(46, 56, 68, 26));
            for (int r = 10; r <= 17; r++) {
                if ((map.tiles[13][r] == 9 || map.tiles[13][r] == 3) && !map.isDecalBlocked(13, r)) {
                    int rx = 13 * tile - camX;
                    int ry = r * tile - camY;
                    g2.fillRect(rx + 12, ry, 3, tile);
                    g2.fillRect(rx + 36, ry, 3, tile);
                }
            }
            for (int c = 10; c <= 24; c++) {
                if ((map.tiles[c][7] == 9 || map.tiles[c][7] == 3) && !map.isDecalBlocked(c, 7)) {
                    int rx = c * tile - camX;
                    int ry = 7 * tile - camY;
                    g2.fillRect(rx, ry + 14, tile, 2);
                    g2.fillRect(rx, ry + 34, tile, 2);
                }
            }
        } else if (map.id == MapId.RIVERSIDE_TAVERN) {
            // Warm grey hearth ash dusted softly on scarred dark pine before the tavern stove
            g2.setColor(new Color(74, 68, 64, 52));
            g2.fillOval(8 * tile - camX + 2, 4 * tile - camY + 6, 62, 22);
        } else if (map.id == MapId.VEYR_BARRACKS) {
            // Soot-darkened coal scorch ring around the garrison watch-brazier
            g2.setColor(new Color(22, 24, 28, 72));
            g2.fillOval(13 * tile - camX - 10, 10 * tile - camY + 6, 68, 36);
        }
        for (WorldProp pr : map.props) {
            int gx = pr.col * tile - camX;
            int gy = pr.row * tile - camY;
            switch (pr.kind) {
                case FROST_PATCH -> { if (atlas.frostPatch != null) g2.drawImage(atlas.frostPatch, gx, gy + 8, 56, 28, null); }
                case GRAIN_SACKS, HAY_PILE -> {
                    // Spilled golden straw wisps on the ground strictly beneath feet!
                    g2.setColor(new Color(188, 160, 96, 86));
                    g2.fillRect(gx + 4, gy + 36, 12, 2);
                    g2.fillRect(gx + 22, gy + 41, 16, 2);
                    g2.fillRect(gx + 34, gy + 34, 10, 2);
                    g2.setColor(new Color(148, 122, 72, 68));
                    g2.fillRect(gx + 10, gy + 42, 11, 2);
                }
                case RUG_BRAIDED -> { if (atlas.braidedRug != null) g2.drawImage(atlas.braidedRug, gx, gy, 176, 124, null); }
                case RUG_CRIMSON_OVAL -> { if (atlas.ovalCrimsonRug != null) g2.drawImage(atlas.ovalCrimsonRug, gx, gy, 148, 88, null); }
                case RUG_CREAM_OVAL -> { if (atlas.creamOvalRug != null) g2.drawImage(atlas.creamOvalRug, gx, gy, 138, 106, null); }
                case RUG_AMBER -> { if (atlas.amberRug != null) g2.drawImage(atlas.amberRug, gx, gy, 140, 126, null); }
                case RUG_PLUM_OVAL -> { if (atlas.ovalPlumRug != null) g2.drawImage(atlas.ovalPlumRug, gx, gy, 148, 128, null); }
                case RUG_FRINGE_RED -> { if (atlas.crimsonFringeRug != null) g2.drawImage(atlas.crimsonFringeRug, gx, gy, 104, 122, null); }
                case WOOD_STAIRS -> { if (atlas.woodStairs != null) g2.drawImage(atlas.woodStairs, gx, gy - 8, 56, 76, null); }
                case INTERIOR_WINDOW -> {
                    int wy = (pr.row + 2) * tile - camY;
                    Composite old = g2.getComposite();
                    float beamAlpha = (map.id == MapId.HANA_CLINIC) ? 0.17f : (map.id == MapId.BRAM_HOME ? 0.09f : 0.13f);
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, beamAlpha));
                    g2.setColor(map.id == MapId.BRAM_HOME ? new Color(216, 220, 224) : new Color(255, 228, 176));
                    g2.fillPolygon(new Polygon(new int[]{gx + 6, gx + 44, gx + 58, gx + 18}, new int[]{wy, wy, wy + 76, wy + 76}, 4));
                    g2.setComposite(old);
                }
                default -> {}
            }
        }
        if (map.id == MapId.LOWLAND_PIER) {
            // Bram's wooden ferryman coracle bobbing softly beside his ferry pier + hemp mooring rope!
            if (atlas.ferryCoracleFrames != null && atlas.ferryCoracleFrames.length > 0) {
                int bx = 17 * tile - camX + 6;
                int by = 18 * tile - camY + Math.round((float) Math.sin(timeSec * 2.4) * 2.5f);
                g2.setColor(new Color(148, 128, 96, 185));
                g2.drawLine(17 * tile - camX - 4, 18 * tile - camY + 12, bx + 12, by + 20);
                BufferedImage cf = atlas.ferryCoracleFrames[((int) (timeSec * 4.5f)) % atlas.ferryCoracleFrames.length];
                g2.drawImage(cf, bx, by, 68, 52, null);
            }
            // Calm swimming river duck gliding gently in the east river bay
            if (atlas.riverDuckFrames != null && atlas.riverDuckFrames.length > 0) {
                float glide = (float) Math.sin(timeSec * 0.45);
                int dx = Math.round((23.0f + glide * 1.8f) * tile) - camX;
                int dy = 18 * tile - camY + 10 + Math.round((float) Math.cos(timeSec * 1.6) * 2f);
                BufferedImage df = atlas.riverDuckFrames[((int) (timeSec * 5.0f)) % atlas.riverDuckFrames.length];
                boolean facingRight = Math.cos(timeSec * 0.45) > 0;
                if (facingRight) g2.drawImage(df, dx + 26, dy, -26, 26, null);
                else g2.drawImage(df, dx, dy, 26, 26, null);
            }
            // Quiet river bird perched on the west waterfront bollard
            if (atlas.pierBirdFrames != null && atlas.pierBirdFrames.length > 0) {
                int pbx = 10 * tile - camX + 10;
                int pby = 15 * tile - camY - 8;
                BufferedImage bf = atlas.pierBirdFrames[((int) (timeSec * 3.5f)) % atlas.pierBirdFrames.length];
                g2.drawImage(bf, pbx, pby, 24, 24, null);
            }
        }

        // 3. Y-SORTED PAINTER'S ALGORITHM: Forest Edge Trees + Standing Props + Save Pedestals + Waypoints + NPCs + Bram!
        List<DrawableItem> renderQueue = new ArrayList<>(80);
        final int fCamX = camX, fCamY = camY;

        for (Waypoint wp : map.waypoints) {
            final int wx = wp.col * tile - camX;
            final int wy = wp.row * tile - camY;
            final boolean isDoorMat = map.interior || (wp.targetMap != null && wp.targetMap.interiorRoom && wp.targetMap != MapId.VEYR_KEEP);
            final boolean isNear = drawPlayerAndTags && player != null
                && map.findNearbyWaypoint(player.tileCol(tile), player.tileRow(tile), player.direction) == wp;
            // Flat floor doorway mats always draw beneath Bram's feet; wooden road signposts Y-sort at their solid post base (row*48 + 40)!
            int wpSortY = isDoorMat ? (wp.row * tile) : (wp.row * tile + 40);
            renderQueue.add(new DrawableItem(wpSortY, () ->
                drawNaturalWaypoint(g2, wx, wy, tile, wp, isNear, timeSec, map.interior)));
        }
        for (GameMap.SavePoint sp : map.savePoints) {
            final int sx = sp.col * tile - camX;
            final int sy = sp.row * tile - camY;
            final boolean isNear = drawPlayerAndTags && player != null
                && Math.abs(sp.col - player.tileCol(tile)) <= 1
                && Math.abs(sp.row - player.tileRow(tile)) <= 1;
            // Exact alignment with SavePoint solidBox bottom (row * 48 + 42) so walking north vs south Y-sorts seamlessly!
            renderQueue.add(new DrawableItem(sp.row * tile + 42, () ->
                drawSavePedestal(g2, sx, sy, tile, isNear, timeSec)));
        }

        // Forest perimeter trees (tile == 6)
        for (int r = startRow; r <= endRow; r++) {
            for (int c = startCol; c <= endCol; c++) {
                if (map.tiles[c][r] == 6) {
                    final int sx = c * tile - camX;
                    final int sy = r * tile - camY;
                    final int h3 = (c * 7 + r * 13) % 3;
                    final boolean alp = map.id.alpine;
                    renderQueue.add(new DrawableItem(r * tile + tile - 4, () -> {
                        BufferedImage tree = alp
                            ? (h3 == 0 ? atlas.pineSnow : atlas.treePine)
                            : (h3 == 0 ? atlas.treeRust : (h3 == 1 ? atlas.treeGold : atlas.treePine));
                        if (tree != null) {
                            g2.setColor(new Color(10, 9, 8, 86));
                            g2.fillOval(sx + 2, sy + 28, 44, 16);
                            g2.drawImage(tree, sx - 12, sy - 58, 72, 108, null);
                        }
                    }));
                }
            }
        }

        // ZZZ Diegetic World Graphic Design: Three-Dot Kalt Siege Proclamation Placards flush on alpine walls!
        BufferedImage kaltSign = (veyrBarred && atlas.kaltNoticeForce != null) ? atlas.kaltNoticeForce : atlas.kaltNoticeNormal;
        if (kaltSign != null) {
            if (map.id == MapId.GORGE_BRIDGE) {
                g2.drawImage(kaltSign, 11 * tile - camX + 10, 5 * tile - camY + 6, 28, 36, null);
            } else if (map.id == MapId.VEYR_GRANARY) {
                g2.drawImage(kaltSign, 11 * tile - camX + 10, 9 * tile - camY + 4, 28, 36, null);
            } else if (map.id == MapId.VEYR_BARRACKS) {
                g2.drawImage(kaltSign, 6 * tile - camX + 10, 1 * tile - camY + 8, 28, 36, null);
            }
        }

        // Standing Props (skip flat ground decals & floor rugs already drawn below characters!)
        for (WorldProp pr : map.props) {
            if (pr.kind == PropKind.FROST_PATCH || pr.kind == PropKind.WOOD_STAIRS
                || pr.kind.name().startsWith("RUG_")) continue;
            final boolean isAlpine = map.id.alpine;
            final boolean emptyRack = (map.id == MapId.BRAM_HOME);
            final boolean onPaved = (map.tiles[pr.col][pr.row] == 9 || map.tiles[pr.col][pr.row] == 3);
            final MapId fMapId = map.id;
            renderQueue.add(new DrawableItem(pr.sortY, () -> drawProp(g2, pr, fCamX, fCamY, tile, timeSec, isAlpine, emptyRack, onPaved, fMapId, veyrBarred)));
        }

        // Living 60-FPS Articulated NPCs (ChibiRig60 — ZERO style morphing, smooth 60 FPS stride/breath/blink/turn-flip, ZERO chalky sticker halo!)
        final Color hostileRing = new Color(218, 86, 86);
        final Color talkRing    = new Color(242, 214, 146);
        for (NPC npc : map.npcs) {
            if (npc.removed) continue;
            final int sortY = npc.worldY + tile - 4;
            final boolean nearPlayer = drawPlayerAndTags && player != null
                && Math.hypot(npc.worldX - player.worldX, npc.worldY - player.worldY) <= tile * 1.65;
            renderQueue.add(new DrawableItem(sortY, () -> {
                float nfx = npc.fx - fCamX;
                float nfy = npc.fy - fCamY;
                int nx = Math.round(nfx);
                int ny = Math.round(nfy);
                SpriteAtlas.AnimSet set = atlas.actors.getOrDefault(npc.spriteKey, atlas.actors.get("peasant"));
                // Continuous 60 FPS ground shadow scaling synchronized to vertical stride arc!
                float arc = (float) Math.abs(Math.sin(npc.walkRad)) * npc.moveBlend;
                int shW = Math.round(34f - arc * 5f);
                int shH = Math.round(11f - arc * 2f);
                drawShadow(g2, nx + (tile - shW) / 2, ny + 35, shW, shH);
                if (npc.moving && arc > 0.72f) {
                    g2.setColor(map.id.alpine ? new Color(214, 226, 238, 108) : new Color(184, 166, 134, 96));
                    int stepSide = npc.facingLeft ? 31 : 11;
                    g2.fillRect(nx + stepSide, ny + 38, 3, 2);
                }
                Color groundRing = npc.triggersCombat ? hostileRing : (nearPlayer ? talkRing : null);
                if (set.rig != null) {
                    set.rig.drawArticulated(
                        g2, nfx + tile / 2f, nfy + tile - 6f, 1.0f,
                        timeSec, npc.animSeed, npc.walkRad, npc.moveBlend,
                        npc.facingScaleX, npc.talkBounce, false, groundRing);
                } else {
                    BufferedImage frame = set.idleRight[0];
                    g2.drawImage(frame, nx - 24, ny - 44, 96, 96, null);
                }
                if (drawPlayerAndTags) {
                    String nLabel = story.Loc.npcName(npc.id, npc.name);
                    g2.setFont(Theme.BODY_SM);
                    int tw = g2.getFontMetrics().stringWidth(nLabel);
                    int lx = nx + (tile - tw) / 2;
                    int tagY = ny - 34;
                    boolean thai = story.Loc.isThai();
                    int boxY = tagY - (thai ? 19 : 14);
                    int boxH = thai ? 25 : 19;
                    g2.setColor(new Color(14, 12, 11, 188));
                    g2.fillRect(lx - 6, boxY, tw + 12, boxH);
                    g2.setColor(npc.triggersCombat ? Theme.GOLD : Theme.IVORY);
                    g2.drawString(nLabel, lx, tagY);
                }
            }));
        }

        // Player (Bram — true 60 FPS articulated idle + 60 FPS elastic 4-way hand-drawn walk, ZERO chalky sticker halo!)
        if (drawPlayerAndTags && player != null) {
            final int sortY = player.worldY + tile - 4;
            renderQueue.add(new DrawableItem(sortY, () -> {
                float pfx = player.fx - fCamX;
                float pfy = player.fy - fCamY;
                int px = Math.round(pfx);
                int py = Math.round(pfy);
                if (map.fogDensity > 0.25f || map.interior) {
                    BufferedImage footHalo = (map.id == MapId.VEYR_KEEP || map.id == MapId.SLUICE_BRIDGE || coldness >= 0.55f)
                        ? coldLanternGlow : lanternGlow;
                    Composite oldH = g2.getComposite();
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, map.id == MapId.VEYR_KEEP ? 0.34f : 0.48f));
                    g2.drawImage(footHalo, px + tile / 2 - 86, py + tile / 2 - 86, 172, 172, null);
                    g2.setComposite(oldH);
                }
                float pArc = (float) Math.abs(Math.sin(player.walkRad)) * player.moveBlend;
                int shW = Math.round(34f - pArc * 5f);
                int shH = Math.round(11f - pArc * 2f);
                drawShadow(g2, px + (tile - shW) / 2, py + 35, shW, shH);
                if (player.moving && pArc > 0.72f) {
                    g2.setColor(map.id.alpine ? new Color(214, 226, 238, 118) : new Color(184, 166, 134, 102));
                    int sxOff = (player.direction == entity.Direction.LEFT) ? 31 : 12;
                    g2.fillRect(px + sxOff, py + 38, 3, 2);
                }
                if (player.moveBlend < 0.14f) {
                    ChibiRig60 pRig = switch (player.direction) {
                        case UP -> atlas.bramRigUp;
                        case LEFT, RIGHT -> atlas.bramRigSide;
                        default -> atlas.bramRigDown;
                    };
                    float pFace = (player.direction == entity.Direction.LEFT || player.direction == entity.Direction.RIGHT)
                        ? player.facingScaleX : 1f;
                    pRig.drawArticulated(
                        g2, pfx + tile / 2f, pfy + tile - 6f, 1.0f,
                        timeSec, 0.3f, player.walkRad, player.moveBlend,
                        pFace, 0f, false, null);
                } else {
                    // Real 4-way hand-drawn walk poses enhanced with continuous 60 FPS bounce, foot-plant squash & velocity lean!
                    BufferedImage pFrame = selectPlayerWalkKey(player);
                    float turnHop = (1f - Math.min(1f, Math.abs(player.facingScaleX))) * -3.0f;
                    float bounceY = (-3.0f * pArc) + turnHop;
                    float sy = 1f + (pArc - 0.45f) * 0.055f;
                    float sx = 1f - (pArc - 0.45f) * 0.032f;
                    boolean horiz = (player.direction == entity.Direction.LEFT || player.direction == entity.Direction.RIGHT);
                    float lean = horiz ? (0.075f * player.moveBlend) : ((float) Math.sin(player.walkRad) * 0.035f);
                    float fSx = horiz ? player.facingScaleX : 1f;
                    ChibiRig60.drawElasticPose(
                        g2, pFrame, pfx + tile / 2f, pfy + tile - 6f, 1.0f,
                        fSx, bounceY, lean, sx, sy, ChibiPixelCraft.FOOT_Y);
                }
            }));
        }

        renderQueue.sort(Comparator.comparingInt(a -> a.sortY));
        for (DrawableItem item : renderQueue) item.draw.run();

        // 4B. Subtle Diegetic Inspection Glints directly ON inspectable Story Clue props (zero floating floor crosshairs!)
        for (GameMap.WorldClue clue : map.clues) {
            int cx = clue.col * tile - camX + tile / 2;
            int cy = clue.row * tile - camY + tile / 2 - 6;
            float pulse = 0.55f + 0.45f * (float) Math.sin(timeSec * 3.2 + clue.col * 1.7f);
            int halo = Math.round(22 + pulse * 10);
            Composite old = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.22f + pulse * 0.16f));
            g2.drawImage(lanternGlow, cx - halo, cy - halo, halo * 2, halo * 2, null);
            g2.setComposite(old);
            int a = Math.round(135 + pulse * 110);
            g2.setColor(new Color(255, 240, 186, a));
            g2.fillOval(cx - 3, cy - 3, 6, 6);
            g2.setColor(new Color(255, 252, 232, Math.min(255, a + 30)));
            g2.fillRect(cx - 1, cy - 1, 2, 2);
        }

        // 5. Volumetric Lighting (shifts colder & bars Veyr house shutters on Force runs!)
        BufferedImage glowImg = (coldness >= 0.55f) ? coldLanternGlow : lanternGlow;
        for (WorldProp pr : map.props) {
            if (pr.emitsWarmLight()) {
                if (veyrBarred && (pr.kind == PropKind.HOUSE_SNOW_TIMBER || pr.kind == PropKind.HOUSE_SNOW_SLATE)) continue;
                if (map.id == MapId.BRAM_HOME && pr.kind == PropKind.STONE_FIREPLACE) continue; // Cold unlit hearth!
                int lx = pr.col * tile - camX + (pr.kind.name().startsWith("HOUSE") ? tile * 2 : tile / 2);
                int ly = pr.row * tile - camY + (pr.kind.name().startsWith("HOUSE") ? tile * 3 : tile / 2);
                float flicker = (pr.kind == PropKind.BONFIRE || pr.kind == PropKind.IRON_BRAZIER)
                    ? (0.94f + 0.06f * (float) Math.sin(timeSec * 9.2 + lx)) : 0.82f;
                int s = Math.round(glowImg.getWidth() * flicker);
                g2.drawImage(glowImg, lx - s / 2, ly - s / 2, s, s, null);
            } else if (pr.emitsFrostLight()) {
                int lx = pr.col * tile - camX + tile / 2;
                int ly = pr.row * tile - camY + tile / 2;
                float pulse = 0.90f + 0.10f * (float) Math.sin(timeSec * 3.4 + lx);
                int s = Math.round(runeFrostGlow.getWidth() * pulse);
                g2.drawImage(runeFrostGlow, lx - s / 2, ly - s / 2, s, s, null);
            }
        }
        for (GameMap.SavePoint sp : map.savePoints) {
            int sx = sp.col * tile - camX + tile / 2;
            int sy = sp.row * tile - camY + tile / 2 - 8;
            float pulse = 0.90f + 0.10f * (float) Math.sin(timeSec * 3.4 + sx);
            int s = Math.round(185 * pulse);
            g2.drawImage(lanternGlow, sx - s / 2, sy - s / 2, s, s, null);
        }
        if (map.id == MapId.LOWLAND_PIER && coldness < 0.5f) {
            // Soft diagonal Octopath golden-hour sunlight shafts (Ref Image 3!)
            g2.drawImage(warmSunGlow, screenW - 380, -60, 480, 480, null);
            Composite oldComp = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f));
            g2.setColor(new Color(255, 232, 182));
            g2.fillPolygon(new Polygon(new int[]{420, 520, 740, 610}, new int[]{0, 0, screenH, screenH}, 4));
            g2.fillPolygon(new Polygon(new int[]{680, 750, 950, 860}, new int[]{0, 0, screenH, screenH}, 4));
            g2.setComposite(oldComp);
        }
        if (map.interior && map.id != MapId.VEYR_KEEP) {
            // Subtle floating warm dust motes catching window sunlight inside cozy medieval rooms
            for (int m = 0; m < 16; m++) {
                float mx = ((m * 173 + timeSec * (10 + (m % 4) * 3)) % (screenW - 120)) + 60;
                float my = 120 + (m * 53) % (screenH - 220) + (float) Math.sin(timeSec * 1.4 + m) * 14f;
                int ma = Math.round(52 + 48 * (float) Math.sin(timeSec * 2.2 + m * 1.7));
                g2.setColor(new Color(255, 236, 186, Math.max(16, Math.min(110, ma))));
                g2.fillRect(Math.round(mx), Math.round(my), 2, 2);
            }
        }
        // (Subtle player floor light now renders beneath Bram's boots in Pass 3 so his crisp pixel colors never wash out!)

        // Distinct Veyr Alpine Zone Visual Silhouettes (so every winter zone reads immediately distinct!)
        if (map.id == MapId.VEYR_GRANARY) {
            // Warm amber straw & frozen grain-dust sunlight slant across snowbound granary terrace
            Composite oldC = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.09f));
            g2.setColor(new Color(242, 202, 128));
            g2.fillPolygon(new Polygon(new int[]{240, 390, 620, 440}, new int[]{0, 0, screenH, screenH}, 4));
            g2.setComposite(oldC);
            for (int m = 0; m < 18; m++) {
                float mx = ((m * 163 + timeSec * (14 + (m % 3) * 4)) % (screenW - 80)) + 40;
                float my = 90 + (m * 47) % (screenH - 180) + (float) Math.sin(timeSec * 1.6 + m) * 10f;
                g2.setColor(new Color(246, 214, 146, 72));
                g2.fillRect(Math.round(mx), Math.round(my), 2, 2);
            }
        } else if (map.id == MapId.VEYR_BARRACKS) {
            // Boot-cached soot wash + feathered iron-brazier ember bloom (zero per-frame GradientPaint alloc!)
            g2.setColor(new Color(22, 16, 15, 54));
            g2.fillRect(0, 0, screenW, screenH);
            g2.drawImage(barracksEmberGlow, screenW / 2 - 340, screenH / 2 - 320, 680, 680, null);
        } else if (map.id == MapId.VEYR_KEEP) {
            // Stark cold blue winter moonlight shafts pouring diagonally across flagstones & war table!
            Composite oldC = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.11f));
            g2.setColor(new Color(148, 198, 250));
            g2.fillPolygon(new Polygon(new int[]{220, 320, 490, 360}, new int[]{0, 0, screenH, screenH}, 4));
            g2.fillPolygon(new Polygon(new int[]{740, 860, 1050, 910}, new int[]{0, 0, screenH, screenH}, 4));
            g2.setComposite(oldC);
        } else if (map.id == MapId.SLUICE_BRIDGE) {
            // Boot-cached abyssal glacier gorge depth flanks + rising frost mist (zero per-frame GradientPaint!)
            g2.drawImage(sluiceChasmLeft, 0, 0, 260, screenH, null);
            g2.drawImage(sluiceChasmRight, screenW - 260, 0, 260, screenH, null);
            float mistShift = (float) Math.sin(timeSec * 0.65) * 40f;
            g2.drawImage(sluiceMist, Math.round(-40 + mistShift), screenH - 160, screenW + 80, 160, null);
        }

        // Map ambient grade + subtle coldness wash from violence (Story Bible Sec. 6!)
        g2.setColor(map.ambientTint);
        g2.fillRect(0, 0, screenW, screenH);
        if (coldness > 0.05f) {
            int ca = Math.min(72, Math.round(coldness * 68));
            g2.setColor(new Color(38, 56, 78, ca));
            g2.fillRect(0, 0, screenW, screenH);
        }

        if (map.id == MapId.HANA_CLINIC) {
            // Warm amber daylight bloom over Hana's pale clinic boards to highlight her quiet absence & desk clues
            g2.drawImage(lanternGlow, 3 * tile - camX - 70, 4 * tile - camY - 56, 196, 196, null);
            g2.drawImage(lanternGlow, 9 * tile - camX - 70, 4 * tile - camY - 56, 196, 196, null);
        }
        // Alpine Snowfall on mountain maps; warm drifting embers ONLY if map has active lit fire!
        particles.draw(g2, map.fogDensity, map.hasWarmFire() && map.id != MapId.BRAM_HOME, map.id.alpine && !map.interior);

        // Boot-cached Octopath HD-2D tilt-shift depth-of-field edge bands
        g2.drawImage(tiltShiftTop, 0, 0, screenW, 114, null);
        g2.drawImage(tiltShiftBottom, 0, screenH - 128, screenW, 128, null);
    }

    private void drawProp(Graphics2D g2, WorldProp pr, int camX, int camY, int tile, float timeSec, boolean alpine, boolean emptyRack, boolean onPaved, MapId mapId, boolean veyrBarred) {
        int px = pr.col * tile - camX;
        int py = pr.row * tile - camY;
        switch (pr.kind) {
            case TREE_OAK_GOLD, TREE_OAK_RUST -> {
                BufferedImage t = (pr.kind == PropKind.TREE_OAK_GOLD) ? atlas.treeGold : atlas.treeRust;
                if (t != null) {
                    g2.setColor(new Color(10, 9, 8, 92));
                    g2.fillOval(px + 2, py + 28, 46, 16);
                    g2.drawImage(t, px - 16, py - 68, 80, 122, null);
                }
            }
            case TREE_BIRCH -> {
                BufferedImage t = ((pr.col + pr.row) % 2 == 0 || atlas.treeBirch2 == null) ? atlas.treeBirch1 : atlas.treeBirch2;
                if (t != null) {
                    g2.setColor(new Color(10, 9, 8, 92));
                    g2.fillOval(px - 2, py + 28, 54, 16);
                    g2.drawImage(t, px - 26, py - 78, 102, 124, null);
                }
            }
            case TREE_FIR -> {
                if (atlas.treeFir1 != null) {
                    g2.setColor(new Color(10, 10, 12, 92));
                    g2.fillOval(px + 2, py + 28, 44, 15);
                    g2.drawImage(atlas.treeFir1, px - 14, py - 84, 76, 134, null);
                }
            }
            case TREE_WINTER_CONIFER -> {
                BufferedImage t = ((pr.col + pr.row) % 2 == 0 || atlas.treeWinterConifer2 == null) ? atlas.treeWinterConifer1 : atlas.treeWinterConifer2;
                if (t != null) {
                    g2.setColor(new Color(10, 12, 16, 94));
                    g2.fillOval(px, py + 28, 48, 16);
                    g2.drawImage(t, px - 20, py - 82, 90, 132, null);
                }
            }
            case TREE_PINE_ALPINE, TREE_PINE_SNOW, TREE_PINE_DEAD -> {
                BufferedImage t = switch (pr.kind) {
                    case TREE_PINE_SNOW -> atlas.pineSnow;
                    case TREE_PINE_DEAD -> atlas.pineWinterDead;
                    default -> atlas.pineAlpine;
                };
                if (t != null) {
                    g2.setColor(new Color(10, 12, 16, 92));
                    g2.fillOval(px + 2, py + 28, 44, 15);
                    g2.drawImage(t, px - 18, py - 88, 84, 138, null);
                }
            }
            case ROCK_TALL, ROCK_WIDE -> {
                BufferedImage rk = (pr.kind == PropKind.ROCK_TALL) ? atlas.rockTall : atlas.rockWide;
                if (rk != null) {
                    g2.setColor(new Color(10, 11, 14, 86));
                    g2.fillOval(px + 4, py + 30, 40, 14);
                    g2.drawImage(rk, px + 2, py - 6, 44, 50, null);
                }
            }
            case ROCK_SNOW -> {
                BufferedImage rk = ((pr.col + pr.row) % 2 == 0 || atlas.rockSnow2 == null) ? atlas.rockSnow1 : atlas.rockSnow2;
                if (rk != null) {
                    g2.setColor(new Color(12, 16, 22, 92));
                    g2.fillOval(px - 2, py + 28, 56, 16);
                    g2.drawImage(rk, px - 8, py - 14, 68, 58, null);
                }
            }
            case ROCK_ICE -> {
                BufferedImage rk = ((pr.col + pr.row) % 2 == 0 || atlas.rockIce2 == null) ? atlas.rockIce1 : atlas.rockIce2;
                if (rk != null) {
                    g2.setColor(new Color(10, 18, 28, 96));
                    g2.fillOval(px - 4, py + 28, 60, 16);
                    g2.drawImage(rk, px - 10, py - 8, 72, 52, null);
                }
            }
            case ROCK_MOSS -> {
                BufferedImage rk = ((pr.col + pr.row) % 2 == 0 && atlas.riverStone != null) ? atlas.riverStone : atlas.rockMoss1;
                if (rk != null) {
                    g2.setColor(new Color(12, 14, 10, 88));
                    g2.fillOval(px + 2, py + 24, 46, 13);
                    g2.drawImage(rk, px - 4, py - 12, 56, 48, null);
                }
            }
            case MOSS_LOG -> {
                if (atlas.mossLog != null) {
                    g2.setColor(new Color(10, 12, 8, 84));
                    g2.fillOval(px + 2, py + 28, 52, 12);
                    g2.drawImage(atlas.mossLog, px, py + 8, 56, 34, null);
                }
            }
            case BUSH_LUSH -> {
                BufferedImage b = ((pr.col + pr.row) % 2 == 0 || atlas.bushLush2 == null) ? atlas.bushLush1 : atlas.bushLush2;
                if (b != null) {
                    g2.setColor(new Color(16, 32, 14, 104));
                    g2.fillOval(px + 2, py + 28, 46, 14);
                    g2.drawImage(b, px - 4, py - 6, 56, 50, null);
                }
            }
            case BUSH_BERRY -> {
                if (atlas.bushBerry != null) {
                    g2.setColor(new Color(16, 28, 14, 104));
                    g2.fillOval(px + 2, py + 28, 46, 14);
                    g2.drawImage(atlas.bushBerry, px - 4, py - 4, 56, 48, null);
                }
            }
            case BUSH_FROST -> {
                BufferedImage b = ((pr.col + pr.row) % 2 == 0 || atlas.bushFrost2 == null) ? atlas.bushFrost1 : atlas.bushFrost2;
                if (b != null) {
                    g2.setColor(new Color(14, 24, 34, 96));
                    g2.fillOval(px + 2, py + 28, 46, 14);
                    g2.drawImage(b, px - 4, py - 4, 56, 48, null);
                }
            }
            case HOUSE_TIMBER, HOUSE_CLINIC, HOUSE_TAVERN, HOUSE_SNOW_TIMBER, HOUSE_SNOW_SLATE -> {
                boolean isSnowHouse = (pr.kind == PropKind.HOUSE_SNOW_TIMBER || pr.kind == PropKind.HOUSE_SNOW_SLATE);
                BufferedImage house = switch (pr.kind) {
                    case HOUSE_CLINIC -> atlas.houseClinic;
                    case HOUSE_TAVERN -> atlas.houseTavern;
                    case HOUSE_SNOW_TIMBER -> (veyrBarred && atlas.houseSnowTimberBarred != null) ? atlas.houseSnowTimberBarred : atlas.houseSnowTimber;
                    case HOUSE_SNOW_SLATE  -> (veyrBarred && atlas.houseSnowSlateBarred != null)  ? atlas.houseSnowSlateBarred  : atlas.houseSnowSlate;
                    default -> atlas.houseTimber;
                };
                int hw = tile * 5;
                int hh = tile * 4 + 28;
                g2.setColor(new Color(10, 10, 12, 104));
                g2.fillRect(px + 14, py + tile * 4 - 10, hw - 22, 18);
                // Warm amber window light spills on snow/cobble — extinguished when Veyr bars its shutters on Force runs!
                if (!(isSnowHouse && veyrBarred)) {
                    int spillAlpha = (pr.kind == PropKind.HOUSE_SNOW_SLATE) ? 26 : (isSnowHouse ? 38 : 34);
                    g2.setColor(new Color(246, 198, 114, spillAlpha));
                    g2.fillOval(px + 26, py + tile * 4 - 4, 62, 24);
                    g2.fillOval(px + hw - 88, py + tile * 4 - 4, 62, 24);
                }
                g2.drawImage(house, px, py - 24, hw, hh, null);
                // Real animated PVFX chimney smoke drifting softly over occupied lowland roofs!
                if (pr.kind == PropKind.HOUSE_CLINIC || pr.kind == PropKind.HOUSE_TIMBER || pr.kind == PropKind.HOUSE_TAVERN) {
                    int chimX = px + (pr.kind == PropKind.HOUSE_CLINIC ? 44 : hw - 44);
                    int chimY = py - 32;
                    atlas.vfx.drawLooping(g2, "chimney_smoke", chimX, chimY, 1.15f, timeSec + pr.col * 0.4f);
                }
            }
            case TAVERN_BAR -> {
                if (atlas.tavernBarCounter != null) {
                    g2.setColor(new Color(10, 8, 6, 108));
                    g2.fillRect(px + 4, py + 48, 144, 14);
                    g2.drawImage(atlas.tavernBarCounter, px, py + 2, 156, 64, null);
                    // Tiny flickering PVFX candle flame burning atop brass candlestick on bar counter!
                    atlas.vfx.drawLooping(g2, "candle_flame", px + 108, py + 11, 0.65f, timeSec);
                }
            }
            case BOTTLE_SHELF -> {
                if (atlas.bottleShelf != null) g2.drawImage(atlas.bottleShelf, px, py - 14, 112, 64, null);
            }
            case DINING_TABLE -> {
                if (atlas.diningTableSet != null) {
                    g2.setColor(new Color(10, 8, 6, 98));
                    g2.fillRect(px + 6, py + 34, 88, 14);
                    g2.drawImage(atlas.diningTableSet, px, py + 4, 100, 44, null);
                }
            }
            case CHECKERED_TABLE -> {
                if (atlas.checkeredTable != null) {
                    g2.setColor(new Color(10, 8, 6, 98));
                    g2.fillRect(px + 6, py + 46, 100, 14);
                    g2.drawImage(atlas.checkeredTable, px, py - 4, 114, 62, null);
                }
            }
            case ROUND_DINING_TABLE -> {
                if (atlas.roundDiningTable != null) {
                    g2.setColor(new Color(10, 8, 6, 98));
                    g2.fillOval(px + 6, py + 44, 78, 22);
                    g2.drawImage(atlas.roundDiningTable, px, py - 6, 92, 80, null);
                }
            }
            case STONE_FIREPLACE -> {
                // Bram's cottage keeps a cold unlit hearth (quiet penance); tavern/clinic/infirmary burn live embers!
                g2.setColor(new Color(10, 8, 6, 118));
                g2.fillOval(px + 10, py + 48, 48, 16);
                if (mapId == MapId.BRAM_HOME && atlas.coldHearth != null) {
                    g2.drawImage(atlas.coldHearth, px, py - 24, 68, 84, null);
                } else {
                    if (atlas.hearthChimney != null) g2.drawImage(atlas.hearthChimney, px + 16, py - 24, 36, 62, null);
                    BufferedImage sf = atlas.ironBrazierFrames[((int) (timeSec * 6)) % atlas.ironBrazierFrames.length];
                    g2.drawImage(sf, px + 10, py - 4, 48, 64, null);
                }
            }
            case APOTHECARY_DESK -> {
                if (atlas.apothecaryDesk != null) {
                    g2.setColor(new Color(10, 8, 6, 104));
                    g2.fillRect(px + 6, py + 44, 84, 14);
                    g2.drawImage(atlas.apothecaryDesk, px, py - 4, 96, 64, null);
                    atlas.vfx.drawLooping(g2, "candle_flame", px + 78, py + 6, 0.65f, timeSec + 0.5f);
                }
            }
            case POTION_TABLE -> {
                if (atlas.potionTable != null) {
                    g2.setColor(new Color(10, 8, 6, 96));
                    g2.fillRect(px + 6, py + 36, 40, 12);
                    g2.drawImage(atlas.potionTable, px + 4, py - 6, 44, 62, null);
                }
            }
            case HERB_CABINET -> {
                if (atlas.herbCabinet != null) {
                    g2.setColor(new Color(10, 8, 6, 102));
                    g2.fillRect(px + 4, py + 40, 68, 12);
                    g2.drawImage(atlas.herbCabinet, px, py - 24, 76, 80, null);
                }
            }
            case HERB_RACK -> {
                if (atlas.herbRack != null) g2.drawImage(atlas.herbRack, px, py - 18, 68, 68, null);
            }
            case HERB_BASKETS -> {
                BufferedImage hb = ((pr.col + pr.row) % 2 == 0 || atlas.herbBasket2 == null) ? atlas.herbBasket1 : atlas.herbBasket2;
                if (hb != null) {
                    g2.setColor(new Color(10, 8, 6, 90));
                    g2.fillOval(px + 4, py + 30, 40, 12);
                    g2.drawImage(hb, px + 2, py + 2, 44, 42, null);
                }
            }
            case WARDROBE -> {
                if (atlas.wardrobe != null) {
                    g2.setColor(new Color(10, 8, 6, 104));
                    g2.fillRect(px + 4, py + 40, 48, 12);
                    g2.drawImage(atlas.wardrobe, px + 2, py - 16, 52, 66, null);
                }
            }
            case NIGHTSTAND_LAMP -> {
                if (atlas.nightstandLamp != null) {
                    g2.setColor(new Color(10, 8, 6, 92));
                    g2.fillRect(px + 6, py + 36, 36, 10);
                    g2.drawImage(atlas.nightstandLamp, px + 4, py - 12, 42, 56, null);
                }
            }
            case ARMCHAIR -> {
                if (atlas.armchair != null) {
                    g2.setColor(new Color(10, 8, 6, 92));
                    g2.fillOval(px + 10, py + 34, 28, 10);
                    // Chairs on right side of room face inward (left) toward tables/hearths instead of staring at blank walls!
                    if (pr.col >= 8) {
                        g2.drawImage(atlas.armchair, px + 36, py + 2, -24, 40, null);
                    } else {
                        g2.drawImage(atlas.armchair, px + 12, py + 2, 24, 40, null);
                    }
                }
            }
            case WOODEN_CHEST -> {
                if (atlas.woodenChest != null) {
                    g2.setColor(new Color(10, 8, 6, 96));
                    g2.fillRect(px + 6, py + 32, 38, 10);
                    g2.drawImage(atlas.woodenChest, px + 4, py + 10, 40, 32, null);
                }
            }
            case WOOD_RAILING -> {
                if (atlas.woodRail != null) g2.drawImage(atlas.woodRail, px, py + 6, 144, 30, null);
            }
            case ARCH_DOOR -> {
                if (atlas.archDoor != null) g2.drawImage(atlas.archDoor, px + 4, py + 4, 40, 44, null);
            }
            case HANGING_HERBS -> {
                if (atlas.hangingHerbs != null) g2.drawImage(atlas.hangingHerbs, px + 10, py + 4, 32, 44, null);
            }
            case SWORD_RACK -> {
                BufferedImage sr = (emptyRack && atlas.emptySwordRack != null) ? atlas.emptySwordRack : atlas.swordRack;
                if (sr != null) {
                    g2.setColor(new Color(10, 8, 6, 92));
                    g2.fillRect(px + 6, py + 34, 42, 12);
                    g2.drawImage(sr, px + (emptyRack ? 6 : 0), py - 2, emptyRack ? 40 : 56, 52, null);
                }
            }
            case BOARD_GAME_TABLE -> {
                if (atlas.boardGameTable != null) {
                    g2.setColor(new Color(10, 8, 6, 102));
                    g2.fillOval(px + 12, py + 40, 80, 18);
                    g2.drawImage(atlas.boardGameTable, px - 4, py - 8, 104, 68, null);
                }
            }
            case INTERIOR_WINDOW -> {
                BufferedImage win = ((pr.col % 2 == 0) && atlas.curtainWindowRed != null)
                    ? atlas.curtainWindowRed : atlas.interiorWindow;
                if (win != null) g2.drawImage(win, px + 2, py + 4, 46, 44, null);
            }
            case WALL_PAINTING -> {
                if (atlas.wallPainting != null) g2.drawImage(atlas.wallPainting, px + 4, py + 12, 46, 32, null);
            }
            case WALL_CLOCK -> {
                if (atlas.wallClock != null) g2.drawImage(atlas.wallClock, px + 12, py + 14, 24, 26, null);
            }
            case POTTED_FLOWERS -> {
                if (atlas.pottedFlowers != null) {
                    g2.setColor(new Color(10, 8, 6, 86));
                    g2.fillOval(px + 12, py + 32, 24, 10);
                    g2.drawImage(atlas.pottedFlowers, px + 10, py + 4, 28, 36, null);
                }
            }
            case MEADOW_SHRUB -> {
                BufferedImage sh = ((pr.col + pr.row) % 2 == 0 || atlas.smallMeadowShrubAlt == null)
                    ? atlas.smallMeadowShrub : atlas.smallMeadowShrubAlt;
                if (sh != null) {
                    g2.setColor(new Color(22, 44, 20, 104));
                    g2.fillOval(px + 6, py + 28, 36, 14);
                    g2.drawImage(sh, px + 2, py, 44, 44, null);
                }
            }
            case LANTERN_POST -> {
                if (atlas.lanternPost != null) {
                    g2.setColor(new Color(10, 10, 12, 92));
                    g2.fillOval(px + 4, py + 32, 22, 10);
                    g2.drawImage(atlas.lanternPost, px + 4, py - 24, 42, 64, null);
                }
            }
            case SAWMILL -> {
                if (atlas.sawmillProp != null) {
                    g2.setColor(new Color(10, 8, 7, 86));
                    g2.fillRect(px + 8, py + 52, 108, 16);
                    g2.drawImage(atlas.sawmillProp, px + 6, py + 2, 112, 76, null);
                }
            }
            case WORKBENCH -> {
                if (atlas.workbenchProp != null) {
                    g2.setColor(new Color(10, 8, 7, 84));
                    g2.fillOval(px + 4, py + 32, 62, 14);
                    g2.drawImage(atlas.workbenchProp, px + 2, py - 6, 68, 56, null);
                }
            }
            case BARRELS -> {
                if (atlas.barrelCluster != null) {
                    g2.setColor(new Color(10, 8, 7, 78));
                    g2.fillOval(px + 4, py + 26, 74, 14);
                    g2.drawImage(atlas.barrelCluster, px, py + 4, 82, 34, null);
                }
            }
            case GARDEN_SCARECROW -> {
                if (atlas.gardenBox != null) {
                    g2.drawImage(atlas.gardenBox, px, py + 12, 68, 44, null);
                    g2.drawImage(atlas.gardenBox, px + 72, py + 12, 68, 44, null);
                }
                if (atlas.scarecrowProp != null) g2.drawImage(atlas.scarecrowProp, px + 46, py - 24, 44, 62, null);
            }
            case ROPE_BOLLARD -> {
                if (atlas.ropeBollard != null) {
                    g2.setColor(new Color(10, 9, 8, 78));
                    g2.fillRect(px + 4, py + 32, 76, 8);
                    g2.drawImage(atlas.ropeBollard, px, py + 6, 84, 34, null);
                }
            }
            case WOOD_STUMP -> {
                if (atlas.woodStumpAxe != null) {
                    g2.setColor(new Color(10, 8, 7, 82));
                    g2.fillOval(px + 6, py + 30, 38, 12);
                    g2.drawImage(atlas.woodStumpAxe, px, py - 2, 48, 52, null);
                }
            }
            case FIREWOOD_LOGS -> {
                if (atlas.firewoodLogs != null) {
                    g2.setColor(new Color(10, 8, 7, 78));
                    g2.fillOval(px + 4, py + 30, 44, 12);
                    g2.drawImage(atlas.firewoodLogs, px + 2, py + 14, 48, 22, null);
                    g2.drawImage(atlas.firewoodLogs, px + 4, py + 4, 44, 20, null);
                }
            }
            case BONFIRE -> {
                g2.setColor(new Color(10, 8, 7, 108));
                g2.fillOval(px + 4, py + 26, 40, 16);
                BufferedImage f = atlas.bonfireFrames[((int) (timeSec * 8)) % atlas.bonfireFrames.length];
                g2.drawImage(f, px + 4, py - 14, 40, 60, null);
            }
            case IRON_BRAZIER -> {
                g2.setColor(new Color(8, 9, 12, 118));
                g2.fillOval(px + 4, py + 28, 42, 16);
                BufferedImage f = atlas.ironBrazierFrames[((int) (timeSec * 6)) % atlas.ironBrazierFrames.length];
                g2.drawImage(f, px + 4, py - 16, 42, 62, null);
            }
            case COAL_CRATE -> {
                if (atlas.coalCrate != null) {
                    g2.setColor(new Color(10, 10, 12, 92));
                    g2.fillOval(px + 6, py + 30, 36, 12);
                    g2.drawImage(atlas.coalCrate, px + 8, py + 2, 34, 40, null);
                }
            }
            case COAL_PILE -> {
                if (atlas.coalPile != null) {
                    g2.setColor(new Color(10, 10, 12, 86));
                    g2.fillOval(px + 2, py + 28, 46, 14);
                    g2.drawImage(atlas.coalPile, px, py + 8, 50, 32, null);
                }
            }
            case GRAIN_SACKS -> {
                if (atlas.grainSacks != null) {
                    g2.setColor(new Color(10, 10, 12, 86));
                    g2.fillOval(px + 4, py + 30, 42, 12);
                    g2.drawImage(atlas.grainSacks, px + 2, py, 46, 46, null);
                }
            }
            case FARM_CRATES -> {
                if (atlas.farmCrates != null) {
                    g2.setColor(new Color(10, 10, 12, 88));
                    g2.fillOval(px + 4, py + 30, 44, 12);
                    g2.drawImage(atlas.farmCrates, px + 2, py, 48, 46, null);
                }
            }
            case HAY_PILE -> {
                if (atlas.hayPile != null) {
                    g2.setColor(new Color(10, 10, 12, 82));
                    g2.fillOval(px + 2, py + 28, 46, 12);
                    g2.drawImage(atlas.hayPile, px + 2, py + 12, 46, 28, null);
                    g2.drawImage(atlas.hayPile, px + 6, py + 2, 38, 24, null);
                }
            }
            case WOODEN_BENCH -> {
                if (atlas.woodenBench != null) {
                    g2.setColor(new Color(10, 10, 12, 82));
                    g2.fillOval(px + 4, py + 28, 54, 12);
                    g2.drawImage(atlas.woodenBench, px, py + 6, 62, 32, null);
                }
            }
            case FENCE_RAIL -> {
                if (atlas.fenceRail != null) {
                    g2.setColor(new Color(10, 10, 12, 74));
                    g2.fillRect(px + 4, py + 32, 40, 8);
                    g2.drawImage(atlas.fenceRail, px, py + 12, 48, 26, null);
                }
            }
            case WAR_MAP_TABLE -> {
                if (atlas.warMapTable != null) {
                    g2.setColor(new Color(8, 8, 10, 120));
                    g2.fillRect(px + 6, py + 58, 124, 18);
                    g2.drawImage(atlas.warMapTable, px, py, 136, 84, null);
                }
            }
            case BOOKSHELF -> {
                BufferedImage bs = atlas.tallBookshelf != null ? atlas.tallBookshelf : atlas.bookshelfProp;
                if (bs != null) {
                    g2.setColor(new Color(8, 8, 10, 105));
                    g2.fillRect(px + 4, py + 38, 44, 10);
                    g2.drawImage(bs, px + 2, py - 18, 48, 64, null);
                }
            }
            case CLINIC_BED -> {
                BufferedImage bed = atlas.cozyBed != null ? atlas.cozyBed : atlas.clinicBed;
                if (bed != null) {
                    g2.setColor(new Color(8, 8, 10, 102));
                    g2.fillRect(px + 6, py + 58, 42, 12);
                    g2.drawImage(bed, px + 4, py - 6, 46, 76, null);
                }
            }
            case IRON_CELL_BARS -> {
                if (atlas.ironCellBars != null) {
                    g2.drawImage(atlas.ironCellBars, px, py - 12, 48, 62, null);
                }
            }
            case BANNER_RED, BANNER_BLUE -> {
                BufferedImage b = (pr.kind == PropKind.BANNER_RED) ? atlas.bannerRed : atlas.bannerBlue;
                if (b != null) g2.drawImage(b, px + 12, py + 4, 24, 42, null);
            }
            case RUNE_PILLAR -> {
                if (atlas.runePillarBlue != null) {
                    g2.setColor(new Color(10, 16, 26, 118));
                    g2.fillOval(px + 4, py + 30, 42, 14);
                    g2.drawImage(atlas.runePillarBlue, px + 2, py - 24, 46, 70, null);
                }
            }
            case WINCH_LEVER -> {
                if (atlas.winchLever != null) {
                    g2.setColor(new Color(8, 10, 14, 110));
                    g2.fillOval(px + 6, py + 30, 36, 12);
                    g2.drawImage(atlas.winchLever, px + 4, py + 2, 42, 40, null);
                }
            }
            case STONE_WELL -> {
                BufferedImage well = onPaved && atlas.stoneWellCobble != null
                    ? atlas.stoneWellCobble
                    : ((alpine && atlas.stoneWellSnow != null) ? atlas.stoneWellSnow : atlas.stoneWell);
                if (well != null) {
                    g2.setColor(new Color(10, 10, 12, onPaved ? 114 : 102));
                    g2.fillOval(px + 8, py + 32, onPaved ? 42 : 52, 14);
                    g2.drawImage(well, px - 2, py - 10, 62, 62, null);
                }
            }
            case MARKET_STALL -> {
                if (atlas.marketStall != null) {
                    g2.setColor(new Color(10, 9, 8, 108));
                    g2.fillRect(px + 4, py + 44, 100, 16);
                    g2.drawImage(atlas.marketStall, px, py - 24, 108, 86, null);
                }
            }
            case FLOWER_BED -> {
                if (atlas.flowerBed != null) {
                    g2.setColor(new Color(10, 10, 10, 78));
                    g2.fillRect(px + 4, py + 36, 88, 10);
                    g2.drawImage(atlas.flowerBed, px, py, 96, 48, null);
                }
            }
            case BALUSTRADE -> {
                if (atlas.stoneBalustrade != null) {
                    // Flush directly along the upper stone retaining wall lip (ZERO awkward green grass gap!)
                    g2.setColor(new Color(10, 10, 12, 76));
                    g2.fillRect(px, py + 42, 48, 6);
                    g2.drawImage(atlas.stoneBalustrade, px, py + 20, 48, 28, null);
                }
            }
            default -> {}
        }
    }

    /**
     * Authentic Region-Grounded HD-2D Battle Stage for every Veyr encounter:
     *  - Gorge Bridge: Snowy cliffs, misty river, timber bridge rails, Voss's coal brazier & dry coal crate!
     *  - Veyr Granary: Snow-dusted village skyline, cobble & snow forecourt, grain sacks, ration watch-brazier!
     *  - Veyr Barracks: Stone parapet, red Kalt banners, stone courtyard, watch-brazier!
     *  - Sluice Bridge: Towering glacier gorge, glowing blue Frost-Weir runic pillars, upper iron winches, ZERO campfires!
     */
    public void renderBattleBackdrop(Graphics2D g2, MapId mapId, ParticleSystem particles,
                                     int w, int h, float timeSec, float coldness) {
        Color skyTop, skyMid;
        switch (mapId) {
            case GORGE_BRIDGE  -> { skyTop = new Color(22, 34, 48); skyMid = new Color(78, 98, 118); }
            case VEYR_GRANARY  -> { skyTop = new Color(26, 36, 50); skyMid = new Color(92, 108, 124); }
            case VEYR_BARRACKS -> { skyTop = new Color(18, 24, 34); skyMid = new Color(56, 68, 84); }
            case SLUICE_BRIDGE -> { skyTop = new Color(14, 24, 42); skyMid = new Color(72, 102, 134); }
            default            -> { skyTop = new Color(28, 36, 46); skyMid = new Color(96, 94, 82); }
        }
        g2.setPaint(new GradientPaint(0, 0, skyTop, 0, 350, skyMid));
        g2.fillRect(0, 0, w, 350);

        // Soft atmospheric Craftpix Pixel Clouds blended gently into sky horizon
        BufferedImage c1 = (mapId == MapId.LOWLAND_PIER) ? atlas.cloudWhite1
            : (mapId == MapId.SLUICE_BRIDGE ? atlas.cloudStorm1 : atlas.cloudGray1);
        BufferedImage c2 = (mapId == MapId.LOWLAND_PIER) ? atlas.cloudWhite2 : atlas.cloudGray2;
        Composite oldCloudComp = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, mapId == MapId.LOWLAND_PIER ? 0.34f : 0.24f));
        int drift1 = (int) ((timeSec * 7f) % (w + 340)) - 220;
        int drift2 = (int) ((timeSec * 4.5f + 560) % (w + 360)) - 220;
        if (c1 != null) g2.drawImage(c1, drift1, 28, 240, 108, null);
        if (c2 != null) g2.drawImage(c2, drift2, 54, 220, 120, null);
        g2.setComposite(oldCloudComp);

        // Layered snowy alpine glacier ridges
        g2.setColor(new Color(22, 30, 40, 185));
        Polygon farRidge = new Polygon(
            new int[]{0, 150, 370, 620, 890, 1130, w, w, 0},
            new int[]{270, 162, 224, 140, 212, 158, 230, 355, 355}, 9);
        g2.fillPolygon(farRidge);

        g2.setColor(new Color(30, 38, 48, 210));
        Polygon nearRidge = new Polygon(
            new int[]{0, 210, 480, 760, 1020, w, w, 0},
            new int[]{312, 242, 286, 232, 282, 248, 355, 355}, 8);
        g2.fillPolygon(nearRidge);

        // Region-specific grounded 4-plane midground architecture (ZERO floating cutouts!)
        int groundY = 342;
        if (mapId == MapId.SLUICE_BRIDGE) {
            // Solid dark glacier cliff walls on left & right anchoring the ice crags & sluice frame!
            g2.setColor(new Color(24, 34, 48));
            g2.fillPolygon(new Polygon(new int[]{0, 230, 196, 0}, new int[]{180, 238, groundY, groundY}, 4));
            g2.fillPolygon(new Polygon(new int[]{w, w - 230, w - 196, w}, new int[]{180, 238, groundY, groundY}, 4));
            drawFrostWeirGate(g2, w / 2, groundY - 6, timeSec);
            if (atlas.rockIce1 != null) {
                g2.drawImage(atlas.rockIce1, -18, groundY - 94, 168, 96, null);
                g2.drawImage(atlas.rockIce2 != null ? atlas.rockIce2 : atlas.rockIce1, w - 150, groundY - 92, 168, 94, null);
            }
            if (atlas.runePillarBlue != null) {
                g2.drawImage(atlas.runePillarBlue, 134, groundY - 122, 72, 128, null);
                g2.drawImage(atlas.runePillarBlue, w - 206, groundY - 122, 72, 128, null);
                g2.drawImage(runeFrostGlow, 170 - 110, groundY - 65 - 110, 220, 220, null);
                g2.drawImage(runeFrostGlow, w - 170 - 110, groundY - 65 - 110, 220, 220, null);
            }
        } else if (mapId == MapId.VEYR_BARRACKS) {
            // Fortified stone battlement wall + snow-dusted merlons + weapon racks + red Kalt banners!
            for (int x = 0; x < w; x += 48) {
                g2.drawImage(atlas.tiles[14], x, groundY - 90, 48, 48, null);
                g2.drawImage(atlas.tiles[14], x, groundY - 46, 48, 48, null);
            }
            g2.setColor(new Color(188, 202, 218, 175));
            for (int x = 16; x < w; x += 96) g2.fillRect(x, groundY - 94, 52, 6);
            if (atlas.bannerRed != null) {
                for (int bx = 140; bx < w - 120; bx += 260) g2.drawImage(atlas.bannerRed, bx, groundY - 78, 34, 62, null);
            }
            if (atlas.swordRack != null) {
                g2.drawImage(atlas.swordRack, 252, groundY - 52, 56, 52, null);
                g2.drawImage(atlas.swordRack, w - 312, groundY - 52, 56, 52, null);
            }
        } else if (mapId == MapId.VEYR_GRANARY) {
            for (int x = 0; x < w; x += 48) g2.drawImage(atlas.tiles[18], x, groundY - 44, 48, 48, null);
            for (int sx = w / 2 - 72; sx < w / 2 + 72; sx += 48) g2.drawImage(atlas.tiles[17], sx, groundY - 44, 48, 48, null);
            if (atlas.houseSnowTimber != null) g2.drawImage(atlas.houseSnowTimber, 46, 90, 232, 232, null);
            if (atlas.houseSnowSlate != null) g2.drawImage(atlas.houseSnowSlate, w - 284, 90, 232, 232, null);
            if (atlas.marketStall != null) g2.drawImage(atlas.marketStall, 312, 216, 126, 98, null);
            BufferedImage gWell = atlas.stoneWellCobble != null ? atlas.stoneWellCobble : atlas.stoneWellSnow;
            if (gWell != null) g2.drawImage(gWell, w - 414, 228, 72, 82, null);
            if (atlas.pineSnow != null) {
                g2.drawImage(atlas.pineSnow, 466, 100, 118, 206, null);
                g2.drawImage(atlas.pineSnow, w - 586, 100, 118, 206, null);
            }
        } else if (mapId == MapId.LOWLAND_PIER) {
            if (atlas.houseClinic != null) {
                g2.drawImage(atlas.houseClinic, 148, 126, 184, 184, null);
                atlas.vfx.drawLooping(g2, "chimney_smoke", 184, 112, 1.1f, timeSec);
            }
            if (atlas.houseTimber != null) {
                g2.drawImage(atlas.houseTimber, w - 332, 130, 184, 184, null);
                atlas.vfx.drawLooping(g2, "chimney_smoke", w - 186, 116, 1.1f, timeSec + 0.8f);
            }
            if (atlas.treeBirch1 != null) g2.drawImage(atlas.treeBirch1, 8, 106, 168, 212, null);
            if (atlas.treeFir1 != null) g2.drawImage(atlas.treeFir1, w - 142, 96, 124, 228, null);
            if (atlas.treeGold != null) g2.drawImage(atlas.treeGold, w / 2 - 74, 128, 148, 212, null);
            if (atlas.bushLush1 != null) g2.drawImage(atlas.bushLush1, 344, 252, 86, 74, null);
            if (atlas.bushBerry != null) g2.drawImage(atlas.bushBerry, w - 434, 252, 86, 74, null);
            for (int x = 0; x < w; x += 48) g2.drawImage(atlas.tiles[18], x, groundY - 38, 48, 40, null);
        } else {
            // FROZEN GORGE BRIDGE: Grounded opposite snowy cliff shelf -> shaded rock drop -> deep rushing gorge river!
            // 1. Solid far snowy embankment shelf (y = 258..294) + rocky cliff face dropping into river (y = 292..308)
            g2.setColor(new Color(142, 158, 174));
            g2.fillRect(0, 260, w, 34);
            g2.setPaint(new GradientPaint(0, 260, new Color(172, 188, 204), 0, 294, new Color(118, 134, 152)));
            g2.fillRect(0, 260, w, 34);
            g2.setColor(new Color(44, 54, 66));
            g2.fillRect(0, 292, w, 18);
            g2.setColor(new Color(28, 36, 46));
            for (int x = 0; x < w; x += 36) g2.drawLine(x, 292, x + 12, 310);

            // 2. Harmonized alpine pines, winter conifers, snowy crags & frost bushes ROOTED FIRMLY ON THE FAR BANK!
            if (atlas.treeWinterConifer1 != null) {
                g2.drawImage(atlas.treeWinterConifer1, 14, 92, 134, 198, null);
                g2.drawImage(atlas.treeWinterConifer2 != null ? atlas.treeWinterConifer2 : atlas.treeWinterConifer1, w - 152, 92, 134, 198, null);
            }
            if (atlas.pineSnow != null) {
                g2.drawImage(atlas.pineSnow, 160, 108, 114, 182, null);
                g2.drawImage(atlas.pineSnow, w - 278, 108, 114, 182, null);
            }
            if (atlas.rockSnow1 != null) {
                g2.drawImage(atlas.rockSnow1, 276, 204, 118, 84, null);
                g2.drawImage(atlas.rockSnow2 != null ? atlas.rockSnow2 : atlas.rockSnow1, w - 398, 206, 118, 82, null);
            }
            if (atlas.bushFrost1 != null) {
                g2.drawImage(atlas.bushFrost1, 388, 244, 58, 46, null);
                g2.drawImage(atlas.bushFrost2 != null ? atlas.bushFrost2 : atlas.bushFrost1, w - 452, 244, 58, 46, null);
            }
            // 3. Soft glacial gorge mist rising off the river below the opposite bank!
            g2.setPaint(new GradientPaint(0, 268, new Color(176, 196, 214, 0), 0, 312, new Color(156, 178, 198, 76)));
            g2.fillRect(0, 268, w, 44);
        }

        // Textured ground floor matching the exact location
        BufferedImage floorTile = switch (mapId) {
            case LOWLAND_PIER  -> atlas.tiles[15];
            case GORGE_BRIDGE  -> atlas.tiles[5];
            case VEYR_GRANARY  -> atlas.tiles[9];
            case VEYR_BARRACKS -> atlas.tiles[7];
            case SLUICE_BRIDGE -> atlas.tiles[3];
            default            -> atlas.tiles[1];
        };
        for (int y = groundY; y < h; y += 48) {
            for (int x = 0; x < w; x += 48) g2.drawImage(floorTile, x, y, 48, 48, null);
        }
        // Subtle snowdrift dusting along back edge of alpine bridges & courtyards (grounds floor into perspective!)
        if (mapId.alpine) {
            g2.setPaint(new GradientPaint(0, groundY, new Color(196, 214, 232, 72), 0, groundY + 26, new Color(196, 214, 232, 0)));
            g2.fillRect(0, groundY, w, 26);
        }
        g2.setPaint(new GradientPaint(0, groundY, new Color(16, 20, 28, 122), 0, groundY + 46, new Color(16, 20, 28, 0)));
        g2.fillRect(0, groundY, w, 46);
        g2.setPaint(new GradientPaint(0, h - 180, new Color(10, 12, 16, 0), 0, h, new Color(10, 12, 16, 224)));
        g2.fillRect(0, h - 180, w, 180);

        // Region-specific grounded architecture + foreground parapet depth framing!
        BufferedImage glow = (coldness >= 0.55f) ? coldLanternGlow : lanternGlow;
        BufferedImage brazier = atlas.ironBrazierFrames[((int) (timeSec * 6)) % atlas.ironBrazierFrames.length];
        float flick = 0.94f + 0.06f * (float) Math.sin(timeSec * 9.5);
        int gs = Math.round(255 * flick);

        if (mapId == MapId.GORGE_BRIDGE) {
            // Rushing icy river between far cliff face (308) and bridge rear edge (342)
            for (int x = 0; x < w; x += 48) g2.drawImage(atlas.tiles[2], x, groundY - 34, 48, 36, null);
            g2.setPaint(new GradientPaint(0, groundY - 34, new Color(16, 26, 38, 165), 0, groundY, new Color(16, 26, 38, 60)));
            g2.fillRect(0, groundY - 34, w, 34);
            // Continuous rear timber bridge railing + snow-capped rail top + deck curb beam
            g2.setColor(new Color(44, 32, 22)); g2.fillRect(0, groundY - 4, w, 8);
            g2.setColor(new Color(68, 50, 36)); g2.fillRect(0, groundY - 30, w, 8);
            g2.setColor(new Color(196, 212, 228, 165)); g2.fillRect(0, groundY - 31, w, 2); // snow line on handrail!
            for (int px = 36; px < w; px += 128) {
                g2.setColor(new Color(74, 54, 38)); g2.fillRect(px, groundY - 40, 14, 44);
                g2.setColor(new Color(38, 26, 18)); g2.drawRect(px, groundY - 40, 14, 44);
            }
            // Voss's cast-iron coal brazier right next to his dry coal crate tucked along rear bridge curb!
            g2.setColor(new Color(8, 9, 12, 138));
            g2.fillOval(98, groundY + 26, 56, 16);
            g2.drawImage(brazier, 98, groundY - 30, 54, 72, null);
            g2.drawImage(glow, 125 - gs / 2, groundY - 2 - gs / 2, gs, gs, null);
            if (atlas.coalCrate != null) {
                g2.setColor(new Color(8, 9, 12, 132));
                g2.fillOval(156, groundY + 28, 42, 12);
                g2.drawImage(atlas.coalCrate, 158, groundY - 4, 38, 44, null);
            }
            // Foreground wooden bridge south parapet rail & heavy timber beams (creates true narrow-bridge 3D depth!)
            g2.setColor(new Color(22, 16, 12, 228));
            g2.fillRect(0, h - 102, w, 102);
            g2.setColor(new Color(52, 38, 26));
            g2.fillRect(0, h - 106, w, 10);
            g2.setColor(new Color(172, 190, 208, 120));
            g2.fillRect(0, h - 107, w, 2);
            for (int px = 18; px < w; px += 196) {
                g2.setColor(new Color(34, 24, 18));
                g2.fillRect(px, h - 122, 20, 122);
            }
        } else if (mapId == MapId.VEYR_GRANARY) {
            g2.setColor(new Color(8, 9, 12, 138));
            g2.fillOval(112, groundY + 30, 54, 16);
            g2.drawImage(brazier, 112, groundY - 26, 54, 72, null);
            g2.drawImage(glow, 139 - gs / 2, groundY + 2 - gs / 2, gs, gs, null);
            if (atlas.lanternPost != null) g2.drawImage(atlas.lanternPost, w - 176, groundY - 40, 48, 72, null);
            g2.drawImage(glow, w - 152 - gs / 2, groundY + 4 - gs / 2, gs, gs, null);
            g2.setColor(new Color(18, 20, 24, 218));
            g2.fillRect(0, h - 92, w, 92);
            g2.setColor(new Color(74, 80, 88, 160));
            g2.fillRect(0, h - 94, w, 4);
        } else if (mapId == MapId.VEYR_BARRACKS) {
            g2.setColor(new Color(8, 9, 12, 138));
            g2.fillOval(116, groundY + 30, 54, 16);
            g2.drawImage(brazier, 116, groundY - 26, 54, 72, null);
            g2.drawImage(glow, 143 - gs / 2, groundY + 2 - gs / 2, gs, gs, null);
            g2.setColor(new Color(16, 18, 22, 218));
            g2.fillRect(0, h - 92, w, 92);
        } else if (mapId == MapId.SLUICE_BRIDGE) {
            g2.setColor(new Color(52, 66, 84)); g2.fillRect(0, groundY - 26, w, 6);
            for (int px = 48; px < w; px += 140) {
                g2.setColor(new Color(62, 76, 94)); g2.fillRect(px, groundY - 36, 10, 40);
            }
            if (atlas.winchLever != null) {
                g2.drawImage(atlas.winchLever, 196, groundY - 40, 56, 48, null);
                g2.drawImage(atlas.winchLever, w - 252, groundY - 40, 56, 48, null);
            }
            // Foreground iron catwalk edge rail framing Sluice Bridge chasm!
            g2.setColor(new Color(14, 18, 26, 228));
            g2.fillRect(0, h - 98, w, 98);
            g2.setColor(new Color(58, 74, 94));
            g2.fillRect(0, h - 102, w, 8);
            for (int px = 28; px < w; px += 196) {
                g2.setColor(new Color(32, 42, 56));
                g2.fillRect(px, h - 118, 16, 118);
            }
        } else if (mapId == MapId.LOWLAND_PIER) {
            // Diagonal golden-hour meadow sunbeams + soft swaying foreground grass silhouettes!
            Composite old = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.09f));
            g2.setColor(new Color(255, 232, 180));
            g2.fillPolygon(new Polygon(new int[]{340, 460, 680, 540}, new int[]{0, 0, h, h}, 4));
            g2.setComposite(old);
            if (atlas.tallGrassTuft != null) {
                for (int gx = 0; gx < w; gx += 92) {
                    int sway = Math.round((float) Math.sin(timeSec * 2.8 + gx * 0.05) * 3f);
                    g2.drawImage(atlas.tallGrassTuft, gx + sway, h - 42, 76, 46, null);
                }
            }
        }

        // Coldness shift overlay when Bram leans on violence
        if (coldness > 0.05f) {
            g2.setColor(new Color(34, 52, 76, Math.min(76, Math.round(coldness * 72))));
            g2.fillRect(0, 0, w, h);
        }

        particles.draw(g2, 0.36f, false, mapId.alpine);

        g2.setPaint(new GradientPaint(0, 0, new Color(10, 12, 16, 184), 0, 108, new Color(10, 12, 16, 0)));
        g2.fillRect(0, 0, w, 108);
    }

    private void drawFrostWeirGate(Graphics2D g2, int cx, int baseY, float timeSec) {
        // Massive dark iron mountain-engineering sluice frame & runic frost veins
        g2.setColor(new Color(34, 42, 54));
        g2.fillRect(cx - 128, baseY - 210, 24, 210);
        g2.fillRect(cx + 104, baseY - 210, 24, 210);
        g2.fillRect(cx - 144, baseY - 224, 288, 26);
        g2.setColor(new Color(20, 26, 34));
        g2.drawRect(cx - 128, baseY - 210, 24, 210);
        g2.drawRect(cx + 104, baseY - 210, 24, 210);
        g2.drawRect(cx - 144, baseY - 224, 288, 26);

        // Heavy vertical sluice portcullis bars & glowing frost-rune lock slots (3 iron ward key seals!)
        for (int bx = cx - 92; bx <= cx + 92; bx += 26) {
            g2.setColor(new Color(48, 60, 76));
            g2.fillRect(bx - 3, baseY - 196, 6, 196);
        }
        float glow = 0.65f + 0.35f * (float) Math.sin(timeSec * 2.8);
        Color runeCol = new Color(128, 206, 255, Math.round(135 + glow * 95));
        g2.setColor(runeCol);
        g2.fillRect(cx - 64, baseY - 214, 18, 8);
        g2.fillRect(cx - 9, baseY - 214, 18, 8);
        g2.fillRect(cx + 46, baseY - 214, 18, 8);
    }

    private void drawSavePedestal(Graphics2D g2, int sx, int sy, int tile, boolean near, float timeSec) {
        int cx = sx + tile / 2;
        g2.setColor(new Color(10, 9, 8, 118));
        g2.fillOval(sx + 6, sy + 30, 36, 14);
        if (atlas.savePedestal != null) {
            g2.drawImage(atlas.savePedestal, sx, sy - 16, 48, 64, null);
        }
        // Subtle floating warm quill-light diamond above open Save Book
        int bob = Math.round((float) Math.sin(timeSec * 4.2) * 3f);
        Theme.drawDiamond(g2, cx, sy - 20 + bob, near ? 5 : 4, near ? Theme.IVORY : Theme.GOLD);
    }

    private void drawNaturalWaypoint(Graphics2D g2, int wx, int wy, int tile, Waypoint wp, boolean near, float timeSec, boolean interior) {
        int cx = wx + tile / 2;
        int cy = wy + tile / 2;
        boolean isBuildingDoor = (wp.targetMap != null && wp.targetMap.interiorRoom && wp.targetMap != MapId.VEYR_KEEP);
        boolean isInteriorExit = interior && wp.label.contains("(EXIT)");

        float pulse = 0.88f + 0.12f * (float) Math.sin(timeSec * 3.0);
        int gs = Math.round((isBuildingDoor || isInteriorExit ? 96 : 125) * pulse);
        g2.drawImage(lanternGlow, cx - gs / 2, cy - gs / 2, gs, gs, null);

        if (isBuildingDoor || isInteriorExit) {
            // Warm woven threshold welcome mat (NEVER a wooden road signpost in front of a house door!)
            g2.setColor(new Color(72, 48, 30, 210));
            g2.fillRect(wx + 6, wy + 14, 36, 22);
            g2.setColor(near ? Theme.GOLD : Theme.GOLD_DIM);
            g2.drawRect(wx + 6, wy + 14, 36, 22);
            g2.setColor(new Color(142, 104, 64));
            g2.fillRect(wx + 10, wy + 18, 28, 14);
        } else if (wp.targetMap != null && (wp.targetMap == MapId.VEYR_KEEP || wp.targetMap == MapId.SLUICE_BRIDGE
                || (interior && wp.targetMap == MapId.VEYR_BARRACKS)) && atlas.stoneArchGate != null) {
            g2.drawImage(atlas.stoneArchGate, wx - 4, wy - 24, 56, 72, null);
        } else {
            g2.setColor(new Color(10, 8, 7, 108));
            g2.fillOval(cx - 14, cy + 12, 28, 10);
            g2.setColor(new Color(74, 54, 38));
            g2.fillRect(cx - 3, cy - 22, 6, 38);
            g2.setColor(new Color(44, 32, 22));
            g2.drawRect(cx - 3, cy - 22, 6, 38);
            Polygon board = new Polygon(
                new int[]{cx - 18, cx + 14, cx + 22, cx + 14, cx - 18},
                new int[]{cy - 18, cy - 18, cy - 11, cy - 4, cy - 4}, 5);
            g2.setColor(new Color(118, 88, 58));
            g2.fillPolygon(board);
            g2.setColor(new Color(52, 38, 26));
            g2.drawPolygon(board);
            g2.setColor(new Color(56, 48, 42));
            g2.drawLine(cx - 12, cy - 4, cx - 12, cy + 3);
            g2.setColor(new Color(252, 208, 112));
            g2.fillRect(cx - 15, cy + 3, 6, 8);
            g2.setColor(new Color(62, 48, 34));
            g2.drawRect(cx - 15, cy + 3, 6, 8);
        }

        int bob = Math.round((float) Math.sin(timeSec * 5.0) * 3f);
        int ay = wy - (near ? 24 : 18) + bob;
        Polygon arrow = new Polygon(new int[]{cx - 7, cx + 7, cx}, new int[]{ay, ay, ay + 7}, 3);
        g2.setColor(near ? Theme.IVORY : new Color(235, 224, 198, 145));
        g2.fillPolygon(arrow);
    }

    private BufferedImage selectPlayerWalkKey(Player p) {
        // Return right-facing sequence for LEFT/RIGHT because ChibiRig60.drawElasticPose applies smooth facingScaleX!
        BufferedImage[] arr = switch (p.direction) {
            case UP -> atlas.playerWalkUp;
            case LEFT, RIGHT -> atlas.playerWalkRight;
            default -> atlas.playerWalkDown;
        };
        int idx = Math.floorMod((int) (p.walkRad / (Math.PI * 0.25)), arr.length);
        return arr[idx];
    }

    private BufferedImage selectPlayerOverworldFrame(Player p, float timeSec) {
        BufferedImage[] arr = switch (p.direction) {
            case UP -> p.moving ? atlas.playerWalkUp : atlas.playerIdleUp;
            case LEFT -> p.moving ? atlas.playerWalkLeft : atlas.playerIdleLeft;
            case RIGHT -> p.moving ? atlas.playerWalkRight : atlas.playerIdleRight;
            default -> p.moving ? atlas.playerWalkDown : atlas.playerIdleDown;
        };
        int idx = p.moving ? Math.floorMod((int) p.walkPhase, arr.length) : Math.floorMod((int) (timeSec * 6.0f), arr.length);
        return arr[idx];
    }

    private void drawShadow(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(new Color(8, 8, 7, 118));
        g2.fillOval(x, y, w, h);
    }
}
