package world;

import entity.Direction;
import entity.NPC;
import java.awt.Color;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

public final class GameMap {
    public enum PropKind {
        TREE_OAK_GOLD,
        TREE_OAK_RUST,
        TREE_BIRCH,
        TREE_FIR,
        TREE_WINTER_CONIFER,
        TREE_PINE_ALPINE,
        TREE_PINE_SNOW,
        TREE_PINE_DEAD,
        ROCK_TALL,
        ROCK_WIDE,
        ROCK_SNOW,
        ROCK_ICE,
        ROCK_MOSS,
        MOSS_LOG,
        BUSH_LUSH,
        BUSH_BERRY,
        BUSH_FROST,
        HOUSE_TIMBER,
        HOUSE_CLINIC,
        HOUSE_TAVERN,
        HOUSE_SNOW_TIMBER,
        HOUSE_SNOW_SLATE,
        LANTERN_POST,
        SAWMILL,
        WORKBENCH,
        BARRELS,
        GARDEN_SCARECROW,
        ROPE_BOLLARD,
        WOOD_STUMP,
        FIREWOOD_LOGS,
        BONFIRE,
        IRON_BRAZIER,
        COAL_CRATE,
        COAL_PILE,
        GRAIN_SACKS,
        FARM_CRATES,
        HAY_PILE,
        WOODEN_BENCH,
        FENCE_RAIL,
        WAR_MAP_TABLE,
        BOOKSHELF,
        CLINIC_BED,
        IRON_CELL_BARS,
        BANNER_RED,
        BANNER_BLUE,
        RUNE_PILLAR,
        WINCH_LEVER,
        STONE_WELL,
        MARKET_STALL,
        FLOWER_BED,
        BALUSTRADE,
        TAVERN_BAR,
        BOTTLE_SHELF,
        DINING_TABLE,
        CHECKERED_TABLE,
        ROUND_DINING_TABLE,
        STONE_FIREPLACE,
        APOTHECARY_DESK,
        POTION_TABLE,
        HERB_CABINET,
        HERB_RACK,
        HERB_BASKETS,
        HANGING_HERBS,
        SWORD_RACK,
        BOARD_GAME_TABLE,
        WARDROBE,
        NIGHTSTAND_LAMP,
        ARMCHAIR,
        WOODEN_CHEST,
        WOOD_STAIRS,
        WOOD_RAILING,
        ARCH_DOOR,
        INTERIOR_WINDOW,
        WALL_PAINTING,
        WALL_CLOCK,
        POTTED_FLOWERS,
        RUG_BRAIDED,
        RUG_CRIMSON_OVAL,
        RUG_CREAM_OVAL,
        RUG_AMBER,
        RUG_PLUM_OVAL,
        RUG_FRINGE_RED,
        MEADOW_SHRUB,
        FROST_PATCH // flat ground decal (non-solid)
    }

    public static final class WorldProp {
        public final int col;
        public final int row;
        public final PropKind kind;
        public final Rectangle solidBox;
        public final int sortY;

        public WorldProp(int col, int row, PropKind kind, Rectangle solidBox, int sortY) {
            this.col = col;
            this.row = row;
            this.kind = kind;
            this.solidBox = solidBox;
            this.sortY = sortY;
        }

        public boolean emitsWarmLight() {
            return kind == PropKind.BONFIRE || kind == PropKind.IRON_BRAZIER
                || kind == PropKind.LANTERN_POST || kind == PropKind.HOUSE_TIMBER
                || kind == PropKind.HOUSE_CLINIC || kind == PropKind.HOUSE_TAVERN
                || kind == PropKind.HOUSE_SNOW_TIMBER || kind == PropKind.HOUSE_SNOW_SLATE
                || kind == PropKind.MARKET_STALL || kind == PropKind.STONE_FIREPLACE
                || kind == PropKind.TAVERN_BAR || kind == PropKind.NIGHTSTAND_LAMP
                || kind == PropKind.APOTHECARY_DESK;
        }

