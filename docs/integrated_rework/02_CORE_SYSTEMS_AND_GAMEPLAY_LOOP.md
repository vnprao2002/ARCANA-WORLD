# ARCANA WORLD — HỆ THỐNG CỐT LÕI, VÒNG LẶP GAMEPLAY, MANA & TIẾN TRÌNH TU LUYỆN (02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP)

> **OAD-R2-02 / Remake precedence — 2026-12-15:** Last Stand chỉ là shield sau nonfatal threshold crossing. Fatal chain: **Light → Phoenix → Vanilla Totem → Death**. Mô tả cũ có Last Stand trong chuỗi chí tử đã bị thay thế. Với remake, dùng TC-05 schema221/world mới và TC-04 protocol1; schema220/alias migration cũ chỉ là reference. Authority hiện hành: `docs/DEVELOPMENT_ROADMAP.md` và SSOT chuyên ngành; không khôi phục hợp đồng Remake đã xóa. Không coi báo cáo DOC/STATIC lịch sử là runtime acceptance.

## R1A — Owner Approved, 2026-12-15

Owner đã duyệt `OAD-R1A-01`..`08` trong `DESIGN_DECISION_LOG.md`; các quyết định này supersede những đoạn cũ trái nội dung tương ứng, kể cả đoạn đang mang nhãn LOCKED. Tham chiếu catalog bằng registry ID; số thứ tự chỉ phục vụ tra cứu. Đây là phê duyệt thiết kế/phạm vi, chưa phải runtime validation.

Phoenix30%/1bùa/ICDriêng900s; collar5blocks/15HPphút/nonstack; insurance500₳ (STARTING_VALUE), atomic once; dual-beastLv100/khác vai trò/1.35x; arenaALIVE/DOWNED/DEAD/OBSERVER với1revive3.5s/35%mana/40%HP; lifesaving3nguồn/200ticks grace/ICDriêng; LastStand shield riêng theo OAD-R2-02; taming2.5s/1.5s; phát triển world mới, giữ saves/aliases. Các policy phụ chưa duyệt vẫn TBD và không được mã hóa thành mặc định ẩn. Chi tiết và phạm vi chặn xem `docs/remake/TECHNICAL_CONTRACT.md` từ repository root.

> **R1A — 2026-12-15:** Baseline đang đối soát; nhãn LOCKED/DOC_PASS/STATIC_PASS lịch sử chưa chứng minh đã hết mâu thuẫn. Sổ đối soát hiện hành nằm tại đường dẫn từ repository root: `docs/remake/R1A_RECONCILIATION.md`. Các mục WAIT_OWNER chưa được phép trở thành hằng số hoặc hành vi triển khai.
**Phiên bản tài liệu:** 2.2.0 — Implementation Ready Baseline (Synchronized with `./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`)  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Trạng thái Thiết kế (Design Status):** `LOCKED_WITH_TBD` (Đã khóa toàn bộ kiến trúc cốt lõi; giữ các mục `TBD-02-01`..`04` có Decision Gate rõ ràng)  
**Trạng thái Thông số (Parameter Status):** `FINAL` (cho các trần cứng Global Caps, Cửa sổ bão hòa `30.0s` & Chuỗi cứu mạng 3 nguồn) · `STARTING_VALUE` (cho chỉ số cân bằng khởi điểm) · `TBD` (cho `TBD-02-01`..`04`)
**Trạng thái Triển khai (Implementation Status):** `SPEC_READY (DOC_VALIDATED / STATIC_VALIDATED — PENDING RUNTIME IMPLEMENTATION)`

---

## 1. MỤC ĐÍCH & PHẠM VI TÀI LIỆU (DOCUMENT PURPOSE & SCOPE)

- **Mục đích:** Đây là **Nguồn Dữ Liệu Chính Thức (SSOT)** định nghĩa vòng lặp sinh tồn cốt lõi, 3 trục tiến trình độc lập (Core Realm, Elemental Realm, School Mastery) kèm công thức EXP/Respec/Death, ma trận cân bằng Chuyên sâu 1 Hệ vs. Đa Hệ, nền kinh tế Mana thống nhất (`IMP-013`, `IMP-014`), quy tắc bão hòa `instant_mana_capsule` (Item 155, A-03), máy trạng thái giao tranh (`COMBAT` vs `OUT_OF_COMBAT`), cơ chế thức tỉnh đa hệ (Multi-School Awakening), Vòng Chọn Hệ (`Radial Wheel` & gói tin đồng bộ mạng), 4 phương thức tu luyện chống AFK, hệ thống Đột Phá (Breakthrough), quy tắc Tử trận/Hồi sinh (`Death & Recovery Contract`) và dòng chảy tiền tệ **Arcana Credit (₳)**.
- **Phạm vi:** Ràng buộc trực tiếp logic phía Server (`ArcanaPlayerComponent`), giao diện HUD, chi phí kỹ năng ở `./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md`, vũ khí/phụ gia ở `./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md`, vật phẩm ở `./05_MATERIALS_AND_ITEM_CATALOG.md`, máy móc ở `./06_BLOCKS_AND_MAGITECH_MACHINES.md` và phần thưởng khám phá ở `./07_STRUCTURES_AND_WORLDGEN.md`–`./08_ENTITIES_MOBS_AND_BEAST_TAMING.md`.

---

## 2. TRIẾT LÝ THIẾT KẾ & VÒNG LẶP GAMEPLAY 4 GIAI ĐOẠN

### 2.1. Nguyên Lý "Vanilla-First Sandbox Survival" & Shared Power Budget — `LOCKED`
1. **Bảo tồn linh hồn Minecraft:** Công cụ Vanilla vẫn hữu ích và không bị mod làm mất giá trị. Ma pháp không biến việc khai khoáng, xây dựng, nông nghiệp và khám phá thành thao tác tự động miễn phí.
2. **Ngân sách sức mạnh chia sẻ (Shared Power Budget):** Không một hệ thống đơn lẻ nào (Core Realm, Elemental Realm, Mastery, Passive, Active Skills, **28 Vũ khí (10 Archetypes)**, Giáp, **38 Phụ gia Magitech (7 nhóm)**, Nghề nghiệp, **Linh Thú (`Spirit Beast`)**, Đan dược, **19 Khối máy móc/chức năng**) được phép tự mình cung cấp sức mạnh áp đảo. Mọi nguồn bonus phải đi qua bộ kiểm tra giới hạn trần toàn cục (Global Caps).
3. **Không biến thành game MMO đứng sảnh bấm menu:** Mọi hoạt động tu luyện, rèn đúc, giao dịch ATM và đột phá đều gắn liền với các khối vật lý, cấu trúc và quần xã (Biome) trong thế giới 3D.

### 2.2. Vòng Lặp Gameplay 4 Giai Đoạn (The Complete Core Loop) — `PRESERVED`

