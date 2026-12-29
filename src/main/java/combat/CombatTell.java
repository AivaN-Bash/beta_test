package combat;

/**
 * Butterfly-Effect Lore Conversation Beat:
 * Every spoken line has its own hidden emotional weight, tailored enemy reply,
 * visible body-language cue, and optional story memory tag — ZERO visible trust points!
 */
public final class CombatTell {
    public enum VisualCue { SHAKING_GRIP, WIDE_STANCE, GUARD_FLINCH, BREATH_CATCH, EYES_AVERTED }

    public static final class WordOption {
        public final String spokenLine;
        public final int hiddenDelta;       // +2 deep truth, +1 cautious empathy, -1 cold/evasive
        public final String enemyReply;
        public final String bodyCue;        // quiet prose showing how they reacted (never "+1 Trust"!)
        public final String butterflyTag;   // optional memory saved for later NPCs/bosses

        public WordOption(String spokenLine, int hiddenDelta, String enemyReply, String bodyCue, String butterflyTag) {
            this.spokenLine = spokenLine;
            this.hiddenDelta = hiddenDelta;
            this.enemyReply = enemyReply;
            this.bodyCue = bodyCue;
            this.butterflyTag = butterflyTag;
        }
    }

    public final VisualCue cue;
    public final String observation;
    public final String enemyLine;
    public final WordOption[] options;

    public CombatTell(VisualCue cue, String observation, String enemyLine, WordOption[] options) {
        this.cue = cue;
        this.observation = observation;
        this.enemyLine = enemyLine;
        this.options = options;
    }

    // Convenience helper for tests/compat: index of highest-resonance honest reply
    public int bestOptionIndex() {
        int best = 0;
        for (int i = 1; i < options.length; i++) {
            if (options[i].hiddenDelta > options[best].hiddenDelta) best = i;
        }
        return best;
    }
}
