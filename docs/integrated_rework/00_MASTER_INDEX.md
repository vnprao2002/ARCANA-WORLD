# ARCANA WORLD — TỔNG MỤC LỤC KIẾN TRÚC, QUY CHUẨN THUẬT NGỮ & LỘ TRÌNH TRIỂN KHAI (00_MASTER_INDEX)

> **OAD-R2-02 / Remake precedence — 2026-12-15:** Last Stand chỉ là shield sau nonfatal threshold crossing. Fatal chain: **Light → Phoenix → Vanilla Totem → Death**. Mô tả cũ có Last Stand trong chuỗi chí tử đã bị thay thế. Với remake, dùng TC-05 schema221/world mới và TC-04 protocol1; schema220/alias migration cũ chỉ là reference. Authority hiện hành: `docs/DEVELOPMENT_ROADMAP.md` và SSOT chuyên ngành; không khôi phục hợp đồng Remake đã xóa. Không coi báo cáo DOC/STATIC lịch sử là runtime acceptance.

## R1A — Owner Approved, 2026-12-15

Owner đã duyệt `OAD-R1A-01`..`08` trong `DESIGN_DECISION_LOG.md`; các quyết định này supersede những đoạn cũ trái nội dung tương ứng, kể cả đoạn đang mang nhãn LOCKED. Tham chiếu catalog bằng registry ID; số thứ tự chỉ phục vụ tra cứu. Đây là phê duyệt thiết kế/phạm vi, chưa phải runtime validation.

Phoenix30%/1bùa/ICDriêng900s; collar5blocks/15HPphút/nonstack; insurance500₳ (STARTING_VALUE), atomic once; dual-beastLv100/khác vai trò/1.35x; arenaALIVE/DOWNED/DEAD/OBSERVER với1revive3.5s/35%mana/40%HP; lifesaving3nguồn/200ticks grace/ICDriêng; LastStand shield riêng theo OAD-R2-02; taming2.5s/1.5s; phát triển world mới, giữ saves/aliases. Các policy phụ chưa duyệt vẫn TBD và không được mã hóa thành mặc định ẩn. Chi tiết và phạm vi chặn xem `docs/remake/TECHNICAL_CONTRACT.md` từ repository root.

> **R1A — 2026-12-15:** Baseline đang đối soát; nhãn LOCKED/DOC_PASS/STATIC_PASS lịch sử chưa chứng minh đã hết mâu thuẫn. Sổ đối soát hiện hành nằm tại đường dẫn từ repository root: `docs/remake/R1A_RECONCILIATION.md`. Các mục WAIT_OWNER chưa được phép trở thành hằng số hoặc hành vi triển khai.
**Phiên bản tài liệu:** 2.2.0 — Implementation-Ready Baseline (`IMP-001`..`IMP-020` + Full Audit `A-01`..`A-10` Resolved)  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Trạng thái Thiết kế (Design Status):** `LOCKED` (Các mục mở được cô lập tại `TBD-02-01`..`TBD-02-04`)  
**Trạng thái Thông số (Parameter Status):** `FINAL` (Trần toàn cục & Registry ID) · `STARTING_VALUE` (Chỉ số cân bằng khởi điểm) · `TBD` (4 mục chờ quyết định)  
**Trạng thái Triển khai (Implementation Status):** `SPEC_READY` (`DOC_VALIDATED` & `STATIC_VALIDATED` — Chưa chạy Runtime/Multiplayer GameTest)

---

## 1. BẢNG ĐỊNH NGHĨA TRẠNG THÁI TÀI LIỆU, THÔNG SỐ & TRIỂN KHAI (GOVERNANCE STATUS TAXONOMY)

Để tách bạch tuyệt đối giữa **trạng thái đặc tả trên giấy** và **trạng thái thực thi trong mã nguồn**, toàn bộ bộ tài liệu `v2.2.0` bãi bỏ việc dùng nhãn `CONFIRMED` chung chung và áp dụng **3 lớp trạng thái độc lập**:

### 1.1. Lớp Trạng Thái Thiết Kế Tài Liệu (Document Design Status)
| Nhãn Trạng Thái | Định Nghĩa & Quyền Tác Động Của AI / Kỹ Sư |
| :--- | :--- |
| **`DRAFT`** | Tài liệu đang soạn thảo sơ bộ, chưa được dùng để lập trình. |
| **`REVIEW`** | Tài liệu đang trong quá trình kiểm toán chéo, có thể còn xung đột thông số. |
| **`LOCKED`** | Quyết định thiết kế và kiến trúc cơ chế đã khóa làm baseline; AI/kỹ sư **không được tự ý thay đổi** nếu không có phê duyệt của chủ dự án. |
| **`LOCKED_WITH_TBD`** | Kiến trúc hệ thống đã khóa (`LOCKED`), nhưng còn các tham số phụ gắn nhãn `TBD` có cổng quyết định (Decision Gate) riêng. |

