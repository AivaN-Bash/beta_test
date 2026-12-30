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
 * Clean, zero-dependency local Save/Load persistence stored in ledger_save.properties.
 * Triggered at any illuminated Save Ledger Pedestal in towns/passes or from Menu -> Save / Load.
 */
public final class SaveManager {
    private static final String SAVE_FILE = "ledger_save.properties";
    private static final String[] EN_MONTHS = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
    private static final String[] TH_MONTHS = {"ม.ค.","ก.พ.","มี.ค.","เม.ย.","พ.ค.","มิ.ย.","ก.ค.","ส.ค.","ก.ย.","ต.ค.","พ.ย.","ธ.ค."};

    public static String formatTimestamp(String raw) {
        if (raw == null || raw.isBlank()) return "";
        String out = raw.trim();
        if (Loc.isThai()) {
            for (int i = 0; i < 12; i++) {
                if (out.startsWith(EN_MONTHS[i] + " ")) return TH_MONTHS[i] + out.substring(EN_MONTHS[i].length());
            }
            return out;
        }
        // Convert legacy Windows Thai locale timestamps (e.g. "ธ.ค. 30 03:53") into crisp ASCII English!
        for (int i = 0; i < 12; i++) {
            if (out.startsWith(TH_MONTHS[i])) return EN_MONTHS[i] + out.substring(TH_MONTHS[i].length());
        }
        // Strip any stray non-ASCII characters in EN mode so BoldPixels NEVER renders tofu boxes!
        StringBuilder sb = new StringBuilder(out.length());
        for (int i = 0; i < out.length(); i++) {
            char c = out.charAt(i);
            if (c >= 32 && c <= 126) sb.append(c);
        }
        return sb.toString().trim();
    }

    public static final class SaveSnapshot {
        public MapId mapId;
        public int worldX, worldY;
        public Difficulty difficulty;
        public String timestamp;
        public String summary;
    }

    private static File saveFile() {
        return ResourceLoader.resolveUserFile(SAVE_FILE);
    }

    public static boolean hasSave() {
        File f = saveFile();
        return f.exists() && f.length() > 20;
    }

    public static String peekSummary() {
        if (!hasSave()) return Loc.t("No journal entry recorded yet.", "ยังไม่มีบันทึกการเดินทาง");
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(saveFile())) {
            props.load(in);
            String mapRaw = props.getProperty("mapId", MapId.LOWLAND_PIER.name());
            String loc;
            try { loc = Loc.mapTitle(MapId.valueOf(mapRaw)); }
            catch (Exception ex) { loc = props.getProperty("mapTitle", Loc.mapTitle(MapId.LOWLAND_PIER)); }
            String lvl = props.getProperty("level", "1");
            String clsRaw = props.getProperty("playerClass", "");
            int tier = intProp(props, "classTier", 1);
            boolean force = intProp(props, "calm", 78) < 42;
            String cls;
            try { cls = Loc.classTierTitle(PlayerClass.valueOf(clsRaw), tier, force); }
            catch (Exception ex) { cls = props.getProperty("classTitle", Loc.t("Ferryman", "คนแจวเรือ")); }
            String time = formatTimestamp(props.getProperty("timestamp", ""));
            String sep = Loc.isThai() ? "  |  " : "  -  ";
            return loc + sep + "Lv." + lvl + " " + cls + (time.isEmpty() ? "" : "  (" + time + ")");
        } catch (Exception e) {
            return Loc.t("Saved Journal Available", "มีบันทึกการเดินทางพร้อมโหลด");
        }
    }

    public static boolean save(MapId mapId, Player p, StoryState st, Difficulty diff) {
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

        try (FileOutputStream out = new FileOutputStream(saveFile())) {
            props.store(out, "The Ledger of Veyr — Journey Journal");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static SaveSnapshot load(Player p, StoryState st) {
        if (!hasSave()) return null;
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(saveFile())) {
            props.load(in);
            SaveSnapshot snap = new SaveSnapshot();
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
            for (String s : uMaps.split("\\|")) {
                if (!s.isBlank()) {
                    try { st.unlockedMaps.add(MapId.valueOf(s.trim())); } catch (Exception ignored) {}
                }
            }
            st.unlockedMaps.add(MapId.LOWLAND_PIER);

            st.spokenMemories.clear();
            for (String s : props.getProperty("spokenMemories", "").split("\\|")) if (!s.isBlank()) st.spokenMemories.add(s);
            st.seenCutscenes.clear();
            for (String s : props.getProperty("seenCutscenes", "").split("\\|")) if (!s.isBlank()) st.seenCutscenes.add(s);
            st.defeatedRoaming.clear();
            for (String s : props.getProperty("defeatedRoaming", "").split("\\|")) if (!s.isBlank()) st.defeatedRoaming.add(s);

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
            snap.summary = peekSummary();
            return snap;
        } catch (Exception e) {
            return null;
        }
    }

    private static int intProp(Properties p, String k, int def) {
        try { return Integer.parseInt(p.getProperty(k, String.valueOf(def)).trim()); }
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
