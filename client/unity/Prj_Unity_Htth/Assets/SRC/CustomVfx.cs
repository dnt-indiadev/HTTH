using System;
using UnityEngine;

/// <summary>
/// Brand-new procedural multi-layer VFX renderer for:
/// - 7 new Devil Fruits (IDs 600..614)
/// - 20 Ultimate Class Skills Lv 35 / 40 / 45 / 50 (IDs 620..639)
/// - Core Class Skill Milestone Upgrades Lv 35 / 40 / 45 / 50 (IDs 640..659)
/// - Cosmic Equipment Character Auras +16..+20 (fullSetTier 6..10)
/// Pure mGraphics geometry so zero legacy sprite sheets are reused.
/// </summary>
public static class CustomVfx
{
    public static void InitCustomSkill(Effect_Skill e)
    {
        if (e == null)
        {
            return;
        }
        e.f = 0;
        e.numNextFrame = 1;
        switch (e.typeEffect)
        {
            case 604: // Law ROOM
            case 608: // Nika Bajrang Gun
            case 612: // Doflamingo Birdcage
            case 614: // Magellan Venom Demon
            case 623: // Võ Sĩ Lv50
            case 627: // Kiếm Khách Lv50
            case 631: // Đầu Bếp Lv50
            case 635: // Hoa Tiêu Lv50
            case 639: // Xạ Thủ Lv50
                e.fRemove = 32;
                break;
            case 603: // Marco Wings buff
            case 610: // Nika Drumbeat buff
                e.fRemove = 28;
                break;
            default:
                e.fRemove = 24;
                break;
        }
        if (e.objFireMain != null)
        {
            e.x = e.objFireMain.x;
            e.y = e.objFireMain.y - e.objFireMain.hOne / 2;
        }
        if (e.objBeFireMain != null)
        {
            e.toX = e.objBeFireMain.x;
            e.toY = e.objBeFireMain.y - e.objBeFireMain.hOne / 2;
        }
    }

    public static void UpdateCustomSkill(Effect_Skill e)
    {
        if (e == null)
        {
            return;
        }
        int impactFrame = (e.fRemove >= 30) ? 9 : 6;
        if (e.f == impactFrame && e.vecObjsBeFire != null && e.vecObjsBeFire.size() > 0)
        {
            e.TriggerCustomDamage();
        }
        if (e.f >= e.fRemove || e.f > 40)
        {
            e.removeEff();
        }
    }

