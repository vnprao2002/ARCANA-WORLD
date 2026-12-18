# ARCANA WORLD — ĐẶC TẢ QUÁI VẬT DỊ BIẾN, MINI-BOSS, WORLD BOSS 3-PHASE & LINH THÚ (08_ENTITIES_MOBS_AND_BEAST_TAMING)

> **OAD-R2-02 / Remake precedence — 2026-12-15:** Last Stand chỉ là shield sau nonfatal threshold crossing. Fatal chain: **Light → Phoenix → Vanilla Totem → Death**. Mô tả cũ có Last Stand trong chuỗi chí tử đã bị thay thế. Với remake, dùng TC-05 schema221/world mới và TC-04 protocol1; schema220/alias migration cũ chỉ là reference. Authority hiện hành: `docs/DEVELOPMENT_ROADMAP.md` và SSOT chuyên ngành; không khôi phục hợp đồng Remake đã xóa. Không coi báo cáo DOC/STATIC lịch sử là runtime acceptance.

## R1A — Owner Approved, 2026-12-15

Owner đã duyệt `OAD-R1A-01`..`08` trong `DESIGN_DECISION_LOG.md`; các quyết định này supersede những đoạn cũ trái nội dung tương ứng, kể cả đoạn đang mang nhãn LOCKED. Tham chiếu catalog bằng registry ID; số thứ tự chỉ phục vụ tra cứu. Đây là phê duyệt thiết kế/phạm vi, chưa phải runtime validation.

Phoenix30%/1bùa/ICDriêng900s; collar5blocks/15HPphút/nonstack; insurance500₳ (STARTING_VALUE), atomic once; dual-beastLv100/khác vai trò/1.35x; arenaALIVE/DOWNED/DEAD/OBSERVER với1revive3.5s/35%mana/40%HP; lifesaving3nguồn/200ticks grace/ICDriêng; LastStand shield riêng theo OAD-R2-02; taming2.5s/1.5s; phát triển world mới, giữ saves/aliases. Các policy phụ chưa duyệt vẫn TBD và không được mã hóa thành mặc định ẩn. Chi tiết và phạm vi chặn xem `docs/remake/TECHNICAL_CONTRACT.md` từ repository root.

> **R1A — 2026-12-15:** Baseline đang đối soát; nhãn LOCKED/DOC_PASS/STATIC_PASS lịch sử chưa chứng minh đã hết mâu thuẫn. Sổ đối soát hiện hành nằm tại đường dẫn từ repository root: `docs/remake/R1A_RECONCILIATION.md`. Các mục WAIT_OWNER chưa được phép trở thành hằng số hoặc hành vi triển khai.
**Phiên bản tài liệu:** 2.2.0 (`IMPLEMENTATION READY BASELINE` — `IMP-012`, `IMP-016`, `IMP-018`, Review P0–P2 Synchronized)  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Trạng thái Thiết kế (Design Status):** `LOCKED`  
**Trạng thái Thông số (Parameter Status):** `FINAL` (cho ID, trần cứng, quy tắc an toàn) · `STARTING_VALUE` (cho chỉ số cân bằng khởi điểm)  
**Trạng thái Triển khai (Implementation Status):** `SPEC_READY (DOC_VALIDATED / STATIC_VALIDATED — PENDING RUNTIME IMPLEMENTATION)`

---

## 1. MỤC ĐÍCH & PHẠM VI TÀI LIỆU (DOCUMENT PURPOSE & SCOPE)

- **Mục đích:** Đây là **Nguồn Dữ Liệu Chính Thức (SSOT)** định nghĩa hệ sinh thái thực thể của Arcana World, bao gồm: Quái vật tinh anh dị biến (Elite Mutants), Quái công trình (Structure Mobs), Mini-Boss Vết Nứt, Đại Trùm Thế Giới 3 Phase trong Pocket Arena (`arcanaworld:rift_arena`), quy chuẩn kháng tính & Diminishing CC, và hệ thống Thuần hóa – Trang bị – Tiến hóa **Linh Thú (`Spirit Beast`)** tuân thủ **Ngân Sách Sức Mạnh Chung `1.35x` (`IMP-016`)**.
- **Phạm vi:** Liên kết trực tiếp với quần xã ở [10_BIOMES_CATALOG.md](./10_BIOMES_CATALOG.md), hầm ngục/Rift ở [07_STRUCTURES_AND_WORLDGEN.md](./07_STRUCTURES_AND_WORLDGEN.md), bảng rơi vật phẩm ở [05_MATERIALS_AND_ITEM_CATALOG.md](./05_MATERIALS_AND_ITEM_CATALOG.md), sát thương kỹ năng ở [03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md) và nghề Thợ Săn Vết Nứt ở [09_PROFESSIONS_AND_SKILL_TREES.md](./09_PROFESSIONS_AND_SKILL_TREES.md).
- **Quy ước phân loại thông số (`Parameter Classification`):**
  - `FINAL`: Toàn bộ `Entity ID`, quy tắc Diminishing CC (3 bậc), ngưỡng chuyển Phase của Boss (`70% / 30%` và `65% / 30%`), 3 Vai Trò Linh Thú (`Spirit Beast Role`), tách biệt 3 trụ cột Linh Thú, trần hồi máu `healing_totem_collar` (`15 HP/phút`), và Ngân sách `Chế Độ Song Thú` (`Dual Spirit Beast Mode` — `1.35x`, `67.5%` mỗi thú).
  - `STARTING_VALUE`: Các chỉ số `Max HP`, `Attack Damage`, `Armor`, `Move Speed` của quái/Boss và tỷ lệ rơi nguyên liệu thường (có thể cân bằng qua JSON Entity Config sau khi chạy kiểm thử runtime).

---

## 2. HỆ THỐNG KHÁNG TÍNH, TƯƠNG KHẮC & QUY TẮC DIMINISHING CC — `CONFIRMED`

### 2.1. Giữ Nguyên Sinh Thái Quái Đêm Vanilla Ngoài Tự Nhiên — `PRESERVED`
Trên các vùng đồng bằng, rừng thường và hang nông, quái vật Vanilla (Zombie, Skeleton, Creeper, Spider) vẫn sinh sản bình thường để duy trì nguồn tài nguyên sinh tồn cơ bản (Xương, Thuốc súng, Chỉ tơ). Các thực thể biến dị của Arcana World chỉ xuất hiện tại **Quần xã dị biến**, **Công trình đặc biệt**, **Tầng đá sâu Deepslate** và **Cổng Vết Nứt**.

### 2.2. Ma Trận Kháng Tính Nguyên Tố & Quy Tắc Diminishing CC Trên Boss
1. **Tương khắc nguyên tố trên Quái & Boss:**
   - Thực thể hệ **Hỏa**: Kháng `80%` Hỏa (`100%` trên World Boss Hỏa); nhận **`140%` sát thương từ hệ Thủy** và **`125%` từ hệ Băng**.
   - Thực thể hệ **Thủy / Băng**: Kháng `80%` cùng hệ; nhận **`140%` sát thương từ hệ Lôi / Hỏa**.
   - Thực thể hệ **Thổ / Kim**: Kháng `40%` Vật lý & Đạn đạo; nhận **`135%` sát thương từ hệ Lôi (nếu nhiễm từ) hoặc Độc Axit ăn mòn**.
   - Thực thể **Undead / Hắc Ám**: Miễn nhiễm Độc sinh học; nhận **`150%` sát thương từ hệ Quang (Light)**.
