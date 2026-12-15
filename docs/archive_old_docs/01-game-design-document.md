# Arcana World — Game Design Document

**Trạng thái:** Bản thiết kế nền  
**Liên quan:** [Tổng quan kiến trúc](00-architecture-and-index.md), [Skill Loadout và Vật phẩm Ma pháp](02-skill-loadout-and-magic-items.md), Lore/World Bible, Magic System Bible, Progression, Combat  
**Quy ước:** Mọi con số bên dưới là giá trị khởi đầu để dựng prototype và playtest, không phải cân bằng đã xác nhận.

## Mục lục

1. [Trải nghiệm cốt lõi](#1-trải-nghiệm-cốt-lõi)
2. [Người chơi và thế giới](#2-người-chơi-và-thế-giới)
3. [Vòng lặp gameplay](#3-vòng-lặp-gameplay)
4. [Combat và phép thuật](#4-combat-và-phép-thuật)
5. [Phát triển nhân vật](#5-phát-triển-nhân-vật)
6. [Khám phá, chế tạo và săn quái](#6-khám-phá-chế-tạo-và-săn-quái)
7. [Linh thú](#7-linh-thú)
8. [Multiplayer và độ khó](#8-multiplayer-và-độ-khó)
9. [Mục tiêu theo thời hạn chơi](#9-mục-tiêu-theo-thời-hạn-chơi)
10. [Giả định, câu hỏi mở và bước kế tiếp](#10-giả-định-câu-hỏi-mở-và-bước-kế-tiếp)

## 1. Trải nghiệm cốt lõi

Arcana World đặt người chơi vào vai một người bình thường sống trong một xã hội hiện đại nơi ma pháp đã được công khai và được nghiên cứu, cấp phép, giao dịch và ứng dụng. Người chơi không chọn lớp nhân vật cố định lúc tạo thế giới. Thay vào đó, họ tiếp xúc với hệ thống thức tỉnh, vượt qua nghi thức hoặc quy trình phù hợp, rồi hình thành một trường phái chủ đạo bằng việc học và sử dụng kỹ năng. Nguồn gốc đầu tiên của ma pháp vẫn để mở; bí mật của thế giới nằm ở cách các cá nhân, doanh nghiệp và tổ chức sử dụng nó cùng những hậu quả phát sinh.

Trải nghiệm cần cho người chơi cảm giác: “mình hiểu được một sức mạnh mới và dùng nó để giải quyết vấn đề khác trước đây”. Tăng cấp không chỉ cộng sát thương. Người chơi mở thêm cách di chuyển, phòng thủ, kiểm soát khu vực, tương tác môi trường và phối hợp kỹ năng. Vũ khí và giáp định hình nhịp đánh và khả năng sống sót; phép thuật tạo lựa chọn; vật liệu và cổ vật tạo mục tiêu khám phá.

### Nguyên tắc trải nghiệm

- **Đọc được trước khi phạt:** đòn quái và boss nguy hiểm có tín hiệu hình/âm thanh và khoảng phản ứng.
- **Lựa chọn có đánh đổi:** phép mạnh có chi phí, hồi chiêu, thời gian niệm, nguy cơ hoặc điều kiện sử dụng.
- **Mỗi hệ giải quyết một vấn đề:** không có một hệ tối ưu cho mọi mục tiêu.
- **Thưởng cho khám phá:** vật liệu và kiến thức quan trọng không chỉ rơi từ một nguồn lặp đơn điệu.
- **Vanilla vẫn hữu ích:** đào, xây, né tránh, cung, khiên và địa hình Minecraft vẫn có giá trị.
- **Chơi cùng nhau có lợi:** vai trò hỗ trợ/khống chế/phòng thủ có giá trị, nhưng không bắt buộc phải có đội hình cố định.

## 2. Người chơi và thế giới

### Thức tỉnh năng lực

Năng lượng huyền bí, tạm gọi là **Mạch Nguyên**, được xã hội hiện đại quan sát như một dạng năng lượng/tương thích có thể đo một phần nhưng chưa được giải thích hoàn toàn. Nó xuất hiện trong con người, vật liệu, thiết bị, sinh vật, môi trường và các hiện tượng dị thường. Không chốt rằng nó là tàn dư của một biến cố cổ đại; nguồn gốc đó là một giả thuyết lore để mở. Nơi Mạch Nguyên biến động có thể gây sự cố thiết bị, thay đổi môi trường và khiến sinh vật phát triển khả năng đặc biệt.

Người chơi thức tỉnh bằng một nghi thức trong phần mở đầu: tìm một dấu tích năng lượng, thu thập ba thành phần thông thường từ khám phá/khai thác/đánh quái, rồi kích hoạt vật dẫn tại một điểm an toàn. Nghi thức không khóa người chơi vào đúng một hệ. Nó mở khả năng cảm nhận Mạch Nguyên và cho phép học hệ đầu tiên sau khi người chơi hoàn thành một thử thách nhập môn. Hệ thống tránh cho quái mạnh xuất hiện trước khi người chơi có cách tự vệ.

### Vì sao có nhiều hệ phép thuật

Hai mươi nhánh là các **phương thức tương tác** với Mạch Nguyên chứ không phải hai mươi nguồn năng lượng rời nhau. Một số định hình vật chất/hiện tượng (Nguyên tố), một số làm việc với dấu vết và biến đổi (U ảnh), một số điều chỉnh sinh thể và ý chí (Sinh mệnh), còn nhóm cuối tác động lên quan hệ, tín hiệu và quy tắc cục bộ (Không gian và dị năng). Nhóm là phân loại học thuật trong thế giới; không ngụ ý mọi nhánh trong nhóm giống nhau về combat.

### Học kỹ năng

Người chơi nhận **tri thức phép** từ huấn luyện viên, bản khắc, nhiệm vụ, boss và thí nghiệm. Vật phẩm/ghi chép mở một lựa chọn hoặc cung cấp điểm nghiên cứu; nó không tự động cấp quyền spam mọi kỹ năng. Học kỹ năng cần thỏa điều kiện tầng/hệ và tiêu tốn điểm nghiên cứu hoặc nguyên liệu tương ứng. Có thể đổi loadout ở nơi an toàn để thử build; việc đổi giữa giao tranh bị khóa.

## 3. Vòng lặp gameplay

### Core loop

| Đầu vào | Hành động | Kết quả | Phần thưởng và vòng quay tiếp |
|---|---|---|---|
| Bản đồ, dấu hiệu, trang bị hiện tại | Thăm dò địa hình, đọc dấu vết, tìm điểm nguy hiểm | Phát hiện mạch năng lượng, sinh vật, di tích hoặc mục tiêu | Vật liệu/tri thức mở craft, kỹ năng hoặc khu vực mới |
| Nhiệm vụ và mục tiêu săn | Chuẩn bị loadout, chọn đường tiếp cận | Chiến đấu, né cơ chế và tận dụng địa hình | XP/tri thức, loot, tiến độ hợp đồng |
| Loot, vật liệu, bản vẽ | Chế tạo hoặc nâng cấp tại trạm | Tăng lựa chọn chiến đấu và khả năng sinh tồn | Thử thách cao hơn trở nên khả thi |
| Tầng/hệ/kỹ năng đã mở | Thử cách phối hợp mới | Build chuyên biệt hoặc lai có đánh đổi | Mở vùng/boss/khế ước sâu hơn |

### Combat loop

1. Đọc tình huống, tầm và telegraph của đối thủ.
2. Chọn đòn thường, kỹ năng, di chuyển, phòng thủ hoặc tương tác môi trường.
3. Tiêu hao mana và/hoặc stamina theo hành động; cooldown giới hạn lặp tức thời.
4. Server kiểm tra yêu cầu và giải quyết trúng đòn/trạng thái.
5. Người chơi phản ứng với trạng thái/địa hình mới và quyết định tiếp tục, rút lui hoặc đổi mục tiêu.

### Exploration loop

Nhận tín hiệu (thị giác, âm thanh hoặc thiết bị dò) → khảo sát rủi ro → vượt chướng ngại/encounter → lấy mẫu, cổ vật hoặc thông tin → cập nhật codex/bản đồ → mở nhánh nhiệm vụ hoặc recipe. Không phải khu vực nào cũng cần boss; một phần khám phá thưởng bằng shortcut, lore, vật liệu hoặc phương án giải quyết encounter.

### Crafting loop

Nhận công thức/biết được thành phần → thu thập từ nhiều nguồn phù hợp → chế tạo ở bàn/trạm chuyên biệt → dùng thử và điều chỉnh build → săn mục tiêu cung cấp vật liệu bậc kế. Công thức cơ bản không yêu cầu farm hiếm. Vật liệu đặc biệt được đặt ở điểm có thể dự đoán hoặc có nhiều đường thay thế.

### Monster hunting loop

Nhận hợp đồng hoặc phát hiện dấu vết → nghiên cứu điểm yếu và vùng xuất hiện → chuẩn bị kháng/đồ dùng → săn sinh vật với cơ chế rõ → thu thập chiến lợi phẩm theo luật → hoàn thành hợp đồng/crafting. Loot của mục tiêu lớn có phần thưởng đảm bảo cho lần hạ đầu hoặc tiến độ hợp đồng để giảm RNG gây chặn progression.

### Contract creature loop

Gặp linh thú đủ điều kiện → quan sát hành vi và hoàn thành thử thách riêng (cho ăn, bảo vệ tổ, đánh bại đối thủ, hoặc giải câu đố theo loài) → tiêu hao vật dẫn để lập khế ước → trang bị vai trò/lệnh → huấn luyện và mang theo trong giới hạn → thu hồi/hồi phục tại nơi an toàn. Khế ước không biến linh thú thành loot item vô hạn; mỗi người chơi có giới hạn sức chứa và số linh thú được triệu hồi đồng thời.

## 4. Combat và phép thuật

### Vai trò của vũ khí, giáp và phép

- **Vũ khí** quyết định lựa chọn cơ bản, tầm đánh, tốc độ, đỡ/đánh trả và cách chuyển giữa đánh thường với phép.
- **Giáp** cung cấp phòng thủ, kháng có điều kiện và một số bonus build. Không giáp nào xóa hoàn toàn telegraph hoặc vô hiệu hóa một hệ.
- **Phép thuật** mở cách tấn công, bảo vệ, di chuyển, kiểm soát và hỗ trợ. Kỹ năng phải có vai trò cùng chi phí rõ.
- **Vật phẩm nhanh** giải quyết tình thế (giải hiệu ứng, hồi phục, dò dấu vết), nhưng không thay thế kỹ năng cốt lõi.
- **Địa hình vanilla** có thể chặn đường đạn, tạo cao độ, nước và chỗ núp. Tương tác phá/đặt block phải cho phép tắt trên server và không phá công trình ngoài vùng được phép.

### Tài nguyên prototype

| Tài nguyên | Dùng cho | Hồi phục ban đầu đề xuất | Giới hạn thiết kế |
|---|---|---|---|
| Mana | Kỹ năng phép và một số lệnh linh thú | Tự hồi thụ động rất chậm theo thời gian; vật phẩm và nghỉ ở nơi an toàn hồi nhanh hơn | Mana không được tiêu trước khi server xác nhận cast hợp lệ |
| Stamina | Né, đỡ, đòn nặng và một số vũ khí | Hồi nhanh khi không hành động nặng | Tránh để stamina chặn mọi hành động liên tiếp quá lâu |
| Cooldown | Giới hạn dùng lại từng kỹ năng | Theo đồng hồ server | Client hiển thị dự đoán nhưng server quyết định |
| Tập trung (tùy chọn theo kỹ năng) | Giữ niệm, channel, kỹ năng rủi ro | Tái tạo khi không channel | Chỉ thêm cho kỹ năng có giá trị quyết định rõ, không áp lên mọi cast |

Thông số mana tối đa, hồi mana, cost, damage, thời gian niệm và cooldown được chốt trong từng skill profile. Prototype nên bắt đầu bằng một bộ nhỏ, dùng server tick time và không tính theo FPS.

### Hồi Mana thụ động theo thời gian

Mana có thể tự hồi mà không cần người chơi lập tức dùng bình hoặc đi ngủ. Đây là lớp hồi phục nền để người chơi không bị khóa hoàn toàn sau khi cạn tài nguyên, nhưng tốc độ phải đủ chậm để vật phẩm, địa điểm an toàn và quyết định rút lui vẫn có giá trị.

Baseline đề xuất cho prototype:

- Khi `currentMana < maxMana`, người chơi tích lũy hồi phục theo đồng hồ server với tốc độ **1% `maxMana` mỗi 60 giây** (tương đương 1% mỗi phút).
- Phần trăm được tính trên Mana tối đa hiện tại, không phải trên lượng Mana đã mất. Ví dụ, `maxMana = 100` hồi 1 Mana mỗi phút; `maxMana = 72` hồi 0,72 Mana mỗi phút.
- Phần Mana lẻ phải được tích lũy nội bộ rồi mới hiển thị thành số nguyên trên HUD, tránh làm người chơi có `maxMana` thấp bị mất hồi phục do làm tròn từng lần cập nhật.
- Hồi phục dùng thời gian server hoặc tick server, không dùng FPS và không được chạy nhanh hơn vì client gửi nhiều gói tin.
- Mặc định chỉ tạm dừng hồi khi người chơi đang chết, ở trạng thái không thể điều khiển hoặc đang duy trì một kỹ năng có yêu cầu channel. Có thể thêm một khoảng trễ ngắn sau khi niệm phép trong bước cân bằng sau, nhưng không biến hồi nền thành điều kiện phải đứng yên tuyệt đối.
- Hồi thụ động dừng tự nhiên khi `currentMana` đạt `maxMana`; không được vượt quá giới hạn và không làm thay đổi `maxMana`.

Quy tắc vai trò của các phương thức hồi:

| Phương thức | Tác dụng | Có tạo tiến trình tu luyện không? |
|---|---|---|
| Hồi thụ động theo thời gian | Hồi rất chậm, phù hợp khi di chuyển, chuẩn bị hoặc chờ giữa các encounter | Không tự tạo tiến trình và không tăng `maxMana` |
| Bình hồi Mana | Hồi tức thời một lượng hiện tại theo giá trị vật phẩm | Không tự tạo tiến trình; chỉ ghi nhận lượng dùng nếu vật phẩm có quy tắc riêng |
| Ngủ thành công | Đưa Mana hiện tại về `maxMana` theo điều kiện ngủ của Minecraft | Không tăng cảnh giới, không tăng `maxMana`, không xóa tiến trình tu luyện |
| Địa điểm/pháp khí tu luyện | Tăng hiệu suất tu luyện hoặc các chu kỳ được công nhận | Không mặc định hồi đầy Mana |

Hồi thụ động không được biến thành nguồn tăng chỉ số vô hạn. Việc Mana chạm 0, hồi dần về 100% và tiến trình cạn–hồi phục phải được ghi nhận theo lượng Mana đã tiêu hao thực tế, không theo số lần timer hồi chạy. Một người chơi không thể dùng kỹ năng rẻ nhất, chờ một phút, rồi nhận tiến trình mới chỉ vì Mana tự tăng 1%. Mặc định thời gian khi người chơi offline không được tính vào hồi thụ động; nếu sau này muốn cho phép, đó phải là một quy tắc riêng có giới hạn và được lưu phía server.

### Công thức và damage

Combat specification sau này sẽ tách `base damage`, hệ số thuộc tính, mitigation, kháng/điểm yếu, crit (nếu có) và giới hạn PvP thành bước rõ ràng. Hiệu ứng crowd control, heal, barrier, displacement và utility cần ngân sách giá trị riêng; không quy mọi hiệu quả về DPS. Damage type dùng tag nội bộ ổn định, không suy ra từ màu VFX.

### Telegraph và phản hồi

Đòn nguy hiểm có ít nhất một cue dễ nhận biết (pose/animation, vùng đánh dấu, âm báo hoặc kết hợp). VFX không che silhouette mục tiêu. Cues quan trọng vẫn đọc được khi particle giảm. Hit confirmation, miễn nhiễm, mục tiêu ngoài tầm và thiếu mana có phản hồi UI/âm thanh không gây spam.

## 5. Phát triển nhân vật

### Các trục phát triển

1. **Tầng thức tỉnh:** mở quyền tiếp cận cơ chế và độ phức tạp mới.
2. **Kiến thức hệ:** mở nhánh kỹ năng và điều kiện tương tác.
3. **Loadout:** lựa chọn số kỹ năng mang theo, tạo tradeoff trước encounter.
4. **Trang bị:** điều chỉnh thuộc tính, phòng thủ và cách vận hành build.
5. **Kỹ năng cá nhân:** nâng cấp nhánh/tùy biến, không chỉ cộng số tuyến tính.
6. **Codex và khám phá:** thông tin về quái, nguyên liệu và vùng giúp chuẩn bị hiệu quả hơn.

### Sáu tầng

Tên hiện hành: Khai Mạch, Ngưng Ấn, Lập Văn, Dựng Vực, Thiên Biến, Pháp Tắc. Mỗi tầng cần ba thành phần để mở: mốc tiến trình/tri thức, một thử thách thể hiện năng lực mới, và một tài nguyên khám phá. Không dùng XP grind thuần túy làm khóa duy nhất. Mỗi lần thăng tầng mở thêm lựa chọn loadout, kỹ năng hoặc tương tác hệ; không áp multiplier sát thương lớn.

Chi tiết số kỹ năng trang bị, cấp mana, cấp vùng, điều kiện nhiệm vụ và hiệu ứng trình bày sẽ được chốt trong Character Progression Document để tránh mâu thuẫn giữa 20 hồ sơ hệ.

### Hướng build

- **Chuyên hệ:** tiếp cận kỹ năng sâu và synergy nội bộ tốt; thiếu công cụ ở một số tình huống.
- **Đa hệ:** có nhiều phương án và reaction; chi phí học/điểm loadout khiến mỗi nhánh không sâu bằng chuyên hệ.
- **Vũ khí cận chiến + phép:** nhịp đánh gần, tiêu thụ stamina/mana có kiểm soát.
- **Hỗ trợ/điều khiển:** giảm nguy hiểm, mở cơ hội cho đội; hiệu quả không cộng dồn vô hạn.
- **Linh thú:** thêm tiện ích hoặc áp lực mục tiêu, đổi lại chiếm giới hạn summon và cần quản lý lệnh.

## 6. Khám phá, chế tạo và săn quái

### Khu vực và khóa tiếp cận

Khu vực được mở bằng thông tin, công cụ hoặc khả năng xử lý nguy cơ, không chỉ bằng cấp nhân vật. Một người chơi có thể lẻn/đi đường vòng trước thời điểm khuyến nghị, nhưng phải đối mặt với rủi ro có thể đọc được. Khóa cứng dùng cho dungeon/boss cần được thể hiện qua vật phẩm, nhiệm vụ hoặc tín hiệu thế giới rõ ràng.

### Nguyên liệu

Nguyên liệu được gắn vai trò kinh tế: nguyên liệu phổ biến cho hồi phục/sửa đồ; nguyên liệu vùng cho recipe đặc trưng; loot quái cho nâng cấp theo chủ đề; cổ vật/tri thức cho unlock và lựa chọn hiếm. Một recipe progression-critical có ít nhất một nguồn ổn định và không bị phụ thuộc hoàn toàn vào tỷ lệ rơi thấp.

### Dungeon và boss

Dungeon tạo chuỗi quyết định ngắn: lối đi, tài nguyên, cơ chế môi trường và encounter. Boss cần telegraph, cửa sổ phản công và cách hồi phục sau thất bại. Trạng thái boss và quyền loot do server kiểm soát; quy tắc reset/loot chia nhóm phải được quyết định trước khi implement.

## 7. Linh thú

Linh thú là đồng minh có vai trò rõ, không phải turret tự đánh mọi mục tiêu. Prototype lệnh gồm Follow, Stay, Attack Target, Defend, Return và Special Skill. Attack Target chỉ nhận mục tiêu hợp lệ mà chủ nhân đang nhìn/đánh dấu hoặc nằm trong encounter hiện hành. Companion có một giới hạn summon mặc định cho mỗi chủ nhân; cấu hình server có thể điều chỉnh.

Khi chủ nhân đổi dimension, chết hoặc thoát: server thu hồi an toàn linh thú đang đi theo; không nhân đôi entity và không để linh thú tồn tại vô chủ. Hồi sinh linh thú dùng thời gian hồi hoặc vật phẩm; trạng thái “downed” ưu tiên hơn death drop để tránh mất companion do lag. Chi tiết persistence và ngoại lệ sẽ thuộc Contract Creature Document.

## 8. Multiplayer và độ khó

- Server xác thực hành động và lưu cooldown/mana; client không thể quyết định kết quả.
- Thông số quan trọng dùng server config với giá trị mặc định an toàn.
- Encounter nhóm mở rộng số mục tiêu/hành vi/phân vai trước khi tăng mạnh máu; mọi tăng số lượng có cap.
- Hiệu ứng buff, heal, barrier và khống chế có quy tắc cộng dồn/kháng rõ để đội đông không tạo vòng lặp vô hạn.
- PvP mặc định tắt cho hiệu ứng phép đặc biệt cho đến khi có cân bằng riêng; sát thương môi trường và PvE vẫn theo thiết kế. Đây là giả định cần xác nhận trong tài liệu balance.
- Scaling nhóm tính số người tham gia hợp lệ tại encounter start hoặc theo cửa sổ ổn định; không thay chỉ số mỗi tick vì người chơi ra/vào liên tục.
- Loot boss dùng luật chia minh bạch (đề xuất: reward cá nhân theo contribution/participation cộng objective reward chung); phải cấu hình được và không để một người chiếm toàn bộ drop bằng last-hit.

### Chênh lệch cấp trong nhóm

Không tự động giảm sức mạnh nhân vật cấp cao về ngang cấp thấp. Thay vào đó:

1. Người cấp cao vẫn gây damage theo build nhưng encounter sớm có giới hạn hiệu quả khống chế và giới hạn tốc độ hoàn thành mục tiêu.
2. Người mới tham gia nhận mục tiêu phụ, đóng góp utility và phần thưởng tiến trình phù hợp; không bị ép làm damage chính.
3. Loot cá nhân/quest progression được tính riêng để tránh tranh chấp.
4. Boss vùng cao không bị trivialize chỉ bởi người cấp cao mang người mới; cơ chế cần phối hợp vẫn áp dụng.

Các con số scaling phải được kiểm tra ở solo, nhóm nhỏ và 20 người; không chọn đường cong trước khi có prototype.

## 9. Mục tiêu theo thời hạn chơi

| Thời hạn | Mục tiêu người chơi | Dấu mốc thiết kế |
|---|---|---|
| Ngắn hạn (một phiên) | Thức tỉnh, học một kỹ năng, hoàn tất hợp đồng nhỏ, tìm nguyên liệu | Một nhiệm vụ 10–30 phút có kết thúc rõ; thời gian là mục tiêu playtest |
| Trung hạn (nhiều phiên) | Mở một nhánh phép, chế tạo bộ trang bị, vượt dungeon/mini-boss | Mỗi vùng có nhiều bước nhưng cho phép nhiều cách chuẩn bị |
| Dài hạn | Làm chủ nhiều hệ, đạt tầng cao, khám phá sự thật về Mạch Nguyên, hạ boss huyền thoại | Nội dung hậu kỳ có build diversity, không chỉ tăng HP quái |

## 10. Giả định, câu hỏi mở và bước kế tiếp

### Quyết định đã chốt trong GDD

- Không chọn class cố định lúc tạo nhân vật; người chơi thức tỉnh rồi học qua nội dung thế giới.
- Tăng tiến sức mạnh bằng cơ chế, loadout, gear và tri thức; hạn chế tăng multiplier sát thương.
- Core loop nối khám phá → encounter/thu thập → tri thức/crafting → lựa chọn build → vùng/encounter mới.
- Linh thú hoạt động theo lệnh và giới hạn summon; không tự đánh mọi sinh vật.
- Server là nguồn chuẩn cho gameplay; luật multiplayer phải xác định cho control, scaling và loot.

### Giả định cần giữ tạm

- PvP đặc biệt tắt mặc định đến khi được thiết kế riêng.
- Có nơi an toàn để đổi loadout, phục hồi và quản lý companion.
- Nghi thức thức tỉnh là phần hướng dẫn tùy chọn/được dẫn dắt trong thế giới; không bắt đầu bằng class screen.
- Chơi solo vẫn có thể hoàn thành nội dung cốt truyện chính; linh thú và đồ dùng là phương án hỗ trợ chứ không phải yêu cầu bắt buộc.

### Câu hỏi mở

- Tên lore cuối của Mạch Nguyên và giả thuyết/sự kiện liên quan (nguồn gốc vẫn chưa chốt).
- Có cho phép đổi hệ chủ đạo không; nếu có, chi phí và giới hạn nào giữ lựa chọn có trọng lượng?
- Người chơi muốn PvP có phép thuật hay chỉ PvE/co-op?
- Quy tắc loot nhóm cá nhân, chia chung hay host-configurable?
- Mốc thời lượng thực tế cho phiên chơi, vùng và progression sau playtest.

### Kiểm tra nhất quán

- GDD không thêm ID nội dung ngoài namespace được đặt trong tài liệu kiến trúc.
- Hai mươi hệ vẫn là phương thức tương tác với Mạch Nguyên; chưa định nghĩa lại danh sách hệ.
- Tài nguyên mana/stamina/tập trung được mô tả ở mức khung; skill catalog phải là nơi chốt cost từng kỹ năng.
- Các lựa chọn PvP, loot và số summon được đánh dấu giả định, không giả vờ là tính năng đã có.

### Tài liệu tiếp theo

**Lore and World Bible**: đặt tên và mô tả biến cố Mạch Nguyên, sáu thời kỳ, các tổ chức và sáu khu vực đầu tiên theo cùng một bảng asset/encounter.

---

## 11. Độ hiếm ma pháp không đồng nghĩa với sức mạnh

Đây là quyết định cân bằng cấp hệ thống và phải được áp dụng nhất quán trong GDD, Magic System Bible, Skill Catalog, loot table, UI roll và progression.

Một hệ phổ thông có thể mạnh ngang hoặc mạnh hơn một hệ hiếm khi người chơi tu luyện đúng hướng, hiểu cơ chế và xây dựng trang bị phù hợp. Độ hiếm không được biến thành hệ số sát thương ẩn. Nó chỉ mô tả mức độ khác biệt của con đường phát triển.

### 11.1. Bốn trục làm nên giá trị của một hệ

| Trục | Câu hỏi thiết kế | Ví dụ |
|---|---|---|
| Tốc độ phát triển | Người chơi mất bao lâu để đạt hiệu quả thực dụng? | Hỏa có kỹ năng dùng được sớm; Không gian cần điểm neo và nhiệm vụ mở khóa |
| Độ khó tu luyện | Người chơi phải đáp ứng bao nhiêu điều kiện và hiểu bao nhiêu quy tắc? | Độc cần duy trì trạng thái; Hỗn mang cần làm chủ nhiều hệ nền |
| Kỹ năng độc quyền | Hệ này giải quyết vấn đề nào mà hệ khác không sao chép hoàn toàn? | Thổ tạo cấu trúc phòng thủ; Ảnh dùng điểm neo bóng |
| Con đường tiến hóa | Hệ phát triển theo nhánh nào ở trung và cuối game? | Thực vật phát triển mạng rễ; Triệu hồi phát triển độ sâu khế ước |

Một hệ hiếm có thể có cơ chế độc quyền khó thay thế nhưng tốc độ đạt hiệu quả thấp hơn. Một hệ phổ thông có thể ít bí ẩn hơn nhưng có nền tảng ổn định, nhiều nhánh chuyên sâu, chi phí dễ dự đoán và nhiều cơ hội nâng cấp. Cân bằng cuối cùng so sánh giá trị trong từng tình huống, không so sánh một con số “độ hiếm = sát thương”.

### 11.2. Các nguyên tắc bắt buộc

1. **Không nhân trực tiếp sát thương theo độ hiếm.** Hệ hiếm không nhận multiplier damage chỉ vì nhãn Rare, Epic hoặc Ultra Rare.
2. **Hệ phổ thông phải có chiều sâu cuối game.** Hỏa, Thủy, Thổ, Thực vật và Phong cần kỹ năng cấp cao, trang bị chuyên biệt, nhánh tiến hóa và thử thách riêng đủ sức cạnh tranh.
3. **Kỹ năng độc quyền có phạm vi mạnh và giới hạn rõ.** Một kỹ năng có thể rất tốt trong một encounter nhưng có thể bị khắc chế, có thời gian hồi, điều kiện hoặc chi phí tương xứng.
4. **Người chơi nhiều hệ trả giá bằng tiến độ, không bị làm yếu trực tiếp.** Sở hữu nhiều hệ làm chậm học và tu luyện; không giảm máu, tốc độ đi lại hoặc sát thương của kỹ năng đã thành thạo.
5. **Hệ đặc biệt mở khóa cách chơi, không mở khóa chiến thắng tự động.** Triệu hồi cần quản lý linh thú, Hỗn mang cần điều hòa nhiều hệ, Pháp tắc cần duy trì Pháp Ấn và mọi hệ đều có điểm yếu.
6. **UI không hứa hẹn sức mạnh tuyệt đối.** Mô tả độ hiếm phải nói về độ khó, tính độc quyền và con đường phát triển; không dùng ngôn ngữ “mạnh nhất” nếu không có điều kiện cụ thể.

### 11.3. Chỉ số đánh giá thay cho một bảng sức mạnh duy nhất

Khi cân bằng, mỗi hệ được đánh giá trên nhiều trục: sát thương tức thời, sát thương duy trì, kiểm soát, phòng thủ, cơ động, hỗ trợ, độ an toàn, độ phụ thuộc địa hình, độ phức tạp, độ dễ tiếp cận, giá trị trong solo và giá trị trong nhóm. Các trục này được ghi riêng trong hồ sơ hệ và skill profile.

Một hệ được coi là đạt cân bằng khi có ít nhất một vai trò mạnh, một số vai trò phụ có giá trị, và một hoặc nhiều giới hạn có thể dự đoán. Không yêu cầu tất cả hệ có cùng điểm tổng. Yêu cầu là mọi hệ đều có lý do hợp lý để được chọn và không có hệ nào thay thế toàn bộ phần còn lại.

## 12. Cấu trúc sở hữu ma pháp

Arcana World có ba cách để người chơi sở hữu ma pháp. Ba cách này phải tách khỏi nhau trong code và UI để không nhầm kết quả roll thông thường với phần thưởng quest.

### 12.1. Thức tỉnh ngẫu nhiên

Ở đầu hành trình, người chơi thực hiện nghi thức thức tỉnh. Server xác định số hệ, chọn hệ không trùng và xác định độ hiếm theo bảng đã cấu hình. Client chỉ nhận kết quả sau khi server lưu thành công.

Thức tỉnh ngẫu nhiên tạo khác biệt giữa các nhân vật nhưng không được khóa người chơi khỏi nội dung chính. Mỗi hệ roll được phải có nhiệm vụ nhập môn, kỹ năng cơ bản và con đường kiếm tài nguyên đủ rõ để người chơi bắt đầu chơi ngay.

### 12.2. Thức tỉnh bổ sung

Một nhân vật có xác suất rất thấp sở hữu từ hai đến năm hệ ngay trong lần thức tỉnh đầu tiên. Nhiều hệ tạo nhiều lựa chọn khắc chế và mở đường đến build lai, nhưng tốc độ tu luyện mỗi hệ thấp hơn theo công thức ở mục 16. Người chơi không nhận số slot kỹ năng gấp năm lần; loadout vẫn là giới hạn chiến thuật chung.

Kết quả nhiều hệ phải được giải thích ngay trên màn hình: mỗi hệ, độ hiếm, cơ chế chính, hệ số tốc độ tu luyện ban đầu và giới hạn loadout. Thông báo này cần dùng ngôn ngữ trung tính, tránh gọi nhiều hệ là phần thưởng tuyệt đối hoặc hình phạt.

### 12.3. Ma pháp đặc biệt

Ma pháp đặc biệt không nằm trong danh sách roll thường. Người chơi phải hoàn thành nhiệm vụ, đạt điều kiện thành tựu, tìm cổ vật, thực hiện nghi thức hoặc đạt một trạng thái thế giới cụ thể. Vật phẩm roll thông thường không được cấp trực tiếp hệ đặc biệt.

Hệ đặc biệt có progression riêng và không tự động kế thừa toàn bộ kỹ năng của hệ thông thường. Việc mở khóa là quyền tiếp cận một hệ thống mới; người chơi vẫn cần học, trả chi phí, vượt thử thách và chịu giới hạn chiến đấu.

## 13. Phân cấp độ hiếm và bảng xác suất

### 13.1. Năm bậc độ hiếm cho hệ có thể roll

| Bậc | Tỷ lệ mỗi lần roll hệ | Đặc điểm thiết kế |
|---|---:|---|
| Phổ thông | 60% | Dễ tu luyện, nền tảng ổn định, nhiều kỹ năng nâng cấp và hiệu quả sớm |
| Không phổ thông | 25% | Có cơ chế chiến đấu riêng, cần chuyên môn hóa và chuẩn bị nhiều hơn |
| Hiếm | 10% | Có kỹ năng độc quyền và điều kiện tu luyện đặc thù |
| Cực hiếm | 4% | Cơ chế khó kiểm soát hoặc yêu cầu tài nguyên/điều kiện hiếm |
| Siêu hiếm | 1% | Con đường tiến triển gần như độc nhất, yêu cầu hiểu biết và đầu tư dài hạn |

Các tỷ lệ là giá trị đề xuất để dựng prototype, chưa phải xác suất đã playtest. Bảng này dùng cho mỗi lần chọn một hệ trong danh sách cho phép; hệ đặc biệt không tham gia bảng.

Tỷ lệ không được dùng để suy ra damage, HP, mana hoặc crit. Nếu một hệ có hiệu quả cao trong tình huống cụ thể, giá trị đó phải đến từ cơ chế và điều kiện sử dụng được ghi trong hồ sơ hệ.

### 13.2. Số lượng hệ lúc bắt đầu

Số lượng hệ được xác định trước, sau đó mới roll từng hệ. Tỷ lệ đề xuất:

| Số hệ lúc bắt đầu | Xác suất |
|---:|---:|
| 1 | 94,5% |
| 2 | 5% |
| 3 | 0,45% |
| 4 | 0,045% |
| 5 | 0,005% |

Năm hệ có xác suất khoảng 1 trên 20.000 lần thức tỉnh. Con số này chỉ là diễn giải trực quan của tỷ lệ đề xuất; cần kiểm tra lại bằng mô phỏng và playtest trước khi đưa vào bản phát hành.

### 13.3. Quy tắc roll

- Không roll trùng hệ trong cùng một lần thức tỉnh.
- Mỗi hệ được chọn độ hiếm độc lập theo bảng tỷ lệ.
- Hệ đặc biệt không xuất hiện trong danh sách roll thường.
- Người chơi không được roll lại vô hạn bằng cách tạo nhân vật hoặc dùng vật phẩm thông thường.
- Nếu có roll lại, vật phẩm/nhiệm vụ phải ghi rõ đổi một hệ, đổi toàn bộ hệ hay chỉ cho phép thức tỉnh lại trong một điều kiện đặc biệt.
- Kết quả được tạo từ server bằng nguồn ngẫu nhiên phù hợp, lưu ngay sau khi nghi thức hoàn thành và có dấu vết giao dịch để khôi phục khi server dừng giữa chừng.
- Giao diện không tiết lộ hệ chưa mở khóa hoặc bảng xác suất nội bộ theo cách làm lộ nội dung bí mật; phần thông tin người chơi cần biết phải được thiết kế và bản địa hóa rõ.

## 14. Danh mục hệ và bậc độ hiếm đề xuất

Danh sách dưới đây là phân loại thiết kế hiện tại cho các hệ có thể roll và hệ đặc biệt. Tên là tên làm việc nguyên bản; có thể điều chỉnh mà không đổi kiến trúc ID hoặc quy tắc ownership. Trong Data Schema, `school_id` vẫn là định danh ổn định bằng tiếng Anh.

### 14.1. Hệ phổ thông — nền tảng của thế giới

| Hệ | ID | Vai trò và cơ chế | Nhánh chuyên sâu đề xuất | Cách tu luyện |
|---|---|---|---|---|
| Hỏa hệ / Fire | `fire` | Sát thương trực tiếp, bùng nổ, đốt cháy; tích tụ **Nhiệt** rồi tiêu hao để khuếch đại | Hỏa Tinh, Liệt Diễm, Hỏa Vực | Hấp thụ năng lượng vùng nóng, chiến đấu và chế tạo lõi lửa |
| Thủy hệ / Water | `water` | Kiểm soát khu vực, hỗ trợ và tạo điều kiện phản ứng; chuỗi kỹ năng điều khiển **Dòng Chảy** | Thủy Nhận, Lưu Vực, Thủy Kính | Điều khiển dòng nước, chiến đấu trong nhiều môi trường, tìm thủy tinh năng lượng |
| Thổ hệ / Earth | `earth` | Phòng thủ, tạo địa hình, bẫy và sát thương nặng; **Địa Thế** thay đổi hiệu quả theo nền đứng | Thạch Giáp, Địa Chấn, Thạch Trụ | Khai thác khoáng vật, hấp thụ địa mạch và chế tạo lõi thổ |
| Thực vật hệ / Plant | `plant` | Trói chân, bẫy, vùng kiểm soát và sát thương theo thời gian; **Sinh Trưởng** nâng cấp hiệu ứng duy trì | Mộc Thương, Dây Trói, Hoa Ăn Mòn | Trồng cây linh năng, tìm hạt giống và săn sinh vật thực vật |
| Phong hệ / Wind | `wind` | Cơ động, né, đẩy lùi, tấn công theo hướng; **Đà Gió** thưởng cho di chuyển đúng nhịp | Phong Bộ, Phong Nhận, Không Khí Bạo | Thử thách di chuyển, điều khiển luồng khí và chiến đấu ở vùng gió mạnh |

Các hệ này cần hiệu quả sớm, chi phí hợp lý, tài nguyên dễ hiểu và nhiều kỹ năng tiến hóa. Chuyên sâu Hỏa hoặc Thổ phải có thể trở thành build cuối game hoàn chỉnh, kể cả khi so sánh với nhân vật sở hữu một hệ siêu hiếm nhưng chưa hiểu cơ chế.

### 14.2. Hệ không phổ thông — cơ chế chuyên biệt

| Hệ | ID | Vai trò | Cơ chế độc quyền | Giới hạn cân bằng |
|---|---|---|---|---|
| Băng / Ice | `ice` | Khống chế, phòng thủ, làm chậm | Tích tụ **Hàn Khí**, đóng băng theo ngưỡng | Cần thời gian tích tụ; mục tiêu có thể giảm/giải Hàn Khí |
| Kim / Metal | `metal` | Xuyên giáp, phản kích, vũ khí hóa | Tạo và điều khiển cấu trúc lưỡi kim loại | Phụ thuộc vật liệu/điểm đặt và dễ bị hạn chế trong một số địa hình |
| Âm thanh / Sound | `sound` | Sóng xung kích, phát hiện, ngắt kỹ năng | **Cộng hưởng theo nhịp** và khoảng cách | Cần canh nhịp, mục tiêu ngoài vùng hoặc có giảm chấn sẽ chống tốt |
| Độc / Poison | `poison` | Suy yếu, sát thương theo thời gian | Tích lũy và biến đổi **Độc tính** | Cần duy trì trạng thái; mục tiêu miễn nhiễm/giải độc làm giảm giá trị |
| Trị liệu / Healing | `healing` | Hồi phục, thanh lọc, cứu nguy | Quản lý hiệu quả hồi phục và **dư lượng chữa trị** | Sát thương trực tiếp thấp; hồi phục cần giới hạn cộng dồn |

Các hệ này chuyên biệt hơn nhưng không tự động mạnh hơn. Băng cần đủ Hàn Khí, Độc cần duy trì trạng thái, Âm thanh cần nhịp/khoảng cách và Trị liệu có vai trò cứu nguy thay vì cùng lúc tối ưu damage.

### 14.3. Hệ hiếm — cơ chế chiến đấu độc quyền

| Hệ | ID | Vai trò | Cơ chế độc quyền |
|---|---|---|---|
| Lôi / Lightning | `lightning` | Bùng nổ, chuỗi tấn công, phá nhịp | Điện tích và lan truyền có điều kiện |
| Quang / Light | `light` | Phát hiện, bảo hộ, thanh tẩy | Quang Ấn và vùng chiếu sáng |
| Ảnh / Shadow | `shadow` | Ẩn nấp có giới hạn, đánh dấu, di chuyển chiến thuật | Ảnh Ấn, bóng mờ và điểm neo |
| Tâm trí / Mind | `mind` | Tập trung, nhiễu loạn, kháng khống chế | Ý Chí và tải tâm trí |
| Chúc phúc / Blessing | `blessing` | Hỗ trợ, tăng chỉ số, lá chắn | Dấu ấn hỗ trợ và hiệu ứng duy trì |

Lôi có thể dồn sát thương nhanh nhưng tiêu hao năng lượng và cần chọn thời điểm. Ảnh có thể tiếp cận mục tiêu nhưng không miễn nhiễm sát thương khi ẩn. Tâm trí không được điều khiển người chơi khác hoàn toàn. Chúc phúc có thể giúp đội sống sót qua boss nhưng hiệu quả tấn công trực tiếp thấp hơn hệ chuyên công kích.

### 14.4. Hệ cực hiếm

| Hệ | ID | Vai trò | Cơ chế độc quyền | Điều kiện giới hạn |
|---|---|---|---|---|
| Không gian / Space | `space` | Dịch chuyển, điểm neo, thay đổi vị trí | **Mốc Không Gian** và độ ổn định | Cần điểm neo, giới hạn khoảng cách, hồi chiêu và kiểm tra chunk |
| Vong / Wraith | `wraith` | Tương tác tàn dư, linh thể và năng lượng tử vong | **Dư ảnh** và linh lực | Giá trị phụ thuộc tàn dư/đối tượng phù hợp; không biến mọi sinh vật thành tài nguyên |
| Dị biến / Mutation | `mutation` | Biến đổi và thích nghi có đánh đổi | **Thang Biến Dị** và tác dụng phụ | Lạm dụng làm tăng bất ổn, cần quản lý và có cách giải nguy |

Các hệ này hiếm vì cơ chế khó học và khó cân bằng, không phải vì đòn đánh có sát thương gấp nhiều lần.

### 14.5. Hệ siêu hiếm vẫn có thể roll

| Hệ | ID | Vai trò | Đặc điểm |
|---|---|---|---|
| Hỗn nguyên / Primordial | `primordial` | Kết nối và biến đổi tương tác giữa các hệ | Đồng bộ nhiều nguyên tố nhưng cần điều kiện và kiến thức cao |
| Hư vô / Void | `void` | Triệt tiêu, ngắt hoặc làm suy yếu năng lượng | Mạnh khi khắc chế một số phép, khó duy trì và không hiệu quả với mọi mục tiêu |

Hai hệ này thuộc bậc siêu hiếm trong bảng roll. Chúng không phải hệ đặc biệt. Nếu thiết kế tương lai muốn Hỗn mang chỉ đạt được bằng tu luyện, phải chuyển `chaos` sang nhóm đặc biệt và chọn một hệ khác thay thế trong bảng roll; không được âm thầm dùng cùng một ID cho hai quy tắc ownership.

## 15. Hệ đặc biệt không thể roll

Đây là các hệ có nhiệm vụ, nghi thức, thành tựu hoặc vật phẩm mở khóa riêng. Danh sách có thể phát triển theo mùa/nội dung, nhưng MVP chỉ nên triển khai Triệu hồi và một hệ đặc biệt thứ hai để kiểm chứng kiến trúc.

| Hệ | ID | Cách mở khóa | Hệ thống tu luyện riêng |
|---|---|---|---|
| Triệu hồi / Summoning | `summoning` | Tìm Di Tích Khế Ước và hoàn thành nghi thức đầu tiên | Cảnh giới triệu hồi, bậc linh thú và độ sâu khế ước |
| Hỗn mang / Chaos | `chaos` | Làm chủ hệ nền và hoàn thành thử thách kết hợp | Đồng tu nhiều hệ, các mốc cộng hưởng và mức ổn định |
| Pháp tắc / Law | `law` | Chuỗi nhiệm vụ cuối game và thử thách bản nguyên | Nghiên cứu quy luật, xây dựng và duy trì Pháp Ấn |
| Sinh tử / Life and Death | `life_death` | Di vật từ hai khu vực đối nghịch và nghi thức cân bằng | Cân bằng sinh lực, linh lực và tàn dư |
| Nhân quả / Fate | `fate` | Chuỗi nhiệm vụ có nhiều kết cục | Duyên Nghiệp và thay đổi kết quả theo điều kiện |
| Hư không tuyệt đối / Absolute Void | `absolute_void` | Điều kiện đặc biệt liên quan đến Không gian và Hư vô | Mở rộng triệt tiêu nhưng phải kiểm soát bất ổn |
| Cổ huyết / Ancestral Blood | `ancestral_blood` | Huyết mạch cổ đại hoặc nhiệm vụ kế thừa | Giai đoạn huyết mạch và tiến hóa |
| Tinh giới / Astral | `astral` | Di tích thiên thể và thử thách tinh giới | Tinh lực, chòm sao và liên kết thiên thể |

Hệ đặc biệt không chuyển đổi trực tiếp thành một con số sức mạnh chung. Chúng mở cơ chế và quyền năng riêng, vẫn có chi phí, counterplay, giới hạn slot, cooldown và rủi ro thất bại.

## 16. Hệ Triệu hồi — con đường tu luyện riêng

Triệu hồi không phải một kỹ năng phóng phép tạo quái vật tạm thời. Đây là một vòng lặp sở hữu, huấn luyện, điều khiển và phối hợp với thực thể có trạng thái riêng.

### 16.1. Sáu giai đoạn tiến trình khế ước

1. **Cảm ứng linh thể:** phát hiện dấu vết, đọc hành vi và tương tác với linh thể yếu. Người chơi học rằng không phải mọi linh thể đều có thể ép khế ước.
2. **Lập khế ước:** hoàn thành nghi thức, thỏa điều kiện tương thích và nhận linh thú đầu tiên. Nghi thức có thể yêu cầu vật dẫn, địa điểm, thời điểm hoặc hành động không gây sát thương.
3. **Cộng hưởng:** ra lệnh chiến đấu, kích hoạt kỹ năng và chia sẻ một phần hiệu ứng hỗ trợ trong giới hạn. Cộng hưởng tiêu hao tài nguyên và có thể bị ngắt.
4. **Tiến hóa:** linh thú đổi hình thái, mở kỹ năng hoặc nhánh phát triển qua vật phẩm, môi trường và thành tựu; không chỉ cộng HP.
5. **Khế ước cao cấp:** mở sinh vật mạnh hơn, phối hợp nhiều lệnh và thử thách khế ước chuyên biệt. Linh thú huyền thoại vẫn cần gặp và vượt nghi thức riêng.
6. **Cộng sinh:** người chơi và linh thú phối hợp trong thời gian giới hạn với chi phí, cooldown, điều kiện và nguy cơ rõ ràng.

### 16.2. Ba chỉ số phải tách biệt

| Chỉ số | Quyết định |
|---|---|
| Cảnh giới Triệu hồi | Khả năng điều khiển, duy trì và lập khế ước; số lệnh/độ phức tạp có thể dùng |
| Bậc linh thú | Sức mạnh, AI, kỹ năng và yêu cầu encounter của sinh vật cụ thể |
| Độ sâu khế ước | Mức đồng bộ, kỹ năng phối hợp, tiến hóa và thời lượng cộng sinh |

Người chơi không sở hữu linh thú huyền thoại chỉ vì đạt cảnh giới Triệu hồi cao. Họ còn phải tìm đúng linh thú, đáp ứng điều kiện, vượt nghi thức và duy trì độ sâu khế ước. Lệnh Attack Target vẫn bị giới hạn bởi mục tiêu hợp lệ theo mục 7 và không cho companion tự ý phá hoại khu vực.

## 17. Hệ Hỗn mang — thành quả làm chủ nhiều hệ

Hỗn mang là hệ đặc biệt đạt được bằng quá trình tu luyện, không phải phần thưởng miễn phí và không xuất hiện trong roll. Điều kiện đề xuất:

1. Làm chủ Hỏa, Thủy, Thổ, Thực vật và Phong.
2. Đạt ngưỡng thành thạo cao ở từng hệ.
3. Mở khóa một số kỹ năng kết hợp nguyên tố.
4. Thu thập mảnh bản nguyên tại những khu vực khác nhau.
5. Hoàn thành thử thách điều hòa năng lượng.
6. Vượt nghi thức thức tỉnh Hỗn mang.

Hỗn mang không tự động nhận toàn bộ kỹ năng của năm hệ nền. Nó có thể:

- Kết hợp hai hiệu ứng nguyên tố thành hiệu ứng mới.
- Thay đổi một thuộc tính của kỹ năng trong giới hạn được định nghĩa.
- Tạo phản ứng nguyên tố đặc biệt.
- Tạm thời chuyển đổi giữa một số trạng thái năng lượng.
- Tạo kỹ năng độc quyền không thể học bằng hệ thông thường.

Cái giá là thời gian đầu tư vào nhiều hệ trước khi mở khóa và một nhánh Hỗn mang riêng sau khi sở hữu. Đây là lựa chọn dài hạn cho người thích xây dựng lai, không phải đường tắt để đạt sức mạnh cao nhất.

## 18. Cơ chế nhiều hệ làm chậm tu luyện

Đây là cơ chế trung tâm giúp ownership từ hai đến năm hệ tạo lựa chọn chứ không tạo tổng sức mạnh miễn phí.

### 18.1. Công thức hệ số

Đề xuất:

\[
M(N)=\frac{1}{1+0.4(N-1)}
\]

Trong đó `N` là số hệ thông thường mà nhân vật đang sở hữu và thực sự phát triển; `M(N)` là hệ số tốc độ tu luyện của mỗi hệ. Một hệ có tốc độ cơ bản 100%.

| Số hệ | Hệ số `M(N)` | Tốc độ minh họa |
|---:|---:|---:|
| 1 | 1,000 | 100,0% |
| 2 | 0,714 | 71,4% |
| 3 | 0,556 | 55,6% |
| 4 | 0,455 | 45,5% |
| 5 | 0,385 | 38,5% |

Các giá trị chỉ là minh họa theo công thức, chưa phải số liệu đã kiểm thử. Công thức có thể được thay bằng bảng config nếu playtest cho thấy sự chậm lại quá nhẹ hoặc quá nặng. Mọi thay đổi phải giữ nguyên nguyên tắc: nhiều hệ chậm hơn trên mỗi nhánh nhưng không bị giảm trực tiếp hiệu quả của kỹ năng đã mở khóa.

### 18.2. Những tiến độ chịu ảnh hưởng

Áp dụng `M(N)` cho:

- Kinh nghiệm tu luyện từng hệ.
- Tiến độ tăng thành thạo/cảnh giới của hệ.
- Độ thành thạo kỹ năng.
- Tiến độ mở khóa kỹ năng nâng cao.
- Tiến độ nghiên cứu phản ứng nguyên tố.
- Tốc độ tích lũy một số tài nguyên học thuật dành riêng cho hệ.

Không áp dụng trực tiếp cho:

- Sát thương của kỹ năng đã đạt cấp.
- Sinh lực tối đa của nhân vật.
- Tốc độ di chuyển.
- Khả năng sử dụng kỹ năng đã mở khóa.
- Tốc độ đánh thường cơ bản.

Nếu giảm tất cả chỉ số, nhân vật nhiều hệ sẽ trở thành lựa chọn tệ thay vì lựa chọn khó tu luyện. Hệ số chỉ ảnh hưởng thời gian và công sức đạt thành thạo, không phải một hình phạt vĩnh viễn trong từng đòn đánh.

### 18.3. Tài nguyên tu luyện

Mỗi hệ có thể dùng một hoặc nhiều loại tiến độ: kinh nghiệm chiến đấu, năng lượng hấp thụ, vật phẩm tương ứng, thử thách thành thạo, điều kiện khu vực và nhiệm vụ mở khóa. Tài nguyên phải có vai trò cụ thể; không biến mọi cấp thành một yêu cầu farm cùng một vật phẩm.

Các mốc quan trọng nên yêu cầu thành tựu hoặc thử thách có ý nghĩa. Tu luyện thường xuyên cần duy trì nhịp chơi hợp lý, có nguồn ổn định và có phương án thay thế để người chơi không bị kẹt bởi một tỷ lệ rơi thấp.

### 18.4. Lợi ích bù cho nhân vật nhiều hệ

Người có nhiều hệ được bù bằng:

- Nhiều lựa chọn khắc chế.
- Khả năng tạo phản ứng.
- Khả năng thích nghi với nhiều loại boss.
- Nhiệm vụ mà nhân vật đơn hệ khó tiếp cận.
- Build lai độc quyền.
- Cơ hội đạt Hỗn mang khi đủ điều kiện.

Giới hạn loadout vẫn áp dụng. Sở hữu năm hệ không cho phép trang bị năm lần số kỹ năng trong cùng trận chiến. Người chơi phải chọn công cụ trước encounter và chịu cơ hội phí khi bỏ kỹ năng khác.

## 19. Cảnh giới chung và cấp bậc riêng

Để tránh 20 hệ có 20 bộ cấp độ không liên quan, nhân vật có một cảnh giới chung, trong khi từng hệ có tiến độ thành thạo riêng.

### 19.1. Sáu cảnh giới chung

| Cảnh giới | Mục tiêu phát triển |
|---|---|
| Khai Mạch | Cảm nhận năng lượng, mở kỹ năng cơ bản và giao diện phép |
| Ngưng Ấn | Ổn định hệ, cải thiện hiệu suất và mở quản lý tài nguyên |
| Lập Văn | Tạo cấu trúc kỹ năng, mở nhánh chuyên sâu và reaction cơ bản |
| Dựng Vực | Tạo vùng ảnh hưởng, kỹ năng cấp cao và tương tác địa hình |
| Thiên Biến | Biến đổi cách dùng phép, mở cơ chế nâng cao và build lai |
| Pháp Tắc | Làm chủ quy luật đặc thù, tiếp cận nội dung cuối game và hệ đặc biệt |

Mỗi cảnh giới có thể chia thành năm tiểu bậc: Sơ kỳ, Trung kỳ, Hậu kỳ, Đỉnh phong và Viên mãn. Tiểu bậc là ngôn ngữ progression, không được biến thành năm lần nhân damage. Mỗi lần thăng cảnh giới cần điều kiện tổng thể, tài nguyên và thử thách thể hiện năng lực mới.

### 19.2. Ba loại tiến độ tách biệt

| Tiến độ | Quyết định điều gì? |
|---|---|
| Cảnh giới nhân vật | Nội dung có thể tiếp cận, giới hạn tổng thể và điều kiện thử thách |
| Thành thạo hệ | Kỹ năng, nhánh chuyên sâu và tương tác của từng hệ |
| Cấp kỹ năng | Hiệu suất, hiệu ứng, thời gian/chi phí trong giới hạn và lựa chọn nâng cấp của kỹ năng |

Ví dụ: người chơi có cảnh giới Lập Văn nhưng mới bắt đầu tu luyện Thủy không thể dùng ngay kỹ năng Thủy cao cấp chỉ nhờ cảnh giới chung. Ngược lại, người chuyên Thủy có thành thạo cao vẫn phải đạt cảnh giới chung phù hợp để mở nội dung yêu cầu xử lý vùng lớn.

### 19.3. Cấp bậc riêng của hệ đặc biệt

- Triệu hồi: cảnh giới triệu hồi, bậc linh thú, độ sâu cộng hưởng.
- Hỗn mang: số hệ nền tảng đã làm chủ, cấp cộng hưởng, mức ổn định.
- Pháp tắc: số quy luật đã nghiên cứu, mức lĩnh hội, khả năng duy trì Pháp Ấn.
- Sinh tử: cân bằng sinh lực, linh lực và tàn dư.
- Nhân quả: điểm Duyên Nghiệp, mốc nhiệm vụ, kết cục đã mở.
- Cổ huyết: giai đoạn huyết mạch và số lần tiến hóa.
- Tinh giới: cấp tinh lực và số liên kết thiên thể.

Các cấp bậc này mở cơ chế và quyền truy cập riêng; không chuyển thẳng thành một con số sức mạnh chung hoặc bypass mọi điều kiện combat.

## 20. Chiêu thức độc quyền và đường chuyên sâu

Mỗi hệ phải có ít nhất một cơ chế không thể sao chép hoàn toàn bằng đổi màu projectile. Tên dưới đây là tên làm việc; ID kỹ năng chính thức sẽ được tạo trong Skill Catalog sau khi behavior được chốt.

| Hệ | Cơ chế độc quyền | Kỹ năng cuối nhánh làm việc |
|---|---|---|
| Hỏa | Tích tụ và giải phóng Nhiệt | Nhật Tâm Bạo |
| Thủy | Điều khiển Dòng Chảy | Thủy Kính Phản Chiếu |
| Thổ | Địa Thế và cấu trúc phòng thủ | Sơn Mạch Thành Lũy |
| Thực vật | Sinh trưởng và mạng lưới rễ | Vạn Mộc Phong Tỏa |
| Phong | Đà Gió và chuyển hướng | Thiên Phong Liên Bộ |
| Băng | Tích tụ Hàn Khí | Vĩnh Sương Phong Ấn |
| Kim | Cấu trúc kim loại và xuyên giáp | Thiên Nhận Trận |
| Âm thanh | Cộng hưởng và ngắt nhịp | Vạn Âm Chấn |
| Độc | Tích lũy và biến đổi độc tính | Bách Độc Luân Chuyển |
| Trị liệu | Hồi phục có điều kiện | Sinh Mệnh Hồi Hoàn |
| Lôi | Điện tích và chuỗi đánh | Lôi Võng Thiên Kích |
| Quang | Quang Ấn và thanh tẩy | Quang Giới Phán Quyết |
| Ảnh | Ảnh Ấn và điểm neo | Vạn Ảnh Đột Kích |
| Tâm trí | Ý Chí và tải tâm trí | Tâm Vực Áp Chế |
| Chúc phúc | Dấu ấn hỗ trợ duy trì | Thiên Khải Hộ Mệnh |
| Không gian | Mốc Không Gian | Không Gian Đảo Vị |
| Vong | Dư ảnh và linh lực | Vong Giới Triệu Dẫn |
| Dị biến | Thang Biến Dị | Hình Thái Cực Hạn |
| Hỗn nguyên | Kết hợp tương tác nguyên tố | Nguyên Tố Luân Chuyển |
| Hư vô | Triệt tiêu năng lượng có điều kiện | Hư Vô Đoạn Lưu |

Mỗi kỹ năng khi chuyển sang catalog phải có mana, thời gian hồi, tầm, điều kiện, VFX, audio, nhánh nâng cấp, server validation, cap hiệu ứng và trường hợp lỗi. Tên cuối nhánh không cam kết kỹ năng luôn mạnh nhất; nó chỉ biểu thị một đích đến chuyên sâu.

## 21. Tương tác giữa các hệ

Reaction được thiết kế theo ba cấp để kiểm soát scope và tránh tạo bảng kết hợp khổng lồ.

### Cấp 1 — Phản ứng cơ bản

Hai hệ tạo hiệu ứng phụ khi điều kiện trạng thái, bề mặt, thời gian hoặc thứ tự thi triển phù hợp. Ví dụ: Thủy + Lôi tạo vùng dẫn điện; Thực vật + Thủy tăng duy trì dây trói; Hỏa + Phong mở rộng hoặc đổi hướng luồng lửa. Cấp 1 nên dễ đọc, chi phí nhỏ và có giới hạn chống spam.

### Cấp 2 — Kỹ năng phối hợp

Người chơi mở khóa kỹ năng cần hai hệ và điều kiện loadout/tu luyện tương ứng. Ví dụ: Thổ + Hỏa tạo địa hình nóng chảy; Băng + Phong tạo bão băng làm chậm. Kỹ năng này phải có ID riêng, không phải hai request liên tiếp được ghép ngẫu nhiên trên client.

### Cấp 3 — Cộng hưởng cao cấp

Chỉ mở khi người chơi đạt thành thạo đủ cao. Hiệu ứng có thể thay đổi cách kỹ năng hoạt động hoặc mở nhánh chuyên sâu, nhưng có chi phí và cooldown lớn. Server là nơi xác định phản ứng; client chỉ dựng hiệu ứng theo sự kiện kết quả.

### 21.1. Phạm vi MVP

Không tạo reaction cho mọi cặp hệ ngay từ đầu. MVP ưu tiên khoảng 10–15 phản ứng có giá trị chiến thuật, bao phủ ít nhất tấn công, phòng thủ, khống chế, di chuyển và hỗ trợ. Mỗi reaction cần ghi:

- Điều kiện kích hoạt và thứ tự hệ.
- Hai hoặc nhiều hệ cần có.
- Thời gian, phạm vi, hiệu ứng và giới hạn cộng dồn.
- Chi phí mana, cooldown và giới hạn tần suất.
- Counterplay, trạng thái miễn nhiễm hoặc giảm hiệu quả.
- VFX/audio và khả năng giảm hiệu ứng.
- Payload server tối thiểu và cách xử lý khi chunk unload.

## 22. Quy trình thức tỉnh và giao diện roll

### 22.1. Năm giai đoạn

1. **Khảo sát bản nguyên:** người chơi thực hiện nghi thức trong giao diện riêng, với bối cảnh và tài nguyên rõ ràng.
2. **Xác định số hệ:** server lấy số lượng theo bảng 1–5, không cho client gửi số mong muốn.
3. **Roll từng hệ:** chọn từ danh sách được phép, không trùng nhau, rồi xác định bậc độ hiếm.
4. **Hiển thị kết quả:** client hiển thị tên hệ, ID không cần lộ, độ hiếm, mô tả ngắn, cơ chế đặc trưng, hướng dẫn nhập môn và cảnh báo hệ số tu luyện nếu có nhiều hệ.
5. **Bắt đầu tu luyện:** server cấp nhiệm vụ đầu tiên, trạng thái mở khóa và tài nguyên hợp lệ tương ứng.

### 22.2. Quy tắc giao dịch và reconnect

- Kết quả roll được tạo, ghi và xác nhận ở server.
- Client không được gửi tên hệ, bậc hiếm hoặc seed mong muốn.
- Kết quả được lưu ngay sau khi thức tỉnh thành công; bản ghi có schema version và trạng thái hoàn thành.
- Thoát game, mất kết nối hoặc crash trong lúc hiển thị không tạo cơ hội roll lại. Khi reconnect, server gửi lại kết quả đã lưu hoặc khôi phục giao dịch chưa hoàn tất theo transaction id.
- Hệ đặc biệt không xuất hiện trong danh sách roll thường.
- Người nhiều hệ phải thấy rõ tốc độ tu luyện mỗi hệ thấp hơn và giới hạn loadout vẫn giữ nguyên.
- Nếu thêm vật phẩm roll lại, đặc tả phải nói rõ phạm vi thay đổi, số lần tối đa, thời điểm sử dụng, chi phí, log giao dịch và cách xử lý khi disconnect.

### 22.3. Nguyên tắc UI

Giao diện roll giữ ngôn ngữ Minecraft RPG: khung vật phẩm, rune, biểu tượng hệ và panel thông tin ngắn; không biến thành dashboard hiện đại. Animation reveal được phép tạo cảm giác nghi thức nhưng không được làm người chơi hiểu rằng hiệu ứng ánh sáng lớn hơn đồng nghĩa sức mạnh lớn hơn. Tooltip cần có mục “Cách phát triển”, “Điểm mạnh”, “Giới hạn” và “Nhiệm vụ nhập môn”.

## 23. Ma trận chống mất cân bằng

| Nguyên tắc | Quy tắc kiểm tra khi review thiết kế |
|---|---|
| Độ hiếm không nhân damage | So sánh công thức damage và hệ số kỹ năng giữa cùng cấp; không có multiplier ẩn theo rarity |
| Giới hạn bộ kỹ năng | Mọi nhân vật có cùng luật slot/loadout; nhiều hệ không tạo thêm thanh kỹ năng vô hạn |
| Phổ thông có chiều sâu | Mỗi hệ phổ thông có nhánh cuối game, gear, skill độc quyền, reaction và encounter phù hợp |
| Đặc biệt mở cách chơi | Triệu hồi/Hỗn mang/Pháp tắc đều có chi phí, counterplay, cooldown và điều kiện thất bại |
| Lợi thế phải có giá | Mỗi cơ chế mạnh ghi rõ điều kiện, giới hạn, telegraph hoặc cơ hội bị khắc chế |
| Không khóa người mới | Mỗi hệ roll có kỹ năng nhập môn, nhiệm vụ rõ, nguồn tài nguyên ổn định và đường hoàn thành nội dung chính |

### 23.1. Checklist review cho một hệ mới

Trước khi thêm hệ hoặc thay bậc hiếm, designer phải trả lời: hệ giải quyết vấn đề nào; người chơi bắt đầu sử dụng nó ở đâu; cơ chế độc quyền là gì; điểm yếu và counterplay là gì; tốc độ tu luyện dự kiến; tài nguyên nào bị tiêu; kỹ năng phổ thông và cuối nhánh; giá trị trong solo/nhóm; ảnh hưởng tới reaction; số entity/particle/network; và cách hệ này vẫn có thể bị đánh bại bởi build khác.

## 24. Quyết định, giả định và vấn đề cần giữ đồng bộ

### Quyết định đã chốt thêm

- Độ hiếm mô tả tốc độ, độ khó, tính độc quyền, khả năng kết hợp và tiến hóa; không phải hệ số sức mạnh trực tiếp.
- Ownership chia thành roll ngẫu nhiên, roll nhiều hệ với tốc độ tu luyện giảm, và hệ đặc biệt mở bằng nội dung.
- Năm bậc hiếm và tỷ lệ roll hiện là giá trị đề xuất: 60/25/10/4/1.
- Số hệ ban đầu hiện là 94,5%/5%/0,45%/0,045%/0,005% cho 1–5 hệ.
- Công thức `M(N)=1/(1+0.4(N-1))` chỉ giảm tiến độ tu luyện, không giảm trực tiếp damage hoặc stats cơ bản.
- Cảnh giới chung và thành thạo hệ/cấp kỹ năng là ba tiến độ tách biệt.
- Triệu hồi và Hỗn mang có đường tu luyện riêng; Hỗn mang là hệ đặc biệt không roll.
- Reaction được triển khai theo ba cấp và MVP chỉ chọn khoảng 10–15 tương tác có giá trị.

### Giả định tạm thời

- Danh mục hệ có thể roll đã tinh chỉnh thành 20 hệ: 5 phổ thông, 5 không phổ thông, 5 hiếm, 3 cực hiếm và 2 siêu hiếm.
- `chaos` là hệ đặc biệt, còn `primordial` là hệ siêu hiếm có thể roll; nếu đổi phân loại phải đổi ID/ownership rõ ràng trước khi viết data.
- Tỷ lệ roll, công thức slowdown và giới hạn số hệ chưa được playtest.
- Các tên kỹ năng cuối nhánh chỉ là tên làm việc, chưa phải skill ID triển khai.

### Vấn đề cần giải quyết trước khi triển khai

- Có cho phép người chơi đổi hệ chủ đạo hoặc chỉ học thêm hệ? Nếu có, phải xác định giá, cooldown và tác động lên số hệ `N`.
- Hệ đặc biệt có chiếm một slot hệ thông thường hay có progression pool riêng?
- Roll nhiều hệ có bao gồm các hệ không phổ thông/hiếm theo cùng bảng hay dùng trọng số khác sau khi chọn số lượng?
- Có bảo đảm một hệ roll luôn có nguyên liệu nhập môn trong vùng khởi đầu không?
- Loot/quest nào mở Hỗn mang và Triệu hồi trong MVP?
- PvP có cho phép hiệu ứng độc quyền và reaction hay chỉ dùng PvE/co-op?

### Kiểm tra nhất quán với tài liệu trước

- GDD cũ vẫn giữ server-authoritative, giới hạn loadout, progression sáu cảnh giới, linh thú theo lệnh và phát triển vertical slice.
- Phần này mở rộng danh mục hệ và ownership; Magic System Bible cần dùng cùng ID và phân loại, không quay lại giả định “hệ hiếm mạnh hơn”.
- Skill Catalog phải lấy trường `rarity` làm dữ liệu mô tả/điều kiện, không nhân damage ngầm.
- Progression Document phải tách cảnh giới chung, thành thạo hệ, cấp kỹ năng và các cấp riêng của hệ đặc biệt.
- UI/UX phải hiển thị giới hạn và con đường phát triển, không dùng hiệu ứng reveal để hứa hẹn sức mạnh.
- Technical Architecture phải lưu transaction roll phía server, schema version, danh sách school ownership và hệ số tu luyện cấu hình được.

### Tài liệu tiếp theo

Magic System Bible sẽ chuyển các hồ sơ hệ ở mục 14 thành format 32 trường bắt buộc. [Đặc tả Skill Loadout và Vật phẩm Ma pháp](02-skill-loadout-and-magic-items.md) bổ sung chi tiết về phím kích hoạt, preset, vật dẫn, Elemental Affinity và mining interaction. [Catalog Hỏa](ArcanaWorld_Fire_Skills_v2_Animation_VFX.md) hiện đã hoàn thiện bộ 24 kỹ năng với cơ chế **Nhiệt**, Bỏng, điều kiện mở khóa, target cap, server validation và schema dữ liệu; cùng schema này sẽ được dùng để mở rộng hệ khác. [Đặc tả Mana và Tu luyện](04-mana-and-cultivation-spec.md) chốt baseline Mana và sáu cảnh giới; các con số vẫn cần playtest trước khi thành thông số chính thức.

## 25. Bổ sung: kỹ năng bằng phím, item là vật dẫn

Thiết kế chính thức tách ba lớp: **hệ ma pháp** quyết định tiềm năng người chơi có thể học, **bộ kỹ năng** quyết định hành động mang vào trận và kích hoạt bằng phím, còn **trang bị/vật phẩm** quyết định cách khai thác, cường hóa hoặc biến đổi hành động đó. Skill không bị biến thành item consumable; item vẫn có thể mở cộng hưởng, biến thể và tương tác môi trường.

Loadout ban đầu gồm 6 skill chiến đấu thường, 1 skill tối thượng và 1 skill tiện ích. Người chơi có thể chọn skill từ mọi hệ đã sở hữu và đã học, nên nhân vật Hỏa–Thủy–Lôi có thể phối hợp nhiều hệ trong cùng bộ mà không phải mang một vật phẩm cho từng skill. Có thể lưu 2–3 preset cho săn quái, boss và khám phá/khai thác, nhưng chỉ đổi khi không trong giao tranh hoặc tại nơi an toàn.

Item được chia thành bốn nhóm: vũ khí dẫn truyền ma pháp, công cụ có ma pháp, giáp/phụ kiện cộng hưởng và cổ vật/vật phẩm chức năng. Item luôn có chức năng cơ bản; `ItemAffinity` mới quyết định mức tương thích, skill bị ảnh hưởng, điều kiện kích hoạt, hiệu ứng thụ động, cấp nâng cấp và giới hạn cộng dồn. Các cấp affinity gồm Không tương thích, Cộng hưởng, Đồng điệu và Cộng hưởng sâu; không cấp nào tự động đồng nghĩa với damage multiplier.

Kiếm Lửa vẫn dùng được với người không có Hỏa, nhưng chỉ người có đúng hệ/skill/điều kiện mới khai thác đầy đủ tích Nhiệt và biến thể. Cuốc Lửa xử lý quặng phía server, có quy tắc riêng cho Fortune/Silk Touch, không nung mọi block, không nhân đôi drop và không chạy vô hạn trong máy đào tự động.

Luồng cast và khai thác đều server-authoritative: client gửi intent, server xác minh skill/loadout, mana, cooldown, item, affinity, tầm và trạng thái; server tính kết quả rồi gửi event tối thiểu để client dựng VFX/audio. Mining interaction dùng service riêng với combat, nhưng có thể chia sẻ dữ liệu affinity và progression. Chi tiết schema, slot state, keybind, item và test case nằm trong [Skill Loadout và Vật phẩm Ma pháp](02-skill-loadout-and-magic-items.md).
