# Arcana World — Item Catalog
**Tài liệu:** `04-item-catalog.md`  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace:** `arcanaworld`  
**Trạng thái:** Bản catalog đề xuất để phát triển; chưa có nghĩa là toàn bộ item đã được triển khai hoặc cân bằng qua playtest.

> **Quy ước nguồn:**  
> - **[DOC]**: Tên hoặc ý tưởng đã xuất hiện trong tài liệu Arcana World được cung cấp.  
> - **[ĐỀ XUẤT]**: Bổ sung mới để mở rộng hệ thống vật phẩm.  
> - Các recipe, tỉ lệ rơi, độ hiếm, chỉ số và nguồn loot dưới đây là đề xuất ban đầu, cần kiểm thử.  
> - Một vật phẩm dùng cho nhiều hệ vẫn chỉ tính là **một item** nếu cùng ID và cùng chức năng cốt lõi. Biến thể chỉ khác màu/hệ không tự động tạo item mới.

## 1. Nguyên tắc thiết kế

1. Item không thay thế hệ ma pháp, thư viện kỹ năng hoặc loadout. Hệ quyết định tiềm năng; kỹ năng quyết định hành động; item thay đổi cách khai thác tiềm năng.
2. Mọi hiệu ứng có ảnh hưởng đến gameplay phải được server xác thực.
3. Công cụ ma pháp không được tạo tài nguyên vô hạn, xử lý mọi block hoặc bỏ qua quy tắc Fortune/Silk Touch.
4. Nguyên liệu cần có nhiều nguồn hợp lý; vật liệu quan trọng cho tiến trình không nên bị khóa hoàn toàn sau một tỉ lệ rơi quá thấp.
5. Không chốt tỉ lệ rơi hay chỉ số cân bằng cuối cùng trong catalog này.
6. Tên tiếng Anh và ID dùng để định danh; tên hiển thị có thể được bản địa hóa.
7. Stack size đề xuất: vật liệu thông thường 64; vật liệu quý/đặc biệt 16 hoặc 1; vũ khí và trang bị 1.

## 2. Tổng quan số lượng

Catalog này gồm **80 item duy nhất**, không đếm biến thể theo hệ thành item riêng:

| Nhóm | Số item | Nguồn/nhóm chức năng |
|---|---:|---|
| Vũ khí, công cụ, giáp và phụ kiện | 16 | Trang bị chiến đấu và tương tác thế giới |
| Nguyên liệu rơi từ mob | 12 | Sinh vật thường, tinh anh hoặc boss |
| Nguyên liệu nhặt trong rương/điểm khám phá | 10 | Rương, phòng nghiên cứu, khu dị thường |
| Nguyên liệu khai thác từ quặng/block | 10 | Quặng và điểm tài nguyên |
| Nguyên liệu chế từ nguyên liệu khác | 12 | Luyện, tinh chế, ghép vật liệu |
| Vật phẩm tiêu hao | 8 | Hồi phục, thanh tẩy, hỗ trợ |
| Vật phẩm học thuật, cổ vật và thiết bị | 12 | Nghiên cứu, dò tìm, thức tỉnh |
| **Tổng** | **80** | |

---

# 3. Vũ khí, công cụ, giáp và phụ kiện

## 3.1 Vũ khí dẫn truyền ma pháp

### 01. Kiếm Lửa — Flamebound Sword [DOC]
- **ID:** `arcanaworld:flamebound_sword`
- **Loại:** Vũ khí cận chiến, dẫn truyền Hỏa.
- **Mô tả:** Kiếm có lõi dẫn ma. Đòn đánh hợp lệ có thể gây bỏng ngắn và tích tụ Nhiệt khi người chơi có cộng hưởng Hỏa.
- **Tương tác:** Kỹ năng Hỏa tương thích có thể nhận biến thể cận chiến theo cảnh giới, cấp kỹ năng và cộng hưởng.
- **Nguồn:** Chế tạo tại trạm chế tạo ma pháp; recipe cần được đặc tả.
- **Stack:** 1.

### 02. Thương Sét — Lightning Spear [DOC]
- **ID đề xuất:** `arcanaworld:lightning_spear`
- **Loại:** Vũ khí dẫn truyền Lôi.
- **Mô tả:** Thương có khả năng dẫn năng lượng Lôi; định hướng cho lối đánh đâm thẳng và tầm trung.
- **Lưu ý:** Chỉ là ví dụ item trong tài liệu nền; chỉ số, hiệu ứng và recipe chưa chốt.
- **Stack:** 1.

### 03. Dao Găm Bóng Tối — Shadow Dagger [DOC]
- **ID đề xuất:** `arcanaworld:shadow_dagger`
- **Loại:** Vũ khí nhẹ.
- **Mô tả:** Vũ khí dẫn truyền cho trường phái Bóng Tối; định hướng tốc độ và áp sát. Không tự cấp kỹ năng Bóng Tối cho người chưa học hệ.
- **Lưu ý:** Cơ chế chiến đấu chi tiết chưa chốt.
- **Stack:** 1.

### 04. Trượng Nước — Water Staff [DOC]
- **ID đề xuất:** `arcanaworld:water_staff`
- **Loại:** Vật dẫn Thủy.
- **Mô tả:** Hỗ trợ điều hướng Dòng Chảy và có thể sửa đổi một số kỹ năng Thủy khi người dùng đủ điều kiện.
- **Stack:** 1.

## 3.2 Công cụ ma pháp

### 05. Cuốc Lửa — Ember Pickaxe [DOC]
- **ID:** `arcanaworld:ember_pickaxe`
- **Loại:** Cuốc ma pháp.
- **Mô tả:** Khai thác như cuốc thông thường; có thể nung một số quặng nằm trong danh sách cho phép.
- **Giới hạn:** Không nung mọi block, không nhân đôi drop, phải có quy tắc riêng với Fortune/Silk Touch và máy đào tự động.
- **Stack:** 1.

