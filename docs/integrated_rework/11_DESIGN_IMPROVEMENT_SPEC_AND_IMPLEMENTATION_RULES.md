# ARCANA WORLD — ĐẶC TẢ CẢI TIẾN TỔNG THỂ & CHỈ THỊ TRIỂN KHAI (11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES)

> **OAD-R2-02 / Remake precedence — 2026-12-15:** Last Stand chỉ là shield sau nonfatal threshold crossing. Fatal chain: **Light → Phoenix → Vanilla Totem → Death**. Mô tả cũ có Last Stand trong chuỗi chí tử đã bị thay thế. Với remake, dùng TC-05 schema221/world mới và TC-04 protocol1; schema220/alias migration cũ chỉ là reference. Authority hiện hành: `docs/DEVELOPMENT_ROADMAP.md` và SSOT chuyên ngành; không khôi phục hợp đồng Remake đã xóa. Không coi báo cáo DOC/STATIC lịch sử là runtime acceptance.

## R1A — Owner Approved, 2026-12-15

Owner đã duyệt `OAD-R1A-01`..`08` trong `DESIGN_DECISION_LOG.md`; các quyết định này supersede những đoạn cũ trái nội dung tương ứng, kể cả đoạn đang mang nhãn LOCKED. Tham chiếu catalog bằng registry ID; số thứ tự chỉ phục vụ tra cứu. Đây là phê duyệt thiết kế/phạm vi, chưa phải runtime validation.

Phoenix30%/1bùa/ICDriêng900s; collar5blocks/15HPphút/nonstack; insurance500₳ (STARTING_VALUE), atomic once; dual-beastLv100/khác vai trò/1.35x; arenaALIVE/DOWNED/DEAD/OBSERVER với1revive3.5s/35%mana/40%HP; lifesaving3nguồn/200ticks grace/ICDriêng; LastStand shield riêng theo OAD-R2-02; taming2.5s/1.5s; phát triển world mới, giữ saves/aliases. Các policy phụ chưa duyệt vẫn TBD và không được mã hóa thành mặc định ẩn. Chi tiết và phạm vi chặn xem `docs/remake/TECHNICAL_CONTRACT.md` từ repository root.

> **R1A — 2026-12-15:** Baseline đang đối soát; nhãn LOCKED/DOC_PASS/STATIC_PASS lịch sử chưa chứng minh đã hết mâu thuẫn. Sổ đối soát hiện hành nằm tại đường dẫn từ repository root: `docs/remake/R1A_RECONCILIATION.md`. Các mục WAIT_OWNER chưa được phép trở thành hằng số hoặc hành vi triển khai.
**Tên file chính thức:** `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`  
**Phiên bản tài liệu:** 2.2.0 — Consolidated Improvement & Governance Specification (`IMP-001`..`IMP-020` + `A-01`..`A-10`)  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Trạng thái Thiết kế (Design Status):** `LOCKED` (Văn bản quy tắc gốc và hợp đồng triển khai cho toàn dự án)  
**Trạng thái Thông số (Parameter Status):** `FINAL` (Trần toàn cục & Quy tắc kiến trúc) · `STARTING_VALUE` (Chỉ số khởi điểm) · `TBD` (4 mục có Decision Gate)  
**Trạng thái Triển khai (Implementation Status):** `SPEC_READY` (`DOC_VALIDATED` & `STATIC_VALIDATED` — Đã đồng bộ 100% vào các file SSOT `00`–`10`)

---

## 0. MỤC ĐÍCH, PHẠM VI VÀ CÁCH SỬ DỤNG

Tài liệu này đóng vai trò là **Văn Bản Quyết Định Thiết Kế & Luật Triển Khai Cấp Cao Nhất** của dự án Arcana World.
- **Phân định vai trò với các File `01`–`10`:** File `11` này lưu giữ **quyết định thiết kế (`IMP-001`..`IMP-020`), lý do (rationale), phạm vi tác động, cổng quyết định (`Decision Gate`), hợp đồng làm việc với AI và tiêu chí nghiệm thu**. Các bảng thông số chi tiết của từng hệ thống (68 kỹ năng, 28 vũ khí, 216 vật phẩm, 19 máy móc, 9 quần xã) được duy trì tại đúng **File SSOT chuyên ngành (`01`–`10`)** để tránh nhân bản hai phiên bản bảng thông số khác nhau.

Mục tiêu là để đội triển khai hoặc AI lập trình có thể:
1. Hiểu chính xác vấn đề gốc và lý do của từng quyết định đã khóa.
2. Biết phần nào phải giữ nguyên (`PRESERVED`), phần nào đã thay đổi (`LOCKED / REVISED`).
3. Có quy tắc cụ thể để thiết kế nội tại, vũ khí, công cụ, enchant, Linh Thú và cân bằng liên hệ giữa các hệ thống.
4. Biết cách xử lý mâu thuẫn giữa các tài liệu và quy trình thay đổi chuẩn.
5. Phân biệt rõ **Kế hoạch kiểm thử (`Test Matrix`)** với **Bằng chứng kiểm thử thực tế (`Runtime Test Result`)**.

### 0.1. Bản Đồ Tài Liệu SSOT Liên Quan

| File SSOT | Phạm vi dữ liệu độc quyền đã đồng bộ (`v2.2.0`) |
|---|---|
| [00_MASTER_INDEX.md](./00_MASTER_INDEX.md) | Từ điển thuật ngữ chuẩn (`Glossary`), Quy ước ID, Chuẩn cân bằng toàn cục và Lộ trình 8 Phase |
| [01_GAME_LORE_AND_WORLD_SETTING.md](./01_GAME_LORE_AND_WORLD_SETTING.md) | Timeline 5 thời kỳ, quy luật Mạch Nguyên, Ma trận 4 Thế lực, Danh tiếng & Quest Framework |
| [02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md](./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md) | 3 Trục tiến trình, Kinh tế Mana (`Cap -40%`, `OOC +150%`, Bão hòa `30.0s`), Combat/OOC & Cứu mạng 3 nguồn |
| [03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md](./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md) | 17 Hệ ma pháp, 68 Kỹ năng chủ động, 17 Nội tại (`Type A/B/C/D`, Stance CD `6–8s`), Phản ứng nguyên tố |
| [04_WEAPONS_TOOLS_FORGING_ENCHANTING.md](./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md) | **28 Vũ khí (10 Archetypes)**, **17 Công cụ sinh tồn**, 10 Bộ giáp, **38 Phụ gia Magitech** & `eternal_temper` |
| [05_MATERIALS_AND_ITEM_CATALOG.md](./05_MATERIALS_AND_ITEM_CATALOG.md) | 7 Quặng (`ore_ember_deep` & `ore_ember_barrens_exposed`), **216 Vật phẩm (`001`–`216`)** & Ma trận phụ thuộc 14 cột |
| [06_BLOCKS_AND_MAGITECH_MACHINES.md](./06_BLOCKS_AND_MAGITECH_MACHINES.md) | **19 Khối máy móc/chức năng**, Máy trạng thái 8 bước, **5 Mô-đun nâng cấp**, Pylon `24m/16m` & Sprinkler cục bộ |
| [07_STRUCTURES_AND_WORLDGEN.md](./07_STRUCTURES_AND_WORLDGEN.md) | 4 Cấu trúc Vanilla cải tạo, 10 Công trình Custom, Rift T1–T5 & An toàn phiên đấu `arcanaworld:rift_arena` |
| [08_ENTITIES_MOBS_AND_BEAST_TAMING.md](./08_ENTITIES_MOBS_AND_BEAST_TAMING.md) | Quái tinh anh, World Boss 3 Phase, **Linh Thú (`Spirit Beast`)**, **Chế Độ Song Thú `1.35x`** & Vòng cổ `15 HP/phút` |
| [09_PROFESSIONS_AND_SKILL_TREES.md](./09_PROFESSIONS_AND_SKILL_TREES.md) | 4 Đại nghề (`36 Perks` không cộng chỉ số chiến đấu thô), Cam kết Solo & Giao diện NPC 3-Tab |
| [10_BIOMES_CATALOG.md](./10_BIOMES_CATALOG.md) | Thuật toán Multi-Noise $\le 12\%$ (`10.8%`), 8 Quần xã dị biến Overworld & `arcanaworld:rift_arena_biome` |
| [SYSTEM_ARCHITECTURE.md](./SYSTEM_ARCHITECTURE.md) | Kiến trúc kỹ thuật Fabric 1.21.1, Package structure, Networking C2S/S2C, Persistence & Tick Budget |
| [DESIGN_DECISION_LOG.md](./DESIGN_DECISION_LOG.md) | Nhật ký truy vết quyết định `IMP-001`..`IMP-020`, `Supersedes` và Cổng quyết định `TBD-02-01`..`04` |

### 0.2. Thứ tự ưu tiên khi tài liệu mâu thuẫn

1. Các quy tắc triển khai bắt buộc (`LOCKED`) trong tài liệu này và `DESIGN_DECISION_LOG.md`.
2. Các thông số và bảng dữ liệu chi tiết trong đúng **File SSOT chuyên ngành (`01`–`10`)** của hệ thống đó.
3. Các tài liệu tổng quan (`00_MASTER_INDEX.md`, `SYSTEM_ARCHITECTURE.md`).
4. Không bao giờ lấy một phiên bản cũ hơn trong `archive_old_docs/` để ghi đè nội dung mới.

Nếu phát hiện hai file chuyên ngành mâu thuẫn mà chưa có phán quyết trong `DESIGN_DECISION_LOG.md`, **AI/kỹ sư bắt buộc dừng lại và báo cáo**, không được tự chọn một giá trị rồi âm thầm triển khai.

### 0.3. Phân loại trạng thái thông số và kiểm chứng

- **`FINAL` (`LOCKED`):** Hằng số kiến trúc, Registry ID hoặc trần toàn cục đã khóa cứng; không được tự ý thay đổi.
- **`STARTING_VALUE`:** Giá trị khởi điểm dùng để lập trình prototype và kiểm thử thực tế. AI không được tự ý nâng `STARTING_VALUE` thành `FINAL` khi chưa có kết quả `RUNTIME_VALIDATED`.
- **`TBD`:** Chưa chốt giá trị cuối cùng (`TBD-02-01`..`TBD-02-04`); bắt buộc tuân thủ Decision Gate tại Phần XIII, không được tự bịa hằng số ẩn.
- **`EXAMPLE`:** Con số chỉ dùng để minh họa cách tính toán trong ví dụ.
- **`DEPRECATED`:** Quy tắc cũ đã bị loại bỏ sau khi chuyển đổi.

---

# PHẦN I — NGUYÊN TẮC THIẾT KẾ CHUNG


## 1.1. Giữ bản sắc Vanilla-First Sandbox Survival

Arcana World mở rộng Minecraft chứ không thay thế hoàn toàn vòng lặp sinh tồn cơ bản.

- Công cụ Vanilla vẫn hữu ích và không bị mod làm mất giá trị.
- Ma pháp không được biến mọi hoạt động khai khoáng, xây dựng, nông nghiệp và khám phá thành thao tác tự động miễn phí.
- Magitech bổ sung cách chơi và khả năng tự động hóa có giới hạn.
- Vũ khí, công cụ và enchant phải tạo ra lựa chọn gameplay, không chỉ tăng chỉ số.
- Nội dung endgame không được khiến nội dung Tier thấp trở nên vô dụng.

## 1.2. Shared Power Budget — ngân sách sức mạnh dùng chung

Không hệ thống đơn lẻ nào được phép tự cung cấp sức mạnh áp đảo.

Các nguồn sức mạnh phải được đánh giá chung:
- Core Realm.
- Elemental Realm.
- School Mastery.
- Passive.
- Active Skills.
- Weapon và Armor.
- Enchant.
- Profession.
- Beast và Beast Equipment.
- Potion, Food, Consumable.
- Magitech Buff và Base Infrastructure.

Một build có thể mạnh ở một vai trò, nhưng phải có đánh đổi hoặc giới hạn tương ứng. Không được cộng tất cả bonus riêng lẻ mà không tính tổng.

## 1.3. Đa dạng không đồng nghĩa với tăng số lượng

