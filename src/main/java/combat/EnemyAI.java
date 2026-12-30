package combat;

import entity.Player;
import story.Loc;

/**
 * Archetype-Driven Tactical Enemy Combat AI for THE LEDGER OF VEYR:
 *  - Every boss & regional monster uses distinct signature skills tied to its personality & lore
 *  - Telegraph-and-Counterplay chess loop:
 *      * HEAVY_CLEAVE / SP_CHILL / SELF_HEAL -> Guard to negate/absorb OR hit WEAK with a Skill to DISRUPT!
 *      * COUNTER_READY -> Punishes blind basic Attack spam; counter with Skills, Talk, or Guard!
 *      * GUARD_PIERCE  -> Punishes passive 2-turn Guard turtling; hit WEAK to disrupt or Heal!
 *      * IRON_GUARD    -> Halves physical Force; shatter with WEAK Skills or Talk!
 *      * BAIT_OPENING  -> Capt. Dain drops his ribs open (+1.35x Steel dmg OR huge Talk breakthrough!)
 *      * BLIND_STRIKE  -> Marta's Flour Cloud dims next basic Attack; answer with Skills, Talk, or Guard!
 */
public final class EnemyAI {
    public enum ActionKind {
        STRIKE,
        HEAVY_CLEAVE,
        IRON_GUARD,
        COUNTER_READY,
        GUARD_PIERCE,
        SP_CHILL,
        SELF_HEAL,
        BLIND_STRIKE,
        BAIT_OPENING,
        RALLY_RAGE
    }

    public static final class Decision {
        public final ActionKind kind;
        public final float dmgMultiplier;
        public final boolean piercesGuard;
        public final int spDrain;
        public final float selfHealFrac;
        public final boolean blindsNextBasic;
        public final String vfxOverride;
        public final String bark;

        public Decision(ActionKind kind, float dmgMultiplier, boolean piercesGuard,
                        int spDrain, float selfHealFrac, boolean blindsNextBasic,
                        String vfxOverride, String bark) {
            this.kind = kind;
            this.dmgMultiplier = dmgMultiplier;
            this.piercesGuard = piercesGuard;
            this.spDrain = spDrain;
            this.selfHealFrac = selfHealFrac;
            this.blindsNextBasic = blindsNextBasic;
            this.vfxOverride = vfxOverride;
            this.bark = bark;
        }
    }

    private static void plan(EnemyUnit e, ActionKind kind, String label, String hint,
                             boolean heavy, boolean pierce, int spDrain) {
        e.plannedKind = kind;
        e.intentLabel = label;
        e.intentHint = hint;
        e.heavyTelegraph = heavy;
        e.pierceGuardTelegraph = pierce;
        e.spDrainTelegraph = spDrain;
    }

