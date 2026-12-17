# ARCANA WORLD — HỆ THỐNG 4 NGHỀ NGHIỆP, GIAO DIỆN NPC 3-TAB & KINH TẾ NGƯỜI CHƠI (09_PROFESSIONS_AND_SKILL_TREES)

> **OAD-R2-02 / Remake precedence — 2026-12-15:** Last Stand chỉ là shield sau nonfatal threshold crossing. Fatal chain: **Light → Phoenix → Vanilla Totem → Death**. Mô tả cũ có Last Stand trong chuỗi chí tử đã bị thay thế. Với remake, dùng TC-05 schema221/world mới và TC-04 protocol1; schema220/alias migration cũ chỉ là reference. Authority hiện hành: `docs/DEVELOPMENT_ROADMAP.md` và SSOT chuyên ngành; không khôi phục hợp đồng Remake đã xóa. Không coi báo cáo DOC/STATIC lịch sử là runtime acceptance.

## R1A — Owner Approved, 2026-12-15

Owner đã duyệt `OAD-R1A-01`..`08` trong `DESIGN_DECISION_LOG.md`; các quyết định này supersede những đoạn cũ trái nội dung tương ứng, kể cả đoạn đang mang nhãn LOCKED. Tham chiếu catalog bằng registry ID; số thứ tự chỉ phục vụ tra cứu. Đây là phê duyệt thiết kế/phạm vi, chưa phải runtime validation.

Phoenix30%/1bùa/ICDriêng900s; collar5blocks/15HPphút/nonstack; insurance500₳ (STARTING_VALUE), atomic once; dual-beastLv100/khác vai trò/1.35x; arenaALIVE/DOWNED/DEAD/OBSERVER với1revive3.5s/35%mana/40%HP; lifesaving3nguồn/200ticks grace/ICDriêng; LastStand shield riêng theo OAD-R2-02; taming2.5s/1.5s; phát triển world mới, giữ saves/aliases. Các policy phụ chưa duyệt vẫn TBD và không được mã hóa thành mặc định ẩn. Chi tiết và phạm vi chặn xem `docs/remake/TECHNICAL_CONTRACT.md` từ repository root.
**Phiên bản tài liệu:** 2.2.0 (`IMPLEMENTATION READY BASELINE` — `IMP-014`, `IMP-016`, `IMP-017`, Review P0–P2 Synchronized)  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Trạng thái Thiết kế (Design Status):** `LOCKED`  
**Trạng thái Thông số (Parameter Status):** `FINAL` (cho ID, trần cứng, quy tắc an toàn) · `STARTING_VALUE` (cho chỉ số cân bằng khởi điểm)  
**Trạng thái Triển khai (Implementation Status):** `SPEC_READY (DOC_VALIDATED / STATIC_VALIDATED — PENDING RUNTIME IMPLEMENTATION)`

---

## 1. MỤC ĐÍCH & PHẠM VI TÀI LIỆU (DOCUMENT PURPOSE & SCOPE)

- **Mục đích:** Đây là **Nguồn Dữ Liệu Chính Thức (SSOT)** định nghĩa hệ thống 4 Đại Nghề Đô Thị (`Arcane Blacksmith`, `Apothecary & Alchemist`, `Magitech Engineer`, `Rift Stalker`), cây kỹ năng nghề 3 bậc (Lv 1–100, tổng cộng **36 Perks = 4 Nghề × 9 Perks**) đã được kiểm toán chống lạm phát chỉ số chiến đấu (`IMP-016`, `IMP-017`), kiến trúc **Giao Diện Tương Tác NPC 3-Tab (`Trade / Quest / Service`)**, hệ thống **Phân Cấp 3 Bậc Thợ Rèn NPC theo Vùng** và mô hình kinh tế tuần hoàn giữa Chơi Đơn (Solo) và Chơi Mạng (Multiplayer Co-op).
- **Phạm vi:** Liên kết trực tiếp với hệ thống rèn trang bị ở [04_WEAPONS_TOOLS_FORGING_ENCHANTING.md](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md), nguyên liệu/đan dược ở [05_MATERIALS_AND_ITEM_CATALOG.md](./05_MATERIALS_AND_ITEM_CATALOG.md), máy móc ở [06_BLOCKS_AND_MAGITECH_MACHINES.md](./06_BLOCKS_AND_MAGITECH_MACHINES.md), **Linh Thú (`Spirit Beast`)** ở [08_ENTITIES_MOBS_AND_BEAST_TAMING.md](./08_ENTITIES_MOBS_AND_BEAST_TAMING.md) và các công trình đặt NPC ở [07_STRUCTURES_AND_WORLDGEN.md](./07_STRUCTURES_AND_WORLDGEN.md).
- **Quy ước phân loại thông số (`Parameter Classification`):**
  - `FINAL`: Toàn bộ `profession_id`, `perk_id` (36 Perks), quy tắc cấm cộng thẳng chỉ số chiến đấu cho người chơi và Linh Thú, trần `3 Khe Phụ Gia Enchant`, trần `+15%` dược lực của `Apothecary` (tuân thủ cửa sổ bão hòa `30.0s` của `instant_mana_capsule`), trần `+15%` rơi nguyên liệu thường (loại trừ Boss-exclusive drops), Ngân sách `Chế Độ Song Thú` (`Dual Spirit Beast Mode` — `1.35x`), và giao dịch nguyên tử `Atomic NPC Trade`.
  - `STARTING_VALUE`: Công thức điểm kinh nghiệm nghề mỗi cấp, biểu giá tiền tệ `Arcana Credit (₳)` tại NPC và giới hạn tồn kho làm mới mỗi `24.000 ticks`.

---

## 2. TRIẾT LÝ THIẾT KẾ, VÒNG ĐỜI NGHỀ NGHIỆP & CÔNG THỨC EXP LV 1–100 (`IMP-017`)

### 2.1. Ba Nguyên Tắc Cốt Lõi
1. **Không khóa cứng lựa chọn (Unrestricted Multi-Profession):** Một nhân vật có thể tự do học và luyện cả 4 nghề lên Lv 100 nếu đầu tư thời gian.
2. **Tạo giá trị kinh tế & tiện ích thực sự thay vì cộng dồn sát thương ảo (`IMP-017`):** Các Perk nghề nghiệp chỉ tập trung vào **tiết kiệm nguyên liệu, tăng sản lượng thu hoạch/luyện đan, mở rộng cửa sổ QTE rèn đúc, mở khóa chế tạo cấp cao, tối ưu hóa máy móc và chăm sóc Linh Thú (`Spirit Beast`)**. Không một Perk nghề nào được cộng thẳng sát thương/máu cho người chơi hoặc Linh Thú, và không vượt qua các mức trần toàn cục (`3 Khe Phụ Gia Enchant tối đa`, `Global CDR Cap 35%`, `Armor Pen Cap 40%`, `Resistance Cap 75%`).
3. **Kết nối hoàn hảo giữa Solo và Co-op:** Người chơi Solo không muốn tự cày nghề rèn/dược có thể tìm gặp các NPC chuyên gia để thuê dịch vụ bằng tiền **Arcana Credit (₳)**; trong khi ở chế độ Co-op, việc phân công mỗi người chuyên sâu 1 nghề giúp tiết kiệm hàng chục nghìn ₳ phí dịch vụ NPC.

---

### 2.2. Vòng Đời Nghề Nghiệp, Công Thức EXP Lv 1–100 & Chống AFK Crafting (`Profession Lifecycle & EXP Curve`)

