package util;

import java.util.*;
import java.util.function.Predicate;
import story.Loc;

/**
 * Zero-dependency UTF-8 TSV dialogue loader reading classpath-first files under resources/data/dialogue/:
 *   Schema: NODE_ID \t SPEAKER \t CONDITION_EXPR \t NEXT_ID \t TEXT_EN \t TEXT_TH
 * Writers can edit EN/TH cadence directly in TSV files without touching Java game logic.
 */
public final class TsvDialogueLoader {
    public static final String[] FILES = {
        "resources/data/dialogue/act1.tsv",
        "resources/data/dialogue/act2.tsv",
        "resources/data/dialogue/act3.tsv",
        "resources/data/dialogue/act4.tsv",
        "resources/data/dialogue/barks.tsv"
    };

    public static final class TsvRow {
        public final String nodeId;
        public final String speaker;
        public final String conditionExpr;
        public final String nextId;
        public final String textEn;
        public final String textTh;

        public TsvRow(String nodeId, String speaker, String conditionExpr, String nextId, String textEn, String textTh) {
            this.nodeId = nodeId;
            this.speaker = speaker;
            this.conditionExpr = conditionExpr;
            this.nextId = nextId;
            this.textEn = textEn;
            this.textTh = textTh;
        }

        public String localizedText() {
            if (Loc.isThai() && textTh != null && !textTh.isEmpty()) return textTh;
            return textEn;
        }
    }

    private static Map<String, TsvRow> rows;
    private static int loadedFiles = 0;

    private TsvDialogueLoader() {}

    private static synchronized void ensureLoaded() {
        if (rows != null) return;
        Map<String, TsvRow> map = new LinkedHashMap<>();
        int count = 0;
        for (String path : FILES) {
            String content = ResourceLoader.readText(path);
            if (content == null || content.isBlank()) continue;
            count++;
            String[] lines = content.split("\\r?\\n");
            for (int i = 0; i < lines.length; i++) {
                String line = lines[i];
                if (line.isBlank() || line.startsWith("#")) continue;
                if (i == 0 && line.startsWith("NODE_ID\t")) continue;
                String[] cols = line.split("\t", -1);
                if (cols.length < 6) continue;
                String id = cols[0].trim();
                if (id.isEmpty()) continue;
                map.put(id, new TsvRow(
                    id,
                    cols[1].trim(),
                    cols[2].trim(),
                    cols[3].trim(),
                    unescape(cols[4].trim()),
                    unescape(cols[5].trim())
                ));
            }
        }
        rows = Collections.unmodifiableMap(map);
        loadedFiles = count;
    }

    public static int loadedFileCount() {
        ensureLoaded();
        return loadedFiles;
    }

    public static int nodeCount() {
        ensureLoaded();
        return rows.size();
    }

    public static TsvRow get(String nodeId) {
        ensureLoaded();
        return nodeId == null ? null : rows.get(nodeId);
    }

    public static String text(String nodeId, String fallbackEn, String fallbackTh) {
        TsvRow r = get(nodeId);
        if (r != null) {
            String val = r.localizedText();
            if (val != null && !val.isEmpty()) return val;
        }
        return Loc.t(fallbackEn, fallbackTh);
    }

    public static String textOrEmpty(String nodeId) {
        TsvRow r = get(nodeId);
        return r != null ? r.localizedText() : "";
    }

    public static List<TsvRow> collectChain(String startId, Predicate<String> condEval) {
        ensureLoaded();
        List<TsvRow> out = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        String cur = startId;
        while (cur != null && !cur.isEmpty() && !"-".equals(cur) && visited.add(cur)) {
            TsvRow r = rows.get(cur);
            if (r == null) break;
            if (r.conditionExpr.isEmpty() || "-".equals(r.conditionExpr) || condEval == null || condEval.test(r.conditionExpr)) {
                out.add(r);
            }
            cur = r.nextId;
        }
        return out;
    }

    public static Collection<TsvRow> allRows() {
        ensureLoaded();
        return rows.values();
    }

    private static String unescape(String s) {
        return s.replace("\\n", "\n");
    }
}
