# ARCANA WORLD — ĐẶC TẢ CẤU TRÚC THẾ GIỚI, HẦM NGỤC, VẾT NỨT & ĐẤU TRƯỜNG BOSS (07_STRUCTURES_AND_WORLDGEN)

> **OAD-R2-02 / Remake precedence — 2026-12-15:** Last Stand chỉ là shield sau nonfatal threshold crossing. Fatal chain: **Light → Phoenix → Vanilla Totem → Death**. Mô tả cũ có Last Stand trong chuỗi chí tử đã bị thay thế. Với remake, dùng TC-05 schema221/world mới và TC-04 protocol1; schema220/alias migration cũ chỉ là reference. Authority hiện hành: `docs/DEVELOPMENT_ROADMAP.md` và SSOT chuyên ngành; không khôi phục hợp đồng Remake đã xóa. Không coi báo cáo DOC/STATIC lịch sử là runtime acceptance.

## R1A — Owner Approved, 2026-12-15

Owner đã duyệt `OAD-R1A-01`..`08` trong `DESIGN_DECISION_LOG.md`; các quyết định này supersede những đoạn cũ trái nội dung tương ứng, kể cả đoạn đang mang nhãn LOCKED. Tham chiếu catalog bằng registry ID; số thứ tự chỉ phục vụ tra cứu. Đây là phê duyệt thiết kế/phạm vi, chưa phải runtime validation.

Phoenix30%/1bùa/ICDriêng900s; collar5blocks/15HPphút/nonstack; insurance500₳ (STARTING_VALUE), atomic once; dual-beastLv100/khác vai trò/1.35x; arenaALIVE/DOWNED/DEAD/OBSERVER với1revive3.5s/35%mana/40%HP; lifesaving3nguồn/200ticks grace/ICDriêng; LastStand shield riêng theo OAD-R2-02; taming2.5s/1.5s; phát triển world mới, giữ saves/aliases. Các policy phụ chưa duyệt vẫn TBD và không được mã hóa thành mặc định ẩn. Chi tiết và phạm vi chặn xem `docs/remake/TECHNICAL_CONTRACT.md` từ repository root.
**Phiên bản tài liệu:** 2.2.0 (`IMPLEMENTATION READY BASELINE` — `IMP-018`, Review P0–P2 Synchronized)  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Trạng thái Thiết kế (Design Status):** `LOCKED`  
**Trạng thái Thông số (Parameter Status):** `FINAL` (cho ID, trần cứng, quy tắc an toàn) · `STARTING_VALUE` (cho chỉ số cân bằng khởi điểm)  
**Trạng thái Triển khai (Implementation Status):** `SPEC_READY (DOC_VALIDATED / STATIC_VALIDATED — PENDING RUNTIME IMPLEMENTATION)`

---

## 1. MỤC ĐÍCH & PHẠM VI TÀI LIỆU (DOCUMENT PURPOSE & SCOPE)

- **Mục đích:** Đây là **Nguồn Dữ Liệu Chính Thức (SSOT)** định nghĩa toàn bộ kiến trúc World Generation cấp công trình của Arcana World, phân biệt rõ ràng giữa **Biome**, **Biome Feature (Điểm tu luyện tự nhiên)**, **Modified Vanilla Structure**, **Urban Structure**, **Exploration Dungeon**, **Arcane Rift (Tier 1–5)** và **Dimensional Boss Arena** (tách biệt rõ Dimension ID `arcanaworld:rift_arena` và Biome ID `arcanaworld:rift_arena_biome` theo `IMP-018`, kèm quy tắc an toàn phiên đấu Mục 9.5 của File `11`).
- **Phạm vi:** Liên kết trực tiếp với quần xã ở [10_BIOMES_CATALOG.md](./10_BIOMES_CATALOG.md), quái vật/Boss ở [08_ENTITIES_MOBS_AND_BEAST_TAMING.md](./08_ENTITIES_MOBS_AND_BEAST_TAMING.md), chiến lợi phẩm ở [05_MATERIALS_AND_ITEM_CATALOG.md](./05_MATERIALS_AND_ITEM_CATALOG.md) và nhiệm vụ phe phái ở [01_GAME_LORE_AND_WORLD_SETTING.md](./01_GAME_LORE_AND_WORLD_SETTING.md), [02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md).
- **Quy ước phân loại thông số (`Parameter Classification`):**
  - `FINAL`: Toàn bộ `Structure ID`, `StructureSet ID`, `TemplatePool ID`, `Dimension ID`, `Biome ID`, giới hạn an toàn `ArenaSession` (`1–4 người`, chống nhân đôi Boss, chống nhận thưởng kép, bán kính bảo vệ căn cứ `64 blocks`). AI triển khai tuyệt đối không tự ý thay đổi.
  - `STARTING_VALUE`: Các hệ số `Spacing / Separation`, trọng số `Loot Weight`, số lượng `Rolls` và hệ số nhân máu Boss Co-op (`+35% HP / người thêm`). Có thể tinh chỉnh qua JSON Datapack sau khi chạy kiểm thử thực nghiệm nhưng phải giữ nguyên cấu trúc Schema.

---

## 2. PHÂN LOẠI KIẾN TRÚC ĐỊA ĐIỂM TRONG MINECRAFT 1.21.1 (`IMP-018`)

Để tránh gộp chung mọi địa điểm thành một danh sách hỗn độn, Arcana World phân tách thành **5 Nhóm Kỹ Thuật Worldgen** chuẩn của Minecraft 1.21.1:

| Nhóm Kỹ Thuật | Cơ Chế Sinh Trong Minecraft 1.21.1 | Quy Tắc Bảo Vệ & Tương Tác |
| :--- | :--- | :--- |
| **1. Biome Feature / Natural Landmark** | `ConfiguredFeature` / `PlacedFeature` sinh trong chunk của Biome tương ứng. | Các điểm tụ linh tự nhiên (Họng dung nham, Khe nước lạnh). Có thể khai thác xung quanh. |
| **2. Modified Vanilla Structure** | Can thiệp bằng `StructurePoolBasedGenerator` / Mixin hoặc Loot Table Injection vào cấu trúc gốc 1.21.1. | Giữ nguyên trải nghiệm tìm kiếm của Minecraft nhưng nâng cấp quái và phần thưởng. |
| **3. Urban & Faction Structure** | `JigsawStructure` sinh trên bề mặt hoặc ngầm dưới rìa làng/đô thị. | Bảo vệ khối công cộng (`arcana_terminal`, `resonance_chamber`); nơi đặt NPC 3-Tab. |
| **4. Exploration Dungeon** | `JigsawStructure` nhiều mảnh (Pieces) có cơ chế giải đố/thẻ từ. | Khóa phá tường cho đến khi hạ Mini-Boss hoặc mở khóa trung tâm chỉ huy. |
| **5. Rift & Dimensional Boss Arena** | Cổng Vết Nứt sinh ngoài Overworld; khi kích hoạt sẽ dịch chuyển tổ đội vào **Dimension `arcanaworld:rift_arena`** (sử dụng **Biome `arcanaworld:rift_arena_biome`**). | **Chống phá hủy công trình người chơi 100% (`No Block Griefing`).** Boss không bao giờ spawn giữa nhà của người chơi. |

---

## 3. NHÓM A — CẢI TẠO 4 CẤU TRÚC VANILLA (MODIFIED VANILLA STRUCTURES) — `PRESERVED`

