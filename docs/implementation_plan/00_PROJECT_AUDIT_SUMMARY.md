# ARCANA WORLD — TÓM TẮT KIỂM TOÁN TOÀN DIỆN DỰ ÁN (00_PROJECT_AUDIT_SUMMARY)
**Phiên bản kế hoạch:** 1.0.0 — Pre-Implementation Audit Baseline  
**Đối chiếu với Nguồn Yêu Cầu Chính Thức (SSOT):** `docs/integrated_rework/` (`v2.2.0 — IMPLEMENTATION READY BASELINE`)  
**Môi trường kỹ thuật hiện tại:** Minecraft Java Edition `1.21.1` · Yarn `1.21.1+build.3` · Fabric Loader `0.16.5` · Fabric API `0.116.17+1.21.1` · Fabric Loom `1.7.4` · Java `21`  
**Trạng thái giai đoạn:** `PLANNING ONLY — CHƯA SỬA CODE / CHƯA XÓA FILE / CHƯA TẠO ASSET MỚI`

---

## 1. TỔNG QUAN TRẠNG THÁI THỰC TẾ CỦA REPOSITORY (`d:\rpg-mod`)

Qua kiểm toán toàn diện từng file trong repository (`src/`, `assets/`, `tools/`, `docs/`, cấu hình Gradle), dự án **Arcana World** hiện đang ở trạng thái **Foundation Prototype của thế hệ thiết kế cũ (v0/v1.0)** — tức là đã có khung khởi chạy Fabric 1.21.1, một số công cụ dựng VFX 3D rất tốt cho hệ Hỏa/Thủy và một kho tài nguyên 2D/3D lớn, nhưng **kiến trúc gameplay trong code đang lệch nghiêm trọng so với bộ đặc tả chính thức `docs/integrated_rework/` (`v2.2.0`)**.

### 1.1. Thống Kê Định Lượng Toàn Bộ Repository Hiện Tại

