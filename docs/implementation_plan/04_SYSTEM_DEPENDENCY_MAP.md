# ARCANA WORLD — BẢN ĐỒ PHỤ THUỘC HỆ THỐNG & THỨ TỰ TRIỂN KHAI KỸ THUẬT (04_SYSTEM_DEPENDENCY_MAP)
**Phiên bản kế hoạch:** 1.0.0 — Full System & Package Dependency Analysis  
**Nguồn đối chiếu chính thức (SSOT):** `docs/integrated_rework/SYSTEM_ARCHITECTURE.md` & `00_MASTER_INDEX.md` (`v2.2.0`)

---

## 1. SƠ ĐỒ PHỤ THUỘC TỔNG THỂ GIỮA 14 PACKAGES & 8 TẦNG HỆ THỐNG (SYSTEM DEPENDENCY GRAPH)

Sơ đồ dưới đây thể hiện chiều phụ thuộc thực tế từ tầng dữ liệu/đăng ký cốt lõi (ở trên) xuống các hệ thống gameplay chuyên sâu và tầng hiển thị Client (ở dưới). **Mọi mũi tên `A ──► B` có nghĩa là hệ thống `B` phụ thuộc trực tiếp vào `A`, nên `A` bắt buộc phải được triển khai và kiểm thử trước `B`:**

```mermaid
flowchart TD
    subgraph T0["TẦNG 0: REGISTRY, DATA PIPELINE & PERSISTENCE FOUNDATION"]
        R1["registry/*<br>(216 Items, 19 Blocks, 7 Ores, 11 StatusEffects, 6 ComponentTypes)"]
        D1["data/* & config/*<br>(JSON Loaders, Schemas, LEGACY_ID_ALIASES, ServerConfig)"]
        C1["component/ArcanaPlayerComponent<br>(schema_version: 220, 3 Axes, Schools, Cooldowns, Credit ₳)"]
        N1["network/*<br>(10 C2S/S2C CustomPayloads & PacketRateLimiter)"]
    end

    subgraph T1["TẦNG 1: PROGRESSION, MANA ECONOMY & COMBAT CORE"]
        P1["mana/Progression & Anti-AFK Engine<br>(Core Realm 1-6, Elemental Realm 1-4, Mastery 1-1000)"]
        M1["mana/ManaEconomyManager & CombatStateTracker<br>(Cap -40%, OOC +150%, 8.0s Combat, 30.0s Capsule Saturation)"]
        CB1["combat/RoleBasedDamageCalculator & GlobalCombatCapValidator<br>(1.0x Tier Mult, 4-Step Atomic Lifesaving, Diminishing CC)"]
    end

    subgraph T2["TẦNG 2: MAGIC, WEAPONS, ENCHANTING & MAGITECH MACHINES"]
        MG1["magic/ArcanaPassiveHandler & SkillExecutionEngine<br>(17 Schools, 17 Passives Type A/B/C/D, 68 Active Skills, TempBlocks)"]
        WP1["combat/WeaponArchetypeHandler & ToolActionManager<br>(28 Weapons / 10 Archetypes, 17 Tools w/ Claim & Block Cap, 10 Armors)"]
        EN1["enchant/MagitechInfusionManager<br>(Vanilla Hybrid + 38 Infusions in 7 Groups, Eternal Temper 60%/75%)"]
        MC1["machine/AbstractMagitechMachineBlockEntity<br>(19 Blocks, 8-State FSM, 5 Modules, Pylon 24m/16m, Local Sprinkler)"]
    end

    subgraph T3["TẦNG 3: ENTITIES, SPIRIT BEASTS, PROFESSIONS & WORLDGEN"]
        ET1["entity/* & spiritbeast/*<br>(6 Elites, 1 Mini-Boss, 2 3-Phase Bosses, 3 Spirit Beasts 1.35x Budget)"]
        PR1["profession/* & Faction Quest Engine<br>(4 Professions / 36 Perks, 3-Tab Atomic NPC, Standing -1000..+3000)"]
        WG1["worldgen/* & ArenaSessionManager<br>(8 Biomes <=12%, 14 Structures, Rifts T1-T5, Dim rift_arena != Biome)"]
    end

    subgraph T4["TẦNG 4: CLIENT PRESENTATION, 3D VFX & UI/HUD"]
        VFX1["client/vfx/ProceduralVfxPrimitives & School Renderers<br>(Multi-layer 3D VFX, FlameSerpentBbModel, Boss Decal, <45 FPS Throttle)"]
        UI1["client/gui/* & client/hud/*<br>(3-Axis Hub Screen, Radial Wheel, Passive Stance/Charge HUD, 3-Tab NPC UI)"]
    end

    R1 --> D1
    R1 --> C1
    D1 --> C1
    C1 --> N1
    C1 --> P1
    C1 --> M1
    P1 --> M1
    M1 --> CB1
    P1 --> MG1
    M1 --> MG1
    CB1 --> MG1
    R1 --> WP1
    CB1 --> WP1
    M1 --> WP1
    WP1 --> EN1
    R1 --> MC1
    M1 --> MC1
    EN1 --> MC1
    CB1 --> ET1
    MG1 --> ET1
    MC1 --> ET1
    WP1 --> PR1
    MC1 --> PR1
    ET1 --> PR1
    R1 --> WG1
    ET1 --> WG1
    MG1 --> VFX1
    ET1 --> VFX1
    N1 --> VFX1
    N1 --> UI1
    P1 --> UI1
    MG1 --> UI1
    PR1 --> UI1
```

