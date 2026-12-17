# ARCANA WORLD — NHẬT KÝ QUYẾT ĐỊNH THIẾT KẾ, TRUY VẾT LỊCH SỬ & CỔNG QUYẾT ĐỊNH TBD (DESIGN_DECISION_LOG)

> **OAD-R2-02 / Remake precedence — 2026-12-15:** Last Stand chỉ là shield sau nonfatal threshold crossing. Fatal chain: **Light → Phoenix → Vanilla Totem → Death**. Mô tả cũ có Last Stand trong chuỗi chí tử đã bị thay thế. Với remake, dùng TC-05 schema221/world mới và TC-04 protocol1; schema220/alias migration cũ chỉ là reference. Authority hiện hành: `docs/DEVELOPMENT_ROADMAP.md` và SSOT chuyên ngành; không khôi phục hợp đồng Remake đã xóa. Không coi báo cáo DOC/STATIC lịch sử là runtime acceptance.

**Design Status:** Owner Approved cho OAD-R1A-01..08; các TBD phụ được theo dõi riêng.
**Parameter Status:** FINAL / STARTING_VALUE / TBD theo từng quyết định.
**Implementation Status:** DOC_RECONCILED; gameplay chưa triển khai theo contract mới.

## R1A — Owner Approved, 2026-12-15

### OAD-R2-03 — Giữ toàn bộ 38 infusion ID (Owner Approved, 2026-12-15)

Owner chọn giữ đầy đủ **A5+B8+C5+D5+E5+F5+G5 = 38 ID** đang được mô tả trong File04 §5.3.
Supersedes tổng đếm35 trong các bản tổng hợp cũ, không loại bất kỳ ID nào.
Mỗi ID cần effect/condition/formula/cap/interaction và test requirement riêng; metadata không đồng nghĩa execution hoàn tất.
Khi danh mục khác lệch tổng, bảo toàn mọi nội dung đã thiết kế và lập conflict; không tự cắt ID để khớp headline.

### OAD-R2-04 — Tên theo chức năng và domain (Owner Approved, 2026-12-15)

Source/resource/tài liệu đặc tả lâu dài đặt tên theo trách nhiệm, không theo phase.
Java PascalCase; method/field camelCase; constant UPPER_SNAKE_CASE; package lowercase;
resource lowercase_snake_case theo Fabric. Không tự đổi registry/save/network identity hoặc asset được bảo vệ.
R0–R9 chỉ dùng cho báo cáo lịch sử, tracker, evidence, branch/tag. Không xóa tài liệu gốc.
Quy chuẩn hiện hành: `docs/remake/NAMING_AND_PROJECT_STRUCTURE_STANDARD.md` từ repository root.

### OAD-R2-02 — Last Stand là shield phòng thủ, không phải cứu mạng (Owner Approved, 2026-12-15)

Nguồn: quyết định trực tiếp của Owner trong chat R2 Completion Audit, ngày 2026-12-15.
Supersedes phần Last Stand của OAD-R1A-06, File 02 §6.2, File 03 §2.1,
File 04 §5.3 C5, Architecture §4.2, Technical Contract TC-06 và các mô tả trái tương ứng.

- Chỉ kích hoạt sau sát thương khi HP đi từ **>=20% xuống <20% Max HP** và người chơi vẫn sống.
- Shield = **15% Max HP**, tồn tại **80 ticks / 4 giây**, ICD riêng **3600 ticks / 180 giây**.
- Không hồi sinh, giữ 1 HP, hủy sát thương chí tử, cộng dồn hoặc làm mới trong ICD.
- Tháo giáp, đổi dimension, reconnect và restart không reset ICD. Dùng persisted logical ticks.
- Chỉ nhận typed infusion component trên giáp đang mặc, không display name.
- Shield đã có hấp thụ sát thương sau armor/effects, trước Vanilla absorption và HP;
  lượng shield riêng không ghi đè absorption của potion/Totem. Đây là thứ tự kỹ thuật hiện thực hóa absorption, không thêm nguồn cứu mạng.
- Fatal chain chính thức: **Light Passive → Phoenix → Vanilla Totem → Death**.
  Light/Phoenix giữ ICD riêng900s; Totem theo Vanilla; rescue grace200ticks giữ nguyên và không phải bất tử.
  Shield không tạo hoặc tiêu rescue grace, không phát sinh từ HP sau hồi sinh.

Quyết định đóng REC-31 về thiết kế; không tự đóng runtime, multiplayer, persistence/crash hay performance gates.

### OAD-R2-01 — Phoenix eligible slots (Owner Approved, 2026-12-15)

Owner chọn trong chat: **Trong túi đồ hoặc hai tay; không cần slot phụ kiện**. Eligible là main inventory (gồm ô main-hand đang chọn) và offhand; không suy armor/accessory là slot hợp lệ. `FINAL` cho eligibility; giữ OAD-R1A-01: hồi30%MaxHP,consume1charm khi thực sự kích hoạt,ICDriêng900s,không consume khi nguồn trước cứu. Supersedes TBD-PHX-SLOT; không thay các gate arena/recall. Runtime tìm exact registryID, không dùng tên hiển thị.

R1B technical design: `docs/remake/TECHNICAL_CONTRACT.md` (đường dẫn từ repository root), TC-01..10. Báo cáo nghiệm thu và gate: `docs/remake/R1B_ACCEPTANCE_REPORT.md`. Contract mới áp dụng cho remake, chưa thay runtime implementation; khi có TBD phụ phải tuân scope gate, không suy từ các mô tả legacy. Giữ server authority và OAD-R1A-01..08 là nguồn quyết định gameplay.

Owner đã duyệt `OAD-R1A-01`..`08` trong `DESIGN_DECISION_LOG.md`; các quyết định này supersede những đoạn cũ trái nội dung tương ứng, kể cả đoạn đang mang nhãn LOCKED. Tham chiếu catalog bằng registry ID; số thứ tự chỉ phục vụ tra cứu. Đây là phê duyệt thiết kế/phạm vi, chưa phải runtime validation.

Phoenix30%/1bùa/ICDriêng900s; collar5blocks/15HPphút/nonstack; insurance500₳ (STARTING_VALUE), atomic once; dual-beastLv100/khác vai trò/1.35x; arenaALIVE/DOWNED/DEAD/OBSERVER với1revive3.5s/35%mana/40%HP; lifesaving3nguồn/200ticks grace/ICDriêng; LastStand shield riêng theo OAD-R2-02; taming2.5s/1.5s; phát triển world mới, giữ saves/aliases. Các policy phụ chưa duyệt vẫn TBD và không được mã hóa thành mặc định ẩn. Chi tiết và phạm vi chặn xem `docs/remake/TECHNICAL_CONTRACT.md` từ repository root.

### Quyết định Owner và precedence

Nguồn: yêu cầu trực tiếp trong chat ngày 2026-12-15, attachment `092403b8-3cb3-4faa-af70-91a898577ed9`.

