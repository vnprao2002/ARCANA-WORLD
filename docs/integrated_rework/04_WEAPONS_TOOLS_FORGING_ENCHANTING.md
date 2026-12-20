# ARCANA WORLD — HỆ THỐNG 28 VŨ KHÍ (10 ARCHETYPES), 17 CÔNG CỤ, 10 BỘ GIÁP & HỆ THỐNG ENCHANT HYBRID (04_WEAPONS_TOOLS_FORGING_ENCHANTING)

> **OAD-R2-02 / Remake precedence — 2026-12-15:** Last Stand chỉ là shield sau nonfatal threshold crossing. Fatal chain: **Light → Phoenix → Vanilla Totem → Death**. Mô tả cũ có Last Stand trong chuỗi chí tử đã bị thay thế. Với remake, dùng TC-05 schema221/world mới và TC-04 protocol1; schema220/alias migration cũ chỉ là reference. Authority hiện hành: `docs/DEVELOPMENT_ROADMAP.md` và SSOT chuyên ngành; không khôi phục hợp đồng Remake đã xóa. Không coi báo cáo DOC/STATIC lịch sử là runtime acceptance.

## R1A — Owner Approved, 2026-12-15

Owner đã duyệt `OAD-R1A-01`..`08` trong `DESIGN_DECISION_LOG.md`; các quyết định này supersede những đoạn cũ trái nội dung tương ứng, kể cả đoạn đang mang nhãn LOCKED. Tham chiếu catalog bằng registry ID; số thứ tự chỉ phục vụ tra cứu. Đây là phê duyệt thiết kế/phạm vi, chưa phải runtime validation.

