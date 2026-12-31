package activities;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import client.Player;
import core.CustomContentService;
import core.MenuController;
import core.Service;
import core.Util;
import io.Message;
import template.ItemTemplate4;
import template.ItemTemplate7;
import template.Skill_info;

public class UpgradeDevil {
    public static void show_table(Player p, int index) throws IOException {
        switch (index) {
            case 1: {
                Message m = new Message(45);
                m.writer().writeByte(13);
                p.conn.addmsg(m);
                m.cleanup();
                break;
            }
            case 2: {
                Message m = new Message(45);
                m.writer().writeByte(8);
                p.conn.addmsg(m);
                m.cleanup();
                break;
            }
            case 3: { // ghep sach cong thuc dial
                Message m = new Message(45);
                m.writer().writeByte(20);
                //
                m.writer().writeUTF("Ghép vật phẩm");
                m.writer().writeByte(1);
                m.writer().writeShort(451);
                m.writer().writeShort(5);
                m.writer().writeByte(4);
                m.writer().writeShort(402);
                //
                m.writer().writeInt(10_000);
                m.writer().writeShort(0);
                m.writer().writeInt(0);
                m.writer().writeShort(452);
                m.writer().writeShort(1);
                m.writer().writeByte(4);
                m.writer().writeShort(403);
                m.writer().writeByte(20);
                //
                p.conn.addmsg(m);
                m.cleanup();
                break;
            }
            case 4: { // ghep vo oc dial
                Message m = new Message(45);
                m.writer().writeByte(20);
                //
                m.writer().writeUTF("Ghép vật phẩm");
                m.writer().writeByte(1);
                m.writer().writeShort(454);
                m.writer().writeShort(5);
                m.writer().writeByte(4);
                m.writer().writeShort(405);
                //
                m.writer().writeInt(10_000);
                m.writer().writeShort(0);
                m.writer().writeInt(0);
                m.writer().writeShort(453);
                m.writer().writeShort(1);
                m.writer().writeByte(4);
                m.writer().writeShort(404);
                m.writer().writeByte(20);
                //
                p.conn.addmsg(m);
                m.cleanup();
                break;
            }
            case 5: { // che tao dial
                Message m = new Message(45);
                m.writer().writeByte(20);
                //
                m.writer().writeUTF("Ghép vật phẩm");
                m.writer().writeByte(2);
                m.writer().writeShort(452);
                m.writer().writeShort(1);
                m.writer().writeByte(4);
                m.writer().writeShort(403);
                m.writer().writeShort(453);
                m.writer().writeShort(1);
                m.writer().writeByte(4);
                m.writer().writeShort(404);
                //
                m.writer().writeInt(15_000);
                m.writer().writeShort(0);
                m.writer().writeInt(2000);
                m.writer().writeShort(455);
                m.writer().writeShort(1);
                m.writer().writeByte(4);
                m.writer().writeShort(407);
                m.writer().writeByte(p.get_tyle_ghep_dial());
                //
                p.conn.addmsg(m);
                m.cleanup();
                break;
            }
        }
    }

