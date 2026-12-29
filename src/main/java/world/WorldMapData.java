package world;

import java.util.List;

public final class WorldMapData {
    public static final List<MapId> ORDERED_NODES = List.of(
        MapId.LOWLAND_PIER,
        MapId.GORGE_BRIDGE,
        MapId.VEYR_GRANARY,
        MapId.VEYR_BARRACKS,
        MapId.VEYR_KEEP,
        MapId.SLUICE_BRIDGE
    );

    public static final int[][] ROUTES = {
        {0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 5}, {1, 4}
    };
}
