# ARCANA WORLD — DANH MỤC VẬT PHẨM, NGUYÊN LIỆU & PHÂN LOẠI TIẾN TRÌNH (194 ITEMS)
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Chuẩn thiết kế:** Blueprint Restructuring Version 1.0

---

## 1. NGUYÊN TẮC PHÂN LOẠI & TIER HÓA VẬT PHẨM CHUẨN

Toàn bộ 194 vật phẩm trong Arcana World được phân cấp thành **6 Bậc (Tier 1 đến Tier 6)** và phân nhóm công năng chặt chẽ:
- **Tách Biệt Đan Dược Đột Phá vs. Dược Phẩm Phục Hồi Thường:** Đan dược đột phá cảnh giới (Breakthrough Catalysts) chỉ dùng cho các cột mốc thăng cấp Linh Hải, không phải là bình máu hay thuốc hồi mana thông thường.
- **Phân Loại Hồi Phục Mana:**
  - *Hồi phục tức thì (Burst Mana):* Hồi nhanh nhưng có thời gian chờ (cooldown 6s giữa 2 lần nuốt) để tránh spam.
  - *Hồi phục từ từ (Over-Time Mana):* Hiệu quả tổng thể cao hơn, dùng trong lúc thám hiểm hoặc chuẩn bị giao tranh.
- **Giới Hạn Nghiêm Ngặt Các Vật Phẩm Tăng Chỉ Số Vĩnh Viễn:** Bát Canh Dưỡng Thể (`meridian_nourishing_broth`) có giới hạn sử dụng tối đa **10 bát cho toàn bộ nhân vật** (tăng tối đa +50 Max Mana vĩnh viễn), loại bỏ khả năng cày cuốc chỉ số vô hạn.

---

## 2. BẢNG PHÂN LOẠI CHI TIẾT 194 VẬT PHẨM

---

### NHÓM I: TIỀN TỆ, GIẤY TỜ & CHỨNG TỪ (14 ITEMS)

| STT | Item ID (`arcanaworld:`) | Tên Tiếng Việt | English Name | Tier | Vai Trò Gameplay & Giới Hạn |
| :---: | :--- | :--- | :--- | :---: | :--- |
| **001** | `arcana_id_card` | Căn Cước Thợ Săn Số Hóa | Arcana Digital ID Card | **T1** | Bất hoại (Soulbound). Lưu NBT dữ liệu Cảnh Giới, số dư ₳, điểm uy tín. |
| **002** | `credit_token_1` | Đồng Tín Chỉ (₳1) | Arcana Copper Token | **T1** | Tiền tệ cơ bản mệnh giá 1₳. Mua bánh mì, hạt giống, trả phí xe buýt. |
| **003** | `credit_token_100` | Bạc Tinh Thể (₳100) | Arcana Silver Ingot | **T2** | Mệnh giá 100₳. Dùng mua phôi kim loại, trả phí dịch vụ rèn đúc. |
| **004** | `credit_token_10000` | Vàng Ma Tinh Nén (₳10.000) | Arcana Gold Ingot | **T4** | Mệnh giá 10.000₳. Đấu giá cổ vật, mua linh kiện súng ray điện. |
| **005** | `black_market_credit_voucher` | Phiếu Tín Dụng Chợ Đen | Black Market Credit Voucher | **T3** | Tiền nặc danh dùng trong các sòng bạc và tiệm cầm đồ The Veil. |
| **006** | `bounty_contract_seal` | Con Dấu Khế Ước Thợ Săn | Bounty Contract Seal | **T2** | Chứng từ hoàn thành săn boss để đổi thưởng tại ATM Ma Pháp. |
| **098** | `underground_blood_contract` | Bản Hợp Đồng Máu Hắc Thị | Underground Blood Pact Scroll | **T4** | Hợp đồng nguy hiểm của The Veil, thưởng lớn nhưng bị thợ săn đô thị truy nã. |
| **105** | `black_market_smuggler_coin` | Đồng Xu Buôn Lậu Hắc Thị | Smuggler Gold Challenge Coin | **T3** | Tín vật mở cửa các căn hầm chợ đen ngụy trang trong thành phố. |
| **108** | `forged_travel_visa` | Thị Thực Giả Mạo Cấp Phép | Forged High-Security Travel Visa | **T3** | Vượt qua cổng rào laser an ninh mà không bị kích hoạt báo động. |
| **189** | `research_black_box` | Hộp Đen Trạm Nghiên Cứu | Derelict Station Research Black Box | **T4** | Chứa dữ liệu mã hóa giải mã bản vẽ công nghệ tối mật. |
| **190** | `security_keycard_lvl1` | Thẻ Từ An Ninh Tầng 1 | Security Access Keycard Level 1 | **T2** | Mở khóa kho tiếp tế và phòng lễ tân trạm nghiên cứu ngầm. |
| **191** | `security_keycard_lvl2` | Thẻ Từ An Ninh Tầng 2 | Security Access Keycard Level 2 | **T3** | Mở khóa phòng nuôi cấy mô sinh học và lò phản ứng. |
| **192** | `security_keycard_lvl3` | Thẻ Từ An Ninh Tầng 3 | Security Access Keycard Level 3 | **T4** | Mở khóa phòng giam mẫu vật cấm và hòm báu bí mật. |
| **194** | `ominous_trial_vault_key` | Chìa Khóa Hòm Trial Ominous | Ominous Trial Vault Key | **T5** | Mở khóa hòm báu Trial Chambers 1.21.1 nhận Khuôn Đúc Cổ. |

