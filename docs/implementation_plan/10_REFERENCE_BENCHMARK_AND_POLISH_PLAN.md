# ARCANA WORLD (`v2.2.0`) — TÀI LIỆU THAM KHẢO KIẾN TRÚC & KẾ HOẠCH TỐI ƯU TOÀN DIỆN UI, ICON, ANIMATION, VFX, SFX & DATA-DRIVEN (`10_REFERENCE_BENCHMARK_AND_POLISH_PLAN`)

**Phiên bản tài liệu:** `2.2.0` — Deep Reference Benchmark & Polish Architecture Blueprint  
**Mục tiêu nền tảng:** Minecraft Java Edition `1.21.1` · Fabric · Java `21` · Namespace `arcanaworld`  
**Trạng thái:** `PLANNING / REFERENCE DOCS ONLY` *(Chưa chỉnh sửa mã nguồn — Tuân thủ 100% SSOT `docs/integrated_rework/`)*  
**Nguồn tham chiếu kỹ thuật (Chỉ học tư duy thiết kế & kiến trúc — Tuyệt đối không sao chép code/asset):**
1. **SpellPower** (`ZsoltMolnarrr/SpellPower`)
2. **Spell Engine** (`ZsoltMolnarrr/SpellEngine`)
3. **Iron's Spells 'n Spellbooks** (`iron431/irons-spells-n-spellbooks`, `1.19.2+`)

---

## 1. PHÂN TÍCH CHUYÊN SÂU & ÁNH XẠ KIẾN TRÚC TỪ 3 MOD THAM CHIẾU

Mục tiêu của phần phân tích này là rút ra các mẫu thiết kế (**Design Patterns**) đã chứng minh hiệu quả trong thực tế ở 3 mod phép thuật hàng đầu Minecraft, sau đó chuyển hóa thành kiến trúc riêng của **Arcana World** sao cho khớp 100% với **Dual-Gate Loadout**, **17 Hệ Ma Pháp**, **4 Kiểu Nội Tại (`Type A/B/C/D`)**, **28 Vũ Khí (10 Archetypes)**, **19 Khối Magitech** và các trần cứng **Global Combat Caps**.

### 1.1. Bảng So Sánh & Chuyển Hóa Kiến Trúc

