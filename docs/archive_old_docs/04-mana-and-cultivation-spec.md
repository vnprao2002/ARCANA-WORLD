# Arcana World — Đặc tả Mana và Tu luyện

**Trạng thái:** Đề xuất thiết kế cho prototype và playtest  
**Phiên bản mục tiêu:** Minecraft Java 1.21.1 · Fabric · Java 21  
**Liên quan:** [Game Design Document](01-game-design-document.md), [Tổng quan kiến trúc](00-architecture-and-index.md), [Skill Loadout và Vật phẩm Ma pháp](02-skill-loadout-and-magic-items.md)

> Các con số trong tài liệu này là mốc cân bằng ban đầu. Chúng cần được kiểm tra bằng combat prototype, thời lượng encounter, nhịp chơi solo/nhóm và dữ liệu playtest trước khi trở thành thông số chính thức.

## 1. Mục tiêu thiết kế

Mana là tài nguyên để sử dụng kỹ năng, còn tu luyện là quá trình dài hạn làm nhân vật vận hành Mạch Nguyên tốt hơn. Hai hệ thống này liên quan với nhau nhưng không được gộp thành một thanh số duy nhất.

Thiết kế cần đạt các mục tiêu sau:

1. Người chơi luôn hiểu mình còn bao nhiêu tài nguyên và vì sao Mana thay đổi.
2. Cạn Mana tạo ra quyết định chiến thuật: tiếp tục chiến đấu, rút lui, dùng vật phẩm hoặc chờ hồi phục.
3. Cảnh giới mới mở ra dung lượng và cách vận hành mới, không chỉ cộng một hệ số sát thương.
4. Thiên phú ban đầu tạo khác biệt ở giai đoạn đầu nhưng không khóa sức mạnh cuối game.
5. Mana tăng có giới hạn để cost kỹ năng, cooldown và vai trò vật phẩm vẫn giữ ý nghĩa.
6. Tiến trình phải do server xác thực và lưu được qua reconnect, chết hoặc đổi dimension.

## 2. Bốn lớp trạng thái Mana

### 2.1. Mana hiện tại — `currentMana`

Lượng Mana người chơi có thể tiêu ngay cho kỹ năng hoặc một số lệnh linh thú.

- Không được thấp hơn 0 hoặc cao hơn `maxMana`.
- Kỹ năng chỉ trừ Mana sau khi server xác nhận toàn bộ điều kiện cast hợp lệ.
- Request bị từ chối vì thiếu Mana không được tính là tiêu hao và không tạo tiến trình tu luyện.
- HUD hiển thị số nguyên đã làm tròn, nhưng trạng thái bên trong có thể giữ phần lẻ để hồi phục chính xác.

### 2.2. Dung lượng Mana — `maxMana`

Giới hạn Mana hiện tại. Đây là chỉ số tăng theo cảnh giới và tu luyện, nhưng phải nằm trong khoảng cho phép của cảnh giới đang sở hữu.

- Đột phá cảnh giới mở trần mới.
- Tu luyện trong cùng cảnh giới lấp dần khoảng trống giữa mức đầu và trần của cảnh giới.
- Ngủ, bình hồi Mana và hồi thụ động chỉ thay đổi `currentMana`, không tự tăng `maxMana`.

### 2.3. Thiên phú Mana — `manaTalent`

Thiên phú được xác định khi thức tỉnh, quyết định điểm xuất phát và tốc độ tiếp cận giới hạn của cảnh giới.

- Prototype đề xuất khoảng khởi đầu: **50–100 Mana tối đa**.
- Thiên phú thấp bắt đầu với ít Mana hơn hoặc cần nhiều tiến trình hơn để đạt trần cảnh giới.
- Thiên phú cao giúp chuẩn bị và vận hành kỹ năng thuận lợi sớm hơn, nhưng không được tự động vượt trần cảnh giới.
- Thiên phú không được dùng làm hệ số damage, HP hoặc crit ẩn.

### 2.4. Tiến trình tu luyện — `cultivationProgress`

Tiến trình tích lũy cho lần tăng Mana hoặc đột phá tiếp theo.

- Tiến trình đến từ việc sử dụng Mana hợp lệ, hoàn thành chu kỳ cạn–hồi phục, thiền định, nhiệm vụ, môi trường phù hợp và vật phẩm được thiết kế cho tu luyện.
- Hồi Mana thụ động không tự tạo tiến trình.
- Tiến trình cảnh giới, thành thạo từng hệ và cấp kỹ năng vẫn là ba trục riêng.

## 3. Chu trình sử dụng và hồi Mana

### 3.1. Khi dùng kỹ năng

