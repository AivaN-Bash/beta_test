package world;

import entity.NPC;
import java.awt.Color;
import java.util.EnumMap;
import java.util.Map;
import world.GameMap.PropKind;

/**
 * Constructs all 6 interconnected locations of THE LEDGER OF VEYR:
 *  - Tiered Octopath-style medieval village & alpine city plazas (retaining walls, stone stairs, wells, stalls, flowerbeds)
 *  - Solid illuminated Save Ledger pedestals & solid travel signposts
 *  - Clearly marked Tall Grass / Frost-Brush XP farming fields on outskirts (never interrupting safe town plazas!)
 *  - Diegetic placement where every campfire/brazier & object has a clear survival reason to exist
 */
public final class MapFactory {
    public static final int TILE = 48;

    public static Map<MapId, GameMap> createAllMaps() {
        Map<MapId, GameMap> maps = new EnumMap<>(MapId.class);
        maps.put(MapId.LOWLAND_PIER, buildLowlandPier());
        maps.put(MapId.RIVERSIDE_TAVERN, buildRiversideTavern());
        maps.put(MapId.HANA_CLINIC, buildHanaClinic());
        maps.put(MapId.BRAM_HOME, buildBramHome());
        maps.put(MapId.GORGE_BRIDGE, buildGorgeBridge());
        maps.put(MapId.VEYR_GRANARY, buildVeyrGranary());
        maps.put(MapId.VEYR_BARRACKS, buildVeyrBarracks());
        maps.put(MapId.VEYR_KEEP, buildVeyrKeep());
        maps.put(MapId.SLUICE_BRIDGE, buildSluiceBridge());
        return maps;
    }

    private static void fill(GameMap m, int tile) {
        for (int c = 0; c < m.cols; c++)
            for (int r = 0; r < m.rows; r++)
                m.tiles[c][r] = tile;
    }

    private static void rect(GameMap m, int c0, int r0, int c1, int r1, int tile) {
        for (int c = Math.max(0, c0); c <= Math.min(m.cols - 1, c1); c++)
            for (int r = Math.max(0, r0); r <= Math.min(m.rows - 1, r1); r++)
                m.tiles[c][r] = tile;
    }

    private static void border(GameMap m, int tile) {
        for (int c = 0; c < m.cols; c++) { m.tiles[c][0] = tile; m.tiles[c][m.rows - 1] = tile; }
        for (int r = 0; r < m.rows; r++) { m.tiles[0][r] = tile; m.tiles[m.cols - 1][r] = tile; }
    }

    /**
     * 01 — LOWLAND PIER (Act I):
     * Lively tiered medieval river village: stone-terraced upper cottages with stone steps,
     * lower cobble market square with awning stall, blooming flowerbed, village well, illuminated Save Ledger,
     * Bram's firewood hearth yard, calm villagers, and fenced Tall Autumn Grass on outskirts for XP farming!
     */
    private static GameMap buildLowlandPier() {
        GameMap m = new GameMap(MapId.LOWLAND_PIER, 30, 22, 14, 11,
            "Wet ferry ropes, market lanterns, and an unlatched door at Hana's clinic.",
            new Color(215, 180, 128, 16), 0.12f, new Color(46, 56, 66), new Color(118, 112, 98), false);
        fill(m, 0);
        border(m, 6);

        // South lowland river & sturdy timber ferry piers
        rect(m, 1, 17, 28, 20, 2);
        rect(m, 1, 16, 8, 16, 2);
        rect(m, 21, 16, 28, 16, 2);
        rect(m, 13, 15, 16, 19, 5); // Main ferry pier
        rect(m, 6, 15, 7, 17, 5);   // West fishing pier

        // Tiered Octopath Stone Retaining Terrace along Row 7 + Three Wide Stone Stairways!
        rect(m, 1, 7, 28, 7, 18);   // Raised stone retaining wall
        rect(m, 5, 7, 7, 7, 17);    // West Clinic Stone Stairs
        rect(m, 13, 7, 15, 7, 17);  // Center North Pass Stone Stairs
        rect(m, 21, 7, 23, 7, 17);  // East Ferry Shack Stone Stairs

        // Upper terrace cobble forecourts & mountain pass road
        rect(m, 13, 1, 15, 6, 1);   // Mountain pass road north
        rect(m, 3, 6, 11, 6, 9);    // Clinic porch cobbles
        rect(m, 18, 6, 25, 6, 9);   // Ferry shack workyard cobbles

        // Lower village cobble plaza & lanes
        rect(m, 13, 8, 15, 15, 9);
        rect(m, 2, 8, 22, 13, 9);   // Main town square cobbles (Tavern on west, Market on east!)
        rect(m, 1, 14, 5, 15, 0);   // Wide lakeside grass pocket below tavern (zero cobble seam!)
        rect(m, 19, 12, 22, 14, 5); // Full timber sawmill deck (100% under sawmill base AND top crane arm!)

        // Organic lush Tall-Grass XP Meadow on east riverbank outskirts (rocks & logs sit on cleared firm earth!)
        rect(m, 24, 9, 27, 14, 15);
        m.tiles[23][11] = 15; m.tiles[23][12] = 15; m.tiles[23][13] = 15;
        m.tiles[28][10] = 15; m.tiles[28][11] = 15; m.tiles[28][12] = 15; m.tiles[28][13] = 15; m.tiles[28][14] = 15;
        m.tiles[24][9] = 0;   m.tiles[27][9] = 0;
        m.tiles[25][13] = 0;  m.tiles[26][13] = 0;  m.tiles[27][13] = 0;
        m.tiles[25][14] = 0;  m.tiles[26][14] = 0;  m.tiles[27][14] = 0; // Clean 3x2 firm earth glade!
        m.addProp(24, 9, PropKind.BUSH_LUSH);
        m.addProp(27, 9, PropKind.BUSH_BERRY);
        m.addProp(26, 11, PropKind.MEADOW_SHRUB);
        m.addProp(25, 13, PropKind.MOSS_LOG);
        m.addProp(26, 14, PropKind.ROCK_MOSS);
        m.addProp(27, 14, PropKind.BUSH_BERRY);     // Clear of shoreline water & border forest!

        // Upper Terrace Buildings & Landmarks (Hana's Clinic & Bram's Ferryman Cottage — BOTH enterable!)
        m.addProp(3, 2, PropKind.HOUSE_CLINIC);     // Hana's Clinic (walls 3..7, 3..5; open door at 5,6!)
        m.addProp(9, 4, PropKind.STONE_WELL);       // Medieval Stone Village Well beside clinic
        m.addProp(20, 2, PropKind.HOUSE_TIMBER);    // Bram's Cottage (walls 20..24, 3..5; open door at 22,6!)
        m.addProp(18, 4, PropKind.WORKBENCH);       // Cleanly on upper lawn beside Bram's wall (zero cobble edge clip!)
        // Bram's firewood yard: chopping block + split logs + practical hearth fire (clear of cottage gable!)
        m.addProp(26, 5, PropKind.WOOD_STUMP);
        m.addProp(27, 4, PropKind.FIREWOOD_LOGS);
        m.addProp(27, 5, PropKind.FIREWOOD_LOGS);
        m.addProp(25, 5, PropKind.BONFIRE);
        // Real carved wooden terrace railings flush along the stone cliff lip!
        m.addProp(9, 6, PropKind.BALUSTRADE);
        m.addProp(10, 6, PropKind.BALUSTRADE);
        m.addProp(11, 6, PropKind.BALUSTRADE);
        m.addProp(16, 6, PropKind.BALUSTRADE);
        m.addProp(17, 6, PropKind.BALUSTRADE);

        // Lower Village Plaza: Enterable Driftwood Tavern (West — clear below terrace wall!), Flowerbed, Save Ledger & Market Stall
        m.addProp(2, 9, PropKind.HOUSE_TAVERN);     // The Driftwood Tavern (walls 2..6, 10..12; door at 4,13!)
        m.addProp(8, 9, PropKind.FLOWER_BED);       // Lush pixel flower planters
        m.addProp(8, 11, PropKind.WOODEN_BENCH);    // Resting bench facing the square
        m.addProp(18, 9, PropKind.MARKET_STALL);    // Nora's stall (clear of plaza lantern!)
        m.addProp(19, 13, PropKind.SAWMILL);        // Bram's timber lock sawmill
        m.addProp(10, 15, PropKind.ROPE_BOLLARD);   // Clean connected 3-post mooring rail beside main pier!
        m.addProp(17, 15, PropKind.ROPE_BOLLARD);
        m.addProp(10, 5, PropKind.ROCK_MOSS);       // Upper meadow mossy boulder 100% on pure grass!
        m.addProp(23, 14, PropKind.BUSH_LUSH);      // Meadow edge bush clear of shoreline water!
        m.addProp(2, 14, PropKind.BUSH_BERRY);      // Quiet riverside berry bush clear of Tavern front & water!
        m.addProp(5, 14, PropKind.BUSH_LUSH);       // Clear exit lane (4,14) directly south of Tavern doorway!
        m.addProp(12, 9, PropKind.LANTERN_POST);    // Plaza lanterns squarely ON cobble square!
        m.addProp(16, 9, PropKind.LANTERN_POST);
        m.addProp(14, 14, PropKind.LANTERN_POST);   // Pier approach lantern squarely centered ON cobble lane!

        // Illuminated Open Save Ledger Pedestal (solid stone base!)
        m.addSavePoint(11, 10, "Lowland Pier Ledger");

        // Natural northern evergreens & autumn oaks clear below north border forest!
        m.addProp(11, 3, PropKind.TREE_FIR);
        m.addProp(17, 3, PropKind.TREE_FIR);
        m.addProp(27, 3, PropKind.TREE_OAK_GOLD);

        // Calm, lived-in village cast (more NPCs wait INSIDE the Tavern & Clinic!)
        m.npcs.add(new NPC("courier_npc", "Courier", "FROSTBITTEN", "tavern_b", 14, 17, TILE, false, false, null));
        m.npcs.add(new NPC("aldric", "Aldric", "OLD FERRYMAN", "villager_m", 15, 11, TILE, false, false, null));
        m.npcs.add(new NPC("pier_peddler", "Nora", "MARKET STALL", "tavern_a", 21, 10, TILE, true, false, null));
        m.npcs.add(new NPC("pier_angler", "Garrick", "RIVER ANGLER", "villager_m", 6, 15, TILE, false, false, null));
        // Finite visible encounter #1 guarding the notched ferry tally on the east riverbank!
        m.npcs.add(new NPC("mire_scavenger", "Marsh Scavenger", "RIVERBANK RAIDER", "orc_rogue", 24, 11, TILE, false, true, "mire_scavenger"));
        m.clues.add(new GameMap.WorldClue("old_ferry_tally", 25, 13, "Notched River Tally",
            "Wedged beside the mossy riverbank log lies a waterlogged oak ferry tally—notched three times on the rim and tied with the courier's frayed bootlace.",
            "River Tally — The courier fled a patrol on the pass; starving scavengers moved in behind the sealed bridge."));

        // Enterable Building Doorways + Solid Road Travel Signposts (spawns clear of exit trigger mats!)
        m.addWaypoint(new Waypoint(5, 6, "HANA'S CLINIC (ENTER)", MapId.HANA_CLINIC, 7, 8, false));
        m.addWaypoint(new Waypoint(22, 6, "BRAM'S COTTAGE (ENTER)", MapId.BRAM_HOME, 6, 8, false));
        m.addWaypoint(new Waypoint(4, 13, "THE DRIFTWOOD TAVERN (ENTER)", MapId.RIVERSIDE_TAVERN, 9, 10, false));
        m.addWaypoint(new Waypoint(14, 2, "FROZEN GORGE BRIDGE", MapId.GORGE_BRIDGE, 12, 16, false));
        m.addWaypoint(new Waypoint(22, 11, "VALLEY WORLD MAP", null, 0, 0, false));
        return m;
    }

