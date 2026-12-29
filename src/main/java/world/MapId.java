package world;

public enum MapId {
    LOWLAND_PIER("01", "LOWLAND PIER", "Ferry Rope, Driftwood Tavern & Hana's Clinic", "pastoral", 0.34f, 0.72f, false, false),
    GORGE_BRIDGE("02", "FROZEN GORGE BRIDGE", "Rule One — Narrow Stone Above Ice", "mist", 0.28f, 0.52f, true, false),
    VEYR_GRANARY("03", "VEYR GRANARY YARD", "Rule Two — Rationed Grain & Snow", "mist", 0.36f, 0.36f, true, false),
    VEYR_BARRACKS("04", "VEYR OLD BARRACKS", "Rule Three — Kalt's Ghosts in the Cold", "cave", 0.48f, 0.26f, true, false),
    VEYR_KEEP("05", "VEYR KEEP", "Cold Infirmary & Stone War Room", "kalt", 0.56f, 0.42f, true, true),
    SLUICE_BRIDGE("06", "THE SLUICE BRIDGE", "Frost-Weir Catwalk & Upper Winches", "waltz", 0.68f, 0.24f, true, false),
    // Enterable Village Interiors (connected via real building doorways in Lowland Pier!)
    RIVERSIDE_TAVERN("01B", "THE DRIFTWOOD TAVERN", "Warm Hearth, Timber Taproom & River Rumors", "pastoral", 0.34f, 0.72f, false, true),
    HANA_CLINIC("01C", "HANA'S CLINIC", "Dried Fever-Bark, Open Satchel & Quiet Cot", "pastoral", 0.34f, 0.72f, false, true),
    BRAM_HOME("01H", "BRAM'S COTTAGE", "Unfinished Board Game & Empty Sword Hook", "pastoral", 0.34f, 0.72f, false, true);

    public final String index;
    public final String title;
    public final String subtitle;
    public final String bgmTrack;
    public final float mapX;
    public final float mapY;
    public final boolean alpine;
    public final boolean interiorRoom;

    MapId(String index, String title, String subtitle, String bgmTrack, float mapX, float mapY, boolean alpine, boolean interiorRoom) {
        this.index = index;
        this.title = title;
        this.subtitle = subtitle;
        this.bgmTrack = bgmTrack;
        this.mapX = mapX;
        this.mapY = mapY;
        this.alpine = alpine;
        this.interiorRoom = interiorRoom;
    }
}