---

## 2. MA TRẬN PHỤ THUỘC CHI TIẾT TỪNG HỆ THỐNG (DETAILED SYSTEM DEPENDENCY TABLE)

| Hệ Thống (System) | Phụ Thuộc Trực Tiếp Vào (Upstream Dependencies) | Các Hệ Thống Phụ Thuộc Vào Nó (Downstream Dependents) | Đánh Giá Khả Năng Song Song Hóa (Parallelizability) |
| :--- | :--- | :--- | :--- |
| **1. `registry/*` & `ComponentType<T>`** | Fabric API `Registries.*`, Minecraft 1.21.1 `DataComponentTypes` | Toàn bộ 13 packages còn lại | **Bắt buộc làm đầu tiên (Blocker số 1):** Mọi hệ thống khác đều cần `Identifier` của 216 Items, 19 Blocks, 7 Ores, 11 StatusEffects và 6 `ComponentType<T>`. |
| **2. `data/*` & `config/*` (JSON Loaders & Migration Aliases)** | `registry/*`, Gson / Mojang `Codec` | `magic/*`, `combat/*`, `enchant/*`, `machine/*`, `worldgen/*` | **Làm ngay sau `registry/*`:** Cung cấp dữ liệu cấu hình cho 68 kỹ năng, 38 phụ gia, công thức máy móc và bảng `LEGACY_ID_ALIASES`. |
| **3. `component/ArcanaPlayerComponent` (`schema_version: 220`)** | `registry/*`, `data/*`, `PersistentState` / Attachment API | `mana/*`, `magic/*`, `combat/*`, `spiritbeast/*`, `profession/*`, `worldgen/ArenaSessionManager`, `network/*` | **Blocker trung tâm phía Server:** Chứa toàn bộ trạng thái 3 trục tiến trình, hệ đã thức tỉnh, Cooldown theo `world.getTime()`, cửa sổ bão hòa Mana `30.0s`, UUID Linh Thú và `ReturnAnchor`. |
| **4. `network/*` (10 Payloads & `PacketRateLimiter`)** | `ArcanaPlayerComponent`, Fabric `PayloadTypeRegistry` | `magic/*`, `combat/*`, `machine/MagitechAnvil`, `spiritbeast/*`, `profession/NpcThreeTab`, `client/*` | Có thể định nghĩa khung 10 `CustomPayload` ngay ở Phase nền tảng, sau đó gắn handler từng phần. |
| **5. `mana/ManaEconomyManager` & `CombatStateTracker`** | `ArcanaPlayerComponent`, `registry/*` | `magic/SkillExecutionEngine`, `combat/WeaponArchetypeHandler`, `machine/PylonNetworkManager`, `client/hud/ManaHudRenderer` | **Phải hoàn thành trước Kỹ năng, Vũ khí dùng Mana và Máy móc căn cứ** vì mọi hành động tiêu thụ/hồi Mana đều phải đi qua `ManaEconomyManager` (`Cap -40%`, `OOC +150%`, `8.0s` Combat). |
| **6. `combat/RoleBasedDamageCalculator` & `GlobalCombatCapValidator`** | `ArcanaPlayerComponent`, `registry/ArcanaStatusEffects`, `LivingEntityDamageMixin` | `magic/*`, `combat/WeaponArchetypeHandler`, `enchant/*`, `entity/*`, `spiritbeast/*` | **Phải hoàn thành trước Kỹ năng, Vũ khí, Enchant và Boss** để đảm bảo xóa bỏ hoàn toàn `Tier Multiplier` (`IMP-006`), áp dụng 6 trần toàn cục và 4 bước cứu mạng nguyên tử. |
| **7. `magic/ArcanaPassiveHandler` (17 Nội tại Type A/B/C/D)** | `ArcanaPlayerComponent`, `CombatStateTracker`, `RoleBasedDamageCalculator`, `network/c2s_toggle_passive_stance` | `magic/SkillExecutionEngine`, `client/hud/ManaHudRenderer` | Có thể triển khai **song song** với hệ thống Vũ khí sau khi Tầng 1 (`Mana` + `Combat Core`) hoàn tất. |
| **8. `magic/SkillExecutionEngine` (68 Kỹ năng & `TemporaryBlockEntity`)** | `SkillGeometry`, `SkillTargetingSupport`, `ManaEconomyManager`, `RoleBasedDamageCalculator`, `ArcanaPassiveHandler` | `client/vfx/*`, `entity/boss/*` | Cần hoàn thành khung thực thi Server trước khi gắn hiệu ứng VFX 3D chi tiết cho từng hệ. |
| **9. `combat/WeaponArchetypeHandler` & `ToolActionManager`** | `registry/ArcanaItems`, `RoleBasedDamageCalculator`, `ManaEconomyManager`, `ComponentType (weapon_combo_state)` | `enchant/MagitechInfusionManager`, `profession/ArcaneBlacksmith` | **Độc lập cao với hệ thống 68 Kỹ năng ma pháp:** Có thể triển khai song song ngay khi Tầng 1 hoàn tất. |
| **10. `enchant/MagitechInfusionManager` (38 Phụ gia)** | `WeaponArchetypeHandler`, `GlobalCombatCapValidator`, `ComponentType (arcana_infusions)` | `machine/MagitechAnvilQTEHandler`, `machine/AlchemicalCentrifuge` | Phụ thuộc vào Vũ khí/Giáp/Công cụ và bộ kiểm tra trần toàn cục. |
| **11. `machine/AbstractMagitechMachineBlockEntity` (19 Khối & 5 Modules)** | `registry/ArcanaBlocks`, `ManaEconomyManager`, `ComponentType (forging_heat, machine_modules)` | `profession/*`, `worldgen/Structures` (đặt máy trong công trình) | Có thể xây dựng khung máy trạng thái 8 bước song song với Vũ khí, sau đó tích hợp QTE Đe Thủy Lực với hệ thống Enchant. |
| **12. `entity/*` & `spiritbeast/*` (12 Thực thể & Song Thú `1.35x`)** | `RoleBasedDamageCalculator`, `DiminishingCCTracker`, `ArcanaPlayerComponent`, `FlameSerpentBbModel` | `profession/RiftStalker`, `worldgen/ArenaSessionManager`, `worldgen/Biomes` | Phụ thuộc vào hệ thống Sát thương/Kháng tính/Diminishing CC; phải có Thực thể trước khi cấu hình bảng spawn của Biome và Đấu trường Boss. |
| **13. `profession/*`, `NpcThreeTab` & Faction Quest** | `ArcanaPlayerComponent`, `machine/*`, `enchant/*`, `spiritbeast/*` | `worldgen/UrbanStructures` (`hunter_hq`, `awakening_institute`, `sealed_metro_station`) | Phụ thuộc vào Máy móc, Enchant và Linh Thú vì 36 Perks nghề tác động trực tiếp lên các hệ thống đó. |
| **14. `worldgen/*` (`<=12%` Biomes, 14 Structures, `rift_arena`)** | `registry/*`, `machine/*` (khối đặt trong cấu trúc), `entity/*` (quái/Boss/NPC đặt trong cấu trúc) | Kiểm thử tích hợp cuối game (Phase 8) | Quặng cơ bản làm sớm được, nhưng **10 Công trình/Dungeon và Đấu trường Boss (`arcanaworld:rift_arena`) phải làm sau khi có Khối chức năng, Quái tinh anh, NPC và World Boss**. |

