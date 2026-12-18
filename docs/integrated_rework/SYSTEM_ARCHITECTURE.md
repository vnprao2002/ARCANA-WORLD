# ARCANA WORLD — KIẾN TRÚC TỔNG THỂ HỆ THỐNG & KỸ THUẬT FABRIC 1.21.1 (SYSTEM_ARCHITECTURE)

> **OAD-R2-02 / Remake precedence — 2026-12-15:** Last Stand chỉ là shield sau nonfatal threshold crossing. Fatal chain: **Light → Phoenix → Vanilla Totem → Death**. Mô tả cũ có Last Stand trong chuỗi chí tử đã bị thay thế. Với remake, dùng TC-05 schema221/world mới và TC-04 protocol1; schema220/alias migration cũ chỉ là reference. Authority hiện hành: `docs/DEVELOPMENT_ROADMAP.md` và SSOT chuyên ngành; không khôi phục hợp đồng Remake đã xóa. Không coi báo cáo DOC/STATIC lịch sử là runtime acceptance.

## R1A — Owner Approved, 2026-12-15

R1B technical design: `docs/remake/TECHNICAL_CONTRACT.md` (đường dẫn từ repository root), TC-01..10. Báo cáo nghiệm thu và gate: `docs/remake/R1B_ACCEPTANCE_REPORT.md`. Contract mới áp dụng cho remake, chưa thay runtime implementation; khi có TBD phụ phải tuân scope gate, không suy từ các mô tả legacy. Giữ server authority và OAD-R1A-01..08 là nguồn quyết định gameplay.

Owner đã duyệt `OAD-R1A-01`..`08` trong `DESIGN_DECISION_LOG.md`; các quyết định này supersede những đoạn cũ trái nội dung tương ứng, kể cả đoạn đang mang nhãn LOCKED. Tham chiếu catalog bằng registry ID; số thứ tự chỉ phục vụ tra cứu. Đây là phê duyệt thiết kế/phạm vi, chưa phải runtime validation.

Phoenix30%/1bùa/ICDriêng900s; collar5blocks/15HPphút/nonstack; insurance500₳ (STARTING_VALUE), atomic once; dual-beastLv100/khác vai trò/1.35x; arenaALIVE/DOWNED/DEAD/OBSERVER với1revive3.5s/35%mana/40%HP; lifesaving3nguồn/200ticks grace/ICDriêng; LastStand shield riêng theo OAD-R2-02; taming2.5s/1.5s; phát triển world mới, giữ saves/aliases. Các policy phụ chưa duyệt vẫn TBD và không được mã hóa thành mặc định ẩn. Chi tiết và phạm vi chặn xem `docs/remake/TECHNICAL_CONTRACT.md` từ repository root.

> **R1A — 2026-12-15:** Baseline đang đối soát; nhãn LOCKED/DOC_PASS/STATIC_PASS lịch sử chưa chứng minh đã hết mâu thuẫn. Sổ đối soát hiện hành nằm tại đường dẫn từ repository root: `docs/remake/R1A_RECONCILIATION.md`. Các mục WAIT_OWNER chưa được phép trở thành hằng số hoặc hành vi triển khai.
**Phiên bản tài liệu:** 2.2.0 — Implementation-Ready Technical Architecture (`IMP-001`..`IMP-020` + Full Audit `A-01`..`A-10` Resolved)  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric Loader `>=0.16.0` · Fabric API `>=0.102.0+1.21.1` · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Trạng thái Thiết kế (Design Status):** `LOCKED`  
**Trạng thái Thông số (Parameter Status):** `FINAL` (Kiến trúc, Trần toàn cục & Hợp đồng Mạng/Lưu trữ) · `STARTING_VALUE` (Ngưỡng hiệu năng khởi điểm)  
**Trạng thái Triển khai (Implementation Status):** `SPEC_READY` (`DOC_VALIDATED` & `STATIC_VALIDATED`)

---

## 1. SƠ ĐỒ 8 TẦNG KIẾN TRÚC GAMEPLAY (8-LAYER GAMEPLAY ARCHITECTURE)

Arcana World vận hành như một hệ sinh thái khép kín đặt trên nền tảng **Minecraft Vanilla Survival**, tuân thủ nghiêm ngặt nguyên tắc **Shared Power Budget (Ngân sách sức mạnh dùng chung)** và **Server-Authoritative Toàn Phần (`IMP-020`)**:

```text
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                            LỚP 1: MINECRAFT SURVIVAL LAYER                             │
│  Mining · Farming · Fishing · Animal Husbandry · Building · Food · Vanilla Enchanting  │
└───────────────────┬────────────────────────────────────────────────┬───────────────────┘
                    │ Mở rộng khám phá                               │ Cung cấp tài nguyên thô
                    ▼                                                ▼
┌───────────────────────────────────────────┐    ┌───────────────────────────────────────┐
│           LỚP 2: WORLD LAYER              │    │         LỚP 6: MAGITECH LAYER         │
│ • Vanilla & 8 Custom Biomes (<= 12% Area) │───>│ • 5 Basic Elemental Ores + 2 Mid Ores │
│ • 4 Natural Cultivation Landmarks         │    │ • 19 Functional Blocks & Machines     │
│ • 10 Custom Structures & Dungeons         │    │ • Smelter · Densifier · Centrifuge    │
│ • 4 Modified Vanilla Structures           │    │ • 5 Machine Upgrade Modules           │
│ • Dim `rift_arena` != `rift_arena_biome`  │    │ • Local-Tick Sprinkler (16 crops/5s)  │
└───────────────────┬───────────────────────┘    └───────────────────┬───────────────────┘
                    │ Sinh quái & Thử thách                          │ Tinh luyện 216 Items & Đan dược
                    ▼                                                ▼
┌───────────────────────────────────────────┐    ┌───────────────────────────────────────┐
│    LỚP 7: COMBAT & PROGRESSION LAYER      │    │        LỚP 4: EQUIPMENT LAYER         │
│ • Wilderness & 6 Elite/Structure Mobs     │<──>│ • 28 Weapons across 10 Archetypes     │
│ • 1 Mini-Boss & 2 3-Phase World Bosses    │    │ • 17 Survival & Utility Tools         │
│ • 3 Spirit Beasts (Separated Budget:      │    │ • 10 Specialized Armor Suits & Curios │
│   Evolution vs Profession vs Equipment)   │    │ • Hybrid Enchanting: Vanilla Table +  │
│ • Dual Spirit Beast Mode Budget (1.35x)   │    │   38 Magitech Infusions (7 Groups)    │
└───────────────────┬───────────────────────┘    └───────────────────┬───────────────────┘
                    │ Chiến lợi phẩm, Linh Hạch                      │ Yêu cầu chuyên môn & Dịch vụ
                    ▼                                                ▼
┌───────────────────────────────────────────┐    ┌───────────────────────────────────────┐
│           LỚP 3: MAGIC LAYER              │    │       LỚP 8: PROFESSION LAYER         │
│ • 17 Magic Schools (68 Active Skills)     │    │ • 4 Non-Restrictive Professions       │
│ • 17 Passives across 4 Architectures      │    │   (36 Perks: Utility/Production/Care; │
│   (A: Always, B: Stance, C: Cond, D: Acc) │    │    Zero raw combat stat inflation)    │
│ • Role-Based Damage (No Default Tier Mult)│    │ • Solo 3-Tab NPC vs. Co-op Economy    │
└───────────────────┬───────────────────────┘    └───────────────────┬───────────────────┘
                    └───────────────────────┬────────────────────────┘
                                            ▼
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                        LỚP 5: ECONOMY & FACTION CONFLICT LAYER                         │
│  Arcana Credit (₳) · Digital ID & Physical Tokens · ATM Terminal · 3-Tab NPC UI        │
│  Hunter Association · The Veil · Radical Syndicates · Neutral Black Market Brokers     │
└────────────────────────────────────────────────────────────────────────────────────────┘
```

---

## 2. MA TRẬN NGUỒN DỮ LIỆU CHÍNH THỨC (SINGLE SOURCE OF TRUTH — SSOT)

Mọi thông số chính thức chỉ được định nghĩa tại **một file SSOT duy nhất** và đã được đồng bộ 100% ở phiên bản `v2.2.0`:

| Nhóm Hệ Thống / Dữ Liệu | File Nguồn Chính Thức (SSOT) | Các Quy Tắc & Con Số Chuẩn Đã Khóa (`IMP-001`..`IMP-020` & `A-01`..`A-10`) |
| :--- | :--- | :--- |
| **Tổng mục lục, Thuật ngữ, Quy ước ID & 8 Phase** | [00_MASTER_INDEX.md](./00_MASTER_INDEX.md) | Phân tách trạng thái `Design / Parameter / Validation`, Glossary chuẩn (`Linh Thú`), Chuẩn cân bằng toàn cục. |
| **Quy tắc cải tiến & Tiêu chí nghiệm thu tổng thể** | [11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md](./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md) | Baseline ưu tiên số 1 (`IMP-001` đến `IMP-020`), Decision Gates cho `TBD-02-01`..`04`, 22 điều cấm vi phạm. |
| **Lore, Timeline, 4 Thế lực, Standing & Quest** | [01_GAME_LORE_AND_WORLD_SETTING.md](./01_GAME_LORE_AND_WORLD_SETTING.md) | Timeline 5 thời kỳ, Mạch Nguyên 3 lớp, Ma trận 4 phe, Standing `-1000..+3000`, Quest Framework. |
| **Core Realm, Mana Economy, Awakening & Anti-AFK** | [02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md) | `IMP-013` (Mana Cost Cap `40%`, Bão hòa viên nén Mana cửa sổ `30.0s`), `IMP-014` (OOC Regen Cap `+150%`), Ưu tiên cứu mạng 3 nguồn. |
| **17 Hệ Ma Pháp, 4 Kiến trúc Nội tại & 68 Kỹ năng** | [03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md) | `IMP-001..006`: 17 Nội tại (`Type A: 4, Type B: 4, Type C: 6, Type D: 3`), Cooldown Stance `6.0s–8.0s`, bỏ giảm ICD nội tại, bỏ hệ số nhân Tier mặc định. |
| **28 Vũ khí (10 Archetypes), 17 Công cụ, 38 Enchants** | [04_WEAPONS_TOOLS_FORGING_ENCHANTING.md](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md) | `IMP-007..012`: **28 vũ khí** (19 vũ khí gốc + 9 vũ khí Archetype mới), **17 công cụ sinh tồn**, **10 bộ giáp**, Hybrid Enchanting (**38 Phụ gia Magitech** thuộc 7 nhóm), thay `Unbreakable` bằng `eternal_temper` (`60%`, trần `75%`). |
| **7 Loại Quặng, 216 Vật phẩm & Dependency Matrix** | [05_MATERIALS_AND_ITEM_CATALOG.md](./05_MATERIALS_AND_ITEM_CATALOG.md) | `IMP-018`, `IMP-019`: Tách `arcanaworld:ore_ember_deep` ($Y = -64..-16$) và `arcanaworld:ore_ember_barrens_exposed` ($Y = -16..+40$); đủ **216 Vật phẩm (`001`–`216`)** & Ma trận phụ thuộc 14 cột. |
| **19 Khối Chức năng, 5 Module Nâng cấp & Sprinkler** | [06_BLOCKS_AND_MAGITECH_MACHINES.md](./06_BLOCKS_AND_MAGITECH_MACHINES.md) | `IMP-014`, `IMP-015`: Máy trạng thái 8 bước, tách bán kính `mana_pylon_node` (`24.0m` máy / `16.0m` OOC người chơi), `magitech_sprinkler` cục bộ (`16 cây/100 ticks`), **5 Mô-đun nâng cấp máy**. |
| **Structures, Dungeons, Rifts & Boss Arena Safety** | [07_STRUCTURES_AND_WORLDGEN.md](./07_STRUCTURES_AND_WORLDGEN.md) | `IMP-018`: 4 Cấu trúc Vanilla cải tạo, 10 Công trình Custom, 4 Điểm tụ linh, Rift T1–T5; tách biệt Dimension ID `arcanaworld:rift_arena` và Biome ID `arcanaworld:rift_arena_biome`. |
| **Mobs, Bosses & Hệ thống Linh Thú (Spirit Beasts)** | [08_ENTITIES_MOBS_AND_BEAST_TAMING.md](./08_ENTITIES_MOBS_AND_BEAST_TAMING.md) | `IMP-016`, `IMP-017`: 6 Quái tinh anh, 1 Mini-Boss, 2 World Boss 3-Phase, 3 Linh Thú; tách 3 trụ cột Tiến hóa / Nghề / Trang bị; **Chế Độ Song Thú dùng chung ngân sách `1.35x` (`67.5%` mỗi thú khác vai trò)**; `healing_totem_collar` trần `15 HP/phút`. |
| **4 Nghề nghiệp, NPC 3-Tab & Kinh tế Người chơi** | [09_PROFESSIONS_AND_SKILL_TREES.md](./09_PROFESSIONS_AND_SKILL_TREES.md) | `IMP-017`: 4 Đại nghề (`36 Perks` Lv 1–100), không cộng chỉ số chiến đấu thô, không khóa nội dung Solo, Giao diện NPC 3-Tab nguyên tử. |
| **8 Biome Dị biến, Tích hợp Vanilla & Thuật toán `<=12%`**| [10_BIOMES_CATALOG.md](./10_BIOMES_CATALOG.md) | `IMP-018`: Thuật toán `Region Hash Gate` + `6D Multi-Noise` khóa diện tích dị biến bề mặt ở `10.8%` ($\le 12.0\%$); 8 Biome dị biến Overworld + 1 Biome Đấu trường (`arcanaworld:rift_arena_biome`). |

---

## 3. CẤU TRÚC PACKAGE & PHÂN ĐỊNH TRÁCH NHIỆM CLASS (PACKAGE & CLASS RESPONSIBILITY)

### 3.1. Cấu Trúc Package Chuẩn Cho Java 21 / Fabric 1.21.1
Mã nguồn trong `src/main/java/com/arcanaworld/` được tổ chức thành 14 package tách biệt rõ ranh giới:

```text
com.arcanaworld
├── ArcanaWorldMod.java               // Common ModInitializer (Server & Common Bootstrap)
├── ArcanaWorldClient.java            // ClientModInitializer (Chỉ nạp ở Client: HUD, VFX, Keybinds, Screens)
├── registry/                         // Đăng ký tĩnh: ArcanaItems, ArcanaBlocks, ArcanaBlockEntities, ArcanaEntities, ArcanaSkills, ArcanaInfusions, ArcanaStatusEffects, ArcanaComponents
├── data/                             // Codec, Reloadable Data Loaders (SimpleSynchronousResourceReloadListener), JSON Schemas & Migration Aliases
├── component/                        // ArcanaPlayerComponent (CCA / Attachment API), Item DataComponentTypes, WorldSavedData
├── mana/                             // ManaEconomyManager, CombatStateTracker, ManaSaturationWindow, BaseInfrastructureBuffAggregator
├── magic/                            // MagicSchoolRegistry, ArcanaPassiveHandler (Type A/B/C/D), SkillExecutionEngine, ElementalReactionManager
├── combat/                           // RoleBasedDamageCalculator, GlobalCombatCapValidator, LifesavingPriorityResolver, WeaponArchetypeHandler, DiminishingCCTracker
├── enchant/                          // MagitechInfusionManager, EnchantCompatibilityValidator, EternalTemperDurabilityHandler
├── entity/                           // EliteMutantEntity, VoidStalkerEntity, FlameSerpentSovereignEntity, EntropySovereignEntity, AI State Machines
├── spiritbeast/                      // SpiritBeastEntity, SpiritBeastCommandManager, DualSpiritBeastBudgetCalculator, BeastStasisManager
├── machine/                          // AbstractMagitechMachineBlockEntity (8-State Machine), MagitechAnvilQTEHandler, LocalSprinklerScheduler, PylonNetworkManager
├── profession/                       // ProfessionProgressionManager, PerkEffectResolver, NpcThreeTabMenuHandler, NpcEconomyLedger
├── worldgen/                         // ArcanaBiomeParameterOverlay, RiftStructureGenerator, ArenaSessionManager, SafeReturnAnchorHandler
├── network/                          // C2S & S2C CustomPayload Definitions, ServerPacketValidator, PacketRateLimiter
├── config/                           // ArcanaServerConfig, DebugAndProfilingConfig
└── datagen/                          // FabricDataGenerator: Recipes, LootTables, BlockTags, ItemTags, Worldgen JSONs
```