    /**
     * 01B — THE DRIFTWOOD TAVERN (19x14 cozy lived-in pixel taproom):
     * 100% real pixel-art floors/walls/rugs/furniture: bar counter + flickering candle + bottle shelves,
     * animated cast-iron hearth stove + chimney + stacked firewood, loft stairs + oak balustrade,
     * checkered & round patron tables, sunlit mullioned windows, Barkeep Rowan & alpine patrons!
     */
    private static GameMap buildRiversideTavern() {
        GameMap m = new GameMap(MapId.RIVERSIDE_TAVERN, 19, 14, 9, 10,
            "Warm oak hearth, clinking tin mugs, and travelers trading quiet news from the pass.",
            new Color(230, 174, 104, 20), 0.06f, new Color(22, 16, 12), new Color(46, 34, 24), true);
        fill(m, 14);
        rect(m, 2, 4, 16, 11, 19);    // Real walls_floor.png oak floorboards
        rect(m, 2, 2, 16, 3, 20);     // Real plaster & stone back wall
        rect(m, 8, 11, 10, 12, 19);   // South entry alcove

        // Real Pixel-Art Woven Floor Rugs (cozy hearth rug + taproom seating rugs!)
        m.addProp(7, 8, PropKind.RUG_BRAIDED);
        m.addProp(7, 4, PropKind.RUG_CRIMSON_OVAL);
        m.addProp(2, 9, PropKind.RUG_CREAM_OVAL);
        m.addProp(13, 8, PropKind.RUG_AMBER);

        // North Wall: sunlit windows, wall painting, brass clock, bar bottle shelf, animated hearth stove + wood
        m.addProp(2, 2, PropKind.INTERIOR_WINDOW);
        m.addProp(7, 2, PropKind.INTERIOR_WINDOW);
        m.addProp(10, 2, PropKind.WALL_PAINTING);
        m.addProp(12, 2, PropKind.INTERIOR_WINDOW);
        m.addProp(14, 2, PropKind.WALL_CLOCK);
        m.addProp(15, 2, PropKind.INTERIOR_WINDOW);
        m.addProp(3, 3, PropKind.BOTTLE_SHELF);
        m.addProp(8, 3, PropKind.STONE_FIREPLACE);
        m.addProp(10, 4, PropKind.FIREWOOD_LOGS);
        m.addProp(11, 4, PropKind.ARMCHAIR);

        // West Taproom Bar & Ale Kegs
        m.addProp(2, 4, PropKind.BARRELS);
        m.addProp(6, 4, PropKind.HERB_BASKETS);
        m.addProp(3, 6, PropKind.TAVERN_BAR);

        // Northeast Raised Dining Gallery: walkable oak stairs flush against carved railing + loft table & chest (clean spacing!)
        m.addProp(13, 6, PropKind.WOOD_STAIRS);
        m.addProp(14, 6, PropKind.WOOD_RAILING);
        m.addProp(13, 4, PropKind.DINING_TABLE);
        m.addProp(16, 4, PropKind.WOODEN_CHEST);

        // Main Taproom Tables centered cleanly on their woven rugs + Potted Corners
        m.addProp(3, 9, PropKind.ROUND_DINING_TABLE);
        m.addProp(13, 9, PropKind.CHECKERED_TABLE);
        m.addProp(2, 11, PropKind.POTTED_FLOWERS);
        m.addProp(16, 11, PropKind.POTTED_FLOWERS);

        // Tavern Cast: Barkeep Rowan (talkable across bar counter!), Alpine Trader Henrik (clear of stool!), Bargeman Orin!
        m.npcs.add(new NPC("tavern_barkeep", "Rowan", "BARKEEP", "villager_m", 4, 5, TILE, false, false, null));
        m.npcs.add(new NPC("tavern_trader", "Henrik", "ALPINE TRADER", "tavern_b", 11, 9, TILE, false, false, null));
        m.npcs.add(new NPC("tavern_bargeman", "Orin", "BARGEMAN", "villager_m", 5, 9, TILE, false, false, null));

        m.addWaypoint(new Waypoint(9, 12, "LOWLAND PIER (EXIT)", MapId.LOWLAND_PIER, 4, 14, false));
        return m;
    }

