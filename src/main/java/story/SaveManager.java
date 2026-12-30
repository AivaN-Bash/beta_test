package story;

import combat.Difficulty;
import entity.Player;
import entity.PlayerClass;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import util.ResourceLoader;
import world.MapId;

/**
 * Multi-Slot (4 Slots) Local Save/Load Persistence for THE LEDGER OF VEYR:
 *  - Supports branching Act III -> Act IV saves to explore all 3 endings cleanly
 *  - Migrates legacy single-file ledger_save.properties transparently into Slot 1
 *  - Persists Dialogue History Log, coldness tint metadata, clues, and butterfly memories
 */
public final class SaveManager {
    public static final int SLOT_COUNT = 4;
    private static final String LEGACY_SAVE_FILE = "ledger_save.properties";
    private static final String[] EN_MONTHS = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
    private static final String[] TH_MONTHS = {"ม.ค.","ก.พ.","มี.ค.","เม.ย.","พ.ค.","มิ.ย.","ก.ค.","ส.ค.","ก.ย.","ต.ค.","พ.ย.","ธ.ค."};

    public static final class SlotMeta {
        public final int slot;
        public final boolean occupied;
        public final String indexLabel;
        public final String mapTitle;
        public final int act;
        public final int level;
        public final String classTitle;
        public final String timestamp;
        public final float coldness;
        public final int wardKeys;
        public final long lastModified;
        public final String summary;

        public SlotMeta(int slot, boolean occupied, String mapTitle, int act, int level,
                        String classTitle, String timestamp, float coldness, int wardKeys,
                        long lastModified, String summary) {
            this.slot = slot;
            this.occupied = occupied;
            this.indexLabel = String.format("%02d /%02d", slot, SLOT_COUNT);
            this.mapTitle = mapTitle;
            this.act = act;
            this.level = level;
            this.classTitle = classTitle;
            this.timestamp = timestamp;
            this.coldness = coldness;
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
        public String summary;
    }

    private static int clampSlot(int slot) {
        return Math.max(1, Math.min(SLOT_COUNT, slot));
    }

    private static File slotFile(int slot) {
        int s = clampSlot(slot);
        File f = ResourceLoader.resolveUserFile("ledger_save_slot" + s + ".properties");
        if (s == 1 && (!f.exists() || f.length() <= 20)) {
            File legacy = ResourceLoader.resolveUserFile(LEGACY_SAVE_FILE);
            if (legacy.exists() && legacy.length() > 20) return legacy;
        }
        return f;
    }

    private static File writableSlotFile(int slot) {
        return ResourceLoader.resolveUserFile("ledger_save_slot" + clampSlot(slot) + ".properties");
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
        File f = slotFile(slot);
        return f.exists() && f.length() > 20;
    }

    public static boolean hasAnySave() {
        for (int s = 1; s <= SLOT_COUNT; s++) {
            if (hasSave(s)) return true;
        }
        return false;
    }

    public static int mostRecentSlot() {
        int best = 1;
        long latest = -1L;
        for (int s = 1; s <= SLOT_COUNT; s++) {
            File f = slotFile(s);
            if (f.exists() && f.length() > 20 && f.lastModified() > latest) {
                latest = f.lastModified();
                best = s;
            }
        }
        return best;
    }

