package entity;

public final class Stats {
    public int level = 1;
    public int xp = 0;
    public int nextLevelXp = 40;
    public int maxHp;
    public int hp;
    public int maxSp;
    public int sp;
    public int atk;
    public int def;
    public int spd;
    public int emp;

    public Stats(int maxHp, int maxSp, int atk, int def, int spd, int emp) {
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.maxSp = maxSp;
        this.sp = maxSp;
        this.atk = atk;
        this.def = def;
        this.spd = spd;
        this.emp = emp;
    }

    public boolean addXp(int amount) {
        xp += Math.max(0, amount);
        boolean leveled = false;
        while (xp >= nextLevelXp) {
            xp -= nextLevelXp;
            level++;
            nextLevelXp = 35 + level * 25;
            maxHp += 14;
            maxSp += 5;
            atk += 3;
            def += 2;
            spd += 2;
            emp += 2;
            hp = maxHp;
            sp = maxSp;
            leveled = true;
        }
        return leveled;
    }

    public void fullRestore() {
        hp = maxHp;
        sp = maxSp;
    }
}
