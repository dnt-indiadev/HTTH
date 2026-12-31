package core;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import client.Player;
import activities.Learn_Skill;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import template.ItemTemplate4;
import template.Option;
import template.Skill_Template;
import template.Skill_info;

/**
 * Registers custom endgame content at runtime without altering the immutable SQL dump:
 * - 7 new One Piece Devil Fruits (1010..1016) with full active/buff/passive skills
 * - Persistent Devil Fruit Wardrobe per player (swap fruits without losing lvdevil)
 * - Class core skill progression up to Lv 50 with upgraded visual effects at 35/40/45/50
 * - 4 Ultimate Class Skills per class unlocked at Player Lv 35, 40, 45, 50
 */
public final class CustomContentService {
    public static final short FRUIT_PIKA = 1010;   // Ánh Sáng (Kizaru)
    public static final short FRUIT_TORI = 1011;   // Phượng Hoàng (Marco)
    public static final short FRUIT_OPE = 1012;    // Phẫu Thuật (Law)
    public static final short FRUIT_KAIDO = 1013;  // Rồng Xanh (Kaido)
    public static final short FRUIT_NIKA = 1014;   // Thần Mặt Trời Nika (Gear 5)
    public static final short FRUIT_ITO = 1015;    // Tơ (Doflamingo)
    public static final short FRUIT_DOKU = 1016;   // Độc (Magellan)

    public static final short[] NEW_DEVIL_FRUIT_IDS = new short[] {
            FRUIT_PIKA, FRUIT_TORI, FRUIT_OPE, FRUIT_KAIDO, FRUIT_NIKA, FRUIT_ITO, FRUIT_DOKU
    };

    public static final short[] ALL_DEVIL_FRUIT_IDS = new short[] {
            32, 33, 34, 86, 87, 88, 90, 91, 92, 93, 160, 161, 219, 220, 240, 316, 317, 318, 427,
            FRUIT_PIKA, FRUIT_TORI, FRUIT_OPE, FRUIT_KAIDO, FRUIT_NIKA, FRUIT_ITO, FRUIT_DOKU
    };

    public static final int ULTIMATE_SKILL_ID_START = 2100;
    public static final int ULTIMATE_SKILL_ID_END = 2119;
    public static final int ULTIMATE_INDEX_BASE = 730;
    public static final int EXTENDED_CLASS_INDEX_BASE = 1000;
    public static final int MAX_CLASS_SKILL_LEVEL = 50;

    private static final File WARDROBE_DIR = new File(".local/devil-wardrobe");

    public static final class FruitSpec {
        public final short itemId;
        public final String name;
        public final short icon;
        public final int[] skillIndices;
        public final String[] skillNames;
        public final int[] skillIcons;

        FruitSpec(short itemId, String name, short icon, int[] skillIndices, String[] skillNames, int[] skillIcons) {
            this.itemId = itemId;
            this.name = name;
            this.icon = icon;
            this.skillIndices = skillIndices;
            this.skillNames = skillNames;
            this.skillIcons = skillIcons;
        }
    }

    private static final Map<Short, FruitSpec> NEW_FRUITS = new LinkedHashMap<>();
    private static final Map<Short, int[]> ALL_FRUIT_SKILLS = new LinkedHashMap<>();
    private static final Map<Short, String> ALL_FRUIT_NAMES = new LinkedHashMap<>();

