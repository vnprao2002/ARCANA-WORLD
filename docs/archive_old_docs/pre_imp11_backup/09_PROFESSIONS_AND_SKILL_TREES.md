# ARCANA WORLD — HỆ THỐNG NGHỀ NGHIỆP, CÂY KỸ NĂNG & KINH TẾ TƯƠNG TÁC (PROFESSIONS)
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Chuẩn thiết kế:** Blueprint Restructuring Version 1.0

---

## 1. TRIẾT LÝ THIẾT KẾ: "CHUYÊN MÔN HÓA KHÔNG RÀNG BUỘC & CHỐNG LẠM PHÁT CHỈ SỐ"

Hệ thống Nghề Nghiệp (Professions) trong Arcana World mang lại chiều sâu nhập vai phong phú nhưng tuân thủ nghiêm ngặt nguyên tắc cân bằng:
1. **Không Khóa Độc Quyền (Non-Restrictive):** Người chơi có thể tự do học và tăng cấp cả 4 nghề mà không bị ép buộc chỉ chọn một nghề duy nhất.
2. **Trọng Tâm Là Hiệu Suất & Tiện Ích, Không Phải Sát Thương Thuần (Utility over Combat Raw Power):** Các kỹ năng trong cây nghề nghiệp tập trung vào việc **tiết kiệm tài nguyên, tăng sản lượng thu hoạch, giảm tỷ lệ mẻ đe, mở rộng phạm vi máy móc** thay vì cộng dồn sát thương vô hạn vào đòn đánh.
3. **Cân Bằng Giữa Chơi Đơn (Solo) & Chơi Mạng (Co-op):**
   - *Singleplayer:* Luôn có các **NPC Chuyên Nghiệp** tại Đô Thị (NPC Thợ Rèn Arthur, NPC Dược Sĩ Elena, NPC Kỹ Sư Jax) sẵn sàng nhận tiền Credit ₳ để rèn đồ, nấu thuốc hộ người chơi lười cày nghề.
   - *Multiplayer:* Người chơi chuyên sâu mở tiệm rèn, bán đan dược đột phá cho đồng đội, tạo nên nền kinh tế buôn bán dịch vụ thực thụ.

---

## 2. BỐN ĐẠI NGHỀ ĐÔ THỊ & CÂY KỸ NĂNG 3 BẬC

```
                            BỐN ĐẠI NGHỀ CHUYÊN MÔN
                                       │
        ┌──────────────────────────────┼──────────────────────────────┐
        ▼                              ▼                              ▼
┌──────────────────────┐    ┌──────────────────────┐    ┌──────────────────────┐
│  THỢ RÈN MA PHÁP     │    │   DƯỢC SĨ / ĐAN SƯ   │    │   KỸ SƯ MAGITECH     │
│  (Arcane Blacksmith) │    │  (Alchemist & Druid) │    │  (Magitech Engineer) │
│ • Lò nung & Đe rèn   │    │ • Nồi đan & Máy ly tâm│    │ • Vi mạch & Điện từ  │
│ • Rèn phụ gia Enchant│    │ • Đan dược đột phá   │    │ • Súng ray, Cột dẫn ma│
└──────────────────────┘    └──────────────────────┘    └──────────────────────┘
                                       │
                                       ▼
                            ┌──────────────────────┐
                            │   THỢ SĂN VẾT NỨT    │
                            │   (Rift Stalker)     │
                            │ • Khảo sát Vết Nứt   │
                            │ • Thuần dưỡng thú    │
                            └──────────────────────┘
```

---

### NGHỀ 1: THỢ RÈN MA PHÁP (ARCANE BLACKSMITH)
*Chuyên trách việc nung phôi kim loại trong Lò Cảm Ứng, rèn đập búa trên Đe Thủy Lực và nạp phụ gia Enchant.*

- **Thao Tác Tích EXP Nghề:** Nung đỏ phôi kim loại, đập búa nhịp điệu (QTE) trên Đe, chế tác vũ khí và áo giáp hợp kim.
- **Cây Kỹ Năng 3 Bậc (Blacksmith Tree):**
  - **Bậc 1: Tập Sự (Lv 1 – 30)**
    - *Nhiệt Hỏa Thuần Thục:* Kéo dài thời gian phôi kim loại duy trì trạng thái "Đỏ Rực (Optimal Heat)" thêm 5 giây trước khi nguội.
    - *Búa Rèn Bền Bỉ:* Giảm 50% tỉ lệ hao mòn độ bền của Búa Rèn Chuyên Dụng.
    - *Tiết Kiệm Nhiên Liệu:* Lò Luyện Cảm Ứng tiêu hao ít hơn 25% Than Linh Hồn hoặc Mana.
  - **Bậc 2: Lành Nghề (Lv 31 – 70)**
    - *Nhát Búa Hoàn Hảo:* Mở rộng vùng màu xanh (Perfect Strike) trong Minigame đập búa thêm 40%.
    - *Thớ Thép Tinh Khiết:* Trang bị sau khi rèn đập hoàn thiện tăng thêm +15% độ bền tối đa.
    - *Chiết Tách Hợp Kim:* Khi tái chế trang bị cũ có 50% cơ hội thu hồi lại 100% thỏi kim loại ban đầu.
  - **Bậc 3: Đại Sư (Lv 71 – 100)**
    - *Bậc Thầy Phụ Gia:* Trang bị do Đại Sư rèn ra được **mở thêm +1 Khe Phụ Gia Enchant** (Tối đa 3 khe).
    - *Đúc Hỗn Mang An Toàn:* Mở khóa công thức đúc chuyển hóa vũ khí Netherite lên Tier 6 bằng Khuôn Đúc Cổ mà không bị tỉ lệ nứt phôi.

