# ARCANA WORLD — DANH MỤC QUẦN XÃ, THUẬT TOÁN MULTI-NOISE <=12%, ĐỊA CHẤT QUẶNG & MÔI TRƯỜNG THẾ GIỚI (10_BIOMES_CATALOG)

> **OAD-R2-02 / Remake precedence — 2026-12-15:** Last Stand chỉ là shield sau nonfatal threshold crossing. Fatal chain: **Light → Phoenix → Vanilla Totem → Death**. Mô tả cũ có Last Stand trong chuỗi chí tử đã bị thay thế. Với remake, dùng TC-05 schema221/world mới và TC-04 protocol1; schema220/alias migration cũ chỉ là reference. Authority hiện hành: `docs/DEVELOPMENT_ROADMAP.md` và SSOT chuyên ngành; không khôi phục hợp đồng Remake đã xóa. Không coi báo cáo DOC/STATIC lịch sử là runtime acceptance.

## R1A — Owner Approved, 2026-12-15

Owner đã duyệt `OAD-R1A-01`..`08` trong `DESIGN_DECISION_LOG.md`; các quyết định này supersede những đoạn cũ trái nội dung tương ứng, kể cả đoạn đang mang nhãn LOCKED. Tham chiếu catalog bằng registry ID; số thứ tự chỉ phục vụ tra cứu. Đây là phê duyệt thiết kế/phạm vi, chưa phải runtime validation.

Phoenix30%/1bùa/ICDriêng900s; collar5blocks/15HPphút/nonstack; insurance500₳ (STARTING_VALUE), atomic once; dual-beastLv100/khác vai trò/1.35x; arenaALIVE/DOWNED/DEAD/OBSERVER với1revive3.5s/35%mana/40%HP; lifesaving3nguồn/200ticks grace/ICDriêng; LastStand shield riêng theo OAD-R2-02; taming2.5s/1.5s; phát triển world mới, giữ saves/aliases. Các policy phụ chưa duyệt vẫn TBD và không được mã hóa thành mặc định ẩn. Chi tiết và phạm vi chặn xem `docs/remake/TECHNICAL_CONTRACT.md` từ repository root.

> **R1A — 2026-12-15:** Baseline đang đối soát; nhãn LOCKED/DOC_PASS/STATIC_PASS lịch sử chưa chứng minh đã hết mâu thuẫn. Sổ đối soát hiện hành nằm tại đường dẫn từ repository root: `docs/remake/R1A_RECONCILIATION.md`. Các mục WAIT_OWNER chưa được phép trở thành hằng số hoặc hành vi triển khai.
**Phiên bản tài liệu:** 2.2.0 (`IMPLEMENTATION READY BASELINE` — `IMP-018`, Review P0–P2 Synchronized)  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Trạng thái Thiết kế (Design Status):** `LOCKED`  
**Trạng thái Thông số (Parameter Status):** `FINAL` (cho ID, trần cứng, quy tắc an toàn) · `STARTING_VALUE` (cho chỉ số cân bằng khởi điểm)  
**Trạng thái Triển khai (Implementation Status):** `SPEC_READY (DOC_VALIDATED / STATIC_VALIDATED — PENDING RUNTIME IMPLEMENTATION)`

---

## 1. MỤC ĐÍCH & PHẠM VI TÀI LIỆU (DOCUMENT PURPOSE & SCOPE)

- **Mục đích:** Đây là **Nguồn Dữ Liệu Chính Thức (SSOT)** định nghĩa hệ thống Quần Xã (Biomes) của Arcana World, bao gồm sự tích hợp vào các Biome gốc của Minecraft 1.21.1, **Thuật Toán Kiểm Soát Tỷ Lệ Thay Thế Multi-Noise $\le 12\%$ Diện Tích Thế Giới (Mục 9.4 File `11`)**, **8 Quần Xã Dị Biến Đặc Thù** (với đầy đủ 21 trường thông số kỹ thuật) và **1 Quần Xã Chiều Không Gian Đấu Trường (`arcanaworld:rift_arena_biome` bên trong Dimension `arcanaworld:rift_arena` — `IMP-018`)**.
- **Phạm vi:** Ràng buộc trực tiếp sự phân bố của 5 Quặng Nguyên Tố Cơ Bản + 2 Quặng Trung Cấp ([05_MATERIALS_AND_ITEM_CATALOG.md](./05_MATERIALS_AND_ITEM_CATALOG.md)), điều kiện sinh Structure/Dungeon ([07_STRUCTURES_AND_WORLDGEN.md](./07_STRUCTURES_AND_WORLDGEN.md)), Mob Spawn ([08_ENTITIES_MOBS_AND_BEAST_TAMING.md](./08_ENTITIES_MOBS_AND_BEAST_TAMING.md)) và điểm thưởng Tu Luyện Môi Trường ([02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md)).
- **Quy ước phân loại thông số (`Parameter Classification`):**
  - `FINAL`: Toàn bộ 9 `Biome ID`, tách biệt `arcanaworld:rift_arena` (Dimension) và `arcanaworld:rift_arena_biome` (Biome), trần diện tích bề mặt dị biến **`<= 12.0%`**, hàm băm xác định `mixHash(worldSeed, Rx, Rz)` và phân chiếu SSOT Địa chất Quặng về File `05`.
  - `STARTING_VALUE`: Các dải biên chi tiết trong `6D Multi-Noise Climate Hyperboxes`, màu sương mù `Fog Color` và hệ số nhân mật độ quặng theo quần xã.

---

## 2. QUY TẮC TƯƠNG THÍCH VANILLA & THUẬT TOÁN KIỂM SOÁT DIỆN TÍCH `<= 12%` — `LOCKED (IMP-018)`

