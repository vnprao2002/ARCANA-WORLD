# ARCANA WORLD — DANH MỤC BIOME & MÔI TRƯỜNG THẾ GIỚI
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Phiên bản tài liệu:** 1.0 — Draft

---

## 1. MỤC TIÊU THIẾT KẾ BIOME

Arcana World ưu tiên tích hợp với Overworld Vanilla thay vì thay thế toàn bộ thế giới:
- Giữ nguyên các biome Minecraft gốc làm nền cho sinh tồn và khám phá.
- Bổ sung một số biome dị biến có chọn lọc, xuất hiện hiếm và có bản sắc rõ ràng.
- Dùng biome để tạo điều kiện môi trường, tài nguyên và quần thể sinh vật; dùng Structure để tạo dungeon, công trình và thử thách cụ thể.
- Không bắt buộc mỗi hệ nguyên tố phải có một biome độc quyền. Nhiều hệ có thể cùng xuất hiện trong một biome thông qua cấu trúc, địa hình hoặc sự kiện.

**Lưu ý:** Danh sách dưới đây là thiết kế đề xuất để lấp khoảng trống tài liệu. Tên biome, tần suất sinh, block palette, mob spawn weight và tọa độ chính xác chưa phải thông số code đã chốt.

---

## 2. BIOME VANILLA ĐƯỢC TÁI SỬ DỤNG

| Nhóm biome Vanilla | Vai trò trong Arcana World | Nội dung mod có thể bổ sung |
|---|---|---|
| Forest / Dark Forest | Rừng dị biến, vùng khởi đầu khám phá | Rift Tier 1, cây biến dị, dấu vết Mộc/Ám |
| Jungle / Swamp / Mangrove Swamp | Sinh thái độc và thực vật | Dược liệu, bào tử, nhện độc, điểm khảo sát |
| Lush Caves | Hang sinh học và tu luyện Mộc | Primeval Lush Grove, thực vật phát quang |
| Deep Ocean / Ocean | Thám hiểm biển sâu | Abyssal Trench, tàu nghiên cứu, tài nguyên Thủy |
| Frozen Peaks / Jagged Peaks | Vùng lạnh và gió mạnh | Skyward Shrine, Shattered Cryo Sanctum |
| Windswept Hills / Stony Peaks | Vùng cao và gió | Đài quan trắc, điểm tu luyện Phong/Lôi |
| Badlands / Savanna | Vùng khô nóng, địa chất lộ thiên | Magma vents nông, mỏ khoáng dị biến |
| Dripstone Caves / Deep Dark | Hang sâu, địa mạch và Sculk | Geode Resonance Mine, Echo Survey Station |

---

## 3. BIOME DỊ BIẾN ĐỀ XUẤT

### 3.1. Rừng Cộng Hưởng Dị Biến (Riftblighted Forest)
- **Nền địa hình:** Forest / Dark Forest.
- **Khí hậu:** Ôn hòa, sương mù dày cục bộ.
- **Địa hình:** Cây cao bất thường, rễ trồi, hố sụt nhỏ và vệt đất bị nhiễm Mạch Nguyên.
- **Thảm thực vật:** Cây thân tối, nấm phát sáng, bụi gai và hoa có hạt phát quang.
- **Tài nguyên:** Dược liệu Mộc/Độc cấp thấp, gỗ dị biến và mảnh cộng hưởng.
- **Sinh vật:** Nhện gai axit, zombie nhiễm Mạch Nguyên, linh thú rừng.
- **Structure liên quan:** Rift Tier 1, trạm khảo cứu sinh học bỏ hoang, trại thám hiểm.
- **Gameplay:** Khu vực khám phá sớm; tầm nhìn bị hạn chế nhưng tài nguyên dược liệu phong phú.

### 3.2. Rừng Đại Thụ Nguyên Sinh (Primeval Lush Grove)
- **Nền địa hình:** Biome hang Lush Caves mở rộng.
- **Khí hậu:** Hang ẩm, ánh sáng sinh học, hồ nước ngầm.
- **Địa hình:** Cột rễ khổng lồ, thảm rêu, hồ nông và khoang hang nhiều tầng.
- **Thảm thực vật:** Dây leo, hoa phát quang, nấm dược tính, cây cổ sinh.
- **Tài nguyên:** Dược liệu Mộc, bào tử, nhựa cây cộng hưởng.
- **Sinh vật:** Dị thú thực vật, nhện bào tử, linh thú Mộc.
- **Structure liên quan:** Vườn Đại Thụ Cổ Sinh, phòng nghiên cứu sinh học.
- **Gameplay:** Điểm tu luyện Mộc và thu thập nguyên liệu; tránh hồi máu môi trường quá mạnh khiến khu vực mất nguy hiểm.