    public static void PaintCustomSkill(Effect_Skill e, mGraphics g)
    {
        if (e == null || g == null)
        {
            return;
        }
        int f = e.f;
        int maxF = (e.fRemove > 0) ? e.fRemove : 24;
        float progress = Mathf.Clamp01((float)f / (float)maxF);
        float fade = Mathf.Clamp01(1.0f - Mathf.Max(0f, (progress - 0.65f) / 0.35f));

        int cx = (e.objFireMain != null) ? e.objFireMain.x : e.x;
        int cy = (e.objFireMain != null) ? (e.objFireMain.y - e.objFireMain.hOne / 2) : e.y;
        int tx = (e.objBeFireMain != null) ? e.objBeFireMain.x : e.toX;
        int ty = (e.objBeFireMain != null) ? (e.objBeFireMain.y - e.objBeFireMain.hOne / 2) : e.toY;

        int id = e.typeEffect;
        switch (id)
        {
            // === 7 NEW DEVIL FRUITS (600..614) ===
            case 600: // Pika: Quang Tốc Chi Quang (triple laser beam + prism burst)
                PaintLaserBeam(g, cx, cy, tx, ty, 0xFFE600, 0xFFFBEB, 10, fade, f);
                PaintStarBurst(g, tx, ty, 18 + (int)(progress * 26), 8, 0xFFD700, 0xFFFFFF, fade, f * 0.2f);
                PaintTargets(e, g, (gx, gy) => PaintStarBurst(g, gx, gy, 16 + (int)(progress * 20), 6, 0xFFE600, 0xFFFFFF, fade, f * 0.3f));
                break;

            case 601: // Pika: Bát Xích Quỳnh Câu Ngọc (rain of 12 glowing light orbs)
                PaintLightBarrage(g, tx, ty, 0xFFD700, 0xFFFFFF, 10, progress, fade, f);
                PaintTargets(e, g, (gx, gy) => PaintLightBarrage(g, gx, gy, 0xFFE600, 0xFFFDE7, 6, progress, fade, f));
                break;

            case 602: // Marco: Hỏa Phượng Tái Sinh (cyan-azure phoenix wings + blue embers)
                PaintPhoenixWings(g, cx, cy, 38 + (int)(progress * 18), 0x00E5FF, 0x1E88E5, 0xE0F7FA, fade, f);
                PaintTargets(e, g, (gx, gy) => PaintRisingFlames(g, gx, gy, 0x00E5FF, 0x4FC3F7, 8, progress, fade, f));
                break;

            case 603: // Marco: Đôi Cánh Bất Tử (healing aura wings)
                PaintPhoenixWings(g, cx, cy, 46 + (int)(Mathf.Sin(f * 0.4f) * 8), 0x00F5D4, 0x00BBF9, 0xFFFFFF, fade, f);
                PaintEllipseRing(g, cx, cy + 20, 32 + (int)(progress * 14), 10, 0x00F5D4, fade * 0.9f, 16);
                break;

            case 604: // Law: ROOM Phẫu Thuật (expanding translucent cyan dome + meridian grid)
                PaintLawRoom(g, tx, ty, 28 + (int)(progress * 70), 0x00E5FF, 0xE0F7FA, fade, f);
                PaintTargets(e, g, (gx, gy) => PaintCrossSlash(g, gx, gy, 24, 0x00FFFF, 0xFFFFFF, fade, f * 0.15f));
                break;

            case 605: // Law: Gamma Knife (emerald-cyan double helix X-slash)
                PaintCrossSlash(g, tx, ty, 36 + (int)(progress * 16), 0x00FF9C, 0xE0FFF4, fade, 0.78f);
                PaintCrossSlash(g, tx, ty, 26 + (int)(progress * 12), 0x00E5FF, 0xFFFFFF, fade, -0.78f);
                PaintTargets(e, g, (gx, gy) => PaintStarBurst(g, gx, gy, 18, 6, 0x00FF9C, 0xFFFFFF, fade, f * 0.25f));
                break;

            case 606: // Kaido: Bolo Breath (roaring crimson-gold dragon fire beam)
                PaintLaserBeam(g, cx, cy, tx, ty, 0xFF3D00, 0xFFD54F, 18, fade, f);
                PaintRingWave(g, cx, cy, 12 + (int)(progress * 26), 0xFF6D00, fade, 14);
                PaintTargets(e, g, (gx, gy) => PaintRisingFlames(g, gx, gy, 0xFF3D00, 0xFFD54F, 10, progress, fade, f));
                break;

            case 607: // Kaido: Lôi Minh Bát Quái (violet-black Haki thunderbolt + shockwaves)
                PaintLightningBolt(g, tx, ty - 130, tx, ty + 6, 0x9C27B0, 0xF3E5F5, fade, f);
                PaintLightningBolt(g, tx - 14, ty - 120, tx, ty, 0x1A0033, 0xEA80FC, fade * 0.9f, f + 3);
                PaintEllipseRing(g, tx, ty + 14, 18 + (int)(progress * 60), 10 + (int)(progress * 14), 0xD500F9, fade, 18);
                PaintTargets(e, g, (gx, gy) => PaintStarBurst(g, gx, gy, 22, 7, 0xAA00FF, 0x11001C, fade, f * 0.35f));
                break;

            case 608: // Nika Gear 5: Bajrang Gun (colossal sunlit white-gold fist + sunbeams)
                PaintBajrangGun(g, tx, ty, progress, fade, f);
                PaintTargets(e, g, (gx, gy) => PaintEllipseRing(g, gx, gy + 12, 20 + (int)(progress * 50), 12, 0xFFD700, fade, 16));
                break;

            case 609: // Nika: Nắm Đấm Mặt Trời (rapid white-gold comic bursts)
                PaintLaserBeam(g, cx, cy, tx, ty, 0xFFFFFF, 0xFFD700, 12, fade, f);
                PaintStarBurst(g, tx, ty, 22 + (int)(progress * 28), 10, 0xFFD700, 0xFFFFFF, fade, f * 0.25f);
                PaintTargets(e, g, (gx, gy) => PaintRingWave(g, gx, gy, 10 + (int)(progress * 26), 0xFFF59D, fade, 14));
                break;

            case 610: // Nika: Nhịp Đập Giải Phóng (golden drumbeat halo rings)
                PaintRingWave(g, cx, cy, 16 + (int)(progress * 44), 0xFFFFFF, fade, 18);
                PaintRingWave(g, cx, cy, 10 + (int)(progress * 62), 0xFFD700, fade * 0.85f, 18);
                PaintStarBurst(g, cx, cy - 28, 12 + (int)(Mathf.Sin(f * 0.6f) * 5), 6, 0xFFD700, 0xFFFFFF, fade, f * 0.1f);
                break;

            case 611: // Doflamingo: Ngũ Sắc Tuyến (5 razor crimson-white parallel diagonal threads)
                PaintFiveThreads(g, tx, ty, 0xFF1744, 0xFFFFFF, progress, fade);
                PaintTargets(e, g, (gx, gy) => PaintFiveThreads(g, gx, gy, 0xFF5252, 0xFFE5EC, progress, fade));
                break;

            case 612: // Doflamingo: Lồng Chim Tử Thần (shrinking crimson dome cage)
                PaintBirdcage(g, tx, ty, (int)(72 - progress * 34), 0xFF1744, 0xFF8A80, fade, f);
                PaintTargets(e, g, (gx, gy) => PaintCrossSlash(g, gx, gy, 20, 0xFF1744, 0xFFFFFF, fade, f * 0.2f));
                break;

            case 613: // Magellan: Thủy Xà Độc (coiling purple hydra waves + bubbles)
                PaintHydraWave(g, cx, cy, tx, ty, 0xAA00FF, 0xE040FB, fade, f);
                PaintTargets(e, g, (gx, gy) => PaintRisingFlames(g, gx, gy, 0x7B1FA2, 0xEA80FC, 7, progress, fade, f));
                break;

            case 614: // Magellan: Venom Demon (crimson-violet geyser + toxic pool)
                PaintEllipseRing(g, tx, ty + 16, 20 + (int)(progress * 52), 12, 0xD50000, fade, 16);
                PaintRisingFlames(g, tx, ty, 0x6A1B9A, 0xFF1744, 14, progress, fade, f);
                PaintTargets(e, g, (gx, gy) => PaintRisingFlames(g, gx, gy, 0xAA00FF, 0xFF1744, 8, progress, fade, f));
                break;

            // === 20 ULTIMATE CLASS SKILLS LV 35 / 40 / 45 / 50 (620..639) ===
            // Võ Sĩ (620..623)
            case 620:
                PaintRapidOrbs(g, cx, cy, tx, ty, 0xFF5252, 0xFFFFFF, 7, progress, fade, f);
                break;
            case 621:
                PaintDescendingFist(g, tx, ty, 24, 0xFF1744, 0xFFAB91, progress, fade);
                break;
            case 622:
                PaintRapidOrbs(g, cx, cy, tx, ty, 0xD50000, 0x1A0000, 10, progress, fade, f);
                PaintRingWave(g, tx, ty, 18 + (int)(progress * 40), 0xFF1744, fade, 16);
                break;
            case 623:
                PaintRingWave(g, cx, cy, 20 + (int)(progress * 70), 0x1A0000, fade, 20);
                PaintLightningBolt(g, tx, ty - 110, tx, ty + 10, 0xFF1744, 0x000000, fade, f);
                PaintStarBurst(g, tx, ty, 32 + (int)(progress * 26), 10, 0xFF1744, 0xFFFFFF, fade, f * 0.25f);
                break;

            // Kiếm Khách (624..627)
            case 624:
                PaintTripleSlash(g, tx, ty, 0x00E676, 0xFFFFFF, progress, fade);
                break;
            case 625:
                PaintCrossSlash(g, tx, ty, 38, 0xFF6D00, 0xFFD54F, fade, 0.5f + progress);
                PaintRisingFlames(g, tx, ty, 0xFF3D00, 0xFFD54F, 9, progress, fade, f);
                break;
            case 626:
                PaintStarBurst(g, tx, ty, 28 + (int)(progress * 30), 9, 0x00E5FF, 0xFFFFFF, fade, progress * 2f);
                PaintTripleSlash(g, tx, ty, 0x00E5FF, 0xFFFFFF, progress, fade);
                break;
            case 627:
                PaintEclipseMoon(g, tx, ty, 28 + (int)(progress * 34), 0x9C27B0, 0x0D001A, fade);
                PaintTripleSlash(g, tx, ty, 0xE040FB, 0xFFFFFF, progress, fade);
                break;

            // Đầu Bếp (628..631)
            case 628:
                PaintRisingFlames(g, tx, ty, 0xFF6D00, 0xFFEE58, 10, progress, fade, f);
                PaintRingWave(g, tx, ty, 12 + (int)(progress * 28), 0xFF9100, fade, 14);
                break;
            case 629:
                PaintPhoenixWings(g, tx, ty, 34 + (int)(progress * 14), 0xFF6D00, 0xFF1744, 0xFFF59D, fade, f);
                break;
            case 630:
                PaintLightningBolt(g, cx, cy, tx, ty, 0x00E5FF, 0xFFFFFF, fade, f);
                PaintRisingFlames(g, tx, ty, 0x2979FF, 0xE1F5FE, 11, progress, fade, f);
                break;
            case 631:
                PaintPhoenixWings(g, tx, ty, 46 + (int)(progress * 18), 0x00E5FF, 0xFFD700, 0xFFFFFF, fade, f);
                PaintRisingFlames(g, tx, ty, 0x2979FF, 0xFFD700, 14, progress, fade, f);
                break;

            // Hoa Tiêu (632..635)
            case 632:
                PaintLightningBolt(g, tx - 10, ty - 125, tx, ty + 6, 0xFFEA00, 0xFFFFFF, fade, f);
                PaintLightningBolt(g, tx + 16, ty - 115, tx + 4, ty + 4, 0xFFF176, 0xFFFFFF, fade * 0.8f, f + 2);
                break;
            case 633:
                PaintIceSpikes(g, tx, ty + 16, 0x40C4FF, 0xE1F5FE, progress, fade);
                break;
            case 634:
                PaintLightningBolt(g, tx, ty - 130, tx, ty + 8, 0x00E5FF, 0xFFFFFF, fade, f);
                PaintEllipseRing(g, tx, ty + 12, 16 + (int)(progress * 44), 10, 0x40C4FF, fade, 16);
                PaintEllipseRing(g, tx, ty - 12, 22 + (int)(progress * 32), 8, 0xFFEA00, fade, 16);
                break;
            case 635:
                PaintTidalWave(g, cx, cy, tx, ty, 0x0288D1, 0x80DEEA, progress, fade, f);
                break;

            // Xạ Thủ (636..639)
            case 636:
                PaintLightBarrage(g, tx, ty, 0xFF6D00, 0xFFF59D, 7, progress, fade, f);
                break;
            case 637:
                PaintLaserBeam(g, cx, cy, tx, ty, 0x00E5FF, 0xFFD700, 8, fade, f);
                PaintLaserBeam(g, cx, cy - 8, tx, ty - 6, 0xFFFFFF, 0x00E5FF, 4, fade * 0.85f, f + 2);
                break;
            case 638:
                PaintLightBarrage(g, tx, ty, 0x00E5FF, 0xFFEA00, 12, progress, fade, f);
                break;
            case 639:
                PaintLightBarrage(g, tx, ty, 0xFFD700, 0xFFFFFF, 14, progress, fade, f);
                PaintStarBurst(g, tx, ty, 32 + (int)(progress * 30), 12, 0xFFD700, 0xFFFFFF, fade, f * 0.3f);
                break;

            // === CORE CLASS MILESTONE VFX LV 35 / 40 / 45 / 50 (640..659) ===
            default:
                if (id >= 640 && id <= 659)
                {
                    int offset = id - 640;
                    int cls = offset / 4; // 0..4
                    int tier = offset % 4; // 0..3
                    int primary = GetClassColor(cls);
                    int radius = 16 + tier * 6 + (int)(progress * (18 + tier * 6));
                    PaintLaserBeam(g, cx, cy, tx, ty, primary, 0xFFFFFF, 4 + tier * 2, fade, f);
                    PaintStarBurst(g, tx, ty, radius, 5 + tier * 2, primary, 0xFFFFFF, fade, f * 0.2f);
                    PaintTargets(e, g, (gx, gy) => PaintRingWave(g, gx, gy, 10 + (int)(progress * (18 + tier * 5)), primary, fade, 12));
                }
                break;
        }
    }

