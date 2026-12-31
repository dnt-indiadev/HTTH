package core;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import client.Player;
import io.Message;
import io.Session;
import map.Boss;
import map.Map;
import map.Mob;
import template.ItemFashion;
import template.ItemFashionP2;
import template.ItemTemplate3;
import template.Item_wear;
import template.Skill_Template;
import template.Skill_info;

/**
 * Spawns lively AI Bots with random Vietnamese pirate names across towns, farming maps,
 * and live Boss activities. Bots walk, cast skills on mobs/bosses, wear gear/fashion,
 * and send occasional map/world chat without ever writing to the MySQL players table.
 */
public final class BotManager {
    private static final int BOT_COUNT = 26;
    private static final int BOT_INDEX_BASE = 20000;

    private static final String[] BOT_PREFIXES = new String[] {
            "Luffy", "Zoro", "Sanji", "Nami", "Usopp", "Ace", "Sabo", "Law", "Kid",
            "Shanks", "Kaido", "Marco", "Kizaru", "Aokiji", "Akainu", "Mihawk", "Boa",
            "Robin", "Franky", "Brook", "Jinbe", "Enel", "Doflamingo", "Katakuri", "Yamato",
            "Roger", "Garp", "Koby", "Smoker", "Tashigi", "Crocodile", "Buggy", "Oden", "Rayleigh"
    };

    private static final String[] BOT_SUFFIXES = new String[] {
            "VN", "99", "Pro", "Vip", "2k4", "MuRom", "Haki", "Gear5", "79", "68",
            "KiemThanh", "HaiTac", "TuHoang", "SieuCap", "88", "2026", "Meow", "Dz"
    };

    private static final String[] TOWN_CHATS = new String[] {
            "Ai đi săn Siêu Trùm cùng không?",
            "Quay Buggy x999 hồi hộp quá anh em ơi!",
            "Có ai trúng Trái Thần Mặt Trời Nika chưa?",
            "Qua Làng Syrup đập skill x10 lên cấp 5 cực nhanh!",
            "Siêu Thị Toàn Năng bán đủ đồ Cam để đập lên +20 kìa!",
            "Tủ Trái Ác Quỷ đổi trái không mất cấp tiện thật!",
            "Đi farm quái up kỹ năng lên Lv50 nào!",
            "Ai mở Rương Đại Ác Quỷ x100 khoe đồ đi!"
    };

    private static final String[] COMBAT_CHATS = new String[] {
            "Ăn chiêu này đi!",
            "Haki Bá Vương bộc phát!",
            "Quái đông quá, gom lại đánh cho đã!",
            "Boss trâu thật, dồn sát thương nào!",
            "Skill Lv50 đánh đã tay quá!"
    };

    private static final int[] HOME_MAPS = new int[] {
            0, 1, 1, 2, 2, 3, 9, 9, 10, 17, 18, 25, 25, 26, 33, 41, 49
    };

    private static final List<BotEntry> BOTS = new CopyOnWriteArrayList<>();
    private static volatile boolean running = false;
    private static Thread aiThread;

    private static final class BotSession extends Session {
        BotSession() {
            super(null);
            this.connected = true;
            this.version = "1.2.7";
            this.zoomlv = 2;
        }

        @Override
        public void addmsg(Message m) {
            // No-op: bots do not have a real TCP socket
        }
    }

    private static final class BotEntry {
        final Player player;
        final int homeMapId;
        long nextActionAt;
        long nextChatAt;
        boolean onBossDuty;

        BotEntry(Player player, int homeMapId) {
            this.player = player;
            this.homeMapId = homeMapId;
            this.nextActionAt = System.currentTimeMillis() + Util.random(500, 3000);
            this.nextChatAt = System.currentTimeMillis() + Util.random(12_000, 45_000);
        }
    }

    private BotManager() {}

    public static synchronized void start() {
        if (running) return;
        running = true;
        spawnInitialBots();
        aiThread = new Thread(BotManager::loop, "HTTH-BotManager");
        aiThread.setDaemon(true);
        aiThread.start();
        System.out.println("BotManager started with " + BOTS.size() + " AI players.");
    }

