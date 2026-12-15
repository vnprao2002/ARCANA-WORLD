# KẾ HOẠCH SẢN XUẤT, NÂNG CẤP & CHUẨN HÓA TOÀN DIỆN TÀI NGUYÊN ĐỒ HỌA 2D/3D (`06_ASSET_CREATION_PLAN`)
**Phiên bản:** `1.0.0 — Complete 2D/3D Asset Production & Hand-Transform Specification`  
**Ngày lập kế hoạch:** `2026-11-18`  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Tuân thủ Quy chuẩn:** `PART 5 (Asset Standards & 3D Hand Transforms)` & `PART 6.1 (Strict Tooling Rules)`  
**Mục tiêu:** Thiết lập đặc tả mỹ thuật, công cụ sản xuất hợp lệ, danh mục 100% các tài nguyên cần tạo mới / sửa đổi / giữ lại cho đủ **216 Vật phẩm**, **17 Hệ Ma Pháp**, **68 Kỹ năng chủ động + 17 Nội tại**, **19 Khối máy móc + 7 Khối quặng**, **12 Thực thể**, cùng **Bảng chuẩn hóa tọa độ Pivot `[8, 8, 8]` & thông số `display` cho 10 Archetypes Vũ khí và 17 Công cụ sinh tồn**.

---

## 1. QUY CHUẨN MỸ THUẬT, CÔNG CỤ SẢN XUẤT & ĐỘ PHÂN GIẢI BẮT BUỘC (PART 5 & PART 6.1)

### 1.1. Phong Cách Nghệ Thuật Bắt Buộc (`Minecraft-Style Blocky Pixel Art`)
1. **Đường nét & Hình khối:**
   - Mọi tài nguyên 2D (Icon, Texture khối, GUI) và 3D (Model vũ khí, máy móc, thực thể, giáp) bắt buộc tuân thủ phong cách **`Minecraft-style blocky pixel art`**.
   - **Đặc trưng cốt lõi:** Điểm ảnh sắc nét (`Nearest-Neighbor`), phân bậc sáng tối rõ ràng (`Stepped Shading`), bảng màu kiểm soát chặt chẽ (`12–32 màu` cho mỗi vật phẩm/khối), viền ngoài (`Outline`) tối màu tạo độ nổi khối rõ trên nền túi đồ Minecraft.
   - **Cấm tuyệt đối:** Không bo tròn mượt kiểu đồ chơi 3D hay phong cách *Pixelmon* nhiều đa giác; không dùng bộ lọc làm mờ (`Bilinear / Bicubic Interpolation`); không thu nhỏ trực tiếp ảnh AI `1024×1024` xuống mà không qua bước lượng tử hóa bảng màu (`Palette Quantization`) và tỉa lại từng pixel viền.
2. **Định dạng File & Kênh Trong Suốt (`Alpha Channel`):**
   - Toàn bộ file ảnh trong `src/main/resources/` bắt buộc lưu ở định dạng **PNG 32-bit RGBA (`Format32bppArgb`)**.
   - Đối với Item Icon, School Icon và VFX Decal: nền xung quanh vật thể phải **trong suốt 100% (`Alpha = 0`)**, không có viền trắng/đen nửa trong suốt (`semi-transparent halo`) hay nền vuông đặc (`Format24bppRgb`).

### 1.2. Quy Tắc Cấm Dùng Python Vẽ Asset & Phân Định Công Cụ Hợp Lệ (PART 6.1)
> [!CAUTION]
> **QUY TẮC BẮT BUỘC VỀ CÔNG CỤ TẠO ASSET (PART 6.1):**
> - **CẤM TUYỆT ĐỐI việc dùng script Python (`PIL / Pillow / Matplotlib / PyCairo`) để tự vẽ texture, icon vật phẩm, icon kỹ năng hay sprite 2D.**
> - Script `d:\rpg-mod\tools\generate_water_icons.py` **phải ngừng sử dụng hoàn toàn** để tạo icon mới và được chuyển vào khu lưu trữ `assets_archive/legacy_assets/gui/deprecated_scripts/`.
> - **Công cụ hợp lệ duy nhất:**
>   1. **Asset 2D (Item Icons, Skill Icons, School Icons, Block 6-Face Textures):** Sử dụng công cụ tạo ảnh chuyên dụng (**ImageGen / Nano Banana / trình biên tập Pixel Art chuyên nghiệp**) kết hợp quy trình chuẩn hóa lưới pixel art và tách nền RGBA sạch.
>   2. **Asset 3D (Weapons, Tools, Machines, Entities, Armor):** Sử dụng **Blockbench** (định dạng `java_block` cho Block/Item tĩnh và `geckolib_model` / `.bbmodel` cho Thực thể, Giáp & Máy móc có hoạt ảnh).
>   3. **VFX Procedural Java (`tools/GenerateVfxTextures.java`):** Được giữ lại duy nhất cho các hạt hiệu ứng hình học/cổ tự hệ Hỏa đã nghiệm thu đạt chuẩn pixel art.

### 1.3. Quy Chuẩn Độ Phân Giải & Thiết Kế 6 Mặt Khối (`Resolution & 6-Face Block Standard`)
| Phân Loại Tài Nguyên | Độ Phân Giải Chuẩn | Quy Tắc Kỹ Thuật Bắt Buộc |
| :--- | :---: | :--- |
| **1. Item Icons** *(Vũ khí, Công cụ, Nguyên liệu, Đan dược, Trang sức, Giáp)* | **Ưu tiên `64×64`**<br>*(Tối thiểu `32×32` cho vật phẩm đơn giản)* | • **Không dùng `16×16` làm chuẩn chính cho Item Icon** để đảm bảo chi tiết sắc sảo của vũ khí Magitech, phù chú và linh kiện.<br>• **Cấm upscale nội suy** từ `16×16` lên `64×64`. Các icon mới đều thiết kế trực tiếp trên lưới **`64×64`**. |
| **2. Magic School Icons & Skill Icons** *(17 Hệ + 68 Active + 17 Passive)* | **`64×64`** | • Viền biểu tượng cách mép khung ít nhất `2px–4px` trong suốt để hiển thị đẹp ở cả kích thước `20×20` trên HUD và `32×32` trên `ArcanaHubScreen`. |
| **3. Block Textures (6 Mặt Khối Chức Năng & Quặng)** | **`32×32` hoặc `64×64`** *(Đồng bộ lưới pixel art)*<br>UV Atlas 3D: `64×64` – `256×256` | • **Thiết kế phân biệt đủ 6 mặt (`Top`, `Bottom`, `North/Front`, `South/Back`, `East/Right`, `West/Left`)** cho toàn bộ các khối chức năng/máy móc dạng khối hộp hoặc có giao tiếp Sided Inventory (`WorldlyContainer`):<br>&nbsp;&nbsp;– **`Top (UP)`:** Phễu/khe nạp nguyên liệu đầu vào hoặc cổng thu lôi/tụ linh.<br>&nbsp;&nbsp;– **`North / Front`:** Bảng điều khiển chính, màn hình hiển thị, cửa lò nung và đèn LED báo 8 trạng thái FSM.<br>&nbsp;&nbsp;– **`South / Back`:** Cổng kết nối nguồn năng lượng Pylon, hộp cầu chì hoặc ống xả áp.<br>&nbsp;&nbsp;– **`East / West (Left / Right)`:** Khe nạp phụ gia/nhiên liệu/bình làm mát (`Coolant/Fuel/Solvent`) và khe tản nhiệt.<br>&nbsp;&nbsp;– **`Bottom (DOWN)`:** Chân đế chịu lực và cửa xả thành phẩm (`Output`). |

---

## 2. KẾ HOẠCH SẢN XUẤT & CHUẨN HÓA ĐẦY ĐỦ 216 VẬT PHẨM (`001`–`216`)

Tổng số **216 Vật phẩm quy chuẩn** tại `05_MATERIALS_AND_ITEM_CATALOG.md` được chia thành **4 nhóm khối lượng công việc cụ thể** dưới đây (tổng cộng: `98 + 5 + 38 + 75 = 216 Items`):

### 2.1. Nhóm A — 5 Vật Phẩm Quặng Thô Cần Thay Thế Khẩn Cấp (`REPLACE 1024×1024 RGB24 -> 64×64 RGBA`)
| Cat № | Item ID (`arcanaworld:`) | Trạng Thái Lỗi Hiện Tại | Đặc Tả Thiết Kế Mới (`64×64 Format32bppArgb` Blocky Pixel Art) |
| :-: | :--- | :--- | :--- |
| **007** | `raw_ember` | `1024×1024` RGB24 nền đặc (`393 KB`) | Cụm tinh thể đá lửa góc cạnh màu cam đỏ rực (`#FF4500`..`#FFD166`) bám xỉ than đen `#2B2D42`, nền trong suốt 100%. |
| **008** | `raw_aquamarine` | `1024×1024` RGB24 nền đặc (`422 KB`) | Khối thạch anh biển sâu xanh ngọc lam (`#00B4D8`..`#CAF0F8`) nhiều mặt cắt lăng trụ sắc nét, nền trong suốt 100%. |
| **009** | `raw_terran` | `1024×1024` RGB24 nền đặc (`257 KB`) | Hạch quặng đá bazan nặng màu nâu đồng và vàng đất (`#7F4F24`..`#DDB892`), khối vuông chắc nịch, nền trong suốt 100%. |
| **010** | `raw_verdant` | `1024×1024` RGB24 nền đặc (`416 KB`) | Cụm quặng ngọc lục bảo phát bào tử sinh học xanh lá (`#2D6A4F`..`#95D5B2`), nền trong suốt 100%. |
| **011** | `raw_gale_quartz` | `1024×1024` RGB24 nền đặc (`254 KB`) | Mảnh thạch anh gió trắng xanh bạc hà (`#A8DADC`..`#F1FAEE`) uốn xoắn nhẹ dạng tinh thể sắc, nền trong suốt 100%. |

