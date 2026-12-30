package ui;

import combat.DamageType;
import java.awt.*;
import java.awt.font.TextAttribute;
import java.awt.image.BufferedImage;
import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import story.Loc;
import util.ResourceLoader;

/**
 * Authentic Octopath Traveler I & II HD-2D Medieval JRPG Visual System:
 *  - Warm sepia parchment world-map backdrop under smoky charcoal columns
 *  - Iconic right-tapered pentagon ribbon tabs with crisp pointing-hand cursor
 *  - Delicate silver/champagne horizontal rules with diamond end-caps
 *  - Luminous sapphire/champagne selection sheen, jade HP & sky SP sleek bars
 *  - Crisp medieval icons for stats, weapons, and elements
 */
public final class Theme {
    public static final Color INK_BG = new Color(15, 13, 12);
    public static final Color GLASS_DARK = new Color(16, 14, 13, 218);
    public static final Color GLASS_MID = new Color(26, 23, 20, 204);
    public static final Color GLASS_HEADER = new Color(10, 9, 8, 228);

    public static final Color IVORY = new Color(0xF5EFE2);
    public static final Color PARCHMENT = new Color(0xDDD2BE);
    public static final Color TAUPE = new Color(0xA89E8E);
    public static final Color GOLD = new Color(0xDFC17B);
    public static final Color GOLD_DIM = new Color(0x9E8756);
    public static final Color HAIRLINE = new Color(218, 208, 188, 95);
    public static final Color HAIRLINE_BRIGHT = new Color(242, 234, 216, 185);

    // Octopath II selection sheen (deep royal sapphire glow + silver highlight)
    public static final Color SEL_BLUE_L = new Color(28, 56, 128, 232);
    public static final Color SEL_BLUE_R = new Color(72, 118, 202, 185);
    public static final Color SEL_CRIMSON_L = new Color(118, 26, 26, 232);
    public static final Color SEL_CRIMSON_R = new Color(172, 54, 46, 185);

    public static final Color HP_BAR = new Color(0x7EC88B);
    public static final Color HP_LOW = new Color(0xDFAA52);
    public static final Color SP_BAR = new Color(0x7CB9D6);
    public static final Color CALM_BAR = new Color(0xDFC17B);
    public static final Color BREAK_GOLD = new Color(0xF0C96A);
    public static final Color WEAK_RED = new Color(0xDE6252);

    private static final Font SERIF_EN;
    private static final Font PIXEL_EN;
    private static final Font THAI_BOLD;
    private static final Font THAI_MED;

    public static Font TITLE_XL;
    public static Font TITLE_LG;
    public static Font HEADER;
    public static Font SUBHEADER;
    public static Font BODY;
    public static Font BODY_SM;
    public static Font NUM;
    public static Font NUM_SM;
    public static Font PIXEL_XL;
    public static Font PIXEL_MD;
    public static Font PIXEL_SM;

    static {
        SERIF_EN  = loadFont("resources/fonts/Cinzel-Bold.ttf", "Palatino Linotype", Font.BOLD);
        PIXEL_EN  = loadFont("resources/fonts/BoldPixels.ttf", "Consolas", Font.PLAIN);
        THAI_BOLD = loadFont("resources/fonts/Sarabun-Bold.ttf", "Leelawadee UI", Font.BOLD);
        THAI_MED  = loadFont("resources/fonts/Sarabun-Medium.ttf", "Leelawadee UI", Font.PLAIN);
        applyLanguage(Loc.isThai());
    }