### 1.2. Lớp Trạng Thái Thông Số Số Học (Parameter Value Status)
| Nhãn Trạng Thái | Định Nghĩa & Quy Tắc Triển Khai |
| :--- | :--- |
| **`FINAL`** | Hằng số kiến trúc, Registry ID, số lượng ô hoặc trần toàn cục đã khóa cứng (ví dụ: `Mana Cost Reduction Cap = 40%`, `OOC Regen Cap = +150%`, `Song Thú Budget = 1.35x`). |
| **`STARTING_VALUE`** | Giá trị số học khởi điểm dùng để lập trình prototype và chạy kiểm thử cân bằng. Chỉ được nâng lên `FINAL` sau khi có dữ liệu `RUNTIME_VALIDATED`. |
| **`TBD`** | Chưa chốt giá trị cuối cùng (`TBD-02-01`..`TBD-02-04`). AI bắt buộc đọc giá trị mặc định tạm thời trong Decision Gate hoặc dừng hỏi chủ dự án, **tuyệt đối không tự bịa hằng số ẩn**. |
| **`EXAMPLE`** | Số liệu chỉ dùng để minh họa cách tính toán trong ví dụ, không phải hằng số đăng ký vào Registry. |
| **`DEPRECATED`** | Cơ chế hoặc thông số cũ đã bị bãi bỏ, chỉ lưu trong bảng lịch sử để truy vết. |

### 1.3. Lớp Trạng Thái Triển Khai & Kiểm Chứng (Implementation & Validation Status)
| Nhãn Trạng Thái | Điều Kiện Đạt Chuẩn |
| :--- | :--- |
| **`SPEC_READY`** | Đặc tả đã hoàn chỉnh schema, máy trạng thái, trường hợp biên và tiêu chí kiểm thử; sẵn sàng giao cho Phase lập trình. |
| **`DOC_VALIDATED`** | Đã đối chiếu thủ công và xác nhận không còn mâu thuẫn nội dung giữa các file đặc tả. |
| **`STATIC_VALIDATED`** | Đã chạy công cụ kiểm tra tự động (`./scripts/validate_docs.py`) xác nhận 0 lỗi trùng ID, 0 thiếu số thứ tự, 0 lệch con số tổng hợp và 0 đường dẫn hỏng. |
| **`IMPLEMENTED`** | Đã viết mã nguồn Java 21 / JSON Datapack nhưng chưa qua kiểm thử trong game. |
| **`BUILD_VALIDATED`** | Dự án `./gradlew build` biên dịch thành công 100% không lỗi. |
| **`RUNTIME_VALIDATED`** | Đã chạy GameTest thực tế trong Minecraft 1.21.1 và có log/bằng chứng nghiệm thu. |
| **`MULTIPLAYER_VALIDATED`**| Đã kiểm thử đồng bộ trên Dedicated Server với $\ge 2$ Client hoạt động cùng lúc. |
| **`RELEASED`** | Đã qua toàn bộ Release Gate và đóng gói phát hành chính thức. |

---

## 2. "START HERE FOR IMPLEMENTERS" — QUY TRÌNH BẮT BUỘC CHO AI & KỸ SƯ TRIỂN KHAI

### 2.1. Thứ Tự Đọc Tài Liệu Bắt Buộc Trước Khi Viết Code
Mọi AI Agent hoặc kỹ sư khi bắt đầu bất kỳ nhiệm vụ nào trong dự án phải đọc theo đúng thứ tự ưu tiên sau:
1. **Bước 1 — Đọc Quy chuẩn & Kiến trúc gốc:**
   - `./00_MASTER_INDEX.md` (File này: nắm bản đồ SSOT, thuật ngữ chuẩn, quy ước ID và lộ trình 8 Phase).
   - `./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` (Nắm 20 quyết định khóa `IMP-001`..`IMP-020` và 22 điều cấm vi phạm tại Mục XIV).
   - `./SYSTEM_ARCHITECTURE.md` (Nắm cấu trúc package Java, `ArcanaPassiveHandler`, `ManaEconomyManager`, Networking C2S/S2C và Persistence).
   - `./DESIGN_DECISION_LOG.md` (Kiểm tra các mục `TBD-02-01`..`04` và lịch sử giải quyết xung đột).
2. **Bước 2 — Đọc đúng File SSOT của hệ thống được giao:**
   - Mỗi nhóm dữ liệu chỉ có **duy nhất 1 file SSOT** (xem Bảng 3.2 bên dưới). File tổng quan không bao giờ được dùng để ghi đè thông số trong file SSOT chuyên ngành.
