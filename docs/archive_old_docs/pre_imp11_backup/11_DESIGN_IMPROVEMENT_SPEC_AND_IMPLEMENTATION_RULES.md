# ARCANA WORLD — ĐẶC TẢ CẢI TIẾN TỔNG THỂ & CHỈ THỊ TRIỂN KHAI
**Tên file đề xuất:** `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`  
**Phiên bản:** 1.0.0 — Consolidated Improvement Specification  
**Mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace:** `arcanaworld`  
**Trạng thái:** `IMPLEMENTATION BASELINE — cần đồng bộ vào các SSOT liên quan trước khi code hoàn chỉnh`

---

## 0. MỤC ĐÍCH, PHẠM VI VÀ CÁCH SỬ DỤNG

Tài liệu này chuyển các nhận xét và đề xuất cải tiến thành yêu cầu thiết kế có thể triển khai. Đây là **đặc tả thiết kế**, không phải prompt, không phải danh sách ý tưởng tự do và cũng không phải tài liệu cho phép tự ý thiết kế lại toàn bộ mod.

Mục tiêu là để đội triển khai hoặc AI lập trình có thể:
1. Hiểu chính xác vấn đề hiện tại.
2. Biết phần nào phải giữ nguyên, phần nào phải thay đổi.
3. Có quy tắc cụ thể để thiết kế nội tại, vũ khí, công cụ, enchant và cân bằng liên hệ giữa các hệ thống.
4. Biết cách xử lý mâu thuẫn giữa các tài liệu.
5. Có tiêu chí kiểm thử để xác nhận tính năng đã hoàn thành.

### 0.1. Tài liệu liên quan

| File | Phạm vi cần đồng bộ |
|---|---|
| `02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md` | Mana, tiến trình, Mastery, giới hạn sức mạnh, loadout |
| `03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md` | 17 hệ ma pháp, 68 kỹ năng chủ động, 17 nội tại, tương tác nguyên tố |
| `04_WEAPONS_TOOLS_FORGING_ENCHANTING.md` | Vũ khí, công cụ, giáp, rèn, enchant |
| `05_MATERIALS_AND_ITEM_CATALOG.md` | Nguyên liệu, vật phẩm, công thức, nguồn rơi |
| `06_BLOCKS_AND_MAGITECH_MACHINES.md` | Máy móc, mạng năng lượng, tăng Mana, tự động hóa |
| `07_STRUCTURES_AND_WORLDGEN.md` | Công trình, Rift, đấu trường, cấu trúc thế giới |
| `08_ENTITIES_MOBS_AND_BEAST_TAMING.md` | Quái, boss, kháng tính, linh thú |
| `09_PROFESSIONS_AND_SKILL_TREES.md` | Nghề nghiệp và perk |
| `10_BIOMES_CATALOG.md` | Biome, quặng, cấu trúc và spawn |
| `SYSTEM_ARCHITECTURE.md` | Kiến trúc kỹ thuật và SSOT |
| `DESIGN_DECISION_LOG.md` | Quyết định thiết kế đã chốt |

### 0.2. Thứ tự ưu tiên khi tài liệu mâu thuẫn

Cho đến khi các file SSOT được cập nhật, áp dụng thứ tự sau:

1. Các quy tắc triển khai bắt buộc trong tài liệu này đối với đúng phạm vi cải tiến.
2. Các thông số và nội dung gameplay hiện có trong file chuyên ngành, nếu không mâu thuẫn với mục 1.
3. Các tài liệu tổng quan hoặc ghi chú cũ.
4. Không tự lấy một phiên bản cũ hơn để ghi đè nội dung mới.

Nếu phát hiện hai file chuyên ngành mâu thuẫn mà tài liệu này không đưa ra quyết định, **không được tự chọn một giá trị rồi âm thầm triển khai**. Ghi lại mâu thuẫn trong báo cáo triển khai, chọn phương án ít phá vỡ dữ liệu nhất và đánh dấu `TBD` nếu cần xác nhận.

### 0.3. Phân loại trạng thái thông số

- `LOCKED`: Quy tắc thiết kế bắt buộc, không được tự ý thay đổi.
- `STARTING VALUE`: Giá trị khởi điểm để triển khai và kiểm thử. Có thể tinh chỉnh trong phạm vi cân bằng, nhưng phải ghi lại thay đổi.
- `TBD`: Chưa đủ dữ liệu để chốt; không được giả định là đã xác nhận.
- `DEPRECATED`: Quy tắc cũ phải loại bỏ sau khi chuyển đổi.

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
| Last Stand | Tạo lá chắn khi HP thấp | Không stack với Light passive/Totem/Phoenix |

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

