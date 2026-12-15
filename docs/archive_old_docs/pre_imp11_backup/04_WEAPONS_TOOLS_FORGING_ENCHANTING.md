# ARCANA WORLD — HỆ THỐNG VŨ KHÍ, DỤNG CỤ, ÁO GIÁP, TIER HÓA & RÈN ĐÚC ENCHANT ĐA DẠNG
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Chuẩn thiết kế:** Blueprint Restructuring Version 1.0

---

## 1. TRIẾT LÝ TÁCH BẠCH: VŨ KHÍ vs. MA PHÁP (WEAPON & MAGIC SEPARATION)

Trong Arcana World:
- **Ma Pháp (Magic Schools):** Cung cấp các quyền năng siêu nhiên, đạn đạo nguyên tố, khống chế diện rộng và khả năng thao túng thực tại của bản thân nhân vật.
- **Vũ Khí (Weapons & Gear):** Đại diện cho phong cách chiến đấu vật lý hoặc công nghệ Magitech bổ trợ.
- **Sự Kết Hợp Độc Đáo (Build Diversity):** Cùng một người chơi hệ Hỏa nhưng khi dùng các vũ khí khác nhau sẽ tạo nên lối chơi hoàn toàn khác biệt:
  - *Hỏa + Katana Không Gian:* Đấu sĩ cận chiến tốc độ cao, chém nhanh áp sát thiêu đốt.
  - *Hỏa + Đại Kiếm Hỗn Mang:* Đấu sĩ bộc phá hạng nặng, vung đòn chậm nhưng gây nổ diện rộng cực lớn.
  - *Hỏa + Súng Lục Ray Điện:* Xạ thủ ma pháp tầm xa, vừa thả diều vừa bắn tỉa điện từ.
  - *Thủy + Thương Dài:* Đấu sĩ kiểm soát cự ly, đẩy lùi và giữ khoảng cách an toàn.
  - *Ám + Dao Găm Ám Sát:* Sát thủ luồn sau lưng, dồn đòn chí mạng kết liễu.

---

## 2. KHO VŨ KHÍ, ÁO GIÁP & CÔNG CỤ ĐA DẠNG (COMPREHENSIVE ARMORY)

---

### 2.1. DANH MỤC 16 VŨ KHÍ CHIẾN ĐẤU

| Tên Vũ Khí | Item ID (`arcanaworld:`) | Tier | Phong Cách Tác Chiến | Kỹ Năng Độc Quyền (`Shift + Chuột Phải`) |
| :--- | :--- | :---: | :--- | :--- |
| **Kiếm Sĩ Quan Thợ Săn** | `hunter_officer_saber` | **T3** | Cận chiến cân bằng, tăng tốc chạy khi chém trúng | — (Vũ khí T3 không có skill độc quyền) |
| **Kiếm Lửa Rực Cháy** | `flamebound_sword` | **T5** | Cận chiến hỏa diệm, gây bỏng nhiệt độ cao | **Việt Hỏa Song Trảm (Cross-Slash):** Phóng vệt chém chữ X lửa bay xa 14 khối, thiêu đốt và phát nổ. Cooldown: 18s. |
| **Đại Kiếm Hỗn Mang Trảm Hồn**| `chaos_reaper_greatsword` | **T6** | Cận chiến hạng nặng, chém chậm sát thương chuẩn | **Hỗn Mang Trảm Hồn Quyết:** Cắm kiếm tạo Lãnh Vực rút máu quái vật, kết liễu bằng nhát chém khổng lồ từ tầng mây. Cooldown: 60s. |
| **Thanh Katana Cắt Không Gian**| `spatial_severance_katana`| **T5** | Cận chiến siêu tốc, chém xuyên giáp | **Hư Không Thiểm Trảm:** Lướt xuyên qua 4 quái vật trong nháy mắt, chém liên hoàn 3 nhát không gian. Cooldown: 22s. |
| **Thương Lôi Điện Cao Áp** | `lightning_lance` | **T5** | Đâm tầm xa 4.5 khối, tích điện giật lan | **Lôi Kích Liên Hoàn:** Ném thương cắm xuống đất biến thành cột thu lôi giật 8 tia sét làm tê liệt quái 3s. Cooldown: 20s. |
| **Lưỡi Hái Băng Hà Hàn Khí** | `cryo_scythe` | **T4** | Quét góc rộng 180°, làm chậm diện rộng | — |
| **Dao Găm Bóng Tối Ám Sát** | `shadow_stiletto` | **T4** | Đâm lén cực nhanh, chí mạng từ sau lưng x2.5 | — |
| **Chày Nện Hợp Kim Thổ Hạch** | `terran_sledgehammer` | **T4** | Đập đất tạo sóng chấn động làm choáng 1.2s | — |
| **Chuỳ Gai Thánh Quang** | `radiant_smite_mace` | **T4** | Đập mạnh, gây thêm 60% sát thương lên Undead | — |
| **Luân Đao Phong Nhận** | `gale_chakram` | **T3** | Ném đĩa bay tầm 18 khối rồi tự động bay về | — |
| **Roi Mây Gai Độc Sinh Học** | `botanical_thorn_whip` | **T3** | Quất roi tầm 6 khối trói chân quái 1.5s | — |
| **Súng Lục Ray Điện Thử Nghiệm**| `syndicate_experimental_rail_pistol` | **T4** | Bắn tỉa năng lượng xuyên 2 lớp tường gạch | — (Tích hợp cơ chế bắn đạn ray điện từ) |
| **Súng Lục Năng Lượng Plasma** | `plasma_energy_revolver` | **T4** | Bắn đạn plasma nổ nhiệt diện tích 3x3 | — (Tích hợp cơ chế nổ plasma) |
| **Súng Phóng Lưới Điện** | `hunter_restraint_net_launcher` | **T3** | Phóng lưới giữ chân quái vật trong 4 giây | — |
| **Ống Thổi Phi Kim Tẩm Độc** | `toxic_needle_blowpipe` | **T2** | Bắn kim độc tầm xa không gây tiếng ồn | — |
| **Trượng Xương Hắc Ám Triệu Hồn**| `necromantic_bone_staff` | **T6** | Ma pháp hắc ám, triệu hồi tay sai | **Vực Thẳm Quân Đoàn:** Triệu hồi 4 Cốt Binh Titan và 2 Cung Thủ Hư Không chiến đấu trong 30s. Cooldown: 65s. |

