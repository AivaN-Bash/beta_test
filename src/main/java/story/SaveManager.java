package story;

import combat.Difficulty;
import entity.Player;
import entity.PlayerClass;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import util.ResourceLoader;
import world.MapId;

/**
 * Multi-Slot (5 Manual Slots + 1 Autosave) Save/Load Persistence inside ~/.ledger_of_veyr/:
 *  - Files: autosave.properties (slot 0) + slot_1.properties .. slot_5.properties (slots 1..5)
 *  - Auto-migrates legacy ledger_save.properties -> slot_1.properties on first launch
 *  - Lightweight meta.* header supports instant StatusUI rendering & graceful [EMPTY / CORRUPT] handling
 *  - Live EN/TH timestamp & playtime formatting on [L] toggle
 */
public final class SaveManager {
    public static final int AUTOSAVE_SLOT = 0;
    public static final int SLOT_COUNT = 5;
    private static final String LEGACY_SAVE_FILE = "ledger_save.properties";
    private static final String[] EN_MONTHS = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
    private static final String[] TH_MONTHS = {"ม.ค.","ก.พ.","มี.ค.","เม.ย.","พ.ค.","มิ.ย.","ก.ค.","ส.ค.","ก.ย.","ต.ค.","พ.ย.","ธ.ค."};
    private static volatile boolean migrated = false;

    public static final class SlotMeta {
        public final int slot;
        public final boolean autosave;
        public final boolean occupied;
        public final boolean corrupt;
        public final String indexLabel;
        public final String mapTitle;
        public final int act;
        public final int level;
        public final String classTitle;
        public final String timestamp;
        public final String savedAtIso;
        public final long playtimeSec;
        public final float coldness;
        public final int wardKeys;
        public final long lastModified;
        public final String summary;

        public SlotMeta(int slot, boolean occupied, boolean corrupt, String mapTitle, int act, int level,
                        String classTitle, String timestamp, String savedAtIso, long playtimeSec,
                        float coldness, int wardKeys, long lastModified, String summary) {
            this.slot = slot;
            this.autosave = (slot == AUTOSAVE_SLOT);
            this.occupied = occupied;
            this.corrupt = corrupt;
            this.indexLabel = this.autosave ? "AUTO" : String.format("%02d /%02d", slot, SLOT_COUNT);
            this.mapTitle = mapTitle;
            this.act = act;
            this.level = level;
            this.classTitle = classTitle;
            this.timestamp = timestamp;
            this.savedAtIso = savedAtIso == null ? "" : savedAtIso;
            this.playtimeSec = Math.max(0L, playtimeSec);
            this.coldness = Math.max(0f, Math.min(1f, coldness));
            this.wardKeys = wardKeys;
            this.lastModified = lastModified;
            this.summary = summary;
        }
    }

    public static final class SaveSnapshot {
        public int slot;
        public MapId mapId;
        public int worldX, worldY;
        public Difficulty difficulty;
        public String timestamp;
        public long playtimeSec;
        public String summary;
    }

    private static int clampSlot(int slot) {
        return Math.max(AUTOSAVE_SLOT, Math.min(SLOT_COUNT, slot));
    }

    public static File slotFile(int slot) {
        ensureLegacyMigrated();
        int s = clampSlot(slot);
        String name = (s == AUTOSAVE_SLOT) ? "autosave.properties" : ("slot_" + s + ".properties");
        return ResourceLoader.resolveSaveFile(name);
    }

