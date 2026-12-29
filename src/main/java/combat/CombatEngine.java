package combat;

import entity.Player;
import java.util.ArrayList;
import java.util.List;
import util.UtilityTool;

/**
 * Sharp, Snappy Turn-Based Combat Engine for THE LEDGER OF VEYR:
 *  - NO free Persona full-turn Stun / NO infinite 1-MORE cheese!
 *  - Hitting WEAK deals 1.45x Crit + cracks enemy Guard for 2 turns (-30% DEF & breaks Iron/Counter stance)
 *  - Sharp AI counters Attack spam (Counter Stance) and Guard spam (Guard Breaker)
 *  - Non-blocking Enemy Talk-Back: snappy pacing + dedicated acoustic talk_reply / talk_sharp cue & quote pulse!
 */
public final class CombatEngine {
    public enum Phase {
        PLAYER_MENU,
        SPEAK_CHOICE,
        PLAYER_ANIM,
        ENEMY_ANIM,
        VICTORY_KILL,
        VICTORY_MERCY,
        FLED,
        DEFEAT
    }

    public final Player player;
    public final EnemyUnit enemy;
    public final Difficulty difficulty;
    public final boolean canFlee;
    public final boolean wildEncounter;

    public Phase phase = Phase.PLAYER_MENU;
    public int turnNumber = 1;
    public boolean playerEnduring = false;
    public boolean enemyKilledByForce = false;
    private boolean midFightBeatShown = false;

    public final List<String> triggeredButterflyTags = new ArrayList<>();

    public String battleLog = "";
    public String enemyBark = "";
    public float barkPulseTimer = 0f; // Gentle highlight glow when enemy speaks back (zero pause!)
    public String lastFloatingText = "";
    public boolean lastFloatingWeak = false;
    public boolean lastFloatingHeal = false;

    public static final class VfxTrigger {
        public final String clipId;
        public final boolean onSelf;
        public final float scale;
        public final boolean flipX;
        public final boolean groundAnchored;
        public final boolean headEmote;

        public VfxTrigger(String clipId, boolean onSelf, float scale, boolean flipX, boolean groundAnchored, boolean headEmote) {
            this.clipId = clipId;
            this.onSelf = onSelf;
            this.scale = scale;
            this.flipX = flipX;
            this.groundAnchored = groundAnchored;
            this.headEmote = headEmote;
        }
    }

    public Skill.AnimAction currentPlayerAnim = Skill.AnimAction.OPEN_HANDS;
    public String activePlayerVfx = null;
    public String activePlayerOverlayVfx = null;
    public boolean activePlayerVfxOnSelf = false;
    public String activeEnemyVfx = null;
    public boolean activeEnemyVfxOnSelf = false;
    private boolean vfxTriggeredThisAnim = false;
    private final List<VfxTrigger> pendingVfx = new ArrayList<>();
    public float animTimer = 0f;
    public float animDuration = 0.62f;
    public float shakeTimer = 0f;
    public float breakFlashTimer = 0f;

    public boolean pendingEnemyTurn = false;
    public String sfxToPlay = null;
    public String talkAudioToPlay = null; // dedicated non-blocking audio cue whenever enemy talks back!

    public CombatEngine(Player player, EnemyUnit enemy, Difficulty difficulty, boolean canFlee) {
        this(player, enemy, difficulty, canFlee, !enemy.humanBoss);
    }

    public CombatEngine(Player player, EnemyUnit enemy, Difficulty difficulty, boolean canFlee, boolean wildEncounter) {
        this.player = player;
        this.enemy = enemy;
        this.difficulty = difficulty;
        this.canFlee = canFlee;
        this.wildEncounter = wildEncounter;
        this.enemy.scaleTo(player.stats.level, difficulty);
        EnemyAI.prepareNextIntent(enemy, player, difficulty, turnNumber);
        this.battleLog = enemy.name + " (" + enemy.title + ") blocks your path.";
        setEnemyBark(enemy.currentTell() != null ? enemy.currentTell().enemyLine : "\"Stay back.\"", false);
    }

    private void setEnemyBark(String text, boolean sharp) {
        if (text == null || text.isBlank()) return;
        if (!text.equals(this.enemyBark)) {
            this.enemyBark = text;
            this.barkPulseTimer = 0.95f;
            this.talkAudioToPlay = sharp ? "talk_sharp" : "talk_reply";
        }
    }