    public static synchronized void stop() {
        running = false;
        if (aiThread != null) {
            aiThread.interrupt();
        }
        for (BotEntry entry : BOTS) {
            try {
                if (entry.player.map != null) {
                    entry.player.map.leave_map(entry.player, 2);
                }
            } catch (Exception ignored) {
            }
        }
        BOTS.clear();
    }

    private static void spawnInitialBots() {
        List<String> usedNames = new ArrayList<>();
        for (int i = 0; i < BOT_COUNT; i++) {
            int mapId = HOME_MAPS[i % HOME_MAPS.length];
            Map[] zones = Map.get_map_by_id(mapId);
            if (zones == null || zones.length == 0) continue;
            Map targetZone = zones[0];
            String botName = generateUniqueName(usedNames);
            usedNames.add(botName);

            Player bot = createBotPlayer(BOT_INDEX_BASE + i, botName, targetZone);
            if (bot == null) continue;
            targetZone.enter_map(bot);
            BOTS.add(new BotEntry(bot, mapId));
        }
        dispatchBotsToLiveBosses();
    }

    private static String generateUniqueName(List<String> used) {
        for (int tries = 0; tries < 50; tries++) {
            String candidate = BOT_PREFIXES[Util.random(BOT_PREFIXES.length)]
                    + BOT_SUFFIXES[Util.random(BOT_SUFFIXES.length)];
            if (candidate.length() > 14) {
                candidate = candidate.substring(0, 14);
            }
            if (!used.contains(candidate)) {
                return candidate;
            }
        }
        return "HaiTac" + Util.random(1000, 9999);
    }

