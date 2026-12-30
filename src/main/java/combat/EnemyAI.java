package combat;

import entity.Player;
import story.Loc;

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
        String eName = Loc.enemyName(e.id, e.name);
        if (e.canLayArms()) {
            return new Decision(ActionKind.STRIKE, 0.28f, false,
                Loc.t(eName + " lets the weapon dip. \"Say it plainly, then.\"",
                      eName + " ค่อยๆ ลดอาวุธลง \"มีอะไรก็พูดมาตรงๆ เหอะ\""));
        }

        if ("COUNTER STANCE".equals(e.intentLabel)) {
            e.counterStance = true;
            String line = "soren".equals(e.id)
                ? Loc.t("\"Same rhythm twice. Swing again and I'll take your wrist.\"",
                        "\"จังหวะเดิมซ้ำสองรอบแล้ว ฟันมาอีกครั้งผมตัดข้อมือคุณแน่\"")
                : (e.humanBoss ? Loc.t("\"Swinging blind! Come on—try that cut again!\"",
                                       "\"ฟันมั่วซั่วนักนะมึง! เข้ามา—ลองฟันท่าเดิมอีกทีดิ!\"")
                               : Loc.t(eName + " coils low, waiting to counter a direct lunge!",
                                       eName + " ย่อตัวต่ำ รอดักสวนกลับการพุ่งฟันตรงๆ!"));
            return new Decision(ActionKind.COUNTER_READY, 0.48f, false, line);
        }

        if ("IRON GUARD".equals(e.intentLabel) || "STEADY GUARD".equals(e.intentLabel)) {
            e.ironGuard = true;
            String line = switch (e.id) {
                case "soren" -> Loc.t("\"Rule One, chapter two. You wrote this stance yourself.\"",
                                      "\"กฎข้อหนึ่ง บทที่สอง คุณเป็นคนเขียนท่าตั้งรับนี้เองกับมือ\"");
                case "dain"  -> Loc.t("\"Still remember the Kalt drills, Sergeant?\"",
                                      "\"ยังจำท่าฝึกคาลท์ได้อยู่มั้ยวะ กุนซือ?\"");
                default      -> Loc.t(eName + " tightens guard against direct blows.",
                                      eName + " ตั้งการ์ดแน่นขึ้นรับแรงปะทะตรงๆ");
            };
            return new Decision(ActionKind.IRON_GUARD, 0f, false, line);
        }

        if ("SHARP FOCUS".equals(e.intentLabel)) {
            e.enraged = true;
            String line = "soren".equals(e.id)
                ? Loc.t("\"There's the Ledger. Drop the ferryman act.\"",
                        "\"นั่นไง เดอะเล็ดเจอร์ เลิกเล่นบทคนแจวเรือได้แล้ว\"")
                : (e.humanBoss ? Loc.t("\"Fine—stop holding back and finish it!\"",
                                       "\"เออดี—เลิกออมมือแล้วจบๆ กันตรงนี้เลยโว้ย!\"")
                               : Loc.t(eName + " bares teeth and presses harder!",
                                       eName + " แยกเขี้ยวโถมแรงบุกหนักขึ้น!"));
            return new Decision(ActionKind.RALLY_RAGE, 0.65f, false, line);
        }

        if (e.pierceGuardTelegraph) {
            String line = "soren".equals(e.id)
                ? Loc.t("\"Hiding behind your forearms won't clear this pass.\"",
                        "\"เอาแต่ยกแขนบังหน้าไปเรื่อยๆ มันเปิดช่องเขาไม่ได้หรอก\"")
                : (e.humanBoss ? Loc.t("\"Quit turtling up!\" A hooking strike slips past your guard!",
                                       "\"เลิกมุดหัวตั้งการ์ดสักทีโว้ย!\" คมอาวุธเกี่ยวทะลุการ์ดเข้ามา!")
                               : Loc.t(eName + " hooks right around your raised arms!",
                                       eName + " ตวัดอ้อมแขนที่ยกตั้งการ์ดเข้ามาเต็มๆ!"));
            return new Decision(ActionKind.GUARD_PIERCE, 1.15f, true, line);
        }

        if (e.heavyTelegraph) {
            String line = switch (e.id) {
                case "voss"  -> Loc.t("\"Stay off that coal crate!\" Voss throws his whole weight into a sweep!",
                                      "\"อย่าแตะลังถ่านกูโว้ย!\" วอสส์โถมทั้งตัวเหวี่ยงง้าวสุดแรง!");
                case "marta" -> Loc.t("\"Don't step near the hayloft!\" Marta swings the iron bar wide!",
                                      "\"อย่าเข้ามาใกล้โรงฟางนะ!\" มาร์ตาเหวี่ยงท่อนเหล็กฟาดสุดวง!");
                case "dain"  -> Loc.t("\"Do it cleanly, Bram!\" Dain lunges heavy and fast!",
                                      "\"ฟันให้จบสวยๆ สิวะบราม!\" เดนพุ่งโถมเข้ามาอย่างหนักหน่วง!");
                case "soren" -> Loc.t("Soren lunges with a razor Kalt thrust—his left shoulder dipping half an inch.",
                                      "โซเรนพุ่งแทงด้วยท่าคาลท์คมกริบ—ไหล่ซ้ายเขาตกลงครึ่งนิ้วอย่างเคย");
                default      -> Loc.t(eName + " charges with full weight!",
                                      eName + " พุ่งชนเข้ามาเต็มน้ำหนัก!");
            };
            float mult = diff == Difficulty.HARD ? 1.52f : 1.36f;
            return new Decision(ActionKind.HEAVY_CLEAVE, mult, false, line);
        }

        String reactive;
        if ("BLADE".equals(e.lastPlayerMove) && e.humanBoss) {
            reactive = "soren".equals(e.id)
                ? Loc.t("\"Same wrist angle. The ferryman was a lie.\"",
                        "\"องศาข้อมือเดิมเป๊ะ ไอ้บทคนแจวเรือมันเรื่องโกหกชัดๆ\"")
                : Loc.t("\"Too fast for a river hand... Who are you?\"",
                        "\"มือไวเกินคนแจวเรือแล้ว... แกเป็นใครกันแน่วะ?\"");
        } else if ("OPEN_HANDS".equals(e.lastPlayerMove) && e.humanBoss) {
            reactive = "soren".equals(e.id)
                ? Loc.t("\"Stop staring at my hands and fight.\"",
                        "\"เลิกจ้องมือผมแล้วสู้สักที\"")
                : Loc.t("\"Keep your hands where I can see them!\"",
                        "\"ยกมือไว้ให้กูเห็นชัดๆ นะโว้ย!\"");
        } else if (p.calm < 42 && e.humanBoss) {
            reactive = Loc.t("\"Your eyes went flat. Cold as the glacier.\"",
                             "\"ตาแกเย็นชืดไปแล้ว... เย็นพอๆ กับธารน้ำแข็งเลยว่ะ\"");
        } else {
            reactive = Loc.t(eName + " presses forward with a sharp strike.",
                             eName + " พุ่งโจมตีเข้ามาอย่างเฉียบคม");
        }
        return new Decision(ActionKind.STRIKE, 1.05f, false, reactive);
    }
}
