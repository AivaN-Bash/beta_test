package ui;

import combat.*;
import java.awt.*;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.List;
import render.HD2DRenderer;
import render.ParticleSystem;
import render.SpriteAtlas;
import story.Loc;
import util.SpringValue;
import world.MapId;

/**
 * Clean, Sharp Medieval Octopath Battle UI:
 *  - NO Boost clutter, NO Trust points, NO easy Persona stun
 *  - Non-blocking Enemy Talk-Back quote box with subtle animated gold speech pulse (zero pause!)
 *  - Crystal-clear NEXT MOVE intent line so any player immediately knows WHY to Guard, Heal, Hit WEAK, or Talk!
 *  - Includes Flee during wild Tall-Grass / Frost-Brush XP farming fights!
 */
public final class BattleUI {
    public enum SubMenu { ROOT, SKILLS, GUARD_HEAL }

    public SubMenu subMenu = SubMenu.ROOT;
    public int rootCursor = 0; // 0=Attack, 1=Talk / Offer Mercy, 2=Skills, 3=Guard / Heal / Flee
    public int subCursor = 0;
    public int speakCursor = 0;

    private final SpringValue menuPop = new SpringValue(16f);

    public void resetForBattle() {
        subMenu = SubMenu.ROOT;
        rootCursor = 0;
        subCursor = 0;
        speakCursor = 0;
        menuPop.snap(20f);
        menuPop.setTarget(0f);
    }

    public void update(float dt) {
        menuPop.update(dt);
    }

    public void draw(Graphics2D g2, int w, int h, CombatEngine eng, MapId mapId,
                     HD2DRenderer hd2d, SpriteAtlas atlas, ParticleSystem particles, float timeSec) {
        int sx = 0, sy = 0;
        if (eng.shakeTimer > 0f && !SpringValue.reducedMotion) {
            int amp = Math.round(eng.shakeTimer * 22f);
            sx = (int) Math.round(Math.sin(timeSec * 85) * amp);
            sy = (int) Math.round(Math.cos(timeSec * 70) * amp * 0.55f);
        }
        g2.translate(sx, sy);

        // Subtle 1.07x cinematic camera push-in during major boss psychological breakthroughs!
        float cineAmt = 0f;
        if (eng.cinematicTimer > 0f && !SpringValue.reducedMotion) {
            float elapsed = 1.45f - eng.cinematicTimer;
            float inF = Math.min(1f, Math.max(0f, elapsed / 0.22f));
            float outF = Math.min(1f, Math.max(0f, eng.cinematicTimer / 0.30f));
            cineAmt = Math.min(inF, outF);
        }

        java.awt.geom.AffineTransform baseTx = g2.getTransform();
        if (cineAmt > 0.005f) {
            double zoom = 1.0 + 0.065 * cineAmt;
            double pivotX = w * 0.42;
            double pivotY = h * 0.46;
            g2.translate(pivotX, pivotY);
            g2.scale(zoom, zoom);
            g2.translate(-pivotX, -pivotY);
        }

        hd2d.renderBattleBackdrop(g2, mapId, particles, w, h, timeSec, eng.player.coldness());

        if (eng.phase == CombatEngine.Phase.SPEAK_CHOICE) {
            RadialGradientPaint spot = new RadialGradientPaint(
                new Point2D.Float(330, 390), 320f,
                new float[]{0f, 0.58f, 1f},
                new Color[]{new Color(245, 204, 118, 28), new Color(10, 9, 8, 105), new Color(8, 7, 6, 175)}
            );
            g2.setPaint(spot);
            g2.fillRect(0, 0, w, h);
        }

        drawBattleActors(g2, w, h, eng, atlas, timeSec);
        g2.setTransform(baseTx);

        // Thin 24px cinema letterbox bars during boss breakthroughs (above stage, clean behind UI!)
        if (cineAmt > 0.005f) {
            int barH = Math.round(24f * cineAmt);
            g2.setColor(new Color(8, 8, 9, Math.round(225f * cineAmt)));
            g2.fillRect(0, 0, w, barH);
            g2.fillRect(0, h - barH, w, barH);
        }

        drawPortraitTimeline(g2, eng, atlas);
        drawTopRightVitals(g2, w, eng);
        drawCutInOverlay(g2, w, eng, atlas);

        if (eng.breakFlashTimer > 0f && !SpringValue.reducedMotion) {
            int fa = Math.min(82, Math.round((eng.breakFlashTimer / 0.24f) * 82));
            g2.setColor(new Color(245, 208, 118, fa));
            g2.fillRect(0, 0, w, h);
        }

        drawActionOverlay(g2, w, h, eng);
        g2.translate(-sx, -sy);
    }

    private void drawPortraitTimeline(Graphics2D g2, CombatEngine eng, SpriteAtlas atlas) {
        int cy = 46;
        g2.setColor(new Color(220, 212, 194, 120));
        g2.drawLine(46, cy, 456, cy);
        g2.drawLine(46, cy + 3, 456, cy + 3);

        // Cross-department live emotional portraits: icons immediately mirror Guard Lowered, Force, Brace & Hit!
        SpriteAtlas.AnimSet eset = atlas.actors.getOrDefault(eng.enemy.spriteKey, atlas.actors.get("knight"));
        BufferedImage bramIcon = (eng.hitFlashTimer > 0f && eng.phase == CombatEngine.Phase.ENEMY_ANIM)
            ? (eng.playerEnduring ? atlas.battleGuardL[Math.min(2, atlas.battleGuardL.length - 1)] : atlas.battleHitL[0])
            : (eng.enemy.canLayArms() && atlas.bramWarmSmile != null ? atlas.bramWarmSmile
                : (eng.player.isForceRoute() && atlas.bramSternFace != null ? atlas.bramSternFace : atlas.playerIdleDown[0]));
        BufferedImage enemyIcon = (eng.enemy.canLayArms() || eng.enemy.spared)
            ? (eset.idleCalmedRight != null && eset.idleCalmedRight.length > 0 ? eset.idleCalmedRight[0] : eset.idleRight[0])
            : ((eng.hitFlashTimer > 0f && eng.phase == CombatEngine.Phase.PLAYER_ANIM) ? eset.hitRight[0] : eset.idleRight[0]);

        boolean bramNow = eng.phase != CombatEngine.Phase.ENEMY_ANIM;
        drawDiamondPortrait(g2, 74, cy, 28, bramNow ? bramIcon : enemyIcon, true, bramNow ? Theme.GOLD : Theme.WEAK_RED);
        drawDiamondPortrait(g2, 146, cy, 20, bramNow ? enemyIcon : bramIcon, false, Theme.HAIRLINE);

        g2.setColor(new Color(220, 212, 194, 160));
        int mx = 268;
        g2.drawLine(mx + 8, cy - 16, mx - 6, cy);
        g2.drawLine(mx - 6, cy, mx + 8, cy + 16);
        g2.drawLine(mx + 15, cy - 16, mx + 1, cy);
        g2.drawLine(mx + 1, cy, mx + 15, cy + 16);
        g2.setFont(Theme.NUM_SM);
        g2.setColor(Theme.TAUPE);
        g2.drawString(Loc.t("NEXT", "ถัดไป"), mx - 12, cy + 32);

        drawDiamondPortrait(g2, 326, cy, 18, bramIcon, false, Theme.HAIRLINE);
        drawDiamondPortrait(g2, 376, cy, 18, enemyIcon, false, Theme.HAIRLINE);
    }

