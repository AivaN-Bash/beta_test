package combat;

import entity.Player;

/**
 * Sharp, Readable Enemy Combat AI:
 *  - Punishes blind Attack spam with Counter Stance / Iron Guard
 *  - Punishes repeated passive Guard spam with Guard-Piercing Lunge
 *  - Presses advantage cleanly when Bram's HP drops below 42%
 *  - Gives crystal-clear 1-line NEXT MOVE hints so players always understand WHY & WHAT to do!
 */
public final class EnemyAI {
    public enum ActionKind { STRIKE, HEAVY_CLEAVE, IRON_GUARD, COUNTER_READY, GUARD_PIERCE, RALLY_RAGE }

    public static final class Decision {
        public final ActionKind kind;
        public final float dmgMultiplier;
        public final boolean piercesGuard;
        public final String bark;

        public Decision(ActionKind kind, float dmgMultiplier, boolean piercesGuard, String bark) {
            this.kind = kind;
            this.dmgMultiplier = dmgMultiplier;
            this.piercesGuard = piercesGuard;
            this.bark = bark;
        }
    }

    public static void prepareNextIntent(EnemyUnit e, Player p, Difficulty diff, int turn) {
        e.heavyTelegraph = false;
        e.pierceGuardTelegraph = false;
        float hpRatio = (float) e.hp / Math.max(1, e.maxHp);
        float playerHpRatio = (float) p.stats.hp / Math.max(1, p.stats.maxHp);

        if (e.canLayArms()) {
            e.intentLabel = "WAVERING";
            e.intentHint = "Guard lowered — Offer Mercy to end peacefully";
            return;
        }

        if (diff == Difficulty.EASY) {
            if (turn % 3 == 0) {
                e.intentLabel = "HEAVY BLOW";
                e.intentHint = "Big hit coming — Guard to cut damage!";
                e.heavyTelegraph = true;
            } else {
                e.intentLabel = "STRIKE";
                e.intentHint = "Steady attack";
            }
            return;
        }

        // Sharp Counter-Play: Punish Attack spam on bosses & sharp enemies!
        if (e.consecutiveBladeTurns >= 2 && !e.counterStance && e.crackedTurns == 0 && (e.humanBoss || diff == Difficulty.HARD)) {
            e.intentLabel = "COUNTER STANCE";
            e.intentHint = "Watching for Attack — use Skills, Talk, or Guard!";
            return;
        }

        // Sharp Counter-Play: Punish passive Guard spam!
        if (e.consecutiveGuardTurns >= 2) {
            e.intentLabel = "GUARD BREAKER";
            e.intentHint = "Cuts through Guard — strike WEAK or Heal!";
            e.pierceGuardTelegraph = true;
            return;
        }

        // Sharp Hard/Normal Pressure on low player HP
        if (playerHpRatio < 0.42f && (diff == Difficulty.HARD || turn % 2 == 0)) {
            e.intentLabel = "PRESSING BLOW";
            e.intentHint = "Targeting low HP — Guard or drink Tonic!";
            e.heavyTelegraph = true;
            return;
        }

        if (diff == Difficulty.HARD) {
            if (e.forceHitsTaken >= 2 && !e.ironGuard && e.crackedTurns == 0 && turn % 2 == 0) {
                e.intentLabel = "IRON GUARD";
                e.intentHint = "Bracing armor — hit WEAK to crack guard!";
                return;
            }
            if (hpRatio < 0.48f && !e.enraged) {
                e.intentLabel = "SHARP FOCUS";
                e.intentHint = "Building rage — Steady Breath calms them";
                return;
            }
            if (turn % 3 == 0) {
                e.intentLabel = "HEAVY BLOW";
                e.intentHint = "Heavy strike incoming — Guard!";
                e.heavyTelegraph = true;
                return;
            }
        } else { // NORMAL
            if (e.timesCracked >= 1 && !e.ironGuard && e.crackedTurns == 0 && turn % 3 == 1) {
                e.intentLabel = "STEADY GUARD";
                e.intentHint = "Bracing — hit WEAK or Talk";
                return;
            }
            if (hpRatio < 0.45f && turn % 2 == 0) {
                e.intentLabel = "HEAVY BLOW";
                e.intentHint = "Desperate heavy hit — Guard!";
                e.heavyTelegraph = true;
                return;
            }
        }

        e.intentLabel = "STRIKE";
        e.intentHint = "Direct strike";
    }