Một vũ khí mới chỉ được xem là có giá trị khi có ít nhất một khác biệt gameplay rõ ràng:
- Nhịp đánh.
- Tầm đánh.
- Hitbox.
- Khả năng giữ khoảng cách.
- Khả năng phản đòn.
- Khả năng cơ động.
- Khả năng khống chế.
- Cách sử dụng đạn hoặc tài nguyên.
- Tương tác với phép thuật hoặc môi trường.

Không tạo nhiều món chỉ khác sát thương, tốc độ đánh hoặc nguyên tố gây thêm.

---

# PHẦN II — TÁI THIẾT KẾ 17 NỘI TẠI MA PHÁP


## 2.1. Thay đổi kiến trúc bắt buộc

### Quy tắc cũ cần loại bỏ

`DEPRECATED` — Không còn bắt buộc cả 17 hệ sử dụng `Triggered Passive`.

Các quy tắc cũ sau phải được loại bỏ hoặc sửa:
- Cả 17 nội tại đều tự động kích hoạt theo điều kiện.
- Cả 17 nội tại đều phải có Internal Cooldown.
- Mọi nội tại đều dùng mô hình tích điểm, phát nổ hoặc cấp buff.
- Mastery Utility giảm Internal Cooldown của nội tại.
- Nội tại được thiết kế như một nguồn sát thương hoặc phòng thủ phụ miễn phí.

### Kiến trúc mới

Mỗi hệ có:
- 3 kỹ năng thường.
- 1 Ultimate.
- 1 Passive theo một trong 4 kiến trúc dưới đây.

Tổng số kỹ năng chủ động vẫn là **68**. Không tự ý biến nội tại thành kỹ năng tấn công thứ năm. Không thêm phím điều khiển cho từng nội tại riêng lẻ.

| Loại | Tên | Cách hoạt động | Khi nào phù hợp |
|---|---|---|---|
| A | Always Active | Hiệu ứng nhỏ luôn có hiệu lực khi hệ đang được chọn | Bản sắc nguyên tố ổn định, tiện ích nền |
| B | Manual Activation / Stance | Người chơi chủ động chuyển trạng thái; các trạng thái có đánh đổi | Hệ có hai cách tiếp cận chiến thuật |
| C | Conditional Reaction | Phản ứng với một sự kiện có ý nghĩa; thường có cooldown | Phòng thủ, cứu nguy hoặc phản ứng chiến trường |
| D | Accumulation / Triggered | Tích lũy từ hành động có chủ đích rồi kích hoạt theo ngưỡng | Hệ dựa trên năng lượng, nhịp độ hoặc chuỗi hành động |

**Lưu ý:** Bốn loại không cần được chia đều. Phân loại phải dựa trên bản sắc của hệ, không dựa trên mục tiêu đủ số lượng.

## 2.2. Phạm vi hoạt động của nội tại

`LOCKED`:
1. Nội tại chỉ hoạt động khi hệ tương ứng là `activeSchool`, trừ khi một hiệu ứng đã kích hoạt có thời lượng và quy tắc duy trì riêng.
2. Khi đổi hệ, bộ đếm và trạng thái tích lũy của hệ cũ dừng lại hoặc được lưu theo đúng quy tắc của nội tại; không được tiếp tục tích lũy ngầm khi người chơi không sử dụng hệ đó.
3. Hiệu ứng đã kích hoạt có thể chạy hết thời lượng nếu mô tả nội tại cho phép. Không được để người chơi đổi hệ để duy trì đồng thời nhiều nội tại mạnh.
4. Một người chơi không được hưởng đồng thời nhiều nội tại cùng loại từ nhiều hệ.
5. Nội tại phải được kiểm tra ở phía Server. Client chỉ hiển thị trạng thái, VFX và phản hồi điều khiển.
6. Không dùng tick kiểm tra nặng cho từng người chơi nếu có thể xử lý theo event (damage event, skill hit event, movement state change, entity status change).
7. Mọi trạng thái tích lũy phải có giới hạn, quy tắc giảm/xóa và quy tắc khi chết, logout, đổi dimension.

## 2.3. Phân bổ kiến trúc nội tại đề xuất cho 17 hệ

Đây là phân bổ mặc định để triển khai. Không được thay loại nội tại chỉ vì một cách làm dễ code hơn. Có thể tinh chỉnh hiệu ứng cụ thể sau kiểm thử nhưng phải giữ đúng triết lý của loại.

| Hệ | Loại | Bản sắc nội tại cần thể hiện |
|---|---|---|
| Hỏa (`fire`) | A — Always Active | Các kỹ năng Hỏa gây Burn cơ bản, có giới hạn |
| Thủy (`water`) | C — Conditional Reaction | Tương tác với mục tiêu Wet hoặc môi trường nước |
| Thổ (`earth`) | C — Conditional Reaction | Tự bảo vệ khi bị tấn công trong điều kiện đứng vững |
| Phong (`wind`) | A — Always Active | Cơ động và kiểm soát khi di chuyển/ở trên không |
| Mộc (`plant`) | C — Conditional Reaction | Sinh tồn có điều kiện, không tạo vòng hồi máu vô hạn |
| Lôi (`lightning`) | D — Accumulation / Triggered | Tích điện từ hành động Lôi và giải phóng có giới hạn |
| Băng (`ice`) | C — Conditional Reaction | Phản ứng với kẻ địch tiếp cận hoặc tấn công cận chiến |
| Kim (`metal`) | B — Manual Stance | Chuyển giữa phòng thủ và xuyên phá |
| Độc (`poison`) | A — Always Active | Đòn/kỹ năng Độc áp dụng độc nhẹ có giới hạn |
| Quang (`light`) | C — Conditional Reaction | Bảo hộ một lần trước đòn chí mạng |
| Ám (`shadow`) | B — Manual Stance | Chuyển giữa ẩn mình và ám kích |
| Âm Thanh (`sound`) | B — Manual Stance | Chuyển giữa dò tìm cộng hưởng và gây nhiễu |
| Huyết (`blood`) | C — Conditional Reaction | Hiệu ứng sinh tồn khi máu thấp, không vừa hút máu vừa tăng damage mạnh |
| Trọng Lực (`gravity`) | B — Manual Stance | Chuyển giữa neo trọng lực và trạng thái nhẹ/linh hoạt |
| Không Gian (`spatial`) | A — Always Active | Tiện ích định vị/ổn định dịch chuyển nhỏ |
| Thời Gian (`chrono`) | D — Accumulation / Triggered | Tích lũy nhịp thời gian từ kỹ năng, hoàn trả một phần lợi ích có giới hạn |
| Hỗn Mang (`chaos`) | D — Accumulation / Triggered | Tích lũy hỗn mang và giải phóng hiệu ứng biến thiên trong một biên độ kiểm soát |

## 2.4. Đặc tả hành vi từng nội tại

Các con số dưới đây là `STARTING VALUE`, dùng làm baseline để lập trình và kiểm thử. Không xem đây là cân bằng cuối cùng nếu kết quả DPS, thời gian sống sót hoặc thử nghiệm multiplayer cho thấy bất hợp lý.

### 2.4.1. Hỏa — `fire_ember_affinity` — Type A

- Mọi kỹ năng Hỏa áp dụng Burn cơ bản khi trúng mục tiêu hợp lệ.
- Burn khởi điểm: `1.0 damage/s` trong `2.0s`.
- Đánh trúng lại chỉ làm mới thời gian; không cộng dồn số tầng vô hạn.
- Nếu kỹ năng đã có Burn mạnh hơn, giữ hiệu ứng mạnh hơn hoặc áp dụng quy tắc refresh có kiểm soát; không cộng hai DOT Hỏa cùng nguồn.
- Không có Heat Meter.
- Không có vụ nổ nội tại tự động.
- Không tạo thêm sát thương vòng quanh người chơi.
- Mục tiêu miễn nhiễm Hỏa không nhận Burn.

**Lý do:** Bản sắc Hỏa là thiêu đốt ổn định, không phải một nguồn damage phụ tự nổ sau mỗi chuỗi cast.

### 2.4.2. Thủy — `water_tidal_response` — Type C

- Khi kỹ năng Thủy đánh trúng mục tiêu đang có `Wet`, có thể tạo phản ứng áp lực nước.
- Hiệu ứng: đẩy lùi nhẹ hoặc giảm tốc ngắn; không đồng thời gây thêm damage lớn và hồi máu.
- Starting Value: tối đa một lần mỗi `8s`; áp dụng tối đa `4` mục tiêu.
- Không tốn Mana nếu hiệu ứng chỉ là phản ứng nhỏ.
- Không kích hoạt liên tục chỉ vì người chơi đứng dưới nước. Trạng thái dưới nước chỉ có thể tăng hiệu quả tiện ích, không được tự động tạo damage.

### 2.4.3. Thổ — `earth_stone_anchor` — Type C

- Điều kiện: người chơi đứng trên block mặt đất hợp lệ ít nhất `1.5s`, sau đó nhận sát thương từ kẻ địch.
- Hiệu ứng: giảm `12%` sát thương nhận vào trong `2.5s`, giảm nhẹ knockback.
- ICD khởi điểm: `14s`.
- Không phản damage.
- Không tạo khiên thứ hai chồng lên skill phòng thủ đang hoạt động.
- Không kích hoạt khi người chơi đang bay, rơi tự do hoặc đứng trên thực thể/khối không ổn định.

### 2.4.4. Phong — `wind_lightness` — Type A

- Giảm `15%` sát thương rơi.
- Tăng nhẹ khả năng điều khiển hướng khi đang ở trên không.
- Không cộng trực tiếp tốc độ chạy lớn.
- Không tạo dash tự động khi nhảy hoặc chạy.
- Không thay thế kỹ năng cơ động Phong.

### 2.4.5. Mộc — `plant_living_bark` — Type C

- Điều kiện: HP người chơi giảm xuống dưới `35%` tối đa.
- Tạo lớp bảo hộ nhỏ tương đương `5% Max HP`.
- ICD khởi điểm: `45s`.
- Không hồi máu trực tiếp.
- Không kích hoạt lại nếu người chơi liên tục ở dưới ngưỡng HP.
- Chỉ kích hoạt khi có sát thương mới gây ra chuyển trạng thái hoặc khi bộ bảo hộ đã hết và ICD hoàn tất.

### 2.4.6. Lôi — `lightning_voltage_reservoir` — Type D

- Kỹ năng Lôi trúng mục tiêu hợp lệ tạo điện tích.
- Điện tích tối đa: `100`.
- Kỹ năng thường tạo lượng điện tích thấp; Ultimate không được tạo đầy thanh ngay lập tức.
- Khi đạt ngưỡng, tự động phóng hồ quang nhỏ hoặc giữ trạng thái sẵn sàng giải phóng theo cơ chế đã định.
- Starting Value: hồ quang gây `4` Lightning Damage, tối đa `3` mục tiêu; thời gian khóa kích hoạt `14s`.
- Điện tích giảm dần khi không giao chiến; ví dụ `5 charge/s` sau `5s` không gây hoặc nhận sát thương.
- Không cho phép một skill cooldown ngắn tạo đầy thanh bằng cách spam.
- Không tăng charge khi đánh vào mục tiêu bất tử, dummy không hợp lệ hoặc đồng đội trong chế độ PvP không cho phép.

### 2.4.7. Băng — `ice_frost_reaction` — Type C

- Khi người chơi bị một mục tiêu cận chiến hợp lệ đánh trúng, mục tiêu đó nhận Chill ngắn.
- Starting Value: giảm `10%` tốc độ di chuyển trong `1.5s`.
- ICD khởi điểm: `8s`.
- Không đóng băng cứng mục tiêu.
- Boss chỉ nhận hiệu ứng theo quy tắc Diminishing CC của File `08`.
- Không phản damage mạnh và không tạo vòng băng diện rộng.

### 2.4.8. Kim — `metal_guard_assault` — Type B

Hai trạng thái loại trừ nhau:

- **Guard Stance:** giảm `8%` sát thương vật lý nhận vào; giảm `5%` tốc độ di chuyển.
- **Piercing Stance:** tăng `5%` hiệu quả xuyên giáp của đòn Kim/vũ khí phù hợp; không được cộng thành bonus xuyên giáp không giới hạn.
- Chuyển trạng thái bằng thao tác nội tại chung, không chiếm ô kỹ năng.
- Cooldown chuyển trạng thái khởi điểm: `6s`.
- Không cộng hai trạng thái.
- Đổi hệ hoặc chết phải đưa trạng thái về mặc định đã định nghĩa.

