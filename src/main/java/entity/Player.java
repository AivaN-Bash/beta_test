package entity;

import util.UtilityTool;

public final class Player extends Entity {
    public String name = "Bram";
    public PlayerClass playerClass = PlayerClass.LOCKWRIGHT;
    public int classTier = 1; // 1 -> 2 -> 3
    public Stats stats;

    public int calm = 78; // 0..100; Blade Stance shrinks Calm, Open Hands raises Calm
    public int forceCount = 0;
    public int killCount = 0;
    public int honestyScore = 0;
    public int salves = 3; // Hana's fever-bark tonics & salves

    public Player() {
        this.speed = 4;
        applyClass(PlayerClass.LOCKWRIGHT);
    }

    public void applyClass(PlayerClass cls) {
        this.playerClass = cls;
        this.classTier = 1;
        this.stats = new Stats(cls.baseHp, cls.baseSp, cls.baseAtk, cls.baseDef, cls.baseSpd, cls.baseEmp);
        this.calm = (cls == PlayerClass.DRIFTBLADE) ? 68 : (cls == PlayerClass.LANTERN_KEEPER ? 84 : 78);
        this.forceCount = 0;
        this.killCount = 0;
        this.honestyScore = 0;
        this.salves = 3;
    }

    public boolean isForceRoute() {
        return forceCount >= 4 || killCount >= 1 || calm < 45;
    }

    /**
     * Story Bible Sec. 6 — Visual Storytelling Over Text:
     * Smooth 0.0 (warm, human) -> 1.0 (cold, ruthless) ratio that strips warmth out of lighting
     * and UI whenever Bram leans back into his old Kalt violence.
     */
    public float coldness() {
        float fromKills = killCount * 0.38f;
        float fromForce = Math.max(0, forceCount - 1) * 0.07f;
        float fromCalm = Math.max(0, 72 - calm) / 90f;
        return Math.max(0f, Math.min(1f, fromKills + fromForce * 0.55f + fromCalm * 0.45f));
    }

    public String currentClassTitle() {
        return playerClass.titleForTier(classTier, isForceRoute());
    }

    public void adjustCalm(int delta) {
        calm = UtilityTool.clamp(calm + delta, 0, 100);
    }

    public boolean promoteIfEligible(int targetTier) {
        if (targetTier <= classTier || targetTier > 3) return false;
        classTier = targetTier;
        stats.maxHp += 18;
        stats.maxSp += 8;
        stats.atk += 4;
        stats.def += 3;
        stats.spd += 2;
        stats.emp += 4;
        stats.fullRestore();
        return true;
    }
}
