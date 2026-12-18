# ARCANA WORLD — ĐẶC TẢ KỸ THUẬT KHỐI CHỨC NĂNG, MÁY MÓC MAGITECH, MÔ-ĐUN NÂNG CẤP & HẠ TẦNG ĐÔ THỊ (06_BLOCKS_AND_MAGITECH_MACHINES)

> **OAD-R2-02 / Remake precedence — 2026-12-15:** Last Stand chỉ là shield sau nonfatal threshold crossing. Fatal chain: **Light → Phoenix → Vanilla Totem → Death**. Mô tả cũ có Last Stand trong chuỗi chí tử đã bị thay thế. Với remake, dùng TC-05 schema221/world mới và TC-04 protocol1; schema220/alias migration cũ chỉ là reference. Authority hiện hành: `docs/DEVELOPMENT_ROADMAP.md` và SSOT chuyên ngành; không khôi phục hợp đồng Remake đã xóa. Không coi báo cáo DOC/STATIC lịch sử là runtime acceptance.

## R1A — Owner Approved, 2026-12-15

Owner đã duyệt `OAD-R1A-01`..`08` trong `DESIGN_DECISION_LOG.md`; các quyết định này supersede những đoạn cũ trái nội dung tương ứng, kể cả đoạn đang mang nhãn LOCKED. Tham chiếu catalog bằng registry ID; số thứ tự chỉ phục vụ tra cứu. Đây là phê duyệt thiết kế/phạm vi, chưa phải runtime validation.

Phoenix30%/1bùa/ICDriêng900s; collar5blocks/15HPphút/nonstack; insurance500₳ (STARTING_VALUE), atomic once; dual-beastLv100/khác vai trò/1.35x; arenaALIVE/DOWNED/DEAD/OBSERVER với1revive3.5s/35%mana/40%HP; lifesaving3nguồn/200ticks grace/ICDriêng; LastStand shield riêng theo OAD-R2-02; taming2.5s/1.5s; phát triển world mới, giữ saves/aliases. Các policy phụ chưa duyệt vẫn TBD và không được mã hóa thành mặc định ẩn. Chi tiết và phạm vi chặn xem `docs/remake/TECHNICAL_CONTRACT.md` từ repository root.
**Phiên bản tài liệu:** 2.2.0 (`IMPLEMENTATION READY BASELINE`) — Improvement Spec Synchronized (`IMP-013`, `IMP-014`, `IMP-015`)  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Trạng thái Thiết kế (Design Status):** `LOCKED` (`IMP-013`, `IMP-014`, `IMP-015`)  
**Trạng thái Thông số (Parameter Status):** `FINAL` (cho toàn bộ 19 Block IDs, Item №, Máy Trạng Thái 8 bước, quy tắc Sided Inventory, giới hạn 2 khe Mô-đun, bán kính Pylon `24m/16m`, giới hạn Sprinkler 16 cây / `100 ticks` & các trần cứng) · `STARTING_VALUE` (cho thời gian chu trình ticks, mức tiêu thụ Mana/s cơ bản và hệ số đánh đổi của Mô-đun)  
**Trạng thái Triển khai (Implementation Status):** `SPEC_READY (DOC_VALIDATED / STATIC_VALIDATED — PENDING RUNTIME IMPLEMENTATION)`

---

## 1. MỤC ĐÍCH & PHẠM VI TÀI LIỆU (DOCUMENT PURPOSE & SCOPE)

- **Mục đích:** Đây là **Nguồn Dữ Liệu Chính Thức (SSOT)** định nghĩa:
  1. Toàn bộ **19 khối chức năng và máy móc Magitech** (Items `032`, `041`–`056`, `087`, `107`) cùng **Bảng Schema Chuẩn Hóa 19 Khối (`Master 19-Block Technical Schema Table`)**.
  2. Dây chuyền luyện kim 3 bước (**Magitech Production Triad**), **Máy Trạng Thái 8 Bước (`Machine State Machine`)** và **Quy Tắc Tự Động Hóa Sided Inventory, Hopper, Comparator & Chống Dupe**.
  3. **Hệ Thống 5 Mô-Đun Nâng Cấp Máy Móc (`IMP-015`)** kèm công thức toán học và thứ tự áp dụng Modifier.
  4. Quy tắc trường hợp biên của `mana_pylon_node` (`IMP-014`), `cultivation_meditation_mat` & `qi_gathering_incense` (`IMP-013`), `gathering_qi_beacon` và thuật toán ưu tiên cây trồng của `magitech_sprinkler` (`IMP-015`).
  5. **Ma Trận Kiểm Thử Máy Móc (`MC-TEST-01` đến `MC-TEST-08`)**.
- **Phạm vi:** Liên kết trực tiếp với nguyên liệu & mô-đun ở `./05_MATERIALS_AND_ITEM_CATALOG.md`, rèn vũ khí ở `./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md`, kinh tế Mana & quy tắc Anti-AFK ở `./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md` và đặt trong các công trình ở `./07_STRUCTURES_AND_WORLDGEN.md`.

---