    /**
     * 01C — HANA'S CLINIC (15x12 cozy apothecary home — Act I Story Bible scene):
     * Patient cot + glowing nightstand lamp, stocked herb cabinet, potion stand, drying herbs,
     * animated cast-iron hearth stove, Hana's oak writing desk w/ flickering candle & Act I clues!
     */
    private static GameMap buildHanaClinic() {
        GameMap m = new GameMap(MapId.HANA_CLINIC, 15, 12, 7, 8,
            "Dried willow bark, cool morning light, and Hana's clinic bag left open on the desk.",
            new Color(214, 198, 168, 16), 0.05f, new Color(20, 18, 16), new Color(42, 38, 34), true);
        fill(m, 14);
        rect(m, 2, 4, 12, 9, 19);
        rect(m, 2, 2, 12, 3, 20);
        rect(m, 6, 9, 8, 10, 19);

        // Real woven rugs
        m.addProp(6, 6, PropKind.RUG_CRIMSON_OVAL);
        m.addProp(2, 5, PropKind.RUG_FRINGE_RED);

        // North Wall: sunlit windows (never behind chimney!), drying herbs, brass clock, apothecary storage & cast-iron hearth (ZERO overlap!)
        m.addProp(3, 2, PropKind.INTERIOR_WINDOW);
        m.addProp(5, 2, PropKind.HANGING_HERBS);
        m.addProp(6, 2, PropKind.WALL_CLOCK);
        m.addProp(7, 2, PropKind.HANGING_HERBS);
        m.addProp(9, 2, PropKind.INTERIOR_WINDOW);
        m.addProp(4, 4, PropKind.HERB_CABINET);
        m.addProp(6, 4, PropKind.POTION_TABLE);
        m.addProp(8, 4, PropKind.WARDROBE);
        m.addProp(11, 3, PropKind.STONE_FIREPLACE);

        // West Patient Corner & Wicker Root Baskets (bedside lamp right beside patient cot, zero cabinet clip!)
        m.addProp(2, 5, PropKind.CLINIC_BED);
        m.addProp(3, 5, PropKind.NIGHTSTAND_LAMP);
        m.addProp(2, 8, PropKind.HERB_BASKETS);
        m.addProp(3, 8, PropKind.HERB_BASKETS);

        // East Healer's Desk + Firewood right beside stove + Supply Chest & Reading Chair!
        m.addProp(10, 6, PropKind.APOTHECARY_DESK);
        m.addProp(11, 8, PropKind.ARMCHAIR);
        m.addProp(10, 4, PropKind.FIREWOOD_LOGS);
        m.addProp(12, 5, PropKind.WOODEN_CHEST);
        m.addProp(12, 9, PropKind.POTTED_FLOWERS);
        m.addProp(5, 9, PropKind.POTTED_FLOWERS);

        // Recovering Patient inside Hana's Clinic (clear of bedside lamp!)
        m.npcs.add(new NPC("clinic_patient", "Old Willem", "PATIENT", "villager_m", 5, 6, TILE, false, false, null));

        // Story Bible Act I Clues anchored DIRECTLY ON Hana's Clinic Desk (zero floating floor crosshairs!)
        m.clues.add(new GameMap.WorldClue("hana_satchel", 10, 6, "Hana's Open Satchel",
            "Hana's canvas clinic bag sits unbuckled on her desk. Fever-bark and sedatives are gone—not a single roll of bandages touched. She didn't expect a battle; she went up the pass to talk down a sick kid.",
            "Hana's Satchel — Took fever-bark and sedatives, no bandages. She believes the commander in Veyr is a sick kid."));
        m.clues.add(new GameMap.WorldClue("supply_order", 11, 6, "Torn Supply Order",
            "A half-torn alpine grain requisition pinned under her pestle. Stamped in the bottom corner: three tiny black ink dots—your own Kalt shorthand for 'Rule One: Close the road.'",
            "Three-Dot Mark — Someone above Veyr is enforcing Bram's old Kalt siege rules word for word."));

        m.addWaypoint(new Waypoint(7, 10, "LOWLAND PIER (EXIT)", MapId.LOWLAND_PIER, 5, 7, false));
        return m;
    }

