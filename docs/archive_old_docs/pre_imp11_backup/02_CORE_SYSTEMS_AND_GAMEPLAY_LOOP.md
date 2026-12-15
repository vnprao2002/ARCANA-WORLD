# ARCANA WORLD — TỔNG QUAN TÍNH NĂNG, VÒNG LẶP GAMEPLAY & TIẾN TRÌNH TU LUYỆN
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Chuẩn thiết kế:** Blueprint Restructuring Version 1.1 — Draft

---

## 1. TRIẾT LÝ THIẾT KẾ: "VANILLA-FIRST SANDBOX SURVIVAL"

Arcana World giữ trọn vẹn bản sắc của một tựa game Modern Supernatural RPG, Sandbox Survival và Cosmic Horror đô thị:
1. **Bảo Tồn Bản Sắc Minecraft:** Ma pháp và công nghệ Magitech không thay thế vòng lặp sinh tồn cơ bản mà trở thành đòn bẩy nâng tầm trải nghiệm sandbox: khai khoáng, xây dựng căn cứ, chế tạo công cụ và đối đầu với hiểm nguy bóng đêm.
2. **Ngân Sách Sức Mạnh Chia Sẻ (Shared Power Budget):** Không một hệ thống đơn lẻ nào (kỹ năng, cảnh giới, vũ khí, enchant, nghề nghiệp) được phép cung cấp sức mạnh áp đảo hoàn toàn. Mọi chỉ số tiến trình phải phối hợp và chịu sự kiểm soát cân bằng chung.
3. **Phân Định Rõ Ràng Các Trục Tiến Trình:** Tách bạch tuyệt đối giữa Thể Lực Bản Thể, Sự Lĩnh Hội Hệ Nguyên Tố và Kỹ Năng Thực Chiến để không tạo ra sự trùng lặp phần thưởng hay tăng trưởng sát thương mất kiểm soát.

---

## 2. VÒNG LẶP GAMEPLAY 4 GIAI ĐOẠN (THE 4-STAGE CORE LOOP)

```
┌────────────────────────────────────────────────────────────────────────┐
│                   GIAI ĐOẠN 1: KHAI THÁC & SINH TỒN CƠ BẢN             │
│ • Khai thác quặng Vanilla (Than, Sắt, Vàng, Kim Cương, Deepslate).    │
│ • Thu thập 5 Quặng Nguyên Tố Hiếm tại các tầng địa chất đặc thù.       │
│ • Canh tác nông nghiệp, đốn gỗ, xây dựng căn cứ an toàn.               │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Nông sản, Quặng thô, Gỗ
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│                   GIAI ĐOẠN 2: KINH TẾ ĐÔ THỊ & HỢP ĐỒNG SĂN           │
│ • Giao dịch quặng và chiến lợi phẩm tại Cây ATM Ma Pháp Đô Thị.        │
│ • Nhận hợp đồng tuần tra, săn quái từ Bảng Nhiệm Vụ Điện Tử.          │
│ • Tích lũy tiền tệ Arcana Credit (₳), danh tiếng phe phái.             │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Tiền ₳, Linh Hạch, Danh tiếng
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│               GIAI ĐOẠN 3: MAGITECH, RÈN ĐÚC & TU LUYỆN CHỦ ĐỘNG       │
│ • Vận hành Lò Nung Cao Tần, rèn vũ khí trên Đe Thủy Lực có phụ gia.    │
│ • Nấu Đan Dược Đột Phá tại Máy Ly Tâm Hóa Dược.                        │
│ • Thực hành 4 Phương Thức Tu Luyện (Môi trường, Thực chiến, Thiền định)│
│ • Vượt qua Thử Thách Đột Phá (Lôi Kiếp, Tâm Ma) để thăng cảnh giới.    │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Vũ khí T1-T6, Cảnh giới cao, Kỹ năng
                                    ▼
┌────────────────────────────────────────────────────────────────────────┐
│                 GIAI ĐOẠN 4: ĐỘT KÍCH VẾT NỨT & CHINH PHỤC ĐẠI TRÙM    │
│ • Đột kích Trial Chambers biến dị 1.21.1, Trạm nghiên cứu ngầm bỏ hoang│
│ • Thâm nhập Cổng Vết Nứt (Rift Tier 1-5), đối đầu Mini-Boss & World Boss│
│ • Thu thập Cổ Vật, Thỏi Hỗn Mang, Khuôn Đúc Cổ để mở hệ tối thượng.    │
└───────────────────────────────────┬────────────────────────────────────┘
                                    │ Mở khóa Cụm Hệ Mới & Đột Phá Đỉnh Cao
                                    └────────────────────────────────────┘
```