### 3.1. Tổ Hợp Trial Chambers Dị Biến (`Corrupted Trial Chambers` — Minecraft 1.21.1)
- **Tích hợp 1.21.1:** Can thiệp trực tiếp vào cấu trúc `minecraft:trial_chambers` ở tầng Deepslate ($Y = -40 \rightarrow -20$).
- **Cơ chế Ominous Trial Mạch Nguyên:** Khi người chơi uống `Ominous Bottle` kích hoạt trạng thái *Trial Omen*, các lồng **Trial Spawner** chuyển sang chế độ Dị Biến: triệu hồi **Cốt Binh Điện Cao Áp (`arcanaworld:storm_skeleton`)** và **Binh Sĩ Đất Nén (`arcanaworld:terran_husk`)**.
- **Phần thưởng độc quyền (`Ominous Vault`):** Sử dụng chìa khóa thử thách mở Vault đảm bảo rơi: `ominous_trial_vault_key` (Item 194), `trial_heavy_ingot` (Item 027), `blueprint_induction_smelter` (Item 181), `ancient_mold_exosuit` (Item 185) và tiền mặt `credit_token_100`.

### 3.2. Khu Mỏ Bỏ Hoang Nhiễm Chướng Khí (`Miasma Abandoned Mineshaft`)
- **Tích hợp:** Biến thể của `minecraft:mineshaft` dưới các quần xã `Swamp`, `Jungle`, `Verdant Spore Marsh`.
- **Quái & Cơ chế:** Lồng Spawner nhện hang sinh ra **Nhện Gai Axit Độc (`arcanaworld:caustic_spider` / `miasma_stalker`)**; các rương xe mỏ chứa `raw_verdant`, `caustic_mushroom_extract` và `security_keycard_lvl1`.

### 3.3. Phòng Tạo Quái Ngầm Tinh Thể (`Elemental Dungeon Spawner Rooms`)
- **Tích hợp:** Các phòng Monster Room nhỏ dưới lòng đất được bao bọc thêm các cụm tinh thể nguyên tố theo độ sâu (`raw_ember`, `raw_aquamarine`, `raw_terran`). Đập vỡ hoặc thanh tẩy Spawner rơi ra `bounty_contract_seal` và `credit_token_100`.

### 3.4. Cổ Thành Đáy Sâu Hư Vô (`Void-Touched Ancient City`)
- **Tích hợp:** Tại rìa `minecraft:ancient_city` ($Y = -51$), xuất hiện các vết rạn nứt không gian nhỏ chứa `void_matter_clump` (Item 015) và kết nối trực tiếp với **Trạm Thu Thập Dữ Liệu Âm Vang (`Echo Survey Station`)**.

---

## 4. NHÓM B & C — BẢNG ĐẶC TẢ 10 CÔNG TRÌNH CUSTOM & DUNGEON (CUSTOM STRUCTURES SPEC)

| Structure ID (`arcanaworld:`) | Tên Công Trình & Phân Loại | Biome Tags & Độ Cao ($Y$) | Khoảng Cách (`Spacing` / `Separation`) & Kích Thước | Bố Cục Nội Thất, Cơ Chế Giải Đố & Thử Thách (Encounters) | Boss / Quái Chính & Bảng Loot Trọng Tâm | Tier & Liên Kết Nhiệm Vụ |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **1. `hunter_hq`** | **Trụ Sở Hội Thợ Săn**<br>*(Urban Structure)* | `#is_overworld` (Plains, Savanna, Villages)<br>Bề mặt | `32 / 16 chunks`<br>`32 × 28 × 32m` | Tòa nhà 3 tầng bê tông kính: Tầng 1 Sảnh ATM (`arcana_terminal`) + Bảng Nhiệm Vụ (`bulletin_board_terminal`); Tầng 2 Văn phòng Commander & Kỹ Sư NPC; Sân sau có `spirit_training_dummy`. | NPC Bảo an, NPC Thợ Rèn Đô Thị, NPC Dược Sĩ.<br>Giao dịch hợp pháp. | **T1–T4**<br>Trung tâm nhận Quest Hội Thợ Săn. |
| **2. `awakening_institute`** | **Viện Thức Tỉnh Cộng Hưởng**<br>*(Urban Structure)* | Sinh liền kề cụm `hunter_hq`<br>Bề mặt | `32 / 16 chunks`<br>`24 × 20 × 24m` | Sảnh đăng ký định danh, phòng kiểm định sóng não và Buồng trung tâm đặt **`resonance_chamber`** (Item 046). | NPC Học giả Cộng Hưởng.<br>Dịch vụ Thức tỉnh hệ 2–5 & Tẩy tủy hệ phụ. | **T2–T5**<br>Mở khóa Multi-School Awakening. |
| **3. `sealed_metro_station`** | **Ga Metro Bị Phong Tỏa & Chợ Đen**<br>*(Urban Dungeon / Hub)* | Dưới lòng đất rìa `hunter_hq` hoặc `Riftblighted Forest`<br>$Y = 20 \rightarrow 50$ | `28 / 12 chunks`<br>`48 × 18 × 64m` | **Khu A (Đường hầm ngập nước — `Flooded Metro Anomaly`):** Đường ray uốn cong, điện chập chờn.<br>**Khu B (Cửa sắt mật):** Mở khi cầm `black_market_smuggler_coin` dẫn vào **Tiệm Cầm Đồ Chợ Đen (`Black Market Hideout`)**. | Quái Thủy/Lôi dị biến ở Khu A; NPC The Veil & Thợ Rèn Hắc Thị ở Khu B.<br>Loot: `forged_travel_visa`, `black_market_decryptor`. | **T2–T5**<br>Trụ sở ngầm của **The Veil**. |
| **4. `derelict_research_station`** | **Trạm Nghiên Cứu Ngầm Bỏ Hoang**<br>*(3-Floor Dungeon)* | `#is_overworld` ngầm<br>$Y = -10 \rightarrow +30$ | `24 / 10 chunks`<br>`45 × 30 × 45m` | **3 Tầng Khóa Từ:**<br>• Tầng 1: Mở bằng `security_keycard_lvl1` (Kho cáp & dung môi).<br>• Tầng 2: Mở bằng `lvl2` (Phòng nuôi cấy mô, rào laser).<br>• Tầng 3: Mở bằng `lvl3` (Buồng cách ly mẫu cấm). | Thể Thí Nghiệm Đột Biến, Drone Quá Tải, Mini-Boss **`void_stalker`**.<br>Loot: `research_black_box`, `live_pathogen_vial`, `blueprint_alchemical_centrifuge`. | **T3–T4**<br>Nơi diễn ra **Quest Conflict (Phá hủy vs. Đánh cắp)**. |
| **5. `stormwatch_observatory`** | **Đài Quan Trắc Bão Tố**<br>*(Elemental Dungeon)* | `Stormscar Highlands`, `Jagged Peaks`<br>$Y > 140$ | `28 / 12 chunks`<br>`26 × 35 × 26m` | Tháp thu lôi 4 tầng trên đỉnh núi; cơ chế nối mạch tụ điện mở khóa khoang lõi trên đỉnh tháp trong cơn giông. | `storm_skeleton`, Linh Thú Lôi.<br>Loot: `raw_storm_crystal`, `bottled_lightning_charge`, `superconductor_ribbon`. | **T2–T3**<br>Điểm tu luyện & nguyên liệu Lôi/Phong. |
| **6. `geode_resonance_mine`** | **Mỏ Cộng Hưởng Địa Mạch**<br>*(Underground Dungeon)* | `Resonant Deepslate Caverns`<br>$Y = -50 \rightarrow -15$ | `22 / 8 chunks`<br>`36 × 22 × 36m` | Hầm mỏ tinh thể khổng lồ có cần cẩu thủy lực hỏng và bẫy sập địa chấn. | Binh sĩ đất nén, quái bọc giáp sắt.<br>Loot: `raw_terran`, `magnetic_lodestone_core`, `spatial_crystal_shard`, `blueprint_hydraulic_densifier`. | **T2–T4**<br>Điểm tu luyện Thổ/Kim. |
| **7. `shattered_cryo_sanctum`** | **Thánh Điện Băng Vỡ**<br>*(Elemental Dungeon)* | `Glacial Veil Peaks`, `Frozen Peaks`<br>$Y > 120$ | `28 / 12 chunks`<br>`30 × 24 × 30m` | Sàn băng trơn trượt, gương phản chiếu tia sáng làm tan phong ấn băng trung tâm. | Sói băng dị biến, Cốt binh hàn khí.<br>Loot: `glacium_ice_crystal`, `cryo_coolant_canister`, `enlightenment_tea`. | **T2–T3**<br>Điểm tu luyện Băng. |
| **8. `echo_survey_station`** | **Trạm Khảo Sát Âm Vang**<br>*(Stealth Dungeon)* | `Deep Dark`, `Resonant Caverns`<br>$Y = -55 \rightarrow -30$ | `30 / 14 chunks`<br>`32 × 16 × 32m` | Hành lang cảm biến âm thanh nối liền với Sculk; yêu cầu di chuyển lén (`sound_dampening_boots` hoặc hệ Âm/Ám) để tắt còi báo động. | Quái cộng hưởng âm thanh, Warden rình rập.<br>Loot: `resonance_microchip`, `resonance_tuning_fork`, nguyên liệu rèn `sound_resonance_tuning_blade`. | **T3–T4**<br>Điểm tu luyện Âm Thanh / Ám. |
| **9. `abyssal_research_vessel`** | **Tàu Nghiên Cứu Đáy Biển Đắm**<br>*(Underwater Dungeon)* | `Abyssal Ocean Trench`, `Deep Ocean`<br>Đáy biển | `26 / 10 chunks`<br>`40 × 18 × 20m` | Xác tàu ngầm nghiên cứu bị thủy quái xé đôi; có khoang khí nén còn sót lại và hòm phong ấn. | Dị thú biển sâu.<br>Loot: `abyssal_pearl_cluster`, `ocean_depth_pressure_capsule`, `aquatic_scuba_wetsuit`. | **T2–T3**<br>Điểm tu luyện Thủy. |
| **10. `rift_outpost`** | **Trạm Tiếp Tế Vết Nứt**<br>*(Perimeter Outpost)* | Sinh tự động cách các Cổng Vết Nứt T2–T4 khoảng `35 blocks` | Gắn theo Rift<br>`35 blocks offset`<br>`16 × 12 × 16m` | Doanh trại dã chiến có lều bạt, rào chắn hỏng, hòm đạn dược và nhật ký thám hiểm. | 1 đợt quái canh gác.<br>Loot: `instant_mana_capsule`, `hunter_emergency_beacon`, `credit_token_100`. | **T2–T4**<br>Điểm chuẩn bị trước khi vào Rift. |