    static {
        // Legacy fruits for wardrobe recognition
        ALL_FRUIT_SKILLS.put((short) 32, new int[] {478, 476, 475});
        ALL_FRUIT_SKILLS.put((short) 33, new int[] {480, 479, 477});
        ALL_FRUIT_SKILLS.put((short) 34, new int[] {483, 482, 481});
        ALL_FRUIT_SKILLS.put((short) 88, new int[] {484, 485, 486});
        ALL_FRUIT_SKILLS.put((short) 90, new int[] {514, 513, 512});
        ALL_FRUIT_SKILLS.put((short) 91, new int[] {517, 516, 515});
        ALL_FRUIT_SKILLS.put((short) 92, new int[] {523, 522, 519});
        ALL_FRUIT_SKILLS.put((short) 93, new int[] {521, 520, 518});
        ALL_FRUIT_SKILLS.put((short) 160, new int[] {527, 526, 525, 524});
        ALL_FRUIT_SKILLS.put((short) 161, new int[] {531, 530, 529, 528});
        ALL_FRUIT_SKILLS.put((short) 219, new int[] {538, 537, 536});
        ALL_FRUIT_SKILLS.put((short) 220, new int[] {535, 534, 533});
        ALL_FRUIT_SKILLS.put((short) 240, new int[] {542, 541, 539, 540});
        ALL_FRUIT_SKILLS.put((short) 316, new int[] {548, 547, 546});
        ALL_FRUIT_SKILLS.put((short) 317, new int[] {545, 544, 543});
        ALL_FRUIT_SKILLS.put((short) 318, new int[] {551, 550, 549});
        ALL_FRUIT_SKILLS.put((short) 427, new int[] {656, 657, 658, 659});

        registerFruitSpec(new FruitSpec(FRUIT_PIKA, "Trái Ánh Sáng (Pika)", (short) 114,
                new int[] {700, 701, 702},
                new String[] {"Quang Tốc Chi Quang", "Bát Xích Quỳnh Câu Ngọc", "Thân Thể Ánh Sáng"},
                new int[] {114, 114, 114}));
        registerFruitSpec(new FruitSpec(FRUIT_TORI, "Trái Phượng Hoàng (Marco)", (short) 175,
                new int[] {703, 704, 705},
                new String[] {"Hỏa Phượng Tái Sinh", "Đôi Cánh Bất Tử", "Ngọn Lửa Tái Sinh"},
                new int[] {175, 175, 175}));
        registerFruitSpec(new FruitSpec(FRUIT_OPE, "Trái Phẫu Thuật (Ope)", (short) 383,
                new int[] {706, 707, 708},
                new String[] {"ROOM: Phẫu Thuật", "Gamma Knife", "Bác Sĩ Tử Thần"},
                new int[] {383, 383, 383}));
        registerFruitSpec(new FruitSpec(FRUIT_KAIDO, "Trái Rồng Xanh (Kaido)", (short) 115,
                new int[] {709, 710, 711},
                new String[] {"Bolo Breath - Long Hỏa", "Lôi Minh Bát Quái", "Thân Rồng Bất Hoại"},
                new int[] {115, 115, 115}));
        registerFruitSpec(new FruitSpec(FRUIT_NIKA, "Trái Thần Mặt Trời Nika", (short) 20,
                new int[] {712, 713, 714, 715},
                new String[] {"Bajrang Gun", "Nắm Đấm Mặt Trời", "Nhịp Đập Giải Phóng", "Hóa Thân Nika"},
                new int[] {20, 20, 20, 20}));
        registerFruitSpec(new FruitSpec(FRUIT_ITO, "Trái Tơ (Doflamingo)", (short) 266,
                new int[] {716, 717, 718},
                new String[] {"Ngũ Sắc Tuyến", "Lồng Chim Tử Thần", "Nghệ Nhân Tơ Nhện"},
                new int[] {266, 266, 266}));
        registerFruitSpec(new FruitSpec(FRUIT_DOKU, "Trái Độc (Magellan)", (short) 68,
                new int[] {719, 720, 721},
                new String[] {"Thủy Xà Độc", "Venom Demon", "Kháng Độc Tuyệt Đối"},
                new int[] {68, 68, 68}));
    }

    private static void registerFruitSpec(FruitSpec spec) {
        NEW_FRUITS.put(spec.itemId, spec);
        ALL_FRUIT_SKILLS.put(spec.itemId, spec.skillIndices);
        ALL_FRUIT_NAMES.put(spec.itemId, spec.name);
    }

    private CustomContentService() {}

    public static boolean isNewDevilFruit(int itemId) {
        return NEW_FRUITS.containsKey((short) itemId);
    }

    public static FruitSpec getNewFruitSpec(int itemId) {
        return NEW_FRUITS.get((short) itemId);
    }

    public static short rollRandomNewDevilFruit() {
        return NEW_DEVIL_FRUIT_IDS[Util.random(NEW_DEVIL_FRUIT_IDS.length)];
    }

    public static boolean isUltimateClassSkill(Skill_Template temp) {
        return temp != null && temp.ID >= ULTIMATE_SKILL_ID_START && temp.ID <= ULTIMATE_SKILL_ID_END;
    }

    public static boolean isDevilFruitSkill(Skill_Template temp) {
        return temp != null && temp.ID >= 2000 && temp.ID < ULTIMATE_SKILL_ID_START;
    }

    /**
     * Inject custom items and skills immediately after Manager.load_database().
     * Safe to call multiple times (idempotent).
     */
    public static void registerTemplates() {
        registerNewDevilFruitItems();
        registerNewDevilFruitSkills();
        registerExtendedClassSkillLevels();
        registerUltimateClassSkills();
        populateAllFruitNames();
        System.out.println("CustomContentService loaded: 7 Devil Fruits, Class Skills Lv 26-50, 20 Ultimate Skills (Lv 35/40/45/50).");
    }

    private static void populateAllFruitNames() {
        for (short id : ALL_DEVIL_FRUIT_IDS) {
            if (!ALL_FRUIT_NAMES.containsKey(id)) {
                ItemTemplate4 it = ItemTemplate4.get_it_by_id(id);
                if (it != null) {
                    ALL_FRUIT_NAMES.put(id, it.name);
                }
            }
        }
    }

    private static void registerNewDevilFruitItems() {
        if (ItemTemplate4.ENTRYS == null) return;
        for (FruitSpec spec : NEW_FRUITS.values()) {
            if (ItemTemplate4.get_it_by_id(spec.itemId) != null) continue;
            ItemTemplate4 item = new ItemTemplate4();
            item.id = spec.itemId;
            item.name = spec.name;
            item.icon = spec.icon;
            item.indexInfoPotion = 0;
            item.beri = 0;
            item.ruby = 0;
            item.istrade = 1;
            item.type = 0;
            item.timedelay = 0;
            item.value = 0;
            item.timeactive = 0;
            item.nameuse = "Ăn trái";
            ItemTemplate4.ENTRYS.add(item);
        }
    }

