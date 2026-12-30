package ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import story.Loc;
import story.StoryState;
import world.MapId;
import world.WorldMapData;

/**
 * Illustrated Octopath-style Valley World Map with warm parchment tone,
 * golden travel roads, ornate crest markers, and tapered ribbon travel list.
 */
public final class WorldMapUI {
    public int cursor = 0;

    public void syncToCurrent(MapId current) {
        int idx = WorldMapData.ORDERED_NODES.indexOf(current);
        if (idx >= 0) cursor = idx;
    }

    public MapId selectedMap() {
        return WorldMapData.ORDERED_NODES.get(cursor);
    }

    public void draw(Graphics2D g2, int w, int h, BufferedImage mapImg, MapId currentMap,
                     StoryState st, float timeSec) {
        g2.setColor(new Color(28, 23, 18));
        g2.fillRect(0, 0, w, h);

        // Full-bleed illustrated world map gently framed in warm sepia
        int mx = 28, my = 72, mw = 868, mh = 582;
        if (mapImg != null) {
            g2.drawImage(mapImg, mx, my, mw, mh, null);
            // Warm antique parchment tint so routes and pins harmonize with medieval art
            g2.setColor(new Color(52, 38, 22, 68));
            g2.fillRect(mx, my, mw, mh);
        }
        g2.setColor(Theme.GOLD_DIM);
        g2.drawRect(mx, my, mw, mh);
        g2.setColor(Theme.HAIRLINE);
        g2.drawRect(mx + 4, my + 4, mw - 8, mh - 8);

        // Top translucent header bar
        MapId sel = selectedMap();
        g2.setColor(Theme.GLASS_HEADER);
        g2.fillRect(0, 0, w, 62);
        Theme.drawOctoDivider(g2, 24, 62, w - 48, Theme.HAIRLINE);
        g2.setFont(Theme.HEADER);
        g2.setColor(Theme.IVORY);
        g2.drawString(Loc.t("World Map", "แผนที่หุบเขา"), 36, 42);
        g2.setFont(Theme.BODY);
        g2.setColor(Theme.GOLD);
        g2.drawString(Loc.mapTitle(sel) + "  —  " + Loc.mapSubtitle(sel), 220, 41);

        // Dotted warm parchment roads connecting valley locations
        Stroke oldStroke = g2.getStroke();
        float[] dash = {8f, 6f};
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, dash, 0f));
        for (int[] edge : WorldMapData.ROUTES) {
            MapId a = WorldMapData.ORDERED_NODES.get(edge[0]);
            MapId b = WorldMapData.ORDERED_NODES.get(edge[1]);
            boolean open = st.unlockedMaps.contains(a) && st.unlockedMaps.contains(b);
            g2.setColor(open ? Theme.IVORY : new Color(180, 168, 148, 82));
            int ax = mx + Math.round(a.mapX * mw);
            int ay = my + Math.round(a.mapY * mh);
            int bx = mx + Math.round(b.mapX * mw);
            int by = my + Math.round(b.mapY * mh);
            g2.drawLine(ax, ay, bx, by);
        }
        g2.setStroke(oldStroke);

        // Ornate medieval crest pins on the map
        for (int i = 0; i < WorldMapData.ORDERED_NODES.size(); i++) {
            MapId m = WorldMapData.ORDERED_NODES.get(i);
            boolean unlocked = st.unlockedMaps.contains(m);
            boolean isSel = (i == cursor);
            boolean isHere = (m == currentMap);
            int nx = mx + Math.round(m.mapX * mw);
            int ny = my + Math.round(m.mapY * mh);

            if (isSel) {
                int r = 16 + Math.round((float) Math.sin(timeSec * 4.5) * 3f);
                g2.setColor(Theme.GOLD);
                g2.drawOval(nx - r, ny - r, r * 2, r * 2);
            }
            g2.setColor(new Color(14, 12, 10, 210));
            g2.fillOval(nx - 10, ny - 10, 20, 20);
            Theme.drawDiamond(g2, nx, ny, 7,
                !unlocked ? new Color(96, 88, 78) : (isSel ? Theme.GOLD : (isHere ? Theme.HP_BAR : Theme.IVORY)));

            String mTitle = Loc.mapTitle(m);
            g2.setFont(Theme.BODY_SM);
            int tw = g2.getFontMetrics().stringWidth(mTitle);
            g2.setColor(new Color(16, 14, 12, 204));
            g2.fillRect(nx + 14, ny - 11, tw + 14, 22);
            g2.setColor(unlocked ? (isSel ? Theme.GOLD : Theme.IVORY) : Theme.TAUPE);
            g2.drawString(mTitle, nx + 21, ny + 5);
        }

        // Right Column: Octopath tapered ribbon travel selector
        int rx = 918, rw = 334;
        Theme.drawSmokyColumn(g2, rx - 10, 72, rw + 20, 582);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.GOLD);
        g2.drawString(Loc.t("Fast Travel Destinations", "จุดเดินทางด่วน"), rx + 14, 104);
        Theme.drawOctoDivider(g2, rx + 8, 118, rw - 16, Theme.HAIRLINE);

        for (int i = 0; i < WorldMapData.ORDERED_NODES.size(); i++) {
            MapId m = WorldMapData.ORDERED_NODES.get(i);
            boolean unlocked = st.unlockedMaps.contains(m);
            String tag = !unlocked ? Loc.t("Sealed", "ปิดผนึก") : (m == currentMap ? Loc.t("Here", "อยู่ที่นี่") : Loc.t("Open", "เปิดแล้ว"));
            Theme.drawRibbonTab(g2, rx + 16, 138 + i * 68, rw - 24, 52, Loc.mapTitle(m), tag, "chime",
                i == cursor, !unlocked, false);
        }

        // Bottom guide strip
        g2.setColor(Theme.GLASS_HEADER);
        g2.fillRect(0, h - 44, w, 44);
        Theme.drawOctoDivider(g2, 24, h - 44, w - 48, Theme.HAIRLINE);
        g2.setFont(Theme.BODY_SM);
        boolean canEnter = st.unlockedMaps.contains(sel);
        g2.setColor(canEnter ? Theme.PARCHMENT : Theme.WEAK_RED);
        g2.drawString(canEnter
            ? Loc.t("[W/S] Choose Region   [SPACE] Travel to " + sel.title + "   [ESC / M] Close Map",
                    "[W/S] เลือกพื้นที่   [Z / SPACE] เดินทางไป" + Loc.mapTitle(sel) + "   [ESC / M] ปิดแผนที่")
            : Loc.t("Sealed by the Frost-Weir. Claim the iron ward key ahead to open this pass.   [ESC / M] Close",
                    "ถูกปิดผนึกด้วยประตูน้ำแข็ง ต้องหากุญแจเขตแดนด้านหน้าเพื่อเปิดทางก่อน   [ESC / M] ปิด"),
            36, h - 16);
    }
}