    public List<Skill> getPlayerSkills() {
        return Skill.forPlayer(player.playerClass, player.classTier, player.isForceRoute());
    }

    public void update(float dt) {
        if (breakFlashTimer > 0f) breakFlashTimer = Math.max(0f, breakFlashTimer - dt);
        if (barkPulseTimer > 0f) barkPulseTimer = Math.max(0f, barkPulseTimer - dt);
        if (shakeTimer > 0f) shakeTimer = Math.max(0f, shakeTimer - dt);

        if (phase == Phase.PLAYER_ANIM) {
            animTimer += dt;
            if (!vfxTriggeredThisAnim && animTimer >= animDuration * 0.18f) {
                vfxTriggeredThisAnim = true;
                if (activePlayerVfx != null) {
                    boolean emote = activePlayerVfx.startsWith("talk_");
                    boolean flip = !emote && !activePlayerVfxOnSelf && ("slash".equals(activePlayerVfx)
                        || "spear_thrust".equals(activePlayerVfx) || "fireball".equals(activePlayerVfx));
                    float sc = emote ? ("talk_warm".equals(activePlayerVfx) ? 2.15f : 1.75f)
                        : (("bell_ring".equals(activePlayerVfx) || "flame_ring".equals(activePlayerVfx)
                            || "holy_heal".equals(activePlayerVfx)) ? 2.55f : 2.40f);
                    pendingVfx.add(new VfxTrigger(activePlayerVfx, activePlayerVfxOnSelf, sc, flip,
                        "hammer_smash".equals(activePlayerVfx), emote && !"talk_warm".equals(activePlayerVfx)));
                }
                if (activePlayerOverlayVfx != null) {
                    boolean emoteOv = activePlayerOverlayVfx.startsWith("talk_");
                    pendingVfx.add(new VfxTrigger(activePlayerOverlayVfx, false, emoteOv ? 2.1f : 2.55f, false, false, false));
                }
            }
            if (animTimer >= animDuration) {
                if (enemy.spared) {
                    phase = Phase.VICTORY_MERCY;
                } else if (enemy.hp <= 0) {
                    phase = Phase.VICTORY_KILL;
                } else if (pendingEnemyTurn) {
                    pendingEnemyTurn = false;
                    beginEnemyTurn();
                } else {
                    phase = Phase.PLAYER_MENU;
                }
            }
        } else if (phase == Phase.ENEMY_ANIM) {
            animTimer += dt;
            if (!vfxTriggeredThisAnim && animTimer >= animDuration * 0.24f) {
                vfxTriggeredThisAnim = true;
                if (activeEnemyVfx != null) {
                    boolean floorRing = "frost_nova".equals(activeEnemyVfx);
                    pendingVfx.add(new VfxTrigger(activeEnemyVfx, !activeEnemyVfxOnSelf, floorRing ? 2.60f : 2.30f, false, floorRing, false));
                }
            }
            if (animTimer >= animDuration) {
                if (player.stats.hp <= 0) {
                    phase = Phase.DEFEAT;
                } else {
                    turnNumber++;
                    playerEnduring = false;
                    enemy.softenedThisTurn = false;
                    if (enemy.crackedTurns > 0) enemy.crackedTurns--;
                    EnemyAI.prepareNextIntent(enemy, player, difficulty, turnNumber);
                    maybeTriggerMidFightBeat();
                    phase = Phase.PLAYER_MENU;
                }
            }
        }
    }

    private void maybeTriggerMidFightBeat() {
        if (midFightBeatShown || !enemy.humanBoss || enemy.hp <= 0) return;
        if (enemy.hp <= enemy.maxHp / 2 || enemy.trust >= 2) {
            midFightBeatShown = true;
            String beat = switch (enemy.id) {
                case "voss"  -> "\"My stove went dead Tuesday... I'm not letting anyone haul that last coal away!\"";
                case "marta" -> "\"She's seven years old and burning up in the loft... What would you have done?!\"";
                case "dain"  -> "\"Look at your hands, Bram—scarred from ropes, not swords. Why couldn't I wash Kalt off too?\"";
                case "soren" -> "\"I read your journal till the ink faded. Every move you know is on those pages—except why you ran.\"";
                default -> null;
            };
            if (beat != null) setEnemyBark(beat, false);
        }
    }

