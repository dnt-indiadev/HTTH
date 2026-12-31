package activities;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import client.Player;
import core.CustomContentService;
import core.Manager;
import core.Service;
import core.Util;
import io.Message;
import template.ItemBag47;
import template.ItemTemplate4;
import template.ItemTemplate7;

public class VongQuay {

    public static short[] ID_ITEM = new short[]{174, 173, 221, 222, 223, 7, 159, 133, //
        112, 224, 29, 225, 48, 158};

    private static ItemBag47 get_random(Player p) {
        ItemBag47 result = null;
        if (70 > Util.random(120)) {
            return result;
        }
        int random = Util.random(10_000);
        if (random < 3000 && random > 2200 && p.level > 19) {
            if (70 > Util.random(120)) { // RUONG AC QUY
                result = new ItemBag47();
                result.id = 29;
                result.category = 4;
                result.quant = 1;
            } else {
                result = new ItemBag47();
                result.id = 158;
                result.category = 4;
                result.quant = 1;
            }
        } else if (random < 1600 && random > 1300 && p.level > 19) { // Nguyen lieu upgrade skinn
            result = new ItemBag47();
            result.id = (short) (5 > Util.random(120) ? -3 : -2);
            result.category = 7;
            result.quant = 1;
        } else if (random < 800 && p.level > 19) {
            if (60 > Util.random(120)) { // DA HAI THACH
                result = new ItemBag47();
                result.id = 221;
                result.category = 4;
                result.quant = 1;
            } else if (50 > Util.random(120)) {
                result = new ItemBag47();
                result.id = 222;
                result.category = 4;
                result.quant = 1;
            } else if (40 > Util.random(120)) {
                result = new ItemBag47();
                result.id = 223;
                result.category = 4;
                result.quant = 1;
            } else if (30 > Util.random(120)) {
                result = new ItemBag47();
                result.id = 224;
                result.category = 4;
                result.quant = 1;
            } else if (20 > Util.random(120)) {
                result = new ItemBag47();
                result.id = 225;
                result.category = 4;
                result.quant = 1;
            } else {
                result = new ItemBag47();
                result.id = 226;
                result.category = 4;
                result.quant = 1;
            }
        } else if (random < 2000) { // RUONG CAM
            result = new ItemBag47();
            result.id = (short) (((p.level < 11 ? 11 : p.level) / 10) + 111);
            result.category = 4;
            result.quant = 1;
            return result;
        } else if (random < 5000 && p.level > 19) { // DA KHAM
            short[] rd = new short[]{48, 54, 60, 66, 72, 78};
            result = new ItemBag47();
            result.id = rd[Util.random(rd.length)];
            result.category = 4;
            result.quant = (short) 1;
        } else if (random < 8000) {
            if (33 > Util.random(120)) { // TREASURE
                result = new ItemBag47();
                result.id = (short) ((p.level / 10) + 7);
                result.category = 4;
                result.quant = (short) 1;
            } else if (33 > Util.random(120)) { // x XP
                result = new ItemBag47();
                result.id = (short) 159;
                result.category = 4;
                result.quant = (short) 1;
            } else { // x XP
                result = new ItemBag47();
                result.id = (short) 133;
                result.category = 4;
                result.quant = (short) 1;
            }
        } else {
            if (50 > Util.random(120)) { // HP MP
                result = new ItemBag47();
                result.id = 173;
                result.category = 4;
                result.quant = (short) Util.random(2, 6);
            } else {
                result = new ItemBag47();
                result.id = 174;
                result.category = 4;
                result.quant = (short) Util.random(2, 6);
            }
        }
        if (150 > Util.random(250)) {
            if (5 > Util.random(120)) {
                result = new ItemBag47();
                result.id = 416;
                result.category = 4;
                result.quant = 1;
            }
            if (3 > Util.random(120)) {
                result = new ItemBag47();
                result.id = 339;
                result.category = 4;
                result.quant = 1;
            }
            if (5 > Util.random(120)) {
                result = new ItemBag47();
                result.id = 11;
                result.category = 7;
                result.quant = 1;
            }
            if (2 > Util.random(120)) {
                result = new ItemBag47();
                result.id = 10;
                result.category = 7;
                result.quant = 1;
            }
            if (2 > Util.random(120)) {
                result = new ItemBag47();
                result.id = 362;
                result.category = 4;
                result.quant = 1;
            }
            if (1 > Util.random(120)) {
                result = new ItemBag47();
                result.id = 323;
                result.category = 4;
                result.quant = 1;
        }
    }
    return result ;
}

public static void show_table(Player p) throws IOException {
        Message m = new Message(54);
        m.writer().writeByte(0);
        p.conn.addmsg(m);
        m.cleanup();
    }