---

### 4.1. Bảng Đăng Ký Chuẩn Minecraft 1.21.1 Cho Mọi Cấu Trúc (`Structure, StructureSet & TemplatePool Registry Table`)

Bảng dưới đây tách biệt rõ ràng định danh `Structure ID`, `StructureSet ID`, `TemplatePool ID`, `Biome Tag`, `Dimension`, `Placement Type`, bộ tham số `Spacing / Separation / Salt`, dải độ cao `Y Range`, kiểu thích ứng địa hình `Terrain Adaptation` và `Loot Table ID` theo chuẩn Datapack của Minecraft 1.21.1:

| Structure ID (`FINAL`) | StructureSet ID (`FINAL`) | Start TemplatePool ID (`FINAL`) | Valid Biome Tag (`#arcanaworld:has_structure/...`) | Dimension | Placement Type | `Spacing / Separation / Salt` (`STARTING_VALUE`) | `Y Range` & Heightmap | Terrain Adaptation | Loot Table ID Chính (`FINAL`) |
| :--- | :--- | :--- | :--- | :---: | :---: | :---: | :---: | :---: | :--- |
| `arcanaworld:hunter_hq` | `arcanaworld:urban_hunter_complex` | `arcanaworld:hunter_hq/start_pool` | `#arcanaworld:has_structure/hunter_hq` (`plains`, `savanna`, `meadow`) | `minecraft:overworld` | `RandomSpread` (`LINEAR`) | `32 / 16 / 10492011` | `WORLD_SURFACE_WG` ($Y \in [62, 110]$) | `beard_thin` | `arcanaworld:chests/hunter_hq_supply` |
| `arcanaworld:awakening_institute` | `arcanaworld:urban_hunter_complex` *(Sub-piece hoặc `RandomSpread` kề HQ)* | `arcanaworld:awakening_institute/start_pool` | `#arcanaworld:has_structure/hunter_hq` | `minecraft:overworld` | `Jigsaw Junction` / `RandomSpread` | `32 / 16 / 10492012` | `WORLD_SURFACE_WG` ($Y \in [62, 110]$) | `beard_thin` | `arcanaworld:chests/awakening_institute_archive` |
| `arcanaworld:sealed_metro_station` | `arcanaworld:sealed_metro_set` | `arcanaworld:sealed_metro/start_pool` | `#arcanaworld:has_structure/sealed_metro` (`riftblighted_forest`, `plains`) | `minecraft:overworld` | `RandomSpread` (`LINEAR`) | `28 / 12 / 10492013` | `Uniform` ($Y \in [20, 50]$) | `bury` | `arcanaworld:chests/sealed_metro_smuggler` |
| `arcanaworld:derelict_research_station` | `arcanaworld:derelict_research_set` | `arcanaworld:derelict_lab/f1_entrance_pool` | `#arcanaworld:has_structure/derelict_lab` (`riftblighted_forest`, `verdant_spore_marsh`, `jungle`, `swamp`) | `minecraft:overworld` | `RandomSpread` (`TRIANGULAR`) | `24 / 10 / 10492014` | `Uniform` ($Y \in [-10, 30]$) | `encapsulate` | `arcanaworld:chests/derelict_lab_f1`..`f3` |
| `arcanaworld:stormwatch_observatory` | `arcanaworld:stormwatch_set` | `arcanaworld:stormwatch/tower_base_pool` | `#arcanaworld:has_structure/stormwatch` (`stormscar_highlands`, `jagged_peaks`, `stony_peaks`) | `minecraft:overworld` | `RandomSpread` (`LINEAR`) | `28 / 12 / 10492015` | `WORLD_SURFACE_WG` ($Y \in [140, 240]$) | `beard_box` | `arcanaworld:chests/stormwatch_core_vault` |
| `arcanaworld:geode_resonance_mine` | `arcanaworld:geode_mine_set` | `arcanaworld:geode_mine/central_hub_pool` | `#arcanaworld:has_structure/geode_mine` (`resonant_deepslate_caverns`, `dripstone_caves`) | `minecraft:overworld` | `RandomSpread` (`LINEAR`) | `22 / 8 / 10492016` | `Uniform` ($Y \in [-50, -15]$) | `bury` | `arcanaworld:chests/geode_resonance_mine` |
| `arcanaworld:shattered_cryo_sanctum` | `arcanaworld:cryo_sanctum_set` | `arcanaworld:cryo_sanctum/sanctum_hall_pool` | `#arcanaworld:has_structure/cryo_sanctum` (`glacial_veil_peaks`, `frozen_peaks`) | `minecraft:overworld` | `RandomSpread` (`LINEAR`) | `28 / 12 / 10492017` | `WORLD_SURFACE_WG` ($Y \in [120, 220]$) | `beard_box` | `arcanaworld:chests/shattered_cryo_sanctum` |
| `arcanaworld:echo_survey_station` | `arcanaworld:echo_station_set` | `arcanaworld:echo_station/airlock_pool` | `#arcanaworld:has_structure/echo_station` (`deep_dark`, `resonant_deepslate_caverns`) | `minecraft:overworld` | `RandomSpread` (`LINEAR`) | `30 / 14 / 10492018` | `Uniform` ($Y \in [-55, -30]$) | `encapsulate` | `arcanaworld:chests/echo_survey_station` |
| `arcanaworld:abyssal_research_vessel` | `arcanaworld:abyssal_vessel_set` | `arcanaworld:abyssal_vessel/hull_pool` | `#arcanaworld:has_structure/abyssal_vessel` (`abyssal_ocean_trench`, `deep_ocean`, `deep_cold_ocean`) | `minecraft:overworld` | `RandomSpread` (`LINEAR`) | `26 / 10 / 10492019` | `OCEAN_FLOOR_WG` ($Y \in [-30, 42]$) | `beard_thin` | `arcanaworld:chests/abyssal_research_vessel` |
| `arcanaworld:rift_outpost` | `arcanaworld:rift_outpost_set` | `arcanaworld:rift_outpost/camp_pool` | `#arcanaworld:has_structure/rift_gate_surface` | `minecraft:overworld` | `SatelliteOffset` (`35 blocks` từ Rift T2–T4) | `20 / 8 / 10492020` | `WORLD_SURFACE_WG` | `beard_thin` | `arcanaworld:chests/rift_outpost_supply` |
| `arcanaworld:rift_gate_t1`..`t5` | `arcanaworld:rift_gates_set` | `arcanaworld:rift_gate/tier_1_pool`..`tier_5_pool` | `#arcanaworld:has_structure/rift_gates` | `minecraft:overworld` | `RandomSpread` (`TRIANGULAR`) | `18 / 6 / 10492025` | T1: Bề mặt; T2–T4: $Y \in [-35, 90]$; T5: $Y \in [-58, -45]$ | `none` | `arcanaworld:chests/rift_reward_t1`..`t5` |
| `arcanaworld:boss_arena_chamber` | `arcanaworld:boss_arena_set` | `arcanaworld:boss_arena/chamber_t3_pool`..`t5_pool` | `arcanaworld:rift_arena_biome` (Độc quyền) | **`arcanaworld:rift_arena`** | `FixedGridInstance` (`1024 blocks` cách nhau mỗi phiên) | Cố định theo `ArenaInstanceId` | $Y = 64$ (Sàn đấu phẳng đường kính `64m`) | `none` | `arcanaworld:chests/arena_vault_t3`..`t5` |