    public String consumeSfx() { String s = sfxToPlay; sfxToPlay = null; return s; }
    public String consumeTalkAudio() { String v = talkAudioToPlay; talkAudioToPlay = null; return v; }
    public List<VfxTrigger> consumePendingVfx() {
        if (pendingVfx.isEmpty()) return List.of();
        List<VfxTrigger> out = new ArrayList<>(pendingVfx);
        pendingVfx.clear();
        return out;
    }

    public void doBladeStrike() {
        if (phase != Phase.PLAYER_MENU) return;
        DamageType dt = switch (player.playerClass) {
            case LOCKWRIGHT -> DamageType.BLUNT;
            case DRIFTBLADE -> DamageType.SLASH;
            case LANTERN_KEEPER -> DamageType.PIERCE;
        };
        Skill.AnimAction anim = switch (dt) {
            case BLUNT -> Skill.AnimAction.CRUSH;
            case SLASH -> Skill.AnimAction.SLICE;
            default -> Skill.AnimAction.PIERCE;
        };
        Skill basic = new Skill("blade_basic", "Attack", dt, 0, 1.15f,
            true, false, 0, -5, anim, "Weapon strike.");
        executeSkill(basic);
    }

    public boolean executeSkill(Skill skill) {
        if (phase != Phase.PLAYER_MENU) return false;
        if (player.stats.sp < skill.spCost) {
            battleLog = "Not enough SP (" + skill.spCost + " needed). Guard to recover +12 SP.";
            sfxToPlay = "denied";
            return false;
        }
        player.stats.sp -= skill.spCost;
        player.adjustCalm(skill.calmDelta);

        boolean basicAttack = "blade_basic".equals(skill.id);
        enemy.consecutiveGuardTurns = 0;
        if (skill.forceSkill) {
            player.forceCount++;
            enemy.forceHitsTaken++;
            enemy.consecutiveBladeTurns++;
            enemy.lastPlayerMove = "BLADE";
        } else {
            enemy.consecutiveBladeTurns = 0;
            enemy.lastPlayerMove = "OPEN_HANDS";
        }

        currentPlayerAnim = skill.anim;
        activePlayerVfx = pickSkillVfx(skill);
        activePlayerOverlayVfx = null;
        activePlayerVfxOnSelf = (skill.power <= 0f);
        vfxTriggeredThisAnim = false;
        animTimer = 0f;
        animDuration = 0.64f;
        lastFloatingHeal = false;
        lastFloatingWeak = false;

        if (skill.healHp > 0) {
            int healed = Math.min(player.stats.maxHp - player.stats.hp, skill.healHp + player.stats.emp / 2);
            player.stats.hp += healed;
            lastFloatingText = "+" + healed + " HP";
            lastFloatingHeal = true;
            if (skill.power <= 0f) {
                activePlayerVfx = "herb_wrap".equals(skill.id) ? "herbal_heal" : "holy_heal";
                activePlayerVfxOnSelf = true;
            }
            sfxToPlay = "buff";
        }

        if (skill.power > 0f) {
            // Sharp AI Counter Stance triggers against blind basic Attack spam!
            if (basicAttack && enemy.counterStance) {
                enemy.counterStance = false;
                int counterDmg = Math.max(5, Math.round(enemy.atk * 0.95f - player.stats.def * 0.35f));
                player.stats.hp = Math.max(1, player.stats.hp - counterDmg);
                lastFloatingText = "COUNTER! -" + counterDmg;
                lastFloatingWeak = true;
                activePlayerVfx = "counter_burst";
                activePlayerVfxOnSelf = true;
                shakeTimer = 0.22f;
                sfxToPlay = "hit";
                battleLog = enemy.name + " read your basic swing and countered for " + counterDmg + " damage!";
                setEnemyBark(enemy.humanBoss ? "\"Read it a mile off. Switch it up!\"" : enemy.name + " snaps back cleanly!", true);
                pendingEnemyTurn = true;
                phase = Phase.PLAYER_ANIM;
                return true;
            }

            boolean isWeak = enemy.weaknesses.contains(skill.type);
            boolean isResist = enemy.resistances.contains(skill.type);
            boolean sorenParry = "soren".equals(enemy.id) && enemy.crackedTurns == 0
                && (skill.type == DamageType.SLASH || skill.type == DamageType.PIERCE);
            if (isWeak) enemy.revealedWeaknesses.add(skill.type);

            float statBase = (skill.type == DamageType.CHIME || skill.type == DamageType.EMBER)
                ? (player.stats.emp * 1.48f + player.stats.atk * 0.45f)
                : (player.stats.atk * 1.56f);

            float guardMult = enemy.ironGuard && !isWeak && skill.forceSkill ? 0.50f : 1.0f;
            float typeMult = isWeak ? 1.45f : (sorenParry ? 0.50f : (isResist ? 0.65f : 1.0f));
            float defFactor = (enemy.crackedTurns > 0) ? 0.30f : 0.50f;
            int raw = Math.max(4, Math.round((statBase * skill.power - enemy.def * defFactor) * typeMult * guardMult));

            if (skill.pacifySkill) {
                if (enemy.enraged) {
                    enemy.enraged = false;
                    setEnemyBark(enemy.name + "'s shoulders drop as the steady tone cuts through the wind.", false);
                }
                if (enemy.hp - raw <= 0) raw = Math.max(0, enemy.hp - 1);
            }

            enemy.hp = Math.max(0, enemy.hp - raw);
            enemy.ironGuard = false;
            if (isWeak) enemy.counterStance = false;

            if (isWeak) {
                lastFloatingWeak = true;
                lastFloatingText = "WEAK! -" + raw;
                activePlayerOverlayVfx = "guard_break";
                // Sharp tactical reward: Guard Cracked for 2 turns (-30% DEF & breaks stance), NO easy free stun!
                enemy.crackedTurns = 2;
                enemy.timesCracked++;
                shakeTimer = 0.18f;
                breakFlashTimer = 0.24f;
                sfxToPlay = "weak";
                battleLog = skill.name + " hit " + skill.type.label + " WEAKNESS — Guard Cracked (DEF down)!";
                setEnemyBark("soren".equals(enemy.id)
                    ? "\"Ugly street-fighting... That wasn't in the notebook.\""
                    : (enemy.humanBoss ? "\"Tch—broke my guard! Won't stay open long!\""
                                       : enemy.name + " reels as its guard cracks!"), true);
            } else if (sorenParry) {
                lastFloatingText = "PARRIED -" + raw;
                activePlayerOverlayVfx = "parry";
                shakeTimer = 0.07f;
                sfxToPlay = "cancel";
                battleLog = "Soren parries your formal Kalt blade cleanly (" + raw + " dmg). Hit WEAK to crack his guard!";
                setEnemyBark("\"Chapter two, line four. I practiced your parries before I was thirteen.\"", true);
            } else {
                lastFloatingText = "-" + raw + (isResist ? " (RES)" : "");
                shakeTimer = 0.10f;
                sfxToPlay = skill.type == DamageType.EMBER ? "fire"
                    : skill.type == DamageType.CHIME ? "chime" : "hit";
                battleLog = skill.name + " deals " + raw + " damage.";
            }

            if (enemy.hp <= 0) {
                enemyKilledByForce = true;
                if (enemy.humanBoss) {
                    player.killCount++;
                    player.adjustCalm(-18);
                }
                battleLog = enemy.name + " drops into the snow.";
            }
        } else {
            battleLog = skill.name + " steadies your breath.";
        }

        pendingEnemyTurn = enemy.hp > 0;
        phase = Phase.PLAYER_ANIM;
        return true;
    }

