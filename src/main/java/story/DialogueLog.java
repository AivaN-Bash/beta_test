package story;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Rolling Dialogue & Mystery History Log (last 80 spoken story/boss lines)
 * accessible anytime via [H] or Menu -> History so players can review early Dark-style clues.
 */
public final class DialogueLog {
    public static final int MAX_ENTRIES = 80;
    private static final int MAX_SAVED = 32;

    public static final class Entry {
        public final String speaker;
        public final String text;
        public final String location;

        public Entry(String speaker, String text, String location) {
            this.speaker = speaker == null ? "" : speaker;
            this.text = text == null ? "" : text;
            this.location = location == null ? "" : location;
        }
    }

    private final List<Entry> entries = new ArrayList<>();

    public void clear() {
        entries.clear();
    }

    public int size() {
        return entries.size();
    }

    public void record(String speaker, String text, String location) {
        if (text == null || text.isBlank()) return;
        String sp = (speaker == null || speaker.isBlank()) ? "Ledger" : speaker.trim();
        String tx = text.trim();
        String loc = location == null ? "" : location.trim();
        if (!entries.isEmpty()) {
            Entry last = entries.get(entries.size() - 1);
            if (last.speaker.equals(sp) && last.text.equals(tx)) return;
        }
        entries.add(new Entry(sp, tx, loc));
        while (entries.size() > MAX_ENTRIES) entries.remove(0);
    }

    public List<Entry> entriesNewestFirst() {
        List<Entry> copy = new ArrayList<>(entries);
        Collections.reverse(copy);
        return copy;
    }

    public String serialize() {
        int start = Math.max(0, entries.size() - MAX_SAVED);
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < entries.size(); i++) {
            Entry e = entries.get(i);
            if (sb.length() > 0) sb.append('\n');
            sb.append(esc(e.location)).append('\t').append(esc(e.speaker)).append('\t').append(esc(e.text));
        }
        return sb.toString();
    }

    public void deserialize(String raw) {
        entries.clear();
        if (raw == null || raw.isBlank()) return;
        for (String line : raw.split("\n")) {
            String[] parts = line.split("\t", 3);
            if (parts.length == 3) {
                record(unesc(parts[1]), unesc(parts[2]), unesc(parts[0]));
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