    public static void process(Player p, Message m2) throws IOException {
        byte act = m2.reader().readByte();
        short id = m2.reader().readShort();
        byte cat = m2.reader().readByte();
        short num = m2.reader().readShort();
        if (act == 9 && cat == 104 && (num == 0 || num == 1)) { // bo skill vao (num =0) va sau khi
                                                                // xong bo vao lai (num = 1)
            Skill_info sk_temp = p.get_skill_temp(id);
            if (sk_temp != null) {
                if (sk_temp.lvdevil > 4) {
                    Service.send_box_ThongBao_OK(p,
                            sk_temp.temp.name + " đã được cường hóa tối đa!");
                    return;
                }
                if (p.item.total_item_bag_by_id(7, 9) > 9) {
                    Message m = new Message(45);
                    m.writer().writeByte(9);
                    m.writer().writeByte(0);
                    m.writer().writeShort(id);
                    m.writer().writeByte(104);
                    m.writer().writeShort(1);
                    p.conn.addmsg(m);
                    m.cleanup();
                    //
                    m = new Message(45);
                    m.writer().writeByte(9);
                    m.writer().writeByte(1);
                    m.writer().writeShort(9);
                    m.writer().writeByte(7);
                    m.writer().writeShort(10);
                    p.conn.addmsg(m);
                    m.cleanup();
                } else {
                    Service.send_box_ThongBao_OK(p,
                            "Bạn không có đủ " + ItemTemplate7.get_it_by_id(9).name);
                }
            }
        } else if (act == 12 && cat == 104 && num == 0) { // bat dau cuong hoa skill
            Skill_info sk_temp = p.get_skill_temp(id);
            if (sk_temp != null) {
                if (sk_temp.lvdevil > 4) {
                    Service.send_box_ThongBao_OK(p,
                            sk_temp.temp.name + " đã được cường hóa tối đa!");
                    return;
                }
                int percent = (sk_temp.lvdevil == 0) ? 10 //
                        : ((sk_temp.lvdevil == 1) ? 8 //
                                : ((sk_temp.lvdevil == 2) ? 6 //
                                        : ((sk_temp.lvdevil == 3) ? 5 : 4)));
                p.data_yesno = new int[] {id};
                Service.send_box_yesno(p, 33, "Thông báo",
                        ("Bạn có thật sự muốn cường hóa " + sk_temp.temp.name
                                + " không? Thành công sẽ tăng thêm " + percent
                                + "% vào cấp ác quỷ"),
                        new String[] {"50.000", "5", "Đóng"}, new byte[] {6, 7, 1});
            }
        } else if (act == 14 && id == 29 && cat == 4 && num == 1) { // bo ruong ac quy vao
            if (p.item.total_item_bag_by_id(7, 9) < 10) {
                Service.send_box_ThongBao_OK(p,
                        "Bạn không có đủ " + ItemTemplate7.get_it_by_id(9).name);
                return;
            }
            if (p.item.total_item_bag_by_id(4, 29) < 1) {
                Service.send_box_ThongBao_OK(p,
                        "Bạn không có đủ " + ItemTemplate4.get_it_by_id(29).name);
                return;
            }
            Message m = new Message(45);
            m.writer().writeByte(14);
            m.writer().writeByte(0);
            m.writer().writeShort(29);
            m.writer().writeByte(4);
            m.writer().writeShort(1);
            p.conn.addmsg(m);
            m.cleanup();
            //
            m = new Message(45);
            m.writer().writeByte(14);
            m.writer().writeByte(1);
            m.writer().writeShort(9);
            m.writer().writeByte(7);
            m.writer().writeShort(10);
            p.conn.addmsg(m);
            m.cleanup();
            // percent
            m = new Message(45);
            m.writer().writeByte(19);
            m.writer().writeByte(5);
            p.conn.addmsg(m);
            m.cleanup();
        } else if (act == 17 && id == 29 && cat == 4 && num == 1) { // bat dau upgrade euong ac quy
            if (p.item.total_item_bag_by_id(7, 9) < 10) {
                Service.send_box_ThongBao_OK(p,
                        "Bạn không có đủ " + ItemTemplate7.get_it_by_id(9).name);
                return;
            }
            if (p.item.total_item_bag_by_id(4, 29) < 1) {
                Service.send_box_ThongBao_OK(p,
                        "Bạn không có đủ " + ItemTemplate4.get_it_by_id(29).name);
                return;
            }
            Service.send_box_yesno(p, 34, "Thông báo",
                    ("Bạn có thật sự muốn nâng cấp rương ác quỷ"
                            + "? thất bại sẽ không mất rương ác quỷ"),
                    new String[] {"50.000", "5", "Đóng"}, new byte[] {6, 7, 1});
        } else if (act == 20 && id == 452 && cat == 4 && num == 0) { // ghep sach cong thuc dial
            if (p.item.able_bag() > 0) {
                if (p.item.total_item_bag_by_id(4, 451) < 5) {
                    Service.send_box_ThongBao_OK(p, "Không đủ 5 trang giấy");
                    return;
                }
                if (p.get_vang() < 10_000) {
                    Service.send_box_ThongBao_OK(p, "Không đủ 10.000 beri");
                    return;
                }
                boolean suc = 20 > Util.random(120);
                Message m = new Message(45);
                m.writer().writeByte(21);
                m.writer().writeByte(suc ? 1 : 0);
                m.writer().writeUTF(suc ? ("Chúc mừng bạn ghép thành công sách công thức")
                        : ("Rất tiếc bạn đã ghép thất bại"));
                p.conn.addmsg(m);
                m.cleanup();
                //
                p.update_vang(-10_000);
                p.update_money();
                p.item.remove_item47(4, 451, 5);
                if (suc) {
                    p.item.add_item_bag47(4, 452, 1);
                }
                p.item.update_Inventory(-1, false);
            } else {
                Service.send_box_ThongBao_OK(p, "Chừa ít nhất một ô trống để ghép vật phẩm này");
            }
        } else if (act == 20 && id == 453 && cat == 4 && num == 0) { // ghep sach cong thuc dial
            if (p.item.able_bag() > 0) {
                if (p.item.total_item_bag_by_id(4, 454) < 5) {
                    Service.send_box_ThongBao_OK(p, "Không đủ 5 mảnh vỏ ốc");
                    return;
                }
                if (p.get_vang() < 10_000) {
                    Service.send_box_ThongBao_OK(p, "Không đủ 10.000 beri");
                    return;
                }
                boolean suc = 20 > Util.random(120);
                Message m = new Message(45);
                m.writer().writeByte(21);
                m.writer().writeByte(suc ? 1 : 0);
                m.writer().writeUTF(suc ? ("Chúc mừng bạn ghép thành công vỏ ốc")
                        : ("Rất tiếc bạn đã ghép thất bại"));
                p.conn.addmsg(m);
                m.cleanup();
                //
                p.update_vang(-10_000);
                p.update_money();
                p.item.remove_item47(4, 454, 5);
                if (suc) {
                    p.item.add_item_bag47(4, 453, 1);
                }
                p.item.update_Inventory(-1, false);
            } else {
                Service.send_box_ThongBao_OK(p, "Chừa ít nhất một ô trống để ghép vật phẩm này");
            }
        } else if (act == 20 && id == 455 && cat == 4 && num == 0) { // ghep dial
            if (p.item.able_bag() > 0) {
                if (p.item.total_item_bag_by_id(4, 452) < 1) {
                    Service.send_box_ThongBao_OK(p, "Không đủ 1 sách công thức");
                    return;
                }
                if (p.item.total_item_bag_by_id(4, 453) < 1) {
                    Service.send_box_ThongBao_OK(p, "Không đủ 1 vỏ ốc");
                    return;
                }
                if (p.get_vang() < 15_000) {
                    Service.send_box_ThongBao_OK(p, "Không đủ 15.000 beri");
                    return;
                }
                if (p.get_vnd() < 2_000) {
                    Service.send_box_ThongBao_OK(p, "Không đủ 2.000 extol");
                    return;
                }
                boolean suc = 15 > Util.random(150);
                Message m = new Message(45);
                m.writer().writeByte(21);
                m.writer().writeByte(suc ? 1 : 0);
                m.writer().writeUTF(suc ? ("Chúc mừng bạn ghép thành công rương dial")
                        : ("Rất tiếc bạn đã ghép thất bại"));
                p.conn.addmsg(m);
                m.cleanup();
                //
                p.update_vang(-15_000);
                p.update_vnd(-2_000);
                p.update_money();
                p.item.remove_item47(4, 452, 1);
                p.item.remove_item47(4, 453, 1);
                if (suc) {
                    p.item.add_item_bag47(4, 455, 1);
                }
                p.item.update_Inventory(-1, false);
                p.update_skill_exp(5000, 20);
            } else {
                Service.send_box_ThongBao_OK(p, "Chừa ít nhất một ô trống để ghép vật phẩm này");
            }
        }
    }