| ID | Chủ đề | Status | Quyết định |
|---|---|---|---|
| OAD-R1A-01 | Phoenix | FINAL | 30% Max HP; tiêu hao đúng 1 bùa chỉ khi Phoenix kích hoạt thành công; ICD riêng 900s; không tiêu hao nếu nguồn ưu tiên cao hơn đã kích hoạt. |
| OAD-R1A-02 | Healing Collar | FINAL | Bán kính 5 blocks, trần 15 HP/phút; nhiều aura không cộng dồn vượt trần. |
| OAD-R1A-03 | Life Insurance | FINAL mechanics / STARTING_VALUE price | 500 Arcana Credits mỗi tử trận được bảo hiểm; atomic debit đúng một lần; không đủ tiền áp dụng penalty thường. Phạm vi ordinary death vs arena death xem TC-06; không trừ ở DOWNED. Giá có thể cân bằng lại theo gameplay evidence. |
| OAD-R1A-04 | Dual Spirit Beast | FINAL | Rift Stalker Lv100; hai vai trò khác nhau; shared budget1.35x, mỗi thú67.5% HP/Damage. Summon/recall không được tạo thêm HP hoặc hồi máu miễn phí. |
| OAD-R1A-05 | Arena co-op | FINAL approved behavior / TBD unresolved policy | ALIVE/DOWNED/DEAD/OBSERVER; xử lý rescue trước DOWNED. Một teammate revive thành công mỗi thành viên mỗi arena session; 3.5s,35%MaxMana người cứu, trở lại40%MaxHP. DOWNED không là actual death; DEAD cấm re-entry session; Solo giữ nguyên. Timeout/wipe/disconnect/penalty/reward cần contract rõ; các giá trị mới chưa duyệt để TBD. |
| OAD-R1A-06 | Atomic lifesaving | PARTIALLY SUPERSEDED BY OAD-R2-02 | Current: Light Passive→Phoenix→Vanilla Totem→Death; grace200ticks không bất tử; Light/Phoenix ICD900s, Totem Vanilla. Last Stand là shield riêng ICD180s, không tham gia fatal rescue. Giữ persistence qua lifecycle. Lịch sử nguyên bản xem git6edfb34. |
| OAD-R1A-07 | Taming | FINAL timing / existing conditions retained | 2.5s mặc định,1.5s với perk; giữ điều kiện HP/giới hạn hiện hành. Command24/36 blocks khác recall128 blocks và teleport policy; không suy đồng nhất các range. |
| OAD-R1A-08 | Save scope | APPROVED SCOPE | Ưu tiên world mới; remake hiện tại không yêu cầu triển khai migration save cũ; không xóa world/baseline/asset nguồn/alias. Release chưa cam kết tương thích save cũ. Save schema và network protocol là hai contract độc lập. |

Supersedes các mô tả cũ trái quyết định tương ứng. Những chi tiết chưa owner duyệt được tách thành TBD trong Technical Contract; không tự thay đổi tám quyết định trên.

> **R1A — 2026-12-15:** Baseline đang đối soát; nhãn LOCKED/DOC_PASS/STATIC_PASS lịch sử chưa chứng minh đã hết mâu thuẫn. Sổ đối soát hiện hành nằm tại đường dẫn từ repository root: `docs/remake/R1A_RECONCILIATION.md`. Các mục WAIT_OWNER chưa được phép trở thành hằng số hoặc hành vi triển khai.
**Phiên bản tài liệu:** 2.2.0 — Full Traceability Decision Log (`IMP-001`..`IMP-020` + `A-01`..`A-10` Resolved)  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Trạng thái Thiết kế (Design Status):** `LOCKED_WITH_TBD` (20 `IMP` đã khóa + 4 `TBD` có Decision Gate rõ ràng)  
**Trạng thái Thông số (Parameter Status):** `FINAL` · `STARTING_VALUE` · `TBD` · `DEPRECATED`  
**Trạng thái Kiểm chứng (Validation Status):** `DOC_VALIDATED` · `STATIC_VALIDATED`

---

## 1. PHÂN LOẠI TRẠNG THÁI QUYẾT ĐỊNH & QUY TẮC TRUY VẾT (`DECISION GOVERNANCE`)

Mọi quyết định trong dự án bắt buộc phân biệt rõ giữa **quyết định kiến trúc đã khóa (`LOCKED`)**, **thông số cân bằng khởi điểm (`STARTING_VALUE`)** và **câu hỏi thiết kế còn mở (`TBD`)**:

| Nhãn Trạng Thái | Định Nghĩa Chính Xác | Quy Tắc Bắt Buộc Đối Với AI & Kỹ Sư |
| :--- | :--- | :--- |
| **`LOCKED (FINAL)`** | Quyết định thiết kế hoặc hằng số giới hạn đã chốt cứng. | Không được tự ý thay đổi, xóa bỏ hoặc ghi đè bằng phương án khác. |
| **`LOCKED (STARTING_VALUE)`**| Cơ chế đã khóa cứng, nhưng con số cụ thể là giá trị khởi điểm để prototype và kiểm thử. | Lập trình đúng con số khởi điểm thông qua cấu hình/data-driven; không tự ý nâng lên `FINAL` khi chưa có dữ liệu `RUNTIME_VALIDATED`. |
| **`PRESERVED`** | Hệ thống có giá trị cao từ bản thiết kế gốc được bảo toàn bản chất. | Giữ nguyên trải nghiệm cốt lõi và kết nối với các trần cân bằng mới. |
| **`REVISED`** | Cơ chế đã được điều chỉnh để xóa bỏ xung đột giữa các tài liệu chuyên ngành. | Áp dụng phiên bản đã hiệu chỉnh tại file SSOT tương ứng. |
| **`TBD`** | Chưa chốt phương án cuối cùng; đang nằm tại Cổng Quyết Định (Decision Gate). | Đọc rõ Phase nào bị chặn; nếu cần code prototype trước khi chốt, phải đặt trong hằng số cấu hình có gắn cờ `TODO_TBD` và báo cáo rõ. |
| **`DEPRECATED`** | Quy tắc cũ đã bị thay thế bởi một quyết định mới (`Supersedes`). | Tuyệt đối không lấy lại quy tắc `DEPRECATED` từ tài liệu cũ để code. |

---

## 2. BẢNG TRUY VẾT TOÀN DIỆN 20 QUYẾT ĐỊNH CẢI TIẾN (`IMP-001` ĐẾN `IMP-020`)

Bảng dưới đây ghi nhận đầy đủ 12 trường truy vết chuẩn cho toàn bộ 20 quyết định cải tiến (`Ngày cập nhật chuẩn: 2026-11-18`):

