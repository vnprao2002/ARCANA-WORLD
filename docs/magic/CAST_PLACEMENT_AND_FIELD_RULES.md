# Chọn điểm thi triển và phạm vi kỹ năng

Chỉ áp dụng cho bản Java/Fabric trong `product/`. File 03 vẫn là nguồn gốc
cho các ID, ngưỡng mở, thông số khởi điểm và vai trò; tài liệu này quy định
cách người chơi điều khiển từng kiểu chiêu và cách nghiệm thu.

## Cách chia chiêu

- **Đặt điểm/vùng:** giữ phím để xem tâm và biên tác động, di chuyển tâm bằng
  hướng nhìn trong tầm chiêu, thả để xác nhận, X để hủy trước khi gửi.
  Hiển thị báo chắn theo loại phép, không ép mọi phép vào cùng một mặt phẳng.
- **Hướng:** tia, đạn và lưỡi chém dùng hướng phù hợp lúc thi triển. Vùng nổ
  của vật phóng phát sinh từ va chạm thực tế, không phải điểm nhìn tĩnh.
- **Tường theo hướng:** Địa Chấn Thiết Tường cách 3 block, Tường Băng
  Vĩnh Cửu cách 4 block; cả hai có khung danh nghĩa 5 × 3 × 1. Không chốt
  điểm tự do như Thiên Thạch: lúc phát phép, tường dùng lại hướng lúc đó.
  Ô vuông xanh chỉ chỗ **có thể dựng theo dữ liệu client**; dấu × đỏ là
  ô bị chắn. Hình thoi vàng của tường Băng là ô có thể gây tiếp xúc, không
  đặt khối và không hứa gây sát thương. Server vẫn quyết định quyền dựng,
  va chạm và từng khối thực sự xuất hiện.
- **Mục tiêu:** Hoán Đổi Tọa Độ, Huyết Chú và các dấu theo dõi cần thực thể
  hợp lệ. Điểm đánh dấu không phải là quyền dịch chuyển vào khối hoặc gắn dấu
  lên mục tiêu đứng sau vật cản.
- **Tự thân:** Hào Quang Hồi Phục, Rừng Cây Thần Cổ Đại và vòm Âm Thanh
  vẫn phát huy vai trò hỗ trợ quanh người dùng. Không tăng tầm đặt chỉ vì
  một chiêu là Ultimate.

| Chiêu đặt điểm | Tầm đặt (block) | Vùng |
| --- | ---: | --- |
| Hỏa · Vòng Xoáy Hỏa Tụ | 8 | bán kính 5 |
| Hỏa · Hỏa Ngục Thiên Tai (Ultimate) | 30 | bán kính 10 |
| Mộc · Dây Leo Trói Buộc | 12 | bán kính 3,5 |
| Mộc · Bụi Gai Cuồng Bạo | 14 | 8 × 8 block theo mặt đất |
| Trọng Lực · Vùng Vô Trọng Lực | 14 | bán kính 5 |
| Trọng Lực · Chân Trời Sự Kiện Sụp Đổ (Ultimate) | 24 | bán kính 12, cao 6 |

Tầm đặt, vùng trúng, tầm bay và trần mục tiêu là các số riêng. Ví dụ Ultimate
Quang có tầm đặt 25 block, nhưng cột Ø8 block: cột tập trung sát thương/hỗ trợ
thay vì luôn to hơn vùng nổ thường. Bản này không tăng hàng loạt bán kính, Mana,
sát thương hoặc cooldown trên cả 17 hệ.

## Đồng bộ với máy chủ

- Xem trước và nhận cast cùng dùng `SpellAim`. Client gửi hướng lúc nhả;
  server tự dò từ mắt trong map server, so hướng với góc nhìn được đồng bộ
  và chỉ giữ vị trí/thực thể do chính server tìm. Viền đỏ không gửi cast;
  tường và chunk chưa nạp không tự biến thành điểm đặt phía sau vật cản.