---

## 3. PHÂN TÍCH PHỤ THUỘC VÀO CODE CŨ & CÁCH THÁO GỠ AN TOÀN (`DECOUPLING LEGACY DEPENDENCIES`)

Hiện tại trong `src/`, có **4 điểm nút phụ thuộc vào code cũ** dễ gây lỗi biên dịch dây chuyền nếu xóa đột ngột mà không theo thứ tự:

1. **Điểm nút 1 — `FireBalance.java` (Cần `REMOVE`):**
   - *Các file đang gọi `FireBalance`:* `SkillRegistry.java`, `FireSkillEngine.java`, `FireBlockInteractionPolicy.java`, `ArcanaServerState.java`, `FireClientVfxRenderer.java`, `FireSkillSystemTest.java`, `SkillGeometryTest.java`.
   - *Cách tháo gỡ an toàn:* Trước khi xóa `FireBalance.java`, chuyển các hằng số giới hạn hợp lệ (như `MAX_ACTIVE_ZONES_PER_PLAYER = 2`) sang `ArcanaServerConfig`, thay thế hàm nhân sát thương bằng `RoleBasedDamageCalculator` (`Tier Multiplier = 1.0x`), và xóa bài test `tierMultipliersAreMonotoneAndAppliedOnlyOnce` trong `SkillGeometryTest.java`.