2. **Quy tắc Kháng Khống Chế Liên Tục Của Boss (Diminishing CC Returns):**
   - Áp dụng cho mọi hiệu ứng Choáng (Stun), Đóng băng (Freeze), Trói chân (Root) và Treo lơ lửng (Levitation) lên Mini-Boss và World Boss:
     - **Lần 1:** Nhận `100%` thời lượng khống chế (tối đa `2.5s` trên Mini-Boss, `1.5s` trên World Boss).
     - **Lần 2 (trong cửa sổ 10.0s):** Giảm còn `50%` thời lượng.
     - **Lần 3 trở đi:** Boss kích hoạt hào quang **Bá Thể (Unstoppable)**, miễn nhiễm hoàn toàn mọi hiệu ứng khống chế cứng trong **`10.0 giây`** kế tiếp. Sau khi kết thúc `10.0s` Bá Thể mà không nhận thêm CC cứng trong `5.0s` tiếp theo, bộ đếm Diminishing Return được đặt lại về `0`.

---

## 3. BẢNG ĐẶC TẢ 6 QUÁI VẬT TINH ANH & QUÁI CÔNG TRÌNH (ELITE & STRUCTURE MOBS)

| Entity ID (`arcanaworld:`) | Tên Thực Thể & Nơi Xuất Hiện (Biome / Structure) | Chỉ Số (`HP` · `Dmg` · `Armor` · `Speed`) | AI Chiến Thuật, Đòn Tấn Công & Kỹ Năng Đặc Biệt | Kháng / Điểm Yếu | Chiến Lợi Phẩm (Drops) & EXP Tu Luyện |
| :--- | :--- | :---: | :--- | :--- | :--- |
| **1. `ember_zombie`** | **Zombie Hỏa Thạch**<br>`Ashen Ember Barrens`, Rift T1, gần hồ Lava ($Y < -16$) | `70 HP` (`35 Tim`)<br>`7.0 Dmg` · `6 Armor`<br>`0.26 Speed` | • Đòn cào gây `Burn 3.0s`.<br>• **Quá Nhiệt:** Khi HP $< 25\%$, phát sáng cam rực, tăng `+40%` tốc chạy và tự phát nổ nhiệt bán kính `3.0m` sau `3.0s` (có vòng cảnh báo đỏ dưới chân). | Kháng `80%` Hỏa<br>Yếu: Thủy (`140%`) | `raw_ember` (60%), `soul_cinder_coal` (35%), `credit_token_1` + `25 EXP Hỏa`. |
| **2. `storm_skeleton`** | **Cốt Binh Điện Cao Áp**<br>`Stormscar Highlands`, `Corrupted Trial Chambers`, Rift T2 | `60 HP` (`30 Tim`)<br>`8.0 Dmg` · `4 Armor`<br>`0.28 Speed` | • Bắn tên sét nảy chuỗi sang 1 mục tiêu đứng cách $\le 4.0\text{m}$.<br>• **Xung Phản Điện:** Khi người chơi áp sát $< 2.5\text{m}$, phát xung EMP đẩy lùi `3.5m` (`CD: 8.0s`). | Kháng `70%` Lôi<br>Yếu: Thổ (`135%`), Quang (`150%`) | `raw_storm_crystal` (40%), `arcane_conductive_wire` (30%), Tên + `30 EXP Lôi`. |
| **3. `caustic_spider`** | **Nhện Gai Axit Độc**<br>`Verdant Spore Marsh`, `Miasma Mineshaft`, Rift T1–T2 | `56 HP` (`28 Tim`)<br>`6.5 Dmg` · `2 Armor`<br>`0.34 Speed` | • Leo tường, nhảy vồ tầm `6.0m`.<br>• **Phun Bọt Axit:** Bắn đạn axit tầm `10m` giảm `15%` Giáp và làm chậm `40%` trong `3.5s`. | Kháng `80%` Độc<br>Yếu: Hỏa (`140%`) | `raw_verdant` (50%), `caustic_mushroom_extract` (35%), Chỉ tơ + `25 EXP Độc/Mộc`. |
| **4. `terran_husk`** | **Binh Sĩ Đất Nén**<br>`Resonant Deepslate Caverns`, `Geode Mine`, `Corrupted Trial Chambers` | `90 HP` (`45 Tim`)<br>`9.0 Dmg` · `12 Armor`<br>`0.22 Speed` | • **`PRESERVED`:** Khoác giáp đá gai phản lại `15%` sát thương cận chiến.<br>• **Đập Đất:** Dậm chân tạo vệt gai đá ngắn `4.0m` làm chậm người chơi. | Kháng `50%` Đạn đạo<br>Yếu: Độc Axit (`140%`) | `raw_terran` (55%), `terran_dense_plate` (15%), `credit_token_1` + `30 EXP Thổ`. |
| **5. `mutated_test_subject`**| **Thể Thí Nghiệm Đột Biến**<br>`Derelict Research Station`, `Sealed Metro Station` | `85 HP` (`42.5 Tim`)<br>`10.0 Dmg` · `8 Armor`<br>`0.30 Speed` | • **`PRESERVED`:** Thực thể sinh học gắn vi mạch.<br>• Lao vồ điên cuồng và hồi `2.0 HP/s` nếu đứng gần vũng hóa chất rò rỉ. | Kháng `40%` Độc<br>Yếu: Lôi (`135%` làm chập vi mạch) | `mutated_tissue_sample_jar` (30%), `neural_control_implant` (15%), `security_keycard_lvl1` (20%). |
| **6. `overloaded_security_drone`**| **Drone Phòng Vệ Quá Tải**<br>`Derelict Research Station`, `Stormwatch Observatory` | `50 HP` (`25 Tim`)<br>`8.5 Dmg` · `10 Armor`<br>`0.32 Fly Speed`| • **`PRESERVED`:** Bay lơ lửng cách mặt đất `2.5m`, giữ khoảng cách bắn tia laser đỏ.<br>• Khi chết rơi xuống đất phát nổ điện nhỏ. | Miễn nhiễm Độc/Máu<br>Yếu: Lôi/Từ trường Kim (`150%`) | `resonance_microchip` (20%), `arcane_conductive_wire` (45%), `gale_copper_ingot` (25%). |

---

### 3.1. Bảng Schema Thuộc Tính, Quy Tắc Sinh Sản & Lưu Trữ Cho Toàn Bộ 12 Thực Thể (`Entity Attribute & Persistence Schema`)