## 2. DÂY CHUYỀN SẢN XUẤT BỘ BA MAGITECH (MAGITECH PRODUCTION TRIAD) — `PRESERVED & REVISED`

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                      DÂY CHUYỀN LUYỆN KIM & HÓA DƯỢC MAGITECH                          │
│                                                                                        │
│  [ 1. LÒ LUYỆN CẢM ỨNG (`induction_smelter`) ] + [ Tối đa 2 Khe Mô-Đun Nâng Cấp ]       │
│  • Input: Kim loại Vanilla + Quặng Nguyên Tố (`raw_ember`, `raw_gale_quartz`...)        │
│  • Nhiên liệu: `soul_cinder_coal` HOẶC điện không dây từ `mana_pylon_node` (20 Mana/s) │
│  • Output: Thỏi Hợp Kim (`flame_forged_ingot`, `gale_copper_ingot`, `primal_chaos`)    │
│  • Chế độ Rèn: Nung phôi đạt ngưỡng ĐỎ RỰC (`1200°C–1500°C`) chuyển sang Đe Thủy Lực   │
│                                          │                                             │
│                                          ▼                                             │
│  [ 2. MÁY ÉP TINH THỂ (`hydraulic_densifier`) ]   [ ĐE THỦY LỰC (`magitech_anvil`) ]   │
│  • Input: Quặng Thổ/Thủy/Hỏa + Polymer            • Đặt phôi Đỏ Rực + 1..3 Phụ Gia     │
│  • Output: `terran_dense_plate`,                  • Đập búa QTE 3–5 nhát vùng Xanh     │
│    `stabilized_energy_core`, `instant_mana_capsule` • Khóa Enchant vào Data Component   │
│                                          │                                             │
│                                          ▼                                             │
│  [ 3. MÁY LY TÂM HÓA DƯỢC (`alchemical_centrifuge`) ]                                  │
│  • Input: Bào tử `raw_verdant`, Hổ phách `primordial_fossil_amber`, Tinh thể băng      │
│  • Output: `alchemical_catalyst_solvent`, Đan Dược Đột Phá, Huyết Thanh, Cryo Coolant  │
│  • Tách Phụ Gia: Vũ khí đã Enchant + `alchemical_catalyst_solvent` ──> Hoàn trả Phụ gia│
└────────────────────────────────────────────────────────────────────────────────────────┘
```

---

## 3. BẢNG THÔNG SỐ KỸ THUẬT & CƠ CHẾ TƯƠNG TÁC 19 KHỐI CHỨC NĂNG

### 3.0. Bảng Schema Chuẩn Hóa Cho Toàn Bộ 19 Khối Chức Năng & Máy Móc (`Master 19-Block Technical Schema Table` — `LOCKED`)

Bảng dưới đây cung cấp đặc tả máy đọc được thống nhất cho toàn bộ **19 khối chức năng và máy móc** trong namespace `arcanaworld`:

| STT | Item № | Block ID (`arcanaworld:`) | Kiểu Kiến Trúc (`Class Type`) | Cấu Trúc Khe (`In / Aux / Out / Mod`) | Điện Năng (`Mana/s`) | Chu Trình (`Ticks`) | Bộ Đệm (`Buffer`) | Redstone & Comparator (`0–15`) | Hopper (`Sided I/O`) | Lưu Trữ NBT & Hành Vi Khi Chunk Unload (`Persistence & Unload`) |
| :-: | :-: | :--- | :--- | :---: | :---: | :---: | :---: | :--- | :---: | :--- |
| **01** | **041** | `induction_smelter` | `BlockEntity` (`Ticking`) | `2 / 2 / 1 / 2` | `20 /s` *(hoặc Than)* | `160t` (`8.0s`) | `1.600` | Redstone High: Tạm dừng.<br>Comp: Nhiệt độ & chu trình (`0–15`). | Trên: In; Hông: Fuel/Coolant; Dưới: Out. | Lưu `progress`, `heatCycles`, `buffer`, `inventory`. Khi Unload: đóng băng trạng thái, không mất phôi. |
| **02** | **042** | `hydraulic_densifier`| `BlockEntity` (`Ticking`) | `2 / 1 / 1 / 2` | `15 /s` | `80t` (`4.0s`) | `1.200` | Redstone High: Tạm dừng.<br>Comp: Tiến trình & đầy khay (`0–15`). | Trên: In; Hông: Binder; Dưới: Out. | Lưu `progress`, `heatCycles`, `buffer`, `inventory`. Khi Unload: dừng an toàn ở tick hiện tại. |
| **03** | **043** | `alchemical_centrifuge`| `BlockEntity` (`Ticking`)| `3 / 1 / 2 / 2` | `10 /s` | `120t` / `200t`| `1.000` | Redstone High: Tạm dừng.<br>Comp: Mức đầy Output (`0–15`). | Trên: In; Hông: Solvent; Dưới: Out. | Lưu `progress`, `mode`, `buffer`, `inventory`. Khi Unload: bảo toàn vũ khí đang tách Enchant. |
| **04** | **047** | `magitech_anvil` | `BlockEntity` (`Event/QTE`) | `1 / 3 / 0 / 0` *(3D Surface)* | `0 /s` *(Cần phôi nóng)* | QTE `3–5 nhát` | `0` | Không nhận Redstone.<br>Comp: Số khe phụ gia đang đặt (`0–15`). | **Cấm Hopper** *(Chống rút trộm phôi).* | Lưu `stagedItems`, `ownerUuid`, `qteProgress`. Khi Unload/Disconnect: hủy QTE, giữ nguyên vũ khí gốc. |
| **05** | **044** | `arcana_terminal` | `BlockEntity` (`GUI Service`)| Giao diện 3-Tab *(Không giữ đồ)*| `0 /s` *(Nội bộ)* | Tức thì (`Atomic`) | `0` | Không nhận Redstone.<br>Comp: `15` khi đang có giao dịch. | **Cấm Hopper.** | Không lưu vật phẩm nội bộ; mọi giao dịch nạp/rút `₳` ghi thẳng vào `ArcanaPlayerComponent`. |
| **06** | **045** | `mana_pylon_node` | `BlockEntity` (`Ticking`) | `1` *(Nạp Lõi)* `/ 0 / 0 / 0` | Phát tối đa `120 /s` | Quét `20t` (`1.0s`) | `10.000`| Redstone High: Ngắt phát điện.<br>Comp: `%` Mana trong bộ đệm (`0–15`). | Hông/Trên: Nạp `stabilized_energy_core`. | Lưu `storedMana`, `linkedMachines`. **Cấm tự động chunk-load**; khi Unload các máy con tự chuyển sang `PAUSED_NO_POWER`. |
| **07** | **048** | `security_laser_barrier`| `BlockEntity` (`Ticking`)| `0 / 0 / 0 / 0` | `5 /s` *(Khi bật tia)* | Quét `5t` (`0.25s`) | `200` | Redstone High: Đảo trạng thái bật/tắt.<br>Comp: `15` khi có kẻ xâm nhập. | Không dùng Hopper. | Lưu `ownerUuid`, `pairedPos`, `bypassTimer`. Khi Unload: tắt tia tạm thời, tự nối lại khi Chunk load. |
| **08** | **054** | `bulletin_board_terminal`| `BlockEntity` (`Daily Sync`)| GUI Hợp đồng (`3 Slots chọn`)| `0 /s` | Làm mới `24.000t` | `0` | Comp: Số hợp đồng mới chưa nhận (`0–15`). | Không dùng Hopper. | Lưu `daySeed`, `availableContracts`. Khi Unload: đồng bộ lại theo `Level.getDayTime()` khi tải lại. |
| **09** | **056** | `underground_radio_transceiver`| `BlockEntity` (`Event`) | `1` *(Cipher)* `/ 0 / 0 / 0` | `0 /s` | Quét `100t` (`5.0s`) | `0` | Comp: `15` khi có mật lệnh The Veil. | Không dùng Hopper. | Lưu `frequencyCode`, `cooldownTicks`. Không xử lý khi Chunk Unload. |
| **10** | **055** | `magitech_sprinkler`| `BlockEntity` (`Scheduled`) | `0 / 0 / 0 / 0` | `2 /s` | **`100t` (`5.0s`)** | `200` | Redstone High: Tắt vòi phun.<br>Comp: `15` khi đang tưới đủ điện. | Không dùng Hopper. | Lưu `tickCounter`, `manaBuffer`. Khi Unload: dừng lịch trình cục bộ, **không chạm `randomTickSpeed`**. |
| **11** | **107** | `camouflaged_wall_safe`| `BlockEntity` (`Container`) | `18 Storage` + `1 Camo Slot` | `0 /s` | Tức thì | `0` | Comp: Đo mức đầy 18 ô (`0–15` chỉ khi chủ mở). | **Cấm Hopper** *(Chống hút trộm đồ bảo mật).* | Lưu `ownerUuid`, `camoBlockState`, `items[18]`. Chống nổ và chống người lạ mở/phá. |
| **12** | **032** | `reinforced_quartz_glass`| `Block` *(Khối tĩnh)* | `0 / 0 / 0 / 0` | `0 /s` | Tĩnh | `0` | Không dẫn Redstone (Khối trong suốt). | Không có Inventory. | Không tạo `BlockEntity` (Tiết kiệm bộ nhớ & FPS tối đa); kháng nổ `1200.0`. |
| **13** | **046** | `resonance_chamber` | `BlockEntity` (`Ticking`) | `1` *(Serum/Catalyst)* `/ 0 / 0 / 0`| `25 /s` *(Khi chạy)* | `160t` (`8.0s`) | `4.000` | Comp: Tiến trình cộng hưởng (`0–15`). | **Cấm Hopper.** | Lưu `activePlayerUuid`, `mode`, `progressTicks`. Nếu người chơi bước ra/disconnect: hủy chu trình và trả lại Huyết Thanh. |
| **14** | **049** | `cultivation_meditation_mat`| `BlockEntity` (`Seat/Buff`) | `0 / 0 / 0 / 0` | `0 /s` | Quét `20t` (`1.0s`) | `0` | Comp: `15` khi có người đang ngồi thiền. | Không dùng Hopper. | Lưu `occupantUuid`, `continuousSitTicks`. Khi Unload/Disconnect: tự động cho người chơi đứng dậy an toàn. |
| **15** | **050** | `gathering_qi_beacon`| `BlockEntity` (`Ticking`) | `0 / 0 / 0 / 0` | `0 /s` *(Tụ linh tự nhiên)*| Quét `20t` (`1.0s`) | `0` | Redstone High: Tắt trận đài.<br>Comp: Số người hưởng buff (`0–15`). | Không dùng Hopper. | Lưu `activeState`. Chỉ cấp `-20%` Mana Cost cho người chơi `Out-of-Combat` trong bán kính `16.0m`. |
| **16** | **051** | `cultivation_acceleration_gate`| `BlockEntity` (`Multiblock`)| `0 / 0 / 0 / 0` (`3×4×1`) | `10 /s` *(Khi kích hoạt)*| Tức thì (`CD: 300s`)| `1.000` | Comp: `15` khi cổng sẵn sàng. | Không dùng Hopper. | Lưu `masterPos`, `manaBuffer`. Cooldown `300s` lưu trên từng người chơi (`ArcanaPlayerComponent`). |
| **17** | **052** | `beast_stasis_pod` | `BlockEntity` (`Ticking`) | `1` *(Capsule)* + `1` *(Coolant)* | `10 /s` | Hồi sinh `2.400t` (`120s`)| `2.000` | Comp: `%` HP / Tiến trình hồi sinh Linh Thú (`0–15`). | Hông: Nạp `cryo_coolant_canister`. | Lưu nguyên vẹn `beastCapsuleStack`, `reviveTicks`. Khi Unload: bảo toàn 100% dữ liệu Linh Thú. |
| **18** | **053** | `anomaly_containment_vault`| `BlockEntity` (`Container`) | `27 Storage Slots` | `0 /s` | Tĩnh | `0` | Comp: Đo mức đầy 27 ô (`0–15`). | Cho phép Hopper nạp/rút nếu cùng chủ sở hữu. | Lưu `items[27]`, khóa bức xạ độc của `live_pathogen_vial` và `void_matter_clump` (`Blast Res: 5000.0`). |
| **19** | **087** | `spirit_training_dummy`| `BlockEntity` + `Entity` | `0 / 0 / 0 / 0` | `0 /s` | Đo DPS cửa sổ `100t` (`5.0s`)| `0` | Comp: Mức DPS hiện tại qui đổi (`0–15`). | Không dùng Hopper. | Lưu `damageHistoryRingBuffer`; giới hạn EXP Mastery nhận được ở mức `5% / ngày (24.000 ticks)`. |

---

### 3.1. Nhóm I — Máy Móc Công Nghiệp & Luyện Kim (Items 041, 042, 043, 047)

| Thuộc tính Kỹ thuật | 1. Lò Luyện Cảm Ứng<br>(`induction_smelter` — 041) | 2. Máy Ép Tinh Thể<br>(`hydraulic_densifier` — 042) | 3. Máy Ly Tâm Hóa Dược<br>(`alchemical_centrifuge` — 043) | 4. Đe Cơ Khí Thủy Lực<br>(`magitech_anvil` — 047) |
| :--- | :--- | :--- | :--- | :--- |
| **Kích thước (Voxel Box)** | `1 × 1 × 1 block` | `1 × 2 × 1 blocks` (Cao 2m) | `1 × 1 × 1 block` (Kính trong) | `1 × 1 × 1 block` |
| **Hardness & Blast Res.** | `5.0` · `1200.0` (Cuốc Sắt+) | `4.5` · `800.0` (Cuốc Sắt+) | `3.5` · `300.0` (Cuốc Sắt+) | `6.0` · `2000.0` (Cuốc Kim Cương+) |
| **Light Level** | `0` (Tắt) $\rightarrow$ **`14` (Khi nung)** | `6` (Đèn áp suất) | `8` (Ống nghiệm phát quang) | `4` (Đèn báo lực nén) |
| **Bảng màu (Palette)** | Thép `#2B2D42`, Đồng `#C98A4C`, Nhiệt `#FF3E00` | Xanh `#3A5A40`, Thép `#4A4E69`, Dầu `#F4A261` | Trắng `#F8F9FA`, Kính `#E0FBFC`, Tím `#9D4EDD` | Thép đen `#1A1A24`, Crom `#E2E8F0`, LED `#00F0FF` |
| **Cấu trúc Slots (GUI)** | `2 Input` + `1 Fuel` + `1 Coolant` + `1 Output` + **`2 Module Slots`** | `2 Input` + `1 Matrix/Binder` + `1 Output` + **`2 Module Slots`** | `3 Input` + `1 Solvent Slot` + `2 Output` + **`2 Module Slots`** | Tương tác 3D trực tiếp trên mặt đe (`1 Main` + `3 Infusion`) |
| **Năng lượng & Thời gian** | `20 Mana/s` (từ Pylon) hoặc `1 soul_cinder_coal / 80s`. Chu trình: `160 ticks` (`8.0s`). | `15 Mana/s` (từ Pylon) hoặc nạp `stabilized_energy_core`. Chu trình: `80 ticks` (`4.0s`). | `10 Mana/s` (từ Pylon). Chu trình chiết xuất: `120 ticks` (`6.0s`); tháo Enchant: `200 ticks` (`10.0s`). | Không tốn điện khi đặt phôi; yêu cầu phôi có Component `forging_heat` trong khoảng `1200–1500°C`. |
| **Redstone & Hopper** | Hopper nạp trên/hông, rút dưới. Comparator đo nhiệt độ lò (`0–15`). | Hopper nạp trên, rút dưới. Comparator báo trạng thái ép. | Hopper nạp hông, rút dưới. | Không dùng Hopper; có trọng lực rơi gây sát thương tối đa `40 dmg`. |
| **Cơ chế Đặc thù** | Nếu nung liên tục $>20$ chu trình không có `cryo_coolant_canister` (hoặc `45` chu trình khi gắn `module_cooling`), lò tự ngắt an toàn `30s` xả khói trắng (không phát nổ phá block). | Ép ra `stabilized_energy_core`, `terran_dense_plate` và `instant_mana_capsule`. | Bóc tách nguyên vẹn phụ gia Enchant khỏi vũ khí mà không làm mất vũ khí. | Đập búa QTE theo nhịp Server (`AnvilHammerStrikeC2SPayload`), khóa 1–3 phụ gia Enchant. |

