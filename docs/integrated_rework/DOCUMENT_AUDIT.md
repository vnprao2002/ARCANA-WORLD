# ARCANA WORLD — BÁO CÁO KIỂM TOÁN TÀI LIỆU, PHÂN LOẠI LỖI & THEO DÕI KHẮC PHỤC (DOCUMENT_AUDIT)

> **OAD-R2-02 / Remake precedence — 2026-12-15:** Last Stand chỉ là shield sau nonfatal threshold crossing. Fatal chain: **Light → Phoenix → Vanilla Totem → Death**. Mô tả cũ có Last Stand trong chuỗi chí tử đã bị thay thế. Với remake, dùng TC-05 schema221/world mới và TC-04 protocol1; schema220/alias migration cũ chỉ là reference. Authority hiện hành: `docs/DEVELOPMENT_ROADMAP.md` và SSOT chuyên ngành; không khôi phục hợp đồng Remake đã xóa. Không coi báo cáo DOC/STATIC lịch sử là runtime acceptance.

## R1A — Owner Approved, 2026-12-15

Owner đã duyệt `OAD-R1A-01`..`08` trong `DESIGN_DECISION_LOG.md`; các quyết định này supersede những đoạn cũ trái nội dung tương ứng, kể cả đoạn đang mang nhãn LOCKED. Tham chiếu catalog bằng registry ID; số thứ tự chỉ phục vụ tra cứu. Đây là phê duyệt thiết kế/phạm vi, chưa phải runtime validation.

Phoenix30%/1bùa/ICDriêng900s; collar5blocks/15HPphút/nonstack; insurance500₳ (STARTING_VALUE), atomic once; dual-beastLv100/khác vai trò/1.35x; arenaALIVE/DOWNED/DEAD/OBSERVER với1revive3.5s/35%mana/40%HP; lifesaving3nguồn/200ticks grace/ICDriêng; LastStand shield riêng theo OAD-R2-02; taming2.5s/1.5s; phát triển world mới, giữ saves/aliases. Các policy phụ chưa duyệt vẫn TBD và không được mã hóa thành mặc định ẩn. Chi tiết và phạm vi chặn xem `docs/remake/TECHNICAL_CONTRACT.md` từ repository root.
**Phiên bản tài liệu:** 2.2.0 — Comprehensive Document & Static Audit Report (`IMP-001`..`IMP-020` + `A-01`..`A-10`)  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Trạng thái Thiết kế (Design Status):** `LOCKED`  
**Trạng thái Kiểm chứng (Validation Status):** `DOC_VALIDATED` · `STATIC_VALIDATED` *(Lưu ý: Kiểm toán tài liệu không thay thế cho `RUNTIME_VALIDATED` trong game)*

---

## 1. PHƯƠNG PHÁP LUẬN KIỂM TOÁN & PHÂN LOẠI LỖI (AUDIT METHODOLOGY & TAXONOMY)

Báo cáo kiểm toán này tuân thủ nguyên tắc: **Sự trùng khớp giữa hai văn bản không đồng nghĩa với việc cơ chế đã chạy đúng trong game**. Do đó, mọi phát hiện kiểm toán được phân thành 7 nhóm lỗi kỹ thuật chuẩn và theo dõi qua 5 trạng thái vòng đời:

### 1.1. Bảy Mã Phân Loại Lỗi Kiểm Toán (Audit Error Categories)
| Mã Phân Loại | Ý Nghĩa Kỹ Thuật |
| :--- | :--- |
| **`CONTRADICTION`** | Hai hoặc nhiều file ghi thông số, số lượng, dải độ cao hoặc thời gian hồi khác nhau cho cùng một cơ chế. |
| **`MISSING_SPEC`** | Cơ chế đã có ý tưởng nhưng thiếu công thức toán học, máy trạng thái (State Machine) hoặc trường hợp biên (chết, relog, chunk unload). |
| **`ORPHAN_ID`** | Một ID được tham chiếu trong công thức/cấu trúc nhưng chưa được định nghĩa trong bảng Registry SSOT, hoặc bị khuyết số thứ tự. |
| **`UNUSED_CONTENT`** | Một vật phẩm/nguyên liệu có nguồn rơi nhưng không có nơi tiêu thụ trong vòng lặp gameplay. |
| **`IMPLEMENTATION_RISK`**| Cách mô tả có nguy cơ gây lỗi Runtime trên Fabric 1.21.1 (ví dụ: trùng RegistryKey giữa Dimension và Biome, sửa gamerule toàn cục, thiếu tính nguyên tử). |
| **`BALANCE_RISK`** | Nhiều nguồn cộng dồn không có trần (`Unbounded Stacking`), tạo sát thương lệch cấp số nhân hoặc vô hiệu hóa độ bền `100%`. |
| **`UNVERIFIED_CLAIM`** | Tài liệu ghi `PASS` hoặc `100% CONFIRMED` cho các hạng mục thực chất mới chỉ được đặc tả trên giấy hoặc vẫn còn mục `TBD`. |

### 1.2. Năm Trạng Thái Theo Dõi Khắc Phục (Issue Tracking Lifecycle)
- **`OPEN`:** Đã phát hiện nhưng chưa sửa.
- **`IN_PROGRESS`:** Đang cập nhật vào file SSOT và các file phụ thuộc.
- **`RESOLVED`:** Đã sửa xong trên văn bản đặc tả.
- **`VERIFIED`:** Đã chạy công cụ kiểm tra chéo tự động (`./scripts/validate_docs.py`) xác nhận hết lỗi trên toàn bộ 16 file.
- **`DEFERRED`:** Đã cô lập an toàn vào cổng quyết định (`Decision Gate TBD`) chờ chủ dự án chốt ở Phase tương ứng.

---

## 2. BẢNG THEO DÕI & XÁC MINH 10 VẤN ĐỀ ƯU TIÊN CAO P0 (`AUD-P0-A01` ĐẾN `AUD-P0-A10`)

Toàn bộ 10 vấn đề P0 phát hiện trong đợt rà soát độc lập (`ARCANA_WORLD_FULL_DOCUMENT_REVIEW_AND_RECOMMENDATIONS.md`) đã được xử lý triệt để và xác minh tự động ở bản `v2.2.0`:

| Mã Phát Hiện | Phân Loại & Mức Độ | File & Vị Trí Bị Ảnh Hưởng Ở Bản `v2.1.0` | Mô Tả Vấn Đề & Bằng Chứng Lệch | Nguồn SSOT Đối Chiếu | Hành Động Khắc Phục Đã Thực Thi Ở Bản `v2.2.0` | Trạng Thái & Người Xử Lý |
| :--- | :---: | :--- | :--- | :--- | :--- | :---: |
| **`AUD-P0-A01`**<br>*(A-01)* | `CONTRADICTION`<br>**HIGH** | `02` (Mục 7), `03` (Mục 7), `SYSTEM_ARCHITECTURE` (Mục 1, 2), `DESIGN_DECISION_LOG` (`IMP-008`) | File `04` và `00` ghi **28 vũ khí** (19 gốc + 9 mới), nhưng `SYSTEM_ARCHITECTURE`, `DESIGN_DECISION_LOG`, `02`, `03` vẫn còn dòng ghi "27 vũ khí (19 + 8)". | [04_WEAPONS_TOOLS...](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md) (Mục 3.2 & 3.3: Items `109`–`127` + `195`–`203` = 28) | Đồng bộ chính xác con số **28 Vũ khí thuộc 10 Archetypes** (19 gốc + 9 mở rộng) trên toàn bộ 16 file. | **`VERIFIED`**<br>*(Static Check Pass)* |
| **`AUD-P0-A02`**<br>*(A-02)* | `CONTRADICTION`<br>**HIGH** | `SYSTEM_ARCHITECTURE` (Mục 2, dòng 74) | `SYSTEM_ARCHITECTURE` còn ghi tên feature cũ `exposed_ember_vein (Y = 50..90)`, không khớp với `ore_ember_barrens_exposed (Y = -16..+40)` ở File `05`, `07`, `10`. | [05_MATERIALS_AND_ITEM...](./05_MATERIALS_AND_ITEM_CATALOG.md) (Mục 2) & [10_BIOMES...](./10_BIOMES_CATALOG.md) | Sửa `SYSTEM_ARCHITECTURE.md` khớp 100% với File `05`: **`arcanaworld:ore_ember_deep` ($Y = -64 \rightarrow -16$)** và **`arcanaworld:ore_ember_barrens_exposed` ($Y = -16 \rightarrow +40$)**. | **`VERIFIED`**<br>*(Static Check Pass)* |
| **`AUD-P0-A03`**<br>*(A-03)* | `CONTRADICTION`<br>**HIGH** | `02` (Mục 4.3), `05` (Item 155), `DOCUMENT_VALIDATION_REPORT` (Phase 5) | File `02` ghi cửa sổ bão hòa `30.0s` (viên 1–2 `100%`, viên 3+ `50%`), trong khi File `05` và `VALIDATE` ghi "viên thứ 2 trong `15.0s` giảm `50%`". Ngoài ra `VALIDATE` dòng 25 còn sót tên cũ `water_lifesaving_tide`. | [02_CORE_SYSTEMS...](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md) (Mục 4.3 & Mục 6.3) | Chuẩn hóa duy nhất quy tắc cửa sổ **`30.0s` (`600 ticks`, `CD: 6.0s`)**: Viên 1–2 = `100%` (`60 Mana`), Viên 3–4 = `50%` (`30 Mana`), Viên 5+ = `25%` (`15 Mana`) kèm bảng ví dụ 1–5 viên; đồng bộ chuỗi cứu mạng 3 nguồn (`light_last_bastion` ưu tiên 1) trên mọi báo cáo. | **`VERIFIED`**<br>*(Static Check Pass)* |
| **`AUD-P0-A04`**<br>*(A-04)* | `CONTRADICTION`<br>**MEDIUM** | `03` (Mục 4), `DOCUMENT_AUDIT` (`IMP-003`), `DOCUMENT_VALIDATION_REPORT` (Mục 1.02) | File `03` và `11` quy định Cooldown đổi Stance là **`6.0s–8.0s`** (`6s`, `8s`, `6s`, `7s`), nhưng `AUDIT` và `VALIDATE` lại tóm tắt nhầm là `CD: 4–6s`. | [03_MAGIC_SCHOOLS...](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md) (Mục 4: STT 08, 11, 12, 14) | Sửa toàn bộ bảng tóm tắt tại `AUDIT`, `VALIDATE`, `00`, `ARCH`, `DECISION` thành **`CD: 6.0s–8.0s`** (`metal` `6s`, `sound` `6s`, `gravity` `7s`, `shadow` `8s`). | **`VERIFIED`**<br>*(Static Check Pass)* |
| **`AUD-P0-A05`**<br>*(A-05)* | `CONTRADICTION`<br>**LOW** | `08`, `09`, `11`, `SYSTEM_ARCHITECTURE`, `DESIGN_DECISION_LOG`, `VALIDATE` | Còn dùng lẫn thuật ngữ `Pet` / `Two-Pet Mode` trong tiêu đề và bảng kiểm thử bên cạnh `Linh Thú`. | [00_MASTER_INDEX.md](./00_MASTER_INDEX.md) (Mục 4 — Glossary chuẩn) | Chuẩn hóa toàn bộ văn bản và tiêu đề người dùng thành **`Linh Thú` (`Spirit Beast`)** và **`Chế Độ Song Thú` (`Dual Spirit Beast Mode`)**; chỉ bảo lưu tiền tố mã test `PET-TEST-*` để tương thích tham chiếu. | **`VERIFIED`**<br>*(Static Check Pass)* |
| **`AUD-P0-A06`**<br>*(A-06)* | `UNVERIFIED_CLAIM`<br>**HIGH** | `DOCUMENT_VALIDATION_REPORT`, `DOCUMENT_AUDIT`, `00_MASTER_INDEX` | Ghi `PASS` cho 16 tiêu chí và 8 Phase mà chưa tách biệt giữa kiểm tra tài liệu (`DOC_VALIDATED`) với kiểm thử thực thi trong game (`RUNTIME_VALIDATED`). | [00_MASTER_INDEX.md](./00_MASTER_INDEX.md) (Mục 1.3) & [DOCUMENT_VALIDATION_REPORT.md](./DOCUMENT_VALIDATION_REPORT.md) | Thiết lập **5 Tầng Kiểm Chứng Độc Lập**: `DOC_VALIDATED` (`PASS`), `STATIC_VALIDATED` (`PASS`), `BUILD_VALIDATED` (`PENDING`), `RUNTIME_VALIDATED` (`PENDING`), `MULTIPLAYER_VALIDATED` (`PENDING`). | **`VERIFIED`**<br>*(Governance Rule Applied)* |
| **`AUD-P0-A07`**<br>*(A-07)* | `UNVERIFIED_CLAIM`<br>**MEDIUM** | Toàn bộ 16 file (Header trạng thái) | Gắn nhãn chung `CONFIRMED & LOCKED` cho cả file trong khi bên trong có các thông số `STARTING_VALUE` và `TBD`. | [00_MASTER_INDEX.md](./00_MASTER_INDEX.md) (Mục 1.1 & 1.2) | Tách phần đầu của cả 16 file thành 3 dòng trạng thái tường minh: `Design Status`, `Parameter Status` (`FINAL / STARTING_VALUE / TBD`) và `Implementation Status` (`SPEC_READY`). | **`VERIFIED`**<br>*(Static Check Pass)* |
| **`AUD-P0-A08`**<br>*(A-08)* | `IMPLEMENTATION_RISK`<br>**MEDIUM** | `00_MASTER_INDEX.md`, `DOCUMENT_AUDIT.md` | Sử dụng đường dẫn tuyệt đối ổ đĩa cục bộ `file:///` chỉ mở được trên một máy. | Quy chuẩn Markdown đa nền tảng | Thay thế 100% liên kết tuyệt đối bằng đường dẫn tương đối trong repo (`./01_GAME_LORE...`, `../archive_old_docs/...`). | **`VERIFIED`**<br>*(0 hardcoded paths left)* |
| **`AUD-P0-A09`**<br>*(A-09)* | `CONTRADICTION`<br>**MEDIUM** | `SYSTEM_ARCHITECTURE.md` (Mục 2, dòng 69), `02` (Mục 7) | Còn ghi tổng vật phẩm là `194+ Vật phẩm` thay vì con số chuẩn `216 Vật phẩm` của File `05`. | [05_MATERIALS_AND_ITEM...](./05_MATERIALS_AND_ITEM_CATALOG.md) (`001`–`216`) | Đồng bộ mọi nơi tham chiếu tổng số vật phẩm thành **`216 Vật phẩm Quy chuẩn (`001`–`216`)`**. | **`VERIFIED`**<br>*(Static Check Pass)* |
| **`AUD-P0-A10`**<br>*(A-10)* | `MISSING_SPEC`<br>**HIGH** | Toàn bộ dự án | Chưa có bộ JSON Schema và script kiểm tra tự động để bắt lỗi trùng/khuyết ID, lệch số lượng và hỏng liên kết. | [00_MASTER_INDEX.md](./00_MASTER_INDEX.md) (Mục 6 — Phase 1 Gate) | Tạo bộ JSON Schema tại `.../schemas/*.schema.json` và công cụ kiểm chứng tự động `../scripts/validate_docs.py`. | **`VERIFIED`**<br>*(Script Executed & Passed)* |