    private static int GetClassColor(int cls)
    {
        switch (cls)
        {
            case 0: return 0xFF5252; // Võ Sĩ - Crimson
            case 1: return 0x00E676; // Kiếm Khách - Emerald
            case 2: return 0xFF9100; // Đầu Bếp - Flame Orange
            case 3: return 0x40C4FF; // Hoa Tiêu - Sky Electric
            default: return 0xFFD740; // Xạ Thủ - Gold
        }
    }

    private static void PaintTargets(Effect_Skill e, mGraphics g, Action<int, int> drawAt)
    {
        if (e.vecObjsBeFire == null || e.vecObjsBeFire.size() <= 1)
        {
            return;
        }
        int limit = Mathf.Min(e.vecObjsBeFire.size(), 8);
        for (int i = 1; i < limit; i++)
        {
            Object_Effect_Skill oes = (Object_Effect_Skill)e.vecObjsBeFire.elementAt(i);
            if (oes == null) continue;
            MainObject obj = MainObject.get_Object(oes.ID, oes.tem);
            if (obj != null)
            {
                drawAt(obj.x, obj.y - obj.hOne / 2);
            }
        }
    }

    // ==================== PRIMITIVE MULTI-LAYER DRAWING HELPERS ====================

    private static void PaintLaserBeam(mGraphics g, int x1, int y1, int x2, int y2, int outerCol, int coreCol, int halfThick, float alpha, int f)
    {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float len = Mathf.Sqrt(dx * dx + dy * dy);
        if (len < 1f) len = 1f;
        float nx = -dy / len;
        float ny = dx / len;
        int pulse = (f % 2 == 0) ? 2 : 0;

        g.setColor(outerCol, alpha * 0.45f);
        for (int k = -(halfThick + pulse); k <= (halfThick + pulse); k += 2)
        {
            g.drawLine((int)(x1 + nx * k), (int)(y1 + ny * k), (int)(x2 + nx * k), (int)(y2 + ny * k));
        }
        g.setColor(coreCol, alpha * 0.95f);
        for (int k = -Mathf.Max(1, halfThick / 3); k <= Mathf.Max(1, halfThick / 3); k++)
        {
            g.drawLine((int)(x1 + nx * k), (int)(y1 + ny * k), (int)(x2 + nx * k), (int)(y2 + ny * k));
        }
    }