    public static void prepareNextIntent(EnemyUnit e, Player p, Difficulty diff, int turn) {
        e.heavyTelegraph = false;
        e.pierceGuardTelegraph = false;
        e.spDrainTelegraph = 0;
        e.intentDisrupted = false;
        e.baitOpening = false;

        float hpRatio = (float) e.hp / Math.max(1, e.maxHp);
        float playerHpRatio = (float) p.stats.hp / Math.max(1, p.stats.maxHp);
        boolean hard = (diff == Difficulty.HARD);
        boolean easy = (diff == Difficulty.EASY);
        boolean mixedForceTempo = Integer.bitCount(e.recentBladeMask & 0xF) >= 2;
        ActionKind prev = e.lastExecutedKind;

        if (e.canLayArms()) {
            plan(e, ActionKind.STRIKE, "WAVERING",
                "Guard lowered — Offer Mercy to end peacefully", false, false, 0);
            return;
        }

        // Universal anti-spam tactical punish on NORMAL & HARD (never repeats back-to-back!)
        if (!easy && e.consecutiveGuardTurns >= 2 && prev != ActionKind.GUARD_PIERCE) {
            String lbl = switch (e.id) {
                case "soren"        -> "SEAM RIP (CH. IV)";
                case "gorge_prowler"-> "ICE-DAGGER LUNGE";
                case "dain"         -> "BREACH LUNGE";
                case "kalt_deserter"-> "BREACH THRUST";
                default             -> "GUARD BREAKER";
            };
            plan(e, ActionKind.GUARD_PIERCE, lbl,
                "Cuts through Guard — hit WEAK to disrupt or Heal!", false, true, 0);
            return;
        }

        if (!easy && (e.consecutiveBladeTurns >= 2 || (hard && mixedForceTempo && "BLADE".equals(e.lastPlayerMove) && turn % 2 == 0))
            && !e.counterStance && e.crackedTurns == 0 && prev != ActionKind.COUNTER_READY
            && (e.humanBoss || "gorge_prowler".equals(e.id) || hard)) {
            String lbl = switch (e.id) {
                case "soren"         -> "LEDGER PARRY (CH. II)";
                case "dain"          -> "KALT SHIELD WALL";
                case "gorge_prowler" -> "SHADOW FEINT";
                case "voss"          -> "HALBERD BRACE";
                default              -> "COUNTER STANCE";
            };
            plan(e, ActionKind.COUNTER_READY, lbl,
                "Counters basic Attack — use Skills, Talk, or Guard!", false, false, 0);
            return;
        }

        // ---- ARCHETYPE-SPECIFIC PERSONALITY AI (with anti-repeat protection!) ----
        switch (e.id) {
            case "voss" -> {
                if (!easy && p.stats.sp >= 14 && prev != ActionKind.SP_CHILL && (turn == 2 || (hard && turn % 3 == 2))) {
                    plan(e, ActionKind.SP_CHILL, "BRAZIER EMBERS",
                        "Burns SP! Guard to block or hit WEAK to cancel!", false, false, 7);
                    return;
                }
                if (prev != ActionKind.HEAVY_CLEAVE && (turn % 3 == 0 || (playerHpRatio < 0.42f && hard && turn % 2 == 0))) {
                    plan(e, ActionKind.HEAVY_CLEAVE, "HALBERD SWEEP",
                        "Heavy sweep — Guard or hit WEAK to disrupt!", true, false, 0);
                    return;
                }
                if (!easy && e.forceHitsTaken >= 2 && !e.ironGuard && e.crackedTurns == 0 && prev != ActionKind.IRON_GUARD && turn % 2 == 1) {
                    plan(e, ActionKind.IRON_GUARD, "PANICKED BRACE",
                        "Bracing shaft — hit WEAK or Talk to crack!", false, false, 0);
                    return;
                }
            }
            case "marta" -> {
                if (!easy && hpRatio < 0.62f && e.crackedTurns == 0 && prev != ActionKind.SELF_HEAL && turn % 3 == 2) {
                    plan(e, ActionKind.SELF_HEAL, "CATCH BREATH",
                        "Recovering HP — hit WEAK to interrupt or Talk!", false, false, 0);
                    return;
                }
                if (!easy && prev != ActionKind.BLIND_STRIKE && (turn == 2 || (turn % 4 == 1 && !e.blindedPlayer))) {
                    plan(e, ActionKind.BLIND_STRIKE, "FLOUR CLOUD",
                        "Dims basic Attack — answer with Skills or Guard!", false, false, 0);
                    return;
                }
                if (prev != ActionKind.HEAVY_CLEAVE && (turn % 3 == 0 || (hpRatio < 0.45f && turn % 2 == 0))) {
                    plan(e, ActionKind.HEAVY_CLEAVE, "IRON BAR SMASH",
                        "Reckless heavy smash — Guard or hit WEAK!", true, false, 0);
                    return;
                }
            }
            case "dain" -> {
                if (hpRatio < 0.72f && turn % 4 == 2 && !e.ironGuard && prev != ActionKind.BAIT_OPENING) {
                    e.baitOpening = true;
                    plan(e, ActionKind.BAIT_OPENING, "BROKEN OPENING",
                        "Leaves ribs open — Talk for deep read or test restraint!", false, false, 0);
                    return;
                }
                if (!easy && !e.ironGuard && e.crackedTurns == 0 && prev != ActionKind.IRON_GUARD && (turn == 2 || (hard && turn % 3 == 1))) {
                    plan(e, ActionKind.IRON_GUARD, "KALT SHIELD WALL",
                        "Heavy armor brace — shatter with WEAK Skills!", false, false, 0);
                    return;
                }
                if (prev != ActionKind.HEAVY_CLEAVE && (turn % 3 == 0 || (playerHpRatio < 0.45f && !easy && turn % 2 == 0))) {
                    plan(e, ActionKind.HEAVY_CLEAVE, "GARRISON CLEAVE",
                        "Heavy 2-hand cleave — Guard or hit WEAK to disrupt!", true, false, 0);
                    return;
                }
            }
            case "soren" -> {
                if (prev != ActionKind.HEAVY_CLEAVE && (turn % 3 == 0 || (playerHpRatio < 0.38f && turn % 2 == 1 && !easy))) {
                    plan(e, ActionKind.HEAVY_CLEAVE, "KALT EXECUTION",
                        "Lethal finisher — MUST Guard or hit WEAK to cancel!", true, false, 0);
                    return;
                }
                if (!easy && prev != ActionKind.SP_CHILL && (turn == 2 || (p.stats.sp >= 16 && turn % 3 == 2))) {
                    plan(e, ActionKind.SP_CHILL, "FROST-WEIR SURGE",
                        "Glacial SP chill — Guard to block or hit WEAK!", false, false, 8);
                    return;
                }
                if (!easy && !e.counterStance && e.crackedTurns == 0 && prev != ActionKind.COUNTER_READY
                    && (turn % 4 == 1 || (hard && mixedForceTempo && turn % 3 == 1))) {
                    plan(e, ActionKind.COUNTER_READY, "LEDGER PARRY (CH. II)",
                        "Reads Blade — hit WEAK (Blunt/Chime/Ember) or Talk!", false, false, 0);
                    return;
                }
            }
            case "mire_scavenger" -> {
                if (!easy && !e.ironGuard && e.crackedTurns == 0 && prev != ActionKind.IRON_GUARD && turn % 3 == 2) {
                    plan(e, ActionKind.IRON_GUARD, "MUD HUNKER",
                        "Crouched low — hit WEAK (Blunt/Ember) to crack!", false, false, 0);
                    return;
                }
                if (prev != ActionKind.HEAVY_CLEAVE && turn % 3 == 0) {
                    plan(e, ActionKind.HEAVY_CLEAVE, "REED AMBUSH",
                        "Lunging out of brush — Guard or hit WEAK!", true, false, 0);
                    return;
                }
            }
            case "gorge_prowler" -> {
                if (!easy && !e.counterStance && e.crackedTurns == 0 && prev != ActionKind.COUNTER_READY && turn % 3 == 2) {
                    plan(e, ActionKind.COUNTER_READY, "SHADOW FEINT",
                        "Waiting to counter Attack — use Skills or Guard!", false, false, 0);
                    return;
                }
                if (prev != ActionKind.GUARD_PIERCE && turn % 3 == 0) {
                    plan(e, ActionKind.GUARD_PIERCE, "ICE-DAGGER LUNGE",
                        "Slips past Guard — hit WEAK to cancel or Heal!", false, true, 0);
                    return;
                }
            }
            case "ration_lookout" -> {
                if (!easy && !e.ironGuard && e.crackedTurns == 0 && prev != ActionKind.IRON_GUARD && turn % 3 == 2) {
                    plan(e, ActionKind.IRON_GUARD, "BATON BRACE",
                        "Bracing club — crack with WEAK (Slash/Ember)!", false, false, 0);
                    return;
                }
                if (prev != ActionKind.HEAVY_CLEAVE && turn % 3 == 0) {
                    plan(e, ActionKind.HEAVY_CLEAVE, "CURFEW SWEEP",
                        "Heavy baton swing — Guard or disrupt with WEAK!", true, false, 0);
                    return;
                }
            }
            case "snow_marauder" -> {
                if (hpRatio < 0.65f && !e.enraged && !easy && prev != ActionKind.RALLY_RAGE) {
                    plan(e, ActionKind.RALLY_RAGE, "STARVED FRENZY",
                        "Building rage — calm with Steady Breath or hit WEAK!", false, false, 0);
                    return;
                }
                if (prev != ActionKind.HEAVY_CLEAVE && turn % 2 == 0) {
                    plan(e, ActionKind.HEAVY_CLEAVE, "FROST-BITTEN CHARGE",
                        "Brutal brute charge — Guard or disrupt with WEAK!", true, false, 0);
                    return;
                }
            }
            case "kalt_deserter" -> {
                if (!easy && !e.ironGuard && e.crackedTurns == 0 && prev != ActionKind.IRON_GUARD && turn % 3 == 1) {
                    plan(e, ActionKind.IRON_GUARD, "3RD CO. PHALANX",
                        "Tight Kalt guard — crack with Blunt/Chime/Ember!", false, false, 0);
                    return;
                }
                if (prev != ActionKind.GUARD_PIERCE && turn % 3 == 0) {
                    plan(e, ActionKind.GUARD_PIERCE, "BREACH THRUST",
                        "Pierces Guard — hit WEAK to disrupt!", false, true, 0);
                    return;
                }
            }
            case "siege_remnant" -> {
                if (!easy && hpRatio < 0.58f && e.crackedTurns == 0 && prev != ActionKind.SELF_HEAL && turn % 3 == 2) {
                    plan(e, ActionKind.SELF_HEAL, "VEIL OF FROST",
                        "Gathering frost to heal — hit WEAK to interrupt!", false, false, 0);
                    return;
                }
                if (prev != ActionKind.SP_CHILL && turn % 2 == 0) {
                    plan(e, ActionKind.SP_CHILL, "GLACIAL DRAIN",
                        "Chills HP & SP — Guard to block or hit WEAK!", false, false, 7);
                    return;
                }
            }
            default -> {
                if (prev != ActionKind.HEAVY_CLEAVE && turn % 3 == 0) {
                    plan(e, ActionKind.HEAVY_CLEAVE, "HEAVY BLOW",
                        "Big hit coming — Guard or hit WEAK to disrupt!", true, false, 0);
                    return;
                }
            }
        }

        plan(e, ActionKind.STRIKE, "STRIKE", "Direct strike", false, false, 0);
    }