    /**
     * 01H — BRAM'S FERRYMAN COTTAGE (13x11 intimate austere home — Vinland Saga quiet solitude):
     * Narrow bunk + bedside lamp, wardrobe, animated cast-iron hearth stove + pine logs, rope-mending bench,
     * round board-game table w/ two stools on warm woven amber rug, travel chest & empty sword rack by the door!
     */
    private static GameMap buildBramHome() {
        GameMap m = new GameMap(MapId.BRAM_HOME, 13, 11, 6, 8,
            "Sparse oak planks, coiled hemp rope, and two wooden stools around an unfinished board game.",
            new Color(204, 178, 144, 18), 0.05f, new Color(18, 16, 15), new Color(38, 34, 30), true);
        fill(m, 14);
        rect(m, 2, 4, 10, 8, 19);
        rect(m, 2, 2, 10, 3, 20);
        rect(m, 5, 8, 7, 9, 19);

        // Warm woven braided rug framing Bram & Hana's board game table with even margins on all sides!
        m.addProp(5, 5, PropKind.RUG_BRAIDED);

        // North Wall: windows, faded alpine painting, wardrobe, cast-iron hearth + stove wood right beside it
        m.addProp(3, 2, PropKind.INTERIOR_WINDOW);
        m.addProp(5, 2, PropKind.WALL_PAINTING);
        m.addProp(7, 2, PropKind.INTERIOR_WINDOW);
        m.addProp(4, 4, PropKind.WARDROBE);
        m.addProp(8, 4, PropKind.FIREWOOD_LOGS);
        m.addProp(9, 3, PropKind.STONE_FIREPLACE);

        // Living Space: bunk + lamp, workbench, strategy board table centered squarely on rug, hearth chair, chest & empty sword rack!
        m.addProp(2, 4, PropKind.CLINIC_BED);
        m.addProp(3, 4, PropKind.NIGHTSTAND_LAMP);
        m.addProp(2, 7, PropKind.WORKBENCH);
        m.addProp(6, 6, PropKind.BOARD_GAME_TABLE);
        m.addProp(10, 5, PropKind.WOODEN_CHEST);
        m.addProp(9, 5, PropKind.ARMCHAIR);
        m.addProp(9, 7, PropKind.SWORD_RACK);
        m.addProp(10, 8, PropKind.POTTED_FLOWERS);

        // Clues anchored DIRECTLY ON the board game table & empty sword rack (zero floating floor sparks!)
        m.clues.add(new GameMap.WorldClue("unfinished_game", 6, 6, "Unfinished Board Game",
            "Two wooden stools pulled up to an inlaid strategy board. Last night Hana beat your flank while scolding you for hiding a rope-burned knuckle—'Still thinking three moves ahead, ferryman.'",
            "Evening Board Game — Hana's quiet warmth is the anchor of Bram's lowland life."));
        m.clues.add(new GameMap.WorldClue("wrapped_blade", 9, 7, "Empty Hook by the Door",
            "A strip of oiled linen hangs empty beside the front door frame. After five winters untouched, the short sword sits strapped under your wool coat again.",
            "The Wrapped Sword — Fast, familiar muscle memory strapped beneath a ferryman's coat."));

        m.addWaypoint(new Waypoint(6, 9, "LOWLAND PIER (EXIT)", MapId.LOWLAND_PIER, 22, 7, false));
        return m;
    }

    /**
     * 02 — FROZEN GORGE BRIDGE (Act I):
     * Narrow winter bridge over an icy glacier gorge. Continuous cliff lips flush to bridge abutments,
     * Voss's sheltered north coal-brazier watchpost, clean south camp w/ Save Ledger, and east Frost-Brush XP hollow!
     */
    private static GameMap buildGorgeBridge() {
        GameMap m = new GameMap(MapId.GORGE_BRIDGE, 26, 20, 12, 16,
            "Rule One: Hold narrow stone. Freezing mist spills down the glacier gorge.",
            new Color(142, 168, 198, 32), 0.34f, new Color(26, 36, 48), new Color(84, 102, 118), false);
        fill(m, 2);
        border(m, 8);
        rect(m, 1, 14, 24, 18, 10);
        rect(m, 1, 1, 24, 5, 10);
        // Continuous frost cliff lips flush right into the bridge abutments (ZERO awkward 1-tile water notches!)
        rect(m, 1, 13, 10, 13, 11);
        rect(m, 15, 13, 24, 13, 11);
        rect(m, 1, 6, 10, 6, 11);
        rect(m, 15, 6, 24, 6, 11);
        rect(m, 11, 5, 14, 14, 5);
        rect(m, 11, 2, 14, 5, 3);
        rect(m, 11, 14, 14, 18, 3);
        m.tiles[12][1] = 3; m.tiles[13][1] = 3;

        // Organic Alpine Frost-Brush XP Hollow on southeast snowbank (zero seam/prop overlap!)
        rect(m, 19, 15, 22, 17, 16);
        m.tiles[18][16] = 16; m.tiles[20][14] = 16; m.tiles[21][14] = 16;
        m.tiles[23][16] = 16;
        m.tiles[19][17] = 10; m.tiles[18][17] = 10;
        m.addProp(18, 14, PropKind.BUSH_FROST);
        m.addProp(23, 15, PropKind.ROCK_SNOW);
        m.addProp(23, 17, PropKind.BUSH_FROST);
        m.addProp(16, 16, PropKind.ROCK_SNOW);

        // Voss's sheltered north bridgehead checkpoint: coal brazier + dry coal crate + coal pile + cohesive supply crates!
        m.addProp(9, 4, PropKind.IRON_BRAZIER);
        m.addProp(8, 4, PropKind.COAL_CRATE);
        m.addProp(7, 4, PropKind.COAL_PILE);
        m.addProp(7, 3, PropKind.FARM_CRATES);
        m.addProp(16, 4, PropKind.LANTERN_POST);
        m.addProp(18, 4, PropKind.BARRELS);

        // South bridgehead camp: matched twin bridgehead lanterns squarely on snow + Save Ledger (ZERO seam cross!)
        m.addProp(9, 15, PropKind.LANTERN_POST);
        m.addProp(15, 15, PropKind.LANTERN_POST);
        m.addSavePoint(7, 15, "Gorge Bridge Ledger");

        // Rich Alpine Snow Conifers, Snowy Gorge Crags, Dead Pines & Glacier Ice Outcrops (100% clear of cliff/chasm edges!)
        m.addProp(2, 16, PropKind.TREE_WINTER_CONIFER);
        m.addProp(5, 15, PropKind.ROCK_ICE);
        m.addProp(2, 18, PropKind.ROCK_SNOW);
        m.addProp(4, 17, PropKind.BUSH_FROST);
        m.addProp(2, 3, PropKind.TREE_WINTER_CONIFER);
        m.addProp(5, 3, PropKind.ROCK_SNOW);
        m.addProp(4, 4, PropKind.BUSH_FROST);
        m.addProp(19, 3, PropKind.TREE_WINTER_CONIFER);
        m.addProp(23, 3, PropKind.TREE_PINE_DEAD);
        m.addProp(22, 4, PropKind.ROCK_SNOW);
        m.addProp(20, 4, PropKind.ROCK_ICE);
        m.addProp(13, 16, PropKind.FROST_PATCH);

        m.npcs.add(new NPC("voss_npc", "Voss", "BRIDGE GUARD", "rogue", 12, 9, TILE, false, true, "voss"));
        // Finite visible encounter #2 lurking in the southeast frost-hollow beside Hana's linen trail!
        m.npcs.add(new NPC("gorge_prowler", "Gorge Prowler", "STRANDED SCOUT", "skel_rogue", 20, 15, TILE, false, true, "gorge_prowler"));

        // Clues anchored directly on the bridgehead lantern post & southeast snowy boulder!
        m.clues.add(new GameMap.WorldClue("rule_one_post", 15, 15, "Three-Dot Iron Spike",
            "A blackened iron toll pin hammered into the bridge lantern post—stamped with three ink dots. Scratched below: 'I. HOLD NARROW STONE.'",
            "Gorge Toll Pin — Rule One from Bram's Kalt journal hammered straight into Veyr's bridge."));
        m.clues.add(new GameMap.WorldClue("hana_bandage_trace", 16, 16, "Lowland Linen Strip",
            "Snagged on a frosted boulder beside the gorge hollow: a clean strip of boiled lowland linen smelling faintly of crushed willow bark.",
            "Hana's Trail (Gorge) — Boiled clinic linen with willow bark; she crossed the bridge unharmed at first light."));

        m.addWaypoint(new Waypoint(12, 18, "LOWLAND PIER", MapId.LOWLAND_PIER, 14, 3, false));
        m.addWaypoint(new Waypoint(12, 2, "VEYR GRANARY YARD", MapId.VEYR_GRANARY, 13, 17, true));
        m.addWaypoint(new Waypoint(5, 16, "VALLEY WORLD MAP", null, 0, 0, false));
        return m;
    }