| Mod Tham Chiếu | Cơ Chế Nổi Bật | Điểm Mạnh Cốt Lõi Về UX & Kỹ Thuật | Ánh Xạ Vào **Arcana World (`v2.2.0`)** *(Tự Thiết Kế 100%)* |
| :--- | :--- | :--- | :--- |
| **SpellPower** | • Tách thuộc tính sức mạnh theo từng hệ (`Spell Power`, `Spell Haste`, `Crit`) thành lớp `EntityAttribute` / modifier độc lập.<br>• Tách riêng công thức scale khỏi dữ liệu gốc của kỹ năng. | • Dễ cân bằng: chỉnh vũ khí/nhẫn/enchant không cần sửa từng skill.<br>• Tránh phình to công thức và tránh nhân chồng chéo ngoài ý muốn. | • Chuẩn hóa lớp tính toán `SchoolPowerModifier` + `Mastery` gắn với `ManaEconomyManager` và `GlobalCombatCapValidator`.<br>• Tuân thủ `IMP-006`: **không nhân Tier Multiplier**, khóa cứng **CDR $\le 35\%$**, **Mana Cost Reduction $\le 40\%$**, **Armor Pen $\le 40\%$**, **Damage Resistance $\le 75\%$**. |
| **Spell Engine** | • **100% Data-Driven `spell.json`**: Định nghĩa `cast`, `targeting`, `delivery`, `impact`, `sound`, `particles` qua JSON & Datapack `/reload`.<br>• **HUD Cast Bar & Spell Hotbar**: Thanh niệm chiêu mượt, thanh skill tách riêng khỏi hotbar item vanilla, báo lỗi cast gọn nhẹ.<br>• **Target Outline & Ground Indicator**: Tô rõ mục tiêu đang khóa hoặc vùng AoE sắp rơi.<br>• **Multi-Stage Audio**: Tách `windup -> loop -> release -> impact` kèm biến thiên `pitch`. | • Người chơi hiểu ngay kỹ năng đang niệm bao lâu, nhắm trúng ai, khi nào ra đòn.<br>• Hỗ trợ tinh chỉnh thông số nhanh mà không cần compile lại toàn bộ mod.<br>• Âm thanh có chiều sâu và phản hồi xúc giác rõ ràng. | • Đưa **68 kỹ năng** vào `data/arcanaworld/skills/<school>/<skill_id>.json` (`TASK-P3-04`) đúng schema `docs/schemas/skill.schema.json`.<br>• Xây **Dynamic Cast Bar** cho `cast_ticks > 0` có vạch mốc `50%` (ngưỡng hoàn trả 50% Mana khi ngắt chiêu).<br>• Xây **5-Slot Dual-Gate HUD** + **Ground Telegraph Decal** dùng chung cho Skill 3/Ultimate và 3 Boss.<br>• Xây **ArcanaSoundProfile 4 pha** (`windup`, `cast`, `travel`, `impact`). |
| **Iron's Spells 'n Spellbooks** | • **Non-Pausing Radial Spell Wheel**: Giữ phím mở vòng tròn chọn phép mà không làm dừng game.<br>• **Active Status / Recast / Duration Bars**: Hiện trạng thái kỹ năng đang duy trì/tái kích hoạt.<br>• **Transparent Silhouette Icons**: Icon nền trong suốt, hình khối sắc nét, không đóng khung vuông tối đồng loạt.<br>• **3D Spell Entities & Stations**: Chiêu lớn dùng thực thể/hình khối 3D + âm thanh lực mạnh; trạm chế tác (`Arcane Anvil`, `Scroll Forge`) có UI trực quan, hỗ trợ JEI/EMI. | • Nhịp chiến đấu liền mạch (không bị khựng vì mở menu).<br>• Icon đọc được ngay lập tức ở `16×16` và `24×24`, không bị lẫn thành các ô vuông giống nhau.<br>• Trạm chế tác có bản sắc riêng, người chơi dễ tra cứu công thức. | • Hoàn thiện **Radial School Wheel** (giữ phím `G` — `DECISION C OWNER APPROVED`, giữ nguyên Skill 2 = `R`, tối đa 5 hệ thức tỉnh, `CD 0.5s`, không pause game).<br>• Xây **Passive Status Widget** hiển thị trực quan `Type B Manual Stance + CD 6–8s`, `Type D Charge`, `Type C ICD` *(xóa bỏ hoàn toàn thanh `Heat`/`Flow` cũ)*.<br>• Nâng cấp **68 Skill Icons + 28 Weapon Icons + 17 Tool Icons + 19 Block Icons** sang **Transparent Silhouette (`32×32 RGBA`, `alpha = 0`)**.<br>• Nâng cấp UI `magitech_anvil` (QTE), `arcana_terminal` (3-Tab), `induction_smelter` / `hydraulic_densifier` / `alchemical_centrifuge` + tích hợp REI/EMI/JEI. |

---

## 2. KIẾN TRÚC DATA-DRIVEN CHO 68 KỸ NĂNG (`TASK-P3-04`)