### 2.2. Nhóm B — 38 Vật Phẩm Mới Chỉ Có File `.jpg` (`1024×1024`) Cần Tạo Mới Thành PNG `64×64` RGBA & Model JSON
Toàn bộ 38 vật phẩm dưới đây đang chỉ có ảnh concept `.jpg` nền đặc trong `assets/texture/items/`. Cần tạo mới 38 file `textures/item/<id>.png` (`64×64` RGBA blocky pixel art) và 38 file `models/item/<id>.json` (`"parent": "minecraft:item/generated"`):

| STT | Cat № | Item ID (`arcanaworld:`) | Tên Vật Phẩm & Hướng Thiết Kế Pixel Art (`64×64` RGBA) |
| :-: | :-: | :--- | :--- |
| 1 | **001** | `arcana_id_card` | Thẻ căn cước kim loại pha kính xanh cyan, có chip vàng và biểu tượng Hội Thợ Săn. |
| 2 | **003** | `credit_token_100` | Thỏi bạc tinh thể khắc số `100 ₳` và mạch dẫn sáng xanh lam. |
| 3 | **004** | `credit_token_10000` | Thỏi vàng ma tinh nén phát sáng rực rỡ khắc ấn ký `10,000 ₳`. |
| 4 | **005** | `black_market_credit_voucher` | Thẻ bài kim loại đen viền tím hắc ám của tổ chức The Veil. |
| 5 | **006** | `bounty_contract_seal` | Cuộn giấy da đóng dấu sáp đỏ hình đầu lâu quái thú và huy hiệu kiếm. |
| 6 | **012** | `raw_storm_crystal` | Cụm tinh thể tím điện quang (`#7209B7`..`#4CC9F0`) phóng tia sét nhỏ. |
| 7 | **013** | `raw_umbral_iron` | Khối quặng sắt đen tuyền (`#10002B`..`#5A189A`) viền khói tím hấp thụ ánh sáng. |
| 8 | **014** | `spatial_crystal_shard` | Mảnh pha lê đa diện màu tím bạc phản chiếu không gian phân mảnh. |
| 9 | **015** | `void_matter_clump` | Khối vật chất hư vô đen đặc có tâm xoáy tím hồng bất định. |
| 10 | **016** | `primordial_fossil_amber` | Khối hổ phách vàng cam trong suốt khóa giọt máu cổ đại đỏ thẫm ở tâm. |
| 11 | **018** | `radiant_sunstone_shard` | Mảnh đá mặt trời vàng kim (`#FFB703`..`#FFFFFF`) tỏa hào quang thánh khiết. |
| 12 | **019** | `soul_cinder_coal` | Cục than đá nứt rãnh phát lửa xanh linh hồn (`#00F5D4`) và cam nhiệt. |
| 13 | **020** | `glacium_ice_crystal` | Tinh thể băng vĩnh cửu lục giác xanh băng (`#48CAE4`..`#FFFFFF`). |
| 14 | **022** | `chaos_fleck_dust` | Cụm bụi khoáng thạch lấp lánh hạt đỏ-tím-đen hỗn mang. |
| 15 | **023** | `flame_forged_ingot` | Thỏi hợp kim thép đỏ sẫm có rãnh mạch dung nham sáng rực. |
| 16 | **024** | `gale_copper_ingot` | Thỏi đồng pha ngọc lục nhạt khắc hoa văn cánh gió. |
| 17 | **026** | `primal_chaos_ingot` | Thỏi hợp kim thần thoại T6 đen-tím nứt vân năng lượng hồng ngọc. |
| 18 | **027** | `trial_heavy_ingot` | Thỏi kim loại công nghiệp nặng màu xám chì đinh tán đồng của Trial Chambers. |
| 19 | **028** | `stabilized_energy_core` | Lõi cầu năng lượng xanh cyan bọc khung đồng và vòng từ trường. |
| 20 | **029** | `hydraulic_piston_arm` | Xi-lanh thủy lực thép nén gắn ống dẫn dầu áp suất cao. |
| 21 | **033** | `mutated_resin_polymer` | Khối nhựa tổng hợp màu xanh lục pha hổ phách dẻo dai. |
| 22 | **049** | `cultivation_meditation_mat` | Đệm lụa thiền định thêu hoa sen xanh lam và viền chỉ vàng (dùng làm icon túi đồ cho khối `049`). |
| 23 | **057** | `qi_gathering_incense` | Bó nhang trầm hương gỗ xanh tỏa làn khói linh khí bạc. |
| 24 | **058** | `enlightenment_tea` | Chén trà sứ trắng bốc hơi tuyết lam thanh khiết. |
| 25 | **059** | `meridian_opening_pill` | Viên đan dược tròn màu đỏ chu sa vân vàng mở kinh mạch C1. |
| 26 | **060** | `condensation_seal_pill` | Viên đan dược màu xanh biển sâu khắc ấn ký ngưng tụ C2. |
| 27 | **061** | `inscription_rune_pill` | Viên đan dược màu tím lôi quang nổi cổ tự sáng C3. |
| 28 | **062** | `domain_expansion_pill` | Viên đan dược đa sắc bọc vòng tinh vân không gian C4. |
| 29 | **065** | `meridian_protection_amulet` | Bùa ngọc bích bọc đồng khắc trận pháp hộ mạch. |
| 30 | **066** | `astral_meditation_crystal` | Quả cầu pha lê tinh giới đặt trên đế đồng nhỏ. |
| 31 | **067** | `soul_soothing_bath_salts` | Hũ thủy tinh đựng muối khoáng xanh ngọc phát sáng dịu. |
| 32 | **068** | `resonance_tuning_fork` | Âm thoa chữ U bằng đồng khinh lôi phát sóng âm xanh. |
| 33 | **070** | `volcanic_magma_salve` | Hũ sáp cao dán màu cam dung nham nắp sắt. |
| 34 | **071** | `ocean_depth_pressure_capsule` | Viên nang kim loại-thủy tinh chứa dịch xanh chịu áp lực biển sâu. |
| 35 | **074** | `predator_meat_stew` | Bát súp thịt quái hầm đỏ đậm bốc khói cay nồng. |
| 36 | **075** | `herbivore_mana_hay` | Bó cỏ khô ánh xanh ngọc buộc dây thừng. |
| 37 | **076** | `undead_phylactery_collar` | Vòng cổ thú bằng sắt đen gắn bình linh hồn xanh lục ma quái. |
| 38 | **156** | `meridian_cleansing_serum` | Ống nghiệm pha lê chứa huyết thanh trắng bạc tinh khiết tẩy hệ phụ. |

### 2.3. Nhóm C — 75 Vật Phẩm Chưa Có Bất Kỳ File Ảnh Nào (`CREATE NEW 64×64 RGBA PNG + MODEL JSON / 3D MODEL`)
Đây là 75 vật phẩm trong danh mục `216 Items` hiện **chưa có cả file `.png` lẫn `.jpg`**. Danh sách đầy đủ 75 vật phẩm cần thiết kế mới hoàn toàn:

| Phân Nhóm | Số Lượng | Danh Sách Cụ Thể (`Cat №` — `Item ID` — Tên Thiết Kế) |
| :--- | :---: | :--- |
| **1. Tiền Tệ, Chìa Khóa & Vật Phẩm Nhiệm Vụ** | **5 Items** | • `002` `credit_token_1` (Đồng xu tín chỉ đồng `1 ₳`)<br>• `189` `research_black_box` (Hộp đen ghi dữ liệu trạm nghiên cứu màu cam-đen chống sốc)<br>• `192` `security_keycard_lvl3` (Thẻ từ an ninh Tầng 3 màu đỏ-vàng tối mật)<br>• `193` `live_pathogen_vial` (Ống nghiệm khóa sinh học chứa mẫu virus tím phát quang)<br>• `194` `ominous_trial_vault_key` (Chìa khóa đồng đen gắn ngọc cam xanh mở Ominous Vault / Rift T5) |
| **2. Khoáng Sản & Linh Kiện Công Nghiệp Magitech** | **13 Items** | • `017` `abyssal_pearl_cluster` (Cụm ngọc trai biển sâu ánh tím lam)<br>• `021` `magnetic_lodestone_core` (Lõi đá từ tính đen quấn cuộn cảm đỏ-xanh)<br>• `025` `terran_dense_plate` (Tấm thép thổ nén dày dập đinh tán)<br>• `030` `resonance_microchip` (Vi mạch bán dẫn ma pháp chân vàng)<br>• `031` `arcane_conductive_wire` (Cuộn dây đồng dẫn ma bọc cao su xanh)<br>• `034` `tungsten_carbide_rod` (Thanh trục hợp kim Vonfram xám bóng)<br>• `035` `cryo_coolant_canister` (Bình khí nén làm lạnh màu xanh băng có đồng hồ áp suất)<br>• `036` `alchemical_catalyst_solvent` (Bình tam giác chứa dung môi hóa dược xanh lục)<br>• `037` `synthetic_dragon_leather` (Tấm da rồng tổng hợp vảy đỏ đen ánh kim)<br>• `038` `superconductor_ribbon` (Cuộn băng siêu dẫn ánh tím lôi điện)<br>• `039` `biological_matrix_gel` (Hũ gel sinh học vàng mật ong pha bào tử)<br>• `040` `anti_magnetic_mesh` (Tấm lưới đan sợi đồng và sắt chống từ trường)<br>• `122` *(Đã có PNG ở Nhóm D)* |
| **3. Khối Chức Năng & Máy Móc Chưa Có Model/Icon** *(Trong 19 khối, 6 khối đã có 3D model, `049` đã có ở Nhóm B; còn 12 khối sau)* | **12 Items** | • `032` `reinforced_quartz_glass` (Khối kính thạch anh khung thép chống nổ)<br>• `047` `magitech_anvil` (Đe thủy lực ma pháp — ưu tiên dựng 3D Block Model + Icon)<br>• `048` `security_laser_barrier` (Trụ phát tia laser an ninh)<br>• `050` `gathering_qi_beacon` (Tụ linh trận đài bằng đá khắc cổ tự)<br>• `051` `cultivation_acceleration_gate` (Vòng cổng tụ linh gia tốc)<br>• `052` `beast_stasis_pod` (Buồng kính ngủ đông hồi sinh Linh Thú)<br>• `053` `anomaly_containment_vault` (Két sắt chì khóa sinh học chống bức xạ)<br>• `054` `bulletin_board_terminal` (Bảng hợp đồng điện tử màn hình xanh)<br>• `055` `magitech_sprinkler` (Vòi phun sương mạch nguyên xoay 4 hướng)<br>• `056` `underground_radio_transceiver` (Đài vô tuyến quân sự có ăng-ten ngầm)<br>• `087` `spirit_training_dummy` (Hình nhân gỗ bọc giáp thép gắn đồng hồ đo DPS)<br>• `107` `camouflaged_wall_safe` (Két sắt âm tường có khe ngụy trang) |
| **4. Đan Dược C5–C6, Thực Phẩm & Vật Phẩm Linh Thú** | **9 Items** | • `063` `metamorphic_evolution_elixir` (Bình ngọc đựng dịch Niết Bàn ngũ sắc C5)<br>• `064` `law_comprehension_tome` (Sách cổ Pháp Tắc bìa đen-vàng lơ lửng cổ tự C6)<br>• `069` `bottled_lightning_charge` (Bình thủy tinh nhốt tia sét sống)<br>• `072` `ancestral_bloodline_awakener` (Ống tiêm huyết mạch cổ đại đỏ rực)<br>• `073` `spirit_beast_feed` (Túi viên thức ăn dinh dưỡng cho Linh Thú)<br>• `077` `beast_evolution_catalyst` (Tinh cầu xúc tác tiến hóa Linh Thú Lv 50)<br>• `153` `arcane_wheat_loaf` (Ổ bánh mì nướng vàng rắc hạt linh thảo xanh)<br>• `154` `caustic_mushroom_extract` (Lọ chiết xuất nấm độc tím sẫm ăn mòn)<br>• `155` `instant_mana_capsule` (Viên nén Mana cấp tốc xanh dương sáng — vật phẩm kinh tế trọng tâm) |
| **5. Trang Bị Bảo Hộ, Bản Vẽ, Khuôn Đúc & Đá Phù Chú** | **8 Items** | • `151` `exoskeleton_power_rig` (Khung xương trợ lực thủy lực đeo lưng)<br>• `152` `invisibility_cloaking_cloak` (Áo choàng sợi quang học bẻ cong ánh sáng)<br>• `181` `blueprint_induction_smelter` (Cuộn bản vẽ kỹ thuật xanh lam: Lò luyện cảm ứng)<br>• `182` `blueprint_hydraulic_densifier` (Cuộn bản vẽ kỹ thuật: Máy ép thủy lực)<br>• `183` `blueprint_alchemical_centrifuge` (Cuộn bản vẽ kỹ thuật: Máy ly tâm hóa dược)<br>• `184` `ancient_mold_chaos_blade` (Khuôn đá cổ đại khắc hình Đại kiếm Hỗn Mang)<br>• `186` `rune_fire_infusion` (Đá phù chú khắc ấn Hỏa đỏ cam)<br>• `187` `rune_terran_ward` (Đá phù chú khắc ấn Thổ vàng nâu) |
| **6. Chín (9) Vũ Khí Archetype Mở Rộng Mới (`195`–`203`)** | **9 Items** | • `195` `arcana_spear` (Thương dẫn ma chiến thuật cán dài mũi thép đỏ)<br>• `196` `arcana_halberd` (Kích phá giáp hợp kim lưỡi rìu kết hợp mũi giáo)<br>• `197` `dual_daggers` (Cặp song đao liên ảnh hắc thiết)<br>• `198` `impact_gauntlets` (Đôi quyền giáp xung lực gắn pít-tông thủy lực)<br>• `199` `arcana_crossbow` (Nỏ nặng dẫn ma cánh đồng khinh lôi)<br>• `200` `repeater_crossbow` (Nỏ liên thanh cơ khí gắn hộp tiếp tên trên lưng)<br>• `201` `arcane_rifle` (Súng trường tụ ma nòng dài gắn ống ngắm thạch anh)<br>• `202` `arcane_focus` (Pháp khí tinh thể lơ lửng trong vòng đồng dẫn phép)<br>• `203` `arcane_scattergun` (Súng tán xạ áp suất nòng đôi hạng nặng) |
| **7. Tám (8) Công Cụ Sinh Tồn Mở Rộng Mới (`204`–`211`)** *(Lưu ý: `112` `bloom_shears` đã có 3D model trong `assets/texture/3d/Bloom_Harvesting_Shears/` nhưng chưa có 2D PNG, tính gộp vào đây là 9)* | **9 Items** | • `112` `bloom_shears` (Xuất 3D model từ `Bloom_Harvesting_Shears` + tạo icon 2D `64×64`)<br>• `204` `ore_extractor` (Máy khoan/kẹp tách lõi quặng cầm tay)<br>• `205` `resonance_scanner` (Máy quét cộng hưởng cầm tay có màn hình radar)<br>• `206` `construction_wand` (Trượng xây dựng đầu tinh thể không gian)<br>• `207` `terrain_shaper` (Máy phóng xung chấn tạo địa hình `3×3`)<br>• `208` `botanical_harvester` (Liềm gặt thảo dược lưỡi cong xanh lục)<br>• `209` `irrigation_controller` (Remote điều khiển hệ thống vòi phun sương)<br>• `210` `rift_detector` (La bàn/máy dò hướng cổng Vết Nứt 256m)<br>• `211` `beast_restraint_tool` (Súng/gậy phát vòng từ trường giữ chân Linh Thú) |
| **8. Năm (5) Mô-Đun Nâng Cấp Máy Móc (`212`–`216`)** | **5 Items** | • `212` `module_speed` (Thẻ mô-đun vi mạch màu Đỏ Cam biểu tượng tia chớp gia tốc)<br>• `213` `module_efficiency` (Thẻ mô-đun vi mạch màu Xanh Lá biểu tượng lá chắn tiết kiệm điện)<br>• `214` `module_capacity` (Thẻ mô-đun vi mạch màu Vàng Đồng biểu tượng khoang chứa mở rộng)<br>• `215` `module_cooling` (Thẻ mô-đun vi mạch màu Xanh Băng gắn ống dẫn dung dịch hàn băng)<br>• `216` `module_automation` (Thẻ mô-đun vi mạch màu Tím gắn bánh răng/cánh tay tự động đẩy đồ) |
| **9. Năm (5) Máy Móc Đã Có 3D Model Nhưng Chưa Có Icon 2D Riêng (Đang dùng Block Model làm Item)** | **5 Items** | • `041` `induction_smelter` (Đổi ID từ `arcana_induction_smelter`, sửa `display` 3D model)<br>• `042` `hydraulic_densifier` (Đổi ID từ `hydraulic_crystal_densifier`, sửa `display` 3D model)<br>• `043` `alchemical_centrifuge` (Sửa `display` 3D model)<br>• `044` `arcana_terminal` (Sửa `display` 3D model)<br>• `045` `mana_pylon_node` & `046` `resonance_chamber` (Đã tính 1 trong 6 máy; tổng 6 máy 3D + 12 máy mới + 1 `meditation_mat` = 19 máy). |

### 2.4. Nhóm D — 98 Vật Phẩm Đã Có PNG `32×32` Cần Làm Sạch Bảng Màu, Nâng Cấp Lên `64×64` & Chuẩn Hóa 3D/Handheld (`KEEP WITH MODIFICATION`)
- **4 Vũ khí/Công cụ đã có 3D Model (`109` `ember_pickaxe`, `111` `botanical_axe`, `123` `flamebound_sword`, `137` `plasma_energy_revolver`):** Giữ 3D Model nhưng bắt buộc căn lại gốc tọa độ về `[8, 8, 8]`, sửa `display`, và đổi bảng màu xanh băng của `flamebound_sword` sang lửa đỏ cam.
- **5 Công cụ/Vũ khí đã có 3D Model trong `assets/texture/3d/` (`110` `terran_shovel`, `113` `abyssal_fishing_rod`, `114` `spatial_excavator_pickaxe`, `117` `hydro_hoe_auto_irrigate`, `129` `gale_chakram`):** Xuất `.bbmodel` sang `models/item/blockbench/<id>.json` với tâm `[8, 8, 8]` và `display` chuẩn.
- **19 Vũ khí/Công cụ 2D còn lại:** Đổi `"parent"` trong `models/item/<id>.json` từ `"minecraft:item/generated"` sang `"minecraft:item/handheld"` kèm khối `"display"` theo đúng Archetype tại Mục 6 bên dưới; nâng cấp texture từ `32×32` nhiễu màu lên **`64×64` blocky pixel art**.
- **70 Vật phẩm Giáp, Trang sức, Đan dược, Thiết bị còn lại:** Khử nhiễu gradient (`Color Quantization` về `16–24` màu chuẩn), làm sắc đường viền pixel và nâng cấp đồng bộ lên **`64×64`**.

---

## 3. KẾ HOẠCH CHUẨN HÓA 17 ICON HỆ MA PHÁP, 68 ICON KỸ NĂNG CHỦ ĐỘNG & 17 ICON NỘI TẠI (`64×64`)

