package core;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import client.Item;
import client.Player;
import map.Map;
import map.MapTemplate;
import map.Npc;
import map.Vgo;
import template.EffTemplate;
import template.ItemTemplate3;
import template.Item_wear;
import template.Level;
import template.Skill_Template;
import template.Skill_info;

/**
 * Full-Buff Support NPC ("Thần Buff", id -200) for rapid testing and sandbox play.
 * Attached programmatically to starter maps so the immutable SQL dump stays unchanged.
 */
public final class BuffNpcService {
    public static final short NPC_ID = -200;
    public static final short SUBMENU_LEVEL_ID = 9201;
    public static final short SUBMENU_TELEPORT_ID = 9202;

    public static final long BUFF_DURATION_MS = 24L * 60L * 60L * 1000L; // 24 hours
    public static final long GIFT_BERI = 100_000_000L;
    public static final long GIFT_RUBY = 1_000_000L;
    public static final int MAX_BUFF_LEVEL = 100;

    private static final int[] TELEPORT_MAP_IDS = new int[] {0, 1, 9, 17, 25, 33, 41, 49, 79};
    private static final String[] TELEPORT_MAP_NAMES = new String[] {
            "Bãi biển hoang sơ",
            "Làng Cối Xay Gió",
            "Thị trấn Vỏ Sò",
            "Thị trấn Orange",
            "Làng Syrup",
            "Nhà hàng Baratie",
            "Làng Hạt Dẻ",
            "Thị trấn Khởi Đầu",
            "Đảo Little Garden"
    };

    /** Combat stat buffs mapped via Body.java (EffTemplate id = 100 + itemoption id). */
    private static final int[][] COMBAT_STAT_BUFFS = new int[][] {
            {100, 5000},   // Tấn công +5000
            {101, 100},    // Tăng tấn công +100%
            {102, 5000},   // Phép thuật +5000
            {103, 5000},   // Phòng thủ +5000
            {104, 100},    // Tăng P.Thủ +100%
            {110, 500},    // Chí mạng +500
            {111, 500},    // Sát thương chí mạng +500
            {112, 400},    // Né tránh +400
            {113, 500},    // Xuyên giáp +500
            {114, 200},    // Phản đòn +200
            {115, 50000},  // HP +50,000
            {116, 50000},  // MP +50,000
            {117, 100},    // Tăng HP +100%
            {118, 100},    // Tăng MP +100%
            {119, 1000},   // Tự hồi HP
            {120, 1000},   // Tự hồi MP
            {121, 200},    // Hút HP
            {122, 200},    // Hút MP
            {125, 30},     // Giảm thời gian hồi chiêu
            {126, 400},    // Kháng vật lý
            {127, 400}     // Kháng phép
    };

    /** Special world/gameplay buffs defined in EffTemplate.java. */
    private static final int[][] SPECIAL_BUFFS = new int[][] {
            {2, 2},        // x2 EXP
            {3, 3},        // x3 Skill EXP
            {4, 100},      // +100% HP tối đa
            {7, 1},        // Chống PK
            {17, 3},       // Vé kinh nghiệm đặc biệt
            {22, 1}        // x2 Tài nguyên
    };

    private BuffNpcService() {}

    /** Inject NPC Thần Buff into starter maps during Manager.load_database(). */
    public static void attachToMap(MapTemplate mapTemp) {
        if (mapTemp == null || mapTemp.npcs == null) {
            return;
        }
        short x;
        short y;
        if (mapTemp.id == 0) {
            x = 360;
            y = 200;
        } else if (mapTemp.id == 1) {
            x = 260;
            y = 173;
        } else if (mapTemp.id == 9) {
            x = 260;
            y = 173;
        } else {
            return;
        }
        for (int i = 0; i < mapTemp.npcs.size(); i++) {
            if (mapTemp.npcs.get(i).iditem == NPC_ID) {
                return;
            }
        }
        Npc npc = new Npc();
        npc.iditem = NPC_ID;
        npc.name = "Thần Buff";
        npc.namegt = "Buff Full";
        npc.chat = "Ta có thể buff toàn bộ chỉ số, Beri/Ruby, cấp độ, kỹ năng và mở rộng túi rương cho ngươi!";
        npc.x = x;
        npc.y = y;
        npc.isPerson = 1;
        npc.typeIcon = 1;
        npc.wBlock = 0;
        npc.hBlock = 0;
        npc.b3 = 0;
        npc.dataFrame = new byte[] {42, 2};
        npc.head = 0;
        npc.hair = 0;
        npc.wearing = new short[0];
        mapTemp.npcs.add(npc);
    }