```
┌────────────────────────────────────────────────────────────────────────┐
│                   GIAI ĐOẠN 1: KHAI THÁC & SINH TỒN CƠ BẢN             │
│ • Khai thác tài nguyên Vanilla (Than, Sắt, Vàng, Kim Cương, Deepslate).│
│ • Đào 5 Quặng Nguyên Tố Cơ Bản tại các tầng độ cao đặc thù (-64m..+256m)│
│ • Canh tác nông nghiệp, chăn nuôi, xây dựng căn cứ.                    │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Nông sản, Quặng thô, Gỗ
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│                   GIAI ĐOẠN 2: KINH TẾ ĐÔ THỊ & HỢP ĐỒNG PHE PHÁI      │
│ • Bán tài nguyên dư thừa, nạp/rút tiền tại Cây ATM (`arcana_terminal`). │
│ • Nhận hợp đồng từ Bảng Nhiệm Vụ Điện Tử (Hội Thợ Săn vs. The Veil).   │
│ • Tích lũy vốn Arcana Credit (₳) và Điểm Uy Tín Phe Phái.             │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Tiền ₳, Linh Hạch, Bản vẽ
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│               GIAI ĐOẠN 3: MAGITECH, RÈN ĐÚC & TU LUYỆN CHỦ ĐỘNG       │
│ • Vận hành bộ 3 máy Magitech (Smelter, Densifier, Centrifuge) & Đe QTE.│
│ • Thực hành 4 Phương Thức Tu Luyện (Môi trường, Thực chiến, Thiền định)│
│ • Vượt qua Thử Thách Đột Phá (Lôi Kiếp, Tâm Ma) mở rộng Core Realm.    │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Vũ khí T1-T6, Cảnh giới cao, Kỹ năng
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│                 GIAI ĐOẠN 4: ĐỘT KÍCH VẾT NỨT & ĐẠI TRÙM THẾ GIỚI     │
│ • Chinh phục Corrupted Trial Chambers 1.21.1, Trạm nghiên cứu ngầm.    │
│ • Mở cổng Vết Nứt (Rift Tier 1-5), tiến vào Đấu Trường Boss 3 Phase.   │
│ • Thu thập Cổ Vật, Thỏi Hỗn Mang, Khuôn Đúc Cổ & Thức tỉnh Hệ Mới.     │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Mở khóa Cụm Hệ Cao Cấp & Lặp lại
                                    └────────────────────────────────────┘
```

---

## 3. BA TRỤC TIẾN TRÌNH ĐỘC LẬP (THREE INDEPENDENT PROGRESSION AXES)

Tiến trình nhân vật được tách thành **3 Trục Độc Lập** có trách nhiệm riêng biệt, không cộng hưởng trùng lặp — `LOCKED`:

```
                             TIẾN TRÌNH NHÂN VẬT TỔNG
                                         │
        ┌────────────────────────────────┼────────────────────────────────┐
        ▼                                ▼                                ▼
[ TRỤC 1: LINH HẢI BẢN THỂ ]   [ TRỤC 2: CẢNH GIỚI NGUYÊN TỐ ]  [ TRỤC 3: THÔNG THẠO HỆ ]
 (Core Mana Realm: Cấp 1–6)     (Elemental Realm: Bậc 1–4)       (School Mastery: Lv 1–1000)
 • Gắn với: Cơ thể người chơi   • Gắn với: Từng hệ đã thức tỉnh  • Gắn với: Từng hệ đã thức tỉnh
 • Quyết định: Max Mana, Hồi    • Quyết định: Tư cách mở khóa    • Quyết định: +0..20% Damage,
   Mana/s, Số ô kỹ năng mở,       Skill 1, Skill 2, Skill 3 và     -0..20% Mana Cost, Độ chuẩn
   Khả năng chịu tải Vết Nứt.     Ultimate của riêng hệ đó.        xác & 4 Nhánh Chuyên Môn.
```

### 3.1. Trục 1: Linh Hải Bản Thể (Core Mana Realm — Cấp 1 đến Cấp 6) — `LOCKED`
- **Trách nhiệm:** Quản lý dung lượng bể chứa Mana dùng chung, tốc độ hồi Mana nền tảng, số lượng ô kỹ năng mà cơ thể chịu tải được và các tiện ích sinh tồn cơ bản có giới hạn.
- **Quy tắc nghiêm cấm:** Core Realm **không cộng % sát thương toàn cục** và **không tự động mở ô Ultimate thứ hai tại Cấp 6**.

| Cấp | Tên Cảnh Giới | Max Mana | Hồi Ngoài Giao Tranh (`Mana/s`) | Hồi Trong Giao Tranh (`Mana/s`) | Quyền Năng Loadout & Tiện Ích Sinh Tồn Có Giới Hạn | Yêu Cầu Đột Phá |
| :-: | :--- | :---: | :---: | :---: | :--- | :--- |
| **1** | **Khai Mạch** *(Acclimation)* | **100** | `1.5 /s` | `0.5 /s` | • Mở **Ô Kỹ Năng Thường 1**.<br>• Tốc độ đào mỏ cơ bản $+10\%$. | 100% Tiến trình C1 + `meridian_opening_pill` |
| **2** | **Ngưng Ấn** *(Condensation)* | **250** | `2.5 /s` | `1.0 /s` | • Mở **Ô Kỹ Năng Thường 2**.<br>• Giảm $20\%$ thời gian trúng độc thực phẩm. | 100% Tiến trình C2 + `condensation_seal_pill` + Giữ mạch 30s |
| **3** | **Lập Văn** *(Inscription)* | **450** | `4.0 /s` | `1.8 /s` | • Mở **Ô Kỹ Năng Thường 3** + **Ô Ultimate (1 ô duy nhất)**.<br>• Cảm nhận quặng nguyên tố phát sáng nhẹ trong bán kính 4 khối khi cầm cuốc. | 100% Tiến trình C3 + `inscription_rune_pill` + Thiền định trên Bồ Đoàn |
| **4** | **Dựng Vực** *(Domain)* | **800** | `6.5 /s` | `2.8 /s` | • Giữ 3 Ô Thường + 1 Ultimate.<br>• Mở **1 Slot Kỹ Năng Vũ Khí Độc Quyền**.<br>• Giảm $15\%$ sát thương rơi ngã. | 100% Tiến trình C4 + `domain_expansion_pill` + **VƯỢT LÔI KIẾP 3 ĐỢT** |
| **5** | **Thiên Biến** *(Metamorphosis)* | **1500** | `10.0 /s` | `4.0 /s` | • Giữ 3 Ô Thường + 1 Ultimate + 1 Slot Vũ Khí.<br>• Tăng $+50\%$ thời gian thở dưới nước; kháng áp lực môi trường Vết Nứt Cấp 4. | 100% Tiến trình C5 + `metamorphic_evolution_elixir` + **HẠ GỤC 1 MINI-BOSS** |
| **6** | **Pháp Tắc** *(Law Realization)* | **3000** | `15.0 /s` | `6.0 /s` | • Giữ 3 Ô Thường + 1 Ultimate + 1 Slot Vũ Khí.<br>• Kháng $30\%$ sát thương phản phệ năng lượng; đủ tư cách vào Vết Nứt Cấp 5. | 100% Tiến trình C6 + `law_comprehension_tome` + **VƯỢT ĐỘ KIẾP TÂM MA** |

### 3.2. Trục 2: Cảnh Giới Nguyên Tố (Elemental Realm — Bậc 1 đến Bậc 4 Theo Từng Hệ) — `LOCKED`
Mỗi hệ ma pháp mà người chơi đã thức tỉnh có một bậc Cảnh Giới Nguyên Tố riêng từ **Bậc 1 đến Bậc 4**:
- **Quy tắc mở khóa kỹ năng kép (Dual-Gate Skill Unlock):** Để sử dụng một kỹ năng của hệ $X$, người chơi phải thỏa mãn **cả hai điều kiện**:
  1. **Core Realm** đã mở khóa ô kỹ năng tương ứng (Cấp 1 mở Ô 1; Cấp 2 mở Ô 2; Cấp 3 mở Ô 3 & Ô Ultimate).
  2. **Elemental Realm của hệ $X$** đã đạt bậc tương ứng (Bậc 1 $\rightarrow$ Skill 1; Bậc 2 $\rightarrow$ Skill 2; Bậc 3 $\rightarrow$ Skill 3; Bậc 4 $\rightarrow$ Ultimate của hệ $X$).