3. **Bước 3 — Quy tắc dừng khi gặp mâu thuẫn hoặc `TBD`:**
   - Nếu phát hiện 2 tài liệu có con số khác nhau mà chưa được giải quyết trong `DESIGN_DECISION_LOG.md`, hoặc gặp mục `TBD` chặn trực tiếp logic đang code: **BẮT BUỘC DỪNG LẠI VÀ BÁO CÁO**, không tự chọn ngẫu nhiên một con số để code ngầm.
4. **Bước 4 — Xuất Kế Hoạch Phụ Thuộc (Pre-Implementation Dependency Plan):**
   - Trước khi tạo hoặc sửa bất kỳ file `.java` / `.json` nào, AI phải xuất bản kế hoạch gồm: Danh sách file SSOT đã đọc, danh sách Registry ID sẽ đăng ký, các class/interface liên quan và danh sách Test ID sẽ chạy.

### 2.2. Hợp Đồng Bàn Giao 8 Mục Bắt Buộc Sau Mỗi Phase (AI Deliverable Contract)
Ở cuối mỗi Phase triển khai, AI bắt buộc nộp báo cáo gồm đủ 8 mục:
1. **Pre-Implementation Report:** Các file SSOT đã đọc, các quyết định `IMP` áp dụng và danh sách phụ thuộc.
2. **Implementation Plan:** Danh sách package, class, `ComponentType<T>`, Packet Payload và JSON data thêm/sửa.
3. **Implementation Summary:** Chi tiết mã nguồn và dữ liệu đã triển khai.
4. **Build Report:** Lệnh build đã chạy (`./gradlew build`, `python docs/scripts/validate_docs.py`), mã thoát và log lỗi (nếu có).
5. **Test Report:** Tách rõ test nào đã chạy (`DOC_VALIDATED`, `STATIC_VALIDATED`, `BUILD_VALIDATED`, `RUNTIME_VALIDATED`, `MULTIPLAYER_VALIDATED`) và test nào **chưa chạy** (`NOT RUN YET`). Tuyệt đối không ghi `PASS` cho test chưa thực thi.
6. **Changed Files Manifest:** Danh sách đường dẫn tương đối của mọi file đã tạo hoặc sửa đổi.
7. **Known Issues & Risks:** Các giới hạn hoặc vấn đề kỹ thuật còn tồn đọng.
8. **Next Phase Readiness Gate:** Đánh giá đã đủ điều kiện mở khóa Phase tiếp theo hay chưa.

---

## 3. SƠ ĐỒ BỘ TÀI LIỆU CHÍNH THỨC & BẢNG TRẠNG THÁI SSOT (V2.2.0)

### 3.1. Nhóm Tài Liệu Quản Trị Kiến Trúc, Quyết Định & Kiểm Chứng (Governance Suite)

| Mã Tài Liệu | Đường Dẫn Tương Đối Trong Repo | Phiên Bản | Trạng Thái Thiết Kế | Trạng Thái Kiểm Chứng | Vai Trò Quản Trị Cốt Lõi |
| :--- | :--- | :---: | :---: | :---: | :--- |
| **INDEX-00** | [00_MASTER_INDEX.md](./00_MASTER_INDEX.md) | `v2.2.0` | `LOCKED` | `DOC_VALIDATED`<br>`STATIC_VALIDATED` | Tổng mục lục, từ điển thuật ngữ chuẩn, quy ước ID, chuẩn cân bằng toàn cục và cổng kiểm soát 8 Phase. |
| **SPEC-11** | [11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md](./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md) | `v2.2.0` | `LOCKED` | `DOC_VALIDATED`<br>`STATIC_VALIDATED` | Văn bản quy tắc cải tiến gốc (`IMP-001`..`IMP-020`), Decision Gates cho `TBD`, hợp đồng triển khai AI và 22 quy tắc cấm. |
| **ARCH** | [SYSTEM_ARCHITECTURE.md](./SYSTEM_ARCHITECTURE.md) | `v2.2.0` | `LOCKED` | `DOC_VALIDATED`<br>`STATIC_VALIDATED` | Kiến trúc 8 tầng, cấu trúc package Fabric 1.21.1, Networking C2S/S2C, Persistence, Event Lifecycle & Tick Budget. |
| **DECISION** | [DESIGN_DECISION_LOG.md](./DESIGN_DECISION_LOG.md) | `v2.2.0` | `LOCKED_WITH_TBD` | `DOC_VALIDATED`<br>`STATIC_VALIDATED` | Nhật ký truy vết toàn diện `IMP-001`..`IMP-020`, lịch sử `Supersedes` và cổng quyết định `TBD-02-01`..`04`. |
| **AUDIT** | [DOCUMENT_AUDIT.md](./DOCUMENT_AUDIT.md) | `v2.2.0` | `LOCKED` | `DOC_VALIDATED`<br>`STATIC_VALIDATED` | Báo cáo kiểm toán tài liệu theo mã phát hiện (`AUD-001`..`020` & `A-01`..`A-10`), phân loại lỗi và trạng thái xác minh. |
| **VALIDATE** | [DOCUMENT_VALIDATION_REPORT.md](./DOCUMENT_VALIDATION_REPORT.md) | `v2.2.0` | `LOCKED` | `DOC_VALIDATED`<br>`STATIC_VALIDATED` | Báo cáo kiểm chứng tách biệt 5 tầng (`DOC`, `STATIC`, `BUILD`, `RUNTIME`, `MULTIPLAYER`), Regression Suite & Release Gate. |

