# KẾ HOẠCH DỌN DẸP TÀI LIỆU, CHUẨN HÓA NGUỒN DỮ LIỆU DUY NHẤT (SSOT) & TẬP TIN RÁC (`03_DOCUMENT_CLEANUP_PLAN`)
**Phiên bản:** `1.0.0 — Document Governance & Repository Cleanup Plan`  
**Ngày lập kế hoạch:** `2026-11-18`  
**Trạng thái thực thi:** `PLANNING ONLY — ZERO DELETION IN THIS PHASE`  
**Mục tiêu:** Phân loại toàn bộ các file tài liệu, bản sao lưu (`.bak`), file Word (`.docx`), đoạn trích nháp (`.txt`) và script ngoài thư mục chuẩn `docs/integrated_rework/` thành 3 nhóm rõ ràng (`KEEP_OFFICIAL`, `DELETE_SUPERSEDED`, `REVIEW_BEFORE_DELETE`) để trình chủ dự án phê duyệt trước khi dọn dẹp, đảm bảo toàn bộ dự án chỉ tồn tại **duy nhất 1 bộ SSOT chính thức (`v2.2.0`)** và không làm mất bất kỳ tài liệu kỹ thuật/toán học độc nhất nào.

> [!CAUTION]
> **CAM KẾT AN TOÀN TRONG GIAI ĐOẠN LẬP KẾ HOẠCH (NO-DELETE GUARANTEE):**
> **TUYỆT ĐỐI KHÔNG xóa hay sửa đổi bất kỳ file nào trong giai đoạn lập kế hoạch này.** Mọi đề xuất thuộc nhóm `DELETE_SUPERSEDED` và `REVIEW_BEFORE_DELETE` dưới đây chỉ được thực thi sau khi chủ dự án đã xem xét và phê duyệt rõ ràng từng mục.

---

## 1. BẢNG TỔNG HỢP PHÂN LOẠI 3 NHÓM TÀI LIỆU & TẬP TIN TRONG REPOSITORY

| Phân Nhóm Quản Trị | Số Lượng File | Nguyên Tắc Xử Lý |
| :--- | :---: | :--- |
| **1. `KEEP_OFFICIAL`**<br>*(Giữ Lại Làm Chuẩn Chính Thức)* | **27 files** *(16 `.md` + 3 `.schema.json` + 1 `.py` trong `docs/integrated_rework/`, 4 file gốc repo, và bộ kế hoạch trong `docs/implementation_plan/`)* | Đây là **Nguồn Dữ Liệu Chính Thức Duy Nhất (`Authoritative SSOT v2.2.0`)** và cấu hình build gốc của dự án. Bảo vệ tuyệt đối; cập nhật `README.md` ở gốc trỏ thẳng về `docs/integrated_rework/00_MASTER_INDEX.md`. |
| **2. `DELETE_SUPERSEDED`**<br>*(Đề Xuất Xóa Sau Khi Chủ Dự Án Duyệt)* | **113 files** *(20 file trùng lặp 100% SHA-256 ở `docs/`, 1 file Review đã tích hợp, 9 file nháp ở gốc, 9 file `.bak` trong `src/`, và 74 file lịch sử/Word cũ trong `docs/archive_old_docs/`)* | Các file này hoặc **trùng lặp 100% mã băm SHA-256** với `docs/integrated_rework/` (gây nguy cơ sửa lệch phiên bản giữa 2 thư mục), hoặc là file `.txt` cắt dán tạm, `.bak` mã nguồn, hoặc tài liệu v1.0 / `.docx` cũ đã được thay thế hoàn toàn bởi bộ `v2.2.0`. |
| **3. `REVIEW_BEFORE_DELETE`**<br>*(Cần Chủ Dự Án Quyết Định Giữ Làm Phụ Lục Kỹ Thuật Hay Xóa)* | **10 files** *(8 tài liệu `.md` kỹ thuật/kiểm toán trong `docs/archive_old_docs/` + 2 ảnh Sprite Atlas `.png`)* | Chứa các **thông số kỹ thuật độc nhất chưa được chép nguyên văn sang `docs/integrated_rework/`** (như toán học dựng hình 3D procedural của 7 hàm `FireClientVfxRenderer.java`, công thức hitbox `SkillGeometry.java`, sơ đồ xương/animation của 4 thực thể 3D `black-hound`, `ice-hound`, `stone-golem`, `black-bone-warrior`). **Đề xuất chuyển vào `docs/technical_appendices/` thay vì xóa.** |

