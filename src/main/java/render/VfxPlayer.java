package render;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

/**
 * Lightweight animated pixel-art VFX clip loader & player for staged PVFX Foundry sprite sheets.
 * Parses exact frame grid coordinates and per-frame durations from resources/vfx/<id>.json.
 */
public final class VfxPlayer {
    public static final class VfxClip {
        public final BufferedImage[] frames;
        public final float frameDurationSec;
        public final int cellW, cellH;

        public VfxClip(BufferedImage[] frames, float frameDurationSec, int cellW, int cellH) {
            this.frames = frames;
            this.frameDurationSec = frameDurationSec;
            this.cellW = cellW;
            this.cellH = cellH;
        }

        public float totalDuration() {
            return frames.length * frameDurationSec;
        }
    }

    public static final class ActiveEffect {
        public final String clipId;
        public final int startX, startY, endX, endY;
        public final float travelFrac; // fraction of clip spent traveling from start -> end (0 = stationary)
        public final float scale;
        public final boolean flipX;
        public float elapsed = 0f;

        public ActiveEffect(String clipId, int cx, int cy, float scale, boolean flipX) {
            this(clipId, cx, cy, cx, cy, 0f, scale, flipX);
        }

        public ActiveEffect(String clipId, int startX, int startY, int endX, int endY,
                            float travelFrac, float scale, boolean flipX) {
            this.clipId = clipId;
            this.startX = startX;
            this.startY = startY;
            this.endX = endX;
            this.endY = endY;
            this.travelFrac = travelFrac;
            this.scale = scale;
            this.flipX = flipX;
        }
    }

    private static final String[] CLIP_IDS = {
        "slash", "heavy_cleave", "hammer_smash", "spear_thrust",
        "fireball", "flame_ring", "bell_ring", "holy_heal",
        "herbal_heal", "frost_nova", "guard_break", "parry",
        "block_guard", "hit_spark", "counter_burst", "chimney_smoke",
        "talk_think", "talk_hesitate", "talk_bristle", "talk_warm", "candle_flame"
    };

    private static final Pattern SHEET_RECT = Pattern.compile(
        "\"sheet\"\\s*:\\s*\\{[^}]*?\"x\"\\s*:\\s*(\\d+)[^}]*?\"y\"\\s*:\\s*(\\d+)[^}]*?\"width\"\\s*:\\s*(\\d+)[^}]*?\"height\"\\s*:\\s*(\\d+)");
    private static final Pattern DURATION_MS = Pattern.compile("\"numerator_ms\"\\s*:\\s*(\\d+)");

    private final Map<String, VfxClip> clips = new HashMap<>();
    private final CopyOnWriteArrayList<ActiveEffect> active = new CopyOnWriteArrayList<>();

    public VfxPlayer() {
        for (String id : CLIP_IDS) {
            VfxClip c = loadClip(id);
            if (c != null) clips.put(id, c);
        }
    }

    private VfxClip loadClip(String id) {
        try {
            File png = new File("resources/vfx/" + id + ".png");
            File json = new File("resources/vfx/" + id + ".json");
            if (!png.exists() || !json.exists()) return null;
            BufferedImage sheet = ImageIO.read(png);
            String txt = Files.readString(json.toPath());

            int ms = 65;
            Matcher dm = DURATION_MS.matcher(txt);
            if (dm.find()) ms = Math.max(30, Integer.parseInt(dm.group(1)));

            List<BufferedImage> frames = new ArrayList<>();
            int cw = 64, ch = 64;
            Matcher rm = SHEET_RECT.matcher(txt);
            while (rm.find()) {
                int x = Integer.parseInt(rm.group(1));
                int y = Integer.parseInt(rm.group(2));
                int w = Integer.parseInt(rm.group(3));
                int h = Integer.parseInt(rm.group(4));
                cw = w; ch = h;
                if (x >= 0 && y >= 0 && x + w <= sheet.getWidth() && y + h <= sheet.getHeight()) {
                    frames.add(sheet.getSubimage(x, y, w, h));
                }
            }
            if (frames.isEmpty()) return null;
            return new VfxClip(frames.toArray(new BufferedImage[0]), ms / 1000f, cw, ch);
        } catch (Exception ignored) {
            return null;
        }
    }

    public VfxClip getClip(String id) {
        return clips.get(id);
    }

    public int loadedCount() {
        return clips.size();
    }

    public void spawn(String clipId, int cx, int cy, float scale, boolean flipX) {
        if (clipId == null || !clips.containsKey(clipId)) return;
        active.add(new ActiveEffect(clipId, cx, cy, scale, flipX));
    }

    public void spawnProjectile(String clipId, int startX, int startY, int endX, int endY,
                                float travelFrac, float scale, boolean flipX) {
        if (clipId == null || !clips.containsKey(clipId)) return;
        active.add(new ActiveEffect(clipId, startX, startY, endX, endY, travelFrac, scale, flipX));
    }

    public void clearActive() {
        active.clear();
    }

    public boolean hasActive() {
        return !active.isEmpty();
    }

    public void update(float dt) {
        for (ActiveEffect ef : active) {
            ef.elapsed += dt;
            VfxClip c = clips.get(ef.clipId);
            if (c == null || ef.elapsed >= c.totalDuration()) {
                active.remove(ef);
            }
        }
    }

    public void drawActive(Graphics2D g2) {
        for (ActiveEffect ef : active) {
            VfxClip c = clips.get(ef.clipId);
            if (c == null || c.frames.length == 0) continue;
            float total = Math.max(0.01f, c.totalDuration());
            float progress = Math.min(1f, ef.elapsed / total);
            int idx = Math.min(c.frames.length - 1, (int) (ef.elapsed / c.frameDurationSec));
            int cx = ef.endX, cy = ef.endY;
            if (ef.travelFrac > 0.01f) {
                float t = Math.min(1f, progress / ef.travelFrac);
                float ease = 1f - (1f - t) * (1f - t);
                cx = Math.round(ef.startX + (ef.endX - ef.startX) * ease);
                cy = Math.round(ef.startY + (ef.endY - ef.startY) * ease);
            }
            drawFrame(g2, c.frames[idx], cx, cy, ef.scale, ef.flipX);
        }
    }

    /**
     * Stateless timed draw helper (also lets looping ambient effects like chimney_smoke & deterministic QA render cleanly).
     */
    public void drawAtProgress(Graphics2D g2, String clipId, int cx, int cy, float scale, boolean flipX, float progress01) {
        VfxClip c = clips.get(clipId);
        if (c == null || c.frames.length == 0) return;
        float clamped = Math.max(0f, Math.min(0.999f, progress01));
        int idx = Math.min(c.frames.length - 1, (int) (clamped * c.frames.length));
        drawFrame(g2, c.frames[idx], cx, cy, scale, flipX);
    }

    public void drawLooping(Graphics2D g2, String clipId, int cx, int cy, float scale, float timeSec) {
        VfxClip c = clips.get(clipId);
        if (c == null || c.frames.length == 0) return;
        int idx = ((int) (timeSec / c.frameDurationSec)) % c.frames.length;
        drawFrame(g2, c.frames[idx], cx, cy, scale, false);
    }

    private static void drawFrame(Graphics2D g2, BufferedImage frame, int cx, int cy, float scale, boolean flipX) {
        int dw = Math.round(frame.getWidth() * scale);
        int dh = Math.round(frame.getHeight() * scale);
        if (flipX) {
            g2.drawImage(frame, cx + dw / 2, cy - dh / 2, -dw, dh, null);
        } else {
            g2.drawImage(frame, cx - dw / 2, cy - dh / 2, dw, dh, null);
        }
    }
}