---

### 3.2. Nhóm II — Hạ Tầng Dịch Vụ Đô Thị, An Ninh & Nông Nghiệp (Items 032, 044, 045, 048, 054, 055, 056, 107)

1. **Cây ATM Ma Pháp Đô Thị (`arcanaworld:arcana_terminal` — Item 044):**
   - *Kích thước:* `1 × 2 × 1 blocks`. *Light Level:* `11`. *Blast Resistance:* `3600.0` (Không thể phá hủy tại cấu trúc đô thị công cộng).
   - *Chức năng 3-Tab:* (1) Chuyển đổi 1:1 giữa số dư điện tử trong `arcana_id_card` và tiền mặt vật lý (`credit_token_1`, `100`, `10000`); (2) Nộp `bounty_contract_seal` nhận tiền thưởng hợp đồng; (3) Mua gói Bảo Hiểm Sinh Mệnh (`500 ₳` — giữ lại 100% tiến trình tu luyện của bậc hiện tại nếu tử nạn trong Vết Nứt).
2. **Cột Trụ Dẫn Ma Đô Thị (`arcanaworld:mana_pylon_node` — Item 045) — `LOCKED (IMP-014)`:**
   - *Kích thước:* `1 × 3 × 1 blocks`. *Light Level:* `13`. *Bộ đệm năng lượng:* `10.000 Mana`.
   - *Tách Biệt 2 Bán Kính Hoạt Động:*
     - **Bán kính Cấp Điện Máy Móc (Machine Power Radius):** **`24.0 blocks`** — Cấp điện không dây cho tối đa `8 máy móc Magitech` và cột rào laser trong căn cứ (nếu vượt quá tổng công suất cung cấp, các máy chia sẻ điện năng theo tỷ lệ và giảm tốc độ tương ứng).
     - **Bán kính Hồi Phục Người Chơi (Player Out-of-Combat Regen Buff Radius):** **`16.0 blocks`** — Tăng **`+100%` tốc độ hồi Mana Ngoài Giao Tranh (OOC)** cho người chơi (tự động tắt ngay khi người chơi vào trạng thái `In-Combat`, chịu trần OOC Regen `+150%` theo `IMP-013`).
   - *Quy tắc Hình học 3D, Ranh giới Chunk & Khi Pylon bị phá (`Edge-Case Rules` — `LOCKED`):*
     - **Hình học vùng phủ sóng 3D:** Cả hai bán kính `24.0m` và `16.0m` đều được tính theo **khoảng cách tâm khối 3D ($\sqrt{\Delta x^2 + \Delta y^2 + \Delta z^2} \le R$) kết hợp giới hạn độ cao thẳng đứng $|\Delta y| \le 12.0\text{ blocks}$**, cho phép truyền năng lượng xuyên qua sàn/tường giữa các tầng của căn cứ mà không cần đi dây cáp vật lý.
     - **Hành vi qua ranh giới Chunk (`Cross-Chunk Boundary`):** Pylon đặt tại Chunk $A$ cấp điện bình thường cho máy móc đặt tại Chunk $B$ liền kề miễn là **cả Chunk $A$ và Chunk $B$ đều đang ở trạng thái `ChunkStatus.FULL` (Loaded)**. Ngay khi Chunk chứa Pylon bị Unload, mọi máy phụ thuộc vào Pylon đó ở Chunk khác chuyển sang `PAUSED_NO_POWER` ở tick kế tiếp.
     - **Hành vi khi Pylon bị phá hủy hoặc cạn điện:** Khi khối Pylon bị đào vỡ (hoặc bị ngắt bằng tín hiệu Redstone High / cạn `0 Mana`), toàn bộ máy móc kết nối mất nguồn ngay lập tức và hiệu ứng `+100%` OOC Mana Regen trên người chơi trong vùng **chấm dứt tức thì ở tick hiện tại** (không lưu lại buff dư chấn).
     - **Không cộng dồn & Cấm tự động Chunk-Load:** Khi đặt nhiều cột Pylon giao thoa vùng phủ, người chơi và máy móc chỉ liên kết với **1 cột Pylon còn điện gần nhất**. Pylon không bao giờ đăng ký `ChunkTicket` tự tải Chunk.
3. **Cột Rào Laser An Ninh (`arcanaworld:security_laser_barrier` — Item 048):**
   - *Kích thước:* `1 × 1 × 1 block`. *Light Level:* `12`. *Tiêu thụ:* `5 Mana/s` khi bật lưới.
   - *Chức năng:* Đặt 2 cột đối diện cách nhau $\le 12\text{ blocks}$ tạo màn chắn laser đỏ chặn quái vật, gây `15.0 Electric Damage/s` và đẩy lùi. Tự động ngắt `3.0s` khi chủ nhân căn cứ hoặc người mang `forged_travel_visa` bước qua. Nhận tín hiệu Redstone để bật/tắt cưỡng bức.