### 06. Rìu Thực Vật — Botanical Axe [DOC]
- **ID đề xuất:** `arcanaworld:botanical_axe`
- **Loại:** Rìu ma pháp.
- **Mô tả:** Tăng khả năng tương tác với gỗ, cây và hạt giống trong danh sách cho phép.
- **Giới hạn:** Không tự động thu hoạch toàn bộ khu vực vô hạn.
- **Stack:** 1.

### 07. Xẻng Thổ — Earth Shovel [DOC]
- **ID đề xuất:** `arcanaworld:earth_shovel`
- **Loại:** Xẻng ma pháp.
- **Mô tả:** Có thể tạo bậc đất hoặc đào vùng nhỏ theo chế độ được kích hoạt.
- **Giới hạn:** Tôn trọng bảo vệ block, độ bền và danh sách block hợp lệ.
- **Stack:** 1.

### 08. Cuốc Chim Không Gian — Spatial Pickaxe [DOC]
- **ID đề xuất:** `arcanaworld:spatial_pickaxe`
- **Loại:** Công cụ khai thác đặc biệt.
- **Mô tả:** Thu thập một số block dị thường khi đáp ứng điều kiện điểm neo hoặc cộng hưởng không gian.
- **Giới hạn:** Không phá mọi block và không bỏ qua quyền bảo vệ.
- **Stack:** 1.

## 3.3 Giáp và phụ kiện

### 09. Giáp Hỏa — Fire Armor [DOC]
- **ID đề xuất:** `arcanaworld:fire_armor`
- **Loại:** Bộ giáp chuyên hướng Hỏa.
- **Mô tả:** Định hướng hỗ trợ phòng thủ và cộng hưởng Hỏa; hiệu ứng bộ đầy đủ phải có giới hạn cộng dồn.
- **Stack:** 1 mỗi món; cấu trúc bộ giáp cần chốt.

### 10. Nhẫn Lôi — Lightning Ring [DOC]
- **ID đề xuất:** `arcanaworld:lightning_ring`
- **Loại:** Phụ kiện.
- **Mô tả:** Tăng hiệu quả một nhóm kỹ năng Lôi hoặc thay đổi một điều kiện kích hoạt khi đủ cộng hưởng.
- **Stack:** 1.

### 11. Vòng Cổ Thủy — Water Necklace [DOC]
- **ID đề xuất:** `arcanaworld:water_necklace`
- **Loại:** Phụ kiện.
- **Mô tả:** Định hướng hỗ trợ Dòng Chảy, điều khiển nước hoặc phòng thủ Thủy.
- **Stack:** 1.

### 12. Phù Hiệu Hỗn Nguyên — Primal Chaos Emblem [DOC]
- **ID đề xuất:** `arcanaworld:primal_chaos_emblem`
- **Loại:** Phụ kiện đa hệ.
- **Mô tả:** Hỗ trợ một số build kết hợp hệ; yêu cầu kích hoạt cao hơn phụ kiện chuyên hệ và có giới hạn cộng dồn.
- **Stack:** 1.

### 13. Găng Tay Dẫn Ma — Arcane Conductor Gloves [ĐỀ XUẤT]
- **ID:** `arcanaworld:arcane_conductor_gloves`
- **Loại:** Phụ kiện tay.
- **Mô tả:** Giúp ổn định thao tác thi triển; có thể giảm nhẹ một hình phạt khi dùng kỹ năng yêu cầu vật dẫn.
- **Giới hạn:** Không giảm mana/cooldown vô hạn; không thay thế điều kiện học kỹ năng.
- **Stack:** 1.

### 14. Giày Ổn Định — Stabilizer Boots [ĐỀ XUẤT]
- **ID:** `arcanaworld:stabilizer_boots`
- **Loại:** Giày.
- **Mô tả:** Hỗ trợ kiểm soát khi bị đẩy/kéo và giảm một phần hình phạt di chuyển trong vùng năng lượng bất ổn.
- **Giới hạn:** Không miễn nhiễm khống chế hoặc sát thương môi trường.
- **Stack:** 1.

### 15. Khiên Cộng Hưởng — Resonance Shield [ĐỀ XUẤT]
- **ID:** `arcanaworld:resonance_shield`
- **Loại:** Khiên.
- **Mô tả:** Khiên phòng thủ có thể hấp thụ một lượng tác động giới hạn; một số kỹ năng tương thích có thể nạp cộng hưởng vào khiên.
- **Giới hạn:** Không phản lại toàn bộ sát thương và không chặn cơ chế đặc biệt của boss.
- **Stack:** 1.

### 16. Mặt Nạ Cách Ly — Isolation Mask [ĐỀ XUẤT]
- **ID:** `arcanaworld:isolation_mask`
- **Loại:** Trang bị đầu.
- **Mô tả:** Giảm ảnh hưởng của một số vùng bụi năng lượng, bào tử hoặc khí dị thường đã được định nghĩa.
- **Giới hạn:** Không bảo vệ khỏi mọi hiệu ứng môi trường.
- **Stack:** 1.

---

# 4. Nguyên liệu rơi từ mob

> Nguồn mob cụ thể chưa được chốt trong Creature and Boss Catalog. Tên sinh vật bên dưới là nhóm nguồn dự kiến, không phải xác nhận rằng mob đó đã tồn tại trong mod.

### 17. Tàn Dư Hỏa Năng — Fire Residue [ĐỀ XUẤT]
- **ID:** `arcanaworld:fire_residue`
- **Nguồn:** Sinh vật có cộng hưởng Hỏa; ưu tiên mob Hỏa tinh anh.
- **Mô tả:** Mảnh năng lượng còn lại sau khi sinh vật bị đánh bại.
- **Dùng để:** Chế tạo vật dẫn Hỏa, vật liệu tinh chế và vật phẩm tiêu hao hệ Hỏa.
- **Stack:** 64.

### 18. Thủy Tinh Túy — Water Essence [DOC/ĐỀ XUẤT CHUẨN HÓA]
- **ID:** `arcanaworld:water_essence`
- **Nguồn:** Sinh vật hoặc encounter có cộng hưởng Thủy.
- **Mô tả:** Mẫu năng lượng lỏng được ổn định trong vật chứa.
- **Dùng để:** Trượng Nước, phụ kiện Thủy và vật liệu phản ứng.
- **Stack:** 64.

