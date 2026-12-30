package ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import render.SpriteAtlas;
import story.DialogueNode;
import util.SpringValue;

/**
 * Octopath Traveler Smoky Translucent Dialogue Banner with:
 *  - Animated Pixel Crawler speaker portrait framed in an antique vellum medallion
 *  - Tapered nameplate ribbon, diamond-capped ivory rules, gloved choice cursor
 */
public final class DialogueUI {
    public List<DialogueNode> queue;
    public int index = 0;
    public int choiceCursor = 0;
    private float revealChars = 0f;
    private final SpringValue ySpring = new SpringValue(24f);

    public void start(List<DialogueNode> nodes) {
        this.queue = nodes;
        this.index = 0;
        this.choiceCursor = 0;
        this.revealChars = 0f;
        this.ySpring.snap(24f);
        this.ySpring.setTarget(0f);
    }

    public DialogueNode current() {
        if (queue == null || index >= queue.size()) return null;
        return queue.get(index);
    }

    public boolean isFullyRevealed() {
        DialogueNode n = current();
        return n == null || revealChars >= n.text.length();
    }

    public void finishReveal() {
        DialogueNode n = current();
        if (n != null) revealChars = n.text.length();
    }

    public boolean advance() {
        index++;
        revealChars = 0f;
        choiceCursor = 0;
        return queue != null && index < queue.size();
    }

    public void update(float dt) {
        ySpring.update(dt);
        DialogueNode n = current();
        if (n != null && revealChars < n.text.length()) {
            revealChars = Math.min(n.text.length(), revealChars + dt * 58f);
        }
    }

    public void draw(Graphics2D g2, int w, int h, boolean forceRoute, SpriteAtlas atlas, float timeSec) {
        DialogueNode n = current();
        if (n == null) return;

        int oy = Math.round(ySpring.get());
        int px = 112, pw = w - 224, ph = (n.choices != null) ? 228 : 162;
        int py = h - ph - 40 + oy;

        g2.setColor(new Color(14, 12, 11, 228));
        g2.fillRect(px, py, pw, ph);
        Theme.drawOctoDivider(g2, px - 12, py, pw + 24, Theme.HAIRLINE_BRIGHT);
        Theme.drawOctoDivider(g2, px - 12, py + ph, pw + 24, Theme.HAIRLINE);

        // Speaker Portrait Medallion on left side (Ref Image 2 twilight enamel pin + expressive blinking chibi!)
        BufferedImage portrait = resolvePortrait(n.speaker, atlas, timeSec, forceRoute);
        int textLeft = px + 34;
        if (portrait != null) {
            int bx = px + 22, by = py + 24, bs = 104;
            g2.setColor(new Color(28, 24, 38, 242));
            g2.fillRect(bx, by, bs, bs);
            g2.setColor(Theme.GOLD);
            g2.drawRect(bx, by, bs, bs);
            g2.setColor(new Color(245, 239, 226, 60));
            g2.drawRect(bx + 3, by + 3, bs - 6, bs - 6);
            BufferedImage rimmed = atlas.withStickerRim(portrait, new Color(245, 239, 226));
            Shape oldClip = g2.getClip();
            g2.setClip(bx + 4, by + 4, bs - 8, bs - 8);
            if (rimmed.getWidth() <= 32) {
                g2.drawImage(rimmed, bx + (bs - 96) / 2, by + (bs - 96) / 2 + 4, 96, 96, null);
            } else {
                // Exact 2x integer (192x192) tightly framed on expressive Japanese chibi head + shoulders!
                g2.drawImage(rimmed, bx + (bs - 192) / 2, by - 22, 192, 192, null);
            }
            g2.setClip(oldClip);
            textLeft = bx + bs + 26;
        }

        // Tapered Speaker Nameplate Ribbon
        g2.setFont(Theme.SUBHEADER);
        int sw = g2.getFontMetrics().stringWidth(n.speaker) + 52;
        Polygon tab = new Polygon(
            new int[]{px + 18, px + 18 + sw - 16, px + 18 + sw, px + 18 + sw - 16, px + 18},
            new int[]{py - 20, py - 20, py - 4, py + 12, py + 12},
            5
        );
        g2.setColor(new Color(22, 19, 17, 244));
        g2.fillPolygon(tab);
        g2.setColor(Theme.GOLD_DIM);
        g2.drawPolygon(tab);
        g2.setColor(Theme.GOLD);
        g2.drawString(n.speaker, px + 36, py + 2);

        // Prose text (generous Thai vertical line-height so stacked tone marks never clip!)
        String visible = n.text.substring(0, Math.min(n.text.length(), (int) revealChars));
        g2.setFont(Theme.BODY);
        g2.setColor(Theme.IVORY);
        int textWidth = (px + pw - 34) - textLeft;
        int lineH = story.Loc.isThai() ? 31 : 27;
        Theme.drawWrappedText(g2, visible, textLeft, py + (story.Loc.isThai() ? 50 : 48), textWidth, lineH);

        if (n.choices != null && isFullyRevealed()) {
            for (int i = 0; i < n.choices.length; i++) {
                String clean = n.choices[i].length() > 4 && Character.isDigit(n.choices[i].charAt(0))
                    ? n.choices[i].substring(4) : n.choices[i];
                Theme.drawListRow(g2, textLeft, py + 122 + i * 44, textWidth, 38,
                    clean, "", null, i == choiceCursor, false, forceRoute);
            }
        } else if (isFullyRevealed()) {
            int bob = Math.round((float) Math.sin(timeSec * 6.0) * 3f);
            Theme.drawDiamond(g2, px + pw - 30, py + ph - 20 + bob, 5, Theme.GOLD);
        }

        // Subtle bottom-right [H] Dialogue History Log cue
        g2.setFont(Theme.NUM_SM);
        g2.setColor(Theme.TAUPE);
        String logHint = story.Loc.t("[H] Log", "[H] ประวัติบทสนทนา");
        int lw = g2.getFontMetrics().stringWidth(logHint);
        g2.drawString(logHint, px + pw - lw - 50, py + ph - 14);
    }