| Mã ID & Trạng Thái | Vấn Đề Gốc & Phương Án Cân Nhắc | Quyết Định Cuối Cùng, Lý Do & Hệ Quả (Trade-offs) | Supersedes (Thay Thế Quy Tắc Cũ) | File SSOT & File Phụ Thuộc | Mã Test Nghiệm Thu |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`IMP-001`**<br>`LOCKED (FINAL)` | **Vấn đề:** Ép cả 17 hệ dùng chung 1 khuôn mẫu `Triggered Passive` gây trùng lặp lối chơi.<br>**Phương án:** (A) Giữ 17 Triggered; (B) Chia thành nhiều kiến trúc theo bản sắc hệ. | **Chọn (B):** Bãi bỏ bắt buộc `Triggered Passive` đồng loạt; thiết kế theo bản sắc từng hệ.<br>*Hệ quả:* Tăng chiều sâu 17 hệ; cần interface vòng đời 5 bước trên Server. | Thay thế `v2.0-PAS-UNIFORM` (17 Triggered Passives có ICD). | **SSOT:** [03_MAGIC_SCHOOLS...](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md)<br>**Dep:** `00`, `ARCH`, `11` | `PAS-TEST-01`..`10` |
| **`IMP-002`**<br>`LOCKED (FINAL)` | **Vấn đề:** Một số bản nháp biến Nội tại thành kỹ năng chủ động thứ 5.<br>**Phương án:** (A) 5 Active Skills; (B) 3 Thường + 1 Ultimate + 1 Passive. | **Chọn (B):** Mỗi hệ có đúng **3 Active Skills + 1 Ultimate + 1 Passive** (Tổng **68 Active Skills** + **17 Passives**).<br>*Hệ quả:* Giữ gọn thanh phím bấm và ngân sách Mana. | Thay thế `v1.0-5TH-ACTIVE-SKILL`. | **SSOT:** [03_MAGIC_SCHOOLS...](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md)<br>**Dep:** `00`, `02`, `11` | `PAS-TEST-01` |
| **`IMP-003`**<br>`LOCKED (STARTING_VALUE)` | **Vấn đề:** Cần phân nhóm kỹ thuật rõ ràng cho 17 Nội tại.<br>**Phương án:** (A) Tự do 17 kiểu rời rạc; (B) Chuẩn hóa 4 Kiến trúc A/B/C/D. | **Chọn (B):** Áp dụng **4 Kiến trúc Nội tại**: `Type A (Always Active)`, `Type B (Manual Stance — CD 6.0s–8.0s, 0 Mana)`, `Type C (Conditional Reaction)`, `Type D (Accumulation / Triggered)`. | Thay thế `v1.0-STANCE-FULL-SKILL-SWAP` và `v2.0-NO-STANCE`. | **SSOT:** [03_MAGIC_SCHOOLS...](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md)<br>**Dep:** `02`, `ARCH`, `11` | `PAS-TEST-01`..`04` |
| **`IMP-004`**<br>`LOCKED (FINAL)` | **Vấn đề:** Nguy cơ AI tự đổi loại Nội tại của hệ vì lý do dễ code.<br>**Phương án:** (A) Tùy chọn; (B) Khóa bảng phân bổ 17 hệ. | **Chọn (B):** Khóa cứng phân bổ: **Type A (4):** `fire`, `wind`, `poison`, `spatial`; **Type B (4):** `metal` (`6s`), `shadow` (`8s`), `sound` (`6s`), `gravity` (`7s`); **Type C (6):** `water`, `earth`, `plant`, `ice`, `light`, `blood`; **Type D (3):** `lightning`, `chrono`, `chaos`. | Thay thế mọi bảng phân loại nội tại trước `v2.1.0`. | **SSOT:** [03_MAGIC_SCHOOLS...](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md)<br>**Dep:** `ARCH`, `11` | `PAS-TEST-01`..`10` |
| **`IMP-005`**<br>`LOCKED (FINAL)` | **Vấn đề:** Nhánh Mastery Utility giảm `15% ICD` làm các nội tại cứu mạng/nổ kích hoạt quá dày.<br>**Phương án:** (A) Giảm xuống 5%; (B) Xóa hoàn toàn giảm ICD. | **Chọn (B):** **Cấm tuyệt đối Mastery giảm Internal Cooldown (`ICD`) của Nội tại hoặc cơ chế cứu mạng.** Nhánh Utility chỉ tăng tiện ích/tầm dò hoặc giảm `1.0s` CD chuyển đổi giữa 2 trạng thái `Type B Stance`. | Thay thế `v2.0-MASTERY-ICD-REDUCTION-15`. | **SSOT:** [02_CORE...](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md) & [03_MAGIC...](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md) | `PAS-TEST-03`, `PAS-TEST-05` |
| **`IMP-006`**<br>`LOCKED (STARTING_VALUE)` | **Vấn đề:** Nhân sát thương tự động theo Tier (`1.0x..3.8x`) làm hệ Tier 4 mạnh gấp `3.8x` hệ Tier 1.<br>**Phương án:** (A) Thu hẹp hệ số; (B) Bỏ hẳn nhân sát thương theo Tier. | **Chọn (B):** **Bãi bỏ hoàn toàn `Tier Multiplier` khỏi công thức sát thương mặc định.** Dùng `FinalDamage = BaseDamage * (1 + MasteryDamageBonus) * AllowedModifiers` cân bằng theo **Vai trò (`Role`)**. Tier chỉ phản ánh độ hiếm và độ phức tạp cơ chế. | Thay thế `v2.0-TIER-DAMAGE-MULTIPLIER (1.0x..3.8x)`. | **SSOT:** [03_MAGIC_SCHOOLS...](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md)<br>**Dep:** `00`, `ARCH`, `11` | `PAS-TEST-08`, `CMB-TEST-01` |
| **`IMP-007`**<br>`LOCKED (FINAL)` | **Vấn đề:** Văn bản cũ ghi "16 vũ khí" nhưng bảng có 19 vũ khí.<br>**Phương án:** (A) Xóa 3 vũ khí về 16; (B) Giữ nguyên 19 vũ khí gốc và sửa số đếm. | **Chọn (B):** Bảo toàn toàn bộ **19 vũ khí gốc** (đối chiếu registry ID trong File 04/05; bỏ tham chiếu dải số thứ tự đã sai), không xóa hay đổi ID cũ. | Thay thế con số lỗi "16 vũ khí" ở bản `v2.0.0`. | **SSOT:** [04_WEAPONS_TOOLS...](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md)<br>**Dep:** `05`, `11` | `WPN-TEST-01` |
| **`IMP-008`**<br>`LOCKED (STARTING_VALUE)` | **Vấn đề:** Kho vũ khí thiếu các dòng Thương, Kích, Song Đao, Quyền Giáp, Nỏ, Súng Trường/Tán Xạ, Pháp Khí.<br>**Phương án:** Thêm 9 vũ khí mới phủ đủ 10 Archetypes. | **Chốt tổng số `28 Vũ khí` (`19 gốc + 9 mới`, Items `195`–`203`)** phủ kín **10 Mandatory Archetypes** (`Fast Combo`, `Heavy Impact`, `Reach & Zoning`, `Ranged Precision`, `Ranged Burst`, `Defensive Counter`, `Mobility`, `Crowd Control`, `Utility / Capture`, `Spell Catalyst`). *(Đã đồng bộ sửa lỗi ghi 27 thành 28 trên toàn bộ tài liệu theo `A-01`).* | Thay thế con số tạm "27 vũ khí" ở một số bảng tổng quan cũ (`A-01`). | **SSOT:** [04_WEAPONS_TOOLS...](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md)<br>**Dep:** `00`, `02`, `03`, `05`, `ARCH` | `WPN-TEST-01`..`04` |
| **`IMP-009`**<br>`LOCKED (FINAL)` | **Vấn đề:** Thiếu công cụ xây dựng, thu hoạch, dò Vết Nứt; nguy cơ phá block diện rộng gây lag/phá Claim.<br>**Phương án:** Mở rộng lên 17 công cụ kèm giới hạn cứng. | **Chốt `17 Công cụ sinh tồn` (`9 gốc + 8 mới`, Items `204`–`211`)**. Mọi công cụ diện rộng giới hạn cứng `9–32 blocks/lần`, kiểm tra quyền Claim, bỏ qua `BlockEntity`, không tải chunk mới và tốn độ bền/Mana. | Thay thế danh mục 9 công cụ cũ chưa có giới hạn Claim. | **SSOT:** [04_WEAPONS_TOOLS...](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md)<br>**Dep:** `05`, `11` | `WPN-TEST-04` |
| **`IMP-010`**<br>`LOCKED (FINAL)` | **Vấn đề:** Xóa bàn Enchanting Vanilla làm mất giá trị kinh nghiệm và sách phù phép Minecraft.<br>**Phương án:** Mô hình Hybrid Enchanting. | **Giữ nguyên 100% Bàn Enchanting Vanilla** cho phù phép gốc + Bổ sung **38 Phụ Gia Magitech (`Magitech Infusions`) thuộc 7 Nhóm** khảm trên `magitech_anvil` (tối đa 1–3 khe tùy Tier). | Thay thế `v1.0-REPLACE-VANILLA-ENCHANTING`. | **SSOT:** [04_WEAPONS_TOOLS...](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md)<br>**Dep:** `06`, `ARCH`, `11` | `WPN-TEST-05`..`08` |
| **`IMP-011`**<br>`LOCKED (STARTING_VALUE)` | **Vấn đề:** Phụ gia Enchant thiếu quy tắc xung khắc, dễ cộng dồn vượt trần.<br>**Phương án:** Thiết lập Compatibility & Exclusivity Matrix. | Mọi phụ gia trong 38 Enchant phải khai báo **Compatibility Matrix**, **Mutually Exclusive** (kể cả với Enchant Vanilla tương đương như `sharpness` vs `arcane_sharpness`), **Slot Cost (1–2 khe)** và chịu kiểm soát bởi **6 Global Combat Caps**. | Thay thế danh mục 13 phụ gia tự do cộng dồn cũ. | **SSOT:** [04_WEAPONS_TOOLS...](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md)<br>**Dep:** `06`, `ARCH`, `11` | `WPN-TEST-05`, `WPN-TEST-06` |
| **`IMP-012`**<br>`LOCKED (FINAL)` | **Vấn đề:** `synthetic_dragon_leather` cấp `100% Unbreakable` làm hỏng kinh tế sửa chữa/rèn ở cuối game.<br>**Phương án:** Thay bằng giảm hao mòn có trần. | **Bãi bỏ hoàn toàn `100% Unbreakable`.** Thay bằng phụ gia **`arcanaworld:eternal_temper`** (`2 Slots`): giảm **`60%` xác suất mất độ bền** (tổng kết hợp với `unbreaking` bị cắt trần cứng ở **`75%`**) và giữ trang bị ở trạng thái `Damaged (1 Durability)` khi hỏng để sửa chữa. | Thay thế `v2.0-UNBREAKABLE-DRAGON-LEATHER`. | **SSOT:** [04_WEAPONS...](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md) & [05_MATERIALS...](./05_MATERIALS_AND_ITEM_CATALOG.md)<br>**Dep:** `08`, `11` | `WPN-TEST-07` |
| **`IMP-013`**<br>`LOCKED (STARTING_VALUE)` | **Vấn đề:** Cộng dồn giảm Mana từ nhiều nguồn gây spam kỹ năng `0 Mana`; spam thuốc hồi Mana liên tục.<br>**Phương án:** Khóa trần toàn cục & cửa sổ bão hòa thuốc. | 1. **Global Mana Cost Reduction Cap = `40%`** (cộng tuyến tính trước khi áp trần).<br>2. **Quy tắc Bão Hòa Viên Nén Mana (`instant_mana_capsule` — `A-03`):** Cooldown nhóm `6.0s`; trong **cửa sổ `30.0 giây` (`600 ticks`)** trên Server: Viên 1 & 2 hồi **`100%` (`60 Mana`)**, Viên 3 & 4 hồi **`50%` (`30 Mana`)**, Viên 5+ hồi **`25%` (`15 Mana`)**. | Thay thế cộng dồn giảm Mana không trần và đồng bộ mô tả lệch `15s` vs `30s` (`A-03`). | **SSOT:** [02_CORE_SYSTEMS...](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md)<br>**Dep:** `05`, `06`, `09`, `ARCH` | `MANA-TEST-01`..`04` |
| **`IMP-014`**<br>`LOCKED (FINAL)` | **Vấn đề:** Đặt nhiều `mana_pylon_node`, `meditation_mat`, `incense`, `gathering_qi_beacon` cạnh nhau để nhân hồi Mana/giảm Mana trong chiến đấu.<br>**Phương án:** Cấm cộng dồn khối cùng loại & tách bán kính Pylon. | 1. **Out-of-Combat (OOC) Regen Bonus Cap = `+150%`**; các khối cùng loại **không cộng dồn** (chỉ lấy `max()`).<br>2. `mana_pylon_node` tách bạch **`24.0m` Cấp điện máy móc** (`30.0m` với Kỹ Sư) và **`16.0m` Hồi Mana OOC cho người chơi**; cấm tự động chunk-load.<br>3. `gathering_qi_beacon` (`-20%` Mana) **chỉ có hiệu lực khi Ngoài Giao Tranh (OOC) hoặc đánh `spirit_training_dummy`**. | Thay thế bán kính đơn của Pylon và hiệu ứng Beacon trong giao tranh. | **SSOT:** [02_CORE...](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md) & [06_BLOCKS...](./06_BLOCKS_AND_MAGITECH_MACHINES.md)<br>**Dep:** `09`, `ARCH` | `MC-TEST-04` |
| **`IMP-015`**<br>`LOCKED (FINAL)` | **Vấn đề:** `magitech_sprinkler` mô tả tăng `randomTickSpeed` dễ gây lag toàn thế giới; máy móc thiếu mô-đun nâng cấp.<br>**Phương án:** Lịch trình cục bộ + 5 Mô-đun có đánh đổi. | 1. `magitech_sprinkler` dùng **Local Crop-Growth Scheduler**: mỗi `100 ticks` (`5.0s`) chọn tối đa **16 cây chưa chín** trong vùng `9×9` để tăng trưởng, **tuyệt đối không sửa gamerule `randomTickSpeed`**.<br>2. Bổ sung **5 Mô-Đun Nâng Cấp Máy Móc** (Items `212`–`216`: `Speed`, `Efficiency`, `Capacity`, `Cooling`, `Automation`), tối đa 2 khe/máy, không gắn trùng loại. | Thay thế mô tả tăng random-tick toàn cục của Sprinkler. | **SSOT:** [06_BLOCKS_AND_MAGITECH...](./06_BLOCKS_AND_MAGITECH_MACHINES.md)<br>**Dep:** `05`, `ARCH`, `11` | `MC-TEST-05` |
| **`IMP-016`**<br>`LOCKED (STARTING_VALUE)` | **Vấn đề:** Linh Thú cộng dồn chỉ số từ cả Tiến hóa (`+50% HP`), Nghề (`+20% HP`) và Trang bị; vòng cổ hồi máu quá mạnh.<br>**Phương án:** Tách biệt 3 trụ cột Linh Thú & khóa trần vòng cổ. | 1. Chuẩn hóa thuật ngữ **`Linh Thú` (`Spirit Beast`)** (`A-05`).<br>2. **Tiến hóa Lv 50:** Mở hình thái + 1 Active Skill + tăng nền vừa phải **`+20% Max HP / +15% Base Dmg`**.<br>3. **Nghề `Rift Stalker`:** Không cộng `% HP / % Dmg` cho Linh Thú; chỉ giảm `-30%` thời gian hồi sinh (`120s -> 84s`) và tăng `+50%` tầm còi gọi.<br>4. **`healing_totem_collar` (Item 085):** Khóa trần cứng **`15 HP/phút` (`1.0 HP / 4.0s`)**, không cộng dồn. | Thay thế tiến hóa `+50% HP / +35% Dmg` và perk nghề cộng chỉ số Linh Thú cũ. | **SSOT:** [08_ENTITIES_MOBS...](./08_ENTITIES_MOBS_AND_BEAST_TAMING.md)<br>**Dep:** `05`, `09`, `11` | `PET-TEST-01`, `PET-TEST-04` |
| **`IMP-017`**<br>`LOCKED (FINAL)` | **Vấn đề:** Gọi 2 Linh Thú có sức mạnh gấp đôi ($2.0\times$); Perk nghề làm phình khe Enchant và rơi đồ Boss.<br>**Phương án:** Ngân sách Song Thú `1.35x` & kiểm toán 4 nghề. | 1. **Chế Độ Song Thú (`Dual Spirit Beast Mode`):** Dùng chung **Ngân Sách Sức Mạnh Chiến Đấu `1.35x`** — mỗi Linh Thú hoạt động ở mức **`67.5%` Max HP và `67.5%` Damage**, bắt buộc thuộc **2 vai trò khác nhau** (nếu 1 con gục, con còn lại về `100%` sau `3.0s`).<br>2. **Blacksmith `+1 Khe Phụ Gia`:** Chỉ áp dụng cho đồ **Tier 2–3**, không bao giờ vượt trần 3 khe.<br>3. **Apothecary `+15%`:** Chỉ áp dụng cho thuốc tiêu hao tự pha chế.<br>4. **Rift Stalker `+15%` Loot:** Loại trừ hoàn toàn đồ rơi độc quyền của Boss. | Thay thế chế độ 2 Linh Thú `100%` chỉ số và các Perk nghề vượt trần ở bản `v2.0.0`. | **SSOT:** [08_ENTITIES...](./08_ENTITIES_MOBS_AND_BEAST_TAMING.md) & [09_PROFESSIONS...](./09_PROFESSIONS_AND_SKILL_TREES.md) | `PET-TEST-02`, `PET-TEST-03` |
| **`IMP-018`**<br>`LOCKED (FINAL)` | **Vấn đề:** Dùng chung ID cho Dimension và Biome Đấu trường; lệch dải $Y$ của `ember_ore` giữa File `05`, `10` và `ARCH`.<br>**Phương án:** Tách ID độc lập & tách 2 Placed Features cho quặng Hỏa. | 1. Tách biệt **Dimension ID `arcanaworld:rift_arena`** và **Biome ID `arcanaworld:rift_arena_biome`**.<br>2. Chuẩn hóa 2 Placed Features cho `ember_ore` (`A-02`): **`arcanaworld:ore_ember_deep` ($Y = -64 \rightarrow -16$)** toàn thế giới và **`arcanaworld:ore_ember_barrens_exposed` ($Y = -16 \rightarrow +40$)** tại `ashen_ember_barrens`.<br>3. Khóa diện tích Biome dị biến bề mặt ở **`10.8%` ($\le 12.0\%$)** và áp dụng 4 quy tắc an toàn Boss Arena. | Thay thế `exposed_ember_vein (Y=50..90)` cũ trong `ARCH` (`A-02`) và việc gộp Dimension/Biome ID. | **SSOT:** [05](./05_MATERIALS_AND_ITEM_CATALOG.md), [07](./07_STRUCTURES_AND_WORLDGEN.md), [10](./10_BIOMES_CATALOG.md)<br>**Dep:** `00`, `ARCH` | `WG-TEST-01`..`06` |
| **`IMP-019`**<br>`LOCKED (FINAL)` | **Vấn đề:** Danh mục vật phẩm thiếu bảng phụ thuộc đầu vào/đầu ra và còn nhóm liệt kê tóm tắt.<br>**Phương án:** Lập bảng 216 Items đầy đủ + Ma trận 14 cột. | Chuẩn hóa đủ **216 Vật phẩm (`001`–`216`)** không trùng/không khuyết và thiết lập **Ma Trận Phụ Thuộc Vật Phẩm 14 Cột**, đảm bảo 0 nguyên liệu mồ côi (`orphan item`) và 0 công thức vòng lặp (`circular recipe`). | Thay thế danh mục 194 vật phẩm chưa có ma trận phụ thuộc. | **SSOT:** [05_MATERIALS_AND_ITEM...](./05_MATERIALS_AND_ITEM_CATALOG.md)<br>**Dep:** `00`, `ARCH`, `VALIDATE` | `STATIC_VALIDATED` (`validate_docs.py`) |
| **`IMP-020`**<br>`LOCKED (FINAL)` | **Vấn đề:** Thiếu hợp đồng mạng/lưu trữ Server-authoritative và nhầm lẫn giữa kiểm tra tài liệu với kiểm thử trong game (`A-06`).<br>**Phương án:** Khóa Server Authority + Tách 5 tầng Validation. | 1. **100% Server-Authoritative** cho Damage, Mana, Cooldown, Passive, Stance, Charge, Máy móc, Linh Thú, Giao dịch NPC và Boss Arena.<br>2. Tách bạch 5 tầng kiểm chứng: `DOC_VALIDATED`, `STATIC_VALIDATED`, `BUILD_VALIDATED`, `RUNTIME_VALIDATED`, `MULTIPLAYER_VALIDATED` (`A-06`). | Thay thế việc ghi `PASS` chung chung khi chưa chạy Runtime test (`A-06`). | **SSOT:** [SYSTEM_ARCHITECTURE.md](./SYSTEM_ARCHITECTURE.md) & [DOCUMENT_VALIDATION_REPORT.md](./DOCUMENT_VALIDATION_REPORT.md) | Toàn bộ Test Matrices |