1. **Cơ Chế Mở Khóa, Bảo Toàn Khi Chết & Chuyển Đổi Trọng Tâm (`Unlock, Death Persistence & Specialization` — `FINAL`):**
   - **Mở khóa tự nhiên:** Ngay từ đầu game, cả 4 nghề đều mở sẵn ở **Lv 1** trong `PlayerProfessionComponent` (không bị khóa bởi Phe phái hay Nhiệm vụ). Thực hiện bất kỳ thao tác hợp lệ nào của nghề đó sẽ tự động cộng EXP cho nghề tương ứng.
   - **Không mất tiến trình khi chết (`Zero Death Penalty`):** Cấp độ nghề (`Lv 1–100`), điểm EXP nghề đang tích lũy và toàn bộ Perk đã mở được bảo toàn **100% khi nhân vật tử trận**, đổi Dimension hoặc nâng cấp phiên bản.
   - **Không cần Tẩy Điểm (`No Respec Needed`):** Vì mỗi nghề tự động mở khóa đủ 3 Perks ở mỗi bậc khi đạt các mốc cấp độ (`Lv 10, 20, 30` cho Bậc 1; `Lv 40, 55, 70` cho Bậc 2; `Lv 80, 90, 100` cho Bậc 3), người chơi đạt Lv 100 ở một nghề sẽ sở hữu trọn vẹn cả 9 Perks của nghề đó mà không bao giờ sợ cộng sai điểm.
2. **Công Thức EXP Nghề Nghiệp Từ Lv 1 Đến Lv 100 (`Profession EXP Formula` — `STARTING_VALUE`):**
   - Lượng EXP cần thiết để thăng từ cấp $L$ lên $L + 1$ ($1 \le L < 100$) được tính theo hàm bậc hai phân đoạn:
     $$\text{EXP}_{\text{next}}(L) = \left\lfloor 50 + 15 \times L + 1.2 \times L^2 \right\rfloor$$
   - **Bảng Mốc EXP Tham Chiếu:**
     - **Bậc 1 — Tập Sự (`Lv 1 -> 30`):** Cấp 1 cần `66 EXP`; Cấp 30 cần `1.580 EXP` (Tổng từ Lv 1 đến Lv 30 $=18.229\text{ EXP}$, cộng các bước $L=1..29$; ước lượng ~2–3 giờ chơi tự nhiên chưa có đo runtime).
     - **Bậc 2 — Lành Nghề (`Lv 31 -> 70`):** Cấp 50 cần `3.800 EXP`; Cấp 70 cần `6.980 EXP` (Tổng từ Lv 1 đến Lv 70 $=173.921\text{ EXP}$, cộng các bước $L=1..69$).
     - **Bậc 3 — Đại Sư (`Lv 71 -> 100`):** Cấp 99 lên 100 cần `13.296 EXP` (Tổng tích lũy toàn trình `Lv 1 -> 100` $473.180\text{ EXP}$ (tổng $\sum_{L=1}^{99}\text{EXP}_{\text{next}}(L)$ theo công thức trên)).
3. **Quy Tắc Suy Giảm EXP Theo Bậc Công Thức & Chống AFK Macro (`Anti-AFK & Trivial Recipe Decay` — `FINAL`):**
   - **Suy giảm khi lặp lại công thức cấp thấp (`Tier Gap Decay`):** Nếu cấp nghề hiện tại của người chơi vượt quá cấp khuyến nghị của công thức chế tạo trên `25 cấp`, lượng EXP nghề nhận được giảm `50%`; vượt quá `40 cấp` thì giảm về **`0 EXP`** (ngăn việc đứng đập hàng nghìn thỏi đồng cấp 1 để lên Đại Sư Lv 100).
   - **Suy giảm khi spam cùng 1 công thức liên tiếp (`Same-Recipe Repetition Decay`):** Trong cửa sổ `10 phút`, từ lần chế tạo thứ `21` trở đi của cùng một `recipe_id`, EXP nhận được giảm xuống `25%`.
   - **Cấm nhận EXP từ Hopper / Máy tự động không có thao tác người chơi (`Active Player Interaction Requirement`):** Máy móc chạy tự động qua Hopper (`module_automation`) chỉ sản xuất vật phẩm, **không tự cộng EXP nghề** nếu người chơi không trực tiếp lấy thành phẩm hoặc hoàn thành thao tác QTE/pha chế.

---

### 2.3. Bảng Cam Kết Không Khóa Nội Dung Cốt Lõi (`Non-Mandatory Profession Guarantee` — `FINAL`)

Để đảm bảo không một người chơi nào bị ép phải cày cả 4 nghề mới hoàn thành được tiến trình Core Realm C1–C6 hay đánh bại World Boss, hệ thống cam kết lộ trình thay thế công bằng 100% qua NPC 3-Tab:

| Nhu Cầu Gameplay Cốt Lõi | Lộ Trình Khi Tự Học Nghề (`Self-Sufficient Profession Path`) | Lộ Trình Khi KHÔNG Học Nghề (`Non-Profession / NPC Service Path`) |
| :--- | :--- | :--- |
| **1. Chế tạo, Sửa chữa & Khảm Phụ Gia Vũ Khí (Tier 1–6)** | Tự rèn trên `magitech_anvil` với cửa sổ QTE rộng hơn (`+35%`), tốn ít nhiên liệu hơn (`-25%`) và tự đúc vũ khí Tier 6 ở Lv 100 `Arcane Blacksmith`. | Đem nguyên liệu + khuôn đúc đến **Tab 3 (`Forge / Service`)** của NPC Thợ Rèn Thôn Quê (T1–T2), Kỹ Sư Korin (T2–T4) hoặc Nghệ Nhân Hắc Thị (T5–T6) để thuê rèn/sửa bằng tiền **Arcana Credit (₳)**. |
| **2. Đan Dược Đột Phá Cảnh Giới & Thuốc Kháng Môi Trường** | Tự pha chế bằng `alchemical_centrifuge`, có cơ hội nhân đôi mẻ đan Cấp 1–3 (`25%`) và tăng `+15%` hiệu lực bình thuốc tự chế (`Apothecary`). | Mua trực tiếp thuốc kháng môi trường, `instant_mana_capsule` tại **Tab 1 (`Trade`)** hoặc thuê NPC Y Sĩ Đô Thị Elena / Dược Sư Ẩn Cư bào chế Đan Đột Phá Cấp 1–5 tại **Tab 3 (`Service`)**. |
| **3. Vận hành Máy Móc Magitech & Thức Tỉnh Đa Hệ** | Kỹ Sư `Magitech Engineer` mở rộng bán kính điện Pylon lên `30m`, tự chế 5 Mô-đun nâng cấp và tự lắp `resonance_chamber` tại nhà ở Lv 100. | Mọi người chơiLv 1 đều đặt và dùng được máy cơ bản (`induction_smelter`, `alchemical_centrifuge`, `mana_pylon_node` bán kính `24m`); sử dụng miễn phí `resonance_chamber` công cộng tại công trình `awakening_institute`. |
| **4. Thuần hóa, Trang bị, Hồi sinh & Tiến hóa Linh Thú (`Spirit Beast`)** | `Rift Stalker` bắt Linh Thú nhanh hơn (`1.5s`), hồi sinh nhanh hơn (`84s`), còi xa hơn (`36m`) và mở khóa **Chế Độ Song Thú (`1.35x` Budget)** ở Lv 100. | Người chơi không học nghề vẫn bắt được cả 3 Linh Thú (`2.5s`), đeo đủ 2 khe Trang Bị Linh Thú, tiến hóa Lv 50 (`+20% HP / +15% Dmg`) và hồi sinh Linh Thú bình thường tại `beast_stasis_pod` (`120s`) hoặc qua NPC. |

---

## 3. HỆ THỐNG BỐN ĐẠI NGHỀ & CÂY KỸ NĂNG 3 BẬC (LV 1–100) — `LOCKED (IMP-016, IMP-017)`