### 3.3. Trục 3: Độ Thông Thạo Kỹ Năng (School Mastery — Lv 1 đến Lv 1000) — `IMP-005` & `IMP-006`
- Mỗi hệ có một thanh Mastery duy nhất từ **Lv 1 đến Lv 1000**.
- Áp dụng mô hình **Bounded Mastery Scaling**: Tăng tối đa $+20\%$ sát thương và giảm tối đa $20\%$ chi phí Mana tại Lv 1000.
- **Quy tắc bắt buộc (`IMP-005`):** Không một nhánh chuyên môn hóa Mastery nào được phép giảm **Internal Cooldown (ICD)** của Nội tại hoặc các hiệu ứng cứu mạng (`light_last_bastion`, `blood_sanguine_instinct`).

**OAD-MASTERY-01 (2026-12-17):** Owner delegated missing Mana and EXP-event balancing.
Current STARTING_VALUE Mana formula is0.10×MasteryLevel/1000 +0.10×ManaEfficiencyChoices/3,
at most20%, then combined once with other sources under40% global cap. Choices unlock at
250/500/750. Per-cast awards:5 EXP for a confirmed valid hostile hit,2 extra for a confirmed
elemental reaction,1 for dummy training. No award per extra AoE victim or failed/missed cast.
The decision log defines replay protection, tea+25%, frozen daily dummy denominator/rounding
and persistence. These are School Mastery EXP, distinct from Elemental/School EXP and Core EXP.

### 3.4. Bảng Tiến Trình, Công Thức EXP & Quy Tắc Chết/Respec Cho Cả 3 Trục (Progression, EXP Formulas & Death/Respec Matrix) — `LOCKED` / `STARTING_VALUE`

| Thuộc Tính Đặc Tả | Trục 1: Linh Hải Bản Thể (`Core Realm`) | Trục 2: Cảnh Giới Nguyên Tố (`Elemental Realm`) | Trục 3: Thông Thạo Hệ (`School Mastery`) |
| :--- | :--- | :--- | :--- |
| **Giới hạn cấp độ (`FINAL`)** | **Cấp 1 đến Cấp 6** (`coreRealmLevel: 1..6`) | **Bậc 1 đến Bậc 4** trên từng hệ đã thức tỉnh (`elementalRealmStage[school]: 1..4`) | **Lv 1 đến Lv 1000** trên từng hệ đã thức tỉnh (`schoolMasteryLevel[school]: 1..1000`) |
| **Nguồn nhận EXP chính** | • Tu luyện Thiền định (`Meditation`).<br>• Hoàn thành Nhiệm vụ Phe phái & Đột kích Vết Nứt.<br>• Hấp thụ Linh Hạch / Đan dược tu luyện.<br>• Thực chiến hạ gục quái/Boss. | • Tu luyện Môi trường đúng địa hình nguyên tố (`Environmental`).<br>• Sử dụng kỹ năng của hệ đó trong thực chiến.<br>• Tinh luyện/hấp thụ Tinh Thạch cùng hệ. | • Thi triển kỹ năng của hệ đó trúng mục tiêu hợp lệ trong giao tranh.<br>• Kích hoạt Phản ứng Nguyên tố (`Elemental Reaction`).<br>• Luyện tập có giới hạn trên `spirit_training_dummy` (tối đa `5%`/ngày game). |
| **Công thức EXP từng cấp (`STARTING_VALUE`)** | $$\text{EXP}_{\text{Core}}(L \to L+1) = \lfloor 1000 \times 2.8^{(L - 1)} \rfloor$$<br>• C1 $\to$ C2: `1,000 EXP`<br>• C2 $\to$ C3: `2,800 EXP`<br>• C3 $\to$ C4: `7,840 EXP`<br>• C4 $\to$ C5: `21,952 EXP`<br>• C5 $\to$ C6: `61,465 EXP` | $$\text{EXP}_{\text{Elem}}(S \to S+1) = \lfloor 800 \times 2.5^{(S - 1)} \times M_{\text{Burden}} \times M_{\text{Synergy}} \rfloor$$<br>*(Khi 1 hệ chuẩn $M=1.0$)*:<br>• B1 $\to$ B2: `800 EXP`<br>• B2 $\to$ B3: `2,000 EXP`<br>• B3 $\to$ B4: `5,000 EXP` | $$\text{EXP}_{\text{Mastery}}(m \to m+1) = \lfloor 25 + 0.15 \times m^{1.35} \rfloor$$<br>• Lv 1 $\to$ 2: `25 EXP`<br>• Lv 250 $\to$ 251: `~285 EXP`<br>• Lv 500 $\to$ 501: `~685 EXP`<br>• Lv 999 $\to$ 1000: `~1,705 EXP` |
| **Hình phạt khi Tử trận (`Death Penalty`)** | • **Không bao giờ tụt Cấp (`1..6`) đã đạt được.**<br>• Mất `10%` lượng EXP đang tích lũy dở ở cấp hiện tại (không âm dưới `0%` của cấp đó).<br>• Nếu bật **Bảo Hiểm Sinh Mệnh (`Life Insurance`)** tại `arcana_terminal` (`500 ₳` (`STARTING_VALUE`) / lần chết): **Mất `0%` EXP**. | • **Không bao giờ tụt Bậc (`1..4`) đã mở khóa.**<br>• Mất `5%` thanh EXP tiến trình đang tích lũy dở của bậc hiện tại (hoặc `0%` nếu có Bảo Hiểm `arcana_terminal`). | • **Không mất cấp Mastery và không mất EXP Mastery khi chết** (`0% Loss`), vì Mastery phản ánh kỹ năng điều khiển cơ bắp/phản xạ đã thuần thục của người chơi. |
| **Thất bại khi Đột Phá (`Breakthrough Fail`)** | Khi thất bại Lôi Kiếp (C4) hoặc Tâm Ma (C6): Tiêu hao vật phẩm đột phá, giữ lại `85%` thanh EXP cấp hiện tại (chỉ lùi `15%`), nhận trạng thái `Mana Backlash` (giảm `20%` tốc độ hồi Mana trong `180s`), có thể thử lại ngay khi đủ `100%` EXP. | Không có kiếp nạn chết người; khi đủ `100%` thanh EXP bậc và nộp Tinh Thạch nguyên tố tương ứng sẽ thăng bậc an toàn trên Server. | Tự động tăng cấp ngay khi đủ EXP; các mốc chọn nhánh chuyên môn hóa (`Lv 250 / 500 / 750`) mở khóa ngay trên bảng Mastery. |
| **Quy tắc Tẩy Tủy / Respec (`Respec Rules`)** | **Không cần/không thể tẩy Core Realm** (vì Core Realm là dung tích bể Mana thuần túy, không có điểm cộng sai nhánh). | Có thể **Tẩy bỏ một hệ phụ (Slot 2–5)** tại `resonance_chamber` bằng `meridian_cleansing_serum` để đổi sang hệ khác. Hệ bị xóa sẽ reset Elemental Realm về `0` (hệ gốc Slot 1 hoặc ít nhất 1 hệ luôn phải được giữ lại). | Có thể **Đổi lại 4 Nhánh Chuyên Môn Hóa (`Lv 250/500/750`)** tại `resonance_chamber` với phí `500 ₳` mà **không bị mất cấp Mastery (`1..1000`)** của hệ đó. |

### 3.5. Ma Trận Tương Quan Giữa 3 Trục & Cân Bằng Chuyên Sâu 1 Hệ vs. Đa Hệ (Mono-School Specialist vs. Multi-School Polymath Balance) — `LOCKED`