### 2.4.9. Độc — `poison_toxic_affinity` — Type A

- Kỹ năng Độc áp dụng Poison nhẹ.
- Starting Value: `0.5 damage/s` trong `3s`.
- Đánh lại refresh thời gian, không cộng vô hạn tầng DOT.
- Độc sinh học không áp dụng lên thực thể miễn nhiễm Độc; độc axit/ăn mòn phải là loại hiệu ứng riêng nếu game cần.
- Nội tại không tự lan độc sang mục tiêu bên cạnh.

### 2.4.10. Quang — `light_last_bastion` — Type C

- Khi người chơi sắp nhận một đòn sát thương khiến HP xuống `0` hoặc thấp hơn, ngăn đòn đó một lần.
- Để người chơi ở lại với `10% Max HP` hoặc lượng HP tối thiểu tương ứng.
- ICD khởi điểm: `900s`.
- Không hồi đầy máu.
- Không kích hoạt từ void, lệnh kill, out-of-world hoặc các nguồn tử vong được xác định là không thể cứu.
- Không kích hoạt nếu người chơi đang hưởng một hiệu ứng cứu mạng tương đương (Totem, Phoenix charm hoặc cơ chế khác).
- Server phải xử lý nguyên tử để tránh hai nguồn cứu mạng cùng kích hoạt trong một tick.

### 2.4.11. Ám — `shadow_veil_assault` — Type B

Hai trạng thái:

- **Veil:** giảm nhẹ khả năng bị quái phát hiện khi người chơi chưa tấn công; không tàng hình hoàn toàn.
- **Ambush:** đòn đánh đầu tiên từ trạng thái chưa bị phát hiện có bonus nhỏ, sau đó trở về hiệu quả bình thường.
- Chuyển trạng thái có cooldown khởi điểm `8s`.
- Đánh trúng mục tiêu hoặc nhận sát thương có thể kết thúc điều kiện Veil.
- Không cho phép giữ bonus Ambush trên mọi đòn đánh.
- Không tăng sát thương sau lưng vô hạn khi kết hợp enchant.

### 2.4.12. Âm Thanh — `sound_resonance_modes` — Type B

Hai trạng thái:

- **Echo:** tăng khả năng phát hiện mục tiêu/nguồn cộng hưởng trong phạm vi giới hạn; không hiển thị xuyên tường toàn bản đồ.
- **Disrupt:** hiệu ứng khống chế nhẹ từ kỹ năng Âm Thanh hiệu quả hơn một chút; không tăng damage trực tiếp.
- Chuyển trạng thái cooldown khởi điểm `6s`.
- Echo không được trở thành radar miễn phí ở khoảng cách quá xa.
- Disrupt vẫn tuân thủ giới hạn CC và Diminishing Returns trên Boss.

### 2.4.13. Huyết — `blood_sanguine_instinct` — Type C

- Điều kiện: HP người chơi dưới `30%`.
- Đòn đánh hợp lệ kế tiếp có thể hồi một lượng HP nhỏ.
- Starting Value: hồi `2 HP`, ICD `20s`.
- Không tăng damage của đòn đó.
- Không hồi từ đánh đồng đội, dummy, entity bất tử hoặc nguồn farm không hợp lệ.
- Không cộng dồn với Spell Vamp để tạo vòng hồi máu vô hạn.

### 2.4.14. Trọng Lực — `gravity_polarity` — Type B

Hai trạng thái:

- **Anchor:** giảm knockback và cải thiện khả năng giữ vị trí; giảm nhẹ tốc độ di chuyển.
- **Orbit:** tăng nhẹ độ linh hoạt khi di chuyển/nhảy; không tăng damage.
- Chuyển trạng thái cooldown khởi điểm `7s`.
- Không tạo hút quái tự động.
- Không tăng sát thương dựa trên số lượng kẻ địch đứng gần.

### 2.4.15. Không Gian — `spatial_stability` — Type A

- Giảm nhẹ chi phí hoặc độ trễ của tương tác dịch chuyển thuộc hệ Không Gian theo một giới hạn nhỏ.
- Starting Value đề xuất: giảm `5%` Mana Cost cho kỹ năng dịch chuyển Không Gian, nhưng vẫn phải chịu Global Mana Cost Reduction Cap.
- Không tự né đòn.
- Không giảm cooldown toàn cục.
- Không tăng tầm đánh vật lý.

### 2.4.16. Thời Gian — `chrono_temporal_rhythm` — Type D

- Mỗi lần sử dụng kỹ năng Thời Gian hợp lệ tạo Temporal Charge.
- Tối đa `3` charge.
- Khi đạt ngưỡng, hoàn trả một phần cooldown cho kỹ năng thường kế tiếp hoặc giảm một lượng nhỏ thời gian hồi đang chạy.
- Starting Value: giảm tối đa `10%` cooldown của một kỹ năng thường, giới hạn hoàn trả `2s`.
- Không giảm cooldown Ultimate.
- Không giảm cooldown nội tại.
- Không thể tích charge bằng cách spam kỹ năng vào dummy hoặc mục tiêu không hợp lệ.
- Charge mất dần khi không giao chiến hoặc khi đổi hệ theo quy tắc thống nhất.

### 2.4.17. Hỗn Mang — `chaos_entropy_cycle` — Type D

- Kỹ năng Hỗn Mang trúng mục tiêu hợp lệ tạo Entropy.
- Tối đa `3` tầng.
- Khi đạt đủ tầng, kích hoạt một hiệu ứng phụ nhỏ được chọn trong tập hiệu ứng có kiểm soát (ví dụ: một lần đẩy nhẹ, một vụ nổ nhỏ hoặc một lớp bảo hộ ngắn).
- Mỗi lần kích hoạt chỉ chọn **một** hiệu ứng; không đồng thời gây damage, hồi máu và giảm damage.
- Các kết quả phải có ngân sách sức mạnh gần tương đương.
- Không có kết quả ngẫu nhiên gây tử vong tức thì hoặc vượt trần damage.
- ICD khởi điểm `16s`.
- Tầng Entropy giảm dần khi rời giao tranh.

## 2.5. Quy tắc chung cho Manual Stance

- Tất cả Manual Stance dùng cùng một cơ chế điều khiển nội tại, có thể cấu hình trong Controls.
- Không mặc định hard-code phím `V` nếu phím đó xung đột với điều khiển khác.
- Chuyển stance không được thực hiện khi đang chết, đang ở trạng thái bị khóa điều khiển hoặc đang chuyển dimension.
- Không thể đổi stance liên tục để kích hoạt cả hai hiệu ứng trong cùng một khoảng thời gian.
- Stance hiện tại phải được đồng bộ Server -> Client.
- UI phải hiển thị tên stance, hiệu ứng chính và thời gian còn lại trước khi đổi trạng thái.

## 2.6. Passive Power Budget

Không cân bằng nội tại chỉ bằng damage. Mỗi nội tại phải được đánh giá theo bảy tiêu chí:

| Tiêu chí | Câu hỏi đánh giá |
|---|---|
| Offensive Value | Tạo thêm bao nhiêu damage/DPS hoặc khả năng kết liễu? |
| Defensive Value | Giảm bao nhiêu sát thương hoặc tăng thời gian sống sót? |
| Utility Value | Hỗ trợ di chuyển, phát hiện, tương tác môi trường đến mức nào? |
| Control Value | Làm chậm, đẩy lùi, ngắt chiêu hoặc khống chế bao nhiêu mục tiêu? |
| Uptime | Có thể hoạt động bao nhiêu phần trăm thời gian? |
| Activation Cost | Có tốn Mana, cooldown, charge, điều kiện hoặc rủi ro không? |
| Reliability | Trong gameplay bình thường, xác suất kích hoạt thực tế cao đến đâu? |

### Nguyên tắc bắt buộc

1. Always Active có uptime cao nên hiệu ứng nền phải nhỏ.
2. Manual Stance phải có đánh đổi thực tế giữa các trạng thái.
3. Conditional Reaction có giá trị lớn phải có điều kiện hiếm hoặc cooldown dài.
4. Accumulation phải yêu cầu hành động có chủ đích, có cap, decay và chống farm.
5. Một nội tại không được đồng thời có damage lớn, hồi máu mạnh và giảm damage mạnh.
6. Nội tại không được vượt qua vai trò của một active skill.
7. Nội tại không được trở thành nguồn tài nguyên hoặc sát thương có thể farm bằng dummy.

## 2.7. Mastery sau khi bỏ Internal Cooldown Reduction

`LOCKED` — Xóa perk giảm `15% Internal Cooldown` của nội tại.

Thay bằng các hướng chuyên môn hóa không làm tăng tần suất proc:
- **Offensive:** cải thiện một thuộc tính phụ của kỹ năng, không cộng damage toàn cục vô hạn.
- **Mana Efficiency:** giảm chi phí Mana theo giới hạn chung.
- **Control:** cải thiện độ ổn định, độ chính xác hoặc thời lượng khống chế trong giới hạn.
- **Utility:** tăng hiệu quả tiện ích, độ chính xác điều kiện, phạm vi phát hiện hoặc giảm chi phí stance ở mức nhỏ.

Không nhánh nào được giảm ICD của Quang, Huyết, Light Last Bastion hoặc các nội tại cứu mạng.

---

# PHẦN III — CÂN BẰNG MASTERy, TIER VÀ MANA


## 3.1. Không dùng Tier làm hệ số damage mặc định

Tài liệu 03 hiện có hệ số Tier `1.00x`, `1.60x`, `2.60x`, `3.80x`. Cách nhân này có nguy cơ khiến hệ Tier cao mạnh hơn mặc định, bất kể chất lượng kỹ năng.

`LOCKED`:
- Tier thể hiện độ hiếm, độ phức tạp, yêu cầu thức tỉnh và quyền tiếp cận nội dung.
- Tier không tự động nhân damage của mọi kỹ năng.
- Các kỹ năng phải được cân bằng theo role, cast time, Mana Cost, cooldown, hitbox, target limit, uptime và counterplay.
- Hệ Tier thấp vẫn phải có giá trị ở endgame nhờ vai trò, utility, tương khắc hoặc cách build.

### Công thức damage mục tiêu

Không sử dụng Tier Multiplier như một multiplier mặc định:

`FinalDamage = BaseDamage × (1 + MasteryDamageBonus) × AllowedModifiers`

Trong đó:
- `MasteryDamageBonus` tối đa theo giới hạn Mastery hiện hành.
- `AllowedModifiers` là các bonus đã qua kiểm tra stacking và Global Combat Caps.
- Mỗi modifier phải được phân loại: additive, multiplicative hoặc override.
- Không nhân cùng một bonus hai lần từ `Effective Base Damage` và `Tier Multiplier`.

### Việc phải làm với danh mục 68 kỹ năng

Với từng kỹ năng:
1. Kiểm tra Base Damage gốc.
2. Kiểm tra Damage theo giây (DPS) nếu là DOT hoặc vùng tồn tại.
3. Tính damage kỳ vọng theo một cửa sổ 10s và 30s.
4. Tính damage trên một Mana.
5. Tính số mục tiêu tối đa.
6. Tính thời gian khống chế thực tế.
7. Tính độ an toàn khi cast.
8. So sánh với kỹ năng cùng role ở các hệ khác.

Không giảm đồng loạt damage theo một tỷ lệ. Cân bằng theo role và dữ liệu kiểm thử.

## 3.2. Mastery không được làm nội tại spam hơn

- Không giảm Internal Cooldown.
- Không cho phép tăng charge generation vô hạn.
- Không tăng số lần cứu mạng.
- Không kéo dài vô hạn hiệu ứng nội tại.
- Không cho phép perk làm một stance có cả ưu điểm của stance còn lại.

## 3.3. Global Mana Rules

Các nguồn giảm Mana Cost hiện diện ở nhiều file: Mastery, máy móc, buff căn cứ, vật phẩm và enchant.