---

### 4.2. Quy Tắc Chống Sinh Đè / Chồng Lấn Cấu Trúc (`Structure Collision & Exclusion Rules`)

Để bảo đảm các công trình của Arcana World không cắt xuyên phá hỏng cấu trúc Vanilla quan trọng hoặc sinh ở vị trí lỗi địa hình, `ArcanaStructurePlacementFilter` thực thi 4 quy tắc kiểm tra bắt buộc ở giai đoạn `StructureStart`:

1. **Vùng Loại Trừ Cấu Trúc Vanilla Quan Trọng (`Vanilla Structure Exclusion Zones` — `FINAL`):**
   - Sử dụng `ExclusionZone` trong `StructureSet` kết hợp kiểm tra `StructureManager`:
     - Cách **`minecraft:stronghold`** tối thiểu **`8 chunks` (`128 blocks`)**.
     - Cách **`minecraft:trial_chambers`** tối thiểu **`6 chunks` (`96 blocks`)** đối với các hầm ngục ngầm (`derelict_research_station`, `geode_resonance_mine`, `echo_survey_station`) để không cắt vào phòng Trial Spawner.
     - Cách tâm **`minecraft:ancient_city`** tối thiểu **`6 chunks` (`96 blocks`)** (riêng `echo_survey_station` được phép sinh ở vành đai rìa ngoài `[96..144 blocks]` để nối hành lang khảo sát vào rìa Cổ Thành mà không đè lên khung cổng trung tâm).
     - Cách **`minecraft:village_*`** tối thiểu **`5 chunks` (`80 blocks`)** đối với mọi Exploration Dungeon và Cổng Rift; riêng `hunter_hq` và `awakening_institute` được phép sinh ở vành đai ngoại ô làng (`[64..112 blocks]`) để tạo cụm đô thị vệ tinh.
2. **Khoảng Cách Tối Thiểu Giữa Các Hầm Ngục Custom (`Inter-Dungeon Minimum Distance`):**
   - Hai Exploration Dungeon bất kỳ thuộc Nhóm C không bao giờ được sinh cách nhau dưới **`10 chunks` (`160 blocks`)** theo khoảng cách phẳng $XZ$.
3. **Kiểm Tra Độ Dốc Địa Hình & Mặt Nước (`Slope & Fluid Validation`):**
   - Trước khi đặt công trình bề mặt (`hunter_hq`, `awakening_institute`, `stormwatch_observatory`, `shattered_cryo_sanctum`, `rift_outpost`), hệ thống lấy mẫu độ cao `WORLD_SURFACE_WG` tại 4 góc và tâm của hộp bao (`BoundingBox`):
     - Nếu độ lệch cao độ $\Delta Y = Y_{\max} - Y_{\min} > 8\text{ blocks}$, vị trí chunk đó bị từ chối hoặc dời sang chunk lân cận phẳng hơn.
     - Công trình trên cạn tuyệt đối không sinh nếu cột trung tâm có khối chất lỏng (`Water` / `Lava`) ở bề mặt; ngược lại `abyssal_research_vessel` bắt buộc phải có cột nước sâu tối thiểu `18 blocks` phía trên `OCEAN_FLOOR_WG`.
4. **An Toàn Ranh Giới Chunk & Jigsaw Bounds (`Chunk Boundary & Piece Clamp`):**
   - Mọi `JigsawStructure` của Arcana World giới hạn `max_distance_from_center <= 80 blocks` và `size <= 5` bước nối mảnh, đảm bảo không bao giờ vượt quá giới hạn `8 chunks` của bộ nạp cấu trúc Minecraft 1.21.1 và không bị cắt cụt tường khi chunk biên chưa tải.

---

### 4.3. Đặc Tả Bảng Chiến Lợi Phẩm & Chống Farm Vô Hạn (`Loot Table Specification & Anti-Farm Rules`)

Mọi rương thưởng hầm ngục và hòm chiến lợi phẩm Vết Nứt tuân thủ chuẩn Loot Table của Minecraft 1.21.1, tách biệt rõ **Pool Tiến Trình Bảo Đảm (`Guaranteed Progression Pool` — luôn rơi 100%)** và **Pool Ngẫu Nhiên Theo Trọng Số (`Weighted Roll Pool`)**:

| Loot Table ID (`FINAL`) | Số Pools & Rolls (`STARTING_VALUE`) | Vật Phẩm Bảo Đảm 100% (`Guaranteed Pool 1`) | Vật Phẩm Quay Theo Trọng Số (`Weighted Pool 2`: `Item ID` [Weight]) | Khóa Tiến Trình & Cơ Chế Chống Farm Vô Hạn (`FINAL`) |
| :--- | :---: | :--- | :--- | :--- |
| **`arcanaworld:chests/corrupted_trial_ominous_vault`** | Pool 1: `1 Roll`<br>Pool 2: `3–4 Rolls` | `1× trial_heavy_ingot` (027)<br>`1× credit_token_100` (197) | `blueprint_induction_smelter` [25], `ancient_mold_exosuit` [15], `ominous_trial_vault_key` [20], `raw_storm_crystal` (2–4) [40], `terran_dense_plate` (1–2) [35] | Sử dụng cơ chế `Vault Block` gốc 1.21.1 lưu danh sách `rewarded_players (UUID)`: mỗi người chơi chỉ mở nhận thưởng Ominous Vault tại 1 lồng duy nhất 1 lần. |
| **`arcanaworld:chests/derelict_lab_f1`** *(Tầng 1)* | Pool 1: `1 Roll`<br>Pool 2: `3 Rolls` | `1× security_keycard_lvl2` (200) | `arcane_conductive_wire` (2–5) [45], `alchemical_catalyst_solvent` (1–3) [35], `instant_mana_capsule` (2–3) [40], `credit_token_1` (5–10) [50] | Rương cốt truyện sinh 1 lần theo Worldgen; thẻ từ `lvl2` nằm trong rương trung tâm có khóa bảo vệ. |
| **`arcanaworld:chests/derelict_lab_f2`** *(Tầng 2)* | Pool 1: `1 Roll`<br>Pool 2: `3 Rolls` | `1× security_keycard_lvl3` (201)<br>`1× research_black_box` (186) | `mutated_tissue_sample_jar` (1–2) [40], `neural_control_implant` [25], `blueprint_alchemical_centrifuge` [30], `credit_token_100` (1–2) [35] | Mở cửa Tầng 2 tiêu thụ độ bền thẻ `security_keycard_lvl2`; `research_black_box` gắn cờ nhiệm vụ theo UUID người mở. |
| **`arcanaworld:chests/derelict_lab_f3`** *(Tầng 3)* | Pool 1: `1 Roll`<br>Pool 2: `4 Rolls` | `1× live_pathogen_vial` (187)<br>`1× spatial_crystal_shard` (014) | `chaos_fleck_dust` (1–2) [35], `resonance_microchip` (1–2) [30], `bounty_contract_seal` [40], `credit_token_100` (2–3) [35] | Hòm cách ly Tầng 3 chỉ mở khóa sau khi Mini-Boss `void_stalker` trong phòng bị tiêu diệt (`Boss Lock`). |
| **`arcanaworld:chests/stormwatch_core_vault`** | Pool 1: `1 Roll`<br>Pool 2: `3 Rolls` | `2× raw_storm_crystal` (006)<br>`1× bottled_lightning_charge` (041) | `superconductor_ribbon` (1–2) [30], `gale_copper_ingot` (2–4) [45], `blueprint_mana_pylon` [25], `credit_token_100` [35] | Khoang lõi chỉ mở khi giải xong mạch tụ điện; có cooldown nạp lại tự nhiên `72.000 ticks` (3 ngày in-game) và giảm `70%` sản lượng từ lần mở thứ 2 trở đi. |
| **`arcanaworld:chests/geode_resonance_mine`** | Pool 1: `1 Roll`<br>Pool 2: `3 Rolls` | `2× magnetic_lodestone_core` (043)<br>`1× blueprint_hydraulic_densifier` (182) | `raw_terran` (3–6) [50], `spatial_crystal_shard` (1) [20], `terran_dense_plate` (1–2) [35], `credit_token_100` [30] | Rương tĩnh sinh 1 lần mỗi cấu trúc hầm mỏ; không tự tái tạo vật phẩm. |
| **`arcanaworld:chests/shattered_cryo_sanctum`** | Pool 1: `1 Roll`<br>Pool 2: `3 Rolls` | `2× glacium_ice_crystal` (007)<br>`1× cryo_coolant_canister` (042) | `enlightenment_tea` (1–2) [30], `anti_freeze_thaw_brew` (1–2) [40], `raw_gale_quartz` (2–4) [45], `credit_token_100` [30] | Hòm băng phong ấn mở 1 lần sau khi giải đố gương phản quang. |
| **`arcanaworld:chests/echo_survey_station`** | Pool 1: `1 Roll`<br>Pool 2: `3 Rolls` | `1× resonance_tuning_fork` (044)<br>`2× resonance_microchip` (030) | `void_matter_clump` (1) [20], `sound_dampening_fiber` (2–3) [40], `black_market_decryptor` [25], `credit_token_100` (1–2) [35] | Nếu người chơi làm kêu còi báo động quá 3 lần, hòm phụ tự khóa niêm phong trong `12.000 ticks`, chỉ còn hòm chính mở được sau khi tắt trạm điều khiển. |
| **`arcanaworld:chests/abyssal_research_vessel`** | Pool 1: `1 Roll`<br>Pool 2: `3 Rolls` | `1× abyssal_pearl_cluster` (009)<br>`1× ocean_depth_pressure_capsule` (045) | `aquatic_scuba_wetsuit` [20], `raw_aquamarine` (3–6) [50], `oxygen_bubble_gum` (2–4) [40], `credit_token_100` [30] | Hòm phong ấn đáy tàu mở 1 lần theo UUID người chơi (`Instanced Loot Container`). |
| **`arcanaworld:chests/arena_vault_t3`** *(Rift T3)* | Pool 1: `1 Roll`<br>Pool 2: `3 Rolls` | `1× spatial_crystal_shard` (014)<br>`1× bounty_contract_seal` (195) | `chaos_fleck_dust` (1–2) [40], `security_keycard_lvl2` [35], `credit_token_100` (2–3) [45], `instant_mana_capsule` (2–4) [40] | Cổng Rift T3 ngoài Overworld tự động tiêu biến sau khi hoàn thành phiên đấu (`Single-Clear Gate Collapse`). |
| **`arcanaworld:chests/arena_vault_t4`** *(Rift T4)* | Pool 1: `1 Roll`<br>Pool 2: `4 Rolls` | `1–2× synthetic_dragon_leather` (036)<br>`2× stabilized_energy_core` (032)<br>`1× credit_token_10000` (198) | `flame_forged_ingot` (4–6) [45], `blueprint_tier5_weapons` [30], `beast_evolution_catalyst` [25], `bounty_contract_seal` (2) [40] | Khóa theo `ArenaInstanceId` + `COMPLETED_LOOT_LOCKED`; cổng Rift T4 đóng vĩnh viễn sau khi hạ Boss. |
| **`arcanaworld:chests/arena_vault_t5`** *(Rift T5)* | Pool 1: `1 Roll`<br>Pool 2: `4 Rolls` | `1–2× primal_chaos_ingot` (029)<br>`1× law_comprehension_tome` (064)<br>`1× ancient_mold_chaos_blade` (184) | `void_matter_clump` (2–4) [45], `ancient_mold_exosuit` (185) [35], `credit_token_10000` (1–2) [40], `metamorphic_evolution_elixir` [20] | Yêu cầu tiêu hao `1× ominous_trial_vault_key` để mở cổng; đóng vĩnh viễn sau khi hoàn tất phiên đấu. |

---

## 5. NHÓM D — ĐIỂM TU LUYỆN TỰ NHIÊN (NATURAL CULTIVATION LANDMARKS — `IMP-018`)

Các địa điểm này là **Biome Features** (không phải tòa nhà nhân tạo), đóng vai trò là trạm hấp thụ linh khí tự nhiên cho phương thức **Environmental Cultivation** ([02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md)):
1. **Họng Phun Nham Thạch Cổ (`Volcanic Magma Vents` — `IMP-018`):** Sinh lộ thiên tại `Ashen Ember Barrens` ($Y = -16 \rightarrow +40$, đi kèm `arcanaworld:ore_ember_barrens_exposed`) và tầng Deepslate sâu ($Y = -64 \rightarrow -16$, đi kèm `arcanaworld:ore_ember_deep`). Cột đá Basalt rỉ dung nham và hạt lửa, tăng `+50%` tốc độ nhận EXP Hỏa hệ khi chiến đấu/khai thác quanh họng phun.
2. **Khe Nứt Nước Lạnh Vực Sâu (`Abyssal Cold Seeps`):** Sinh tại đáy `Abyssal Ocean Trench`. Các cột bọt khí phát sáng cung cấp oxy và tăng `+50%` tốc độ nhận EXP Thủy/Băng hệ.
3. **Đền Thờ Phong Nhãn Cổ (`Skyward Wind Shrine`):** Bệ đá cổ nhỏ trên đỉnh núi $Y > 190$. Luồng gió xoáy tự nhiên tăng `+50%` tốc độ nhận EXP Phong hệ.
4. **Vườn Đại Thụ Cổ Sinh (`Primeval Lush Grove`):** Khoang hang rêu phát sáng và hoa bào tử trong `Lush Caves`, tăng `+50%` tốc độ nhận EXP Mộc hệ.

---

## 6. NHÓM E — HỆ THỐNG CỔNG VẾT NỨT (RIFTS T1–T5), TÁCH BIỆT DIMENSION/BIOME ID & AN TOÀN PHIÊN ĐẤU — `LOCKED (IMP-018)`

