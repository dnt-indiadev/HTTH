package activities;

import client.Player;
import core.Manager;
import core.MenuController;
import core.Service;
import core.Util;
import io.Message;
import template.ItemTemplate7;
import template.Item_wear;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class UpgradeSuperItem {
    public static int[][] MATERIAL = new int[][] { //
            new int[] {100, 15, 2_000_000, 30}, // 3
            new int[] {100, 20, 2_500_000, 30}, // 4
            new int[] {100, 25, 3_000_000, 50}, // 5
            new int[] {100, 30, 3_200_000, 50}, // 6
            new int[] {100, 35, 3_500_000, 50}, // 7
            new int[] {100, 40, 4_000_000, 70}, // 8
            new int[] {100, 45, 4_500_000, 70}, // 9
            new int[] {100, 50, 4_500_000, 70} // 10
    };

    public static void show_table(Player p) throws IOException {
        Message m = new Message(66);
        m.writer().writeByte(7);
        p.conn.addmsg(m);
        m.cleanup();
        p.data_super_upgrade = new int[] {-1, 0, 0, 0};
    }

    public static void process(Player p, Message m2) throws IOException {
        byte type = m2.reader().readByte();
        short id = m2.reader().readShort();
        byte beri_gem = m2.reader().readByte();
        byte num = m2.reader().readByte();
        if (type == 4 && beri_gem == 0 && num == 0) { // add item3
            Item_wear it_select = p.item.bag3[id];
            if (it_select != null) {
                if (!UpgradeSuperItem.check_it_can_upgrade_super(p, it_select)) {
                    return;
                }
                Message m = new Message(66);
                m.writer().writeByte(4);
                m.writer().writeShort(id);
                //
                m.writer().writeShort(it_select.template.color == 3 ? 4 : 3);
                m.writer().writeShort(UpgradeSuperItem.get_material(1, it_select));
                m.writer().writeShort(1);
                m.writer().writeShort(UpgradeSuperItem.get_material(0, it_select));
                p.conn.addmsg(m);
                m.cleanup();
                p.data_super_upgrade[0] = id;
            }
        } else if (type == 6 && id == 6 && (beri_gem == 1 || beri_gem == 0)) { // add or remove
                                                                               // item7 mai rua
            if (num > 0 && p.item.total_item_bag_by_id(7, 6) < num || num > 5 || num < 0) {
                return;
            }
            Message m = new Message(66);
            m.writer().writeByte(6);
            m.writer().writeByte(num);
            m.writer().writeShort(id);
            m.writer().writeByte(num);
            p.conn.addmsg(m);
            m.cleanup();
            p.data_super_upgrade[1] = num;
        } else if (type == 14 && id == 10 && (beri_gem == 1 || beri_gem == 0) && num == 1) { // add
                                                                                             // or
                                                                                             // remove
                                                                                             // item7
                                                                                             // khien
            if (beri_gem > 0 && p.item.total_item_bag_by_id(7, 10) < beri_gem) {
                return;
            }
            Message m = new Message(66);
            m.writer().writeByte(14);
            m.writer().writeByte(beri_gem);
            m.writer().writeShort(id);
            p.conn.addmsg(m);
            m.cleanup();
            p.data_super_upgrade[2] = beri_gem;
        } else if (type == 5 && id == 11 && (beri_gem == 1 || beri_gem == 0) && num == 1) { // add
                                                                                            // or
                                                                                            // remove
                                                                                            // item7
                                                                                            // thien
                                                                                            // thach
                                                                                            // may
                                                                                            // man
            if (beri_gem > 0 && p.item.total_item_bag_by_id(7, 11) < beri_gem) {
                return;
            }
            Message m = new Message(66);
            m.writer().writeByte(5);
            m.writer().writeByte(beri_gem);
            m.writer().writeShort(id);
            p.conn.addmsg(m);
            m.cleanup();
            p.data_super_upgrade[3] = beri_gem;
        } else if (type == 1 && beri_gem == 0 && num == 0) { // request use beri or ruby
            Item_wear it_select = p.item.bag3[id];
            if (it_select != null) {
                if (!UpgradeSuperItem.check_it_can_upgrade_super(p, it_select)) {
                    return;
                }
                Message m = new Message(66);
                m.writer().writeByte(1);
                m.writer().writeUTF("Bạn có muốn cường hóa vật phẩm " + it_select.template.name
                        + " lên cấp " + (it_select.levelup + 1));
                m.writer().writeInt(UpgradeSuperItem.get_material(2, it_select));
                m.writer().writeShort(UpgradeSuperItem.get_material(3, it_select));
                m.writer().writeShort(id);
                p.conn.addmsg(m);
                m.cleanup();
            }
        } else if (type == 7 && id == 0 && beri_gem == 0 && num == 0) { // open upgrade from shop
                                                                        // material
            UpgradeSuperItem.show_table(p);
        } else if (type == 2 && (beri_gem == 1 || beri_gem == 2) && num == 0) { // start upgrade
            Item_wear it_select = p.item.bag3[id];
            if (it_select != null) {
                if (!UpgradeSuperItem.check_it_can_upgrade_super(p, it_select)) {
                    return;
                }
                if (it_select.levelup >= 15) {
                    Service.send_box_ThongBao_OK(p, "Trang bị đã Cường hóa cấp tối đa!");
                    return;
                }
                if (it_select.template.typeEquip > 7) {
                    Service.send_box_ThongBao_OK(p, "Trang bị này không thể nâng cấp!");
                    return;
                }
                int material_0 = UpgradeSuperItem.get_material(0, it_select);
                int material_1 = UpgradeSuperItem.get_material(1, it_select);
                if (p.item.total_item_bag_by_id(7, 1) < material_0) {
                    Service.send_box_ThongBao_OK(p,
                            "Không đủ " + material_0 + " " + ItemTemplate7.get_it_by_id(1).name);
                    return;
                }
                int id_matrial_1 = it_select.template.color == 3 ? 4 : 3;
                if (p.item.total_item_bag_by_id(7, id_matrial_1) < material_1) {
                    Service.send_box_ThongBao_OK(p, "Không đủ " + material_1 + " "
                            + ItemTemplate7.get_it_by_id(id_matrial_1).name);
                    return;
                }
                if (beri_gem == 1) {
                    int vang_req = UpgradeSuperItem.get_material(2, it_select);
                    if (p.get_vang() < vang_req) {
                        Service.send_box_ThongBao_OK(p, "Không đủ " + vang_req + " beri");
                        return;
                    }
                    p.update_vang(-vang_req);
                } else {
                    int vang_req = UpgradeSuperItem.get_material(3, it_select);
                    if (p.get_ngoc() < vang_req) {
                        Service.send_box_ThongBao_OK(p, "Không đủ " + vang_req + " ruby");
                        return;
                    }
                    p.update_ngoc(-vang_req);
                }
                p.update_money();
                p.item.remove_item47(7, 1, material_0);
                p.item.remove_item47(7, id_matrial_1, material_1);
                int percent_decrease_level = 80;
                int percent_suc = 5;
                if (p.data_super_upgrade[1] >= 1 && p.data_super_upgrade[1] <= 5) {
                    percent_decrease_level -= (p.data_super_upgrade[1]) * 15;
                    p.item.remove_item47(7, 6, p.data_super_upgrade[1]);
                }
                if (p.data_super_upgrade[2] == 1) {
                    percent_decrease_level -= 20;
                    p.item.remove_item47(7, 10, p.data_super_upgrade[2]);
                } else if (it_select.levelup == 14 || it_select.levelup == 13) {
                    percent_decrease_level = 120;
                }
                if (p.data_super_upgrade[3] == 1) {
                    percent_suc += 5;
                    p.item.remove_item47(7, 11, p.data_super_upgrade[3]);
                }
                // System.out.println(percent_decrease_level);
                //
                boolean suc = percent_suc > Util.random(120 + it_select.levelup * 2);
                Message m = new Message(66);
                if (suc) {
                    it_select.levelup++;
                    m.writer().writeByte(2);
                    m.writer().writeUTF("Bạn đã cường hóa thành công vật phẩm "
                            + it_select.template.name + " lên cấp " + it_select.levelup);
                    Manager.gI()
                            .chatKTG(0,
                                    (p.name + " cường hóa thành công " + it_select.template.name
                                            + " lên +" + it_select.levelup + ", thật là may mắn"),
                                    5);
                } else {
                    if (it_select.levelup > 10 && percent_decrease_level > Util.random(120)) {
                        int decrese_random = Util.random(4);
                        it_select.levelup -= decrese_random;
                        if (it_select.levelup < 10) {
                            it_select.levelup = 10;
                        }
                        m.writer().writeByte(3);
                        m.writer().writeUTF("Cường hóa thất bại, vật phẩm bị giảm cấp cường hóa về "
                                + it_select.levelup);
                    } else {
                        m.writer().writeByte(3);
                        m.writer().writeUTF("Cường hóa thất bại, vật phẩm không bị giảm cấp");
                    }
                }
                p.conn.addmsg(m);
                m.cleanup();
                //
                p.item.update_Inventory(-1, false);
                p.data_super_upgrade = new int[] {-1, 0, 0, 0};
            }
        }
    }

    private static int get_material(int type, Item_wear it_select) {
        int result = 0;
        int tier = it_select.levelup - 10;
        int delta = 0;
        int index = (it_select.template.level / 10) - 3;
        result = UpgradeSuperItem.MATERIAL[index][type];
        if (it_select.template.level == 30) {
            delta = (result * 3) / 10;
        } else if (it_select.template.level == 40) {
            delta = (result * 2) / 10;
        } else {
            delta = result / 10;
        }
        while (tier > 0) {
            result += delta;
            tier--;
        }
        return result;
    }

    private static boolean check_it_can_upgrade_super(Player p, Item_wear it_select)
            throws IOException {
        if (it_select.template.color != 2 && it_select.template.color != 3) {
            Service.send_box_ThongBao_OK(p,
                    "Phẩm chất trang bị Tím hoặc Cam mới có thể tiến hành Siêu Cường Hóa!");
            return false;
        }
        if (it_select.levelup < 10) {
            Service.send_box_ThongBao_OK(p,
                    "Trang bị đã Cường hóa +10 mới có thể tiến hành Siêu Cường Hóa!");
            return false;
        }
        if (it_select.template.level < 30 || it_select.template.level > 100) {
            Service.send_box_ThongBao_OK(p,
                    "Cấp trang bị phải từ Level 3x trở lên mới có thể tiến hành Siêu Cường Hóa!");
            return false;
        }
        return true;
    }

    public static final short SUBMENU_SUPER_BATCH_10 = 9320;
    public static final short SUBMENU_SUPER_BATCH_20 = 9321;
    public static final short SUBMENU_SUPER_BATCH_30 = 9322;
    public static final short SUBMENU_SUPER_BATCH_MODE = 9323;

    // Stores pending [bagIndex, maxHits] per player ID while selecting payment/support mode
    private static final ConcurrentHashMap<Integer, int[]> PENDING_BATCH = new ConcurrentHashMap<>();

    public static void openBatchMenu(Player p, int maxHits) throws IOException {
        List<Integer> slots = getEligibleSuperSlots(p);
        if (slots.isEmpty()) {
            Service.send_box_ThongBao_OK(p,
                    "Không có trang bị Tím/Cam (Lv30-100, +10..+14) trong hành trang để Cường Hóa Cao Cấp!\n(Hãy tháo đồ ra hành trang trước.)");
            return;
        }
        int limit = Math.min(slots.size(), 15);
        String[] labels = new String[limit];
        for (int i = 0; i < limit; i++) {
            Item_wear it = p.item.bag3[slots.get(i)];
            labels[i] = it.template.name + " [+" + it.levelup + "] (Lv" + it.template.level + ")";
        }
        short submenuId = (maxHits == 10) ? SUBMENU_SUPER_BATCH_10
                : ((maxHits == 20) ? SUBMENU_SUPER_BATCH_20 : SUBMENU_SUPER_BATCH_30);
        MenuController.send_dynamic_menu(p, submenuId,
                "CH Cao Cấp Nhanh x" + maxHits + " hit - Chọn đồ", labels, null);
    }

    private static List<Integer> getEligibleSuperSlots(Player p) {
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < p.item.bag3.length; i++) {
            Item_wear it = p.item.bag3[i];
            if (it == null || it.template == null) continue;
            if (it.template.color != 2 && it.template.color != 3) continue;
            if (it.levelup < 10 || it.levelup >= 15) continue;
            if (it.template.level < 30 || it.template.level > 100) continue;
            if (it.template.typeEquip > 7) continue;
            slots.add(i);
        }
        return slots;
    }

    public static void handleBatchItemSelect(Player p, int menuIndex, int maxHits) throws IOException {
        List<Integer> slots = getEligibleSuperSlots(p);
        if (menuIndex < 0 || menuIndex >= slots.size()) {
            return;
        }
        int bagIdx = slots.get(menuIndex);
        Item_wear it = p.item.bag3[bagIdx];
        if (it == null || it.template == null) return;
        PENDING_BATCH.put(p.id, new int[] {bagIdx, maxHits});
        MenuController.send_dynamic_menu(p, SUBMENU_SUPER_BATCH_MODE,
                it.template.name + " [+" + it.levelup + "] x" + maxHits + " hit",
                new String[] {
                        "Đập bằng Beri (Tự dùng full 5 Mai Rùa + Khiên + Thiên Thạch)",
                        "Đập bằng Ruby (Tự dùng full 5 Mai Rùa + Khiên + Thiên Thạch)",
                        "Đập bằng Beri (Chỉ dùng Bột, không dùng đá hỗ trợ)",
                        "Đập bằng Ruby (Chỉ dùng Bột, không dùng đá hỗ trợ)"
                }, null);
    }

    public static void handleBatchModeSelect(Player p, int modeIndex) throws IOException {
        int[] pending = PENDING_BATCH.remove(p.id);
        if (pending == null || pending.length < 2) {
            return;
        }
        int bagIdx = pending[0];
        int maxHits = pending[1];
        if (bagIdx < 0 || bagIdx >= p.item.bag3.length) return;
        Item_wear it = p.item.bag3[bagIdx];
        if (it == null || it.template == null) {
            Service.send_box_ThongBao_OK(p, "Không tìm thấy trang bị trong hành trang!");
            return;
        }
        if (!check_it_can_upgrade_super(p, it)) return;
        if (it.levelup >= 15) {
            Service.send_box_ThongBao_OK(p, "Trang bị đã Cường hóa cấp tối đa (+15)!");
            return;
        }
        boolean useRuby = (modeIndex == 1 || modeIndex == 3);
        boolean useSupport = (modeIndex == 0 || modeIndex == 1);

        int startLv = it.levelup;
        int attempts = 0;
        int successes = 0;
        int downgrades = 0;
        int totalBot1 = 0;
        int totalBot2 = 0;
        int totalMaiRua = 0;
        int totalKhien = 0;
        int totalThienThach = 0;
        long totalBeri = 0;
        long totalRuby = 0;
        int idMat1 = (it.template.color == 3 ? 4 : 3);
        String stopReason = "Hoàn tất " + maxHits + " hit liên tục.";

        for (int h = 0; h < maxHits; h++) {
            if (it.levelup >= 15) {
                stopReason = "Dừng sớm vì trang bị đã đạt tối đa +15!";
                break;
            }
            int mat0 = get_material(0, it);
            int mat1 = get_material(1, it);
            if (p.item.total_item_bag_by_id(7, 1) < mat0) {
                stopReason = "Dừng sớm vì thiếu " + mat0 + " " + ItemTemplate7.get_it_by_id(1).name + ".";
                break;
            }
            if (p.item.total_item_bag_by_id(7, idMat1) < mat1) {
                stopReason = "Dừng sớm vì thiếu " + mat1 + " " + ItemTemplate7.get_it_by_id(idMat1).name + ".";
                break;
            }
            if (useRuby) {
                int rubyReq = get_material(3, it);
                if (p.get_ngoc() < rubyReq) {
                    stopReason = "Dừng sớm vì không đủ " + rubyReq + " Ruby.";
                    break;
                }
                p.update_ngoc(-rubyReq);
                totalRuby += rubyReq;
            } else {
                int beriReq = get_material(2, it);
                if (p.get_vang() < beriReq) {
                    stopReason = "Dừng sớm vì không đủ " + Util.number_format(beriReq) + " Beri.";
                    break;
                }
                p.update_vang(-beriReq);
                totalBeri += beriReq;
            }

            p.item.remove_item47(7, 1, mat0);
            p.item.remove_item47(7, idMat1, mat1);
            totalBot1 += mat0;
            totalBot2 += mat1;
            attempts++;

            int percent_decrease_level = 80;
            int percent_suc = 5;
            if (useSupport) {
                int maiRuaUse = Math.min(5, p.item.total_item_bag_by_id(7, 6));
                if (maiRuaUse > 0) {
                    percent_decrease_level -= maiRuaUse * 15;
                    p.item.remove_item47(7, 6, maiRuaUse);
                    totalMaiRua += maiRuaUse;
                }
                if (p.item.total_item_bag_by_id(7, 10) > 0) {
                    percent_decrease_level -= 20;
                    p.item.remove_item47(7, 10, 1);
                    totalKhien++;
                } else if (it.levelup == 14 || it.levelup == 13) {
                    percent_decrease_level = 120;
                }
                if (p.item.total_item_bag_by_id(7, 11) > 0) {
                    percent_suc += 5;
                    p.item.remove_item47(7, 11, 1);
                    totalThienThach++;
                }
            } else if (it.levelup == 14 || it.levelup == 13) {
                percent_decrease_level = 120;
            }

            boolean suc = percent_suc > Util.random(120 + it.levelup * 2);
            if (suc) {
                it.levelup++;
                successes++;
                Manager.gI().chatKTG(0,
                        (p.name + " cường hóa thành công " + it.template.name
                                + " lên +" + it.levelup + ", thật là may mắn"),
                        5);
            } else if (it.levelup > 10 && percent_decrease_level > Util.random(120)) {
                int decrese_random = Util.random(4);
                if (decrese_random > 0) {
                    downgrades++;
                }
                it.levelup -= decrese_random;
                if (it.levelup < 10) {
                    it.levelup = 10;
                }
            }
        }

        if (attempts == 0) {
            Service.send_box_ThongBao_OK(p, "Không thể cường hóa! " + stopReason);
            return;
        }
        p.update_money();
        p.item.update_Inventory(-1, false);
        StringBuilder sb = new StringBuilder();
        sb.append("Kết quả CH Cao Cấp nhanh ").append(it.template.name).append(" (x").append(maxHits).append("):\n");
        sb.append("- Đã đập: ").append(attempts).append(" hit (Thành công: ").append(successes)
                .append(" | Thất bại: ").append(attempts - successes).append(" | Rớt cấp: ").append(downgrades).append(")\n");
        sb.append("- Cấp trang bị: +").append(startLv).append(" -> +").append(it.levelup).append("\n");
        sb.append("- Tiêu hao: ").append(Util.number_format(totalBot1)).append(" Bột CH, ")
                .append(Util.number_format(totalBot2)).append(" ").append(ItemTemplate7.get_it_by_id(idMat1).name);
        if (totalBeri > 0) sb.append(", ").append(Util.number_format(totalBeri)).append(" Beri");
        if (totalRuby > 0) sb.append(", ").append(Util.number_format(totalRuby)).append(" Ruby");
        if (totalMaiRua > 0 || totalKhien > 0 || totalThienThach > 0) {
            sb.append("\n- Đá hỗ trợ đã dùng: ").append(totalMaiRua).append(" Mai Rùa, ")
                    .append(totalKhien).append(" Khiên, ").append(totalThienThach).append(" Thiên Thạch");
        }
        sb.append("\n- ").append(stopReason);
        Service.send_box_ThongBao_OK(p, sb.toString());
    }
}