    private void drawDiamondPortrait(Graphics2D g2, int cx, int cy, int r, BufferedImage sprite, boolean active, Color border) {
        Polygon dia = new Polygon(new int[]{cx, cx + r, cx, cx - r}, new int[]{cy - r, cy, cy + r, cy}, 4);
        g2.setColor(active ? new Color(24, 38, 68, 232) : new Color(18, 17, 16, 216));
        g2.fillPolygon(dia);

        Shape oldClip = g2.getClip();
        g2.setClip(dia);
        if (sprite != null) {
            int[] b = SpriteAtlas.measureOpaqueBounds(sprite);
            int bw = Math.max(12, b[2] - b[0] + 1);
            int bh = Math.max(12, b[3] - b[1] + 1);
            float sc = (r * 2.15f) / Math.max(bw, bh * 0.80f);
            int dw = Math.round(sprite.getWidth() * sc);
            int dh = Math.round(sprite.getHeight() * sc);
            int headCx = Math.round(((b[0] + b[2]) * 0.5f) * sc);
            int headCy = Math.round((b[1] + bh * 0.28f) * sc);
            g2.drawImage(sprite, cx - headCx, cy - headCy, dw, dh, null);
        }
        g2.setClip(oldClip);

        g2.setColor(active ? Theme.IVORY : border);
        g2.drawPolygon(dia);
    }