    private static Player createBotPlayer(int indexMap, String name, Map startMap) {
        try {
            BotSession session = new BotSession();
            Player bot = new Player(session, name);
            session.p = bot;
            byte clazz = (byte) Util.random(1, 6);
            short level = (short) Util.random(25, 85);
            bot.initBotFields(indexMap, clazz, level);
            bot.map = startMap;
            int maxW = Math.max(300, startMap.template.maxW - 80);
            int maxH = Math.max(200, startMap.template.maxH - 60);
            bot.x = (short) Util.random(80, Math.min(maxW, 650));
            bot.y = (short) Util.random(140, Math.min(maxH, 280));
            bot.xold = bot.x;
            bot.yold = bot.y;

            // Equip level-appropriate class gear (+12..+18)
            for (int typeEquip = 0; typeEquip < 6; typeEquip++) {
                ItemTemplate3 best = null;
                for (int i = 0; i < ItemTemplate3.ENTRYS.size(); i++) {
                    ItemTemplate3 t = ItemTemplate3.ENTRYS.get(i);
                    if (t.typeEquip == typeEquip && (t.clazz == 0 || t.clazz == clazz) && t.level <= level) {
                        if (best == null || t.level > best.level) {
                            best = t;
                        }
                    }
                }
                if (best != null) {
                    Item_wear iw = new Item_wear();
                    iw.setup_template_by_id(best.id);
                    if (iw.template != null) {
                        iw.levelup = (byte) Util.random(10, 19);
                        bot.item.it_body[typeEquip] = iw;
                    }
                }
            }

            // Optional fashion for visual variety
            if (ItemFashion.ENTRYS != null && !ItemFashion.ENTRYS.isEmpty() && Util.random(2) == 0) {
                ItemFashion f = ItemFashion.ENTRYS.get(Util.random(ItemFashion.ENTRYS.size()));
                ItemFashionP2 fp = new ItemFashionP2();
                fp.id = f.ID;
                fp.level = 3;
                fp.is_use = true;
                bot.fashion.add(fp);
            }

            // Assign base class skills + Lv35/40 ultimate skill if high enough level
            int[] baseSkillIndices = new int[] {
                    (clazz - 1) * 60, (clazz - 1) * 60 + 20, (clazz - 1) * 60 + 40
            };
            for (int idx : baseSkillIndices) {
                Skill_Template st = Skill_Template.get_temp(idx, 0);
                if (st != null) {
                    Skill_info sk = new Skill_info();
                    sk.temp = st;
                    sk.exp = 0;
                    bot.skill_point.add(sk);
                }
            }
            if (level >= 35) {
                int[] ults = CustomContentService.getUltimateSkillIndicesForClass(clazz);
                Skill_Template ult = Skill_Template.get_temp(ults[0], 0);
                if (ult != null) {
                    Skill_info sk = new Skill_info();
                    sk.temp = ult;
                    sk.exp = 0;
                    bot.skill_point.add(sk);
                }
            }

            bot.hp = bot.body.get_hp_max(true);
            bot.mp = bot.body.get_mp_max(true);
            return bot;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /** Sends a squad of bots to join live World Bosses so Boss maps feel lively. */
    public static void dispatchBotsToLiveBosses() {
        if (Boss.ENTRYS == null || BOTS.isEmpty()) return;
        List<Boss> aliveBosses = new ArrayList<>();
        for (Boss b : Boss.ENTRYS) {
            if (b != null && b.mob != null && !b.mob.isdie && b.mob.map != null) {
                aliveBosses.add(b);
            }
        }
        if (aliveBosses.isEmpty()) return;
        int dispatched = 0;
        for (BotEntry entry : BOTS) {
            if (dispatched >= 6) break;
            if (entry.player.level < 40) continue;
            Boss targetBoss = aliveBosses.get(dispatched % aliveBosses.size());
            moveBotToMap(entry, targetBoss.mob.map, targetBoss.mob.x, targetBoss.mob.y);
            entry.onBossDuty = true;
            dispatched++;
        }
    }

    private static void moveBotToMap(BotEntry entry, Map dest, short x, short y) {
        try {
            Player bot = entry.player;
            if (bot.map != null) {
                bot.map.leave_map(bot, 2);
            }
            bot.map = dest;
            bot.x = (short) Math.max(40, x + Util.random(-60, 60));
            bot.y = (short) Math.max(100, y + Util.random(-25, 25));
            bot.xold = bot.x;
            bot.yold = bot.y;
            bot.isdie = false;
            bot.hp = bot.body.get_hp_max(true);
            bot.mp = bot.body.get_mp_max(true);
            dest.enter_map(bot);
        } catch (Exception ignored) {
        }
    }

    private static void loop() {
        long nextBossCheck = System.currentTimeMillis() + 20_000L;
        while (running) {
            try {
                Thread.sleep(1200L);
                long now = System.currentTimeMillis();
                if (now >= nextBossCheck) {
                    nextBossCheck = now + 45_000L;
                    dispatchBotsToLiveBosses();
                }
                for (BotEntry entry : BOTS) {
                    if (now < entry.nextActionAt) continue;
                    tickBot(entry, now);
                }
            } catch (InterruptedException e) {
                break;
            } catch (Exception ignored) {
            }
        }
    }

    private static void tickBot(BotEntry entry, long now) throws IOException {
        Player bot = entry.player;
        Map map = bot.map;
        if (map == null) return;

        // Auto-revive and refill HP/MP
        if (bot.isdie || bot.hp <= bot.body.get_hp_max(true) / 4) {
            bot.isdie = false;
            bot.hp = bot.body.get_hp_max(true);
            bot.mp = bot.body.get_mp_max(true);
        }

        // Only broadcast movement/attacks when at least 1 real player is in the same map (saves CPU)
        boolean hasRealPlayer = false;
        for (int i = 0; i < map.players.size(); i++) {
            Player other = map.players.get(i);
            if (other != null && !other.isBot) {
                hasRealPlayer = true;
                break;
            }
        }
        if (!hasRealPlayer) {
            entry.nextActionAt = now + Util.random(4000, 7000);
            return;
        }

        // Find an alive mob or boss in the current map
        Mob target = findNearestAliveMob(map, bot);
        if (target != null) {
            int dist = Math.abs(target.x - bot.x) + Math.abs(target.y - bot.y);
            if (dist > 130) {
                short nx = (short) Math.max(40, target.x + Util.random(-55, 55));
                short ny = (short) Math.max(110, target.y + Util.random(-20, 20));
                moveBotLocally(bot, nx, ny);
                entry.nextActionAt = now + Util.random(1200, 2200);
            } else {
                castBotSkillOnMob(bot, target);
                entry.nextActionAt = now + Util.random(1800, 3200);
                if (now >= entry.nextChatAt && Util.random(5) == 0) {
                    sendBotChat(bot, COMBAT_CHATS[Util.random(COMBAT_CHATS.length)]);
                    entry.nextChatAt = now + Util.random(25_000, 60_000);
                }
            }
        } else {
            // Return home if boss died
            if (entry.onBossDuty) {
                Map[] home = Map.get_map_by_id(entry.homeMapId);
                if (home != null && home.length > 0) {
                    moveBotToMap(entry, home[0], (short) 260, (short) 190);
                }
                entry.onBossDuty = false;
                entry.nextActionAt = now + 4000L;
                return;
            }
            // Stroll naturally in town
            int maxW = Math.max(300, Math.min(map.template.maxW - 60, 720));
            int maxH = Math.max(200, Math.min(map.template.maxH - 40, 300));
            short nx = (short) Math.max(60, Math.min(maxW, bot.x + Util.random(-95, 95)));
            short ny = (short) Math.max(130, Math.min(maxH, bot.y + Util.random(-35, 35)));
            moveBotLocally(bot, nx, ny);
            entry.nextActionAt = now + Util.random(2500, 5500);
            if (now >= entry.nextChatAt) {
                sendBotChat(bot, TOWN_CHATS[Util.random(TOWN_CHATS.length)]);
                entry.nextChatAt = now + Util.random(30_000, 75_000);
            }
        }
    }

    private static Mob findNearestAliveMob(Map map, Player bot) {
        Mob best = null;
        int bestDist = Integer.MAX_VALUE;
        if (Boss.ENTRYS != null) {
            for (Boss b : Boss.ENTRYS) {
                if (b != null && b.mob != null && !b.mob.isdie && b.mob.map == map) {
                    return b.mob;
                }
            }
        }
        if (map.list_mob != null) {
            for (int mobId : map.list_mob) {
                Mob m = Mob.ENTRYS.get(Integer.valueOf(mobId));
                if (m != null && !m.isdie && m.hp > 0) {
                    int d = Math.abs(m.x - bot.x) + Math.abs(m.y - bot.y);
                    if (d < bestDist) {
                        bestDist = d;
                        best = m;
                    }
                }
            }
        }
        return best;
    }

    private static void moveBotLocally(Player bot, short nx, short ny) throws IOException {
        bot.x = nx;
        bot.y = ny;
        Message mmove = new Message(1);
        mmove.writer().writeByte(0);
        mmove.writer().writeShort(bot.index_map);
        mmove.writer().writeShort(bot.x);
        mmove.writer().writeShort(bot.y);
        bot.map.send_msg_all_p(mmove, bot, false);
        mmove.cleanup();
    }

    private static void castBotSkillOnMob(Player bot, Mob target) throws IOException {
        if (bot.skill_point == null || bot.skill_point.isEmpty()) return;
        List<Skill_info> active = new ArrayList<>();
        for (Skill_info sk : bot.skill_point) {
            if (sk.temp != null && sk.temp.typeSkill == 1) {
                active.add(sk);
            }
        }
        if (active.isEmpty()) return;
        Skill_info chosen = active.get(Util.random(active.size()));
        Message out = new Message(2);
        out.writer().writeShort(chosen.temp.ID);
        out.writer().writeByte(1); // target is mob
        out.writer().writeByte(1); // 1 target
        out.writer().writeShort(target.index);
        byte[] payload = out.getData();
        out.cleanup();

        Message in = new Message((byte) 2, payload);
        bot.map.use_skill(bot, in);
        in.cleanup();
    }

    private static void sendBotChat(Player bot, String text) throws IOException {
        Message m = new Message(17);
        m.writer().writeShort(bot.index_map);
        m.writer().writeByte(0);
        m.writer().writeUTF(text);
        bot.map.send_msg_all_p(m, bot, false);
        m.cleanup();
    }
}