### 19. Mảnh Lôi Hạch — Stormcore Shard [ĐỀ XUẤT]
- **ID:** `arcanaworld:stormcore_shard`
- **Nguồn:** Sinh vật Lôi, mob tinh anh trong vùng giông dị thường.
- **Mô tả:** Mảnh lõi có điện tích ma pháp chưa ổn định.
- **Dùng để:** Nhẫn Lôi, Thương Sét và bộ phận dẫn điện.
- **Stack:** 64.

### 20. Vỏ Giáp Dị Thể — Aberrant Carapace [ĐỀ XUẤT]
- **ID:** `arcanaworld:aberrant_carapace`
- **Nguồn:** Mob có lớp giáp hoặc sinh vật biến dị.
- **Mô tả:** Mảnh giáp bền, có khả năng chịu dao động năng lượng.
- **Dùng để:** Giáp, khiên và vật liệu cách ly.
- **Stack:** 64.

### 21. Tuyến Cộng Hưởng — Resonance Gland [ĐỀ XUẤT]
- **ID:** `arcanaworld:resonance_gland`
- **Nguồn:** Sinh vật có cơ quan phát hoặc điều tiết năng lượng.
- **Mô tả:** Mẫu sinh học dùng để nghiên cứu cách sinh vật duy trì năng lượng.
- **Dùng để:** Nghiên cứu, thiết bị phân tích và công thức nâng cao.
- **Stack:** 16.

### 22. Mảnh Vuốt Dị Thường — Anomaly Claw [ĐỀ XUẤT]
- **ID:** `arcanaworld:anomaly_claw`
- **Nguồn:** Mob săn mồi ở vùng dị thường.
- **Mô tả:** Bộ phận cứng còn lưu dấu cộng hưởng.
- **Dùng để:** Vũ khí nhẹ, công cụ hoặc hợp kim đặc biệt.
- **Stack:** 64.

### 23. Màng Bọc Linh Năng — Arcane Membrane [ĐỀ XUẤT]
- **ID:** `arcanaworld:arcane_membrane`
- **Nguồn:** Sinh vật bay hoặc sinh vật có lớp màng năng lượng.
- **Mô tả:** Vật liệu nhẹ, có thể dùng làm lớp đệm hoặc màng ổn định.
- **Dùng để:** Thiết bị, giáp nhẹ và vật dẫn.
- **Stack:** 64.

### 24. Bào Tử Dị Thể — Aberrant Spore [ĐỀ XUẤT]
- **ID:** `arcanaworld:aberrant_spore`
- **Nguồn:** Sinh vật nấm hoặc mob trong vùng sinh học dị thường.
- **Mô tả:** Mẫu bào tử cần bảo quản; có thể nguy hiểm nếu xử lý sai.
- **Dùng để:** Nghiên cứu, thuốc thử và vật phẩm thanh tẩy.
- **Stack:** 64.

### 25. Huyết Tinh Thể — Hemocrystal [ĐỀ XUẤT]
- **ID:** `arcanaworld:hemocrystal`
- **Nguồn:** Mob tinh anh hoặc encounter có liên quan đến năng lượng sinh thể.
- **Mô tả:** Tinh thể kết tụ từ mẫu năng lượng sinh học.
- **Dùng để:** Nghiên cứu sinh thể, vật phẩm phục hồi có điều kiện.
- **Stack:** 16.

### 26. Mảnh Lõi Boss — Boss Core Fragment [ĐỀ XUẤT]
- **ID:** `arcanaworld:boss_core_fragment`
- **Nguồn:** Boss hoặc mục tiêu hợp đồng cấp cao.
- **Mô tả:** Mảnh lõi bảo đảm tiến trình chế tạo sau khi hạ mục tiêu; nên có phần thưởng bảo đảm theo lần hạ đầu hoặc hợp đồng để giảm phụ thuộc RNG.
- **Dùng để:** Trang bị cấp cao và thiết bị nghiên cứu.
- **Stack:** 16.

### 27. Dịch Ổn Định — Stabilizing Slime [ĐỀ XUẤT]
- **ID:** `arcanaworld:stabilizing_slime`
- **Nguồn:** Mob dạng gel hoặc sinh vật có thể điều hòa năng lượng.
- **Mô tả:** Chất nền dùng để kết dính vật liệu ma pháp.
- **Dùng để:** Chế tạo lõi, pin và vật phẩm tiêu hao.
- **Stack:** 64.

### 28. Mảnh Sừng Cộng Hưởng — Resonant Horn Shard [ĐỀ XUẤT]
- **ID:** `arcanaworld:resonant_horn_shard`
- **Nguồn:** Sinh vật có cấu trúc sừng hoặc bộ phận phát xung.
- **Mô tả:** Vật liệu truyền dao động, thích hợp cho thiết bị phát hiện.
- **Dùng để:** Máy quét, thiết bị báo động và một số vật dẫn.
- **Stack:** 64.

---

# 5. Nguyên liệu nhặt trong rương và điểm khám phá

### 29. Ghi Chép Nghiên Cứu — Research Notes [ĐỀ XUẤT]
- **ID:** `arcanaworld:research_notes`
- **Nguồn:** Rương phòng thí nghiệm, bàn làm việc, khu nghiên cứu.
- **Mô tả:** Ghi lại quan sát hoặc quy trình chưa hoàn chỉnh.
- **Dùng để:** Đổi lấy tiến độ nghiên cứu hoặc mở hướng công thức; không tự động cấp kỹ năng nếu thiếu điều kiện.
- **Stack:** 16.

