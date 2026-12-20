# Rà soát VFX, asset và UI · 21/12/2026

## Nguồn và giới hạn

- Đã xem toàn bộ [244 ảnh](https://github.com/vnprao2002/ARCANA-WORLD/tree/a12a67d87ab3f59c3a5f8ef8f870f13f3e90183a/Anh-test-Arcana-World-20261221-025937)
  qua 13 bảng ảnh, phóng riêng các khung HUD/Ma pháp thư, Mộc, Băng, Kim
  và Huyết. Bộ ảnh có 7 ảnh UI, 216 ảnh phép thuộc 17 hệ và 21 ảnh thử
  khi công cụ không khóa được mục tiêu. Không cộng nhóm 21 ảnh đó vào số
  chiêu thiếu VFX: chúng là ca ngắm bị từ chối, không phải hit thành công.
- Mục lục ảnh ghi bản chạy `eb5f9bb`. Tại thời điểm rà chưa tìm thấy
  commit hay `codex/arcana-spell-art` trên GitHub. Đối chiếu mã và asset
  trên `main` `752680f`, không coi hai bản là một.
- Catalog trên `main` khớp **17 hệ / 68 program / 85 icon chuẩn** (68
  chiêu + 17 nội tại); **81 sự kiện âm thanh** có tệp OGG art resource
  tương ứng. Đây là kiểm tra ID và đường dẫn, không chứng minh hoạt ảnh
  đẹp, phép chạy, file có tiếng hay cue được phát trong game. Âm/Dương
  là bộ thử riêng, không có trong bộ 244 ảnh.
- Ảnh tĩnh đủ để nhận xét dáng và bố cục, không đủ để kết luận FPS, khung
  thời gian trúng, tiếng, hành vi bấm lại hay multiplayer. Ảnh nhiều phép
  thường chỉ có +6 tick ở F5; thiếu nét trong khung đó không đồng nghĩa
  không có VFX. Ảnh Ultimate thường kết thúc ở +30, không xác nhận nhịp
  Băng +40 hay xung Thời Gian cuối.

## VFX đã xem theo hệ

| Hệ | Thấy trong bộ ảnh | Quyết định mỹ thuật |
| --- | --- | --- |
| Hỏa | Thiên thạch rõ vật thể lúc rơi rồi tàn; Hỏa Xà rõ ở 1P nhưng khung khác còn ít dấu. | Giữ khối thiên thạch; thêm dư mảnh than đúng nhịp va, không thêm vòng. Tăng khả năng đọc vệt Hỏa Xà từ F5. |
| Thủy | Sóng Ultimate rộng, có mép và thể tích rõ; Tiễn/Ngục dễ lẫn trên mục tiêu xa. | Giữ silhouette của Ultimate; phân biệt ba vệt tia hẹp, bọt va và khóa mục tiêu. |
| Thổ | Tường đọc được; Ultimate mọc thành khối đều và biến mất, đất thiếu phản ứng. | Xem nứt thấp lan theo nhịp thực, sau đó mảnh bất đối xứng; không đổi block va chạm. |
| Phong | Ultimate là nhiều dải gió ngang và hình viền; lướt/chém nhỏ ở F5. | Phân biệt lưỡi gió ngang, vệt lướt bám đường đi thật và gió bao thân. |
| Mộc | Ba chiêu thường khó thấy ở mốc +6. Rừng có ba tầng nón giống nhau trong bộ ảnh. | Đợt này: thân rẽ, tán voxel lệch tầng, giảm che camera, icon rừng mới. Sau đó làm gai/dây có nét riêng ở F5. |
| Lôi | Vòng sét Ultimate rõ đối xứng nhưng đường nhánh khá đều; đòn nhỏ rõ hơn ở 1P. | Nhấn một tia chính và vài nhánh tới đúng điểm rơi; không thêm cột đứng báo trúng giả. |
| Băng | Tường là một dải rõ. Cột Ultimate cắt khung 1P; ảnh bấm lần hai không chứng minh xung. | Đợt này: bỏ cột phủ, rìa không co, vảy vỡ nhỏ theo nhịp thứ hai. |
| Kim | Phi Kiếm nhỏ ở xa; lớp sáng Colossus phủ gần hết khung ở ảnh 1P đầu. | Đợt này: bỏ billboard thanh sáng chung. Tiếp theo là mảng giáp vai/ngực bám đúng lớp khiên. |
| Độc | Mưa có mái mảnh xanh lớn ở 1P; Axit/Khói yếu ở mẫu F5. | Giữ mốc vùng, giảm mảng treo, tách giọt chạm đất và bọt axit khỏi dấu nhiễm trên mục tiêu. |
| Quang | Cột vàng phân biệt được và có cao trào; các chiêu thường mờ hơn. | Giữ bố cục Phán Quyết; dùng xung hồi/giải trạng thái gắn đúng mục tiêu thay vì phủ sáng toàn màn. |
| Ám | Nhật thực có lõi tối dễ nhận; quầng còn phẳng, nhát dao nhỏ. | Làm khuyết trăng và lớp bóng theo hướng, giữ bóng đen có chiều sâu trên nền tối. |
| Âm Thanh | Vòng lớn/cột nền dễ thấy nhưng dễ lẫn thể loại với phép khác. | Thay cảm giác cột sáng bằng nhịp sóng có khoảng trống; dây/cộng hưởng bám mục tiêu thực. |
| Huyết | Dây nối rõ trên cả ba ảnh 1P; Ultimate chủ yếu là mảng/gai hồng. | Đợt này: đầu, mắt, hàm, sừng và đuôi rồng voxel theo đường thật; giữ dây hiện có. |
| Trọng Lực | Có vệt hút dài, nhưng điểm tụ khó nhìn trên nền tối. | Dùng lõi tối và hướng chuyển động về một tâm, không làm vùng lớn hơn hitbox. |
| Không Gian | Outline xanh tổ chức rõ vùng nhưng giống cổng hình học trống. | Dùng cạnh nứt có độ dày và mảnh lệch phía trong; không dựng đầu/đích khi dịch chuyển thất bại. |
| Thời Gian | Đồng hồ cát dễ nhận nhưng ba chiêu thường gần như lẫn nhau ở mẫu +6. | Tách dấu đánh dấu, vòng chậm và khắc giờ ở xung đã xác nhận; không tự thêm nút bấm lại. |
| Hỗn Mang | Đa giác hồng phân biệt màu, pha kết thúc hơi giống vòng phép chung. | Tách mảnh khuôn vỡ và tái hợp theo pha thật, giữ màu chỉ là lớp phụ. |

## UI đã xem và đối chiếu nguồn

| Màn hình | Ưu tiên |
| --- | --- |
| Nhân vật | Bớt khoảng trống; tách hình/ô trang bị, tu luyện, chỉ số server. Dùng dấu rõ cho ô trống, không thêm chân dung vào HUD. |
| Kỹ năng/Mastery | Đợt này: số sát thương gốc/giây và nhịp trễ rõ ở sổ rộng và hẹp. Còn thiếu bố cục Mastery và mô tả điều kiện/từng pha đầy đủ. |
| Ma pháp thư | Khung sẫm và viền vàng hợp tông; bố cục như danh sách. Định hướng sách hai trang với huy hiệu, minh họa và tab. Giữ khả năng cuộn ở màn nhỏ. |
| Dịch vụ | Ô trống vì dịch vụ chưa có trong backend. Có thể trình bày rõ tình trạng, không vẽ nút giao dịch giả hoặc cấp quyền bằng GUI. |
| Đột phá | Nêu cảnh giới hiện có/tiếp, thiếu nguyên liệu hay chưa có dữ liệu, và phần thưởng đúng ở mốc đã triển khai. Không làm mốc chưa nối trông như mở được. |
| HUD | Giữ vanilla; đối chiếu ảnh có thanh Arcana và ảnh chỉ có vanilla. Code có chế độ ẩn khi nhàn, nên ảnh HUD thiếu một hàng không đủ chẩn đoán lỗi. Tăng độ rõ phím/cooldown trước khi tăng kích thước. |
| Ngắm | Màu và thông báo khác nhau giữa hợp lệ/hết tầm/bị chặn. Kiểm trên nền tối/sáng, sát vật cản. Reset khi hủy; dấu ngắm không phải xác nhận đã trúng. |

## Đã sửa trên nhánh review

- [HUD sổ kỹ năng](SKILL_DAMAGE_READOUT.md): Vòng Xoáy Hỏa Tụ hiển thị
  sát thương gốc theo giây, không lấy `damage: 0` thay cho `dps: 4`.
  Tooltip tách riêng một số nhịp trễ đã xác minh. Đây là số dự kiến,
  không phải HP mất sau mọi kháng, giáp hoặc điều kiện tác động.
- [Huyết Long](../vfx/BLOOD_CRIMSON_DRAGON_PRESENTATION.md), Mộc và Băng:
  sửa renderer Java đang dùng, không sửa server combat, registry, hitbox,
  thời lượng, lịch âm thanh hay gói mạng. Bỏ lớp hình khối Mộc/Băng và
  billboard Kim/Huyết bị chồng lên dáng riêng. Đường biên cảnh báo Mộc/Băng
  vẫn do renderer của hệ vẽ. Icon Mộc 32×32 có dữ liệu nguồn và script xuất.
- Giữ tám chiêu Âm/Dương ở fixture và không tự giả thiết chiêu có lần kích
  hoạt thứ hai vì tên ảnh. Chưa đổi toàn bộ giao diện hay các hiệu ứng còn lại.

## Nghiệm thu tiếp

Dùng world mới, xác nhận đúng SHA và chạy `product`. So lại 1P/F5 ở
cùng vị trí: Huyết Long nhìn ra hướng đầu/đuôi; Mộc không còn hai lớp cây;
Băng riêng +0/+40, cả trước/sau xung; Kim ở sát người không bị một mảng trắng
full màn; mở sổ rộng/hẹp để đối chiếu Fire, Ice, Gravity, Chrono bằng cả hai
locale. Thử nền tối/sáng, Low/High, mục tiêu hợp lệ và caster hụt. Thu clip
thay vì ảnh đơn khi cần kết luận thời điểm, âm thanh và frame time.

Đã kiểm tệp/ID, PNG, cú pháp Java 21 và logic hiển thị thuần Java.
Chưa build Fabric đầy đủ hoặc mở Minecraft trên bản sửa.

## Đợt sửa tiếp theo: đọc màn hình và báo ngắm

- Nhân vật ở cửa sổ rộng có ba khu vực: mô hình và sáu ô trang bị,
  cảnh giới/hệ/Mana/EXP từ snapshot, và ba thuộc tính vanilla (giáp,
  sức đánh, tốc độ đánh). Chỉ đọc, không phải chỉ số sát thương sau giáp
  hoặc màn hình di chuyển vật phẩm. Ô trống có hình gợi đúng loại trang bị.
  Cửa sổ hẹp giữ bố cục cuộn, không dồn chữ vào ba cột.
- Pháp điển ở cửa sổ rộng mở hai trang: bên trái chọn thẳng 17 hệ,
  bên phải mở nội tại và bốn chiêu. Ở cửa sổ hẹp, nút tên hệ có dấu
  mục lục; chọn chương bằng lưới phân trang. Giữ dữ liệu danh mục chỉ xem;
  không tự mở khóa, trang bị hay thay số liệu đang dùng trên server.
- Khi đang ngắm, ưu tiên đặt chữ cạnh thanh kỹ năng thay vì đè mục tiêu.
  Dự phòng dùng dải an toàn khi bị chat hoặc sidebar chiếm chỗ. Viền đất
  thêm nét tối mảnh và dấu chéo khi điểm bị từ chối; vùng hợp lệ và
  điểm bị giới hạn tầm có màu riêng. Không đổi luật ngắm, LOS hay hitbox.

**Ca kiểm:** mở Nhân vật và Pháp điển ở hai GUI Scale, cửa sổ hẹp, với
tên trang bị và chữ Việt dài. Chọn thẳng hệ đầu/cuối, Tab vào từng nút,
mở mục lục rồi thoát, cuộn đến Ultimate. So EXP/Mana với dữ liệu sẵn có,
tháo rồi đeo giáp để đối chiếu số vanilla. Giữ/thả/hủy ngắm trên tuyết
và đá tối, có chat/sidebar, có vật cản và điểm đặt hết tầm; vị trí HUD
phải giữ tâm ngắm và hotbar vanilla không bị chồng. Các ca này vẫn cần
chạy trên client Minecraft.

### Dịch vụ đột phá, Độc và vòng đời cast

- **Đột phá:** hiển thị bậc hiện tại → bậc kế tiếp, EXP thiếu, vật phẩm
  đang có/cần có. Phân biệt bậc tối đa với bậc chưa mở trong pilot, và
  chỉ nêu đường qua Quan Đăng Ký cho Linh Hải nếu snapshot cho phép.
  Không đổi lệnh hoặc điều kiện đột phá; không mở tab mua/bán thật.
- **Độc:** Mưa Axit bỏ bảng xanh lớn; mây bào tử và vệt giọt nằm trong
  kích thước vùng truyền từ server. Vệt bắn tóe chỉ dùng điểm va đã xác
  nhận. Tia Axit có đầu giọt rõ hơn; Màn Khói là dải thấp có khoảng
  hở, giữ vùng cảnh báo. Không tăng sát thương, tầm hay thời lượng.
- **Lỗi lưu giữa lúc niệm:** dọn lượt cast chưa phát, gửi kết thúc dấu
  phép đã báo và phản hồi lỗi lưu; chuỗi ngừng phát thêm nhịp. Không tự
  hoàn Mana/xóa hồi chiêu khi bản lưu chưa xác minh. Cần test trong world
  bỏ đi với lỗi ghi thử có kiểm soát ở nhịp niệm và giữa chuỗi, kiểm cả
  người quan sát đã rời phạm vi hiển thị và fixture Âm/Dương.
- **Bộ chụp thử:** mỗi cảnh phép tạo lại mục tiêu ở vị trí chuẩn để
  tránh zombie bị kéo/hất từ cảnh trước. Log ảnh ghi phản hồi cast vừa
  quan sát hoặc chưa có phản hồi mới; phản hồi chấp nhận không phải
  bằng chứng đã trúng. Chụp lại 7 ca ngắm từng bị từ chối (Tia Chớp,
  Lây Nhiễm, Mưa Axit, Phán Quyết, Ám Nhẫn, Cộng Hưởng, Huyết Chú) ở
  cả trường hợp có mục tiêu/hợp lệ lẫn bị chắn. So log server trước khi
  gắn nhãn lỗi aim hoặc lỗi renderer.