---

## 3. BA TRỤC TIẾN TRÌNH ĐỘC LẬP (THREE INDEPENDENT PROGRESSION SYSTEMS)

Để loại bỏ hoàn toàn việc các hệ thống dẫm chân lên nhau, nhân vật phát triển theo 3 trục độc lập với chức năng được phân định ranh giới nghiêm ngặt:

```
                            TIẾN TRÌNH NHÂN VẬT TỔNG
                                        │
        ┌───────────────────────────────┼───────────────────────────────┐
        ▼                               ▼                               ▼
[ 1. LINH HẢI BẢN THỂ ]      [ 2. CẢNH GIỚI NGUYÊN TỐ ]       [ 3. THÔNG THẠO HỆ ]
 (Core Mana Realm)            (Elemental Realm)                (School Mastery)
 • Trọng tâm: Cơ thể & Mana   • Trọng tâm: Kỹ thuật hệ         • Trọng tâm: Độ thuần thục
 • Quyết định: Max Mana, hồi  • Quyết định: Mở khóa chiêu      • Quyết định: Hiệu suất mana,
   mana, số slot loadout,       cao cấp, biến thể chiêu,         sát thương chuẩn mực,
   sức chịu áp lực Vết Nứt.     thử thách nguyên tố.             nhánh chuyên môn hóa.
```

### 3.1. Trục 1: Linh Hải Bản Thể (Core Mana Realm)
Đại diện cho sự phát triển của thể chất và dung tích bể chứa kinh mạch bên trong người chơi. Toàn bộ các hệ ma pháp đều tiêu thụ chung bể Mana này.

- **Trách nhiệm chính:** Tăng dung lượng Mana, độ ổn định tài nguyên và khả năng sinh tồn cơ bản.
- **Quy tắc cân bằng:** **Không cung cấp trực tiếp các chỉ số tăng sát thương toàn năng.** Các hiệu ứng sinh tồn như nhìn trong đêm hay giảm sát thương nổ phải có giới hạn cụ thể, không tạo ra sự bất tử vĩnh viễn.

| Cảnh Giới | Tên Cảnh Giới | Max Mana | Hồi Ngoài Giao Tranh | Hồi Trong Giao Tranh | Mở khóa bộ kỹ năng của hệ đang chọn | Thử Thách Đột Phá |
| :---: | :--- | :---: | :---: | :---: | :--- | :--- |
| **1** | **Khai Mạch** | 100 | 1.5/s | 0.5/s | 1 ô kỹ năng thường | Uống `meridian_opening_pill` khai thông mạch |
| **2** | **Ngưng Ấn** | 250 | 2.5/s | 1.0/s | 2 ô kỹ năng thường | Uống `condensation_seal_pill` + Ngưng tụ đan điền |
| **3** | **Lập Văn** | 450 | 4.0/s | 1.8/s | 3 ô thường + 1 ô Ultimate | Uống `inscription_rune_pill` + Thiền định 3 phút |
| **4** | **Dựng Vực** | 800 | 6.5/s | 2.8/s | Giữ 3 ô thường + 1 Ultimate; mở 1 slot kỹ năng vũ khí | Uống `domain_expansion_pill` + **LÔI KIẾP 3 ĐỢT** |
| **5** | **Thiên Biến** | 1500 | 10.0/s | 4.0/s | Giữ 3 ô thường + 1 Ultimate; mở rộng quyền kiểm soát Vết Nứt | Uống `metamorphic_evolution_elixir` + Diệt 1 Mini-Boss |
| **6** | **Pháp Tắc** | 3000 | 15.0/s | 6.0/s | Giữ 3 ô thường + 1 Ultimate; không tự động mở Ultimate thứ hai | Lĩnh hội `law_comprehension_tome` + **ĐỘ KIẾP TÂM MA** |