`STARTING VALUE` để thống nhất:
- Tổng Mana Cost Reduction toàn cục tối đa: `40%`.
- Các bonus giảm Mana Cost được cộng theo một quy tắc thống nhất, không nhân chồng liên tục.
- Không có cách nào vượt cap bằng cách đặt nhiều máy giống nhau.
- Các buff có cùng nguồn hoặc cùng loại không cộng dồn; chỉ lấy giá trị tốt nhất hoặc refresh thời lượng.
- Cost sau giảm không được thấp hơn chi phí tối thiểu của kỹ năng, trừ khi kỹ năng được thiết kế rõ là miễn phí.

### Mana Regen

- Phân biệt Out-of-Combat Regen và In-Combat Regen.
- Bonus regen từ Pylon, Meditation Mat, Incense và các nguồn khác phải đi qua một bộ tính tổng duy nhất.
- Starting Value: tổng bonus Out-of-Combat Regen từ các nguồn tăng cường bị giới hạn ở `+150%` so với baseline.
- Không cho phép nhiều Pylon/Meditation Mat cộng dồn vô hạn.
- Combat Regen không được nhận toàn bộ bonus căn cứ nếu người chơi đang giao chiến.
- Có Regen Delay sau khi sử dụng kỹ năng theo quy tắc File `02`.
- Server là nơi quyết định Mana thực tế.

## 3.4. Consumable Mana

- `instant_mana_capsule` đang có hiệu quả hồi `60 Mana` và cooldown `6s`.
- Không được phép biến vật phẩm này thành nguồn Mana vô hạn trong combat.
- Dùng chung một nhóm cooldown với các consumable hồi Mana tương đương hoặc áp dụng giới hạn hồi Mana theo cửa sổ thời gian.
- Không cho phép macro spam item để bỏ qua Mana economy.
- Phải kiểm tra số lượng vật phẩm bị tiêu thụ đúng một lần ở Server.

---

# PHẦN IV — TÁI CẤU TRÚC VŨ KHÍ CHIẾN ĐẤU


## 4.1. Sửa mâu thuẫn số lượng

File 04 có phần tiêu đề/kiến trúc ghi `16 weapons`, trong khi bảng hiện tại có `19` vũ khí.

`LOCKED`:
- Giữ lại 19 vũ khí đang có nếu không có lỗi chức năng nghiêm trọng.
- Sửa số lượng trong tiêu đề, mục lục, sơ đồ, tổng kết và các file tham chiếu thành số thực tế.
- Không xóa hoặc đổi ID cũ chỉ để khớp con số 16.
- Các vũ khí bổ sung phải có ID duy nhất, không tái sử dụng ID cũ.

## 4.2. Archetype bắt buộc

Mỗi vũ khí phải được gắn một archetype chính và tối đa một archetype phụ.

| Archetype | Vai trò | Điểm mạnh | Đánh đổi |
|---|---|---|---|
| Fast Combo | Tấn công nhanh, nối combo | DPS ổn định khi áp sát | Tầm ngắn, yếu khi bị ngắt |
| Heavy Impact | Đòn nặng, phá giáp | Burst và stagger cao | Chậm, dễ bị né |
| Reach & Zoning | Giữ khoảng cách | Tầm đánh và kiểm soát đường tiến | Khó xử lý mục tiêu áp sát |
| Ranged Precision | Bắn chính xác | Tầm xa, đánh điểm yếu | Cần ngắm và tài nguyên |
| Ranged Burst | Bắn nhiều viên/diện rộng | Áp lực lên nhóm mục tiêu | Reload và hao đạn |
| Defensive Counter | Đỡ, phản đòn | Sinh tồn và trừng phạt đối thủ | Phụ thuộc thời điểm |
| Mobility | Đánh kết hợp di chuyển | Cơ động | Damage hoặc phòng thủ thấp hơn |
| Crowd Control | Khống chế đám đông | Giữ nhóm quái | Damage đơn mục tiêu thấp |
| Utility / Capture | Bắt giữ, kéo, tương tác | Hỗ trợ sinh tồn/linh thú | Không phải lựa chọn DPS chính |
| Spell Catalyst | Hỗ trợ phép | Thay đổi cách dùng Mana/skill | Không được trở thành hệ phép thứ hai |

## 4.3. Danh sách mở rộng đề xuất

Giữ 19 vũ khí hiện tại và bổ sung các loại sau nếu không trùng chức năng với vũ khí đã có:

| Vũ khí | ID đề xuất | Archetype | Cơ chế bắt buộc |
|---|---|---|---|
| Thương | `arcana_spear` | Reach & Zoning | Đâm xa, giữ khoảng cách, bonus chống mục tiêu đang lao tới |
| Kích | `arcana_halberd` | Reach & Heavy Impact | Đòn quét cung rộng, chậm hơn thương, có khả năng phá giáp |
| Song Đao | `dual_daggers` | Fast Combo / Mobility | Combo nhiều nhịp, sát thương mỗi hit thấp, có finisher |
| Quyền Giáp | `impact_gauntlets` | Heavy Impact / Counter | Đòn cận chiến, đẩy lùi hoặc phá giáp, không có tầm đánh dài |
| Nỏ | `arcana_crossbow` | Ranged Precision | Nạp từng phát, damage cao, tốc độ bắn thấp |
| Nỏ Liên Thanh | `repeater_crossbow` | Ranged Burst | Bắn liên tục, cần nạp lại và quản lý đạn |
| Súng Arcane | `arcane_rifle` | Ranged Precision | Đạn năng lượng, độ chính xác cao, có giới hạn nhiệt/năng lượng |
| Pháp Khí Tập Trung | `arcane_focus` | Spell Catalyst | Thay đổi một thuộc tính phép theo hướng chuyên môn, không cộng damage toàn cục lớn |
| Súng Tán Xạ (tùy chọn) | `arcane_scattergun` | Ranged Burst | Nhiều projectile, mạnh gần, yếu xa, reload rõ ràng |

Nếu một món trong danh sách đã có chức năng tương đương, không tạo bản sao. Chọn một món làm đại diện archetype và ghi rõ lý do loại món còn lại.

## 4.4. Đặc tả tối thiểu cho mỗi vũ khí

Không được thêm vũ khí chỉ với tên và damage. Mỗi vũ khí phải có:
- Item ID.
- Display Name.
- Tier và vật liệu chế tạo.
- Archetype chính/phụ.
- Base Damage.
- Attack Speed hoặc Attack Interval.
- Reach.
- Hitbox / phạm vi quét.
- Knockback.
- Combo / charge / reload / parry nếu có.
- Tài nguyên tiêu hao (nếu có).
- Cooldown của kỹ năng riêng (nếu có).
- Durability và sửa chữa.
- Enchant Compatibility.
- Ưu điểm.
- Nhược điểm.
- Counterplay.
- Công thức chế tạo và nguồn nguyên liệu.
- Cách tương tác với Magic School.
- Quy tắc PvP và Multiplayer.

### Quy tắc kỹ năng riêng của vũ khí

- Không để mọi vũ khí có cùng mô hình `Shift + Right Click` với một projectile.
- Cơ chế riêng phải gắn với archetype.
- Kỹ năng vũ khí không được thay thế 4 active skill của Magic School.
- Không cho phép vũ khí kích hoạt kỹ năng riêng liên tục mà không có chi phí/cooldown.
- Mọi đòn đánh và projectile phải được xác thực Server.

## 4.5. Không để vũ khí thay thế ma pháp

- Weapon cung cấp phương thức chiến đấu vật lý hoặc magitech.
- Magic School cung cấp năng lực nguyên tố và kỹ năng đặc trưng.
- Spell Catalyst chỉ điều chỉnh một khía cạnh của cast, ví dụ độ ổn định, chi phí hoặc hitbox trong giới hạn.
- Không tạo catalyst cho phép người chơi sử dụng toàn bộ kỹ năng của một hệ chưa thức tỉnh.
- Không cho phép cùng một modifier tăng damage cả weapon và magic nếu không có giới hạn stacking.

---

# PHẦN V — MỞ RỘNG CÔNG CỤ SINH TỒN


## 5.1. Nguyên tắc

Công cụ mod phải giải quyết một nhu cầu rõ ràng, nhưng không xóa bỏ giá trị của công cụ Vanilla.

- Công cụ diện rộng phải có giới hạn block, durability, cooldown hoặc chi phí.
- Không tự động khai thác cả vùng lớn mà không có giới hạn.
- Không thay đổi gamerule hoặc `randomTickSpeed` toàn thế giới.
- Mọi hành động phá/đặt block phải kiểm tra quyền sở hữu, claim, protection và server rule.
- Phải xử lý an toàn với block entity, container, redstone và block không thể phá.

## 5.2. Công cụ bổ sung

| Công cụ | ID đề xuất | Công dụng | Giới hạn bắt buộc |
|---|---|---|---|
| Bộ Tách Quặng | `ore_extractor` | Tách/thu hồi quặng theo cơ chế riêng | Không tự đào cả vein vô hạn; tốn durability |
| Máy Quét Cộng Hưởng | `resonance_scanner` | Phát hiện mạch khoáng/dị thường gần đó | Có phạm vi, cooldown hoặc năng lượng |
| Trượng Xây Dựng | `construction_wand` | Đặt block theo hàng hoặc mặt phẳng | Có giới hạn số block mỗi lần và kiểm tra quyền |
| Máy Tạo Địa Hình | `terrain_shaper` | Tạo bậc hoặc san phẳng khu vực nhỏ | Không tác động block bảo vệ/claim khác |
| Liềm Thu Hoạch | `botanical_harvester` | Thu hoạch cây trồng trong vùng | Chỉ thu cây trưởng thành, hao durability |
| Bộ Điều Khiển Tưới | `irrigation_controller` | Điều phối tưới trong nông trại | Không tự tăng tốc cây vượt giới hạn |
| Máy Dò Rift | `rift_detector` | Phát hiện Rift/điểm dị thường | Phạm vi và cooldown rõ ràng |
| Dụng Cụ Khống Chế Linh Thú | `beast_restraint_tool` | Hỗ trợ bắt/giữ linh thú | Phải tuân thủ điều kiện HP và thời gian bắt |

## 5.3. Quy tắc công cụ diện rộng

Mỗi lần sử dụng phải có:
- Số block tối đa.
- Phạm vi hình học rõ ràng.
- Kiểm tra block có thể tác động.
- Kiểm tra quyền người chơi.
- Chi phí durability hoặc tài nguyên.
- Hủy thao tác nếu không có quyền hoặc chunk không sẵn sàng.
- Không tải chunk mới chỉ để hoàn thành thao tác.
- Không gây lag bằng cách xử lý hàng nghìn block trong một tick.

---

# PHẦN VI — HỆ THỐNG ENCHANT VÀ BUILD DIVERSITY


## 6.1. Mục tiêu

Enchant phải tạo ra nhiều hướng build, không chỉ là các phụ gia cộng damage, tốc độ đánh hoặc giáp.

Mỗi enchant phải trả lời:
- Trang bị nào có thể dùng?
- Build nào được hưởng lợi?
- Hiệu ứng có điều kiện hay luôn hoạt động?
- Có tương tác với enchant khác không?
- Có giới hạn stacking không?
- Có ảnh hưởng PvP/Boss không?
- Nguồn chế tạo và chi phí nâng cấp là gì?

## 6.2. Giữ Vanilla Enchanting và bổ sung Magitech Infusion

`LOCKED` — Dùng mô hình Hybrid:

1. Bàn Enchanting Vanilla tiếp tục hoạt động với các enchant Minecraft thông thường.
2. Magitech Infusion cung cấp enchant độc quyền của Arcana World.
3. Một số enchant cao cấp chỉ có thể khảm/nâng cấp qua máy hoặc đe rèn.
4. Không xóa enchant Vanilla khỏi loot, trade hoặc gameplay hiện có.
5. Phải kiểm tra compatibility giữa enchant Vanilla và Arcana Enchant.
6. Không cho phép hai hệ thống cùng áp dụng một hiệu ứng hai lần.

## 6.3. Bảy nhóm enchant

### A. Offensive