---

## 3. CỔNG QUYẾT ĐỊNH CHO CÁC MỤC CÒN MỞ (`DECISION GATES FOR TBD ITEMS`)

Theo quy tắc số 21 tại Mục XIV của File `11`, AI **tuyệt đối không được tự ý biến các mục `TBD` thành hằng số cố định ẩn trong code**. Bảng dưới đây định nghĩa rõ **Phương án A/B**, **Giá trị khởi điểm tạm thời (`STARTING_VALUE` trong file Config)**, **Người có quyền chốt (Owner)** và **Phase bị chặn**:

| Mã TBD | Câu Hỏi Thiết Kế Cần Chốt | Phương Án Đang Cân Nhắc (Options A vs B) | Đề Xuất Khởi Điểm (`Config Default`) | Tác Động Đến Code / Gameplay | Owner & Phase Bị Chặn |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`[TBD-02-01]`** | Tỷ lệ chính xác khi thức tỉnh bẩm sinh (Innate Awakening) đạt đủ **5 hệ ma pháp** lúc tạo nhân vật? | • **Option A:** `0.1%` (1/1000 người chơi; 1 hệ = `96.4%`, 2 hệ = `2.0%`, 3 hệ = `1.0%`, 4 hệ = `0.5%`).<br>• **Option B:** `0.0%` bẩm sinh (Bẩm sinh tối đa 3 hệ; hệ thứ 4–5 bắt buộc mở tại `resonance_chamber`). | **Option A (`0.1%`)** — Đưa vào `ArcanaServerConfig.innateFiveSchoolChance = 0.001`. | Chỉ ảnh hưởng hàm roll thức tỉnh lần đầu trong `ArcanaPlayerComponent`; không ảnh hưởng cấu trúc dữ liệu. | **Owner:** Lead Game Designer<br>**Chặn:** Cân bằng cuối Phase 8 (Không chặn code Phase 2–3 vì đọc từ Config). |
| **`[TBD-02-02]`** | Biểu phí **Arcana Credit (₳)** và danh sách vật liệu cộng hưởng chính xác cho từng lần thức tỉnh thứ 2, 3, 4, 5 tại `resonance_chamber`? | • **Option A (Tuyến tính tăng dần):** Hệ 2: `1.000 ₳` + 4 Quặng T2; Hệ 3: `3.500 ₳` + 2 Lõi T3; Hệ 4: `10.000 ₳` + 2 Tinh thể T4; Hệ 5: `25.000 ₳` + 1 Vật chất T5.<br>• **Option B (Cố định theo Tier của hệ muốn mở):** Hệ Tier 1: `1.500 ₳`; Tier 2: `4.000 ₳`; Tier 3: `9.000 ₳`; Tier 4: `20.000 ₳`. | **Option A** — Đưa vào file JSON recipe `data/arcanaworld/awakening_costs/`. | Máy `resonance_chamber` đọc công thức từ JSON Datapack nên thay đổi số liệu không cần sửa code Java. | **Owner:** Economy Designer<br>**Chặn:** Chốt kinh tế Phase 6. |
| **`[TBD-02-03]`** | Hệ số nhân EXP tu luyện (`Multi-School Burden`) khi nhân vật sở hữu **3, 4 và 5 hệ** (mốc 2 hệ $= 1.5\times$ đã khóa)? | • **Option A (Tăng đều `+0.5x/hệ`):** 1 hệ = `1.0x`, 2 hệ = `1.5x`, 3 hệ = `2.0x`, 4 hệ = `2.5x`, 5 hệ = `3.0x`.<br>• **Option B (Tăng lũy tiến chống ôm 5 hệ sớm):** 1 hệ = `1.0x`, 2 hệ = `1.5x`, 3 hệ = `2.2x`, 4 hệ = `3.0x`, 5 hệ = `4.0x`. | **Option A (`1.0x / 1.5x / 2.0x / 2.5x / 3.0x`)** — Lưu trong mảng `ArcanaServerConfig.multiSchoolExpMultiplier`. | Ảnh hưởng tốc độ lên cấp Elemental Realm khi người chơi mở nhiều hệ; cần đo qua playtest thực tế. | **Owner:** Balance Designer<br>**Chặn:** Tinh chỉnh cân bằng cuối Phase 3 / Phase 8. |
| **`[TBD-02-04]`** | Phím bấm mặc định (`Default Keybind`) cho **Vòng Chọn Hệ (`Radial Wheel`)** và **Chuyển Trạng Thái Nội Tại (`Manual Stance Toggle`)** để tránh đè phím của các mod phổ biến trong modpack? | • **Radial School Wheel (`DECISION C — OWNER APPROVED`):** **`Giữ G` (`GLFW_KEY_G`)**, giữ nguyên **Skill 2 = `R`**, không pause game.<br>• **Manual Stance Toggle (`TBD — CHƯA CHỐT`):** Option A = `Bấm V` vs Option B = `Bấm X` (tránh phím `V` của Simple Voice Chat / Vivecraft). | Đăng ký qua `KeyBindingHelper.registerKeyBinding` với **Radial = `KEY_G` (Hold — `OWNER APPROVED`)**, **Stance = `KEY_V` (Press — tạm thời, chờ chốt)** và cho phép người chơi đổi tự do trong menu Controls của Minecraft. | Chỉ ảnh hưởng giá trị mặc định trong `ArcanaWorldClient`; gói tin mạng `c2s_toggle_passive_stance` hoàn toàn độc lập với phím vật lý. | **Owner:** Project Owner / UX Lead<br>**Trạng thái:** Radial Wheel đã chốt (`Hold G`); phần Manual Stance vẫn mở cho Phase 8. |

