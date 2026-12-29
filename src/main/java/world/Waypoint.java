package world;

public final class Waypoint {
    public final int col;
    public final int row;
    public final String label;
    public final MapId targetMap; // null => opens World Map
    public final int targetCol;
    public final int targetRow;
    public final boolean requiresUnlock;

    public Waypoint(int col, int row, String label, MapId targetMap, int targetCol, int targetRow, boolean requiresUnlock) {
        this.col = col;
        this.row = row;
        this.label = label;
        this.targetMap = targetMap;
        this.targetCol = targetCol;
        this.targetRow = targetRow;
        this.requiresUnlock = requiresUnlock;
    }
}
