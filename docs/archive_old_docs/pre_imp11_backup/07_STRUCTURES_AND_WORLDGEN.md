# ARCANA WORLD — ĐẶC TẢ CẤU TRÚC THẾ GIỚI, HẦM NGỤC & VẾT NỨT (STRUCTURES & WORLDGEN)
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Chuẩn thiết kế:** Blueprint Restructuring Version 1.1 — Draft

---

## 1. PHÂN BỐ CẤU TRÚC THEO TIẾN TRÌNH NGUYÊN TỐ (PROGRESSION-GATED WORLDGEN)

Các cấu trúc trong Arcana World được phân bổ logic theo từng tầng địa chất và đóng vai trò là các cột mốc kiểm tra thực lực (Progression Gates) của người chơi:

```
+256m ─── Đỉnh Núi Băng Tuyết / Gió Lộng ── Đền Thờ Phong Nhãn Cổ (Skyward Shrine)
                                            • Điểm Tu Luyện Phong Hệ (+200% EXP)
+80m ──── Bề Mặt Đô Thị Hiện Đại ───────── Trụ Sở Hội Thợ Săn & Tiệm Cầm Đồ Chợ Đen
                                            • Giao dịch ATM, Bảng nhiệm vụ, NPC
+40m ──── Hang Rừng Rậm / Lush Caves ───── Trạm Khảo Cứu Sinh Học Bỏ Hoang
                                            • Điểm Tu Luyện Mộc Hệ, Mẫu mô cấy ghép
0m ────── Đáy Đại Dương Sâu ────────────── Tàu Nghiên Cứu Đáy Biển & Khe Nứt Vực Sâu
                                            • Điểm Tu Luyện Thủy Hệ, Trân Châu Vực Sâu
-20m ──── Tầng Đá Sâu Deepslate ────────── Corrupted Trial Chambers 1.21.1
                                            • Ominous Spawner, Thỏi Kim Loại Trial
-40m ──── Hồ Dung Nham Tầng Sâu ────────── Họng Phun Nham Thạch Cổ (Magma Vents)
                                            • Điểm Tu Luyện Hỏa Hệ, Thỏi Hỏa Thép
-55m ──── Đáy Thế Giới kề Bedrock ──────── Cổng Vết Nứt Hỗn Mang (Primal Chaos Rift)
                                            • Cổng vào chiều không gian Hỗn Mang
```

---

## 2. CHI TIẾT CÁC CẤU TRÚC TRỌNG TÂM

---

### 1. HỆ THỐNG CỔNG VẾT NỨT (ARCANE RIFTS — TIER 1 ĐẾN TIER 5)

Vết nứt không gian xuất hiện ngẫu nhiên dưới dạng một vết rách phát sáng lơ lửng, nối thẳng tới chiều không gian dị thường:

| Bậc Vết Nứt | Tần Suất & Vị Trí | Yêu Cầu Cảnh Giới Khuyến Nghị | Quái Vật & Thử Thách | Phần Thưởng Chiến Lợi Phẩm |
| :---: | :--- | :--- | :--- | :--- |
| **Tier 1** | Đồng bằng, Rừng rậm | Khai Mạch (Cấp 1) | 3 Đợt Zombie nhiễm hỏa, Nhện mộc tinh | `credit_token_1`, Mảnh Hỏa Thạch, Thuốc hồi mana |
| **Tier 2** | Hầm mỏ bỏ hoang (Y < 20) | Ngưng Ấn (Cấp 2) | Quái bọc giáp đá, Cốt binh bắn tên sét | Thỏi Hợp Kim Tier 2, Đan Dược Ngưng Ấn |
| **Tier 3** | Hang tối sâu (Y < -30) | Lập Văn (Cấp 3) | Mini-Boss **Hư Không Đồ Tể (`void_stalker`)** | Mảnh Tinh Thể Không Gian, Thẻ Từ An Ninh Tầng 2 |
| **Tier 4** | Thảm họa Vết nứt đô thị | Dựng Vực (Cấp 4) | Đại Trùm **Hắc Hỏa Cự Xà (`flame_serpent`)** | Lõi Năng Lượng Rồng, Da Long Thú, Bản vẽ Kiếm Lửa |
| **Tier 5** | Đáy thế giới kề Bedrock | Thiên Biến / Pháp Tắc | **Chúa Tể Hỗn Mang Nguyên Thủy** | Thỏi Hỗn Mang Nguyên Thủy, Khuôn Đúc Cổ Tier 6 |

---

### 2. ĐỊA ĐIỂM TU LUYỆN NGUYÊN TỐ CHUYÊN BIỆT (DEDICATED CULTIVATION SITES)