### 30. Hồ Sơ Kỹ Năng Niêm Phong — Sealed Skill Record [ĐỀ XUẤT]
- **ID:** `arcanaworld:sealed_skill_record`
- **Nguồn:** Rương bảo mật, phòng huấn luyện bỏ hoang hoặc phần thưởng hợp đồng.
- **Mô tả:** Hồ sơ chứa thông tin về một kỹ năng hoặc phương pháp thi triển.
- **Dùng để:** Mở lựa chọn nghiên cứu khi đáp ứng điều kiện hệ và cảnh giới.
- **Stack:** 1.

### 31. Báo Cáo Phân Tích Cộng Hưởng — Resonance Analysis Report [ĐỀ XUẤT]
- **ID:** `arcanaworld:resonance_analysis_report`
- **Nguồn:** Tủ hồ sơ, phòng phân tích, khu nghiên cứu.
- **Mô tả:** Kết quả đo năng lượng và ghi nhận mẫu.
- **Dùng để:** Nhiệm vụ nghiên cứu, mở công thức hoặc codex.
- **Stack:** 16.

### 32. Thẻ Truy Cập Cơ Sở — Facility Access Card [ĐỀ XUẤT]
- **ID:** `arcanaworld:facility_access_card`
- **Nguồn:** Rương văn phòng, khu an ninh, phần thưởng nhiệm vụ.
- **Mô tả:** Thẻ mở một số cửa hoặc điểm truy cập theo cấp quyền.
- **Dùng để:** Khám phá khu vực; có thể dùng một lần hoặc nhiều lần tùy hồ sơ khu vực.
- **Stack:** 1.

### 33. Nhật Ký Sự Cố — Incident Log [ĐỀ XUẤT]
- **ID:** `arcanaworld:incident_log`
- **Nguồn:** Khu cách ly, phòng điều khiển, hiện trường dị thường.
- **Mô tả:** Ghi nhận diễn biến một sự cố; giúp người chơi hiểu quy tắc nguy hiểm hoặc manh mối.
- **Dùng để:** Tiến trình khám phá và nhiệm vụ.
- **Stack:** 16.

### 34. Mẫu Vật Dị Thường — Anomalous Sample [ĐỀ XUẤT]
- **ID:** `arcanaworld:anomalous_sample`
- **Nguồn:** Rương chứa mẫu, điểm lấy mẫu hoặc nhiệm vụ nghiên cứu.
- **Mô tả:** Mẫu vật chưa xác định đầy đủ tính chất.
- **Dùng để:** Phân tích tại thiết bị phù hợp; có thể tạo ra vật liệu tinh chế hoặc dữ liệu nghiên cứu.
- **Stack:** 16.

### 35. Bản Vẽ Thiết Bị — Device Blueprint [ĐỀ XUẤT]
- **ID:** `arcanaworld:device_blueprint`
- **Nguồn:** Rương kỹ thuật, xưởng chế tạo, nhiệm vụ phe phái.
- **Mô tả:** Sơ đồ chế tạo thiết bị ma pháp-công nghệ.
- **Dùng để:** Mở recipe khi đã thu thập đủ vật liệu và có trạm phù hợp.
- **Stack:** 1.

### 36. Hộp Vận Chuyển Niêm Phong — Sealed Transit Case [ĐỀ XUẤT]
- **ID:** `arcanaworld:sealed_transit_case`
- **Nguồn:** Kho vận, xe vận chuyển bị bỏ lại, rương nhiệm vụ.
- **Mô tả:** Hộp có thể chứa mẫu vật hoặc vật liệu được xác định bằng loot table.
- **Dùng để:** Mở nhận vật phẩm; không được dùng làm nguồn vật liệu vô hạn.
- **Stack:** 1.

### 37. Nhật Ký Hiệu Chuẩn — Calibration Journal [ĐỀ XUẤT]
- **ID:** `arcanaworld:calibration_journal`
- **Nguồn:** Trạm thiết bị, phòng điều khiển, xưởng nghiên cứu.
- **Mô tả:** Ghi lại quy trình hiệu chuẩn máy móc.
- **Dùng để:** Mở hướng nâng cấp thiết bị hoặc cung cấp tiến trình nhiệm vụ.
- **Stack:** 16.

### 38. Huy Hiệu Thợ Săn — Hunter Credential [ĐỀ XUẤT]
- **ID:** `arcanaworld:hunter_credential`
- **Nguồn:** Hợp đồng, rương của tổ chức, phần thưởng nhiệm vụ.
- **Mô tả:** Chứng nhận hoàn thành một cấp hoạt động săn hoặc dịch vụ.
- **Dùng để:** Đổi thưởng hoặc đáp ứng yêu cầu truy cập; không phải vật phẩm tăng sức mạnh trực tiếp.
- **Stack:** 16.

---

# 6. Nguyên liệu khai thác từ quặng và block

> Các loại quặng mới dưới đây là đề xuất. Tài liệu nền chưa chốt danh sách quặng, phân bố theo chiều cao, biome hoặc tỉ lệ sinh.

### 39. Quặng Tinh Thạch Mana — Raw Mana Crystal Ore [ĐỀ XUẤT]
- **ID block:** `arcanaworld:raw_mana_crystal_ore`
- **Drop/item:** Tinh Thạch Mana Thô (`arcanaworld:raw_mana_crystal`)
- **Nguồn:** Mạch khoáng có cộng hưởng; phân bố và độ hiếm cần cân bằng.
- **Mô tả:** Quặng nền cho hệ thống chế tạo ma pháp.
- **Giới hạn:** Fortune và Silk Touch phải có quy tắc drop riêng.

### 40. Quặng Hợp Kim Dẫn Ma — Arcane Conductive Ore [ĐỀ XUẤT]
- **ID block:** `arcanaworld:arcane_conductive_ore`
- **Drop/item:** Quặng Dẫn Ma (`arcanaworld:conductive_ore_chunk`)
- **Nguồn:** Mạch khoáng trong vùng công nghiệp hoặc địa chất có năng lượng.
- **Mô tả:** Nguyên liệu kim loại dùng để chế tạo bộ phận dẫn truyền.

