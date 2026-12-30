package ui;

import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import render.SpriteAtlas;
import story.CutsceneData;
import story.Loc;
import util.SpringValue;

/**
 * Multi-Layered Octopath HD-2D Storybook Cutscene Stage for THE LEDGER OF VEYR:
 *  - Dynamic per-caption staging in Act I (Quiet Pier with Hana -> Courier with 3-Dot Coin -> Hana's Empty Clinic)
 *  - 4 true depth planes (Back Sky/Peaks -> Midground Architecture -> Play Plane Characters -> Foreground Lens Framing)
 *  - Volumetric sunbeams, moonlight window shafts, curling chimney smoke, fireplace glow, and falling snow.
 */
public final class CutsceneUI {
    public CutsceneData data;
    public int captionIndex = 0;
    private float elapsed = 0f;
    private float beatElapsed = 0f;

    public static final class ShowCgCommand {
        public final String assetName;
        public final String resolvedPath;
        public final int fadeMs;

        public ShowCgCommand(String assetName, String resolvedPath, int fadeMs) {
            this.assetName = assetName;
            this.resolvedPath = resolvedPath;
            this.fadeMs = Math.max(0, fadeMs);
        }
    }

    /** Parses lightweight cutscene command `SHOW_CG <asset_name> <fade_ms>` (or raw resource path). */
    public static ShowCgCommand parseShowCg(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String s = raw.trim();
        if (s.startsWith("SHOW_CG ")) {
            String[] parts = s.split("\\s+");
            String asset = parts.length >= 2 ? parts[1] : "";
            int fade = 450;
            if (parts.length >= 3) {
                try { fade = Integer.parseInt(parts[2]); } catch (Exception ignored) {}
            }
            return new ShowCgCommand(asset, CutsceneData.resolveCgPath(asset), fade);
        }
        return new ShowCgCommand(s, CutsceneData.resolveCgPath(s), 400);
    }

    public void start(CutsceneData data) {
        this.data = data;
        this.captionIndex = 0;
        this.elapsed = 0f;
        this.beatElapsed = 0f;
    }

    public boolean advance() {
        captionIndex++;
        beatElapsed = 0f;
        return data != null && captionIndex < data.captions.size();
    }

    public void update(float dt) {
        elapsed += dt;
        beatElapsed += dt;
    }

