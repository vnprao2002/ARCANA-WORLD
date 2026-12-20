# Nghiệm thu 17 nội tại
Phạm vi: bản `product/` giữ nguyên 17 hệ, 17 ID nội tại và 68 ID chiêu chủ động.
Số và hành vi trong bảng theo bản thiết kế Word 49 trang về 17 nội tại, không dùng lại
thông số nội tại cũ trong File 03. File 03/catalog vẫn là gốc để đối chiếu registry
ID và Mana, hồi chiêu, thời gian niệm của chiêu chủ động. Bản này áp dụng 5 nội tại nền, 5 phản ứng tự động, 3 tích rồi tự xả,
3 đổi thế kết hợp và 1 chủ động thuần. Gán/đổi **V** trong mục Controls:
Kim, Ám, Trọng Lực đổi thế; Âm Thanh dùng **Dội Âm**. Mười ba hệ còn lại
không cần phím. Âm/Dương là ý tưởng hệ riêng, không đưa vào bản này.

| Hệ | Hành vi để thử | Không được xảy ra |
| --- | --- | --- |
| Hỏa | Đòn trực tiếp thật để một dấu Than Hồng lên một địch | Không cộng lớp, tick Burn không tự kích lại |
| Thủy | Dập lửa khi chọn hệ, chặn cháy/Burn | Không miễn lửa trực tiếp, nổ hoặc lava |
| Thổ | Đứng vững 1,5 giây rồi giảm cùng cú đòn và lực hất | Chạy/nhảy, đòn thứ hai hoặc tick độc không nhận lại |
| Phong | Trong không trung đổi hướng thêm, giữ độ lớn vận tốc theo vanilla | Không tăng tốc thẳng, không bảo hộ rơi hoặc sửa Elytra |
| Mộc | Cắt từ trên xuống ngưỡng 35% HP thì có khiên 6% | Ở dưới sẵn, bị chết hoặc rời hệ không giữ khiên |
| Lôi | 4 nấc; xả tối đa 2 địch phụ, mất nấc khi hết giao tranh | Không đánh lại mục tiêu chính hay xuyên tường |
| Băng | Bị chân tay cận chiến hợp lệ thì đối phương nhận Chill | Đòn xa/bị chặn không tạo phản ứng |
| Kim | Giáp ↔ xuyên giáp 6% trên phép Kim trực tiếp | Không hưởng cả hai, không xuyên khiên miễn nhiễm |
| Độc | Hai cast trực tiếp khác nhau trên một địch trong 4 giây | Không cộng lớp đổi chủ DoT mạnh, không farm dummy |
| Quang | Một đòn chí tử hợp lệ giữ 10% HP (tối thiểu 1 HP), hồi 900 giây | Void và /kill không kích hoạt |
| Ám | Ẩn ↔ Phục Kích trên mob chưa phát hiện | Không bonus PvP, không đổi thế để xóa hồi |
| Âm Thanh | V: 12 Mana, hồi 16 giây, dò tối đa 3 địch đang di chuyển | Không xuyên tường/tàng hình, dấu vị trí chỉ cho caster, không slow/damage |
| Huyết | ≤30% HP, hồi thật tối đa 2 HP đến 35%, hồi 20 giây | Không ăn theo sát thương, tick DoT hay dummy |
| Trọng Lực | Neo bớt hất từ địch ↔ Quỹ nhanh hơn trên nền | Không đổi quỹ đạo của đòn cũ, không thay trọng lực thế giới |
| Không Gian | Giá phép dịch chuyển bản thân giảm 5% theo trần chung | Không giảm mọi chiêu hoặc cooldown |
| Thời Gian | Hai ô thường khác nhau rồi một phép thường thành công để rút hồi của chính ô đó | Không tái dùng Ultimate, không sửa cooldown mới hơn hoặc hụt mà trừ nấc |
| Hỗn Mang | 3 lần trúng → một mặt Vỡ/Xô/Bọc, xoay tuần tự | Không đủ cả ba cùng lúc, đổi hệ không đổi mặt kế |

ICD của nhân vật và mặt Hỗn Mang giữ theo trạng thái lưu; dấu Độc cặp mục tiêu
ngắn hạn là state phiên server. Giữ luồng cứu mạng và khóa cứu liên tiếp hiện hành
của product (Quang trước Totem); bản này không cài thêm tích hợp Phoenix thuộc
luồng khác. Khi tích hợp Phoenix, kiểm cả [chuỗi cứu mạng và phục hồi dữ liệu](LIFESAVING_CHAIN_ACCEPTANCE.md) trong cùng một lượt thử. Tiêu chí chung: test lại khi chết, relog, đổi hệ, chống khống chế, PvP cấm,
đồng đội, dummy, hai đòn cùng tick, ping cao và các mode 1P/3P. Qua kiểm thử tự động
không có nghĩa đã nghiệm thu các tình huống này trong game.

## Cách kiểm không làm sai trạng thái
- `/arcana_fixture school <school>` trong chế độ fixture chỉ tiện mở bốn ô để thử từng chiêu.
  Lệnh tạo một hồ sơ một hệ mới, vì vậy không dùng nó để kết luận cooldown/nấc giữ qua đổi hệ.
- Dùng cùng một hồ sơ thử đã mở hai hệ, đổi bằng chỗ chọn hệ thật; so cooldown lúc chuyển đi,
  chuyển về, đăng nhập lại và sau khi chết. Dùng client thứ hai cho Dội Âm để xác nhận họ
  không thấy dấu mà caster nhận được.