### 3.2. Ma Trận Phân Định Trách Nhiệm Class (Separation of Concerns Rule) — `LOCKED`
Tuyệt đối không viết một "God Class" vừa xử lý mạng, vừa tính sát thương, vừa lưu NBT và vẽ GUI:

| Loại Class (Stereotype) | Trách Nhiệm Được Phép | Điều Cấm Tuyệt Đối |
| :--- | :--- | :--- |
| **`*Registry`** | Khai báo `Identifier.of("arcanaworld", id)` và đăng ký vào `Registries.*`. | Không chứa công thức tính toán hoặc trạng thái động của người chơi. |
| **`*Component` / `*SavedData`** | Giữ dữ liệu trạng thái (State), tuần tự hóa/giải tuần tự hóa NBT/Codec và xử lý Migration phiên bản. | Không trực tiếp gọi hàm render Client hoặc phát tia Raycast chiến đấu. |
| **`*Manager` / `*Service`** | Chứa toàn bộ Business Logic thuần túy trên Server (`ManaEconomyManager`, `RoleBasedDamageCalculator`, `ArenaSessionManager`). | Không phụ thuộc vào `net.minecraft.client.*`. |
| **`*Handler` / `*Listener`** | Bắt sự kiện từ Fabric Events (`ServerLivingEntityEvents`, `AttackEntityCallback`, `ServerTickEvents`) và ủy quyền cho `*Manager`. | Không lưu trữ trạng thái toàn cục trong biến `static` không gắn với `MinecraftServer` / `ServerWorld`. |
| **`*Payload` / `*NetworkHandler`**| Định nghĩa `CustomPayload`, kiểm tra Rate Limit, kiểm tra tính hợp lệ đầu vào rồi gọi `*Manager`. | Không bao giờ tin các trường `damage`, `manaCost`, `cooldown` hay `isCrit` từ phía Client gửi lên. |
| **`client/*`** | Bắt phím bấm, vẽ HUD, hiển thị hạt/decal 3D và mở Screen. | Không thay đổi trực tiếp HP, Mana, Cooldown, Vật phẩm hay vị trí thực thể trên Server. |

---

## 4. CƠ CHẾ LÕI PHÍA SERVER: PASSIVE LIFECYCLE, CÔNG THỨC SÁT THƯƠNG & KINH TẾ MANA

### 4.1. Vòng Đời 5 Trạng Thái Của 17 Nội Tại (`ArcanaPassiveHandler` — `IMP-001`..`IMP-005`)
Toàn bộ 17 nội tại kế thừa giao diện `ArcanaPassiveHandler` trên Server với 5 phương thức vòng đời:
1. **`activate(ServerPlayerEntity player)`:** Gọi khi người chơi chọn hệ đó làm `activeSchool` qua Vòng Chọn Hệ (Radial Wheel).
2. **`suspend(ServerPlayerEntity player)`:** Gọi khi người chơi đổi sang hệ khác. Dừng ngay lập tức việc tích lũy Charge (`Type D`) và bắt đầu đếm suy giảm (Decay); đưa trạng thái `Type B (Manual Stance)` về trạng thái mặc định (`Guard`, `Veil`, `Echo`, `Anchor`); **giữ nguyên `passiveCooldownEndTick` trên Server**.
3. **`resume(ServerPlayerEntity player)`:** Gọi khi người chơi quay lại hệ đó.
4. **`reset(ServerPlayerEntity player, ResetReason reason)`:** Gọi khi chết (`DEATH`), đăng xuất (`LOGOUT`), hoặc đổi chiều không gian (`DIMENSION_CHANGE`).
   - Khi `DEATH`: Xóa Charge `Type D` về `0`, đưa Stance `Type B` về mặc định, nhưng **giữ nguyên Internal Cooldown (`ICD`) dài hạn** như `light_last_bastion` (`900s`).
   - Khi `LOGOUT` / `DIMENSION_CHANGE`: Bảo toàn nguyên vẹn `passiveCooldownEndTick` theo `world.getTime()` để chống exploit relog xóa Cooldown hoặc nhân đôi Charge.
5. **Event-Driven Execution (Không quét mỗi tick):**
   - **`Type A (Always Active)` — 4 hệ (`fire`, `wind`, `poison`, `spatial`):** Áp dụng trực tiếp trong pipeline sự kiện (`SkillHitEvent`, `LivingFallEvent`, `SpellManaCostEvent`).
   - **`Type B (Manual Stance)` — 4 hệ (`metal`, `shadow`, `sound`, `gravity`):** Chuyển đổi qua gói tin `TogglePassiveStanceC2SPayload` (sử dụng phím cấu hình chung trong Controls theo `[TBD-02-04]`, gợi ý mặc định phím `V`, không chiếm ô kỹ năng, tốn `0 Mana`, có **Cooldown chuyển trạng thái `6.0s–8.0s`**: `metal` `6.0s`, `sound` `6.0s`, `gravity` `7.0s`, `shadow` `8.0s`).
   - **`Type C (Conditional Reaction)` — 6 hệ (`water`, `earth`, `plant`, `ice`, `light`, `blood`):** Lắng nghe `ServerLivingEntityEvents.ALLOW_DAMAGE` / `AFTER_DAMAGE` và `SkillHitEvent` kèm kiểm tra `ICD`.
   - **`Type D (Accumulation / Triggered)` — 3 hệ (`lightning`, `chrono`, `chaos`):** Chỉ cộng Charge khi kỹ năng trúng mục tiêu thù địch hợp lệ (`!(target instanceof SpiritTrainingDummyEntity)` và `!target.isInvulnerable()`). Tự động suy giảm (Decay) sau `5.0s` rời giao tranh.

