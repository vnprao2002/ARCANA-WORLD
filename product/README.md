# ARCANA WORLD: chạy và phát triển bản product

Đây là project Fabric dùng để thử bộ phép, HUD và giao diện mới. Project ở gốc repository là runtime cũ. Dùng các lệnh với `-p product` hoặc chạy từ chính thư mục này.

## Yêu cầu

| Thành phần | Phiên bản build hiện tại |
| --- | --- |
| Minecraft Java Edition | 1.21.1 |
| Java | JDK 21 |
| Fabric Loader | 0.16.5 khi build; metadata mod yêu cầu từ 0.16.5 |
| Fabric API | 0.116.17+1.21.1 khi build |
| Gradle | 8.10.2 qua wrapper của project |

Lần chạy đầu cần tải các phụ thuộc của Minecraft, Fabric và Gradle.

## Chạy client

Từ thư mục gốc của repository, trên Windows:

```powershell
.\product\tools\run_client.ps1 -AudioBackend default
```

Launcher kiểm soát âm thanh riêng của phiên Minecraft và khôi phục biến môi trường khi thoát. Dùng `-AudioBackend default` để nghe âm thanh hoặc `-AudioBackend null` để tắt tiếng (mặc định). Tuỳ chọn `-Probe` chạy phép kiểm tích hợp dành cho Hỏa, ép tắt tiếng và kiểm kết quả ở `product/build/runtime/client-integration.json`. Nó không thay cho test cả 17 hệ hoặc nghiệm thu hình ảnh.

### Xác nhận đang chạy đúng bản product

Bản ở gốc repo và product có thể cùng hiện tên mod và phiên bản `0.1.0`.
Trước một lượt chụp hoặc chơi thử, chạy từ gốc repo:

```powershell
git rev-parse --short HEAD
git status --short
```

Sau khi Minecraft đã mở bằng launcher product, kiểm tra log của **lượt vừa chạy**:

```powershell
Select-String -LiteralPath .\product\run-client\logs\latest.log -SimpleMatch 'ARCANA WORLD product bootstrap'
```

Ghi cùng bộ ảnh hoặc kết quả: mã commit, checkout có chỉnh sửa hay
không, chế độ chạy và cờ đã bật (`-ProgressionTest`, `-YinYangTest`, `-EquipmentTest` hoặc
không có cờ). Nếu dùng bản ZIP không có Git, ghi commit là chưa xác định.
Dòng bootstrap phân biệt runtime mới với runtime cũ, không tự xác nhận một
JAR cài sẵn được build từ commit đang checkout. Tên PNG và file báo cáo
cũng không chứa commit. Không cần gửi toàn bộ log hoặc đường dẫn máy.

### Nếu đường dẫn JDK không khớp

[`gradle.properties`](gradle.properties) đang trỏ tới một đường dẫn JDK trên Windows. Nếu máy bạn cài JDK ở chỗ khác, tạo hoặc chỉnh **`product/.gradle-user/gradle.properties`** và thêm dòng sau, thay giá trị bằng thư mục JDK 21 thật. Dùng dấu `/` cho đường dẫn Windows, không thêm dấu ngoặc kép trong tệp:

```properties
org.gradle.java.home=C:/duong-dan-den/jdk-21
```

Launcher dùng `product/.gradle-user/` làm thư mục Gradle cục bộ; tệp này được Git bỏ qua. Đặt `JAVA_HOME` về JDK 21 để wrapper khởi động đúng Java. Khi gọi wrapper trực tiếp, truyền đường dẫn JDK bằng `-Dorg.gradle.java.home` như dưới đây để ghi đè đường dẫn đã lưu trong repo.

## Build, unit test và server

Từ thư mục gốc trên Windows, với `JAVA_HOME` đã trỏ tới JDK 21:

```powershell
.\product\gradlew.bat "-Dorg.gradle.java.home=$env:JAVA_HOME" -p product test build
.\product\gradlew.bat "-Dorg.gradle.java.home=$env:JAVA_HOME" -p product runServer
```

Trên Linux/macOS, từ thư mục gốc:

```sh
sh ./product/gradlew "-Dorg.gradle.java.home=$JAVA_HOME" -p product test build
sh ./product/gradlew "-Dorg.gradle.java.home=$JAVA_HOME" -p product runClient
```