    private static void PaintRingWave(mGraphics g, int cx, int cy, int r, int color, float alpha, int segs)
    {
        PaintEllipseRing(g, cx, cy, r, r, color, alpha, segs);
    }

    private static void PaintEllipseRing(mGraphics g, int cx, int cy, int rx, int ry, int color, float alpha, int segs)
    {
        if (segs < 6) segs = 6;
        g.setColor(color, alpha);
        int px = cx + rx;
        int py = cy;
        for (int i = 1; i <= segs; i++)
        {
            float ang = (Mathf.PI * 2f * i) / segs;
            int nx = cx + (int)(Mathf.Cos(ang) * rx);
            int ny = cy + (int)(Mathf.Sin(ang) * ry);
            g.drawLine(px, py, nx, ny);
            px = nx;
            py = ny;
        }
    }

    private static void PaintStarBurst(mGraphics g, int cx, int cy, int r, int rays, int outerCol, int coreCol, float alpha, float rot)
    {
        g.setColor(outerCol, alpha * 0.85f);
        for (int i = 0; i < rays; i++)
        {
            float ang = rot + (Mathf.PI * 2f * i) / rays;
            int ex = cx + (int)(Mathf.Cos(ang) * r);
            int ey = cy + (int)(Mathf.Sin(ang) * r);
            g.drawLine(cx, cy, ex, ey);
            g.drawLine(cx + 1, cy, ex, ey);
        }
        g.setColor(coreCol, alpha);
        int core = Mathf.Max(4, r / 4);
        g.fillRect(cx - core / 2, cy - core / 2, core, core);
    }