---

### 2.2. DANH MỤC 10 BỘ ÁO GIÁP & BẢO HỘ CHUYÊN DỤNG

1. **Bộ Giáp Hỗn Mang Nguyên Thủy — Chaos Core Exosuit (`chaos_helmet`, `chaos_chestplate`, `chaos_leggings`, `chaos_boots`):**
   - *Tier:* 6 (Mythic). Tổng giáp: 24 (+8 Toughness).
   - *Full-Set Bonus (Có điều kiện):* Kháng 30% sát thương nguyên tố; khi máu tụt dưới 20% kích hoạt màng bảo hộ hư vô giảm 50% sát thương nhận vào trong 3 giây (Cooldown nội tại: 90s).
2. **Bộ Đồ Chống Ô Nhiễm Sinh Học Cấp 4 — Level-4 Biohazard Hazmat Suit (`biohazard_containment_suit` + `hazmat_mask`):**
   - *Tier:* 3 (Rare). Miễn nhiễm sát thương độc axit và chướng khí; có bình thở dưới nước 10 phút.
3. **Áo Măng-Tô Hắc Ảnh The Veil — Veil Shadow Trenchcoat (`veil_shadow_trenchcoat` + `faceless_shadow_mask`):**
   - *Tier:* 3 (Rare). Khi ở vùng tối (Light Level < 7), quái vật giảm 40% tầm phát hiện; tăng +25% sát thương đánh lén.
4. **Áo Giáp Trụ Lũy Thổ Thạch — Terran Heavy Bulwark Chestplate (`terran_heavy_bulwark_armor`):**
   - *Tier:* 4 (Epic). Giảm 35% sát thương vụ nổ TNT/Creeper; miễn nhiễm hoàn toàn bị hất văng lùi.
5. **Xà Cạp Hỏa Thép Chống Nung — Flame-forged Heavy Greaves (`flame_guard_greaves`):**
   - *Tier:* 3 (Rare). Cho phép đi lại trên khối Magma và bề mặt Dung Nham trong 10 giây đầu không nhận sát thương.
6. **Bộ Đồ Lặn Áp Suất Đáy Sâu — Deep Dive Hydrophobic Suit (`aquatic_scuba_wetsuit` + `diving_rebreather_helmet`):**
   - *Tier:* 3 (Rare). Tăng 60% tốc độ bơi, tầm nhìn dưới nước trong suốt, không bị tiêu hao dưỡng khí.
7. **Đôi Giày Phong Hành Triệt Tiêu Rơi Ngã — Gale Boots of Feather Fall (`gale_boots`):**
   - *Tier:* 2 (Uncommon). Triệt tiêu 80% sát thương rơi ngã; cho phép nhảy 2 lần giữa không trung.
