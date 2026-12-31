package core;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import activities.VongQuay;
import client.Player;
import io.Message;
import map.Boss;
import map.MapTemplate;
import map.Npc;
import map.Vgo;
import template.ItemBag47;
import template.ItemFashion;
import template.ItemFashionP;
import template.ItemFashionP2;
import template.ItemTemplate3;
import template.ItemTemplate4;
import template.ItemTemplate7;
import template.Item_wear;
import template.Option;

/**
 * Full-Item Merchant & Endgame Utility NPC ("Siêu Thị Toàn Năng", id -201):
 * - Full item shops (Equipment, Cat 4 items excluding new rare Devil Fruits, Cat 7 materials, Fashion)
 * - Wholesale x100 / x999 shop (Buggy tickets, Đá Ác Quỷ, Đá Hải Thạch, Búa đục túi, Super Upgrade mats)
 * - Bulk Chest Opener x10 / x100 (auto-overflows into chest)
 * - Devil Fruit Wardrobe (swap unlocked Devil Fruits without losing lvdevil)
 * - Live Boss Tracker & Instant Boss Summoner
 * - Ultimate Skills Lv 35 / 40 / 45 / 50 unlocker & mastery booster
 * - Fast Bag Cleaner & Auto-Store to Chest
 */
public final class MegaShopNpcService {
    public static final short NPC_ID = -201;
    public static final short NPC_SPEED_ID = -202;

    public static final short SUBMENU_FULL_SHOP = 9301;
    public static final short SUBMENU_WHOLESALE = 9302;
    public static final short SUBMENU_BULK_CHEST = 9303;
    public static final short SUBMENU_WARDROBE = 9304;
    public static final short SUBMENU_BOSS = 9305;
    public static final short SUBMENU_ULTIMATE_SKILLS = 9306;
    public static final short SUBMENU_BAG_TOOLS = 9307;
    public static final short SUBMENU_BUGGY_TICKET_BUY = 9308;
    public static final short SUBMENU_FULL_CAT4_PAGES = 9311;
    public static final short SUBMENU_FULL_EQUIP_TIER = 9312;
    public static final short SUBMENU_FULL_FASHION_PAGES = 9313;

    private static final int CAT4_PAGE_SIZE = 50;

    private MegaShopNpcService() {}