4. **Bảng Thông Tin Nhiệm Vụ Điện Tử (`arcanaworld:bulletin_board_terminal` — Item 054):**
   - *Kích thước:* `2 × 1 × 1 blocks` treo tường. *Light Level:* `9`.
   - *Chức năng:* Làm mới danh sách hợp đồng săn quái/thu thập mỗi ngày trong game (`24.000 ticks`).
5. **Đài Thu Phát Sóng Vô Tuyến Ngầm (`arcanaworld:underground_radio_transceiver` — Item 056):**
   - *Kích thước:* `1 × 1 × 1 block`. *Light Level:* `3`.
   - *Chức năng:* Kết hợp với `black_market_decryptor` để nhận nhiệm vụ nhánh ngầm của **The Veil** hoặc gọi hòm hàng chợ đen.
6. **Vòi Phun Nước Ma Pháp Tự Động (`arcanaworld:magitech_sprinkler` — Item 055) — `LOCKED (IMP-015)`:**
   - *Kích thước:* `1 × 1 × 1 block`. *Light Level:* `4`. *Tiêu thụ:* `2 Mana/s` khi hoạt động.
   - *Cơ chế Lịch Trình Tăng Trưởng Cục Bộ & Thuật Toán Ưu Tiên Cây Trồng (`Local Crop-Growth & Deterministic Priority Logic` — An Toàn TPS):*
     - **Tuyệt đối không sửa đổi gamerule `randomTickSpeed` toàn cục của thế giới.**
     - Giữ ẩm đất canh tác `Farmland` (`moisture = 7`) trong diện tích **`9 × 9 blocks`** (`X, Z` từ `-4` đến `+4`, `Y` từ `-1` đến `0`) tính từ tâm vòi phun.
     - **Thuật toán chọn tối đa 16 cây mỗi `100 ticks` (`5.0s`):**
       1. Quét các ô cây trồng trong diện tích `9 × 9`: chỉ lấy các khối nằm trong Chunk đang tải (`isLoaded`), thuộc tag `#arcanaworld:sprinkler_valid_crops` (`CropBlock`, `StemBlock`, thảo dược mod), có `age < maxAge` và thỏa mãn `currentGameTick - lastSprinklerBoostTick >= 100`.
       2. **Thứ tự ưu tiên (`Lowest-Age First`):** Sắp xếp danh sách ứng viên theo tỷ lệ trưởng thành tăng dần $r = \text{age} / \text{maxAge}$ (cây mới gieo hoặc còn non có `Age` thấp nhất được ưu tiên tưới trước để cả cánh đồng chín đồng đều; các cây có cùng tỷ lệ $r$ được rút ngẫu nhiên bằng `RandomSource` gắn với tick hiện tại).
       3. Chọn tối đa **`16 cây đầu tiên`**, tăng `age = min(maxAge, age + 1)` bằng cờ `Block.UPDATE_CLIENTS` (tránh gây chuỗi cập nhật vật lý khối lân cận) và ghi `lastSprinklerBoostTick = currentGameTick`.
     - **Không cộng dồn (Non-stackable) & Ngân sách TPS:** Nhờ dấu thời gian `lastSprinklerBoostTick`, một cây trồng không bao giờ nhận kích thích từ 2 vòi phun giao thoa trong cùng chu kỳ `100 ticks`. Thời gian thực thi mỗi vòi phun cam kết `< 0.05ms` vào tick thứ `100`.
7. **Két Âm Tường Ngụy Trang (`arcanaworld:camouflaged_wall_safe` — Item 107):**
   - *Kích thước:* `1 × 1 × 1 block`. Sao chép texture của khối đá/gỗ đặt vào ô ngụy trang. Chứa 18 ô đồ bảo mật theo UUID chủ sở hữu.
8. **Kính Thạch Anh Cường Lực (`arcanaworld:reinforced_quartz_glass` — Item 032):**
   - *Kích thước:* `1 × 1 × 1 block`. Trong suốt 100%, Connected Textures, kháng nổ `1200.0` (chống Creeper/TNT).

---

### 3.3. Nhóm III — Thiết Bị Tu Luyện, Thức Tỉnh Đa Hệ & Sinh Vật (Items 046, 049, 050, 051, 052, 053, 087)

1. **Buồng Tái Cấu Trúc Cộng Hưởng (`arcanaworld:resonance_chamber` — Item 046) — `CONFIRMED & REVISED`:**
   - *Kích thước:* `1 × 2 × 1 blocks` (Buồng trụ kính công nghệ cao). *Light Level:* `10`.
   - *Vị trí xuất hiện:* Đặt tại **Viện Thức Tỉnh Cộng Hưởng (`Elemental Awakening Institute`)**, tầng cuối `Derelict Research Station` hoặc do Kỹ Sư Magitech chế tạo.
   - *Hai chế độ vận hành chính thức:*
     - **Chế độ 1 — Thức Tỉnh Bổ Sung (Supplemental Awakening):** Cho phép người chơi chưa đạt giới hạn **5 hệ** nộp **Arcana Credit (₳)** và vật liệu cộng hưởng để thức tỉnh thêm một hệ mới trong các hệ chưa sở hữu (`[TBD-02-02]`).
     - **Chế độ 2 — Thanh Tẩy Hệ Phụ (Meridian Cleansing):** Người chơi bước vào buồng và tiêu thụ 1 lọ `meridian_cleansing_serum` trong chu trình `160 ticks` (`8.0s`) để xóa bỏ 1 hệ phụ đã chọn mà không làm giảm cấp Core Realm.
2. **Bồ Đoàn Thiền Định Ngưng Thần (`arcanaworld:cultivation_meditation_mat` — Item 049) & Nhang Định Thần (`qi_gathering_incense` — Item 057) — `LOCKED (IMP-013, IMP-014)`:**
   - *Kích thước:* `1.0 × 0.2 × 1.0 block`. *Light Level:* `5`.
   - *Chức năng & Quy tắc Cộng dồn Có Trần:*
     - Chuột phải lên bồ đoàn (khi đang ở trạng thái Ngoài Giao Tranh `Out-of-Combat`) để vào tư thế ngồi thiền: tăng **`+100%` tốc độ hồi Mana ngoài giao tranh** và tăng **`+50%` hiệu suất tích lũy Mastery**.
     - Nếu trong bán kính **`4.0 blocks`** quanh bồ đoàn có thắp ít nhất 1 nén **`qi_gathering_incense` (Item 057)** đang cháy (thời lượng `5 phút`), người chơi nhận thêm **`+50%` tốc độ hồi Mana ngoài giao tranh**, nâng tổng tốc độ hồi lên **`+150%`** — chạm đúng **Trần Hồi Mana Ngoài Giao Tranh Toàn Cục (`+150%` theo `IMP-013`)**.
     - **Không cộng dồn cùng loại:** Đặt nhiều bồ đoàn cạnh nhau hoặc thắp nhiều nén nhang cùng lúc chỉ lấy giá trị của `1` bồ đoàn + `1` nén nhang.
   - *Điều kiện Hủy Tức Thì (`Instant Cancel Conditions`):*
     - Trạng thái thiền định bị ngắt ngay lập tức ở tick phát sinh một trong các sự kiện sau: người chơi bấm phím di chuyển/nhảy/tháo ngồi (`Shift`), vị trí nhân vật lệch quá `0.15m` (do bị đẩy/piston/nước cuốn), **nhận bất kỳ sát thương nào**, **gây sát thương hoặc bấm thi triển kỹ năng**, mở giao diện rương/máy móc hoặc đổi chiều không gian.
   - *Giới hạn EXP Theo Thời Gian Chống Treo Máy (`Anti-AFK Diminishing Returns` — Đồng bộ `./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md`):*
     - **Phút `0:00 – 5:00` (`0 – 6.000 ticks`):** Nhận `100%` hiệu suất tăng tốc thiền định.
     - **Phút `5:00 – 10:00` (`6.001 – 12.000 ticks`):** Hiệu suất tích lũy tiến trình/Mastery giảm còn **`50%`**.
     - **Từ phút `10:00` trở đi (`> 12.000 ticks` ngồi liên tục):** Hiệu suất nhận thêm tiến trình/Mastery giảm về **`0%`** (chỉ còn giữ hồi Mana tự nhiên) cho đến khi người chơi rời bồ đoàn và tham gia hoạt động thực tế.