### 3.1. Chuẩn Hóa 17 Icon Hệ Ma Pháp (`src/main/resources/assets/arcanaworld/textures/gui/schools/<school_id>.png` — `64×64 RGBA`)

| STT | School ID (`arcanaworld:`) | Tên Hệ | File Hiện Tại (`textures/gui/schools/`) | Hành Động Thực Thi Cụ Thể |
| :-: | :--- | :--- | :--- | :--- |
| 01 | `fire` | Hỏa | `fire.png` (`64×64` RGBA) | **`KEEP WITH MODIFICATION`** — Làm sắc nét viền pixel và giảm số màu nhiễu. |
| 02 | `water` | Thủy | `water.png` (`64×64` RGBA) | **`KEEP WITH MODIFICATION`** — Làm sắc nét viền pixel. |
| 03 | `earth` | Thổ | `earth.png` (**LỖI: `0` pixel trong suốt, nền vuông đặc**) | **`REPLACE` / `KEEP WITH MODIFICATION`** — Tách bỏ hoàn toàn nền vuông đặc RGB24, chuyển sang `Format32bppArgb` trong suốt và tỉa lại viền pixel đá nâu vàng. |
| 04 | `wind` | Phong | `wind.png` (**LỖI: `0` pixel trong suốt, nền vuông đặc**) | **`REPLACE` / `KEEP WITH MODIFICATION`** — Tách bỏ nền vuông đặc RGB24, chuyển sang `Format32bppArgb` trong suốt, làm sắc cánh lốc xanh bạc hà. |
| 05 | `plant` | Mộc | `plant.png` (**LỖI: `0` pixel trong suốt, nền vuông đặc**) | **`REPLACE` / `KEEP WITH MODIFICATION`** — Tách bỏ nền vuông đặc RGB24, chuyển sang `Format32bppArgb` trong suốt. |
| 06 | `lightning` | Lôi | `lightning.png` (`64×64` RGBA) | **`KEEP WITH MODIFICATION`** — Làm sạch viền полупрозрачный (semi-transparent edge). |
| 07 | `ice` | Băng | `ice.png` (`64×64` RGBA) | **`KEEP WITH MODIFICATION`** — Làm sạch viền pixel. |
| 08 | `metal` | Kim | `metal.png` (`64×64` RGBA) | **`KEEP WITH MODIFICATION`** — Làm sạch viền pixel. |
| 09 | `poison` | Độc | `poison.png` (`64×64` RGBA) | **`KEEP WITH MODIFICATION`** — Làm sạch viền pixel. |
| 10 | `light` | Quang | `light.png` (`64×64` RGBA) | **`KEEP WITH MODIFICATION`** — Làm sạch viền pixel. |
| 11 | `shadow` | Ám | `shadow.png` (`64×64` RGBA) | **`KEEP WITH MODIFICATION`** — Làm sạch viền pixel. |
| 12 | `sound` | Âm Thanh | `sound.png` (`64×64` RGBA) | **`KEEP WITH MODIFICATION`** — Làm sạch viền pixel. |
| 13 | `blood` | Huyết | Đang đặt tên là `ancestral_blood.png` | **`KEEP WITH MODIFICATION`** — **Đổi tên file từ `ancestral_blood.png` sang `blood.png`** khớp với Registry ID `arcanaworld:blood`. |
| 14 | `gravity` | Trọng Lực | **CHƯA CÓ** | **`CREATE NEW`** — Thiết kế mới `gravity.png` (`64×64` RGBA): Quả cầu trọng trường tím thẫm có 2 vòng quỹ đạo bẻ cong không gian xung quanh. |
| 15 | `spatial` | Không Gian | Đang đặt tên là `space.png` | **`KEEP WITH MODIFICATION`** — **Đổi tên file từ `space.png` sang `spatial.png`** khớp với Registry ID `arcanaworld:spatial`. |
| 16 | `chrono` | Thời Gian | **CHƯA CÓ** | **`CREATE NEW`** — Thiết kế mới `chrono.png` (`64×64` RGBA): Bánh răng đồng hồ cát vàng kim pha lê xanh thời không khắc kim La Mã. |
| 17 | `chaos` | Hỗn Mang | `chaos.png` (`64×64` RGBA) | **`KEEP WITH MODIFICATION`** — Làm sạch viền pixel. |

### 3.2. Danh Mục 68 Icon Kỹ Năng Chủ Động + 17 Icon Nội Tại (`textures/gui/skills/<school>/<id>.png` — `64×64 RGBA`)
Mỗi hệ trong 17 hệ có đúng **5 file icon `64×64` RGBA** đặt tại `src/main/resources/assets/arcanaworld/textures/gui/skills/<school_id>/` (gồm 4 Active Skills + 1 Passive):

| STT | Hệ (`<school_id>`) | Icon Nội Tại (`Passive`) | Icon Skill 1 (`Cadence`) | Icon Skill 2 (`Control/Mobility/Defense`) | Icon Skill 3 (`Burst/Zone`) | Icon Skill 4 (`Ultimate`) | Nguồn Tái Sử Dụng / Tạo Mới |
| :-: | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **01** | `fire` | `fire_ember_affinity.png` | `fire_spark_slash.png` | `fire_thermal_vortex.png` | `fire_serpent_surge.png` | `fire_meteor_cataclysm.png` | **Ánh xạ & chuẩn hóa từ 24 icon Hỏa sẵn có:** `molten_core` -> Passive; `thermal_edge` -> Skill 1; `infernal_ring` -> Skill 2; `flame_serpent` -> Skill 3; `inferno_impact` -> Skill 4. |
| **02** | `water` | `water_tidal_response.png`| `water_jet_needle.png` | `water_bubble_prison.png` | `water_tidal_wave.png` | `water_leviathan_maelstrom.png`| **Ánh xạ & chuẩn hóa từ 21 icon Thủy sẵn có:** `reversal_current` -> Passive; `water_jet` -> Skill 1; `hydro_sphere` -> Skill 2; `tide_surge` -> Skill 3; `abyssal_maelstrom` -> Skill 4. |
| **03** | `earth` | `earth_stone_anchor.png` | `earth_pebble_burst.png` | `earth_bulwark_wall.png` | `earth_spike_line.png` | `earth_continental_fracture.png`| **Tạo mới 5 icon `64×64` RGBA** (Tông nâu đá bazan `#7F4F24`, vàng thổ `#DDB892`, cam địa nhiệt). |
| **04** | `wind` | `wind_lightness.png` | `wind_razor_blade.png` | `wind_slipstream_dash.png`| `wind_typhoon_vortex.png` | `wind_vacuum_tempest.png` | **Tạo mới 5 icon `64×64` RGBA** (Tông xanh ngọc gió `#64DFDF`..`#F1FAEE`). |
| **05** | `plant` | `plant_living_bark.png` | `plant_thorn_dart.png` | `plant_grasping_roots.png`| `plant_bramble_patch.png` | `plant_primeval_grove.png` | **Tạo mới 5 icon `64×64` RGBA** (Tông xanh lục rừng già `#2D6A4F`, gai gỗ nâu, hoa phát sáng `#95D5B2`). |
| **06** | `lightning`| `lightning_voltage_reservoir.png`| `lightning_jolt.png`| `lightning_flash_step.png`| `lightning_pylon_array.png`| `lightning_thunder_lance.png` | **Tạo mới 5 icon `64×64` RGBA** (Tông xanh điện `#00F5D4`, tím lôi `#7209B7`, trắng hồ quang). |
| **07** | `ice` | `ice_frost_reaction.png` | `ice_shard_flurry.png` | `ice_glacial_wall.png` | `ice_blizzard_nova.png` | `ice_absolute_zero.png` | **Tạo mới 5 icon `64×64` RGBA** (Tông xanh băng `#00B4D8`..`#CAF0F8`). |
| **08** | `metal` | `metal_guard_assault.png`| `metal_shrapnel_needle.png`| `metal_magnetic_grasp.png`| `metal_sword_storm.png` | `metal_colossus_aegis.png` | **Tạo mới 5 icon `64×64` RGBA** (Tông xám thép `#8D99AE`, bạc sáng `#EDF2F4`, tia từ trường vàng/xanh). |
| **09** | `poison` | `poison_toxic_affinity.png`| `poison_acid_spit.png` | `poison_miasma_veil.png` | `poison_epidemic_burst.png`| `poison_plague_deluge.png` | **Tạo mới 5 icon `64×64` RGBA** (Tông xanh axit `#80ED99` và tím độc `#5A189A`). |
| **10** | `light` | `light_last_bastion.png` | `light_beam_lance.png` | `light_purifying_bloom.png`| `light_solar_flare.png` | `light_divine_retribution.png` | **Tạo mới 5 icon `64×64` RGBA** (Tông vàng thánh quang `#FFB703`..`#FFFFFF`). |
| **11** | `shadow` | `shadow_veil_assault.png`| `shadow_dagger_strike.png`| `shadow_grave_grasp.png` | `shadow_mirage_slash.png` | `shadow_eclipse_annihilation.png`| **Tạo mới 5 icon `64×64` RGBA** (Tông đen hắc ám `#10002B`, viền tím khói `#9D4EDD`). |
| **12** | `sound` | `sound_resonance_modes.png`| `sound_ripple_dart.png` | `sound_barrier_wall.png` | `sound_resonance_shatter.png`| `sound_cacophony_ruin.png` | **Tạo mới 5 icon `64×64` RGBA** (Tông xanh sóng âm `#48CAE4` và đồng cộng hưởng). |
| **13** | `blood` | `blood_sanguine_instinct.png`| `blood_spike_lance.png`| `blood_tether_curse.png` | `blood_boiling_surge.png` | `blood_crimson_dragon.png` | **Tạo mới 5 icon `64×64` RGBA** (Tông đỏ huyết ngọc `#9B2226`..`#AE2012`). |
| **14** | `gravity`| `gravity_polarity.png` | `gravity_pulse_blast.png`| `gravity_zero_field.png` | `gravity_singularity_pull.png`| `gravity_event_horizon.png` | **Tạo mới 5 icon `64×64` RGBA** (Tông tím lỗ đen `#240046`, vòng sáng khúc xạ `#E0AAFF`). |
| **15** | `spatial`| `spatial_stability.png` | `spatial_rift_blade.png` | `spatial_swap_matrix.png` | `spatial_gate_barrage.png` | `spatial_reality_severance.png`| **Tạo mới 5 icon `64×64` RGBA** (Tông xanh-tím không gian `#3A0CA3`..`#4CC9F0`, vết nứt kính bạc). |
| **16** | `chrono` | `chrono_temporal_rhythm.png`| `chrono_velocity_arrow.png`| `chrono_deceleration_zone.png`| `chrono_paradox_reversal.png`| `chrono_absolute_stasis.png` | **Tạo mới 5 icon `64×64` RGBA** (Tông vàng đồng hồ `#FCA311` và xanh thời không `#14213D`). |
| **17** | `chaos` | `chaos_entropy_cycle.png`| `chaos_entropy_bolt.png` | `chaos_rift_trap.png` | `chaos_entropy_nova.png` | `chaos_genesis_collapse.png` | **Tạo mới 5 icon `64×64` RGBA** (Tông đỏ-tím-đen hỗn mang `#F72585`..`#3A0CA3`). |