    public static final short SUBMENU_BATCH10_SKILL = 9310;
    public static final short SUBMENU_BATCH50_SKILL = 9314;

    /** Opens a menu at Làng Syrup (Johny) to pick a skill for 10x consecutive upgrades. */
    public static void openBatch10Menu(Player p) throws IOException {
        openBatchMenu(p, SUBMENU_BATCH10_SKILL, 10);
    }

    /** Opens a menu at Làng Syrup (Johny) to pick a skill for 50x consecutive upgrades. */
    public static void openBatch50Menu(Player p) throws IOException {
        openBatchMenu(p, SUBMENU_BATCH50_SKILL, 50);
    }

    private static void openBatchMenu(Player p, short submenuId, int times) throws IOException {
        List<Skill_info> candidates = getUpgradeableSkills(p);
        if (candidates.isEmpty()) {
            Service.send_box_ThongBao_OK(p, "Tất cả kỹ năng của bạn đã đạt cường hóa tối đa (cấp 5) hoặc chưa có kỹ năng phù hợp!");
            return;
        }
        String[] labels = new String[candidates.size()];
        for (int i = 0; i < candidates.size(); i++) {
            Skill_info sk = candidates.get(i);
            labels[i] = sk.temp.name + " [Lv" + sk.lvdevil + " - " + sk.devilpercent + "%] (Đập x" + times + ")";
        }
        MenuController.send_dynamic_menu(p, submenuId,
                "Đập Skill x" + times + " Làng Syrup (10 Đá + 50k Beri/lần)", labels, null);
    }

