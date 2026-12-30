package story;

import java.util.*;
import world.MapId;

public final class StoryState {
    public enum BossOutcome { UNRESOLVED, SPARED, KILLED }

    public int act = 1;
    public final Set<MapId> unlockedMaps = EnumSet.of(MapId.LOWLAND_PIER, MapId.GORGE_BRIDGE);
    public final Map<String, BossOutcome> bossOutcomes = new LinkedHashMap<>();
    public final Map<String, String> journalClues = new LinkedHashMap<>();
    public final Set<String> spokenMemories = new HashSet<>(); // Butterfly-effect cross-story memories
    public final Set<String> seenCutscenes = new HashSet<>();
    public final Set<String> defeatedRoaming = new HashSet<>();
    public final Set<String> resolvedEncounters = defeatedRoaming; // Alias for Ticket-03 finite encounter contract
    public long playtimeSec = 0L;
    public boolean spokeToHanaInKeep = false;
    public boolean spokeToSorenInKeep = false;
    public boolean confessedBlankPage = false;
    public EndingType ending = EndingType.NONE;

    public StoryState() {
        bossOutcomes.put("voss", BossOutcome.UNRESOLVED);
        bossOutcomes.put("marta", BossOutcome.UNRESOLVED);
        bossOutcomes.put("dain", BossOutcome.UNRESOLVED);
        bossOutcomes.put("soren", BossOutcome.UNRESOLVED);
    }

    public void discoverClue(String id, String summary) {
        journalClues.putIfAbsent(id, summary);
    }

    /** Counts the 3 Act II Hana traces (Granary splint, Barracks vial/tin, Keep gate ribbon). */
    public int hanaTracesFound() {
        int c = 0;
        if (journalClues.containsKey("hana_splinted_wrist")) c++;
        if (journalClues.containsKey("hana_empty_vial") || journalClues.containsKey("hana_fever_tin")) c++;
        if (journalClues.containsKey("hana_keep_ribbon")) c++;
        return c;
    }

    public int wardKeysHeld() {
        int keys = 0;
        if (isBossResolved("voss")) keys++;
        if (isBossResolved("marta")) keys++;
        if (isBossResolved("dain")) keys++;
        return keys;
    }

    public int sparedWardens() {
        int c = 0;
        if (bossOutcomes.get("voss") == BossOutcome.SPARED) c++;
        if (bossOutcomes.get("marta") == BossOutcome.SPARED) c++;
        if (bossOutcomes.get("dain") == BossOutcome.SPARED) c++;
        return c;
    }

    public String currentObjective() {
        if (!isBossResolved("voss")) return "Check Hana's clinic, then cross the Frozen Gorge Bridge for Ward Key #1.";
        if (!isBossResolved("marta")) return "Enter Veyr Granary Yard and obtain Ward Key #2 from Marta.";
        if (!isBossResolved("dain")) return "Reach Veyr Old Barracks and claim Ward Key #3 from Captain Dain.";
        if (!unlockedMaps.contains(MapId.SLUICE_BRIDGE)) return "Enter Veyr Keep, find Hana in the cold infirmary, and face Soren in the War Room.";
        if (!isBossResolved("soren")) return "Step onto the Sluice Bridge before the royal vanguard arrives.";
        return "The Frost-Weir stands silent.";
    }

    public boolean isBossResolved(String id) {
        return bossOutcomes.getOrDefault(id, BossOutcome.UNRESOLVED) != BossOutcome.UNRESOLVED;
    }

    public void resolveBoss(String id, boolean spared) {
        bossOutcomes.put(id, spared ? BossOutcome.SPARED : BossOutcome.KILLED);
        switch (id) {
            case "voss" -> {
                act = Math.max(act, 2);
                unlockedMaps.add(MapId.VEYR_GRANARY);
                discoverClue("ward_key_1", "Iron Ward Key #1 (Voss) — Earned at the Gorge Bridge beside his family's dry coal crate.");
            }
            case "marta" -> {
                unlockedMaps.add(MapId.VEYR_BARRACKS);
                discoverClue("ward_key_2", "Iron Ward Key #2 (Marta) — Granary key surrendered while her feverish child rested in the hayloft.");
            }
            case "dain" -> {
                act = Math.max(act, 3);
                unlockedMaps.add(MapId.VEYR_KEEP);
                discoverClue("ward_key_3", "Iron Ward Key #3 (Captain Dain) — Dain revealed the commander in Veyr is the Kalt captain's 17-year-old son, Soren.");
            }
            case "soren" -> {
                act = 4;
                unlockedMaps.add(MapId.SLUICE_BRIDGE);
            }
        }
    }

    public void unlockSluiceBridge() {
        act = 4;
        unlockedMaps.add(MapId.SLUICE_BRIDGE);
    }

    public int resolvedBossCount() {
        int c = 0;
        for (BossOutcome o : bossOutcomes.values()) {
            if (o != BossOutcome.UNRESOLVED) c++;
        }
        return c;
    }

    public EndingType evaluateEnding(int killCount, int forceCount, int calm, int honestyScore) {
        // Priority 1 — Rule Four (Relapse): killed Soren, killed 2+ Wardens, OR heavy Blade reliance that crushed Calm (<45)
        if (bossOutcomes.get("soren") == BossOutcome.KILLED
            || killCount >= 2
            || (forceCount >= 8 && calm < 45)) {
            ending = EndingType.RULE_FOUR;
        }
        // Priority 2 — Spring Melt (Mercy): 0 kills, Soren spared, >=2 Wardens spared, restrained Blade, high Calm, & full honesty
        else if (killCount == 0
            && bossOutcomes.get("soren") == BossOutcome.SPARED
            && sparedWardens() >= 2
            && forceCount < 8
            && calm >= 58
            && (confessedBlankPage || spokenMemories.contains("soren_blank_page") || honestyScore >= 6)) {
            ending = EndingType.SPRING_MELT;
        }
        // Priority 3 — The Debt (Limbo): 0 kills w/ hidden truth or passive guilt, 0 kills w/ mixed Blade+Calm, or 1 Warden kill
        else {
            ending = EndingType.THE_DEBT;
        }
        return ending;
    }
}