Phoenix30%/1bùa/ICDriêng900s; collar5blocks/15HPphút/nonstack; insurance500₳ (STARTING_VALUE), atomic once; dual-beastLv100/khác vai trò/1.35x; arenaALIVE/DOWNED/DEAD/OBSERVER với1revive3.5s/35%mana/40%HP; lifesaving3nguồn/200ticks grace/ICDriêng; LastStand shield riêng theo OAD-R2-02; taming2.5s/1.5s; phát triển world mới, giữ saves/aliases. Các policy phụ chưa duyệt vẫn TBD và không được mã hóa thành mặc định ẩn. Chi tiết và phạm vi chặn xem `docs/remake/TECHNICAL_CONTRACT.md` từ repository root.
**Phiên bản tài liệu:** 2.2.0 (`IMPLEMENTATION READY BASELINE`) — Synchronized with `./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Trạng thái Thiết kế (Design Status):** `LOCKED` (`IMP-007` đến `IMP-012`)  
**Trạng thái Thông số (Parameter Status):** `FINAL` (cho các trần cứng Global Caps, tổng số 28 Vũ khí / 17 Công cụ / 10 Bộ giáp / 38 Enchant & IDs) · `STARTING_VALUE` (cho chỉ số cân bằng sát thương, tốc độ đánh, DPS mục tiêu & thời gian hồi chiêu khởi điểm)
**Trạng thái Triển khai (Implementation Status):** `SPEC_READY (DOC_VALIDATED / STATIC_VALIDATED — PENDING RUNTIME IMPLEMENTATION)`

---

## 1. MỤC ĐÍCH & PHẠM VI TÀI LIỆU (DOCUMENT PURPOSE & SCOPE)

- **Mục đích:** Đây là **Nguồn Dữ Liệu Chính Thức (SSOT)** định nghĩa:
  1. **10 Archetypes Vũ Khí Bắt Buộc**, **Bảng Hồ Sơ Chiến Đấu Chuẩn (`Archetype Combat Profile Matrix`)** và danh mục **28 Vũ Khí Chiến Đấu** (19 vũ khí gốc + 9 vũ khí mở rộng theo Mục 4.1–4.4 của `./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`).
  2. **Quy Tắc Phối Hợp Vũ Khí & 17 Hệ Ma Pháp (`Weapon-Magic Synergy & Separation Contract`)** cùng **Kinh Tế Độ Bền, Chi Phí Sửa Chữa & Material Sink Cuối Game**.
  3. **17 Công Cụ Sinh Tồn** (9 công cụ gốc + 8 công cụ mở rộng theo Mục 5.2–5.3 của `./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`) kèm **Bảng Quy Tắc An Toàn Kỹ Thuật (`Survival Tool Technical Safety Matrix`)**.
  4. **10 Bộ Áo Giáp & Trang Bị Bảo Hộ Chuyên Dụng**.
  5. **Hệ Thống Enchant Hybrid (`IMP-010`..`IMP-012`):** Giữ nguyên Bàn Enchanting Vanilla + Bổ sung **38 Enchant Magitech Infusion thuộc 7 Nhóm**, Ma trận tương thích, Schema JSON máy đọc được, quy tắc tương thích/di trú trang bị Vanilla và đặc tả máy trạng thái nguyên tử của `magitech_anvil`.
- **Phạm vi:** Liên kết trực tiếp với `./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md`, `./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md`, `./05_MATERIALS_AND_ITEM_CATALOG.md`, `./06_BLOCKS_AND_MAGITECH_MACHINES.md` và `./09_PROFESSIONS_AND_SKILL_TREES.md`.

---

## 2. MỨC TRẦN CÂN BẰNG CHIẾN ĐẤU TOÀN CỤC (GLOBAL COMBAT CAPS) — `LOCKED (FINAL)`

Mọi bonus từ Vũ khí, Áo giáp, Enchant (cả Vanilla lẫn Magitech Infusion), Mastery, Nội tại, Đan dược, Linh Thú và Nghề nghiệp đều chịu kiểm soát bởi bộ trần cứng phía Server:

| Chỉ Số Kiểm Soát Toàn Cục | Trần Cứng (`Global Cap` — `FINAL`) | Quy Tắc Cộng Dồn & Kiểm Thực Server |
| :--- | :---: | :--- |
| **1. Global Cooldown Reduction (CDR)** | **`35%` Tối đa** | Không kỹ năng nào được giảm quá $35\%$ thời gian hồi chiêu. |
| **2. Global Mana Cost Reduction** | **`40%` Tối đa** (`IMP-013`) | Tổng giảm Mana từ Mastery, Enchant `Mana Efficiency`, Passive, Beacon $\le 40\%$. |
| **3. Effective Armor Penetration** | **`40%` Tối đa** | Tổng xuyên giáp từ Vũ khí, Stance Kim, Kỹ năng và Enchant `Armor Breaker` $\le 40\%$. |
| **4. Damage Resistance Ceiling** | **`75%` Tối đa** | Tổng giảm sát thương nhận vào không bao giờ vượt quá $75\%$. |
| **5. Durability Preservation Cap** | **`75%` Tối đa** (`IMP-012`) | Không trang bị nào giảm hao mòn độ bền đạt $100\%$; vòng lặp sửa chữa luôn có hiệu lực. |
| **6. Attack Speed & Move Speed Bonus** | **`+40%` / `+35%` Tối đa** | Chống lạm phát tốc độ đánh và tốc độ chạy gây lỗi đồng bộ vị trí trên Server. |

---

## 3. MƯỜI ARCHETYPE VŨ KHÍ & DANH MỤC 28 VŨ KHÍ CHIẾN ĐẤU (`IMP-007`, `IMP-008`)

### 3.1. Định Nghĩa 10 Archetypes Vũ Khí Bắt Buộc & Hồ Sơ Chiến Đấu Chuẩn (Section 4.2 of `./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`)

#### A. Bảng Vai Trò Chiến Thuật & Đánh Đổi Cốt Lõi (`LOCKED`)

| Mã Archetype | Vai Trò Chiến Thuật | Điểm Mạnh Cốt Lõi | Đánh Đổi & Counterplay |
| :--- | :--- | :--- | :--- |
| **1. `Fast Combo`** | Tấn công nhanh, nối chuỗi nhịp | DPS ổn định khi áp sát, tích hiệu ứng nhanh | Tầm ngắn (`2.4–3.0m`), sát thương mỗi đòn thấp, dễ bị ngắt chuỗi |
| **2. `Heavy Impact`** | Đòn bổ nặng, phá thế thủ | Burst cao, gây Stagger và phá khiên mạnh | Tốc đánh chậm (`0.75–1.2/s`), độ trễ thu đòn lớn, dễ bị lướt né |
| **3. `Reach & Zoning`** | Giữ khoảng cách an toàn | Tầm đâm/quét dài (`3.8–4.5m`), khắc chế kẻ lao vào | Yếu khi bị kẻ địch tốc độ cao luồn sát vào trong tầm tối thiểu (`<1.8–2.0m`) |
| **4. `Ranged Precision`**| Bắn tỉa chính xác tầm xa | Sát thương đơn mục tiêu cao, thưởng bắn điểm yếu | Cần ngắm chuẩn, tốc độ bắn chậm, tốn đạn/năng lượng |
| **5. `Ranged Burst`** | Bắn liên thanh / tán xạ | Áp lực lớn tầm gần–trung, dọn nhóm quái nhanh | Phải nạp đạn (Reload), độ giật cao, suy giảm sát thương ở xa |
| **6. `Defensive Counter`**| Đỡ đòn & Phản kích | Cửa sổ Parry/Block giảm mạnh sát thương và phản đòn | Phụ thuộc canh thời điểm (Timing); đỡ trượt bị phạt Cooldown |
| **7. `Mobility`** | Chiến đấu kết hợp di chuyển | Tái định vị linh hoạt khi ra đòn | Sát thương cơ bản hoặc độ bền phòng thủ thấp hơn vũ khí thuần công |
| **8. `Crowd Control`** | Khống chế đám đông | Gom, trói nhẹ hoặc làm chậm nhóm quái vật | Sát thương đơn mục tiêu thấp, không thể tự dồn chết Boss nhanh |
| **9. `Utility / Capture`**| Bắt giữ, kéo, hỗ trợ | Hỗ trợ bắt sống Linh Thú/Dị thú và mở giao tranh | Không phải vũ khí gây DPS chính |
| **10. `Spell Catalyst`** | Pháp khí điều phối phép | Tinh chỉnh 1 thuộc tính cast (độ ổn định, Mana, tầm) | Không tự có sát thương cận chiến cao, không thay thế hệ ma pháp |

#### B. Bảng Hồ Sơ Chiến Đấu Chuẩn Cho 10 Archetypes (`Archetype Combat Profile Matrix` — `STARTING_VALUE`)

*Ghi chú định chuẩn:* Các thông số DPS mục tiêu trong cửa sổ `10s` dưới đây được đo ở chuẩn **Tier 3–Tier 4 (Chưa cộng Enchant/Mastery)** trên mục tiêu `Armor = 10`, giúp kỹ sư kiểm thử cân bằng giữa 10 nhóm vũ khí:

| Mã Archetype | Tốc Độ Đánh Chuẩn (`Attacks/s`) | Tầm Đánh (`Reach`) | Sát Thương/Đòn (`Dmg/Hit` T2→T6) | DPS Mục Tiêu (`10s Window` T3/T4) | Lực Đẩy Lùi (`Knockback`) | Độ Trễ Thu Đòn (`Recovery / Endlag`) | Chi Phí Mana / Đạn (`Resource Cost`) | Đơn Mục Tiêu vs. Nhóm Quái (`Single vs. AoE`) | Vai Trò PvE & Utility Thực Tế |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :--- | :---: | :--- |
| **1. `Fast Combo`** | `1.8 – 2.4 /s` | `2.4 – 3.0m` | `5.5 → 12.0` | `13.5 – 15.5 DPS` | Rất thấp (`0.2m`) | `4 ticks` (`0.20s`) | `0 Mana` (Đòn thường) / `35–50 Mana` (Kỹ năng T5) | Đơn: **Cao (A)**<br>Nhóm: **Thấp (C)** | Dồn sát thương nhanh vào mục tiêu bị khống chế; kích hoạt hiệu ứng theo nhịp combo. |
| **2. `Heavy Impact`** | `0.75 – 1.25 /s` | `3.0 – 3.8m` | `11.0 → 16.0` | `12.5 – 14.5 DPS` | Rất mạnh (`1.5–2.5m`) | `12–16 ticks` (`0.60–0.80s`) | `0 Mana` (Tụ lực) / `45–80 Mana` (Trọng trảm T5–T6) | Đơn: **Khá (B+)**<br>Nhóm: **Cao (A)** | Phá khiên, gây Stagger ngắt chiêu quái tinh anh, mở khoảng trống để xả kỹ năng ma pháp. |
| **3. `Reach & Zoning`** | `0.95 – 1.50 /s` | `3.8 – 4.5m` | `7.5 → 12.0` | `11.5 – 13.5 DPS` | Trung bình (`0.8–1.5m`) | `8 ticks` (`0.40s`) | `0 Mana` (Đâm giữ cự ly) / `45 Mana` (Đột kích T5) | Đơn: **Khá (B)**<br>Nhóm: **Khá (B+)** | Giữ khoảng cách an toàn trước quái lao vào (`Anti-Charge`), kiểm soát hành lang hẹp trong hầm ngục. |
| **4. `Ranged Precision`** | `0.55 – 1.20 /s` | `24.0 – 42.0m` | `4.0 → 16.5` | `12.0 – 14.0 DPS` *(tính cả Reload)* | Thấp (`0.3m`) | `Reload: 1.5–2.2s` / Xả nhiệt `2.5s` | Tên nỏ / Kim độc / `12–18 Mana/phát` | Đơn: **Rất Cao (S)**<br>Nhóm: **Rất Thấp (D)** | Bắn tỉa điểm yếu Boss từ xa, cấu rỉa an toàn hoặc giảm giáp mở giao tranh. |
| **5. `Ranged Burst`** | `0.70 – 2.50 /s` *(theo loạt)* | `10.0 – 22.0m` | `7.5 → 15.0` *(tổng loạt)* | `13.0 – 15.0 DPS` *(tầm gần–trung)* | Nhẹ (`0.4–0.6m`) | `Reload: 2.0–2.5s` / Bay về `0.8s` | Đạn năng lượng / Hộp tên 4 phát | Đơn: **Khá (B)**<br>Nhóm: **Cao (A)** | Dọn bầy quái áp sát nhanh, tạo áp lực diện rộng tầm trung khi kỹ năng ma pháp đang hồi. |
| **6. `Defensive Counter`** | `1.50 – 1.80 /s` | `2.2 – 3.2m` | `8.0 → 11.5` | `10.5 – 12.5 DPS` *(+Phản kích)* | Mạnh khi phản đòn (`2.0–3.0m`) | Đỡ chuẩn: `2 ticks`; Đỡ trượt: phạt `16 ticks` | `0 Mana` (Đỡ thường) / `35 Mana` (Xung âm Parry T5) | Đơn: **Khá (B)**<br>Nhóm: **Trung bình (B)** | Chống chịu đòn bổ của Boss/Mini-Boss, phản chấn làm khựng kẻ địch cho đồng đội. |
| **7. `Mobility`** | `1.40 – 2.40 /s` | `2.4 – 3.4m` | `5.5 → 12.0` | `12.5 – 14.5 DPS` | Thấp (`0.3m`) | `5 ticks` (`0.25s`) | `0 Mana` (Combo lướt) / `50 Mana` (`Iaido` T5) | Đơn: **Cao (A-)**<br>Nhóm: **Trung bình (B)** | Đánh-rút liên tục (`Hit & Run`), né kỹ năng diện rộng của Boss mà không mất nhịp tấn công. |
| **8. `Crowd Control`** | `0.90 – 1.30 /s` | `3.8 – 5.5m` | `7.0 → 16.0` | `10.0 – 12.0 DPS` | Kéo/Làm chậm (`20–35%`) | `10–14 ticks` (`0.50–0.70s`) | `0 Mana` (Quét/Quất) | Đơn: **Thấp (C)**<br>Nhóm: **Rất Cao (S)** | Gom quái, làm chậm bầy quái trong Vết Nứt để chuẩn bị cho kỹ năng AoE của hệ ma pháp. |
| **9. `Utility / Capture`** | `0.50 – 1.20 /s` | `14.0 – 24.0m` | `3.0 → 4.0` | `2.5 – 4.5 DPS` | Giữ chân (`Root 3.5s`) | `Reload: 3.0s` (`CD: 10.0s`) | Lưới điện / Kim gây tê | Đơn: **Rất Thấp (D)**<br>Nhóm: **Hỗ trợ (C)** | Khống chế không gây chết để thuần hóa **Linh Thú (`Spirit Beast`)** dưới `25% HP` hoặc bắt mục tiêu sống. |
| **10. `Spell Catalyst`** | `1.20 – 1.40 /s` | `2.5 – 3.0m` | `4.0 → 9.0` | `5.0 – 8.0 DPS` *(thuần gõ vật lý)* | Thấp (`0.2m`) | `6 ticks` (`0.30s`) | Giảm `8%` Mana Cost phép / `90 Mana` (Gọi Cốt Binh T6) | Phụ thuộc kỹ năng hệ ma pháp đang dùng | Tối ưu hóa tiêu hao Mana và đường đạn phép thuật cho pháp sư thuần túy. |

---

### 3.2. Bảng Đặc Tả 19 Vũ Khí Hiện Có (Đã Gắn Chuẩn Archetype & Cơ Chế Riêng)

| STT | Item ID (`arcanaworld:`) | Tên Vũ Khí & Tier | Archetype Chính / Phụ | Chỉ Số (`Dmg` · `Spd` · `Reach`) | Cơ Chế Chiến Đấu Đặc Thù & Đánh Đổi (`STARTING_VALUE`) |
| :-: | :--- | :--- | :--- | :---: | :--- |
| **01** | `toxic_needle_blowpipe` | **Ống Thổi Phi Kim Độc** (`T2` — Item 138) | `Ranged Precision` / `Utility` | `4.0` · `1.2/s` · `24m` | Bắn kim độc âm thanh nhỏ, giảm `10%` giáp mục tiêu trong `5.0s`. Sát thương trực tiếp thấp, cần nạp kim sau mỗi 4 phát (`Reload: 1.5s`). |
| **02** | `hunter_officer_saber` | **Kiếm Sĩ Quan Thợ Săn** (`T3` — Item 093) | `Mobility` / `Fast Combo` | `8.0` · `1.6/s` · `3.0m` | Đòn thứ 3 trong chuỗi combo tăng `+10%` tốc chạy trong `2.0s`. Tầm đánh tiêu chuẩn, yếu trước giáp hạng nặng. |
| **03** | `tidal_edge` | **Kiếm Thủy Triều Áp Suất** (`T3` — Item 125) | `Reach & Zoning` | `8.5` · `1.5/s` · `3.8m` | Chém dưới nước không bị giảm tốc; mỗi 4s đòn chém đầy thanh lực phóng lưỡi sóng nước `5.5m` đẩy lùi `1.5m`. |
| **04** | `gale_chakram` | **Luân Đao Phong Nhận** (`T3` — Item 129) | `Ranged Burst` / `Mobility` | `7.5` · `1.4/s` · `16m` | Ném vòng xoay xuyên tối đa 3 mục tiêu rồi bay ngược về tay. Trong lúc đĩa đang bay (`0.8s`), người chơi không thể chém cận chiến. |
| **05** | `botanical_thorn_whip` | **Roi Mây Gai Độc** (`T3` — Item 130) | `Crowd Control` / `Reach` | `7.0` · `1.3/s` · `5.5m` | Quất tầm xa làm chậm `30%` trong `1.5s`; chuột phải kéo nhẹ quái thường về phía trước `2.0m` (`CD: 6.0s`). Sát thương thấp khi quái đứng sát `<2.0m`. |
| **06** | `hunter_restraint_net_launcher`| **Súng Phóng Lưới Điện** (`T3` — Item 090) | `Utility / Capture` / `CC` | `3.0` · `0.5/s` · `14m` | Bắn lưới điện giữ chân quái/Linh Thú hoang dã trong `3.5s` (`Reload: 3.0s`, `CD: 10.0s`). Dùng để bắt Linh Thú và làm nhiệm vụ bắt sống. |
| **07** | `cryo_scythe` | **Lưỡi Hái Băng Hà** (`T4` — Item 131) | `Crowd Control` / `Reach` | `10.5` · `1.1/s` · `4.0m` | Quét vòng cung rộng `160°`, gắn Chill làm chậm `20%` trong `2.0s`. Tốc đánh chậm, hở sườn sau mỗi cú quét rộng. |
| **08** | `shadow_stiletto` | **Dao Găm Bóng Tối** (`T4` — Item 127) | `Fast Combo` / `Mobility` | `7.0` · `2.2/s` · `2.5m` | Đâm nhanh; đánh trúng mục tiêu từ phía sau lưng tăng `+20%` sát thương (không cộng dồn vượt trần với `shadow_veil_assault`). Tầm rất ngắn. |
| **09** | `terran_sledgehammer` | **Chày Nện Thổ Hạch** (`T4` — Item 128) | `Heavy Impact` / `CC` | `14.5` · `0.75/s` · `3.2m`| Giữ chuột phải tụ lực `0.8s` đập đất tạo chấn động `3.5m` làm khựng quái `1.0s` (`CD: 8.0s`). Rất chậm, dễ bị ngắt khi đang tụ lực. |
| **10** | `radiant_smite_mace` | **Chùy Gai Thánh Quang** (`T4` — Item 133) | `Heavy Impact` | `11.0` · `1.2/s` · `3.0m` | Đòn đập phá khiên và gây thêm `+25%` sát thương lên thực thể Undead / Hắc ám. Không có kỹ năng cơ động. |
| **11** | `syndicate_experimental_rail_pistol`| **Súng Lục Ray Điện** (`T4` — Item 102) | `Ranged Precision` | `14.0` · `0.8/s` · `35m` | Băng đạn 6 viên (`Reload: 2.2s`, tốn `12 Mana/viên`), tia điện từ xuyên 2 mục tiêu. Bắn liên tục 4 viên gây tăng nhiệt cần chờ `1.5s`. |
| **12** | `plasma_energy_revolver` | **Súng Lục Năng Lượng Plasma** (`T4` — Item 137)| `Ranged Burst` | `11.5` · `1.1/s` · `22m` | Băng đạn 6 viên (`Reload: 2.0s`), đạn cầu nổ nhiệt bán kính `2.0m`. Đạn bay chậm hơn Súng Ray, có thể bị né ở tầm xa. |
| **13** | `sound_resonance_tuning_blade` | **Thanh Kiếm Sóng Âm** (`T5` — Item 132) | `Defensive Counter` / `CC` | `11.5` · `1.5/s` · `3.2m` | **Cơ chế Parry Cộng Hưởng:** Đỡ đúng nhịp đòn đánh trong `0.4s` giảm `60%` sát thương và giải phóng xung âm `6.0m` đẩy lùi + ngắt chiêu (`CD: 14s`, `35 Mana`). |
| **14** | `flamebound_sword` | **Kiếm Lửa Rực Cháy** (`T5` — Item 123) | `Heavy Impact` / `Fast Combo`| `12.5` · `1.4/s` · `3.2m` | **Cơ chế Chuỗi Nhiệt:** Sau 3 đòn chém cận chiến trúng đích, kích hoạt **Việt Hỏa Song Trảm** phóng vệt chữ X lửa `12m` gây `20.0 Fire Dmg` (`CD: 16s`, `45 Mana`). |
| **15** | `spatial_severance_katana` | **Katana Cắt Không Gian** (`T5` — Item 135) | `Mobility` / `Fast Combo` | `12.0` · `1.75/s` · `3.4m`| **Cơ chế Rút Kiếm (`Iaido`):** Giữ chuột phải vào tư thế thu kiếm `0.5s` rồi lướt qua tối đa 3 mục tiêu trong `8.0m`, xuyên `20%` giáp (`CD: 18s`, `50 Mana`). |
| **16** | `lightning_lance` | **Thương Lôi Điện Cao Áp** (`T5` — Item 126) | `Reach & Zoning` | `12.0` · `1.3/s` · `4.5m` | **Cơ chế Xung Đột Kích:** Đâm lao tới `5.0m` đẩy mục tiêu đầu tiên và phóng 4 tia hồ quang phụ bán kính `4.0m` (`CD: 16s`, `45 Mana`). |
| **17** | `darkflame_blade` | **Kiếm Hắc Hỏa Nguyền Rủa** (`T5` — Item 124) | `Heavy Impact` | `13.0` · `1.25/s` · `3.2m`| **Cơ chế Hắc Viêm:** Kích hoạt nhát chém vòng cung đen giảm `40%` hiệu quả hồi máu của mục tiêu trong `4.0s` (`CD: 18s`, `45 Mana`). |
| **18** | `chaos_reaper_greatsword` | **Đại Kiếm Hỗn Mang** (`T6` — Item 134) | `Heavy Impact` / `CC` | `16.0` · `0.9/s` · `3.8m` | **Cơ chế Trọng Trảm:** Tụ lực `1.0s` bổ nhát đại kiếm tạo vùng nứt `6.0m` làm chậm `35%` trong `3.0s` và gây `32.0 Chaos Dmg` (`CD: 30s`, `80 Mana`). |
| **19** | `necromantic_bone_staff` | **Trượng Cốt Xương Triệu Hồn** (`T6` — Item 136)| `Spell Catalyst` / `CC` | `9.0` · `1.2/s` · `3.0m` | **Pháp khí Triệu Hồi & Điều Phối:** Giảm `8%` Mana Cost kỹ năng Ám/Huyết/Độc; kích hoạt gọi **2 Cốt Binh Hộ Vệ** tồn tại `20.0s` (`CD: 45s`, `90 Mana`). |

---

### 3.3. Bảng Đặc Tả 9 Vũ Khí Mở Rộng Theo Archetype (Section 4.3 of `./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` — Items 195–203)

| STT | Item ID (`arcanaworld:`) | Tên Vũ Khí & Tier | Archetype Chính / Phụ | Chỉ Số (`Dmg` · `Spd` · `Reach`) | Cơ Chế Bắt Buộc, Tài Nguyên & Counterplay (`STARTING_VALUE`) |
| :-: | :--- | :--- | :--- | :---: | :--- |
| **20** | `arcana_spear` | **Thương Dẫn Ma Chiến Thuật** (`T2` — Item 195)| `Reach & Zoning` | `7.5` · `1.35/s` · `4.5m` | Đâm thẳng giữ khoảng cách; gây thêm **`+25%` sát thương chống lại mục tiêu đang lao tới/nhảy vồ (Anti-Charge)**. Sát thương giảm `20%` nếu địch đứng sát `<1.8m`. |
| **21** | `arcana_halberd` | **Kích Phá Giáp Hợp Kim** (`T3` — Item 196) | `Reach & Zoning` / `Heavy Impact`| `11.0` · `0.95/s` · `4.2m`| Kết hợp đâm dọc và quét ngang `120°`; đòn thứ 3 làm giảm `15%` giáp vật lý mục tiêu trong `4.0s`. Tốc đánh chậm, tốn nhiều thể lực/độ bền. |
| **22** | `dual_daggers` | **Song Đao Liên Ảnh** (`T3` — Item 197) | `Fast Combo` / `Mobility` | `5.5` · `2.4/s` · `2.4m` | Chuỗi **Combo 4 Nhịp** cực nhanh: 3 nhát đầu gây `5.5 Dmg`, nhát thứ 4 (**Finisher**) chém chéo gây `11.0 Dmg` và lướt lùi `2.0m`. Ngắt nhịp quá `1.5s` sẽ reset chuỗi. |
| **23** | `impact_gauntlets` | **Quyền Giáp Xung Lực** (`T3` — Item 198) | `Heavy Impact` / `Defensive Counter`| `8.0` · `1.8/s` · `2.2m` | Cận chiến áp sát; giữ chuột phải dựng thế quyền đỡ giảm `40%` sát thương đòn trước mặt rồi đấm trả đẩy lùi `3.0m` và phá khiên (`CD: 7.0s`). Tầm ngắn nhất game. |
| **24** | `arcana_crossbow` | **Nỏ Nặng Dẫn Ma** (`T2` — Item 199) | `Ranged Precision` | `13.0` · `Nạp 1.8s` · `32m` | Nạp từng phát tên; đường đạn căng và xuyên `15%` giáp. Tốc độ bắn chậm, phải đứng chậm lại khi lên dây nỏ. |
| **25** | `repeater_crossbow` | **Nỏ Liên Thanh Cơ Khí** (`T3` — Item 200) | `Ranged Burst` | `5.5 × 4` · `0.4s/phát` · `20m`| Hộp tên chứa **4 mũi bắn liên tiếp**, sau đó bắt buộc nạp lại hộp tên (`Reload: 2.4s`). Độ lệch tâm tăng nếu vừa chạy vừa bắn. |
| **26** | `arcane_rifle` | **Súng Trường Tụ Ma** (`T4` — Item 201) | `Ranged Precision` | `16.5` · `0.65/s` · `42m` | Sử dụng năng lượng Mana (`18 Mana/phát`) kết hợp ống ngắm tầm xa; mỗi phát bắn tích `35% Heat` (đạt `100% Heat` phải xả nhiệt `2.5s`). |
| **27** | `arcane_focus` | **Pháp Khí Tập Trung Tinh Thể** (`T3` — Item 202)| `Spell Catalyst` | `4.0` · `1.4/s` · `2.5m` | Cầm tay chính: tăng `+10%` tốc độ bay của projectile phép và giảm `8%` Mana Cost (chịu trần `40%`), nhưng giảm `10%` sát thương cận chiến của pháp khí. Tay phụ không kích hoạt các hiệu ứng này trong bản thử. |
| **28** | `arcane_scattergun` | **Súng Tán Xạ Áp Suất** (`T4` — Item 203) | `Ranged Burst` / `Crowd Control` | `2.5 × 6 hạt` (`15.0`) · `0.7/s` · `10m`| Bắn chùm 6 mảnh đạn năng lượng hình nón: cực mạnh ở cự ly `<5.0m` kèm đẩy lùi nhẹ, nhưng sát thương giảm mạnh ở `>8.0m`. Băng 4 viên (`Reload: 2.5s`). |

---

### 3.4. Quy Tắc Phối Hợp Vũ Khí & 17 Hệ Ma Pháp (`Weapon-Magic Synergy & Separation Contract` — `LOCKED`)

Để giải quyết triệt để ranh giới thiết kế giữa **28 Vũ Khí Chiến Đấu** và **68 Kỹ Năng thuộc 17 Hệ Ma Pháp** (`./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md`), hệ thống chiến đấu thực thi 5 nguyên tắc bất khả xâm phạm sau:

1. **Vai Trò Bổ Trợ — Không Thay Thế Ma Pháp (`Complementary Combat Loop`):**
   - **Hệ Ma Pháp (`Magic School`):** Là nguồn sát thương nguyên tố bùng nổ, khống chế diện rộng, tạo phản ứng nguyên tố và định hình lối chơi cốt lõi thông qua 3 Kỹ năng thường + 1 Ultimate + 1 Nội tại.
   - **Vũ Khí (`Weapon`):** Đóng vai trò là **(a) Nhịp đánh cơ bản không tốn Mana** trong thời gian các kỹ năng ma pháp đang hồi chiêu hoặc đang chịu `Regen Delay 2.0s` (`40 ticks` sau khi dùng phép $\ge 30\text{ Mana}$), **(b) Công cụ mở chuỗi Combo / Giữ khoảng cách** (như dùng `botanical_thorn_whip` gom quái, `terran_sledgehammer` làm khựng, `sound_resonance_tuning_blade` đỡ đòn Parry), và **(c) Phương thức tiết kiệm Mana** khi dọn quái thường.
   - **Cấm Khóa Chết Build (`No Mandatory Weapon Lock`):** Bất kỳ hệ ma pháp nào cũng có thể kết hợp với cả 10 Archetype vũ khí (ví dụ: Pháp sư Hỏa cầm `arcana_spear` đánh giữ cự ly, cầm `dual_daggers` đánh áp sát tốc độ, hoặc cầm `arcane_focus` đứng tuyến sau). Vũ khí mang tên nguyên tố (`flamebound_sword`, `tidal_edge`, `lightning_lance`) **không yêu cầu người chơi phải thức tỉnh hệ tương ứng mới cầm được**, và **tuyệt đối không tự cấp quyền mở khóa kỹ năng của hệ chưa thức tỉnh**.
2. **Hợp Đồng Kỹ Năng Riêng Của Vũ Khí (`Weapon Exclusive Skill Slot Contract`):**
   - Các kỹ năng kích hoạt chủ động cấp cao của vũ khí Tier 5–Tier 6 (như *Parry Cộng Hưởng*, *Việt Hỏa Song Trảm*, *Iaido*, *Xung Đột Kích*, *Hắc Viêm*, *Trọng Trảm*, *Triệu Hồi Cốt Binh*) sử dụng chung **1 Slot Kỹ Năng Vũ Khí Độc Quyền (`Weapon Skill Slot`)** được mở khóa khi nhân vật đạt **Core Realm Cấp 4 — Dựng Vực** (theo Mục 3.1 của `./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md`).
   - Người chơi chưa đạt Core Realm Cấp 4 vẫn sử dụng được đầy đủ đòn đánh cơ bản, chuỗi combo vật lý, nạp đạn và hiệu ứng bị động của vũ khí, nhưng chưa thể kích hoạt chiêu thức tiêu tốn Mana thuộc Slot Kỹ Năng Vũ Khí.
3. **Tách Biệt Cooldown & Chia Sẻ Trần Cứng (`Cooldown Separation & Shared Caps`):**
   - Cooldown của Kỹ năng Vũ khí được lưu theo `WeaponArchetypeCooldownGroup` trên `ArcanaPlayerComponent`, **hoàn toàn độc lập** với Cooldown của 4 Active Skills thuộc hệ ma pháp và độc lập với Cooldown chuyển đổi `Manual Stance`.
   - Tuy nhiên, nếu người chơi đổi từ vũ khí Tier 5/6 này sang vũ khí Tier 5/6 khác, bộ đếm `WeaponSkillSlotCooldown` chung được giữ nguyên để **chống hành vi xếp 6 thanh vũ khí Tier 5/6 trên thanh Hotbar rồi xoay vòng xả kỹ năng liên tục (`Hotbar Weapon-Skill Cycling Exploit`)**.
4. **Quy Tắc Hủy Kích Hoạt Khi Đổi Vũ Khí Giữa Chừng (`Weapon Swap Interrupt Rule` — `Server Authority`):**
   - Nếu người chơi chuyển ô Hotbar, đổi tay chính/tay phụ (`F`), cất vũ khí vào túi đồ hoặc làm rơi vũ khí trong khi vũ khí đang ở trạng thái **Tụ lực (`Charge`)**, **Thu kiếm (`Iaido` wind-up)**, **Dựng thế đỡ (`Parry/Guard Stance`)**, **Lên dây nỏ / Nạp đạn (`Reloading`)** hoặc **Đĩa bay đang rời tay (`gale_chakram`)**:
     - Server **hủy ngay lập tức** hành động đang diễn ra ở tick hiện tại; không sinh ra hitbox hay projectile muộn.
     - Nếu đang trong giai đoạn tụ lực của kỹ năng có Cooldown, áp dụng mức phạt **`50% Cooldown`** (và không hoàn trả phần Mana khởi động nếu đã trừ).
     - Đối với `necromantic_bone_staff` (Item 136): nếu người chơi tháo trượng khỏi cả tay chính lẫn tay phụ sau khi đã gọi `2 Cốt Binh Hộ Vệ`, các thực thể triệu hồi này sẽ tự động tan rã sau **`3.0 giây` (`60 ticks`)**.

6. **Nguồn hành động và cộng hưởng trang bị:** Đòn đánh/chiêu vũ khí, hiệu ứng khảm và kỹ năng hệ phép là các nguồn riêng. Vũ khí hoặc khảm chỉ tạo trạng thái mồi đã ghi rõ (ví dụ Tidal Infusion gắn Wet theo ICD riêng). Đòn/hiệu ứng của trang bị không đóng vai kỹ năng hệ phép, không kích hoạt phản ứng của File 03, không cấp EXP Nguyên tố/Mastery và không tính tích tầng nội tại cần cast/hit phép. Kỹ năng hệ hợp lệ có thể tiêu thụ mồi rồi kích hoạt phản ứng theo ICD chung 3 giây trên từng mục tiêu. Điều này không thay đổi EXP Lõi từ tiêu diệt mục tiêu hợp lệ hay hiệu ứng Utility riêng của vũ khí.
7. **Một pháp khí cho một lần cast:** Server chốt nguồn và mức cộng hưởng khi chấp nhận cast, dùng chung khi tính Mana và khi tạo projectile; thay tay không bổ sung nguồn thứ hai vào lần cast đã chấp nhận. Bản thử `arcane_focus` dùng tay chính, không mở khóa hệ/ô phép, không tăng tốc đạn của vũ khí. Không tự thêm thưởng trùng hệ chỉ vì tên vũ khí hoặc tier. Giữ trần toàn cục và quy tắc chống cộng dồn của File 11.

---

### 3.5. Kinh Tế Độ Bền, Chi Phí Sửa Chữa & Material Sink Cuối Game (`Durability, Repair & Endgame Material Sink Economy` — `LOCKED IMP-012`)

#### A. Bảng Độ Bền Chuẩn, Mức Hao Mòn & Nguyên Liệu Sửa Chữa Theo Tier (`FINAL` / `STARTING_VALUE`)

| Bậc Trang Bị (`Tier`) | Độ Bền Gốc Vũ Khí (`Base Durability`) | Độ Bền Gốc Công Cụ (`Tool Durability`) | Độ Bền Gốc Giáp (`Armor Durability` Mũ/Áo/Quần/Giày) | Nguyên Liệu Sửa Chữa Chuẩn (`Primary Repair Material`) | Phí Sửa Dịch Vụ NPC / Đe (`₳ / 25% Độ Bền`) |
| :---: | :---: | :---: | :---: | :--- | :---: |
| **Tier 1 (`Common`)** | `350` | `400` | `165 / 240 / 225 / 195` | `minecraft:iron_ingot` / `copper_ingot` | `25 ₳` |
| **Tier 2 (`Uncommon`)**| `650` | `750` | `250 / 360 / 340 / 290` | `arcanaworld:gale_copper_ingot` (024) hoặc Quặng thô T2 (`007`–`011`) | `80 ₳` |
| **Tier 3 (`Rare`)** | `1.200` | `1.561` | `380 / 540 / 510 / 440` | `arcanaworld:flame_forged_ingot` (023) / `terran_dense_plate` (025) / `raw_umbral_iron` (013) | `250 ₳` |
| **Tier 4 (`Epic`)** | `1.850` | `2.031` | `520 / 750 / 700 / 610` | `arcanaworld:trial_heavy_ingot` (027) / `tungsten_carbide_rod` (034) / `spatial_crystal_shard` (014) | `750 ₳` |
| **Tier 5 (`Legendary`)**| `2.500` | `2.500` | `680 / 960 / 900 / 780` | `1 Phôi Hợp Kim T4` + `1 arcanaworld:stabilized_energy_core` (028) | `2.000 ₳` |
| **Tier 6 (`Mythic`)** | `3.200` | `—` | `850 / 1.200 / 1.120 / 980` | `arcanaworld:primal_chaos_ingot` (026) hoặc `2 void_matter_clump` (015) | `5.000 ₳` |

#### B. Định Mức Hao Mòn Độ Bền Theo Hành Động (`Action Durability Cost` — `LOCKED`)
- **Đòn đánh cận chiến / bắn đạn thường trúng mục tiêu:** `-1 Durability`.
- **Kích hoạt Kỹ năng riêng của Vũ khí (Slot C4) / Đập đất diện rộng (`terran_sledgehammer`):** `-3 Durability` mỗi lần kích hoạt.
- **Đỡ đòn thành công (`Parry / Guard` trên `sound_resonance_tuning_blade`, `impact_gauntlets`, `hunter_standard_riot_shield`):** `-1 Durability`; đỡ trượt hoặc bị phá khiên: `-3 Durability`.
- **Công cụ tự nung (`ember_pickaxe` bật chế độ Auto-Smelt hoặc Enchant `auto_smelting`):** `-2 Durability / khối quặng` (`1` gốc + `1` nhiệt năng).

#### C. Cơ Chế `Eternal Temper` (`60%`) & Trạng Thái `Sứt Mẻ (Damaged — 1 Durability)` (`IMP-012` — `LOCKED`)
1. **Không Tồn Tại Độ Bền Vô Hạn (`No 100% Unbreakable`):**
   - Khảm phụ gia Boss `synthetic_dragon_leather` (Item 037) cấp Enchant **`arcanaworld:eternal_temper`** giảm **`60%` xác suất mất độ bền** mỗi lần thao tác.
   - Khi kết hợp cùng `minecraft:unbreaking` (I–III) của Vanilla hoặc Perk nghề Thợ Rèn, tổng xác suất giữ độ bền được tính theo công thức:
     $$P_{\text{preserve}} = \min\left(0.75,\ 1.0 - (1.0 - P_{\text{vanilla}}) \times (1.0 - P_{\text{arcana}})\right)$$
   - Nhờ **Trần Giữ Độ Bền Tối Đa `75%` (`Durability Preservation Cap`)**, luôn có ít nhất **`25%` xác suất hao mòn thực tế** trên mọi trang bị Endgame.
2. **Bảo Vệ Khỏi Vỡ Vĩnh Viễn Bằng Trạng Thái `Damaged (1 Durability)` & Material Sink:**
   - Mọi vũ khí/giáp/công cụ từ Tier 3 trở lên hoặc có khảm `eternal_temper` khi giảm độ bền chạm mốc **`1 / MaxDurability`** sẽ **không bị nổ vỡ biến mất**, mà chuyển sang trạng thái **`Sứt Mẻ (BROKEN_STATE = true)`**:
     - Sát thương vật lý và tốc độ khai thác bị phạt giảm **`-75%`**.
     - Toàn bộ Kỹ năng vũ khí, chỉ số Giáp cộng thêm và hiệu ứng của **38 Enchant Magitech Infusion bị tạm khóa (`Inactive`)**.
   - Để khôi phục trạng thái hoạt động, người chơi bắt buộc phải sửa chữa tại `magitech_anvil` (hoặc NPC Thợ Rèn) bằng đúng **Nguyên liệu sửa chữa theo Tier** ở Bảng 3.5.A. Cơ chế này vừa bảo vệ công sức săn đồ hiếm của người chơi, vừa tạo ra **Đầu Tiêu Thụ Khoáng Sản & Tiền Tệ (`Endgame Material & Credit Sink`)** liên tục cho toàn bộ nền kinh tế Server.

---

### 3.6. Danh Mục 10 Bộ Áo Giáp & Trang Bị Bảo Hộ Chuyên Dụng (`PRESERVED` — Items 091, 094, 096, 101, 121, 139–152)

Toàn bộ các hiệu ứng kháng sát thương của 10 bộ trang bị bảo hộ dưới đây đều phải đi qua **Damage Resistance Ceiling (`75%` Tối đa)** và quy tắc **Single Lifesaving Trigger** tại Server:

| STT Bộ | Tên Bộ Giáp / Bảo Hộ | Danh Sách Item IDs (`arcanaworld:`) & Số Thứ Tự Catalog | Tier | Chỉ Số Giáp & Độ Bền | Hiệu Ứng Đặc Thù & Giới Hạn Cân Bằng (`STARTING_VALUE`) |
| :-: | :--- | :--- | :-: | :---: | :--- |
| **01** | **Bộ Giáp Hỗn Mang Nguyên Thủy**<br>*(Chaos Core Exosuit)* | • `chaos_helmet` (141)<br>• `chaos_chestplate` (142)<br>• `chaos_leggings` (143)<br>• `chaos_boots` (144) | **T6** | Tổng: `24 Armor`<br>`+8 Toughness`<br>`+5 KB Res` | • Giảm `25%` sát thương nguyên tố nhận vào (chịu trần `75%`).<br>• **Full-Set Bonus:** Khi HP `< 20%`, tạo màng chắn hư vô giảm `35%` sát thương trong `3.0s` (`ICD: 90s`; không kích hoạt trùng tick với `last_stand`). |
| **02** | **Bộ Đồ Chống Ô Nhiễm Sinh Học Cấp 4**<br>*(Level-4 Biohazard Suit)* | • `hazmat_mask` (140)<br>• `biohazard_containment_suit` (101) | **T3** | `2 + 6 Armor`<br>Độ bền `500 / 650` | • Miễn nhiễm chướng khí hầm mỏ, bào tử độc môi trường và giảm `50%` thời gian dính độc axit; đánh đổi `-8%` tốc độ di chuyển. |
| **03** | **Bộ Dạ Hành Hắc Ảnh The Veil**<br>*(Veil Shadow Set)* | • `faceless_shadow_mask` (094)<br>• `veil_shadow_trenchcoat` (096)<br>• `night_stalker_cowl` (150) | **T3** | `2 + 5 + 2 Armor` | • Ẩn bảng tên (`Nametag`) khỏi máy quét an ninh; khi ở vùng tối (`Light Level < 7`), giảm `35%` tầm phát hiện của quái thường và cấp `Night Vision` trong hang tối. |
| **04** | **Áo Giáp Trụ Lũy Thổ Thạch**<br>*(Terran Heavy Bulwark)* | • `terran_heavy_bulwark_armor` (147) | **T4** | `10 Armor`<br>`+3 KB Res` | • Giảm `30%` sát thương vụ nổ và giảm `20%` sát thương vật lý trực diện, nhưng giảm `-10%` tốc độ chạy cơ bản. |
| **05** | **Xà Cạp Hỏa Thép Chống Nung**<br>*(Flame-forged Heavy Greaves)* | • `flame_guard_greaves` (146) | **T3** | `6 Armor` | • Miễn nhiễm sát thương khối Magma; giảm `40%` sát thương Lửa/Dung nham trong `10.0s` đầu khi tiếp xúc (`ICD: 30s`). |
| **06** | **Bộ Đồ Lặn Áp Suất Đáy Sâu**<br>*(Deep Dive Hydrophobic Suit)* | • `diving_rebreather_helmet` (121)<br>• `aquatic_scuba_wetsuit` (149) | **T3** | `2 + 4 Armor` | • Cung cấp `20 phút` dưỡng khí tuần hoàn (tự nạp lại khi lên cạn), tăng `+60%` tốc độ bơi dưới nước và chống cóng lạnh tại `Abyssal Ocean Trench`. |
| **07** | **Đôi Giày Phong Hành**<br>*(Gale Boots of Feather Fall)* | • `gale_boots` (139) | **T2** | `2 Armor`<br>Độ bền `800` | • Giảm `60%` sát thương rơi ngã và tăng `+12%` tốc độ chạy (chịu trần `Move Speed Cap +35%`). |
| **08** | **Đôi Giày Tiêu Âm Yên Lặng**<br>*(Silent Infrasound Boots)* | • `sound_dampening_boots` (148) | **T3** | `2 Armor` | • Triệt tiêu rung chấn bước chân (`Sculk Sensor / Warden` không phát hiện khi đi bộ/chạy thường). |
| **09** | **Áo Khoác Tác Chiến & Áo Choàng Quang Học** | • `hunter_tactical_vest` (145)<br>• `invisibility_cloaking_cloak` (152) | **T3 / T5**| `5 Armor` (Vest) | • `hunter_tactical_vest`: Giảm `15%` thời gian nạp đạn vũ khí tầm xa.<br>• `invisibility_cloaking_cloak`: Đứng yên `2.0s` ngoài giao tranh giúp ngụy trang quang học trước quái thường (hủy ngay khi di chuyển/nhận hoặc gây sát thương). |
| **10** | **Khung Trợ Lực Thủy Lực & Khiên Chống Bạo Động** | • `exoskeleton_power_rig` (151)<br>• `hunter_standard_riot_shield` (091) | **T4 / T2**| `+4 HP` / Chặn đạn | • `exoskeleton_power_rig`: Tăng `+15%` tốc độ đào mỏ, mở rộng `18 ô` chứa quặng và `+4 Max HP`.<br>• `hunter_standard_riot_shield`: Chặn đạn đạo tầm xa và giảm `50%` xung chấn nổ phía trước. |

---

## 4. DANH MỤC 17 CÔNG CỤ SINH TỒN & QUY TẮC DIỆN RỘNG (`IMP-009`)

### 4.1. Quy Tắc Bắt Buộc Cho Mọi Công Cụ Diện Rộng (Section 5.3 of `./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` — `LOCKED`)
1. **Giới hạn số block cứng mỗi lần thao tác:** Không công cụ nào xử lý quá **9 đến 27 blocks** trong một lần kích hoạt (riêng `botanical_axe` giới hạn tối đa `32 khối gỗ thân cây tự nhiên`).
2. **Kiểm tra quyền bảo vệ & Block Entity:** Tự động bỏ qua các khối thuộc vùng Claim của người khác, khối có `BlockEntity` (Rương, Lò, Máy móc, Spawner), khối Obsidian/Bedrock hoặc khối trong Dungeon đang khóa.
3. **Không tải Chunk mới & Không sửa `randomTickSpeed`:** Nếu vùng thao tác chạm ranh giới Chunk chưa load, hủy phần ngoài ranh giới ngay lập tức.

### 4.2. Bảng Đặc Tả 9 Công Cụ Gốc + 8 Công Cụ Mở Rộng (Tổng 17 Công Cụ)

| STT | Item ID (`arcanaworld:`) | Tên Công Cụ & Tier | Công Dụng Sinh Tồn Thực Tế | Giới Hạn Block, Chi Phí Độ Bền / Mana & Cooldown (`LOCKED`) |
| :-: | :--- | :--- | :--- | :--- |
| **01** | `ember_pickaxe` | **Cuốc Hỏa Tinh** (`T2` — Item 109) | Tự nung quặng đơn lẻ khi đào (bật/tắt `Shift+RClick`). | Chỉ tác động `1 block/lần đào`; tốn thêm `1 Durability` khi tự nung; không nhân đôi sản lượng vượt chuẩn Fortune. |
| **02** | `terran_shovel` | **Xẻng Thổ Hạch** (`T2` — Item 110) | Giữ `Shift` xúc `3×3` đất/cát; `RClick` đắp phẳng đất. | Tối đa `9 blocks/lần`; đắp đất tiêu thụ đúng số khối Đất/Đá cuội trong túi đồ; kiểm tra quyền Claim từng ô. |
| **03** | `botanical_axe` | **Rìu Mộc Tinh** (`T2` — Item 111) | Đốn hạ thân cây gỗ tự nhiên. | Giới hạn tối đa **`32 khối gỗ liên kết`** có lá tự nhiên; trừ độ bền tương ứng số gỗ bị chặt; không phá nhà gỗ của người chơi. |
| **04** | `bloom_shears` | **Kéo Tỉa Nở Hoa** (`T2` — Item 112) | Cắt tỉa lá/thảo dược và xén lông cừu. | Tối đa `9 khối lá/lần`; tốn độ bền theo số khối thực tế. |
| **05** | `abyssal_fishing_rod` | **Cần Câu Vực Sâu** (`T3` — Item 113) | Câu cá biến dị và `abyssal_pearl_cluster` ở biển sâu. | Tốn `2 Durability` khi kéo vật phẩm nặng; thời gian chờ chuẩn Vanilla. |
| **06** | `spatial_excavator_pickaxe` | **Cuốc Chim Không Gian** (`T4` — Item 114)| Tăng tầm với đào mỏ thêm `+3.0 blocks`. | Đào đơn mục tiêu (`1 block`), bắt buộc có Line of Sight (không đào xuyên tường kín). |
| **07** | `hydro_hoe_auto_irrigate` | **Cuốc Cày Tưới Ẩm** (`T2` — Item 117) | Xới đất nông nghiệp `3×3` và cấp ẩm ban đầu. | Tối đa `9 ô đất/lần` (`CD: 1.0s`); tốn `1 Durability / ô đất`. |
| **08** | `gale_tether_grappling_hook` | **Móc Bắn Dây Gió** (`T3` — Item 115) | Bắn dây móc kéo người lên vách đá tầm `20m`. | `Cooldown: 4.0s`; tốn `1 Durability/lần bắn`; hủy nếu dây vướng block khác. |
| **09** | `seismic_ore_locator_hammer` | **Búa Gõ Thăm Dò** (`T3` — Item 119) | Gõ vách đá phát hiện quặng nguyên tố gần đó. | Bán kính quét **`12 blocks`**, hiện viền `4.0s`, `Cooldown: 15.0s`, tốn `15 Mana` + `2 Durability`. |
| **10** | `ore_extractor` *(Mới)* | **Bộ Tách Quặng Tinh Khiết** (`T3` — Item 204)| Tách lấy lõi quặng nguyên tố từ khối đá mà giữ nguyên khối đá nền thành Cobblestone. | Tác động `1 block/lần`; tốn `3 Durability` và `10 Mana`; `Cooldown: 2.0s` (không tự đào cả mạch quặng). |
| **11** | `resonance_scanner` *(Mới)* | **Máy Quét Cộng Hưởng** (`T3` — Item 205)| Dò tìm mạch tinh thể địa mạch và hòm ẩn trong Dungeon. | Phạm vi hình nón `16 blocks`, `Cooldown: 12.0s`, tiêu hao `20 Mana`. |
| **12** | `construction_wand` *(Mới)* | **Trượng Xây Dựng** (`T2` — Item 206) | Đặt nối tiếp các khối xây dựng cùng loại theo hàng hoặc mặt phẳng. | Giới hạn cứng tối đa **`16 blocks/lần đặt`**; tiêu thụ đúng số block đặt thành công trong túi đồ + `1 Durability/4 blocks`; kiểm tra Claim. |
| **13** | `terrain_shaper` *(Mới)* | **Máy Tạo Địa Hình** (`T3` — Item 207) | San phẳng hoặc tạo bậc thang cầu thang `3×3` trong hầm mỏ. | Tối đa **`9 blocks/lần`**, `Cooldown: 3.0s`, tốn `25 Mana` + độ bền; không phá đá cứng hơn Deepslate hay khối bảo vệ. |
| **14** | `botanical_harvester` *(Mới)*| **Liềm Thu Hoạch** (`T2` — Item 208) | Thu hoạch và tự gieo lại hạt giống cho cây nông nghiệp đã chín. | Vùng quét **`3×3` (`9 ô cây`)**; **chỉ thu hoạch cây đã đạt `age == maxAge`**; tốn độ bền theo số cây thu hoạch. |
| **15** | `irrigation_controller` *(Mới)*| **Bộ Điều Khiển Tưới** (`T3` — Item 209) | Liên kết và bật/tắt tối đa 4 `magitech_sprinkler` trong nông trại. | Phạm vi liên kết `24 blocks`; không làm tăng tốc độ lớn vượt giới hạn của một Sprinkler đơn lẻ. |
| **16** | `rift_detector` *(Mới)* | **Máy Dò Vết Nứt** (`T3` — Item 210) | Xác định hướng và khoảng cách tới Cổng Vết Nứt gần nhất. | Bán kính dò tối đa `256 blocks`, `Cooldown: 20.0s`, tốn `25 Mana`. |
| **17** | `beast_restraint_tool` *(Mới)*| **Dụng Cụ Khống Chế Linh Thú** (`T3` — Item 211)| Tạo vòng từ trường làm dịu Linh Thú hoang dã để dễ quăng dây thuần hóa. | Chỉ có tác dụng khi Linh Thú đã dưới **`25% HP`**, giữ yên thêm `2.0s`, `Cooldown: 18.0s`. |

*(Ghi chú: 3 dụng cụ tiện ích phụ trợ thuộc Nhóm VIII của Catalog 216 vật phẩm gồm `portable_arcane_crafting_station` [116], `flame_cauterizing_lighter` [118] và `lumberjack_saw_mill_blade` [122] là vật phẩm tiện ích đơn lẻ không phá block diện rộng, được định nghĩa đầy đủ tại `./05_MATERIALS_AND_ITEM_CATALOG.md`).*

---

### 4.3. Bảng Quy Tắc An Toàn Kỹ Thuật Cho 17 Công Cụ Sinh Tồn (`Survival Tool Technical Safety & Interaction Matrix` — `LOCKED`)

Mọi thao tác phá/đặt/tách khối của 17 công cụ sinh tồn đều được xử lý qua `ArcanaToolActionManager` trên Server theo bảng quy tắc kỹ thuật dưới đây:

| Hạng Mục Kiểm Soát Kỹ Thuật | Quy Tắc Thực Thi Phía Server (`Server Validation Rules`) | Hành Vi Khi Gặp Ngoại Lệ / Lỗi (`Failure & Rollback Behavior`) |
| :--- | :--- | :--- |
| **1. Tương tác với `Fortune` & `Silk Touch`** | • **`ember_pickaxe` / `auto_smelting`:** Chỉ tự nung các khối nằm trong tag `#arcanaworld:auto_smeltable_ores`. Nếu công cụ có `Fortune I–III`, áp dụng bảng nhân sản lượng chuẩn Vanilla cho quặng thô trước khi chuyển thành thỏi (`1:1`). **Nếu công cụ có `Silk Touch`:** chế độ tự nung tự động tắt để trả về khối quặng nguyên vẹn (chống exploit đặt ra đào lại vô hạn).<br>• **`ore_extractor` (Item 204):** Thu hồi `100%` nguyên liệu quặng chuẩn + giữ lại khối `minecraft:cobblestone` / `cobbled_deepslate` tại vị trí đó. **Không áp dụng `Silk Touch`** (tránh tạo cả khối quặng lẫn đá) và chỉ tính `Fortune` tối đa 1 lần. | Nếu khối quặng đã được đặt bởi người chơi (`PLACED_BY_PLAYER` tag trên chunk đối với khối nguyên khối), `ore_extractor` và `Harvesting` không áp dụng bonus sản lượng thêm. |
| **2. Danh sách đen các Block cấm tác động (`Hard Block Blacklist`)** | Mọi công cụ diện rộng (`terran_shovel`, `botanical_axe`, `terrain_shaper`, `construction_wand`, `ore_extractor`) bị **cấm tuyệt đối** tác động lên:<br>• Khối bất khả xâm phạm: `minecraft:bedrock`, `minecraft:barrier`, `minecraft:command_block`, `minecraft:structure_block`, `minecraft:jigsaw`, `minecraft:end_portal_frame`, `minecraft:reinforced_deepslate`.<br>• Khối Dungeon & Spawner: `minecraft:spawner`, `minecraft:trial_spawner`, `minecraft:vault`, và mọi khối trong tag `#arcanaworld:dungeon_protected` hoặc trong phiên đấu `rift_arena` đang hoạt động.<br>• Khối có `BlockEntity`: Toàn bộ Rương, Thùng, Shulker Box, Lò, Hoppers, và 19 Máy móc/Khối chức năng của Arcana World.<br>• Khối độ cứng cao (`Hardness > 30.0`): `minecraft:obsidian`, `minecraft:crying_obsidian`, `minecraft:ancient_debris`, `arcanaworld:terran_ore`, `arcanaworld:deepslate_terran_ore` (chỉ được đào đơn mục tiêu `1×1`). | Bỏ qua (`Skip`) khối nằm trong danh sách đen mà không làm hủy các khối đất/đá hợp lệ bên cạnh trong cùng nhát xúc `3×3`. |
| **3. Kiểm tra Quyền Bảo Vệ (`Claim / Protection`) & Ranh giới Chunk (`Chunk Boundary`)** | Trước khi phá hoặc đặt khối tại mỗi tọa độ `BlockPos` $p_i$ trong tập $S = \{p_1, \dots, p_n\}$:<br>1. Kiểm tra `ServerLevel.isLoaded(p_i)` và trạng thái Chunk phải đạt `ChunkStatus.FULL` (trong phạm vi Simulation Distance). **Tuyệt đối không gọi `getChunk(x, z, true)` làm ép tải Chunk mới.**<br>2. Gọi sự kiện chuẩn Fabric `PlayerBlockBreakEvents.BEFORE` (hoặc `UseBlockCallback` khi đặt block bằng `construction_wand`) cho từng ô $p_i$ với đúng `ServerPlayer` thực thi. | • Nếu $p_i$ nằm ngoài Chunk đã tải hoặc bị plugin/mod Claim từ chối quyền: loại bỏ $p_i$ khỏi danh sách thực thi.<br>• Nếu chính khối tâm $p_0$ bị từ chối quyền: **hủy toàn bộ thao tác (`Atomic Abort`)**, không trừ Mana và không trừ độ bền. |
| **4. Công thức trừ Độ bền & Tài nguyên Thực tế (`Per-Block Durability & Item Deduction`)** | • Công cụ diện rộng **không tính 1 điểm độ bền cho cả 9–32 blocks**. Độ bền bị trừ theo số block thực tế bị phá/đặt thành công $K_{\text{actual}}$:<br>$$\Delta \text{Durability} = \sum_{i=1}^{K_{\text{actual}}} \text{Cost}_i \times \mathbb{I}(\text{Roll}_i > P_{\text{preserve}})$$<br>• Với `construction_wand` (Item 206) và `terran_shovel` (chế độ đắp đất): Server đếm số lượng block thực có trong Inventory trước, trừ nguyên tử đúng $K_{\text{actual}}$ block trong Inventory cùng lúc với việc đặt block ra thế giới. | • Nếu công cụ chỉ còn đủ độ bền cho $m < K$ khối (trước khi chạm mốc `1 Durability`): vòng lặp dừng ngay sau khi xử lý xong khối thứ $m$.<br>• Nếu thao tác bị gián đoạn giữa tick do lỗi mạng/đổi chiều không gian: chỉ trừ đúng số block đã thực sự thay đổi trên `ServerLevel`. |