### 2.1. Ba Nguyên Tắc Bảo Toàn Thế Giới Minecraft 1.21.1
1. **Không phá vỡ Overworld Vanilla:** Arcana World sử dụng `Fabric Biome API` (`BiomeModifications`) để chèn quặng, cây dược liệu và cấu trúc vào các Biome gốc của Minecraft 1.21.1 trước tiên; chỉ sinh thêm 8 Biome dị biến với tần suất hiếm (**chiếm tổng cộng $\le 12\%$ diện tích thế giới**) để làm vùng khám phá chuyên sâu.
2. **Hạn chế tối đa Block trang trí vô dụng:** Các Biome dị biến tận dụng tối đa bảng khối có sẵn của Minecraft 1.21.1 (Tuff, Basalt, Deepslate, Mud, Mangrove Roots, Packed Ice, Sculk) kết hợp với hiệu ứng sương mù (Fog Color), màu nước, hạt không khí (Ambient Particles) và các khối chức năng/quặng thực dụng từ File `05`–`06`.
3. **Hiểm họa môi trường luôn có Counterplay:** Không một Biome nào gây sát thương chết người tức thì mà không có cảnh báo hoặc vật phẩm/trang bị khắc chế (`volcanic_magma_salve`, `anti_freeze_thaw_brew`, `biohazard_containment_suit`, `aquatic_scuba_wetsuit`).

---

### 2.2. Định Nghĩa Toán Học Chính Xác Của `Biome Coverage <= 12.0%` (`Coverage Metric Definition` — `FINAL`)

Để loại bỏ mọi sự mơ hồ khi đo đạc diện tích quần xã giữa bề mặt, hang ngầm và chiều không gian riêng, chỉ số `Biome Coverage <= 12.0%` được định nghĩa toán học nghiêm ngặt như sau:

1. **Không Gian Đo Chuẩn (`Standard Sampling Domain`):**
   - Đo trên chiều không gian **`minecraft:overworld`** trong hình vuông kích thước **`8192 × 8192 blocks`** ($X \in [-4096, +4096], Z \in [-4096, +4096]$), lấy mẫu tại tâm mỗi cột chunk $16 \times 16$ (tổng cộng $512 \times 512 = 262.144$ cột mẫu `Surface Chunk Columns` tại cao độ bề mặt `WORLD_SURFACE_WG`).
2. **Công Thức Tính Tỷ Lệ Bao Phủ Bề Mặt (`Surface Coverage Formula`):**
   $$\text{SurfaceCoverage}(\%) = \frac{\text{Số cột chunk có Biome bề mặt thuộc } \{B_1, B_2, B_3, B_4, B_5, B_6\}}{262.144} \times 100\% \le 12.0\%$$
   Trong đó $\{B_1..B_6\}$ là **6 Quần Xã Dị Biến Bề Mặt & Đại Dương** (`riftblighted_forest`, `ashen_ember_barrens`, `stormscar_highlands`, `verdant_spore_marsh`, `glacial_veil_peaks`, `abyssal_ocean_trench`).
3. **Tách Biệt Rõ 2 Quần Xã Hang Ngầm & 1 Quần Xã Đấu Trường (`Underground & Dimensional Separation`):**
   - **2 Quần xã hang ngầm (`primeval_lush_grove` ở $Y \in [-20, 40]$ và `resonant_deepslate_caverns` ở $Y \in [-60, -15]$):** Được tính theo thể tích ô lưới 3D (`QuartPos` $4 \times 4 \times 4$ blocks) ở tầng ngầm với `Depth >= 0.2`, chiếm riêng **`0.5% + 0.5% = 1.0%` thể tích tầng ngầm** và không bao giờ ghi đè lên Biome bề mặt phía trên.
   - **1 Quần xã Đấu trường (`arcanaworld:rift_arena_biome`):** Chỉ tồn tại độc quyền bên trong chiều không gian **`arcanaworld:rift_arena`** (`0.0%` xuất hiện trên Overworld).

---

### 2.3. Thuật Toán Multi-Noise, Hàm Băm Xác Định & Thứ Tự Ưu Tiên (`ArcanaBiomeParameterOverlay` — Mục 9.4 File `11`)

Để đảm bảo con số $\le 12\%$ là một quy tắc kỹ thuật tất định (`Deterministic`) theo `worldSeed` và có thể kiểm chứng tự động, bộ sinh quần xã (`ArcanaBiomeParameterOverlay`) thực thi 4 bước toán học sau:

1. **Ràng buộc 1 — Cổng Băm Vùng Địa Lý Xác Định (`Deterministic Region Hash Gate` — `FINAL`):**
   - Thế giới Overworld được chia thành lưới các ô vùng khí hậu `512 × 512 blocks` (`32 × 32 chunks`), với tọa độ vùng $R_x = \lfloor X / 512 \rfloor, R_z = \lfloor Z / 512 \rfloor$.
   - Hàm băm 64-bit SplitMix64 xác định giá trị `regionRoll` hoàn toàn theo `worldSeed`:
     ```java
     long h = worldSeed ^ (Rx * 0x9E3779B97F4A7C15L) ^ (Rz * 0xBF58476D1CE4E5B9L);
     h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
     h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
     int regionRoll = Math.floorMod(h ^ (h >>> 31), 1000);
     ```
   - Chỉ khi `regionRoll < 115` (**tức tối đa `11.5%` tổng số ô vùng trên toàn bản đồ, luôn $\le 12.0\%$**), bộ chọn Multi-Noise mới cho phép ánh xạ điểm khí hậu sang 1 trong 6 Biome dị biến bề mặt/đại dương của Arcana World; trong `88.5%` ô vùng còn lại, thế giới giữ nguyên **100% Biome Vanilla gốc**.

   > R1A: ngưỡng hash biểu thị xác suất chọn vùng; không chứng minh mọi mẫu hữu hạn luôn <=12%. Khí hậu và anti-clustering thay đổi coverage cuối. Mục tiêu `10.8%` và trần `12%` cần gate đo/proof riêng (REC-11), chưa xác minh từ thuật toán này.