#### A. Bảng Phân Định Trách Nhiệm Độc Lập Giữa 3 Trục
| Câu Hỏi Cơ Chế | Trục Chịu Trách Nhiệm Duy Nhất | Quy Tắc Kiểm Tra Chéo (Cross-Axis Gate) |
| :--- | :--- | :--- |
| **Trục nào mở khóa Ô Kỹ Năng (Loadout Slots)?** | **Trục 1 (`Core Realm`)**: C1 mở Ô 1; C2 mở Ô 2; C3 mở Ô 3 & Ô Ultimate; C4 mở Ô Kỹ Năng Vũ Khí. | Dù Elemental Realm đạt Bậc 4 sớm cũng không thể gắn Ultimate nếu Core Realm chưa đạt Cấp 3. |
| **Trục nào mở khóa Kỹ Năng của từng Hệ?** | **Trục 2 (`Elemental Realm`)**: Bậc 1 $\to$ Skill 1; Bậc 2 $\to$ Skill 2; Bậc 3 $\to$ Skill 3; Bậc 4 $\to$ Ultimate. | Dù Core Realm ở Cấp 6, một hệ mới thức tỉnh ở Bậc 1 chỉ mới dùng được Skill 1 của hệ đó cho tới khi luyện lên Bậc 2–4. |
| **Trục nào tăng Trần Mana & Hồi Mana gốc?** | **Trục 1 (`Core Realm`)**: Tăng từ `100 Mana` (`1.5/s` OOC) lên `3000 Mana` (`15.0/s` OOC). | Thức tỉnh 5 hệ **không cộng thêm bất kỳ điểm Max Mana hay Mana/s nào** so với người chơi 1 hệ cùng Core Realm. |
| **Trục nào tăng Sát Thương & Giảm Mana Cost?** | **Trục 3 (`School Mastery`)**: Tối đa `+20%` Damage và `-20%` Mana Cost cho riêng hệ đó tại Lv 1000. | Mastery của hệ Hỏa **không cộng bất kỳ chỉ số nào** khi người chơi chuyển sang dùng kỹ năng hệ Băng. |

#### B. Chứng Minh Cân Bằng: Chuyên Sâu 1 Hệ (`Mono-School Specialist`) vs. Đa Hệ (`Multi-School Polymath`)
Để đảm bảo người chơi yêu thích **chuyên sâu 1 hệ duy nhất** không bao giờ bị thiệt thòi so với người chơi mở 2–5 hệ:
1. **Ràng buộc Cửa Sổ Chiến Đấu Thực Tế (Active Loadout Parity):**
   - Tại mọi thời điểm (`tick`), cả người chơi 1 hệ lẫn người chơi 5 hệ đều dùng **cùng 1 bể Mana (`Core Realm`)**, chỉ kích hoạt **duy nhất 1 Nội tại của `activeSchool`**, có **cùng thời gian khóa chuyển hệ `0.5s`**, và các kỹ năng cùng vai trò có ngân sách DPS/DPM ngang nhau (`IMP-006`).
2. **Tốc Độ Đạt Đỉnh Sức Mạnh Nhanh Gấp Nhiều Lần (Progression Velocity Advantage):**
   - Người chơi **1 hệ** có hệ số gánh nặng $M_{\text{Burden}} = 1.0\times$ và dồn `100%` số lần thi triển kỹ năng vào duy nhất 1 thanh Mastery (`Lv 1..1000`). Do đó, người chơi 1 hệ đạt **Elemental Realm Bậc 4** và **Mastery Lv 1000 (`+20%` Damage, `-20%` Mana Cost, đủ 3 mốc Perk)** nhanh gấp **`2.5× – 4.0×`** so với người chơi chia thời gian luyện 3–5 hệ và phải trả hàng chục ngàn ₳ tại `resonance_chamber`.
3. **Điểm Mạnh Đánh Đổi (Trade-off Identity):**
   - **Chuyên sâu 1 hệ:** Đạt ngưỡng sát thương và hiệu suất Mana tối đa rất sớm, dư dả tiền ₳ để đầu tư tối đa vào **Vũ khí, 38 Phụ gia Magitech, Đan dược và Linh Thú (`Spirit Beast`)** để bù đắp góc khuyết của hệ.
   - **Đa hệ (2–5 hệ):** Linh hoạt tự tạo Phản ứng Nguyên tố (`Wet + Lightning`, `Wet + Ice`) và thích nghi kháng tính Boss, nhưng tốn kém tài chính, chịu `Multi-School Burden` và mất nhiều thời gian hơn để luyện từng hệ lên Lv 1000.

---

## 4. HỆ THỐNG KINH TẾ MANA TOÀN CỤC (`IMP-013`, `IMP-014`)

Toàn bộ các tài liệu trong dự án sử dụng chung đơn vị **`Mana`** và tốc độ **`Mana/giây` (`Mana/s`)** được kiểm thực 100% phía Server:

### 4.1. Đặc Tả Công Thức Mana Hoàn Chỉnh, Thứ Tự Modifier & Quy Tắc Làm Tròn (`IMP-013` — `FINAL` / `STARTING_VALUE`)

#### A. Công Thức Tổng Dung Lượng Mana (`TotalMaxMana`)
$$\text{TotalMaxMana} = \left(\text{BaseRealmMana}(\text{CoreRealm}) + \sum \text{FlatManaBonuses}\right) \times \left(1.0 + \min\left(0.50,\ \sum \text{PercentManaBonuses}\right)\right)$$
- **Trong đó:**
  - $\text{BaseRealmMana}(\text{CoreRealm}) \in \{100,\ 250,\ 450,\ 800,\ 1500,\ 3000\}$ theo Bảng Mục 3.1 (`STARTING_VALUE`).
  - $\sum \text{FlatManaBonuses}$: Tổng Mana cộng thẳng từ trang bị/phụ gia Magitech và thực phẩm vĩnh viễn có trần (ví dụ: món ăn tăng Max Mana vĩnh viễn bị giới hạn cứng tối đa `+200 Flat Mana` trên mỗi nhân vật).
  - $\sum \text{PercentManaBonuses}$: Tổng `%` tăng Max Mana (bị giới hạn trần cứng ở mức `+50%` để tránh phình bể Mana ngoài kiểm soát).
  - Kết quả $\text{TotalMaxMana}$ được làm tròn xuống số nguyên gần nhất (`Math.floor`).

#### B. Thứ Tự Áp Dụng Giảm Chi Phí Mana & Quy Tắc Làm Tròn (`Global Mana Cost Reduction Cap = 40%`)
- **`FINAL RULE` (Trần Cứng Toàn Cục):** Tổng mức giảm chi phí Mana (Mana Cost Reduction) từ mọi nguồn cộng lại bị giới hạn ở **mức trần cứng tối đa `40%` (`0.40`)**.
- **Thứ tự tính toán 4 bước trên Server khi người chơi yêu cầu thi triển kỹ năng $k$:**
  1. **Bước 1 — Lấy chi phí gốc:** Đọc $\text{BaseManaCost}_k$ từ `SkillDefinition` (File 03) và ngưỡng sàn $\text{MinSkillCost}_k = \max(5,\ \lceil 0.60 \times \text{BaseManaCost}_k \rceil)$.
  2. **Bước 2 — Cộng tuyến tính mọi nguồn giảm phần trăm (`Additive Sum`):**
     $$\text{RawReduction} = \text{MasteryEff}_{0..0.20} + \text{InfusionEff} + \text{PassiveSpatial}_{0.05} + \text{AccessoryEff}_{0.15} + \text{BeaconAura}_{0.20}$$
     *(Các hiệu ứng giảm Mana được cộng tuyến tính vào tổng trước khi áp trần, tuyệt đối không nhân chồng liên tiếp. Không thể đặt nhiều `gathering_qi_beacon` cạnh nhau để cộng dồn).*
  3. **Bước 3 — Cắt trần cứng `40%` (`Hard Cap Clamping`):**
     $$\text{ClampedReduction} = \min(0.40,\ \max(0.0,\ \text{RawReduction}))$$
  4. **Bước 4 — Tính chi phí thực tế & Làm tròn lên (`Math.ceil`):**
     $$\text{EffectiveManaCost}_k = \max\left(\text{MinSkillCost}_k,\ \left\lceil \text{BaseManaCost}_k \times (1.0 - \text{ClampedReduction}) \right\rceil\right)$$
     *(Sử dụng `Math.ceil` đảm bảo mọi kỹ năng luôn tiêu tốn số nguyên Mana dương và không bao giờ giảm vượt quá `40%` do làm tròn xuống).*

