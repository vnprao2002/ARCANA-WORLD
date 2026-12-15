# ARCANA WORLD — ĐẶC TẢ HỆ THỐNG KỸ NĂNG & DANH MỤC 17 HỆ MA PHÁP
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Chuẩn thiết kế:** Blueprint Restructuring Version 1.1 — Draft  
**Quy chuẩn cốt lõi:** 3 Kỹ Năng Thường + 1 Ultimate + 1 Nội Tại Kích Hoạt Theo Điều Kiện

---

## 1. KIẾN TRÚC KỸ NĂNG CHUẨN CHO MỖI HỆ

Mỗi hệ trong 17 hệ có đúng **5 thành phần kỹ năng**:

| Thành phần | Số lượng | Quy tắc |
|---|---:|---|
| Kỹ năng thường | 3 | Chủ động thi triển, lần lượt gán vào 3 ô thường |
| Ultimate | 1 | Chủ động thi triển, dùng ô Ultimate riêng |
| Nội tại kích hoạt | 1 | Tự kích hoạt khi thỏa điều kiện; không chiếm ô kỹ năng và không cần phím `V` |

Tổng quy mô toàn bộ mod: **51 kỹ năng thường + 17 Ultimate + 17 nội tại = 85 thành phần kỹ năng**. Trong đó có **68 kỹ năng chủ động** (51 thường + 17 Ultimate).

### 1.1. Nội tại kích hoạt theo điều kiện (Triggered Passive)

Không sử dụng bốn kiến trúc Pure / Conditional / Active Passive / Dual Stance như một hệ phân loại bắt buộc nữa. Tất cả nội tại tuân theo một khung thống nhất, nhưng điều kiện kích hoạt và hiệu ứng vẫn mang bản sắc riêng của từng hệ.

- Nội tại chỉ được xét kích hoạt khi hệ tương ứng đang được chọn trên **Vòng Chọn Hệ**.
- Nội tại có thể kích hoạt khi đạt ngưỡng tài nguyên, đánh trúng mục tiêu, nhận sát thương, ở đúng môi trường hoặc thỏa điều kiện chiến đấu.
- Nội tại không phải một kỹ năng bấm phím phụ; loại bỏ cơ chế kích hoạt nội tại bằng `V` và cơ chế đổi Dual Stance bằng `V`.
- Mỗi nội tại phải có điều kiện kích hoạt rõ ràng, thời gian hồi nội tại (Internal Cooldown), thời lượng, giới hạn mục tiêu và mức tiêu hao nếu có.
- Hiệu ứng nội tại đã kích hoạt được phép chạy hết thời lượng sau khi đổi hệ, nhưng không được kích hoạt nội tại của nhiều hệ để cộng dồn buff cùng lúc.
- Nội tại không được tạo miễn nhiễm vô hạn, hồi máu vô hạn, né đòn chí tử liên tục hoặc cộng dồn sát thương không giới hạn.

### 1.2. Quy tắc ngân sách sức mạnh nội tại (Passive Power Budget)

1. Mỗi nội tại có **một lợi ích cốt lõi** và tối đa một hiệu ứng phụ nhỏ.
2. Nội tại không được mạnh hơn một kỹ năng thường có cooldown tương đương.
3. Các hiệu ứng có thể khống chế Boss phải chịu quy tắc Diminishing CC trong tài liệu 08.
4. Xuyên giáp chịu trần toàn cục 40%; giảm hồi chiêu toàn cục chịu trần 35%.
5. Các nội tại phòng thủ, hồi phục, né tránh và tăng sát thương phải có cooldown hoặc giới hạn kích hoạt để tránh tích lũy quá mức khi người chơi sở hữu nhiều hệ.


## 2. HỆ THỐNG THÔNG THẠO KỸ NĂNG MỚI (BOUNDED MASTERY SCALING)

Mastery trong Blueprint 1.0 đại diện cho **sự thấu hiểu và độ thuần thục kiểm soát nguyên tố**, từ Cấp 1 đến Cấp 1000. Hệ thống từ bỏ công thức tăng trưởng tuyến tính mất kiểm soát trước đây và thay bằng **Mô Hình Tăng Trưởng Có Giới Hạn (Bounded Scaling)**.

### 2.1. Công Thức Sát Thương Chuẩn Mực
$$\text{Final Damage} = \text{Base Damage} \times \text{Tier Multiplier} \times (1.0 + \text{Mastery Bonus}) \times \text{Other Modifiers}$$

Trong đó:
$$\text{Mastery Bonus} = 0.20 \times \left(\frac{\text{Mastery Level}}{1000}\right)$$

- **Bảng Tra Cứu Mastery Bonus:**
  - Mastery Lv 0: **+0.0%** sát thương.
  - Mastery Lv 250: **+5.0%** sát thương.
  - Mastery Lv 500: **+10.0%** sát thương.
  - Mastery Lv 750: **+15.0%** sát thương.
  - Mastery Lv 1000: **+20.0%** sát thương tối đa.

### 2.2. Bốn Dải Thuộc Tính Mastery (Four Mastery Dimensions)
Thay vì chỉ dồn vào sát thương, khi tăng cấp Mastery, người chơi nhận được sự hoàn thiện trên 4 phương diện:
1. **Power (Uy Lực):** Tăng nhẹ độ ổn định sát thương (giảm biến thiên min-max) và hiệu quả hiệu ứng phụ.
2. **Efficiency (Hiệu Suất):** Giảm tiêu hao Mana khi cast chiêu (tối đa giảm 20% Mana tại Lv 1000).
3. **Control (Kiểm Soát):** Cải thiện khả năng ngắm bắn, quỹ đạo bay của đạn đạo và độ nhạy hitbox.
4. **Specialization (Chuyên Môn Hóa):** Tại các mốc Lv 250, 500, 750, mở khóa các **Nhánh Nâng Cấp Tùy Chọn** (Offensive, Mana, Control, Utility) cho phép 2 người chơi cùng hệ phát triển 2 lối đánh hoàn toàn khác nhau.