> [!IMPORTANT]
> **Quy Tắc Quản Lý Mana & Hồi Phục Thực Chiến:**
> - Tách biệt rõ ràng giữa **Tốc độ hồi phục Ngoài Giao Tranh (Out-of-Combat)** và **Trong Giao Tranh (In-Combat)**. Khi thi triển kỹ năng tốn kém, quá trình hồi Mana bị trễ 2.0 giây (Regen Delay).
> - **Một Ultimate cho mỗi bộ hệ đang chọn:** Người chơi chỉ có một ô Ultimate trong bộ kỹ năng của hệ hiện tại. Không tự động mở Ultimate thứ hai ở Pháp Tắc; ưu tiên đổi hệ bằng vòng chọn thay vì xếp chồng nhiều Ultimate lên cùng một thanh.

### 3.2. Trục 2: Cảnh Giới Nguyên Tố (Elemental Realm)
Thể hiện mức độ thấu hiểu của người chơi đối với từng hệ ma pháp độc lập:
- Được phân chia theo 4 Cụm Bậc (Tier 1 đến Tier 4).
- Quyết định việc người chơi có đủ tư cách học các kỹ thuật cao cấp của hệ đó hay không.
- Một người chơi có thể đạt Linh Hải Cấp 6 nhưng nếu mới thức tỉnh hệ Lôi, Cảnh Giới Lôi vẫn ở bậc Khai Mạch và chỉ được phép thi triển các kỹ năng cơ bản của Lôi hệ.

### 3.3. Trục 3: Độ Thông Thạo Kỹ Năng (School Mastery — Lv 1 đến Lv 1000)
Thể hiện sự thuần thục và kinh nghiệm thực chiến với từng hệ nguyên tố. Được chuẩn hóa theo mô hình tăng trưởng có giới hạn (Bounded Growth), không tăng sát thương vô hạn (xem chi tiết tại Tài liệu 03).


### 3.4. Thức Tỉnh Bẩm Sinh & Thức Tỉnh Bổ Sung (Multi-School Awakening)

Một nhân vật có thể sở hữu từ 1 đến tối đa **5 hệ nguyên tố**. Số hệ và loại hệ không do người chơi tự chọn hoàn toàn.

**Thức tỉnh bẩm sinh**
- Khi bắt đầu nhân vật/đạt mốc thức tỉnh đầu tiên, hệ thống xác định ngẫu nhiên số lượng hệ và sau đó chọn ngẫu nhiên từng hệ trong danh sách 17 hệ.
- Các tỷ lệ đã nêu trong định hướng hiện tại: 2 hệ = 2%; 3 hệ = 1%; 4 hệ = 0.5%; 5 hệ có tỷ lệ thấp hơn nữa nhưng chưa chốt.
- Tỷ lệ 1 hệ là phần xác suất còn lại sau khi chốt đủ tỷ lệ 2–5 hệ. Bảng xác suất chưa được xem là hoàn chỉnh cho đến khi tổng bằng 100%.
- Không được cấp trùng một hệ cho cùng nhân vật.

**Thức tỉnh bổ sung tại thành phố**
- Thành phố lớn có cơ sở/máy Thức Tỉnh Cộng Hưởng do tổ chức đô thị quản lý.
- Người chơi trả Arcana Credit (₳) và nộp vật liệu cộng hưởng để thử thức tỉnh thêm một hệ mới.
- Giới hạn cứng: tối đa 5 hệ/nhân vật; máy không cho phép thử thêm khi đã đạt giới hạn.
- Tỷ lệ thành công, chi phí theo lần, danh sách vật liệu, hậu quả thất bại và khả năng bảo đảm thành công hiện **chưa chốt**; không tự giả định trong implementation.
- Máy chỉ chọn trong các hệ người chơi chưa sở hữu, trừ khi sau này có thiết kế riêng cho tái cấu trúc hệ.

### 3.5. Tu luyện khi sở hữu nhiều hệ

- Số hệ sở hữu càng nhiều thì tiến trình tu luyện càng dài; mục tiêu là tạo đánh đổi về chiều rộng phát triển, không trực tiếp giảm sát thương kỹ năng.
- Mốc đã được nêu: nhân vật sở hữu 2 hệ cần thời gian tu luyện tương đương **1.5 lần** nhân vật 1 hệ để đạt cùng mốc.
- Công thức mở rộng cho 3–5 hệ chưa được xác nhận. Công thức tuyến tính `T(n) = T(1) × [1 + 0.5 × (n - 1)]` có thể dùng làm phương án thử nghiệm, không phải thông số đã chốt.
- Cần quyết định hệ số áp dụng vào School Mastery, Elemental Realm hay toàn bộ tu luyện. Khuyến nghị ban đầu: áp dụng cho tiến trình phát triển từng hệ; không nhân hệ số vào Core Realm, sinh tồn, chế tạo hoặc tiến độ thế giới.