| Entity ID (`FINAL`) | Phân Loại | `Max HP` · `Armor` · `Attack Dmg` (`STARTING_VALUE`) | `Move Speed` · `Follow Range` · `KB Resist` | Điều Kiện Sinh (`Spawn Rule`) | Quy Tắc Lưu Trữ & Biến Mất (`Despawn & Persistence Rule` — `FINAL`) | Ưu Tiên Mục Tiêu (`Target Priority`) |
| :--- | :---: | :---: | :---: | :--- | :--- | :--- |
| `arcanaworld:ember_zombie` | Elite Mutant | `70.0` · `6.0` · `7.0` | `0.26` · `28.0m` · `0.25` | `Light <= 7`, `Ashen Ember Barrens` hoặc Rift T1 | Despawn tự nhiên khi cách người chơi $> 128\text{m}$ (trừ khi sinh từ Rift đang mở: `PersistenceRequired = true`). | Người chơi gần nhất $\rightarrow$ Linh Thú hệ `TANK_VANGUARD`. |
| `arcanaworld:storm_skeleton` | Elite Mutant | `60.0` · `4.0` · `8.0` | `0.28` · `32.0m` · `0.15` | `Stormscar Highlands`, `Corrupted Trial Spawner`, Rift T2 | Despawn tự nhiên $> 128\text{m}$ ngoài trời; giữ `PersistenceRequired` trong Trial/Rift. | Người chơi đang cast phép $\rightarrow$ Linh Thú gần nhất. |
| `arcanaworld:caustic_spider` | Elite Mutant | `56.0` · `2.0` · `6.5` | `0.34` · `24.0m` · `0.00` | `Verdant Spore Marsh`, `Miasma Mineshaft`, Rift T1–T2 | Despawn tự nhiên $> 128\text{m}$; giữ trong phiên Rift. | Mục tiêu có lượng máu phần trăm thấp nhất trong tầm `16m`. |
| `arcanaworld:terran_husk` | Elite / Structure | `90.0` · `12.0` · `9.0` | `0.22` · `24.0m` · `0.65` | `Resonant Deepslate Caverns`, `Geode Mine`, Trial Chambers | Despawn tự nhiên $> 128\text{m}$ nếu sinh tự nhiên; `PersistenceRequired = true` nếu gắn với phòng hầm ngục. | Mục tiêu gây sát thương cận chiến cao nhất hoặc Linh Thú `TANK_VANGUARD`. |
| `arcanaworld:mutated_test_subject` | Structure Mob | `85.0` · `8.0` · `10.0` | `0.30` · `28.0m` · `0.40` | Sinh theo mảnh Jigsaw của `Derelict Research Station` & `Sealed Metro` | `PersistenceRequired = true` (Không despawn cho đến khi bị tiêu diệt). | Người chơi xâm nhập phòng thí nghiệm. |
| `arcanaworld:overloaded_security_drone`| Structure Mob | `50.0` · `10.0` · `8.5` | `0.32 (Fly)` · `32.0m` · `0.50` | Sinh theo mảnh Jigsaw của `Derelict Research Station` & `Stormwatch` | `PersistenceRequired = true`. | Người chơi đứng ở khoảng cách xa nhất trong tầm `24m`. |
| `arcanaworld:void_stalker` | Mini-Boss | `440.0` · `12.0` · `14.0` | `0.33` · `48.0m` · `0.75` | Đấu trường Rift T3 hoặc Tầng 3 `Derelict Research Station` | `PersistenceRequired = true`; gắn chặt với `ArenaInstanceId` hoặc khóa phòng Tầng 3. | Chuyển đổi giữa mục tiêu có Threat cao nhất và mục tiêu đứng xa nhất (khi dùng `Void Blink Strike`). |
| `arcanaworld:flame_serpent_sovereign` | World Boss (T4) | `1100.0` · `15.0` · `24.0` | `0.32` · `64.0m` · `1.00` | Chỉ sinh 1 lần mỗi `ArenaInstanceId` trong `arcanaworld:rift_arena` (Rift T4) | `PersistenceRequired = true`; thu dọn cùng `ArenaSession`. Không bao giờ despawn tự nhiên. | Bảng Điểm Đe Dọa (`Threat Table`): Ưu tiên người gây sát thương Thủy/Băng cao nhất hoặc Linh Thú khiêu khích. |
| `arcanaworld:entropy_sovereign` | World Boss (T5) | `1600.0` · `18.0` · `26.0` | `0.34` · `64.0m` · `1.00` | Chỉ sinh 1 lần mỗi `ArenaInstanceId` trong `arcanaworld:rift_arena` (Rift T5) | `PersistenceRequired = true`; thu dọn cùng `ArenaSession`. | Bảng Điểm Đe Dọa (`Threat Table`) kết hợp đòn quét AoE toàn sân. |
| `arcanaworld:shadow_panther` | Linh Thú (`Spirit Beast`) | `40 -> 90` · `4 -> 10` · `5 -> 10` | `0.36` · `32.0m` · `0.20` | Hoang dã tại `Riftblighted Forest` (Đêm); hoặc Triệu hồi từ `beast_capsule_storage` | Khi đã thuần hóa: Lưu toàn bộ NBT/Component vào `PlayerDataComponent` & `beast_capsule_storage`; **không bao giờ mất vĩnh viễn**. | Theo lệnh chủ nhân (`Assist` / `Target Selection`). |
| `arcanaworld:thunder_wolf` | Linh Thú (`Spirit Beast`) | `50 -> 110` · `6 -> 14` · `4 -> 8.5` | `0.33` · `32.0m` · `0.45` | Hoang dã tại `Stormscar Highlands`; hoặc Triệu hồi từ `beast_capsule_storage` | Lưu bền vững theo UUID chủ nhân. | Theo lệnh chủ nhân (`Guard` / `Assist`). |
| `arcanaworld:frost_hawk` | Linh Thú (`Spirit Beast`) | `32 -> 75` · `2 -> 8` · `4.5 -> 9` | `0.38 (Fly)` · `36.0m` · `0.15` | Hoang dã tại `Glacial Veil Peaks`; hoặc Triệu hồi từ `beast_capsule_storage` | Lưu bền vững theo UUID chủ nhân. | Giữ khoảng cách `10–12m` bắn hỗ trợ mục tiêu của chủ nhân. |

---

### 3.2. Máy Trạng Thái AI 9 Bước Chuẩn Hóa (`Entity AI State Machine` — `FINAL`)

Mọi thực thể chiến đấu của Arcana World (Quái tinh anh, Mini-Boss, World Boss) vận hành trên máy trạng thái hữu hạn 9 bước phía Server (`ServerEntityBrain`), đảm bảo không bị treo AI khi mất mục tiêu hoặc kẹt địa hình:

| Trạng Thái (`State ID`) | Điều Kiện Vào (`Entry Condition`) | Hành Vi Thực Thi (`Server Behavior`) | Điều Kiện Chuyển Tiếp (`Exit Transition`) | Cooldown / Xử Lý Ngoại Lệ (`Timeout & Anti-Stuck`) |
| :--- | :--- | :--- | :--- | :--- |
| **1. `IDLE`** | Mới sinh ra hoặc không có người chơi trong tầm `Follow Range`. | Đứng yên tại chỗ, phát hoạt ảnh thở và quét cảm biến mục tiêu mỗi `10 ticks` (`0.5s`). | Phát hiện mục tiêu hợp lệ $\rightarrow$ `ALERT`; hết `6.0s` đứng yên $\rightarrow$ `PATROL`. | Tối đa `6.0s` trước khi chuyển sang đi tuần. |
| **2. `PATROL`** | Hết thời gian `IDLE` và không có giao tranh. | Đi bộ ngẫu nhiên trong bán kính `12.0m` quanh điểm neo sinh ra (`HomeAnchorPos`). | Phát hiện mục tiêu $\rightarrow$ `ALERT`; đi quá `16.0m` khỏi `HomeAnchorPos` $\rightarrow$ quay về `IDLE`. | Tự hủy đường đi nếu kẹt block quá `3.0s`. |
| **3. `ALERT`** | Cảm biến nhìn thấy người chơi hoặc nhận sát thương lần đầu. | Quay mặt về phía mục tiêu, phát âm thanh cảnh báo và truyền tín hiệu gọi đồng bọn cùng loại trong bán kính `12.0m`. | Sau `0.4s` (`8 ticks`) khóa mục tiêu $\rightarrow$ `CHASE`. | Không lặp lại tiếng hú cảnh báo trong `15.0s`. |
| **4. `CHASE`** | Đã có mục tiêu nhưng khoảng cách $> \text{AttackRange}$ hoặc bị khuất tầm nhìn. | Tính đường đi `PathNavigation` áp sát mục tiêu (hoặc giữ cự ly `8–12m` đối với quái bắn xa / Drone). | Vào tầm đánh $\rightarrow$ `MELEE_OR_RANGED_ATTACK`; kỹ năng đặc biệt sẵn sàng $\rightarrow$ `SPECIAL_ABILITY`; mất mục tiêu $> 10.0s$ $\rightarrow$ `PATROL`. | **Anti-Stuck:** Nếu không thu hẹp được khoảng cách tới mục tiêu sau `4.0s` do địa hình/trụ cột, quái ưu tiên kích hoạt kỹ năng tầm xa hoặc đổi sang mục tiêu gần hơn. |
| **5. `MELEE_OR_RANGED_ATTACK`**| Mục tiêu nằm trong tầm đánh thường và có đường ngắm (`Line of Sight`). | Thực hiện đòn đánh cận chiến hoặc bắn đạn đạo cơ bản. | Đòn đánh hoàn tất: nếu mục tiêu chạy xa $\rightarrow$ `CHASE`; nếu đủ điều kiện kỹ năng $\rightarrow$ `SPECIAL_ABILITY`. | Cooldown đánh thường: `1.0s – 1.5s` (`20–30 ticks`). |
| **6. `SPECIAL_ABILITY`** | Kỹ năng đặc biệt hết Cooldown và mục tiêu nằm trong dải kích hoạt. | **Bắt buộc hiển thị Telegraph (`0.6s – 1.0s` vòng decal/âm thanh)** trước khi gây sát thương hoặc hiệu ứng. | Kết thúc hoạt ảnh kỹ năng $\rightarrow$ `CHASE` hoặc `MELEE_OR_RANGED_ATTACK`; bị phá giáp $\rightarrow$ `STAGGERED`. | Cooldown riêng theo từng kỹ năng (`8.0s – 16.0s`). |
| **7. `STAGGERED`** | Boss bị phá cơ chế lõi (như `Thermal Shock` của Cự Xà hoặc vỡ khiên Hỗn Mang). | Ngã gục bất động tại chỗ, dừng mọi đòn đánh, nhận thêm `+30%` sát thương từ mọi nguồn. | Hết thời gian choáng cơ chế (`4.0s – 5.0s`) $\rightarrow$ `CHASE` (kèm `5.0s` miễn nhiễm Stagger lặp lại). | Không thể bị kéo dài bởi CC thông thường của người chơi. |
| **8. `PHASE_TRANSITION`** | Máu của World Boss chạm ngưỡng chuyển giai đoạn (`70% / 30%` hoặc `65% / 30%`). | Xóa mọi debuff hiện tại, bật khiên bất tử chuyển phase ngắn **`1.5 giây` (`30 ticks`)**, phát hiệu ứng gầm rú đổi màu vảy/hào quang và mở khóa bộ chiêu thức Phase mới. | Sau `1.5s` hoàn tất hoạt ảnh chuyển Phase $\rightarrow$ `SPECIAL_ABILITY` mở màn Phase mới. | Mỗi ngưỡng Phase chỉ kích hoạt **đúng 1 lần duy nhất** trong suốt vòng đời thực thể Boss (`phaseFlags` bitmask). |
| **9. `DEATH`** | `HP <= 0`. | Dừng toàn bộ AI, khóa cờ `COMPLETED_LOOT_LOCKED` (nếu là Boss), phát hoạt ảnh tan rã, rơi chiến lợi phẩm và cộng EXP Thực Chiến. | Thực thể bị gỡ khỏi Server Level sau `2.0s` (`40 ticks`). | Ngăn chặn 100% việc kích hoạt sự kiện chết 2 lần. |

---

## 4. MINI-BOSS & ĐẠI TRÙM THẾ GIỚI 3 PHASE (MINI-BOSS & WORLD BOSSES)

### 4.1. Mini-Boss Vết Nứt Cấp 3: Hư Không Đồ Tể (`arcanaworld:void_stalker`)
- **Nơi xuất hiện:** Đấu trường Rift Tier 3 và Buồng cách ly Tầng 3 của `Derelict Research Station`.
- **Chỉ số (Solo Baseline):** `440 HP` (`220 Tim`) · `Armor: 12` · `Kháng đạn đạo: 50%`. *(Multiplayer: $+35\%$ HP cho mỗi người chơi thêm trong phạm vi đấu trường).*
- **Cơ chế chiến đấu & Counterplay:**
  1. **Hư Không Thiểm Bộ (Void Blink Strike):** Viền người Boss nháy tím trong `0.6s` (Telegraph), sau đó dịch chuyển ra sau lưng mục tiêu xa nhất và chém 2 nhát chữ X (`14.0 Spatial Dmg`). *Counterplay:* Nghe âm thanh rách không gian và lướt ngang/dựng tường chắn ngay khi thấy nháy tím.
  2. **Quả Cầu Điểm Kỳ Dị (Micro-Singularity):** Phóng quả cầu đen ra giữa phòng; sau `1.0s` cầu hút người chơi trong bán kính `6.0m` về tâm rồi phát nổ (`22.0 Dmg`). *Counterplay:* Dùng kỹ năng lướt (`wind_slipstream_dash`, `lightning_flash_step`) hoặc móc dây gió thoát khỏi bán kính vòng tròn tím trên sàn.
- **Chiến lợi phẩm & Tiến trình:** Rơi `spatial_crystal_shard` (100%), `chaos_fleck_dust` (60%), `security_keycard_lvl2/lvl3`, `bounty_contract_seal` và hoàn thành điều kiện đột phá **Core Realm Cấp 5 (`Thiên Biến`)**.

---

### 4.2. Đại Trùm Thế Giới 1 (Rift Tier 4): Hắc Hỏa Cự Xà (`arcanaworld:flame_serpent_sovereign`) — `CONFIRMED`
- **Mô hình & Đấu trường:** Sử dụng mô hình **Blockbench 3D Flame Serpent** 16 đốt xương khớp uốn lượn. Chiến đấu bên trong chiều không gian **Pocket Boss Arena (`arcanaworld:rift_arena`, quần xã `arcanaworld:rift_arena_biome`)** mở từ cổng Rift Tier 4 (tuyệt đối không phá công trình Overworld).
- **Chỉ số (Solo Baseline):** `1100 HP` (`550 Tim`) · `Armor: 15` · Miễn nhiễm `100%` Lửa/Dung nham · Yếu trước **Thủy (`+40% Dmg`)** và **Băng (`+25% Dmg`)**.
- **Thiết kế 3 Giai Đoạn (3 Combat Phases) & Telegraph Counterplay:**
  - **Phase 1 (`100% -> 70% HP` — Hỏa Long Trảo & Hơi Thở Nhiệt):**
    - *Đòn 1 — Lao Bổ Đường Thẳng:* Đầu rồng ngẩng cao rít lớn và hiện vệt chữ nhật đỏ `drawGroundDecal` dài `18m × 3m` trên sàn trong `0.8s` (`16 ticks`) trước khi lao vút qua gây `24.0 Fire Dmg`.
    - *Đòn 2 — Hơi Thở Hình Nón:* Phun lửa quét góc `60°` dài `14m`. Người chơi có thể đứng sau tường đá `earth_bulwark_wall` hoặc lướt ra bên hông đầu rồng để phản công.
  - **Phase 2 (`70% -> 30% HP` — Vực Sâu Dung Nham & Quái Đệ):**
    - Cự Xà lặn xuống khe nứt dung nham quanh rìa đấu trường, triệu hồi **3 Hỏa Xà Con (`ember_serpent_add`, `60 HP`)** và phóng **8 cột lửa trồi từ dưới đất (`Ground Eruption`)** có vòng báo đỏ `1.0s` dưới chân người chơi.
    - *Cơ chế phá giáp:* Hạ gục 3 Hỏa Xà Con hoặc dùng kỹ năng hệ **Thủy / Băng** bắn vào lõi ngực đang mở của Cự Xà khi nó trồi lên sẽ làm Cự Xà bị **Quá Lạnh (Thermal Shock)**, ngã xuống sàn bất động trong `4.0s` nhận thêm `+30%` sát thương!
  - **Phase 3 (`Dưới 30% HP` — Lam Hỏa Thiên Tai):**
    - Toàn bộ vảy rồng chuyển sang màu **Lam Hỏa (`#00D2FF`)**. Cự Xà bay lên cao triệu hồi mưa thiên thạch (`Skyfall`) rơi xuống sàn đấu có vòng báo trước. Người chơi phải vừa di chuyển tránh vòng đỏ vừa dồn Ultimate kết liễu trước khi thanh nhiệt độ phòng đấu chạm mức Enrage (sau 5 phút giao tranh).