### 4.2. Chuỗi Ưu Tiên Cứu Mạng Nguyên Tử 3 Nguồn (`LifesavingPriorityResolver` — `LOCKED`)
Khi người chơi nhận đòn sát thương chiến đấu chí tử khiến $\text{HP} \le 0$ (ngoại trừ sát thương Void, `/kill` hoặc `outOfWorld`), Server xử lý trong một khối nguyên tử (`Atomic Priority Resolution`) — chỉ kích hoạt **duy nhất 1 cơ chế đầu tiên thỏa mãn** trong cùng 1 tick và đặt cờ khóa `lifesavingGraceLockEndTick = currentTick + 200` (`10.0s`):
1. **Ưu tiên 1 — Nội tại hệ Quang (`arcanaworld:light_last_bastion`):** Nếu `activeSchool == LIGHT` và không trong `ICD 900.0s` $\rightarrow$ Giữ người chơi ở `10% Max HP`, kích hoạt `ICD 900.0s`.
2. **Ưu tiên 2 — Bùa `arcanaworld:phoenix_rebirth_feather_charm` (Item 175):** Nếu nằm ở túi đồ chính hoặc hai tay (OAD-R2-01; không cần slot phụ kiện) và không trong `ICD 900.0s` $\rightarrow$ Hồi `30% Max HP`, tiêu hao đúng 1 bùa chỉ khi nguồn này kích hoạt thành công, xóa debuff cháy/độc, kích hoạt `ICD 900.0s`.
3. **Ưu tiên 3 — `minecraft:totem_of_undying` của Vanilla:** Tiêu hủy 1 Totem trên tay theo cơ chế gốc của Minecraft.

### 4.3. Công Thức Sát Thương & Kinh Tế Mana Toàn Cục (`IMP-006`, `IMP-013`, `IMP-014`)
1. **Công thức sát thương chuẩn (Đã xóa bỏ `Tier Multiplier` mặc định):**
   $$\text{FinalDamage} = \text{BaseDamage}_{\text{Skill}} \times (1.0 + \text{MasteryDamageBonus}) \times \text{AllowedAdditiveModifiers} \times \text{AllowedMultiplicativeModifiers}$$
   - Trong đó $\text{MasteryDamageBonus} = 0.20 \times (\text{MasteryLevel} / 1000.0)$ (tối đa $+20\%$ tại Lv 1000).
   - Mastery tuyệt đối không giảm `ICD` của Nội tại (`IMP-005`).
2. **Bộ điều tiết Kinh tế Mana (`ManaEconomyManager`):**
   - **Global Mana Cost Reduction Cap = `40%` (`FINAL` / `STARTING_VALUE`):**
     $$\text{EffectiveManaCost} = \max\left(\text{MinSkillCost},\ \left\lceil \text{BaseManaCost} \times \left(1.0 - \min\left(0.40,\ \sum \text{CostReductions}\right)\right) \right\rceil\right)$$
   - **Out-of-Combat (OOC) Mana Regen Bonus Cap = `+150%`:** Tổng phần trăm tăng hồi Mana ngoài giao tranh từ `mana_pylon_node` (`+100%` trong `16.0m`), `cultivation_meditation_mat` (`+100%`), `qi_gathering_incense` (`+50%`) và thực phẩm bị cắt trần ở **`+150%`** so với tốc độ hồi gốc của Core Realm. Nhiều khối cùng loại không bao giờ cộng dồn (chỉ lấy `max()`).
   - **Quy tắc Bão Hòa Viên Nén Mana (`instant_mana_capsule` — Cửa sổ `30.0s` / `600 ticks`):**
     - Cooldown nhóm `ManaConsumableGroup = 6.0s` (`120 ticks`).
     - Trong cửa sổ `30.0s` tính từ viên đầu tiên: Viên 1 & Viên 2 hồi **`100%` (`60 Mana`)**; Viên 3 & Viên 4 hồi **`50%` (`30 Mana`)**; từ Viên 5 trở đi trong cùng cửa sổ hồi **`25%` (`15 Mana`)**.

---

## 5. HỢP ĐỒNG MẠNG CLIENT / SERVER (NETWORKING CONTRACT — FABRIC 1.21.1 `CustomPayload`)

### 5.1. Luồng Xác Thực Client Intent $\rightarrow$ Server Authority
- **Client** chỉ thu thập thao tác phím/chuột, kiểm tra sơ bộ để hiển thị phản hồi UI (ví dụ: báo thiếu Mana) và gửi gói tin `C2S` chứa **ID hành động / hướng nhìn**.
- **Server** xác thực: (1) Người chơi còn sống & không bị choáng/đóng băng, (2) Chunk đang load, (3) Đã thức tỉnh hệ/mở khóa kỹ năng, (4) Đủ Mana & hết Cooldown theo `world.getTime()`, (5) Tuân thủ Rate Limit. Sau khi xử lý xong, Server gửi gói tin `S2C` đồng bộ trạng thái và VFX cho các người chơi trong tầm theo dõi (`PlayerLookup.tracking`).