### 3.1. Nghề 1 — Thợ Rèn Ma Pháp (`Arcane Blacksmith`)
- **Nguồn nhận EXP nghề:** Nung hợp kim trong `induction_smelter`, đập búa QTE trên `magitech_anvil`, rèn vũ khí/giáp/công cụ và khảm phụ gia Enchant.
- **Cây Kỹ Năng 3 Bậc (9 Perks):**
  - **Bậc 1 — Tập Sự (Lv 1–30):**
    - *Nhiệt Hỏa Thuần Thục (`Lv 10`):* Kéo dài thời gian phôi duy trì ngưỡng Đỏ Rực (`1200–1500°C`) thêm `+5.0s` sau khi lấy khỏi lò.
    - *Búa Rèn Bền Bỉ (`Lv 20`):* Giảm `50%` hao mòn độ bền của công cụ khi thao tác rèn và sửa chữa.
    - *Tiết Kiệm Nhiên Liệu (`Lv 30`):* `induction_smelter` do người chơi vận hành tiêu hao ít hơn `25%` `soul_cinder_coal` hoặc Mana.
  - **Bậc 2 — Lành Nghề (Lv 31–70):**
    - *Nhát Búa Chuẩn Xác (`Lv 40`):* Mở rộng vùng Xanh (`Perfect Strike`) trên thanh QTE của `magitech_anvil` thêm `+35%`.
    - *Thớ Thép Tinh Khiết (`Lv 55`):* Trang bị tự rèn nhận thêm `+15%` độ bền tối đa.
    - *Tái Chế Hợp Kim (`Lv 70`):* Nung chảy trang bị cũ thu hồi được `75%` nguyên liệu thỏi kim loại gốc.
  - **Bậc 3 — Đại Sư (Lv 71–100):**
    - *Bậc Thầy Phụ Gia (`Lv 80` — `REVISED IMP-017`):* Cho phép mở thêm **`+1 Khe Phụ Gia Enchant`** **CHỈ ÁP DỤNG cho trang bị Tier 2 – Tier 3** (giúp nâng trang bị T2 từ 1 lên 2 khe, và T3 từ 2 lên 3 khe; **tuyệt đối không áp dụng cho trang bị Tier 4–6 và không bao giờ vượt quá trần cứng 3 khe của hệ thống**).
    - *Tuyệt Kỹ Bảo Trì Vĩnh Cửu (`Lv 90`):* Giảm `30%` chi phí nguyên liệu thỏi hợp kim khi sửa chữa các trang bị Tier 5–6 trên `magitech_anvil` (vẫn giữ nguyên trần hiệu ứng `eternal_temper` tối đa `75%` theo `IMP-012`).
    - *Chuyển Hóa Hỗn Mang (`Lv 100`):* Tự tay thực hiện công thức đúc nâng cấp vũ khí/giáp Netherite lên **Tier 6 (`chaos_reaper_greatsword`, `chaos_core_exosuit`)** bằng Khuôn Đúc Cổ mà không cần thuê NPC Đại Sư Ẩn Cư.

---

### 3.2. Nghề 2 — Dược Sĩ & Đan Luyện Sư (`Apothecary & Alchemist`)
- **Nguồn nhận EXP nghề:** Thu hoạch thảo dược/bào tử, vận hành `alchemical_centrifuge`, dập viên nén Mana và luyện Đan Dược Đột Phá.
- **Cây Kỹ Năng 3 Bậc (9 Perks):**
  - **Bậc 1 — Tập Sự (Lv 1–30):**
    - *Hái Dược Tinh Tế (`Lv 10`):* Thu hoạch thảo dược, nấm bào tử và `raw_verdant` có `25%` cơ hội nhận thêm 1 nguyên liệu phụ.
    - *Ly Tâm Cao Tốc (`Lv 20`):* Giảm `25%` thời gian xử lý của `alchemical_centrifuge`.
    - *Bảo Quản Dược Lực (`Lv 30`):* Tăng `+25%` thời lượng hiệu ứng của các loại thuốc kháng môi trường (`volcanic_magma_salve`, `anti_freeze_thaw_brew`, `oxygen_bubble_gum`).
  - **Bậc 2 — Lành Nghề (Lv 31–70):**
    - *Lô Đan Tinh Khiết (`Lv 40`):* Khi luyện Đan Dược Đột Phá Cấp 1–3 (`meridian_opening_pill`, `condensation_seal_pill`, `inscription_rune_pill`), có `25%` cơ hội nhận được **2 viên đan** trong một mẻ luyện.
    - *Bóc Tách Hoàn Hảo (`Lv 55`):* Khi dùng `alchemical_centrifuge` tháo gỡ phụ gia Enchant khỏi vũ khí, giảm `50%` lượng `alchemical_catalyst_solvent` tiêu thụ.
    - *Kháng Độc Phổ Rộng (`Lv 70`):* Mở công thức tự pha chế `anti_venom_broad_spectrum` và `meridian_cleansing_serum`.
  - **Bậc 3 — Đại Sư (Lv 71–100):**
    - *Thần Nông Đan Quyết (`Lv 80`):* Tự tay bào chế **Thiên Biến Niết Bàn Dịch (`metamorphic_evolution_elixir` — Đột phá Cấp 5)** và **Chất Xúc Tác Tiến Hóa Linh Thú (`beast_evolution_catalyst`)**.
    - *Tuần Hoàn Dung Môi Đại Sư (`Lv 90`):* Khi pha chế dược phẩm Bậc 4–5 trên `alchemical_centrifuge`, có `30%` cơ hội không tiêu hao bình dung môi `alchemical_catalyst_solvent`.
    - *Tinh Hoa Dược Lý (`Lv 100` — `REVISED IMP-017` & `A-03`):* Các dược phẩm tiêu hao do chính Đại Sư tự bào chế (`self-crafted consumable potions`: `instant_mana_capsule`, `golden_apple_juice_infusion`) có hiệu lượng hồi phục tăng thêm **`+15%`** (đã giảm từ `+20%`, chỉ áp dụng lên bình thuốc có gắn cờ `crafted_by_master_apothecary`, không tăng hiệu ứng hồi máu từ kỹ năng/trang bị và **bắt buộc tuân thủ quy tắc Bão Hòa Kinh Mạch `30.0s` của `instant_mana_capsule`: Viên 1–2 hồi `100%` [tức `115%` với thuốc Đại Sư], Viên 3–4 hồi `50%`, Viên 5+ hồi `25%`, `CD: 6.0s`** theo `IMP-013`).

---

### 3.3. Nghề 3 — Kỹ Sư Magitech (`Magitech Engineer`)
- **Nguồn nhận EXP nghề:** Chế tạo linh kiện điện tử (`resonance_microchip`, `arcane_conductive_wire`), chế tạo 5 Mô-đun nâng cấp máy, lắp đặt máy móc, vận hành mạng lưới `mana_pylon_node` và chế tạo súng năng lượng.
- **Cây Kỹ Năng 3 Bậc (9 Perks):**
  - **Bậc 1 — Tập Sự (Lv 1–30):**
    - *Truyền Dẫn Mở Rộng (`Lv 10` — `REVISED IMP-014`):* `mana_pylon_node` do Kỹ Sư đặt mở rộng **Bán kính Cấp Điện Máy Móc** từ `24.0 blocks` lên **`30.0 blocks`**, nhưng **giữ nguyên Bán kính Hồi Mana Người Chơi ở mức `16.0 blocks`**.
    - *Tiết Kiệm Linh Kiện (`Lv 20`):* Giảm `25%` chi phí Redstone và Đồng khi chế tạo `arcane_conductive_wire` và `resonance_microchip`.
    - *Tối Ưu Pin Năng Lượng (`Lv 30`):* Giảm `15%` tiêu hao Mana trên mỗi phát bắn của các súng Magitech (`syndicate_experimental_rail_pistol`, `plasma_energy_revolver`, `arcane_rifle`, `arcane_scattergun` — nằm trong trần giảm Mana `40%`).
  - **Bậc 2 — Lành Nghề (Lv 31–70):**
    - *Tuần Hoàn Làm Mát (`Lv 40`):* Máy `induction_smelter` trong căn cứ của Kỹ Sư tăng gấp đôi số chu trình hoạt động của mỗi bình `cryo_coolant_canister` (từ 20 lên 40 chu trình) và mở khóa chế tạo 5 Mô-đun máy móc (`module_speed`, `module_efficiency`, `module_capacity`, `module_cooling`, `module_automation`).
    - *An Ninh Cao Thế (`Lv 55`):* `security_laser_barrier` gây thêm `+30%` sát thương điện lên quái vật xâm nhập.
    - *Chế Tạo Cơ Khí Nặng (`Lv 70`):* Mở khóa tự lắp ráp `exoskeleton_power_rig` và `beast_stasis_pod`.
  - **Bậc 3 — Đại Sư (Lv 71–100):**
    - *Trạm Dẫn Ma Cao Cấp (`Lv 80`):* Tăng bộ đệm năng lượng của `mana_pylon_node` từ `10.000` lên `25.000 Mana`.
    - *Ổn Áp Quá Tải Nhiệt (`Lv 90`):* Giảm `35%` tốc độ tích nhiệt của các máy Magitech do Kỹ Sư đặt khi gắn `module_speed`, ngăn máy rơi sớm vào trạng thái `OVERHEATED`.
    - *Kỹ Nghệ Cộng Hưởng (`Lv 100`):* Cho phép tự chế tạo và lắp đặt **Buồng Tái Cấu Trúc Cộng Hưởng (`resonance_chamber`)** ngay tại căn cứ cá nhân từ Bản vẽ nghiên cứu.

