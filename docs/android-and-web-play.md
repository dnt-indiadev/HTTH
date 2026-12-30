# Chơi Hải Tặc Tí Hon trên Web & Android + NPC Thần Buff

## 1. NPC Thần Buff (`id = -200`) trên Server Java

NPC **Thần Buff** được tự động thêm vào các map khởi đầu khi server nạp dữ liệu (không sửa file `database/haitacmeow.sql` gốc):

- **Bãi biển hoang sơ** (Map `0`, tọa độ `360, 200`)
- **Làng Cối Xay Gió** (Map `1`, tọa độ `260, 173`)
- **Thị trấn Vỏ Sò** (Map `9`, tọa độ `260, 173`)

Các chức năng có trong menu **Thần Buff** (`src/main/java/core/BuffNpcService.java`):

1. **Buff Full Tất Cả (All-in-One):** 1 bấm kích hoạt toàn bộ buff bên dưới + hồi đầy 100% HP/MP + cộng 100M Beri & 1M Ruby + lên tối thiểu Lv 50 + mở max skill + mở full túi/rương.
2. **Nhận 100M Beri + 1M Ruby.**
3. **Tăng Cấp & Tiềm Năng:** `+10 Level`, `+30 Level`, `Level 100`, `+500 Tiềm năng & +50 Điểm kỹ năng`, `Tẩy tiềm năng miễn phí`.
4. **Mở & Nâng Max Toàn Bộ Kỹ Năng.**
5. **Mở Full Túi (235 ô) & Rương (230 ô).**
6. **Buff Chỉ Số Chiến Đấu & x2 EXP (24h):** Tấn công/Phép thuật/Phòng thủ (+5000 & +100%), Chí mạng, ST Chí mạng, Né tránh, Xuyên giáp, Phản đòn, HP/MP (+50.000 & +100%), Tự hồi & Hút HP/MP, Giảm hồi chiêu, Kháng vật lý/phép, x2 EXP, x3 Skill EXP, x2 Tài nguyên, Chống PK.
7. **Hồi Đầy HP / MP & Xóa Trạng Thái Xấu.**
8. **Dịch Chuyển Nhanh Các Đảo.**

## 2. Chơi trên Android & Web (Cách nhanh nhất — Web HTML5 PWA)

Không cần cài APK hay Unity trên điện thoại Android:

1. Chạy MySQL + Server Java HTTH (mặc định lắng nghe cổng `2239`).
2. Chạy WebSocket bridge + Web HTML5 Client:
   ```bash
   node tools/web/server.mjs
   ```
   (Tùy chọn biến môi trường: `WEB_PORT=8080`, `GAME_HOST=127.0.0.1`, `GAME_PORT=2239`.)
3. Mở trình duyệt **Chrome trên Android** (cùng mạng Wi-Fi LAN hoặc qua IP VPS), truy cập `http://<IP_MAY_CHU>:8080`.
4. Bấm menu Chrome → **Thêm vào màn hình chính (Add to Home screen)** để chơi toàn màn hình ngang với phím điều hướng cảm ứng & nút **⚡ NPC Thần Buff**.

## 3. Build APK Android gốc từ Unity (Tùy chọn)

Project `client/unity/Prj_Unity_Htth` (Unity **2022.3.27f1**) đã có sẵn cấu hình Android (`com.HTTHNRO86gg2.HTTH`, `minSdkVersion 22`):

1. Mở `client/unity/Prj_Unity_Htth` bằng Unity `2022.3.27f1` (cài module **Android Build Support + SDK/NDK**).
2. Đổi địa chỉ kết nối server mặc định từ `127.0.0.1` sang IP LAN/VPS của server Java trong `Assets/SRC/GameCanvas.cs` / `Session_ME.cs`.
3. Vào **File → Build Settings → Android → Switch Platform → Build** để xuất file `.apk` cài trực tiếp lên điện thoại Android.
