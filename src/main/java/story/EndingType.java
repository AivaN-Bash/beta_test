package story;

public enum EndingType {
    NONE("00", "", "", ""),
    SPRING_MELT(
        "01",
        "SPRING MELT",
        "MERCY ROUTE — MOVING FORWARD",
        "The iron sluice winches groan upward as Voss, Marta, and the townsfolk haul together in the snow, " +
        "clearing the pass before the glacier drops. Soren lowers his blade—he doesn't forgive you, because five years " +
        "don't mend in an afternoon—but he lets the worn notebook slip into the meltwater and waits for Veyr's judgment. " +
        "When the thaw reaches the gorge, you don't go back to hiding by the ferry dock. You stay in the valley to rebuild alongside Hana."
    ),
    RULE_FOUR(
        "02",
        "RULE FOUR",
        "RELAPSE ROUTE — BACK TO HIS OLD SELF",
        "The formal cuts failed, so you won ugly in the snow. Soren lay still beneath the sluice rail with a quiet, hollow smile: " +
        "\"There you are.\" You cranked the frozen weir open alone before the royal vanguard marched through the gap. " +
        "Veyr survived, yet Hana could not meet your eyes on the stairs. You picked the bloodied notebook out of the slush, " +
        "tucked it inside your coat, and walked north—right back to who you used to be."
    ),
    THE_DEBT(
        "03",
        "THE DEBT",
        "LIMBO ROUTE — STILL CAN'T MOVE ON",
        "Nobody else died on the catwalk. Soren lowered his sword in quiet disgust—telling you that you never cared about " +
        "saving Veyr, only about getting beaten until you felt clean—and vanished into the whiteout. " +
        "The sluice opened and Hana walked safely downriver, while you stayed behind alone in the empty gatehouse, " +
        "oiling the same frozen iron gears winter after winter—trapped in a penance nobody asked for."
    );

    public final String index;
    public final String title;
    public final String subtitle;
    public final String epilogue;

    EndingType(String index, String title, String subtitle, String epilogue) {
        this.index = index;
        this.title = title;
        this.subtitle = subtitle;
        this.epilogue = epilogue;
    }
}