3. **Tụ Linh Trận Đài (`arcanaworld:gathering_qi_beacon` — Item 050) — `LOCKED (IMP-013, IMP-014)`:**
   - *Kích thước:* `2 × 1 × 2 blocks`. *Light Level:* `12`.
   - *Chức năng & Giới hạn Chống Trục Lợi:* Phát trường năng lượng bán kính `16.0 blocks` giảm **`20%` chi phí Mana**, nhưng **CHỈ ÁP DỤNG khi người chơi đang ở trạng thái Ngoài Giao Tranh (`Out-of-Combat`) hoặc đánh vào `spirit_training_dummy` tại căn cứ**. Ngay khi người chơi gây sát thương lên quái vật thực tế, Boss hoặc người chơi khác, hiệu ứng giảm Mana của `gathering_qi_beacon` bị vô hiệu hóa tức thì. Hiệu ứng này **không cộng dồn** nhiều đài và nằm trong **Trần Giảm Chi Phí Mana Toàn Cục `40%` (`IMP-013`)**.
4. **Cổng Gia Tốc Tu Luyện (`arcanaworld:cultivation_acceleration_gate` — Item 051):**
   - *Kích thước:* `3 × 4 × 1 blocks`. *Light Level:* `10`.
   - *Chức năng:* Bước qua cổng giúp rút ngắn `50%` thời gian hiệu ứng *Kiệt Sức Kinh Mạch* (Cooldown sử dụng cổng: `300s`/người chơi).
5. **Buồng Ngủ Đông Linh Thú (`arcanaworld:beast_stasis_pod` — Item 052):**
   - *Kích thước:* `2 × 2 × 2 blocks`. *Light Level:* `5`.
   - *Chức năng:* Nạp dữ liệu từ `beast_capsule_storage` vào buồng để hồi phục hoàn toàn máu, xóa độc tố cho Linh Thú hoặc hồi sinh Linh Thú tử trận sau `120s` (nếu có nạp `cryo_coolant_canister`; giảm `30%` thời gian hồi sinh xuống `84s` nếu chủ nhân có Perk nghề `Rift Stalker`).
6. **Hòm Phong Ấn Dị Vật (`arcanaworld:anomaly_containment_vault` — Item 053):**
   - *Kích thước:* `1 × 1 × 1 block`. *Hardness:* `10.0`. *Blast Resistance:* `5000.0`.
   - *Chức năng:* Rương bảo mật 27 ô, ngăn chặn bức xạ độc rò rỉ từ `live_pathogen_vial` và `void_matter_clump`.
7. **Hình Nhân Luyện Võ Cường Hóa (`arcanaworld:spirit_training_dummy` — Item 087):**
   - *Kích thước:* `1 × 2 × 1 blocks`.
   - *Chức năng:* Thực thể cố định có HP vô hạn, hiển thị sát thương theo màu nguyên tố và đo **DPS trung bình 5 giây**. Giới hạn lượng EXP Mastery nhận từ hình nhân ở mức tối đa **`5%` mỗi ngày trong game (`24.000 ticks`)** để chống treo máy đánh hình nhân.

---

## 4. MÁY TRẠNG THÁI 8 BƯỚC CỦA MÁY MÓC MAGITECH & QUY TẮC TỰ ĐỘNG HÓA (`MACHINE STATE MACHINE & AUTOMATION CONTRACT` — `LOCKED`)

### 4.1. Sơ Đồ & Bảng Đặc Tả Máy Trạng Thái 8 Bước (`8-State Machine FSM`)

Mọi máy gia công thuộc Bộ Ba Magitech (`induction_smelter`, `hydraulic_densifier`, `alchemical_centrifuge`) và thiết bị tiêu thụ năng lượng đều vận hành theo Máy Trạng Thái Hữu Hạn 8 Bước (`ArcanaMachineState`) được xác thực hoàn toàn ở phía Server:

```mermaid
stateDiagram-v2
    [*] --> IDLE
    IDLE --> RUNNING : Valid Recipe + Power >= Cost + Output Space OK
    RUNNING --> IDLE : Cycle Complete (Output Produced) & Next Input Empty
    RUNNING --> PAUSED_NO_POWER : Power Buffer < Required Mana/tick
    PAUSED_NO_POWER --> RUNNING : Power Restored
    RUNNING --> PAUSED_NO_INPUT : Input Removed / Insufficient Mid-Cycle
    PAUSED_NO_INPUT --> IDLE : Progress Reset to 0
    RUNNING --> OUTPUT_BLOCKED : Output Slot Full or Item Mismatch
    OUTPUT_BLOCKED --> RUNNING : Output Cleared & Space Available
    RUNNING --> OVERHEATED_LOCKOUT : Continuous Cycles >= MaxSafeCycles (20 or 45)
    OVERHEATED_LOCKOUT --> IDLE : 600 Ticks (30.0s) Cooldown Expired or Cryo Coolant Used
    IDLE --> DISABLED_BY_REDSTONE : Redstone High Signal
    RUNNING --> DISABLED_BY_REDSTONE : Redstone High Signal
    DISABLED_BY_REDSTONE --> IDLE : Redstone Low Signal
    RUNNING --> ERROR : Invalid Recipe / Corrupted State
    ERROR --> IDLE : Player Clears Slot / Re-validates
```

| Mã Trạng Thái (`State ID`) | Điều Kiện Chuyển Vào (`Entry Condition`) | Xử Lý Tiến Trình & Điện Năng Mỗi Tick (`Server Tick Logic`) | Tín Hiệu Hiển Thị Cho Người Chơi (`Visual / Audio / Comparator Feedback`) |
| :--- | :--- | :--- | :--- |
| **1. `IDLE`** | Máy được bật (Redstone Low), không quá nhiệt, khay Output còn chỗ nhưng khay Input đang trống. | • `progressTicks = 0`.<br>• **Tiêu thụ `0 Mana/s`** (Không rò rỉ điện khi nghỉ).<br>• Giảm `heatCounter` tự nhiên `-1 chu trình / 100 ticks`. | • Đèn LED trạng thái: **Xanh Lam Tĩnh (`#00B4D8`)**.<br>• Không phát âm thanh máy chạy.<br>• Comparator: `0` (hoặc theo mức đầy Output còn tồn). |
| **2. `RUNNING`** | Khớp công thức hợp lệ (`RecipeMatch`), `manaBuffer >= manaCostPerTick`, khay Output chứa được kết quả, không quá nhiệt. | • Trừ `manaBuffer -= effectiveManaPerTick`.<br>• Tăng `progressTicks += 1`.<br>• Khi `progressTicks >= effectiveMaxTicks`: thực thi **Atomic Commit** (trừ Input, cộng Output, `heatCycles += 1`, `progressTicks = 0`). | • Đèn LED: **Xanh Lá Sáng (`#2EC4B6`)**; Lò luyện phát sáng `Light Level 14`.<br>• Hạt lửa/bọt/xoay ly tâm phía Client.<br>• Comparator: `1..14` tỷ lệ theo tiến trình/nhiệt. |
| **3. `PAUSED_NO_POWER`**| Đang ở `RUNNING` (`0 < progressTicks < maxTicks`) nhưng `manaBuffer` cạn và không có than/Pylon cấp bù. | • **Bảo toàn 100% nguyên liệu Input.**<br>• Tiến trình lùi chậm: `progressTicks = max(0, progressTicks - 2)` mỗi tick mất điện.<br>• Khi `progressTicks == 0`, chuyển về chờ nguồn. | • Đèn LED: **Vàng Hổ Phách Nhấp Nháy (`#FF9F1C`)**.<br>• Biểu tượng Tia Sét Đứt trên GUI kèm âm thanh hạ áp.<br>• Comparator giữ mức hiện tại. |
| **4. `PAUSED_NO_INPUT`**| Người chơi hoặc hệ thống rút nguyên liệu khỏi khay Input khi đang chạy khiến không còn khớp công thức. | • Đặt ngay `progressTicks = 0` để chống exploit tráo nguyên liệu rẻ ở tick `159/160` lấy thành phẩm đắt.<br>• Chuyển tiếp sang `IDLE` ở tick kế tiếp. | • Đèn LED chuyển về **Xanh Lam (`IDLE`)**.<br>• Thanh tiến trình trên GUI đóng về `0%`. |
| **5. `OUTPUT_BLOCKED`** | Chu trình hoàn tất hoặc chuẩn bị bắt đầu nhưng khay Output đã đạt `maxStackSize` (`64/64` hoặc `16/16`) hoặc chứa vật phẩm khác loại. | • Giữ nguyên `progressTicks` ở `0` (nếu đầu chu trình) hoặc `effectiveMaxTicks - 1` (nếu cuối chu trình).<br>• **Tiêu thụ `0 Mana/s`**. | • Đèn LED: **Cam Đứng Yên (`#F77F00`)**.<br>• Cảnh báo *"Khay đầu ra đã đầy"* trên GUI.<br>• **Comparator phát mức tối đa `15`.** |
| **6. `OVERHEATED_LOCKOUT`**| `induction_smelter` hoặc `hydraulic_densifier` đạt `heatCycles >= maxSafeCycles` (`20` mặc định, hoặc `45` khi gắn `module_cooling`) mà khay `Coolant` trống. | • Khóa máy trong **`lockoutTicks = 600` (`30.0 giây`)**.<br>• Tiêu thụ `0 Mana/s`, bảo toàn nguyên vẹn nguyên liệu Input/Output.<br>• **Tuyệt đối không phát nổ phá hủy block.**<br>• Nếu người chơi bỏ `1 cryo_coolant_canister` vào khay làm mát: xóa khóa ngay lập tức (`lockoutTicks = 0`, `heatCycles = 0`). | • Đèn LED: **Đỏ Chớp Nhanh (`#E63946`)**.<br>• Xả hạt khói trắng `minecraft:cloud` + tiếng xì hơi áp suất.<br>• **Comparator phát mức `15`.** |
| **7. `DISABLED_BY_REDSTONE`**| Khối máy nhận tín hiệu Redstone High (`power > 0`) từ cần gạt/dây Redstone hoặc lệnh tắt từ `irrigation_controller`. | • Đóng băng giữ nguyên `progressTicks` hiện tại.<br>• **Tiêu thụ `0 Mana/s`**.<br>• Tạm ngắt cả hành vi tự đẩy đồ của `module_automation`. | • Đèn LED: **Tắt / Xám Tối (`#495057`)**.<br>• Nhãn *"Tạm ngưng bởi tín hiệu Redstone"* trên GUI. |
| **8. `ERROR`** | Hai nguyên liệu đặt vào không tạo thành công thức nào, sai cấu trúc đa khối (`3×4×1`), hoặc phát hiện dữ liệu NBT không hợp lệ. | • Dừng máy (`progressTicks = 0`, tiêu thụ `0 Mana/s`).<br>• Giữ nguyên vật phẩm để người chơi lấy ra kiểm tra. | • Đèn LED: **Tím/Đỏ Báo Lỗi (`#9D4EDD`)**.<br>• Hiển thị mã lỗi & hướng dẫn khắc phục trực tiếp trên Tooltip GUI. |