        public boolean emitsFrostLight() {
            return kind == PropKind.RUNE_PILLAR;
        }
    }

    public static final class SavePoint {
        public final int col;
        public final int row;
        public final String label;
        public SavePoint(int col, int row, String label) {
            this.col = col;
            this.row = row;
            this.label = label;
        }
    }

    public static final class WorldClue {
        public final String id;
        public final int col, row;
        public final String title;
        public final String inspectText;
        public final String journalSummary;

        public WorldClue(String id, int col, int row, String title, String inspectText, String journalSummary) {
            this.id = id;
            this.col = col;
            this.row = row;
            this.title = title;
            this.inspectText = inspectText;
            this.journalSummary = journalSummary;
        }
    }

    public final MapId id;
    public final int cols;
    public final int rows;
    public final int[][] tiles;
    public final int spawnCol;
    public final int spawnRow;
    public final String atmosphericLine;
    public final List<Waypoint> waypoints = new ArrayList<>();
    public final List<SavePoint> savePoints = new ArrayList<>();
    public final List<NPC> npcs = new ArrayList<>();
    public final List<WorldClue> clues = new ArrayList<>();
    public final List<WorldProp> props = new ArrayList<>();
    public final List<Rectangle> solidBoxes = new ArrayList<>();
    private final boolean[][] decalBlocked;

    public final Color ambientTint;
    public final float fogDensity;
    public final Color skyTop;
    public final Color skyBottom;
    public final boolean interior;

    public GameMap(MapId id, int cols, int rows, int spawnCol, int spawnRow, String atmosphericLine,
                   Color ambientTint, float fogDensity, Color skyTop, Color skyBottom, boolean interior) {
        this.id = id;
        this.cols = cols;
        this.rows = rows;
        this.tiles = new int[cols][rows];
        this.decalBlocked = new boolean[cols][rows];
        this.spawnCol = spawnCol;
        this.spawnRow = spawnRow;
        this.atmosphericLine = atmosphericLine;
        this.ambientTint = ambientTint;
        this.fogDensity = fogDensity;
        this.skyTop = skyTop;
        this.skyBottom = skyBottom;
        this.interior = interior;
    }

    /**
     * Adds a travel signpost waypoint AND registers a solid collision box on the wooden sign post
     * so Bram walks cleanly up to the sign to interact instead of clipping through it!
     */
    public void addWaypoint(Waypoint wp) {
        waypoints.add(wp);
        int t = MapFactory.TILE;
        // Outdoor road signposts are solid wooden posts; building doorways & Keep arches stay walkable thresholds!
        boolean isDoorOrArch = interior || (wp.targetMap != null && (wp.targetMap.interiorRoom
            || wp.targetMap == MapId.VEYR_KEEP || wp.targetMap == MapId.SLUICE_BRIDGE));
        if (!isDoorOrArch) {
            Rectangle wb = new Rectangle(wp.col * t + 12, wp.row * t + 18, 24, 22);
            solidBoxes.add(wb);
            markDecalBlockedBox(wb);
        } else if (wp.col >= 0 && wp.col < cols && wp.row >= 0 && wp.row < rows) {
            decalBlocked[wp.col][wp.row] = true;
        }
    }

    /**
     * Adds an illuminated medieval Save Ledger pedestal with a solid stone base (cannot walk through!).
     */
    public void addSavePoint(int col, int row, String label) {
        savePoints.add(new SavePoint(col, row, label));
        int t = MapFactory.TILE;
        // Solid stone plinth bottom = row * 48 + 42 (matches HD2DRenderer SavePoint sortY 1:1!)
        Rectangle sb = new Rectangle(col * t + 8, row * t + 16, 32, 26);
        solidBoxes.add(sb);
        markDecalBlockedBox(sb);
    }

