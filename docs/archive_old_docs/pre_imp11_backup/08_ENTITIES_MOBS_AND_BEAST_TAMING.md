# ARCANA WORLD — HỆ THỐNG QUÁI VẬT, TRÙM THẾ GIỚI & THUẦN HÓA LINH THÚ (ENTITIES & MOBS)
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Chuẩn thiết kế:** Blueprint Restructuring Version 1.0

---

## 1. PHÂN CẤP THỰC THỂ & QUY CHUẨN KHÁNG TÍNH (RESISTANCE PROFILES)

Quái vật trong Arcana World được trang bị AI chiến thuật nâng cao, hệ thống kháng tính nguyên tố rõ ràng và cơ chế chống khống chế liên tục:

```
┌────────────────────────────────────────────────────────────────────────┐
│                   HỆ THỐNG QUY CHUẨN KHÁNG TÍNH & CC                   │
│                                                                        │
│ • Kháng Vật Lý (Physical Armor): Giảm từ 10% đến 40% sát thương thường.│
│ • Tương Khắc Nguyên Tố (Elemental Affinities):                         │
│   - Quái hệ Hỏa: Kháng 80% sát thương Hỏa, nhưng yếu 150% trước Thủy.  │
│   - Quái hệ Thủy: Kháng 80% sát thương Thủy, nhưng yếu 150% trước Lôi. │
│   - Quái hệ Undead: Miễn nhiễm độc, nhưng yếu 200% trước Thánh Quang.  │
│                                                                        │
│ • Quy Tắc Kháng Khống Chế Liên Tục Của Boss (Diminishing CC Returns):  │
│   - Lần 1: Nhận 100% thời gian choáng.                                │
│   - Lần 2 trong vòng 10s: Nhận 50% thời gian choáng.                   │
│   - Lần 3 trở đi: Miễn nhiễm hoàn toàn hiệu ứng choáng trong 10 giây!  │
└────────────────────────────────────────────────────────────────────────┘
```

---

## 2. CHI TIẾT CÁC THỰC THỂ NGUY HIỂM TIÊU BIỂU

---

### 1. QUÁI VẬT TINH ANH (ELITE MUTANTS)

#### Zombie Hỏa Thạch — `arcanaworld:ember_zombie`
- **Chỉ Số:** Máu: 35 Tim. Giáp: 6 điểm. Kháng Hỏa 100%. Yếu trước Thủy (+50% damage).
- **Kỹ Năng & Chiến Thuật:** Đòn cào gây bỏng 3 giây; khi máu dưới 25% sẽ phát điên tăng 50% tốc chạy và tự phát nổ sau 3 giây.
- **Liên Kết Tu Luyện:** Hạ gục mang lại 25 EXP Tu Luyện Hỏa Hệ.
- **Rơi Đồ:** Mảnh Hỏa Thạch Thô (`raw_ember`), Than Linh Hồn Ma Hóa (`soul_cinder_coal`).

#### Cốt Binh Điện Cao Áp — `arcanaworld:storm_skeleton`
- **Chỉ Số:** Máu: 30 Tim. Tốc đánh: 1.2 mũi tên/giây.
- **Kỹ Năng & Chiến Thuật:** Bắn tên sấm sét gây giật lan sang đồng minh đứng gần; khi bị tiếp cận cận chiến sẽ xả xung điện EMP hất văng người chơi ra xa 4 khối.
- **Liên Kết Tu Luyện:** Hạ gục mang lại 30 EXP Tu Luyện Lôi Hệ.
- **Rơi Đồ:** Tinh Thể Lôi Thô (`raw_storm_crystal`), Dây Cáp Dẫn Ma (`arcane_conductive_wire`).

#### Nhện Gai Axit Độc — `arcanaworld:caustic_spider`
- **Chỉ Số:** Máu: 28 Tim. Leo tường cực nhanh.
- **Kỹ Năng & Chiến Thuật:** Bắn bọt axit làm giảm 20% giáp của người chơi và giăng mạng nhện độc làm chậm 60%.
- **Liên Kết Tu Luyện:** Hạ gục mang lại 25 EXP Tu Luyện Độc Hệ.
- **Rơi Đồ:** Búi Bào Tử Mộc Thô (`raw_verdant`), Độc Dược Bào Tử Ăn Mòn (`caustic_mushroom_extract`).

---

### 2. MINI-BOSS VẾT NỨT (RIFT MINI-BOSSES)

#### Hư Không Đồ Tể — `arcanaworld:void_stalker`
- **Vị Trí:** Xuất hiện tại tâm chấn Vết Nứt Cấp 3 và phòng thí nghiệm ngầm tầng 3.
- **Chỉ Số:** Máu: 220 Tim. Giáp: 12 điểm. Kháng 60% sát thương đạn đạo và mũi tên.
- **Bộ Kỹ Năng Chiến Đấu:**
  - *Hư Không Thiểm Bộ:* Dịch chuyển tức thời ra sau lưng người chơi chém 2 nhát dao bóng tối (mỗi nhát 8 sát thương).
  - *Lỗ Đen Vi Mô:* Ném quả cầu trọng lực hút toàn bộ người chơi về một điểm rồi dậm đất tạo sóng nổ.
- **Liên Kết Tu Luyện:** Tiêu diệt mang lại 150 EXP Không Gian Hệ và là điều kiện bắt buộc để mở khóa đột phá Cảnh Giới Cấp 5.
- **Phần Thưởng:** Mảnh Tinh Thể Không Gian (`spatial_crystal_shard`), Thẻ Từ Tầng 2 (`security_keycard_lvl2`).