Server kiểm tra theo thứ tự:

1. Kỹ năng đã mở khóa và thuộc hệ người chơi có thể vận hành.
2. `currentMana` đủ cho cost.
3. Cảnh giới, cooldown, mục tiêu, tầm, trạng thái và item/focus đều hợp lệ.
4. Trừ Mana và thực hiện hiệu ứng.
5. Ghi nhận lượng Mana tiêu hao thực tế cho chu kỳ tu luyện nếu hành động đó đủ điều kiện.

Không cho client gửi kết quả trừ Mana, lượng Mana mới hoặc tiến trình mới.

### 3.2. Hồi Mana thụ động

Baseline đề xuất đã nêu trong GDD:

- Khi `currentMana < maxMana`, hồi **1% `maxMana` mỗi 60 giây server**.
- `maxMana = 100` hồi 1 Mana/phút; `maxMana = 450` hồi 4,5 Mana/phút.
- Phần Mana lẻ được tích lũy nội bộ, không làm tròn mất ở mỗi lần tick.
- Mặc định không tính thời gian offline.
- Hồi dừng khi đầy Mana, không vượt `maxMana` và không tăng `cultivationProgress`.
- Kỹ năng channel có thể tạm dừng hồi; một khoảng trễ sau khi cast là tham số cân bằng có thể thử nghiệm sau.

Tốc độ 1%/phút có chủ đích rất chậm. Nó giúp người chơi hồi lại một phần giữa các encounter mà không thay thế bình Mana, giấc ngủ hoặc quyết định tìm địa điểm an toàn.

### 3.3. Các phương thức hồi khác

| Phương thức | Tác dụng đề xuất | Ảnh hưởng `maxMana` |
|---|---|---|
| Hồi thụ động | Hồi đều, chậm theo thời gian server | Không tăng |
| Bình hồi Mana | Hồi tức thời một lượng hiện tại | Không tăng |
| Ngủ thành công | Đưa `currentMana` về `maxMana` | Không tăng |
| Kỹ năng/hiệu ứng đặc biệt | Hồi theo cost và giới hạn của skill | Không mặc định tăng |
| Thiền định/địa điểm cộng hưởng | Tăng hiệu suất tu luyện hoặc hoàn thành chu kỳ hợp lệ | Chỉ tăng khi đạt mốc tu luyện |
| Đan dược/vật phẩm tu luyện | Tăng tiến trình hoặc hiệu suất theo điều kiện | Không tự bỏ qua trần cảnh giới |

## 4. Mức Mana dự kiến theo sáu cảnh giới

Bảng dưới dùng ba đường tham chiếu để minh họa: thiên phú thấp, trung bình và cao. Đây không phải ba class cố định. Mỗi người có thể tiến gần trần của cảnh giới bằng tu luyện và điều kiện phù hợp.

| Cảnh giới | Vai trò gameplay | Thiên phú thấp | Thiên phú trung bình | Thiên phú cao | Mức kỹ năng thường nên hướng tới |
|---|---|---:|---:|---:|---|
| **Khai Mạch** | Nhận biết Mạch Nguyên, học kỹ năng nhập môn | 50 | 75 | 100 | 5–20 Mana |
| **Ngưng Ấn** | Duy trì combo ngắn và kỹ năng tiện ích | 120 | 150 | 180 | 15–45 Mana |
| **Lập Văn** | Build bắt đầu có nhánh chuyên sâu | 220 | 270 | 320 | 30–90 Mana |
| **Dựng Vực** | Vận hành vùng tác động và kỹ năng phối hợp | 380 | 450 | 520 | 60–160 Mana |
| **Thiên Biến** | Xử lý encounter lớn, reaction cao cấp | 620 | 720 | 820 | 100–280 Mana |
| **Pháp Tắc** | Giới hạn vận hành của build cuối game | 1.000 | 1.200 | 1.400 | 180–500 Mana |

### 4.1. Mức tăng giữa các cảnh giới

Nếu theo đường trung bình, dung lượng Mana thay đổi dự kiến như sau:

| Chuyển cảnh giới | Mana trước | Mana sau | Tăng dự kiến | Ý nghĩa |
|---|---:|---:|---:|---|
| Khai Mạch → Ngưng Ấn | 75 | 150 | +75 | Có thể dùng kỹ năng cơ bản liên tục trong encounter ngắn |
| Ngưng Ấn → Lập Văn | 150 | 270 | +120 | Bắt đầu phối hợp kỹ năng và giữ tài nguyên cho phản ứng |
| Lập Văn → Dựng Vực | 270 | 450 | +180 | Đủ ngân sách cho vùng tác động hoặc combo có điều kiện |
| Dựng Vực → Thiên Biến | 450 | 720 | +270 | Cho phép tham gia encounter dài mà vẫn cần quản lý hồi phục |
| Thiên Biến → Pháp Tắc | 720 | 1.200 | +480 | Mở cost cao và kỹ năng cuối nhánh, không biến thành spam vô hạn |

