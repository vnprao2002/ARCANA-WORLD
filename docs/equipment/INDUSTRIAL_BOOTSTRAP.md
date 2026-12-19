# Lộ trình mở máy Magitech và rèn trang bị

Tài liệu quyết định thiết kế cho các bước **chưa triển khai**. Không phải danh
sách công thức có thể sử dụng trong bản survival hiện tại.

## Vòng phụ thuộc phải tháo trước khi phát hành

Trong [File 05](../integrated_rework/05_MATERIALS_AND_ITEM_CATALOG.md),
`induction_smelter` cần `flame_forged_ingot` do chính lò đó sản xuất.
`hydraulic_densifier` cần `stabilized_energy_core` do chính máy ép tạo,
và tay thủy lực lại cần cả tấm ép và thỏi Khinh Lôi từ lò. Không mở khóa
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
3. **Tự sản xuất:** sau khi đặt máy, dùng nhiên liệu/nguồn Mana, nguyên liệu và
   chỗ trống đầu ra, theo máy trạng thái ở [File 06](../integrated_rework/06_BLOCKS_AND_MAGITECH_MACHINES.md).
   Rút một lô gốc → gia công → kiểm nhận phôi hợp lệ. Pause không sinh vật phẩm;
   đập máy giữa chừng vẫn chỉ trả vật phẩm đang thật sự nằm trong máy. Dùng máy
   của người chơi thay vì phụ thuộc NPC để sản xuất tiếp.
4. **Rèn trang bị:** phôi luyện + linh kiện gia công → rèn/hiệu chỉnh trên
   đe Magitech. Không có công thức crafting table song song cho cùng món.
   Công cụ và vũ khí không yêu cầu người chơi phải mang đúng hệ để dùng; cộng
   hưởng được xét theo điều kiện thực tế của [File 04](../integrated_rework/04_WEAPONS_TOOLS_FORGING_ENCHANTING.md),
   không biến trang bị thành quyền mở một trường phép.

## Cổng kiểm thử trước khi gọi là hoàn thiện

- Từ world mới, người chơi có thể đi đến hai máy đầu tiên mà không làm ra
  một linh kiện trước khi có cách hợp lệ để sản xuất nó.
- Một mẻ gia công đầu tiên qua NPC dùng đúng nguyên liệu, currency và khoảng
  cách; giao dịch từ chối khi thiếu/đầy kho không đổi bất kỳ số dư nào.
- Hai người lấy/đập máy cùng lúc, Hopper đầy, di chuyển chunk, restart ở
  trước/sau tick hoàn tất: không nhân đôi, không mất đầu vào hợp lệ.
- Làm được ít nhất một công cụ/vũ khí bằng chính phôi tự làm và thử cộng
  hưởng với một hệ khác; không grant Mastery chỉ vì trang bị được kích hoạt.

Vòng quặng và tu luyện đầu game không phụ thuộc vào dịch vụ/máy nói trên.