    public static void applyLanguage(boolean thai) {
        if (thai) {
            TITLE_XL  = deriveThai(THAI_BOLD, 56f);
            TITLE_LG  = deriveThai(THAI_BOLD, 28f);
            HEADER    = deriveThai(THAI_BOLD, 23f);
            SUBHEADER = deriveThai(THAI_BOLD, 18.5f);
            BODY      = deriveThai(THAI_MED, 16.5f);
            BODY_SM   = deriveThai(THAI_MED, 14f);
            NUM       = deriveThai(THAI_BOLD, 15.5f);
            NUM_SM    = deriveThai(THAI_MED, 13.5f);
            PIXEL_XL  = deriveThai(THAI_BOLD, 30f);
            PIXEL_MD  = deriveThai(THAI_BOLD, 21f);
            PIXEL_SM  = deriveThai(THAI_MED, 14f);
        } else {
            TITLE_XL  = SERIF_EN.deriveFont(Font.BOLD, 68f);
            TITLE_LG  = SERIF_EN.deriveFont(Font.BOLD, 36f);
            HEADER    = PIXEL_EN.deriveFont(Font.PLAIN, 28f);
            SUBHEADER = PIXEL_EN.deriveFont(Font.PLAIN, 22f);
            BODY      = PIXEL_EN.deriveFont(Font.PLAIN, 20f);
            BODY_SM   = PIXEL_EN.deriveFont(Font.PLAIN, 16f);
            NUM       = PIXEL_EN.deriveFont(Font.PLAIN, 18f);
            NUM_SM    = PIXEL_EN.deriveFont(Font.PLAIN, 15f);
            PIXEL_XL  = PIXEL_EN.deriveFont(Font.PLAIN, 38f);
            PIXEL_MD  = PIXEL_EN.deriveFont(Font.PLAIN, 24f);
            PIXEL_SM  = PIXEL_EN.deriveFont(Font.PLAIN, 16f);
        }
    }

    private static Font deriveThai(Font base, float size) {
        Map<TextAttribute, Object> attrs = new HashMap<>();
        attrs.put(TextAttribute.SIZE, size);
        attrs.put(TextAttribute.KERNING, TextAttribute.KERNING_ON);
        attrs.put(TextAttribute.LIGATURES, TextAttribute.LIGATURES_ON);
        return base.deriveFont(attrs);
    }

    private static Font loadFont(String path, String fallback, int style) {
        return ResourceLoader.loadFont(path, fallback, style);
    }

    /**
     * Warm sepia aged-parchment world-map menu backdrop (matching Octopath Ref Images 3, 4, 5).
     */
    public static void drawParchmentBackdrop(Graphics2D g2, int w, int h, BufferedImage worldMap) {
        g2.setColor(new Color(44, 36, 28));
        g2.fillRect(0, 0, w, h);
        if (worldMap != null) {
            g2.drawImage(worldMap, 0, 0, w, h, null);
        }
        // Warm aged vellum wash + soft outer vignette
        g2.setColor(new Color(188, 160, 118, 128));
        g2.fillRect(0, 0, w, h);
        g2.setPaint(new GradientPaint(0, 0, new Color(24, 18, 14, 130), 0, h, new Color(18, 14, 10, 175)));
        g2.fillRect(0, 0, w, h);
    }

    /**
     * Translucent smoky charcoal Octopath column panel with warm antique-brass medieval corner brackets.
     */
    public static void drawSmokyColumn(Graphics2D g2, int x, int y, int w, int h) {
        drawMedievalPanel(g2, x, y, w, h, false);
    }

    public static void drawMedievalPanel(Graphics2D g2, int x, int y, int w, int h, boolean focused) {
        g2.setColor(GLASS_DARK);
        g2.fillRect(x, y, w, h);
        // Subtle inner aged-vellum frame line
        g2.setColor(focused ? new Color(223, 193, 123, 165) : HAIRLINE);
        g2.drawRect(x, y, w, h);
        g2.setColor(new Color(220, 206, 180, focused ? 78 : 38));
        g2.drawRect(x + 3, y + 3, w - 6, h - 6);
        // Antique-brass L-corner medieval brackets
        Color corner = focused ? GOLD : GOLD_DIM;
        int c = 11;
        g2.setColor(corner);
        g2.drawLine(x, y, x + c, y);             g2.drawLine(x, y, x, y + c);
        g2.drawLine(x + w - c, y, x + w, y);     g2.drawLine(x + w, y, x + w, y + c);
        g2.drawLine(x, y + h, x + c, y + h);     g2.drawLine(x, y + h - c, x, y + h);
        g2.drawLine(x + w - c, y + h, x + w, y + h); g2.drawLine(x + w, y + h - c, x + w, y + h);
        drawDiamond(g2, x, y, 2, corner);
        drawDiamond(g2, x + w, y, 2, corner);
        drawDiamond(g2, x, y + h, 2, corner);
        drawDiamond(g2, x + w, y + h, 2, corner);
    }