---

## 2. NHÓM 1: `KEEP_OFFICIAL` — DANH SÁCH TÀI LIỆU & CẤU HÌNH CHÍNH THỨC BẮT BUỘC GIỮ LẠI

### 2.1. Bộ Tài Liệu SSOT Chính Thức `v2.2.0` Tại `d:\rpg-mod\docs\integrated_rework\` (20 Files)

| STT | Đường Dẫn File (`docs/integrated_rework/...`) | Phân Loại | Vai Trò SSOT Độc Quyền | Trạng Thái |
| :-: | :--- | :--- | :--- | :---: |
| 01 | `00_MASTER_INDEX.md` | Governance Index | Tổng mục lục, hệ thống nhãn trạng thái 3 lớp, từ điển thuật ngữ chuẩn, quy ước ID, chuẩn cân bằng toàn cục và cổng kiểm soát 8 Phase. | **`KEEP_OFFICIAL`** |
| 02 | `01_GAME_LORE_AND_WORLD_SETTING.md` | Authoritative SSOT #01 | Timeline 5 thời kỳ, quy luật Mạch Nguyên 3 lớp, 4 Đại Thế Lực, hệ thống Danh tiếng (`-1000..+3000`) & Quest Framework. | **`KEEP_OFFICIAL`** |
| 03 | `02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md` | Authoritative SSOT #02 | 3 Trục Tiến Trình Độc Lập (Core Realm 1–6, Elemental Realm 1–4, Mastery 1–1000), kinh tế Mana (`Cap -40%`, `OOC +150%`), Bão hòa viên nén `30.0s`, 4 bước cứu mạng nguyên tử. | **`KEEP_OFFICIAL`** |
| 04 | `03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md` | Authoritative SSOT #03 | 17 Hệ Ma Pháp, 17 Nội Tại theo 4 Kiến trúc (Type A/B/C/D), 68 Kỹ Năng Chủ Động, Ma trận Phản ứng Nguyên tố (`ICD 3.0s`) & Status Effect Registry. | **`KEEP_OFFICIAL`** |
| 05 | `04_WEAPONS_TOOLS_FORGING_ENCHANTING.md` | Authoritative SSOT #04 | 28 Vũ Khí thuộc 10 Archetypes, 17 Công Cụ Sinh Tồn, 10 Bộ Giáp, Hybrid Enchanting (Vanilla + 35 Phụ Gia Magitech) & `eternal_temper` (`60%`, trần `75%`). | **`KEEP_OFFICIAL`** |
| 06 | `05_MATERIALS_AND_ITEM_CATALOG.md` | Authoritative SSOT #05 | 5 Quặng Cơ Bản + 2 Quặng Trung Cấp (`IMP-018`), toàn bộ 216 Vật Phẩm Quy Chuẩn (`001`–`216`), Ma trận Phụ thuộc 14 cột & Bảng Migration. | **`KEEP_OFFICIAL`** |
| 07 | `06_BLOCKS_AND_MAGITECH_MACHINES.md` | Authoritative SSOT #06 | 19 Khối Chức Năng & Máy Móc Magitech, Máy trạng thái 8 bước, Sided Inventory, 5 Mô-Đun Nâng Cấp (`212`–`216`), `mana_pylon_node` (`24m/16m`) & `magitech_sprinkler` (`16 cây/100t`). | **`KEEP_OFFICIAL`** |
| 08 | `07_STRUCTURES_AND_WORLDGEN.md` | Authoritative SSOT #07 | 4 Cấu trúc Vanilla cải tạo, 10 Công trình/Dungeon Custom, 4 Điểm tụ linh, Cổng Vết Nứt (T1–T5) & Dimension `arcanaworld:rift_arena`. | **`KEEP_OFFICIAL`** |
| 09 | `08_ENTITIES_MOBS_AND_BEAST_TAMING.md` | Authoritative SSOT #08 | 6 Quái tinh anh, 1 Mini-Boss (`void_stalker`), 2 World Boss 3-Phase, 3 Chủng loại Linh Thú (`Spirit Beast`), Máy trạng thái AI 9 bước & Chế Độ Song Thú `1.35x`. | **`KEEP_OFFICIAL`** |
| 10 | `09_PROFESSIONS_AND_SKILL_TREES.md` | Authoritative SSOT #09 | 4 Đại Nghề Đô Thị (`36 Perks` từ Lv 1–100 không cộng chỉ số chiến đấu thô), kinh tế chống exploit & Giao diện NPC 3-Tab. | **`KEEP_OFFICIAL`** |
| 11 | `10_BIOMES_CATALOG.md` | Authoritative SSOT #10 | Thuật toán `Region Hash Gate` + `6D Multi-Noise` khóa diện tích dị biến `10.8%` ($\le 12.0\%$), 8 Quần xã Overworld + 1 Quần xã Đấu trường (`arcanaworld:rift_arena_biome`). | **`KEEP_OFFICIAL`** |
| 12 | `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` | Governance Rules | Văn bản quy tắc cải tiến gốc (`IMP-001`..`IMP-020`), Decision Gates cho `TBD-02-01`..`04`, hợp đồng triển khai AI và 22 điều cấm vi phạm. | **`KEEP_OFFICIAL`** |
| 13 | `SYSTEM_ARCHITECTURE.md` | Architecture Spec | Kiến trúc kỹ thuật 8 tầng, cấu trúc package Java 21 / Fabric 1.21.1, Networking C2S/S2C, Persistence, Event Lifecycle & Tick Budget. | **`KEEP_OFFICIAL`** |
| 14 | `DESIGN_DECISION_LOG.md` | Decision Log | Nhật ký truy vết toàn diện `IMP-001`..`IMP-020`, lịch sử `Supersedes` và cổng quyết định `TBD-02-01`..`04`. | **`KEEP_OFFICIAL`** |
| 15 | `DOCUMENT_AUDIT.md` | Audit Report | Báo cáo kiểm toán tài liệu theo mã phát hiện (`AUD-001`..`020` & `A-01`..`A-10`), phân loại lỗi và trạng thái xác minh. | **`KEEP_OFFICIAL`** |
| 16 | `DOCUMENT_VALIDATION_REPORT.md` | Validation Report | Báo cáo kiểm chứng tách biệt 5 tầng (`DOC`, `STATIC`, `BUILD`, `RUNTIME`, `MULTIPLAYER`), Regression Suite & Release Gate. | **`KEEP_OFFICIAL`** |
| 17 | `schemas/item_definition.schema.json` | JSON Schema | Schema kiểm chứng cấu trúc dữ liệu của 216 Vật phẩm. | **`KEEP_OFFICIAL`** |
| 18 | `schemas/machine_definition.schema.json` | JSON Schema | Schema kiểm chứng cấu trúc dữ liệu của 19 Khối máy móc. | **`KEEP_OFFICIAL`** |
| 19 | `schemas/skill_definition.schema.json` | JSON Schema | Schema kiểm chứng cấu trúc dữ liệu của 68 Kỹ năng chủ động. | **`KEEP_OFFICIAL`** |
| 20 | `scripts/validate_docs.py` | Validation Script | Công cụ kiểm tra tĩnh tự động (`STATIC_VALIDATED`) xác nhận 0 lỗi trùng ID, 0 lệch con số tổng hợp và 0 đường dẫn hỏng. | **`KEEP_OFFICIAL`** |