    private static void PaintCrossSlash(mGraphics g, int cx, int cy, int len, int outerCol, int coreCol, float alpha, float rot)
    {
        float c = Mathf.Cos(rot);
        float s = Mathf.Sin(rot);
        g.setColor(outerCol, alpha * 0.7f);
        for (int w = -3; w <= 3; w++)
        {
            g.drawLine(cx - (int)(c * len) + w, cy - (int)(s * len), cx + (int)(c * len) + w, cy + (int)(s * len));
        }
        g.setColor(coreCol, alpha);
        g.drawLine(cx - (int)(c * len), cy - (int)(s * len), cx + (int)(c * len), cy + (int)(s * len));
    }

    private static void PaintTripleSlash(mGraphics g, int cx, int cy, int outerCol, int coreCol, float progress, float alpha)
    {
        int len = 28 + (int)(progress * 20);
        PaintCrossSlash(g, cx, cy - 10, len, outerCol, coreCol, alpha, -0.45f);
        PaintCrossSlash(g, cx, cy, len + 6, outerCol, coreCol, alpha, 0.35f);
        PaintCrossSlash(g, cx, cy + 10, len, outerCol, coreCol, alpha, -0.85f);
    }

    private static void PaintLightBarrage(mGraphics g, int cx, int cy, int col, int core, int count, float progress, float alpha, int f)
    {
        for (int i = 0; i < count; i++)
        {
            int seed = (i * 53 + 17) % 100;
            int ox = (seed - 50) * 14 / 10;
            float fall = Mathf.Clamp01((progress * 1.4f) - (i * 0.06f));
            int sx = cx + ox - 20 + (int)(fall * 20);
            int sy = cy - 120 + (int)(fall * 130);
            g.setColor(col, alpha * 0.75f);
            g.drawLine(sx - 6, sy - 22, sx, sy);
            g.fillRect(sx - 4, sy - 4, 8, 8);
            g.setColor(core, alpha);
            g.fillRect(sx - 2, sy - 2, 4, 4);
        }
    }