### 3.3. Hoang Mạc Tro Nóng (Ashen Ember Barrens)
- **Nền địa hình:** Badlands / Savanna khô.
- **Khí hậu:** Nóng, bụi tro và gió khô.
- **Địa hình:** Gò đất cháy, khe nứt nhiệt, mạch dung nham lộ thiên và đá đen.
- **Thảm thực vật:** Cây khô chịu nhiệt, bụi gai tro.
- **Tài nguyên:** Mảnh Hỏa Thạch, quặng chịu nhiệt và Than Linh Hồn.
- **Sinh vật:** Zombie Hỏa Thạch, thằn lằn tro, linh thú Hỏa.
- **Structure liên quan:** Họng Phun Nham Thạch Cổ, lò khai thác bỏ hoang, Rift Tier 1–2.
- **Gameplay:** Thu thập vật liệu Hỏa; nhiệt và quái tuần tra khiến việc khai thác cần chuẩn bị.

### 3.4. Cao Nguyên Bão Tố (Stormscar Highlands)
- **Nền địa hình:** Windswept Hills / Stony Peaks.
- **Khí hậu:** Gió mạnh, giông bão xuất hiện thường xuyên hơn.
- **Địa hình:** Vách đá, đỉnh trơ, cầu đá tự nhiên và cột khoáng dẫn điện.
- **Thảm thực vật:** Cỏ thấp, cây lùn chịu gió.
- **Tài nguyên:** Tinh thể Lôi, quặng Kim và vật liệu dẫn điện.
- **Sinh vật:** Cốt binh điện, linh thú Lôi và quái bay.
- **Structure liên quan:** Đài Quan Trắc Bão Tố, tháp thu lôi, đền Phong.
- **Gameplay:** Tu luyện Phong/Lôi và thử thách di chuyển trên địa hình cao; sét phải có cảnh báo và counterplay.

### 3.5. Đỉnh Băng Sương Mù (Glacial Veil Peaks)
- **Nền địa hình:** Frozen Peaks / Jagged Peaks.
- **Khí hậu:** Băng giá, tuyết dày, sương mù.
- **Địa hình:** Sống núi sắc, hang băng, khe nứt tuyết và hồ đóng băng.
- **Thảm thực vật:** Cây lá kim thưa, rêu băng và tinh thể băng.
- **Tài nguyên:** Thủy tinh lạnh, tinh thể Băng và vật liệu cách nhiệt.
- **Sinh vật:** Dị thú băng, sói tuyết biến dị, linh thú Băng.
- **Structure liên quan:** Thánh Điện Băng Vỡ, Đền Thờ Phong Nhãn Cổ.
- **Gameplay:** Quản lý trượt băng, lạnh và tầm nhìn; không dùng sát thương môi trường không thể tránh.

### 3.6. Rãnh Biển Vực Sâu (Abyssal Ocean Trench)
- **Nền địa hình:** Deep Ocean.
- **Khí hậu:** Nước sâu, ánh sáng thấp, áp lực môi trường cao theo khu vực.
- **Địa hình:** Hẻm vực, cột đá, hang ngập nước và miệng phun lạnh.
- **Thảm thực vật:** Rong phát quang, san hô dị biến, tảo dày.
- **Tài nguyên:** Thủy Tinh, trân châu vực sâu, vật liệu sinh học.
- **Sinh vật:** Dị thú biển, cá săn mồi biến dị, linh thú Thủy.
- **Structure liên quan:** Tàu Nghiên Cứu Đáy Biển, Khe Nứt Vực Sâu, trạm tiếp tế chìm.
- **Gameplay:** Thám hiểm dưới nước, oxy và đường rút lui là yếu tố quan trọng; có thể dùng thiết bị Magitech để hỗ trợ.