---

## 3. CHUẨN HÓA 17 TRƯỜNG THÔNG SỐ ĐẶC TẢ KỸ NĂNG (SPECIFICATION FIELDS)

Mỗi kỹ năng chủ động trong 68 kỹ năng đều được đặc tả theo bảng quy chuẩn 17 trường:

| Trường Thông Số | Ý Nghĩa Kỹ Thuật |
| :--- | :--- |
| **Skill ID** | Mã định danh duy nhất trong registry (`arcanaworld:<id>`). |
| **Name** | Tên tiếng Việt và Tên tiếng Anh chính thức. |
| **Role** | Vai trò chiến thuật (Damage, Control, Mobility, Defense, Support, Hybrid). |
| **Cast Mechanism** | 1 trong 15 cơ chế Cast đặc biệt (Instant, Environmental, Sequential...). |
| **Cast Time** | Thời gian tụ lực/thi triển tính bằng Ticks (20 ticks = 1 giây). |
| **Mana Cost** | Lượng Mana tiêu hao cố định hoặc theo điều kiện. |
| **Cooldown** | Thời gian hồi chiêu tính bằng Giây. |
| **Range** | Khoảng cách hiệu dụng tối đa tính bằng Khối (Blocks). |
| **Hitbox** | Hình dạng, kích thước vùng phát hiện va chạm (Box, Ray, Cone, Sphere). |
| **Base Damage** | Chỉ số sát thương tham chiếu chuẩn (chưa cộng hệ số). |
| **Secondary Effect** | Hiệu ứng phụ kèm theo (Cháy, Làm chậm, Choáng, Đẩy lùi). |
| **Duration** | Thời gian tồn tại của hiệu ứng hoặc vùng kỹ năng (Ticks/Seconds). |
| **Target Limit** | Số lượng thực thể tối đa bị tác động trong một lần cast. |
| **Terrain Interaction** | Khả năng tương tác hoặc phá vỡ/đốt cháy khối thế giới. |
| **Mastery Interaction** | Thuộc tính kỹ năng được cải thiện khi tăng Mastery. |
| **Passive Interaction** | Kỹ năng được thay đổi/cường hóa ra sao bởi Nội Tại của hệ. |
| **Multiplayer Rules** | Quy tắc kiểm thực phía Server, chống hack đạn đạo và spam packet. |

---

## 4. CHI TIẾT 17 HỆ MA PHÁP: 51 KỸ NĂNG THƯỜNG + 17 ULTIMATE

---

### CỤM 1: 5 HỆ NGUYÊN TỐ CƠ BẢN (TIER 1 — TIER MULTIPLIER: $1.0\times$)

#### 1. HỆ HỎA (FIRE SCHOOL — `arcanaworld:fire`)
- **Nội Tại — Động Cơ Nhiệt Hỏa (Ember Heat Engine):**
  - Đòn đánh thường và kỹ năng Hỏa tích lũy Heat (0–100). Khi đạt 100 Heat, nội tại tự động giải phóng một xung nhiệt bán kính 4 khối, gây sát thương nhỏ và đẩy lùi nhẹ.
  - Sau khi kích hoạt, Heat đặt về 0; Internal Cooldown: 14s. Nếu không đủ 20 Mana, nội tại chờ đến khi người chơi có đủ Mana, không gây sát thương ngược.
- **Skill 1 — Hỏa Thiểm Kiếm (Flame Spark Slash — `fire_spark_slash`):**
  - *Role:* Damage / Frequent Use. *Cast Mechanism:* **01. Instant Manifestation**.
  - *Cast Time:* 4 ticks. *Mana:* 15. *Cooldown:* 1.2s. *Range:* 4 khối.
  - *Hitbox:* Box $1.5\text{m} \times 1.5\text{m} \times 4\text{m}$ trước mặt. *Base Damage:* 7.0.
  - *Secondary:* Bỏng 2s. *Target Limit:* 3 entities. *Terrain:* Đốt cháy cỏ mềm.
  - *Mastery:* Giảm cooldown còn 0.9s tại Mastery Lv 600.
  - *Passive Interaction:* Khi Heat > 50, vệt chém chuyển sang màu Lam Hỏa tăng +15% sát thương.
  - *Multiplayer:* Server raycast kiểm tra góc nhìn và tầm cách vật cản.
- **Skill 2 — Vòng Xoáy Hỏa Tụ (Thermal Vortex — `fire_thermal_vortex`):**
  - *Role:* Control / Pull. *Cast Mechanism:* **02. Environmental Gathering**.
  - *Cast Time:* 10 ticks. *Mana:* 45. *Cooldown:* 8.0s. *Range:* 8 khối.
  - *Hitbox:* Vùng cầu bán kính 5 khối. *Base Damage:* 4.0/s (kéo dài 3s).
  - *Secondary:* Kéo hút quái vật thường về tâm lốc xoáy. *Target Limit:* 8 entities.
- **Skill 3 — Hỏa Xà Trùng Kích (Flame Serpent Surge — `fire_serpent_surge`):**
  - *Role:* Major Burst / Area. *Cast Mechanism:* **11. Shape Transformation**.
  - *Cast Time:* 8 ticks. *Mana:* 75. *Cooldown:* 14.0s. *Range:* 22 khối.
  - *Hitbox:* Entity Projectile (Model Blockbench Flame Serpent 3D dài 5 đốt).
  - *Base Damage:* 16.0 tại điểm va chạm, nổ bung 4 vòng lửa quét rộng 4 khối gây 6.0 damage.