    private static void PaintPhoenixWings(mGraphics g, int cx, int cy, int span, int outerCol, int midCol, int coreCol, float alpha, int f)
    {
        int flap = (int)(Mathf.Sin(f * 0.55f) * 12);
        for (int side = -1; side <= 1; side += 2)
        {
            for (int feather = 0; feather < 5; feather++)
            {
                int fx = cx + side * (span - feather * 6);
                int fy = cy - 20 + feather * 9 + flap;
                g.setColor(midCol, alpha * 0.65f);
                g.drawLine(cx, cy - 2, fx, fy);
                g.setColor(outerCol, alpha * 0.9f);
                g.drawLine(cx, cy - 4, fx, fy - 3);
                g.fillRect(fx - 3, fy - 3, 6, 6);
            }
        }
        PaintStarBurst(g, cx, cy - 8, 14, 6, outerCol, coreCol, alpha, f * 0.15f);
    }

    private static void PaintLawRoom(mGraphics g, int cx, int cy, int r, int outerCol, int coreCol, float alpha, int f)
    {
        PaintRingWave(g, cx, cy, r, outerCol, alpha * 0.9f, 24);
        PaintEllipseRing(g, cx, cy, r, Mathf.Max(8, r / 3), coreCol, alpha * 0.6f, 20);
        PaintEllipseRing(g, cx, cy, Mathf.Max(8, r / 3), r, coreCol, alpha * 0.45f, 20);
        g.setColor(outerCol, alpha * 0.2f);
        g.fillRect(cx - r / 2, cy - r / 2, r, r);
    }

    private static void PaintLightningBolt(mGraphics g, int x1, int y1, int x2, int y2, int outerCol, int coreCol, float alpha, int f)
    {
        int segs = 7;
        int px = x1;
        int py = y1;
        for (int i = 1; i <= segs; i++)
        {
            float t = (float)i / segs;
            int jitter = (i < segs) ? (((i * 37 + f * 19) % 24) - 12) : 0;
            int nx = (int)(x1 + (x2 - x1) * t) + jitter;
            int ny = (int)(y1 + (y2 - y1) * t);
            g.setColor(outerCol, alpha * 0.75f);
            g.drawLine(px - 2, py, nx - 2, ny);
            g.drawLine(px + 2, py, nx + 2, ny);
            g.setColor(coreCol, alpha);
            g.drawLine(px, py, nx, ny);
            px = nx;
            py = ny;
        }
    }

    private static void PaintBajrangGun(mGraphics g, int tx, int ty, float progress, float fade, int f)
    {
        int fistY = ty - 110 + (int)(Mathf.Clamp01(progress * 1.4f) * 105);
        int size = 28 + (int)(progress * 20);
        // Sunburst rays behind fist
        PaintStarBurst(g, tx, ty, 38 + (int)(progress * 44), 12, 0xFFD700, 0xFFFFFF, fade, f * 0.1f);
        // Colossal golden-white fist body
        g.setColor(0xFFD700, fade * 0.65f);
        g.fillRect(tx - size, fistY - size / 2, size * 2, size);
        g.setColor(0xFFFFFF, fade * 0.9f);
        g.fillRect(tx - size + 4, fistY - size / 2 + 4, size * 2 - 8, size - 8);
        // Gear 5 white cloud rings
        PaintEllipseRing(g, tx, fistY - size / 2, size + 10, 10, 0xFFFFFF, fade, 16);
        PaintEllipseRing(g, tx, ty + 14, 24 + (int)(progress * 66), 14, 0xFFF59D, fade, 20);
    }

    private static void PaintDescendingFist(mGraphics g, int tx, int ty, int size, int col, int core, float progress, float fade)
    {
        int fy = ty - 95 + (int)(Mathf.Clamp01(progress * 1.5f) * 95);
        g.setColor(col, fade * 0.75f);
        g.fillRect(tx - size, fy - size / 2, size * 2, size);
        g.setColor(core, fade * 0.95f);
        g.fillRect(tx - size / 2, fy - size / 4, size, size / 2);
        PaintEllipseRing(g, tx, ty + 12, 16 + (int)(progress * 44), 10, col, fade, 14);
    }

    private static void PaintFiveThreads(mGraphics g, int cx, int cy, int outerCol, int coreCol, float progress, float alpha)
    {
        int span = 34 + (int)(progress * 18);
        for (int i = -2; i <= 2; i++)
        {
            int off = i * 7;
            g.setColor(outerCol, alpha * 0.8f);
            g.drawLine(cx - span, cy - span + off, cx + span, cy + span + off);
            g.setColor(coreCol, alpha);
            g.drawLine(cx - span, cy - span + off - 1, cx + span, cy + span + off - 1);
        }
    }

