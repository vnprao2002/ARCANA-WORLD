# Rà ảnh và sửa VFX trên đủ 17 hệ · 21/12/2026

## Bản so sánh

- [Bộ 244 ảnh gốc](https://github.com/vnprao2002/ARCANA-WORLD/tree/a12a67d87ab3f59c3a5f8ef8f870f13f3e90183a/Anh-test-Arcana-World-20261221-025937):
  7 ảnh UI, 216 ảnh của đủ 68 chiêu (17 bộ, mỗi bộ 4 thư mục), 21 ảnh
  lần ngắm bị từ chối. Đợt trước xem đủ qua bảng ảnh; đợt này phóng
  các khung hành động đại diện, đối chiếu cụ thể với renderer Java.
- Mục lục ghi ảnh được chụp từ `eb5f9bb`. Mã dùng làm đầu vào cho đợt
  sửa là nhánh review `7333fd7`; không coi ảnh trước sửa là ảnh của
  chính commit đó. Chưa có ảnh sau sửa từ Minecraft.
- Phủ đủ các hệ, không thay vì đủ số: giữ hình đã đọc được (thiên thạch,
  tường Thổ, dây Huyết và rồng voxel mới) và đổi những phần còn mờ hoặc che nhau.

## Nhận xét và thay đổi

| Hệ | Dấu hiệu ở ảnh gốc | Sửa hoặc giữ ở đợt này |
| --- | --- | --- |
| Hỏa | Vòng xoáy thưa; Hỏa Xà có đầu rõ nhưng mảng cam lớn sát camera. Thiên thạch đã có quỹ đạo rõ. | Gờ lửa xoáy thấp vào tâm. Đuôi Hỏa Xà nối các mốc vị trí server thật, bỏ đoạn suy diễn ngược; fade sát camera. Giữ thiên thạch và dáng chém Hỏa. |
| Thủy | Tiễn và Ngục khó tách ở 1P; Ultimate có thể tích tốt nhưng dễ đọc thành bát nước. | Phân nhịp tia trên đúng trục bị cắt, nhấn bọt va thật, làm vòm Ngục tròn và mặt sóng có cổ sóng/hậu lưu; giữ thể tích và rìa Ultimate. |
| Thổ | Tường có chất liệu block tốt; Ultimate +2/+6 là hàng khối vàng trơn, gần camera. | Giữ Tường. Đạn có cạnh xoay, Gai có mặt thứ hai. Ultimate có đường nứt thấp tỏa nhánh và phiến đá lệch, lấy mặt va chạm của cột đã tải một lần khi nhận RELEASE. Không vẽ phiến ở điểm không có nền. |
| Phong | Ultimate nhiều vòng ngang mỏng, nhịp kéo khó tách. | Lưỡi gió vát, vệt lướt theo đoạn di chuyển server, xoáy con theo tâm riêng, Ultimate có gờ gió leo rồi co vào các nhịp RELEASE con. Cả ngắm lẫn viền đang chạy dùng cùng lục giác cố định với mặt hướng +X. |
| Mộc | Gai/Dây/Bụi mờ trong các ảnh F5; Rừng bản ảnh có tán nón. | Đầu hạt có sống cạnh, vỏ tách ở va thật, dây có vòng quấn khi đã trói, Bụi có gai gập thấp. Giữ cây voxel và icon Rừng từ lượt trước. |
| Lôi | Ultimate +2/+6 dựng lồng nhiều dây đều; 1P khó thấy đường rơi. | Nét sét chính bất đối xứng, chia nhánh, bám đầu child thật; nhánh tỏa thấp và mảnh pixel gốc chỉ ở IMPACT chính. Giữ âm/particle tới từ các sự kiện có thật. |
| Băng | Tường quá đều, tinh thể đơn giản; lớp trụ cũ chặn 1P. | Tinh thể/tường có cạnh vát vừa ô đã dựng; Bão Băng nhấn xoáy; tăng nét băng đóng ở nhịp đầu, giữ pha nứt/vỡ nhịp hai của lượt trước. |
| Kim | Các chiêu thường khó đọc; Colossus có lúc che hầu hết màn hình. | Phi kiếm có ngạnh, lực từ rõ hướng, bão kiếm theo nhịp con. Khiên Colossus là các phiến giáp lắp lệch nhịp quanh người được cấp khiên; góc rộng còn chỗ nhìn mục tiêu. |
| Độc | Mảng chữ nhật xanh như polygon thử, Tia/Khói nhỏ. | Giữ và kiểm lại bản mây bào tử + giọt nhỏ + bắn tóe đúng va đã sửa ở lượt trước; không thêm billboard chung hoặc pha va giả. |
| Quang | Kim tự tháp/khung sáng của Phán Quyết che chi tiết và lẫn hiệu ứng khác. | Mảng ánh sáng/viền tấm theo đúng pha, bỏ một lớp atlas chung làm mái lớn. |
| Ám | Nhật thực như các vòng đồng tâm xếp nổi, nền tối làm Ám Nhẫn khó đọc. | Viền vát và mảng đen có khe sáng; nét chém và bóng phân lớp có hướng. |
| Âm Thanh | Vòng và cột cyan phủ tâm ở +6/+10. | Nhịp sóng cục bộ và khoảng hở, không cần các thanh dựng của atlas chung. |
| Huyết | Dây đỏ rõ, hình rồng cũ loang thành gai hồng. | Cải thiện nét Huyết Nhận và mặt Biển Máu. Giữ đường nối mục tiêu thật và lưới rồng voxel đã sửa. |
| Trọng Lực | Đường kéo dài, thiếu trọng lượng ở tâm. | Nấc áp lực, đá nhấc/rơi và đường hướng tâm khác nhịp, bỏ vòng atlas Ultimate chồng. |
| Không Gian | Khung hoán đổi đọc được; khung Xé Toạc xanh quá lớn. | Tách hai đầu hoán đổi đã xác nhận, cạnh rách/vách cổng có mặt nghiêng; bỏ tấm phát sáng chung. |
| Thời Gian | Đồng hồ cát rõ; tên/dấu trễ bị lẫn ở các khung xa. | Mũi tên đồng, nhịp bánh thoát và dấu treo khác hình, vẫn chờ đúng xung server. |
| Hỗn Mang | Đa giác hồng giống vòng phép khác màu. | Hình obsidian nứt, mảnh bẫy khép và các mảng cuối co lại; bỏ vòng atlas chung. |

**Âm/Dương:** không có ảnh trong tập này. Bộ thử vẫn tách khỏi 17 hệ;
giữ rìa Tàng Nguyệt và hướng ngang đã khóa ở bản cũ. Không diễn giải
thiếu ảnh là thiếu chiêu hoặc tự đổi art của tám chiêu khi chưa có ảnh
đối chiếu.

## Phạm vi và nghiệm thu

Chỉ đổi phần vẽ, asset và hình báo ngắm; không đổi Mana, cooldown,
sát thương, công thức mục tiêu, nhịp xử lý hay đường truyền trạng thái.
Nét bổ sung ngắn, bớt mặt lớn chồng từ atlas. Không thay âm thanh hiện
có. PNG gốc của Lôi là một mảnh vỡ nhỏ tại điểm chạm xác nhận.

Kiểm Java 21 và mô phỏng hình học cục bộ đối với các nhóm đã sửa; vertex,
vùng LOD và clip không thay cho build Fabric hay client thật. Chưa đo FPS,
âm thanh, đồng bộ nhiều người hay nghiệm thu hình sau sửa.
Gợi ý đo lại với cùng world, SHA, góc 1P/F5 và chiêu tương ứng: Thổ trên
sàn phẳng và gờ đá, Phong ở rìa 6 mặt và xoay camera khi ngắm, Lôi có
trần chặn hoặc không va, Kim sát và xa camera, Băng ở nhịp vỡ muộn. Sau
đó quay các chiêu ít nét ở F5 để loại bỏ lệch mốc +6 thay vì kéo dài giả.