- **Ultimate (Skill 4) — Hỏa Ngục Thiên Tai (Cataclysmic Meteor Strike — `fire_meteor_cataclysm`):**
  - *Role:* Ultimate / Cataclysm. *Cast Mechanism:* **05. Skyfall**.
  - *Cast Time:* 30 ticks (1.5s tụ lực). *Mana:* 160. *Cooldown:* 55.0s. *Range:* 30 khối.
  - *Hitbox:* Điểm rơi hình tròn bán kính 10 khối. *Base Damage:* 35.0 trực tiếp + biển lửa tồn tại 6s gây 4.0/s.
  - *Terrain:* Chuyển đổi khối cỏ thành khối đất cháy xém (Scorched Dirt).

---

#### 2. HỆ THỦY (WATER SCHOOL — `arcanaworld:water`)
- **Nội Tại — Cân Bằng Thủy Triều (Tidal Balance):**
  - Khi kỹ năng Thủy đánh trúng mục tiêu đang bị Wet, nội tại tạo một đợt triều phụ tăng nhẹ lực đẩy lùi và gây thêm sát thương Thủy nhỏ.
  - Khi ở dưới nước, người chơi hồi 1 điểm máu mỗi 4s. Hiệu ứng triều phụ có Internal Cooldown 8s; không còn hai trạng thái chuyển đổi.
- **Skill 1 — Tiễn Thủy Áp (Aqua Jet Needle — `water_jet_needle`):**
  - *Role:* Frequent Snipe. *Cast Mechanism:* **03. Sequential Formation**.
  - *Cast Time:* 2 ticks. *Mana:* 12. *Cooldown:* 1.0s. *Range:* 20 khối.
  - *Hitbox:* 3 tia đạn nước nối tiếp nhau bán kính 0.3 khối. *Base Damage:* $3 \times 2.5 = 7.5$.
- **Skill 2 — Thủy Ngục Trọng Áp (Abyssal Bubble Prison — `water_bubble_prison`):**
  - *Role:* Single Target Control. *Cast Mechanism:* **11. Shape Transformation**.
  - *Cast Time:* 6 ticks. *Mana:* 50. *Cooldown:* 10.0s. *Range:* 12 khối.
  - *Hitbox:* Bong bóng nước cầu bán kính 1.5 khối bao quanh mục tiêu.
  - *Secondary:* Treo lơ lửng mục tiêu trong 3s, câm lặng kỹ năng. Boss bị giảm tốc 50% thay vì treo.
- **Skill 3 — Sóng Thần Xuyên Phá (Hydro Tidal Wave — `water_tidal_wave`):**
  - *Role:* Line AoE / Disruption. *Cast Mechanism:* **06. Ground Eruption**.
  - *Cast Time:* 12 ticks. *Mana:* 70. *Cooldown:* 15.0s. *Range:* 16 khối.
  - *Hitbox:* Bức tường sóng nước rộng 6 khối, cao 3.5 khối đẩy lùi mọi kẻ địch. *Base Damage:* 12.0.
- **Ultimate (Skill 4) — Vực Sâu Thôn Tính (Maelstrom Leviathan Descent — `water_leviathan_maelstrom`):**
  - *Role:* Ultimate / Crowd Disruption. *Cast Mechanism:* **04. Dimensional Summoning**.
  - *Cast Time:* 25 ticks. *Mana:* 180. *Cooldown:* 60.0s. *Range:* 24 khối.
  - *Hitbox:* Xúc tu khổng lồ quất xuống vùng nước xoáy bán kính 12 khối. *Base Damage:* 28.0 + dìm ngạt.

---

#### 3. HỆ THỔ (EARTH SCHOOL — `arcanaworld:earth`)
- **Nội Tại — Bàn Thạch Hộ Thể (Stone Anchor):**
  - Khi đứng trên khối rắn liên tục 1.5s và nhận sát thương, nội tại kích hoạt lớp hộ thể giảm 15% sát thương trong 3s.
  - Internal Cooldown: 12s. Không miễn nhiễm Knockback hoàn toàn.
- **Skill 1 — Nham Thạch Đạn (Seismic Pebble Burst — `earth_pebble_burst`):**
  - *Role:* Frequent Stagger. *Cast Mechanism:* **06. Ground Eruption**.
  - *Cast Time:* 5 ticks. *Mana:* 16. *Cooldown:* 1.4s. *Range:* 14 khối.
  - *Base Damage:* 8.0. Gây choáng 0.3s ngắt đòn đánh quái vật.
- **Skill 2 — Địa Chấn Thiết Tường (Bulwark Rampart — `earth_bulwark_wall`):**
  - *Role:* Defensive Structure. *Cast Mechanism:* **06. Ground Eruption**.
  - *Cast Time:* 4 ticks. *Mana:* 40. *Cooldown:* 12.0s.
  - *Terrain:* Dựng tường đá Deepslate tạm thời rộng 5 khối, cao 3 khối trong 6s chặn đạn đạo.
- **Skill 3 — Địa Long Thần Tốc (Seismic Spike Line — `earth_spike_line`):**
  - *Role:* Line AoE / Knockup. *Cast Mechanism:* **08. Chain Reaction**.
  - *Cast Time:* 8 ticks. *Mana:* 65. *Cooldown:* 14.0s. *Range:* 15 khối.
  - *Base Damage:* 14.0. Gai nhọn trồi lên theo chuỗi hất tung kẻ địch lên cao 3 khối.
