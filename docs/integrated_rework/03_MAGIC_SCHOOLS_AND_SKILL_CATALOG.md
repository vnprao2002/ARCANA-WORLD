# ARCANA WORLD — ĐẶC TẢ HỆ THỐNG KỸ NĂNG, 4 KIẾN TRÚC NỘI TẠI & DANH MỤC 17 HỆ MA PHÁP (03_MAGIC_SCHOOLS_AND_SKILL_CATALOG)

> **OAD-R2-02 / Remake precedence — 2026-12-15:** Last Stand chỉ là shield sau nonfatal threshold crossing. Fatal chain: **Light → Phoenix → Vanilla Totem → Death**. Mô tả cũ có Last Stand trong chuỗi chí tử đã bị thay thế. Với remake, dùng TC-05 schema221/world mới và TC-04 protocol1; schema220/alias migration cũ chỉ là reference. Authority hiện hành: `docs/DEVELOPMENT_ROADMAP.md` và SSOT chuyên ngành; không khôi phục hợp đồng Remake đã xóa. Không coi báo cáo DOC/STATIC lịch sử là runtime acceptance.

## R1A — Owner Approved, 2026-12-15

Owner đã duyệt `OAD-R1A-01`..`08` trong `DESIGN_DECISION_LOG.md`; các quyết định này supersede những đoạn cũ trái nội dung tương ứng, kể cả đoạn đang mang nhãn LOCKED. Tham chiếu catalog bằng registry ID; số thứ tự chỉ phục vụ tra cứu. Đây là phê duyệt thiết kế/phạm vi, chưa phải runtime validation.

Phoenix30%/1bùa/ICDriêng900s; collar5blocks/15HPphút/nonstack; insurance500₳ (STARTING_VALUE), atomic once; dual-beastLv100/khác vai trò/1.35x; arenaALIVE/DOWNED/DEAD/OBSERVER với1revive3.5s/35%mana/40%HP; lifesaving3nguồn/200ticks grace/ICDriêng; LastStand shield riêng theo OAD-R2-02; taming2.5s/1.5s; phát triển world mới, giữ saves/aliases. Các policy phụ chưa duyệt vẫn TBD và không được mã hóa thành mặc định ẩn. Chi tiết và phạm vi chặn xem `docs/remake/TECHNICAL_CONTRACT.md` từ repository root.
**Phiên bản tài liệu:** 2.2.0 — Implementation Ready Baseline (Synchronized with `./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`)  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Trạng thái Thiết kế (Design Status):** `LOCKED`  
**Trạng thái Thông số (Parameter Status):** `FINAL` (cho các trần cứng, Cooldown Manual Stance `6.0s–8.0s`, ICD Phản ứng Nguyên tố `3.0s` & Giới hạn Entity/Target phía Server) · `STARTING_VALUE` (cho các thông số sát thương, thời lượng & bán kính khởi điểm) · `TBD` (cho phím mặc định `[TBD-02-04]`)  
**Trạng thái Triển khai (Implementation Status):** `SPEC_READY (DOC_VALIDATED / STATIC_VALIDATED — PENDING RUNTIME IMPLEMENTATION)`  
**Quy chuẩn cốt lõi:** 17 Hệ Ma Pháp · Mỗi hệ gồm **3 Kỹ Năng Thường + 1 Ultimate + 1 Nội Tại theo 4 Kiến Trúc (A / B / C / D)** (Tổng **68 Kỹ năng chủ động + 17 Nội tại**)

---

## 1. MỤC ĐÍCH & PHẠM VI TÀI LIỆU (DOCUMENT PURPOSE & SCOPE)

- **Mục đích:** Đây là **Nguồn Dữ Liệu Chính Thức (SSOT)** định nghĩa toàn bộ 17 Hệ Ma Pháp, 68 Kỹ Năng Chủ Động (51 kỹ năng thường + 17 Ultimate), **17 Nội Tại theo 4 Kiến Trúc Chuẩn (`IMP-001`..`IMP-004`)**, `SkillDefinition Schema` chuẩn hóa, Từ điển 8 Vai trò (`Role Dictionary`), công thức sát thương cân bằng theo vai trò không nhân hệ số Tier mặc định (`IMP-006`), hệ thống Mastery (`IMP-005`), Ma trận Tương tác Nguyên tố (`Elemental Reaction Matrix`), Bảng Đăng ký Hiệu ứng Trạng thái (`Status Effect Registry`), Cơ chế Thi triển & Ngắt chiêu (`Cast Mechanism & Interrupt Contract`), Giới hạn Hiệu năng Server (`Server Effect & Entity Limits`), Bảng Cân bằng 17 Hệ và Ma trận Kiểm thử 10 kịch bản biên.
- **Phạm vi:** Cung cấp đầy đủ thông số kỹ thuật để lập trình trực tiếp trên Fabric 1.21.1 (Server Event-Driven Passive Lifecycle, Raycast/Hitbox, Mana Cost, Cooldown per Skill ID, `TemporaryBlockEntity` chống phá công trình, và Client Procedural 3D VFX).

---

## 2. BỐN KIẾN TRÚC NỘI TẠI MA PHÁP (`IMP-001` ĐẾN `IMP-004` — `LOCKED`)

Loại bỏ quy tắc cũ bắt buộc cả 17 hệ phải dùng chung mô hình `Triggered Passive`. Mỗi hệ sở hữu **3 Kỹ năng thường + 1 Ultimate + 1 Passive** thuộc một trong **4 Kiến Trúc Nội Tại** phù hợp nhất với bản sắc nguyên tố:

| Loại | Tên Kiến Trúc | Cơ Chế Vận Hành Trên Server | Các Hệ Áp Dụng (Tổng 17 Hệ) |
| :-: | :--- | :--- | :--- |
| **A** | **Always Active**<br>*(Luôn Hoạt Động)* | Hiệu ứng nền nhỏ luôn có hiệu lực khi hệ đang là `activeSchool`. Uptime cao nên biên độ hiệu ứng nhỏ, ổn định. | **Hỏa (`fire`)**, **Phong (`wind`)**, **Độc (`poison`)**, **Không Gian (`spatial`)** *(4 hệ)* |
| **B** | **Manual Activation / Stance**<br>*(Chuyển Trạng Thái Chủ Động)* | Người chơi chuyển qua lại giữa 2 trạng thái có đánh đổi bằng phím điều khiển nội tại chung (không chiếm ô skill, có Cooldown chuyển trạng thái `6.0s–8.0s`). | **Kim (`metal`)**, **Ám (`shadow`)**, **Âm Thanh (`sound`)**, **Trọng Lực (`gravity`)** *(4 hệ)* |
| **C** | **Conditional Reaction**<br>*(Phản Ứng Có Điều Kiện)* | Tự động phản ứng khi xảy ra một sự kiện có ý nghĩa (trúng mục tiêu `Wet`, đứng vững chịu đòn, HP thấp, đòn chí tử); có Internal Cooldown (ICD). | **Thủy (`water`)**, **Thổ (`earth`)**, **Mộc (`plant`)**, **Băng (`ice`)**, **Quang (`light`)**, **Huyết (`blood`)** *(6 hệ)* |
| **D** | **Accumulation / Triggered**<br>*(Tích Lũy Theo Hành Động)* | Tích lũy từ hành động chiến đấu hợp lệ (có cap, có decay khi rời giao tranh, chống farm dummy) rồi kích hoạt theo ngưỡng. | **Lôi (`lightning`)**, **Thời Gian (`chrono`)**, **Hỗn Mang (`chaos`)** *(3 hệ)* |

### 2.1. Quy Tắc Vòng Đời & Ngân Sách Nội Tại (`Passive Lifecycle & Power Budget` — `LOCKED`)
1. **Chỉ hoạt động khi là `activeSchool`:** Khi đổi hệ trên Vòng Chọn Hệ, trạng thái tích lũy (Type D) dừng lại/suy giảm, trạng thái Stance (Type B) đưa về mặc định, và `passiveCooldownEndTick` giữ nguyên trên Server. Không người chơi nào được hưởng đồng thời nhiều nội tại từ nhiều hệ.
2. **Event-Driven Server Execution:** Không quét nặng mỗi tick; toàn bộ xử lý qua sự kiện (`SkillHitEvent`, `AllowDamageEvent`, `AfterDamageEvent`, `ToggleStanceC2SPayload`).
3. **Chống khai thác (Anti-Exploit):** Đánh vào `spirit_training_dummy`, thực thể bất tử hoặc đồng đội không bao giờ cộng Charge (Type D) hay kích hoạt hút máu (`blood_sanguine_instinct`). Logout/Login hoặc chết không bao giờ xóa Internal Cooldown đang chạy.
4. **Chuỗi Ưu Tiên Cứu Mạng Nguyên Tử 3 Nguồn (`FINAL`):** Khi nhận đòn chí tử ($\text{HP} \le 0$), Server kiểm tra tuần tự và chỉ kích hoạt duy nhất 1 nguồn đầu tiên sẵn sàng: `(1) light_last_bastion (ICD 900s) -> (2) phoenix_rebirth_feather_charm (ICD 900s) -> (3) Vanilla Totem of Undying -> Death`.

### 2.2. Đặc Tả Đầy Đủ Cho `Type B Manual Stance` (`A-04` — `FINAL` / `LOCKED`)
Để đồng bộ tuyệt đối giữa File 03, File 11, Audit và Validation Report, toàn bộ 4 hệ thuộc kiến trúc **`Type B Manual Stance`** tuân thủ quy ước kỹ thuật sau:
1. **Bảng Cooldown Chuyển Đổi Riêng Từng Hệ (`6.0s – 8.0s` — `FINAL`):**
   - **Hệ Kim (`metal_guard_assault`):** Cooldown gốc = **`6.0 giây` (`120 ticks`)** (Trạng thái mặc định: `Guard Stance` $\leftrightarrow$ `Piercing Stance`).
   - **Hệ Âm Thanh (`sound_resonance_modes`):** Cooldown gốc = **`6.0 giây` (`120 ticks`)** (Trạng thái mặc định: `Echo Stance` $\leftrightarrow$ `Disrupt Stance`).
   - **Hệ Trọng Lực (`gravity_polarity`):** Cooldown gốc = **`7.0 giây` (`140 ticks`)** (Trạng thái mặc định: `Anchor Stance` $\leftrightarrow$ `Orbit Stance`).
   - **Hệ Ám (`shadow_veil_assault`):** Cooldown gốc = **`8.0 giây` (`160 ticks`)** (Trạng thái mặc định: `Veil Stance` $\leftrightarrow$ `Ambush Stance`).
   - **Tương tác Nhánh Mastery Utility Lv 750:** Nếu người chơi chọn nhánh `Utility Specialization` tại mốc Mastery Lv 750 của hệ đó, Cooldown chuyển Stance của hệ đó được giảm đúng **`1.0 giây` (`20 ticks`)** (tương ứng còn `5.0s / 5.0s / 6.0s / 7.0s`).
2. **Phím Bấm Cấu Hình (`Keybind Contract`):**
   - Sử dụng khóa đăng ký `key.arcanaworld.toggle_passive_stance` (`[TBD-02-04]`, gợi ý khởi điểm phím `V`, cấu hình tự do qua menu Controls của Minecraft, **tuyệt đối không hardcode mã phím cứng** để tránh xung đột với các mod khác).
3. **Điều Kiện Cấm Chuyển Stance (`State Restrictions`):**
   - Server từ chối gói tin `ToggleStanceC2SPayload` nếu người chơi: (a) đang có `activeSchool` không phải hệ Type B, (b) đang trong thời gian `Cast Time` / `Channeling` của một kỹ năng chủ động, (c) đang bị khống chế cứng (`Freeze`, `Stun`, `Absolute Stasis`), hoặc (d) đã tử trận (`isDeadOrDying()`).
4. **Quy Tắc Lưu Trữ & Reset (`Persistence & Reset Rules`):**
   - **Khi Logout / Relog hoặc Đổi Dimension:** Trạng thái Stance hiện tại và `stanceCooldownEndTick` được **giữ nguyên 100%** trên `ArcanaPlayerComponent`.
   - **Khi Đổi Hệ trên `Radial Wheel` hoặc khi Tử trận (`Death`):** Trạng thái Stance tự động **reset về Stance mặc định** (`Guard`, `Echo`, `Anchor`, `Veil`).
5. **Đồng Bộ Hiển Thị Cho Người Chơi Khác (`Multiplayer Visual Feedback`):**
   - Khi đổi Stance thành công trên Server, Server gửi gói tin `SyncPassiveStanceS2CPayload` tới các người chơi trong tầm nhìn (`Tracking Range`) để hiển thị vòng ấn ký mảnh dưới chân hoặc hiệu ứng viền tay (ví dụ: ánh kim sắc nhọn khi ở `Piercing Stance`, bóng mờ khi ở `Veil Stance`) giúp đối phương/đồng đội nhận biết rõ trạng thái hiện tại.

---

## 3. CÔNG THỨC SÁT THƯƠNG, TỪ ĐIỂN VAI TRÒ & SCHEMA KỸ NĂNG CHUẨN HÓA (`IMP-005`, `IMP-006`)

