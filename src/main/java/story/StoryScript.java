package story;

import combat.CombatTell;
import combat.CombatTell.WordOption;
import combat.DamageType;
import combat.EnemyUnit;
import entity.Player;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import util.TsvDialogueLoader;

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
    private static String d(String nodeId, String en, String th) { return TsvDialogueLoader.text(nodeId, en, th); }

    public static List<DialogueNode> buildNpcDialogue(String npcId, Player p, StoryState st) {
        List<DialogueNode> lines = new ArrayList<>();
        boolean cold = p.isForceRoute();

        switch (npcId) {
            case "courier_npc" -> {
                lines.add(new DialogueNode(t("Frostbitten Courier", "คนส่งสารตัวแข็ง"),
                    d("ACT1_COURIER_01",
                      "Don't bother taking my boots off... fingers are already stiff. Here—catch this before I drop it in the river.",
                      "ไม่ต้องมาถอดบู๊ตให้ข้าหรอก... นิ้วมันชาจนขยับไม่ได้แล้ว เอ้านี่—รับไว้ที เดี๋ยวข้าทำหลุดมือตกน้ำซะก่อน"), "m_grunt"));
                lines.add(new DialogueNode(t("Bram", "บราม"),
                    d("ACT1_COURIER_02",
                      "(A black iron coin stamped with three tiny ink dots. Rule One: Close the road. Nobody south of the glacier should know that mark.)",
                      "(เหรียญเหล็กดำตอกจุดหมึกสามจุด... กฎข้อหนึ่ง: ปิดเส้นทาง ไม่ควรมีใครทางใต้ธารน้ำแข็งรู้จักสัญลักษณ์นี้)"), null));
                lines.add(new DialogueNode(t("Frostbitten Courier", "คนส่งสารตัวแข็ง"),
                    d("ACT1_COURIER_03",
                      "Veyr's frozen solid. Some pale kid up in the Keep locked the Frost-Weir with three iron ward keys. Your doctor woman—Hana—saw the coin at dawn and marched straight up the pass alone.",
                      "เวียร์โดนแช่แข็งตายทั้งเมืองแล้ว มีไอ้เด็กหน้าซีดอยู่บนป้อมล็อกเขื่อนผนึกเหมันต์ด้วยกุญแจสามดอก หมอผู้หญิงของเอ็ง—ฮานะน่ะ—พอเห็นเหรียญนี้ตอนเช้ามืดก็เดินดุ่มๆ ขึ้นเขาไปคนเดียวเลย"), "m_confirm"));
                lines.add(new DialogueNode(t("Frostbitten Courier", "คนส่งสารตัวแข็ง"),
                    d("ACT1_COURIER_04",
                      "Told me to keep my coat dry and stay off the ice. If you're going after her, take the extra fever-bark tonic she dropped by the pier.",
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
                          "(ข้อนิ้วม่วงคล้ำ เสื้อกั๊กบางเฉียบสั่นงกๆ เขาไม่ได้เฝ้าสะพานเพราะภักดีหรอก—เขากำลังขวางฉันกับลังถ่านหินแห้งข้างหลังต่างหาก)"), null));
                    String vossVoice = StoryDataLoader.sceneClassVoice("voss_npc", p.playerClass);
                    lines.add(new DialogueNode(t("Bram", "บราม"),
                        !vossVoice.isEmpty() ? vossVoice : t("(Keep steady. Read his grip first.)", "(ตั้งสติ อ่านมือเขาก่อน)"),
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
                        StoryDataLoader.text("microStories", "edith_hana_trace",
                            t("Look at my splinted wrist—your lowland doctor stopped to bind my frostbite before sunrise, refused coin, and marched straight toward the Keep.",
                              "ดูข้อมือฉันสิ แม่หมอเมืองล่างแวะดามแผลหิมะกัดให้ฉันก่อนฟ้าสาง ไม่ยอมรับเงินสักแดง แล้วเดินดุ่มขึ้นไปทางป้อมเลย")), "f_confirm"));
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
                    String martaVoice = StoryDataLoader.sceneClassVoice("marta_npc", p.playerClass);
                    if (!martaVoice.isEmpty()) {
                        lines.add(new DialogueNode(t("Bram", "บราม"), martaVoice, null));
                    }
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
                    String dainVoice = StoryDataLoader.sceneClassVoice("dain_npc", p.playerClass);
                    if (!dainVoice.isEmpty()) {
                        lines.add(new DialogueNode(t("Bram", "บราม"), dainVoice, null));
                    }
                    lines.add(new DialogueNode(t("Capt. Dain (Barracks Warden)", "กัปตันเดน (ผู้คุมค่ายทหาร)"),
                        t("It's the dead Kalt captain's boy. Seventeen years old, quoting the notebook you dropped in the mud line by line. Go on—draw steel and put an old dog down.",
                          "แม่งคือลูกชายของนายกองคาลท์ที่ตายคืนนั้น อายุเพิ่งสิบเจ็ด แต่ท่องสมุดแผนศึกเวรๆ ที่มึงทำตกไว้ในโคลนเป๊ะทุกบรรทัด เอาดิ—ชักดาบออกมาจบๆ เรื่องหมาแก่ตัวนี้ซะที ไอ้สัส!"),
                        "m_shout", null, "dain", false, false, false, false, false));
                }
            }

            case "hana_keep" -> {
                st.spokeToHanaInKeep = true;
                lines.add(new DialogueNode(t("Hana (Lowland Doctor)", "ฮานะ (หมอเมืองล่าง)"),
                    d("ACT3_HANA_01",
                      "Honestly, Bram. I leave for twelve hours and you climb a glacier with your old sword tucked under your coat. Let me see your hands.",
                      "ให้ตายสิบราม ฉันไม่อยู่แค่ครึ่งวัน นายก็แบกดาบเก่าซ่อนใต้เสื้อปีนธารน้ำแข็งตามขึ้นมาเลยเนี่ยนะ... ยื่นมือมาดูหน่อยสิ"), "f_greet"));
                lines.add(new DialogueNode(t("Bram", "บราม"),
                    d("ACT3_HANA_02", "Are you hurt? He locked you behind iron bars in the cold.",
                      "เจ็บตรงไหนหรือเปล่า เขาขังเธอไว้หลังลูกกรงเหล็กกลางอากาศหนาวขนาดนี้"), "m_confirm"));
                lines.add(new DialogueNode(t("Hana (Lowland Doctor)", "ฮานะ (หมอเมืองล่าง)"),
                    d("ACT3_HANA_03",
                      "He wouldn't touch a healer—even brought me two wool blankets before turning the bolt. He's seventeen, half-starved for sleep, and reciting your old siege rules like scripture.",
                      "เขาไม่กล้าแตะตัวหมอหรอก—ก่อนลงกลอนยังหอบผ้าห่มขนสัตว์มาให้ตั้งสองผืนแน่ะ เด็กอายุแค่สิบเจ็ด อดนอนจนขอบตาดำ แล้วก็เอาแต่ท่องกฎล้อมเมืองเก่าของนายเหมือนคัมภีร์ศักดิ์สิทธิ์"), "f_confirm"));
                if (st.hanaTracesFound() >= 3) {
                    lines.add(new DialogueNode(t("Hana (Lowland Doctor)", "ฮานะ (หมอเมืองล่าง)"),
                        d("ACT3_HANA_TRACES_ACK",
                          "You followed every trace I left—the laborer's splint in the square, my sedative vial by the brazier, even the wool ribbon on the Keep latch. You really didn't rush blind up the pass this time, Bram.",
                          "นายเก็บทุกร่องรอยที่ฉันทิ้งไว้เลยนะ—ผ้าดามข้อมือคนงานกลางลาน ขวดยาข้างเตาถ่าน ยันริบบิ้นเสื้อตรงกลอนป้อม... คราวนี้นายไม่ได้วิ่งตาบอดขึ้นมาแบบเมื่อก่อนแล้วจริงๆ บราม"), "f_greet"));
                }
                lines.add(new DialogueNode(t("Hana (Lowland Doctor)", "ฮานะ (หมอเมืองล่าง)"),
                    d("ACT3_HANA_04",
                      "Stop hiding behind that ferryman guilt, Bram. Leaving a twelve-year-old alive beside his dead father with a siege manual on the floor wasn't mercy—it was running away.",
                      "พอเถอะบราม เลิกเอาคราบคนแจวเรือมาหลบหลังความรู้สึกผิดได้แล้ว ทิ้งเด็กสิบสองขวบไว้ข้างศพพ่อพร้อมสมุดแผนศึกตกอยู่บนพื้น มันไม่เรียกว่าเมตตาหรอก—นั่นมันวิ่งหนีชัดๆ"), "f_refusal"));
                // Mandatory Act III 3-Branch Mirror Beat (SPRING_MELT vs THE_DEBT vs RULE_FOUR) from act3.tsv!
                String mirrorId = (p.killCount >= 2 || (p.forceCount >= 8 && p.calm < 45)) ? "ACT3_HANA_MIRROR_RELAPSE"
                    : ((p.killCount == 0 && st.sparedWardens() >= 2 && p.forceCount < 8 && p.calm >= 58) ? "ACT3_HANA_MIRROR_MERCY" : "ACT3_HANA_MIRROR_DEBT");
                String mirrorLine = TsvDialogueLoader.textOrEmpty(mirrorId);
                if (!mirrorLine.isEmpty()) {
                    lines.add(new DialogueNode(t("Hana (Lowland Doctor)", "ฮานะ (หมอเมืองล่าง)"),
                        mirrorLine, "ACT3_HANA_MIRROR_RELAPSE".equals(mirrorId) ? "f_refusal" : "f_confirm"));
                }
                lines.add(new DialogueNode(t("Hana (Lowland Doctor)", "ฮานะ (หมอเมืองล่าง)"),
                    d("ACT3_HANA_OUTRO",
                      "Soren isn't hunting blind revenge. He's trying to pass your test. Walk across the hall and sit at his table—and don't lie to him.",
                      "โซเรนไม่ได้แค้นแบบคนเสียสติหรอก เขากำลังพยายามสอบให้ผ่านบททดสอบของนายอยู่ เดินข้ามโถงไปนั่งคุยกับเขาที่โต๊ะซะ—แล้วห้ามโกหกเขาเด็ดขาดนะ"), "f_farewell",
                    null, null, true, true, false, false, false));
            }

            case "soren_warroom" -> {
                if (!st.spokeToHanaInKeep) {
                    lines.add(new DialogueNode(t("Soren (Commander)", "โซเรน (ผู้บัญชาการ)"),
                        d("ACT3_SOREN_GATE_HANA",
                          "Before we talk across this table, Ledger—walk across the hall to the west infirmary. Your healer's been waiting to tell you what kind of man climbed up my stairs.",
                          "ก่อนเราจะมานั่งคุยกันบนโต๊ะนี้ เดอะเล็ดเจอร์—เดินข้ามโถงไปห้องพยาบาลฝั่งตะวันตกก่อนสิ หมอของคุณรอจะบอกอยู่ว่าคนแบบไหนที่เพิ่งเดินขึ้นบันไดของผมมา"), "m_greet"));
                    return lines;
                }
                st.spokeToSorenInKeep = true;
                lines.add(new DialogueNode(t("Soren (Commander)", "โซเรน (ผู้บัญชาการ)"),
                    d("ACT3_SOREN_01",
                      "Three iron ward keys. You came up faster than the ledger estimated—though you always were neat about timing, Ledger.",
                      "กุญแจผนึกครบสามดอก... ขึ้นมาถึงเร็วกว่าที่ผมคำนวณไว้เยอะเลยนะ สมกับเป็น 'เดอะเล็ดเจอร์' ที่ไม่เคยพลาดเรื่องเวลา"), "m_greet"));
                String sorenVoice = StoryDataLoader.sceneClassVoice("soren_warroom", p.playerClass);
                if (!sorenVoice.isEmpty()) {
                    lines.add(new DialogueNode(t("Bram", "บราม"), sorenVoice, null));
                }
                lines.add(new DialogueNode(t("Bram", "บราม"),
                    d("ACT3_SOREN_02",
                      "You moved the wooden vanguard markers two inches north. Royal scouts are already past the lowland bend.",
                      "นายขยับหมากทัพหน้าขึ้นเหนือไปสองนิ้ว หน่วยลาดตระเวนทัพหลวงพ้นโค้งน้ำเมืองล่างมาแล้วสินะ"), "m_confirm"));
                lines.add(new DialogueNode(t("Soren (Commander)", "โซเรน (ผู้บัญชาการ)"),
                    d("ACT3_SOREN_03",
                      "Good. You haven't lost your eyes. Eight hundred royal spears marching up the pass before dusk—and a valley town sealed solid under ten feet of frost.",
                      "ดี ตาคุณยังไม่ทื่อลง หอกทัพหลวงแปดร้อยเล่มกำลังเดินทัพขึ้นมาถึงช่องเขาก่อนพลบค่ำ—ส่วนเมืองในหุบเขาก็ถูกผนึกตายใต้น้ำแข็งหนาสิบฟุต"), "m_confirm"));
                lines.add(new DialogueNode(t("Soren (Commander)", "โซเรน (ผู้บัญชาการ)"),
                    cold ? t("Word reached the Keep about the blood you left behind on the stairs. My father died believing men like you had limits. You just proved your own notebook right.",
                             "ข่าวรอยเลือดที่คุณทิ้งไว้ตามขั้นบันไดขึ้นมาถึงป้อมแล้ว พ่อผมตายโดยเชื่อว่าคนอย่างคุณยังมีขีดจำกัด... คุณเพิ่งพิสูจน์เองว่าสมุดของคุณมันถูกทุกบรรทัด")
                         : t("You kept your hands open on the way up. Interesting move. Let's see how long patience holds when the Frost-Weir drops.",
                             "คุณแบมือเปล่าเดินขึ้นมาตลอดทางเลยนะ... หมากตานี้น่าสนใจดี มาดูกันว่าความอดทนจะยืนระยะได้แค่ไหน ตอนที่เขื่อนผนึกเหมันต์ถล่มลงมา"),
                    "m_refusal"));
                lines.add(new DialogueNode(t("Soren (Commander)", "โซเรน (ผู้บัญชาการ)"),
                    d("ACT3_SOREN_ENDGAME",
                      "When those horns sound, I drop the sluice—burying the vanguard, Veyr, and myself under glacier ice. Because in your notebook, there is no exit except mutual ruin. Meet me on the Sluice Bridge.",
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
                    t("Water's running cold off the glacier early this year. Spotted a starving scavenger rummaging by the mossy log along the east creek bank.",
                      "ปีนี้น้ำละลายจากธารน้ำแข็งลงมาเย็นไวชะมัด เมื่อกี้ยังเห็นโจรลุ่มน้ำหิวโซไปคุ้ยของอยู่แถวขอนไม้ตะไคร่ริมตลิ่งฝั่งตะวันออกอยู่เลย"), "m_greet"));
                lines.add(new DialogueNode(t("Garrick (River Angler)", "การ์ริก (คนตกปลา)"),
                    t("Courier dropped something heavy out there before collapsing on the pier. You don't even have to fight the poor bastard—toss him a dry crust and he'll bolt.",
                      "คนส่งสารน่าจะทำของหล่นไว้แถวนั้นก่อนมาล้มบนท่าเรือ ไม่ต้องถึงขั้นฟันมันก็ได้—โยนขนมปังแห้งให้เดี๋ยวมันก็เผ่นเอง"), "m_confirm"));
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
                    t("Saw a marsh raider poking around the east creek log right after the courier stumbled in. Worth checking what the boy dropped before you head up the pass.",
                      "เห็นโจรลุ่มน้ำไปด้อมๆ มองๆ แถวขอนไม้ฝั่งตะวันออกตอนคนส่งสารล้มพอดี ลองแวะไปดูหน่อยว่าเด็กนั่นทำอะไรตกไว้ก่อนขึ้นเขา"), "m_confirm"));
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
                if (killedVoss || cold) {
                    lines.add(new DialogueNode(t("Tomasz (Veyr Townsperson)", "โทมัสซ์ (ชาวเมืองเวียร์)"),
                        t("Keep walking, lowlander. Half the square heard what happened on the bridge—nobody wants trouble on these steps.",
                          "รีบเดินผ่านไปเลยนะคนเมืองล่าง คนครึ่งจัตุรัสรู้หมดแล้วว่าเกิดอะไรขึ้นบนสะพาน—ไม่มีใครอยากมีเรื่องแถวนี้หรอก"), "m_refusal"));
                } else {
                    lines.add(new DialogueNode(t("Tomasz (Veyr Townsperson)", "โทมัสซ์ (ชาวเมืองเวียร์)"),
                        t("Been shoveling these stone steps since dawn just to keep the granary lane open. Some starving drifter's holed up by the northwest snowbank—careful if you climb up there.",
                          "โกยหิมะบนบันไดหินมาตั้งแต่เช้ามืดเพื่อเปิดทางไปยุ้งฉาง มีคนจรจัดอดโซไปซุ่มอยู่ตรงเนินหิมะฝั่งตะวันตกเฉียงเหนือ—ระวังด้วยถ้าจะเดินขึ้นไป"), "m_greet"));
                    lines.add(new DialogueNode(t("Tomasz (Veyr Townsperson)", "โทมัสซ์ (ชาวเมืองเวียร์)"),
                        StoryDataLoader.text("microStories", "tomasz_dain_crest",
                            t("Before you head east to the Barracks: the scarred captain by the gate wears an old hammered crow crest from Kalt five winters back.",
                              "ก่อนเดินไปค่ายทหารฝั่งตะวันออก: นายกองมีแผลเป็นหน้าประตูน่ะ สวมตราอีกาเหล็กเก่าจากศึกคาลท์เมื่อห้าปีก่อนเป๊ะ")), "m_confirm"));
                }
            }

            case "mire_scavenger", "gorge_prowler", "snow_marauder", "siege_remnant" -> {
                String speaker = StoryDataLoader.encounterText(npcId, "name", npcId);
                if (st.defeatedRoaming.contains(npcId)) {
                    lines.add(new DialogueNode(speaker,
                        StoryDataLoader.encounterText(npcId, "cleared", t("The snowbank stands quiet.", "เนินหิมะเงียบสงบลงแล้ว")), null));
                } else {
                    lines.add(new DialogueNode(speaker,
                        StoryDataLoader.encounterText(npcId, "intro", t("Stay back!", "ถอยไป!")),
                        "m_shout", null, npcId, false, false, false, false, false));
                }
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
        String xpTag = " (+" + xp + " EXP" + (leveled ? t(" - Level Up -> Lv.", " · เลเวลอัป -> Lv.") + p.stats.level + "!" : "") + ")";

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

            case "mire_scavenger", "gorge_prowler", "snow_marauder", "siege_remnant" -> {
                String sp = StoryDataLoader.encounterText(enemyId, "name", enemyId);
                String line = StoryDataLoader.encounterText(enemyId, spared ? "mercyPost" : "killPost",
                    spared ? t("They step aside quietly.", "อีกฝ่ายยอมถอยหลบไปเงียบๆ") : t("Only winter wind answers.", "มีเพียงลมหนาวที่พัดตอบ"));
                String bonus = (spared && ("gorge_prowler".equals(enemyId) || "snow_marauder".equals(enemyId)))
                    ? t(" (+1 Fever-Bark Tonic)", " (+1 ยาต้มเปลือกหลิว)") : "";
                lines.add(new DialogueNode(sp, line + bonus + xpTag, spared ? "m_confirm" : null));
            }

            default -> lines.add(new DialogueNode(t("After the Encounter", "หลังจบการปะทะ"),
                t(spared ? "The tension eases into quiet winter air." : "Only the mountain wind answers.",
                  spared ? "บรรยากาศตึงเครียดค่อยๆ คลายลงท่ามกลางลมหนาว" : "มีเพียงเสียงลมภูเขาที่พัดตอบกลับมา") + xpTag, null));
        }
        return lines;
    }

    public static EnemyUnit createEnemy(String enemyId) {
        return switch (enemyId) {
            case "voss" -> buildEnemy("voss", "VOSS", "Bridge Guard", "rogue", true, false,
                76, 13, 6, 11, 54, EnumSet.of(DamageType.BLUNT, DamageType.CHIME), EnumSet.of(DamageType.PIERCE), 4);
            case "ration_lookout" -> buildEnemy("ration_lookout", "RATION LOOKOUT", "Veyr Militia", "orc_rogue", false, false,
                68, 14, 7, 13, 52, EnumSet.of(DamageType.EMBER, DamageType.SLASH), EnumSet.of(DamageType.BLUNT), 3);
            case "marta" -> buildEnemy("marta", "MARTA", "Granary Warden", "marta", true, true,
                116, 16, 10, 11, 78, EnumSet.of(DamageType.PIERCE, DamageType.EMBER, DamageType.CHIME), EnumSet.of(DamageType.SLASH, DamageType.BLUNT), 5);
            case "kalt_deserter" -> buildEnemy("kalt_deserter", "KALT DESERTER", "Old 3rd Company", "skel_warrior", false, false,
                92, 16, 9, 12, 60, EnumSet.of(DamageType.BLUNT, DamageType.CHIME, DamageType.EMBER), EnumSet.of(DamageType.PIERCE), 3);
            case "dain" -> buildEnemy("dain", "CAPT. DAIN", "Barracks Warden", "knight", true, false,
                142, 19, 12, 11, 96, EnumSet.of(DamageType.CHIME, DamageType.EMBER, DamageType.BLUNT), EnumSet.of(DamageType.SLASH, DamageType.PIERCE), 5);
            case "soren" -> buildEnemy("soren", "SOREN", "The Ledger's Heir", "soren", true, false,
                235, 22, 13, 15, 160, EnumSet.of(DamageType.CHIME, DamageType.BLUNT, DamageType.EMBER), EnumSet.of(DamageType.SLASH, DamageType.PIERCE), 6);
            case "mire_scavenger" -> buildEnemy("mire_scavenger", "MARSH SCAVENGER", "Riverbank Raider", "orc_rogue", false, false,
                52, 11, 5, 10, 38, EnumSet.of(DamageType.EMBER, DamageType.BLUNT), EnumSet.noneOf(DamageType.class), 2);
            case "gorge_prowler" -> buildEnemy("gorge_prowler", "GORGE PROWLER", "Stranded Scout", "skel_rogue", false, false,
                72, 14, 7, 13, 52, EnumSet.of(DamageType.SLASH, DamageType.EMBER), EnumSet.of(DamageType.PIERCE), 3);
            case "snow_marauder" -> buildEnemy("snow_marauder", "SNOW MARAUDER", "Starved Drifter", "orc_warrior", false, false,
                94, 17, 9, 13, 64, EnumSet.of(DamageType.PIERCE, DamageType.EMBER), EnumSet.of(DamageType.BLUNT), 3);
            case "siege_remnant" -> buildEnemy("siege_remnant", "GLACIER WRAITH", "Frost-Weir Echo", "skel_mage", false, false,
                116, 19, 11, 14, 84, EnumSet.of(DamageType.EMBER, DamageType.CHIME), EnumSet.of(DamageType.PIERCE), 3);
            default -> createEnemy("mire_scavenger");
        };
    }

    private static EnemyUnit buildEnemy(String id, String name, String title, String spriteKey,
                                        boolean humanBoss, boolean femaleVoice,
                                        int hp, int atk, int def, int spd, int xp,
                                        EnumSet<DamageType> weak, EnumSet<DamageType> resist, int trustGoal) {
        List<CombatTell> tells = StoryDataLoader.loadEnemyTells(id);
        if (tells == null || tells.isEmpty()) {
            tells = List.of(new CombatTell(CombatTell.VisualCue.BREATH_CATCH,
                t("They watch your hands warily.", "อีกฝ่ายจับตาดูมือของคุณอย่างระแวง"),
                t("\"Stay back.\"", "\"ถอยไป!\""),
                new WordOption[]{
                    new WordOption(t("\"Lower your weapon. Nobody needs to bleed.\"", "\"ลดอาวุธลงเถอะ ไม่จำเป็นต้องนองเลือด\""), +2,
                        t("\"...Fine.\"", "\"...ก็ได้\""), t("Their stance eases.", "ท่ายืนของอีกฝ่ายผ่อนคลายลง"), null),
                    new WordOption(t("\"Let's talk plainly.\"", "\"คุยกันดีๆ เถอะ\""), +1,
                        t("\"Say it fast.\"", "\"พูดมาเร็วๆ\""), t("They hesitate.", "อีกฝ่ายลังเล"), null),
                    new WordOption(t("\"Step aside.\"", "\"หลีกไป\""), -1,
                        t("\"Make me!\"", "\"แน่จริงก็เข้ามา!\""), t("They brace to strike!", "อีกฝ่ายตั้งท่าฟาดทันที!"), null)
                }));
        }
        return new EnemyUnit(id, name, title, spriteKey, humanBoss, femaleVoice,
            hp, atk, def, spd, xp, weak, resist, trustGoal, tells);
    }
}