---

## 4. BẢNG KIỂM TRA NHẤT QUÁN 10 MỤC P0 (`A-01` ĐẾN `A-10` CONSISTENCY VERIFICATION)

| Mã P0 | Hạng Mục Kiểm Tra Nhất Quán | Giá Trị Chuẩn Duy Nhất Đã Khóa (Canonical Value) | Trạng Thái Đồng Bộ Trên 16 File |
| :---: | :--- | :--- | :---: |
| **`A-01`** | Tổng số lượng Vũ khí chiến đấu | **28 Vũ khí** (`19` vũ khí gốc Items `109`–`127` + `9` vũ khí Archetype mới Items `195`–`203`) | **`RESOLVED & SYNCED`** |
| **`A-02`** | ID & Dải độ cao của Quặng Hỏa (`ember_ore`) | 2 Placed Features: **`arcanaworld:ore_ember_deep` ($Y = -64 \rightarrow -16$)** và **`arcanaworld:ore_ember_barrens_exposed` ($Y = -16 \rightarrow +40$)** | **`RESOLVED & SYNCED`** |
| **`A-03`** | Quy tắc bão hòa `instant_mana_capsule` (Item 155) | Cooldown nhóm `6.0s`; cửa sổ **`30.0 giây` (`600 ticks`)**: Viên 1–2 hồi `100%` (`60 Mana`), Viên 3–4 hồi `50%` (`30 Mana`), Viên 5+ hồi `25%` (`15 Mana`) | **`RESOLVED & SYNCED`** |
| **`A-04`** | Cooldown chuyển đổi `Type B Manual Stance` | **`6.0s – 8.0s`** (`metal`: `6.0s`, `sound`: `6.0s`, `gravity`: `7.0s`, `shadow`: `8.0s`; tốn `0 Mana`) | **`RESOLVED & SYNCED`** |
| **`A-05`** | Thuật ngữ gọi sinh vật đồng hành | **`Linh Thú` (`Spirit Beast`)** và **`Chế Độ Song Thú` (`Dual Spirit Beast Mode`)** — không dùng từ `Pet` trong tiêu đề người dùng | **`RESOLVED & SYNCED`** |
| **`A-06`** | Phân biệt Kiểm chứng Tài liệu và Kiểm thử Runtime | Tách 5 tầng: `DOC_VALIDATED`, `STATIC_VALIDATED`, `BUILD_VALIDATED`, `RUNTIME_VALIDATED`, `MULTIPLAYER_VALIDATED` | **`RESOLVED & SYNCED`** |
| **`A-07`** | Phân tách nhãn trạng thái `LOCKED`, `STARTING_VALUE`, `TBD` | Gắn nhãn theo 3 lớp độc lập (`Design Status`, `Parameter Status`, `Implementation Status`) ở tất cả 16 file | **`RESOLVED & SYNCED`** |
| **`A-08`** | Đường dẫn liên kết nội bộ trong tài liệu | Chuyển 100% đường dẫn `file:///D:/...` sang **đường dẫn tương đối chuẩn repo (`./...`)** | **`RESOLVED & SYNCED`** |
| **`A-09`** | Đồng bộ các con số tổng hợp ở Master Index & Architecture | `17` Hệ, `68` Active Skills, `17` Passives, `28` Vũ khí, `17` Công cụ, `35` Phụ gia, `216` Items, `19` Máy/Khối, `5` Modules, `8+1` Biomes, `1` Dimension | **`RESOLVED & SYNCED`** |
| **`A-10`** | Bộ JSON Schema & Trình kiểm tra tự động | Đã bổ sung `../schemas/*.schema.json` và `./scripts/validate_docs.py` kiểm tra tự động 100% ID, liên kết và số lượng | **`RESOLVED & SYNCED`** |