- **Chiến lợi phẩm:** `synthetic_dragon_leather` (1–2 mảnh — phụ gia rèn Enchant **`eternal_temper`** giữ `60%` độ bền, trần `75%` theo `IMP-012`), `flame_forged_ingot` (4–6), `stabilized_energy_core` (2), `credit_token_10000` (1) và `bounty_contract_seal`.

---

### 4.3. Đại Trùm Thế Giới 2 (Rift Tier 5): Chúa Tể Hỗn Mang Nguyên Thủy (`arcanaworld:entropy_sovereign`) — `PRESERVED`
- **Đấu trường:** Pocket Arena (`arcanaworld:rift_arena`) mở từ cổng Rift Tier 5 sát đáy Bedrock bằng `ominous_trial_vault_key`.
- **Chỉ số (Solo Baseline):** `1600 HP` (`800 Tim`) · `Armor: 18`.
- **Cơ chế 3 Phase & Khắc Chế Nguyên Tố Thực Chiến (`PRESERVED` từ Tài liệu Rework Gốc):**
  - **Phase 1 (`100% -> 65% HP`):** Boss phóng các mũi giáo không gian tốc độ cao có đường chỉ báo tím (`0.8s Telegraph`).
  - **Phase 2 (`65% -> 30% HP` — Sóng Xung Kích Địa Hình):** Boss lơ lửng giữa sân phóng các vòng sóng năng lượng quét ngang mặt đất; người chơi phải nhảy qua vòng sóng (dùng `gale_boots` / kỹ năng Phong/Trọng Lực) hoặc dựng tường chắn.
  - **Phase 3 (`Dưới 30% HP` — Lõi Cộng Hưởng Nguyên Tố):** Boss dựng khiên hấp thụ và xoay vòng thuộc tính lõi (Đỏ Hỏa $\rightarrow$ Tím Lôi $\rightarrow$ Xanh Thủy). Người chơi dùng đúng thuộc tính khắc chế (Thủy dập Hỏa, Thổ tiếp địa Lôi) hoặc vũ khí Tier 5–6 đánh vào lõi sẽ phá vỡ khiên ngay lập tức, làm Boss suy yếu trong `5.0s`.
- **Chiến lợi phẩm tối thượng:** `primal_chaos_ingot` (1–2), `void_matter_clump` (2–4), `law_comprehension_tome` (Item 064), `ancient_mold_chaos_blade` (Item 184) và `ancient_mold_exosuit` (Item 185).

---

### 4.4. Quy Tắc Chuyển Phase Boss, Giới Hạn Vùng Đấu & Chống Kẹt Địa Hình (`Boss Phase Transition & Arena Leash Contract` — `FINAL`)

1. **Khóa Ngưỡng Máu Khi Chuyển Phase (`Phase Threshold Clamp`):**
   - Khi một đòn đánh có sát thương cực lớn làm máu của `flame_serpent_sovereign` tụt vượt qua ngưỡng `70%` hoặc `30%` (hoặc `65%` / `30%` với `entropy_sovereign`), Server tự động chặn lượng máu tối thiểu tại đúng ngưỡng chuyển Phase (`HP = 0.70 * MaxHP` hoặc `0.30 * MaxHP`), kích hoạt trạng thái `PHASE_TRANSITION` bất tử trong **`1.5 giây`** để phát Telegraph chuyển giai đoạn, ngăn việc bỏ qua cơ chế Phase.
2. **Giới Hạn Bán Kính Đấu Trường (`Arena Leash & Anti-Out-of-Bounds`):**
   - Mỗi sàn đấu trong `arcanaworld:rift_arena` (và phòng Tầng 3 của `void_stalker`) có một tâm cố định `arenaCenterPos` với bán kính giới hạn `R_leash = 32.0m`.
   - Nếu thực thể Boss bị đẩy hoặc dịch chuyển vượt quá `30.0m` tính từ `arenaCenterPos`, Server ngay lập tức kéo Boss dịch chuyển mượt về tâm `arenaCenterPos` mà **không hồi lại máu của Boss** (trừ khi toàn bộ tổ đội đã chết / rời phòng).
3. **Chống Lợi Dụng Ngắt Tải Chunk (`Chunk Force-Loading in Active Arena`):**
   - Trong suốt thời gian `ArenaSession` ở trạng thái `IN_PROGRESS`, vùng `5 × 5 chunks` xung quanh `arenaCenterPos` được giữ tải chủ động bằng `ServerChunkCache.addRegionTicket`, đảm bảo Boss và đạn kỹ năng không bao giờ bị đóng băng hay biến mất do người chơi chạy sang rìa đối diện của sàn đấu.

---

## 5. HỆ THỐNG THUẦN HÓA, PHÂN TÁCH VAI TRÒ & NGÂN SÁCH SỨC MẠNH LINH THÚ (`SPIRIT BEAST`) — `LOCKED (IMP-016)`

### 5.1. Ba Chủng Loại Linh Thú Hoang Dã & Vai Trò Chiến Thuật (`Spirit Beast Roles`)
| Entity ID (`arcanaworld:`) | Tên Linh Thú & Nơi Bắt | Vai Trò Linh Thú (`Spirit Beast Role`) | Chỉ Số Cơ Bản (Lv 1 $\rightarrow$ Lv 50) | Kỹ Năng Chủ Động Mở Khóa Khi Tiến Hóa (`Evolution Active Skill`) |
| :--- | :--- | :---: | :---: | :--- |
| **1. `shadow_panther`** | **Hắc Ảnh Báo**<br>`Riftblighted Forest` (Đêm) | **`MELEE_STRIKER`**<br>*(Sát thương cận chiến)* | `40 -> 90 HP`<br>`5.0 -> 10.0 Dmg` | **Hắc Ảnh Đột Kích (`CD: 12s`):** Vồ tới mục tiêu gây `140%` sát thương và gắn trạng thái *Chảy Máu* trong `3.0s`. |
| **2. `thunder_wolf`** | **Ma Sói Lôi Đình**<br>`Stormscar Highlands` | **`TANK_VANGUARD`**<br>*(Tiên phong / Khống chế)* | `50 -> 110 HP`<br>`4.0 -> 8.5 Dmg` | **Tiếng Hú Tê Liệt (`CD: 16s`):** Phát xung điện bán kính `4.0m` khiêu khích quái thường và làm chậm `35%` trong `2.5s`. |
| **3. `frost_hawk`** | **Bạch Băng Ưng**<br>`Glacial Veil Peaks` | **`RANGED_SUPPORT`**<br>*(Tầm xa / Hỗ trợ)* | `32 -> 75 HP`<br>`4.5 -> 9.0 Dmg` | **Cơn Lốc Vũ Băng (`CD: 14s`):** Phóng 3 lông vũ băng tầm `12m` gắn trạng thái `Chilled` và giảm `10%` tốc đánh mục tiêu. |

---

### 5.2. Cơ Chế Thuần Hóa Chi Tiết & Giới Hạn Sở Hữu (`Spirit Beast Taming & Ownership Mechanics` — `FINAL`)