---

### NHÓM II: KHOÁNG SẢN & QUẶNG NGUYÊN TỐ (16 ITEMS)

| STT | Item ID (`arcanaworld:`) | Tên Tiếng Việt | English Name | Tier | Tầng Địa Chất Chuẩn 1.21.1 |
| :---: | :--- | :--- | :--- | :---: | :--- |
| **007** | `raw_ember` | Mảnh Hỏa Thạch Thô | Raw Ember Shard | **T2** | Tầng Deepslate Y: -20m kề dung nham. Luyện Thỏi Hỏa Thép. |
| **008** | `raw_aquamarine` | Cục Thủy Tinh Thô | Raw Aquamarine Chunk | **T2** | Đáy rãnh đại dương Y: 0m. Chế thuốc lặn và vũ khí hệ Thủy. |
| **009** | `raw_terran` | Mảnh Thổ Hạch Thô | Raw Terran Core Piece | **T2** | Đáy thế giới Y: -60m sát Bedrock. Rèn xẻng 3x3 và giáp hộ thể. |
| **010** | `raw_verdant` | Búi Bào Tử Mộc Thô | Raw Verdant Spore Cluster | **T2** | Hang Lush Caves Y: +40m. Luyện dược liệu hồi máu và đan dược. |
| **011** | `raw_gale_quartz` | Thạch Anh Gió Thô | Raw Gale Quartz | **T2** | Đỉnh núi cao Y: +200m. Chế tạo giày gió và hợp kim nhẹ. |
| **012** | `raw_storm_crystal` | Tinh Thể Lôi Thô | Raw Storm Crystal | **T3** | Mỏ sét nhiễm điện. Phụ gia rèn vũ khí sốc điện giật lan. |
| **013** | `raw_umbral_iron` | Quặng Sắt Bóng Tối Thô | Raw Umbral Iron Chunk | **T3** | Hang tối không ánh sáng Y: -50m. Rèn áo măng-tô tàng hình. |
| **014** | `spatial_crystal_shard` | Mảnh Tinh Thể Không Gian | Spatial Crystal Shard | **T4** | Vết Nứt Tier 3+. Phụ gia tăng tầm đánh cận chiến lên 4.5m. |
| **015** | `void_matter_clump` | Cục Vật Chất Hư Vô | Void Matter Clump | **T5** | Vết Nứt Tier 4+. Dùng chế tạo vũ khí hư không và kén ngủ đông. |
| **016** | `primordial_fossil_amber` | Hổ Phách Cổ Huyết | Primordial Fossil Amber | **T5** | Hóa thạch ngầm cổ đại. Chiết xuất huyết thanh thức tỉnh gen. |
| **017** | `abyssal_pearl_cluster` | Cụm Trân Châu Vực Sâu | Abyssal Pearl Cluster | **T3** | Câu từ rãnh biển sâu. Rèn khiên thủy triều và thuốc thở. |
| **018** | `radiant_sunstone_shard` | Mảnh Nhật Tinh Thạch | Radiant Sunstone Shard | **T4** | Đỉnh núi cao hấp thụ quang năng. Rèn vũ khí thánh quang. |
| **019** | `soul_cinder_coal` | Than Linh Hồn Ma Hóa | Soul Cinder Coal | **T3** | Nhiên liệu Lò Cảm Ứng, duy trì nhiệt độ đỏ rực 1500°C. |
| **020** | `glacium_ice_crystal` | Tinh Thể Băng Vĩnh Cửu | Glacium Ice Crystal | **T3** | Đỉnh sông băng không tan. Phụ gia rèn vũ khí làm chậm đối thủ. |
| **021** | `magnetic_lodestone_core` | Lõi Đá Nam Châm Từ Tính | Magnetic Lodestone Core | **T3** | Mỏ sắt nhiễm từ ngầm. Hút quặng rơi vào túi đồ tự động. |
| **022** | `chaos_fleck_dust` | Bụi Khoáng Hỗn Mang | Chaos Fleck Dust | **T4** | Lắng đọng quanh tâm chấn vết nứt. Bột xúc tác luyện Thỏi Hỗn Mang. |