    private static Skill_Template makeSkill(int index, int id, int icon, int typeSkill, int typeBuff,
            String name, int typeEff, int range, int nTarget, int rangeLan, int damage, int manaLost,
            int cooldown, int nKick, String info, int lvRq, int typeDevil, int[][] ops,
            int idEffSpec, int perEffSpec, int timeEffSpec) {
        Skill_Template st = new Skill_Template(index, id, (short) icon, (byte) typeSkill, (byte) typeBuff,
                name, (short) typeEff, (short) range);
        st.getData((byte) nTarget, (short) rangeLan, damage, (short) manaLost, cooldown, (byte) nKick,
                info, (byte) lvRq, (byte) typeDevil);
        st.op = new ArrayList<>();
        if (ops != null) {
            for (int[] o : ops) {
                st.op.add(new Option(o[0], o[1]));
            }
        }
        st.idEffSpec = (byte) idEffSpec;
        st.perEffSpec = (short) perEffSpec;
        st.timeEffSpec = (short) timeEffSpec;
        return st;
    }

    private static void addSkillIfAbsent(Skill_Template st) {
        if (Skill_Template.ENTRYS == null) return;
        for (int i = 0; i < Skill_Template.ENTRYS.size(); i++) {
            Skill_Template cur = Skill_Template.ENTRYS.get(i);
            if (cur.indexSkillInServer == st.indexSkillInServer && cur.Lv_RQ == st.Lv_RQ) {
                return;
            }
        }
        Skill_Template.ENTRYS.add(st);
    }