    public static void process(Player p, Message m2) throws IOException {
        byte action = m2.reader().readByte();
        switch (action) {
            case 3: {
                Message m = new Message(54);
                m.writer().writeByte(3);
                m.writer().writeByte(VongQuay.ID_ITEM.length);
                for (int i = 0; i < VongQuay.ID_ITEM.length; i++) {
                    m.writer().writeByte(4);
                    m.writer().writeShort(ItemTemplate4.get_it_by_id(VongQuay.ID_ITEM[i]).icon);
                }
                p.conn.addmsg(m);
                m.cleanup();
                break;
            }
            case 4: {
                Service.send_box_yesno(p, 36, "Thông báo",
                        "Bạn cần mua bao nhiêu thẻ quay? Giá mỗi thẻ quay là 15 ruby",
                        new String[]{"1 thẻ", "3 thẻ", "Hủy"}, new byte[]{-1, -1, 1});
                break;
            }
            case 2:
            case 1: {
                int quant_reward = 0;
                if (action == 1) {
                    if (p.item.total_item_bag_by_id(4, 232) < 1) {
                        Service.send_box_ThongBao_OK(p, "Không đủ vé!");
                        return;
                    }
                    p.item.remove_item47(4, 232, 1);
                    quant_reward = 3;
                } else {
                    if (p.item.total_item_bag_by_id(4, 232) < 3) {
                        Service.send_box_ThongBao_OK(p, "Không đủ vé!");
                        return;
                    }
                    p.item.remove_item47(4, 232, 3);
                    quant_reward = 9;
                }
                ItemBag47[] list_reward = new ItemBag47[quant_reward];
                for (int i = 0; i < quant_reward; i++) {
                    list_reward[i] = VongQuay.get_random(p);
                }
                if (list_reward[0] == null && list_reward[1] == null && list_reward[2] == null) {
                    ItemBag47 it = new ItemBag47();
                    it.id = (short) Util.random(2, 6);
                    it.category = 4;
                    it.quant = (short) Util.random(1, 6);
                    list_reward[Util.random(3)] = it;
                }
                boolean add_vang = false;
                Message m = new Message(54);
                m.writer().writeByte(action);
                m.writer().writeByte(list_reward.length);
                for (int i = 0; i < list_reward.length; i++) {
                    if (list_reward[i] == null) { // lose
                        if (!add_vang && 15 > Util.random(120)) {
                            int vang_receiv = (10 > Util.random(120)) ? Util.random(10_000, 20_000)
                                    : Util.random(1_000, 2_000);
                            m.writer().writeByte(4);
                            m.writer().writeUTF("Beri");
                            m.writer().writeShort(0);
                            m.writer().writeInt(vang_receiv);
                            m.writer().writeByte(0);
                            p.update_vang(vang_receiv);
                            p.update_money();
                            add_vang = true;
                        } else {
                            m.writer().writeByte(0);
                            m.writer().writeUTF("");
                            m.writer().writeShort(-1);
                            m.writer().writeInt(0);
                            m.writer().writeByte(0);
                        }
                    } else {
                        if (list_reward[i].id == -2) {
                            ItemTemplate7 template7 = ItemTemplate7.get_it_by_id(16);
                            m.writer().writeByte(7); // type
                            m.writer().writeUTF(template7.name);
                            m.writer().writeShort(template7.icon);
                            m.writer().writeInt(1); // quant
                            m.writer().writeByte(0); // color
                            //
                            if (!p.item.add_item_bag47(7, template7.id, 1)) {
                                // Service.send_box_ThongBao_OK(p, "Hành trang không đủ chỗ trống");
                            }
                        } else if (list_reward[i].id == -3) {
                            ItemTemplate7 template7 = ItemTemplate7.get_it_by_id(17);
                            m.writer().writeByte(7); // type
                            m.writer().writeUTF(template7.name);
                            m.writer().writeShort(template7.icon);
                            m.writer().writeInt(1); // quant
                            m.writer().writeByte(0); // color
                            //
                            if (!p.item.add_item_bag47(7, template7.id, 1)) {
                                // Service.send_box_ThongBao_OK(p, "Hành trang không đủ chỗ trống");
                            }
                        } else {
                          if (list_reward[i].category == 4) {
                ItemTemplate4 template4 = ItemTemplate4.get_it_by_id(list_reward[i].id);
                m.writer().writeByte(4); // type
                m.writer().writeUTF(template4.name);
                m.writer().writeShort(template4.icon);
                m.writer().writeInt(1); // quant
                m.writer().writeByte(0); // color
              } else if (list_reward[i].category == 7) {
                ItemTemplate7 template4 = ItemTemplate7.get_it_by_id(list_reward[i].id);
                m.writer().writeByte(7); // type
                m.writer().writeUTF(template4.name);
                m.writer().writeShort(template4.icon);
                m.writer().writeInt(1); // quant
                m.writer().writeByte(0); // color
              } else {
                return;
              }
              //
              if (!p.item.add_item_bag47(list_reward[i].category, list_reward[i].id, 1)) {
              }
                        }
                    }
                }
                p.conn.addmsg(m);
                m.cleanup();
                p.item.update_Inventory(-1, false);
                break;
            }
        }
    }

