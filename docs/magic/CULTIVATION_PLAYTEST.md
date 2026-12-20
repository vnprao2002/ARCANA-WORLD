# Thức tỉnh và tu luyện: vòng survival thử đầu tiên

Đây là phạm vi đã được Owner duyệt riêng để test trên `product/`, chưa phải thiết kế vật phẩm hay kinh tế phát hành. Nhánh test không đổi cơ chế chiêu hay 68 ID cũ. Hãy dùng **world survival mới**, không bật cheat và không chạy `/arcana_fixture`.

## Chạy vòng thử

Trong PowerShell ở gốc project:

```powershell
.\product\tools\run_client.ps1 -ProgressionTest
```

Hoặc từ `product/`: `.\gradlew.bat runClient -ParcanaProgressionTest`. Khi thử server, truyền cùng property cho `runServer`, và vẫn tuân theo bước EULA gốc. Phiên sau phải giữ cờ test để tiếp tục thử trên cùng save. Bật cờ **trước khi tạo world thử**. Nếu đã vào world bằng chế độ thường và có hồ sơ người chơi, lần bật tu luyện đầu tiên sẽ bị từ chối; tạo world thử khác thay vì sửa file đánh dấu. Không dùng lại world fixture Âm/Dương và không mở save chính trên bản thử dù đã tắt cờ. Nếu không thấy NPC cạnh spawn, kiểm log và thử ở spawn có nền đất an toàn.

1. Gặp **NPC đăng ký** gần spawn và bấm **Thức tỉnh**. Nhận từ 1 đến 5 hệ bậc 1, bắt đầu ở Linh Hải C1; không có đặc cách Hỏa. Bấm lại hoặc relog không bốc lại.
2. Hạ quái để tích **20 EXP Lõi** mỗi lần hợp lệ. Cast trúng quái gây mất máu để tích **20 EXP Nguyên tố**, tính tối đa một lần/cast. Không tính PvP, dummy, quái của buổi huấn luyện dev hoặc các tick DoT lặp lại. Mastery vẫn là thanh riêng.
3. Chuột phải lên **bồ đoàn gần NPC** để thiền, ở ngoài giao tranh. Mỗi 30 giây được 20 EXP Lõi trong 5 phút thiền tích lũy đầu, sau đó còn 10 EXP đến hết phút 10, rồi ngừng cộng EXP. Đứng dậy, đổi bồ đoàn, chết, đổi chiều hoặc đăng nhập lại không đặt lại mốc. Để hồi lượt, rời bồ đoàn rồi trực tiếp hạ một quái thù địch hợp lệ trong Survival. PvP, dummy, quái huấn luyện và DoT định kỳ không làm mới lượt. Hạ quái hợp lệ vẫn làm mới lượt ngay cả khi EXP Lõi đã đầy. Di chuyển, nhận hoặc gây sát thương, bấm cast, mở container, đổi chiều hoặc rời game sẽ ngắt. Bồ đoàn tăng hồi Mana ngoài giao tranh trong thời gian hợp lệ. Bản thử chưa có animation ngồi riêng hay combo nhang/Mastery. Nhang có thể tăng hiệu quả thiền theo [hướng dẫn craft](../progression/CULTIVATION_CRAFTING.md), không tăng Mastery.
4. Khi đủ **1.000 EXP Lõi**, dùng **Đột phá C2** ở NPC. NPC dùng đan Khai Mạch ngay tại chỗ cho lần C1→C2; không cấp item rời để tích kho. Nếu đã có đan trong túi chính, nút C2 ở Tu luyện cũng có thể tiêu đúng một viên.
5. Với hệ đang chọn đã đủ EXP Bậc 1, mở **J → Tu luyện → Đột phá → Nguyên tố**, dùng **1 mảnh thạch anh tím** trong túi chính để lên Bậc 2. Chuẩn một hệ là 800 EXP; bảng gánh nặng tạm dùng 1 / 1,5 / 2 / 2,5 / 3 cho 1–5 hệ. Đây là bảng test đề xuất trong quyết định, không chốt cân bằng phát hành.
6. Sau khi đạt **cả C2 lẫn Bậc 2**, ô 2 mới mở. Hãy thử hai thứ tự nâng khác nhau, thoát/vào lại và so sánh Mana, EXP, Mastery và lựa chọn hệ. Không dùng debug fixture để xác nhận ổn định save.

## Test NPC độc lập với worldgen

Không cần đợi biome, thành phố hay structure để thử chức năng NPC. Dùng một world test riêng có cheat hoặc tài khoản OP, đứng ở nơi muốn thử rồi chạy:

```mcfunction
/summon arcanaworld:arcana_npc ~ ~ ~
```

Đây là **NPC đăng ký** có thật trong nhánh này. Mở game với `-ProgressionTest`, ở Survival rồi chuột phải để thử Thức tỉnh và Đột phá C2. Lệnh chỉ đặt NPC, không cấp EXP, không bỏ qua điều kiện đột phá và không tạo bồ đoàn. Lộ trình survival không cheat ở trên vẫn dùng NPC cạnh spawn và là một bài kiểm tra riêng.

Khi triển khai nhóm NPC nhận/trả nhiệm vụ và nhóm NPC mua/bán hoặc cung cấp dịch vụ, mỗi vai trò có chức năng thật phải có lệnh triệu hồi dành cho OP để thử độc lập. Tài liệu bàn giao phải ghi đúng cú pháp đã có trong game. Lệnh test gọi cùng logic phía server như NPC đặt trong thế giới, không phát thưởng hoặc bỏ qua giá, tồn kho hay điều kiện nhiệm vụ. Hiện chưa có lệnh triệu hồi riêng cho vai trò quest hoặc buôn bán trong `product/`; triệu hồi NPC đăng ký không mở các chức năng đó.