    public void openTalkChoices() {
        if (phase != Phase.PLAYER_MENU) return;
        enemy.watchCount++;
        enemy.consecutiveBladeTurns = 0;
        enemy.consecutiveGuardTurns = 0;
        enemy.lastPlayerMove = "OPEN_HANDS";
        player.adjustCalm(+2);
        sfxToPlay = "page";
        phase = Phase.SPEAK_CHOICE;
    }

    public void cancelTalkChoices() {
        if (phase == Phase.SPEAK_CHOICE) {
            phase = Phase.PLAYER_MENU;
            sfxToPlay = "cancel";
        }
    }

    private static String pickSkillVfx(Skill skill) {
        if ("pitch_pyre".equals(skill.id)) return "flame_ring";
        if ("butcher_arc".equals(skill.id)) return "heavy_cleave";
        if ("herb_wrap".equals(skill.id)) return "herbal_heal";
        if (skill.power <= 0f) return "holy_heal";
        return switch (skill.type) {
            case SLASH  -> skill.power >= 1.8f ? "heavy_cleave" : "slash";
            case PIERCE -> "spear_thrust";
            case BLUNT  -> "hammer_smash";
            case EMBER  -> "fireball";
            case CHIME  -> "bell_ring";
        };
    }

    public void doSpeakChoice(int choiceIndex) {
        if (phase != Phase.SPEAK_CHOICE) return;
        CombatTell tell = enemy.currentTell();
        currentPlayerAnim = Skill.AnimAction.OPEN_HANDS;
        activePlayerVfx = null;
        activePlayerOverlayVfx = null;
        activePlayerVfxOnSelf = false;
        vfxTriggeredThisAnim = false;
        animTimer = 0f;
        animDuration = 0.56f;
        lastFloatingWeak = false;
        lastFloatingHeal = false;

        if (tell != null && choiceIndex >= 0 && choiceIndex < tell.options.length) {
            CombatTell.WordOption opt = tell.options[choiceIndex];
            if (opt.butterflyTag != null && !opt.butterflyTag.isEmpty()) {
                triggeredButterflyTags.add(opt.butterflyTag);
            }
            enemy.trust = Math.max(0, Math.min(enemy.trustGoal, enemy.trust + opt.hiddenDelta));
            battleLog = opt.bodyCue;
            setEnemyBark(opt.enemyReply, opt.hiddenDelta < 0);

            if (opt.hiddenDelta >= 2) {
                player.adjustCalm(+9);
                player.honestyScore += 2;
                enemy.enraged = false;
                enemy.softenedThisTurn = true;
                lastFloatingText = enemy.canLayArms() ? "GUARD LOWERED" : "LISTENING...";
                lastFloatingHeal = true;
                activePlayerVfx = "talk_warm"; // Gentle warm golden motes (NOT a combat attack circle!)
                enemy.advanceTell();
                sfxToPlay = "chime";
            } else if (opt.hiddenDelta == 1) {
                player.adjustCalm(+5);
                player.honestyScore += 1;
                enemy.enraged = false;
                enemy.softenedThisTurn = true;
                lastFloatingText = enemy.canLayArms() ? "GUARD LOWERED" : "HESITATES...";
                lastFloatingHeal = true;
                activePlayerVfx = "talk_hesitate"; // Grounded parchment ? speech emote!
                enemy.advanceTell();
                sfxToPlay = "buff";
            } else {
                player.adjustCalm(-3);
                enemy.enraged = true;
                lastFloatingText = "BRISTLES!";
                lastFloatingWeak = true;
                activePlayerVfx = "talk_bristle"; // Emote shock-lines above head (NOT a fighting explosion!)
                sfxToPlay = "denied";
            }
        }
        pendingEnemyTurn = true;
        phase = Phase.PLAYER_ANIM;
    }

