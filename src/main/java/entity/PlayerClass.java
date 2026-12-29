package entity;

public enum PlayerClass {
    LOCKWRIGHT(
        "01",
        "FERRYMAN",
        "Heavy ropework & timber discipline. High endurance, blunt guard breaks, steady nerve.",
        118, 34, 15, 13, 9, 12,
        "PASS WARDEN",
        "OPEN HAND",
        "IRON SIEGEBREAKER"
    ),
    DRIFTBLADE(
        "02",
        "EX-TACTICIAN",
        "Old Kalt muscle memory. Fast slash & pierce reads; sharp risk of slipping cold.",
        98, 32, 19, 9, 16, 10,
        "KALT VETERAN",
        "SHEATHED BLADE",
        "THE LEDGER"
    ),
    LANTERN_KEEPER(
        "03",
        "HEALER'S HAND",
        "Trained beside Hana's clinic. Warm ember flare, calming cadence, keen physical reads.",
        102, 46, 13, 10, 12, 18,
        "PASS APOTHECARY",
        "WINTER MENDER",
        "FROST CINDER"
    );

    public final String index;
    public final String displayName;
    public final String summary;
    public final int baseHp, baseSp, baseAtk, baseDef, baseSpd, baseEmp;
    public final String tier2Name;
    public final String tier3MercyName;
    public final String tier3ForceName;

    PlayerClass(String index, String displayName, String summary,
                int baseHp, int baseSp, int baseAtk, int baseDef, int baseSpd, int baseEmp,
                String tier2Name, String tier3MercyName, String tier3ForceName) {
        this.index = index;
        this.displayName = displayName;
        this.summary = summary;
        this.baseHp = baseHp;
        this.baseSp = baseSp;
        this.baseAtk = baseAtk;
        this.baseDef = baseDef;
        this.baseSpd = baseSpd;
        this.baseEmp = baseEmp;
        this.tier2Name = tier2Name;
        this.tier3MercyName = tier3MercyName;
        this.tier3ForceName = tier3ForceName;
    }

    public String titleForTier(int tier, boolean forceRoute) {
        if (tier <= 1) return displayName;
        if (tier == 2) return tier2Name;
        return forceRoute ? tier3ForceName : tier3MercyName;
    }
}