### 3.2. Nhóm 10 Tài Liệu Nguồn Dữ Liệu Chính Thức Chuyên Ngành (Authoritative SSOT Suite 01–10)

| Mã File | Đường Dẫn Tương Đối Trong Repo | Phiên Bản | Trạng Thái Thiết Kế & Thông Số | Trạng Thái Triển Khai | Phạm Vi Dữ Liệu Độc Quyền (SSOT Scope & Canonical Counts) |
| :-: | :--- | :---: | :---: | :---: | :--- |
| **01** | [01_GAME_LORE_AND_WORLD_SETTING.md](./01_GAME_LORE_AND_WORLD_SETTING.md) | `v2.2.0` | `LOCKED`<br>`FINAL / STARTING_VALUE` | `SPEC_READY` | Timeline 5 thời kỳ, quy luật Mạch Nguyên 3 lớp, ma trận **4 Đại Thế Lực**, hệ thống Danh tiếng (`-1000..+3000`), Quest Framework & Lore Registry. |
| **02** | [02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md) | `v2.2.0` | `LOCKED_WITH_TBD`<br>`FINAL / STARTING_VALUE / TBD` | `SPEC_READY` | **3 Trục Tiến Trình Độc Lập** (Core Realm 1–6, Elemental Realm 1–4, Mastery 1–1000), công thức Mana (`Cap -40%`, `OOC Regen +150%`), **Bão hòa viên nén Mana cửa sổ `30.0s`**, Máy trạng thái Combat/OOC (`8.0s`) & **Light -> Phoenix -> Vanilla Totem -> Death (three rescue sources)**. |
| **03** | [03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md) | `v2.2.0` | `LOCKED`<br>`FINAL / STARTING_VALUE` | `SPEC_READY` | **17 Hệ Ma Pháp**, **17 Nội Tại thuộc 4 Kiến trúc (`Type A: 4, Type B: 4, Type C: 6, Type D: 3`)**, Cooldown Stance `6.0s–8.0s`, **68 Kỹ Năng Chủ Động**, Ma trận Tương tác Nguyên tố & Status Effect Registry. |
| **04** | [04_WEAPONS_TOOLS_FORGING_ENCHANTING.md](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md) | `v2.2.0` | `LOCKED`<br>`FINAL / STARTING_VALUE` | `SPEC_READY` | **28 Vũ Khí thuộc 10 Archetypes** (19 gốc + 9 mới), **17 Công Cụ Sinh Tồn** (9 gốc + 8 mới), **10 Bộ Giáp**, **Hybrid Enchanting (Vanilla + 38 Phụ Gia Magitech thuộc 7 Nhóm)** & `eternal_temper` (`60%`, trần `75%`). |
| **05** | [05_MATERIALS_AND_ITEM_CATALOG.md](./05_MATERIALS_AND_ITEM_CATALOG.md) | `v2.2.0` | `LOCKED`<br>`FINAL / STARTING_VALUE` | `SPEC_READY` | **5 Quặng Cơ Bản + 2 Quặng Trung Cấp** (`ore_ember_deep` ở $Y=-64..-16$ & `ore_ember_barrens_exposed` ở $Y=-16..+40$), **216 Vật Phẩm Quy Chuẩn (`001`–`216`)**, Ma trận Phụ thuộc 14 cột & Bảng Migration. |
| **06** | [06_BLOCKS_AND_MAGITECH_MACHINES.md](./06_BLOCKS_AND_MAGITECH_MACHINES.md) | `v2.2.0` | `LOCKED`<br>`FINAL / STARTING_VALUE` | `SPEC_READY` | **19 Khối Chức Năng & Máy Móc Magitech** (gồm 3 máy sản xuất chính + 1 đe QTE + 8 khối hạ tầng + 7 khối tu luyện/sinh vật), Máy trạng thái 8 bước, **5 Mô-Đun Nâng Cấp Máy**, `mana_pylon_node` (`24m/16m`) & `magitech_sprinkler` (`16 cây/100 ticks`). |
| **07** | [07_STRUCTURES_AND_WORLDGEN.md](./07_STRUCTURES_AND_WORLDGEN.md) | `v2.2.0` | `LOCKED`<br>`FINAL / STARTING_VALUE` | `SPEC_READY` | **4 Cấu trúc Vanilla cải tạo**, **10 Công trình/Dungeon Custom**, **4 Điểm tụ linh tự nhiên**, **Cổng Vết Nứt (T1–T5)** và vòng đời phiên đấu an toàn trong Dimension **`arcanaworld:rift_arena`**. |
| **08** | [08_ENTITIES_MOBS_AND_BEAST_TAMING.md](./08_ENTITIES_MOBS_AND_BEAST_TAMING.md) | `v2.2.0` | `LOCKED`<br>`FINAL / STARTING_VALUE` | `SPEC_READY` | **6 Quái tinh anh/công trình**, **1 Mini-Boss**, **2 World Boss 3-Phase**, **3 Chủng loại Linh Thú (`Spirit Beast`)**, Máy trạng thái AI 9 bước, 7 lệnh điều khiển, **Chế Độ Song Thú `1.35x` (`67.5%` mỗi thú)** & `healing_totem_collar` (`15 HP/phút`). |
| **09** | [09_PROFESSIONS_AND_SKILL_TREES.md](./09_PROFESSIONS_AND_SKILL_TREES.md) | `v2.2.0` | `LOCKED`<br>`FINAL / STARTING_VALUE` | `SPEC_READY` | **4 Đại Nghề Đô Thị** (`36 Perks` từ Lv 1–100 không cộng chỉ số chiến đấu thô), cam kết không khóa nội dung Solo, kinh tế chống exploit và **Giao Diện NPC 3-Tab**. |
| **10** | [10_BIOMES_CATALOG.md](./10_BIOMES_CATALOG.md) | `v2.2.0` | `LOCKED`<br>`FINAL / STARTING_VALUE` | `SPEC_READY` | Thuật toán `Region Hash Gate` + `6D Multi-Noise` khóa diện tích bề mặt dị biến ở **`10.8%` ($\le 12.0\%$)**, 21 trường thông số cho **8 Quần Xã Dị Biến Overworld** và **1 Quần Xã Đấu Trường (`arcanaworld:rift_arena_biome`)**. |

