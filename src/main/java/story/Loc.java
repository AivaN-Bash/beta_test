package story;

import combat.DamageType;
import combat.Difficulty;
import entity.PlayerClass;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;
import ui.Theme;
import world.MapId;

/**
 * Runtime EN <-> TH Localization Core for THE LEDGER OF VEYR:
 *  - Instant live language toggling (Settings tab & Title Screen) with persisted user preference
 *  - Natural, human, Genshin/HSR-grade Thai writing tailored to each character's personality
 *  - Zero mutation of internal IDs/markers so save files, portrait lookup, and map logic never break
 */
public final class Loc {
    public enum Lang { EN, TH }

    private static final String SETTINGS_FILE = "ledger_settings.properties";
    private static Lang current = Lang.EN;

    static {
        loadSavedLang();
    }

    private Loc() {}

    public static Lang get() { return current; }
    public static boolean isThai() { return current == Lang.TH; }

    public static String t(String en, String th) {
        return current == Lang.TH ? th : en;
    }

    public static void set(Lang lang) {
        if (lang == null) return;
        current = lang;
        Theme.applyLanguage(current == Lang.TH);
        saveLang();
    }

    public static void toggle() {
        set(current == Lang.TH ? Lang.EN : Lang.TH);
    }

    private static void loadSavedLang() {
        File f = new File(SETTINGS_FILE);
        if (!f.exists()) return;
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(f)) {
            props.load(in);
            String val = props.getProperty("lang", "EN").trim().toUpperCase();
            current = "TH".equals(val) ? Lang.TH : Lang.EN;
        } catch (Exception ignored) {}
    }

    private static void saveLang() {
        Properties props = new Properties();
        props.setProperty("lang", current.name());
        try (FileOutputStream out = new FileOutputStream(SETTINGS_FILE)) {
            props.store(out, "The Ledger of Veyr — User Settings");
        } catch (Exception ignored) {}
    }

    // ---- MAPS ----
    public static String mapTitle(MapId id) {
        if (!isThai() || id == null) return id == null ? "" : id.title;
        return switch (id) {
            case LOWLAND_PIER     -> "ท่าเรือเมืองล่าง";
            case GORGE_BRIDGE     -> "สะพานหุบเขาน้ำแข็ง";
            case VEYR_GRANARY     -> "ลานยุ้งฉางเวียร์";
            case VEYR_BARRACKS    -> "ค่ายทหารเก่าเวียร์";
            case VEYR_KEEP        -> "ป้อมปราการเวียร์";
            case SLUICE_BRIDGE    -> "สะพานประตูน้ำแข็ง";
            case RIVERSIDE_TAVERN -> "โรงเตี๊ยมขอนไม้";
            case HANA_CLINIC      -> "คลินิกของฮานะ";
            case BRAM_HOME        -> "กระท่อมของบราม";
        };
    }

    public static String mapSubtitle(MapId id) {
        if (!isThai() || id == null) return id == null ? "" : id.subtitle;
        return switch (id) {
            case LOWLAND_PIER     -> "เชือกแพข้ามฟาก โรงเตี๊ยมขอนไม้ และคลินิกของฮานะ";
            case GORGE_BRIDGE     -> "กฎข้อหนึ่ง — ยึดสะพานหินแคบเหนือเหวน้ำแข็ง";
            case VEYR_GRANARY     -> "กฎข้อสอง — ปันส่วนข้าวสารกลางหิมะ";
            case VEYR_BARRACKS    -> "กฎข้อสาม — เงาอดีตจากคาลท์ในลมหนาว";
            case VEYR_KEEP        -> "ห้องพยาบาลเย็นเฉียบและห้องยุทธการหิน";
            case SLUICE_BRIDGE    -> "ทางเดินแคบเหนือประตูน้ำและกว้านเหล็ก";
            case RIVERSIDE_TAVERN -> "เตาผิงอุ่นๆ ถ้วยดีบุก และข่าวลือจากช่องเขา";
            case HANA_CLINIC      -> "เปลือกไม้ลดไข้ ย่ามที่เปิดทิ้งไว้ และเตียงคนไข้";
            case BRAM_HOME        -> "กระดานหมากที่ยังเล่นไม่จบ กับตะขอดาบที่ว่างเปล่า";
        };
    }

    public static String mapAtmos(MapId id, String enFallback) {
        if (!isThai() || id == null) return enFallback;
        return switch (id) {
            case LOWLAND_PIER     -> "เชือกเรือเปียกน้ำ โคมไฟลานตลาด และประตูคลินิกของฮานะที่ไม่ได้ลงกลอนไว้";
            case RIVERSIDE_TAVERN -> "ไฟเตาผิงไม้โอ๊ค เสียงกระทบแก้วดีบุก และคนเดินทางที่ซุบซิบข่าวจากช่องเขา";
            case HANA_CLINIC      -> "กลิ่นเปลือกหลิวตากแห้ง แสงเช้าจางๆ กับย่ามยาของฮานะที่เปิดทิ้งไว้บนโต๊ะ";
            case BRAM_HOME        -> "พื้นไม้เรียบง่าย ขดเชือกป่าน และเก้าอี้สองตัวรอบกระดานหมากที่ยังเล่นค้างไว้";
            case GORGE_BRIDGE     -> "กฎข้อหนึ่ง: ยึดทางหินแคบ ไอหมอกเย็นจัดไหลบ่าลงมาจากซอกธารน้ำแข็ง";
            case VEYR_GRANARY     -> "กฎข้อสอง: อดอาหารคนโวยวาย เลี้ยงคนเชื่อฟัง หน้าต่างทุกบานปิดสนิทกลางหิมะ";
            case VEYR_BARRACKS    -> "กฎข้อสาม: เอาคนขี้ขลาดมาเฝ้าประตู หิมะสาดกองท่วมชั้นวางดาบเหล็ก";
            case VEYR_KEEP        -> "หิมะตกหนักกระทบหน้าต่าง เสียงไม้ลั่น และเสียงคนสองคนที่รออยู่ข้างใน";
            case SLUICE_BRIDGE    -> "เสียงแตรกองทัพหลวงก้องขึ้นมาจากหุบเขา น้ำแข็งเกาะลื่นตลอดทางเดินเหนือประตูน้ำ";
        };
    }

    // ---- CLASSES & STATS ----
    public static String className(PlayerClass c) {
        if (!isThai() || c == null) return c == null ? "" : c.displayName;
        return switch (c) {
            case LOCKWRIGHT     -> "คนแจวเรือข้ามฟาก";
            case DRIFTBLADE     -> "อดีตกุนซือศึก";
            case LANTERN_KEEPER -> "มือขวาหมอเมืองล่าง";
        };
    }

    public static String classSummary(PlayerClass c) {
        if (!isThai() || c == null) return c == null ? "" : c.summary;
        return switch (c) {
            case LOCKWRIGHT     -> "ถึกทนจากงานลากเชือกและไม้ซุง ฟาดทลายการ์ดหนักหน่วง จิตใจนิ่งรับแรงปะทะได้ดี";
            case DRIFTBLADE     -> "สัญชาตญาณเก่าจากศึกคาลท์ ฟันแทงไวเฉียบขาด แต่เสี่ยงหลุดกลับไปเย็นชาได้ง่าย";
            case LANTERN_KEEPER -> "ฝึกมือข้างคลินิกฮานะ ใช้ไฟถ่านและน้ำเสียงสงบอ่านสีหน้าคู่ต่อสู้ได้เฉียบคม";
        };
    }

    public static String classTierTitle(PlayerClass c, int tier, boolean forceRoute) {
        if (!isThai() || c == null) return c == null ? "" : c.titleForTier(tier, forceRoute);
        if (tier <= 1) return className(c);
        if (tier == 2) {
            return switch (c) {
                case LOCKWRIGHT     -> "ผู้เฝ้าช่องเขา";
                case DRIFTBLADE     -> "ทหารผ่านศึกคาลท์";
                case LANTERN_KEEPER -> "หมอยาทางหิมะ";
            };
        }
        return switch (c) {
            case LOCKWRIGHT     -> forceRoute ? "ผู้ทลายกำแพงเหล็ก" : "มือเปล่าผู้ไม่ถอย";
            case DRIFTBLADE     -> forceRoute ? "เดอะเล็ดเจอร์" : "ดาบในฝัก";
            case LANTERN_KEEPER -> forceRoute ? "เถ้าถ่านน้ำแข็ง" : "ผู้เยียวยาเหมันต์";
        };
    }

    // ---- DIFFICULTY & DAMAGE ----
    public static String diffLabel(Difficulty d) {
        if (!isThai() || d == null) return d == null ? "" : d.label;
        return switch (d) {
            case EASY   -> "ง่าย";
            case NORMAL -> "ปกติ";
            case HARD   -> "ยาก";
        };
    }

    public static String diffSummary(Difficulty d) {
        if (!isThai() || d == null) return d == null ? "" : d.summary;
        return switch (d) {
            case EASY   -> "ศัตรูเลเวลต่ำกว่าเรา แถมเห็นจุดอ่อนและจังหวะอ่านใจชัดเจน เล่นเสพเนื้อเรื่องสบายๆ";
            case NORMAL -> "เลเวลสูสีกัน ศัตรูเริ่มปรับแผนแก้ทางถ้าเราตีหรือกันซ้ำๆ";
            case HARD   -> "ศัตรูเลเวลสูงกว่าเรา +2 ถึง +3 แถมดักสวนทางถ้าเราเล่นซ้ำท่าเดิม ต้องอ่านเกมให้ขาด!";
        };
    }

    public static String dmgLabel(DamageType d) {
        if (!isThai() || d == null) return d == null ? "" : d.label;
        return switch (d) {
            case SLASH  -> "ฟัน";
            case PIERCE -> "แทง";
            case BLUNT  -> "กระแทก";
            case EMBER  -> "เปลวถ่าน";
            case CHIME  -> "เสียงสะกด";
        };
    }

    // ---- SKILLS ----
    public static String skillName(String id, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "blade_basic"   -> "ฟันธรรมดา";
            case "calm_chime"    -> "คุมลมหายใจ";
            case "ember_lantern" -> "สะเก็ดถ่านโคม";
            case "sluice_bar"    -> "เหล็กงัดเรือ";
            case "ward_brace"    -> "พันเชือกรับแรง";
            case "siege_ram"     -> "กฎข้อสี่: บดขยี้";
            case "iron_vow"      -> "มือเปล่าไร้กลอน";
            case "throat_cut"    -> "คมดาบคาลท์";
            case "seam_thrust"   -> "แทงรอยต่อเกราะ";
            case "flat_pommel"   -> "ด้ามดาบกระแทก";
            case "butcher_arc"   -> "ปิดบัญชีเลือด";
            case "sheathed_step" -> "ย่างก้าวเก็บฝัก";
            case "cinder_wick"   -> "ประกายไฟเตา";
            case "herb_wrap"     -> "พอกเปลือกไม้ลดไข้";
            case "oath_toll"     -> "เสียงก้องประตูน้ำ";
            case "pitch_pyre"    -> "เผาผลาญช่องเขา";
            case "lantern_truth" -> "ไส้ตะเกียงสว่าง";
            default              -> fallback;
        };
    }

    public static String skillDesc(String id, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "calm_chime"    -> "พูดด้วยน้ำเสียงนิ่งเรียบ โดนจุดอ่อน 'เสียงสะกด' ดับอารมณ์คลั่ง และไม่ฆ่าใคร";
            case "ember_lantern" -> "ซัดประกายน้ำมันตะเกียง โดนจุดอ่อน 'เปลวถ่าน' ให้ศัตรูเสียหลัก";
            case "sluice_bar"    -> "หวดขอเหล็กหนักหน่วง ทะลุการ์ดจุดอ่อน 'กระแทก' และทำลายท่าตั้งรับ";
            case "ward_brace"    -> "ตั้งหลักมั่นพร้อมพันแผล ฟื้น HP +34 และเพิ่มความนิ่งในใจ";
            case "siege_ram"     -> "พุ่งกระแทกไหล่แบบสู้ข้างถนน ทุบเกราะแตกยับแต่ความนิ่งในใจร่วงฮวบ";
            case "iron_vow"      -> "ยืนนิ่งเปิดฝ่ามือพร้อมฟื้น HP +26 สั่นคลอนความหวาดกลัวในใจศัตรู";
            case "throat_cut"    -> "สัญชาตญาณฟันไวจากศึกคาลท์ แรงจัด (ฟัน) แต่ดึงความเย็นชากลับมา";
            case "seam_thrust"   -> "แทงเสียบช่องว่างเกราะแม่นยำ (แทง)";
            case "flat_pommel"   -> "เอาด้ามดาบเคาะไม่เอาถึงตาย ทลายการ์ด (กระแทก) และท่าดาบมาตรฐาน";
            case "butcher_arc"   -> "ท่าสังหารสองจังหวะเย็นชาจากคาลท์ แรงมหาศาลแต่ทำลายความสงบในใจ";
            case "sheathed_step" -> "ปัดข้อมือปลดอาวุธพร้อมตั้งลมหายใจ ฟื้น HP +20 (แทง)";
            case "cinder_wick"   -> "สะบัดประกายถ่านแรงสูง โจมตีธาตุ 'เปลวถ่าน' รุนแรง";
            case "herb_wrap"     -> "ยาพอกเปลือกหลิวอุ่นสูตรฮานะ ฟื้น HP +38 และเพิ่มความนิ่ง";
            case "oath_toll"     -> "เคาะเหล็กก้องสะท้อนลมหนาว โจมตี 'เสียงสะกด' รุนแรงพร้อมดับความโกรธ";
            case "pitch_pyre"    -> "แผดเผาช่องเขาด้วยเปลวไฟรุนแรง แรงจัดแต่ทำให้จิตใจเย็นชาลง";
            case "lantern_truth" -> "ส่องฝ่าหมอกธารน้ำแข็ง ฟื้น HP +28 พร้อมโจมตี 'เสียงสะกด'";
            default              -> fallback;
        };
    }

    // ---- NPCS & ENEMIES ----
    public static String npcName(String npcId, String fallback) {
        if (!isThai() || npcId == null) return fallback;
        return switch (npcId) {
            case "courier_npc"     -> "คนส่งสารตัวแข็ง";
            case "aldric"          -> "อัลดริก";
            case "pier_peddler"    -> "โนรา";
            case "pier_angler"     -> "การ์ริก";
            case "tavern_barkeep"  -> "โรแวน";
            case "tavern_trader"   -> "เฮนริก";
            case "tavern_bargeman" -> "อริน";
            case "clinic_patient"  -> "ตาวิลเล็ม";
            case "voss_npc"        -> "วอสส์";
            case "veyr_villager"   -> "อีดิธ";
            case "veyr_shoveler"   -> "โทมัสซ์";
            case "ration_lookout"  -> "ยามตรวจเสบียง";
            case "marta_npc"       -> "มาร์ตา";
            case "kalt_deserter"   -> "ทหารหนีทัพคาลท์";
            case "dain_npc"        -> "กัปตันเดน";
            case "hana_keep"       -> "ฮานะ";
            case "soren_warroom", "soren_final" -> "โซเรน";
            default                -> fallback;
        };
    }

    public static String enemyName(String id, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "voss"           -> "วอสส์";
            case "ration_lookout" -> "ยามตรวจเสบียง";
            case "marta"          -> "มาร์ตา";
            case "kalt_deserter"  -> "ทหารหนีทัพคาลท์";
            case "dain"           -> "กัปตันเดน";
            case "soren"          -> "โซเรน";
            case "mire_scavenger" -> "โจรลุ่มน้ำ";
            case "gorge_prowler"  -> "นักซุ่มช่องเขา";
            case "snow_marauder"  -> "โจรหิวหิมะ";
            case "siege_remnant"  -> "เดนทัพคาลท์";
            default               -> fallback;
        };
    }

    public static String enemyTitle(String id, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "voss"           -> "ยามเฝ้าสะพาน";
            case "ration_lookout" -> "กองกำลังเมืองเวียร์";
            case "marta"          -> "ผู้คุมยุ้งฉาง";
            case "kalt_deserter"  -> "กองร้อยที่ 3 เดิม";
            case "dain"           -> "ผู้คุมค่ายทหาร";
            case "soren"          -> "ทายาทสมุดบัญชี";
            case "mire_scavenger" -> "โจรพงหญ้าริมน้ำ";
            case "gorge_prowler"  -> "มือมีดซุ่มพุ่มหิมะ";
            case "snow_marauder"  -> "คนเร่ร่อนอดโซ";
            case "siege_remnant"  -> "ทหารหลงทัพจากคาลท์";
            default               -> fallback;
        };
    }

    public static String enemyMood(String enMood) {
        if (!isThai() || enMood == null) return enMood;
        return switch (enMood) {
            case "Guard Lowered" -> "ลดอาวุธลงแล้ว";
            case "Reading Blade" -> "จ้องสวนกลับ!";
            case "Guard Cracked" -> "การ์ดแตก!";
            case "Bristling"     -> "เดือดดาล!";
            case "Shivering"     -> "สั่นสะท้าน";
            case "Cornered"      -> "จนตรอก";
            case "Hollow"        -> "ว่างเปล่า";
            case "Measured"      -> "เยือกเย็น";
            case "Hungry"        -> "หิวโซ";
            case "Alert"         -> "ระแวงภัย";
            case "Hesitant"      -> "เริ่มลังเล";
            case "Listening"     -> "กำลังตั้งใจฟัง";
            default              -> enMood;
        };
    }

    public static String intentLabel(String enLabel) {
        if (!isThai() || enLabel == null) return enLabel;
        return switch (enLabel) {
            case "WAVERING"       -> "กำลังลังเล";
            case "HEAVY BLOW"     -> "ฟาดเต็มแรง!";
            case "STRIKE"         -> "โจมตีตรงๆ";
            case "COUNTER STANCE" -> "ตั้งท่าสวนกลับ!";
            case "GUARD BREAKER"  -> "ท่าเจาะการ์ด!";
            case "PRESSING BLOW"  -> "ซ้ำตอนเลือดน้อย!";
            case "IRON GUARD"     -> "ตั้งการ์ดเหล็ก";
            case "SHARP FOCUS"    -> "ปลุกอารมณ์เดือด";
            case "STEADY GUARD"   -> "ตั้งหลักรับมือ";
            default               -> enLabel;
        };
    }

    public static String intentHint(String enHint) {
        if (!isThai() || enHint == null) return enHint;
        return switch (enHint) {
            case "Guard lowered — Offer Mercy to end peacefully" -> "เขาลดอาวุธแล้ว — กด 'ไว้ชีวิต' จบศึกแบบไร้เลือดได้เลย";
            case "Big hit coming — Guard to cut damage!"          -> "ท่าหนักกำลังมา — กดตั้งการ์ดลดดาเมจไว้!";
            case "Steady attack"                                  -> "โจมตีปกติ ไม่มีลูกเล่น";
            case "Watching for Attack — use Skills, Talk, or Guard!" -> "รอดักสวนการฟันธรรมดา — ใช้สกิล, คุย หรือตั้งการ์ดแทน!";
            case "Cuts through Guard — strike WEAK or Heal!"      -> "ทะลุการ์ดได้ — ซัดจุดอ่อนหรือดื่มยาดีกว่า!";
            case "Targeting low HP — Guard or drink Tonic!"       -> "จ้องซ้ำตอน HP ต่ำ — ตั้งการ์ดหรือดื่มยาแก้ไข้ด่วน!";
            case "Bracing armor — hit WEAK to crack guard!"       -> "เกราะหนาขึ้น — ซัดจุดอ่อนให้การ์ดแตก!";
            case "Building rage — Steady Breath calms them"       -> "เริ่มหัวร้อน — ใช้ 'คุมลมหายใจ' ดับอารมณ์ได้";
            case "Bracing — hit WEAK or Talk"                     -> "ตั้งรับแน่น — ซัดจุดอ่อนหรือลองคุยดู";
            case "Desperate heavy hit — Guard!"                   -> "เหวี่ยงสุดแรงแบบหลังชนฝา — กดตั้งการ์ด!";
            case "Direct strike"                                  -> "ตั้งรับหรือโจมตีสวนได้ตามจังหวะ";
            default                                               -> enHint;
        };
    }

    // ---- WAYPOINTS, SAVE POINTS & CLUES ----
    public static String savePointLabel(String enLabel) {
        if (!isThai() || enLabel == null) return enLabel;
        return switch (enLabel) {
            case "Lowland Pier Ledger"  -> "แท่นบันทึกท่าเรือเมืองล่าง";
            case "Gorge Bridge Ledger"  -> "แท่นบันทึกสะพานหุบเขา";
            case "Veyr Square Ledger"   -> "แท่นบันทึกจัตุรัสเวียร์";
            case "Barracks Gate Ledger" -> "แท่นบันทึกประตูค่ายทหาร";
            case "Keep Hall Ledger"     -> "แท่นบันทึกโถงป้อมปราการ";
            default                     -> "แท่นสมุดบันทึก";
        };
    }

    public static String waypointName(String canonicalLabel) {
        if (!isThai() || canonicalLabel == null) return canonicalLabel;
        String clean = canonicalLabel.replace(" (ENTER)", "").replace(" (EXIT)", "");
        return switch (clean) {
            case "HANA'S CLINIC"        -> "คลินิกของฮานะ";
            case "BRAM'S COTTAGE"       -> "กระท่อมของบราม";
            case "THE DRIFTWOOD TAVERN" -> "โรงเตี๊ยมขอนไม้";
            case "LOWLAND PIER"         -> "ท่าเรือเมืองล่าง";
            case "FROZEN GORGE BRIDGE"  -> "สะพานหุบเขาน้ำแข็ง";
            case "VEYR GRANARY YARD"    -> "ลานยุ้งฉางเวียร์";
            case "VEYR OLD BARRACKS"    -> "ค่ายทหารเก่าเวียร์";
            case "VEYR KEEP"            -> "ป้อมปราการเวียร์";
            case "THE SLUICE BRIDGE"    -> "สะพานประตูน้ำแข็ง";
            case "VALLEY WORLD MAP"     -> "แผนที่หุบเขา";
            default                     -> clean;
        };
    }

    public static String clueTitle(String id, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "hana_satchel"     -> "ย่ามยาที่เปิดทิ้งไว้ของฮานะ";
            case "supply_order"     -> "ใบเบิกเสบียงที่ถูกฉีก";
            case "unfinished_game"  -> "กระดานหมากที่ยังเล่นไม่จบ";
            case "wrapped_blade"    -> "ตะขอว่างข้างประตู";
            case "rule_one_post"    -> "หมุดเหล็กตราสามจุด";
            case "hayloft_cough"    -> "ช่องไม้โรงฟาง";
            case "kalt_manual_page" -> "หน้ากระดาษสมุดบันทึกที่ถูกฉีก";
            case "torn_spine"       -> "สมุดแผนศึกที่เคยทิ้งไว้";
            default                 -> fallback;
        };
    }

    public static String clueInspect(String id, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "hana_satchel"     -> "ย่ามผ้าใบของฮานะเปิดค้างไว้บนโต๊ะ เปลือกไม้ลดไข้กับยาระงับประสาทหายไปหมด แต่ผ้าพันแผลไม่พร่องไปสักม้วนเดียว... เธอไม่ได้ขึ้นเขาไปเตรียมสู้กับใคร เธอขึ้นไปกล่อมเด็กป่วยคนหนึ่งต่างหาก";
            case "supply_order"     -> "ใบเบิกข้าวจากบนเขาถูกทับไว้ใต้สากบดยา มุมกระดาษมีจุดหมึกดำเล็กๆ สามจุด—สัญลักษณ์ย่อเก่าของนายเองจากศึกคาลท์: 'กฎข้อหนึ่ง: ปิดเส้นทาง'";
            case "unfinished_game"  -> "เก้าอี้ไม้สองตัววางข้างกระดานหมาก เมื่อคืนฮานะเพิ่งกินหมากปีกขวาของนายไปพร้อมบ่นเรื่องแผลเชือกบาดมือ—'ยังจะคิดล่วงหน้าสามตาอยู่อีกนะ พ่อคนแจวเรือ'";
            case "wrapped_blade"    -> "ผ้าลินินชุบน้ำมันแขวนว่างอยู่ข้างกรอบประตู หลังจากทิ้งไว้ไม่แตะมาห้าฤดูหนาว ดาบสั้นเล่มเดิมกลับมาคาดอยู่ใต้เสื้อขนสัตว์ของนายอีกครั้ง";
            case "rule_one_post"    -> "หมุดเหล็กดำถูกตอกฝังแน่นบนเสาตะเกียงสะพาน มีจุดหมึกสามจุดตอกไว้ ข้างใต้ขูดข้อความว่า 'I. ยึดทางหินแคบ'";
            case "hayloft_cough"    -> "เสียงไอแห้งๆ เบาๆ ลอดออกมาจากรอยแตกไม้ด้านหลังกระสอบข้าว ถุงมือไหมพรมเด็กตกอยู่บนกองฟางข้างกระปุกยาเปล่า";
            case "kalt_manual_page" -> "กระดาษถูกมีดขึ้นสนิมปักไว้บนลังเสบียง: 'III. เอาคนขี้ขลาดเฝ้าประตู เพราะมันสู้ยิบตากว่าพวกวีรบุรุษ' ลายมือจดข้างขอบกระดาษคือลายมือของนายเองจากศึกคาลท์";
            case "torn_spine"       -> "สมุดแผนศึกปกหนังของนายวางอยู่ข้างตัวหมากกองทัพ ทุกบรรทัดถูกขีดเส้นใต้ด้วยลายมือเด็กหนุ่มที่เรียบร้อย... แต่หน้าสุดท้ายถูกฉีกขาดหายไปตามรอยด้ายเย็บ";
            default                 -> fallback;
        };
    }

    public static String clueJournal(String id, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "hana_satchel"     -> "ย่ามของฮานะ — เอาไปแค่เปลือกไม้ลดไข้กับยาระงับประสาท ไม่มีผ้าพันแผล เธอเชื่อว่าผู้บัญชาการบนเวียร์เป็นแค่เด็กป่วย";
            case "supply_order"     -> "ตราสามจุด — มีคนข้างบนเวียร์กำลังใช้กฎล้อมเมืองคาลท์เก่าของบรามแบบเป๊ะทุกตัวอักษร";
            case "unfinished_game"  -> "กระดานหมากยามเย็น — ความอบอุ่นเงียบๆ ของฮานะคือที่ยึดเหนี่ยวเดียวในชีวิตใหม่ของบราม";
            case "wrapped_blade"    -> "ดาบพันผ้า — สัญชาตญาณเลือดเย็นที่ซ่อนอยู่ใต้เสื้อคนแจวเรือ";
            case "rule_one_post"    -> "หมุดเก็บค่าผ่านทาง — กฎข้อหนึ่งจากสมุดคาลท์ถูกตอกไว้กลางสะพานเวียร์";
            case "hayloft_cough"    -> "ความลับของมาร์ตา — ลูกสาวไข้ขึ้นซ่อนอยู่บนโรงฟาง โซเรนสัญญาจะให้ยาถ้าเธอยอมทำตามกฎข้อสอง";
            case "kalt_manual_page" -> "สมุดหน้า III — กัปตันเดนกำลังทำตามคำสั่งที่ลอกมาจากสมุดแผนศึกเก่าของบราม";
            case "torn_spine"       -> "หน้ากระดาษที่หายไป — โซเรนท่องสมุดเก่าของบรามเหมือนคัมภีร์ และเชื่อว่าหน้าสุดท้ายที่ถูกฉีกออกไปซ่อนสุดยอดแผนลับไว้";
            case "ward_key_1"       -> "กุญแจเขตแดนดอกที่ 1 (วอสส์) — ได้มาจากสะพานหุบเขาข้างลังถ่านหินแห้งของครอบครัวเขา";
            case "ward_key_2"       -> "กุญแจเขตแดนดอกที่ 2 (มาร์ตา) — กุญแจยุ้งฉางที่เธอยอมส่งให้ขณะที่ลูกสาวไข้ลดหลับอยู่บนโรงฟาง";
            case "ward_key_3"       -> "กุญแจเขตแดนดอกที่ 3 (กัปตันเดน) — เดนเฉลยว่าผู้บัญชาการในเวียร์คือ 'โซเรน' ลูกชายวัย 17 ของนายกองเมืองคาลท์";
            default                 -> fallback;
        };
    }

    // ---- OBJECTIVES ----
    public static String objective(StoryState st) {
        if (!isThai()) return st.currentObjective();
        if (!st.isBossResolved("voss")) return "แวะดูคลินิกของฮานะ แล้วข้ามสะพานหุบเขาน้ำแข็งเพื่อหากุญแจเขตแดนดอกที่ 1";
        if (!st.isBossResolved("marta")) return "เข้าไปยังลานยุ้งฉางเวียร์ แล้วรับกุญแจเขตแดนดอกที่ 2 จากมาร์ตา";
        if (!st.isBossResolved("dain")) return "มุ่งหน้าสู่ค่ายทหารเก่าเวียร์ แล้วเอากุญแจเขตแดนดอกที่ 3 จากกัปตันเดน";
        if (!st.unlockedMaps.contains(MapId.SLUICE_BRIDGE)) return "เข้าสู่ป้อมปราการเวียร์ ตามหาฮานะในห้องพยาบาล แล้วเผชิญหน้าโซเรนในห้องยุทธการ";
        if (!st.isBossResolved("soren")) return "ก้าวขึ้นสู่สะพานประตูน้ำแข็ง ก่อนกองทัพหลวงจะยกพลขึ้นมาถึง";
        return "ประตูน้ำแข็งสงบนิ่งลงแล้ว";
    }

    // ---- CUTSCENES ----
    public static String cutsceneTitle(String id, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "cutscene_01" -> "องก์ที่ 1 — เหรียญตราสามจุด";
            case "cutscene_02" -> "องก์ที่ 1 — กฎข้อหนึ่ง: ยึดทางหินแคบ";
            case "cutscene_03" -> "องก์ที่ 3 — หน้ากระดาษที่หายไป";
            case "cutscene_04" -> "องก์ที่ 4 — สะพานประตูน้ำแข็ง";
            default            -> fallback;
        };
    }

    public static String cutsceneCaption(String id, int index, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "cutscene_01" -> switch (index) {
                case 0 -> "ห้าฤดูหนาวผ่านไปนับจากศึกปิดล้อมเมืองคาลท์ ห้าปีอันเงียบสงบกับการซ่อมเชือกเรือ ผ่าฟืน และปล่อยให้ฮานะคอยบ่นเรื่องแผลเชือกบาดบนสันมือ";
                case 1 -> "ย่ำรุ่งวันนี้ คนส่งสารที่หนาวจนตัวแข็งทรุดลงบนท่าเรือ ในกำมือแน่นมีเหรียญเหล็กดำตอกจุดหมึกเล็กๆ สามจุด—สัญลักษณ์เก่าของนายเองสำหรับ 'กฎข้อหนึ่ง: ปิดเส้นทาง'";
                default -> "คลินิกของฮานะว่างเปล่า ย่ามยาหายไปแค่เปลือกไม้ลดไข้กับยาระงับประสาท ไม่มีผ้าพันแผลเลยสักม้วน... เธอไม่ได้ขึ้นเขาไปรบ เธอขึ้นไปพูดเกลี้ยกล่อมเด็กป่วยคนหนึ่ง";
            };
            case "cutscene_02" -> switch (index) {
                case 0 -> "ไอหมอกเย็นเฉียบไหลบ่าลงมาจากซอกธารน้ำแข็ง เหนือเมืองเวียร์คือ 'ประตูน้ำแข็ง'—กลไกชะลอน้ำโบราณที่ถูกล็อกตายด้วยกุญแจเหล็กสามดอก";
                case 1 -> "กลางแผ่นไม้สะพานแคบๆ มีชายชื่อวอสส์ยืนมือม่วงกำง้าวสั่น ข้างตัวมีเพียงลังถ่านหินแห้งหนึ่งใบกับเตาเหล็กผิงไฟ";
                default -> "ดาบสั้นพันผ้าแนบอุ่นอยู่ใต้เสื้อขนสัตว์ มันไว เด็ดขาด และคุ้นมือ... หรือนายจะเลือกแบมือเปล่า แล้วปล่อยให้ความหนาวบาดเนื้อก่อน";
            };
            case "cutscene_03" -> switch (index) {
                case 0 -> "หิมะหนักสาดกระทบหน้าต่างไม้ เสียงขื่อคานลั่นเอี๊ยดอ๊าด ข้างในป้อมปราการเวียร์ไม่มียามเฝ้าแล้ว—เหลือเพียงทางเดินเงียบสงัดกับเหล็กเย็นเฉียบ";
                case 1 -> "คำพูดของกัปตันเดนยังก้องหนักอยู่ในอก: ผู้บัญชาการที่ลอกสมุดแผนศึกคาลท์ของนายไม่ใช่ขุนศึกเฒ่าที่ไหน แต่คือ 'โซเรน' ลูกชายวัยสิบเจ็ดของนายกองที่นายฆ่าตายกับมือ";
                default -> "ฮานะปลอดภัยอยู่หลังลูกกรงห้องพยาบาลฝั่งตะวันตก ส่วนอีกฟากของโถง โซเรนนั่งอยู่ลำพังข้างโต๊ะแผนที่หินที่เต็มไปด้วยหมากไม้แทนกองทัพ";
            };
            case "cutscene_04" -> switch (index) {
                case 0 -> "เสียงแตรกองทัพหลวงก้องสะท้อนขึ้นมาจากหุบเขา ใต้สะพานทางเดินน้ำแข็งอันลื่นชัน ฟันเฟืองประตูน้ำครางลั่นภายใต้ไอหมอกหนาสิบฟุต";
                case 1 -> "โซเรนยืนต้านลมหนาวพร้อมสมุดแผนศึกที่นายทำตกไว้ในเมืองคาลท์เมื่อห้าปีก่อน—เขาจำขึ้นใจทุกหน้า ยกเว้นหน้าสุดท้ายที่นายฉีกทิ้งไป";
                default -> "ในสมุดเก่าของนาย ไม่มีทางออกไหนเลยนอกจากพินาศไปพร้อมกัน... จะพิสูจน์ว่าสมุดเล่มนั้นถูกด้วยคมดาบ หรือยืนมือเปล่าแล้วบอกความจริงอันน่าเกลียดกับเขาตรงๆ";
            };
            default -> fallback;
        };
    }

    // ---- ENDINGS ----
    public static String endingTitle(EndingType e) {
        if (!isThai() || e == null) return e == null ? "" : e.title;
        return switch (e) {
            case SPRING_MELT -> "หิมะละลายรับฤดูใบไม้ผลิ";
            case RULE_FOUR   -> "กฎข้อที่สี่";
            case THE_DEBT    -> "หนี้ที่ไม่มีวันชดใช้";
            default          -> "";
        };
    }

    public static String endingSubtitle(EndingType e) {
        if (!isThai() || e == null) return e == null ? "" : e.subtitle;
        return switch (e) {
            case SPRING_MELT -> "เส้นทางเมตตา — ก้าวเดินต่อไปข้างหน้า";
            case RULE_FOUR   -> "เส้นทางหวนคืน — กลับไปเป็นคนเดิม";
            case THE_DEBT    -> "เส้นทางค้างคา — ยังคงเดินต่อไม่ได้";
            default          -> "";
        };
    }

    public static String endingEpilogue(EndingType e) {
        if (!isThai() || e == null) return e == null ? "" : e.epilogue;
        return switch (e) {
            case SPRING_MELT -> "กว้านเหล็กประตูน้ำหมุนลั่นขึ้นเมื่อวอสส์ มาร์ตา และชาวเมืองเวียร์ช่วยกันออกแรงดึงกลางหิมะ เปิดช่องเขาออกก่อนธารน้ำแข็งจะถล่ม โซเรนลดดาบลง—เขาไม่ได้ยกโทษให้นาย เพราะแผลห้าปีไม่หายในบ่ายวันเดียว—แต่เขายอมปล่อยสมุดแผนศึกเก่าให้ร่วงหล่นลงสู่สายน้ำละลาย และยอมรับการตัดสินของชาวเมือง เมื่อความอบอุ่นกลับมาถึงหุบเขา นายไม่ได้หนีกลับไปซ่อนตัวที่ท่าเรืออีกแล้ว แต่นายเลือกจะอยู่ช่วยฟื้นฟูหุบเขานี้เคียงข้างฮานะ";
            case RULE_FOUR   -> "ท่าดาบตามตำราใช้ไม่ได้ผล นายจึงต้องชนะด้วยลูกไม้สกปรกกลางหิมะ โซเรนทรุดนิ่งอยู่ใต้ราวสะพานพร้อมรอยยิ้มว่างเปล่าแผ่วเบา: \"นั่นไง... ตัวจริงของคุณ\" นายฝืนหมุนกว้านน้ำแข็งเปิดออกเพียงลำพังก่อนกองทัพหลวงจะยกพลผ่านช่องเขา เมืองเวียร์รอดชีวิต แต่ฮานะกลับสบตานายไม่ได้อีกเลยบนบันไดป้อม นายหยิบสมุดแผนศึกเปื้อนเลือดขึ้นมาจากหิมะ ซุกไว้ใต้เสื้อโค้ต แล้วเดินมุ่งหน้าขึ้นเหนือ—กลับไปเป็นคนเดิมที่นายเคยหนีมา";
            case THE_DEBT    -> "ไม่มีใครต้องตายเพิ่มบนสะพานแคบนั้น โซเรนลดดาบลงด้วยสายตาผิดหวัง—เขาบอกตรงๆ ว่านายไม่ได้คิดจะช่วยใครเลย แค่อยากยืนรับคมดาบจนกว่าตัวเองจะรู้สึกหายผิด—ก่อนจะหายลับเข้าไปในพายุหิมะ ประตูน้ำเปิดออกและฮานะกลับลงไปถึงเมืองล่างอย่างปลอดภัย แต่นายกลับเลือกขังตัวเองไว้ลำพังในเรือนประตูน้ำอันว่างเปล่า คอยหยอดน้ำมันฟันเฟืองเย็นเฉียบฤดูแล้วฤดูเล่า—ติดอยู่ในบทลงโทษที่ไม่มีใครขอให้รับ";
            default          -> "";
        };
    }
}