---

### 3.4. Nghề 4 — Thợ Săn Vết Nứt (`Rift Stalker`)
- **Nguồn nhận EXP nghề:** Khám phá quần xã dị biến, đóng Cổng Vết Nứt (Rift T1–T5), hoàn thành hợp đồng săn quái và thuần hóa/chăm sóc **Linh Thú (`Spirit Beast`)**.
- **Cây Kỹ Năng 3 Bậc (9 Perks):**
  - **Bậc 1 — Tập Sự (Lv 1–30):**
    - *Trực Giác Dị Thường (`Lv 10`):* Khi cầm `anomaly_tier_scanner` hoặc `rift_detector`, bán kính phát hiện Cổng Vết Nứt và Mỏ Địa Mạch tăng thêm `+32 blocks`.
    - *Dây Thừng Thuần Thục (`Lv 20`):* Rút ngắn thời gian giữ chuột phải khi bắt Linh Thú bằng `astral_taming_tether` từ `2.5s` xuống `1.5s`.
    - *Thích Nghi Môi Trường (`Lv 30`):* Giảm `20%` sát thương từ các hiểm họa môi trường tự nhiên (nhiệt độ, sương độc đầm lầy, lạnh cóng).
  - **Bậc 2 — Lành Nghề (Lv 31–70):**
    - *Thu Thập Chiến Lợi Phẩm (`Lv 40` — `REVISED IMP-017`):* Tăng **`+15%`** (trần cứng, đã giảm từ `+25%`) cơ hội rơi thêm nguyên liệu thông thường (`raw_ember`, `raw_storm_crystal`, `chaos_fleck_dust`) từ Quái tinh anh. **Loại trừ hoàn toàn các vật phẩm tiến trình độc quyền của Đại Trùm (`law_comprehension_tome`, `synthetic_dragon_leather`, `ancient_mold_*`)**.
    - *Điều Phối & Phục Hồi Linh Thú (`Lv 55` — `REVISED IMP-016` — Thay thế Perk cộng chỉ số cũ):* **Đã bãi bỏ hoàn toàn việc cộng `+20% Spirit Beast HP / +15% Spirit Beast Dmg`**. Thay bằng: Giảm **`-30%` thời gian hồi sinh Linh Thú** trong `beast_stasis_pod` (từ `120s` xuống `84s`), tăng **`+50%` tầm phản hồi mệnh lệnh** của `beast_whistle_caller` (từ `24m` lên `36m`) và giảm `25%` tiêu hao thức ăn chăm sóc Linh Thú.
    - *Lưới Điện Kiên Cố (`Lv 70`):* Tăng thời gian giữ chân của `hunter_restraint_net_launcher` và `beast_restraint_tool` thêm `+1.5s` trên quái thú thường.
  - **Bậc 3 — Đại Sư (Lv 71–100):**
    - *Thợ Săn Hạng S (`Lv 80`):* Nhận thêm `+25%` tiền thưởng **Arcana Credit (₳)** khi nộp `bounty_contract_seal` tại ATM.
    - *Neo Định Vị Vết Nứt (`Lv 90`):* Cho phép đọc trước thuộc tính nguyên tố của Boss bên trong Cổng Vết Nứt T3–T5 và giảm `50%` thời gian kích hoạt `hunter_emergency_beacon` ngoài thực địa.
    - *Song Thú Đồng Hành (`Lv 100` — `REVISED IMP-016`):* Cho phép triệu hồi đồng thời **2 Linh Thú (`Spirit Beasts`) thuộc 2 vai trò khác nhau** từ `beast_capsule_storage`, vận hành theo **Ngân Sách Sức Mạnh Chung `1.35x` (mỗi Linh Thú ở mức `67.5%` HP và `67.5%` Damage)** đã quy định tại [08_ENTITIES_MOBS_AND_BEAST_TAMING.md](./08_ENTITIES_MOBS_AND_BEAST_TAMING.md).

---

### 3.5. Bảng Schema Kỹ Thuật Đầy Đủ Cho Toàn Bộ 36 Perks (`36-Perk Technical Schema Table` — `FINAL`)