## OAD-UI-01 — Conditional first playable and production interface (Owner approved)

Source: explicit Owner replies in the development conversation, 2026-12-15. Conditional R3 entry is approved while Full R2 Acceptance remains PENDING. Dedicated multiplayer remains Owner-deferred (EULA unchanged); official full workload remains dependent on R7/R8.

- R3 uses official ARCANA content and its own production assets; the Vanilla-first manifest was rejected. Custom weapon/enemy/reward/NPC IDs and availability must be submitted separately before dependent implementation.
- The permanent canonical fire_spark_slash core handler, custom pixel icon and basic VFX are approved for R3; R4 still validates all five skills including Spark Slash. Keep authoritative mana/cooldown/damage/hit/cast parameters and protected JSON.
- Fire-only onboarding is a stage content limit, not the final 17-school awakening distribution. Keep extensible catalog-driven architecture; multi-school and resonance remain disabled for this scope. Awakening/cost/burden values remain TBD, with no hidden gameplay defaults. Fire has no stance; do not assign V/X. Hold G remains locked.
- Gameplay and asset production proceed together. Reuse technical Vanilla APIs only where suitable; no Vanilla content or placeholders as official R3 acceptance. AI attempts editable 2D/3D production before any justified Owner Blockbench task.
- Modern Magitech Pixel Art / Vanilla Plus is the shared GUI direction. GUI_DESIGN_SYSTEM.md is the lasting UI specification. Compilation, static resources, visual runtime and full content acceptance remain independent.


## OAD-ONBOARDING-01 — Official first-playable content and training contract (Owner approved)

Owner explicitly approved fire / fire_spark_slash, arcana_spear, caustic_spider, raw_verdant and arcana_npc with registration_official role. Gameplay and original assets must be produced together; custom models/textures/animations and actual development-client screenshots are required before acceptance. NPC placement is safe near spawn, persistent and deduplicated across restart/reload. Training starts only by player interaction.