    public void addProp(int col, int row, PropKind kind) {
        int t = MapFactory.TILE;
        int wx = col * t;
        int wy = row * t;
        Rectangle box;
        int sortY;

        switch (kind) {
            case HOUSE_TIMBER, HOUSE_CLINIC, HOUSE_TAVERN, HOUSE_SNOW_TIMBER, HOUSE_SNOW_SLATE -> {
                box = new Rectangle(wx + 16, wy + t + 14, t * 5 - 32, t * 3 - 22);
                sortY = wy + t * 4 - 4;
            }
            case TAVERN_BAR -> {
                box = new Rectangle(wx + 6, wy + 12, 132, 42);
                sortY = wy + 54;
            }
            case BOTTLE_SHELF, HERB_RACK, HERB_CABINET -> {
                box = new Rectangle(wx + 6, wy + 10, 62, 34);
                sortY = wy + 46;
            }
            case DINING_TABLE -> {
                box = new Rectangle(wx + 6, wy + 12, 84, 34);
                sortY = wy + 48;
            }
            case CHECKERED_TABLE -> {
                box = new Rectangle(wx + 6, wy + 10, 96, 48);
                sortY = wy + 58;
            }
            case ROUND_DINING_TABLE -> {
                box = new Rectangle(wx + 6, wy + 12, 76, 52);
                sortY = wy + 64;
            }
            case STONE_FIREPLACE -> {
                box = new Rectangle(wx + 8, wy + 12, 52, 46);
                sortY = wy + 58;
            }
            case APOTHECARY_DESK -> {
                box = new Rectangle(wx + 6, wy + 12, 84, 42);
                sortY = wy + 54;
            }
            case POTION_TABLE, SWORD_RACK, NIGHTSTAND_LAMP, HERB_BASKETS -> {
                box = new Rectangle(wx + 6, wy + 14, 40, 30);
                sortY = wy + 46;
            }
            case WARDROBE -> {
                box = new Rectangle(wx + 4, wy + 10, 44, 38);
                sortY = wy + 50;
            }
            case ARMCHAIR, WOODEN_CHEST -> {
                box = new Rectangle(wx + 8, wy + 14, 32, 28);
                sortY = wy + 44;
            }
            case WOOD_STAIRS -> {
                box = null; // walkable stairs!
                sortY = wy + 4;
            }
            case WOOD_RAILING -> {
                box = new Rectangle(wx + 2, wy + 16, 128, 20);
                sortY = wy + 38;
            }
            case ARCH_DOOR -> {
                box = null; // wall archway above exit!
                sortY = wy + 14;
            }
            case BOARD_GAME_TABLE -> {
                box = new Rectangle(wx + 8, wy + 12, 84, 42);
                sortY = wy + 54;
            }
            case INTERIOR_WINDOW, WALL_PAINTING, WALL_CLOCK, HANGING_HERBS -> {
                box = null; // mounted flush on upper plaster wall
                sortY = wy + 12;
            }
            case RUG_BRAIDED, RUG_CRIMSON_OVAL, RUG_CREAM_OVAL, RUG_AMBER, RUG_PLUM_OVAL, RUG_FRINGE_RED -> {
                box = null; // walkable floor rug drawn in ground pass!
                sortY = wy;
            }
            case POTTED_FLOWERS -> {
                box = new Rectangle(wx + 12, wy + 18, 24, 22);
                sortY = wy + 42;
            }
            case MEADOW_SHRUB, BUSH_LUSH, BUSH_BERRY, BUSH_FROST -> {
                box = new Rectangle(wx + 10, wy + 18, 30, 22);
                sortY = wy + 42;
            }
            case TREE_OAK_GOLD, TREE_OAK_RUST, TREE_BIRCH, TREE_FIR, TREE_WINTER_CONIFER, TREE_PINE_ALPINE, TREE_PINE_SNOW, TREE_PINE_DEAD -> {
                box = new Rectangle(wx + 10, wy + 16, 28, 26);
                sortY = wy + t - 4;
            }
            case ROCK_TALL, ROCK_WIDE, ROCK_SNOW, ROCK_ICE, ROCK_MOSS -> {
                box = new Rectangle(wx + 6, wy + 12, 40, 30);
                sortY = wy + t - 4;
            }
            case MOSS_LOG -> {
                box = new Rectangle(wx + 4, wy + 18, 48, 22);
                sortY = wy + 42;
            }
            case BONFIRE, IRON_BRAZIER -> {
                box = new Rectangle(wx + 6, wy + 10, 36, 32);
                sortY = wy + t - 4;
            }
            case LANTERN_POST -> {
                box = new Rectangle(wx + 14, wy + 18, 20, 22);
                sortY = wy + t - 6;
            }
            case SAWMILL -> {
                box = new Rectangle(wx + 8, wy + 8, 108, 62);
                sortY = wy + 72;
            }
            case WORKBENCH -> {
                box = new Rectangle(wx + 4, wy + 12, 62, 34);
                sortY = wy + t - 2;
            }
            case BARRELS -> {
                box = new Rectangle(wx + 4, wy + 12, 74, 28);
                sortY = wy + 40;
            }
            case GARDEN_SCARECROW -> {
                box = new Rectangle(wx + 2, wy + 14, 136, 40);
                sortY = wy + 54;
            }
            case ROPE_BOLLARD -> {
                box = new Rectangle(wx + 4, wy + 16, 78, 22);
                sortY = wy + 40;
            }
            case WOOD_STUMP -> {
                box = new Rectangle(wx + 8, wy + 16, 32, 26);
                sortY = wy + 44;
            }
            case FIREWOOD_LOGS -> {
                box = new Rectangle(wx + 4, wy + 18, 44, 22);
                sortY = wy + 42;
            }
            case COAL_CRATE, GRAIN_SACKS, FARM_CRATES -> {
                box = new Rectangle(wx + 4, wy + 12, 42, 32);
                sortY = wy + 44;
            }
            case COAL_PILE, HAY_PILE -> {
                box = new Rectangle(wx + 4, wy + 16, 44, 24);
                sortY = wy + 42;
            }
            case WOODEN_BENCH -> {
                box = new Rectangle(wx + 4, wy + 16, 56, 22);
                sortY = wy + 40;
            }
            case FENCE_RAIL, BALUSTRADE -> {
                box = new Rectangle(wx + 2, wy + 18, 44, 22);
                sortY = wy + 42;
            }
            case STONE_WELL -> {
                box = new Rectangle(wx + 6, wy + 12, 48, 36);
                sortY = wy + 48;
            }
            case MARKET_STALL -> {
                box = new Rectangle(wx + 6, wy + 14, 96, 44);
                sortY = wy + 58;
            }
            case FLOWER_BED -> {
                box = new Rectangle(wx + 4, wy + 10, 88, 32);
                sortY = wy + 42;
            }
            case WAR_MAP_TABLE -> {
                box = new Rectangle(wx + 4, wy + 8, 128, 66);
                sortY = wy + 76;
            }
            case BOOKSHELF -> {
                box = new Rectangle(wx + 6, wy + 8, 36, 38);
                sortY = wy + 46;
            }
            case CLINIC_BED -> {
                box = new Rectangle(wx + 6, wy + 6, 42, 62);
                sortY = wy + 70;
            }
            case IRON_CELL_BARS -> {
                box = new Rectangle(wx + 2, wy + 4, 44, 44);
                sortY = wy + 48;
            }
            case BANNER_RED, BANNER_BLUE -> {
                box = null;
                sortY = wy + 18;
            }
            case RUNE_PILLAR -> {
                box = new Rectangle(wx + 6, wy + 10, 36, 36);
                sortY = wy + 46;
            }
            case WINCH_LEVER -> {
                box = new Rectangle(wx + 6, wy + 14, 36, 28);
                sortY = wy + 44;
            }
            case FROST_PATCH -> {
                box = null;
                sortY = wy;
            }
            default -> {
                box = new Rectangle(wx + 8, wy + 12, 32, 30);
                sortY = wy + t - 4;
            }
        }

        props.add(new WorldProp(col, row, kind, box, sortY));
        if (box != null) {
            solidBoxes.add(box);
            markDecalBlockedBox(box);
        }
    }