### 41. Quặng Lôi Tinh — Storm Crystal Ore [ĐỀ XUẤT]
- **ID block:** `arcanaworld:storm_crystal_ore`
- **Drop/item:** Mảnh Lôi Tinh (`arcanaworld:storm_crystal`)
- **Nguồn:** Khu vực có biến động Lôi; vị trí cụ thể chưa chốt.
- **Mô tả:** Khoáng vật lưu giữ điện tích ma pháp.

### 42. Quặng Thủy Tinh — Aquatic Crystal Ore [ĐỀ XUẤT]
- **ID block:** `arcanaworld:aquatic_crystal_ore`
- **Drop/item:** Mảnh Thủy Tinh Túy (`arcanaworld:aquatic_crystal`)
- **Nguồn:** Vùng ẩm, hang ngập hoặc khu vực cộng hưởng Thủy.
- **Mô tả:** Khoáng vật hỗ trợ vật dẫn và thiết bị Thủy.

### 43. Quặng Ổn Định — Stabilite Ore [ĐỀ XUẤT]
- **ID block:** `arcanaworld:stabilite_ore`
- **Drop/item:** Mảnh Ổn Định (`arcanaworld:stabilite_fragment`)
- **Nguồn:** Mạch khoáng sâu hoặc vùng năng lượng dao động.
- **Mô tả:** Nguyên liệu giảm bất ổn trong một số công thức chế tạo.

### 44. Tinh Thể Không Gian — Spatial Crystal [ĐỀ XUẤT]
- **ID block:** `arcanaworld:spatial_crystal_block`
- **Drop/item:** Mảnh Không Gian (`arcanaworld:spatial_crystal_shard`)
- **Nguồn:** Điểm neo hoặc khu vực có biến dạng không gian.
- **Mô tả:** Vật liệu hiếm phục vụ công cụ và thiết bị không gian; không nên là nguyên liệu phổ thông.

### 45. Quặng Hắc Thiết — Umbral Iron Ore [ĐỀ XUẤT]
- **ID block:** `arcanaworld:umbral_iron_ore`
- **Drop/item:** Hắc Thiết Thô (`arcanaworld:raw_umbral_iron`)
- **Nguồn:** Khu vực có cộng hưởng Bóng Tối hoặc dị thường.
- **Mô tả:** Kim loại đặc biệt cho vũ khí và lớp bảo vệ chuyên dụng.

### 46. Tinh Thể Sinh Trưởng — Growth Crystal [ĐỀ XUẤT]
- **ID block:** `arcanaworld:growth_crystal_block`
- **Drop/item:** Mảnh Sinh Trưởng (`arcanaworld:growth_crystal_shard`)
- **Nguồn:** Khu sinh học dị thường hoặc mạch khoáng có tương tác thực vật.
- **Mô tả:** Vật liệu dùng trong công cụ thực vật và thiết bị nghiên cứu sinh trưởng.

### 47. Mạch Quặng Nhiễu — Distortion Ore [ĐỀ XUẤT]
- **ID block:** `arcanaworld:distortion_ore`
- **Drop/item:** Mảnh Nhiễu (`arcanaworld:distortion_fragment`)
- **Nguồn:** Vùng dị thường; cần có tín hiệu môi trường để người chơi nhận biết.
- **Mô tả:** Vật liệu dùng trong nghiên cứu hiện tượng không ổn định; cần xử lý tại trạm thích hợp.

### 48. Đá Năng Lượng Kết Tủa — Condensed Energy Stone [ĐỀ XUẤT]
- **ID block:** `arcanaworld:condensed_energy_stone`
- **Drop/item:** Mảnh Đá Năng Lượng (`arcanaworld:energy_stone_fragment`)
- **Nguồn:** Địa điểm có năng lượng tích tụ lâu dài.
- **Mô tả:** Nguyên liệu phổ thông hơn cho một số recipe thiết bị và vật dẫn.

---

# 7. Nguyên liệu chế từ nguyên liệu khác

Các item trong nhóm này phải có recipe rõ ràng; công thức bên dưới là gợi ý ban đầu, không phải recipe đã được triển khai.

### 49. Tinh Thạch Mana Thô — Raw Mana Crystal [ĐỀ XUẤT]
- **ID:** `arcanaworld:raw_mana_crystal`
- **Đầu vào:** Mảnh khoáng mana hoặc loot tương đương.
- **Cách chế:** Ghép/đóng khuôn các mảnh cùng loại tại bàn chế tạo.
- **Mô tả:** Nguyên liệu cơ bản, chưa tinh chế.
- **Stack:** 64.

### 50. Tinh Thạch Mana Tinh Luyện — Refined Mana Crystal [ĐỀ XUẤT]
- **ID:** `arcanaworld:refined_mana_crystal`
- **Đầu vào:** Tinh Thạch Mana Thô và chất ổn định.
- **Cách chế:** Xử lý tại trạm tinh chế ma pháp.
- **Mô tả:** Vật liệu ổn định hơn, dùng cho thiết bị và phụ kiện.
- **Stack:** 64.

### 51. Hợp Kim Dẫn Ma — Arcane Conductive Alloy [DOC/ĐỀ XUẤT CHUẨN HÓA]
- **ID:** `arcanaworld:conductive_alloy`
- **Đầu vào:** Quặng Dẫn Ma đã xử lý và chất kết dính.
- **Cách chế:** Luyện/ghép tại trạm vật liệu.
- **Mô tả:** Kim loại trung gian cho vũ khí, công cụ và thiết bị.
- **Stack:** 64.

### 52. Lõi Cộng Hưởng — Resonance Core [ĐỀ XUẤT]
- **ID:** `arcanaworld:resonance_core`
- **Đầu vào:** Tinh Thạch Mana Tinh Luyện, Mảnh Ổn Định và Tuyến Cộng Hưởng.
- **Cách chế:** Lắp ráp tại bàn chế tạo ma pháp.
- **Mô tả:** Bộ phận trung tâm của nhiều vật dẫn và thiết bị.
- **Stack:** 16.

