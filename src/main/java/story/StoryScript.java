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
 * Complete bilingual (EN / Natural Spoken TH) narrative script for THE LEDGER OF VEYR:
 *  - Grounded NPC dialogues across Acts I–IV (zero melodrama, zero stiff robot phrasing)
 *  - Character-authentic Thai voices matching each NPC's age, emotion, and background
 *  - Dynamic town reactions if Bram uses Force vs. Mercy
 *  - Multi-line Post-Battle dialogues (Mercy vs. Kill) + Butterfly-Effect Lore Talk tells
 */
public final class StoryScript {
    private StoryScript() {}

    private static String t(String en, String th) { return Loc.t(en, th); }

    public static List<DialogueNode> buildNpcDialogue(String npcId, Player p, StoryState st) {
        List<DialogueNode> lines = new ArrayList<>();
        boolean cold = p.isForceRoute();

        switch (npcId) {
            case "courier_npc" -> {
                lines.add(new DialogueNode(t("Frostbitten Courier", "คนส่งสารตัวแข็ง"),
                    t("Don't bother taking my boots off... fingers are already stiff. Here—catch this before I drop it in the river.",
                      "ไม่ต้องมาถอดบู๊ตให้ข้าหรอก... นิ้วมันชาจนขยับไม่ได้แล้ว เอ้านี่—รับไว้ที เดี๋ยวข้าทำหลุดมือตกน้ำซะก่อน"), "m_grunt"));
                lines.add(new DialogueNode(t("Bram", "บราม"),
                    t("(A black iron coin stamped with three tiny ink dots. Rule One: Close the road. Nobody south of the glacier should know that mark.)",
                      "(เหรียญเหล็กดำตอกจุดหมึกสามจุด... กฎข้อหนึ่ง: ปิดเส้นทาง ไม่ควรมีใครทางใต้ธารน้ำแข็งรู้จักสัญลักษณ์นี้)"), null));
                lines.add(new DialogueNode(t("Frostbitten Courier", "คนส่งสารตัวแข็ง"),
                    t("Veyr's frozen solid. Some pale kid up in the Keep locked the Frost-Weir with three iron ward keys. Your doctor woman—Hana—saw the coin at dawn and marched straight up the pass alone.",
                      "เวียร์โดนแช่แข็งตายทั้งเมืองแล้ว มีไอ้เด็กหน้าซีดอยู่บนป้อมล็อกเขื่อนผนึกเหมันต์ด้วยกุญแจสามดอก หมอผู้หญิงของเอ็ง—ฮานะน่ะ—พอเห็นเหรียญนี้ตอนเช้ามืดก็เดินดุ่มๆ ขึ้นเขาไปคนเดียวเลย"), "m_confirm"));
                lines.add(new DialogueNode(t("Frostbitten Courier", "คนส่งสารตัวแข็ง"),
                    t("Told me to keep my coat dry and stay off the ice. If you're going after her, take the extra fever-bark tonic she dropped by the pier.",
                      "แกกำชับให้ข้าทำตัวให้อุ่นแล้วห้ามเฉียดน้ำแข็ง ถ้าเอ็งจะตามขึ้นไป ก็เอาขวดยาต้มเปลือกหลิวสำรองที่แกวางทิ้งไว้ตรงท่าเรือติดตัวไปด้วยเหอะ"), "m_farewell",
                    null, null, false, true, false, false, false));
            }

            case "aldric" -> {
                int targetTier = st.resolvedBossCount() >= 3 ? 3 : (st.resolvedBossCount() >= 1 ? 2 : 1);
                if (targetTier > p.classTier) {
                    String curTitle = Loc.classTierTitle(p.playerClass, p.classTier, p.isForceRoute());
                    String nextTitle = Loc.classTierTitle(p.playerClass, targetTier, p.isForceRoute());
                    lines.add(new DialogueNode(t("Aldric (Old Ferryman)", "อัลดริก (คนแจวเรือเฒ่า)"),
                        t("Snow on your shoulders and iron grease under your nails again. Been up past the gorge, haven't you?",
                          "หิมะติดไหล่ คราบน้ำมันเหล็กเกาะซอกเล็บกลับมาอีกแล้ว... ขึ้นไปพ้นโกรกธารมาแล้วสินะเอ็ง"), "m_greet"));
                    lines.add(new DialogueNode(t("Aldric (Old Ferryman)", "อัลดริก (คนแจวเรือเฒ่า)"),
                        cold ? t("Hard jaw, quick wrist. You're falling right back into old Kalt habits. I won't preach—just keep your gear oiled.",
                                 "กรามแข็ง ข้อมือไว... เอ็งชักจะหลุดกลับไปติดสันดานเก่าตอนคาลท์แล้วนะ ข้าไม่เทศน์หรอก แค่เช็ดของให้มันลื่นมือไว้ก็พอ")
                             : t("Bruises on your forearms, yet you still look folk in the eye. Takes twice the nerve to hold still under a blade. Let's fit your kit.",
                                 "แขนช้ำม่วงไปหมดแต่ยังสบตาคนอื่นได้เต็มตา การยืนนิ่งๆ รับคมดาบมันต้องใจถึงกว่าการฟันตั้งสองเท่า มานี่—ข้าแต่งเครื่องมือให้ใหม่"),
                        "m_confirm"));
                    lines.add(new DialogueNode(t("Vocation Deepened", "เลื่อนขั้นสายอาชีพ"),
                        curTitle + " -> " + nextTitle + t(". New technique unlocked and stats raised.", " — ปลดล็อกทักษะใหม่และค่าพลังเพิ่มขึ้น!"),
                        "m_complete", null, null, true, false, true, false, false));
                } else {
                    lines.add(new DialogueNode(t("Aldric (Old Ferryman)", "อัลดริก (คนแจวเรือเฒ่า)"),
                        t("Hana left her clinic door unlatched before sunup. Check her porch bench if you haven't—she packed light.",
                          "ฮานะเปิดประตูคลินิกทิ้งไว้ไม่ได้ลงกลอนตั้งแต่ยังไม่สาง แวะเข้าไปดูโต๊ะยาแกก่อนสิ—แกจัดย่ามไปเบาหวิวเชียว"), "m_greet"));
                    lines.add(new DialogueNode(t("Aldric (Old Ferryman)", "อัลดริก (คนแจวเรือเฒ่า)"),
                        t("Pass road starts at the north signpost. Press Z or SPACE to travel—or X anytime for your Menu and Journal.",
                          "ทางขึ้นเขาอยู่ตรงป้ายทางเหนือ กด Z หรือ SPACE เดินทางได้เลย—ส่วนปุ่ม X เอาไว้เปิดเมนูกับสมุดบันทึกเมื่อไหร่ก็ได้"), "m_confirm",
                        null, null, true, false, false, false, false));
                }
            }

            case "voss_npc" -> {
                if (st.isBossResolved("voss")) {
                    if (st.bossOutcomes.get("voss") == StoryState.BossOutcome.SPARED) {
                        lines.add(new DialogueNode(t("Voss (Bridge Guard)", "วอสส์ (ยามเฝ้าสะพาน)"),
                            st.spokenMemories.contains("voss_coal")
                                ? t("Hands finally stopped shaking once you stepped off the crate. Granary gate's right up the switchback—Marta's scared out of her skin, so go easy.",
                                    "พอนายถอยออกจากลังถ่าน มือฉันก็เพิ่งหายสั่นนี่แหละ ลานยุ้งฉางอยู่เลยทางโค้งข้างบนไปนิดเดียว—มาร์ตากำลังขวัญเสียสุดๆ ใจเย็นกับแกหน่อยนะ")
                                : t("You've got Ward Key One. Granary yard's up the north road—watch your step on the shoveled cobbles.",
                                    "นายได้กุญแจดอกแรกไปแล้ว ลานยุ้งฉางอยู่ทางเหนือขึ้นไป ระวังลื่นบนหินที่มีหิมะละลายด้วยล่ะ"), "m_greet"));
                    } else {
                        lines.add(new DialogueNode(t("Frozen Gorge Bridge", "สะพานโกรกธารน้ำแข็ง"),
                            t("Voss's coal brazier sputters low beside an overturned crate of black coal. The pass north to Veyr Granary is open.",
                              "เตาถ่านของวอสส์มอดลงข้างลังถ่านหินดำที่ล้มคว่ำ เส้นทางขึ้นเหนือไปลานยุ้งฉางเวียร์เปิดออกแล้ว"), null));
                    }
                } else {
                    lines.add(new DialogueNode(t("Voss (Bridge Guard)", "วอสส์ (ยามเฝ้าสะพาน)"),
                        t("Bridge is closed! Rule One—nobody climbs into Veyr without a tally stamp!",
                          "สะพานปิดโว้ย! กฎข้อหนึ่ง—ห้ามใครหน้าไหนขึ้นไปเวียร์ถ้าไม่มีตราผ่านทาง!"), "m_shout"));
                    lines.add(new DialogueNode(t("Bram", "บราม"),
                        t("Lowland woman came up here at dawn carrying a healer's satchel. Dark hair, wool scarf. Did she cross?",
                          "มีผู้หญิงจากเมืองล่างสะพายย่ามยาขึ้นมาตอนเช้ามืด ผมดำ พันผ้าพันคอขนสัตว์ เธอข้ามไปหรือยัง"), "m_confirm"));
                    lines.add(new DialogueNode(t("Voss (Bridge Guard)", "วอสส์ (ยามเฝ้าสะพาน)"),
                        t("Turn around, ferryman! I've got orders—and you aren't coming near that stack behind me!",
                          "กลับไปซะไอ้คนแจวเรือ! กูทำตามคำสั่ง—แล้วก็อย่าสะเออะเข้ามาใกล้ของข้างหลังกูเด็ดขาด!"), "m_refusal"));
                    lines.add(new DialogueNode(t("Bram", "บราม"),
                        t("(Purple knuckles. Shivering in a thin vest. He isn't guarding the bridge for glory—he's standing between me and one dry crate of coal.)",
                          "(ข้อนิ้วม่วงคล้ำ เสื้อกั๊กบางเฉียบสั่นงกๆ เขาไม่ได้เฝ้าสะพานเพราะภักดีหรอก—เขากำลังขวางฉันกับลังถ่านหินแห้งข้างหลังต่างหาก)"),
                        null, null, "voss", false, false, false, false, false));
                }
            }

            case "veyr_villager" -> {
                boolean killedVoss = st.bossOutcomes.get("voss") == StoryState.BossOutcome.KILLED;
                if (killedVoss || cold) {
                    lines.add(new DialogueNode(t("Edith (Veyr Resident)", "อีดิธ (ชาวเมืองเวียร์)"),
                        t("Stay back from the door! Word already came up from the gorge—some butcher cut Voss down on the planks.",
                          "อย่าเข้ามาใกล้ประตูนะ! ข่าวจากสะพานขึ้นมาถึงนี่แล้ว—ไอ้คนฆ่าฟันที่ไหนไม่รู้ฟันวอสส์ร่วงคาแผ่นไม้!"), "f_refusal"));
                    lines.add(new DialogueNode(t("Edith (Veyr Resident)", "อีดิธ (ชาวเมืองเวียร์)"),
                        t("Take whatever grain Marta's locking up and leave the rest of us to freeze in peace.",
                          "อยากได้ข้าวในยุ้งฉางก็ไปเอาจากมาร์ตาเหอะ ปล่อยพวกเราหนาวตายอยู่เงียบๆ ไปเถอะนะ"), "f_farewell"));
                } else {
                    lines.add(new DialogueNode(t("Edith (Veyr Resident)", "อีดิธ (ชาวเมืองเวียร์)"),
                        t("You're the quiet lowland man Voss let across? Thank God—thought the kid in the Keep sent more soldiers.",
                          "เดี๋ยวนะ... นี่คุณคือคนเมืองล่างที่วอสส์ยอมปล่อยข้ามสะพานมาใช่ไหม? โธ่ ค่อยยังชั่ว... นึกว่าเด็กบนป้อมส่งทหารลงมาเพิ่มซะอีก"), "f_greet"));
                    lines.add(new DialogueNode(t("Edith (Veyr Resident)", "อีดิธ (ชาวเมืองเวียร์)"),
                        t("Don't hate Marta for locking the granary. Her little girl's burning with fever up in the hayloft, and the commander promised medicine only if she enforces Rule Two.",
                          "อย่าไปโกรธมาร์ตาที่ล็อกยุ้งฉางเลยนะ ลูกสาวตัวนิดเดียวของแกไข้ขึ้นสูงอยู่บนโรงฟาง แล้วผู้บัญชาการมันยื่นคำขาดว่าจะส่งยามาให้ก็ต่อเมื่อแกยอมทำตามกฎข้อสองเท่านั้น"), "f_confirm"));
                }
            }

            case "ration_lookout" -> {
                if (st.defeatedRoaming.contains("ration_lookout")) {
                    lines.add(new DialogueNode(t("Shoveled Alley", "ตรอกหิมะ"),
                        t("An overturned ration slate chalked with three ink dots lies buried in wet snow.",
                          "กระดานชนวนปันส่วนอาหารที่มีรอยชอล์กสามจุดคว่ำจมอยู่ในหิมะเปียก"), null));
                } else {
                    lines.add(new DialogueNode(t("Ration Lookout", "ยามตรวจเสบียง"),
                        t("No firewood stamps after midday! Back off the granary lane!",
                          "เลยเที่ยงแล้วงดแจกฟืนเว้ย! ถอยออกไปจากทางเข้ายุ้งฉางเดี๋ยวนี้!"), "m_shout",
                        null, "ration_lookout", false, false, false, false, false));
                }
            }

            case "marta_npc" -> {
                if (st.isBossResolved("marta")) {
                    if (st.bossOutcomes.get("marta") == StoryState.BossOutcome.SPARED) {
                        lines.add(new DialogueNode(t("Marta (Granary Warden)", "มาร์ตา (ผู้คุมยุ้งฉาง)"),
                            st.spokenMemories.contains("marta_tonic")
                                ? t("Her fever broke an hour after you gave me Hana's bark tonic. She's sleeping warm under the blankets now. Take this spare salve for the barracks—Dain's been drinking since dawn.",
                                    "หลังได้ยาเปลือกไม้ของฮานะไปชั่วโมงเดียว ไข้แกก็ลดแล้วล่ะ ตอนนี้ห่มผ้าหลับปุ๋ยอยู่ข้างบน เอาขวดยาสำรองนี่ติดตัวไปค่ายทหารด้วยนะ—เดนมันซดเหล้ามาตั้งแต่เช้ามืดแล้ว")
                                : t("You've got Ward Key Two. Barracks yard is east up the stone steps. Don't let Dain bait you into swinging.",
                                    "คุณได้กุญแจดอกที่สองไปแล้ว ค่ายทหารอยู่ทางตะวันออกขึ้นบันไดหินไป อย่าหลงกลให้เดนมันยั่วจนชักดาบเชียวล่ะ"), "f_confirm",
                            null, null, false, true, false, false, false));
                    } else {
                        lines.add(new DialogueNode(t("Granary Steps", "บันไดยุ้งฉาง"),
                            t("Grain sacks sit torn open in the snow. From somewhere high in the hayloft, a thin feverish cough echoes.",
                              "กระสอบข้าวขาดวิ่นเกลื่อนหิมะ จากข้างบนโรงฟางมีเสียงเด็กไอแห้งๆ แผ่วเบาดังลอดลงมา"), null));
                    }
                } else {
                    String opener = (st.bossOutcomes.get("voss") == StoryState.BossOutcome.KILLED)
                        ? t("Keep your hand off that coat! I heard what you did to Voss on the bridge!",
                            "เอามือออกห่างจากเสื้อโค้ตเดี๋ยวนี้นะ! ฉันได้ยินหมดแล้วว่าแกทำอะไรกับวอสส์ไว้บนสะพาน!")
                        : t("Granary's sealed by Rule Two—starve the loud, feed the loyal. No outsiders inside.",
                            "ยุ้งฉางปิดตามกฎข้อสอง—อดอาหารคนโวยวาย เลี้ยงคนเชื่อฟัง คนนอกห้ามเข้าเด็ดขาด!");
                    lines.add(new DialogueNode(t("Marta (Granary Warden)", "มาร์ตา (ผู้คุมยุ้งฉาง)"), opener, "f_refusal"));
                    lines.add(new DialogueNode(t("Bram", "บราม"),
                        t("I'm not here for your flour, Marta. I need the second ward key—and I'm looking for a lowland healer who came through this morning.",
                          "ฉันไม่ได้มาแย่งแป้งเธอ มาร์ตา ฉันแค่ต้องใช้กุญแจผนึกดอกที่สอง—แล้วก็กำลังตามหาหมอผู้หญิงจากเมืองล่างที่เดินผ่านมาเมื่อเช้า"), "m_confirm"));
                    lines.add(new DialogueNode(t("Marta (Granary Warden)", "มาร์ตา (ผู้คุมยุ้งฉาง)"),
                        t("Doctor woman went straight up toward the Keep. And if I hand over this key, the commander cuts off my medicine delivery—so step back!",
                          "แม่หมอคนนั้นเดินดิ่งขึ้นป้อมไปแล้ว! แล้วถ้าฉันยกกุญแจนี้ให้แก ผู้บัญชาการมันก็จะตัดยารักษาของฉันทิ้งทันที—เพราะงั้นถอยออกไป!"),
                        "f_shout", null, "marta", false, false, false, false, false));
                }
            }

            case "kalt_deserter" -> {
                if (st.defeatedRoaming.contains("kalt_deserter")) {
                    lines.add(new DialogueNode(t("Cold Watchpost", "ป้อมยามหนาว"),
                        t("An empty tin cup and a rusted iron buckle half-buried in the courtyard snow.",
                          "แก้วดีบุกเปล่ากับหัวเข็มขัดเหล็กขึ้นสนิมจมอยู่ครึ่งอันในหิมะกลางลาน"), null));
                } else {
                    lines.add(new DialogueNode(t("Kalt Deserter", "ทหารหนีทัพคาลท์"),
                        t("Rule Three says cowards hold the gate! Better you bleed than me!",
                          "กฎข้อสามบอกว่าคนขี้ขลาดต้องเฝ้าประตู! แกเลือดออกยังดีกว่ากูตายเองโว้ย!"), "m_grunt",
                        null, "kalt_deserter", false, false, false, false, false));
                }
            }

            case "dain_npc" -> {
                if (st.isBossResolved("dain")) {
                    if (st.bossOutcomes.get("dain") == StoryState.BossOutcome.SPARED) {
                        lines.add(new DialogueNode(t("Capt. Dain", "กัปตันเดน"),
                            t("Hands still steady, even after five winters on a river rope. Keep gate's right behind me, Bram.",
                              "มือยังนิ่งเหมือนเดิมเลยนะมึง ขนาดไปจับเชือกเรือมาตั้งห้าปี ประตูป้อมอยู่ข้างหลังกูนี่แหละ บราม"), "m_confirm"));
                        lines.add(new DialogueNode(t("Capt. Dain", "กัปตันเดน"),
                            t("And listen—the boy up there isn't screaming or foaming at the mouth. He's cold, sleepless, and quoting your old notebook word for word. That's the scariest part.",
                              "ฟังกูนะ—ไอ้เด็กข้างบนมันไม่ได้คลั่งกรี๊ดน้ำลายฟูมปากหรอก แม่งเย็นเฉียบ ไม่ยอมนอน แล้วนั่งท่องสมุดเก่าของมึงเป๊ะทุกคำ... นั่นแหละที่น่ากลัวเหี้ยๆ"), "m_farewell"));
                    } else {
                        lines.add(new DialogueNode(t("Barracks Gate", "ประตูค่ายทหาร"),
                            t("Dain's iron ward key and a half-empty flask rest in the trampled snow. The path to Veyr Keep stands unbarred.",
                              "กุญแจผนึกของเดนกับกระติกเหล้าเหลือครึ่งขวดตกอยู่บนหิมะที่ถูกย่ำ ทางสู่ป้อมปราการเวียร์เปิดโล่งแล้ว"), null));
                    }
                } else {
                    String opener = st.spokenMemories.contains("marta_tonic")
                        ? t("Heard someone gave Marta fever-bark instead of breaking her door. Didn't figure that'd be you—till I saw those scarred knuckles.",
                            "ได้ยินว่ามีคนเอายาลดไข้ให้มาร์ตาแทนที่จะพังประตูยุ้งฉาง ไม่นึกเลยว่าจะเป็นมึง—จนเห็นรอยแผลเป็นตรงสันหมัดนั่นแหละ")
                        : t("Hold it right there. Wait... I know that walk. And I know those rope-scarred knuckles.",
                            "เฮ้ย หยุดตรงนั้นก่อน... เดี๋ยวนะ กูจำท่าเดินแบบนั้นได้ แล้วก็จำรอยเชือกบาดบนสันหมัดคู่นั้นได้ด้วย");
                    lines.add(new DialogueNode(t("Capt. Dain (Barracks Warden)", "กัปตันเดน (ผู้คุมค่ายทหาร)"), opener, "m_greet"));
                    lines.add(new DialogueNode(t("Bram", "บราม"),
                        t("Dain. You were third sergeant at Kalt's east gate. What are you doing locking down a mountain town?",
                          "เดน... นายเคยเป็นจ่ากองสามตรงประตูตะวันออกของคาลท์ มาทำอะไรปิดล้อมเมืองบนเขานี่"), "m_confirm"));
                    lines.add(new DialogueNode(t("Capt. Dain (Barracks Warden)", "กัปตันเดน (ผู้คุมค่ายทหาร)"),
                        t("Obeying Rule Three—'Make cowards guard the door.' Funny thing, Bram... the commander running this whole siege isn't some northern warlord.",
                          "ทำตามกฎข้อสามไง—'เอาคนขี้ขลาดมาเฝ้าประตู' เหี้ยเอ๊ย ตลกดีเนอะบราม... ไอ้คนสั่งปิดเมืองทั้งหุบเขาน่ะ ไม่ใช่ขุนศึกหน้าไหนจากแดนเหนือหรอก"), "m_refusal"));
                    lines.add(new DialogueNode(t("Capt. Dain (Barracks Warden)", "กัปตันเดน (ผู้คุมค่ายทหาร)"),
                        t("It's the dead Kalt captain's boy. Seventeen years old, quoting the notebook you dropped in the mud line by line. Go on—draw steel and put an old dog down.",
                          "แม่งคือลูกชายของนายกองคาลท์ที่ตายคืนนั้น อายุเพิ่งสิบเจ็ด แต่ท่องสมุดแผนศึกเวรๆ ที่มึงทำตกไว้ในโคลนเป๊ะทุกบรรทัด เอาดิ—ชักดาบออกมาจบๆ เรื่องหมาแก่ตัวนี้ซะที ไอ้สัส!"),
                        "m_shout", null, "dain", false, false, false, false, false));
                }
            }

            case "hana_keep" -> {
                st.spokeToHanaInKeep = true;
                lines.add(new DialogueNode(t("Hana (Lowland Doctor)", "ฮานะ (หมอเมืองล่าง)"),
                    t("Honestly, Bram. I leave for twelve hours and you climb a glacier with your old sword tucked under your coat. Let me see your hands.",
                      "ให้ตายสิบราม ฉันไม่อยู่แค่ครึ่งวัน นายก็แบกดาบเก่าซ่อนใต้เสื้อปีนธารน้ำแข็งตามขึ้นมาเลยเนี่ยนะ... ยื่นมือมาดูหน่อยสิ"), "f_greet"));
                lines.add(new DialogueNode(t("Bram", "บราม"),
                    t("Are you hurt? He locked you behind iron bars in the cold.",
                      "เจ็บตรงไหนหรือเปล่า เขาขังเธอไว้หลังลูกกรงเหล็กกลางอากาศหนาวขนาดนี้"), "m_confirm"));
                lines.add(new DialogueNode(t("Hana (Lowland Doctor)", "ฮานะ (หมอเมืองล่าง)"),
                    t("He wouldn't touch a healer—even brought me two wool blankets before turning the bolt. He's seventeen, half-starved for sleep, and reciting your old siege rules like scripture.",
                      "เขาไม่กล้าแตะตัวหมอหรอก—ก่อนลงกลอนยังหอบผ้าห่มขนสัตว์มาให้ตั้งสองผืนแน่ะ เด็กอายุแค่สิบเจ็ด อดนอนจนขอบตาดำ แล้วก็เอาแต่ท่องกฎล้อมเมืองเก่าของนายเหมือนคัมภีร์ศักดิ์สิทธิ์"), "f_confirm"));
                lines.add(new DialogueNode(t("Hana (Lowland Doctor)", "ฮานะ (หมอเมืองล่าง)"),
                    t("Stop hiding behind that ferryman guilt, Bram. Leaving a twelve-year-old alive beside his dead father with a siege manual on the floor wasn't mercy—it was running away.",
                      "พอเถอะบราม เลิกเอาคราบคนแจวเรือมาหลบหลังความรู้สึกผิดได้แล้ว ทิ้งเด็กสิบสองขวบไว้ข้างศพพ่อพร้อมสมุดแผนศึกตกอยู่บนพื้น มันไม่เรียกว่าเมตตาหรอก—นั่นมันวิ่งหนีชัดๆ"), "f_refusal"));
                lines.add(new DialogueNode(t("Hana (Lowland Doctor)", "ฮานะ (หมอเมืองล่าง)"),
                    t("Soren isn't hunting blind revenge. He's trying to pass your test. Walk across the hall and sit at his table—and don't lie to him.",
                      "โซเรนไม่ได้แค้นแบบคนเสียสติหรอก เขากำลังพยายามสอบให้ผ่านบททดสอบของนายอยู่ เดินข้ามโถงไปนั่งคุยกับเขาที่โต๊ะซะ—แล้วห้ามโกหกเขาเด็ดขาดนะ"), "f_farewell",
                    null, null, true, true, false, false, false));
            }

            case "soren_warroom" -> {
                st.spokeToSorenInKeep = true;
                lines.add(new DialogueNode(t("Soren (Commander)", "โซเรน (ผู้บัญชาการ)"),
                    t("Three iron ward keys. You came up faster than the ledger estimated—though you always were neat about timing, Ledger.",
                      "กุญแจผนึกครบสามดอก... ขึ้นมาถึงเร็วกว่าที่ผมคำนวณไว้เยอะเลยนะ สมกับเป็น 'เดอะเล็ดเจอร์' ที่ไม่เคยพลาดเรื่องเวลา"), "m_greet"));
                lines.add(new DialogueNode(t("Bram", "บราม"),
                    t("You moved the wooden vanguard markers two inches north. Royal scouts are already past the lowland bend.",
                      "นายขยับหมากทัพหน้าขึ้นเหนือไปสองนิ้ว หน่วยลาดตระเวนทัพหลวงพ้นโค้งน้ำเมืองล่างมาแล้วสินะ"), "m_confirm"));
                lines.add(new DialogueNode(t("Soren (Commander)", "โซเรน (ผู้บัญชาการ)"),
                    t("Good. You haven't lost your eyes. Eight hundred royal spears marching up the pass before dusk—and a valley town sealed solid under ten feet of frost.",
                      "ดี ตาคุณยังไม่ทื่อลง หอกทัพหลวงแปดร้อยเล่มกำลังเดินทัพขึ้นมาถึงช่องเขาก่อนพลบค่ำ—ส่วนเมืองในหุบเขาก็ถูกผนึกตายใต้น้ำแข็งหนาสิบฟุต"), "m_confirm"));
                lines.add(new DialogueNode(t("Soren (Commander)", "โซเรน (ผู้บัญชาการ)"),
                    cold ? t("Word reached the Keep about the blood you left behind on the stairs. My father died believing men like you had limits. You just proved your own notebook right.",
                             "ข่าวรอยเลือดที่คุณทิ้งไว้ตามขั้นบันไดขึ้นมาถึงป้อมแล้ว พ่อผมตายโดยเชื่อว่าคนอย่างคุณยังมีขีดจำกัด... คุณเพิ่งพิสูจน์เองว่าสมุดของคุณมันถูกทุกบรรทัด")
                         : t("You kept your hands open on the way up. Interesting move. Let's see how long patience holds when the Frost-Weir drops.",
                             "คุณแบมือเปล่าเดินขึ้นมาตลอดทางเลยนะ... หมากตานี้น่าสนใจดี มาดูกันว่าความอดทนจะยืนระยะได้แค่ไหน ตอนที่เขื่อนผนึกเหมันต์ถล่มลงมา"),
                    "m_refusal"));
                lines.add(new DialogueNode(t("Soren (Commander)", "โซเรน (ผู้บัญชาการ)"),
                    t("When those horns sound, I drop the sluice—burying the vanguard, Veyr, and myself under glacier ice. Because in your notebook, there is no exit except mutual ruin. Meet me on the Sluice Bridge.",
                      "ทันทีที่เสียงแตรดังขึ้น ผมจะปล่อยเขื่อนเหมันต์—ฝังทั้งทัพหลวง เมืองเวียร์ และตัวผมเองไว้ใต้ธารน้ำแข็ง เพราะในสมุดของคุณ มันไม่มีทางออกอื่นนอกจากพินาศไปด้วยกัน เจอกันที่สะพานเขื่อนเหมันต์"),
                    "m_farewell", null, null, false, false, false, true, false));
            }

            case "soren_final" -> {
                if (st.isBossResolved("soren")) {
                    lines.add(new DialogueNode(t("The Sluice Bridge", "สะพานเขื่อนเหมันต์"),
                        t("Wind rattles the frozen winch chains above the gorge. The valley holds its breath.",
                          "ลมหนาวพัดโซ่กว้านน้ำแข็งสั่นสะท้านเหนือหุบเขา ทั้งหุบเขาราวกับกลั้นลมหายใจ"), null,
                        null, null, false, false, false, false, true));
                } else if (cold) {
                    lines.add(new DialogueNode(t("Soren (The Ledger's Heir)", "โซเรน (ทายาทสมุดบัญชี)"),
                        t("Royal horns in the gorge, snow on your collar, and steel already loose under your coat. Every line in your book came true.",
                          "เสียงแตรทัพหลวงดังในหุบเขา หิมะเกาะปกเสื้อ และคมเหล็กที่พร้อมชักใต้เสื้อโค้ต... ทุกบรรทัดในสมุดของคุณเป็นจริงหมดเลยนะ"), "m_shout"));
                    lines.add(new DialogueNode(t("Soren (The Ledger's Heir)", "โซเรน (ทายาทสมุดบัญชี)"),
                        t("Draw, Ledger. Show me whether you still remember your own chapters.",
                          "ชักดาบออกมา เดอะเล็ดเจอร์ ทำให้ผมดูหน่อยว่าคุณยังจำบทเรียนของตัวเองได้มั้ย"), "m_refusal",
                        null, "soren", false, false, false, false, false));
                } else {
                    String butterflyNote = st.sparedWardens() >= 2
                        ? t("Voss kept his coal. Marta's child broke her fever. Even Dain stayed on his feet. You're trying to rewrite your own rules in the snow.",
                            "วอสส์ยังเก็บถ่านไว้ได้ ลูกของมาร์ตาไข้ลดลงแล้ว แม้แต่เดนก็ยังไม่ตาย... คุณกำลังพยายามเขียนกฎของตัวเองขึ้นมาใหม่กลางหิมะงั้นเหรอ")
                        : t("Five winters since Kalt. Five winters I memorized every margin note you left beside my father's body.",
                            "ห้าฤดูหนาวจากคาลท์ ห้าปีเต็มที่ผมนั่งท่องทุกโน้ตข้างขอบกระดาษที่คุณทำตกไว้ข้างศพพ่อ");
                    lines.add(new DialogueNode(t("Soren (The Ledger's Heir)", "โซเรน (ทายาทสมุดบัญชี)"), butterflyNote, "m_greet"));
                    lines.add(new DialogueNode(t("Soren (The Ledger's Heir)", "โซเรน (ทายาทสมุดบัญชี)"),
                        t("Before we finish this—tell me what was on the final page you ripped out in Kalt. What master rule lets someone walk away clean?",
                          "ก่อนเราจะจบเรื่องนี้—บอกผมมาว่าหน้าสุดท้ายที่คุณฉีกทิ้งที่คาลท์เขียนว่าอะไร มีสุดยอดกฎข้อไหนที่ทำให้คนอย่างคุณเดินหนีออกมาได้แบบมือสะอาด?"),
                        "m_refusal",
                        new String[]{
                            t("01  \"There was no master rule, Soren. The last page was blank—I ran because I couldn't stomach myself.\"",
                              "01  \"ไม่มีกฎลับอะไรหรอก โซเรน หน้าสุดท้ายมันว่างเปล่า—ฉันวิ่งหนีเพราะรับตัวเองไม่ได้ต่างหาก\""),
                            t("02  \"Put the sword down first. None of that matters if we freeze this town.\"",
                              "02  \"วางดาบลงก่อนเถอะ เรื่องพวกนั้นมันไม่มีความหมายหรอกถ้าเราปล่อยให้เมืองนี้แข็งตาย\"")
                        },
                        "soren", false, false, false, false, false));
                }
            }

            case "pier_angler" -> {
                lines.add(new DialogueNode(t("Garrick (River Angler)", "การ์ริก (คนตกปลา)"),
                    t("Water's running cold off the glacier early this year. Saw marsh scavengers creeping in the tall grass along the east bank.",
                      "ปีนี้น้ำละลายจากธารน้ำแข็งลงมาเย็นไวชะมัด เมื่อกี้ยังเห็นพวกโจรลุ่มน้ำแอบซุ่มอยู่ในพงหญ้าสูงริมตลิ่งฝั่งตะวันออกอยู่เลย"), "m_greet"));
                lines.add(new DialogueNode(t("Garrick (River Angler)", "การ์ริก (คนตกปลา)"),
                    t("Good place to warm up your hands and earn experience before you climb up to Veyr's bridge—just stay on the cobbles if you want peace.",
                      "เหมาะไว้วอร์มมือเก็บเลเวลก่อนขึ้นไปลุยสะพานเวียร์ดีนะ—แต่ถ้าอยากเดินสบายๆ ก็อยู่แค่บนทางหินปูพอ"), "m_confirm"));
            }

            case "pier_peddler" -> {
                lines.add(new DialogueNode(t("Nora (Market Stall)", "โนรา (แม่ค้าลานตลาด)"),
                    t("Hana stopped by my stall at first light asking for dried fever-bark. Didn't buy a single bandage.",
                      "อ้าว พ่อคุณ~ แม่หมอฮานะเพิ่งแวะมาเหมาเปลือกหลิวลดไข้ตั้งแต่ฟ้ายังไม่สางเลยจ้า แปลกตรงที่ไม่แตะผ้าพันแผลสักม้วนเดียว... ทรงนี้เริ่ดอยู่นะ แปลว่าแกไม่ได้ขึ้นเขาไปตีกับใครหรอก"), "f_greet"));
                lines.add(new DialogueNode(t("Nora (Market Stall)", "โนรา (แม่ค้าลานตลาด)"),
                    t("If you need breath before heading north, touch the open Ledger stone right beside the town square—it rests your wounds and records your journey.",
                      "เอ้อ ก่อนขึ้นเหนือแวะแตะแท่นสมุดบันทึกตรงลานกลางหมู่บ้านก่อนนะจ๊ะ เจ๊บอกเลยว่าเริ่ด—พักแผลหายเกลี้ยงแถมเซฟทางไว้ได้ด้วย"), "f_confirm"));
            }

            case "tavern_barkeep" -> {
                lines.add(new DialogueNode(t("Rowan (Driftwood Barkeep)", "โรแวน (เจ้าของโรงเตี๊ยม)"),
                    t("Quiet morning, Bram. Kept the hearth banked since dawn—that mountain draft's already creeping downriver.",
                      "เช้านี้เงียบดีนะบราม ข้าสุมไฟรอไว้ตั้งแต่เช้ามืดแล้ว ลมหนาวจากเขามันเริ่มไล่ตามน้ำลงมาถึงท่าน้ำแล้วเนี่ย"), "m_greet"));
                lines.add(new DialogueNode(t("Rowan (Driftwood Barkeep)", "โรแวน (เจ้าของโรงเตี๊ยม)"),
                    cold ? t("Your eyes look different today, ferryman. Hard as river slate. Have some warm broth before you head back into that cold.",
                             "วันนี้แววตาเอ็งเปลี่ยนไปนะพ่อคนเรือ แข็งเย็นอย่างกับหินแม่น้ำ ซดซุปร้อนๆ สักชามก่อนกลับออกไปลุยหนาวเถอะ")
                         : t("Hana ran past my window an hour ago with her wool scarf half-tied. Sit a minute and catch your breath—stew's on the house.",
                             "เมื่อชั่วโมงก่อนฮานะเพิ่งวิ่งผ่านหน้าต่างร้านไปทั้งที่ผ้าพันคอยังพันไม่เสร็จ นั่งพักหายใจสักครู่ก่อนสิ—สตูว์ชามนี้ข้าเลี้ยงเอง"),
                    "m_confirm", null, null, true, false, false, false, false));
            }

            case "tavern_trader" -> {
                lines.add(new DialogueNode(t("Henrik (Alpine Trader)", "เฮนริก (พ่อค้าทางเขา)"),
                    t("Made it down from Veyr with my cart half-empty just before the gorge froze solid. That kid up in the Keep isn't yelling or burning houses—he's rationing everything by the book.",
                      "เกือบเข็นเกวียนหนีลงมาจากเวียร์ไม่ทันก่อนโกรกธารจะเป็นน้ำแข็งว่ะ ไอ้เด็กข้างบนป้อมมันไม่ได้อาละวาดเผาบ้านใครนะ แต่มันคำนวณปันส่วนทุกอย่างเป๊ะตามตำรา... โคตรน่าขนลุกเลย"), "m_greet"));
                lines.add(new DialogueNode(t("Henrik (Alpine Trader)", "เฮนริก (พ่อค้าทางเขา)"),
                    t("Heard him hammer an iron spike with three ink dots straight into the bridge timber. Even Voss looked terrified guarding his last crate of dry coal.",
                      "ได้ยินว่ามันตอกหมุดเหล็กมีจุดหมึกสามจุดลงเสาสะพานเลยนะ แม้แต่วอสส์ยังหน้าซีดสั่นงกๆ ยืนกอดลังถ่านหินแห้งลังสุดท้ายอยู่เลย"), "m_confirm"));
            }

            case "tavern_bargeman" -> {
                lines.add(new DialogueNode(t("Orin (River Bargeman)", "อริน (คนเรือลุ่มน้ำ)"),
                    t("Five winters watching you mend ferry locks without raising your voice once, Bram. Funny how fast old iron finds a man.",
                      "ห้าปีเต็มที่เห็นเอ็งซ่อมประตูน้ำเงียบๆ ไม่เคยขึ้นเสียงกับใครสักคำ... แม่งเอ๊ย กลิ่นเหล็กเก่านี่มันตามคนไวฉิบหายเลยว่ะบราม"), "m_greet"));
                lines.add(new DialogueNode(t("Orin (River Bargeman)", "อริน (คนเรือลุ่มน้ำ)"),
                    t("If you want to shake the rust off before crossing the gorge, scavengers have been hiding out in the lush tall grass past the east lane.",
                      "ถ้าอยากยืดเส้นยืดสายไล่สนิมก่อนข้ามสะพานโกรกธาร พวกโจรลุ่มน้ำมันซุ่มกันอยู่ในพงหญ้าสูงเลยตรอกตะวันออกไปนั่นแหละ"), "m_confirm"));
            }

            case "clinic_patient" -> {
                lines.add(new DialogueNode(t("Old Willem (Recovering Patient)", "ตาวิลเล็ม (คนไข้พักฟื้น)"),
                    t("Bram? Thank goodness... Hana left before sunrise after that frostbitten courier knocked on the shutters.",
                      "บรามเหรอเอ็ง? โธ่ ค่อยยังชั่วหน่อย... แม่หมอฮานะรีบออกไปตั้งแต่ยังไม่สาง หลังคนส่งสารตัวแข็งมาเคาะหน้าต่าง"), "m_greet"));
                lines.add(new DialogueNode(t("Old Willem (Recovering Patient)", "ตาวิลเล็ม (คนไข้พักฟื้น)"),
                    t("Look on her desk over there. She grabbed her fever-bark and sedatives, left every single roll of bandages behind, and whispered your name once before shutting the door.",
                      "ลองไปดูที่โต๊ะยาแกสิ แกคว้าไปแค่เปลือกหลิวลดไข้กับยาระงับประสาท ทิ้งผ้าพันแผลไว้ครบทุกม้วน แล้วพึมพำชื่อเอ็งเบาๆ ทีหนึ่งก่อนปิดประตูออกไป"), "m_confirm"));
            }

            case "veyr_shoveler" -> {
                boolean killedVoss = st.bossOutcomes.get("voss") == StoryState.BossOutcome.KILLED;
                lines.add(new DialogueNode(t("Tomasz (Veyr Townsperson)", "โทมัสซ์ (ชาวเมืองเวียร์)"),
                    killedVoss || cold
                        ? t("Keep walking, lowlander. Half the square heard what happened on the bridge—nobody wants trouble on these steps.",
                            "รีบเดินผ่านไปเลยนะคนเมืองล่าง คนครึ่งจัตุรัสรู้หมดแล้วว่าเกิดอะไรขึ้นบนสะพาน—ไม่มีใครอยากมีเรื่องแถวนี้หรอก")
                        : t("Been shoveling these stone steps since dawn just to keep the granary lane open. Watch the deep snow-brush along the edges—starved marauders hide out there.",
                            "โกยหิมะบนบันไดหินมาตั้งแต่เช้ามืดเพื่อเปิดทางไปยุ้งฉาง ระวังพุ่มหิมะลึกๆ ริมขอบลานด้วยล่ะ—พวกโจรอดโซชอบแอบซุ่มอยู่แถวนั้น"),
                    killedVoss || cold ? "m_refusal" : "m_greet"));
            }

            default -> lines.add(new DialogueNode(t("Veyr Resident", "ชาวเมืองเวียร์"),
                t("Wind's picking up off the weir. Keep your coat buttoned.", "ลมจากประตูน้ำพัดแรงขึ้นแล้ว ติดกระดุมเสื้อให้แน่นล่ะ"), "m_greet"));
        }
        return lines;
    }

