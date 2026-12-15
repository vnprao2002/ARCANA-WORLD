# Arcana World — Skill Loadout và Vật phẩm Ma pháp

**Trạng thái:** Đặc tả thiết kế bổ sung  
**Liên quan:** [Game Design Document](01-game-design-document.md), Magic System Bible, Skill Catalog, Item Catalog, Technical Architecture  
**Mục đích:** Tách rõ hệ ma pháp, bộ kỹ năng và vật phẩm để combat không biến thành quản lý túi đồ, đồng thời làm cho vũ khí, công cụ, giáp và cổ vật có vai trò gameplay thực sự.

## Mục lục

1. [Nguyên tắc ba lớp](#1-nguyên-tắc-ba-lớp)
2. [Hệ ma pháp và thư viện kỹ năng](#2-hệ-ma-pháp-và-thư-viện-kỹ-năng)
3. [Bộ kỹ năng và phím kích hoạt](#3-bộ-kỹ-năng-và-phím-kích-hoạt)
4. [Các nhóm item](#4-các-nhóm-item)
5. [Ví dụ Kiếm Lửa và Cuốc Lửa](#5-ví-dụ-kiếm-lửa-và-cuốc-lửa)
6. [Elemental Affinity](#6-elemental-affinity)
7. [Build và giá trị cuối game](#7-build-và-giá-trị-cuối-game)
8. [Luồng server](#8-luồng-server)
9. [Kiến trúc kỹ thuật](#9-kiến-trúc-kỹ-thuật)
10. [Kiểm thử và quyết định](#10-kiểm-thử-và-quyết-định)

## 1. Nguyên tắc ba lớp

Không biến toàn bộ skill thành item. Nếu làm vậy, người chơi có nhiều hệ sẽ phải mang hàng chục vật phẩm, đổi hotbar liên tục và mất nhịp combat. Cũng không tách skill khỏi item hoàn toàn, vì vũ khí, công cụ và cổ vật cần thay đổi cách người chơi khai thác phép thuật.

Arcana World dùng ba lớp:

| Lớp | Trách nhiệm | Ví dụ |
|---|---|---|
| **Hệ ma pháp** | Quyết định người chơi có thể học và dùng loại phép nào | Hỏa, Thủy, Thổ, Lôi, Hỗn mang |
| **Bộ kỹ năng** | Quyết định hành động nào được mang vào trận và kích hoạt bằng phím | Hỏa Đạn, Thủy Nhận, Thạch Giáp |
| **Trang bị/vật phẩm** | Thay đổi, cường hóa hoặc bổ sung cách sử dụng skill và tương tác thế giới | Kiếm Lửa, Cuốc Lửa, Nhẫn Lôi, La Bàn Linh Năng |

Quy tắc thiết kế: **hệ quyết định tiềm năng, skill quyết định hành động, item quyết định cách khai thác tiềm năng**.

Item không được biến người không có hệ thành người sở hữu đầy đủ progression của hệ đó. Ngược lại, item cũng không được vô dụng chỉ vì người chơi roll hệ khác; chức năng cơ bản vẫn phải hoạt động, còn cộng hưởng sâu cần đúng hệ, skill, cảnh giới hoặc điều kiện.

## 2. Hệ ma pháp và thư viện kỹ năng

Mỗi nhân vật có một danh sách các hệ đã thức tỉnh và một thư viện skill đã học. Hai dữ liệu này khác nhau:

- Sở hữu Hỏa cho phép học skill Hỏa khi đáp ứng cảnh giới, tài nguyên và nhiệm vụ.
- Học Hỏa Đạn không có nghĩa người chơi được dùng mọi skill Hỏa khác.
- Skill đã học không tự động hoạt động nếu bị gỡ khỏi loadout.
- Item có thể sửa thuộc tính hoặc mở biến thể, nhưng không cấp quyền học skill chưa đủ điều kiện.

Ví dụ nhân vật có Hỏa và Thủy có thể học 12 skill Hỏa và 10 skill Thủy, nhưng chỉ chọn một số skill vào loadout. Khi cầm Kiếm Lửa, skill Hỏa có modifier cận chiến; khi cầm Trượng Nước, skill Thủy nhận modifier điều khiển Dòng Chảy; khi cầm Cuốc Lửa, nhân vật mở tương tác khai thác mà không cần biến Cuốc Lửa thành một skill chiến đấu.

Mỗi `SkillDefinition` cần có ít nhất:

- `skill_id`, `school_id`, category, tier, rarity và role.
- Điều kiện học: cảnh giới, thành thạo hệ, nhiệm vụ, tài nguyên.
- Điều kiện dùng: mana, cooldown, trạng thái, weapon/focus requirement.
- Loadout tags và slot type.
- Item affinity tags có thể ảnh hưởng.
- Behavior key để server xử lý thuật toán.
- Modifier hợp lệ và cap cộng dồn.
- VFX/audio event key cho client.
- Test cases cho thiếu mana, sai item, sai tầm, packet lặp và reconnect.

## 3. Bộ kỹ năng và phím kích hoạt

### 3.1. Slot ban đầu

Người chơi không bị giới hạn vào đúng bốn skill. Cấu hình ban đầu đề xuất:

| Nhóm | Slot | Vai trò |
|---|---:|---|
| Kỹ năng chiến đấu thường | 6 | Tấn công, khống chế, phòng thủ, di chuyển hoặc hỗ trợ |
| Tối thượng | 1 | Kỹ năng quyết định, hồi chiêu dài, điều kiện rõ |
| Tiện ích | 1 | Dịch chuyển, lá chắn, triệu hồi, dò tìm hoặc tương tác môi trường |
| Tổng | 8 | Giới hạn chung cho loadout chiến đấu |

Có thể mở thêm slot qua progression nhưng không mở quá nhiều ở đầu game. Slot mới phải được đánh giá cùng HUD, số phím, thời gian phản ứng và tải server. Mở slot không được là cách duy nhất để tăng sức mạnh cuối game.

### 3.2. Keybind

Các phím sau chỉ là mặc định minh họa và phải tùy chỉnh được:

| Phím | Skill minh họa |
|---|---|
| Q | Hỏa Đạn |
| E | Thủy Nhận |
| R | Lôi Kích |
| F | Phong Bộ |
| Z | Thạch Giáp |
| X | Hỏa Vực |
| C | Thủy Khiên hoặc tiện ích |
| V | Tối thượng |

Input sử dụng hệ thống keybind của Minecraft/Fabric, có xử lý phím trùng, phím chưa gán và thiết bị ít phím. UI phải hiển thị phím hiện tại bằng binding động, không ghi cứng Q/E/R/F trong tooltip.

Keybind chỉ trỏ tới slot/loadout. Nó không phải skill ID và không được gửi lên server như bằng chứng quyền sử dụng. Client gửi skill ID/slot context theo loadout hiện tại; server kiểm tra lại.

### 3.3. Quy tắc loadout

- Có thể chọn skill từ bất kỳ hệ nào đã sở hữu và đã học.
- Không cần dùng đủ slot của một hệ mới được dùng skill hệ đó.
- Skill có thể yêu cầu vũ khí hoặc vật dẫn cụ thể nếu thiết kế cần.
- Skill bị khóa phải nêu lý do: chưa học, sai cảnh giới, sai hệ, thiếu item, thiếu resource hoặc đang cooldown.
- Đổi item không xóa skill khỏi slot; UI chuyển trạng thái `available`, `modified`, `requires_focus` hoặc `blocked`.
- Người có nhiều hệ vẫn chỉ dùng số slot chung, không có năm lần hotbar.

### 3.4. Preset và đổi giữa trận

Cho phép lưu 2–3 preset:

- **Săn quái:** damage ổn định, khống chế một mục tiêu, hồi phục và dò dấu.
- **Đánh boss:** phòng thủ, né, phá nhịp, tối thượng và reaction đã chuẩn bị.
- **Khám phá/khai thác:** cơ động, dò tài nguyên, tương tác block, lá chắn và công cụ.

Đổi preset chỉ ở nơi an toàn hoặc khi không trong combat, có thời gian chuẩn bị hợp lý. Server quyết định trạng thái combat. Không cho đổi toàn bộ kỹ năng giữa lúc bị đánh để liên tục khắc chế mọi tình huống.

## 4. Các nhóm item

Không phải món nào cũng cần hệ ma pháp. Mọi item có chức năng cơ bản của loại item; affinity mở thêm tương tác.

### Nhóm A — Vũ khí dẫn truyền ma pháp

Ví dụ: Kiếm Lửa, Thương Sét, Dao Găm Bóng Tối, Trượng Nước.

- Gây sát thương và có công dụng cơ bản của vũ khí.
- Có thể truyền nguyên tố vào đòn đánh nếu đã khai báo.
- Tăng hiệu quả hoặc mở biến thể của skill phù hợp.
- Có thể đổi nhịp đánh, tầm, hướng hoặc điều kiện sử dụng.

Người không có Hỏa vẫn cầm được Kiếm Lửa và dùng chức năng cơ bản. Họ không nhận toàn bộ cộng hưởng Hỏa nếu chưa có ownership/skill/điều kiện. Item không được trở thành đường tắt lấy toàn bộ bộ kỹ năng.

### Nhóm B — Công cụ có ma pháp

Ví dụ: Cuốc Lửa, Rìu Thực Vật, Xẻng Thổ, Cuốc Chim Không Gian.

- Cuốc Lửa nung một số quặng đủ điều kiện.
- Rìu Thực Vật hỗ trợ gỗ, cây hoặc hạt giống theo bảng tương tác.
- Xẻng Thổ tạo bậc đất hoặc đào vùng nhỏ theo giới hạn.
- Cuốc Chim Không Gian lấy block đặc biệt khi có điều kiện không gian/điểm neo.

Hiệu ứng phải có giới hạn, tương thích rõ với Fortune/Silk Touch và không được tạo tài nguyên vô hạn trong máy đào tự động.

### Nhóm C — Giáp và phụ kiện cộng hưởng

Ví dụ: Giáp Hỏa, Nhẫn Lôi, Vòng Cổ Thủy, Phù Hiệu Hỗn Nguyên.

- Tăng hiệu quả một nhóm skill.
- Giảm cost mana trong điều kiện rõ.
- Tăng kháng damage hoặc trạng thái.
- Tạo hiệu ứng khi đủ bộ với cap cộng dồn.
- Mở cách kết hợp hai hệ.

Ưu tiên thay đổi cách chơi, như tăng thời lượng lá chắn hoặc đổi thuộc tính reaction, thay vì chỉ cộng phần trăm damage.

### Nhóm D — Cổ vật và vật phẩm chức năng

Ví dụ: Lõi Nguyên Tố, Ấn Cộng Hưởng, Bùa Dẫn Truyền, La Bàn Linh Năng.

- Thay đổi một thuộc tính skill trong giới hạn.
- Mở reaction nguyên tố.
- Tăng hiệu quả khai thác hoặc dò tìm.
- Phát hiện sinh vật/tài nguyên.
- Hỗ trợ thức tỉnh hoặc tiến hóa.

Cổ vật đa hệ tạo build đặc biệt mà không cần thêm hệ ma pháp. Điều kiện activation phải khó hơn item chuyên hệ và có cap để item chuyên hệ vẫn có giá trị.

## 5. Ví dụ Kiếm Lửa và Cuốc Lửa

### 5.1. Kiếm Lửa — `arcanaworld:flamebound_sword`

**Loại:** vũ khí dẫn truyền. **Hệ tương thích:** `fire`.

Chức năng cơ bản:

- Gây sát thương cận chiến.
- Có thể gây bỏng ngắn khi hit hợp lệ.
- Có hiệu ứng lửa nhẹ khi đánh trúng.

Khi người chơi có Hỏa hệ:

- Đòn đánh tích tụ Nhiệt.
- Skill Hỏa nhận modifier cận chiến của kiếm.
- Biến thể skill có thể mở khi đạt cấp cộng hưởng, cảnh giới và skill level.

Khi người chơi không có Hỏa hệ:

- Chức năng cơ bản vẫn hoạt động.
- Không nhận đầy đủ cộng hưởng Hỏa.
- Có thể dùng lõi/vật dẫn khác để kích hoạt một phần hiệu ứng nếu item profile cho phép.

Kiếm Lửa vì thế không vô dụng với build khác hệ, nhưng Hỏa chuyên sâu vẫn có lý do chọn nó.

### 5.2. Cuốc Lửa — `arcanaworld:ember_pickaxe`

**Loại:** công cụ khai thác.

Chức năng cơ bản là khai thác như cuốc tương ứng và tiêu hao độ bền bình thường. Khả năng ma pháp:

- Quặng trong danh sách cho phép rơi sản phẩm đã nung.
- Tiêu hao mana hoặc năng lượng dự trữ nếu thiết kế yêu cầu.
- Nâng cấp giảm hao mòn hoặc mở thêm khoáng sản.

Giới hạn:

- Không nung mọi block.
- Không nhân đôi sản phẩm.
- Có quy tắc riêng với Fortune/Silk Touch.
- Không kích hoạt vô hạn trong máy đào tự động.
- Không xử lý block ngoài danh sách hoặc khi server không xác minh được người khai thác.

Server xử lý drop đúng một lần, phân biệt quặng có thể nung, block phải giữ nguyên với Silk Touch và block không được xử lý.

## 6. Elemental Affinity

`ItemAffinity` là lớp dữ liệu chung để quản lý hàng trăm item. Đây là tên kiến trúc đề xuất, không phải API có sẵn của Fabric.

### 6.1. Dữ liệu item

Mỗi item có thể khai báo:

- `compatible_schools`.
- `base_resonance`.
- `affected_skills`.
- `activation_conditions`.
- `passive_effects`.
- `upgrade_tier`.
- `stacking_rules`.
- `environment_interactions`.
- `server_validation_key`.

Điều kiện có thể gồm ownership hệ, skill level, cảnh giới, trạng thái, địa hình, slot item, resource, thời gian hoặc loại block/entity.

### 6.2. Các cấp cộng hưởng

| Cấp | Ý nghĩa |
|---|---|
| Không tương thích | Chức năng cơ bản |
| Cộng hưởng | Hiệu ứng bổ sung nhỏ |
| Đồng điệu | Tăng hiệu quả hoặc đổi thuộc tính skill |
| Cộng hưởng sâu | Mở biến thể, reaction hoặc hiệu ứng đặc biệt |

Không phải item nào cần đủ bốn cấp. Item phổ thông có thể chỉ có một hoặc hai cấp. Cấp cộng hưởng không đồng nghĩa rarity và không được là damage multiplier ẩn.

### 6.3. Bảng mẫu

| Item | Hệ phù hợp | Hiệu ứng cơ bản | Cộng hưởng |
|---|---|---|---|
| Kiếm Lửa | Hỏa | Sát thương cận chiến | Tăng tích tụ Nhiệt |
| Cuốc Lửa | Hỏa | Khai thác block | Nung quặng phù hợp |
| Trượng Nước | Thủy | Vật dẫn phép | Tăng hiệu quả skill Thủy |
| Giáp Thổ | Thổ | Phòng thủ | Tăng hiệu quả lá chắn Thổ |
| Nhẫn Lôi | Lôi | Phụ kiện | Tăng tích Điện |
| Cổ vật Hỗn Nguyên | Nhiều hệ | Hỗ trợ cộng hưởng | Mở reaction khi đủ điều kiện |

## 7. Build và giá trị cuối game

Item cùng hệ tạo cộng hưởng dễ hơn, nhưng item khác hệ vẫn có giá trị:

| Build | Hướng chơi |
|---|---|
| Hỏa + Kiếm Lửa | Cận chiến, tích Nhiệt, đốt và burst |
| Hỏa + Trượng Lửa | Tầm xa, vùng sát thương, kiểm soát khoảng cách |
| Thủy + Kiếm Lửa | Vũ khí lửa cơ bản, build lai qua reaction đã mở |
| Thổ + Giáp Thổ | Chống chịu, địa hình, bảo vệ đội |
| Thực vật + Rìu Thực Vật | Thu thập, bẫy và kiểm soát môi trường |

Hệ phổ thông giữ giá trị cuối game nhờ skill sâu, item chuyên biệt, reaction, địa hình và nhiều cách chuyên môn hóa. Không cần làm vũ khí Hỏa có damage lớn hơn chỉ vì người chơi có Hỏa.

## 8. Luồng server

### 8.1. Cast skill

1. Client đọc keybind và gửi `skill_cast_request` gồm skill ID, slot context, hướng ngắm/target hint và nonce.
2. Server xác minh skill đã học, hệ đã sở hữu và skill nằm trong loadout.
3. Server kiểm tra slot, item/focus requirement, mana, cooldown, cảnh giới, tầm, line of sight, trạng thái và rate limit.
4. Server đọc item đang cầm, tra `ItemAffinity` và tính cộng hưởng hợp lệ.
5. Server tính damage, reaction, Nhiệt/Điện/trạng thái theo công thức authoritative.
6. Server áp dụng kết quả, ghi resource/cooldown và tạo sequence id.
7. Server gửi event tối thiểu để client dựng animation, VFX và audio.

Client không gửi damage cuối, mức cộng hưởng tự chọn, Nhiệt, Điện, loot hoặc hit result. Target hint chỉ là gợi ý; server kiểm tra lại.

### 8.2. Mining interaction

1. Server xác minh block break, vị trí, tool, quyền, khoảng cách và trạng thái block.
2. Server tra `MiningInteraction` của Cuốc Lửa, danh sách block, Silk Touch, Fortune, độ bền và mana/energy.
3. Server quyết định drop đúng một lần.
4. Server áp dụng hao mòn/resource và gửi feedback client.

Luồng khai thác dùng `MiningInteractionService`, không chạy qua `CombatService`, dù có thể chia sẻ resolver affinity và progression.

## 9. Kiến trúc kỹ thuật

| Thành phần | Trách nhiệm |
|---|---|
| `MagicSchoolComponent` | Hệ đã thức tỉnh, rarity, progression, schema version |
| `SkillDefinition` | Dữ liệu skill, requirement, cost, cooldown, behavior key |
| `SkillLoadout` | Slot, skill ID, preset, keybind mapping và trạng thái |
| `ItemAffinity` | Tương thích, resonance, skill ảnh hưởng, stacking cap |
| `MagicInteractionService` | Giải quyết skill–school–item, modifier và reaction |
| `MiningInteractionService` | Công cụ ma pháp, block break, drop và chống lặp |
| `CombatService` | Damage, status, target validation, hit và cooldown |
| `ProgressionService` | Cảnh giới, thành thạo, hệ số tu luyện và unlock |
| `EquipmentService` | Slot, set bonus, passive và stacking |
| `NetworkPayloads` | Codec/payload, nonce, sequence, rate limit |
| `ClientSkillInput` | Keybind và gửi intent; không tính gameplay |
| `ClientEffectDispatcher` | VFX/audio/animation từ event hợp lệ, có cap |

Đây là ranh giới trách nhiệm, không phải cam kết tên class cuối. Không đặt damage formula trong UI, không để renderer quyết định affinity và không tin state do client gửi.

## 10. Kiểm thử và quyết định

### 10.1. Test bắt buộc

- Skill đã học nhưng item không tương thích.
- Skill yêu cầu vật dẫn nhưng item bị đổi giữa lúc niệm.
- Item tương thích nhưng người chơi chưa sở hữu hệ.
- Hai item cùng cộng hưởng và stacking cap.
- Nhiều hệ trong cùng loadout nhưng vẫn đúng số slot.
- Đổi preset ngoài và trong giao tranh.
- Packet cast lặp, nonce cũ, damage giả hoặc skill chưa học.
- Cuốc Lửa với Fortune, Silk Touch, block sai, tool hỏng và chunk unload.
- Reconnect sau cast/block break không nhân đôi cooldown, drop hoặc resource.
- Nhiều người dùng item cộng hưởng cùng lúc và giới hạn particle/entity.

### 10.2. Quyết định đã chốt

- Skill được kích hoạt bằng phím và nằm trong loadout; item không phải skill consumable.
- Loadout ban đầu gồm 6 skill thường, 1 tối thượng và 1 tiện ích.
- Có 2–3 preset nhưng không đổi giữa combat.
- Bốn nhóm item là vũ khí dẫn truyền, công cụ ma pháp, giáp/phụ kiện và cổ vật/chức năng.
- Item có chức năng cơ bản độc lập, cộng hưởng theo `ItemAffinity`.
- Server xử lý cast và mining interaction; client chỉ gửi intent và dựng phản hồi.

### 10.3. Giả định cần playtest

- Tám slot đủ linh hoạt mà không làm HUD/input quá tải.
- Hai hoặc ba preset đủ cho săn quái, boss và khám phá.
- Bốn cấp affinity phù hợp với item đa dạng; item nhỏ dùng ít cấp hơn.
- Người không có hệ vẫn nhận giá trị cơ bản từ item nhưng không lách được progression.

### 10.4. Liên kết phải cập nhật

- Skill Catalog thêm weapon/focus requirement, affected affinity, modifier và test case.
- Item Catalog dùng cùng `school_id`, `skill_id`, `affinity_tier` và stacking rule.
- Data Schema thêm `SkillLoadout`, `ItemAffinity`, `MiningInteraction` và cast/break result.
- UI/UX mô tả keybind, slot state, preset, tooltip cộng hưởng và trạng thái không tương thích.
- Technical Architecture giữ server-authoritative/rate limit cho cast và mining.
- Asset Manifest theo dõi icon/model/VFX/SFX cho item và từng trạng thái cộng hưởng.

### Tài liệu tiếp theo

Skill Catalog sẽ dùng Kiếm Lửa và loadout Hỏa–Thủy làm mẫu. Item Catalog sẽ đặc tả `flamebound_sword` và `ember_pickaxe` với recipe, durability, affinity và test case. Technical Architecture/Data Schema sẽ chuyển các lớp đề xuất thành payload, codec và migration plan đúng Minecraft/Fabric 1.21.1 sau khi khóa dependency M0.