    /**
     * Octopath signature thin horizontal rule with tiny diamond end-caps (<------>).
     */
    public static void drawOctoDivider(Graphics2D g2, int x, int y, int w, Color col) {
        g2.setColor(col);
        g2.drawLine(x + 6, y, x + w - 6, y);
        drawDiamond(g2, x + 3, y, 3, col);
        drawDiamond(g2, x + w - 3, y, 3, col);
    }

    public static void drawDiamond(Graphics2D g2, int cx, int cy, int r, Color col) {
        g2.setColor(col);
        Polygon d = new Polygon(
            new int[]{cx, cx + r, cx, cx - r},
            new int[]{cy - r, cy, cy + r, cy},
            4
        );
        g2.fillPolygon(d);
    }

    /**
     * Octopath 4-point filigree stars under menu header (Ref Images 3 & 4).
     */
    public static void drawStarRow(Graphics2D g2, int x, int y, int count, int spacing) {
        for (int i = 0; i < count; i++) {
            int cx = x + i * spacing;
            g2.setColor(new Color(235, 224, 198, 165));
            g2.drawLine(cx - 5, y, cx + 5, y);
            g2.drawLine(cx, y - 5, cx, y + 5);
            drawDiamond(g2, cx, y, 2, IVORY);
        }
    }

    /**
     * Iconic Octopath right-tapered pentagon ribbon tab (Ref Images 3, 4, 6).
     */
    public static void drawRibbonTab(Graphics2D g2, int x, int y, int w, int h,
                                     String label, String rightTag, String iconKind,
                                     boolean selected, boolean disabled, boolean forceRoute) {
        int tip = 16;
        Polygon ribbon = new Polygon(
            new int[]{x, x + w - tip, x + w, x + w - tip, x},
            new int[]{y, y, y + h / 2, y + h, y + h},
            5
        );

        if (selected) {
            Color cL = forceRoute ? SEL_CRIMSON_L : SEL_BLUE_L;
            Color cR = forceRoute ? SEL_CRIMSON_R : SEL_BLUE_R;
            g2.setPaint(new GradientPaint(x, y, cL, x + w, y, cR));
            g2.fillPolygon(ribbon);
            g2.setColor(HAIRLINE_BRIGHT);
            g2.drawPolygon(ribbon);
            // Subtle inner silver sheen line along top
            g2.setColor(new Color(255, 250, 236, 75));
            g2.drawLine(x + 2, y + 2, x + w - tip - 2, y + 2);
        } else {
            g2.setPaint(new GradientPaint(x, y, new Color(18, 16, 15, 222), x + w, y, new Color(28, 25, 22, 188)));
            g2.fillPolygon(ribbon);
            g2.setColor(new Color(185, 172, 150, 58));
            g2.drawPolygon(ribbon);
        }

        int textX = x + 22;
        if (iconKind != null) {
            drawIcon(g2, x + 20, y + h / 2 - 7, iconKind, disabled ? TAUPE : (selected ? IVORY : PARCHMENT));
            textX = x + 44;
        }

        g2.setFont(BODY);
        g2.setColor(disabled ? new Color(120, 114, 105) : (selected ? IVORY : PARCHMENT));
        g2.drawString(label, textX, y + h / 2 + 6);

        if (rightTag != null && !rightTag.isEmpty()) {
            g2.setFont(NUM_SM);
            int rw = g2.getFontMetrics().stringWidth(rightTag);
            g2.setColor(disabled ? new Color(110, 105, 98) : (selected ? GOLD : TAUPE));
            g2.drawString(rightTag, x + w - tip - rw - 10, y + h / 2 + 5);
        }

        if (selected) {
            drawHandCursor(g2, x - 20, y + h / 2);
        }
    }