    private static void registerNewDevilFruitSkills() {
        // 1. Trái Ánh Sáng (Pika Pika - Kizaru)
        addSkillIfAbsent(makeSkill(700, 2060, 114, 1, 0, "Quang Tốc Chi Quang", 237, 260, 4, 120, 0, 25, 2200, 3,
                "Tia laser ánh sáng gây 240% sát thương Quả đấm tốc độ, có tỷ lệ gây choáng", 1, 1, null, 1, 35, 2000));
        addSkillIfAbsent(makeSkill(701, 2061, 114, 1, 0, "Bát Xích Quỳnh Câu Ngọc", 238, 280, 6, 160, 0, 40, 4200, 4,
                "Mưa đạn ánh sáng diện rộng gây 310% sát thương Quả đấm tốc độ", 1, 1, null, 5, 40, 2500));
        addSkillIfAbsent(makeSkill(702, 2062, 114, 3, 0, "Thân Thể Ánh Sáng", 0, 0, 1, 0, 0, 0, 0, 0,
                "Nội tại Logia ánh sáng: tăng né tránh, chí mạng và sát thương", 1, 1,
                new int[][] {{12, 150}, {10, 120}, {1, 15}}, 0, 0, 0));

        // 2. Trái Phượng Hoàng (Tori Tori - Marco)
        addSkillIfAbsent(makeSkill(703, 2063, 175, 1, 0, "Hỏa Phượng Tái Sinh", 228, 240, 5, 150, 0, 30, 2600, 3,
                "Ngọn lửa xanh phượng hoàng gây 260% sát thương Quả đấm tốc độ và thiêu đốt", 1, 2, null, 7, 45, 3000));
        addSkillIfAbsent(makeSkill(704, 2064, 175, 2, 1, "Đôi Cánh Bất Tử", 46, 200, 1, 0, 0, 35, 8000, 1,
                "Kích hoạt ngọn lửa tái sinh giúp tăng mạnh HP và kháng sát thương", 1, 2,
                new int[][] {{15, 6000}, {19, 250}, {26, 150}, {27, 150}}, 11, 20, 3000));
        addSkillIfAbsent(makeSkill(705, 2065, 175, 3, 0, "Ngọn Lửa Tái Sinh", 0, 0, 1, 0, 0, 0, 0, 0,
                "Nội tại Phượng Hoàng: tăng HP tối đa, tự hồi HP và kháng phép", 1, 2,
                new int[][] {{15, 5000}, {19, 150}, {27, 150}}, 0, 0, 0));

        // 3. Trái Phẫu Thuật (Ope Ope - Law)
        addSkillIfAbsent(makeSkill(706, 2066, 383, 1, 0, "ROOM: Phẫu Thuật", 402, 270, 6, 180, 0, 35, 3200, 3,
                "Triển khai không gian ROOM gây 285% sát thương Quả đấm tốc độ lên nhiều mục tiêu", 1, 3, null, 8, 40, 2500));
        addSkillIfAbsent(makeSkill(707, 2067, 383, 1, 0, "Gamma Knife", 403, 240, 3, 120, 0, 45, 4500, 4,
                "Dao năng lượng phá hủy nội tạng gây 350% sát thương Quả đấm tốc độ, gây chảy máu", 1, 3, null, 2, 55, 3500));
        addSkillIfAbsent(makeSkill(708, 2068, 383, 3, 0, "Bác Sĩ Tử Thần", 0, 0, 1, 0, 0, 0, 0, 0,
                "Nội tại Ope Ope: tăng xuyên giáp và sát thương chí mạng cực mạnh", 1, 3,
                new int[][] {{13, 200}, {11, 180}, {10, 100}}, 0, 0, 0));

        // 4. Trái Rồng Xanh (Uo Uo - Kaido)
        addSkillIfAbsent(makeSkill(709, 2069, 115, 1, 0, "Bolo Breath - Long Hỏa", 239, 280, 6, 170, 0, 38, 3000, 3,
                "Hơi thở rồng hủy diệt gây 300% sát thương Quả đấm tốc độ và đốt cháy diện rộng", 1, 2, null, 7, 50, 3500));
        addSkillIfAbsent(makeSkill(710, 2070, 115, 1, 0, "Lôi Minh Bát Quái", 240, 240, 5, 150, 0, 45, 4200, 4,
                "Chùy Haki Bá Vương giáng xuống gây 340% sát thương Quả đấm tốc độ và choáng", 1, 2, null, 1, 45, 2500));
        addSkillIfAbsent(makeSkill(711, 2071, 115, 3, 0, "Thân Rồng Bất Hoại", 0, 0, 1, 0, 0, 0, 0, 0,
                "Nội tại Tứ Hoàng Kaido: tăng mạnh HP, Phòng thủ và Kháng vật lý", 1, 2,
                new int[][] {{15, 8000}, {3, 400}, {26, 180}}, 0, 0, 0));

        // 5. Trái Thần Mặt Trời Nika (Gear 5)
        addSkillIfAbsent(makeSkill(712, 2072, 20, 1, 0, "Bajrang Gun", 244, 300, 8, 200, 0, 50, 4800, 5,
                "Cú đấm khổng lồ Gear 5 gây 380% sát thương Quả đấm tốc độ hủy diệt diện rộng", 1, 2, null, 1, 50, 2800));
        addSkillIfAbsent(makeSkill(713, 2073, 20, 1, 0, "Nắm Đấm Mặt Trời", 227, 250, 4, 140, 0, 28, 2000, 3,
                "Liên hoàn quyền Nika gây 270% sát thương Quả đấm tốc độ tốc độ cực nhanh", 1, 2, null, 12, 35, 2500));
        addSkillIfAbsent(makeSkill(714, 2074, 20, 2, 1, "Nhịp Đập Giải Phóng", 46, 200, 1, 0, 0, 40, 9000, 1,
                "Trống Giải Phóng Gear 5 tăng sức mạnh, chí mạng và giảm hồi chiêu", 1, 2,
                new int[][] {{1, 25}, {10, 180}, {25, 20}}, 12, 40, 4000));
        addSkillIfAbsent(makeSkill(715, 2075, 20, 3, 0, "Hóa Thân Nika", 0, 0, 1, 0, 0, 0, 0, 0,
                "Nội tại Thần Mặt Trời: tăng toàn diện Công, HP tối đa và Chí mạng", 1, 2,
                new int[][] {{1, 20}, {15, 10000}, {10, 150}}, 0, 0, 0));

        // 6. Trái Tơ (Ito Ito - Doflamingo)
        addSkillIfAbsent(makeSkill(716, 2076, 266, 1, 0, "Ngũ Sắc Tuyến", 235, 250, 4, 130, 0, 26, 2400, 3,
                "Năm sợi tơ sắc bén gây 255% sát thương Quả đấm tốc độ và chảy máu", 1, 3, null, 2, 45, 3000));
        addSkillIfAbsent(makeSkill(717, 2077, 266, 1, 0, "Lồng Chim Tử Thần", 236, 280, 7, 190, 0, 42, 4400, 4,
                "Thu hẹp lồng chim gây 320% sát thương Quả đấm tốc độ và trói chân kẻ địch", 1, 3, null, 8, 50, 3000));
        addSkillIfAbsent(makeSkill(718, 2078, 266, 3, 0, "Nghệ Nhân Tơ Nhện", 0, 0, 1, 0, 0, 0, 0, 0,
                "Nội tại Ito Ito: tăng chí mạng và phản đòn sát thương", 1, 3,
                new int[][] {{10, 150}, {14, 150}, {13, 120}}, 0, 0, 0));

        // 7. Trái Độc (Doku Doku - Magellan)
        addSkillIfAbsent(makeSkill(719, 2079, 68, 1, 0, "Thủy Xà Độc", 232, 260, 5, 150, 0, 30, 2600, 3,
                "Rồng độc Hydra tấn công gây 265% sát thương Quả đấm tốc độ và trúng độc nặng", 1, 3, null, 10, 65, 4500));
        addSkillIfAbsent(makeSkill(720, 2080, 68, 1, 0, "Venom Demon", 234, 270, 6, 170, 0, 44, 4300, 4,
                "Ác quỷ kịch độc gây 330% sát thương Quả đấm tốc độ, ăn mòn giáp và trúng độc", 1, 3, null, 10, 80, 5000));
        addSkillIfAbsent(makeSkill(721, 2081, 68, 3, 0, "Kháng Độc Tuyệt Đối", 0, 0, 1, 0, 0, 0, 0, 0,
                "Nội tại Doku Doku: tăng mạnh kháng phép và hút HP khi chiến đấu", 1, 3,
                new int[][] {{27, 200}, {21, 120}, {15, 4500}}, 0, 0, 0));
    }