    public static void sendMainMenu(Player p) throws IOException {
        MenuController.send_dynamic_menu(p, NPC_ID, "Thần Buff (Full Hỗ Trợ)", new String[] {
                "Buff Full Tất Cả (All-in-One)",
                "Nhận 100M Beri + 1M Ruby",
                "Tăng Cấp & Tiềm Năng",
                "Mở & Nâng Max Toàn Bộ Kỹ Năng",
                "Mở Full Túi (235) & Rương (230)",
                "Buff Chỉ Số Chiến Đấu & x2 EXP (24h)",
                "Hồi Đầy HP / MP & Xóa Trạng Thái Xấu",
                "Dịch Chuyển Nhanh Các Đảo",
                "Nhận Full Bộ Đồ Cam MAX (2 lỗ, Chế tác 100%, Hoàn mỹ)"
        }, null);
    }

    public static void handleMainMenu(Player p, byte index) throws IOException {
        switch (index) {
            case 0: {
                applyAllInOne(p);
                break;
            }
            case 1: {
                grantCurrency(p, GIFT_BERI, GIFT_RUBY);
                Service.send_box_ThongBao_OK(p,
                        "Đã nhận +100.000.000 Beri và +1.000.000 Ruby!\n"
                                + "Hiện có: " + p.get_vang() + " Beri | " + p.get_ngoc() + " Ruby.");
                break;
            }
            case 2: {
                MenuController.send_dynamic_menu(p, SUBMENU_LEVEL_ID, "Tăng Cấp & Tiềm Năng", new String[] {
                        "Tăng +10 Level",
                        "Tăng +30 Level",
                        "Lên thẳng Level 100",
                        "Cộng +500 Tiềm năng & +50 Điểm kỹ năng",
                        "Tẩy điểm tiềm năng miễn phí"
                }, null);
                break;
            }
            case 3: {
                int upgraded = unlockAndMaxAllSkills(p);
                Service.send_box_ThongBao_OK(p,
                        "Đã mở khóa và nâng tối đa toàn bộ kỹ năng (" + upgraded + " lượt nâng)!");
                break;
            }
            case 4: {
                expandStorageToMax(p);
                Service.send_box_ThongBao_OK(p,
                        "Đã mở tối đa Hành trang (" + p.item.max_bag + "/" + Item.BAG_LIMIT
                                + ") và Rương đồ (" + p.item.max_box + "/" + Item.BOX_LIMIT + ")!");
                break;
            }
            case 5: {
                applyAllBuffs(p);
                fullHealAndCleanse(p);
                syncPlayerStats(p);
                Service.send_box_ThongBao_OK(p,
                        "Đã kích hoạt toàn bộ Buff Chiến Đấu (Công/Thủ/Chí mạng/Né/Xuyên giáp/HP/MP/Hút máu) "
                                + "và x2 EXP, x3 Skill EXP, x2 Tài nguyên, Chống PK trong 24 giờ!");
                break;
            }
            case 6: {
                fullHealAndCleanse(p);
                syncPlayerStats(p);
                Service.send_box_ThongBao_OK(p,
                        "Đã hồi đầy 100% HP (" + p.hp + "/" + p.body.get_hp_max(true)
                                + "), MP (" + p.mp + "/" + p.body.get_mp_max(true)
                                + ") và xóa toàn bộ trạng thái bất lợi!");
                break;
            }
            case 7: {
                MenuController.send_dynamic_menu(p, SUBMENU_TELEPORT_ID, "Dịch Chuyển Nhanh",
                        TELEPORT_MAP_NAMES, null);
                break;
            }
            case 8: {
                grantMaxTwoHoleGear(p);
                break;
            }
            default:
                break;
        }
    }