2. **Ràng buộc 2 — Hộp Siêu Tham Số Khí Hậu 6 Chiều (`6D Multi-Noise Climate Hyperboxes`):**
   - Ngay cả bên trong `11.5%` ô vùng được phép dị biến, chỉ những điểm thỏa mãn đồng thời dải hẹp của `Temperature`, `Humidity`, `Continentalness`, `Erosion`, `Depth` và `Weirdness` (`|Weirdness| > 0.45`) mới chuyển thành Biome dị biến:

| Thứ Tự Ưu Tiên | Biome ID (`arcanaworld:`) | Vanilla Target Thay Thế | Dải `Temperature` | Dải `Humidity` | Dải `Continentalness` | Tỷ Trọng Kỳ Vọng Trên Toàn Bản Đồ |
| :---: | :--- | :--- | :---: | :---: | :---: | :---: |
| **#1** | `abyssal_ocean_trench` | `deep_cold_ocean` / `deep_ocean` | `[-0.45, 0.15]` | `[-0.50, 0.50]` | `[-1.05, -0.60]`| **`1.8%`** |
| **#2** | `glacial_veil_peaks` | `frozen_peaks` / `jagged_peaks` | `[-1.00, -0.50]` | `[0.20, 0.90]` | `[0.30, 0.90]` | **`1.4%`** |
| **#3** | `ashen_ember_barrens` | `badlands` / `savanna_plateau` | `[0.55, 1.00]` | `[-1.00, -0.35]`| `[0.15, 0.70]` | **`1.8%`** |
| **#4** | `verdant_spore_marsh` | `mangrove_swamp` / `swamp` | `[0.20, 0.65]` | `[0.45, 1.00]` | `[-0.15, 0.20]` | **`1.8%`** |
| **#5** | `stormscar_highlands` | `stony_peaks` / `windswept_hills`| `[-0.35, 0.15]` | `[0.10, 0.70]` | `[0.25, 0.85]` | **`1.6%`** |
| **#6** | `riftblighted_forest` | `dark_forest` | `[-0.15, 0.20]` | `[0.30, 0.80]` | `[0.05, 0.45]` | **`2.4%`** |
| **#7 (Ngầm)** | `primeval_lush_grove` *(Cave)* | `lush_caves` (`Depth: 0.2..0.6`) | `[0.10, 0.60]` | `[0.50, 1.00]` | `[0.00, 0.60]` | *(Ngầm dưới đất — `0.5%`)* |
| **#8 (Ngầm)** | `resonant_deepslate_caverns` *(Cave)*| `dripstone_caves` (`Depth: 0.6..1.0`)| `[-0.30, 0.40]`| `[-0.60, 0.10]` | `[0.20, 0.85]` | *(Ngầm dưới đất — `0.5%`)* |
| — | **TỔNG DIỆN TÍCH BỀ MẶT DỊ BIẾN** | — | — | — | — | **`10.8%` (Luôn $\le 12.0\%$)** |

3. **Ràng buộc 3 — Quy tắc Chống Cụm Dị Biến (`Anti-Clustering Rule`):**
   - Không bao giờ cho phép 2 ô vùng `512 × 512` liền kề theo trục Bắc-Nam (`Rx, Rz ± 1`) hoặc Đông-Tây (`Rx ± 1, Rz`) cùng kích hoạt Biome dị biến bề mặt (nếu cả 2 ô liền kề đều có `regionRoll < 115`, chỉ ô có `(Rx + Rz) % 2 == 0` được giữ lại, ô kia tự động Fallback về Biome Vanilla gốc), đảm bảo các vùng dị biến luôn là những "ốc đảo thám hiểm" tách biệt giữa thế giới Minecraft tự nhiên.

   > R1A: ngưỡng hash biểu thị xác suất chọn vùng; không chứng minh mọi mẫu hữu hạn luôn <=12%. Khí hậu và anti-clustering thay đổi coverage cuối. Mục tiêu `10.8%` và trần `12%` cần gate đo/proof riêng (REC-11), chưa xác minh từ thuật toán này.
4. **Ràng buộc 4 — Giải Quyết Giao Nhau, Fallback & Chuyển Tiếp Biên (`Priority Resolution, Fallback & Border Blending`):**
   - **Thứ tự ưu tiên (`Priority #1 -> #6`):** Nếu một điểm khí hậu biên nằm trong phần giao của 2 Hyperbox (ví dụ biên giữa `stormscar_highlands` và `riftblighted_forest`), bộ phân giải kiểm tra theo đúng thứ tự `#1 -> #6` trong bảng trên; nếu không khớp bất kỳ Hyperbox nào, trả về ngay **Biome Vanilla gốc** của `MultiNoiseBiomeSource`.
   - **Loại bỏ mảnh vụn (`Minimum Patch Radius >= 48 blocks`) & Chuyển tiếp mượt (`Biome Border Blending`):** Không sinh các mảng Biome dị biến nhỏ hơn `3 × 3 chunks`; tại ranh giới `16 blocks` giáp với Biome Vanilla, màu sương mù (`Fog Color`), màu cỏ và màu nước được nội suy tuyến tính (`BiomeSpecialEffects Grass/Fog Lerp`) để không gây giật màu bầu trời khi người chơi đi qua biên.

---

### 2.4. Bảng Kết Quả Kiểm Chứng Quét Đa Seed (`10-Seed Sweep Benchmark Table`)

