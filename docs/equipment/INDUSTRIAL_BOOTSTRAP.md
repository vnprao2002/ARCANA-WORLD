# Lộ trình mở máy Magitech và rèn trang bị

Tài liệu phân biệt nguyên liệu đã có trong bản thử với dịch vụ và máy
**chưa triển khai**. Không phải danh sách công thức đã dùng được trong Survival.

## Đã nối nguồn Hỏa Tinh trong bản thử

`ember_ore` và `deepslate_ember_ore` cho `raw_ember` với cuốc sắt trở lên.
Silk Touch giữ khối; Fortune áp dụng công thức quặng vanilla. Quặng phát
sáng mức 7, có hạt dung nham nhẹ khi đào và có texture pixel riêng.
Mạch sâu dùng biome Overworld, Y −64…−16 (6 lần thử/chunk, cỡ mạch 7).
Mạch lộ thiên Y −16…40 (10 lần thử/chunk, cỡ 5) chỉ gắn với
`arcanaworld:ashen_ember_barrens` nếu biome này được đăng ký; bản thử không
tự tạo biome và không rải mạch đó vào biome vanilla.
Các con số là tham số sinh mạch, không phải số mạch tìm được hay tỷ lệ
đã đo so với kim cương. Chỉ sinh trong chunk mới.

Trong world thử mới, đào hai loại bằng cuốc đá và sắt; so rơi đồ với Silk
Touch/Fortune. `/place feature arcanaworld:ore_ember_deep` chỉ kiểm cấu hình
feature, không chứng minh phân bố tự nhiên. Chưa có đường luyện
`flame_forged_ingot` hoặc rèn thương trong bản này.

## Vòng phụ thuộc phải tháo trước khi phát hành

Trong [File 05](../integrated_rework/05_MATERIALS_AND_ITEM_CATALOG.md),
`induction_smelter` cần `flame_forged_ingot` do chính lò đó sản xuất.
`hydraulic_densifier` cần `stabilized_energy_core` do chính máy ép tạo,
và tay thủy lực lại cần cả tấm ép và thỏi Khinh Lôi từ lò.

Còn vòng dây dẫn: lò #041 cần **2** dây #031. Dây cần nhựa #033 từ máy
ly tâm #043, còn máy ly tâm cần kính #032 do lò luyện, dùng tấm #025 từ
máy ép. Nếu dịch vụ chỉ gia công kim loại và lõi, lò vẫn không thể lắp
được. Cần cho thợ xử lý cả mẻ nhựa theo công thức #033: **2 Mộc Tinh Thô
+ 1 Slimeball**. Xác minh số dây đầu ra mỗi mẻ trước khi ấn định số đơn.
Không mở khóa
bằng cách đưa thành phẩm T3 vào crafting table hoặc loot ngẫu nhiên của mob T1.

## Quyết định thiết kế cho lần triển khai đầu

1. **Nguyên liệu:** lấy thạch Thủy, Hỏa, Thổ và Phong từ nguồn khai thác đúng
   biome/tầng. Giữ nguyên ID vật phẩm và công thức gia công quy định ở File 05,
   không thay bằng vật phẩm vanilla có cùng tên.
2. **Gia công mẻ đầu:** dùng dịch vụ của thợ Magitech để tạo chính xác các phôi
   cần dựng hai máy đầu tiên, với đầu vào quặng/phôi gốc theo công thức chuẩn.
   Khi chưa có thành phố, dùng NPC có thể triệu hồi để QA **cùng một tuyến xử
   lý server** với NPC đặt trong thế giới sau này. Không tự cấp máy hoặc cấp
   nguyên liệu bằng tương tác. Đơn giá và lượng giới hạn cần cân theo nhà cung
   cấp/trữ lượng; không dùng các giá mẫu xung đột trong File 09 làm giá cuối.
   Hai bản vẽ vẫn có điều kiện riêng: bản vẽ lò #181 mua ở Hội Thợ Săn hoặc
   từ trạm nghiên cứu; bản vẽ máy ép #182 từ hợp đồng Rank C hoặc loot mỏ.
   Lệnh triệu hồi chỉ đặt NPC kiểm thử; không chứng minh đường kiếm bản vẽ.