The official arcana_spear identity is used for both owned and borrowed equipment. A typed persistent item component distinguishes the unique loan and owner. The loan has no real-time expiry, is usable only during this owner's tutorial, cannot transfer/drop/enter containers, and cannot sell/trade/craft/salvage/enchant/infuse/upgrade. Show a translated borrowed-equipment tooltip. Loan durability does not decrease. Death/reconnect/restart retain the same loan, never grant another. Completion/cancellation revoke only the matching loan; ordinary owned spears are unaffected. Grant/revoke must coordinate inventory and persistent ledger using durable recovery and be tested under abrupt termination.

Only one training encounter per player. Retry after failure only; failed attempts produce no loot, EXP or progression reward. Other players cannot farm the owned training creature. First victory completes training even if no ingredient rolls succeed or nature EXP is still pending. Completion persists across death/reconnect/restart/dimension change. Cleanup on failure/cancel/completion and exactly-once reward settlement are mandatory. Training restrictions never apply to future naturally spawned Caustic Spiders.

Canonical loot is now explicit: independently roll 1 raw_verdant at50% and 1 caustic_mushroom_extract at35%; 1 minecraft:string at100%. The official Vanilla String ingredient is permitted, not a placeholder. Total25 EXP belongs to poison/plant: if only one is awakened, credit that school; if both, player chooses exactly one; if neither, retain a unique durable receipt without expiry. Never credit Fire, split into25each, awaken a school, or silently discard the receipt. R3 remains Fire-only and therefore stores pending nature EXP. Receipt redemption is once-only across crash/reconnect/death/restart. Poison/Plant/multi-school implementation is not pulled forward merely to redeem it.

This scoped content access does not replace future forging/crafting/worldgen/quest/progression. Existing R0–R9 scope, protected IDs/assets, naming, GUI direction and Full R2 PENDING gates remain intact.

## OAD-ART-01 — Independent asset quality acceptance (Owner required)

The Owner rejects the initial first-playable GUI and rough assets as final production art. Preserve Modern Magitech Pixel Art / Vanilla Plus, lore and canonical gameplay. Apply concept/silhouette/material authoring, geometry/UV/rig/animation review, actual Minecraft image/motion inspection and separate per-ID ArtStatus across R3–R9. A working model, successful build or GameTest never implies ART_ACCEPTED. Improve the spear, biological eight-legged spider, official uniform, material sprites, Spark Slash and shared GUI/HUD; preserve Vanilla HUD, Hold G and approved scope. Reference images are not licensed production textures. AI retains suitable asset work; OWNER_BLOCKBENCH_REQUIRED needs documented inability and a full handoff. No protected overwrite, identity change or new gameplay is authorized by this art request.

## OAD-VFX-01 — Bounded hybrid VFX production (Owner instruction, 2026-12-16)

Use authored PNG flame/trail/impact material, Java world-space motion/geometry, and complementary Minecraft particles/audio. Correct Spark Slash's obvious stationary-stamp/thin-thread defects in one bounded pass without changing gameplay. Preserve source assets and native instance budgets; confirmed-hit presentation comes from the server. Reuse only components needed now, then expand alongside subsequent content. Do not construct another parallel VFX framework or implement future phases prematurely. Remaining minor visual polish stays ART_REVIEW_PENDING; resume first-playable gameplay/durability acceptance instead of repeatedly perfecting one skill. This instruction preserves R0–R9, R4 five-skill validation and R5 presentation work; it does not approve current art or waive runtime/crash/multiplayer gates.

## OAD-PRODUCTION-01 — Full-content production and current correction (Owner instruction, 2026-12-16)

Owner's master correction retains the full R0–R9 catalog, domain-based naming, independent technical/art acceptance and AI-authored editable assets. Do not treat a sample, registry coverage or test count as group completion. Each production batch has exact IDs, dependencies, acceptance and a stop point. Do not open R4 without the existing authorization gate. Preserve legacy, protected files and registry/save/network identities.

Current priority: audit current source/doc authority; preserve the hybrid Spark Slash witness but keep its rejected main silhouette ART_REVIEW_PENDING; verify loan/reward receipt/inventory crash consistency with the existing transaction protocol; then assess remaining R3 blockers and milestone readiness. No endless Spark Slash/framework loop, no premature art acceptance, no newly invented gameplay defaults. The latest visual request specifies a coherent textured flame crescent and animated fire material as the primary shape, with directional embers/impact/audio as support. No increase to damage/range/hitbox or removal of legitimate combat feedback is approved.

Two-client validation remains Owner-deferred while EULA is unresolved; full-load workload remains dependent on actual later content. These are not waived Full R2/R3 acceptance gates. No mandatory Blockbench delegation without a suitable failed AI attempt and complete handoff specification.

Source: Owner attachment d7ac1a02-7d69-416d-9c77-bce99f398b14, SHA256 b40fc2accaec73aeb2c6c23b98a6190047c185a45a9cd3bc602c7962041e31ee. Screenshots are reference art, not production assets or in-game evidence.

## OAD-AUDIT-01 - Bounded R2/R3 development authorized (2026-12-16)

Owner authorizes ordinary code, documentation and asset corrections within existing R2/R3 contracts; keep the current foundation. Prioritize SYS-01 recovery coverage, SYS-02 encoding, SYS-03 tracker accuracy and SYS-04 input/cast correlation. Audit attribution already implemented; do not invent future mechanics. The audit pause is superseded. Workstreams proceed as balanced, finite batches rather than sequential framework/documentation phases.

Concept-first and at most two consecutive targeted polish iterations per asset/batch are approved. Correct the slash to a horizontal world-space sweep without changing damage/range/targets, then review other R3 content. No ART_ACCEPTED without Owner review. Keep future audit gaps explicit; exhaustive review of every later-phase document/asset is not a prerequisite to R3. No R4, main merge, legacy deletion or unauthorized protected changes. Full R2/R3 remain PENDING. Valid meaningful checkpoints may be committed/pushed on the existing branch.

Source: attachment 97bd101c-ebcc-4133-a69a-a9797631e931; SHA256 75184df36b4484124127f4cdef4113d33a4ae223275b96bf2fa82a4840e9c4ec.

## OAD-AWAKENING-01 - Product awakening supersedes Fire-only default

Owner explicitly supersedes the Fire-only production registration exception. Implement canonical catalog-driven random innate awakening; no automatic Fire/Spark grant for other schools, no reroll, and no automatic change/reset of existing players. Preserve reusable loan, receipt and recovery components; the bounded training loop must not become the mandatory product loop. Fire-only regression must be explicitly isolated from production. Preserve previous decisions as history.

This authorizes the dependency/scope adjustment needed for product awakening, not unrestricted implementation of every future milestone. Produce bounded content groups, use affected-scope tests, and keep pending acceptance/art gates truthful. Existing EULA deferral and protected resources remain unchanged.

Implementation gate discovered: File02 section5.1 defines count probabilities, but File03 section3.1 implies school rarity without an authoritative per-school/tier distribution found in the reviewed sources. Archived five-rarity prototype percentages are reference-only and cannot silently define the current four-tier catalog. Do not invent uniform weights. Existing registered player schools remain untouched.

Source SHA256: f82f527b029d885600fad18068d40d2617a141d6740356d541ca43c25125561c.

## OAD-DOC-SCOPE-01 — Finite design intake, independent implementation and acceptance (2026-12-17)

Source: Owner message "ARCANA-WORLD — Documentation Review Scope Correction" in this session. Owner requires full readable design intake and authoritative domain/ID lookup, with dependencies, exceptions and open conflicts recorded. Design states UNREAD / PARTIALLY_READ / UNDERSTOOD / UNDERSTOOD_WITH_OPEN_QUESTIONS / CONFLICT_FOUND are independent of existing implementation and acceptance states. VERIFIED, implemented future content, runtime tests and future art acceptance are not intake completion requirements.