    private static void PaintBirdcage(mGraphics g, int cx, int cy, int r, int outerCol, int highlightCol, float alpha, int f)
    {
        if (r < 12) r = 12;
        PaintEllipseRing(g, cx, cy, r, r, outerCol, alpha * 0.9f, 20);
        g.setColor(highlightCol, alpha * 0.75f);
        for (int i = -3; i <= 3; i++)
        {
            int xOff = (i * r) / 4;
            int halfH = (int)Mathf.Sqrt(Mathf.Max(0f, r * r - xOff * xOff));
            g.drawLine(cx + xOff, cy - halfH, cx + xOff, cy + halfH);
        }
        PaintEllipseRing(g, cx, cy + r / 2, r, Mathf.Max(6, r / 4), outerCol, alpha * 0.85f, 16);
    }

    private static void PaintHydraWave(mGraphics g, int x1, int y1, int x2, int y2, int col1, int col2, float alpha, int f)
    {
        int segs = 12;
        for (int s = 0; s < 2; s++)
        {
            int px = x1;
            int py = y1;
            int phase = s * 3;
            g.setColor(s == 0 ? col1 : col2, alpha * 0.85f);
            for (int i = 1; i <= segs; i++)
            {
                float t = (float)i / segs;
                int wave = (int)(Mathf.Sin(t * 7f + f * 0.5f + phase) * 14f);
                int nx = (int)(x1 + (x2 - x1) * t);
                int ny = (int)(y1 + (y2 - y1) * t) + wave;
                g.drawLine(px, py, nx, ny);
                g.fillRect(nx - 3, ny - 3, 6, 6);
                px = nx;
                py = ny;
            }
        }
    }

    private static void PaintRisingFlames(mGraphics g, int cx, int cy, int col1, int col2, int count, float progress, float alpha, int f)
    {
        for (int i = 0; i < count; i++)
        {
            int ox = (((i * 41 + f * 7) % 52) - 26);
            int rise = (int)(((progress * 70f) + i * 11) % 60);
            int sz = Mathf.Max(3, 9 - rise / 9);
            g.setColor((i % 2 == 0) ? col1 : col2, alpha * 0.85f);
            g.fillRect(cx + ox - sz / 2, cy + 12 - rise - sz / 2, sz, sz + 3);
        }
    }

    private static void PaintRapidOrbs(mGraphics g, int cx, int cy, int tx, int ty, int col1, int col2, int count, float progress, float alpha, int f)
    {
        for (int i = 0; i < count; i++)
        {
            float t = Mathf.Clamp01(progress * 1.6f - i * 0.08f);
            int oy = ((i * 19) % 34) - 17;
            int px = (int)(cx + (tx - cx) * t);
            int py = (int)(cy + (ty - cy) * t) + oy;
            g.setColor(col1, alpha * 0.85f);
            g.fillRect(px - 6, py - 6, 12, 12);
            g.setColor(col2, alpha);
            g.fillRect(px - 3, py - 3, 6, 6);
        }
    }

    private static void PaintIceSpikes(mGraphics g, int cx, int gy, int col1, int col2, float progress, float alpha)
    {
        int h = (int)(Mathf.Clamp01(progress * 1.8f) * 52);
        for (int i = -2; i <= 2; i++)
        {
            int bx = cx + i * 14;
            int sh = h - Mathf.Abs(i) * 8;
            if (sh <= 0) continue;
            g.setColor(col1, alpha * 0.8f);
            g.drawLine(bx - 5, gy, bx, gy - sh);
            g.drawLine(bx + 5, gy, bx, gy - sh);
            g.setColor(col2, alpha * 0.95f);
            g.drawLine(bx, gy, bx, gy - sh);
        }
    }

    private static void PaintEclipseMoon(mGraphics g, int cx, int cy, int r, int rimCol, int darkCol, float alpha)
    {
        g.setColor(darkCol, alpha * 0.6f);
        g.fillRect(cx - r / 2, cy - r / 2, r, r);
        PaintRingWave(g, cx, cy, r, rimCol, alpha, 22);
        PaintRingWave(g, cx + 4, cy - 3, Mathf.Max(6, r - 6), 0xFFFFFF, alpha * 0.85f, 18);
    }

    private static void PaintTidalWave(mGraphics g, int cx, int cy, int tx, int ty, int deepCol, int foamCol, float progress, float alpha, int f)
    {
        int wx = (int)(cx + (tx - cx) * Mathf.Clamp01(progress * 1.3f));
        for (int i = 0; i < 6; i++)
        {
            int ry = 10 + i * 8;
            g.setColor(deepCol, alpha * 0.7f);
            g.fillRect(wx - 16 - i * 3, ty + 14 - ry, 32 + i * 6, 8);
            g.setColor(foamCol, alpha * 0.9f);
            g.drawLine(wx - 16 - i * 3, ty + 14 - ry, wx + 16 + i * 3, ty + 14 - ry);
        }
        PaintEllipseRing(g, tx, ty + 14, 18 + (int)(progress * 44), 10, foamCol, alpha, 16);
    }