    /**
     * 03 — VEYR GRANARY YARD (Act II):
     * Tiered snowbound alpine city district: upper stone Granary terrace with stone stairs & balustrades,
     * lower cobble city square with covered ration stall, village well, Save Ledger, dynamic townsfolk,
     * and west snow-scrub XP patch.
     */
    private static GameMap buildVeyrGranary() {
        GameMap m = new GameMap(MapId.VEYR_GRANARY, 28, 20, 13, 17,
            "Rule Two: Starve the loud, feed the loyal. Shuttered windows and shoveled stone steps.",
            new Color(148, 166, 192, 32), 0.34f, new Color(28, 36, 46), new Color(92, 106, 120), false);
        fill(m, 10);
        border(m, 4);

        // Tiered Alpine Retaining Wall along Row 9 + Wide Stone Stairs (east stair aligned cleanly to east shoveled alley — NEVER into a cottage roof!)
        rect(m, 1, 9, 26, 9, 18);
        rect(m, 12, 9, 15, 9, 17);  // Main Granary Terrace Stone Stairs
        rect(m, 25, 9, 26, 9, 17);  // East Alley Stone Stairs leading down beside the Ration Store!

        // Upper cut-slate granary forecourt & road east to Barracks
        rect(m, 8, 6, 19, 8, 3);
        rect(m, 19, 6, 26, 8, 9);
        // Lower snow-cobble town square + wide south gate avenue + shoveled front porches for BOTH cottages + east alley!
        rect(m, 11, 10, 16, 18, 9);
        rect(m, 7, 11, 19, 15, 9);
        rect(m, 2, 15, 6, 15, 9);   // Shoveled front walk for West Town House
        rect(m, 20, 15, 25, 15, 9); // Shoveled front walk for East Ration Store
        rect(m, 25, 10, 26, 15, 9); // East alley descending from east terrace stairs!

        // Organic Alpine Frost-Brush XP Hollow on northwest snow slope (clear snow under rocks & shrubs!)
        rect(m, 2, 4, 5, 7, 16);
        m.tiles[4][3] = 16; m.tiles[5][3] = 16;
        m.tiles[6][5] = 16; m.tiles[6][6] = 16;
        m.tiles[2][7] = 10; m.tiles[4][2] = 10;
        m.addProp(4, 2, PropKind.ROCK_SNOW);
        m.addProp(6, 4, PropKind.BUSH_FROST);
        m.addProp(2, 7, PropKind.BUSH_FROST);

        // Snow-Capped Alpine Buildings (each on uniform snow footprint w/ shoveled cobble front walk!)
        m.addProp(10, 2, PropKind.HOUSE_SNOW_TIMBER); // Veyr Granary Storehouse
        m.addProp(2, 11, PropKind.HOUSE_SNOW_SLATE);  // Barred Town House
        m.addProp(20, 11, PropKind.HOUSE_SNOW_TIMBER);// Cold Ration Store

        // Upper Granary Terrace: grain sacks, hayloft, ONE ration watch-brazier, real carved balustrades (ALL seated on uniform ground!)
        m.addProp(16, 5, PropKind.GRAIN_SACKS);
        m.addProp(17, 5, PropKind.GRAIN_SACKS);
        m.addProp(18, 5, PropKind.HAY_PILE);
        m.addProp(8, 7, PropKind.FARM_CRATES);
        m.addProp(8, 6, PropKind.BARRELS);
        m.addProp(15, 7, PropKind.IRON_BRAZIER);
        m.addProp(16, 7, PropKind.FARM_CRATES);
        m.addProp(9, 8, PropKind.BALUSTRADE);
        m.addProp(10, 8, PropKind.BALUSTRADE);
        m.addProp(17, 8, PropKind.BALUSTRADE);
        m.addProp(18, 8, PropKind.BALUSTRADE);

        // Lower Alpine City Square: Save Ledger, Market Stall, Pure-Stone Plaza Well, Plaza Lanterns (ALL 100% seated on uniform ground!)
        m.addSavePoint(10, 11, "Veyr Square Ledger");
        m.addProp(16, 12, PropKind.STONE_WELL);       // 100% inside brown cobble plaza & clear of Ration Lookout tag!
        m.addProp(8, 14, PropKind.MARKET_STALL);      // 100% inside brown cobble plaza!
        m.addProp(11, 13, PropKind.LANTERN_POST);
        m.addProp(18, 11, PropKind.WOODEN_BENCH);
        m.addProp(12, 16, PropKind.LANTERN_POST);     // Gate avenue lanterns squarely ON cobble road!
        m.addProp(15, 16, PropKind.LANTERN_POST);
        m.addProp(21, 7, PropKind.LANTERN_POST);
        m.addProp(7, 13, PropKind.FIREWOOD_LOGS);     // Stacked winter kindling by barred cottage door
        m.addProp(19, 14, PropKind.FIREWOOD_LOGS);    // Cold ration store woodpile
        m.addProp(19, 13, PropKind.GRAIN_SACKS);
        // Lively snow-covered conifers, alpine boulders & frost shrubs (clear of south border wall & cobble seams!)
        m.addProp(2, 3, PropKind.TREE_WINTER_CONIFER);
        m.addProp(7, 3, PropKind.TREE_WINTER_CONIFER);
        m.addProp(20, 3, PropKind.TREE_WINTER_CONIFER);
        m.addProp(24, 3, PropKind.TREE_WINTER_CONIFER);
        m.addProp(22, 4, PropKind.ROCK_SNOW);
        m.addProp(25, 5, PropKind.ROCK_ICE);
        m.addProp(2, 18, PropKind.TREE_WINTER_CONIFER);
        m.addProp(6, 17, PropKind.ROCK_SNOW);
        m.addProp(8, 17, PropKind.BUSH_FROST);
        m.addProp(9, 17, PropKind.ROCK_SNOW);
        m.addProp(17, 17, PropKind.BUSH_FROST);
        m.addProp(19, 18, PropKind.TREE_WINTER_CONIFER);
        m.addProp(23, 18, PropKind.TREE_PINE_DEAD);
        m.addProp(25, 18, PropKind.TREE_WINTER_CONIFER);
        m.addProp(21, 17, PropKind.BUSH_FROST);
        m.addProp(13, 14, PropKind.FROST_PATCH);

        // Reactive Veyr townsfolk + Patrol + Boss #2 Marta (classic Pixel Crawler silhouettes!)
        m.npcs.add(new NPC("veyr_villager", "Edith", "VEYR RESIDENT", "peasant", 9, 12, TILE, true, false, null));
        m.npcs.add(new NPC("veyr_shoveler", "Tomasz", "TOWNSPERSON", "villager_m", 16, 14, TILE, false, false, null));
        m.npcs.add(new NPC("ration_lookout", "Ration Lookout", "MILITIA", "orc_rogue", 18, 13, TILE, false, true, "ration_lookout"));
        // Finite visible encounter #4 cornered on the northwest snowbank beside Hana's empty fever-bark tin!
        m.npcs.add(new NPC("snow_marauder", "Snow Marauder", "STARVED DRIFTER", "orc_warrior", 4, 5, TILE, false, true, "snow_marauder"));
        m.npcs.add(new NPC("marta_npc", "Marta", "GRANARY WARDEN", "marta", 13, 7, TILE, true, true, "marta"));

        // Clues anchored directly ON the hayloft straw pile, granary porch crate & northwest snow boulder!
        m.clues.add(new GameMap.WorldClue("hayloft_cough", 18, 5, "Hayloft Slats",
            "Through a cracked board behind the grain sacks comes a small, dry fever cough. A child's wool mitten is tucked into the straw beside an empty herbal tin.",
            "Marta's Secret — Her feverish daughter is hidden in the granary hayloft; Soren promised medicine if Marta obeys Rule Two."));
        m.clues.add(new GameMap.WorldClue("kalt_supply_manifest", 8, 7, "Kalt Winter Manifest",
            "Pinned inside the granary porch crate sits a yellowed Kalt siege manifest—Veyr households written right over Kalt family names down to the half-ounce.",
            "Kalt Manifest — Soren isn't improvising; he is re-enacting Bram's 19-day Kalt starvation math on Veyr."));
        m.clues.add(new GameMap.WorldClue("hana_fever_tin", 4, 2, "Dented Fever-Bark Tin",
            "Half-buried beside the northwest snowbank lies Hana's stamped brass salve tin—scraped clean, with a hurried note: 'Two doses left for the boy in the Keep.'",
            "Hana's Trail (Granary) — She spent her own supplies tending Veyr's sick on the way up, saving her last two doses for Soren."));
        m.clues.add(new GameMap.WorldClue("hana_splinted_wrist", 18, 11, "Splinted Wrist Wrap",
            "Resting on the snow-swept plaza bench: a spare birch splint and boiled linen wrap smelling of pine resin. The Granary laborer swore a quiet lowland healer set his frozen wrist before dawn and refused a single copper.",
            "Hana Trace 1/3 (Granary) — Set a laborer's frostbitten wrist on the square bench before heading east toward the Barracks."));

        m.addWaypoint(new Waypoint(13, 18, "FROZEN GORGE BRIDGE", MapId.GORGE_BRIDGE, 12, 3, false));
        m.addWaypoint(new Waypoint(25, 7, "VEYR OLD BARRACKS", MapId.VEYR_BARRACKS, 3, 10, true));
        m.addWaypoint(new Waypoint(4, 17, "VALLEY WORLD MAP", null, 0, 0, false));
        return m;
    }