---

## 5. HỆ THỐNG ENCHANT HYBRID: VANILLA + 38 MAGITECH INFUSIONS (`IMP-010`..`IMP-012`)

### 5.1. Nguyên Tắc Hybrid Enchanting & Xử Lý `Unbreakable` (`LOCKED`)
1. **Bảo toàn 100% Enchant Vanilla (`IMP-010`):** Bàn Enchanting Table, Sách Enchant và Đe Vanilla vẫn hoạt động bình thường cho các phù phép gốc của Minecraft.
2. **Magitech Infusion (`induction_smelter` + `magitech_anvil` + `alchemical_centrifuge`):** Cung cấp **38 Enchant độc quyền chia làm 7 Nhóm** lưu trong Data Component `arcanaworld:arcana_infusions` (Tối đa **1 khe** cho đồ T1–T2, **2 khe** cho đồ T3–T4, **3 khe** cho đồ T5–T6).
3. **Không chồng hiệu ứng trùng lặp:** Nếu một vũ khí đã có `minecraft:sharpness` của Vanilla thì không thể khảm thêm `arcanaworld:arcane_sharpness` (Mutually Exclusive).
4. **Thay thế `100% Unbreakable` bằng `Eternal Temper / Durability Preservation` (`IMP-012` — `LOCKED`):**
   - Khảm `synthetic_dragon_leather` không làm trang bị bất tử độ bền 100%. Thay vào đó, nó cấp **`Eternal Temper`** giúp giảm **`60%` xác suất mất độ bền** (tổng kết hợp với `minecraft:unbreaking` bị cắt trần cứng ở **`75%`**). Khi độ bền về `1`, trang bị chuyển sang trạng thái *Sứt Mẻ (Damaged)* cần được sửa chữa thay vì biến mất vĩnh viễn!