| Thành Phần Trong Repository | Số Lượng Thực Tế Hiện Có | Yêu Cầu Trong Đặc Tả `v2.2.0` (`integrated_rework/`) | Đánh Giá Khoảng Cách (Gap Analysis) |
| :--- | :---: | :---: | :--- |
| **File mã nguồn Java hoạt động (`src/`)** | **38 file `.java`** (`26` main, `12` client, `2` test — tổng ~10.300 dòng code) | 14 packages phân tách trách nhiệm rõ ràng (`SYSTEM_ARCHITECTURE.md` Mục 3.1) | Đang tập trung vào 2 class khổng lồ: `ArcanaServerState.java` (`1.849 dòng`) và `FireClientVfxRenderer.java` (`4.117 dòng`). |
| **File sao lưu rác (`.bak` / `.v1.bak`) trong `src/`** | **9 file** (`5` file `.java.bak` + `4` file `.png.bak` = `682 KB`) | **0 file `.bak`** trong cây mã nguồn và JAR | Cần dọn dẹp để không đóng gói rác vào file `.jar` của mod. |
| **Hệ Ma Pháp (`MagicSchoolRegistry`)** | **28 hệ** (còn 13 hệ cũ đã hủy; thiếu `gravity` & `chrono`; sai ID `space`, `ancestral_blood`) | **17 Hệ Ma Pháp** (`IMP-002`, `IMP-004`) | **Xung đột kiến trúc nghiêm trọng** — phải rút gọn và chuẩn hóa về đúng 17 hệ. |
| **Kỹ Năng Chủ Động (`SkillRegistry`)** | **49 kỹ năng** (`24` Hỏa + `24` Thủy + `1` Thổ `stone_spike`; 15 hệ còn lại = `0`) | **68 Kỹ Năng Chủ Động** (`4 kỹ năng / hệ × 17 hệ`) | **Xung đột nghiêm trọng** — Hỏa và Thủy đang có 24 skill/hệ thay vì 4 skill/hệ chuẩn. |
| **Nội Tại Ma Pháp (`ArcanaPassiveHandler`)** | **0 Nội tại** (Đang dùng thanh `Heat 0..100` cho Hỏa và `Flow 0..100` cho Thủy) | **17 Nội Tại thuộc 4 Kiến trúc (`Type A, B, C, D`)** (`IMP-001`..`005`) | **Chưa triển khai (`0%`) + Xung đột trực tiếp** (`IMP-001` cấm dùng Heat Meter cho hệ Hỏa). |
| **Công Thức Sát Thương Kỹ Năng** | Nhân sát thương và bán kính AoE theo bậc Tier (`FireBalance`: `1.5x..3.0x` Dmg, `2.0x..5.0x` Radius) | **Role-Based Damage (`1.00x` Tier Multiplier)** (`IMP-006`) | **Vi phạm trực tiếp quy tắc khóa `IMP-006`** (`FireBalance.java` bắt buộc phải loại bỏ). |
| **Hệ Thống Tiến Trình & Tu Luyện** | **1 trục duy nhất:** 8 cảnh giới Tiên Hiệp (`realmIndex 0..7`), bấm nút GUI cộng `+15% Qi` tốn 20 Mana | **3 Trục Độc Lập:** `Core Realm 1–6`, `Elemental Realm 1–4`, `School Mastery 1–1000` + 4 phương thức chống AFK | **Xung đột triết lý cốt lõi** (Code cũ cho phép đứng yên mở GUI bấm nút lên cấp miễn phí). |
| **Kinh Tế Mana & Cứu Mạng Nguyên Tử** | Hồi `1% Max Mana` mỗi `60 giây` (`1200 ticks`); không tách Combat/OOC; không có trần giảm Mana | Hồi mỗi giây theo `Core Realm` (`OOC 1.5..15/s` vs `Combat 0.5..6/s`), `Cap -40%`, `OOC +150%`, Bão hòa `30.0s`, Cứu mạng 4 bước | **Chưa triển khai đúng đặc tả (`< 10%`)**. |
| **Danh Mục Vật Phẩm (`ArcanaItemRegistry`)** | **104 Items** (đều khởi tạo là `new Item(Settings.maxCount(64))` rỗng, không có bất kỳ cơ chế nào) | **216 Vật Phẩm Quy Chuẩn (`001`–`216`)** có phân lớp Vũ khí, Công cụ, Giáp, Đan dược, Mô-đun | **Thiếu 112 Items**; 104 Items đã đăng ký mới chỉ là vỏ tên và icon, chưa có hành vi gameplay. |
| **Vũ Khí (`28`), Công Cụ (`17`), Giáp (`10`), Enchant (`35`)** | 16 vũ khí, 10 công cụ, 10 mảnh giáp đăng ký dạng `Item` thường (`maxCount(64)`, không cầm/mặc/đánh được); `0` Enchant | **28 Vũ khí (10 Archetypes)**, **17 Công cụ (giới hạn block/Claim)**, **10 Bộ giáp**, **38 Phụ gia Magitech** & `eternal_temper` | **Chưa có logic chiến đấu/khai thác/rèn đúc (`0%` logic)**; thêm lỗi hiển thị cầm nắm trên cả 2D và 3D. |
| **Khối Máy Móc Magitech (`ArcanaMachineRegistry`)** | **6 khối tĩnh** (`new Block(...)`, không có `BlockEntity`, không có GUI, sai 2 ID `arcana_induction_smelter` & `hydraulic_crystal_densifier`) | **19 Khối Chức Năng & Máy Móc** (Máy trạng thái 8 bước, Sided Inventory, **5 Mô-đun nâng cấp**, Pylon `24m/16m`, Sprinkler cục bộ) | **Thiếu 13 khối**; 6 khối hiện có chưa có `BlockEntity` và đang lệch 2 Registry ID so với File `05`/`06`. |
| **Quái Vật, World Boss 3 Phase & Linh Thú** | **0 Entity** trong code Java (có 4 model 3D trong `assets/texture/3d/` chưa gắn vào code) | **12 Thực thể:** 6 Quái tinh anh, 1 Mini-Boss, 2 World Boss 3-Phase, **3 Linh Thú (`1.35x` Song Thú)** | **Chưa triển khai trong code (`0%`)**. |
| **Nghề Nghiệp, Giao Diện NPC 3-Tab & Phe Phái** | **0 Nghề nghiệp, 0 Perk, 0 NPC, 0 Nhiệm vụ, 0 Tiền tệ ₳** | **4 Đại nghề (36 Perks Lv 1–100)**, **NPC 3-Tab nguyên tử**, **4 Phe phái (`Standing -1000..+3000`)** & Quest Framework | **Chưa triển khai trong code (`0%`)**. |
| **Quần Xã, Cấu Trúc, Vết Nứt & Boss Arena** | Chỉ có **5 file JSON quặng cơ bản** (với đường dẫn `loot_tables` và `tags/blocks` bị sai chuẩn 1.21.1!) | **8 Biome dị biến (`<=12%`) + 1 Arena Biome**, **Dimension `arcanaworld:rift_arena`**, **14 Structures**, **Rift T1–T5**, **7 Quặng** | **Chưa triển khai Biomes/Structures/Dimension (`< 5%`)**; 5 quặng hiện có bị lỗi đường dẫn datapack 1.21.1 nên đào không rơi đồ! |