### 3.1. Loại Bỏ `Tier Multiplier` Mặc Định Khỏi Sát Thương Kỹ Năng (`IMP-006` — `LOCKED`)
- **Quy tắc bắt buộc:** Tier của hệ ma pháp (Tier 1 Cơ bản $\rightarrow$ Tier 4 Tối thượng) thể hiện **độ hiếm khi thức tỉnh, độ phức tạp cơ chế điều khiển và yêu cầu tiến trình thế giới**, **KHÔNG tự động nhân sát thương của mọi kỹ năng theo hệ số `1.0x / 1.6x / 2.6x / 3.8x`**.
- **Công thức sát thương chính thức:**
  $$\text{FinalDamage} = \text{BaseDamage}_{\text{Skill}} \times (1.0 + \text{MasteryDamageBonus}) \times \text{AllowedModifiers}$$
  Trong đó:
  $$\text{MasteryDamageBonus} = 0.20 \times \left(\frac{\text{MasteryLevel}}{1000}\right) \quad (\text{Tối đa }+20\% \text{ tại Lv 1000})$$
- **Ý nghĩa cân bằng:** Một kỹ năng hệ Hỏa (Tier 1) và một kỹ năng hệ Hỗn Mang (Tier 4) có cùng vai trò (Role), cùng thời gian hồi và độ rủi ro sẽ có ngân sách DPS/DPM ngang hàng nhau ở endgame. Hệ Tier cao khác biệt ở **cơ chế thao túng không-thời gian, trọng trường và cấu trúc combo phức tạp hơn**, chứ không làm hệ Tier 1 trở nên phế vật!

#### Bảng So Sánh Ngân Sách Cơ Chế Giữa 4 Cụm Tier (`Tier Complexity vs. Damage Parity Matrix`)
| Cụm Hệ (School Tier) | Các Hệ Thuộc Cụm | Hệ Số Nhân Sát Thương Mặc Định (`FINAL`) | Độ Phức Tạp Cơ Chế & Giá Trị Chiến Thuật Đặc Trưng |
| :--- | :--- | :---: | :--- |
| **Tier 1 — Cơ Bản**<br>*(Fundamental)* | `fire`, `water`, `earth`, `wind`, `plant` *(5 hệ)* | **`1.00×`** *(Chuẩn gốc)* | Thao tác trực quan, quỹ đạo rõ ràng, dễ làm quen đầu game; là nguồn kích hoạt nền tảng cho các Phản ứng Nguyên tố (`Wet`, `Burn`, `Rooted`). |
| **Tier 2 — Trung Cấp**<br>*(Intermediate)* | `lightning`, `ice`, `metal`, `poison`, `light` *(5 hệ)* | **`1.00×`** *(Không nhân thêm)* | Bổ sung cơ chế nhảy tia (`Chain`), xuyên giáp (`Armor Pen`), đóng băng (`Freeze`), ăn mòn giáp và thanh tẩy/cứu mạng (`light_last_bastion`). |
| **Tier 3 — Dị Biến**<br>*(Mutated / Advanced)* | `shadow`, `sound`, `blood`, `gravity` *(4 hệ)* | **`1.00×`** *(Không nhân thêm)* | Yêu cầu quản lý vị trí, chuyển đổi `Manual Stance`, liên kết dây máu (`Tether`), ngắt chiêu siêu tần (`Interrupt`) và bẻ cong quỹ đạo đạn đạo. |
| **Tier 4 — Tối Thượng**<br>*(Primordial / Apex)* | `spatial`, `chrono`, `chaos` *(3 hệ)* | **`1.00×`** *(Không nhân thêm)* | Thao túng tọa độ (`Position Swap`), lưu trữ/phát nổ sát thương trễ (`Paradox Reversal`), ngưng đọng thời gian và chu kỳ `Entropy` đa trạng thái. |

### 3.2. Bốn Nhánh Chuyên Môn Hóa Mastery Sau Khi Bỏ Giảm ICD Nội Tại (`IMP-005` — `LOCKED`)
Tại các mốc Mastery **Lv 250, Lv 500, Lv 750**, người chơi chọn nâng cấp từ 4 nhánh (**đã xóa bỏ hoàn toàn perk giảm 15% Internal Cooldown của Nội tại**):
1. **Offensive Specialization:** Tăng $+8\%$ độ ổn định sát thương hoặc hiệu ứng phụ của kỹ năng chủ động (không cộng sát thương toàn cục vô hạn).
2. **Mana Efficiency Specialization:** Giảm chi phí Mana của các kỹ năng thuộc hệ đó (tối đa $-20\%$ tại Lv 1000, tuân thủ Global Mana Cost Reduction Cap `40%`).
3. **Control Specialization:** Tăng $+12\%$ tốc độ bay của projectile hoặc độ chính xác vùng hitbox.
4. **Utility Specialization:** Tăng phạm vi phát hiện tiện ích, cải thiện tương tác môi trường hoặc giảm `1.0s` Cooldown chuyển đổi giữa 2 trạng thái của `Type B Manual Stance` (**tuyệt đối không giảm ICD của các nội tại Type C / Type D hay nội tại cứu mạng**).

### 3.3. Từ Điển 8 Vai Trò Kỹ Năng Chuẩn Hóa (`8-Role Dictionary & Power Budget`) — `LOCKED`
Mọi kỹ năng trong 68 kỹ năng đều được phân bổ ngân sách dựa trên **Vai trò chính (`Primary Role`)** và **Vai trò phụ (`Secondary Role`)**, đảm bảo không kỹ năng nào vừa có sát thương tối đa, vừa cơ động, vừa khống chế cứng diện rộng:

| Mã Vai Trò (`Role ID`) | Tên Vai Trò | Vị Trí Ô Kỹ Năng Điển Hình | Ngân Sách Sức Mạnh Chuẩn (`STARTING_VALUE`) | Giới Hạn Đánh Đổi Bắt Buộc (`Trade-off Rule`) |
| :--- | :--- | :---: | :--- | :--- |
| **`SINGLE_TARGET_CADENCE`** | Sát thương nhịp độ cao / Đòn đánh thường xuyên | Skill 1 | CD `0.8s–1.3s` · Mana `10–18` · Base Dmg `6.5–9.5` · Max Target `1–4`. | Không được có khống chế cứng (`Stun`/`Freeze` dài) hoặc dịch chuyển tức thời. |
| **`BURST`** | Sát thương dồn tức thì / Kết liễu | Skill 3 / Skill 4 | Skill 3: Dmg `16.0–22.4` (CD `13s–18s`)<br>Skill 4 (Ult): Dmg `36.0–48.0` (CD `50s–75s`). | Phải có thời gian niệm (`Cast Time` `8–35 ticks`), vùng cảnh báo (`Telegraph`) hoặc yêu cầu tích điểm trước. |
| **`SUSTAIN`** | Duy trì / Hồi phục / DoT theo thời gian | Skill 1 / Skill 2 / Skill 4 | Hồi máu cố định `1.0–6.0 HP` (hoặc `20% Max HP` trên Ult Mộc); DoT `12.0–26.0` trong `3–5s`. | Chỉ hồi máu khi trúng mục tiêu thù địch thật (cấm dummy); kỹ năng có hồi máu phải giảm `15%–25%` Base Damage so với kỹ năng thuần Burst. |
| **`MOBILITY`** | Cơ động / Lướt / Dịch chuyển | Skill 2 | Lướt/Blink `10.0m–11.0m` hoặc Hoán đổi vị trí `20.0m` · CD `6.0s–9.0s` · Dmg `5.0–10.0`. | Sát thương thấp; không thể xuyên qua tường đặc không hợp lệ hoặc thoát khỏi lồng khóa không gian của Boss Phase. |
| **`CONTROL`** | Khống chế / Gom quái / Làm chậm / Trói | Skill 2 / Skill 3 / Skill 4 | Root/Freeze/Stun `1.2s–3.0s` hoặc Pull/Push `3.0m–6.0m` · CD `8.0s–17.0s`. | Bắt buộc chịu hệ thống **Boss Diminishing CC** (`100% -> 50% -> 25% -> Miễn nhiễm 8s`). |
| **`DEFENSE_BARRIER`** | Phòng thủ / Tường chắn / Giảm sát thương | Skill 2 / Skill 4 | Tường `TemporaryBlockEntity` tồn tại `5.0s` hoặc giảm `30%–50%` dmg đạn đạo / Lá chắn `15% Max HP`. | Kỹ năng thuần dựng tường (`earth_bulwark_wall`) có Base Damage bằng `0.0` hoặc rất thấp (`6.0`). |
| **`UTILITY`** | Tiện ích / Thanh tẩy / Phá giáp / Tầm nhìn | Skill 1 / Skill 2 | Xóa `1` debuff thường, giảm `10%–15%` giáp mục tiêu hoặc gắn `Glowing`/giảm tầm nhìn AI. | Không gây sát thương diện rộng lớn; hiệu ứng giảm giáp không vượt quá trần xuyên giáp toàn cục `40%`. |
| **`SUMMON_ZONE`** | Triệu hồi thực thể ngắn hạn / Trận địa vùng | Skill 3 / Skill 4 | Duy trì vùng nguy hiểm `3.0s–5.0s` trong bán kính `4.0m–14.0m` · Max Target `8–16`. | Giới hạn tối đa số vùng hoạt động đồng thời để bảo vệ TPS Server; hủy vùng nếu người chơi đổi chiều không gian. |

### 3.4. Schema Chuẩn Hóa Cho Toàn Bộ 68 Kỹ Năng (`SkillDefinition Schema`) — `LOCKED`
Mọi kỹ năng trong `data/arcanaworld/skills/<skill_id>.json` tuân thủ schema dữ liệu máy đọc được dưới đây:

**Runtime serialization (OAD-DEVELOPMENT-01):** File03 remains the behavior authority.
The new product maps `school` → `school_id` and `cast_time_ticks` → `cast_ticks` without
changing values. Cooldown/effect durations remain integer ticks. The implemented slash
executor uses [the runtime slash schema](../schemas/skill_definition.schema.json);
[skill.schema.json](../schemas/skill.schema.json) describes the older catalog representation,
not this loader. The complete17-school/68-skill/17-passive catalog is now serialized separately
under [magic_catalog.schema.json](../schemas/magic_catalog.schema.json) and loaded from
`data/arcanaworld/magic/catalog.json`. It retains each ID's exact behavior/geometry/damage text;
catalog loading is not executable-behavior completion. Distinct non-slash executors remain
unfinished and must never silently fall back to Spark Slash.

**OAD-CAST-01:** Spark Slash samples body center/horizontal facing at release after4 ticks.
The1.5×1.5×4m box starts at its rear face at body center, then stays frozen for that cast.
Animation/VFX share the server release transform; each target is damaged at most once, max3.
Use shared oriented-box geometry, not a Spark-only shape routine.

**OAD-MASTERY-01:** Base8.0 damage uses §3.1 school Mastery scaling, not a fixed final damage.
Owner delegated missing Mana/gain balancing; the linked decision records STARTING_VALUE
formulas, per-cast awards, dummy accounting and persistence. Preserve §3.2's other perks,
File02 global caps and all interruption/lifecycle rules. UI exposes Mastery level/EXP and
derived skill statistics; no client-supplied level or EXP is authoritative.

```json
{
  "skill_id": "arcanaworld:fire_spark_slash",
  "school": "arcanaworld:fire",
  "tier": 1,
  "slot_index": 1,
  "primary_role": "SINGLE_TARGET_CADENCE",
  "secondary_role": "UTILITY",
  "cast_type": "INSTANT_SLASH",
  "target_type": "ORIENTED_BOX",
  "range_meters": 4.0,
  "hitbox_dimensions": { "width": 1.5, "height": 1.5, "length": 4.0 },
  "cast_time_ticks": 4,
  "mana_cost": 14,
  "cooldown_ticks": 24,
  "base_damage": 8.0,
  "damage_type": "arcanaworld:fire_magic",
  "max_targets": 3,
  "status_effects": [
    {
      "effect_id": "arcanaworld:burn",
      "duration_ticks": 40,
      "dps": 1.0,
      "stacking_rule": "REFRESH_DURATION_KEEP_HIGHEST_POTENCY"
    }
  ],
  "interrupt_rule": "CANCEL_ON_HARD_CC_OR_DEATH_BEFORE_IMPACT_TICK",
  "pve_pvp_modifier": { "pve_multiplier": 1.0, "pvp_multiplier": 0.75 },
  "scaling": {
    "mastery_damage_max_bonus": 0.20,
    "mastery_mana_max_reduction": 0.20,
    "global_mana_reduction_hard_cap": 0.40
  },
  "vfx_sfx": {
    "client_vfx_id": "arcanaworld:vfx_fire_spark_arc",
    "sound_event": "arcanaworld:skill.fire.spark_slash"
  }
}
```

---

## 4. ĐẶC TẢ CHI TIẾT 17 NỘI TẠI THEO 4 KIẾN TRÚC (SECTION 2.4 OF FILE `11`)

*(Tất cả thông số số học dưới đây mang trạng thái `STARTING VALUE` để lập trình và kiểm thử thực tế; riêng Cooldown Manual Stance `6.0s–8.0s` và ICD cứu mạng `900.0s` là `FINAL`).*