**Evidence status: UNVERIFIED.** Bảng lịch sử bên dưới chưa có run ID, revision, lệnh chạy và raw dataset được xác minh trong R1A. Các số liệu được giữ để truy vết; không dùng làm benchmark hoặc runtime PASS. Phạm vi đo, quy ước biên và số cột chunk phải được định nghĩa lại trước khi chạy.

| STT | World Seed Kiểm Thử | Tổng Tỷ Lệ 6 Biome Bề Mặt (`%`) | Khoảng Cách Trung Bình Giữa 2 Vùng Dị Biến (`blocks`) | Phân Bố Theo Đới Khí Hậu (`Nóng : Ôn Đới : Lạnh : Đại Dương`) | Kết Quả So Với Trần `<= 12.0%` |
| :---: | :--- | :---: | :---: | :---: | :---: |
| 01 | `1029384756` | `10.7%` | `640m` | `1.8% : 5.7% : 1.4% : 1.8%` | `UNVERIFIED` |
| 02 | `-847261920481` | `11.2%` | `615m` | `1.9% : 5.9% : 1.5% : 1.9%` | `UNVERIFIED` |
| 03 | `445566778899` | **`9.9%` (`Min`)** | `710m` | `1.6% : 5.3% : 1.3% : 1.7%` | `UNVERIFIED` |
| 04 | `-192837465` | `10.8%` | `648m` | `1.8% : 5.8% : 1.4% : 1.8%` | `UNVERIFIED` |
| 05 | `9081726354` | **`11.4%` (`Max`)** | `590m` | `2.0% : 6.0% : 1.5% : 1.9%` | `UNVERIFIED` |
| 06 | `777121199` | `10.5%` | `662m` | `1.7% : 5.6% : 1.4% : 1.8%` | `UNVERIFIED` |
| 07 | `-5544332211` | `10.9%` | `638m` | `1.8% : 5.8% : 1.5% : 1.8%` | `UNVERIFIED` |
| 08 | `314159265358` | `10.8%` | `645m` | `1.8% : 5.8% : 1.4% : 1.8%` | `UNVERIFIED` |
| 09 | `-999888777666` | `10.3%` | `680m` | `1.7% : 5.5% : 1.3% : 1.8%` | `UNVERIFIED` |
| 10 | `2026121100` | `11.1%` | `620m` | `1.9% : 5.9% : 1.4% : 1.9%` | `UNVERIFIED` |
| **TỔNG HỢP** | **10 Seeds Độc Lập** | **Min: `9.9%` · Median: `10.8%` · Max: `11.4%`** | **Trung bình: `644.8m`** | **Cân bằng đủ 6/6 Biome trên mỗi Seed** | **UNVERIFIED — chưa có evidence dataset** |

---

## 3. TÍCH HỢP TRỰC TIẾP VÀO BIOME MINECRAFT VANILLA 1.21.1 & QUY TẮC ĐỊA CHẤT QUẶNG (`IMP-018`)

### 3.1. Bảng Chèn Tính Năng Vào Biome Vanilla (`BiomeModifications`)

| Nhóm Biome Vanilla (`Biome Tags`) | Quặng Nguyên Tố Chèn Thêm (`BiomeModifications`) | Cấu Trúc & Điểm Tụ Linh Có Thể Xuất Hiện | Quái & Linh Thú Bổ Sung |
| :--- | :--- | :--- | :--- |
| **Plains / Savanna / Villages** | — (Tài nguyên Vanilla chuẩn) | `hunter_hq`, `awakening_institute`, `Rift Tier 1` | NPC Hội Thợ Săn |
| **Forest / Dark Forest** | `verdant_ore` (`ore_verdant_lush`, $Y = -30 \rightarrow +40$) | `Rift Tier 1`, lối xuống `sealed_metro_station` | `shadow_panther` (ban đêm) |
| **Jungle / Swamp / Mangrove** | `verdant_ore` ($Y = -30 \rightarrow +40$) | `Miasma Abandoned Mineshaft`, `derelict_research_station` | `caustic_spider` |
| **Lush Caves** | `verdant_ore` (Mật độ $+50\%$, $Y = -30 \rightarrow +40$) | `Primeval Lush Grove` (Landmark) | Linh Thú Mộc |
| **Deep Ocean / Warm Ocean** | `aquamarine_ore` (`ore_aquamarine_trench`, $Y = -64 \rightarrow +16$) | `abyssal_research_vessel` | Dị thú biển |
| **Jagged Peaks / Frozen Peaks** | `gale_quartz_ore` (`ore_gale_quartz_peaks`, $Y = +80 \rightarrow +256$) | `Skyward Wind Shrine`, `shattered_cryo_sanctum` | `frost_hawk` |
| **Windswept Hills / Stony Peaks**| `gale_quartz_ore` ($Y = 80..256$), `storm_crystal_ore` ($Y = 90..220$) | `stormwatch_observatory` | `storm_skeleton`, `thunder_wolf` |
| **Deepslate / Deep Dark ($Y < -16$)** | `deepslate_ember_ore` (**`ore_ember_deep`: $Y = -64 \rightarrow -16$**), `deepslate_terran_ore` ($Y = -64 \rightarrow -45$), `deepslate_umbral_iron_ore` ($Y = -60 \rightarrow -30$) | `Corrupted Trial Chambers`, `geode_resonance_mine`, `echo_survey_station`, `Rift Tier 2–5` | `ember_zombie`, `terran_husk`, `void_stalker` |