Mức tăng không nên được trao toàn bộ chỉ vì người chơi bấm nút đột phá. Một lần đột phá nên gồm:

1. Đạt đủ `cultivationProgress`.
2. Hoàn thành nhiệm vụ hoặc thử thách thể hiện cơ chế mới.
3. Có tài nguyên hoặc điều kiện môi trường phù hợp.
4. Tăng trần Mana và đặt người chơi vào khoảng đầu của cảnh giới mới.

### 4.2. Tăng trong cùng một cảnh giới

Mỗi cảnh giới có thể chia thành năm tiểu bậc: Sơ kỳ, Trung kỳ, Hậu kỳ, Đỉnh phong và Viên mãn. Tiểu bậc không nhân damage trực tiếp.

- Mỗi tiểu bậc tăng một phần nhỏ `maxMana` trong khoảng cho phép của cảnh giới.
- Khoảng tăng nên nhỏ hơn phần tăng khi đột phá, ví dụ 4–8% khoảng Mana còn thiếu của cảnh giới.
- 20% tiến trình cuối cùng nên yêu cầu điều kiện hệ, biome, nhiệm vụ hoặc vật phẩm thay vì chỉ đứng chờ.
- Khi đạt trần cảnh giới, tiếp tục tiêu hao skill rẻ không tạo thêm Mana vô hạn.

## 5. Công thức đề xuất

### 5.1. Mức Mana theo khoảng cảnh giới

Với mỗi cảnh giới, định nghĩa một khoảng `[M_min, M_cap]`. Mana hiện tại của người chơi trong khoảng đó có thể tính theo tiến trình cảnh giới:

`maxMana = M_min + (M_cap - M_min) × tierProgress`

Trong đó `tierProgress` nằm từ 0 đến 1 và được xác nhận ở server. `manaTalent` điều chỉnh điểm bắt đầu và tốc độ nhận tiến trình, không phá `M_cap`.

### 5.2. Tiến trình từ Mana đã tiêu hao

Một chu kỳ hợp lệ có thể dùng công thức:

`cycleProgress = manaSpent / maxManaAtCycleStart × baseProgress × modifiers`

Các modifier có thể đến từ biome, thiền định, vật phẩm hoặc nhiệm vụ. Hồi thụ động chỉ giúp hoàn thành phần hồi phục của chu kỳ; nó không biến mỗi phút thành một lần tăng chỉ số.

### 5.3. Giới hạn cost kỹ năng

Mana tối đa chỉ có ý nghĩa nếu cost kỹ năng tăng theo vai trò và cảnh giới:

- Kỹ năng nhập môn tiêu tốn khoảng 5–20 Mana.
- Kỹ năng phổ thông giữa game tiêu tốn khoảng 30–160 Mana.
- Kỹ năng cuối nhánh hoặc vùng lớn có thể tiêu tốn 180–500 Mana.
- Kỹ năng mạnh phải có thêm cooldown, thời gian niệm, điều kiện mục tiêu, nguy cơ hoặc giới hạn cộng dồn.

Không dùng `maxMana` để giải quyết mọi vấn đề cân bằng. Một kỹ năng quá mạnh vẫn cần cost, cooldown và counterplay riêng.

## 6. Có nên cho Mana tăng vô hạn không?

### Quyết định đề xuất: không tăng Mana thô vô hạn

Mana nên có **trần theo từng cảnh giới** và trần cuối game. Cho `maxMana` tăng không giới hạn sẽ gây các vấn đề sau:

- Cost kỹ năng cũ nhanh chóng trở nên vô nghĩa.
- Người chơi lâu năm có thể spam kỹ năng mà không cần quản lý tài nguyên.
- Encounter, boss và cooldown phải liên tục tăng để theo kịp một chỉ số không có điểm dừng.
- Multiplayer khó cân bằng giữa người mới, người cũ và build hỗ trợ.
- Vật phẩm hồi Mana, địa điểm tu luyện và lựa chọn rút lui mất vai trò.
- Người chơi có động cơ farm kỹ năng rẻ hoặc đứng yên để khai thác tiến trình.

### Mô hình nên dùng: trần cứng theo cảnh giới, lợi ích mềm sau trần