    /**
     * Bulk Buggy treasure spin (x10 / x100 / x999).
     * Consumes exact ticket count (item4 id 232), auto-overflows into chest if bag is full,
     * and includes rare drops for the 7 new Devil Fruits.
     */
    public static void spinBulk(Player p, int times) throws IOException {
        if (times <= 0 || times > 999) {
            return;
        }
        int have = p.item.total_item_bag_by_id(4, 232);
        if (have < times) {
            Service.send_box_ThongBao_OK(p,
                    "Không đủ vé quay Buggy! Cần " + times + " vé, hiện có " + have + " vé.");
            return;
        }
        p.item.remove_item47(4, 232, times);

        long totalBeri = 0;
        int toBagCount = 0;
        int toBoxCount = 0;
        int droppedCount = 0;
        Map<String, Integer> rareSummary = new LinkedHashMap<>();
        Map<String, Integer> newFruitSummary = new LinkedHashMap<>();

        for (int t = 0; t < times; t++) {
            boolean gotAny = false;
            boolean gotBeri = false;
            for (int slot = 0; slot < 3; slot++) {
                ItemBag47 reward = VongQuay.get_random(p);
                if (reward == null) {
                    if (!gotBeri && 15 > Util.random(120)) {
                        int beri = (10 > Util.random(120)) ? Util.random(10_000, 20_000)
                                : Util.random(1_000, 2_000);
                        totalBeri += beri;
                        gotBeri = true;
                        gotAny = true;
                    }
                    continue;
                }
                gotAny = true;
                byte cat = reward.category;
                short id = reward.id;
                int qty = Math.max(1, reward.quant);
                if (id == -2) {
                    cat = 7;
                    id = 16;
                } else if (id == -3) {
                    cat = 7;
                    id = 17;
                }
                int addStatus = addRewardBagOrBox(p, cat, id, qty);
                if (addStatus == 1) toBagCount += qty;
                else if (addStatus == 2) toBoxCount += qty;
                else droppedCount += qty;

                // Track notable rewards for summary
                if ((cat == 4 && (id == 29 || id == 158 || id == 416 || id == 339 || id == 362 || id == 323
                        || (id >= 221 && id <= 226)))
                        || (cat == 7 && (id == 10 || id == 11 || id == 16 || id == 17))) {
                    String name = (cat == 4)
                            ? (ItemTemplate4.get_it_by_id(id) != null ? ItemTemplate4.get_it_by_id(id).name : ("Item4#" + id))
                            : (ItemTemplate7.get_it_by_id(id) != null ? ItemTemplate7.get_it_by_id(id).name : ("Item7#" + id));
                    rareSummary.put(name, rareSummary.getOrDefault(name, 0) + qty);
                }
            }
            if (!gotAny) {
                short fallbackId = (short) Util.random(2, 6);
                int fallbackQty = Util.random(1, 6);
                int addStatus = addRewardBagOrBox(p, (byte) 4, fallbackId, fallbackQty);
                if (addStatus == 1) toBagCount += fallbackQty;
                else if (addStatus == 2) toBoxCount += fallbackQty;
                else droppedCount += fallbackQty;
            }
            // Rare roll for 7 new Devil Fruits (strictly rare: ~0.45% per ticket)
            if (Util.random(220) == 0) {
                short fruitId = CustomContentService.rollRandomNewDevilFruit();
                String fruitName = CustomContentService.getFruitDisplayName(fruitId);
                int addStatus = addRewardBagOrBox(p, (byte) 4, fruitId, 1);
                if (addStatus == 1) toBagCount++;
                else if (addStatus == 2) toBoxCount++;
                else droppedCount++;
                newFruitSummary.put(fruitName, newFruitSummary.getOrDefault(fruitName, 0) + 1);
                Manager.gI().chatKTG(0,
                        p.name + " quay Buggy trúng cực phẩm " + fruitName + "!", 5);
            }
        }

        if (totalBeri > 0) {
            p.update_vang(totalBeri);
            p.update_money();
        }
        p.item.update_Inventory(-1, false);

        StringBuilder sb = new StringBuilder();
        sb.append("Quay nhanh Buggy x").append(times).append(" hoàn tất!\n");
        sb.append("- Đã dùng: ").append(times).append(" vé quay\n");
        sb.append("- Tổng Beri nhận: ").append(Util.number_format(totalBeri)).append("\n");
        sb.append("- Vật phẩm vào hành trang: ").append(toBagCount);
        if (toBoxCount > 0) sb.append(" | Tự chuyển vào Rương: ").append(toBoxCount);
        if (droppedCount > 0) sb.append(" | Bị tràn (cả túi & rương đầy): ").append(droppedCount);
        if (!newFruitSummary.isEmpty()) {
            sb.append("\n\n=== TRÁI ÁC QUỶ MỚI TRÚNG ===");
            for (Map.Entry<String, Integer> e : newFruitSummary.entrySet()) {
                sb.append("\n+ ").append(e.getKey()).append(" x").append(e.getValue());
            }
        }
        if (!rareSummary.isEmpty()) {
            sb.append("\n\n=== VẬT PHẨM HIẾM ===");
            int shown = 0;
            for (Map.Entry<String, Integer> e : rareSummary.entrySet()) {
                if (shown++ >= 12) {
                    sb.append("\n... và nhiều vật phẩm khác!");
                    break;
                }
                sb.append("\n- ").append(e.getKey()).append(" x").append(e.getValue());
            }
        }
        Service.send_box_ThongBao_OK(p, sb.toString());
    }

    /** Returns 1 if added to bag, 2 if overflowed to chest, 0 if both full. */
    public static int addRewardBagOrBox(Player p, byte cat, short id, int quant) {
        if (p.item.add_item_bag47(cat, id, quant)) {
            return 1;
        }
        if (p.item.add_item_box47(cat, id, quant)) {
            return 2;
        }
        return 0;
    }
}