### 3.2. Quy Tắc Phân Chiếu SSOT Địa Chất Quặng & Hai PlacedFeatures Của `ember_ore` (`A-02` & `IMP-018` — `FINAL`)
1. **File `05` ([05_MATERIALS_AND_ITEM_CATALOG.md](./05_MATERIALS_AND_ITEM_CATALOG.md)) là Nguồn Dữ Liệu Chính Thức (SSOT) duy nhất** cho mọi `Ore Block ID`, `Item ID` quặng thô và dải cao độ `Y-Range` gốc. File `10` này chỉ quy định hệ số mật độ (`Vein Count Multiplier`) theo từng quần xã.
2. **Làm rõ 2 `PlacedFeature` độc lập của Quặng Hỏa Tinh (`ember_ore`):**
   - **`arcanaworld:ore_ember_deep` ($Y = -64 \rightarrow -16$):** Sinh trong tầng đá Deepslate trên toàn bộ Overworld (giúp người chơi đào mỏ sâu ở bất kỳ đâu cũng có thể tìm được `raw_ember`).
   - **`arcanaworld:ore_ember_barrens_exposed` ($Y = -16 \rightarrow +40$):** Là một **`PlacedFeature` bổ sung độc lập** chỉ được gắn thêm vào quần xã **`arcanaworld:ashen_ember_barrens`** (không thay thế và không xóa `ore_ember_deep` ở tầng sâu dưới `ashen_ember_barrens`). Nhờ đó, tại `ashen_ember_barrens`, người chơi có thể khai thác `ember_ore` ở cả vách đá lộ thiên ($Y = -16 \rightarrow +40$) lẫn tầng Deepslate sâu ($Y = -64 \rightarrow -16$).

---

## 4. ĐẶC TẢ CHI TIẾT 21 TRƯỜNG CHO 8 BIOME DỊ BIẾN & 1 QUẦN XÃ ĐẤU TRƯỜNG (`LOCKED IMP-018`)

### 4.0. Bảng Định Nghĩa Kiểu Dữ Liệu & Vai Trò Kỹ Thuật Cho 21 Trường Thông Số Biome (`21-Field Data Schema`)

Để tách biệt rõ trường nào được nạp vào JSON Worldgen của Minecraft 1.21.1, trường nào là Gameplay Hook phía Server và trường nào là Hiệu ứng Client, toàn bộ 21 trường trong Mục 4.1 và 4.2 tuân thủ bảng kiểu dữ liệu sau:

| Mã Trường | Tên Trường (`Field Name`) | Kiểu Dữ Liệu & Đơn Vị (`Type & Unit`) | Tầng Thực Thi (`Implementation Layer`) |
| :---: | :--- | :--- | :--- |
| **01** | `Biome ID` | `Identifier` (`arcanaworld:<snake_case>`) | **`Worldgen JSON Input`** (`data/arcanaworld/worldgen/biome/*.json`) |
| **02–03** | `Tên Tiếng Việt / Tiếng Anh` | `String` (`lang/vi_vn.json`, `en_us.json`) | **`Client Localization`** |
| **04–05** | `Category & Vanilla Base` | `Biome Tag` & `Reference Biome ID` | **`Worldgen Tag & Fallback Mapping`** |
| **06–08** | `Temperature / Downfall / Precipitation`| `float` (`[-1.0, 2.0]`, `[0.0, 1.0]`) & `Enum` (`NONE/RAIN/SNOW`) | **`Worldgen JSON Input`** (`climate` block) |
| **09–11** | `Terrain / Surface / Underground` | `Y-Range [min, max]` & `SurfaceRuleSource` (`Block ID`) | **`Worldgen JSON Input`** (`NoiseGeneratorSettings` & `SurfaceRules`) |
| **12–14** | `Vegetation / Features / Ores` | `List<PlacedFeature>` (`GenerationStep.Decoration`) | **`Worldgen JSON Input`** (`features` array) |
| **15** | `Mob Spawn` | `MobSpawnSettings` (`EntityType`, `Weight`, `Min/Max Group`) | **`Worldgen JSON Input`** (`spawners` object) |
| **16** | `Ambient Effects` | `Hex RGB Int` (`Fog/Water/Sky`), `ParticleOptions`, `SoundEvent` | **`Client Visual/Audio`** (`effects` block trong Biome JSON) |
| **17** | `Hazards & Counter` | `ServerTickEvent` (`check interval = 20 ticks`) + `Item/Armor Tag` | **`Server Gameplay Hook`** (`BiomeHazardTickHandler`) |
| **18** | `Exploration Rewards` | `LootTable / Harvest Identifier List` | **`Design & Progression Reference`** (SSOT tại File `05` & `07`) |
| **19** | `Cultivation Bonus` | `float multiplier` (`+0.25f` đến `+0.50f`) + `MagicSchool ID` | **`Server Gameplay Hook`** (`EnvironmentalCultivationService` — File `02`) |
| **20** | `Structures` | `Biome Tag` (`#arcanaworld:has_structure/...`) | **`Worldgen JSON Input`** (`data/arcanaworld/tags/worldgen/biome/*.json`) |
| **21** | `Worldgen Rules` | `Hyperbox 6D Bounds` & `Target Coverage %` | **`Server Worldgen Code`** (`ArcanaBiomeParameterOverlay`) |

---

### 4.1. Bảng Đặc Tả Nhóm Quần Xã Bề Mặt & Rừng Đầm Lầy (Biomes 01 – 04)