1. **Điều Kiện & Thao Tác Thuần Hóa (`Taming Procedure`):**
   - **Chỉ áp dụng cho 3 chủng loại Linh Thú hoang dã** (`shadow_panther`, `thunder_wolf`, `frost_hawk`). Mọi Quái tinh anh, Quái công trình, Mini-Boss và World Boss đều gắn cờ `Tameable = false` (bấm dây thừng vào sẽ báo *"Thực thể dị biến này không thể thuần hóa"*).
   - **Ngưỡng Máu Kích Hoạt:** Mục tiêu Linh Thú hoang dã phải còn **`HP < 25% Max HP`** (viền cổ hiện vòng hào quang xanh lơ báo hiệu có thể bắt).
   - **Thời Gian Kênh Dây (`Channeling Time`):** Người chơi cầm `astral_taming_tether` (Item 078) giữ chuột phải vào Linh Thú trong khoảng cách $\le 8.0\text{m}$ suốt **`2.5 giây`** (`50 ticks`) — hoặc **`1.5 giây`** (`30 ticks`) nếu đã mở Perk *Dây Thừng Thuần Thục* của nghề `Rift Stalker`.
   - **Tỷ Lệ Thành Công & Chống Thất Bại Vô Hạn:**
     - Cơ bản đạt **`70%`** thành công ở `< 25% HP` và tăng lên **`100%`** nếu Linh Thú đang bị giữ chân bởi `hunter_restraint_net_launcher` / `beast_restraint_tool` hoặc còn `< 10% HP`.
     - Nếu thất bại, `astral_taming_tether` tiêu hao 1 dây và Linh Thú nổi giận miễn nhiễm thuần hóa trong `8.0s`; từ lần thử thứ 3 trở đi trên cùng một cá thể, tỷ lệ thành công được bảo hiểm ở mức `100%`.
   - **Xử Lý Trong Multiplayer Khi Hai Người Cùng Bắt Hoặc Đánh Phá:**
     - Ngay khi Người chơi A bắt đầu kênh `astral_taming_tether`, cá thể Linh Thú đó được gắn khóa tạm `tamingChannelerUuid = A` trong `3.0s`: Người chơi B không thể bấm dây chồng lên và các đòn đánh từ người chơi khác không thuộc tổ đội của A lên cá thể đó bị giảm `90%` sát thương để chống cố tình giết thú người khác đang bắt. Nếu chính A bị quái đánh trúng gây choáng hoặc đi xa quá `10.0m`, quá trình kênh bị ngắt.
2. **Giới Hạn Sở Hữu & Bảo Toàn Vĩnh Viễn (`Ownership & Non-Permadeath Guarantee` — `FINAL`):**
   - Mỗi người chơi có thể lưu trữ tối đa **6 Linh Thú** trong bộ sưu tập cá nhân (`SpiritBeastRosterComponent` / các hộp `beast_capsule_storage`), và triệu hồi ra sân tối đa **1 Linh Thú** (hoặc **2 Linh Thú khác vai trò** khi có Perk *Song Thú Đồng Hành* của Đại Sư `Rift Stalker`).
   - **Linh Thú đã thuần hóa KHÔNG BAO GIỜ chết mất vĩnh viễn:** Khi HP về `0`, Linh Thú tự động thu vào `beast_capsule_storage` ở trạng thái **`FAINTED`** và có thể hồi sinh lại 100% tại `beast_stasis_pod` (tiêu hao 1 bình `cryo_coolant_canister`, thời gian `120s` cơ bản hoặc `84s` với `Rift Stalker`) hoặc thuê NPC Y Sĩ Đô Thị hồi phục ngay bằng phí `200 ₳`.

---

### 5.3. Đặc Tả 7 Lệnh Điều Khiển Linh Thú & Quyền Sở Hữu Multiplayer (`Spirit Beast Command & Ownership Contract` — `FINAL`)

Người chơi sử dụng **Còi Linh Thú (`beast_whistle_caller` — Item 086)** kết hợp phím tắt (`Shift + Chuột phải` xoay chế độ hoặc mở vòng lệnh nhanh, tầm hiệu lực `24.0m` cơ bản / `36.0m` với `Rift Stalker`) để phát 7 mệnh lệnh chuẩn phía Server:

| Lệnh Điều Khiển (`Command ID`) | Cách Kích Hoạt | Hành Vi Của Linh Thú Trên Server (`Server AI Behavior`) |
| :--- | :--- | :--- |
| **1. `FOLLOW` (Đi Theo)** | Mặc định khi triệu hồi | Đi theo sau chủ nhân ở khoảng cách `3.5m – 6.0m`; tự động dịch chuyển (`Teleport`) về cạnh chủ nhân nếu khoảng cách vượt quá `24.0m` (trên mặt đất an toàn). |
| **2. `STAY` (Đứng Yên)** | `Shift + Chuột phải` trực tiếp vào Linh Thú | Ngồi yên tại vị trí được chỉ định, không tự ý đuổi theo quái vật và không dịch chuyển theo chủ nhân cho đến khi được gọi lại hoặc thu hồi. |
| **3. `ASSIST` (Hiệp Chiến)** | Trạng thái chiến đấu mặc định | Chỉ tấn công thực thể mà chủ nhân vừa gây sát thương hoặc thực thể vừa tấn công chủ nhân. |
| **4. `GUARD` (Hộ Vệ)** | Xoay chế độ trên `beast_whistle_caller` | Chủ động tuần tra bán kính `10.0m` quanh chủ nhân, tự động lao vào chặn đầu và khiêu khích mọi quái vật thù địch bước vào vùng bảo vệ. |
| **5. `PASSIVE` (Thuần Hòa)** | Xoay chế độ trên `beast_whistle_caller` | Ngừng mọi đòn tấn công ngay lập tức, rút về sát cạnh chủ nhân (dùng khi muốn dụ quái thấp máu để thuần hóa hoặc đi lén qua `Echo Survey Station`). |
| **6. `TARGET_SELECTION` (Chỉ Định Mục Tiêu)** | Ngắm vào 1 kẻ địch trong tầm `24m/36m` và bấm `Chuột phải` bằng `beast_whistle_caller` | Cả Linh Thú (hoặc bộ đôi Song Thú) lập tức chuyển mục tiêu ưu tiên số 1 sang thực thể bị đánh dấu. |
| **7. `RECALL` (Thu Hồi Tức Thì)** | `Shift + Chuột trái` cầm còi hoặc bấm `beast_capsule_storage` | Thu hồi ngay lập tức Linh Thú trên sân vào lại `beast_capsule_storage` (lưu nguyên trạng lượng máu và cooldown hiện tại; có `CD: 4.0s` trước khi gọi lại để chống spam né đòn). |

- **Quy Tắc Bảo Vệ Quyền Sở Hữu & Đồng Bộ Chiều Không Gian (`Multiplayer Ownership & Lifecycle Rules` — `FINAL`):**
  - Mọi Linh Thú gắn chặt với `ownerUuid (UUID)`: người chơi khác không thể ra lệnh, không thể thu vào hộp của họ, và trên máy chủ PvE (hoặc cùng tổ đội) sát thương của người chơi khác không làm mất máu Linh Thú của bạn.
  - **Khi chủ nhân đổi Dimension / Vào `arcanaworld:rift_arena` / Chết / Thoát mạng (Logout):** Server tự động đồng bộ trạng thái Linh Thú vào `PlayerDataComponent` (tự động đi theo sang Dimension mới, hoặc tự cất an toàn vào `beast_capsule_storage` khi chủ nhân chết/thoát mạng), đảm bảo **0% trường hợp Linh Thú bị bỏ rơi ở chunk chưa tải hoặc bị nhân đôi thực thể**.

---

### 5.4. Phân Tách Độc Lập 3 Trụ Cột Sức Mạnh Linh Thú (Separation of Evolution, Profession & Gear — `IMP-016`)

Để ngăn chặn tình trạng cộng dồn chỉ số làm Linh Thú mạnh hơn cả người chơi ở cuối game, hệ thống bắt buộc tách biệt 3 nguồn sức mạnh theo quy chuẩn sau:

1. **Trụ Cột 1 — Tiến Hóa Linh Thú (`Spirit Beast Evolution` tại Lv 50 bằng `beast_evolution_catalyst` — Item 077):**
   - **Vai trò:** Mở khóa hình thái trưởng thành 3D, mở khóa **1 Kỹ Năng Chủ Động (`Evolution Active Skill`)** và chỉ tăng mức chỉ số cơ bản vừa phải: **`+20% Max HP`** và **`+15% Base Damage`** (đã giảm từ mức `+50% HP / +35% Dmg` cũ).
2. **Trụ Cột 2 — Nghề Nghiệp Thợ Săn Vết Nứt (`Rift Stalker Profession` — [09_PROFESSIONS_AND_SKILL_TREES.md](./09_PROFESSIONS_AND_SKILL_TREES.md)):**
   - **Vai trò:** Chỉ cung cấp tiện ích bắt thú nhanh (`astral_taming_tether` `1.5s`), mở rộng tầm điều khiển còi (`beast_whistle_caller`), rút ngắn **`-30%` thời gian hồi sinh thú** trong `beast_stasis_pod` (`120s -> 84s`), và mở khóa **Chế Độ Song Thú (`Dual Spirit Beast Mode`)** ở Lv 100.
   - **Cấm cộng dồn chỉ số thô:** Nghề `Rift Stalker` **tuyệt đối không cộng thêm `% Max HP` hay `% Damage`** cho Linh Thú.
3. **Trụ Cột 3 — Trang Bị Linh Thú (`Spirit Beast Equipment` — Tối đa 2 Khe: `1 Armor/Collar Slot` + `1 Enhancer Slot`):**
   - **Vai trò:** Định hình hướng xây dựng (Tank / DPS / Support) trong giới hạn **Trần Chỉ Số Linh Thú Toàn Cục (`Total Spirit Beast Bonus Cap`: tối đa `+45% Bonus HP`, `+35% Bonus Damage`, `14 Armor`)**:
     - `armored_beast_barding` (080 — Khe 1): `+8 Armor`, giảm `30%` sát thương AoE từ Boss lên Linh Thú.
     - `undead_phylactery_collar` (076 — Khe 1): Khi Linh Thú về `0 HP`, hóa dạng linh hồn chiến đấu thêm `6.0s` rồi tự động rút về `beast_capsule_storage` thay vì gục ngay (`ICD: 300s`).
     - **`healing_totem_collar` (085 — Khe 1 — `LOCKED IMP-016`):** Hồi máu nhẹ cho Linh Thú và chủ nhân trong bán kính `5 blocks` với **trần cứng tối đa `15 HP/phút` (`1.0 HP` mỗi `4.0s`)**, **không cộng dồn (Non-stackable)** nếu có nhiều Linh Thú cùng đeo, và bị giảm hiệu lực bởi các debuff giảm hồi máu trong giao tranh.
     - `thunder_beast_horn_enhancer` (081 — Khe 2): Đòn đánh của Linh Thú cộng thêm `3.5 Lightning Dmg`.
     - `shadow_stalker_pelt_dye` (082 — Khe 2): Giảm `40%` khả năng quái vật chuyển mục tiêu sang Linh Thú.
     - `venom_fang_capsule` (084 — Khe 2): Đòn cắn của Linh Thú gắn 1 tầng giảm `10%` giáp vật lý mục tiêu (không cộng dồn nhiều tầng).

---

### 5.5. Quy Tắc Chế Độ Song Thú: Ngân Sách Sức Mạnh Chung `1.35x` (`Dual Spirit Beast Shared Power Budget` — `LOCKED IMP-016`)

Khi Đại Sư nghề `Rift Stalker` (Lv 100) kích hoạt Perk *Song Thú Đồng Hành* để triệu hồi đồng thời **2 Linh Thú** ra chiến trường:
1. **Ngân sách sức mạnh chung `1.35x` (`67.5%` mỗi thú):** Tổng ngân sách sức mạnh của cả 2 Linh Thú được khóa ở mức **`1.35x`** so với 1 Linh Thú đơn lẻ. Cụ thể, mỗi Linh Thú trong `Chế Độ Song Thú` (`Dual Spirit Beast Mode`) hoạt động ở mức **`67.5%` Max HP** và **`67.5%` Tổng Sát Thương**.
2. **Bắt buộc khác vai trò (`Distinct Role Requirement`):** Hai Linh Thú triệu hồi cùng lúc **bắt buộc phải thuộc 2 vai trò khác nhau** (ví dụ: 1 `TANK_VANGUARD` + 1 `MELEE_STRIKER` hoặc 1 `RANGED_SUPPORT`). Server từ chối triệu hồi con thứ 2 nếu trùng chủng loại/vai trò với con đang đứng trên sân.
3. **Khôi phục chỉ số khi 1 trong 2 Linh Thú tử trận hoặc được thu hồi (`Single-Survivor Budget Restoration` — `FINAL`):**
   - Nếu 1 Linh Thú được chủ nhân chủ động thu hồi về hộp, Linh Thú còn lại trên sân lập tức trở về **`100%` Max HP và `100%` Sát Thương** (giữ nguyên tỷ lệ `% HP` hiện có).
   - Nếu 1 trong 2 Linh Thú bị đánh gục về trạng thái `FAINTED` trong giao tranh, sau độ trễ ngắn **`3.0 giây` (`60 ticks`)**, Linh Thú duy nhất còn trụ lại trên sân tự động được gỡ hệ số `0.675x` và phục hồi trần chỉ số về **`100%`**.
4. **Không cộng dồn hào quang vòng cổ & tuân thủ Diminishing CC:** Nếu cả 2 Linh Thú đều trang bị vòng cổ hỗ trợ, các hiệu ứng hào quang (`healing_totem_collar`) không bao giờ cộng dồn; mọi kỹ năng làm chậm/khống chế từ cả 2 Linh Thú đều tính chung vào bộ đếm Diminishing CC của mục tiêu.

---

## 6. MA TRẬN KIỂM THỬ HỆ THỐNG LINH THÚ (`SPIRIT BEAST SYSTEM TEST MATRIX` — MỤC 11.5 FILE `11`)

*(Ghi chú kỹ thuật: Giữ nguyên tiền tố mã định danh `PET-TEST-01`..`08` để tương thích ngược với bộ kịch bản kiểm thử tự động trong File `11` và `DOCUMENT_VALIDATION_REPORT.md`).*

