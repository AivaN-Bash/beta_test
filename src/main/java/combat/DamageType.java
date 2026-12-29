package combat;

public enum DamageType {
    SLASH("SLH", "Slash"),
    PIERCE("PRC", "Pierce"),
    BLUNT("BLN", "Blunt"),
    EMBER("EMB", "Ember"),
    CHIME("CHM", "Chime");

    public final String code;
    public final String label;

    DamageType(String code, String label) {
        this.code = code;
        this.label = label;
    }
}