### 2.2. Các Tập Tin Cấu Hình Gốc & Bộ Kế Hoạch Triển Khai (`d:\rpg-mod\`)
- **`d:\rpg-mod\README.md`:** **`KEEP_OFFICIAL` (Cần cập nhật nội dung)** — Hiện tại `README.md` (`2,424 B`) vẫn đang trỏ link tới các file v1.0 cũ (`docs/00-architecture-and-index.md`..`docs/04-mana-and-cultivation-spec.md`) và ghi 28 hệ / 12 cảnh giới cũ. Khi bước vào pha thực thi, cần cập nhật `README.md` trỏ trực tiếp về `docs/integrated_rework/00_MASTER_INDEX.md`.
- **`d:\rpg-mod\build.gradle`, `gradle.properties`, `settings.gradle`, `gradlew`, `gradlew.bat`:** **`KEEP_OFFICIAL`** — Cấu hình build Gradle chuẩn của dự án Fabric 1.21.1.
- **`d:\rpg-mod\docs\implementation_plan\00_MASTER_EXECUTION_PLAN.md`..`06_ASSET_CREATION_PLAN.md`:** **`KEEP_OFFICIAL`** — Bộ kế hoạch triển khai tổng thể của dự án.

---

## 3. NHÓM 2: `DELETE_SUPERSEDED` — ĐỀ XUẤT XÓA SAU KHI CHỦ DỰ ÁN DUYỆT (TRÁNH LỆCH PHIÊN BẢN & DỌN RÁC)

