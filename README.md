# ARCANA WORLD

**Mod RPG phép thuật cho Minecraft Java Edition 1.21.1**, chạy trên Fabric và Java 21. Chọn hệ đã thức tỉnh, tu luyện và sử dụng bộ bốn chiêu của hệ đó. Bản để chơi thử nằm trong [`product/`](product/README.md), trên nhánh `main`.

## Có gì trong bản thử

- **17 hệ phép, 68 chiêu chủ động và 17 nội tại.** Mỗi hệ có ba chiêu thường và một Ultimate. Nội tại có thể tự hoạt động, phản ứng theo điều kiện, tích điểm hoặc dùng phím riêng, tùy hệ.
- **Chiến đấu do máy chủ xử lý.** Có Mana, hồi chiêu, thời gian niệm và ngắt chiêu, tiến trình tu luyện, Mastery và tương tác nguyên tố. Các chiêu có VFX và âm thanh được thiết kế riêng theo kỹ năng.
- **Giao diện giữ bố cục Minecraft.** Tim, thanh đói, XP và hotbar 9 ô giữ nguyên. Mod thêm cụm bốn chiêu, Mana và thanh niệm chỉ hiện khi thi triển. Minimap và la bàn có thể bật/tắt.
- **Thức tỉnh và vòng tu luyện đầu game** có chế độ chơi thử. [Hướng dẫn](docs/magic/CULTIVATION_PLAYTEST.md) phân biệt các mốc đã có với phần chưa nối.
- **Trang bị và Magitech.** Có bản thử Pháp Khí Tập Trung, Trượng Xây Dựng và nguồn Hỏa Tinh. Chưa có vòng NPC → luyện phôi → rèn thành phẩm đầy đủ.
- **Bảng nhân vật, tu luyện, sổ kỹ năng và đối thoại NPC.** Một số màn hình như mua bán, nghề, tổ đội và máy móc mới để xem trước. Chúng không tự thực hiện giao dịch hoặc mở tính năng chưa nối với máy chủ.

## Chạy nhanh trên Windows

Cài **JDK 21** và mở PowerShell ở thư mục gốc của repository. Trong bản sao đã clone:

```powershell
git switch main
git pull --ff-only
.\product\tools\run_client.ps1 -AudioBackend default
```

- `-AudioBackend default` bật âm thanh bình thường để nghe tiếng thi triển và va chạm. Bỏ tham số nếu muốn mở game không tiếng; launcher mặc định dùng `null`.
- Nếu Gradle báo `org.gradle.java.home` không hợp lệ, [đặt lại đường dẫn JDK cục bộ](product/README.md#nếu-đường-dẫn-jdk-không-khớp).
- **Đừng chạy `gradlew.bat runClient` ở thư mục gốc** để thử bản mới. Lệnh đó mở project cũ, không phải bản `product/`. Dùng world thử mới; không mở world legacy để kiểm thử.

### Điều khiển trong game

| Phím | Hành động |
| --- | --- |
| **J** | Mở bảng nhân vật, Tu luyện, Sổ tay, Thế giới và Cài đặt. Mở sổ kỹ năng từ thẻ Tu luyện. |
| **Giữ G** | Mở vòng chọn hệ. Chọn một hệ đã thức tỉnh rồi thả phím hoặc bấm chuột. |
| **R** | Dùng chiêu ở ô 2 theo cài đặt mặc định. |
| **X** | Hủy ngắm phép khi đang giữ phím chiêu. Có thể đổi phím trong Controls. |
| **V** | Đổi thế với Kim, Ám và Trọng Lực; dùng Dội Âm với Âm Thanh. Các hệ khác không cần phím nội tại. |
| **E** | Mở túi đồ vanilla. |

Ô chiêu 1, 3, 4 và phím mở sổ riêng chưa có phím mặc định. Vào **Options → Controls → Key Binds → Arcana World skills** (Kỹ năng Arcana World) để gán hoặc sửa phím nếu bị trùng.

Với phép hỗ trợ ngắm, giữ phím chiêu để xem hướng/vùng dự kiến, chỉnh tâm ngắm rồi thả để thi triển. Server xác nhận tầm, đường nhìn và điểm đặt. Phép tự thân vẫn xoay quanh nhân vật. Ô viền riêng bên phải bốn chiêu cho biết trạng thái nội tại của hệ hiện tại.

## Build, test và tài liệu

- [Hướng dẫn `product/`](product/README.md): build JAR, cấu hình Gradle, chạy server và dùng lệnh thử trong world riêng.
- [Ma trận 68 chiêu chủ động](docs/magic/ACTIVE_SKILL_PLAYTEST.md) và [checklist 17 nội tại](docs/magic/INNATE_PLAYTEST.md): dùng để đối chiếu cơ chế và VFX trong game.
- [Bố cục và mức triển khai GUI/HUD](docs/ui/PRODUCT_INTERFACE.md): phân biệt màn hình chạy thật với bản xem trước.
- [Danh mục thiết kế File 03](docs/integrated_rework/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md): tra ID, slot và thông số chiêu gốc. Dùng checklist nội tại để xem hành vi mới nhất trên `main`, vì một số mô tả nội tại cũ trong File 03 đã được thay.
- [Kiến trúc và lộ trình](docs/DEVELOPMENT_ROADMAP.md) · [Hồ sơ Remake R2](docs/remake/REMAKE_MASTER_INDEX.md): tài liệu thiết kế và mốc lịch sử, không phải hướng dẫn chạy bản product hiện tại.

### Trạng thái kiểm thử

Bản cập nhật phép thuật tại [`3517027`](https://github.com/vnprao2002/ARCANA-WORLD/commit/35170272ade85fe7c80d2daece3b794095ae57cd) đã qua **78 unit test** trước khi merge. Điều đó không thay cho test chiến đấu, động tác và VFX ở góc nhìn thứ nhất/thứ ba, hoặc kiểm bằng hai client. Luồng **Phoenix** chưa nối vào bản product. **Âm/Dương** có bộ thử riêng gồm 4 Âm, 4 Dương và phím đổi dạng; chưa nằm trong vòng thức tỉnh Survival. Xem [cờ chạy và world thử riêng](product/README.md#bản-thử-nhắm-chiêu-và-sinh-tồn-đầu-game).

Khi báo lỗi, ghi commit đang chạy, ID hoặc tên hệ/chiêu, ô chiêu, chế độ chơi và các bước tái hiện. Nếu có thể, đính kèm đoạn log liên quan trong `product/run-client/logs/latest.log`.