| STT | `perk_id` (`arcanaworld:`) | Nghề & Cấp Mở Khóa | Hiệu Ứng Định Lượng (`Quantitative Effect`) | Trần Giới Hạn (`Hard Cap`) | Điều Kiện Kích Hoạt & Quy Tắc Cộng Dồn (`Stacking & Trigger Rule`) | Mã Kiểm Thử Liên Quan |
| :---: | :--- | :---: | :--- | :---: | :--- | :---: |
| 01 | `blacksmith_t1_thermal_retention` | Blacksmith · `Lv 10` | `+5.0s` duy trì nhiệt độ Đỏ Rực (`1200–1500°C`) | Tối đa `15.0s` tổng cửa sổ rèn | Khi lấy phôi nóng khỏi `induction_smelter`; không cộng dồn nhiều người. | `PROF-TEST-01` |
| 02 | `blacksmith_t1_durable_hammer` | Blacksmith · `Lv 20` | `-50%` hao mòn độ bền búa rèn | Tối thiểu tiêu hao `1 Durability / mẻ` | Khi đập QTE trên `magitech_anvil`. | `PROF-TEST-01` |
| 03 | `blacksmith_t1_fuel_economy` | Blacksmith · `Lv 30` | `-25%` tiêu hao `soul_cinder_coal` / Mana lò nung | Trần tiết kiệm năng lượng máy `50%` | Khi người chơi trực tiếp khởi động mẻ nung trong `induction_smelter`. | `PROF-TEST-01` |
| 04 | `blacksmith_t2_precision_strike` | Blacksmith · `Lv 40` | `+35%` độ rộng vùng Xanh (`Perfect Strike`) QTE | Tối đa `45%` chiều dài thanh QTE | Áp dụng cho giao diện `magitech_anvil` của người chơi đó. | `PROF-TEST-02` |
| 05 | `blacksmith_t2_pure_grain_steel` | Blacksmith · `Lv 55` | `+15%` `Max Durability` cho trang bị tự rèn | Không tăng sát thương/giáp | Gắn NBT `forged_bonus_durability = 0.15f` một lần duy nhất lúc xuất xưởng. | `PROF-TEST-02` |
| 06 | `blacksmith_t2_alloy_recycling` | Blacksmith · `Lv 70` | Thu hồi `75%` phôi kim loại gốc khi nấu lại | Không hoàn trả phụ gia Enchant đã khảm | Chỉ áp dụng cho trang bị còn `>= 25%` độ bền. | `PROF-TEST-02` |
| 07 | `blacksmith_t3_infusion_master` | Blacksmith · `Lv 80` | `+1 Khe Phụ Gia Enchant` cho trang bị **Tier 2–3** | **Trần tuyệt đối: `<= 3 Khe` (`IMP-017`)** | **Cấm áp dụng cho trang bị Tier 4–6**; không cộng dồn quá 1 lần trên mỗi món đồ. | `PROF-TEST-03` |
| 08 | `blacksmith_t3_eternal_maintenance` | Blacksmith · `Lv 90` | `-30%` chi phí phôi khi sửa đồ Tier 5–6 | Trần `eternal_temper` giữ nguyên `75%` | Khi sửa vũ khí/giáp T5–T6 trên `magitech_anvil`. | `PROF-TEST-03` |
| 09 | `blacksmith_t3_chaos_forging` | Blacksmith · `Lv 100` | Mở khóa tự đúc trang bị **Tier 6** tại `magitech_anvil` | Vẫn yêu cầu đủ `ancient_mold_*` + `primal_chaos_ingot` | Thay thế việc phải thuê NPC Nghệ Nhân Hắc Thị. | `PROF-TEST-03` |
| 10 | `apothecary_t1_delicate_harvest` | Apothecary · `Lv 10` | `25%` cơ hội rơi thêm `+1` thảo dược/quặng Mộc | Chỉ áp dụng cho khối sinh tự nhiên | Không kích hoạt trên khối do chính người chơi đặt lại (`Placed Block Flag`). | `PROF-TEST-04` |
| 11 | `apothecary_t1_highspeed_centrifuge`| Apothecary · `Lv 20` | `-25%` thời gian ly tâm `alchemical_centrifuge` | Tối thiểu `60 ticks` (`3.0s`) / mẻ | Cộng dồn theo cấp số nhân với `module_speed` nhưng không vượt trần tốc độ máy. | `PROF-TEST-04` |
| 12 | `apothecary_t1_preserved_potency` | Apothecary · `Lv 30` | `+25%` thời lượng thuốc kháng môi trường | Chỉ áp dụng cho thuốc kháng nhiệt/lạnh/oxy | Không kéo dài thời lượng kỹ năng chiến đấu hay thuốc tăng sát thương. | `PROF-TEST-04` |
| 13 | `apothecary_t2_pure_pill_batch` | Apothecary · `Lv 40` | `25%` cơ hội nhận `2 viên` Đan Đột Phá C1–C3 | Không áp dụng cho dược phẩm C4–C5 | Kiểm tra xác suất phía Server khi hoàn tất mẻ luyện. | `PROF-TEST-05` |
| 14 | `apothecary_t2_clean_extraction` | Apothecary · `Lv 55` | `-50%` tiêu hao `alchemical_catalyst_solvent` | Tối thiểu `1 bình` dung môi mỗi lần tách | Khi tháo phụ gia Enchant trên `alchemical_centrifuge`. | `PROF-TEST-05` |
| 15 | `apothecary_t2_broad_antivenom` | Apothecary · `Lv 70` | Mở khóa công thức `anti_venom_broad_spectrum` | — | Người không học nghề vẫn mua được thuốc này tại NPC Y Sĩ. | `PROF-TEST-05` |
| 16 | `apothecary_t3_divine_elixir_craft` | Apothecary · `Lv 80` | Mở khóa tự chế `metamorphic_evolution_elixir` & `beast_evolution_catalyst` | Vẫn cần đủ nguyên liệu Boss/Tinh anh | Tiết kiệm phí dịch vụ NPC `5.000 ₳`. | `PROF-TEST-06` |
| 17 | `apothecary_t3_solvent_reclamation` | Apothecary · `Lv 90` | `30%` cơ hội bảo toàn `alchemical_catalyst_solvent` ở mẻ Bậc 4–5 | Không tự sinh thêm dung môi | Áp dụng khi luyện đan dược cấp cao. | `PROF-TEST-06` |
| 18 | `apothecary_t3_pharmacopoeia_essence`| Apothecary · `Lv 100` | **`+15%` hiệu lượng hồi** trên dược phẩm tự chế (`IMP-017`) | **Chịu Bão Hòa `30.0s` (`100%/50%/25%`, `CD: 6.0s`)** | Chỉ áp dụng cho thuốc có cờ `crafted_by_master_apothecary`; không cộng dồn với nguồn tăng hồi máu khác. | `PROF-TEST-06` |
| 19 | `engineer_t1_extended_conduction` | Engineer · `Lv 10` | Bán kính cấp điện máy của `mana_pylon_node` tăng từ `24m -> 30m` | **Bán kính hồi Mana người chơi khóa ở `16.0m` (`IMP-014`)** | Lưu vào BlockEntity của Pylon khi Kỹ Sư đặt khối. | `PROF-TEST-07` |
| 20 | `engineer_t1_component_saver` | Engineer · `Lv 20` | `-25%` chi phí Đồng & Redstone khi chế linh kiện | Không giảm nguyên liệu hiếm (`spatial_crystal_shard`) | Áp dụng khi chế `arcane_conductive_wire` & `resonance_microchip`. | `PROF-TEST-07` |
| 21 | `engineer_t1_battery_optimization` | Engineer · `Lv 30` | `-15%` tiêu hao Mana khi bắn súng Magitech | **Nằm trong trần `Mana Cost Reduction <= 40%`** | Tính chung vào công thức giảm tiêu hao Mana toàn cục (File `02`). | `PROF-TEST-07` |
| 22 | `engineer_t2_coolant_circulation` | Engineer · `Lv 40` | Nhân đôi chu trình `cryo_coolant_canister` (`20 -> 40`) & mở chế tạo 5 Mô-đun | Tối đa `40 chu trình / bình` | Áp dụng cho máy trong căn cứ do Kỹ Sư bảo trì. | `PROF-TEST-08` |
| 23 | `engineer_t2_high_voltage_security`| Engineer · `Lv 55` | `+30%` sát thương điện của `security_laser_barrier` lên quái | Không tăng sát thương PvP | Chỉ tác dụng lên thực thể `Monster` xâm nhập căn cứ. | `PROF-TEST-08` |
| 24 | `engineer_t2_heavy_robotics` | Engineer · `Lv 70` | Mở khóa chế tạo `exoskeleton_power_rig` & `beast_stasis_pod` | — | Người không học nghề có thể mua/thuê lắp tại NPC Kỹ Sư Jax. | `PROF-TEST-08` |
| 25 | `engineer_t3_high_capacity_pylon` | Engineer · `Lv 80` | Tăng bộ đệm `mana_pylon_node` từ `10.000 -> 25.000 Mana` | Tốc độ phát OOC Regen giữ nguyên trần `+150%` | Giúp máy móc chạy lâu hơn khi mất nguồn nạp. | `PROF-TEST-09` |
| 26 | `engineer_t3_overclock_safeguard` | Engineer · `Lv 90` | `-35%` tốc độ tăng nhiệt khi máy gắn `module_speed` | Máy vẫn dừng nếu hết sạch chất làm mát | Kéo dài thời gian vận hành liên tục của dây chuyền Magitech. | `PROF-TEST-09` |
| 27 | `engineer_t3_resonance_architecture`| Engineer · `Lv 100` | Mở khóa tự chế & đặt `resonance_chamber` tại căn cứ | Cùng quy tắc chi phí Thức tỉnh như máy ở Viện | Tiện ích đặt trạm Thức tỉnh tại nhà. | `PROF-TEST-09` |
| 28 | `stalker_t1_anomaly_intuition` | Rift Stalker · `Lv 10` | `+32 blocks` bán kính quét của `anomaly_tier_scanner` | Tối đa `96 blocks` bán kính quét | Chỉ tăng tầm phát hiện địa điểm. | `PROF-TEST-10` |
| 29 | `stalker_t1_adept_tether` | Rift Stalker · `Lv 20` | Giảm thời gian kênh `astral_taming_tether` từ `2.5s -> 1.5s` | Vẫn yêu cầu Linh Thú `< 25% HP` | Áp dụng khi thuần hóa 3 chủng loại Linh Thú hoang dã. | `PROF-TEST-10` |
| 30 | `stalker_t1_hazard_adaptation` | Rift Stalker · `Lv 30` | `-20%` sát thương hiểm họa môi trường tự nhiên | Không giảm sát thương đòn đánh của Quái/Boss | Chỉ áp dụng cho sương độc, sàn nhiệt và lạnh cóng môi trường. | `PROF-TEST-10` |
| 31 | `stalker_t2_trophy_harvester` | Rift Stalker · `Lv 40` | **`+15%` cơ hội** rơi thêm nguyên liệu thường từ Quái tinh anh (`IMP-017`) | **Cấm áp dụng cho Boss-exclusive drops** | Không cộng dồn nếu nhiều `Rift Stalker` cùng đánh 1 quái (chỉ lấy mức `+15%` một lần). | `PROF-TEST-11` |
| 32 | `stalker_t2_spirit_beast_care` | Rift Stalker · `Lv 55` | **`-30%` thời gian hồi sinh Linh Thú (`120s -> 84s`)**, `+50%` tầm còi (`24m -> 36m`), `-25%` thức ăn | **Cấm cộng `% HP / % Dmg` cho Linh Thú (`IMP-016`)** | Áp dụng cho `beast_stasis_pod` và `beast_whistle_caller`. | `PET-TEST-01` |
| 33 | `stalker_t2_reinforced_net` | Rift Stalker · `Lv 70` | `+1.5s` thời lượng giữ chân của lưới bắt thú trên quái thường | Boss vẫn chịu quy tắc Diminishing CC | Hỗ trợ giữ chân Linh Thú hoang dã để thuần hóa. | `PROF-TEST-11` |
| 34 | `stalker_t3_s_rank_bounty` | Rift Stalker · `Lv 80` | `+25%` tiền thưởng `Arcana Credit (₳)` khi nộp `bounty_contract_seal` | Tối đa `10 hợp đồng / ngày in-game` mỗi người | Chống lạm phát tiền tệ vô hạn. | `PROF-TEST-12` |
| 35 | `stalker_t3_rift_anchor_stabilizer`| Rift Stalker · `Lv 90` | Hiển thị trước nguyên tố Boss tại cổng Rift & `-50%` thời gian gọi `hunter_emergency_beacon` | Không sử dụng được bên trong Boss Arena đang khóa | Giúp chuẩn bị đúng nguyên tố khắc chế trước khi vào Rift. | `PROF-TEST-12` |
| 36 | `stalker_t3_dual_spirit_beast` | Rift Stalker · `Lv 100` | Mở khóa **`Chế Độ Song Thú` (`Dual Spirit Beast Mode`)** gọi 2 Linh Thú khác vai trò | **Ngân sách chung `1.35x` (`67.5%` HP & Dmg mỗi thú — `IMP-016`)** | Khi 1 con gục/thu hồi, con còn lại về `100%` chỉ số (xem File `08`). | `PET-TEST-02` |