---

### 4.2. Quy Tắc Tự Động Hóa Sided Inventory, Hopper, Comparator & Chống Vòng Lặp/Dupe (`Automation & Anti-Dupe Contract` — `LOCKED`)

#### A. Bảng Ánh Xạ Khe Chứa Theo 6 Mặt Khối (`WorldlyContainer / Sided Inventory Mapping`)

Để hỗ trợ tự động hóa bằng `Hopper`, `Dropper` và `module_automation` một cách minh bạch mà không làm rơi mất phụ gia hay mô-đun nâng cấp:

| Mặt Khối (`Block Direction`) | `induction_smelter` (041) | `hydraulic_densifier` (042) | `alchemical_centrifuge` (043) | `mana_pylon_node` (045) & `beast_stasis_pod` (052) | Quy Tắc Kiểm Tra Hợp Lệ Phía Server (`canPlaceItemThroughFace / canTakeItemThroughFace`) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Mặt Trên (`UP`)** | **Chỉ Nạp (`Insert`):** `Input Slots 0, 1` (Kim loại & Quặng) | **Chỉ Nạp (`Insert`):** `Input Slots 0, 1` (Quặng & Phôi) | **Chỉ Nạp (`Insert`):** `Input Slots 0, 1, 2` (Dược liệu) | **Chỉ Nạp (`Insert`):** `Slot 0` (`stabilized_energy_core` / `beast_capsule_storage`) | Chỉ nhận vật phẩm nằm trong danh sách nguyên liệu hợp lệ của ít nhất 1 Recipe máy đó; **cấm rút (`canTake = false`)**. |
| **2. Bốn Mặt Hông (`NORTH, SOUTH, EAST, WEST`)** | **Chỉ Nạp (`Insert`):** `Slot 2` (`soul_cinder_coal`) & `Slot 3` (`cryo_coolant_canister`) | **Chỉ Nạp (`Insert`):** `Slot 2` (Chất kết dính / `Redstone Block` / `Coolant`) | **Chỉ Nạp (`Insert`):** `Slot 3` (`alchemical_catalyst_solvent` / Bình rỗng) | **Chỉ Nạp (`Insert`):** `Slot 1` (`cryo_coolant_canister` cho `beast_stasis_pod`) | Kiểm tra đúng Item ID phụ trợ tương ứng với khe (`isFuel`, `isCoolant`, `isSolvent`); **cấm rút (`canTake = false`)**. |
| **3. Mặt Dưới (`DOWN`)** | **Chỉ Rút (`Extract`):** `Output Slot 4` + Bình làm mát rỗng | **Chỉ Rút (`Extract`):** `Output Slot 3` | **Chỉ Rút (`Extract`):** `Output Slots 4, 5` (Thành phẩm & Phụ gia tách ra) | **Chỉ Rút (`Extract`):** `beast_capsule_storage` **CHỈ KHI** Linh Thú đã hồi phục `100% HP`. | **Cấm nạp (`canPlace = false`)**. Tuyệt đối không bao giờ cho phép rút từ `Input Slots` hay `Upgrade Module Slots`! |

*(Lưu ý: Các khối `magitech_anvil` [047], `arcana_terminal` [044], `resonance_chamber` [046] và `camouflaged_wall_safe` [107] trả về mảng rỗng `int[0]` cho `getSlotsForFace()` để khóa hoàn toàn tương tác Hopper).*

#### B. Công Thức Tín Hiệu `Redstone Comparator (0–15)` Chuẩn Hóa (`FINAL`)
- **`induction_smelter` (041):** Đo mức nhiệt & cảnh báo quá tải:
  $$\text{Signal} = \begin{cases} 15, & \text{nếu đang ở } \text{OVERHEATED\_LOCKOUT} \text{ hoặc } \text{OUTPUT\_BLOCKED} \\ \min\left(14,\ \left\lfloor 14 \times \frac{\text{heatCycles}}{\text{maxSafeCycles}} \right\rfloor\right), & \text{trong quá trình vận hành bình thường} \end{cases}$$
  *(Giúp người chơi dùng Comparator mức `>= 13` kích hoạt Hopper bơm `cryo_coolant_canister` hoặc ngắt lò tự động trước khi quá nhiệt!).*
- **`hydraulic_densifier` (042) & `alchemical_centrifuge` (043):** Phát mức `15` khi khay Output đầy (`OUTPUT_BLOCKED`), mức `0` khi trống, và `1..14` tỷ lệ thuận với số lượng vật phẩm trong khay Output.
- **`mana_pylon_node` (045):** Phát tín hiệu `0..15` tỷ lệ tuyến tính với lượng Mana hiện có trong bộ đệm `10.000 Mana` ($\lfloor 15 \times \text{storedMana} / 10000 \rfloor$).

#### C. Quy Tắc Chống Vòng Lặp Hopper & Giao Dịch Nguyên Tử Chống Nhân Đôi (`Anti-Loop & Atomic Anti-Dupe Rules`)
1. **Chống Vòng Lặp Tự Đẩy (`Anti-Ping-Pong Loop`):** Khi máy gắn `module_automation` (Item 216) tự động đẩy Output sang khối liền kề:
   - Chỉ thực hiện đẩy tối đa **1 lần mỗi `8 ticks` (`0.4s`)** (tương đương tốc độ Hopper chuẩn Vanilla).
   - Chỉ đẩy từ `Output Slot` của máy nguồn vào mặt `Input` hợp lệ của máy đích hoặc Rương; **cấm đẩy ngược** vào máy vừa gửi vật phẩm sang trong cùng chuỗi tick.
2. **Giao Dịch Nguyên Tử Khi Hoàn Tất Chu Trình, Đập Vỡ Máy Hoặc Unload Chunk (`Atomic Inventory Commit`):**
   - Trong phương thức `serverTick()`, việc trừ nguyên liệu ở `Input Slot` và tạo thành phẩm ở `Output Slot` được thực hiện trong **cùng một khối đồng bộ nguyên tử** sau khi đã gọi `setChanged()`.
   - Khi khối máy bị người chơi đào vỡ (`onRemove`): Server đặt cờ `isBeingRemoved = true` **trước khi** gọi `Containers.dropContents()`, khóa mọi gói tin GUI click (`AbstractContainerMenu.stillValid() == false`) và khóa Hopper trong cùng tick đó, triệt tiêu 100% lỗi vừa đập máy vừa rút đồ trong GUI/Hopper để nhân đôi vật phẩm.

---

## 5. HỆ THỐNG 5 MÔ-ĐUN NÂNG CẤP MÁY MÓC & CÔNG THỨC TÍNH TOÁN (MACHINE UPGRADE MODULES — `LOCKED IMP-015`)

### 5.1. Danh Mục 5 Mô-Đun Nâng Cấp & Đánh Đổi (`PRESERVED`)

