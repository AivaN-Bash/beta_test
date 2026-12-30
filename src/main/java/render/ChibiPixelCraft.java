package render;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * High-craft 96x96 Japanese Chibi Pixel-Art Animator & Enamel Sticker-Rim Engine.
 * Takes crisp hand-refined 96x96 sprites (foot-locked at FOOT_Y = 84) from resources/sprites/chibi/
 * and synthesizes zero-blur, pixel-exact breathing idles, 4-beat walk cycles, combat strikes,
 * hit recoils, defeat drops, and 1px outer sticker rims — all cached once at boot!
 */
public final class ChibiPixelCraft {
    public static final int W = 96;
    public static final int H = 96;
    public static final int FOOT_Y = 86;
    public static final int INK = 0xFF1D1722;

    private ChibiPixelCraft() {}

    /** Boot/lazy-cached 1px outer "enamel sticker" rim around a dark-inked pixel sprite. */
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

    /** Reinforces exterior alpha boundary of existing Pixel Crawler wild monster sheets with matching #1D1722 ink. */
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

    /** Maps a 4-frame drawn idle strip (where frame 3 is blink) into a natural 6-beat breath + blink loop. */
    public static BufferedImage[] smoothIdleCycle(BufferedImage[] f4) {
        if (f4 == null || f4.length == 0) return new BufferedImage[]{ fallback() };
        if (f4.length < 4) return expandBlinkCycle(f4);
        return new BufferedImage[]{ f4[0], f4[1], f4[2], f4[1], f4[0], f4[3] };
    }

    /** Maps a 2-frame drawn NPC/Calmed strip (0=open, 1=smile/blink) into a natural 6-beat loop (blinks every ~2s). */
    public static BufferedImage[] expandBlinkCycle(BufferedImage[] f2) {
        if (f2 == null || f2.length == 0) return new BufferedImage[]{ fallback() };
        if (f2.length == 1) return animateIdle(f2[0]);
        BufferedImage breath = animateIdle(f2[0])[1];
        return new BufferedImage[]{ f2[0], breath, f2[0], f2[0], f2[1], f2[1] };
    }

    /** Maps a 4-frame drawn attack strip (0=windup, 1=peak, 2=follow-through, 3=recover) into a punchy 6-frame arc. */
    public static BufferedImage[] punchyAttackCycle(BufferedImage[] f4) {
        if (f4 == null || f4.length == 0) return new BufferedImage[]{ fallback() };
        if (f4.length < 4) return f4;
        return new BufferedImage[]{ f4[0], f4[0], f4[1], f4[1], f4[2], f4[3] };
    }

    /** 4-frame subtle breathing idle: boots 100% locked to footY, torso+head exhale +1px on beats 1..2. */
    public static BufferedImage[] animateIdle(BufferedImage base) {
        if (base == null) return new BufferedImage[]{ fallback() };
        int[] b = SpriteAtlas.measureOpaqueBounds(base);
        int footY = b[3];
        int legCut = footY - Math.max(8, Math.round((footY - b[1]) * 0.22f));
        BufferedImage exhale = shiftUpper(base, legCut, footY, 0, 1);
        return new BufferedImage[]{ base, exhale, exhale, base };
    }

    /** 4-frame crisp JRPG pixel walk cycle: alternating boot stride + lively -1px head bounce. */
    public static BufferedImage[] animateWalk(BufferedImage base) {
        if (base == null) return new BufferedImage[]{ fallback() };
        int[] b = SpriteAtlas.measureOpaqueBounds(base);
        int footY = b[3];
        int midX = (b[0] + b[2]) / 2;
        int legCut = footY - Math.max(10, Math.round((footY - b[1]) * 0.25f));
        BufferedImage stepL = buildWalkFrame(base, legCut, footY, midX, -2, -1, +2, 0, -1);
        BufferedImage stepR = buildWalkFrame(base, legCut, footY, midX, +2, 0, -2, -1, -1);
        return new BufferedImage[]{ base, stepL, base, stepR };
    }

    /** 6-frame combat attack sequence blending idle windup -> crisp dynamic strike pose -> follow-through. */
    public static BufferedImage[] animateAttack(BufferedImage idleBase, BufferedImage actionBase, int variant) {
        BufferedImage idle = (idleBase != null) ? idleBase : fallback();
        BufferedImage act  = (actionBase != null) ? actionBase : idle;
        int[] b = SpriteAtlas.measureOpaqueBounds(idle);
        int footY = b[3];
        int legCut = footY - Math.max(10, Math.round((footY - b[1]) * 0.24f));
        BufferedImage windup = shiftUpper(idle, legCut, footY, -3, 1);
        BufferedImage strike1 = shiftWholeX(act, variant == 1 ? 4 : 2);
        BufferedImage strike2 = shiftWholeX(act, variant == 1 ? 6 : 4);
        BufferedImage recover = shiftUpper(idle, legCut, footY, 2, 0);
        return new BufferedImage[]{ windup, strike1, strike2, strike2, act, recover };
    }