Nhằm khuyến khích khám phá thế giới sandbox, thế giới xuất hiện các vùng đất linh khí tự nhiên mang lại hiệu quả tu tập vượt trội:
1. **Họng Phun Nham Thạch Núi Lửa (Volcanic Magma Vents):** Tầng Deepslate kề dung nham. Người chơi hệ Hỏa tu luyện tại đây nhận +150% tốc độ hồi Mana và tích lũy thụ động 3 EXP Hỏa hệ/giây.
2. **Khe Nứt Vực Sâu Đại Dương (Abyssal Ocean Trenches):** Độ sâu dưới đáy biển có các cột bọt khí nước lạnh. Người chơi hệ Thủy tu tập tại đây không tiêu hao dưỡng khí và tích lũy +200% EXP Thủy hệ.
3. **Đền Thờ Phong Nhãn Cổ (Skyward Shrine):** Nằm trên đỉnh núi tuyết cao nhất thế giới (Y > 200m). Nơi duy nhất giúp người chơi hệ Phong lĩnh hội kỹ năng lướt gió không trọng lực.
4. **Vườn Đại Thụ Cổ Sinh (Primeval Lush Grove):** Hang động rực rỡ hoa dạ quang. Người chơi hệ Mộc ngồi thiền định tại đây được hồi phục 100% máu mỗi 5 giây.

---

### 3. TỔ HỢP TRIAL CHAMBERS DỊ BIẾN 1.21.1 (CORRUPTED TRIAL CHAMBERS)

- **Vị Trí & Tích Hợp:** Nằm sâu dưới lớp Deepslate (Y: -20m đến -40m), kế thừa cấu trúc khối Tuff Bricks và Copper Grate của phiên bản 1.21.1.
- **Cơ Chế Ominous Dị Biến:**
  - Khối **Ominous Spawner** bị nhiễm Mạch Nguyên triệu hồi các biến thể cực nguy hiểm: *Cốt Binh Điện Cao Áp* bắn tên sấm sét và *Zombified Guard* cầm khiên chống bạo động.
  - Vượt qua toàn bộ phòng ngục sẽ nhận được **Chìa Khóa Hòm Trial Ominous** (`ominous_trial_vault_key`).
- **Phần Thưởng Độc Quyền Tại Hòm Báu (Vault):**
  - Thỏi Kim Loại Nặng Trial (`trial_heavy_ingot`).
  - Bản Vẽ Chế Tạo Lò Cảm Ứng (`blueprint_induction_smelter`).
  - Khuôn Đúc Cổ: Bộ Giáp Hỗn Mang (`ancient_mold_exosuit`).

---

### 4. TRẠM NGHIÊN CỨU NGẦM BỎ HOANG (DERELICT RESEARCH STATION)

- **Cấu Trúc 3 Tầng Khóa Từ Tính:**
  - *Tầng 1 (Kho Ngoại Vi):* Mở bằng **Thẻ Từ Tầng 1** (`security_keycard_lvl1`). Chứa Cuộn Dây Cáp, Bình Dung Môi và Lương Khô Dạ Quang.
  - *Tầng 2 (Phòng Thí Nghiệm Sinh Học):* Mở bằng **Thẻ Từ Tầng 2** (`security_keycard_lvl2`). Chứa Hũ Mẫu Cấy Ghép Mô Biến Dị (`mutated_tissue_sample_jar`) và các ghi chép nghiên cứu.
  - *Tầng 3 (Buồng Cách Ly Cực Nguy):* Mở bằng **Thẻ Từ Tầng 3** (`security_keycard_lvl3`). Nơi giam giữ Mẫu Bào Tử Sống (`live_pathogen_vial`) và Hộp Đen Nghiên Cứu (`research_black_box`).

---

### 5. TRỤ SỞ HỘI THỢ SĂN & TIỆM CẦM ĐỒ CHỢ ĐEN

- **Trụ Sở Hội Thợ Săn:** Tòa nhà bê tông kính hiện đại xuất hiện tại các ngôi làng lớn. Cung cấp **Cây ATM Ma Pháp Đô Thị**, Bảng Nhiệm Vụ Điện Tử, văn phòng Commander và sân huấn luyện có sẵn **Hình Nhân Luyện Võ Cường Hóa**.
- **Tiệm Cầm Đồ Chợ Đen The Veil:** Ẩn mình trong các con hẻm tối hoặc ga tàu điện ngầm ngập nước. Cần xuất trình **Đồng Xu Buôn Lậu** (`black_market_smuggler_coin`) để vào giao dịch các mặt hàng cấm (Thị thực giả, Huyết thanh tẩy tủy).