# PHẦN VIII — LINH THÚ VÀ NGHỀ NGHIỆP

## 8.1. Linh thú: tách ba nguồn tăng trưởng

Phải phân biệt:

1. **Evolution:** thay đổi cấp tiến hóa, mở khóa hình thái và kỹ năng.
2. **Profession:** nâng chất lượng chăm sóc, huấn luyện, điều khiển và tiện ích.
3. **Equipment:** tạo build chuyên biệt cho linh thú.

Không để cả ba nguồn cùng cộng một lượng lớn HP/Damage.

## 8.2. Pet Power Budget

File 08 hiện có:
- Evolution ở Level 50: `+50% Max HP`, `+35% Damage`.
- Rift Stalker có perk tăng `+20% HP`, `+15% Damage`.
- Gear có thêm Armor, damage, threat và healing.
- Rift Stalker cấp cao có thể gọi 2 linh thú.

Đây là các bonus có nguy cơ cộng dồn quá mạnh.

`LOCKED`:
- Evolution ưu tiên mở khóa ability, tăng trưởng nền và thay đổi hành vi.
- Profession ưu tiên chăm sóc, command, huấn luyện, giảm downtime và utility.
- Gear quyết định build (tank, DPS, support, utility).
- Giới hạn tổng bonus HP/Damage từ gear/profession/evolution.
- Khi được gọi 2 pet, tổng ngân sách chiến đấu của cả hai không được gấp đôi một pet endgame.

### Two-Pet Mode

Nếu người chơi được gọi 2 pet:
- Mỗi pet có vai trò hoặc giới hạn sức mạnh riêng.
- Có thể phân vai Tank + Support, DPS + Utility.
- Giảm một phần sức mạnh cá nhân của từng pet hoặc dùng shared summon budget.
- Không cho phép hai pet đều có đầy đủ damage, HP, AoE reduction và healing như hai pet độc lập cấp tối đa.
- Server phải xác thực số pet active theo người chơi, dimension và trạng thái summon.

## 8.3. Healing Totem Collar

- Hiệu ứng hồi HP cho cả chủ và pet cần giới hạn tổng lượng hồi mỗi phút.
- Không cộng dồn với nhiều collar.
- Không cho phép pet đứng cạnh chủ để tạo nguồn hồi máu vô hạn trong boss fight.
- Phải tương tác đúng với healing reduction và combat state.

## 8.4. Profession không phải hệ thống combat stat thứ hai

Các nghề hiện tại:
- Blacksmith.
- Apothecary.
- Magitech Engineer.
- Rift Stalker.

Ưu tiên perk:
- Production.
- Specialization.
- Utility.
- Quality of Life.
- Resource Efficiency.
- Crafting Access.
- Pet Care / Command.
- Machine Maintenance.

Hạn chế perk cộng trực tiếp:
- Damage.
- Max HP.
- Healing%.
- Pet Damage.
- Pet HP.
- Enchant Slot.

Nếu một perk bắt buộc tăng combat stat, phải lấy ngân sách từ hệ thống tương ứng và ghi rõ cap.

### Điều chỉnh các perk rủi ro

- Blacksmith `+1 Enchant Slot`: chỉ giữ nếu slot là tài nguyên có giới hạn và không làm build vượt trần.
- Apothecary `+20% Healing`: cần giới hạn theo loại healing, không tăng mọi nguồn hồi máu.
- Rift Stalker `+20% Pet HP +15% Pet Damage`: chuyển phần lớn sang training efficiency, command response, recovery hoặc utility.
- Rare Drop bonus: phải có cap và không ảnh hưởng boss-exclusive drop nếu không được chỉ định.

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

## 11.5. Pet Test Matrix

- Summon một pet.
- Summon pet thứ hai ở cấp cho phép.
- Chuyển dimension.
- Chủ nhân logout.
- Pet chết.
- Pet được hồi sinh.
- Pet equipment thay đổi.
- Evolution và profession bonus cùng hoạt động.
- Hai pet không vượt shared power budget.

## 11.6. Điều kiện nghiệm thu