---

## 3. BẢNG KIỂM TOÁN 20 QUYẾT ĐỊNH CẢI TIẾN GỐC (`AUD-IMP-001` ĐẾN `AUD-IMP-020`)

Bảng dưới đây đối chiếu lịch sử khắc phục từ bản `v2.0.0` lên `v2.2.0` theo đúng 20 yêu cầu của [11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md](./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md):

| Mã Kiểm Toán | Phân Loại Lỗi Gốc (`v2.0.0`) | Phát Hiện Kiểm Toán Ở Bản Cũ (`v2.0.0`) | Giải Pháp Đã Khóa & Xác Minh Ở Bản `v2.2.0` | File SSOT Đích | Trạng Thái |
| :--- | :---: | :--- | :--- | :--- | :---: |
| **`AUD-IMP-001`** | `BALANCE_RISK` | Cả 17 hệ bị ép dùng chung 1 khuôn mẫu `Triggered Passive`. | Phân bổ 17 hệ vào **4 Kiến trúc Nội tại (`Type A, B, C, D`)** với vòng đời 5 trạng thái trên Server. | [03](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md), [ARCH](./SYSTEM_ARCHITECTURE.md) | **`VERIFIED`** |
| **`AUD-IMP-002`** | `MISSING_SPEC` | Thiếu nhóm Nội tại luôn hoạt động (`Always Active`). | Thiết lập **Type A — Always Active** cho 4 hệ: `fire`, `wind`, `poison`, `spatial`. | [03](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md) | **`VERIFIED`** |
| **`AUD-IMP-003`** | `CONTRADICTION` | Bản v1.0 đổi cả 4 skill khi bấm `V`; bản v2.0 xóa hoàn toàn Stance. | Thiết lập **Type B — Manual Stance** cho 4 hệ: `metal` (`6s`), `shadow` (`8s`), `sound` (`6s`), `gravity` (`7s`), tốn `0 Mana`, giữ nguyên 4 Active Skills. | [02](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md), [03](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md) | **`VERIFIED`** |
| **`AUD-IMP-004`** | `MISSING_SPEC` | Chưa tách biệt nhóm Phản ứng điều kiện và nhóm Tích tầng. | Thiết lập **Type C — Conditional Reaction** (`water`, `earth`, `plant`, `ice`, `light`, `blood`) và **Type D — Accumulation** (`lightning`, `chrono`, `chaos`). | [03](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md) | **`VERIFIED`** |
| **`AUD-IMP-005`** | `BALANCE_RISK` | Cho phép nhánh Mastery Utility giảm `15% ICD` của Nội tại. | **Cấm tuyệt đối Mastery giảm `ICD` của Nội tại hoặc cơ chế cứu mạng.** | [02](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md), [03](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md) | **`VERIFIED`** |
| **`AUD-IMP-006`** | `BALANCE_RISK` | Dùng hệ số Tier (`1.0x..3.8x`) nhân thẳng vào sát thương kỹ năng gây lệch `3.8x` DPS. | **Bãi bỏ hoàn toàn Tier Multiplier trong công thức sát thương**; chuẩn hóa theo Vai trò (`Role`). | [03](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md), [ARCH](./SYSTEM_ARCHITECTURE.md) | **`VERIFIED`** |
| **`AUD-IMP-007`** | `CONTRADICTION` | Tiêu đề ghi 16 vũ khí nhưng bảng có 19 vũ khí. | Bảo toàn đủ **19 vũ khí gốc** (Items `109`–`127`) và sửa toàn bộ số đếm. | [04](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md), [05](./05_MATERIALS_AND_ITEM_CATALOG.md) | **`VERIFIED`** |
| **`AUD-IMP-008`** | `MISSING_SPEC` | Kho vũ khí thiếu đại diện tầm trung/xa và thông số Reach/Reload/Counterplay. | Mở rộng thêm 9 vũ khí mới (Items `195`–`203`), chốt tổng **28 Vũ khí thuộc 10 Archetypes** kèm bảng Combat Profile đầy đủ. | [04](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md), [05](./05_MATERIALS_AND_ITEM_CATALOG.md) | **`VERIFIED`** |
| **`AUD-IMP-009`** | `IMPLEMENTATION_RISK`| Mới có 9 công cụ, thiếu giới hạn block và kiểm tra quyền Claim. | Mở rộng lên **17 Công cụ sinh tồn** (thêm Items `204`–`211`), khóa giới hạn `9–32 blocks/lần` và kiểm tra Claim/BlockEntity. | [04](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md), [05](./05_MATERIALS_AND_ITEM_CATALOG.md) | **`VERIFIED`** |
| **`AUD-IMP-010`** | `CONTRADICTION` | Chưa làm rõ quan hệ giữa bàn Phù phép Vanilla và Đe Thủy Lực Magitech. | Chuẩn hóa **Hybrid Enchanting**: giữ nguyên Vanilla Enchanting Table và dùng `magitech_anvil` cho 38 Phụ gia Magitech. | [04](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md), [06](./06_BLOCKS_AND_MAGITECH_MACHINES.md) | **`VERIFIED`** |
| **`AUD-IMP-011`** | `BALANCE_RISK` | Mới có 13 phụ gia Enchant, thiếu ma trận tương thích và loại trừ. | Mở rộng lên **38 Phụ Gia Magitech thuộc 7 Nhóm** kèm **Compatibility & Mutually Exclusive Matrix**. | [04](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md) | **`VERIFIED`** |
| **`AUD-IMP-012`** | `BALANCE_RISK` | `synthetic_dragon_leather` cấp `100% Unbreakable` làm vô hiệu hóa kinh tế sửa đồ. | Thay thế `100% Unbreakable` bằng **`eternal_temper` (`60%` giữ độ bền, trần tối đa `75%`, hỏng về `1 Durability`)**. | [04](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md), [05](./05_MATERIALS_AND_ITEM_CATALOG.md) | **`VERIFIED`** |
| **`AUD-IMP-013`** | `BALANCE_RISK` | Cộng dồn giảm chi phí Mana không có trần; spam viên nén Mana liên tục. | Khóa **Global Mana Cost Reduction Cap = `40%`**, **OOC Regen Cap = `+150%`** và quy tắc bão hòa `instant_mana_capsule` cửa sổ **`30.0s`**. | [02](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md), [05](./05_MATERIALS_AND_ITEM_CATALOG.md) | **`VERIFIED`** |
| **`AUD-IMP-014`** | `BALANCE_RISK` | Chưa tách bán kính Pylon; `gathering_qi_beacon` có thể lạm dụng trong giao tranh. | Tách `mana_pylon_node` (`24.0m` máy / `16.0m` OOC người chơi), cấm cộng dồn khối cùng loại, khóa `gathering_qi_beacon` chỉ hoạt động ở OOC. | [02](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md), [06](./06_BLOCKS_AND_MAGITECH_MACHINES.md) | **`VERIFIED`** |
| **`AUD-IMP-015`** | `IMPLEMENTATION_RISK`| `magitech_sprinkler` mô tả sửa `randomTickSpeed`; máy móc thiếu khe mô-đun. | Chuyển `magitech_sprinkler` sang lịch trình cục bộ (`16 cây/100 ticks`); bổ sung **5 Mô-đun nâng cấp máy** (Items `212`–`216`). | [05](./05_MATERIALS_AND_ITEM_CATALOG.md), [06](./06_BLOCKS_AND_MAGITECH_MACHINES.md) | **`VERIFIED`** |
| **`AUD-IMP-016`** | `BALANCE_RISK` | Linh Thú cộng dồn chỉ số từ cả Tiến hóa, Nghề và Trang bị; vòng cổ hồi máu quá cao. | Tách 3 trụ cột Linh Thú (Tiến hóa `+20% HP / +15% Dmg`; Nghề chỉ tăng tiện ích chăm sóc/hồi sinh); khóa `healing_totem_collar` ở **`15 HP/phút`**. | [08](./08_ENTITIES_MOBS_AND_BEAST_TAMING.md), [09](./09_PROFESSIONS_AND_SKILL_TREES.md) | **`VERIFIED`** |
| **`AUD-IMP-017`** | `BALANCE_RISK` | Gọi 2 Linh Thú `100%` sức mạnh; Perk nghề làm phình khe Enchant và đồ rơi Boss. | Khóa **Chế Độ Song Thú ở Ngân sách chung `1.35x` (`67.5%` mỗi thú khác vai trò)**; kiểm toán lại 4 Perk nghề. | [08](./08_ENTITIES_MOBS_AND_BEAST_TAMING.md), [09](./09_PROFESSIONS_AND_SKILL_TREES.md) | **`VERIFIED`** |
| **`AUD-IMP-018`** | `IMPLEMENTATION_RISK`| Trùng ID giữa Dimension và Biome Đấu trường; lệch dải $Y$ của `ember_ore`. | Tách `arcanaworld:rift_arena` (Dim) và `arcanaworld:rift_arena_biome` (Biome); tách `ore_ember_deep` ($Y=-64..-16$) và `ore_ember_barrens_exposed` ($Y=-16..+40$). | [05](./05_MATERIALS_AND_ITEM_CATALOG.md), [07](./07_STRUCTURES_AND_WORLDGEN.md), [10](./10_BIOMES_CATALOG.md) | **`VERIFIED`** |
| **`AUD-IMP-019`** | `ORPHAN_ID` | Danh mục vật phẩm còn nhóm tóm tắt và thiếu bảng ma trận phụ thuộc 14 cột. | Liệt kê tường minh đủ **216 Item IDs (`001`–`216`)** và thiết lập **Ma Trận Phụ Thuộc Vật Phẩm 14 Cột** tại File `05`. | [05](./05_MATERIALS_AND_ITEM_CATALOG.md) | **`VERIFIED`** |
| **`AUD-IMP-020`** | `MISSING_SPEC` | Thiếu bảng Ma trận Kiểm thử Nghiệm thu (`Test Matrix`) và hợp đồng mạng Server. | Bổ sung đầy đủ các bảng **Acceptance Criteria & Test Matrix** tại File `03`, `04`, `06`, `07`, `08` và Hợp đồng Mạng/Lưu trữ tại `SYSTEM_ARCHITECTURE.md`. | Toàn bộ `00`–`11` | **`VERIFIED`** |

