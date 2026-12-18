# Thức tỉnh và tu luyện: vòng survival thử đầu tiên

Đây là phạm vi đã được Owner duyệt riêng để test trên `product/`, chưa phải thiết kế vật phẩm hay kinh tế phát hành. Nhánh test không đổi cơ chế chiêu hay 68 ID cũ. Hãy dùng **world survival mới**, không bật cheat và không chạy `/arcana_fixture`.

## Chạy vòng thử

Trong PowerShell ở gốc project:

```powershell
.\product\tools\run_client.ps1 -ProgressionTest
```

Hoặc từ `product/`: `.\gradlew.bat runClient -ParcanaProgressionTest`. Khi thử server, truyền cùng property cho `runServer`, và vẫn tuân theo bước EULA gốc. Phiên sau phải giữ cờ test để tiếp tục thử trên cùng save. Cờ không tự bật trên bản chơi bình thường; nó cũng từ chối tự chuyển save có hồ sơ cũ sang chế độ thử. Nếu không thấy NPC cạnh spawn, kiểm log và thử ở spawn có nền đất an toàn.

1. Gặp **NPC đăng ký** gần spawn và bấm **Thức tỉnh**. Nhận từ 1 đến 5 hệ bậc 1, bắt đầu ở Linh Hải C1; không có đặc cách Hỏa. Bấm lại hoặc relog không bốc lại.
2. Hạ quái để tích **20 EXP Lõi** mỗi lần hợp lệ. Cast trúng quái gây mất máu để tích **20 EXP Nguyên tố**, tính tối đa một lần/cast. Không tính PvP, dummy, quái của buổi huấn luyện dev hoặc các tick DoT lặp lại. Mastery vẫn là thanh riêng.
3. Chuột phải lên **bồ đoàn gần NPC** để thiền, ở ngoài giao tranh. Mỗi 30 giây được 20 EXP Lõi trong 5 phút đầu, sau đó còn 10 EXP đến hết phút 10, rồi ngừng cộng EXP. Di chuyển, nhận hoặc gây sát thương, bấm cast, mở container, đổi chiều hoặc rời game sẽ ngắt. Bồ đoàn tăng hồi Mana ngoài giao tranh trong thời gian hợp lệ. Bản thử chưa có animation ngồi riêng hay combo nhang/Mastery.
4. Khi đủ **1.000 EXP Lõi**, dùng **Đột phá C2** ở NPC. NPC dùng đan Khai Mạch ngay tại chỗ cho lần C1→C2; không cấp item rời để tích kho. Nếu đã có đan trong túi chính, nút C2 ở Tu luyện cũng có thể tiêu đúng một viên.
5. Với hệ đang chọn đã đủ EXP Bậc 1, mở **J → Tu luyện → Đột phá → Nguyên tố**, dùng **1 mảnh thạch anh tím** trong túi chính để lên Bậc 2. Chuẩn một hệ là 800 EXP; bảng gánh nặng tạm dùng 1 / 1,5 / 2 / 2,5 / 3 cho 1–5 hệ. Đây là bảng test đề xuất trong quyết định, không chốt cân bằng phát hành.
6. Sau khi đạt **cả C2 lẫn Bậc 2**, ô 2 mới mở. Hãy thử hai thứ tự nâng khác nhau, thoát/vào lại và so sánh Mana, EXP, Mastery và lựa chọn hệ. Không dùng debug fixture để xác nhận ổn định save.

## Luật đã chốt và phần chưa chạy

- Bốc số hệ 1–5 theo 96,4% / 2% / 1% / 0,5% / 0,1%. Bốc tier T1–T4 theo 70% / 20% / 8% / 2%; chia đều trong tier rồi lấy mẫu theo trọng số còn lại, không lặp ID. Lần cấp hệ thực thi và lưu trên server.
- Vật phẩm thử và EXP thử không thay máy ly tâm hay tinh thạch thật. Ngoài C1→C2 và Bậc 1→2, các bước đột phá vẫn khóa. Thức tỉnh hệ bổ sung, tu luyện theo địa hình/chuyên biệt, nghi thức cao cấp, tiệm đan, nhang và bảo hiểm tử trận chưa chạy trong vòng này.
- EXP Lõi mới là trường cộng thêm, hồ sơ schema 221 trước đó đọc như 0 EXP Lõi. Tử trận trong mode thử trừ tiêu chuẩn 10% EXP Lõi đang tích và 5% EXP Nguyên tố đang tích, không hạ bậc hoặc mất Mastery. Không có bảo hiểm hoạt động trong mode thử.
- Với mảnh hoặc đan có trong túi, server ghi nhật ký trước khi tiêu; khi relog, đối chiếu biên nhận NBT rồi chốt bậc đúng một lần. Test lỗi IO/recovery bằng ca có kiểm soát. Unit test không là bằng chứng phục hồi crash trên Minecraft thật.

Tham chiếu: [File 02](../integrated_rework/02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md), [vật phẩm](../integrated_rework/05_MATERIALS_AND_ITEM_CATALOG.md), [thiết bị tu luyện](../integrated_rework/06_BLOCKS_AND_MAGITECH_MACHINES.md).
