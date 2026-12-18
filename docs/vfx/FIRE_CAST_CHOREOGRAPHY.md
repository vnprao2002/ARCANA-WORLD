# Hỏa: cách thi triển và checklist kiểm tra

Danh mục: [File 03](../integrated_rework/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md).
Các mẫu anime dùng để tham khảo nhịp và bố cục động tác, không phải mẫu texture hay kỹ năng mới.
Bản này không đổi thông số, vùng trúng, lực kéo, khóa hồi, Mana hay thời gian cast.
Không rung camera, không chớp sáng toàn màn hình; âm thanh vị trí theo thanh âm lượng Players.
Các âm nguyên gốc có thể tạo lại bằng `product/tools/author_fire_audio.py`.

| Kỹ năng | Ngôn ngữ chuyển động, nhịp thật | Kiểm tra ở F5 và góc nhìn thứ nhất |
| --- | --- | --- |
| Hỏa Thiểm Kiếm | Không niệm chú hay vòng phép. Vung tay ở release sau 4 tick, hai lưỡi lửa chém ngang hình hộp, dư ảnh tắt nhanh. Cú chém và trúng có tiếng riêng. | Chém hụt vẫn thấy mặt cắt, không có glint hoặc hit marker; chém trúng thấy glint đúng mob. Cú vung không bị che hoàn toàn bởi model người. |
| Vòng Xoáy Hỏa Tụ | 10 tick, các dòng than cuộn vào đúng tâm đã chọn; sau release dải lửa xoắn cao hơn gần lõi. Không phủ một tấm decal lên mặt đất. Dừng khi vùng lực kéo hết hạn. | Nhắm lệch khỏi chân, quan sát chuyển động kéo vào tâm và hết đúng sau khoảng 3 giây. Thấy được hướng xoáy cả khi đứng trong lẫn ngoài vùng. |
| Hỏa Xà Trùng Kích | 8 tick, lửa xoắn trước bên tay; đầu xà khối với hàm, sừng và đuôi uốn theo projectile. Tia lửa tại điểm nổ rồi vòng xung kích ngoài sau 2 tick. | Bắn ngang, ngẩng, cúi; kiểm tra đầu xà đổi hướng theo vector bắn, dừng ở tường/mob chứ không bay xuyên. Quan sát cả hai nhịp va chạm từ bên ngoài. |
| Hỏa Ngục Thiên Tai | 30 tick, mốc viền thưa và tàn lửa hội tụ phía trên đích; ngưng hội tụ cuối windup; vật thể thực rơi xuống, sóng chấn động tại va chạm, tro đỏ còn ở điểm rơi đúng theo vùng tồn tại. | Đặt đích trước mặt, quay lên để nhìn đường rơi rồi nhìn xuống để kiểm tra vị trí và dư âm. Hủy lúc đang cast thì không có thiên thạch hay tiếng nổ. Tro tắt khi vùng hết hạn. |

Kiểm tra thêm: cửa sổ nhỏ và toàn màn hình; đổi GUI Scale; mở sổ khi chỉ có Hỏa và khi có nhiều hệ; lật trang hệ không được đổi hệ cho tới khi chọn. Tên skill, phím, Mana và hồi chiêu phải rõ, bốn hàng phải đọc được (cuộn nếu GUI rất thấp). Chọn tượng mục tiêu hoặc mob trong world test khi cần phân biệt hit với miss.
Không coi biên dịch/unit test là nghiệm thu chuyển động, âm thanh hay hình ảnh trong game.