---

## 2. PHÂN NHÓM CÁC HỆ THỐNG THEO MỨC ĐỘ TỒN TẠI TRONG CODE

### 2.1. Các Hệ Thống Đã Tồn Tại Và Có Giá Trị Tái Sử Dụng Cao
1. **Hệ thống Toán học Hình học & Raycast Server (`SkillGeometry.java`, `FireSkillSupport.java`, `CastTargetContext.java`):**
   - Đã xử lý tốt việc chụp ngữ cảnh mục tiêu tại thời điểm cast (`CastTargetContext`), kiểm tra vector hữu hạn (`finite`), kiểm tra chunk đã tải (`world.isChunkLoaded`), tính toán hình cầu chuẩn (`inSphere`), hình nón 3D có giới hạn góc đứng (`inCone`), lướt có bước qua bậc thang `0.6m` (`dash`) và sắp xếp mục tiêu theo khoảng cách.
2. **Hệ thống Dựng Hình Học VFX 3D & Parser Blockbench (`FireClientVfxRenderer.java`, `WaterClientVfxRenderer.java`, `FlameSerpentBbModel.java`):**
   - Đã xây dựng hoàn chỉnh 7 hàm vẽ lưới 3D thủ tục (`drawGroundDecal`, `draw3DTorusRing`, `draw3DOrientedTorusRing`, `draw3DSphere`, `draw3DTaperedTube`, `drawVerticalCylinder`, `draw3DVoxelBox`) và bộ đọc trực tiếp file `.bbmodel` có hoạt ảnh xương (`FlameSerpentBbModel` đọc `flame_serpent_projectile.bbmodel` 242 khối, 61 nhóm xương, 4 animations).
   - Đây là nền tảng cực kỳ giá trị để tách thành thư viện VFX dùng chung cho cả 68 kỹ năng và Telegraph Decal của Boss (`s2c_boss_telegraph_decal`).
3. **Bộ Công Cụ Vẽ UI/HUD & Chặn Xung Đột Phím (`ArcanaUiTheme.java`, `SkillBarRenderer.java`, `SkillInputHandler.java`, `MinecraftClientInputMixin.java`):**
   - Bộ khung vẽ cửa sổ RPG, thanh cuộn, huy hiệu, cơ chế giữ phím xem trước vùng AoE (`Hold-to-Preview & Release-to-Cast`) và Mixin chặn phím `Q` vứt đồ khi đang gán kỹ năng hoạt động rất tốt.

