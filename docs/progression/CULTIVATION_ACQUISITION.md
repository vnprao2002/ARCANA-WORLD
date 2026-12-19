# Nguồn nguyên liệu tu luyện đầu game

Phạm vi: bản Java/Fabric trong `product/`, dựa trên File05 Ch. 1.1, File08 Ch. 1 và File10 Ch. 2. Không đổi ID vật phẩm, quái hay save cũ; không đổi phần thưởng nhiệm vụ Nhện Gai.

| Nguồn | Cách kiếm trong Survival | Kết quả |
| --- | --- | --- |
| Thủy Tinh Quặng | Đào ở đại dương sâu hoặc biển ấm (độ cao sinh mạch Y −64…16), dùng cuốc sắt trở lên | `arcanaworld:raw_aquamarine` |
| Mộc Tinh Quặng | Đào trong vùng rừng, rừng rậm, đầm lầy hoặc Hang Cây Tươi Tốt (độ cao sinh mạch Y −30…40), dùng cuốc sắt trở lên | `arcanaworld:raw_verdant` |
| Nhện Gai Axit hoang dã | Săn ban đêm hoặc nơi đủ tối trong rừng rậm, đầm lầy và đầm lầy ngập mặn, ở Normal/Hard hoặc Easy | Một chỉ tơ; hai lần lăn độc lập: 50% một Mộc Tinh Thô, 35% một Độc Dược Bào Tử |

Cả hai nhóm quặng có hai dạng đá thường và đá phiến sâu. Silk Touch giữ khối quặng; Fortune dùng công thức quặng vanilla trên nguyên liệu thô. Quặng sinh khi tạo chunk mới, không chèn lại vào chunk cũ. Biome đặc thù (Đầm Bào Tử, Rừng Nguyên Sinh, Rãnh Đại Dương) chỉ có quy tắc mở rộng nếu được đăng ký; bản này không tự thêm những biome này. Mật độ mạch và trọng số Nhện Gai là tham số khởi đầu, chưa đo tần suất trên nhiều seed. Nhện Gai hoang dã sinh theo giới hạn quái vanilla, không cần lệnh hay cấu hình nhiệm vụ thử. Khác với quặng, Nhện Gai có thể spawn cả trong chunk cũ nếu biome, độ khó, ánh sáng và giới hạn quái cho phép. Quặng và spawn được đăng ký ngay cả khi tắt `-ProgressionTest`. Hạ Nhện Gai hoang dã vẫn có thể cập nhật hồ sơ Arcana, nên tắt cờ không biến save chính thành chỉ đọc.

Khi đã có 4 len trắng, 2 Mộc Tinh Thô và 1 Thủy Tinh Thô, dùng công thức Bồ Đoàn Thiền Định của bản tích hợp. Nhang cần 2 ván gỗ, 1 Mộc Tinh Thô, 1 than gỗ. Hai lối kiếm Mộc Tinh là đào quặng và săn Nhện Gai; săn Nhện Gai không cho Thủy Tinh. Chỉ tơ và nguyên liệu xác suất không thay thế biên nhận EXP Độc/Mộc từ luồng phần thưởng đã có.

## Chạy kiểm thử trong Minecraft

Dùng launcher `product/tools/run_client.ps1` trên Windows hoặc Gradle `-p product runClient`. Tạo thế giới mới thử nghiệm, kiểm tra ở Survival; không dùng world lưu chính.

1. Tìm rừng rậm/đầm lầy và một đại dương sâu. Khai thác quặng mới bằng cuốc đá rồi sắt; kiểm hai biến thể đá/phần thưởng thực (không dùng Creative để kiểm rơi đồ). Lặp lại với Silk Touch/Fortune.
2. Ở rừng rậm/đầm lầy tối, theo dõi Nhện Gai hoang dã sinh tự nhiên và săn. Kiểm chắc có 1 chỉ tơ; tỷ lệ nguyên liệu chỉ kiểm được trên nhiều lần săn. Đối chiếu với biome đồng bằng và chế độ Peaceful không có lượt sinh loài này.
3. Lấy nguyên liệu thật vừa kiếm để chế tạo bồ đoàn và nhang. Đặt bồ đoàn, thử ngồi thiền và thắp nhang theo [hướng dẫn Vòng chế tạo và thiền](CULTIVATION_CRAFTING.md).
4. Có thể dùng `/place feature arcanaworld:early_aquamarine_ore` hoặc `/place feature arcanaworld:early_verdant_ore` trong vùng thử nghiệm để khoanh vùng lỗi tài nguyên. Lệnh này kiểm feature, không chứng minh phân bố theo biome và độ cao.