> **Lưu ý phân biệt cách đếm chuẩn (A-09):**
> - **Vũ khí:** `28` ID chiến đấu; lấy danh sách theo registry ID trong File `04` và catalog File `05`, không suy ra phân loại từ một dải số thứ tự liên tục.
> - **Công cụ sinh tồn:** `17` ID công cụ; đối chiếu nhóm chức năng File `04` với catalog File `05`. Số thứ tự catalog không phải registry ID.
> - **Vật phẩm trong Catalog (File 05):** `216` định danh Item (`001` đến `216`), trong đó có `19` Item đồng thời là `BlockItem` đặt ra `19` Khối chức năng/Máy móc tại File `06` (Items `032`, `041`–`056`, `087`, `107`).
> - **Quần xã (Biomes) vs. Chiều không gian (Dimensions):** Có `8` Quần xã dị biến tại Overworld (`6` bề mặt/đại dương + `2` hang ngầm) và `1` Quần xã Đấu trường (`arcanaworld:rift_arena_biome`) nằm bên trong `1` Chiều không gian Đấu trường độc lập (`arcanaworld:rift_arena`). Không bao giờ đếm Dimension như một Biome.

---

## 4. TỪ ĐIỂN THUẬT NGỮ CHUẨN TOÀN DỰ ÁN (OFFICIAL GLOSSARY — MỤC 3.2 REVIEW)

Mọi tài liệu, giao diện người dùng (UI/Tooltips) và chú thích mã nguồn phải dùng thống nhất bảng thuật ngữ sau (tuyệt đối không dùng từ `Pet` trong tiêu đề hoặc văn bản hiển thị cho người chơi):