    /**
     * Clean luminous horizontal selection bar (for item/skill lists inside dark glass, Ref Image 5).
     */
    public static void drawListRow(Graphics2D g2, int x, int y, int w, int h,
                                   String left, String right, String iconKind,
                                   boolean selected, boolean disabled, boolean forceRoute) {
        if (selected) {
            Color cL = forceRoute ? SEL_CRIMSON_L : SEL_BLUE_L;
            Color cR = forceRoute ? new Color(140, 42, 36, 110) : new Color(62, 110, 198, 120);
            g2.setPaint(new GradientPaint(x, y, cL, x + w, y, cR));
            g2.fillRect(x, y, w, h);
            g2.setColor(HAIRLINE_BRIGHT);
            g2.drawLine(x, y, x + w, y);
            g2.drawLine(x, y + h, x + w, y + h);
            drawHandCursor(g2, x - 16, y + h / 2);
        } else {
            g2.setColor(new Color(220, 210, 190, 26));
            g2.drawLine(x + 8, y + h, x + w - 8, y + h);
        }

        int rightW = 0;
        if (right != null && !right.isEmpty()) {
            g2.setFont(NUM_SM);
            rightW = g2.getFontMetrics().stringWidth(right);
            g2.setColor(disabled ? new Color(110, 105, 98) : (selected ? IVORY : GOLD));
            g2.drawString(right, x + w - rightW - 14, y + h / 2 + 5);
        }

        int tx = x + 16;
        if (iconKind != null) {
            drawIcon(g2, x + 14, y + h / 2 - 7, iconKind, disabled ? TAUPE : (selected ? IVORY : GOLD));
            tx = x + 38;
        }
        int maxLeftW = Math.max(80, w - (tx - x) - (rightW > 0 ? rightW + 28 : 16));
        Font rowFont = BODY;
        g2.setFont(rowFont);
        int leftW = g2.getFontMetrics().stringWidth(left);
        if (leftW > maxLeftW) {
            rowFont = BODY_SM;
            g2.setFont(rowFont);
            leftW = g2.getFontMetrics().stringWidth(left);
            if (leftW > maxLeftW) {
                float scaled = Math.max(12.5f, rowFont.getSize2D() * (maxLeftW / (float) leftW));
                rowFont = rowFont.deriveFont(scaled);
                g2.setFont(rowFont);
            }
        }
        g2.setColor(disabled ? new Color(125, 118, 108) : (selected ? IVORY : PARCHMENT));
        g2.drawString(left, tx, y + h / 2 + 6);
    }

    /**
     * Crisp white Octopath gloved pointing-hand cursor (Ref Images 2, 3, 4, 5, 6).
     */
    public static void drawHandCursor(Graphics2D g2, int x, int cy) {
        g2.setColor(new Color(10, 9, 8, 180));
        g2.fillRect(x + 2, cy - 4, 14, 10);
        // Glove palm + pointing index finger
        g2.setColor(IVORY);
        g2.fillRect(x, cy - 4, 9, 8);
        g2.fillRect(x + 8, cy - 4, 9, 4); // finger pointing right
        g2.fillRect(x + 3, cy - 7, 4, 3); // thumb
        g2.setColor(new Color(40, 36, 32));
        g2.drawRect(x, cy - 4, 9, 8);
        g2.drawRect(x + 8, cy - 4, 9, 4);
    }