    // ==================== COSMIC +16..+20 CHARACTER AURAS ====================

    private static void GetAuraColors(int fullSetTier, out int primary, out int secondary, out int core)
    {
        // fullSetTier: 6=+16, 7=+17, 8=+18, 9=+19, 10=+20
        int tick = GameCanvas.gameTick;
        switch (fullSetTier)
        {
            case 6: // +16 Neon Cyan-Gold
                primary = 0x00E5FF;
                secondary = 0xFFD700;
                core = 0xE0F7FA;
                break;
            case 7: // +17 Solar Crimson-Gold
                primary = 0xFF3D00;
                secondary = 0xFFD700;
                core = 0xFFF8E1;
                break;
            case 8: // +18 Cosmic Violet-Cyan
                primary = 0xAA00FF;
                secondary = 0x00E5FF;
                core = 0xF3E5F5;
                break;
            case 9: // +19 Celestial White-Gold-Magenta
                primary = 0xFF4081;
                secondary = 0xFFD700;
                core = 0xFFFFFF;
                break;
            default: // +20 Mythic Prismatic Rainbow
                int[] rainbow = new int[] { 0xFF1744, 0xFFD600, 0x00E676, 0x00E5FF, 0xD500F9 };
                primary = rainbow[(tick / 4) % rainbow.Length];
                secondary = rainbow[(tick / 4 + 2) % rainbow.Length];
                core = 0xFFFFFF;
                break;
        }
    }

    public static void PaintCharacterAuraBack(mGraphics g, int x, int y, int fullSetTier)
    {
        int primary, secondary, core;
        GetAuraColors(fullSetTier, out primary, out secondary, out core);
        int tick = GameCanvas.gameTick;
        int extra = fullSetTier - 6; // 0..4

        // Rotating ground magic circle
        int rx = 20 + extra * 3;
        int ry = 7 + extra;
        PaintEllipseRing(g, x, y - 2, rx, ry, primary, 0.85f, 16);
        if (fullSetTier >= 8)
        {
            PaintEllipseRing(g, x, y - 2, rx + 6, ry + 2, secondary, 0.65f, 16);
        }

        // Twin rising energy wing pillars behind character
        int pillarH = 38 + extra * 6 + (int)(Mathf.Sin(tick * 0.25f) * 5);
        g.setColor(primary, 0.45f);
        g.fillRect(x - 16 - extra, y - pillarH, 5, pillarH);
        g.fillRect(x + 11 + extra, y - pillarH, 5, pillarH);
        g.setColor(secondary, 0.7f);
        g.fillRect(x - 15 - extra, y - pillarH + 4, 2, pillarH - 6);
        g.fillRect(x + 12 + extra, y - pillarH + 4, 2, pillarH - 6);

        // +20 Mythic floating halo crown behind head
        if (fullSetTier >= 10)
        {
            PaintEllipseRing(g, x, y - 48, 16, 5, secondary, 0.9f, 14);
            PaintStarBurst(g, x, y - 50, 9, 6, primary, core, 0.9f, tick * 0.12f);
        }
    }

    public static void PaintCharacterAuraFront(mGraphics g, int x, int y, int fullSetTier)
    {
        int primary, secondary, core;
        GetAuraColors(fullSetTier, out primary, out secondary, out core);
        int tick = GameCanvas.gameTick;
        int orbCount = 2 + (fullSetTier - 6); // 2..6 orbiting orbs

        for (int i = 0; i < orbCount; i++)
        {
            float ang = tick * 0.14f + (Mathf.PI * 2f * i) / orbCount;
            int ox = x + (int)(Mathf.Cos(ang) * (18 + (fullSetTier - 6) * 2));
            int oy = (y - 22) + (int)(Mathf.Sin(ang) * 9);
            // Draw front half brighter
            g.setColor((i % 2 == 0) ? primary : secondary, 0.85f);
            g.fillRect(ox - 2, oy - 2, 5, 5);
            g.setColor(core, 0.95f);
            g.fillRect(ox - 1, oy - 1, 2, 2);
        }

        // Rising sparkle particles
        int sparkCount = 2 + (fullSetTier - 6);
        for (int s = 0; s < sparkCount; s++)
        {
            int sy = (tick * 2 + s * 19) % 44;
            int sx = x + ((s * 17 + 5) % 30) - 15;
            g.setColor(secondary, 0.75f * (1f - sy / 44f));
            g.fillRect(sx, y - 4 - sy, 2, 3);
        }
    }
}