- Vùng đặt điểm cố định tâm và hướng hình chữ nhật khi bắt đầu niệm.
  Di chuyển ra quá tầm, đóng đường nhìn hoặc lấp điểm sau khi bắt đầu thì
  server từ chối ở lúc phát chiêu; hoàn khoản Mana đã giữ và bỏ hồi của
  lần cast vô hiệu. Không hoàn khi đạn/tia hợp lệ bắn trượt.
- Skyfall phải có đường rơi thông tới nền; Swap phải còn tầm nhìn và hai
  điểm đáp trống. Tường tạm chỉ xét từng ô hợp lệ; vẫn tính là phát chiêu
  nếu dựng được ô hoặc gây hiệu ứng tiếp xúc thật.
- Giữ quy tắc ngắt chiêu riêng: Skyfall bị hard CC/chết trong nửa đầu
  niệm vẫn chỉ hoàn 50% Mana và tính 30% hồi. Đó không phải lỗi đặt điểm.

## Hai trường có hiệu lực theo hiện diện

- Vùng Trì Hoãn Thời Gian và Chân Trời Sự Kiện: khi rời vùng, xóa hiệu ứng
  do đúng lần cast đó tạo. Vào lại khi trường còn sống thì xét lại theo
  thời gian còn lại và luật miễn/diminishing của mục tiêu, không cấp thêm
  thời gian cho trường. Không xét lại mỗi tick khi mục tiêu vẫn ở trong.
- Ngưng Đọng Thời Không (Ultimate Thời Gian) và treo của Vùng Vô Trọng Lực
  không dùng quy tắc vào lại trên. Giữ một lần xử lý khống chế trên mỗi
  mục tiêu cho từng cast. Trường chậm đạn và luật bẻ quỹ đạo không thay đổi.

## Playtest

Trong hồ sơ test, để chế độ âm thanh mặc định và gán các ô chưa có phím qua
Options → Controls. Đối chiếu số ở trên với khu vực trống có mốc block và một
bức tường. Thử X trước khi thả, thả ở rìa tầm, bị ngắt giữa niệm, và thử
thi triển lại sau hồi chiêu. Kiểm tra trường Thời Gian/Trọng Lực lúc vào,
ra, rồi vào lại; Ultimate hỗ trợ phải vẫn ở bên người dùng. So sánh góc nhìn
thứ nhất và F5. Test Java tách biệt với chấp nhận hình ảnh và thực chiến.


### So dấu ngắm tường với khối thật

Ở chỗ phẳng, giữ tâm trống và chặn một cột bên bằng đá hoặc rương. Giữ
chiêu Đất: cột bị chắn không được tô như ô dựng được. Thả và so khối xuất
hiện ở 1P/F5; rương không bị thay, viền phát phép chỉ có ở khối được dựng.
Lặp lại với Băng và một mob có thể nhận sát thương nằm trong ô trống: ô
tiếp xúc không dựng xuyên mob. Xoay trong lúc niệm và đối chiếu với một
phép chốt điểm như Thiên Thạch. Dấu ngắm là ước lượng, không thay kiểm tra
quyền máy chủ hoặc bảo đảm cảnh khi địa hình/thực thể đang di chuyển.

### So phản hồi từ máy chủ trong cùng vòng thử

- Với Hỏa Ngục Thiên Tai, thử một điểm trống trong tầm, rồi lặp lại ở vị trí
  hợp lệ nhưng dựng mái chắn sau khi bắt đầu niệm. Lần thứ hai không phát
  va chạm và hoàn khoản đã giữ; HUD báo **Hướng hoặc mục tiêu không hợp lệ**,
  không khẳng định ngoài tầm. Nếu dấu ngắm đã đỏ từ trước khi thả, đó là
  cảnh báo cục bộ và client không gửi yêu cầu.
- So với tia/đạn thi triển hợp lệ nhưng bắn hụt, chưa hồi xong, và thiếu
  Mana. Các trường hợp này vẫn giữ luật và nhãn riêng.
- Trong world fixture Âm/Dương riêng, nhấn V lần nữa khi ô nội tại còn hồi:
  HUD báo **Đổi dạng đang hồi**. Nhấn một trong bốn ô chiêu đang hồi phải
  vẫn báo **Chiêu đang hồi**, kể cả ngay sau khi đổi dạng.
