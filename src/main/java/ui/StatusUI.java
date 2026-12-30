package ui;

import combat.Difficulty;
import combat.Skill;
import entity.NPC;
import entity.Player;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;
import render.SpriteAtlas;
import story.EndingType;
import story.Loc;
import story.SaveManager;
import story.StoryState;
import util.SpringValue;
import world.GameMap;
import world.MapId;
import world.Waypoint;
import world.WorldMapData;

/**
 * Overworld HUD + Intuitive 2-Step Medieval Octopath Menu:
 *  - Step 1 (Left Menu Column): [W/S] choose a section -> press [Z / ENTER / SPACE] to enter it!
 *  - Step 2 (Inside Section): [W/S] choose options inside -> [Z / ENTER] act/toggle -> [X / ESC] back to left menu!
 *  - Crystal-clear plain-English prompts ("why & what") so anyone can play effortlessly.
 */
public final class StatusUI {
    public static final int TAB_COUNT = 7;
    // 0=World Map, 1=Journal, 2=Status, 3=Skills, 4=Promotion, 5=Save / Load, 6=Settings
    public int menuTab = 2;
    public boolean inSubPanel = false;
    public int subCursor = 0;

    public void openDefault() {
        menuTab = 2;
        inSubPanel = false;
        subCursor = 0;
    }

    public int subItemCount(Player p, StoryState st) {
        return switch (menuTab) {
            case 0 -> WorldMapData.ORDERED_NODES.size();
            case 3 -> Math.max(1, Skill.forPlayer(p.playerClass, p.classTier, p.isForceRoute()).size());
            case 4 -> 1;
            case 5 -> 2; // Save Journey, Load Saved Journey
            case 6 -> 4; // Display, Audio, Motion, Language (EN / TH)
            default -> 0;
        };
    }

    public void drawOverworldHud(Graphics2D g2, int w, int h, GameMap map, Player p,
                                 Difficulty diff, StoryState st, Waypoint nearWp,
                                 GameMap.SavePoint nearSave, NPC nearNpc,
                                 GameMap.WorldClue nearClue, boolean inWildBrush,
                                 String toastText, float toastTimer,
                                 SpriteAtlas atlas, float timeSec, float arrivalTimer, boolean muted) {
        // Top-left medieval location banner & plain-English/Thai current goal
        g2.setPaint(new GradientPaint(0, 0, new Color(14, 12, 11, 218), 720, 0, new Color(14, 12, 11, 0)));
        g2.fillRect(0, 0, 720, 82);
        g2.setFont(Theme.HEADER);
        g2.setColor(Theme.IVORY);
        g2.drawString(Loc.mapTitle(map.id), 26, 34);
        Theme.drawOctoDivider(g2, 22, 42, 346, Theme.GOLD_DIM);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.GOLD);
        String goalShort = Loc.objective(st);
        if (goalShort.length() > 80) goalShort = goalShort.substring(0, 77) + "...";
        g2.drawString(goalShort, 26, 64);

        // Top-right sleek medieval Vitals Card
        int rx = w - 314;
        g2.setPaint(new GradientPaint(rx - 20, 0, new Color(14, 12, 11, 0), rx + 40, 0, new Color(14, 12, 11, 220)));
        g2.fillRect(rx - 20, 0, 334, 124);
        BufferedImage sp = atlas.playerIdleDown[((int) (timeSec * 4.5)) % atlas.playerIdleDown.length];
        Theme.drawCharVitals(g2, rx + 8, 14, 286, sp, Loc.t(p.name, "บราม"),
            Loc.classTierTitle(p.playerClass, p.classTier, p.isForceRoute()),
            p.stats.level, p.stats.hp, p.stats.maxHp, p.stats.sp, p.stats.maxSp, p.calm);

        // Clear Wild Grass / Frost-Brush indicator when walking in XP farming fields
        if (inWildBrush && arrivalTimer >= 0f) {
            String warn = map.id.alpine
                ? Loc.t("Wild Frost-Brush — Monsters Hide Here (Farm XP)", "พุ่มหิมะป่า — มีศัตรูซุ่มอยู่ (ฟาร์ม EXP ได้)")
                : Loc.t("Wild Tall Grass — Monsters Hide Here (Farm XP)", "พงหญ้าสูง — มีโจรซุ่มอยู่ (ฟาร์ม EXP ได้)");
            g2.setFont(Theme.BODY_SM);
            int ww = g2.getFontMetrics().stringWidth(warn) + 44;
            int wx = (w - ww) / 2;
            Theme.drawMedievalPanel(g2, wx, 14, ww, 30, true);
            g2.setColor(Theme.GOLD);
            g2.drawString(warn, wx + 22, 34);
        }