Mỗi máy sản xuất thuộc Bộ Ba Magitech (`induction_smelter`, `hydraulic_densifier`, `alchemical_centrifuge`) có đúng **2 Khe Cắm Mô-Đun (`2 Upgrade Module Slots`)**.
- **Quy tắc Lắp đặt:** Mỗi loại mô-đun chỉ được gắn tối đa **1 bản sao trên cùng một máy** (không thể gắn 2 `module_speed` cùng lúc). Mọi mô-đun đều có sự đánh đổi (Trade-off) rõ ràng giữa Tốc độ, Điện năng và Nhiệt độ:

| STT | Module ID (`arcanaworld:`) | Tên Mô-Đun | Máy Tương Thích | Hiệu Ứng Tăng Cường (Benefit) | Chi Phí Đánh Đổi (Trade-off) |
| :-: | :--- | :--- | :--- | :--- | :--- |
| **1** | `module_speed` | **Mô-Đun Gia Tốc Xung Nhịp**<br>*(Speed Module — Item 212)* | Smelter, Densifier, Centrifuge | Tăng **`+25%` tốc độ gia công** (giảm thời gian chu trình từ `1.0x` xuống `0.8x`). | Tăng **`+35%` tiêu thụ Mana/s** và tăng **`+25%` tốc độ tích nhiệt**. |
| **2** | `module_efficiency` | **Mô-Đun Tối Ưu Năng Lượng**<br>*(Efficiency Module — Item 213)* | Smelter, Densifier, Centrifuge | Giảm **`-25%` tiêu thụ Mana/s** trên mỗi chu trình. | Giảm **`-10%` tốc độ gia công**. |
| **3** | `module_capacity` | **Mô-Đun Mở Rộng Buồng Chứa**<br>*(Capacity Module — Item 214)* | Smelter, Densifier, Centrifuge | Tăng **`+100%` dung lượng bộ đệm Mana nội bộ** của máy và cho phép xếp chồng x2 lô hàng chờ. | Giảm **`-5%` tốc độ khởi động chu trình đầu tiên**. |
| **4** | `module_cooling` | **Mô-Đun Tuần Hoàn Hàn Băng**<br>*(Cooling Module — Item 215)* | Smelter, Densifier | Giảm **`-50%` tốc độ tích nhiệt** và nâng ngưỡng ngắt an toàn từ `20` lên **`45 chu trình liên tục`**. | Tăng **`+10%` tiêu thụ Mana/s** để vận hành bơm làm mát. |
| **5** | `module_automation` | **Mô-Đun Điều Phối Tự Động**<br>*(Automation Module — Item 216)* | Smelter, Densifier, Centrifuge | Tự động đẩy thành phẩm sang máy/rương liền kề mà không cần Hopper, tự động ngắt điện khi rương đầy. | Tăng **`+15%` tiêu thụ Mana/s** khi đẩy vật phẩm. |

---

### 5.2. Công Thức Toán Học & Thứ Tự Tính Toán Khi Ghép 2 Mô-Đun (`Module Calculation Order` — `FINAL / STARTING_VALUE`)

Khi người chơi lắp 1 hoặc 2 mô-đun khác loại vào `Upgrade Slots [0, 1]`, Server tính toán lại thông số vận hành của máy theo **thứ tự cộng tuyến tính trong cùng nhóm thuộc tính rồi làm tròn số nguyên (`Math.round`)** dưới đây:

1. **Hệ số Tốc độ Gia công (`SpeedMultiplier`) & Thời gian Chu trình Thực tế (`EffectiveCycleTicks`):**
   $$\text{SpeedMultiplier} = 1.0 + 0.25 \cdot \mathbb{I}_{\text{speed}} - 0.10 \cdot \mathbb{I}_{\text{efficiency}} - 0.05 \cdot \mathbb{I}_{\text{capacity, first\_cycle}}$$
   $$\text{EffectiveCycleTicks} = \max\left(20,\ \text{round}\left(\frac{\text{BaseCycleTicks}}{\text{SpeedMultiplier}}\right)\right)$$
   *(Giới hạn sàn an toàn: không máy nào có chu trình ngắn hơn `20 ticks` = `1.0s`).*

2. **Mức Tiêu thụ Năng lượng Thực tế (`EffectiveManaPerSecond`):**
   $$\text{ManaCostMultiplier} = 1.0 + 0.35 \cdot \mathbb{I}_{\text{speed}} - 0.25 \cdot \mathbb{I}_{\text{efficiency}} + 0.10 \cdot \mathbb{I}_{\text{cooling}} + 0.15 \cdot \mathbb{I}_{\text{automation}}$$
   $$\text{EffectiveManaPerSecond} = \text{BaseManaPerSecond} \times \max(0.50,\ \text{ManaCostMultiplier})$$

3. **Tốc độ Tích Nhiệt Mỗi Chu Trình (`EffectiveHeatPerCycle`) & Ngưỡng Chu Trình An Toàn (`MaxSafeCycles`):**
   $$\text{EffectiveHeatPerCycle} = 1.0 \times (1.0 + 0.25 \cdot \mathbb{I}_{\text{speed}}) \times (1.0 - 0.50 \cdot \mathbb{I}_{\text{cooling}})$$
   $$\text{MaxSafeCycles} = \begin{cases} 45, & \text{nếu } \mathbb{I}_{\text{cooling}} = 1 \\ 20, & \text{nếu } \mathbb{I}_{\text{cooling}} = 0 \end{cases}$$

#### Bảng Tra Cứu Nhanh Các Tổ Hợp 2 Mô-Đun Phổ Biến Trên `induction_smelter` (`Base: 160 ticks, 20 Mana/s, 20 Cycles`)

| Tổ Hợp 2 Mô-Đun Lắp Đặt | `SpeedMultiplier` | Chu Trình Thực Tế (`EffectiveCycleTicks`) | Tiêu Thụ Điện (`EffectiveMana/s`) | Ngưỡng Chu Trình Liên Tục Trước Khi Ngắt | Định Hướng Sử Dụng Tại Xưởng |
| :--- | :---: | :---: | :---: | :---: | :--- |
| **Không gắn Mô-đun (Cơ bản)** | `1.00x` | `160 ticks` (`8.0s`) | `20.0 Mana/s` | `20 chu trình` | Khởi đầu tiêu chuẩn ở Mid Game. |
| **`Speed` + `Cooling`** | `1.25x` | **`128 ticks` (`6.4s`)** | `29.0 Mana/s` (`+45%`) | **`45 chu trình`** *(Tích nhiệt `0.625/mẻ`)* | Luyện kim tốc độ cao, chạy mẻ lớn không lo ngắt nhiệt. |
| **`Speed` + `Efficiency`** | `1.15x` | **`139 ticks` (`6.95s`)** | `22.0 Mana/s` (`+10%`) | `16 chu trình` *(Tích nhiệt `1.25/mẻ`)* | Tăng tốc vừa phải và giữ mức tiêu thụ điện cân bằng. |
| **`Efficiency` + `Automation`**| `0.90x` | `178 ticks` (`8.9s`) | **`18.0 Mana/s` (`-10%`)**| `20 chu trình` | Dây chuyền tự động chạy nền tiết kiệm điện năng Pylon. |
| **`Capacity` + `Automation`** | `0.95x` *(mẻ đầu)* | `168 ticks` (mẻ đầu) $\rightarrow$ `160t` | `23.0 Mana/s` (`+15%`) | `20 chu trình` *(Bộ đệm `3.200 Mana`)* | Xử lý lô hàng lớn kết nối trực tiếp vào kho chứa. |

---

## 6. TIÊU CHÍ NGHIỆM THU & MA TRẬN KIỂM THỬ MÁY MÓC (MACHINE ACCEPTANCE CRITERIA & TEST MATRIX — `MC-TEST-01` ĐẾN `MC-TEST-08`)