#### C. Xử Lý Khi Không Đủ Mana (`Insufficient Mana Handling`)
Khi $\text{CurrentMana} < \text{EffectiveManaCost}_k$ tại thời điểm Server nhận gói tin thi triển kỹ năng:
1. **Server từ chối thi triển nguyên tử (`Reject Cast`):** Kỹ năng **không được kích hoạt**, **không trừ Mana**, **không đặt kỹ năng vào Cooldown**, và **không tích lũy Charge nội tại (Type D)**.
2. **Phản hồi Client (`Feedback`):** Server gửi mã trạng thái `CAST_FAILED_INSUFFICIENT_MANA` (có throttle tối đa `1 lần / 10 ticks` để chống spam gói tin); Client phát âm thanh cảnh báo nhẹ `arcanaworld:ui.mana_depleted` và nháy viền đỏ thanh Mana trên HUD trong `0.4s`.
3. **Nghiêm cấm:** Không cho phép dùng máu (HP) thay thế Mana trừ khi có cơ chế riêng được chỉ định rõ, và không cho phép thi triển kỹ năng nợ Mana âm (`CurrentMana < 0`).

### 4.2. Quy Tắc Hồi Phục Mana & Máy Trạng Thái Giao Tranh Chính Xác (`COMBAT` vs `OUT_OF_COMBAT` State Machine — `IMP-014`)

#### A. Sơ Đồ & Điều Kiện Chuyển Trạng Thái Giao Tranh (`CombatTagTimer = 160 ticks / 8.0s`)
Mỗi `ServerPlayerEntity` duy trì biến `lastCombatActionTick` trên `ArcanaPlayerComponent`. Người chơi đang ở trạng thái **`COMBAT` (`In-Combat`)** khi `world.getTime() - lastCombatActionTick < 160` (`8.0 giây`), và tự động chuyển về **`OUT_OF_COMBAT` (`OOC`)** ở tick thứ `160` nếu không có sự kiện giao tranh mới:

| Loại Sự Kiện Tương Tác | Có Đưa Vào / Làm Mới `COMBAT` (`160 ticks`) Không? | Quy Tắc Xử Lý Chi Tiết Trên Server |
| :--- | :---: | :--- |
| **1. Gây sát thương lên Quái vật / Boss / Người chơi địch (Cận chiến, Projectile, Kỹ năng, Linh Thú của mình)** | **CÓ (`YES`)** | Làm mới `lastCombatActionTick = world.getTime()` ngay khi đòn đánh hoặc projectile trúng đích hợp lệ. |
| **2. Nhận sát thương trực tiếp hoặc Projectile từ Quái vật / Boss / Người chơi địch** | **CÓ (`YES`)** | Làm mới `lastCombatActionTick` ngay cả khi sát thương bị hấp thụ bởi Khiên/Barrier. |
| **3. Đang ở trong Phiên Đấu Trường Đại Trùm (`Active Boss Arena Session`)** | **CÓ (`ALWAYS COMBAT`)** | Trong suốt thời gian Boss trong Arena còn sống và phiên đấu đang `ACTIVE`, mọi người chơi trong Arena bị khóa cứng ở trạng thái `COMBAT` (ngăn chạy góc phòng ngồi Bồ Đoàn hồi Mana OOC). |
| **4. Sát thương theo thời gian (`DoT`: Độc, Cháy, Chảy máu, Wither) từ kẻ địch** | **CÓ khi mới dính / KHÔNG khi chỉ nhảy tick phụ** | Khi đòn đánh ban đầu gắn DoT: đặt `COMBAT` `8.0s`. Các nhịp nhảy sát thương DoT tự động sau khi kẻ địch đã chết hoặc ngừng tấn công chỉ giữ kéo dài tối đa thêm `2.0s` sau khi hết DoT để tránh kẹt combat quá lâu. |
| **5. Sát thương môi trường thuần túy (Rơi ngã `Fall`, Ngạt nước `Drowning`, Xương rồng, Dung nham tự nhiên, Đói)** | **KHÔNG (`NO`)** | Nếu người chơi đang `OUT_OF_COMBAT` và bị té núi hoặc chạm xương rồng mà không có kẻ địch nào tham gia, **không chuyển sang `COMBAT`**. (Nếu đang sẵn trong `COMBAT`, bộ đếm `160 ticks` vẫn đếm lùi bình thường, không bị reset bởi sát thương rơi ngã). |
| **6. Đánh vào Hình Nhân Luyện Tập (`spirit_training_dummy`)** | **KHÔNG (`NO`)** | Không kích hoạt trạng thái `COMBAT` sinh tử (nhưng kỹ năng có chi phí gốc $\ge 30\text{ Mana}$ vẫn chịu `2.0s` Regen Delay). |

#### B. Tạm Dừng Hồi Mana Khi Dùng Kỹ Năng Nặng (`Regen Delay`) & Trần Hồi OOC (`+150%`)
1. **Regen Delay `2.0 giây` (`40 ticks`):** Mỗi lần thi triển thành công kỹ năng có chi phí gốc $\text{BaseManaCost} \ge 30\text{ Mana}$, quá trình hồi Mana tự nhiên bị tạm dừng trong **`2.0 giây` (`40 ticks`)** (không ảnh hưởng đến hồi Mana tức thì từ `instant_mana_capsule`).
2. **Công thức Hồi Mana Ngoài Giao Tranh & Quy tắc `max()` Không Cộng Dồn Cùng Loại (`IMP-014`):**
   - **`STARTING_VALUE` / `FINAL CAP`:** Tổng bonus tăng tốc độ hồi Mana ngoài giao tranh bị giới hạn ở **tối đa `+150%` (`+1.50`) so với tốc độ hồi gốc của Core Realm**:
     $$\text{Bonus}_{\text{OOC}} = \min\Big(1.50,\ \max(\text{PylonNodes}) + \max(\text{MeditationMats}) + \max(\text{IncenseBurners}) + \max(\text{FoodBuffs})\Big)$$
     $$\text{EffectiveOOCRegen} = \text{BaseOOCRegen}(\text{CoreRealm}) \times (1.0 + \text{Bonus}_{\text{OOC}})$$
   - **Quy tắc lấy nguồn cao nhất `max()`:** Nhiều khối cùng nhóm (`mana_pylon_node`, `cultivation_meditation_mat`, `qi_gathering_incense`) đặt cạnh nhau **tuyệt đối không cộng dồn với nhau** (Server chỉ lấy `max()` của 1 khối có hiệu suất cao nhất trong bán kính hợp lệ của từng nhóm).
   - Người chơi **không thể ngồi lên `cultivation_meditation_mat`** khi đang ở trạng thái `COMBAT` (và nếu đang ngồi mà bị đánh trúng chuyển sang `COMBAT`, nhân vật lập tức bị đẩy khỏi trạng thái thiền định).

### 4.3. Quy Tắc Bão Hòa Viên Nén Mana (`instant_mana_capsule` — Item 155, A-03) — `FINAL`