### 6.1. Quy Chuẩn Tách Biệt Dimension ID và Biome ID (`LOCKED IMP-018`)
Để tránh lỗi xung đột Registry trong Minecraft 1.21.1 (`RegistryKey<Level>` vs `RegistryKey<Biome>`), hệ thống Đấu trường Vết Nứt sử dụng 2 định danh riêng biệt:
- **Dimension ID (`DimensionType` / `LevelStem`):** **`arcanaworld:rift_arena`**
- **Biome ID (`Biome` bên trong chiều không gian đó):** **`arcanaworld:rift_arena_biome`**

### 6.2. Cơ Chế Vận Hành & 4 Quy Tắc An Toàn Phiên Đấu (Boss Arena Safety & Session Lifecycle — Mục 9.5 File `11`)
1. **Không xuất hiện trong vùng Claim của người chơi:** Thuật toán sinh Cổng Vết Nứt trên Overworld kiểm tra bán kính `64 blocks` không có giường ngủ, rương hoặc khối máy móc do người chơi đặt.
2. **Rift Tier 1 – Tier 2 (Vết Rách Bề Mặt / Hang Động):** Kích hoạt trực tiếp tại chỗ với 3 đợt quái tinh anh nhỏ; mọi hiệu ứng địa hình tuân thủ `TemporaryBlockEntity`.
3. **Rift Tier 3 – Tier 5 (Cổng Dịch Chuyển Vào Đấu Trường `arcanaworld:rift_arena`):**
   - **Quy tắc 1 — Hồi Hương An Toàn Khi Crash / Logout / Khởi Động Lại Server (`Safe Return Guarantee`):** Trước khi dịch chuyển người chơi vào `arcanaworld:rift_arena`, Server ghi lại `ReturnAnchor(dimension, blockPos, yaw)` vào `PlayerDataComponent`. Nếu người chơi thoát mạng (Logout), mất kết nối (Crash) hoặc Server khởi động lại khi đang ở trong đấu trường và phiên đấu đã kết thúc/hết hạn, ngay khi đăng nhập lại người chơi được dịch chuyển an toàn về đúng `ReturnAnchor` trên Overworld (hoặc điểm Spawn nếu khối tại đó bị bít kín).
   - **Quy tắc 2 — Chống Nhân Đôi Thực Thể Boss (`Single Active Boss Lock`):** Mỗi Cổng Vết Nứt gắn với một `ArenaInstanceId (UUID)` duy nhất. Bản ghi `ArenaSessionManager` đảm bảo mỗi `ArenaInstanceId` chỉ khởi tạo **đúng 1 thực thể Boss (`bossSpawned = true`)**. Việc nhiều người chơi bước qua cổng cùng lúc hoặc tải lại chunk tuyệt đối không bao giờ gọi lệnh spawn Boss lần thứ hai.
   - **Quy tắc 3 — Chống Nhận Thưởng Kép (`Anti-Double-Loot Ledger`):** Khi Boss bị tiêu diệt (`HP <= 0`), phiên đấu chuyển sang trạng thái `COMPLETED_LOOT_LOCKED` trước khi sinh rương thưởng/vật phẩm rơi. Mọi gói tin sát thương đến trễ trong cùng tick hoặc lỗi tải lại thực thể đều bị bỏ qua, ngăn chặn 100% việc rơi chiến lợi phẩm 2 lần.
   - **Quy tắc 4 — Thu Dọn Đấu Trường Tự Động (`Instance Timeout & Wipe Cleanup`):** Sau khi hạ Boss, cổng hồi hương mở ra giữa sân trong `180 giây` (`3600 ticks`) trước khi tự động đưa toàn bộ người chơi về Overworld và giải phóng vùng nhớ đấu trường. Nếu cả tổ đội tử trận (`Party Wipe`), phiên đấu đóng lại sau `30 giây` và đặt lại cổng Rift ngoài Overworld về trạng thái chờ.

---

### 6.3. Vòng Đời Phiên Đấu Boss Arena Chi Tiết & Quy Tắc Solo / Co-op (`ArenaSession Lifecycle & Multiplayer Rules`)

Để đảm bảo trải nghiệm công bằng và không có kẽ hở khai thác trong môi trường Multiplayer, `ArenaSessionManager` quản lý từng phiên đấu theo cấu trúc dữ liệu và quy tắc sau:

1. **Cấu Trúc Bản Ghi `ArenaSession` (`ServerSavedData`):**
   - `sessionId (UUID)`: Mã định danh duy nhất của phiên đấu, gắn 1:1 với khối Cổng Vết Nứt ngoài Overworld.
   - `leaderUuid (UUID)` & `partyMembers (Set<UUID>)`: Danh sách người chơi đã đăng ký vào phiên (tối đa **`1–4 người chơi`** — `FINAL`).
   - `state (Enum)`: `CREATED` $\rightarrow$ `PREP_WINDOW (15s)` $\rightarrow$ `IN_PROGRESS` $\rightarrow$ `COMPLETED_LOOT_LOCKED` / `FAILED_WIPE` $\rightarrow$ `CLEANED_UP`.
   - `arenaOrigin (BlockPos)`: Tọa độ tâm sàn đấu trong `arcanaworld:rift_arena` (mỗi phiên cách nhau `1024 blocks` trên trục $X$, ngăn hoàn toàn việc 2 tổ đội nhìn thấy hoặc can thiệp lẫn nhau).
2. **Quy Tắc Tổ Đội, Khóa Cổng & Chống Xâm Nhập (`Party Lock & Late-Join Prevention` — `FINAL`):**
   - Khi người đầu tiên kích hoạt Cổng Rift Tier 3–5, cửa sổ tập hợp mở trong `15.0 giây`: chỉ những thành viên cùng tổ đội (hoặc đứng trong bán kính `12 blocks` quanh cổng được chủ phòng chấp thuận) mới được bước vào, tối đa **4 người chơi**.
   - Ngay khi hết `15.0 giây` hoặc khi Boss bắt đầu nhận sát thương (`state = IN_PROGRESS`), cổng bên ngoài chuyển sang trạng thái **`SEALED_IN_COMBAT`**: bất kỳ người chơi nào bên ngoài (kể cả đến sau) bấm vào cổng đều bị từ chối với thông báo *"Vết Nứt đang trong giao tranh khép kín"* và không được nhận thưởng.
3. **Công Thức Nhân Chỉ Số Boss Theo Tổ Đội (`Co-op Boss Scaling Formula`):**
   - Với $N \in \{1, 2, 3, 4\}$ là số người chơi được ghi nhận trong `partyMembers` lúc bắt đầu `IN_PROGRESS`:
     $$\text{HP}_{\text{Boss}}(N) = \text{HP}_{\text{Solo}} \times \bigl(1 + 0.35 \times (N - 1)\bigr)$$
     *(Cụ thể: 1 người = `100% HP`, 2 người = `135% HP`, 3 người = `170% HP`, 4 người = `205% HP`; sát thương đòn đánh của Boss tăng nhẹ $+10\% \times (N - 1)$ nhưng giữ nguyên tốc độ Telegraph).*
   - Chỉ số `HP_Boss(N)` được chốt lúc bước vào `IN_PROGRESS`; việc người chơi cố tình thoát ra vào lại giữa trận không làm giảm máu tối đa của Boss.
