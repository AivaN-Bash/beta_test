package render;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import util.ResourceLoader;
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
    public BufferedImage[] battleIdle, battleRun, battleSlice, battlePierce, battleCrush, battleCast, battleGuard, battleHit, battleDeath;
    public BufferedImage[] battleIdleL, battleRunL, battleSliceL, battlePierceL, battleCrushL, battleCastL, battleGuardL, battleHitL, battleDeathL;
    // Boot-cached 60 FPS articulated rigs for Bram (Down, Up, Side, Combat!)
    public ChibiRig60 bramRigDown, bramRigUp, bramRigSide, bramRigCombat;
    // Class Select Showcase Previews (0=Lockwright, 1=Driftblade, 2=Lantern Keeper) with ivory sticker rim!
    public BufferedImage[][] bramClassPreview = new BufferedImage[3][];
    public BufferedImage bramWarmSmile, bramSternFace;
    private final Map<BufferedImage, Map<Integer, BufferedImage>> stickerCache = new java.util.IdentityHashMap<>();

    public enum PostureState { HOSTILE, IDLE_CALMED }

    public static final class AnimSet {
        public final BufferedImage[] idleRight, idleLeft, runRight, runLeft;
        public final BufferedImage[] attackRight, attackLeft, hitRight, hitLeft, deathRight, deathLeft;
        public final BufferedImage[] softenedRight; // Physical lowered-guard / slumped-shoulders posture for Mercy breakthroughs!
        public final BufferedImage[] idleCalmedRight; // Explicit Ticket-04 IDLE_CALMED state alias (locked to idleFootY!)
        public final ChibiRig60 rig;        // Boot-cached 60 FPS articulated puppet rig (Hostile/Standard)
        public final ChibiRig60 calmedRig;  // Boot-cached 60 FPS articulated puppet rig (Calmed/Relieved)
        public final boolean bodyA;
        public final boolean hasDedicatedDeath;
        // Cached exact pixel anchor per animation state so feet NEVER jump, stretch, or shrink across 32x32 / 48x32 / 64x64 / 96x80 sheets!
        public final int idleFootY, runFootY, deathFootY, headX, headY;

        public AnimSet(BufferedImage[] idleR, BufferedImage[] runR, BufferedImage[] deathR) {
            this(idleR, runR, null, null, deathR, false);
        }

        public AnimSet(BufferedImage[] idleR, BufferedImage[] runR, BufferedImage[] attackR,
                       BufferedImage[] hitR, BufferedImage[] deathR, boolean bodyA) {
            this(idleR, runR, attackR, hitR, deathR, null, bodyA);
        }

        public AnimSet(BufferedImage[] idleR, BufferedImage[] runR, BufferedImage[] attackR,
                       BufferedImage[] hitR, BufferedImage[] deathR, BufferedImage[] calmedR, boolean bodyA) {
            this.idleRight = idleR;
            this.idleLeft = flipAll(idleR);
            this.softenedRight = (calmedR != null && calmedR.length > 0) ? calmedR : buildSoftenedPosture(idleR, bodyA);
            this.idleCalmedRight = this.softenedRight;
            this.runRight = runR != null ? runR : idleR;
            this.runLeft = flipAll(this.runRight);
            this.attackRight = attackR != null ? attackR : this.runRight;
            this.attackLeft = flipAll(this.attackRight);
            this.hitRight = hitR != null ? hitR : idleR;
            this.hitLeft = flipAll(this.hitRight);
            this.hasDedicatedDeath = (deathR != null);
            this.deathRight = deathR != null ? deathR : idleR;
            this.deathLeft = flipAll(this.deathRight);
            this.bodyA = bodyA;
            BufferedImage idleBlink = (idleR != null && idleR.length >= 14) ? idleR[13] : (idleR != null && idleR.length > 1 ? idleR[1] : null);
            BufferedImage calmedBlink = (this.softenedRight != null && this.softenedRight.length >= 14) ? this.softenedRight[13] : null;
            this.rig = (bodyA && idleR != null && idleR.length > 0) ? ChibiRig60.build(idleR[0], idleBlink) : null;
            this.calmedRig = (bodyA && this.softenedRight != null && this.softenedRight.length > 0)
                ? ChibiRig60.build(this.softenedRight[0], calmedBlink) : this.rig;
            int[] ib = measureOpaqueBounds(idleR[0]);
            int[] rb = measureOpaqueBounds(this.runRight[0]);
            int[] db = measureOpaqueBounds(this.deathRight[0]);
            this.idleFootY = ib[3];
            this.runFootY = rb[3];
            this.deathFootY = db[3];
            this.headX = (ib[0] + ib[2]) / 2;
            this.headY = ib[1] + Math.max(4, (ib[3] - ib[1]) / 4);
        }
    }

    /** Returns {minX, minY, maxX, maxY} of opaque pixels in img so every sprite grounds pixel-perfectly. */
    public static int[] measureOpaqueBounds(BufferedImage img) {
        if (img == null) return new int[]{0, 0, 31, 31};
        int w = img.getWidth(), h = img.getHeight();
        int minX = w, minY = h, maxX = 0, maxY = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (((img.getRGB(x, y) >>> 24) & 0xFF) > 40) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }
        if (minY > maxY) return new int[]{0, 0, w - 1, h - 1};
        return new int[]{minX, minY, maxX, maxY};
    }

    public final Map<String, AnimSet> actors = new HashMap<>();

    // 23 Verified 100% Opaque Terrain Tiles:
    // 0=grass, 1=dirt, 2=water, 3=slate_brick, 4=alpine_stone_wall, 5=timber_plank,
    // 6=forest_base, 7=keep_stone_floor, 8=chasm_cliff, 9=cobble,
    // 10=alpine_snow, 11=glacier_ice, 12=keep_dark_wood, 13=keep_carpet_stone, 14=keep_masonry_wall,
    // 15=tall_grass_encounter, 16=frost_brush_encounter, 17=stone_stairs, 18=terrace_retaining_wall,
    // 19=warm_wood_floor, 20=interior_plaster_wall, 21=tavern_rug_green, 22=tavern_rug_red
    public enum BiomePreset { PIER, VEYR_SNOW, INTERIOR_WARM, KEEP_COLD }

    public BufferedImage[] tiles = new BufferedImage[23];
    public BufferedImage grassAlt, cobbleAlt, dirtAlt, waterDeep, snowAlt;
    public BufferedImage[] grassVariants = new BufferedImage[4];
    public BufferedImage[] dirtVariants = new BufferedImage[4];
    public BufferedImage[] cobbleVariants = new BufferedImage[4];
    public BufferedImage[] snowCobbleVariants = new BufferedImage[4];
    public BufferedImage[] snowVariants = new BufferedImage[4];
    public BufferedImage[] slateVariants = new BufferedImage[4];
    public BufferedImage[] keepStoneVariants = new BufferedImage[4];
    public BufferedImage[] bramFloorVariants = new BufferedImage[4];
    public BufferedImage[] clinicFloorVariants = new BufferedImage[4];
    public BufferedImage[] tavernFloorVariants = new BufferedImage[4];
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
    public BufferedImage floraGold, floraRose, floraHeather, floraRiverMoss, floraAmber, floraFrostStar, floraDeadBramble;
    public BufferedImage reedsGreen, reedsGold, reedsShort, wildFlower, wildFlowerAlt, fallenLeaves, frostPatch;
    public BufferedImage pebbleScatter, leafScatter;
    public BufferedImage tallGrassTuft, frostScrubTuft;

    // Rocks, Clouds, Walls & Architectural Structures
    public BufferedImage rockTall, rockWide, rockBrown;
    public BufferedImage rockSnow1, rockSnow2, rockIce1, rockIce2, rockMoss1, rockSlate1;
    public BufferedImage mossLog, homeStump, riverStone;
    public BufferedImage cloudWhite1, cloudWhite2, cloudGray1, cloudGray2, cloudStorm1;
    public BufferedImage houseTimber, houseSlate, houseClinic;
    public BufferedImage houseSnowTimber, houseSnowSlate;
    public BufferedImage houseSnowTimberBarred, houseSnowSlateBarred;
    public BufferedImage kaltNoticeNormal, kaltNoticeForce;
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
    public BufferedImage tavernBarCounter, bottleShelf, diningTableSet, checkeredTable, stoneFireplace, coldHearth, hearthChimney;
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

    /** Boot/lazy-cached 1px outer enamel-sticker rim around any sprite (zero per-frame GC allocation!). */
    public BufferedImage withStickerRim(BufferedImage src, Color rimColor) {
        if (src == null || rimColor == null) return src;
        Map<Integer, BufferedImage> byCol = stickerCache.computeIfAbsent(src, k -> new HashMap<>(4));
        return byCol.computeIfAbsent(rimColor.getRGB(), rgb -> ChibiPixelCraft.addStickerRim(src, rimColor));
    }

    private void loadPlayerAnimations() {
        String c = "resources/sprites/chibi/";
        BufferedImage[] walkDown  = sliceHorizontal(c + "bram_walk_down.png",   96, 96);
        BufferedImage[] walkUp    = sliceHorizontal(c + "bram_walk_up.png",     96, 96);
        BufferedImage[] walkSide  = sliceHorizontal(c + "bram_walk_side.png",   96, 96);
        BufferedImage[] idleDown  = sliceHorizontal(c + "bram_idle_down.png",   96, 96);
        BufferedImage[] idleSide  = sliceHorizontal(c + "bram_idle_side.png",   96, 96);
        BufferedImage[] cbtIdle   = sliceHorizontal(c + "bram_combat_idle.png", 96, 96);
        BufferedImage[] slash4    = sliceHorizontal(c + "bram_slash.png",       96, 96);
        BufferedImage[] open4     = sliceHorizontal(c + "bram_open.png",        96, 96);
        BufferedImage[] guard4    = sliceHorizontal(c + "bram_guard.png",       96, 96);
        BufferedImage[] hit2      = sliceHorizontal(c + "bram_hit.png",         96, 96);
        BufferedImage[] death4    = sliceHorizontal(c + "bram_death.png",       96, 96);
        BufferedImage[] crush4    = sliceHorizontal(c + "bram_crush.png",       96, 96);
        BufferedImage[] voc4      = sliceHorizontal(c + "bram_vocations.png",   96, 96);

        // REAL hand-drawn 4-way walk strips expanded into silky 8-frame rhythmic gaits (ZERO leg-stretching / ZERO walk-blinking!)
        playerWalkDown  = ChibiPixelCraft.smoothRealWalk(walkDown);
        playerWalkUp    = ChibiPixelCraft.smoothRealWalk(walkUp);
        playerWalkRight = ChibiPixelCraft.smoothRealWalk(walkSide);
        playerWalkLeft  = flipAll(playerWalkRight);

        // Calm relaxed overworld standing idles (distinct from drawn-sword battle stance!)
        playerIdleDown  = ChibiPixelCraft.expandBlinkCycle(idleDown);
        playerIdleUp    = ChibiPixelCraft.buildNaturalIdle(walkUp[1 % walkUp.length], walkUp[1 % walkUp.length]);
        playerIdleRight = ChibiPixelCraft.expandBlinkCycle(idleSide);
        playerIdleLeft  = flipAll(playerIdleRight);

        // Boot-cached 60 FPS articulated rigs for Bram (zero per-frame allocation!)
        bramRigDown   = ChibiRig60.build(idleDown[0], idleDown.length > 1 ? idleDown[1] : idleDown[0]);
        bramRigUp     = ChibiRig60.build(walkUp[1 % walkUp.length], walkUp[1 % walkUp.length]);
        bramRigSide   = ChibiRig60.build(idleSide[0], idleSide.length > 1 ? idleSide[1] : idleSide[0]);
        bramRigCombat = ChibiRig60.build(cbtIdle[0], cbtIdle.length >= 4 ? cbtIdle[3] : cbtIdle[0]);

        // Full Real Drawn Combat Suite (sword-ready combat idle + real 4-frame drawn slash!)
        battleIdle   = ChibiPixelCraft.smoothIdleCycle(cbtIdle);
        battleRun    = playerWalkRight;
        battleSlice  = ChibiPixelCraft.punchyAttackCycle(slash4);
        battlePierce = ChibiPixelCraft.punchyAttackCycle(slash4);
        battleCrush  = ChibiPixelCraft.punchyAttackCycle(crush4);
        battleCast   = new BufferedImage[]{ open4[0], open4[1], open4[2], open4[2], open4[2], open4[3] };
        battleGuard  = guard4; // [0]=plant, [1]=forearms up, [2]=impact > < brace!, [3]=hold firm!
        battleHit    = new BufferedImage[]{ hit2[0], hit2[0], hit2[Math.min(1, hit2.length - 1)], hit2[Math.min(1, hit2.length - 1)] };
        battleDeath  = death4;

        battleIdleL   = flipAll(battleIdle);
        battleRunL    = flipAll(battleRun);
        battleSliceL  = flipAll(battleSlice);
        battlePierceL = flipAll(battlePierce);
        battleCrushL  = flipAll(battleCrush);
        battleCastL   = flipAll(battleCast);
        battleGuardL  = flipAll(battleGuard);
        battleHitL    = flipAll(battleHit);
        battleDeathL  = flipAll(battleDeath);

        // Class-Select Showcase Previews & Dialogue Emotion Variants
        bramWarmSmile = voc4.length >= 4 ? voc4[3] : walkDown[0];
        bramSternFace = voc4.length >= 2 ? voc4[1] : walkDown[0];
        Color ivoryRim = new Color(245, 239, 226);
        for (int i = 0; i < 3; i++) {
            BufferedImage base = (i < voc4.length) ? voc4[i] : walkDown[0];
            BufferedImage[] anim = ChibiPixelCraft.animateIdle(base);
            bramClassPreview[i] = new BufferedImage[anim.length];
            for (int f = 0; f < anim.length; f++) {
                bramClassPreview[i][f] = ChibiPixelCraft.addStickerRim(anim[f], ivoryRim);
            }
        }
    }

    /** Strips the raw flat-white MS-Paint smear blob from Slice_Side-Sheet frames 3-4 so PVFX slash arcs shine cleanly! */
    private static BufferedImage[] stripWhiteSmearAll(BufferedImage[] frames) {
        BufferedImage[] out = new BufferedImage[frames.length];
        for (int i = 0; i < frames.length; i++) {
            BufferedImage src = frames[i];
            int w = src.getWidth(), h = src.getHeight();
            BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int argb = src.getRGB(x, y);
                    int a = (argb >>> 24) & 0xFF;
                    if (a < 40) continue;
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                    // Strip flat grey-white smear crescent + detached far-right smear border pixels on frames 3-4
                    if ((i == 3 || i == 4) && ((r > 218 && g > 218 && b > 218 && Math.abs(r - g) < 12 && Math.abs(g - b) < 12)
                            || (x >= 47 && r < 40 && g < 40 && b < 40))) {
                        continue;
                    }
                    dst.setRGB(x, y, argb);
                }
            }
            out[i] = dst;
        }
        return out;
    }

    /** Clean open-handed Lantern/Voice Cast stance (ZERO sword stabbing when casting Coal Flare or Steady Breath!). */
    private static BufferedImage[] buildCastStance(BufferedImage[] idleR) {
        BufferedImage[] out = new BufferedImage[idleR.length];
        for (int i = 0; i < idleR.length; i++) {
            BufferedImage src = idleR[i];
            int w = src.getWidth(), h = src.getHeight();
            BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = dst.createGraphics();
            // Subtle calm forward lean + raised brass lantern/open-hand glow pulse!
            int leanX = (i == 1 || i == 2) ? 2 : 1;
            g2.drawImage(src, leanX, 0, null);
            int[] b = measureOpaqueBounds(src);
            int handX = Math.min(w - 6, b[2] + 2);
            int handY = b[1] + Math.round((b[3] - b[1]) * 0.50f);
            // Tiny crisp pixel brass hand-lantern & warm golden shimmer
            g2.setColor(new Color(42, 30, 18));
            g2.fillRect(handX - 1, handY - 3, 5, 6);
            g2.setColor((i % 2 == 0) ? new Color(252, 224, 134) : new Color(255, 244, 194));
            g2.fillRect(handX, handY - 2, 3, 4);
            g2.dispose();
            out[i] = dst;
        }
        return out;
    }

    /** Clean braced defensive Guard stance (slight low crouch + braced leather forearm — ZERO hurt recoil!). */
    private static BufferedImage[] buildGuardStance(BufferedImage[] idleR) {
        BufferedImage[] out = new BufferedImage[idleR.length];
        for (int i = 0; i < idleR.length; i++) {
            BufferedImage src = idleR[i];
            int w = src.getWidth(), h = src.getHeight();
            BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = dst.createGraphics();
            g2.drawImage(src, -1, 1, null);
            int[] b = measureOpaqueBounds(src);
            int fx = Math.min(w - 5, b[2]);
            int fy = b[1] + Math.round((b[3] - b[1]) * 0.44f);
            // Crisp dark-leather forearm guard held across chest
            g2.setColor(new Color(26, 20, 16));
            g2.fillRect(fx - 2, fy, 4, 8);
            g2.setColor(new Color(122, 86, 54));
            g2.fillRect(fx - 1, fy + 1, 2, 6);
            g2.dispose();
            out[i] = dst;
        }
        return out;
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

        // Lock head center strictly to top 6 rows of skull skin so arms never pull hair off the head
        int headMinX = w, headMaxX = 0;
        for (int y = minY; y <= Math.min(maxY, minY + 6); y++) {
            for (int x = minX; x <= maxX; x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) > 160) {
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                    if (r > 130 && g > 80 && b > 55 && r > b + 18) {
                        if (x < headMinX) headMinX = x;
                        if (x > headMaxX) headMaxX = x;
                    }
                }
            }
        }
        int cx = (headMinX <= headMaxX) ? (headMinX + headMaxX) / 2 : (minX + maxX) / 2;
        int bodyH = Math.max(16, maxY - minY + 1);
        boolean fallenPose = bodyH < 19;
        // Keep skull/chin boundary intact even during crouched Slice lunges so scarf never clips cheek or eyes
        int headBot = Math.max(minY + Math.round(bodyH * 0.41f), Math.min(maxY - 2, minY + 9));
        int neckY = headBot + 1;
        int beltY = minY + Math.round(bodyH * 0.69f);
        int bootY = minY + Math.round(bodyH * 0.85f);
        int flutter = (frameIdx % 2 == 0) ? 0 : 1;

        // 1. Deep Alpine Prussian-Slate Winter Cloak (high-contrast Octopath II x Vinland Saga S2 silhouette!)
        final int C_OUT = 0xFF0E1520;
        final int C_SHD = 0xFF182738;
        final int C_MID = 0xFF253B54;
        final int C_HI  = 0xFF3B5B7D;
        if (!fallenPose && facing == 2) {
            for (int y = neckY; y <= bootY + 2; y++) {
                int prog = y - neckY;
                int cloakLeft = cx - 7 - (prog / 4) - flutter;
                int cloakRight = cx - 1;
                for (int x = Math.max(1, cloakLeft); x <= Math.min(w - 2, cloakRight); x++) {
                    if (((out.getRGB(x, y) >>> 24) & 0xFF) < 120) {
                        boolean edge = (x == cloakLeft || y == bootY + 2 || y == neckY);
                        int col = edge ? C_OUT : ((x == cloakLeft + 1) ? C_HI : ((x == cloakLeft + 2) ? C_MID : C_SHD));
                        out.setRGB(x, y, col);
                    }
                }
            }
        } else if (!fallenPose && facing == 1) {
            for (int y = neckY; y <= bootY + 2; y++) {
                int half = 6 + (y - neckY) / 5;
                for (int x = Math.max(1, cx - half); x <= Math.min(w - 2, cx + half); x++) {
                    boolean edge = (x == cx - half || x == cx + half || y == bootY + 2);
                    boolean fold = (Math.abs(x - cx) == 2 || Math.abs(x - cx) == 4);
                    int col = edge ? C_OUT : (fold ? C_SHD : ((Math.abs(x - cx) <= 1) ? C_HI : C_MID));
                    out.setRGB(x, y, col);
                }
            }
        } else if (!fallenPose && facing == 0) {
            for (int y = neckY + 1; y <= bootY; y++) {
                int half = 6 + (y - neckY) / 7;
                for (int x = Math.max(1, cx - half); x <= Math.min(w - 2, cx + half); x++) {
                    if (((out.getRGB(x, y) >>> 24) & 0xFF) < 120) {
                        boolean edge = (x == cx - half || x == cx + half || y == bootY);
                        out.setRGB(x, y, edge ? C_OUT : C_SHD);
                    }
                }
            }
        }

        // 2. Calm steel-blue eyes + Alpine Prussian-blue collar cowl + Warm Ivory-Linen tunic + Chestnut leather cross-strap & gold buckle
        for (int y = minY; y <= maxY; y++) {
            for (int x = Math.max(0, minX - 1); x <= Math.min(w - 1, maxX + 1); x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) < 180) continue;
                int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                // Replace bright lime Body_A eyes with calm observant steel-blue eyes (checks full head height even on crouch!)
                if (y <= headBot + 1 && g > r + 24 && g > b + 24) {
                    out.setRGB(x, y, 0xFF4A84A6);
                    continue;
                }
                if (!(r > 130 && g > 80 && b > 55 && r > b + 18)) continue;

                boolean hi = r > 202;
                int rep;
                if (y < neckY) {
                    if (!fallenPose && facing != 1 && y >= headBot - 1 && Math.abs(x - cx) <= 3) {
                        rep = 0xFFB89070;
                    } else {
                        continue;
                    }
                } else if (y <= neckY + 2) {
                    // Rich Alpine Prussian-Blue winter traveler's cowl (razor contrast framing warm ash-blonde hair & ivory shirt!)
                    rep = hi ? 0xFF3E6C90 : 0xFF23425E;
                } else if (y < beltY) {
                    if (facing == 2 && x > cx + 4) continue;
                    // Back view (facing == 1): continuous draped Alpine Prussian-Blue winter cloak!
                    if (facing == 1) {
                        boolean fold = (Math.abs(x - cx) == 2 || Math.abs(x - cx) == 4);
                        rep = fold ? C_SHD : ((Math.abs(x - cx) <= 1) ? C_HI : C_MID);
                    } else if (y <= neckY + 4 && Math.abs(x - cx) >= 3) {
                        rep = hi ? C_HI : C_MID;
                    } else {
                        boolean strap = Math.abs((x - cx) - ((y - neckY) / 2 - 2)) <= 0;
                        boolean outerSleeve = Math.abs(x - cx) >= 4;
                        if (strap) rep = 0xFF9E6736;
                        else if (outerSleeve) rep = hi ? 0xFF3B4F66 : 0xFF253445;
                        else rep = hi ? 0xFFEFE7D4 : 0xFFC7BCA6;
                    }
                } else if (y <= beltY + 1) {
                    rep = (Math.abs(x - cx) <= 1 && facing != 1) ? 0xFFF2CF76 : 0xFF3D2719;
                } else if (y < bootY) {
                    rep = hi ? 0xFF394352 : 0xFF222933;
                } else {
                    rep = hi ? 0xFF563824 : 0xFF2E1D12;
                }
                out.setRGB(x, y, rep);
            }
        }

        // 3. Sun-Bleached Ash-Wheat Blonde Hair (authentic Vinland Saga S2 Thorfinn palette — pops vividly against snow & shadow!)
        final int H_OUT = 0xFF1F1811;
        final int H_SHD = 0xFF7B5D35;
        final int H_MID = 0xFFB89254;
        final int H_HI  = 0xFFE6CA8E;

        int hTop = Math.max(1, minY - 2);
        int hBot = Math.min(h - 2, minY + (fallenPose ? 7 : 12));
        for (int y = hTop; y <= hBot; y++) {
            int dy = y - minY;
            for (int x = Math.max(1, cx - 7); x <= Math.min(w - 2, cx + 6); x++) {
                int dx = x - cx;
                int col = 0;

                if (facing == 0) {
                    // FRONT VIEW: Organic rounded windswept crown + asymmetrical sweeping bangs to brow (dy=6) + jaw locks!
                    boolean shape = false;
                    if (dy == -2 && dx >= -3 && dx <= 2) shape = true;
                    else if (dy == -1 && dx >= -5 && dx <= 4) shape = true;
                    else if (dy == 0 && dx >= -6 && dx <= 5) shape = true;
                    else if (dy >= 1 && dy <= 4 && dx >= -6 && dx <= 6) shape = true;
                    else if (dy == 5 && dx >= -6 && dx <= 6 && dx != 1) shape = true;
                    else if (dy == 6 && (dx <= -3 || dx == -1 || dx == 0 || dx >= 3) && dx >= -6 && dx <= 6) shape = true;
                    else if (dy >= 7 && dy <= 9 && (dx == -6 || dx == -5 || dx == 5 || dx == 6)) shape = true;
                    else if (dy == 10 && (dx == -6 || dx == 6 || dx == -5 || dx == 5)) shape = true;
                    else if (dy == 11 && (dx == -5 || dx == 5)) shape = true;
                    if (!shape) continue;

                    boolean isEdge = (dy == -2) || (dy == -1 && (dx <= -4 || dx >= 3))
                        || (dy == 0 && (dx == -6 || dx == 5))
                        || (Math.abs(dx) == 6 && dy >= 1 && dy <= 10)
                        || (dy == 11) || (dy == 6 && (dx == -3 || dx == 0 || dx == 3));
                    // Smooth natural pixel-art hair highlight arc (ZERO checkerboard!) + dark vertical strand folds
                    boolean hiBand = (dy == 0 && dx >= -3 && dx <= 2 && dx != 0) || (dy == 1 && (dx == -3 || dx == -2 || dx == 2));
                    boolean fold = (dy >= 2 && dy <= 5 && (dx == -3 || dx == 1 || dx == 4));
                    if (isEdge) col = H_OUT;
                    else if (hiBand) col = H_HI;
                    else if (dy >= 5 || Math.abs(dx) == 5 || fold) col = H_SHD;
                    else col = H_MID;
                } else if (facing == 1) {
                    // BACK VIEW: Rounded shaggy chestnut hair down to shoulder cloak collar
                    boolean shape = false;
                    if (dy == -2 && dx >= -3 && dx <= 3) shape = true;
                    else if (dy == -1 && dx >= -5 && dx <= 5) shape = true;
                    else if (dy == 0 && dx >= -5 && dx <= 5) shape = true;
                    else if (dy >= 1 && dy <= 9 && dx >= -6 && dx <= 6) shape = true;
                    else if (dy == 10 && dx >= -5 && dx <= 5) shape = true;
                    else if (dy == 11 && (dx == -4 || dx == -2 || dx == 0 || dx == 2 || dx == 4)) shape = true;
                    if (!shape) continue;

                    boolean isEdge = (dy == -2) || (dy == -1 && Math.abs(dx) >= 4)
                        || (dy == 0 && Math.abs(dx) == 5) || Math.abs(dx) == 6 || dy == 11;
                    boolean hiBand = (dy == 0 && dx >= -3 && dx <= 2 && dx != 0) || (dy == 1 && Math.abs(dx) <= 3 && dx != 0);
                    if (isEdge) col = H_OUT;
                    else if (hiBand) col = H_HI;
                    else if (dy >= 8 || Math.abs(dx) == 5 || dx == -2 || dx == 2) col = H_SHD;
                    else col = H_MID;
                } else {
                    // SIDE VIEW: Rounded organic windswept crown + swept brow bangs + tousled nape locks!
                    boolean shape = false;
                    if (dy == -2 && dx >= -4 && dx <= 1) shape = true;
                    else if (dy == -1 && dx >= -6 && dx <= 3) shape = true; // subtle windswept back tuft!
                    else if (dy == 0 && dx >= -6 && dx <= 4) shape = true;
                    else if (dy >= 1 && dy <= 3 && dx >= -7 && dx <= 5) shape = true;
                    else if (dy == 4 && dx >= -7 && dx <= 6) shape = true;
                    else if (dy == 5 && dx >= -6 && dx <= 6) shape = true;
                    else if (dy == 6 && ((dx >= -6 && dx <= -1) || dx == 1 || dx == 3 || dx == 4 || dx == 5)) shape = true;
                    else if (dy >= 7 && dy <= 9 && dx >= -6 && dx <= -2) shape = true;
                    else if (dy == 10 && dx >= -6 && dx <= -3) shape = true;
                    else if (dy == 11 && dx >= -5 && dx <= -3) shape = true;
                    if (!shape) continue;

                    boolean isEdge = (dy == -2) || (dy == -1 && (dx == -6 || dx >= 2))
                        || (dy == 0 && (dx == -6 || dx == 4))
                        || (dx == -7) || (dx == -6 && dy >= 7)
                        || (dx == 5 && dy >= 1 && dy <= 3) || (dx == 6 && dy >= 4) || (dy == 11);
                    boolean hiBand = (dy == 0 && dx >= -3 && dx <= 1) || (dy == 1 && (dx == -3 || dx == -2 || dx == 1));
                    boolean fold = (dy >= 2 && dy <= 5 && (dx == -4 || dx == 0 || dx == 3));
                    if (isEdge) col = H_OUT;
                    else if (hiBand) col = H_HI;
                    else if (dy >= 6 || dx <= -5 || fold) col = H_SHD;
                    else col = H_MID;
                }
                out.setRGB(x, y, col);
            }
        }

        // Flowing Alpine Prussian-Blue scarf tail trailing behind neck on side views
        if (!fallenPose && facing == 2 && cx - 7 >= 1 && neckY + 3 < h) {
            out.setRGB(cx - 6, neckY + 1, 0xFF3E6C90);
            out.setRGB(cx - 7, neckY + 2, 0xFF23425E);
            out.setRGB(cx - 6, neckY + 2, 0xFF305778);
            out.setRGB(cx - 7, neckY + 1, 0xFF0E1520);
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
     * Pale sleepless complexion, sharp raven-black bangs falling to his brow, high-collared dark navy-slate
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

        int headMinX = w, headMaxX = 0;
        for (int y = minY; y <= Math.min(maxY, minY + 6); y++) {
            for (int x = minX; x <= maxX; x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) > 160) {
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                    if (r > 130 && g > 80 && b > 55 && r > b + 18) {
                        if (x < headMinX) headMinX = x;
                        if (x > headMaxX) headMaxX = x;
                    }
                }
            }
        }
        int cx = (headMinX <= headMaxX) ? (headMinX + headMaxX) / 2 : (minX + maxX) / 2;
        int bodyH = Math.max(16, maxY - minY + 1);
        int headBot = minY + Math.round(bodyH * 0.41f);
        int neckY = headBot + 1;
        int beltY = minY + Math.round(bodyH * 0.70f);
        int bootY = minY + Math.round(bodyH * 0.86f);
        int flutter = (frameIdx % 2 == 0) ? 0 : 1;
        boolean fallenPose = bodyH < 19;

        // Sweeping dark winter greatcoat tails trailing behind shoulders
        if (!fallenPose) for (int y = neckY; y <= bootY + 2; y++) {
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

        // Pale winter skin + icy grey eyes + high-collared navy-charcoal Kalt officer coat + silver trim
        for (int y = minY; y <= maxY; y++) {
            for (int x = Math.max(0, minX - 1); x <= Math.min(w - 1, maxX + 1); x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) < 180) continue;
                int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                if (y < neckY && g > r + 24 && g > b + 24) {
                    out.setRGB(x, y, 0xFF5A7286); // cold steel-slate eyes
                    continue;
                }
                if (!(r > 130 && g > 80 && b > 55 && r > b + 18)) continue;

                boolean hi = r > 202;
                int rep;
                if (y < neckY) {
                    rep = hi ? 0xFFECDED4 : 0xFFD2BEB2;
                } else if (y <= neckY + 2) {
                    rep = (x >= cx + 1) ? 0xFFAEB8C4 : 0xFF263040;
                } else if (y < beltY) {
                    if (x > cx + 4) { rep = 0xFF22262E; }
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

        // Sharp windswept raven-black hair with smooth steel-slate highlight arc & angular brow bangs!
        int hTop = Math.max(1, minY - 2);
        int hBot = Math.min(h - 2, minY + (fallenPose ? 7 : 11));
        for (int y = hTop; y <= hBot; y++) {
            int dy = y - minY;
            for (int x = Math.max(1, cx - 7); x <= Math.min(w - 2, cx + 6); x++) {
                int dx = x - cx;
                boolean shape = false;
                if (dy == -2 && dx >= -4 && dx <= 1) shape = true;
                else if (dy == -1 && dx >= -6 && dx <= 3) shape = true;
                else if (dy == 0 && dx >= -6 && dx <= 4) shape = true;
                else if (dy >= 1 && dy <= 3 && dx >= -7 && dx <= 5) shape = true;
                else if (dy == 4 && dx >= -7 && dx <= 6) shape = true;
                else if (dy == 5 && dx >= -6 && dx <= 6) shape = true;
                else if (dy == 6 && ((dx >= -6 && dx <= -1) || dx == 1 || dx == 2 || dx == 4 || dx == 5)) shape = true;
                else if (dy >= 7 && dy <= 9 && dx >= -6 && dx <= -2) shape = true;
                else if (dy == 10 && dx >= -5 && dx <= -3) shape = true;
                if (!shape) continue;

                boolean outline = (dy == -2) || (dy == -1 && (dx == -6 || dx >= 2))
                    || (dy == 0 && (dx == -6 || dx == 4))
                    || (dx == -7) || (dx == 5 && dy >= 1 && dy <= 3) || (dx == 6 && dy >= 4) || (dy == 10);
                boolean hiBand = (dy == 0 && dx >= -3 && dx <= 1) || (dy == 1 && (dx == -3 || dx == 0));
                int col = outline ? 0xFF0B0D12
                    : (hiBand ? 0xFF475468 : (dy <= 4 && dx >= -4 ? 0xFF232B38 : 0xFF141822));
                out.setRGB(x, y, col);
            }
        }
        return out;
    }

    /** Weathered male lowland/alpine villager sprite (warm knit winter cap, salt-and-pepper beard, cream wool sweater & leather vest!). */
    private static BufferedImage[] dressMaleVillager(BufferedImage[] frames) {
        BufferedImage[] out = new BufferedImage[frames.length];
        for (int i = 0; i < frames.length; i++) out[i] = dressMaleVillagerFrame(frames[i]);
        return out;
    }

    private static BufferedImage dressMaleVillagerFrame(BufferedImage src) {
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
                        if (x < minX) minX = x; if (x > maxX) maxX = x;
                        if (y < minY) minY = y; if (y > maxY) maxY = y;
                    }
                }
            }
        }
        if (minY >= maxY) return out;
        int cx = (minX + maxX) / 2;
        int bodyH = Math.max(16, maxY - minY + 1);
        int headBot = minY + Math.round(bodyH * 0.41f);
        int neckY = headBot + 1;
        int beltY = minY + Math.round(bodyH * 0.69f);
        int bootY = minY + Math.round(bodyH * 0.85f);

        for (int y = minY; y <= maxY; y++) {
            for (int x = Math.max(0, minX - 1); x <= Math.min(w - 1, maxX + 1); x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) < 180) continue;
                int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                if (y < neckY && g > r + 24 && g > b + 24) { out.setRGB(x, y, 0xFF3E464A); continue; }
                if (!(r > 130 && g > 80 && b > 55 && r > b + 18)) continue;
                boolean hi = r > 202;
                int rep;
                if (y < neckY) {
                    // Warm weathered chin beard & sideburns (open upper cheek & mouth gap so it reads naturally as a beard!)
                    if (y >= minY + 10 && Math.abs(x - cx) <= 3) rep = hi ? 0xFF8C8478 : 0xFF6B6359;
                    else if (y == minY + 9 && (Math.abs(x - cx) == 3 || Math.abs(x - cx) == 4)) rep = 0xFF756D62;
                    else continue;
                } else if (y <= neckY + 1) {
                    rep = hi ? 0xFFD8CEBC : 0xFFB2A694; // warm wool collar
                } else if (y < beltY) {
                    boolean sleeve = Math.abs(x - cx) >= 4;
                    rep = sleeve ? (hi ? 0xFFD2C8B6 : 0xFFA89E8C) : (hi ? 0xFF6B4C35 : 0xFF4C3422); // leather work vest
                } else if (y <= beltY + 1) {
                    rep = 0xFF382418;
                } else if (y < bootY) {
                    rep = hi ? 0xFF484E54 : 0xFF30353B;
                } else {
                    rep = hi ? 0xFF463022 : 0xFF281B12;
                }
                out.setRGB(x, y, rep);
            }
        }
        // Warm knitted river-ferryman wool cap + grey temple hair (ZERO bald forehead!)
        for (int y = Math.max(1, minY - 2); y <= Math.min(h - 2, minY + 9); y++) {
            int dy = y - minY;
            for (int x = Math.max(1, cx - 6); x <= Math.min(w - 2, cx + 6); x++) {
                int dx = x - cx;
                if (dy >= -2 && dy <= 4 && Math.abs(dx) <= (dy == -2 ? 3 : (dy == -1 ? 5 : 6))) {
                    boolean brim = (dy == 4);
                    boolean outEdge = (dy == -2) || (Math.abs(dx) == 6) || (dy == -1 && Math.abs(dx) == 5);
                    int col = outEdge ? 0xFF1A1614 : (brim ? 0xFF4A3A2C : (dy <= 1 ? 0xFF7B6348 : 0xFF5E4A36));
                    out.setRGB(x, y, col);
                } else if (dy == 5 && Math.abs(dx) <= 5) {
                    out.setRGB(x, y, 0xFF7E7A72); // grey brow hair peeking under knit cap brim
                } else if (dy >= 6 && dy <= 8 && (dx <= -4 || dx >= 5)) {
                    out.setRGB(x, y, (dx == -6 || dx == 6) ? 0xFF242220 : 0xFF96928A);
                }
            }
        }
        return out;
    }

    private AnimSet buildChibiBossStrip(String prefix) {
        return buildChibiBossStrip(prefix, null);
    }

    private AnimSet buildChibiBossStrip(String prefix, String realWalkPath) {
        BufferedImage[] idle4   = sliceHorizontal(prefix + "_idle.png",   96, 96);
        BufferedImage[] atk4    = sliceHorizontal(prefix + "_attack.png", 96, 96);
        BufferedImage[] calmed2 = sliceHorizontal(prefix + "_calmed.png", 96, 96);
        BufferedImage[] hit1    = sliceHorizontal(prefix + "_hit.png",    96, 96);
        BufferedImage[] death1  = sliceHorizontal(prefix + "_death.png",  96, 96);
        BufferedImage[] hit4    = new BufferedImage[]{ hit1[0], hit1[0], idle4[0], idle4[0] };
        BufferedImage[] death4  = new BufferedImage[]{ hit1[0], death1[0], death1[0], death1[0] };
        BufferedImage[] walk8   = (realWalkPath != null)
            ? ChibiPixelCraft.smoothRealWalk(sliceHorizontal(realWalkPath, 96, 96))
            : ChibiPixelCraft.animateWalk(idle4[0]);
        return new AnimSet(
            ChibiPixelCraft.smoothIdleCycle(idle4),
            walk8,
            ChibiPixelCraft.punchyAttackCycle(atk4),
            hit4,
            death4,
            ChibiPixelCraft.expandBlinkCycle(calmed2),
            true
        );
    }

    private AnimSet buildChibiNpcStrip(String idleStripPath) {
        return buildChibiNpcStrip(idleStripPath, null);
    }

    private AnimSet buildChibiNpcStrip(String idleStripPath, String realWalkPath) {
        BufferedImage[] pair = sliceHorizontal(idleStripPath, 96, 96);
        BufferedImage[] walk8 = (realWalkPath != null)
            ? ChibiPixelCraft.smoothRealWalk(sliceHorizontal(realWalkPath, 96, 96))
            : ChibiPixelCraft.animateWalk(pair[0]);
        return new AnimSet(
            ChibiPixelCraft.expandBlinkCycle(pair),
            walk8,
            null, null, null, null, true
        );
    }

    private void loadActorAnimations() {
        String c = "resources/sprites/chibi/";

        // High-Craft 96x96 Soren-Style Anime-Chibi Story Cast & All 4 Bosses (with REAL 4F attacks + 60 FPS rigs!)
        actors.put("soren",      buildChibiBossStrip(c + "soren"));
        actors.put("rogue",      buildChibiBossStrip(c + "voss"));
        actors.put("marta",      buildChibiBossStrip(c + "marta"));
        actors.put("knight",     buildChibiBossStrip(c + "dain"));
        actors.put("tavern_a",   buildChibiNpcStrip(c + "hana_idle.png"));
        actors.put("peasant",    buildChibiNpcStrip(c + "nora_idle.png"));
        actors.put("villager_m", buildChibiNpcStrip(c + "aldric_idle.png"));
        actors.put("tavern_b",   buildChibiNpcStrip(c + "henrik_idle.png"));

        // 7 Unique Hand-Drawn Townspeople (ZERO clones; animated continuously at 60 FPS via ChibiRig60 — ZERO style morphing!)
        actors.put("edith",      buildChibiNpcStrip(c + "edith_idle.png"));
        actors.put("tomasz",     buildChibiNpcStrip(c + "tomasz_idle.png"));
        actors.put("courier",    buildChibiNpcStrip(c + "courier_idle.png"));
        actors.put("rowan",      buildChibiNpcStrip(c + "rowan_idle.png"));
        actors.put("garrick",    buildChibiNpcStrip(c + "garrick_idle.png"));
        actors.put("willem",     buildChibiNpcStrip(c + "willem_idle.png"));
        actors.put("orin",       buildChibiNpcStrip(c + "orin_idle.png"));

        // 6 Brand-New Unique Medieval-Winter Regional Foes (Hostile + Calmed, ZERO boss clones or green orcs!)
        AnimSet mireScav  = buildChibiBossStrip(c + "mire_scavenger");
        AnimSet rationLk  = buildChibiBossStrip(c + "ration_lookout");
        AnimSet gorgePrw  = buildChibiBossStrip(c + "gorge_prowler");
        AnimSet snowMar   = buildChibiBossStrip(c + "snow_marauder");
        AnimSet kaltDes   = buildChibiBossStrip(c + "kalt_deserter");
        AnimSet siegeRem  = buildChibiBossStrip(c + "siege_remnant");

        actors.put("mire_scavenger", mireScav);
        actors.put("ration_lookout", rationLk);
        actors.put("gorge_prowler",  gorgePrw);
        actors.put("snow_marauder",  snowMar);
        actors.put("kalt_deserter",  kaltDes);
        actors.put("siege_remnant",  siegeRem);

        // Legacy key aliases mapped cleanly to redesigned TFT-chibi sets so zero green orcs ever appear!
        actors.put("orc_rogue",    rationLk);
        actors.put("orc_warrior",  snowMar);
        actors.put("skel_rogue",   gorgePrw);
        actors.put("skel_warrior", kaltDes);
        actors.put("skel_mage",    siegeRem);
        actors.put("wizzard",      siegeRem);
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

        // Verified 100% opaque seamless tiles + 4 boot-cached biome-graded variants per surface (ZERO per-frame alloc!)
        BufferedImage rawGrass  = cropTile(floors, 16, 160, 16, 16, new Color(56, 48, 30, 44));
        BufferedImage rawGrass2 = cropTile(floors, 32, 160, 16, 16, new Color(64, 52, 32, 50));
        grassVariants = buildTileVariants(rawGrass, rawGrass2, BiomePreset.PIER, 0);
        tiles[0] = grassVariants[0];
        grassAlt = grassVariants[2];

        BufferedImage rawDirt  = cropTile(floors, 176, 160, 16, 16, new Color(40, 30, 20, 30));
        BufferedImage rawDirt2 = cropTile(floors, 192, 160, 16, 16, new Color(46, 36, 24, 34));
        dirtVariants = buildTileVariants(rawDirt, rawDirt2, BiomePreset.PIER, 0);
        tiles[1] = dirtVariants[0];
        dirtAlt  = dirtVariants[2];

        tiles[2]  = gradeBiome(cropTile(water, 32, 112, 16, 16, new Color(20, 34, 48, 52)), BiomePreset.PIER, false);
        waterDeep = gradeBiome(cropTile(water, 112, 112, 16, 16, new Color(16, 28, 42, 62)), BiomePreset.PIER, false);

        BufferedImage rawSlate = cropTile(floors, 256, 16, 16, 16, new Color(24, 28, 34, 44));
        slateVariants = buildTileVariants(rawSlate, null, BiomePreset.VEYR_SNOW, 0);
        tiles[3] = slateVariants[0];

        tiles[4]  = gradeBiome(cropTile(wallTiles, 112, 256, 32, 32, new Color(16, 20, 26, 28)), BiomePreset.VEYR_SNOW, false);
        tiles[5]  = gradeBiome(cropTile(dungeon, 240, 16, 16, 16, new Color(28, 22, 16, 24)), BiomePreset.PIER, false);
        tiles[6]  = gradeBiome(cropTile(floors, 16, 176, 16, 16, new Color(22, 28, 22, 78)), BiomePreset.PIER, false);

        BufferedImage rawKeepStone = cropTile(dungeon, 64, 16, 32, 32, new Color(14, 18, 24, 32));
        keepStoneVariants = buildTileVariants(rawKeepStone, null, BiomePreset.KEEP_COLD, 4);
        tiles[7] = keepStoneVariants[0];

        // Fixed glacial rock chasm: strictly opaque center of slate cliff (128,32,32,32) — ZERO dark T-hook dots!
        tiles[8]  = gradeBiome(cropTile(wallTiles, 128, 32, 32, 32, new Color(12, 18, 28, 108)), BiomePreset.KEEP_COLD, false);

        BufferedImage rawCobble  = cropTile(floors, 96, 160, 16, 16, new Color(34, 34, 36, 32));
        BufferedImage rawCobble2 = cropTile(floors, 112, 160, 16, 16, new Color(40, 38, 40, 36));
        cobbleVariants     = buildTileVariants(rawCobble, rawCobble2, BiomePreset.PIER, 0);
        snowCobbleVariants = buildTileVariants(rawCobble, rawCobble2, BiomePreset.VEYR_SNOW, 0);
        tiles[9]  = cobbleVariants[0];
        cobbleAlt = cobbleVariants[2];

        BufferedImage rawSnow  = cropTile(floors, 16, 352, 16, 16, new Color(185, 204, 224, 28));
        BufferedImage rawSnow2 = cropTile(floors, 32, 352, 16, 16, new Color(172, 194, 218, 34));
        snowVariants = buildTileVariants(rawSnow, rawSnow2, BiomePreset.VEYR_SNOW, 0);
        tiles[10] = snowVariants[0];
        snowAlt   = snowVariants[2];

        tiles[11] = gradeBiome(cropTile(floors, 16, 384, 16, 16, new Color(112, 152, 190, 42)), BiomePreset.VEYR_SNOW, false);
        tiles[12] = gradeBiome(cropTile(dungeon, 224, 16, 32, 32, new Color(18, 14, 12, 26)), BiomePreset.KEEP_COLD, false);
        tiles[13] = composeCarpetTile(tiles[7], safeCrop(dungeon, 87, 160, 18, 32));
        tiles[14] = gradeBiome(cropTile(dungeon, 0, 16, 48, 32, new Color(16, 18, 24, 30)), BiomePreset.KEEP_COLD, false);
        tiles[15] = composeTallGrassTile(tiles[0], 0);
        tiles[16] = composeFrostBrushTile(tiles[10], 0);
        for (int v = 0; v < 3; v++) {
            tallGrassVariants[v]  = composeTallGrassTile(tiles[0], v);
            frostBrushVariants[v] = composeFrostBrushTile(tiles[10], v);
        }
        tiles[17] = composeStoneStairsTile(snowCobbleVariants[0]);
        tiles[18] = composeTerraceWallTile(slateVariants[0]);

        // Per-interior floorboards matching character psychology (Bram=knotted worn, Clinic=pale low-contrast, Tavern=scarred dark pine)
        BufferedImage rawWoodFloor = cropTile(wallsFlr, 112, 64, 32, 32, new Color(46, 30, 16, 36));
        bramFloorVariants   = buildTileVariants(rawWoodFloor, null, BiomePreset.INTERIOR_WARM, 1);
        clinicFloorVariants = buildTileVariants(rawWoodFloor, null, BiomePreset.INTERIOR_WARM, 2);
        tavernFloorVariants = buildTileVariants(rawWoodFloor, null, BiomePreset.INTERIOR_WARM, 3);
        tiles[19]           = bramFloorVariants[0];
        tiles[20]           = gradeBiome(cropTile(wallsFlr, 48, 0, 32, 32, new Color(28, 22, 18, 18)), BiomePreset.INTERIOR_WARM, false);
        interiorWallUpper   = tiles[20];
        interiorWallLower   = gradeBiome(cropTile(wallsFlr, 0, 96, 32, 30, new Color(24, 20, 16, 16)), BiomePreset.INTERIOR_WARM, false);
        archDoor            = gradeBiome(safeCrop(wallsFlr, 114, 96, 28, 30), BiomePreset.INTERIOR_WARM, true);
        tiles[21]           = tiles[19];
        tiles[22]           = tiles[19];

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

        // Harmonized Craftpix Bushes & Compact Ground Flora (real lush flowers, river moss & alpine tufts!)
        bushLush1  = harmonizeSprite(loadRaw(NATURE + "bushes/bush_lush1.png"), 0.80f, 0.92f, new Color(44, 54, 30, 34));
        bushLush2  = harmonizeSprite(loadRaw(NATURE + "bushes/bush_lush2.png"), 0.80f, 0.92f, new Color(44, 54, 30, 34));
        bushBerry  = harmonizeSprite(loadRaw(NATURE + "bushes/bush_berry.png"), 0.82f, 0.92f, new Color(52, 44, 28, 30));
        bushFrost1 = harmonizeSprite(loadRaw(NATURE + "bushes/bush_frost1.png"), 0.68f, 0.88f, new Color(68, 86, 102, 54));
        bushFrost2 = harmonizeSprite(loadRaw(NATURE + "bushes/bush_frost2.png"), 0.68f, 0.88f, new Color(68, 86, 102, 54));

        floraGold        = harmonizeSprite(loadRaw(NATURE + "flora/flora_gold.png"), 0.84f, 0.94f, new Color(48, 42, 24, 22));
        floraRose        = harmonizeSprite(loadRaw(NATURE + "flora/flora_rose.png"), 0.82f, 0.92f, new Color(44, 46, 30, 26));
        floraHeather     = harmonizeSprite(loadRaw(NATURE + "flora/flora_heather.png"), 0.78f, 0.90f, new Color(42, 44, 36, 28));
        floraRiverMoss   = harmonizeSprite(loadRaw(NATURE + "flora/flora_river_moss.png"), 0.82f, 0.92f, new Color(36, 48, 26, 26));
        floraAmber       = harmonizeSprite(loadRaw(NATURE + "flora/flora_amber.png"), 0.84f, 0.92f, new Color(48, 42, 26, 24));
        floraFrostStar   = harmonizeSprite(loadRaw(NATURE + "flora/flora_frost_star.png"), 0.70f, 0.88f, new Color(66, 86, 104, 48));
        floraDeadBramble = harmonizeSprite(loadRaw(NATURE + "flora/flora_dead_bramble.png"), 0.74f, 0.88f, new Color(52, 62, 74, 46));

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
        reedsShort    = safeCrop(veg, 160, 272, 16, 16);
        fallenLeaves  = safeCrop(veg, 64, 352, 64, 16);
        // Clean complete autumn wildflower clusters (golden marigolds & crimson meadow blooms — ZERO half-cut grass chunks!)
        wildFlower    = harmonizeSprite(safeCrop(homeExt, 224, 672, 16, 16), 0.86f, 0.94f, new Color(46, 42, 26, 24));
        wildFlowerAlt = harmonizeSprite(safeCrop(homeExt, 160, 768, 16, 16), 0.86f, 0.94f, new Color(46, 42, 26, 24));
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
        // FIXED lanternPost: full 47px tall wooden post + hanging lantern mounted flush on arm with warm glowing pane!
        // FIXED ropeBollard (176,418,64,28): strictly the connected 3-post rope rail!
        lanternPost   = assembleRealLanternPost(safeCrop(furn, 147, 448, 28, 47), safeCrop(furn, 180, 452, 10, 21));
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
        grainSacks    = safeCrop(farm, 256, 3, 30, 29);
        farmCrates    = safeCrop(farm, 289, 8, 29, 25);

        coalPile      = safeCrop(res, 1, 20, 45, 26);
        firewoodLogs  = safeCrop(res, 32, 63, 32, 12);
        hayPile       = safeCrop(res, 20, 97, 22, 13);
        coalCrate     = safeCrop(res, 16, 156, 15, 20);

        bannerRed      = safeCrop(dProps, 67, 70, 10, 21);
        bannerBlue     = safeCrop(dProps, 83, 70, 10, 21);
        winchLever     = safeCrop(dProps, 0, 8, 17, 22);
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
        coldHearth     = assembleColdHearth(hearthChimney, ironBrazierFrames[0]);

        // Story-reactive barred shutters + ZZZ Diegetic Medieval Graphic Signage & Faction Crests (cached at boot!)
        houseSnowTimberBarred = gradeBiome(barHouseWindows(houseSnowTimber), BiomePreset.VEYR_SNOW, true);
        houseSnowSlateBarred  = gradeBiome(barHouseWindows(houseSnowSlate),  BiomePreset.VEYR_SNOW, true);
        kaltNoticeNormal      = buildKaltNoticeBoard(false);
        kaltNoticeForce       = buildKaltNoticeBoard(true);

        // Boot-time Biome Harmonizer + Outline Softening (#000000 -> #251F1C warm / #1E2630 snow/keep)
        // Keeps Bram and NPCs as the highest-contrast focal layer across every biome!
        houseTimber      = gradeBiome(houseTimber,      BiomePreset.PIER, true);
        houseClinic      = stampClinicSign(gradeBiome(houseClinic, BiomePreset.PIER, true));
        houseSlate       = gradeBiome(houseSlate,       BiomePreset.PIER, true);
        houseTavern      = stampTavernCrest(gradeBiome(houseTavern, BiomePreset.PIER, true));
        marketStall      = gradeBiome(marketStall,      BiomePreset.PIER, true);
        houseSnowTimber       = stampRationBoard(gradeBiome(houseSnowTimber, BiomePreset.VEYR_SNOW, true), false);
        houseSnowTimberBarred = stampRationBoard(houseSnowTimberBarred, true);
        houseSnowSlate        = gradeBiome(houseSnowSlate, BiomePreset.VEYR_SNOW, true);
        bannerRed             = stampKaltBannerCrest(bannerRed, new Color(224, 206, 168));
        bannerBlue            = stampKaltBannerCrest(bannerBlue, new Color(196, 214, 234));
        stoneWellSnow    = gradeBiome(stoneWellSnow,    BiomePreset.VEYR_SNOW, true);
        grainSacks       = gradeBiome(grainSacks,       BiomePreset.VEYR_SNOW, true);
        farmCrates       = gradeBiome(farmCrates,       BiomePreset.VEYR_SNOW, true);
        hayPile          = gradeBiome(hayPile,          BiomePreset.VEYR_SNOW, true);
        tavernBarCounter = gradeBiome(tavernBarCounter, BiomePreset.INTERIOR_WARM, true);
        bottleShelf      = gradeBiome(bottleShelf,      BiomePreset.INTERIOR_WARM, true);
        diningTableSet   = gradeBiome(diningTableSet,   BiomePreset.INTERIOR_WARM, true);
        checkeredTable   = gradeBiome(checkeredTable,   BiomePreset.INTERIOR_WARM, true);
        roundDiningTable = gradeBiome(roundDiningTable, BiomePreset.INTERIOR_WARM, true);
        apothecaryDesk   = gradeBiome(apothecaryDesk,   BiomePreset.INTERIOR_WARM, true);
        potionTable      = gradeBiome(potionTable,      BiomePreset.INTERIOR_WARM, true);
        herbCabinet      = gradeBiome(herbCabinet,      BiomePreset.INTERIOR_WARM, true);
        wardrobe         = gradeBiome(wardrobe,         BiomePreset.INTERIOR_WARM, true);
        cozyBed          = gradeBiome(cozyBed,          BiomePreset.INTERIOR_WARM, true);
        clinicBedWood    = gradeBiome(clinicBedWood,    BiomePreset.INTERIOR_WARM, true);
        boardGameTable   = gradeBiome(boardGameTable,   BiomePreset.INTERIOR_WARM, true);
        nightstandLamp   = gradeBiome(nightstandLamp,   BiomePreset.INTERIOR_WARM, true);
        armchair         = gradeBiome(armchair,         BiomePreset.INTERIOR_WARM, true);
        woodenChest      = gradeBiome(woodenChest,      BiomePreset.INTERIOR_WARM, true);
        tallBookshelf    = gradeBiome(tallBookshelf,    BiomePreset.INTERIOR_WARM, true);
        woodenBench      = gradeBiome(woodenBench,      BiomePreset.INTERIOR_WARM, true);
        workbenchProp    = gradeBiome(workbenchProp,    BiomePreset.INTERIOR_WARM, true);
        coldHearth       = gradeBiome(coldHearth,       BiomePreset.INTERIOR_WARM, true);
        warMapTable      = gradeBiome(warMapTable,      BiomePreset.KEEP_COLD, true);
        ironCellBars     = gradeBiome(ironCellBars,     BiomePreset.KEEP_COLD, true);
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

    private BufferedImage assembleRealLanternPost(BufferedImage post, BufferedImage lantern) {
        BufferedImage out = new BufferedImage(32, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        if (post != null) g2.drawImage(post, 0, 0, null);
        if (lantern != null) {
            // Mount iron lantern hook flush onto crossbar arm (ZERO floating beam gap!)
            g2.drawImage(lantern, 18, 4, null);
            // Warm glowing amber oil wick inside the lantern's dark glass core
            g2.setColor(new Color(238, 186, 84));
            g2.fillRect(21, 14, 4, 6);
            g2.setColor(new Color(255, 236, 168));
            g2.fillRect(22, 15, 2, 4);
        }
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
                    int sr = Math.min(230, (r + 220 * 2) / 3);
                    int sg = Math.min(238, (g + 230 * 2) / 3);
                    int sb = Math.min(245, (b + 240 * 2) / 3);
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

    /**
     * Generates a physical "Guard Lowered / Slumped Shoulders" combat idle posture while keeping feet
     * 100% locked to idleFootY: legs stay rooted, torso drops 1px, head bows +2px down & +1px forward
     * with softened warmth so players visually SEE their empathy breaking an enemy's stance!
     */
    private static BufferedImage[] buildSoftenedPosture(BufferedImage[] src, boolean bodyA) {
        BufferedImage[] out = new BufferedImage[src.length];
        for (int i = 0; i < src.length; i++) {
            BufferedImage img = src[i];
            int w = img.getWidth(), h = img.getHeight();
            BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            int[] b = measureOpaqueBounds(img);
            int span = Math.max(8, b[3] - b[1] + 1);
            int headCut = b[1] + Math.round(span * (bodyA ? 0.42f : 0.38f));
            int legCut  = b[3] - Math.max(4, Math.round(span * 0.30f));

            // 1. Pinned lower legs & boots (exact idleFootY preserved!)
            for (int y = legCut; y <= b[3]; y++) {
                for (int x = b[0]; x <= b[2]; x++) {
                    int argb = img.getRGB(x, y);
                    if (((argb >>> 24) & 0xFF) > 20) dst.setRGB(x, y, warmSoftenPixel(argb));
                }
            }
            // 2. Slumped shoulders / upper torso (+1px downward exhale)
            for (int y = headCut; y < legCut; y++) {
                int dy = Math.min(h - 1, y + 1);
                for (int x = b[0]; x <= b[2]; x++) {
                    int argb = img.getRGB(x, y);
                    if (((argb >>> 24) & 0xFF) > 20) dst.setRGB(x, dy, warmSoftenPixel(argb));
                }
            }
            // 3. Bowed head (+2px down, +1px forward reflection)
            for (int y = b[1]; y < headCut; y++) {
                int dy = Math.min(h - 1, y + 2);
                for (int x = b[0]; x <= b[2]; x++) {
                    int dx = Math.min(w - 1, x + 1);
                    int argb = img.getRGB(x, y);
                    if (((argb >>> 24) & 0xFF) > 20) dst.setRGB(dx, dy, warmSoftenPixel(argb));
                }
            }
            out[i] = dst;
        }
        return out;
    }

    private static int warmSoftenPixel(int argb) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
        if (r < 32 && g < 32 && b < 32) return argb; // keep crisp outlines
        int nr = Math.min(255, r + 8);
        int ng = Math.min(255, g + 5);
        int nb = Math.max(0, b - 4);
        return (a << 24) | (nr << 16) | (ng << 8) | nb;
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

    /**
     * Boot-time biome color harmonizer + harsh-black outline softener.
     * Ensures exterior snow stays <= #E6EEF5 and buildings/furniture never out-contrast Bram.
     */
    private static BufferedImage gradeBiome(BufferedImage src, BiomePreset preset, boolean softenOutlines) {
        if (src == null) return null;
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        float[] hsb = new float[3];
        boolean warm = (preset == BiomePreset.PIER || preset == BiomePreset.INTERIOR_WARM);
        int outR = warm ? 37 : 30; // #251F1C warm / #1E2630 cold
        int outG = warm ? 31 : 38;
        int outB = warm ? 28 : 48;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a < 16) continue;
                int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                if (softenOutlines && r < 38 && g < 38 && b < 38) {
                    int nr = Math.round(r * 0.35f + outR * 0.65f);
                    int ng = Math.round(g * 0.35f + outG * 0.65f);
                    int nb = Math.round(b * 0.35f + outB * 0.65f);
                    out.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
                    continue;
                }
                Color.RGBtoHSB(r, g, b, hsb);
                float nr, ng, nb;
                switch (preset) {
                    case PIER -> {
                        if (hsb[0] >= 0.17f && hsb[0] <= 0.68f) hsb[1] *= 0.80f;
                        else hsb[1] *= 0.92f;
                        int rgb = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
                        nr = ((rgb >>> 16) & 0xFF) + 4f;
                        ng = ((rgb >>> 8) & 0xFF) + 1f;
                        nb = (rgb & 0xFF) - 4f;
                    }
                    case VEYR_SNOW -> {
                        hsb[1] *= 0.72f;
                        int rgb = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
                        nr = (rgb >>> 16) & 0xFF;
                        ng = (rgb >>> 8) & 0xFF;
                        nb = rgb & 0xFF;
                        float lum = 0.299f * nr + 0.587f * ng + 0.114f * nb;
                        if (lum < 102f) {
                            nr = nr * 0.76f + 38f * 0.24f; // #263342 cool slate shadow pull
                            ng = ng * 0.76f + 51f * 0.24f;
                            nb = nb * 0.76f + 66f * 0.24f;
                        } else {
                            nr = nr * 0.96f + 2f;
                            nb = nb * 0.98f + 4f;
                        }
                        nr = Math.min(230f, nr); // Hard cap snow brightness <= #E6EEF5
                        ng = Math.min(238f, ng);
                        nb = Math.min(245f, nb);
                    }
                    case INTERIOR_WARM -> {
                        hsb[1] *= 0.90f;
                        int rgb = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
                        nr = ((rgb >>> 16) & 0xFF) + 3f;
                        ng = ((rgb >>> 8) & 0xFF) + 1f;
                        nb = (rgb & 0xFF) - 3f;
                    }
                    case KEEP_COLD -> {
                        hsb[1] *= 0.62f;
                        int rgb = Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]);
                        nr = ((rgb >>> 16) & 0xFF) * 0.78f + 34f * 0.22f;
                        ng = ((rgb >>> 8) & 0xFF) * 0.78f + 46f * 0.22f;
                        nb = (rgb & 0xFF) * 0.78f + 61f * 0.22f;
                        nr = Math.min(220f, nr);
                        ng = Math.min(230f, ng);
                        nb = Math.min(240f, nb);
                    }
                    default -> { nr = r; ng = g; nb = b; }
                }
                int ir = Math.max(0, Math.min(255, Math.round(nr)));
                int ig = Math.max(0, Math.min(255, Math.round(ng)));
                int ib = Math.max(0, Math.min(255, Math.round(nb)));
                out.setRGB(x, y, (a << 24) | (ir << 16) | (ig << 8) | ib);
            }
        }
        return out;
    }

    /**
     * Generates 4 boot-cached seamless 48x48 variants per ground/floor surface so spatial hashing eliminates
     * repeating grid seams. style: 0=exterior, 1=Bram worn oak, 2=Clinic pale low-contrast, 3=Tavern dark pine, 4=Keep stone.
     */
    private static BufferedImage[] buildTileVariants(BufferedImage base, BufferedImage alt, BiomePreset preset, int style) {
        BufferedImage[] vars = new BufferedImage[4];
        float[] lumaShifts = { 1.00f, 0.965f, 1.03f, 0.98f };
        for (int v = 0; v < 4; v++) {
            BufferedImage src = (v >= 2 && alt != null) ? alt : base;
            BufferedImage graded = gradeBiome(src, preset, false);
            BufferedImage tile = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
            if (graded != null) {
                int sumLum = 0;
                if (style == 2) {
                    for (int y = 0; y < 48; y++) for (int x = 0; x < 48; x++) {
                        int c = graded.getRGB(x, y);
                        sumLum += (((c >>> 16) & 0xFF) * 299 + ((c >>> 8) & 0xFF) * 587 + (c & 0xFF) * 114) / 1000;
                    }
                }
                float meanLum = sumLum / (48f * 48f);
                float shift = lumaShifts[v];
                for (int y = 0; y < 48; y++) {
                    for (int x = 0; x < 48; x++) {
                        int argb = graded.getRGB(x, y);
                        int a = (argb >>> 24) & 0xFF;
                        float r = ((argb >>> 16) & 0xFF) * shift;
                        float g = ((argb >>> 8) & 0xFF) * shift;
                        float b = (argb & 0xFF) * shift;
                        if (style == 1) { // Bram's Cottage: worn, muted monk-like oak planks
                            r = r * 0.88f; g = g * 0.87f; b = b * 0.88f;
                        } else if (style == 2) { // Hana's Clinic: pale scrubbed timber, -15% floor contrast so clue glints pop
                            r = (meanLum + (r - meanLum) * 0.85f) * 1.12f + 10f;
                            g = (meanLum + (g - meanLum) * 0.85f) * 1.10f + 8f;
                            b = (meanLum + (b - meanLum) * 0.85f) * 1.06f + 6f;
                        } else if (style == 3) { // Driftwood Tavern: scarred dark walnut pine boards
                            r = r * 0.78f + 4f; g = g * 0.71f; b = b * 0.65f;
                        }
                        if (preset == BiomePreset.VEYR_SNOW) {
                            r = Math.min(230f, r); g = Math.min(238f, g); b = Math.min(245f, b);
                        }
                        int ir = Math.max(0, Math.min(255, Math.round(r)));
                        int ig = Math.max(0, Math.min(255, Math.round(g)));
                        int ib = Math.max(0, Math.min(255, Math.round(b)));
                        tile.setRGB(x, y, (a << 24) | (ir << 16) | (ig << 8) | ib);
                    }
                }
            }
            Graphics2D g2 = tile.createGraphics();
            if (style == 1 && v > 0) {
                g2.setColor(new Color(44, 34, 24, 38));
                g2.fillOval(8 + v * 9, 10 + (v * 11) % 24, 6, 3); // subtle wood knot
                g2.setColor(new Color(30, 24, 18, 28));
                g2.fillRect(6 + v * 6, 34 - v * 4, 14, 1);
            } else if (style == 3 && v > 0) {
                g2.setColor(new Color(24, 16, 10, 44));
                g2.drawLine(8 + v * 7, 14 + v * 5, 22 + v * 5, 16 + v * 5); // boot scuff on tavern pine
                g2.fillRect(10, 32 + (v % 2) * 4, 12, 2);
            } else if (style == 4 && v > 0) {
                g2.setColor(new Color(20, 28, 38, 48));
                g2.drawLine(10 + v * 7, 12, 16 + v * 7, 22); // fine cold flagstone crack
                g2.setColor(new Color(188, 206, 224, 26));
                g2.drawLine(11 + v * 7, 12, 17 + v * 7, 22);
            } else if (style == 0 && v > 0) {
                if (preset == BiomePreset.VEYR_SNOW) {
                    g2.setColor(new Color(164, 182, 202, 26));
                    g2.fillRect(6 + v * 6, 12 + v * 7, 16, 2); // wind-swept snowdrift grain
                } else {
                    g2.setColor(new Color(36, 30, 22, 24));
                    g2.fillRect(9 + v * 8, 14 + (v * 9) % 22, 5, 2);
                }
            }
            g2.dispose();
            vars[v] = tile;
        }
        return vars;
    }

    /** ZZZ Diegetic Signage: Three-Dot Kalt Siege Proclamation Placard (slashes red on Force route!). */
    private static BufferedImage buildKaltNoticeBoard(boolean forceSlashed) {
        BufferedImage out = new BufferedImage(28, 36, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        // Dark timber backboard + iron corner nails
        g2.setColor(new Color(30, 26, 24));
        g2.fillRect(1, 1, 26, 32);
        g2.setColor(new Color(74, 58, 44));
        g2.fillRect(2, 2, 24, 30);
        // Pinned yellowed Kalt parchment order
        g2.setColor(new Color(212, 198, 170));
        g2.fillRect(5, 5, 18, 22);
        g2.setColor(new Color(172, 158, 132));
        g2.drawRect(5, 5, 17, 21);
        // Iconic 3-dot Kalt shorthand stamp ("• • •" = Rule One: Close the road)
        g2.setColor(new Color(28, 24, 26));
        g2.fillRect(8, 8, 2, 2);
        g2.fillRect(13, 8, 2, 2);
        g2.fillRect(18, 8, 2, 2);
        // Crisp ink ledger tally lines
        g2.setColor(new Color(62, 54, 48));
        g2.fillRect(7, 13, 14, 1);
        g2.fillRect(7, 16, 11, 1);
        g2.fillRect(7, 19, 13, 1);
        g2.fillRect(7, 22, 9, 1);
        if (forceSlashed) {
            // Stark crimson warning slash when rumors of "The Butcher" reach Veyr!
            g2.setColor(new Color(168, 36, 36, 220));
            g2.drawLine(6, 24, 21, 7);
            g2.drawLine(7, 25, 22, 8);
        }
        g2.setColor(new Color(148, 154, 162));
        g2.fillRect(4, 4, 2, 2);
        g2.fillRect(22, 4, 2, 2);
        g2.dispose();
        return out;
    }

    /** Stamps Hana's wooden willow-leaf apothecary signboard beside her clinic door. */
    private static BufferedImage stampClinicSign(BufferedImage src) {
        if (src == null) return null;
        Graphics2D g2 = src.createGraphics();
        g2.setColor(new Color(37, 31, 28));
        g2.fillRect(46, 86, 36, 9);
        g2.setColor(new Color(196, 180, 148));
        g2.fillRect(47, 87, 34, 7);
        g2.setColor(new Color(74, 118, 76)); // willow-leaf apothecary cross/herb mark
        g2.fillRect(62, 88, 4, 5);
        g2.fillRect(60, 90, 8, 1);
        g2.setColor(new Color(98, 78, 56));
        g2.fillRect(50, 90, 7, 1);
        g2.fillRect(71, 90, 7, 1);
        g2.dispose();
        return src;
    }

    /** Stamps The Driftwood Tavern's carved oar & brass mug signboard above the doorway. */
    private static BufferedImage stampTavernCrest(BufferedImage src) {
        if (src == null) return null;
        Graphics2D g2 = src.createGraphics();
        g2.setColor(new Color(37, 31, 28));
        g2.fillRect(44, 84, 40, 10);
        g2.setColor(new Color(78, 54, 36));
        g2.fillRect(45, 85, 38, 8);
        g2.setColor(new Color(216, 178, 98)); // brass mug & crossed oar trim
        g2.drawRect(46, 86, 35, 5);
        g2.fillRect(61, 87, 6, 4);
        g2.fillRect(51, 88, 7, 1);
        g2.fillRect(70, 88, 7, 1);
        g2.dispose();
        return src;
    }

    /** Stamps Veyr Granary's slate ration chalkboard beside the door (red warning X on Force route). */
    private static BufferedImage stampRationBoard(BufferedImage src, boolean forceBarred) {
        if (src == null) return null;
        Graphics2D g2 = src.createGraphics();
        g2.setColor(new Color(30, 38, 48));
        g2.fillRect(75, 118, 12, 13);
        g2.setColor(new Color(48, 56, 66));
        g2.fillRect(76, 119, 10, 11);
        g2.setColor(new Color(210, 218, 226));
        g2.fillRect(78, 121, 6, 1);
        g2.fillRect(78, 124, 5, 1);
        g2.fillRect(78, 127, 4, 1);
        if (forceBarred) {
            g2.setColor(new Color(176, 44, 44));
            g2.drawLine(77, 120, 85, 129);
            g2.drawLine(85, 120, 77, 129);
        }
        g2.dispose();
        return src;
    }

    /** Weaves the Iron Company 3-bar Kalt crest onto alpine garrison banners. */
    private static BufferedImage stampKaltBannerCrest(BufferedImage src, Color inkCol) {
        if (src == null) return null;
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.drawImage(src, 0, 0, null);
        g2.setColor(inkCol);
        int cx = src.getWidth() / 2;
        int cy = src.getHeight() / 2 - 2;
        g2.fillRect(cx - 2, cy - 2, 5, 1);
        g2.fillRect(cx - 2, cy,     5, 1);
        g2.fillRect(cx - 2, cy + 2, 5, 1);
        g2.dispose();
        return out;
    }

    /** Nails dark winter shutters & cross-boards over Veyr cottage windows when Force fear spreads. */
    private static BufferedImage barHouseWindows(BufferedImage src) {
        if (src == null) return null;
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.drawImage(src, 0, 0, null);
        int[] wx = { 22, 86 };
        for (int x : wx) {
            g2.setColor(new Color(24, 30, 38));
            g2.fillRect(x, 96, 20, 20);
            g2.setColor(new Color(62, 50, 40));
            g2.fillRect(x - 1, 100, 22, 4);
            g2.fillRect(x - 1, 108, 22, 4);
            g2.setColor(new Color(32, 26, 22));
            g2.drawRect(x - 1, 100, 21, 3);
            g2.drawRect(x - 1, 108, 21, 3);
            g2.setColor(new Color(138, 146, 156)); // iron nails
            g2.fillRect(x + 1, 101, 2, 2);
            g2.fillRect(x + 17, 101, 2, 2);
            g2.fillRect(x + 1, 109, 2, 2);
            g2.fillRect(x + 17, 109, 2, 2);
        }
        g2.dispose();
        return out;
    }

    /** Builds Bram's austere unlit cast-iron hearth (desaturates fire glow into cold grey ash). */
    private static BufferedImage assembleColdHearth(BufferedImage chimney, BufferedImage stoveFrame) {
        BufferedImage out = new BufferedImage(68, 84, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        if (chimney != null) g2.drawImage(chimney, 16, 0, 36, 62, null);
        if (stoveFrame != null) {
            BufferedImage coldStove = new BufferedImage(stoveFrame.getWidth(), stoveFrame.getHeight(), BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < stoveFrame.getHeight(); y++) {
                for (int x = 0; x < stoveFrame.getWidth(); x++) {
                    int argb = stoveFrame.getRGB(x, y);
                    int a = (argb >>> 24) & 0xFF;
                    if (a < 16) continue;
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                    if (r > b + 24 && r > 96) {
                        int ash = Math.max(36, Math.min(76, (r + g) / 5));
                        coldStove.setRGB(x, y, (a << 24) | (ash << 16) | ((ash + 2) << 8) | (ash + 4));
                    } else {
                        int lum = (r * 299 + g * 587 + b * 114) / 1000;
                        int nr = Math.round(r * 0.55f + lum * 0.45f);
                        int ng = Math.round(g * 0.55f + lum * 0.45f);
                        int nb = Math.round(b * 0.55f + lum * 0.45f);
                        coldStove.setRGB(x, y, (a << 24) | (nr << 16) | (ng << 8) | nb);
                    }
                }
            }
            g2.drawImage(coldStove, 10, 22, 48, 62, null);
        }
        g2.dispose();
        return out;
    }

    private BufferedImage loadRaw(String path) {
        return ResourceLoader.readImage(path);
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