### 3.1. Bộ Bản Sao Trùng Lặp 100% SHA-256 Ở Thư Mục Cha `d:\rpg-mod\docs\` (20 Files)
Hiện tại, toàn bộ 16 file `.md`, 3 file `schemas/*.schema.json` và 1 file `scripts/validate_docs.py` nằm trực tiếp ở `d:\rpg-mod\docs\` là **bản sao trùng khớp 100% từng byte (SHA-256 identical)** với thư mục `d:\rpg-mod\docs\integrated_rework\`.
- **Rủi ro kỹ thuật nếu giữ cả 2 nơi:** Khi lập trình viên hoặc AI Agent cập nhật một thông số trong `docs/integrated_rework/` mà quên copy ra `docs/` (hoặc ngược lại), dự án sẽ lập tức rơi vào tình trạng **Split-Brain SSOT (2 nguồn dữ liệu mâu thuẫn nhau)**.
- **Danh sách 20 file trùng lặp tại `d:\rpg-mod\docs\` đề xuất xóa để chỉ giữ duy nhất bộ chuẩn tại `docs/integrated_rework/`:**
  1. `docs/00_MASTER_INDEX.md` (trùng `docs/integrated_rework/00_MASTER_INDEX.md`)
  2. `docs/01_GAME_LORE_AND_WORLD_SETTING.md`
  3. `docs/02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md`
  4. `docs/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md`
  5. `docs/04_WEAPONS_TOOLS_FORGING_ENCHANTING.md`
  6. `docs/05_MATERIALS_AND_ITEM_CATALOG.md`
  7. `docs/06_BLOCKS_AND_MAGITECH_MACHINES.md`
  8. `docs/07_STRUCTURES_AND_WORLDGEN.md`
  9. `docs/08_ENTITIES_MOBS_AND_BEAST_TAMING.md`
  10. `docs/09_PROFESSIONS_AND_SKILL_TREES.md`
  11. `docs/10_BIOMES_CATALOG.md`
  12. `docs/11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`
  13. `docs/DESIGN_DECISION_LOG.md`
  14. `docs/DOCUMENT_AUDIT.md`
  15. `docs/DOCUMENT_VALIDATION_REPORT.md`
  16. `docs/SYSTEM_ARCHITECTURE.md`
  17. `docs/schemas/item_definition.schema.json`
  18. `docs/schemas/machine_definition.schema.json`
  19. `docs/schemas/skill_definition.schema.json`
  20. `docs/scripts/validate_docs.py`

### 3.2. File Báo Cáo Review Đã Tích Hợp Xong 100% Vào `v2.2.0` (1 File)
| Đường Dẫn File | Kích Thước | Lý Do Đề Xuất `DELETE_SUPERSEDED` |
| :--- | :---: | :--- |
| `docs/ARCANA_WORLD_FULL_DOCUMENT_REVIEW_AND_RECOMMENDATIONS.md` | `84,912 B` | Toàn bộ 10 vấn đề P0 (`A-01`..`A-10`), các yêu cầu Schema/State Machine P1 và Glossary/Benchmark P2 trong báo cáo review này đã được tích hợp 100% vào bộ `docs/integrated_rework/` (`v2.2.0`) và được ghi nhận đầy đủ trong `DOCUMENT_AUDIT.md` & `DESIGN_DECISION_LOG.md`. |

### 3.3. Các File `.txt` Cắt Dán Nháp & Script Tạm Ở Thư Mục Gốc `d:\rpg-mod\` (9 Files/Folders)
| STT | Đường Dẫn File Ở Gốc (`d:\rpg-mod\...`) | Kích Thước | Nội Dung Thực Tế & Lý Do Đề Xuất `DELETE_SUPERSEDED` |
| :-: | :--- | :---: | :--- |
| 1 | `cultivation_spec_snippet.txt` | `4,877 B` | Đoạn văn bản cắt tạm từ `04-mana-and-cultivation-spec.md` cũ (12 cảnh giới cũ). Đã lỗi thời hoàn toàn. |
| 2 | `fire_headers.txt` | `1,158 B` | Danh sách tiêu đề grep tạm từ file kỹ năng Hỏa cũ. |
| 3 | `matches.txt` | `12,840 B` | Kết quả chạy grep tạm thời khi tìm kiếm từ khóa trong repo. |
| 4 | `missing_items_list.txt` | `3,412 B` | Danh sách nháp các item thiếu icon ở giai đoạn kiểm tra sơ bộ trước đây. |
| 5 | `realms_table.txt` | `2,190 B` | Bảng nháp cảnh giới tu luyện cũ. |
| 6 | `sample_skill_01.txt` | `1,845 B` | Đoạn trích nháp 1 kỹ năng cũ. |
| 7 | `schools_list.txt` | `980 B` | Danh sách 28 hệ ma pháp cũ. |
| 8 | `check_needs.py` | `2,310 B` | Script Python dùng 1 lần để quét danh sách file `.jpg`/`.png` trong `assets/texture/items/`. |
| 9 | `__pycache__/` | Thư mục | Bytecode cache sinh ra bởi Python ở thư mục gốc. |

### 3.4. Các File Sao Lưu Tạm (`.bak` / `.v1.bak`) Trong `d:\rpg-mod\src\` (9 Files)
| STT | Đường Dẫn File Trong `src/` | Kích Thước | Lý Do Đề Xuất `DELETE_SUPERSEDED` |
| :-: | :--- | :---: | :--- |
| 1 | `src/main/java/com/arcanaworld/client/vfx/FireClientVfxRenderer.java.bak` | `98,412 B` | Bản backup cũ của `FireClientVfxRenderer.java` nằm lẫn trong cây mã nguồn Java. |
| 2 | `src/main/java/com/arcanaworld/client/vfx/FireClientVfxRenderer.java.v1.bak` | `85,120 B` | Bản backup v1 cũ của `FireClientVfxRenderer.java`. |
| 3 | `src/main/java/com/arcanaworld/client/vfx/WaterClientVfxRenderer.java.bak` | `31,204 B` | Bản backup cũ của `WaterClientVfxRenderer.java`. |
| 4 | `src/main/java/com/arcanaworld/magic/SkillGeometry.java.bak` | `14,520 B` | Bản backup cũ của `SkillGeometry.java`. |
| 5 | `src/main/java/com/arcanaworld/registry/SkillRegistry.java.bak` | `28,910 B` | Bản backup cũ của `SkillRegistry.java` (chứa 24 kỹ năng Hỏa/Thủy cũ). |
| 6 | `src/main/resources/assets/arcanaworld/textures/vfx/fire/magic_formation_core.png.bak` | `16,495 B` | Bản backup ảnh VFX nằm trong `src/main/resources` (bị đóng gói thừa vào file `.jar`). |
| 7 | `src/main/resources/assets/arcanaworld/textures/vfx/fire/magic_formation_core.png.v1.bak` | `3,352 B` | Bản backup v1 ảnh VFX nằm trong `src/main/resources`. |
| 8 | `src/main/resources/assets/arcanaworld/textures/vfx/fire/magic_formation_runes.png.bak` | `48,087 B` | Bản backup ảnh VFX nằm trong `src/main/resources`. |
| 9 | `src/main/resources/assets/arcanaworld/textures/vfx/fire/magic_formation_runes.png.v1.bak` | `5,545 B` | Bản backup v1 ảnh VFX nằm trong `src/main/resources`. |

### 3.5. Các Tài Liệu Lịch Sử Đã Lỗi Thời & File Word (`.docx`) Trùng Lặp Trong `docs/archive_old_docs/` (74 Files)
| Cụm Thư Mục / Đường Dẫn (`docs/archive_old_docs/...`) | Số Lượng File | Chi Tiết Các File Bên Trong | Lý Do Đề Xuất `DELETE_SUPERSEDED` |
| :--- | :---: | :--- | :--- |
| **1. Bộ Spec v1.0 gốc đã lỗi thời:**<br>`00-architecture-and-index.md`<br>`01-schools-and-elemental-laws.md`<br>`02-skill-system-and-vfx-spec.md`<br>`03-combat-and-damage-spec.md`<br>`04-mana-and-cultivation-spec.md`<br>`IMPLEMENTATION_CHANGELOG.md` | **6 files** | Thiết kế thế hệ đầu tiên (28 hệ, 12 cảnh giới tuần tự, 24 kỹ năng mỗi hệ). | Đã bị thay thế hoàn toàn bởi kiến trúc 17 Hệ, 3 Trục Tiến Trình Độc Lập và 68 Kỹ năng chủ động trong `docs/integrated_rework/00..11`. Giữ lại dễ gây nhầm lẫn cho AI Agent khi tìm kiếm file. |
| **2. Bản sao lưu trước khi áp dụng IMP-11:**<br>`docs/archive_old_docs/pre_imp11_backup/` | **12 files** | `00_MASTER_INDEX.md` đến `10_BIOMES_CATALOG.md` + `ARCANA_WORLD_COMPLETE_REWORK_MASTER_DESIGN.md` (phiên bản `v2.0.0` trước khi đồng bộ `IMP-001`..`IMP-020` và trước khi sửa 10 lỗi P0 `A-01`..`A-10`). | Vẫn chứa các cơ chế đã bị cấm ở `v2.2.0` (như `Tier Multiplier 1.0x..3.8x`, `Unbreakable 100%`, tất cả 17 nội tại đều là Triggered, thiếu trần OOC Regen `+150%`). Lịch sử thay đổi đã được lưu đầy đủ trong `DESIGN_DECISION_LOG.md`. |
| **3. Bản thảo Word Rework gốc:**<br>`docs/archive_old_docs/rework/` | **2 files** | `Arcana World — Tài Liệu Thiết Kế Tổng Thể (Rework).docx` và bản sao. | Đã được chuyển đổi và nâng cấp toàn diện thành bộ Markdown `v2.2.0` trong `docs/integrated_rework/`. |
| **4. Các file Word kỹ năng 28 hệ cũ & bản tải trùng `(1)..(7)`:**<br>`docs/archive_old_docs/skills/*.docx` | **36 files** | Các file `.docx` mô tả 28 hệ cũ, bao gồm hàng loạt file trùng lặp do trình duyệt tải về nhiều lần như `... (1).docx`, `(2).docx` .. `(7).docx`. | Định dạng nhị phân `.docx` trùng lặp nhiều bản và thuộc thiết kế 28 hệ cũ đã bãi bỏ. |
| **5. Các file `.md.docx` trong thư mục con:**<br>`docs/archive_old_docs/skills/schools/*.md.docx` | **12 files** | 12 file Word mang đuôi kép `.md.docx` của các hệ ma pháp cũ. | Đã được thay thế hoàn toàn bởi `03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md` (`v2.2.0`). |

---

## 4. NHÓM 3: `REVIEW_BEFORE_DELETE` — CÁC TÀI LIỆU CÓ THÔNG TIN KỸ THUẬT / TOÁN HỌC / 3D RIGGING ĐỘC NHẤT CẦN CHỦ DỰ ÁN QUYẾT ĐỊNH

Qua đối chiếu chuyên sâu từng dòng giữa `docs/archive_old_docs/` và bộ `docs/integrated_rework/`, có **8 file tài liệu `.md` và 2 file ảnh Sprite Atlas `.png`** chứa các **thông số toán học, thuật toán dựng lưới 3D (Procedural Mesh Rendering), cấu trúc xương (Bone Hierarchy) và quy chuẩn bảng màu** rất giá trị cho giai đoạn lập trình Client/Renderer mà bộ đặc tả gameplay `docs/integrated_rework/` không chép lại chi tiết:

| STT | Đường Dẫn File (`docs/archive_old_docs/...`) | Thông Tin Kỹ Thuật Độc Nhất Bên Trong File | Khuyến Nghị Xử Lý Cho Chủ Dự Án |
| :-: | :--- | :--- | :--- |
| **01** | `FIRE_SKILLS_CODE_AND_VFX_IMPLEMENTATION.md` | Chứa **công thức toán học và thuật toán dựng lưới 3D của 7 hàm vẽ trong `FireClientVfxRenderer.java`**: `drawGroundDecal`, `drawBillboardCross`, `drawTaperedCylinder`, `drawProceduralSphere`, `drawProceduralHemisphere`, `drawFlatRing`, `drawRibbonSegment`, kèm cách nối quỹ đạo Spline cho `FlameSerpentBbModel.java`. | **GIỮ LẠI LÀM PHỤ LỤC KỸ THUẬT** (`docs/technical_appendices/VFX_3D_RENDERER_MATH_REFERENCE.md`) để tái sử dụng 7 hàm vẽ mesh 3D này cho toàn bộ 68 kỹ năng của 17 hệ! |
| **02** | `WATER_MAGIC_IMPLEMENTATION.md` & `WATER_VFX_ASSET_MANIFEST.md` *(2 files)* | Chứa thông số shader/blend mode của `WaterClientVfxRenderer.java`, cấu trúc gói tin `WaterVfxS2CPayload` và danh mục hiệu ứng sóng nước/xoáy nước. | **GIỮ LẠI LÀM PHỤ LỤC KỸ THUẬT** (hoặc trích xuất phần thông số `WaterClientVfxRenderer` gộp vào phụ lục VFX trước khi xóa phần kỹ năng cũ). |
| **03** | `SKILL_OVERHAUL_AUDIT_2026-10-30.md` | Chứa **toán học kiểm tra va chạm hình học 3D của `SkillGeometry.java`**: công thức `OrientedBoundingBox (OBB)`, `Cone Dot-Product Check`, `Capsule/Ray Intersection`, và `Cylinder AABB Filtering` phía Server. | **GIỮ LẠI LÀM PHỤ LỤC KỸ THUẬT** (`docs/technical_appendices/SKILL_GEOMETRY_HITBOX_MATH.md`) — cực kỳ hữu ích khi lập trình Phase 3 (`Role-Based Skill Engine`). |
| **04** | `Arcana_World_Entity_Overview.md` | Chứa **sơ đồ phân cấp xương (`Bone Hierarchy`), tọa độ Pivot và danh sách tên các track hoạt ảnh (`.animation.json`)** của 4 mô hình thực thể 3D trong `assets/texture/3d/`: `black-bone-warrior` (28 bones, 6 anims), `black-hound` (20 bones, 5 anims), `ice-hound` (23 bones, 5 anims), `stone-golem` (26 bones, 5 anims). | **GIỮ LẠI LÀM PHỤ LỤC KỸ THUẬT** (`docs/technical_appendices/3D_ENTITY_RIGGING_AND_ANIMATION_SPEC.md`) để phục vụ Phase 6 & Phase 7 khi gắn Entity Renderer. |
| **05** | `arcana_world_2d_png_asset_guidelines.md` | Chứa hướng dẫn chi tiết về độ tương phản viền (`Outline Contrast`), quy tắc ánh sáng góc trên-trái `45°` và bảng màu pixel art cho 2D icon. | **GIỮ LẠI LÀM PHỤ LỤC MỸ THUẬT** hoặc tích hợp vào quy trình kiểm수 asset của `06_ASSET_CREATION_PLAN.md`. |
| **06** | `MASTER_ITEM_ASSET_AUDIT.md` & `SUMMON_CREATURE_ASSET_EXCLUSIONS.md` *(2 files)* | Ghi lại lịch sử đối chiếu các đợt tạo icon vật phẩm đợt đầu và lý do loại trừ các mẫu quái triệu hồi không hợp lệ. | Đã được bao phủ đầy đủ và chi tiết hơn trong `02_ASSET_INVENTORY_AND_MIGRATION.md` mới; chủ dự án có thể chọn **XÓA** hoặc chuyển vào `assets_archive/`. |
| **07** | `skills/Aquatic Magic VFX Sprite Atlas.png` & `skills/Wind Magic Skills Sprite Atlas.png` *(2 files)* | Hai tấm bảng tổng hợp Sprite Atlas mẫu cho hiệu ứng hệ Thủy và hệ Phong. | **DI CHUYỂN SANG `assets_archive/legacy_assets/vfx/`** để làm tư liệu tham khảo màu sắc khi vẽ VFX hệ Thủy và hệ Phong. |

---

## 5. QUY TRÌNH THỰC THI DỌN DẸP AN TOÀN SAU KHI ĐƯỢC PHÊ DUYỆT (POST-APPROVAL EXECUTION WORKFLOW)

Khi chủ dự án phê duyệt kế hoạch này, quá trình dọn dẹp sẽ được thực hiện theo 4 bước an toàn tuyệt đối sau:

1. **Bước 1 — Bảo tồn các Phụ lục Kỹ thuật (`REVIEW_BEFORE_DELETE` được chọn giữ):**
   - Tạo thư mục `d:\rpg-mod\docs\technical_appendices\` và di chuyển các file toán học VFX (`FIRE_SKILLS_CODE_AND_VFX_IMPLEMENTATION.md`), hình học Hitbox (`SKILL_OVERHAUL_AUDIT_2026-10-30.md`), cấu trúc xương Entity 3D (`Arcana_World_Entity_Overview.md`) và hướng dẫn pixel art (`arcana_world_2d_png_asset_guidelines.md`) vào đó, thêm ghi chú rõ ở đầu mỗi file: *"Tài liệu tham khảo toán học Render/Geometry/Rigging — Mọi thông số баланс, Mana, CD và danh sách kỹ năng phải tuân theo `docs/integrated_rework/`"*.
2. **Bước 2 — Cập nhật `README.md` ở gốc dự án:**
   - Sửa lại các đường dẫn trong `d:\rpg-mod\README.md` trỏ thẳng về `docs/integrated_rework/00_MASTER_INDEX.md` và `docs/implementation_plan/00_MASTER_EXECUTION_PLAN.md`.
3. **Bước 3 — Xóa bỏ các bản sao trùng lặp SHA-256 và file rác (`DELETE_SUPERSEDED`):**
   - Xóa 20 file trùng lặp ở `docs/` (để `docs/integrated_rework/` là SSOT duy nhất), xóa 7 file `.txt` nháp + `check_needs.py` + `__pycache__/` ở gốc, xóa 9 file `.bak` trong `src/`, và xóa các file `.docx` / tài liệu v1.0 đã lỗi thời trong `docs/archive_old_docs/`.
4. **Bước 4 — Chạy Kiểm chứng Tĩnh (`Static Validation`):**
   - Chạy `python docs/integrated_rework/scripts/validate_docs.py` để xác nhận 100% liên kết nội bộ trong `docs/integrated_rework/` hoạt động hoàn hảo sau khi dọn dẹp.