    public static SlotMeta peekSlot(int slot) {
        int s = clampSlot(slot);
        File f = slotFile(s);
        if (!f.exists() || f.length() <= 20) {
            return new SlotMeta(s, false, Loc.t("Empty Ledger Page", "หน้าสมุดว่างเปล่า"),
                0, 0, "", "", 0f, 0, 0L, Loc.t("Empty Ledger Page", "หน้าสมุดว่างเปล่า"));
        }
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(f)) {
            props.load(in);
            String mapRaw = props.getProperty("mapId", MapId.LOWLAND_PIER.name());
            String loc;
            try { loc = Loc.mapTitle(MapId.valueOf(mapRaw)); }
            catch (Exception ex) { loc = props.getProperty("mapTitle", Loc.mapTitle(MapId.LOWLAND_PIER)); }
            int lvl = intProp(props, "level", 1);
            int act = intProp(props, "act", 1);
            String clsRaw = props.getProperty("playerClass", "");
            int tier = intProp(props, "classTier", 1);
            int calm = intProp(props, "calm", 78);
            int forceCount = intProp(props, "forceCount", 0);
            int killCount = intProp(props, "killCount", 0);
            boolean force = forceCount >= 4 || killCount >= 1 || calm < 45;
            float coldness = floatProp(props, "coldness",
                Math.max(0f, Math.min(1f, killCount * 0.38f + Math.max(0, forceCount - 1) * 0.07f * 0.55f + Math.max(0, 72 - calm) / 90f * 0.45f)));
            int keys = 0;
            for (String b : new String[]{"voss", "marta", "dain"}) {
                if (!"UNRESOLVED".equals(props.getProperty("boss." + b, "UNRESOLVED"))) keys++;
            }
            String cls;
            try { cls = Loc.classTierTitle(PlayerClass.valueOf(clsRaw), tier, force); }
            catch (Exception ex) { cls = props.getProperty("classTitle", Loc.t("Ferryman", "คนแจวเรือ")); }
            String time = formatTimestamp(props.getProperty("timestamp", ""));
            String sep = Loc.isThai() ? "  |  " : "  -  ";
            String sum = loc + sep + "Lv." + lvl + " " + cls + (time.isEmpty() ? "" : "  (" + time + ")");
            return new SlotMeta(s, true, loc, act, lvl, cls, time, coldness, keys, f.lastModified(), sum);
        } catch (Exception e) {
            return new SlotMeta(s, true, Loc.t("Saved Journal", "บันทึกการเดินทาง"),
                1, 1, "", "", 0f, 0, f.lastModified(), Loc.t("Saved Journal Available", "มีบันทึกพร้อมโหลด"));
        }
    }

    public static String peekSummary() {
        if (!hasAnySave()) return Loc.t("No journal entry recorded yet.", "ยังไม่มีบันทึกการเดินทาง");
        return peekSlot(mostRecentSlot()).summary;
    }

    public static String peekSummary(int slot) {
        return peekSlot(slot).summary;
    }

    public static boolean save(MapId mapId, Player p, StoryState st, Difficulty diff) {
        return save(1, mapId, p, st, diff, null);
    }

    public static boolean save(int slot, MapId mapId, Player p, StoryState st, Difficulty diff, DialogueLog log) {
        Properties props = new Properties();
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMM dd HH:mm", Locale.ENGLISH));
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

        try (FileOutputStream out = new FileOutputStream(writableSlotFile(slot))) {
            props.store(out, "The Ledger of Veyr — Journey Journal (Slot " + clampSlot(slot) + ")");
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
        try (FileInputStream in = new FileInputStream(slotFile(s))) {
            props.load(in);
            SaveSnapshot snap = new SaveSnapshot();
            snap.slot = s;
            snap.mapId = MapId.valueOf(props.getProperty("mapId", MapId.LOWLAND_PIER.name()));
            snap.worldX = intProp(props, "worldX", 14 * 48);
            snap.worldY = intProp(props, "worldY", 11 * 48);
            snap.difficulty = Difficulty.valueOf(props.getProperty("difficulty", Difficulty.NORMAL.name()));
            snap.timestamp = props.getProperty("timestamp", "");

            p.applyClass(PlayerClass.valueOf(props.getProperty("playerClass", PlayerClass.LOCKWRIGHT.name())));
            p.classTier = intProp(props, "classTier", 1);
            p.stats.level = intProp(props, "level", 1);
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

            st.act = intProp(props, "act", 1);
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

    private static int intProp(Properties p, String k, int def) {
        try { return Integer.parseInt(p.getProperty(k, String.valueOf(def)).trim()); }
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