### 5.2. Ma Trận Tương Thích 7 Nhóm Enchant (Compatibility Matrix — Section 6.4 of `./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`)

| Nhóm Enchant (7 Groups) | Melee Weapon | Armor | Survival Tool | Spell Catalyst (`arcane_focus`/Staff) | Ranged Weapon (Bow/Crossbow/Gun) |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **A. Offensive (5)** | **Có** | Không | Không | Có giới hạn (`Critical Focus`) | Có giới hạn (`Armor Breaker`, `Executioner`) |
| **B. Elemental (8)** | **Có** | Có giới hạn (Phản ứng nhẹ) | Có giới hạn (`Ignis`, `Terran`) | **Có** | **Có** |
| **C. Defensive (5)** | Không | **Có** | Không | Có giới hạn (`Impact Absorption`) | Không |
| **D. Mobility (5)** | Có giới hạn (`Swiftslash`) | **Có** (Giày/Quần) | Có giới hạn (`Phase Grip`) | Có giới hạn (`Momentum`) | Không |
| **E. Utility (5)** | Không | Có giới hạn (`Magnetic`, `Eternal Temper`) | **Có** | **Có** (`Eternal Temper`) | Có giới hạn (`Eternal Temper`) |
| **F. Ranged & Projectile (5)**| Không | Không | Không | Không | **Có** |
| **G. Specialized (5)** | Có giới hạn (`Rift Hunter`, `Mana Conduit`) | Có giới hạn (`Rift Hunter`, `Beast Tamer`) | **Có** (`Magitech Affinity`) | **Có** (`Mana Efficiency`, `Mana Conduit`) | Có giới hạn (`Rift Hunter`) |