---

## 4. TỔNG HỢP TRẠNG THÁI ISSUE TRACKING & QUY TRÌNH KIỂM TOÁN TỰ ĐỘNG

### 4.1. Bảng Thống Kê Issue Tracking Hiện Tại (`v2.2.0`)
| Trạng Thái Issue | Số Lượng | Ghi Chú Chi Tiết |
| :--- | :---: | :--- |
| **`OPEN`** | **`0`** | Không còn lỗi mâu thuẫn (`CONTRADICTION`), thiếu ID (`ORPHAN_ID`) hay tuyên bố chưa kiểm chứng (`UNVERIFIED_CLAIM`). |
| **`IN_PROGRESS`** | **`0`** | Toàn bộ các mục P0, P1, P2 cấp tài liệu đã hoàn tất chỉnh sửa. |
| **`RESOLVED & VERIFIED`**| **`30`** | Gồm 10 phát hiện P0 (`AUD-P0-A01`..`A10`) và 20 yêu cầu cải tiến gốc (`AUD-IMP-001`..`020`). |
| **`DEFERRED (GATED TBD)`**| **`4`** | `TBD-02-01`..`TBD-02-04` đã được định nghĩa Decision Gate và giá trị Config khởi điểm an toàn tại [DESIGN_DECISION_LOG.md](./DESIGN_DECISION_LOG.md). |

