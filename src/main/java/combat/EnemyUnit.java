package combat;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public final class EnemyUnit {
    public final String id;
    public final String name;
    public final String title;
    public final String spriteKey;
    public final boolean humanBoss;
    public final boolean femaleVoice;

    public int level;
    public int maxHp;
    public int hp;
    public int atk;
    public int def;
    public int spd;
    public int xpReward;

    public final Set<DamageType> weaknesses;
    public final Set<DamageType> resistances;
    public final Set<DamageType> revealedWeaknesses = EnumSet.noneOf(DamageType.class);

    // Sharp tactical states (NO easy Persona full-turn Stun!)
    public int crackedTurns = 0;   // Weakness hit breaks guard (-35% DEF & disrupts charged windups!)
    public boolean ironGuard = false;
    public boolean counterStance = false; // Punishes blind basic Attack spam!
    public boolean enraged = false;
    public boolean spared = false;
    public boolean softenedThisTurn = false;
    public boolean deepSoftenedThisTurn = false; // Deep empathy read (+2/+3 Talk) breaks enemy windup momentum!
    public boolean intentDisrupted = false; // WEAK hit cancelled enemy's telegraphed special!
    public boolean baitOpening = false;     // Capt. Dain intentionally leaves ribs open!
    public boolean blindedPlayer = false;   // Marta's Flour Cloud dims next basic Attack!
    public boolean offBalance = false;      // Set by Timed Brace; grants +1 bonus Trust on accurate next-turn Talk!

    // Hidden emotional trust score — NEVER displayed as numbers! Guided purely by words & mood!
    public int trust = 0;
    public final int trustGoal;
    public final List<CombatTell> tells;
    public int tellCursor = 0;

    // Sharp reactive AI memory
    public int forceHitsTaken = 0;
    public int consecutiveBladeTurns = 0;
    public int consecutiveGuardTurns = 0;
    public int recentBladeMask = 0; // 4-turn sliding bitmask of player Blade/Force moves
    public EnemyAI.ActionKind lastExecutedKind = null;
    public int timesCracked = 0;
    public int watchCount = 0;
    public String lastPlayerMove = "";
    public EnemyAI.ActionKind plannedKind = EnemyAI.ActionKind.STRIKE;
    public String intentLabel = "STRIKE";
    public String intentHint = "Direct strike";
    public boolean heavyTelegraph = false;
    public boolean pierceGuardTelegraph = false;
    public int spDrainTelegraph = 0;

    public EnemyUnit(String id, String name, String title, String spriteKey,
                     boolean humanBoss, boolean femaleVoice,
                     int baseHp, int baseAtk, int baseDef, int baseSpd, int xpReward,
                     Set<DamageType> weaknesses, Set<DamageType> resistances,
                     int trustGoal, List<CombatTell> tells) {
        this.id = id;
        this.name = name;
        this.title = title;
        this.spriteKey = spriteKey;
        this.humanBoss = humanBoss;
        this.femaleVoice = femaleVoice;
        this.maxHp = baseHp;
        this.hp = baseHp;
        this.atk = baseAtk;
        this.def = baseDef;
        this.spd = baseSpd;
        this.xpReward = xpReward;
        this.weaknesses = EnumSet.copyOf(weaknesses);
        this.resistances = resistances.isEmpty() ? EnumSet.noneOf(DamageType.class) : EnumSet.copyOf(resistances);
        this.trustGoal = trustGoal;
        this.tells = tells;
    }

    public void scaleTo(int playerLevel, Difficulty diff) {
        int bonus = (diff == Difficulty.HARD && humanBoss) ? 3 : diff.levelOffset;
        this.level = Math.max(1, playerLevel + bonus);
        int delta = Math.max(0, this.level - 1);
        float hpMult = (diff == Difficulty.EASY) ? 0.85f : (diff == Difficulty.HARD ? 1.14f : 1.0f);
        this.maxHp = Math.round((this.maxHp + delta * 18) * hpMult);
        this.hp = this.maxHp;
        this.atk = Math.round((this.atk + delta * 3) * diff.dmgScale);
        this.def = this.def + Math.round(delta * 1.5f);
        this.spd = this.spd + delta;
        this.xpReward = this.xpReward + delta * 11;
    }

    public String moodLabel() {
        if (canLayArms()) return "Guard Lowered";
        if (counterStance) return "Reading Blade";
        if (crackedTurns > 0) return "Guard Cracked";
        if (enraged) return "Bristling";
        if (trust == 0) {
            return switch (id) {
                case "voss" -> "Shivering";
                case "marta" -> "Cornered";
                case "dain" -> "Hollow";
                case "soren" -> "Measured";
                case "mire_boar", "gorge_hound" -> "Hungry";
                default -> "Alert";
            };
        }
        if (trust * 2 < trustGoal) return "Hesitant";
        return "Listening";
    }

    public CombatTell currentTell() {
        if (tells == null || tells.isEmpty()) return null;
        return tells.get(Math.min(tellCursor, tells.size() - 1));
    }

    public void advanceTell() {
        if (tells != null && !tells.isEmpty()) {
            tellCursor = (tellCursor + 1) % tells.size();
        }
    }

    public boolean canLayArms() {
        return trust >= trustGoal;
    }

    public boolean isDefeated() {
        return hp <= 0 || spared;
    }
}