### 2.2. Các Hệ Thống Đã Triển Khai Một Phần Nhưng Sai Lệch Thiết Kế (Cần Refactor / Replace)
1. **Quản lý Trạng thái Server (`ArcanaServerState.java` — 1.849 dòng):**
   - Đang viết theo kiểu "God Class" chứa 16 `static Map<UUID, ...>`, trộn lẫn logic của 24 kỹ năng Hỏa cũ, 24 kỹ năng Thủy cũ, thanh `Heat`, thanh `Flow`, hồi Mana `1%/60s` và tu luyện bấm nút. Bắt buộc phải tách thành các Manager chuyên biệt theo `SYSTEM_ARCHITECTURE.md`.
2. **Danh mục Trường phái & Kỹ năng (`MagicSchoolRegistry.java`, `SkillRegistry.java`, `FireBalance.java`):**
   - Đang đăng ký 28 hệ và 49 kỹ năng (24 Hỏa + 24 Thủy + 1 Thổ) kèm hệ số nhân Tier `1.5x..3.0x` trong `FireBalance.java` và phá hủy địa hình thật trong `FireBlockInteractionPolicy.java`. Cần thay thế bằng 17 hệ, 68 kỹ năng chuẩn Role-Based (`1.0x` Tier Multiplier) và `TemporaryBlockEntity`.
3. **Màn hình GUI (`ArcanaHubScreen.java`) & HUD (`ManaHudRenderer.java`):**
   - Đang hiển thị 8 cảnh giới Tiên Hiệp cũ, nút bấm `Meditate (+15% Qi)` miễn phí và thanh `Heat / Flow`. Cần cập nhật để hiển thị 3 Trục Tiến Trình (`Core Realm 1–6`, `Elemental Realm 1–4`, `Mastery 1–1000`), `17 Passives` (Stance/Charge/ICD) và Vòng Chọn Hệ (`Radial Wheel`).
4. **Đăng ký Vật phẩm, Quặng & Máy móc (`ArcanaItemRegistry.java`, `ArcanaOreRegistry.java`, `ArcanaMachineRegistry.java`):**
   - Mới đăng ký 104/216 items dưới dạng `new Item()` trơn, 5/7 loại quặng và 6/19 khối máy móc dưới dạng `new Block()` trơn.

### 2.3. Các Hệ Thống Hoàn Toàn Chưa Có Trong Code (`0%` Implementation)
1. **17 Nội Tại Ma Pháp theo 4 Kiến trúc (`Type A, B, C, D`) & Vòng đời 5 trạng thái (`ArcanaPassiveHandler`)**.
2. **Vòng Chọn Hệ (`Elemental Radial Wheel`) & Cơ chế Thức Tỉnh Đa Hệ (`1–5 hệ`)**.
3. **11 Hiệu ứng Trạng thái (`StatusEffect`) & 6 Phản ứng Nguyên tố (`Elemental Reactions` — ICD `3.0s`)**.
4. **Khối Địa hình Tạm thời (`TemporaryBlockEntity` — tự hoàn nguyên sau `5.0s`)**.
5. **Hệ thống Chiến đấu 28 Vũ khí theo 10 Archetypes, 17 Công cụ sinh tồn (giới hạn block/Claim) & 10 Bộ giáp**.
6. **Hệ thống Enchant Hybrid (38 Phụ gia Magitech thuộc 7 nhóm, `eternal_temper`, QTE `magitech_anvil`)**.
7. **Máy trạng thái 8 bước của 19 Khối Máy móc Magitech, 5 Mô-đun nâng cấp, mạng Pylon `24m/16m` & `magitech_sprinkler` cục bộ (`16 cây/100 ticks`)**.
8. **Chuỗi Ưu tiên Cứu mạng Nguyên tử 4 bước (`LifesavingPriorityResolver`) & Cửa sổ Bão hòa Viên nén Mana `30.0s`**.
9. **Toàn bộ 12 Thực thể (6 Quái tinh anh, 1 Mini-Boss, 2 World Boss 3-Phase, 3 Linh Thú `Spirit Beast` & Chế Độ Song Thú `1.35x`)**.
10. **4 Đại Nghề Đô Thị (36 Perks Lv 1–100), Giao diện NPC 3-Tab nguyên tử, Hệ thống Tiền tệ `₳` & Danh tiếng 4 Phe phái**.
11. **8 Quần xã Dị biến Overworld (`<= 12%` Multi-Noise), Chiều không gian `arcanaworld:rift_arena` (`arcanaworld:rift_arena_biome`), 14 Cấu trúc/Dungeon & Cổng Vết Nứt T1–T5**.