| STT | Hệ Ma Pháp | Passive ID (`arcanaworld:`) | Loại | Điều Kiện / Thao Tác Kích Hoạt | Hiệu Ứng Chính Xác (`STARTING VALUE`) | Giới Hạn, ICD & Quy Tắc Chống Khai Thác |
| :-: | :--- | :--- | :-: | :--- | :--- | :--- |
| **01** | **Hỏa**<br>(`fire`) | `fire_ember_affinity` | **Type A**<br>Always Active | Kỹ năng Hỏa đánh trúng mục tiêu hợp lệ. | Áp dụng **Burn cơ bản: `1.0 Fire Dmg/s` trong `2.0s`**. | Đánh trúng lại chỉ làm mới (refresh) thời gian `2.0s`; không cộng dồn tầng; nếu kỹ năng đã có Burn mạnh hơn thì giữ Burn mạnh hơn; **không có Heat Meter, không tự phát nổ quanh người**. |
| **02** | **Thủy**<br>(`water`) | `water_tidal_response` | **Type C**<br>Conditional | Kỹ năng Thủy đánh trúng mục tiêu đang có trạng thái `Wet`. | Tạo phản ứng áp lực nước: đẩy lùi nhẹ `1.5m` và làm chậm `20%` trong `1.5s`. | **ICD: `8.0s`**; tối đa `4` mục tiêu; không tốn Mana; **không đồng thời gây thêm sát thương lớn và hồi máu; đứng dưới nước không tự tạo damage**. |
| **03** | **Thổ**<br>(`earth`) | `earth_stone_anchor` | **Type C**<br>Conditional | Đứng trên block mặt đất rắn hợp lệ $\ge 1.5\text{s}$ rồi nhận sát thương từ kẻ địch. | Giảm **`12%` sát thương nhận vào** trong `2.5s` và giảm `30%` lực Knockback. | **ICD: `14.0s`**; không phản sát thương; không tạo khiên chồng lên kỹ năng phòng thủ đang bật; không kích hoạt khi đang bay/rơi. |
| **04** | **Phong**<br>(`wind`) | `wind_lightness` | **Type A**<br>Always Active | Luôn hoạt động khi chọn hệ Phong. | Giảm **`15%` sát thương rơi ngã** và tăng nhẹ khả năng điều hướng khi ở trên không (`+15%` Air Control). | Không cộng trực tiếp tốc độ chạy lớn; không tạo dash tự động khi nhảy; không thay thế kỹ năng cơ động Phong. |
| **05** | **Mộc**<br>(`plant`) | `plant_living_bark` | **Type C**<br>Conditional | Sát thương mới làm HP người chơi giảm xuống dưới `35% Max HP`. | Tạo lớp vỏ cây bảo hộ hấp thụ sát thương bằng **`5% Max HP`** trong `4.0s`. | **ICD: `45.0s`**; **không hồi máu trực tiếp**; không kích hoạt lại nếu liên tục đứng dưới ngưỡng `35% HP`. |
| **06** | **Lôi**<br>(`lightning`)| `lightning_voltage_reservoir`| **Type D**<br>Accumulation | Kỹ năng Lôi trúng mục tiêu thù địch hợp lệ tích điện (`Max 100`: Skill thường `+20`, Ult `+35`). | Khi đạt `100 Voltage`, tự phóng hồ quang gây **`4.0 Lightning Dmg`** lên tối đa `3` mục tiêu trong `4.0m`. | **Khóa kích hoạt (ICD): `14.0s`**; suy giảm `5 charge/s` sau `5.0s` không giao chiến; không tăng charge khi đánh dummy/mục tiêu bất tử. |
| **07** | **Băng**<br>(`ice`) | `ice_frost_reaction` | **Type C**<br>Conditional | Bị một mục tiêu cận chiến hợp lệ đánh trúng. | Kẻ tấn công nhận hiệu ứng **Chill: giảm `10%` tốc độ di chuyển trong `1.5s`**. | **ICD: `8.0s`**; không đóng băng cứng; không nổ băng diện rộng; tuân thủ Diminishing CC trên Boss. |
| **08** | **Kim**<br>(`metal`) | `metal_guard_assault` | **Type B**<br>Manual Stance | Bấm phím Chuyển Stance Nội Tại (loại trừ nhau). | • **Guard Stance:** Giảm `8%` sát thương vật lý nhận vào, giảm `5%` tốc độ di chuyển.<br>• **Piercing Stance:** Tăng `+5%` xuyên giáp cho đòn Kim/vũ khí phù hợp. | **Cooldown đổi Stance: `6.0s`** (Lv 750 Utility giảm `1.0s`); tuân thủ Armor Pen Cap `40%`; đổi hệ hoặc chết đưa về Guard Stance mặc định. |
| **09** | **Độc**<br>(`poison`) | `poison_toxic_affinity` | **Type A**<br>Always Active | Kỹ năng Độc trúng mục tiêu sinh học hợp lệ. | Áp dụng **Poison nhẹ: `0.5 Poison Dmg/s` trong `3.0s`**. | Đánh trúng lại chỉ refresh thời gian; không cộng tầng vô hạn; không áp dụng lên thực thể miễn nhiễm độc; nội tại không tự lan độc. |
| **10** | **Quang**<br>(`light`) | `light_last_bastion` | **Type C**<br>Conditional | Sắp nhận một đòn sát thương chiến đấu khiến $\text{HP} \le 0$. | Ngăn chặn đòn chí tử đó một lần, giữ người chơi ở lại với **`10% Max HP`**. | **ICD: `900.0s` (`15 phút`)**; không kích hoạt từ Void/`/kill`; **ưu tiên số 1 trong Chuỗi Cứu Mạng Nguyên Tử 3 Nguồn** (xử lý nguyên tử trên Server). |
| **11** | **Ám**<br>(`shadow`) | `shadow_veil_assault` | **Type B**<br>Manual Stance | Bấm phím Chuyển Stance Nội Tại. | • **Veil Stance:** Giảm `20%` tầm phát hiện của quái khi chưa tấn công (không tàng hình hoàn toàn).<br>• **Ambush Stance:** Đòn đầu tiên từ trạng thái chưa bị phát hiện tăng `+12%` sát thương, sau đó về bình thường. | **Cooldown đổi Stance: `8.0s`** (Lv 750 Utility giảm `1.0s`); đánh trúng hoặc nhận sát thương kết thúc điều kiện chưa bị phát hiện; không cộng dồn sát thương sau lưng vô hạn. |
| **12** | **Âm Thanh**<br>(`sound`) | `sound_resonance_modes` | **Type B**<br>Manual Stance | Bấm phím Chuyển Stance Nội Tại. | • **Echo Stance:** Phát hiện nguồn cộng hưởng/kẻ địch chuyển động trong bán kính `12.0m`.<br>• **Disrupt Stance:** Tăng `+15%` hiệu quả làm chậm/gián đoạn nhẹ của kỹ năng Âm Thanh. | **Cooldown đổi Stance: `6.0s`** (Lv 750 Utility giảm `1.0s`); Echo không xuyên toàn bản đồ; Disrupt không tăng damage trực tiếp và tuân thủ Diminishing CC. |
| **13** | **Huyết**<br>(`blood`) | `blood_sanguine_instinct`| **Type C**<br>Conditional | Khi HP người chơi dưới `30% Max HP`, thực hiện đòn đánh/kỹ năng hợp lệ kế tiếp. | Hồi phục cố định **`2.0 HP` (`1 Tim`)**. | **ICD: `20.0s`**; không tăng sát thương; không kích hoạt trên dummy/đồng đội/thực thể bất tử; không cộng dồn tạo vòng hồi máu vô hạn. |
| **14** | **Trọng Lực**<br>(`gravity`) | `gravity_polarity` | **Type B**<br>Manual Stance | Bấm phím Chuyển Stance Nội Tại. | • **Anchor Stance:** Giảm `30%` knockback nhận vào, giảm `5%` tốc độ di chuyển.<br>• **Orbit Stance:** Tăng `+8%` tốc độ di chuyển và độ linh hoạt khi nhảy. | **Cooldown đổi Stance: `7.0s`** (Lv 750 Utility giảm `1.0s`); không tự động hút quái; không tăng sát thương theo số kẻ địch đứng gần. |
| **15** | **Không Gian**<br>(`spatial`) | `spatial_stability` | **Type A**<br>Always Active | Luôn hoạt động khi chọn hệ Không Gian. | Giảm **`5%` Mana Cost** cho các kỹ năng có thành phần dịch chuyển thuộc hệ Không Gian. | Tuân thủ Global Mana Cost Reduction Cap `40%`; **không tự né đòn, không giảm cooldown toàn cục, không tăng tầm đánh vật lý**. |
| **16** | **Thời Gian**<br>(`chrono`) | `chrono_temporal_rhythm` | **Type D**<br>Accumulation | Sử dụng kỹ năng Thời Gian hợp lệ trong giao tranh tích `1 Temporal Charge` (`Max 3`). | Khi đủ `3 Charge`, kỹ năng thường kế tiếp được hoàn trả **`10%` Cooldown (giới hạn tối đa `2.0s`)**. | Không giảm Cooldown của Ultimate hoặc Nội tại; không tích charge khi spam ngoài giao tranh/đánh dummy; mất dần sau `5.0s` rời giao tranh. |
| **17** | **Hỗn Mang**<br>(`chaos`) | `chaos_entropy_cycle` | **Type D**<br>Accumulation | Kỹ năng Hỗn Mang trúng mục tiêu thù địch hợp lệ tích `1 Entropy` (`Max 3`). | Đủ `3 Entropy` kích hoạt **1 trong 3 hiệu ứng nhỏ**: (1) Nổ phụ `4.0 Chaos Dmg` (`2.5m`), HOẶC (2) Đẩy nhẹ `1.5m`, HOẶC (3) Lá chắn `4% Max HP` trong `2.5s`. | **ICD: `16.0s`**; mỗi lần chỉ chọn duy nhất 1 hiệu ứng; suy giảm khi rời giao tranh; không có hiệu ứng tử vong tức thì. |

---

## 5. DANH MỤC 68 KỸ NĂNG CHỦ ĐỘNG CÂN BẰNG THEO VAI TRÒ (`IMP-006`)

> [!IMPORTANT]
> **Chuẩn Cân Bằng Sát Thương Theo Vai Trò (Role-Based Baseline — Không Nhân Hệ Số Tier Mặc Định):**
> Để đảm bảo cả 17 hệ đều cân bằng công bằng trong cửa sổ DPS 10s / 30s và hiệu suất Damage-per-Mana (DPM):
> - **Skill 1 (Frequent / Cadence Skill — CD `0.8s..1.4s`, Mana `12..24`):** Base Damage nằm trong dải chuẩn **`7.0 – 10.0`** (tùy tầm xa, xuyên mục tiêu hay hiệu ứng phụ).
> - **Skill 2 (Control / Mobility / Utility / Barrier — CD `6.0s..12.0s`, Mana `30..55`):** Base Damage nằm trong dải chuẩn **`6.0 – 12.0`** (ưu tiên giá trị khống chế, lá chắn hoặc dịch chuyển).
> - **Skill 3 (Major Burst / Combo / Hazard Zone — CD `13.0s..18.0s`, Mana `60..90`):** Base Damage nằm trong dải chuẩn **`16.0 – 22.0`** (hoặc tổng DOT `20.0 – 26.0` trong 4s).
> - **Skill 4 (Ultimate — CD `50.0s..75.0s`, Mana `160..220`):** Base Damage nằm trong dải chuẩn **`36.0 – 48.0`** (tùy mức độ khống chế diện rộng hay hỗ trợ đi kèm).

---

### NHÓM CỤM 1: 5 HỆ NGUYÊN TỐ KHỞI ĐẦU (`fire`, `water`, `earth`, `wind`, `plant`)

#### 1. HỆ HỎA (`arcanaworld:fire`) — Passive: `fire_ember_affinity` (Type A)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `fire_spark_slash`<br>**Hỏa Thiểm Kiếm** | `fire_thermal_vortex`<br>**Vòng Xoáy Hỏa Tụ** | `fire_serpent_surge`<br>**Hỏa Xà Trùng Kích** | `fire_meteor_cataclysm`<br>**Hỏa Ngục Thiên Tai** |
| **Role & Cast** | Frequent Slash · `01. Instant` | Area Pull · `02. Environmental` | Burst AoE · `11. Transformation`| Ultimate · `05. Skyfall` |
| **Cast · Mana · CD** | `4 ticks` · `14 Mana` · `1.2s` | `10 ticks` · `42 Mana` · `8.0s` | `8 ticks` · `70 Mana` · `14.0s` | `30 ticks` · `170 Mana` · `55.0s` |
| **Range & Hitbox** | `4.0m` · Box `1.5×1.5×4.0m` | `8.0m` · Sphere `5.0m` | `22.0m` · 3D Serpent $\rightarrow$ Vòng `4.0m`| `30.0m` · Sphere `10.0m` |
| **Base Damage** | `8.0 Fire` | `4.0 Fire/s` × `3.0s` (`12.0` tổng) | `16.0 Fire` + `5.0 Fire` (vòng phụ) | `38.0 Fire` + `3.5/s` trong `5.0s` |
| **Effect & Limit** | Áp dụng Burn nội tại · Max `3` | Kéo nhẹ về tâm · Max `8` | Burn `2.0 dmg/s` (`3.0s`) · Max `8` | Knockback `3.0m`, `TemporaryBlockEntity` đất cháy `5.0s` · Max `16` |