| Thuật Ngữ Tiếng Việt Chuẩn | Thuật Ngữ Tiếng Anh Chuẩn | Định Danh Kỹ Thuật / Class | Định Nghĩa Chính Xác |
| :--- | :--- | :--- | :--- |
| **Linh Hải Bản Thể** | **Core Mana Realm** | `CoreRealm (1..6)` | Trục tiến trình số 1 gắn với cơ thể người chơi; quyết định Max Mana, tốc độ hồi Mana nền và số ô kỹ năng mở khóa. |
| **Cảnh Giới Nguyên Tố** | **Elemental Realm** | `ElementalRealm (1..4)` | Trục tiến trình số 2 gắn với từng hệ đã thức tỉnh; mở khóa quyền sử dụng Skill 1, Skill 2, Skill 3 và Ultimate của hệ đó. |
| **Thông Thạo Hệ** | **School Mastery** | `SchoolMastery (1..1000)` | Trục tiến trình số 3 của từng hệ; tăng tối đa `+20% Dmg`, giảm `-20% Mana Cost` và mở 4 mốc chuyên môn hóa (không giảm ICD nội tại). |
| **Nội Tại Ma Pháp** | **School Passive** | `ArcanaPassiveHandler` | Năng lực đặc trưng của hệ đang chọn (`activeSchool`), thuộc 1 trong 4 kiến trúc: `Type A (Always Active)`, `Type B (Manual Stance)`, `Type C (Conditional Reaction)`, `Type D (Accumulation)`. |
| **Thế Chủ Động** | **Manual Stance** | `PassiveStance (Type B)` | Cơ chế chuyển đổi giữa 2 trạng thái có đánh đổi của 4 hệ Kim, Ám, Âm Thanh, Trọng Lực (`Cooldown: 6.0s–8.0s`, `0 Mana`, phím cấu hình `[TBD-02-04]`). |
| **Linh Thú** | **Spirit Beast** | `SpiritBeastEntity` | Sinh vật dị năng được thuần hóa và đồng hành cùng người chơi (`shadow_panther`, `thunder_wolf`, `frost_hawk`). Không gọi là `Pet` trong văn bản người dùng. |
| **Chế Độ Song Thú** | **Dual Spirit Beast Mode** | `DualSpiritBeastMode` | Trạng thái Đại Sư `Rift Stalker` (Lv 100) triệu hồi đồng thời 2 Linh Thú khác vai trò với **Ngân Sách Sức Mạnh Chung `1.35x` (`67.5%` chỉ số mỗi con)**. |
| **Phụ Gia Magitech** | **Magitech Infusion** | `ArcanaInfusion` | 38 phù phép công nghệ cao thuộc 7 nhóm được khảm trên `magitech_anvil` (tối đa 3 khe), hoạt động song song với Enchant Vanilla. |
| **Tôi Luyện Vĩnh Hằng** | **Eternal Temper** | `arcanaworld:eternal_temper` | Phụ gia Magitech thay thế hoàn toàn `Unbreakable`: giảm `60%` xác suất hao độ bền (trần toàn cục `75%`) và giữ trang bị ở trạng thái `Damaged (1 Durability)` khi hỏng. |
| **Trạng Thái Giao Tranh / Ngoài Giao Tranh** | **In-Combat / Out-of-Combat (OOC)** | `CombatState` | Người chơi vào `In-Combat` trong `8.0s` (`160 ticks`) khi gây/nhận sát thương hợp lệ; chỉ khi ở `OOC` mới nhận tốc độ hồi Mana OOC và buff từ Pylon/Mat/Incense/Beacon. |
| **Vết Nứt & Đấu Trường Vết Nứt** | **Arcane Rift & Rift Arena** | `arcanaworld:rift_arena` (Dim)<br>`arcanaworld:rift_arena_biome` (Biome) | Cổng dị không gian cấp 1–5; từ cấp 3–5 dịch chuyển tổ đội vào chiều không gian đấu trường tách biệt để chống phá hủy công trình Overworld. |

---

## 5. QUY ƯỚC ĐỊNH DANH KỸ THUẬT & CHUẨN CÂN BẰNG TOÀN CỤC (ID CONVENTION & GLOBAL BENCHMARK)

### 5.1. Quy Ước Đặt Tên Registry ID (ID Convention — Mục 3.3 Review) — `LOCKED`
1. **Định dạng bắt buộc:** Mọi Registry ID luôn viết thường `lowercase_snake_case` dưới namespace duy nhất `arcanaworld:` (ví dụ: `arcanaworld:fire_spark_slash`, `arcanaworld:ore_ember_deep`).
2. **Không dùng tên hiển thị làm khóa:** Tên hiển thị Tiếng Việt/Tiếng Anh lưu trong file ngôn ngữ (`vi_vn.json`, `en_us.json`) có thể chỉnh sửa tự do, nhưng Registry ID kỹ thuật là bất biến sau khi phát hành.
3. **Cấm tái sử dụng ID cũ & Bắt buộc có Migration Alias:** Không bao giờ lấy một ID đã bị loại bỏ để gán cho vật phẩm/kỹ năng có bản chất khác. Mọi ID đổi tên từ bản cũ phải được khai báo trong `DataFixer / Alias Migration Registry` (xem File `05` Mục 6 và `SYSTEM_ARCHITECTURE.md`).

### 5.2. Bảng Chuẩn Cân Bằng Build Tổng Hợp Toàn Cục (Global Build Balance Benchmark — Mục 3.4 Review)
Không chỉ cân bằng từng kỹ năng đơn lẻ, mọi tổ hợp **Build hoàn chỉnh** *(Hệ Ma Pháp + Vũ Khí + Giáp + 38 Phụ Gia Magitech + Nghề Nghiệp + Linh Thú + Vật Phẩm Tiêu Hao)* tại Endgame (Core Realm C6, Mastery Lv 1000, Trang bị T6) phải nằm trong dải chuẩn sau khi đo trên Server:

| Chỉ Số Đo Lường Cân Bằng Toàn Cục | Dải Mục Tiêu (Solo Endgame Baseline) | Trần Cứng Tối Đa (`Hard Ceiling`) | Công Cụ / Kịch Bản Kiểm Chứng Chuẩn |
| :--- | :---: | :---: | :--- |
| **1. Sustained DPS (Cửa sổ 30 giây)** | `28.0 – 36.0 Dmg/s` | `<= 42.0 Dmg/s` | Đánh `spirit_training_dummy` hoặc Boss `Armor 15` trong `600 ticks` (bao gồm cả Linh Thú nếu có). |
| **2. Burst Damage (Cửa sổ 10 giây)** | `380 – 480 Dmg` | `<= 550 Dmg` | Chuỗi dồn Ultimate + Skill 3 + Kỹ năng Vũ khí + Phản ứng Nguyên tố trong `200 ticks`. |
| **3. Effective Health (EHP)** | `120 – 180 EHP` | `Resistance <= 75%` | Tính gộp HP gốc, Giáp, Lá chắn nội tại/kỹ năng và `Bulwark` enchant. |
| **4. Healing Per Minute (HPM trong giao tranh)**| `30 – 55 HP/phút` | `<= 70 HP/phút` | Tính gộp kỹ năng hồi máu, `blood_sanguine_instinct`, thuốc tiêu hao và `healing_totem_collar` (`15 HP/phút`). |
| **5. Crowd-Control Uptime (Trên Quái / Boss)** | Quái: `<= 45%` · Boss: `<= 15%` | Bá thể `10s` sau 3 lần CC | Kiểm tra qua bộ đếm Diminishing CC (`100% -> 50% -> Unstoppable 10.0s`). |
| **6. Mobility Uptime & Move Speed** | `+15% .. +25%` tốc độ thực tế | `Move Speed Bonus <= +35%` | Kết hợp kỹ năng lướt, Stance Trọng Lực/Phong và giày `windstep`. |
| **7. Mana Expenditure & Net Sustain** | Tiêu thụ `180 – 260 Mana/phút` | `Cost Reduction <= 40%` | Đảm bảo người chơi xả liên tục hết bộ kỹ năng sẽ cạn Mana sau `45–60s` nếu không quản lý nhịp đánh. |
| **8. World Boss Solo Clear Time** | `180 – 300 giây` (`3–5 phút`) | Không hạ Boss `< 90 giây` | Đo thực tế với `flame_serpent_sovereign` (`1100 HP`) và `entropy_sovereign` (`1600 HP`). |

---

## 6. BẢNG PHẠM VI & ĐIỀU KIỆN NGHIỆM THU 8 PHASE TRIỂN KHAI (8-PHASE IMPLEMENTATION GATES)

Phase sau **tuyệt đối không được bắt đầu** nếu Phase trước chưa đạt đủ điều kiện dừng (`Exit Criteria`):