---

### NHÓM III: HỢP KIM MAGITECH & LINH KIỆN CÔNG NGHIỆP (18 ITEMS)

| STT | Item ID (`arcanaworld:`) | Tên Tiếng Việt | English Name | Tier | Dây Chuyền Sản Xuất & Ứng Dụng |
| :---: | :--- | :--- | :--- | :---: | :--- |
| **023** | `flame_forged_ingot` | Thỏi Hỏa Thép | Flame-forged Ingot | **T3** | Luyện trong Lò Cảm Ứng (Sắt + Hỏa Thạch). Rèn Kiếm Lửa và Giáp Hỏa. |
| **024** | `gale_copper_ingot` | Thỏi Đồng Khinh Lôi | Gale-Copper Ingot | **T2** | Đồng + Thạch Anh Gió. Giảm 50% trọng lượng trang bị. |
| **025** | `terran_dense_plate` | Tấm Thép Thổ Nén | Terran Dense Plate | **T3** | Ép trong Máy Ép Thủy Lực. Rèn Khiên Chống Bạo Động và Giáp Trụ Lũy. |
| **026** | `primal_chaos_ingot` | Thỏi Hỗn Mang Nguyên Thủy | Primal Chaos Ingot | **T6** | Hợp kim tối thượng. Đúc Đại Kiếm Hỗn Mang và Giáp Hỗn Mang. |
| **027** | `trial_heavy_ingot` | Thỏi Kim Loại Nặng Trial | Trial Heavy Ingot | **T4** | Thu thập từ Trial Chamber. Rèn đòn xuyên giáp và nòng súng ray. |
| **028** | `stabilized_energy_core` | Lõi Năng Lượng Ổn Định | Stabilized Energy Core | **T3** | Lắp ráp Lò Luyện, Máy Ép và Cột Dẫn Ma đô thị. |
| **029** | `hydraulic_piston_arm` | Tay Đẩy Thủy Lực | Hydraulic Piston Arm | **T3** | Pít-tông cơ khí lắp ráp Máy Ép Tinh Thể và Đe Thủy Lực. |
| **030** | `resonance_microchip` | Vi Mạch Cộng Hưởng | Resonance Microchip | **T4** | In bằng mực bạc dẫn ma. Chế tạo Máy Dò và Bảng Điện Tử. |
| **031** | `arcane_conductive_wire` | Cuộn Dây Dẫn Ma Bọc Cao Su | Insulated Arcane Wire | **T2** | Dây cáp chịu điện áp 500.000V ma pháp nối giữa các khối máy. |
| **032** | `reinforced_quartz_glass` | Kính Thạch Anh Cường Lực | Reinforced Quartz Glass | **T3** | Kính chống nổ 1200.0, dùng xây buồng quan sát thí nghiệm. |
| **033** | `mutated_resin_polymer` | Hợp Chất Nhựa Cây Biến Dị | Mutated Resin Polymer | **T3** | Phụ gia rèn enchant Giảm Chấn Nổ cho áo giáp. |
| **034** | `tungsten_carbide_rod` | Thanh Vonfram Cacbua | Enchanted Tungsten Rod | **T4** | Kim loại chịu nhiệt 3.400°C. Làm nòng Súng Ray Điện và Mũi Khoan. |
| **035** | `cryo_coolant_canister` | Bình Dung Dịch Siêu Làm Lạnh | Cryo Coolant Canister | **T3** | Giải nhiệt khẩn cấp ngăn nổ Lò Cảm Ứng khi nung đỏ liên tục. |
| **036** | `alchemical_catalyst_solvent` | Dung Môi Xúc Tác Hóa Dược | Alchemical Catalyst Solvent | **T3** | Nấu Huyết Thanh Tẩy Tủy và tháo gỡ phụ gia enchant khỏi vũ khí. |
| **037** | `synthetic_dragon_leather` | Da Long Thú Tổng Hợp | Synthetic Dragon Leather | **T5** | Phụ gia rèn enchant Bất Hoại (Unbreakable) cho trang bị. |
| **038** | `superconductor_ribbon` | Dải Băng Siêu Dẫn | Superconductor Ribbon | **T4** | Dẫn truyền điện 100% không điện trở, lắp ráp súng Plasma. |
| **039** | `biological_matrix_gel` | Gel Sinh Học Dẫn Ma | Bio-Matrix Gel | **T3** | Chất nền nuôi cấy mô tế bào và chế tạo thuốc hồi sinh linh thú. |
| **040** | `anti_magnetic_mesh` | Lưới Chắn Từ Kháng Phép | Anti-Magnetic Mesh | **T3** | Dệt vào áo giáp để chống lực hút nam châm và bẫy điện. |

