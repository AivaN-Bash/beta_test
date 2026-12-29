package combat;

public enum Difficulty {
    EASY("01", "EASY", -1, 0.82f, "Foes stay below your level; tells stay clear."),
    NORMAL("02", "NORMAL", 0, 1.00f, "Matched levels; foes adapt after a stun break."),
    HARD("03", "HARD", 2, 1.18f, "Foes sit +2..+3 levels above you and counter habits.");

    public final String index;
    public final String label;
    public final int levelOffset;
    public final float dmgScale;
    public final String summary;

    Difficulty(String index, String label, int levelOffset, float dmgScale, String summary) {
        this.index = index;
        this.label = label;
        this.levelOffset = levelOffset;
        this.dmgScale = dmgScale;
        this.summary = summary;
    }
}