- **Ultimate (Skill 4) — Thiên Địa Sụp Đổ (Continental Fracture — `earth_continental_fracture`):**
  - *Role:* Ultimate / Mass CC. *Cast Mechanism:* **13. Invisible Casting**.
  - *Cast Time:* 20 ticks. *Mana:* 190. *Cooldown:* 65.0s. *Range:* 14 khối bán kính.
  - *Base Damage:* 30.0. Ép nứt mặt đất đè bẹp quái vật làm choáng 3.0s.

---

#### 4. HỆ PHONG (WIND SCHOOL — `arcanaworld:wind`)
- **Nội Tại — Bộ Pháp Cuồng Phong (Gale Stride):**
  - Sau khi chạy liên tục 2s, lần nhảy kế tiếp kích hoạt luồng gió đệm: giảm 40% sát thương rơi trong 5s và tăng nhẹ khả năng cơ động.
  - Internal Cooldown: 10s. Không cộng tốc độ di chuyển vĩnh viễn.
- **Skill 1 — Phong Nhận Cắt Gió (Gale Razor Blade — `wind_razor_blade`):**
  - *Role:* Fast Harass. *Cast Mechanism:* **01. Instant Manifestation**.
  - *Cast Time:* 2 ticks. *Mana:* 10. *Cooldown:* 0.8s. *Range:* 18 khối.
  - *Base Damage:* 6.5. Tốc độ bay 50 blocks/s, đẩy lùi nhẹ.
- **Skill 2 — Vòng Xoáy Gia Tốc (Zephyr Slipstream — `wind_slipstream_dash`):**
  - *Role:* Mobility / Reposition. *Cast Mechanism:* **11. Shape Transformation**.
  - *Cast Time:* 0 ticks (Tức thì). *Mana:* 28. *Cooldown:* 6.0s. *Range:* 12 khối.
  - *Hiệu ứng:* Lướt xuyên qua quái vật không nhận sát thương trong 0.4s lướt; để lại luồng gió làm chậm quái 30%.
- **Skill 3 — Cuồng Phong Loạn Trảm (Typhoon Vortex — `wind_typhoon_vortex`):**
  - *Role:* Multi-AoE. *Cast Mechanism:* **15. Recursive Casting**.
  - *Cast Time:* 6 ticks. *Mana:* 60. *Cooldown:* 13.0s. *Range:* 16 khối.
  - *Base Damage:* Lốc chính 10.0, tách thành 4 lốc nhỏ xoay quanh quét 3.0/s trong 4s.
- **Ultimate (Skill 4) — Bão Tố Chân Không (Zero-Atmosphere Tempest — `wind_vacuum_tempest`):**
  - *Role:* Ultimate / Vacuum Shred. *Cast Mechanism:* **14. Constellation Formation**.
  - *Cast Time:* 18 ticks. *Mana:* 170. *Cooldown:* 50.0s. *Range:* 12 khối bán kính.
  - *Base Damage:* Hút mọi quái vào tâm chém 20 nhát liên tiếp (tổng 32.0 damage).

---

#### 5. HỆ MỘC (PLANT / NATURE SCHOOL — `arcanaworld:plant`)
- **Nội Tại — Quang Hợp Sinh Trưởng (Verdant Photosynthesis):**
  - Khi ở dưới ánh sáng tự nhiên hoặc gần thực vật, người chơi tích lũy Verdant Energy. Đủ ngưỡng sẽ hồi 2% Máu tối đa.
  - Nếu Máu dưới 30%, nội tại có thể kích hoạt một lớp vỏ cây giảm 15% sát thương trong 4s. Internal Cooldown của lớp vỏ: 45s.
- **Skill 1 — Gai Bào Tử Độc (Verdant Thorn Dart — `plant_thorn_dart`):**
  - *Role:* Damage & Leech. *Cast Mechanism:* **07. Organic Growth**.
  - *Cast Time:* 3 ticks. *Mana:* 14. *Cooldown:* 1.2s. *Range:* 16 khối.
  - *Base Damage:* 6.0 + nở hoa hút 3.0 máu trả về cho người chơi.
- **Skill 2 — Dây Leo Trói Buộc (Grasping Roots — `plant_grasping_roots`):**
  - *Role:* Hard CC / Immobilize. *Cast Mechanism:* **07. Organic Growth**.
  - *Cast Time:* 5 ticks. *Mana:* 38. *Cooldown:* 9.0s. *Range:* 12 khối.
  - *Hiệu ứng:* Dây leo gỗ mun trói chặt tối đa 4 mục tiêu tại chỗ trong 3.0s.
- **Skill 3 — Bụi Gai Cuồng Bạo (Bramble Patch Eruption — `plant_bramble_patch`):**
  - *Role:* Hazard Zone. *Cast Mechanism:* **08. Chain Reaction**.
  - *Cast Time:* 8 ticks. *Mana:* 65. *Cooldown:* 13.0s. *Range:* Vùng 8x8 khối.
  - *Base Damage:* Quái dẫm phải nhận 4.0 damage/giây và bị hiệu ứng Chảy Máu.
- **Ultimate (Skill 4) — Rừng Cây Thần Cổ Đại (Wrath of Primeval Grove — `plant_primeval_grove`):**
  - *Role:* Ultimate / Support & Disruption. *Cast Mechanism:* **07. Organic Growth**.
  - *Cast Time:* 22 ticks. *Mana:* 180. *Cooldown:* 60.0s. *Range:* Bán kính 15 khối.
  - *Hiệu ứng:* Cây thần mọc lên hất văng quái vật, tán hoa thả phấn hồi 60% máu cho đồng minh trong vùng.

