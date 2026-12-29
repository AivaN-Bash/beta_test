package story;

import combat.CombatTell;
import combat.CombatTell.WordOption;
import combat.DamageType;
import combat.EnemyUnit;
import entity.Player;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Complete understated narrative script for THE LEDGER OF VEYR:
 *  - Grounded NPC dialogues across Acts I–IV (zero melodrama, zero formal AI phrasing)
 *  - Dynamic town reactions if Bram uses Force vs. Mercy
 *  - Distinct multi-line Post-Battle dialogues (Mercy vs. Kill) for all 6 encounters
 *  - Butterfly-Effect Lore Talk tells with hidden trust and cross-story memory tags
 */
public final class StoryScript {
    private StoryScript() {}

    public static List<DialogueNode> buildNpcDialogue(String npcId, Player p, StoryState st) {
        List<DialogueNode> lines = new ArrayList<>();
        boolean cold = p.isForceRoute();

        switch (npcId) {
            case "courier_npc" -> {
                lines.add(new DialogueNode("Frostbitten Courier",
                    "Don't bother taking my boots off... fingers are already stiff. Here—catch this before I drop it in the river.", "m_grunt"));
                lines.add(new DialogueNode("Bram",
                    "(A black iron coin stamped with three tiny ink dots. Rule One: Close the road. Nobody south of the glacier should know that mark.)", null));
                lines.add(new DialogueNode("Frostbitten Courier",
                    "Veyr's frozen solid. Some pale kid up in the Keep locked the Frost-Weir with three iron ward keys. Your doctor woman—Hana—saw the coin at dawn and marched straight up the pass alone.", "m_confirm"));
                lines.add(new DialogueNode("Frostbitten Courier",
                    "Told me to keep my coat dry and stay off the ice. If you're going after her, take the extra fever-bark tonic she dropped by the pier.", "m_farewell",
                    null, null, false, true, false, false, false));
            }

            case "aldric" -> {
                int targetTier = st.resolvedBossCount() >= 3 ? 3 : (st.resolvedBossCount() >= 1 ? 2 : 1);
                if (targetTier > p.classTier) {
                    String nextTitle = p.playerClass.titleForTier(targetTier, p.isForceRoute());
                    lines.add(new DialogueNode("Aldric (Old Ferryman)",
                        "Snow on your shoulders and iron grease under your nails again. Been up past the gorge, haven't you?", "m_greet"));
                    lines.add(new DialogueNode("Aldric (Old Ferryman)",
                        cold ? "Hard jaw, quick wrist. You're falling right back into old Kalt habits. I won't preach—just keep your gear oiled."
                             : "Bruises on your forearms, yet you still look folk in the eye. Takes twice the nerve to hold still under a blade. Let's fit your kit.",
                        "m_confirm"));
                    lines.add(new DialogueNode("Vocation Deepened",
                        p.currentClassTitle() + " -> " + nextTitle + ". New technique unlocked and stats raised.",
                        "m_complete", null, null, true, false, true, false, false));
                } else {
                    lines.add(new DialogueNode("Aldric (Old Ferryman)",
                        "Hana left her clinic door unlatched before sunup. Check her porch bench if you haven't—she packed light.", "m_greet"));
                    lines.add(new DialogueNode("Aldric (Old Ferryman)",
                        "Pass road starts at the north signpost. Press Z or SPACE to travel—or X anytime for your Menu and Journal.", "m_confirm",
                        null, null, true, false, false, false, false));
                }
            }

            case "voss_npc" -> {
                if (st.isBossResolved("voss")) {
                    if (st.bossOutcomes.get("voss") == StoryState.BossOutcome.SPARED) {
                        lines.add(new DialogueNode("Voss (Bridge Guard)",
                            st.spokenMemories.contains("voss_coal")
                                ? "Hands finally stopped shaking once you stepped off the crate. Granary gate's right up the switchback—Marta's scared out of her skin, so go easy."
                                : "You've got Ward Key One. Granary yard's up the north road—watch your step on the shoveled cobbles.", "m_greet"));
                    } else {
                        lines.add(new DialogueNode("Frozen Gorge Bridge",
                            "Voss's coal brazier sputters low beside an overturned crate of black coal. The pass north to Veyr Granary is open.", null));
                    }
                } else {
                    lines.add(new DialogueNode("Voss (Bridge Guard)",
                        "Bridge is closed! Rule One—nobody climbs into Veyr without a tally stamp!", "m_shout"));
                    lines.add(new DialogueNode("Bram",
                        "Lowland woman came up here at dawn carrying a healer's satchel. Dark hair, wool scarf. Did she cross?", "m_confirm"));
                    lines.add(new DialogueNode("Voss (Bridge Guard)",
                        "Turn around, ferryman! I've got orders—and you aren't coming near that stack behind me!", "m_refusal"));
                    lines.add(new DialogueNode("Bram",
                        "(Purple knuckles. Shivering in a thin vest. He isn't guarding the bridge for glory—he's standing between me and one dry crate of coal.)",
                        null, null, "voss", false, false, false, false, false));
                }
            }

            case "veyr_villager" -> {
                boolean killedVoss = st.bossOutcomes.get("voss") == StoryState.BossOutcome.KILLED;
                if (killedVoss || cold) {
                    lines.add(new DialogueNode("Edith (Veyr Resident)",
                        "Stay back from the door! Word already came up from the gorge—some butcher cut Voss down on the planks.", "f_refusal"));
                    lines.add(new DialogueNode("Edith (Veyr Resident)",
                        "Take whatever grain Marta's locking up and leave the rest of us to freeze in peace.", "f_farewell"));
                } else {
                    lines.add(new DialogueNode("Edith (Veyr Resident)",
                        "You're the quiet lowland man Voss let across? Thank God—thought the kid in the Keep sent more soldiers.", "f_greet"));
                    lines.add(new DialogueNode("Edith (Veyr Resident)",
                        "Don't hate Marta for locking the granary. Her little girl's burning with fever up in the hayloft, and the commander promised medicine only if she enforces Rule Two.", "f_confirm"));
                }
            }

            case "ration_lookout" -> {
                if (st.defeatedRoaming.contains("ration_lookout")) {
                    lines.add(new DialogueNode("Shoveled Alley",
                        "An overturned ration slate chalked with three ink dots lies buried in wet snow.", null));
                } else {
                    lines.add(new DialogueNode("Ration Lookout",
                        "No firewood stamps after midday! Back off the granary lane!", "m_shout",
                        null, "ration_lookout", false, false, false, false, false));
                }
            }

            case "marta_npc" -> {
                if (st.isBossResolved("marta")) {
                    if (st.bossOutcomes.get("marta") == StoryState.BossOutcome.SPARED) {
                        lines.add(new DialogueNode("Marta (Granary Warden)",
                            st.spokenMemories.contains("marta_tonic")
                                ? "Her fever broke an hour after you gave me Hana's bark tonic. She's sleeping warm under the blankets now. Take this spare salve for the barracks—Dain's been drinking since dawn."
                                : "You've got Ward Key Two. Barracks yard is east up the stone steps. Don't let Dain bait you into swinging.", "f_confirm",
                            null, null, false, true, false, false, false));
                    } else {
                        lines.add(new DialogueNode("Granary Steps",
                            "Grain sacks sit torn open in the snow. From somewhere high in the hayloft, a thin feverish cough echoes.", null));
                    }
                } else {
                    String opener = (st.bossOutcomes.get("voss") == StoryState.BossOutcome.KILLED)
                        ? "Keep your hand off that coat! I heard what you did to Voss on the bridge!"
                        : "Granary's sealed by Rule Two—starve the loud, feed the loyal. No outsiders inside.";
                    lines.add(new DialogueNode("Marta (Granary Warden)", opener, "f_refusal"));
                    lines.add(new DialogueNode("Bram",
                        "I'm not here for your flour, Marta. I need the second ward key—and I'm looking for a lowland healer who came through this morning.", "m_confirm"));
                    lines.add(new DialogueNode("Marta (Granary Warden)",
                        "Doctor woman went straight up toward the Keep. And if I hand over this key, the commander cuts off my medicine delivery—so step back!",
                        "f_shout", null, "marta", false, false, false, false, false));
                }
            }

            case "kalt_deserter" -> {
                if (st.defeatedRoaming.contains("kalt_deserter")) {
                    lines.add(new DialogueNode("Cold Watchpost",
                        "An empty tin cup and a rusted iron buckle half-buried in the courtyard snow.", null));
                } else {
                    lines.add(new DialogueNode("Kalt Deserter",
                        "Rule Three says cowards hold the gate! Better you bleed than me!", "m_grunt",
                        null, "kalt_deserter", false, false, false, false, false));
                }
            }

            case "dain_npc" -> {
                if (st.isBossResolved("dain")) {
                    if (st.bossOutcomes.get("dain") == StoryState.BossOutcome.SPARED) {
                        lines.add(new DialogueNode("Capt. Dain",
                            "Hands still steady, even after five winters on a river rope. Keep gate's right behind me, Bram.", "m_confirm"));
                        lines.add(new DialogueNode("Capt. Dain",
                            "And listen—the boy up there isn't screaming or foaming at the mouth. He's cold, sleepless, and quoting your old notebook word for word. That's the scariest part.", "m_farewell"));
                    } else {
                        lines.add(new DialogueNode("Barracks Gate",
                            "Dain's iron ward key and a half-empty flask rest in the trampled snow. The path to Veyr Keep stands unbarred.", null));
                    }
                } else {
                    String opener = st.spokenMemories.contains("marta_tonic")
                        ? "Heard someone gave Marta fever-bark instead of breaking her door. Didn't figure that'd be you—till I saw those scarred knuckles."
                        : "Hold it right there. Wait... I know that walk. And I know those rope-scarred knuckles.";
                    lines.add(new DialogueNode("Capt. Dain (Barracks Warden)", opener, "m_greet"));
                    lines.add(new DialogueNode("Bram",
                        "Dain. You were third sergeant at Kalt's east gate. What are you doing locking down a mountain town?", "m_confirm"));
                    lines.add(new DialogueNode("Capt. Dain (Barracks Warden)",
                        "Obeying Rule Three—'Make cowards guard the door.' Funny thing, Bram... the commander running this whole siege isn't some northern warlord.", "m_refusal"));
                    lines.add(new DialogueNode("Capt. Dain (Barracks Warden)",
                        "It's the dead Kalt captain's boy. Seventeen years old, quoting the notebook you dropped in the mud line by line. Go on—draw steel and put an old dog down.",
                        "m_shout", null, "dain", false, false, false, false, false));
                }
            }

            case "hana_keep" -> {
                st.spokeToHanaInKeep = true;
                lines.add(new DialogueNode("Hana (Lowland Doctor)",
                    "Honestly, Bram. I leave for twelve hours and you climb a glacier with your old sword tucked under your coat. Let me see your hands.", "f_greet"));
                lines.add(new DialogueNode("Bram",
                    "Are you hurt? He locked you behind iron bars in the cold.", "m_confirm"));
                lines.add(new DialogueNode("Hana (Lowland Doctor)",
                    "He wouldn't touch a healer—even brought me two wool blankets before turning the bolt. He's seventeen, half-starved for sleep, and reciting your old siege rules like scripture.", "f_confirm"));
                lines.add(new DialogueNode("Hana (Lowland Doctor)",
                    "Stop hiding behind that ferryman guilt, Bram. Leaving a twelve-year-old alive beside his dead father with a siege manual on the floor wasn't mercy—it was running away.", "f_refusal"));
                lines.add(new DialogueNode("Hana (Lowland Doctor)",
                    "Soren isn't hunting blind revenge. He's trying to pass your test. Walk across the hall and sit at his table—and don't lie to him.", "f_farewell",
                    null, null, true, true, false, false, false));
            }

            case "soren_warroom" -> {
                st.spokeToSorenInKeep = true;
                lines.add(new DialogueNode("Soren (Commander)",
                    "Three iron ward keys. You came up faster than the ledger estimated—though you always were neat about timing, Ledger.", "m_greet"));
                lines.add(new DialogueNode("Bram",
                    "You moved the wooden vanguard markers two inches north. Royal scouts are already past the lowland bend.", "m_confirm"));
                lines.add(new DialogueNode("Soren (Commander)",
                    "Good. You haven't lost your eyes. Eight hundred royal spears marching up the pass before dusk—and a valley town sealed solid under ten feet of frost.", "m_confirm"));
                lines.add(new DialogueNode("Soren (Commander)",
                    cold ? "Word reached the Keep about the blood you left behind on the stairs. My father died believing men like you had limits. You just proved your own notebook right."
                         : "You kept your hands open on the way up. Interesting move. Let's see how long patience holds when the Frost-Weir drops.",
                    "m_refusal"));
                lines.add(new DialogueNode("Soren (Commander)",
                    "When those horns sound, I drop the sluice—burying the vanguard, Veyr, and myself under glacier ice. Because in your notebook, there is no exit except mutual ruin. Meet me on the Sluice Bridge.",
                    "m_farewell", null, null, false, false, false, true, false));
            }

            case "soren_final" -> {
                if (st.isBossResolved("soren")) {
                    lines.add(new DialogueNode("The Sluice Bridge",
                        "Wind rattles the frozen winch chains above the gorge. The valley holds its breath.", null,
                        null, null, false, false, false, false, true));
                } else if (cold) {
                    lines.add(new DialogueNode("Soren (The Ledger's Heir)",
                        "Royal horns in the gorge, snow on your collar, and steel already loose under your coat. Every line in your book came true.", "m_shout"));
                    lines.add(new DialogueNode("Soren (The Ledger's Heir)",
                        "Draw, Ledger. Show me whether you still remember your own chapters.", "m_refusal",
                        null, "soren", false, false, false, false, false));
                } else {
                    String butterflyNote = st.sparedWardens() >= 2
                        ? "Voss kept his coal. Marta's child broke her fever. Even Dain stayed on his feet. You're trying to rewrite your own rules in the snow."
                        : "Five winters since Kalt. Five winters I memorized every margin note you left beside my father's body.";
                    lines.add(new DialogueNode("Soren (The Ledger's Heir)", butterflyNote, "m_greet"));
                    lines.add(new DialogueNode("Soren (The Ledger's Heir)",
                        "Before we finish this—tell me what was on the final page you ripped out in Kalt. What master rule lets someone walk away clean?",
                        "m_refusal",
                        new String[]{
                            "01  \"There was no master rule, Soren. The last page was blank—I ran because I couldn't stomach myself.\"",
                            "02  \"Put the sword down first. None of that matters if we freeze this town.\""
                        },
                        "soren", false, false, false, false, false));
                }
            }

            case "pier_angler" -> {
                lines.add(new DialogueNode("Garrick (River Angler)",
                    "Water's running cold off the glacier early this year. Saw marsh scavengers creeping in the tall grass along the east bank.", "m_greet"));
                lines.add(new DialogueNode("Garrick (River Angler)",
                    "Good place to warm up your hands and earn experience before you climb up to Veyr's bridge—just stay on the cobbles if you want peace.", "m_confirm"));
            }

            case "pier_peddler" -> {
                lines.add(new DialogueNode("Nora (Market Stall)",
                    "Hana stopped by my stall at first light asking for dried fever-bark. Didn't buy a single bandage.", "f_greet"));
                lines.add(new DialogueNode("Nora (Market Stall)",
                    "If you need breath before heading north, touch the open Ledger stone right beside the town square—it rests your wounds and records your journey.", "f_confirm"));
            }

            case "tavern_barkeep" -> {
                lines.add(new DialogueNode("Rowan (Driftwood Barkeep)",
                    "Quiet morning, Bram. Kept the hearth banked since dawn—that mountain draft's already creeping downriver.", "m_greet"));
                lines.add(new DialogueNode("Rowan (Driftwood Barkeep)",
                    cold ? "Your eyes look different today, ferryman. Hard as river slate. Have some warm broth before you head back into that cold."
                         : "Hana ran past my window an hour ago with her wool scarf half-tied. Sit a minute and catch your breath—stew's on the house.",
                    "m_confirm", null, null, true, false, false, false, false));
            }

            case "tavern_trader" -> {
                lines.add(new DialogueNode("Henrik (Alpine Trader)",
                    "Made it down from Veyr with my cart half-empty just before the gorge froze solid. That kid up in the Keep isn't yelling or burning houses—he's rationing everything by the book.", "m_greet"));
                lines.add(new DialogueNode("Henrik (Alpine Trader)",
                    "Heard him hammer an iron spike with three ink dots straight into the bridge timber. Even Voss looked terrified guarding his last crate of dry coal.", "m_confirm"));
            }

            case "tavern_bargeman" -> {
                lines.add(new DialogueNode("Orin (River Bargeman)",
                    "Five winters watching you mend ferry locks without raising your voice once, Bram. Funny how fast old iron finds a man.", "m_greet"));
                lines.add(new DialogueNode("Orin (River Bargeman)",
                    "If you want to shake the rust off before crossing the gorge, scavengers have been hiding out in the lush tall grass past the east lane.", "m_confirm"));
            }

            case "clinic_patient" -> {
                lines.add(new DialogueNode("Old Willem (Recovering Patient)",
                    "Bram? Thank goodness... Hana left before sunrise after that frostbitten courier knocked on the shutters.", "m_greet"));
                lines.add(new DialogueNode("Old Willem (Recovering Patient)",
                    "Look on her desk over there. She grabbed her fever-bark and sedatives, left every single roll of bandages behind, and whispered your name once before shutting the door.", "m_confirm"));
            }

            case "veyr_shoveler" -> {
                boolean killedVoss = st.bossOutcomes.get("voss") == StoryState.BossOutcome.KILLED;
                lines.add(new DialogueNode("Tomasz (Veyr Townsperson)",
                    killedVoss || cold
                        ? "Keep walking, lowlander. Half the square heard what happened on the bridge—nobody wants trouble on these steps."
                        : "Been shoveling these stone steps since dawn just to keep the granary lane open. Watch the deep snow-brush along the edges—starved marauders hide out there.",
                    killedVoss || cold ? "m_refusal" : "m_greet"));
            }

            default -> lines.add(new DialogueNode("Veyr Resident", "Wind's picking up off the weir. Keep your coat buttoned.", "m_greet"));
        }
        return lines;
    }