#### 2. HỆ THỦY (`arcanaworld:water`) — Passive: `water_tidal_response` (Type C)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `water_jet_needle`<br>**Tiễn Thủy Áp** | `water_bubble_prison`<br>**Thủy Ngục Trọng Áp** | `water_tidal_wave`<br>**Sóng Thần Xuyên Phá** | `water_leviathan_maelstrom`<br>**Vực Sâu Thôn Tính** |
| **Role & Cast** | Ranged Pierce · `03. Sequential`| Single CC · `11. Transformation`| Line Push · `06. Ground Eruption`| Ultimate · `04. Summoning` |
| **Cast · Mana · CD** | `2 ticks` · `12 Mana` · `1.0s` | `6 ticks` · `48 Mana` · `10.0s` | `12 ticks` · `68 Mana` · `15.0s` | `25 ticks` · `180 Mana` · `60.0s` |
| **Range & Hitbox** | `20.0m` · 3 tia Ray `0.3m` | `12.0m` · Sphere `1.5m` | `16.0m` · Sóng `6.0×3.5m` | `24.0m` · Cylinder `12.0m` |
| **Base Damage** | `2.6 × 3 = 7.8 Water` | `7.0 Water` | `15.0 Water` | `34.0 Water` + `2.5/s` trong `4.0s` |
| **Effect & Limit** | Gắn `Wet` `4.0s` · Max `2/tia` | Treo quái thường `2.5s` (Boss: Slow `40%`) · Max `1` | Đẩy lùi `4.0m`, xóa cháy đồng minh · Max `10` | Kéo xoáy nước `4.0s`, gắn `Wet` · Max `16` |

#### 3. HỆ THỔ (`arcanaworld:earth`) — Passive: `earth_stone_anchor` (Type C)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `earth_pebble_burst`<br>**Nham Thạch Đạn** | `earth_bulwark_wall`<br>**Địa Chấn Thiết Tường** | `earth_spike_line`<br>**Địa Long Thần Tốc** | `earth_continental_fracture`<br>**Thiên Địa Sụp Đổ** |
| **Role & Cast** | Stagger · `06. Ground Eruption` | Terrain Wall · `06. Eruption` | Line Knockup · `08. Chain` | Ultimate · `13. Invisible` |
| **Cast · Mana · CD** | `5 ticks` · `15 Mana` · `1.3s` | `4 ticks` · `40 Mana` · `12.0s` | `8 ticks` · `65 Mana` · `14.0s` | `20 ticks` · `185 Mana` · `65.0s` |
| **Range & Hitbox** | `14.0m` · Projectile `0.8m` | Cách `3.0m` · Tường `5×3×1m` | Đường thẳng `15.0m × 2.0m` | Bán kính `14.0m` |
| **Base Damage** | `8.5 Earth` | `0.0` (Chặn projectile `5.0s`) | `17.5 Earth` | `38.0 Earth` |
| **Effect & Limit** | Khựng nhẹ `0.3s` · Max `2` | Đặt $\le 15$ `TemporaryBlockEntity` | Hất tung `2.0m` · Max `8` | Choáng `2.0s` (Diminishing CC) · Max `16` |

#### 4. HỆ PHONG (`arcanaworld:wind`) — Passive: `wind_lightness` (Type A)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `wind_razor_blade`<br>**Phong Nhận Cắt Gió** | `wind_slipstream_dash`<br>**Vòng Xoáy Gia Tốc** | `wind_typhoon_vortex`<br>**Cuồng Phong Loạn Trảm** | `wind_vacuum_tempest`<br>**Bão Tố Chân Không** |
| **Role & Cast** | Rapid Harass · `01. Instant` | Mobility Dash · `11. Transform` | Recursive AoE · `15. Recursive` | Ultimate · `14. Constellation` |
| **Cast · Mana · CD** | `2 ticks` · `10 Mana` · `0.8s` | `0 ticks` · `28 Mana` · `6.0s` | `6 ticks` · `60 Mana` · `13.0s` | `18 ticks` · `170 Mana` · `50.0s` |
| **Range & Hitbox** | `18.0m` · Lưỡi gió `1.8m` | Lướt `10.0m` · Rộng `1.5m` | `16.0m` · Lốc `3.0m` $\rightarrow$ 4 lốc `2.0m`| Vùng lục giác bán kính `12.0m` |
| **Base Damage** | `6.5 Wind` | `5.0 Wind` | `11.0 Wind` + `2.5/s` trong `4.0s` | `2.0 × 20 nhát = 40.0 Wind` (`4.0s`) |
| **Effect & Limit** | Đẩy nhẹ `0.8m` · Max `3` | Làm chậm kẻ bám đuôi `25%` `2.0s` | Quét xoay tròn · Max `10` | Gom nhẹ vào tâm lục giác · Max `16` |

#### 5. HỆ MỘC (`arcanaworld:plant`) — Passive: `plant_living_bark` (Type C)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `plant_thorn_dart`<br>**Gai Bào Tử Độc** | `plant_grasping_roots`<br>**Dây Leo Trói Buộc** | `plant_bramble_patch`<br>**Bụi Gai Cuồng Bạo** | `plant_primeval_grove`<br>**Rừng Cây Thần Cổ Đại** |
| **Role & Cast** | Poke & Sustain · `07. Organic` | Multi-Root · `07. Organic` | Hazard Zone · `08. Chain` | Ultimate Support · `07. Organic`|
| **Cast · Mana · CD** | `3 ticks` · `14 Mana` · `1.2s` | `5 ticks` · `38 Mana` · `9.0s` | `8 ticks` · `65 Mana` · `13.0s` | `22 ticks` · `180 Mana` · `60.0s` |
| **Range & Hitbox** | `16.0m` · Dart `0.4m` | `12.0m` · Bán kính `3.5m` | `14.0m` · Thảm gai `8.0×8.0m` | Bán kính `14.0m` |
| **Base Damage** | `7.0 Nature` (+ Hồi `1.0 HP`) | `6.5 Nature` | `4.5 Nature/s` × `4.0s` (`18.0` tổng)| `28.0 Nature` + Hồi `20% Max HP` đồng minh |
| **Effect & Limit** | Chỉ hồi máu trên quái thật · Max `1`| Root khóa di chuyển `2.2s` · Max `4` | Slow `25%` trong vùng gai · Max `10`| Hất tung `1.5m`, tồn tại `5.0s` · Max `16` |

---

### NHÓM CỤM 2: 5 HỆ TRUNG CẤP (`lightning`, `ice`, `metal`, `poison`, `light`)

#### 6. HỆ LÔI (`arcanaworld:lightning`) — Passive: `lightning_voltage_reservoir` (Type D)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `lightning_jolt`<br>**Tia Chớp Xung Kích** | `lightning_flash_step`<br>**Lôi Bộ Thần Tốc** | `lightning_pylon_array`<br>**Thập Nhị Lôi Trụ** | `lightning_thunder_lance`<br>**Thiên Lôi Tru Diệt** |
| **Role & Cast** | Chain Burst · `08. Chain` | Blink Mobility · `01. Instant` | Arena Cage · `09. Multi-Point` | Ultimate EMP · `05. Skyfall` |
| **Cast · Mana · CD** | `2 ticks` · `16 Mana` · `1.0s` | `0 ticks` · `38 Mana` · `7.0s` | `8 ticks` · `72 Mana` · `15.0s` | `24 ticks` · `185 Mana` · `55.0s` |
| **Range & Hitbox** | `18.0m` (nảy `5.0m`) | Dịch chuyển `11.0m` | `14.0m` · Lưới vuông `6.0×6.0m`| `28.0m` · Sphere nổ `10.0m` |
| **Base Damage** | `8.0 Lightning` (nảy giảm `25%`) | `7.5 Lightning` | `5.0 Lightning/s` × `4.0s` (`20.0`) | `44.0 Lightning` |
| **Effect & Limit** | Cộng `20 Voltage` · Max `1+2` | Cộng `15 Voltage` · Max `4` | Slow `35%` kẻ cắt lưới · Max `8` | Choáng EMP `1.8s` + Cộng `35 Voltage` · Max `16` |

#### 7. HỆ BĂNG (`arcanaworld:ice`) — Passive: `ice_frost_reaction` (Type C)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `ice_shard_flurry`<br>**Mảnh Băng Sắc Lạnh** | `ice_glacial_wall`<br>**Tường Băng Vĩnh Cửu** | `ice_blizzard_nova`<br>**Bão Tuyết Gầm Thét** | `ice_absolute_zero`<br>**Kỷ Băng Hà Tận Diệt** |
| **Role & Cast** | Multi-Shard · `03. Sequential` | Frost Barrier · `06. Eruption` | Suspended AoE · `12. Suspension`| Ultimate Freeze · `13. Invisible`|
| **Cast · Mana · CD** | `4 ticks` · `15 Mana` · `1.2s` | `5 ticks` · `42 Mana` · `10.0s` | `10 ticks` · `75 Mana` · `16.0s` | `25 ticks` · `190 Mana` · `60.0s` |
| **Range & Hitbox** | `18.0m` · 3 mũi băng `0.4m` | Cách `4.0m` · Tường `5×3×1m` | `16.0m` · 12 mảnh hội tụ `5.0m` | Sphere bán kính `12.0m` |
| **Base Damage** | `2.8 × 3 = 8.4 Ice` | `6.0 Ice` | `19.0 Ice` | `18.0 Ice` (đóng băng) + `24.0 Ice` (vỡ) |
| **Effect & Limit** | Slow `15%` `2.0s` · Max `1/mảnh`| `TemporaryBlockEntity` `5.0s` | Freeze `1.2s` · Max `8` | Freeze `2.0s` (Diminishing CC) · Max `16` |

#### 8. HỆ KIM (`arcanaworld:metal`) — Passive: `metal_guard_assault` (Type B Stance)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `metal_shrapnel_needle`<br>**Phi Kiếm Thép** | `metal_magnetic_grasp`<br>**Từ Tính Bắt Giữ** | `metal_sword_storm`<br>**Vạn Kiếm Quy Tông** | `metal_colossus_aegis`<br>**Pháo Đài Sắt Colossus** |
| **Role & Cast** | Armor Pierce · `01. Instant` | Pull & Bind · `02. Environmental`| Blade Storm · `15. Recursive` | Ultimate Cleave · `03. Sequential`|
| **Cast · Mana · CD** | `3 ticks` · `15 Mana` · `1.1s` | `6 ticks` · `40 Mana` · `8.0s` | `8 ticks` · `72 Mana` · `15.0s` | `20 ticks` · `180 Mana` · `55.0s` |
| **Range & Hitbox** | `20.0m` · Kiếm thép `0.5m` | Cone `60°` dài `10.0m` | `16.0m` · Bán kính kiếm xoay `4.5m`| Hình nón rộng `8.0×10.0m` |
| **Base Damage** | `8.5 Metal` | `7.0 Metal` | `10.0` + `11.0` (`3.0s` xoay) = `21.0`| `40.0 Metal` + Lá chắn `15% Max HP` (`4.0s`) |
| **Effect & Limit** | Xuyên `15%` giáp · Max `2` | Kéo nhẹ & giữ chân `1.8s` · Max `5`| Cắt liên hoàn · Max `10` | Đẩy lùi `3.5m` + Choáng `1.2s` · Max `16` |

#### 9. HỆ ĐỘC (`arcanaworld:poison`) — Passive: `poison_toxic_affinity` (Type A)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `poison_acid_spit`<br>**Tia Axit Ăn Mòn** | `poison_miasma_veil`<br>**Màn Khói Độc Bào Tử** | `poison_epidemic_burst`<br>**Lây Nhiễm Độc Tố** | `poison_plague_deluge`<br>**Mưa Axit Tận Diệt** |
| **Role & Cast** | Acid Glob · `01. Instant` | Smoke Blind · `07. Organic` | Chain Contagion · `08. Chain` | Ultimate Rain · `05. Skyfall` |
| **Cast · Mana · CD** | `3 ticks` · `14 Mana` · `1.0s` | `6 ticks` · `42 Mana` · `9.0s` | `8 ticks` · `70 Mana` · `14.0s` | `24 ticks` · `185 Mana` · `55.0s` |
| **Range & Hitbox** | `16.0m` · Nổ nhỏ `1.5m` | `12.0m` · Sphere khói `4.5m` | `15.0m` (nổ lan `5.0m`) | `24.0m` · Cylinder `10.0m` |
| **Base Damage** | `7.5 Acid` | `3.0 Poison/s` × `4.0s` (`12.0`) | `12.0 Acid` + Nổ lan `9.0 Acid` | `20.0 Acid` + `4.5/s` trong `5.0s` (`42.5`) |
| **Effect & Limit** | Giảm `10%` giáp `3.0s` · Max `3` | Giảm tầm nhìn AI & Slow `20%` · Max `8`| Nổ khi mục tiêu mất `15% HP` · Max `6`| Giảm `15%` giáp vùng mưa · Max `16` |

