# ARCANA WORLD (`v2.2.0`) — LỘ TRÌNH TRIỂN KHAI TOÀN DIỆN TỪ HIỆN TRẠNG ĐẾN PHÁT HÀNH (`05_FULL_IMPLEMENTATION_ROADMAP`)

**Phiên bản tài liệu:** `2.2.0` — Exhaustive Technical Implementation Roadmap  
**Mục tiêu nền tảng:** Minecraft Java Edition `1.21.1` · Fabric Loader `0.16.5` · Fabric API `0.116.17+1.21.1` · Java `21`  
**Namespace chính thức:** `arcanaworld`  
**Trạng thái Triển khai Hiện tại:** Prototype Hỗn hợp (`38 file .java`, `5 file .bak`, `49 kỹ năng Hỏa/Thủy cũ`, `28 hệ cũ`, `104 dummy items`, `6 dummy blocks`) $\rightarrow$ Chuyển đổi sang **Chuẩn Kiến Trúc `v2.2.0` (`IMP-001`..`IMP-020` & `A-01`..`A-10`)**

---

## 0. TỔNG QUAN KIẾN TRÚC LỘ TRÌNH & ĐỒ THỊ PHỤ THUỘC KỸ THUẬT (PHASE DEPENDENCY ARCHITECTURE)

Toàn bộ dự án được chia thành **12 Phase (Phase 0 đến Phase 11)** bao phủ đầy đủ 20 nhóm công việc kỹ thuật từ dọn dẹp kho mã nguồn, tái cấu trúc 14 package chuẩn, hệ thống dữ liệu người chơi 3 trục, 17 hệ ma pháp (17 nội tại + 68 kỹ năng chủ động), kiến trúc VFX 3D đa lớp, 28 vũ khí + 17 công cụ + 10 bộ giáp, 216 vật phẩm + 35 phụ gia Magitech, 19 máy móc + 5 mô-đun nâng cấp, 12 thực thể + 2 World Boss 3-Phase + 3 Linh Thú (`1.35x`), 4 nghề nghiệp + NPC 3-Tab + Kinh tế 4 Phe, Worldgen 8 Biome (`<=12%`) + Đấu trường `rift_arena`, cho đến hoàn thiện GUI/HUD/Radial Wheel và nghiệm thu Multiplayer `20 TPS`.

### 0.1. Sơ Đồ Thứ Tự Phụ Thuộc Chặt Chẽ Giữa 12 Phase

```mermaid
flowchart TD
    P0["Phase 0: Repo & Asset Cleanup, 1.21.1 Datapack Fix & Build Foundation"]
    P1["Phase 1: Core 14-Package Architecture, Data Pipeline & Migration (schema 220)"]
    P2["Phase 2: Player Component, 3-Axis Progression, Anti-AFK Cultivation & Mana Economy"]
    P3["Phase 3: 17 Magic Schools, 17 Passives (Type A/B/C/D) & 68 Active Skills Engine"]
    P4["Phase 4: Multi-Layered 3D Skill VFX, BufferPool & FPS Culling (68 Skills + Boss Decals)"]
    P5["Phase 5: 28 Weapons (10 Archetypes), 17 Survival Tools & 10 Specialized Armors"]
    P6["Phase 6: 216 Items Catalog, Crafting Matrix & 35 Hybrid Magitech Infusions"]
    P7["Phase 7: 19 Magitech Functional Blocks, 8-State FSM & 5 Upgrade Modules"]
    P8["Phase 8: 12 Entities, 3-Phase World Bosses & 3 Spirit Beasts (1.35x Shared Budget)"]
    P9["Phase 9: 4 Urban Professions (36 Perks), 3-Tab NPC Menu & Faction/Credit Economy"]
    P10["Phase 10: 7 Ores, 8 Custom Biomes (<=12%), 14 Structures & Rift Arena Safety"]
    P11["Phase 11: GUI/HUD Overhaul, Radial Wheel, Client 3D Polish & Multiplayer Release Gate"]

    P0 --> P1
    P1 --> P2
    P2 --> P3
    P3 --> P4
    P2 --> P5
    P3 --> P5
    P5 --> P6
    P6 --> P7
    P3 --> P8
    P6 --> P8
    P7 --> P8
    P6 --> P9
    P7 --> P9
    P8 --> P9
    P7 --> P10
    P8 --> P10
    P4 --> P11
    P9 --> P11
    P10 --> P11
```

### 0.2. Giải Thích Lý Do Thứ Tự Phụ Thuộc Kỹ Thuật (Why Phase $N$ Must Precede Phase $N+1$)
1. **Vì sao `Phase 0` phải chạy trước `Phase 1`:** Hiện tại repo chứa 5 file `.java.bak`, 4 file `.png.bak`, hơn `6.5 MB` texture rác/quá khổ trong `src/main/resources/` (`raw_*.png` 1024×1024 RGB không trong suốt, `mana-bar.png` 2172×724) và lỗi đường dẫn Datapack số nhiều của Minecraft 1.20 (`data/arcanaworld/loot_tables/`, `data/minecraft/tags/blocks/`) khiến Minecraft 1.21.1 (Pack Format 48) bỏ qua hoàn toàn tag đào quặng và bảng rơi đồ. Nếu không dọn sạch và chuẩn hóa `build.gradle` ngay từ Phase 0, mọi kiểm thử build/datagen ở các Phase sau sẽ bị nhiễu.
2. **Vì sao `Phase 1` phải chạy trước `Phase 2`:** Class `ArcanaServerState.java` hiện tại là một "God Class" `1,849 dòng` giữ 16 biến `static Map<UUID, ...>` vi phạm trực tiếp Mục 3.2 `SYSTEM_ARCHITECTURE.md`. Phải thiết lập bộ khung 14 package chuẩn (`registry`, `data`, `component`, `mana`, `magic`, `combat`, `enchant`, `entity`, `spiritbeast`, `machine`, `profession`, `worldgen`, `network`, `config`), bộ nạp dữ liệu JSON (`SimpleSynchronousResourceReloadListener`), hệ thống `ArcanaDataMigration` (`LEGACY_ID_ALIASES`, `schema_version: 220`) và `PacketRateLimiter` trước khi viết bất kỳ logic nghiệp vụ nào.
3. **Vì sao `Phase 2` phải chạy trước `Phase 3, 5`:** Cả Hệ thống Kỹ năng Ma pháp (Phase 3) lẫn Vũ khí Bậc cao (Phase 5) đều phụ thuộc trực tiếp vào **3 Trục Tiến Trình Độc Lập** (`CoreRealm 1..6`, `ElementalRealm 1..4`, `SchoolMastery 1..1000`), bộ điều tiết `ManaEconomyManager` (`Mana Cost Reduction Cap = 40%`, `OOC Regen Cap = +150%`, `instant_mana_capsule` cửa sổ bão hòa `30.0s`), `CombatStateTracker` (`8.0s`) và `LifesavingPriorityResolver` (Chuỗi ưu tiên cứu mạng nguyên tử 4 bước).
4. **Vì sao `Phase 3` phải chạy trước `Phase 4`:** Client VFX (`Phase 4`) tuân thủ nguyên tắc **100% Server-Authoritative**: Client chỉ dựng hình khi nhận gói tin `s2c_spawn_procedural_vfx` từ `SkillExecutionEngine` kèm thông số hình học chuẩn (`CastTargetContext`, `range_meters`, `hitbox_dimensions`, `duration_ticks`) của 68 kỹ năng trong `Phase 3`.
5. **Vì sao `Phase 5` và `Phase 6` phải chạy trước `Phase 7, 8, 9`:** Các máy móc Magitech (Phase 7), Linh Thú/Boss (Phase 8) và Nghề nghiệp/NPC (Phase 9) cần toàn bộ **216 định danh vật phẩm (`001`–`216`)**, `ComponentType<T>` trên `ItemStack` (`forging_heat`, `arcana_infusions`, `machine_modules`, `spirit_beast_record`), 28 Vũ khí, 17 Công cụ, 10 Bộ giáp và 35 Phụ gia Magitech (`eternal_temper`) đã được đăng ký vào `Registries.ITEM`.
6. **Vì sao `Phase 7` và `Phase 8` phải chạy trước `Phase 10`:** Worldgen (Phase 10) cần 7 loại Quặng, 19 Khối chức năng (như `mana_pylon_node`, `anomaly_containment_vault` đặt trong cấu trúc), 12 Thực thể quái/Boss (`ember_zombie`, `void_stalker`, `flame_serpent_sovereign`, `entropy_sovereign`) để gắn vào Spawn Pool của 8 Quần xã dị biến, 10 Dungeon Custom và phiên đấu `arcanaworld:rift_arena`.
7. **Vì sao `Phase 11` đặt ở cuối cùng:** Giao diện `ArcanaHubScreen`, `ManaHudRenderer`, `SkillBarRenderer`, `RadialWheelOverlay` và bộ kiểm thử tích hợp Multiplayer (`20 TPS`, `<= 3.50 ms/tick`) cần toàn bộ dữ liệu từ Phase 0–10 để hiển thị trọn vẹn và chạy đủ 5 tầng kiểm chứng (`DOC`, `STATIC`, `BUILD`, `RUNTIME`, `MULTIPLAYER`).

---

## PHASE 0: REPOSITORY & ASSET CLEANUP, 1.21.1 DATAPACK FIX & BUILD FOUNDATION

### 1. Objective
Dọn dẹp triệt để các file sao lưu `.bak`, loại bỏ tài nguyên rác/quá khổ làm phình JAR hơn `6.5 MB`, sửa lỗi đường dẫn Datapack Minecraft `1.21.1` (`loot_table` và `tags/block` số ít), chuẩn hóa cấu hình `build.gradle` / `gradle.properties` lên `v2.2.0` và bổ sung cấu hình Fabric Data Generation.

### 2. Scope
- Cấu hình build: `gradle.properties`, `build.gradle`.
- Xóa các file `.bak` trong `src/main/java/`, `src/client/java/` và `src/main/resources/`.
- Di chuyển các file concept AI độ phân giải gốc (`1254×1254`, `2172×724`) không sử dụng khỏi `src/main/resources/` sang thư mục lưu trữ ngoài JAR; di chuyển công cụ `assets/texture/3d/blockbench-mcp/` sang `tools/blockbench-mcp/`.
- Sửa đường dẫn Datapack từ chuẩn 1.20 số nhiều sang chuẩn 1.21.1 số ít (`data/arcanaworld/loot_table/blocks/`, `data/minecraft/tags/block/mineable/pickaxe.json`).

### 3. Source Documents (`docs/integrated_rework/...`)
- `00_MASTER_INDEX.md` (Mục 1, 2, 6)
- `SYSTEM_ARCHITECTURE.md` (Mục 3.1, 8.2)
- `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` (Mục 10.3, 15.1)
- Báo cáo kiểm toán: `java_tc.md` (Mục 1, 2.3), `asset_tc.md` (Mục 1.3, 1.4, 2.2, 2.4, 2.6, 2.9)

### 4. Existing Code to Reuse (`KEEP` / `KEEP WITH MODIFICATION`)
- **`KEEP`:** `settings.gradle`, `src/main/resources/fabric.mod.json`, `src/main/resources/arcanaworld.mixins.json`, `src/main/resources/arcanaworld.client.mixins.json`.
- **`KEEP WITH MODIFICATION`:**
  - `gradle.properties`: Cập nhật `mod_version=2.2.0`.
  - `build.gradle`: Bổ sung khối `fabricApi { configureDataGeneration() }` cho package `com.arcanaworld.datagen`.

### 5. Code to Refactor (`REFACTOR`)
- Không重构 logic Java trong Phase 0 (chỉ chuẩn bị `build.gradle` và cấu trúc tài nguyên sạch).

### 6. Code to Replace (`REPLACE`)
- Thay thế 5 texture quặng thô `1024×1024 Format24bppRgb` không có nền trong suốt (`src/main/resources/assets/arcanaworld/textures/item/raw_{aquamarine,ember,gale_quartz,terran,verdant}.png`) bằng sprite pixel-art `32×32 Format32bppArgb` có nền alpha trong suốt.

### 7. Code to Remove (`REMOVE`)
- **5 file Java `.bak`:**
  1. `src/main/java/com/arcanaworld/server/ArcanaServerState.java.bak` (`84,610 B`)
  2. `src/main/java/com/arcanaworld/skill/SkillRegistry.java.bak` (`12,768 B`)
  3. `src/client/java/com/arcanaworld/client/input/SkillInputHandler.java.bak` (`7,794 B`)
  4. `src/client/java/com/arcanaworld/client/vfx/FireClientVfxRenderer.java.bak` (`212,978 B`)
  5. `src/client/java/com/arcanaworld/client/vfx/FireClientVfxRenderer.java.v1.bak` (`220,690 B`)
- **4 file Texture `.bak` trong `src/main/resources/assets/arcanaworld/textures/vfx/fire/`:**
  1. `magic_formation_core.png.bak`
  2. `magic_formation_core.png.v1.bak`
  3. `magic_formation_runes.png.bak`
  4. `magic_formation_runes.png.v1.bak`
- **4 file Texture GUI không sử dụng / quá khổ trong `src/main/resources/assets/arcanaworld/textures/gui/`:**
  1. `mana-bar.png` (`2172×724`, `1.30 MB` — không được gọi trong code)
  2. `mana-icon.png` (`1272×1237`, `1.95 MB`, RGB24 — không được gọi)
  3. `skill-frame-system.png` (`571×159`, `174 KB` — không được gọi)
  4. `skill-slot-frame.png` (`24×24`, `257 B` — đã thay bằng `skill-slot-atlas.png`)
- **5 file Emissive Ore không tham chiếu trong `src/main/resources/assets/arcanaworld/textures/block/`:**
  - `{aquamarine,ember,gale_quartz,terran,verdant}_ore_emissive.png` (di chuyển về kho lưu trữ staging).
- **4 file 2D Item PNG bị trùng bóng với model 3D trong `src/main/resources/assets/arcanaworld/textures/item/`:**
  - `{botanical_axe,ember_pickaxe,flamebound_sword,plasma_energy_revolver}.png` (model JSON thực tế trỏ vào `textures/item/blockbench/`).

### 8. New Classes/Packages Required
- `com.arcanaworld.datagen.ArcanaDataGenerator` (`DataGeneratorEntrypoint` khởi tạo sẵn cho `fabricApi.configureDataGeneration()`).

### 9. New Assets Required
- 5 sprite pixel-art `32×32` chuẩn RGBA cho `raw_aquamarine.png`, `raw_ember.png`, `raw_gale_quartz.png`, `raw_terran.png`, `raw_verdant.png`.
- Bản thu nhỏ `src/main/resources/assets/mod-logo.png` từ `1254×1254` (`1.20 MB`) xuống `256×256` (`< 30 KB`).

### 10. Existing Assets to Preserve
- Toàn bộ 30 texture VFX hệ Hỏa (`textures/vfx/fire/*.png`), `models/vfx/flame_serpent_projectile.bbmodel`, 4 texture GUI cốt lõi (`hud-bars.png`, `skill-slot-atlas.png`, `cultivation-orb.png`, `realm-badges.png`), `en_us.json`, `vi_vn.json`.