### 53. Pin Mana — Mana Cell [ĐỀ XUẤT]
- **ID:** `arcanaworld:mana_cell`
- **Đầu vào:** Lõi Cộng Hưởng, Hợp Kim Dẫn Ma và vỏ pin.
- **Cách chế:** Lắp ráp tại trạm kỹ thuật.
- **Mô tả:** Lưu trữ năng lượng cho thiết bị; không mặc định dùng thay mana nhân vật.
- **Stack:** 16.

### 54. Bột Tinh Thể — Crystal Powder [ĐỀ XUẤT]
- **ID:** `arcanaworld:crystal_powder`
- **Đầu vào:** Mảnh tinh thể có thể nghiền.
- **Cách chế:** Nghiền tại máy xử lý vật liệu.
- **Mô tả:** Thành phần phụ cho thuốc thử, vật liệu kết dính và một số công thức.
- **Stack:** 64.

### 55. Chất Ổn Định Cộng Hưởng — Resonance Stabilizer [ĐỀ XUẤT]
- **ID:** `arcanaworld:resonance_stabilizer`
- **Đầu vào:** Bột Tinh Thể, Dịch Ổn Định và vật liệu tinh chế.
- **Cách chế:** Pha chế tại trạm nghiên cứu.
- **Mô tả:** Giảm nguy cơ mất ổn định trong một số công thức; không tự xóa mọi rủi ro.
- **Stack:** 16.

### 56. Tấm Dẫn Ma — Conductive Plate [ĐỀ XUẤT]
- **ID:** `arcanaworld:conductive_plate`
- **Đầu vào:** Hợp Kim Dẫn Ma.
- **Cách chế:** Ép tại bàn gia công.
- **Mô tả:** Linh kiện cơ khí cho vũ khí, giáp và máy móc.
- **Stack:** 64.

### 57. Sợi Màng Cộng Hưởng — Resonance Filament [ĐỀ XUẤT]
- **ID:** `arcanaworld:resonance_filament`
- **Đầu vào:** Màng Bọc Linh Năng và chất kết dính.
- **Cách chế:** Tách sợi tại trạm xử lý.
- **Mô tả:** Vật liệu nhẹ để làm lớp bọc, dây dẫn hoặc bộ phận phụ kiện.
- **Stack:** 64.

### 58. Hợp Chất Thanh Tẩy — Purification Compound [ĐỀ XUẤT]
- **ID:** `arcanaworld:purification_compound`
- **Đầu vào:** Bào Tử Dị Thể đã xử lý, Bột Tinh Thể và chất nền.
- **Cách chế:** Pha chế tại trạm hóa nghiệm.
- **Mô tả:** Thành phần cho vật phẩm loại bỏ một số trạng thái bất lợi hoặc xử lý mẫu vật.
- **Stack:** 16.

### 59. Mảnh Lõi Được Phục Hồi — Recovered Core Fragment [ĐỀ XUẤT]
- **ID:** `arcanaworld:recovered_core_fragment`
- **Đầu vào:** Mảnh Lõi Boss và vật liệu ổn định.
- **Cách chế:** Tái xử lý tại trạm nghiên cứu cao cấp.
- **Mô tả:** Vật liệu chế tạo sau boss, có thể làm giảm phụ thuộc vào việc farm lặp lại cùng một boss.
- **Stack:** 16.

### 60. Bộ Dẫn Truyền — Conduction Assembly [ĐỀ XUẤT]
- **ID:** `arcanaworld:conduction_assembly`
- **Đầu vào:** Tấm Dẫn Ma, Lõi Cộng Hưởng và Sợi Màng Cộng Hưởng.
- **Cách chế:** Lắp ráp tại bàn kỹ thuật ma pháp.
- **Mô tả:** Linh kiện dùng để chế tạo vũ khí dẫn truyền và thiết bị chuyên dụng.
- **Stack:** 16.

---

# 8. Vật phẩm tiêu hao

### 61. Viên Nén Mana — Mana Capsule [ĐỀ XUẤT]
- **ID:** `arcanaworld:mana_capsule`
- **Mô tả:** Khôi phục một lượng mana tức thời.
- **Giới hạn:** Lượng hồi, thời gian dùng và giới hạn trong combat cần cân bằng.
- **Nguồn:** Chế tạo hoặc thương nhân phù hợp.
- **Stack:** 16.

### 62. Chất Ổn Định Mana — Mana Stabilizer [ĐỀ XUẤT]
- **ID:** `arcanaworld:mana_stabilizer`
- **Mô tả:** Hỗ trợ quá trình hồi mana trong một khoảng thời gian.
- **Giới hạn:** Không cộng dồn vô hạn; không thay đổi vĩnh viễn dung lượng mana.
- **Stack:** 16.

### 63. Ống Tiêm Hồi Phục — Healing Injector [ĐỀ XUẤT]
- **ID:** `arcanaworld:healing_injector`
- **Mô tả:** Hồi phục khẩn cấp theo hiệu ứng được định nghĩa.
- **Giới hạn:** Có thời gian sử dụng hoặc cooldown vật phẩm để tránh spam.
- **Stack:** 16.

### 64. Ống Tiêm Thanh Tẩy — Purification Ampoule [ĐỀ XUẤT]
- **ID:** `arcanaworld:purification_ampoule`
- **Mô tả:** Loại bỏ một số trạng thái có thể thanh tẩy.
- **Giới hạn:** Không giải mọi debuff, lời nguyền hoặc cơ chế boss.
- **Stack:** 16.

### 65. Lõi Khiên Khẩn Cấp — Emergency Barrier Cell [ĐỀ XUẤT]
- **ID:** `arcanaworld:emergency_barrier_cell`
- **Mô tả:** Tạo khiên hấp thụ sát thương có giới hạn trong thời gian ngắn.
- **Giới hạn:** Không cộng dồn với cùng hiệu ứng; không miễn nhiễm hoàn toàn.
- **Stack:** 16.

### 66. Pin Máy Quét — Scanner Charge [ĐỀ XUẤT]
- **ID:** `arcanaworld:scanner_charge`
- **Mô tả:** Nạp năng lượng cho thiết bị dò tìm hoặc máy phân tích cầm tay.
- **Giới hạn:** Chỉ hoạt động với thiết bị tương thích.
- **Stack:** 64.