3. **Tự sản xuất:** sau khi đặt máy, dùng nhiên liệu/nguồn Mana, nguyên liệu và
   chỗ trống đầu ra, theo máy trạng thái ở [File 06](../integrated_rework/06_BLOCKS_AND_MAGITECH_MACHINES.md).
   Rút một lô gốc → gia công → kiểm nhận phôi hợp lệ. Pause không sinh vật phẩm;
   đập máy giữa chừng vẫn chỉ trả vật phẩm đang thật sự nằm trong máy.
   Lò dùng `soul_cinder_coal` hoặc Pylon đã cấp Mana, không mặc định dùng than
   vanilla. Hai máy cần **2 lõi lắp máy**. Nếu cấp trực tiếp cho máy ép mà không
   có Pylon đang hoạt động, dự trữ **lõi thứ 3** để chạy mẻ đầu. Đặt được máy
   hoặc đặt được một Pylon chưa có điện không tính là sản xuất.
4. **Rèn trang bị:** phôi luyện + linh kiện gia công → rèn/hiệu chỉnh trên
   đe Magitech. Không có công thức crafting table song song cho cùng món.
   Công cụ và vũ khí không yêu cầu người chơi phải mang đúng hệ để dùng; cộng
   hưởng được xét theo điều kiện thực tế của [File 04](../integrated_rework/04_WEAPONS_TOOLS_FORGING_ENCHANTING.md),
   không biến trang bị thành quyền mở một trường phép.

## Cổng kiểm thử trước khi gọi là hoàn thiện

- Từ world mới không có kho dự trữ, có đường kiếm hai bản vẽ, đủ phôi kim
  loại/nhựa/lõi và nguồn năng lượng. Nghiệm thu khi **hai máy do người chơi
  lắp tự gia công được mẻ đầu** mà không cần thêm giao dịch gia công NPC.
  Chạy riêng ca triệu hồi NPC để kiểm tuyến server; không dùng nó thay bằng
  chứng survival tự nhiên.
- Một mẻ gia công đầu tiên qua NPC dùng đúng nguyên liệu, currency và khoảng
  cách; giao dịch từ chối khi thiếu/đầy kho không đổi bất kỳ số dư nào.
- Hai người lấy/đập máy cùng lúc, Hopper đầy, di chuyển chunk, restart ở
  trước/sau tick hoàn tất: không nhân đôi, không mất đầu vào hợp lệ.
- Làm được ít nhất một công cụ/vũ khí bằng chính phôi tự làm và thử cộng
  hưởng với một hệ khác; không grant Mastery chỉ vì trang bị được kích hoạt.

Vòng quặng và tu luyện đầu game không phụ thuộc vào dịch vụ/máy nói trên.

## Món nghiệm thu đầu tiên: Thương Dẫn Ma Chiến Thuật

Dùng ID hiện có `arcanaworld:arcana_spear`, đầu vào File 05 #195 là
**2 `flame_forged_ingot` + 2 gậy**, trên tuyến rèn Magitech; không dùng
recipe bàn chế tạo hay miễn vật liệu. Công đoạn thợ gia công phôi phải
tiêu đúng đầu vào của #023, chốt phí và số lượng đầu ra trước khi thử.
Thương nhận được là đồ sở hữu bình thường, có hao độ bền và không có dấu
cho mượn. Kết thúc nhiệm vụ không được thu hồi thương đó.

Khi thử Anti-Charge, giữ khoảng 3 block, so đòn thường với cú vồ thật
nhắm đúng người cầm thương; dùng cùng hồi đòn và loại trừ chí mạng.
Hệ số trước giáp: **1,00× thường, 1,25× chống lao**. Dưới 1,8 block là
**0,80× thường, 1,00× chống lao**. So HP sau giáp không đảm bảo ra đúng 25%.
Kiểm thêm cú vồ nhắm người khác không kích hoạt cộng hưởng.

## Bản thử giao việc làng → trả phí rèn (mới có bộ lập kế hoạch)

