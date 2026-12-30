package render;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Hand-crafted expressive 3/4 & front chibi-ink pixel art engine (64x64 logical frames, ~22x33 silhouette)
 * modeled on crisp modern indie chibi pixel art adapted to The Ledger of Veyr's dark medieval winter drama:
 *  - True 3/4 side perspective (BOTH eyes, sculpted cheeks, full brows, dynamic hair volume)
 *  - Multi-layer internal #19141E dark ink linework (chin/collar, hair bangs, arms, belt, weapons)
 *  - Hue-shifted 3-tone ramps + boot-cached 1px outer enamel-sticker rim shader
 *  - Dedicated lowered-weapon IDLE_CALMED boss postures locked to exact FOOT_Y = 50 (0px foot jitter)
 */
public final class ChibiPixelCraft {
    public static final int W = 64;
    public static final int H = 64;
    public static final int FOOT_Y = 50;
    public static final int INK = 0xFF19141E;

    public enum Dir { DOWN, UP, RIGHT, LEFT }
    public enum Pose { IDLE, WALK, SLICE, PIERCE, CRUSH, CAST, GUARD, HIT, DEATH, CALMED }
    public enum HairStyle { BRAM_SWEPT, HANA_BUN, SOREN_MESSY, VOSS_CAP, MARTA_KERCHIEF, DAIN_BUZZ, CURLY_WARM, WORKER_CAP, TRADER_MOP }
    public enum EyeStyle { STEADY_TIRED, DRY_CALM, SLEEPLESS_SHARP, WORRIED_WIDE, FIERCE_NARROW, STERN_SQUINT, WARM_SMILE }
    public enum WeaponType { NONE, WRAPPED_SWORD, LOCK_WRENCH, LANTERN, HALBERD, HUNTING_BOW, BROADSWORD, LONGSWORD, SATCHEL }

    public static final class CharSpec {
        public final int skinHi, skinMid, skinSh, blush;
        public final int hairHi, hairMid, hairSh;
        public final int topHi, topMid, topSh;
        public final int coatHi, coatMid, coatSh;
        public final int pantsMid, pantsSh, bootCol, accentCol;
        public final HairStyle hair;
        public final EyeStyle eyes;
        public final WeaponType weapon;
        public final boolean stubble, fullBeard, scarf, underEyeDark, pauldron, apron;

        public CharSpec(int skinHi, int skinMid, int skinSh, int blush,
                        int hairHi, int hairMid, int hairSh,
                        int topHi, int topMid, int topSh,
                        int coatHi, int coatMid, int coatSh,
                        int pantsMid, int pantsSh, int bootCol, int accentCol,
                        HairStyle hair, EyeStyle eyes, WeaponType weapon,
                        boolean stubble, boolean fullBeard, boolean scarf,
                        boolean underEyeDark, boolean pauldron, boolean apron) {
            this.skinHi = skinHi; this.skinMid = skinMid; this.skinSh = skinSh; this.blush = blush;
            this.hairHi = hairHi; this.hairMid = hairMid; this.hairSh = hairSh;
            this.topHi = topHi; this.topMid = topMid; this.topSh = topSh;
            this.coatHi = coatHi; this.coatMid = coatMid; this.coatSh = coatSh;
            this.pantsMid = pantsMid; this.pantsSh = pantsSh; this.bootCol = bootCol; this.accentCol = accentCol;
            this.hair = hair; this.eyes = eyes; this.weapon = weapon;
            this.stubble = stubble; this.fullBeard = fullBeard; this.scarf = scarf;
            this.underEyeDark = underEyeDark; this.pauldron = pauldron; this.apron = apron;
        }
    }

    // --- Story-Matched Cast Specifications (Hue-Shifted Medieval Winter Palettes) ---

    public static final CharSpec BRAM_BASE = new CharSpec(
        0xFFF6D9BF, 0xFFE5BC99, 0xFFC59171, 0xFFDC9682,
        0xFF72574A, 0xFF4C3932, 0xFF2D2122,
        0xFFF5F0E4, 0xFFE8DFCB, 0xFFC5BAA3,  // #EFE7D4 weathered linen tunic
        0xFF567CA2, 0xFF3B5B7D, 0xFF263D58,  // #3B5B7D slate-indigo ferryman cloak
        0xFF48403B, 0xFF2F2928, 0xFF392B24, 0xFFDAB366,
        HairStyle.BRAM_SWEPT, EyeStyle.STEADY_TIRED, WeaponType.NONE,
        true, false, false, false, false, false
    );

    public static final CharSpec BRAM_LOCKWRIGHT = new CharSpec(
        0xFFF6D9BF, 0xFFE5BC99, 0xFFC59171, 0xFFDC9682,
        0xFF72574A, 0xFF4C3932, 0xFF2D2122,
        0xFFF5F0E4, 0xFFE8DFCB, 0xFFC5BAA3,
        0xFF567CA2, 0xFF3B5B7D, 0xFF263D58,
        0xFF48403B, 0xFF2F2928, 0xFF392B24, 0xFFDAB366,
        HairStyle.BRAM_SWEPT, EyeStyle.STEADY_TIRED, WeaponType.LOCK_WRENCH,
        true, false, true, false, false, false
    );

    public static final CharSpec BRAM_DRIFTBLADE = new CharSpec(
        0xFFF6D9BF, 0xFFE5BC99, 0xFFC59171, 0xFFDC9682,
        0xFF72574A, 0xFF4C3932, 0xFF2D2122,
        0xFFEDE6D7, 0xFFD8CFBD, 0xFFB5AA98,
        0xFF4B6D91, 0xFF334E6D, 0xFF20344A,
        0xFF3E3839, 0xFF282325, 0xFF322520, 0xFFCCA35D,
        HairStyle.BRAM_SWEPT, EyeStyle.STEADY_TIRED, WeaponType.WRAPPED_SWORD,
        true, false, false, false, false, false
    );

    public static final CharSpec BRAM_LANTERN = new CharSpec(
        0xFFF6D9BF, 0xFFE5BC99, 0xFFC59171, 0xFFDC9682,
        0xFF72574A, 0xFF4C3932, 0xFF2D2122,
        0xFFF6F1E2, 0xFFE9E0C9, 0xFFC7BBA3,
        0xFF5C7F9E, 0xFF3E5E7E, 0xFF28405B,
        0xFF473F3A, 0xFF2E2827, 0xFF3A2C23, 0xFFF4CA66,
        HairStyle.BRAM_SWEPT, EyeStyle.STEADY_TIRED, WeaponType.LANTERN,
        true, false, true, false, false, false
    );

    public static final CharSpec HANA = new CharSpec(
        0xFFFBE2CC, 0xFFEDC6A8, 0xFFCE9C7E, 0xFFE8A08E,
        0xFF9C5B47, 0xFF723E30, 0xFF492620,
        0xFFF5EFE4, 0xFFE2D9C7, 0xFFC0B6A3,
        0xFF788C6E, 0xFF576B50, 0xFF3B4B38,  // sage-olive wool healer shawl
        0xFF4E4A52, 0xFF35323A, 0xFF443329, 0xFF92CA8E,
        HairStyle.HANA_BUN, EyeStyle.DRY_CALM, WeaponType.SATCHEL,
        false, false, false, false, false, false
    );