    /**
     * Generates class core skill templates from Lv 26 up to Lv 50 (with milestone visual effects
     * at Lv 35, 40, 45, 50) for all 5 classes so skill mastery scales smoothly to Lv 50.
     */
    private static void registerExtendedClassSkillLevels() {
        if (Skill_Template.ENTRYS == null) return;
        // Locate highest existing template per (clazz, skillId)
        for (int clazz = 1; clazz <= 5; clazz++) {
            for (int skillId = 0; skillId <= 3; skillId++) {
                Skill_Template base = findHighestBaseClassSkill(clazz, skillId);
                if (base == null) continue;
                int startLv = base.Lv_RQ + 1;
                for (int lv = startLv; lv <= MAX_CLASS_SKILL_LEVEL; lv++) {
                    int idx = extendedIndex(clazz, skillId, lv);
                    int stepsAbove = lv - base.Lv_RQ;
                    int dmg = (int) Math.min(Integer.MAX_VALUE / 2,
                            Math.round(base.damage * (1.0 + stepsAbove * 0.14)));
                    int eff = milestoneEffectForClassSkill(clazz, skillId, lv, base.getTypeEffSkill());
                    int nTarget = Math.min(10, base.nTarget + (lv >= 45 ? 2 : (lv >= 35 ? 1 : 0)));
                    int range = Math.min(340, base.range + (lv >= 40 ? 40 : (lv >= 35 ? 20 : 0)));
                    int rangeLan = Math.min(220, base.rangeLan + (lv >= 40 ? 30 : (lv >= 35 ? 15 : 0)));
                    int mana = Math.min(150, base.manaLost + stepsAbove);
                    int cd = Math.max(600, base.timeDelay - (lv >= 45 ? 250 : (lv >= 35 ? 120 : 0)));
                    String tierTag = lv >= 50 ? " [Thần Cấp 50]"
                            : (lv >= 45 ? " [Tuyệt Kỹ 45]"
                            : (lv >= 40 ? " [Đại Thành 40]"
                            : (lv >= 35 ? " [Đột Phá 35]" : "")));
                    String desc = (base.info != null ? base.info : base.name) + tierTag;
                    Skill_Template copy = makeSkill(idx, skillId, base.idIcon, base.typeSkill, base.typeBuff,
                            base.name, eff, range, nTarget, rangeLan, dmg, mana, cd, base.nKick,
                            desc, lv, base.typeDevil, null, base.idEffSpec, base.perEffSpec, base.timeEffSpec);
                    if (base.op != null) {
                        for (Option o : base.op) {
                            copy.op.add(new Option(o.id, o.getParam()));
                        }
                    }
                    addSkillIfAbsent(copy);
                }
            }
        }
    }

    public static int extendedIndex(int clazz, int skillId, int lv) {
        return EXTENDED_CLASS_INDEX_BASE + ((clazz - 1) * 200) + (skillId * 50) + lv;
    }

    public static boolean isExtendedIndexForClass(int index, int clazz) {
        int min = EXTENDED_CLASS_INDEX_BASE + ((clazz - 1) * 200);
        int max = min + 200;
        return index >= min && index < max;
    }

    private static int milestoneEffectForClassSkill(int clazz, int skillId, int lv, short baseEff) {
        if (lv < 35) return baseEff;
        if (lv >= 50) return (clazz == 1) ? 244 : (clazz == 2) ? 403 : (clazz == 3) ? 240 : (clazz == 4) ? 402 : 244;
        if (lv >= 45) return (clazz == 1) ? 239 : (clazz == 2) ? 238 : (clazz == 3) ? 237 : (clazz == 4) ? 238 : 237;
        if (lv >= 40) return (clazz == 1) ? 228 : (clazz == 2) ? 229 : (clazz == 3) ? 239 : (clazz == 4) ? 231 : 235;
        // lv 35..39
        return (clazz == 1) ? 227 : (clazz == 2) ? 230 : (clazz == 3) ? 228 : (clazz == 4) ? 169 : 229;
    }

    private static Skill_Template findHighestBaseClassSkill(int clazz, int skillId) {
        Skill_Template best = null;
        for (int i = 0; i < Skill_Template.ENTRYS.size(); i++) {
            Skill_Template st = Skill_Template.ENTRYS.get(i);
            if (st.ID != skillId || st.Lv_RQ <= 0 || st.indexSkillInServer >= EXTENDED_CLASS_INDEX_BASE) continue;
            if (!belongsToOriginalClassRange(st.indexSkillInServer, clazz)) continue;
            if (best == null || st.Lv_RQ > best.Lv_RQ) {
                best = st;
            }
        }
        return best;
    }

    private static boolean belongsToOriginalClassRange(int idx, int clazz) {
        switch (clazz) {
            case 1: return (idx >= 0 && idx < 60) || (idx >= 375 && idx < 395) || (idx >= 566 && idx <= 583);
            case 2: return (idx >= 60 && idx < 120) || (idx >= 395 && idx < 415) || (idx >= 584 && idx <= 601);
            case 3: return (idx >= 120 && idx < 180) || (idx >= 415 && idx < 435) || (idx >= 602 && idx <= 619);
            case 4: return (idx >= 180 && idx < 240) || (idx >= 435 && idx < 455) || (idx >= 620 && idx <= 637);
            case 5: return (idx >= 240 && idx < 300) || (idx >= 455 && idx < 475) || (idx >= 638 && idx <= 655);
            default: return false;
        }
    }