---

### NGHỀ 2: DƯỢC SĨ / ĐAN LUYỆN SƯ (APOTHECARY & ALCHEMIST)
*Chuyên trách việc chiết xuất thảo dược, vận hành Máy Ly Tâm Hóa Dược và luyện chế các loại Đan Dược Đột Phá.*

- **Thao Tác Tích EXP Nghề:** Trồng trọt thảo dược biến dị, quay máy ly tâm, nấu thuốc hồi phục, dập viên nén mana, luyện đan dược cảnh giới.
- **Cây Kỹ Năng 3 Bậc (Apothecary Tree):**
  - **Bậc 1: Tập Sự (Lv 1 – 30)**
    - *Thu Thập Dược Liệu:* Thu hoạch Nấm Bào Tử hoặc Lúa Mì Biến Dị có 30% cơ hội rơi thêm gấp đôi sản lượng.
    - *Dược Lực Kéo Dài:* Các loại thuốc bôi (Cao dán magma) kéo dài thời gian tác dụng thêm 30%.
    - *Ly Tâm Tốc Độ:* Máy Ly Tâm Hóa Dược quay nhanh hơn 35%.
  - **Bậc 2: Lành Nghề (Lv 31 – 70)**
    - *Lô Đan Đôi:* Khi luyện chế Đan Dược Đột Phá Tier 1 - 3, có 25% cơ hội nhận được **2 viên đan** từ 1 lần nạp nguyên liệu.
    - *Huyết Thanh Thuần Khiết:* Huyết Thanh Tẩy Tủy do Dược Sĩ nấu không gây bất kỳ debuff giảm tốc độ chạy nào.
    - *Bào Chế Kháng Độc:* Cho phép chế tạo Huyết Thanh Kháng Độc Phổ Rộng (`anti_venom_broad_spectrum`).
  - **Bậc 3: Đại Sư (Lv 71 – 100)**
    - *Thần Nông Đan Quyết:* Mở khóa công thức nấu **Thiên Biến Niết Bàn Dịch** (`metamorphic_evolution_elixir` — Đột phá Cảnh Giới Cấp 5).
    - *Dược Tinh Hóa Thần:* Uống thuốc do bản thân tự bào chế được tăng thêm 35% hiệu năng hồi phục.

---

### NGHỀ 3: KỸ SƯ MAGITECH (MAGITECH ENGINEER)
*Chuyên trách việc chế tạo vi mạch bán dẫn, lắp ráp Cột Dẫn Ma không dây, chế tạo súng năng lượng (Ray Pistol, Plasma Revolver) và hệ thống phòng thủ.*

- **Thao Tác Tích EXP Nghề:** Kéo cáp dẫn ma, in vi mạch cộng hưởng, lắp ráp súng đạn năng lượng, vận hành mạng lưới Cột Dẫn Ma.
- **Cây Kỹ Năng 3 Bậc (Engineer Tree):**
  - **Bậc 1: Tập Sự (Lv 1 – 30)**
    - *Mạng Lưới Siêu Dẫn:* Cột Trụ Dẫn Ma (`mana_pylon_node`) mở rộng bán kính phát sóng từ 24 khối lên 36 khối.
    - *Hàn Vi Mạch Chuẩn:* Giảm 30% lượng bụi Redstone và Tấm Bạc khi in Vi Mạch Cộng Hưởng.
    - *Băng Đạn Năng Lượng:* Tăng 2 viên đạn trong mỗi băng của Súng Ray Điện và Súng Plasma.
  - **Bậc 2: Lành Nghề (Lv 31 – 70)**
    - *Rào Chắn Quá Tải:* Cột Rào Laser An Ninh gây thêm 30% sát thương giật điện lên quái vật cố vượt qua.
    - *Giải Nhiệt Thông Minh:* Các loại máy móc Magitech trong căn cứ giảm 50% nguy cơ quá nhiệt.
    - *Lắp Ráp Khung Trợ Lực:* Chế tạo Khung Trợ Lực Thủy Lực (`exoskeleton_power_rig`) tăng sức gánh đồ.
  - **Bậc 3: Đại Sư (Lv 71 – 100)**
    - *Pháo Ray Siêu Dẫn:* Nâng cấp Súng Lục Ray Điện bắn xuyên qua 3 lớp tường gạch mà không suy giảm sát thương.
    - *Trạm Năng Lượng Đô Thị:* Cho phép chế tạo Cột Dẫn Ma Cấp 2 tự động nạp đầy 100% Mana cho toàn bộ đồng minh trong bán kính 20 khối.

