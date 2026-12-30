package story;

import java.util.Arrays;
import java.util.List;

public final class CutsceneData {
    public final String id;
    public final String indexLabel;
    public final String title;
    public final String imageFile;
    public final List<String> beatImages; // optional per-caption bespoke illustrated Story CG path
    public final String bgmTrack;
    public final List<String> captions;

    public CutsceneData(String id, String indexLabel, String title, String imageFile, String bgmTrack, List<String> captions) {
        this(id, indexLabel, title, imageFile, null, bgmTrack, captions);
    }

    public CutsceneData(String id, String indexLabel, String title, String imageFile, List<String> beatImages, String bgmTrack, List<String> captions) {
        this.id = id;
        this.indexLabel = indexLabel;
        this.title = title;
        this.imageFile = imageFile;
        this.beatImages = beatImages;
        this.bgmTrack = bgmTrack;
        this.captions = captions;
    }

    public String imageForBeat(int idx) {
        if (beatImages != null && idx >= 0 && idx < beatImages.size() && beatImages.get(idx) != null) {
            return beatImages.get(idx);
        }
        return imageFile;
    }

    public static String resolveCgPath(String assetOrPath) {
        if (assetOrPath == null || assetOrPath.isBlank()) return null;
        String key = assetOrPath.trim();
        if (key.startsWith("SHOW_CG ")) {
            String[] parts = key.split("\\s+");
            key = parts.length >= 2 ? parts[1] : "";
        }
        return switch (key) {
            case "cg_clinic_sword"    -> "resources/cutscenes/cg_act1_sword.jpg";
            case "cg_soren_table"     -> "resources/cutscenes/cg_act3_warroom.jpg";
            case "cg_winch_town"      -> "resources/cutscenes/cg_act4_winch.jpg";
            case "cg_end_spring_melt" -> "resources/cutscenes/cg_ending_mercy.jpg";
            case "cg_end_rule_four"   -> "resources/cutscenes/cg_ending_relapse.jpg";
            case "cg_end_the_debt"    -> "resources/cutscenes/cg_ending_limbo.jpg";
            default                   -> key.startsWith("resources/") ? key : ("resources/cutscenes/" + key + ".jpg");
        };
    }

    public static String endingCgPath(EndingType ending) {
        if (ending == null) return null;
        return switch (ending) {
            case SPRING_MELT -> resolveCgPath("cg_end_spring_melt");
            case RULE_FOUR   -> resolveCgPath("cg_end_rule_four");
            case THE_DEBT    -> resolveCgPath("cg_end_the_debt");
            default          -> null;
        };
    }

    public static CutsceneData act1TallyCoin() {
        return new CutsceneData(
            "cutscene_01", "01 /04", "Act I — The Tally Coin",
            null,
            Arrays.asList(null, null, "SHOW_CG cg_clinic_sword 450"),
            "pastoral",
            List.of(
                "Five winters since the siege of Kalt. Five quiet years fixing ferry ropes, splitting pine, and letting Hana scold you over rope-burned knuckles.",
                "At dawn, a frostbitten courier collapsed onto the pier gripping a black iron coin stamped with three tiny ink dots—your old shorthand for Rule One: Close the road.",
                "Hana's clinic stands empty. Her satchel is missing fever-bark and sedatives—no bandages. She didn't go up the pass to fight. She went up to talk down a sick kid."
            )
        );
    }

    public static CutsceneData act1GorgeBridge() {
        return new CutsceneData(
            "cutscene_02", "02 /04", "Act I — Rule One: Narrow Stone",
            null, "mist",
            List.of(
                "Freezing mist spills out of the glacier gorge. Above the alpine town of Veyr sits the Frost-Weir—an old mountain sluice-gate locked shut with three iron ward keys.",
                "Halfway across the narrow planks stands Voss, knuckles purple around his polearm beside a single crate of dry coal and a glowing iron watch-brazier.",
                "The wrapped short sword sits warm under your wool coat. Fast, clean, familiar—or you keep your hands open and let the cold hurt first."
            )
        );
    }

    public static CutsceneData act3MissingPage() {
        return new CutsceneData(
            "cutscene_03", "03 /04", "Act III — The Missing Page",
            null,
            Arrays.asList(null, null, "SHOW_CG cg_soren_table 550"),
            "kalt",
            List.of(
                "Heavy snow against the shutters. Creaking timber. Inside Veyr Keep there are no sentries left—only quiet corridors and cold iron.",
                "Captain Dain's words still sit in your chest: the commander quoting your abandoned Kalt notebook isn't an old warlord. It's the garrison captain's seventeen-year-old son, Soren.",
                "Hana waits safely behind the cold infirmary bars—and across the hall, Soren sits alone beside a stone map table covered in wooden troop markers."
            )
        );
    }

    public static CutsceneData act4SluiceBridge() {
        return new CutsceneData(
            "cutscene_04", "04 /04", "Act IV — The Sluice Bridge",
            null,
            Arrays.asList(null, "SHOW_CG cg_winch_town 550", null),
            "waltz",
            List.of(
                "Royal vanguard horns echo up the glacier valley. Below the ice-slick catwalk, runic Frost-Weir gears groan under ten feet of frozen mist.",
                "Soren stands in the wind holding the war journal you dropped in Kalt five years ago—every page memorized except the final sheet you tore out.",
                "In your old notebook, there is no exit except mutual ruin. Prove the book right with steel—or stand unarmed and tell him the ugly truth."
            )
        );
    }
}
