# Nghiệm thu chung: Quang, Phượng Hoàng, Totem và tử trận

**Chưa triển khai toàn bộ trong product.** Bản hiện tại chặn ở hook trước
Totem để thử Quang; chưa có bước Phượng Hoàng. Checklist này là điều kiện
trước khi mở tính năng, không phải kết quả chạy Minecraft.

## Luật cần giữ

- Với đòn chí tử hợp lệ, thứ tự là **Quang → Phượng Hoàng → Totem vanilla
  → tử trận**. Void và `/kill` không đi vào chuỗi. Last Stand là khiên cho
  đòn không chí tử, không được chèn vào chuỗi cứu mạng.
- Quang giữ **10% HP tối đa** (product giữ tối thiểu 1 HP), Phượng Hoàng
  giữ **30% HP tối đa**. Mỗi nguồn có ICD **900 giây riêng**, không đặt hồi
  900 giây lên nguồn còn lại. Cửa sổ chung **200 tick** chặn cứu lần nữa,
  không miễn sát thương. Totem chỉ dùng ở tay chính/tay phụ theo vanilla.
- Bùa ID `arcanaworld:phoenix_rebirth_feather_charm` (#175) được xét trong
  túi chính, bao gồm hotbar, hoặc tay phụ. Chọn đúng một stack xác nhận trên
  server, tiêu đúng một bùa nếu Phượng Hoàng thắng. Không dùng ô giáp, vật
  phẩm lồng trong túi/rương, hay khe phụ kiện làm nguồn.
- Các nguồn không được chọn không mất item, không nhận ICD. Không chạy
  reset Mana/hồi chiêu, trừ EXP hay xử lý tử trận nếu nhân vật được cứu.

## Triển khai và phục hồi

Gắn vào một luồng chí tử phía server trước vanilla. Không sao chép bộ chọn
cũ dùng cooldown trong map phiên và thử Last Stand trên đòn chí tử. Bộ xử
lý giao dịch Phoenix của runtime cũ là tài liệu đối chiếu; transaction tiêu
catalyst trong product là mẫu biên nhận/lưu lại, nhưng kế hoạch khe của nó
chỉ có túi chính và kết quả của nó không phải HP.

Giao dịch Phoenix phải gắn khe + stack cụ thể với một biên nhận, tồn kho
sau trừ, HP được cứu, ICD Phoenix và mốc khóa chung. Xác định rõ ranh giới
trước/sau commit và khôi phục đúng một lần dù lỗi giữa hai nơi lưu. Sau khi
đã chuẩn bị hoặc có khả năng đã tiêu bùa, không được âm thầm thử Totem: có
thể tiêu cả hai. Khi trạng thái chưa rõ phải dừng tiến trình của phiên liên
quan cho tới khi đã đối chiếu được biên nhận. Giữ phần tử trận ở đường chết
thật và tách mã cứu mạng khỏi nguồn cấp vật phẩm.

## Một vòng kiểm thử

| Ca | Kết quả phải có |
| --- | --- |
| Quang, bùa và Totem đều đủ điều kiện | Quang giữ 10% HP; bùa, Totem và ICD riêng của bùa không đổi. |
| Quang không sẵn sàng, có bùa và Totem | Hai lượt với bùa trong túi chính/tay phụ: giữ 30% HP, mất đúng một bùa, Totem còn nguyên. Lặp lại với nhiều stack để kiểm không trừ hai. |
| Không chọn được Quang hoặc Phượng Hoàng, đang cầm Totem | Totem thực thi vanilla; không mất bùa đang hồi. Totem chỉ nằm trong túi không cứu. |
| Hai đòn chí tử cùng tick hoặc trước mốc 200 tick | Chỉ nguồn đầu tiên của lượt đầu có hiệu lực; đòn kế vẫn gây sát thương, không tiêu nguồn thứ hai. Thử tại +199 và +200 tick. Bao gồm trường hợp Totem cứu trước: phải kiểm mốc khóa chung mà không thay luật dùng Totem. |
| Sau đổi chiều, relog, respawn và restart | Mốc 200 tick và ICD của hai nguồn mod đọc từ thời gian thế giới; không làm mới cooldown khi đổi hệ hoặc chết. So mốc ngay trước và ngay khi ICD hết. |
| Không còn nguồn, Void hoặc `/kill` | Tử trận theo luật đang chạy ở mode thử; Void/`/kill` không tiêu nguồn cứu. Không kích hoạt Last Stand như nguồn hồi sinh. |
| Lỗi trước khi trừ; sau trừ có biên nhận; sau khi lưu trạng thái; chạy khôi phục lại | Không mất bùa nếu chưa commit, không trừ/cứu hai lần nếu đã commit, không tự chuyển sang Totem khi giao dịch còn chưa rõ. Đối chiếu HP, số bùa và các mốc sau khi khởi động lại. |

Dùng world riêng, fixture có kiểm quyền chỉ để tạo tình huống thử. Không
thêm công thức bàn chế tạo đầu game để thay cho nguồn bùa cuối game. Bộ
GameTest đào/craft/nhang hiện tại không kiểm các tình huống này.

Hợp đồng gốc: [File 02, mục 6.2–6.3](../integrated_rework/02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md)
và [File 05, mục 4.2, Item #175](../integrated_rework/05_MATERIALS_AND_ITEM_CATALOG.md).
