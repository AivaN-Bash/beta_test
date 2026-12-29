package render;

import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * Atmospheric HD-2D particle layer supporting:
 *  - Soft lowland mist puffs & rising hearth embers (Lowland Pier)
 *  - Drifting alpine snowfall & freezing weir mist (Gorge Bridge, Veyr, Keep, Sluice Bridge)
 */
public final class ParticleSystem {
    private static final int CAP = 84;
    private final float[] x = new float[CAP];
    private final float[] y = new float[CAP];
    private final float[] vx = new float[CAP];
    private final float[] vy = new float[CAP];
    private final float[] size = new float[CAP];
    private final int[] kind = new int[CAP]; // 0=mist, 1=ember, 2=snow
    private final Random rng = new Random(9917);
    private final BufferedImage mistPuff;
    private final BufferedImage frostMistPuff;
    private final BufferedImage fireflyGlow;

    public ParticleSystem(int w, int h) {
        this.mistPuff = buildSoftPuff(160, new Color(224, 218, 206, 20), new Color(224, 218, 206, 0));
        this.frostMistPuff = buildSoftPuff(160, new Color(208, 224, 240, 24), new Color(208, 224, 240, 0));
        this.fireflyGlow = buildSoftPuff(24, new Color(255, 206, 120, 165), new Color(255, 156, 62, 0));
        for (int i = 0; i < CAP; i++) reset(i, w, h, true);
    }

    private BufferedImage buildSoftPuff(int sz, Color inner, Color outer) {
        BufferedImage img = new BufferedImage(sz, sz, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        RadialGradientPaint rgp = new RadialGradientPaint(
            new Point2D.Float(sz / 2f, sz / 2f), sz / 2f,
            new float[]{0f, 1f}, new Color[]{inner, outer}
        );
        g2.setPaint(rgp);
        g2.fillOval(0, 0, sz, sz);
        g2.dispose();
        return img;
    }

    private void reset(int i, int w, int h, boolean randomPos) {
        kind[i] = i % 3;
        if (kind[i] == 1) { // rising ember
            x[i] = rng.nextFloat() * w;
            y[i] = randomPos ? rng.nextFloat() * h : h + 18f;
            vx[i] = -6f + rng.nextFloat() * 14f;
            vy[i] = -14f - rng.nextFloat() * 18f;
            size[i] = 7f + rng.nextFloat() * 9f;
        } else if (kind[i] == 2) { // alpine snow flake
            x[i] = randomPos ? rng.nextFloat() * w : rng.nextFloat() * (w + 180f) - 90f;
            y[i] = randomPos ? rng.nextFloat() * h : -12f;
            vx[i] = 16f + rng.nextFloat() * 24f;
            vy[i] = 28f + rng.nextFloat() * 34f;
            size[i] = 2f + rng.nextFloat() * 3f;
        } else { // mist
            x[i] = randomPos ? rng.nextFloat() * w : -180f;
            y[i] = rng.nextFloat() * h;
            vx[i] = 10f + rng.nextFloat() * 18f;
            vy[i] = -1.5f + rng.nextFloat() * 3f;
            size[i] = 150f + rng.nextFloat() * 160f;
        }
    }

    public void update(float dt, int w, int h) {
        for (int i = 0; i < CAP; i++) {
            x[i] += vx[i] * dt;
            y[i] += vy[i] * dt;
            if (x[i] > w + 200 || y[i] < -160 || y[i] > h + 160) reset(i, w, h, false);
        }
    }

    public void draw(Graphics2D g2, float fogDensity, boolean warmEmbers) {
        draw(g2, fogDensity, warmEmbers, false);
    }

    public void draw(Graphics2D g2, float fogDensity, boolean warmEmbers, boolean alpineSnow) {
        BufferedImage puff = alpineSnow ? frostMistPuff : mistPuff;
        for (int i = 0; i < CAP; i++) {
            int s = Math.round(size[i]);
            if (kind[i] == 1 && warmEmbers && !alpineSnow) {
                g2.drawImage(fireflyGlow, Math.round(x[i]), Math.round(y[i]), s, s, null);
            } else if (kind[i] == 2 && alpineSnow) {
                g2.setColor(new Color(235, 244, 252, 165));
                g2.fillOval(Math.round(x[i]), Math.round(y[i]), s, s);
            } else if (kind[i] == 0 && fogDensity > 0.12f) {
                g2.drawImage(puff, Math.round(x[i]), Math.round(y[i]), s, Math.round(s * 0.55f), null);
            }
        }
    }
}