---

## 3. CÁC VẤN ĐỀ KỸ THUẬT NGHIÊM TRỌNG ĐÃ PHÁT HIỆN TRONG QUÁ TRÌNH AUDIT

1. **Lỗi Đường Dẫn Data Pack Minecraft 1.21.1 (`loot_tables` và `tags/blocks`):**
   - Trong `src/main/resources/data/`, thư mục đang đặt tên là `arcanaworld/loot_tables/blocks/*.json` và `minecraft/tags/blocks/mineable/pickaxe.json` (chuẩn cũ của 1.20.x).
   - Từ Minecraft 1.21 (Pack Format 48), Mojang đã đổi tên thư mục sang số ít: **`loot_table/blocks/`** và **`tags/block/mineable/pickaxe.json`**. Do đó hiện tại đào cả 5 loại quặng trong game đều **không nhận diện tag cuốc và không rơi ra vật phẩm nào**!
2. **Lỗi Vị Trí Cầm Vũ Khí & Công Cụ (2D `generated` vs `handheld` & Lệch Tâm Model 3D):**
   - **Trên 24 vũ khí/công cụ 2D:** Toàn bộ file `models/item/*.json` của kiếm, đại kiếm, thương, lưỡi hái, trượng, súng, xẻng, cuốc... đều đang khai báo `"parent": "minecraft:item/generated"` thay vì `"minecraft:item/handheld"`. Khi cầm ở góc nhìn thứ nhất và thứ ba, vũ khí bị nằm ngang phẳng như một tấm bìa thay vì cầm theo chuôi.
   - **Trên 4 vũ khí/công cụ 3D đang kích hoạt (`botanical_axe`, `ember_pickaxe`, `flamebound_sword`, `plasma_energy_revolver`):** Các model trong `models/item/blockbench/*.json` được dựng xoay quanh gốc `[0, 0, 8]` và tràn sang tọa độ âm (`[-16, -16]` đến `[18, 21]`), nhưng lại gắn khối `display` chuẩn của `item/handheld` (vốn xoay quanh tâm `[8, 8, 8]` với `scale: 1.0`). Hậu quả là cán vũ khí bị lệch hẳn ra sau cổ tay người chơi và tràn mất góc dưới-trái trong ô túi đồ GUI. Riêng `flamebound_sword` đang dùng nhầm bảng màu xanh băng của `fantasy_sword`, còn `plasma_energy_revolver` bị xoay nghiêng `55°` như tư thế cầm kiếm.
   - **Trên 7 model 3D công cụ/vũ khí khác trong `assets/texture/3d/`:** Đã dựng xong file `.bbmodel` (như `Abyssal_Deep_Fishing_Rod`, `Bloom_Harvesting_Shears`, `Gale_Razor_Chakram`, `Hydrated_Cultivator_Hoe`, `Spatial_Excavator_Pickaxe`, `Terran_3x3_Earth_Shovel`, `Ember_Auto_Smelt_Pickaxe`), nhưng lưu ở định dạng `free` / `.geo.json` mà chưa xuất sang Java Item Model và chưa có `display` transform.
