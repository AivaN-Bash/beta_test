package story;

public final class DialogueNode {
    public final String speaker;
    public final String text;
    public final String voiceKey; // e.g., "m_greet", "f_refusal", null
    public final String[] choices; // optional branch choices on final line
    public final String combatEnemyId; // non-null starts combat after node finishes
    public final boolean healsPlayer;
    public final boolean grantsSalve;
    public final boolean triggersPromotion;
    public final boolean unlocksClearing;
    public final boolean triggersEnding;

    public DialogueNode(String speaker, String text, String voiceKey) {
        this(speaker, text, voiceKey, null, null, false, false, false, false, false);
    }

    public DialogueNode(String speaker, String text, String voiceKey, String[] choices,
                        String combatEnemyId, boolean healsPlayer, boolean grantsSalve,
                        boolean triggersPromotion, boolean unlocksClearing, boolean triggersEnding) {
        this.speaker = speaker;
        this.text = text;
        this.voiceKey = voiceKey;
        this.choices = choices;
        this.combatEnemyId = combatEnemyId;
        this.healsPlayer = healsPlayer;
        this.grantsSalve = grantsSalve;
        this.triggersPromotion = triggersPromotion;
        this.unlocksClearing = unlocksClearing;
        this.triggersEnding = triggersEnding;
    }
}