    public static Decision executeTurn(EnemyUnit e, Player p, Difficulty diff, int turn) {
        if (e.canLayArms()) {
            return new Decision(ActionKind.STRIKE, 0.28f, false,
                e.name + " lets the weapon dip. \"Say it plainly, then.\"");
        }

        if ("COUNTER STANCE".equals(e.intentLabel)) {
            e.counterStance = true;
            String line = "soren".equals(e.id)
                ? "\"Same rhythm twice. Swing again and I'll take your wrist.\""
                : (e.humanBoss ? "\"Swinging blind! Come on—try that cut again!\""
                               : e.name + " coils low, waiting to counter a direct lunge!");
            return new Decision(ActionKind.COUNTER_READY, 0.48f, false, line);
        }

        if ("IRON GUARD".equals(e.intentLabel) || "STEADY GUARD".equals(e.intentLabel)) {
            e.ironGuard = true;
            String line = switch (e.id) {
                case "soren" -> "\"Rule One, chapter two. You wrote this stance yourself.\"";
                case "dain"  -> "\"Still remember the Kalt drills, Sergeant?\"";
                default      -> e.name + " tightens guard against direct blows.";
            };
            return new Decision(ActionKind.IRON_GUARD, 0f, false, line);
        }

        if ("SHARP FOCUS".equals(e.intentLabel)) {
            e.enraged = true;
            String line = "soren".equals(e.id)
                ? "\"There's the Ledger. Drop the ferryman act.\""
                : (e.humanBoss ? "\"Fine—stop holding back and finish it!\""
                               : e.name + " bares teeth and presses harder!");
            return new Decision(ActionKind.RALLY_RAGE, 0.65f, false, line);
        }

        if (e.pierceGuardTelegraph) {
            String line = "soren".equals(e.id)
                ? "\"Hiding behind your forearms won't clear this pass.\""
                : (e.humanBoss ? "\"Quit turtling up!\" A hooking strike slips past your guard!"
                               : e.name + " hooks right around your raised arms!");
            return new Decision(ActionKind.GUARD_PIERCE, 1.15f, true, line);
        }

        if (e.heavyTelegraph) {
            String line = switch (e.id) {
                case "voss"  -> "\"Stay off that coal crate!\" Voss throws his whole weight into a sweep!";
                case "marta" -> "\"Don't step near the hayloft!\" Marta swings the iron bar wide!";
                case "dain"  -> "\"Do it cleanly, Bram!\" Dain lunges heavy and fast!";
                case "soren" -> "Soren lunges with a razor Kalt thrust—his left shoulder dipping half an inch.";
                default      -> e.name + " charges with full weight!";
            };
            float mult = diff == Difficulty.HARD ? 1.52f : 1.36f;
            return new Decision(ActionKind.HEAVY_CLEAVE, mult, false, line);
        }

        String reactive;
        if ("BLADE".equals(e.lastPlayerMove) && e.humanBoss) {
            reactive = "soren".equals(e.id)
                ? "\"Same wrist angle. The ferryman was a lie.\""
                : "\"Too fast for a river hand... Who are you?\"";
        } else if ("OPEN_HANDS".equals(e.lastPlayerMove) && e.humanBoss) {
            reactive = "soren".equals(e.id)
                ? "\"Stop staring at my hands and fight.\""
                : "\"Keep your hands where I can see them!\"";
        } else if (p.calm < 42 && e.humanBoss) {
            reactive = "\"Your eyes went flat. Cold as the glacier.\"";
        } else {
            reactive = e.name + " presses forward with a sharp strike.";
        }
        return new Decision(ActionKind.STRIKE, 1.05f, false, reactive);
    }
}