4. **Xử Lý Khi 1 Thành Viên Tử Trận Giữa Lúc Đồng Đội Đang Chiến Đấu (`Mid-Fight Player Death Rule`):**
   - Sau khi xử lý chuỗi cứu mạng hợp lệ, thành viên ALIVE nhận final lethal damage chuyển DOWNED nếu còn quyền được cứu trong phiên; khi đã dùng quyền cứu thì chuyển DEAD → OBSERVER. DOWNED không tính là tử trận thật. Bleedout timeout là TBD-ARENA-TIMEOUT.
     - DOWNED không gây sát thương, không hút aggro Boss, không dùng vật phẩm. DEAD chuyển OBSERVER để theo dõi trận, không được tái nhập cùng phiên; không tự chuyển observer thành ALIVE khi reconnect.
     - Đồng đội ALIVE cứu thành viên DOWNED bằng kênh **3.5 giây**, tiêu hao **35% Max Mana** của người cứu khi thành công, trả người được cứu về **40% Max HP**; tối đa **1 lần cứu thành công / thành viên / phiên**. Giữ quy tắc kênh không ngắt bởi sát thương; transaction idempotent, không trừ mana hai lần.
     - Nếu đồng đội còn sống tiêu diệt thành công Boss, thành viên đang ở trạng thái quan sát trong phòng vẫn được hồi sinh tự động và nhận đầy đủ phần thưởng của mình.
     - Chỉ khi **tất cả thành viên trong phòng cùng gục (`Party Wipe`)**, phiên đấu mới chuyển sang `FAILED_WIPE`, đưa cả đội về `ReturnAnchor` sau `30 giây`. Với mô hình mới, điều kiện wipe khi không còn ALIVE và cách kết thúc DOWNED còn lại cần chốt trong TBD-ARENA-WIPE; không giả định DOWNED đã là actual death.
5. **Xử Lý Mất Kết Nối & Thời Gian Chờ Kết Nối Lại `120 Giây` (`Disconnect Grace Period`):**
   - Nếu một thành viên mất kết nối (Disconnect) khi trận đấu đang `IN_PROGRESS`:
     - Nếu còn đồng đội đang chiến đấu: phiên đấu tiếp tục bình thường; người mất kết nối có **`120 giây` (`2400 ticks`)** để đăng nhập lại vào đúng phiên đấu (xuất hiện ở trạng thái bất tử ngắn `2.0s` tại rìa sàn đấu). Trạng thái ALIVE/DOWNED/DEAD/OBSERVER và reviveUsed được giữ trong ledger; DEAD chỉ được trở lại quan sát, không reset quyền cứu hoặc tạo mạng mới.
     - Nếu người chơi đi **Solo (1 người)** bị mất kết nối giữa trận: `ArenaSession` đóng băng thực thể Boss (`NoAI + Invulnerable`) trong tối đa **`120 giây`**. Nếu người chơi kết nối lại trong `120 giây`, trận đấu tiếp tục; nếu quá `120 giây` không quay lại, phiên đấu tự hủy (`FAILED_WIPE`), đặt lại cổng Rift ngoài Overworld và đưa người chơi về `ReturnAnchor` ngay khi đăng nhập.
6. **Phân Phối Chiến Lợi Phẩm Cá Nhân (`Instanced Per-Player Loot Distribution` — `FINAL`):**
   - Khi Boss bị hạ (`COMPLETED_LOOT_LOCKED`), rương thưởng `Arena Vault` giữa sân sinh bộ chiến lợi phẩm **độc lập cho từng UUID trong `partyMembers`** có đóng góp tối thiểu `5%` sát thương hoặc hỗ trợ/chịu đòn trong trận. Không ai có thể nhặt tranh phần thưởng của đồng đội.

---

### 6.4. Bảng Phân Cấp 5 Bậc Cổng Vết Nứt (Rift Tiers Progression)

| Bậc Rift | Hình Thức & Điều Kiện Mở | Yêu Cầu Cảnh Giới Khuyến Nghị | Thủ Lĩnh / Thử Thách Chính | Phần Thưởng Hoàn Thành (Loot Table) |
| :---: | :--- | :--- | :--- | :--- |
| **Tier 1** | Vết rách xanh lơ ngoài trời | Core Realm C1 (`Khai Mạch`) | 3 Đợt `ember_zombie`, `caustic_spider` | `credit_token_1`, `bounty_contract_seal`, Quặng thô T2, `instant_mana_capsule`. |
| **Tier 2** | Hố năng lượng vàng trong hang | Core Realm C2 (`Ngưng Ấn`) | 3 Đợt `storm_skeleton`, `terran_husk` | `credit_token_100`, Thỏi hợp kim T2–T3, `condensation_seal_pill`. |
| **Tier 3** | Cổng tím dẫn vào `arcanaworld:rift_arena` | Core Realm C3 (`Lập Văn`) | Mini-Boss **Hư Không Đồ Tể (`void_stalker`)** | `spatial_crystal_shard`, `chaos_fleck_dust`, `security_keycard_lvl2`, `credit_token_100`. |
| **Tier 4** | Cổng đỏ thẫm dẫn vào `arcanaworld:rift_arena` | Core Realm C4 (`Dựng Vực`) | World Boss **Hắc Hỏa Cự Xà (`flame_serpent_sovereign`)** | `synthetic_dragon_leather` (`eternal_temper`), `stabilized_energy_core`, Bản vẽ vũ khí T5, `credit_token_10000`. |
| **Tier 5** | Cổng đen sát Bedrock (Mở bằng `ominous_trial_vault_key`) | Core Realm C5–C6 (`Thiên Biến / Pháp Tắc`) | World Boss **Chúa Tể Hỗn Mang (`entropy_sovereign`)** | `primal_chaos_ingot`, `void_matter_clump`, `law_comprehension_tome`, `ancient_mold_chaos_blade`. |

---

## 7. QUY TRÌNH KIỂM THỬ WORLDGEN ĐA SEED & NÂNG CẤP THẾ GIỚI CŨ (`MULTI-SEED & LEGACY WORLD UPGRADE PROTOCOL`)

### 7.1. Quy Trình Kiểm Thử Đa Seed & Tương Thích Save Cũ
1. **Kiểm Thử Quét 10 Seed Độc Lập (`10-Seed Automated Structure Sweep`):**
   - Trước mỗi bản phát hành, chạy công cụ kiểm thử tự động trên 10 Seed cố định (xem chi tiết tại [10_BIOMES_CATALOG.md](./10_BIOMES_CATALOG.md)) trong phạm vi `[-4096, +4096]` blocks quanh tọa độ $(0, 0)$:
     - Xác nhận cả 10 công trình Custom đều xuất hiện tối thiểu `2 lần / Seed` trong bán kính `4096 blocks`.
     - Xác nhận `0%` trường hợp công trình của mod cắt đứt phòng cổng `Stronghold Portal Room` hoặc tâm `Ancient City`.
     - Kiểm tra ranh giới chunk (`Chunk Border Integrity`): nạp ngẫu nhiên các chunk chứa công trình theo thứ tự ngược chiều kim đồng hồ để đảm bảo không có mảnh Jigsaw nào bị cắt nửa.
2. **Quy Tắc Tương Thích Thế Giới Đã Tạo Trước Khi Cài Mod / Nâng Cấp Phiên Bản (`Legacy World & Save Migration Rules` — `FINAL`):**
   - **Không bao giờ sửa đổi hồi tố (`No Retro-Gen Destruction`) lên các chunk đã được sinh (`ChunkStatus.FULL`):** Mọi chunk đã được người chơi khám phá trước khi cài hoặc nâng cấp Arcana World được giữ nguyên 100% địa hình và công trình hiện có.
   - **Sinh mới tự nhiên tại Chunk Chưa Khám Phá (`Unexplored Chunk Seamless Generation`):** Khi người chơi di chuyển sang các vùng chunk mới chưa từng tải, `ArcanaBiomeParameterOverlay` và `StructureSets` tự động hoạt động mượt mà, nối địa hình với chunk cũ thông qua cơ chế `Blender` chuẩn của Minecraft 1.21.1.
   - **Lệnh Hỗ Trợ Quản Trị Server (`/arcanaworld spawn_rift` & `/arcanaworld locate_nearest_unexplored`):** Dành cho các máy chủ giữ map cũ lâu năm muốn gọi Cổng Vết Nứt tại vùng đất hoang đã tải mà không cần đi xa hàng chục nghìn blocks.

---