### 4.2. Quy Trình Chạy Kiểm Toán Tự Động Trước Mỗi Bản Phát Hành (Automated Audit Gate)
Trước khi bàn giao bất kỳ chỉnh sửa nào trên bộ tài liệu, kỹ sư hoặc AI bắt buộc chạy lệnh:
```powershell
python docs/scripts/validate_docs.py
```
Công cụ này tự động quét cả 16 file Markdown để xác minh:
1. Không tồn tại bất kỳ đường dẫn tuyệt đối `file:///D:/` nào.
2. Mọi liên kết Markdown nội bộ đều trỏ tới file tồn tại thực tế.
3. Đủ chính xác **17 Hệ Ma Pháp**, **17 Nội Tại**, **68 Kỹ Năng Chủ Động**, **28 Vũ Khí**, **17 Công Cụ**, **38 Phụ Gia Magitech**, **216 Vật Phẩm (`001`–`216`)**, **19 Khối Máy Móc**, **5 Mô-Đun Nâng Cấp**, **10 Công Trình Custom**, **9 Quần Xã**.
4. Mọi file đều đồng nhất các hằng số P0 (`28` vũ khí, `216` vật phẩm, `ore_ember_deep`, `ore_ember_barrens_exposed`, cửa sổ bão hòa `30.0s`, Stance CD `6.0s–8.0s`, thuật ngữ `Linh Thú`).