### 5.2. Bảng Đăng Ký Gói Tin Mạng Chính Thức (Packet Registry & Validation Matrix)

| Packet ID (`arcanaworld:`) | Chiều | Cấu Trúc Payload (`StreamCodec`) | Giới Hạn Tần Suất (`Rate Limit`) | Quy Tắc Kiểm Thực Phía Server & Xử Lý Gói Tin Giả Mạo |
| :--- | :---: | :--- | :---: | :--- |
| **`c2s_select_active_school`** | `C2S` | `Identifier schoolId` | Tối đa `4 gói / giây` (`CD: 0.5s`) | Kiểm tra `schoolId` nằm trong `awakenedSchools` của người chơi. Nếu chưa thức tỉnh $\rightarrow$ Từ chối gói tin và ghi log `ARC-ERR-NET-01`. |
| **`c2s_cast_active_skill`** | `C2S` | `int slotIndex (0..3)`, `Vec3d aimDir`, `Optional<BlockPos> targetPos` | Tối đa `10 gói / giây` | Kiểm tra Dual-Gate (Core Realm & Elemental Realm), kiểm tra Mana & Cooldown trên Server. Tuyệt đối không nhận giá trị `damage` từ gói tin. |
| **`c2s_toggle_passive_stance`** | `C2S` | `byte requestFlag` | Tối đa `2 gói / giây` (`CD: 6–8s`) | Chỉ hợp lệ khi `activeSchool` thuộc nhóm `Type B` (`metal`, `shadow`, `sound`, `gravity`), người chơi không đang cast chiêu/chết và đã hết Cooldown Stance `6.0s–8.0s`. |
| **`c2s_trigger_weapon_special`**| `C2S` | `InteractionHand hand`, `Vec3d aimDir` | Tối đa `5 gói / giây` | Kiểm tra Core Realm $\ge 4$ (nếu là kỹ năng chủ động vũ khí T5–T6), kiểm tra vũ khí trên tay khớp Archetype và đủ độ bền/Mana/Đạn. |
| **`c2s_anvil_hammer_strike`** | `C2S` | `BlockPos anvilPos`, `long clientStrikeTick` | Tối đa `4 gói / giây` | Kiểm tra khoảng cách tới `magitech_anvil` $\le 6.0\text{m}$, kiểm tra phôi có `forging_heat` `1200–1500°C` và đối chiếu cửa sổ thời gian QTE trên Server. |
| **`c2s_spirit_beast_command`** | `C2S` | `UUID beastUuid`, `byte commandId (0..6)`, `Optional<Int> targetEntityId`| Tối đa `5 gói / giây` | Kiểm tra `beast.getOwnerUuid().equals(player.getUuid())` và khoảng cách $\le 24.0\text{m}$ (`36.0m` nếu có Perk `Rift Stalker`). |
| **`c2s_npc_service_action`** | `C2S` | `int entityId`, `byte tabId (0..2)`, `Identifier actionId`, `int slot` | Tối đa `4 gói / giây` | Thực thi giao dịch nguyên tử (`Atomic Transaction`): kiểm tra khoảng cách tới NPC $\le 6.0\text{m}$, trừ tiền `₳` và nguyên liệu trước khi trao vật phẩm. |
| **`s2c_sync_player_arcana`** | `S2C` | `NbtCompound deltaState` (Mana, Realm, Cooldowns, Stance, Charge) | Tối đa `10 gói / giây` (Delta-only) | Chỉ gửi các trường có thay đổi hoặc gửi định kỳ mỗi `20 ticks` để tiết kiệm băng thông. |
| **`s2c_spawn_procedural_vfx`** | `S2C` | `Identifier vfxId`, `Vec3d origin`, `Vec3d dir`, `float radius`, `int durationTicks` | Theo sự kiện kỹ năng | Client dựa vào `ClientParticleLimitConfig` để tự động giảm mật độ hạt nếu FPS $< 45$. |
| **`s2c_boss_telegraph_decal`** | `S2C` | `int bossId`, `byte shapeType`, `Vec3d pos`, `float yaw`, `float width`, `float length`, `int warnTicks` | Theo đòn đánh Boss | Vẽ vòng/vệt cảnh báo đỏ/tím trên mặt đất trước đòn đánh của Mini-Boss và World Boss (`0.6s–1.0s`). |

---

## 6. HỢP ĐỒNG LƯU TRỮ DỮ LIỆU & CHUYỂN ĐỔI PHIÊN BẢN (PERSISTENCE & MIGRATION CONTRACT)

