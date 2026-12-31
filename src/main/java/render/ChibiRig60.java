package render;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import util.SpringValue;

/**
 * True 60-FPS Articulated 2D Anime-Chibi Animation Engine (Spine2D / Guardian Tales / Live2D style in pure Java2D).
 *
 * Segments any single 96x96 Soren-style character sprite ONCE at boot into overlapping zero-seam anatomical layers
 * (left leg, right leg, torso/prop core, and 3-stage blinking head: open / half-closed / closed) with zero per-frame
 * BufferedImage allocation. Animates continuously at 60+ unique computed frames per second:
 *  - Continuous sinusoidal breathing with volume-conserving squash-and-stretch
 *  - Smooth 5-stage human eyelid blink (Open -> Half -> Closed -> Half -> Open)
 *  - Smooth Idle <-> Walk kinematic blending (moveBlend 0..1) — ZERO abrupt snap or art-style morphing!
 *  - Independent anti-phase hip-pivoted leg strides, vertical stride arc, foot-plant squash, and velocity forward lean
 *  - Elastic phase-delayed head secondary motion + smooth 60 FPS turn-around flip (facingScaleX -1..+1)
 *  - 60 FPS elastic squash/tilt wrapper for real hand-drawn 4-way Bram walk & 4-boss combat strike sequences
 */
public final class ChibiRig60 {
    public static final int W = 96;
    public static final int H = 96;

    public final BufferedImage legLeft;
    public final BufferedImage legRight;
    public final BufferedImage torso;
    public final BufferedImage headOpen;
    public final BufferedImage headHalf;
    public final BufferedImage headClosed;

    public final int cx;
    public final int footY;
    public final int waistY;
    public final int neckY;

    private ChibiRig60(BufferedImage legLeft, BufferedImage legRight, BufferedImage torso,
                       BufferedImage headOpen, BufferedImage headHalf, BufferedImage headClosed,
                       int cx, int footY, int waistY, int neckY) {
        this.legLeft = legLeft;
        this.legRight = legRight;
        this.torso = torso;
        this.headOpen = headOpen;
        this.headHalf = headHalf;
        this.headClosed = headClosed;
        this.cx = cx;
        this.footY = footY;
        this.waistY = waistY;
        this.neckY = neckY;
    }