### 2.1. Cấu Trúc Thư Mục & Hợp Đồng Schema
- Đường dẫn chuẩn: `src/main/resources/data/arcanaworld/skills/<school>/<skill_id>.json` (tổng **68 file** cho 17 hệ $\times$ 4 slot).
- Mọi file JSON phải vượt qua validation theo `docs/schemas/skill.schema.json`.
- Các trường bắt buộc của SSOT (`FINAL` / `STARTING_VALUE`):
  - `skill_id` *(string, pattern `^arcanaworld:[a-z0-9_]+$`)*
  - `school_id` *(enum 17 hệ `arcanaworld:<school>`)*
  - `tier` *(integer `1..4`, Ultimate = `4`)*
  - `slot_index` *(integer `1..4`)*
  - `primary_role` *(enum `SINGLE_TARGET_CADENCE`, `BURST`, `SUSTAIN`, `MOBILITY`, `CONTROL`, `DEFENSE_BARRIER`, `UTILITY`, `SUMMON_ZONE`, `ULTIMATE`)*
  - `secondary_role` *(nullable string)*
  - `cast_type` *(enum `INSTANT`, `ENVIRONMENTAL`, `SEQUENTIAL`, `SUMMONING`, `SKYFALL`, `GROUND_ERUPTION`, `ORGANIC`, `CHAIN`, `MULTI_POINT`, `EMERGENCE`, `TRANSFORMATION`, `SUSPENSION`, `INVISIBLE`, `CONSTELLATION`, `RECURSIVE`)*
  - `target_type` *(enum `SELF`, `SINGLE_RAY`, `PROJECTILE`, `CONE`, `LINE_BOX`, `SPHERE_AOE`, `CYLINDER_ZONE`, `GROUND_TARGET`)*
  - `mana_cost` *(`0..250`)*, `cooldown_seconds` *(`0.5..120.0`)*, `cast_ticks` *(`0..100`)*, `range_meters` *(`0.0..64.0`)*, `base_damage` *(`0.0..100.0`)*, `max_targets` *(`1..16`)*
  - `status_effects`, `interrupt_rule` *(`NONE`, `CANCEL_ON_HARD_CC`, `CANCEL_ON_DAMAGE_OR_CC`)*, `parameter_status` *(`FINAL`, `STARTING_VALUE`, `TBD`)*.

### 2.2. Khối Mở Rộng Trình Diễn (Presentation Layer — Client Optional)
Học theo cấu trúc tách lớp của **Spell Engine**, ngoài các trường gameplay trên, phần trình diễn được đóng gói sạch vào khối `presentation` (hoặc ánh xạ qua `skill_id` tại `ArcanaPresentationRegistry`) để không làm nhiễu `skill.schema.json`:
```json
{
  "skill_id": "arcanaworld:fire_meteor_cataclysm",
  "school_id": "arcanaworld:fire",
  "tier": 4,
  "slot_index": 4,
  "primary_role": "ULTIMATE",
  "secondary_role": "BURST",
  "cast_type": "SKYFALL",
  "target_type": "GROUND_TARGET",
  "mana_cost": 115,
  "cooldown_seconds": 38.0,
  "cast_ticks": 30,
  "range_meters": 24.0,
  "base_damage": 28.0,
  "max_targets": 12,
  "interrupt_rule": "CANCEL_ON_HARD_CC",
  "parameter_status": "FINAL",
  "presentation": {
    "cast_pose": "TWO_HAND_SKYWARD_CHANNEL",
    "telegraph_decal": "METEOR_TARGET_RING",
    "vfx_id": "arcanaworld:fire_meteor_cataclysm",
    "sfx_profile": {
      "windup": "arcanaworld:skill.fire.windup",
      "cast": "arcanaworld:skill.fire.cast",
      "travel": "arcanaworld:skill.fire.travel",
      "impact": "arcanaworld:skill.fire.impact_heavy"
    }
  }
}
```

### 2.3. Quy Tắc `/reload` & Bảo Vệ Cân Bằng Phía Server
1. `ArcanaDataLoaders` đăng ký `SimpleSynchronousResourceReloadListener` cho thư mục `skills/`.
2. Khi reload trên Server, mọi thông số gameplay đều phải đi qua `GlobalCombatCapValidator`:
   - Không cho phép vượt trần `cooldown_seconds`, `mana_cost`, `max_targets`, `range_meters`.
   - Đồng bộ lại định nghĩa cần thiết cho Client khi đăng nhập hoặc sau `/reload` (Server-Authoritative).

---

## 3. ĐẶC TẢ HỆ THỐNG GUI, HUD & RADIAL WHEEL (`Minecraft 1.21.1`)

### 3.1. Nguyên Tắc Bố Cục An Toàn Trên Mọi `GUI Scale`
- Không bao giờ vẽ đè lên **Vanilla Hotbar (`182×22` ở chính giữa đáy)**, **Hearts/Armor/Hunger/XP Bar**, hoặc **BossBar ở đỉnh màn hình**.
- Toàn bộ text dài (đặc biệt bản địa hóa tiếng Việt có dấu) bắt buộc dùng `textRenderer.wrapLines(text, maxWidth)` hoặc `drawClippedLine(...)` — **tuyệt đối không để chữ tràn khung** (như lỗi đã sửa ở `ArcanaIdCardScreen`).