    public void doEndure() {
        if (phase != Phase.PLAYER_MENU) return;
        playerEnduring = true;
        enemy.consecutiveBladeTurns = 0;
        enemy.consecutiveGuardTurns++;
        enemy.lastPlayerMove = "ENDURE";
        int spGain = Math.min(player.stats.maxSp - player.stats.sp, 12);
        player.stats.sp += spGain;
        player.adjustCalm(+5);
        currentPlayerAnim = Skill.AnimAction.ENDURE;
        activePlayerVfx = "block_guard";
        activePlayerOverlayVfx = null;
        activePlayerVfxOnSelf = true;
        vfxTriggeredThisAnim = false;
        animTimer = 0f;
        animDuration = 0.50f;
        lastFloatingText = "GUARD  +" + spGain + " SP";
        lastFloatingHeal = true;
        battleLog = "Braced with open hands — incoming hit reduced & +12 SP recovered.";
        sfxToPlay = "buff";
        pendingEnemyTurn = true;
        phase = Phase.PLAYER_ANIM;
    }

    public boolean doFlee() {
        if (phase != Phase.PLAYER_MENU || !canFlee) {
            battleLog = "Cannot flee from a Warden blocking the pass!";
            sfxToPlay = "denied";
            return false;
        }
        sfxToPlay = "whoosh";
        battleLog = "You slip back out of the brush cleanly.";
        phase = Phase.FLED;
        return true;
    }

    public boolean doLayArms() {
        if (phase != Phase.PLAYER_MENU || !enemy.canLayArms()) return false;
        enemy.spared = true;
        player.adjustCalm(+14);
        player.honestyScore += 2;
        currentPlayerAnim = Skill.AnimAction.OPEN_HANDS;
        activePlayerVfx = "talk_warm";
        activePlayerOverlayVfx = null;
        activePlayerVfxOnSelf = false;
        vfxTriggeredThisAnim = false;
        animTimer = 0f;
        animDuration = 0.62f;
        lastFloatingText = "GUARD LOWERED";
        lastFloatingHeal = true;
        battleLog = enemy.name + " lowers the weapon into the winter quiet.";
        setEnemyBark("soren".equals(enemy.id)
            ? "\"...Turn the winches, then. I'm done playing your book.\""
            : (enemy.humanBoss ? "\"...Take the ward key. Nobody bleeds today.\""
                               : enemy.name + " backs off quietly into the brush."), false);
        sfxToPlay = "chime";
        pendingEnemyTurn = false;
        phase = Phase.PLAYER_ANIM;
        return true;
    }