    /**
     * Chess-like dynamic stance shift when the player picks a harsh/wrong Talk read (-1):
     * Immediately punishes misread tempo by shifting passive plans into an aggressive stance (respecting anti-repeat!).
     */
    public static void onWrongTalkShift(EnemyUnit e, Difficulty diff) {
        if (e == null || e.canLayArms() || diff == Difficulty.EASY) return;
        ActionKind prev = e.lastExecutedKind;
        if ("soren".equals(e.id)) {
            if (prev != ActionKind.GUARD_PIERCE && e.plannedKind != ActionKind.HEAVY_CLEAVE) {
                plan(e, ActionKind.GUARD_PIERCE, "SEAM RIP (CH. IV)",
                    "Cuts through Guard — hit WEAK to disrupt or Heal!", false, true, 0);
            }
        } else if (e.plannedKind == ActionKind.STRIKE || e.plannedKind == ActionKind.IRON_GUARD || e.plannedKind == ActionKind.BAIT_OPENING) {
            if (prev != ActionKind.HEAVY_CLEAVE) {
                String lbl = switch (e.id) {
                    case "voss"  -> "HALBERD SWEEP";
                    case "marta" -> "IRON BAR SMASH";
                    case "dain"  -> "GARRISON CLEAVE";
                    default      -> "HEAVY BLOW";
                };
                plan(e, ActionKind.HEAVY_CLEAVE, lbl,
                    "Angered by harsh words — Guard (or Brace!) or hit WEAK!", true, false, 0);
            }
        }
    }