    /**
     * Immersive Multi-Line Post-Battle Dialogue whenever ANY enemy or boss loses (Mercy OR Kill).
     */
    public static List<DialogueNode> buildPostBattleDialogue(String enemyId, boolean spared, int xp, boolean leveled, Player p, StoryState st) {
        List<DialogueNode> lines = new ArrayList<>();
        String xpTag = " (+" + xp + " EXP" + (leveled ? " · Level Up -> Lv." + p.stats.level + "!" : "") + ")";

        switch (enemyId) {
            case "voss" -> {
                if (spared) {
                    lines.add(new DialogueNode("Voss (Bridge Guard)",
                        "Voss sets the halberd butt down against the timber rail and blows warmth into his split knuckles.", "m_confirm"));
                    lines.add(new DialogueNode("Voss (Bridge Guard)",
                        st.spokenMemories.contains("voss_coal")
                            ? "\"...Nobody up here asked if my kids had coal left. Just shouted rules. Here—take Iron Ward Key One.\""
                            : "\"You could've snapped my wrist in two seconds and didn't. Take Ward Key One, ferryman.\"", "m_greet"));
                    lines.add(new DialogueNode("Voss (Bridge Guard)",
                        "\"Veyr's granary is up the switchback. Go easy on Marta—she's not a soldier, she's just terrified for her girl.\"", "m_farewell"));
                    lines.add(new DialogueNode("Frozen Gorge Bridge",
                        "Obtained Iron Ward Key #1. The pass north to Veyr Granary Yard is open." + xpTag, null));
                } else {
                    lines.add(new DialogueNode("Voss (Bridge Guard)",
                        "\"...Don't... touch the coal crate... my wife's stove went out yesterday...\"", "m_death"));
                    lines.add(new DialogueNode("Bram",
                        "Bram pulls the cold iron Ward Key off Voss's belt. His hands don't even shake—muscle memory doing clean, ugly work.", null));
                    lines.add(new DialogueNode("Frozen Gorge Bridge",
                        "Obtained Iron Ward Key #1. Word of bloodshed travels fast up the mountain." + xpTag, null));
                }
            }

            case "ration_lookout" -> {
                if (spared) {
                    lines.add(new DialogueNode("Ration Lookout",
                        "He lowers his club and pulls his wool collar over his chin. \"Fine—pass. I'm freezing out here for half a loaf a day anyway.\"", "m_confirm"));
                    lines.add(new DialogueNode("Veyr Granary Yard",
                        "The lookout steps back into the doorway and lets you pass." + xpTag, null));
                } else {
                    lines.add(new DialogueNode("Ration Lookout",
                        "\"...Just like the rumours from the bridge...\"", "m_death"));
                    lines.add(new DialogueNode("Veyr Granary Yard",
                        "Shutters click latched along the snowbound street." + xpTag, null));
                }
            }

            case "marta" -> {
                if (spared) {
                    lines.add(new DialogueNode("Marta (Granary Warden)",
                        "Marta lets the iron bar slip onto the grain sacks, her hands shaking as she catches the stoppered bottle of Hana's fever-bark tonic.", "f_confirm"));
                    lines.add(new DialogueNode("Marta (Granary Warden)",
                        st.spokenMemories.contains("marta_tonic")
                            ? "\"Real lowland fever-bark... Hana packed this? God bless both of you. Here—Ward Key Two. Take it.\""
                            : "\"You actually listened instead of kicking the loft ladder down. Take Ward Key Two—just leave the child out of this.\"", "f_greet"));
                    lines.add(new DialogueNode("Marta (Granary Warden)",
                        "\"Barracks yard is east past the stone steps. Watch Captain Dain—he's been drinking since dusk and looking for someone to finish him.\"", "f_farewell"));
                    lines.add(new DialogueNode("Veyr Granary Yard",
                        "Obtained Iron Ward Key #2. Veyr Old Barracks is open. Check Menu [X] -> Promotion for Tier 2!" + xpTag, null));
                } else {
                    lines.add(new DialogueNode("Marta (Granary Warden)",
                        "\"...Please... don't look in the hayloft... she's only seven...\"", "f_death"));
                    lines.add(new DialogueNode("Bram",
                        "Bram takes Iron Ward Key #2 from the snow and leaves the untouched bottle of fever-bark on the bottom rung of the loft ladder.", null));
                    lines.add(new DialogueNode("Veyr Granary Yard",
                        "Obtained Iron Ward Key #2. The east steps to Veyr Old Barracks stand open." + xpTag, null));
                }
            }

            case "kalt_deserter" -> {
                if (spared) {
                    lines.add(new DialogueNode("Kalt Deserter",
                        "He sheaths his nicked sword and exhales white steam. \"Dain's by the Keep gate. Doesn't even care if he lives till morning.\"", "m_confirm"));
                    lines.add(new DialogueNode("Veyr Old Barracks",
                        "He backs off toward the courtyard brazier." + xpTag, null));
                } else {
                    lines.add(new DialogueNode("Veyr Old Barracks",
                        "Cold iron clatters across the dark courtyard flagstones." + xpTag, null));
                }
            }

            case "dain" -> {
                if (spared) {
                    lines.add(new DialogueNode("Capt. Dain",
                        "Dain drops heavily onto a supply crate, staring down at his trembling sword hand.", "m_confirm"));
                    lines.add(new DialogueNode("Capt. Dain",
                        st.spokenMemories.contains("dain_kalt")
                            ? "\"Five years I carried that east-gate snow in my head wishing you'd come back and end me. Never thought you'd tell me to live through it instead.\""
                            : "\"Still stubborn as winter iron, Bram. Here—Ward Key Three. All three keys are yours.\"", "m_greet"));
                    lines.add(new DialogueNode("Capt. Dain",
                        "\"Keep doors are unbarred. Your doctor's locked safe in the west infirmary—and the captain's boy is waiting alone in the War Room.\"", "m_farewell"));
                    lines.add(new DialogueNode("Veyr Old Barracks",
                        "Obtained Iron Ward Key #3. Veyr Keep is open! Tier 3 Promotion is ready in Menu [X]." + xpTag, null));
                } else {
                    lines.add(new DialogueNode("Capt. Dain",
                        "\"...Good... clean cut... just like Kalt... Go see what the boy made of your book, Bram...\"", "m_death"));
                    lines.add(new DialogueNode("Bram",
                        "Dain's fingers uncurl around Iron Ward Key #3. Snow begins filling the tracks outside the Keep door.", null));
                    lines.add(new DialogueNode("Veyr Old Barracks",
                        "Obtained Iron Ward Key #3. The heavy doors of Veyr Keep stand open." + xpTag, null));
                }
            }

            case "soren" -> {
                if (spared) {
                    boolean townHelps = st.sparedWardens() >= 2;
                    lines.add(new DialogueNode("The Sluice Bridge",
                        "Soren's sword point dips toward the ice-slick stone. His left shoulder drops—the exact stairwell stance his father held five winters ago.", null));
                    if (townHelps) {
                        lines.add(new DialogueNode("Upper Winch Housing",
                            "Heavy iron chains groan above the gorge. Through the snow climb Voss, Marta, and Dain—shoulder to shoulder on the frozen winch wheels, turning the Frost-Weir open without anyone forcing them.", "m_confirm"));
                        lines.add(new DialogueNode("Soren",
                            "Soren watches the townsfolk haul together in silence. \"...Your notebook said hungry people only turn on each other. It didn't account for that.\"", "m_greet"));
                    }
                    lines.add(new DialogueNode("Bram",
                        st.confessedBlankPage || st.spokenMemories.contains("soren_blank_page")
                            ? "\"I didn't spare you at Kalt out of mercy, Soren. I ran because I couldn't stand what I was. And that ripped-out final page wasn't a secret rule—it was blank.\""
                            : "\"Put the blade down, Soren. Let the weir open before the glacier buries everyone down there.\"", "m_confirm"));
                    lines.add(new DialogueNode("Soren",
                        townHelps
                            ? "\"Don't expect forgiveness, Bram. My father's still dead.\" Slowly, he lets the worn notebook drop into the rushing meltwater below."
                            : "\"You didn't come to save anyone—you just stood there waiting to get hit until you felt clean.\" Soren lowers his blade in quiet disgust.",
                        "m_farewell", null, null, false, false, false, false, true));
                } else {
                    lines.add(new DialogueNode("Soren",
                        "Soren slips to one knee in the wind-scoured snow, clutching the bloodied siege journal against his ribs. A quiet, hollow smile crosses his face.", "m_death"));
                    lines.add(new DialogueNode("Soren",
                        "\"...There you are.\"", "m_death"));
                    lines.add(new DialogueNode("The Sluice Bridge",
                        "The royal horns echo closer down the pass as Bram turns the frozen sluice wheel alone—hand slick with snow and dark iron.", null,
                        null, null, false, false, false, false, true));
                }
            }

            default -> lines.add(new DialogueNode("After the Encounter",
                (spared ? "The tension eases into quiet winter air." : "Only the mountain wind answers.") + xpTag, null));
        }
        return lines;
    }

