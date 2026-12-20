# Kiểm tra nhóm đào quặng, chế tạo và đốt nhang

Bộ test server không GUI dành riêng cho Minecraft 1.21.1, Java 21,
Fabric Loom 1.7.4 và mô-đun Fabric GameTest đi cùng API 0.116.17.
Không đóng gói bộ test vào JAR mod và không tải vào client thường.
Không dùng chung world thử, hồ sơ người chơi hay thư mục của server thường.

Từ gốc repo, khi `JAVA_HOME` đã là JDK 21:

```powershell
.\product\gradlew.bat "-Dorg.gradle.java.home=$env:JAVA_HOME" -p product -ParcanaSurvivalGameTest runSurvivalGameTest
```

```sh
sh ./product/gradlew "-Dorg.gradle.java.home=$JAVA_HOME" -p product -ParcanaSurvivalGameTest runSurvivalGameTest
```

| Ca | Hành vi kiểm tra |
| --- | --- |
| Đào quặng | Đặt sẵn Thủy Tinh và Mộc Tinh (đá thường và đá phiến sâu), gọi đường phá block của server ở Survival. Cuốc đá phá được nhưng không thu khoáng; cuốc sắt thu đúng một nguyên liệu tương ứng. |
| Craft | Recipe manager của thế giới phải khớp đúng công thức bồ đoàn và nhang từ lưới nguyên liệu thật; mỗi công thức trả đúng một sản phẩm. |
| Nhang | Bật lửa qua tương tác block, kiểm cờ cháy và mốc cháy 6.000 tick. Sau đó đặt riêng nén thử gần hết hạn qua NBT và xác nhận server tiêu nén, không rơi lại item. |

Log và world do GameTest tạo ở `product/build/gametest-survival/`. Kiểm
`junit.xml`: phải có ba ca thực thi và đều đạt. File báo cáo cũ bị xóa trước
mỗi lần; thoát thành công mà không có XML hợp lệ **không** tính là đạt.

**Trạng thái bản này:** ba ca đã biên dịch với Java 21 và API đúng phiên bản.
Máy cloud chưa chạy được server do Loom bị chặn socket khi khởi tạo. Chưa có
báo cáo runtime. Bộ này không đánh giá mật độ mạch, spawn Nhện Gai tự nhiên,
thức tỉnh/đột phá cả vòng, VFX, âm thanh hoặc multiplayer. Xem
[vòng survival](../magic/CULTIVATION_PLAYTEST.md) và
[cấu hình Fabric GameTest 1.21.1](https://github.com/FabricMC/fabric-api/blob/83c07162d88a703d15c8dae50cbbc12f4e9e63c3/fabric-gametest-api-v1/src/main/java/net/fabricmc/fabric/api/gametest/v1/package-info.java).

## Chạy một lần trên runner riêng khi máy local không chạy Loom

[Mẫu workflow bất hoạt](ci/native-gametest.yml.example) không tự chạy.
Trước khi dùng, kiểm tra Actions được phép chạy và repo riêng tư còn
hạn mức runner phù hợp. Tạo nhánh `codex/qa-native-230c7e7` từ commit
`230c7e7`, sau đó đưa **chỉ** mẫu đó vào
`.github/workflows/native-gametest.yml` trong một commit trên nhánh QA.
Không cần gộp `main`, không thay cài đặt Actions và không dùng world cá nhân.
Tên nhánh, commit gốc và đường dẫn file được kiểm tại runner; với bản khác
đổi cả tên nhánh lẫn SHA trước khi chạy. Workflow chỉ chạy khi push file
workflow lên đúng nhánh QA, không lên lịch, không phát hành mod.

Nếu chạy được, tải báo cáo kiểm thử và log gắn với SHA; chỉ công nhận ca
native khi bước GameTest trả thành công và có đúng ba dòng test đạt trong
XML. Nhánh QA này không kiểm hình ảnh, spawn tự nhiên, multiplayer hay
nhánh Magitech. Hiện mẫu chưa chạy trên GitHub; không có kết quả CI.