---

## 6. DANH MỤC CẤU TRÚC BỔ SUNG ĐỀ XUẤT

Phần này mở rộng danh mục cấu trúc cần có trong mod. Đây là đề xuất nội dung/worldgen; tần suất xuất hiện, kích thước schematic, loot table và điều kiện chính xác cần được cân bằng ở giai đoạn triển khai.

### 6.1. Cơ Sở Thức Tỉnh Cộng Hưởng (Elemental Awakening Institute)
- **Vị trí:** Thành phố lớn hoặc khu đô thị trung tâm.
- **Vai trò:** Dịch vụ thức tỉnh bổ sung; đặt Máy Cộng Hưởng Thức Tỉnh Nguyên Tố (`awakening_resonance_engine`).
- **Thành phần:** Sảnh tiếp nhận, phòng kiểm tra định danh, buồng máy thức tỉnh, kho vật liệu có bảo vệ và khu chờ.
- **Gameplay:** Người chơi trả ₳ và vật liệu để thử thức tỉnh thêm hệ; máy kiểm tra giới hạn 5 hệ và ngăn cấp trùng.
- **Worldgen:** Ưu tiên sinh cùng cụm với Trụ Sở Hội Thợ Săn; có thể là một tòa nhà phụ riêng.

### 6.2. Đài Quan Trắc Bão Tố (Stormwatch Observatory)
- **Biome:** Đỉnh núi, vùng cao nguyên thường có giông bão.
- **Vai trò:** Điểm khám phá và tu luyện Lôi; chứa thiết bị thu sét, dữ liệu nghiên cứu và vật liệu dẫn điện.
- **Thử thách:** Quái Lôi tuần tra, nguồn điện quá tải và các khu vực phơi nhiễm sét.

### 6.3. Mỏ Cộng Hưởng Địa Mạch (Geode Resonance Mine)
- **Biome:** Hang động sâu, khu vực Deepslate.
- **Vai trò:** Khai thác tinh thể và quặng liên quan đến Thổ/Kim; kết nối gameplay đào mỏ với chế tạo Magitech.
- **Thử thách:** Sập hầm, bẫy địa chấn và quái bọc giáp.

### 6.4. Thánh Điện Băng Vỡ (Shattered Cryo Sanctum)
- **Biome:** Frozen Peaks / Jagged Peaks hoặc biome băng giá tương ứng.
- **Vai trò:** Dungeon nhỏ cho Băng; có phòng đóng băng, cầu trượt băng và lõi nhiệt bất ổn.
- **Thử thách:** Bề mặt trơn, vùng lạnh, sinh vật băng và mini encounter.

### 6.5. Trạm Thu Thập Dữ Liệu Âm Vang (Echo Survey Station)
- **Biome:** Deep Dark hoặc hang Deepslate gần Sculk.
- **Vai trò:** Khám phá hệ Âm Thanh; chứa thiết bị sonar, nhật ký khảo sát và cơ chế âm thanh.
- **Thử thách:** Báo động âm thanh, Warden/Sculk và hành lang cần di chuyển lén.

### 6.6. Trạm Tiếp Tế Vết Nứt (Rift Outpost)
- **Vị trí:** Vành đai quanh các Rift Tier 2–4.
- **Vai trò:** Điểm nghỉ có rủi ro, kho tiếp tế, bảng nhiệm vụ nhỏ và dấu vết của các đội thám hiểm trước.
- **Thử thách:** Bị quái dị biến bao vây theo đợt; loot có giới hạn và không thay thế phần thưởng Rift chính.

### 6.7. Ga Metro Bị Phong Tỏa (Sealed Metro Station)
- **Vị trí:** Dưới khu đô thị hoặc rìa thành phố.
- **Vai trò:** Kết nối lore hiện đại/cosmic horror, lối vào chợ đen hoặc trạm nghiên cứu phụ.
- **Thử thách:** Hệ thống điện chập chờn, cửa an ninh, đường hầm ngập nước và dị thể.

### 6.8. Quy Tắc Phân Tách Biome và Structure
- Biome quyết định khí hậu, địa hình, thảm thực vật, màu nước/bầu trời, quần thể sinh vật và điều kiện môi trường.
- Structure là công trình đặt trong biome, có bố cục, loot, NPC/máy móc, encounter và gameplay riêng.
- Không gắn cứng một hệ nguyên tố với một biome duy nhất; một hệ có thể có nhiều điểm tu luyện ở các biome khác nhau.
- Danh mục biome chi tiết được quản lý riêng tại `10_BIOMES_CATALOG.md`.