---

## 4. KẾ HOẠCH SẢN XUẤT & SỬA ĐỔI 19 KHỐI CHỨC NĂNG/MÁY MÓC & 7 KHỐI QUẶNG (6-FACE & 3D BLOCK MODELS)

### 4.1. Bảy (7) Khối Quặng Nguyên Tố & Trung Cấp (Kèm 5 Biến Thể Deepslate = 12 Block Models)
Thay thế toàn bộ 6 file texture quặng `64×64` nhiễu hạt hiện tại bằng bộ texture blocky pixel art ăn khớp hoàn hảo với vân đá `minecraft:block/stone` và `minecraft:block/deepslate`:

| STT | Ore Block ID (`arcanaworld:`) | Biến Thể Deepslate (`arcanaworld:`) | Đặc Tả Vân Quặng Pixel Art & Hiệu Ứng Khối |
| :-: | :--- | :--- | :--- |
| 1 | `ember_ore` | `deepslate_ember_ore` | Mạch tinh thể đỏ cam rực (`#FF4500`..`#FFD166`) nứt trên nền đá Stone / Deepslate; phát sáng `Light Level 7`. |
| 2 | `aquamarine_ore` | `deepslate_aquamarine_ore` | Tinh thể lục giác xanh biển (`#00B4D8`..`#90E0EF`) khảm sâu vào nền đá Stone / Deepslate. |
| 3 | `terran_ore` | `deepslate_terran_ore` | Khối mạch quặng đồng-vàng đất vuông vức, viền đá gia cố dày (`Blast Res 1200.0`). |
| 4 | `verdant_ore` | `deepslate_verdant_ore` | Tinh thể ngọc lục bảo kèm đốm bào tử phát quang xanh lá (`#52B788`) trên nền Stone / Deepslate. |
| 5 | `gale_quartz_ore` | *(Chỉ sinh ở núi cao $Y=+80..+256$ trên nền Stone)* | Các mũi thạch anh trắng-xanh bạc hà mọc chéo sắc nét trên nền Stone. |
| 6 | `storm_crystal_ore` | *(Chỉ sinh ở cao nguyên $Y=+90..+220$ trên nền Stone)* | Mạch tinh thể tím-xanh điện quang зигзаг như tia sét trên nền Stone. |
| 7 | *(Chỉ sinh ở tầng sâu $Y=-60..-30$)* | `deepslate_umbral_iron_ore` | Vệt quặng sắt đen bóng viền tím sẫm ẩn trên nền đá sâu Deepslate. |

### 4.2. Mười Chín (19) Khối Chức Năng & Máy Móc Magitech (Sửa 6 Model 3D Hiện Có + Thiết Kế 13 Khối Còn Lại)

#### A. Sáu (6) Khối Đã Có Model 3D Trong `models/block/` (`KEEP WITH MODIFICATION`)
1. **`induction_smelter` (Item `041` — đổi tên từ `arcana_induction_smelter`):**
   - **Sửa lỗi lệch tâm:** Cộng **`[+8, 0, +8]`** vào toàn bộ 122 cubes trong `models/block/induction_smelter.json` để đưa từ `[-8.28..8.28]` về đúng `[0..16, 0..16, 0..16]`.
   - Thêm `"parent": "minecraft:block/block"`, `"particle": "arcanaworld:block/induction_smelter"` và các variant xoay ngang `facing` trong `blockstates/induction_smelter.json`.
2. **`hydraulic_densifier` (Item `042` — đổi tên từ `hydraulic_crystal_densifier`, `100 cubes`, cao 2m `Y: 0..32`):**
   - Thêm `"parent": "minecraft:block/block"`, `"particle"`, và ghi đè `"gui"` trong `"display"` với `scale: [0.40, 0.40, 0.40], translation: [0, -2.5, 0], rotation: [30, 225, 0]` để khối cao 2m nằm gọn trong ô túi đồ.
3. **`alchemical_centrifuge` (Item `043`, `96 cubes`):**
   - Theo File `06` kích thước chuẩn là `1×1×1 block`: thu gọn trục `Y` về `[0..16]` (hoặc thêm `display` scale `0.40` nếu giữ chiều cao ống nghiệm `Y: 0..32`), thêm `"parent": "minecraft:block/block"` và `"particle"`.
4. **`arcana_terminal` (Item `044`, `124 cubes`, cao 2m `Y: 0..32`):**
   - Thêm `"parent": "minecraft:block/block"`, `"particle"`, và `"display"` thu nhỏ cho khối ATM cao 2m.
5. **`mana_pylon_node` (Item `045`, `152 cubes`, cao 2–3m):**
   - Thêm `"parent": "minecraft:block/block"`, `"particle"`, và `"display"` thu nhỏ (`scale: [0.38, 0.38, 0.38], translation: [0, -2.5, 0]`).
6. **`resonance_chamber` (Item `046`, `179 cubes`, `21.33×32×21.33`):**
   - Dịch chuyển toàn bộ phần tử **`[-2.67, 0, -2.67]`** để căn đúng tâm `(8, y, 8)` (hoặc thu tỷ lệ `0.75×` về `[0..16, 0..24, 0..16]`), thêm `"parent": "minecraft:block/block"`, `"particle"`, và `"display"` thu nhỏ.

#### B. Mười Ba (13) Khối Chức Năng Mới Cần Tạo Model 3D Hoặc Texture 6 Mặt Riêng Biệt (`Top, Bottom, Front, Back, Left, Right`)
| STT | Item № | Block ID (`arcanaworld:`) | Kiểu Mô Hình | Đặc Tả Chi Tiết 6 Mặt (`Top, Bottom, North/Front, South/Back, East/Right, West/Left`) Hoặc Hình Học 3D |
| :-: | :-: | :--- | :--- | :--- |
| 07 | **047** | `magitech_anvil` | **3D Block Model** (`1×1×1`) | Thân đe thép đen `#1A1A24`, mặt đe crom `#E2E8F0` có 1 khe chính ở giữa + 3 ổ khảm phụ gia phát sáng LED `#00F0FF`, hai bên hông gắn pít-tông thủy lực. |
| 08 | **048** | `security_laser_barrier` | **3D Block Model / 6-Face** (`1×1×1`) | • `Front (North)`: Thấu kính phát tia laser đỏ có vòng bảo vệ.<br>• `Back (South)`: Bảng mạch khóa mã chủ sở hữu.<br>• `Left/Right (East/West)`: Khe tản nhiệt.<br>• `Top`: Đèn báo trạng thái đỏ/xanh.<br>• `Bottom`: Đế bắt vít sàn. |
| 09 | **049** | `cultivation_meditation_mat`| **3D Slab Model** (`1.0×0.2×1.0`) | Đệm ngồi hình bát giác/tròn cao `3.2 pixel` (`Y: 0..3.2`), mặt trên (`Top`) thêu hoa văn Tụ Linh xanh lam-vàng, mặt hông (`Side`) viền tua rua lụa, mặt dưới (`Bottom`) chiếu cói chống trượt. |
| 10 | **050** | `gathering_qi_beacon` | **6-Face / 3D Block** (`2×1×2` / `1×1×1`) | • `Top`: Trận đồ bát quái khắc lõm phát sáng xanh ngọc.<br>• `Front/Back/Left/Right`: 4 mặt phù điêu đá khắc 4 cổ tự nguyên tố và khe dẫn linh khí.<br>• `Bottom`: Đế đá Smooth Stone phẳng. |
| 11 | **051** | `cultivation_acceleration_gate`| **3D Multiblock** (`3×4×1`) | Khung cổng vòm bằng hợp kim đồng `gale_copper` gắn dải băng siêu dẫn `superconductor_ribbon` và mảnh tinh thể không gian ở đỉnh vòm. |
| 12 | **052** | `beast_stasis_pod` | **3D Block / 6-Face** (`2×2×2`) | • `Front`: Cửa lồng kính thạch anh trong suốt nhìn thấy khoang chứa `beast_capsule_storage` và màn hình nhịp tim.<br>• `Left/Right`: Cổng nạp bình làm lạnh `cryo_coolant_canister` (khớp Sided Inventory mặt hông!).<br>• `Back`: Ống dẫn dịch sinh học.<br>• `Top`: Nắp khoang nạp Capsule.<br>• `Bottom`: Khay rút Capsule khi đầy `100% HP`. |
| 13 | **053** | `anomaly_containment_vault`| **6-Face Cube Directional** (`1×1×1`) | • `Front`: Cửa két sắt chì chống bức xạ có vô-lăng khóa 4 chấu và biển cảnh báo sinh học vàng-đen.<br>• `Top`: Cổng nạp Hopper trên.<br>• `Bottom`: Cửa xả Hopper dưới.<br>• `Left/Right/Back`: Tấm thép `terran_dense_plate` bọc lưới chắn từ `anti_magnetic_mesh`. |
| 14 | **054** | `bulletin_board_terminal` | **3D Wall-Mounted** (`2×1×1`) | Bảng điện tử khung đồng treo tường: mặt trước là màn hình kính hiển thị 3 tờ giấy hợp đồng Rank D–S kèm đèn LED trên đỉnh; mặt sau là giá treo tường. |
| 15 | **055** | `magitech_sprinkler` | **3D Block Model** (`1×1×1`) | Đế đồng gắn ống dẫn nước mặt dưới (`Bottom`), thân trụ thủy tinh chứa nước linh khí xanh lam ở giữa, đỉnh (`Top`) gắn đầu béc phun xoay 4 hướng Đông-Tây-Nam-Bắc. |
| 16 | **056** | `underground_radio_transceiver`| **3D Block / 6-Face** (`1×1×1`) | • `Front`: Mặt đồng hồ dò tần số analog, loa lưới thép và khe cắm `black_market_decryptor`.<br>• `Top`: Ăng-ten râu và đèn báo mật lệnh The Veil.<br>• `Left/Right/Back`: Vỏ sắt quân sự sơn xanh rêu tối.<br>• `Bottom`: Chân cao su cách điện. |
| 17 | **107** | `camouflaged_wall_safe` | **6-Face Dynamic Baked Model** (`1×1×1`) | Mặc định khi chưa đặt khối ngụy trang: `Front` là mặt két sắt phẳng có khe khóa từ ẩn; `Top/Bottom/Left/Right/Back` là vỏ thép xám đá. Khi có khối Camo: render theo `BakedModel` của khối ngụy trang. |
| 18 | **032** | `reinforced_quartz_glass` | **Cube All / Connected** (`1×1×1` Translucent) | Kính trong suốt viền khung hợp kim mảnh 1px ở mép và nẹp góc chịu lực chống nổ `1200.0`. |
| 19 | **087** | `spirit_training_dummy` | **3D BlockEntity / Entity** (`1×2×1`) | Chân đế gỗ-thép tròn ở khối dưới (`Y: 0..16`), thân hình nhân bọc rơm và tấm giáp ngực `terran_dense_plate` kèm bảng LED hiển thị số DPS ở khối trên (`Y: 16..32`). |