#### 10. HỆ QUANG (`arcanaworld:light`) — Passive: `light_last_bastion` (Type C Lifesaving)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `light_beam_lance`<br>**Tia Sáng Thánh Khiết** | `light_purifying_bloom`<br>**Hào Quang Hồi Phục** | `light_solar_flare`<br>**Vầng Thái Dương Thiêu Rụi**| `light_divine_retribution`<br>**Phán Quyết Thánh Thần** |
| **Role & Cast** | Piercing Beam · `01. Instant` | Cleanse & Heal · `02. Gathering`| Blind Burst · `14. Constellation`| Ultimate Pillar · `05. Skyfall` |
| **Cast · Mana · CD** | `2 ticks` · `15 Mana` · `1.0s` | `6 ticks` · `48 Mana` · `9.0s` | `10 ticks` · `72 Mana` · `15.0s` | `24 ticks` · `190 Mana` · `60.0s` |
| **Range & Hitbox** | `24.0m` · Beam `0.5×24.0m` | Bán kính `6.0m` quanh người | `16.0m` · Sphere nổ `5.0m` | `25.0m` · Trụ đường kính `8.0m` |
| **Base Damage** | `8.0 Light` (`+25%` vs Undead) | Hồi `6.0 HP` (`3 Tim`) đồng minh | `18.5 Light` | `38.0 Light` + Giảm `30%` dmg nhận (`3.0s`) |
| **Effect & Limit** | Gắn `Glowing` `3.0s` · Max `4` | Xóa 1 debuff thường · Max `6` | Làm mù quái thường `2.0s` · Max `10`| Hồi `6.0 HP` đồng minh trong trụ · Max `16`|

---

### NHÓM CỤM 3: 4 HỆ THƯỢNG CẤP (`shadow`, `sound`, `blood`, `gravity`)

#### 11. HỆ ÁM (`arcanaworld:shadow`) — Passive: `shadow_veil_assault` (Type B Stance)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `shadow_dagger_strike`<br>**Ám Nhẫn Thọc Sâu** | `shadow_grave_grasp`<br>**Vực Sâu Kéo Xuống** | `shadow_mirage_slash`<br>**Ảnh Phân Thân Trảm** | `shadow_eclipse_annihilation`<br>**Màn Đêm Vĩnh Cửu** |
| **Role & Cast** | Shadow Spike · `10. Emergence` | Area Root · `10. Emergence` | Multi-Clone · `09. Multi-Point` | Ultimate Eclipse · `13. Invisible`|
| **Cast · Mana · CD** | `2 ticks` · `16 Mana` · `1.0s` | `6 ticks` · `45 Mana` · `9.0s` | `8 ticks` · `78 Mana` · `16.0s` | `20 ticks` · `195 Mana` · `65.0s` |
| **Range & Hitbox** | `15.0m` · Mũi dao bóng `1.2m` | `12.0m` · Vùng tròn `4.0m` | `14.0m` · 3 phân thân hội tụ `4.5m`| Sphere bán kính `14.0m` |
| **Base Damage** | `8.5 Shadow` | `7.5 Shadow` | `7.0 × 3 = 21.0 Shadow` | `44.0 Shadow` (6 đợt chém trong `3.0s`) |
| **Effect & Limit** | Tương tác Ambush Stance · Max `2`| Root giữ chân `2.0s` · Max `6` | Giảm `15%` chính xác quái · Max `6`| Giảm tầm nhìn AI `50%` trong `3.5s` · Max `16`|

#### 12. HỆ ÂM THANH (`arcanaworld:sound`) — Passive: `sound_resonance_modes` (Type B Stance)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `sound_ripple_dart`<br>**Sóng Xung Kích Siêu Tần** | `sound_barrier_wall`<br>**Tường Âm Tiêu Chấn** | `sound_resonance_shatter`<br>**Cộng Hưởng Phá Hủy** | `sound_cacophony_ruin`<br>**Bản Giao Hưởng Hủy Diệt** |
| **Role & Cast** | Cone Interrupt · `01. Instant` | Projectile Dampen · `13. Invisible`| Frequency Burst · `08. Chain` | Ultimate Sonic · `12. Suspension`|
| **Cast · Mana · CD** | `2 ticks` · `15 Mana` · `0.9s` | `4 ticks` · `42 Mana` · `8.0s` | `8 ticks` · `75 Mana` · `15.0s` | `22 ticks` · `190 Mana` · `60.0s` |
| **Range & Hitbox** | Cone `45°` dài `12.0m` | Vòm cầu `3.5m` quanh người | `16.0m` · Nổ cộng hưởng `5.0m` | Bán kính `14.0m` |
| **Base Damage** | `7.8 Sound` | `6.0 Sound` (dội lại kẻ áp sát) | `19.5 Sound` | `42.0 Sound` |
| **Effect & Limit** | Ngắt chiêu + Khựng `0.3s` · Max `4`| Giảm `50%` dmg đạn đạo `3.0s` | Giảm `12%` giáp `4.0s` · Max `8` | Choáng `1.8s` (Diminishing CC) · Max `16` |

#### 13. HỆ HUYẾT MẠCH (`arcanaworld:blood`) — Passive: `blood_sanguine_instinct` (Type C)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `blood_spike_lance`<br>**Huyết Nhận Phóng Lao** | `blood_tether_curse`<br>**Huyết Chú Trói Buộc** | `blood_boiling_surge`<br>**Biển Máu Sôi Trào** | `blood_crimson_dragon`<br>**Huyết Long Bộc Phát** |
| **Role & Cast** | Piercing Lance · `03. Sequential`| Tether Link · `11. Transform` | Snare Eruption · `06. Eruption` | Ultimate Rush · `04. Summoning` |
| **Cast · Mana · CD** | `4 ticks` · `16 Mana` · `1.1s` | `6 ticks` · `48 Mana` · `12.0s` | `10 ticks` · `76 Mana` · `16.0s` | `24 ticks` · `195 Mana` · `65.0s` |
| **Range & Hitbox** | `18.0m` · Giáo `0.6×2.5m` | `12.0m` (đứt nếu `>16m`) | `14.0m` · Vùng tròn `5.0m` | Đường càn quét `4.5×24.0m` |
| **Base Damage** | `8.5 Blood` | `3.0 Blood/s` × `3.5s` (`10.5`) | `19.0 Blood` | `42.0 Blood` (+ Hồi `6.0 HP` cố định) |
| **Effect & Limit** | Chảy máu `1.0/s` `2.0s` · Max `2`| Chuyển `20%` dmg nhận sang mục tiêu (trần `12 dmg`) · Max `1`| Slow `40%` trong `2.5s` · Max `8`| Đẩy dạt hai bên đường bay · Max `16` |

#### 14. HỆ TRỌNG LỰC (`arcanaworld:gravity`) — Passive: `gravity_polarity` (Type B Stance)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `gravity_pulse_blast`<br>**Xung Lực Đẩy Lùi** | `gravity_zero_field`<br>**Vùng Vô Trọng Lực** | `gravity_singularity_pull`<br>**Điểm Kỳ Dị Hút Ép** | `gravity_event_horizon`<br>**Chân Trời Sự Kiện Sụp Đổ** |
| **Role & Cast** | Repulse Wave · `01. Instant` | Levitation Zone · `12. Suspension`| Black Hole Pull · `13. Invisible`| Ultimate Crush · `05. Skyfall` |
| **Cast · Mana · CD** | `3 ticks` · `16 Mana` · `1.2s` | `6 ticks` · `50 Mana` · `11.0s` | `10 ticks` · `82 Mana` · `17.0s` | `26 ticks` · `200 Mana` · `70.0s` |
| **Range & Hitbox** | Cone `60°` dài `8.0m` | `14.0m` · Sphere `5.0m` | `18.0m` · Lỗ đen hút `6.0m` | `24.0m` · Cylinder `12.0m` |
| **Base Damage** | `8.2 Gravity` | `7.0 Gravity` | `20.0 Gravity` | `14.0` (đè ép) + `30.0` (sụp nổ) = `44.0` |
| **Effect & Limit** | Đẩy lùi `5.0m` · Max `5` | Treo quái thường `2.5s` · Max `8`| Gom quái & tên `1.5s` · Max `12`| Ghì xuống sàn (Grounded `2.5s`) · Max `16`|

---

### NHÓM CỤM 4: 3 HỆ TỐI THƯỢNG (`spatial`, `chrono`, `chaos`)

#### 15. HỆ KHÔNG GIAN (`arcanaworld:spatial`) — Passive: `spatial_stability` (Type A)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `spatial_rift_blade`<br>**Vết Rách Không Gian** | `spatial_swap_matrix`<br>**Hoán Đổi Tọa Độ** | `spatial_gate_barrage`<br>**Cổng Đa Chiều Khai Hỏa** | `spatial_reality_severance`<br>**Xé Toạc Thực Tại** |
| **Role & Cast** | Pierce Slash · `01. Instant` | Position Swap · `01. Instant` | Portal Barrage · `09. Multi-Point`| Ultimate Cleave · `04. Summoning`|
| **Cast · Mana · CD** | `3 ticks` · `18 Mana` · `1.2s` | `4 ticks` · `48 Mana` · `9.0s` | `10 ticks` · `85 Mana` · `18.0s` | `28 ticks` · `210 Mana` · `75.0s` |
| **Range & Hitbox** | `16.0m` · Vết cắt `2.5×0.8m` | `20.0m` (Line of Sight) | `20.0m` · 8 cổng hội tụ `5.0m` | Đường cắt `8.0×22.0m` |
| **Base Damage** | `9.2 Spatial` | `10.0 Spatial` (nổ vị trí cũ) | `2.8 × 8 = 22.4 Spatial` | `46.0 Spatial` |
| **Effect & Limit** | Xuyên `20%` giáp · Max `3` | Được giảm `5%` Mana từ Passive | Slow `25%` `2.0s` · Max `8` | Kéo nhẹ vào vết cắt + Xuyên `30%` giáp · Max `16` |

#### 16. HỆ THỜI GIAN (`arcanaworld:chrono`) — Passive: `chrono_temporal_rhythm` (Type D)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `chrono_velocity_arrow`<br>**Mũi Tên Gia Tốc** | `chrono_deceleration_zone`<br>**Vùng Trì Hoãn Thời Gian** | `chrono_paradox_reversal`<br>**Đảo Nghược Nhân Quả** | `chrono_absolute_stasis`<br>**Ngưng Đọng Thời Không** |
| **Role & Cast** | Delayed Snipe · `12. Suspension`| Slow Field · `13. Invisible` | Echo Burst · `15. Recursive` | Ultimate Stasis · `12. Suspension`|
| **Cast · Mana · CD** | `6 ticks` · `16 Mana` · `1.0s` | `6 ticks` · `50 Mana` · `10.0s` | `8 ticks` · `85 Mana` · `18.0s` | `30 ticks` · `215 Mana` · `75.0s` |
| **Range & Hitbox** | `26.0m` · Ray `0.4×26.0m` | `14.0m` · Sphere `6.0m` | `16.0m` · Sphere `5.0m` | Sphere bán kính `15.0m` |
| **Base Damage** | `9.0 Chrono` | `6.0 Chrono` | `12.0` + `25%` dmg nhận trong `4s` (trần `24.0`) | `42.0 Chrono` (nổ khi hết Stasis) |
| **Effect & Limit** | Cộng `1 Temporal Charge` · Max `2`| Slow quái & đạn `50%` `3.0s` · Max `10`| Cộng `1 Charge` · Max `6` | Khóa quái thường `3.0s` (Boss: Slow `50%` `2.0s`) · Max `16` |

#### 17. HỆ HỖN MANG (`arcanaworld:chaos`) — Passive: `chaos_entropy_cycle` (Type D)
| Trường | Skill 1 (Thường) | Skill 2 (Thường) | Skill 3 (Thường) | Skill 4 (Ultimate) |
| :--- | :--- | :--- | :--- | :--- |
| **Skill ID & Tên** | `chaos_entropy_bolt`<br>**Hỗn Mang Trùng Kích** | `chaos_rift_trap`<br>**Dị Điểm Hỗn Loạn** | `chaos_entropy_nova`<br>**Bão Tố Phân Rã** | `chaos_genesis_collapse`<br>**Khởi Nguyên Diệt Thế** |
| **Role & Cast** | Morphing Bolt · `11. Transform` | Anomaly Trap · `04. Summoning` | Cluster Nova · `15. Recursive` | Ultimate Void · `14 + 04` |
| **Cast · Mana · CD** | `4 ticks` · `18 Mana` · `1.1s` | `8 ticks` · `52 Mana` · `10.0s` | `12 ticks` · `88 Mana` · `18.0s` | `35 ticks` · `220 Mana` · `75.0s` |
| **Range & Hitbox** | `20.0m` · Mũi giáo `0.8m` | `14.0m` · Bẫy tròn `4.0m` | `18.0m` · Tâm `4.0m` + 8 tia `3.0m`| `26.0m` · Trận đồ `14.0m` |
| **Base Damage** | `9.5 Chaos` | `11.0 Chaos` | `14.0` (tâm) + `8.0` (tia) = `22.0`| `48.0 Chaos` |
| **Effect & Limit** | Cộng `1 Entropy` · Max `3` | Slow `30%` & giảm `10%` kháng `3.0s` · Max `6`| Cộng `1 Entropy` · Max `12` | Kéo về tâm + `TemporaryBlockEntity` `5.0s` · Max `16` |