### 7.2. Ma Trận Kiểm Thử Worldgen & Đấu Trường Boss (Worldgen & Arena Test Matrix — Mục 11.6 File `11`)

| Mã Test | Kịch Bản Kiểm Thử (Test Case) | Hành Vi Kỳ Vọng Phía Server (Expected Behavior) |
| :--- | :--- | :--- |
| **WG-TEST-01** | **Kiểm tra tách biệt Dimension ID & Biome ID:** Gọi `/execute in arcanaworld:rift_arena run locate biome arcanaworld:rift_arena_biome`. | Lệnh thực thi thành công 100%, xác nhận Dimension `arcanaworld:rift_arena` chứa đúng Biome `arcanaworld:rift_arena_biome` mà không xung đột RegistryKey. |
| **WG-TEST-02** | **Kiểm tra phân bố 2 Placed Feature của `ember_ore`:** Quét 100 chunk tại `minecraft:plains` và 100 chunk tại `arcanaworld:ashen_ember_barrens`. | Tại `plains`, `ember_ore` chỉ xuất hiện ở $Y = -64 \rightarrow -16$ (`ore_ember_deep`); tại `ashen_ember_barrens`, `ember_ore` xuất hiện ở cả tầng sâu và tầng lộ thiên $Y = -16 \rightarrow +40$ (`ore_ember_barrens_exposed`). |
| **WG-TEST-03** | **Thoát mạng / Khởi động lại Server trong Boss Arena:** Người chơi bước vào `arcanaworld:rift_arena`, ngắt kết nối (Disconnect) hoặc khởi động lại Server khi phiên đấu đã đóng. | Khi đăng nhập lại, người chơi được dịch chuyển về đúng tọa độ `ReturnAnchor` trên Overworld, không bị kẹt trong chiều không gian trống. |
| **WG-TEST-04** | **Kiểm tra chống nhân đôi Boss (`Single Active Boss Lock`):** 4 người chơi trong tổ đội cùng bấm vào cổng Rift Tier 4 trong cùng 1 tick. | Cả 4 người chơi được đưa vào cùng 1 `ArenaInstanceId` và chỉ có duy nhất **1 thực thể `flame_serpent_sovereign`** được sinh ra. |
| **WG-TEST-05** | **Kiểm tra chống nhận thưởng kép (`Anti-Double-Loot`):** Hai người chơi tung đòn kết liễu đồng thời vào Boss trong cùng 1 Server tick. | Cờ `COMPLETED_LOOT_LOCKED` khóa tức thì ở sự kiện chết đầu tiên; chỉ sinh ra **1 bộ chiến lợi phẩm duy nhất**. |
| **WG-TEST-06** | **Kiểm tra chống sinh Rift phá căn cứ người chơi:** Thử kích hoạt sự kiện sinh Rift tự nhiên trong bán kính `64 blocks` quanh giường ngủ hoặc máy `induction_smelter` của người chơi. | Thuật toán từ chối vị trí trong căn cứ và tự động dời vị trí sinh Rift ra ngoài bán kính bảo vệ `64 blocks`. |
| **WG-TEST-07** | **Kiểm tra Co-op Scaling, Chết giữa trận & Chống người ngoài xâm nhập:** Tổ đội 3 người vào Rift T4 (`HP Boss = 170%`); 1 người chết giữa trận; 1 người thứ 5 bên ngoài bấm vào cổng. | Người chết chuyển sang `Arena Spectator Ghost` (đồng đội có thể kênh `3.5s` cứu dậy 1 lần); người thứ 5 bên ngoài bị chặn bởi trạng thái `SEALED_IN_COMBAT`. |
| **WG-TEST-08** | **Kiểm tra nâng cấp Thế giới cũ (`Legacy World Upgrade`):** Mở một save Minecraft 1.21.1 Vanilla đã có nhà cửa tại $(0,0)$, sau đó cài mod và đi tới vùng chunk mới chưa từng khám phá. | Toàn bộ chunk cũ quanh $(0,0)$ giữ nguyên vẹn 100%; các chunk mới sinh tự nhiên công trình và quặng Arcana World không lỗi biên địa hình. |

---

## 8. LIÊN KẾT PHỤ THUỘC CHÉO (CROSS-DOCUMENT DEPENDENCIES)

- **Bối cảnh 4 Thế lực & Kịch bản Xung đột Nhiệm vụ Trạm Nghiên Cứu:** Tham chiếu [01_GAME_LORE_AND_WORLD_SETTING.md](./01_GAME_LORE_AND_WORLD_SETTING.md).
- **Tiến trình Core Realm & Yêu cầu hạ Mini-Boss đột phá Cấp 5:** Tham chiếu [02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md).
- **Thẻ từ an ninh, Chìa khóa Ominous Vault, Bản vẽ máy móc & `ore_ember_deep`:** Tham chiếu [05_MATERIALS_AND_ITEM_CATALOG.md](./05_MATERIALS_AND_ITEM_CATALOG.md).
- **Khối `arcana_terminal`, `resonance_chamber`, `bulletin_board_terminal` đặt trong công trình:** Tham chiếu [06_BLOCKS_AND_MAGITECH_MACHINES.md](./06_BLOCKS_AND_MAGITECH_MACHINES.md).
- **Chi tiết AI, Chỉ số & 3 Phase của Mini-Boss / World Boss:** Tham chiếu [08_ENTITIES_MOBS_AND_BEAST_TAMING.md](./08_ENTITIES_MOBS_AND_BEAST_TAMING.md).
- **Danh mục Quần xã (Biomes) & Quy tắc $\le 12\%$ diện tích thế giới:** Tham chiếu [10_BIOMES_CATALOG.md](./10_BIOMES_CATALOG.md).

---

## 9. NHẬT KÝ THAY ĐỔI (CHANGE LOG)
- **v2.0.0:** Phân tách rõ 5 nhóm địa điểm Worldgen; khôi phục đầy đủ 4 cấu trúc Vanilla cải tạo từ tài liệu cũ; chuẩn hóa bảng thông số cho 10 công trình Custom; thiết lập cơ chế Pocket Boss Arena.
- **v2.1.0 (`IMP-018`):**
  - Chuẩn hóa tách biệt Dimension ID (`arcanaworld:rift_arena`) và Biome ID (`arcanaworld:rift_arena_biome`).
  - Đồng bộ dải độ cao $Y$ của `Volcanic Magma Vents` và `ember_ore` (`ore_ember_deep` ở $Y = -64 \rightarrow -16$ và `ore_ember_barrens_exposed` ở $Y = -16 \rightarrow +40$).
  - Bổ sung 4 Quy tắc An toàn Phiên đấu Boss Arena (Hồi hương khi Crash/Logout, Chống nhân đôi Boss, Chống nhận thưởng kép, Tự động dọn dẹp) và Ma trận Kiểm thử (`WG-TEST-01`..`06`).
- **v2.2.0 (`IMPLEMENTATION READY BASELINE` — Review P0–P2 Synchronized):**
  - Tách bạch 3 trạng thái (`Design Status`, `Parameter Status`, `Implementation Status`) và chuẩn hóa liên kết tương đối.
  - Bổ sung **Bảng Đăng ký Chuẩn Minecraft 1.21.1 (`Structure, StructureSet & TemplatePool Registry Table`)**, **Quy tắc Chống sinh đè / Chồng lấn cấu trúc (`Exclusion Zones & Slope Check`)** và **Đặc tả Bảng Chiến lợi phẩm (`Loot Table Specification & Anti-Farm Rules`)**.
  - Bổ sung **Vòng đời `ArenaSession` & Quy tắc Solo/Co-op (`1–4 người`, `+35% HP / người thêm`, `Instanced Per-Player Loot`, cứu đồng đội giữa trận, chờ kết nối lại `120s`)** cùng **Quy trình Kiểm thử Đa Seed & Nâng cấp Thế giới cũ (`WG-TEST-07`, `WG-TEST-08`)**.