---

## 4. BẢNG KIỂM TOÁN CÂN BẰNG PERK NGHỀ NGHIỆP (PROFESSION PERK BALANCE AUDIT — MỤC 8.4 FILE `11`)

| Nghề Nghiệp | Perk Cũ Có Rủi Ro Lạm Phát (v2.0.0) | Quy Tắc Khóa Cân Bằng Chính Thức (v2.1.0 / v2.2.0 — `IMP-016`, `IMP-017`) |
| :--- | :--- | :--- |
| **`Arcane Blacksmith`** | `+1 Khe Phụ Gia Enchant` cho trang bị Tier 3–4. | Chỉ áp dụng cho **Tier 2 – Tier 3**, **tuyệt đối không vượt quá trần cứng 3 khe** của hệ thống. |
| **`Apothecary`** | `+20%` hiệu lượng hồi phục trên vật phẩm pha chế. | Giảm xuống **`+15%`**, chỉ áp dụng cho **dược phẩm tiêu hao tự bào chế (`self-crafted potions`)**, tuân thủ quy tắc Bão Hòa Kinh Mạch `30.0s` (`100% / 50% / 25%`, `CD: 6.0s`). |
| **`Rift Stalker` (Linh Thú)** | Cộng thẳng `+20% Max HP` và `+15% Damage` cho Linh Thú; gọi 2 Linh Thú `100%` chỉ số. | **Xóa bỏ hoàn toàn cộng `% HP / % Dmg` từ nghề**; thay bằng `-30%` thời gian hồi sinh Linh Thú và `+50%` tầm còi gọi. `Chế Độ Song Thú` khóa ở **Ngân sách chung `1.35x` (`67.5%` mỗi Linh Thú)**. |
| **`Rift Stalker` (Loot)** | `+25%` cơ hội rơi nguyên liệu từ Quái & Mini-Boss. | Trần tối đa **`+15%`**, **loại trừ hoàn toàn vật phẩm rơi độc quyền của Boss (`Boss-exclusive drops`)**. |

---

## 5. KIẾN TRÚC GIAO DIỆN NPC 3-TAB, PHÂN TẦNG THỢ RÈN & KINH TẾ NGƯỜI CHƠI

### 5.1. Giao Diện Tương Tác NPC 3-Tab Chuẩn Mực — `PRESERVED`

Toàn bộ NPC chuyên môn của Arcana World sử dụng **Giao Diện Tương Tác 3-Tab Chuẩn Mực**:

```
┌─────────────────────────────────────────────────────────────────────────┐
│  [ NPC: MASTER KORIN ] — Kỹ Sư Luyện Kim Đô Thị (Trụ Sở Hội Thợ Săn)    │
├───────────────────────┬───────────────────────┬─────────────────────────┤
│   [ 1. GIAO DỊCH ]    │    [ 2. NHIỆM VỤ ]    │   [ 3. RÈN & DỊCH VỤ ]  │
├───────────────────────┴───────────────────────┴─────────────────────────┤
│ • TAB 1 (TRADE): Mua bán phôi cơ bản, dung môi, đồ tiếp tế bằng tiền ₳. │
│ • TAB 2 (QUEST): Nhận ủy thác thu thập quặng, tiêu diệt ổ quái ngầm.    │
│ • TAB 3 (FORGE / SERVICE): Thuê NPC rèn trang bị, khảm phụ gia hoặc     │
│   bào chế đan dược theo đúng Cấp Bậc Năng Lực (Forge Cap) của NPC đó.   │
└─────────────────────────────────────────────────────────────────────────┘
```

### 5.2. Bảng Phân Cấp 3 Bậc NPC Chuyên Gia Theo Vùng Khám Phá — `PRESERVED`