    /**
     * 4 Ultimate Active Skills per class (Lv 35, 40, 45, 50) with distinct animations and status effects.
     */
    private static void registerUltimateClassSkills() {
        // Class 1: Võ Sĩ
        addSkillIfAbsent(makeSkill(730, 2100, 20, 1, 0, "Gear 2: Jet Gatling (Lv35)", 227, 250, 5, 140, 0, 30, 2400, 4,
                "Tuyệt kỹ Võ Sĩ Lv35 gây 260% sát thương Quả đấm tốc độ", 1, 0, null, 1, 25, 1800));
        addSkillIfAbsent(makeSkill(731, 2101, 20, 1, 0, "Gear 3: Elephant Gun (Lv40)", 228, 260, 6, 160, 0, 38, 3200, 4,
                "Tuyệt kỹ Võ Sĩ Lv40 gây 310% sát thương Quả đấm tốc độ và đốt cháy", 1, 0, null, 7, 35, 2500));
        addSkillIfAbsent(makeSkill(732, 2102, 20, 1, 0, "Gear 4: Kong Organ (Lv45)", 239, 280, 7, 180, 0, 45, 3800, 5,
                "Tuyệt kỹ Võ Sĩ Lv45 gây 360% sát thương Quả đấm tốc độ diện rộng", 1, 0, null, 1, 40, 2500));
        addSkillIfAbsent(makeSkill(733, 2103, 20, 1, 0, "Bá Vương Haki Tối Thượng (Lv50)", 244, 300, 8, 200, 0, 55, 4500, 5,
                "Tuyệt kỹ Võ Sĩ Lv50 gây 430% sát thương Quả đấm tốc độ hủy diệt", 1, 0, null, 12, 50, 3000));

        // Class 2: Kiếm Khách
        addSkillIfAbsent(makeSkill(734, 2104, 266, 1, 0, "Tam Kiếm: Quỷ Trảm (Lv35)", 230, 250, 5, 140, 0, 30, 2400, 4,
                "Tuyệt kỹ Kiếm Khách Lv35 gây 265% sát thương Quả đấm tốc độ và chảy máu", 1, 0, null, 2, 35, 2500));
        addSkillIfAbsent(makeSkill(735, 2105, 19, 1, 0, "Phi Long Hỏa Diễm (Lv40)", 229, 260, 6, 160, 0, 38, 3200, 4,
                "Tuyệt kỹ Kiếm Khách Lv40 gây 315% sát thương Quả đấm tốc độ", 1, 0, null, 7, 40, 2800));
        addSkillIfAbsent(makeSkill(736, 2106, 114, 1, 0, "Cửu Sơn Bát Hải (Lv45)", 238, 280, 7, 180, 0, 45, 3800, 5,
                "Tuyệt kỹ Kiếm Khách Lv45 gây 365% sát thương Quả đấm tốc độ xé trời", 1, 0, null, 2, 45, 3000));
        addSkillIfAbsent(makeSkill(737, 2107, 383, 1, 0, "Diêm Ma Hắc Kiếm (Lv50)", 403, 300, 8, 200, 0, 55, 4500, 5,
                "Tuyệt kỹ Kiếm Khách Lv50 gây 435% sát thương Quả đấm tốc độ tối thượng", 1, 0, null, 1, 45, 2800));

        // Class 3: Đầu Bếp
        addSkillIfAbsent(makeSkill(738, 2108, 19, 1, 0, "Diable Jambe: Hỏa Cước (Lv35)", 228, 240, 5, 140, 0, 30, 2400, 4,
                "Tuyệt kỹ Đầu Bếp Lv35 gây 260% sát thương Quả đấm tốc độ thiêu đốt", 1, 0, null, 7, 40, 2800));
        addSkillIfAbsent(makeSkill(739, 2109, 115, 1, 0, "Liên Hoàn Phượng Cước (Lv40)", 239, 260, 6, 160, 0, 38, 3200, 4,
                "Tuyệt kỹ Đầu Bếp Lv40 gây 310% sát thương Quả đấm tốc độ", 1, 0, null, 7, 45, 3000));
        addSkillIfAbsent(makeSkill(740, 2110, 114, 1, 0, "Ifrit Jambe: Thanh Hỏa (Lv45)", 237, 280, 7, 180, 0, 45, 3800, 5,
                "Tuyệt kỹ Đầu Bếp Lv45 gây 365% sát thương Quả đấm tốc độ cực nóng", 1, 0, null, 1, 40, 2500));
        addSkillIfAbsent(makeSkill(741, 2111, 175, 1, 0, "Thiên Long Hỏa Diệm Cước (Lv50)", 240, 300, 8, 200, 0, 55, 4500, 5,
                "Tuyệt kỹ Đầu Bếp Lv50 gây 430% sát thương Quả đấm tốc độ", 1, 0, null, 7, 60, 3500));

        // Class 4: Hoa Tiêu
        addSkillIfAbsent(makeSkill(742, 2112, 114, 1, 0, "Bão Sét Zeus (Lv35)", 169, 270, 5, 160, 0, 30, 2400, 4,
                "Tuyệt kỹ Hoa Tiêu Lv35 gây 260% sát thương Quả đấm tốc độ điện giật", 1, 0, null, 6, 40, 2500));
        addSkillIfAbsent(makeSkill(743, 2113, 82, 1, 0, "Hàn Băng Tuyệt Địa (Lv40)", 231, 280, 6, 170, 0, 38, 3200, 4,
                "Tuyệt kỹ Hoa Tiêu Lv40 gây 315% sát thương Quả đấm tốc độ trói chân", 1, 0, null, 8, 45, 2800));
        addSkillIfAbsent(makeSkill(744, 2114, 114, 1, 0, "Thiên Lôi Cuồng Bạo (Lv45)", 238, 290, 7, 190, 0, 45, 3800, 5,
                "Tuyệt kỹ Hoa Tiêu Lv45 gây 365% sát thương Quả đấm tốc độ sấm sét", 1, 0, null, 6, 55, 3000));
        addSkillIfAbsent(makeSkill(745, 2115, 383, 1, 0, "Nộ Khí Đại Dương (Lv50)", 402, 310, 8, 210, 0, 55, 4500, 5,
                "Tuyệt kỹ Hoa Tiêu Lv50 gây 435% sát thương Quả đấm tốc độ", 1, 0, null, 1, 50, 3000));

        // Class 5: Xạ Thủ
        addSkillIfAbsent(makeSkill(746, 2116, 19, 1, 0, "Hỏa Tinh Đạn Pháo (Lv35)", 229, 280, 5, 150, 0, 30, 2400, 4,
                "Tuyệt kỹ Xạ Thủ Lv35 gây 265% sát thương Quả đấm tốc độ", 1, 0, null, 7, 35, 2500));
        addSkillIfAbsent(makeSkill(747, 2117, 266, 1, 0, "Liên Xạ Xuyên Giáp (Lv40)", 235, 290, 6, 165, 0, 38, 3200, 4,
                "Tuyệt kỹ Xạ Thủ Lv40 gây 315% sát thương Quả đấm tốc độ xuyên phá", 1, 0, null, 2, 45, 2800));
        addSkillIfAbsent(makeSkill(748, 2118, 114, 1, 0, "Mưa Đạn Sấm Sét (Lv45)", 237, 300, 7, 185, 0, 45, 3800, 5,
                "Tuyệt kỹ Xạ Thủ Lv45 gây 365% sát thương Quả đấm tốc độ", 1, 0, null, 6, 45, 2800));
        addSkillIfAbsent(makeSkill(749, 2119, 176, 1, 0, "Bách Phát Hủy Diệt (Lv50)", 244, 320, 8, 200, 0, 55, 4500, 5,
                "Tuyệt kỹ Xạ Thủ Lv50 gây 435% sát thương Quả đấm tốc độ tầm xa", 1, 0, null, 1, 50, 3000));
    }