### 6.1. Cấu Trúc Lưu Trữ Trên `ServerPlayerEntity` (`ArcanaPlayerComponent`)
Mọi dữ liệu người chơi bắt buộc đính kèm trường **`schema_version: 221` (remake; 220 là legacy reference) (`v2.2.0`)**:
- `int schemaVersion = 220`: Dùng để kích hoạt bộ nâng cấp dữ liệu tự động khi đọc save từ bản cũ.
- `int coreRealm (1..6)`, `double coreRealmProgress (0.0..1.0)`, `int permanentBonusMana (0..50` từ `meridian_nourishing_broth`).
- `Set<Identifier> awakenedSchools` (tối đa 5 hệ), `Identifier activeSchool`.
- `Map<Identifier, Integer> elementalRealmMap (1..4)`, `Map<Identifier, Integer> schoolMasteryMap (1..1000)`.
- `Map<Identifier, Byte> passiveStanceMap`, `Map<Identifier, Integer> passiveChargeMap`.
- `Map<Identifier, Long> passiveCooldownEndTickMap`, `Map<Identifier, Long> skillCooldownEndTickMap` (lưu theo `ServerWorld.getTime()` tuyệt đối để không bị reset khi relog).
- `ManaSaturationRecord`: `long windowStartTick`, `int capsulesUsedInWindow` (phục vụ quy tắc bão hòa `30.0s`).
- `List<UUID> activeSpiritBeastUUIDs` (tối đa 2 UUID kèm cờ `dualSpiritBeastScale = 0.675f` khi triệu hồi 2 Linh Thú).
- `Optional<ReturnAnchor> riftArenaReturnAnchor` (`RegistryKey<World> dimension`, `BlockPos pos`, `float yaw`).
- `Map<Identifier, Integer> professionLevelMap (1..100)`, `Map<Identifier, Integer> factionStandingMap (-1000..+3000)`, `long arcanaCreditBalance`.

### 6.2. Cấu Trúc `ComponentType<T>` Trên `ItemStack` (Chuẩn Minecraft 1.21.1)
- `arcanaworld:forging_heat` (`Codec.INT`): Nhiệt độ phôi kim loại (`20°C..1500°C`) và `lastUpdateTick`.
- `arcanaworld:arcana_infusions` (`List<InfusionEntry>`): Danh sách các Phụ gia Magitech đã khảm (tối đa 1–3 khe tùy Tier, kiểm tra tương thích với `minecraft:enchantments`).
- `arcanaworld:weapon_combo_state`: Nhịp combo hiện tại, số đạn trong băng (`ammoCount`) và ` overheatEndTick` của vũ khí theo Archetype.
- `arcanaworld:machine_modules`: Danh sách tối đa 2 Mô-đun nâng cấp lắp trong máy Magitech.
- `arcanaworld:spirit_beast_record`: Dữ liệu Linh Thú lưu trong `beast_capsule_storage` (UUID, Chủng loại, Level 1–50, Đã tiến hóa hay chưa, Trạng thái `ACTIVE / STORED / FAINTED`, 2 khe trang bị thú).
- `arcanaworld:crafted_by_master_apothecary` (`Codec.BOOL`): Cờ đánh dấu dược phẩm tiêu hao do Đại Sư Dược Sĩ tự bào chế (`+15%` hiệu lực hồi phục).

### 6.3. Quy Tắc An Toàn Khi Đọc Dữ Liệu Cũ / Lỗi (Fallback & Save Migration Rules)
1. **Không bao giờ làm sập Server vì lỗi đọc NBT:** Nếu một `Identifier` kỹ năng, vật phẩm hoặc phụ gia trong save cũ đã đổi tên, bộ `ArcanaDataMigration` tự động ánh xạ qua bảng `LEGACY_ID_ALIASES` (ví dụ: `unbreakable_dragon_scale` $\rightarrow$ `arcanaworld:eternal_temper`).
2. **Giá trị mặc định an toàn:** Nếu trường dữ liệu bị thiếu hoặc nằm ngoài biên hợp lệ (ví dụ: `coreRealm < 1` hoặc `> 6`), Server tự động kẹp (`Math.clamp`) về khoảng hợp lệ và ghi cảnh báo `ARC-WARN-DATA-01` vào log.
3. **Bảo toàn Enchant Vanilla:** Khi nâng cấp phiên bản mod, tuyệt đối không xóa hoặc ghi đè `minecraft:enchantments` sẵn có trên trang bị của người chơi.

---

## 7. VÒNG ĐỜI SỰ KIỆN & NGÂN SÁCH HIỆU NĂNG SERVER (EVENT LIFECYCLE & TICK BUDGET)

### 7.1. Bảng Xử Lý Vòng Đời Sự Kiện (Event Lifecycle Matrix)

| Sự Kiện Hệ Thống | Hành Động Bắt Buộc Phía Server |
| :--- | :--- |
| **`PlayerJoin`** | Kiểm tra `schema_version`; nếu người chơi đang ở trong `arcanaworld:rift_arena` mà phiên đấu `ArenaInstanceId` đã đóng/hết hạn $\rightarrow$ Dịch chuyển ngay về `riftArenaReturnAnchor`. Đồng bộ gói tin `s2c_sync_player_arcana`. |
| **`PlayerDisconnect`** | Lưu nguyên vẹn `passiveCooldownEndTickMap`, `skillCooldownEndTickMap` và `ManaSaturationRecord`. Thu hồi tạm thời các Linh Thú đang đứng ngoài thế giới vào dữ liệu chủ nhân để không bị kẹt chunk. |
| **`PlayerDeath` & `PlayerRespawn`** | Khi chết: Hủy kỹ năng đang cast, xóa Charge `Type D` về `0`, đưa Stance `Type B` về mặc định, thu Linh Thú về trạng thái chờ; **giữ nguyên ICD dài hạn (`light_last_bastion`) và giữ nguyên cấp Core Realm / Elemental Realm / Mastery**. Khi hồi sinh: Khôi phục `50% Max Mana` và đồng bộ HUD. |
| **`PlayerChangeDimension`**| Hủy kỹ năng đang channel, dịch chuyển đồng bộ Linh Thú theo chủ nhân (áp dụng lại hệ số `0.675x` nếu đang gọi 2 con), giữ nguyên toàn bộ Cooldown và cửa sổ bão hòa thuốc Mana. |
| **`ChunkUnload` / `ChunkLoad`** | Máy móc Magitech lưu chính xác `progressTicks` và `heatLevel` vào NBT; tạm dừng xử lý khi chunk unload (không tự động chunk-load) và tiếp tục chính xác tại tick đó khi chunk load lại, chống nhân đôi Output. |
| **`ServerStopping`** | Lưu toàn bộ `ArenaSessionLedger` và `BlockEntity` đang hoạt động xuống đĩa. |