    /** Inject NPC Siêu Thị Toàn Năng into key town maps during Manager.load_database(). */
    public static void attachToMap(MapTemplate mapTemp) {
        if (mapTemp == null || mapTemp.npcs == null) return;
        short x;
        short y;
        if (mapTemp.id == 0) {
            x = 415;
            y = 200;
        } else if (mapTemp.id == 1) {
            x = 315;
            y = 173;
        } else if (mapTemp.id == 9) {
            x = 315;
            y = 173;
        } else if (mapTemp.id == 25) {
            x = 315;
            y = 173;
        } else {
            return;
        }
        boolean hasShop = false;
        boolean hasSpeed = false;
        for (int i = 0; i < mapTemp.npcs.size(); i++) {
            short existingId = mapTemp.npcs.get(i).iditem;
            if (existingId == NPC_ID) hasShop = true;
            if (existingId == NPC_SPEED_ID) hasSpeed = true;
        }
        if (!hasShop) {
            Npc npc = new Npc();
            npc.iditem = NPC_ID;
            npc.name = "Siêu Thị Toàn Năng";
            npc.namegt = "Full Shop";
            npc.chat = "Bán full vật phẩm, mua sỉ x999, mở rương x100, Tủ Trái Ác Quỷ, săn Boss & tuyệt kỹ Lv50!";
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
        if (!hasSpeed) {
            Npc speedNpc = new Npc();
            speedNpc.iditem = NPC_SPEED_ID;
            speedNpc.name = "Thần Thời Gian";
            speedNpc.namegt = "Tốc Độ";
            speedNpc.chat = "Điều chỉnh tốc độ game 1.0x / 1.2x / 1.5x / 2.0x ngay lập tức!";
            speedNpc.x = (short) (x + 50);
            speedNpc.y = y;
            speedNpc.isPerson = 1;
            speedNpc.typeIcon = 1;
            speedNpc.wBlock = 0;
            speedNpc.hBlock = 0;
            speedNpc.b3 = 0;
            speedNpc.dataFrame = new byte[] {42, 2};
            speedNpc.head = 0;
            speedNpc.hair = 0;
            speedNpc.wearing = new short[0];
            mapTemp.npcs.add(speedNpc);
        }
    }

    public static void sendSpeedMenu(Player p) throws IOException {
        MenuController.send_dynamic_menu(p, NPC_SPEED_ID, "Thần Thời Gian (Tốc Độ Game)", new String[] {
                "Tốc độ 1.0x (Chuẩn gốc)",
                "Tốc độ 1.2x (Mặc định - Nhanh nhẹ)",
                "Tốc độ 1.5x (Nhanh)",
                "Tốc độ 2.0x (Siêu tốc)"
        }, null);
    }

    public static void handleSpeedMenu(Player p, byte index) throws IOException {
        int[] speeds = new int[] {100, 120, 150, 200};
        String[] labels = new String[] {"1.0x (Chuẩn gốc)", "1.2x (Nhanh nhẹ)", "1.5x (Nhanh)", "2.0x (Siêu tốc)"};
        if (index < 0 || index >= speeds.length) return;
        Service.sendGameSpeed(p, speeds[index]);
        Service.send_box_ThongBao_OK(p,
                "Đã đổi tốc độ game sang " + labels[index] + "!\n(Tốc độ được tự động lưu trên máy cho lần mở game sau.)");
    }

    public static void sendMainMenu(Player p) throws IOException {
        MenuController.send_dynamic_menu(p, NPC_ID, "Siêu Thị Toàn Năng", new String[] {
                "1. Shop Bán Full Vật Phẩm (Đồ / Item / Nguyên Liệu / Thời Trang)",
                "2. Mua Sỉ Nhanh x100 / x999 (Vé Buggy, Đá Ác Quỷ, Búa, Bột...)",
                "3. Mở Rương Nhanh x10 / x100",
                "4. Tủ Lưu Trái Ác Quỷ (Đổi Trái Không Mất Cấp)",
                "5. Săn Boss Đang Sống / Triệu Hồi Siêu Trùm",
                "6. Tuyệt Kỹ Cấp 35 / 40 / 45 / 50",
                "7. Dọn Túi Nhanh / Cất Đồ Vào Rương"
        }, null);
    }

    public static void handleMainMenu(Player p, byte index) throws IOException {
        switch (index) {
            case 0:
                MenuController.send_dynamic_menu(p, SUBMENU_FULL_SHOP, "Shop Bán Full Vật Phẩm", new String[] {
                        "Full Trang Bị Cam MAX (2 lỗ, CT 100%, Hoàn mỹ)",
                        "Full Vật Phẩm Cat 4 (Theo Trang - Trừ 7 Trái Mới)",
                        "Full Nguyên Liệu Cat 7 (Tất Cả)",
                        "Tủ Thời Trang 102 Bộ (Xem Trước)",
                        "Tiệm Tóc (Xem Trước)",
                        "Thẩm Mỹ Viện / Khuôn Mặt (Xem Trước)"
                }, null);
                break;
            case 1:
                MenuController.send_dynamic_menu(p, SUBMENU_WHOLESALE, "Mua Sỉ x100 / x999", new String[] {
                        "Vé Quay Buggy x100 (1.500 Ruby)",
                        "Vé Quay Buggy x999 (14.985 Ruby)",
                        "Đá Ác Quỷ x100 (500.000 Beri)",
                        "Đá Ác Quỷ x999 (4.995.000 Beri)",
                        "Búa Đục Túi Cấp 1 x100 (500 Ruby)",
                        "Combo Siêu Cường Hóa +11..+20 (x500 Bột + x50 Mai Rùa/Khiên/Thiên Thạch)",
                        "Full Đá Hải Thạch Cấp 1-6 (mỗi loại x50 - 1.000 Ruby)"
                }, null);
                break;
            case 2:
                MenuController.send_dynamic_menu(p, SUBMENU_BULK_CHEST, "Mở Rương Nhanh x10 / x100", new String[] {
                        "Mở Rương Đại Ác Quỷ x10 (ID 158 - Có Tỷ Lệ 7 Trái Mới)",
                        "Mở Rương Đại Ác Quỷ x100 (ID 158 - Tự Cất Vào Rương)",
                        "Mở Rương Ác Quỷ x10 (ID 29)",
                        "Mở Rương Ác Quỷ x100 (ID 29)",
                        "Mở Tất Cả Rương Cam Trong Túi (Tối Đa 100 Rương)",
                        "Mở Tất Cả Rương Châu Báu Trong Túi (Tối Đa 100 Rương)"
                }, null);
                break;
            case 3:
                openWardrobeMenu(p);
                break;
            case 4:
                openBossMenu(p);
                break;
            case 5:
                MenuController.send_dynamic_menu(p, SUBMENU_ULTIMATE_SKILLS, "Kỹ Năng Cấp 35 / 40 / 45 / 50", new String[] {
                        "Mở Khóa Tuyệt Kỹ Mới Lv 35 / 40 / 45 / 50 (Theo Hệ Phái)",
                        "Đột Phá Kỹ Năng Chính Lên Cấp 35 (Yêu Cầu Lv 35)",
                        "Đột Phá Kỹ Năng Chính Lên Cấp 40 (Yêu Cầu Lv 40)",
                        "Đột Phá Kỹ Năng Chính Lên Cấp 45 (Yêu Cầu Lv 45)",
                        "Đột Phá Kỹ Năng Chính Lên Cấp 50 (Yêu Cầu Lv 50)"
                }, null);
                break;
            case 6:
                MenuController.send_dynamic_menu(p, SUBMENU_BAG_TOOLS, "Dọn Túi Nhanh", new String[] {
                        "Bán Rác Trang Bị Trắng/Xanh Chưa Cường Hóa (+0)",
                        "Bán Rác Trang Bị Trắng/Xanh/Tím Chưa Cường Hóa (+0)",
                        "Cất Toàn Bộ Nguyên Liệu & Đá Thừa Vào Rương Đồ",
                        "Kiểm Tra Sức Chứa Túi & Rương"
                }, null);
                break;
        }
    }

    public static void handleFullShopMenu(Player p, byte index) throws IOException {
        switch (index) {
            case 0:
                MenuController.send_dynamic_menu(p, SUBMENU_FULL_EQUIP_TIER, "Chọn Cấp Bộ Trang Bị Cam (Full 6 Món)", new String[] {
                        "Bộ Cam Lv 30 (6 món theo hệ phái - 1.000.000 Beri)",
                        "Bộ Cam Lv 50 (6 món theo hệ phái - 2.000.000 Beri)",
                        "Bộ Cam Lv 70 (6 món theo hệ phái - 3.500.000 Beri)",
                        "Bộ Cam Lv 90 (6 món theo hệ phái - 5.000.000 Beri)",
                        "Bộ Cam Lv 100 (6 món theo hệ phái - 8.000.000 Beri)"
                }, null);
                break;
            case 1:
                openFullCat4PagesMenu(p);
                break;
            case 2:
                sendFullCat7Shop(p);
                break;
            case 3:
                ItemFashionP.show_table(p, 105);
                break;
            case 4:
                ItemFashionP.show_table(p, 103);
                break;
            case 5:
                ItemFashionP.show_table(p, 108);
                break;
        }
    }

    public static void handleFullEquipTier(Player p, byte index) throws IOException {
        int[] levels = new int[] {30, 50, 70, 90, 100};
        long[] costs = new long[] {1_000_000L, 2_000_000L, 3_500_000L, 5_000_000L, 8_000_000L};
        if (index < 0 || index >= levels.length) return;
        int reqLv = levels[index];
        long cost = costs[index];
        if (p.get_vang() < cost) {
            Service.send_box_ThongBao_OK(p, "Không đủ " + Util.number_format(cost) + " Beri!");
            return;
        }
        List<ItemTemplate3> chosen = new ArrayList<>();
        for (int typeEquip = 0; typeEquip < 6; typeEquip++) {
            ItemTemplate3 best = null;
            for (int i = 0; i < ItemTemplate3.ENTRYS.size(); i++) {
                ItemTemplate3 t = ItemTemplate3.ENTRYS.get(i);
                if (t.typeEquip != typeEquip) continue;
                if (t.clazz != 0 && t.clazz != p.clazz) continue;
                if (t.level <= reqLv && t.color == 3) {
                    if (best == null || t.level > best.level) {
                        best = t;
                    }
                }
            }
            if (best != null) chosen.add(best);
        }
        if (chosen.isEmpty()) {
            Service.send_box_ThongBao_OK(p, "Không tìm thấy trang bị phù hợp cho hệ phái của bạn.");
            return;
        }
        if (p.item.able_bag() < chosen.size()) {
            Service.send_box_ThongBao_OK(p, "Cần trống ít nhất " + chosen.size() + " ô hành trang!");
            return;
        }
        p.update_vang(-cost);
        p.update_money();
        for (ItemTemplate3 t : chosen) {
            Item_wear iw = new Item_wear();
            iw.setupMaxTwoHole(t.id);
            if (iw.template != null) {
                p.item.add_item_bag3(iw);
            }
        }
        p.item.update_Inventory(-1, false);
        Service.send_box_ThongBao_OK(p,
                "Đã mua thành công trọn bộ " + chosen.size() + " món Trang Bị Cam MAX Lv" + reqLv
                + " (2 lỗ khảm, Chế tác 100%, Hoàn mỹ, chỉ số MAX)! Có thể mang tới Johny cường hóa lên tới +20.");
    }

    private static List<ItemTemplate4> getSellableCat4Items() {
        List<ItemTemplate4> list = new ArrayList<>();
        for (int i = 0; i < ItemTemplate4.ENTRYS.size(); i++) {
            ItemTemplate4 t = ItemTemplate4.ENTRYS.get(i);
            if (t == null || t.name == null || t.name.isBlank()) continue;
            // Respect user's A2 preference: new Devil Fruits are drop-only (Buggy & Rương Đại Ác Quỷ)
            if (CustomContentService.isNewDevilFruit(t.id)) continue;
            // Skip items whose icon PNG does not exist in any zoom folder so no blank slots show up
            if (Service.resolveIconPath((byte) 4, 2000 + t.icon) == null) continue;
            list.add(t);
        }
        return list;
    }

    private static void openFullCat4PagesMenu(Player p) throws IOException {
        List<ItemTemplate4> all = getSellableCat4Items();
        int pages = Math.max(1, (all.size() + CAT4_PAGE_SIZE - 1) / CAT4_PAGE_SIZE);
        int maxMenus = Math.min(pages, 12);
        String[] labels = new String[maxMenus];
        for (int i = 0; i < maxMenus; i++) {
            int start = i * CAT4_PAGE_SIZE;
            int end = Math.min(all.size(), start + CAT4_PAGE_SIZE);
            labels[i] = "Trang " + (i + 1) + " (ID " + all.get(start).id + " .. " + all.get(end - 1).id + ")";
        }
        MenuController.send_dynamic_menu(p, SUBMENU_FULL_CAT4_PAGES, "Shop Full Vật Phẩm Cat 4", labels, null);
    }

    public static void handleFullCat4Page(Player p, byte pageIndex) throws IOException {
        List<ItemTemplate4> all = getSellableCat4Items();
        int start = pageIndex * CAT4_PAGE_SIZE;
        if (start < 0 || start >= all.size()) return;
        int end = Math.min(all.size(), start + CAT4_PAGE_SIZE);
        Message m = new Message(-19);
        m.writer().writeByte(121); // Custom full cat 4 shop type handled in Service.buy_item (avoids Fashion 114 conflict)
        m.writer().writeUTF("Siêu Thị Cat 4 - Trang " + (pageIndex + 1));
        m.writer().writeByte(4);
        m.writer().writeShort(end - start);
        for (int i = start; i < end; i++) {
            ItemTemplate4 t = all.get(i);
            m.writer().writeShort(t.id);
            m.writer().writeShort(1);
        }
        p.conn.addmsg(m);
        m.cleanup();
    }

    private static void sendFullCat7Shop(Player p) throws IOException {
        Message m = new Message(-19);
        m.writer().writeByte(120); // Full cat 7 shop handled in Service.buy_item (avoids Fashion 114 conflict)
        m.writer().writeUTF("Siêu Thị Full Nguyên Liệu");
        m.writer().writeByte(7);
        m.writer().writeShort(ItemTemplate7.ENTRYS.size());
        for (int i = 0; i < ItemTemplate7.ENTRYS.size(); i++) {
            m.writer().writeByte(ItemTemplate7.ENTRYS.get(i).id);
            m.writer().writeShort(1);
        }
        p.conn.addmsg(m);
        m.cleanup();
    }

    private static void openFullFashionMenu(Player p) throws IOException {
        int count = Math.min(ItemFashion.ENTRYS.size(), 15);
        if (count <= 0) {
            Service.send_box_ThongBao_OK(p, "Hiện chưa có dữ liệu thời trang.");
            return;
        }
        String[] labels = new String[count];
        for (int i = 0; i < count; i++) {
            ItemFashion f = ItemFashion.ENTRYS.get(i);
            labels[i] = f.name + " (" + Math.max(50, f.price) + " Ruby)";
        }
        MenuController.send_dynamic_menu(p, SUBMENU_FULL_FASHION_PAGES, "Shop Thời Trang", labels, null);
    }

    public static void handleFullFashionBuy(Player p, byte index) throws IOException {
        if (index < 0 || index >= ItemFashion.ENTRYS.size()) return;
        ItemFashion f = ItemFashion.ENTRYS.get(index);
        for (ItemFashionP2 owned : p.fashion) {
            if (owned.id == f.ID) {
                Service.send_box_ThongBao_OK(p, "Bạn đã sở hữu thời trang " + f.name + " rồi!");
                return;
            }
        }
        int cost = Math.max(50, f.price);
        if (p.get_ngoc() < cost) {
            Service.send_box_ThongBao_OK(p, "Không đủ " + cost + " Ruby để mua " + f.name + "!");
            return;
        }
        p.update_ngoc(-cost);
        p.update_money();
        ItemFashionP2 add = new ItemFashionP2();
        add.id = f.ID;
        add.level = 0;
        add.is_use = false;
        p.fashion.add(add);
        p.update_fashionP2(add);
        p.update_info_to_all();
        Service.send_box_ThongBao_OK(p, "Đã mua thành công thời trang " + f.name + "! Mở tủ thời trang để mặc.");
    }

    /** Handles wholesale x100 / x999 purchases. */
    public static void handleWholesaleMenu(Player p, byte index) throws IOException {
        switch (index) {
            case 0: // 100 Buggy tickets = 1500 Ruby
                buyBulkWithRuby(p, (byte) 4, (short) 232, 100, 1500, "Vé Quay Buggy");
                break;
            case 1: // 999 Buggy tickets = 14985 Ruby
                buyBulkWithRuby(p, (byte) 4, (short) 232, 999, 14985, "Vé Quay Buggy");
                break;
            case 2: // 100 Đá Ác Quỷ
                buyBulkWithBeri(p, (byte) 7, (short) 9, 100, 500_000L, "Đá Ác Quỷ");
                break;
            case 3: // 999 Đá Ác Quỷ
                buyBulkWithBeri(p, (byte) 7, (short) 9, 999, 4_995_000L, "Đá Ác Quỷ");
                break;
            case 4: // 100 Búa đục túi
                buyBulkWithRuby(p, (byte) 4, (short) 416, 100, 500, "Búa đục túi Cấp 1");
                break;
            case 5: { // Super upgrade combo
                int rubyCost = 1200;
                if (p.get_ngoc() < rubyCost) {
                    Service.send_box_ThongBao_OK(p, "Không đủ " + rubyCost + " Ruby!");
                    return;
                }
                p.update_ngoc(-rubyCost);
                p.update_money();
                VongQuay.addRewardBagOrBox(p, (byte) 7, (short) 1, 500);  // Bột cường hóa
                VongQuay.addRewardBagOrBox(p, (byte) 7, (short) 3, 500);  // Bột tím
                VongQuay.addRewardBagOrBox(p, (byte) 7, (short) 4, 500);  // Bột vàng
                VongQuay.addRewardBagOrBox(p, (byte) 7, (short) 6, 50);   // Mai rùa
                VongQuay.addRewardBagOrBox(p, (byte) 7, (short) 10, 50);  // Khiên
                VongQuay.addRewardBagOrBox(p, (byte) 7, (short) 11, 50);  // Thiên thạch may mắn
                p.item.update_Inventory(-1, false);
                Service.send_box_ThongBao_OK(p,
                        "Đã mua Combo Siêu Cường Hóa +11..+20 (x500 Bột CH/Tím/Vàng + x50 Mai Rùa/Khiên/Thiên Thạch)!");
                break;
            }
            case 6: { // Đá Hải Thạch 1..6 x50
                int rubyCost = 1000;
                if (p.get_ngoc() < rubyCost) {
                    Service.send_box_ThongBao_OK(p, "Không đủ " + rubyCost + " Ruby!");
                    return;
                }
                p.update_ngoc(-rubyCost);
                p.update_money();
                for (short id = 221; id <= 226; id++) {
                    VongQuay.addRewardBagOrBox(p, (byte) 4, id, 50);
                }
                p.item.update_Inventory(-1, false);
                Service.send_box_ThongBao_OK(p, "Đã mua x50 mỗi loại Đá Hải Thạch Cấp 1-6 (tự cất vào rương nếu túi đầy)!");
                break;
            }
        }
    }

    public static void openBuggyTicketWholesaleMenu(Player p) throws IOException {
        MenuController.send_dynamic_menu(p, SUBMENU_BUGGY_TICKET_BUY, "Mua Sỉ Vé Quay Buggy (15 Ruby/vé)", new String[] {
                "Mua 10 vé (150 Ruby)",
                "Mua 100 vé (1.500 Ruby)",
                "Mua 999 vé (14.985 Ruby)"
        }, null);
    }

    public static void handleBuggyTicketWholesale(Player p, byte index) throws IOException {
        int[] qty = new int[] {10, 100, 999};
        if (index < 0 || index >= qty.length) return;
        int n = qty[index];
        buyBulkWithRuby(p, (byte) 4, (short) 232, n, n * 15, "Vé Quay Buggy");
    }

    private static void buyBulkWithRuby(Player p, byte cat, short id, int qty, int rubyCost, String label) throws IOException {
        if (p.get_ngoc() < rubyCost) {
            Service.send_box_ThongBao_OK(p, "Không đủ " + Util.number_format(rubyCost) + " Ruby!");
            return;
        }
        p.update_ngoc(-rubyCost);
        p.update_money();
        int res = VongQuay.addRewardBagOrBox(p, cat, id, qty);
        p.item.update_Inventory(-1, false);
        String dest = (res == 1) ? "hành trang" : (res == 2 ? "rương đồ" : "lỗi (túi & rương đều đầy)");
        Service.send_box_ThongBao_OK(p, "Đã mua " + qty + " " + label + " (chuyển vào " + dest + ").");
    }

    private static void buyBulkWithBeri(Player p, byte cat, short id, int qty, long beriCost, String label) throws IOException {
        if (p.get_vang() < beriCost) {
            Service.send_box_ThongBao_OK(p, "Không đủ " + Util.number_format(beriCost) + " Beri!");
            return;
        }
        p.update_vang(-beriCost);
        p.update_money();
        int res = VongQuay.addRewardBagOrBox(p, cat, id, qty);
        p.item.update_Inventory(-1, false);
        String dest = (res == 1) ? "hành trang" : (res == 2 ? "rương đồ" : "lỗi (túi & rương đều đầy)");
        Service.send_box_ThongBao_OK(p, "Đã mua " + qty + " " + label + " (chuyển vào " + dest + ").");
    }

    /** Bulk chest opening x10 / x100 with automatic overflow to chest. */
    public static void handleBulkChestMenu(Player p, byte index) throws IOException {
        switch (index) {
            case 0: openBulkDevilChest(p, (short) 158, 10); break;
            case 1: openBulkDevilChest(p, (short) 158, 100); break;
            case 2: openBulkDevilChest(p, (short) 29, 10); break;
            case 3: openBulkDevilChest(p, (short) 29, 100); break;
            case 4: openBulkRangeChests(p, 112, 121, "Rương Cam", 100); break;
            case 5: openBulkRangeChests(p, 7, 17, "Rương Châu Báu", 100); break;
        }
    }

    private static void openBulkDevilChest(Player p, short chestId, int maxCount) throws IOException {
        int have = p.item.total_item_bag_by_id(4, chestId);
        if (have <= 0) {
            Service.send_box_ThongBao_OK(p, "Bạn không có rương này trong hành trang!");
            return;
        }
        int openCount = Math.min(have, maxCount);
        p.item.remove_item47(4, chestId, openCount);
        Map<String, Integer> summary = new LinkedHashMap<>();
        int toBox = 0;

        for (int i = 0; i < openCount; i++) {
            short rewardId;
            if (chestId == 29) {
                rewardId = (20 > Util.random(120)) ? (short) 87 : (short) 86;
            } else {
                int rdom = Util.random(1000);
                if (rdom < 50) rewardId = 316;
                else if (rdom < 130) rewardId = 32;
                else if (rdom < 210) rewardId = 93;
                else if (rdom < 330) rewardId = 317;
                else if (rdom < 450) rewardId = 92;
                else if (rdom < 580) rewardId = 219;
                else if (rdom < 710) rewardId = 220;
                else rewardId = 33;

                if (2 > Util.random(150)) {
                    rewardId = (short) ((50 > Util.random(120)) ? 240 : (50 > Util.random(120)) ? 161 : 160);
                }
                if (Util.random(35) == 0) {
                    rewardId = CustomContentService.rollRandomNewDevilFruit();
                }
            }
            int dest = VongQuay.addRewardBagOrBox(p, (byte) 4, rewardId, 1);
            if (dest == 2) toBox++;
            String name = CustomContentService.getFruitDisplayName(rewardId);
            summary.put(name, summary.getOrDefault(name, 0) + 1);
            if (CustomContentService.isNewDevilFruit(rewardId)) {
                Manager.gI().chatKTG(0, p.name + " mở nhanh Rương Đại Ác Quỷ trúng " + name + "!", 5);
            }
        }
        p.item.update_Inventory(-1, false);
        StringBuilder sb = new StringBuilder("Đã mở nhanh " + openCount + " rương:\n");
        for (Map.Entry<String, Integer> e : summary.entrySet()) {
            sb.append("- ").append(e.getKey()).append(" x").append(e.getValue()).append("\n");
        }
        if (toBox > 0) sb.append("(Tự cất ").append(toBox).append(" vật phẩm vào rương vì túi đầy)");
        Service.send_box_ThongBao_OK(p, sb.toString());
    }

    private static void openBulkRangeChests(Player p, int minId, int maxId, String label, int maxTotal) throws IOException {
        int opened = 0;
        long totalBeri = 0;
        int totalRuby = 0;
        int matCount = 0;
        for (int id = minId; id <= maxId && opened < maxTotal; id++) {
            int have = p.item.total_item_bag_by_id(4, id);
            if (have <= 0) continue;
            int take = Math.min(have, maxTotal - opened);
            p.item.remove_item47(4, id, take);
            opened += take;
            for (int k = 0; k < take; k++) {
                totalBeri += Util.random(50_000, 200_000);
                if (Util.random(5) == 0) totalRuby += Util.random(2, 8);
                short matId = (short) (Util.random(3) == 0 ? 9 : (Util.random(2) == 0 ? 4 : 1));
                VongQuay.addRewardBagOrBox(p, (byte) 7, matId, Util.random(2, 6));
                matCount++;
            }
        }
        if (opened == 0) {
            Service.send_box_ThongBao_OK(p, "Không tìm thấy " + label + " nào trong hành trang!");
            return;
        }
        p.update_vang(totalBeri);
        if (totalRuby > 0) p.update_ngoc(totalRuby);
        p.update_money();
        p.item.update_Inventory(-1, false);
        Service.send_box_ThongBao_OK(p,
                "Đã mở nhanh " + opened + " " + label + ":\n"
                + "+ " + Util.number_format(totalBeri) + " Beri\n"
                + "+ " + totalRuby + " Ruby\n"
                + "+ " + matCount + " gói nguyên liệu (Bột/Đá Ác Quỷ)");
    }

    // ==================== DEVIL FRUIT WARDROBE MENU ====================

    private static void openWardrobeMenu(Player p) throws IOException {
        List<Short> unlocked = CustomContentService.getUnlockedWardrobeFruits(p);
        if (unlocked.isEmpty()) {
            Service.send_box_ThongBao_OK(p,
                    "Tủ Trái Ác Quỷ của bạn đang trống.\nHãy ăn một Trái Ác Quỷ trước — hệ thống sẽ tự động lưu lại vào tủ để bạn đổi qua lại bất cứ lúc nào mà không mất cấp cường hóa!");
            return;
        }
        String[] labels = new String[unlocked.size()];
        for (int i = 0; i < unlocked.size(); i++) {
            labels[i] = "Đổi sang: " + CustomContentService.getFruitDisplayName(unlocked.get(i));
        }
        MenuController.send_dynamic_menu(p, SUBMENU_WARDROBE,
                "Tủ Lưu Trái Ác Quỷ (" + unlocked.size() + " trái đã mở)", labels, null);
    }

    public static void handleWardrobeSelect(Player p, byte index) throws IOException {
        List<Short> unlocked = CustomContentService.getUnlockedWardrobeFruits(p);
        if (index < 0 || index >= unlocked.size()) return;
        short fid = unlocked.get(index);
        if (CustomContentService.equipFruitFromWardrobe(p, fid)) {
            Service.send_box_ThongBao_OK(p,
                    "Đã đổi sang " + CustomContentService.getFruitDisplayName(fid)
                    + " và giữ nguyên toàn bộ cấp cường hóa kỹ năng!");
        }
    }

    // ==================== LIVE BOSS TRACKER & SUMMONER ====================

    private static void openBossMenu(Player p) throws IOException {
        List<Boss> alive = getAliveBosses();
        List<String> labels = new ArrayList<>();
        labels.add("⚡ Triệu Hồi Toàn Bộ Siêu Trùm Ngay Lập Tức");
        for (Boss b : alive) {
            labels.add("Dịch chuyển tới: " + b.mob.mob_template.name
                    + " (" + b.mob.map.template.name + " - Khu " + (b.mob.map.zone_id + 1) + ")");
        }
        if (alive.isEmpty()) {
            labels.add("(Hiện chưa có Siêu Trùm nào còn sống - bấm dòng 1 để triệu hồi)");
        }
        MenuController.send_dynamic_menu(p, SUBMENU_BOSS, "Săn Boss & Triệu Hồi",
                labels.toArray(new String[0]), null);
    }

    private static List<Boss> getAliveBosses() {
        List<Boss> list = new ArrayList<>();
        if (Boss.ENTRYS == null) return list;
        for (int i = 0; i < Boss.ENTRYS.size(); i++) {
            Boss b = Boss.ENTRYS.get(i);
            if (b != null && b.mob != null && !b.mob.isdie && b.mob.map != null) {
                list.add(b);
            }
        }
        return list;
    }

    public static void handleBossMenu(Player p, byte index) throws IOException {
        if (index == 0) {
            for (int i = 0; i < Boss.BOSS_LIVE.length; i++) {
                boolean stillAlive = false;
                if (Boss.ENTRYS != null) {
                    for (Boss b : Boss.ENTRYS) {
                        if (b.mob != null && !b.mob.isdie && b.mob.mob_template.mob_id == (135 + i)) {
                            stillAlive = true;
                            break;
                        }
                    }
                }
                if (!stillAlive) {
                    Boss.BOSS_LIVE[i] = 0;
                }
            }
            Boss.create_boss();
            BotManager.dispatchBotsToLiveBosses();
            List<Boss> alive = getAliveBosses();
            Service.send_box_ThongBao_OK(p,
                    "Đã triệu hồi Siêu Trùm! Hiện có " + alive.size()
                    + " Siêu Trùm đang sống và các tổ đội Bot cũng đang kéo tới săn cùng!");
            return;
        }
        List<Boss> alive = getAliveBosses();
        int bossIdx = index - 1;
        if (bossIdx < 0 || bossIdx >= alive.size()) return;
        Boss target = alive.get(bossIdx);
        map.Map bossMap = target.mob.map;
        if (bossMap == null) return;
        p.map.leave_map(p, 2);
        p.map = bossMap;
        p.x = target.mob.x;
        p.y = target.mob.y;
        p.xold = p.x;
        p.yold = p.y;
        p.map.goto_map(p);
        Service.update_PK(p, p, true);
        Service.pet(p, p, true);
        Service.send_box_ThongBao_OK(p,
                "Đã dịch chuyển tới " + target.mob.mob_template.name + " tại "
                + bossMap.template.name + " Khu " + (bossMap.zone_id + 1) + "!");
    }

    // ==================== ULTIMATE SKILLS LV 35 / 40 / 45 / 50 ====================

    public static void handleUltimateSkillsMenu(Player p, byte index) throws IOException {
        if (index == 0) {
            if (p.level < 35) {
                Service.send_box_ThongBao_OK(p, "Cần đạt tối thiểu Lv 35 để mở khóa Tuyệt Kỹ mới (Lv 35/40/45/50)!");
                return;
            }
            int added = CustomContentService.unlockUltimateSkills(p);
            if (added > 0) {
                Service.send_box_ThongBao_OK(p,
                        "Đã mở khóa thành công " + added + " Tuyệt Kỹ mới theo hệ phái! Mở bảng Kỹ năng để gán phím tắt và dùng ngay.");
            } else {
                Service.send_box_ThongBao_OK(p,
                        "Bạn đã mở khóa hết các Tuyệt Kỹ phù hợp với cấp độ hiện tại (Lv " + p.level
                        + "). Các mốc mở khóa là Lv 35, 40, 45 và 50.");
            }
            return;
        }
        int[] milestones = new int[] {35, 40, 45, 50};
        int mIdx = index - 1;
        if (mIdx < 0 || mIdx >= milestones.length) return;
        int targetLv = milestones[mIdx];
        if (p.level < targetLv) {
            Service.send_box_ThongBao_OK(p, "Nhân vật cần đạt Lv " + targetLv + " trở lên mới có thể đột phá kỹ năng lên cấp " + targetLv + "!");
            return;
        }
        int upgraded = CustomContentService.upgradeCoreSkillsToLevel(p, targetLv);
        int ultAdded = CustomContentService.unlockUltimateSkills(p);
        Service.send_box_ThongBao_OK(p,
                "Đột phá kỹ năng mốc Lv " + targetLv + " hoàn tất!\n"
                + "- Kỹ năng cơ bản tăng thêm: " + upgraded + " cấp (kèm hiệu ứng chiêu mới)\n"
                + "- Tuyệt kỹ mới mở khóa thêm: " + ultAdded);
    }

    // ==================== BAG CLEANER & AUTO-STORE ====================

    public static void handleBagToolsMenu(Player p, byte index) throws IOException {
        switch (index) {
            case 0:
                cleanTrashGear(p, 1);
                break;
            case 1:
                cleanTrashGear(p, 2);
                break;
            case 2:
                storeMaterialsToChest(p);
                break;
            case 3:
                Service.send_box_ThongBao_OK(p,
                        "Sức chứa hiện tại:\n- Hành trang trống: " + p.item.able_bag() + " / " + p.item.max_bag
                        + " ô\n- Rương đồ: tối đa " + p.item.max_box + " ô");
                break;
        }
    }

    private static void cleanTrashGear(Player p, int maxColorInclusive) throws IOException {
        int sold = 0;
        long beriGain = 0;
        for (int i = 0; i < p.item.bag3.length; i++) {
            Item_wear it = p.item.bag3[i];
            if (it == null || it.template == null) continue;
            if (it.levelup > 0 || it.typelock == 1) continue;
            if (it.template.color <= maxColorInclusive && it.template.typeEquip <= 5) {
                p.item.bag3[i] = null;
                sold++;
                beriGain += 5_000L * (it.template.color + 1);
            }
        }
        if (sold == 0) {
            Service.send_box_ThongBao_OK(p, "Không có trang bị rác nào chưa cường hóa phù hợp để dọn.");
            return;
        }
        p.update_vang(beriGain);
        p.update_money();
        p.item.update_Inventory(-1, false);
        Service.send_box_ThongBao_OK(p,
                "Đã dọn nhanh " + sold + " trang bị rác (+0), thu về " + Util.number_format(beriGain) + " Beri!");
    }

    private static void storeMaterialsToChest(Player p) throws IOException {
        List<ItemBag47> snapshot = new ArrayList<>(p.item.bag47);
        int moved = 0;
        for (ItemBag47 it : snapshot) {
            if (it == null || it.quant <= 0) continue;
            // Keep Buggy tickets (232) and Đá Ác Quỷ (cat 7 id 9) in bag for convenience
            if (it.category == 4 && it.id == 232) continue;
            if (it.category == 7 && it.id == 9) continue;
            if (it.category == 7 || (it.category == 4 && it.id >= 221 && it.id <= 226)) {
                if (p.item.add_item_box47(it.category, it.id, it.quant)) {
                    p.item.remove_item47(it.category, it.id, it.quant);
                    moved++;
                }
            }
        }
        p.item.update_Inventory(-1, false);
        Service.send_box_ThongBao_OK(p,
                "Đã tự động cất " + moved + " chồng nguyên liệu / Đá Hải Thạch vào Rương đồ (giữ lại Vé Buggy & Đá Ác Quỷ trong túi).");
    }
}