2. **Điểm nút 2 — `ArcanaServerState.java` (God Class 1.849 dòng cần `REFACTOR`):**
   - *Các file đang gọi `ArcanaServerState`:* `ArcanaWorld.java`, `FireCombatHooks.java`, `FireSkillEngine.java`, `FireSkillSupport.java`, `WaterSkillEngine.java`.
   - *Cách tháo gỡ an toàn:* Không xóa `ArcanaServerState` ngay lập tức. Bước 1: Tạo `ArcanaPlayerComponent`, `ManaEconomyManager`, `CombatStateTracker`, `ArcanaPassiveHandler`, `TemporaryBlockManager`. Bước 2: Chuyển từng nhóm phương thức trong `ArcanaServerState` sang ủy quyền (delegate) cho các Manager mới. Bước 3: Sau khi toàn bộ caller đã trỏ sang Manager mới, thu gọn hoặc thay thế hoàn toàn `ArcanaServerState`.
3. **Điểm nút 3 — `SkillRegistry.java` (49 kỹ năng cũ cần `REPLACE` sang 68 kỹ năng chuẩn):**
   - *Các file đang gọi hằng số tĩnh `SkillRegistry.FIRE_BOLT`, `SkillRegistry.FLAME_SERPENT`...:* `FireSkillEngine.java`, `WaterSkillEngine.java`, `FireVfx.java`, `WaterVfx.java`, `FireClientVfxRenderer.java`, `WaterClientVfxRenderer.java`, `SkillLoadout.java`, `FireSkillSystemTest.java`.
   - *Cách tháo gỡ an toàn:* Khi thay `SkillRegistry` sang 68 kỹ năng chuẩn (4 kỹ năng/hệ × 17 hệ), giữ một bảng ánh xạ `LEGACY_SKILL_ID_MAP` (ví dụ: `fire_bolt` $\to$ `fire_spark_slash`, `flame_serpent` $\to$ `fire_serpent_surge`, `falling_ember` $\to$ `fire_meteor_cataclysm`) để dữ liệu save cũ và các hàm VFX đang chuyển giao không bị lỗi `NullPointerException`.
4. **Điểm nút 4 — Hai ID Khối Máy Móc Lệch Chuẩn (`arcana_induction_smelter` & `hydraulic_crystal_densifier`):**
   - *Các file đang tham chiếu:* `ArcanaMachineRegistry.java`, `blockstates/*.json`, `models/block/*.json`, `models/item/*.json`, `en_us.json`, `vi_vn.json`.
   - *Cách tháo gỡ an toàn:* Đăng ký ID chuẩn của SSOT File `05`/`06` là `arcanaworld:induction_smelter` và `arcanaworld:hydraulic_densifier`, đổi tên file JSON blockstate/model tương ứng, đồng thời đăng ký alias chuyển đổi trong `LEGACY_ID_ALIASES` để các khối đã đặt trong world thử nghiệm cũ tự động chuyển sang ID mới.

---

## 4. PHÂN TÍCH ẢNH HƯỞNG DÂY CHUYỀN KHI THAY ĐỔI (`CASCADING IMPACT ANALYSIS`)

