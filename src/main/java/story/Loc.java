package story;

import combat.DamageType;
import combat.Difficulty;
import entity.PlayerClass;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;
import ui.Theme;
import util.ResourceLoader;
import world.MapId;

/**
 * Runtime EN <-> TH Localization Core for THE LEDGER OF VEYR:
 *  - Modeled after HoYoverse (Genshin Impact / Honkai: Star Rail Belobog) Thai localization craft:
 *    evocative RPG terminology, natural spoken rhythm, zero literal English calques, and locked per-character voices.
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
        File f = ResourceLoader.resolveUserFile(SETTINGS_FILE);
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
        try (FileOutputStream out = new FileOutputStream(ResourceLoader.resolveUserFile(SETTINGS_FILE))) {
            props.store(out, "The Ledger of Veyr — User Settings");
        } catch (Exception ignored) {}
    }

    // ---- MAPS (HoYo Belobog / Mondstadt regional naming & evocative phrasing) ----
    public static String mapTitle(MapId id) {
        if (!isThai() || id == null) return id == null ? "" : id.title;
        return switch (id) {
            case LOWLAND_PIER     -> "ท่าเรือเมืองล่าง";
            case GORGE_BRIDGE     -> "สะพานโกรกธารน้ำแข็ง";
            case VEYR_GRANARY     -> "ลานยุ้งฉางเวียร์";
            case VEYR_BARRACKS    -> "ค่ายทหารเก่าเวียร์";
            case VEYR_KEEP        -> "ป้อมปราการเวียร์";
            case SLUICE_BRIDGE    -> "สะพานเขื่อนเหมันต์";
            case RIVERSIDE_TAVERN -> "โรงเตี๊ยมขอนไม้";
            case HANA_CLINIC      -> "คลินิกฮานะ";
            case BRAM_HOME        -> "กระท่อมบราม";
        };
    }

    public static String mapSubtitle(MapId id) {
        if (!isThai() || id == null) return id == null ? "" : id.subtitle;
        return switch (id) {
            case LOWLAND_PIER     -> "ท่าน้ำข้ามฟาก โรงเตี๊ยมขอนไม้ และคลินิกฮานะ";
            case GORGE_BRIDGE     -> "กฎข้อหนึ่ง — ยึดสะพานหินแคบเหนือเหวน้ำแข็ง";
            case VEYR_GRANARY     -> "กฎข้อสอง — เสบียงปันส่วนใต้ลมหิมะ";
            case VEYR_BARRACKS    -> "กฎข้อสาม — เงาเก่าจากคาลท์กลางอากาศหนาว";
            case VEYR_KEEP        -> "ห้องพยาบาลเย็นเฉียบ และห้องยุทธการศิลา";
            case SLUICE_BRIDGE    -> "ทางเดินน้ำแข็งเหนือเขื่อนผนึก และหอกว้านเหล็ก";
            case RIVERSIDE_TAVERN -> "ไฟเตาผิง ถ้วยดีบุก และข่าวซุบซิบจากช่องเขา";
            case HANA_CLINIC      -> "กลิ่นเปลือกหลิวตากแห้ง ย่ามเปิดค้าง และเตียงคนไข้";
            case BRAM_HOME        -> "กระดานหมากค้างตา กับตะขอดาบที่ว่างเปล่า";
        };
    }

    public static String mapAtmos(MapId id, String enFallback) {
        if (!isThai() || id == null) return enFallback;
        return switch (id) {
            case LOWLAND_PIER     -> "เชือกเรือชื้นน้ำ แสงโคมลานตลาด... กับบานประตูคลินิกฮานะที่แง้มทิ้งไว้ไม่ได้ลงกลอน";
            case RIVERSIDE_TAVERN -> "ไอร้อนจากเตาไม้โอ๊ค เสียงแก้วดีบุกกระทบโต๊ะ และคนเดินทางที่ซุบซิบข่าวจากช่องเขา";
            case HANA_CLINIC      -> "กลิ่นเปลือกหลิวตากแห้ง แสงเช้าจางๆ กับย่ามยาของฮานะที่เปิดทิ้งไว้บนโต๊ะ";
            case BRAM_HOME        -> "พื้นไม้เรียบเงียบ ขดเชือกป่าน และเก้าอี้สองตัวข้างกระดานหมากที่ยังเล่นไม่จบ";
            case GORGE_BRIDGE     -> "กฎข้อหนึ่ง: ยึดทางหินแคบ ไอหมอกเยือกแข็งไหลบ่าลงมาจากซอกธารน้ำแข็ง";
            case VEYR_GRANARY     -> "กฎข้อสอง: อดอาหารคนโวยวาย เลี้ยงคนเชื่อฟัง ทุกบานหน้าต่างปิดเงียบกลางหิมะ";
            case VEYR_BARRACKS    -> "กฎข้อสาม: เอาคนขี้ขลาดเฝ้าประตู หิมะปลิวทับกองท่วมชั้นวางดาบเหล็ก";
            case VEYR_KEEP        -> "หิมะหนักสาดกระทบหน้าต่างไม้ ขื่อคานลั่นเอี๊ยดอ๊าด... มีคนสองคนรออยู่ข้างใน";
            case SLUICE_BRIDGE    -> "เสียงแตรกองทัพหลวงก้องขึ้นมาจากหุบเขา น้ำแข็งเกาะลื่นตลอดทางเดินเหนือเขื่อน";
        };
    }

    // ---- CLASSES & STATS ----
    public static String className(PlayerClass c) {
        if (!isThai() || c == null) return c == null ? "" : c.displayName;
        return switch (c) {
            case LOCKWRIGHT     -> "คนแจวเรือ";
            case DRIFTBLADE     -> "อดีตกุนซือศึก";
            case LANTERN_KEEPER -> "ลูกมือหมอเมืองล่าง";
        };
    }

    public static String classSummary(PlayerClass c) {
        if (!isThai() || c == null) return c == null ? "" : c.summary;
        return switch (c) {
            case LOCKWRIGHT     -> "ร่างกายอึดถึกจากงานลากเชือกผ่าฟืน ฟาดกระแทกทลายการ์ดหนักหน่วง ยืนรับแรงปะทะได้นิ่งสนิท";
            case DRIFTBLADE     -> "สัญชาตญาณเก่าจากศึกคาลท์ ฟันแทงไวเฉียบขาด แต่ยิ่งพึ่งคมดาบก็ยิ่งหลุดกลับไปเย็นชาได้ง่าย";
            case LANTERN_KEEPER -> "คลุกคลีข้างคลินิกฮานะ ถนัดไฟถ่านกับน้ำเสียงสงบ อ่านสีหน้าและท่าทีคู่ต่อสู้ได้เฉียบคม";
        };
    }

    public static String classTierTitle(PlayerClass c, int tier, boolean forceRoute) {
        if (!isThai() || c == null) return c == null ? "" : c.titleForTier(tier, forceRoute);
        if (tier <= 1) return className(c);
        if (tier == 2) {
            return switch (c) {
                case LOCKWRIGHT     -> "ผู้เฝ้าช่องเขา";
                case DRIFTBLADE     -> "เดนศึกคาลท์";
                case LANTERN_KEEPER -> "หมอยาทางหิมะ";
            };
        }
        return switch (c) {
            case LOCKWRIGHT     -> forceRoute ? "ผู้ทลายด่านเหล็ก" : "มือเปล่าผู้ไม่ถอย";
            case DRIFTBLADE     -> forceRoute ? "เดอะเล็ดเจอร์" : "ดาบในฝัก";
            case LANTERN_KEEPER -> forceRoute ? "เถ้าถ่านเหมันต์" : "ผู้เยียวยาฤดูหนาว";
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
            case EASY   -> "ศัตรูเลเวลต่ำกว่าเรา เห็นจุดอ่อนและจังหวะอ่านใจชัดเจน เสพเนื้อเรื่องได้สบายๆ";
            case NORMAL -> "เลเวลสูสีกัน ศัตรูเริ่มจำทางและแก้เกมถ้าเราฟันหรือตั้งการ์ดซ้ำๆ";
            case HARD   -> "ศัตรูเลเวลเหนือกว่า +2 ถึง +3 แถมดักสวนทันทีถ้าเราเล่นซ้ำท่าเดิม ต้องอ่านเกมให้ขาด!";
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

    // ---- SKILLS (Crisp HoYo JRPG skill naming) ----
    public static String skillName(String id, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "blade_basic"   -> "โจมตีปกติ";
            case "calm_chime"    -> "ตั้งลมหายใจ";
            case "ember_lantern" -> "สะเก็ดถ่านโคม";
            case "sluice_bar"    -> "ตะขอเหล็กคนเรือ";
            case "ward_brace"    -> "พันเชือกรับแรง";
            case "siege_ram"     -> "กฎข้อสี่: ทลายด่าน";
            case "iron_vow"      -> "ฝ่ามือไร้คม";
            case "throat_cut"    -> "คมดาบคาลท์";
            case "seam_thrust"   -> "แทงรอยต่อเกราะ";
            case "flat_pommel"   -> "ด้ามดาบกระแทก";
            case "butcher_arc"   -> "ปิดบัญชี";
            case "sheathed_step" -> "ย่างก้าวเก็บฝัก";
            case "cinder_wick"   -> "ประกายไฟเตา";
            case "herb_wrap"     -> "พอกเปลือกหลิวอุ่น";
            case "oath_toll"     -> "เสียงก้องเขื่อนเหมันต์";
            case "pitch_pyre"    -> "เปลวเพลิงช่องเขา";
            case "lantern_truth" -> "ไส้ตะเกียงสว่าง";
            default              -> fallback;
        };
    }

    public static String skillDesc(String id, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "calm_chime"    -> "เอ่ยเสียงนิ่งแทรกลมหนาว โดนจุดอ่อน 'เสียงสะกด' ดับอารมณ์เดือด ไม่เอาถึงชีวิต";
            case "ember_lantern" -> "ซัดประกายน้ำมันตะเกียง โดนจุดอ่อน 'เปลวถ่าน' ให้ศัตรูเสียจังหวะ";
            case "sluice_bar"    -> "หวดตะขอเหล็กหนักหน่วง เจาะจุดอ่อน 'กระแทก' และทลายท่าตั้งรับ";
            case "ward_brace"    -> "ยืนหลักมั่นพร้อมพันแผล ฟื้น HP +34 และคืนความสงบในใจ";
            case "siege_ram"     -> "พุ่งชนไหล่แบบสู้ข้างถนน อัดเกราะแตกยับแต่ความสงบในใจร่วงฮวบ";
            case "iron_vow"      -> "แบฝ่ามือรับหน้าพร้อมฟื้น HP +26 สั่นคลอนกำแพงความกลัวในใจอีกฝ่าย";
            case "throat_cut"    -> "สัญชาตญาณฟันไวจากคาลท์ สร้างดาเมจ 'ฟัน' รุนแรงแต่ใจเริ่มเย็นชาลง";
            case "seam_thrust"   -> "แทงเสียบรอยต่อเกราะแม่นยำ สร้างดาเมจ 'แทง'";
            case "flat_pommel"   -> "เอาด้ามดาบเคาะไม่เอาถึงตาย ทลายการ์ด 'กระแทก' และท่าดาบตามตำรา";
            case "butcher_arc"   -> "ท่าสังหารสองจังหวะเย็นชาจากคาลท์ แรงมหาศาลแต่ทำลายความสงบในใจ";
            case "sheathed_step" -> "ปัดข้อมือปลดอาวุธพร้อมผ่อนลมหายใจ ฟื้น HP +20 (แทง)";
            case "cinder_wick"   -> "สะบัดประกายถ่านเข้มข้น สร้างดาเมจ 'เปลวถ่าน' รุนแรง";
            case "herb_wrap"     -> "ยาพอกเปลือกหลิวอุ่นสูตรฮานะ ฟื้น HP +38 และเพิ่มความสงบในใจ";
            case "oath_toll"     -> "เคาะเหล็กก้องสะท้อนหุบเขา ดาเมจ 'เสียงสะกด' สูงและดับอาการคลั่ง";
            case "pitch_pyre"    -> "แผดเผาช่องเขาด้วยเพลิงแรงจัด ดาเมจ 'เปลวถ่าน' มหาศาลแต่ทำให้ใจด้านชา";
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
            case "gorge_prowler"  -> "มือมีดช่องเขา";
            case "snow_marauder"  -> "โจรหิวหิมะ";
            case "siege_remnant"  -> "ภูตเขื่อนเหมันต์";
            default               -> fallback;
        };
    }

    public static String enemyTitle(String id, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "voss"           -> "ยามเฝ้าสะพาน";
            case "ration_lookout" -> "กองกำลังเวียร์";
            case "marta"          -> "ผู้คุมยุ้งฉาง";
            case "kalt_deserter"  -> "กองร้อยที่ 3 เดิม";
            case "dain"           -> "ผู้คุมค่ายทหาร";
            case "soren"          -> "ทายาทสมุดบัญชี";
            case "mire_scavenger" -> "โจรพงหญ้าริมน้ำ";
            case "gorge_prowler"  -> "นักซุ่มพุ่มหิมะ";
            case "snow_marauder"  -> "ยักษ์หิวกลางหิมะ";
            case "siege_remnant"  -> "เงาอาถรรพ์เขื่อนเหมันต์";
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
            case "Shivering"     -> "หนาวสั่น";
            case "Cornered"      -> "หลังชนฝา";
            case "Hollow"        -> "ว่างเปล่า";
            case "Measured"      -> "เยือกเย็น";
            case "Hungry"        -> "หิวโซ";
            case "Alert"         -> "ระแวงภัย";
            case "Hesitant"      -> "เริ่มลังเล";
            case "Listening"     -> "ตั้งใจฟัง";
            default              -> enMood;
        };
    }

    public static String intentLabel(String enLabel) {
        if (!isThai() || enLabel == null) return enLabel;
        return switch (enLabel) {
            case "WAVERING"              -> "กำลังลังเล";
            case "HEAVY BLOW"            -> "ฟาดเต็มแรง!";
            case "STRIKE"                -> "ฟันตรงๆ";
            case "COUNTER STANCE"        -> "ตั้งท่าสวนกลับ!";
            case "GUARD BREAKER"         -> "ท่าเจาะการ์ด!";
            case "PRESSING BLOW"         -> "ซ้ำตอนเลือดน้อย!";
            case "IRON GUARD"            -> "ตั้งการ์ดเหล็ก";
            case "SHARP FOCUS"           -> "ปลุกอารมณ์เดือด";
            case "STEADY GUARD"          -> "ตั้งหลักรับมือ";
            case "BRAZIER EMBERS"        -> "สาดถ่านไฟแดง!";
            case "HALBERD SWEEP"         -> "กวาดง้าวเต็มวง!";
            case "PANICKED BRACE"        -> "ยกด้ามตั้งการ์ด";
            case "HALBERD BRACE"         -> "ตั้งง้าวรอดักสวน!";
            case "CATCH BREATH"          -> "ตั้งหลักฟื้นแรง!";
            case "FLOUR CLOUD"           -> "สาดฝุ่นแป้งบังตา!";
            case "IRON BAR SMASH"        -> "หวดท่อนเหล็กสุดแรง!";
            case "BROKEN OPENING"        -> "จงใจเปิดซี่โครง!";
            case "KALT SHIELD WALL"      -> "กำแพงโล่คาลท์!";
            case "GARRISON CLEAVE"       -> "ฟันผ่าสองมือ!";
            case "BREACH LUNGE"          -> "แทงเจาะการ์ด!";
            case "KALT EXECUTION"        -> "ท่าปลิดชีพคาลท์!";
            case "FROST-WEIR SURGE"      -> "คลื่นไอเย็นเขื่อนเหมันต์!";
            case "LEDGER PARRY (CH. II)" -> "ปัดป้องบทที่ 2!";
            case "SEAM RIP (CH. IV)"     -> "เฉือนรอยต่อบทที่ 4!";
            case "MUD HUNKER"            -> "ย่อตัวตั้งการ์ด";
            case "REED AMBUSH"           -> "พุ่งซัดจากพงหญ้า!";
            case "SHADOW FEINT"          -> "ลวงรอดักสวนกลับ!";
            case "ICE-DAGGER LUNGE"      -> "มีดน้ำแข็งเจาะการ์ด!";
            case "BATON BRACE"           -> "ยกกระบองตั้งการ์ด";
            case "CURFEW SWEEP"          -> "ฟาดกระบองเต็มแรง!";
            case "STARVED FRENZY"        -> "บ้าคลั่งหิวโซ!";
            case "FROST-BITTEN CHARGE"   -> "พุ่งชนเต็มน้ำหนัก!";
            case "3RD CO. PHALANX"       -> "แนวรับกองร้อยที่ 3";
            case "BREACH THRUST"         -> "แทงทะลุการ์ด!";
            case "VEIL OF FROST"         -> "ม่านหิมะฟื้นพลัง!";
            case "GLACIAL DRAIN"         -> "ไอเย็นดูดพลัง!";
            default                      -> enLabel;
        };
    }

    public static String intentHint(String enHint) {
        if (!isThai() || enHint == null) return enHint;
        return switch (enHint) {
            case "Guard lowered — Offer Mercy to end peacefully"          -> "เขายอมวางอาวุธแล้ว — กด 'ไว้ชีวิต' จบศึกไร้เลือดได้เลย";
            case "Cuts through Guard — hit WEAK to disrupt or Heal!"      -> "ทะลุการ์ดได้ — ซัดจุดอ่อนตัดจังหวะ หรือดื่มยาแทน!";
            case "Counters basic Attack — use Skills, Talk, or Guard!"    -> "ดักสวนการฟันธรรมดา — ใช้ทักษะ, คุย หรือตั้งการ์ดแทน!";
            case "Burns SP! Guard to block or hit WEAK to cancel!"        -> "ดูด SP! กดตั้งการ์ดกันไว้ หรือซัดจุดอ่อนตัดจังหวะ!";
            case "Heavy sweep — Guard or hit WEAK to disrupt!"            -> "ท่าหนักกำลังมา — กดตั้งการ์ด หรือซัดจุดอ่อนตัดจังหวะ!";
            case "Bracing shaft — hit WEAK or Talk to crack!"             -> "ตั้งการ์ดแน่น — ซัดจุดอ่อนหรือลองคุยเจาะเกราะ!";
            case "Recovering HP — hit WEAK to interrupt or Talk!"         -> "กำลังฟื้น HP — ซัดจุดอ่อนขัดจังหวะ หรือคุยได้เลย!";
            case "Dims basic Attack — answer with Skills or Guard!"       -> "ตาพร่าฟันธรรมดาเบาลง — เทิร์นหน้าใช้ทักษะหรือตั้งการ์ด!";
            case "Reckless heavy smash — Guard or hit WEAK!"              -> "เหวี่ยงสุดแรง — กดตั้งการ์ด หรือซัดจุดอ่อนตัดจังหวะ!";
            case "Leaves ribs open — Talk for deep read or test restraint!" -> "จงใจเปิดช่อง — กดคุยจะอ่านใจได้ลึก หรือวัดใจว่าจะฟันมั้ย!";
            case "Heavy armor brace — shatter with WEAK Skills!"          -> "เกราะหนาขึ้น — ทลายด้วยทักษะจุดอ่อน!";
            case "Heavy 2-hand cleave — Guard or hit WEAK to disrupt!"    -> "ฟันหนักสองมือ — กดตั้งการ์ด หรือซัดจุดอ่อนตัดจังหวะ!";
            case "Lethal finisher — MUST Guard or hit WEAK to cancel!"    -> "ท่าไม้ตายแรงจัด — ต้องตั้งการ์ด หรือซัดจุดอ่อนตัดจังหวะ!";
            case "Glacial SP chill — Guard to block or hit WEAK!"         -> "คลื่นเย็นดูด SP — กดตั้งการ์ดกันไว้ หรือซัดจุดอ่อน!";
            case "Reads Blade — hit WEAK (Blunt/Chime/Ember) or Talk!"    -> "ดักสวนคมดาบ — ใช้ทักษะจุดอ่อน (กระแทก/เสียง/ไฟ) หรือคุย!";
            case "Crouched low — hit WEAK (Blunt/Ember) to crack!"        -> "ตั้งรับแน่น — ซัดจุดอ่อน (กระแทก/เปลวถ่าน) เจาะการ์ด!";
            case "Lunging out of brush — Guard or hit WEAK!"              -> "พุ่งชนเต็มแรง — ตั้งการ์ด หรือซัดจุดอ่อนตัดจังหวะ!";
            case "Waiting to counter Attack — use Skills or Guard!"       -> "รอดักสวนการฟันธรรมดา — ใช้ทักษะหรือตั้งการ์ดแทน!";
            case "Slips past Guard — hit WEAK to cancel or Heal!"         -> "แทงทะลุการ์ด — ซัดจุดอ่อนตัดจังหวะ หรือดื่มยา!";
            case "Bracing club — crack with WEAK (Slash/Ember)!"          -> "ตั้งรับแน่น — ซัดจุดอ่อน (ฟัน/เปลวถ่าน) เจาะการ์ด!";
            case "Heavy baton swing — Guard or disrupt with WEAK!"        -> "หวดเต็มแรง — ตั้งการ์ด หรือซัดจุดอ่อนตัดจังหวะ!";
            case "Building rage — calm with Steady Breath or hit WEAK!"   -> "กำลังคลั่ง — ใช้ 'ตั้งลมหายใจ' ดับอารมณ์ หรือซัดจุดอ่อน!";
            case "Brutal brute charge — Guard or disrupt with WEAK!"      -> "พุ่งชนหนักมาก — ตั้งการ์ด หรือซัดจุดอ่อนตัดจังหวะ!";
            case "Tight Kalt guard — crack with Blunt/Chime/Ember!"       -> "ตั้งโล่แน่น — เจาะด้วยกระแทก/เสียงสะกด/เปลวถ่าน!";
            case "Pierces Guard — hit WEAK to disrupt!"                   -> "แทงทะลุการ์ดได้ — ซัดจุดอ่อนตัดจังหวะ!";
            case "Gathering frost to heal — hit WEAK to interrupt!"       -> "ร่ายฮีลตัวเอง — ซัดจุดอ่อน (เปลวถ่าน/เสียง) ขัดจังหวะ!";
            case "Chills HP & SP — Guard to block or hit WEAK!"           -> "ดูดทั้ง HP และ SP — กดตั้งการ์ด หรือซัดจุดอ่อนตัดจังหวะ!";
            case "Big hit coming — Guard or hit WEAK to disrupt!"         -> "ท่าหนักกำลังมา — ตั้งการ์ด หรือซัดจุดอ่อนตัดจังหวะ!";
            case "Direct strike"                                          -> "จังหวะปกติ สวนกลับหรือคุยได้เลย";
            default                                                       -> enHint;
        };
    }

    // ---- WAYPOINTS, SAVE POINTS & CLUES ----
    public static String savePointLabel(String enLabel) {
        if (!isThai() || enLabel == null) return enLabel;
        return switch (enLabel) {
            case "Lowland Pier Ledger"  -> "แท่นบันทึกท่าเรือเมืองล่าง";
            case "Gorge Bridge Ledger"  -> "แท่นบันทึกสะพานโกรกธาร";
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
            case "HANA'S CLINIC"        -> "คลินิกฮานะ";
            case "BRAM'S COTTAGE"       -> "กระท่อมบราม";
            case "THE DRIFTWOOD TAVERN" -> "โรงเตี๊ยมขอนไม้";
            case "LOWLAND PIER"         -> "ท่าเรือเมืองล่าง";
            case "FROZEN GORGE BRIDGE"  -> "สะพานโกรกธารน้ำแข็ง";
            case "VEYR GRANARY YARD"    -> "ลานยุ้งฉางเวียร์";
            case "VEYR OLD BARRACKS"    -> "ค่ายทหารเก่าเวียร์";
            case "VEYR KEEP"            -> "ป้อมปราการเวียร์";
            case "THE SLUICE BRIDGE"    -> "สะพานเขื่อนเหมันต์";
            case "VALLEY WORLD MAP"     -> "แผนที่หุบเขา";
            default                     -> clean;
        };
    }

    public static String clueTitle(String id, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "hana_satchel"     -> "ย่ามยาที่เปิดค้างของฮานะ";
            case "supply_order"     -> "ใบเบิกเสบียงที่ถูกฉีก";
            case "unfinished_game"  -> "กระดานหมากค้างตา";
            case "wrapped_blade"    -> "ตะขอว่างข้างประตู";
            case "rule_one_post"    -> "หมุดเหล็กตราสามจุด";
            case "hayloft_cough"    -> "ช่องไม้โรงฟาง";
            case "kalt_manual_page" -> "หน้ากระดาษสมุดแผนศึก";
            case "torn_spine"       -> "สมุดแผนศึกที่เคยทิ้งไว้";
            default                 -> fallback;
        };
    }

    public static String clueInspect(String id, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "hana_satchel"     -> "ย่ามผ้าใบของฮานะเปิดค้างอยู่บนโต๊ะ เปลือกหลิวลดไข้กับยาระงับประสาทหายเกลี้ยง แต่ผ้าพันแผลไม่พร่องเลยสักม้วน... เธอไม่ได้ขึ้นเขาไปเตรียมรบ เธอขึ้นไปกล่อมเด็กป่วยคนหนึ่งต่างหาก";
            case "supply_order"     -> "ใบเบิกข้าวจากบนเขาถูกทับไว้ใต้สากบดยา มุมกระดาษมีจุดหมึกดำเล็กๆ สามจุด—เครื่องหมายย่อเก่าของตัวเองจากศึกคาลท์: 'กฎข้อหนึ่ง: ปิดเส้นทาง'";
            case "unfinished_game"  -> "เก้าอี้ไม้สองตัววางเคียงกระดานหมาก เมื่อคืนฮานะเพิ่งกินหมากปีกขวาไปพร้อมดุเรื่องแผลเชือกบาดมือ—'ยังจะคิดล่วงหน้าสามตาอยู่อีกนะ พ่อคนแจวเรือ'";
            case "wrapped_blade"    -> "ผ้าลินินชุบน้ำมันแขวนว่างอยู่ข้างกรอบประตู หลังปล่อยนิ่งมาห้าหน้าหนาว ดาบสั้นเล่มเดิมกลับมาคาดอยู่ใต้เสื้อขนสัตว์อีกครั้ง";
            case "rule_one_post"    -> "หมุดเหล็กดำตอกฝังแน่นบนเสาโคมสะพาน มีจุดหมึกสามจุดประทับไว้ ข้างใต้ขูดข้อความว่า 'I. ยึดทางหินแคบ'";
            case "hayloft_cough"    -> "เสียงไอแห้งๆ แผ่วเบาลอดจากรอยแตกไม้หลังกระสอบข้าว ถุงมือไหมพรมเด็กตกอยู่บนกองฟางข้างกระปุกยาเปล่า";
            case "kalt_manual_page" -> "กระดาษถูกมีดขึ้นสนิมปักไว้บนลังเสบียง: 'III. เอาคนขี้ขลาดเฝ้าประตู เพราะมันสู้ยิบตากว่าพวกวีรบุรุษ' โน้ตข้างขอบกระดาษคือลายมือเก่าจากคาลท์เป๊ะ";
            case "torn_spine"       -> "สมุดแผนศึกปกหนังวางอยู่ข้างหมากไม้กองทัพ ทุกบรรทัดถูกขีดเส้นใต้ด้วยลายมือเด็กหนุ่มอย่างประณีต... เหลือเพียงหน้าสุดท้ายที่ถูกฉีกขาดหายไปตามรอยด้ายเย็บ";
            default                 -> fallback;
        };
    }

    public static String clueJournal(String id, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "hana_satchel"     -> "ย่ามฮานะ — หยิบไปแค่เปลือกหลิวลดไข้กับยาระงับประสาท ไม่แตะผ้าพันแผล เธอมั่นใจว่าผู้บัญชาการบนเวียร์เป็นแค่เด็กป่วย";
            case "supply_order"     -> "ตราสามจุด — มีคนข้างบนเวียร์กำลังใช้กฎล้อมเมืองคาลท์เก่าของบรามแบบเป๊ะทุกตัวอักษร";
            case "unfinished_game"  -> "กระดานหมากยามเย็น — ความอบอุ่นเงียบๆ ของฮานะคือที่ยึดเหนี่ยวเดียวในชีวิตใหม่ของบราม";
            case "wrapped_blade"    -> "ดาบพันผ้า — สัญชาตญาณเลือดเย็นที่ซ่อนกลับใต้เสื้อคนแจวเรือ";
            case "rule_one_post"    -> "หมุดผ่านทาง — กฎข้อหนึ่งจากสมุดคาลท์ถูกตอกไว้กลางสะพานเวียร์";
            case "hayloft_cough"    -> "ความลับของมาร์ตา — ลูกสาวไข้ขึ้นซ่อนอยู่บนโรงฟาง โซเรนสัญญาจะส่งยาให้ถ้าเธอยอมทำตามกฎข้อสอง";
            case "kalt_manual_page" -> "สมุดหน้า III — กัปตันเดนกำลังทำตามคำสั่งที่ลอกมาจากสมุดแผนศึกเก่าของบราม";
            case "torn_spine"       -> "หน้ากระดาษที่หายไป — โซเรนท่องสมุดเก่าของบรามเหมือนคัมภีร์ และเชื่อว่าหน้าสุดท้ายที่ถูกฉีกไปซ่อนสุดยอดแผนลับไว้";
            case "ward_key_1"       -> "กุญแจผนึกดอกที่ 1 (วอสส์) — ได้มาจากสะพานโกรกธารข้างลังถ่านหินแห้งของครอบครัวเขา";
            case "ward_key_2"       -> "กุญแจผนึกดอกที่ 2 (มาร์ตา) — กุญแจยุ้งฉางที่เธอยอมส่งให้หลังลูกสาวได้ยาต้มเปลือกหลิว";
            case "ward_key_3"       -> "กุญแจผนึกดอกที่ 3 (กัปตันเดน) — เดนเฉลยว่าผู้บัญชาการในเวียร์คือ 'โซเรน' ลูกชายวัย 17 ของนายกองเมืองคาลท์";
            default                 -> fallback;
        };
    }

    // ---- OBJECTIVES ----
    public static String objective(StoryState st) {
        if (!isThai()) return st.currentObjective();
        if (!st.isBossResolved("voss")) return "แวะดูคลินิกฮานะ แล้วข้ามสะพานโกรกธารน้ำแข็งไปหากุญแจผนึกดอกที่ 1";
        if (!st.isBossResolved("marta")) return "เข้าไปยังลานยุ้งฉางเวียร์ แล้วรับกุญแจผนึกดอกที่ 2 จากมาร์ตา";
        if (!st.isBossResolved("dain")) return "มุ่งหน้าสู่ค่ายทหารเก่าเวียร์ แล้วเอากุญแจผนึกดอกที่ 3 จากกัปตันเดน";
        if (!st.unlockedMaps.contains(MapId.SLUICE_BRIDGE)) return "เข้าป้อมปราการเวียร์ ตามหาฮานะในห้องพยาบาล แล้วคุยกับโซเรนในห้องยุทธการ";
        if (!st.isBossResolved("soren")) return "ก้าวขึ้นสะพานเขื่อนเหมันต์ ก่อนกองทัพหลวงจะยกพลขึ้นมาถึง";
        return "เขื่อนผนึกเหมันต์สงบนิ่งลงแล้ว";
    }

    // ---- CUTSCENES ----
    public static String cutsceneTitle(String id, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "cutscene_01" -> "องก์ที่ 1 — เหรียญตราสามจุด";
            case "cutscene_02" -> "องก์ที่ 1 — กฎข้อหนึ่ง: ยึดทางหินแคบ";
            case "cutscene_03" -> "องก์ที่ 3 — หน้ากระดาษที่หายไป";
            case "cutscene_04" -> "องก์ที่ 4 — สะพานเขื่อนเหมันต์";
            default            -> fallback;
        };
    }

    public static String cutsceneCaption(String id, int index, String fallback) {
        if (!isThai() || id == null) return fallback;
        return switch (id) {
            case "cutscene_01" -> switch (index) {
                case 0 -> "พ้นคืนศึกคาลท์มาห้าหน้าหนาวแล้ว ห้าปีอันเงียบเชียบกับการซ่อมเชือกเรือ ผ่าฟืน และปล่อยให้ฮานะคอยดุเวลาซ่อนแผลเชือกบาดบนสันมือ";
                case 1 -> "ย่ำรุ่งวันนี้ คนส่งสารที่หนาวจนตัวแข็งทรุดลงกลางท่าเรือ ในกำมือแน่นมีเหรียญเหล็กดำตอกจุดหมึกสามจุด—สัญลักษณ์เก่าสำหรับ 'กฎข้อหนึ่ง: ปิดเส้นทาง'";
                default -> "คลินิกฮานะว่างเปล่า ย่ามยาหายไปแค่เปลือกหลิวลดไข้กับยาระงับประสาท ไม่มีผ้าพันแผลสักม้วน... เธอไม่ได้ขึ้นเขาไปรบ เธอขึ้นไปกล่อมเด็กป่วยคนหนึ่งต่างหาก";
            };
            case "cutscene_02" -> switch (index) {
                case 0 -> "ไอหมอกเยือกแข็งไหลบ่าลงมาจากซอกธารน้ำแข็ง เหนือเมืองเวียร์คือ 'เขื่อนผนึกเหมันต์'—กลไกประตูน้ำโบราณที่ถูกล็อกตายด้วยกุญแจผนึกสามดอก";
                case 1 -> "กลางแผ่นไม้สะพานแคบๆ ชายชื่อวอสส์ยืนมือม่วงกำง้าวสั่น ข้างตัวมีเพียงลังถ่านหินแห้งหนึ่งใบกับเตาเหล็กผิงไฟ";
                default -> "ดาบสั้นพันผ้าแนบอุ่นอยู่ใต้เสื้อขนสัตว์ มันไว เด็ดขาด และคุ้นมือ... หรือจะเลือกแบมือเปล่า แล้วปล่อยให้ความหนาวบาดเนื้อก่อน";
            };
            case "cutscene_03" -> switch (index) {
                case 0 -> "หิมะหนักสาดกระทบหน้าต่างไม้ เสียงขื่อคานลั่นเอี๊ยดอ๊าด ข้างในป้อมปราการเวียร์ไม่มียามเฝ้าแล้ว—เหลือเพียงทางเดินเงียบสงัดกับเหล็กเย็นเฉียบ";
                case 1 -> "คำพูดของกัปตันเดนยังค้างหนักอยู่ในอก: ผู้บัญชาการที่ลอกสมุดแผนศึกคาลท์ไม่ใช่ขุนศึกเฒ่าที่ไหน แต่คือ 'โซเรน' ลูกชายวัยสิบเจ็ดของนายกองที่ตายคืนนั้น";
                default -> "ฮานะปลอดภัยดีหลังลูกกรงห้องพยาบาลฝั่งตะวันตก ส่วนอีกฟากของโถง โซเรนนั่งอยู่ลำพังข้างโต๊ะแผนที่ศิลาที่เรียงรายไปด้วยหมากไม้กองทัพ";
            };
            case "cutscene_04" -> switch (index) {
                case 0 -> "เสียงแตรกองทัพหลวงก้องสะท้อนขึ้นมาจากหุบเขา ใต้ทางเดินน้ำแข็งอันลื่นชัน ฟันเฟืองเขื่อนเหมันต์ครางลั่นภายใต้ไอหมอกหนาสิบฟุต";
                case 1 -> "โซเรนยืนต้านลมหนาวพร้อมสมุดแผนศึกที่เคยถูกทำตกไว้ในคาลท์เมื่อห้าปีก่อน—เขาจำขึ้นใจทุกหน้า ยกเว้นหน้าสุดท้ายที่ถูกฉีกทิ้งไป";
                default -> "ในสมุดเก่าเล่มนั้น ไม่มีทางออกอื่นเลยนอกจากพินาศไปด้วยกัน... จะพิสูจน์ว่าสมุดถูกด้วยคมดาบ หรือยืนมือเปล่าแล้วบอกความจริงอันน่าเกลียดกับเขาตรงๆ";
            };
            default -> fallback;
        };
    }

    // ---- ENDINGS ----
    public static String endingTitle(EndingType e) {
        if (!isThai() || e == null) return e == null ? "" : e.title;
        return switch (e) {
            case SPRING_MELT -> "เหมันต์คลายตัว";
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
            case SPRING_MELT -> "กว้านเหล็กเขื่อนเหมันต์หมุนลั่นขึ้นเมื่อวอสส์ มาร์ตา และชาวเมืองเวียร์ช่วยกันออกแรงดึงกลางหิมะ เปิดช่องเขาออกก่อนธารน้ำแข็งจะถล่ม โซเรนลดดาบลง—เขาไม่ได้ยกโทษให้ เพราะแผลห้าปีไม่หายในบ่ายวันเดียว—แต่เขายอมปล่อยสมุดแผนศึกเก่าให้ร่วงหล่นลงสู่สายน้ำละลาย และยอมรับการตัดสินของชาวเมือง เมื่อความอบอุ่นกลับมาถึงหุบเขา บรามไม่ได้หนีกลับไปซ่อนตัวที่ท่าเรืออีกแล้ว เขาเลือกจะอยู่ช่วยฟื้นฟูหุบเขานี้เคียงข้างฮานะ";
            case RULE_FOUR   -> "ท่าดาบตามตำราใช้ไม่ได้ผล สุดท้ายจึงต้องชนะด้วยลูกไม้สกปรกกลางหิมะ โซเรนทรุดนิ่งอยู่ใต้ราวสะพานพร้อมรอยยิ้มว่างเปล่าแผ่วเบา: \"...นั่นไง ตัวจริงของคุณ\" บรามฝืนหมุนกว้านน้ำแข็งเปิดออกเพียงลำพังก่อนกองทัพหลวงจะยกพลผ่านช่องเขา เมืองเวียร์รอดชีวิต แต่ฮานะกลับสบตาเขาไม่ได้อีกเลยบนบันไดป้อม เขาหยิบสมุดแผนศึกเปื้อนเลือดขึ้นมาจากหิมะ ซุกไว้ใต้เสื้อโค้ต แล้วเดินมุ่งหน้าขึ้นเหนือ—กลับไปเป็นคนเดิมที่เคยหนีมา";
            case THE_DEBT    -> "ไม่มีใครต้องตายเพิ่มบนสะพานแคบนั้น โซเรนลดดาบลงด้วยสายตาผิดหวัง—เขาพูดตรงๆ ว่าบรามไม่ได้คิดจะช่วยใครเลย แค่อยากยืนรับคมดาบจนกว่าตัวเองจะรู้สึกหายผิด—ก่อนจะหายลับเข้าไปในพายุหิมะ เขื่อนเหมันต์เปิดออกและฮานะกลับลงไปถึงเมืองล่างอย่างปลอดภัย แต่บรามกลับเลือกขังตัวเองไว้ลำพังในเรือนประตูน้ำอันว่างเปล่า คอยหยอดน้ำมันฟันเฟืองเย็นเฉียบหน้าหนาวแล้วหน้าหนาวเล่า—ติดอยู่ในบทลงโทษที่ไม่มีใครขอให้รับ";
            default          -> "";
        };
    }
}