    private BufferedImage resolvePortrait(String speaker, SpriteAtlas atlas, float timeSec, boolean forceRoute) {
        if (speaker == null) return null;
        String s = speaker.toLowerCase();
        int f = Math.floorMod((int) (timeSec * 6.0f), 16);
        if (s.startsWith("bram") || s.startsWith("บราม")) {
            if (forceRoute && atlas.bramSternFace != null) return atlas.bramSternFace;
            return atlas.playerIdleDown[f % atlas.playerIdleDown.length];
        }
        if (s.contains("marta") || s.contains("มาร์ตา")) {
            BufferedImage[] arr = atlas.actors.get("marta").idleRight;
            return arr[f % arr.length];
        }
        if (s.contains("hana") || s.contains("ฮานะ")) {
            BufferedImage[] arr = atlas.actors.get("tavern_a").idleRight;
            return arr[f % arr.length];
        }
        if (s.contains("nora") || s.contains("โนรา")) return pickFrame(atlas, "peasant", f);
        if (s.contains("edith") || s.contains("resident") || s.contains("อีดิธ") || s.contains("ชาวเมือง")) return pickFrame(atlas, "edith", f);
        if (s.contains("tomasz") || s.contains("โทมัสซ์")) return pickFrame(atlas, "tomasz", f);
        if (s.contains("rowan") || s.contains("โรแวน")) return pickFrame(atlas, "rowan", f);
        if (s.contains("garrick") || s.contains("การ์ริก")) return pickFrame(atlas, "garrick", f);
        if (s.contains("willem") || s.contains("วิลเล็ม")) return pickFrame(atlas, "willem", f);
        if (s.contains("orin") || s.contains("อริน")) return pickFrame(atlas, "orin", f);
        if (s.contains("aldric") || s.contains("อัลดริก")) return pickFrame(atlas, "villager_m", f);
        if (s.contains("courier") || s.contains("คนส่งสาร")) return pickFrame(atlas, "courier", f);
        if (s.contains("henrik") || s.contains("เฮนริก")) return pickFrame(atlas, "tavern_b", f);
        if (s.contains("voss") || s.contains("วอสส์")) return pickFrame(atlas, "rogue", f);
        if (s.contains("lookout") || s.contains("ยามตรวจ")) return pickFrame(atlas, "ration_lookout", f);
        if (s.contains("dain") || s.contains("เดน")) return pickFrame(atlas, "knight", f);
        if (s.contains("soren") || s.contains("โซเรน")) return pickFrame(atlas, "soren", f);
        if (s.contains("prowler") || s.contains("มือมีด") || s.contains("นักซุ่ม")) return pickFrame(atlas, "gorge_prowler", f);
        if (s.contains("marauder") || s.contains("โจรหิว")) return pickFrame(atlas, "snow_marauder", f);
        if (s.contains("scavenger") || s.contains("โจรลุ่ม")) return pickFrame(atlas, "mire_scavenger", f);
        if (s.contains("wraith") || s.contains("วิญญาณ") || s.contains("remnant")) return pickFrame(atlas, "siege_remnant", f);
        if (s.contains("deserter") || s.contains("ทหารหนีทัพ") || s.contains("เดนทัพ")) return pickFrame(atlas, "kalt_deserter", f);
        return null;
    }

    private static BufferedImage pickFrame(SpriteAtlas atlas, String key, int f) {
        SpriteAtlas.AnimSet set = atlas.actors.get(key);
        if (set == null || set.idleRight == null || set.idleRight.length == 0) return null;
        return set.idleRight[f % set.idleRight.length];
    }
}