---

### CỤM 2: 5 HỆ TRUNG CẤP & BIẾN DỊ (TIER 2 — TIER MULTIPLIER: $1.6\times$)

#### 6. HỆ LÔI (LIGHTNING SCHOOL — `arcanaworld:lightning`)
- **Nội Tại — Quá Tải Tĩnh Điện (Static Overcharge):**
  - Đòn đánh và kỹ năng Lôi tích lũy Voltage (tối đa 5). Khi đủ 5 điểm, nội tại tự động phóng hồ quang quanh người chơi, gây sát thương nhỏ và làm gián đoạn quái thường trong thời gian ngắn.
  - Tiêu hao 20 Mana; Internal Cooldown: 12s. Không có phím kích hoạt phụ.
- **Skill 1 — Tia Chớp Xung Kích (Lightning Jolt — `lightning_jolt`):**
  - *Role:* Fast Chain. *Cast Mechanism:* **08. Chain Reaction**. *Mana:* 22. *Cooldown:* 1.0s.
  - *Base Damage:* 9.0. Giật lan sang 2 mục tiêu lân cận.
- **Skill 2 — Lôi Bộ Thần Tốc (Flash Step Stride — `lightning_flash_step`):**
  - *Role:* Blink & Stun. *Cast Mechanism:* **01. Instant Manifestation**. *Mana:* 45. *Cooldown:* 7.0s.
  - *Hiệu ứng:* Dịch chuyển tức thời 12 khối, giật sét tại điểm xuất phát và điểm đến.
- **Skill 3 — Thập Nhị Lôi Trụ (Storm Pylon Array — `lightning_pylon_array`):**
  - *Role:* Arena Trap. *Cast Mechanism:* **09. Multi-Point Deployment**. *Mana:* 85. *Cooldown:* 15.0s.
  - *Hiệu ứng:* 4 cọc thu lôi cắm xuống giăng lưới điện giam quái ở giữa trong 4s.
- **Ultimate (Skill 4) — Thiên Lôi Tru Diệt (Judgement Thunder Lance — `lightning_thunder_lance`):**
  - *Role:* Ultimate / Heavy Burst. *Cast Mechanism:* **05. Skyfall**. *Mana:* 210. *Cooldown:* 55.0s.
  - *Base Damage:* 42.0. Thương sét khổng lồ từ trời ném xuống gây nổ điện từ EMP bán kính 10 khối.

---

#### 7. HỆ BĂNG (ICE / FROST SCHOOL — `arcanaworld:ice`)
- **Nội Tại — Vỏ Băng Phản Ứng (Reactive Cryo Shell):**
  - Khi bị đánh cận chiến, nội tại làm chậm kẻ tấn công 25% trong 1.5s và tạo lớp băng giảm nhẹ sát thương nhận vào.
  - Internal Cooldown: 8s. Không có hai stance và không miễn nhiễm đóng băng tuyệt đối.
- **Skill 1 — Mảnh Băng Sắc Lạnh (`ice_shard_flurry`):** *Sequential Formation*. Ba phi tiêu băng bắn liên tiếp. Damage: $3 \times 3.2 = 9.6$. Cooldown: 1.2s.
- **Skill 2 — Tường Băng Vĩnh Cửu (`ice_glacial_wall`):** *Ground Eruption*. Bức tường băng chặn đường và đóng băng kẻ chạm. Cooldown: 10s.
- **Skill 3 — Bão Tuyết Gầm Thét (`ice_blizzard_nova`):** *Time Suspension*. Các mảnh băng dừng lơ lửng rồi phóng vào tâm. Cooldown: 16s.
- **Ultimate (Skill 4) — Kỷ Băng Hà Tận Diệt (`ice_absolute_zero`):** *Invisible Casting*. Đóng băng toàn bộ chiến trường ở 0 độ tuyệt đối rồi nổ vỡ vụn. Damage: 38.0. Cooldown: 60s.

---

#### 8. HỆ KIM (METAL / FERROMANCY — `arcanaworld:metal`)
- **Nội Tại — Lõi Từ Tính (Ferro-Magnetic Core):**
  - Tạo một lớp chắn hấp thụ sát thương bằng 6% Máu tối đa. Lớp chắn hồi lại sau 10s không nhận sát thương.
  - Khi lớp chắn vỡ, phát ra xung từ nhỏ đẩy lùi quái thường gần đó. Xung có Internal Cooldown 20s.
- **Skill 1 — Phi Kiếm Thép (`metal_shrapnel_needle`):** *Instant Manifestation*. Dao thép bắn xuyên giáp vật lý. Damage: 9.5. Cooldown: 1.1s.
- **Skill 2 — Từ Tính Bắt Giữ (`metal_magnetic_grasp`):** *Environmental Gathering*. Khóa chặt cử động của quái bọc giáp sắt trong 2.5s. Cooldown: 8s.
- **Skill 3 — Vạn Kiếm Quy Tông (`metal_sword_storm`):** *Recursive Casting*. Khối sắt đặc vỡ ra thành 16 lưỡi kiếm bay băm nát khu vực. Cooldown: 15s.
- **Ultimate (Skill 4) — Pháo Đài Sắt Colossus (`metal_colossus_aegis`):** *Sequential Formation*. Ghép tượng thần sắt Colossus quét nhát chém chấn động. Damage: 40.0. Cooldown: 55s.

---