    /**
     * 04 — VEYR OLD BARRACKS (Act II):
     * Fortified alpine garrison courtyard: Twin snow-roofed watchhouses, armory weapon racks,
     * courtyard watch-brazier with splitting stump & stacked firewood, encroaching winter drifts & Save Ledger!
     */
    private static GameMap buildVeyrBarracks() {
        GameMap m = new GameMap(MapId.VEYR_BARRACKS, 28, 20, 3, 10,
            "Rule Three: Make cowards guard the door. Snow drifts against iron weapon racks.",
            new Color(122, 140, 168, 36), 0.30f, new Color(20, 26, 36), new Color(64, 74, 88), false);
        fill(m, 10); // Cohesive snowy mountain garrison grounds (zero jarring dark-teal seams!)
        border(m, 14);

        // Unified cut-slate garrison parade yard + wide stone avenue & warm cobble armory (ZERO houses/benches straddling seams!)
        rect(m, 1, 0, 26, 1, 14); // Solid north stone garrison battlement wall (banners hang ON stone masonry!)
        rect(m, 2, 6, 26, 14, 3);
        rect(m, 17, 6, 26, 11, 9);
        rect(m, 19, 12, 25, 16, 3); // Uniform stone foundation beneath Southeast Garrison Quarters!
        rect(m, 12, 14, 15, 17, 3);
        // Organic Snow-Scrub XP Drift before Captain Dain (100% clear of wall/slate seams!)
        rect(m, 5, 16, 9, 18, 16);
        m.tiles[4][17] = 16; m.tiles[10][17] = 16;
        m.addProp(25, 18, PropKind.ROCK_SNOW);
        m.addProp(11, 16, PropKind.BUSH_FROST);
        m.addProp(2, 18, PropKind.TREE_WINTER_CONIFER);
        m.addProp(17, 18, PropKind.TREE_WINTER_CONIFER);
        m.addProp(12, 4, PropKind.TREE_WINTER_CONIFER);
        m.addProp(19, 4, PropKind.TREE_WINTER_CONIFER);
        m.addProp(15, 4, PropKind.ROCK_SNOW);
        m.addProp(25, 4, PropKind.TREE_WINTER_CONIFER);
        m.addProp(23, 4, PropKind.ROCK_SNOW);
        m.addProp(22, 17, PropKind.BUSH_FROST);

        // Twin Snow-Roofed Garrison Watchhouses (each on uniform single terrain!)
        m.addProp(2, 2, PropKind.HOUSE_SNOW_TIMBER);  // West Watchhouse (100% on snow, front porch meets row-6 slate!)
        m.addProp(19, 12, PropKind.HOUSE_SNOW_SLATE); // Southeast Garrison Quarters (100% on slate!)
        m.addSavePoint(4, 12, "Barracks Gate Ledger");

        // Sheltered Courtyard Watch-Fire + Stump & Split Logs + Benches + Armory Weapon Racks
        m.addProp(13, 10, PropKind.IRON_BRAZIER);
        m.addProp(11, 10, PropKind.WOODEN_BENCH);
        m.addProp(15, 10, PropKind.WOODEN_BENCH);
        m.addProp(14, 12, PropKind.WOOD_STUMP);
        m.addProp(15, 12, PropKind.FIREWOOD_LOGS);
        m.addProp(12, 12, PropKind.BARRELS);
        m.addProp(18, 6, PropKind.SWORD_RACK);
        m.addProp(20, 6, PropKind.SWORD_RACK);
        m.addProp(24, 6, PropKind.SWORD_RACK);

        // Supply Depot & Wall Banners (hanging flush on north stone battlement row 1!)
        m.addProp(8, 4, PropKind.FARM_CRATES);
        m.addProp(9, 4, PropKind.COAL_CRATE);
        m.addProp(17, 13, PropKind.BARRELS);
        m.addProp(24, 15, PropKind.FARM_CRATES);
        m.addProp(22, 7, PropKind.WORKBENCH);         // 100% on cobble armory!
        m.addProp(11, 8, PropKind.LANTERN_POST);
        m.addProp(18, 8, PropKind.LANTERN_POST);      // 100% inside cobble armory (zero seam cross!)
        m.addProp(24, 8, PropKind.LANTERN_POST);      // Clear of armory workbench!
        m.addProp(9, 1, PropKind.BANNER_RED);
        m.addProp(15, 1, PropKind.BANNER_RED);
        m.addProp(21, 1, PropKind.BANNER_RED);
        m.addProp(8, 12, PropKind.FROST_PATCH);
        m.addProp(19, 9, PropKind.FROST_PATCH);

        m.npcs.add(new NPC("kalt_deserter", "Kalt Deserter", "OLD 3RD COMPANY", "skel_warrior", 10, 7, TILE, false, true, "kalt_deserter"));
        // Finite visible encounter #6 guarding a torn Kalt journal margin in the south snow hollow!
        m.npcs.add(new NPC("siege_remnant", "Glacier Wraith", "FROST-WEIR ECHO", "skel_mage", 7, 17, TILE, false, true, "siege_remnant"));
        m.npcs.add(new NPC("dain_npc", "Capt. Dain", "BARRACKS WARDEN", "knight", 21, 10, TILE, false, true, "dain"));

        // Clues anchored directly ON the supply crate, courtyard bench & frosted snow-hollow brush!
        m.clues.add(new GameMap.WorldClue("kalt_manual_page", 8, 4, "Torn Ledger Sheet",
            "Pinned under a rusted knife on the supply crate: 'III. MAKE COWARDS GUARD THE DOOR—THEY FIGHT HARDER THAN HEROES.' The margin ink is your own handwriting from Kalt.",
            "Ledger Page III — Dain is enforcing orders copied straight out of Bram's dropped siege notebook."));
        m.clues.add(new GameMap.WorldClue("hana_empty_vial", 15, 10, "Cracked Sedative Vial",
            "Resting on the barracks courtyard bench beside a melted ring of frost: one of Hana's dark glass sleep-tincture vials stoppered neatly with twine.",
            "Hana's Trail (Barracks) — She walked calmly past the armed barracks and knocked on the Keep doors herself."));
        m.clues.add(new GameMap.WorldClue("ledger_page_two", 11, 16, "Torn Margin — Page II",
            "Tucked inside a frost-crusted 3rd Company belt pouch: 'II. NEVER LEAVE A WITNESS WHO KNOWS THE MATH.' Scrawled underneath: 'Then why did you leave me?'",
            "Torn Margin II — Soren isn't hunting random blood; he is demanding an answer for why Bram spared him at Kalt."));
        m.clues.add(new GameMap.WorldClue("kalt_bunk_crest", 24, 15, "Defaced Iron Company Crest",
            "Scratched deep into the timber bunk frame beside the Barracks quarters: the Iron Company's three-bar siege crest, gouged out furiously with a bayonet tip. Beneath it: 'WE LEFT HIM STANDING IN THE SNOW.'",
            "Kalt Clue (Barracks Bunk) — Dain gouged out his own Iron Company crest over guilt for leaving 12-year-old Soren alive in Kalt's snow."));

        m.addWaypoint(new Waypoint(2, 10, "VEYR GRANARY YARD", MapId.VEYR_GRANARY, 24, 7, false));
        m.addWaypoint(new Waypoint(26, 10, "VEYR KEEP", MapId.VEYR_KEEP, 13, 17, true));
        m.addWaypoint(new Waypoint(13, 17, "VALLEY WORLD MAP", null, 0, 0, false));
        return m;
    }

