package main;

import java.awt.Color;
import java.awt.Graphics2D;
import ui.Theme;
import util.SpringValue;

/**
 * Smooth atmospheric Octopath-style curtain fade with delicate diamond-capped title rule.
 */
public final class TransitionManager {
    private boolean active = false;
    private boolean closing = true;
    private float progress = 0f;
    private Runnable midpointAction;
    private String bannerText = "";

    public void start(String bannerText, Runnable onMidpoint) {
        this.bannerText = bannerText == null ? "" : bannerText;
        this.midpointAction = onMidpoint;
        this.active = true;
        this.closing = true;
        this.progress = SpringValue.reducedMotion ? 1f : 0f;
    }

    public boolean isActive() {
        return active;
    }

    public void update(float dt) {
        if (!active) return;
        float speed = SpringValue.reducedMotion ? 10f : 2.6f;
        if (closing) {
            progress += dt * speed;
            if (progress >= 1f) {
                progress = 1f;
                if (midpointAction != null) {
                    Runnable r = midpointAction;
                    midpointAction = null;
                    r.run();
                }
                closing = false;
            }
        } else {
            progress -= dt * speed;
            if (progress <= 0f) {
                progress = 0f;
                active = false;
            }
        }
    }

    public void draw(Graphics2D g2, int w, int h) {
        if (!active || progress <= 0.001f) return;
        float eased = progress * progress * (3f - 2f * progress);
        int alpha = Math.min(255, Math.round(eased * 255));
        g2.setColor(new Color(12, 11, 10, alpha));
        g2.fillRect(0, 0, w, h);

        if (progress > 0.55f && !bannerText.isEmpty()) {
            int ta = Math.min(255, Math.round(((progress - 0.55f) / 0.45f) * 255));
            g2.setFont(Theme.HEADER);
            int tw = g2.getFontMetrics().stringWidth(bannerText);
            int cx = (w - tw) / 2;
            int cy = h / 2 + 6;
            Theme.drawOctoDivider(g2, cx - 60, cy - 28, tw + 120, new Color(223, 193, 123, ta));
            g2.setColor(new Color(245, 239, 226, ta));
            g2.drawString(bannerText, cx, cy);
            Theme.drawOctoDivider(g2, cx - 60, cy + 16, tw + 120, new Color(223, 193, 123, ta));
        }
    }
}
