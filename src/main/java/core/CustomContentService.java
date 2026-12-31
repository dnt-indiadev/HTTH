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
import template.Skill_Template;
import template.Skill_info;

/**
 * Persistent Devil Fruit Wardrobe (original fruits only) and safe legacy cleanup helpers
 * for accounts that previously saved removed custom content (7 new fruits, +16..+20 gear,
 * Lv 26-50 extended skills, or Lv 35-50 ultimate skills).
 */
public final class CustomContentService {
    private static final File WARDROBE_DIR = new File(".local/devil-wardrobe");

    private static final Map<Short, int[]> ALL_FRUIT_SKILLS = new LinkedHashMap<>();
    private static final Map<Short, String> ALL_FRUIT_NAMES = new LinkedHashMap<>();

    static {
        // Original 17 Devil Fruits for wardrobe recognition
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
    }

    private CustomContentService() {}

    /** Returns true for the removed custom Devil Fruit item IDs (1010..1016). */
    public static boolean isRemovedNewDevilFruit(int itemId) {
        return itemId >= 1010 && itemId <= 1016;
    }

    public static boolean isDevilFruitSkill(Skill_Template temp) {
        return temp != null && temp.ID >= 2000 && temp.ID < 2100;
    }

    /**
     * Resolves a saved skill index from DB back to an original skill template:
     * - Normal original skills return directly via Skill_Template.get_temp(rawIndex, exp).
     * - Removed Lv 26-50 extended core skills (>= 1000) downgrade safely to highest original Lv 25 template.
     * - Removed 7-fruit skills (700..721) and ultimate skills (730..749) return null.
     */
    public static Skill_Template resolveLegacySkillTemplate(short rawIndex, byte clazz, long exp) {
        Skill_Template direct = Skill_Template.get_temp(rawIndex, exp);
        if (direct != null) {
            return direct;
        }
        if (rawIndex >= 1000) {
            int skillId = ((rawIndex - 1000) % 200) / 50;
            return findHighestOriginalClassSkill(clazz, skillId);
        }
        return null;
    }

    private static Skill_Template findHighestOriginalClassSkill(int clazz, int skillId) {
        Skill_Template best = null;
        for (int i = 0; i < Skill_Template.ENTRYS.size(); i++) {
            Skill_Template st = Skill_Template.ENTRYS.get(i);
            if (st == null || st.ID != skillId || st.Lv_RQ <= 0 || st.Lv_RQ > 25) continue;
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

    /** Populates original Devil Fruit display names after Manager.load_database(). */
    public static void registerTemplates() {
        for (Short fid : ALL_FRUIT_SKILLS.keySet()) {
            ItemTemplate4 it = ItemTemplate4.get_it_by_id(fid);
            if (it != null && it.name != null && !it.name.isBlank()) {
                ALL_FRUIT_NAMES.put(fid, it.name);
            }
        }
        System.out.println("CustomContentService loaded: Devil Fruit Wardrobe (original fruits only).");
    }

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

    /** Snapshots the player's currently equipped original Devil Fruit and its skill upgrade levels. */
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

    /** Restores saved lvdevil/devilpercent for the player's current original Devil Fruit if previously unlocked. */
    public static void restoreSavedFruitUpgrades(Player p, short fruitId) {
        if (p == null || p.id <= 0 || fruitId <= 0) return;
        if (!ALL_FRUIT_SKILLS.containsKey(fruitId)) return;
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

    /** Equips an original Devil Fruit without consuming an item, preserving lvdevil via Wardrobe. */
    public static boolean equipFruitFromWardrobe(Player p, short fruitId) throws IOException {
        if (!ALL_FRUIT_SKILLS.containsKey(fruitId)) return false;
        snapshotCurrentDevilFruit(p);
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
}