    private void markDecalBlockedBox(Rectangle box) {
        int t = MapFactory.TILE;
        int c0 = Math.max(0, Math.floorDiv(box.x - 4, t));
        int c1 = Math.min(cols - 1, Math.floorDiv(box.x + box.width + 4, t));
        int r0 = Math.max(0, Math.floorDiv(box.y - 4, t));
        int r1 = Math.min(rows - 1, Math.floorDiv(box.y + box.height + 4, t));
        for (int c = c0; c <= c1; c++) {
            for (int r = r0; r <= r1; r++) {
                decalBlocked[c][r] = true;
            }
        }
    }

    public boolean isDecalBlocked(int col, int row) {
        if (col < 0 || row < 0 || col >= cols || row >= rows) return true;
        return decalBlocked[col][row];
    }

    public boolean hasWarmFire() {
        for (WorldProp p : props) {
            if (p.kind == PropKind.BONFIRE || p.kind == PropKind.IRON_BRAZIER) return true;
        }
        return false;
    }

    public boolean isSolid(int col, int row) {
        if (col < 0 || row < 0 || col >= cols || row >= rows) return true;
        int t = tiles[col][row];
        return t == 2 || t == 4 || t == 6 || t == 8 || t == 14 || t == 18 || t == 20;
    }

    public boolean isWildBrush(int col, int row) {
        if (col < 0 || row < 0 || col >= cols || row >= rows) return false;
        int t = tiles[col][row];
        return t == 15 || t == 16;
    }