---

## 6. MA TRẬN TƯƠNG TÁC NGUYÊN TỐ & BẢNG ĐĂNG KÝ HIỆU ỨNG TRẠNG THÁI (`REACTION MATRIX & STATUS REGISTRY`)

### 6.1. Ma Trận Tương Tác Nguyên Tố Chuẩn Hóa (`Elemental Reaction Matrix` — `LOCKED`)
- **Quy tắc chống spam phản ứng (`Per-Target Reaction ICD = 3.0s` — `FINAL`):** Mỗi thực thể mục tiêu có một khóa `lastElementalReactionTick` trên Server. Sau khi một mục tiêu chịu 1 phản ứng nguyên tố bất kỳ, mục tiêu đó **miễn nhiễm với các phản ứng nguyên tố tiếp theo trong `3.0 giây` (`60 ticks`)**, ngăn chặn việc tổ đội 4 người chơi spam kỹ năng liên hoàn gây nổ sát thương/khống chế vô hạn trong 1 tick.

| Mã Phản Ứng (`Reaction ID`) | Tổ Hợp Kích Hoạt (Trạng Thái Có Sẵn + Đòn Đánh Tới) | Hiệu Ứng Gameplay Chính Xác (`STARTING_VALUE`) | Quy Tắc Thay Thế / Tiêu Thụ Trạng Thái (`State Resolution`) |
| :--- | :--- | :--- | :--- |
| **1. `reaction_conductive_arc`**<br>*(Phóng Điện Cao Áp)* | Mục tiêu đang có `arcanaworld:wet` + Trúng kỹ năng hệ **Lôi (`lightning`)**. | Gây thêm **`+4.0 Lightning Dmg`** tại chỗ và phóng tia điện phụ (`3.0 Lightning Dmg`) sang tối đa `2` kẻ địch khác trong bán kính `3.5m`; gắn `electrocuted` (`0.4s` khựng nhẹ). | **Tiêu thụ (Xóa) trạng thái `wet`** trên mục tiêu chính sau khi nổ điện; áp dụng ICD phản ứng `3.0s`. |
| **2. `reaction_permafrost_snap`**<br>*(Đóng Băng Tức Thời)* | Mục tiêu đang có `arcanaworld:wet` + Trúng kỹ năng hệ **Băng (`ice`)**. | Chuyển hóa trạng thái ẩm ướt thành **`arcanaworld:freeze` trong `1.2s`** (trên Boss chuyển thành `Slow 35%` trong `1.5s` theo Diminishing CC) và gây **`+3.0 Ice Dmg`**. | **Thay thế hoàn toàn `wet` và `chill`** bằng `freeze`; áp dụng ICD phản ứng `3.0s`. |
| **3. `reaction_wildfire_bloom`**<br>*(Bùng Cháy Bào Tử)* | Mục tiêu đang có `arcanaworld:rooted` hoặc đứng trong vùng gai hệ **Mộc (`plant`)** + Trúng kỹ năng hệ **Hỏa (`fire`)** (hoặc ngược lại). | Tạo vụ nổ nhiệt sinh học bán kính `3.0m` gây **`+5.0 Fire Dmg`** cho tối đa `5` mục tiêu và nâng cấp `burn` lên `2.0 Fire Dmg/s` trong `3.0s`. | Giữ nguyên thời gian `burn` mới; rút ngắn `0.5s` thời gian `rooted` còn lại do dây leo bị đốt cháy; ICD phản ứng `3.0s`. |
| **4. `reaction_septic_hemorrhage`**<br>*(Nhiễm Trùng Huyết Mạch)* | Mục tiêu đang có `arcanaworld:bleeding` (**Huyết**) + Trúng kỹ năng hệ **Độc (`poison`)** (hoặc đang có `acid_corrosion` + trúng **Huyết**). | Kích hoạt sốc độc tố gây **`+4.5 Poison/Blood Dmg`** tức thì và giảm `25%` hiệu quả hồi máu/tái tạo của mục tiêu trong `4.0s`. | Giữ nguyên cả 2 hiệu ứng DoT (`bleeding` và `poison_toxic_affinity`) chạy song song; ICD phản ứng `3.0s`. |
| **5. `reaction_gravitational_slingshot`**<br>*(Thấu Kính Trọng Trường)* | Đạn đạo (`Projectile`) của người chơi/đồng đội bay qua vùng `gravity_zero_field` hoặc `gravity_singularity_pull` (**Trọng Lực**). | Tăng **`+25%` vận tốc đạn** và kéo quỹ đạo đạn hội tụ về tâm vùng Trọng Lực, cộng thêm **`+2.5 Gravity Dmg`** khi trúng mục tiêu trong vùng. | Mỗi viên đạn chỉ được gia tốc tối đa `1 lần` trong suốt vòng đời bay của nó. |
| **6. `reaction_harmonic_shatter`**<br>*(Cộng Hưởng Phá Giáp/Khiên)* | Mục tiêu đang có Khiên chắn (`Absorption` / `Shield`) hoặc đang bị `freeze` / `metal_magnetic_grasp` + Trúng kỹ năng hệ **Âm Thanh (`sound`)**. | Gây **`+50%` sát thương lên lớp Khiên chắn (`Absorption`)** hoặc phá vỡ lớp băng `freeze` gây thêm **`+5.5 Sound Dmg`** diện hẹp `2.5m` và gắn giảm `12%` giáp trong `3.0s`. | Nếu phá vỡ `freeze`, mục tiêu thoát trạng thái đóng băng ngay lập tức nhưng nhận sát thương vỡ băng; ICD phản ứng `3.0s`. |

*(Lưu ý triệt tiêu tự nhiên: Kỹ năng hệ Thủy gắn `wet` lên mục tiêu đang có `burn` sẽ dập tắt `burn`; ngược lại kỹ năng hệ Hỏa trúng mục tiêu đang có `wet` làm bốc hơi `wet` mà không gây đóng băng).*

### 6.2. Bảng Đăng Ký Hiệu Ứng Trạng Thái Chuẩn (`Status Effect Registry` — `LOCKED`)

| Effect ID (`arcanaworld:`) | Phân Loại | Nguồn Gây Ra Chính | Thời Lượng Mặc Định | Quy Tắc Cộng Dồn & Làm Mới (`Stacking & Refresh Rule`) | Quy Tắc Thanh Tẩy (`Cleanse`) & Tương Tác Boss (`Diminishing CC`) |
| :--- | :---: | :--- | :---: | :--- | :--- |
| `arcanaworld:burn` | Debuff (DoT) | Nội tại & Kỹ năng hệ **Hỏa** (`fire`) | `2.0s – 5.0s` | **Không cộng dồn tầng.** Làm mới thời lượng; nếu có 2 nguồn `burn` khác biên độ (`1.0/s` vs `3.5/s`) thì giữ biên độ cao nhất. | Xóa bởi `light_purifying_bloom`, `water_tidal_wave`, nhảy xuống nước hoặc gán `wet`. |
| `arcanaworld:wet` | Elemental State | Kỹ năng hệ **Thủy** (`water`) & Mưa/Nước | `4.0s` | **Không cộng dồn tầng.** Chỉ làm mới thời lượng về `4.0s`. | Bị tiêu thụ ngay khi kích hoạt phản ứng với **Lôi**, **Băng** hoặc **Hỏa**. |
| `arcanaworld:chill` | Debuff (Slow) | Nội tại & Skill 1 hệ **Băng** (`ice`) | `1.5s – 2.0s` | **Không cộng dồn tầng.** Giảm `10% – 15%` tốc độ di chuyển; làm mới thời gian khi trúng lại. | Xóa bởi `light_purifying_bloom` hoặc kỹ năng Hỏa; nâng cấp thành `freeze` khi gặp phản ứng đóng băng. |
| `arcanaworld:freeze` | **Hard CC** | Skill 3 & 4 hệ **Băng**, Phản ứng `Wet + Ice` | `1.2s – 2.0s` | **Không cộng dồn.** Khóa di chuyển và hành động của quái thường. | **Áp dụng Boss Diminishing CC** (`100% -> 50% -> 25% -> Miễn nhiễm 8.0s`; trên Boss Đại Trùm chuyển thành `Slow 40%` thay vì khóa cứng AI). |
| `arcanaworld:rooted` | **Medium CC** | Kỹ năng hệ **Mộc** (`plant`) & **Ám** (`shadow`) | `2.0s – 2.2s` | **Không cộng dồn.** Khóa di chuyển mặt đất (`MovementSpeed = 0`), mục tiêu vẫn quay đầu/tấn công tại chỗ được. | Xóa bởi `light_purifying_bloom` hoặc kỹ năng dịch chuyển (`Blink`/`Swap`); **áp dụng Boss Diminishing CC**. |
| `arcanaworld:electrocuted`| Micro-CC | Kỹ năng hệ **Lôi** (`lightning`) & Phản ứng Điện | `0.4s – 1.8s` | **Không cộng dồn.** Gây khựng/choáng điện ngắn và ngắt các đòn niệm phép có thể ngắt. | **Áp dụng Boss Diminishing CC** đầy đủ; không khóa cứng Boss trong giai đoạn chuyển Phase. |
| `arcanaworld:acid_corrosion`| Debuff (Armor)| Kỹ năng hệ **Độc** (`poison`) | `3.0s – 5.0s` | Giảm `10% – 15%` Giáp mục tiêu (không cộng dồn vượt quá `15%` từ riêng nguồn Acid; tuân thủ trần xuyên giáp `40%`). | Xóa bởi `light_purifying_bloom` hoặc `water_tidal_wave`. |
| `arcanaworld:bleeding` | Debuff (DoT) | Kỹ năng hệ **Huyết** (`blood`) & Vũ khí sắc | `2.0s – 3.5s` | Tối đa `1` tầng (`1.0 – 3.0 Blood Dmg/s`); làm mới thời gian khi trúng lại; miễn nhiễm trên thực thể không có máu (Golem đá/xương khô). | Xóa bởi `light_purifying_bloom` hoặc khi mục tiêu được hồi đầy `100% Max HP`. |
| `arcanaworld:grounded` | **Medium CC** | Ultimate hệ **Trọng Lực** (`gravity`) | `2.5s` | Ghì mục tiêu xuống mặt sàn: cấm nhảy, cấm bay lơ lửng và vô hiệu hóa kỹ năng `Mobility` lướt trong `2.5s`. | **Áp dụng Boss Diminishing CC**; tự hủy khi rời khỏi vùng Trọng Lực. |
| `arcanaworld:temporal_slow`| Debuff (Time) | Kỹ năng hệ **Thời Gian** (`chrono`) | `2.0s – 3.0s` | Giảm `50%` tốc độ di chuyển của thực thể và vận tốc bay của projectile địch trong vùng. | **Áp dụng Boss Diminishing CC**; không làm chậm gói tin mạng của người chơi. |
| `arcanaworld:entropy_mark`| Anomaly State | Kỹ năng & Nội tại hệ **Hỗn Mang** (`chaos`) | `3.0s` | Giảm `10%` kháng sát thương và đánh dấu mục tiêu cho chu kỳ `chaos_entropy_cycle` (tối đa `3 Entropy`). | Tự hết hạn sau `3.0s` hoặc khi kích hoạt nổ Entropy. |

---

## 7. ĐẶC TẢ CƠ CHẾ THI TRIỂN, QUY TẮC NGẮT CHIÊU & GIỚI HẠN HIỆU NĂNG SERVER (`CASTING & SERVER LIMITS`)

### 7.1. Đặc Tả Cơ Chế Thi Triển & Quy Tắc Ngắt Chiêu (`Cast Mechanism & Interrupt Contract` — `LOCKED`)
Toàn bộ 68 kỹ năng sử dụng tập cơ chế thi triển chuẩn hóa trên Server, đảm bảo **không kỹ năng nào chỉ đổi màu VFX mà có cùng hành vi vật lý**:

| Nhóm Kiểu Cast (`Cast Archetype`) | Mã Tham Chiếu Trong Bảng Skill | Hành Vi Thực Thi Trên Server (`Server Execution`) | Quy Tắc Khi Bị Choáng / Bị Ngắt Giữa Chừng (`Hard CC / Interrupt`) | Quy Tắc Khi Chết, Đổi Dimension Hoặc Mất Kết Nối (`Death / DimChange / Disconnect`) |
| :--- | :---: | :--- | :--- | :--- |
| **1. Tức Thời & Lướt**<br>(`Instant / Blink`) | `01. Instant` | Thời gian chuẩn bị rất ngắn (`0–4 ticks`). Kiểm tra Mana $\to$ Trừ Mana $\to$ Tạo Hitbox hoặc dịch chuyển ngay lập tức. | Nếu bị Stun/Freeze trong `1–4 ticks` khởi động trước khi đòn đánh tung ra: Hủy đòn đánh, đặt Cooldown ngắn `1.5s` (không mất toàn bộ CD dài). | Nếu chết/mất kết nối trước tick phát đòn: Hủy hoàn toàn, không sinh hitbox sau khi chết. |
| **2. Bắn Tuần Tự / Đa Tia**<br>(`Sequential / Multi-Ray`) | `03. Sequential`<br>`09. Multi-Point` | Bắn lần lượt 3–8 tia/mũi đạn cách nhau `2 ticks` mỗi mũi (`water_jet_needle`, `ice_shard_flurry`, `spatial_gate_barrage`). | Nếu bị Stun/Freeze hoặc bị `sound_ripple_dart` ngắt chiêu giữa chừng: Các mũi đạn đã bay đi vẫn giữ nguyên, các mũi chưa phóng bị hủy ngay lập tức. | Khi chết/đổi dimension/disconnect: Ngừng ngay vòng lặp phóng các tia còn lại và thu hồi cổng phóng. |
| **3. Trồi Mặt Đất & Tường Chắn**<br>(`Ground Eruption / Wall`) | `06. Ground Eruption`<br>`07. Organic`<br>`10. Emergence` | Quét bề mặt block hợp lệ dưới chân mục tiêu để trồi gai đá/rễ cây hoặc dựng tường `TemporaryBlockEntity`. | Nếu bị ngắt trước tick hoàn tất (`Cast Time` `4–12 ticks`): Hủy triệu hồi. Sau khi tường/thảm gai đã đặt xong trên mặt đất, choáng người chơi không làm mất tường. | Khi người chơi đổi dimension hoặc disconnect: Toàn bộ `TemporaryBlockEntity` do người đó tạo ra lập tức khôi phục (`restoreOriginalBlock()`) về block gốc. |
| **4. Giáng Trần Hạng Nặng**<br>(`Skyfall / Constellation`) | `05. Skyfall`<br>`14. Constellation` | Kỹ năng Ultimate có thời gian niệm dài (`18–35 ticks`), hiển thị vòng cảnh báo (`Telegraph`) trên mặt đất trước khi thiên thạch/cột sáng giáng xuống. | • **Trong `50%` thời gian niệm đầu:** Nếu bị Hard CC hoặc chết, kỹ năng bị ngắt, **hoàn trả `50%` Mana** và chỉ chịu **`30%` Cooldown**.<br>• **Sau khi thực thể thiên thạch đã tách khỏi tay người chơi:** Tiếp tục rơi xuống điểm chỉ định. | Nếu người chơi đổi dimension hoặc disconnect trong lúc đang niệm: Hủy ngay lập tức và xóa thực thể thiên thạch đang rơi để tránh nổ chunk không có chủ. |
| **5. Biến Đổi & Đàn Hồi Đệ Quy**<br>(`Transformation / Recursive`) | `08. Chain`<br>`11. Transformation`<br>`15. Recursive` | Đạn đạo biến đổi hình thái thành vòng lửa/lốc xoáy tách làm 4 lốc phụ hoặc lưu trữ sát thương (`chrono_paradox_reversal`). | Không bị hủy sau khi vật phóng đã rời tay người chơi; các bước nảy tia (`Chain`) tự dừng nếu không tìm thấy mục tiêu hợp lệ trong bán kính nảy. | Nếu mục tiêu đang gắn dấu ấn `chrono_paradox_reversal` chết trước khi hết `4.0s`, dấu ấn phát nổ sớm với lượng sát thương đã tích lũy rồi tự dọn dẹp. |
| **6. Treo Lơ Lửng & Trường Vùng**<br>(`Suspension / Zone / Summoning`) | `02. Environmental`<br>`04. Summoning`<br>`12. Suspension`<br>`13. Invisible` | Tạo vùng trường lực (`Sphere` / `Cylinder`) tồn tại `3.0s–5.0s` trên thế giới. | Choáng người chơi sau khi vùng đã hình thành không hủy vùng (vì các vùng này là `ZoneEntity` độc lập không phải channeling đứng yên). | Khi người chơi chết, đổi dimension hoặc disconnect: Mọi `ZoneEntity` đang hoạt động của người chơi đó được `discard()` ngay trong tick tiếp theo. |

### 7.2. Giới Hạn Hiệu Năng Phía Server (`Server Effect & Entity Limits` — `FINAL`)
Để bảo đảm Server giữ vững **`20.0 TPS` (`< 50ms / tick`)** ngay cả khi 10–20 người chơi giao tranh đồng thời trong hầm ngục hoặc Boss Arena:

| Tham Số Giới Hạn Kỹ Thuật (`Server Limit Key`) | Giá Trị Trần Cứng (`FINAL`) | Quy Tắc Thực Thi & Dọn Dẹp Trên Server (`Enforcement Rule`) |
| :--- | :---: | :--- |
| **1. Số Projectile ma pháp tối đa mỗi người chơi (`MaxActiveProjectilesPerPlayer`)** | **`12 Projectiles`** | Nếu người chơi sinh ra projectile thứ `13` khi vẫn còn `12` projectile đang bay, Server tự động `discard()` projectile cũ nhất (FIFO) của người chơi đó. Mọi projectile bắt buộc tự hủy sau tối đa `100 ticks` (`5.0s`) hoặc khi bay vào chunk chưa tải (`Unloaded Chunk`). |
| **2. Số mục tiêu tối đa mỗi đòn AoE (`MaxTargetsPerAoEScan`)** | **`16 Thực thể`**<br>*(Hoặc giới hạn riêng `1..12` của từng Skill)* | Mọi truy vấn `world.getOtherEntities()` của kỹ năng đều phải truyền hộp giới hạn `Box` chặt chẽ, lọc bỏ thực thể đã chết/khán giả và sắp xếp lấy tối đa `N <= 16` mục tiêu gần tâm nhất. Tuyệt đối không quét toàn bộ danh sách entity của thế giới. |
| **3. Số vùng hiệu ứng hoạt động đồng thời mỗi người chơi (`MaxActiveZonesPerPlayer`)** | **`2 Vùng (`ZoneEntity`)`** | Mỗi người chơi chỉ được duy trì tối đa `2` vùng hiệu ứng mặt đất/trường lực cùng lúc (ví dụ: 1 vùng Skill 2/3 + 1 vùng Skill 4). Khi tạo vùng thứ `3`, vùng cũ nhất kết thúc sớm. |
| **4. Số `TemporaryBlockEntity` tối đa mỗi người chơi (`MaxTempBlocksPerPlayer`)** | **`24 Khối / Người chơi`** | Khi dựng tường (`earth_bulwark_wall`, `ice_glacial_wall`) hoặc mặt đất cháy (`fire_meteor_cataclysm`), nếu tổng số khối tạm thời của người chơi vượt quá `24`, các khối cũ nhất lập tức hoàn nguyên về trạng thái gốc. Tuyệt đối không ghi đè các block có `BlockEntity` (Rương, Máy Magitech, Spawner) hoặc block nằm trong vùng bảo vệ/Bedrock. |
| **5. Giới hạn hạt Particle phía Client (`Client Particle Throttle`)** | **Tối đa `150 Particles / Skill` (Normal)<br>`400 Particles / Ult`** | Server chỉ gửi `1` gói tin sự kiện VFX gọn nhẹ (`SkillVfxS2CPayload` chứa tọa độ, hướng và `vfx_id`); toàn bộ việc tính toán hạt và lưới 3D thực hiện ở Client và tự động giảm `50%` mật độ hạt nếu FPS Client xuống dưới `45 FPS` hoặc có hơn `4` Ultimate nổ cùng lúc. |

---

## 8. BẢNG CÂN BẰNG ĐIỂM MẠNH, ĐIỂM YẾU & COUNTERPLAY CỦA 17 HỆ MA PHÁP (`17-SCHOOL BALANCE MATRIX`) — `LOCKED`

| STT | Hệ Ma Pháp | Điểm Mạnh Cốt Lõi (`Core Strengths`) | Điểm Yếu Cố Hữu (`Inherent Weaknesses`) | Cách Khắc Chế / Đối Phó (`Counterplay & Mitigation`) |
| :-: | :--- | :--- | :--- | :--- |
| **01** | **Hỏa (`fire`)** | Sát thương dồn và DoT diện rộng cao, dễ dọn bầy quái đông. | Thiếu kỹ năng cơ động thoát thân và không có lớp khiên/hồi máu tự thân. | Dùng kỹ năng Thủy/nhảy xuống nước để xóa `Burn`; giữ khoảng cách ngoài tầm `4.0m` của Skill 1 và né vòng cảnh báo `30 ticks` của Thiên Thạch. |
| **02** | **Thủy (`water`)** | Kiểm soát khoảng cách tốt, gắn `Wet` làm nền cho mọi phản ứng nguyên tố, xóa cháy cho đồng đội. | Sát thương đơn mục tiêu tức thời ở mức trung bình; phụ thuộc vào trạng thái `Wet`. | Dùng kỹ năng lướt/Blink thoát khỏi xoáy nước; tránh đứng成 hàng thẳng trước `water_tidal_wave`. |
| **03** | **Thổ (`earth`)** | Chống chịu mặt đất xuất sắc (`-12%` dmg, kháng knockback), dựng tường chặn đạn và làm choáng diện rộng. | Kém linh hoạt trên không; nội tại `earth_stone_anchor` vô hiệu khi bị hất tung hoặc đang nhảy/bơi. | Dùng kỹ năng hất tung/kéo lên không trung (`Gravity`, `Wind`) hoặc sát thương xuyên địa hình để vô hiệu hóa thế đứng của Thổ. |
| **04** | **Phong (`wind`)** | Nhịp độ ra chiêu nhanh nhất (`CD 0.8s`), độ cơ động cao (`wind_slipstream_dash`) và linh hoạt trên không. | Sát thương mỗi nhát thấp, mỏng manh trước các đòn dồn sát thương tức thì nếu bị khóa chân. | Sử dụng hiệu ứng `Rooted` (**Mộc**, **Ám**) hoặc `Grounded` (**Trọng Lực**) để khóa hoàn toàn khả năng lướt của Phong. |
| **05** | **Mộc (`plant`)** | Khả năng trụ đường bền bỉ nhất (hồi máu từ Skill 1 & Ult, vỏ cây `5% Max HP`, trói chân đa mục tiêu). | Tốc độ đạn chậm, thiếu sát thương dồn kết liễu tức thì; dây leo dễ bị lửa đốt. | Kích hoạt phản ứng lửa hoặc dùng hiệu ứng giảm hồi máu (`Poison + Blood`) để khắc chế khả năng hồi phục của Mộc. |
| **06** | **Lôi (`lightning`)** | Sát thương lan chuỗi (`Chain`) cực mạnh, có dịch chuyển tức thời (`Blink`) và dồn sát thương hồ quang `Voltage`. | Tầm nảy tia phụ thuộc vào mật độ mục tiêu; tiêu tốn Mana nhanh nếu spam liên tục. | Tách giãn đội hình không đứng gần nhau quá `5.0m` để ngắt chuỗi nảy tia; tránh để bản thân dính `Wet` khi đối đầu Lôi. |
| **07** | **Băng (`ice`)** | Khống chế làm chậm và đóng băng cứng (`Freeze`) mạnh nhất, có tường băng phòng ngự. | Thời gian hồi chiêu Skill 3 & 4 khá dài; sát thương phụ thuộc vào nhịp vỡ băng. | Sử dụng `light_purifying_bloom` để giải `Chill` trước khi bị đóng băng, hoặc dùng kỹ năng Âm Thanh/Hỏa phá vỡ tường băng. |
| **08** | **Kim (`metal`)** | Linh hoạt chuyển đổi công-thủ (`Guard` vs `Piercing Stance`), xuyên giáp cao, có lá chắn trên Ultimate. | Tầm khống chế ngắn (hình nón `10.0m`), giảm `5%` tốc độ chạy khi ở thế thủ `Guard Stance`. | Thả diều (`Kite`) từ tầm xa `>20m` bằng các hệ cấu rỉa hoặc dùng sát thương phép thuật/ăn mòn axit để vượt qua lớp giáp vật lý. |
| **09** | **Độc (`poison`)** | Khắc chế các mục tiêu giáp dày và máu trâu nhờ trừ `10%–15%` giáp và nổ lây nhiễm theo `% HP` mất đi. | Sát thương cần thời gian thẩm thấu (`3.0s–5.0s`), yếu trước các thực thể vô cơ/bất tử miễn nhiễm độc. | Dùng kỹ năng thanh tẩy (`Light`) xóa debuff trước khi mất đủ `15% HP` kích nổ `poison_epidemic_burst`; bước ra khỏi vùng mưa axit. |
| **10** | **Quang (`light`)** | Tầm bắn tia xa (`24.0m`), hỗ trợ đồng đội xuất sắc (hồi máu, xóa debuff) và có bảo hiểm cứu mạng `light_last_bastion`. | Không có kỹ năng cơ động; ICD nội tại cứu mạng rất dài (`900.0s`). | Ép giao tranh làm tiêu hao `light_last_bastion` trước, sau đó dồn sát thương trong cửa sổ `15 phút` khi nội tại đang hồi. |
| **11** | **Ám (`shadow`)** | Khả năng mở giao tranh bất ngờ (`Ambush Stance` `+12%` dmg), trói chân và gây nhiễu tầm nhìn/độ chính xác. | Sau đòn đánh đầu tiên làm lộ diện, nội tại không còn cộng sát thương trong giao tranh kéo dài. | Dùng kỹ năng gắn `Glowing` (`light_beam_lance`) hoặc `Echo Stance` (**Âm Thanh**) để phát hiện sớm vị trí của hệ Ám. |
| **12** | **Âm Thanh (`sound`)**| Chuyên gia phản chế: ngắt chiêu nhanh (`CD 0.9s`), giảm `50%` sát thương đạn đạo và phá khiên/phá băng. | Tầm đánh Skill 1 ngắn (`12.0m`), không có kỹ năng dịch chuyển hay hồi phục. | Sử dụng các kỹ năng càn quét cận chiến hoặc vùng nguy hiểm mặt đất (không phải projectile) để vượt qua `sound_barrier_wall`. |
| **13** | **Huyết (`blood`)** | Càng đánh ở ngưỡng máu thấp càng lì đòn (`blood_sanguine_instinct`), chuyển `20%` sát thương nhận vào sang mục tiêu bị trói dây máu. | Phải mạo hiểm giữ máu thấp (`<30% HP`) mới kích hoạt nội tại; dây máu tự đứt nếu mục tiêu chạy quá `16.0m`. | Kéo giãn khoảng cách `>16.0m` để làm đứt `blood_tether_curse`, hoặc dùng phản ứng giảm hồi máu + dồn Burst kết liễu từ trên ngưỡng `30% HP`. |
| **14** | **Trọng Lực (`gravity`)**| Kiểm soát vị trí chiến trường tuyệt đối (đẩy lùi, treo lơ lửng, hút lỗ đen, ghì xuống sàn `Grounded`). | Chi phí Mana và Cooldown của Skill 3 & 4 cao (`17s` / `70s`); thời gian niệm Ultimate dài (`26 ticks`). | Giữ kỹ năng Blink/Hoán đổi tọa độ hoặc dùng `earth_stone_anchor` / `Anchor Stance` để kháng lực kéo của lỗ đen. |
| **15** | **Không Gian (`spatial`)**| Xuyên giáp cực cao (`20%–30%`), đột biến vị trí bằng `spatial_swap_matrix` và dồn sát thương đa cổng. | Chi phí Mana gốc cao; `spatial_swap_matrix` yêu cầu tầm nhìn thẳng (`Line of Sight`). | Dùng tường chắn (`earth_bulwark_wall`, `ice_glacial_wall`) hoặc khói mù che khuất `Line of Sight` để chặn hoán đổi tọa độ. |
| **16** | **Thời Gian (`chrono`)** | Tầm bắn tỉa rất xa (`26.0m`), làm chậm đạn đạo `50%`, hoàn trả Cooldown từ nội tại và nổ sát thương trễ `Paradox Reversal`. | Đòi hỏi căn thời gian (`6–30 ticks` Cast Time) và tích đủ `3 Temporal Charge`; không có hồi máu hay khiên cứng. | Ngừng dồn sát thương vào mục tiêu hoặc rút lui trong `4.0s` khi thấy dấu ấn `chrono_paradox_reversal` để giảm thiểu lượng nổ trả lại. |
| **17** | **Hỗn Mang (`chaos`)** | Sát thương gốc trên từng chiêu lớn, giảm kháng mục tiêu và tạo áp lực đa dạng từ chu kỳ `3 Entropy`. | Chi phí Mana và Cooldown nặng nhất trong 17 hệ; hiệu ứng `chaos_entropy_cycle` luân chuyển 1 trong 3 dạng không thể chọn cố định. | Ngắt nhịp giao tranh quá `5.0s` để làm suy giảm điểm `Entropy` của đối phương; né tránh bẫy `chaos_rift_trap` trên mặt đất. |