    /** Resource-smart ZZZ-style asymmetric angled cut-in strip for Timed Brace, Guard Cracked & Guard Lowered! */
    private void drawCutInOverlay(Graphics2D g2, int w, CombatEngine eng, SpriteAtlas atlas) {
        if (eng.cutInTimer <= 0f || eng.cutInKind == CombatEngine.CutInKind.NONE) return;
        float elapsed = 0.95f - eng.cutInTimer;
        float inF = SpringValue.reducedMotion ? 1f : Math.min(1f, elapsed / 0.12f);
        float outF = SpringValue.reducedMotion ? 1f : Math.min(1f, eng.cutInTimer / 0.22f);
        float vis = Math.min(inF, outF);
        if (vis <= 0.02f) return;

        int slideX = SpringValue.reducedMotion ? 0 : Math.round((1f - inF) * -86f);
        int bw = 428, bh = 58;
        int bx = (w - bw) / 2 + slideX;
        int by = 82;

        Color accent = switch (eng.cutInKind) {
            case BRACE -> new Color(132, 198, 240);
            case BREAK -> Theme.GOLD;
            case MERCY -> new Color(162, 218, 246);
            default    -> Theme.GOLD;
        };

        Composite oldC = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1f, vis * 0.96f)));

        // Hard solid ink offset shadow + sharp angled ZZZ parallelogram (ZERO rounded-xl or blurry drop shadows!)
        Polygon shadow = new Polygon(
            new int[]{bx + 16, bx + bw + 5, bx + bw - 11, bx + 5},
            new int[]{by + 5,  by + 5,      by + bh + 5,  by + bh + 5}, 4);
        g2.setColor(new Color(10, 9, 12, 215));
        g2.fillPolygon(shadow);

        Polygon plate = new Polygon(
            new int[]{bx + 11, bx + bw, bx + bw - 16, bx},
            new int[]{by,      by,      by + bh,      by + bh}, 4);
        g2.setColor(new Color(22, 19, 28, 242));
        g2.fillPolygon(plate);
        g2.setColor(accent);
        g2.drawPolygon(plate);

        // Sharp left diagonal color slash band
        Polygon slash = new Polygon(
            new int[]{bx + 11, bx + 22, bx + 11, bx},
            new int[]{by,      by,      by + bh, by + bh}, 4);
        g2.fillPolygon(slash);

        // Enamel sticker-rimmed emotional portrait inside cut-in notch
        SpriteAtlas.AnimSet eset = atlas.actors.getOrDefault(eng.enemy.spriteKey, atlas.actors.get("knight"));
        BufferedImage rawPort = switch (eng.cutInKind) {
            case MERCY -> (eset.idleCalmedRight != null && eset.idleCalmedRight.length > 0) ? eset.idleCalmedRight[0] : eset.idleRight[0];
            case BRACE -> atlas.battleGuardL[Math.min(2, atlas.battleGuardL.length - 1)];
            default    -> atlas.battleSliceL[Math.min(2, atlas.battleSliceL.length - 1)];
        };
        BufferedImage rimPort = atlas.withStickerRim(rawPort, accent);
        Shape oldClip = g2.getClip();
        g2.setClip(bx + 22, by + 2, 74, bh - 4);
        g2.drawImage(rimPort, bx - 30, by - 26, 192, 192, null);
        g2.setClip(oldClip);

        g2.setFont(Theme.SUBHEADER);
        g2.setColor(accent);
        g2.drawString(eng.cutInTitle, bx + 104, by + (Loc.isThai() ? 27 : 26));
        g2.setFont(Theme.NUM_SM);
        g2.setColor(Theme.IVORY);
        g2.drawString(eng.cutInSub, bx + 104, by + (Loc.isThai() ? 47 : 46));
        g2.setComposite(oldC);
    }

    private void drawTopRightVitals(Graphics2D g2, int w, CombatEngine eng) {
        int x = w - 284, y = 20, cw = 260;
        Color glow = eng.player.isForceRoute() ? new Color(128, 34, 34, 150) : new Color(28, 68, 142, 160);
        g2.setPaint(new GradientPaint(x - 36, y, new Color(10, 12, 18, 0), x + 40, y, glow));
        g2.fillRect(x - 36, y - 4, cw + 60, 108);

        g2.setFont(Theme.HEADER);
        g2.setColor(Theme.IVORY);
        g2.drawString(Loc.t(eng.player.name, "บราม"), x, y + 22);
        g2.setFont(Theme.NUM_SM);
        g2.setColor(Theme.TAUPE);
        g2.drawString("Lv." + eng.player.stats.level + "  " + Loc.diffLabel(eng.difficulty), x + 114, y + 20);

        g2.setFont(Theme.NUM_SM);
        g2.setColor(Theme.PARCHMENT);
        g2.drawString("HP", x, y + 46);
        String hpTxt = eng.player.stats.hp + " / " + eng.player.stats.maxHp;
        int hpW = g2.getFontMetrics().stringWidth(hpTxt);
        g2.setFont(Theme.NUM);
        g2.setColor(Theme.IVORY);
        g2.drawString(hpTxt, x + cw - hpW - 8, y + 46);
        Theme.drawSleekBar(g2, x, y + 51, cw - 8, 5, eng.player.stats.hp, eng.player.stats.maxHp,
            eng.player.stats.hp < eng.player.stats.maxHp * 0.35f ? Theme.HP_LOW : Theme.HP_BAR);

        g2.setFont(Theme.NUM_SM);
        g2.setColor(Theme.PARCHMENT);
        g2.drawString("SP", x, y + 72);
        String spTxt = eng.player.stats.sp + " / " + eng.player.stats.maxSp;
        int spW = g2.getFontMetrics().stringWidth(spTxt);
        g2.setFont(Theme.NUM);
        g2.setColor(Theme.IVORY);
        g2.drawString(spTxt, x + cw - spW - 8, y + 72);
        Theme.drawSleekBar(g2, x, y + 77, cw - 8, 5, eng.player.stats.sp, eng.player.stats.maxSp, Theme.SP_BAR);

        g2.setFont(Theme.NUM_SM);
        g2.setColor(Theme.TAUPE);
        g2.drawString(Loc.t("Calm", "ใจนิ่ง"), x, y + 98);
        Theme.drawSleekBar(g2, x + 48, y + 92, cw - 56, 4, eng.player.calm, 100,
            eng.player.calm < 45 ? Theme.WEAK_RED : Theme.GOLD);
    }

    private void drawBattleActors(Graphics2D g2, int w, int h, CombatEngine eng,
                                  SpriteAtlas atlas, float timeSec) {
        int floorY = 472;
        float pFrac = Math.min(1f, eng.animTimer / Math.max(0.01f, eng.animDuration));

        // Subtle atmospheric valley mist ribbon drifting across the battle floor for HD-2D depth
        float mistShift = (float) Math.sin(timeSec * 0.55) * 34f;
        g2.setPaint(new GradientPaint(0, floorY - 38, new Color(208, 222, 236, 0),
            0, floorY + 24, new Color(190, 208, 224, 24)));
        g2.fillRect(Math.round(-40 + mistShift), floorY - 38, w + 80, 62);

        // --- ENEMY (LEFT SIDE — constant crisp pixel scale & exact foot-baseline grounding!) ---
        EnemyUnit e = eng.enemy;
        SpriteAtlas.AnimSet eset = atlas.actors.getOrDefault(e.spriteKey, atlas.actors.get("knight"));
        int enemyAnchorX = 316; // Visual ground center of enemy on left
        int enemyCenterX = enemyAnchorX;

        if (eng.phase == CombatEngine.Phase.SPEAK_CHOICE && e.currentTell() != null) {
            switch (e.currentTell().cue) {
                case SHAKING_GRIP -> enemyCenterX += (int) (Math.sin(timeSec * 42) * 3);
                case GUARD_FLINCH -> enemyCenterX += (int) (Math.sin(timeSec * 12) * 5);
                case EYES_AVERTED -> enemyCenterX -= 8;
                default -> {}
            }
        }

        // Subtle pulsing tactical telegraph aura directly under enemy feet (warm gold peace aura when Guard Lowered!)
        if (e.hp > 0 && eng.phase == CombatEngine.Phase.PLAYER_MENU) {
            Color auraCol = null;
            if (e.canLayArms() || e.spared) auraCol = new Color(235, 206, 128);
            else if (e.heavyTelegraph || e.pierceGuardTelegraph) auraCol = new Color(236, 98, 72);
            else if (e.spDrainTelegraph > 0) auraCol = "voss".equals(e.id) ? new Color(246, 152, 68) : new Color(108, 204, 248);
            else if (e.plannedKind == EnemyAI.ActionKind.SELF_HEAL) auraCol = new Color(126, 212, 138);
            else if (e.counterStance || e.ironGuard || e.plannedKind == EnemyAI.ActionKind.COUNTER_READY) auraCol = new Color(224, 202, 132);
            if (auraCol != null) {
                float pulse = 0.55f + 0.45f * (float) Math.sin(timeSec * (e.canLayArms() ? 2.6 : 5.2));
                int rw = Math.round(138 + pulse * 14);
                int rh = Math.round(30 + pulse * 4);
                g2.setColor(new Color(auraCol.getRed(), auraCol.getGreen(), auraCol.getBlue(), Math.round(38 + pulse * 46)));
                g2.fillOval(enemyCenterX - rw / 2, floorY + 12 - rh / 2, rw, rh);
                g2.setColor(new Color(auraCol.getRed(), auraCol.getGreen(), auraCol.getBlue(), Math.round(96 + pulse * 92)));
                g2.drawOval(enemyCenterX - rw / 2, floorY + 12 - rh / 2, rw, rh);
            }
        }

        BufferedImage enemyFrame;
        int enemyFootPx = eset.idleFootY;
        boolean enemySteppingBack = false;
        boolean enemyFaintKO = false;
        boolean enemyImpactHit = eng.phase == CombatEngine.Phase.PLAYER_ANIM
            && eng.activePlayerDamagedEnemy && eng.impactOccurredThisAnim;
        boolean enemyUseRig = false;
        boolean enemyRigCalmed = false;
        float enemyRigWalkRad = 0f, enemyRigMoveBlend = 0f, enemyRigFacing = 1f;
        float enemyElasticTilt = 0f, enemyElasticSx = 1f, enemyElasticSy = 1f, enemyElasticBounce = 0f;

        if (e.hp <= 0) {
            if (eset.hasDedicatedDeath) {
                int f = Math.min(eset.deathRight.length - 1, (int) (pFrac * eset.deathRight.length));
                enemyFrame = eset.deathRight[f];
                enemyFootPx = eset.deathFootY;
            } else {
                enemyFrame = eset.idleRight[0];
                enemyFootPx = eset.idleFootY;
                enemyFaintKO = true;
            }
        } else if (eng.phase == CombatEngine.Phase.ENEMY_ANIM) {
            if (eng.activeEnemyVfxOnSelf) {
                enemyFrame = eset.idleRight[0];
                enemyUseRig = (eset.rig != null);
                enemyElasticSy = 1f + (float) Math.sin(pFrac * Math.PI) * 0.08f;
                enemyElasticSx = 1f - (float) Math.sin(pFrac * Math.PI) * 0.04f;
            } else if (eng.activeEnemyRanged) {
                float step = (float) Math.sin(Math.min(1f, pFrac) * Math.PI);
                enemyCenterX = enemyAnchorX + Math.round(step * 28f);
                enemyFrame = eset.idleRight[0];
                enemyUseRig = (eset.rig != null);
                enemyRigMoveBlend = step * 0.65f;
                enemyRigWalkRad = pFrac * 6.2f;
            } else {
                // Smooth 60 FPS Eased Melee Lunge: dash (rig sprint) -> pullback-lunge elastic strike -> retreat (rig sprint)!
                if (pFrac < 0.26f) {
                    float t = pFrac / 0.26f;
                    float ease = t * t * (3f - 2f * t);
                    enemyCenterX = enemyAnchorX + Math.round(ease * 336f);
                    enemyFrame = eset.runRight[((int) (t * eset.runRight.length * 1.15f)) % eset.runRight.length];
                    enemyFootPx = eset.runFootY;
                    enemyUseRig = (eset.rig != null);
                    enemyRigMoveBlend = 1.0f;
                    enemyRigWalkRad = t * 10.5f;
                    enemyRigFacing = 1f;
                } else if (pFrac < 0.78f) {
                    float aFrac = (pFrac - 0.26f) / 0.52f;
                    float lungeCurve;
                    if (aFrac < 0.22f) {
                        float u = aFrac / 0.22f;
                        float s = (float) Math.sin(u * Math.PI * 0.5);
                        lungeCurve = -10f * s;
                        enemyElasticTilt = -0.14f * s;
                        enemyElasticSx = 1f - 0.05f * s;
                        enemyElasticSy = 1f + 0.06f * s;
                    } else if (aFrac < 0.48f) {
                        float u = (aFrac - 0.22f) / 0.26f;
                        float s = u * u * (3f - 2f * u);
                        lungeCurve = -10f + 34f * s;
                        enemyElasticTilt = -0.14f + 0.29f * s;
                        enemyElasticSx = 0.95f + 0.13f * s;
                        enemyElasticSy = 1.06f - 0.12f * s;
                        enemyElasticBounce = -3.5f * (float) Math.sin(u * Math.PI);
                    } else {
                        float u = (aFrac - 0.48f) / 0.52f;
                        float s = u * u * (3f - 2f * u);
                        lungeCurve = 24f * (1f - s);
                        enemyElasticTilt = 0.15f * (1f - s);
                        enemyElasticSx = 1.08f - 0.08f * s;
                        enemyElasticSy = 0.94f + 0.06f * s;
                    }
                    enemyCenterX = enemyAnchorX + 336 + Math.round(lungeCurve);
                    if (eset.bodyA) {
                        int idx = Math.min(eset.attackRight.length - 1, (int) (aFrac * eset.attackRight.length));
                        enemyFrame = eset.attackRight[idx];
                        enemyFootPx = eset.idleFootY;
                    } else {
                        enemyFrame = eset.runRight[((int) (aFrac * eset.runRight.length * 1.2f)) % eset.runRight.length];
                        enemyFootPx = eset.runFootY;
                    }
                } else {
                    float t = (pFrac - 0.78f) / 0.22f;
                    float ease = t * t * (3f - 2f * t);
                    enemyCenterX = enemyAnchorX + Math.round((1f - ease) * 336f);
                    enemyFrame = eset.runLeft[((int) (t * eset.runLeft.length * 1.15f)) % eset.runLeft.length];
                    enemyFootPx = eset.runFootY;
                    enemySteppingBack = true;
                    enemyUseRig = (eset.rig != null);
                    enemyRigMoveBlend = 1.0f;
                    enemyRigWalkRad = t * 10.5f;
                    enemyRigFacing = -1f;
                }
            }
        } else if (enemyImpactHit) {
            float recP = Math.min(1f, (pFrac - 0.40f) / 0.55f);
            float s = (float) Math.sin(Math.max(0f, recP) * Math.PI);
            enemyCenterX = enemyAnchorX - Math.round(s * 20f);
            enemyElasticTilt = -0.16f * s;
            enemyElasticSx = 1f - 0.07f * s;
            enemyElasticSy = 1f + 0.07f * s;
            int idx = Math.min(eset.hitRight.length - 1, Math.max(0, (int) (recP * eset.hitRight.length)));
            enemyFrame = eset.hitRight[idx];
            enemyFootPx = eset.idleFootY;
        } else if (e.canLayArms() || e.spared) {
            BufferedImage[] calmed = (eset.idleCalmedRight != null && eset.idleCalmedRight.length > 0)
                ? eset.idleCalmedRight : eset.idleRight;
            enemyFrame = calmed[0];
            enemyFootPx = eset.idleFootY;
            enemyUseRig = (eset.calmedRig != null);
            enemyRigCalmed = true;
        } else {
            boolean halfway = e.trust > 0 && e.trust * 2 >= e.trustGoal;
            if (halfway) enemyCenterX -= 3;
            enemyFrame = eset.idleRight[0];
            enemyFootPx = eset.idleFootY;
            enemyUseRig = (eset.rig != null);
        }

        // UNIFIED INTEGER PIXEL SCALING: 2.0x (192x192) for 96x96 Soren-style cast!
        float eScale = eset.bodyA ? 2.0f : 4.55f;
        int eW = Math.round(enemyFrame.getWidth() * eScale);
        int eH = Math.round(enemyFrame.getHeight() * eScale);
        int eDrawX = enemyCenterX - eW / 2;
        int eDrawY = (floorY + 14) - Math.round((enemyFootPx + 1) * eScale) + (enemyFaintKO ? 14 : 0);
        int enemyBaseX = enemyAnchorX - 76;

        // Soft grounded contact shadow scaling subtly with elastic bounce!
        g2.setColor(new Color(8, 7, 6, enemyFaintKO ? 115 : 168));
        int shW = Math.round((eset.bodyA ? 114 : 118) * (1f + enemyElasticBounce * 0.015f));
        g2.fillOval(enemyCenterX - shW / 2, floorY + 2, shW, 24);

        Composite oldComp = g2.getComposite();
        if (enemyFaintKO) g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.58f));
        if (enemyUseRig && eset.bodyA) {
            render.ChibiRig60 activeRig = (enemyRigCalmed && eset.calmedRig != null) ? eset.calmedRig : eset.rig;
            Color groundAura = (e.canLayArms() || e.spared)
                ? new Color(162, 216, 246)
                : (eng.phase == CombatEngine.Phase.ENEMY_ANIM ? new Color(224, 92, 92) : null);
            activeRig.drawArticulated(
                g2, enemyCenterX, floorY + 12f, 2.0f,
                timeSec, 0.7f, enemyRigWalkRad, enemyRigMoveBlend,
                enemyRigFacing, 0f, enemyRigCalmed, groundAura);
        } else if (eset.bodyA && !enemyFaintKO && e.hp > 0) {
            render.ChibiRig60.drawElasticPose(
                g2, enemyFrame, enemyCenterX, floorY + 12f, 2.0f,
                1f, enemyElasticBounce, enemyElasticTilt, enemyElasticSx, enemyElasticSy, enemyFootPx);
        } else {
            g2.drawImage(enemyFrame, eDrawX, eDrawY, eW, eH, null);
        }
        // Crisp 100ms pixel-exact white silhouette hit-flash directly on struck enemy (ZERO flat oval!)
        if (enemyImpactHit && eng.hitFlashTimer > 0f && !SpringValue.reducedMotion) {
            float fa = Math.min(0.72f, eng.hitFlashTimer / 0.12f * 0.72f);
            drawPixelFlash(g2, enemyFrame, eDrawX, eDrawY, eW, eH, new Color(255, 248, 224), fa);
        }
        g2.setComposite(oldComp);

        // Non-Blocking Enemy Talk-Back Speech Bubble (Ticket-04: +6px TH vertical padding so stacked vowels never clip!)
        if (eng.enemyBark != null && !eng.enemyBark.isEmpty() && eng.phase != CombatEngine.Phase.SPEAK_CHOICE) {
            g2.setFont(Theme.BODY_SM);
            FontMetrics bfm = g2.getFontMetrics();
            boolean thai = Loc.isThai();
            int lineH = thai ? 28 : 21;
            int padV = thai ? 16 : 10; // exact +6px vertical box padding in TH mode!
            List<String> bLines = Theme.wrapLines(eng.enemyBark, bfm, 540);
            int maxW = 0;
            for (String bl : bLines) maxW = Math.max(maxW, bfm.stringWidth(bl));
            int bw = Math.min(596, maxW + 48);
            int bh = padV * 2 + bLines.size() * lineH;
            int bx = Math.max(36, Math.min(w - bw - 36, enemyAnchorX - bw / 2));
            int by = 172 - Math.max(0, (bLines.size() - 1) * (thai ? 18 : 14));
            boolean fresh = eng.barkPulseTimer > 0f;
            Theme.drawMedievalPanel(g2, bx, by, bw, bh, fresh);
            Theme.drawDiamond(g2, Math.max(bx + 28, Math.min(bx + bw - 28, enemyAnchorX)), by + bh + 2, 4, fresh ? Theme.GOLD : Theme.GOLD_DIM);
            g2.setColor(fresh ? Theme.IVORY : Theme.PARCHMENT);
            for (int i = 0; i < bLines.size(); i++) {
                g2.drawString(bLines.get(i), bx + 24, by + padV + (thai ? 19 : 15) + i * lineH);
            }
        }

        // --- UNDER-ENEMY VULNERABILITY, MOOD & CLEAR NEXT MOVE INTENT ---
        int vx = enemyBaseX - 10, vy = floorY + 34;
        String dispName = Loc.enemyName(e.id, e.name);
        g2.setFont(Theme.SUBHEADER);
        g2.setColor(Theme.IVORY);
        g2.drawString(dispName, vx, vy);
        int nameW = g2.getFontMetrics().stringWidth(dispName);
        g2.setFont(Theme.NUM_SM);
        g2.setColor(e.crackedTurns > 0 ? Theme.BREAK_GOLD
            : (e.counterStance || e.ironGuard ? Theme.WEAK_RED
            : (e.baitOpening ? Theme.GOLD : Theme.TAUPE)));
        String statusTag = e.offBalance
            ? Loc.t("EXPOSED (TALK+)", "เสียหลัก (คุยแรงขึ้น!)")
            : (e.crackedTurns > 0
                ? Loc.t("CRACKED (" + e.crackedTurns + "t)", "การ์ดแตก (" + e.crackedTurns + " เทิร์น)")
                : (e.counterStance ? Loc.t("COUNTER READY", "พร้อมสวนกลับ!")
                : (e.ironGuard ? Loc.t("IRON GUARD", "การ์ดเหล็ก")
                : (e.baitOpening ? Loc.t("RIBS OPEN!", "เปิดช่อง!") : ("Lv." + e.level)))));
        g2.drawString(statusTag, vx + nameW + 12, vy);

        Theme.drawSleekBar(g2, vx, vy + 8, 240, 6, e.hp, e.maxHp, Theme.WEAK_RED);

        // Weaknesses icon strip
        g2.setFont(Theme.NUM_SM);
        g2.setColor(Theme.TAUPE);
        String weakLbl = Loc.t("WEAK", "แพ้");
        g2.drawString(weakLbl, vx, vy + 34);
        int wx = vx + Math.max(48, g2.getFontMetrics().stringWidth(weakLbl) + 12);
        for (DamageType dt : e.weaknesses) {
            boolean known = e.revealedWeaknesses.contains(dt) || eng.difficulty == Difficulty.EASY;
            g2.setColor(new Color(20, 18, 16, 232));
            g2.fillRect(wx, vy + 18, 24, 24);
            g2.setColor(known ? Theme.GOLD : Theme.HAIRLINE);
            g2.drawRect(wx, vy + 18, 24, 24);
            if (known) Theme.drawIcon(g2, wx + 5, vy + 23, Theme.iconForType(dt), Theme.IVORY);
            else {
                g2.setFont(Theme.NUM_SM);
                g2.setColor(Theme.TAUPE);
                g2.drawString("?", wx + 8, vy + 35);
            }
            wx += 28;
        }
        // Expressive human mood right next to WEAK icons
        g2.setFont(Theme.BODY_SM);
        g2.setColor(e.canLayArms() ? Theme.BREAK_GOLD : (e.enraged ? Theme.WEAK_RED : Theme.PARCHMENT));
        g2.drawString(Loc.enemyMood(e.moodLabel()), wx + 10, vy + 35);

        // Crystal-clear NEXT MOVE hint so any player knows WHY to Guard, Heal, Hit WEAK to Disrupt, or Talk!
        if (e.hp > 0 && !e.spared) {
            String nextLine = Loc.t("NEXT: ", "เทิร์นหน้า: ") + Loc.intentLabel(e.intentLabel)
                + " — " + Loc.intentHint(e.intentHint);
            g2.setFont(Theme.BODY_SM);
            boolean urgent = e.heavyTelegraph || e.pierceGuardTelegraph || e.spDrainTelegraph > 0
                || e.plannedKind == EnemyAI.ActionKind.COUNTER_READY
                || e.plannedKind == EnemyAI.ActionKind.SELF_HEAL
                || e.plannedKind == EnemyAI.ActionKind.BLIND_STRIKE
                || e.plannedKind == EnemyAI.ActionKind.BAIT_OPENING;
            Color nextCol = urgent ? Theme.BREAK_GOLD : Theme.PARCHMENT;
            g2.setColor(new Color(14, 12, 11, 206));
            int nw = g2.getFontMetrics().stringWidth(nextLine) + 18;
            g2.fillRect(vx - 4, vy + 48, nw, 24);
            g2.setColor(nextCol);
            g2.drawString(nextLine, vx + 4, vy + 65);
        }

        // --- BRAM (RIGHT-CENTER, grounded boots + synced melee/cast/guard choreography!) ---
        int bramBaseX = 684;
        int bramX = bramBaseX;
        int bramY = floorY - 126;

        boolean bramImpactHit = (eng.phase == CombatEngine.Phase.ENEMY_ANIM && eng.activeEnemyDamagedPlayer && eng.impactOccurredThisAnim)
            || (eng.phase == CombatEngine.Phase.PLAYER_ANIM && "counter_burst".equals(eng.activePlayerVfx) && eng.impactOccurredThisAnim);
        BufferedImage bramFrame;
        boolean bramUseRig = false;
        float bramFacing = -1f, bramBounce = 0f, bramTilt = 0f, bramSx = 1f, bramSy = 1f;

        if (eng.phase == CombatEngine.Phase.DEFEAT) {
            int f = Math.min(atlas.battleDeathL.length - 1, (int) (timeSec * 6));
            bramFrame = atlas.battleDeathL[f];
        } else if (eng.phase == CombatEngine.Phase.PLAYER_ANIM) {
            boolean isMelee = eng.currentPlayerAnim == Skill.AnimAction.SLICE
                || eng.currentPlayerAnim == Skill.AnimAction.PIERCE
                || eng.currentPlayerAnim == Skill.AnimAction.CRUSH;
            if (isMelee) {
                BufferedImage[] atkSheet = switch (eng.currentPlayerAnim) {
                    case SLICE -> atlas.battleSlice;
                    case PIERCE -> atlas.battlePierce;
                    default -> atlas.battleCrush;
                };
                if (pFrac < 0.24f) {
                    float t = pFrac / 0.24f;
                    float ease = t * t * (3f - 2f * t);
                    bramX = bramBaseX - Math.round(ease * 316f);
                    bramFrame = atlas.battleRun[((int) (t * atlas.battleRun.length * 1.15f)) % atlas.battleRun.length];
                    bramFacing = -1f;
                    float arc = (float) Math.abs(Math.sin(t * 9.5f));
                    bramBounce = -3.4f * arc;
                    bramTilt = 0.095f;
                    bramSy = 1f + (arc - 0.45f) * 0.055f;
                    bramSx = 1f - (arc - 0.45f) * 0.032f;
                } else if (pFrac < 0.78f) {
                    float aFrac = (pFrac - 0.24f) / 0.54f;
                    float strikeShift;
                    if (aFrac < 0.22f) {
                        float u = aFrac / 0.22f;
                        float s = (float) Math.sin(u * Math.PI * 0.5);
                        strikeShift = 8f * s;
                        bramTilt = -0.14f * s;
                        bramSx = 1f - 0.05f * s;
                        bramSy = 1f + 0.06f * s;
                    } else if (aFrac < 0.50f) {
                        float u = (aFrac - 0.22f) / 0.28f;
                        float s = u * u * (3f - 2f * u);
                        strikeShift = 8f - 26f * s;
                        bramTilt = -0.14f + 0.30f * s;
                        bramSx = 0.95f + 0.14f * s;
                        bramSy = 1.06f - 0.13f * s;
                        bramBounce = -3.6f * (float) Math.sin(u * Math.PI);
                    } else {
                        float u = (aFrac - 0.50f) / 0.50f;
                        float s = u * u * (3f - 2f * u);
                        strikeShift = -18f * (1f - s);
                        bramTilt = 0.16f * (1f - s);
                        bramSx = 1.09f - 0.09f * s;
                        bramSy = 0.93f + 0.07f * s;
                    }
                    bramX = bramBaseX - 316 + Math.round(strikeShift);
                    bramFrame = atkSheet[Math.min(atkSheet.length - 1, (int) (aFrac * atkSheet.length))];
                    bramFacing = -1f;
                } else {
                    float t = (pFrac - 0.78f) / 0.22f;
                    float ease = t * t * (3f - 2f * t);
                    bramX = bramBaseX - Math.round((1f - ease) * 316f);
                    bramFrame = atlas.battleRun[((int) (t * atlas.battleRun.length * 1.15f)) % atlas.battleRun.length];
                    bramFacing = 1f;
                    float arc = (float) Math.abs(Math.sin(t * 9.5f));
                    bramBounce = -3.2f * arc;
                    bramTilt = 0.085f;
                }
            } else if (eng.currentPlayerAnim == Skill.AnimAction.ENDURE) {
                bramX = bramBaseX + 4;
                bramFrame = atlas.battleGuard[((int) (pFrac * atlas.battleGuard.length)) % atlas.battleGuard.length];
                bramFacing = -1f;
                float settle = (float) Math.sin(Math.min(1f, pFrac * 1.8f) * Math.PI * 0.5);
                bramSy = 1f - 0.055f * settle;
                bramSx = 1f + 0.05f * settle;
            } else if (eng.currentPlayerAnim == Skill.AnimAction.CAST) {
                float lean = (float) Math.sin(pFrac * Math.PI);
                bramX = bramBaseX - Math.round(lean * 18f);
                bramFrame = atlas.battleCast[((int) (pFrac * atlas.battleCast.length * 1.2f)) % atlas.battleCast.length];
                bramFacing = -1f;
                bramBounce = -2.6f * lean;
                bramSy = 1f + 0.04f * lean;
            } else {
                float lean = (float) Math.sin(pFrac * Math.PI);
                bramX = bramBaseX - Math.round(lean * 18f);
                bramFrame = atlas.battleIdle[0];
                bramUseRig = (atlas.bramRigCombat != null);
                bramBounce = -2.0f * lean;
            }
        } else if (bramImpactHit) {
            float recP = Math.min(1f, (pFrac - 0.40f) / 0.52f);
            float s = (float) Math.sin(Math.max(0f, recP) * Math.PI);
            bramX = bramBaseX + Math.round(s * (eng.playerEnduring ? 8f : 20f));
            bramFacing = -1f;
            bramTilt = (eng.playerEnduring ? -0.07f : -0.17f) * s;
            bramSx = 1f + (eng.playerEnduring ? 0.06f : -0.07f) * s;
            bramSy = 1f - (eng.playerEnduring ? 0.06f : -0.07f) * s;
            if (eng.playerEnduring) {
                bramFrame = atlas.battleGuard[Math.min(2, atlas.battleGuard.length - 1)];
            } else {
                bramFrame = atlas.battleHit[Math.min(atlas.battleHit.length - 1, Math.max(0, (int) (recP * atlas.battleHit.length)))];
            }
        } else if (eng.playerEnduring) {
            int gIdx = (((int) (timeSec * 2.5f)) % 2 == 0) ? 1 : Math.min(3, atlas.battleGuard.length - 1);
            bramFrame = atlas.battleGuard[Math.min(gIdx, atlas.battleGuard.length - 1)];
            bramFacing = -1f;
            float br = (float) Math.sin(timeSec * 2.4f);
            bramSy = 0.96f + br * 0.02f;
            bramSx = 1.03f - br * 0.015f;
        } else {
            bramFrame = atlas.battleIdle[0];
            bramUseRig = (atlas.bramRigCombat != null);
        }

        g2.setColor(new Color(8, 7, 6, 168));
        g2.fillOval(bramX + 44, floorY + 2, 106, 24);
        if (eng.phase == CombatEngine.Phase.PLAYER_ANIM && eng.currentPlayerAnim == Skill.AnimAction.CAST) {
            float ga = (float) Math.sin(pFrac * Math.PI);
            int lx = bramX + 68, ly = floorY - 58;
            Paint oldP = g2.getPaint();
            g2.setPaint(new RadialGradientPaint(
                new Point2D.Float(lx, ly), 86f,
                new float[]{0f, 0.45f, 1f},
                new Color[]{
                    new Color(255, 232, 152, Math.round(ga * 145)),
                    new Color(242, 186, 86, Math.round(ga * 52)),
                    new Color(242, 186, 86, 0)
                }));
            g2.fillRect(lx - 86, ly - 86, 172, 172);
            g2.setPaint(oldP);
        }
        int bDrawX = bramX;
        int bDrawY = (floorY + 14) - (render.ChibiPixelCraft.FOOT_Y + 1) * 2;
        float bramCenterX = bramX + 96f;
        Color bramAura = (eng.phase == CombatEngine.Phase.PLAYER_MENU || eng.phase == CombatEngine.Phase.SPEAK_CHOICE)
            ? new Color(245, 236, 214)
            : (eng.playerEnduring ? new Color(152, 206, 244) : null);
        if (bramUseRig && atlas.bramRigCombat != null) {
            atlas.bramRigCombat.drawArticulated(
                g2, bramCenterX, floorY + 12f + bramBounce * 2f, 2.0f,
                timeSec, 0.2f, 0f, 0f,
                -1f, 0f, false, bramAura);
        } else if (eng.phase != CombatEngine.Phase.DEFEAT) {
            render.ChibiRig60.drawElasticPose(
                g2, bramFrame, bramCenterX, floorY + 12f, 2.0f,
                bramFacing, bramBounce, bramTilt, bramSx, bramSy, render.ChibiPixelCraft.FOOT_Y);
        } else {
            g2.drawImage(bramFrame, bDrawX, bDrawY, 192, 192, null);
        }
        if (bramImpactHit && eng.hitFlashTimer > 0f && !SpringValue.reducedMotion && !eng.playerEnduring) {
            float fa = Math.min(0.68f, eng.hitFlashTimer / 0.12f * 0.68f);
            drawPixelFlash(g2, atlas.battleHitL[0], bDrawX, bDrawY, 192, 192, new Color(255, 218, 204), fa);
        }

        // Optional Manual Guard Brace timing prompt directly above Bram right before impact!
        if (eng.braceWindowActive && !eng.perfectBraceTriggered) {
            String cue = Loc.t("[SPACE] BRACE!", "[SPACE] ตั้งรับ!");
            g2.setFont(Theme.SUBHEADER);
            int cw = g2.getFontMetrics().stringWidth(cue) + 32;
            int bx = bramBaseX + 96 - cw / 2;
            int by = floorY - 178;
            if (SpringValue.reducedMotion) {
                // Reduced Motion [R]: crisp static gold border highlight (zero flashing!) + wider 0.42s window
                g2.setColor(Theme.GOLD);
                g2.drawRect(bramX + 32, bramY + 26, 128, 154);
                g2.drawRect(bramX + 33, bramY + 27, 126, 152);
                Theme.drawMedievalPanel(g2, bx, by, cw, 34, true);
                g2.setColor(Theme.GOLD);
                g2.drawString(cue, bx + 16, by + 23);
            } else {
                // Crisp 1-beat diegetic timing flash around Bram's braced stance
                float flash = 0.55f + 0.45f * (float) Math.sin(timeSec * 28f);
                g2.setColor(new Color(245, 212, 126, Math.round(110 + flash * 120)));
                g2.drawOval(bramX + 36, floorY - 12, 120, 42);
                Theme.drawMedievalPanel(g2, bx, by, cw, 34, true);
                g2.setColor(Theme.BREAK_GOLD);
                g2.drawString(cue, bx + 16, by + 23);
            }
        }

        // Subtle thinking-dots emote above Bram while observing enemy posture in Talk mode
        if (eng.phase == CombatEngine.Phase.SPEAK_CHOICE) {
            atlas.vfx.drawLooping(g2, "talk_think", bramX + 96, floorY - 134, 1.55f, timeSec);
        }

        // REAL Animated Pixel-Art PVFX Skill & Talk-Emote Effects (persistent 60fps spawner + deterministic fallback!)
        int enemyVfxX = enemyAnchorX;
        int enemyVfxY = floorY - 78;
        int bramVfxX  = bramBaseX + 96;
        int bramVfxY  = floorY - 74;

        if (atlas.vfx.hasActive()) {
            atlas.vfx.drawActive(g2);
        } else if (eng.phase == CombatEngine.Phase.PLAYER_ANIM && pFrac >= 0.24f) {
            float vfxP = Math.min(1f, (pFrac - 0.24f) / 0.72f);
            boolean emote = eng.activePlayerVfx != null && eng.activePlayerVfx.startsWith("talk_");
            boolean headEm = emote && !"talk_warm".equals(eng.activePlayerVfx);
            boolean shield = "block_guard".equals(eng.activePlayerVfx);
            boolean ground = "hammer_smash".equals(eng.activePlayerVfx) || "heavy_cleave".equals(eng.activePlayerVfx)
                || "flame_ring".equals(eng.activePlayerVfx) || "frost_nova".equals(eng.activePlayerVfx);
            int tx = shield ? (bramBaseX + 42) : (eng.activePlayerVfxOnSelf ? bramVfxX : enemyVfxX);
            int ty = headEm ? (floorY - 142) : (shield ? (floorY - 54) : (ground ? floorY - 18 : (eng.activePlayerVfxOnSelf ? bramVfxY : enemyVfxY)));
            if (eng.activePlayerVfx != null) {
                boolean flip = !emote && ("slash".equals(eng.activePlayerVfx) || "heavy_cleave".equals(eng.activePlayerVfx)
                    || "hammer_smash".equals(eng.activePlayerVfx) || "spear_thrust".equals(eng.activePlayerVfx)
                    || "fireball".equals(eng.activePlayerVfx) || shield);
                float scale = emote ? ("talk_warm".equals(eng.activePlayerVfx) ? 2.15f : 1.75f)
                    : (("bell_ring".equals(eng.activePlayerVfx) || "flame_ring".equals(eng.activePlayerVfx)
                        || "holy_heal".equals(eng.activePlayerVfx)) ? 2.50f : 2.35f);
                atlas.vfx.drawAtProgress(g2, eng.activePlayerVfx, tx, ty, scale, flip, vfxP);
            }
            if (eng.activePlayerOverlayVfx != null && pFrac >= 0.42f) {
                float ovP = Math.min(1f, (pFrac - 0.42f) / 0.56f);
                atlas.vfx.drawAtProgress(g2, eng.activePlayerOverlayVfx, enemyVfxX, enemyVfxY - 8, 2.45f, false, ovP);
            }
        } else if (eng.phase == CombatEngine.Phase.ENEMY_ANIM && pFrac >= 0.30f && eng.activeEnemyVfx != null) {
            float vfxP = Math.min(1f, (pFrac - 0.30f) / 0.66f);
            boolean ground = "frost_nova".equals(eng.activeEnemyVfx) || "hammer_smash".equals(eng.activeEnemyVfx)
                || "heavy_cleave".equals(eng.activeEnemyVfx);
            boolean shield = "block_guard".equals(eng.activeEnemyVfx);
            int tx = shield ? (enemyAnchorX + 74) : (eng.activeEnemyVfxOnSelf ? enemyVfxX : bramVfxX);
            int ty = ground ? (floorY - 18) : (eng.activeEnemyVfxOnSelf ? enemyVfxY : bramVfxY);
            float scale = "frost_nova".equals(eng.activeEnemyVfx) ? 2.55f : 2.30f;
            atlas.vfx.drawAtProgress(g2, eng.activeEnemyVfx, tx, ty, scale, false, vfxP);
        }

        // Crisp spring-bounce floating damage / status pop — appears ONLY ON IMPACT MOMENT!
        if ((eng.phase == CombatEngine.Phase.PLAYER_ANIM || eng.phase == CombatEngine.Phase.ENEMY_ANIM)
            && eng.impactOccurredThisAnim && eng.lastFloatingText != null && !eng.lastFloatingText.isEmpty()) {
            boolean onSelf = (eng.phase == CombatEngine.Phase.ENEMY_ANIM && !eng.activeEnemyVfxOnSelf)
                || (eng.phase == CombatEngine.Phase.PLAYER_ANIM && eng.activePlayerVfxOnSelf);
            int fx = onSelf ? bramBaseX + 18 : enemyAnchorX - 60;
            float popFrac = Math.min(1f, Math.max(0f, (pFrac - 0.30f) / 0.65f));
            int fy = floorY - 150 - Math.round((float) Math.sin(popFrac * Math.PI * 0.75f) * 38f);
            g2.setFont(eng.lastFloatingWeak ? Theme.PIXEL_XL : Theme.PIXEL_MD);
            g2.setColor(new Color(10, 9, 8, 240));
            g2.drawString(eng.lastFloatingText, fx + 3, fy + 3);
            g2.drawString(eng.lastFloatingText, fx - 1, fy - 1);
            g2.setColor(eng.lastFloatingWeak ? Theme.BREAK_GOLD : (eng.lastFloatingHeal ? Theme.HP_BAR : Theme.IVORY));
            g2.drawString(eng.lastFloatingText, fx, fy);
        }
    }

    private static void drawPixelFlash(Graphics2D g2, BufferedImage frame, int x, int y, int dw, int dh, Color tint, float alpha) {
        if (frame == null || alpha <= 0.01f) return;
        int fw = frame.getWidth(), fh = frame.getHeight();
        BufferedImage mask = new BufferedImage(fw, fh, BufferedImage.TYPE_INT_ARGB);
        int rgb = tint.getRGB() & 0x00FFFFFF;
        for (int py = 0; py < fh; py++) {
            for (int px = 0; px < fw; px++) {
                int a = (frame.getRGB(px, py) >>> 24) & 0xFF;
                if (a > 60) mask.setRGB(px, py, (a << 24) | rgb);
            }
        }
        Composite old = g2.getComposite();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.drawImage(mask, x, y, dw, dh, null);
        g2.setComposite(old);
    }

    private void drawActionOverlay(Graphics2D g2, int w, int h, CombatEngine eng) {
        if (eng.phase == CombatEngine.Phase.VICTORY_KILL || eng.phase == CombatEngine.Phase.VICTORY_MERCY
            || eng.phase == CombatEngine.Phase.DEFEAT || eng.phase == CombatEngine.Phase.FLED) {
            int px = 280, pw = w - 560, py = h - 186;
            Theme.drawMedievalPanel(g2, px, py, pw, 134, true);
            String title = switch (eng.phase) {
                case VICTORY_MERCY -> Loc.t("Guard Lowered — Nobody Bled Today", "ยอมลดอาวุธลงแล้ว — วันนี้ไม่มีใครต้องเลือดตก");
                case VICTORY_KILL  -> Loc.t("Victory", "ชนะการต่อสู้");
                case FLED          -> Loc.t("Slipped Back Out of the Brush", "ถอยหลุดออกจากพงหญ้าได้สำเร็จ");
                default            -> Loc.t("Defeated — Retreat to Lowland Pier", "พ่ายแพ้ — ถอยกลับไปยังท่าเรือเมืองล่าง");
            };
            g2.setFont(Theme.HEADER);
            int tw = g2.getFontMetrics().stringWidth(title);
            g2.setColor(eng.phase == CombatEngine.Phase.VICTORY_MERCY ? Theme.GOLD : Theme.IVORY);
            g2.drawString(title, (w - tw) / 2, py + 52);
            Theme.drawOctoDivider(g2, px + 60, py + 72, pw - 120, Theme.HAIRLINE);
            g2.setFont(Theme.BODY_SM);
            String cont = Loc.t("[Z / ENTER / SPACE] Continue", "[Z / ENTER / SPACE] ไปต่อ");
            int cw = g2.getFontMetrics().stringWidth(cont);
            g2.setColor(Theme.PARCHMENT);
            g2.drawString(cont, (w - cw) / 2, py + 106);
            return;
        }

        if (eng.phase == CombatEngine.Phase.SPEAK_CHOICE) {
            CombatTell tell = eng.enemy.currentTell();
            boolean thai = Loc.isThai();
            int rowStep = thai ? 50 : 48;
            int rowH = thai ? 45 : 42;
            int ph = thai ? 236 : 220;
            int px = 76, pw = w - 152, py = h - ph - 26;
            Theme.drawMedievalPanel(g2, px, py, pw, ph, true);
            g2.setFont(Theme.BODY_SM);
            g2.setColor(Theme.GOLD);
            String obs = tell != null ? tell.observation
                : Loc.t("You watch closely before speaking.", "คุณสังเกตท่าทีอีกฝ่ายเงียบๆ ก่อนเอ่ยปาก");
            g2.drawString(obs, px + 26, py + (thai ? 32 : 28));
            Theme.drawOctoDivider(g2, px + 20, py + (thai ? 46 : 42), pw - 40, Theme.HAIRLINE);

            if (tell != null) {
                for (int i = 0; i < tell.options.length; i++) {
                    String badge = eng.hasClueInsight(i) ? Loc.t("CLUE INSIGHT", "เบาะแสตรงจุด") : "";
                    Theme.drawListRow(g2, px + 26, py + (thai ? 56 : 52) + i * rowStep, pw - 52, rowH,
                        tell.options[i].spokenLine, badge, "hand", i == speakCursor, false, false);
                }
            }
            g2.setFont(Theme.BODY_SM);
            g2.setColor(Theme.TAUPE);
            g2.drawString(Loc.t("[W/S] Choose Words   [Z / ENTER] Speak   [X / ESC] Back",
                                "[W/S] เลือกคำพูด   [Z / ENTER] พูดออกไป   [X / ESC] กลับ"), px + 26, py + ph - 12);
            return;
        }

        if (eng.phase != CombatEngine.Phase.PLAYER_MENU) {
            g2.setFont(Theme.BODY_SM);
            int bw = Math.min(920, g2.getFontMetrics().stringWidth(eng.battleLog) + 56);
            int bx = (w - bw) / 2, by = h - 68;
            Theme.drawMedievalPanel(g2, bx, by, bw, 36, false);
            g2.setColor(Theme.IVORY);
            g2.drawString(eng.battleLog, bx + 28, by + 23);
            return;
        }

        // Floating Medieval Action Menu beside Bram
        int mx = 884, my = 376 + Math.round(menuPop.get()), mw = 286;
        boolean forceUi = eng.player.isForceRoute();
        String tooltip = "";

        if (subMenu == SubMenu.ROOT) {
            boolean spareReady = eng.enemy.canLayArms();
            String mercyLbl = eng.enemy.humanBoss
                ? Loc.t("Offer Mercy", "วางอาวุธเถอะ")
                : Loc.t("Offer Mercy", "ปล่อยมันไป");
            String[][] items = {
                {Loc.t("Attack", "ตั้งคมดาบ"), "slash",
                    Loc.t("Blade Stance: Fast strike (lowers Calm). Watch out if enemy has Counter Ready!",
                          "ตั้งคมดาบ: ฟันตรงๆ รวดเร็ว (ลดใจนิ่ง) ระวังถ้าศัตรูขึ้น 'พร้อมสวนกลับ!'")},
                {spareReady ? mercyLbl : Loc.t("Talk", "เปิดใจรับฟัง"), "hand",
                    spareReady ? Loc.t("Guard lowered — end this peacefully without blood!",
                                       "ลดอาวุธลงแล้ว — จบศึกนี้แบบไม่นองเลือดได้เลย")
                               : Loc.t("Open Hands: Read posture & speak honestly to lower their guard.",
                                       "มือเปล่า — เปิดใจรับฟังและเลือกคำพูดตรงใจเพื่อทลายกำแพงอีกฝ่าย")},
                {Loc.t("Skills", "ทักษะ"), "chime",
                    Loc.t("Use special skills! Hit WEAK icons to deal big damage & crack enemy Guard.",
                          "ใช้ทักษะพิเศษ ซัดตรงไอคอนจุดอ่อนให้การ์ดแตก")},
                {Loc.t("Guard / Item", "มือเปล่า / ยา"), "shield",
                    eng.canFlee
                        ? Loc.t("Open Hands Guard (-65% dmg, Timed Brace -80%), Tonic, or Flee.",
                                "ตั้งรับมือเปล่า (-65% ดาเมจ, ตั้งรับจังหวะเป๊ะ -80%), ดื่มยา หรือถอย")
                        : Loc.t("Open Hands Guard (-65% dmg, Timed Brace -80%) or drink Fever-Bark Tonic.",
                                "ตั้งรับมือเปล่า (-65% ดาเมจ, ตั้งรับจังหวะเป๊ะ -80%) หรือดื่มยาต้มลดไข้")}
            };
            Theme.drawMedievalPanel(g2, mx, my, mw, 172, true);
            Color[] stanceBars = {
                new Color(194, 74, 74),                                       // Attack (Blade Stance)
                spareReady ? new Color(142, 200, 238) : Theme.GOLD,           // Talk / Offer Mercy (Open Hands)
                new Color(204, 142, 72),                                      // Skills
                new Color(110, 158, 200)                                      // Guard / Item
            };
            for (int i = 0; i < items.length; i++) {
                boolean sel = (rootCursor == i);
                String right = (i == 1 && spareReady) ? Loc.t("MERCY", "เมตตา")
                    : (i == 3 ? (Loc.t("Tonic x", "ยา x") + eng.player.salves) : "");
                int ry = my + 6 + i * 40;
                Theme.drawListRow(g2, mx + 4, ry, mw - 8, 38,
                    items[i][0], right, items[i][1], sel, false, forceUi && i == 0);
                g2.setColor(sel ? stanceBars[i] : new Color(stanceBars[i].getRed(), stanceBars[i].getGreen(), stanceBars[i].getBlue(), 130));
                g2.fillRect(mx + 5, ry + 4, 3, 30);
                if (sel) tooltip = items[i][2];
            }
        } else if (subMenu == SubMenu.GUARD_HEAL) {
            int count = eng.canFlee ? 3 : 2;
            String[][] items = {
                {Loc.t("Guard", "ตั้งการ์ด"), "shield",
                    Loc.t("Cut next blow by 65%, recover +12 HP & +12 SP (best before Heavy Blows!).",
                          "ลดดาเมจเทิร์นหน้า 65% พร้อมฟื้น +12 HP และ +12 SP (กดดักก่อนโดนท่าหนักดีที่สุด!)")},
                {Loc.t("Fever-Bark", "ยาต้มเปลือกหลิว"), "salve",
                    Loc.t("Heal +52 HP and +14 SP (" + eng.player.salves + " tonics left).",
                          "ฟื้น +52 HP และ +14 SP (เหลือ " + eng.player.salves + " ขวด)")},
                {Loc.t("Flee", "หนี"), "spd",
                    Loc.t("Slip cleanly back out of the tall grass.", "ถอยหลุดออกจากพงหญ้าสูงอย่างปลอดภัย")}
            };
            Theme.drawMedievalPanel(g2, mx, my, mw, count * 40 + 14, true);
            for (int i = 0; i < count; i++) {
                boolean sel = (subCursor == i);
                boolean dis = (i == 1 && eng.player.salves <= 0);
                String rTag = (i == 0) ? "+12 SP" : (i == 1 ? ("x" + eng.player.salves) : Loc.t("Escape", "ถอย"));
                Theme.drawListRow(g2, mx + 4, my + 6 + i * 40, mw - 8, 38,
                    items[i][0], rTag, items[i][1], sel, dis, false);
                if (sel) tooltip = items[i][2];
            }
        } else if (subMenu == SubMenu.SKILLS) {
            List<Skill> skills = eng.getPlayerSkills();
            int vis = Math.min(4, skills.size());
            int start = Math.max(0, Math.min(subCursor - vis + 1, Math.max(0, skills.size() - vis)));
            int smw = 368, smx = 858;
            Theme.drawMedievalPanel(g2, smx, my, smw, vis * 40 + 14, true);
            for (int r = 0; r < vis; r++) {
                int idx = start + r;
                Skill s = skills.get(idx);
                boolean noSp = eng.player.stats.sp < s.spCost;
                boolean hitsKnownWeak = eng.enemy.weaknesses.contains(s.type)
                    && (eng.enemy.revealedWeaknesses.contains(s.type) || eng.difficulty == Difficulty.EASY);
                String tag = (hitsKnownWeak ? Loc.t("WEAK! ", "แพ้ทาง! ") : "") + s.spCost + " SP";
                Theme.drawListRow(g2, smx + 4, my + 6 + r * 40, smw - 8, 38,
                    Loc.skillName(s.id, s.name), tag, Theme.iconForType(s.type), subCursor == idx, noSp, false);
                if (subCursor == idx) tooltip = Loc.skillDesc(s.id, s.desc);
            }
        }

        // Single crisp bottom tooltip line ("why & what")
        int ty = h - 54;
        g2.setColor(new Color(14, 13, 12, 232));
        g2.fillRect(88, ty, w - 176, 36);
        Theme.drawOctoDivider(g2, 80, ty, w - 160, Theme.GOLD_DIM);
        g2.setFont(Theme.BODY_SM);
        g2.setColor(Theme.IVORY);
        g2.drawString(tooltip, 108, ty + 23);

        g2.setColor(Theme.TAUPE);
        String keys = subMenu == SubMenu.ROOT
            ? Loc.t("[W/S] Pick   [Z / ENTER] Act", "[W/S] เลือก   [Z / ENTER] ตกลง")
            : Loc.t("[W/S] Pick   [Z / ENTER] Act   [X] Back", "[W/S] เลือก   [Z / ENTER] ตกลง   [X] กลับ");
        int kw = g2.getFontMetrics().stringWidth(keys);
        g2.drawString(keys, w - 104 - kw, ty + 23);
    }
}