| Enchant | Hiệu ứng thiết kế | Giới hạn |
|---|---|---|
| Arcane Sharpness | Tăng damage vật lý ở mức nhỏ | Không cộng vô hạn với các enchant damage khác |
| Armor Breaker | Tăng hiệu quả xuyên giáp | Theo Armor Pen Cap |
| Executioner | Tăng damage lên mục tiêu dưới ngưỡng HP | Không áp dụng damage bonus lên toàn bộ trận đấu |
| Critical Focus | Tăng hiệu quả critical | Có giới hạn crit chance/crit multiplier |
| Combo Resonance | Tăng nhẹ hiệu quả sau combo hợp lệ | Combo reset khi ngắt nhịp |

### B. Elemental

| Enchant | Hiệu ứng thiết kế | Giới hạn |
|---|---|---|
| Ignis Infusion | Tăng hiệu quả Hỏa | Không tạo Burn stack vô hạn |
| Tidal Infusion | Tăng hiệu quả Thủy | Không tự tạo Wet liên tục |
| Terran Infusion | Tăng hiệu quả Thổ | Không tăng phòng thủ toàn cục |
| Gale Infusion | Tăng hiệu quả Phong | Không tạo tốc độ di chuyển vượt cap |
| Storm Infusion | Tăng hiệu quả Lôi | Không tăng charge generation vô hạn |
| Cryo Infusion | Tăng hiệu quả Băng | Không bỏ qua Boss CC resistance |
| Umbral Infusion | Tăng hiệu quả Ám | Không tạo tàng hình hoàn toàn |
| Radiant Infusion | Tăng hiệu quả Quang | Không giảm cooldown cứu mạng |

Có thể bổ sung nguyên tố khác khi xác định được hệ tương ứng trong danh mục. Không bắt buộc mọi enchant nguyên tố đều phải xuất hiện ở mọi Tier.

### C. Defensive

| Enchant | Hiệu ứng thiết kế | Giới hạn |
|---|---|---|
| Bulwark | Tăng giáp/giảm damage nhỏ | Theo Resistance Cap |
| Blast Dampener | Giảm damage nổ | Không miễn nhiễm nổ |
| Elemental Ward | Kháng một loại nguyên tố | Có lựa chọn nguyên tố, không kháng tất cả |
| Impact Absorption | Giảm damage từ đòn nặng | Có cooldown hoặc giới hạn theo hit |
| Last Stand | Shield sau HP crossing >=20% xuống <20%, vẫn sống | OAD-R2-02: 15%MaxHP/4s/ICD180s, không cứu chí tử, không refresh trong ICD |

### D. Mobility

| Enchant | Hiệu ứng thiết kế | Giới hạn |
|---|---|---|
| Swiftslash | Cải thiện tốc độ đánh có điều kiện | Theo Attack Speed Cap |
| Windstep | Tăng nhẹ tốc độ di chuyển | Không cộng vô hạn với potion/perk |
| Featherfall | Giảm sát thương rơi | Không nhất thiết miễn nhiễm rơi |
| Phase Grip | Cải thiện di chuyển trên địa hình khó | Không xuyên block |
| Momentum | Tăng hiệu quả sau khi di chuyển liên tục | Reset khi đứng yên/bị khống chế |

### E. Utility

| Enchant | Hiệu ứng thiết kế | Giới hạn |
|---|---|---|
| Magnetic Pull | Hút vật phẩm gần người chơi | Bán kính nhỏ, không hút qua vùng cấm |
| Auto Smelting | Tự nung một số drop phù hợp | Không nhân đôi sản lượng |
| Ore Sense | Phát hiện quặng | Có phạm vi/cooldown, không xuyên mọi lớp bảo vệ |
| Durability Preservation | Giảm hao durability | Có cap, không tương đương Unbreakable |
| Harvesting | Tăng hiệu quả thu hoạch | Không thu hoạch cây chưa trưởng thành |

### F. Ranged & Projectile

| Enchant | Hiệu ứng thiết kế | Giới hạn |
|---|---|---|
| Piercing | Projectile xuyên thêm mục tiêu | Có số mục tiêu tối đa |
| Ballistic Stability | Ổn định đường đạn | Không biến projectile thành auto-hit |
| Quick Reload | Giảm thời gian nạp | Có mức giảm tối đa |
| Ricochet | Projectile bật sang mục tiêu khác | Giới hạn số lần bật |
| Explosive Payload | Tạo vụ nổ nhỏ khi trúng | Có bán kính, damage và cooldown; không phá công trình mặc định |

### G. Specialized

| Enchant | Hiệu ứng thiết kế | Giới hạn |
|---|---|---|
| Mana Efficiency | Giảm Mana Cost của phép được hỗ trợ | Theo Global Mana Cost Reduction Cap |
| Mana Conduit | Hồi Mana nhỏ theo điều kiện | Có ICD và giới hạn hồi mỗi phút |
| Rift Hunter | Tăng hiệu quả với sinh vật Rift | Không tăng damage với mọi entity |
| Beast Tamer | Hỗ trợ bắt/huấn luyện linh thú | Không bỏ qua điều kiện thuần hóa |
| Magitech Affinity | Tăng hiệu suất tương tác máy | Không tăng công suất máy vô hạn |

## 6.4. Compatibility Matrix

Mỗi enchant phải khai báo danh sách loại trang bị được phép sử dụng.

| Nhóm enchant | Weapon | Armor | Tool | Catalyst | Ranged |
|---|---:|---:|---:|---:|---:|
| Offensive | Có | Không | Không | Có giới hạn | Có giới hạn |
| Elemental | Có | Có giới hạn | Có giới hạn | Có | Có |
| Defensive | Không | Có | Không | Có giới hạn | Không |
| Mobility | Có giới hạn | Có | Có giới hạn | Có giới hạn | Không |
| Utility | Không | Có giới hạn | Có | Có | Có giới hạn |
| Ranged | Không | Không | Không | Không | Có |
| Specialized | Có giới hạn | Có giới hạn | Có | Có | Có giới hạn |

Bảng trên là ma trận nhóm. Mỗi enchant cụ thể phải có whitelist item category và blacklist cụ thể.

## 6.5. Mutually Exclusive và Stacking

Bắt buộc có:
- Enchant Compatibility.
- Mutually Exclusive Enchantments.
- Enchant Tier.
- Enchant Slot Cost.
- Enchant Level.
- Upgrade Cost.
- Removal Cost.
- Global Stacking Cap.

Quy tắc:
1. Hai enchant có cùng mục đích tăng một chỉ số không được cộng vô hạn.
2. Hai hiệu ứng cứu mạng không được kích hoạt nối tiếp để tạo nhiều mạng sống.
3. Mana Efficiency từ enchant, Mastery và máy móc cùng chịu một cap.
4. Attack Speed, Armor Pen, Resistance, CDR và Move Speed đều phải qua Global Caps.
5. Enchant không được làm vô hiệu hóa durability hoặc repair loop.
6. Enchant có hiệu ứng mạnh phải tiêu tốn slot hoặc có điều kiện kích hoạt.

## 6.6. Xử lý `Unbreakable`

Không dùng `Unbreakable` theo nghĩa trang bị không bao giờ mất durability.

Phương án mặc định:
- Đổi tên/thiết kế thành **Durability Preservation** hoặc **Eternal Temper**.
- Giảm hao mòn theo phần trăm có giới hạn.
- Không bảo vệ item khỏi mọi nguồn hao mòn.
- Không vô hiệu hóa sửa chữa, rèn lại hoặc nâng cấp.
- Nếu vẫn giữ tên `Unbreakable` vì lore, hiệu ứng kỹ thuật phải là giảm hao mòn rất mạnh nhưng không bằng 100%.

Không được khiến `synthetic_dragon_leather` từ boss trở thành vật liệu bắt buộc để có trang bị dùng được ở endgame. Enchant này phải là lựa chọn cao cấp, không phải điều kiện bắt buộc.

---

# PHẦN VII — VẬT LIỆU, MÁY MÓC VÀ KINH TẾ


## 7.1. Item Dependency Matrix

File 05 có danh mục lớn vật phẩm. Cần lập bảng phụ thuộc đầy đủ với các cột:

- Item ID.
- Display Name.
- Tier.
- Category.
- Source (mob, boss, biome, structure, machine, crafting).
- Recipe.
- Machine Required.
- Output Uses.
- Progression Stage.
- Rarity / Drop Chance.
- Stack Size.
- Tradeability.
- Whether Renewable.
- Whether Required for Progression.

### Kiểm tra bắt buộc

1. Vật phẩm có recipe nhưng không có nguồn nguyên liệu.
2. Vật phẩm có nguồn drop nhưng không có công dụng.
3. Vật phẩm được recipe tham chiếu nhưng ID không tồn tại.
4. Recipe tạo vòng lặp nguyên liệu.
5. Boss drop vật liệu nhưng không có hệ thống sử dụng.
6. Vật phẩm progression bị farm quá dễ.
7. Item ID bị trùng hoặc số thứ tự bị lệch.
8. Consumable có hiệu quả quá cao so với cooldown.

## 7.2. Máy Pylon và regen Mana

`mana_pylon_node` đang vừa cung cấp năng lượng máy vừa tăng Out-of-Combat Mana Regen.

- Tách rõ Machine Power Radius và Player Buff Radius.
- Không cho nhiều Pylon cộng dồn vô hạn.
- Chỉ áp dụng buff khi người chơi thực sự ở trong phạm vi và không giao chiến.
- Không cho chunk loading miễn phí.
- Khi mất nguồn điện hoặc chunk unload, máy phải dừng an toàn.
- Server là nguồn xác thực năng lượng.

## 7.3. Meditation Mat và Incense

- Meditation Mat tăng hiệu quả hồi Mana ngoài giao tranh.
- Incense là buff thời hạn.
- Không nhân bonus theo số lượng mat/incense.
- Tuân thủ Anti-AFK và Diminishing Returns trong File 02.
- Không cho phép ngồi thiền khi đang giao chiến để hưởng toàn bộ bonus Out-of-Combat.

## 7.4. Gathering Qi Beacon

- Giảm Mana Cost cho hoạt động luyện tập tại căn cứ.
- Không áp dụng cho combat skill ngoài điều kiện được chỉ định.
- Chịu Global Mana Cost Reduction Cap.
- Không cộng dồn với nhiều Beacon.

## 7.5. Sprinkler và nông nghiệp

`magitech_sprinkler` hiện mô tả tác động tương đương `+100% random tick growth` trong vùng 9×9.

Không thay đổi `randomTickSpeed` toàn thế giới.

Triển khai bằng local crop-growth logic:
- Chỉ xử lý block crop hợp lệ trong vùng.
- Có giới hạn số crop xử lý mỗi chu kỳ.
- Có cooldown nội bộ.
- Không tăng tốc cây đã trưởng thành.
- Không tạo vòng lặp block update.
- Không cộng dồn vô hạn khi đặt nhiều sprinkler.
- Tôn trọng chunk loaded và server performance.

## 7.6. Machine Upgrade Modules

Có thể chuẩn hóa module theo năm nhóm:
- Speed.
- Efficiency.
- Capacity.
- Cooling.
- Automation.

Mỗi máy có số slot module giới hạn. Module phải có đánh đổi:
- Speed tăng năng lượng tiêu thụ hoặc nhiệt.
- Efficiency giảm tiêu thụ nhưng không tăng output vô hạn.
- Capacity tăng buffer, không tăng throughput mặc định.
- Cooling giảm nguy cơ quá nhiệt, không miễn phí mọi giới hạn.
- Automation không được bỏ qua input/output validation.

## 7.7. Machine Acceptance Criteria

- Máy không tiêu thụ năng lượng khi không chạy.
- Mất điện không làm mất item đang xử lý.
- Chunk unload không nhân đôi output.
- Hopper/Redstone không tạo vòng lặp item duplication.
- Không xử lý nhiều recipe trong một tick vượt giới hạn.
- Có server-side validation cho input, output, power và progress.
- Có giới hạn xử lý để tránh lag khi nhiều máy chạy đồng thời.

---

# PHẦN VIII — LINH THÚ (`SPIRIT BEAST`) VÀ NGHỀ NGHIỆP