### 5.3. Danh Mục 38 Enchant Magitech Infusion Theo 7 Nhóm (Section 6.3 of `./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`)

| Nhóm | Enchant ID (`arcanaworld:`) | Tên Enchant & Slot Cost | Phụ Gia Rèn (`Catalyst Item ID`) | Hiệu Ứng Chuẩn (`STARTING_VALUE`) | Mutually Exclusive & Giới Hạn Trần (`FINAL`) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **A1** | `arcane_sharpness` | **Arcane Sharpness** (`1 Slot`) | `flame_forged_ingot` (023) | Tăng `+12%` sát thương vật lý cơ bản. | Loại trừ `minecraft:sharpness`, `smite`, `bane_of_arthropods`, `executioner`. |
| **A2** | `armor_breaker` | **Armor Breaker** (`1 Slot`) | `trial_heavy_ingot` (027) | Tăng `+12%` hiệu quả xuyên giáp vật lý. | Tuân thủ `Armor Pen Cap 40%`. |
| **A3** | `executioner` | **Executioner** (`1 Slot`) | `raw_umbral_iron` (013) | Tăng `+20%` sát thương lên mục tiêu có `< 30% HP`. | Loại trừ `arcane_sharpness`, `minecraft:sharpness`. |
| **A4** | `critical_focus` | **Critical Focus** (`1 Slot`) | `radiant_sunstone_shard` (018) | Tăng `+15%` sát thương đòn nhảy chém chí mạng / bắn chuẩn. | Không vượt trần Crit Multiplier `1.75x`. |
| **A5** | `combo_resonance` | **Combo Resonance** (`1 Slot`)| `resonance_microchip` (030) | Mỗi đòn trúng liên tiếp tăng `+4%` dmg (tối đa `+16%`), reset sau `2.0s`. | Chỉ dùng cho vũ khí `Fast Combo`. |
| **B1** | `ignis_infusion` | **Ignis Infusion** (`1 Slot`) | `rune_fire_infusion` (186) / `raw_ember` (007) | Tăng `+12%` sát thương kỹ năng Hỏa; đòn đánh gắn Burn nhẹ. | Loại trừ các `*_infusion` nguyên tố khác và `minecraft:fire_aspect`. |
| **B2** | `tidal_infusion` | **Tidal Infusion** (`1 Slot`) | `abyssal_pearl_cluster` (017) | Tăng `+12%` sát thương Thủy; đòn thứ 4 gắn `Wet` `3.0s` (`ICD: 6s`). | Loại trừ các `*_infusion` nguyên tố khác. |
| **B3** | `terran_infusion` | **Terran Infusion** (`1 Slot`)| `rune_terran_ward` (187) / `raw_terran` (009) | Tăng `+12%` sát thương Thổ và tăng nhẹ lực Stagger. | Loại trừ các `*_infusion` nguyên tố khác. |
| **B4** | `gale_infusion` | **Gale Infusion** (`1 Slot`) | `rune_gale_swiftness` (188) / `raw_gale_quartz` (011)| Tăng `+12%` sát thương Phong và `+5%` tốc chạy khi cầm. | Loại trừ `*_infusion` khác; tuân thủ `Move Speed Cap +35%`. |
| **B5** | `storm_infusion` | **Storm Infusion** (`1 Slot`) | `raw_storm_crystal` (012) | Tăng `+12%` sát thương Lôi; đòn đánh có `20%` giật `4.0 Dmg` (`ICD: 4s`).| Loại trừ `*_infusion` khác; không tăng tốc độ tích Voltage nội tại. |
| **B6** | `cryo_infusion` | **Cryo Infusion** (`1 Slot`) | `glacium_ice_crystal` (020) | Tăng `+12%` sát thương Băng; làm chậm `15%` trong `1.5s`. | Loại trừ `*_infusion` khác; tuân thủ Boss Diminishing CC. |
| **B7** | `umbral_infusion` | **Umbral Infusion** (`1 Slot`)| `raw_umbral_iron` (013) | Tăng `+12%` sát thương Ám; tăng `+8%` dmg trong bóng tối. | Loại trừ `*_infusion` khác; không tạo tàng hình hoàn toàn. |
| **B8** | `radiant_infusion` | **Radiant Infusion** (`1 Slot`)| `radiant_sunstone_shard` (018) | Tăng `+12%` sát thương Quang và `+15%` sát thương lên Undead. | Loại trừ `*_infusion` khác và `minecraft:smite`; không giảm ICD của `light_last_bastion`. |
| **C1** | `bulwark` | **Bulwark** (`1 Slot`) | `terran_dense_plate` (025) | Tăng `+1.5 Armor` và giảm `5%` sát thương vật lý nhận vào. | Loại trừ `minecraft:protection`; chịu `Resistance Cap 75%`.|
| **C2** | `blast_dampener` | **Blast Dampener** (`1 Slot`) | `mutated_resin_polymer` (033) | Giảm `20%` sát thương từ các vụ nổ. | Loại trừ `minecraft:blast_protection`. |
| **C3** | `elemental_ward` | **Elemental Ward** (`1 Slot`) | `anti_magnetic_mesh` (040) | Giảm `20%` sát thương từ **1 nguyên tố đã chọn khi rèn**. | Loại trừ `minecraft:fire_protection`; không kháng tất cả nguyên tố cùng lúc. |
| **C4** | `impact_absorption` | **Impact Absorption** (`1 Slot`)| `hydraulic_piston_arm` (029) | Giảm `25%` sát thương từ 1 đòn đánh nặng `>= 15 Dmg` (`ICD: 12.0s`). | Có ICD `12.0s`, không chồng nhiều mảnh giáp. |
| **C5** | `last_stand` | **Last Stand** (`2 Slots`) | `stabilized_energy_core` (028) | Sau sát thương: HP từ `>=20%` xuống `<20% Max HP` và vẫn sống → shield `15% Max HP`, `4.0s`, ICD `180s`. | **OAD-R2-02:** Không cứu chí tử/giữ1HP; typed component trên giáp; không stack/refresh trong ICD; ICD giữ qua unequip/dimension/reconnect/restart. |
| **D1** | `swiftslash` | **Swiftslash** (`1 Slot`) | `gale_copper_ingot` (024) | Tăng `+12%` tốc độ đánh trong `3.0s` sau khi lướt hoặc hạ 1 mục tiêu. | Tuân thủ `Attack Speed Cap +40%`. |
| **D2** | `windstep` | **Windstep** (`1 Slot` — Giày)| `rune_gale_swiftness` (188) | Tăng `+8%` tốc độ di chuyển cơ bản. | Tuân thủ `Move Speed Cap +35%`. |
| **D3** | `featherfall_arcana`| **Featherfall** (`1 Slot` — Giày)| `raw_gale_quartz` (011) | Giảm `25%` sát thương rơi ngã. | Loại trừ `minecraft:feather_falling`. |
| **D4** | `phase_grip` | **Phase Grip** (`1 Slot`) | `spatial_crystal_shard` (014) | Không bị trượt trên băng và di chuyển nhanh hơn `25%` trên bùn/cát linh hồn.| Loại trừ `minecraft:soul_speed`; không đi xuyên qua block. |
| **D5** | `momentum` | **Momentum** (`1 Slot`) | `superconductor_ribbon` (038) | Chạy liên tục `3.0s` giúp đòn đánh/kỹ năng đầu tiên tăng `+10%` dmg. | Reset ngay khi đứng yên hoặc bị khống chế. |
| **E1** | `magnetic_pull` | **Magnetic Pull** (`1 Slot`) | `magnetic_lodestone_core` (021)| Hút vật phẩm rơi từ khối vừa đào trong bán kính `4.5 blocks`. | Không hút vật phẩm trong vùng cấm/Claim người khác. |
| **E2** | `auto_smelting` | **Auto Smelting** (`1 Slot`) | `soul_cinder_coal` (019) | Tự động nung quặng/cát/đất sét hợp lệ khi đào. | Loại trừ `minecraft:silk_touch`; không nhân đôi sản lượng; tốn thêm `1 Durability`. |
| **E3** | `ore_sense` | **Ore Sense** (`1 Slot` — Nón/Cuốc)| `resonance_microchip` (030) | Khi đào đá có `20%` phát xung báo nếu có quặng quý trong bán kính `5m` (`ICD: 10s`).| Không nhìn xuyên toàn bộ hầm ngục. |
| **E4** | `eternal_temper` | **Eternal Temper** (`2 Slots`)| `synthetic_dragon_leather` (037)| **`IMP-012`:** Giảm `60%` tỉ lệ mất độ bền; giữ lại vật phẩm ở `1 Durability` khi hỏng. | Phụ gia: `synthetic_dragon_leather`. Trần giảm hao mòn tối đa `75%`. |
| **E5** | `harvesting` | **Harvesting** (`1 Slot`) | `raw_verdant` (010) | Tăng `+25%` sản lượng hạt giống/thảo dược khi thu hoạch cây đã chín. | Không thu hoạch cây chưa trưởng thành. |
| **F1** | `piercing_arcana` | **Piercing** (`1 Slot`) | `tungsten_carbide_rod` (034) | Đạn/mũi tên xuyên thêm `+1` mục tiêu (sát thương mục tiêu 2 bằng `70%`). | Loại trừ `minecraft:piercing`, `ricochet` và `explosive_payload`. |
| **F2** | `ballistic_stability`| **Ballistic Stability** (`1 Slot`)| `gale_copper_ingot` (024) | Giảm `40%` độ rơi của đường đạn và giảm độ lệch khi di chuyển bắn. | Không biến đạn thành tự dẫn đường (Auto-hit). |
| **F3** | `quick_reload` | **Quick Reload** (`1 Slot`) | `hydraulic_piston_arm` (029) | Giảm `25%` thời gian nạp đạn của Nỏ và Súng Magitech. | Loại trừ `minecraft:quick_charge`. |
| **F4** | `ricochet` | **Ricochet** (`1 Slot`) | `spatial_crystal_shard` (014) | Đạn trúng mục tiêu có thể nảy sang `1` mục tiêu thứ hai trong `4.0m` (`50%` dmg).| Loại trừ `piercing_arcana`. |
| **F5** | `explosive_payload` | **Explosive Payload** (`2 Slots`)| `flame_forged_ingot` (023) | Đạn trúng đích tạo vụ nổ nhỏ bán kính `2.0m` gây thêm `5.0 Dmg` (`ICD: 4.0s`). | Loại trừ `piercing_arcana`. **Không phá hủy block công trình.** |
| **G1** | `mana_efficiency` | **Mana Efficiency** (`1 Slot`)| `raw_aquamarine` (008) | Giảm `8%` Mana Cost của kỹ năng ma pháp. | Chịu **`Global Mana Cost Reduction Cap 40%`**. |
| **G2** | `mana_conduit` | **Mana Conduit** (`1 Slot`) | `arcane_conductive_wire` (031) | Đòn đánh trúng kẻ địch hồi `3.0 Mana` (`ICD: 3.0s`, tối đa `45 Mana/phút`).| Không kích hoạt trên `spirit_training_dummy`. |
| **G3** | `rift_hunter` | **Rift Hunter** (`1 Slot`) | `chaos_fleck_dust` (022) | Tăng `+15%` sát thương lên quái vật sinh ra từ Cổng Vết Nứt. | Không tăng sát thương lên quái thường hoặc PvP. |
| **G4** | `beast_tamer` | **Beast Tamer** (`1 Slot`) | `biological_matrix_gel` (039) | Tăng `+20%` tốc độ thuần hóa và tăng `+15%` hiệu quả thức ăn cho Linh Thú. | Không bỏ qua điều kiện máu `< 25% HP` khi bắt Linh Thú. |
| **G5** | `magitech_affinity` | **Magitech Affinity** (`1 Slot`)| `resonance_microchip` (030) | Cầm công cụ giúp thao tác sửa chữa/bảo trì máy móc giảm `25%` chi phí linh kiện. | Không làm tăng công suất máy vô hạn. |