---

### NHÓM IV: ĐAN DƯỢC ĐỘT PHÁ & DƯỢC PHẨM TIÊU HAO (35 ITEMS)

#### 1. Đan Dược Đột Phá Cảnh Giới (Breakthrough Catalysts — Chỉ dùng khi đạt 100% tiến trình)
- `meridian_opening_pill` (Item 059 — T2): Đột phá Linh Hải lên Cấp 1 (Khai Mạch).
- `condensation_seal_pill` (Item 060 — T3): Đột phá Linh Hải lên Cấp 2 (Ngưng Ấn).
- `inscription_rune_pill` (Item 061 — T3): Đột phá Linh Hải lên Cấp 3 (Lập Văn).
- `domain_expansion_pill` (Item 062 — T4): Kích hoạt thử thách Lôi Kiếp để đột phá Cấp 4 (Dựng Vực).
- `metamorphic_evolution_elixir` (Item 063 — T5): Dược dịch tế luyện thể phách đột phá Cấp 5 (Thiên Biến).
- `law_comprehension_tome` (Item 064 — T6): Sách ngộ đạo kích hoạt thử thách Tâm Ma đột phá Cấp 6 (Pháp Tắc).

#### 2. Dược Phẩm Hồi Phục & Bổ Trợ (Recovery & Combat Stims)
- `instant_mana_capsule` (Item 155 — T2): Hồi phục tức thì 60 Mana (Cooldown sử dụng giữa 2 viên: 6 giây).
- `enlightenment_tea` (Item 058 — T2): Uống tăng 30% tốc độ tích lũy kinh nghiệm Mastery trong 5 phút.
- `qi_gathering_incense` (Item 057 — T2): Đốt cạnh bồ đoàn tăng 100% tốc độ hồi Mana khi thiền định.
- `soul_soothing_bath_salts` (Item 067 — T2): Ngâm mình giải trừ trạng thái Nghịch Chuyển Kinh Mạch khi đột phá thất bại.
- `volcanic_magma_salve` (Item 070 — T2): Cao dán miễn nhiễm sát thương dung nham trong 2 phút.
- `hyper_adrenaline_shot` (Item 157 — T3): Khi máu dưới 2 tim: tự động hồi 4 tim ảo và cấp Tăng Tốc III trong 6s.
- `anti_freeze_thaw_brew` (Item 158 — T2): Rã đông ngay lập tức và kháng lạnh 3 phút.
- `anti_venom_broad_spectrum` (Item 159 — T2): Giải trừ mọi loại độc tố axit và chướng khí.
- `golden_apple_juice_infusion` (Item 160 — T3): Nhận hiệu ứng Hấp Thụ Sát Thương IV trong 45 giây.
- `berserker_combat_stim` (Item 161 — T3): Tăng 25% sát thương cận chiến trong 20s (sau đó giảm 10% tốc chạy trong 5s).
- `meridian_nourishing_broth` (Item 165 — T2): Tăng vĩnh viễn +5 Max Mana (**GIỚI HẠN TỐI ĐA 10 BÁT TOÀN GAME**).
- `meridian_cleansing_serum` (Item 156 — T4): Uống tại Buồng Tái Cấu Trúc để xóa bỏ 1 hệ ma pháp phụ.
- `purifying_holy_water_flask` (Item 166 — T3): Ném tạo vùng thánh hóa gây sát thương lên quái Undead.
- `live_pathogen_vial` (Item 193 — T5): Mẫu vật cấm sinh học đổi thưởng tiền Credit lớn tại The Veil.