| Phase | Đầu Vào Bắt Buộc (Inputs) | Phạm Vi File / Package Được Sửa | Đầu Ra Bắt Buộc (Deliverables) | Kiểm Thử Bắt Buộc (Mandatory Tests) | Điều Kiện Mở Khóa Phase Kế Tiếp (Exit Gate) |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **Phase 1**<br>*Data & Governance Baseline* | `SPEC-11`, `00`..`10` | `docs/`, `docs/schemas/`, `docs/scripts/validate_docs.py` | Đồng bộ 16 file `v2.2.0`, bộ JSON Schema và script kiểm chứng tự động. | Chạy `python docs/scripts/validate_docs.py` đạt `100% STATIC_PASS`. | 0 mâu thuẫn P0, 0 lỗi ID/Link, tách rõ trạng thái `DOC` vs `RUNTIME`. |
| **Phase 2**<br>*Core Component & Passive Framework* | `SYSTEM_ARCHITECTURE`, `File 02`, `File 03` | `component/`, `magic/passive/`, `network/` | `ArcanaPlayerComponent`, `ArcanaPassiveHandler` (5 bước vòng đời), 17 Nội tại (`Type A, B, C, D`), gói tin đổi Stance `6–8s`. | `PAS-TEST-01` đến `PAS-TEST-10` (Unit + GameTest). | Lưu/tải NBT chuẩn xác; đổi hệ/relog không lỗi ICD hay nhân đôi Charge. |
| **Phase 3**<br>*Role-Based Skill Engine & Mana Economy* | `File 02`, `File 03` | `mana/`, `magic/skill/`, `combat/` | `ManaEconomyManager` (`Cap -40%`, `OOC +150%`, Bão hòa viên nén `30s`), `RoleBasedDamageCalculator`, 68 Active Skills & Elemental Reactions. | Kiểm thử toán học công thức Mana, DPS 10s/30s và 3 nguồn cứu mạng nguyên tử. | 68 kỹ năng chạy đúng Server authority; không còn hệ số nhân Tier mặc định. |
| **Phase 4**<br>*Weapons, Survival Tools & Armor* | `File 04`, `File 05` | `item/weapon/`, `item/tool/`, `item/armor/` | 28 Vũ khí (10 Archetypes), 17 Công cụ sinh tồn (giới hạn block + kiểm tra Claim), 10 Bộ giáp. | `WPN-TEST-01` đến `WPN-TEST-04` (Reach, Reload, Parry, Claim protection). | Không công cụ nào phá quá giới hạn block hoặc phá vùng Claim/BlockEntity. |
| **Phase 5**<br>*Hybrid Enchanting & Magitech Anvil* | `File 04`, `File 06` | `enchant/`, `machine/anvil/` | 38 Phụ gia Magitech (7 nhóm), Ma trận tương thích, `eternal_temper` (`60%`, trần `75%`) và QTE `magitech_anvil` nguyên tử. | `WPN-TEST-05` đến `WPN-TEST-08` (Compatibility, Exclusive, Anvil QTE). | Không mất vũ khí khi trượt QTE; không vượt trần Global Combat Caps. |
| **Phase 6**<br>*Items, Machines, Spirit Beasts & Professions* | `File 05`, `File 06`, `File 08`, `File 09` | `item/`, `machine/`, `spiritbeast/`, `profession/` | Đủ 216 Items, 19 Khối máy móc (State machine 8 bước), 5 Mô-đun nâng cấp, `magitech_sprinkler` cục bộ, Linh Thú `1.35x` & 4 Nghề + NPC 3-Tab. | `MC-TEST-01`..`08` và `PET-TEST-01`..`08`. | `randomTickSpeed` không đổi; Song Thú khóa đúng `67.5%` mỗi con khác vai trò. |
| **Phase 7**<br>*Worldgen, Biomes & Boss Arena Safety* | `File 07`, `File 10` | `worldgen/`, `dimension/`, `entity/boss/` | `ArcanaBiomeParameterOverlay` ($\le 12\%$), 2 Placed Features của `ember_ore`, Dimension `arcanaworld:rift_arena` != Biome `arcanaworld:rift_arena_biome`, 2 World Boss 3-Phase. | `WG-TEST-01`..`08` + Quét 10 Seeds độc lập. | Diện tích Biome dị biến bề mặt $\le 12\%$; relog/crash trong Arena hồi hương an toàn. |
| **Phase 8**<br>*Final Integration, Migration & Multiplayer QA* | Toàn bộ `00`–`11` | Toàn bộ repo + `gametest/` | Bộ kiểm thử tích hợp, Save Migration Alias, báo cáo Profiling TPS và nghiệm thu Multiplayer. | Chạy full suite `BUILD_VALIDATED`, `RUNTIME_VALIDATED`, `MULTIPLAYER_VALIDATED`. | Đạt đủ 10 tiêu chí `Release Gate` tại `DOCUMENT_VALIDATION_REPORT.md`. |

---

## 7. QUY TẮC PHÁT HÀNH & QUẢN LÝ PHIÊN BẢN TÀI LIỆU (RELEASE & VERSIONING RULES)

1. **Nguyên tắc cập nhật SSOT trước tiên:** Mọi thay đổi thông số phải được sửa tại **File SSOT chuyên ngành** trước, sau đó mới cập nhật sang các file phụ thuộc và chạy lại `./scripts/validate_docs.py`.
2. **Đồng bộ thư mục:** Thư mục `./` (`docs/integrated_rework/`) và thư mục gốc `../` (`docs/`) luôn được đồng bộ 1:1. Bản sao lưu lịch sử trước khi áp dụng `IMP` được bảo toàn tại `../archive_old_docs/pre_imp11_backup/`.
3. **Nhật ký phiên bản (Changelog):**
   - **v2.0.0:** Hợp nhất tài liệu Rework gốc và bộ đặc tả 00–10.
   - **v2.1.0:** Đồng bộ 20 quyết định khóa (`IMP-001`..`IMP-020`) từ File `11`.
   - **v2.2.0 (Hiện tại — Implementation-Ready Baseline):** Khắc phục triệt để 10 vấn đề P0 (`A-01`..`A-10`), bổ sung đầy đủ Schema, Máy trạng thái, Trường hợp biên (P1) và Từ điển thuật ngữ, Quy ước ID, Chuẩn cân bằng toàn cục, JSON Schemas & Trình kiểm chứng tự động (P2).