    /**
     * Sleek Octopath right-side character vitals card (Ref Images 5 & 6).
     */
    public static void drawCharVitals(Graphics2D g2, int x, int y, int w,
                                      BufferedImage sprite, String name, String role,
                                      int level, int hp, int maxHp, int sp, int maxSp, int calm) {
        if (sprite != null) {
            g2.drawImage(sprite, x - 8, y - 6, 56, 56, null);
        }
        int tx = x + 46;
        g2.setFont(BODY);
        g2.setColor(IVORY);
        g2.drawString(name, tx, y + 14);
        g2.setFont(NUM_SM);
        String meta = "Lv." + level + " " + role;
        int mw = g2.getFontMetrics().stringWidth(meta);
        g2.setColor(TAUPE);
        g2.drawString(meta, Math.max(tx + 52, x + w - mw), y + 14);

        // HP row with sleek 4px bar right beneath (Ref Images 5 & 6)
        drawIcon(g2, tx, y + 22, "hp", HP_BAR);
        g2.setFont(NUM_SM);
        g2.setColor(TAUPE);
        g2.drawString("HP", tx + 16, y + 34);
        String hpStr = hp + "/" + maxHp;
        int hpW = g2.getFontMetrics().stringWidth(hpStr);
        g2.setColor(IVORY);
        g2.drawString(hpStr, x + w - hpW, y + 34);
        drawSleekBar(g2, tx, y + 39, w - 46, 4, hp, maxHp, hp < maxHp * 0.35f ? HP_LOW : HP_BAR);

        // SP row
        drawIcon(g2, tx, y + 48, "sp", SP_BAR);
        g2.setFont(NUM_SM);
        g2.setColor(TAUPE);
        g2.drawString("SP", tx + 16, y + 60);
        String spStr = sp + "/" + maxSp;
        int spW = g2.getFontMetrics().stringWidth(spStr);
        g2.setColor(IVORY);
        g2.drawString(spStr, x + w - spW, y + 60);
        drawSleekBar(g2, tx, y + 65, w - 46, 4, sp, maxSp, SP_BAR);

        // Calm row
        drawIcon(g2, tx, y + 74, "chime", CALM_BAR);
        g2.setFont(NUM_SM);
        g2.setColor(TAUPE);
        g2.drawString(Loc.t("Calm", "ใจนิ่ง"), tx + 16, y + 86);
        String cStr = calm + "/100";
        int cW = g2.getFontMetrics().stringWidth(cStr);
        g2.setColor(calm < 45 ? WEAK_RED : GOLD);
        g2.drawString(cStr, x + w - cW, y + 86);
        drawSleekBar(g2, tx, y + 91, w - 46, 4, calm, 100, calm < 45 ? WEAK_RED : CALM_BAR);
    }

    public static void drawSleekBar(Graphics2D g2, int x, int y, int w, int h, int val, int max, Color fill) {
        g2.setColor(new Color(45, 42, 38, 210));
        g2.fillRect(x, y, w, h);
        int fw = Math.round(w * (Math.max(0, Math.min(val, max)) / (float) Math.max(1, max)));
        g2.setColor(fill);
        g2.fillRect(x, y, fw, h);
    }