> **Quy tắc chuẩn hóa thuật ngữ (`A-05`):** Toàn bộ tài liệu và giao diện người dùng sử dụng thống nhất thuật ngữ **`Linh Thú` (`Spirit Beast`)** và **`Chế Độ Song Thú` (`Dual Spirit Beast Mode`)**, không sử dụng từ `Pet` trong tiêu đề người dùng (chỉ giữ tiền tố mã kiểm thử `PET-TEST-*` để tương thích tham chiếu).

## 8.1. Linh Thú: tách ba nguồn tăng trưởng

Phải phân biệt:

1. **Evolution (Tiến hóa):** thay đổi cấp tiến hóa (Lv 50), mở khóa hình thái 3D, mở khóa 1 kỹ năng chủ động và chỉ tăng nền vừa phải (`+20% Max HP`, `+15% Base Damage`).
2. **Profession (Nghề nghiệp `Rift Stalker`):** nâng chất lượng chăm sóc, huấn luyện, điều khiển (`+50%` tầm còi gọi), giảm `-30%` thời gian hồi sinh (`120s -> 84s`) và tiện ích thuần hóa (`1.5s`). Tuyệt đối không cộng `% HP` hay `% Damage`.
3. **Equipment (Trang bị Linh Thú — 2 khe):** tạo build chuyên biệt (Tank, DPS, Support, Utility) trong trần toàn cục (`+45% Bonus HP`, `+35% Bonus Dmg`, `14 Armor`).

Không để cả ba nguồn cùng cộng một lượng lớn HP/Damage.

## 8.2. Ngân Sách Sức Mạnh Linh Thú (`Spirit Beast Power Budget`)

Ở bản cũ, File 08 từng có:
- Evolution ở Level 50: `+50% Max HP`, `+35% Damage`.
- Rift Stalker có perk tăng `+20% HP`, `+15% Damage`.
- Gear có thêm Armor, damage, threat và healing.
- Rift Stalker cấp cao có thể gọi 2 Linh Thú ở mức 100% sức mạnh.

Đây là các bonus cộng dồn quá mạnh đã bị thay thế (`DEPRECATED`).

`LOCKED`:
- Evolution ưu tiên mở khóa ability, tăng trưởng nền (`+20% HP / +15% Dmg`) và thay đổi hành vi.
- Profession ưu tiên chăm sóc, command, huấn luyện, giảm downtime và utility.
- Gear quyết định build (tank, DPS, support, utility).
- Giới hạn tổng bonus HP/Damage từ gear/profession/evolution.
- Khi được gọi 2 Linh Thú, tổng ngân sách chiến đấu của cả hai không được gấp đôi một Linh Thú endgame.

### Chế Độ Song Thú (`Dual Spirit Beast Mode` — Ngân Sách Chung `1.35x`)

Khi Đại Sư `Rift Stalker` (Lv 100, OAD-R1A) triệu hồi đồng thời **2 Linh Thú**:
- Mỗi Linh Thú bắt buộc thuộc **2 vai trò chiến thuật khác nhau** (`TANK_VANGUARD`, `MELEE_STRIKER`, `RANGED_SUPPORT`).
- Tổng ngân sách sức mạnh chiến đấu của cả hai được khóa ở **`1.35x`** so với 1 Linh Thú đơn lẻ (tức mỗi Linh Thú hoạt động ở mức **`67.5%` Max HP** và **`67.5%` Tổng Sát Thương**).
- **Ví dụ số học cụ thể (`EXAMPLE`):**
  - Khi triệu hồi đơn lẻ (1 Linh Thú): `thunder_wolf` Lv 50 đã tiến hóa có `132 HP` và `9.78 Dmg`; `shadow_panther` Lv 50 đã tiến hóa có `108 HP` và `11.50 Dmg`.
  - Khi triệu hồi đồng thời cả hai trong **Chế Độ Song Thú (`0.675x` mỗi con)**:
    - `thunder_wolf` còn: $132 \times 0.675 = 89.1\text{ HP}$ và $9.78 \times 0.675 = 6.60\text{ Dmg}$.
    - `shadow_panther` còn: $108 \times 0.675 = 72.9\text{ HP}$ và $11.50 \times 0.675 = 7.76\text{ Dmg}$.
    - Tổng sát thương hai con là $6.60 + 7.76 = 14.36\text{ Dmg}$ ($\approx 1.35\times$ một Linh Thú đơn lẻ, thay vì $21.28\text{ Dmg}$).
  - Nếu 1 trong 2 Linh Thú bị đánh gục về trạng thái `FAINTED`, sau `3.0 giây` Linh Thú còn lại trên sân tự động khôi phục từ `67.5%` về `100%` chỉ số đơn lẻ.
- Server phải xác thực số Linh Thú đang hoạt động theo người chơi, dimension và trạng thái summon.

## 8.3. Vòng Cổ Hồi Phục (`healing_totem_collar` — Item 085)

- Hiệu ứng hồi HP cho cả chủ và Linh Thú bị khóa cứng ở **`15 HP/phút` (`1.0 HP` mỗi `4.0 giây`)**.
- Không cộng dồn (Non-stackable) khi có nhiều Linh Thú cùng đeo vòng cổ trong bán kính `5.0m`.
- Không cho phép Linh Thú đứng cạnh chủ để tạo nguồn hồi máu vô hạn trong boss fight.
- Phải tương tác đúng với healing reduction và combat state.

## 8.4. Profession không phải hệ thống combat stat thứ hai

Các nghề hiện tại:
- `Arcane Blacksmith` (Thợ Rèn Ma Pháp).
- `Apothecary & Alchemist` (Dược Sĩ & Đan Luyện Sư).
- `Magitech Engineer` (Kỹ Sư Magitech).
- `Rift Stalker` (Thợ Săn Vết Nứt).

Ưu tiên perk:
- Production.
- Specialization.
- Utility.
- Quality of Life.
- Resource Efficiency.
- Crafting Access.
- Spirit Beast Care / Command.
- Machine Maintenance.

Hạn chế perk cộng trực tiếp:
- Damage.
- Max HP.
- Healing%.
- Spirit Beast Damage.
- Spirit Beast HP.
- Enchant Slot.

Nếu một perk bắt buộc tăng hiệu quả liên quan chiến đấu, phải lấy ngân sách từ hệ thống tương ứng và ghi rõ trần cứng (`Hard Cap`).

### Điều chỉnh các perk rủi ro (`LOCKED IMP-017`)

- **Blacksmith `+1 Enchant Slot`:** Chỉ áp dụng cho trang bị **Tier 2 – Tier 3**, tuyệt đối không áp dụng cho Tier 4–6 và không bao giờ vượt trần cứng **3 khe** của hệ thống.
- **Apothecary `+15% Healing`:** Giảm từ `+20%` xuống **`+15%`**, chỉ áp dụng cho dược phẩm tiêu hao do chính Đại Sư tự bào chế (`crafted_by_master_apothecary`), vẫn chịu quy tắc Bão Hòa Kinh Mạch `30.0s`.
- **Rift Stalker:** Xóa bỏ hoàn toàn cộng `+20% HP / +15% Damage` của Linh Thú; chuyển sang giảm `-30%` thời gian hồi sinh Linh Thú (`120s -> 84s`), tăng `+50%` tầm còi gọi (`24m -> 36m`) và giảm `25%` thức ăn chăm sóc.
- **Rare Drop bonus:** Khóa trần ở **`+15%`** cho nguyên liệu thường và **loại trừ hoàn toàn vật phẩm rơi độc quyền của Boss (`Boss-exclusive drops`)**.

---

# PHẦN IX — WORLDGEN, BIOME VÀ STRUCTURE CONSISTENCY


## 9.1. ID và namespace

- `arcanaworld:rift_arena` là dimension/arena identifier nếu được định nghĩa như vậy.
- `arcanaworld:rift_arena_biome` là biome identifier nếu được định nghĩa như vậy.
- Không dùng dimension ID thay cho biome ID.
- Mọi cấu trúc phải tham chiếu đúng biome/dimension.
- Không tự tạo ID gần giống để sửa lỗi mà không cập nhật toàn bộ dependency.

## 9.2. Kiểm tra chéo

Tạo bảng xác thực:
- Biome ID.
- Structure ID.
- Dimension ID.
- Entity spawn.
- Loot table.
- Ore feature.
- Portal destination.
- Arena lifecycle.
- Return location.

Mọi ID được tham chiếu phải tồn tại đúng một lần.

## 9.3. Ember Ore discrepancy

Tài liệu đang có chênh lệch:
- File 05: `ember_ore` khoảng `Y -64..-20`.
- File 10: Ashen Ember Barrens có mô tả dải `Y -64..40`.

Không âm thầm chọn một giá trị. Kiểm tra ý nghĩa của dải trong từng file:
- Nếu là dải sinh quặng: chuẩn hóa thành một dải duy nhất.
- Nếu một giá trị là dải biome còn giá trị kia là dải ore: đổi tên trường để tránh nhầm.
- Ore worldgen phải dựa vào height, biome, geology và feature placement; không dùng light level làm điều kiện sinh quặng.

## 9.4. Biome Coverage

File 10 đề cập giới hạn tỷ lệ biome dị biến. Cần định nghĩa rõ:
- Cách tính coverage.
- Phạm vi tính (dimension, region hoặc world).
- Cách chọn biome replacement.
- Trọng số biome.
- Điều kiện climate/terrain.
- Cách tránh biome dị biến xuất hiện thành cụm quá dày.

Không triển khai một tỷ lệ coverage chỉ bằng mô tả nếu không có thuật toán worldgen tương ứng.

## 9.5. Boss Arena Safety

- Boss arena phải tách biệt khỏi công trình Overworld.
- Có quy tắc instance/session cho multiplayer.
- Người chơi không thể phá arena nếu encounter đang chạy.
- Có cơ chế return an toàn khi boss chết, người chơi chết, logout hoặc server restart.
- Không nhân bản boss khi người chơi vào/ra dimension.
- Không để loot bị tạo hai lần khi server crash hoặc encounter kết thúc bất thường.

---

# PHẦN X — KIẾN TRÚC KỸ THUẬT VÀ DỮ LIỆU


## 10.1. Server Authority

Mọi logic sau phải được xử lý và xác thực ở Server:
- Damage.
- Mana Cost.
- Cooldown.
- Passive trigger.
- Charge accumulation.
- Stance switching.
- Weapon special attack.
- Enchant effect.
- Block placement/breaking.
- Machine processing.
- Pet summon and command.
- Loot and progression.

Client chỉ chịu trách nhiệm:
- Input capture và gửi request hợp lệ.
- HUD.
- VFX/SFX.
- Animation/visual feedback.
- Hiển thị cooldown và trạng thái.

Không tin các giá trị damage, Mana, cooldown hoặc target do Client gửi lên.

## 10.2. Data-driven Design

Ưu tiên cấu hình dữ liệu cho:
- Passive definitions.
- Skill definitions.
- Weapon archetypes.
- Enchant definitions.
- Compatibility.
- Global caps.
- Machine recipes.
- Pet stats.
- Entity resistances.

Không hard-code cùng một công thức ở nhiều class.

## 10.3. Registry và ID

- Mọi ID dùng namespace `arcanaworld`.
- Không tái sử dụng ID đã phát hành.
- Đổi ID phải có migration hoặc alias tương thích save cũ.
- Không tạo hai registry entry cùng ID.
- Tên hiển thị có thể thay đổi, ID kỹ thuật không nên thay đổi tùy tiện.

## 10.4. Save Data

Phải lưu:
- Active School.
- Passive Stance.
- Passive Charge.
- Passive Cooldown.
- Mastery.
- Weapon state nếu có combo/reload.
- Enchant data.
- Pet ownership/evolution/equipment.
- Machine buffer/progress.

Phải có quy tắc:
- Logout.
- Death.
- Dimension change.
- Server restart.
- Player data migration.
- Invalid/missing registry data.

Không để người chơi logout khi có charge rồi đăng nhập lại để reset cooldown hoặc nhân đôi tài nguyên.

## 10.5. Performance

- Tránh quét entity/block toàn vùng mỗi tick.
- Dùng event và scheduler có giới hạn.
- Giới hạn target count.
- Giới hạn projectile tồn tại đồng thời.
- Giới hạn số block update mỗi tick.
- Không load chunk ngoài ý muốn.
- Có profiler/test với nhiều người chơi và nhiều máy cùng hoạt động.