    /**
     * Immersive Multi-Line Post-Battle Dialogue whenever ANY enemy or boss loses (Mercy OR Kill).
     */
    public static List<DialogueNode> buildPostBattleDialogue(String enemyId, boolean spared, int xp, boolean leveled, Player p, StoryState st) {
        List<DialogueNode> lines = new ArrayList<>();
        String xpTag = " (+" + xp + " EXP" + (leveled ? t(" · Level Up -> Lv.", " · เลเวลอัป -> Lv.") + p.stats.level + "!" : "") + ")";

        switch (enemyId) {
            case "voss" -> {
                if (spared) {
                    lines.add(new DialogueNode(t("Voss (Bridge Guard)", "วอสส์ (ยามเฝ้าสะพาน)"),
                        t("Voss sets the halberd butt down against the timber rail and blows warmth into his split knuckles.",
                          "วอสส์วางด้ามง้าวพิงราวสะพานไม้ แล้วเป่าลมร้อนใส่ข้อนิ้วที่แตกจากความหนาว"), "m_confirm"));
                    lines.add(new DialogueNode(t("Voss (Bridge Guard)", "วอสส์ (ยามเฝ้าสะพาน)"),
                        st.spokenMemories.contains("voss_coal")
                            ? t("\"...Nobody up here asked if my kids had coal left. Just shouted rules. Here—take Iron Ward Key One.\"",
                                "\"...ไม่เคยมีใครข้างบนนี้ถามสักคำว่าลูกฉันมีถ่านผิงไฟมั้ย มีแต่ตะโกนสั่งกฎเหี้ยๆ นั่น เอานี่—กุญแจผนึกดอกแรก เอาไปเหอะ\"")
                            : t("\"You could've snapped my wrist in two seconds and didn't. Take Ward Key One, ferryman.\"",
                                "\"นายหักข้อมือฉันได้ในสองวินาทีด้วยซ้ำ แต่ก็ไม่ทำ เอากุญแจผนึกดอกแรกไปเถอะ พ่อคนเรือ\""), "m_greet"));
                    lines.add(new DialogueNode(t("Voss (Bridge Guard)", "วอสส์ (ยามเฝ้าสะพาน)"),
                        t("\"Veyr's granary is up the switchback. Go easy on Marta—she's not a soldier, she's just terrified for her girl.\"",
                          "\"ยุ้งฉางเวียร์อยู่ขึ้นทางโค้งไปข้างบน ใจเย็นกับมาร์ตาหน่อยนะ—แกไม่ใช่ทหาร แค่เป็นแม่ที่ขวัญเสียเพราะลูกสาวป่วย\""), "m_farewell"));
                    lines.add(new DialogueNode(t("Frozen Gorge Bridge", "สะพานโกรกธารน้ำแข็ง"),
                        t("Obtained Iron Ward Key #1. The pass north to Veyr Granary Yard is open.",
                          "ได้รับกุญแจผนึกดอกที่ 1 เส้นทางขึ้นเหนือสู่ลานยุ้งฉางเวียร์เปิดออกแล้ว") + xpTag, null));
                } else {
                    lines.add(new DialogueNode(t("Voss (Bridge Guard)", "วอสส์ (ยามเฝ้าสะพาน)"),
                        t("\"...Don't... touch the coal crate... my wife's stove went out yesterday...\"",
                          "\"...อย่า... ยุ่งกับลังถ่านกู... เตาเมียกูดับ... ตั้งแต่เมื่อวานแล้ว...\""), "m_death"));
                    lines.add(new DialogueNode(t("Bram", "บราม"),
                        t("Bram pulls the cold iron Ward Key off Voss's belt. His hands don't even shake—muscle memory doing clean, ugly work.",
                          "บรามปลดกุญแจเหล็กเย็นเฉียบออกจากเข็มขัดของวอสส์ มือของเขาไม่สั่นเลยสักนิด—ความจำของกล้ามเนื้อทำงานได้สะอาดและน่าเกลียดเหมือนเดิม"), null));
                    lines.add(new DialogueNode(t("Frozen Gorge Bridge", "สะพานโกรกธารน้ำแข็ง"),
                        t("Obtained Iron Ward Key #1. Word of bloodshed travels fast up the mountain.",
                          "ได้รับกุญแจผนึกดอกที่ 1 ข่าวการนองเลือดกำลังแพร่ขึ้นเขาไปอย่างรวดเร็ว") + xpTag, null));
                }
            }

            case "ration_lookout" -> {
                if (spared) {
                    lines.add(new DialogueNode(t("Ration Lookout", "ยามตรวจเสบียง"),
                        t("He lowers his club and pulls his wool collar over his chin. \"Fine—pass. I'm freezing out here for half a loaf a day anyway.\"",
                          "เขาลดกระบองลงแล้วดึงปกเสื้อปิดคาง \"เออ ผ่านไปเหอะ แม่งยืนหนาวแข็งแลกขนมปังวันละครึ่งก้อน ไม่คุ้มชิบหาย\""), "m_confirm"));
                    lines.add(new DialogueNode(t("Veyr Granary Yard", "ลานยุ้งฉางเวียร์"),
                        t("The lookout steps back into the doorway and lets you pass.", "ยามตรวจเสบียงถอยหลบเข้าซอกประตูปล่อยให้ผ่านไป") + xpTag, null));
                } else {
                    lines.add(new DialogueNode(t("Ration Lookout", "ยามตรวจเสบียง"),
                        t("\"...Just like the rumours from the bridge...\"", "\"...เหมือนข่าวลือจากสะพานเป๊ะเลย...\""), "m_death"));
                    lines.add(new DialogueNode(t("Veyr Granary Yard", "ลานยุ้งฉางเวียร์"),
                        t("Shutters click latched along the snowbound street.", "เสียงสลักหน้าต่างถูกปิดล็อกดังไล่ไปตามถนนที่ปกคลุมด้วยหิมะ") + xpTag, null));
                }
            }

            case "marta" -> {
                if (spared) {
                    lines.add(new DialogueNode(t("Marta (Granary Warden)", "มาร์ตา (ผู้คุมยุ้งฉาง)"),
                        t("Marta lets the iron bar slip onto the grain sacks, her hands shaking as she catches the stoppered bottle of Hana's fever-bark tonic.",
                          "มาร์ตาปล่อยท่อนเหล็กร่วงลงบนกระสอบข้าว สองมือสั่นเทารีบประคองขวดยาต้มเปลือกหลิวของฮานะไว้แน่น"), "f_confirm"));
                    lines.add(new DialogueNode(t("Marta (Granary Warden)", "มาร์ตา (ผู้คุมยุ้งฉาง)"),
                        st.spokenMemories.contains("marta_tonic")
                            ? t("\"Real lowland fever-bark... Hana packed this? God bless both of you. Here—Ward Key Two. Take it.\"",
                                "\"เปลือกหลิวลดไข้สดจากเมืองล่าง... ฮานะจัดไว้ให้เหรอ? ขอพระเจ้าคุ้มครองพวกคุณสองคนนะ เอานี่—กุญแจผนึกดอกที่สอง รับไปเลย\"")
                            : t("\"You actually listened instead of kicking the loft ladder down. Take Ward Key Two—just leave the child out of this.\"",
                                "\"คุณยอมฟังฉันจริงๆ แทนที่จะถีบบันไดโรงฟางลงมา เอากุญแจผนึกดอกที่สองไปเถอะ—แค่อย่าดึงลูกฉันเข้าไปเกี่ยวก็พอ\""), "f_greet"));
                    lines.add(new DialogueNode(t("Marta (Granary Warden)", "มาร์ตา (ผู้คุมยุ้งฉาง)"),
                        t("\"Barracks yard is east past the stone steps. Watch Captain Dain—he's been drinking since dusk and looking for someone to finish him.\"",
                          "\"ค่ายทหารอยู่ทางตะวันออกพ้นบันไดหินไป ระวังกัปตันเดนด้วยนะ—แกซดเหล้ามาตั้งแต่หัวค่ำเหมือนรอให้ใครสักคนมาปลิดชีพให้\""), "f_farewell"));
                    lines.add(new DialogueNode(t("Veyr Granary Yard", "ลานยุ้งฉางเวียร์"),
                        t("Obtained Iron Ward Key #2. Veyr Old Barracks is open. Check Menu [X] -> Promotion for Tier 2!",
                          "ได้รับกุญแจผนึกดอกที่ 2 ค่ายทหารเก่าเวียร์เปิดออกแล้ว เปิดเมนู [X] -> เลื่อนขั้น เพื่ออัปเกรดขั้น 2 ได้เลย!") + xpTag, null));
                } else {
                    lines.add(new DialogueNode(t("Marta (Granary Warden)", "มาร์ตา (ผู้คุมยุ้งฉาง)"),
                        t("\"...Please... don't look in the hayloft... she's only seven...\"",
                          "\"...ได้โปรด... อย่าขึ้นไปบนโรงฟางเลยนะ... แกเพิ่งเจ็ดขวบเอง...\""), "f_death"));
                    lines.add(new DialogueNode(t("Bram", "บราม"),
                        t("Bram takes Iron Ward Key #2 from the snow and leaves the untouched bottle of fever-bark on the bottom rung of the loft ladder.",
                          "บรามหยิบกุญแจดอกที่สองขึ้นมาจากหิมะ แล้ววางขวดยาต้มเปลือกหลิวที่ยังไม่ได้เปิดทิ้งไว้บนขั้นล่างสุดของบันไดโรงฟาง"), null));
                    lines.add(new DialogueNode(t("Veyr Granary Yard", "ลานยุ้งฉางเวียร์"),
                        t("Obtained Iron Ward Key #2. The east steps to Veyr Old Barracks stand open.",
                          "ได้รับกุญแจผนึกดอกที่ 2 บันไดฝั่งตะวันออกสู่ค่ายทหารเก่าเปิดออกแล้ว") + xpTag, null));
                }
            }

            case "kalt_deserter" -> {
                if (spared) {
                    lines.add(new DialogueNode(t("Kalt Deserter", "ทหารหนีทัพคาลท์"),
                        t("He sheaths his nicked sword and exhales white steam. \"Dain's by the Keep gate. Doesn't even care if he lives till morning.\"",
                          "เขาเก็บดาบบิ่นเข้าฝักแล้วพ่นควันขาวออกปาก \"เดนยืนอยู่ตรงประตูป้อม แม่งไม่สนด้วยซ้ำว่าจะอยู่ถึงพรุ่งนี้เช้ามั้ย\""), "m_confirm"));
                    lines.add(new DialogueNode(t("Veyr Old Barracks", "ค่ายทหารเก่าเวียร์"),
                        t("He backs off toward the courtyard brazier.", "เขาเดินถอยกลับไปผิงไฟตรงเตาถ่านกลางลาน") + xpTag, null));
                } else {
                    lines.add(new DialogueNode(t("Veyr Old Barracks", "ค่ายทหารเก่าเวียร์"),
                        t("Cold iron clatters across the dark courtyard flagstones.", "เสียงเหล็กเย็นกระทบพื้นหินกลางลานดังสะท้อนในความเงียบ") + xpTag, null));
                }
            }

            case "dain" -> {
                if (spared) {
                    lines.add(new DialogueNode(t("Capt. Dain", "กัปตันเดน"),
                        t("Dain drops heavily onto a supply crate, staring down at his trembling sword hand.",
                          "เดนทรุดตัวนั่งหมดแรงบนลังเสบียง จ้องมองมือข้างที่จับดาบซึ่งกำลังสั่นระริก"), "m_confirm"));
                    lines.add(new DialogueNode(t("Capt. Dain", "กัปตันเดน"),
                        st.spokenMemories.contains("dain_kalt")
                            ? t("\"Five years I carried that east-gate snow in my head wishing you'd come back and end me. Never thought you'd tell me to live through it instead.\"",
                                "\"ห้าปีเต็มที่กูแบกหิมะคืนประตูตะวันออกไว้ในหัว รอให้มึงกลับมาฟันกูให้จบๆ... เหี้ยเอ๊ย ไม่นึกเลยว่ามึงจะมายืนบอกให้กูอยู่สู้ต่อไปแทนว่ะ\"")
                            : t("\"Still stubborn as winter iron, Bram. Here—Ward Key Three. All three keys are yours.\"",
                                "\"ยังหัวแข็งอย่างกับเหล็กหน้าหนาวเหมือนเดิมนะมึง บราม เอ้า—กุญแจดอกที่สาม ครบสามดอกแล้ว\""), "m_greet"));
                    lines.add(new DialogueNode(t("Capt. Dain", "กัปตันเดน"),
                        t("\"Keep doors are unbarred. Your doctor's locked safe in the west infirmary—and the captain's boy is waiting alone in the War Room.\"",
                          "\"ประตูป้อมไม่ได้ลงกลอนแล้ว หมอของมึงปลอดภัยดีอยู่ในห้องพยาบาลฝั่งตะวันตก—ส่วนลูกชายนายกองนั่งรออยู่คนเดียวในห้องยุทธการ\""), "m_farewell"));
                    lines.add(new DialogueNode(t("Veyr Old Barracks", "ค่ายทหารเก่าเวียร์"),
                        t("Obtained Iron Ward Key #3. Veyr Keep is open! Tier 3 Promotion is ready in Menu [X].",
                          "ได้รับกุญแจผนึกดอกที่ 3 ป้อมปราการเวียร์เปิดออกแล้ว! เลื่อนขั้นระดับ 3 พร้อมใช้งานในเมนู [X]") + xpTag, null));
                } else {
                    lines.add(new DialogueNode(t("Capt. Dain", "กัปตันเดน"),
                        t("\"...Good... clean cut... just like Kalt... Go see what the boy made of your book, Bram...\"",
                          "\"...ดี... ฟันสวยเหมือนตอนคาลท์เป๊ะ... ขึ้นไปดูเองเหอะว่าไอ้เด็กนั่นเอาสมุดมึงไปทำเหี้ยอะไรไว้ บราม...\""), "m_death"));
                    lines.add(new DialogueNode(t("Bram", "บราม"),
                        t("Dain's fingers uncurl around Iron Ward Key #3. Snow begins filling the tracks outside the Keep door.",
                          "นิ้วของเดนคลายออกจากกุญแจเหล็กดอกที่สาม หิมะเริ่มกลบรอยเท้าหน้าประตูป้อมปราการ"), null));
                    lines.add(new DialogueNode(t("Veyr Old Barracks", "ค่ายทหารเก่าเวียร์"),
                        t("Obtained Iron Ward Key #3. The heavy doors of Veyr Keep stand open.",
                          "ได้รับกุญแจผนึกดอกที่ 3 ประตูใหญ่แห่งป้อมปราการเวียร์เปิดออกแล้ว") + xpTag, null));
                }
            }

            case "soren" -> {
                if (spared) {
                    boolean townHelps = st.sparedWardens() >= 2;
                    lines.add(new DialogueNode(t("The Sluice Bridge", "สะพานเขื่อนเหมันต์"),
                        t("Soren's sword point dips toward the ice-slick stone. His left shoulder drops—the exact stairwell stance his father held five winters ago.",
                          "ปลายดาบของโซเรนค่อยๆ ลดลงสู่หินลื่นน้ำแข็ง ไหล่ซ้ายเขาตกลงเล็กน้อย—ท่าตั้งรับบนบันไดแบบเดียวกับที่พ่อเขาใช้เมื่อห้าฤดูหนาวก่อนเป๊ะ"), null));
                    if (townHelps) {
                        lines.add(new DialogueNode(t("Upper Winch Housing", "หอกว้านด้านบน"),
                            t("Heavy iron chains groan above the gorge. Through the snow climb Voss, Marta, and Dain—shoulder to shoulder on the frozen winch wheels, turning the Frost-Weir open without anyone forcing them.",
                              "โซ่เหล็กขนาดมหึมาลั่นเอี๊ยดเหนือหุบเขา ท่ามกลางพายุหิมะ วอสส์ มาร์ตา และเดนปีนขึ้นไปยืนเคียงไหล่กันบนล้อกว้านน้ำแข็ง ช่วยกันหมุนเปิดประตูน้ำโดยไม่มีใครบังคับ"), "m_confirm"));
                        lines.add(new DialogueNode(t("Soren", "โซเรน"),
                            t("Soren watches the townsfolk haul together in silence. \"...Your notebook said hungry people only turn on each other. It didn't account for that.\"",
                              "โซเรนจ้องมองชาวเมืองช่วยกันออกแรงอย่างเงียบงัน \"...สมุดของคุณเขียนไว้ว่าคนหิวโหยมีแต่จะกัดกันเอง มันไม่ได้คำนวณเรื่องนี้ไว้เลย\""), "m_greet"));
                    }
                    lines.add(new DialogueNode(t("Bram", "บราม"),
                        st.confessedBlankPage || st.spokenMemories.contains("soren_blank_page")
                            ? t("\"I didn't spare you at Kalt out of mercy, Soren. I ran because I couldn't stand what I was. And that ripped-out final page wasn't a secret rule—it was blank.\"",
                                "\"ฉันไม่ได้ไว้ชีวิตนายที่คาลท์เพราะเมตตาหรอก โซเรน ฉันหนีเพราะทนเห็นตัวเองในวันนั้นไม่ได้... แล้วหน้าสุดท้ายที่ฉันฉีกออกก็ไม่ใช่กฎลับอะไรเลย มันว่างเปล่า\"")
                            : t("\"Put the blade down, Soren. Let the weir open before the glacier buries everyone down there.\"",
                                "\"วางดาบลงเถอะ โซเรน ปล่อยให้ประตูน้ำเปิดก่อนที่ธารน้ำแข็งจะฝังทุกคนข้างล่าง\""), "m_confirm"));
                    lines.add(new DialogueNode(t("Soren", "โซเรน"),
                        townHelps
                            ? t("\"Don't expect forgiveness, Bram. My father's still dead.\" Slowly, he lets the worn notebook drop into the rushing meltwater below.",
                                "\"ไม่ต้องหวังว่าผมจะยกโทษให้หรอกนะ บราม พ่อผมไม่ได้ฟื้นขึ้นมาหรอก\" เขาค่อยๆ ปล่อยสมุดแผนศึกเก่าให้ร่วงลงสู่สายน้ำละลายเบื้องล่าง")
                            : t("\"You didn't come to save anyone—you just stood there waiting to get hit until you felt clean.\" Soren lowers his blade in quiet disgust.",
                                "\"คุณไม่ได้คิดจะมาช่วยใครเลย—คุณแค่ยืนรอให้โดนฟันจนกว่าตัวเองจะรู้สึกหายผิด\" โซเรนลดดาบลงด้วยสายตาผิดหวัง"),
                        "m_farewell", null, null, false, false, false, false, true));
                } else {
                    lines.add(new DialogueNode(t("Soren", "โซเรน"),
                        t("Soren slips to one knee in the wind-scoured snow, clutching the bloodied siege journal against his ribs. A quiet, hollow smile crosses his face.",
                          "โซเรนทรุดเข่าข้างหนึ่งลงกลางหิมะ กอดสมุดแผนศึกเปื้อนเลือดแนบซี่โครงไว้แน่น รอยยิ้มจางๆ ที่ว่างเปล่าผุดขึ้นบนใบหน้า"), "m_death"));
                    lines.add(new DialogueNode(t("Soren", "โซเรน"),
                        t("\"...There you are.\"", "\"...นั่นไง... ตัวจริงของคุณ\""), "m_death"));
                    lines.add(new DialogueNode(t("The Sluice Bridge", "สะพานเขื่อนเหมันต์"),
                        t("The royal horns echo closer down the pass as Bram turns the frozen sluice wheel alone—hand slick with snow and dark iron.",
                          "เสียงแตรกองทัพหลวงดังใกล้เข้ามาเรื่อยๆ ขณะที่บรามหมุนล้อกว้านน้ำแข็งเปิดออกเพียงลำพัง—มือลื่นชุ่มด้วยหิมะและคราบเหล็ก"), null,
                        null, null, false, false, false, false, true));
                }
            }

            default -> lines.add(new DialogueNode(t("After the Encounter", "หลังจบการปะทะ"),
                t(spared ? "The tension eases into quiet winter air." : "Only the mountain wind answers.",
                  spared ? "บรรยากาศตึงเครียดค่อยๆ คลายลงท่ามกลางลมหนาว" : "มีเพียงเสียงลมภูเขาที่พัดตอบกลับมา") + xpTag, null));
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
                        t("His knuckles are purple from the gorge wind; black coal dust coats his cuffs.",
                          "ข้อนิ้วเขาเขียวม่วงเพราะลมหุบเขา แต่ปลายแขนเสื้อกลับเปื้อนเขม่าถ่านหินสีดำ"),
                        t("\"Rule One says hold narrow stone! Stay back!\"",
                          "\"กฎข้อหนึ่งสั่งให้ยึดสะพานไว้! ถอยไปโว้ย!\""),
                        new WordOption[]{
                            new WordOption(
                                t("\"There's black coal dust under your nails. You're guarding that crate for your family's stove.\"",
                                  "\"ซอกเล็บนายมีแต่ผงถ่านหิน... ที่ยืนขวางอยู่นี่เพราะเฝ้าลังถ่านไว้ให้เตาที่บ้านใช่ไหม\""), +2,
                                t("Voss freezes a heartbeat, glancing back at the coal crate. \"...Keep your voice down. Ration wardens take everything.\"",
                                  "วอสส์ชะงักกึก รีบเหลียวกลับไปมองลังถ่าน \"...เบาเสียงหน่อยสิวะ พวกตรวจเสบียงมันริบเรียบถ้าเห็น!\""),
                                t("Voss's shoulders drop; he realizes you aren't here to strip his post.",
                                  "ไหล่ของวอสส์ตกลง เขาเริ่มรู้แล้วว่านายไม่ได้มาปล้นลังถ่าน"), "voss_coal"),
                            new WordOption(
                                t("\"You're shaking too hard to hold a halberd straight. Let's talk by the brazier.\"",
                                  "\"มือสั่นขนาดนั้นจะถือง้าวตรงๆ ยังไม่ไหวเลย มาคุยกันข้างเตาผิงดีๆ เถอะ\""), +1,
                                t("\"I can hold it fine!\" Yet he steps an inch closer to the warmth.",
                                  "\"กูถือไหวโว้ย!\" ปากเถียงไปงั้น แต่เท้าแอบขยับเข้าใกล้ไออุ่นเตาถ่านอีกนิด"),
                                t("Voss steadies his breathing, watching your open hands.",
                                  "วอสส์ค่อยๆ คุมลมหายใจ สายตาจับจ้องฝ่ามือเปล่าของนาย"), null),
                            new WordOption(
                                t("\"Drop the polearm before I break your wrist.\"",
                                  "\"วางง้าวลงก่อนฉันจะหักข้อมือแก\""), -1,
                                t("\"Come try it, lowlander!\"",
                                  "\"ไอ้สัส! แน่จริงก็ลองเข้ามาหักดูก่อนดิ!\""),
                                t("Voss plants his boots wide and lunges wild!",
                                  "วอสส์แยกขาตั้งหลักแล้วพุ่งแทงไม่คิดชีวิต!"), "voss_threatened")
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.EYES_AVERTED,
                        t("He keeps checking the south road for smoke—worried about a chimney gone cold in Veyr.",
                          "เขาแอบชำเลืองมองหาควันปล่องไฟทางฝั่งเมืองเวียร์ไม่หยุด เหมือนห่วงว่าเตาที่บ้านจะดับแล้ว"),
                        t("\"The commander gave me dry coal to hold this span. I won't let my kids freeze!\"",
                          "\"ผู้บัญชาการมันจ่ายถ่านแห้งให้แลกกับการเฝ้าสะพาน กูไม่ยอมให้ลูกกูหนาวตายหรอกโว้ย!\""),
                        new WordOption[]{
                            new WordOption(
                                t("\"Keep your coal, Voss. I only need the ward key to lift the frost off Veyr.\"",
                                  "\"เก็บถ่านนายไว้เถอะ วอสส์ ฉันเอาแค่กุญแจผนึกไปเปิดประตูน้ำไล่ความหนาวออกจากเวียร์\""), +2,
                                t("Voss exhales a long plume of white steam. \"...You're with that lowland doctor, aren't you?\"",
                                  "วอสส์ถอนหายใจพ่นควันขาวเฮือกใหญ่ \"...นายมากับแม่หมอเมืองล่างคนนั้นใช่ไหม\""),
                                t("The halberd tip sinks toward the bridge planks.",
                                  "ปลายง้าวค่อยๆ ลดต่ำลงชี้แผ่นไม้สะพาน"), "voss_family"),
                            new WordOption(
                                t("\"That frost weir is why your family is freezing in the first place.\"",
                                  "\"ก็เขื่อนผนึกเหมันต์นั่นแหละที่เป็นต้นเหตุให้บ้านนายหนาวจนเตาดับตั้งแต่แรก\""), +1,
                                t("\"Easy to say from downriver where the wood's dry...\"",
                                  "\"อยู่เมืองล่างฟืนแห้งๆ มันก็พูดง่ายดิวะ...\""),
                                t("Voss winces, glancing up toward the glacier wall.",
                                  "วอสส์หน้าเจื่อน แหงนมองขึ้นไปทางกำแพงธารน้ำแข็ง"), null),
                            new WordOption(
                                t("\"Move aside—your family isn't my problem.\"",
                                  "\"หลีกไป—ครอบครัวแกไม่ใช่ปัญหาของฉัน\""), -1,
                                t("\"Then bleed on my planks!\"",
                                  "\"งั้นก็มานอนเลือดอาบสะพานกูตรงนี้แหละ ไอ้เหี้ย!\""),
                                t("Voss swings furiously across the bridge!",
                                  "วอสส์เดือดดาลเหวี่ยงง้าวฟาดสุดแรง!"), null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.WIDE_STANCE,
                        t("His boots slip slightly on the iced planks; he's exhausted from a double watch.",
                          "รองเท้าบู๊ตเขาไถลบนน้ำแข็งเล็กน้อย ท่าทางล้าเต็มทีจากการเข้าเวรติดกันสองกะ"),
                        t("\"Why aren't you drawing that blade under your coat?\"",
                          "\"ทำไมมึงไม่ชักดาบที่ซ่อนอยู่ใต้เสื้อออกมาฟันกูสักทีวะ?\""),
                        new WordOption[]{
                            new WordOption(
                                t("\"Because I used to write rules like Rule One. I'm done hurting folk to get past a bridge.\"",
                                  "\"เพราะฉันเคยเป็นคนเขียนกฎแบบกฎข้อหนึ่งมาก่อน และฉันพอแล้วกับการทำร้ายคนแค่เพื่อข้ามสะพาน\""), +2,
                                t("Voss stares hard at your open palms, then hooks Ward Key One off his belt.",
                                  "วอสส์จ้องฝ่ามือเปล่าของนายอยู่นาน ก่อนจะค่อยๆ ปลดกุญแจดอกที่หนึ่งออกจากเข็มขัด"),
                                t("Voss lowers his halberd completely—ready to step aside.",
                                  "วอสส์วางง้าวลงจนหมดใจ พร้อมหลีกทางให้แล้ว"), "voss_truth"),
                            new WordOption(
                                t("\"Because the woman I'm looking for would scold me if I came back bloody.\"",
                                  "\"เพราะผู้หญิงที่ฉันตามหาอยู่ คงบ่นหูชาแน่ถ้าฉันกลับไปแบบตัวเปื้อนเลือด\""), +1,
                                t("\"...Fair enough. She had sharp eyes, that healer.\"",
                                  "\"...เออ ก็จริง แม่หมอคนนั้นสายตาดุชะมัด\""),
                                t("Voss eases his grip on the ash shaft.",
                                  "มือที่กำด้ามง้าวของวอสส์คลายแรงลง"), null),
                            new WordOption(
                                t("\"Because you aren't worth the steel.\"",
                                  "\"เพราะแกไม่คุ้มให้เปลืองคมดาบ\""), -1,
                                t("\"Bastard!\"",
                                  "\"ไอ้เวรเอ๊ย!\""),
                                t("Stung, Voss charges forward!",
                                  "โดนจี้ใจดำ วอสส์พุ่งเข้าใส่ทันที!"), null)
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
                        t("His collar is stuffed with dry straw for warmth; eyes dart toward the shuttered homes.",
                          "เขายัดฟางแห้งไว้ในปกเสื้อกันหนาว ตาคอยเหลือบมองบ้านที่ปิดหน้าต่างเงียบเชียบ"),
                        t("\"Orders say keep outsiders off the granary steps!\"",
                          "\"คำสั่งบอกว่าห้ามคนนอกเฉียดบันไดยุ้งฉางเว้ย!\""),
                        new WordOption[]{
                            new WordOption(
                                t("\"Nobody wants to fight in this snow. I'm carrying fever medicine for Marta's loft.\"",
                                  "\"ไม่มีใครอยากตีกันกลางหิมะหรอก ฉันเอายาลดไข้มาให้ลูกมาร์ตาบนโรงฟาง\""), +2,
                                t("His grip loosens right away. \"...Little girl's been coughing all week. Go quiet.\"",
                                  "มือเขาคลายออกทันที \"...น้องไอมาทั้งอาทิตย์แล้ว รีบเดินเงียบๆ ไปเหอะ\""),
                                t("The lookout steps back toward the alley wall.",
                                  "ยามตรวจเสบียงถอยชิดกำแพงตรอก"), "lookout_calmed"),
                            new WordOption(
                                t("\"I'm heading up to open the Frost-Weir so fuel can reach town.\"",
                                  "\"ฉันกำลังขึ้นไปเปิดเขื่อนผนึกเหมันต์ ฟืนกับถ่านจะได้ส่งขึ้นมาได้\""), +1,
                                t("\"Sure... everyone promises thaw.\"",
                                  "\"เออ... ใครๆ ก็สัญญาว่าน้ำแข็งจะละลายทั้งนั้นแหละ\""),
                                t("He eyes you skeptically, club lowered an inch.",
                                  "เขามองอย่างระแวงแต่ก็ลดกระบองลงนิดหนึ่ง"), null),
                            new WordOption(
                                t("\"Get out of my way before I put you in a snowdrift.\"",
                                  "\"หลบไปก่อนฉันจะอัดแกจมกองหิมะ\""), -1,
                                t("\"Try me!\"",
                                  "\"เอาดิวะ!\""),
                                t("He swings wildly through the snowfall!",
                                  "เขาเหวี่ยงกระบองฟาดฝ่าหิมะเข้ามา!"), null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.SHAKING_GRIP,
                        t("He keeps rubbing his frozen fingers between swings.",
                          "เขาคอยถูนิ้วที่แข็งจนไร้ความรู้สึกทุกครั้งหลังเหวี่ยงอาวุธ"),
                        t("\"If I leave my corner, they cut my bread tally!\"",
                          "\"ถ้ากูทิ้งเวร มันตัดโควต้าขนมปังกูแน่!\""),
                        new WordOption[]{
                            new WordOption(
                                t("\"Step inside out of the wind. Tell them I slipped past in the snow.\"",
                                  "\"หลบเข้าไปข้างในพ้นลมเหอะ บอกเขาไปว่าหิมะหนาเลยมองไม่เห็นฉันเดินผ่าน\""), +2,
                                t("\"...Yeah. Snow's thick enough. Don't tell Dain you saw me.\"",
                                  "\"...เออ หิมะตกหนักขนาดนี้พออ้างได้ อย่าไปฟ้องเดนว่าเจอกูล่ะ\""),
                                t("He eases his weapon into his belt.",
                                  "เขาเหน็บอาวุธกลับเข้าเอว"), null),
                            new WordOption(
                                t("\"Half a loaf isn't worth freezing for.\"",
                                  "\"ขนมปังครึ่งก้อนมันไม่คุ้มให้ยืนแข็งตายหรอก\""), +1,
                                t("\"Tell my stomach that...\"",
                                  "\"ไปบอกท้องกูโน่นสิวะ...\""),
                                t("His shoulders slump; the fight leaves him.",
                                  "ไหล่เขาตกห่อเหี่ยว หมดใจจะสู้แล้ว"), null),
                            new WordOption(
                                t("\"Keep shivering, then.\"",
                                  "\"งั้นก็ยืนสั่นต่อไปเหอะ\""), -1,
                                t("\"Smart mouth!\"",
                                  "\"ปากดีนักนะมึง!\""),
                                t("He rushes forward angrily!",
                                  "เขาพุ่งเข้ามาอย่างฉุนเฉียว!"), null)
                        }
                    )
                )
            );

            case "marta" -> new EnemyUnit(
                "marta", "MARTA", "Granary Warden", "marta", true, true,
                116, 16, 10, 11, 68,
                EnumSet.of(DamageType.PIERCE, DamageType.EMBER, DamageType.CHIME),
                EnumSet.of(DamageType.SLASH, DamageType.BLUNT),
                5,
                List.of(
                    new CombatTell(
                        CombatTell.VisualCue.EYES_AVERTED,
                        t("Every few seconds her eyes flick up to the granary hayloft slats—listening for a cough.",
                          "ทุกไม่กี่วินาทีสายตาเธอจะเหลือบขึ้นไปที่ช่องไม้โรงฟาง—เงี่ยหูฟังเสียงไอข้างบน"),
                        t("\"Rule Two says keep the grain shut! Don't step near the barn!\"",
                          "\"กฎข้อสองสั่งห้ามเปิดยุ้งฉาง! อย่าก้าวเข้ามาใกล้โรงนานะ!\""),
                        new WordOption[]{
                            new WordOption(
                                t("\"I heard the dry cough from the hayloft. You're only guarding this door for medicine.\"",
                                  "\"ฉันได้ยินเสียงไอแห้งๆ จากโรงฟาง... เธอเฝ้าประตูนี้ก็เพราะรอยารักษาลูกใช่ไหม\""), +2,
                                t("Marta goes pale and freezes. \"...Keep your voice down! If the Keep hears she's still sick, they'll hold the vials back!\"",
                                  "มาร์ตาหน้าซีดเผือดตัวแข็งทื่อ \"...เบาเสียงหน่อยสิ! ถ้าป้อมรู้ว่าแกยังไม่หาย เดี๋ยวเขาก็ยึดยาไว้ไม่ส่งมาให้หรอก!\""),
                                t("Marta lowers the iron bar an inch, trembling.",
                                  "มาร์ตาลดท่อนเหล็กลงเล็กน้อย มือสั่นระริก"), "marta_loft"),
                            new WordOption(
                                t("\"I'm not here to steal your flour, Marta.\"",
                                  "\"ฉันไม่ได้มาปล้นแป้งในยุ้งฉางเธอหรอก มาร์ตา\""), +1,
                                t("\"Everybody says that till the snow hits the eaves.\"",
                                  "\"ใครๆ ก็พูดแบบนั้นแหละ จนกว่าหิมะจะท่วมหลังคานั่นแหละ\""),
                                t("Marta keeps her stance tight, watching your hands.",
                                  "มาร์ตายังตั้งท่าแน่น แต่จับตาดูมือเปล่าของนายอยู่"), null),
                            new WordOption(
                                t("\"Starving your neighbors won't save your kid.\"",
                                  "\"ปล่อยชาวบ้านอดตายมันช่วยลูกรอดไม่ได้หรอก\""), -1,
                                t("\"Don't you dare talk about her!\"",
                                  "\"อย่าเอาปากสกปรกมาพูดถึงลูกฉันนะ!\""),
                                t("Marta swings fiercely across the snow!",
                                  "มาร์ตาเหวี่ยงเหล็กฟาดอย่างดุเดือดกลางหิมะ!"), null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.SHAKING_GRIP,
                        t("An empty apothecary vial sticks out of her apron pocket—dried willow residue inside.",
                          "มีขวดยาเปล่าโผล่จากกระเป๋าผ้ากันเปื้อนของเธอ—ข้างในเหลือแค่คราบเปลือกหลิวแห้งๆ"),
                        t("\"That boy in the Keep promised fever-bark if I locked the granary! What else could I do?!\"",
                          "\"เด็กบนป้อมสัญญาจะให้เปลือกหลิวลดไข้ถ้าฉันยอมล็อกยุ้งฉาง! แล้วจะให้ฉันทำยังไงล่ะวะ?!\""),
                        new WordOption[]{
                            new WordOption(
                                t("Hold out Hana's spare lowland fever-bark tonic. \"Steep half a spoon in warm water. She'll break fever tonight.\"",
                                  "ยื่นขวดยาต้มเปลือกหลิวของฮานะให้ \"ชงครึ่งช้อนในน้ำอุ่น คืนนี้ไข้แกจะลดลงเอง\""), +3,
                                t("Marta stares at the dark glass bottle like it's gold. \"...Fresh lowland bark? You're giving it to me?\"",
                                  "มาร์ตาจ้องขวดแก้วสีเข้มราวกับเห็นทองคำ \"...เปลือกหลิวลดไข้สดจากเมืองล่าง? นี่คุณ... ยกให้ฉันจริงๆ เหรอ?\""),
                                t("Tears sting Marta's eyes against the cold wind—her guard breaks open.",
                                  "น้ำตาเอ่อคลอตามาร์ตาท่ามกลางลมหนาว—กำแพงในใจเธอพังทลายลง"), "marta_tonic"),
                            new WordOption(
                                t("\"The healer he locked in the Keep is my friend. Let me up there and she'll treat your daughter.\"",
                                  "\"หมอที่โดนขังอยู่บนป้อมเป็นคนรู้จักฉัน ให้ฉันขึ้นไปพาเธอลงมา เธอจะช่วยดูอาการลูกให้\""), +2,
                                t("\"...The lowland doctor? She looked at my girl's fever through the fence before they took her up.\"",
                                  "\"...แม่หมอเมืองล่างคนนั้นเหรอ? ก่อนโดนพาขึ้นไป แกยังแวะดูอาการลูกฉันผ่านรั้วให้อยู่เลย\""),
                                t("Hope flickers across Marta's tired face.",
                                  "แววความหวังสว่างวาบขึ้นบนใบหน้าอิดโรยของมาร์ตา"), "marta_hana"),
                            new WordOption(
                                t("\"Give me Ward Key Two and find your own medicine.\"",
                                  "\"ส่งกุญแจดอกที่สองมา แล้วไปหายาเอาเอง\""), -1,
                                t("\"Over my dead body!\"",
                                  "\"ข้ามศพฉันไปก่อนเหอะ!\""),
                                t("Marta braces furiously in front of the door!",
                                  "มาร์ตาตั้งหลักขวางประตูอย่างบ้าคลั่ง!"), null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.BREATH_CATCH,
                        t("Her breathing fogs heavily; she hasn't slept in two nights watching the loft.",
                          "ลมหายใจเธอหอบหนักเป็นไอขาว ท่าทางอดนอนเฝ้าไข้มาสองคืนติดแล้ว"),
                        t("\"If I hand over this key, what happens when the commander drops the ice?\"",
                          "\"ถ้าฉันส่งกุญแจให้ แล้วตอนผู้บัญชาการมันปล่อยน้ำแข็งลงมาพวกเราจะทำยังไง?\""),
                        new WordOption[]{
                            new WordOption(
                                t("\"Then we open the weir together before he can. Go sit with your daughter, Marta.\"",
                                  "\"เราก็ขึ้นไปช่วยกันเปิดประตูน้ำก่อนที่มันจะทำได้ไง ไปอยู่เป็นเพื่อนลูกเถอะ มาร์ตา\""), +2,
                                t("Marta slowly unclips Iron Ward Key Two from her apron string and holds it out.",
                                  "มาร์ตาค่อยๆ แกะกุญแจผนึกดอกที่สองออกจากสายผ้ากันเปื้อนแล้วยื่นให้"),
                                t("Marta lowers her weapon completely.",
                                  "มาร์ตาลดอาวุธลงอย่างสมบูรณ์"), "marta_promise"),
                            new WordOption(
                                t("\"I'll deal with the kid in the Keep myself.\"",
                                  "\"เรื่องเด็กบนป้อม เดี๋ยวฉันจัดการเอง\""), +1,
                                t("\"...Be careful. He talks like a stone wall.\"",
                                  "\"...ระวังตัวด้วยนะ เด็กคนนั้นพูดจาเย็นชาอย่างกับกำแพงหิน\""),
                                t("Marta exhales and steps back from the barn door.",
                                  "มาร์ตาถอนหายใจแล้วก้าวถอยจากประตูโรงนา"), null),
                            new WordOption(
                                t("\"Nothing I can promise.\"",
                                  "\"ฉันรับปากอะไรไม่ได้หรอก\""), -1,
                                t("\"Then stay out of my yard!\"",
                                  "\"งั้นก็ไสหัวออกไปจากลานฉันเลย!\""),
                                t("She lashes out defensively!",
                                  "เธอเหวี่ยงสวนเข้ามาทันที!"), null)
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
                        t("He holds his sword in the exact stiff Kalt parade grip—eyes darting toward the open gate.",
                          "เขาจับดาบด้วยท่าฝึกเกร็งๆ แบบกองทัพคาลท์เป๊ะ แต่ตาแอบเหลือบมองประตูที่เปิดอยู่"),
                        t("\"Rule Three says cowards hold the door! I'm not running this time!\"",
                          "\"กฎข้อสามบอกว่าคนขี้ขลาดต้องเฝ้าประตู! รอบนี้กูไม่หนีแล้วโว้ย!\""),
                        new WordOption[]{
                            new WordOption(
                                t("\"I wrote Rule Three to scare recruits into standing still. Walk away—nobody's calling you a coward.\"",
                                  "\"ฉันเขียนกฎข้อสามไว้แค่ขู่ทหารใหม่ให้ยืนนิ่งๆ เดินออกไปเหอะ—ไม่มีใครว่านายขี้ขลาดหรอก\""), +2,
                                t("His jaw tightens, then slackens. \"...Wait. You're the Ledger? God... I just want to go home.\"",
                                  "กรามเขาขบแน่นแล้วค่อยคลายออก \"...เดี๋ยวนะ คุณคือเดอะเล็ดเจอร์เหรอ? ให้ตายเหอะ... ผมแค่อยากกลับบ้าน\""),
                                t("He lets his blade drop toward the flagstones.",
                                  "เขาลดปลายดาบลงชี้พื้นหิน"), null),
                            new WordOption(
                                t("\"Nobody needs to die in a freezing yard tonight.\"",
                                  "\"คืนนี้ไม่จำเป็นต้องมีใครมานอนตายกลางลานหนาวๆ นี่หรอก\""), +1,
                                t("\"...Tell Captain Dain that.\"",
                                  "\"...เอาคำนั้นไปบอกกัปตันเดนเหอะ\""),
                                t("He hesitates, shuffling back a step.",
                                  "เขาลังเล ถอยเท้ากลับไปหนึ่งก้าว"), null),
                            new WordOption(
                                t("\"Then stand still and fight.\"",
                                  "\"งั้นก็ยืนนิ่งๆ แล้วสู้มา\""), -1,
                                t("\"Damn right I will!\"",
                                  "\"เออ กูสู้แน่!\""),
                                t("He lunges across the snow!",
                                  "เขาพุ่งฟันฝ่าหิมะเข้ามา!"), null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.EYES_AVERTED,
                        t("His boots are wrapped in torn rags—frostbite creeping up his heels.",
                          "รองเท้าบู๊ตพันผ้าขี้ริ้วขาดๆ ไว้ ส้นเท้าเริ่มเขียวช้ำเพราะหิมะกัด"),
                        t("\"If I step aside, what's left for folk like us?\"",
                          "\"ถ้ากูหลีกทางให้ แล้วคนอย่างพวกกูจะเหลืออะไรวะ?\""),
                        new WordOption[]{
                            new WordOption(
                                t("\"Warmth by the brazier and a pass open by morning. Step off the flagstones.\"",
                                  "\"เตาผิงอุ่นๆ กับทางลงเขาที่เปิดตอนเช้า ถอยออกไปจากลานเถอะ\""), +2,
                                t("He exhales heavily and turns back toward the brazier.",
                                  "เขาถอนหายใจเฮือกใหญ่แล้วหันหลังกลับไปทางเตาผิง"),
                                t("He sheaths his sword and yields the yard.",
                                  "เขาเก็บดาบเข้าฝักแล้วยอมเปิดทาง"), null),
                            new WordOption(
                                t("\"Staying alive is a start.\"",
                                  "\"อย่างน้อยก็ยังรอดชีวิตอยู่\""), +1,
                                t("\"...Fair enough.\"",
                                  "\"...เออ ก็จริงว่ะ\""),
                                t("His guard drops quietly.",
                                  "ท่าตั้งรับเขาอ่อนลงเงียบๆ"), null),
                            new WordOption(
                                t("\"Not my problem.\"",
                                  "\"ไม่ใช่เรื่องของฉัน\""), -1,
                                t("\"Still cold as Kalt!\"",
                                  "\"ยังเลือดเย็นเหมือนตอนคาลท์ไม่มีผิด!\""),
                                t("He slashes hard!",
                                  "เขาฟันสวนเข้ามาเต็มแรง!"), null)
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
                        t("He leaves his right ribs deliberately open—inviting your blade like a man tired of waking up.",
                          "เขาจงใจเปิดช่องว่างตรงซี่โครงขวา—เหมือนเชิญให้แทง เหมือนคนที่เหนื่อยกับการตื่นขึ้นมาในทุกเช้าแล้ว"),
                        t("\"You know the seam, Bram! Draw steel and finish what we did at Kalt!\"",
                          "\"มึงรู้ช่องโหว่อยู่แล้วนี่บราม! ชักดาบออกมาจบๆ สิ่งที่พวกเราทำไว้ที่คาลท์ซะที!\""),
                        new WordOption[]{
                            new WordOption(
                                t("\"You're dropping your guard on purpose, Dain. I'm not going to be your executioner.\"",
                                  "\"นายจงใจเปิดการ์ดเอง เดน ฉันไม่ยอมเป็นเพชฌฆาตให้ใครทั้งนั้น\""), +2,
                                t("Dain blinks hard, caught off balance. \"...Always noticed every damn angle. Even when I don't want you to.\"",
                                  "เดนกะพริบตาถี่ ชะงักไปครู่หนึ่ง \"...แม่งเสือกตาไวเห็นทุกมุมเหมือนเดิมเลยนะมึง ขนาดตอนกูไม่อยากให้เห็นแท้ๆ\""),
                                t("Dain pulls his shield back up slightly—forced to face living.",
                                  "เดนยกโล่กลับขึ้นมาเล็กน้อย—จำใจต้องสู้เพื่อมีชีวิตต่อ"), "dain_suicide"),
                            new WordOption(
                                t("\"Put the sword down, Dain. Getting cut down in the snow doesn't undo Kalt.\"",
                                  "\"วางดาบลงเถอะ เดน มานอนตายกลางหิมะมันลบเรื่องคาลท์ไม่ได้หรอก\""), +1,
                                t("\"Easy for the guy who vanished to a river dock...\"",
                                  "\"ไอ้คนที่หนีไปอยู่ท่าเรือเงียบๆ มันก็พูดง่ายดิวะ...\""),
                                t("Dain's voice turns hollow rather than angry.",
                                  "น้ำเสียงเดนเปลี่ยนจากเกรี้ยวกราดเป็นว่างเปล่า"), null),
                            new WordOption(
                                t("\"If you want a clean cut, I'll oblige.\"",
                                  "\"ถ้าอยากโดนฟันจบสวยๆ ฉันจัดให้ได้\""), -1,
                                t("\"Good! Show me the Ledger again!\"",
                                  "\"เออ ดี! เอาเดอะเล็ดเจอร์คนเดิมกลับมาให้กูดูหน่อย ไอ้สัส!\""),
                                t("Dain charges with reckless relief!",
                                  "เดนพุ่งเข้าใส่เหมือนคนโล่งใจที่จะได้ตาย!"), null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.BREATH_CATCH,
                        t("His breath smells of cheap grain liquor; his free hand trembles around the old Kalt sergeant ring.",
                          "ลมหายใจเขามีกลิ่นเหล้าต้มถูกๆ มืออีกข้างสั่นเทาลูบแหวนนายสิบเก่าจากคาลท์"),
                        t("\"The kid showed up with your dropped notebook and looked right through me. Said I was Rule Three.\"",
                          "\"ไอ้เด็กนั่นถือสมุดเวรๆ ที่มึงทำตกไว้เดินเข้ามาจ้องทะลุหน้ากู แล้วบอกว่ากูคือกฎข้อสาม\""),
                        new WordOption[]{
                            new WordOption(
                                t("\"We both followed terrible math at Kalt, Dain. Don't let a seventeen-year-old bury himself in my mistakes.\"",
                                  "\"เราสองคนเคยทำตามตัวเลขเฮงซวยที่คาลท์ด้วยกัน เดน อย่าปล่อยให้เด็กอายุสิบเจ็ดต้องมาฝังตัวเองไปกับความผิดของฉันเลย\""), +2,
                                t("Dain wipes snow from his brow. \"...He's just a boy, Bram. Barely sleeps. Sits over those wooden markers all night.\"",
                                  "เดนปาดหิมะออกจากคิ้ว \"...มันยังแค่เด็กอยู่เลยนะบราม แทบไม่ยอมนอน นั่งจ้องหมากไม้พวกนั้นทั้งคืน\""),
                                t("The heavy anger drains from Dain's shoulders.",
                                  "ความเกรี้ยวกราดหนักอึ้งค่อยๆ ไหลออกจากไหล่ของเดน"), "dain_kalt"),
                            new WordOption(
                                t("\"That notebook should have burned five years ago.\"",
                                  "\"สมุดเล่มนั้นมันควรโดนเผาทิ้งไปตั้งแต่ห้าปีก่อนแล้ว\""), +1,
                                t("\"Yeah... lot of things should've burned five years ago.\"",
                                  "\"เออ... หลายอย่างเลยว่ะที่ควรโดนเผาทิ้งไปตั้งแต่ห้าปีก่อน\""),
                                t("Dain lowers his point an inch.",
                                  "ปลายดาบเดนลดต่ำลงอีกนิด"), null),
                            new WordOption(
                                t("\"You're still taking orders from a kid.\"",
                                  "\"นายยังยอมรับคำสั่งจากเด็กอยู่อีกเหรอ\""), -1,
                                t("\"Shut up! At least he stayed in the cold!\"",
                                  "\"หุบปากไปเลยไอ้เหี้ย! อย่างน้อยเด็กนั่นก็ยังอยู่สู้ลมหนาวตรงนี้ ไม่ได้หนีหางจุกตูด!\""),
                                t("Dain swings heavy and bitter!",
                                  "เดนฟาดสวนเข้ามาหนักหน่วงด้วยความขมขื่น!"), null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.EYES_AVERTED,
                        t("He glances toward the upper winch towers visible above the Keep roof.",
                          "เขาแหงนมองขึ้นไปทางหอกว้านเหล็กที่โผล่พ้นหลังคาป้อมปราการ"),
                        t("\"Even if I hand you Key Three... what are you going to say to the captain's son?\"",
                          "\"ต่อให้กูยกกุญแจดอกที่สามให้มึง... แล้วมึงจะเอาหน้าไปพูดอะไรกับลูกชายนายกองวะ?\""),
                        new WordOption[]{
                            new WordOption(
                                t("\"The truth—no excuses, no blade. And if the town needs hands on the weir winches, stay alive to help pull.\"",
                                  "\"พูดความจริง—ไม่แก้ตัว ไม่ชักดาบ และถ้าชาวเมืองต้องการแรงหมุนกว้านประตูน้ำ นายต้องมีชีวิตอยู่ช่วยดึงด้วย\""), +2,
                                t("Dain stares at you a long beat, then plants his sword in the snow and tosses Ward Key Three.",
                                  "เดนจ้องหน้านายเงียบๆ พักใหญ่ ก่อนจะปักดาบลงพื้นหิมะแล้วโยนกุญแจดอกที่สามมาให้"),
                                t("Dain steps clear of the Keep door—his guard is gone.",
                                  "เดนถอยพ้นประตูป้อม—เขายอมวางอาวุธแล้ว"), "dain_winch"),
                            new WordOption(
                                t("\"Whatever it takes to bring Hana down safely.\"",
                                  "\"ทำทุกทางเพื่อให้พาฮานะลงเขาไปได้อย่างปลอดภัย\""), +1,
                                t("\"...Go on inside, then. She's locked in the west infirmary, unharmed.\"",
                                  "\"...งั้นก็เข้าไปข้างในเหอะ แกถูกขังอยู่ในห้องพยาบาลฝั่งตะวันตก ไม่ได้เป็นแผลอะไร\""),
                                t("Dain nods once, exhausted.",
                                  "เดนพยักหน้าครั้งหนึ่งอย่างเหนื่อยล้า"), null),
                            new WordOption(
                                t("\"None of your concern, Sergeant.\"",
                                  "\"ไม่ใช่เรื่องที่นายต้องรู้ จ่า\""), -1,
                                t("\"Still giving cold orders!\"",
                                  "\"สันดานออกคำสั่งเย็นชายังเหมือนเดิมเป๊ะ!\""),
                                t("Dain slams his shield forward!",
                                  "เดนกระแทกโล่พุ่งเข้าใส่เต็มแรง!"), null)
                        }
                    )
                )
            );

            case "soren" -> new EnemyUnit(
                "soren", "SOREN", "The Ledger's Heir", "soren", true, false,
                210, 22, 13, 15, 160,
                EnumSet.of(DamageType.CHIME, DamageType.BLUNT, DamageType.EMBER),
                EnumSet.of(DamageType.SLASH, DamageType.PIERCE),
                7,
                List.of(
                    new CombatTell(
                        CombatTell.VisualCue.WIDE_STANCE,
                        t("His footwork matches Chapter Two of your siege journal to the millimeter—except his left shoulder drops a fraction before every parry.",
                          "จังหวะเท้าเขาเป๊ะตามบทที่สองในสมุดแผนศึกทุกกระเบียดนิ้ว—ยกเว้นไหล่ซ้ายที่ตกลงเสี้ยวหนึ่งก่อนปัดดาบทุกครั้ง"),
                        t("\"I memorized every line you wrote, Ledger. Formal steel won't touch me.\"",
                          "\"ผมท่องจำทุกบรรทัดที่คุณเขียนไว้แล้ว เดอะเล็ดเจอร์ ท่าดาบตามตำราแตะตัวผมไม่ได้หรอก\""),
                        new WordOption[]{
                            new WordOption(
                                t("\"Your left shoulder drops half an inch before you pivot. That isn't from my notebook—that's your father's stairwell stance at Kalt.\"",
                                  "\"ไหล่ซ้ายนายตกครึ่งนิ้วก่อนหมุนตัว ท่านั้นไม่ได้มาจากสมุดฉัน—มันคือท่ายืนรับบนบันไดของพ่อนายคืนศึกคาลท์\""), +2,
                                t("Soren freezes dead on the ice. For the first time, his pale composure cracks. \"...Don't you speak about how he stood.\"",
                                  "โซเรนชะงักค้างกลางลานน้ำแข็ง เป็นครั้งแรกที่สีหน้าเยือกเย็นร้าวฉาน \"...อย่าเอาปากคุณมาพูดถึงท่ายืนของพ่อผม\""),
                                t("Soren's breath catches; the cold tactical mask slips.",
                                  "ลมหายใจโซเรนสะดุด หน้ากากนักวางแผนอันเย็นชาหลุดร่วง"), "soren_father_stance"),
                            new WordOption(
                                t("\"You studied a starving siege manual for five winters, Soren. You don't have to live inside it.\"",
                                  "\"นายอ่านตำราล้อมเมืองหิวโหยมาห้าฤดูหนาวแล้ว โซเรน นายไม่จำเป็นต้องขังชีวิตตัวเองไว้ในนั้น\""), +1,
                                t("\"It's the only thing that made sense after that night.\"",
                                  "\"มันเป็นสิ่งเดียวที่มีเหตุผลเหลืออยู่หลังคืนนั้น\""),
                                t("Soren's eyes narrow, watching your stillness.",
                                  "โซเรนหรี่ตา จับจ้องความนิ่งสงบของนาย"), null),
                            new WordOption(
                                t("\"You're just mimicking tricks you barely understand.\"",
                                  "\"นายก็แค่เลียนแบบลูกไม้ที่ตัวเองยังไม่เข้าใจด้วยซ้ำ\""), -1,
                                t("\"Then come break them yourself!\"",
                                  "\"งั้นก็เข้ามาทำลายมันด้วยตัวเองสิ!\""),
                                t("Soren lunges with razor precision!",
                                  "โซเรนพุ่งแทงคมกริบอย่างแม่นยำ!"), null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.SHAKING_GRIP,
                        t("Dark sleepless hollows ring his eyes; he grips the hilt so tightly his knuckles bleed against the frost.",
                          "ขอบตาเขาดำคล้ำจากการอดนอน มือกำด้ามดาบแน่นจนข้อนิ้วแตกเลือดซึมในอากาศหนาว"),
                        t("\"Why did you drop the notebook on the floor beside my father and walk away? Was I supposed to thank you for mercy?\"",
                          "\"ทำไมคืนนั้นคุณถึงทิ้งสมุดไว้ข้างศพพ่อผมแล้วเดินหนีไป? คุณหวังให้ผมขอบคุณความเมตตางั้นเหรอ?\""),
                        new WordOption[]{
                            new WordOption(
                                t("\"It wasn't mercy, Soren. I ran because I couldn't stomach myself—and leaving you there with that book was cowardice.\"",
                                  "\"มันไม่ใช่ความเมตตาหรอก โซเรน ฉันหนีเพราะรับตัวเองไม่ได้—และการทิ้งนายไว้ตรงนั้นกับสมุดเล่มนั้นมันคือความขี้ขลาด\""), +2,
                                t("Soren's chest heaves once in the freezing wind. \"...Say it again. Don't dress it up.\"",
                                  "อกโซเรนกระเพื่อมแรงกลางลมหนาว \"...พูดอีกทีสิ อย่าแต่งคำให้ดูดี\""),
                                t("The bitter edge in Soren's stance visibly falters.",
                                  "คมแห่งความขมขื่นในท่ายืนของโซเรนสั่นไหวอย่างเห็นได้ชัด"), "soren_confessed_cowardice"),
                            new WordOption(
                                t("\"I couldn't swing again after seeing a twelve-year-old on those stairs.\"",
                                  "\"ฉันฟันต่อไม่ลง หลังเห็นเด็กสิบสองขวบยืนอยู่บนบันไดตรงนั้น\""), +1,
                                t("\"So you left me with the math instead.\"",
                                  "\"คุณเลยทิ้งตัวเลขพวกนั้นไว้ให้ผมแบกแทนสินะ\""),
                                t("Soren hesitates, blade hovering low.",
                                  "โซเรนลังเล ปลายดาบลดต่ำลงเล็กน้อย"), null),
                            new WordOption(
                                t("\"I spared your life—don't waste it freezing a town.\"",
                                  "\"ฉันไว้ชีวิตนายไว้—อย่าเอามันมาทิ้งกับการแช่แข็งทั้งเมือง\""), -1,
                                t("\"Don't call that sparing me!\"",
                                  "\"อย่าเรียกเรื่องคืนนั้นว่าไว้ชีวิตผม!\""),
                                t("Soren slashes sharply through the snow!",
                                  "โซเรนตวัดดาบเฉือนฝ่าหิมะอย่างเฉียบคม!"), null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.EYES_AVERTED,
                        t("Royal horns echo up the gorge; he glances up toward the frozen winch housing—expecting the town to stay cowering indoors.",
                          "เสียงแตรกองทัพหลวงก้องขึ้นมาจากหุบเขา เขาเหลือบมองหอกว้านน้ำแข็ง—มั่นใจว่าชาวเมืองคงซ่อนตัวสั่นอยู่ในบ้าน"),
                        t("\"Your own rules say starving townsfolk turn on each other. Nobody's climbing out in this wind to save Veyr.\"",
                          "\"กฎของคุณเองเขียนไว้ว่าชาวเมืองที่หิวโหยจะหักหลังกันเอง ไม่มีใครกล้าปีนฝ่าพายุออกมาช่วยเวียร์หรอก\""),
                        new WordOption[]{
                            new WordOption(
                                t("\"Look up at the winch deck, Soren. Voss, Marta, Dain—they're turning the frozen wheels together without anyone forcing them.\"",
                                  "\"เงยหน้าขึ้นไปดูหอกว้านสิ โซเรน วอสส์ มาร์ตา เดน—พวกเขากำลังช่วยกันหมุนล้อน้ำแข็งโดยไม่มีใครบังคับ\""), +2,
                                t("Soren's gaze snaps upward as the iron chains groan in the snow. His knuckles whiten—and then slowly slacken.",
                                  "โซเรนแหงนขวับขึ้นไปเมื่อเสียงโซ่เหล็กครางลั่นกลางหิมะ ข้อนิ้วที่กำแน่นจนขาวค่อยๆ คลายออกช้าๆ"),
                                t("The gears turn above the weir; Soren's certainty breaks.",
                                  "ฟันเฟืองหมุนทำงานเหนือประตูน้ำ ความมั่นใจของโซเรนพังทลายลง"), "soren_town_winches"),
                            new WordOption(
                                t("\"People aren't wooden markers on a map table, Soren.\"",
                                  "\"คนไม่ใช่ตัวหมากไม้บนโต๊ะแผนที่หรอกนะ โซเรน\""), +1,
                                t("\"...My father believed that too. Look where it put him.\"",
                                  "\"...พ่อผมก็เคยเชื่อแบบนั้นเหมือนกัน แล้วดูจุดจบของพ่อสิ\""),
                                t("Soren's blade trembles slightly in the wind.",
                                  "ดาบในมือโซเรนสั่นแผ่วกลางสายลม"), null),
                            new WordOption(
                                t("\"The vanguard will crush you anyway—give up.\"",
                                  "\"ยังไงทัพหลวงก็บดขยี้นายอยู่ดี—ยอมแพ้ซะ\""), -1,
                                t("\"Then the ice takes all of us!\"",
                                  "\"งั้นก็ให้น้ำแข็งกลืนพวกเราทั้งหมดไปพร้อมกันเลย!\""),
                                t("Soren presses forward relentlessly!",
                                  "โซเรนโถมบุกเข้ามาอย่างไม่ลดละ!"), null)
                        }
                    ),
                    new CombatTell(
                        CombatTell.VisualCue.BREATH_CATCH,
                        t("He holds the worn siege journal in his off-hand, thumb pressed against the torn thread where the final page used to be.",
                          "มืออีกข้างของเขากำสมุดแผนศึกเก่าไว้แน่น นิ้วโป้งกดลงบนรอยด้ายเย็บที่หน้าสุดท้ายเคยถูกฉีกออกไป"),
                        t("\"Tell me what was on the torn final page! What rule lets you survive what we did?!\"",
                          "\"บอกผมมาว่าหน้าสุดท้ายที่ถูกฉีกไปเขียนว่าอะไร! กฎข้อไหนที่ทำให้คนเรามีชีวิตอยู่ต่อไปได้หลังทำเรื่องแบบนั้น?!\""),
                        new WordOption[]{
                            new WordOption(
                                t("\"It was blank, Soren. There is no Rule Four. You put the book down and live with what's left.\"",
                                  "\"มันว่างเปล่า โซเรน ไม่มีกฎข้อสี่อะไรทั้งนั้น เราแค่วางสมุดลง... แล้วใช้ชีวิตอยู่กับสิ่งที่เหลืออยู่\""), +3,
                                t("Silence drops over the catwalk—only wind and creaking iron. Soren stares at the torn binding... and his sword point finally sinks to the ice.",
                                  "ความเงียบงันโรยตัวลงบนสะพาน—เหลือเพียงเสียงลมและเหล็กคราง โซเรนจ้องสันสมุดที่ฉีกขาด... แล้วปลายดาบก็ค่อยๆ ร่วงลงแตะน้ำแข็ง"),
                                t("Soren's guard falls completely.",
                                  "โซเรนลดการ์ดลงทั้งหมดแล้ว"), "soren_blank_page"),
                            new WordOption(
                                t("\"Nothing worth reading. Let it drop into the gorge.\"",
                                  "\"ไม่มีอะไรน่าอ่านหรอก ทิ้งมันลงหุบเขาไปเถอะ\""), +1,
                                t("\"...Five years for an empty sheet.\"",
                                  "\"...ห้าปีเต็ม เพื่อกระดาษเปล่าแผ่นเดียว\""),
                                t("Soren exhales slowly, hollow and exhausted.",
                                  "โซเรนผ่อนลมหายใจช้าๆ อย่างว่างเปล่าและอ่อนล้า"), null),
                            new WordOption(
                                t("\"There's nothing left to explain.\"",
                                  "\"ไม่มีอะไรต้องอธิบายแล้ว\""), -1,
                                t("\"Then finish me like you finished him!\"",
                                  "\"งั้นก็ฆ่าผมให้จบเหมือนที่คุณทำกับพ่อผมเลย!\""),
                                t("Soren drives forward one last time!",
                                  "โซเรนโถมแทงเข้ามาเป็นครั้งสุดท้าย!"), null)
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
                    t("Mud-caked boots, eyeing your dry coat more than your throat.",
                      "รองเท้าเปื้อนโคลนเขรอะ สายตามันจ้องเสื้อโค้ตแห้งๆ มากกว่าคอหอยนายซะอีก"),
                    t("\"Empty your pockets, ferryman!\"",
                      "\"เทกระเป๋าออกมาให้หมด ไอ้คนแจวเรือ!\""),
                    new WordOption[]{
                        new WordOption(
                            t("Toss a dry ration crust into the reeds and step wide.",
                              "โยนขนมปังแห้งเข้าไปในกอหญ้าแล้วค่อยๆ ก้าวหลีก"), +2,
                            t("He snatches the crust and backs into the tall grass.",
                              "มันรีบคว้าขนมปังแล้วถอยหายกลับเข้าพงหญ้าสูงไป"),
                            t("The scavenger backs off—no blood needed.",
                              "โจรลุ่มน้ำยอมถอยไป—ไม่ต้องเสียเลือด"), null),
                        new WordOption(
                            t("\"Nothing worth bleeding for out here.\"",
                              "\"แถวนี้ไม่มีอะไรคุ้มให้มานองเลือดหรอก\""), +1,
                            t("\"Hmph... maybe not.\"",
                              "\"ฮึ... ก็อาจจะจริงของมึง\""),
                            t("He shifts his footing uneasily.",
                              "มันขยับเท้าไปมาอย่างลังเล"), null),
                        new WordOption(
                            t("\"Come take it.\"",
                              "\"แน่จริงก็เข้ามาเอาเองดิ\""), -1,
                            t("\"Gladly!\"",
                              "\"จัดให้เลยโว้ย!\""),
                            t("He lunges straight out of the tall grass!",
                              "มันพุ่งพรวดออกจากพงหญ้าสูงทันที!"), null)
                    }
                ))
            );

            case "gorge_prowler" -> new EnemyUnit(
                "gorge_prowler", "GORGE PROWLER", "Frost-Brush Ambush", "skel_rogue", false, false,
                72, 14, 7, 13, 42,
                EnumSet.of(DamageType.SLASH, DamageType.EMBER),
                EnumSet.of(DamageType.PIERCE),
                3,
                List.of(new CombatTell(
                    CombatTell.VisualCue.SHAKING_GRIP,
                    t("Frost rims his knife hilt; he hugs the snow-brush out of the wind.",
                      "เกล็ดน้ำแข็งเกาะด้ามมีดของมัน มันขดตัวหลบลมอยู่หลังพุ่มหิมะ"),
                    t("\"Pass is closed—drop your salt and firewood!\"",
                      "\"ทางปิดแล้ว—วางเกลือกับฟืนลงมาให้หมด!\""),
                    new WordOption[]{
                        new WordOption(
                            t("\"Keep your cloak dry and let me pass. I'm opening the weir up above.\"",
                              "\"เก็บเสื้อคลุมไว้ให้อุ่นแล้วปล่อยฉันผ่านไปเถอะ ฉันกำลังขึ้นไปเปิดประตูน้ำข้างบน\""), +2,
                            t("He squints up the glacier mist and lowers the knife.",
                              "มันหรี่ตามองหมอกธารน้ำแข็งด้านบนแล้วลดมีดลง"),
                            t("He eases back into the scrub.",
                              "มันถอยหลบกลับเข้าไปในพุ่มไม้หิมะ"), null),
                        new WordOption(
                            t("\"I'm not carrying coal or coin.\"",
                              "\"ฉันไม่มีทั้งถ่านทั้งเงินติดตัวหรอก\""), +1,
                            t("\"Everyone says that...\"",
                              "\"ใครผ่านมาก็พูดงี้หมดแหละวะ...\""),
                            t("He hesitates, shivering in the draft.",
                              "มันลังเล ตัวสั่นในกระแสลมหนาว"), null),
                        new WordOption(
                            t("\"Step out of the bushes and fight.\"",
                              "\"มุดหัวออกจากพุ่มมาสู้กันเลยดีกว่า\""), -1,
                            t("\"Your funeral!\"",
                              "\"รนหาที่ตายเองนะมึง!\""),
                            t("He dashes straight through the frost-scrub!",
                              "มันพุ่งฝ่าพุ่มน้ำแข็งเข้ามา!"), null)
                    }
                ))
            );

            case "snow_marauder" -> new EnemyUnit(
                "snow_marauder", "SNOW MARAUDER", "Starved Pass Brute", "orc_warrior", false, false,
                94, 17, 9, 13, 56,
                EnumSet.of(DamageType.PIERCE, DamageType.EMBER),
                EnumSet.of(DamageType.BLUNT),
                3,
                List.of(new CombatTell(
                    CombatTell.VisualCue.EYES_AVERTED,
                    t("Ration tags dangle torn from his belt; ribs hollow under a patched coat.",
                      "ป้ายปันส่วนขาดวิ่นห้อยอยู่ข้างเอว ร่างผอมโซใต้เสื้อโค้ตปะชุน"),
                    t("\"Granary's locked tight! Hand over whatever's in your bag!\"",
                      "\"แม่งเอ๊ย ยุ้งฉางก็ล็อกสนิท! มีอะไรในย่ามส่งมาให้หมด!\""),
                    new WordOption[]{
                        new WordOption(
                            t("\"Granary's opening once the weir lifts. Don't throw your life away in a snowdrift.\"",
                              "\"เดี๋ยวประตูน้ำเปิด ยุ้งฉางก็เปิดด้วย อย่ามาทิ้งชีวิตกลางกองหิมะเลย\""), +2,
                            t("\"...You mean that? Fine. Clear off before I change my mind.\"",
                              "\"...พูดจริงเหรอวะ? เออ รีบไสหัวไปก่อนกูเปลี่ยนใจ\""),
                            t("The marauder lowers his club quietly.",
                              "โจรหิวหิมะลดกระบองลงเงียบๆ"), null),
                        new WordOption(
                            t("\"Take a breath—I'm not with the Keep.\"",
                              "\"ใจเย็นก่อน—ฉันไม่ได้อยู่ฝ่ายป้อม\""), +1,
                            t("\"Could've fooled me...\"",
                              "\"ดูทรงก็ไม่น่าไว้ใจหรอก...\""),
                            t("He lowers his shoulders slightly.",
                              "ไหล่เขาลดระดับลงเล็กน้อย"), null),
                        new WordOption(
                            t("\"Try taking it off me.\"",
                              "\"เก่งจริงก็ลองแย่งไปดิ\""), -1,
                            t("\"Freeze in the snow, then!\"",
                              "\"งั้นก็แข็งตายตรงนี้แหละมึง!\""),
                            t("He charges furiously through the drifts!",
                              "มันพุ่งฝ่ากองหิมะเข้ามาอย่างบ้าคลั่ง!"), null)
                    }
                ))
            );

            case "siege_remnant" -> new EnemyUnit(
                "siege_remnant", "GLACIER WRAITH", "Frost-Weir Apparition", "skel_mage", false, false,
                116, 19, 11, 14, 76,
                EnumSet.of(DamageType.EMBER, DamageType.CHIME),
                EnumSet.of(DamageType.PIERCE),
                3,
                List.of(new CombatTell(
                    CombatTell.VisualCue.GUARD_FLINCH,
                    t("Pale runic frost curls inside its tattered red cloak; an old iron Kalt watch-bell dangles from its belt.",
                      "ไอเยือกแข็งอาถรรพ์พวยพุ่งจากผ้าคลุมแดงขาดวิ่น ระฆังเฝ้ายามเหล็กเก่าจากคาลท์ห้อยแกว่งอยู่ข้างเอว"),
                    t("\"No one crosses the weir without paying Kalt's winter debt...\"",
                      "\"ไม่มีใครข้ามเขื่อนเหมันต์ได้... หากยังไม่ชดใช้หนี้หน้าหนาวแห่งคาลท์...\""),
                    new WordOption[]{
                        new WordOption(
                            t("\"The siege ended five winters ago. Let the cold rest.\"",
                              "\"ศึกคาลท์มันจบไปตั้งแต่ห้าหน้าหนาวก่อนแล้ว ปล่อยความหนาวเย็นนี้พักเถอะ\""), +2,
                            t("The frost-light beneath the cowl dims into quiet snow.",
                              "แสงเย็นเยียบใต้ผ้าคลุมค่อยๆ หรี่ดับกลายเป็นเกล็ดหิมะเงียบงัน"),
                            t("The wraith drifts backward into the snowfall.",
                              "ภูตเขื่อนเหมันต์ลอยถอยสลายไปกับหิมะ"), null),
                        new WordOption(
                            t("\"I'm lifting the sluice above Veyr—no one else has to freeze.\"",
                              "\"ฉันกำลังขึ้นไปเปิดเขื่อนเหมันต์—จะไม่มีใครต้องหนาวตายอีก\""), +1,
                            t("\"...The iron gears still groan...\"",
                              "\"...ฟันเฟืองเหล็กยังคงครางไม่หยุด...\""),
                            t("Its glacial chill eases slightly.",
                              "ไอเย็นรอบกายมันอ่อนลงเล็กน้อย"), null),
                        new WordOption(
                            t("\"Vanish back into the gorge.\"",
                              "\"ไสหัวกลับลงเหวไปซะ\""), -1,
                            t("\"Then freeze with the rest!\"",
                              "\"งั้นก็แข็งตายไปพร้อมกันเลย!\""),
                            t("Frost arcs violently from its sleeves!",
                              "เกล็ดน้ำแข็งพุ่งซัดออกจากแขนเสื้ออย่างเกรี้ยวกราด!"), null)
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