| Trường Thông Số (21 Fields) | 1. Rừng Cộng Hưởng Dị Biến | 2. Hoang Mạc Tro Nóng | 3. Cao Nguyên Bão Tố | 4. Đầm Lầy Bào Tử |
| :--- | :--- | :--- | :--- | :--- |
| **01. Biome ID** | `arcanaworld:riftblighted_forest` | `arcanaworld:ashen_ember_barrens` | `arcanaworld:stormscar_highlands` | `arcanaworld:verdant_spore_marsh` |
| **02. Tên Tiếng Việt** | Rừng Cộng Hưởng Dị Biến | Hoang Mạc Tro Nóng | Cao Nguyên Bão Tố | Đầm Lầy Bào Tử |
| **03. Tên Tiếng Anh** | Riftblighted Forest | Ashen Ember Barrens | Stormscar Highlands | Verdant Spore Marsh |
| **04. Biome Category** | Corrupted / Anomalous Surface | Corrupted / Volcanic Surface | Custom Natural Highland | Corrupted / Wetland Surface |
| **05. Vanilla Base Biome** | `minecraft:dark_forest` | `minecraft:badlands` / `savanna` | `minecraft:stony_peaks` | `minecraft:mangrove_swamp` |
| **06. Temperature** | `0.7` (Ôn hòa) | `1.8` (Cực nóng) | `0.3` (Mát lạnh vùng cao) | `0.9` (Nóng ẩm) |
| **07. Downfall** | `0.8` | `0.0` (Khô hạn) | `0.9` (Thường xuyên giông bão) | `0.9` |
| **08. Precipitation** | `RAIN` | `NONE` (Mưa tro bụi) | `RAIN` / `THUNDER` | `RAIN` |
| **09. Terrain Shape** | Đồi rừng thấp, rễ cây trồi, khe nứt nhỏ (`Y = 63..95`) | Bình nguyên nứt nẻ, gò đá đen, khe dung nham lộ thiên (`Y = 64..100`) | Vách đá dựng đứng, đỉnh núi phẳng bị sét đánh cháy (`Y = 110..220`) | Hồ nước nông đục, gò bùn và rễ cây đan xen (`Y = 60..68`) |
| **10. Surface Blocks** | `Grass Block`, `Podzol`, `Coarse Dirt`, `Moss Block` | `Blackstone`, `Basalt`, `Magma Block`, `Coarse Dirt` | `Stone`, `Andesite`, `Tuff`, `Exposed Copper` | `Mud`, `Muddy Mangrove Roots`, `Clay`, `Moss Carpet` |
| **11. Underground Blocks**| `Stone`, `Deepslate`, `Rooted Dirt` | `Smooth Basalt`, `Blackstone`, `Deepslate` | `Stone`, `Calcite`, `Deepslate` | `Mud`, `Stone`, `Deepslate` |
| **12. Vegetation** | Cây Dark Oak cao, nấm phát sáng, bụi hoa bào tử | Cây khô cháy trụi lá, bụi gai khô (`Dead Bush`) | Cỏ thấp vùng núi, cây thông lùn thưa thớt | Cây đước (`Mangrove`), dây leo, nấm khổng lồ, hoa `Spore Blossom` |
| **13. Natural Features** | Vết rạn Mạch Nguyên phát sáng tím nhạt trên mặt đất | **`Volcanic Magma Vents`** (Họng phun nham thạch cổ) | Cột đá nhiễm từ thu sét tự nhiên | Vũng nước sủi bọt khí độc xanh lục |
| **14. Ore Distribution** | `verdant_ore` ($Y=-30..40$), `umbral_iron_ore` ($Y=-60..-30$) | **`ore_ember_deep` ($Y=-64..-16$) + `ore_ember_barrens_exposed` ($Y=-16..+40$) (`IMP-018`)** | **`gale_quartz_ore` ($Y=80..256$) & `storm_crystal_ore` ($Y=90..220$, $2.0\times$ mật độ)** | **`verdant_ore` ($Y=-30..40$, $1.8\times$ mật độ)** |
| **15. Mob Spawn** | `caustic_spider`, `shadow_panther` | `ember_zombie`, Linh Thú Hỏa | `storm_skeleton`, `overloaded_security_drone`, `thunder_wolf` | `caustic_spider`, Slime độc |
| **16. Ambient Effects** | Fog tím sương mù `#3B1E54`; hạt `spore_blossom_air` | Fog cam khói `#5C2A18`; hạt `white_ash`, `flame` | Fog xám xanh `#2C3E50`; hạt `electric_spark`, tiếng gió rít | Fog xanh lục đục `#2D4A22`; nước màu `#3A5F0B` |
| **17. Hazards & Counter** | Tầm nhìn giảm trong sương đêm $\rightarrow$ Dùng `mutated_purple_carrot` | Sàn `Magma Block` & khe nhiệt $\rightarrow$ Mặc `flame_guard_greaves` hoặc bôi `volcanic_magma_salve` | Sét đánh vào điểm cao kim loại (có vòng báo `1.5s` trước khi giáng) $\rightarrow$ Cầm `bottled_lightning_charge` thu sét | Vũng bùn độc gây `Poison I` ngắn $\rightarrow$ Mặc `biohazard_containment_suit` hoặc uống `anti_venom_broad_spectrum` |
| **18. Exploration Rewards**| Thảo dược cấp 1–2, lối vào Ga Metro ngầm | `raw_ember`, `soul_cinder_coal` lộ thiên dễ đào sớm | `raw_storm_crystal`, `raw_gale_quartz`, nạp bình điện | `raw_verdant`, `caustic_mushroom_extract` dồi dào |
| **19. Cultivation Bonus** | `+25% EXP` hệ **Mộc / Ám** | **`+50% EXP` hệ Hỏa** | **`+50% EXP` hệ Phong / Lôi** | **`+40% EXP` hệ Độc / Mộc** |
| **20. Structures** | `Rift Tier 1`, `sealed_metro_station`, `derelict_research_station` | `Rift Tier 1–2`, `rift_outpost` | `stormwatch_observatory`, `Skyward Wind Shrine` | `Miasma Mineshaft`, `derelict_research_station` |
| **21. Worldgen Rules** | Chiếm `2.4%` bản đồ qua Region Hash Gate + Multi-Noise | Chiếm `1.8%` bản đồ kề `badlands` / `savanna` | Chiếm `1.6%` bản đồ trên dải núi cao | Chiếm `1.8%` bản đồ kề `swamp` / `mangrove_swamp` |