### 3.2. Combat HUD (`ArcanaHudOverlay` — `TASK-P11-01`, `TASK-P11-02`)
```
┌──────────────────────────────────────────────────────────────────────────────┐
│ [GÓC TRÁI DƯỚI / TRÊN HOTBAR]                                                │
│  ┌──────────────────────┐   [Passive Badge: Type B Stance / Type D Charge]   │
│  │ MANA: 145 / 200 [OOC]│   (Nháy viền ĐỎ 0.4s khi cast trượt do thiếu Mana) │
│  └──────────────────────┘                                                    │
│                                                                              │
│ [CHÍNH GIỮA - PHÍA TRÊN HOTBAR / XP BAR]                                     │
│  ┌───────────────────────────────────────────────────────────┐               │
│  │  ✦ Hỏa Ngục Thiên Thạch (1.2s)        [50% Refund Marker] │  <-- Cast Bar │
│  └───────────────────────────────────────────────────────────┘               │
│                                                                              │
│ [PHẢI HOTBAR VANILLA — 5-SLOT DUAL-GATE SKILL BAR]                           │
│  [ Q: S1 ]  [ R: S2 ]  [ F: S3 ]  [ Z: ULT ]    │  [ C: Weapon Slot 5 🔒 ]   │
│   (Phủ tối theo % Cooldown còn lại + chữ số giây khi CD >= 1s)               │
└──────────────────────────────────────────────────────────────────────────────┘
```
1. **Thanh Mana Tinh Gọn:**
   - Hiển thị `CurrentMana / TotalMaxMana`, nhãn trạng thái `OOC` (xanh ngọc) hoặc `COMBAT (8.0s)` (hổ phách).
   - Khi nhận sự kiện thiếu Mana từ Client/Server, kích hoạt `lowManaFlashTicks = 8` (`0.4s`) làm viền thanh Mana nháy đỏ kèm âm thanh nhẹ `arcanaworld:ui.mana_depleted`.
2. **5-Slot Dual-Gate Skill Bar:**
   - Ô 1–4 hiển thị icon Transparent Silhouette của 4 kỹ năng thuộc **Hệ Đang Kích Hoạt (`Active School`)**; Ô 5 hiển thị icon Vũ khí đang cầm (phủ icon ổ khóa mờ nếu người chơi chưa đạt **Core Realm 4**).
   - Lớp phủ Cooldown: Vẽ vùng tối trượt từ trên xuống theo tỷ lệ `remainingTicks / totalCooldownTicks`, kèm số đếm `1.5s` / `12` căn giữa sắc nét.
   - Đang trong trạng thái niệm hoặc bị khống chế cứng (`Hard CC`): hiển thị viền cảnh báo nhẹ ở ô tương ứng.
3. **Passive Status Widget:**
   - **Type A:** Hiển thị biểu tượng cộng dồn/hào quang bị động.
   - **Type B (Manual Stance):** Hiển thị tên Stance hiện tại (VD: `Guard` vs `Piercing`) + vòng tròn/số đếm `CD 6–8s` của phím chuyển thế (`V`).
   - **Type C (ICD):** Hiển thị thanh hồi nội tại (`ICD`) khi vừa kích hoạt hiệu ứng.
   - **Type D (Charge):** Hiển thị các nấc điểm tích lũy (`0..3` hoặc thanh `0..100`).
4. **Dynamic Cast Bar:**
   - Chỉ xuất hiện khi `cast_ticks > 0`.
   - Có **vạch mốc `50%`** rõ ràng trên thanh tiến trình: trước `50%` nếu bị ngắt/hủy sẽ hoàn trả `50% Mana` theo SSOT; sau `50%` chuyển sắc vàng/cam báo sắp phát chiêu.