| Mã Test | Kịch Bản Kiểm Thử (Test Case) | Hành Vi Kỳ Vọng Phía Server (Expected Behavior) | Phân Loại Kiểm Chứng |
| :--- | :--- | :--- | :---: |
| **`MC-TEST-01`** | **Mất nguồn điện giữa chu trình (Power Loss Mid-Cycle):** Đang nung phôi trong `induction_smelter` ở tick `100/160` thì `mana_pylon_node` hết Mana hoặc bị đập vỡ. | Máy chuyển sang `PAUSED_NO_POWER`, giảm dần tiến độ lùi `2 ticks` mỗi tick mất điện, **tuyệt đối không làm biến mất nguyên liệu Input** và không sinh ra Output lỗi. Buff OOC Regen của Pylon trên người chơi tắt ngay lập tức. | `GAME_TEST` |
| **`MC-TEST-02`** | **Đầy khay đầu ra (Full Output Slot):** Khay Output đã đạt `64/64` vật phẩm hoặc khác loại vật phẩm với công thức đang chạy. | Máy chuyển sang `OUTPUT_BLOCKED`, khóa không cho bắt đầu chu trình mới, tiêu thụ `0 Mana/s`, phát tín hiệu Comparator mức `15`. | `GAME_TEST` |
| **`MC-TEST-03`** | **Quá nhiệt lò luyện (Smelter Overheat Safety):** Cho `induction_smelter` chạy liên tục 21 chu trình không có `cryo_coolant_canister` và không gắn `module_cooling`. | Ở cuối chu trình thứ 20, lò chuyển sang trạng thái `OVERHEATED_LOCKOUT` trong `30.0s` (`600 ticks`), xả hạt khói trắng, không nhận chu trình mới nhưng **không gây nổ phá hủy block căn cứ**. | `GAME_TEST` |
| **`MC-TEST-04`** | **Đặt chồng lấn nhiều Pylon / Beacon / Mat / Sprinkler (Overlap Non-Stacking):** Đặt 3 `mana_pylon_node`, 2 `gathering_qi_beacon`, 2 `cultivation_meditation_mat` + 3 `qi_gathering_incense` và 4 `magitech_sprinkler` chồng bán kính lên nhau. | Người chơi chỉ nhận tối đa `+100%` OOC Regen từ 1 Pylon hoặc `+150%` khi ngồi 1 Mat + 1 Incense (chạm trần toàn cục `+150%`), chỉ giảm `-20%` Mana tập luyện ngoài giao tranh từ 1 Beacon, và cây trồng chỉ nhận tối đa 1 lần kích thích mỗi `100 ticks`. | `GAME_TEST` / `STATIC_CHECK` |
| **`MC-TEST-05`** | **Kiểm tra hiệu năng & Thứ tự ưu tiên `magitech_sprinkler` (TPS & Priority Audit):** Đặt 20 `magitech_sprinkler` hoạt động cùng lúc trên ruộng có 40 cây tuổi `Age 0..6`. | Giá trị gamerule `randomTickSpeed` giữ nguyên mặc định (`3`). Mỗi vòi phun chỉ xử lý tối đa 16 cây chưa chín mỗi `100 ticks` theo đúng thứ tự **ưu tiên `Age` thấp nhất trước**, tổng thời gian xử lý Server `< 0.15ms/tick`. | `GAME_TEST` |
| **`MC-TEST-06`** | **Tải Chunk và Khởi động lại Server (Chunk Unload/Reload):** Thoát thế giới hoặc đi xa khỏi chunk khi máy đang chạy ở tick `80/160` và phôi đang ở nhiệt độ `1350°C`. | Khi tải lại chunk, dữ liệu NBT của `BlockEntity` và `DataComponent` bảo toàn nguyên vẹn tiến trình `80/160` và nhiệt độ hợp lệ, không bị kẹt trạng thái hoặc nhân đôi vật phẩm. | `GAME_TEST` |
| **`MC-TEST-07`** | **Kiểm tra Sided Inventory, Hopper Loop & Chống Dupe khi đập máy:** Gắn Hopper vào cả 6 mặt của `induction_smelter` (có gắn `module_automation`); đồng thời cho 2 người chơi vừa mở GUI rút đồ vừa đập vỡ máy ở tick `159/160`. | Hopper mặt trên chỉ nạp Input, mặt hông chỉ nạp Fuel/Coolant, mặt dưới chỉ rút Output (không rút nhầm Input hay Module). Khi máy bị đập vỡ, `isBeingRemoved` khóa GUI/Hopper nguyên tử trước khi thả đồ, chống 100% lỗi nhân đôi vật phẩm. | `MULTIPLAYER_TEST` |
| **`MC-TEST-08`** | **Kiểm tra Hủy thiền định & Anti-AFK trên `cultivation_meditation_mat`:** Người chơi ngồi thiền liên tục 12 phút; ở phút thứ 3 thử bị quái đánh hoặc bấm di chuyển. | Khi bị đánh hoặc di chuyển ở phút thứ 3, trạng thái ngồi thiền hủy ngay lập tức ở tick đó. Nếu ngồi yên ngoài giao tranh quá 5 phút, hiệu suất giảm còn `50%`, và sau 10 phút giảm về `0%`. | `GAME_TEST` |

---

## 7. LIÊN KẾT PHỤ THUỘC CHÉO (CROSS-DOCUMENT DEPENDENCIES)

- **Quy tắc Anti-AFK, Trần Giảm Chi Phí Mana `40%` & Trần OOC Regen `+150%`:** Tham chiếu `./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md`.
- **Quy trình Rèn Nhiệt Độ, Máy trạng thái `magitech_anvil` & 38 Phụ gia Enchant:** Tham chiếu `./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md`.
- **Danh mục 216 Vật phẩm, Bản vẽ chế tạo máy (`blueprint_*`), Linh kiện & 5 Mô-đun nâng cấp:** Tham chiếu `./05_MATERIALS_AND_ITEM_CATALOG.md`.
- **Công trình đặt máy móc tự nhiên (Hunter HQ, Awakening Institute, Research Station):** Tham chiếu `./07_STRUCTURES_AND_WORLDGEN.md`.

---

## 8. NHẬT KÝ THAY ĐỔI (CHANGE LOG)
- **v2.0.0:** Hợp nhất chức năng Thức tỉnh bổ sung và Thanh tẩy hệ phụ vào cùng khối `arcanaworld:resonance_chamber`; khôi phục công thức ép `stabilized_energy_core` tại `hydraulic_densifier`; bổ sung đầy đủ thông số Redstone, Hopper và Server Validation cho cả 19 khối.
- **v2.1.0 (`IMP-013`, `IMP-014`, `IMP-015`):**
  - Tách biệt 2 bán kính của `mana_pylon_node`: Bán kính cấp điện máy móc (`24.0 blocks`) và Bán kính hồi Mana ngoài giao tranh cho người chơi (`16.0 blocks`), khóa cộng dồn và cấm tự động chunk-load.
  - Khóa hiệu ứng `-20%` chi phí Mana của `gathering_qi_beacon` chỉ áp dụng cho luyện tập Ngoài Giao Tranh tại căn cứ và chịu trần toàn cục `40%`.
  - Thiết kế lại `magitech_sprinkler` sử dụng cơ chế lịch trình tăng trưởng cục bộ (tối đa 16 cây chưa chín / chu kỳ `100 ticks`), tuyệt đối không can thiệp `randomTickSpeed` toàn cục.
  - Bổ sung đặc tả **5 Mô-Đun Nâng Cấp Máy Móc** (`Speed`, `Efficiency`, `Capacity`, `Cooling`, `Automation`) kèm giới hạn 2 khe cắm và bảng Ma trận Kiểm thử Máy móc (`MC-TEST-01`..`06`).
- **v2.2.0 (`IMPLEMENTATION READY BASELINE`):**
  - Tách bạch rõ 3 trạng thái tài liệu: `Design Status: LOCKED`, `Parameter Status: FINAL / STARTING_VALUE` và `Implementation Status: SPEC_READY`.
  - Bổ sung **Bảng Schema Chuẩn Hóa Cho Toàn Bộ 19 Khối Chức Năng & Máy Móc (`Master 19-Block Technical Schema Table`)** với đầy đủ Item №, Block ID, Kiểu kiến trúc, Slots, Mana/s, Chu trình, Bộ đệm, Redstone/Comparator, Hopper và lưu trữ NBT khi Chunk Unload.
  - Bổ sung **Máy Trạng Thái 8 Bước (`8-State Machine FSM`)**: `IDLE`, `RUNNING`, `PAUSED_NO_POWER`, `PAUSED_NO_INPUT`, `OUTPUT_BLOCKED`, `OVERHEATED_LOCKOUT`, `DISABLED_BY_REDSTONE`, `ERROR` kèm sơ đồ Mermaid và bảng tín hiệu phản hồi.
  - Đặc tả chi tiết **Quy Tắc Tự Động Hóa Sided Inventory (6 mặt), Công thức Comparator `0–15`, Chống vòng lặp Hopper và Giao dịch nguyên tử chống nhân đôi vật phẩm**.
  - Bổ sung **Công thức Toán học & Thứ tự tính toán của 5 Mô-đun Nâng cấp Máy** cùng bảng tra cứu các tổ hợp 2 mô-đun phổ biến.
  - Làm rõ toàn bộ trường hợp biên của `mana_pylon_node` (hình học 3D, qua ranh giới Chunk, khi Pylon bị phá), `cultivation_meditation_mat` & `qi_gathering_incense` (hủy tức thì khi di chuyển/nhận sát thương, mốc giảm dần Anti-AFK 5/10 phút), và `magitech_sprinkler` (thuật toán ưu tiên cây có tỷ lệ `Age/MaxAge` thấp nhất trước trong tối đa 16 cây hợp lệ).