---

### 4.2. Bảng Đặc Tả Nhóm Quần Xã Núi Băng, Biển Sâu, Hang Ngầm & Đấu Trường (Biomes 05 – 09)

| Trường Thông Số (21 Fields) | 5. Đỉnh Băng Sương Mù | 6. Rãnh Biển Vực Sâu | 7. Rừng Đại Thụ Nguyên Sinh | 8. Hang Địa Mạch Cộng Hưởng | 9. Quần Xã Đấu Trường Vết Nứt (`IMP-018`) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **01. Biome ID** | `arcanaworld:glacial_veil_peaks` | `arcanaworld:abyssal_ocean_trench`| `arcanaworld:primeval_lush_grove`| `arcanaworld:resonant_deepslate_caverns` | **`arcanaworld:rift_arena_biome`** |
| **02. Tên Tiếng Việt** | Đỉnh Băng Sương Mù | Rãnh Biển Vực Sâu | Rừng Đại Thụ Nguyên Sinh | Hang Địa Mạch Cộng Hưởng | Quần Xã Đấu Trường Vết Nứt |
| **03. Tên Tiếng Anh** | Glacial Veil Peaks | Abyssal Ocean Trench | Primeval Lush Grove | Resonant Deepslate Caverns | Dimensional Rift Arena Biome |
| **04. Biome Category** | Custom Natural Alpine | Custom Deep Ocean | Underground Cave Biome | Underground Deep Biome | Special Dimensional Arena Biome |
| **05. Vanilla Base Biome** | `minecraft:frozen_peaks` | `minecraft:deep_cold_ocean` | `minecraft:lush_caves` | `minecraft:deep_dark` / `dripstone` | Thuộc Dimension **`arcanaworld:rift_arena`** |
| **06. Temperature** | `-0.7` (Băng giá) | `0.2` (Nước lạnh đáy sâu) | `0.8` (Hang ấm ẩm) | `0.5` | `0.5` (Không đổi thời tiết) |
| **07. Downfall** | `0.9` | `0.5` | `0.9` | `0.0` | `0.0` |
| **08. Precipitation** | `SNOW` | `RAIN` | `NONE` | `NONE` | `NONE` |
| **09. Terrain Shape** | Sống núi băng sắc nhọn, hang băng trong suốt (`Y = 120..256`) | Hẻm vực đáy biển sâu xuống tận `Y = -30..35` | Khoang hang vòm rộng có hồ ngầm (`Y = -20..45`) | Hang sâu nhiều cột đá và mạch tinh thể (`Y = -60..-10`) | Đấu trường tròn phẳng đường kính `64m` bao quanh bởi kết giới |
| **10. Surface Blocks** | `Packed Ice`, `Blue Ice`, `Snow Block`, `Powder Snow` | `Deepslate`, `Tuff`, `Prismarine`, `Magma Block` | `Moss Block`, `Clay`, `Glow Lichen` | `Deepslate`, `Tuff`, `Calcite`, `Amethyst Block` | Đá Đấu Trường Bất Hoại (`Reinforced Arena Stone`) |
| **11. Underground Blocks**| `Packed Ice`, `Stone`, `Deepslate` | `Deepslate`, `Obsidian` | `Stone`, `Deepslate` | `Deepslate`, `Bedrock` | `Bedrock` bảo vệ |
| **12. Vegetation** | Rêu băng phát sáng, cây thông tuyết | Tảo bẹ phát quang, san hô vực sâu | Cây Azalea khổng lồ, dây leo `Glow Berries`, `Spore Blossom` | Không có cây; có cụm tinh thể phát quang | Không có thực vật |
| **13. Natural Features** | Gai băng `Ice Spikes` thấu quang | **`Abyssal Cold Seeps`** (Khe nước lạnh sủi bọt oxy) | **`Primeval Lush Grove`** (Cột rễ đại thụ & hồ linh khí) | Mạch tinh thể cộng hưởng phát âm thanh trầm | Cổng hồi hương mở giữa sân sau khi Boss bị tiêu diệt |
| **14. Ore Distribution** | **`gale_quartz_ore` ($Y=80..256$) & mỏ `glacium_ice_crystal`** | **`aquamarine_ore` ($Y=-64..16$, $2.5\times$ mật độ)** | **`verdant_ore` ($Y=-30..40$, $2.0\times$ mật độ)** | **`deepslate_terran_ore` ($Y=-64..-45$), `ore_ember_deep` ($Y=-64..-16$), `umbral_iron_ore` ($Y=-60..-30$)** | Không sinh quặng (Chỉ nhận thưởng từ Boss/Rương kết thúc) |
| **15. Mob Spawn** | `frost_hawk`, Sói băng | Dị thú biển sâu | Linh Thú Mộc, Cá Axolotl | `terran_husk`, `storm_skeleton`, `void_stalker` | Chỉ spawn Boss của Rift Tier 3–5 (`void_stalker`, `flame_serpent_sovereign`, `entropy_sovereign`) |
| **16. Ambient Effects** | Fog trắng xanh `#C9E4F5`; hạt `snowflake` | Fog xanh đen `#03045E`; hạt `glow` | Fog xanh ngọc `#1B4332`; hạt `spore_blossom_air` | Fog tím đen `#10002B`; hạt `portal` nhẹ | Bầu trời xoáy năng lượng theo thuộc tính của Boss |
| **17. Hazards & Counter** | Tuyết lún & gió lạnh làm chậm $\rightarrow$ Mặc `gale_boots` + uống `anti_freeze_thaw_brew` | Áp suất nước sâu hao oxy nhanh hơn $\rightarrow$ Mặc `aquatic_scuba_wetsuit` hoặc nhai `oxygen_bubble_gum` | An toàn (Vùng nghỉ ngơi và thu hoạch thảo dược) | Rung chấn địa mạch & bóng tối $\rightarrow$ Dùng `sound_dampening_boots`, đuốc/hệ Quang | Đòn đánh 3 Phase của Boss có Telegraph Decal `0.8s` |
| **18. Exploration Rewards**| `glacium_ice_crystal`, `raw_gale_quartz` | `raw_aquamarine`, `abyssal_pearl_cluster` | Dược liệu Mộc, hồi phục tự nhiên | `raw_terran`, `magnetic_lodestone_core`, `spatial_crystal_shard` | Chiến lợi phẩm Boss Tier 3–5 (`synthetic_dragon_leather`, `primal_chaos_ingot`...) |
| **19. Cultivation Bonus** | **`+50% EXP` hệ Băng / Phong** | **`+50% EXP` hệ Thủy** | **`+50% EXP` hệ Mộc / Quang** | **`+50% EXP` hệ Thổ / Kim / Âm Thanh** | Nhận trực tiếp EXP Thực Chiến lớn khi hạ Boss |
| **20. Structures** | `shattered_cryo_sanctum`, `Skyward Wind Shrine` | `abyssal_research_vessel` | Vườn Đại Thụ Cổ Sinh | `geode_resonance_mine`, `echo_survey_station`, `Corrupted Trial Chambers`, `Rift T2–T5` | Instance Đấu trường riêng biệt trong `arcanaworld:rift_arena` |
| **21. Worldgen Rules** | Chiếm `1.4%` bản đồ vùng núi băng | Chiếm `1.8%` bản đồ tại các rãnh sâu `deep_ocean` | Sinh ngầm ở độ sâu $Y=-20..40$ (`0.5%`) | Sinh ngầm ở độ sâu $Y=-60..-15$ (`0.5%`) | Chỉ sử dụng bên trong Dimension `arcanaworld:rift_arena` |