    public static EnemyUnit createEnemy(String enemyId) {
        return switch (enemyId) {
            case "voss" -> new EnemyUnit(
                "voss", "VOSS", "Bridge Guard", "rogue", true, false,
                76, 13, 6, 11, 44,
                EnumSet.of(DamageType.BLUNT, DamageType.CHIME),
                EnumSet.of(DamageType.PIERCE),
                4,
                List.of(
                    new CombatTell(
                        CombatTell.VisualCue.SHAKING_GRIP,
                        "His knuckles are purple from the gorge wind; black coal dust coats his cuffs.",
                        "\"Rule One says hold narrow stone! Stay back!\"",
                        new WordOption[]{
                            new WordOption("\"There's black coal dust under your nails. You're guarding that crate for your family's stove.\"", +2,
                                "Voss freezes a heartbeat, glancing back at the coal crate. \"...Keep your voice down. Ration wardens take everything.\"",
                                "Voss's shoulders drop; he realizes you aren't here to strip his post.", "voss_coal"),
                            new WordOption("\"You're shaking too hard to hold a halberd straight. Let's talk by the brazier.\"", +1,
                                "\"I can hold it fine!\" Yet he steps an inch closer to the warmth.",
                                "Voss steadies his breathing, watching your open hands.", null),
                            new WordOption("\"Drop the polearm before I break your wrist.\"", -1,
                                "\"Come try it, lowlander!\"",
                                "Voss plants his boots wide and lunges wild!", "voss_threatened")
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.EYES_AVERTED,
                        "He keeps checking the south road for smoke—worried about a chimney gone cold in Veyr.",
                        "\"The commander gave me dry coal to hold this span. I won't let my kids freeze!\"",
                        new WordOption[]{
                            new WordOption("\"Keep your coal, Voss. I only need the ward key to lift the frost off Veyr.\"", +2,
                                "Voss exhales a long plume of white steam. \"...You're with that lowland doctor, aren't you?\"",
                                "The halberd tip sinks toward the bridge planks.", "voss_family"),
                            new WordOption("\"That frost weir is why your family is freezing in the first place.\"", +1,
                                "\"Easy to say from downriver where the wood's dry...\"",
                                "Voss winces, glancing up toward the glacier wall.", null),
                            new WordOption("\"Move aside—your family isn't my problem.\"", -1,
                                "\"Then bleed on my planks!\"",
                                "Voss swings furiously across the bridge!", null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.WIDE_STANCE,
                        "His boots slip slightly on the iced planks; he's exhausted from a double watch.",
                        "\"Why aren't you drawing that blade under your coat?\"",
                        new WordOption[]{
                            new WordOption("\"Because I used to write rules like Rule One. I'm done hurting folk to get past a bridge.\"", +2,
                                "Voss stares hard at your open palms, then hooks Ward Key One off his belt.",
                                "Voss lowers his halberd completely—ready to step aside.", "voss_truth"),
                            new WordOption("\"Because the woman I'm looking for would scold me if I came back bloody.\"", +1,
                                "\"...Fair enough. She had sharp eyes, that healer.\"",
                                "Voss eases his grip on the ash shaft.", null),
                            new WordOption("\"Because you aren't worth the steel.\"", -1,
                                "\"Bastard!\"",
                                "Stung, Voss charges forward!", null)
                        }
                    )
                )
            );

            case "ration_lookout" -> new EnemyUnit(
                "ration_lookout", "RATION LOOKOUT", "Veyr Militia", "orc_rogue", false, false,
                68, 14, 7, 13, 36,
                EnumSet.of(DamageType.EMBER, DamageType.SLASH),
                EnumSet.of(DamageType.BLUNT),
                3,
                List.of(
                    new CombatTell(
                        CombatTell.VisualCue.BREATH_CATCH,
                        "His collar is stuffed with dry straw for warmth; eyes dart toward the shuttered homes.",
                        "\"Orders say keep outsiders off the granary steps!\"",
                        new WordOption[]{
                            new WordOption("\"Nobody wants to fight in this snow. I'm carrying fever medicine for Marta's loft.\"", +2,
                                "His grip loosens right away. \"...Little girl's been coughing all week. Go quiet.\"",
                                "The lookout steps back toward the alley wall.", "lookout_calmed"),
                            new WordOption("\"I'm heading up to open the Frost-Weir so fuel can reach town.\"", +1,
                                "\"Sure... everyone promises thaw.\"",
                                "He eyes you skeptically, club lowered an inch.", null),
                            new WordOption("\"Get out of my way before I put you in a snowdrift.\"", -1,
                                "\"Try me!\"",
                                "He swings wildly through the snowfall!", null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.SHAKING_GRIP,
                        "He keeps rubbing his frozen fingers between swings.",
                        "\"If I leave my corner, they cut my bread tally!\"",
                        new WordOption[]{
                            new WordOption("\"Step inside out of the wind. Tell them I slipped past in the snow.\"", +2,
                                "\"...Yeah. Snow's thick enough. Don't tell Dain you saw me.\"",
                                "He eases his weapon into his belt.", null),
                            new WordOption("\"Half a loaf isn't worth freezing for.\"", +1,
                                "\"Tell my stomach that...\"",
                                "His shoulders slump; the fight leaves him.", null),
                            new WordOption("\"Keep shivering, then.\"", -1,
                                "\"Smart mouth!\"",
                                "He rushes forward angrily!", null)
                        }
                    )
                )
            );

            case "marta" -> new EnemyUnit(
                "marta", "MARTA", "Granary Warden", "tavern_a", true, true,
                116, 16, 10, 11, 68,
                EnumSet.of(DamageType.PIERCE, DamageType.EMBER, DamageType.CHIME),
                EnumSet.of(DamageType.SLASH, DamageType.BLUNT),
                5,
                List.of(
                    new CombatTell(
                        CombatTell.VisualCue.EYES_AVERTED,
                        "Every few seconds her eyes flick up to the granary hayloft slats—listening for a cough.",
                        "\"Rule Two says keep the grain shut! Don't step near the barn!\"",
                        new WordOption[]{
                            new WordOption("\"I heard the dry cough from the hayloft. You're only guarding this door for medicine.\"", +2,
                                "Marta goes pale and freezes. \"...Keep your voice down! If the Keep hears she's still sick, they'll hold the vials back!\"",
                                "Marta lowers the iron bar an inch, trembling.", "marta_loft"),
                            new WordOption("\"I'm not here to steal your flour, Marta.\"", +1,
                                "\"Everybody says that till the snow hits the eaves.\"",
                                "Marta keeps her stance tight, watching your hands.", null),
                            new WordOption("\"Starving your neighbors won't save your kid.\"", -1,
                                "\"Don't you dare talk about her!\"",
                                "Marta swings fiercely across the snow!", null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.SHAKING_GRIP,
                        "An empty apothecary vial sticks out of her apron pocket—dried willow residue inside.",
                        "\"That boy in the Keep promised fever-bark if I locked the granary! What else could I do?!\"",
                        new WordOption[]{
                            new WordOption("Hold out Hana's spare lowland fever-bark tonic. \"Steep half a spoon in warm water. She'll break fever tonight.\"", +3,
                                "Marta stares at the dark glass bottle like it's gold. \"...Fresh lowland bark? You're giving it to me?\"",
                                "Tears sting Marta's eyes against the cold wind—her guard breaks open.", "marta_tonic"),
                            new WordOption("\"The healer he locked in the Keep is my friend. Let me up there and she'll treat your daughter.\"", +2,
                                "\"...The lowland doctor? She looked at my girl's fever through the fence before they took her up.\"",
                                "Hope flickers across Marta's tired face.", "marta_hana"),
                            new WordOption("\"Give me Ward Key Two and find your own medicine.\"", -1,
                                "\"Over my dead body!\"",
                                "Marta braces furiously in front of the door!", null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.BREATH_CATCH,
                        "Her breathing fogs heavily; she hasn't slept in two nights watching the loft.",
                        "\"If I hand over this key, what happens when the commander drops the ice?\"",
                        new WordOption[]{
                            new WordOption("\"Then we open the weir together before he can. Go sit with your daughter, Marta.\"", +2,
                                "Marta slowly unclips Iron Ward Key Two from her apron string and holds it out.",
                                "Marta lowers her weapon completely.", "marta_promise"),
                            new WordOption("\"I'll deal with the kid in the Keep myself.\"", +1,
                                "\"...Be careful. He talks like a stone wall.\"",
                                "Marta exhales and steps back from the barn door.", null),
                            new WordOption("\"Nothing I can promise.\"", -1,
                                "\"Then stay out of my yard!\"",
                                "She lashes out defensively!", null)
                        }
                    )
                )
            );

            case "kalt_deserter" -> new EnemyUnit(
                "kalt_deserter", "KALT DESERTER", "Old 3rd Company", "skel_warrior", false, false,
                92, 16, 9, 12, 48,
                EnumSet.of(DamageType.BLUNT, DamageType.CHIME, DamageType.EMBER),
                EnumSet.of(DamageType.PIERCE),
                3,
                List.of(
                    new CombatTell(
                        CombatTell.VisualCue.GUARD_FLINCH,
                        "He holds his sword in the exact stiff Kalt parade grip—eyes darting toward the open gate.",
                        "\"Rule Three says cowards hold the door! I'm not running this time!\"",
                        new WordOption[]{
                            new WordOption("\"I wrote Rule Three to scare recruits into standing still. Walk away—nobody's calling you a coward.\"", +2,
                                "His jaw tightens, then slackens. \"...Wait. You're the Ledger? God... I just want to go home.\"",
                                "He lets his blade drop toward the flagstones.", null),
                            new WordOption("\"Nobody needs to die in a freezing yard tonight.\"", +1,
                                "\"...Tell Captain Dain that.\"",
                                "He hesitates, shuffling back a step.", null),
                            new WordOption("\"Then stand still and fight.\"", -1,
                                "\"Damn right I will!\"",
                                "He lunges across the snow!", null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.EYES_AVERTED,
                        "His boots are wrapped in torn rags—frostbite creeping up his heels.",
                        "\"If I step aside, what's left for folk like us?\"",
                        new WordOption[]{
                            new WordOption("\"Warmth by the brazier and a pass open by morning. Step off the flagstones.\"", +2,
                                "He exhales heavily and turns back toward the brazier.",
                                "He sheaths his sword and yields the yard.", null),
                            new WordOption("\"Staying alive is a start.\"", +1,
                                "\"...Fair enough.\"",
                                "His guard drops quietly.", null),
                            new WordOption("\"Not my problem.\"", -1,
                                "\"Still cold as Kalt!\"",
                                "He slashes hard!", null)
                        }
                    )
                )
            );

            case "dain" -> new EnemyUnit(
                "dain", "CAPT. DAIN", "Barracks Warden", "knight", true, false,
                142, 19, 12, 11, 86,
                EnumSet.of(DamageType.CHIME, DamageType.EMBER, DamageType.BLUNT),
                EnumSet.of(DamageType.SLASH, DamageType.PIERCE),
                5,
                List.of(
                    new CombatTell(
                        CombatTell.VisualCue.GUARD_FLINCH,
                        "He leaves his right ribs deliberately open—inviting your blade like a man tired of waking up.",
                        "\"You know the seam, Bram! Draw steel and finish what we did at Kalt!\"",
                        new WordOption[]{
                            new WordOption("\"You're dropping your guard on purpose, Dain. I'm not going to be your executioner.\"", +2,
                                "Dain blinks hard, caught off balance. \"...Always noticed every damn angle. Even when I don't want you to.\"",
                                "Dain pulls his shield back up slightly—forced to face living.", "dain_suicide"),
                            new WordOption("\"Put the sword down, Dain. Getting cut down in the snow doesn't undo Kalt.\"", +1,
                                "\"Easy for the guy who vanished to a river dock...\"",
                                "Dain's voice turns hollow rather than angry.", null),
                            new WordOption("\"If you want a clean cut, I'll oblige.\"", -1,
                                "\"Good! Show me the Ledger again!\"",
                                "Dain charges with reckless relief!", null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.BREATH_CATCH,
                        "His breath smells of cheap grain liquor; his free hand trembles around the old Kalt sergeant ring.",
                        "\"The kid showed up with your dropped notebook and looked right through me. Said I was Rule Three.\"",
                        new WordOption[]{
                            new WordOption("\"We both followed terrible math at Kalt, Dain. Don't let a seventeen-year-old bury himself in my mistakes.\"", +2,
                                "Dain wipes snow from his brow. \"...He's just a boy, Bram. Barely sleeps. Sits over those wooden markers all night.\"",
                                "The heavy anger drains from Dain's shoulders.", "dain_kalt"),
                            new WordOption("\"That notebook should have burned five years ago.\"", +1,
                                "\"Yeah... lot of things should've burned five years ago.\"",
                                "Dain lowers his point an inch.", null),
                            new WordOption("\"You're still taking orders from a kid.\"", -1,
                                "\"Shut up! At least he stayed in the cold!\"",
                                "Dain swings heavy and bitter!", null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.EYES_AVERTED,
                        "He glances toward the upper winch towers visible above the Keep roof.",
                        "\"Even if I hand you Key Three... what are you going to say to the captain's son?\"",
                        new WordOption[]{
                            new WordOption("\"The truth—no excuses, no blade. And if the town needs hands on the weir winches, stay alive to help pull.\"", +2,
                                "Dain stares at you a long beat, then plants his sword in the snow and tosses Ward Key Three.",
                                "Dain steps clear of the Keep door—his guard is gone.", "dain_winch"),
                            new WordOption("\"Whatever it takes to bring Hana down safely.\"", +1,
                                "\"...Go on inside, then. She's locked in the west infirmary, unharmed.\"",
                                "Dain nods once, exhausted.", null),
                            new WordOption("\"None of your concern, Sergeant.\"", -1,
                                "\"Still giving cold orders!\"",
                                "Dain slams his shield forward!", null)
                        }
                    )
                )
            );

            case "soren" -> new EnemyUnit(
                "soren", "SOREN", "The Ledger's Heir", "soren", true, false,
                210, 22, 13, 15, 160,
                EnumSet.of(DamageType.CHIME, DamageType.BLUNT, DamageType.EMBER),
                EnumSet.of(DamageType.SLASH, DamageType.PIERCE), // Memorized Bram's formal blade notebook!
                7,
                List.of(
                    new CombatTell(
                        CombatTell.VisualCue.WIDE_STANCE,
                        "His footwork matches Chapter Two of your siege journal to the millimeter—except his left shoulder drops a fraction before every parry.",
                        "\"I memorized every line you wrote, Ledger. Formal steel won't touch me.\"",
                        new WordOption[]{
                            new WordOption("\"Your left shoulder drops half an inch before you pivot. That isn't from my notebook—that's your father's stairwell stance at Kalt.\"", +2,
                                "Soren freezes dead on the ice. For the first time, his pale composure cracks. \"...Don't you speak about how he stood.\"",
                                "Soren's breath catches; the cold tactical mask slips.", "soren_father_stance"),
                            new WordOption("\"You studied a starving siege manual for five winters, Soren. You don't have to live inside it.\"", +1,
                                "\"It's the only thing that made sense after that night.\"",
                                "Soren's eyes narrow, watching your stillness.", null),
                            new WordOption("\"You're just mimicking tricks you barely understand.\"", -1,
                                "\"Then come break them yourself!\"",
                                "Soren lunges with razor precision!", null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.SHAKING_GRIP,
                        "Dark sleepless hollows ring his eyes; he grips the hilt so tightly his knuckles bleed against the frost.",
                        "\"Why did you drop the notebook on the floor beside my father and walk away? Was I supposed to thank you for mercy?\"",
                        new WordOption[]{
                            new WordOption("\"It wasn't mercy, Soren. I ran because I couldn't stomach myself—and leaving you there with that book was cowardice.\"", +2,
                                "Soren's chest heaves once in the freezing wind. \"...Say it again. Don't dress it up.\"",
                                "The bitter edge in Soren's stance visibly falters.", "soren_confessed_cowardice"),
                            new WordOption("\"I couldn't swing again after seeing a twelve-year-old on those stairs.\"", +1,
                                "\"So you left me with the math instead.\"",
                                "Soren hesitates, blade hovering low.", null),
                            new WordOption("\"I spared your life—don't waste it freezing a town.\"", -1,
                                "\"Don't call that sparing me!\"",
                                "Soren slashes sharply through the snow!", null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.EYES_AVERTED,
                        "Royal horns echo up the gorge; he glances up toward the frozen winch housing—expecting the town to stay cowering indoors.",
                        "\"Your own rules say starving townsfolk turn on each other. Nobody's climbing out in this wind to save Veyr.\"",
                        new WordOption[]{
                            new WordOption("\"Look up at the winch deck, Soren. Voss, Marta, Dain—they're turning the frozen wheels together without anyone forcing them.\"", +2,
                                "Soren's gaze snaps upward as the iron chains groan in the snow. His knuckles whiten—and then slowly slacken.",
                                "The gears turn above the weir; Soren's certainty breaks.", "soren_town_winches"),
                            new WordOption("\"People aren't wooden markers on a map table, Soren.\"", +1,
                                "\"...My father believed that too. Look where it put him.\"",
                                "Soren's blade trembles slightly in the wind.", null),
                            new WordOption("\"The vanguard will crush you anyway—give up.\"", -1,
                                "\"Then the ice takes all of us!\"",
                                "Soren presses forward relentlessly!", null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.BREATH_CATCH,
                        "He holds the worn siege journal in his off-hand, thumb pressed against the torn thread where the final page used to be.",
                        "\"Tell me what was on the torn final page! What rule lets you survive what we did?!\"",
                        new WordOption[]{
                            new WordOption("\"It was blank, Soren. There is no Rule Four. You put the book down and live with what's left.\"", +3,
                                "Silence drops over the catwalk—only wind and creaking iron. Soren stares at the torn binding... and his sword point finally sinks to the ice.",
                                "Soren's guard falls completely.", "soren_blank_page"),
                            new WordOption("\"Nothing worth reading. Let it drop into the gorge.\"", +1,
                                "\"...Five years for an empty sheet.\"",
                                "Soren exhales slowly, hollow and exhausted.", null),
                            new WordOption("\"There's nothing left to explain.\"", -1,
                                "\"Then finish me like you finished him!\"",
                                "Soren drives forward one last time!", null)
                        }
                    )
                )
            );

            case "mire_scavenger" -> new EnemyUnit(
                "mire_scavenger", "MARSH SCAVENGER", "Lowland Tall-Grass Raider", "orc_rogue", false, false,
                52, 11, 5, 10, 28,
                EnumSet.of(DamageType.EMBER, DamageType.BLUNT),
                EnumSet.noneOf(DamageType.class),
                2,
                List.of(new CombatTell(
                    CombatTell.VisualCue.BREATH_CATCH,
                    "Mud-caked boots, eyeing your dry coat more than your throat.",
                    "\"Empty your pockets, ferryman!\"",
                    new WordOption[]{
                        new WordOption("Toss a dry ration crust into the reeds and step wide.", +2,
                            "He snatches the crust and backs into the tall grass.",
                            "The scavenger backs off—no blood needed.", null),
                        new WordOption("\"Nothing worth bleeding for out here.\"", +1,
                            "\"Hmph... maybe not.\"",
                            "He shifts his footing uneasily.", null),
                        new WordOption("\"Come take it.\"", -1,
                            "\"Gladly!\"",
                            "He lunges straight out of the tall grass!", null)
                    }
                ))
            );

            case "gorge_prowler" -> new EnemyUnit(
                "gorge_prowler", "GORGE PROWLER", "Frost-Brush Ambush", "rogue", false, false,
                72, 14, 7, 13, 42,
                EnumSet.of(DamageType.SLASH, DamageType.EMBER),
                EnumSet.of(DamageType.PIERCE),
                3,
                List.of(new CombatTell(
                    CombatTell.VisualCue.SHAKING_GRIP,
                    "Frost rims his knife hilt; he hugs the snow-brush out of the wind.",
                    "\"Pass is closed—drop your salt and firewood!\"",
                    new WordOption[]{
                        new WordOption("\"Keep your cloak dry and let me pass. I'm opening the weir up above.\"", +2,
                            "He squints up the glacier mist and lowers the knife.",
                            "He eases back into the scrub.", null),
                        new WordOption("\"I'm not carrying coal or coin.\"", +1,
                            "\"Everyone says that...\"",
                            "He hesitates, shivering in the draft.", null),
                        new WordOption("\"Step out of the bushes and fight.\"", -1,
                            "\"Your funeral!\"",
                            "He dashes straight through the frost-scrub!", null)
                    }
                ))
            );

            case "snow_marauder" -> new EnemyUnit(
                "snow_marauder", "SNOW MARAUDER", "Starved Pass Drifter", "orc_rogue", false, false,
                94, 17, 9, 13, 56,
                EnumSet.of(DamageType.PIERCE, DamageType.EMBER),
                EnumSet.of(DamageType.BLUNT),
                3,
                List.of(new CombatTell(
                    CombatTell.VisualCue.EYES_AVERTED,
                    "Ration tags dangle torn from his belt; ribs hollow under a patched coat.",
                    "\"Granary's locked tight! Hand over whatever's in your bag!\"",
                    new WordOption[]{
                        new WordOption("\"Granary's opening once the weir lifts. Don't throw your life away in a snowdrift.\"", +2,
                            "\"...You mean that? Fine. Clear off before I change my mind.\"",
                            "The marauder lowers his club quietly.", null),
                        new WordOption("\"Take a breath—I'm not with the Keep.\"", +1,
                            "\"Could've fooled me...\"",
                            "He lowers his shoulders slightly.", null),
                        new WordOption("\"Try taking it off me.\"", -1,
                            "\"Freeze in the snow, then!\"",
                            "He charges furiously through the drifts!", null)
                    }
                ))
            );

            case "siege_remnant" -> new EnemyUnit(
                "siege_remnant", "FROZEN DESERTER", "Kalt Straggler", "skel_warrior", false, false,
                116, 19, 11, 14, 72,
                EnumSet.of(DamageType.BLUNT, DamageType.CHIME),
                EnumSet.of(DamageType.SLASH),
                3,
                List.of(new CombatTell(
                    CombatTell.VisualCue.GUARD_FLINCH,
                    "Frost coats his old 3rd Company shoulder plate; stance stiff from the wind.",
                    "\"Nobody leaves the watchyard without the three-dot seal!\"",
                    new WordOption[]{
                        new WordOption("\"Stand down, soldier. Kalt ended five winters ago.\"", +2,
                            "He blinks through the frost and lowers his battered blade.",
                            "He steps aside into the drifting snow.", null),
                        new WordOption("\"Go warm your hands by the barracks brazier.\"", +1,
                            "\"...Can't feel my toes anyway.\"",
                            "His grip softens on the hilt.", null),
                        new WordOption("\"Then hold the line if you can.\"", -1,
                            "\"Watch me!\"",
                            "He lunges through the sleet!", null)
                    }
                ))
            );

            default -> createEnemy("mire_scavenger");
        };
    }

    public static String pickWildEnemyId(world.MapId mapId) {
        return switch (mapId) {
            case LOWLAND_PIER  -> "mire_scavenger";
            case GORGE_BRIDGE  -> "gorge_prowler";
            case VEYR_GRANARY  -> "snow_marauder";
            case VEYR_BARRACKS -> "siege_remnant";
            default            -> "gorge_prowler";
        };
    }
}