---

## 5. KẾ HOẠCH MÔ HÌNH 3D & TEXTURE CHO 12 THỰC THỂ (`08_ENTITIES_MOBS_AND_BEAST_TAMING.md`)

Tận dụng tối đa **5 mô hình 3D đã dựng sẵn trong `assets/texture/3d/`** (bảo toàn 100% cấu trúc xương và `.animation.json`) và thiết kế bổ sung 7 thực thể còn lại:

| STT | Entity ID (`arcanaworld:`) | Phân Loại | Nguồn Mô Hình 3D (`Blockbench .bbmodel / .geo.json`) | Hành Động Chuẩn Hóa & Tích Hợp |
| :-: | :--- | :---: | :--- | :--- |
| **01** | `ember_zombie` | Elite Mutant | Dựa trên khung xương Humanoid Biped + các khối tinh thể Hỏa Thạch nhô trên vai/lưng | Tạo `ember_zombie.geo.json` + texture `64×64` (da xám than nứt rãnh dung nham `#FF4500`, mắt sáng cam). |
| **02** | `storm_skeleton` | Elite Mutant | **Tái sử dụng/Biến thể từ `4. black-bone-warrior`** (`28 bones, 93 cubes, 6 animations`) | Đổi vũ khí sang cung/lao điện và thêm cuộn cảm Lôi Tinh trên vai; giữ nguyên bộ xương đen và hoạt ảnh chiến đấu mượt mà của `black-bone-warrior` (đồng thời dùng bản kiếm-khiên gốc cho **Cốt Binh Hộ Vệ** của `necromantic_bone_staff`). |
| **03** | `caustic_spider` | Elite Mutant | Khung xương Arachnid 8 chân + bụng bầu chứa dịch axit xanh phát sáng | Tạo `caustic_spider.geo.json` + texture `64×64` (gai độc xanh lục `#80ED99` và tím `#5A189A`). |
| **04** | `terran_husk` | Elite / Structure | **Sử dụng trực tiếp `23. stone-golem`** (`26 bones, 85 cubes, 5 animations`: `idle`, `walk`, `ground_slam`, `healing`, `death`) |的模型 `stone_golem` có sẵn đòn `ground_slam` (Đập Đất) và lớp giáp đá gai khớp 100% với đặc tả `terran_husk`! Nâng cấp texture từ palette `16×16` lên UV `64×64` sắc nét. |
| **05** | `mutated_test_subject` | Structure Mob | Khung xương Biped bất đối xứng (1 tay vuốt đột biến lớn, lưng cắm ống huyết thanh & chip) | Tạo `mutated_test_subject.geo.json` + texture `64×64`. |
| **06** | `overloaded_security_drone` | Structure Mob | Khung xương Drone bay 4 cánh quạt từ trường + mắt laser đỏ trung tâm (`40–50 cubes`) | Tạo `overloaded_security_drone.geo.json` + texture `64×64` + 3 animations (`hover`, `laser_fire`, `crash_explode`). |
| **07** | `void_stalker` | Mini-Boss (Rift T3) | Khung xương Sát thủ Hư Không cao `2.6 blocks` với 2 lưỡi đao không gian gắn liền cẳng tay | Tạo `void_stalker.geo.json` + texture `128×128` + 5 animations (`idle`, `walk`, `void_blink_x_slash`, `singularity_cast`, `death`). |
| **08** | `flame_serpent_sovereign` | World Boss (Rift T4) | **Sử dụng trực tiếp `14. Flame Serpent`** (`models/vfx/flame_serpent_projectile.bbmodel` — `242 cubes, 61 groups, 4 animations`, atlas `256×256`) | **KEEP** — Bổ sung thêm texture biến thể Phase 3 **Lam Hỏa (`flame_serpent_blue_atlas.png` `#00D2FF`)** để đổi màu vảy rồng khi máu Boss xuống `< 30% HP`! |
| **09** | `entropy_sovereign` | World Boss (Rift T5) | Mô hình Chúa Tể Hỗn Mang cao `3.5 blocks` có vòng cổ tự xoay sau lưng và lõi ngực đổi 3 màu (Đỏ Hỏa / Tím Lôi / Xanh Thủy) | Tạo `entropy_sovereign.geo.json` + texture `128×128` + 6 animations. |
| **10** | `shadow_panther` | Linh Thú (`MELEE_STRIKER`) | **Tái cấu trúc từ `5. black-hound`** (`20 bones, 83 cubes, 5 animations`: `idle`, `walk`, `run`, `attack`, `death`) | Tinh chỉnh mõm/tai sang dáng Báo Đen săn mồi và thêm hình thái Tiến Hóa Lv 50 (bờm bóng tối & vệt năng lượng tím). |
| **11** | `thunder_wolf` | Linh Thú (`TANK_VANGUARD`) | **Sử dụng trực tiếp `18. ice-hound`** (`23 bones, 89 cubes, 5 animations`: `idle`, `walk`, `run`, `attack`, `death`) | Bộ lông gai sắc nhọn của `ice-hound` khớp hoàn hảo với Sói Lôi Đình! Chỉ cần chuyển bảng màu `16×16` từ xanh băng sang Xanh Lam-Vàng Sét Điện (`thunder_wolf.png`) cho Lv 1 và thêm sừng dẫn lôi cho Lv 50. |
| **12** | `frost_hawk` | Linh Thú (`RANGED_SUPPORT`)| Mô hình Chim Ưng Băng sải cánh rộng (`60–75 cubes`) | Tạo `frost_hawk.geo.json` + texture `64×64` + 5 animations (`idle_perch`, `fly`, `feather_barrage`, `hurt`, `faint`). |

---

## 6. BẢNG CHUẨN HÓA HAND TRANSFORM (`display`) & PIVOT CHO 10 ARCHETYPES VŨ KHÍ & 17 CÔNG CỤ (PART 5.4)

### 6.1. Quy Tắc Tọa Độ Chuẩn Hóa Trong Không Gian `[0..16, 0..16, 8]` (Giải Quyết Triệt Để Lỗi Lệch Tay Cầm)
Để chấm dứt hoàn toàn lỗi cán vũ khí lệch khỏi bàn tay và lỗi cắt góc dưới-trái trong ô GUI (như đã phát hiện trên `botanical_axe`, `ember_pickaxe`, `flamebound_sword`, `plasma_energy_revolver`):

1. **Tâm xoay chuẩn (`Origin / Pivot`):**
   - Mọi model vũ khí và công cụ (cả 2D `item/handheld` lẫn 3D Blockbench `models/item/blockbench/*.json`) bắt buộc đặt trong hệ tọa độ dương **`X: [0..16], Y: [0..16], Z: [6..10]`** với **tâm hình học tại `[8, 8, 8]`**.
   - Đối với các model 3D hiện đang dựng quanh `[0, 0, 8]` (tràn sang `[-16, -16]`), khi xuất sang JSON runtime phải thực hiện phép dịch chuyển tĩnh toàn bộ phần tử (**`Translate Elements by [+8, +8, 0]`** và thu tỷ lệ vừa khung nếu dài quá `24` đơn vị) để điểm nắm tay (`Grip Point`) nằm đúng tại vùng **`X: [4..7], Y: [4..7], Z: [7..9]`** (vối vũ khí chéo `45°`) hoặc **`X: [7..9], Y: [3..7], Z: [7..9]`** (với súng ngắn/trượng dựng đứng).