Để đồng bộ tuyệt đối giữa File 02, File 05, File 09, File 11 và các báo cáo kiểm chứng, quy tắc của **`instant_mana_capsule` (`arcanaworld:instant_mana_capsule` — Item 155)** được khóa thống nhất như sau:
1. **Cooldown Nhóm Vật Phẩm (`ManaConsumableGroup`):** **`6.0 giây` (`120 ticks`)** kiểm tra trên Server.
2. **Cửa Sổ Bão Hòa `30.0 Giây` (`600 ticks` Saturation Window):**
   - Khi người chơi sử dụng viên `instant_mana_capsule` đầu tiên (tại $t = 0\text{s}$), Server mở một cửa sổ bão hòa dài **`30.0 giây` (`600 ticks`)** gắn trực tiếp trên `ArcanaPlayerComponent` của `ServerPlayerEntity` (`manaCapsuleWindowStartTick` và `manaCapsuleUseCountInWindow`).
   - Trong suốt cửa sổ `30.0 giây` kể từ viên thứ nhất, mỗi viên tiếp theo (cách nhau tối thiểu `6.0s` do Cooldown) có hiệu suất giảm dần theo bậc: **Viên 1 (`100%`) $\rightarrow$ Viên 2 (`100%`) $\rightarrow$ Viên 3 (`50%`) $\rightarrow$ Viên 4 (`50%`) $\rightarrow$ Viên 5 (`25%` hiệu lực sàn)**.
   - Khi $t \ge 30.0\text{s}$ kể từ viên đầu tiên (`world.getTime() - manaCapsuleWindowStartTick >= 600`), cửa sổ bão hòa tự động đóng lại và bộ đếm `manaCapsuleUseCountInWindow` reset về `0`; viên tiếp theo sẽ mở một cửa sổ `30.0s` mới ở mức `100%`.

#### Bảng Ví Dụ Dùng 1–5 Viên `instant_mana_capsule` Liên Tiếp Trong Cửa Sổ `30.0 Giây`
*(Bao gồm cả bản tiêu chuẩn và bản có cờ nghề nghiệp `crafted_by_master_apothecary` tăng `+15%` hiệu lực thuốc từ File 09):*

| Lần Dùng Trong Cửa Sổ `30.0s` | Thời Điểm Bấm Dùng Ngắn Nhất (`CD = 6.0s`) | Hệ Số Hiệu Lực Bão Hòa (`FINAL`) | Lượng Mana Hồi — Bản Chuẩn (`Gốc = 60 Mana`) | Lượng Mana Hồi — Bản `crafted_by_master_apothecary` (`+15%`, `Gốc = 69 Mana`) | Tổng Mana Tích Lũy Sau Khi Dùng (Chuẩn / Master Apothecary) |
| :-: | :---: | :---: | :---: | :---: | :---: |
| **Viên 1** | `t = 0.0s` (`Tick 0`) | **`100%`** | **`+60.0 Mana`** | **`+69.0 Mana`** | `60.0 Mana` / `69.0 Mana` |
| **Viên 2** | `t = 6.0s` (`Tick 120`) | **`100%`** | **`+60.0 Mana`** | **`+69.0 Mana`** | `120.0 Mana` / `138.0 Mana` |
| **Viên 3** | `t = 12.0s` (`Tick 240`) | **`50%`** | **`+30.0 Mana`** | **`+34.5 Mana`** | `150.0 Mana` / `172.5 Mana` |
| **Viên 4** | `t = 18.0s` (`Tick 360`) | **`50%`** | **`+30.0 Mana`** | **`+34.5 Mana`** | `180.0 Mana` / `207.0 Mana` |
| **Viên 5** | `t = 24.0s` (`Tick 480`) | **`25%` *(Sàn)* ** | **`+15.0 Mana`** | **`+17.25 Mana`** | `195.0 Mana` / `224.25 Mana` |
| *(Reset cửa sổ)* | `t = 30.0s` (`Tick 600`) | *Reset về `0`* | *Cửa sổ `30.0s` cũ kết thúc; viên kế tiếp tại $t \ge 30.0\text{s}$ tính là Viên 1 (`100%`) của cửa sổ mới.* | — | — |

#### Quy Tắc Biên & Chống Khai Thác Cho `instant_mana_capsule` (Edge Cases & Anti-Exploit)
1. **Đổi chiều không gian (`Dimension Change`):** Bộ đếm `manaCapsuleWindowStartTick`, `manaCapsuleUseCountInWindow` và Cooldown `6.0s` được **giữ nguyên 100%** khi đi qua cổng Nether, End hoặc cổng Rift Arena.
2. **Logout / Relog / Server Restart:** Được lưu bền vững vào NBT của `ArcanaPlayerComponent`; thoát game vào lại **không xóa bộ đếm bão hòa và không xóa Cooldown**.
3. **Tử trận (`Player Death`):** Khi người chơi thực sự chết và hồi sinh (`Respawn`), bộ đếm bão hòa `manaCapsuleUseCountInWindow` được **reset về `0`**.
4. **Sử dụng tay phụ (`Offhand`):** Cho phép cầm và bấm dùng ở cả `MainHand` hoặc `Offhand`, nhưng cả hai tay đều đọc và ghi vào **cùng một bộ đếm bão hòa và cùng một `ManaConsumableGroup` Cooldown `6.0s`** trên `ServerPlayerEntity` (đổi tay không lách được Cooldown).
5. **Cấm máy tự động dùng hộ (`Dispenser / FakePlayer Prohibition`):** `DispenserBlock`, `Dropper` hoặc thực thể giả lập (`FakePlayer`) **bị chặn hoàn toàn** không thể kích hoạt `instant_mana_capsule` lên người chơi; vật phẩm chỉ có thể được tiêu thụ trực tiếp bởi hành động `use()` của `ServerPlayerEntity` thật.

---

## 5. THỨC TỈNH ĐA HỆ & VÒNG CHỌN HỆ (MULTI-SCHOOL AWAKENING & RADIAL WHEEL)

### 5.1. Thức Tỉnh Bẩm Sinh & Thức Tỉnh Bổ Sung (Tối Đa 5 Hệ) — `CONFIRMED` / `TBD`
1. **Thức tỉnh bẩm sinh:** Sở hữu 2 hệ (`2.0%`), 3 hệ (`1.0%`), 4 hệ (`0.5%`), 5 hệ (`[TBD-02-01]` — đề xuất `0.1%`, còn lại 1 hệ = `96.4%`). Không bao giờ cấp trùng hệ.
2. **Thức tỉnh bổ sung tại Đô Thị:** Thực hiện tại **Buồng Tái Cấu Trúc Cộng Hưởng (`arcanaworld:resonance_chamber`)** trong `Elemental Awakening Institute`, giới hạn tối đa **5 hệ / nhân vật** (`[TBD-02-02]` về biểu phí ₳ và vật liệu).
3. **Hợp nhất Gánh Nặng Đa Hệ & Ngộ Tính Tương Hỗ:**
   - **Multi-School Burden:** Sở hữu 2 hệ cần thời gian/EXP tu luyện gấp **`1.5x`** so với 1 hệ (`CONFIRMED`); công thức mở rộng cho 3–5 hệ đang ở trạng thái `[TBD-02-03]`.
   - **Resonance Synergy:** Hệ mới thức tỉnh có bậc Elemental Realm thấp hơn Core Realm hiện tại của nhân vật được nhận thêm $+25\%$ tốc độ nhận EXP mỗi bậc chênh lệch cho đến khi đuổi kịp bậc hiện tại.