| Cấp Bậc NPC | Vị Trí Xuất Hiện (Structure) | Giới Hạn Dịch Vụ (`Service / Forge Cap`) | Nhiệm Vụ Giao (Tab 2) & Phần Thưởng |
| :--- | :--- | :--- | :--- |
| **1. Thợ Rèn / Dược Sĩ Thôn Quê**<br>*(Village Apprentice)* | Các ngôi làng Vanilla thông thường | • Chỉ rèn/sửa được trang bị **Tier 1 – Tier 2** (`ember_pickaxe`, `terran_shovel`, `gale_boots`, `botanical_harvester`).<br>• Pha chế thuốc hồi phục T1–T2.<br>• Phí dịch vụ: `100 – 250 ₳`. | Thu mua Than đá, Sắt, Lúa mì và 2 `raw_ember` $\rightarrow$ Thưởng `150 ₳` và thực phẩm. |
| **2. Kỹ Sư Luyện Kim / Y Sĩ Đô Thị**<br>*(City Magitech Specialist — Korin, Elena, Jax)* | `Hunter Association HQ` & `Elemental Awakening Institute` | • Rèn/khảm phụ gia cho trang bị **Tier 2 – Tier 4** (`flamebound` phôi, Súng Ray, Giáp bảo hộ).<br>• Luyện Đan Dược Đột Phá Cấp 1–4.<br>• Phí dịch vụ: `500 – 2.000 ₳` (Giảm `10%` khi có `hunter_badge_rank_b`). | Dọn dẹp `Miasma Mineshaft`, thu hồi `research_black_box` tại Trạm Nghiên Cứu $\rightarrow$ Thưởng `800 – 1.500 ₳` + Bản vẽ máy móc. |
| **3. Đại Sư Ẩn Cư / Nghệ Nhân Hắc Thị**<br>*(Hermit Grandmaster & Veil Broker)* | Ẩn sâu trong `Black Market Hideout` (`Sealed Metro`) hoặc Phế tích cổ gần Rift T4–T5 | • Đúc chuyển hóa vũ khí & giáp **Tier 5 – Tier 6 (`chaos_reaper_greatsword`, `chaos_core_exosuit`)**.<br>• Bào chế `metamorphic_evolution_elixir` (Cấp 5).<br>• Phí dịch vụ: `5.000 – 15.000 ₳` + Yêu cầu Uy tín hoặc `black_market_credit_voucher`. | Săn Đại Trùm Vết Nứt thu hồi Lõi Boss, đánh cắp `live_pathogen_vial` $\rightarrow$ Thưởng hàng nghìn ₳ và Khuôn đúc/Cổ vật cấm. |

---

### 5.3. Kinh Tế Người Chơi, Bảng Giá NPC, Cơ Chế Thu Hồi Tiền (`Credit Sink`) & Giao Dịch Nguyên Tử (`Atomic NPC Trade` — `FINAL`)

1. **Quy Tắc Định Giá Mua – Bán Cố Định & Chống Exploit Mua Rẻ Bán Đắt (`Anti-Arbitrage Pricing Rule` — `FINAL`):**
   - Giá thu mua lại vật phẩm của mọi NPC (`NPC Buyback Price`) luôn bị khóa cứng ở mức **`35% – 50%` Giá Bán Ra (`NPC Sell Price`)** và luôn thấp hơn tổng giá trị nguyên liệu đầu vào của bất kỳ công thức chế tạo nào.
   - Dù người chơi có áp dụng giảm giá `10%` từ `hunter_badge_rank_b` hay nhận thêm sản phẩm phụ từ Perk nghề (`25%` nhân đôi đan dược, `-25%` tiết kiệm linh kiện), tổng tiền bán thành phẩm ngược lại cho NPC vẫn luôn $\le 70\%$ chi phí mua nguyên liệu từ NPC, **triệt tiêu 100% lỗ hổng mua nguyên liệu từ NPC rồi chế tạo bán lại lấy lời vô hạn**.
   - **Giới hạn tồn kho mỗi ngày (`Daily Per-Player Restock Limit`):** Các vật phẩm chiến lược tại Tab 1 của NPC (`instant_mana_capsule`, `alchemical_catalyst_solvent`, `cryo_coolant_canister`, quặng thô) có hạn mức mua riêng cho từng UUID người chơi (ví dụ: `16 viên instant_mana_capsule / ngày`), tự động làm mới mỗi **`24.000 ticks` (`20 phút` thực tế / 1 ngày Minecraft)**.

| Nhóm Vật Phẩm / Dịch Vụ Mẫu | Giá NPC Bán Ra (`Buy from NPC`) | Giá NPC Thu Mua (`Sell to NPC`) | Hạn Mức Mỗi Ngày (`Per-Player Cap / 24.000 ticks`) |
| :--- | :---: | :---: | :---: |
| Quặng nguyên tố thô T1–T2 (`raw_ember`, `raw_verdant`, `raw_aquamarine`) | `60 ₳ / viên` | `20 ₳ / viên` (`33%`) | Tối đa mua `32 viên / ngày` |
| Bình dung môi & Làm mát (`alchemical_catalyst_solvent`, `cryo_coolant_canister`) | `120 ₳ / bình` | `45 ₳ / bình` (`37.5%`) | Tối đa mua `16 bình / ngày` |
| Viên nén Mana (`instant_mana_capsule`) & Thuốc kháng môi trường | `90 ₳ / viên` | `30 ₳ / viên` (`33%`) | Tối đa mua `16 viên / ngày` |
| Phí thuê NPC rèn/khảm trang bị Tier 1–2 / Tier 3–4 / Tier 5–6 | `150 ₳` / `1.200 ₳` / `8.000 ₳` | *(Dịch vụ tiêu hao ₳)* | Không giới hạn (cần mang đủ nguyên liệu gốc) |
| Phí thuê NPC Thức tỉnh hệ phụ 2–5 / Tẩy tủy hệ phụ tại `resonance_chamber` | `1.500 ₳ -> 12.000 ₳` | *(Dịch vụ tiêu hao ₳)* | Sink tiền tệ lớn ở Mid–Endgame |

2. **Các Nguồn Thu Hồi Tiền Tệ Ở Cuối Game (`Endgame Arcana Credit ₳ Sinks`):**
   - Để ngăn lạm phát tiền `Arcana Credit (₳)` trên máy chủ lâu năm, hệ thống duy trì 4 kênh thu hồi tiền liên tục: (a) Phí thuê NPC Đại Sư đúc/bảo trì trang bị Tier 5–6 (`5.000 – 15.000 ₳`), (b) Chi phí Thức tỉnh hệ ма pháp thứ 2 đến thứ 5 và tẩy nhánh Mastery tại `awakening_institute`, (c) Mua dung môi `alchemical_catalyst_solvent` và bình làm mát `cryo_coolant_canister` vận hành dây chuyền máy móc, và (d) Phí mở định vị Cổng Vết Nứt cấp cao / Đấu giá Chợ Đen (`Black Market Hideout`).
3. **Giao Dịch Nguyên Tử & Bảo Vệ NPC Trong Multiplayer (`Atomic NPC Transaction & Safety Contract` — `FINAL`):**
   - **Nhiều người chơi cùng mở 1 NPC:** Giao diện 3-Tab của NPC tạo phiên `MerchantScreenHandler` độc lập cho từng `ServerPlayerEntity`. Việc Người chơi A đang mở GUI không khóa Người chơi B giao dịch với cùng NPC đó.
   - **Giao dịch nguyên tử (`Server-Side Atomic Commit`):** Khi người chơi bấm nút Mua / Bán / Thuê Rèn ở Tab 1 hoặc Tab 3, Server kiểm tra đồng thời trong **1 tick duy nhất**: `(1) NPC còn tồn tại và khoảng cách <= 8.0m`, `(2) Đủ số dư Arcana Credit ₳ trong ví/túi`, `(3) Đủ nguyên liệu đầu vào trong Inventory`, và `(4) Còn ô trống nhận vật phẩm`. Chỉ khi cả 4 điều kiện thỏa mãn, Server mới trừ tiền/nguyên liệu và trao vật phẩm cùng lúc.
   - **Chống Nhân Đôi Vật Phẩm Khi Chunk Unload / Ngắt Kết Nối:** Các ô đặt nguyên liệu tạm trên Tab 3 (`Forge / Service`) chỉ là các khe tham chiếu ảo (`Virtual Slot Reference`) trỏ thẳng vào túi đồ của người chơi — nếu NPC bị đẩy đi, chunk bị unload hoặc người chơi rút dây mạng giữa chừng, không bao giờ xảy ra lỗi kẹt mất đồ hay nhân đôi vật phẩm. Các NPC cốt truyện tại `hunter_hq`, `awakening_institute` và `sealed_metro_station` đều mang cờ `Invulnerable = true` để không bị quái hoặc người chơi phá hoại.

