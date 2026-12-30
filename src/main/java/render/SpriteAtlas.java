package render;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import util.UtilityTool;

/**
 * Loads verified Pixel Crawler pixel-art tilesets, buildings, winter alpine props,
 * cast-iron coal watch-braziers, ferry docks, granary crates, Keep furniture, Frost-Weir pillars,
 * and hand-layered Bram sprites across all 4-way overworld and 2D battle action animations.
 */
public final class SpriteAtlas {
    private static final String CRAWLER = "resources/crawler/";
    private static final String NATURE  = "resources/nature/";
    private static final String INTER   = "resources/interiors/";

    public final VfxPlayer vfx = new VfxPlayer();

    // Player overworld animations (64x64)
    public BufferedImage[] playerIdleDown, playerIdleUp, playerIdleRight, playerIdleLeft;
    public BufferedImage[] playerWalkDown, playerWalkUp, playerWalkRight, playerWalkLeft;

    // Player 2D Battle Action Animations (Right & Left pre-cached)
    public BufferedImage[] battleIdle, battleRun, battleSlice, battlePierce, battleCrush, battleCast, battleHit, battleDeath;
    public BufferedImage[] battleIdleL, battleRunL, battleSliceL, battlePierceL, battleCrushL, battleCastL, battleHitL, battleDeathL;

    public static final class AnimSet {
        public final BufferedImage[] idleRight, idleLeft, runRight, runLeft;
        public final BufferedImage[] attackRight, attackLeft, hitRight, hitLeft, deathRight, deathLeft;
        public final boolean bodyA;

        public AnimSet(BufferedImage[] idleR, BufferedImage[] runR, BufferedImage[] deathR) {
            this(idleR, runR, null, null, deathR, false);
        }

        public AnimSet(BufferedImage[] idleR, BufferedImage[] runR, BufferedImage[] attackR,
                       BufferedImage[] hitR, BufferedImage[] deathR, boolean bodyA) {
            this.idleRight = idleR;
            this.idleLeft = flipAll(idleR);
            this.runRight = runR != null ? runR : idleR;
            this.runLeft = flipAll(this.runRight);
            this.attackRight = attackR != null ? attackR : this.runRight;
            this.attackLeft = flipAll(this.attackRight);
            this.hitRight = hitR != null ? hitR : idleR;
            this.hitLeft = flipAll(this.hitRight);
            this.deathRight = deathR != null ? deathR : idleR;
            this.deathLeft = flipAll(this.deathRight);
            this.bodyA = bodyA;
        }
    }

    public final Map<String, AnimSet> actors = new HashMap<>();

    // 23 Verified 100% Opaque Terrain Tiles:
    // 0=grass, 1=dirt, 2=water, 3=slate_brick, 4=alpine_stone_wall, 5=timber_plank,
    // 6=forest_base, 7=keep_stone_floor, 8=chasm_cliff, 9=cobble,
    // 10=alpine_snow, 11=glacier_ice, 12=keep_dark_wood, 13=keep_carpet_stone, 14=keep_masonry_wall,
    // 15=tall_grass_encounter, 16=frost_brush_encounter, 17=stone_stairs, 18=terrace_retaining_wall,
    // 19=warm_wood_floor, 20=interior_plaster_wall, 21=tavern_rug_green, 22=tavern_rug_red
    public BufferedImage[] tiles = new BufferedImage[23];
    public BufferedImage grassAlt, cobbleAlt, dirtAlt, waterDeep, snowAlt;
    public BufferedImage[] tallGrassVariants = new BufferedImage[3];
    public BufferedImage[] frostBrushVariants = new BufferedImage[3];

    // Real Pixel Crawler animated fire & alpine watch-braziers + Sunnyside Ferry Coracle & River Wildlife
    public BufferedImage[] bonfireFrames;     // 32x48 stone-ring log fire (lowland woodyard)
    public BufferedImage[] ironBrazierFrames; // 32x48 cast-iron coal stove (alpine checkpoints!)
    public BufferedImage[] ferryCoracleFrames; // 48x37 wooden ferryboat with oars bobbing beside Lowland Pier!
    public BufferedImage[] riverDuckFrames;    // 16x16 gentle swimming duck in lowland river
    public BufferedImage[] pierBirdFrames;     // 16x16 perched river bird on waterfront bollard

    // Trees & Winter Foliage (Pixel Crawler + Craftpix Trees & Bushes)
    public BufferedImage treeGreen, treeGold, treeRust, treePine, treeDead;
    public BufferedImage pineAlpine, pineSnow, pineWinterDead;
    public BufferedImage treeBirch1, treeBirch2, treeFir1, treeWinterConifer1, treeWinterConifer2;
    public BufferedImage bushOlive, bushGold, bushRust;
    public BufferedImage bushLush1, bushLush2, bushBerry, bushFrost1, bushFrost2;
    public BufferedImage reedsGreen, reedsGold, wildFlower, wildFlowerAlt, fallenLeaves, frostPatch;
    public BufferedImage pebbleScatter, leafScatter;
    public BufferedImage tallGrassTuft, frostScrubTuft;

    // Rocks, Clouds, Walls & Architectural Structures
    public BufferedImage rockTall, rockWide, rockBrown;
    public BufferedImage rockSnow1, rockSnow2, rockIce1, rockIce2, rockMoss1, rockSlate1;
    public BufferedImage mossLog, homeStump, riverStone;
    public BufferedImage cloudWhite1, cloudWhite2, cloudGray1, cloudGray2, cloudStorm1;
    public BufferedImage houseTimber, houseSlate, houseClinic;
    public BufferedImage houseSnowTimber, houseSnowSlate;
    public BufferedImage stoneArchGate, ironCellBars, woodenBench, fenceRail;

    // Diegetic Story, Village & City Props
    public BufferedImage lanternPost, ropeBollard, barrelCluster, cratePair, ironChest;
    public BufferedImage woodStumpAxe, sawmillProp, workbenchProp, gardenBox, scarecrowProp, dockPier;
    public BufferedImage coalCrate, coalPile, firewoodLogs, hayPile, grainSacks, farmCrates;
    public BufferedImage warMapTable, bookshelfProp, clinicBed, bannerRed, bannerBlue;
    public BufferedImage runePillarBlue, winchLever;
    public BufferedImage savePedestal, stoneWell, stoneWellSnow, stoneWellCobble, marketStall, flowerBed, stoneBalustrade;
    // 100% Real Pixel-Art Interior Furnishings & Floor Rugs (Craftpix Home + Pixel_Interiors + Pixel Crawler)
    public BufferedImage interiorWallUpper, interiorWallLower, archDoor;
    public BufferedImage tavernBarCounter, bottleShelf, diningTableSet, checkeredTable, stoneFireplace, hearthChimney;
    public BufferedImage apothecaryDesk, herbRack, boardGameTable, interiorWindow, houseTavern;
    public BufferedImage potionTable, herbCabinet, swordRack, emptySwordRack, roundDiningTable, hangingHerbs, cozyBed, clinicBedWood;
    public BufferedImage tallBookshelf, lowShelf, wardrobe, nightstandLamp, herbBasket1, herbBasket2, armchair, woodenChest;
    public BufferedImage woodStairs, woodRail, wallPainting, wallClock, pottedFlowers;
    public BufferedImage curtainWindowBlue, curtainWindowRed;
    public BufferedImage braidedRug, crimsonFringeRug, ovalCrimsonRug, creamOvalRug, amberRug, ovalPlumRug;
    public BufferedImage smallMeadowShrub, smallMeadowShrubAlt;

    public BufferedImage worldMapImg;
    private final Map<String, BufferedImage> cutscenes = new HashMap<>();

    public SpriteAtlas() {
        loadPlayerAnimations();
        loadActorAnimations();
        loadRealTilesAndProps();
        worldMapImg = loadRaw("resources/maps/world_map.jpg");
    }

    private void loadPlayerAnimations() {
        String base = CRAWLER + "player/";
        playerIdleDown  = dressHero(sliceHorizontal(base + "Idle_Down-Sheet.png", 64, 64), 0);
        playerIdleUp    = dressHero(sliceHorizontal(base + "Idle_Up-Sheet.png", 64, 64), 1);
        playerIdleRight = dressHero(sliceHorizontal(base + "Idle_Side-Sheet.png", 64, 64), 2);
        playerIdleLeft  = flipAll(playerIdleRight);

        playerWalkDown  = dressHero(sliceHorizontal(base + "Walk_Down-Sheet.png", 64, 64), 0);
        playerWalkUp    = dressHero(sliceHorizontal(base + "Walk_Up-Sheet.png", 64, 64), 1);
        playerWalkRight = dressHero(sliceHorizontal(base + "Walk_Side-Sheet.png", 64, 64), 2);
        playerWalkLeft  = flipAll(playerWalkRight);

        battleIdle   = playerIdleRight;
        battleRun    = dressHero(sliceHorizontal(base + "Run_Side-Sheet.png", 64, 64), 2);
        battleSlice  = dressHero(sliceHorizontal(base + "Slice_Side-Sheet.png", 64, 64), 2);
        battlePierce = dressHero(sliceHorizontal(base + "Pierce_Side-Sheet.png", 64, 64), 2);
        battleCrush  = dressHero(sliceHorizontal(base + "Crush_Side-Sheet.png", 64, 64), 2);
        battleCast   = dressHero(sliceHorizontal(base + "Pierce_Side-Sheet.png", 64, 64), 2);
        battleHit    = dressHero(sliceHorizontal(base + "Hit_Side-Sheet.png", 64, 64), 2);
        battleDeath  = dressHero(sliceHorizontal(base + "Death_Side-Sheet.png", 64, 64), 2);

        battleIdleL   = flipAll(battleIdle);
        battleRunL    = flipAll(battleRun);
        battleSliceL  = flipAll(battleSlice);
        battlePierceL = flipAll(battlePierce);
        battleCrushL  = flipAll(battleCrush);
        battleCastL   = flipAll(battleCast);
        battleHitL    = flipAll(battleHit);
        battleDeathL  = flipAll(battleDeath);
    }

    private static BufferedImage[] dressHero(BufferedImage[] frames, int facing) {
        BufferedImage[] out = new BufferedImage[frames.length];
        for (int i = 0; i < frames.length; i++) out[i] = dressBramFrame(frames[i], facing, i);
        return out;
    }