#### 9. HỆ ĐỘC (POISON / ACID — `arcanaworld:poison`)
- **Nội Tại — Độc Tố Ăn Mòn (Corrosive Toxin):**
  - Kỹ năng Độc tích lũy tối đa 3 tầng Corrosion. Đủ 3 tầng sẽ tự kích hoạt một lần bùng độc gây sát thương theo thời gian ngắn.
  - Mỗi mục tiêu chỉ có thể bị kích hoạt bùng độc một lần trong 8s; hiệu ứng giảm giáp bị giới hạn tổng cộng 10% từ nội tại.
- **Skill 1 — Tia Axit Ăn Mòn (`poison_acid_spit`):** *Instant Manifestation*. Bắn luồng bọt axit làm tan chảy giáp. Damage: 8.5. Cooldown: 1.0s.
- **Skill 2 — Màn Khói Độc Bào Tử (`poison_miasma_veil`):** *Organic Growth*. Nấm nở giải phóng sương mù độc làm mù quái vật. Cooldown: 9s.
- **Skill 3 — Lây Nhiễm Độc Tố (`poison_epidemic_burst`):** *Chain Reaction*. Quái trúng độc khi mất máu sẽ nổ tung lây lan sang quái kế bên. Cooldown: 14s.
- **Ultimate (Skill 4) — Mưa Axit Tận Diệt (`poison_plague_deluge`):** *Skyfall*. Cơn mưa axit xanh lục hòa tan máu đám đông quái vật. Damage: 36.0. Cooldown: 55s.

---

#### 10. HỆ QUANG / TRỊ LIỆU (LIGHT / RADIANCE — `arcanaworld:light`)
- **Nội Tại — Hào Quang Thanh Tẩy (Radiant Cleanse):**
  - Khi người chơi hoặc đồng minh trong phạm vi 5 khối nhận hiệu ứng bất lợi, nội tại có thể tự thanh tẩy một hiệu ứng nhẹ và hồi một lượng máu nhỏ.
  - Internal Cooldown: 30s. Không tạo khiên bất tử và không xóa mọi loại hiệu ứng khống chế Boss.
- **Skill 1 — Tia Sáng Thánh Khiết (`light_beam_lance`):** *Instant Manifestation*. Tia laser vàng kim xuyên thẳng hàng. Damage: 8.5. Cooldown: 1.0s.
- **Skill 2 — Hào Quang Hồi Phục (`light_purifying_bloom`):** *Environmental Gathering*. Tạo vòng hồi phục 5 Tim máu và tăng tốc chạy. Cooldown: 8s.
- **Skill 3 — Vầng Thái Dương Thiêu Rụi (`light_solar_flare`):** *Constellation Formation*. Ngôi sao thái dương bùng nổ làm mù quái 3.5s. Cooldown: 15s.
- **Ultimate (Skill 4) — Phán Quyết Thánh Thần (`light_divine_retribution`):** *Skyfall*. Cột sáng vàng khổng lồ chiếu từ trời giáng đòn hủy diệt và cấp khiên bất tử 2.5s cho đồng minh. Damage: 38.0. Cooldown: 60s.

---

### CỤM 3: 4 HỆ THƯỢNG CẤP & DỊ THƯỜNG (TIER 3 — TIER MULTIPLIER: $2.6\times$)

#### 11. HỆ ÁM (SHADOW / UMBRAL — `arcanaworld:shadow`)
- **Nội Tại — Bản Năng Ẩn Ảnh (Umbral Instinct):**
  - Khi ở vùng tối (Light Level < 7) ít nhất 2s, đòn đánh kế tiếp lên mục tiêu chưa phát hiện người chơi gây thêm sát thương nhỏ và đánh dấu mục tiêu trong 3s.
  - Internal Cooldown: 10s. Không tàng hình vĩnh viễn và không yêu cầu đổi stance.
- **Skill 1 — Ám Nhẫn Thọc Sâu (`shadow_dagger_strike`):** *Shadow Emergence*. Dao trồi từ bóng mục tiêu đâm ngược lên. Damage: 12.0. Cooldown: 1.0s.
- **Skill 2 — Vực Sâu Kéo Xuống (`shadow_grave_grasp`):** *Shadow Emergence*. Cánh tay bóng tối dìm chân quái vật xuống sàn 2.5s. Cooldown: 9s.
- **Skill 3 — Ảnh Phân Thân Trảm (`shadow_mirage_slash`):** *Multi-Point Deployment*. Tạo 3 phân thân chém liên hoàn 3 hướng. Damage: 20.0. Cooldown: 16s.
- **Ultimate (Skill 4) — Màn Đêm Vĩnh Cửu (`shadow_eclipse_annihilation`):** *Invisible Casting*. Nhật thực hắc ám nuốt chửng khu vực, lưỡi hái vô hình chém liên hoàn. Damage: 52.0. Cooldown: 65s.

---

#### 12. HỆ ÂM THANH (SOUND / ACOUSTIC — `arcanaworld:sound`)
- **Nội Tại — Vọng Âm Cảnh Giới (Acoustic Echo):**
  - Khi quái thù địch tiến vào phạm vi 8 khối, nội tại phát một xung sonar ngắn làm lộ vị trí mục tiêu trong 2s.
  - Internal Cooldown: 15s. Khi cúi người gần Sculk, tiếng bước chân được giảm đáng kể; không tự động hiển thị quặng qua tường.
- **Skill 1 — Sóng Xung Kích Siêu Tần (`sound_ripple_dart`):** *Instant Manifestation*. Sóng âm hình nón làm choáng đối thủ 0.4s. Damage: 11.0. Cooldown: 0.9s.
- **Skill 2 — Tường Âm Tiêu Chấn (`sound_barrier_wall`):** *Invisible Casting*. Vách ngăn hạ âm giảm 60% sát thương đạn và dội ngược sóng chấn. Cooldown: 8s.
- **Skill 3 — Cộng Hưởng Phá Hủy (`sound_resonance_shatter`):** *Chain Reaction*. Dao động cộng hưởng phá vỡ giáp và phát nổ lan. Damage: 19.0. Cooldown: 15s.
- **Ultimate (Skill 4) — Bản Giao Hưởng Hủy Diệt (`sound_cacophony_ruin`):** *Time Suspension*. 7 nốt nhạc ma quái treo giữa trời rồi đồng loạt ngân vang bão sóng âm siêu áp lực. Damage: 48.0. Cooldown: 60s.