2. **Hướng mặc định của vũ khí trong không gian Model:**
   - **Vũ khí cận chiến & Công cụ (Kiếm, Dao, Rìu, Cuốc, Xẻng, Thương):** Đặt theo đường chéo `45°` trong mặt phẳng `XY` — phần chuôi/cán ở góc dưới-trái (`X: 2..6, Y: 2..6`), phần mũi/lưỡi hướng lên góc trên-phải (`X: 10..16+, Y: 10..16+`), mặt phẳng lưỡi nằm ở `Z = 8.0`.
   - **Súng ngắn 1 tay & Súng trường/Nỏ 2 tay (3D Models):** Phần báng cầm đặt tại `X: 6..9, Y: 3..8, Z: 8`, nòng súng hướng dọc theo trục `+X` (hoặc `-Z` tùy chuẩn xuất) sao cho khi áp dụng `rotation: [0, -90, 0]`, nòng súng **chĩa thẳng ngang `0°` về phía tâm ngắm (Crosshair)** chứ không bao giờ chổng ngược `55°` như kiếm.

---

### 6.2. Bảng Thông Số `display` Chuẩn Hóa Cho Từng Nhóm Trong 10 Archetypes Vũ Khí & 17 Công Cụ

Dưới đây là thông số JSON `"display"` chuẩn (`rotation [rx, ry, rz]` tính bằng độ, `translation [tx, ty, tz]` tính bằng đơn vị pixel `[-80..80]`, `scale [sx, sy, sz]` giới hạn `<= 4.0`) cho toàn bộ **28 Vũ khí và 17 Công cụ**:

| Nhóm Vũ Khí / Công Cụ & Danh Sách Item IDs Áp Dụng | `thirdperson_righthand`<br>*(và `lefthand` đảo dấu Y/Z)* | `firstperson_righthand`<br>*(và `lefthand` đảo dấu Y/Z)* | `gui` *(Ô Túi Đồ)* | `ground` *(Rơi Dưới Đất)* | `fixed` *(Khung Trưng Bày)* | Ghi Chú Tư Thế Cầm Nắm & Xử Lý Code (`ArmPose`) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **1. Dao Găm & Song Đao**<br>• `shadow_stiletto` (`127`)<br>• `dual_daggers` (`197`) | `rot: [0, -90, 45]`<br>`trans: [0, 2.5, 1.0]`<br>`scale: [0.75, 0.75, 0.75]`<br>*(Left: `rot [0, 90, -45]`)* | `rot: [0, -90, 25]`<br>`trans: [1.13, 3.2, 1.13]`<br>`scale: [0.65, 0.65, 0.65]`<br>*(Left: `rot [0, 90, -25]`)* | `rot: [0, 0, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.95, 0.95, 0.95]` | `rot: [0, 0, 0]`<br>`trans: [0, 2, 0]`<br>`scale: [0.5, 0.5, 0.5]` | `rot: [0, 180, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.9, 0.9, 0.9]` | Kích thước nhỏ gọn (`0.75x`), chuôi nằm gọn trong lòng bàn tay. Với `dual_daggers`, renderer vẽ thêm lưỡi đao phụ ở tay trái khi cầm ở Mainhand. |
| **2. Kiếm Ngắn & Kiếm Tiêu Chuẩn**<br>• `hunter_officer_saber` (`093`) | `rot: [0, -90, 55]`<br>`trans: [0, 4.0, 0.5]`<br>`scale: [0.85, 0.85, 0.85]`<br>*(Left: `rot [0, 90, -55]`)* | `rot: [0, -90, 25]`<br>`trans: [1.13, 3.2, 1.13]`<br>`scale: [0.68, 0.68, 0.68]`<br>*(Left: `rot [0, 90, -25]`)* | `rot: [0, 0, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [1.0, 1.0, 1.0]` | `rot: [0, 0, 0]`<br>`trans: [0, 2, 0]`<br>`scale: [0.5, 0.5, 0.5]` | `rot: [0, 180, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [1.0, 1.0, 1.0]` | Chuẩn `minecraft:item/handheld` cân đối cho kiếm 1 tay tốc độ cao. |
| **3. Kiếm Dài & Katana**<br>• `flamebound_sword` (`123` - 3D)<br>• `darkflame_blade` (`124`)<br>• `tidal_edge` (`125`)<br>• `sound_resonance_tuning_blade` (`132`)<br>• `spatial_severance_katana` (`135`) | `rot: [0, -90, 50]`<br>`trans: [0, 5.2, 1.0]`<br>`scale: [1.0, 1.0, 0.85]`<br>*(Left: `rot [0, 90, -50]`)* | `rot: [0, -90, 30]`<br>`trans: [1.13, 3.5, 1.13]`<br>`scale: [0.75, 0.75, 0.75]`<br>*(Left: `rot [0, 90, -30]`)* | `rot: [0, 0, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.85, 0.85, 0.85]`<br>*(Thu `0.85` để mũi kiếm dài không tràn ô GUI)* | `rot: [0, 0, 0]`<br>`trans: [0, 3, 0]`<br>`scale: [0.55, 0.55, 0.55]`| `rot: [0, 180, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.95, 0.95, 0.95]`| Thân kiếm dài hơn kiếm thường (`scale 1.0` ở thirdperson kèm `ty: +5.2` để tay nắm đúng phần chuôi sát chắn kiếm `Guard`). |
| **4. Đại Kiếm, Chày Nặng & Chùy Chiến**<br>• `terran_sledgehammer` (`128`)<br>• `radiant_smite_mace` (`133`)<br>• `chaos_reaper_greatsword` (`134`) | `rot: [0, -90, 45]`<br>`trans: [0, 6.8, 1.5]`<br>`scale: [1.25, 1.25, 1.0]`<br>*(Left: `rot [0, 90, -45]`)* | `rot: [0, -90, 20]`<br>`trans: [1.0, 2.8, 0.8]`<br>`scale: [0.80, 0.80, 0.80]`<br>*(Left: `rot [0, 90, -20]`)* | `rot: [0, 0, 0]`<br>`trans: [-0.5, -0.5, 0]`<br>`scale: [0.78, 0.78, 0.78]` | `rot: [0, 0, 0]`<br>`trans: [0, 3.5, 0]`<br>`scale: [0.65, 0.65, 0.65]`| `rot: [0, 180, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.85, 0.85, 0.85]`| Vũ khí hạng nặng có sải lưỡi/đầu búa lớn (`scale 1.25` ở thirdperson), dời `ty: +6.8` để bàn tay nắm đúng phần cán dưới, không bị lưỡi kiếm ăn vào vai nhân vật. |
| **5. Thương, Kích & Lưỡi Hái Cán Dài**<br>• `lightning_lance` (`126`)<br>• `cryo_scythe` (`131`)<br>• `arcana_spear` (`195`)<br>• `arcana_halberd` (`196`) | `rot: [0, -90, 35]`<br>`trans: [0, 5.5, 2.0]`<br>`scale: [1.35, 1.35, 0.9]`<br>*(Left: `rot [0, 90, -35]`)* | `rot: [0, -90, 15]`<br>`trans: [1.2, 2.5, 0.5]`<br>`scale: [0.85, 0.85, 0.85]`<br>*(Left: `rot [0, 90, -15]`)* | `rot: [0, 0, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.75, 0.75, 0.75]` | `rot: [0, 0, 0]`<br>`trans: [0, 3.5, 0]`<br>`scale: [0.65, 0.65, 0.65]`| `rot: [0, 180, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.85, 0.85, 0.85]`| Cán dài `4.0m–4.5m`: góc nghiêng `35°` hướng mũi thương về phía trước, tay nắm ở phần `1/3` thân cán dưới (`ty: +5.5, tz: +2.0`). |
| **6. Súng Ngắn 1 Tay, Ống Thổi & Móc Dây**<br>• `syndicate_experimental_rail_pistol` (`102`)<br>• `plasma_energy_revolver` (`137` - 3D)<br>• `toxic_needle_blowpipe` (`138`)<br>• `gale_tether_grappling_hook` (`115`) | **`rot: [0, -90, 0]`**<br>`trans: [0, 3.2, -1.5]`<br>`scale: [0.75, 0.75, 0.75]`<br>*(Left: `rot [0, 90, 0]`)* | **`rot: [0, -90, 0]`**<br>`trans: [1.5, 3.8, -1.0]`<br>`scale: [0.70, 0.70, 0.70]`<br>*(Left: `rot [0, 90, 0]`)* | `rot: [0, 0, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.90, 0.90, 0.90]` | `rot: [0, 0, 90]`<br>`trans: [0, 2, 0]`<br>`scale: [0.5, 0.5, 0.5]` | `rot: [0, 180, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.85, 0.85, 0.85]`| **BẮT BUỘC GÓC NGẮM NGANG `rz = 0°`:** Khắc phục hoàn toàn lỗi `55°` của `plasma_energy_revolver`. Báng súng đặt khớp bàn tay (`ty: +3.2, tz: -1.5`), nòng súng chĩa thẳng về phía mục tiêu. |
| **7. SÚNG DÀI 2 TAY, NỎ & SÚNG PHÓNG LƯỚI (BẮT BUỘC 2 TAY CẦM TỰ NHIÊN)**<br>• `hunter_restraint_net_launcher` (`090`)<br>• `arcana_crossbow` (`199`)<br>• `repeater_crossbow` (`200`)<br>• `arcane_rifle` (`201`)<br>• `arcane_scattergun` (`203`) | **`rot: [0, -90, 0]`**<br>**`trans: [-1.0, 2.8, -3.2]`**<br>**`scale: [0.95, 0.95, 0.95]`**<br>*(Left: `rot [0, 90, 0]`, `trans [1.0, 2.8, -3.2]`)* | **`rot: [0, -90, 0]`**<br>**`trans: [0.8, 3.5, -2.5]`**<br>**`scale: [0.80, 0.80, 0.80]`**<br>*(Khi ngắm ADS: `trans [-3.5, 4.2, -3.0]`)* | `rot: [0, 0, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.82, 0.82, 0.82]` | `rot: [0, 0, 90]`<br>`trans: [0, 2.5, 0]`<br>`scale: [0.55, 0.55, 0.55]`| `rot: [0, 180, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.90, 0.90, 0.90]`| **QUY TẮC BẮT BUỘC 2 TAY CẦM TỰ NHIÊN:**<br>1. Trong `BipedEntityModel` Mixin / `ArmPose`: trả về **`ArmPose.CROSSBOW_HOLD`** khi cầm (và `CROSSBOW_CHARGE` khi đang Reload).<br>2. **Tay chính (`Mainhand`)** đặt đúng tại cò súng/báng sau (`trans: [-1.0, 2.8, -3.2]`); **Tay phụ (`Offhand`)** tự động vươn ngang đỡ dưới ốp lót tay/thân trước của súng/nỏ! |
| **8. Quyền Giáp, Luân Đao & Roi Mây**<br>• `gale_chakram` (`129` - 3D)<br>• `botanical_thorn_whip` (`130`)<br>• `impact_gauntlets` (`198`) | `rot: [0, -90, 0]` *(Gauntlet/Chakram)*<br>`trans: [0, 1.0, 0.5]`<br>`scale: [0.80, 0.80, 0.80]`<br>*(Whip: `rot [0, -90, 45]`, `trans [0, 3.5, 1.0]`)* | `rot: [0, -90, 10]`<br>`trans: [1.0, 2.2, 1.0]`<br>`scale: [0.70, 0.70, 0.70]` | `rot: [0, 0, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.90, 0.90, 0.90]` | `rot: [0, 0, 0]`<br>`trans: [0, 2, 0]`<br>`scale: [0.5, 0.5, 0.5]` | `rot: [0, 180, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.90, 0.90, 0.90]`| `impact_gauntlets` bọc trực tiếp quanh nắm đấm người chơi (`ty: +1.0`); `gale_chakram` nắm ở quai cầm trong lòng vòng đao. |
| **9. Trượng Phép & Pháp Khí Dẫn Truyền**<br>• `necromantic_bone_staff` (`136`)<br>• `arcane_focus` (`202`) | `rot: [0, -90, 15]` *(Staff dựng đứng)*<br>`trans: [0, 3.5, 1.0]`<br>`scale: [1.10, 1.10, 0.90]`<br>*(Focus: `scale [0.75, 0.75, 0.75]`)* | `rot: [0, -90, 15]`<br>`trans: [1.13, 3.0, 1.13]`<br>`scale: [0.75, 0.75, 0.75]` | `rot: [0, 0, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.82, 0.82, 0.82]` | `rot: [0, 0, 0]`<br>`trans: [0, 3, 0]`<br>`scale: [0.55, 0.55, 0.55]`| `rot: [0, 180, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.90, 0.90, 0.90]`| Trượng phép `necromantic_bone_staff` được cầm nghiêng nhẹ `15°` dựng thẳng uy nghi thay vì nghiêng `55°` như kiếm. |
| **10. Công Cụ Khai Thác & Thiết Bị Sinh Tồn (17 Tools)**<br>• `109` `ember_pickaxe` (3D)<br>• `110` `terran_shovel` (3D)<br>• `111` `botanical_axe` (3D)<br>• `112` `bloom_shears` (3D)<br>• `113` `abyssal_fishing_rod` (3D)<br>• `114` `spatial_excavator_pickaxe` (3D)<br>• `117` `hydro_hoe_auto_irrigate` (3D)<br>• `119` `seismic_ore_locator_hammer`<br>• `204`–`211` (8 công cụ mới) | `rot: [0, -90, 55]`<br>`trans: [0, 4.0, 0.5]`<br>`scale: [0.85, 0.85, 0.85]`<br>*(Left: `rot [0, 90, -55]`)*<br>*(Riêng Máy quét `205`, `209`, `210`: `rot [0, -90, 0]`, `trans [0, 2.5, -1.0]`, `scale [0.70, 0.70, 0.70]`)* | `rot: [0, -90, 25]`<br>`trans: [1.13, 3.2, 1.13]`<br>`scale: [0.68, 0.68, 0.68]`<br>*(Left: `rot [0, 90, -25]`)* | `rot: [0, 0, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.85, 0.85, 0.85]` *(3D)*<br>`scale: [1.0, 1.0, 1.0]` *(2D)* | `rot: [0, 0, 0]`<br>`trans: [0, 2, 0]`<br>`scale: [0.5, 0.5, 0.5]` | `rot: [0, 180, 0]`<br>`trans: [0, 0, 0]`<br>`scale: [0.90, 0.90, 0.90]`| Sau khi toàn bộ 7 model công cụ 3D được dịch tâm từ `[0,0,8]` về `[8,8,8]`, thông số `thirdperson` và `firstperson` chuẩn này sẽ giữ cán cuốc/rìu/xẻng nằm khít 100% trong bàn tay nhân vật và hiển thị trọn vẹn giữa ô GUI! |