    /** 4-frame guarded brace idle (slight breathing crouch while holding forearms locked). */
    public static BufferedImage[] animateGuard(BufferedImage guardBase) {
        return animateIdle(guardBase);
    }

    /** 4-frame flinch hit recoil keeping feet rooted on the ground. */
    public static BufferedImage[] animateHit(BufferedImage base) {
        if (base == null) return new BufferedImage[]{ fallback() };
        int[] b = SpriteAtlas.measureOpaqueBounds(base);
        int footY = b[3];
        int legCut = footY - Math.max(10, Math.round((footY - b[1]) * 0.24f));
        BufferedImage h0 = shiftUpper(base, legCut, footY, -4, -1);
        BufferedImage h1 = shiftUpper(base, legCut, footY, -3, 1);
        BufferedImage h2 = shiftUpper(base, legCut, footY, -1, 0);
        return new BufferedImage[]{ h0, h1, h2, base };
    }

    /** 4-frame kneel/drop defeat animation pinned strictly to footY. */
    public static BufferedImage[] animateDeath(BufferedImage base) {
        if (base == null) return new BufferedImage[]{ fallback() };
        int[] b = SpriteAtlas.measureOpaqueBounds(base);
        int footY = b[3];
        int legCut = footY - Math.max(8, Math.round((footY - b[1]) * 0.20f));
        BufferedImage d0 = shiftUpper(base, legCut, footY, -2, 3);
        BufferedImage d1 = shiftUpper(base, legCut, footY, -3, 6);
        BufferedImage d2 = shiftUpper(base, legCut, footY, -4, 9);
        BufferedImage d3 = shiftUpper(base, legCut, footY, -4, 11);
        return new BufferedImage[]{ d0, d1, d2, d3 };
    }

    private static BufferedImage shiftUpper(BufferedImage src, int legCut, int footY, int dx, int dy) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        // 1. Copy rooted lower boots/legs unchanged (0px foot jitter!)
        for (int y = legCut; y <= footY && y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) > 16) dst.setRGB(x, y, argb);
            }
        }
        // 2. Shift torso + head cleanly with pixel-exact integer offset
        for (int y = 0; y < legCut; y++) {
            int ny = y + dy;
            if (ny < 0 || ny > footY || ny >= h) continue;
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) > 16) {
                    int nx = x + dx;
                    if (nx >= 0 && nx < w) dst.setRGB(nx, ny, argb);
                }
            }
        }
        // Fill 1px seam gap if torso moved upward
        if (dy < 0 && legCut < h) {
            for (int x = 0; x < w; x++) {
                if (alphaAt(dst, x, legCut - 1) < 16 && alphaAt(src, x, legCut) > 16) {
                    dst.setRGB(x, legCut - 1, src.getRGB(x, legCut));
                }
            }
        }
        return dst;
    }

    private static BufferedImage buildWalkFrame(BufferedImage src, int legCut, int footY, int midX,
                                                int lDx, int lDy, int rDx, int rDy, int bodyDy) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        // 1. Left & right boots stride cleanly
        for (int y = legCut; y <= footY && y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) <= 16) continue;
                int dx = (x < midX) ? lDx : rDx;
                int dy = (x < midX) ? lDy : rDy;
                int nx = x + dx, ny = Math.min(footY, y + dy);
                if (nx >= 0 && nx < w && ny >= 0 && ny < h) dst.setRGB(nx, ny, argb);
            }
        }
        // 2. Upper body + head bouncy step
        for (int y = 0; y < legCut + 2 && y < h; y++) {
            int ny = y + bodyDy;
            if (ny < 0 || ny >= h) continue;
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) > 16) dst.setRGB(x, ny, argb);
            }
        }
        return dst;
    }

    private static BufferedImage shiftWholeX(BufferedImage src, int dx) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) > 16) {
                    int nx = x + dx;
                    if (nx >= 0 && nx < w) dst.setRGB(nx, y, argb);
                }
            }
        }
        return dst;
    }

    private static int alphaAt(BufferedImage img, int x, int y) {
        return (img.getRGB(x, y) >>> 24) & 0xFF;
    }

    private static BufferedImage fallback() {
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(235, 226, 210));
        g.fillRect(36, 24, 24, 60);
        g.dispose();
        return img;
    }
}