### 3.3. Radial School Wheel (`G` Hold — `DECISION C OWNER APPROVED`)
- **Tương tác:** Giữ phím `G` (có thể đổi tự do trong Controls; không đổi Skill 2 = `R`) để mở vòng tròn chọn hệ **không pause game**, thả phím để xác nhận.
- **Số lát cắt:** Tự động chia đều theo số hệ đã thức tỉnh của người chơi (`1..5` lát cắt — tối đa 5 hệ).
- **Thuật toán chọn góc:** Tính vector từ tâm màn hình tới con trỏ chuột `(dx, dy)`, nếu `hypot(dx, dy) > deadzoneRadius (18px)` thì lấy góc `atan2(dy, dx)` quy đổi ra chỉ số lát cắt `0..N-1`; phóng to nhẹ lát cắt đang trỏ + hiện tên hệ và số skill khả dụng ở tâm vòng tròn.
- **Mạng & Chống Spam:** Khi thả phím và chọn hệ khác hệ hiện tại, gửi `c2s_select_active_school` (bảo vệ bằng `CD 0.5s` phía Server).

### 3.4. Giao Diện Máy Móc Magitech & Dịch Vụ (`Screen GUIs`)
- **`magitech_anvil` (Đe Thủy Lực — QTE):** Thanh nhịp đập búa hiển thị vùng **Đỏ / Vàng / Xanh** rõ ràng, hiển thị trạng thái phôi Đỏ Rực (`1200°C–1500°C`) và 3 khe Phụ gia (`1..3`) chống rút trộm.
- **`arcana_terminal` / `NpcThreeTabScreen`:** Bố cục **3 Tab (`Service / Quotas / Vault`)** thay hoàn toàn các lệnh chat dài dòng, hiển thị số dư `₳` atomic và hạn mức hàng ngày.
- **Bộ Ba Sản Xuất (`induction_smelter`, `hydraulic_densifier`, `alchemical_centrifuge`):** Hiển thị rõ 2 khe Mô-đun Nâng Cấp (`IMP-015`), mức tiêu thụ `Mana/s` từ `mana_pylon_node`, thanh nhiệt/tiến trình và hỗ trợ tra cứu công thức qua **REI / EMI / JEI**.

---

## 4. QUY CHUẨN MỸ THUẬT ICON & ASSET (`TRANSPARENT SILHOUETTE`)

Học hỏi điểm mạnh lớn nhất về mặt nhận diện thị giác của **Iron's Spells 'n Spellbooks** và **Spell Engine**:

### 4.1. Quy Chuẩn Kỹ Thuật Chung Cho Icon
1. **Không đóng khung vuông tối đồng loạt:** Nền xung quanh bắt buộc **trong suốt 100% (`alpha = 0`)**.
2. **Kích thước & Vùng An Toàn:**
   - Skill Icons: `32×32 RGBA` (padding tối thiểu `2px` mỗi cạnh để khi scale xuống `16×16` hoặc `24×24` trong HUD vẫn sắc nét).
   - Weapon / Tool / Item Icons: `16×16` hoặc `32×32 RGBA` (không dùng nội suy mờ; giữ pixel/silhouette sắc cạnh).
3. **Độ Tương Phản & Đường Viền:**
   - Dùng **1px dark outline** (màu tối cùng tông hệ, ví dụ `#1C0906` cho Fire, `#081826` cho Water) bao quanh silhouette chính để icon nổi bật trên cả nền sáng lẫn nền tối.
4. **Phân Cấp Thị Giác Slot 1–4:**
   - **Slot 1–3 (Normal Skills):** Silhouette đơn giản, 1–2 khối chính dễ đọc trong `0.2s` liếc mắt (VD: lưỡi chém lửa, 3 mũi tên nước, khiên đất, tia sét đơn).
   - **Slot 4 (Ultimate):** Có thêm **hào quang / vòng ma pháp phát sáng mềm** phía sau silhouette chính để người chơi nhận diện ngay chiêu cuối.

### 4.2. Phân Biệt Silhouette Cho 28 Vũ Khí (10 Archetypes), 17 Công Cụ & 19 Khối
- **10 Archetypes Vũ Khí:** Mỗi Archetype phải có góc nghiêng và tỷ lệ thân khác nhau rõ rệt trong `16×16`/`32×32` (VD: `Heavy Impact` bản rộng nặng đầu; `Reach & Zoning` cán dài vượt đường chéo; `Ranged Precision` nòng dài có ống ngắm; `Spell Catalyst` pháp trượng/cầu nổi phát sáng).
- **17 Công Cụ Sinh Tồn & 19 Khối Magitech:** Đồng bộ bảng màu **Obsidian-Navy (`#0E1624`) + Vàng Đồng (`#D4AF37`) + Lõi Cyan (`#42CFFF`)** đặc trưng của **Magitech Arcana World**.