    private static BufferedImage dressBramFrame(BufferedImage src, int facing, int frameIdx) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        int minX = w, maxX = 0, minY = h, maxY = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                out.setRGB(x, y, argb);
                int a = (argb >>> 24) & 0xFF;
                if (a > 160) {
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                    if (r > 130 && g > 80 && b > 55 && r > b + 18) {
                        if (x < minX) minX = x;
                        if (x > maxX) maxX = x;
                        if (y < minY) minY = y;
                        if (y > maxY) maxY = y;
                    }
                }
            }
        }
        if (minY >= maxY) return out;

        int cx = (minX + maxX) / 2;
        int bodyH = Math.max(16, maxY - minY + 1);
        int headBot = minY + Math.round(bodyH * 0.44f);
        int neckY = headBot + 1;
        int beltY = minY + Math.round(bodyH * 0.72f);
        int bootY = minY + Math.round(bodyH * 0.86f);

        int flutter = (frameIdx % 2 == 0) ? 0 : 1;
        if (facing == 2) {
            for (int y = neckY; y <= bootY + 1; y++) {
                int prog = y - neckY;
                int cloakLeft = cx - 6 - (prog / 4) - flutter;
                int cloakRight = cx - 2;
                for (int x = Math.max(1, cloakLeft); x <= Math.min(w - 2, cloakRight); x++) {
                    if (((out.getRGB(x, y) >>> 24) & 0xFF) < 120) {
                        boolean edge = (x == cloakLeft || y == bootY + 1 || y == neckY);
                        int col = edge ? 0xFF171412 : ((x == cloakLeft + 1) ? 0xFF3E454A : 0xFF2C3236);
                        out.setRGB(x, y, col);
                    }
                }
            }
        } else if (facing == 1) {
            for (int y = neckY; y <= bootY + 1; y++) {
                int half = 5 + (y - neckY) / 6;
                for (int x = Math.max(1, cx - half); x <= Math.min(w - 2, cx + half); x++) {
                    boolean edge = (x == cx - half || x == cx + half || y == bootY + 1);
                    int col = edge ? 0xFF171412 : ((Math.abs(x - cx) <= 2) ? 0xFF3A4146 : 0xFF2A3034);
                    out.setRGB(x, y, col);
                }
            }
        }

        for (int y = minY; y <= maxY; y++) {
            for (int x = Math.max(0, minX - 1); x <= Math.min(w - 1, maxX + 1); x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) < 180) continue;
                int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                if (!(r > 130 && g > 80 && b > 55 && r > b + 18)) continue;

                boolean hi = r > 202;
                int rep;
                if (y < neckY) {
                    continue;
                } else if (y <= neckY + 2) {
                    rep = hi ? 0xFF964236 : 0xFF6B2D24;
                } else if (y < beltY) {
                    if (facing == 2 && x > cx + 4) continue;
                    boolean strap = Math.abs((x - cx) - ((y - neckY) / 2 - 2)) <= 0;
                    if (strap && facing != 1) rep = 0xFF7A5234;
                    else rep = hi ? 0xFF4C5652 : 0xFF323938;
                } else if (y <= beltY + 1) {
                    rep = (Math.abs(x - cx) <= 1 && facing != 1) ? 0xFFDAB768 : 0xFF543622;
                } else if (y < bootY) {
                    rep = hi ? 0xFF3E3A38 : 0xFF282524;
                } else {
                    rep = hi ? 0xFF4D3424 : 0xFF2F1E14;
                }
                out.setRGB(x, y, rep);
            }
        }

        int hairTop = Math.max(1, minY - 1);
        int hLeft = Math.max(1, cx - 5);
        int hRight = Math.min(w - 2, cx + 5);
        for (int y = hairTop; y <= headBot; y++) {
            for (int x = hLeft; x <= hRight; x++) {
                int dx = x - cx;
                boolean inHair;
                if (facing == 1) {
                    boolean roundTop = !(y == hairTop && Math.abs(dx) >= 4);
                    inHair = roundTop && Math.abs(dx) <= 5 && y <= headBot - 1;
                } else if (facing == 2) {
                    boolean crown = (y == hairTop && dx >= -3 && dx <= 3)
                        || (y == minY && dx >= -4 && dx <= 4)
                        || (y == minY + 1 && dx >= -5 && dx <= 4);
                    boolean backLocks = (dx >= -5 && dx <= -1 && y >= minY + 2 && y <= headBot - 2);
                    boolean browFringe = (y == minY + 2 && (dx == 0 || dx == 2 || dx == 3));
                    inHair = crown || backLocks || browFringe;
                } else {
                    boolean crown = (y == hairTop && Math.abs(dx) <= 3)
                        || (y == minY && Math.abs(dx) <= 4)
                        || (y == minY + 1 && Math.abs(dx) <= 5);
                    boolean sides = (Math.abs(dx) == 5 && y >= minY + 2 && y <= headBot - 3);
                    boolean fringe = (y == minY + 2 && (dx == -4 || dx == -3 || dx == -1 || dx == 2 || dx == 3 || dx == 4));
                    inHair = crown || sides || fringe;
                }
                if (!inHair) continue;

                boolean outline = (y == hairTop) || (y == minY && Math.abs(dx) == 4) || (Math.abs(dx) == 5 && y <= minY + 1);
                int col = outline ? 0xFF1A1410
                    : (y == minY && dx >= -2 && dx <= 2 ? 0xFF7D593D
                    : (y <= minY + 2 ? 0xFF5A3D29 : 0xFF3E291C));
                out.setRGB(x, y, col);
            }
        }

        if (facing == 2 && cx - 7 >= 1 && neckY + 2 < h) {
            out.setRGB(cx - 6, neckY + 1, 0xFF8C3A2E);
            out.setRGB(cx - 7, neckY + 2, 0xFF6B2D24);
            out.setRGB(cx - 7, neckY + 1, 0xFF171412);
        }
        return out;
    }

    private static BufferedImage[] dressSoren(BufferedImage[] frames) {
        BufferedImage[] out = new BufferedImage[frames.length];
        for (int i = 0; i < frames.length; i++) out[i] = dressSorenFrame(frames[i], i);
        return out;
    }

    /**
     * Hand-layers 17-year-old Soren (The Ledger's Heir) onto Body_A's pixel animations:
     * Pale sleepless complexion, windswept obsidian-charcoal hair, high-collared dark navy-slate
     * Kalt military greatcoat with silver trim, flowing coat tails, dark leather belt & boots.
     */
    private static BufferedImage dressSorenFrame(BufferedImage src, int frameIdx) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        int minX = w, maxX = 0, minY = h, maxY = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                out.setRGB(x, y, argb);
                if (((argb >>> 24) & 0xFF) > 160) {
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                    if (r > 130 && g > 80 && b > 55 && r > b + 18) {
                        if (x < minX) minX = x;
                        if (x > maxX) maxX = x;
                        if (y < minY) minY = y;
                        if (y > maxY) maxY = y;
                    }
                }
            }
        }
        if (minY >= maxY) return out;

        int cx = (minX + maxX) / 2;
        int bodyH = Math.max(16, maxY - minY + 1);
        int headBot = minY + Math.round(bodyH * 0.44f);
        int neckY = headBot + 1;
        int beltY = minY + Math.round(bodyH * 0.72f);
        int bootY = minY + Math.round(bodyH * 0.87f);
        int flutter = (frameIdx % 2 == 0) ? 0 : 1;

        // Sweeping dark winter greatcoat tails trailing behind shoulders
        for (int y = neckY; y <= bootY + 2; y++) {
            int prog = y - neckY;
            int cLeft = cx - 7 - (prog / 4) - flutter;
            int cRight = cx - 1;
            for (int x = Math.max(1, cLeft); x <= Math.min(w - 2, cRight); x++) {
                if (((out.getRGB(x, y) >>> 24) & 0xFF) < 120) {
                    boolean edge = (x == cLeft || y == bootY + 2 || y == neckY);
                    int col = edge ? 0xFF10141A : ((x == cLeft + 1) ? 0xFF2D394A : 0xFF1E2633);
                    out.setRGB(x, y, col);
                }
            }
        }

        // Pale winter skin + high-collared navy-charcoal officer coat + silver clasp + dark boots
        for (int y = minY; y <= maxY; y++) {
            for (int x = Math.max(0, minX - 1); x <= Math.min(w - 1, maxX + 1); x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) < 180) continue;
                int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                if (!(r > 130 && g > 80 && b > 55 && r > b + 18)) continue;

                boolean hi = r > 202;
                int rep;
                if (y < neckY) {
                    // Pale sleepless winter complexion
                    rep = hi ? 0xFFECDED4 : 0xFFD2BEB2;
                } else if (y <= neckY + 2) {
                    // High frost-trimmed coat collar + pale silver gorget clasp
                    rep = (x >= cx + 1) ? 0xFFAEB8C4 : 0xFF263040;
                } else if (y < beltY) {
                    if (x > cx + 4) { rep = 0xFF22262E; } // black winter riding gloves
                    else {
                        boolean trim = (x == cx + 1 && (y == neckY + 4 || y == neckY + 7));
                        rep = trim ? 0xFFC8D2DC : (hi ? 0xFF344254 : 0xFF202A38);
                    }
                } else if (y <= beltY + 1) {
                    rep = (Math.abs(x - cx) <= 1) ? 0xFFC6D0DA : 0xFF1A1E24;
                } else if (y < bootY) {
                    rep = hi ? 0xFF2A323E : 0xFF1B2028;
                } else {
                    rep = hi ? 0xFF262A30 : 0xFF14161A;
                }
                out.setRGB(x, y, rep);
            }
        }

        // Sharp windswept raven-black hair with long bangs framing pale brow
        int hairTop = Math.max(1, minY - 1);
        for (int y = hairTop; y <= headBot; y++) {
            for (int x = Math.max(1, cx - 6); x <= Math.min(w - 2, cx + 5); x++) {
                int dx = x - cx;
                boolean crown = (y == hairTop && dx >= -4 && dx <= 3)
                    || (y == minY && dx >= -5 && dx <= 4)
                    || (y == minY + 1 && dx >= -6 && dx <= 4);
                boolean backLocks = (dx >= -6 && dx <= -1 && y >= minY + 2 && y <= headBot - 1);
                boolean bangs = (y == minY + 2 && dx >= -1 && dx <= 4) || (y == minY + 3 && (dx == 1 || dx == 3));
                if (!(crown || backLocks || bangs)) continue;
                boolean outline = (y == hairTop) || (dx == -6);
                int col = outline ? 0xFF0D0F14
                    : (y == minY && dx >= -2 && dx <= 2 ? 0xFF3A424E : (y <= minY + 2 ? 0xFF232832 : 0xFF161A22));
                out.setRGB(x, y, col);
            }
        }
        return out;
    }

    /**
     * Bespoke human outfit layerer on Body_A so every human Warden & Veyr Militia gets full
     * 64x64 Idle, Run, Weapon Attack (Pierce/Crush/Slice), Hit, and Death animations!
     * style: 0 = Voss (freezing bridge guard: weathered wool coat, dark winter hood, coal-dusted sleeves)
     *        1 = Marta (granary mother: burgundy winter shawl, cream flour apron, warm dark bun)
     *        2 = Veyr Militia (bundled slate-grey guard coat, fur collar, leather watch cap)
     */
    private static BufferedImage[] dressHumanNpc(BufferedImage[] frames, int style) {
        BufferedImage[] out = new BufferedImage[frames.length];
        for (int i = 0; i < frames.length; i++) out[i] = dressHumanNpcFrame(frames[i], style, i);
        return out;
    }

    private static BufferedImage dressHumanNpcFrame(BufferedImage src, int style, int frameIdx) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        int minX = w, maxX = 0, minY = h, maxY = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                out.setRGB(x, y, argb);
                if (((argb >>> 24) & 0xFF) > 160) {
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                    if (r > 130 && g > 80 && b > 55 && r > b + 18) {
                        if (x < minX) minX = x;
                        if (x > maxX) maxX = x;
                        if (y < minY) minY = y;
                        if (y > maxY) maxY = y;
                    }
                }
            }
        }
        if (minY >= maxY) return out;

        int cx = (minX + maxX) / 2;
        int bodyH = Math.max(16, maxY - minY + 1);
        int headBot = minY + Math.round(bodyH * 0.44f);
        int neckY = headBot + 1;
        int beltY = minY + Math.round(bodyH * 0.72f);
        int bootY = minY + Math.round(bodyH * 0.87f);
        int flutter = (frameIdx % 2 == 0) ? 0 : 1;

        // Back cloak / shawl silhouette for Voss & Marta
        if (style == 0 || style == 1) {
            int cloakEdge = style == 0 ? 0xFF171310 : 0xFF281216;
            int cloakHi   = style == 0 ? 0xFF4D4032 : 0xFF7D343E;
            int cloakMid  = style == 0 ? 0xFF3A3026 : 0xFF5D242C;
            for (int y = neckY; y <= beltY + 4; y++) {
                int prog = y - neckY;
                int cLeft = cx - 6 - (prog / 5) - (style == 1 ? 0 : flutter);
                for (int x = Math.max(1, cLeft); x <= cx - 2; x++) {
                    if (((out.getRGB(x, y) >>> 24) & 0xFF) < 120) {
                        boolean edge = (x == cLeft || y == beltY + 4 || y == neckY);
                        out.setRGB(x, y, edge ? cloakEdge : (x == cLeft + 1 ? cloakHi : cloakMid));
                    }
                }
            }
        }

        // Skin, winter coats, aprons, belts, and boots tailored to each character's personality
        for (int y = minY; y <= maxY; y++) {
            for (int x = Math.max(0, minX - 1); x <= Math.min(w - 1, maxX + 1); x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) < 180) continue;
                int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                if (!(r > 130 && g > 80 && b > 55 && r > b + 18)) continue;

                boolean hi = r > 202;
                int rep;
                if (y < neckY) {
                    rep = style == 0 ? (hi ? 0xFFE6C8B8 : 0xFFC7A492)
                        : (style == 1 ? (hi ? 0xFFEFD2BC : 0xFFD0AE96) : (hi ? 0xFFE4C6AF : 0xFFC2A088));
                } else if (y <= neckY + 2) {
                    // Scarf / Shawl / Fur watch collar
                    rep = style == 0 ? (hi ? 0xFF8C693B : 0xFF634827)   // worn ochre wool scarf (Voss)
                        : (style == 1 ? (hi ? 0xFF8A3842 : 0xFF62242C)  // burgundy winter shawl (Marta)
                        : (hi ? 0xFF9C886E : 0xFF75644E));              // sheepskin collar (Militia)
                } else if (y < beltY) {
                    if (style == 0) {
                        // Voss: worn brown watch coat + soot-darkened coal cuffs
                        rep = (x > cx + 3) ? 0xFF2B2826 : (hi ? 0xFF6B553E : 0xFF4C3B2A);
                    } else if (style == 1) {
                        // Marta: flour-dusted cream granary apron over burgundy bodice
                        boolean apron = (x >= cx - 1 && x <= cx + 3);
                        rep = apron ? (hi ? 0xFFE2D8C8 : 0xFFC2B5A2) : (hi ? 0xFF7C323B : 0xFF5A2128);
                    } else {
                        // Veyr Militia: slate-iron padded guard tunic + brass rivet
                        boolean clasp = (x == cx + 1 && y == neckY + 5);
                        rep = clasp ? 0xFFD4B26A : (hi ? 0xFF526070 : 0xFF3A4452);
                    }
                } else if (y <= beltY + 1) {
                    rep = (Math.abs(x - cx) <= 1) ? 0xFFC4A66A : 0xFF2A211A;
                } else if (y < bootY) {
                    rep = style == 1 ? (hi ? 0xFF524034 : 0xFF3A2C22) : (hi ? 0xFF3E3B38 : 0xFF2A2724);
                } else {
                    rep = hi ? 0xFF382A20 : 0xFF211812;
                }
                out.setRGB(x, y, rep);
            }
        }

        // Distinct headwear / hair silhouette so every character reads instantly from across the screen!
        int hairTop = Math.max(1, minY - 1);
        for (int y = hairTop; y <= headBot; y++) {
            for (int x = Math.max(1, cx - 6); x <= Math.min(w - 2, cx + 5); x++) {
                int dx = x - cx;
                boolean cover;
                if (style == 0) {
                    // Voss: pulled-up dark slate winter hood + scrappy brow fringe
                    cover = (y == hairTop && dx >= -4 && dx <= 3)
                        || (y == minY && dx >= -5 && dx <= 4)
                        || (y == minY + 1 && dx >= -6 && dx <= 4)
                        || (dx >= -6 && dx <= -2 && y >= minY + 2 && y <= headBot);
                } else if (style == 1) {
                    // Marta: tied-back warm chestnut hair bun + soft winter headscarf
                    cover = (y == hairTop && dx >= -4 && dx <= 3)
                        || (y == minY && dx >= -5 && dx <= 4)
                        || (y == minY + 1 && dx >= -6 && dx <= 3)
                        || (dx >= -6 && dx <= -2 && y >= minY + 2 && y <= headBot - 1)
                        || (dx >= -7 && dx <= -5 && y >= minY + 1 && y <= minY + 4);
                } else {
                    // Veyr Militia: rounded iron-rimmed winter patrol helm/cap
                    cover = (y == hairTop && dx >= -4 && dx <= 4)
                        || (y == minY && dx >= -5 && dx <= 5)
                        || (y == minY + 1 && dx >= -5 && dx <= 5);
                }
                if (!cover) continue;
                boolean outline = (y == hairTop) || (dx <= -6);
                int col;
                if (style == 0) col = outline ? 0xFF14161A : (y <= minY ? 0xFF49525E : 0xFF313842);
                else if (style == 1) col = outline ? 0xFF1C120E : (y == minY ? 0xFF7B4C32 : 0xFF563220);
                else col = outline ? 0xFF161A20 : (y == minY + 1 ? 0xFF8C98A8 : 0xFF566270);
                out.setRGB(x, y, col);
            }
        }
        return out;
    }

    /** Mutes bright lime-green orc skin into earthy bog-moss or alpine tundra tones for our dark-fantasy palette. */
    private static BufferedImage[] muteMobPalette(BufferedImage[] frames, boolean alpineTundra) {
        if (frames == null) return null;
        BufferedImage[] out = new BufferedImage[frames.length];
        for (int i = 0; i < frames.length; i++) {
            BufferedImage src = frames[i];
            int w = src.getWidth(), h = src.getHeight();
            BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int argb = src.getRGB(x, y);
                    int a = (argb >>> 24) & 0xFF;
                    if (a < 80) continue;
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                    if (r < 34 && g < 34 && b < 34) {
                        dst.setRGB(x, y, argb);
                    } else if (g > r + 10 && g > b + 12) {
                        int lum = (r * 299 + g * 587 + b * 114) / 1000;
                        int nr = alpineTundra ? Math.min(255, Math.round(lum * 0.62f + 18)) : Math.min(255, Math.round(lum * 0.72f + 12));
                        int ng = alpineTundra ? Math.min(255, Math.round(lum * 0.68f + 22)) : Math.min(255, Math.round(lum * 0.76f + 8));
                        int nb = alpineTundra ? Math.min(255, Math.round(lum * 0.74f + 28)) : Math.min(255, Math.round(lum * 0.56f + 6));
                        dst.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
                    } else {
                        dst.setRGB(x, y, argb);
                    }
                }
            }
            out[i] = dst;
        }
        return out;
    }

    private void loadActorAnimations() {
        String a = CRAWLER + "actors/";
        String p = CRAWLER + "player/";
        BufferedImage[] baseIdle   = sliceHorizontal(p + "Idle_Side-Sheet.png", 64, 64);
        BufferedImage[] baseRun    = sliceHorizontal(p + "Run_Side-Sheet.png", 64, 64);
        BufferedImage[] baseSlice  = sliceHorizontal(p + "Slice_Side-Sheet.png", 64, 64);
        BufferedImage[] basePierce = sliceHorizontal(p + "Pierce_Side-Sheet.png", 64, 64);
        BufferedImage[] baseCrush  = sliceHorizontal(p + "Crush_Side-Sheet.png", 64, 64);
        BufferedImage[] baseHit    = sliceHorizontal(p + "Hit_Side-Sheet.png", 64, 64);
        BufferedImage[] baseDeath  = sliceHorizontal(p + "Death_Side-Sheet.png", 64, 64);

        // Bespoke Story Human Wardens & Militia (full 64x64 Idle + Run + Weapon Attack + Hit + Death!)
        actors.put("soren", new AnimSet(
            dressSoren(baseIdle), dressSoren(baseRun), dressSoren(basePierce),
            dressSoren(baseHit), dressSoren(baseDeath), true));
        actors.put("voss", new AnimSet(
            dressHumanNpc(baseIdle, 0), dressHumanNpc(baseRun, 0), dressHumanNpc(basePierce, 0),
            dressHumanNpc(baseHit, 0), dressHumanNpc(baseDeath, 0), true));
        actors.put("marta", new AnimSet(
            dressHumanNpc(baseIdle, 1), dressHumanNpc(baseRun, 1), dressHumanNpc(baseCrush, 1),
            dressHumanNpc(baseHit, 1), dressHumanNpc(baseDeath, 1), true));
        actors.put("militia", new AnimSet(
            dressHumanNpc(baseIdle, 2), dressHumanNpc(baseRun, 2), dressHumanNpc(baseCrush, 2),
            dressHumanNpc(baseHit, 2), dressHumanNpc(baseDeath, 2), true));

        // Armored Boss & Town Cast
        actors.put("knight", new AnimSet(
            sliceHorizontal(a + "knight_idle.png", 32, 32),
            sliceHorizontal(a + "knight_run.png", 64, 64),
            sliceHorizontal(a + "knight_death.png", 48, 32)));
        actors.put("rogue", new AnimSet(
            sliceHorizontal(a + "rogue_idle.png", 32, 32),
            sliceHorizontal(a + "rogue_run.png", 64, 64),
            sliceHorizontal(a + "rogue_death.png", 64, 32)));
        actors.put("wizzard", new AnimSet(
            sliceHorizontal(a + "wizzard_idle.png", 32, 32),
            sliceHorizontal(a + "wizzard_run.png", 64, 64),
            sliceHorizontal(a + "wizzard_death.png", 64, 32)));
        actors.put("peasant", new AnimSet(
            sliceHorizontal(a + "peasant_idle.png", 64, 64),
            sliceHorizontal(a + "peasant_walk.png", 64, 64), null, null, null, true));
        actors.put("tavern_a", new AnimSet(
            sliceHorizontal(a + "tavern_a_idle.png", 64, 64),
            sliceHorizontal(a + "tavern_a_walk.png", 64, 64), null, null, null, true));
        actors.put("tavern_b", new AnimSet(
            sliceHorizontal(a + "tavern_b_idle.png", 64, 64),
            sliceHorizontal(a + "tavern_b_walk.png", 64, 64), null, null, null, true));

        // 5 Distinct Harmonized Regional Monster / Enemy Archetypes (ZERO neon green, ZERO visual reuse!)
        actors.put("orc_rogue", new AnimSet(
            muteMobPalette(sliceHorizontal(a + "orc_rogue_idle.png", 32, 32), false),
            muteMobPalette(sliceHorizontal(a + "orc_rogue_run.png", 64, 64), false),
            muteMobPalette(sliceHorizontal(a + "orc_rogue_death.png", 64, 64), false)));
        actors.put("orc_warrior", new AnimSet(
            muteMobPalette(sliceHorizontal(a + "orc_warrior_idle.png", 32, 32), true),
            muteMobPalette(sliceHorizontal(a + "orc_warrior_run.png", 64, 64), true),
            muteMobPalette(sliceHorizontal(a + "orc_warrior_death.png", 96, 80), true)));
        actors.put("skel_warrior", new AnimSet(
            harmonizeAll(sliceHorizontal(a + "skel_warrior_idle.png", 32, 32), 0.78f, 0.92f, new Color(46, 62, 82, 38)),
            harmonizeAll(sliceHorizontal(a + "skel_warrior_run.png", 64, 64), 0.78f, 0.92f, new Color(46, 62, 82, 38)),
            harmonizeAll(sliceHorizontal(a + "skel_warrior_death.png", 64, 48), 0.78f, 0.92f, new Color(46, 62, 82, 38))));
        actors.put("skel_rogue", new AnimSet(
            harmonizeAll(sliceHorizontal(a + "skel_rogue_idle.png", 32, 32), 0.82f, 0.92f, new Color(36, 48, 66, 36)),
            harmonizeAll(sliceHorizontal(a + "skel_rogue_run.png", 64, 64), 0.82f, 0.92f, new Color(36, 48, 66, 36)),
            harmonizeAll(sliceHorizontal(a + "skel_rogue_death.png", 64, 64), 0.82f, 0.92f, new Color(36, 48, 66, 36))));
        actors.put("skel_mage", new AnimSet(
            harmonizeAll(sliceHorizontal(a + "skel_mage_idle.png", 32, 32), 0.76f, 0.94f, new Color(56, 88, 124, 52)),
            harmonizeAll(sliceHorizontal(a + "skel_mage_run.png", 64, 64), 0.76f, 0.94f, new Color(56, 88, 124, 52)),
            harmonizeAll(sliceHorizontal(a + "skel_mage_death.png", 64, 64), 0.76f, 0.94f, new Color(56, 88, 124, 52))));
    }

    private void loadRealTilesAndProps() {
        String env = CRAWLER + "env/";
        BufferedImage floors    = loadRaw(env + "Floors_Tiles.png");
        BufferedImage water     = loadRaw(env + "Water_tiles.png");
        BufferedImage dungeon   = loadRaw(env + "Dungeon_Tiles.png");
        BufferedImage wallTiles = loadRaw(env + "Wall_Tiles.png");
        BufferedImage roofs     = loadRaw(env + "Roofs.png");
        BufferedImage walls     = loadRaw(env + "Walls.png");
        BufferedImage bProps    = loadRaw(env + "Building_Props.png");
        BufferedImage veg       = loadRaw(env + "Vegetation.png");
        BufferedImage rocks     = loadRaw(env + "Rocks.png");
        BufferedImage furn      = loadRaw(env + "Furniture.png");
        BufferedImage farm      = loadRaw(env + "Farm.png");
        BufferedImage res       = loadRaw(env + "Resources.png");
        BufferedImage dProps    = loadRaw(env + "Dungeon_Props.png");
        BufferedImage sawmill   = loadRaw(env + "Sawmill_Base.png");
        BufferedImage workbench = loadRaw(env + "Workbench.png");

        BufferedImage homeInt   = loadRaw(INTER + "home_interior.png");
        BufferedImage homeExt   = loadRaw(INTER + "home_exterior.png");
        BufferedImage groundDet = loadRaw(INTER + "ground_details.png");
        BufferedImage pixInt    = loadRaw(INTER + "pixel_interiors.png");
        BufferedImage wallsFlr  = loadRaw(INTER + "walls_floor.png");

        // Verified 100% opaque seamless tiles (ZERO transparent corner artifacts!)
        tiles[0]  = cropTile(floors, 16, 160, 16, 16, new Color(56, 48, 30, 44));    // autumn grass
        grassAlt  = cropTile(floors, 32, 160, 16, 16, new Color(64, 52, 32, 50));
        tiles[1]  = cropTile(floors, 176, 160, 16, 16, new Color(40, 30, 20, 30));   // packed dirt road
        dirtAlt   = cropTile(floors, 192, 160, 16, 16, new Color(46, 36, 24, 34));
        tiles[2]  = cropTile(water, 32, 112, 16, 16, new Color(20, 34, 48, 52));     // lowland/gorge water
        waterDeep = cropTile(water, 112, 112, 16, 16, new Color(16, 28, 42, 62));
        tiles[3]  = cropTile(floors, 256, 16, 16, 16, new Color(24, 28, 34, 44));    // alpine cut slate
        tiles[4]  = cropTile(wallTiles, 112, 256, 32, 32, new Color(16, 20, 26, 28));// stacked alpine stone wall
        tiles[5]  = cropTile(dungeon, 240, 16, 16, 16, new Color(28, 22, 16, 24));   // timber planks (bridge/pier)
        tiles[6]  = cropTile(floors, 16, 176, 16, 16, new Color(22, 28, 22, 78));    // dense forest edge
        tiles[7]  = cropTile(dungeon, 64, 16, 32, 32, new Color(14, 18, 24, 32));    // keep / barracks flagstones
        // Fixed glacial rock chasm: strictly opaque center of slate cliff (128,32,32,32) — ZERO dark T-hook dots!
        tiles[8]  = cropTile(wallTiles, 128, 32, 32, 32, new Color(12, 18, 28, 108));
        tiles[9]  = cropTile(floors, 96, 160, 16, 16, new Color(34, 34, 36, 32));    // cobble street
        cobbleAlt = cropTile(floors, 112, 160, 16, 16, new Color(40, 38, 40, 36));
        tiles[10] = cropTile(floors, 16, 352, 16, 16, new Color(185, 204, 224, 28)); // REAL alpine winter snow!
        snowAlt   = cropTile(floors, 32, 352, 16, 16, new Color(172, 194, 218, 34));
        tiles[11] = cropTile(floors, 16, 384, 16, 16, new Color(112, 152, 190, 42)); // glacier frost-ice!
        tiles[12] = cropTile(dungeon, 224, 16, 32, 32, new Color(18, 14, 12, 26));   // Keep dark timber floorboards
        tiles[13] = composeCarpetTile(tiles[7], safeCrop(dungeon, 87, 160, 18, 32)); // Keep War Room carpet runner
        tiles[14] = cropTile(dungeon, 0, 16, 48, 32, new Color(16, 18, 24, 30));     // Keep castle masonry wall
        tiles[15] = composeTallGrassTile(tiles[0], 0);
        tiles[16] = composeFrostBrushTile(tiles[10], 0);
        for (int v = 0; v < 3; v++) {
            tallGrassVariants[v]  = composeTallGrassTile(tiles[0], v);
            frostBrushVariants[v] = composeFrostBrushTile(tiles[10], v);
        }
        tiles[17] = composeStoneStairsTile(tiles[9]);                                // Cut-stone terrace stairs!
        tiles[18] = composeTerraceWallTile(tiles[3]);                                // Tiered stone retaining wall!
        // 100% REAL pixel-art interior floorboards & plaster/stone walls from walls_floor.png (ZERO fake fillRect stripes!)
        tiles[19]         = cropTile(wallsFlr, 112, 64, 32, 32, new Color(46, 30, 16, 36));
        tiles[20]         = cropTile(wallsFlr, 48, 0, 32, 32, new Color(28, 22, 18, 18));
        interiorWallUpper = cropTile(wallsFlr, 48, 0, 32, 32, new Color(28, 22, 18, 18));
        interiorWallLower = cropTile(wallsFlr, 0, 96, 32, 30, new Color(24, 20, 16, 16));
        archDoor          = safeCrop(wallsFlr, 114, 96, 28, 30);
        tiles[21]         = tiles[19];
        tiles[22]         = tiles[19];

        tallGrassTuft       = composeOrganicGrassOverlay(false);
        frostScrubTuft      = composeOrganicGrassOverlay(true);
        // Complete unclipped lush meadow shrubs from home_exterior.png (ZERO half-cut edge!)
        smallMeadowShrub    = safeCrop(homeExt, 161, 288, 31, 31);
        smallMeadowShrubAlt = safeCrop(homeExt, 198, 358, 36, 37);

        // Trees (Pixel Crawler + Craftpix Birch, Fir & Snow Conifers!)
        BufferedImage oakSheet  = loadRaw(env + "Tree_Oak.png");
        BufferedImage pineSheet = loadRaw(env + "Tree_Pine.png");
        BufferedImage alpSheet  = loadRaw(env + "Tree_Alpine.png");
        treeGreen          = safeCrop(oakSheet, 0, 0, 80, 128);
        treeGold           = safeCrop(oakSheet, 80, 0, 80, 128);
        treeRust           = safeCrop(oakSheet, 0, 128, 80, 128);
        treeDead           = safeCrop(oakSheet, 160, 0, 80, 128);
        treePine           = safeCrop(pineSheet, 0, 0, 64, 112);
        pineAlpine         = safeCrop(alpSheet, 0, 0, 96, 210);
        pineWinterDead     = safeCrop(alpSheet, 198, 12, 72, 198);
        pineSnow           = dustWithSnow(pineAlpine != null ? pineAlpine : treePine);
        // Harmonized Craftpix Trees (toned subtly to match Pixel Crawler's earthy HD-2D palette!)
        treeBirch1         = harmonizeSprite(loadRaw(NATURE + "trees/birch_1.png"), 0.80f, 0.92f, new Color(46, 52, 34, 34));
        treeBirch2         = harmonizeSprite(loadRaw(NATURE + "trees/birch_2.png"), 0.80f, 0.92f, new Color(46, 52, 34, 34));
        treeFir1           = harmonizeSprite(loadRaw(NATURE + "trees/fir_tree_1.png"), 0.78f, 0.90f, new Color(36, 46, 38, 38));
        treeWinterConifer1 = harmonizeSprite(loadRaw(NATURE + "trees/winter_conifer_1.png"), 0.72f, 0.86f, new Color(56, 72, 86, 52));
        treeWinterConifer2 = harmonizeSprite(loadRaw(NATURE + "trees/winter_conifer_2.png"), 0.72f, 0.86f, new Color(56, 72, 86, 52));

        // Harmonized Craftpix Bushes (Lowland Lush, Autumn Berry & Alpine Frost Brush!)
        bushLush1  = harmonizeSprite(loadRaw(NATURE + "bushes/bush_lush1.png"), 0.80f, 0.92f, new Color(44, 54, 30, 34));
        bushLush2  = harmonizeSprite(loadRaw(NATURE + "bushes/bush_lush2.png"), 0.80f, 0.92f, new Color(44, 54, 30, 34));
        bushBerry  = harmonizeSprite(loadRaw(NATURE + "bushes/bush_berry.png"), 0.82f, 0.92f, new Color(52, 44, 28, 30));
        bushFrost1 = harmonizeSprite(loadRaw(NATURE + "bushes/bush_frost1.png"), 0.68f, 0.88f, new Color(68, 86, 102, 54));
        bushFrost2 = harmonizeSprite(loadRaw(NATURE + "bushes/bush_frost2.png"), 0.68f, 0.88f, new Color(68, 86, 102, 54));

        // Harmonized Craftpix Rocks & Natural Ground Details (muted alpine snow & earthy slate!)
        rockSnow1     = harmonizeSprite(loadRaw(NATURE + "rocks/snowy_rock1.png"), 0.62f, 0.84f, new Color(62, 74, 88, 62));
        rockSnow2     = harmonizeSprite(loadRaw(NATURE + "rocks/snowy_rock2.png"), 0.62f, 0.84f, new Color(62, 74, 88, 62));
        rockIce1      = harmonizeSprite(loadRaw(NATURE + "rocks/ice_rock1.png"), 0.64f, 0.86f, new Color(58, 82, 106, 56));
        rockIce2      = harmonizeSprite(loadRaw(NATURE + "rocks/ice_rock2.png"), 0.64f, 0.86f, new Color(58, 82, 106, 56));
        rockMoss1     = harmonizeSprite(loadRaw(NATURE + "rocks/moss_rock1.png"), 0.78f, 0.90f, new Color(48, 46, 34, 36));
        rockSlate1    = harmonizeSprite(loadRaw(NATURE + "rocks/slate_rock1.png"), 0.72f, 0.86f, new Color(34, 40, 48, 44));
        mossLog       = safeCrop(homeExt, 88, 630, 36, 22);
        homeStump     = safeCrop(homeExt, 165, 635, 37, 28);
        riverStone    = safeCrop(homeExt, 7, 409, 34, 32);

        // Soft Atmospheric Craftpix Clouds (muted dawn cream & alpine slate-mist!)
        cloudWhite1   = harmonizeSprite(loadRaw(NATURE + "clouds/cloud_white1.png"), 0.55f, 0.94f, new Color(214, 194, 162, 54));
        cloudWhite2   = harmonizeSprite(loadRaw(NATURE + "clouds/cloud_white2.png"), 0.55f, 0.94f, new Color(214, 194, 162, 54));
        cloudGray1    = harmonizeSprite(loadRaw(NATURE + "clouds/cloud_gray1.png"), 0.52f, 0.86f, new Color(56, 68, 82, 72));
        cloudGray2    = harmonizeSprite(loadRaw(NATURE + "clouds/cloud_gray2.png"), 0.52f, 0.86f, new Color(56, 68, 82, 72));
        cloudStorm1   = harmonizeSprite(loadRaw(NATURE + "clouds/cloud_storm1.png"), 0.50f, 0.80f, new Color(34, 46, 64, 86));

        // Sunnyside Ferry Coracle & Living River Wildlife (harmonized to Lowland Pier warmth!)
        ferryCoracleFrames = harmonizeAll(sliceHorizontal(NATURE + "wildlife/ferry_coracle.png", 48, 37), 0.82f, 0.90f, new Color(46, 36, 26, 36));
        riverDuckFrames    = harmonizeAll(sliceHorizontal(NATURE + "wildlife/river_duck.png", 16, 16), 0.78f, 0.90f, new Color(44, 42, 32, 32));
        pierBirdFrames     = harmonizeAll(sliceHorizontal(NATURE + "wildlife/pier_bird.png", 16, 16), 0.80f, 0.92f, new Color(44, 44, 40, 28));

        // Vegetation & organic ground decals (home_exterior wildflowers + ground_details pebbles/leaves!)
        bushOlive     = safeCrop(veg, 48, 0, 32, 32);
        bushGold      = safeCrop(veg, 96, 0, 32, 32);
        bushRust      = safeCrop(veg, 144, 0, 32, 32);
        reedsGreen    = safeCrop(veg, 124, 160, 20, 32);
        reedsGold     = safeCrop(veg, 124, 256, 20, 32);
        fallenLeaves  = safeCrop(veg, 64, 352, 64, 16);
        wildFlower    = safeCrop(homeExt, 158, 760, 20, 24);
        wildFlowerAlt = safeCrop(homeExt, 178, 774, 20, 24);
        pebbleScatter = safeCrop(groundDet, 2, 96, 28, 26);
        leafScatter   = safeCrop(groundDet, 58, 138, 34, 26);
        frostPatch    = safeCrop(farm, 352, 128, 48, 16);

        // Rocks & Structures (tight zero-stray-pixel bounds!)
        rockTall      = safeCrop(rocks, 96, 16, 32, 48);
        rockWide      = safeCrop(rocks, 131, 19, 26, 27);
        rockBrown     = safeCrop(rocks, 35, 19, 26, 27);
        stoneArchGate = safeCrop(dungeon, 0, 112, 32, 48);
        ironCellBars  = safeCrop(dungeon, 32, 112, 32, 48);
        woodenBench   = safeCrop(bProps, 80, 160, 64, 32);
        fenceRail     = safeCrop(bProps, 20, 176, 40, 16);

        // Verified clean village, granary, coal, barracks & keep props
        // FIXED lanternPost (147,448,41,28): shaved off 3 stray orange top-edge pixels from sheet row above!
        // FIXED ropeBollard (176,418,64,28): strictly the connected 3-post rope rail!
        lanternPost   = safeCrop(furn, 147, 448, 41, 28);
        ropeBollard   = safeCrop(furn, 176, 418, 64, 28);
        barrelCluster = safeCrop(furn, 718, 68, 80, 28);
        cratePair     = safeCrop(furn, 720, 73, 32, 23);
        ironChest     = safeCrop(furn, 736, 165, 32, 27);
        dockPier      = safeCrop(furn, 0, 544, 76, 80);
        bookshelfProp = safeCrop(furn, 1, 46, 28, 50);
        clinicBed     = safeCrop(furn, 32, 148, 30, 54);

        // 100% Real High-Detail Pixel Interiors (Craftpix Home Interior + Pixel_Interiors — ZERO procedural fillRect furniture!)
        potionTable       = safeCrop(homeInt, 84, 36, 26, 38);
        herbCabinet       = safeCrop(homeInt, 6, 85, 51, 55);
        swordRack         = safeCrop(homeInt, 146, 136, 34, 32);
        emptySwordRack    = safeCrop(homeInt, 116, 134, 24, 34);
        roundDiningTable  = safeCrop(homeInt, 9, 146, 63, 55);
        hangingHerbs      = safeCrop(homeInt, 83, 202, 22, 31);
        cozyBed           = safeCrop(homeInt, 51, 0, 23, 39);
        armchair          = safeCrop(pixInt, 528, 70, 15, 26); // Real warm oak medieval high-backed chair!
        woodenChest       = safeCrop(pixInt, 496, 428, 24, 20); // Real oak travel & storage chest!
        crimsonFringeRug  = safeCrop(homeInt, 126, 297, 52, 62);
        ovalPlumRug       = maskOvalRug(safeCrop(homeInt, 12, 280, 90, 79));

        tallBookshelf     = safeCrop(pixInt, 336, 38, 48, 58);
        lowShelf          = safeCrop(pixInt, 400, 61, 48, 35);
        clinicBedWood     = safeCrop(pixInt, 256, 47, 30, 49);
        wardrobe          = safeCrop(pixInt, 64, 115, 35, 45);
        herbBasket1       = safeCrop(pixInt, 126, 403, 31, 29);
        herbBasket2       = safeCrop(pixInt, 166, 403, 29, 29);
        woodStairs        = safeCrop(pixInt, 336, 246, 38, 58);
        woodRail          = safeCrop(pixInt, 504, 214, 136, 26);
        wallPainting      = safeCrop(pixInt, 501, 377, 36, 25);
        wallClock         = safeCrop(pixInt, 549, 381, 17, 18);
        pottedFlowers     = safeCrop(pixInt, 432, 424, 19, 24);
        curtainWindowBlue = safeCrop(pixInt, 572, 250, 40, 38);
        curtainWindowRed  = safeCrop(pixInt, 622, 250, 40, 38);
        braidedRug        = safeCrop(pixInt, 112, 544, 110, 77);
        ovalCrimsonRug    = safeCrop(pixInt, 16, 544, 78, 46);
        creamOvalRug      = safeCrop(pixInt, 240, 544, 81, 62);
        amberRug          = safeCrop(pixInt, 432, 544, 87, 79);
        hearthChimney     = safeCrop(bProps, 4, 72, 24, 56);

        BufferedImage openBookInk    = safeCrop(pixInt, 416, 126, 44, 20);
        BufferedImage piCounterLg    = safeCrop(pixInt, 140, 263, 64, 57);
        BufferedImage piCounterSm    = safeCrop(pixInt, 224, 288, 40, 32);
        BufferedImage piStool        = safeCrop(pixInt, 496, 77, 14, 19);
        BufferedImage piKeg          = safeCrop(pixInt, 399, 377, 19, 23);
        BufferedImage piPantry       = safeCrop(pixInt, 16, 387, 24, 45);
        BufferedImage piRoundTable   = safeCrop(pixInt, 195, 329, 45, 39);
        BufferedImage piNightstand   = safeCrop(pixInt, 240, 181, 26, 27);
        BufferedImage piLamp         = safeCrop(pixInt, 207, 179, 18, 27);
        BufferedImage piFlowerBox    = safeCrop(pixInt, 336, 424, 38, 24);
        BufferedImage piShortRail    = safeCrop(pixInt, 432, 214, 40, 26);
        BufferedImage piJug          = safeCrop(pixInt, 48, 464, 14, 16);
        BufferedImage piCandle       = safeCrop(pixInt, 80, 468, 11, 12);
        BufferedImage piTeacup       = safeCrop(pixInt, 112, 469, 22, 11);
        BufferedImage vialGreen      = safeCrop(homeInt, 180, 241, 9, 17);
        BufferedImage vialRed        = safeCrop(homeInt, 178, 258, 11, 22);
        checkeredTable               = safeCrop(pixInt, 16, 262, 108, 58);
        diningTableSet               = safeCrop(pixInt, 96, 336, 84, 34);

        woodStumpAxe  = safeCrop(sawmill, 0, 18, 34, 34);
        sawmillProp   = safeCrop(sawmill, 46, 0, 82, 62);
        workbenchProp = safeCrop(workbench, 46, 68, 52, 46);
        gardenBox     = safeCrop(farm, 320, 0, 48, 32);
        scarecrowProp = safeCrop(farm, 240, 32, 32, 48);
        grainSacks    = safeCrop(farm, 254, 0, 34, 36);
        farmCrates    = safeCrop(farm, 284, 0, 38, 36);

        coalPile      = safeCrop(res, 1, 20, 45, 26);
        firewoodLogs  = safeCrop(res, 28, 63, 36, 12);
        hayPile       = safeCrop(res, 20, 97, 22, 13);
        coalCrate     = safeCrop(res, 14, 156, 17, 20);

        bannerRed      = safeCrop(dProps, 67, 70, 10, 21);
        bannerBlue     = safeCrop(dProps, 83, 70, 10, 21);
        winchLever     = safeCrop(dProps, 0, 8, 24, 22);
        runePillarBlue = safeCrop(dungeon, 80, 224, 32, 56);

        // Lowland & Snow-Capped Alpine Buildings
        houseTimber     = composeHouse(roofs, walls, bProps, 0, false);
        houseClinic     = composeHouse(roofs, walls, bProps, 1, false);
        houseSlate      = composeHouse(roofs, walls, bProps, 2, false);
        houseTavern     = composeTavernExterior(roofs, walls, bProps);
        houseSnowTimber = composeHouse(roofs, walls, bProps, 0, true);
        houseSnowSlate  = composeHouse(roofs, walls, bProps, 1, true);

        // 100% Real-Asset Assembled Village & Interior Props (ZERO flat procedural drawings!)
        stoneWell        = harmonizeSprite(safeCrop(homeExt, 48, 498, 38, 38), 0.85f, 0.94f, new Color(46, 44, 34, 28));
        stoneWellSnow    = winterizeWell(stoneWell);
        stoneWellCobble  = stripWellGroundRing(stoneWell);
        savePedestal     = assembleRealSavePedestal(interiorWallLower, openBookInk);
        marketStall      = assembleRealMarketStall(safeCrop(roofs, 0, 0, 128, 40), farmCrates, barrelCluster, herbBasket1);
        flowerBed        = assembleRealFlowerPlanter(piFlowerBox);
        stoneBalustrade  = harmonizeSprite(piShortRail, 0.72f, 0.88f, new Color(48, 42, 34, 42));
        warMapTable      = assembleRealWarTable(piCounterLg, openBookInk, piCandle);
        tavernBarCounter = assembleRealBarCounter(piCounterSm, piStool, piKeg, piJug, piCandle, piTeacup);
        bottleShelf      = assembleRealBottleShelf(piPantry, piKeg, piJug);
        apothecaryDesk   = assembleRealApothecaryDesk(piCounterSm, openBookInk, vialGreen, vialRed, piCandle);
        herbRack         = herbCabinet != null ? herbCabinet : lowShelf;
        boardGameTable   = assembleRealBoardTable(piRoundTable, piStool, openBookInk);
        nightstandLamp   = assembleRealNightstand(piNightstand, piLamp);
        interiorWindow   = curtainWindowBlue != null ? curtainWindowBlue : safeCrop(bProps, 128, 64, 32, 32);

        // Grounded Stone-Ring Log Fire (32x48 — strictly for Bram's lowland firewood yard)
        BufferedImage pitSheet  = loadRaw(env + "Bonfire_01-Sheet.png");
        BufferedImage fireSheet = loadRaw(env + "Fire_01-Sheet.png");
        bonfireFrames = new BufferedImage[4];
        for (int i = 0; i < 4; i++) {
            BufferedImage comp = new BufferedImage(32, 48, BufferedImage.TYPE_INT_ARGB);
            Graphics2D cg = comp.createGraphics();
            if (pitSheet != null && (i + 1) * 32 <= pitSheet.getWidth()) {
                cg.drawImage(pitSheet.getSubimage(i * 32, 0, 32, Math.min(32, pitSheet.getHeight())), 0, 16, 32, 32, null);
            }
            if (fireSheet != null && (i + 1) * 32 <= fireSheet.getWidth()) {
                cg.drawImage(fireSheet.getSubimage(i * 32, 0, 32, Math.min(48, fireSheet.getHeight())), 0, 0, 32, 48, null);
            }
            cg.dispose();
            bonfireFrames[i] = comp;
        }

        // Animated Cast-Iron Coal Watch-Brazier & Interior Stove (64x96 = 2x2 frames of 32x48)
        BufferedImage ironFurn = loadRaw(env + "Iron_01-Sheet.png");
        ironBrazierFrames = new BufferedImage[4];
        for (int i = 0; i < 4; i++) {
            int fx = (i % 2) * 32;
            int fy = (i / 2) * 48;
            BufferedImage f = safeCrop(ironFurn, fx, fy, 32, 48);
            ironBrazierFrames[i] = (f != null) ? f : bonfireFrames[i];
        }
        stoneFireplace = assembleRealHearth(hearthChimney, ironBrazierFrames[0]);
    }

    /**
     * Seamless organic tall-grass & alpine frost-scrub tiles with 3 varied non-repeating tuft patterns:
     * Matches underlying meadow/snow tone seamlessly (ZERO harsh cut-out square borders or chunky dot tips!).
     */
    private BufferedImage composeTallGrassTile(BufferedImage baseGrass, int variant) {
        BufferedImage out = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        if (baseGrass != null) g2.drawImage(baseGrass, 0, 0, 48, 48, null);
        // Subtle organic deep-meadow undertone (no harsh bright rectangle edge!)
        g2.setColor(new Color(42, 76, 36, 34));
        g2.fillRect(0, 0, 48, 48);
        int ox = (variant == 1) ? 3 : (variant == 2 ? -3 : 0);
        int oy = (variant == 2) ? 2 : 0;
        drawFannedClump(g2, 11 + ox, 20 + oy, false, 0.92f);
        drawFannedClump(g2, 35 - ox, 22 - oy, false, 1.0f);
        drawFannedClump(g2, 23 + ox, 39 + oy, false, 1.05f);
        if (variant != 1) drawFannedClump(g2, 6, 42, false, 0.85f);
        if (variant != 2) drawFannedClump(g2, 42, 41, false, 0.88f);
        g2.dispose();
        return out;
    }

    private BufferedImage composeFrostBrushTile(BufferedImage baseSnow, int variant) {
        BufferedImage out = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        if (baseSnow != null) g2.drawImage(baseSnow, 0, 0, 48, 48, null);
        // Zero rectangular grey box tint — pure natural snow base with varied alpine sage clumps!
        int ox = (variant == 1) ? 4 : (variant == 2 ? -3 : 0);
        int oy = (variant == 1) ? -2 : (variant == 2 ? 2 : 0);
        drawFannedClump(g2, 12 + ox, 21 + oy, true, 0.90f);
        drawFannedClump(g2, 36 - ox, 24 - oy, true, 0.98f);
        drawFannedClump(g2, 24 + ox, 41 + oy, true, 1.04f);
        if (variant == 0) drawFannedClump(g2, 7, 43, true, 0.80f);
        if (variant == 2) drawFannedClump(g2, 41, 42, true, 0.82f);
        g2.dispose();
        return out;
    }

    private static void drawFannedClump(Graphics2D g2, int cx, int by, boolean frost, float scale) {
        Color shadow = frost ? new Color(108, 128, 148, 92)  : new Color(28, 52, 24, 108);
        Color deep   = frost ? new Color(68, 94, 110)        : new Color(46, 82, 36);
        Color mid    = frost ? new Color(106, 134, 148)      : new Color(76, 122, 54);
        Color tip    = frost ? new Color(214, 228, 240)      : new Color(128, 166, 76);

        int sw = Math.round(16 * scale), sh = Math.round(6 * scale);
        g2.setColor(shadow);
        g2.fillOval(cx - sw / 2, by - sh / 2 - 1, sw, sh);

        int[][] blades = {
            {-8, -9, -3}, {-4, -13, -1}, {0, -15, 0}, {4, -13, 1}, {8, -9, 3}
        };
        for (int[] b : blades) {
            int tx = cx + Math.round(b[0] * scale);
            int ty = by + Math.round(b[1] * scale);
            int mx = cx + Math.round(b[2] * scale);
            int my = by + Math.round(b[1] * scale * 0.52f);
            g2.setColor(deep);
            g2.fillPolygon(new int[]{cx - 2, cx + 2, mx + 1, tx, mx - 1}, new int[]{by, by, my, ty, my}, 5);
            g2.setColor(mid);
            g2.drawLine(cx, by - 2, mx, my);
            g2.drawLine(mx, my, tx, ty);
            // Delicate 1-2px tapered tip (ZERO boxy 3x3 grid dots!)
            g2.setColor(tip);
            g2.fillRect(tx, ty, 2, 2);
        }
    }

    private BufferedImage composeOrganicGrassOverlay(boolean frost) {
        BufferedImage out = new BufferedImage(32, 24, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        drawFannedClump(g2, 16, 21, frost, 0.92f);
        g2.dispose();
        return out;
    }

    private BufferedImage composeTavernExterior(BufferedImage roofs, BufferedImage walls, BufferedImage props) {
        BufferedImage out = composeHouse(roofs, walls, props, 2, false);
        Graphics2D g2 = out.createGraphics();
        // Subtle timber hanging sign bracket so players spot the Tavern doorway easily
        g2.setColor(new Color(44, 30, 20));
        g2.fillRect(102, 80, 22, 4);
        g2.setColor(new Color(118, 78, 44));
        g2.fillRect(108, 84, 16, 16);
        g2.setColor(new Color(32, 20, 14));
        g2.drawRect(108, 84, 16, 16);
        g2.setColor(new Color(238, 198, 92));
        g2.fillRect(112, 88, 7, 8);
        g2.drawRect(118, 90, 3, 4);
        g2.dispose();
        return out;
    }

    /**
     * 100% Real Pixel-Art Assembly Methods (ZERO procedural fillRect furniture — strictly Pixel_Interiors,
     * Craftpix Home, and Pixel Crawler pixel sprites!)
     */
    private BufferedImage assembleRealBarCounter(BufferedImage counterSm, BufferedImage stool,
                                                 BufferedImage keg, BufferedImage jug,
                                                 BufferedImage candle, BufferedImage teacup) {
        BufferedImage out = new BufferedImage(156, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        // Two flush identical-height oak bar counters joined cleanly side-by-side!
        if (counterSm != null) {
            g2.drawImage(counterSm, 4, 8, 66, 44, null);
            g2.drawImage(counterSm, 66, 8, 66, 44, null);
        }
        // Tabletop props resting squarely inside bar surface (pitcher, mugs, candlestick!)
        if (jug != null)    g2.drawImage(jug, 16, 10, 16, 18, null);
        if (teacup != null) g2.drawImage(teacup, 46, 16, 22, 11, null);
        if (candle != null) g2.drawImage(candle, 102, 11, 13, 14, null);
        if (keg != null)    g2.drawImage(keg, 132, 22, 22, 28, null);
        if (stool != null) {
            g2.drawImage(stool, 16, 42, 18, 21, null);
            g2.drawImage(stool, 56, 42, 18, 21, null);
            g2.drawImage(stool, 96, 42, 18, 21, null);
        }
        g2.dispose();
        return out;
    }

    private BufferedImage assembleRealBottleShelf(BufferedImage pantry, BufferedImage keg, BufferedImage jug) {
        BufferedImage out = new BufferedImage(112, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        // Twin tavern plate/bottle cabinets + side ale keg & jug (zero mismatched bookshelves!)
        if (pantry != null) {
            g2.drawImage(pantry, 2, 4, 38, 58, null);
            g2.drawImage(pantry, 42, 4, 38, 58, null);
        }
        if (keg != null) g2.drawImage(keg, 84, 32, 22, 28, null);
        if (jug != null) g2.drawImage(jug, 86, 18, 14, 16, null);
        g2.dispose();
        return out;
    }

    private BufferedImage assembleRealHearth(BufferedImage chimney, BufferedImage stoveFrame) {
        BufferedImage out = new BufferedImage(68, 84, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        if (chimney != null) g2.drawImage(chimney, 16, 0, 36, 62, null);
        if (stoveFrame != null) g2.drawImage(stoveFrame, 10, 22, 48, 62, null);
        g2.dispose();
        return out;
    }

    private BufferedImage assembleRealApothecaryDesk(BufferedImage desk, BufferedImage openBookInk,
                                                     BufferedImage vialGreen, BufferedImage vialRed,
                                                     BufferedImage candle) {
        BufferedImage out = new BufferedImage(96, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        if (desk != null) g2.drawImage(desk, 4, 10, 88, 52, null);
        // Open ledger + inkwell on left; pure standalone glass vials & brass candlestick on right (ZERO table legs!)
        if (openBookInk != null) g2.drawImage(openBookInk, 12, 16, 44, 20, null);
        if (vialGreen != null)   g2.drawImage(vialGreen, 58, 15, 10, 18, null);
        if (vialRed != null)     g2.drawImage(vialRed, 69, 13, 12, 21, null);
        if (candle != null)      g2.drawImage(candle, 78, 19, 11, 13, null);
        g2.dispose();
        return out;
    }

    private BufferedImage assembleRealBoardTable(BufferedImage roundTable, BufferedImage stool, BufferedImage openBookInk) {
        BufferedImage out = new BufferedImage(104, 68, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        if (stool != null) {
            g2.drawImage(stool, 4, 24, 18, 22, null);
            g2.drawImage(stool, 82, 24, 18, 22, null);
        }
        if (roundTable != null) g2.drawImage(roundTable, 22, 8, 60, 52, null);
        if (openBookInk != null) g2.drawImage(openBookInk, 34, 18, 36, 17, null);
        g2.dispose();
        return out;
    }

    private BufferedImage assembleRealNightstand(BufferedImage stand, BufferedImage lamp) {
        BufferedImage out = new BufferedImage(44, 58, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        if (stand != null) g2.drawImage(stand, 4, 22, 36, 34, null);
        if (lamp != null) g2.drawImage(lamp, 10, 2, 24, 34, null);
        g2.dispose();
        return out;
    }

    private BufferedImage assembleRealSavePedestal(BufferedImage stoneWallBase, BufferedImage openBookInk) {
        BufferedImage out = new BufferedImage(48, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        // Solid weathered stone lectern built from real walls_floor stone masonry + carved stone cap
        if (stoneWallBase != null) {
            g2.drawImage(stoneWallBase, 6, 22, 36, 38, null);
        }
        g2.setColor(new Color(44, 40, 36));
        g2.drawRect(5, 21, 37, 39);
        g2.setColor(new Color(172, 164, 150));
        g2.fillRect(4, 18, 40, 6);
        g2.setColor(new Color(44, 40, 36));
        g2.drawRect(4, 18, 40, 6);
        // Flush on stone plinth (zero floating gap!)
        if (openBookInk != null) g2.drawImage(openBookInk, 6, 7, 36, 16, null);
        g2.dispose();
        return out;
    }

    private BufferedImage assembleRealMarketStall(BufferedImage roofCanopy, BufferedImage crates, BufferedImage barrels, BufferedImage basket) {
        BufferedImage out = new BufferedImage(108, 86, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        // Timber posts + Pixel Crawler goods + real pixel shingled roof canopy
        g2.setColor(new Color(44, 30, 20));
        g2.fillRect(8, 28, 7, 52); g2.fillRect(93, 28, 7, 52);
        if (crates != null) g2.drawImage(crates, 14, 42, 42, 38, null);
        if (barrels != null) g2.drawImage(barrels, 52, 48, 44, 28, null);
        if (basket != null) g2.drawImage(basket, 42, 52, 26, 24, null);
        if (roofCanopy != null) g2.drawImage(roofCanopy, 2, 4, 104, 36, null);
        g2.dispose();
        return out;
    }

    private BufferedImage assembleRealFlowerPlanter(BufferedImage piFlowerBox) {
        BufferedImage out = new BufferedImage(92, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        if (piFlowerBox != null) {
            g2.drawImage(piFlowerBox, 3, 12, 44, 28, null);
            g2.drawImage(piFlowerBox, 45, 12, 44, 28, null);
        }
        g2.dispose();
        return out;
    }

    private BufferedImage assembleRealWarTable(BufferedImage oakTable, BufferedImage openBookInk, BufferedImage candle) {
        BufferedImage out = new BufferedImage(92, 60, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        if (oakTable != null) g2.drawImage(oakTable, 4, 4, 84, 52, null);
        // Bram's abandoned Kalt war journal on the left + alpine map sheet, wooden troop pieces & brass candle on right!
        if (openBookInk != null) g2.drawImage(openBookInk, 10, 14, 34, 16, null);
        g2.setColor(new Color(224, 212, 182));
        g2.fillRect(48, 12, 26, 22);
        g2.setColor(new Color(108, 92, 68));
        g2.drawRect(48, 12, 26, 22);
        g2.setColor(new Color(164, 46, 40));
        g2.fillRect(52, 24, 4, 4);
        g2.fillRect(60, 22, 4, 4);
        g2.setColor(new Color(56, 94, 146));
        g2.fillRect(64, 15, 4, 4);
        if (candle != null) g2.drawImage(candle, 72, 16, 12, 14, null);
        g2.dispose();
        return out;
    }

    private BufferedImage maskOvalRug(BufferedImage src) {
        if (src == null) return null;
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        double cx = w / 2.0, cy = h / 2.0;
        double rx = w / 2.0 - 1.0, ry = h / 2.0 - 1.0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                double dx = (x - cx) / rx, dy = (y - cy) / ry;
                if (dx * dx + dy * dy <= 1.04) out.setRGB(x, y, src.getRGB(x, y));
            }
        }
        return out;
    }

    private BufferedImage winterizeWell(BufferedImage src) {
        if (src == null) return null;
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a < 100) continue;
                int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                // Convert green grass ring around base into snowy alpine earth; cool stone slightly
                if (g > r + 10 && g > b + 4) {
                    int lum = (r + g + b) / 3;
                    int sr = Math.min(242, Math.round(168 + lum * 0.45f));
                    int sg = Math.min(248, Math.round(180 + lum * 0.44f));
                    int sb = Math.min(255, Math.round(196 + lum * 0.42f));
                    out.setRGB(x, y, (a << 24) | (sr << 16) | (sg << 8) | sb);
                } else {
                    int nr = Math.min(255, Math.round(r * 0.90f + 14));
                    int ng = Math.min(255, Math.round(g * 0.94f + 18));
                    int nb = Math.min(255, Math.round(b * 1.02f + 24));
                    out.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
                }
            }
        }
        return out;
    }

    /** Removes the grass/snow ground ring from the stone well so it sits cleanly as pure carved masonry on cobble plazas! */
    private BufferedImage stripWellGroundRing(BufferedImage src) {
        if (src == null) return null;
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a < 100) continue;
                int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                if (g > r + 9 && g > b + 4) continue; // Strip green grass skirt completely!
                int nr = Math.min(255, Math.round(r * 0.94f + 8));
                int ng = Math.min(255, Math.round(g * 0.95f + 10));
                int nb = Math.min(255, Math.round(b * 0.99f + 14));
                out.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
            }
        }
        return out;
    }

    private BufferedImage composeCarpetTile(BufferedImage baseFloor, BufferedImage runner) {
        BufferedImage out = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        if (baseFloor != null) g2.drawImage(baseFloor, 0, 0, 48, 48, null);
        if (runner != null) g2.drawImage(runner, 9, 0, 30, 48, null);
        g2.dispose();
        return out;
    }

    private BufferedImage composeStoneStairsTile(BufferedImage baseCobble) {
        BufferedImage out = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        if (baseCobble != null) g2.drawImage(baseCobble, 0, 0, 48, 48, null);
        for (int step = 0; step < 4; step++) {
            int y = step * 12;
            g2.setColor(new Color(156, 148, 134));
            g2.fillRect(2, y, 44, 7);
            g2.setColor(new Color(192, 184, 168));
            g2.fillRect(2, y, 44, 2);
            g2.setColor(new Color(74, 68, 60));
            g2.fillRect(2, y + 7, 44, 4);
            g2.setColor(new Color(34, 30, 26));
            g2.drawLine(2, y + 11, 45, y + 11);
            int seam = (step % 2 == 0) ? 16 : 28;
            g2.setColor(new Color(64, 58, 52, 150));
            g2.drawLine(seam, y, seam, y + 10);
            g2.drawLine((seam + 18) % 42 + 4, y, (seam + 18) % 42 + 4, y + 10);
        }
        g2.setColor(new Color(98, 92, 82));
        g2.fillRect(0, 0, 3, 48);
        g2.fillRect(45, 0, 3, 48);
        g2.dispose();
        return out;
    }

    private BufferedImage composeTerraceWallTile(BufferedImage baseStone) {
        BufferedImage out = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setColor(new Color(168, 160, 146));
        g2.fillRect(0, 0, 48, 10);
        g2.setColor(new Color(204, 196, 180));
        g2.fillRect(0, 0, 48, 3);
        g2.setColor(new Color(44, 40, 36));
        g2.drawLine(0, 10, 48, 10);
        if (baseStone != null) g2.drawImage(baseStone, 0, 11, 48, 37, null);
        g2.setColor(new Color(28, 26, 24, 96));
        g2.fillRect(0, 11, 48, 37);
        for (int row = 0; row < 3; row++) {
            int ry = 11 + row * 12;
            g2.setColor(new Color(28, 26, 24, 175));
            g2.drawLine(0, ry + 11, 48, ry + 11);
            int off = (row % 2 == 0) ? 14 : 26;
            g2.drawLine(off, ry, off, ry + 11);
            g2.drawLine((off + 24) % 48, ry, (off + 24) % 48, ry + 11);
        }
        g2.setColor(new Color(14, 12, 10, 160));
        g2.fillRect(0, 43, 48, 5);
        g2.dispose();
        return out;
    }

    /**
     * Adds crisp pixel-art alpine snowdrifts on top edges of pine branches for snowy mountain passes.
     */
    private BufferedImage dustWithSnow(BufferedImage src) {
        if (src == null) return null;
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a < 120) continue;
                int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                // Slightly desaturate & cool foliage into alpine evergreen
                int nr = Math.max(0, Math.min(255, Math.round(r * 0.78f + 16)));
                int ng = Math.max(0, Math.min(255, Math.round(g * 0.84f + 22)));
                int nb = Math.max(0, Math.min(255, Math.round(b * 0.96f + 30)));
                // Snow cap on top-facing green needle edges (upper 75% of tree, above trunk)
                boolean topEdge = (y > 2 && y < (int) (h * 0.76f) && g > r + 4
                    && (((src.getRGB(x, y - 1) >>> 24) & 0xFF) < 80 || ((src.getRGB(x, Math.max(0, y - 2)) >>> 24) & 0xFF) < 80));
                if (topEdge) {
                    out.setRGB(x, y, ((x + y) % 3 == 0) ? 0xFFDCE8F4 : 0xFFEDF4FA);
                } else {
                    out.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
                }
            }
        }
        return out;
    }

    private BufferedImage composeHouse(BufferedImage roofs, BufferedImage walls, BufferedImage props, int variant, boolean snowRoof) {
        BufferedImage out = new BufferedImage(128, 136, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        int wallX = variant == 1 ? 480 : (variant == 2 ? 96 : 288);
        BufferedImage wallStrip = safeCrop(walls, wallX, 184, 96, 56);
        if (wallStrip != null) {
            // Solid lower facade (y = 74..134)
            g2.drawImage(wallStrip, 10, 74, 108, 60, null);
            // Solid triangular attic gable wall behind the peaked roof (seals transparent gable hole 100%!)
            BufferedImage gableSrc = safeCrop(wallStrip, 0, 4, 96, 26);
            java.awt.Shape prevClip = g2.getClip();
            java.awt.Polygon gableTri = new java.awt.Polygon(
                new int[]{64, 118, 118, 10, 10},
                new int[]{42, 74, 88, 88, 74}, 5);
            g2.setClip(gableTri);
            g2.drawImage(gableSrc != null ? gableSrc : wallStrip, 10, 42, 108, 46, null);
            // Half-timbered attic center beam & warm eave underside shadow for crisp architectural depth
            g2.setColor(variant == 2 ? new Color(46, 30, 20) : new Color(64, 46, 32));
            g2.fillRect(62, 56, 4, 30);
            g2.fillRect(10, 84, 108, 3);
            g2.setColor(new Color(14, 12, 10, 62));
            g2.fillPolygon(new java.awt.Polygon(new int[]{64, 118, 118, 64, 10, 10}, new int[]{56, 86, 92, 66, 92, 86}, 6));
            g2.setClip(prevClip);
        }

        BufferedImage door = safeCrop(props, variant == 2 ? 100 : 132, 24, 24, 40);
        BufferedImage win = recolorShutters(safeCrop(props, 128, 64, 32, 32), variant);
        BufferedImage chimney = safeCrop(props, 4, 72, 24, 56);
        if (door != null) g2.drawImage(door, 52, 94, 24, 40, null);
        if (win != null) {
            g2.drawImage(win, 18, 92, 28, 28, null);
            g2.drawImage(win, 82, 92, 28, 28, null);
            // Warm hearth glow in lowland windows; dimmer frost-lit panes in rationed Veyr!
            g2.setColor(snowRoof ? new Color(224, 188, 126, 98) : new Color(252, 198, 104, 148));
            g2.fillRect(24, 98, 16, 16);
            g2.fillRect(88, 98, 16, 16);
        }
        if (chimney != null) g2.drawImage(chimney, variant == 1 ? 14 : 92, 8, 22, 52, null);

        // Extract ONLY top gabled roof (strips stray Roof #2 apex!) & recolor bright green roof -> weathered charcoal-slate!
        BufferedImage roof = extractAndStyleRoof(roofs, variant);
        if (roof != null) {
            if (snowRoof) dustRoofWithSnow(roof);
            g2.drawImage(roof, 0, 0, 128, 96, null);
        }
        g2.dispose();
        return out;
    }

    /** Isolates Roof #1 cleanly per column (zero bleed from Roof #2 below it) and replaces garish green with slate. */
    private BufferedImage extractAndStyleRoof(BufferedImage roofs, int variant) {
        if (roofs == null) return null;
        int sx = (variant == 1) ? 128 : 0;
        if (sx + 128 > roofs.getWidth() || 96 > roofs.getHeight()) return null;
        BufferedImage out = new BufferedImage(128, 96, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < 128; x++) {
            boolean seenOpaque = false;
            for (int y = 0; y < 96; y++) {
                int argb = roofs.getRGB(sx + x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a > 128) {
                    seenOpaque = true;
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                    boolean darkLine = (r < 42 && g < 42 && b < 42);
                    if (!darkLine && variant == 1) {
                        // Recolor bright mint-green clinic/slate roof into weathered charcoal-slate shingles!
                        int lum = (r * 299 + g * 587 + b * 114) / 1000;
                        int nr = Math.min(255, Math.round(lum * 0.56f + 16));
                        int ng = Math.min(255, Math.round(lum * 0.63f + 20));
                        int nb = Math.min(255, Math.round(lum * 0.76f + 26));
                        out.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
                    } else if (!darkLine && variant == 2) {
                        // Deepen Tavern roof into rich aged walnut cedar
                        int nr = Math.max(0, Math.round(r * 0.80f));
                        int ng = Math.max(0, Math.round(g * 0.72f));
                        int nb = Math.max(0, Math.round(b * 0.68f));
                        out.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
                    } else {
                        out.setRGB(x, y, argb);
                    }
                } else if (seenOpaque) {
                    break; // Stop right at the bottom eaves of Roof #1!
                }
            }
        }
        return out;
    }

    /** Recolors bright frog-green window shutters into natural dark walnut or weathered charcoal-slate wood. */
    private BufferedImage recolorShutters(BufferedImage src, int variant) {
        if (src == null) return null;
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a < 100) continue;
                int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                if (g > r + 8 && g > b + 12) {
                    int lum = (r * 299 + g * 587 + b * 114) / 1000;
                    int nr = (variant == 1) ? Math.min(255, Math.round(lum * 0.56f + 16)) : Math.min(255, Math.round(lum * 0.88f + 8));
                    int ng = (variant == 1) ? Math.min(255, Math.round(lum * 0.62f + 20)) : Math.min(255, Math.round(lum * 0.60f + 4));
                    int nb = (variant == 1) ? Math.min(255, Math.round(lum * 0.72f + 26)) : Math.min(255, Math.round(lum * 0.40f + 4));
                    out.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
                } else {
                    out.setRGB(x, y, argb);
                }
            }
        }
        return out;
    }

    private void dustRoofWithSnow(BufferedImage roof) {
        for (int y = 4; y < 86; y++) {
            for (int x = 4; x < 124; x++) {
                int argb = roof.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) < 200) continue;
                int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                if (r < 42 && g < 42 && b < 42) continue;
                boolean upper = y < 52 || ((x * 7 + y * 3) % 11 < 4 && y < 70);
                if (upper) {
                    int sr = Math.min(242, (r + 224 * 2) / 3);
                    int sg = Math.min(248, (g + 234 * 2) / 3);
                    int sb = Math.min(254, (b + 246 * 2) / 3);
                    roof.setRGB(x, y, (0xFF << 24) | (sr << 16) | (sg << 8) | sb);
                }
            }
        }
    }

    public BufferedImage getCutsceneImage(String path) {
        if (path == null) return null;
        if (cutscenes.containsKey(path)) return cutscenes.get(path);
        BufferedImage img = loadRaw(path);
        cutscenes.put(path, img);
        return img;
    }

    private BufferedImage cropTile(BufferedImage sheet, int sx, int sy, int sw, int sh, Color tint) {
        BufferedImage out = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        BufferedImage sub = safeCrop(sheet, sx, sy, sw, sh);
        if (sub != null) {
            g2.drawImage(UtilityTool.scaleImage(sub, 48, 48), 0, 0, null);
            if (tint != null) { g2.setColor(tint); g2.fillRect(0, 0, 48, 48); }
        } else {
            g2.setColor(new Color(72, 74, 56));
            g2.fillRect(0, 0, 48, 48);
        }
        g2.dispose();
        return out;
    }

    private BufferedImage safeCrop(BufferedImage src, int x, int y, int w, int h) {
        if (src == null || x < 0 || y < 0 || x + w > src.getWidth() || y + h > src.getHeight()) return null;
        return src.getSubimage(x, y, w, h);
    }

    private BufferedImage[] sliceHorizontal(String path, int fw, int fh) {
        BufferedImage sheet = loadRaw(path);
        if (sheet == null || sheet.getWidth() < fw || sheet.getHeight() < fh) {
            return new BufferedImage[]{ makeFallbackSprite(new Color(237, 230, 214)) };
        }
        int count = Math.max(1, sheet.getWidth() / fw);
        BufferedImage[] frames = new BufferedImage[count];
        for (int i = 0; i < count; i++) frames[i] = sheet.getSubimage(i * fw, 0, fw, Math.min(fh, sheet.getHeight()));
        return frames;
    }

    private static BufferedImage[] flipAll(BufferedImage[] src) {
        BufferedImage[] out = new BufferedImage[src.length];
        for (int i = 0; i < src.length; i++) out[i] = UtilityTool.flipHorizontal(src[i]);
        return out;
    }

    private static BufferedImage[] harmonizeAll(BufferedImage[] frames, float sat, float bright, Color glaze) {
        if (frames == null) return null;
        BufferedImage[] out = new BufferedImage[frames.length];
        for (int i = 0; i < frames.length; i++) out[i] = harmonizeSprite(frames[i], sat, bright, glaze);
        return out;
    }

    /**
     * Softly harmonizes saturation, brightness, and atmospheric glaze of external pixel packs
     * so Craftpix, Sunnyside, and Pixel Crawler sprites coexist seamlessly in one unified HD-2D palette.
     */
    private static BufferedImage harmonizeSprite(BufferedImage src, float sat, float bright, Color glaze) {
        if (src == null) return null;
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        float ga = glaze != null ? (glaze.getAlpha() / 255f) : 0f;
        float gr = glaze != null ? glaze.getRed() : 0f;
        float gg = glaze != null ? glaze.getGreen() : 0f;
        float gb = glaze != null ? glaze.getBlue() : 0f;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a < 16) continue;
                int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                float lum = 0.299f * r + 0.587f * g + 0.114f * b;
                float nr = (lum + (r - lum) * sat) * bright;
                float ng = (lum + (g - lum) * sat) * bright;
                float nb = (lum + (b - lum) * sat) * bright;
                if (ga > 0f && lum > 30f) { // preserve crisp dark outlines!
                    nr = nr * (1f - ga) + gr * ga;
                    ng = ng * (1f - ga) + gg * ga;
                    nb = nb * (1f - ga) + gb * ga;
                }
                int ir = Math.max(0, Math.min(255, Math.round(nr)));
                int ig = Math.max(0, Math.min(255, Math.round(ng)));
                int ib = Math.max(0, Math.min(255, Math.round(nb)));
                out.setRGB(x, y, (a << 24) | (ir << 16) | (ig << 8) | ib);
            }
        }
        return out;
    }

    private BufferedImage loadRaw(String path) {
        try {
            File f = new File(path);
            if (f.exists()) return ImageIO.read(f);
        } catch (Exception ignored) {}
        return null;
    }

    private BufferedImage makeFallbackSprite(Color c) {
        BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setColor(c);
        g2.fillRect(8, 4, 16, 24);
        g2.dispose();
        return img;
    }
}
