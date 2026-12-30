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

        drawPortraitTimeline(g2, eng, atlas);
        drawTopRightVitals(g2, w, eng);
        drawBattleActors(g2, w, h, eng, atlas, timeSec);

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

        BufferedImage bramIcon = atlas.playerIdleDown[0];
        SpriteAtlas.AnimSet eset = atlas.actors.getOrDefault(eng.enemy.spriteKey, atlas.actors.get("knight"));
        BufferedImage enemyIcon = eset.idleRight[0];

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
            int sz = sprite.getWidth() <= 32 ? r * 2 : Math.round(r * 2.5f);
            g2.drawImage(sprite, cx - sz / 2, cy - sz / 2 + 2, sz, sz, null);
        }
        g2.setClip(oldClip);

        g2.setColor(active ? Theme.IVORY : border);
        g2.drawPolygon(dia);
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

        // --- ENEMY (LEFT SIDE) ---
        EnemyUnit e = eng.enemy;
        SpriteAtlas.AnimSet eset = atlas.actors.getOrDefault(e.spriteKey, atlas.actors.get("knight"));
        int enemyBaseX = 240;
        int enemyX = enemyBaseX;

        if (eng.phase == CombatEngine.Phase.SPEAK_CHOICE && e.currentTell() != null) {
            switch (e.currentTell().cue) {
                case SHAKING_GRIP -> enemyX += (int) (Math.sin(timeSec * 42) * 3);
                case GUARD_FLINCH -> enemyX += (int) (Math.sin(timeSec * 12) * 5);
                case EYES_AVERTED -> enemyX -= 8;
                default -> {}
            }
        }

        BufferedImage enemyFrame;
        if (e.hp <= 0) {
            int f = Math.min(eset.deathRight.length - 1, (int) (pFrac * eset.deathRight.length));
            enemyFrame = eset.deathRight[f];
        } else if (eng.phase == CombatEngine.Phase.ENEMY_ANIM) {
            boolean selfCast = eng.activeEnemyVfxOnSelf;
            if (selfCast) {
                int idx = Math.min(eset.attackRight.length - 1, (int) (pFrac * eset.attackRight.length));
                enemyFrame = eset.bodyA ? eset.attackRight[idx] : eset.idleRight[idx % eset.idleRight.length];
            } else {
                float lunge = (pFrac < 0.28f) ? (pFrac / 0.28f) : (pFrac < 0.78f ? 1f : (1f - (pFrac - 0.78f) / 0.22f));
                enemyX = enemyBaseX + Math.round(lunge * 330);
                if (eset.bodyA && pFrac >= 0.26f && pFrac < 0.80f) {
                    float aFrac = (pFrac - 0.26f) / 0.54f;
                    int idx = Math.min(eset.attackRight.length - 1, (int) (aFrac * eset.attackRight.length));
                    enemyFrame = eset.attackRight[idx];
                } else {
                    int idx = ((int) (pFrac * eset.runRight.length * 2)) % eset.runRight.length;
                    enemyFrame = eset.runRight[idx];
                }
            }
        } else if (eng.phase == CombatEngine.Phase.PLAYER_ANIM && pFrac > 0.42f && !eng.lastFloatingHeal && !eng.activePlayerVfxOnSelf) {
            enemyX = enemyBaseX - 16;
            int idx = Math.min(eset.hitRight.length - 1, (int) (((pFrac - 0.42f) / 0.58f) * eset.hitRight.length));
            enemyFrame = eset.hitRight[idx];
        } else {
            int idx = ((int) (timeSec * 5.2f)) % eset.idleRight.length;
            enemyFrame = eset.idleRight[idx];
        }

        boolean isBodyAEnemy = eset.bodyA;
        boolean paddedMobFrame = !isBodyAEnemy && enemyFrame.getWidth() > 48;
        int eW = isBodyAEnemy ? 192 : (paddedMobFrame ? 304 : 156);
        int eH = isBodyAEnemy ? 192 : (paddedMobFrame ? Math.round(304f * enemyFrame.getHeight() / enemyFrame.getWidth()) : 156);
        int eDrawX = paddedMobFrame ? (enemyX - 74) : enemyX;
        int eDrawY = isBodyAEnemy ? (floorY - 126) : (paddedMobFrame ? (floorY - eH + 46) : (floorY - eH + 22));
        g2.setColor(new Color(8, 7, 6, 165));
        g2.fillOval(enemyX + (isBodyAEnemy ? 42 : 20), floorY + 2, isBodyAEnemy ? 106 : 118, 24);
        g2.drawImage(enemyFrame, eDrawX, eDrawY, eW, eH, null);

        // Non-Blocking Enemy Talk-Back Speech Bubble (pulses softly when they reply — auto-wraps cleanly!)
        if (eng.enemyBark != null && !eng.enemyBark.isEmpty() && eng.phase != CombatEngine.Phase.SPEAK_CHOICE) {
            g2.setFont(Theme.BODY_SM);
            FontMetrics bfm = g2.getFontMetrics();
            List<String> bLines = Theme.wrapLines(eng.enemyBark, bfm, 540);
            int maxW = 0;
            for (String bl : bLines) maxW = Math.max(maxW, bfm.stringWidth(bl));
            int bw = Math.min(588, maxW + 44);
            int bh = 18 + bLines.size() * 21;
            int bx = Math.max(36, Math.min(w - bw - 36, enemyBaseX + eW / 2 - bw / 2));
            int by = 180 - Math.max(0, (bLines.size() - 1) * 14);
            boolean fresh = eng.barkPulseTimer > 0f;
            Theme.drawMedievalPanel(g2, bx, by, bw, bh, fresh);
            // Tiny downward pointer diamond showing who spoke
            Theme.drawDiamond(g2, Math.max(bx + 28, Math.min(bx + bw - 28, enemyBaseX + eW / 2)), by + bh + 2, 4, fresh ? Theme.GOLD : Theme.GOLD_DIM);
            g2.setColor(fresh ? Theme.IVORY : Theme.PARCHMENT);
            for (int i = 0; i < bLines.size(); i++) {
                g2.drawString(bLines.get(i), bx + 22, by + 24 + i * 21);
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
        String statusTag = e.crackedTurns > 0
            ? Loc.t("  CRACKED (" + e.crackedTurns + "t)", "  การ์ดแตก (" + e.crackedTurns + " เทิร์น)")
            : (e.counterStance ? Loc.t("  COUNTER READY", "  พร้อมสวนกลับ!")
            : (e.ironGuard ? Loc.t("  IRON GUARD", "  การ์ดเหล็ก")
            : (e.baitOpening ? Loc.t("  RIBS OPEN!", "  เปิดช่อง!") : ("  Lv." + e.level))));
        g2.drawString(statusTag, vx + nameW, vy);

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

        // --- BRAM (RIGHT-CENTER, grounded boots) ---
        int bramBaseX = 684;
        int bramX = bramBaseX;
        int bramY = floorY - 126;

        BufferedImage bramFrame;
        if (eng.phase == CombatEngine.Phase.DEFEAT) {
            int f = Math.min(atlas.battleDeathL.length - 1, (int) (timeSec * 6));
            bramFrame = atlas.battleDeathL[f];
        } else if (eng.phase == CombatEngine.Phase.PLAYER_ANIM) {
            boolean isMelee = eng.currentPlayerAnim == Skill.AnimAction.SLICE
                || eng.currentPlayerAnim == Skill.AnimAction.PIERCE
                || eng.currentPlayerAnim == Skill.AnimAction.CRUSH;
            if (isMelee) {
                float lunge = (pFrac < 0.25f) ? (pFrac / 0.25f) : (pFrac < 0.80f ? 1f : (1f - (pFrac - 0.80f) / 0.20f));
                bramX = bramBaseX - Math.round(lunge * 330);
            }
            BufferedImage[] sheet = switch (eng.currentPlayerAnim) {
                case SLICE -> (pFrac < 0.22f) ? atlas.battleRunL : atlas.battleSliceL;
                case PIERCE -> (pFrac < 0.22f) ? atlas.battleRunL : atlas.battlePierceL;
                case CRUSH -> (pFrac < 0.22f) ? atlas.battleRunL : atlas.battleCrushL;
                case ENDURE -> atlas.battleHitL;
                case CAST -> atlas.battleCastL;
                // Calm open-handed standing pose for Talk / Offer Mercy / Tonic (ZERO drawn weapon!)
                case OPEN_HANDS -> atlas.battleIdleL;
            };
            if (eng.currentPlayerAnim == Skill.AnimAction.OPEN_HANDS) {
                bramX = bramBaseX - Math.round((float) Math.sin(pFrac * Math.PI) * 18f);
            }
            int idx = Math.min(sheet.length - 1, (int) (pFrac * sheet.length));
            bramFrame = sheet[idx];
        } else if (eng.phase == CombatEngine.Phase.ENEMY_ANIM && pFrac > 0.42f && pFrac < 0.82f) {
            bramX = bramBaseX + 18;
            int idx = Math.min(atlas.battleHitL.length - 1, (int) (((pFrac - 0.42f) / 0.40f) * atlas.battleHitL.length));
            bramFrame = atlas.battleHitL[idx];
        } else {
            bramFrame = atlas.battleIdleL[((int) (timeSec * 5.2f)) % atlas.battleIdleL.length];
        }

        g2.setColor(new Color(8, 7, 6, 165));
        g2.fillOval(bramX + 44, floorY + 2, 106, 24);
        g2.drawImage(bramFrame, bramX, bramY, 192, 192, null);

        // Subtle thinking-dots emote above Bram while observing enemy posture in Talk mode
        if (eng.phase == CombatEngine.Phase.SPEAK_CHOICE) {
            atlas.vfx.drawLooping(g2, "talk_think", bramX + 96, floorY - 134, 1.55f, timeSec);
        }

        // REAL Animated Pixel-Art PVFX Skill & Talk-Emote Effects (persistent 60fps spawner + deterministic fallback!)
        int enemyCenterX = enemyX + eW / 2;
        int enemyCenterY = floorY - 78;
        int bramCenterX  = bramX + 96;
        int bramCenterY  = floorY - 74;

        if (atlas.vfx.hasActive()) {
            atlas.vfx.drawActive(g2);
        } else if (eng.phase == CombatEngine.Phase.PLAYER_ANIM && pFrac >= 0.16f) {
            float vfxP = Math.min(1f, (pFrac - 0.16f) / 0.80f);
            boolean emote = eng.activePlayerVfx != null && eng.activePlayerVfx.startsWith("talk_");
            boolean headEm = emote && !"talk_warm".equals(eng.activePlayerVfx);
            int tx = eng.activePlayerVfxOnSelf ? bramCenterX : enemyCenterX;
            int ty = headEm ? (floorY - 142) : (eng.activePlayerVfxOnSelf ? bramCenterY
                : ("hammer_smash".equals(eng.activePlayerVfx) ? floorY - 22 : enemyCenterY));
            if (eng.activePlayerVfx != null) {
                boolean flip = !emote && !eng.activePlayerVfxOnSelf && ("slash".equals(eng.activePlayerVfx)
                    || "spear_thrust".equals(eng.activePlayerVfx) || "fireball".equals(eng.activePlayerVfx));
                float scale = emote ? ("talk_warm".equals(eng.activePlayerVfx) ? 2.15f : 1.75f)
                    : (("bell_ring".equals(eng.activePlayerVfx) || "flame_ring".equals(eng.activePlayerVfx)
                        || "holy_heal".equals(eng.activePlayerVfx)) ? 2.55f : 2.40f);
                atlas.vfx.drawAtProgress(g2, eng.activePlayerVfx, tx, ty, scale, flip, vfxP);
            }
            if (eng.activePlayerOverlayVfx != null && pFrac >= 0.24f) {
                float ovP = Math.min(1f, (pFrac - 0.24f) / 0.72f);
                atlas.vfx.drawAtProgress(g2, eng.activePlayerOverlayVfx, enemyCenterX, enemyCenterY - 8, 2.55f, false, ovP);
            }
        } else if (eng.phase == CombatEngine.Phase.ENEMY_ANIM && pFrac >= 0.28f && eng.activeEnemyVfx != null) {
            float vfxP = Math.min(1f, (pFrac - 0.28f) / 0.68f);
            int tx = eng.activeEnemyVfxOnSelf ? enemyCenterX : bramCenterX;
            int ty = eng.activeEnemyVfxOnSelf ? enemyCenterY : ("frost_nova".equals(eng.activeEnemyVfx) ? floorY - 26 : bramCenterY);
            float scale = "frost_nova".equals(eng.activeEnemyVfx) ? 2.60f : 2.30f;
            atlas.vfx.drawAtProgress(g2, eng.activeEnemyVfx, tx, ty, scale, false, vfxP);
        }

        if ((eng.phase == CombatEngine.Phase.PLAYER_ANIM || eng.phase == CombatEngine.Phase.ENEMY_ANIM)
            && eng.lastFloatingText != null && !eng.lastFloatingText.isEmpty()) {
            boolean onSelf = (eng.phase == CombatEngine.Phase.ENEMY_ANIM && !eng.activeEnemyVfxOnSelf)
                || (eng.phase == CombatEngine.Phase.PLAYER_ANIM && eng.activePlayerVfxOnSelf);
            int fx = onSelf ? bramX + 18 : enemyX + 16;
            int fy = floorY - 156 - Math.round(pFrac * 32);
            g2.setFont(eng.lastFloatingWeak ? Theme.PIXEL_XL : Theme.PIXEL_MD);
            g2.setColor(new Color(10, 9, 8, 240));
            g2.drawString(eng.lastFloatingText, fx + 3, fy + 3);
            g2.drawString(eng.lastFloatingText, fx - 1, fy - 1);
            g2.setColor(eng.lastFloatingWeak ? Theme.BREAK_GOLD : (eng.lastFloatingHeal ? Theme.HP_BAR : Theme.IVORY));
            g2.drawString(eng.lastFloatingText, fx, fy);
        }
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
            int px = 76, pw = w - 152, py = h - 246;
            Theme.drawMedievalPanel(g2, px, py, pw, 218, true);
            g2.setFont(Theme.BODY_SM);
            g2.setColor(Theme.GOLD);
            String obs = tell != null ? tell.observation
                : Loc.t("You watch closely before speaking.", "คุณสังเกตท่าทีอีกฝ่ายเงียบๆ ก่อนเอ่ยปาก");
            g2.drawString(obs, px + 26, py + 28);
            Theme.drawOctoDivider(g2, px + 20, py + 42, pw - 40, Theme.HAIRLINE);

            if (tell != null) {
                for (int i = 0; i < tell.options.length; i++) {
                    Theme.drawListRow(g2, px + 26, py + 52 + i * 48, pw - 52, 42,
                        tell.options[i].spokenLine, "", "hand", i == speakCursor, false, false);
                }
            }
            g2.setFont(Theme.BODY_SM);
            g2.setColor(Theme.TAUPE);
            g2.drawString(Loc.t("[W/S] Choose Words   [Z / ENTER] Speak   [X / ESC] Back",
                                "[W/S] เลือกคำพูด   [Z / ENTER] พูดออกไป   [X / ESC] กลับ"), px + 26, py + 206);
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
            String[][] items = {
                {Loc.t("Attack", "โจมตี"), "slash",
                    Loc.t("Fast weapon strike (lowers Calm). Watch out if enemy has Counter Ready!",
                          "ฟันตรงๆ รวดเร็ว (ลดใจนิ่ง) ระวังถ้าศัตรูขึ้นสถานะ 'พร้อมสวนกลับ!'")},
                {spareReady ? Loc.t("Offer Mercy", "ไว้ชีวิต") : Loc.t("Talk", "พูดคุย"), "hand",
                    spareReady ? Loc.t("Their guard fell — end this peacefully without blood!",
                                       "เขายอมลดอาวุธลงแล้ว — จบศึกนี้แบบไม่นองเลือดได้เลย!")
                               : Loc.t("Read their posture and speak honestly to lower their guard.",
                                       "สังเกตท่าทีแล้วเลือกคำพูดที่ตรงใจ เพื่อทลายกำแพงในใจเขา")},
                {Loc.t("Skills", "ทักษะ"), "chime",
                    Loc.t("Use special skills! Hit WEAK icons to deal big damage & crack enemy Guard.",
                          "ใช้ทักษะพิเศษ! ซัดให้ตรงไอคอนจุดอ่อนเพื่อสร้างดาเมจหนักและทำให้การ์ดแตก")},
                {Loc.t("Guard / Item", "ตั้งการ์ด / ยา"), "shield",
                    eng.canFlee
                        ? Loc.t("Block heavy blows (+12 SP), drink Tonic, or Flee wild fight.",
                                "ตั้งการ์ดรับท่าหนัก (+12 SP), ดื่มยาต้มลดไข้ หรือหนีจากการปะทะในพงหญ้า")
                        : Loc.t("Block heavy blows (+12 SP) or drink Hana's Fever-Bark Tonic.",
                                "ตั้งการ์ดรับท่าหนัก (+12 SP) หรือดื่มยาต้มเปลือกหลิวของฮานะ")}
            };
            Theme.drawMedievalPanel(g2, mx, my, mw, 172, true);
            for (int i = 0; i < items.length; i++) {
                boolean sel = (rootCursor == i);
                String right = (i == 1 && spareReady) ? Loc.t("MERCY", "เมตตา")
                    : (i == 3 ? (Loc.t("Tonic x", "ยา x") + eng.player.salves) : "");
                Theme.drawListRow(g2, mx + 4, my + 6 + i * 40, mw - 8, 38,
                    items[i][0], right, items[i][1], sel, false, forceUi && i == 0);
                if (sel) tooltip = items[i][2];
            }
        } else if (subMenu == SubMenu.GUARD_HEAL) {
            int count = eng.canFlee ? 3 : 2;
            String[][] items = {
                {Loc.t("Guard", "ตั้งการ์ด"), "shield",
                    Loc.t("Cut next blow by 60% & recover +12 SP (best before Heavy Blows!).",
                          "ลดดาเมจเทิร์นหน้า 60% พร้อมฟื้น +12 SP (กดดักก่อนโดนท่าหนักดีที่สุด!)")},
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