---

## 5. PIPELINE ANIMATION, VFX 3D ĐA TẦNG & SFX 4 PHA

### 5.1. Client Cast Pose & Weapon Animation (`SkillCastPoseFeedback`)
- Bổ sung lớp điều khiển tư thế tay góc nhìn thứ nhất & thứ ba tương thích Fabric Vanilla (không phụ thuộc cứng mod animation ngoài, nhưng thiết kế interface sạch để có thể hook mở rộng nếu cần):
  - **Pha `windup`:** Nâng tay cầm pháp khí/vũ khí lên hoặc thu về sau tương ứng `cast_ticks`.
  - **Pha `release`:** Đưa tay dứt khoát về phía trước tại tick phát chiêu.
  - **Pha `recovery`:** Trả tay về trạng thái nghỉ mượt trong `4–6 ticks`.
- **Weapon Swap Interrupt:** Nếu người chơi đổi ô Hotbar giữa đòn đánh vũ khí hoặc `Slot 5` special, lập tức hủy `SlashRibbonTrail`, pose animation và âm thanh `windup` ở tick chuyển slot.

### 5.2. VFX 3D Đa Tầng, Easing & Ngân Sách Hiệu Năng
1. **Bộ Hàm Nội Suy (`VfxRenderUtils`):** Chuẩn hóa `EaseOutCubic`, `EaseInBack`, `EaseOutExpo`, `EaseInOutSine` để mọi hiệu ứng (hố đen co sập `gravity_event_horizon`, thiên thạch rơi `fire_meteor_cataclysm`, nhát chém không gian `spatial_reality_severance`) có gia tốc và độ nặng vật lý.
2. **Vệt Chém 3D (`SlashRibbonTrail`):** Sinh dải lưới tam giác theo cung vung vũ khí của 10 Archetypes, khớp đúng `Reach` thực tế (`2.4–4.5m`).
3. **Ground Telegraph Decal:** Vòng cảnh báo dưới mặt đất dùng chung cho kỹ năng `GROUND_TARGET` / `SKYFALL` có `cast_ticks >= 16` và các đòn đánh lớn của 3 Boss (`s2c_boss_telegraph_decal`).
4. **Ngân Sách Hiệu Năng (`Performance Budget`):** Giữ tổng thời gian tick mục tiêu `<= 3.50 ms/tick`; áp dụng giới hạn số hạt/mesh tối đa trên mỗi kỹ năng khi có nhiều người chơi cùng cast trong phạm vi `32m`.

### 5.3. Hệ Thống Âm Thanh 4 Pha (`sounds.json` + `ArcanaSoundManager`)
Mỗi hệ ma pháp (và 3 Boss) sở hữu bộ âm thanh tách bạch 4 giai đoạn:

| Pha Âm Thanh | Thời Điểm Kích Hoạt | Đặc Tính Thiết Kế | Quy Tắc Kỹ Thuật |
| :--- | :--- | :--- | :--- |
| **`windup`** | Bắt đầu `cast_ticks > 0` | Âm tích tụ, tần số tăng dần (rít lửa, tụ điện, tiếng đồng hồ lên dây) | Hỗ trợ **dừng ngay (`stopSound`)** nếu bị ngắt chiêu/hủy cast. |
| **`cast`** | Tick tung chiêu | Âm bùng nổ ngắn, sắc nét đánh dấu thời điểm trừ Mana & chạy Cooldown | Biến thiên `pitch = 0.92..1.08` để tránh nhàm tai. |
| **`travel`** | Khi đạn/lưỡi kiếm/thiên thạch di chuyển | Âm lướt gió, rít không khí hoặc tiếng ù trầm (`sub-bass`) | Gắn theo vị trí thực thể hoặc tâm quỹ đạo VFX. |
| **`impact`** | Khi trúng mục tiêu hoặc chạm đất | Âm va chạm nặng, nổ, vỡ băng, sấm nổ | Phân tầng nhẹ (`Normal`) vs nặng (`Ultimate` / `Crit`). |

---

## 6. LỘ TRÌNH THỰC THI ĐỀ XUẤT (4 GIAI ĐOẠN AN TOÀN)