- JAR mod build ra ở `product/build/libs/` (`arcanaworld-0.1.0.jar` ở cấu hình hiện tại). Dùng bản không có hậu tố `-sources` cho thư mục `mods` của profile Minecraft 1.21.1 dùng Fabric, cùng Fabric API tương thích.
- Client Gradle dùng `product/run-client/`, server dùng `product/run-server/`. Dedicated server có bước EULA riêng của Minecraft; unit test không chứng minh là đã test server với hai client.

## Thử nhanh một hệ

1. Mở một world phát triển mới, dùng cheats hoặc quyền quản trị. Lệnh fixture chỉ có trong cấu hình phát triển, không tự cấp hệ cho người chơi bình thường.
2. Dùng `/arcana_fixture school fire` để mở bốn ô Hỏa, hoặc thay `fire` bằng ID hệ **không có** tiền tố `arcanaworld:`. Minecraft gợi ý các ID khi nhấn Tab.
3. Nhấn **J → Tu luyện → Sổ kỹ năng** để xem bộ chiêu. Gán các ô chưa có phím trong **Controls**; **R** mặc định là ô 2, **V** là phím nội tại/đổi thế.
4. Thử trúng, hụt, bị vật cản và ngắt niệm; quan sát Mana, hồi chiêu, hiệu ứng và âm thanh. Fixture tạo hồ sơ thử một hệ mới. Để kiểm tra giữ hồi chiêu/nấc nội tại khi đổi hệ hoặc relog, dùng cùng hồ sơ đã mở hai hệ và đổi bằng **G**, không chạy lại lệnh fixture.

**Tài liệu:** [Tổng quan repository](../README.md) · [Ma trận 68 chiêu](../docs/magic/ACTIVE_SKILL_PLAYTEST.md) · [Checklist 17 nội tại](../docs/magic/INNATE_PLAYTEST.md) · [GUI/HUD](../docs/ui/PRODUCT_INTERFACE.md).

### Bản thử nhắm chiêu và sinh tồn đầu game

Không mở save chính bằng nhánh thử, kể cả khi chạy không có cờ test.
Tách hai world chơi thử:

- **Thức tỉnh và tu luyện:** chạy `.\product\tools\run_client.ps1 -ProgressionTest -AudioBackend default` **trước khi tạo** world Survival địa hình thường, không cheat. Xem [vòng thử](../docs/magic/CULTIVATION_PLAYTEST.md).
- **Âm/Dương:** chạy `.\product\tools\run_client.ps1 -YinYangTest -AudioBackend default` rồi tạo world khác, bật lệnh và dùng `/arcana_fixture yin_yang`. Không dùng lại world tu luyện.

Nếu world đã có hồ sơ người chơi mà chưa bật chế độ tu luyện từ đầu, hãy
tạo world thử khác đúng cờ; không cần xóa save hoặc sửa file đánh dấu.

- [Đặt điểm, tầm chiêu và vùng tác động](../docs/magic/CAST_PLACEMENT_AND_FIELD_RULES.md)
- [Đối chiếu HUD / VFX trong Minecraft](../docs/ui/PRESENTATION_PLAYTEST.md)
- [Quặng và nguồn drop](../docs/progression/CULTIVATION_ACQUISITION.md) ·
  [Công thức và thử thiền có nhang](../docs/progression/CULTIVATION_CRAFTING.md)
- [Âm/Dương](../docs/gameplay/YIN_YANG_SUPPLEMENTAL_KIT.md) chạy bằng fixture riêng: `-YinYangTest` và `/arcana_fixture yin_yang` trong world thử mới; chưa đưa vào thức tỉnh survival.
- [Trang bị thử](../docs/equipment/EQUIPMENT_PLAYTEST.md): Pháp Khí Tập Trung và Trượng Xây Dựng. Trượng chỉ được đặt block trong chế độ `-EquipmentTest` khi chạy một mình ở Overworld, trừ khi server cài bộ kiểm tra quyền phù hợp. Hiện chưa có công thức kiếm hai món trong Survival.
- [Mở máy và rèn trang bị](../docs/equipment/INDUSTRIAL_BOOTSTRAP.md): đã có quặng Hỏa Tinh; logic giao nguyên liệu và tính phí rèn mới được kiểm riêng, chưa nối với NPC, tiền/phôi hay máy trong game.
- [GameTest server: đào quặng, craft, đốt nhang](../docs/progression/SURVIVAL_GAMETEST.md) là bộ kiểm tra opt-in, không chạy chung với client thường.