---

### 3. ĐẠI TRÙM THẾ GIỚI (WORLD BOSSES)

#### Hắc Hỏa Cự Xà — `arcanaworld:flame_serpent_sovereign`
- **Mô Hình Độc Quyền:** Sử dụng mô hình **Blockbench 3D Flame Serpent** dài 16 đốt chuyển động uốn lượn mượt mà cùng hiệu ứng hạt than hồng.
- **Vị Trí:** Vết Nứt Cấp 4 (Bầu trời chuyển sang màu đỏ tím sẫm).
- **Chỉ Số:** Máu: 550 Tim. Giáp: 15 điểm. Miễn nhiễm 100% lửa và dung nham. Yếu trước Thủy (+40% damage) và Băng.
- **Benchmark DPS:** Gây trung bình 18 – 25 sát thương/giây nếu người chơi không chủ động né tránh.
- **3 Giai Đoạn Chiến Đấu (3 Combat Phases):**
  - **Phase 1 (100% - 70% Máu):** Uốn lượn trên không, lao bổ xuống húc người chơi và phun luồng lửa hình nón dài 14 khối.
  - **Phase 2 (70% - 30% Máu):** Cự Xà chui xuống đất, triệu hồi 8 cột lửa trồi lên từ sàn nhà truy đuổi người chơi (Ground Eruption). Đồng thời gọi 4 Hỏa Xà con quấy rối.
  - **Phase 3 (Dưới 30% Máu — Cuồng Bạo):** Bay vút lên mây triệu hồi mưa thiên thạch đỏ trút xuống liên tục (Skyfall). Thân hình bốc cháy Lam Hỏa, tốc độ lao bổ tăng gấp đôi.
- **Chiến Lợi Phẩm Thần Thoại:**
  - Da Long Thú Tổng Hợp (`synthetic_dragon_leather` — Phụ gia rèn Enchant Bất Hoại).
  - Bản Vẽ Rèn Đúc Kiếm Lửa Rực Cháy (`flamebound_sword`).
  - Thỏi Hỏa Thép và Thỏi Kim Loại Nặng Trial.

---

## 3. HỆ THỐNG THUẦN HÓA, TRANG BỊ & TIẾN HÓA LINH THÚ (BEAST ENGINE)

Linh thú đồng hành là trợ thủ sinh tồn và chiến đấu đắc lực, nhưng được cân bằng để **không biến thành công cụ tiêu diệt Boss tự động**:

```
┌─────────────────────────┐     ┌─────────────────────────┐     ┌─────────────────────────┐
│     BƯỚC 1: BẮT THÚ     │     │    BƯỚC 2: TRANG BỊ     │     │   BƯỚC 3: TIẾN HÓA      │
│  (Astral Tethering)     │ ──> │   (Beast Gear & Feed)   │ ──> │ (Catalyst Evolution)    │
│ • Hạ máu thú < 25%      │     │ • Gắn Vòng Cổ Trị Liệu  │     │ • Uống Beast Catalyst   │
│ • Quăng Dây Thừng Tinh  │     │ • Mặc Giáp Trận Titanium│     │ • Mọc thêm cánh/sừng    │
│ • Thu vào Viên Nang Kén │     │ • Cho ăn Lương Thực Thú │     │ • Tăng 50% máu và dps   │
└─────────────────────────┘     └─────────────────────────┘     └─────────────────────────┘
```

### 3.1. Quy Trình Thuần Hóa Bằng Dây Thừng Tinh Giới
1. Rút máu dị thú hoang dã xuống dưới **25% Máu tối đa**.
2. Cầm **Dây Thừng Khế Ước Tinh Giới** (`astral_taming_tether`) bấm giữ chuột phải vào dị thú trong 2.5 giây.
3. Thuần hóa thành công chuyển thú vào **Viên Nang Thu Hồi Linh Thú** (`beast_capsule_storage`) bỏ túi. Ném ra để gọi thú, bấm Shift + Chuột Phải để thu hồi.

### 3.2. Trang Bị Cân Bằng Cho Linh Thú (Beast Gear)
- `armored_beast_barding` — Giáp Trận Hợp Kim Cho Thú: Tăng +8 điểm giáp và giảm 30% sát thương nổ.
- `healing_totem_collar` — Vòng Cổ Hào Quang Trị Liệu: Phát hào quang hồi 1 Tim máu mỗi 4s cho thú và chủ nhân kề bên.
- `undead_phylactery_collar` — Vòng Cổ Hắc Hóa Vu Yêu: Khi thú tử trận, hóa thành dạng linh hồn bất tử trong 10s tiếp tục cắn xé trước khi tự động rút vào kén ngủ đông.
- `venom_fang_capsule` — Bọc Nanh Tẩm Độc: Đòn cắn làm giảm 15% giáp của đối thủ trong 4 giây.

### 3.3. Thức Ăn & Tiến Hóa Cấp Cao
- Nuôi dưỡng hàng ngày bằng **Linh Thú Dưỡng Huyết Đan** (`spirit_beast_feed`), **Cỏ Ngọt Tẩm Linh Khí** (`herbivore_mana_hay`) hoặc **Canh Thịt Dị Thú Hầm** (`predator_meat_stew`).
- Khi thú đạt Cấp 50 (Max cấp cơ bản), cho uống **Chất Xúc Tác Tiến Hóa Linh Thú** (`beast_evolution_catalyst`): Thú cưng tiến hóa ngoại hình (mọc thêm cánh bay hoặc sừng lôi), tăng **+50% Máu và +40% Sát thương đòn đánh**.