        // Brief warm Save / Action Toast banner
        if (toastTimer > 0f && toastText != null && !toastText.isEmpty()) {
            g2.setFont(Theme.SUBHEADER);
            int tw = g2.getFontMetrics().stringWidth(toastText) + 64;
            int tx = (w - tw) / 2;
            Theme.drawMedievalPanel(g2, tx, 92, tw, 44, true);
            g2.setColor(Theme.GOLD);
            g2.drawString(toastText, tx + 32, 120);
        } else if (arrivalTimer > 0f && map.atmosphericLine != null) {
            float alpha = arrivalTimer > 3.2f ? (3.8f - arrivalTimer) / 0.6f
                : (arrivalTimer < 0.8f ? arrivalTimer / 0.8f : 1f);
            int a = Math.max(0, Math.min(218, Math.round(alpha * 218)));
            int ta = Math.max(0, Math.min(255, Math.round(alpha * 255)));
            g2.setColor(new Color(14, 12, 11, a));
            g2.fillRect(220, 86, w - 440, 68);
            Theme.drawOctoDivider(g2, 210, 86, w - 420, new Color(223, 193, 123, ta));
            Theme.drawOctoDivider(g2, 210, 154, w - 420, new Color(218, 208, 188, a / 2));

            String mTitle = Loc.mapTitle(map.id);
            g2.setFont(Theme.SUBHEADER);
            int tw = g2.getFontMetrics().stringWidth(mTitle);
            g2.setColor(new Color(223, 193, 123, ta));
            g2.drawString(mTitle, (w - tw) / 2, 112);

            String atmos = Loc.mapAtmos(map.id, map.atmosphericLine);
            g2.setFont(Theme.BODY_SM);
            int lw = g2.getFontMetrics().stringWidth(atmos);
            g2.setColor(new Color(245, 239, 226, ta));
            g2.drawString(atmos, (w - lw) / 2, 138);
        }

        // Contextual floating interaction prompt ([Z / ENTER / SPACE])
        String prompt = null;
        if (nearNpc != null) {
            prompt = Loc.t("Talk to ", "คุยกับ ") + Loc.npcName(nearNpc.id, nearNpc.name);
        } else if (nearSave != null) {
            prompt = Loc.t("Save & Rest at ", "พักและบันทึกที่ ") + Loc.savePointLabel(nearSave.label);
        } else if (nearClue != null) {
            prompt = Loc.t("Inspect ", "สำรวจ ") + Loc.clueTitle(nearClue.id, nearClue.title);
        } else if (nearWp != null) {
            boolean locked = nearWp.requiresUnlock && nearWp.targetMap != null && !st.unlockedMaps.contains(nearWp.targetMap);
            String wpName = Loc.waypointName(nearWp.label);
            if (locked) prompt = Loc.t("Sealed by Frost-Weir — ", "ถูกปิดผนึกด้วยประตูน้ำแข็ง — ") + wpName;
            else if (nearWp.label.contains("(ENTER)")) prompt = Loc.t("Enter ", "เข้าไปใน ") + wpName;
            else if (nearWp.label.contains("(EXIT)")) prompt = Loc.t("Step Outside to ", "ออกไปข้างนอก: ") + wpName;
            else prompt = Loc.t("Travel to ", "เดินทางไปยัง ") + wpName;
        }
        if (prompt != null) {
            g2.setFont(Theme.BODY);
            String full = "[Z / ENTER]  " + prompt;
            int pw = g2.getFontMetrics().stringWidth(full) + 64;
            int px = (w - pw) / 2;
            int py = h - 88;
            Polygon pill = new Polygon(
                new int[]{px + 14, px + pw - 14, px + pw, px + pw - 14, px + 14, px},
                new int[]{py, py, py + 18, py + 36, py + 36, py + 18}, 6);
            g2.setColor(new Color(16, 14, 12, 234));
            g2.fillPolygon(pill);
            g2.setColor(Theme.GOLD);
            g2.drawPolygon(pill);
            g2.setColor(Theme.IVORY);
            g2.drawString(full, px + 32, py + 24);
        }