---

### 5.4. Schema Máy Đọc Được Cho 38 Enchant Magitech & Quy Tắc Tương Thích Vanilla / Migration (`Machine-Readable Enchant Schema & Legacy Migration` — `LOCKED`)

#### A. Cấu Trúc JSON `EnchantDefinition` (`src/main/resources/data/arcanaworld/arcana_infusions/<id>.json`)
Mọi Enchant Magitech đều được nạp qua Data-Driven Registry và kiểm tra tĩnh (`STATIC_VALIDATED`) theo Schema chuẩn sau:

```json
{
  "id": "arcanaworld:eternal_temper",
  "group": "UTILITY",
  "slot_cost": 2,
  "max_level": 1,
  "min_equipment_tier": 3,
  "catalyst_item": "arcanaworld:synthetic_dragon_leather",
  "catalyst_count": 1,
  "forging_temp_min_c": 1200,
  "forging_temp_max_c": 1500,
  "qte_strikes_required": 4,
  "valid_item_tags": [
    "#arcanaworld:enchantable/melee_weapon",
    "#arcanaworld:enchantable/ranged_weapon",
    "#arcanaworld:enchantable/armor",
    "#arcanaworld:enchantable/survival_tool",
    "#arcanaworld:enchantable/spell_catalyst"
  ],
  "excluded_item_tags": [],
  "mutually_exclusive_enchants": [],
  "modifiers": [
    {
      "stat": "arcanaworld:durability_preservation",
      "operation": "MULTIPLY_INVERSE",
      "value": 0.60,
      "global_cap_id": "arcanaworld:cap_durability_preservation_075",
      "prevent_break_at_one_durability": true
    }
  ],
  "removal_solvent_cost": 1,
  "parameter_status": "FINAL"
}
```