    /**
     * 05 — VEYR KEEP (Act III — ZERO COMBAT):
     * Lived-in alpine fortress interiors: Cold Infirmary (real plaster wall, woven rugs, bedside lamp,
     * herb cabinet, hearth stove, Hana behind iron cell bars) + Stone War Room (woven rugs, Soren's
     * wooden troop map table, 4 bookshelves, sword rack, armchair, hearth stove, wall paintings & banners).
     */
    private static GameMap buildVeyrKeep() {
        GameMap m = new GameMap(MapId.VEYR_KEEP, 28, 20, 13, 17,
            "Heavy snow against the shutters, creaking beams, and two quiet voices inside.",
            new Color(118, 130, 152, 24), 0.12f, new Color(16, 20, 28), new Color(40, 48, 58), true);
        fill(m, 14);

        // South Exterior Keep Entry Snow Court + Stone Stairs
        rect(m, 8, 15, 19, 18, 10);
        rect(m, 12, 14, 15, 18, 3);
        rect(m, 12, 15, 15, 15, 17);
        rect(m, 11, 8, 16, 14, 7);

        // West Wing: Cold Infirmary (real north plaster wall, rugs, apothecary props, glowing bedside lamp!)
        rect(m, 3, 4, 10, 13, 7);
        rect(m, 3, 2, 9, 3, 20);
        rect(m, 10, 4, 10, 7, 14);
        rect(m, 10, 11, 10, 13, 14);
        m.addProp(5, 7, PropKind.RUG_CRIMSON_OVAL);
        m.addProp(3, 5, PropKind.RUG_FRINGE_RED);
        m.addProp(10, 8, PropKind.IRON_CELL_BARS);
        m.addProp(10, 10, PropKind.IRON_CELL_BARS);
        m.addProp(5, 2, PropKind.INTERIOR_WINDOW);
        m.addProp(7, 2, PropKind.WALL_CLOCK);
        m.addProp(8, 2, PropKind.INTERIOR_WINDOW);
        m.addProp(3, 3, PropKind.STONE_FIREPLACE);
        m.addProp(5, 4, PropKind.FIREWOOD_LOGS);      // Stacked dry logs neatly beside north infirmary wall!
        m.addProp(4, 6, PropKind.CLINIC_BED);         // Centered cleanly on the crimson fringe rug!
        m.addProp(6, 5, PropKind.NIGHTSTAND_LAMP);
        m.addProp(7, 4, PropKind.HERB_CABINET);
        m.addProp(8, 6, PropKind.ARMCHAIR);
        m.addProp(3, 8, PropKind.WARDROBE);
        m.addProp(4, 11, PropKind.HERB_BASKETS);
        m.addProp(5, 11, PropKind.HERB_BASKETS);
        m.addProp(8, 12, PropKind.POTTED_FLOWERS);

        // East/North Wing: Stone War Room (clean runner ending flush at door + centered seating on rugs!)
        rect(m, 13, 3, 24, 13, 12);
        rect(m, 13, 1, 16, 2, 20);
        rect(m, 20, 1, 24, 2, 20);
        rect(m, 18, 3, 18, 13, 13);
        m.tiles[18][6] = 12;                          // Clean oak floor under War Map Table!
        rect(m, 17, 2, 19, 3, 7);

        m.addProp(14, 10, PropKind.RUG_AMBER);
        m.addProp(21, 10, PropKind.RUG_CREAM_OVAL);
        m.addSavePoint(11, 13, "Keep Hall Ledger");
        m.addProp(17, 6, PropKind.WAR_MAP_TABLE);
        m.addProp(14, 3, PropKind.BOOKSHELF);
        m.addProp(15, 3, PropKind.BOOKSHELF);
        m.addProp(21, 3, PropKind.BOOKSHELF);
        m.addProp(22, 3, PropKind.BOOKSHELF);
        m.addProp(23, 3, PropKind.STONE_FIREPLACE);
        m.addProp(24, 5, PropKind.FIREWOOD_LOGS);     // Cleanly spaced beside war-room hearth & above sword rack!
        m.addProp(23, 6, PropKind.SWORD_RACK);
        m.addProp(20, 7, PropKind.ARMCHAIR);
        m.addProp(15, 11, PropKind.WOODEN_BENCH);     // Centered squarely on amber rug!
        m.addProp(21, 11, PropKind.DINING_TABLE);     // Centered squarely on cream rug!
        m.addProp(23, 9, PropKind.WOODEN_CHEST);
        m.addProp(14, 1, PropKind.WALL_PAINTING);
        m.addProp(22, 1, PropKind.WALL_PAINTING);
        m.addProp(16, 1, PropKind.BANNER_BLUE);
        m.addProp(20, 1, PropKind.BANNER_BLUE);
        // Exterior Keep Snow Court framing (lanterns 100% on snow flanking entry path, zero stair/wall clip!)
        m.addProp(9, 16, PropKind.TREE_WINTER_CONIFER);
        m.addProp(19, 16, PropKind.TREE_WINTER_CONIFER);
        m.addProp(10, 17, PropKind.ROCK_SNOW);
        m.addProp(11, 16, PropKind.LANTERN_POST);
        m.addProp(16, 16, PropKind.LANTERN_POST);

        m.npcs.add(new NPC("hana_keep", "Hana", "LOWLAND DOCTOR", "tavern_a", 7, 9, TILE, true, false, null));
        m.npcs.add(new NPC("soren_warroom", "Soren", "COMMANDER", "soren", 18, 4, TILE, false, false, null));

        // Clues anchored directly ON Soren's War Map Table & the Keep exterior gate lantern!
        m.clues.add(new GameMap.WorldClue("torn_spine", 17, 6, "The Abandoned Notebook",
            "Your leather siege journal rests beside the wooden troop markers. Every margin is underlined in neat teen handwriting. The final page is torn out cleanly along the binding thread.",
            "The Missing Page — Soren studied Bram's dropped Kalt notebook like scripture—and believes the torn final page held a secret tactic."));
        m.clues.add(new GameMap.WorldClue("hana_keep_ribbon", 11, 16, "Torn Clinic Ribbon",
            "Caught tight on the frost-rimed iron gate latch outside Veyr Keep: a narrow strip of dark-green wool ribbon from Hana's clinic cuff. No struggle—she stepped straight into the fortress on her own feet.",
            "Hana Trace 3/3 (Keep Gate) — Snagged cuff ribbon on the Keep iron latch; she walked straight inside to reason with Soren."));

        m.addWaypoint(new Waypoint(13, 18, "VEYR OLD BARRACKS", MapId.VEYR_BARRACKS, 25, 10, false));
        m.addWaypoint(new Waypoint(18, 2, "THE SLUICE BRIDGE", MapId.SLUICE_BRIDGE, 12, 16, true));
        m.addWaypoint(new Waypoint(16, 17, "VALLEY WORLD MAP", null, 0, 0, false));
        return m;
    }