#### 3. Thức Ăn & Thuốc Nuôi Dưỡng Linh Thú (Spirit Beast Supplies)
- `spirit_beast_feed` (Item 073 — T1): Hồi 30% máu và tăng 10 điểm thân mật cho thú cưng.
- `predator_meat_stew` (Item 074 — T2): Tăng 20% sát thương đòn cắn của thú săn mồi trong 10 phút.
- `herbivore_mana_hay` (Item 075 — T2): Tăng tốc độ di chuyển và sức kéo cho thú ăn cỏ.
- `beast_evolution_catalyst` (Item 077 — T4): Cho thú cưng Cấp 50 uống để tiến hóa ngoại hình mọc cánh và x2 chỉ số.
- `beast_revival_draught` (Item 083 — T3): Hồi sinh thú cưng đã tử trận ngay lập tức.
- `chaos_mutation_serum` (Item 088 — T4): Kích hoạt đột biến gen cho thú (tăng 30% máu).

---

### NHÓM V: PHỤ KIỆN CURIOS, BẢN VẼ & KHUÔN ĐÚC (18 ITEMS)

| STT | Item ID (`arcanaworld:`) | Tên Tiếng Việt | English Name | Tier | Hiệu Ứng Phụ Kiện Đeo & Bản Vẽ |
| :---: | :--- | :--- | :--- | :---: | :--- |
| **065** | `meridian_protection_amulet` | Hộ Mạch Ngọc Phù | Meridian Ward Amulet | **T3** | Dây chuyền: Giảm 40% sát thương phản phệ khi cạn kiệt Mana. |
| **066** | `astral_meditation_crystal` | Tinh Thần Ngộ Đạo Thạch | Astral Meditation Crystal | **T4** | Giữ khi thiền định tăng 50% hiệu suất tích lũy Mastery. |
| **120** | `reinforced_mineral_backpack` | Ba Lô Chuyên Dụng Quặng | Heavy Miner Arcane Backpack | **T3** | Ba lô mở rộng 27 ô chỉ chứa quặng và thỏi kim loại. |
| **167** | `volt_accumulator_ring` | Nhẫn Tụ Điện Cao Thế | Volt Accumulator Ring | **T3** | Nhẫn: Tích lũy điện khi chạy, giải phóng sốc sét khi đánh cận chiến. |
| **168** | `tranquil_water_pendant` | Mặt Dây Chuyền Thủy Ngân | Tranquil Water Pendant | **T3** | Dây chuyền: Giảm 15% tiêu hao Mana của kỹ năng hệ Thủy/Băng. |
| **169** | `hunter_badge_rank_d` | Huy Hiệu Thợ Săn Cấp D | Hunter Badge Rank D | **T1** | Cho phép nhận hợp đồng quái Tier 1. |
| **170** | `hunter_badge_rank_c` | Huy Hiệu Thợ Săn Cấp C | Hunter Badge Rank C | **T2** | Cho phép mua phôi hợp kim Tier 2. |
| **171** | `hunter_badge_rank_b` | Huy Hiệu Thợ Săn Cấp B | Hunter Badge Rank B | **T3** | Giảm 10% phí dịch vụ rèn đúc tại NPC Arthur. |
| **172** | `hunter_badge_rank_a` | Huy Hiệu Thợ Săn Cấp A | Hunter Badge Rank A | **T4** | Cho phép mua linh kiện súng ray và đạn plasma. |
| **173** | `hunter_badge_rank_s` | Huy Hiệu Thợ Săn Cấp S | Hunter Badge Rank S | **T5** | Mở khóa quyền mua bản vẽ máy móc tối mật. |
| **174** | `black_market_decryptor` | Bộ Giải Mã Chợ Đen | Black Market Encrypted Cipher | **T3** | Bắt sóng các chuyến hàng buôn lậu rơi dù ngẫu nhiên. |
| **175** | `phoenix_rebirth_feather_charm` | Bùa Lông Phượng Hoàng | Phoenix Rebirth Feather Charm | **T4** | Cứu mạng khi dính đòn chí tử, hồi sinh với 30% máu (hồi chiêu 15 phút). |
| **176** | `gravity_stabilizer_ankle_ring` | Vòng Chân Ổn Định Trọng Lực | Gravitational Anchor Ring | **T3** | Vòng chân: Miễn nhiễm hoàn toàn hiệu ứng bay lơ lửng. |
| **177** | `spell_vamp_blood_ruby_ring` | Nhẫn Huyết Ngọc Hút Máu | Blood Ruby Spell-Vamp Ring | **T4** | Nhẫn: Hút 6% sát thương ma pháp chuyển thành máu bản thân. |
| **178** | `prismatic_elemental_lens` | Lăng Kính Phổ Quang Lục Giác | Prismatic Hex-Lens | **T4** | Tăng +15% sát thương cho các đòn đánh mang thuộc tính hỗn hợp. |
| **179** | `mana_sponge_talisman` | Bùa Bọt Biển Hút Năng Lượng | Mana Sponge Talisman | **T3** | Hút 5% Mana tiêu hao của đối thủ kề bên chuyển về cho mình. |
| **180** | `chrono_pocket_watch` | Đồng Hồ Quả Quýt Vặn Xoắn | Chronos Pocket Watch | **T5** | Chuột phải làm chậm quái xung quanh 50% trong 2.5s (CD: 60s). |
| **181** | `blueprint_induction_smelter` | Bản Vẽ: Lò Luyện Cảm Ứng | Schematic: Induction Smelter | **T3** | Bản vẽ bắt buộc để lắp ráp Lò Cảm Ứng Magitech. |
| **182** | `blueprint_hydraulic_densifier` | Bản Vẽ: Máy Ép Thủy Lực | Schematic: Hydraulic Densifier | **T3** | Bản vẽ bắt buộc để lắp ráp Máy Ép Tinh Thể. |
| **183** | `blueprint_alchemical_centrifuge`| Bản Vẽ: Máy Ly Tâm | Schematic: Alchemical Centrifuge| **T3** | Bản vẽ bắt buộc để lắp ráp Máy Ly Tâm Hóa Dược. |
| **184** | `ancient_mold_chaos_blade` | Khuôn Đúc: Kiếm Hỗn Mang | Ancient Mold: Chaos Greatsword | **T6** | Khuôn đúc cổ đại đúc Đại Kiếm Hỗn Mang từ Kiếm Netherite. |
| **185** | `ancient_mold_exosuit` | Khuôn Đúc: Giáp Hỗn Mang | Ancient Mold: Chaos Core Exosuit| **T6** | Khuôn đúc cổ đại đúc Bộ Giáp Hỗn Mang. |
| **186** | `rune_fire_infusion` | Đá Phù Chú: Hỏa Ngưng Tụ | Rune of Fire Infusion | **T3** | Phụ gia rèn enchant thiêu đốt hỏa diệm. |
| **187** | `rune_terran_ward` | Đá Phù Chú: Thổ Kiên Cố | Rune of Terran Ward | **T3** | Phụ gia rèn enchant tăng giáp và kháng nổ. |
| **188** | `rune_gale_swiftness` | Đá Phù Chú: Phong Hành | Rune of Gale Swiftness | **T3** | Phụ gia rèn enchant tăng tốc độ di chuyển. |