    public void draw(Graphics2D g2, int w, int h, SpriteAtlas atlas) {
        if (data == null) return;
        g2.setColor(Theme.INK_BG);
        g2.fillRect(0, 0, w, h);

        int fx = 84, fy = 70, fw = w - 168, fh = 442;
        ShowCgCommand cgCmd = parseShowCg(data.imageForBeat(captionIndex));
        BufferedImage img = cgCmd != null ? atlas.getCutsceneImage(cgCmd.resolvedPath) : null;
        if (img != null) {
            // Letterboxed 16:9 (960x540 aspect) Story CG plate with smooth fade_ms + subtle pan (disabled on Reduced Motion!)
            float fadeSec = Math.max(0.05f, cgCmd.fadeMs / 1000f);
            float alpha = SpringValue.reducedMotion ? 1.0f : Math.min(1.0f, beatElapsed / fadeSec);
            float panX = SpringValue.reducedMotion ? 0f : (float) (Math.sin(beatElapsed * 0.28) * 14.0);
            Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            Composite oldComp = g2.getComposite();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
            drawCoverImagePanned(g2, img, fx + 2, fy + 2, fw - 4, fh - 4, 0.36f, panX);
            g2.setComposite(oldComp);
            if (oldInterp != null) g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
            // Letterbox top/bottom matte & subtle storybook cinema vignette
            g2.setColor(new Color(10, 9, 8, 224));
            g2.fillRect(fx + 2, fy + 2, fw - 4, 14);
            g2.fillRect(fx + 2, fy + fh - 16, fw - 4, 14);
            g2.setPaint(new GradientPaint(fx, fy + 14, new Color(10, 9, 8, 86), fx, fy + 58, new Color(10, 9, 8, 0)));
            g2.fillRect(fx + 2, fy + 14, fw - 4, 44);
            g2.setPaint(new GradientPaint(fx, fy + fh - 64, new Color(10, 9, 8, 0), fx, fy + fh - 16, new Color(10, 9, 8, 128)));
            g2.fillRect(fx + 2, fy + fh - 64, fw - 4, 48);
        } else {
            drawLayeredDiorama(g2, fx + 2, fy + 2, fw - 4, fh - 4, atlas, data.id, captionIndex);
        }
        drawStoryFrameOverlay(g2, fx, fy, fw, fh);

        // Chapter Title Header
        String title = Loc.cutsceneTitle(data.id, data.title);
        Theme.drawOctoDivider(g2, fx, 54, fw, Theme.GOLD_DIM);
        g2.setFont(Theme.HEADER);
        int tw = g2.getFontMetrics().stringWidth(title);
        g2.setColor(Theme.IVORY);
        g2.drawString(title, (w - tw) / 2, 42);

        // Medieval Caption Bar below diorama
        int idx = Math.min(captionIndex, data.captions.size() - 1);
        String cap = Loc.cutsceneCaption(data.id, idx, data.captions.get(idx));
        int cy = fy + fh + 18;
        Theme.drawMedievalPanel(g2, fx, cy, fw, 144, true);

        g2.setFont(Theme.BODY);
        g2.setColor(Theme.IVORY);
        Theme.drawWrappedText(g2, cap, fx + 38, cy + 44, fw - 76, 28);

        // Page indicator dots + crisp control prompt
        int total = data.captions.size();
        for (int i = 0; i < total; i++) {
            Theme.drawDiamond(g2, fx + 44 + i * 18, cy + 120, i == captionIndex ? 4 : 3, i == captionIndex ? Theme.GOLD : Theme.TAUPE);
        }
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.PARCHMENT);
        String prompt = Loc.t("[Z / ENTER / SPACE] Continue   |   [ESC] Skip", "[Z / ENTER / SPACE] ไปต่อ   |   [ESC] ข้าม");
        int pw = g2.getFontMetrics().stringWidth(prompt);
        g2.drawString(prompt, fx + fw - pw - 26, cy + 124);
    }

    private void drawStoryFrameOverlay(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(Theme.GOLD_DIM);
        g2.drawRect(x, y, w, h);
        g2.setColor(new Color(242, 234, 216, 65));
        g2.drawRect(x + 3, y + 3, w - 6, h - 6);
        int c = 14;
        g2.setColor(Theme.GOLD);
        g2.drawLine(x, y, x + c, y);             g2.drawLine(x, y, x, y + c);
        g2.drawLine(x + w - c, y, x + w, y);     g2.drawLine(x + w, y, x + w, y + c);
        g2.drawLine(x, y + h, x + c, y + h);     g2.drawLine(x, y + h - c, x, y + h);
        g2.drawLine(x + w - c, y + h, x + w, y + h); g2.drawLine(x + w, y + h - c, x + w, y + h);
    }

    private void drawLayeredDiorama(Graphics2D g2, int x, int y, int w, int h, SpriteAtlas atlas, String id, int beat) {
        Shape oldClip = g2.getClip();
        g2.setClip(x, y, w, h);

        switch (id) {
            case "cutscene_01" -> {
                if (beat >= 2) drawAct1ClinicInterior(g2, x, y, w, h, atlas);
                else drawAct1LowlandPier(g2, x, y, w, h, atlas, beat == 1);
            }
            case "cutscene_02" -> drawAct1GorgeBridge(g2, x, y, w, h, atlas);
            case "cutscene_03" -> drawAct3KeepWarRoom(g2, x, y, w, h, atlas);
            default            -> drawAct4SluiceBridge(g2, x, y, w, h, atlas);
        }

        // Cinema lens letterbox vignette (pulls focus cleanly to midground actors!)
        g2.setPaint(new GradientPaint(x, y, new Color(10, 9, 8, 128), x, y + 58, new Color(10, 9, 8, 0)));
        g2.fillRect(x, y, w, 58);
        g2.setPaint(new GradientPaint(x, y + h - 54, new Color(10, 9, 8, 0), x, y + h, new Color(10, 9, 8, 156)));
        g2.fillRect(x, y + h - 54, w, 54);
        g2.setClip(oldClip);
    }

    /**
     * ACT I OPENING (Beats 0 & 1): Rich multi-layered Octopath Lowland Pier at Golden Dawn!
     * Tiered village terrace (Hana's Clinic + Stone Well + Bram's Ferry Shack + stone retaining wall),
     * warm golden sunbeams, timber ferry dock stretching over rippling dawn water, and foreground oak framing.
     */
    private void drawAct1LowlandPier(Graphics2D g2, int x, int y, int w, int h, SpriteAtlas atlas, boolean courierBeat) {
        // 1. Dawn Sky & Distant Snowy Alpine Range (foreshadowing Veyr above!)
        Color skyTop = courierBeat ? new Color(28, 38, 52) : new Color(36, 52, 70);
        Color skyBot = courierBeat ? new Color(138, 146, 152) : new Color(202, 168, 122);
        g2.setPaint(new GradientPaint(x, y, skyTop, x, y + 235, skyBot));
        g2.fillRect(x, y, w, 235);

        if (!courierBeat) {
            RadialGradientPaint sun = new RadialGradientPaint(
                new Point2D.Float(x + w * 0.56f, y + 128), 240f,
                new float[]{0f, 1f}, new Color[]{new Color(255, 232, 178, 130), new Color(255, 200, 120, 0)});
            g2.setPaint(sun);
            g2.fillRect(x, y, w, 260);
        }

        // Real Craftpix Pixel Clouds drifting slowly across the valley sky
        Composite oldCloud = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, courierBeat ? 0.36f : 0.48f));
        BufferedImage cA = courierBeat ? atlas.cloudGray1 : atlas.cloudWhite1;
        BufferedImage cB = courierBeat ? atlas.cloudGray2 : atlas.cloudWhite2;
        int driftA = x + ((int) (elapsed * 9) % (w + 260)) - 180;
        int driftB = x + ((int) (elapsed * 6 + 480) % (w + 280)) - 180;
        if (cA != null) g2.drawImage(cA, driftA, y + 18, 220, 96, null);
        if (cB != null) g2.drawImage(cB, driftB, y + 42, 196, 108, null);
        g2.setComposite(oldCloud);

        // Far glacier alpine peaks (Veyr high above the valley)
        g2.setColor(new Color(46, 58, 70, 195));
        g2.fillPolygon(new Polygon(
            new int[]{x, x + 150, x + 340, x + 530, x + 760, x + 940, x + w, x + w, x},
            new int[]{y + 195, y + 120, y + 165, y + 88, y + 155, y + 106, y + 170, y + 250, y + 250}, 9));
        // Snow-dusted peak highlights
        g2.setColor(new Color(214, 224, 234, 65));
        g2.fillPolygon(new Polygon(new int[]{x + 530, x + 492, x + 564}, new int[]{y + 88, y + 124, y + 124}, 3));
        g2.fillPolygon(new Polygon(new int[]{x + 940, x + 908, x + 972}, new int[]{y + 106, y + 136, y + 136}, 3));

        // Near wooded valley hills + distant pine silhouettes
        g2.setColor(new Color(34, 44, 38, 225));
        g2.fillPolygon(new Polygon(
            new int[]{x, x + 220, x + 510, x + 820, x + w, x + w, x},
            new int[]{y + 222, y + 178, y + 206, y + 168, y + 204, y + 260, y + 260}, 7));
        if (atlas.treeBirch1 != null) g2.drawImage(atlas.treeBirch1, x - 20, y + 72, 152, 194, null);
        if (atlas.treeGold != null) g2.drawImage(atlas.treeGold, x + 336, y + 104, 112, 168, null);
        if (atlas.treeFir1 != null) g2.drawImage(atlas.treeFir1, x + 642, y + 86, 102, 190, null);
        if (atlas.treeBirch2 != null) g2.drawImage(atlas.treeBirch2, x + w - 132, y + 78, 148, 196, null);

        // 2. Tiered Village Cobble Terrace & Cut-Stone Retaining Embankment (exact Octopath depth!)
        for (int tx = x; tx < x + w; tx += 48) {
            g2.drawImage(atlas.tiles[9], tx, y + 228, 48, 48, null);
            g2.drawImage(atlas.tiles[18], tx, y + 276, 48, 48, null); // cut-stone river quay wall!
        }
        // Center stone stairs descending onto the ferry pier
        int pierX = x + w / 2 - 110;
        for (int sx = pierX + 24; sx < pierX + 190; sx += 48) {
            g2.drawImage(atlas.tiles[17], sx, y + 276, 48, 48, null);
        }

        // Upper Village Buildings: Hana's Green-Slate Clinic (left) & Bram's Ferry Shack (right) + Stone Well + Chimney Smoke!
        if (atlas.houseClinic != null) {
            g2.setColor(new Color(10, 9, 8, 118));
            g2.fillRect(x + 92, y + 250, 184, 16);
            g2.drawImage(atlas.houseClinic, x + 84, y + 66, 198, 200, null);
        }
        BufferedImage cWell = atlas.stoneWellCobble != null ? atlas.stoneWellCobble : atlas.stoneWell;
        if (cWell != null) g2.drawImage(cWell, x + 292, y + 196, 62, 70, null);
        if (atlas.houseTimber != null) {
            g2.setColor(new Color(10, 9, 8, 118));
            g2.fillRect(x + w - 284, y + 250, 184, 16);
            g2.drawImage(atlas.houseTimber, x + w - 292, y + 66, 198, 200, null);
        }
        if (atlas.firewoodLogs != null) g2.drawImage(atlas.firewoodLogs, x + w - 348, y + 246, 52, 24, null);
        if (atlas.lanternPost != null) {
            g2.drawImage(atlas.lanternPost, pierX - 42, y + 234, 48, 38, null);
            g2.drawImage(atlas.lanternPost, pierX + 218, y + 234, 48, 38, null);
        }

        // Real animated PVFX pixel chimney smoke curling softly from Clinic & Ferry Shack!
        atlas.vfx.drawLooping(g2, "chimney_smoke", x + 122, y + 54, 1.35f, elapsed);
        atlas.vfx.drawLooping(g2, "chimney_smoke", x + w - 132, y + 54, 1.35f, elapsed + 0.9f);

        // 3. Shimmering Lowland River & Timber Ferry Pier in Foreground
        for (int ty = y + 324; ty < y + h; ty += 48) {
            for (int tx = x; tx < x + w; tx += 48) g2.drawImage(atlas.tiles[2], tx, ty, 48, 48, null);
        }
        g2.setPaint(new GradientPaint(x, y + 324, new Color(16, 22, 30, 140), x, y + 362, new Color(16, 22, 30, 0)));
        g2.fillRect(x, y + 324, w, 38);
        // Animated horizontal water glints
        g2.setColor(new Color(235, 228, 206, 48));
        int ws = (int) (elapsed * 16) % 90;
        for (int wx = x + 28; wx < x + w - 60; wx += 140) {
            g2.fillRect(wx + ws / 3, y + 354, 42, 2);
            g2.fillRect(wx + 54 - ws / 4, y + 392, 28, 2);
        }

        // Timber Ferry Pier extending down into the river + wooden pilings & rope bollards
        for (int py = y + 320; py < y + h; py += 48) {
            for (int px = pierX; px < pierX + 216; px += 48) {
                g2.drawImage(atlas.tiles[5], px, py, 48, 48, null);
            }
        }
        g2.setColor(new Color(48, 34, 24));
        g2.fillRect(pierX - 6, y + 320, 8, h - 320);
        g2.fillRect(pierX + 214, y + 320, 8, h - 320);
        if (atlas.ropeBollard != null) {
            g2.drawImage(atlas.ropeBollard, pierX - 102, y + 294, 88, 34, null);
            g2.drawImage(atlas.ropeBollard, pierX + 228, y + 294, 88, 34, null);
        }
        // Bram's wooden ferry coracle moored right beside the pier + peaceful river duck!
        if (atlas.ferryCoracleFrames != null && atlas.ferryCoracleFrames.length > 0) {
            int boatY = y + 362 + Math.round((float) Math.sin(elapsed * 2.5) * 3f);
            g2.setColor(new Color(162, 138, 102, 185));
            g2.drawLine(pierX + 216, y + 358, pierX + 250, boatY + 24);
            BufferedImage cf = atlas.ferryCoracleFrames[((int) (elapsed * 4.5f)) % atlas.ferryCoracleFrames.length];
            g2.drawImage(cf, pierX + 236, boatY, 76, 58, null);
        }
        if (atlas.riverDuckFrames != null && atlas.riverDuckFrames.length > 0) {
            int duckX = x + 168 + Math.round((float) Math.sin(elapsed * 0.5) * 32f);
            BufferedImage df = atlas.riverDuckFrames[((int) (elapsed * 5f)) % atlas.riverDuckFrames.length];
            g2.drawImage(df, duckX, y + 382, 26, 26, null);
        }

        // 4. Story Actors on the Play Plane!
        int f = ((int) (elapsed * 4.5f)) % 4;
        if (!courierBeat) {
            // Beat 0: Quiet life — Bram and Hana standing warmly on the cobble terrace beside the clinic
            g2.setColor(new Color(8, 7, 6, 130));
            g2.fillOval(pierX + 18, y + 264, 58, 14);
            g2.drawImage(atlas.battleIdle[f % atlas.battleIdle.length], pierX - 18, y + 174, 132, 132, null);
            SpriteAtlas.AnimSet hana = atlas.actors.get("tavern_a");
            g2.fillOval(pierX + 124, y + 264, 56, 14);
            g2.drawImage(hana.idleLeft[f % hana.idleLeft.length], pierX + 86, y + 174, 132, 132, null);
        } else {
            // Beat 1: Frostbitten Courier collapsed on the ferry pier holding the 3-dot Tally Coin as Bram steps closer!
            g2.setColor(new Color(8, 7, 6, 135));
            g2.fillOval(pierX + 20, y + 372, 62, 15);
            g2.drawImage(atlas.battleIdle[f % atlas.battleIdle.length], pierX - 16, y + 282, 132, 132, null);
            SpriteAtlas.AnimSet courier = atlas.actors.get("tavern_b");
            g2.fillOval(pierX + 122, y + 382, 58, 14);
            g2.drawImage(courier.idleLeft[f % courier.idleLeft.length], pierX + 88, y + 300, 126, 126, null);
            // Tiny gleaming iron 3-dot Tally Coin glint between them!
            float pulse = 0.6f + 0.4f * (float) Math.sin(elapsed * 5.0);
            g2.setColor(new Color(245, 212, 130, Math.round(140 + pulse * 105)));
            g2.fillOval(pierX + 98, y + 356, 8, 8);
        }

        // 5. Diagonal Volumetric Golden-Hour Sunbeams (Octopath HD-2D signature!)
        if (!courierBeat) {
            Composite old = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.11f));
            g2.setColor(new Color(255, 236, 186));
            g2.fillPolygon(new Polygon(new int[]{x + 280, x + 380, x + 590, x + 460}, new int[]{y, y, y + h, y + h}, 4));
            g2.fillPolygon(new Polygon(new int[]{x + 560, x + 640, x + 840, x + 740}, new int[]{y, y, y + h, y + h}, 4));
            g2.setComposite(old);
        }

        // 6. Subtle Extreme Foreground Corner Vignette Framing (zero clunky dark circles!)
        g2.setColor(new Color(14, 12, 10, 175));
        g2.fillRect(x, y, 16, h);
        g2.fillRect(x + w - 16, y, 16, h);
    }

    /**
     * ACT I BEAT 2: Inside Hana's Empty Clinic — 100% real pixel-art plaster/stone walls, real oak floors,
     * real woven crimson rug, herb cabinet, potion table, wardrobe, nightstand lamp & Hana's open desk!
     */
    private void drawAct1ClinicInterior(Graphics2D g2, int x, int y, int w, int h, SpriteAtlas atlas) {
        // Real pixel walls from walls_floor.png + real oak floorboards
        for (int tx = x; tx < x + w; tx += 48) {
            g2.drawImage(atlas.tiles[14], tx, y, 48, 48, null);
            g2.drawImage(atlas.interiorWallUpper != null ? atlas.interiorWallUpper : atlas.tiles[20], tx, y + 48, 48, 66, null);
            g2.drawImage(atlas.interiorWallLower != null ? atlas.interiorWallLower : atlas.tiles[20], tx, y + 114, 48, 66, null);
        }
        for (int ty = y + 180; ty < y + h; ty += 48)
            for (int tx = x; tx < x + w; tx += 48) g2.drawImage(atlas.tiles[19], tx, ty, 48, 48, null);
        // Real woven oval crimson rug from Pixel_Interiors (ZERO flat fillRect!)
        if (atlas.ovalCrimsonRug != null) g2.drawImage(atlas.ovalCrimsonRug, x + 312, y + 236, 360, 140, null);
        // Back wall curtained windows, stocked herb cabinet, hanging dried herbs, clock, potion table & real iron stove hearth!
        if (atlas.curtainWindowBlue != null) {
            g2.drawImage(atlas.curtainWindowBlue, x + 210, y + 58, 74, 70, null);
            g2.drawImage(atlas.curtainWindowBlue, x + 518, y + 58, 74, 70, null);
        }
        if (atlas.hangingHerbs != null) g2.drawImage(atlas.hangingHerbs, x + 318, y + 56, 42, 58, null);
        if (atlas.wallClock != null) g2.drawImage(atlas.wallClock, x + 436, y + 66, 34, 36, null);
        if (atlas.herbCabinet != null) g2.drawImage(atlas.herbCabinet, x + 356, y + 96, 98, 104, null);
        if (atlas.potionTable != null) g2.drawImage(atlas.potionTable, x + 654, y + 124, 58, 82, null);
        if (atlas.hearthChimney != null) g2.drawImage(atlas.hearthChimney, x + w - 186, y + 72, 52, 92, null);
        BufferedImage sf = atlas.ironBrazierFrames[((int) (elapsed * 6)) % atlas.ironBrazierFrames.length];
        g2.drawImage(sf, x + w - 196, y + 104, 72, 96, null);
        BufferedImage bed = atlas.clinicBedWood != null ? atlas.clinicBedWood : atlas.cozyBed;
        if (bed != null) g2.drawImage(bed, x + 84, y + 196, 68, 110, null);
        if (atlas.nightstandLamp != null) g2.drawImage(atlas.nightstandLamp, x + 160, y + 194, 54, 72, null);
        if (atlas.pottedFlowers != null) g2.drawImage(atlas.pottedFlowers, x + 228, y + 204, 36, 46, null);

        // Soft angled morning sunlight shafts pouring through both clinic windows onto the wood floor!
        Composite old = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.13f));
        g2.setColor(new Color(255, 240, 200));
        g2.fillPolygon(new Polygon(new int[]{x + 210, x + 284, x + 364, x + 276}, new int[]{y + 128, y + 128, y + 340, y + 340}, 4));
        g2.fillPolygon(new Polygon(new int[]{x + 518, x + 592, x + 672, x + 584}, new int[]{y + 128, y + 128, y + 340, y + 340}, 4));
        g2.setComposite(old);

        // Center-Right: Hana's real Pixel_Interiors Apothecary Desk with open ledger + Bram standing silently
        if (atlas.apothecaryDesk != null) {
            g2.setColor(new Color(10, 8, 6, 115));
            g2.fillRect(x + 566, y + 314, 152, 18);
            g2.drawImage(atlas.apothecaryDesk, x + 558, y + 224, 168, 110, null);
        }
        int f = ((int) (elapsed * 4.2f)) % 4;
        g2.setColor(new Color(10, 8, 6, 130));
        g2.fillOval(x + 414, y + 324, 68, 16);
        g2.drawImage(atlas.battleIdle[f % atlas.battleIdle.length], x + 370, y + 216, 156, 156, null);

        g2.setColor(new Color(14, 10, 8, 220));
        g2.fillRect(x, y, w, 24);
        g2.fillRect(x, y, 26, h);
    }

    private void drawAct1GorgeBridge(Graphics2D g2, int x, int y, int w, int h, SpriteAtlas atlas) {
        g2.setPaint(new GradientPaint(x, y, new Color(20, 32, 48), x, y + 260, new Color(112, 136, 158)));
        g2.fillRect(x, y, w, 260);
        g2.setColor(new Color(32, 44, 58, 210));
        g2.fillPolygon(new Polygon(
            new int[]{x, x + 190, x + 460, x + 760, x + w, x + w, x},
            new int[]{y + 225, y + 122, y + 188, y + 114, y + 180, y + 280, y + 280}, 7));
        // Far snowy gorge bank grounding trees & snowy crags solidly above the river!
        g2.setPaint(new GradientPaint(x, y + 214, new Color(166, 182, 198), x, y + 242, new Color(118, 134, 150)));
        g2.fillRect(x, y + 214, w, 28);
        if (atlas.treeWinterConifer1 != null) {
            g2.drawImage(atlas.treeWinterConifer1, x + 20, y + 54, 136, 186, null);
            g2.drawImage(atlas.treeWinterConifer2 != null ? atlas.treeWinterConifer2 : atlas.treeWinterConifer1, x + w - 162, y + 54, 136, 186, null);
        }
        if (atlas.rockSnow1 != null) {
            g2.drawImage(atlas.rockSnow1, x + 158, y + 162, 108, 76, null);
            g2.drawImage(atlas.rockSnow2 != null ? atlas.rockSnow2 : atlas.rockSnow1, x + w - 274, y + 164, 108, 74, null);
        }
        // Deep gorge river behind timber bridge balustrade
        for (int tx = x; tx < x + w; tx += 48) g2.drawImage(atlas.tiles[2], tx, y + 240, 48, 42, null);
        g2.setColor(new Color(16, 24, 34, 118));
        g2.fillRect(x, y + 240, w, 42);
        // Timber bridge deck + sturdy handrail posts
        for (int ty = y + 268; ty < y + h; ty += 48)
            for (int tx = x; tx < x + w; tx += 48) g2.drawImage(atlas.tiles[5], tx, ty, 48, 48, null);
        g2.setColor(new Color(62, 46, 34)); g2.fillRect(x, y + 246, w, 8);
        for (int px = x + 48; px < x + w; px += 124) {
            g2.setColor(new Color(74, 54, 38)); g2.fillRect(px, y + 238, 12, 36);
        }
        // Voss's iron coal brazier + dry coal crate + warm glow
        BufferedImage brazier = atlas.ironBrazierFrames[((int) (elapsed * 6)) % atlas.ironBrazierFrames.length];
        g2.drawImage(brazier, x + w - 278, y + 258, 52, 74, null);
        if (atlas.coalCrate != null) g2.drawImage(atlas.coalCrate, x + w - 216, y + 286, 42, 48, null);
        RadialGradientPaint fireGlow = new RadialGradientPaint(
            new Point2D.Float(x + w - 252, y + 296), 140f,
            new float[]{0f, 1f}, new Color[]{new Color(255, 184, 88, 92), new Color(255, 140, 48, 0)});
        g2.setPaint(fireGlow);
        g2.fillOval(x + w - 392, y + 156, 280, 280);

        int f = ((int) (elapsed * 4.5f)) % 4;
        g2.setColor(new Color(8, 7, 6, 140));
        g2.fillOval(x + 300, y + 332, 74, 18);
        g2.drawImage(atlas.battleIdle[f % atlas.battleIdle.length], x + 254, y + 220, 164, 164, null);
        SpriteAtlas.AnimSet voss = atlas.actors.get("rogue");
        g2.fillOval(x + w - 394, y + 332, 92, 20);
        g2.drawImage(voss.idleLeft[f % voss.idleLeft.length], x + w - 418, y + 214, 142, 142, null);

        drawSnowflakes(g2, x, y, w, h, 36);
    }

    private void drawAct3KeepWarRoom(Graphics2D g2, int x, int y, int w, int h, SpriteAtlas atlas) {
        for (int ty = y; ty < y + 236; ty += 48)
            for (int tx = x; tx < x + w; tx += 48) g2.drawImage(atlas.tiles[14], tx, ty, 48, 48, null);
        for (int ty = y + 236; ty < y + h; ty += 48)
            for (int tx = x; tx < x + w; tx += 48) g2.drawImage(atlas.tiles[12], tx, ty, 48, 48, null);
        g2.setColor(new Color(10, 12, 18, 92));
        g2.fillRect(x, y, w, h);

        if (atlas.bannerBlue != null) {
            g2.drawImage(atlas.bannerBlue, x + 216, y + 66, 44, 78, null);
            g2.drawImage(atlas.bannerBlue, x + w - 260, y + 66, 44, 78, null);
        }
        if (atlas.interiorWindow != null) g2.drawImage(atlas.interiorWindow, x + w / 2 - 36, y + 68, 72, 72, null);
        if (atlas.bookshelfProp != null) g2.drawImage(atlas.bookshelfProp, x + 94, y + 148, 64, 102, null);
        if (atlas.stoneFireplace != null) g2.drawImage(atlas.stoneFireplace, x + w - 190, y + 132, 114, 108, null);

        // Cold moonlight shaft from center frosted window vs warm fireplace glow on right!
        Composite old = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f));
        g2.setColor(new Color(176, 212, 248));
        g2.fillPolygon(new Polygon(new int[]{x + w / 2 - 36, x + w / 2 + 36, x + w / 2 + 94, x + w / 2 - 94},
            new int[]{y + 140, y + 140, y + h, y + h}, 4));
        g2.setComposite(old);

        int cx = x + w / 2;
        if (atlas.warMapTable != null) {
            g2.setColor(new Color(6, 7, 10, 145));
            g2.fillRect(cx - 104, y + 324, 208, 22);
            g2.drawImage(atlas.warMapTable, cx - 108, y + 226, 216, 128, null);
        }
        int f = ((int) (elapsed * 4.2f)) % 4;
        g2.setColor(new Color(6, 7, 10, 138));
        g2.fillOval(cx - 252, y + 322, 76, 18);
        g2.drawImage(atlas.battleIdle[f % atlas.battleIdle.length], cx - 296, y + 210, 164, 164, null);
        SpriteAtlas.AnimSet soren = atlas.actors.get("soren");
        g2.fillOval(cx + 168, y + 324, 76, 18);
        g2.drawImage(soren.idleLeft[f % soren.idleLeft.length], cx + 122, y + 210, 164, 164, null);

        // Foreground timber beams framing room edges
        g2.setColor(new Color(10, 10, 14, 210));
        g2.fillRect(x, y, w, 22);
    }

    private void drawAct4SluiceBridge(Graphics2D g2, int x, int y, int w, int h, SpriteAtlas atlas) {
        g2.setPaint(new GradientPaint(x, y, new Color(14, 24, 42), x, y + 265, new Color(82, 114, 144)));
        g2.fillRect(x, y, w, 265);
        g2.setColor(new Color(22, 34, 48, 220));
        g2.fillPolygon(new Polygon(
            new int[]{x, x + 190, x + 460, x + 760, x + w, x + w, x},
            new int[]{y + 230, y + 110, y + 196, y + 104, y + 188, y + 280, y + 280}, 7));

        int cx = x + w / 2;
        if (atlas.runePillarBlue != null) {
            g2.drawImage(atlas.runePillarBlue, cx - 200, y + 140, 74, 134, null);
            g2.drawImage(atlas.runePillarBlue, cx + 126, y + 140, 74, 134, null);
        }
        g2.setColor(new Color(38, 48, 64));
        g2.fillRect(cx - 118, y + 84, 20, 192);
        g2.fillRect(cx + 98, y + 84, 20, 192);
        g2.fillRect(cx - 134, y + 76, 268, 20);
        for (int bx = cx - 84; bx <= cx + 84; bx += 24) {
            g2.setColor(new Color(52, 66, 82));
            g2.fillRect(bx - 3, y + 96, 6, 174);
        }
        g2.setColor(new Color(128, 210, 255, 215));
        g2.fillRect(cx - 62, y + 83, 22, 7);
        g2.fillRect(cx - 11, y + 83, 22, 7);
        g2.fillRect(cx + 40, y + 83, 22, 7);

        for (int ty = y + 268; ty < y + h; ty += 48)
            for (int tx = x; tx < x + w; tx += 48) g2.drawImage(atlas.tiles[3], tx, ty, 48, 48, null);
        g2.setColor(new Color(12, 18, 28, 96));
        g2.fillRect(x, y + 268, w, h - 268);

        int f = ((int) (elapsed * 4.5f)) % 4;
        g2.setColor(new Color(8, 10, 14, 145));
        g2.fillOval(x + 298, y + 324, 76, 18);
        g2.drawImage(atlas.battleIdle[f % atlas.battleIdle.length], x + 252, y + 212, 164, 164, null);
        SpriteAtlas.AnimSet soren = atlas.actors.get("soren");
        g2.fillOval(x + w - 356, y + 324, 76, 18);
        g2.drawImage(soren.idleLeft[f % soren.idleLeft.length], x + w - 402, y + 212, 164, 164, null);

        drawSnowflakes(g2, x, y, w, h, 48);
    }

    public static void drawCoverImage(Graphics2D g2, BufferedImage img, int x, int y, int w, int h) {
        drawCoverImage(g2, img, x, y, w, h, 0.5f);
    }

    public static void drawCoverImage(Graphics2D g2, BufferedImage img, int x, int y, int w, int h, float anchorY) {
        drawCoverImagePanned(g2, img, x, y, w, h, anchorY, 0f);
    }

    public static void drawCoverImagePanned(Graphics2D g2, BufferedImage img, int x, int y, int w, int h, float anchorY, float panX) {
        if (img == null) return;
        Shape oldClip = g2.getClip();
        g2.setClip(x, y, w, h);
        // Overscan by 4% when panning so edges never expose empty border pixels
        double overscan = (Math.abs(panX) > 0.1f) ? 1.04 : 1.0;
        double scale = Math.max(w / (double) img.getWidth(), h / (double) img.getHeight()) * overscan;
        int dw = (int) Math.round(img.getWidth() * scale);
        int dh = (int) Math.round(img.getHeight() * scale);
        int dx = x + (w - dw) / 2 + Math.round(panX);
        int dy = y + (int) Math.round((h - dh) * anchorY);
        g2.drawImage(img, dx, dy, dw, dh, null);
        g2.setClip(oldClip);
    }

    private void drawSnowflakes(Graphics2D g2, int x, int y, int w, int h, int count) {
        g2.setColor(new Color(236, 246, 255, 175));
        for (int i = 0; i < count; i++) {
            int sx = x + ((i * 83 + (int) (elapsed * 38)) % w);
            int sy = y + ((i * 47 + (int) (elapsed * 52)) % h);
            g2.fillOval(sx, sy, 3 + (i % 2), 3 + (i % 2));
        }
    }
}