---

#### 13. HỆ HUYẾT MẠCH (BLOOD / VITALITY — `arcanaworld:blood`)
- **Nội Tại — Huyết Mạch Sinh Tồn (Hemomantic Instinct):**
  - Khi Máu giảm dưới 40%, đòn đánh tiếp theo hồi lại một lượng máu nhỏ dựa trên sát thương gây ra.
  - Internal Cooldown: 25s; hiệu quả hồi máu bị giới hạn theo mục tiêu và không thể kích hoạt khi đang ở trạng thái hồi sinh/miễn sát thương.
- **Skill 1 — Huyết Nhận Phóng Lao (`blood_spike_lance`):** *Sequential Formation*. Ngưng tụ giáo máu bắn xuyên kẻ địch. Damage: 12.5. Cooldown: 1.1s.
- **Skill 2 — Huyết Chú Trói Buộc (`blood_tether_curse`):** *Shape Transformation*. Dây máu chia sẻ 40% sát thương mình gánh sang cho mục tiêu. Cooldown: 12s.
- **Skill 3 — Biển Máu Sôi Trào (`blood_boiling_surge`):** *Ground Eruption*. Hồ máu sôi trồi tay huyết sắc giữ chặt quái. Damage: 21.0. Cooldown: 16s.
- **Ultimate (Skill 4) — Huyết Long Bộc Phát (`blood_crimson_dragon`):** *Dimensional Summoning*. Đầu rồng máu khổng lồ cắn nuốt chiến trường, hồi máu bản thân. Damage: 54.0. Cooldown: 65s.

---

#### 14. HỆ TRỌNG LỰC (GRAVITY / SINGULARITY — `arcanaworld:gravity`)
- **Nội Tại — Trường Trọng Lực Cận Kề (Graviton Field):**
  - Khi kẻ địch thường tiến vào phạm vi 4 khối, trường trọng lực làm chậm mục tiêu 10% trong 2s.
  - Mỗi mục tiêu có Internal Cooldown 8s; Boss chỉ chịu hiệu ứng giảm tốc rất nhẹ.
- **Skill 1 — Xung Lực Đẩy Lùi (`gravity_pulse_blast`):** *Instant Manifestation*. Sóng nén hất văng quái ra xa 8 khối. Damage: 11.5. Cooldown: 1.2s.
- **Skill 2 — Vùng Vô Trọng Lực (`gravity_zero_field`):** *Time Suspension*. Treo toàn bộ quái trong bán kính 5m lơ lửng mất khống chế 3s. Cooldown: 11s.
- **Skill 3 — Điểm Kỳ Dị Hút Ép (`gravity_singularity_pull`):** *Invisible Casting*. Lỗ đen vi mô hút quái và đạn đạo vào một điểm rồi nổ bung. Damage: 20.0. Cooldown: 17s.
- **Ultimate (Skill 4) — Chân Trời Sự Kiện Sụp Đổ (`gravity_event_horizon`):** *Skyfall*. Khối áp lực khổng lồ đè bẹp dí quái vật trước khi sụp nổ hủy diệt. Damage: 50.0. Cooldown: 70s.

---

### CỤM 4: 3 HỆ TỐI THƯỢNG & CỔ ĐẠI (TIER 4 — TIER MULTIPLIER: $3.8\times$)

#### 15. HỆ KHÔNG GIAN (SPATIAL / VOID — `arcanaworld:spatial`)
- **Nội Tại — Cảm Quan Không Gian (Spatial Awareness):**
  - Khi nhận một đòn cận chiến, có 15% cơ hội dịch chuyển né ngắn tối đa 2 khối nếu vị trí đích an toàn.
  - Internal Cooldown: 25s. Không thể né đòn chí tử theo cách bảo đảm và không xuyên tường/địa hình kín.
- **Skill 1 — Vết Rách Không Gian (`spatial_rift_blade`):** *Instant Manifestation*. Cắt đôi không gian thành vết chém tím bỏ qua 30% giáp. Damage: 16.0. Cooldown: 1.2s.
- **Skill 2 — Hoán Đổi Tọa Độ (`spatial_swap_matrix`):** *Instant Manifestation*. Đổi vị trí tức thì với mục tiêu trong 20 khối, nổ không gian tại điểm cũ. Cooldown: 9s.
- **Skill 3 — Cổng Đa Chiều Khai Hỏa (`spatial_gate_barrage`):** *Multi-Point Deployment*. Mở 8 cánh cổng hư không phóng 8 ngọn thương găm quái. Damage: 28.0. Cooldown: 18s.
- **Ultimate (Skill 4) — Xé Toạc Thực Tại (`spatial_reality_severance`):** *Dimensional Summoning*. Xé toạc không gian làm đôi, nuốt nửa thân xác quái vào hư không. Damage: 70.0. Cooldown: 75s.

---

#### 16. HỆ THỜI GIAN (CHRONO / TEMPORAL — `arcanaworld:chrono`)
- **Nội Tại — Trượt Thời Gian (Temporal Slip):**
  - Khi người chơi sử dụng kỹ năng có cooldown từ 10s trở lên, nội tại có thể giảm 1.5s thời gian hồi còn lại của chính kỹ năng đó.
  - Internal Cooldown: 20s. Không giảm cooldown toàn bộ hệ và vẫn chịu Global CDR Cap 35%.
