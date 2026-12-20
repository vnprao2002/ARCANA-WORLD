# Kiểm tra HUD và hiệu ứng theo phong cách Minecraft

Baseline: `4a3963f`. Đối chiếu sáu contact sheet của bản chạy trên máy Owner: bảng Magitech lớn xuất hiện trong cảnh gameplay, thanh niệm lệch sang phải, preview bao quanh mục tiêu như một khung xanh, và các lớp vòng/cột phụ chồng lên hình dạng riêng của nhiều Ultimate.

## Các thay đổi

- HUD dùng một hàng nhỏ ở sát hotbar, ưu tiên bên trái khi đủ chỗ. Vẫn có bốn ô kỹ năng, một ô nội tại và thanh Mana. Nếu chat đang hiện, có sidebar hoặc GUI scale quá lớn, hàng sẽ đổi chỗ; vùng vanilla và tâm ngắm luôn được ưu tiên. Không vẽ lại hotbar, XP, tim, giáp hay thanh đói. Thanh cast chỉ hiện khi niệm; kích thước quá chật vẫn có tiến độ trên ô đang cast.
- Sổ kỹ năng rộng phân trang hệ thay vì cho hàng tab chạy ra ngoài khung. Bản hẹp có đủ năm hàng kể cả nội tại; cuộn hoặc Page Up/Down để xem. Ở độ cao thấp, phần mô tả chuyển xuống tooltip thay vì xếp hai dòng quá sát.
- Giữ phím của phép có chế độ ngắm để thấy đường biên đứt trên mặt phẳng, thả để gửi aim như trước, X để hủy nếu giữ phím mặc định. Dấu này chỉ là ước lượng, không phải đồ họa hitbox hay kiểm tra hợp lệ phía server.
- Bỏ lớp dùng chung tự đắp thêm vòng/cột/ribbon vào các hình dạng đã do từng hệ render. Giữ geometry/warning và âm thanh theo sự kiện xác nhận. Hỏa có nét chém ngắn theo hướng đánh, xoáy có mốc viền thưa, và thiên thạch dùng khối đá pixel cùng tro/lửa Minecraft. Hai texture 16×16 được tạo bằng `product/tools/author_native_vfx.py`. Không đổi hitbox, sát thương, hồi chiêu, Mana, thời gian cast hay dữ liệu lưu.

## Kiểm tra trong game

Chạy `.\product\tools\run_client.ps1 -AudioBackend default` từ gốc repo. Để đối chiếu với các ảnh dev cũ, có thể chạy `.\gradlew.bat runClient -ParcanaInterfaceStudy` hoặc `.\gradlew.bat runClient -ParcanaMotionStudy` từ `product/`. Các chế độ chụp tạo world test riêng, không mở save đang chơi; chúng không thay bài test thao tác phím thật.

1. Chụp HUD ở GUI scale chuẩn và cao, có đồ tay phụ, tin nhắn chat, hiệu ứng hoặc boss bar. So sánh có/không chiến đấu, F1/F3, mở rương. Kiểm tra màn hẹp vẫn thấy nút Done, đọc được đầy đủ năm hàng bằng cuộn.
2. Giữ ngắm rồi thả hoặc hủy Hỏa Thiên Thạch; kiểm tra dấu ngắm mất đúng lúc, không trừ Mana khi hủy. Thử vùng chữ nhật của Lôi để kiểm tra chiều dài/rộng, thử gần tường và dưới vật cản.
3. Ở góc nhìn thứ nhất và thứ ba, so Hỏa chém/xoáy/thiên thạch và Ultimate Hỗn Mang, Mộc, Độc, Âm Thanh. Ở mức hạt Minimal, biên vùng nguy hiểm và hình dạng quan trọng vẫn cần đọc được. Thử tắt rung/chớp. Chụp riêng windup, release và impact; một contact sheet không đủ để xác nhận animation, hiệu năng hay đồng bộ multiplayer.

Kiểm chứng trên cloud là biên dịch Java và unit test, không phải nghiệm thu framebuffer trong Minecraft.

## Nhịp phép bổ sung

Ở Controls, gán ô 4 trước khi thử các Ultimate; mặc định R là ô 2, các
ô còn lại có thể chưa có phím. Đổi mức VFX và giảm lóe/rung ở Sổ kỹ năng
rộng trước khi tăng GUI scale nếu giao diện tự chuyển sang bản nhỏ.

