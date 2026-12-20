# Đọc sát thương trong sổ kỹ năng

Bản Java/Fabric trong `product/` dùng dữ liệu server cho cả sổ thường và sổ
gọn. Hàng kỹ năng không còn hiện sát thương trực tiếp bằng 0 với phép gây
sát thương theo thời gian. Ví dụ Vòng Xoáy Hỏa Tụ hiện **4 sát thương gốc mỗi
giây**; tooltip sổ thường kèm thời lượng vùng **3 giây**. Đây không phải tổng HP
chắc chắn mất: mục tiêu có thể rời vùng, không bị áp trạng thái hoặc có giáp.

Tooltip sổ thường tách sát thương khi trúng, DPS gốc và đòn trễ cho những pha
đã đối chiếu với executor: Kỷ Băng Hà Tận Diệt (vỡ băng +40 tick), Chân Trời
Sự Kiện Sụp Đổ (xung theo `secondary_delay`) và Ngưng Đọng Thời Không (xung cuối
vùng). Các chỉ số trúng và đòn trễ gồm hệ số Mastery hiện tại, trước khi
tính mục tiêu, kháng, giáp hay cộng hưởng. Sổ gọn có dòng chính trong tooltip.
Không suy mọi giá trị `secondary` là đòn trễ; đợt lặp, sát thương điều kiện,
hồi máu và tái kích hoạt không được diễn giải qua cùng một trường. Phép không
có số sát thương phù hợp chỉ hiện phí Mana, không gắn nhãn sát thương 0.

Không đổi hệ số, số tick, hitbox, packet ID, save hoặc bất kỳ nhánh thi triển
nào. Hai trường NBT hiển thị bổ sung là tùy chọn; thiếu thì không hiện đòn trễ.

## Ca kiểm tra trong Minecraft

- Hệ Hỏa: hover Vòng Xoáy Hỏa Tụ ở hai mức GUI Scale để mở sổ thường và gọn;
  kiểm tra giá trị DPS, tên trường và phí Mana ở cả tiếng Việt và Anh.
- Hệ Băng và Thời Gian: tooltip thành phần trúng/đòn trễ không cộng gộp thành
  một con số. Ở Mastery mặc định, Băng 18 khi trúng và 24 sau 2 giây; Thời
  Gian 42 ở cuối vùng. Sổ gọn không phải bảng liệt kê toàn bộ pha.
- Thổ Tường và Quang Hồi: không hiện sát thương 0. So hồi chiêu và Mana trước
  và sau; không dùng tooltip làm bằng chứng game đã thực sự gây trúng.