    public static final CharSpec SOREN = new CharSpec(
        0xFFF4E9E0, 0xFFE5D2C6, 0xFFC6AEA3, 0xFFD4B6B0,
        0xFFD2D8E0, 0xFF98A2AE, 0xFF606B7A,  // ash-silver messy bangs
        0xFFDBD9D3, 0xFFBCB9B4, 0xFF929090,
        0xFF4F5A6C, 0xFF343D4C, 0xFF202734,  // high-collar slate-black greatcoat
        0xFF303440, 0xFF1F222C, 0xFF242126, 0xFFCFA962,
        HairStyle.SOREN_MESSY, EyeStyle.SLEEPLESS_SHARP, WeaponType.LONGSWORD,
        false, false, true, true, false, false
    );

    public static final CharSpec VOSS = new CharSpec(
        0xFFF3D5BC, 0xFFE2B897, 0xFFBF8D6E, 0xFFE08372,
        0xFF6E5947, 0xFF4E3F34, 0xFF332822,
        0xFFA28E72, 0xFF806E57, 0xFF5D4F3E,
        0xFF747B5C, 0xFF565D44, 0xFF3B4030,  // quilted winter watch coat
        0xFF46403A, 0xFF302B27, 0xFF372A21, 0xFFC27750,
        HairStyle.VOSS_CAP, EyeStyle.WORRIED_WIDE, WeaponType.HALBERD,
        true, false, true, false, false, false
    );

    public static final CharSpec MARTA = new CharSpec(
        0xFFF5D8C0, 0xFFE5BC9B, 0xFFC39072, 0xFFDD8E7D,
        0xFF785140, 0xFF56392E, 0xFF38231D,
        0xFFEDE1CB, 0xFFD5C6AD, 0xFFB0A189,
        0xFFB04F4D, 0xFF883738, 0xFF5E2328,  // crimson-rust kerchief & winter vest
        0xFF504540, 0xFF372F2D, 0xFF3D2C24, 0xFFDCBF92,
        HairStyle.MARTA_KERCHIEF, EyeStyle.FIERCE_NARROW, WeaponType.HUNTING_BOW,
        false, false, true, false, false, false
    );

    public static final CharSpec DAIN = new CharSpec(
        0xFFF1CFB5, 0xFFDFB290, 0xFFBC8968, 0xFFD28B76,
        0xFFC2BEB7, 0xFF8E8B86, 0xFF5D5B5A,  // salt-and-pepper crew cut + sculpted beard!
        0xFFA0988E, 0xFF7C7670, 0xFF575351,
        0xFF5B6574, 0xFF414A58, 0xFF2B323E,  // battered 3rd Company slate coat
        0xFF403C3B, 0xFF2C2829, 0xFF322722, 0xFFA2AFBD,
        HairStyle.DAIN_BUZZ, EyeStyle.STERN_SQUINT, WeaponType.BROADSWORD,
        false, true, false, false, true, false
    );

    public static final CharSpec PEASANT_F = new CharSpec(
        0xFFF9E0C9, 0xFFEAC2A3, 0xFFCA9779, 0xFFE69A8A,
        0xFF856956, 0xFF60493C, 0xFF403028,
        0xFFA77153, 0xFF84553D, 0xFF603D2C,
        0xFF94604D, 0xFF71463A, 0xFF4E3028,
        0xFF5C4C41, 0xFF40352D, 0xFF3E2D24, 0xFFF0E7D5,
        HairStyle.CURLY_WARM, EyeStyle.WARM_SMILE, WeaponType.NONE,
        false, false, false, false, false, true
    );

    public static final CharSpec VILLAGER_M = new CharSpec(
        0xFFF2D1B6, 0xFFE1B592, 0xFFBF8D6D, 0xFFD6907A,
        0xFF806F5E, 0xFF5C4E42, 0xFF3D332C,
        0xFFAE9A7C, 0xFF8C7A62, 0xFF685A48,
        0xFF806850, 0xFF624F3C, 0xFF45362A,
        0xFF4E463E, 0xFF352F2A, 0xFF3A2C22, 0xFFC9A464,
        HairStyle.WORKER_CAP, EyeStyle.DRY_CALM, WeaponType.NONE,
        true, false, false, false, false, false
    );

    public static final CharSpec TRADER_M = new CharSpec(
        0xFFF3D4BA, 0xFFE3B997, 0xFFC18F70, 0xFFD7927D,
        0xFF826045, 0xFF5E4431, 0xFF3E2B20,
        0xFFDFD2BA, 0xFFBEB098, 0xFF968974,
        0xFF745B45, 0xFF574231, 0xFF3C2D22,
        0xFF49433E, 0xFF322D2A, 0xFF382A21, 0xFFDAB268,
        HairStyle.TRADER_MOP, EyeStyle.DRY_CALM, WeaponType.SATCHEL,
        false, false, true, false, false, false
    );

    private ChibiPixelCraft() {}

    public static BufferedImage[] buildAnim(CharSpec spec, Dir dir, Pose pose, int frames) {
        BufferedImage[] out = new BufferedImage[frames];
        for (int i = 0; i < frames; i++) out[i] = renderFrame(spec, dir, pose, i, frames);
        return out;
    }