        // Bottom guide strip (hidden during Dialogue/Menu overlays)
        if (arrivalTimer >= 0f) {
            g2.setPaint(new GradientPaint(0, h - 38, new Color(12, 11, 10, 0), 0, h, new Color(12, 11, 10, 218)));
            g2.fillRect(0, h - 38, w, 38);
            g2.setFont(Theme.BODY_SM);
            g2.setColor(Theme.PARCHMENT);
            g2.drawString(Loc.t(
                "[WASD] Move   [Z / ENTER] Interact   [X] Menu   [M] Map   [L] EN/ไทย   [F11] Fullscreen   [V] Audio: " + (muted ? "Off" : "On"),
                "[WASD] เดิน   [Z / ENTER] สำรวจ/คุย   [X] เมนู   [M] แผนที่   [L] ภาษา   [F11] เต็มจอ   [V] เสียง: " + (muted ? "ปิด" : "เปิด")),
                24, h - 12);
        }
    }

    /**
     * 2-Step Medieval Octopath Menu:
     *  - Left column shows sections; press [Z / ENTER] to enter the center panel!
     *  - Center panel lights up with antique-brass corner brackets when focused; [X / ESC] backs out!
     */
    public void drawStatusOverlay(Graphics2D g2, int w, int h, Player p, StoryState st,
                                  Difficulty diff, MapId currentMap, SpriteAtlas atlas, float timeSec,
                                  boolean fullscreen, boolean muted, String menuToast) {
        Theme.drawParchmentBackdrop(g2, w, h, atlas.worldMapImg);

        // Top-left Medieval "Menu" Header + filigree stars
        g2.setPaint(new GradientPaint(0, 0, new Color(10, 9, 8, 246), 310, 0, new Color(10, 9, 8, 214)));
        g2.fillRect(0, 0, 326, 56);
        g2.setColor(Theme.GOLD_DIM);
        g2.drawLine(0, 56, 326, 56);
        g2.setFont(Theme.HEADER);
        g2.setColor(Theme.IVORY);
        g2.drawString(Loc.t("Menu", "เมนูหลัก"), 34, 38);
        Theme.drawStarRow(g2, 34, 70, 5, 32);

        int eligibleTier = st.resolvedBossCount() >= 3 ? 3 : (st.resolvedBossCount() >= 1 ? 2 : 1);
        boolean canPromote = eligibleTier > p.classTier;

        // Left Column: 7 Clean Medieval Tapered Ribbons
        String[] tabs = {
            Loc.t("World Map", "แผนที่โลก"),
            Loc.t("Journal", "สมุดบันทึก"),
            Loc.t("Status", "สถานะ"),
            Loc.t("Skills", "ทักษะ"),
            Loc.t("Promotion", "เลื่อนขั้น"),
            Loc.t("Save / Load", "บันทึก / โหลด"),
            Loc.t("Settings", "ตั้งค่า")
        };
        for (int i = 0; i < tabs.length; i++) {
            boolean sel = (menuTab == i);
            boolean dis = (i == 4 && !canPromote);
            int y = 92 + i * 56;
            drawOctoRibbon(g2, 0, y, 294, 46, tabs[i],
                (i == 4 && canPromote) ? Loc.t("Ready!", "พร้อมแล้ว!") : "", sel, !inSubPanel && sel, dis);
        }

        // Center Full-Height Medieval Smoky Column (glows brass when entered!)
        int cx = 342, cw = 576;
        Theme.drawMedievalPanel(g2, cx, 12, cw, h - 68, inSubPanel);

        switch (menuTab) {
            case 0 -> drawWorldMapTab(g2, cx, cw, st, currentMap);
            case 1 -> drawJournalTab(g2, cx, cw, st);
            case 3 -> drawSkillsTab(g2, cx, cw, p);
            case 4 -> drawPromotionTab(g2, cx, cw, p, canPromote, eligibleTier);
            case 5 -> drawSaveLoadTab(g2, cx, cw, menuToast);
            case 6 -> drawSettingsTab(g2, cx, cw, fullscreen, muted);
            default -> drawStatusTab(g2, cx, cw, p, diff, atlas, timeSec);
        }

        // Open Right Third: Airy parchment map + framed Medieval Bram Vitals Card
        int rx = 950, rw = 304;
        Theme.drawMedievalPanel(g2, rx, h - 240, rw, 168, false);
        BufferedImage sp = atlas.playerIdleDown[((int) (timeSec * 5)) % atlas.playerIdleDown.length];
        Theme.drawCharVitals(g2, rx + 14, h - 224, rw - 28, sp, Loc.t(p.name, "บราม"),
            Loc.classTierTitle(p.playerClass, p.classTier, p.isForceRoute()),
            p.stats.level, p.stats.hp, p.stats.maxHp, p.stats.sp, p.stats.maxSp, p.calm);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.GOLD);
        g2.drawString(Loc.t("Ward Keys: ", "กุญแจเขตแดน: ") + st.wardKeysHeld() + " / 3   ·   "
            + Loc.t("Tonics: ", "ยาแก้ไข้: ") + p.salves, rx + 18, h - 88);

        // Crystal-Clear Bottom Controls Strip (tells you exact key for current focus!)
        g2.setColor(Theme.GLASS_HEADER);
        g2.fillRect(0, h - 44, w, 44);
        Theme.drawOctoDivider(g2, 24, h - 44, w - 48, Theme.GOLD_DIM);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.IVORY);
        String hint = inSubPanel
            ? Loc.t("Inside " + tabs[menuTab] + ":   [W / S] Move   [Z / ENTER] Choose   [X / ESC] Back to Menu",
                    "ในหน้า " + tabs[menuTab] + ":   [W / S] เลื่อน   [Z / ENTER] เลือก/สลับ   [X / ESC] กลับเมนูซ้าย")
            : Loc.t("Menu:   [W / S] Pick Section   [Z / ENTER] Open " + tabs[menuTab] + "   [X / ESC] Close Menu",
                    "เมนู:   [W / S] เลือกหมวด   [Z / ENTER] เปิด" + tabs[menuTab] + "   [X / ESC] ปิดเมนู");
        g2.drawString(hint, 34, h - 16);
    }

    private void drawOctoRibbon(Graphics2D g2, int x, int y, int w, int h,
                                String label, String tag, boolean selected, boolean showHand, boolean disabled) {
        int tip = 22;
        Polygon ribbon = new Polygon(
            new int[]{x, x + w - tip, x + w, x + w - tip, x},
            new int[]{y, y, y + h / 2, y + h, y + h}, 5);

        if (selected) {
            Color cL = showHand ? new Color(24, 46, 98, 240) : new Color(28, 25, 21, 240);
            Color cR = showHand ? new Color(56, 90, 152, 224) : new Color(46, 40, 32, 226);
            g2.setPaint(new GradientPaint(x, y, cL, x + w, y, cR));
            g2.fillPolygon(ribbon);
            g2.setColor(showHand ? Theme.GOLD : Theme.HAIRLINE_BRIGHT);
            g2.drawPolygon(ribbon);
            int dx = x + w + 8, dy = y + h / 2;
            g2.setColor(showHand ? Theme.GOLD : Theme.IVORY);
            g2.drawPolygon(new int[]{dx, dx + 5, dx, dx - 5}, new int[]{dy - 5, dy, dy + 5, dy}, 4);
        } else {
            g2.setPaint(new GradientPaint(x, y, new Color(18, 16, 14, 212), x + w, y, new Color(30, 26, 22, 170)));
            g2.fillPolygon(ribbon);
            g2.setColor(new Color(210, 198, 175, 42));
            g2.drawPolygon(ribbon);
        }

        if (showHand) Theme.drawHandCursor(g2, x + 10, y + h / 2);

        g2.setFont(Theme.BODY);
        g2.setColor(disabled ? new Color(128, 120, 110) : (selected ? Theme.IVORY : Theme.PARCHMENT));
        g2.drawString(label, x + 36, y + h / 2 + 6);

        if (tag != null && !tag.isEmpty()) {
            g2.setFont(Theme.NUM_SM);
            int tw = g2.getFontMetrics().stringWidth(tag);
            g2.setColor(Theme.GOLD);
            g2.drawString(tag, x + w - tip - tw - 12, y + h / 2 + 5);
        }
    }

    private void drawColumnHeader(Graphics2D g2, int cx, int cw, String title, String subHeader) {
        g2.setFont(Theme.HEADER);
        g2.setColor(Theme.IVORY);
        g2.drawString(title, cx + 28, 60);

        g2.setColor(new Color(8, 7, 6, 235));
        g2.fillRect(cx + 4, 76, cw - 8, 28);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.GOLD);
        g2.drawString(subHeader, cx + 28, 95);
    }

    private void drawSilverHighlightRow(Graphics2D g2, int x, int y, int w, int h, String left, String right, boolean selected, boolean disabled) {
        if (selected) {
            g2.setPaint(new GradientPaint(x, y, new Color(138, 134, 124, 190), x + w, y, new Color(218, 212, 196, 222)));
            g2.fillRect(x, y, w, h);
            g2.setColor(Theme.GOLD);
            g2.drawLine(x, y, x + w, y);
            g2.drawLine(x, y + h, x + w, y + h);
            Theme.drawHandCursor(g2, x - 18, y + h / 2);
        } else {
            g2.setColor(new Color(220, 210, 190, 28));
            g2.drawLine(x + 8, y + h, x + w - 8, y + h);
        }
        g2.setFont(Theme.BODY);
        g2.setColor(disabled ? new Color(120, 114, 106) : (selected ? Theme.INK_BG : Theme.PARCHMENT));
        g2.drawString(left, x + 22, y + h / 2 + 6);
        if (right != null && !right.isEmpty()) {
            g2.setFont(Theme.NUM_SM);
            int rw = g2.getFontMetrics().stringWidth(right);
            g2.setColor(disabled ? new Color(110, 104, 96) : (selected ? Theme.INK_BG : Theme.GOLD));
            g2.drawString(right, x + w - rw - 16, y + h / 2 + 5);
        }
    }

    private void drawWorldMapTab(Graphics2D g2, int cx, int cw, StoryState st, MapId currentMap) {
        drawColumnHeader(g2, cx, cw, Loc.t("World Map", "แผนที่โลก"),
            Loc.t("Fast Travel Between Unlocked Places", "เดินทางด่วนไปยังพื้นที่ที่ปลดล็อกแล้ว"));
        int y = 124;
        for (int i = 0; i < WorldMapData.ORDERED_NODES.size(); i++) {
            MapId m = WorldMapData.ORDERED_NODES.get(i);
            boolean open = st.unlockedMaps.contains(m);
            String tag = !open ? Loc.t("Sealed", "ปิดผนึก")
                : (m == currentMap ? Loc.t("You Are Here", "อยู่ที่นี่") : Loc.t("Fast Travel", "เดินทางด่วน"));
            drawSilverHighlightRow(g2, cx + 20, y, cw - 40, 44, Loc.mapTitle(m), tag, inSubPanel && subCursor == i, !open);
            y += 52;
        }
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.TAUPE);
        Theme.drawWrappedText(g2,
            inSubPanel ? Loc.t("Press [Z / ENTER] to travel right to the highlighted region, or [M] anytime for the painted Valley Map.",
                               "กด [Z / ENTER] เพื่อวาร์ปไปยังพื้นที่ที่เลือกทันที หรือกด [M] เปิดแผนที่ภาพเต็มได้ทุกเมื่อ")
                       : Loc.t("Press [Z / ENTER] to pick a region for fast travel.",
                               "กด [Z / ENTER] เพื่อเข้าไปเลือกพื้นที่เดินทางด่วน"),
            cx + 28, 466, cw - 56, 22);
    }

    private void drawJournalTab(Graphics2D g2, int cx, int cw, StoryState st) {
        drawColumnHeader(g2, cx, cw, Loc.t("Journal", "สมุดบันทึก"),
            Loc.t("The Ledger of Veyr  ·  Ward Keys: ", "บันทึกบัญชีแห่งเวียร์  ·  กุญแจเขตแดน: ") + st.wardKeysHeld() + " / 3");
        g2.setFont(Theme.BODY);
        g2.setColor(Theme.GOLD);
        g2.drawString(Loc.t("Current Goal (Act " + st.act + ")", "เป้าหมายปัจจุบัน (องก์ที่ " + st.act + ")"), cx + 28, 138);
        g2.setColor(Theme.IVORY);
        Theme.drawWrappedText(g2, Loc.objective(st), cx + 28, 166, cw - 56, 24);

        g2.setColor(new Color(8, 7, 6, 220));
        g2.fillRect(cx + 4, 226, cw - 8, 26);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.TAUPE);
        g2.drawString(Loc.t("Wardens & Keyholders", "ผู้คุมเขตแดนและผู้ถือกุญแจ"), cx + 28, 244);

        String[][] rows = {
            {"voss", Loc.t("Voss — Frozen Gorge Bridge (Key #1)", "วอสส์ — สะพานหุบเขาน้ำแข็ง (กุญแจ #1)")},
            {"marta", Loc.t("Marta — Veyr Granary Yard (Key #2)", "มาร์ตา — ลานยุ้งฉางเวียร์ (กุญแจ #2)")},
            {"dain", Loc.t("Capt. Dain — Veyr Old Barracks (Key #3)", "กัปตันเดน — ค่ายทหารเก่าเวียร์ (กุญแจ #3)")},
            {"soren", Loc.t("Soren — The Sluice Bridge", "โซเรน — สะพานประตูน้ำแข็ง")}
        };
        int y = 276;
        for (String[] r : rows) {
            StoryState.BossOutcome o = st.bossOutcomes.getOrDefault(r[0], StoryState.BossOutcome.UNRESOLVED);
            g2.setFont(Theme.BODY_SM);
            g2.setColor(Theme.PARCHMENT);
            g2.drawString(r[1], cx + 28, y);
            String stLbl = o == StoryState.BossOutcome.SPARED ? Loc.t("Spared", "ไว้ชีวิต")
                : (o == StoryState.BossOutcome.KILLED ? Loc.t("Felled", "สังหาร") : Loc.t("Unmet", "ยังไม่พบ"));
            g2.setColor(o == StoryState.BossOutcome.SPARED ? Theme.HP_BAR : (o == StoryState.BossOutcome.KILLED ? Theme.WEAK_RED : Theme.TAUPE));
            g2.drawString(stLbl, cx + cw - 110, y);
            y += 28;
        }

        g2.setColor(new Color(8, 7, 6, 220));
        g2.fillRect(cx + 4, 398, cw - 8, 26);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.TAUPE);
        g2.drawString(Loc.t("Clues Found (" + st.journalClues.size() + ")", "เบาะแสที่พบ (" + st.journalClues.size() + ")"), cx + 28, 416);

        int clY = 446;
        if (st.journalClues.isEmpty()) {
            g2.setFont(Theme.BODY_SM);
            g2.setColor(Theme.TAUPE);
            Theme.drawWrappedText(g2, Loc.t("Inspect glowing golden sparks in towns to uncover clues about Hana, Veyr, and Kalt.",
                                            "ลองสำรวจจุดประกายแสงสีทองในเมือง เพื่อเก็บเบาะแสเกี่ยวกับฮานะ เวียร์ และคาลท์"),
                cx + 28, clY, cw - 56, 22);
        } else {
            int n = 0;
            for (Map.Entry<String, String> e : st.journalClues.entrySet()) {
                if (n++ >= 4) break;
                g2.setFont(Theme.BODY_SM);
                g2.setColor(Theme.PARCHMENT);
                Theme.drawWrappedText(g2, "· " + Loc.clueJournal(e.getKey(), e.getValue()), cx + 28, clY, cw - 56, 20);
                clY += 44;
            }
        }
    }

    private void drawStatusTab(Graphics2D g2, int cx, int cw, Player p, Difficulty diff, SpriteAtlas atlas, float timeSec) {
        drawColumnHeader(g2, cx, cw, Loc.t("Status", "สถานะ"), Loc.t("Traveler Profile & Attributes", "ข้อมูลนักเดินทางและค่าพลัง"));

        BufferedImage sp = atlas.playerIdleDown[((int) (timeSec * 5)) % atlas.playerIdleDown.length];
        g2.drawImage(sp, cx + 24, 118, 86, 86, null);

        g2.setFont(Theme.HEADER);
        g2.setColor(Theme.IVORY);
        g2.drawString(Loc.t(p.name, "บราม"), cx + 120, 148);
        g2.setFont(Theme.BODY);
        g2.setColor(Theme.GOLD);
        g2.drawString(Loc.classTierTitle(p.playerClass, p.classTier, p.isForceRoute()) + "  ·  Lv. " + p.stats.level, cx + 120, 178);
        g2.setFont(Theme.NUM_SM);
        g2.setColor(Theme.TAUPE);
        g2.drawString(Loc.t("Next Level: ", "เลเวลถัดไป: ") + (p.stats.nextLevelXp - p.stats.xp) + " EXP   |   "
            + Loc.t("Difficulty: ", "ความยาก: ") + Loc.diffLabel(diff), cx + 120, 202);

        Theme.drawOctoDivider(g2, cx + 24, 220, cw - 48, Theme.HAIRLINE);

        drawStatRow(g2, cx + 30, 258, "hp", Loc.t("Max. HP", "พลังชีวิต"), String.valueOf(p.stats.maxHp));
        drawStatRow(g2, cx + 308, 258, "sp", Loc.t("Max. SP", "พลังทักษะ"), String.valueOf(p.stats.maxSp));
        drawStatRow(g2, cx + 30, 294, "atk", Loc.t("Phys. Atk", "พลังโจมตี"), String.valueOf(p.stats.atk));
        drawStatRow(g2, cx + 308, 294, "def", Loc.t("Phys. Def", "พลังป้องกัน"), String.valueOf(p.stats.def));
        drawStatRow(g2, cx + 30, 330, "spd", Loc.t("Speed", "ความเร็ว"), String.valueOf(p.stats.spd));
        drawStatRow(g2, cx + 308, 330, "emp", Loc.t("Empathy", "เข้าใจใจคน"), String.valueOf(p.stats.emp));

        g2.setColor(new Color(8, 7, 6, 220));
        g2.fillRect(cx + 4, 362, cw - 8, 26);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.TAUPE);
        g2.drawString(Loc.t("How To Play & Farm XP", "วิธีเล่นและฟาร์มเลเวล"), cx + 28, 380);

        g2.setFont(Theme.BODY);
        g2.setColor(Theme.GOLD);
        g2.drawString(Loc.t("Calm: ", "ใจนิ่ง: ") + p.calm + " / 100   ("
            + (p.isForceRoute() ? Loc.t("Cold Blade", "คมดาบเย็นชา") : Loc.t("Open Hands", "มือเปล่าเปิดใจ")) + ")", cx + 28, 416);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.PARCHMENT);
        Theme.drawWrappedText(g2,
            Loc.t("Walk into wild Tall Grass or Frost-Brush outside town to fight wild raiders and farm XP safely before bosses. Touch any glowing open Ledger stone to heal & save.",
                  "เดินเข้าพงหญ้าสูงหรือพุ่มหิมะนอกเมืองเพื่อสู้กับโจรป่าเก็บ EXP ก่อนเจอบอสได้ แตะแท่นสมุดบันทึกที่ส่องแสงเพื่อฮีลเต็มและเซฟเกม"),
            cx + 28, 448, cw - 56, 22);
        g2.setColor(Theme.TAUPE);
        g2.drawString(Loc.t("Fever-Bark Tonics: ", "ยาแก้ไข้: ") + p.salves
            + Loc.t("   ·   Lives Taken: ", "   ·   สังหารไปแล้ว: ") + p.killCount
            + Loc.t("   ·   Vocation Tier: ", "   ·   ขั้นอาชีพ: ") + p.classTier + " / 3", cx + 28, 534);
    }

    private void drawSkillsTab(Graphics2D g2, int cx, int cw, Player p) {
        drawColumnHeader(g2, cx, cw, Loc.t("Skills", "ทักษะ"),
            Loc.t("Hit WEAK icons in battle to crack enemy Guard & raise damage!",
                  "ซัดให้ตรงไอคอนจุดอ่อนในฉากสู้ เพื่อเจาะการ์ดและทำดาเมจหนัก!"));
        List<Skill> skills = Skill.forPlayer(p.playerClass, p.classTier, p.isForceRoute());
        for (int i = 0; i < skills.size(); i++) {
            Skill s = skills.get(i);
            int sy = 122 + i * 76;
            boolean sel = inSubPanel && subCursor == i;
            if (sel) {
                g2.setColor(new Color(223, 193, 123, 38));
                g2.fillRect(cx + 16, sy - 6, cw - 32, 68);
                Theme.drawHandCursor(g2, cx + 2, sy + 20);
            }
            Theme.drawIcon(g2, cx + 28, sy + 6, Theme.iconForType(s.type), Theme.GOLD);
            g2.setFont(Theme.BODY);
            g2.setColor(Theme.IVORY);
            g2.drawString(Loc.skillName(s.id, s.name), cx + 54, sy + 18);
            g2.setFont(Theme.NUM_SM);
            g2.setColor(Theme.SP_BAR);
            String spTag = Loc.dmgLabel(s.type) + " · " + s.spCost + " SP";
            int tw = g2.getFontMetrics().stringWidth(spTag);
            g2.drawString(spTag, cx + cw - tw - 28, sy + 18);
            g2.setFont(Theme.BODY_SM);
            g2.setColor(Theme.PARCHMENT);
            Theme.drawWrappedText(g2, Loc.skillDesc(s.id, s.desc), cx + 54, sy + 42, cw - 82, 20);
            g2.setColor(new Color(220, 210, 190, 28));
            g2.drawLine(cx + 24, sy + 66, cx + cw - 24, sy + 66);
        }
    }

    private void drawPromotionTab(Graphics2D g2, int cx, int cw, Player p, boolean canPromote, int eligibleTier) {
        drawColumnHeader(g2, cx, cw, Loc.t("Vocation Promotion", "เลื่อนขั้นสายอาชีพ"),
            Loc.t("Strengthen Bram After Clearing Wardens", "ปลดล็อกขั้นใหม่หลังผ่านด่านผู้คุมเขตแดน"));
        g2.setFont(Theme.BODY);
        g2.setColor(Theme.IVORY);
        g2.drawString(Loc.t("Current:  ", "ปัจจุบัน:  ") + Loc.classTierTitle(p.playerClass, p.classTier, p.isForceRoute())
            + "  (" + Loc.t("Tier ", "ขั้น ") + p.classTier + " / 3)", cx + 28, 148);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.PARCHMENT);
        g2.drawString(Loc.t("Path:  ", "สายพัฒนา:  ") + Loc.className(p.playerClass) + " > "
            + Loc.classTierTitle(p.playerClass, 2, false) + " > "
            + Loc.classTierTitle(p.playerClass, 3, p.isForceRoute()), cx + 28, 182);

        if (canPromote) {
            drawSilverHighlightRow(g2, cx + 20, 224, cw - 40, 48,
                Loc.t("Promote to ", "เลื่อนขั้นเป็น ") + Loc.classTierTitle(p.playerClass, eligibleTier, p.isForceRoute()),
                inSubPanel ? Loc.t("Press [Z / ENTER]", "กด [Z / ENTER]") : Loc.t("Open to Confirm", "เปิดเพื่อยืนยัน"), inSubPanel, false);
        } else {
            g2.setFont(Theme.BODY_SM);
            g2.setColor(Theme.TAUPE);
            Theme.drawWrappedText(g2,
                Loc.t("Resolve Warden encounters (Voss, Marta, Capt. Dain — by Mercy or Force) to unlock Tier 2 & Tier 3 vocation promotions.",
                      "ผ่านการเผชิญหน้ากับผู้คุมเขตแดน (วอสส์ มาร์ตา กัปตันเดน — จะด้วยเมตตาหรือกำลังก็ได้) เพื่อปลดล็อกการเลื่อนขั้นระดับ 2 และ 3"),
                cx + 28, 240, cw - 56, 24);
        }
    }

    private void drawSaveLoadTab(Graphics2D g2, int cx, int cw, String menuToast) {
        drawColumnHeader(g2, cx, cw, Loc.t("Save / Load Journal", "บันทึก / โหลดการเดินทาง"),
            Loc.t("Record or Restore Your Journey", "จดบันทึกหรือโหลดการเดินทางล่าสุด"));
        boolean has = SaveManager.hasSave();
        drawSilverHighlightRow(g2, cx + 20, 128, cw - 40, 48,
            Loc.t("Save Journey Now", "บันทึกการเดินทางตอนนี้"), Loc.t("Write Ledger", "เขียนสมุด"), inSubPanel && subCursor == 0, false);
        drawSilverHighlightRow(g2, cx + 20, 190, cw - 40, 48,
            Loc.t("Load Last Saved Journey", "โหลดบันทึกล่าสุด"),
            has ? Loc.t("Available", "พร้อมโหลด") : Loc.t("Empty", "ว่างเปล่า"), inSubPanel && subCursor == 1, !has);

        g2.setColor(new Color(8, 7, 6, 220));
        g2.fillRect(cx + 4, 274, cw - 8, 26);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.TAUPE);
        g2.drawString(Loc.t("Recorded Journal Entry", "ข้อมูลที่บันทึกล่าสุด"), cx + 28, 292);

        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.GOLD);
        Theme.drawWrappedText(g2, SaveManager.peekSummary(), cx + 28, 326, cw - 56, 24);

        g2.setColor(Theme.PARCHMENT);
        Theme.drawWrappedText(g2,
            Loc.t("Tip: You can also touch any glowing open Ledger pedestal in towns or passes to Save & fully restore HP and SP.",
                  "เคล็ดลับ: แตะแท่นสมุดบันทึกที่ส่องแสงในเมืองหรือตามช่องเขาเพื่อเซฟเกมพร้อมฟื้น HP/SP เต็มได้ทันที"),
            cx + 28, 386, cw - 56, 22);

        if (menuToast != null && !menuToast.isEmpty()) {
            g2.setFont(Theme.SUBHEADER);
            g2.setColor(Theme.HP_BAR);
            g2.drawString(menuToast, cx + 28, 470);
        }
    }

    private void drawSettingsTab(Graphics2D g2, int cx, int cw, boolean fullscreen, boolean muted) {
        drawColumnHeader(g2, cx, cw, Loc.t("Settings", "ตั้งค่า"),
            Loc.t("Display, Audio, Accessibility & Language", "หน้าจอ เสียง การเคลื่อนไหว และภาษา"));
        String[][] rows = {
            {Loc.t("Display Mode  (F11)", "โหมดหน้าจอ  (F11)"),
                fullscreen ? Loc.t("Fullscreen", "เต็มจอ") : Loc.t("Windowed 1280x720", "หน้าต่าง 1280x720")},
            {Loc.t("Chamber OST & Audio  (V)", "ดนตรีประกอบและเสียง  (V)"),
                muted ? Loc.t("Muted", "ปิดเสียง") : Loc.t("Active", "เปิดเสียง")},
            {Loc.t("Reduced Motion  (R)", "ลดแรงสั่นหน้าจอ  (R)"),
                SpringValue.reducedMotion ? Loc.t("Enabled", "เปิดใช้งาน") : Loc.t("Standard", "ปกติ")},
            {Loc.t("Language / ภาษา  (L)", "ภาษา / Language  (L)"),
                Loc.isThai() ? "ไทย (TH)" : "English (EN)"}
        };
        for (int i = 0; i < rows.length; i++) {
            drawSilverHighlightRow(g2, cx + 20, 128 + i * 58, cw - 40, 46, rows[i][0], rows[i][1], inSubPanel && subCursor == i, false);
        }
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.TAUPE);
        Theme.drawWrappedText(g2,
            inSubPanel ? Loc.t("Use [W / S] to pick a setting and press [Z / ENTER] to toggle it. Press [X] to go back to the left menu.",
                               "กด [W / S] เลือกรายการแล้วกด [Z / ENTER] เพื่อสลับค่าทันที กด [X] กลับเมนูฝั่งซ้าย")
                       : Loc.t("Press [Z / ENTER] to enter Settings, then [W / S] to pick what to change (including EN / ไทย language).",
                               "กด [Z / ENTER] เข้ามาตั้งค่า แล้วกด [W / S] เลือกรายการ (เปลี่ยนภาษา ไทย / English ได้ทันที)"),
            cx + 28, 392, cw - 56, 24);
    }

    private void drawStatRow(Graphics2D g2, int x, int y, String icon, String label, String val) {
        Theme.drawIcon(g2, x, y - 12, icon, Theme.PARCHMENT);
        g2.setFont(Theme.BODY);
        g2.setColor(Theme.PARCHMENT);
        g2.drawString(label, x + 22, y);
        g2.setFont(Theme.NUM);
        int vw = g2.getFontMetrics().stringWidth(val);
        g2.setColor(Theme.IVORY);
        g2.drawString(val, x + 230 - vw, y);
    }

    public void drawEnding(Graphics2D g2, int w, int h, EndingType ending, Player p, SpriteAtlas atlas) {
        Theme.drawParchmentBackdrop(g2, w, h, atlas.worldMapImg);
        int cx = 160, cy = 82, cw = w - 320, ch = 556;
        Theme.drawMedievalPanel(g2, cx, cy, cw, ch, true);

        String sub = Loc.endingSubtitle(ending);
        String title = Loc.endingTitle(ending);
        String epi = Loc.endingEpilogue(ending);

        g2.setFont(Theme.BODY_SM);
        int sw = g2.getFontMetrics().stringWidth(sub);
        g2.setColor(Theme.GOLD);
        g2.drawString(sub, (w - sw) / 2, cy + 54);

        g2.setFont(Theme.TITLE_LG);
        int tw = g2.getFontMetrics().stringWidth(title);
        g2.setColor(Theme.IVORY);
        g2.drawString(title, (w - tw) / 2, cy + 110);
        Theme.drawOctoDivider(g2, cx + 80, cy + 134, cw - 160, Theme.GOLD);

        g2.setFont(Theme.BODY);
        g2.setColor(Theme.PARCHMENT);
        Theme.drawWrappedText(g2, epi, cx + 68, cy + 186, cw - 136, 30);

        Theme.drawOctoDivider(g2, cx + 80, cy + 434, cw - 160, Theme.HAIRLINE);
        g2.setFont(Theme.NUM);
        String stats = Loc.t("Final Vocation: ", "สายอาชีพสุดท้าย: ")
            + Loc.classTierTitle(p.playerClass, p.classTier, p.isForceRoute())
            + Loc.t("   ·   Calm: ", "   ·   ใจนิ่ง: ") + p.calm
            + Loc.t("   ·   Lives Taken: ", "   ·   สังหาร: ") + p.killCount;
        int stw = g2.getFontMetrics().stringWidth(stats);
        g2.setColor(Theme.GOLD);
        g2.drawString(stats, (w - stw) / 2, cy + 474);

        g2.setFont(Theme.BODY_SM);
        String cont = Loc.t("[Z / ENTER / SPACE] Return to Title Screen", "[Z / ENTER / SPACE] กลับสู่หน้าหลัก");
        int cow = g2.getFontMetrics().stringWidth(cont);
        g2.setColor(Theme.IVORY);
        g2.drawString(cont, (w - cow) / 2, cy + 522);
    }
}