| Mã Test | Kịch Bản Kiểm Thử (Test Case) | Hành Vi Kỳ Vọng Phía Server (Expected Behavior) |
| :--- | :--- | :--- |
| **PET-TEST-01** | **Kiểm tra tách biệt Tiến hóa & Nghề nghiệp:** So sánh chỉ số `thunder_wolf` Lv 50 đã tiến hóa của người chơi không học nghề và người chơi `Rift Stalker` Lv 100 (chế độ 1 Linh Thú). | Chỉ số `Max HP` và `Damage` của `thunder_wolf` ở cả 2 người chơi bằng nhau (`+20% HP / +15% Dmg` từ tiến hóa); người chơi `Rift Stalker` chỉ hơn ở tốc độ hồi sinh Linh Thú (`84s`) và tầm điều khiển. |
| **PET-TEST-02** | **Kích hoạt Chế Độ Song Thú (`Dual Spirit Beast Mode`):** Triệu hồi `thunder_wolf` (`100 HP`, `10 Dmg` đơn lẻ) cùng với `shadow_panther` (`90 HP`, `10 Dmg` đơn lẻ). | Ngay khi con thứ 2 xuất hiện, Server áp dụng hệ số `0.675x`: `thunder_wolf` còn `67.5 HP / 6.75 Dmg`, `shadow_panther` còn `60.75 HP / 6.75 Dmg` (tổng sức mạnh $= 1.35\times$). Khi thu hồi 1 con (hoặc sau `3.0s` kể từ khi 1 con bị hạ gục `FAINTED`), con còn lại trở về `100%` chỉ số. |
| **PET-TEST-03** | **Chặn triệu hồi trùng vai trò:** Đang triệu hồi 1 `shadow_panther` (`MELEE_STRIKER`) và bấm dùng `beast_capsule_storage` chứa 1 `shadow_panther` thứ hai. | Server từ chối triệu hồi và hiển thị thông báo *"Chế Độ Song Thú yêu cầu 2 Linh Thú thuộc 2 vai trò chiến thuật khác nhau"*. |
| **PET-TEST-04** | **Kiểm tra trần hồi máu `healing_totem_collar`:** Đeo `healing_totem_collar` cho Linh Thú và đo lượng máu hồi cho chủ nhân trong 60 giây; sau đó đứng cạnh Linh Thú của đồng đội cũng đeo `healing_totem_collar`. | Lượng máu hồi đạt chính xác `1.0 HP` mỗi `4.0s` (`15 HP/phút`), **không cộng dồn** khi đứng gần nhiều Linh Thú đeo vòng cổ. |
| **PET-TEST-05** | **Dịch chuyển Chiều không gian & Cổng Boss Arena:** Người chơi đang gọi Linh Thú bước vào cổng `arcanaworld:rift_arena` hoặc dịch chuyển qua Waystone. | Linh Thú được tự động thu an toàn vào trạng thái chờ hoặc dịch chuyển đồng bộ theo chủ nhân, không bị kẹt ở chunk cũ hoặc nhân đôi thực thể. |
| **PET-TEST-06** | **Tử trận & Hồi sinh tại `beast_stasis_pod`:** Linh Thú bị Boss đánh về `0 HP` (không đeo `undead_phylactery_collar`). | Linh Thú tự động thu về `beast_capsule_storage` ở trạng thái `FAINTED`, không biến mất vĩnh viễn; đặt vào `beast_stasis_pod` có `cryo_coolant_canister` hồi sinh sau `120s` (`84s` với `Rift Stalker`). |
| **PET-TEST-07** | **Kiểm tra Quyền sở hữu & Chống bắt tranh trong Multiplayer:** Người chơi A đang kênh `astral_taming_tether` bắt `frost_hawk` (`< 25% HP`); Người chơi B bấm dây vào cùng cá thể hoặc cố dùng còi điều khiển Linh Thú đã thuần hóa của A. | Server từ chối thao tác của B do khóa `tamingChannelerUuid` và `ownerUuid`; sát thương phá đám từ người ngoài tổ đội bị giảm `90%`. |
| **PET-TEST-08** | **Kiểm tra Chuyển Phase Boss & Giới hạn vùng đấu (`Arena Leash`):** Gây sát thương đột biến làm máu `flame_serpent_sovereign` tụt qua mốc `70%` và thử kéo Boss ra sát rìa `32m` của đấu trường. | Máu Boss dừng đúng mốc `70%` với `1.5s` bất tử chuyển sang Phase 2; khi chạm mốc `30m` khỏi tâm sàn đấu, Boss tự dịch chuyển mượt về tâm sân mà không tự hồi đầy máu. |

---

## 7. LIÊN KẾT PHỤ THUỘC CHÉO (CROSS-DOCUMENT DEPENDENCIES)

- **Bối cảnh sinh học quái dị biến & Đại Trùm:** Tham chiếu [01_GAME_LORE_AND_WORLD_SETTING.md](./01_GAME_LORE_AND_WORLD_SETTING.md).
- **EXP Tu luyện thực chiến & Yêu cầu hạ Mini-Boss đột phá Cấp 5:** Tham chiếu [02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md).
- **Tương tác trạng thái (`Wet`, `Burn`, `Frozen`) từ kỹ năng người chơi:** Tham chiếu [03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md).
- **Chi tiết toàn bộ Vật phẩm rơi (Drops), `eternal_temper` & Trang bị Linh Thú:** Tham chiếu [04_WEAPONS_TOOLS_FORGING_ENCHANTING.md](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md) và [05_MATERIALS_AND_ITEM_CATALOG.md](./05_MATERIALS_AND_ITEM_CATALOG.md).
- **Hầm ngục, Cổng Vết Nứt & Pocket Boss Arena (`arcanaworld:rift_arena`):** Tham chiếu [07_STRUCTURES_AND_WORLDGEN.md](./07_STRUCTURES_AND_WORLDGEN.md).
- **Perk nghề `Rift Stalker` đã cân bằng lại:** Tham chiếu [09_PROFESSIONS_AND_SKILL_TREES.md](./09_PROFESSIONS_AND_SKILL_TREES.md).

---

## 8. NHẬT KÝ THAY ĐỔI (CHANGE LOG)
- **v2.0.0:** Khôi phục đầy đủ `terran_husk`, `mutated_test_subject`, `overloaded_security_drone` và cơ chế đánh Boss 3 Phase có Telegraph Decal + Phá lõi nguyên tố từ tài liệu Rework cũ; chuẩn hóa bảng kháng tính, Diminishing CC và giới hạn cân bằng Linh Thú.
- **v2.1.0 (`IMP-012`, `IMP-016`, `IMP-018`):**
  - Cập nhật phần thưởng `synthetic_dragon_leather` của `flame_serpent_sovereign` từ `Unbreakable` sang phụ gia `eternal_temper` (`60%` giữ độ bền, trần `75%`).
  - Tách biệt hoàn toàn 3 trụ cột Linh Thú: Tiến hóa (`+20% HP / +15% Dmg` + 1 kỹ năng chủ động), Nghề nghiệp (`Rift Stalker` chỉ tăng tiện ích chăm sóc/điều khiển/hồi sinh) và Trang bị (2 khe có trần chỉ số).
  - Áp dụng **Ngân Sách Sức Mạnh Chung `1.35x` (`67.5%` mỗi thú, bắt buộc 2 vai trò khác nhau)** cho Chế Độ Song Thú.
  - Khóa trần hồi máu của `healing_totem_collar` ở mức `15 HP/phút` (`1.0 HP / 4s`), không cộng dồn, và bổ sung bảng Ma trận Kiểm thử Linh Thú (`PET-TEST-01`..`06`).
- **v2.2.0 (`IMPLEMENTATION READY BASELINE` — Review P0–P2 Synchronized):**
  - Chuẩn hóa 100% thuật ngữ hiển thị từ `Pet` sang **`Linh Thú` (`Spirit Beast`)** và **`Chế Độ Song Thú` (`Dual Spirit Beast Mode`)** (`A-05`).
  - Bổ sung **Bảng Schema Thuộc tính & Lưu trữ 12 Thực thể (`Entity Attribute & Persistence Schema`)** và **Máy Trạng thái AI 9 Bước (`Entity AI State Machine`)**.
  - Bổ sung **Quy tắc Chuyển Phase Boss & Giới hạn vùng đấu (`Boss Phase Transition & Arena Leash Contract`)**, **Cơ chế Thuần hóa chi tiết (`< 25% HP`, bảo hiểm lần 3, khóa chống phá trong Multiplayer)**, **7 Lệnh điều khiển Linh Thú (`Spirit Beast Command Contract`)**, và quy tắc khôi phục chỉ số khi 1 trong 2 Linh Thú tử trận (`PET-TEST-07`, `PET-TEST-08`).


## Caustic Spider loot clarification — OAD-ONBOARDING-01

Owner-approved quantities and routing supersede unspecified quantities in the summary table: independent rolls of 1 raw_verdant (50%) and 1 caustic_mushroom_extract (35%); 1 minecraft:string (100%); total25 poison/plant EXP. One awakened eligible school receives25; with both the player chooses one; with neither a unique persistent receipt waits indefinitely. Never credit Fire or auto-awaken. Tutorial encounter first-victory-only and durable receipt rules are defined in the Decision Log; natural spiders retain their normal loot policy.