---

## 9. BẢNG KIỂM THỬ NGHIỆM THU 10 KỊCH BẢN BIÊN (`10-SCENARIO EDGE-CASE TEST MATRIX`) — `LOCKED`

| STT | Hạng Mục Kiểm Thử (`Test Scenario`) | Điều Kiện Kiểm Thử Bắt Buộc Trên Server (`Preconditions & Action`) | Kết Quả Nghiệm Thu Mong Đợi (`PASS CRITERIA`) |
| :-: | :--- | :--- | :--- |
| **01** | **Đổi hệ Radial Wheel & Vòng đời Nội tại** | Đang có `80 Voltage` (Lôi) hoặc `Piercing Stance` (Kim) rồi đổi sang Hỏa trên `Radial Wheel`. | Passive Lôi ngừng tích điện và bắt đầu decay; Stance Kim reset về `Guard Stance`; Hỏa kích hoạt `fire_ember_affinity`; khóa đổi hệ `0.5s`. |
| **02** | **Chống spam đổi `Type B Manual Stance`** | Bấm liên tục phím đổi Stance (`[TBD-02-04]`) trên Kim (`6.0s`), Ám (`8.0s`), Âm Thanh (`6.0s`), Trọng Lực (`7.0s`) hoặc bấm khi đang Cast/bị Freeze. | Server từ chối gói tin khi chưa hết Cooldown hoặc khi đang Cast/Freeze; tuyệt đối không bao giờ nhận cả 2 trạng thái cùng lúc. |
| **03** | **Không đủ Mana (`Insufficient Mana`)** | Khi `CurrentMana = 10`, bấm thi triển kỹ năng có `EffectiveManaCost = 14`. | Server từ chối nguyên tử: Kỹ năng không tung ra, `CurrentMana` giữ nguyên `10`, kỹ năng không vào Cooldown, không cộng Charge Type D, gửi cảnh báo HUD. |
| **04** | **Mục tiêu miễn nhiễm & Chống farm Dummy** | Đánh liên tục vào `spirit_training_dummy`, thực thể bất tử hoặc quái miễn nhiễm Độc/Chảy máu bằng hệ Lôi, Thời Gian, Hỗn Mang, Huyết, Độc, Mộc. | Trên Dummy/Bất tử: Không cộng `Voltage`/`Temporal Charge`/`Entropy` và không hồi máu Huyết/Mộc. Trên quái miễn nhiễm Độc: Sát thương gốc vẫn tính theo kháng tính nhưng không gắn `acid_corrosion`/`bleeding`. |
| **05** | **Mục tiêu chết giữa lúc đang Cast / Đang gắn dấu ấn** | Đang niệm kỹ năng hoặc vừa gắn `blood_tether_curse` / `chrono_paradox_reversal` lên mục tiêu thì mục tiêu bị đồng đội tiêu diệt. | Dây máu `blood_tether_curse` tự ngắt an toàn không gây `NullPointerException`; `chrono_paradox_reversal` kích nổ sớm tại vị trí xác rồi giải phóng bộ nhớ. |
| **06** | **Chunk Unload & Giới hạn `TemporaryBlockEntity`** | Bắn projectile bay vào vùng chunk chưa tải (`Unloaded Chunk`) hoặc dựng liên tiếp quá `24` khối tường đá/băng rồi chạy xa làm unload chunk. | Projectile chạm biên chunk chưa tải tự `discard()` ngay; khối thứ `25+` tự động hoàn nguyên khối cũ nhất; khi chunk unload/reload hoặc server tắt, mọi `TemporaryBlockEntity` hoàn nguyên 100% về block gốc. |
| **07** | **Chết / Logout / Đổi Dimension giữa lúc Cast** | (a) Đang trong ICD `900s` của `light_last_bastion` rồi relog/tự sát.<br>(b) Đang niệm `fire_meteor_cataclysm` (`30 ticks`) thì bước qua cổng chiều không gian hoặc mất kết nối. | (a) ICD `900s` giữ nguyên theo `world.getTime()`; Charge xóa về `0`.<br>(b) Quá trình niệm bị hủy ngay lập tức, xóa thực thể thiên thạch/vùng `ZoneEntity` ở dimension cũ. |
| **08** | **Multiplayer Latency cao & Chống giả mạo gói tin** | Client có ping `250ms` gửi gói tin thi triển kỹ năng liên tục hoặc gửi tọa độ mục tiêu cách xa `50m` cho kỹ năng tầm `4.0m`. | Server kiểm tra lại khoảng cách thực tế (`<= Range + 1.5m` dung sai trễ mạng), kiểm tra Cooldown và Mana hoàn toàn trên Server; từ chối mọi tọa độ ngoài tầm hợp lệ. |
| **09** | **Boss Diminishing CC & Chuyển Phase** | Tổ đội liên tục tung `ice_absolute_zero`, `earth_continental_fracture`, `sound_cacophony_ruin` lên cùng 1 Đại Trùm trong cửa sổ ngắn. | Thời lượng CC giảm đúng bậc `100% -> 50% -> 25% -> Miễn nhiễm hoàn toàn trong 8.0s`; không làm kẹt máy trạng thái chuyển Phase của Boss. |
| **10** | **Nhiều người chơi cùng kích hoạt Reaction & Cứu mạng** | (a) 4 người chơi cùng bắn Thủy + Lôi + Băng vào 1 mục tiêu trong cùng 1 tick.<br>(b) Người chơi có đủ 3 nguồn cứu mạng và Last Stand shield nhận đòn chí tử. | (a) Mục tiêu chỉ kích hoạt **duy nhất 1 phản ứng đầu tiên** rồi vào ICD phản ứng `3.0s`.<br>(b) Chỉ kích hoạt đúng Bước 1 (`light_last_bastion`), bảo toàn nguyên vẹn 2 nguồn cứu mạng còn lại. |

---

## 10. LIÊN KẾT PHỤ THUỘC CHÉO (CROSS-DOCUMENT DEPENDENCIES)

- **Tổng mục lục, Lộ trình 8 Phase & Quy chuẩn toàn dự án:** Tham chiếu `./00_MASTER_INDEX.md`.
- **Lore 17 Hệ Ma Pháp, Cây Phả Hệ & 4 Đại Thế Lực:** Tham chiếu `./01_GAME_LORE_AND_WORLD_SETTING.md`.
- **Kinh tế Mana, Global Mana Cost Reduction Cap `40%`, Bão hòa `instant_mana_capsule` & Radial Wheel:** Tham chiếu `./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md`.
- **28 Vũ khí (10 Archetypes), 17 Công cụ sinh tồn, 38 Phụ gia Magitech (7 nhóm) & Global Combat Caps:** Tham chiếu `./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md`.
- **216 Vật phẩm (`001`–`216`) & Linh Hạch đột phá:** Tham chiếu `./05_MATERIALS_AND_ITEM_CATALOG.md`.
- **19 Khối máy móc/chức năng, 5 Mô-đun nâng cấp máy & Trận đài:** Tham chiếu `./06_BLOCKS_AND_MAGITECH_MACHINES.md`.
- **Kháng tính quái vật, Boss Diminishing CC & Hệ thống Linh Thú (`Spirit Beast`):** Tham chiếu `./08_ENTITIES_MOBS_AND_BEAST_TAMING.md`.
- **Quy tắc cải tiến bắt buộc (`IMP-001`..`IMP-006`):** Tham chiếu `./11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`.

---

## 11. NHẬT KÝ THAY ĐỔI (CHANGE LOG)
- **v2.2.0 (`IMPLEMENTATION READY BASELINE`):** Tách bạch 3 trạng thái (`Design Status`, `Parameter Status`, `Implementation Status`); đồng bộ số lượng chuẩn toàn cục (`28 Vũ khí (10 Archetypes)`, `17 Công cụ sinh tồn`, `38 Phụ gia Magitech (7 nhóm)`, `216 Vật phẩm (001–216)`, `19 Khối máy móc/chức năng`, `5 Mô-đun nâng cấp máy`, `Linh Thú (Spirit Beast)`) và đường dẫn tương đối; bổ sung `SkillDefinition Schema` chuẩn hóa và `Role Dictionary` 8 vai trò cùng bảng ngân sách Tier; bổ sung `Elemental Reaction Matrix` (6 phản ứng chuẩn + ICD `3.0s`/mục tiêu) và `Status Effect Registry` (11 hiệu ứng chuẩn); bổ sung `Cast Mechanism & Interrupt Contract` và `Server Effect & Entity Limits` (`Max 12 Projectiles`, `Max 16 AoE Targets`, `Max 24 TempBlocks/player`); chuẩn hóa quy tắc đầy đủ cho `Type B Manual Stance` (`6.0s–8.0s`, Lv 750 giảm `1.0s`, keybind `[TBD-02-04]`); bổ sung Bảng Cân bằng 17 Hệ và mở rộng Bảng Kiểm thử lên đủ 10 kịch bản biên.
- **v2.1.0:** Tái thiết kế toàn bộ 17 Nội tại theo 4 Kiến trúc (`Type A Always Active`, `Type B Manual Stance`, `Type C Conditional Reaction`, `Type D Accumulation`) đúng từng chữ của Mục 2.3–2.4 File `11`; xóa bỏ perk Mastery giảm ICD nội tại (`IMP-005`); loại bỏ `Tier Multiplier` khỏi công thức sát thương mặc định và cân bằng lại toàn bộ 68 kỹ năng theo Role (`IMP-006`).

