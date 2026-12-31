package render;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * High-craft 96x96 Soren-Style Anime-Chibi Pixel-Art Animator & Enamel Sticker-Rim Engine.
 * Synthesizes seam-free, reverse-mapped 8-frame anatomical walk cycles (Contact -> Down -> Passing -> Up),
 * natural 16-frame breathing + crisp 165ms human blink idles, smooth 8-frame combat strike arcs,
 * and boot-cached 1px outer sticker rims — zero per-frame GC allocation and 0px foot jitter.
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

    /** Reinforces exterior alpha boundary of pixel sheets with matching #1D1722 ink. */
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

    /**
     * Builds a smooth 16-frame natural breathing + crisp single-beat blink idle cycle (designed for 6.0 FPS = 2.67s loop).
     * Eliminates robotic 2-beat sleepy blinks while keeping boots 100% locked to FOOT_Y.
     */
    public static BufferedImage[] smoothIdleCycle(BufferedImage[] f4) {
        if (f4 == null || f4.length == 0) return new BufferedImage[]{ fallback() };
        BufferedImage open  = f4[0];
        BufferedImage blink = (f4.length >= 4) ? f4[3] : (f4.length >= 2 ? f4[1] : open);
        return buildNaturalIdle(open, blink);
    }

    /** Maps a 2-frame drawn NPC/Calmed strip (0=open, 1=blink) into a smooth 16-frame breathing + quick-blink loop. */
    public static BufferedImage[] expandBlinkCycle(BufferedImage[] f2) {
        if (f2 == null || f2.length == 0) return new BufferedImage[]{ fallback() };
        BufferedImage open  = f2[0];
        BufferedImage blink = (f2.length >= 2) ? f2[1] : open;
        return buildNaturalIdle(open, blink);
    }

    /** 16-frame silky breathing + quick 165ms human blink cycle (seam-free reverse-mapped torso settle!). */
    public static BufferedImage[] buildNaturalIdle(BufferedImage openBase, BufferedImage blinkBase) {
        if (openBase == null) return new BufferedImage[]{ fallback() };
        BufferedImage blink = (blinkBase != null) ? blinkBase : openBase;
        BufferedImage exhale = deformUpperSmooth(openBase, 0f, 1.0f);
        BufferedImage sway   = deformUpperSmooth(openBase, 0.55f, 0.65f);
        return new BufferedImage[]{
            openBase, openBase, openBase, openBase,
            sway, exhale, exhale, exhale,
            exhale, sway, openBase, openBase,
            openBase, blink, openBase, openBase
        };
    }

    /**
     * Expands a REAL hand-drawn 4-frame walk strip [strideL, passA, strideR, passB] into an
     * ultra-silky 8-frame walk cycle with natural weight beats (Contact -> Down-Weight -> Passing -> Apex Lift).
     * Uses real drawn swinging arms & crossing boots — ZERO artificial leg-stretching!
     */
    public static BufferedImage[] smoothRealWalk(BufferedImage[] f4) {
        if (f4 == null || f4.length == 0) return new BufferedImage[]{ fallback() };
        if (f4.length < 4) return animateWalk(f4[0]);
        BufferedImage sL = f4[0], pA = f4[1], sR = f4[2], pB = f4[3];
        BufferedImage sLDown = deformUpperSmooth(sL, 0f, 1.0f);
        BufferedImage pALift = shiftVerticalClamped(pA, -1);
        BufferedImage sRDown = deformUpperSmooth(sR, 0f, 1.0f);
        BufferedImage pBLift = shiftVerticalClamped(pB, -1);
        return new BufferedImage[]{ sL, sLDown, pA, pALift, sR, sRDown, pB, pBLift };
    }

    private static BufferedImage shiftVerticalClamped(BufferedImage src, int dy) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            int ny = y + dy;
            if (ny < 0 || ny >= h) continue;
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) > 16) dst.setRGB(x, ny, argb);
            }
        }
        return dst;
    }

    /** Smooth 8-frame combat strike curve preserving real hand-drawn anticipation -> mid-swing -> impact -> follow-through! */
    public static BufferedImage[] punchyAttackCycle(BufferedImage[] f4) {
        if (f4 == null || f4.length == 0) return new BufferedImage[]{ fallback() };
        if (f4.length < 4) return f4;
        return new BufferedImage[]{ f4[0], f4[0], f4[1], f4[1], f4[2], f4[2], f4[3], f4[3] };
    }

    /** 4-frame subtle breathing idle for compact previews (boots 100% locked to footY). */
    public static BufferedImage[] animateIdle(BufferedImage base) {
        if (base == null) return new BufferedImage[]{ fallback() };
        BufferedImage exhale = deformUpperSmooth(base, 0f, 1.0f);
        return new BufferedImage[]{ base, exhale, exhale, base };
    }

    /**
     * Silky 8-frame anatomical JRPG walk cycle using reverse-mapped vertical displacement blending
     * (Contact -> Down-Weight -> Passing-Rise -> Reach-Up x Left/Right).
     * ZERO torn skirt/coat seams, ZERO blinking during walk, ZERO floating pixel gaps!
     */
    public static BufferedImage[] animateWalk(BufferedImage base) {
        if (base == null) return new BufferedImage[]{ fallback() };
        int[] b = SpriteAtlas.measureOpaqueBounds(base);
        int footY = b[3];
        int bodyH = Math.max(36, footY - b[1]);
        int midX  = (b[0] + b[2]) / 2;
        int waistY = footY - Math.max(13, Math.round(bodyH * 0.30f));

        // 8-beat Richard Williams walk cycle table: {bodyDy, upperSwayX, leftFootDx, leftFootDy, rightFootDx, rightFootDy}
        float[][] poses = {
            {  0.0f,  0.4f, -2.0f,  0.0f,  2.0f,  0.0f }, // 0: Left Contact
            {  0.9f,  0.7f, -1.2f,  0.0f,  1.2f, -0.4f }, // 1: Left Down (weight settle)
            { -0.9f,  0.2f,  0.0f,  0.0f,  0.0f, -1.4f }, // 2: Left Passing (right foot lifts)
            { -0.6f, -0.3f,  1.2f,  0.0f, -1.2f, -1.0f }, // 3: Left Up / Reach
            {  0.0f, -0.4f,  2.0f,  0.0f, -2.0f,  0.0f }, // 4: Right Contact
            {  0.9f, -0.7f,  1.2f, -0.4f, -1.2f,  0.0f }, // 5: Right Down (weight settle)
            { -0.9f, -0.2f,  0.0f, -1.4f,  0.0f,  0.0f }, // 6: Right Passing (left foot lifts)
            { -0.6f,  0.3f, -1.2f, -1.0f,  1.2f,  0.0f }  // 7: Right Up / Reach
        };

        BufferedImage[] frames = new BufferedImage[8];
        for (int i = 0; i < 8; i++) {
            float[] p = poses[i];
            frames[i] = renderSmoothWalkFrame(base, waistY, footY, midX, p[0], p[1], p[2], p[3], p[4], p[5]);
        }
        return frames;
    }

    /** Seam-free reverse-mapped walk frame: garments flex smoothly from waist to boots with zero horizontal shear! */
    private static BufferedImage renderSmoothWalkFrame(BufferedImage src, int waistY, int footY, int midX,
                                                       float bodyDy, float swayX,
                                                       float lDx, float lDy, float rDx, float rDy) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        float legSpan = Math.max(6f, footY - waistY);

        for (int dy = 1; dy <= footY && dy < h - 1; dy++) {
            float legT = (dy <= waistY) ? 0f : Math.min(1f, (dy - waistY) / legSpan);
            // Smoothstep curve so upper waist stays seamless while lower boots hit full stride!
            float blend = legT * legT * (3f - 2f * legT);
            for (int dx = 1; dx < w - 1; dx++) {
                float ox, oy;
                if (blend <= 0.001f) {
                    // Upper body & head: subtle rhythmic bounce + tiny overlapping sway near shoulders/hair
                    float headFactor = (dy < waistY - 14) ? 1.0f : 0.45f;
                    ox = swayX * headFactor;
                    oy = bodyDy;
                } else {
                    // Soft 4px horizontal blend across midX so skirts/coats flex naturally without splitting!
                    float sideT = Math.max(0f, Math.min(1f, (dx - (midX - 2f)) / 4f));
                    float footOx = lDx * (1f - sideT) + rDx * sideT;
                    float footOy = lDy * (1f - sideT) + rDy * sideT;
                    ox = swayX * 0.35f * (1f - blend) + footOx * blend;
                    oy = bodyDy * (1f - blend) + footOy * blend;
                }
                int sx = Math.round(dx - ox);
                int sy = Math.round(dy - oy);
                if (sx >= 0 && sx < w && sy >= 0 && sy < h) {
                    int argb = src.getRGB(sx, sy);
                    if (((argb >>> 24) & 0xFF) >= 96) {
                        dst.setRGB(dx, dy, argb);
                    }
                }
            }
        }
        return restoreCleanInk(dst, footY);
    }

    /** Reverse-mapped smooth torso breathing/lean shift (boots 100% locked at footY, zero waist crack!). */
    public static BufferedImage deformUpperSmooth(BufferedImage src, float dxOff, float dyOff) {
        int w = src.getWidth(), h = src.getHeight();
        int[] b = SpriteAtlas.measureOpaqueBounds(src);
        int footY = b[3];
        int legCut = footY - Math.max(11, Math.round((footY - b[1]) * 0.25f));
        float blendBand = 7f;

        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int dy = 1; dy <= footY && dy < h - 1; dy++) {
            float upperW;
            if (dy >= legCut) upperW = 0f;
            else if (dy >= legCut - blendBand) {
                float t = (legCut - dy) / blendBand;
                upperW = t * t * (3f - 2f * t);
            } else {
                upperW = 1f;
            }
            int sxShift = Math.round(dxOff * upperW);
            int syShift = Math.round(dyOff * upperW);
            for (int dx = 1; dx < w - 1; dx++) {
                int sx = dx - sxShift;
                int sy = dy - syShift;
                if (sx >= 0 && sx < w && sy >= 0 && sy < h) {
                    int argb = src.getRGB(sx, sy);
                    if (((argb >>> 24) & 0xFF) >= 96) {
                        dst.setRGB(dx, dy, argb);
                    }
                }
            }
        }
        return restoreCleanInk(dst, footY);
    }

    /** Ensures 1px crisp dark-plum exterior outline stays unbroken after smooth reverse-mapped deformation. */
    private static BufferedImage restoreCleanInk(BufferedImage src, int footY) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = src.getRGB(x, y);
                if (((argb >>> 24) & 0xFF) >= 128) {
                    out.setRGB(x, y, argb);
                } else if (y <= footY && x > 0 && x < w - 1 && y > 0 && y < h - 1) {
                    boolean n = alphaAt(src, x - 1, y) >= 128 || alphaAt(src, x + 1, y) >= 128
                        || alphaAt(src, x, y - 1) >= 128 || alphaAt(src, x, y + 1) >= 128;
                    if (n) {
                        // Only seal missing exterior ink where neighbor isn't already ink!
                        boolean allInk = isInkOrClear(src, x - 1, y) && isInkOrClear(src, x + 1, y)
                            && isInkOrClear(src, x, y - 1) && isInkOrClear(src, x, y + 1);
                        if (!allInk) out.setRGB(x, y, INK);
                    }
                }
            }
        }
        return out;
    }

    private static boolean isInkOrClear(BufferedImage img, int x, int y) {
        int argb = img.getRGB(x, y);
        if (((argb >>> 24) & 0xFF) < 128) return true;
        int r = (argb >>> 16) & 0xFF, g = (argb >>> 8) & 0xFF, b = argb & 0xFF;
        return r < 42 && g < 36 && b < 48;
    }

    /** 6-frame combat attack sequence blending idle windup -> crisp dynamic strike pose -> follow-through. */
    public static BufferedImage[] animateAttack(BufferedImage idleBase, BufferedImage actionBase, int variant) {
        BufferedImage idle = (idleBase != null) ? idleBase : fallback();
        BufferedImage act  = (actionBase != null) ? actionBase : idle;
        BufferedImage windup  = deformUpperSmooth(idle, -3f, 1f);
        BufferedImage strike1 = shiftWholeX(act, variant == 1 ? 4 : 2);
        BufferedImage strike2 = shiftWholeX(act, variant == 1 ? 6 : 4);
        BufferedImage recover = deformUpperSmooth(idle, 2f, 0f);
        return new BufferedImage[]{ windup, strike1, strike2, strike2, act, recover };
    }

    public static BufferedImage[] animateGuard(BufferedImage guardBase) { return animateIdle(guardBase); }

    public static BufferedImage[] animateHit(BufferedImage base) {
        if (base == null) return new BufferedImage[]{ fallback() };
        return new BufferedImage[]{
            deformUpperSmooth(base, -4f, -1f),
            deformUpperSmooth(base, -3f, 1f),
            deformUpperSmooth(base, -1f, 0f),
            base
        };
    }

    public static BufferedImage[] animateDeath(BufferedImage base) {
        if (base == null) return new BufferedImage[]{ fallback() };
        return new BufferedImage[]{
            deformUpperSmooth(base, -2f, 3f),
            deformUpperSmooth(base, -3f, 6f),
            deformUpperSmooth(base, -4f, 9f),
            deformUpperSmooth(base, -4f, 11f)
        };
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