### 67. Gói Sơ Cứu Dị Thường — Anomaly First Aid Kit [ĐỀ XUẤT]
- **ID:** `arcanaworld:anomaly_first_aid_kit`
- **Mô tả:** Bộ dụng cụ hỗ trợ xử lý một số ảnh hưởng từ vùng dị thường.
- **Giới hạn:** Có thể yêu cầu thời gian sử dụng và không thay thế vật phẩm hồi phục chuyên dụng.
- **Stack:** 16.

### 68. Pháo Sáng Đánh Dấu — Signal Flare [ĐỀ XUẤT]
- **ID:** `arcanaworld:signal_flare`
- **Mô tả:** Tạo dấu hiệu ánh sáng để đánh dấu vị trí hoặc hỗ trợ đồng đội trong khu vực.
- **Giới hạn:** Hiệu ứng nhìn thấy được nhưng không gây sát thương diện rộng.
- **Stack:** 16.

---

# 9. Vật phẩm học thuật, cổ vật và thiết bị

### 69. Lõi Nguyên Tố — Elemental Core [DOC]
- **ID đề xuất:** `arcanaworld:elemental_core`
- **Mô tả:** Cổ vật có thể điều chỉnh một thuộc tính kỹ năng hoặc mở tương tác nguyên tố trong điều kiện cho phép.
- **Giới hạn:** Không tự cấp quyền sở hữu hệ hoặc kỹ năng chưa học.
- **Stack:** 1.

### 70. Ấn Cộng Hưởng — Resonance Sigil [DOC]
- **ID đề xuất:** `arcanaworld:resonance_sigil`
- **Mô tả:** Vật phẩm điều chỉnh một thuộc tính hoặc điều kiện cộng hưởng của kỹ năng.
- **Giới hạn:** Có cap hiệu ứng và điều kiện activation rõ ràng.
- **Stack:** 1.

### 71. Bùa Dẫn Truyền — Conduction Charm [DOC]
- **ID đề xuất:** `arcanaworld:conduction_charm`
- **Mô tả:** Vật dẫn bổ sung tương tác cho thiết bị hoặc kỹ năng tương thích.
- **Giới hạn:** Không mở toàn bộ bộ kỹ năng của một hệ.
- **Stack:** 1.

### 72. La Bàn Linh Năng — Arcane Compass [DOC]
- **ID đề xuất:** `arcanaworld:arcane_compass`
- **Mô tả:** Phát hiện hướng hoặc tín hiệu từ một số dấu vết năng lượng, sinh vật hay tài nguyên.
- **Giới hạn:** Phải có phạm vi, điều kiện nhiễu và loại tín hiệu được hỗ trợ.
- **Stack:** 1.

### 73. Máy Quét Cộng Hưởng — Resonance Scanner [ĐỀ XUẤT]
- **ID:** `arcanaworld:resonance_scanner`
- **Mô tả:** Thiết bị công nghệ dùng để khảo sát tín hiệu ma pháp trong khu vực.
- **Giới hạn:** Cần năng lượng, có tầm quét và có thể bị nhiễu.
- **Stack:** 1.

### 74. Máy Phân Tích Mana — Mana Analyzer [ĐỀ XUẤT]
- **ID:** `arcanaworld:mana_analyzer`
- **Mô tả:** Phân tích mẫu vật hoặc thiết bị để cung cấp thông tin nghiên cứu.
- **Giới hạn:** Chỉ trả kết quả đối với mẫu và quy trình đã hỗ trợ.
- **Stack:** 1.

### 75. Thiết Bị Cách Ly Ma Pháp — Arcane Containment Unit [ĐỀ XUẤT]
- **ID:** `arcanaworld:arcane_containment_unit`
- **Mô tả:** Thiết bị đặt tại cơ sở nghiên cứu để giữ mẫu vật hoặc năng lượng trong phạm vi an toàn.
- **Giới hạn:** Có dung lượng, yêu cầu năng lượng và rủi ro khi quá tải.
- **Stack:** 1.

### 76. Bộ Ổn Định Cộng Hưởng — Resonance Stabilizer Unit [ĐỀ XUẤT]
- **ID:** `arcanaworld:resonance_stabilizer_unit`
- **Mô tả:** Thiết bị dùng trong một số quy trình chế tạo hoặc nghiên cứu để giảm dao động năng lượng.
- **Giới hạn:** Không bảo đảm thành công với mọi mẫu vật.
- **Stack:** 1.

### 77. Máy Dò Dị Thường — Anomaly Detector [ĐỀ XUẤT]
- **ID:** `arcanaworld:anomaly_detector`
- **Mô tả:** Phát hiện dấu hiệu của vùng năng lượng bất thường hoặc hiện tượng được hỗ trợ.
- **Giới hạn:** Có vùng dò, mức nhiễu và tín hiệu giả.
- **Stack:** 1.

### 78. Xúc Tác Thức Tỉnh — Awakening Catalyst [ĐỀ XUẤT]
- **ID:** `arcanaworld:awakening_catalyst`
- **Mô tả:** Thành phần dùng trong một quy trình thức tỉnh hoặc nghiên cứu tương thích hệ.
- **Giới hạn:** Không tự cấp hệ ma pháp nếu thiếu nghi thức và điều kiện cần thiết.
- **Stack:** 16.

### 79. Vật Phẩm Xúc Tiến Đột Phá — Breakthrough Catalyst [ĐỀ XUẤT]
- **ID:** `arcanaworld:breakthrough_catalyst`
- **Mô tả:** Vật phẩm đặc biệt có thể hỗ trợ hoặc xúc tiến đột phá cảnh giới theo quy tắc progression.
- **Giới hạn:** Điều kiện sử dụng, cấp cảnh giới tối đa và tác dụng chính xác phải được định nghĩa trong tài liệu Mana & Cultivation; không mặc định dùng được ở mọi cảnh giới.
- **Stack:** 1.