### 3.6. Vòng Chọn Hệ (Elemental Selection Wheel)

- Giữ phím mở vòng chọn (phím đề xuất `T`) để mở radial wheel, lấy cảm hứng từ vòng chọn vũ khí GTA V. **Lưu ý:** `T` mặc định mở chat trong Minecraft; keybind phải remappable và cần xử lý xung đột (hoặc đổi phím chat / chọn phím mặc định khác).
- Vòng chỉ hiển thị các hệ đã thức tỉnh; rê chuột chọn hệ và thả `T` để xác nhận.
- Khi đổi hệ, bộ kỹ năng đang hiển thị đổi thành 3 skill thường + 1 Ultimate của hệ đó.
- Nội tại của hệ đang chọn mới được phép kích hoạt. Nội tại của các hệ không được chọn không tiếp tục tích lũy/kích hoạt.
- Mana dùng chung. Cooldown được lưu theo từng Skill ID và không bị đặt lại khi đổi hệ.
- Không đổi hệ giữa lúc cast; thời gian chuyển hệ dự kiến 0.5 giây, cần kiểm thử.
- Hiệu ứng đã kích hoạt có thể tồn tại hết thời lượng sau khi đổi hệ, nhưng không được dùng để chồng nhiều nội tại cùng loại.

---

## 4. BỐN PHƯƠNG THỨC TU TẬP THỰC TẾ & CƠ CHẾ CHỐNG AFK

Tu luyện trong Arcana World khuyến khích khám phá thế giới sandbox và hành động chủ động, nghiêm cấm việc treo máy (AFK) để tích lũy sức mạnh.

### 4.1. Bốn Phương Thức Tu Tập Bổ Trợ
1. **Tu Luyện Môi Trường (Environmental Cultivation):**
   - Hấp thụ năng lượng tại các địa hình đặc thù: Đứng kề hồ dung nham tầng sâu (Hỏa), ngụp lặn thám hiểm rãnh biển sâu (Thủy), khai thác quặng kề Bedrock (Thổ), đứng trên đỉnh núi cao tuyết phủ (Phong), thám hiểm rừng rậm/Lush Caves (Mộc), đón dông bão (Lôi).
2. **Tu Luyện Thực Chiến (Combat Cultivation):**
   - Đánh bại quái vật dị biến, sinh vật nguyên tố, tham gia đóng Cổng Vết Nứt và hạ gục Mini-Boss.
   - Hình nhân luyện võ (`spirit_training_dummy`) hỗ trợ đo DPS và luyện chuỗi combo nhưng bị giới hạn mức trần kinh nghiệm mỗi ngày để tránh cày cuốc thụ động.
3. **Tu Luyện Thiền Định (Meditation Cultivation):**
   - Ngồi trên **Bồ Đoàn Thiền Định** (`cultivation_meditation_mat`), có thể đốt thêm Nhang Tụ Khí hoặc uống Trà Ngộ Đạo.
   - Thiền định giúp hồi Mana nhanh chóng và tăng hiệu suất tích lũy Mastery trong thời gian ngắn, nhưng **chịu cơ chế suy giảm hiệu suất (Diminishing Returns) nếu ngồi liên tục quá 5 phút**.
4. **Tu Luyện Chuyên Biệt (Specialized Cultivation):**
   - Sử dụng các vật phẩm hỗ trợ cao cấp, sách cổ ngộ đạo, hoàn thành các thử thách nguyên tố trong Trial Chambers.

### 4.2. Cơ Chế Chống Treo Máy (Anti-AFK Cultivation Engine)
- **Kiểm tra hành động chủ động:** Người chơi đứng yên một chỗ trong môi trường nguyên tố mà không di chuyển, đào quặng hoặc tương tác sẽ ngừng nhận kinh nghiệm sau 60 giây.
- **Suy giảm lợi tức lặp lại:** Lặp lại một hành động đơn lẻ (ví dụ chỉ đứng yên chịu sét) sẽ bị giảm 50% kinh nghiệm sau mỗi lần và chạm đáy 0 EXP.
- **Toàn bộ tiến trình tu luyện được lưu trữ và kiểm thực phía Server (Server-Authoritative):** Người chơi offline hoặc ngắt kết nối không tích lũy kinh nghiệm tu luyện vô hạn.