1. **Trần cứng cảnh giới:** bảng sáu cảnh giới quyết định khoảng Mana tối đa.
2. **Trần mềm trong cảnh giới:** sau khoảng 80% tiến trình, mỗi điểm Mana thêm cần điều kiện khó hơn.
3. **Trần cuối game:** Pháp Tắc giữ trong khoảng đề xuất 1.000–1.400 Mana cho baseline.
4. **Phát triển sau trần:** chuyển sang chỉ số khác có giới hạn, như kiểm soát Mana, hiệu suất vận hành, thời gian channel, chất lượng reaction hoặc khả năng giữ Mana khi bị gián đoạn.
5. **Tăng tạm thời:** overcharge từ vật phẩm, pháp khí hoặc địa điểm có thể tạo một phần dự trữ tạm thời, hết encounter thì mất; không biến thành `maxMana` vĩnh viễn.

Như vậy người chơi vẫn có mục tiêu dài hạn sau Pháp Tắc nhưng sức mạnh không phình ra vô hạn theo một thanh số.

## 7. Thiên phú thấp, trung bình và cao

| Loại thiên phú | Điểm mạnh | Điểm yếu | Nguyên tắc cân bằng |
|---|---|---|---|
| Thấp | Có thể nhận thêm giá trị từ item, biome và tu luyện đúng hướng | Giai đoạn đầu ít lần cast liên tiếp | Trần cảnh giới vẫn có thể đạt gần mức chung |
| Trung bình | Điểm xuất phát cân bằng, dễ dùng để làm baseline | Không có lợi thế cực đoan | Dùng làm chuẩn cho cost và encounter prototype |
| Cao | Mở đầu thuận lợi, ít phải dừng giữa encounter | Lợi thế giảm dần khi tiến tới trần cảnh giới | Không vượt trần chỉ nhờ roll thiên phú |

Thiên phú thấp không được trở thành lựa chọn bị loại bỏ. Khoảng cách nên rõ ở đầu game nhưng thu hẹp qua nhiệm vụ, kỹ năng tu luyện, địa điểm cộng hưởng và trang bị. Thiên phú cao cũng không được thay thế hiểu biết cơ chế hoặc build hợp lý.

## 8. Chống khai thác và persistence

- Chỉ Mana tiêu hao sau cast hợp lệ mới được ghi nhận.
- Không cộng tiến trình từ request bị từ chối, hoàn tiền, packet lặp hoặc client tự gửi trạng thái.
- Một chu kỳ cạn–hồi phục phải có transaction/state rõ để reconnect không nhận thưởng hai lần.
- Có giới hạn tiến trình theo khoảng thời gian hoặc theo loại hành động khi prototype phát hiện farm kỹ năng rẻ.
- Hồi offline mặc định không được tính; nếu thêm sau này phải có giới hạn server.
- `currentMana`, `maxMana`, `manaTalent`, `cultivationProgress`, trạng thái chu kỳ và schema version phải được lưu/migrate cùng `PlayerArcanaData`.
- Client chỉ hiển thị dự đoán và phản hồi; server là nguồn chuẩn cho Mana, tiến trình và đột phá.

## 9. Chỉ số cần playtest

Trước khi chốt con số, cần đo:

1. Người chơi Khai Mạch có dùng được kỹ năng nhập môn đủ nhiều để học cơ chế mà không hết Mana ngay không.
2. Thời gian hồi 1%/phút có tạo khoảng chờ khó chịu giữa hai encounter không.
3. Một bình Mana có giá trị rõ nhưng không làm hồi thụ động vô nghĩa không.
4. Người chơi trung bình đạt từng cảnh giới sau bao nhiêu giờ chơi và bao nhiêu chu kỳ tiêu hao–hồi phục.
5. Cost kỹ năng cuối nhánh so với Mana trung bình của cảnh giới có giữ được lựa chọn chiến thuật không.
6. Chênh lệch thiên phú thấp/cao trong solo và nhóm có ảnh hưởng quá lớn đến vai trò không.
7. Pháp Tắc có đủ mục tiêu dài hạn khi Mana thô đã đạt trần không.

## 10. Quyết định tạm thời

- Mana hiện tại và Mana tối đa là hai trạng thái khác nhau.
- Mana tự hồi rất chậm ở mức đề xuất 1% `maxMana` mỗi 60 giây server.
- Sáu cảnh giới dùng các khoảng Mana tăng dần; bảng trong mục 4 là baseline.
- `maxMana` không tăng vô hạn; Pháp Tắc có trần cuối game.
- Sau trần, ưu tiên phát triển hiệu suất, kiểm soát và tương tác thay vì thêm Mana thô.
- Mọi con số cần được kiểm tra bằng playtest trước khi triển khai chính thức.