    public static void handleLevelSubmenu(Player p, byte index) throws IOException {
        switch (index) {
            case 0: {
                int target = Math.min(MAX_BUFF_LEVEL, p.level + 10);
                setPlayerLevel(p, target);
                Service.send_box_ThongBao_OK(p, "Đã tăng cấp lên Level " + p.level + "!");
                break;
            }
            case 1: {
                int target = Math.min(MAX_BUFF_LEVEL, p.level + 30);
                setPlayerLevel(p, target);
                Service.send_box_ThongBao_OK(p, "Đã tăng cấp lên Level " + p.level + "!");
                break;
            }
            case 2: {
                setPlayerLevel(p, MAX_BUFF_LEVEL);
                Service.send_box_ThongBao_OK(p, "Đã đạt Level " + p.level + " (tối đa hỗ trợ)!");
                break;
            }
            case 3: {
                p.pointAttribute = (short) Math.min(Short.MAX_VALUE - 100, p.pointAttribute + 500);
                p.pointSkill = Math.min(9999, p.pointSkill + 50);
                syncPlayerStats(p);
                Service.send_box_ThongBao_OK(p,
                        "Đã cộng +500 điểm tiềm năng và +50 điểm kỹ năng!\n"
                                + "Tiềm năng hiện tại: " + p.pointAttribute + " | Điểm kỹ năng: " + p.pointSkill);
                break;
            }
            case 4: {
                p.reset_point(0);
                Service.send_box_ThongBao_OK(p, "Đã tẩy điểm tiềm năng miễn phí!");
                break;
            }
            default:
                break;
        }
    }

    public static void handleTeleportSubmenu(Player p, byte index) throws IOException {
        if (index < 0 || index >= TELEPORT_MAP_IDS.length) {
            return;
        }
        int targetMapId = TELEPORT_MAP_IDS[index];
        Map[] mapGo = Map.get_map_by_id(targetMapId);
        if (mapGo == null || mapGo.length == 0) {
            Service.send_box_ThongBao_OK(p, "Bản đồ này chưa khả dụng!");
            return;
        }
        if (p.map != null && p.map.template.id == mapGo[0].template.id) {
            Service.send_box_ThongBao_OK(p, "Bạn đang ở " + TELEPORT_MAP_NAMES[index] + " rồi!");
            return;
        }
        Vgo vgo = new Vgo();
        vgo.map_go = mapGo;
        for (int i = 0; i < mapGo[0].template.npcs.size(); i++) {
            Npc npcTemp = mapGo[0].template.npcs.get(i);
            if ("Bản đồ".equals(npcTemp.namegt) || npcTemp.iditem == NPC_ID) {
                vgo.xnew = npcTemp.x;
                vgo.ynew = (short) (npcTemp.y < 250 ? npcTemp.y + 20 : npcTemp.y - 20);
                break;
            }
        }
        if (vgo.xnew == 0 || vgo.ynew == 0) {
            vgo.xnew = (short) Math.max(120, mapGo[0].template.maxW / 2);
            vgo.ynew = (short) Math.max(150, mapGo[0].template.maxH / 2);
        }
        p.goto_map(vgo);
    }

    public static void applyAllInOne(Player p) throws IOException {
        grantCurrency(p, GIFT_BERI, GIFT_RUBY);
        if (p.level < 50) {
            setPlayerLevel(p, 50);
        }
        p.pointAttribute = (short) Math.min(Short.MAX_VALUE - 100, p.pointAttribute + 500);
        p.pointSkill = Math.min(9999, p.pointSkill + 50);
        int upgraded = unlockAndMaxAllSkills(p);
        expandStorageToMax(p);
        applyAllBuffs(p);
        fullHealAndCleanse(p);
        syncPlayerStats(p);
        Service.send_box_ThongBao_OK(p,
                "BUFF FULL THÀNH CÔNG!\n"
                        + "- +100M Beri & +1M Ruby\n"
                        + "- Level " + p.level + " (+500 Tiềm năng, +50 Điểm skill)\n"
                        + "- Mở & nâng tối đa kỹ năng (" + upgraded + " lượt)\n"
                        + "- Full Túi 235 ô & Rương 230 ô\n"
                        + "- Full Buff Chiến Đấu + x2 EXP + x3 Skill + Chống PK (24h)\n"
                        + "- Hồi đầy 100% HP/MP!");
    }

    private static void grantCurrency(Player p, long beri, long ruby) throws IOException {
        p.update_vang(beri);
        p.update_ngoc(ruby);
        p.update_money();
    }

    private static void setPlayerLevel(Player p, int targetLevel) throws IOException {
        int clamped = Math.max(2, Math.min(MAX_BUFF_LEVEL, targetLevel));
        if (clamped > p.level) {
            p.level = (short) (clamped - 1);
            p.exp = Level.ENTRYS[p.level - 1].exp - 1;
            p.update_exp(1, false);
        }
        syncPlayerStats(p);
    }