    private static List<Skill_info> getUpgradeableSkills(Player p) {
        List<Skill_info> list = new ArrayList<>();
        for (Skill_info sk : p.skill_point) {
            if (sk.temp == null || sk.temp.Lv_RQ <= 0) continue;
            if (sk.temp.typeSkill == 1 && sk.lvdevil < 5) {
                list.add(sk);
            }
        }
        return list;
    }

    public static void handleBatch10Select(Player p, int menuIndex) throws IOException {
        runBatchUpgrade(p, menuIndex, 10);
    }

    public static void handleBatch50Select(Player p, int menuIndex) throws IOException {
        runBatchUpgrade(p, menuIndex, 50);
    }

    /**
     * Runs up to maxAttempts consecutive skill upgrades using exact original costs (10 Đá Ác Quỷ + 50,000 Beri)
     * and exact original success rate (50/120), stopping immediately on max level 5 or missing resources.
     */
    private static void runBatchUpgrade(Player p, int menuIndex, int maxAttempts) throws IOException {
        List<Skill_info> candidates = getUpgradeableSkills(p);
        if (menuIndex < 0 || menuIndex >= candidates.size()) {
            return;
        }
        Skill_info sk = candidates.get(menuIndex);
        int startLv = sk.lvdevil;
        int startPct = sk.devilpercent;
        int attempts = 0;
        int successes = 0;
        int stonesUsed = 0;
        long beriUsed = 0;
        String stopReason = "Hoàn tất " + maxAttempts + " lần đập liên tục.";

        for (int i = 0; i < maxAttempts; i++) {
            if (sk.lvdevil >= 5) {
                stopReason = "Dừng sớm vì kỹ năng đã đạt cấp tối đa (Cấp 5)!";
                break;
            }
            if (p.item.total_item_bag_by_id(7, 9) < 10) {
                stopReason = "Dừng sớm vì hết Đá Ác Quỷ (cần 10 viên/lần).";
                break;
            }
            if (p.get_vang() < 50_000) {
                stopReason = "Dừng sớm vì không đủ 50.000 Beri/lần.";
                break;
            }
            int percentGain = (sk.lvdevil == 0) ? 10
                    : ((sk.lvdevil == 1) ? 8
                    : ((sk.lvdevil == 2) ? 6
                    : ((sk.lvdevil == 3) ? 5 : 4)));
            p.update_vang(-50_000);
            p.item.remove_item47(7, 9, 10);
            attempts++;
            stonesUsed += 10;
            beriUsed += 50_000;

            boolean suc = 50 > Util.random(120);
            if (suc) {
                successes++;
                sk.devilpercent += percentGain;
                if (sk.devilpercent >= 100) {
                    sk.devilpercent = 0;
                    sk.lvdevil++;
                    if (sk.lvdevil >= 5) {
                        sk.lvdevil = 5;
                        sk.devilpercent = 0;
                    }
                }
            }
        }

        if (attempts == 0) {
            Service.send_box_ThongBao_OK(p,
                    "Không thể đập kỹ năng! Cần ít nhất 10 Đá Ác Quỷ và 50.000 Beri mỗi lần.");
            return;
        }
        CustomContentService.snapshotCurrentDevilFruit(p);
        p.update_money();
        p.item.update_Inventory(-1, false);
        p.send_skill();
        p.update_info_to_all();

        Service.send_box_ThongBao_OK(p,
                "Kết quả đập nhanh " + sk.temp.name + " (x" + maxAttempts + "):\n"
                + "- Số lần đã đập: " + attempts + " (Thành công: " + successes + " | Thất bại: " + (attempts - successes) + ")\n"
                + "- Tiêu hao: " + stonesUsed + " Đá Ác Quỷ, " + Util.number_format(beriUsed) + " Beri\n"
                + "- Trạng thái: Lv" + startLv + " (" + startPct + "%) -> Lv" + sk.lvdevil + " (" + sk.devilpercent + "%)\n"
                + "- " + stopReason);
    }
}