### 7.2. Ngân Sách Hiệu Năng Server Trên Mỗi Tick (Server Performance Budget — 20 TPS Target)
Với quy mô **20 người chơi trực tuyến đồng thời** và **100 máy móc Magitech đang hoạt động**, tổng thời gian xử lý của mod Arcana World trên Server **không được vượt quá `3.50 ms / tick`** (trên tổng ngân sách `50.0 ms / tick` của Minecraft 20 TPS):

| Hệ Thống Con | Ngân Sách Tối Đa (`ms/tick`) | Cơ Chế Giới Hạn Kỹ Thuật Bắt Buộc |
| :--- | :---: | :--- |
| **1. Hệ thống Nội tại & Kỹ năng Ma pháp** | **`<= 0.80 ms/tick`** | 100% Event-Driven cho Nội tại; tối đa `12 projectiles` hoạt động/người chơi; mỗi kỹ năng AoE chỉ quét hộp AABB và giới hạn tối đa `16 mục tiêu`. |
| **2. Máy móc Magitech & Mạng Pylon** | **`<= 0.70 ms/tick`** | Mạng kết nối `mana_pylon_node` chỉ cập nhật lại khi đặt/phá khối (Event-based caching), không quét tìm Pylon mỗi tick. |
| **3. Nông nghiệp (`magitech_sprinkler`)** | **`<= 0.20 ms/tick`** | Chỉ chạy mỗi `100 ticks` (`5.0s`), dùng offset theo tọa độ khối `(pos.asLong() % 100)` để rải đều tải giữa các tick; tối đa `16 cây/chu kỳ`. |
| **4. AI Quái vật, World Boss & Linh Thú** | **`<= 1.20 ms/tick`** | AI Goal cập nhật đường đi mỗi `10–20 ticks`; giới hạn tối đa `2 Linh Thú / người chơi`. |
| **5. Khối tạm thời (`TemporaryBlockEntity`)**| **`<= 0.30 ms/tick`** | Dùng hàng đợi ưu tiên (`PriorityQueue` theo `expireTick`), tối đa `24 khối tạm / người chơi`, tự hoàn nguyên ngay khi đến hạn. |
| **6. Đồng bộ Mạng & Lưu trữ** | **`<= 0.30 ms/tick`** | Chỉ gửi gói tin Delta khi chỉ số thay đổi vượt ngưỡng ($\Delta\text{Mana} \ge 1.0$). |

---

## 8. TIÊU CHUẨN XỬ LÝ LỖI, LOGGING & DATA-DRIVEN PIPELINE

### 8.1. Quy Chuẩn Logging & Chống Spam Log (Error Handling & Logging Standard)
- Sử dụng `SLF4J Logger` với tiền tố `[ArcanaWorld]` và mã lỗi chuẩn hóa:
  - `ARC-ERR-NET-*`: Lỗi gói tin mạng không hợp lệ hoặc vượt Rate Limit.
  - `ARC-ERR-DATA-*`: Lỗi thiếu trường JSON/NBT hoặc chuyển đổi dữ liệu save cũ.
  - `ARC-ERR-ARENA-*`: Lỗi khôi phục phiên đấu Boss Arena hoặc `ReturnAnchor`.
- **Cấm tuyệt đối ghi log trong vòng lặp mỗi tick (`tick()`):** Mọi thông báo cảnh báo lặp lại phải đi qua bộ điều tiết `ThrottledLogger` (tối đa 1 bản ghi cho cùng 1 mã lỗi mỗi `60 giây`).
- Cung cấp lệnh quản trị `/arcanadebug profile` và `/arcanadebug dump_state <player>` (yêu cầu quyền OP Level 2) để kiểm tra trực tiếp các trần toàn cục và trạng thái Nội tại khi test trong game.

### 8.2. Kiến Trúc Dữ Liệu Hướng Cấu Hình (Data-Driven Pipeline & JSON Schemas)
- Toàn bộ thông số của **68 Kỹ năng**, **216 Vật phẩm**, **38 Phụ gia Enchant**, **19 Máy móc**, **12 Thực thể** và **9 Quần xã** phải được định nghĩa qua file JSON trong `src/main/resources/data/arcanaworld/` và phải được kiểm tra tự động bằng bộ Schema tại [../schemas/](../schemas/) cùng công cụ [./scripts/validate_docs.py](./scripts/validate_docs.py).
- Hỗ trợ lệnh `/reload` của Minecraft cho các công thức máy móc, bảng rơi vật phẩm (Loot Tables) và thông số cân bằng kỹ năng (`STARTING_VALUE`) mà không cần khởi động lại toàn bộ game.