---

## 6. BỐN HƯỚNG XÂY DỰNG NGHỀ NGHIỆP MẪU (`ARCHETYPAL PROFESSION BUILDS`)

Bảng dưới đây minh họa 4 lối chơi nghề nghiệp điển hình, chứng minh không có bất kỳ nghề đơn lẻ nào là bắt buộc hay bá đạo tuyệt đối:

| Mẫu Build Nghề Nghiệp | Phân Bổ Cấp Nghề Khuyến Nghị | Lợi Thế Cốt Lõi Trong Gameplay | Cách Bù Đắp Nhược Điểm (Qua NPC / Co-op) |
| :--- | :--- | :--- | :--- |
| **1. Người Chơi Solo Toàn Diện**<br>*(Balanced Solo Explorer)* | • `Blacksmith Lv 40`<br>• `Apothecary Lv 40`<br>• `Engineer Lv 40`<br>• `Rift Stalker Lv 55` | Tự mở rộng thanh QTE rèn (`+35%`), tự nhân đôi đan dược C1–C3 (`25%`), tự chế 5 Mô-đun máy móc và hồi sinh Linh Thú nhanh (`84s`) mà không tốn công cày Lv 100. | Khi lên Endgame cần đúc vũ khí Tier 6 hoặc luyện đan Cấp 5, dùng tiền `Arcana Credit (₳)` tích lũy từ săn Rift thuê NPC Đại Sư thực hiện tại Tab 3. |
| **2. Chuyên Gia Luyện Kim & Vũ Khí**<br>*(Master Artisan Crafter)* | • **`Arcane Blacksmith Lv 100`**<br>• `Magitech Engineer Lv 70` | Mở `+1 Khe Phụ Gia Enchant` cho đồ T2–T3 (tối đa 3 khe), tăng `+15%` độ bền mọi vũ khí xuất xưởng, giảm `30%` phí sửa đồ T5–T6 và tự tay đúc đại kiếm Hỗn Mang Tier 6 cho cả đội. | Mua thuốc kháng môi trường và `instant_mana_capsule` từ NPC Y Sĩ Elena hoặc đổi trang bị đã rèn lấy đan dược từ đồng đội `Apothecary`. |
| **3. Nhà Giả Kim & Công Nghiệp Magitech**<br>*(Alchemical Technocrat)* | • **`Apothecary Lv 100`**<br>• **`Magitech Engineer Lv 100`** | Tự chủ dây chuyền máy móc Pylon bán kính `30m` (`25.000 Mana`), tự lắp `resonance_chamber` tại căn cứ và cung cấp bình thuốc tự chế `+15%` hiệu lực cùng `metamorphic_evolution_elixir`. | Thuê NPC Kỹ Sư Korin rèn vũ khí hoặc nhận nguyên liệu thô do đồng đội `Rift Stalker` mang về từ hầm ngục. |
| **4. Đại Sư Linh Thú & Thợ Săn Vết Nứt**<br>*(Apex Rift & Spirit Beast Master)*| • **`Rift Stalker Lv 100`**<br>• `Apothecary Lv 30` | Triệu hồi đồng thời **2 Linh Thú khác vai trò (`Chế Độ Song Thú 1.35x`: 1 `thunder_wolf` Tank + 1 `frost_hawk` Support)**, bắt thú trong `1.5s`, nhận `+15%` nguyên liệu quái tinh anh và `+25%` tiền thưởng hợp đồng săn bắt. | Dùng nguồn tiền `Arcana Credit (₳)` dồi dào từ hợp đồng hạng S để thuê NPC rèn/sửa vũ khí và mua đan dược cao cấp. |

---

## 7. LIÊN KẾT PHỤ THUỘC CHÉO (CROSS-DOCUMENT DEPENDENCIES)

- **Bối cảnh 4 Thế lực & Xung đột Nhiệm vụ:** Tham chiếu [01_GAME_LORE_AND_WORLD_SETTING.md](./01_GAME_LORE_AND_WORLD_SETTING.md).
- **Hệ thống Tiền tệ Arcana Credit (₳), Trần Mana `40%`, Quy tắc Bão hòa `30.0s` & Tiến trình Đột phá:** Tham chiếu [02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md).
- **Quy trình Rèn Nhiệt Độ, QTE Anvil & Trần 3 Khe Phụ Gia:** Tham chiếu [04_WEAPONS_TOOLS_FORGING_ENCHANTING.md](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md).
- **Danh mục 216 Vật phẩm, Mô-đun máy móc & Huy hiệu Rank D–S:** Tham chiếu [05_MATERIALS_AND_ITEM_CATALOG.md](./05_MATERIALS_AND_ITEM_CATALOG.md).
- **Thông số vận hành Máy móc Magitech & Bán kính Pylon:** Tham chiếu [06_BLOCKS_AND_MAGITECH_MACHINES.md](./06_BLOCKS_AND_MAGITECH_MACHINES.md).
- **Hệ thống Linh Thú (`Spirit Beast`) & Ngân sách sức mạnh chung `1.35x`:** Tham chiếu [08_ENTITIES_MOBS_AND_BEAST_TAMING.md](./08_ENTITIES_MOBS_AND_BEAST_TAMING.md).

---

## 8. NHẬT KÝ THAY ĐỔI (CHANGE LOG)
- **v2.0.0:** Khôi phục đầy đủ kiến trúc Giao diện NPC 3-Tab (`Trade / Quest / Forge`) và bảng phân cấp 3 bậc NPC Chuyên gia theo vùng khám phá từ tài liệu Rework cũ; rà soát toàn bộ 4 cây kỹ năng nghề.
- **v2.1.0 (`IMP-014`, `IMP-016`, `IMP-017`):**
  - Giới hạn Perk `+1 Khe Phụ Gia Enchant` của `Arcane Blacksmith` chỉ áp dụng cho trang bị Tier 2–3, không bao giờ vượt quá trần cứng 3 khe.
  - Điều chỉnh Perk `Tinh Hoa Dược Lý` của `Apothecary` xuống `+15%` và chỉ áp dụng cho dược phẩm tiêu hao tự bào chế.
  - Thay thế hoàn toàn Perk cộng thẳng `+20% Spirit Beast HP / +15% Spirit Beast Dmg` của `Rift Stalker` bằng tiện ích giảm `-30%` thời gian hồi sinh Linh Thú và tăng `+50%` tầm còi gọi; khóa Chế Độ Song Thú ở Ngân sách chung `1.35x`.
  - Giới hạn tỷ lệ rơi nguyên liệu phụ ở mức `+15%` và loại trừ hoàn toàn vật phẩm độc quyền của Boss.
- **v2.2.0 (`IMPLEMENTATION READY BASELINE` — Review P0–P2 Synchronized):**
  - Chuẩn hóa toàn bộ thuật ngữ `Pet` sang **`Linh Thú` (`Spirit Beast`)** và **`Chế Độ Song Thú` (`Dual Spirit Beast Mode`)** (`A-05`); đồng bộ quy tắc bão hòa `instant_mana_capsule` cửa sổ `30.0s` (`A-03`).
  - Bổ sung **Vòng đời Nghề nghiệp, Công thức EXP Lv 1–100 & Quy tắc chống AFK Crafting**, cùng **Bảng Cam kết Không khóa Nội dung Cốt lõi (`Non-Mandatory Profession Guarantee`)**.
  - Bổ sung **Bảng Schema Kỹ thuật Đầy đủ cho toàn bộ 36 Perks (4 Nghề × 9 Perks)**, **Kinh tế Người chơi & Giao dịch NPC Nguyên tử (`Atomic NPC Trade`, `Buyback 35%–50%`, `Daily Cap 24.000 ticks`)** và **4 Hướng Xây dựng Nghề nghiệp Mẫu**.