### 80. Hộp Chứa Mẫu Niêm Phong — Sealed Sample Container [ĐỀ XUẤT]
- **ID:** `arcanaworld:sealed_sample_container`
- **Mô tả:** Vật chứa để vận chuyển mẫu dị thường mà không trực tiếp làm lộ hiệu ứng của mẫu.
- **Giới hạn:** Có loại mẫu tương thích, dung lượng và điều kiện bảo quản.
- **Stack:** 16.

---

# 10. Phân loại nguồn nhận và vòng chế tạo

## 10.1. Nguyên liệu rơi từ mob
- Fire Residue
- Water Essence
- Stormcore Shard
- Aberrant Carapace
- Resonance Gland
- Anomaly Claw
- Arcane Membrane
- Aberrant Spore
- Hemocrystal
- Boss Core Fragment
- Stabilizing Slime
- Resonant Horn Shard

**Nguyên tắc:** nguồn rơi cần gắn với nhóm sinh vật hoặc encounter phù hợp. Boss Core Fragment nên có cách đảm bảo tiến trình thông qua lần hạ đầu hoặc hợp đồng, thay vì bắt người chơi phụ thuộc hoàn toàn vào RNG.

## 10.2. Nguyên liệu nhặt trong rương/điểm khám phá
- Research Notes
- Sealed Skill Record
- Resonance Analysis Report
- Facility Access Card
- Incident Log
- Anomalous Sample
- Device Blueprint
- Sealed Transit Case
- Calibration Journal
- Hunter Credential

**Nguyên tắc:** rương ở phòng nghiên cứu nên thiên về hồ sơ, thiết bị và mẫu vật; rương ở khu nguy hiểm có thể chứa nguyên liệu hiếm hơn. Không để item tiến trình quan trọng chỉ xuất hiện ở một rương duy nhất.

## 10.3. Nguyên liệu khai thác từ quặng/block
- Raw Mana Crystal
- Conductive Ore Chunk
- Storm Crystal
- Aquatic Crystal
- Stabilite Fragment
- Spatial Crystal Shard
- Raw Umbral Iron
- Growth Crystal Shard
- Distortion Fragment
- Energy Stone Fragment

**Nguyên tắc:** xác định biome, chiều cao, công cụ tối thiểu, Silk Touch, Fortune và điều kiện sinh quặng trong tài liệu world generation riêng.

## 10.4. Nguyên liệu chế từ nguyên liệu khác
- Refined Mana Crystal
- Conductive Alloy
- Resonance Core
- Mana Cell
- Crystal Powder
- Resonance Stabilizer
- Conductive Plate
- Resonance Filament
- Purification Compound
- Recovered Core Fragment
- Conduction Assembly
- Raw Mana Crystal

**Nguyên tắc:** recipe cần có mục đích và đường nâng cấp rõ. Tránh tạo nhiều nguyên liệu trung gian chỉ để kéo dài thời gian farm.

---

# 11. Quy tắc tương thích và cân bằng

## 11.1. Item không thay thế progression
- Có vũ khí chuyên hệ không đồng nghĩa người chơi sở hữu hệ đó.
- Item có thể sửa đổi kỹ năng đã học nhưng không tự cấp quyền dùng kỹ năng bị khóa.
- Cộng hưởng sâu cần điều kiện tương thích, cấp kỹ năng, cảnh giới hoặc tiến trình phù hợp.

## 11.2. Quy tắc tài nguyên
- Vật liệu cơ bản nên có nhiều nguồn thu thập hợp lý.
- Vật liệu boss cần có phần thưởng bảo đảm hoặc tiến trình hợp đồng để giảm bế tắc do RNG.
- Máy đào tự động không được tạo tài nguyên ma pháp vô hạn.
- Các vật phẩm tiêu hao có tác động lớn phải có giới hạn stack, cooldown hoặc thời gian sử dụng phù hợp.

## 11.3. Quy tắc multiplayer
- Server xác thực quyền sở hữu, điều kiện dùng, hiệu ứng, durability, loot và kết quả chế tạo.
- Client chỉ hiển thị texture, tooltip, animation và VFX.
- Loot phải được giải quyết đúng một lần; tránh nhân đôi vật phẩm khi packet lặp hoặc reconnect.
- Các hiệu ứng cộng dồn cần cap và quy tắc thay thế rõ ràng.

---

# 12. Những trường cần hoàn thiện trước khi triển khai

1. Xác nhận tên/ID chính thức cho các item hiện chỉ có tên ví dụ.
2. Chốt các loại mob, boss và encounter có thể rơi nguyên liệu.
3. Chốt quặng, phân bố thế giới, công cụ khai thác và quy tắc drop.
4. Chốt recipe, trạm chế tạo, chi phí, độ hiếm và nguồn thay thế.
5. Chốt slot trang bị và giới hạn cộng hưởng.
6. Chốt giá trị hồi mana/hồi máu, thời lượng, cooldown và hiệu ứng phụ.
7. Tạo texture PNG riêng cho từng item cần hiển thị trong game; không gộp nhiều icon vào một PNG nếu mục tiêu là item texture riêng.
8. Đánh dấu trạng thái triển khai theo từng item: `planned`, `implemented`, `tested`, `balanced`.

## 13. Quy ước trạng thái item

| Trạng thái | Ý nghĩa |
|---|---|
| `planned` | Đã có trong catalog nhưng chưa triển khai |
| `implemented` | Đã có item và logic cơ bản trong mod |
| `tested` | Đã kiểm thử chức năng và các trường hợp lỗi chính |
| `balanced` | Đã qua playtest và thông số được chấp nhận cho phiên bản mục tiêu |

**Kết luận:** Đây là catalog nền gồm 80 item duy nhất để mở rộng Arcana World. Những item được ghi `[DOC]` dựa trên tên hoặc ý tưởng đã xuất hiện trong tài liệu đầu vào; những item ghi `[ĐỀ XUẤT]` là phần mở rộng cần được duyệt và cân bằng trước khi xem là quyết định chính thức.