Việc gắn vai trò vào từng vị trí, phe phái và cấp dịch vụ để đến lúc làm worldgen. Xem [File 01: khung nhiệm vụ](../integrated_rework/01_GAME_LORE_AND_WORLD_SETTING.md), [File 09: Trade / Quest / Service](../integrated_rework/09_PROFESSIONS_AND_SKILL_TREES.md) và [File 07: structure](../integrated_rework/07_STRUCTURES_AND_WORLDGEN.md).

## Luật đã chốt và phần chưa chạy

- Bốc số hệ 1–5 theo 96,4% / 2% / 1% / 0,5% / 0,1%. Bốc tier T1–T4 theo 70% / 20% / 8% / 2%; chia đều trong tier rồi lấy mẫu theo trọng số còn lại, không lặp ID. Lần cấp hệ thực thi và lưu trên server.
- Vật phẩm thử và EXP thử không thay máy ly tâm hay tinh thạch thật. Ngoài C1→C2 và Bậc 1→2, các bước đột phá vẫn khóa. Thức tỉnh hệ bổ sung, tu luyện theo địa hình/chuyên biệt, nghi thức cao cấp, tiệm đan và bảo hiểm tử trận chưa chạy trong vòng này.
- EXP Lõi mới là trường cộng thêm, hồ sơ schema 221 trước đó đọc như 0 EXP Lõi. Tử trận trong mode thử trừ tiêu chuẩn 10% EXP Lõi đang tích và 5% EXP Nguyên tố đang tích, không hạ bậc hoặc mất Mastery. Không có bảo hiểm hoạt động trong mode thử.
- Với mảnh hoặc đan có trong túi, server ghi nhật ký trước khi tiêu; khi relog, đối chiếu biên nhận NBT rồi chốt bậc đúng một lần. Test lỗi IO/recovery bằng ca có kiểm soát. Unit test không là bằng chứng phục hồi crash trên Minecraft thật.

Tham chiếu: [File 02](../integrated_rework/02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md), [vật phẩm](../integrated_rework/05_MATERIALS_AND_ITEM_CATALOG.md), [thiết bị tu luyện](../integrated_rework/06_BLOCKS_AND_MAGITECH_MACHINES.md).

- Hồ sơ mới C1/B1 chỉ có ô 1: **gán phím ô 1 trong vanilla Controls** trước khi thử, vì R là ô 2. Xác nhận một lần đánh giảm HP quái cho +20 Elemental EXP, và một lần giết hợp lệ cho +20 Core EXP. Chỉ sau đó tiếp tục thử vòng EXP. Dùng world địa hình thường có geode; đừng dùng world superflat của capture.
- Vòng đào quặng, craft bồ đoàn và thắp nhang: [thu thập](../progression/CULTIVATION_ACQUISITION.md) và [chế tạo](../progression/CULTIVATION_CRAFTING.md).


## Thử giới hạn thiền

- Thiền 4 phút 50 giây rồi đứng lên/đổi bồ đoàn: phải chỉ còn 10 giây ở mức đầy. Đến đủ 5 phút, các nhịp EXP sau chỉ còn +10; đủ 10 phút thì tổng tối đa trước trần tiến trình là 300 EXP Lõi và hồi Mana trở về nền, dù nhang còn cháy.
- Relog hoặc tắt/mở server đúng cách giữa hai mức: không tính thời gian offline, phải tự ngồi lại và giữ đúng số tick đã dùng. Bộ đếm lưu cùng EXP trong hồ sơ schema 221, không thêm file; hồ sơ cũ chưa có bộ đếm bắt đầu từ 0. Khi dừng đột ngột, phần lẻ chưa lưu có thể lùi dưới một giây theo nhịp lưu sẵn; nhịp cộng EXP ghi cùng bộ đếm.
- Rời bồ đoàn, trực tiếp hạ quái đủ điều kiện, đợi hết giao tranh rồi ngồi lại: lượt mới bắt đầu ở mức đầy. Đánh hụt, chỉ đi vài bước hoặc gọi lại phiên không làm mới.

## Đọc màn hình đột phá

Hai tab **Linh Hải / Nguyên tố** đọc mốc hiện tại, mốc kế tiếp và điều kiện do
server đồng bộ. Thanh EXP hiển thị lượng còn thiếu. Vật phẩm hiện đúng số
lượng và trạng thái trong túi chính; ở C1, Quan Đăng Ký đang sẵn sàng cho
nghi thức là đường thay thế khi không mang đan. Không hiển thị phần thưởng
giả cho mốc chưa triển khai. Nút Đột phá vẫn cần cờ đủ điều kiện từ server;
server kiểm lại bằng lệnh khi bấm.

Khi nghiệm thu: vào world thử với C1/B1, xem trước và sau khi đủ EXP, bỏ/lấy
vật phẩm khỏi túi chính, rồi mở và rời hội thoại Quan Đăng Ký. Lên C2/B2 phải
thấy mốc tiếp theo **chưa mở**, không hiện “đã đạt trần”. Ở C6/B4 phải thấy
**cao nhất** và không có mốc tiếp theo. Thử world không bật chế độ tu luyện,
không có hệ đang chọn, và GUI scale nhỏ: cuộn để đọc đủ các mục, nút Đột phá
và Xong không bị phần nội dung che.