    public static Decision executeTurn(EnemyUnit e, Player p, Difficulty diff, int turn) {
        Decision dec = resolveDecision(e, p, diff, turn);
        e.lastExecutedKind = dec.kind;
        return dec;
    }

    private static Decision resolveDecision(EnemyUnit e, Player p, Difficulty diff, int turn) {
        String eName = Loc.enemyName(e.id, e.name);

        // If Bram hit WEAK and disrupted a telegraphed windup skill, enemy stumbles into a weak recovery!
        if (e.intentDisrupted) {
            e.intentDisrupted = false;
            return new Decision(ActionKind.STRIKE, 0.45f, false, 0, 0f, false, "hit_spark",
                Loc.t(eName + " stumbles off-balance as the windup collapses!",
                      eName + " เสียจังหวะจนท่าใหญ่พังไม่เป็นท่า!"));
        }

        if (e.canLayArms()) {
            return new Decision(ActionKind.STRIKE, 0f, false, 0, 0f, false, "talk_warm",
                "siege_remnant".equals(e.id)
                    ? Loc.t("[The frost-glow fades; the old bell falls silent.]", "[แสงเย็นใต้ผ้าคลุมดับลง ระฆังสงบเงียบ]")
                    : Loc.t(eName + " lowers the weapon. \"Say it plainly.\"",
                            eName + " ลดอาวุธลงแล้ว \"มีอะไรก็พูดมาตรงๆ\""));
        }

        // Deep Empathy Read (+2/+3 Talk): genuinely shakes enemy focus — cancels lethal heavy/SP/blind windup into a hesitant half-swing!
        if (e.deepSoftenedThisTurn) {
            return new Decision(ActionKind.STRIKE, 0.58f, false, 0, 0f, false, "hit_spark",
                Loc.t(eName + " hesitates mid-step, shaken by your words!",
                      eName + " ชะงักจังหวะลงเพราะคำพูด แรงฟันแผ่วลง!"));
        }

        switch (e.plannedKind) {
            case COUNTER_READY -> {
                e.counterStance = true;
                String line = switch (e.id) {
                    case "soren" -> Loc.t("\"Same rhythm twice. Swing again and lose a wrist.\"",
                                          "\"จังหวะเดิมซ้ำสองรอบ... ฟันมาอีกฉันตัดข้อมือแน่\"");
                    case "dain"  -> Loc.t("\"Still swinging straight at a shield wall, Chief?\"",
                                          "\"ยังฟันใส่กำแพงโล่ตรงๆ อีกเหรอ หัวหน้า\"");
                    case "gorge_prowler" -> Loc.t("The prowler sinks low, blade poised to counter!",
                                                  "นักซุ่มย่อตัวต่ำในหมอก เงื้อมมีดดักสวนกลับ!");
                    default -> Loc.t("\"Swinging blind! Try that cut again!\"",
                                     "\"ฟันซ้ำท่าเดิมนักนะ... ลองเข้ามาอีกทีซะ!\"");
                };
                return new Decision(ActionKind.COUNTER_READY, 0.46f, false, 0, 0f, false, "parry", line);
            }

            case IRON_GUARD -> {
                e.ironGuard = true;
                String line = switch (e.id) {
                    case "soren" -> Loc.t("\"Rule One, chapter two. You wrote this stance.\"",
                                          "\"กฎข้อหนึ่ง บทสอง... คุณเขียนท่านี้เอง\"");
                    case "dain"  -> Loc.t("\"Kalt Shield Wall! Still remember it, Chief?\"",
                                          "\"กำแพงโล่คาลท์! ยังจำได้ใช่ไหม หัวหน้า\"");
                    case "voss"  -> Loc.t("Voss locks his halberd shaft across his chest!",
                                          "วอสส์ยกด้ามง้าวขวางอกตั้งรับแน่น!");
                    default      -> Loc.t(eName + " tightens guard against direct blows.",
                                          eName + " ตั้งการ์ดแน่นรับแรงปะทะตรงๆ");
                };
                return new Decision(ActionKind.IRON_GUARD, 0f, false, 0, 0f, false, "block_guard", line);
            }

            case SELF_HEAL -> {
                String line = "marta".equals(e.id)
                    ? Loc.t("Marta catches her breath behind the grain sacks!",
                            "มาร์ตาสูดหายใจลึกหลังกระสอบข้าว ไม่ยอมล้ม!")
                    : Loc.t("[Frost mist coils inward, mending its form.]",
                            "[ไอหมอกเยือกแข็งหมุนวนเข้าซ่อมแซมร่าง]");
                return new Decision(ActionKind.SELF_HEAL, 0f, false, 0, 0.16f, false, "holy_heal", line);
            }

            case BLIND_STRIKE -> {
                String line = Loc.t("\"Back off the loft!\" Flour dust blinds the air!",
                                    "\"ถอยจากโรงฟาง!\" ฝุ่นแป้งสาดฟุ้งเข้าตา!");
                return new Decision(ActionKind.BLIND_STRIKE, 0.92f, false, 0, 0f, true, "chimney_smoke", line);
            }

            case BAIT_OPENING -> {
                String line = Loc.t("\"Right here, Chief. One clean cut.\"",
                                    "\"ตรงนี้เลย หัวหน้า... ฟันให้จบสวยๆ สักที\"");
                return new Decision(ActionKind.BAIT_OPENING, 0.52f, false, 0, 0f, false, "hit_spark", line);
            }

            case SP_CHILL -> {
                int drain = e.spDrainTelegraph > 0 ? e.spDrainTelegraph : 7;
                String vfx = "voss".equals(e.id) ? "fireball" : "frost_nova";
                String line = switch (e.id) {
                    case "voss"  -> Loc.t("Voss kicks glowing stove coals across the planks!",
                                          "วอสส์เตะถ่านแดงจากเตาสาดเกลื่อนสะพาน!");
                    case "soren" -> Loc.t("\"Feel ten feet of glacier ice, ferryman.\"",
                                          "\"รับรสไอเย็นประตูน้ำเหมันต์ดูสิ คนเรือ\"");
                    case "siege_remnant" -> Loc.t("[A glacial gust drains warmth from your chest.]",
                                                  "[ลมน้ำแข็งพัดวูบ ดูดความอุ่นออกจากอก]");
                    default      -> Loc.t(eName + " unleashes a chilling wave!",
                                          eName + " ปล่อยคลื่นไอเย็นจัดดูดแรงหายใจ!");
                };
                return new Decision(ActionKind.SP_CHILL, 1.08f, false, drain, 0f, false, vfx, line);
            }

            case RALLY_RAGE -> {
                e.enraged = true;
                String line = "snow_marauder".equals(e.id)
                    ? Loc.t("Starved fury shakes the marauder!",
                            "ความหิวโหยปลุกความคลั่ง การฟาดจะหนักขึ้น!")
                    : Loc.t("\"Fine—stop holding back and finish it!\"",
                            "\"เออ... เลิกออมมือแล้วจบกันตรงนี้ซะ!\"");
                return new Decision(ActionKind.RALLY_RAGE, 0.65f, false, 0, 0f, false, "counter_burst", line);
            }

            case GUARD_PIERCE -> {
                String line = switch (e.id) {
                    case "soren"         -> Loc.t("\"Hiding behind your arms won't clear the pass.\"",
                                                  "\"เอาแต่ตั้งแขนรับมันเปิดช่องเขาไม่ได้หรอก\"");
                    case "gorge_prowler" -> Loc.t("A narrow frost blade hooks past your guard!",
                                                  "คมมีดน้ำแข็งตวัดเกี่ยวอ้อมการ์ดเข้ามา!");
                    case "dain"          -> Loc.t("\"Quit turtling, Chief!\" Dain hooks past guard!",
                                                  "\"เลิกมุดการ์ดสักที หัวหน้า!\" เดนเกี่ยวดาบทะลุ!");
                    default              -> Loc.t(eName + " hooks right around your raised arms!",
                                                  eName + " ตวัดอ้อมแขนที่ยกตั้งการ์ดเข้ามา!");
                };
                return new Decision(ActionKind.GUARD_PIERCE, 1.16f, true, 0, 0f, false, "spear_thrust", line);
            }

            case HEAVY_CLEAVE -> {
                String line = switch (e.id) {
                    case "voss"  -> Loc.t("\"Stay off that coal crate!\" Voss sweeps wide!",
                                          "\"ห้ามแตะลังถ่านข้า!\" วอสส์เหวี่ยงง้าวสุดแรง!");
                    case "marta" -> Loc.t("\"Stay off the hayloft!\" Marta swings wide!",
                                          "\"อย่ายุ่งกับโรงฟาง!\" มาร์ตาฟาดท่อนเหล็กเต็มวง!");
                    case "dain"  -> Loc.t("\"Do it cleanly, Chief!\" Dain lunges heavy!",
                                          "\"ฟันให้จบสวยๆ สิ หัวหน้า!\" เดนพุ่งโถมเข้ามา!");
                    case "soren" -> Loc.t("Soren lunges—his left shoulder dipping half an inch.",
                                          "โซเรนพุ่งแทง... ไหล่ซ้ายตกลงครึ่งนิ้วอย่างเคย");
                    case "snow_marauder" -> Loc.t("The marauder charges with brutal weight!",
                                                  "ผู้ปล้นเสบียงโถมพุ่งชนเข้ามาเต็มน้ำหนัก!");
                    default      -> Loc.t(eName + " charges with full weight!",
                                          eName + " พุ่งชนเข้ามาเต็มน้ำหนัก!");
                };
                String vfx = switch (e.id) {
                    case "voss", "marta", "snow_marauder", "ration_lookout" -> "hammer_smash";
                    case "soren" -> "spear_thrust";
                    default -> "heavy_cleave";
                };
                float mult = diff == Difficulty.HARD ? 1.46f : (diff == Difficulty.EASY ? 1.24f : 1.40f);
                if (e.softenedThisTurn) mult = Math.min(mult, 1.05f);
                return new Decision(ActionKind.HEAVY_CLEAVE, mult, false, 0, 0f, false, vfx, line);
            }

            default -> {
                String reactive;
                if ("siege_remnant".equals(e.id)) {
                    reactive = Loc.t("[White vapor hisses; frost arcs from its sleeve.]",
                                     "[ไอขาวพ่นวาบ เกล็ดน้ำแข็งซัดออกจากแขนเสื้อ]");
                } else if ("BLADE".equals(e.lastPlayerMove) && e.humanBoss) {
                    reactive = "soren".equals(e.id)
                        ? Loc.t("\"Same wrist angle. The ferryman was a lie.\"",
                                "\"องศาข้อมือเดิมเป๊ะ... บทคนเรือมันเรื่องโกหก\"")
                        : ("dain".equals(e.id)
                            ? Loc.t("\"Still got the old speed, Chief...\"",
                                    "\"มือยังไวเหมือนวันเก่าเลยนะ หัวหน้า...\"")
                            : Loc.t("\"Too fast for a ferryman... Who are you?\"",
                                    "\"มือไวเกินคนเรือแล้ว... แกเป็นใครกันแน่\""));
                } else if ("OPEN_HANDS".equals(e.lastPlayerMove) && e.humanBoss) {
                    reactive = "soren".equals(e.id)
                        ? Loc.t("\"Stop staring at my hands and draw.\"",
                                "\"เลิกจ้องมือฉันแล้วชักดาบสักที\"")
                        : ("dain".equals(e.id)
                            ? Loc.t("\"Don't pity me with open hands, Chief!\"",
                                    "\"อย่ามายืนแบมือสงสารผมเลย หัวหน้า!\"")
                            : Loc.t("\"Keep your hands where I can see them!\"",
                                    "\"ยกมือไว้ให้ข้าเห็นชัดๆ นะ!\""));
                } else if (p.calm < 42 && e.humanBoss) {
                    reactive = Loc.t("\"Your eyes went flat. Cold as glacier ice.\"",
                                     "\"แววตาเย็นชืดไปแล้ว... เย็นเหมือนธารน้ำแข็ง\"");
                } else {
                    reactive = Loc.t(eName + " presses forward with a sharp strike.",
                                     eName + " พุ่งโจมตีเข้ามาอย่างเฉียบคม");
                }
                String baseVfx = switch (e.id) {
                    case "soren", "gorge_prowler", "kalt_deserter", "dain" -> "slash";
                    case "siege_remnant" -> "frost_nova";
                    default -> "hit_spark";
                };
                return new Decision(ActionKind.STRIKE, 1.05f, false, 0, 0f, false, baseVfx, reactive);
            }
        }
    }
}