    private static int unlockAndMaxAllSkills(Player p) throws IOException {
        int upgraded = 0;
        List<Skill_info> skills = p.skill_point != null ? p.skill_point : new ArrayList<>();
        for (int i = 0; i < skills.size(); i++) {
            Skill_info sk = skills.get(i);
            if (sk == null || sk.temp == null || sk.temp.ID >= 2000) {
                continue;
            }
            if (sk.temp.Lv_RQ == -1) {
                Skill_Template learned = Skill_Template.get_temp(sk.temp.indexSkillInServer, 0);
                if (learned != null) {
                    sk.temp = learned;
                    sk.exp = 0;
                    upgraded++;
                }
            }
            int guard = 0;
            while (guard < 25 && Skill_Template.upgrade_skill(sk, p.clazz)) {
                upgraded++;
                guard++;
            }
        }
        p.send_skill();
        syncPlayerStats(p);
        return upgraded;
    }

    private static void expandStorageToMax(Player p) throws IOException {
        synchronized (p) {
            p.item.max_bag = Item.BAG_LIMIT;
            p.item.max_box = Item.BOX_LIMIT;
        }
        p.item.send_maxbag_Inventory();
        p.item.send_maxbox_Inventory();
        p.item.update_Inventory(-1, false);
        p.item.update_assets_Inventory(false);
        p.item.update_assets_Box(false);
    }

    private static void applyAllBuffs(Player p) {
        for (int[] b : COMBAT_STAT_BUFFS) {
            setOrRefreshEff(p, b[0], b[1], BUFF_DURATION_MS);
        }
        for (int[] b : SPECIAL_BUFFS) {
            setOrRefreshEff(p, b[0], b[1], BUFF_DURATION_MS);
        }
    }

    private static void setOrRefreshEff(Player p, int id, int param, long durationMs) {
        EffTemplate existing = p.get_eff(id);
        if (existing != null) {
            existing.param = param;
            existing.time = System.currentTimeMillis() + durationMs;
        } else {
            p.add_new_eff(id, param, durationMs);
        }
    }

    private static void fullHealAndCleanse(Player p) {
        for (int effId = 200; effId <= 216; effId++) {
            EffTemplate debuff = p.get_eff(effId);
            if (debuff != null) {
                debuff.time = System.currentTimeMillis() - 1000L;
            }
        }
        p.isdie = false;
        p.hp = p.body.get_hp_max(true);
        p.mp = p.body.get_mp_max(true);
    }

    public static void grantMaxTwoHoleGear(Player p) throws IOException {
        int maxReqLv = Math.max(30, Math.min(100, (p.level >= 100) ? 100 : ((p.level / 10) * 10)));
        List<ItemTemplate3> chosen = new ArrayList<>();
        for (int typeEquip = 0; typeEquip < 6; typeEquip++) {
            ItemTemplate3 best = null;
            for (int i = 0; i < ItemTemplate3.ENTRYS.size(); i++) {
                ItemTemplate3 t = ItemTemplate3.ENTRYS.get(i);
                if (t == null || t.typeEquip != typeEquip) continue;
                if (t.clazz != 0 && t.clazz != p.clazz) continue;
                if (t.color == 3 && t.level <= maxReqLv) {
                    if (best == null || t.level > best.level) {
                        best = t;
                    }
                }
            }
            if (best != null) {
                chosen.add(best);
            }
        }
        if (chosen.isEmpty()) {
            Service.send_box_ThongBao_OK(p, "Không tìm thấy bộ trang bị Cam phù hợp cho hệ phái!");
            return;
        }
        if (p.item.able_bag() < chosen.size()) {
            Service.send_box_ThongBao_OK(p, "Cần trống ít nhất " + chosen.size() + " ô hành trang!");
            return;
        }
        for (ItemTemplate3 t : chosen) {
            Item_wear iw = new Item_wear();
            iw.setupMaxTwoHole(t.id);
            if (iw.template != null) {
                p.item.add_item_bag3(iw);
            }
        }
        p.item.update_Inventory(-1, false);
        Service.send_box_ThongBao_OK(p,
                "Đã buff trọn bộ " + chosen.size() + " món Trang Bị Cam MAX (mốc Lv" + maxReqLv + "):\n"
                + "- Sẵn 2 lỗ khảm đá\n"
                + "- Chế tác 100%\n"
                + "- Phẩm chất Hoàn mỹ\n"
                + "- Toàn bộ dòng chỉ số đạt MAX gốc!");
    }

    private static void syncPlayerStats(Player p) throws IOException {
        p.update_eff();
        Service.UpdateInfoMaincharInfo(p);
        Service.Main_char_Info(p);
        p.update_info_to_all();
    }
}
