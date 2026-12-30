package ui;

import combat.Difficulty;
import entity.PlayerClass;
import java.awt.*;
import java.awt.image.BufferedImage;
import render.HD2DRenderer;
import render.ParticleSystem;
import render.SpriteAtlas;
import story.Loc;
import util.SpringValue;
import world.GameMap;

/**
 * Title Screen modeled directly on Octopath Traveler II (Ref Image 2)
 * + Class & Difficulty Setup modeled on Octopath Menu Screen (Ref Images 3 & 4).
 */
public final class TitleUI {
    public int titleCursor = 0; // 0 = Continue (when save exists) / New Journey
    public int continueSlot = 1; // 1..4 active save slot previewed on Title Screen
    public int classCursor = 0; // 0..2
    public int diffCursor = 1;  // 0=Easy, 1=Normal, 2=Hard
    public boolean pickingDifficulty = false;

    private final SpringValue fadeIn = new SpringValue(0f);

    public void resetAnim() {
        continueSlot = story.SaveManager.mostRecentSlot();
        fadeIn.snap(0f);
        fadeIn.setTarget(1f);
    }

    public void update(float dt) {
        fadeIn.update(dt);
    }

    /**
     * Octopath II style live HD-2D animated town backdrop + luminous centered serif logo + floating hand-cursor list.
     */
    public void drawTitle(Graphics2D g2, int w, int h, HD2DRenderer hd2d, GameMap titleMap,
                          ParticleSystem particles, float timeSec, boolean muted, boolean fullscreen) {
        // 1. Live animated HD-2D medieval town panorama behind the title!
        hd2d.renderWorld(g2, titleMap, null, particles, w, h, timeSec, false);

        // Soft warm cinema depth haze so centered ivory title pops cleanly (Ref Image 2)
        g2.setPaint(new GradientPaint(0, 0, new Color(14, 12, 10, 118), 0, h, new Color(14, 12, 10, 168)));
        g2.fillRect(0, 0, w, h);

        // 2. Subtle tall cathedral Oath-Bell emblem / Roman numeral I watermark directly behind logo
        int cx = w / 2;
        g2.setColor(new Color(245, 239, 226, 26));
        g2.fillRect(cx - 18, 92, 36, 232);
        g2.fillRect(cx - 56, 92, 112, 12);
        g2.fillRect(cx - 56, 312, 112, 12);

        // 3. Centered Luminous Serif Title sandwiched between delicate double horizontal rules (Ref Image 2!)
        String line1 = Loc.t("THE LEDGER OF", "บันทึกบัญชีแห่ง");
        String line2 = Loc.t("V E Y R", "เวียร์");
        g2.setFont(Theme.TITLE_LG);
        int w1 = g2.getFontMetrics().stringWidth(line1);
        g2.setFont(Theme.TITLE_XL);
        int w2 = g2.getFontMetrics().stringWidth(line2);
        int ruleW = Math.max(w1, w2) + 120;

        // Smooth feathered radial shadow behind logo (ZERO hard oval edge!)
        RadialGradientPaint titleHalo = new RadialGradientPaint(
            new java.awt.geom.Point2D.Float(cx, 226),
            ruleW * 0.72f,
            new float[]{0f, 0.55f, 1f},
            new Color[]{new Color(10, 9, 8, 175), new Color(10, 9, 8, 115), new Color(10, 9, 8, 0)}
        );
        g2.setPaint(titleHalo);
        g2.fillRect(cx - ruleW, 60, ruleW * 2, 340);

        g2.setFont(Theme.TITLE_LG);
        drawGlowingText(g2, line1, cx - w1 / 2, 178, Theme.IVORY);

        // Signature crisp white horizontal rule between title lines (Ref Image 2)
        Theme.drawOctoDivider(g2, cx - ruleW / 2, 198, ruleW, Theme.HAIRLINE_BRIGHT);

        g2.setFont(Theme.TITLE_XL);
        drawGlowingText(g2, line2, cx - w2 / 2, 266, Theme.IVORY);

        Theme.drawOctoDivider(g2, cx - ruleW / 2, 286, ruleW, Theme.HAIRLINE_BRIGHT);

        // Quiet poetic subtitle
        String sub = Loc.t("Five Winters After Kalt", "พ้นคืนศึกคาลท์มาห้าหน้าหนาว");
        g2.setFont(Theme.BODY_SM);
        int sw = g2.getFontMetrics().stringWidth(sub);
        g2.setColor(Theme.GOLD);
        g2.drawString(sub, cx - sw / 2, 318);

        // 4. Centered Floating Octopath Menu Options (pure ASCII in EN mode so BoldPixels NEVER shows tofu boxes!)
        boolean hasSave = story.SaveManager.hasSave();
        String dispItem = fullscreen ? Loc.t("Display: Fullscreen", "หน้าจอ: เต็มจอ") : Loc.t("Display: Windowed", "หน้าจอ: หน้าต่าง");
        String langItem = Loc.isThai() ? "ภาษา / Language: ไทย (TH)" : "Language: English (EN)";
        String[] items = hasSave
            ? new String[]{Loc.t("Continue Journey", "สานต่อการเดินทาง"), Loc.t("New Journey", "เริ่มการเดินทางใหม่"), dispItem, langItem, Loc.t("Quit", "ออกจากเกม")}
            : new String[]{Loc.t("New Journey", "เริ่มการเดินทางใหม่"), dispItem, langItem, Loc.t("Quit", "ออกจากเกม")};
        int menuY = hasSave ? 378 : 400;
        for (int i = 0; i < items.length; i++) {
            boolean sel = (titleCursor == i);
            int y = menuY + i * 44;
            g2.setFont(Theme.HEADER);
            int tw = g2.getFontMetrics().stringWidth(items[i]);
            int tx = cx - tw / 2;

            if (sel) {
                g2.setPaint(new GradientPaint(cx - 210, y, new Color(245, 239, 226, 0),
                    cx, y, new Color(245, 239, 226, 56), true));
                g2.fillRect(cx - 210, y - 22, 420, 32);
                Theme.drawOctoDivider(g2, cx - 190, y + 12, 380, Theme.HAIRLINE_BRIGHT);
                Theme.drawHandCursor(g2, tx - 36, y - 7);
            }
            drawGlowingText(g2, items[i], tx, y, sel ? Theme.IVORY : Theme.TAUPE);
        }
        if (hasSave && titleCursor == 0) {
            story.SaveManager.SlotMeta meta = story.SaveManager.peekSlot(continueSlot);
            String playPart = meta.occupied ? ("  |  " + story.SaveManager.formatPlaytime(meta.playtimeSec)) : "";
            String slotTag = meta.indexLabel + "  |  " + meta.summary + playPart;
            String switchHint = Loc.t("[A / D] Slot", "[A / D] เปลี่ยนช่อง");
            g2.setFont(Theme.BODY_SM);
            int siw = g2.getFontMetrics().stringWidth(slotTag);
            int shw = g2.getFontMetrics().stringWidth(switchHint);
            int pw = Math.min(w - 96, siw + shw + 86);
            int px = cx - pw / 2;
            int py = h - 88;
            Theme.drawMedievalPanel(g2, px, py, pw, 38, meta.occupied);
            // Continuous coldness vs warmth morality strip (warm brass -> cold glacier slate)
            if (meta.corrupt) {
                g2.setColor(Theme.WEAK_RED);
                g2.fillRect(px + 4, py + 4, 4, 30);
            } else if (meta.occupied) {
                float t = meta.coldness;
                Color tint = new Color(
                    Math.round(223 + (114 - 223) * t),
                    Math.round(193 + (158 - 193) * t),
                    Math.round(123 + (198 - 123) * t), 228);
                g2.setColor(tint);
                g2.fillRect(px + 4, py + 4, 4, 30);
            }
            g2.setColor(meta.corrupt ? Theme.WEAK_RED : (meta.occupied ? Theme.GOLD : Theme.TAUPE));
            g2.drawString(slotTag, px + 20, py + 24);
            g2.setColor(Theme.PARCHMENT);
            g2.drawString(switchHint, px + pw - shw - 18, py + 24);
        }

        // Bottom-right subtle button legend
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.PARCHMENT);
        String hint = Loc.t(
            "[Z / ENTER] Confirm   |   [L] Language (EN/TH)   |   [F11] Fullscreen   |   [V] Audio: " + (muted ? "Off" : "On"),
            "[Z / ENTER] ตกลง   |   [L] เปลี่ยนภาษา   |   [F11] เต็มจอ   |   [V] เสียง: " + (muted ? "ปิด" : "เปิด"));
        int hw = g2.getFontMetrics().stringWidth(hint);
        g2.drawString(hint, w - hw - 36, h - 24);
    }

    /**
     * Class & Difficulty Picker modeled faithfully on Octopath Menu Screen (Ref Images 3 & 4):
     * Sepia parchment map backdrop + left tapered ribbon tabs + center smoky-charcoal character sheet!
     */
    public void drawClassSelect(Graphics2D g2, int w, int h, SpriteAtlas atlas, float timeSec) {
        Theme.drawParchmentBackdrop(g2, w, h, atlas.worldMapImg);

        // Top-left "Preparation" header with 4-point filigree stars (Ref Image 3 & 4)
        g2.setColor(Theme.GLASS_HEADER);
        g2.fillRect(0, 0, w, 62);
        Theme.drawOctoDivider(g2, 24, 62, w - 48, Theme.HAIRLINE);
        g2.setFont(Theme.HEADER);
        g2.setColor(Theme.IVORY);
        g2.drawString(pickingDifficulty ? Loc.t("Select Difficulty", "เลือกระดับความยาก")
            : Loc.t("Choose Your Vocation", "เลือกสายอาชีพเริ่มต้น"), 36, 42);
        Theme.drawStarRow(g2, 36, 76, 5, 28);

        // Left Sidebar: Octopath tapered pentagon ribbon tabs
        PlayerClass[] classes = PlayerClass.values();
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.GOLD);
        g2.drawString(Loc.t("Vocations", "สายอาชีพ"), 36, 114);
        for (int i = 0; i < classes.length; i++) {
            PlayerClass c = classes[i];
            boolean sel = !pickingDifficulty && (classCursor == i);
            String icon = switch (c) {
                case LOCKWRIGHT -> "blunt";
                case DRIFTBLADE -> "slash";
                case LANTERN_KEEPER -> "ember";
            };
            Theme.drawRibbonTab(g2, 28, 128 + i * 58, 288, 46, Loc.className(c),
                classCursor == i ? Loc.t("Selected", "เลือกอยู่") : "", icon, sel, false, false);
        }

        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.GOLD);
        g2.drawString(Loc.t("Enemy AI Difficulty", "ระดับความยากของศัตรู"), 36, 336);
        Difficulty[] diffs = Difficulty.values();
        for (int i = 0; i < diffs.length; i++) {
            Difficulty d = diffs[i];
            boolean sel = pickingDifficulty && (diffCursor == i);
            Theme.drawRibbonTab(g2, 28, 350 + i * 58, 288, 46, Loc.diffLabel(d),
                d == Difficulty.HARD ? "Lv +2..3" : (d == Difficulty.EASY ? "Lv -1" : Loc.t("Matched", "สูสีกัน")),
                "shield", sel, false, d == Difficulty.HARD);
        }

        // Center Smoky-Charcoal Character Sheet (matching Ref Image 3: Tressa Status layout!)
        int cx = 342, cy = 88, cw = 636, ch = 562;
        Theme.drawSmokyColumn(g2, cx, cy, cw, ch);

        PlayerClass chosen = classes[classCursor];
        Difficulty diff = diffs[diffCursor];

        // Bram animated chibi-ink bust with 1px ivory sticker rim inside twilight-slate frame!
        BufferedImage frame = atlas.withStickerRim(
            atlas.playerIdleDown[((int) (timeSec * 5)) % atlas.playerIdleDown.length],
            new Color(245, 239, 226));
        g2.setColor(new Color(30, 26, 40));
        g2.fillRect(cx + 24, cy + 16, 78, 78);
        g2.setColor(Theme.GOLD_DIM);
        g2.drawRect(cx + 24, cy + 16, 78, 78);
        Shape oldClip = g2.getClip();
        g2.setClip(cx + 25, cy + 17, 76, 76);
        g2.drawImage(frame, cx + 24 - 57, cy + 16 - 24, 192, 192, null); // exact 2x integer head+shoulders portrait!
        g2.setClip(oldClip);
        g2.setFont(Theme.HEADER);
        g2.setColor(Theme.IVORY);
        g2.drawString(Loc.t("Bram", "บราม"), cx + 118, cy + 48);
        g2.setFont(Theme.BODY);
        g2.setColor(Theme.GOLD);
        g2.drawString(Loc.className(chosen) + "   —   Lv. 1", cx + 118, cy + 78);

        Theme.drawOctoDivider(g2, cx + 24, cy + 108, cw - 48, Theme.HAIRLINE);

        // Class Path row
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.TAUPE);
        g2.drawString(Loc.t("Advancement Path", "สายเลื่อนขั้นอาชีพ"), cx + 28, cy + 136);
        g2.setFont(Theme.BODY);
        g2.setColor(Theme.IVORY);
        g2.drawString(Loc.className(chosen) + " > " + Loc.classTierTitle(chosen, 2, false) + " > "
            + Loc.classTierTitle(chosen, 3, false) + " / " + Loc.classTierTitle(chosen, 3, true), cx + 28, cy + 162);

        // Attributes Band (Ref Image 3 clean 2-column icon + value layout)
        g2.setColor(new Color(10, 9, 8, 170));
        g2.fillRect(cx + 24, cy + 184, cw - 48, 26);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.TAUPE);
        g2.drawString(Loc.t("Attributes", "ค่าสถานะเริ่มต้น"), cx + 34, cy + 202);

        drawAttrRow(g2, cx + 34, cy + 232, "hp", Loc.t("Max. HP", "พลังชีวิต"), String.valueOf(chosen.baseHp));
        drawAttrRow(g2, cx + 340, cy + 232, "sp", Loc.t("Max. SP", "พลังทักษะ"), String.valueOf(chosen.baseSp));
        drawAttrRow(g2, cx + 34, cy + 266, "atk", Loc.t("Phys. Atk", "พลังโจมตี"), String.valueOf(chosen.baseAtk));
        drawAttrRow(g2, cx + 340, cy + 266, "def", Loc.t("Phys. Def", "พลังป้องกัน"), String.valueOf(chosen.baseDef));
        drawAttrRow(g2, cx + 34, cy + 300, "spd", Loc.t("Speed", "ความเร็ว"), String.valueOf(chosen.baseSpd));
        drawAttrRow(g2, cx + 340, cy + 300, "emp", Loc.t("Empathy", "อ่านใจ"), String.valueOf(chosen.baseEmp));

        // Vocation Description band
        g2.setColor(new Color(10, 9, 8, 170));
        g2.fillRect(cx + 24, cy + 332, cw - 48, 26);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.TAUPE);
        g2.drawString(Loc.t("Vocation & Combat Discipline", "สไตล์การต่อสู้และจุดเด่น"), cx + 34, cy + 350);
        g2.setFont(Theme.BODY);
        g2.setColor(Theme.PARCHMENT);
        Theme.drawWrappedText(g2, Loc.classSummary(chosen), cx + 34, cy + 382, cw - 68, 24);

        // Selected Difficulty Preview band
        g2.setColor(new Color(10, 9, 8, 170));
        g2.fillRect(cx + 24, cy + 448, cw - 48, 26);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.GOLD);
        g2.drawString(Loc.t("Difficulty: ", "ความยาก: ") + Loc.diffLabel(diff), cx + 34, cy + 466);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.PARCHMENT);
        Theme.drawWrappedText(g2, Loc.diffSummary(diff), cx + 34, cy + 496, cw - 68, 22);

        // Right Enamel Showcase Card (Ref Image 2 style adapted to dark medieval twilight slate + brass double frame!)
        int rx = 1004, ry = 88, rw = 248, rh = 562;
        g2.setColor(new Color(28, 24, 38, 242));
        g2.fillRect(rx, ry, rw, rh);
        g2.setColor(Theme.GOLD);
        g2.drawRect(rx, ry, rw - 1, rh - 1);
        g2.drawRect(rx + 1, ry + 1, rw - 3, rh - 3);
        g2.setColor(new Color(186, 152, 92, 90));
        g2.drawRect(rx + 6, ry + 6, rw - 13, rh - 13);

        // Circular Vocation Index Badge (01 / 02 / 03) + Title
        g2.setColor(new Color(164, 58, 56));
        g2.fillOval(rx + 18, ry + 16, 30, 30);
        g2.setColor(Theme.INK_BG);
        g2.drawOval(rx + 18, ry + 16, 30, 30);
        g2.setFont(Theme.NUM_SM);
        g2.setColor(Theme.IVORY);
        g2.drawString("0" + (classCursor + 1), rx + 25, ry + 36);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.GOLD);
        g2.drawString(Loc.className(chosen), rx + 58, ry + 36);
        Theme.drawOctoDivider(g2, rx + 18, ry + 56, rw - 36, Theme.HAIRLINE);

        // Crisp 2x exact-integer (192x192) sticker-rimmed Bram holding his exact vocation tool/weapon!
        BufferedImage[] previewSheet = atlas.bramClassPreview[classCursor];
        BufferedImage pFrame = previewSheet[((int) (timeSec * 5)) % previewSheet.length];
        g2.setColor(new Color(12, 10, 16, 165));
        g2.fillOval(rx + 68, ry + 232, 112, 22);
        g2.drawImage(pFrame, rx + (rw - 192) / 2, ry + 72, 192, 192, null);
        Theme.drawOctoDivider(g2, rx + 28, ry + 272, rw - 56, Theme.HAIRLINE);

        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.PARCHMENT);
        Theme.drawWrappedText(g2,
            Loc.t("Every encounter can be broken with steel (Blade Stance) or resolved without blood by reading tells (Open Hands).",
                  "ทุกการปะทะเลือกได้ว่าจะฟันให้จบไวๆ ด้วยคมดาบ หรือยอมรับแรงกระแทกแล้วอ่านใจคุยให้วางอาวุธแบบไม่นองเลือด"),
            rx + 22, ry + 298, rw - 44, 24);

        // Quiet bottom control bar (Ref Image 5 & 6)
        g2.setColor(Theme.GLASS_HEADER);
        g2.fillRect(0, h - 44, w, 44);
        Theme.drawOctoDivider(g2, 24, h - 44, w - 48, Theme.HAIRLINE);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.PARCHMENT);
        String guide = pickingDifficulty
            ? Loc.t("Select enemy AI difficulty.   [W/S] Choose   [SPACE] Begin Journey   [ESC] Back to Vocation",
                    "เลือกระดับความยาก   [W/S] เลือก   [Z / SPACE] เริ่มการเดินทาง   [ESC] ย้อนกลับเลือกอาชีพ")
            : Loc.t("Select Bram's vocation.   [W/S] Choose   [SPACE] Confirm & Pick Difficulty   [ESC] Return to Title",
                    "เลือกสายอาชีพของบราม   [W/S] เลือก   [Z / SPACE] ยืนยันไปเลือกความยาก   [ESC] กลับหน้าหลัก");
        g2.drawString(guide, 36, h - 16);
    }

    private void drawAttrRow(Graphics2D g2, int x, int y, String icon, String label, String val) {
        Theme.drawIcon(g2, x, y - 12, icon, Theme.PARCHMENT);
        g2.setFont(Theme.BODY);
        g2.setColor(Theme.PARCHMENT);
        g2.drawString(label, x + 22, y);
        g2.setFont(Theme.NUM);
        int vw = g2.getFontMetrics().stringWidth(val);
        g2.setColor(Theme.IVORY);
        g2.drawString(val, x + 240 - vw, y);
    }

    private void drawGlowingText(Graphics2D g2, String text, int x, int y, Color col) {
        g2.setColor(new Color(10, 9, 8, 210));
        g2.drawString(text, x + 2, y + 2);
        g2.setColor(col);
        g2.drawString(text, x, y);
    }
}
