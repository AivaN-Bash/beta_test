package story;

import combat.CombatTell;
import combat.CombatTell.WordOption;
import entity.PlayerClass;
import java.util.*;
import util.MiniJson;
import util.ResourceLoader;
import util.TsvDialogueLoader;

/**
 * Classpath-first externalized JSON narrative & combat-tell loader:
 *  - resources/data/tells.json     -> all 10 enemies' EN/TH Combat Tells & butterfly tags
 *  - resources/data/dialogues.json -> EN/TH clues, class-voice reads, finite encounters, Act II micro-stories & Act III Hana mirror beat
 * Writers can edit Thai cadence or expand story scenes directly in JSON without recompiling Java.
 */
public final class StoryDataLoader {
    private static Map<String, Object> tellsRoot;
    private static Map<String, Object> dialoguesRoot;

    private StoryDataLoader() {}

    private static synchronized void ensureLoaded() {
        if (tellsRoot == null) {
            String raw = ResourceLoader.readText("resources/data/tells.json");
            tellsRoot = (raw != null) ? MiniJson.parseObject(raw) : Collections.emptyMap();
        }
        if (dialoguesRoot == null) {
            String raw = ResourceLoader.readText("resources/data/dialogues.json");
            dialoguesRoot = (raw != null) ? MiniJson.parseObject(raw) : Collections.emptyMap();
        }
    }

    public static int enemyTellGroupCount() {
        ensureLoaded();
        return tellsRoot.size();
    }

    public static int clueEntryCount() {
        ensureLoaded();
        Map<String, Object> clues = obj(dialoguesRoot, "clues");
        return clues.size();
    }

    @SuppressWarnings("unchecked")
    public static List<CombatTell> loadEnemyTells(String enemyId) {
        ensureLoaded();
        Object rawList = tellsRoot.get(enemyId);
        if (!(rawList instanceof List<?> list) || list.isEmpty()) return null;
        boolean th = Loc.isThai();
        List<CombatTell> out = new ArrayList<>();
        for (Object item : list) {
            if (!(item instanceof Map<?, ?> mObj)) continue;
            Map<String, Object> m = (Map<String, Object>) mObj;
            CombatTell.VisualCue cue = CombatTell.VisualCue.valueOf(str(m, "cue", "BREATH_CATCH"));
            String obs = pick(m, "obs", th);
            String line = pick(m, "line", th);
            List<WordOption> opts = new ArrayList<>();
            Object rawOpts = m.get("options");
            if (rawOpts instanceof List<?> oList) {
                for (Object oi : oList) {
                    if (!(oi instanceof Map<?, ?> omObj)) continue;
                    Map<String, Object> om = (Map<String, Object>) omObj;
                    String text = pick(om, "text", th);
                    int delta = (om.get("delta") instanceof Number n) ? n.intValue() : 0;
                    String reply = pick(om, "reply", th);
                    String bodyCue = pick(om, "bodyCue", th);
                    String tag = (om.get("tag") instanceof String ts && !ts.isBlank()) ? ts : null;
                    opts.add(new WordOption(text, delta, reply, bodyCue, tag));
                }
            }
            out.add(new CombatTell(cue, obs, line, opts.toArray(new WordOption[0])));
        }
        return out.isEmpty() ? null : out;
    }

    public static String clueField(String clueId, String field, String fallback) {
        ensureLoaded();
        String tsvPrefix = tsvPrefixForClue(clueId);
        if (tsvPrefix != null) {
            String suffix = switch (field) {
                case "title"   -> "_TITLE";
                case "inspect" -> "_INSPECT";
                case "journal" -> "_JOURNAL";
                default        -> "";
            };
            if (!suffix.isEmpty()) {
                String tsvVal = TsvDialogueLoader.textOrEmpty(tsvPrefix + suffix);
                if (!tsvVal.isEmpty()) return tsvVal;
            }
        }
        Map<String, Object> c = obj(obj(dialoguesRoot, "clues"), clueId);
        if (c.isEmpty()) return fallback;
        String val = pick(c, field, Loc.isThai());
        return val.isEmpty() ? fallback : val;
    }

    public static String clueClassVoice(String clueId, PlayerClass cls) {
        ensureLoaded();
        if (cls == null) return "";
        String tsvPrefix = tsvPrefixForClue(clueId);
        if (tsvPrefix != null) {
            String tsvVal = TsvDialogueLoader.textOrEmpty(tsvPrefix + "_" + cls.name());
            if (!tsvVal.isEmpty()) return tsvVal;
        }
        Map<String, Object> c = obj(obj(dialoguesRoot, "clues"), clueId);
        Map<String, Object> cv = obj(c, "classVoice");
        if (cv.isEmpty()) return "";
        return pick(cv, cls.name(), Loc.isThai());
    }

    private static String tsvPrefixForClue(String clueId) {
        if (clueId == null) return null;
        return switch (clueId) {
            case "hana_satchel"         -> "ACT1_CLUE_SATCHEL";
            case "supply_order"         -> "ACT1_CLUE_SUPPLY";
            case "hana_splinted_wrist"  -> "CLUE_HANA_WRIST";
            case "kalt_bunk_crest"      -> "CLUE_KALT_BUNK";
            case "hana_keep_ribbon"     -> "CLUE_HANA_RIBBON";
            case "kalt_supply_manifest" -> "CLUE_KALT_MANIFEST";
            case "kalt_manual_page"     -> "CLUE_LEDGER_P3";
            default                     -> null;
        };
    }

    public static String sceneClassVoice(String sceneKey, PlayerClass cls) {
        ensureLoaded();
        if (cls == null) return "";
        Map<String, Object> sc = obj(obj(dialoguesRoot, "classVoices"), sceneKey);
        if (sc.isEmpty()) return "";
        return pick(sc, cls.name(), Loc.isThai());
    }

    public static String text(String section, String key, String fallback) {
        ensureLoaded();
        Map<String, Object> sec = obj(dialoguesRoot, section);
        if (sec.isEmpty()) return fallback;
        String val = pick(sec, key, Loc.isThai());
        return val.isEmpty() ? fallback : val;
    }

    public static String encounterText(String enemyId, String field, String fallback) {
        ensureLoaded();
        Map<String, Object> enc = obj(obj(dialoguesRoot, "encounters"), enemyId);
        if (enc.isEmpty()) return fallback;
        String val = pick(enc, field, Loc.isThai());
        return val.isEmpty() ? fallback : val;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> obj(Map<String, Object> parent, String key) {
        if (parent == null) return Collections.emptyMap();
        Object v = parent.get(key);
        return (v instanceof Map<?, ?>) ? (Map<String, Object>) v : Collections.emptyMap();
    }

    private static String str(Map<String, Object> m, String key, String def) {
        Object v = m.get(key);
        return (v instanceof String s) ? s : def;
    }

    @SuppressWarnings("unchecked")
    private static String pick(Map<String, Object> m, String key, boolean th) {
        Object v = m.get(key);
        if (v instanceof Map<?, ?> lmObj) {
            Map<String, Object> lm = (Map<String, Object>) lmObj;
            Object chosen = lm.get(th ? "th" : "en");
            if (chosen instanceof String s && !s.isEmpty()) return s;
            Object alt = lm.get("en");
            return (alt instanceof String s) ? s : "";
        }
        return (v instanceof String s) ? s : "";
    }
}