| Khi Thay Đổi Thành Phần Nào | Các Hệ Thống Bị Ảnh Hưởng Dây Chuyền Cần Cập Nhật Đồng Bộ |
| :--- | :--- |
| **1. Thay đổi Cấu trúc Dữ liệu Người chơi (`ArcanaPlayerComponent`)** | Ảnh hưởng tới: (1) `ArcanaPersistentData` (NBT Save/Load & Migration), (2) Gói tin đồng bộ `s2c_sync_player_arcana`, (3) `ArcanaClientState`, (4) `ManaHudRenderer`, `SkillBarRenderer` & `ArcanaHubScreen`. $\rightarrow$ **Bắt buộc chốt khóa ở Phase 1–2 trước khi làm UI và Gameplay.** |
| **2. Thay đổi Danh mục 216 Vật phẩm (`ArcanaItemRegistry`)** | Ảnh hưởng tới: (1) File ngôn ngữ `en_us.json` / `vi_vn.json`, (2) `models/item/*.json` & `textures/item/*.png`, (3) Công thức máy móc & bàn chế tạo, (4) Bảng rơi đồ của Quái/Boss/Cấu trúc, (5) Bảng giá giao dịch của NPC 3-Tab. |
| **3. Thay đổi Danh mục 17 Hệ & 68 Kỹ năng (`SkillRegistry`)** | Ảnh hưởng tới: (1) `MagicSchoolRegistry`, (2) `SkillLoadout` & Vòng Chọn Hệ (`Radial Wheel`), (3) `SkillExecutionEngine` trên Server, (4) `ClientVfxManager` & 68 icon kỹ năng (`textures/gui/skills/`), (5) `ArcanaHubScreen`. |
| **4. Thay đổi Model 3D Vũ khí / Máy móc (`models/item/blockbench/`, `models/block/`)** | Ảnh hưởng tới: (1) Tọa độ gốc `[8,8,8]` của các khối hình học, (2) Toàn bộ 7 góc nhìn `display` (`firstperson`, `thirdperson`, `gui`, `ground`, `fixed`), (3) `VoxelShape` va chạm của khối máy trên Server. |

---

## 5. KẾT LUẬN VỀ THỨ TỰ TRIỂN KHAI HỢP LÝ NHẤT

Từ phân tích phụ thuộc trên, lộ trình triển khai **bắt buộc phải đi theo 6 tầng tuần tự** (trong mỗi tầng có các nhánh chạy song song được):
1. **Tầng Chuẩn bị (Phase 0):** Dọn dẹp tài liệu cũ/file `.bak`, di chuyển tài nguyên thừa sang `assets_archive/legacy_assets/`, sửa lỗi đường dẫn Data Pack 1.21.1 (`loot_table`, `tags/block`) và chuẩn hóa tọa độ/transform của các asset hiện có.
2. **Tầng Nền tảng Dữ liệu & Mạng (Phase 1):** Xây dựng cấu trúc 14 packages, đăng ký đủ khung Registry (216 Items, 19 Blocks, 7 Ores, 11 StatusEffects, 6 `ComponentType<T>`), `ArcanaPlayerComponent` (`schema_version: 220`) và 10 gói tin mạng `CustomPayload`.
3. **Tầng Lõi Tiến trình, Kinh tế Mana & Toán học Chiến đấu (Phase 2):** Triển khai 3 Trục Tiến Trình, `ManaEconomyManager` (`Cap -40%`, `OOC +150%`, Bão hòa `30.0s`), `CombatStateTracker` (`8.0s`), `RoleBasedDamageCalculator` (xóa bỏ `FireBalance`), `GlobalCombatCapValidator` và 4 bước cứu mạng nguyên tử `LifesavingPriorityResolver`.
4. **Tầng Ma Pháp, Vũ Khí, Enchant & Máy Móc (Phase 3 – Phase 6, có thể song song hóa 2 nhánh):**
   - *Nhánh A (Ma Pháp & VFX):* 17 Hệ Ma Pháp + 17 Nội tại (`Type A, B, C, D`) + 68 Kỹ năng chủ động + `TemporaryBlockEntity` + Thư viện `ProceduralVfxPrimitives` đa lớp.
   - *Nhánh B (Trang bị & Công nghiệp):* 28 Vũ khí (10 Archetypes) + 17 Công cụ sinh tồn (giới hạn block/Claim) + 10 Bộ giáp + 38 Phụ gia Magitech (`eternal_temper`) + 19 Khối máy móc (FSM 8 bước, 5 Mô-đun, Pylon `24m/16m`, Sprinkler cục bộ).
5. **Tầng Sinh thái Thực thể, Linh Thú, Nghề nghiệp & Thế giới (Phase 7 – Phase 9):** 12 Thực thể (6 Quái tinh anh, 1 Mini-Boss, 2 World Boss 3-Phase, 3 Linh Thú `1.35x` Song Thú) $\to$ 4 Nghề nghiệp (36 Perks) + Giao diện NPC 3-Tab + 4 Phe phái $\to$ 8 Quần xã Dị biến (`<=12%`) + 14 Cấu trúc/Dungeon + Cổng Vết Nứt T1–T5 + Đấu trường `arcanaworld:rift_arena`.
6. **Tầng Giao diện Hoàn chỉnh & Kiểm định Phát hành (Phase 10 – Phase 11):** Hoàn thiện `ArcanaHubScreen` 3 trục, `Radial Wheel`, HUD Nội tại, sửa toàn bộ Hand Transform vũ khí 2D/3D, kiểm thử Multiplayer và nghiệm thu 10 Cổng Phát hành (`Release Gates`).