    /** Boot/lazy-cached 1px outer "enamel sticker" rim around an already dark-inked pixel sprite. */
    public static BufferedImage addStickerRim(BufferedImage src, Color rimColor) {
        if (src == null || rimColor == null) return src;
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        int rimRgb = rimColor.getRGB();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) >= 128) {
                    out.setRGB(x, y, argb);
                } else {
                    boolean touches = (x > 0 && alphaAt(src, x - 1, y) >= 128)
                        || (x + 1 < w && alphaAt(src, x + 1, y) >= 128)
                        || (y > 0 && alphaAt(src, x, y - 1) >= 128)
                        || (y + 1 < h && alphaAt(src, x, y + 1) >= 128);
                    if (touches) out.setRGB(x, y, rimRgb);
                }
            }
        }
        return out;
    }

    public static BufferedImage[] reinforceInkOutline(BufferedImage[] frames) {
        if (frames == null) return null;
        BufferedImage[] out = new BufferedImage[frames.length];
        for (int i = 0; i < frames.length; i++) out[i] = reinforceOne(frames[i]);
        return out;
    }

    private static BufferedImage reinforceOne(BufferedImage src) {
        if (src == null) return null;
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) >= 128) {
                    int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
                    boolean border = (x == 0 || y == 0 || x == w - 1 || y == h - 1
                        || alphaAt(src, x - 1, y) < 80 || alphaAt(src, x + 1, y) < 80
                        || alphaAt(src, x, y - 1) < 80 || alphaAt(src, x, y + 1) < 80);
                    out.setRGB(x, y, (border && r < 54 && g < 54 && b < 54) ? INK : argb);
                }
            }
        }
        return out;
    }

    private static int alphaAt(BufferedImage img, int x, int y) {
        return (img.getRGB(x, y) >>> 24) & 0xFF;
    }

    // --- Layered Multi-Ink 64x64 Pixel Engine ---

    private static BufferedImage renderFrame(CharSpec s, Dir dir, Pose pose, int f, int total) {
        if (dir == Dir.LEFT) {
            return util.UtilityTool.flipHorizontal(renderFrame(s, Dir.RIGHT, pose, f, total));
        }

        int[][] canvas = new int[W][H];
        int cx = 32;
        int footY = FOOT_Y;
        boolean side = (dir == Dir.RIGHT); // True 3/4 view!
        boolean back = (dir == Dir.UP);

        int bobY = 0, stepPhase = 0, leanX = 0, headDropY = 0;
        switch (pose) {
            case IDLE -> bobY = (f % 4 == 1 || f % 4 == 2) ? 1 : 0;
            case CALMED -> { bobY = (f % 4 == 2) ? 1 : 0; headDropY = 1; }
            case WALK -> { stepPhase = f % 4; bobY = (stepPhase == 1 || stepPhase == 3) ? -1 : 0; }
            case SLICE, PIERCE, CRUSH -> {
                float p = total > 1 ? (f / (float) (total - 1)) : 0.5f;
                leanX = (p < 0.25f) ? -2 : (p < 0.72f ? 3 : 1);
                bobY = (p >= 0.25f && p < 0.72f) ? 1 : 0;
            }
            case CAST -> { bobY = (f == 2 || f == 3) ? -1 : 0; leanX = (f >= 2 && f <= 4) ? 1 : 0; }
            case GUARD -> { bobY = 1; leanX = -1; }
            case HIT -> { leanX = (f == 0 || f == 1) ? -3 : -1; bobY = (f == 0) ? -1 : 0; }
            case DEATH -> { headDropY = Math.min(5, f * 2); bobY = Math.min(4, f + 1); leanX = -Math.min(3, f); }
        }

        int bx = cx + leanX;
        // Chunky Ref-1/2 chibi proportions: Head 18x15 (y=19..33), Torso 14x10 (y=34..43), Legs 12x6 (y=44..49), sole=50
        int headTop = 19 + bobY + headDropY;
        int bodyTop = 34 + bobY + Math.min(2, headDropY);
        int legTop  = 44;

        // LAYER 1: Back Hair / Trailing Cloak Cape (inked cleanly behind body!)
        int[][] backLayer = new int[W][H];
        drawBackCapeAndHair(backLayer, s, bx, headTop, bodyTop, side, back, pose, f);
        compositeInked(canvas, backLayer, footY);

        // LAYER 2: Back Weapon (Halberd / Polearm / Longsword / Bow held cleanly clear of face!)
        int[][] backWep = new int[W][H];
        drawBackWeapon(backWep, s, bx, bodyTop, footY - 1, side, back, pose, f);
        compositeInked(canvas, backWep, footY);

        // LAYER 3: Legs & Boots (each boot separated by crisp 1px dark ink, pinned to FOOT_Y = 50!)
        int[][] legsL = new int[W][H];
        int[][] legsR = new int[W][H];
        drawLegs(legsL, legsR, s, bx, legTop, footY - 1, side, pose, stepPhase);
        compositeInked(canvas, legsL, footY);
        compositeInked(canvas, legsR, footY);

        // LAYER 4: Far Arm (behind torso in 3/4 view)
        if (side) {
            int[][] farArm = new int[W][H];
            drawFarArm34(farArm, s, bx, bodyTop, pose, f, stepPhase);
            compositeInked(canvas, farArm, footY);
        }

        // LAYER 5: Torso, Layered Tunic, Cloak Shoulders, Apron, Belt & Scarf (inked hem over pants!)
        int[][] torso = new int[W][H];
        drawTorso(torso, s, bx, bodyTop, legTop, side, back);
        compositeInked(canvas, torso, footY);

        // LAYER 6: Near Arm(s) & Foreground Hand Gear / Satchel / Lantern / Sword Strike (inked over torso!)
        int[][] frontArms = new int[W][H];
        drawFrontArmsAndGear(frontArms, s, bx, bodyTop, footY - 1, side, back, pose, f, stepPhase);
        compositeInked(canvas, frontArms, footY);

        // LAYER 7: Rounded 17x14 Chibi Head & Ears (inked chin line cleanly separates head from collar!)
        int[][] headBase = new int[W][H];
        drawHeadShape(headBase, s, bx, headTop, side, back);
        compositeInked(canvas, headBase, footY);

        // LAYER 8: Expressive 3/4 & Front Face Features (BOTH eyes, sculpted brows, blush, beard/stubble!)
        if (!back) {
            drawFaceFeatures(canvas, s, bx, headTop, side, pose, f);
        }

        // LAYER 9: Voluminous Sculpted Hair / Cap / Kerchief (outer dark ink + soft skin cast shadow under bangs!)
        int[][] hairLayer = new int[W][H];
        drawHairVolume(hairLayer, s, bx, headTop, side, back);
        boolean hardBrim = (s.hair == HairStyle.VOSS_CAP || s.hair == HairStyle.WORKER_CAP || s.hair == HairStyle.MARTA_KERCHIEF);
        compositeInkedHair(canvas, hairLayer, s.skinSh, hardBrim, footY);

        // LAYER 10: Foreground Weapon Strike / Slash Arc on Attack Frames (never obscures face on idle!)
        if (side && (pose == Pose.SLICE || pose == Pose.PIERCE || pose == Pose.CRUSH)) {
            int[][] atkLayer = new int[W][H];
            drawAttackBladeAndArc(atkLayer, s, bx, bodyTop, pose, f);
            compositeInked(canvas, atkLayer, footY);
        }

        // Final pixel rasterization
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                if (canvas[x][y] != 0) img.setRGB(x, y, canvas[x][y]);
            }
        }
        return img;
    }

    /** Composites a layer onto canvas with a crisp 1px #19141E dark ink border around its silhouette! */
    private static void compositeInked(int[][] dst, int[][] layer, int footY) {
        // 1. Stamp 1px dark outline
        for (int y = 1; y <= footY; y++) {
            for (int x = 1; x < W - 1; x++) {
                if (layer[x][y] == 0) {
                    boolean n = (layer[x - 1][y] != 0) || (layer[x + 1][y] != 0)
                        || (layer[x][y - 1] != 0) || (layer[x][y + 1] != 0);
                    if (n) dst[x][y] = INK;
                }
            }
        }
        // 2. Stamp interior pixels
        for (int y = 1; y <= footY; y++) {
            for (int x = 1; x < W - 1; x++) {
                if (layer[x][y] != 0) dst[x][y] = layer[x][y];
            }
        }
    }

    /**
     * Composites hair/headgear: crisp 1px dark ink outside silhouette, and a soft warm cast shadow (skinSh)
     * beneath forehead bangs so eyebrows and eyes always breathe cleanly on pale skin!
     */
    private static void compositeInkedHair(int[][] dst, int[][] hair, int skinSh, boolean hardBrim, int footY) {
        for (int y = 1; y <= footY; y++) {
            for (int x = 1; x < W - 1; x++) {
                if (hair[x][y] == 0) {
                    boolean touchesHair = (hair[x - 1][y] != 0) || (hair[x + 1][y] != 0)
                        || (hair[x][y - 1] != 0) || (hair[x][y + 1] != 0);
                    if (touchesHair) {
                        if (dst[x][y] == 0) {
                            dst[x][y] = INK;
                        } else if (hair[x][y - 1] != 0 && y < 27) {
                            dst[x][y] = hardBrim ? INK : skinSh;
                        }
                    }
                }
            }
        }
        for (int y = 1; y <= footY; y++) {
            for (int x = 1; x < W - 1; x++) {
                if (hair[x][y] != 0) dst[x][y] = hair[x][y];
            }
        }
    }

    private static void drawBackCapeAndHair(int[][] px, CharSpec s, int bx, int headTop, int bodyTop,
                                            boolean side, boolean back, Pose pose, int f) {
        int sway = (pose == Pose.WALK && f % 4 == 1) ? -1 : ((pose == Pose.WALK && f % 4 == 3) ? 1 : 0);
        // Flowing cloak hem trailing behind in 3/4 view (iconic Bram / Soren silhouette!)
        if (side) {
            fillRect(px, bx - 9 + sway, bodyTop + 1, 6, 10, s.coatSh);
            fillRect(px, bx - 8 + sway, bodyTop + 1, 4, 8, s.coatMid);
        } else {
            fillRect(px, bx - 8, bodyTop + 2, 16, 9, s.coatSh);
        }
        // Distinct back hair silhouette (Hana's side bun, Marta's braid + kerchief tail, Bram's nape tuft!)
        if (s.hair == HairStyle.HANA_BUN) {
            int ox = side ? bx - 11 : bx + 7;
            fillOval(px, ox, headTop + 2, 6, 6, s.hairMid);
            fillRect(px, ox + 1, headTop + 3, 2, 2, s.hairHi);
            fillRect(px, ox + (side ? 4 : 0), headTop + 4, 2, 3, s.accentCol); // sage ribbon tie!
        } else if (s.hair == HairStyle.MARTA_KERCHIEF) {
            if (side) {
                fillRect(px, bx - 10, headTop + 5, 5, 11, s.coatSh);
                fillRect(px, bx - 9, headTop + 8, 3, 8, s.hairMid); // braided chestnut tail!
            } else {
                fillRect(px, bx - 9, headTop + 7, 3, 8, s.hairSh);
                fillRect(px, bx + 7, headTop + 7, 3, 8, s.hairSh);
            }
        } else if (s.hair == HairStyle.BRAM_SWEPT || s.hair == HairStyle.SOREN_MESSY) {
            if (side) {
                fillRect(px, bx - 10, headTop + 5, 4, 8, s.hairSh);
                fillRect(px, bx - 11, headTop + 8, 2, 3, s.hairMid); // windswept nape lock!
            }
        } else if (s.hair == HairStyle.CURLY_WARM) {
            fillOval(px, bx - 11, headTop + 2, 7, 10, s.hairSh);
            fillOval(px, bx + 5, headTop + 2, 7, 10, s.hairSh);
        }
    }

    /** Draws long/held boss weapons OFF TO THE SIDE (strictly clear of faces!) in idle/calmed poses. */
    private static void drawBackWeapon(int[][] px, CharSpec s, int bx, int bodyTop, int soleY,
                                       boolean side, boolean back, Pose pose, int f) {
        if (back || pose == Pose.SLICE || pose == Pose.PIERCE || pose == Pose.CRUSH || pose == Pose.CAST) return;
        int wy = bodyTop + 3;
        switch (s.weapon) {
            case HALBERD -> {
                // Voss holds his halberd cleanly to his RIGHT/BACK flank (NEVER blocking his face!)
                int hx = side ? bx + 10 : bx + 10;
                if (pose == Pose.CALMED) {
                    // Grounded straight vertically at his side, tip lowered!
                    fillRect(px, hx + 1, bodyTop - 12, 2, soleY - (bodyTop - 12) + 1, 0xFF74563C);
                    fillRect(px, hx - 1, bodyTop - 12, 3, 5, 0xFFA4B0BC);
                } else {
                    fillRect(px, hx, bodyTop - 15, 2, 27, 0xFF74563C);
                    fillRect(px, hx + 2, bodyTop - 16, 4, 6, 0xFFB8C6D4);
                    fillRect(px, hx + 1, bodyTop - 18, 2, 3, 0xFFE2ECF4);
                    fillRect(px, hx - 1, bodyTop - 13, 1, 3, 0xFF94A2B0);
                }
            }
            case BROADSWORD -> {
                // Capt. Dain rests his heavy notched broadsword over his back shoulder (hostile) or planted in snow (calmed)!
                if (pose == Pose.CALMED) {
                    int sx = bx + 10;
                    fillRect(px, sx - 2, bodyTop + 4, 6, 2, 0xFF7C8694);
                    fillRect(px, sx, bodyTop + 6, 2, soleY - (bodyTop + 6) + 1, 0xFFB8C4D0);
                    set(px, sx, bodyTop + 2, 0xFF6B4B34);
                } else {
                    // Broadsword angled upright behind left shoulder — face & beard 100% unobstructed!
                    int sx = bx - 10;
                    for (int i = 0; i < 15; i++) {
                        int x = sx - i / 4;
                        int y = bodyTop + 4 - i;
                        fillRect(px, x, y, 3, 1, (i % 5 == 2) ? 0xFFA2B0BE : 0xFFD2DCE6);
                        set(px, x, y, 0xFFEEF4F8);
                    }
                    fillRect(px, sx - 1, bodyTop + 4, 5, 2, 0xFF705038);
                }
            }
            case LONGSWORD -> {
                // Soren holds his Kalt steel longsword low & angled forward-down (never across his sleepless face!)
                int sx = bx + 9;
                if (pose == Pose.CALMED) {
                    fillRect(px, sx - 1, bodyTop + 6, 4, 2, 0xFFC8A65E);
                    fillRect(px, sx, bodyTop + 8, 2, soleY - (bodyTop + 8) + 1, 0xFFC4D0DC);
                } else {
                    fillRect(px, sx - 1, bodyTop + 4, 4, 2, 0xFFC8A65E);
                    for (int i = 0; i < 13; i++) {
                        int x = sx + 1 + i / 3;
                        int y = bodyTop + 3 - i;
                        fillRect(px, x, y, 2, 1, 0xFFDCE8F2);
                        set(px, x + 1, y, 0xFF8C9EB2);
                    }
                }
            }
            case HUNTING_BOW -> {
                int sx = bx + 9;
                if (pose == Pose.CALMED) {
                    fillRect(px, sx + 1, bodyTop + 3, 2, 12, 0xFF805838);
                    fillRect(px, sx, bodyTop + 4, 1, 10, 0xFFD6CCB6);
                } else {
                    // Curved bow held forward at chest height — completely clear of Marta's face!
                    fillRect(px, sx + 2, bodyTop - 4, 2, 15, 0xFF946640);
                    set(px, sx + 1, bodyTop - 5, 0xFF704A2E);
                    set(px, sx + 1, bodyTop + 11, 0xFF704A2E);
                    fillRect(px, sx, bodyTop - 4, 1, 15, 0xFFE2D8C4);
                    fillRect(px, sx - 1, bodyTop + 3, 7, 1, 0xFFB4A892);
                    set(px, sx + 6, bodyTop + 3, 0xFFE2ECF4);
                }
            }
            case LOCK_WRENCH -> {
                int sx = bx + 10;
                fillRect(px, sx, bodyTop - 5, 2, 14, 0xFF84909C);
                fillRect(px, sx - 2, bodyTop - 8, 6, 4, 0xFFB0BCC8);
                fillRect(px, sx, bodyTop - 8, 2, 2, 0);
            }
            case WRAPPED_SWORD -> {
                // Linen-wrapped short sword slung cleanly beside Bram's hip
                int sx = bx + 9;
                fillRect(px, sx, wy - 4, 2, 11, 0xFFE0D6C0);
                fillRect(px, sx - 1, wy - 2, 4, 2, 0xFF7A5B3E);
                set(px, sx, wy - 5, 0xFFDAB366);
            }
            default -> {}
        }
    }

    private static void drawLegs(int[][] leftLeg, int[][] rightLeg, CharSpec s, int bx, int legTop, int soleY,
                                 boolean side, Pose pose, int step) {
        if (pose == Pose.DEATH) {
            fillRect(leftLeg, bx - 6, soleY - 4, 12, 4, s.pantsSh);
            fillRect(rightLeg, bx - 6, soleY - 2, 6, 3, s.bootCol);
            fillRect(rightLeg, bx + 2, soleY - 2, 5, 3, s.bootCol);
            return;
        }
        int lOffX = 0, rOffX = 0, lLift = 0, rLift = 0;
        if (pose == Pose.WALK) {
            if (side) {
                if (step == 1) { lOffX = -3; rOffX = 3; rLift = 1; }
                else if (step == 3) { lOffX = 3; rOffX = -3; lLift = 1; }
            } else {
                if (step == 1) lLift = 1;
                else if (step == 3) rLift = 1;
            }
        } else if (pose == Pose.SLICE || pose == Pose.PIERCE || pose == Pose.CRUSH) {
            lOffX = -3; rOffX = 3;
        } else if (pose == Pose.GUARD) {
            lOffX = -2; rOffX = 2;
        }

        if (side) {
            // Back leg (3/4 staggered)
            fillRect(leftLeg, bx - 4 + lOffX, legTop, 4, soleY - legTop - lLift, s.pantsSh);
            fillRect(leftLeg, bx - 4 + lOffX, soleY - 2 - lLift, 5, 3, darken(s.bootCol));
            // Front leg
            fillRect(rightLeg, bx + 1 + rOffX, legTop, 4, soleY - legTop - rLift, s.pantsMid);
            fillRect(rightLeg, bx + 1 + rOffX, soleY - 2 - rLift, 5, 3, s.bootCol);
        } else {
            fillRect(leftLeg, bx - 5, legTop, 4, soleY - legTop - lLift, s.pantsMid);
            fillRect(leftLeg, bx - 5, soleY - 2 - lLift, 4, 3, s.bootCol);
            fillRect(rightLeg, bx + 1, legTop, 4, soleY - legTop - rLift, s.pantsMid);
            fillRect(rightLeg, bx + 1, soleY - 2 - rLift, 4, 3, s.bootCol);
        }
    }

    private static void drawFarArm34(int[][] px, CharSpec s, int bx, int bodyTop, Pose pose, int f, int step) {
        int armY = bodyTop + 2;
        if (pose == Pose.CAST) {
            fillRect(px, bx + 5, armY - 1, 5, 3, s.coatMid);
            fillRect(px, bx + 9, armY - 2, 3, 3, s.skinHi);
            return;
        }
        int swing = (pose == Pose.WALK) ? ((step == 1) ? -2 : (step == 3 ? 2 : 0)) : 0;
        fillRect(px, bx + 4 + swing / 2, armY, 3, 5, s.coatSh);
        fillRect(px, bx + 5 + swing / 2, armY + 4, 3, 2, s.skinSh);
    }

    private static void drawTorso(int[][] px, CharSpec s, int bx, int bodyTop, int legTop, boolean side, boolean back) {
        int h = Math.max(9, legTop - bodyTop + 1);
        int w = side ? 12 : 14;
        int lx = bx - w / 2;

        // Crisp inner tunic
        fillRect(px, lx + 2, bodyTop, w - 4, h, s.topMid);
        fillRect(px, lx + 3, bodyTop, w - 6, 3, s.topHi);
        fillRect(px, lx + 2, bodyTop + h - 3, w - 4, 3, s.topSh);

        // Layered coat / cloak / vest lapels
        if (back) {
            fillRect(px, lx, bodyTop, w, h, s.coatMid);
            fillRect(px, lx + 1, bodyTop, w - 2, 3, s.coatHi);
            fillRect(px, lx, bodyTop + h - 3, w, 3, s.coatSh);
        } else if (side) {
            // 3/4 view coat panels: wider back panel + narrower front lapel showing crisp pale tunic!
            fillRect(px, lx, bodyTop, 6, h, s.coatMid);
            fillRect(px, lx + 1, bodyTop, 4, 3, s.coatHi);
            fillRect(px, lx, bodyTop + h - 3, 5, 3, s.coatSh);
            fillRect(px, lx + w - 3, bodyTop, 3, h, s.coatMid);
            fillRect(px, lx + w - 3, bodyTop, 2, 3, s.coatHi);
            set(px, lx + 5, bodyTop + 2, s.accentCol);
            set(px, lx + 5, bodyTop + 5, s.accentCol);
        } else {
            fillRect(px, lx, bodyTop, 4, h, s.coatMid);
            fillRect(px, lx + w - 4, bodyTop, 4, h, s.coatMid);
            fillRect(px, lx, bodyTop, 3, 3, s.coatHi);
            fillRect(px, lx + w - 3, bodyTop, 3, 3, s.coatHi);
            fillRect(px, lx, bodyTop + h - 3, 4, 3, s.coatSh);
            fillRect(px, lx + w - 4, bodyTop + h - 3, 4, 3, s.coatSh);
            // Cloak mantle & brass clasp across collar
            fillRect(px, lx + 1, bodyTop, w - 2, 2, s.coatHi);
            set(px, bx - 1, bodyTop + 2, s.accentCol);
            set(px, bx, bodyTop + 2, s.accentCol);
        }

        // Leather belt & brass buckle
        int beltY = bodyTop + h - 3;
        fillRect(px, lx + 1, beltY, w - 2, 2, 0xFF342620);
        set(px, side ? bx + 2 : bx, beltY, s.accentCol);

        if (s.apron && !back) {
            fillRect(px, lx + 3, bodyTop + 3, w - 6, h - 2, 0xFFF0E7D5);
            fillRect(px, lx + 3, bodyTop + h - 1, w - 6, 2, 0xFFCEC2AC);
        }

        if (s.pauldron) {
            int px0 = side ? lx - 1 : lx - 1;
            fillRect(px, px0, bodyTop, 5, 4, 0xFFA2AFBD);
            fillRect(px, px0, bodyTop, 4, 2, 0xFFD0DAE4);
            fillRect(px, px0, bodyTop + 3, 5, 1, 0xFF606B78);
        }

        if (s.scarf) {
            fillRect(px, lx + 1, bodyTop - 1, w - 2, 3, s.accentCol);
            fillRect(px, lx + 2, bodyTop - 1, w - 4, 1, brighten(s.accentCol));
            if (!back) fillRect(px, side ? bx + 1 : bx + 2, bodyTop + 1, 2, 4, darken(s.accentCol));
        }
    }

    private static void drawFrontArmsAndGear(int[][] px, CharSpec s, int bx, int bodyTop, int soleY,
                                             boolean side, boolean back, Pose pose, int f, int step) {
        int armY = bodyTop + 2;
        int swing = (pose == Pose.WALK) ? ((step == 1) ? 2 : (step == 3 ? -2 : 0)) : 0;

        if (pose == Pose.CAST) {
            fillRect(px, bx + 1, armY, 6, 3, s.coatHi);
            fillRect(px, bx + 6, armY - 1, 3, 3, s.skinHi);
            if (f >= 2 && f <= 4) {
                set(px, bx + 10, armY - 2, 0xFFF5D882);
                set(px, bx + 11, armY - 3, 0xFFFFF6D6);
                set(px, bx + 10, armY - 4, 0xFFF5D882);
            }
            return;
        }
        if (pose == Pose.GUARD) {
            fillRect(px, bx + 1, armY - 1, 6, 5, s.coatHi);
            fillRect(px, bx + 5, armY - 2, 3, 4, s.skinHi);
            fillRect(px, bx + 3, armY + 1, 3, 3, 0xFF4F3B2E);
            return;
        }

        if (side) {
            // Near shoulder & arm in 3/4 view cleanly separated by ink over torso!
            int ax = bx - 5 + swing / 2;
            int ay = armY + (pose == Pose.CALMED ? 1 : 0);
            fillRect(px, ax, ay, 4, 5, s.coatMid);
            fillRect(px, ax + 1, ay, 2, 2, s.coatHi);
            fillRect(px, ax + 1, ay + 5, 3, 2, s.skinMid);
            if (s.weapon == WeaponType.SATCHEL) {
                fillRect(px, bx - 6, bodyTop + 5, 6, 5, 0xFF7D5236);
                fillRect(px, bx - 5, bodyTop + 6, 4, 3, 0xFFA2704D);
                set(px, bx - 4, bodyTop + 5, s.accentCol);
            }
        } else {
            // Front / Back view arms
            fillRect(px, bx - 9, armY + swing / 2, 3, 5, s.coatMid);
            fillRect(px, bx - 9, armY + 5 + swing / 2, 3, 2, s.skinMid);
            fillRect(px, bx + 7, armY - swing / 2, 3, 5, s.coatMid);
            fillRect(px, bx + 7, armY + 5 - swing / 2, 3, 2, s.skinMid);
            if (!back && s.weapon == WeaponType.LANTERN) {
                int lx = bx + 9, ly = armY + 4;
                fillRect(px, lx - 1, ly, 4, 1, 0xFF6B5032);
                fillRect(px, lx - 2, ly + 1, 6, 6, 0xFF9C763E);
                fillRect(px, lx - 1, ly + 2, 4, 4, 0xFFFFDF7C);
                fillRect(px, lx, ly + 3, 2, 2, 0xFFFFF8D8);
                fillRect(px, lx - 2, ly + 7, 6, 1, 0xFF5A4228);
            } else if (!back && s.weapon == WeaponType.SATCHEL) {
                fillRect(px, bx + 6, bodyTop + 5, 5, 5, 0xFF7D5236);
                fillRect(px, bx + 7, bodyTop + 6, 3, 3, 0xFFA2704D);
                set(px, bx + 8, bodyTop + 5, s.accentCol);
            }
        }
    }

    /** Chunky rounded 17x14 chibi head silhouette with cute 1px ears (exact Ref Image 1–3 proportions!). */
    private static void drawHeadShape(int[][] px, CharSpec s, int bx, int headTop, boolean side, boolean back) {
        int hw = side ? 16 : 17;
        int lx = bx - hw / 2;
        for (int dy = 1; dy <= 13; dy++) {
            int inset = (dy == 1 || dy == 13) ? 3 : ((dy == 2 || dy == 12) ? 1 : 0);
            int rowCol = (dy >= 11) ? s.skinSh : ((dy <= 4) ? s.skinHi : s.skinMid);
            fillRect(px, lx + inset, headTop + dy, hw - inset * 2, 1, rowCol);
        }
        // Soft sunlit forehead & cheek glow
        fillRect(px, lx + 3, headTop + 3, hw - 6, 4, s.skinHi);
        if (!side) {
            fillRect(px, lx - 1, headTop + 7, 2, 3, s.skinMid);
            fillRect(px, lx + hw - 1, headTop + 7, 2, 3, s.skinMid);
        } else {
            fillRect(px, lx - 1, headTop + 7, 2, 3, s.skinMid);
            set(px, lx, headTop + 8, s.skinSh);
        }
    }

    /** Expressive Ref Image 1–3 face craft: BOTH eyes in 3/4 view, bold character brows, blush, beard/stubble! */
    private static void drawFaceFeatures(int[][] px, CharSpec s, int bx, int headTop, boolean side, Pose pose, int f) {
        int ey = headTop + 8;
        // True 3/4 eye coordinates: near eye at bx-1..bx, far eye at bx+4..bx+5 (BOTH eyes clearly readable!)
        int exL = side ? bx - 1 : bx - 5;
        int exR = side ? bx + 4 : bx + 3;
        boolean blink = (pose == Pose.IDLE && f == 3) || pose == Pose.HIT || pose == Pose.DEATH;
        boolean softened = (pose == Pose.CALMED);

        // Warm rosy/wind-bitten cheek blush below outer eyes
        fillRect(px, exL - 1, ey + 2, 2, 1, s.blush);
        fillRect(px, exR + 1, ey + 2, 2, 1, s.blush);

        // Soren's sleepless dark under-eye rings
        if (s.underEyeDark) {
            fillRect(px, exL, ey + 2, 2, 1, 0xFF8C7E8E);
            fillRect(px, exR, ey + 2, 2, 1, 0xFF8C7E8E);
        }

        // Expressive Eyes (2x2 crisp + catchlight or curved smiling ^ ^ like Ref Image 1!)
        if (blink || s.eyes == EyeStyle.WARM_SMILE) {
            fillRect(px, exL, ey + 1, 2, 1, INK);
            fillRect(px, exR, ey + 1, 2, 1, INK);
            if (s.eyes == EyeStyle.WARM_SMILE && !blink) {
                set(px, exL - 1, ey + 2, INK);
                set(px, exL + 2, ey + 2, INK);
                set(px, exR - 1, ey + 2, INK);
                set(px, exR + 2, ey + 2, INK);
            }
        } else {
            drawExpressiveEye(px, exL, ey, s.eyes, softened);
            drawExpressiveEye(px, exR, ey, s.eyes, softened);
        }

        // Sculpted Eyebrows (clean 1px skin separation below bangs — visibly relax in IDLE_CALMED!)
        int bc = s.hairSh;
        if (s.eyes == EyeStyle.FIERCE_NARROW || s.eyes == EyeStyle.SLEEPLESS_SHARP || s.eyes == EyeStyle.STERN_SQUINT) {
            if (softened) {
                fillRect(px, exL, ey - 2, 2, 1, bc);
                fillRect(px, exR, ey - 2, 2, 1, bc);
            } else {
                set(px, exL - 1, ey - 2, bc); set(px, exL, ey - 2, bc); set(px, exL + 1, ey - 1, bc);
                set(px, exR, ey - 1, bc); set(px, exR + 1, ey - 2, bc); set(px, exR + 2, ey - 2, bc);
            }
        } else if (s.eyes == EyeStyle.WORRIED_WIDE) {
            set(px, exL - 1, ey - 1, bc); set(px, exL, ey - 2, bc); set(px, exL + 1, ey - 2, bc);
            set(px, exR, ey - 2, bc); set(px, exR + 1, ey - 2, bc); set(px, exR + 2, ey - 1, bc);
        } else {
            fillRect(px, exL, ey - 2, 2, 1, bc);
            fillRect(px, exR, ey - 2, 2, 1, bc);
        }

        // Mouth + Weathered Jaw Stubble / Full Grizzled Uncle Beard (Capt. Dain!)
        int my = headTop + 11;
        int mx = side ? bx + 2 : bx - 1;
        if (s.fullBeard) {
            int blx = side ? bx - 3 : bx - 6;
            int bw = side ? 10 : 12;
            fillRect(px, blx, my - 1, bw, 4, s.hairMid);
            fillRect(px, blx + 1, my - 1, bw - 2, 2, s.hairHi);
            fillRect(px, blx + 1, my + 2, bw - 2, 1, s.hairSh);
            fillRect(px, mx, my, 2, 1, 0xFF6B4236);
        } else {
            if (s.stubble) {
                int sb = 0xFF9C7864;
                set(px, mx - 3, my, sb); set(px, mx - 1, my + 1, sb);
                set(px, mx + 2, my + 1, sb); set(px, mx + 4, my, sb);
            }
            if (s.eyes == EyeStyle.WARM_SMILE) {
                fillRect(px, mx, my, 2, 1, 0xFF9A4E44);
                set(px, mx, my + 1, 0xFFC86C62);
            } else if (pose == Pose.HIT) {
                fillRect(px, mx, my, 2, 1, 0xFF823D36);
            } else {
                fillRect(px, mx, my, 2, 1, 0xFF9E6A58);
            }
        }
    }

    private static void drawExpressiveEye(int[][] px, int x, int y, EyeStyle style, boolean softened) {
        if (style == EyeStyle.STERN_SQUINT && !softened) {
            fillRect(px, x, y + 1, 2, 1, INK);
            fillRect(px, x, y, 2, 1, 0xFF8E6D5E);
        } else {
            fillRect(px, x, y, 2, 2, INK);
            set(px, x, y, style == EyeStyle.SLEEPLESS_SHARP ? 0xFFC8DAEA : 0xFFEAE2D6);
        }
    }

    /** Sculpted high-volume hair & winter headgear matching Ref Image 1–3 silhouette richness! */
    private static void drawHairVolume(int[][] px, CharSpec s, int bx, int headTop, boolean side, boolean back) {
        int hw = side ? 16 : 17;
        int lx = bx - hw / 2;
        if (back) {
            fillOval(px, lx - 2, headTop - 3, hw + 4, 15, s.hairMid);
            fillRect(px, lx + 1, headTop - 1, hw - 2, 3, s.hairHi);
            fillRect(px, lx, headTop + 9, hw, 4, s.hairSh);
            if (s.hair == HairStyle.VOSS_CAP || s.hair == HairStyle.WORKER_CAP) {
                fillOval(px, lx - 2, headTop - 4, hw + 4, 9, s.coatMid);
                fillRect(px, lx - 1, headTop + 3, hw + 2, 2, s.coatSh);
            } else if (s.hair == HairStyle.MARTA_KERCHIEF) {
                fillOval(px, lx - 2, headTop - 3, hw + 4, 11, s.coatMid);
                fillRect(px, lx + 1, headTop - 1, hw - 2, 2, s.coatHi);
            }
            return;
        }

        switch (s.hair) {
            case BRAM_SWEPT -> {
                // Lush windswept chestnut hair with sticking-out crown tufts & asymmetric parted bangs
                fillOval(px, lx - 2, headTop - 3, hw + 4, 9, s.hairMid);
                fillRect(px, lx + 1, headTop - 1, hw - 3, 2, s.hairHi);
                set(px, bx - 3, headTop - 4, s.hairMid); // windswept crown cowlick!
                set(px, bx - 2, headTop - 4, s.hairHi);
                // Parted bangs over brow
                fillRect(px, lx, headTop + 3, 5, 4, s.hairMid);
                fillRect(px, lx + 5, headTop + 3, 4, 3, s.hairMid);
                fillRect(px, lx + 10, headTop + 3, hw - 10, 4, s.hairSh);
                set(px, lx + 4, headTop + 6, s.hairSh);
                set(px, lx + 8, headTop + 5, s.hairSh);
                // Sideburns & temple locks
                fillRect(px, lx - 2, headTop + 3, 3, 7, s.hairSh);
                if (!side) fillRect(px, lx + hw - 1, headTop + 3, 3, 7, s.hairSh);
                else fillRect(px, lx - 3, headTop + 2, 4, 8, s.hairSh);
            }
            case HANA_BUN -> {
                fillOval(px, lx - 2, headTop - 3, hw + 4, 9, s.hairMid);
                fillRect(px, lx + 2, headTop - 1, hw - 4, 2, s.hairHi);
                fillRect(px, lx, headTop + 3, 6, 3, s.hairMid);
                fillRect(px, lx + 8, headTop + 3, hw - 8, 3, s.hairMid);
                fillRect(px, lx - 2, headTop + 3, 3, 9, s.hairSh);
                if (!side) fillRect(px, lx + hw - 1, headTop + 3, 3, 9, s.hairSh);
                else fillRect(px, lx - 3, headTop + 2, 4, 9, s.hairSh);
            }
            case SOREN_MESSY -> {
                // Jagged silver-ash bangs hanging low over his intense eyes
                fillOval(px, lx - 2, headTop - 3, hw + 4, 9, s.hairMid);
                fillRect(px, lx + 1, headTop - 1, hw - 2, 2, s.hairHi);
                fillRect(px, lx, headTop + 3, 4, 5, s.hairSh);
                fillRect(px, lx + 4, headTop + 3, 3, 4, s.hairMid);
                fillRect(px, lx + 7, headTop + 3, 4, 5, s.hairMid);
                fillRect(px, lx + 11, headTop + 3, hw - 11, 4, s.hairSh);
                fillRect(px, lx - 2, headTop + 3, 3, 9, s.hairSh);
                if (!side) fillRect(px, lx + hw - 1, headTop + 3, 3, 9, s.hairSh);
            }
            case VOSS_CAP, WORKER_CAP -> {
                int capHi  = (s.hair == HairStyle.VOSS_CAP) ? s.coatHi : 0xFF947B5B;
                int capMid = (s.hair == HairStyle.VOSS_CAP) ? s.coatMid : 0xFF725C44;
                int capSh  = (s.hair == HairStyle.VOSS_CAP) ? s.coatSh : 0xFF4E3E2E;
                fillOval(px, lx - 2, headTop - 4, hw + 4, 9, capMid);
                fillRect(px, lx + 2, headTop - 2, hw - 4, 2, capHi);
                fillRect(px, lx - 2, headTop + 2, hw + 4, 3, capSh);
                fillRect(px, lx - 1, headTop + 3, hw + 2, 1, capHi);
                fillRect(px, lx - 2, headTop + 5, 3, 5, s.hairMid);
                if (!side) fillRect(px, lx + hw - 1, headTop + 5, 3, 5, s.hairMid);
            }
            case MARTA_KERCHIEF -> {
                fillOval(px, lx - 2, headTop - 3, hw + 4, 9, s.coatMid);
                fillRect(px, lx + 2, headTop - 1, hw - 4, 2, s.coatHi);
                fillRect(px, lx, headTop + 3, 5, 3, s.hairMid);
                fillRect(px, lx + hw - 5, headTop + 3, 5, 3, s.hairMid);
                fillRect(px, lx - 2, headTop + 3, 3, 9, s.coatSh);
                if (!side) fillRect(px, lx + hw - 1, headTop + 3, 3, 9, s.coatSh);
            }
            case DAIN_BUZZ -> {
                // Iconic Ref Image 1 Grizzled Uncle salt-and-pepper crew cut!
                fillOval(px, lx, headTop - 2, hw, 6, s.hairMid);
                fillRect(px, lx + 2, headTop - 1, hw - 4, 2, s.hairHi);
                fillRect(px, lx + 1, headTop + 3, hw - 2, 1, s.hairSh);
                fillRect(px, lx - 1, headTop + 2, 2, 6, s.hairSh);
                if (!side) fillRect(px, lx + hw - 1, headTop + 2, 2, 6, s.hairSh);
            }
            case CURLY_WARM -> {
                // Bouncy voluminous curly hair (Ref Image 1 shopkeeper/grandma charm!)
                fillOval(px, lx - 3, headTop - 4, hw + 6, 10, s.hairMid);
                fillOval(px, lx - 3, headTop + 1, 6, 7, s.hairMid);
                fillOval(px, lx + hw - 3, headTop + 1, 6, 7, s.hairMid);
                fillRect(px, lx + 1, headTop - 2, 4, 2, s.hairHi);
                fillRect(px, lx + 8, headTop - 2, 5, 2, s.hairHi);
                set(px, lx + 6, headTop + 2, s.hairSh);
                set(px, lx + 11, headTop + 2, s.hairSh);
            }
            case TRADER_MOP -> {
                fillOval(px, lx - 2, headTop - 3, hw + 4, 9, s.hairMid);
                fillRect(px, lx + 2, headTop - 1, hw - 4, 2, s.hairHi);
                fillRect(px, lx, headTop + 3, hw, 2, s.hairSh);
                fillRect(px, lx - 2, headTop + 3, 3, 6, s.hairSh);
            }
        }
    }

    private static void drawAttackBladeAndArc(int[][] px, CharSpec s, int bx, int bodyTop, Pose pose, int f) {
        int hx = bx + 8;
        int hy = bodyTop + 3;
        fillRect(px, hx - 1, hy - 2, 2, 5, 0xFF7B583A);
        fillRect(px, hx + 1, hy - 1, 12, 2, 0xFFE6EEF6);
        fillRect(px, hx + 1, hy + 1, 11, 1, 0xFF8C9EB0);
        if (f == 2 || f == 3) {
            if (pose == Pose.PIERCE) {
                fillRect(px, hx + 11, hy - 1, 8, 2, 0xFFFFF8E6);
            } else {
                for (int i = -5; i <= 5; i++) {
                    int ax = hx + 12 - Math.abs(i) / 2;
                    set(px, ax, hy + i, 0xFFFFF8E6);
                    set(px, ax - 1, hy + i, 0xFFB8D0E6);
                }
            }
        }
    }

    // --- Tiny Raster Primitives ---

    private static void set(int[][] px, int x, int y, int col) {
        if (x >= 1 && x < W - 1 && y >= 1 && y < H - 1) px[x][y] = col;
    }

    private static void fillRect(int[][] px, int x, int y, int w, int h, int col) {
        for (int yy = y; yy < y + h; yy++) {
            for (int xx = x; xx < x + w; xx++) set(px, xx, yy, col);
        }
    }

    private static void fillOval(int[][] px, int x, int y, int w, int h, int col) {
        float rx = w / 2.0f, ry = h / 2.0f;
        float cx = x + rx - 0.5f, cy = y + ry - 0.5f;
        for (int yy = y; yy < y + h; yy++) {
            for (int xx = x; xx < x + w; xx++) {
                float dx = (xx - cx) / Math.max(0.5f, rx);
                float dy = (yy - cy) / Math.max(0.5f, ry);
                if (dx * dx + dy * dy <= 1.0f) set(px, xx, yy, col);
            }
        }
    }

    private static int darken(int argb) {
        int r = Math.max(0, Math.round(((argb >>> 16) & 0xFF) * 0.72f));
        int g = Math.max(0, Math.round(((argb >>> 8) & 0xFF) * 0.72f));
        int b = Math.max(0, Math.round((argb & 0xFF) * 0.78f));
        return (0xFF << 24) | (r << 16) | (g << 8) | b;
    }

    private static int brighten(int argb) {
        int r = Math.min(255, Math.round(((argb >>> 16) & 0xFF) * 1.18f + 12));
        int g = Math.min(255, Math.round(((argb >>> 8) & 0xFF) * 1.16f + 10));
        int b = Math.min(255, Math.round((argb & 0xFF) * 1.12f + 8));
        return (0xFF << 24) | (r << 16) | (g << 8) | b;
    }
}