---

# PHẦN XI — KIỂM THỬ VÀ TIÊU CHÍ NGHIỆM THU


## 11.1. Passive Test Matrix

Với từng trong 17 hệ, kiểm tra:

| Test | Kết quả mong muốn |
|---|---|
| Chọn hệ | Passive đúng hệ hoạt động |
| Đổi hệ | Passive cũ dừng tích lũy/kích hoạt |
| Đổi stance liên tục | Không thể bỏ qua cooldown |
| Chết và hồi sinh | Không giữ charge/cooldown sai |
| Logout/Login | Không reset cooldown hoặc nhân đôi charge |
| Đánh dummy | Không farm vô hạn charge/EXP |
| Đánh đồng đội | Tuân thủ PvP rules |
| Đánh Boss | Tuân thủ resistance và Diminishing CC |
| Hai nguồn cứu mạng | Chỉ một cơ chế được xử lý theo priority |
| Nhiều passive buff | Không cộng dồn trái quy tắc |

## 11.2. Combat Balance Test

Dùng cùng một bộ test:
- Cùng Core Realm.
- Cùng Mastery.
- Cùng armor.
- Cùng weapon tier.
- Cùng target.
- Cùng thời gian test.
- Cùng số lượng mục tiêu.

Đo:
- DPS 10 giây.
- DPS 30 giây.
- Burst damage.
- Damage per Mana.
- Effective HP.
- Healing per minute.
- Crowd Control uptime.
- Mobility uptime.
- Boss contribution.

So sánh:
- 17 hệ ma pháp.
- 10 archetype vũ khí.
- Các build kết hợp weapon + school.
- Build có/không có enchant.
- Build có/không có pet.

## 11.3. Enchant Test Matrix

- Kiểm tra compatibility.
- Kiểm tra mutually exclusive.
- Kiểm tra slot cost.
- Kiểm tra upgrade/downgrade/removal.
- Kiểm tra stacking với Mastery, potion, profession và machine.
- Kiểm tra item cũ sau update.
- Kiểm tra không nhân đôi hiệu ứng khi đổi dimension hoặc relog.

## 11.4. Machine Test Matrix

- Input hợp lệ/không hợp lệ.
- Thiếu năng lượng.
- Mất năng lượng giữa chu kỳ.
- Hopper input/output.
- Redstone.
- Chunk unload/reload.
- Server restart.
- Nhiều máy cùng chạy.
- Buffer đầy.
- Recipe không tồn tại.
- Không nhân đôi item.

## 11.5. Ma Trận Kiểm Thử Linh Thú (`Spirit Beast Test Matrix` — `PET-TEST-01..08`)

- Triệu hồi 1 Linh Thú (`Spirit Beast`).
- Triệu hồi Linh Thú thứ hai khác vai trò ở cấp Đại Sư `Rift Stalker` (`Chế Độ Song Thú 1.35x`, `67.5%` mỗi con).
- Chặn triệu hồi Linh Thú thứ hai nếu trùng vai trò.
- Chuyển dimension đồng bộ cùng chủ nhân.
- Chủ nhân logout.
- Linh Thú về `0 HP` chuyển sang trạng thái `FAINTED` (không biến mất vĩnh viễn) hoặc kích hoạt `undead_phylactery_collar`.
- Linh Thú được hồi sinh tại `beast_stasis_pod` (`120s` cơ bản / `84s` với `Rift Stalker`).
- Khi 1 trong 2 Linh Thú bị gục (`FAINTED`), con còn lại khôi phục từ `67.5%` lên `100%` sau `3.0s`.
- Trang bị Linh Thú (`healing_totem_collar` trần `15 HP/phút`) không cộng dồn khi đứng cạnh nhiều Linh Thú.

## 11.6. Điều kiện nghiệm thu & Phân tách Kế hoạch Test khỏi Kết quả Test (`A-06`)

1. **Tách biệt Test Plan và Test Result:**
   - Các bảng `Test Matrix` trong tài liệu là **Kế hoạch kiểm thử (`Test Plan`)**.
   - **Kết quả kiểm thử (`Test Result`)** chỉ được ghi `RUNTIME_VALIDATED` hoặc `MULTIPLAYER_VALIDATED` khi có bản ghi chứa: Commit Hash, phiên bản Minecraft/Fabric/Java, World Seed, số người chơi, log Server và ngày thực thi.
   - Tuyệt đối không dùng từ `PASS` chung chung cho kiểm thử trong game nếu mới chỉ kiểm tra văn bản (`DOC_VALIDATED`) hoặc kiểm tra tĩnh (`STATIC_VALIDATED`).
2. Một hệ thống chỉ được đánh dấu hoàn thành toàn phần (`COMPLETE / RELEASE READY`) khi:
   - Có đầy đủ dữ liệu thiết kế trong SSOT.
   - Có implementation Server-side.
   - Có client feedback phù hợp.
   - Có save/load behavior và migration alias.
   - Có xử lý multiplayer.
   - Có xử lý edge cases.
   - Đã chạy và vượt qua toàn bộ test trong bảng liên quan (`RUNTIME_VALIDATED`).
   - Không còn ID hoặc dependency bị thiếu (`STATIC_VALIDATED`).
   - Không phá save cũ nếu đây là bản cập nhật.
   - Các thay đổi đã được phản ánh vào SSOT.

---

# PHẦN XII — KẾ HOẠCH TRIỂN KHAI THEO GIAI ĐOẠN (8-PHASE ROADMAP)


Không triển khai đồng loạt mọi hệ thống cùng lúc. Thực hiện theo thứ tự phụ thuộc sau:

## Phase 1 — Chuẩn hóa nguồn dữ liệu (`DOC_VALIDATED` & `STATIC_VALIDATED`)

1. Xác định phiên bản mới nhất của từng file (`v2.2.0`).
2. Đánh dấu file nào là SSOT.
3. Cập nhật `SYSTEM_ARCHITECTURE.md`.
4. Cập nhật `DESIGN_DECISION_LOG.md`.
5. Xóa/đánh dấu `DEPRECATED` các quy tắc cũ về 17 Triggered Passives.
6. Chuẩn hóa số lượng vũ khí thành **28 vũ khí** (19 gốc + 9 mới).
7. Chuẩn hóa thuật ngữ (`Linh Thú`), ID, tách biệt `arcanaworld:rift_arena` (Dim) và `arcanaworld:rift_arena_biome` (Biome).
8. Tạo bảng dependency 14 cột, danh sách `TBD` kèm Decision Gate và chạy `./scripts/validate_docs.py`.

**Không bắt đầu cân bằng chi tiết trước khi dữ liệu nguồn được chuẩn hóa.**

## Phase 2 — Passive Framework

1. Tạo interface/base definition chung `ArcanaPassiveHandler` cho 4 loại passive (`Type A, B, C, D`).
2. Tạo lifecycle 5 bước: `activate`, `suspend`, `resume`, `reset`, `eventExecution`.
3. Tạo server-side event handling.
4. Tạo cooldown/charge/stance persistence (Cooldown Stance `6.0s–8.0s`).
5. Triển khai một passive mẫu cho mỗi loại.
6. Kiểm thử multiplayer và save/load.
7. Sau khi framework ổn định, triển khai đủ 17 passive.
8. Xóa perk giảm Internal Cooldown khỏi Mastery.

## Phase 3 — Combat and Mastery Balance

1. Loại bỏ Tier Multiplier damage mặc định.
2. Chuẩn hóa công thức damage theo Role.
3. Đo DPS/utility của 68 active skills.
4. Điều chỉnh theo role, không giảm đồng loạt.
5. Đồng bộ Global Caps và Light -> Phoenix -> Vanilla Totem -> Death (three rescue sources; Last Stand is a nonfatal shield).
6. Kiểm thử PvE, Boss và PvP.

## Phase 4 — Weapons and Tools

1. Kiểm kê 19 vũ khí hiện có.
2. Gắn archetype cho từng món.
3. Bổ sung 9 vũ khí mới theo danh sách mục 4.3 (tổng **28 vũ khí**).
4. Chuẩn hóa 9 công cụ hiện có và bổ sung 8 công cụ mới theo mục 5.2 (tổng **17 công cụ**).
5. Kiểm thử giới hạn block, Claim protection và tương tác với Vanilla/Magic.

## Phase 5 — Enchant System

1. Giữ Vanilla Enchanting.
2. Xây Magitech Infusion (**38 Phụ gia thuộc 7 nhóm**).
3. Tạo registry enchant.
4. Tạo compatibility matrix và mutually exclusive rules.
5. Tạo slot cost (1–2 khe, trần cứng 3 khe) và tháo gỡ tại `alchemical_centrifuge`.
6. Chuẩn hóa Global Caps.
7. Thay `Unbreakable` bằng `eternal_temper` (`60%` giữ độ bền, trần `75%`, hỏng về `1 Durability`).

## Phase 6 — Economy, Machines, Spirit Beasts, Professions

1. Hoàn thiện danh mục **216 Vật phẩm (`001`–`216`)** và Item Dependency Matrix 14 cột.
2. Chuẩn hóa Mana Regen (`OOC +150%`), Mana Cost (`-40%`) và cửa sổ bão hòa viên nén Mana (`30.0s`).
3. Sửa `magitech_sprinkler` sang lịch trình cục bộ (`16 cây/100 ticks`).
4. Chuẩn hóa **5 Mô-đun nâng cấp máy** và máy trạng thái 8 bước.
5. Tách Linh Thú Evolution (`+20% HP / +15% Dmg`) / Profession / Equipment.
6. Áp dụng **Chế Độ Song Thú (`1.35x` Shared Power Budget — `67.5%` mỗi con)**.
7. Chỉnh perk nghề có rủi ro lạm phát chỉ số chiến đấu.

## Phase 7 — Worldgen and Integration

1. Kiểm tra biome/structure/entity IDs.
2. Tách biệt `arcanaworld:rift_arena` (Dimension) và `arcanaworld:rift_arena_biome` (Biome).
3. Chuẩn hóa 2 Placed Features của `ember_ore` (`ore_ember_deep` ở $Y=-64..-16$ và `ore_ember_barrens_exposed` ở $Y=-16..+40$).
4. Kiểm tra thuật toán Biome $\le 12\%$ (`10.8%`) trên 10 Seeds.
5. Kiểm tra vòng đời phiên đấu Boss Arena (`ReturnAnchor`, Single Active Boss Lock, Anti-Double-Loot).
6. Kiểm thử worldgen ở world mới và save cũ.

## Phase 8 — Final Audit & Release Gate

1. Cập nhật toàn bộ SSOT.
2. Cập nhật changelog và Decision Log.
3. Chạy `./scripts/validate_docs.py` (`STATIC_VALIDATED`).
4. Chạy recipe dependency audit.
5. Chạy performance test (`<= 3.50 ms/tick`).
6. Chạy multiplayer test (`MULTIPLAYER_VALIDATED`).
7. Kiểm tra đủ 10 điều kiện `Release Gate` tại `DOCUMENT_VALIDATION_REPORT.md`.

---

# PHẦN XIII — BẢNG QUẢN TRỊ 20 QUYẾT ĐỊNH KHÓA (`IMP-001`..`IMP-020`) & CỔNG QUYẾT ĐỊNH `TBD`


## 13.1. Bảng Trạng Thái, File SSOT & Mã Kiểm Thử Của 20 `IMP`

