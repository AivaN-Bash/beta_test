package story;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import world.MapId;

/**
 * 60-Entry Ring Buffer Dialogue & Mystery History Log capturing (speaker, text, mapId)
 * during cutscenes, NPC conversations, clue inspections, and boss talk-backs.
 * Re-localizes map locations live whenever the player toggles [L] EN/TH.
 */
public final class DialogueLog {
    public static final int MAX_ENTRIES = 60;

    public static final class Entry {
        public final String speaker;
        public final String text;
        public final String mapIdRaw;
        public final String location;

        public Entry(String speaker, String text, String location) {
            this(speaker, text, "", location);
        }

        public Entry(String speaker, String text, String mapIdRaw, String location) {
            this.speaker = speaker == null ? "" : speaker;
            this.text = text == null ? "" : text;
            this.mapIdRaw = mapIdRaw == null ? "" : mapIdRaw;
            this.location = location == null ? "" : location;
        }

        public String displayLocation() {
            if (!mapIdRaw.isEmpty()) {
                try { return Loc.mapTitle(MapId.valueOf(mapIdRaw)); }
                catch (Exception ignored) {}
            }
            return location;
        }
    }

    private final List<Entry> entries = new ArrayList<>();

    public void clear() {
        entries.clear();
    }

    public int size() {
        return entries.size();
    }

    public void record(String speaker, String text, MapId mapId) {
        String raw = mapId == null ? "" : mapId.name();
        String loc = mapId == null ? "" : Loc.mapTitle(mapId);
        recordInternal(speaker, text, raw, loc);
    }

    public void record(String speaker, String text, String location) {
        recordInternal(speaker, text, "", location);
    }

    private void recordInternal(String speaker, String text, String mapIdRaw, String location) {
        if (text == null || text.isBlank()) return;
        String sp = (speaker == null || speaker.isBlank()) ? "Ledger" : speaker.trim();
        String tx = text.trim();
        String loc = location == null ? "" : location.trim();
        String raw = mapIdRaw == null ? "" : mapIdRaw.trim();
        if (!entries.isEmpty()) {
            Entry last = entries.get(entries.size() - 1);
            if (last.speaker.equals(sp) && last.text.equals(tx)) return;
        }
        entries.add(new Entry(sp, tx, raw, loc));
        while (entries.size() > MAX_ENTRIES) entries.remove(0);
    }

    public List<Entry> entriesNewestFirst() {
        List<Entry> copy = new ArrayList<>(entries);
        Collections.reverse(copy);
        return copy;
    }

    public String serialize() {
        int start = Math.max(0, entries.size() - MAX_ENTRIES);
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < entries.size(); i++) {
            Entry e = entries.get(i);
            if (sb.length() > 0) sb.append('\n');
            sb.append(esc(e.mapIdRaw)).append('\t')
              .append(esc(e.location)).append('\t')
              .append(esc(e.speaker)).append('\t')
              .append(esc(e.text));
        }
        return sb.toString();
    }

    public void deserialize(String raw) {
        entries.clear();
        if (raw == null || raw.isBlank()) return;
        for (String line : raw.split("\n")) {
            String[] p4 = line.split("\t", 4);
            if (p4.length == 4) {
                recordInternal(unesc(p4[2]), unesc(p4[3]), unesc(p4[0]), unesc(p4[1]));
            } else {
                String[] p3 = line.split("\t", 3);
                if (p3.length == 3) {
                    recordInternal(unesc(p3[1]), unesc(p3[2]), "", unesc(p3[0]));
                }
            }
        }
    }

    private static String esc(String s) {
        return s.replace("\\", "\\\\").replace("\t", " ").replace("\n", " ");
    }

    private static String unesc(String s) {
        return s.replace("\\\\", "\\");
    }
}