---

### 6.3. Bảng 7 Bước Kiểm Thử Hiển Thị Bắt Buộc Cho Mọi Vũ Khí & Công Cụ (7-Step Visual Verification Checklist)

Trước khi đánh dấu hoàn thành bất kỳ asset vũ khí hoặc công cụ nào trong Phase 4 & Phase 6, kỹ sư/AI bắt buộc thực hiện đủ **7 bước nghiệm thu hiển thị trong game (`RUNTIME_VALIDATED`)** dưới đây:

| Bước | Góc Nhìn / Ngữ Cảnh Kiểm Thử | Thao Tác Kiểm Tra Trong Minecraft 1.21.1 | Tiêu Chí Đạt Chuẩn (`PASS Criteria`) |
| :-: | :--- | :--- | :--- |
| **Bước 1** | **Ô Túi Đồ & Thanh Hotbar (`gui`)** | Đặt vũ khí/công cụ vào thanh Hotbar 9 ô và mở túi đồ (`E`). | • Vật phẩm nằm **chính giữa ô `16×16` GUI**, cách viền ô ít nhất `1px`.<br>• Không bị cắt góc dưới-trái hay tràn sang ô bên cạnh; không có nền vuông đặc hay viền mờ. |
| **Bước 2** | **Góc Nhìn Thứ Nhất — Tay Phải (`firstperson_righthand`)** | Cầm vũ khí ở tay chính (`Mainhand`), đứng yên, đi bộ và bấm chuột trái vung vũ khí / chuột phải ngắm bắn. | • Vũ khí nằm ở góc phải dưới màn hình, không che khuất tâm ngắm (`Crosshair`).<br>• Với súng ngắn/súng trường/nỏ: nòng súng hướng thẳng vào tâm ngắm (`0°`), không bị chổng ngược `55°`. |
| **Bước 3** | **Góc Nhìn Thứ Nhất — Tay Trái (`firstperson_lefthand`)** | Bấm phím `F` đổi vũ khí/công cụ/pháp khí sang tay phụ (`Offhand`). | • Góc xoay `rotation` và độ dời `translation` đối xứng gương chuẩn xác với tay phải, không bị lật ngược lưỡi kiếm về phía mặt người chơi. |
| **Bước 4** | **Góc Nhìn Thứ Ba Phía Trước & Sau — Tay Phải (`thirdperson_righthand`)** | Bấm `F5` hai lần (nhìn từ sau lưng và nhìn từ trước mặt), thực hiện chạy, nhảy, đi khom (`Sneak`) và tấn công. | • **Bàn tay nhân vật nắm trọn quanh phần chuôi/cán/báng súng** (không nắm vào lưỡi kiếm, không để cán bay lơ lửng cách tay).<br>• Khi vung tay, vũ khí xoay đúng quanh điểm nắm cổ tay. |
| **Bước 5** | **Tư Thế Cầm Bằng 2 Tay Với Súng Dài & Nỏ (`Two-Handed Grip Check`)** | Cầm `arcane_rifle`, `arcane_scattergun`, `arcana_crossbow`, `repeater_crossbow`, `hunter_restraint_net_launcher` và bật góc nhìn `F5` phía trước. | • **Tay phải** đặt đúng ở báng cò súng.<br>• **Tay trái** tự động đưa ngang đỡ dưới thân trước của súng/nỏ (`ArmPose.CROSSBOW_HOLD`) một cách tự nhiên, không xuyên qua thân súng và không buông thõng bên hông. |
| **Bước 6** | **Vật Phẩm Rơi Trên Mặt Đất (`ground`)** | Bấm phím `Q` ném vũ khí/công cụ ra mặt đất và quan sát khi vật phẩm xoay tròn lơ lửng. | • Kích thước thu gọn vừa phải (`scale 0.5–0.65`), xoay quanh đúng tâm vật phẩm mà không bị văng lệch bán kính rộng hay chìm xuống dưới mặt block đất. |
| **Bước 7** | **Treo Trên Khung Vật Phẩm (`fixed` — Item Frame)** | Đặt vũ khí/công cụ lên `Item Frame` và `Glow Item Frame` gắn trên tường, xoay 8 hướng. | • Vật phẩm nằm phẳng sát mặt khung tranh (`Z = 8`), nằm gọn trong viền gỗ của `Item Frame`, không bị quay lưng hay thò cán xuyên qua tường phía sau. |
