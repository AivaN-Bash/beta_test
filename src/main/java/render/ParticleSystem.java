package render;

import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * Atmospheric HD-2D particle layer supporting:
 *  - Soft lowland mist puffs & rising hearth embers (Lowland Pier)
 *  - Drifting alpine snowfall & freezing weir mist (Gorge Bridge, Veyr, Keep, Sluice Bridge)
 * Boot-cached premultiplied ARGB sprites + zero per-frame Color allocation for steady 60+ FPS.
 */
public final class ParticleSystem {
    private static final int CAP = 72;
    private static final Color SNOW_COL = new Color(235, 244, 252, 168);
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
        this.mistPuff = buildSoftOval(210, 114, new Color(224, 218, 206, 22), new Color(224, 218, 206, 0));
        this.frostMistPuff = buildSoftOval(210, 114, new Color(208, 224, 240, 26), new Color(208, 224, 240, 0));
        this.fireflyGlow = buildSoftOval(16, 16, new Color(255, 206, 120, 165), new Color(255, 156, 62, 0));
        for (int i = 0; i < CAP; i++) reset(i, w, h, true);
    }

    private BufferedImage buildSoftOval(int w, int h, Color inner, Color outer) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g2 = img.createGraphics();
        RadialGradientPaint rgp = new RadialGradientPaint(
            new Point2D.Float(w / 2f, h / 2f), Math.max(w, h) / 2f,
            new float[]{0f, 1f}, new Color[]{inner, outer}
        );
        g2.setPaint(rgp);
        g2.fillOval(0, 0, w, h);
        g2.dispose();
        return img;
    }

    private void reset(int i, int w, int h, boolean randomPos) {
        kind[i] = (i % 4 == 0) ? 0 : ((i % 2 == 0) ? 1 : 2); // 18 mist, 18 ember, 36 snow
        if (kind[i] == 1) { // rising ember
            x[i] = rng.nextFloat() * w;
            y[i] = randomPos ? rng.nextFloat() * h : h + 18f;
            vx[i] = -6f + rng.nextFloat() * 14f;
            vy[i] = -14f - rng.nextFloat() * 18f;
            size[i] = 10f;
        } else if (kind[i] == 2) { // alpine snow flake
            x[i] = randomPos ? rng.nextFloat() * w : rng.nextFloat() * (w + 180f) - 90f;
            y[i] = randomPos ? rng.nextFloat() * h : -12f;
            vx[i] = 16f + rng.nextFloat() * 24f;
            vy[i] = 28f + rng.nextFloat() * 34f;
            size[i] = 2f + rng.nextFloat() * 2.5f;
        } else { // mist
            x[i] = randomPos ? rng.nextFloat() * w : -220f;
            y[i] = rng.nextFloat() * h;
            vx[i] = 10f + rng.nextFloat() * 18f;
            vy[i] = -1.5f + rng.nextFloat() * 3f;
            size[i] = 210f;
        }
    }

    public void update(float dt, int w, int h) {
        for (int i = 0; i < CAP; i++) {
            x[i] += vx[i] * dt;
            y[i] += vy[i] * dt;
            if (x[i] > w + 220 || y[i] < -160 || y[i] > h + 160) reset(i, w, h, false);
        }
    }

    public void draw(Graphics2D g2, float fogDensity, boolean warmEmbers) {
        draw(g2, fogDensity, warmEmbers, false);
    }

    public void draw(Graphics2D g2, float fogDensity, boolean warmEmbers, boolean alpineSnow) {
        BufferedImage puff = alpineSnow ? frostMistPuff : mistPuff;
        if (alpineSnow) g2.setColor(SNOW_COL);
        for (int i = 0; i < CAP; i++) {
            int k = kind[i];
            if (k == 1 && warmEmbers && !alpineSnow) {
                g2.drawImage(fireflyGlow, Math.round(x[i]), Math.round(y[i]), null);
            } else if (k == 2 && alpineSnow) {
                int s = Math.round(size[i]);
                g2.fillRect(Math.round(x[i]), Math.round(y[i]), s, s);
            } else if (k == 0 && fogDensity > 0.12f) {
                g2.drawImage(puff, Math.round(x[i]), Math.round(y[i]), null);
            }
        }
    }
}
