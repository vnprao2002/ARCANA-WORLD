# Vòng thu thập → chế tạo → thiền định

Bản product Fabric 1.21.1. Các tỉ lệ và ID bên dưới lấy từ File05 và File06; đây không phải xưởng Magitech hay các chế độ chơi khác.

## Một vòng sinh tồn thật

1. Tìm Thủy Tinh Quặng ở biển sâu, dùng cuốc sắt trở lên để lấy `raw_aquamarine`. Mộc Tinh `raw_verdant` lấy theo quặng hoặc loot hiện hành. Không đổi tỉ lệ nhện cung cấp Mộc Tinh.
2. Trên bàn chế tạo: **4 len trắng + 2 Mộc Tinh + 1 Thủy Tinh** → **1 Bồ Đoàn Thiền Định Ngưng Thần**. Có mục mở khóa công thức trong sách chế tạo khi nhặt được nguyên liệu đặc trưng.
3. Chẻ gỗ ra ván, nung một khúc gỗ thành than củi. **2 ván bất kỳ + 1 Mộc Tinh + 1 than củi** → **1 Nhang Định Thần Ngưng Khí**. File05 cho phép ván/mùn cưa; chọn ván có sẵn trong bản này, không thêm ID mùn cưa.
4. Đặt nhang cách bồ đoàn không quá **4 block theo khoảng cách 3D**. Dùng bật lửa vanilla để thắp. Một nén cháy **6.000 tick (5 phút)**, không nạp lại hoặc kéo dài; phá nén đang cháy không hoàn vật phẩm. Đây là quyết định kỹ thuật cách thắp/tiêu hao của lát cắt, không thay công thức. Khi hết hạn, nén biến mất. Mốc hết hạn lưu theo tick thế giới; khi chunk không tải, không ép tải và nén hết hạn khi chunk được tải lại.
5. Dùng bồ đoàn ngoài giao tranh. Mức hồi nền ×2; **có ít nhất một nén cháy hợp lệ: ×2,5**, không cộng thêm khi nhiều nén. Từ phút thiền tích lũy thứ 5 chỉ còn nửa mức cộng thêm (×1,5 hoặc ×1,75 có nhang); từ phút 10 chỉ hồi Mana tự nhiên. Đứng dậy, đổi bồ đoàn hay relog không đặt lại bộ đếm; rời bồ đoàn rồi trực tiếp hạ quái đủ điều kiện mới hồi lượt. Đi/nhận sát thương vẫn hủy thiền theo quy tắc hiện có. Vòng chế tạo/đốt nhang dùng được trong chế độ survival; buff thiền chỉ dùng nơi môi trường đã bật **cultivation playtest**, giữ nguyên khóa an toàn tiến trình của bản product.

Để thử trong bản phát triển: đặt hai nén ngoài và trong đúng biên 4 block, thắp lần lượt, di chuyển/nạp lại chunk, phá một nén đang cháy hoặc để hết thời gian. So số Mana trước/sau, thử đa nén và xác minh sát thương hủy thiền. Không dùng mục test này trên world tiến trình đang chơi. 

## Vì sao chưa mở công thức máy

File05 #041 cần 4 `flame_forged_ingot` và một `stabilized_energy_core` để làm lò; #023 lại cần chính lò để luyện thỏi đầu tiên. #042 máy ép cũng cần lõi mà #028 giao cho chính máy ép sản xuất. Đây là các vòng phụ thuộc khởi đầu, không tự giải bằng công thức vòng hay chiến lợi phẩm phá cân bằng. [Lộ trình tiếp theo](../equipment/INDUSTRIAL_BOOTSTRAP.md) chọn một dịch vụ công xưởng NPC để gia công mẻ đầu với nguyên liệu thật. Không có đường vòng, công thức công nghiệp, thỏi tặng hay nguồn Đan mới trong patch này.

Nguồn: `docs/integrated_rework/05_MATERIALS_AND_ITEM_CATALOG.md` (#007, #008, #010, #023, #028, #041–042, #049, #057), `docs/integrated_rework/06_BLOCKS_AND_MAGITECH_MACHINES.md` (mục 4 và MC-TEST-08).

Bộ [GameTest nhóm sinh tồn](SURVIVAL_GAMETEST.md) kiểm riêng phần đào block
đặt sẵn, recipe đã nạp và nén nhang hết hạn; không thay lượt chơi survival.