Reuse checkpoint2c09a3c and existing981 content/659 asset row readings; do not restart the corpus, build a competing tracker, demand Git history per unconflicted future ID or audit all R0–R9 implementation now. Record unresolved decisions and continue independent design reading. Complete a finite final batch and present the outcome for Owner review before production. Later tasks re-read their relevant sources, not the whole corpus. No gameplay/asset edits or R4 authorization is supplied by this intake correction; Full R2/R3 gates remain independent.

## OAD-DEVELOPMENT-01 — New product implementation approved (2026-12-17)

Owner approved modular monolith/domain architecture, server authority, persistence/transaction/
recovery, roadmap A–G, concurrent gameplay/UI/2D/3D/animation/VFX/audio and A1 scope/acceptance.
Canonical schemas: docs/schemas. Validator and obsolete Remake-reference cleanup are authorized.
No legacy design/history retrieval or implicit old-code/architecture/asset reuse; reuse requires
separate approval with rationale. No fixed art revision limit. Q1–Q8 gameplay values remain open.
Fire is test-only. No old-data deletion without backup/permission; no commit/push authorization.

## OAD-SPEAR-01 — Server-confirmed Anti-Charge (Owner approved, 2026-12-17)

arcana_spear deals +25% damage only on a successful hit during an active server-confirmed
CHARGE or POUNCE attack directed at the spear wielder. Running, ordinary jumping, knockback,
fleeing and charges directed at another player do not qualify. Mobs, Bosses and Spirit Beasts
share the server attack-intent capability. No stun, cancellation or extra effect is granted.

## OAD-CAST-01 — Shared release snapshot (Owner approved, 2026-12-17)

Spark Slash retains4 ticks startup and1.5m width ×1.5m height ×4m length. At release, server
samples body center and current horizontal facing; rear face starts at body center and extends
forward4m. Aim can change during startup. Freeze origin/facing at release. Combat, animation
and VFX use that same confirmed snapshot. Damage a target at most once per cast; preserve
existing target cap, damage/Mana/cooldown/interrupt rules. Use shared oriented-box geometry.

## OAD-MASTERY-01 — Foundation integration and delegated balancing (2026-12-17)

Owner requires Mastery in A1 cast/combat/progression/persistence/UI and linked-mechanic review
for every feature. Separate Core Realm, Elemental/School stage+EXP and School Mastery+EXP.
Do not hardcode one Mastery level. After scoped review exposed missing Mana/gain details,
Owner explicitly delegated both: "bạn cứ tự cân bằng" / "bạn tự cân bằng". This supersedes
the no-invention restriction only for those requested balancing details, not unrelated Q1–Q8.

Chosen STARTING_VALUE: Mastery Mana reduction =0.10×level/1000 +0.10×ManaEfficiencyChoices/3,
clamped to20%. Choices are at250/500/750; at most one choice per unlocked milestone. This gives
all builds bounded baseline efficiency and specialization its own share without double-counting
two20% reductions. Add other permitted reductions once, then global40% cap and File02 ceiling/minimum.
Damage remains File03's0.20×level/1000 bonus, independent of Core/Elemental level. No new skill CD,
startup, reach, box-size, target-cap or passive ICD bonus is introduced. Other perk meanings remain
as specified and require their scoped implementation; +8% stability is not +8% global damage.

Chosen STARTING_VALUE gains:5 Mastery EXP per cast with a confirmed valid hostile combat hit,
regardless of target count;2 additional EXP once for a server-confirmed elemental reaction from
that cast;1 EXP per confirmed dummy-training cast. Credit only the cast's awakened school.
Failed/rejected/missed/canceled casts and duplicate cast-event replays give0. Dummy casts cannot
also receive hostile-hit/reaction credit. These amounts target sustained real combat rather than
AoE target-count farming; future playtest tuning preserves separate acceptance evidence.
Store EXP in milli-EXP (1000 units/EXP) to retain the specified nonstacking tea+25% modifier.

Dummy budget: floor(0.05×EXP threshold of the Mastery level at the first dummy award in that
world-time day), in whole EXP, per player/school. Day=floor(overworld logical tick/24000).
Freeze that day's denominator; bonus-adjusted awards consume the same budget, including partial
last awards. Persist day/budget/used/award identities across restart/death/reconnect; advancing a
Mastery level or changing dimension cannot reopen it. No Type-D charge, leech or mana_conduit.
Threshold uses File02 floor(25+0.15×m^1.35); automatic Mastery level-up at enough EXP, cap1000,
no loss on death. School/Elemental EXP, including the spider's nature receipt, is never Mastery EXP.

## OAD-PRODUCTION-GROUPS-02 — Large production groups (Owner correction, 2026-12-18)

Owner gives complete skill, item and block scopes and ordinary mobs/mini-bosses/bosses as
EXAMPLES, not an exhaustive list. The rule applies to all designed domains, including core
game logic/progression, structures, biomes/worldgen, economy, professions, Spirit Beasts,
quests/NPC services and presentation. Preserve the complete approved product scope and
sequence substantial domain groups by dependencies. Validate after each large group;
the entire product need not be finished first. A single skill, Spider or small Spider/loan/NPC/training-reward
slice is not a group. Stop continuing that slice, preserve unfinished work and prioritize the
full skill catalog with linked mechanics. Finish the large group before grouped validation;
organize checks by subarea inside that campaign, without per-skill Minecraft relaunches.
This changes production order/granularity, not gameplay values, IDs or acceptance standards.
Game tests must be muted without changing system audio. No EULA acceptance, legacy restoration,
commit or push. Operational scope and paused-work status remain in DEVELOPMENT_ROADMAP.md.

## OAD-MAGIC-BALANCE-01 — Delegated missing magic tuning (Owner approved, 2026-12-18)

Owner approved the scoped asynchronous question: self-balance missing base projectile speed,
gentle pull/gather strength, Temporal Charge/Entropy decay and the selection of one Entropy
effect. Mark these STARTING_VALUE; preserve all existing damage/Mana/cooldown/range/caps.

Values live in product data/arcanaworld/magic/balance.json: base projectile speed1block/tick
(20m/s), gentle pull0.08block/tick toward the center with displacement clamped to the remaining
distance and native collision enforcement; Chrono and Entropy each lose1charge/second after
100ticks outside combat or inactive. Lightning retains its existing5charge/second rate after
the same5s delay. Decay state is persisted; login does not grant a fresh grace period.
Entropy uses the declared EXPLOSION→PUSH→SHIELD cycle, one effect per activation, preserving
File03's4damage/2.5m,1.5m push,4%MaxHP/50ticks and320tick ICD. Cycle position persists across
reconnect/death and never resets the ICD. No random weights or simultaneous triple proc.
The global16-target scan cap bounds an Entropy explosion where no smaller per-ID cap is given.
These are initial tuning choices, not runtime/art/performance acceptance or permission to
invent unrelated values. Actual per-skill executors and full-group validation remain unfinished.

## OAD-SPELL-EXECUTION-01 — Full skill execution details (Owner approved, 2026-12-18)

Owner approved three concrete resolutions: default PvP damage multiplier0.75 STARTING_VALUE
where no per-skill override exists; Paradox Reversal24 is the TOTAL explosion ceiling; Blood
Tether12 is the TOTAL transfer budget per cast. Preserve all other defined values.

Owner also delegated missing hitbox heights, unspecified secondary-pulse timing, epidemic-mark
lifetime and detailed non-damage/Mana Mastery applications. Record each selection as
STARTING_VALUE in executable spell data. Do not change specified dimensions, total base
damage, durations or caps; do not turn8% stability into global damage, enlarge Spark's approved
box or reduce passive ICD. Technical block/entity ID arcanaworld:temporary_construct is approved
for reversible spell walls/terrain; it is not a new item/catalog identity.