    private static synchronized void ensureLegacyMigrated() {
        if (migrated) return;
        migrated = true;
        try {
            File target1 = ResourceLoader.resolveSaveFile("slot_1.properties");
            if (!target1.exists() || target1.length() <= 10) {
                File[] candidates = {
                    ResourceLoader.resolveSaveFile(LEGACY_SAVE_FILE),
                    new File(LEGACY_SAVE_FILE),
                    ResourceLoader.resolveSaveFile("ledger_save_slot1.properties"),
                    new File("ledger_save_slot1.properties")
                };
                for (File c : candidates) {
                    if (c.isFile() && c.length() > 20) {
                        Files.copy(c.toPath(), target1.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        break;
                    }
                }
            }
            for (int s = 2; s <= 4; s++) {
                File dst = ResourceLoader.resolveSaveFile("slot_" + s + ".properties");
                if (!dst.exists() || dst.length() <= 10) {
                    File oldA = ResourceLoader.resolveSaveFile("ledger_save_slot" + s + ".properties");
                    File oldB = new File("ledger_save_slot" + s + ".properties");
                    File src = oldA.isFile() && oldA.length() > 20 ? oldA : (oldB.isFile() && oldB.length() > 20 ? oldB : null);
                    if (src != null) Files.copy(src.toPath(), dst.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (Exception ignored) {}
    }

    public static String formatPlaytime(long sec) {
        long s = Math.max(0L, sec);
        long h = s / 3600;
        long m = (s % 3600) / 60;
        if (Loc.isThai()) {
            return h > 0 ? String.format("%d ชม. %02d น.", h, m) : String.format("%d น.", m);
        }
        return h > 0 ? String.format("%dh %02dm", h, m) : String.format("%dm", m);
    }

    public static String formatIsoTimestamp(String iso, String fallbackRaw) {
        if (iso != null && !iso.isBlank()) {
            try {
                LocalDateTime dt = LocalDateTime.ofInstant(Instant.parse(iso.trim()), ZoneId.systemDefault());
                int mi = dt.getMonthValue() - 1;
                if (Loc.isThai()) {
                    return String.format(Locale.ENGLISH, "%d %s %02d:%02d",
                        dt.getDayOfMonth(), TH_MONTHS[mi], dt.getHour(), dt.getMinute());
                }
                return String.format(Locale.ENGLISH, "%s %02d %02d:%02d",
                    EN_MONTHS[mi], dt.getDayOfMonth(), dt.getHour(), dt.getMinute());
            } catch (Exception ignored) {}
        }
        return formatTimestamp(fallbackRaw);
    }

    public static String formatTimestamp(String raw) {
        if (raw == null || raw.isBlank()) return "";
        String out = raw.trim();
        if (Loc.isThai()) {
            for (int i = 0; i < 12; i++) {
                if (out.startsWith(EN_MONTHS[i] + " ")) return TH_MONTHS[i] + out.substring(EN_MONTHS[i].length());
            }
            return out;
        }
        for (int i = 0; i < 12; i++) {
            if (out.startsWith(TH_MONTHS[i])) return EN_MONTHS[i] + out.substring(TH_MONTHS[i].length());
        }
        StringBuilder sb = new StringBuilder(out.length());
        for (int i = 0; i < out.length(); i++) {
            char c = out.charAt(i);
            if (c >= 32 && c <= 126) sb.append(c);
        }
        return sb.toString().trim();
    }

    public static boolean hasSave() {
        return hasAnySave();
    }

    public static boolean hasSave(int slot) {
        SlotMeta meta = peekSlot(slot);
        return meta.occupied && !meta.corrupt;
    }

    public static boolean hasAnySave() {
        for (int s = AUTOSAVE_SLOT; s <= SLOT_COUNT; s++) {
            if (hasSave(s)) return true;
        }
        return false;
    }

    public static int mostRecentSlot() {
        int best = 1;
        long latest = -1L;
        for (int s = AUTOSAVE_SLOT; s <= SLOT_COUNT; s++) {
            SlotMeta m = peekSlot(s);
            if (m.occupied && !m.corrupt && m.lastModified > latest) {
                latest = m.lastModified;
                best = s;
            }
        }
        return best;
    }

    public static SlotMeta peekSlot(int slot) {
        int s = clampSlot(slot);
        File f = slotFile(s);
        if (!f.exists()) {
            String empty = Loc.t("Empty Ledger Page", "หน้าสมุดว่างเปล่า");
            return new SlotMeta(s, false, false, empty, 0, 0, "", "", "", 0L, 0f, 0, 0L, empty);
        }
        if (f.length() <= 10) {
            String corr = Loc.t("[CORRUPT] Unreadable Ledger", "[ไฟล์เสียหาย] อ่านบันทึกไม่ได้");
            return new SlotMeta(s, false, true, corr, 0, 0, "", "", "", 0L, 0f, 0, f.lastModified(), corr);
        }
        Properties props = new Properties();
        try (InputStreamReader rdr = new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8)) {
            props.load(rdr);
            String mapRaw = props.getProperty("meta.mapId", props.getProperty("mapId", "")).trim();
            if (mapRaw.isEmpty()) throw new IllegalArgumentException("Missing mapId");
            MapId mapEnum = MapId.valueOf(mapRaw);
            String loc = Loc.mapTitle(mapEnum);

            int lvl = intPropStrict(props, "meta.level", props.getProperty("level"));
            if (lvl < 1 || lvl > 99) throw new IllegalArgumentException("Invalid level");
            int act = Math.max(1, Math.min(4, intProp(props, "meta.act", intProp(props, "act", 1))));

            String clsRaw = props.getProperty("meta.playerClass", props.getProperty("playerClass", "")).trim();
            PlayerClass pCls = PlayerClass.valueOf(clsRaw);
            int tier = intProp(props, "classTier", 1);
            int calm = intProp(props, "calm", 78);
            int forceCount = intProp(props, "forceCount", 0);
            int killCount = intProp(props, "killCount", 0);
            boolean force = forceCount >= 4 || killCount >= 1 || calm < 45;
            float defCold = Math.max(0f, Math.min(1f, killCount * 0.38f
                + Math.max(0, forceCount - 1) * 0.07f * 0.55f + Math.max(0, 72 - calm) / 90f * 0.45f));
            float coldness = floatProp(props, "meta.coldness", floatProp(props, "coldness", defCold));
            long playtime = longProp(props, "meta.playtimeSec", longProp(props, "playtimeSec", 0L));

            int keys = 0;
            for (String b : new String[]{"voss", "marta", "dain"}) {
                if (!"UNRESOLVED".equals(props.getProperty("boss." + b, "UNRESOLVED"))) keys++;
            }
            String cls = Loc.classTierTitle(pCls, tier, force);
            String iso = props.getProperty("meta.savedAtIso", "");
            String time = formatIsoTimestamp(iso, props.getProperty("timestamp", ""));
            String sep = Loc.isThai() ? "  |  " : "  -  ";
            String sum = loc + sep + "Lv." + lvl + " " + cls + (time.isEmpty() ? "" : "  (" + time + ")");
            return new SlotMeta(s, true, false, loc, act, lvl, cls, time, iso, playtime, coldness, keys, f.lastModified(), sum);
        } catch (Exception e) {
            String corr = Loc.t("[CORRUPT] Unreadable Ledger", "[ไฟล์เสียหาย] อ่านบันทึกไม่ได้");
            return new SlotMeta(s, false, true, corr, 0, 0, "", "", "", 0L, 0f, 0, f.lastModified(), corr);
        }
    }

    public static String peekSummary() {
        if (!hasAnySave()) return Loc.t("No journal entry recorded yet.", "ยังไม่มีบันทึกการเดินทาง");
        return peekSlot(mostRecentSlot()).summary;
    }

    public static String peekSummary(int slot) {
        return peekSlot(slot).summary;
    }

    public static boolean saveAutosave(MapId mapId, Player p, StoryState st, Difficulty diff, DialogueLog log) {
        return save(AUTOSAVE_SLOT, mapId, p, st, diff, log);
    }

    public static boolean save(MapId mapId, Player p, StoryState st, Difficulty diff) {
        return save(1, mapId, p, st, diff, null);
    }

    public static boolean save(int slot, MapId mapId, Player p, StoryState st, Difficulty diff, DialogueLog log) {
        int s = clampSlot(slot);
        Properties props = new Properties();
        String iso = Instant.now().truncatedTo(ChronoUnit.SECONDS).toString();
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd HH:mm", Locale.ENGLISH));

        // Lightweight Ticket-01 metadata header
        props.setProperty("meta.version", "2");
        props.setProperty("meta.act", String.valueOf(st.act));
        props.setProperty("meta.mapId", mapId.name());
        props.setProperty("meta.playerClass", p.playerClass.name());
        props.setProperty("meta.level", String.valueOf(p.stats.level));
        props.setProperty("meta.coldness", String.format(Locale.ENGLISH, "%.3f", p.coldness()));
        props.setProperty("meta.playtimeSec", String.valueOf(st.playtimeSec));
        props.setProperty("meta.savedAtIso", iso);

        // Full world & progression payload
        props.setProperty("timestamp", ts);
        props.setProperty("mapId", mapId.name());
        props.setProperty("mapTitle", mapId.title);
        props.setProperty("worldX", String.valueOf(p.worldX));
        props.setProperty("worldY", String.valueOf(p.worldY));
        props.setProperty("difficulty", diff.name());

        props.setProperty("playerClass", p.playerClass.name());
        props.setProperty("classTier", String.valueOf(p.classTier));
        props.setProperty("classTitle", p.currentClassTitle());
        props.setProperty("level", String.valueOf(p.stats.level));
        props.setProperty("xp", String.valueOf(p.stats.xp));
        props.setProperty("nextLevelXp", String.valueOf(p.stats.nextLevelXp));
        props.setProperty("maxHp", String.valueOf(p.stats.maxHp));
        props.setProperty("hp", String.valueOf(p.stats.hp));
        props.setProperty("maxSp", String.valueOf(p.stats.maxSp));
        props.setProperty("sp", String.valueOf(p.stats.sp));
        props.setProperty("atk", String.valueOf(p.stats.atk));
        props.setProperty("def", String.valueOf(p.stats.def));
        props.setProperty("spd", String.valueOf(p.stats.spd));
        props.setProperty("emp", String.valueOf(p.stats.emp));
        props.setProperty("calm", String.valueOf(p.calm));
        props.setProperty("coldness", String.format(Locale.ENGLISH, "%.3f", p.coldness()));
        props.setProperty("forceCount", String.valueOf(p.forceCount));
        props.setProperty("killCount", String.valueOf(p.killCount));
        props.setProperty("honestyScore", String.valueOf(p.honestyScore));
        props.setProperty("salves", String.valueOf(p.salves));

        props.setProperty("act", String.valueOf(st.act));
        props.setProperty("playtimeSec", String.valueOf(st.playtimeSec));
        props.setProperty("spokeHana", String.valueOf(st.spokeToHanaInKeep));
        props.setProperty("spokeSoren", String.valueOf(st.spokeToSorenInKeep));
        props.setProperty("confessedBlank", String.valueOf(st.confessedBlankPage));
        props.setProperty("unlockedMaps", joinEnumSet(st.unlockedMaps));
        props.setProperty("spokenMemories", String.join("|", st.spokenMemories));
        props.setProperty("seenCutscenes", String.join("|", st.seenCutscenes));
        props.setProperty("defeatedRoaming", String.join("|", st.defeatedRoaming));
        if (log != null) props.setProperty("dialogueLog", log.serialize());

        for (Map.Entry<String, StoryState.BossOutcome> e : st.bossOutcomes.entrySet()) {
            props.setProperty("boss." + e.getKey(), e.getValue().name());
        }
        int ci = 0;
        for (Map.Entry<String, String> e : st.journalClues.entrySet()) {
            props.setProperty("clueKey." + ci, e.getKey());
            props.setProperty("clueVal." + ci, e.getValue());
            ci++;
        }
        props.setProperty("clueCount", String.valueOf(ci));

        File dst = slotFile(s);
        try (OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(dst), StandardCharsets.UTF_8)) {
            props.store(w, "The Ledger of Veyr — Journey Journal (" + (s == AUTOSAVE_SLOT ? "Autosave" : ("Slot " + s)) + ")");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static SaveSnapshot load(Player p, StoryState st) {
        return load(mostRecentSlot(), p, st, null);
    }

    public static SaveSnapshot load(int slot, Player p, StoryState st, DialogueLog log) {
        int s = clampSlot(slot);
        if (!hasSave(s)) return null;
        Properties props = new Properties();
        try (InputStreamReader rdr = new InputStreamReader(new FileInputStream(slotFile(s)), StandardCharsets.UTF_8)) {
            props.load(rdr);
            SaveSnapshot snap = new SaveSnapshot();
            snap.slot = s;
            String mapRaw = props.getProperty("meta.mapId", props.getProperty("mapId", "")).trim();
            snap.mapId = MapId.valueOf(mapRaw);
            snap.worldX = intProp(props, "worldX", 14 * 48);
            snap.worldY = intProp(props, "worldY", 11 * 48);
            p.worldX = snap.worldX;
            p.worldY = snap.worldY;
            snap.difficulty = Difficulty.valueOf(props.getProperty("difficulty", Difficulty.NORMAL.name()));
            snap.timestamp = formatIsoTimestamp(props.getProperty("meta.savedAtIso", ""), props.getProperty("timestamp", ""));
            snap.playtimeSec = longProp(props, "meta.playtimeSec", longProp(props, "playtimeSec", 0L));

            String clsRaw = props.getProperty("meta.playerClass", props.getProperty("playerClass", PlayerClass.LOCKWRIGHT.name())).trim();
            p.applyClass(PlayerClass.valueOf(clsRaw));
            p.classTier = intProp(props, "classTier", 1);
            p.stats.level = intProp(props, "meta.level", intProp(props, "level", 1));
            p.stats.xp = intProp(props, "xp", 0);
            p.stats.nextLevelXp = intProp(props, "nextLevelXp", 40);
            p.stats.maxHp = intProp(props, "maxHp", p.stats.maxHp);
            p.stats.hp = Math.max(1, Math.min(p.stats.maxHp, intProp(props, "hp", p.stats.maxHp)));
            p.stats.maxSp = intProp(props, "maxSp", p.stats.maxSp);
            p.stats.sp = Math.max(0, Math.min(p.stats.maxSp, intProp(props, "sp", p.stats.maxSp)));
            p.stats.atk = intProp(props, "atk", p.stats.atk);
            p.stats.def = intProp(props, "def", p.stats.def);
            p.stats.spd = intProp(props, "spd", p.stats.spd);
            p.stats.emp = intProp(props, "emp", p.stats.emp);
            p.calm = intProp(props, "calm", 78);
            p.forceCount = intProp(props, "forceCount", 0);
            p.killCount = intProp(props, "killCount", 0);
            p.honestyScore = intProp(props, "honestyScore", 0);
            p.salves = intProp(props, "salves", 3);

            st.act = intProp(props, "meta.act", intProp(props, "act", 1));
            st.playtimeSec = snap.playtimeSec;
            st.spokeToHanaInKeep = Boolean.parseBoolean(props.getProperty("spokeHana", "false"));
            st.spokeToSorenInKeep = Boolean.parseBoolean(props.getProperty("spokeSoren", "false"));
            st.confessedBlankPage = Boolean.parseBoolean(props.getProperty("confessedBlank", "false"));

            st.unlockedMaps.clear();
            String uMaps = props.getProperty("unlockedMaps", "LOWLAND_PIER|GORGE_BRIDGE");
            for (String m : uMaps.split("\\|")) {
                if (!m.isBlank()) {
                    try { st.unlockedMaps.add(MapId.valueOf(m.trim())); } catch (Exception ignored) {}
                }
            }
            st.unlockedMaps.add(MapId.LOWLAND_PIER);

            st.spokenMemories.clear();
            for (String m : props.getProperty("spokenMemories", "").split("\\|")) if (!m.isBlank()) st.spokenMemories.add(m);
            st.seenCutscenes.clear();
            for (String m : props.getProperty("seenCutscenes", "").split("\\|")) if (!m.isBlank()) st.seenCutscenes.add(m);
            st.defeatedRoaming.clear();
            for (String m : props.getProperty("defeatedRoaming", "").split("\\|")) if (!m.isBlank()) st.defeatedRoaming.add(m);
            if (log != null) log.deserialize(props.getProperty("dialogueLog", ""));

            for (String k : new String[]{"voss", "marta", "dain", "soren"}) {
                String v = props.getProperty("boss." + k, "UNRESOLVED");
                try { st.bossOutcomes.put(k, StoryState.BossOutcome.valueOf(v)); } catch (Exception ignored) {}
            }
            st.journalClues.clear();
            int cc = intProp(props, "clueCount", 0);
            for (int i = 0; i < cc; i++) {
                String ck = props.getProperty("clueKey." + i);
                String cv = props.getProperty("clueVal." + i);
                if (ck != null && cv != null) st.journalClues.put(ck, cv);
            }
            snap.summary = peekSummary(s);
            return snap;
        } catch (Exception e) {
            return null;
        }
    }

    private static int intPropStrict(Properties p, String k, String fallbackVal) {
        String raw = p.getProperty(k, fallbackVal);
        if (raw == null || raw.isBlank()) throw new IllegalArgumentException("Missing int " + k);
        return Integer.parseInt(raw.trim());
    }

    private static int intProp(Properties p, String k, int def) {
        try { return Integer.parseInt(p.getProperty(k, String.valueOf(def)).trim()); }
        catch (Exception e) { return def; }
    }

    private static long longProp(Properties p, String k, long def) {
        try { return Long.parseLong(p.getProperty(k, String.valueOf(def)).trim()); }
        catch (Exception e) { return def; }
    }

    private static float floatProp(Properties p, String k, float def) {
        try { return Float.parseFloat(p.getProperty(k, String.valueOf(def)).trim()); }
        catch (Exception e) { return def; }
    }

    private static String joinEnumSet(java.util.Set<MapId> set) {
        StringBuilder sb = new StringBuilder();
        for (MapId m : set) {
            if (sb.length() > 0) sb.append('|');
            sb.append(m.name());
        }
        return sb.toString();
    }
}