### 3.7. Hang Địa Mạch Cộng Hưởng (Resonant Deepslate Caverns)
- **Nền địa hình:** Deepslate Caves / Dripstone Caves / vùng rìa Deep Dark.
- **Khí hậu:** Hang sâu, tối, có rung chấn cục bộ.
- **Địa hình:** Mạch tinh thể, khe địa chấn, cột đá và khoang quặng.
- **Tài nguyên:** Quặng Thổ/Kim, tinh thể cộng hưởng và vật liệu chế tạo máy.
- **Sinh vật:** Quái bọc giáp đá, cốt binh địa mạch, dị thể hang sâu.
- **Structure liên quan:** Mỏ Cộng Hưởng Địa Mạch, Corrupted Trial Chambers, Rift Tier 2–3.
- **Gameplay:** Khai thác có rủi ro; tiếng động và sập hầm có thể thu hút quái.

### 3.8. Đầm Lầy Bào Tử (Verdant Spore Marsh)
- **Nền địa hình:** Swamp / Mangrove Swamp.
- **Khí hậu:** Ẩm, sương thấp, nước đục.
- **Địa hình:** Bùn sâu, rễ cây, ao tù và đảo nhỏ.
- **Thảm thực vật:** Nấm bào tử, dây leo, cây ngập nước.
- **Tài nguyên:** Chiết xuất Độc, bào tử Mộc và dược liệu.
- **Sinh vật:** Nhện axit, sinh vật độc, linh thú Mộc/Độc.
- **Structure liên quan:** Trạm khảo cứu sinh học, phòng nuôi cấy bỏ hoang, ổ quái dị biến.
- **Gameplay:** Tầm nhìn thấp, vùng độc có thể né/trang bị bảo hộ; tập trung thu thập và săn nguyên liệu.

---

## 4. QUY TẮC SINH CẤU TRÚC TRONG BIOME

1. Structure phải khai báo biome tag hợp lệ, chiều cao, khoảng cách tối thiểu, tỷ lệ spawn và điều kiện tránh chồng lấn.
2. Structure quan trọng (Awakening Institute, Hunter HQ, Derelict Research Station) nên có quy tắc spawn riêng, không xuất hiện dày đặc.
3. Điểm tu luyện không nhất thiết là structure; một số có thể là feature tự nhiên như magma vent, mạch tinh thể hoặc hồ cộng hưởng.
4. Rift có thể spawn theo sự kiện/feature riêng và không bị ràng buộc hoàn toàn vào biome.
5. Loot table phải theo Tier và giai đoạn tiến trình; không đặt vật phẩm cuối game trong biome khởi đầu.
6. Các biome dị biến cần giới hạn số lượng block custom, tránh tạo quá nhiều block chỉ để trang trí.
7. Tần suất, kích thước và loot phải kiểm thử trong world mới lẫn world đã tạo để tránh chunk generation bất thường.

---

## 5. MA TRẬN BIOME — STRUCTURE — HỆ NGUYÊN TỐ

| Biome | Hệ/đặc tính nổi bật | Structure chính |
|---|---|---|
| Riftblighted Forest | Mộc, Độc, Ám | Rift Tier 1, trạm sinh học |
| Primeval Lush Grove | Mộc, Thủy | Vườn Đại Thụ Cổ Sinh |
| Ashen Ember Barrens | Hỏa | Magma Vents, lò khai thác |
| Stormscar Highlands | Phong, Lôi, Kim | Stormwatch Observatory, Skyward Shrine |
| Glacial Veil Peaks | Băng, Phong | Shattered Cryo Sanctum |
| Abyssal Ocean Trench | Thủy, Băng | Tàu nghiên cứu đáy biển |
| Resonant Deepslate Caverns | Thổ, Kim, Không Gian | Geode Mine, Trial Chambers, Rift |
| Verdant Spore Marsh | Mộc, Độc | Trạm khảo cứu sinh học |

---

## 6. LIÊN KẾT TÀI LIỆU

- Cấu trúc và worldgen: `07_STRUCTURES_AND_WORLDGEN.md`.
- Quái vật và spawn profile: `08_ENTITIES_MOBS_AND_BEAST_TAMING.md`.
- Quặng, vật liệu và loot: `05_MATERIALS_AND_ITEM_CATALOG.md`.
- Máy móc và block tương tác: `06_BLOCKS_AND_MAGITECH_MACHINES.md`.
- Tu luyện môi trường: `02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md`.
