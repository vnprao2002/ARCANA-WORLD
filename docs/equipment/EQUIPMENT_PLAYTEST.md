# Thử vũ khí và công cụ trong product

Đây là đợt đầu theo File 04, không phải nghiệm thu đủ 28 vũ khí và 17 công cụ. Mở một world thử đơn người riêng có cheat. Từ thư mục gốc chạy:

```powershell
.\product\tools\run_client.ps1 -EquipmentTest
```

Thêm `-ProgressionTest` nếu muốn dùng vòng Thức tỉnh/Tu luyện trên một world mới. Nếu đã có hệ phép trong world đang thử thì không cần cờ đó. Hai món chưa có cách nhận trong survival thông thường; dùng:

```mcfunction
/give @s arcanaworld:arcane_focus
/give @s arcanaworld:construction_wand
```

## Pháp Khí Tập Trung Tinh Thể

1. Dùng cùng một phép đạn bay, cùng hệ và cùng Mastery. So sánh khi tay trống, cầm pháp khí tay chính, cầm tay phụ và cầm hai pháp khí. Phải thấy mức giảm Mana và tốc độ đạn chỉ đến từ tay chính, không nhân đôi.
2. Đổi tay khi phép đang niệm hoặc vừa bắn. Chi phí và tốc độ đạn của lần cast đã chấp nhận phải dùng cùng một snapshot; lần cast mới dùng tay hiện tại.
3. Thử phép tia tức thời hoặc vùng tác động: không biến tia/vùng thành đạn bay hay tăng tầm thiết kế. Thử tay chính trên nhân vật chưa thức tỉnh: không mở kỹ năng.
4. Đánh thường trúng mục tiêu trong Survival để kiểm tra hao mòn; cast phép không mòn pháp khí. Khi còn 1 độ bền, pháp khí không vỡ: hiệu ứng giảm Mana/tăng tốc đạn tắt, sát thương cận chiến giảm thêm 75%. Đợt này chưa có dịch vụ sửa hoặc khảm Magitech cho hai món.

## Trượng Xây Dựng

1. Ở Overworld chưa mở LAN, cầm trượng tay chính và đá cuội hoặc ván gỗ thường ở tay phụ. Nhấp phải vào **mặt của khối cùng loại** để nối theo hàng; cúi + nhấp phải để nối mặt phẳng liên thông 4×4. Mỗi lần đặt tối đa 16 khối, trong tầm với hiện tại. Không thử với máy, chậu, slab hoặc khối có trạng thái.
2. Cho túi còn đúng 7 khối hoặc chặn một phần đường đặt: không được trừ quá số vị trí thực sự đã đặt. Gần hết độ bền, trượng phải dừng trước khi thử đặt phần không đủ chi phí.
3. Thử mặt có rương/máy, khối bảo vệ, vật cản và ranh chunk chưa tải; không được sửa vị trí cấm hay ép tải chunk. Khi không có bộ tích hợp kiểm quyền đã đăng ký, trượng mặc định từ chối server riêng, LAN hoặc bộ mod ngoài Arcana World + Fabric API; cờ chạy thử không gỡ giới hạn đó.
4. Thoát/vào lại kiểm kê khối và độ bền. Trước khi dùng trên save thật, kiểm thử thêm với claim adapter và bối cảnh nhiều người chơi.

Nguồn thiết kế: [File 04](../integrated_rework/04_WEAPONS_TOOLS_FORGING_ENCHANTING.md) và [File 05](../integrated_rework/05_MATERIALS_AND_ITEM_CATALOG.md).