| Giai Đoạn | Trạng Thái | Phạm Vi Công Việc Chính | Điều Kiện Nghiệm Thu |
| :--- | :---: | :--- | :--- |
| **`OPT-P1`**<br>*(Data-Driven & Audio)* | **`DONE`** *(Build + Unit Test)* | • Tạo 68 JSON `data/arcanaworld/skills/<school>/<skill_id>.json` + `SkillDefinition` + `ArcanaDataLoaders` (`/reload` + `clampToCaps`).<br>• Tạo `sounds.json` (73 entries), `ArcanaSoundEvents`, `ArcanaSoundManager` 4 pha (`windup/cast/travel/impact`) cho 17 hệ, UI & Boss, và tích hợp vào `ArcanaUniversalSkillEngine`. | `validate_docs.py` PASS + `ArcanaDataLoadersTest` PASS (`.\gradlew test build --no-daemon` -> `BUILD SUCCESSFUL`). |
| **`OPT-P2`**<br>*(HUD, Cast Bar & Radial Wheel)* | **`DONE`** *(Build Verified)* | • Triển khai `ArcanaHudOverlay` (Mana + 5-Slot Dual-Gate + Active School Status + Cast Bar mốc `50%` + Low-Mana Red Flash `0.4s`).<br>• Triển khai `RadialSchoolWheelScreen` (giữ `G` / rebindable, không pause game) + vô hiệu hóa hoàn toàn HUD `Heat`/`Flow` cũ. | `./gradlew test build` PASS (`BUILD SUCCESSFUL`); chờ kiểm tra trực quan in-game ở các `GUI Scale`. |
| **`OPT-P3`**<br>*(Icons & VFX/Anim Polish)* | **`DONE`** *(Build + Unit Test)* | • Nâng cấp toàn bộ 68 Skill Icons (`32×32 RGBA`) sang **Transparent Silhouette** (`alpha = 0` nền trong suốt, 1px dark outline, hào quang Ultimate) qua `tools/GenerateCanonicalAssets.java`.<br>• Bổ sung Easing curves (`easeOutCubic`, `easeInBack`, `easeOutExpo`, `easeInOutSine`) + `drawSlashRibbonTrail` vào `VfxRenderUtils` & `SkillCastPoseFeedback` (3-phase pose + Weapon Swap Interrupt). | `OptP3AndP4Test` PASS (68/68 icon `32×32` nền `alpha=0`); `.\gradlew test build --no-daemon` -> `BUILD SUCCESSFUL`. |
| **`OPT-P4`**<br>*(Weapons Slot 5, Machines UI & QA)* | **`CORE DONE`** *(Runtime QA Pending)* | • Triển khai Slot 5 Kỹ năng Vũ khí (`WeaponSpecialEngine`, 10 Archetypes vũ khí, khóa Core Realm $\ge 4$, kết nối `CastSkillPayload` + `SkillInputHandler` + `ArcanaSoundManager`).<br>• Mở rộng `OptP3AndP4Test` kiểm tra đủ 10 Archetypes & Dual-Gate Core Realm 4. *(Còn lại: tinh chỉnh UI máy chế tác & chạy `RUNTIME` / `MULTIPLAYER` QA thực tế trong game).* | `OptP3AndP4Test` PASS; chờ mở game `runClient` / Dedicated Server để nghiệm thu `RUNTIME` & `MULTIPLAYER` (`MC-TEST`, `WPN-TEST`). |

---

## 7. RANH GIỚI BẢN QUYỀN & TUÂN THỦ SSOT
- Toàn bộ mã nguồn, JSON schema, texture `PNG`, âm thanh và hiệu ứng 3D của **Arcana World** đều được tự thiết kế và tự triển khai mới 100% cho `arcanaworld`.
- Tuyệt đối không sao chép mã nguồn, lớp Java, file model hay texture từ `SpellPower`, `Spell Engine` hay `Iron's Spells 'n Spellbooks`.
- Mọi thông số cân bằng (`BaseDamage`, `ManaCost`, `Cooldown`, `Global Caps`, `Boss Diminishing CC`, `Linh Thú 1.35x`) giữ nguyên theo SSOT `v2.2.0`.