    public static int[] getUltimateSkillIndicesForClass(byte clazz) {
        int c = Math.max(1, Math.min(5, clazz));
        int base = ULTIMATE_INDEX_BASE + (c - 1) * 4;
        return new int[] {base, base + 1, base + 2, base + 3};
    }

    public static final int[] ULTIMATE_REQUIRED_LEVELS = new int[] {35, 40, 45, 50};

    /** Unlocks all eligible Lv 35/40/45/50 ultimate skills for the player's class. */
    public static int unlockUltimateSkills(Player p) throws IOException {
        int[] indices = getUltimateSkillIndicesForClass(p.clazz);
        int added = 0;
        for (int i = 0; i < indices.length; i++) {
            if (p.level < ULTIMATE_REQUIRED_LEVELS[i]) continue;
            int idx = indices[i];
            boolean already = false;
            for (Skill_info sk : p.skill_point) {
                if (sk.temp != null && sk.temp.indexSkillInServer == idx) {
                    already = true;
                    break;
                }
            }
            if (!already) {
                Skill_Template tmpl = Skill_Template.get_temp(idx, 0);
                if (tmpl != null) {
                    Skill_info sk = new Skill_info();
                    sk.temp = tmpl;
                    sk.exp = 0;
                    sk.lvdevil = 0;
                    sk.devilpercent = 0;
                    p.skill_point.add(sk);
                    added++;
                }
            }
        }
        if (added > 0) {
            p.send_skill();
            p.update_info_to_all();
        }
        return added;
    }

    /** Upgrades player's core class skills (ID 0, 1, 2) up to targetLv (up to 50). */
    public static int upgradeCoreSkillsToLevel(Player p, int targetLv) throws IOException {
        int cap = Math.min(MAX_CLASS_SKILL_LEVEL, Math.min(targetLv, p.level));
        int upgraded = 0;
        for (Skill_info sk : p.skill_point) {
            if (sk.temp == null || sk.temp.ID > 3 || sk.temp.Lv_RQ <= 0) continue;
            while (sk.temp.Lv_RQ < cap && Skill_Template.upgrade_skill(sk, p.clazz)) {
                sk.exp = 0;
                upgraded++;
            }
        }
        if (upgraded > 0) {
            p.send_skill();
            p.update_info_to_all();
        }
        return upgraded;
    }

    // ==================== DEVIL FRUIT WARDROBE ====================

    private static short detectCurrentDevilFruitId(Player p) {
        for (Map.Entry<Short, int[]> entry : ALL_FRUIT_SKILLS.entrySet()) {
            int[] skills = entry.getValue();
            for (Skill_info sk : p.skill_point) {
                if (sk.temp == null) continue;
                for (int idx : skills) {
                    if (sk.temp.indexSkillInServer == idx) {
                        return entry.getKey();
                    }
                }
            }
        }
        return -1;
    }

    @SuppressWarnings("unchecked")
    private static JSONObject loadWardrobeJson(int playerId) {
        if (!WARDROBE_DIR.exists()) {
            WARDROBE_DIR.mkdirs();
        }
        File f = new File(WARDROBE_DIR, "player_" + playerId + ".json");
        if (!f.exists()) return new JSONObject();
        try (FileReader fr = new FileReader(f, StandardCharsets.UTF_8)) {
            Object parsed = JSONValue.parse(fr);
            if (parsed instanceof JSONObject) {
                return (JSONObject) parsed;
            }
        } catch (Exception ignored) {
        }
        return new JSONObject();
    }