---

### NGHỀ 4: THỢ SĂN VẾT NỨT (RIFT STALKER)
*Chuyên trách việc khảo sát hang sâu, thâm nhập Cổng Vết Nứt, tiêu diệt quái tinh anh và thuần dưỡng Linh Thú.*

- **Thao Tác Tích EXP Nghề:** Đóng Cổng Vết Nứt, tiêu diệt quái vật biến dị, thuần hóa thành công linh thú, hoàn thành hợp đồng thợ săn.
- **Cây Kỹ Năng 3 Bậc (Rift Stalker Tree):**
  - **Bậc 1: Tập Sự (Lv 1 – 30)**
    - *Khứu Giác Thợ Săn:* Tự động hiển thị khoảng cách và phương hướng đến Vết Nứt gần nhất trên thanh la bàn.
    - *Sợi Dây Khế Ước Bền:* Thời gian quăng Dây Thừng Tinh Giới để bắt thú giảm từ 2.5s xuống 1.5s.
    - *Kháng Áp Lực Vết Nứt:* Giảm 20% hiệu ứng rút máu khi đứng trong môi trường Vết Nứt chưa thanh tẩy.
  - **Bậc 2: Lành Nghề (Lv 31 – 70)**
    - *Săn Lùng Cổ Vật:* Tăng +30% tỉ lệ rơi Lõi Năng Lượng và Mảnh Tinh Thể Không Gian khi hạ gục Mini-Boss.
    - *Huấn Luyện Dã Thú:* Linh thú đi theo nhận thêm +20% Máu và +15% Sát thương đòn đánh.
    - *Bẫy Điện Chuyên Nghiệp:* Súng phóng lưới điện giữ chân mục tiêu lâu hơn 1.5 giây.
  - **Bậc 3: Đại Sư (Lv 71 – 100)**
    - *Thợ Săn Huyền Thoại:* Hạ gục World Boss (Hắc Hỏa Cự Xà) nhận thêm x1.5 phần thưởng thỏi hợp kim hiếm.
    - *Thần Thú Đồng Hành:* Cho phép mang theo **2 Linh Thú chiến đấu song song** thay vì chỉ 1 con.

---

## 3. CƠ CHẾ GIAO DỊCH DỊCH VỤ: NPC DÂN CƯ (SOLO) & NGƯỜI CHƠI (CO-OP)

```
┌────────────────────────────────────────────────────────────────────────┐
│               KỊCH BẢN CHƠI ĐƠN (SINGLEPLAYER) — THUÊ NPC              │
│ Người chơi không học nghề Thợ Rèn mang Phôi Sắt + Mảnh Hỏa Thạch       │
│ ──> Đến gặp NPC Blacksmith Arthur tại Trụ Sở Hội Thợ Săn               │
│ ──> Trả 500₳ Credit phí dịch vụ rèn                                    │
│ ──> NPC tự động nung đỏ, đập búa và trả lại Kiếm Lửa Rực Cháy hoàn chỉnh│
└────────────────────────────────────────────────────────────────────────┘

┌────────────────────────────────────────────────────────────────────────┐
│            KỊCH BẢN CHƠI MẠNG (MULTIPLAYER CO-OP) — PHÂN CÔNG LAO ĐỘNG │
│ • Người chơi A (Thợ Rèn Lv 90): Mở xưởng rèn, chế tạo vũ khí có 3 slots│
│ • Người chơi B (Dược Sĩ Lv 85): Nấu Đan Dược Đột Phá bán giá 2.000₳    │
│ • Người chơi C (Kỹ Sư Magitech): Lắp mạng lưới Cột Dẫn Ma cho căn cứ   │
│ • Người chơi D (Thợ Săn Vết Nứt): Dẫn đầu đội hình kéo Boss về xưởng rèn│
└────────────────────────────────────────────────────────────────────────┘
```
- **Hệ thống tiền tệ thống nhất:** Cả NPC và người chơi đều sử dụng chung một đơn vị tiền tệ **Arcana Credit (₳)** và thẻ căn cước `arcana_id_card`, giúp nền kinh tế trong thế giới vận hành trơn tru và logic.