    public boolean intersectsSolidProp(Rectangle box) {
        for (Rectangle r : solidBoxes) {
            if (box.intersects(r)) return true;
        }
        return false;
    }

    public Waypoint findNearbyWaypoint(int playerCol, int playerRow) {
        return findNearbyWaypoint(playerCol, playerRow, null);
    }

    /**
     * Directional doorway check prevents exiting a building onto an adjacent porch tile
     * from immediately showing or bouncing back into the door unless standing ON the mat
     * or turned toward the threshold.
     */
    public Waypoint findNearbyWaypoint(int playerCol, int playerRow, Direction facing) {
        for (Waypoint w : waypoints) {
            int dx = w.col - playerCol;
            int dy = w.row - playerRow;
            if (Math.abs(dx) > 1 || Math.abs(dy) > 1) continue;
            boolean isDoorMat = interior || (w.targetMap != null && w.targetMap.interiorRoom && w.targetMap != MapId.VEYR_KEEP);
            if (!isDoorMat || facing == null) return w;
            if (dx == 0 && dy == 0) return w;
            if (Math.abs(dx) + Math.abs(dy) == 1) {
                boolean toward = (facing == Direction.UP && dy < 0)
                    || (facing == Direction.DOWN && dy > 0)
                    || (facing == Direction.LEFT && dx < 0)
                    || (facing == Direction.RIGHT && dx > 0);
                if (toward) return w;
            }
        }
        return null;
    }

    public SavePoint findNearbySavePoint(int playerCol, int playerRow) {
        for (SavePoint s : savePoints) {
            if (Math.abs(s.col - playerCol) <= 1 && Math.abs(s.row - playerRow) <= 1) return s;
        }
        return null;
    }

    public WorldClue findNearbyClue(int playerCol, int playerRow) {
        for (WorldClue c : clues) {
            if (Math.abs(c.col - playerCol) <= 1 && Math.abs(c.row - playerRow) <= 1) return c;
        }
        return null;
    }
}