    private static void saveWardrobeJson(int playerId, JSONObject root) {
        if (!WARDROBE_DIR.exists()) {
            WARDROBE_DIR.mkdirs();
        }
        File f = new File(WARDROBE_DIR, "player_" + playerId + ".json");
        try (FileWriter fw = new FileWriter(f, StandardCharsets.UTF_8)) {
            fw.write(root.toJSONString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Snapshots the player's currently equipped Devil Fruit and all its skill upgrade levels. */
    @SuppressWarnings("unchecked")
    public static void snapshotCurrentDevilFruit(Player p) {
        if (p == null || p.id <= 0) return;
        short fruitId = detectCurrentDevilFruitId(p);
        if (fruitId <= 0) return;
        JSONObject root = loadWardrobeJson(p.id);
        JSONArray skillsArr = new JSONArray();
        for (Skill_info sk : p.skill_point) {
            if (sk.temp != null && isDevilFruitSkill(sk.temp)) {
                JSONArray row = new JSONArray();
                row.add(sk.temp.indexSkillInServer);
                row.add((int) sk.lvdevil);
                row.add((int) sk.devilpercent);
                skillsArr.add(row);
            }
        }
        root.put(String.valueOf(fruitId), skillsArr);
        saveWardrobeJson(p.id, root);
    }

    /** Restores saved lvdevil/devilpercent for the player's current Devil Fruit if previously unlocked. */
    public static void restoreSavedFruitUpgrades(Player p, short fruitId) {
        if (p == null || p.id <= 0 || fruitId <= 0) return;
        JSONObject root = loadWardrobeJson(p.id);
        Object raw = root.get(String.valueOf(fruitId));
        if (!(raw instanceof JSONArray)) return;
        JSONArray skillsArr = (JSONArray) raw;
        for (Object o : skillsArr) {
            if (!(o instanceof JSONArray)) continue;
            JSONArray row = (JSONArray) o;
            if (row.size() < 3) continue;
            int idx = Integer.parseInt(row.get(0).toString());
            byte lv = Byte.parseByte(row.get(1).toString());
            byte pct = Byte.parseByte(row.get(2).toString());
            for (Skill_info sk : p.skill_point) {
                if (sk.temp != null && sk.temp.indexSkillInServer == idx) {
                    sk.lvdevil = lv;
                    sk.devilpercent = pct;
                }
            }
        }
    }

    public static List<Short> getUnlockedWardrobeFruits(Player p) {
        snapshotCurrentDevilFruit(p);
        JSONObject root = loadWardrobeJson(p.id);
        List<Short> result = new ArrayList<>();
        for (Object key : root.keySet()) {
            try {
                short fid = Short.parseShort(key.toString());
                if (ALL_FRUIT_SKILLS.containsKey(fid)) {
                    result.add(fid);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return result;
    }

    public static String getFruitDisplayName(short fruitId) {
        String name = ALL_FRUIT_NAMES.get(fruitId);
        if (name != null) return name;
        ItemTemplate4 it = ItemTemplate4.get_it_by_id(fruitId);
        return it != null ? it.name : ("Trái Ác Quỷ #" + fruitId);
    }

    /** Equips a Devil Fruit (new or legacy) without consuming an item, preserving lvdevil via Wardrobe. */
    public static boolean equipFruitFromWardrobe(Player p, short fruitId) throws IOException {
        if (!ALL_FRUIT_SKILLS.containsKey(fruitId)) return false;
        snapshotCurrentDevilFruit(p);
        // Remove existing Devil Fruit skills (keep Ultimate Class Skills 2100..2119)
        List<Skill_info> toRemove = new ArrayList<>();
        for (Skill_info sk : p.skill_point) {
            if (sk.temp != null && isDevilFruitSkill(sk.temp)) {
                Learn_Skill.remove_skill(p, sk);
                toRemove.add(sk);
            }
        }
        p.skill_point.removeAll(toRemove);

        int[] indices = ALL_FRUIT_SKILLS.get(fruitId);
        for (int idx : indices) {
            Skill_Template tmpl = Skill_Template.get_temp(idx, 0);
            if (tmpl != null) {
                Skill_info sk = new Skill_info();
                sk.temp = tmpl;
                sk.exp = 0;
                sk.lvdevil = 0;
                sk.devilpercent = 0;
                p.skill_point.add(sk);
            }
        }
        restoreSavedFruitUpgrades(p, fruitId);
        snapshotCurrentDevilFruit(p);
        p.send_skill();
        p.update_info_to_all();
        return true;
    }

    /** Handles eating one of the 7 new Devil Fruits from the player's bag. */
    public static void eatNewDevilFruit(Player p, short fruitId) throws IOException {
        FruitSpec spec = getNewFruitSpec(fruitId);
        if (spec == null) return;
        if (p.item.total_item_bag_by_id(4, fruitId) < 1) {
            Service.send_box_ThongBao_OK(p, "Bạn không có " + spec.name + " trong hành trang!");
            return;
        }
        Service.NewDialog_eat_taq(p, spec.skillNames, spec.skillIcons, fruitId);
        equipFruitFromWardrobe(p, fruitId);
        p.item.remove_item47(4, fruitId, 1);
        p.item.update_Inventory(-1, false);
        Service.send_box_ThongBao_OK(p,
                "Bạn đã ăn thành công " + spec.name + "! Trái đã được lưu vào Tủ Trái Ác Quỷ (đổi lại không mất cấp cường hóa).");
    }
}