8. **Đôi Giày Tiêu Âm Yên Lặng — Silent Infrasound Stalker Boots (`sound_dampening_boots`):**
   - *Tier:* 3 (Rare). Mọi bước chạy nhảy không phát ra rung chấn âm thanh (miễn nhiễm bị phát hiện bởi Warden).
9. **Khung Trợ Lực Thủy Lực — Hydraulic Power Exoskeleton Rig (`exoskeleton_power_rig`):**
   - *Tier:* 4 (Epic). Mặc ở lưng: Tăng 20% tốc độ đào mỏ, mở rộng 18 ô túi chứa và tăng +3 sát thương cận chiến.
10. **Khiên Chống Bạo Động Thợ Săn — Hunter Standard Riot Shield (`hunter_standard_riot_shield`):**
    - *Tier:* 2 (Uncommon). Chặn 100% đạn đạo; chặn đòn cận chiến có 30% làm choáng kẻ tấn công 1.0s.

---

### 2.3. DANH MỤC 9 DỤNG CỤ SINH TỒN MA HÓA

1. `ember_pickaxe` — Cuốc Tự Nung: Tự nung quặng sắt/vàng/cát ngay khi đào.
2. `terran_shovel` — Xẻng Đào 3x3: Đào phẳng đất cát diện tích 3x3 khối một nhát.
3. `botanical_axe` — Rìu Đốn Cả Cây: Chặt gốc đổ sụp toàn bộ thân cây đại thụ.
4. `bloom_shears` — Kéo Tỉa Nở Hoa: Xén lông cừu x2 sản lượng, tỉa lá rơi hạt giống quý.
5. `abyssal_fishing_rod` — Cần Câu Vực Sâu: Câu được cổ vật và cá ma thuật rãnh biển.
6. `spatial_excavator_pickaxe` — Cuốc Chim Không Gian: Đào quặng xuyên tường cự ly 6 khối.
7. `hydro_hoe_auto_irrigate` — Cuốc Cày Tưới Ẩm: Cuốc đất 3x3 tự ngậm nước vĩnh viễn.
8. `gale_tether_grappling_hook` — Móc Bắn Dây Gió: Bắn dây kéo bay người lên nóc nhà hoặc vượt vực thẳm.
9. `seismic_ore_locator_hammer` — Búa Gõ Thăm Dò Mạch Khoáng: Phát sóng siêu âm làm quặng quý sáng xuyên tường trong 5 giây.

---

## 3. QUY TẮC CỘNG DỒN & NGÂN SÁCH CÂN BẰNG TOÀN CỤC (GLOBAL STACKING LIMITS)

Để bảo đảm trải nghiệm sinh tồn và chiến đấu không bị phá vỡ ở giai đoạn cuối game:

```
┌────────────────────────────────────────────────────────────────────────┐
│                   MỨC TRẦN GIỚI HẠN TOÀN CỤC (GLOBAL CAPS)            │
│                                                                        │
│ • Giảm Hồi Chiêu Toàn Cục (Global Cooldown Reduction): TỐI ĐA 35%.     │
│   (Mọi nguồn từ Mastery, Cảnh Giới, Giáp, Enchant cộng lại ≤ 35%).     │
│                                                                        │
│ • Xuyên Giáp Hiệu Quả (Effective Armor Penetration): TỐI ĐA 40%.       │
│   (Không kỹ năng hay enchant nào được phép bỏ qua 100% giáp của Boss). │
│                                                                        │
│ • Kháng Sát Thương Tối Đa (Damage Resistance Ceiling): TỐI ĐA 75%.      │
│   (Người chơi luôn phải nhận ít nhất 25% sát thương từ đòn đánh lớn).  │
│                                                                        │
│ • Kháng Khống Chế Liên Tục Của Boss (Diminishing CC Returns):          │
│   (Mỗi lần Boss bị làm choáng, thời gian choáng lần sau giảm 50%;      │
│   sau 3 lần liên tiếp, Boss miễn nhiễm choáng trong 10 giây).          │
└────────────────────────────────────────────────────────────────────────┘
```

---

## 4. HỆ THỐNG ENCHANT 4 NHÓM ĐA DẠNG (KHÔNG DÙNG SÁCH VANILLA)

Mọi Enchant đều được rèn trực tiếp tại **Đe Cơ Khí Thủy Lực** thông qua Lò Nung Cảm Ứng (1200°C – 1500°C) và nạp phụ gia khoáng thạch:

### 4.1. Nhóm 1: Enchant Chung Gia Cường (Universal Enchants)
- **Cường Lực Ma Thép (Arcane Sharpness I – V):** Tăng +5% đến +25% sát thương vật lý. (Phụ gia: Thỏi Hỏa Thép).
- **Tốc Trảm Xung Kích (Swiftslash I – III):** Tăng +10% đến +25% tốc độ vung vũ khí. (Phụ gia: Thỏi Đồng Khinh Lôi).
- **Hút Huyết Ma Đạo (Vampiric Drain I – III):** Hồi phục 4% đến 10% sát thương gây ra thành Máu. (Phụ gia: Huyết Tinh Thể).
- **Thiết Giáp Bất Hoại (Unbreakable):** Độ bền trở thành vĩnh cửu. (Phụ gia: Da Long Thú Tổng Hợp).
- **Bảo Hộ Nguyên Mạch (Protection I – V):** Tăng +2 đến +6 điểm giáp. (Phụ gia: Tấm Thép Thổ Nén).
- **Triệt Tiêu Chấn Động (Blast Dampener I – IV):** Giảm 25% đến 50% sát thương nổ. (Phụ gia: Hợp Chất Nhựa Polymer).

### 4.2. Nhóm 2: Enchant Riêng Kháng & Khuếch Đại Hệ (Elemental Enchants)
- **Kháng Hỏa Diệm (Fire Nullifier):** Giảm 50% sát thương từ hệ Hỏa, giảm 50% thời gian cháy.
- **Cách Điện Cao Thế (Shock Insulation):** Giảm 50% sát thương từ hệ Lôi, miễn tê liệt.
- **Kháng Axit Ăn Mòn (Corrosion Shield):** Giảm 50% sát thương độc axit, chống tụt giáp.
- **Khuếch Đại Hỏa Diệm (Ignis Amplification):** Tăng +20% sát thương kỹ năng Hỏa hệ.
- **Khuếch Đại Thủy Triều (Hydro Surge):** Tăng +20% sát thương và +30% lực đẩy lùi kỹ năng Thủy hệ.
- **Hư Không Xuyên Thấu (Spatial Reach):** Tăng tầm đánh cận chiến từ 3 khối lên **4.5 khối**.

### 4.3. Nhóm 3: Enchant Cường Hóa Kỹ Năng Độc Quyền (Exclusive Skill Enchants)
- **Xích Hỏa Cuồng Nộ:** Giảm 4 giây hồi chiêu của chiêu chém chữ X trên Kiếm Lửa.
- **Hư Không Đột Kích:** Chiêu lướt chém của Katana Không Gian chém thêm 1 quái vật phụ (+25% damage).
- **Lôi Thần Trấn Áp:** Cột thương lôi giáng thêm 2 tia sét hồ quang, thời gian tê liệt tăng thêm 1.5s.
- **Hỗn Mang Tận Diệt:** Lãnh Vực Hỗn Mang mở rộng bán kính thêm 3 khối.

### 4.4. Nhóm 4: Enchant Tiện Ích Công Cụ (Utility Enchants)
- **Khai Đào Phẳng 3x3:** Cho phép cuốc đá hoặc đào đất diện tích 3x3.
- **Hỏa Tinh Tự Nung:** Tự động nung quặng thành thỏi kim loại khi đào.
- **Đốn Cả Cây:** Chặt gốc cây đổ sụp cả thân cây.
- **Nam Châm Hút Quặng:** Vật phẩm đào ra tự bay vào túi đồ trong bán kính 6 khối.

---

## 5. CƠ CHẾ CHUYỂN HÓA VŨ KHÍ VANILLA LÊN TIER CUỐI (VANILLA TRANSMUTATION FORGING)

Người chơi có thể tận dụng trang bị Netherite hoặc Kim Cương Vanilla để đúc nâng cấp thành vũ khí tối thượng:

1. **Chuyển Hóa Đại Kiếm Hỗn Mang (Tier 6 Mythic):**
   - *Nguyên liệu gốc:* 1 Kiếm Netherite Vanilla.
   - *Phụ gia trong Lò Nung 1500°C:* 2 Thỏi Hỗn Mang Nguyên Thủy (`primal_chaos_ingot`) + 1 Khuôn Đúc Cổ Lưỡi Kiếm Hỗn Mang (`ancient_mold_chaos_blade`).
   - *Đập đe:* 5 nhát búa hoàn hảo trên Đe Thủy Lực $\rightarrow$ Chuyển hóa thành **Đại Kiếm Hỗn Mang Trảm Hồn (`chaos_reaper_greatsword`)**.
2. **Chuyển Hóa Kiếm Lửa Rực Cháy (Tier 5 Legendary):**
   - *Nguyên liệu:* 1 Kiếm Kim Cương Vanilla + 2 Thỏi Hỏa Thép + 1 Lõi Năng Lượng Ổn Định $\rightarrow$ Chuyển hóa thành **Kiếm Lửa Rực Cháy (`flamebound_sword`)**.