#### B. Quy Tắc Tương Thích Với Enchant Vanilla & Di Trú Trang Bị Cũ (`Vanilla Compatibility & Save Migration Rules`)
1. **Tách Biệt Component Lưu Trữ:**
   - Các phù phép Vanilla được giữ nguyên trong `minecraft:enchantments` (`ItemEnchantmentsComponent`).
   - Các phụ gia Magitech được lưu độc lập trong `arcanaworld:arcana_infusions` (`ArcanaInfusionsComponent`, chứa danh sách `InfusionEntry(id, level, selectedElement)` và `totalSlotsUsed`).
2. **Kiểm Tra Loại Trừ Hai Chiều (`Bi-Directional Mutual Exclusion Check`):**
   - Khi người chơi đặt trang bị vào **Bàn Enchanting / Đe Vanilla**: Mixin phía Server chặn không cho ép sách Vanilla nằm trong `mutually_exclusive_enchants` của các Infusion đã có trên món đồ (ví dụ: món đồ đã có `arcanaworld:arcane_sharpness` sẽ từ chối sách `minecraft:sharpness`).
   - Khi người chơi đặt trang bị vào **`magitech_anvil`**: Server đọc `minecraft:enchantments` hiện có; nếu phát hiện phù phép Vanilla xung đột (như đã có `minecraft:silk_touch` mà muốn khảm `arcanaworld:auto_smelting`), đe báo đèn LED đỏ và khóa nút rèn.
3. **Bảo Toàn Tài Sản Khi Cập Nhật Mod / Save Cũ (`Non-Destructive Legacy Item Migration`):**
   - Đối với thế giới được tạo trước khi cài mod hoặc nâng cấp từ phiên bản cũ (`v1.x` / `v2.0` lên `v2.2.0`):
     - **Tuyệt đối không xóa bất kỳ Enchant Vanilla hay vật phẩm nào của người chơi.**
     - Nếu một vật phẩm từ save cũ có đồng thời hai Enchant nay thuộc diện loại trừ nhau (ví dụ cả `minecraft:sharpness` lẫn `arcanaworld:arcane_sharpness`), Server **giữ nguyên dữ liệu của cả hai trên vật phẩm**, nhưng trong công thức tính sát thương chỉ lấy **hiệu ứng có giá trị cao hơn (`Highest-Value Override`)** và gắn nhãn Tooltip màu vàng: *"[Cảnh báo xung đột phù phép: Có thể tách hoàn trả phụ gia miễn phí tại Máy Ly Tâm Hóa Dược]"*.
     - Các trang bị từ save cũ mang cờ `Unbreakable` của bản thiết kế cũ được `ArcanaItemDataFixer` tự động chuyển đổi sang `arcanaworld:eternal_temper` (`60%` giữ độ bền, khóa sứt mẻ ở `1 Durability`) ngay khi tải túi đồ.

---

### 5.5. Đặc Tả Máy Trạng Thái & Giao Dịch Nguyên Tử Của `magitech_anvil` (`Magitech Anvil State Machine & Atomic Transaction Spec` — `LOCKED`)

Khối **Đe Cơ Khí Thủy Lực (`arcanaworld:magitech_anvil` — Item 047)** là trạm gia công 3D tương tác trực tiếp trên mặt đe (hoặc qua giao diện điều khiển QTE đồng bộ Server), vận hành theo quy tắc an toàn tuyệt đối sau:

#### A. Cấu Trúc Khe Chứa & Điều Kiện Đầu Vào (`Anvil Slots & Validation`)
- **`Slot 0 (Main Equipment Slot)`:** Chứa đúng `1` Vũ khí, Công cụ, Áo giáp hoặc Pháp khí hợp lệ. Để khảm Enchant mới hoặc nâng cấp Tier, trang bị phải vừa được nung trong `induction_smelter` đạt Data Component `arcanaworld:forging_heat` trong ngưỡng **`1200°C – 1500°C`** (nhiệt độ phôi giảm tự nhiên **`-15°C / giây`** khi cầm ngoài lò; sửa chữa độ bền thông thường không bắt buộc nung nóng).
- **`Slots 1..3 (Infusion Catalyst Slots)`:** Chứa từ `1` đến `3` Phụ gia khảm nạp (`Catalyst Item`) tương ứng với số khe trống còn lại của trang bị (T1–T2: `1 Slot`; T3–T4: `2 Slots`; T5–T6: `3 Slots`).
- **`Session Lock (UUID Owner Lock)`:** Ngay khi người chơi $P_1$ đặt trang bị lên mặt đe để bắt đầu phiên rèn, `MagitechAnvilBlockEntity` khóa phiên tương tác cho `ownerUuid = P_1.getUuid()` trong tối đa `30.0 giây` (hoặc đến khi lấy đồ ra). Người chơi $P_2$ đứng cạnh chỉ nhìn thấy hiệu ứng 3D trên mặt đe nhưng không thể rút trộm phôi hay gửi packet đập búa chèn vào.

#### B. Máy Trạng Thái 5 Bước & Quy Tắc Chống Mất Trang Bị Gốc (`Zero-Equipment-Loss Guarantee`)
1. **`EMPTY` $\rightarrow$ `STAGED`:** Người chơi đặt trang bị và phụ gia lên đe. Server kiểm tra `Compatibility Matrix`, `Slot Cost`, `Mutually Exclusive` và `forging_heat >= 1200°C`.
2. **`STAGED` $\rightarrow$ `QTE_ACTIVE`:** Người chơi cầm búa rèn bắt đầu nhịp đập (`3` nhát cho T1–T3, `4` nhát cho T4–T5, `5` nhát cho T6). Server sinh chuỗi cửa sổ thời gian hợp lệ (`Server Tick Windows`) và xác thực từng gói tin `AnvilHammerStrikeC2SPayload`.
3. **`QTE_ACTIVE` $\rightarrow$ `COMMITTED_SUCCESS` (Đập thành công):**
   - Khi đủ số nhát búa đạt chuẩn trước khi `forging_heat < 1000°C`, Server thực thi **giao dịch nguyên tử (`Atomic Commit`)** trong một tick duy nhất:
     1. Kiểm tra lại sự tồn tại của trang bị ở `Slot 0` và đủ số lượng phụ gia ở `Slots 1..3`.
     2. Trừ đúng số lượng phụ gia tại `Slots 1..3`.
     3. Ghi `InfusionEntry` mới vào `arcanaworld:arcana_infusions` của trang bị, đặt `forging_heat = 0°C` và phát hiệu ứng âm thanh/hạt tia lửa.
4. **`QTE_ACTIVE` $\rightarrow$ `ABORTED_FAILURE` (Đập trượt QTE quá 2 lần hoặc phôi nguội `< 1000°C`):**
   - **QUY TẮC BẢO VỆ TUYỆT ĐỐI (`LOCKED`):** Thất bại khi đập đe **TUYỆT ĐỐI KHÔNG BAO GIỜ XÓA VŨ KHÍ / TRANG BỊ GỐC** và không làm mất các Enchant đã có từ trước trên trang bị!
   - *Hình phạt thất bại hợp lý:* Phôi trang bị bị nguội hoàn toàn (`forging_heat` về `0°C` — phải đưa lại vào `induction_smelter` nung lại), giảm `5%` độ bền hiện tại của trang bị (không thấp hơn `1 Durability`), và chỉ tiêu hao **tối đa `1` phụ gia thông thường** (riêng phụ gia Boss cấp cao như `synthetic_dragon_leather` hoặc `ancient_mold_*` chỉ bị giảm `1` độ bền khuôn hoặc rơi trả lại mặt đe, không bị mất trắng).