| Mã ID | Trạng Thái Thiết Kế | Trạng Thái Thông Số | Quyết Định Cốt Lõi Đã Khóa | File SSOT Bị Ảnh Hưởng | Mã Kiểm Thử Liên Quan |
| :--- | :---: | :---: | :--- | :--- | :--- |
| **`IMP-001`** | `LOCKED` | `FINAL` | Không bắt buộc 17 hệ dùng `Triggered Passive` | `03`, `ARCH` | `PAS-TEST-01..10` |
| **`IMP-002`** | `LOCKED` | `FINAL` | Mỗi hệ có 3 Active + 1 Ultimate + 1 Passive (68 Active Skills) | `03` | `PAS-TEST-01` |
| **`IMP-003`** | `LOCKED` | `STARTING_VALUE` | Dùng 4 loại Passive: `Type A`, `Type B` (Stance CD `6–8s`), `Type C`, `Type D` | `02`, `03`, `ARCH` | `PAS-TEST-01..04` |
| **`IMP-004`** | `LOCKED` | `FINAL` | Phân bổ loại Passive theo bảng 17 hệ tại mục 2.3 | `03` | `PAS-TEST-01..10` |
| **`IMP-005`** | `LOCKED` | `FINAL` | Cấm tuyệt đối Mastery giảm Internal Cooldown (`ICD`) của Nội tại | `02`, `03` | `PAS-TEST-03`, `PAS-TEST-05` |
| **`IMP-006`** | `LOCKED` | `STARTING_VALUE` | Bỏ `Tier Multiplier` mặc định khỏi sát thương; cân bằng theo `Role` | `03`, `ARCH` | `PAS-TEST-08`, `CMB-TEST-01` |
| **`IMP-007`** | `LOCKED` | `FINAL` | Giữ nguyên 19 vũ khí gốc (đối chiếu registry ID trong File 04/05; bỏ tham chiếu dải số thứ tự đã sai), sửa lỗi đếm 16 vs 19 | `04`, `05` | `WPN-TEST-01` |
| **`IMP-008`** | `LOCKED` | `STARTING_VALUE` | Mở rộng thêm 9 vũ khí mới (Items `195`–`203`), tổng **28 Vũ khí thuộc 10 Archetypes** | `04`, `05` | `WPN-TEST-01..04` |
| **`IMP-009`** | `LOCKED` | `FINAL` | Mở rộng lên **17 Công cụ sinh tồn**; giới hạn block và kiểm tra quyền Claim | `04`, `05` | `WPN-TEST-04` |
| **`IMP-010`** | `LOCKED` | `FINAL` | Giữ Vanilla Enchanting + Bổ sung **38 Phụ gia Magitech thuộc 7 nhóm** | `04`, `06` | `WPN-TEST-05..08` |
| **`IMP-011`** | `LOCKED` | `STARTING_VALUE` | Mọi Enchant có Compatibility Matrix, Mutually Exclusive, Slot Cost & Global Caps | `04` | `WPN-TEST-05`, `WPN-TEST-06` |
| **`IMP-012`** | `LOCKED` | `FINAL` | Thay `100% Unbreakable` bằng `eternal_temper` (`60%` giữ độ bền, trần `75%`) | `04`, `05`, `08` | `WPN-TEST-07` |
| **`IMP-013`** | `LOCKED` | `STARTING_VALUE` | Mana Cost Reduction Cap = `40%`; Bão hòa viên nén Mana cửa sổ `30.0s` | `02`, `05`, `06` | `MANA-TEST-01..04` |
| **`IMP-014`** | `LOCKED` | `FINAL` | OOC Regen Cap = `+150%`; tách bán kính Pylon `24m/16m`; không cộng dồn khối cùng loại | `02`, `06`, `09` | `MC-TEST-04` |
| **`IMP-015`** | `LOCKED` | `FINAL` | Sprinkler dùng lịch trình cục bộ (`16 cây/100 ticks`); thêm **5 Mô-đun nâng cấp máy** | `05`, `06` | `MC-TEST-05` |
| **`IMP-016`** | `LOCKED` | `STARTING_VALUE` | Tách 3 trụ cột Linh Thú (`+20% HP / +15% Dmg`); vòng cổ hồi máu khóa ở `15 HP/phút` | `05`, `08`, `09` | `PET-TEST-01`, `PET-TEST-04` |
| **`IMP-017`** | `LOCKED` | `FINAL` | **Chế Độ Song Thú dùng chung ngân sách `1.35x` (`67.5%` mỗi con khác vai trò)**; kiểm toán 4 nghề | `08`, `09` | `PET-TEST-02`, `PET-TEST-03` |
| **`IMP-018`** | `LOCKED` | `FINAL` | Tách `arcanaworld:rift_arena` (Dim) và `arcanaworld:rift_arena_biome` (Biome); tách 2 features `ember_ore` | `05`, `07`, `10` | `WG-TEST-01..06` |
| **`IMP-019`** | `LOCKED` | `FINAL` | Chuẩn hóa đủ **216 Items (`001`–`216`)** và Ma trận phụ thuộc 14 cột | `05` | `STATIC_VALIDATED` |
| **`IMP-020`** | `LOCKED` | `FINAL` | 100% Server-Authoritative; tách 5 tầng kiểm chứng (`DOC/STATIC/BUILD/RUNTIME/MP`) | Toàn bộ `00`–`11` | Toàn bộ Test Suites |

## 13.2. Cổng Quyết Định (`Decision Gates`) Cho Các Mục `TBD`

AI tuyệt đối không được tự ý lấp giá trị `TBD` bằng hằng số ngầm. Khi lập trình prototype trước khi chủ dự án chốt, bắt buộc đọc từ file cấu hình `ArcanaServerConfig` theo bảng sau:
- **`[TBD-02-01]` (Tỷ lệ thức tỉnh bẩm sinh 5 hệ):** Option A (`0.1%` — `STARTING_VALUE` mặc định trong Config) vs Option B (`0.0%` bẩm sinh). *Owner: Lead Game Designer.*
- **`[TBD-02-02]` (Biểu phí ₳ & vật liệu mở hệ 2–5 tại `resonance_chamber`):** Option A (Tăng lũy tiến `1.000 -> 25.000 ₳` trong JSON Datapack) vs Option B (Tính theo Tier hệ). *Owner: Economy Designer.*
- **`[TBD-02-03]` (Hệ số nhân EXP tu luyện khi sở hữu 3–5 hệ):** Option A (`1.0x / 1.5x / 2.0x / 2.5x / 3.0x` — `STARTING_VALUE` mặc định trong Config) vs Option B (`1.0x / 1.5x / 2.2x / 3.0x / 4.0x`). *Owner: Balance Designer.*
- **`[TBD-02-04]` (Phím mặc định Radial Wheel & Manual Stance):** Đăng ký qua `KeyBindingHelper` — **Radial School Wheel = `Hold G` (`DECISION C — OWNER APPROVED`, giữ nguyên Skill 2 = `R`)**; phần **Manual Stance** vẫn `TBD` (khởi điểm tạm `Press V`, cho phép đổi tự do trong Controls). *Owner: Project Owner / UX Lead.*

---

# PHẦN XIV — NHỮNG ĐIỀU TUYỆT ĐỐI KHÔNG ĐƯỢC TỰ Ý LÀM


1. Không tự ý bỏ một trong 17 Magic Schools.
2. Không tự ý giảm số lượng 68 Active Skills.
3. Không tự ý biến Passive thành Active Skill thứ năm.
4. Không thêm hàng loạt phím bấm riêng cho từng hệ.
5. Không giữ nguyên Triggered Passive cho tất cả các hệ chỉ vì dễ code.
6. Không cho Passive gây damage, hồi máu và giảm damage mạnh cùng lúc.
7. Không cho Mastery giảm ICD cứu mạng hoặc nội tại.
8. Không dùng Tier làm multiplier damage mặc định.
9. Không tạo vũ khí mới chỉ bằng cách đổi tên, đổi damage hoặc đổi nguyên tố.
10. Không để vũ khí thay thế Magic School.
11. Không loại bỏ công cụ Vanilla khỏi vòng lặp sinh tồn.
12. Không xóa Vanilla Enchanting.
13. Không để enchant cộng dồn vượt Global Caps.
14. Không làm trang bị vĩnh viễn không mất durability.
15. Không tạo công cụ phá/đặt block diện rộng không giới hạn.
16. Không cho Pylon, Mat, Incense hoặc Beacon cộng dồn vô hạn.
17. Không sửa randomTickSpeed toàn thế giới để hỗ trợ máy nông nghiệp.
18. Không để nghề nghiệp trở thành một hệ thống tăng combat stat thứ hai.
19. Không cho hai Linh Thú (`Spirit Beast`) endgame có tổng sức mạnh gấp đôi một Linh Thú.
20. Không tạo ID trùng, đổi ID cũ tùy tiện hoặc âm thầm sửa dependency.
21. Không triển khai các mục `TBD` bằng giả định không được ghi nhận.
22. Không đánh dấu tính năng `COMPLETE` hoặc `RUNTIME_PASS` khi chưa có bằng chứng chạy test và xử lý multiplayer.

---

# PHẦN XV — HỢP ĐỒNG TRIỂN KHAI AI, QUY TRÌNH THAY ĐỔI & MẪU BÁO CÁO PHASE


## 15.1. Hợp Đồng Triển Khai Bắt Buộc Đối Với AI (`AI Implementation Contract`)
1. **Trước khi viết code:** AI phải đọc `00_MASTER_INDEX.md`, `11_DESIGN_IMPROVEMENT_SPEC...md`, `SYSTEM_ARCHITECTURE.md` và đúng file SSOT chuyên ngành; sau đó xuất danh sách Class, Registry ID và Data JSON sẽ tạo.
2. **Trong khi viết code:** Không đổi bất kỳ Registry ID nào đã khóa; không tự thêm tính năng ngoài phạm vi Phase; đưa toàn bộ các thông số `STARTING_VALUE` và `TBD` vào Config/JSON thay vì hardcode trong phương thức.
3. **Quy trình quản lý thay đổi (Change Management Workflow):**
   - Bước 1: Cập nhật tại **File SSOT chuyên ngành** trước tiên.
   - Bước 2: Đồng bộ các file phụ thuộc (`00_MASTER_INDEX.md`, `SYSTEM_ARCHITECTURE.md`, `DESIGN_DECISION_LOG.md`).
   - Bước 3: Chạy trình kiểm chứng tự động `python docs/scripts/validate_docs.py` đạt `0 Errors`.
   - Bước 4: Cập nhật `DOCUMENT_AUDIT.md`, `DOCUMENT_VALIDATION_REPORT.md` và tăng số phiên bản tài liệu.

## 15.2. Mẫu Báo Cáo Bắt Buộc Sau Mỗi Giai Đoạn

| Trường | Nội dung bắt buộc |
|---|---|
| Phase | Giai đoạn vừa triển khai |
| Pre-Implementation Report | Danh sách file SSOT đã đọc và các quyết định `IMP` áp dụng |
| Files Changed | Danh sách đường dẫn file đã thêm/sửa |
| Systems Implemented | Hệ thống đã hoàn thành |
| IDs Added / Changed | Danh sách ID mới hoặc alias migration |
| Deprecated Rules | Quy tắc cũ đã loại bỏ |
| Balance Changes | Thay đổi chỉ số (`FINAL` vs `STARTING_VALUE`) |
| Validation Tier Status | Ghi rõ kết quả từng tầng: `DOC_VALIDATED`, `STATIC_VALIDATED`, `BUILD_VALIDATED`, `RUNTIME_VALIDATED`, `MULTIPLAYER_VALIDATED` |
| Known Issues & TBD | Lỗi đã biết và các mục `TBD` còn mở |
| Save Compatibility | Kết quả kiểm tra tương thích save cũ |

---

## KẾT LUẬN

Arcana World được hoàn thiện theo hướng **nhiều lựa chọn gameplay có chiều sâu nhưng kiểm soát chặt chẽ ngân sách sức mạnh và tính toàn vẹn dữ liệu**:
- Passive tạo bản sắc theo 4 kiến trúc, không trở thành nguồn spam.
- 28 Vũ khí thuộc 10 Archetypes tạo phong cách chiến đấu rõ rệt, không chỉ cộng chỉ số.
- 17 Công cụ sinh tồn mở rộng trải nghiệm mà không xóa bỏ giá trị Vanilla hay phá vùng Claim.
- 38 Phụ gia Magitech kết hợp hài hòa với Enchant Vanilla dưới sự kiểm soát của Compatibility Matrix và Global Caps.
- Mana, Mastery, Profession, Linh Thú (`Spirit Beast`) và Máy móc Magitech cùng tuân thủ Shared Power Budget và 100% Server Authority.
- Toàn bộ 16 tài liệu đã được chuẩn hóa ở phiên bản `v2.2.0` kèm bộ JSON Schema và công cụ kiểm chứng tự động `./scripts/validate_docs.py`.