### 5.2. Quy Tắc Chi Tiết Vòng Chọn Hệ (`Radial Wheel`), Thao Tác & Đồng Bộ Mạng — `LOCKED`
1. **Mở Vòng Chọn Hệ & Điều Khiển (`Input & Controls`):**
   - **Phím bấm:** Giữ phím cấu hình `key.arcanaworld.radial_wheel` (`[TBD-02-04]`, mặc định **Hold G** theo Decision Log (`DECISION C — OWNER APPROVED`; Skill 2 vẫn là `R`), người chơi tùy chỉnh trong menu Controls Vanilla) để hiển thị Vòng Chọn Hệ gồm tối đa 5 phân đoạn (Sectors) ứng với các hệ đã thức tỉnh.
   - **Cách chọn:** Di chuột về hướng phân đoạn của hệ muốn chọn và nhả phím (hoặc bấm phím số `1..5` khi vòng đang mở để chọn nhanh).
   - **Không Pause Game (`Non-Pausing Overlay`):** Mở `Radial Wheel` **không bao giờ tạm dừng thế giới** (cả trong Singleplayer lẫn Multiplayer); người chơi vẫn có thể di chuyển bằng `WASD` trong khi giữ vòng chọn.
2. **Hành Vi Trong Các Trạng Thái Đặc Biệt (`Contextual Behavior`):**
   - **Đang bơi, đang chạy hoặc đang cưỡi Linh Thú (`Spirit Beast`) / thú cưỡi:** Cho phép mở `Radial Wheel` và đổi hệ bình thường.
   - **Đang mở GUI khác (Inventory, Rương, Máy Magitech, Hội thoại NPC) hoặc đang gõ Chat:** Tự động vô hiệu hóa phím mở `Radial Wheel` để tránh xung đột phím.
   - **Đang trong quá trình Cast Time / Channeling kỹ năng:** Nếu người chơi xác nhận đổi sang hệ mới giữa lúc đang thi triển dở một kỹ năng có thời gian niệm, kỹ năng đang niệm bị hủy an toàn (theo quy tắc Interrupt ở File 03) rồi mới chuyển sang hệ mới.
3. **Vòng Đời Nội Tại Khi Đổi Hệ (`IMP-001`..`IMP-004`):**
   - Chỉ nội tại của `activeSchool` mới hoạt động.
   - Khi đổi hệ, bộ đếm tích lũy (Type D) của hệ cũ tạm dừng và giảm dần theo quy tắc Decay; trạng thái Manual Stance (Type B) của hệ cũ trở về mặc định; `passiveCooldownEndTick` được giữ nguyên trên Server.
   - Không thể đổi hệ để duy trì đồng thời nhiều nội tại mạnh từ nhiều hệ.
   - Bể Mana dùng chung; Cooldown kỹ năng lưu riêng theo từng `Skill ID`; **thời gian khóa chuyển hệ (`School Switch Cooldown`) là `0.5 giây` (`10 ticks`)**.
4. **Giao Thức Đồng Bộ Mạng & Fallback Dữ Liệu (`Networking & Data Fallback`):**
   - **Gói tin C2S:** Khi người chơi chọn một hệ khác với `activeSchool` hiện tại, Client gửi gói tin `SelectActiveSchoolC2SPayload(Identifier targetSchoolId)`.
   - **Kiểm thực phía Server (`Server Validation`):** Server kiểm tra: (a) người chơi còn sống, (b) đã qua `10 ticks` kể từ lần đổi hệ trước, (c) `targetSchoolId` tồn tại trong tập `awakenedSchools` của người chơi đó. Nếu hợp lệ, Server cập nhật `activeSchool`, xử lý vòng đời nội tại và phát gói tin đồng bộ `SyncActiveSchoolS2CPayload` về Client và các người chơi xung quanh. Nếu bất hợp lệ (gói tin giả mạo hệ chưa mở khóa), Server từ chối và ghi cảnh báo rate-limit.
   - **Fallback khi dữ liệu thiếu/lỗi (`Data Corruption Fallback`):** Khi tải dữ liệu người chơi (`readNbt`), nếu `activeSchool` bị `null` hoặc không nằm trong `awakenedSchools`, Server tự động gán `activeSchool = awakenedSchools.getFirst()`. Nếu `awakenedSchools` rỗng (do lỗi di trú dữ liệu cũ), Server tự động khởi tạo 1 hệ Tier 1 hợp lệ theo seed UUID của người chơi và ghi log khôi phục để nhân vật không bao giờ bị kẹt không có hệ.

---

## 6. BỐN HOẠT ĐỘNG TU LUYỆN, CHỐNG TREO MÁY, ĐỘT PHÁ & QUY TẮC TỬ TRẬN / HỒI SINH

### 6.1. Bốn Phương Thức Tu Luyện & Chống Treo Máy (`Anti-AFK Engine`) — `LOCKED`
1. **Bốn phương thức tu luyện:** (1) Môi trường (`Environmental`), (2) Thực chiến (`Combat`), (3) Thiền định (`Meditation` — suy giảm hiệu suất sau 5 phút ngồi liên tục), (4) Chuyên biệt (`Specialized`).
2. **Server-Side Anti-AFK Engine:** Đứng yên quá `60 giây` không tương tác hợp lệ (không thay đổi góc nhìn/vị trí hoặc lặp lại cùng một gói tin theo chu kỳ cố định của macro) sẽ ngừng cộng EXP môi trường; đánh vào `spirit_training_dummy` không kích hoạt tích lũy Charge nội tại Type D và giới hạn tối đa `5%` thanh Mastery mỗi ngày trong game (`24,000 ticks`).

### 6.2. Chuỗi Ưu Tiên Cứu Mạng Nguyên Tử 3 Nguồn (`Atomic Lifesaving Priority`) — `FINAL`
Khi người chơi nhận một đòn sát thương chí tử ($\text{HP} \le 0$, trừ sát thương rơi xuống Void hoặc lệnh `/kill`), Server thực thi bộ kiểm tra nguyên tử theo **đúng thứ tự ưu tiên 3 nguồn cố định** dưới đây và chỉ kích hoạt **duy nhất 1 nguồn đầu tiên sẵn sàng**, đồng thời đặt khóa chống kích hoạt trùng (`lifesavingLockoutTicks = 200 ticks / 10.0s`) để các nguồn phía sau không bị tiêu hao oan:
1. **Bước 1 — Nội tại Hệ Quang (`arcanaworld:light_last_bastion`):** Kiểm tra nếu `activeSchool == light` và nội tại không trong ICD (`900.0s` / `15 phút`). Nếu thỏa mãn $\rightarrow$ Giữ người chơi ở lại với **`10% Max HP`**, đặt ICD `900.0s` cho `light_last_bastion` và dừng chuỗi kiểm tra.
2. **Bước 2 — Bùa Phượng Hoàng (`arcanaworld:phoenix_rebirth_feather_charm` — Item 175):** Nếu Bước 1 không kích hoạt, kiểm tra túi đồ chính hoặc hai tay (OAD-R2-01) xem có `phoenix_rebirth_feather_charm` và không trong ICD (`900.0s` / `15 phút`). Nếu thỏa mãn $\rightarrow$ Kích hoạt tái sinh Phượng Hoàng, đặt ICD `900.0s` (tiêu hao đúng 1 bùa khi Phoenix thực sự kích hoạt; không tiêu hao nếu nguồn trước đã cứu) và dừng chuỗi kiểm tra.
3. **Bước 3 — `Totem of Undying` (Vanilla Minecraft):** Nếu hai nguồn của mod đều không khả dụng, chuyển giao sự kiện về logic `Totem of Undying` chuẩn của Vanilla (nếu người chơi đang cầm trên `MainHand` hoặc `Offhand`).