5. **Xử Lý Mất Kết Nối, Chết, Đập Vỡ Đe Hoặc Unload Chunk Giữa Lúc Rèn (`Disconnect / Crash / Break Recovery`):**
   - Nếu người chơi mất kết nối (`Disconnect`), chết, đi xa quá `8.0 blocks` hoặc Chunk bị unload khi đe đang ở trạng thái `STAGED` hay `QTE_ACTIVE`: tiến trình QTE bị hủy an toàn (`Rollback`), toàn bộ trang bị gốc ở `Slot 0` và `100%` phụ gia chưa khóa ở `Slots 1..3` được giữ nguyên vẹn trong NBT của `MagitechAnvilBlockEntity` (hoặc trả thẳng vào túi đồ người chơi khi đăng nhập lại) — **không mất đồ và không nhân đôi vật phẩm**.

---

## 6. MA TRẬN KIỂM THỬ VŨ KHÍ, CÔNG CỤ & ENCHANT (`WPN-TEST-01` ĐẾN `WPN-TEST-08`)

Bảng dưới đây định nghĩa bộ kịch bản kiểm thử nghiệm thu bắt buộc cho toàn bộ nội dung trong File `04`:

| Mã Kiểm Thử | Kịch Bản & Điều Kiện Đầu Vào (`Preconditions & Action`) | Kết Quả Mong Đợi Phía Server (`Expected Server Behavior`) | Phân Loại Tầng Kiểm Chứng |
| :--- | :--- | :--- | :---: |
| **`WPN-TEST-01`** | **Kiểm tra 10 Archetypes & Đổi vũ khí giữa lúc Tụ lực / Kỹ năng (`Weapon Swap Interrupt`):** Người chơi đang giữ chuột phải tụ lực `chaos_reaper_greatsword` (`0.5s/1.0s`), thu kiếm `spatial_severance_katana` hoặc đang ném `gale_chakram` thì bấm phím số đổi sang ô Hotbar khác. | Server hủy ngay trạng thái tụ lực/thu kiếm ở tick đổi ô; không sinh ra nhát chém hay sát thương sau khi đã đổi vũ khí. Nếu đổi sang một vũ khí Tier 5/6 khác, bộ đếm `WeaponSkillSlotCooldown` chung vẫn giữ nguyên, không cho phép xả chiêu vũ khí liên hoàn qua việc đổi ô Hotbar. | `GAME_TEST` / `MULTIPLAYER_TEST` |
| **`WPN-TEST-02`** | **Kiểm tra điều kiện mở khóa Slot Kỹ Năng Vũ Khí ở Core Realm C4:** Nhân vật ở Core Realm Cấp 3 cầm `flamebound_sword` (`T5`) chém đủ 3 nhát trúng đích và bấm kích hoạt *Việt Hỏa Song Trảm*. Sau đó nâng lên Core Realm Cấp 4 và thử lại. | Ở Core Realm Cấp 3: đòn đánh thường hoạt động bình thường nhưng kỹ năng chủ động *Việt Hỏa Song Trảm* bị chặn với thông báo yêu cầu Core Realm Cấp 4 (Dựng Vực). Ở Core Realm Cấp 4: kích hoạt thành công, trừ đúng `45 Mana` và đặt Cooldown `16s` tách biệt với 4 Active Skills của hệ ma pháp. | `GAME_TEST` |
| **`WPN-TEST-03`** | **Kiểm tra `eternal_temper`, Trần `75%` & Trạng thái `Damaged (1 Durability)` (`IMP-012`):** Trang bị có `minecraft:unbreaking III` + `arcanaworld:eternal_temper` (`60%`) thực hiện 1.000 lần đánh/đào liên tục cho đến khi độ bền giảm về `1`. | Tổng tỉ lệ giữ độ bền thực nghiệm hội tụ quanh mức trần `75%` (vẫn mất khoảng `250 Durability` sau 1.000 lần dùng). Khi chạm mốc `1 Durability`, trang bị **không bị vỡ mất** mà chuyển sang trạng thái `Sứt Mẻ (BROKEN_STATE)`, giảm `75%` sát thương/tốc độ đào và tắt hiệu ứng Enchant cho đến khi được sửa bằng nguyên liệu đúng Tier. | `STATIC_CHECK` / `GAME_TEST` |
| **`WPN-TEST-04`** | **Kiểm tra Công cụ diện rộng trên Ranh giới Chunk & Vùng Claim (`IMP-009`):** Dùng `terran_shovel` (`3×3`), `botanical_axe` (`32 gỗ`) và `construction_wand` (`16 blocks`) tại vị trí có 4 ô nằm trong vùng Claim của người chơi khác, 2 ô là Rương/Spawner và 3 ô nằm ở Chunk chưa tải. | Công cụ tự động bỏ qua 4 ô trong vùng Claim, bỏ qua 2 ô có `BlockEntity`/Spawner và bỏ qua 3 ô ở Chunk chưa tải (không làm load chunk mới). Chỉ phá/đặt các ô hợp lệ còn lại và trừ độ bền/vật tư đúng bằng số ô thực tế đã xử lý. | `MULTIPLAYER_TEST` |
| **`WPN-TEST-05`** | **Kiểm tra tương tác `ember_pickaxe` / `auto_smelting` với `Fortune` & `Silk Touch`:** Đào `ember_ore` và `iron_ore` bằng `ember_pickaxe` khi có: (a) `Fortune III`, (b) `Silk Touch`, và (c) Đào lại khối quặng do chính người chơi vừa đặt ra. | (a) `Fortune III` nhân số lượng quặng thô chuẩn rồi nung thành thỏi tương ứng, trừ `2 Durability`. (b) Khi có `Silk Touch`, chế độ tự nung bị khóa để trả về khối quặng nguyên vẹn, chống vòng lặp đặt-đào nhân đôi thỏi. | `GAME_TEST` |
| **`WPN-TEST-06`** | **Kiểm tra Ma trận tương thích & Loại trừ Enchant Hybrid (`IMP-010`, `IMP-011`):** Thử khảm `arcanaworld:arcane_sharpness` lên thanh kiếm đã có `minecraft:sharpness V`, hoặc khảm 2 nguyên tố `ignis_infusion` + `cryo_infusion` lên cùng một vũ khí, hoặc khảm quá số Slot tối đa của Tier. | Cả Đe Vanilla lẫn `magitech_anvil` đều từ chối giao dịch vi phạm `mutually_exclusive_enchants`, `valid_item_tags` hoặc vượt quá giới hạn Slot (`1/2/3 Slots`). Đối với vật phẩm cũ từ save trước khi cập nhật có sẵn cả hai, Server giữ nguyên NBT nhưng chỉ kích hoạt 1 hiệu ứng cao nhất. | `STATIC_CHECK` / `GAME_TEST` |
| **`WPN-TEST-07`** | **Kiểm tra Trần Cứng Toàn Cục (`Global Combat Caps`) khi chồng mọi nguồn Buff:** Mặc đủ giáp/vũ khí/phụ kiện có `armor_breaker` + Stance Kim (`Piercing`) + Kỹ năng giảm giáp; hoặc chồng `mana_efficiency` + Mastery Lv 1000 + `tranquil_water_pendant` + `gathering_qi_beacon`. | Server cắt cứng `Effective Armor Penetration` ở đúng `40%`, `Global Mana Cost Reduction` ở đúng `40%`, `Damage Resistance` ở `75%` và `CDR` ở `35%`. Không có trường hợp nào vượt trần. | `STATIC_CHECK` / `GAME_TEST` |
| **`WPN-TEST-08`** | **Kiểm tra Giao dịch Nguyên tử & An toàn Thất bại trên `magitech_anvil`:** (a) Đập trượt QTE 3 nhát liên tiếp trên `chaos_reaper_greatsword` đang khảm `synthetic_dragon_leather`; (b) Rút dây mạng / đóng đột ngột client ở nhát búa thứ `3/4`; (c) Hai người chơi cùng click lấy phôi trên đe trong cùng 1 tick. | (a) Khi thất bại QTE, `chaos_reaper_greatsword` **tuyệt đối không bị mất**, chỉ nguội về `0°C`. (b) Khi mất kết nối giữa chừng, phôi và phụ gia được bảo toàn nguyên vẹn. (c) Nhờ khóa `Session Lock` và xử lý nguyên tử, chỉ 1 người nhận được vật phẩm, chống 100% lỗi nhân đôi (`Dupe`). | `MULTIPLAYER_TEST` |

---

## 7. LIÊN KẾT PHỤ THUỘC CHÉO (CROSS-DOCUMENT DEPENDENCIES)

- **Quy tắc cải tiến bắt buộc (`IMP-007`..`IMP-012`):** Tham chiếu `./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`.
- **Global Mana Cost Reduction Cap `40%` & Tiến trình Core Realm (Mở Slot Vũ Khí ở C4):** Tham chiếu `./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md`.
- **Tương tác giữa Vũ khí, Spell Catalyst và 17 Hệ Ma Pháp:** Tham chiếu `./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md`.
- **Nguyên liệu chế tạo, Độ bền, Sửa chữa & Ma trận phụ thuộc 14 cột (216 Vật phẩm):** Tham chiếu `./05_MATERIALS_AND_ITEM_CATALOG.md`.
- **Lò Luyện Cảm Ứng, Đe Thủy Lực QTE & Máy Ly Tâm tháo gỡ Enchant:** Tham chiếu `./06_BLOCKS_AND_MAGITECH_MACHINES.md`.

---

## 8. NHẬT KÝ THAY ĐỔI (CHANGE LOG)
- **v2.1.0:** Sửa triệt để con số 16 vs 19 vũ khí và mở rộng thành **28 vũ khí thuộc 10 Archetypes** (`IMP-007`, `IMP-008`); mở rộng công cụ sinh tồn thành **17 công cụ** có giới hạn block/claim (`IMP-009`); chuyển sang **Hybrid Enchanting** với **38 Enchant thuộc 7 Nhóm**, Ma trận tương thích và thay thế `Unbreakable` bằng `Eternal Temper` (`IMP-010`..`IMP-012`).
- **v2.2.0 (`IMPLEMENTATION READY BASELINE`):**
  - Tách bạch rõ 3 trạng thái tài liệu: `Design Status: LOCKED`, `Parameter Status: FINAL / STARTING_VALUE` và `Implementation Status: SPEC_READY`.
  - Bổ sung **Bảng Hồ Sơ Chiến Đấu Chuẩn Cho 10 Archetypes (`Archetype Combat Profile Matrix`)** với đầy đủ thông số tốc độ đánh, Reach, DPS mục tiêu 10s, Knockback, Recovery/Endlag, chi phí tài nguyên và đánh giá Đơn mục tiêu vs. Nhóm quái.
  - Thiết lập **Quy Tắc Phối Hợp Vũ Khí & 17 Hệ Ma Pháp (`Weapon-Magic Synergy & Separation Contract`)**, quy định rõ Slot Kỹ Năng Vũ Khí mở ở Core Realm C4, tách biệt Cooldown với phép thuật, chống xoay vòng vũ khí trên Hotbar và hủy kích hoạt ngay khi đổi vũ khí giữa chừng.
  - Bổ sung **Kinh Tế Độ Bền, Chi Phí Sửa Chữa & Material Sink Cuối Game** cho Tier 1–Tier 6, công thức trần giữ độ bền `75%` và trạng thái `Sứt Mẻ (Damaged — 1 Durability)` cùng bảng tổng hợp **10 Bộ Áo Giáp & Trang Bị Bảo Hộ**.
  - Bổ sung **Bảng Quy Tắc An Toàn Kỹ Thuật Cho 17 Công Cụ Sinh Tồn** (tương tác `Fortune`/`Silk Touch`, danh sách đen Block cấm phá, cơ chế hủy trên ranh giới Chunk/Claim và công thức trừ độ bền thực tế).
  - Bổ sung **Schema JSON `EnchantDefinition` máy đọc được**, quy tắc di trú trang bị Vanilla/save cũ không làm mất Enchant của người chơi, **Máy trạng thái 5 bước & Giao dịch nguyên tử của `magitech_anvil`** (đảm bảo không bao giờ mất vũ khí gốc khi đập QTE thất bại hoặc rớt mạng) và **Ma Trận Kiểm Thử `WPN-TEST-01`..`08`**.
## OAD-SPEAR-01 — Server-confirmed Anti-Charge (Owner approved, 2026-12-17)

arcana_spear deals +25% damage only on a successful hit during an active server-confirmed
CHARGE or POUNCE attack directed at the spear wielder. Running, ordinary jumping, knockback,
fleeing and charges directed at another player do not qualify. Mobs, Bosses and Spirit Beasts
share the server attack-intent capability. No stun, cancellation or extra effect is granted.