### 11. Asset Migration Tasks
- Đổi tên thư mục `src/main/resources/data/arcanaworld/loot_tables/blocks/` $\rightarrow$ `src/main/resources/data/arcanaworld/loot_table/blocks/` và bổ sung điều kiện `minecraft:survives_explosion` + `minecraft:apply_bonus` (Fortune) / `minecraft:match_tool` (Silk Touch) cho 5 bảng rơi quặng.
- Đổi tên thư mục `src/main/resources/data/minecraft/tags/blocks/mineable/pickaxe.json` $\rightarrow$ `src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json` và thêm `data/minecraft/tags/block/needs_iron_tool.json`.
- Di chuyển `d:\rpg-mod\assets\texture\3d\blockbench-mcp\` sang `d:\rpg-mod\tools\blockbench-mcp\` và cập nhật `.gitignore` chặn `node_modules/` và `*.bak`.

### 12. Dependencies
- Không có Phase tiền đề (đây là Phase nền móng đầu tiên).

### 13. Risks & Mitigations
- **Rủi ro:** Xóa nhầm hằng số `MANA_BAR_TEXTURE` hoặc `SKILL_FRAME_TEXTURE` đang khai báo (nhưng không gọi) trong `ArcanaUiTheme.java` gây lỗi biên dịch.
- **Giảm thiểu:** Đồng thời xóa 2 dòng khai báo hằng số chết (Line 21–22) trong `ArcanaUiTheme.java` khi dọn 4 file PNG GUI rác.

### 14. Acceptance Criteria
- `0` file `.bak` tồn tại trong toàn bộ cây thư mục `src/`.
- Dung lượng thư mục `src/main/resources/` giảm tối thiểu `5.0 MB` nhờ loại bỏ các ảnh AI raw `1024×1024` / `2172×724`.
- Đào 5 khối quặng trong Minecraft `1.21.1` bằng cúp sắt rơi đúng `raw_*` tương ứng.
- `./gradlew build` hoàn tất với `BUILD SUCCESSFUL`.

### 15. Test Plan
- **Static Check:** Quét toàn bộ `src/` xác nhận không còn file `*.bak`, không còn thư mục `data/*/loot_tables` hay `data/*/tags/blocks`, và mọi PNG trong `textures/item/` có kích thước $\le 64\times 64$ RGBA.
- **Build & Unit Test:** Chạy `./gradlew test build`.

### 16. Deliverables
- Bộ mã nguồn sạch `.bak`, cấu hình `build.gradle` + `gradle.properties` (`v2.2.0`), đường dẫn Datapack `1.21.1` chuẩn xác.

#### Danh Sách Task & Subtask Chi Tiết (Phase 0)
- **`TASK-P0-01`: Dọn dẹp file `.bak` và tài nguyên rác trong `src/`**
  - `Subtask P0-01.1`: Xóa 5 file `.java.bak` trong `src/main/java` và `src/client/java`.
  - `Subtask P0-01.2`: Xóa 4 file `.png.bak` trong `src/main/resources/assets/arcanaworld/textures/vfx/fire/`.
  - `Subtask P0-01.3`: Xóa `mana-bar.png`, `mana-icon.png`, `skill-frame-system.png`, `skill-slot-frame.png` trong `src/main/resources/assets/arcanaworld/textures/gui/` và xóa 2 hằng số không dùng ở `ArcanaUiTheme.java:21-22`.
  - `Subtask P0-01.4`: Di chuyển `assets/texture/3d/blockbench-mcp/` sang `tools/blockbench-mcp/` và cập nhật `.gitignore`.
- **`TASK-P0-02`: Sửa lỗi đường dẫn Datapack 1.21.1 (`loot_table` & `tags/block`) và chuẩn hóa 5 ảnh `raw_*`**
  - `Subtask P0-02.1`: Chuyển `data/arcanaworld/loot_tables/blocks/*.json` sang `data/arcanaworld/loot_table/blocks/*.json` kèm logic Silk Touch & Fortune chuẩn 1.21.1.
  - `Subtask P0-02.2`: Chuyển `data/minecraft/tags/blocks/mineable/pickaxe.json` sang `data/minecraft/tags/block/mineable/pickaxe.json` và tạo `needs_iron_tool.json`, `needs_diamond_tool.json`.
  - `Subtask P0-02.3`: Thay thế 5 ảnh `raw_{aquamarine,ember,gale_quartz,terran,verdant}.png` (`1024×1024 RGB`) bằng sprite pixel-art `32×32 RGBA` trong suốt và thu nhỏ `mod-logo.png` về `256×256`.
- **`TASK-P0-03`: Nâng cấp `gradle.properties` và `build.gradle` (`v2.2.0` + Datagen)**
  - `Subtask P0-03.1`: Đặt `mod_version=2.2.0` trong `gradle.properties`.
  - `Subtask P0-03.2`: Cấu hình `fabricApi { configureDataGeneration() }` trong `build.gradle` và tạo khung `ArcanaDataGenerator.java`.

---

## PHASE 1: CORE 14-PACKAGE ARCHITECTURE, DATA PIPELINE & MIGRATION FRAMEWORK (`schema_version: 220`)

### 1. Objective
Thiết lập cấu trúc **14 package chuẩn** theo Mục 3.1 `SYSTEM_ARCHITECTURE.md`, xây dựng hệ thống cấu hình `ArcanaServerConfig` (chứa các cổng quyết định `TBD-02-01`..`04` và `STARTING_VALUE`), bộ ghi log chống spam `ThrottledLogger`, bộ kiểm soát tần suất gói tin `PacketRateLimiter`, hệ thống nạp dữ liệu JSON (`SimpleSynchronousResourceReloadListener`) và bộ chuyển đổi dữ liệu cũ `ArcanaDataMigration` (`schema_version: 220`, `LEGACY_ID_ALIASES`).

### 2. Scope
- Khởi tạo đủ 14 package dưới `src/main/java/com/arcanaworld/`: `registry`, `data`, `component`, `mana`, `magic`, `combat`, `enchant`, `entity`, `spiritbeast`, `machine`, `profession`, `worldgen`, `network`, `config`, cùng `datagen`.
- Triển khai `ArcanaServerConfig`, `DebugAndProfilingConfig`, `ThrottledLogger`, `ArcanaDataMigration`, `PacketRateLimiter`, `ServerPacketValidator`.
- Đăng ký 6 `DataComponentType<T>` chuẩn Minecraft 1.21.1 trên `ItemStack` (`forging_heat`, `arcana_infusions`, `weapon_combo_state`, `machine_modules`, `spirit_beast_record`, `crafted_by_master_apothecary`).

### 3. Source Documents (`docs/integrated_rework/...`)
- `SYSTEM_ARCHITECTURE.md` (Mục 3.1, 3.2, 5.1, 5.2, 6.2, 6.3, 8.1, 8.2)
- `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` (Mục 10.1–10.5, 13.2)
- `05_MATERIALS_AND_ITEM_CATALOG.md` (Mục 6 — Bảng Migration ID)

### 4. Existing Code to Reuse (`KEEP` / `KEEP WITH MODIFICATION`)
- **`KEEP WITH MODIFICATION`:** `ArcanaWorld.java` (Giữ entrypoint `com.arcanaworld.ArcanaWorld` để khớp `fabric.mod.json`, ủy quyền khởi tạo cho các `*Registry` và `*Manager` trong 14 package).

### 5. Code to Refactor (`REFACTOR`)
- `ArcanaWorld.java`: Tách phần đăng ký mạng và lệnh `/arcana` sang `network/ArcanaNetworkRegistry.java` và `config/ArcanaDebugCommands.java` (bổ sung `/arcanadebug profile` và `/arcanadebug dump_state <player>` yêu cầu OP Level 2).

### 6. Code to Replace (`REPLACE`)
- Không thay thế trực tiếp class gameplay ở Phase 1, mà dựng các interface/manager mới để chuẩn bị tách `ArcanaServerState.java` ở Phase 2 & Phase 3.

### 7. Code to Remove (`REMOVE`)
- Xóa các lệnh phụ thuộc vào thanh `heat` đã bị bãi bỏ (`/arcana heat`, `/arcana addheat`) khỏi `ArcanaWorld.java`.

### 8. New Classes/Packages Required
- **`com.arcanaworld.config`:**
  - `ArcanaServerConfig.java` (Lưu và nạp JSON config cho `TBD-02-01` = `0.001`, `TBD-02-02` = Option A progressive, `TBD-02-03` = `[1.0, 1.5, 2.0, 2.5, 3.0]`, Global Caps).
  - `DebugAndProfilingConfig.java` (Bộ đo thời gian tick nanoTime cho 6 hệ thống con trên Server, cảnh báo nếu tổng $> 3.50\text{ ms/tick}$).
  - `ThrottledLogger.java` (Giới hạn tối đa 1 log mỗi `60 giây` cho cùng 1 mã lỗi `ARC-ERR-NET-*`, `ARC-ERR-DATA-*`, `ARC-ERR-ARENA-*`; cấm ghi log mỗi tick).
  - `ArcanaDebugCommands.java` (Lệnh `/arcanadebug profile`, `/arcanadebug dump_state <player>`, `/arcana realm <core 1..6> <elemental 1..4> <mastery 1..1000>`).
- **`com.arcanaworld.data`:**
  - `ArcanaDataMigration.java` (`SCHEMA_VERSION = 220`, bảng ánh xạ bất biến `LEGACY_ID_ALIASES`: `space` $\to$ `spatial`, `ancestral_blood` $\to$ `blood`, `arcana_induction_smelter` $\to$ `induction_smelter`, `hydraulic_crystal_densifier` $\to$ `hydraulic_densifier`, `unbreakable_dragon_scale` $\to$ `eternal_temper`, cùng 48 skill ID cũ sang 8 skill ID chuẩn của Hỏa/Thủy).
  - `ArcanaDataLoaders.java` (Đăng ký `ResourceManagerHelper.get(ResourceType.SERVER_DATA)` cho `skills/`, `infusions/`, `machines/`, `professions/`).
- **`com.arcanaworld.component`:**
  - `ArcanaDataComponents.java` (Đăng ký 6 `ComponentType<T>` của `ItemStack` vào `Registries.DATA_COMPONENT_TYPE`: `FORGING_HEAT`, `ARCANA_INFUSIONS`, `WEAPON_COMBO_STATE`, `MACHINE_MODULES`, `SPIRIT_BEAST_RECORD`, `CRAFTED_BY_MASTER_APOTHECARY`).
- **`com.arcanaworld.network`:**
  - `PacketRateLimiter.java` (Kiểm tra cửa sổ trượt theo UUID + Packet ID: `c2s_select_active_school` $\le 4/\text{s}$, `c2s_cast_active_skill` $\le 10/\text{s}$, `c2s_toggle_passive_stance` $\le 2/\text{s}$, `c2s_trigger_weapon_special` $\le 5/\text{s}$, `c2s_anvil_hammer_strike` $\le 4/\text{s}$, `c2s_spirit_beast_command` $\le 5/\text{s}$, `c2s_npc_service_action` $\le 4/\text{s}$).
  - `ServerPacketValidator.java` (Kiểm tra `player.isAlive()`, `!isHardCC(player)`, `world.isChunkLoaded(pos)`, `SkillGeometry.finite(vec)`).

### 9. New Assets Required
- Thư mục dữ liệu gốc `src/main/resources/data/arcanaworld/config/default_server_config.json`.

### 10. Existing Assets to Preserve
- Toàn bộ tài nguyên hiện có sau khi đã qua bước dọn dẹp Phase 0.

### 11. Asset Migration Tasks
- Khai báo alias tài nguyên cho 2 máy đổi tên (`arcana_induction_smelter` $\leftrightarrow$ `induction_smelter`, `hydraulic_crystal_densifier` $\leftrightarrow$ `hydraulic_densifier`) để cả save cũ và save mới đều đọc được blockstate/model.

### 12. Dependencies
- Phụ thuộc hoàn tất **Phase 0** (`TASK-P0-01`..`03`). Phải có nền tảng package, `ComponentType<T>`, `ArcanaDataMigration` và `PacketRateLimiter` trước khi xây dựng `ArcanaPlayerComponent` ở Phase 2.

### 13. Risks & Mitigations
- **Rủi ro:** Nâng cấp thế giới cũ chứa tên trường NBT cũ (`realmIndex 0..7`, `loadoutIds`, `space`, `ancestral_blood`) gây văng lỗi `Codec` khi đọc.
- **Giảm thiểu:** `ArcanaDataMigration` kiểm tra `nbt.getInt("schema_version") < 220`, tự động quy đổi `realmIndex (0..7)` sang `coreRealm = Math.clamp((realmIndex / 2) + 1, 1, 6)` và ánh xạ toàn bộ ID cũ qua `LEGACY_ID_ALIASES` kèm log `ARC-WARN-DATA-01`.

### 14. Acceptance Criteria
- Đủ 14 package chuẩn được khởi tạo và tuân thủ nghiêm ngặt quy tắc `Separation of Concerns` (không class Server nào import `net.minecraft.client.*`).
- 6 `ComponentType<T>` được đăng ký thành công vào `Registries.DATA_COMPONENT_TYPE`.
- `PacketRateLimiter` chặn chính xác các gói tin vượt ngưỡng và ghi log qua `ThrottledLogger` (tối đa 1 dòng/60s).

### 15. Test Plan
- **Unit Tests (`JUnit 5`):**
  - `ArcanaDataMigrationTest`: Kiểm tra ánh xạ 100% ID cũ (`space` $\to$ `spatial`, `ancestral_blood` $\to$ `blood`, `unbreakable_dragon_scale` $\to$ `eternal_temper`, `realmIndex 0..7` $\to$ `coreRealm 1..6`) và kẹp biên `Math.clamp`.
  - `PacketRateLimiterTest`: Giả lập gửi 15 gói `c2s_cast_active_skill` trong 1 giây, xác nhận 10 gói đầu `ALLOWED` và 5 gói sau `REJECTED_RATE_LIMIT`.

### 16. Deliverables
- Bộ khung 14 package, `ArcanaServerConfig`, `ThrottledLogger`, `ArcanaDataMigration`, `ArcanaDataComponents`, `PacketRateLimiter` và Unit Tests đi kèm.

#### Danh Sách Task & Subtask Chi Tiết (Phase 1)
- **`TASK-P1-01`: Thiết lập 14 Package chuẩn, `ArcanaServerConfig` & `ThrottledLogger`**
  - `Subtask P1-01.1`: Tạo cấu trúc 14 package và `ArcanaServerConfig.java` đọc/ghi JSON config với đầy đủ tham số `TBD-02-01..04`.
  - `Subtask P1-01.2`: Viết `ThrottledLogger.java` và `DebugAndProfilingConfig.java` đo thời gian thực thi mỗi tick của 6 hệ thống con.
- **`TASK-P1-02`: Triển khai `ArcanaDataComponents` (`ComponentType<T>`) & `ArcanaDataMigration` (`schema_version: 220`)**
  - `Subtask P1-02.1`: Tạo các `record` dữ liệu bất biến kèm `Codec` và `PacketCodec` cho 6 `ComponentType<T>` trên `ItemStack`.
  - `Subtask P1-02.2`: Viết `ArcanaDataMigration.java` chứa bảng `LEGACY_ID_ALIASES` và hàm nâng cấp NBT người chơi từ `schema < 220` lên `220`.
- **`TASK-P1-03`: Triển khai `PacketRateLimiter`, `ServerPacketValidator` & `ArcanaDebugCommands`**
  - `Subtask P1-03.1`: Viết `PacketRateLimiter.java` và `ServerPacketValidator.java`.
  - `Subtask P1-03.2`: Đăng ký lệnh `/arcanadebug profile` và `/arcanadebug dump_state <player>` trong `ArcanaDebugCommands.java`.

---

## PHASE 2: PLAYER DATA (`ArcanaPlayerComponent`), 3-AXIS PROGRESSION, ANTI-AFK CULTIVATION & MANA ECONOMY

### 1. Objective
Nâng cấp hệ thống dữ liệu người chơi từ mô hình 1 trục cũ (`realmIndex 0..7` + nút bấm GUI miễn phí + hồi `1% Mana / 60s`) sang kiến trúc **`ArcanaPlayerComponent` (`schema_version: 220`)** với **3 Trục Tiến Trình Độc Lập** (`CoreRealm 1..6`, `ElementalRealm 1..4`, `SchoolMastery 1..1000`), **4 Phương thức Tu luyện Chống AFK**, **Đột phá bằng Đan dược & Lôi Kiếp**, bộ điều tiết **`ManaEconomyManager`** (`Cost Reduction Cap 40%`, `OOC Regen Cap +150%`, Bão hòa viên nén Mana cửa sổ `30.0s`), **`CombatStateTracker` (`8.0s`)** và **`LifesavingPriorityResolver` (Chuỗi cứu mạng nguyên tử 4 bước)**.

### 2. Scope
- Package `com.arcanaworld.component`: `ArcanaPlayerComponent`, `ArcanaWorldSavedData`.
- Package `com.arcanaworld.mana`: `ManaEconomyManager`, `CombatStateTracker`, `ManaSaturationWindow`, `BaseInfrastructureBuffAggregator`.
- Package `com.arcanaworld.combat`: `LifesavingPriorityResolver`, `GlobalCombatCapValidator`.
- Package `com.arcanaworld.network`: `SyncPlayerArcanaS2CPayload` (`s2c_sync_player_arcana`), `SelectActiveSchoolC2SPayload` (`c2s_select_active_school`), nâng cấp `CultivationActionPayload`.

### 3. Source Documents (`docs/integrated_rework/...`)
- `02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md` (Toàn bộ Mục 1 đến Mục 8)
- `SYSTEM_ARCHITECTURE.md` (Mục 4.2, 4.3, 5.2, 6.1, 7.1)
- `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` (Mục 3.1–3.4, `IMP-005`, `IMP-013`, `IMP-014`)

### 4. Existing Code to Reuse (`KEEP` / `KEEP WITH MODIFICATION`)
- **`KEEP WITH MODIFICATION`:**
  - `src/main/java/com/arcanaworld/mixin/LivingEntityDamageMixin.java`: Giữ Mixin đầu vào trên `LivingEntity.damage`, chuyển hướng sang `CombatEventHandler` $\rightarrow$ `LifesavingPriorityResolver` & `CombatStateTracker`.

### 5. Code to Refactor (`REFACTOR`)
- `src/main/java/com/arcanaworld/server/ArcanaPersistentData.java` $\rightarrow$ Chuyển vào `com.arcanaworld.component.ArcanaPlayerComponent` & `ArcanaWorldSavedData` với `schema_version: 220` lưu đầy đủ 16 nhóm trường theo Mục 6.1 `SYSTEM_ARCHITECTURE.md`.
- `src/main/java/com/arcanaworld/skill/SkillLoadout.java` $\rightarrow$ Tái cấu trúc theo quy tắc **Dual-Gate**: 4 ô kỹ năng ma pháp của `activeSchool` (Core Realm 1 mở Ô 1, Core Realm 2 mở Ô 2, Core Realm 3 mở Ô 3 & Ô 4 Ultimate; kết hợp điều kiện `ElementalRealm 1..4` của hệ đó) + Ô 5 dành cho Kỹ năng Vũ khí Độc quyền (mở ở Core Realm 4).
- `src/main/java/com/arcanaworld/network/CultivationActionPayload.java` $\rightarrow$ Xóa hành vi bấm nút GUI cộng `+15% Qi` miễn phí; chuyển sang xác thực chất xúc tác đột phá (`meridian_opening_pill`..`law_comprehension_tome`), kiểm tra bồ đoàn `cultivation_meditation_mat` và khởi chạy thử thách đột phá (Lôi Kiếp 3 đợt ở C4, Mini-Boss ở C5, Tâm Ma ở C6).
- `src/client/java/com/arcanaworld/client/ArcanaClientState.java` $\rightarrow$ Đồng bộ gương trạng thái 3 trục, xóa `heat`, `waterFlow` và xóa file cục bộ `config/arcanaworld_loadout.txt`.

### 6. Code to Replace (`REPLACE`)
- `src/main/java/com/arcanaworld/network/ArcanaStatePayload.java` $\rightarrow$ Thay bằng `SyncPlayerArcanaS2CPayload` (`arcanaworld:s2c_sync_player_arcana`) hỗ trợ đồng bộ toàn phần khi Join/Respawn và đồng bộ Delta ($\Delta\text{Mana} \ge 1.0$) mỗi `20 ticks`.
- `src/main/java/com/arcanaworld/network/UpdateLoadoutPayload.java` $\rightarrow$ Thay bằng `SelectActiveSchoolC2SPayload` (`arcanaworld:c2s_select_active_school`, Cooldown đổi hệ `0.5s` / `10 ticks`, Rate Limit `4 gói/s`).

### 7. Code to Remove (`REMOVE`)
- Xóa phương thức `PlayerState.passiveRegen()` cũ (`1% mỗi 1200 ticks`) và các trường `heat`, `waterFlow` trong `ArcanaServerState.java`.

### 8. New Classes/Packages Required
- **`com.arcanaworld.component`:**
  - `ArcanaPlayerComponent.java` (Lưu trữ `coreRealm 1..6`, `coreRealmProgress`, `permanentBonusMana 0..50`, `awakenedSchools` tối đa 5, `activeSchool`, `elementalRealmMap`, `schoolMasteryMap`, `schoolSpecializationMap`, `passiveStanceMap`, `passiveChargeMap`, `passiveCooldownEndTickMap`, `skillCooldownEndTickMap` theo `world.getTime()` tuyệt đối, `ManaSaturationRecord`, `activeSpiritBeastUUIDs`, `riftArenaReturnAnchor`, `professionLevelMap`, `factionStandingMap`, `arcanaCreditBalance`).
- **`com.arcanaworld.mana`:**
  - `ManaEconomyManager.java`:
    - Bảng Max Mana & Regen theo Core Realm 1–6: C1 (`100 Mana`, OOC `1.5/s`, Combat `0.5/s`), C2 (`250`, `3.0/s`, `1.0/s`), C3 (`450`, `5.0/s`, `2.0/s`), C4 (`800`, `8.0/s`, `3.5/s`), C5 (`1500`, `11.5/s`, `4.8/s`), C6 (`3000`, `15.0/s`, `6.0/s`).
    - Công thức `EffectiveManaCost` khóa cứng **Global Mana Cost Reduction Cap = `40%`**.
    - Quy tắc `Regen Delay = 40 ticks` (`2.0s`) sau khi tung kỹ năng có `BaseManaCost >= 30`.
  - `CombatStateTracker.java`: Chuyển sang `IN_COMBAT` trong `160 ticks` (`8.0s`) khi gây hoặc nhận sát thương chiến đấu hợp lệ.
  - `BaseInfrastructureBuffAggregator.java`: Tính tổng thưởng hồi Mana OOC từ `mana_pylon_node` (`+100%` trong `16.0m`), `cultivation_meditation_mat` (`+100%`), `qi_gathering_incense` (`+50%`) — áp dụng `max()` cho các khối cùng loại và cắt trần ở **`+150%` (`OOC Regen Cap`)**.
  - `ManaSaturationWindow.java`: Quản lý cửa sổ `30.0s` (`600 ticks`) và Cooldown nhóm `6.0s` (`120 ticks`) của `instant_mana_capsule` (Viên 1–2: `100%` = `60 Mana`; Viên 3–4: `50%` = `30 Mana`; Viên 5+: `25%` = `15 Mana`).
- **`com.arcanaworld.combat`:**
  - `LifesavingPriorityResolver.java`: Khối xử lý nguyên tử 4 bước khi $\text{HP} \le 0$ (trừ Void/`/kill`), đặt khóa `lifesavingGraceLockEndTick = now + 200` (`10.0s`):
    1. `arcanaworld:light_last_bastion` (Active school == `light`, ICD `900.0s` $\to$ Giữ `10% Max HP`).
    2. Phụ gia Giáp `arcanaworld:last_stand` (ICD `180.0s` $\to$ Tạo lá chắn `15% Max HP` trong `4.0s`).
    3. Phụ kiện `arcanaworld:phoenix_rebirth_feather_charm` (Item 093, ICD `900.0s` $\to$ Hồi `25% Max HP` + xóa Burn/Poison).
    4. `minecraft:totem_of_undying` của Vanilla.
  - `GlobalCombatCapValidator.java`: Kiểm tra và kẹp mọi chỉ số theo trần toàn cục (Resistance $\le 75\%$, Armor Pen $\le 40\%$, Move Speed Bonus $\le +35\%$, Mana Cost Reduction $\le 40\%$, OOC Regen $\le +150\%$).

### 9. New Assets Required
- Âm thanh thông báo cạn Mana `arcanaworld:ui.mana_depleted` và âm thanh chuyển hệ Radial Wheel trong `sounds.json`.

### 10. Existing Assets to Preserve
- `textures/gui/hud-bars.png`, `textures/gui/cultivation-orb.png`, `textures/gui/realm-badges.png`.

### 11. Asset Migration Tasks
- Không có di chuyển asset lớn ở Phase 2 (sử dụng lại `realm-badges.png` cho 6 Core Realms).

### 12. Dependencies
- Phụ thuộc hoàn tất **Phase 1** (`ArcanaDataMigration`, `PacketRateLimiter`). Phải hoàn thành trước **Phase 3** vì mọi kỹ năng và nội tại đều gọi `ArcanaPlayerComponent`, `ManaEconomyManager` và `LifesavingPriorityResolver`.

### 13. Risks & Mitigations
- **Rủi ro:** Người chơi relog để xóa Cooldown kỹ năng, xóa ICD `900s` của `light_last_bastion` hoặc xóa bộ đếm bão hòa thuốc Mana `30.0s`.
- **Giảm thiểu:** Lưu mọi mốc thời gian kết thúc Cooldown và `windowStartTick` bằng `ServerWorld.getTime()` tuyệt đối trong NBT; khi `PlayerRespawn`, khôi phục đúng `50% TotalMaxMana`, xóa CD của Skill 1–3 nhưng giữ nguyên CD của Ultimate (Skill 4) và toàn bộ Passive ICD.

### 14. Acceptance Criteria
- 3 trục tiến trình (`CoreRealm 1..6`, `ElementalRealm 1..4`, `SchoolMastery 1..1000`) lưu/tải chính xác qua NBT (`schema_version: 220`).
- Công thức giảm Mana Cost không bao giờ vượt quá `40%` dù cộng dồn Mastery (`-20%`), Beacon (`-15%`), Giáp và Enchant.
- Hồi Mana OOC không bao giờ vượt quá `+150%` ngay cả khi đặt 10 trụ `mana_pylon_node` cạnh nhau.
- Sử dụng 5 viên `instant_mana_capsule` liên tiếp (mỗi `6.0s`) trong cửa sổ `30.0s` hồi chính xác `60, 60, 30, 30, 15 Mana`.
- Khi người chơi có đủ cả 4 cơ chế cứu mạng nhận sát thương chí tử, chỉ duy nhất Bước 1 (`light_last_bastion`) kích hoạt, 3 cơ chế còn lại giữ nguyên.

### 15. Test Plan
- **Unit & GameTests (`MANA-TEST-01..04`, `PAS-TEST-05`, `PAS-TEST-09`):**
  - `MANA-TEST-01`: Kiểm tra trần giảm Mana Cost `40%` và chi phí tối thiểu `MinSkillCost`.
  - `MANA-TEST-02`: Kiểm tra trần OOC Regen `+150%` và quy tắc không cộng dồn nhiều Pylon/Mat cùng loại.
  - `MANA-TEST-03`: Kiểm tra cửa sổ bão hòa `30.0s` của `instant_mana_capsule` (`100% -> 100% -> 50% -> 50% -> 25%`).
  - `MANA-TEST-04`: Kiểm tra chuyển trạng thái `IN_COMBAT` (`8.0s`) và `Regen Delay` (`2.0s`).
  - `PAS-TEST-09`: Kiểm tra nguyên tử 4 bước của `LifesavingPriorityResolver`.

### 16. Deliverables
- `ArcanaPlayerComponent`, `ManaEconomyManager`, `CombatStateTracker`, `BaseInfrastructureBuffAggregator`, `ManaSaturationWindow`, `LifesavingPriorityResolver`, `GlobalCombatCapValidator`, gói tin `s2c_sync_player_arcana` & `c2s_select_active_school`.

#### Danh Sách Task & Subtask Chi Tiết (Phase 2)
- **`TASK-P2-01`: Xây dựng `ArcanaPlayerComponent` (3 Trục Tiến Trình & Dual-Gate Loadout)**
  - `Subtask P2-01.1`: Lập trình `ArcanaPlayerComponent.java` với đầy đủ trường dữ liệu `schema_version: 220` và tích hợp `ArcanaDataMigration`.
  - `Subtask P2-01.2`: Cập nhật `SkillLoadout.java` sang cơ chế Dual-Gate (4 ô phép của `activeSchool` + 1 ô vũ khí mở ở Core Realm 4) và xử lý gói tin `SelectActiveSchoolC2SPayload` (`CD 0.5s`).
  - `Subtask P2-01.3`: Lập trình 4 nhánh chuyên môn hóa Mastery ở Lv 250 / 500 / 750 (`Offensive`, `Mana Efficiency`, `Control`, `Utility` — tuyệt đối không giảm ICD nội tại theo `IMP-005`).
- **`TASK-P2-02`: Triển khai `ManaEconomyManager`, `CombatStateTracker` & Bão hòa `instant_mana_capsule`**
  - `Subtask P2-02.1`: Viết `CombatStateTracker.java` (`160 ticks` combat tag) và `BaseInfrastructureBuffAggregator.java` (`OOC Regen Cap +150%`).
  - `Subtask P2-02.2`: Viết `ManaEconomyManager.java` (`Cost Reduction Cap 40%`, `Regen Delay 40 ticks`, Respawn `50% Max Mana`).
  - `Subtask P2-02.3`: Viết `ManaSaturationWindow.java` xử lý cửa sổ `30.0s` và cooldown `6.0s` cho thuốc hồi Mana.
- **`TASK-P2-03`: Triển khai `LifesavingPriorityResolver` (4 bước nguyên tử) & Anti-AFK Cultivation**
  - `Subtask P2-03.1`: Viết `LifesavingPriorityResolver.java` và kết nối vào `LivingEntityDamageMixin`.
  - `Subtask P2-03.2`: Lập trình bộ kiểm tra Tu luyện Chống AFK (giảm hiệu suất trên `cultivation_meditation_mat` sau mỗi 5 phút đứng yên) và điều kiện Đột phá Core Realm 1–6.

---

## PHASE 3: 17 MAGIC SCHOOLS, 17 PASSIVES (`Type A/B/C/D`) & 68 ACTIVE SKILLS ENGINE

### 1. Objective
Thay thế hoàn toàn 28 hệ cũ và 49 kỹ năng Hỏa/Thủy/Thổ prototype (cùng class `FireBalance.java` vi phạm `IMP-006` và `FireBlockInteractionPolicy.java` phá hủy địa hình vĩnh viễn) bằng **17 Hệ Ma Pháp chính thức**, **17 Nội Tại thuộc 4 Kiến Trúc (`Type A: 4, Type B: 4, Type C: 6, Type D: 3`)**, **68 Kỹ Năng Chủ Động** đọc từ JSON (`SkillDefinition Schema`), công thức sát thương theo Vai trò (`RoleBasedDamageCalculator` với `Tier Multiplier = 1.00x`), **11 Hiệu ứng Trạng thái (`StatusEffect`)**, **6 Phản ứng Nguyên tố (`ICD 3.0s`/mục tiêu)** và hệ thống **`TemporaryBlockEntity` (`Max 24 blocks/player`, hoàn nguyên sau `5.0s`)**.

### 2. Scope
- Package `com.arcanaworld.magic`: `MagicSchoolRegistry` (17 hệ), `ArcanaPassiveHandler` (vòng đời 5 bước + 17 cài đặt nội tại), `SkillDefinition`, `SkillRegistry` (68 kỹ năng + JSON Loader), `SkillExecutionEngine`, `SkillTargetingSupport`, `ElementalReactionManager`, `TemporaryBlockManager`.
- Package `com.arcanaworld.registry`: `ArcanaStatusEffects` (11 `StatusEffect` chuẩn).
- Package `com.arcanaworld.combat`: `RoleBasedDamageCalculator`, `DiminishingCCTracker`.
- Package `com.arcanaworld.network`: `CastActiveSkillC2SPayload` (`c2s_cast_active_skill`), `TogglePassiveStanceC2SPayload` (`c2s_toggle_passive_stance`).

### 3. Source Documents (`docs/integrated_rework/...`)
- `03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md` (Toàn bộ Mục 1 đến Mục 9)
- `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` (Phần II, Phần III, `IMP-001`..`IMP-006`)
- `SYSTEM_ARCHITECTURE.md` (Mục 4.1, 4.3, 5.2, 7.2)

### 4. Existing Code to Reuse (`KEEP` / `KEEP WITH MODIFICATION`)
- **`KEEP`:**
  - `src/main/java/com/arcanaworld/skill/SkillGeometry.java` (Giữ nguyên các hàm toán học `handOrigin`, `finite`, `aimPoint`, `projectileTarget`, `groundTarget`, `inSphere`, `inCone`).
- **`KEEP WITH MODIFICATION`:**
  - `src/main/java/com/arcanaworld/skill/CastTargetContext.java`: Cập nhật `isPlayerFollowingSkill` và `isGroundTargetedSkill` đọc từ trường `targetType` của `SkillDefinition` thay vì danh sách chuỗi cứng của 24 skill Hỏa cũ.
  - `src/main/java/com/arcanaworld/server/FireSkillSupport.java` $\rightarrow$ Đổi tên/chuyển vào `com.arcanaworld.magic.SkillTargetingSupport.java` (giữ toàn bộ thuật toán `dash` leo bậc thang `0.6m`, `inRadius`, `inCone` có kiểm tra Line-of-Sight và sắp xếp khoảng cách cắt trần `maxTargets`).
  - `src/main/java/com/arcanaworld/server/FireVfx.java` & `WaterVfx.java` $\rightarrow$ Hợp nhất thành `SkillSoundAndParticleAccents.java` phát âm thanh Server cho 68 kỹ năng.

### 5. Code to Refactor (`REFACTOR`)
- `src/main/java/com/arcanaworld/skill/MagicSchool.java` & `MagicSchoolRegistry.java`: Xóa 13 hệ cũ bị loại bỏ (`healing`, `mind`, `blessing`, `wraith`, `mutation`, `primordial`, `void`, `summoning`, `law`, `life_death`, `fate`, `absolute_void`, `astral`), đổi `space` $\to$ `spatial`, `ancestral_blood` $\to$ `blood`, bổ sung `gravity` & `chrono` để khóa đúng **17 Hệ Ma Pháp** chia theo 4 cụm Tier.
- `src/main/java/com/arcanaworld/skill/ArcanaSkill.java` & `SkillTuning.java` $\rightarrow$ Hợp nhất thành `SkillDefinition.java` khớp 100% với JSON Schema tại Mục 3.4 File `03`.
- `src/main/java/com/arcanaworld/server/ArcanaServerState.java`, `FireSkillEngine.java`, `WaterSkillEngine.java` $\rightarrow$ Tách thành `SkillExecutionEngine.java` thực thi 6 nhóm `Cast Archetype` (`01. Instant`, `03/09. Sequential/Multi-Point`, `06/07/10. Ground Eruption/Wall`, `05/14. Skyfall/Constellation`, `08/11/15. Chain/Transformation/Recursive`, `02/04/12/13. Suspension/Zone/Summoning`) cho toàn bộ **68 Kỹ năng chủ động**, kèm giới hạn cứng phía Server (`Max 12 Projectiles/player`, `Max 16 AoE Targets`, `Max 2 Active Zones/player`, `Max 24 TempBlocks/player`).

### 6. Code to Replace (`REPLACE`)
- `src/main/java/com/arcanaworld/server/FireBlockInteractionPolicy.java` $\rightarrow$ Thay thế hoàn toàn bằng `TemporaryBlockManager.java` và `TemporaryBlockEntity.java` (sử dụng `PriorityQueue` theo `expireTick`, tối đa `24 khối/người chơi`, tự hoàn nguyên về block gốc sau `5.0s` hoặc ngay khi chunk unload / người chơi disconnect; cấm ghi đè block có `BlockEntity`, Bedrock hoặc vùng Claim).
- `src/main/java/com/arcanaworld/server/FireCombatHooks.java` $\rightarrow$ Thay thế bằng `ArcanaPassiveHandler.java` (17 nội tại) và `RoleBasedDamageCalculator.java`.
- `src/main/java/com/arcanaworld/skill/SkillRegistry.java` $\rightarrow$ Thay thế 49 kỹ năng tĩnh bằng bộ nạp 68 file JSON trong `data/arcanaworld/skills/<skill_id>.json`.
- `src/test/java/com/arcanaworld/FireSkillSystemTest.java` $\rightarrow$ Thay thế bằng `MagicSystemAndPassiveTest.java` kiểm chứng 17 hệ, 17 nội tại, 68 kỹ năng và công thức `Tier Multiplier = 1.00x`.

### 7. Code to Remove (`REMOVE`)
- **`src/main/java/com/arcanaworld/skill/FireBalance.java` (`151 dòng`):** Xóa vĩnh viễn vì nhân sát thương theo Tier (`1.5x..3.0x` — vi phạm trực tiếp `IMP-006`), nhân bán kính AoE lên `32m` và cho phép phá hủy địa hình vĩnh viễn (`fallingEmberDestroysTerrain = true`).
- Xóa test `tierMultipliersAreMonotoneAndAppliedOnlyOnce` trong `SkillGeometryTest.java`.

### 8. New Classes/Packages Required
- **`com.arcanaworld.magic`:**
  - `ArcanaPassiveHandler.java`: Giao diện vòng đời 5 phương thức (`activate`, `suspend`, `resume`, `reset`, `onEvent`) và 4 lớp cơ sở trừu tượng:
    - `TypeAAlwaysActivePassive` (`fire_ember_affinity`, `wind_lightness`, `poison_toxic_affinity`, `spatial_stability`)
    - `TypeBManualStancePassive` (`metal_guard_assault` CD `6.0s`, `sound_resonance_modes` CD `6.0s`, `gravity_polarity` CD `7.0s`, `shadow_veil_assault` CD `8.0s`; Lv 750 Utility giảm `1.0s`)
    - `TypeCConditionalPassive` (`water_tidal_response` ICD `8s`, `earth_stone_anchor` ICD `14s`, `plant_living_bark` ICD `45s`, `ice_frost_reaction` ICD `8s`, `light_last_bastion` ICD `900s`, `blood_sanguine_instinct` ICD `20s`)
    - `TypeDAccumulationPassive` (`lightning_voltage_reservoir` Max `100` / ICD `14s`, `chrono_temporal_rhythm` Max `3`, `chaos_entropy_cycle` Max `3` / ICD `16s` — chặn tích điểm trên `spirit_training_dummy` và thực thể bất tử, tự suy giảm sau `5.0s` rời giao tranh).
  - `SkillDefinition.java` & `SkillJsonLoader.java` (Đọc và xác thực 68 file JSON kỹ năng).
  - `SkillExecutionEngine.java` (Quản lý Cast Time, quy tắc ngắt chiêu `Interrupt Contract` hoàn trả `50% Mana` / chịu `30% CD` nếu ngắt trong nửa đầu thời gian niệm Skyfall, thực thi 68 kỹ năng).
  - `ElementalReactionManager.java` (Thực thi 6 phản ứng nguyên tố: `reaction_conductive_arc`, `reaction_permafrost_snap`, `reaction_wildfire_bloom`, `reaction_septic_hemorrhage`, `reaction_gravitational_slingshot`, `reaction_harmonic_shatter` kèm khóa `lastElementalReactionTick` ICD `3.0s`/mục tiêu).
  - `TemporaryBlockManager.java` & `TemporaryBlockEntity.java` (Quản lý tối đa 24 khối tạm thời/người chơi cho `fire_meteor_cataclysm`, `earth_bulwark_wall`, `ice_glacial_wall`, `chaos_genesis_collapse`).
- **`com.arcanaworld.registry`:**
  - `ArcanaStatusEffects.java`: Đăng ký 11 hiệu ứng vào `Registries.STATUS_EFFECT` (`burn`, `wet`, `chill`, `freeze`, `rooted`, `electrocuted`, `acid_corrosion`, `bleeding`, `grounded`, `temporal_slow`, `entropy_mark`).
- **`com.arcanaworld.combat`:**
  - `RoleBasedDamageCalculator.java`: Thực thi $\text{FinalDamage} = \text{BaseDamage}_{\text{Skill}} \times (1.0 + \text{MasteryDamageBonus}) \times \text{AllowedModifiers}$ (PvE `1.0x`, PvP `0.75x`).
  - `DiminishingCCTracker.java`: Giảm bậc thời lượng CC trên Boss (`100% -> 50% -> 25% -> Miễn nhiễm 8.0s` / `10.0s Unstoppable`).

### 9. New Assets Required
- **68 file JSON định nghĩa kỹ năng:** `src/main/resources/data/arcanaworld/skills/<skill_id>.json` tuân thủ `SkillDefinition Schema`.
- **2 icon Hệ Ma Pháp còn thiếu** trong `src/main/resources/assets/arcanaworld/textures/gui/schools/`: `gravity.png` (`64×64`), `chrono.png` (`64×64`).
- **60 icon Kỹ năng chủ động (`64×64`)** cho 15 hệ còn lại (mỗi hệ 4 icon) trong `textures/gui/skills/<school>/<skill_id>.png`.

### 10. Existing Assets to Preserve
- 15 icon Hệ Ma Pháp hiện có trong `textures/gui/schools/` (`fire`, `water`, `earth`, `wind`, `plant`, `lightning`, `ice`, `metal`, `poison`, `light`, `shadow`, `sound`, `chaos`, cùng `space` và `ancestral_blood` sau khi đổi tên).
- Các icon kỹ năng Hỏa và Thủy hiện có trong `textures/gui/skills/fire/` và `water/`.

### 11. Asset Migration Tasks
- Trong `textures/gui/schools/`:
  - Đổi tên/sao chép `space.png` $\rightarrow$ `spatial.png` và `ancestral_blood.png` $\rightarrow$ `blood.png`.
  - Xử lý tách nền alpha trong suốt cho 3 file bị đặc nền vuông RGB (`earth.png`, `plant.png`, `wind.png`).
  - Lưu trữ (Archive) 13 file icon của 13 hệ đã bị loại bỏ khỏi `src/main/resources/`.
- Trong `textures/gui/skills/fire/` và `water/`:
  - Ánh xạ 4 icon đẹp nhất của Hỏa sang `fire_spark_slash.png`, `fire_thermal_vortex.png`, `fire_serpent_surge.png`, `fire_meteor_cataclysm.png` và 4 icon đẹp nhất của Thủy sang `water_jet_needle.png`, `water_bubble_prison.png`, `water_tidal_wave.png`, `water_leviathan_maelstrom.png`; lưu trữ các icon của 20 skill cũ mỗi hệ.

### 12. Dependencies
- Phụ thuộc hoàn tất **Phase 2** (`ArcanaPlayerComponent`, `ManaEconomyManager`, `LifesavingPriorityResolver`). Phải hoàn thành trước **Phase 4** (VFX) và **Phase 8** (Boss/Entities).

### 13. Risks & Mitigations
- **Rủi ro:** Tường `TemporaryBlockEntity` (`earth_bulwark_wall`, `ice_glacial_wall`) bị kẹt vĩnh viễn trên bản đồ khi chunk unload hoặc server tắt đột ngột.
- **Giảm thiểu:** `TemporaryBlockManager` lắng nghe cả `ServerChunkEvents.CHUNK_UNLOAD`, `ServerPlayConnectionEvents.DISCONNECT` và `ServerLifecycleEvents.SERVER_STOPPING` để gọi `restoreAllOriginalBlocks()` trước khi thế giới lưu đĩa.

### 14. Acceptance Criteria
- Đăng ký chính xác **17 Hệ Ma Pháp**, **17 Nội Tại**, **68 Kỹ Năng Chủ Động**, **11 Status Effects** và **6 Elemental Reactions**.
- Không còn class `FireBalance.java`; mọi hệ từ Tier 1 đến Tier 4 đều có `Tier Multiplier = 1.00x`.
- Toàn bộ 10 kịch bản biên trong Mục 9 File `03` (`PAS-TEST-01`..`10`) vượt qua kiểm thử.
- Thời gian xử lý Server của hệ thống Nội tại & Kỹ năng giữ ở mức `<= 0.80 ms/tick` (với 20 người chơi).

### 15. Test Plan
- **Unit & GameTests (`PAS-TEST-01` đến `PAS-TEST-10` & `CMB-TEST-01`):**
  - `PAS-TEST-01`: Đổi hệ qua Radial Wheel dừng tích lũy Type D và đưa Stance Type B về mặc định.
  - `PAS-TEST-02`: Chống spam đổi Stance Type B (`6.0s–8.0s`) và chặn đổi Stance khi đang Cast/Freeze.
  - `PAS-TEST-03`: Không đủ Mana $\to$ từ chối nguyên tử (không trừ Mana, không vào CD, không cộng Charge).
  - `PAS-TEST-04`: Đánh `spirit_training_dummy` không cộng `Voltage`/`Temporal Charge`/`Entropy` và không hồi máu Huyết/Mộc.
  - `PAS-TEST-05`: Mục tiêu chết khi đang gắn `blood_tether_curse` hoặc `chrono_paradox_reversal` xử lý an toàn không NPE.
  - `PAS-TEST-06`: Giới hạn `24 TemporaryBlockEntity/player` và hoàn nguyên 100% khi chunk unload / disconnect.
  - `PAS-TEST-07`: Chết/Logout giữ nguyên ICD `900s` của `light_last_bastion` và hủy ngay kỹ năng đang niệm khi đổi dimension.
  - `PAS-TEST-08`: Kiểm tra khoảng cách thực tế trên Server (`<= Range + 1.5m`) và công thức `RoleBasedDamageCalculator` (`1.0x Tier Mult`).
  - `PAS-TEST-09`: Kiểm tra `DiminishingCCTracker` (`100% -> 50% -> 25% -> Miễn nhiễm 8.0s`).
  - `PAS-TEST-10`: Kiểm tra ICD phản ứng nguyên tố `3.0s`/mục tiêu khi 4 người chơi dồn chiêu cùng tick.

### 16. Deliverables
- `MagicSchoolRegistry` (17 hệ), `ArcanaPassiveHandler` (17 nội tại), `SkillExecutionEngine` (68 kỹ năng + 68 file JSON), `ArcanaStatusEffects` (11 hiệu ứng), `ElementalReactionManager` (6 phản ứng), `TemporaryBlockManager` và bộ kiểm thử `PAS-TEST-01..10`.

#### Danh Sách Task & Subtask Chi Tiết (Phase 3)
- **`TASK-P3-01`: Chuẩn hóa `MagicSchoolRegistry` (17 Hệ), `ArcanaStatusEffects` (11 Hiệu ứng) & `ElementalReactionManager` (6 Phản ứng)**
  - `Subtask P3-01.1`: Cập nhật `MagicSchoolRegistry.java` xuống đúng 17 hệ và dọn dẹp/ánh xạ icon trong `textures/gui/schools/`.
  - `Subtask P3-01.2`: Đăng ký 11 `StatusEffect` trong `ArcanaStatusEffects.java` kèm quy tắc Refresh/Cleanse.
  - `Subtask P3-01.3`: Lập trình `ElementalReactionManager.java` với khóa `lastElementalReactionTick` (`ICD 3.0s`/mục tiêu).
- **`TASK-P3-02`: Triển khai `ArcanaPassiveHandler` và đủ 17 Nội Tại theo 4 Kiến Trúc (`Type A, B, C, D`)**
  - `Subtask P3-02.1`: Viết giao diện `ArcanaPassiveHandler` (5 phương thức vòng đời) và xử lý gói tin `TogglePassiveStanceC2SPayload` (`6.0s–8.0s`).
  - `Subtask P3-02.2`: Cài đặt 4 nội tại `Type A` (`fire`, `wind`, `poison`, `spatial`) và 4 nội tại `Type B` (`metal`, `shadow`, `sound`, `gravity`).
  - `Subtask P3-02.3`: Cài đặt 6 nội tại `Type C` (`water`, `earth`, `plant`, `ice`, `light`, `blood`) và 3 nội tại `Type D` (`lightning`, `chrono`, `chaos`).
- **`TASK-P3-03`: Xây dựng `SkillDefinition`, `RoleBasedDamageCalculator`, `TemporaryBlockManager` & `SkillExecutionEngine` (68 Kỹ năng)**
  - `Subtask P3-03.1`: Xóa `FireBalance.java`; viết `SkillDefinition.java`, `SkillJsonLoader.java` và tạo đủ 68 file JSON trong `data/arcanaworld/skills/`.
  - `Subtask P3-03.2`: Thay thế `FireBlockInteractionPolicy.java` bằng `TemporaryBlockManager.java` (`Max 24 blocks/player`, hoàn nguyên sau `5.0s`).
  - `Subtask P3-03.3`: Lập trình `SkillExecutionEngine.java` cho 20 kỹ năng Cụm 1 (`fire`, `water`, `earth`, `wind`, `plant`).
  - `Subtask P3-03.4`: Lập trình `SkillExecutionEngine.java` cho 20 kỹ năng Cụm 2 (`lightning`, `ice`, `metal`, `poison`, `light`).
  - `Subtask P3-03.5`: Lập trình `SkillExecutionEngine.java` cho 16 kỹ năng Cụm 3 (`shadow`, `sound`, `blood`, `gravity`) và 12 kỹ năng Cụm 4 (`spatial`, `chrono`, `chaos`).

---

## PHASE 4: MULTI-LAYERED 3D SKILL VFX ARCHITECTURE, BUFFER POOL & FPS CULLING

*(Chi tiết kỹ thuật chuyên sâu của Phase này được đặc tả toàn diện trong tài liệu riêng `07_SKILL_VFX_IMPLEMENTATION_PLAN.md`).*

### 1. Objective
Tách các hàm dựng hình học 3D quý giá từ file đơn khối `FireClientVfxRenderer.java` (`4,117 dòng`) thành thư viện dùng chung **`ProceduralVfxPrimitives`** và **`VfxBufferPool`**, áp dụng cấu trúc **8 Lớp VFX Đa Tầng (`Multi-Layered VFX`)**, bổ sung bộ điều tiết hiệu năng **`ClientParticleLimitConfig`** (Frustum Culling, giới hạn khoảng cách `64m / 96m`, LOD 3 mức, tự động giảm `50%` hạt khi `FPS < 45`), thay thế 2 texture VFX hệ Thủy quá khổ (`1254×1254` và `2172×724`), và triển khai VFX cho toàn bộ **68 Kỹ năng chủ động + 17 Nội tại + Vòng cảnh báo Boss (`s2c_boss_telegraph_decal`)**.

### 2. Scope
- Package `com.arcanaworld.client.vfx`: `ProceduralVfxPrimitives`, `VfxBufferPool`, `ClientVfxManager`, `ClientParticleLimitConfig`, `BossTelegraphDecalRenderer`, `PassiveStanceAuraRenderer`, cùng các bộ dựng VFX chuyên biệt cho 17 hệ.
- Package `com.arcanaworld.network`: `SkillVfxS2CPayload` (`s2c_spawn_procedural_vfx`), `BossTelegraphDecalS2CPayload` (`s2c_boss_telegraph_decal`).

### 3. Source Documents (`docs/integrated_rework/...`)
- `03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md` (Mục 2.2, 3.4, 5, 7.2)
- `SYSTEM_ARCHITECTURE.md` (Mục 5.2)
- `07_SKILL_VFX_IMPLEMENTATION_PLAN.md` (Đặc tả kiến trúc VFX chi tiết)

### 4. Existing Code to Reuse (`KEEP` / `KEEP WITH MODIFICATION`)
- **`KEEP`:**
  - `src/client/java/com/arcanaworld/client/vfx/FlameSerpentBbModel.java` (`731 dòng`): Giữ nguyên bộ đọc và biến đổi xương `.bbmodel` 242 khối (`Launch`, `Travel`, `Impact`, `Dissipate`) để dùng cho cả `fire_serpent_surge` và World Boss `flame_serpent_sovereign`.
  - `tools/GenerateVfxTextures.java`: Giữ nguyên kiến trúc sinh texture pixel-art 6 bậc màu + dithering.
- **`KEEP WITH MODIFICATION`:**
  - `src/main/java/com/arcanaworld/network/FireVfxPayload.java` $\rightarrow$ Mở rộng/chuẩn hóa thành `SkillVfxS2CPayload` (`arcanaworld:s2c_spawn_procedural_vfx`) dùng chung cho cả 17 hệ.
  - `src/client/java/com/arcanaworld/client/vfx/WaterClientVfxRenderer.java` (`224 dòng`) $\rightarrow$ Chuyển đổi từ 24 behavior keys cũ sang 4 kỹ năng chuẩn của hệ Thủy (`water_jet_needle`, `water_bubble_prison`, `water_tidal_wave`, `water_leviathan_maelstrom`) và dùng chung `VfxBufferPool`.

### 5. Code to Refactor (`REFACTOR`)
- `src/client/java/com/arcanaworld/client/vfx/FireClientVfxRenderer.java` (`4,117 dòng`):
  - Trích xuất 7 hàm dựng hình học 3D cốt lõi (`draw3DSphere`, `draw3DVoxelBox`, `draw3DTaperedTube`, `draw3DTorusRing`, `draw3DOrientedTorusRing`, `drawVerticalCylinder`, `drawGroundDecal`) cùng bảng lượng giác `UNIT_COS_32` / `UNIT_SIN_32` sang `ProceduralVfxPrimitives.java`.
  - Trích xuất quản lý `BufferAllocator` sang `VfxBufferPool.java`.
  - Thu gọn `FireClientVfxRenderer.java` xuống còn ~450 dòng chỉ chứa kịch bản 8 lớp của 4 kỹ năng Hỏa chuẩn (`fire_spark_slash`, `fire_thermal_vortex`, `fire_serpent_surge`, `fire_meteor_cataclysm`) và `GroundFirePatch`.

### 6. Code to Replace (`REPLACE`)
- Thay thế 2 file texture VFX hệ Thủy quá khổ trong `src/main/resources/assets/arcanaworld/textures/vfx/water/`:
  - `water_formation_runes.png` (`1254×1254`, `2.24 MB`) $\rightarrow$ Thay bằng pixel-art `256×256` (`< 12 KB`).
  - `water_ribbon.png` (`2172×724`, `1.08 MB`) $\rightarrow$ Thay bằng pixel-art `128×32` (`< 4 KB`).

### 7. Code to Remove (`REMOVE`)
- Xóa các nhánh `switch` dựng VFX của 20 kỹ năng Hỏa cũ và 20 kỹ năng Thủy cũ không còn trong danh mục 68 kỹ năng (sau khi đã tái sử dụng các tổ hợp mesh đẹp nhất cho 17 hệ mới).

### 8. New Classes/Packages Required
- **`com.arcanaworld.client.vfx`:**
  - `ProceduralVfxPrimitives.java` (7 hàm dựng mesh 3D dùng chung có tham số `lodLevel` điều chỉnh số phân đoạn `segments/rings`).
  - `VfxBufferPool.java` (Quản lý `BufferAllocator` dùng chung, tự động flush cuối `WorldRenderEvents.AFTER_ENTITIES`, chống rò rỉ bộ nhớ native).
  - `ClientParticleLimitConfig.java` (Theo dõi FPS trung bình trượt, Frustum Culling, cắt khoảng cách `64m` thường / `96m` Ultimate & Boss, áp dụng LOD 3 mức, cắt `50%` hạt phụ trợ khi `FPS < 45` hoặc có $>4$ Ultimate cùng lúc).
  - `ClientVfxManager.java` (Bộ điều phối sự kiện `SkillVfxS2CPayload` theo 17 hệ, tự động dọn dẹp khi projectile hủy, người chơi chết hoặc đổi dimension).
  - `BossTelegraphDecalRenderer.java` (Nhận `s2c_boss_telegraph_decal` vẽ vùng cảnh báo hình tròn/hình quạt/hình chữ nhật trên mặt đất trước đòn đánh của Boss `0.6s–1.0s`).
  - `PassiveStanceAuraRenderer.java` (Vẽ vòng ấn ký mảnh dưới chân cho 4 hệ `Type B Manual Stance` và hiệu ứng tích điện/nhịp thời gian cho 3 hệ `Type D`).
  - Bộ renderer theo cụm hệ: `FundamentalSchoolsVfxRenderer` (`earth`, `wind`, `plant`), `IntermediateSchoolsVfxRenderer` (`lightning`, `ice`, `metal`, `poison`, `light`), `AdvancedSchoolsVfxRenderer` (`shadow`, `sound`, `blood`, `gravity`), `ApexSchoolsVfxRenderer` (`spatial`, `chrono`, `chaos`).

### 9. New Assets Required
- Bộ texture pixel-art VFX (`32×32` đến `256×256`, tuân thủ quy tắc cấm dùng script Python vẽ ảnh mờ) cho hệ Thủy (thay thế 2 ảnh nặng) và các texture nguyên tố đặc trưng cho 15 hệ còn lại (`textures/vfx/<school>/`).

### 10. Existing Assets to Preserve
- Toàn bộ 30 file PNG trong `src/main/resources/assets/arcanaworld/textures/vfx/fire/` và `models/vfx/flame_serpent_projectile.bbmodel`.

### 11. Asset Migration Tasks
- Xóa 2 ảnh `water_formation_runes.png` (`2.24 MB`) và `water_ribbon.png` (`1.08 MB`) cũ, thay bằng bản pixel-art chuẩn kích thước.

### 12. Dependencies
- Phụ thuộc hoàn tất **Phase 3** (`SkillExecutionEngine` phát gói tin `s2c_spawn_procedural_vfx` đúng pha `cast_start`, `projectile_spawn`, `projectile_update`, `area_start`, `impact`, `dissipate`).

### 13. Risks & Mitigations
- **Rủi ro:** Nhiều người chơi tung Ultimate cùng lúc gây tụt FPS hoặc tràn `BufferAllocator`.
- **Giảm thiểu:** `ClientParticleLimitConfig` giới hạn tối đa `150 particles/skill thường`, `400 particles/Ultimate`, tự động hạ số đoạn chia hình cầu/vòng xuyến (`segments` từ `32` xuống `16` ở LOD 1 và `10` ở LOD 2) khi khoảng cách $> 32\text{m}$ hoặc `FPS < 45`.

### 14. Acceptance Criteria
- Toàn bộ 68 kỹ năng đều có VFX 3D đa lớp phản ánh đúng hình dạng hitbox (`ORIENTED_BOX`, `CONE`, `SPHERE`, `CYLINDER`, `LINE`, `SERPENT_SPLINE`) và thời lượng từ Server.
- Client VFX tuyệt đối không tự ý tạo sát thương, đẩy lùi hay đặt lửa ngoài đặc tả Server.
- Dung lượng thư mục `textures/vfx/water/` giảm từ `3.32 MB` xuống `< 30 KB`.

### 15. Test Plan
- **Client Runtime & Stress Test (`VFX-TEST-01..05`):**
  - `VFX-TEST-01`: Kiểm tra Frustum Culling và Distance Culling (`64m` / `96m`).
  - `VFX-TEST-02`: Giả lập 6 Ultimate nổ đồng thời, xác nhận `ClientParticleLimitConfig` kích hoạt LOD giảm 50% hạt và giảm phân đoạn mesh mà không lệch kích thước vùng cảnh báo.
  - `VFX-TEST-03`: Kiểm tra dọn dẹp tức thì mọi hiệu ứng đang chạy khi đổi dimension hoặc disconnect (`renderedWorld != context.world()`).

### 16. Deliverables
- `ProceduralVfxPrimitives`, `VfxBufferPool`, `ClientParticleLimitConfig`, `ClientVfxManager`, `BossTelegraphDecalRenderer`, `PassiveStanceAuraRenderer` và bộ VFX cho 68 kỹ năng.

#### Danh Sách Task & Subtask Chi Tiết (Phase 4)
- **`TASK-P4-01`: Tách `ProceduralVfxPrimitives`, `VfxBufferPool` & `ClientParticleLimitConfig`**
  - `Subtask P4-01.1`: Trích xuất 7 hàm dựng hình học 3D từ `FireClientVfxRenderer` sang `ProceduralVfxPrimitives.java` có tham số `lodLevel`.
  - `Subtask P4-01.2`: Xây dựng `VfxBufferPool.java` và `ClientParticleLimitConfig.java` (Frustum Culling, `64m/96m` Culling, `<45 FPS` throttle).
- **`TASK-P4-02`: Chuẩn hóa VFX Hệ Hỏa, Hệ Thủy & Thay thế 2 Texture Thủy quá khổ**
  - `Subtask P4-02.1`: Ánh xạ kịch bản 8 lớp trong `FireClientVfxRenderer` sang 4 kỹ năng chuẩn của Hỏa (`fire_spark_slash`, `fire_thermal_vortex`, `fire_serpent_surge`, `fire_meteor_cataclysm`).
  - `Subtask P4-02.2`: Thay thế `water_formation_runes.png` & `water_ribbon.png` bằng pixel-art gọn nhẹ và cập nhật `WaterClientVfxRenderer` cho 4 kỹ năng Thủy chuẩn.
- **`TASK-P4-03`: Triển khai VFX 3D đa lớp cho 15 Hệ còn lại (60 Kỹ năng) + `BossTelegraphDecalRenderer` + `PassiveStanceAuraRenderer`**
  - `Subtask P4-03.1`: Lập trình VFX cho Cụm 1 (`earth`, `wind`, `plant`) và Cụm 2 (`lightning`, `ice`, `metal`, `poison`, `light`).
  - `Subtask P4-03.2`: Lập trình VFX cho Cụm 3 (`shadow`, `sound`, `blood`, `gravity`) và Cụm 4 (`spatial`, `chrono`, `chaos`).
  - `Subtask P4-03.3`: Lập trình `BossTelegraphDecalRenderer.java` (`s2c_boss_telegraph_decal`) và `PassiveStanceAuraRenderer.java`.

---

## PHASE 5: 28 COMBAT WEAPONS (10 ARCHETYPES), 17 SURVIVAL TOOLS & 10 SPECIALIZED ARMORS

### 1. Objective
Chuyển đổi các vật phẩm vũ khí, công cụ và giáp đang đăng ký dạng dummy `new Item(new Item.Settings().maxCount(64))` trong `ArcanaItemRegistry.java` thành hệ thống trang bị hoàn chỉnh theo File `04`: **28 Vũ khí chiến đấu thuộc 10 Archetypes** (19 vũ khí gốc `109`–`127` + 9 vũ khí mở rộng `195`–`203`), **17 Công cụ sinh tồn** (9 công cụ gốc `128`–`136` + 8 công cụ mới `204`–`211`) đi qua bộ kiểm soát an toàn **`ArcanaToolActionManager`** (giới hạn `9–32 blocks`, kiểm tra Claim/Protection, cấm phá `BlockEntity`), và **10 Bộ giáp chuyên dụng**; đồng thời sửa triệt để lỗi cầm vũ khí 2D (`minecraft:item/handheld`) và lỗi lệch tâm `(0,0,8)` của 11 model 3D Blockbench.

### 2. Scope
- Package `com.arcanaworld.combat`: `WeaponArchetypeHandler` (10 Archetypes), `ArcanaWeaponItem`, `ArcanaRangedWeaponItem`, `ArcanaShieldItem`, `ArcanaCatalystItem`.
- Package `com.arcanaworld.registry` & `item`: `ArcanaToolActionManager`, 17 class/cấu hình công cụ sinh tồn, 10 bộ `ArmorItem` + `ArmorMaterial`.
- Package `com.arcanaworld.network`: `TriggerWeaponSpecialC2SPayload` (`c2s_trigger_weapon_special`).
- Sửa toàn bộ JSON model 2D/3D của vũ khí và công cụ trong `src/main/resources/assets/arcanaworld/models/item/`.

### 3. Source Documents (`docs/integrated_rework/...`)
- `04_WEAPONS_TOOLS_FORGING_ENCHANTING.md` (Mục 1, 2, 3, 4)
- `05_MATERIALS_AND_ITEM_CATALOG.md` (Items `109`–`151`, `195`–`211`)
- `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` (Phần IV, Phần V, `IMP-007`, `IMP-008`, `IMP-009`)
- Báo cáo kiểm toán tài nguyên: `asset_tc.md` (Mục 1.1, 2.8.B, 2.8.D, 2.9)

### 4. Existing Code to Reuse (`KEEP` / `KEEP WITH MODIFICATION`)
- **`KEEP WITH MODIFICATION`:** `ArcanaItemRegistry.java` (Giữ đúng các hằng số ID của 19 vũ khí gốc, 9 công cụ gốc và các mảnh giáp đã khai báo, nhưng thay `new Item(...)` bằng các class chuyên biệt và bổ sung các ID còn thiếu).

### 5. Code to Refactor (`REFACTOR`)
- `ArcanaItemRegistry.java`:
  - Nâng cấp **19 Vũ khí gốc (`109`–`127`)** + thêm **9 Vũ khí mới (`195`–`203`)**: `arcana_spear`, `arcana_halberd`, `dual_daggers`, `impact_gauntlets`, `arcana_crossbow`, `repeater_crossbow`, `arcane_rifle`, `arcane_focus`, `arcane_scattergun` (Tổng **28 Vũ khí**).
  - Nâng cấp **9 Công cụ gốc (`128`–`136`, bao gồm đăng ký `bloom_shears` đang bị thiếu trong code)** + thêm **8 Công cụ mới (`204`–`211`)**: `ore_extractor`, `resonance_scanner`, `construction_wand`, `terrain_shaper`, `botanical_harvester`, `irrigation_controller`, `rift_detector`, `beast_restraint_tool` (Tổng **17 Công cụ**).
  - Đăng ký đầy đủ các mảnh còn thiếu của **10 Bộ giáp** (như `veil_shadow_trousers`, `veil_shadow_boots`) với `ArmorMaterial` chuẩn 1.21.1.

### 6. Code to Replace (`REPLACE`)
- Thay thế `"parent": "minecraft:item/generated"` bằng `"parent": "minecraft:item/handheld"` trong **24 file JSON model 2D của vũ khí/công cụ** tại `src/main/resources/assets/arcanaworld/models/item/*.json` để khắc phục lỗi cầm vũ khí nằm ngang/phẳng lì trong góc nhìn thứ nhất và thứ ba.

### 7. Code to Remove (`REMOVE`)
- Xóa việc khởi tạo `new Item(new Item.Settings().maxCount(64))` cho vũ khí, công cụ và giáp (trang bị bắt buộc có `maxDamage(durability)` và `maxCount(1)`).

### 8. New Classes/Packages Required
- **`com.arcanaworld.combat`:**
  - `WeaponArchetype.java` (Enum 10 Archetypes: `FAST_COMBO`, `HEAVY_IMPACT`, `REACH_AND_ZONING`, `RANGED_PRECISION`, `RANGED_BURST`, `DEFENSIVE_COUNTER`, `MOBILITY`, `CROWD_CONTROL`, `UTILITY_CAPTURE`, `SPELL_CATALYST`).
  - `WeaponArchetypeHandler.java`: Xử lý cơ chế riêng trên Server cho từng Archetype thông qua `arcanaworld:weapon_combo_state` (`ComponentType`):
    - `FAST_COMBO` (`dual_daggers`, `shadow_stiletto`): Chuỗi 4 nhịp đánh nhanh + đòn kết liễu Finisher.
    - `HEAVY_IMPACT` (`terran_sledgehammer`, `radiant_smite_mace`, `impact_gauntlets`): Đòn đập phá giáp (`Armor Pen`) và gây Stagger ngắn.
    - `REACH_AND_ZONING` (`lightning_lance`, `arcana_spear`, `arcana_halberd`, `cryo_scythe`): Tầm với mở rộng (`3.8m–4.5m` được xác thực raycast trên Server) + bonus khắc chế mục tiêu đang lao tới.
    - `RANGED_PRECISION` & `RANGED_BURST` (`plasma_energy_revolver`, `syndicate_experimental_rail_pistol`, `arcana_crossbow`, `repeater_crossbow`, `arcane_rifle`, `arcane_scattergun`, `toxic_needle_blowpipe`): Quản lý băng đạn (`ammoCount`), thời gian nạp đạn (`reloadTicks`), giới hạn nhiệt (`overheatEndTick`) và độ tỏa chùm đạn.
    - `DEFENSIVE_COUNTER` (`hunter_standard_riot_shield`, `sound_resonance_tuning_blade`): Khung thời gian đỡ/phản đòn (`Parry Window 0.4s`).
    - `SPELL_CATALYST` (`necromantic_bone_staff`, `arcane_focus`): Điều chỉnh chuyên môn hóa khi thi triển phép mà không biến thành hệ ma pháp thứ hai.
    - Kỹ năng Vũ khí Độc quyền T5–T6 (mở khóa ở `CoreRealm >= 4`, kích hoạt qua gói tin `c2s_trigger_weapon_special`).
- **`com.arcanaworld.item.tool`:**
  - `ArcanaToolActionManager.java`: Bộ kiểm soát an toàn cho mọi công cụ diện rộng:
    - Giới hạn cứng số block tối đa mỗi lần thao tác (`9 blocks` cho `terran_shovel` 3×3 / `spatial_excavator_pickaxe`; tối đa `16–32 blocks` cho `construction_wand`, `terrain_shaper`, `botanical_harvester`).
    - Kiểm tra `PlayerBlockBreakEvents.BEFORE` (tương thích hoàn toàn với FTB Chunks / Flan / Claim mods), kiểm tra `!world.isChunkLoaded(pos)` (cấm tự tải chunk mới), kiểm tra `world.getBlockEntity(pos) == null` (cấm phá Rương/Máy/Spawner) và trừ độ bền theo số block thực tế.

### 9. New Assets Required
- **17 sprite pixel-art `32×32` + JSON models (`minecraft:item/handheld`)** cho 9 vũ khí mới (`arcana_spear`..`arcane_scattergun`) và 8 công cụ mới (`ore_extractor`..`beast_restraint_tool`).
- **Xuất 7 model 3D công cụ/vũ khí từ `assets/texture/3d/` sang `src/main/resources/assets/arcanaworld/models/item/blockbench/`:**
  - `abyssal_fishing_rod.json`, `bloom_shears.json`, `gale_razor_chakram.json`, `hydro_hoe_auto_irrigate.json`, `spatial_excavator_pickaxe.json`, `terran_shovel.json`, và hợp nhất `Ember_Auto_Smelt_Pickaxe`.
- **Sửa lỗi model 3D Bộ giáp Hỗn Mang (`chaos-armor`):** Tách riêng 43 khối mũ giáp trong `chaos_helmet.geo.json` (hiện đang chứa nhầm toàn bộ 129 khối của cả bộ giáp!) và kết nối Armor Renderer cho `chaos-armor` và `Veil_Shadow_Armor`.

### 10. Existing Assets to Preserve
- Các texture 32×32 của vũ khí/công cụ/giáp hiện có trong `textures/item/`.

### 11. Asset Migration Tasks
- **Sửa tâm tọa độ và `display` transform cho 4 model 3D Blockbench đang hoạt động (`botanical_axe.json`, `ember_pickaxe.json`, `flamebound_sword.json`, `plasma_energy_revolver.json`):**
  - Tịnh tiến toàn bộ phần tử hình học từ tâm `(0, 0, 8)` về tâm chuẩn Minecraft `(8, 8, 8)` trong không gian `[0..16, 0..16, 8]`.
  - Gộp các khối voxel thẳng hàng của `botanical_axe.json` (từ `561 cubes` xuống `< 120 cuboids`).
  - Đổi bảng màu băng tuyết (`#5171a5`..`#f0f6ff`) của `flamebound_sword.png` sang bảng màu Hỏa diễm cam-đỏ-vàng rực rỡ đúng tên `flamebound_sword`.
  - Chỉnh góc xoay `firstperson_righthand` và `thirdperson_righthand` của `plasma_energy_revolver.json` từ `55°` (kiểu chém kiếm) về `0°` (ngắm bắn súng ngang chuẩn xác).

### 12. Dependencies
- Phụ thuộc hoàn tất **Phase 2** (`ArcanaPlayerComponent` kiểm tra `CoreRealm >= 4` cho kỹ năng vũ khí) và **Phase 3** (`StatusEffects` như `bleeding`, `chill`, `burn` và `GlobalCombatCapValidator`).

### 13. Risks & Mitigations
- **Rủi ro:** Công cụ đào/đặt nhiều block (`spatial_excavator_pickaxe`, `terran_shovel`, `construction_wand`, `terrain_shaper`) bị lợi dụng để phá công trình trong vùng bảo vệ (Claim) của người chơi khác hoặc phá mất Rương/Máy Magitech.
- **Giảm thiểu:** `ArcanaToolActionManager` bắt buộc kiểm tra từng block phụ qua `PlayerBlockBreakEvents.BEFORE` + `world.canPlayerModifyAt(player, pos)` + `state.getHardness(world, pos) >= 0` + `world.getBlockEntity(pos) == null`. Nếu bất kỳ block phụ nào không hợp lệ, bỏ qua block đó mà không làm sập thao tác.

### 14. Acceptance Criteria
- Đủ **28 Vũ khí**, **17 Công cụ sinh tồn** và **10 Bộ giáp** hoạt động đúng cơ chế Archetype và chỉ số trong File `04`.
- Toàn bộ 28 vũ khí và 17 công cụ hiển thị đúng tư thế cầm trên tay (cả 2D `handheld` lẫn 3D Blockbench đã căn tâm `(8,8,8)`) và nằm gọn trong ô GUI.
- Không công cụ nào sửa đổi `randomTickSpeed` hoặc phá vượt giới hạn block/phá vùng Claim.

### 15. Test Plan
- **GameTests (`WPN-TEST-01` đến `WPN-TEST-04`):**
  - `WPN-TEST-01`: Kiểm tra tầm đánh (`Reach`), tốc độ đánh và chuỗi combo của 10 Archetypes trên Server.
  - `WPN-TEST-02`: Kiểm tra cơ chế nạp đạn (`Reload`), tiêu hao đạn và giới hạn nhiệt (`Overheat`) của nhóm vũ khí tầm xa.
  - `WPN-TEST-03`: Kiểm tra khung phản đòn (`Parry Window`) và điều kiện `CoreRealm >= 4` cho kỹ năng vũ khí độc quyền.
  - `WPN-TEST-04`: Kiểm tra 17 công cụ sinh tồn: giới hạn số block tối đa, bảo toàn `BlockEntity` và tôn trọng vùng Claim.

### 16. Deliverables
- 28 Vũ khí (10 Archetypes), 17 Công cụ sinh tồn (`ArcanaToolActionManager`), 10 Bộ giáp, 11 model 3D Blockbench đã căn chuẩn tâm `(8,8,8)` và bộ kiểm thử `WPN-TEST-01..04`.

#### Danh Sách Task & Subtask Chi Tiết (Phase 5)
- **`TASK-P5-01`: Triển khai `WeaponArchetypeHandler` và 28 Vũ khí chiến đấu (10 Archetypes)**
  - `Subtask P5-01.1`: Viết `WeaponArchetype.java`, `WeaponArchetypeHandler.java` và xử lý gói tin `TriggerWeaponSpecialC2SPayload`.
  - `Subtask P5-01.2`: Nâng cấp 19 vũ khí gốc (`109`–`127`) và bổ sung 9 vũ khí mới (`195`–`203`: `arcana_spear`..`arcane_scattergun`).
- **`TASK-P5-02`: Triển khai `ArcanaToolActionManager`, 17 Công cụ sinh tồn & 10 Bộ giáp**
  - `Subtask P5-02.1`: Viết `ArcanaToolActionManager.java` kiểm tra giới hạn block (`9–32`), Claim protection và `BlockEntity` blacklist.
  - `Subtask P5-02.2`: Nâng cấp 9 công cụ gốc (bao gồm đăng ký `bloom_shears`) và bổ sung 8 công cụ mới (`204`–`211`: `ore_extractor`..`beast_restraint_tool`).
  - `Subtask P5-02.3`: Lập trình 10 Bộ giáp chuyên dụng và kết nối 3D Armor Renderer cho `chaos-armor` (sau khi sửa lỗi `chaos_helmet.geo.json`) và `Veil_Shadow_Armor`.
- **`TASK-P5-03`: Sửa toàn bộ Model 2D (`handheld`) và căn tâm `(8,8,8)` cho 11 Model 3D Blockbench**
  - `Subtask P5-03.1`: Đổi `"parent": "minecraft:item/generated"` thành `"minecraft:item/handheld"` cho 24 model 2D vũ khí/công cụ.
  - `Subtask P5-03.2`: Căn lại tọa độ về `(8,8,8)` và sửa `display` transform cho `botanical_axe`, `ember_pickaxe`, `flamebound_sword` (đổi sang palette lửa), `plasma_energy_revolver` (xoay ngang súng `0°`), và xuất 7 model 3D công cụ từ `assets/texture/3d/` sang `models/item/blockbench/`.

---

## PHASE 6: FULL 216 ITEMS CATALOG (`001`–`216`), CRAFTING MATRIX & 35 HYBRID MAGITECH INFUSIONS

### 1. Objective
Mở rộng danh mục vật phẩm từ `104 dummy items` hiện tại lên đầy đủ **216 Vật Phẩm Quy Chuẩn (`001`–`216`)** khớp 100% với Ma trận Phụ thuộc 14 cột của File `05`, chuyển đổi 38 file ảnh `.jpg` `1024×1024` trong `assets/texture/items/` sang PNG pixel-art `32×32` có nền trong suốt, xây dựng toàn bộ công thức chế tạo (Crafting / Smelting / Machine Recipes), và triển khai hệ thống **Hybrid Enchanting** kết hợp Bàn Enchant Vanilla với **35 Phụ Gia Magitech (`Magitech Infusions`) thuộc 7 Nhóm** cùng cơ chế **`arcanaworld:eternal_temper`** (`60%` giữ độ bền, trần toàn cục `75%`, hỏng về trạng thái `1 Durability` thay vì vỡ mất trang bị).

### 2. Scope
- Package `com.arcanaworld.registry`: `ArcanaItems` (đủ 216 định danh vật phẩm `001`–`216`), `ArcanaInfusions` (35 Phụ gia Magitech).
- Package `com.arcanaworld.enchant`: `MagitechInfusionManager`, `EnchantCompatibilityValidator`, `EternalTemperDurabilityHandler`.
- Package `com.arcanaworld.datagen`: Sinh tự động JSON Recipes, Item Models và Item Tags cho toàn bộ 216 vật phẩm.

### 3. Source Documents (`docs/integrated_rework/...`)
- `05_MATERIALS_AND_ITEM_CATALOG.md` (Toàn bộ 216 Items `001`–`216` & Ma trận phụ thuộc 14 cột)
- `04_WEAPONS_TOOLS_FORGING_ENCHANTING.md` (Mục 5, 6, 7 — Hybrid Enchanting, 35 Phụ gia Magitech, Compatibility Matrix, `eternal_temper`)
- `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` (Phần VI, Mục 7.1, `IMP-010`, `IMP-011`, `IMP-012`, `IMP-019`)
- Báo cáo kiểm toán tài nguyên: `asset_tc.md` (Mục 2.8.E — 38 file `.jpg` chưa chuyển đổi)

### 4. Existing Code to Reuse (`KEEP` / `KEEP WITH MODIFICATION`)
- **`KEEP WITH MODIFICATION`:**
  - `src/main/java/com/arcanaworld/content/ArcanaCreativeTab.java`: Cập nhật để phân nhóm gọn gàng toàn bộ 216 vật phẩm trong tab sáng tạo `arcanaworld:arcana_world`.
  - `src/main/java/com/arcanaworld/content/ArcanaItemRegistry.java` $\rightarrow$ Chuyển vào `com.arcanaworld.registry.ArcanaItems.java` với đầy đủ 216 mục.

### 5. Code to Refactor (`REFACTOR`)
- `ArcanaItemRegistry.java`:
  - Thay thế các `new Item(new Item.Settings().maxCount(64))` của nhóm vật phẩm tiêu hao, đan dược, phụ kiện (Curios/Charms), thẻ căn cước `arcana_id_card`, đồng xu `credit_token_1/100/10000`, bình thu phục `beast_capsule_storage` và mô-đun máy `module_speed`..`module_automation` bằng các lớp hành vi thực tế:
    - `MeridianNourishingBrothItem` (Tăng vĩnh viễn `+10 Max Mana`/bát, tối đa 5 bát = `+50 Permanent Bonus Mana`).
    - `InstantManaCapsuleItem` (Hồi `60 Mana` theo cửa sổ bão hòa `30.0s`, nếu có cờ `crafted_by_master_apothecary` tăng `+15%` = `69 Mana`).
    - `BreakthroughCatalystPillItem` (6 loại đan dược/cổ thư đột phá Core Realm `059`–`064`).
    - `ArcanaAccessoryItem` (17 nhẫn/bùa/huy hiệu như `phoenix_rebirth_feather_charm`, `volt_accumulator_ring`, `spell_vamp_blood_ruby_ring`, `chrono_pocket_watch`).

### 6. Code to Replace (`REPLACE`)
- Chuyển đổi 38 file `.jpg` `1024×1024` trong `d:\rpg-mod\assets\texture\items\*.jpg` (như `arcana_id_card.jpg`, `meridian_opening_pill.jpg`, `flame_forged_ingot.jpg`, `raw_storm_crystal.jpg`, `raw_umbral_iron.jpg`, `void_matter_clump.jpg`, v.v.) thành file PNG pixel-art `32×32 Format32bppArgb` có nền alpha trong suốt trong `src/main/resources/assets/arcanaworld/textures/item/`.

### 7. Code to Remove (`REMOVE`)
- Xóa mọi tham chiếu đến cơ chế `100% Unbreakable` (`unbreakable_dragon_scale`) trong dữ liệu cũ; ánh xạ tự động sang `arcanaworld:eternal_temper` qua `ArcanaDataMigration`.

### 8. New Classes/Packages Required
- **`com.arcanaworld.enchant`:**
  - `InfusionDefinition.java`: Record chứa `id`, `group` (7 nhóm: `OFFENSIVE`, `ELEMENTAL`, `DEFENSIVE`, `MOBILITY`, `UTILITY`, `RANGED`, `SPECIALIZED`), `slotCost` (`1` hoặc `2` khe; trần cứng mỗi trang bị là `3 khe`), `maxLevel`, `allowedCategories`, `mutuallyExclusiveIds`, `vanillaConflicts`.
  - `EnchantCompatibilityValidator.java`: Kiểm tra ma trận tương thích giữa 35 Phụ gia Magitech và Enchant Vanilla (ngăn cộng dồn hai hiệu ứng cùng loại vượt trần `GlobalCombatCapValidator`, kiểm tra tổng `slotCost <= maxSlots`).
  - `MagitechInfusionManager.java`: Đọc/ghi `arcanaworld:arcana_infusions` (`ComponentType`) trên `ItemStack`, thực thi hiệu ứng của đủ **35 Phụ gia Magitech** trên Server.
  - `EternalTemperDurabilityHandler.java`: Thực thi **`arcanaworld:eternal_temper` (`IMP-012`)**:
    - Giảm `60%` xác suất tiêu hao độ bền khi sử dụng; khi kết hợp với `Unbreaking` của Vanilla, tổng xác suất giữ độ bền bị khóa cứng ở trần **`75%` (`Hard Cap`)**.
    - Khi độ bền trang bị giảm về `1 Durability`, chặn sự kiện vỡ biến mất item và chuyển trang bị sang trạng thái **`Damaged (1 Durability)`** (vô hiệu hóa chỉ số chiến đấu và hiệu ứng phụ gia cho đến khi được sửa chữa trên đe).

### 9. New Assets Required
- **112 file PNG `32×32 RGBA` và 112 file JSON item model** cho 112 vật phẩm còn thiếu trong tổng số 216 vật phẩm (`001`–`216`) — trong đó 38 vật phẩm chuyển đổi từ bộ `.jpg` có sẵn trong `assets/texture/items/` và các vật phẩm còn lại (như `credit_token_1`, `instant_mana_capsule`, 5 `module_*`) được tạo mới đồng bộ phong cách pixel-art `32×32`.
- **35 file JSON định nghĩa Phụ gia Magitech:** `src/main/resources/data/arcanaworld/infusions/<infusion_id>.json`.
- Bộ JSON Recipes đầy đủ trong `src/main/resources/data/arcanaworld/recipe/`.

### 10. Existing Assets to Preserve
- 98 sprite `32×32 RGBA` hiện có trong `src/main/resources/assets/arcanaworld/textures/item/`.

### 11. Asset Migration Tasks
- Lưu trữ (Archive) 20 file `*_alt.jpg` và 38 file `.jpg` gốc trong `d:\rpg-mod\assets\texture\items\` sau khi đã xuất bản chuẩn PNG `32×32 RGBA` vào `src/main/resources/`.

### 12. Dependencies
- Phụ thuộc hoàn tất **Phase 5** (28 Vũ khí, 17 Công cụ, 10 Bộ giáp đã có class trang bị để gắn `ComponentType` và kiểm tra `EnchantCompatibilityValidator`). Phải hoàn thành trước **Phase 7** (Máy móc Magitech cần đủ 216 Items, 5 Modules và 35 Infusions).

### 13. Risks & Mitigations
- **Rủi ro:** Vật phẩm có công thức chế tạo nhưng thiếu nguồn rơi nguyên liệu hoặc tạo vòng lặp nguyên liệu vô hạn (Item Dependency Loop).
- **Giảm thiểu:** Chạy kiểm chứng tĩnh đối chiếu 1:1 với **Ma trận Phụ thuộc 14 cột** trong File `05` (xác nhận không có vật phẩm mồ côi `Orphan Item` và không có vòng lặp recipe).

### 14. Acceptance Criteria
- `Registries.ITEM` đăng ký đủ chính xác **216 Vật phẩm (`001`–`216`)** dưới namespace `arcanaworld:`.
- Bàn Enchanting của Vanilla vẫn hoạt động bình thường 100%, không bị ghi đè hay mất `minecraft:enchantments`.
- Đủ **35 Phụ gia Magitech thuộc 7 nhóm** hoạt động đúng `Compatibility Matrix`, `Mutually Exclusive`, `Slot Cost` (trần cứng 3 khe) và `Global Caps`.
- Trang bị có `eternal_temper` giữ độ bền đúng xác suất (`60%`, trần `75%` khi đi cùng Unbreaking) và dừng ở `1 Durability (Damaged)` khi hỏng, không bao giờ biến mất.

### 15. Test Plan
- **Unit & GameTests (`WPN-TEST-05` đến `WPN-TEST-08` & `ITEM-AUDIT-01`):**
  - `WPN-TEST-05`: Kiểm tra `EnchantCompatibilityValidator` chặn khảm phụ gia sai loại trang bị (ví dụ: khảm nhóm `Ranged` lên kiếm cận chiến).
  - `WPN-TEST-06`: Kiểm tra `Mutually Exclusive` và trần `3 khe` (`slotCost`), bao gồm cả quy tắc perk `Arcane Blacksmith` chỉ cộng `+1 khe` cho trang bị Tier 2–3 và không bao giờ vượt 3 khe.
  - `WPN-TEST-07`: Kiểm tra `EternalTemperDurabilityHandler` qua 1,000 lần gây sát thương: xác nhận tỷ lệ hao độ bền nằm trong khoảng kỳ vọng (`25%–40%`) và trang bị dừng ở `1 Durability` ở trạng thái `Damaged`.
  - `ITEM-AUDIT-01`: Kiểm tra tự động 216 Registry IDs, JSON models, textures và recipes.

### 16. Deliverables
- `ArcanaItems` (216 Items), 216 Item Models & Textures `32×32`, `ArcanaInfusions` (35 Phụ gia Magitech), `EnchantCompatibilityValidator`, `EternalTemperDurabilityHandler` và bộ kiểm thử `WPN-TEST-05..07`.

#### Danh Sách Task & Subtask Chi Tiết (Phase 6)
- **`TASK-P6-01`: Đăng ký đủ 216 Vật phẩm (`001`–`216`) & Chuyển đổi bộ Texture `32×32 RGBA`**
  - `Subtask P6-01.1`: Mở rộng `ArcanaItems.java` từ 104 lên đủ 216 vật phẩm với đúng `maxCount`, `rarity` và lớp hành vi (Đan dược, Thực phẩm, Phụ kiện, Thẻ/Token, Linh Hạch, Mô-đun máy).
  - `Subtask P6-01.2`: Chuyển đổi 38 file `.jpg` sang `.png` `32×32 RGBA` trong suốt và tạo đủ sprite/model JSON cho các vật phẩm còn thiếu.
  - `Subtask P6-01.3`: Sinh toàn bộ JSON Recipes chuẩn 1.21.1 (`data/arcanaworld/recipe/`) khớp Ma trận Phụ thuộc 14 cột.
- **`TASK-P6-02`: Triển khai Hệ thống Hybrid Enchanting (35 Phụ gia Magitech thuộc 7 Nhóm)**
  - `Subtask P6-02.1`: Viết `InfusionDefinition.java`, `EnchantCompatibilityValidator.java` và tạo 35 file JSON trong `data/arcanaworld/infusions/`.
  - `Subtask P6-02.2`: Lập trình `MagitechInfusionManager.java` thực thi hiệu ứng của 7 nhóm (`Offensive`, `Elemental`, `Defensive`, `Mobility`, `Utility`, `Ranged`, `Specialized`).
- **`TASK-P6-03`: Triển khai `EternalTemperDurabilityHandler` (`60%` / Trần `75%` / `1 Durability Damaged`)**
  - `Subtask P6-03.1`: Lập trình `EternalTemperDurabilityHandler.java` can thiệp vào quá trình trừ độ bền `ItemStack.damage` trên Server.
  - `Subtask P6-03.2`: Vô hiệu hóa chỉ số tấn công/phòng thủ khi trang bị ở trạng thái `Damaged (1 Durability)` và cho phép sửa chữa lại trên đe.

---

## PHASE 7: 19 FUNCTIONAL BLOCKS & MAGITECH MACHINES, 8-STATE FSM & 5 UPGRADE MODULES

### 1. Objective
Nâng cấp `ArcanaMachineRegistry.java` từ 6 khối tĩnh không có `BlockEntity` lên đầy đủ **19 Khối Chức Năng & Máy Móc Magitech** theo File `06`, chuẩn hóa 2 ID bị lệch (`arcana_induction_smelter` $\rightarrow$ `induction_smelter`, `hydraulic_crystal_densifier` $\rightarrow$ `hydraulic_densifier` kèm alias tương thích), xây dựng **Máy Trạng Thái 8 Bước (`AbstractMagitechMachineBlockEntity`)**, **5 Mô-Đun Nâng Cấp Máy (`module_speed`..`module_automation`)**, mạng lưới **`mana_pylon_node` tách 2 bán kính (`24.0m` cấp điện máy / `16.0m` hồi Mana OOC)**, lịch trình tưới cây cục bộ **`magitech_sprinkler` (`16 cây / 100 ticks`, cấm sửa `randomTickSpeed`)**, và cơ chế đập búa QTE nguyên tử trên **`magitech_anvil`**.

### 2. Scope
- Package `com.arcanaworld.machine`: `AbstractMagitechMachineBlockEntity` (8-State FSM), `InductionSmelterBlockEntity`, `HydraulicDensifierBlockEntity`, `AlchemicalCentrifugeBlockEntity`, `MagitechAnvilBlockEntity` & `MagitechAnvilQTEHandler`, `PylonNetworkManager` (`mana_pylon_node`), `LocalSprinklerScheduler` (`magitech_sprinkler`), `ResonanceChamberBlockEntity`, cùng 12 khối chức năng/hạ tầng/tu luyện còn lại.
- Package `com.arcanaworld.network`: `AnvilHammerStrikeC2SPayload` (`c2s_anvil_hammer_strike`).
- Sửa 6 model 3D máy móc trong `src/main/resources/assets/arcanaworld/models/block/` (bổ sung `"parent": "minecraft:block/block"`, `"display"`, `"particle"`, dịch chuyển `induction_smelter` `+8` trên trục X/Z và căn tâm `resonance_chamber`).

### 3. Source Documents (`docs/integrated_rework/...`)
- `06_BLOCKS_AND_MAGITECH_MACHINES.md` (Toàn bộ 19 Khối chức năng, Máy trạng thái 8 bước, 5 Mô-đun nâng cấp, Sided Inventory, QTE Đe rèn)
- `SYSTEM_ARCHITECTURE.md` (Mục 3.1, 5.2, 7.1, 7.2)
- `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` (Mục 7.2–7.7, `IMP-014`, `IMP-015`)
- Báo cáo kiểm toán tài nguyên: `asset_tc.md` (Mục 1.2, 2.5.B)

### 4. Existing Code to Reuse (`KEEP` / `KEEP WITH MODIFICATION`)
- **`KEEP`:** 6 texture UV atlas trong `src/main/resources/assets/arcanaworld/textures/block/{alchemical_centrifuge,arcana_induction_smelter,arcana_terminal,hydraulic_crystal_densifier,mana_pylon_node,resonance_chamber}.png`.
- **`KEEP WITH MODIFICATION`:** `ArcanaMachineRegistry.java` $\rightarrow$ Chuyển vào `com.arcanaworld.registry.ArcanaBlocks` & `ArcanaBlockEntities`.

### 5. Code to Refactor (`REFACTOR`)
- `ArcanaMachineRegistry.java`:
  - Chuẩn hóa ID chính thức: `arcanaworld:induction_smelter` (Item 041) và `arcanaworld:hydraulic_densifier` (Item 042), đồng thời đăng ký alias chuyển đổi từ `arcana_induction_smelter` và `hydraulic_crystal_densifier`.
  - Bổ sung `AbstractBlock.Settings.nonOpaque()` và hộp va chạm chuẩn (bao gồm khối phụ phía trên cho các máy cao 2 block như `alchemical_centrifuge`, `arcana_terminal`, `hydraulic_densifier`, `mana_pylon_node`, `resonance_chamber` để tránh lỗi X-ray xuyên tường và đặt đè block!).
  - Đăng ký đủ **19 Khối Chức Năng**:
    1. **3 Máy sản xuất chính:** `induction_smelter`, `hydraulic_densifier`, `alchemical_centrifuge`.
    2. **1 Đe rèn & Khảm QTE:** `magitech_anvil`.
    3. **8 Khối hạ tầng & tiện ích:** `mana_pylon_node`, `arcana_terminal`, `security_laser_barrier`, `bulletin_board_terminal`, `underground_radio_transceiver`, `magitech_sprinkler`, `camouflaged_wall_safe`, `reinforced_quartz_glass`.
    4. **7 Khối tu luyện, sinh vật & kiểm thử:** `resonance_chamber`, `cultivation_meditation_mat`, `gathering_qi_beacon`, `cultivation_acceleration_gate`, `beast_stasis_pod`, `anomaly_containment_vault`, `spirit_training_dummy`.

### 6. Code to Replace (`REPLACE`)
- Không thay thế file Java, nhưng nâng cấp 6 file JSON model khối máy trong `models/block/` để sửa lỗi lệch tọa độ và thiếu `display` transform.

### 7. Code to Remove (`REMOVE`)
- Không có file cần xóa trong Phase 7.

### 8. New Classes/Packages Required
- **`com.arcanaworld.machine`:**
  - `MachineState.java`: Enum **8 trạng thái chuẩn**: `IDLE`, `VALIDATING_INPUT`, `ACTIVE_PROCESSING`, `PAUSED_NO_POWER`, `PAUSED_OUTPUT_FULL`, `OVERHEATED_COOLDOWN`, `COMPLETED_EJECTING`, `DISABLED_BY_REDSTONE`.
  - `AbstractMagitechMachineBlockEntity.java`:
    - Triển khai `SidedInventory` (Mặt trên: nạp nguyên liệu chính; Mặt bên: nạp phụ liệu/nhiên liệu; Mặt dưới: rút thành phẩm qua Hopper; hỗ trợ Redstone Comparator `0..15`).
    - Quản lý 2 khe Mô-đun nâng cấp (`module_speed`, `module_efficiency`, `module_capacity`, `module_cooling`, `module_automation`) với đánh đổi rõ ràng (`module_speed` tăng tốc độ nhưng tăng nhiệt/điện năng tiêu thụ).
    - Không tiêu thụ năng lượng khi ở trạng thái `IDLE`, `PAUSED_*` hoặc `DISABLED_BY_REDSTONE`; bảo toàn `progressTicks` và `heatLevel` khi mất điện hoặc `ChunkUnload` (chống nhân đôi vật phẩm).
  - `PylonNetworkManager.java`: Quản lý mạng lưới `mana_pylon_node` theo sự kiện đặt/phá khối (`Event-based caching`, không quét tìm Pylon mỗi tick, giữ ngân sách `<= 0.70 ms/tick`), tách rõ **Bán kính cấp năng lượng máy = `24.0m`** và **Bán kính hồi Mana OOC cho người chơi = `16.0m` (`+100%`, không cộng dồn nhiều trụ)**.
  - `LocalSprinklerScheduler.java`: Thực thi `magitech_sprinkler` mỗi `100 ticks` (`5.0s`) với độ lệch pha `(pos.asLong() % 100)` để rải đều tải Server (`<= 0.20 ms/tick`), chọn tối đa **`16 cây trồng chưa trưởng thành`** trong vùng `9×9` để tăng 1 bậc sinh trưởng cục bộ (**tuyệt đối không chạm vào `randomTickSpeed` toàn thế giới**).
  - `MagitechAnvilQTEHandler.java`: Xử lý rèn phôi kim loại (`forging_heat` `1200°C–1500°C`) và khảm 35 Phụ gia Magitech qua gói tin `c2s_anvil_hammer_strike`. Đảm bảo **An toàn Nguyên tử (`Atomic Safety`)**: nếu người chơi đập trượt QTE hoặc đóng GUI giữa chừng, chỉ giảm chất lượng cộng thêm hoặc mất phụ liệu tiêu hao, **tuyệt đối không bao giờ làm nổ mất vũ khí/trang bị gốc**.
  - `SpiritTrainingDummyBlockEntity` / `Entity`: Hình nộm kiểm thử sát thương hiển thị DPS cửa sổ `10s` và `30s`, được gắn cờ chặn tích điểm `Type D Charge`, chặn hút máu và chặn cộng EXP Mastery.

### 9. New Assets Required
- Blockstates, Block Models, Item Models và Textures cho 13 khối chức năng mới (`magitech_anvil`, `security_laser_barrier`, `bulletin_board_terminal`, `underground_radio_transceiver`, `magitech_sprinkler`, `camouflaged_wall_safe`, `reinforced_quartz_glass`, `cultivation_meditation_mat`, `gathering_qi_beacon`, `cultivation_acceleration_gate`, `beast_stasis_pod`, `anomaly_containment_vault`, `spirit_training_dummy`).

### 10. Existing Assets to Preserve
- 6 model 3D máy móc hiện có (`alchemical_centrifuge`, `arcana_induction_smelter`, `arcana_terminal`, `hydraulic_crystal_densifier`, `mana_pylon_node`, `resonance_chamber`) và các file `.animation.json` trong `assets/texture/3d/`.

### 11. Asset Migration Tasks
- Trong `src/main/resources/assets/arcanaworld/models/block/`:
  - Dịch chuyển toàn bộ 122 khối của `arcana_induction_smelter.json` thêm `[+8.0, 0.0, +8.0]` để đưa từ `[-8.28..8.28]` về đúng tâm khối `[0..16, 0..16, 0..16]`, tạo bản chuẩn `induction_smelter.json`.
  - Căn tâm X/Z cho `resonance_chamber.json` (dịch `[-2.6667, 0, -2.6667]`).
  - Thêm `"parent": "minecraft:block/block"`, `"particle"` và khối `"display"` (với `gui` scale `[0.4, 0.4, 0.4]`, translation `[0, -2.5, 0]` cho các máy cao 2 block) vào cả 6 model máy để không bị tràn khung kho đồ.

### 12. Dependencies
- Phụ thuộc hoàn tất **Phase 6** (216 Items, 5 Modules, 35 Infusions). Phải hoàn thành trước **Phase 8** (`beast_stasis_pod` hồi sinh Linh Thú) và **Phase 9** (`arcana_terminal`, `bulletin_board_terminal`).

### 13. Risks & Mitigations
- **Rủi ro:** Đặt 100 máy Magitech và 20 `magitech_sprinkler` hoạt động cùng lúc kèm Hopper gây tụt TPS hoặc nhân đôi vật phẩm khi chunk unload.
- **Giảm thiểu:** `PylonNetworkManager` chỉ tính toán lại đồ thị khi có sự kiện `BlockPlace`/`BlockBreak`; `LocalSprinklerScheduler` dùng modulo `(pos.asLong() % 100)` nên mỗi tick chỉ có tối đa 1% số Sprinkler chạy; quá trình tạo thành phẩm trong `AbstractMagitechMachineBlockEntity` thực hiện kiểm tra và trừ nguyên liệu trong cùng 1 giao dịch nguyên tử trước khi lưu NBT.

### 14. Acceptance Criteria
- Đủ **19 Khối chức năng** hoạt động đúng đặc tả File `06`.
- Máy trạng thái 8 bước không tiêu hao điện khi `IDLE`/`PAUSED`, không mất nguyên liệu khi mất điện và không nhân đôi output khi chunk unload/reload.
- `mana_pylon_node` cấp nguồn cho máy trong `24.0m` và tăng hồi Mana OOC trong `16.0m` (không cộng dồn nhiều trụ).
- `magitech_sprinkler` tưới tối đa `16 cây/100 ticks` mà gamerule `randomTickSpeed` vẫn giữ nguyên bằng `3`.
- Trượt QTE trên `magitech_anvil` không bao giờ làm mất vũ khí gốc (`WPN-TEST-08`).

### 15. Test Plan
- **GameTests (`MC-TEST-01` đến `MC-TEST-08` & `WPN-TEST-08`):**
  - `MC-TEST-01`: Kiểm tra chuyển đổi 8 trạng thái của `induction_smelter`, `hydraulic_densifier`, `alchemical_centrifuge`.
  - `MC-TEST-02`: Kiểm tra mất điện giữa chừng (`PAUSED_NO_POWER`) và khôi phục điện không làm mất nguyên liệu.
  - `MC-TEST-03`: Kiểm tra `SidedInventory` với Hopper (trên/bên/dưới) và tín hiệu Redstone Comparator, đảm bảo 0 lỗi nhân đôi item.
  - `MC-TEST-04`: Kiểm tra 2 bán kính của `mana_pylon_node` (`24.0m` máy vs `16.0m` người chơi OOC) và quy tắc không cộng dồn.
  - `MC-TEST-05`: Kiểm tra `magitech_sprinkler` xử lý tối đa 16 cây/100 ticks và xác nhận `world.getGameRules().getInt(GameRules.RANDOM_TICK_SPEED) == 3`.
  - `MC-TEST-06`: Kiểm tra 5 Mô-đun nâng cấp máy và đánh đổi nhiệt/năng lượng.
  - `MC-TEST-07`: Kiểm tra `ChunkUnload` và `ChunkLoad` giữa chu kỳ nấu.
  - `MC-TEST-08` & `WPN-TEST-08`: Kiểm tra QTE `magitech_anvil` và tháo phụ gia tại `alchemical_centrifuge`.

### 16. Deliverables
- 19 Khối chức năng & `BlockEntity`, `AbstractMagitechMachineBlockEntity` (8-State FSM), `PylonNetworkManager`, `LocalSprinklerScheduler`, `MagitechAnvilQTEHandler`, 6 model 3D máy đã sửa tọa độ/display và bộ kiểm thử `MC-TEST-01..08`.

#### Danh Sách Task & Subtask Chi Tiết (Phase 7)
- **`TASK-P7-01`: Sửa 6 Model 3D Máy Móc, Chuẩn hóa ID & Xây dựng `AbstractMagitechMachineBlockEntity` (8-State FSM + 5 Modules)**
  - `Subtask P7-01.1`: Dịch tọa độ `[+8, 0, +8]` cho `induction_smelter.json`, căn tâm `resonance_chamber.json`, thêm `"display"` và xử lý khối phụ cao 2 block (`DoubleBlockHalf`).
  - `Subtask P7-01.2`: Lập trình `AbstractMagitechMachineBlockEntity.java` (8 trạng thái, `SidedInventory`, Redstone Comparator, 2 khe Mô-đun nâng cấp) cho `induction_smelter`, `hydraulic_densifier`, `alchemical_centrifuge`.
- **`TASK-P7-02`: Triển khai `PylonNetworkManager` (`24m/16m`), `LocalSprinklerScheduler` (`16 cây/100 ticks`) & `MagitechAnvilQTEHandler`**
  - `Subtask P7-02.1`: Lập trình `PylonNetworkManager.java` (caching theo sự kiện đặt/phá khối) và `LocalSprinklerScheduler.java`.
  - `Subtask P7-02.2`: Lập trình `MagitechAnvilBlockEntity` và `MagitechAnvilQTEHandler` xử lý gói tin `c2s_anvil_hammer_strike` an toàn nguyên tử.
- **`TASK-P7-03`: Triển khai 13 Khối Hạ Tầng, Tu Luyện (`resonance_chamber`, `cultivation_meditation_mat`, `gathering_qi_beacon`), Sinh Vật (`beast_stasis_pod`) & `spirit_training_dummy`**
  - `Subtask P7-03.1`: Lập trình `ResonanceChamberBlockEntity` (Thức tỉnh bổ sung hệ 2–5 và Tẩy tủy đổi hệ theo `[TBD-02-02]`), `CultivationMeditationMatBlock`, `GatheringQiBeaconBlockEntity` (`-15% Mana Cost` luyện tập tại căn cứ), `CultivationAccelerationGateBlockEntity`.
  - `Subtask P7-03.2`: Lập trình `BeastStasisPodBlockEntity` (Hồi sinh Linh Thú `FAINTED` sau `120s`, giảm còn `84s` với nghề `Rift Stalker`), `SpiritTrainingDummyBlockEntity`, và các khối hạ tầng (`arcana_terminal`, `security_laser_barrier`, `bulletin_board_terminal`, `underground_radio_transceiver`, `camouflaged_wall_safe`, `reinforced_quartz_glass`, `anomaly_containment_vault`).

---

## PHASE 8: 12 CUSTOM ENTITIES, 3-PHASE WORLD BOSSES & 3 SPIRIT BEASTS (`1.35x` SHARED BUDGET)

### 1. Objective
Triển khai toàn bộ **12 Thực thể (`Entities`)** từ con số 0 hiện tại theo đúng File `08`: **6 Quái tinh anh/công trình**, **1 Mini-Boss (`void_stalker`)**, **2 World Boss 3-Phase (`flame_serpent_sovereign` & `entropy_sovereign`)** có gửi gói tin `s2c_boss_telegraph_decal` (`0.6s–1.0s` trước đòn đánh) và tuân thủ `DiminishingCCTracker`, cùng hệ thống **3 Chủng loại Linh Thú (`Spirit Beast`: `shadow_panther`, `thunder_wolf`, `frost_hawk`)** với **Máy trạng thái AI 9 bước**, **7 lệnh điều khiển**, tách bạch 3 nguồn tăng trưởng (`Evolution` `+20% HP / +15% Dmg` vs `Profession` tiện ích vs `Equipment` 2 khe), **Chế Độ Song Thú khóa ngân sách `1.35x` (`67.5%` chỉ số mỗi con khác vai trò)** và vòng cổ **`healing_totem_collar` khóa cứng ở `15 HP/phút` không cộng dồn**.

### 2. Scope
- Package `com.arcanaworld.entity`: 6 Elite Mobs (`ember_zombie`, `storm_skeleton`, `caustic_spider`, `terran_husk`, `mutated_test_subject`, `overloaded_security_drone`), 1 Mini-Boss (`void_stalker`), 2 World Bosses (`flame_serpent_sovereign`, `entropy_sovereign`), 9-Step AI FSM, kháng tính nguyên tố và bảng rơi đồ.
- Package `com.arcanaworld.spiritbeast`: `SpiritBeastEntity` (`shadow_panther`, `thunder_wolf`, `frost_hawk`), `SpiritBeastCommandManager` (7 lệnh), `DualSpiritBeastBudgetCalculator` (`1.35x` = `0.675x` mỗi con), `BeastStasisManager`, `HealingTotemCollarHandler` (`15 HP/min`).
- Package `com.arcanaworld.network`: `SpiritBeastCommandC2SPayload` (`c2s_spirit_beast_command`).

### 3. Source Documents (`docs/integrated_rework/...`)
- `08_ENTITIES_MOBS_AND_BEAST_TAMING.md` (Toàn bộ Mục 1 đến Mục 9)
- `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` (Phần VIII, Mục 11.5, `IMP-016`, `IMP-017`)
- `SYSTEM_ARCHITECTURE.md` (Mục 5.2, 6.1, 6.2, 7.1, 7.2)
- Báo cáo kiểm toán tài nguyên: `asset_tc.md` (Mục 2.9 — 4 model thực thể 3D `black_bone_warrior`, `black_hound`, `ice_hound`, `stone_golem` và `Flame Serpent`)

### 4. Existing Code to Reuse (`KEEP` / `KEEP WITH MODIFICATION`)
- **`KEEP`:**
  - `src/client/java/com/arcanaworld/client/vfx/FlameSerpentBbModel.java`: Tái sử dụng trực tiếp bộ dựng hình 3D `.bbmodel` 242 khối của Hỏa Xà cho World Boss Rift Tier 4 **`arcanaworld:flame_serpent_sovereign`** (*Hắc Hỏa Cự Xà*) theo đúng chỉ định tại Mục 4.2 File `08`!

### 5. Code to Refactor (`REFACTOR`)
- Không có class entity cũ cần refactor (hiện tại `0` entity được đăng ký).

### 6. Code to Replace (`REPLACE`)
- Không có class entity cũ cần thay thế.

### 7. Code to Remove (`REMOVE`)
- Không có file cần xóa trong Phase 8.

### 8. New Classes/Packages Required
- **`com.arcanaworld.entity`:**
  - `ArcanaEntityAttributes.java`: Đăng ký `DefaultAttributeContainer` và bảng Kháng tính Nguyên tố (`Elemental Resistance Profile`) cho 12 thực thể.
  - **6 Quái tinh anh:** `EmberZombieEntity`, `StormSkeletonEntity`, `CausticSpiderEntity`, `TerranHuskEntity`, `MutatedTestSubjectEntity`, `OverloadedSecurityDroneEntity`.
  - **1 Mini-Boss:** `VoidStalkerEntity` (`380 HP`, cơ chế dịch chuyển ngắn + phát `s2c_boss_telegraph_decal` `0.6s` trước đòn chém không gian).
  - **2 World Boss 3-Phase:**
    - `FlameSerpentSovereignEntity` (`1,100 HP`, Rift T4 Boss — Phase 1 `100%..65%`: Quét đuôi & Phun đạn lửa; Phase 2 `65%..30%`: Lặn ngầm & Cột dung nham có Telegraph `0.8s`; Phase 3 `<30%`: Cuồng nộ Hắc Hỏa & Mưa thiên thạch).
    - `EntropySovereignEntity` (`1,600 HP`, Rift T5 Pinnacle Boss — Phase 1 `100%..65%`: Xung lực trọng trường; Phase 2 `65%..30%`: Cổng đa chiều & Vùng trì hoãn thời gian; Phase 3 `<30%`: Sụp đổ thực tại có Telegraph `1.0s` & Lõi trụ năng lượng).
- **`com.arcanaworld.spiritbeast`:**
  - `SpiritBeastRole.java`: Enum 3 vai trò chiến thuật bắt buộc phân biệt: `MELEE_STRIKER` (`shadow_panther`), `TANK_VANGUARD` (`thunder_wolf`), `RANGED_SUPPORT` (`frost_hawk`).
  - `SpiritBeastAIState.java`: Máy trạng thái AI **9 bước chuẩn**: `IDLE_FOLLOW`, `COMBAT_ENGAGE`, `EXECUTING_SKILL`, `RETURNING_TO_OWNER`, `HOLD_POSITION`, `GATHER_ASSIST`, `LOW_HP_RETREAT`, `FAINTED_STASIS`, `STORED_IN_CAPSULE`.
  - `SpiritBeastEntity.java`:
    - Thuần hóa khi HP quái hoang dã $\le 15\%$ bằng `astral_taming_tether` / `beast_restraint_tool` và thức ăn tương ứng.
    - Tiến hóa ở **Lv 50**: Mở khóa hình thái 3D tiến hóa, mở khóa 1 kỹ năng chủ động và chỉ cộng nền **`+20% Max HP`, `+15% Base Damage`** (`IMP-016`).
    - Quản lý 2 khe trang bị Linh Thú (`armored_beast_barding`, `thunder_beast_horn_enhancer`, `healing_totem_collar`, `undead_phylactery_collar`) trong trần toàn cục (`+45% Bonus HP`, `+35% Bonus Dmg`, `14 Armor`).
    - Khi $\text{HP} \le 0$: Tuyệt đối không chết mất xác vĩnh viễn mà chuyển sang trạng thái **`FAINTED`** và tự thu vào `beast_capsule_storage` của chủ nhân để đem về hồi sinh tại `beast_stasis_pod` (`120s` cơ bản / `84s` nếu chủ nhân có perk `Rift Stalker`).
  - `DualSpiritBeastBudgetCalculator.java` (`IMP-017` — `LOCKED`):
    - Người chơi thường chỉ triệu hồi tối đa `1` Linh Thú tại một thời điểm.
    - Đại Sư `Rift Stalker` (Lv 71+) được triệu hồi đồng thời **`2` Linh Thú có vai trò khác nhau** (`beast1.getRole() != beast2.getRole()`).
    - Ngay khi 2 Linh Thú cùng hiện diện trên thế giới, áp dụng hệ số **`dualSpiritBeastScale = 0.675f`** (`67.5%` Max HP và `67.5%` Tổng Sát Thương cho mỗi con $\rightarrow$ tổng ngân sách hai con bằng đúng **`1.35x`** một Linh Thú đơn lẻ).
    - Nếu 1 trong 2 Linh Thú bị đánh gục (`FAINTED`) hoặc thu hồi vào bình, sau đúng **`60 ticks` (`3.0s`)**, Linh Thú còn lại trên sân tự động khôi phục từ `67.5%` lên `100%` chỉ số đơn lẻ.
  - `HealingTotemCollarHandler.java` (`IMP-016` — `LOCKED`):
    - Hồi **`1.0 HP` mỗi `80 ticks` (`4.0 giây` = đúng `15 HP/phút`)** cho chủ nhân và Linh Thú trong bán kính `5.0m`.
    - Khóa chống cộng dồn (`lastCollarHealTick` trên người chơi): dù có 2 hay 10 Linh Thú đeo `healing_totem_collar` đứng cạnh, tốc độ hồi vẫn khóa cứng ở `15 HP/phút`.

### 9. New Assets Required
- Chuyển và tích hợp 4 bộ model/animation 3D có sẵn trong `assets/texture/3d/` (`black-hound`, `ice-hound`, `stone-golem`, `black-bone-warrior`) vào `src/main/resources/assets/arcanaworld/models/entity/` & `textures/entity/` cùng các model/texture cho các thực thể còn lại (`frost_hawk`, `caustic_spider`, `overloaded_security_drone`, `void_stalker`, `entropy_sovereign`).
- Bảng rơi chiến lợi phẩm (`data/arcanaworld/loot_table/entities/*.json`) cho 9 quái/Boss.

### 10. Existing Assets to Preserve
- `models/vfx/flame_serpent_projectile.bbmodel` & `textures/vfx/fire/flame_serpent_atlas.png` (dùng chung cho `FlameSerpentSovereignEntity`).
- 4 thư mục model 3D thực thể trong `d:\rpg-mod\assets\texture\3d\{black-bone-warrior,black-hound,ice-hound,stone-golem}`.

### 11. Asset Migration Tasks
- Sao chép các file `.bbmodel` / `.geo.json`, `.animation.json` và `.png` của `black_hound` (dùng cho `shadow_panther` / `thunder_wolf`), `ice_hound`, `stone_golem` (`terran_husk`), `black_bone_warrior` (`storm_skeleton`) từ `assets/texture/3d/` vào `src/main/resources/assets/arcanaworld/` và viết bộ dựng `GeoEntityModelRenderer` nhẹ (tương tự `FlameSerpentBbModel`) để đọc trực tiếp khung xương và keyframe animation mà không phụ thuộc cứng vào thư viện ngoài.

### 12. Dependencies
- Phụ thuộc hoàn tất **Phase 3** (`DiminishingCCTracker`, `StatusEffects`), **Phase 6** (vật phẩm thuần hóa và trang bị Linh Thú) và **Phase 7** (`beast_stasis_pod`).

### 13. Risks & Mitigations
- **Rủi ro:** Linh Thú bị kẹt ở chunk chưa tải khi chủ nhân dịch chuyển xa, đổi chiều không gian (`PlayerChangeDimension`) hoặc đăng xuất (`PlayerDisconnect`), dẫn đến mất Linh Thú hoặc nhân bản thực thể.
- **Giảm thiểu:** Khi `PlayerDisconnect`, Server tự động lưu trạng thái Linh Thú vào `ArcanaPlayerComponent` và `discard()` thực thể ngoài thế giới; khi `PlayerJoin` hoặc `PlayerChangeDimension`, Server triệu hồi lại từ dữ liệu chủ nhân và áp dụng lại ngay hệ số `0.675f` nếu đang ở Chế Độ Song Thú.

### 14. Acceptance Criteria
- Đủ **12 Thực thể** đăng ký vào `Registries.ENTITY_TYPE` và hoạt động đúng AI, kháng tính, bảng rơi đồ.
- 2 World Boss chuyển Phase mượt mà ở ngưỡng `65% HP` và `30% HP`, phát `s2c_boss_telegraph_decal` trước đòn nguy hiểm và tuân thủ `DiminishingCCTracker`.
- Chế Độ Song Thú chặn triệu hồi 2 con trùng vai trò, áp dụng chính xác hệ số `0.675x` (`67.5%` HP & Dmg mỗi con = `1.35x` tổng) và khôi phục lên `100%` sau `3.0s` khi 1 con gục.
- `healing_totem_collar` hồi đúng `15 HP/phút` và không cộng dồn khi đứng cạnh nhiều Linh Thú.
- Thời gian xử lý AI toàn bộ Quái, Boss & Linh Thú giữ ở mức `<= 1.20 ms/tick` (cập nhật đường đi mỗi `10–20 ticks`).

### 15. Test Plan
- **GameTests (`PET-TEST-01` đến `PET-TEST-08` & `BOSS-TEST-01..03`):**
  - `PET-TEST-01`: Thuần hóa, lên cấp Lv 50 và kiểm tra chỉ số tiến hóa (`+20% HP`, `+15% Dmg`).
  - `PET-TEST-02`: Đại Sư `Rift Stalker` triệu hồi 2 Linh Thú khác vai trò (`thunder_wolf` + `shadow_panther`) $\to$ xác nhận HP và Dmg mỗi con nhân đúng `0.675f` (`89.1 HP / 6.60 Dmg` và `72.9 HP / 7.76 Dmg`).
  - `PET-TEST-03`: Thử triệu hồi 2 Linh Thú cùng vai trò (`2x shadow_panther`) $\to$ xác nhận Server từ chối.
  - `PET-TEST-04`: Kiểm tra `healing_totem_collar` hồi đúng `1.0 HP / 80 ticks` (`15 HP/phút`) và không nhân đôi khi đứng giữa 2 Linh Thú cùng đeo vòng cổ.
  - `PET-TEST-05`: Đánh Linh Thú về `0 HP` $\to$ chuyển sang `FAINTED` (không chết mất xác) và hồi sinh tại `beast_stasis_pod` (`120s` / `84s`).
  - `PET-TEST-06`: Trong Chế Độ Song Thú, làm 1 con bị `FAINTED` $\to$ sau `60 ticks` (`3.0s`), con còn lại khôi phục về `100%` HP/Dmg tối đa.
  - `PET-TEST-07`: Kiểm tra chuyển Dimension và Logout/Login đồng bộ Linh Thú không nhân bản UUID.
  - `PET-TEST-08`: Kiểm tra 7 lệnh điều khiển (`c2s_spirit_beast_command`) và giới hạn khoảng cách `24.0m` (`36.0m` với `Rift Stalker`).

### 16. Deliverables
- 12 Thực thể (`Entities`), 2 World Boss 3-Phase, hệ thống Linh Thú (`SpiritBeastEntity`, `DualSpiritBeastBudgetCalculator`, `HealingTotemCollarHandler`), bộ dựng 3D Entity Renderer và bộ kiểm thử `PET-TEST-01..08`.

#### Danh Sách Task & Subtask Chi Tiết (Phase 8)
- **`TASK-P8-01`: Tích hợp 3D Entity Models & Triển khai 6 Quái Tinh Anh + 1 Mini-Boss (`void_stalker`)**
  - `Subtask P8-01.1`: Di chuyển model/animation từ `assets/texture/3d/` vào `src/main/resources/` và viết `GeoEntityModelRenderer.java`.
  - `Subtask P8-01.2`: Lập trình 6 Quái tinh anh (`ember_zombie`, `storm_skeleton`, `caustic_spider`, `terran_husk`, `mutated_test_subject`, `overloaded_security_drone`) và Mini-Boss `VoidStalkerEntity`.
- **`TASK-P8-02`: Triển khai 2 World Boss 3-Phase (`flame_serpent_sovereign` & `entropy_sovereign`)**
  - `Subtask P8-02.1`: Lập trình `FlameSerpentSovereignEntity` (`1,100 HP`, 3 Phase, tái sử dụng `FlameSerpentBbModel` và phát `s2c_boss_telegraph_decal`).
  - `Subtask P8-02.2`: Lập trình `EntropySovereignEntity` (`1,600 HP`, 3 Phase, cơ chế Lõi trụ năng lượng và `DiminishingCCTracker`).
- **`TASK-P8-03`: Triển khai Hệ thống Linh Thú (`Spirit Beast`), Chế Độ Song Thú (`1.35x`) & `healing_totem_collar` (`15 HP/phút`)**
  - `Subtask P8-03.1`: Lập trình `SpiritBeastEntity.java` (3 chủng loại `shadow_panther`, `thunder_wolf`, `frost_hawk`, AI 9 bước, Tiến hóa Lv 50 `+20% HP / +15% Dmg`, trạng thái `FAINTED`).
  - `Subtask P8-03.2`: Lập trình `DualSpiritBeastBudgetCalculator.java` (`0.675x` mỗi con khác vai trò, khôi phục `100%` sau `3.0s` khi 1 con gục) và `SpiritBeastCommandManager.java` (7 lệnh).
  - `Subtask P8-03.3`: Lập trình `HealingTotemCollarHandler.java` khóa trần `15 HP/phút` không cộng dồn.

---

## PHASE 9: 4 URBAN PROFESSIONS (36 PERKS), 3-TAB NPC MENU & FACTION/CREDIT ECONOMY

### 1. Objective
Triển khai hệ thống **4 Đại Nghề Đô Thị (`Arcane Blacksmith`, `Apothecary & Alchemist`, `Magitech Engineer`, `Rift Stalker`)** từ Lv 1–100 với **36 Perks chuyên môn hóa không cộng chỉ số chiến đấu thô (`IMP-017`)**, hệ thống **Danh tiếng 4 Đại Thế Lực (`-1000..+3000`)**, tiền tệ **`Arcana Credit (₳)`** (Thẻ kỹ thuật số `arcana_id_card` + 3 mệnh giá xu vật lý `credit_token_1/100/10000` + giao dịch ATM tại `arcana_terminal`), và **Giao diện NPC 3-Tab nguyên tử (`Tab 1: Mua/Bán`, `Tab 2: Dịch vụ Nghề Solo`, `Tab 3: Nhiệm vụ/Hợp đồng`)** đảm bảo cam kết **100% Không Khóa Nội Dung Solo (`Zero Solo Content Gating`)**.

### 2. Scope
- Package `com.arcanaworld.profession`: `ProfessionType` (4 nghề), `ProfessionProgressionManager` (Lv 1–100 + Anti-Exploit EXP), `PerkEffectResolver` (36 Perks), `NpcThreeTabMenuHandler`, `NpcEconomyLedger` (Giao dịch nguyên tử + Chống vòng lặp mua-rã-bán), `FactionStandingManager` (4 Phe: `hunter_association`, `the_veil`, `radical_syndicates`, `black_market`).
- Package `com.arcanaworld.network`: `NpcServiceActionC2SPayload` (`c2s_npc_service_action`).

### 3. Source Documents (`docs/integrated_rework/...`)
- `09_PROFESSIONS_AND_SKILL_TREES.md` (Toàn bộ Mục 1 đến Mục 8)
- `01_GAME_LORE_AND_WORLD_SETTING.md` (Mục 4, 5, 6 — Ma trận 4 Đại Thế Lực, Danh tiếng `-1000..+3000`, Quest Framework)
- `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` (Mục 8.4, `IMP-017`)

### 4. Existing Code to Reuse (`KEEP` / `KEEP WITH MODIFICATION`)
- Sử dụng `ArcanaPlayerComponent` (đã tạo ở Phase 2) nơi lưu trữ `professionLevelMap`, `factionStandingMap` và `arcanaCreditBalance`.

### 5. Code to Refactor (`REFACTOR`)
- Không có class nghề nghiệp cũ cần refactor (hiện tại `0` class nghề nghiệp trong repo).

### 6. Code to Replace (`REPLACE`)
- Không có class cũ cần thay thế.

### 7. Code to Remove (`REMOVE`)
- Không có file cần xóa trong Phase 9.

### 8. New Classes/Packages Required
- **`com.arcanaworld.profession`:**
  - `ProfessionType.java`: 4 nghề (`ARCANE_BLACKSMITH`, `APOTHECARY_ALCHEMIST`, `MAGITECH_ENGINEER`, `RIFT_STALKER`).
  - `ProfessionProgressionManager.java`: Quản lý EXP nghề Lv 1–100, áp dụng quy tắc giảm dần EXP khi chế tạo lặp lại cùng 1 món Tier thấp (`Anti-Grind Diminishing Returns`).
  - `PerkEffectResolver.java`: Thực thi 36 Perks (9 Perks/nghề) tuân thủ nghiêm ngặt **`IMP-017`**:
    - **0% Raw Combat Stat Inflation:** Không có bất kỳ perk nào cộng thẳng `% Damage`, `% Max HP` hay `% Resistance` cho người chơi hay Linh Thú.
    - **`Arcane Blacksmith` Lv 90 (`Masterwork Socket`):** Chỉ cộng `+1 khe Phụ gia Magitech` cho trang bị **Tier 2 – Tier 3**, tuyệt đối không áp dụng cho Tier 4–6 và không bao giờ vượt trần cứng **3 khe**.
    - **`Apothecary` Lv 80 (`Potent Decoction`):** Tăng **`+15%` hiệu lực hồi phục** chỉ cho dược phẩm gắn cờ `arcanaworld:crafted_by_master_apothecary = true`, vẫn chịu quy tắc Bão hòa `30.0s`.
    - **`Rift Stalker`:** Giảm `-30%` thời gian hồi sinh Linh Thú tại `beast_stasis_pod` (`120s -> 84s`), tăng `+50%` tầm còi gọi (`24m -> 36m`), giảm `25%` thức ăn chăm sóc, mở khóa Chế Độ Song Thú `1.35x` ở Lv 71+, và khóa trần tăng tỷ lệ rơi nguyên liệu hiếm ở **`+15%` (loại trừ hoàn toàn vật phẩm rơi độc quyền của Boss)**.
  - `NpcThreeTabMenuHandler.java` & `NpcEconomyLedger.java`:
    - Xử lý gói tin `c2s_npc_service_action` bằng **Giao dịch Nguyên tử (`Atomic Transaction`)**: Kiểm tra khoảng cách tới NPC $\le 6.0\text{m}$, kiểm tra đủ số dư `₳` và nguyên liệu trong túi đồ, trừ tiền và nguyên liệu trước rồi mới trao thành phẩm trong cùng 1 khối đồng bộ.
    - **Cam kết Solo (`Tab 2 — Craft / Upgrade / Service`):** Cho phép người chơi Solo mang nguyên liệu + phí dịch vụ `₳` đến NPC bậc thầy để rèn vũ khí, khảm phụ gia, pha thuốc hoặc sửa máy mà không bắt buộc phải tự cày cả 4 nghề lên Lv 100.
    - **Chống trục lợi kinh tế (`Anti-Arbitrage`):** Giá bán lại thành phẩm cho NPC luôn thấp hơn tổng giá mua nguyên liệu thô ($\text{SellPrice} \le 0.45 \times \sum \text{IngredientBuyCost}$).
  - `FactionStandingManager.java`: Quản lý điểm Danh tiếng `-1000..+3000` với 4 Thế lực (`Hunter Association`, `The Veil`, `Radical Syndicates`, `Neutral Black Market`), áp dụng hệ số lan truyền xung đột phe phái khi hoàn thành hợp đồng tại `bulletin_board_terminal`.

### 9. New Assets Required
- 4 file JSON cấu hình cây kỹ năng nghề & bảng dịch vụ NPC trong `src/main/resources/data/arcanaworld/professions/`.
- Sprite giao diện `textures/gui/npc_three_tab_menu.png` và icon cho 4 Nghề / 4 Thế lực.

### 10. Existing Assets to Preserve
- Các item kinh tế và hợp đồng đã có trong `textures/item/` (`black_market_smuggler_coin.png`, `hunter_badge_rank_d..s.png`, `forged_travel_visa.png`, `underground_blood_contract.png`).

### 11. Asset Migration Tasks
- Không có di chuyển asset trong Phase 9.

### 12. Dependencies
- Phụ thuộc hoàn tất **Phase 6** (216 Items, Enchanting), **Phase 7** (`arcana_terminal`, `bulletin_board_terminal`, `beast_stasis_pod`) và **Phase 8** (Linh Thú `1.35x` cho nghề `Rift Stalker`).

### 13. Risks & Mitigations
- **Rủi ro:** Người chơi gửi gói tin `c2s_npc_service_action` giả mạo với `slot` âm hoặc spam gói tin cùng tick để nhân đôi tiền `Arcana Credit (₳)`.
- **Giảm thiểu:** `PacketRateLimiter` giới hạn tối đa `4 gói/giây`; `NpcEconomyLedger` kiểm tra `slot >= 0 && slot < inventory.size()`, khóa đồng bộ trên thực thể `ServerPlayerEntity` và từ chối mọi giao dịch có khoảng cách tới NPC $> 6.0\text{m}$.

### 14. Acceptance Criteria
- Đủ **4 Đại Nghề (36 Perks)** hoạt động từ Lv 1–100, tuân thủ 100% quy tắc `IMP-017` (0% cộng chỉ số chiến đấu thô, Blacksmith `+1 slot` chỉ cho T2–T3 $\le 3$ khe, Apothecary `+15%` thuốc tự chế, Rift Stalker `+15%` drop thường không tính đồ Boss).
- Người chơi Solo có thể sử dụng đầy đủ dịch vụ rèn, khảm, bào chế và nâng cấp tại Tab 2 của NPC bằng nguyên liệu + `₳`.
- Không tồn tại bất kỳ công thức mua-chế-bán nào tạo lời tiền `₳` vô hạn.

### 15. Test Plan
- **Unit & GameTests (`PROF-TEST-01` đến `PROF-TEST-05`):**
  - `PROF-TEST-01`: Kiểm tra toàn bộ 36 Perks không làm thay đổi chỉ số `GENERIC_ATTACK_DAMAGE` hay `GENERIC_MAX_HEALTH` cơ bản của người chơi.
  - `PROF-TEST-02`: Kiểm tra perk `Masterwork Socket` của Blacksmith cộng `+1 khe` trên vũ khí T2–T3 nhưng giữ nguyên trên vũ khí T4–T6 và không vượt 3 khe.
  - `PROF-TEST-03`: Kiểm tra giao dịch nguyên tử tại NPC 3-Tab và nạp/rút `credit_token_1/100/10000` tại `arcana_terminal`.
  - `PROF-TEST-04`: Quét toàn bộ bảng giá NPC xác nhận $\text{SellPrice} < \text{CraftCost}$ (0 vòng lặp tiền vô hạn).
  - `PROF-TEST-05`: Kiểm tra ma trận thay đổi Danh tiếng 4 Thế lực (`-1000..+3000`).

### 16. Deliverables
- `ProfessionProgressionManager`, `PerkEffectResolver` (36 Perks), `NpcThreeTabMenuHandler`, `NpcEconomyLedger`, `FactionStandingManager` và bộ kiểm thử `PROF-TEST-01..05`.

#### Danh Sách Task & Subtask Chi Tiết (Phase 9)
- **`TASK-P9-01`: Triển khai `ProfessionProgressionManager` & `PerkEffectResolver` (4 Nghề, 36 Perks chuẩn `IMP-017`)**
  - `Subtask P9-01.1`: Viết `ProfessionProgressionManager.java` và nạp 4 file JSON cấu hình 36 Perks.
  - `Subtask P9-01.2`: Cài đặt `PerkEffectResolver.java` cho `Arcane Blacksmith`, `Apothecary & Alchemist`, `Magitech Engineer`, `Rift Stalker`.
- **`TASK-P9-02`: Triển khai `NpcThreeTabMenuHandler`, `NpcEconomyLedger` (`Arcana Credit ₳`) & `FactionStandingManager`**
  - `Subtask P9-02.1`: Lập trình hệ thống tiền tệ `Arcana Credit (₳)` trên `arcana_id_card`, đổi xu vật lý tại `arcana_terminal` và kiểm toán chống trục lợi giá.
  - `Subtask P9-02.2`: Lập trình `NpcThreeTabMenuHandler.java` (Tab 1 Mua/Bán, Tab 2 Dịch vụ Nghề Solo, Tab 3 Hợp đồng) và `FactionStandingManager.java`.

---

## PHASE 10: WORLDGEN, 7 ORES, 8 CUSTOM BIOMES (`<=12%`), 14 STRUCTURES & RIFT ARENA SAFETY

### 1. Objective
Nâng cấp hệ thống sinh thế giới từ 5 file quặng cơ bản lên kiến trúc Worldgen hoàn chỉnh theo File `05`, File `07` và File `10` (`IMP-018`):
1. Chuẩn hóa **5 Quặng Cơ Bản + 2 Quặng Trung Cấp** (tách `ember_ore` thành `arcanaworld:ore_ember_deep` ở $Y = -64..-16$ toàn Overworld và `arcanaworld:ore_ember_barrens_exposed` ở $Y = -16..+40$ riêng cho `ashen_ember_barrens`; thêm biến thể Deepslate và 2 quặng trung cấp `storm_crystal_ore` ở $Y = 90..220$, `deepslate_umbral_iron_ore` ở $Y = -60..-30$).
2. Triển khai **8 Quần Xã Dị Biến Overworld** (`6` bề mặt/đại dương + `2` hang ngầm) với thuật toán **`ArcanaBiomeParameterOverlay`** (`SplitMix64 Region Hash Gate` + `6D Multi-Noise Hyperboxes`) khóa diện tích bề mặt dị biến ở **`10.8%` ($\le 12.0\%$)**.
3. Triển khai **4 Cấu trúc Vanilla cải tạo**, **10 Công trình/Dungeon Custom**, **4 Điểm tụ linh tự nhiên** và **Cổng Vết Nứt (`Arcane Rift` T1–T5)**.
4. Tách biệt tuyệt đối **Dimension ID `arcanaworld:rift_arena`** và **Biome ID `arcanaworld:rift_arena_biome`**, triển khai **`ArenaSessionManager`** (`ReturnAnchor`, Khóa 1 Boss hoạt động duy nhất, Sổ cái chống rơi đồ 2 lần `Anti-Double-Loot Ledger`).

### 2. Scope
- Package `com.arcanaworld.worldgen`: `ArcanaOreWorldgen` (7 loại quặng + biến thể Deepslate), `ArcanaBiomeParameterOverlay` ($\le 12\%$ coverage), `RiftStructureGenerator`, `ArenaSessionManager`, `SafeReturnAnchorHandler`.
- Package `com.arcanaworld.registry`: `ArcanaBlocks` (bổ sung các khối quặng Deepslate & Trung cấp cùng khối cấu trúc Đấu trường bất khả xâm phạm).
- Dữ liệu JSON Worldgen trong `src/main/resources/data/arcanaworld/worldgen/` và `dimension/`.

### 3. Source Documents (`docs/integrated_rework/...`)
- `10_BIOMES_CATALOG.md` (Toàn bộ 8 Quần xã Overworld + 1 Quần xã Đấu trường, thuật toán `SplitMix64` $\le 12\%$)
- `07_STRUCTURES_AND_WORLDGEN.md` (4 Cấu trúc Vanilla cải tạo, 10 Công trình Custom, 4 Điểm tụ linh, Rift T1–T5, `arcanaworld:rift_arena`)
- `05_MATERIALS_AND_ITEM_CATALOG.md` (Mục 2 — 7 loại quặng & giải quyết xung đột `ember_ore` `IMP-018`)
- `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` (Phần IX, `IMP-018`)

### 4. Existing Code to Reuse (`KEEP` / `KEEP WITH MODIFICATION`)
- **`KEEP WITH MODIFICATION`:**
  - `src/main/java/com/arcanaworld/content/ArcanaOreRegistry.java`: Giữ 5 khối quặng cơ bản (`ember_ore`, `aquamarine_ore`, `terran_ore`, `verdant_ore`, `gale_quartz_ore`), nâng `terran_ore` lên `strength(4.5f, 1200.0f)` (kháng nổ cao theo File `05`), bổ sung các biến thể `deepslate_*_ore` và 2 quặng trung cấp (`storm_crystal_ore`, `deepslate_umbral_iron_ore`).

### 5. Code to Refactor (`REFACTOR`)
- `src/main/java/com/arcanaworld/world/ArcanaOreWorldgen.java` $\rightarrow$ Chuyển vào `com.arcanaworld.worldgen.ArcanaOreWorldgen.java`:
  - Thay thế `ember_ore` đơn lẻ bằng 2 Placed Features chuẩn `IMP-018`:
    1. `arcanaworld:ore_ember_deep` ($Y = -64..-16$, phân bố tam giác chuẩn trong Overworld).
    2. `arcanaworld:ore_ember_barrens_exposed` ($Y = -16..+40$, chỉ sinh trong quần xã `arcanaworld:ashen_ember_barrens`).
  - Đăng ký `arcanaworld:ore_storm_crystal_high` ($Y = 90..220$, đỉnh núi cao & `tempest_spire_peaks`) và `arcanaworld:ore_umbral_iron_dark` ($Y = -60..-30$).

### 6. Code to Replace (`REPLACE`)
- Thay thế 5 texture khối quặng `64×64` bị nhiễu màu do thu nhỏ từ ảnh AI (`textures/block/{aquamarine,ember,gale_quartz,terran,verdant}_ore.png` — có tới `1,897..2,439` màu) bằng bộ texture pixel-art `16×16` sắc nét ăn khớp hoàn hảo với vân đá `stone.png` và `deepslate.png` của Minecraft Vanilla.

### 7. Code to Remove (`REMOVE`)
- Xóa `data/arcanaworld/worldgen/placed_feature/ember_ore.json` cũ (đã được thay thế bởi `ore_ember_deep.json` và `ore_ember_barrens_exposed.json`).

### 8. New Classes/Packages Required
- **`com.arcanaworld.worldgen`:**
  - `ArcanaBiomeParameterOverlay.java`:
    - Thực thi cổng băm `SplitMix64 Region Hash Gate` kết hợp hộp siêu phẳng 6 chiều (`6D Multi-Noise`: Temperature, Humidity, Continentalness, Erosion, Weirdness, Depth) cho 8 Quần xã Overworld (`ashen_ember_barrens`, `mistveil_spirit_forest`, `tempest_spire_peaks`, `glacial_aurora_tundra`, `corrupted_miasma_swamp`, `abyssal_trench_expanse` + 2 quần xã ngầm `crystalline_geode_cavern`, `umbral_echo_depths`).
    - Khóa tỷ lệ diện tích bề mặt dị biến ở mức trung bình **`10.8%` (trần cứng $\le 12.0\%$)** và khoảng cách tối thiểu giữa 2 vùng dị biến $\ge 600\text{ blocks}$.
  - `ArenaSessionManager.java` & `SafeReturnAnchorHandler.java`:
    - Quản lý chiều không gian đấu trường **`arcanaworld:rift_arena`** (sử dụng quần xã **`arcanaworld:rift_arena_biome`** — tuyệt đối không nhầm lẫn ID giữa Dimension và Biome theo `IMP-018`).
    - Trước khi dịch chuyển tổ đội qua cổng Rift T3–T5 vào Đấu trường, lưu `riftArenaReturnAnchor` (`dimension`, `pos`, `yaw`) vào `ArcanaPlayerComponent`.
    - **Bảo vệ khối Đấu trường:** Chặn hoàn toàn việc đặt/phá block của người chơi trong `arcanaworld:rift_arena` khi phiên đấu đang diễn ra.
    - **Single Active Boss Lock & Anti-Double-Loot Ledger:** Mỗi `ArenaInstanceId` chỉ sinh đúng `1` Boss duy nhất (không nhân bản Boss khi người chơi ra/vào cổng hoặc relog) và ghi nhận `rewardClaimed = true` xuống đĩa ngay khi Boss bị hạ để chống nhân đôi chiến lợi phẩm khi server tắt đột ngột.
    - **Cơ chế Hồi hương An toàn (`Safe Return`):** Khi Boss bị tiêu diệt (sau `30s` nhặt đồ), khi người chơi chết, hết giờ (`15 phút`), hoặc đăng nhập lại (`PlayerJoin`) vào một phiên đấu đã đóng $\rightarrow$ dịch chuyển an toàn về đúng `riftArenaReturnAnchor` (hoặc Spawn Point nếu tọa độ cũ bị chặn).

### 9. New Assets Required
- **11 texture pixel-art `16×16` cho khối quặng** (5 quặng đá thường + 4 quặng Deepslate + `storm_crystal_ore` + `deepslate_umbral_iron_ore`) cùng Blockstates, Block Models, Item Models và Loot Tables trong `data/arcanaworld/loot_table/blocks/`.
- **9 file JSON Biome** trong `data/arcanaworld/worldgen/biome/` (8 Overworld Biomes + `rift_arena_biome.json`).
- **1 file JSON Dimension & Dimension Type** trong `data/arcanaworld/dimension/rift_arena.json` và `dimension_type/rift_arena.json`.
- Cấu hình JSON Jigsaw Structure, Template Pool và Structure Set cho 10 công trình Custom và 4 điểm tụ linh.

### 10. Existing Assets to Preserve
- Các file `configured_feature` và `placed_feature` của `aquamarine_ore`, `terran_ore`, `verdant_ore`, `gale_quartz_ore` (cập nhật tham số theo File `05`).

### 11. Asset Migration Tasks
- Thay thế 5 file PNG `64×64` trong `textures/block/*_ore.png` bằng bản `16×16` pixel-art chuẩn Vanilla.

### 12. Dependencies
- Phụ thuộc hoàn tất **Phase 7** (19 khối chức năng đặt trong công trình) và **Phase 8** (12 thực thể & 2 World Boss cho Spawn Pool và Rift Arena).

### 13. Risks & Mitigations
- **Rủi ro:** Người chơi bị kẹt vĩnh viễn trong chiều không gian `arcanaworld:rift_arena` sau khi Server khởi động lại hoặc crash giữa trận đánh Boss.
- **Giảm thiểu:** Trong sự kiện `ServerPlayConnectionEvents.JOIN` (`PlayerJoin`), `SafeReturnAnchorHandler` luôn kiểm tra nếu `player.getWorld().getRegistryKey() == RIFT_ARENA_DIM` mà phiên đấu `ArenaSession` không còn ở trạng thái `ACTIVE`, lập tức dịch chuyển người chơi về `riftArenaReturnAnchor` ở tick đầu tiên.

### 14. Acceptance Criteria
- Quét 10 World Seeds độc lập (vùng `4096×4096 blocks` mỗi seed) xác nhận tổng diện tích 6 Biome dị biến bề mặt luôn nằm trong khoảng **`8.5% – 12.0%`** (trung bình `~10.8%`), không bao giờ vượt trần `12.0%`.
- `ore_ember_deep` sinh ở $Y = -64..-16$ và `ore_ember_barrens_exposed` chỉ sinh ở $Y = -16..+40$ trong `ashen_ember_barrens` (không dùng điều kiện ánh sáng `light_level` để sinh quặng).
- Dimension `arcanaworld:rift_arena` và Biome `arcanaworld:rift_arena_biome` tách biệt rõ ràng; vào/ra/relog/crash trong Đấu trường luôn hồi hương an toàn về `ReturnAnchor`, không sinh 2 Boss và không rơi 2 lần đồ Boss.

### 15. Test Plan
- **Unit & GameTests (`WG-TEST-01` đến `WG-TEST-08`):**
  - `WG-TEST-01`: Chạy bài kiểm tra lấy mẫu `ArcanaBiomeParameterOverlay` trên **10 Seeds ngẫu nhiên** (`10,000` điểm mẫu/seed), xác nhận tỷ lệ Biome dị biến bề mặt $\le 12.0\%$.
  - `WG-TEST-02`: Kiểm tra phân bố độ cao $Y$ của `ore_ember_deep` ($-64..-16$) và `ore_ember_barrens_exposed` ($-16..+40$).
  - `WG-TEST-03`: Kiểm tra tách biệt `RegistryKey<World> RIFT_ARENA` và `RegistryKey<Biome> RIFT_ARENA_BIOME`.
  - `WG-TEST-04`: Kiểm tra dịch chuyển vào `arcanaworld:rift_arena`, khóa phá block trong trận và khóa `Single Active Boss Lock`.
  - `WG-TEST-05`: Giả lập người chơi Disconnect/Reconnect hoặc chết trong `rift_arena` $\to$ xác nhận hồi hương chính xác về `riftArenaReturnAnchor`.
  - `WG-TEST-06`: Kiểm tra `Anti-Double-Loot Ledger` chặn tạo bảng rơi Boss lần thứ hai trong cùng một `ArenaInstanceId`.

### 16. Deliverables
- `ArcanaOreWorldgen` (7 quặng + 2 Placed Features của `ember_ore`), `ArcanaBiomeParameterOverlay` ($\le 12\%$), 9 Biomes JSON, Dimension `arcanaworld:rift_arena`, `ArenaSessionManager`, `SafeReturnAnchorHandler`, 14 Structures/4 Landmarks và bộ kiểm thử `WG-TEST-01..08`.

#### Danh Sách Task & Subtask Chi Tiết (Phase 10)
- **`TASK-P10-01`: Triển khai 7 Loại Quặng, Biến thể Deepslate & Tách 2 Placed Features của `ember_ore` (`IMP-018`)**
  - `Subtask P10-01.1`: Đăng ký các khối quặng Deepslate + `storm_crystal_ore` + `deepslate_umbral_iron_ore`, đặt kháng nổ `1200.0f` cho `terran_ore` và thay bộ texture `16×16` pixel-art.
  - `Subtask P10-01.2`: Cấu hình `ore_ember_deep.json` ($Y = -64..-16$) và `ore_ember_barrens_exposed.json` ($Y = -16..+40$) trong `ArcanaOreWorldgen.java`.
- **`TASK-P10-02`: Triển khai 8 Quần Xã Dị Biến Overworld + `ArcanaBiomeParameterOverlay` ($\le 12.0\%$)**
  - `Subtask P10-02.1`: Tạo 8 file JSON Biome Overworld và `rift_arena_biome.json` với đầy đủ 21 trường thông số theo File `10`.
  - `Subtask P10-02.2`: Lập trình `ArcanaBiomeParameterOverlay.java` (`SplitMix64 Region Hash Gate` + `6D Multi-Noise`) và viết bài test quét 10 Seeds (`WG-TEST-01`).
- **`TASK-P10-03`: Triển khai Dimension `arcanaworld:rift_arena`, `ArenaSessionManager` & 14 Công Trình / Điểm Tụ Linh**
  - `Subtask P10-03.1`: Tạo `dimension/rift_arena.json` và lập trình `ArenaSessionManager.java` + `SafeReturnAnchorHandler.java`.
  - `Subtask P10-03.2`: Cấu hình các cấu trúc Jigsaw, 4 Điểm tụ linh tự nhiên và Cổng Vết Nứt T1–T5 (`RiftStructureGenerator.java`).

---

## PHASE 11: GUI, HUD, RADIAL WHEEL, CLIENT POLISH, MULTIPLAYER QA & RELEASE VALIDATION

### 1. Objective
Hoàn thiện toàn bộ lớp trải nghiệm người dùng phía Client (`ArcanaHubScreen`, `ManaHudRenderer`, `SkillBarRenderer`, `RadialWheelOverlay`, hệ thống phím bấm `[TBD-02-04]`, đồng bộ song ngữ `en_us.json` & `vi_vn.json` dùng đúng thuật ngữ chuẩn `Linh Thú`) và thực thi chiến dịch kiểm thử tích hợp tổng thể ở cả 5 tầng (`DOC_VALIDATED`, `STATIC_VALIDATED`, `BUILD_VALIDATED`, `RUNTIME_VALIDATED`, `MULTIPLAYER_VALIDATED`) nhằm đạt trọn vẹn 10 tiêu chí của **`Release Gate`** (ngân sách Server `<= 3.50 ms/tick` ở `20 TPS` với 20 người chơi và 100 máy Magitech).

### 2. Scope
- Package `com.arcanaworld.client`: `ArcanaWorldClient` (đăng ký đầy đủ Keybindings), `ArcanaClientState`.
- Package `com.arcanaworld.client.gui`: `ArcanaHubScreen` (hiển thị 3 Trục Tiến Trình Độc Lập + 17 Hệ Ma Pháp + 4 Nghề Nghiệp + Danh Tiếng 4 Phe), `ArcanaUiTheme`, `RadialWheelOverlay` (Vòng chọn hệ không dừng game `Non-Pausing Radial Wheel`), `MagitechMachineScreen`, `MagitechAnvilScreen`, `NpcThreeTabScreen`.
- Package `com.arcanaworld.client.hud`: `ManaHudRenderer` (xóa thanh Heat/Flow cũ; hiển thị Mana, trạng thái `Type B Manual Stance` + CD `6–8s`, thanh `Type D Charge`, ICD `Type C` và nháy viền đỏ khi thiếu Mana), `SkillBarRenderer` (4 ô phép Dual-Gate + Ô 5 Kỹ năng Vũ khí).
- Package `com.arcanaworld.gametest`: Bộ kiểm thử tích hợp toàn cục, kiểm thử chuẩn cân bằng Endgame (`Global Build Balance Benchmark`) và kiểm thử tải Multiplayer.

### 3. Source Documents (`docs/integrated_rework/...`)
- `00_MASTER_INDEX.md` (Mục 4 Glossary, Mục 5.2 Global Build Balance Benchmark, Mục 6 8-Phase Gates)
- `02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md` (Mục 3 — Radial Wheel & HUD Feedback)
- `DOCUMENT_VALIDATION_REPORT.md` (5 tầng kiểm chứng & 10 tiêu chí Release Gate)
- `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` (Phần XI, Phần XIII, Phần XV)

### 4. Existing Code to Reuse (`KEEP` / `KEEP WITH MODIFICATION`)
- **`KEEP`:**
  - `src/client/java/com/arcanaworld/client/mixin/MinecraftClientInputMixin.java` (Giữ nguyên Mixin chặn phím `Q` làm rơi vật phẩm trên tay khi Ô Kỹ năng 1 được gán phím `Q`).
  - `src/client/java/com/arcanaworld/client/gui/CultivationScreen.java` & `SkillSelectionScreen.java`.
- **`KEEP WITH MODIFICATION`:**
  - `src/client/java/com/arcanaworld/client/gui/ArcanaUiTheme.java`: Xóa hàm tạm `isMissingWaterIcon()`, mở rộng `drawSkillIcon` hỗ trợ đủ 17 hệ (68 kỹ năng) và 6 huy hiệu Core Realm.
  - `src/client/java/com/arcanaworld/client/hud/SkillBarRenderer.java`: Hiển thị 4 ô kỹ năng của `activeSchool` (mở khóa theo Dual-Gate: Core Realm 1–3 & Elemental Realm 1–4) + Ô thứ 5 cho Kỹ năng Vũ khí Độc quyền (mở khóa ở Core Realm 4); xóa kiểm tra `lowHeat`.
  - `src/client/java/com/arcanaworld/client/input/SkillInputHandler.java`: Giữ cơ chế Hold-to-Preview AoE & Release-to-Cast; xóa kiểm tra `heat`, thêm phát âm thanh `arcanaworld:ui.mana_depleted` và kích hoạt nháy đỏ thanh Mana khi không đủ Mana.

### 5. Code to Refactor (`REFACTOR`)
- `src/client/java/com/arcanaworld/client/ArcanaWorldClient.java`:
  - Đăng ký đầy đủ bộ phím điều khiển chuẩn `v2.2.0` qua `KeyBindingHelper` (tránh trùng phím `R` đang dùng cho `SKILL_SLOT_2`):
    - `SKILL_SLOT_1` (`Q`), `SKILL_SLOT_2` (`R`), `SKILL_SLOT_3` (`F`), `SKILL_SLOT_4` (`Z` — Ultimate), `WEAPON_SKILL_SLOT` (`C` — Kỹ năng Vũ khí Core Realm 4).
    - `key.arcanaworld.radial_wheel` (`Hold X` hoặc `Left Alt` theo cấu hình `[TBD-02-04]` — mở Vòng Chọn Hệ).
    - `key.arcanaworld.toggle_passive_stance` (`Press V` theo `[TBD-02-04]` — chuyển trạng thái `Type B Manual Stance`).
    - `OPEN_ARCANA_HUB` (`K`), `OPEN_CULTIVATION` (`L`).
- `src/client/java/com/arcanaworld/client/gui/ArcanaHubScreen.java` (`924 dòng`):
  - **Tab Cultivation:** Thay thế 8 cảnh giới cũ và nút bấm "Meditate (+15% Qi)" miễn phí bằng giao diện **3 Trục Tiến Trình Độc Lập**:
    1. **Linh Hải Bản Thể (`Core Mana Realm 1..6`):** *Khai Mạch, Ngưng Ấn, Lập Văn, Dựng Vực, Thiên Biến, Pháp Tắc*, hiển thị điều kiện Đan dược xúc tác và Thử thách Lôi Kiếp.
    2. **Cảnh Giới Nguyên Tố (`Elemental Realm 1..4`):** Tiến độ mở khóa 4 kỹ năng của từng hệ đã thức tỉnh (tối đa 5 hệ).
    3. **Thông Thạo Hệ (`School Mastery Lv 1..1000`):** Hiển thị thưởng sát thương (`+0%..+20%`), giảm Mana (`-0%..-20%`) và chọn 1 trong 4 nhánh chuyên môn hóa ở mốc Lv 250 / 500 / 750.
  - **Tab Magic Schools (17 Hệ):** Hiển thị đúng 17 hệ chia theo 4 Cụm Tier, thông tin Nội tại (`Type A/B/C/D`) và 4 Kỹ năng chủ động của từng hệ (xóa tính năng kéo thả trộn lẫn kỹ năng của nhiều hệ vào cùng 1 thanh).
  - **Tab Professions & Factions:** Hiển thị cấp độ 4 Đại Nghề (36 Perks), số dư `Arcana Credit (₳)` và thanh Danh tiếng 4 Đại Thế Lực (`-1000..+3000`).
- `src/client/java/com/arcanaworld/client/hud/ManaHudRenderer.java`:
  - Giữ thanh Mana nghệ thuật (`hud-bars.png`), **xóa hoàn toàn 2 thanh `Heat 0/100` và `Flow 0/100` cũ**.
  - Thay bằng cụm **Active School & Passive HUD Widget**: hiển thị icon hệ đang chọn, tên trạng thái `Type B Manual Stance` hiện tại + đếm ngược Cooldown (`6.0s–8.0s`), thanh tích lũy `Type D Charge` (`Voltage 0..100`, `Temporal Charge 0..3`, `Entropy 0..3`), hoặc trạng thái sẵn sàng/ICD của `Type C Passive`, cùng hiệu ứng nháy viền đỏ khi thiếu Mana.

### 6. Code to Replace (`REPLACE`)
- Không thay thế toàn bộ file, mà nâng cấp trực tiếp các Screen và HUD Renderer hiện có.

### 7. Code to Remove (`REMOVE`)
- Xóa toàn bộ mã vẽ thanh `Heat` và `Flow`, nút bấm `Meditate (+15% Qi)` miễn phí trên GUI, và hàm `ArcanaUiTheme.isMissingWaterIcon()`.

### 8. New Classes/Packages Required
- **`com.arcanaworld.client.hud`:**
  - `RadialWheelOverlay.java`: Vòng chọn nhanh tối đa 5 hệ đã thức tỉnh khi giữ phím `key.arcanaworld.radial_wheel` (không làm dừng game, cho phép vừa di chuyển vừa di chuột chọn hệ và gửi `c2s_select_active_school`, hiển thị Cooldown đổi hệ `0.5s`).
- **`com.arcanaworld.client.gui`:**
  - `MagitechMachineScreen.java` (Giao diện 3 máy sản xuất: thanh tiến độ, nhiệt độ, 2 khe mô-đun nâng cấp, trạng thái nguồn Pylon).
  - `MagitechAnvilScreen.java` (Giao diện thanh trượt nhịp đập búa QTE thời gian thực và 3 khe Phụ gia Magitech).
  - `NpcThreeTabScreen.java` (Giao diện 3-Tab của NPC: Mua/Bán, Dịch vụ Nghề Solo, Hợp đồng).

### 9. New Assets Required
- Cập nhật đầy đủ 100% khóa dịch thuật trong `src/main/resources/assets/arcanaworld/lang/en_us.json` và `vi_vn.json` cho 17 Hệ, 17 Nội tại, 68 Kỹ năng, 216 Vật phẩm, 35 Phụ gia Magitech, 19 Khối chức năng, 12 Thực thể, 4 Nghề, 4 Thế lực và 9 Quần xã (tuân thủ Glossary: dùng từ **`Linh Thú` / `Spirit Beast`**, không dùng từ `Pet`).

### 10. Existing Assets to Preserve
- `textures/gui/hud-bars.png`, `textures/gui/skill-slot-atlas.png`, `textures/gui/cultivation-orb.png`, `textures/gui/realm-badges.png`.

### 11. Asset Migration Tasks
- Đồng bộ 1:1 tất cả khóa ngôn ngữ giữa `en_us.json` và `vi_vn.json` (0 khóa bị thiếu hoặc hiện raw translation key `item.arcanaworld.*`).

### 12. Dependencies
- Phụ thuộc hoàn tất toàn bộ **Phase 0 đến Phase 10**.

### 13. Risks & Mitigations
- **Rủi ro:** Xung đột phím mặc định giữa `SKILL_SLOT_2` (`R`) và phím mở Radial Wheel (`[TBD-02-04]`).
- **Giảm thiểu:** Gán phím khởi điểm tách biệt (`Q, R, F, Z` cho 4 ô phép; `C` cho kỹ năng vũ khí; `X` cho Radial Wheel; `V` cho Manual Stance) và đăng ký toàn bộ qua `KeyBindingHelper` để người chơi tùy chỉnh tự do trong menu Controls.

### 14. Acceptance Criteria
- Toàn bộ giao diện GUI/HUD phản ánh chính xác 100% cơ chế `v2.2.0` (không còn 8 cảnh giới cũ, không còn 28 hệ cũ, không còn thanh Heat/Flow, không còn từ `Pet`).
- Chạy `./scripts/validate_docs.py` đạt `100% STATIC_PASS`.
- Chạy `./gradlew check build` đạt `BUILD_VALIDATED` với 0 lỗi biên dịch và 100% Unit/GameTest vượt qua (`RUNTIME_VALIDATED`).
- Kiểm thử Dedicated Server với $\ge 2$ Client (`MULTIPLAYER_VALIDATED`) và đo tải 20 người chơi + 100 máy Magitech đạt tổng thời gian xử lý Server **`<= 3.50 ms/tick` (`20.0 TPS`)**.
- Mọi tổ hợp Build hoàn chỉnh tại Endgame nằm trong dải **Global Build Balance Benchmark** (Mục 5.2 `00_MASTER_INDEX.md`: Sustained DPS 30s `28–36 Dmg/s` $\le 42$, Burst 10s `380–480 Dmg` $\le 550$, EHP `120–180` / Resistance $\le 75\%$, HPM `30–55 HP/min` $\le 70$, World Boss Solo Clear Time `180–300s` $\ge 90\text{s}$).

### 15. Test Plan
- **Full Release Gate Validation Suite (`MP-TEST-01..05` & `BENCH-TEST-01..08`):**
  - `MP-TEST-01`: Kiểm thử đồng bộ trạng thái 3 trục, đổi hệ Radial Wheel, đổi Stance `Type B` và VFX 3D giữa $\ge 2$ Client trên Dedicated Server.
  - `MP-TEST-02`: Kiểm thử độ trễ mạng (`250ms latency` simulation) và chống giả mạo gói tin trên toàn bộ 7 gói tin `C2S`.
  - `MP-TEST-03`: Kiểm thử phiên đấu Co-op trong `arcanaworld:rift_arena` (tăng máu Boss theo số người, hồi hương an toàn khi 1 người chết/disconnect).
  - `BENCH-TEST-01..08`: Đo tự động 8 chỉ số chuẩn cân bằng toàn cục tại Endgame (Core Realm C6, Mastery Lv 1000, Trang bị T6) và đo `DebugAndProfilingConfig` xác nhận tổng ngân sách tick $\le 3.50\text{ ms/tick}$.

### 16. Deliverables
- Giao diện `ArcanaHubScreen` mới, `RadialWheelOverlay`, `ManaHudRenderer` & `SkillBarRenderer` chuẩn `v2.2.0`, `MagitechMachineScreen`, `MagitechAnvilScreen`, `NpcThreeTabScreen`, bộ ngôn ngữ `en_us.json` / `vi_vn.json` hoàn chỉnh và Báo cáo Nghiệm thu Phát hành (`Release Gate Report`).

#### Danh Sách Task & Subtask Chi Tiết (Phase 11)
- **`TASK-P11-01`: Nâng cấp `ManaHudRenderer`, `SkillBarRenderer`, `RadialWheelOverlay` & Hệ thống Phím bấm (`[TBD-02-04]`)**
  - `Subtask P11-01.1`: Đăng ký bộ phím bấm mới trong `ArcanaWorldClient.java` và lập trình `RadialWheelOverlay.java` (chọn nhanh 5 hệ đã thức tỉnh, `CD 0.5s`).
  - `Subtask P11-01.2`: Cập nhật `ManaHudRenderer.java` (xóa Heat/Flow, thêm widget hiển thị `Type B Stance`, `Type D Charge`, `Type C ICD` và nháy đỏ khi thiếu Mana) và `SkillBarRenderer.java` (4 ô phép Dual-Gate + 1 ô vũ khí).
- **`TASK-P11-02`: Tái thiết kế `ArcanaHubScreen` (3 Trục Tiến Trình, 17 Hệ, 4 Nghề, 4 Phe) & Các Screen Máy/Đe/NPC**
  - `Subtask P11-02.1`: Viết lại tab Cultivation (3 trục Core Realm 1–6, Elemental Realm 1–4, Mastery 1–1000) và tab Skills (17 Hệ Ma Pháp) trong `ArcanaHubScreen.java`.
  - `Subtask P11-02.2`: Lập trình `MagitechMachineScreen.java`, `MagitechAnvilScreen.java` (QTE UI) và `NpcThreeTabScreen.java`.
  - `Subtask P11-02.3`: Đồng bộ 100% khóa ngôn ngữ trong `en_us.json` và `vi_vn.json`.
- **`TASK-P11-03`: Kiểm thử Cân bằng Toàn cục (`Global Build Balance Benchmark`), Profiling `20 TPS` & Nghiệm thu Multiplayer (`Release Gate`)**
  - `Subtask P11-03.1`: Chạy bộ kiểm thử cân bằng 8 chỉ số Endgame (`BENCH-TEST-01..08`) và tinh chỉnh các tham số `STARTING_VALUE` trong JSON/Config.
  - `Subtask P11-03.2`: Chạy kiểm thử tải `/arcanadebug profile` với 100 máy Magitech và nhiều thực thể hoạt động đồng thời, xác nhận từng hệ thống con nằm dưới ngưỡng ngân sách (`<= 3.50 ms/tick` tổng).
  - `Subtask P11-03.3`: Thực thi toàn bộ Regression Suite (`DOC_VALIDATED`, `STATIC_VALIDATED`, `BUILD_VALIDATED`, `RUNTIME_VALIDATED`, `MULTIPLAYER_VALIDATED`) và xuất báo cáo bàn giao 8 mục theo Hợp đồng AI.
