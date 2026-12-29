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
            case 6 -> 3; // Display, Audio, Motion
            default -> 0;
        };
    }

    public void drawOverworldHud(Graphics2D g2, int w, int h, GameMap map, Player p,
                                 Difficulty diff, StoryState st, Waypoint nearWp,
                                 GameMap.SavePoint nearSave, NPC nearNpc,
                                 GameMap.WorldClue nearClue, boolean inWildBrush,
                                 String toastText, float toastTimer,
                                 SpriteAtlas atlas, float timeSec, float arrivalTimer, boolean muted) {
        // Top-left medieval location banner & plain-English current goal
        g2.setPaint(new GradientPaint(0, 0, new Color(14, 12, 11, 218), 680, 0, new Color(14, 12, 11, 0)));
        g2.fillRect(0, 0, 680, 82);
        g2.setFont(Theme.HEADER);
        g2.setColor(Theme.IVORY);
        g2.drawString(map.id.title, 26, 34);
        Theme.drawOctoDivider(g2, 22, 42, 346, Theme.GOLD_DIM);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.GOLD);
        String goalShort = st.currentObjective();
        if (goalShort.length() > 74) goalShort = goalShort.substring(0, 71) + "...";
        g2.drawString(goalShort, 26, 64);

        // Top-right sleek medieval Vitals Card
        int rx = w - 314;
        g2.setPaint(new GradientPaint(rx - 20, 0, new Color(14, 12, 11, 0), rx + 40, 0, new Color(14, 12, 11, 220)));
        g2.fillRect(rx - 20, 0, 334, 124);
        BufferedImage sp = atlas.playerIdleDown[((int) (timeSec * 4.5)) % atlas.playerIdleDown.length];
        Theme.drawCharVitals(g2, rx + 8, 14, 286, sp, p.name, p.currentClassTitle(),
            p.stats.level, p.stats.hp, p.stats.maxHp, p.stats.sp, p.stats.maxSp, p.calm);

        // Clear Wild Grass / Frost-Brush indicator when walking in XP farming fields
        if (inWildBrush && arrivalTimer >= 0f) {
            String warn = map.id.alpine ? "Wild Frost-Brush — Monsters Hide Here (Farm XP)"
                                        : "Wild Tall Grass — Monsters Hide Here (Farm XP)";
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
            g2.fillRect(260, 86, w - 520, 68);
            Theme.drawOctoDivider(g2, 250, 86, w - 500, new Color(223, 193, 123, ta));
            Theme.drawOctoDivider(g2, 250, 154, w - 500, new Color(218, 208, 188, a / 2));

            g2.setFont(Theme.SUBHEADER);
            int tw = g2.getFontMetrics().stringWidth(map.id.title);
            g2.setColor(new Color(223, 193, 123, ta));
            g2.drawString(map.id.title, (w - tw) / 2, 112);

            g2.setFont(Theme.BODY_SM);
            int lw = g2.getFontMetrics().stringWidth(map.atmosphericLine);
            g2.setColor(new Color(245, 239, 226, ta));
            g2.drawString(map.atmosphericLine, (w - lw) / 2, 138);
        }

        // Contextual floating interaction prompt ([Z / ENTER / SPACE])
        String prompt = null;
        if (nearNpc != null) {
            prompt = "Talk to " + nearNpc.name;
        } else if (nearSave != null) {
            prompt = "Save & Rest at " + nearSave.label;
        } else if (nearClue != null) {
            prompt = "Inspect " + nearClue.title;
        } else if (nearWp != null) {
            boolean locked = nearWp.requiresUnlock && nearWp.targetMap != null && !st.unlockedMaps.contains(nearWp.targetMap);
            if (locked) prompt = "Sealed by Frost-Weir — " + nearWp.label;
            else if (nearWp.label.contains("(ENTER)")) prompt = "Enter " + nearWp.label.replace(" (ENTER)", "");
            else if (nearWp.label.contains("(EXIT)")) prompt = "Step Outside to " + nearWp.label.replace(" (EXIT)", "");
            else prompt = "Travel to " + nearWp.label;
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
            g2.drawString("[WASD] Move   [Z / ENTER] Interact   [X] Menu   [M] Map   [F11] Fullscreen   [V] Audio: " + (muted ? "Off" : "On"), 24, h - 12);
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
        g2.drawString("Menu", 34, 38);
        Theme.drawStarRow(g2, 34, 70, 5, 32);

        int eligibleTier = st.resolvedBossCount() >= 3 ? 3 : (st.resolvedBossCount() >= 1 ? 2 : 1);
        boolean canPromote = eligibleTier > p.classTier;

        // Left Column: 7 Clean Medieval Tapered Ribbons
        String[] tabs = {"World Map", "Journal", "Status", "Skills", "Promotion", "Save / Load", "Settings"};
        for (int i = 0; i < tabs.length; i++) {
            boolean sel = (menuTab == i);
            boolean dis = (i == 4 && !canPromote);
            int y = 92 + i * 56;
            drawOctoRibbon(g2, 0, y, 294, 46, tabs[i],
                (i == 4 && canPromote) ? "Ready!" : "", sel, !inSubPanel && sel, dis);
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
        Theme.drawCharVitals(g2, rx + 14, h - 224, rw - 28, sp, p.name, p.currentClassTitle(),
            p.stats.level, p.stats.hp, p.stats.maxHp, p.stats.sp, p.stats.maxSp, p.calm);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.GOLD);
        g2.drawString("Ward Keys: " + st.wardKeysHeld() + " / 3   ·   Tonics: " + p.salves, rx + 18, h - 88);

        // Crystal-Clear Bottom Controls Strip (tells you exact key for current focus!)
        g2.setColor(Theme.GLASS_HEADER);
        g2.fillRect(0, h - 44, w, 44);
        Theme.drawOctoDivider(g2, 24, h - 44, w - 48, Theme.GOLD_DIM);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.IVORY);
        String hint = inSubPanel
            ? "Inside " + tabs[menuTab] + ":   [W / S] Move   [Z / ENTER] Choose   [X / ESC] Back to Menu"
            : "Menu:   [W / S] Pick Section   [Z / ENTER] Open " + tabs[menuTab] + "   [X / ESC] Close Menu";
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
        drawColumnHeader(g2, cx, cw, "World Map", "Fast Travel Between Unlocked Places");
        int y = 124;
        for (int i = 0; i < WorldMapData.ORDERED_NODES.size(); i++) {
            MapId m = WorldMapData.ORDERED_NODES.get(i);
            boolean open = st.unlockedMaps.contains(m);
            String tag = !open ? "Sealed" : (m == currentMap ? "You Are Here" : "Fast Travel");
            drawSilverHighlightRow(g2, cx + 20, y, cw - 40, 44, m.title, tag, inSubPanel && subCursor == i, !open);
            y += 52;
        }
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.TAUPE);
        Theme.drawWrappedText(g2,
            inSubPanel ? "Press [Z / ENTER] to travel right to the highlighted region, or [M] anytime for the painted Valley Map."
                       : "Press [Z / ENTER] to pick a region for fast travel.",
            cx + 28, 466, cw - 56, 22);
    }

    private void drawJournalTab(Graphics2D g2, int cx, int cw, StoryState st) {
        drawColumnHeader(g2, cx, cw, "Journal", "The Ledger of Veyr  ·  Ward Keys: " + st.wardKeysHeld() + " / 3");
        g2.setFont(Theme.BODY);
        g2.setColor(Theme.GOLD);
        g2.drawString("Current Goal (Act " + st.act + ")", cx + 28, 138);
        g2.setColor(Theme.IVORY);
        Theme.drawWrappedText(g2, st.currentObjective(), cx + 28, 166, cw - 56, 24);

        g2.setColor(new Color(8, 7, 6, 220));
        g2.fillRect(cx + 4, 226, cw - 8, 26);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.TAUPE);
        g2.drawString("Wardens & Keyholders", cx + 28, 244);

        String[][] rows = {{"voss", "Voss — Frozen Gorge Bridge (Key #1)"}, {"marta", "Marta — Veyr Granary Yard (Key #2)"},
                           {"dain", "Capt. Dain — Veyr Old Barracks (Key #3)"}, {"soren", "Soren — The Sluice Bridge"}};
        int y = 276;
        for (String[] r : rows) {
            StoryState.BossOutcome o = st.bossOutcomes.getOrDefault(r[0], StoryState.BossOutcome.UNRESOLVED);
            g2.setFont(Theme.BODY_SM);
            g2.setColor(Theme.PARCHMENT);
            g2.drawString(r[1], cx + 28, y);
            String stLbl = o == StoryState.BossOutcome.SPARED ? "Spared" : (o == StoryState.BossOutcome.KILLED ? "Felled" : "Unmet");
            g2.setColor(o == StoryState.BossOutcome.SPARED ? Theme.HP_BAR : (o == StoryState.BossOutcome.KILLED ? Theme.WEAK_RED : Theme.TAUPE));
            g2.drawString(stLbl, cx + cw - 110, y);
            y += 28;
        }

        g2.setColor(new Color(8, 7, 6, 220));
        g2.fillRect(cx + 4, 398, cw - 8, 26);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.TAUPE);
        g2.drawString("Clues Found (" + st.journalClues.size() + ")", cx + 28, 416);

        int clY = 446;
        if (st.journalClues.isEmpty()) {
            g2.setFont(Theme.BODY_SM);
            g2.setColor(Theme.TAUPE);
            Theme.drawWrappedText(g2, "Inspect glowing golden sparks in towns to uncover clues about Hana, Veyr, and Kalt.", cx + 28, clY, cw - 56, 22);
        } else {
            int n = 0;
            for (Map.Entry<String, String> e : st.journalClues.entrySet()) {
                if (n++ >= 4) break;
                g2.setFont(Theme.BODY_SM);
                g2.setColor(Theme.PARCHMENT);
                Theme.drawWrappedText(g2, "· " + e.getValue(), cx + 28, clY, cw - 56, 20);
                clY += 44;
            }
        }
    }

    private void drawStatusTab(Graphics2D g2, int cx, int cw, Player p, Difficulty diff, SpriteAtlas atlas, float timeSec) {
        drawColumnHeader(g2, cx, cw, "Status", "Traveler Profile & Attributes");

        BufferedImage sp = atlas.playerIdleDown[((int) (timeSec * 5)) % atlas.playerIdleDown.length];
        g2.drawImage(sp, cx + 24, 118, 86, 86, null);

        g2.setFont(Theme.HEADER);
        g2.setColor(Theme.IVORY);
        g2.drawString(p.name, cx + 120, 148);
        g2.setFont(Theme.BODY);
        g2.setColor(Theme.GOLD);
        g2.drawString(p.currentClassTitle() + "  ·  Lv. " + p.stats.level, cx + 120, 178);
        g2.setFont(Theme.NUM_SM);
        g2.setColor(Theme.TAUPE);
        g2.drawString("Next Level: " + (p.stats.nextLevelXp - p.stats.xp) + " EXP   |   Difficulty: " + diff.label, cx + 120, 202);

        Theme.drawOctoDivider(g2, cx + 24, 220, cw - 48, Theme.HAIRLINE);

        drawStatRow(g2, cx + 30, 258, "hp", "Max. HP", String.valueOf(p.stats.maxHp));
        drawStatRow(g2, cx + 308, 258, "sp", "Max. SP", String.valueOf(p.stats.maxSp));
        drawStatRow(g2, cx + 30, 294, "atk", "Phys. Atk", String.valueOf(p.stats.atk));
        drawStatRow(g2, cx + 308, 294, "def", "Phys. Def", String.valueOf(p.stats.def));
        drawStatRow(g2, cx + 30, 330, "spd", "Speed", String.valueOf(p.stats.spd));
        drawStatRow(g2, cx + 308, 330, "emp", "Empathy", String.valueOf(p.stats.emp));

        g2.setColor(new Color(8, 7, 6, 220));
        g2.fillRect(cx + 4, 362, cw - 8, 26);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.TAUPE);
        g2.drawString("How To Play & Farm XP", cx + 28, 380);

        g2.setFont(Theme.BODY);
        g2.setColor(Theme.GOLD);
        g2.drawString("Calm: " + p.calm + " / 100   (" + (p.isForceRoute() ? "Cold Blade" : "Open Hands") + ")", cx + 28, 416);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.PARCHMENT);
        Theme.drawWrappedText(g2,
            "Walk into wild Tall Grass or Frost-Brush outside town to fight wild raiders and farm XP safely before bosses. Touch any glowing open Ledger stone to heal & save.",
            cx + 28, 448, cw - 56, 22);
        g2.setColor(Theme.TAUPE);
        g2.drawString("Fever-Bark Tonics: " + p.salves + "   ·   Lives Taken: " + p.killCount + "   ·   Vocation Tier: " + p.classTier + " / 3", cx + 28, 534);
    }

    private void drawSkillsTab(Graphics2D g2, int cx, int cw, Player p) {
        drawColumnHeader(g2, cx, cw, "Skills", "Hit WEAK icons in battle to crack enemy Guard & raise damage!");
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
            g2.drawString(s.name, cx + 54, sy + 18);
            g2.setFont(Theme.NUM_SM);
            g2.setColor(Theme.SP_BAR);
            g2.drawString(s.type.label + " · " + s.spCost + " SP", cx + cw - 150, sy + 18);
            g2.setFont(Theme.BODY_SM);
            g2.setColor(Theme.PARCHMENT);
            Theme.drawWrappedText(g2, s.desc, cx + 54, sy + 42, cw - 82, 20);
            g2.setColor(new Color(220, 210, 190, 28));
            g2.drawLine(cx + 24, sy + 66, cx + cw - 24, sy + 66);
        }
    }

    private void drawPromotionTab(Graphics2D g2, int cx, int cw, Player p, boolean canPromote, int eligibleTier) {
        drawColumnHeader(g2, cx, cw, "Vocation Promotion", "Strengthen Bram After Clearing Wardens");
        g2.setFont(Theme.BODY);
        g2.setColor(Theme.IVORY);
        g2.drawString("Current:  " + p.currentClassTitle() + "  (Tier " + p.classTier + " / 3)", cx + 28, 148);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.PARCHMENT);
        g2.drawString("Path:  " + p.playerClass.displayName + "  >  " + p.playerClass.tier2Name + "  >  " +
            p.playerClass.titleForTier(3, p.isForceRoute()), cx + 28, 182);

        if (canPromote) {
            drawSilverHighlightRow(g2, cx + 20, 224, cw - 40, 48,
                "Promote to " + p.playerClass.titleForTier(eligibleTier, p.isForceRoute()),
                inSubPanel ? "Press [Z / ENTER]" : "Open to Confirm", inSubPanel, false);
        } else {
            g2.setFont(Theme.BODY_SM);
            g2.setColor(Theme.TAUPE);
            Theme.drawWrappedText(g2,
                "Resolve Warden encounters (Voss, Marta, Capt. Dain — by Mercy or Force) to unlock Tier 2 & Tier 3 vocation promotions.",
                cx + 28, 240, cw - 56, 24);
        }
    }

    private void drawSaveLoadTab(Graphics2D g2, int cx, int cw, String menuToast) {
        drawColumnHeader(g2, cx, cw, "Save / Load Journal", "Record or Restore Your Journey");
        boolean has = SaveManager.hasSave();
        drawSilverHighlightRow(g2, cx + 20, 128, cw - 40, 48, "Save Journey Now", "Write Ledger", inSubPanel && subCursor == 0, false);
        drawSilverHighlightRow(g2, cx + 20, 190, cw - 40, 48, "Load Last Saved Journey", has ? "Available" : "Empty", inSubPanel && subCursor == 1, !has);

        g2.setColor(new Color(8, 7, 6, 220));
        g2.fillRect(cx + 4, 274, cw - 8, 26);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.TAUPE);
        g2.drawString("Recorded Journal Entry", cx + 28, 292);

        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.GOLD);
        Theme.drawWrappedText(g2, SaveManager.peekSummary(), cx + 28, 326, cw - 56, 24);

        g2.setColor(Theme.PARCHMENT);
        Theme.drawWrappedText(g2,
            "Tip: You can also touch any glowing open Ledger pedestal in towns or passes to Save & fully restore HP and SP.",
            cx + 28, 386, cw - 56, 22);

        if (menuToast != null && !menuToast.isEmpty()) {
            g2.setFont(Theme.SUBHEADER);
            g2.setColor(Theme.HP_BAR);
            g2.drawString(menuToast, cx + 28, 470);
        }
    }

    private void drawSettingsTab(Graphics2D g2, int cx, int cw, boolean fullscreen, boolean muted) {
        drawColumnHeader(g2, cx, cw, "Settings", "Display, Audio & Accessibility");
        String[][] rows = {
            {"Display Mode  (F11)", fullscreen ? "Fullscreen" : "Windowed 1280x720"},
            {"Chamber OST & Audio  (V)", muted ? "Muted" : "Active"},
            {"Reduced Motion  (R)", SpringValue.reducedMotion ? "Enabled" : "Standard"}
        };
        for (int i = 0; i < rows.length; i++) {
            drawSilverHighlightRow(g2, cx + 20, 128 + i * 58, cw - 40, 46, rows[i][0], rows[i][1], inSubPanel && subCursor == i, false);
        }
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.TAUPE);
        Theme.drawWrappedText(g2,
            inSubPanel ? "Use [W / S] to pick a setting and press [Z / ENTER] to toggle it. Press [X] to go back to the left menu."
                       : "Press [Z / ENTER] to enter Settings, then [W / S] to pick what to change.",
            cx + 28, 336, cw - 56, 24);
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
        int cx = 180, cy = 92, cw = w - 360, ch = 532;
        Theme.drawMedievalPanel(g2, cx, cy, cw, ch, true);

        g2.setFont(Theme.BODY_SM);
        int sw = g2.getFontMetrics().stringWidth(ending.subtitle);
        g2.setColor(Theme.GOLD);
        g2.drawString(ending.subtitle, (w - sw) / 2, cy + 56);

        g2.setFont(Theme.TITLE_LG);
        int tw = g2.getFontMetrics().stringWidth(ending.title);
        g2.setColor(Theme.IVORY);
        g2.drawString(ending.title, (w - tw) / 2, cy + 114);
        Theme.drawOctoDivider(g2, cx + 80, cy + 138, cw - 160, Theme.GOLD);

        g2.setFont(Theme.BODY);
        g2.setColor(Theme.PARCHMENT);
        Theme.drawWrappedText(g2, ending.epilogue, cx + 72, cy + 194, cw - 144, 30);

        Theme.drawOctoDivider(g2, cx + 80, cy + 412, cw - 160, Theme.HAIRLINE);
        g2.setFont(Theme.NUM);
        String stats = "Final Vocation: " + p.currentClassTitle() + "   ·   Calm: " + p.calm + "   ·   Lives Taken: " + p.killCount;
        int stw = g2.getFontMetrics().stringWidth(stats);
        g2.setColor(Theme.GOLD);
        g2.drawString(stats, (w - stw) / 2, cy + 452);

        g2.setFont(Theme.BODY_SM);
        String cont = "[Z / ENTER / SPACE] Return to Title Screen";
        int cow = g2.getFontMetrics().stringWidth(cont);
        g2.setColor(Theme.IVORY);
        g2.drawString(cont, (w - cow) / 2, cy + 502);
    }
}