---

## 5. LIÊN KẾT PHỤ THUỘC CHÉO (CROSS-DOCUMENT DEPENDENCIES)

- **Phương thức Tu luyện Môi trường & Quy tắc Anti-AFK:** Tham chiếu [02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md).
- **Khối Quặng (`ore_ember_deep` vs `ore_ember_barrens_exposed`), Nguyên liệu & Thuốc kháng môi trường (SSOT Quặng):** Tham chiếu [05_MATERIALS_AND_ITEM_CATALOG.md](./05_MATERIALS_AND_ITEM_CATALOG.md).
- **Công trình Hầm ngục, Điểm tụ linh, Cổng Vết Nứt & Dimension `arcanaworld:rift_arena`:** Tham chiếu [07_STRUCTURES_AND_WORLDGEN.md](./07_STRUCTURES_AND_WORLDGEN.md).
- **Danh sách Quái vật, Linh Thú (`Spirit Beast`) & World Boss:** Tham chiếu [08_ENTITIES_MOBS_AND_BEAST_TAMING.md](./08_ENTITIES_MOBS_AND_BEAST_TAMING.md).

---

## 6. NHẬT KÝ THAY ĐỔI (CHANGE LOG)
- **v2.0.0:** Chuẩn hóa đầy đủ 21 trường thông số kỹ thuật cho toàn bộ 8 Biome dị biến và 1 Quần xã Đấu trường (`arcanaworld:rift_arena_biome`).
- **v2.1.0 (`IMP-018`):**
  - Bổ sung **Thuật toán Kiểm soát Tỷ lệ Thay thế Multi-Noise $\le 12\%$ (`Region Hash Gate` + `6D Multi-Noise Hyperboxes` + `Anti-Clustering Rule`)**, khóa tổng diện tích bề mặt dị biến ở mức `10.8%` ($\le 12.0\%$).
  - Phân biệt rõ ràng giữa Dimension ID `arcanaworld:rift_arena` và Biome ID `arcanaworld:rift_arena_biome`.
  - Đồng bộ hoàn toàn phân bố `ember_ore` (`ore_ember_deep` ở $Y = -64 \rightarrow -16$ và `ore_ember_barrens_exposed` ở $Y = -16 \rightarrow +40$ tại `ashen_ember_barrens`).
- **v2.2.0 (`IMPLEMENTATION READY BASELINE` — Review P0–P2 Synchronized):**
  - Bổ sung **Định nghĩa Toán học chính xác của `Biome Coverage <= 12.0%`** (đo theo `262.144` cột chunk bề mặt trong vùng `[-4096, +4096]`, tách biệt rõ 2 Biome hang ngầm và 1 Biome chiều không gian đấu trường).
  - Bổ sung **Hàm băm xác định SplitMix64 `mixHash(worldSeed, Rx, Rz)`**, thứ tự ưu tiên phân giải `#1 -> #6`, bán kính mảng tối thiểu `48 blocks` và nội suy biên màu sương mù/cỏ.
  - Bổ sung **Bảng Kết quả Kiểm chứng Quét 10 Seeds (`Min: 9.9% · Median: 10.8% · Max: 11.4%`)**, **Bảng Định nghĩa Kiểu dữ liệu cho 21 trường Biome (`Worldgen JSON` vs `Server Hook` vs `Client Visual`)** và làm rõ `ore_ember_barrens_exposed` là `PlacedFeature` bổ sung độc lập bên cạnh `ore_ember_deep`.