    public boolean useSalve() {
        if (phase != Phase.PLAYER_MENU) return false;
        if (player.salves <= 0) {
            battleLog = "No Fever-Bark Tonic left in your satchel.";
            sfxToPlay = "denied";
            return false;
        }
        player.salves--;
        enemy.consecutiveGuardTurns = 0;
        int heal = Math.min(player.stats.maxHp - player.stats.hp, 52);
        player.stats.hp += heal;
        player.stats.sp = UtilityTool.clamp(player.stats.sp + 14, 0, player.stats.maxSp);
        currentPlayerAnim = Skill.AnimAction.OPEN_HANDS;
        activePlayerVfx = "herbal_heal";
        activePlayerOverlayVfx = null;
        activePlayerVfxOnSelf = true;
        vfxTriggeredThisAnim = false;
        animTimer = 0f;
        animDuration = 0.54f;
        lastFloatingText = "+" + heal + " HP  +14 SP";
        lastFloatingHeal = true;
        battleLog = "Used Hana's Fever-Bark Tonic (" + player.salves + " left).";
        sfxToPlay = "buff";
        pendingEnemyTurn = true;
        phase = Phase.PLAYER_ANIM;
        return true;
    }

    private void beginEnemyTurn() {
        phase = Phase.ENEMY_ANIM;
        vfxTriggeredThisAnim = false;
        animTimer = 0f;
        animDuration = 0.60f;
        lastFloatingHeal = false;
        lastFloatingWeak = false;
        activeEnemyVfxOnSelf = false;

        EnemyAI.Decision dec = EnemyAI.executeTurn(enemy, player, difficulty, turnNumber);
        if (!enemy.softenedThisTurn) {
            setEnemyBark(dec.bark, dec.kind == EnemyAI.ActionKind.HEAVY_CLEAVE || dec.kind == EnemyAI.ActionKind.GUARD_PIERCE || dec.kind == EnemyAI.ActionKind.COUNTER_READY);
        }
        if (dec.dmgMultiplier <= 0f) {
            lastFloatingText = dec.kind == EnemyAI.ActionKind.COUNTER_READY ? "COUNTER READY" : "IRON GUARD";
            activeEnemyVfx = dec.kind == EnemyAI.ActionKind.COUNTER_READY ? "parry" : "block_guard";
            activeEnemyVfxOnSelf = true;
            battleLog = dec.bark;
            sfxToPlay = "buff";
            return;
        }

        boolean glacialFoe = "soren".equals(enemy.id) || enemy.id.contains("frost") || enemy.id.contains("glacier");
        activeEnemyVfx = (glacialFoe && dec.dmgMultiplier >= 1.2f) ? "frost_nova"
            : (dec.kind == EnemyAI.ActionKind.HEAVY_CLEAVE || dec.kind == EnemyAI.ActionKind.GUARD_PIERCE ? "heavy_cleave" : "hit_spark");

        float rageMult = enemy.enraged ? 1.22f : 1.0f;
        float softMult = enemy.softenedThisTurn ? 0.65f : 1.0f;
        float endureMult = playerEnduring ? (dec.piercesGuard ? 0.72f : 0.38f) : 1.0f;
        int dmg = Math.max(3, Math.round((enemy.atk * 1.44f * dec.dmgMultiplier * rageMult * softMult - player.stats.def * 0.55f) * endureMult));
        player.stats.hp = Math.max(0, player.stats.hp - dmg);
        lastFloatingText = "-" + dmg + (playerEnduring ? (dec.piercesGuard ? " (PIERCED!)" : " (GUARD)") : "");
        shakeTimer = playerEnduring ? 0.06f : 0.16f;
        sfxToPlay = playerEnduring && !dec.piercesGuard ? "cancel" : "hit";
        battleLog = enemy.name + " hits for " + dmg + " damage"
            + (playerEnduring ? (dec.piercesGuard ? " (cut through Guard!)." : " (blocked!).") : ".");
    }
}
