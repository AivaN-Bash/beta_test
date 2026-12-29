package combat;

import entity.PlayerClass;
import java.util.ArrayList;
import java.util.List;

public final class Skill {
    public enum AnimAction { SLICE, PIERCE, CRUSH, CAST, OPEN_HANDS, ENDURE }

    public final String id;
    public final String name;
    public final DamageType type;
    public final int spCost;
    public final float power;
    public final boolean forceSkill;
    public final boolean pacifySkill;
    public final int healHp;
    public final int calmDelta;
    public final AnimAction anim;
    public final String desc;

    public Skill(String id, String name, DamageType type, int spCost, float power,
                 boolean forceSkill, boolean pacifySkill, int healHp, int calmDelta,
                 AnimAction anim, String desc) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.spCost = spCost;
        this.power = power;
        this.forceSkill = forceSkill;
        this.pacifySkill = pacifySkill;
        this.healHp = healHp;
        this.calmDelta = calmDelta;
        this.anim = anim;
        this.desc = desc;
    }

    public static List<Skill> forPlayer(PlayerClass cls, int tier, boolean forceRoute) {
        List<Skill> list = new ArrayList<>();
        // Universal non-lethal cadence & lantern ember skills (cover CHIME & EMBER weaknesses)
        list.add(new Skill("calm_chime", "Steady Breath", DamageType.CHIME, 7, 0.72f,
            false, true, 0, +6, AnimAction.CAST,
            "Quiet cadence. Hits CHIME weak, breaks rage, zero kill risk."));
        list.add(new Skill("ember_lantern", "Coal Flare", DamageType.EMBER, 8, 1.15f,
            false, false, 0, 0, AnimAction.CAST,
            "Lantern pitch spark. Hits EMBER weak to stagger."));

        switch (cls) {
            case LOCKWRIGHT -> {
                list.add(new Skill("sluice_bar", "Ferryman's Bar", DamageType.BLUNT, 6, 1.35f,
                    true, false, 0, -5, AnimAction.CRUSH,
                    "Heavy iron-hook swing. Breaks BLUNT guards & formal parries."));
                if (tier >= 2) {
                    list.add(new Skill("ward_brace", "Rope Brace", DamageType.CHIME, 9, 0f,
                        false, true, 34, +8, AnimAction.ENDURE,
                        "Steadies footing & wraps bruises. Restores 34 HP & Calm."));
                }
                if (tier >= 3) {
                    if (forceRoute) {
                        list.add(new Skill("siege_ram", "Rule Four: Break", DamageType.BLUNT, 14, 2.05f,
                            true, false, 0, -14, AnimAction.CRUSH,
                            "Ugly desperate shoulder-ram. Crushes armor and Calm."));
                    } else {
                        list.add(new Skill("iron_vow", "Unbolted Hand", DamageType.CHIME, 12, 0.98f,
                            false, true, 26, +12, AnimAction.OPEN_HANDS,
                            "Quiet stance + 26 HP heal. Shakes loose hardened fear."));
                    }
                }
            }
            case DRIFTBLADE -> {
                list.add(new Skill("throat_cut", "Kalt Cut", DamageType.SLASH, 6, 1.45f,
                    true, false, 0, -7, AnimAction.SLICE,
                    "Fast Kalt muscle memory. Sharp SLASH, strips Calm."));
                list.add(new Skill("seam_thrust", "Seam Thrust", DamageType.PIERCE, 7, 1.35f,
                    true, false, 0, -6, AnimAction.PIERCE,
                    "Finds armor gaps cleanly. PIERCE damage."));
                if (tier >= 2) {
                    list.add(new Skill("flat_pommel", "Flat of Hilt", DamageType.BLUNT, 8, 1.15f,
                        false, true, 0, +4, AnimAction.CRUSH,
                        "Non-lethal pommel rap. Breaks BLUNT guard & formal stances."));
                }
                if (tier >= 3) {
                    if (forceRoute) {
                        list.add(new Skill("butcher_arc", "Ledger Finisher", DamageType.SLASH, 15, 2.25f,
                            true, false, 0, -16, AnimAction.SLICE,
                            "Cold two-step execution from Kalt. Ruins Calm."));
                    } else {
                        list.add(new Skill("sheathed_step", "Quiet Scabbard", DamageType.PIERCE, 11, 1.05f,
                            false, true, 20, +10, AnimAction.PIERCE,
                            "Disarming wrist tap + 20 HP breath recovery."));
                    }
                }
            }
            case LANTERN_KEEPER -> {
                list.add(new Skill("cinder_wick", "Brazier Spark", DamageType.EMBER, 6, 1.35f,
                    false, false, 0, +2, AnimAction.CAST,
                    "Focused coal flare. Strong EMBER strike."));
                list.add(new Skill("herb_wrap", "Fever-Bark Wrap", DamageType.CHIME, 8, 0f,
                    false, true, 38, +8, AnimAction.OPEN_HANDS,
                    "Hana's warm willow & bark poultice. Restores 38 HP."));
                if (tier >= 2) {
                    list.add(new Skill("oath_toll", "Sluice Resonance", DamageType.CHIME, 10, 1.25f,
                        false, true, 0, +10, AnimAction.CAST,
                        "Clear iron chime. Heavy CHIME & pacifies rage."));
                }
                if (tier >= 3) {
                    if (forceRoute) {
                        list.add(new Skill("pitch_pyre", "Pitch Pyre", DamageType.EMBER, 15, 2.15f,
                            true, false, 0, -15, AnimAction.CAST,
                            "Scorches the pass. Heavy EMBER damage, strips warmth."));
                    } else {
                        list.add(new Skill("lantern_truth", "Clear Wick", DamageType.CHIME, 12, 1.15f,
                            false, true, 28, +14, AnimAction.CAST,
                            "Cuts through glacier mist. Heals 28 HP + CHIME."));
                    }
                }
            }
        }
        return list;
    }
}