3. **Lỗi Model 3D Của 6 Máy Móc Magitech (`models/block/*.json`):**
   - Cả 6 máy đều thiếu `"parent": "minecraft:block/block"` và `"display"`, khiến vật phẩm máy trong túi đồ to gấp đôi ô chứa.
   - `arcana_induction_smelter.json` dựng quanh tâm `(0, y, 0)` (`[-8.28..8.28]`) thay vì `(8, y, 8)` (`[0..16]`), làm khối lò bị lệch nửa ô khi đặt ra thế giới.
   - 5 máy cao 2 blocks (`Y: 0..32`) nhưng chỉ đăng ký như 1 khối đơn chưa có `VoxelShape` 2 tầng và thiếu `.nonOpaque()`, gây lỗi nhìn xuyên thấu (X-ray) mặt đất bên dưới.
4. **Lỗi Texture Dung Lượng Khổng Lồ, Mất Kênh Trong Suốt (Opaque RGB24) & Rác Trong JAR:**
   - 5 file ảnh quặng thô `textures/item/raw_*.png` là ảnh chụp JPEG `1024×1024 RGB24` (nền đặc không trong suốt, nặng `254–423 KB/file`) được đổi đuôi sang `.png`.
   - 3 icon hệ ma pháp (`earth.png`, `plant.png`, `wind.png`) bị mất kênh Alpha (`Format24bppRgb`, hiện ô vuông nền đen/màu đặc).
   - 2 texture VFX hệ Thủy (`water_formation_runes.png` `1254×1254` nặng `2.24 MB` và `water_ribbon.png` `2172×724` nặng `1.08 MB`) cùng 3 file GUI nháp không dùng (`mana-bar.png` `1.30 MB`, `mana-icon.png` `1.95 MB`, `skill-frame-system.png` `174 KB`) và 9 file `.bak` đang nằm ngay trong `src/main/resources/`, làm phình file `.jar` thêm hơn **8.5 MB** không cần thiết.

---

## 4. ĐÁNH GIÁ MỨC ĐỘ SẴN SÀNG TRIỂN KHAI (IMPLEMENTATION READINESS ASSESSMENT)

- **Về mặt Tài liệu Đặc tả (`docs/integrated_rework/` v2.2.0):** **Đạt `100% SPEC_READY & STATIC_VALIDATED`** — Toàn bộ 16 tài liệu, 6 JSON Schemas và script kiểm chứng đã đồng bộ tuyệt đối, không còn mâu thuẫn nội bộ.
- **Về mặt Hạ tầng Build (`Gradle / Java 21 / Fabric 1.21.1`):** **Đạt `90% READY`** — Cấu hình `splitEnvironmentSourceSets()` và JUnit 5 đã chạy tốt; chỉ cần bổ sung cấu hình Fabric Data Generation và dọn các file `.bak`.
- **Về mặt Kiến trúc Code (`src/`):** **Đạt `25% READY`** — Có thể giữ lại bộ khung toán học hình học (`SkillGeometry`, `FireSkillSupport`, `CastTargetContext`), trình đọc model 3D (`FlameSerpentBbModel`), các hàm dựng khối 3D VFX và bộ vẽ khung UI (`ArcanaUiTheme`), nhưng **bắt buộc phải tái cấu trúc hoàn toàn tầng Server State, Progression, Mana, Magic Schools (17 hệ / 68 kỹ năng / 17 nội tại) và viết mới các hệ thống Vũ khí Archetype, Enchant, Máy móc, Linh Thú, Nghề nghiệp và Worldgen**.
- **Về mặt Tài nguyên (`assets/` & `src/main/resources/`):** **Đạt `35% READY`** — Có sẵn 30 texture VFX Hỏa chuẩn pixel-art, 4 texture HUD chuẩn, 6 model 3D máy móc, 11 model 3D vũ khí/công cụ, 4 model 3D thực thể, 1 model 3D Hỏa Xà và 2 bộ giáp 3D, nhưng cần chuẩn hóa lại tọa độ gốc `[8,8,8]`, bảng `display` transform cầm tay, sửa lỗi nền đặc `RGB24` và vẽ mới các icon `64×64` blocky pixel-art còn thiếu.