    /**
     * 06 — THE SLUICE BRIDGE (Act IV Climax):
     * Continuous edge-to-edge glacier river gorge beneath a narrow ice-slick catwalk & Frost-Weir dam.
     * Stone viaduct piers support every rune pillar; enclosed stone weir machinery deck & keep gatehouse wall!
     */
    private static GameMap buildSluiceBridge() {
        GameMap m = new GameMap(MapId.SLUICE_BRIDGE, 26, 20, 12, 17,
            "Royal horns echo up the glacier gorge. Ice coats the narrow catwalk above the weir.",
            new Color(118, 152, 196, 40), 0.42f, new Color(18, 28, 44), new Color(76, 104, 134), false);
        fill(m, 2); // Continuous wide dark glacier gorge river edge-to-edge!

        // North Glacier Dam Bank (deep 4-tile snow ledge so trees NEVER touch water or north chasm!)
        rect(m, 0, 0, 25, 0, 8);
        rect(m, 0, 1, 25, 4, 10);
        rect(m, 8, 2, 17, 4, 7);
        rect(m, 8, 1, 17, 1, 14);   // North stone dam parapet wall
        rect(m, 8, 2, 8, 4, 14);    // West winch housing wall
        rect(m, 17, 2, 17, 4, 14);  // East winch housing wall

        // South Glacier Approach Bank (3-tile snowbank so trees/rocks stay 100% clear of waterline & south chasm!)
        rect(m, 0, 18, 25, 19, 8);
        rect(m, 0, 15, 25, 17, 10);
        rect(m, 10, 19, 15, 19, 14);

        // Narrow Ice-Slick Sluice Catwalk + Solid 2x2 Stone Viaduct Bastion Piers underneath every Rune Pillar!
        rect(m, 10, 3, 15, 18, 3);
        rect(m, 10, 5, 10, 13, 11);
        rect(m, 15, 5, 15, 13, 11);
        rect(m, 8, 5, 9, 6, 7);     rect(m, 16, 5, 17, 6, 7);
        rect(m, 8, 9, 9, 10, 7);    rect(m, 16, 9, 17, 10, 7);
        rect(m, 8, 13, 9, 14, 7);   rect(m, 16, 13, 17, 14, 7);

        // Weir Runes (centered solidly on 2-tile stone viaduct piers!), Frozen Winch Levers & Wind-Lashed Approach Lanterns
        m.addProp(9, 5, PropKind.RUNE_PILLAR);
        m.addProp(16, 5, PropKind.RUNE_PILLAR);
        m.addProp(9, 9, PropKind.RUNE_PILLAR);
        m.addProp(16, 9, PropKind.RUNE_PILLAR);
        m.addProp(9, 13, PropKind.RUNE_PILLAR);
        m.addProp(16, 13, PropKind.RUNE_PILLAR);
        m.addProp(9, 3, PropKind.WINCH_LEVER);
        m.addProp(16, 3, PropKind.WINCH_LEVER);
        m.addProp(11, 15, PropKind.LANTERN_POST);     // 100% on stone catwalk flanking entrance!
        m.addProp(14, 15, PropKind.LANTERN_POST);

        // Natural Alpine Cliff Framing (100% seated inland on snow rows 3 & 16 — ZERO water/chasm overhang!)
        m.addProp(1, 3, PropKind.ROCK_ICE);
        m.addProp(3, 3, PropKind.TREE_WINTER_CONIFER);
        m.addProp(6, 3, PropKind.ROCK_SNOW);
        m.addProp(19, 3, PropKind.ROCK_SNOW);
        m.addProp(22, 3, PropKind.TREE_WINTER_CONIFER);
        m.addProp(24, 3, PropKind.ROCK_ICE);
        m.addProp(2, 16, PropKind.ROCK_ICE);
        m.addProp(4, 17, PropKind.TREE_WINTER_CONIFER);
        m.addProp(6, 16, PropKind.ROCK_ICE);
        m.addProp(7, 16, PropKind.BUSH_FROST);
        m.addProp(8, 16, PropKind.ROCK_SNOW);
        m.addProp(17, 16, PropKind.ROCK_SNOW);
        m.addProp(18, 16, PropKind.BUSH_FROST);
        m.addProp(19, 16, PropKind.ROCK_ICE);
        m.addProp(21, 17, PropKind.TREE_WINTER_CONIFER);
        m.addProp(23, 16, PropKind.ROCK_ICE);
        m.addProp(12, 11, PropKind.FROST_PATCH);
        m.addProp(13, 13, PropKind.FROST_PATCH);

        m.npcs.add(new NPC("soren_final", "Soren", "THE LEDGER'S HEIR", "soren", 12, 7, TILE, false, true, "soren"));
        m.addWaypoint(new Waypoint(12, 18, "VEYR KEEP", MapId.VEYR_KEEP, 18, 3, false));
        return m;
    }
}