Một hệ thống chỉ được đánh dấu hoàn thành khi:
1. Có đầy đủ dữ liệu thiết kế.
2. Có implementation Server-side.
3. Có client feedback phù hợp.
4. Có save/load behavior.
5. Có xử lý multiplayer.
6. Có xử lý edge cases.
7. Có test theo bảng liên quan.
8. Không còn ID hoặc dependency bị thiếu.
9. Không phá save cũ nếu đây là bản cập nhật.
10. Các thay đổi đã được phản ánh vào SSOT.

---

# PHẦN XII — KẾ HOẠCH TRIỂN KHAI THEO GIAI ĐOẠN

Không triển khai đồng loạt mọi hệ thống cùng lúc. Thực hiện theo thứ tự phụ thuộc sau:

## Phase 1 — Chuẩn hóa nguồn dữ liệu

1. Xác định phiên bản mới nhất của từng file.
2. Đánh dấu file nào là SSOT.
3. Cập nhật `SYSTEM_ARCHITECTURE.md`.
4. Cập nhật `DESIGN_DECISION_LOG.md`.
5. Xóa/đánh dấu Deprecated các quy tắc cũ về 17 Triggered Passives.
6. Chuẩn hóa số lượng vũ khí 16/19.
7. Chuẩn hóa thuật ngữ, ID, dimension/biome.
8. Tạo bảng dependency và danh sách TBD.

**Không bắt đầu cân bằng chi tiết trước khi dữ liệu nguồn được chuẩn hóa.**

## Phase 2 — Passive Framework

1. Tạo interface/base definition chung cho 4 loại passive.
2. Tạo lifecycle: activate, deactivate, suspend, resume, reset.
3. Tạo server-side event handling.
4. Tạo cooldown/charge/stance persistence.
5. Triển khai một passive mẫu cho mỗi loại.
6. Kiểm thử multiplayer và save/load.
7. Sau khi framework ổn định, triển khai đủ 17 passive.
8. Xóa perk giảm Internal Cooldown khỏi Mastery.

## Phase 3 — Combat and Mastery Balance

1. Loại bỏ Tier Multiplier damage mặc định.
2. Chuẩn hóa công thức damage.
3. Đo DPS/utility của 68 active skills.
4. Điều chỉnh theo role, không giảm đồng loạt.
5. Đồng bộ Global Caps.
6. Kiểm thử PvE, Boss và PvP.

## Phase 4 — Weapons and Tools

1. Kiểm kê 19 vũ khí hiện có.
2. Gắn archetype cho từng món.
3. Loại bỏ các món trùng cơ chế.
4. Bổ sung nhóm vũ khí còn thiếu theo danh sách mục 4.3.
5. Chuẩn hóa 9 công cụ hiện có.
6. Bổ sung công cụ sinh tồn theo mục 5.2.
7. Kiểm thử interaction với Vanilla và Magic.

## Phase 5 — Enchant System

1. Giữ Vanilla Enchanting.
2. Xây Magitech Infusion.
3. Tạo registry enchant.
4. Tạo compatibility matrix.
5. Tạo mutually exclusive rules.
6. Tạo slot cost và upgrade/removal.
7. Chuẩn hóa Global Caps.
8. Thay Unbreakable bằng hiệu ứng durability có giới hạn.

## Phase 6 — Economy, Machines, Pets, Professions

1. Tạo Item Dependency Matrix.
2. Chuẩn hóa Mana Regen và Mana Cost stacking.
3. Sửa Sprinkler.
4. Chuẩn hóa machine upgrades.
5. Tách Pet Evolution / Profession / Equipment.
6. Áp dụng Two-Pet Shared Power Budget.
7. Chỉnh perk nghề có combat multiplier.

## Phase 7 — Worldgen and Integration

1. Kiểm tra biome/structure/entity IDs.
2. Sửa Rift Arena dimension/biome naming.
3. Chuẩn hóa Ember Ore range.
4. Kiểm tra loot tables và boss drops.
5. Kiểm tra portal/arena lifecycle.
6. Kiểm thử worldgen ở world mới và save cũ.

## Phase 8 — Final Audit

1. Cập nhật toàn bộ SSOT.
2. Cập nhật changelog.
3. Cập nhật Decision Log.
4. Chạy ID/reference audit.
5. Chạy recipe dependency audit.
6. Chạy performance test.
7. Chạy multiplayer test.
8. Xuất báo cáo các mục hoàn thành, lỗi còn lại và TBD.

---

# PHẦN XIII — CÁC QUYẾT ĐỊNH ĐÃ CHỐT TRONG TÀI LIỆU NÀY

