package combat;

import entity.Player;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import story.Loc;
import util.TsvDialogueLoader;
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
    public final Set<String> discoveredClues;

    public Phase phase = Phase.PLAYER_MENU;
    public int turnNumber = 1;
    public boolean playerEnduring = false;
    public boolean braceWindowActive = false;
    public boolean perfectBraceTriggered = false;
    public boolean enemyOffBalance = false;
    private boolean braceAttempted = false;
    private boolean enemyDamageDeferred = false;
    private int pendingEnemyDmg = 0;
    private int pendingSpDrain = 0;
    private boolean pendingBlinds = false;
    private boolean pendingPiercesGuard = false;
    public boolean enemyKilledByForce = false;
    private boolean midFightBeatShown = false;

    public final List<String> triggeredButterflyTags = new ArrayList<>();

    public String battleLog = "";
    public String enemyBark = "";
    public float barkPulseTimer = 0f; // Scales dynamically with EN/TH sentence length (zero pause!)
    public enum CutInKind { NONE, BRACE, BREAK, MERCY }
    public float cinematicTimer = 0f; // Subtle 1.07x push-in & letterbox framing on key boss psychological shifts!
    public float hitStopTimer = 0f;   // ZZZ movement-first tactile micro-freeze on heavy breaks & Timed Brace
    public CutInKind cutInKind = CutInKind.NONE;
    public float cutInTimer = 0f;
    public String cutInTitle = "", cutInSub = "";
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
        public final boolean projectile;
        public final boolean shieldFront;

        public VfxTrigger(String clipId, boolean onSelf, float scale, boolean flipX,
                          boolean groundAnchored, boolean headEmote, boolean projectile, boolean shieldFront) {
            this.clipId = clipId;
            this.onSelf = onSelf;
            this.scale = scale;
            this.flipX = flipX;
            this.groundAnchored = groundAnchored;
            this.headEmote = headEmote;
            this.projectile = projectile;
            this.shieldFront = shieldFront;
        }
    }

    public Skill.AnimAction currentPlayerAnim = Skill.AnimAction.OPEN_HANDS;
    public String activePlayerVfx = null;
    public String activePlayerOverlayVfx = null;
    public boolean activePlayerVfxOnSelf = false;
    public boolean activePlayerDamagedEnemy = false;
    public String activeEnemyVfx = null;
    public boolean activeEnemyVfxOnSelf = false;
    public boolean activeEnemyRanged = false;
    public boolean activeEnemyDamagedPlayer = false;
    public boolean impactOccurredThisAnim = false;
    private boolean vfxTriggeredThisAnim = false;
    private boolean overlayTriggeredThisAnim = false;
    private float pendingShake = 0f;
    private float pendingBreakFlash = 0f;
    private String pendingImpactSfx = null;
    private final List<VfxTrigger> pendingVfx = new ArrayList<>();
    public float animTimer = 0f;
    public float animDuration = 0.62f;
    public float shakeTimer = 0f;
    public float breakFlashTimer = 0f;
    public float hitFlashTimer = 0f;

    public boolean pendingEnemyTurn = false;
    public String sfxToPlay = null;
    public String talkAudioToPlay = null; // dedicated non-blocking audio cue whenever enemy talks back!

    public CombatEngine(Player player, EnemyUnit enemy, Difficulty difficulty, boolean canFlee) {
        this(player, enemy, difficulty, canFlee, !enemy.humanBoss, Collections.emptySet());
    }

    public CombatEngine(Player player, EnemyUnit enemy, Difficulty difficulty, boolean canFlee, boolean wildEncounter) {
        this(player, enemy, difficulty, canFlee, wildEncounter, Collections.emptySet());
    }

    public CombatEngine(Player player, EnemyUnit enemy, Difficulty difficulty, boolean canFlee,
                        boolean wildEncounter, Set<String> discoveredClues) {
        this.player = player;
        this.enemy = enemy;
        this.difficulty = difficulty;
        this.canFlee = canFlee;
        this.wildEncounter = wildEncounter;
        this.discoveredClues = (discoveredClues == null) ? Collections.emptySet() : discoveredClues;
        this.enemy.scaleTo(player.stats.level, difficulty);
        EnemyAI.prepareNextIntent(enemy, player, difficulty, turnNumber);
        String enName = Loc.enemyName(enemy.id, enemy.name);
        String enTitle = Loc.enemyTitle(enemy.id, enemy.title);
        this.battleLog = Loc.t(
            enName + " (" + enTitle + ") blocks your path.",
            enName + " (" + enTitle + ") ขวางทางอยู่ข้างหน้า");
        String openerBark = bossBarkForState(enemy.id, 0, false, false);
        setEnemyBark(openerBark != null ? openerBark
            : (enemy.currentTell() != null ? enemy.currentTell().enemyLine : Loc.t("\"Stay back.\"", "\"ถอยไป!\"")), false);
    }

    /** Resolves Ticket-08 verbatim boss talk-back barks from resources/data/dialogue/barks.tsv. */
    private static String bossBarkForState(String bossId, int trust, boolean canLayArms, boolean tellShoulder) {
        String key = switch (bossId) {
            case "voss"  -> canLayArms ? "BARK_VOSS_03"  : (trust >= 1 ? "BARK_VOSS_02"  : "BARK_VOSS_01");
            case "marta" -> canLayArms ? "BARK_MARTA_03" : (trust >= 1 ? "BARK_MARTA_02" : "BARK_MARTA_01");
            case "dain"  -> canLayArms ? "BARK_DAIN_03"  : (trust >= 1 ? "BARK_DAIN_02"  : "BARK_DAIN_01");
            case "soren" -> canLayArms ? "BARK_SOREN_03" : (tellShoulder ? "BARK_SOREN_02" : "BARK_SOREN_01");
            default      -> null;
        };
        if (key == null) return null;
        String val = TsvDialogueLoader.textOrEmpty(key);
        return val.isEmpty() ? null : val;
    }

    private void setEnemyBark(String text, boolean sharp) {
        if (text == null || text.isBlank()) return;
        if (!text.equals(this.enemyBark)) {
            this.enemyBark = text;
            // Ticket-04 dynamic EN/TH dwell-time scaling so stacked Thai lines remain readable before next turn!
            double baseSec = 2.0 + (text.length() * (Loc.isThai() ? 0.055 : 0.038));
            double dwellSec = Math.min(5.5, baseSec);
            this.barkPulseTimer = (float) dwellSec;
            this.talkAudioToPlay = sharp ? "talk_sharp" : "talk_reply";
        }
    }

    /** Returns true if Bram uncovered world evidence matching this boss's deep-truth Talk option! */
    public boolean hasClueInsight(int choiceIndex) {
        CombatTell tell = enemy.currentTell();
        if (tell == null || choiceIndex < 0 || choiceIndex >= tell.options.length) return false;
        if (tell.options[choiceIndex].hiddenDelta < 2 || discoveredClues.isEmpty()) return false;
        return switch (enemy.id) {
            case "voss"  -> discoveredClues.contains("rule_one_post") || discoveredClues.contains("hana_bandage_trace");
            case "marta" -> discoveredClues.contains("hayloft_cough") || discoveredClues.contains("kalt_supply_manifest") || discoveredClues.contains("hana_fever_tin");
            case "dain"  -> discoveredClues.contains("kalt_manual_page") || discoveredClues.contains("ledger_page_two");
            case "soren" -> discoveredClues.contains("torn_spine") || discoveredClues.contains("ledger_page_two");
            default      -> false;
        };
    }

    /** Optional skill-expressive manual Guard Brace: 0.30s window (0.42s in Reduced Motion) right before contact! */
    public boolean attemptManualBrace() {
        float minGuard = util.SpringValue.reducedMotion ? 0.01f : 0.06f;
        if (phase != Phase.ENEMY_ANIM || !playerEnduring || !activeEnemyDamagedPlayer
            || impactOccurredThisAnim || braceAttempted || animTimer < minGuard) {
            return false;
        }
        braceAttempted = true;
        if (braceWindowActive) {
            perfectBraceTriggered = true;
            return true;
        }
        return false;
    }

    /** Continuous 0.0..1.0 combat tension signal driving the adaptive low-string/heartbeat audio stem. */
    public float tensionLevel() {
        if (phase == Phase.VICTORY_MERCY || phase == Phase.VICTORY_KILL || phase == Phase.FLED || enemy.canLayArms()) {
            return 0f;
        }
        float hpLow = (player.stats.hp < player.stats.maxHp * 0.36f) ? 0.95f : 0f;
        float cracked = (enemy.crackedTurns > 0) ? 0.72f : 0f;
        float heavy = (enemy.heavyTelegraph || enemy.pierceGuardTelegraph) ? 0.65f : 0f;
        float bossBase = enemy.humanBoss ? 0.30f : 0.12f;
        return Math.min(1f, Math.max(bossBase, Math.max(hpLow, Math.max(cracked, heavy))));
    }

    public List<Skill> getPlayerSkills() {
        return Skill.forPlayer(player.playerClass, player.classTier, player.isForceRoute());
    }

    private void triggerCutIn(CutInKind kind, String title, String sub) {
        this.cutInKind = kind;
        this.cutInTitle = title;
        this.cutInSub = sub;
        this.cutInTimer = 0.95f;
    }

    public void update(float dt) {
        if (breakFlashTimer > 0f) breakFlashTimer = Math.max(0f, breakFlashTimer - dt);
        if (barkPulseTimer > 0f) barkPulseTimer = Math.max(0f, barkPulseTimer - dt);
        if (cinematicTimer > 0f) cinematicTimer = Math.max(0f, cinematicTimer - dt);
        if (cutInTimer > 0f) {
            cutInTimer = Math.max(0f, cutInTimer - dt);
            if (cutInTimer <= 0f) cutInKind = CutInKind.NONE;
        }
        if (shakeTimer > 0f) shakeTimer = Math.max(0f, shakeTimer - dt);
        if (hitFlashTimer > 0f) hitFlashTimer = Math.max(0f, hitFlashTimer - dt);
        if (hitStopTimer > 0f && !util.SpringValue.reducedMotion) {
            hitStopTimer = Math.max(0f, hitStopTimer - dt);
            return; // Tactile 55-68ms hit-stop freeze holds motion pose right on impact peak!
        }

        if (phase == Phase.PLAYER_ANIM) {
            animTimer += dt;
            float pFrac = animTimer / Math.max(0.01f, animDuration);
            boolean isMelee = currentPlayerAnim == Skill.AnimAction.SLICE
                || currentPlayerAnim == Skill.AnimAction.PIERCE
                || currentPlayerAnim == Skill.AnimAction.CRUSH;
            boolean isProj = "fireball".equals(activePlayerVfx) && !activePlayerVfxOnSelf;
            float vfxFrac = isMelee ? 0.41f : (isProj ? 0.22f : (currentPlayerAnim == Skill.AnimAction.CAST ? 0.28f : 0.18f));
            float impFrac = isMelee ? 0.43f : (isProj ? 0.46f : (currentPlayerAnim == Skill.AnimAction.CAST ? 0.40f : 0.20f));

            if (!vfxTriggeredThisAnim && pFrac >= vfxFrac) {
                vfxTriggeredThisAnim = true;
                if (activePlayerVfx != null) {
                    boolean emote = activePlayerVfx.startsWith("talk_");
                    boolean shield = "block_guard".equals(activePlayerVfx);
                    boolean flip = !emote && ("slash".equals(activePlayerVfx) || "heavy_cleave".equals(activePlayerVfx)
                        || "hammer_smash".equals(activePlayerVfx) || "spear_thrust".equals(activePlayerVfx)
                        || "fireball".equals(activePlayerVfx) || shield);
                    boolean ground = "hammer_smash".equals(activePlayerVfx) || "heavy_cleave".equals(activePlayerVfx)
                        || "flame_ring".equals(activePlayerVfx) || "frost_nova".equals(activePlayerVfx);
                    float sc = emote ? ("talk_warm".equals(activePlayerVfx) ? 2.15f : 1.75f)
                        : (shield ? 2.35f : (("bell_ring".equals(activePlayerVfx) || "flame_ring".equals(activePlayerVfx)
                            || "holy_heal".equals(activePlayerVfx)) ? 2.50f : 2.35f));
                    pendingVfx.add(new VfxTrigger(activePlayerVfx, activePlayerVfxOnSelf, sc, flip,
                        ground, emote && !"talk_warm".equals(activePlayerVfx), isProj, shield));
                }
            }
            if (!impactOccurredThisAnim && pFrac >= impFrac) {
                impactOccurredThisAnim = true;
                if (pendingShake > 0f) { shakeTimer = pendingShake; pendingShake = 0f; }
                if (pendingBreakFlash > 0f) {
                    breakFlashTimer = pendingBreakFlash;
                    pendingBreakFlash = 0f;
                    hitStopTimer = 0.055f;
                    triggerCutIn(CutInKind.BREAK,
                        Loc.t("GUARD CRACKED!", "การ์ดแตก!"),
                        Loc.t("DEFENSE BROKEN — PRESS THE OPENING", "แนวรับพังแล้ว — ซ้ำหรือเปิดใจคุยได้เลย"));
                }
                if (pendingImpactSfx != null) { sfxToPlay = pendingImpactSfx; pendingImpactSfx = null; }
                if (activePlayerDamagedEnemy || "counter_burst".equals(activePlayerVfx)) hitFlashTimer = 0.12f;
            }
            if (!overlayTriggeredThisAnim && activePlayerOverlayVfx != null && pFrac >= impFrac + 0.04f) {
                overlayTriggeredThisAnim = true;
                boolean emoteOv = activePlayerOverlayVfx.startsWith("talk_");
                pendingVfx.add(new VfxTrigger(activePlayerOverlayVfx, false, emoteOv ? 2.1f : 2.45f, false, false, false, false, false));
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
            float pFrac = animTimer / Math.max(0.01f, animDuration);
            boolean isProj = "fireball".equals(activeEnemyVfx) && !activeEnemyVfxOnSelf;
            float vfxFrac = activeEnemyVfxOnSelf ? 0.18f : (isProj ? 0.24f : (activeEnemyRanged ? 0.32f : 0.48f));
            float impFrac = activeEnemyVfxOnSelf ? 0.22f : (isProj ? 0.50f : (activeEnemyRanged ? 0.50f : 0.50f));
            float impactSec = impFrac * animDuration;
            float winSec = util.SpringValue.reducedMotion ? 0.42f : 0.30f;
            braceWindowActive = playerEnduring && activeEnemyDamagedPlayer && !impactOccurredThisAnim
                && animTimer >= Math.max(0.015f, impactSec - winSec) && animTimer < impactSec;

            if (!vfxTriggeredThisAnim && pFrac >= vfxFrac) {
                vfxTriggeredThisAnim = true;
                if (activeEnemyVfx != null) {
                    boolean shield = "block_guard".equals(activeEnemyVfx);
                    boolean ground = "frost_nova".equals(activeEnemyVfx) || "hammer_smash".equals(activeEnemyVfx)
                        || "heavy_cleave".equals(activeEnemyVfx) || "flame_ring".equals(activeEnemyVfx);
                    float sc = "frost_nova".equals(activeEnemyVfx) ? 2.55f
                        : ("chimney_smoke".equals(activeEnemyVfx) ? 2.45f : 2.30f);
                    pendingVfx.add(new VfxTrigger(activeEnemyVfx, !activeEnemyVfxOnSelf, sc, false,
                        ground, false, isProj, shield));
                }
            }
            if (!impactOccurredThisAnim && pFrac >= impFrac) {
                impactOccurredThisAnim = true;
                braceWindowActive = false;
                if (enemyDamageDeferred) {
                    applyDeferredEnemyImpact();
                    enemyDamageDeferred = false;
                }
                if (pendingShake > 0f) { shakeTimer = pendingShake; pendingShake = 0f; }
                if (pendingImpactSfx != null) { sfxToPlay = pendingImpactSfx; pendingImpactSfx = null; }
                if (activeEnemyDamagedPlayer) hitFlashTimer = 0.12f;
            }
            if (animTimer >= animDuration) {
                if (enemyDamageDeferred) {
                    applyDeferredEnemyImpact();
                    enemyDamageDeferred = false;
                }
                braceWindowActive = false;
                if (player.stats.hp <= 0) {
                    phase = Phase.DEFEAT;
                } else {
                    turnNumber++;
                    playerEnduring = false;
                    perfectBraceTriggered = false;
                    braceAttempted = false;
                    enemy.softenedThisTurn = false;
                    enemy.deepSoftenedThisTurn = false;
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
                case "voss"  -> TsvDialogueLoader.text("BARK_VOSS_MID",
                                      "\"My stove went dead Tuesday... I'm not letting anyone haul that last coal away!\"",
                                      "\"เตาไฟที่บ้านกูดับตั้งแต่วันอังคารแล้วโว้ย... ใครหน้าไหนก็อย่าหวังมาแตะลังถ่านกูเด็ดขาด!\"");
                case "marta" -> TsvDialogueLoader.text("BARK_MARTA_MID",
                                      "\"She's seven years old and burning up in the loft... What would you have done?!\"",
                                      "\"ลูกฉันเพิ่งเจ็ดขวบ ไข้ขึ้นตัวร้อนจี๋อยู่บนโรงฟาง... ถ้าเป็นแก แกจะทำยังไงล่ะวะ?!\"");
                case "dain"  -> TsvDialogueLoader.text("BARK_DAIN_MID",
                                      "\"Look at your hands, Bram—scarred from ropes, not swords. Why couldn't I wash Kalt off too?\"",
                                      "\"ดูมือมึงดิบราม—มีแต่รอยเชือก ไม่ใช่รอยดาบ แล้วทำไมกูถึงล้างคาลท์ออกจากหัวไม่ได้แบบมึงวะ?\"");
                case "soren" -> TsvDialogueLoader.text("BARK_SOREN_MID",
                                      "\"I read your journal till the ink faded. Every move you know is on those pages—except why you ran.\"",
                                      "\"ผมอ่านสมุดคุณจนหมึกจาง ทุกกระบวนท่าของคุณอยู่ในนั้นหมด—ยกเว้นเหตุผลเดียว ว่าคืนนั้นคุณวิ่งหนีไปทำไม\"");
                default -> null;
            };
            if (beat != null) {
                setEnemyBark(beat, false);
                cinematicTimer = 1.45f;
            }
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
            battleLog = Loc.t(
                "Not enough SP (" + skill.spCost + " needed). Guard to recover +12 SP.",
                "SP ไม่พอ (ต้องใช้ " + skill.spCost + ") กดตั้งการ์ดเพื่อฟื้น +12 SP ได้");
            sfxToPlay = "denied";
            return false;
        }
        player.stats.sp -= skill.spCost;
        player.adjustCalm(skill.calmDelta);

        boolean basicAttack = "blade_basic".equals(skill.id);
        enemy.consecutiveGuardTurns = 0;
        enemyOffBalance = false;
        enemy.offBalance = false;
        enemy.recentBladeMask = ((enemy.recentBladeMask << 1) | (skill.forceSkill ? 1 : 0)) & 0xF;
        if (skill.forceSkill) {
            if (enemy.humanBoss && !wildEncounter) player.forceCount++;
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
        activePlayerDamagedEnemy = false;
        impactOccurredThisAnim = false;
        vfxTriggeredThisAnim = false;
        overlayTriggeredThisAnim = false;
        pendingShake = 0f;
        pendingBreakFlash = 0f;
        pendingImpactSfx = null;
        animTimer = 0f;
        boolean meleeSkill = (skill.anim == Skill.AnimAction.SLICE || skill.anim == Skill.AnimAction.PIERCE || skill.anim == Skill.AnimAction.CRUSH);
        animDuration = meleeSkill ? 0.78f : (skill.anim == Skill.AnimAction.CAST ? 0.72f : 0.58f);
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
            pendingImpactSfx = "buff";
        }

        if (skill.power > 0f) {
            String eName = Loc.enemyName(enemy.id, enemy.name);
            String sName = Loc.skillName(skill.id, skill.name);
            // Sharp AI Counter Stance triggers against blind basic Attack spam!
            if (basicAttack && enemy.counterStance) {
                enemy.counterStance = false;
                int counterDmg = Math.max(5, Math.round(enemy.atk * 0.95f - player.stats.def * 0.35f));
                player.stats.hp = Math.max(1, player.stats.hp - counterDmg);
                lastFloatingText = Loc.t("COUNTER! -", "สวนกลับ! -") + counterDmg;
                lastFloatingWeak = true;
                activePlayerVfx = "counter_burst";
                activePlayerVfxOnSelf = true;
                pendingShake = 0.22f;
                pendingImpactSfx = "hit";
                battleLog = Loc.t(
                    eName + " read your basic swing and countered for " + counterDmg + " damage!",
                    eName + " อ่านจังหวะฟันธรรมดาออกแล้วสวนกลับโดน " + counterDmg + " ดาเมจ!");
                setEnemyBark(enemy.humanBoss
                    ? Loc.t("\"Read it a mile off. Switch it up!\"", "\"อ่านออกตั้งแต่ไกลโขแล้ว เปลี่ยนท่ามั่งเหอะ!\"")
                    : Loc.t(eName + " snaps back cleanly!", eName + " สวนกลับเข้าเป้าจังๆ!"), true);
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

            float guardMult = enemy.ironGuard && !isWeak && skill.forceSkill ? 0.45f : 1.0f;
            float blindMult = (basicAttack && enemy.blindedPlayer) ? 0.55f : 1.0f;
            float baitMult  = (enemy.baitOpening && skill.forceSkill) ? 1.35f : 1.0f;
            if (basicAttack && enemy.blindedPlayer) enemy.blindedPlayer = false;

            float typeMult = isWeak ? 1.48f : (sorenParry ? 0.48f : (isResist && enemy.crackedTurns == 0 ? 0.65f : 1.0f));
            float defFactor = (enemy.crackedTurns > 0) ? 0.28f : 0.50f;
            int raw = Math.max(4, Math.round((statBase * skill.power - enemy.def * defFactor) * typeMult * guardMult * blindMult * baitMult));

            if (skill.pacifySkill) {
                if (enemy.enraged) {
                    enemy.enraged = false;
                    setEnemyBark(Loc.t(
                        eName + "'s shoulders drop as the steady tone cuts through the wind.",
                        "ไหล่ของ" + eName + "ตกลงเมื่อน้ำเสียงสงบแทรกผ่านลมหนาว"), false);
                }
                // Non-lethal pacify skills soften incoming hits and build hidden Trust (up to final Talk breakthrough on bosses!)
                enemy.softenedThisTurn = true;
                int cap = enemy.humanBoss ? Math.max(0, enemy.trustGoal - 1) : enemy.trustGoal;
                if (enemy.trust < cap) enemy.trust++;
                if (enemy.hp - raw <= 0) raw = Math.max(0, enemy.hp - 1);
            }

            enemy.hp = Math.max(0, enemy.hp - raw);
            activePlayerDamagedEnemy = (raw > 0);
            enemy.ironGuard = false;
            if (isWeak) enemy.counterStance = false;

            boolean disruptedWindup = false;
            if (isWeak && (enemy.heavyTelegraph || enemy.pierceGuardTelegraph || enemy.spDrainTelegraph > 0
                || enemy.plannedKind == EnemyAI.ActionKind.SELF_HEAL
                || enemy.plannedKind == EnemyAI.ActionKind.BLIND_STRIKE)) {
                enemy.intentDisrupted = true;
                disruptedWindup = true;
            }

            if (isWeak) {
                lastFloatingWeak = true;
                lastFloatingText = disruptedWindup
                    ? Loc.t("DISRUPTED! -", "ตัดจังหวะ! -") + raw
                    : Loc.t("WEAK! -", "จุดอ่อน! -") + raw;
                activePlayerOverlayVfx = "guard_break";
                enemy.crackedTurns = 2;
                enemy.timesCracked++;
                pendingShake = 0.20f;
                pendingBreakFlash = 0.24f;
                pendingImpactSfx = "weak";
                battleLog = disruptedWindup
                    ? Loc.t(sName + " hit WEAKNESS & DISRUPTED " + enemy.intentLabel + "!",
                            sName + " ซัดเข้าจุดอ่อนและตัดจังหวะท่า " + Loc.intentLabel(enemy.intentLabel) + " พังยับ!")
                    : Loc.t(sName + " hit " + skill.type.label + " WEAKNESS — Guard Cracked (DEF down)!",
                            sName + " ซัดเข้าจุดอ่อน (" + Loc.dmgLabel(skill.type) + ") — การ์ดแตก (พลังป้องกันลดลง)!");
                setEnemyBark("soren".equals(enemy.id)
                    ? TsvDialogueLoader.text("BARK_SOREN_WEAK",
                        "\"Ugly street tricks... Not in your Ledger.\"",
                        "\"ลูกไม้ข้างถนน... ไม่มีในสมุดของคุณเลยนะ\"")
                    : (enemy.humanBoss ? Loc.t("\"Tch—broke my guard!\"", "\"ชิ—การ์ดแตกจนได้!\"")
                                       : Loc.t(eName + " reels as its guard cracks!", eName + " เซถลาจนการ์ดแตก!")), true);
            } else if (sorenParry) {
                lastFloatingText = Loc.t("PARRIED -", "ปัดป้อง -") + raw;
                activePlayerOverlayVfx = "parry";
                pendingShake = 0.07f;
                pendingImpactSfx = "cancel";
                battleLog = Loc.t(
                    "Soren parries your formal Kalt blade cleanly (" + raw + " dmg). Hit WEAK to crack his guard!",
                    "โซเรนปัดท่าดาบคาลท์ได้หมดจด (" + raw + " ดาเมจ) ซัดจุดอ่อนให้การ์ดแตก!");
                setEnemyBark(TsvDialogueLoader.text("BARK_SOREN_PARRY",
                    "\"Chapter two, line four. Memorized it at twelve.\"",
                    "\"บทที่สอง บรรทัดสี่... ฉันจำได้ตั้งแต่สิบสอง\""), true);
            } else {
                lastFloatingText = "-" + raw + (blindMult < 1f ? Loc.t(" (BLIND)", " (ตาพร่า)") : (isResist ? Loc.t(" (RES)", " (ต้าน)") : ""));
                pendingShake = 0.11f;
                pendingImpactSfx = skill.type == DamageType.EMBER ? "fire"
                    : skill.type == DamageType.CHIME ? "chime" : "hit";
                battleLog = blindMult < 1f
                    ? Loc.t("Flour dust clouds your swing — only " + raw + " damage! Use Skills or Guard.",
                            "ฝุ่นแป้งเข้าตาจนฟันวืดไปครึ่งหนึ่ง — ทำได้แค่ " + raw + " ดาเมจ! ใช้ทักษะหรือตั้งการ์ดแทน")
                    : Loc.t(sName + " deals " + raw + " damage.", sName + " สร้างความเสียหาย " + raw + " หน่วย");
            }

            if (enemy.hp <= 0) {
                enemyKilledByForce = true;
                if (enemy.humanBoss) {
                    player.killCount++;
                    player.adjustCalm(-18);
                }
                battleLog = Loc.t(eName + " drops into the snow.", eName + " ทรุดลงกลางหิมะ");
            }
        } else {
            battleLog = Loc.t(Loc.skillName(skill.id, skill.name) + " steadies your breath.",
                              Loc.skillName(skill.id, skill.name) + " ช่วยปรับลมหายใจให้นิ่งขึ้น");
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
        enemy.recentBladeMask = (enemy.recentBladeMask << 1) & 0xF;
        CombatTell tell = enemy.currentTell();
        currentPlayerAnim = Skill.AnimAction.OPEN_HANDS;
        activePlayerVfx = null;
        activePlayerOverlayVfx = null;
        activePlayerVfxOnSelf = false;
        activePlayerDamagedEnemy = false;
        impactOccurredThisAnim = false;
        vfxTriggeredThisAnim = false;
        overlayTriggeredThisAnim = false;
        pendingShake = 0f;
        pendingBreakFlash = 0f;
        pendingImpactSfx = null;
        animTimer = 0f;
        animDuration = 0.56f;
        lastFloatingWeak = false;
        lastFloatingHeal = false;

        if (tell != null && choiceIndex >= 0 && choiceIndex < tell.options.length) {
            CombatTell.WordOption opt = tell.options[choiceIndex];
            if (opt.butterflyTag != null && !opt.butterflyTag.isEmpty()) {
                triggeredButterflyTags.add(opt.butterflyTag);
            }
            boolean clueBoost = hasClueInsight(choiceIndex);
            boolean offBalBonus = (enemyOffBalance || enemy.offBalance) && opt.hiddenDelta > 0;
            enemyOffBalance = false;
            enemy.offBalance = false;
            int trustGain = opt.hiddenDelta
                + (enemy.baitOpening && opt.hiddenDelta > 0 ? 1 : 0)
                + (clueBoost ? 1 : 0)
                + (offBalBonus ? 1 : 0);
            enemy.trust = Math.max(0, Math.min(enemy.trustGoal, enemy.trust + trustGain));
            enemy.blindedPlayer = false;
            battleLog = clueBoost
                ? (opt.bodyCue + Loc.t(" (Your journal clue hit home!)", " (เบาะแสที่สืบมาแทงใจดำเข้าเต็มๆ!)"))
                : opt.bodyCue;
            String bossBeatBark = (enemy.humanBoss && opt.hiddenDelta > 0)
                ? bossBarkForState(enemy.id, enemy.trust, enemy.canLayArms(),
                    "soren".equals(enemy.id) && (opt.hiddenDelta >= 2 || enemy.trust >= 2))
                : null;
            setEnemyBark(bossBeatBark != null ? bossBeatBark : opt.enemyReply, opt.hiddenDelta < 0);

            if (opt.hiddenDelta >= 2) {
                player.adjustCalm(+9);
                player.honestyScore += 2;
                int hpRec = Math.min(player.stats.maxHp - player.stats.hp, clueBoost ? 10 : 6);
                player.stats.hp += hpRec;
                player.stats.sp = UtilityTool.clamp(player.stats.sp + 6, 0, player.stats.maxSp);
                enemy.enraged = false;
                enemy.softenedThisTurn = true;
                enemy.deepSoftenedThisTurn = true;
                if (enemy.humanBoss) cinematicTimer = 1.45f;
                if (enemy.canLayArms()) {
                    triggerCutIn(CutInKind.MERCY,
                        Loc.t("GUARD LOWERED", "ลดอาวุธลงแล้ว"),
                        Loc.t("NO BLOOD NEEDED — OFFER MERCY", "ไม่ต้องนองเลือด — เลือกวางอาวุธได้เลย"));
                }
                lastFloatingText = enemy.canLayArms() ? Loc.t("GUARD LOWERED", "ลดอาวุธลงแล้ว")
                    : (clueBoost ? Loc.t("CLUE HIT HOME!", "เบาะแสตรงจุด!") : Loc.t("LISTENING...", "กำลังตั้งใจฟัง..."));
                lastFloatingHeal = true;
                activePlayerVfx = "talk_warm";
                enemy.advanceTell();
                sfxToPlay = "chime";
            } else if (opt.hiddenDelta == 1) {
                player.adjustCalm(+5);
                player.honestyScore += 1;
                int hpRec = Math.min(player.stats.maxHp - player.stats.hp, 5);
                player.stats.hp += hpRec;
                player.stats.sp = UtilityTool.clamp(player.stats.sp + 4, 0, player.stats.maxSp);
                enemy.enraged = false;
                enemy.softenedThisTurn = true;
                if (enemy.humanBoss && enemy.canLayArms()) cinematicTimer = 1.45f;
                if (enemy.canLayArms()) {
                    triggerCutIn(CutInKind.MERCY,
                        Loc.t("GUARD LOWERED", "ลดอาวุธลงแล้ว"),
                        Loc.t("NO BLOOD NEEDED — OFFER MERCY", "ไม่ต้องนองเลือด — เลือกวางอาวุธได้เลย"));
                }
                lastFloatingText = enemy.canLayArms() ? Loc.t("GUARD LOWERED", "ลดอาวุธลงแล้ว") : Loc.t("HESITATES...", "เริ่มลังเล...");
                lastFloatingHeal = true;
                activePlayerVfx = "talk_hesitate";
                enemy.advanceTell();
                sfxToPlay = "buff";
            } else {
                player.adjustCalm(-3);
                enemy.enraged = true;
                EnemyAI.onWrongTalkShift(enemy, difficulty);
                lastFloatingText = Loc.t("BRISTLES!", "เดือดดาล!");
                lastFloatingWeak = true;
                activePlayerVfx = "talk_bristle";
                sfxToPlay = "denied";
            }
        }
        // Once the enemy lowers their guard completely, they stop swinging — no unfair parting blow before Offer Mercy!
        pendingEnemyTurn = !enemy.canLayArms();
        phase = Phase.PLAYER_ANIM;
    }

    public void doEndure() {
        if (phase != Phase.PLAYER_MENU) return;
        playerEnduring = true;
        enemyOffBalance = false;
        enemy.offBalance = false;
        enemy.blindedPlayer = false;
        enemy.consecutiveBladeTurns = 0;
        enemy.consecutiveGuardTurns++;
        enemy.recentBladeMask = (enemy.recentBladeMask << 1) & 0xF;
        enemy.lastPlayerMove = "ENDURE";
        int spGain = Math.min(player.stats.maxSp - player.stats.sp, 12);
        int hpGain = Math.min(player.stats.maxHp - player.stats.hp, 12);
        player.stats.sp += spGain;
        player.stats.hp += hpGain;
        player.adjustCalm(+5);
        currentPlayerAnim = Skill.AnimAction.ENDURE;
        activePlayerVfx = "block_guard";
        activePlayerOverlayVfx = null;
        activePlayerVfxOnSelf = true;
        activePlayerDamagedEnemy = false;
        impactOccurredThisAnim = false;
        vfxTriggeredThisAnim = false;
        overlayTriggeredThisAnim = false;
        pendingShake = 0f;
        pendingBreakFlash = 0f;
        pendingImpactSfx = null;
        animTimer = 0f;
        animDuration = 0.52f;
        lastFloatingText = hpGain > 0
            ? Loc.t("GUARD  +", "ตั้งการ์ด  +") + hpGain + " HP  +" + spGain + " SP"
            : Loc.t("GUARD  +", "ตั้งการ์ด  +") + spGain + " SP";
        lastFloatingHeal = true;
        battleLog = Loc.t("Braced with open hands — incoming blow cut by 65%, +" + hpGain + " HP & +" + spGain + " SP.",
                          "ตั้งการ์ดมือเปล่า — ลดดาเมจที่เข้ามา 65% พร้อมฟื้น +" + hpGain + " HP และ +" + spGain + " SP");
        sfxToPlay = "buff";
        pendingEnemyTurn = true;
        phase = Phase.PLAYER_ANIM;
    }

    public boolean doFlee() {
        if (phase != Phase.PLAYER_MENU || !canFlee) {
            battleLog = Loc.t("Cannot flee from a Warden blocking the pass!", "หนีจากผู้คุมที่ขวางทางไม่ได้!");
            sfxToPlay = "denied";
            return false;
        }
        sfxToPlay = "whoosh";
        battleLog = Loc.t("You slip back out of the brush cleanly.", "ถอยหลุดออกจากพงหญ้าได้สำเร็จ");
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
        activePlayerDamagedEnemy = false;
        impactOccurredThisAnim = false;
        vfxTriggeredThisAnim = false;
        overlayTriggeredThisAnim = false;
        pendingShake = 0f;
        pendingBreakFlash = 0f;
        pendingImpactSfx = null;
        animTimer = 0f;
        animDuration = 0.62f;
        lastFloatingText = Loc.t("GUARD LOWERED", "ลดอาวุธลงแล้ว");
        lastFloatingHeal = true;
        String eName = Loc.enemyName(enemy.id, enemy.name);
        battleLog = Loc.t(eName + " lowers the weapon into the winter quiet.",
                          eName + " ค่อยๆ ลดอาวุธลงท่ามกลางความเงียบของฤดูหนาว");
        setEnemyBark("soren".equals(enemy.id)
            ? Loc.t("\"...Turn the winches, then. I'm done with your book.\"", "\"...หมุนกว้านเปิดเถอะ ฉันพอกับสมุดคุณแล้ว\"")
            : (enemy.humanBoss ? Loc.t("\"...Take the ward key. Nobody bleeds today.\"", "\"...เอากุญแจไปเถอะ วันนี้ไม่ต้องมีใครเลือดออก\"")
                               : Loc.t(eName + " backs off quietly.", eName + " ถอยเงียบๆ กลับไป")), false);
        sfxToPlay = "chime";
        pendingEnemyTurn = false;
        phase = Phase.PLAYER_ANIM;
        return true;
    }

    public boolean useSalve() {
        if (phase != Phase.PLAYER_MENU) return false;
        if (player.salves <= 0) {
            battleLog = Loc.t("No Fever-Bark Tonic left in your satchel.", "ยาต้มเปลือกหลิวในย่ามหมดแล้ว");
            sfxToPlay = "denied";
            return false;
        }
        player.salves--;
        enemy.consecutiveGuardTurns = 0;
        int healAmt = Math.max(52, Math.round(player.stats.maxHp * 0.45f));
        int heal = Math.min(player.stats.maxHp - player.stats.hp, healAmt);
        player.stats.hp += heal;
        player.stats.sp = UtilityTool.clamp(player.stats.sp + 14, 0, player.stats.maxSp);
        currentPlayerAnim = Skill.AnimAction.OPEN_HANDS;
        activePlayerVfx = "herbal_heal";
        activePlayerOverlayVfx = null;
        activePlayerVfxOnSelf = true;
        activePlayerDamagedEnemy = false;
        impactOccurredThisAnim = false;
        vfxTriggeredThisAnim = false;
        overlayTriggeredThisAnim = false;
        pendingShake = 0f;
        pendingBreakFlash = 0f;
        pendingImpactSfx = null;
        animTimer = 0f;
        animDuration = 0.54f;
        lastFloatingText = "+" + heal + " HP  +14 SP";
        lastFloatingHeal = true;
        battleLog = Loc.t("Used Hana's Fever-Bark Tonic (" + player.salves + " left).",
                          "ดื่มยาต้มเปลือกหลิวของฮานะ (เหลือ " + player.salves + " ขวด)");
        sfxToPlay = "buff";
        pendingEnemyTurn = true;
        phase = Phase.PLAYER_ANIM;
        return true;
    }

    private void beginEnemyTurn() {
        phase = Phase.ENEMY_ANIM;
        vfxTriggeredThisAnim = false;
        impactOccurredThisAnim = false;
        pendingShake = 0f;
        pendingImpactSfx = null;
        animTimer = 0f;
        animDuration = 0.88f;
        lastFloatingHeal = false;
        lastFloatingWeak = false;
        activeEnemyVfxOnSelf = false;
        activeEnemyRanged = false;
        activeEnemyDamagedPlayer = false;

        EnemyAI.Decision dec = EnemyAI.executeTurn(enemy, player, difficulty, turnNumber);
        if (!enemy.softenedThisTurn) {
            setEnemyBark(dec.bark, dec.kind == EnemyAI.ActionKind.HEAVY_CLEAVE
                || dec.kind == EnemyAI.ActionKind.GUARD_PIERCE
                || dec.kind == EnemyAI.ActionKind.COUNTER_READY
                || dec.kind == EnemyAI.ActionKind.SP_CHILL);
        }
        if (dec.selfHealFrac > 0f) {
            int healAmt = Math.max(10, Math.round(enemy.maxHp * dec.selfHealFrac));
            enemy.hp = Math.min(enemy.maxHp, enemy.hp + healAmt);
            lastFloatingText = "+" + healAmt + " HP";
            lastFloatingHeal = true;
            activeEnemyVfx = "holy_heal";
            activeEnemyVfxOnSelf = true;
            animDuration = 0.56f;
            battleLog = dec.bark;
            sfxToPlay = "buff";
            return;
        }
        if (dec.dmgMultiplier <= 0f) {
            lastFloatingText = enemy.canLayArms()
                ? Loc.t("GUARD LOWERED", "ลดอาวุธลงแล้ว")
                : (dec.kind == EnemyAI.ActionKind.COUNTER_READY
                    ? Loc.t("COUNTER READY", "พร้อมสวนกลับ") : Loc.t("IRON GUARD", "การ์ดเหล็ก"));
            activeEnemyVfx = dec.vfxOverride != null ? dec.vfxOverride : "block_guard";
            activeEnemyVfxOnSelf = true;
            animDuration = 0.56f;
            battleLog = dec.bark;
            sfxToPlay = "buff";
            return;
        }

        activeEnemyVfx = dec.vfxOverride != null ? dec.vfxOverride : "hit_spark";
        activeEnemyRanged = "fireball".equals(activeEnemyVfx) || "frost_nova".equals(activeEnemyVfx)
            || "chimney_smoke".equals(activeEnemyVfx);
        activeEnemyDamagedPlayer = true;
        braceAttempted = false;
        perfectBraceTriggered = false;
        braceWindowActive = false;

        float rageMult = enemy.enraged ? 1.24f : 1.0f;
        float softMult = enemy.deepSoftenedThisTurn ? 0.84f : (enemy.softenedThisTurn ? 0.56f : 1.0f);
        float baseRaw = Math.max(3f, enemy.atk * 1.46f * dec.dmgMultiplier * rageMult * softMult - player.stats.def * 0.54f);
        pendingEnemyDmg = Math.max(3, Math.round(baseRaw));
        pendingSpDrain = dec.spDrain;
        pendingBlinds = dec.blindsNextBasic;
        pendingPiercesGuard = dec.piercesGuard;
        enemyDamageDeferred = true;

        String eName = Loc.enemyName(enemy.id, enemy.name);
        battleLog = playerEnduring
            ? Loc.t(eName + " closes in — press [SPACE / Z] right before impact for a Perfect Brace!",
                    eName + " พุ่งเข้ามา — กด [SPACE / Z] จังหวะก่อนปะทะเพื่อตั้งรับสมบูรณ์แบบ!")
            : Loc.t(eName + " presses the attack!", eName + " พุ่งโจมตีเข้ามา!");
    }

    private void applyDeferredEnemyImpact() {
        float endureMult;
        if (perfectBraceTriggered) {
            endureMult = pendingPiercesGuard ? 0.40f : 0.20f;
        } else if (playerEnduring) {
            endureMult = pendingPiercesGuard ? 0.72f : 0.35f;
        } else {
            endureMult = 1.0f;
        }
        int dmg = Math.max(1, Math.round(pendingEnemyDmg * endureMult));
        player.stats.hp = Math.max(0, player.stats.hp - dmg);

        int spLost = 0;
        if (pendingSpDrain > 0 && !playerEnduring) {
            spLost = Math.min(player.stats.sp, pendingSpDrain);
            player.stats.sp -= spLost;
        }
        if (pendingBlinds && !playerEnduring) {
            enemy.blindedPlayer = true;
        }

        String eName = Loc.enemyName(enemy.id, enemy.name);
        if (perfectBraceTriggered) {
            enemy.crackedTurns = Math.max(enemy.crackedTurns, 1);
            enemyOffBalance = true;
            enemy.offBalance = true;
            int bonusSp = Math.min(player.stats.maxSp - player.stats.sp, 4); // +12 base + +4 Timed Brace = +16 SP total!
            player.stats.sp += bonusSp;
            player.adjustCalm(+4);
            pendingVfx.add(new VfxTrigger("parry", true, 2.35f, true, false, false, false, true));
            lastFloatingWeak = true;
            lastFloatingText = Loc.t("TIMED BRACE! -", "ตั้งรับจังหวะเป๊ะ! -") + dmg
                + (bonusSp > 0 ? ("  +" + bonusSp + " SP") : "");
            pendingShake = 0.04f;
            pendingImpactSfx = "brace_deflect";
            hitStopTimer = 0.068f;
            triggerCutIn(CutInKind.BRACE,
                Loc.t("TIMED BRACE!", "ตั้งรับเป๊ะ!"),
                Loc.t("ENEMY EXPOSED — NEXT TALK BOOSTED", "ศัตรูเสียหลัก — เปิดใจคุยเทิร์นหน้าแรงขึ้น!"));
            battleLog = TsvDialogueLoader.text("BARK_BRACE_WIN",
                "Timed Brace! Cut blow by 80% (-" + dmg + " HP, +16 SP total) — enemy Off Balance for Talk!",
                "ตั้งรับจังหวะเป๊ะ! ลดดาเมจ 80% (-" + dmg + " HP, รวม +16 SP) — ศัตรูเสียจังหวะ เปิดช่องคุยเทิร์นหน้า!");
            return;
        }

        String extra = "";
        if (playerEnduring) {
            extra = pendingPiercesGuard ? Loc.t(" (PIERCED!)", " (ทะลุการ์ด!)") : Loc.t(" (GUARD)", " (กันไว้ได้)");
        } else if (spLost > 0) {
            extra = "  -" + spLost + " SP";
        } else if (pendingBlinds) {
            extra = Loc.t(" (BLIND)", " (ตาพร่า)");
        }
        lastFloatingText = "-" + dmg + extra;
        pendingShake = playerEnduring ? 0.06f : 0.17f;
        pendingImpactSfx = playerEnduring && !pendingPiercesGuard ? "cancel"
            : ("fireball".equals(activeEnemyVfx) ? "fire" : "hit");
        battleLog = Loc.t(
            eName + " hits for " + dmg + " damage"
                + (playerEnduring ? (pendingPiercesGuard ? " (cut through Guard!)." : " (blocked!).")
                : (spLost > 0 ? " & drained " + spLost + " SP!" : (pendingBlinds ? " & clouded your eyes!" : "."))),
            eName + " โจมตีโดน " + dmg + " ดาเมจ"
                + (playerEnduring ? (pendingPiercesGuard ? " (ฟันทะลุการ์ด!)" : " (ตั้งการ์ดรับไว้ได้)")
                : (spLost > 0 ? " พร้อมดูด SP ไป " + spLost + "!" : (pendingBlinds ? " พร้อมสาดฝุ่นบังตา!" : ""))));
    }
}