    /** Segments a 96x96 character sprite once at boot into clean overlapping anatomical rig layers. */
    public static ChibiRig60 build(BufferedImage openBase, BufferedImage blinkBase) {
        if (openBase == null) return null;
        BufferedImage blink = (blinkBase != null) ? blinkBase : openBase;
        int[] b = SpriteAtlas.measureOpaqueBounds(openBase);
        int topY = b[1];
        int footY = Math.max(topY + 32, b[3]);
        int bodyH = footY - topY;
        int cx = measureSpineCenterX(openBase, topY, footY);
        int neckY  = topY + Math.round(bodyH * 0.43f);
        int waistY = footY - Math.max(12, Math.round(bodyH * 0.25f));

        BufferedImage legL = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB_PRE);
        BufferedImage legR = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB_PRE);
        BufferedImage torsoImg = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB_PRE);
        BufferedImage hOpen = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB_PRE);
        BufferedImage hHalf = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB_PRE);
        BufferedImage hClosed = new BufferedImage(W, H, BufferedImage.TYPE_INT_ARGB_PRE);

        int legTopOverlap = Math.max(neckY + 2, waistY - 5);
        int torsoTopOverlap = Math.max(topY + 2, neckY - 3);
        int torsoBotOverlap = Math.min(footY - 5, waistY + 5);
        int headBotOverlap = Math.min(waistY, neckY + 3);

        for (int y = 0; y < H; y++) {
            for (int x = 0; x < W; x++) {
                int argb = openBase.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a < 24) continue;

                // 1. Legs (central stance band <= 15px from spine so canes/halberds/rods stay glued to torso hands!)
                if (y >= legTopOverlap && y <= footY) {
                    if (Math.abs(x - cx) <= 15) {
                        if (x <= cx + 1) legL.setRGB(x, y, argb);
                        if (x >= cx - 1) legR.setRGB(x, y, argb);
                    } else {
                        // Sideways props extending past hip band (e.g. Old Willem's cane, Voss's halberd butt) stay on torso!
                        torsoImg.setRGB(x, y, argb);
                    }
                }
                // 2. Torso + Shoulders + Arms + Held Props (overlaps hips & collar cleanly -> ZERO seam gap!)
                if (y >= torsoTopOverlap && y <= torsoBotOverlap) {
                    torsoImg.setRGB(x, y, argb);
                }
                // 3. Head + Hair + Expressive Eyes (3-stage smooth blink!)
                if (y <= headBotOverlap) {
                    int bArgb = blink.getRGB(x, y);
                    hOpen.setRGB(x, y, argb);
                    hClosed.setRGB(x, y, (((bArgb >>> 24) & 0xFF) >= 24) ? bArgb : argb);
                    hHalf.setRGB(x, y, blendArgb50(argb, (((bArgb >>> 24) & 0xFF) >= 24) ? bArgb : argb));
                }
            }
        }

        return new ChibiRig60(legL, legR, torsoImg, hOpen, hHalf, hClosed, cx, footY, waistY, neckY);
    }

    /** Finds true spine/head center X using dense central silhouette (immune to wide fishing rods/shovels/weapons!). */
    private static int measureSpineCenterX(BufferedImage img, int topY, int footY) {
        long sumX = 0, cnt = 0;
        int y0 = topY + Math.round((footY - topY) * 0.14f);
        int y1 = topY + Math.round((footY - topY) * 0.62f);
        for (int y = y0; y <= y1 && y < H; y++) {
            int run = 0, bestRun = 0, bestX0 = 0, curX0 = 0;
            for (int x = 0; x < W; x++) {
                if (((img.getRGB(x, y) >>> 24) & 0xFF) > 128) {
                    if (run == 0) curX0 = x;
                    if (++run > bestRun) { bestRun = run; bestX0 = curX0; }
                } else {
                    run = 0;
                }
            }
            if (bestRun >= 12) {
                sumX += (bestX0 + bestRun / 2);
                cnt++;
            }
        }
        return cnt > 0 ? (int) Math.round(sumX / (double) cnt) : (W / 2);
    }

    private static int blendArgb50(int c1, int c2) {
        if (c1 == c2) return c1;
        int a = (((c1 >>> 24) & 0xFF) + ((c2 >>> 24) & 0xFF)) >>> 1;
        int r = (((c1 >>> 16) & 0xFF) + ((c2 >>> 16) & 0xFF)) >>> 1;
        int g = (((c1 >>> 8)  & 0xFF) + ((c2 >>> 8)  & 0xFF)) >>> 1;
        int b = ((c1 & 0xFF) + (c2 & 0xFF)) >>> 1;
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /**
     * Renders this character's articulated 60 FPS rig grounded strictly at (anchorCenterX, groundFootY).
     * Every parameter is continuous float -> 60+ unique silky smooth poses per second!
     */
    public void drawArticulated(Graphics2D g2, float anchorCenterX, float groundFootY, float drawScale,
                                float timeSec, float animSeed, float walkRad, float moveBlend,
                                float facingScaleX, float talkBounce, boolean calmed, Color optionalRim) {
        boolean rm = SpringValue.reducedMotion;
        float mb = Math.max(0f, Math.min(1f, moveBlend));
        float fSign = (facingScaleX < 0f) ? -1f : 1f;
        float fScaleX = rm ? fSign : (Math.abs(facingScaleX) < 0.08f ? fSign * 0.08f : facingScaleX);
        float turnHop = rm ? 0f : (1f - Math.min(1f, Math.abs(fScaleX))) * -3.6f;

        // 1. Continuous 60 FPS breathing & secondary head lag
        float bRate = calmed ? 1.85f : 2.35f;
        float tPhase = (timeSec + animSeed) * bRate;
        float breath = rm ? 0f : (float) Math.sin(tPhase);
        float headBreath = rm ? 0f : (float) Math.sin(tPhase - 0.45f);

        // 2. Continuous 60 FPS sinusoidal walk kinematics (60 distinct frames per stride!)
        float s = (float) Math.sin(walkRad);
        float c = (float) Math.cos(walkRad);
        float strideArc = Math.abs(s);

        float walkBounceY = rm ? 0f : (-3.5f * strideArc * mb);
        float talkLiftY   = rm ? 0f : (-3.2f * talkBounce);
        float bodyBounceY = walkBounceY + turnHop + talkLiftY;

        float breathSy = 1f + breath * (calmed ? 0.020f : 0.026f) * (1f - mb * 0.55f);
        float breathSx = 1f - breath * (calmed ? 0.010f : 0.014f) * (1f - mb * 0.55f);
        float strideSy = 1f + ((strideArc - 0.45f) * 0.055f) * mb + talkBounce * 0.045f;
        float strideSx = 1f - ((strideArc - 0.45f) * 0.032f) * mb - talkBounce * 0.025f;
        float torsoSy = rm ? 1f : (breathSy * strideSy);
        float torsoSx = rm ? 1f : (breathSx * strideSx);

        float torsoRot = rm ? 0f : (
            (0.085f * mb) + (s * 0.036f * mb)
            + (calmed ? 0.032f : 0f) * (1f - mb)
            + (float) Math.sin((timeSec + animSeed) * 1.15f) * 0.016f * (1f - mb)
        );

        // Independent 60 FPS anti-phase hip-pivoted leg strides (keeps dresses/coats 100% seam-free at peak stride!)
        float legLRot = rm ? 0f : (s * 0.23f * mb);
        float legRRot = rm ? 0f : (-s * 0.23f * mb);
        float legLDx  = rm ? 0f : (s * 2.4f * mb);
        float legRDx  = rm ? 0f : (-s * 2.4f * mb);
        float legLDy  = rm ? 0f : (-Math.max(0f,  c) * 3.4f * mb);
        float legRDy  = rm ? 0f : (-Math.max(0f, -c) * 3.4f * mb);

        // Spring-delayed head secondary bounce & curiosity tilt
        float headLagArc = (float) Math.abs(Math.sin(walkRad - 0.48f));
        float headLagDy  = rm ? 0f : ((headLagArc - strideArc) * -1.4f * mb - headBreath * 0.7f * (1f - mb));
        float headRot    = rm ? 0f : (
            (-torsoRot * 0.38f)
            + (float) Math.sin((timeSec + animSeed) * 1.1f) * 0.025f * (1f - mb)
            + talkBounce * 0.085f
            + (calmed ? 0.045f : 0f)
        );

        // 5-stage smooth human eyelid blink (~every 3.7s, staggered uniquely per character!)
        BufferedImage headImg = selectBlinkHead(timeSec + animSeed * 1.73f);

        AffineTransform oldTx = g2.getTransform();
        Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        // Smooth bilinear interpolation eliminates nearest-neighbor pixel crawling during fluid 60 FPS joint rotation!
        boolean animating = !rm && (mb > 0.01f || Math.abs(Math.abs(fScaleX) - 1f) > 0.01f || Math.abs(torsoRot) > 0.004f || Math.abs(torsoSy - 1f) > 0.004f);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
            animating ? RenderingHints.VALUE_INTERPOLATION_BILINEAR : RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        // Root transform anchored cleanly at ground foot baseline!
        g2.translate(anchorCenterX, groundFootY);
        g2.scale(drawScale * fScaleX, drawScale);
        g2.translate(-cx, -footY);

        // Subtle interactive/hostile ground-aura glow ring (replaces chalky flat paper-sticker halo!)
        if (optionalRim != null) {
            g2.setColor(new Color(optionalRim.getRed(), optionalRim.getGreen(), optionalRim.getBlue(), 88));
            g2.drawOval(cx - 17, footY - 5, 34, 10);
        }

        // Layer 1: Far leg & Near leg (hip-pivoted 60 FPS smooth alternating stride!)
        drawPart(g2, legLeft,  cx - 4, waistY, legLDx, legLDy + turnHop, legLRot, 1f, 1f);
        drawPart(g2, legRight, cx + 4, waistY, legRDx, legRDy + turnHop, legRRot, 1f, 1f);

        // Layer 2: Torso + Coat + Arms + Props (hip-anchored squash/stretch + velocity forward lean!)
        drawPart(g2, torso, cx, waistY, 0f, bodyBounceY, torsoRot, torsoSx, torsoSy);

        // Layer 3: Head + Expressive Blinking Eyes riding the transformed neck joint!
        float neckDist = waistY - neckY;
        float neckOffX = (float) Math.sin(torsoRot) * neckDist * torsoSy;
        float neckOffY = (neckDist - (float) Math.cos(torsoRot) * neckDist * torsoSy) + bodyBounceY + headLagDy;
        drawPart(g2, headImg, cx, neckY, neckOffX, neckOffY, torsoRot * 0.65f + headRot, 1f, 1f);

        g2.setTransform(oldTx);
        if (oldInterp != null) g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
    }

    /**
     * Renders any hand-drawn directional walk or combat strike frame with continuous 60 FPS elastic physics:
     * foot-grounded squash-and-stretch, smooth forward lean, vertical stride bounce, and Paper-Mario turn flip!
     */
    public static void drawElasticPose(Graphics2D g2, BufferedImage frame, float anchorCenterX, float groundFootY,
                                       float drawScale, float facingScaleX, float bounceY,
                                       float tiltRad, float scaleX, float scaleY, int footY) {
        if (frame == null) return;
        boolean rm = SpringValue.reducedMotion;
        float fSign = (facingScaleX < 0f) ? -1f : 1f;
        float fSx = rm ? fSign : (Math.abs(facingScaleX) < 0.08f ? fSign * 0.08f : facingScaleX);
        float sx = rm ? 1f : scaleX;
        float sy = rm ? 1f : scaleY;
        float rot = rm ? 0f : tiltRad;
        float by = rm ? 0f : bounceY;

        AffineTransform oldTx = g2.getTransform();
        Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        boolean smooth = !rm && (Math.abs(rot) > 0.004f || Math.abs(sx - 1f) > 0.004f || Math.abs(sy - 1f) > 0.004f || Math.abs(Math.abs(fSx) - 1f) > 0.01f);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
            smooth ? RenderingHints.VALUE_INTERPOLATION_BILINEAR : RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        int halfW = frame.getWidth() / 2;
        g2.translate(anchorCenterX, groundFootY + by * drawScale);
        g2.scale(drawScale * fSx, drawScale);
        g2.rotate(rot);
        g2.scale(sx, sy);
        g2.drawImage(frame, -halfW, -footY, null);

        g2.setTransform(oldTx);
        if (oldInterp != null) g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
    }

    private BufferedImage selectBlinkHead(float t) {
        float mod = t % 3.7f;
        if (mod < 0f) mod += 3.7f;
        if (mod < 0.036f) return headHalf;
        if (mod < 0.122f) return headClosed;
        if (mod < 0.158f) return headHalf;
        return headOpen;
    }

    private static void drawPart(Graphics2D g2, BufferedImage part, float pivotX, float pivotY,
                                 float offX, float offY, float rotRad, float sx, float sy) {
        AffineTransform save = g2.getTransform();
        g2.translate(pivotX + offX, pivotY + offY);
        if (Math.abs(rotRad) > 0.0005f) g2.rotate(rotRad);
        if (Math.abs(sx - 1f) > 0.0005f || Math.abs(sy - 1f) > 0.0005f) g2.scale(sx, sy);
        g2.drawImage(part, (int) -pivotX, (int) -pivotY, null);
        g2.setTransform(save);
    }
}