Các mục dưới đây được xem là hướng triển khai mặc định, không yêu cầu AI tự chọn lại:

| ID | Quyết định |
|---|---|
| IMP-001 | Không bắt buộc 17 hệ dùng Triggered Passive |
| IMP-002 | Mỗi hệ có 3 Active + 1 Ultimate + 1 Passive |
| IMP-003 | Dùng 4 loại Passive: Always Active, Manual Stance, Conditional Reaction, Accumulation |
| IMP-004 | Phân bổ loại Passive theo bảng 17 hệ tại mục 2.3 |
| IMP-005 | Không có Mastery perk giảm Passive Internal Cooldown |
| IMP-006 | Tier không tự động nhân damage |
| IMP-007 | Giữ 19 vũ khí hiện có, sửa số lượng trong tài liệu |
| IMP-008 | Mở rộng vũ khí theo Archetype, không thêm bản sao chỉ khác damage |
| IMP-009 | Công cụ diện rộng phải có giới hạn và kiểm tra quyền |
| IMP-010 | Giữ Vanilla Enchanting, bổ sung Magitech Infusion |
| IMP-011 | Enchant có compatibility, mutually exclusive, slot cost và global caps |
| IMP-012 | Không cho Unbreakable vô hiệu hóa durability 100% |
| IMP-013 | Mana Cost Reduction phải có global cap |
| IMP-014 | Pylon, Mat, Incense và Beacon không cộng dồn vô hạn |
| IMP-015 | Sprinkler dùng local crop logic, không đổi randomTickSpeed toàn thế giới |
| IMP-016 | Pet Evolution, Profession và Equipment có ngân sách riêng |
| IMP-017 | Hai pet dùng shared combat power budget |
| IMP-018 | Dimension ID và Biome ID phải tách biệt |
| IMP-019 | Item, recipe, structure, entity và biome phải có dependency audit |
| IMP-020 | Server authoritative cho mọi combat/progression/economy quan trọng |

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
19. Không cho hai pet endgame có tổng sức mạnh gấp đôi một pet.
20. Không tạo ID trùng, đổi ID cũ tùy tiện hoặc âm thầm sửa dependency.
21. Không triển khai các mục `TBD` bằng giả định không được ghi nhận.
22. Không đánh dấu tính năng `COMPLETE` khi chưa có test và xử lý multiplayer.

---

# PHẦN XV — BÁO CÁO BẮT BUỘC SAU MỖI GIAI ĐOẠN

Sau mỗi Phase, báo cáo theo mẫu:

| Trường | Nội dung |
|---|---|
| Phase | Giai đoạn vừa triển khai |
| Files Changed | Danh sách file đã sửa |
| Systems Implemented | Hệ thống đã hoàn thành |
| IDs Added | ID mới |
| IDs Changed | ID thay đổi và lý do |
| Deprecated Rules | Quy tắc cũ đã loại bỏ |
| Balance Changes | Thay đổi chỉ số |
| Tests Passed | Các test đã qua |
| Tests Failed | Các test lỗi |
| Known Issues | Lỗi đã biết |
| TBD | Câu hỏi chưa thể kết luận |
| Save Compatibility | Tương thích save cũ |
| Multiplayer Status | Kết quả test multiplayer |

Không được chỉ báo “đã hoàn thành” mà không nêu file, hệ thống và test cụ thể.

---

## KẾT LUẬN

Arcana World cần được cải thiện theo hướng **nhiều lựa chọn gameplay hơn nhưng ít cơ chế tự động chồng lấn hơn**.

- Passive phải tạo bản sắc, không trở thành nguồn spam.
- Weapon phải tạo phong cách chiến đấu, không chỉ tạo thêm chỉ số.
- Tool phải mở rộng sinh tồn, không xóa giá trị Vanilla.
- Enchant phải tạo build, nhưng chịu compatibility và stacking cap.
- Mana, Mastery, Profession, Pet và Machine phải cùng tuân thủ Shared Power Budget.
- Tất cả thay đổi phải được đồng bộ giữa SSOT, code, registry, recipe, worldgen và multiplayer behavior.

Tài liệu này là baseline triển khai. Nếu một chi tiết chưa được xác định, ghi rõ `TBD` và báo cáo; không tự bịa ra quyết định mới. Các `STARTING VALUE` phải được kiểm thử bằng dữ liệu thực tế trước khi được nâng trạng thái thành `LOCKED`.