### 6.3. Quy Tắc Tử Trận, Hồi Sinh & Bảo Toàn Trạng Thái (`Death & Recovery Contract`) — `LOCKED`
Khi cả 3 nguồn cứu mạng đều không kích hoạt và người chơi thực sự tử trận (`onPlayerDeath` $\rightarrow$ `ServerPlayerEvents.COPY_FROM` khi `Respawn`):

| Thành Phần Trạng Thái | Quy Tắc Xử Lý Khi Tử Trận & Hồi Sinh Trên Server |
| :--- | :--- |
| **1. Thanh Mana (`CurrentMana`)** | Khi hồi sinh, nhân vật khởi đầu với **`50% TotalMaxMana`** (tránh việc vừa sống dậy ở điểm hồi sinh đã có thể spam ngay toàn bộ chuỗi kỹ năng hạng nặng hoặc ngược lại bị `0 Mana` không tự vệ được). |
| **2. Cooldown Kỹ Năng & Nội Tại (`Cooldowns & ICDs`)** | • Cooldown của kỹ năng thường (Skill 1–3) được xóa khi hồi sinh.<br>• **Cooldown của Ultimate (Skill 4) và toàn bộ Internal Cooldown (ICD) của Nội tại (`light_last_bastion` `900s`, `plant_living_bark` `45s`, `blood_sanguine_instinct` `20s`, v.v.) ĐƯỢC GIỮ NGUYÊN 100% theo `world.getTime()`** (tuyệt đối không thể tự sát để reset ICD cứu mạng hay Ultimate). |
| **3. Bộ Đếm Tích Lũy & Stance Nội Tại (`Type B / Type D`)** | • Toàn bộ điểm tích lũy tạm thời (`Voltage`, `Temporal Charge`, `Entropy`) xóa về `0`.<br>• Trạng thái `Manual Stance` (`Type B`) đưa về trạng thái mặc định của hệ đó (`Guard`, `Veil`, `Echo`, `Anchor`). |
| **4. Túi Đồ & Thẻ Căn Cước (`Inventory & Soulbound Items`)** | • Tuân thủ gamerule `keepInventory` của thế giới cho các vật phẩm thông thường.<br>• Riêng **Thẻ Căn Cước Số Hóa (`arcana_id_card`)** và số dư tiền **Arcana Credit (₳)** gửi trong tài khoản ngân hàng ATM (`arcana_terminal`) luôn được **bảo toàn 100% trên dữ liệu nhân vật**, không bao giờ rơi mất khi chết. |
| **5. Tử trận trong Đấu Trường Vết Nứt (`Rift Boss Arena Death`)** | • **Chế độ Solo:** Phiên đấu Boss kết thúc thất bại; người chơi được hồi sinh an toàn về tọa độ `ReturnAnchor` tại Overworld (hoặc giường/điểm spawn nếu `ReturnAnchor` bị chặn), hầm ngục đóng lại và dọn dẹp thực thể.<br>• **Chế độ Co-op (Tổ đội):** Nếu còn ít nhất 1 đồng đội sống sót đang chiến đấu trong Arena, người chơi vừa chết hồi sinh ở **Đài Quan Sát Cách Ly (`Spectator Alcove`)** hoặc tại `ReturnAnchor` bên ngoài và không thể quay lại giữa chừng cùng một lượt đánh Boss đó để chống zerg-rush vô hạn. |
| **6. Linh Thú (`Spirit Beast`) khi chủ nhân chết** | **Linh Thú (`Spirit Beast`)** đang triệu hồi lập tức được tự động thu hồi an toàn về trạng thái nghỉ (`RECALLED`) trong dữ liệu sở hữu của chủ nhân, không bị bỏ rơi hay chết oan tại hiện trường. |

---

## 7. LIÊN KẾT PHỤ THUỘC CHÉO (CROSS-DOCUMENT DEPENDENCIES)

- **Tổng mục lục, Lộ trình 8 Phase & Quy chuẩn toàn dự án:** Tham chiếu `./00_MASTER_INDEX.md`.
- **Lore thế giới, 4 Đại Thế Lực, Faction Standing & Quest Framework:** Tham chiếu `./01_GAME_LORE_AND_WORLD_SETTING.md`.
- **17 Nội tại theo 4 Kiến trúc (A/B/C/D) & 68 Kỹ năng chủ động:** Tham chiếu `./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md`.
- **28 Vũ khí (10 Archetypes), 17 Công cụ sinh tồn, 38 Phụ gia Magitech (7 nhóm) & Global Combat Caps:** Tham chiếu `./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md`.
- **216 Vật phẩm (`001`–`216`) & Ma trận phụ thuộc 14 cột:** Tham chiếu `./05_MATERIALS_AND_ITEM_CATALOG.md`.
- **19 Khối máy móc/chức năng, 5 Mô-đun nâng cấp máy, Pylon & Trận đài:** Tham chiếu `./06_BLOCKS_AND_MAGITECH_MACHINES.md`.
- **Cấu trúc thế giới, Viện Thức Tỉnh & Đấu Trường Vết Nứt:** Tham chiếu `./07_STRUCTURES_AND_WORLDGEN.md`.
- **Quái vật, Đại Trùm & Hệ thống Linh Thú (`Spirit Beast`):** Tham chiếu `./08_ENTITIES_MOBS_AND_BEAST_TAMING.md`.
- **4 Nghề nghiệp chuyên môn & Giao diện NPC 3-Tab:** Tham chiếu `./09_PROFESSIONS_AND_SKILL_TREES.md`.
- **Quy tắc cải tiến bắt buộc (`IMP-001`..`IMP-020`):** Tham chiếu `./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`.

---

## 8. NHẬT KÝ THAY ĐỔI (CHANGE LOG)
- **v2.2.0 (`IMPLEMENTATION READY BASELINE`):** Tách bạch 3 trạng thái ở phần đầu tài liệu (`LOCKED_WITH_TBD`, `FINAL`/`STARTING_VALUE`/`TBD`, `SPEC_READY`); đồng bộ số lượng chuẩn toàn cục (`28 Vũ khí`, `216 Vật phẩm`, `19 Khối máy móc/chức năng`, `Linh Thú (Spirit Beast)`) và đường dẫn tương đối; bổ sung Bảng Tiến Trình, Công Thức EXP & Quy Tắc Chết/Respec cho cả 3 trục; bổ sung Ma Trận Tương Quan 3 Trục & chứng minh cân bằng Chuyên sâu 1 Hệ vs. Đa Hệ; bổ sung Công thức Mana hoàn chỉnh, thứ tự cộng tuyến tính Cost Reduction trước khi cắt trần `40%` và làm tròn `Math.ceil`; chuẩn hóa Quy tắc Bão hòa `instant_mana_capsule` (Item 155, A-03: cửa sổ `30.0s`, bậc `100% -> 100% -> 50% -> 50% -> 25%` kèm bảng ví dụ 1–5 viên và quy tắc biên); bổ sung Máy trạng thái giao tranh (`COMBAT` vs `OUT_OF_COMBAT` `160 ticks`) và quy tắc `max()` không cộng dồn; bổ sung đặc tả chi tiết `Radial Wheel` & gói tin `SelectActiveSchoolC2SPayload`; bổ sung `Death & Recovery Contract` và Chuỗi Ưu Tiên Cứu Mạng Nguyên Tử 3 Nguồn.
- **v2.1.0:** Đồng bộ hóa toàn diện với `./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`: bổ sung Global Mana Cost Reduction Cap (`40%`), Out-of-Combat Regen Cap (`+150%`), quy tắc bão hòa thuốc Mana, xóa perk Mastery giảm ICD nội tại và thiết lập thứ tự ưu tiên cứu mạng nguyên tử trên Server.