- **Skill 1 — Mũi Tên Gia Tốc (`chrono_velocity_arrow`):** *Time Suspension*. Mũi tên dừng lại 0.3s rồi gia tốc siêu thanh bắn xuyên đối thủ. Damage: 15.0. Cooldown: 1.0s.
- **Skill 2 — Vùng Trì Hoãn Thời Gian (`chrono_deceleration_zone`):** *Invisible Casting*. Giảm 70% mọi chuyển động và đạn đạo bay vào trong 3.5s. Cooldown: 10s.
- **Skill 3 — Đảo Nghược Nhân Quả (`chrono_paradox_reversal`):** *Recursive Casting*. Kích nổ lại 50% toàn bộ sát thương kẻ địch nhận trong 4s vừa qua. Damage biến thiên. Cooldown: 20s.
- **Ultimate (Skill 4) — Ngưng Đọng Thời Gian Tuyệt Đối (`chrono_absolute_stasis`):** *Time Suspension*. Thế giới hóa âm bản đen trắng, đóng băng toàn bộ quái vật và đạn đạo trong bán kính 20 khối trong **4.0 giây**. Damage: 65.0. Cooldown: 80s.

---

#### 17. HỆ HỖN MANG NGUYÊN THỦY (PRIMAL CHAOS — `arcanaworld:chaos`)
- **Nội Tại — Cộng Hưởng Hỗn Mang (Chaos Resonance):**
  - Khi kỹ năng Hỗn Mang trúng mục tiêu, tích lũy Chaos Charge. Đạt ngưỡng sẽ tự kích hoạt một hiệu ứng phụ ngẫu nhiên trong nhóm hiệu ứng đã cân bằng (sát thương nhỏ, đẩy lùi nhẹ hoặc giảm tốc ngắn).
  - Internal Cooldown: 18s. Không tăng 25% sát thương chuẩn toàn cục và không tạo hiệu ứng ngẫu nhiên gây mất quyền điều khiển người chơi.
- **Skill 1 — Hỗn Mang Trùng Kích (`chaos_entropy_bolt`):** *Shape Transformation*. Quả cầu hỗn mang biến hình gai đâm xuyên mục tiêu. Damage: 17.0. Cooldown: 1.0s.
- **Skill 2 — Dị Điểm Hỗn Loạn (`chaos_rift_trap`):** *Dimensional Summoning*. Bẫy rách không gian đảo ngược phím di chuyển và gây hiệu ứng ngẫu nhiên. Cooldown: 10s.
- **Skill 3 — Bão Tố Phân Rã (`chaos_entropy_nova`):** *Recursive Casting*. Quả cầu phát nổ ra 8 tia, mỗi tia lại nổ tiếp lần hai phủ kín chiến trường. Damage: 32.0. Cooldown: 18s.
- **Ultimate (Skill 4) — Khởi Nguyên Diệt Thế (`chaos_genesis_collapse`):** *Constellation Formation + Dimensional Summoning*. 8 ấn ký kết nối thành vòng tròn khổng lồ; cột hắc lôi hỗn nguyên giáng xuống xóa sổ quái vật trong bán kính 16 khối. Damage: 75.0. Cooldown: 90s.


---

## 5. VÒNG CHỌN HỆ VÀ QUY TẮC CHIẾN ĐẤU

### 5.1. Elemental Selection Wheel
- Giữ phím mở vòng chọn (phím đề xuất `T`) để mở radial wheel. **Lưu ý:** `T` mặc định mở chat trong Minecraft; keybind phải remappable và cần xử lý xung đột (hoặc đổi phím chat / chọn phím mặc định khác).
- Chỉ hiển thị các hệ người chơi đã thức tỉnh; di chuyển chuột để chọn và thả `T` để xác nhận.
- Khi đổi hệ, 3 ô kỹ năng thường và 1 ô Ultimate đổi sang bộ kỹ năng của hệ mới.
- Nội tại của hệ đang chọn là nội tại duy nhất được phép kiểm tra điều kiện kích hoạt.
- Người chơi chưa mở khóa Ultimate bằng Core Realm vẫn thấy ô Ultimate ở trạng thái khóa.

### 5.2. Cooldown, Mana và chuyển hệ
- Mana là một bể dùng chung cho tất cả hệ.
- Cooldown gắn với từng Skill ID, không gắn với ô Q/E/R/F; đổi hệ không đặt lại cooldown.
- Không thể đổi hệ trong lúc đang cast; đề xuất thời gian chuyển hệ 0.5 giây để chống spam (giá trị cần playtest).
- Hiệu ứng đã được kích hoạt trước khi đổi hệ được phép tồn tại đến hết thời lượng, nhưng không được kích hoạt nội tại hệ khác để cộng dồn cùng loại buff.
- Không thể dùng skill của hệ chưa thức tỉnh. Server xác thực mọi lần chọn hệ và cast skill.

### 5.3. Quy tắc thiết kế 3 + 1 + 1
- Mỗi hệ có đúng 3 kỹ năng thường, 1 Ultimate và 1 nội tại kích hoạt theo điều kiện.
- Không tạo thêm skill phụ bằng phím `V`; các hiệu ứng trước đây gắn với `V` được chuyển thành điều kiện kích hoạt nội tại hoặc cần được thiết kế lại thành một trong 3 kỹ năng thường.
- Nội tại không chiếm slot; Ultimate dùng một slot riêng, được mở khóa qua tiến trình Core Realm như tài liệu 02.