- Khi giữ để ngắm chỉ có viền vùng tác động; nhả để server chấp nhận thì
  mới có dấu sáng nhỏ phía tay khi sự kiện niệm có hướng. Nhấn X phải thoát
  ngắm mà không hiện dấu niệm. So sánh tay không và cầm vật phẩm ở 1P/F5.
- **Thủy:** Leviathan xoáy bằng các mép sóng pixel trong vùng thật. **Băng:**
  vỡ mảnh ở nhịp hai Tuyệt Đối Độ, không hiện sớm trong lúc đóng băng.
  **Lôi:** Thiên Lôi có nét điện góc cạnh lúc rơi/va, không thêm cột sáng
  cố định. Không thay vùng trúng hay lịch sát thương.
- Đặt hai mục tiêu sát rìa trong/ngoài. Thử Low và High của Arcana với
  cùng vanilla Particles và FPS ổn định. Những lớp bổ sung có giới hạn riêng;
  Low không phải là công tắc của toàn bộ hình học cách điệu trong mod.
- **Ám:** khi Phục Kích đang hồi nhưng đổi thế sẵn, HUD vẫn hiện phím đổi.
  Sổ rộng và bản nhỏ đọc hai thời gian riêng. **Âm Thanh** chỉ có hồi Dội Âm.

### Ảnh nhịp vỡ băng

Motion Study giữ riêng cảnh Ultimate Băng thêm thời gian. Khi client nhận
sự kiện vỡ băng thứ hai và bộ VFX nhận hiệu ứng này, công cụ đợi hai khung
hình thế giới rồi lưu `magitech-ice-4-shatter.png`. Bản chụp thường lưu
`presentation-ice-4-shatter.png`. Lịch chiêu không đổi: nhịp vỡ cách lúc
phát phép 40 tick. Nếu hết cảnh mà chưa chụp, xem cảnh báo trong log; ảnh
`followthrough` ở +30 tick không dùng để kết luận nhịp vỡ bị lỗi.

Công cụ chụp tắt âm thanh, dùng F5 và gửi lệnh cast trực tiếp. Khi nghiệm
thu, dùng phím thật trên client thường với âm thanh bật: so hai nhịp đóng
băng/vỡ ở góc nhìn thứ nhất và F5. Công cụ chụp không kiểm tra Âm/Dương.

### Phụ đề âm thanh của Ultimate Băng

Bật phụ đề trong tùy chọn Minecraft, mở client thường với
`-AudioBackend default` và giữ âm lượng người chơi đủ nghe. Đối chiếu
hai nhịp ở 1P/F5: **Băng siết chặt** lúc chiêu phát hiệu ứng đóng băng,
**Băng vỡ vụn** ở nhịp vỡ sau 40 tick. Không có phụ đề mới trong lúc
giữ ngắm hoặc niệm. Thử cả `vi_vn` và `en_us`, ở GUI scale chuẩn
và cao, rồi tắt phụ đề để xác nhận không hiện dòng mới. Hai dòng có
thể cùng hiện một lúc vì dùng thời gian hiển thị của Minecraft.

Đây là [phụ đề âm thanh vanilla](https://docs.fabricmc.net/1.21.1/develop/sounds/custom#loading-the-audio-file)
của hai sự kiện đang có, không thêm lớp HUD, không đổi âm lượng, tệp OGG
hay lịch phát. Chế độ âm thanh null và ảnh chụp tự động không dùng để kết
luận có phụ đề hoặc âm thanh thật.

### Minimap khi di chuyển

Minimap ở HUD và trang Thế Giới chỉ đổi sang ảnh mới khi lấy đủ 24×24 ô
(vẫn tối đa 96 cột mỗi tick). Trong lúc đó giữ ảnh cũ và tọa độ gốc cũ
cùng nhau, nên dấu người chơi di chuyển trên đúng ảnh thay vì nhảy theo
một ảnh chưa vẽ đủ. Ô chưa tải vẫn tối; đổi dimension hoặc vào world
khác xóa ảnh cũ ngay. Không đổi kích thước, vị trí hay nút tắt minimap.

Chạy qua nhiều mốc 3 block, rồi đứng lại để bản đồ cập nhật. Kiểm cả HUD
và trang Thế Giới: không trống thành từng dải ở vùng địa hình đã tải, dấu
người chơi không lệch khỏi ảnh. Thử tắt/bật minimap, đi ra cạnh vùng chunk
đã tải và qua cổng Nether trong world thử. Trong world mới có thể trống
ngắn lúc chưa lấy đủ ô; không được thấy ảnh dimension trước.