    /**
     * Crisp 14x14 drawn medieval icons (Heart, Wisp, Sword, Spear, Hammer, Flame, Bell, Shield, Boot, Hand, Salve).
     */
    public static void drawIcon(Graphics2D g2, int x, int y, String kind, Color c) {
        g2.setColor(c);
        switch (kind) {
            case "hp" -> { // heart
                g2.fillOval(x + 1, y + 2, 6, 6);
                g2.fillOval(x + 7, y + 2, 6, 6);
                g2.fillPolygon(new int[]{x + 1, x + 13, x + 7}, new int[]{y + 6, y + 6, y + 13}, 3);
            }
            case "sp" -> { // flame/drop wisp
                g2.fillPolygon(new int[]{x + 7, x + 12, x + 7, x + 2}, new int[]{y + 1, y + 8, y + 13, y + 8}, 4);
            }
            case "slash", "atk" -> { // diagonal medieval sword
                g2.drawLine(x + 2, y + 12, x + 12, y + 2);
                g2.drawLine(x + 3, y + 12, x + 12, y + 3);
                g2.drawLine(x + 3, y + 8, x + 7, y + 12);
            }
            case "pierce" -> { // spear tip
                g2.drawLine(x + 1, y + 13, x + 11, y + 3);
                g2.fillPolygon(new int[]{x + 13, x + 8, x + 11}, new int[]{y + 1, y + 3, y + 6}, 3);
            }
            case "blunt" -> { // iron hammer / sluice bar
                g2.drawLine(x + 3, y + 12, x + 10, y + 5);
                g2.fillRect(x + 6, y + 1, 7, 5);
            }
            case "ember" -> { // lantern ember
                g2.fillPolygon(new int[]{x + 7, x + 12, x + 9, x + 5, x + 2}, new int[]{y + 1, y + 8, y + 13, y + 13, y + 8}, 5);
            }
            case "chime", "emp" -> { // Oath-Bell silhouette
                g2.fillPolygon(new int[]{x + 5, x + 9, x + 12, x + 2}, new int[]{y + 2, y + 2, y + 11, y + 11}, 4);
                g2.fillRect(x + 6, y + 11, 2, 2);
            }
            case "def", "shield" -> { // kite shield
                g2.fillPolygon(new int[]{x + 2, x + 12, x + 11, x + 7, x + 3}, new int[]{y + 2, y + 2, y + 8, y + 13, y + 8}, 5);
            }
            case "spd" -> { // winged boot / chevron
                g2.drawLine(x + 2, y + 11, x + 12, y + 11);
                g2.drawLine(x + 4, y + 4, x + 10, y + 7);
                g2.drawLine(x + 4, y + 7, x + 10, y + 10);
            }
            case "hand" -> { // open palm
                g2.fillRect(x + 4, y + 6, 6, 7);
                g2.drawLine(x + 4, y + 2, x + 4, y + 6);
                g2.drawLine(x + 6, y + 1, x + 6, y + 6);
                g2.drawLine(x + 8, y + 1, x + 8, y + 6);
                g2.drawLine(x + 10, y + 3, x + 10, y + 6);
            }
            case "salve" -> { // apothecary jar
                g2.fillRect(x + 5, y + 2, 4, 2);
                g2.fillOval(x + 3, y + 4, 8, 9);
            }
            default -> drawDiamond(g2, x + 7, y + 7, 4, c);
        }
    }

    public static String iconForType(DamageType dt) {
        return switch (dt) {
            case SLASH -> "slash";
            case PIERCE -> "pierce";
            case BLUNT -> "blunt";
            case EMBER -> "ember";
            case CHIME -> "chime";
        };
    }

    /**
     * Proper locale-aware line wrapping using BreakIterator (handles Thai no-space word boundaries cleanly!).
     */
    public static List<String> wrapLines(String text, FontMetrics fm, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty()) return lines;
        BreakIterator bi = BreakIterator.getLineInstance(Loc.isThai() ? Locale.forLanguageTag("th") : Locale.US);
        for (String para : text.split("\n", -1)) {
            if (para.isEmpty()) { lines.add(""); continue; }
            bi.setText(para);
            StringBuilder line = new StringBuilder();
            int start = bi.first();
            for (int end = bi.next(); end != BreakIterator.DONE; start = end, end = bi.next()) {
                String token = para.substring(start, end);
                if (line.length() == 0) {
                    String trimmed = token.stripLeading();
                    if (!trimmed.isEmpty()) line.append(trimmed);
                    continue;
                }
                String cand = line + token;
                if (fm.stringWidth(cand.stripTrailing()) > maxWidth) {
                    lines.add(line.toString().stripTrailing());
                    line.setLength(0);
                    String nextStart = token.stripLeading();
                    if (fm.stringWidth(nextStart) > maxWidth) {
                        for (int i = 0; i < nextStart.length(); i++) {
                            char ch = nextStart.charAt(i);
                            if (line.length() > 0 && fm.stringWidth(line.toString() + ch) > maxWidth) {
                                lines.add(line.toString());
                                line.setLength(0);
                            }
                            line.append(ch);
                        }
                    } else {
                        line.append(nextStart);
                    }
                } else {
                    line.append(token);
                }
            }
            if (line.length() > 0) lines.add(line.toString().stripTrailing());
        }
        return lines;
    }

    public static void drawWrappedText(Graphics2D g2, String text, int x, int y, int maxWidth, int lineHeight) {
        if (text == null || text.isEmpty()) return;
        FontMetrics fm = g2.getFontMetrics();
        int curY = y;
        for (String l : wrapLines(text, fm, maxWidth)) {
            g2.drawString(l, x, curY);
            curY += lineHeight;
        }
    }
}