---

## 5. CƠ CHẾ ĐỘT PHÁ CẢNH GIỚI (BREAKTHROUGH SYSTEM)

Đột phá là những cột mốc sinh tử quan trọng, đòi hỏi sự chuẩn bị kỹ lưỡng:

```
┌────────────────────────────────────────────────────────────────────────┐
│                   QUY TRÌNH ĐỘT PHÁ CẢNH GIỚI CHUẨN                    │
│                                                                        │
│ 1. Đạt 100% Tiến Trình Tu Luyện của Cảnh Giới hiện tại                │
│ 2. Chuẩn bị Đan Dược Đột Phá tương ứng (Dược phẩm đóng vai trò hỗ trợ)│
│ 3. Lựa chọn địa điểm an toàn, chuẩn bị bình hồi máu, vật phẩm phụ trợ  │
│ 4. Kích hoạt Đột Phá ──> Đối mặt với THỬ THÁCH ĐỘ KIẾP                │
│ 5. Kết quả:                                                            │
│    • THÀNH CÔNG: Thăng cảnh giới, mở rộng Max Mana và quyền năng mới.  │
│    • THẤT BẠI: Nhận trạng thái "Tổn Thương Kinh Mạch" (suy yếu tạm     │
│      thời), không mất trang bị, có thể chuẩn bị lại để thử lại.        │
└────────────────────────────────────────────────────────────────────────┘
```

### 5.1. Thử Thách Đột Phá Từng Cảnh Giới
- **Khai Mạch (Cấp 1):** Uống `meridian_opening_pill` tại nơi yên tĩnh. Kinh mạch đả thông, không có rủi ro chiến đấu.
- **Ngưng Ấn (Cấp 2):** Uống `condensation_seal_pill`. Người chơi phải giữ vững vòng tuần hoàn năng lượng trong 30 giây trong khi bị nhiễu loạn luồng khí.
- **Lập Văn (Cấp 3):** Uống `inscription_rune_pill`. Khắc họa trận pháp nội thể trên Bồ Đoàn Thiền Định có thắp Nhang Định Thần.
- **Dựng Vực (Cấp 4 — Lôi Kiếp Giáng Lâm):**
  - Mây giông đỏ tía tích tụ trên đỉnh đầu. **3 Đợt Sét Đánh Thiên Kiếp** giáng xuống cách nhau 4 giây.
  - Người chơi phải chủ động dựng rào chắn, mặc giáp cách điện hoặc uống thuốc bổ trợ để sống sót.
- **Thiên Biến (Cấp 5 — Dị Thể Biến Đổi):**
  - Uống `metamorphic_evolution_elixir` và bắt buộc phải tham gia tiêu diệt thành công ít nhất 1 Mini-Boss Vết Nứt để tế luyện thể phách bằng huyết tinh năng lượng.
- **Pháp Tắc (Cấp 6 — Thử Thách Tâm Ma Hư Không):**
  - Đọc `law_comprehension_tome`. Một ảo ảnh Tâm Ma phản chiếu chính người chơi (mang trang bị, lượng máu và kỹ năng tương đương) xuất hiện.
  - Người chơi phải chiến thắng chính mình trong vòng 90 giây để hoàn tất đắc đạo.

### 5.2. Hậu Quả Khi Đột Phá Thất Bại & Cơ Chế Phục Hồi
- Nếu bị đánh gục trong lúc chịu Lôi Kiếp hoặc thua Tâm Ma, người chơi **không bị xóa nhân vật hay mất sạch đồ đạc**.
- Người chơi nhận debuff **"Nghịch Chuyển Kinh Mạch" (Mana Backlash)** trong 10 phút: Tốc độ hồi Mana giảm 50%, không thể tiếp tục đột phá cho đến khi uống Nước Nấu Canh Dưỡng Thể (`meridian_nourishing_broth`) hoặc ngâm mình trong Muối Khoáng Tĩnh Tâm (`soul_soothing_bath_salts`).