Nguồn cân bằng: [File 09 §§5.2–5.3](../integrated_rework/09_PROFESSIONS_AND_SKILL_TREES.md)
và [File 05 #002, #023, #195](../integrated_rework/05_MATERIALS_AND_ITEM_CATALOG.md).
Những số lượng File 09 chưa nêu là thông số thử, không phải giá toàn mod.

| Hành động | Đầu vào thử | Đầu ra thử |
| --- | --- | --- |
| Giao việc làng | 4 than đá (không phải than củi), 2 thỏi sắt, 8 lúa mì, 2 `raw_ember` | 150 đồng `credit_token_1` và 3 bánh mì, một lần mỗi người chơi mỗi world |
| Thuê Thợ Rèn Thôn Quê rèn thương T2 | 150 đồng `credit_token_1`, 2 `flame_forged_ingot`, 2 gậy | 1 thương thường, không có dấu đồ mượn |

Chỉ dùng đồng tín chỉ mệnh giá 1 trong pilot; chưa hỗ trợ ví, ATM, trả tiền thừa,
mệnh giá 100, dùng hết suất để đổi vật phẩm khác hay mua bán ngược. 150 ₳
là phí **rèn cuối**, không định giá luyện phôi T3. Công thức phôi #023 là
1 sắt + 2 `raw_ember` mỗi mẻ; không gộp với nguyên liệu giao việc làng,
không cấp phôi qua giao việc. Một người có thể mang tiền đã kiếm hợp lệ
từ người chơi khác để rèn mà không phải làm nhiệm vụ trước.
Nếu dùng phôi cấp sẵn khi kiểm tra đường rèn, ghi là ca thử cô lập,
không phải vòng Survival từ quặng đến thương.

`WorkshopPilot` chỉ tính một ảnh túi đồ mới từ 36 ô túi chính, không gọi
NPC, đăng ký tiền/phôi, cấp đồ hay ghi save. Nó giả lập trừ đủ trước rồi
xếp đủ mọi đầu ra: thiếu một đồng, thiếu phôi hoặc không đủ chỗ cho bánh
mì đều giữ nguyên ảnh túi ban đầu. Không trừ đồ sửa đổi, vật đặt tên hoặc
đồ mượn; phần nối Minecraft phải so đúng item và components mặc định,
giữ nguyên NBT các ô không đổi.

### Cổng nối Minecraft trước khi bật

- NPC Thôn Quê là vai trò riêng, không biến Quan Đăng Ký thành thợ rèn.
  Dùng một đường xử lý cho NPC triệu hồi khi test và NPC đặt tự nhiên sau này.
  Server kiểm người sống, cùng chiều, NPC còn tải và thấy được, không quá 8
  block, cùng phiên và đúng vai trò cho cả nộp việc lẫn rèn; gửi lệnh cũ sau
  khi rời phiên phải bị từ chối. Không nhận số lượng/giá từ client.
- Biên nhận giao việc có ID ổn định theo người chơi và nhiệm vụ, duy trì qua
  restart. Rèn dùng ID giao dịch theo yêu cầu server; replay cùng yêu cầu không
  rèn thêm thương. Kiểm lần nữa trên server thread, rồi lưu tiền/nguyên liệu,
  đầu ra và biên nhận cùng lần ghi native inventory. Không đánh dấu trả thưởng
  ở một file khác trước khi túi đồ xác nhận đã lưu. Tái dùng khả năng kiểm
  receipt/túi trên đĩa của `NativeInventoryCommit` và kiểm độ bền ghi của
  snapshot/rename trước khi xác nhận. Khi kết quả lưu chưa rõ, không tự cộng
  lại đầu ra hay hoàn tiền; đóng giao dịch và đối soát từ bản ghi đã nạp lại.
- Nghiệm thu với hai người dùng cùng NPC, 149/150 đồng, thiếu phôi/gậy, túi
  đầy, đổi vật ngay trước khi bấm, bấm lặp, logout, mất chunk và khởi động lại
  quanh lần ghi. Kiểm 150 đồng xếp tối đa 64/64/22 trong túi trống, không
  xóa bản thương mượn, và chỉ có một thương mới cho một khoản phí hợp lệ.
