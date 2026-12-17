# ARCANA WORLD — TÀI LIỆU LORE, THẾ GIỚI QUAN & XUNG ĐỘT THẾ LỰC (01_GAME_LORE_AND_WORLD_SETTING)

> **OAD-R2-02 / Remake precedence — 2026-12-15:** Last Stand chỉ là shield sau nonfatal threshold crossing. Fatal chain: **Light → Phoenix → Vanilla Totem → Death**. Mô tả cũ có Last Stand trong chuỗi chí tử đã bị thay thế. Với remake, dùng TC-05 schema221/world mới và TC-04 protocol1; schema220/alias migration cũ chỉ là reference. Authority hiện hành: `docs/DEVELOPMENT_ROADMAP.md` và SSOT chuyên ngành; không khôi phục hợp đồng Remake đã xóa. Không coi báo cáo DOC/STATIC lịch sử là runtime acceptance.

## R1A — Owner Approved, 2026-12-15

Owner đã duyệt `OAD-R1A-01`..`08` trong `DESIGN_DECISION_LOG.md`; các quyết định này supersede những đoạn cũ trái nội dung tương ứng, kể cả đoạn đang mang nhãn LOCKED. Tham chiếu catalog bằng registry ID; số thứ tự chỉ phục vụ tra cứu. Đây là phê duyệt thiết kế/phạm vi, chưa phải runtime validation.

Phoenix30%/1bùa/ICDriêng900s; collar5blocks/15HPphút/nonstack; insurance500₳ (STARTING_VALUE), atomic once; dual-beastLv100/khác vai trò/1.35x; arenaALIVE/DOWNED/DEAD/OBSERVER với1revive3.5s/35%mana/40%HP; lifesaving3nguồn/200ticks grace/ICDriêng; LastStand shield riêng theo OAD-R2-02; taming2.5s/1.5s; phát triển world mới, giữ saves/aliases. Các policy phụ chưa duyệt vẫn TBD và không được mã hóa thành mặc định ẩn. Chi tiết và phạm vi chặn xem `docs/remake/TECHNICAL_CONTRACT.md` từ repository root.
**Phiên bản tài liệu:** 2.2.0 — Implementation Ready Baseline  
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Trạng thái Thiết kế (Design Status):** `LOCKED`  
**Trạng thái Thông số (Parameter Status):** `FINAL` (cho các trần cứng & khung Standing `-1000..+3000`) · `STARTING_VALUE` (cho chỉ số phần thưởng nhiệm vụ & kinh tế khởi điểm)  
**Trạng thái Triển khai (Implementation Status):** `SPEC_READY (DOC_VALIDATED / STATIC_VALIDATED — PENDING RUNTIME IMPLEMENTATION)`

---

## 1. MỤC ĐÍCH & PHẠM VI TÀI LIỆU (DOCUMENT PURPOSE & SCOPE)

- **Mục đích:** Thiết lập nền tảng thế giới quan (Worldbuilding), lịch sử hình thành Mạch Nguyên qua 5 thời kỳ, quy luật vũ trụ học 3 lớp kiến thức, cấu trúc xã hội ma pháp hiện đại, ma trận đặc tả toàn diện bốn đại thế lực, hệ thống Danh tiếng Phe phái (`Faction Standing`), khung nhiệm vụ (`Quest Framework`), danh mục phân phối Lore (`Lore Delivery Registry`) và giải thích **lý do tồn tại về mặt cốt truyện cho toàn bộ các cơ chế gameplay** (**28 Vũ khí (10 Archetypes)**, **17 Công cụ sinh tồn**, **38 Phụ gia Magitech (7 nhóm)**, **216 Vật phẩm (`001`–`216`)**, **19 Khối máy móc/chức năng**, **5 Mô-đun nâng cấp máy**, **Linh Thú (`Spirit Beast`)**, Quặng nguyên tố, Thức tỉnh đa hệ, Vết Nứt và Đại Trùm).
- **Phạm vi:** Áp dụng cho thiết kế nhiệm vụ, hội thoại NPC, kiến trúc công trình đô thị/hầm ngục, văn bản mô tả vật phẩm (Item Lore/Tooltips) và âm hưởng nghệ thuật (Public Modern Magic + Modern Cosmic Horror).

---

## 2. TRIẾT LÝ BỐI CẢNH: MA PHÁP CÔNG KHAI & KINH DỊ ĐÔ THỊ HIỆN ĐẠI

### 2.1. Ma Pháp Công Khai Trong Xã Hội Hiện Đại (Public Modern Magic) — `PRESERVED`
Trong Arcana World, ma pháp không phải là truyền thuyết cổ tích ẩn giấu trong những tòa lâu đài trung cổ. Nhân loại đã bước vào kỷ nguyên công nghiệp hóa siêu nhiên:
1. **Tính Phổ Quát:** Cư dân thành thị coi nguồn năng lượng **Mạch Nguyên (Arcane Veins)** như điện năng hay sóng từ trường. Kỹ sư dùng Hỏa hệ để hàn hợp kim cao tần; bác sĩ dùng Quang/Trị Liệu để tái tạo mô tế bào; lực lượng an ninh dùng Thổ hệ dựng khiên chống bạo loạn.
2. **Tính Thể Chế Hóa:** Quyền năng ma pháp được đăng ký trên **Thẻ Căn Cước Số Hóa (`arcanaworld:arcana_id_card`)**, phân hạng giấy phép hành nghề từ Rank D đến Rank S, chịu sự quản lý của luật pháp đô thị và giao dịch bằng đồng tiền tín dụng toàn cầu **Arcana Credit (₳)**.
3. **Bí Ẩn Cốt Lõi:** Câu hỏi lớn nhất của thế giới không phải là *"Ma thuật có thật hay không?"*, mà là: *Mạch Nguyên thực sự rò rỉ từ đâu? Ai đang đứng sau các dự án vũ khí hóa sinh vật dị biến, và cái giá phải trả khi con người cố tình mở rộng Vết Nứt là gì?*

### 2.2. Kinh Dị Hiện Đại Từ Khoa Học & Quyền Lực (Modern Cosmic Horror) — `PRESERVED`
Nỗi ám ảnh trong Arcana World khởi nguồn từ sự bất thường xuất hiện ngay giữa đời sống văn minh:
- **Kinh Dị Công Nghệ (Technological Anomaly):** Camera an ninh ghi lại những thực thể không tồn tại trong phổ ánh sáng mắt thường; máy đo tần số Mạch Nguyên báo số liệu âm vô cực; thang máy trong các tòa nhà nghiên cứu đôi khi trôi xuống những tầng hầm không hề có trên bản vẽ xây dựng.
- **Kinh Dị Sinh Học (Bio-Magitech Horror):** Các sự cố rò rỉ năng lượng tại phòng thí nghiệm ngầm biến động vật và xác chết thành các thể đột biến nửa thịt xương, nửa vi mạch silicon và tinh thể khoáng thạch.
- **Sự Lạnh Lùng Của Tổ Chức:** Các tập đoàn tài phiệt sẵn sàng niêm phong cả một ga tàu điện ngầm đang có người hoặc bỏ mặc một khu mỏ sập chỉ để thu thập số liệu thực chiến của quái vật dị biến.

### 2.3. Bảng Timeline Lịch Sử 5 Thời Kỳ (Historical Timeline — 5 Eras) — `LOCKED`

| Thời Kỳ | Niên Độ Lore | Sự Kiện Trọng Tâm | Các Thế Lực Liên Quan | Di Chứng Còn Tồn Tại Trong Thế Giới Gameplay Hiện Tại |
| :--- | :---: | :--- | :--- | :--- |
| **1. Trước Đại Vết Nứt**<br>*(Pre-Fracture Era)* | Năm `-120` đến `0 AF` | Nền văn minh công nghiệp hậu kỳ đạt giới hạn năng lượng hóa thạch. Các dự án khoan sâu địa chất và máy gia tốc hạt ngầm vô tình chạm tới màng ngăn chiều không gian ở tầng Bedrock `-64m`. | Liên minh Khoa học Tiền thân (tiền thân của *Aether Dynamics* & *Apex Biotech*). | Các di tích hầm ngầm bê tông cốt thép cũ, hệ thống đường sắt ngầm nguyên thủy và những tàn tích phòng thí nghiệm sâu dưới lòng đất. |
| **2. Thời Điểm Đại Vết Nứt**<br>*(The Great Fracture)* | Năm `0 AF`<br>*(Năm Khởi Nguyên)* | Màng không gian nứt vỡ đồng loạt từ đỉnh núi `+256m` xuống tầng đá gốc `-64m`. Sóng xung kích năng lượng nguyên thủy tràn ngập Overworld trong 72 giờ đen tối; nhiều đô thị sụp đổ hoặc bị nuốt vào các túi không gian dị thường. | Chính quyền khẩn cấp các đô thị sống sót; các đội cứu hộ bán quân sự đầu tiên. | Các vết rách không gian (Rift Tier 1–5), vùng quần xã dị biến (`Corrupted Biomes` chiếm `< 12%` diện tích Overworld), và `Corrupted Trial Chambers`. |
| **3. Phát Hiện Mạch Nguyên**<br>*(Arcane Vein Discovery)* | Năm `01 AF` – `18 AF` | Nhân loại phát hiện dòng năng lượng rò rỉ từ Vết Nứt kết tinh trong địa tầng thành **5 Quặng Nguyên Tố Cơ Bản** và kích發 đột biến sinh học mở ra **Linh Hải Bản Thể** trong cơ thể người lẫn động vật hoang dã. | Các đoàn thám hiểm mỏ tự do, những người thức tỉnh thế hệ đầu và các nhóm buôn lậu sơ khai (*tiền thân The Veil*). | Sự phân bố địa tầng của `ember_ore`, `aquamarine_ore`, `terran_ore`, `verdant_ore`, `gale_quartz_ore`; sự xuất hiện của **Linh Thú (`Spirit Beast`)** và quái vật nhiễm Mạch Nguyên. |
| **4. Thể Chế Hóa Ma Pháp & Magitech**<br>*(Institutionalization Era)* | Năm `19 AF` – `55 AF` | Thành lập **Hội Thợ Săn Đô Thị**, ban hành hệ thống **Thẻ Căn Cước Số Hóa (`arcana_id_card`)** và đồng tiền **Arcana Credit (₳)**. Bộ 3 máy Magitech (`induction_smelter`, `hydraulic_densifier`, `alchemical_centrifuge`) và **Buồng Tái Cấu Trúc Cộng Hưởng (`resonance_chamber`)** được thương mại hóa. | **Hội Thợ Săn**, **Radical Research Syndicates**, **The Veil Society**, **Neutral Brokers**. | Trụ sở Hội Thợ Săn, Viện Thức Tỉnh Cộng Hưởng, Cây ATM (`arcana_terminal`), mạng lưới **19 Khối máy móc/chức năng**, **5 Mô-đun nâng cấp máy**, và **38 Phụ gia Magitech (7 nhóm)**. |
| **5. Thời Kỳ Gameplay Hiện Tại**<br>*(Present Gameplay Era)* | Năm `56 AF` – Nay | Áp suất Mạch Nguyên toàn cầu tăng đột biến; các Vết Nứt Cấp 4–5 bắt đầu ổn định thành Đấu Trường Đại Trùm. Xung đột ngầm giữa 4 đại thế lực lên tới đỉnh điểm quanh quyền kiểm soát cổ vật Hỗn Mang và sinh vật thí nghiệm. | Cả 4 Đại Thế Lực + **Người Chơi** (Thợ Săn độc lập vừa đăng ký thẻ căn cước). | Toàn bộ vòng lặp sinh tồn 4 giai đoạn, hệ thống nhiệm vụ nhánh đối nghịch, các cuộc đột kích `Derelict Research Station`, `Sealed Metro Station` và `Rift Boss Arenas`. |

---

## 3. KHỞI NGUYÊN VŨ TRỤ HỌC & CƠ SỞ SINH HỌC CỦA TU LUYỆN

### 3.1. Sự Kiện "Đại Vết Nứt" (The Great Fracture) & Mạch Nguyên
Sau sự kiện địa chấn không gian mang tên **Đại Vết Nứt**, những vết rách chiều không gian xuất hiện rải rác từ đỉnh núi cao $+256\text{m}$ xuống tận tầng đá gốc Bedrock $-64\text{m}$. Dòng chảy năng lượng nguyên thủy tràn vào Overworld tạo nên **Mạch Nguyên**:
- **Hình thành Quặng Nguyên Tố (Vì sao phải đi đào mỏ?):** Khi Mạch Nguyên thấm qua địa tầng, nó biến đổi các mạch khoáng chất tự nhiên theo điều kiện nhiệt độ và áp suất địa lý: tạo thành *Hỏa Tinh Quặng (`ember_ore`)* cạnh hồ dung nham sâu, *Thủy Tinh Quặng (`aquamarine_ore`)* dưới áp lực đáy đại dương, *Thổ Tinh Quặng (`terran_ore`)* sát Bedrock, *Mộc Tinh Quặng (`verdant_ore`)* trong hang sinh học Lush Caves và *Phong Tinh Quặng (`gale_quartz_ore`)* trên đỉnh núi gió gào.
- **Vì sao cần Máy Móc Magitech?** Khoáng thạch nhiễm Mạch Nguyên có cấu trúc tinh thể siêu bền và bức xạ năng lượng thô không ổn định. Lò nung than củi truyền thống của Vanilla không đủ nhiệt lượng và áp suất để tách tạp chất; bắt buộc phải dùng **Lò Luyện Cảm Ứng (`induction_smelter`)**, **Máy Ép Thủy Lực (`hydraulic_densifier`)** và **Máy Ly Tâm (`alchemical_centrifuge`)** để tinh luyện thành hợp kim và đan dược an toàn.

### 3.2. Quy Luật Vũ Trụ Học Của Mạch Nguyên & Ma Trận Kiến Thức 3 Lớp (Cosmological Laws & 3-Layer Knowledge Matrix) — `LOCKED`

#### A. Bản Chất Vật Lý — Không Gian, Khai Thác Quá Mức & Tái Tạo Của Mạch Nguyên
1. **Bản chất đa trạng thái (Physical-Spatial Nature):** Mạch Nguyên không phải là "phép thuật tâm linh" vô hình, mà là **vật chất-năng lượng lượng tử chiều cao (Higher-Dimensional Exotic Matter-Energy)** rò rỉ qua độ chênh lệch áp suất giữa chiều không gian Hỗn Mang Nguyên Thủy (Primal Chaos) và Overworld:
   - Ở trạng thái **bức xạ tự do**, nó là dòng Mana trong khí quyển được hấp thụ qua hô hấp tu luyện và `mana_pylon_node`.
   - Ở trạng thái **kết tinh địa chất**, nó khóa vào mạng tinh thể khoáng vật tạo ra quặng nguyên tố.
   - Ở trạng thái **cộng hưởng sinh học**, nó liên kết với hệ thần kinh tạo ra Linh Hải (ở người) và lõi Linh Hạch (ở **Linh Thú (`Spirit Beast`)** / quái vật dị biến).
2. **Hậu quả khai thác quá mức (Over-Extraction Consequences):**
   - Trong Lore và thiết kế môi trường, nơi nào bị các tập đoàn Syndicate hút cạn Mạch Nguyên bằng trạm bơm công nghiệp hoặc kích nổ lõi Vết Nứt cưỡng bức sẽ xảy ra hiện tượng **Suy Sụp Độ Bền Thực Tại (Reality Attenuation)**: thực vật hóa tro xám, đá biến thành mảnh vỡ thủy tinh đen sắc nhọn, sinh vật mất kiểm soát thần kinh và xuất hiện các Vết Nứt thứ cấp rò rỉ bức xạ Hỗn Mang.
   - Trong cơ thể người, việc lạm dụng viên nén `instant_mana_capsule` liên tục trong thời gian ngắn gây hiện tượng **Bão Hòa Kinh Mạch (Meridian Saturation)**, làm giảm hiệu suất hấp thụ thuốc từ `100%` xuống `50%` và sàn `25%` trong cửa sổ `30.0s`.
3. **Khả năng tái tạo (Regeneration vs. Finite Deposits):**
   - **Năng lượng Mana khí quyển & Linh Hải:** Có khả năng **tái tạo liên tục** theo chu kỳ bức xạ nền của thế giới (tương ứng cơ chế hồi Mana tự nhiên trong/ngoài giao tranh và chu kỳ tích tụ tại Pylon).
   - **Quặng nguyên tố kết tinh trong lòng đất:** Là tài nguyên **hữu hạn theo từng mạch địa chất (Chunk)** vì cần hàng chục năm áp suất địa tầng để kết tinh lại; do đó người chơi phải mở rộng vùng thám hiểm, dấn thân vào hầm ngục hoặc tinh chế phụ phẩm bằng dây chuyền máy móc Magitech.

#### B. Ma Trận Kiến Thức 3 Lớp (Three-Layer Knowledge Matrix)
Để duy trì bầu không khí bí ẩn của *Modern Cosmic Horror* mà vẫn đảm bảo kỹ sư lập trình và người viết kịch bản không bao giờ tự mâu thuẫn lore, toàn bộ tri thức về thế giới được phân tách nghiêm ngặt thành 3 lớp:

| Chủ Đề Cốt Lõi | Lớp 1: Sự Thật Vũ Trụ Nền Tảng<br>*(Cosmic Truth — SSOT Cho Dev/Writer)* | Lớp 2: Niềm Tin & Tuyên Truyền Của 4 Phe<br>*(Factional Dogma & Propaganda)* | Lớp 3: Điều Người Chơi Khám Phá Theo Giai Đoạn<br>*(Player Discovery Progression)* |
| :--- | :--- | :--- | :--- |
| **Nguồn gốc Đại Vết Nứt** | Vết Nứt không phải thiên tai tự nhiên, mà là vết rách nhân tạo do dự án khoan xuyên màng chiều không gian *Project Ouroboros* năm `0 AF` của liên minh khoa học tiền thân. | • **Hội Thợ Săn:** Tuyên truyền đó là thiên tai địa chấn tự nhiên.<br>• **The Veil:** Tin rằng chính phủ cố tình mở cổng để thanh trừng dân số.<br>• **Syndicate:** Biết rõ hồ sơ gốc nhưng che giấu để tiếp tục khai thác.<br>• **Chợ Đen:** Không quan tâm ai gây ra, miễn là Vết Nứt sinh ra tiền. | • **Giai đoạn 1–2:** Tin là thiên tai tự nhiên qua sách hướng dẫn tân thủ.<br>• **Giai đoạn 3:** Tìm thấy nhật ký bị xóa một phần trong `Derelict Research Station`.<br>• **Giai đoạn 4:** Giải mã hộp đen tại Vết Nứt Cấp 5, biết toàn bộ sự thật về *Project Ouroboros*. |
| **Bản chất của 17 Hệ Nguyên Tố** | Cả 17 hệ đều là các bước sóng phân rã hạ cấp từ một nguồn duy nhất là **Hỗn Mang Nguyên Thủy (`Primal Chaos`)** khi đi qua bộ lọc Không-Thời Gian của Overworld. | • **Hội Thợ Săn:** Phân loại hành chính thành 4 Cụm Tier 1–4 theo mức độ nguy hiểm an ninh.<br>• **Syndicate:** Coi 17 hệ là 17 phổ năng lượng vật lý có thể số hóa và nhân bản nhân tạo. | • **Đầu game:** Hiểu 5 hệ cơ bản như quy luật tự nhiên.<br>• **Giữa game:** Dùng `resonance_chamber` nhận ra sóng não có thể điều chỉnh tần số.<br>• **Cuối game:** Thức tỉnh Không Gian/Thời Gian/Hỗn Mang, chạm tới bản nguyên Vết Nứt. |
| **Bản chất Đại Trùm Vết Nứt (Rift Bosses)** | Các Đại Trùm ở Rift Tier 3–5 không phải "quái vật xâm lược có tổ chức", mà là các **Thực Thể Miễn Dịch Của Chiều Không Gian Hoặc Chủ Thể Thí Nghiệm Đời Đầu** bị kẹt giữa hai thực tại. | • **Hội Thợ Săn:** Định danh là "Mối đe dọa cấp Thảm họa cần tiêu diệt".<br>• **The Veil:** Tôn sùng hoặc coi là chìa khóa giải phóng sức mạnh cổ đại.<br>• **Syndicate:** Coi là kho mẫu vật sống vô giá để thu hoạch lõi năng lượng. | • **Rift T1–T2:** Đối mặt như quái vật canh cổng thông thường.<br>• **Rift T3–T5:** Qua vật phẩm rơi và âm thanh môi trường trong Boss Arena, nhận ra cấu trúc cơ khí/thẻ tên nhân sự cũ còn sót lại trên cơ thể một số thực thể. |

### 3.3. Cơ Sở Sinh Học Của 3 Trục Tiến Trình & Đa Hệ — `CONFIRMED`
Khi con người tiếp xúc với Mạch Nguyên, cơ thể hình thành một hệ thống dẫn truyền năng lượng song song với hệ tuần hoàn máu:
1. **Linh Hải Bản Thể (Core Realm 1–6 — Dung Tích Cơ Thể):** Là "bể chứa" trung tâm nằm tại đan điền và tủy sống. Linh Hải quyết định tổng lượng Mana cơ thể chịu tải được và số lượng mạch kỹ năng có thể vận hành cùng lúc. Nếu cưỡng ép đột phá khi cơ thể chưa sẵn sàng, kinh mạch sẽ bị nghịch chuyển (Mana Backlash).
2. **Cảnh Giới Nguyên Tố (Elemental Realm — Tần Số Sóng Não):** Mỗi nguyên tố trong 17 hệ có một tần số cộng hưởng riêng. Đa số con người khi thức tỉnh bẩm sinh chỉ đồng điệu với **1 hệ duy nhất**; những cá thể đột biến hiếm hoi mới bẩm sinh chịu được 2–5 tần số.
3. **Vì sao Thành Phố có Viện Thức Tỉnh Cộng Hưởng (`Elemental Awakening Institute`)?** Khoa học Magitech hiện đại đã chế tạo thành công **Buồng Tái Cấu Trúc Cộng Hưởng (`resonance_chamber`)**, sử dụng xung từ trường cường độ cao và tinh thạch nguyên tố để cưỡng bức mở thêm tần số sóng não thứ 2 đến thứ 5 cho các Thợ Săn có đủ tài chính (₳), hoặc tẩy bỏ một tần số phụ bằng Huyết Thanh Tẩy Tủy (`meridian_cleansing_serum`).
4. **Cây Phả Hệ 17 Nguyên Tố (Hỗn Mang — Không Thời Gian — Vật Chất):**

```
                       [ HỖN MANG NGUYÊN THỦY (Primal Chaos) ]
                  Năng lượng phân rã nguyên sơ tại lõi Vết Nứt sâu nhất
                                         │
                   ┌─────────────────────┴─────────────────────┐
                   ▼                                           ▼
      [ KHÔNG GIAN (Spatial) ]                     [ THỜI GIAN (Chrono) ]
      Kết cấu hình học chiều không gian             Trục nhân quả và vận tốc biến thiên
                   │                                           │
                   └─────────────────────┬─────────────────────┘
                                         ▼
          [ CỤM HỆ DỊ BIẾN (TIER 3): ÁM · ÂM THANH · HUYẾT MẠCH · TRỌNG LỰC ]
                                         │
                                         ▼
           [ CỤM HỆ TRUNG CẤP (TIER 2): LÔI · BĂNG · KIM · ĐỘC · QUANG ]
                                         │
                                         ▼
          [ CỤM HỆ CƠ BẢN (TIER 1): HỎA · THỦY · THỔ · PHONG · MỘC ]
```

---

## 4. BỐN ĐẠI THẾ LỰC XÃ HỘI & XUNG ĐỘT NHIỆM VỤ (FACTIONS & QUEST CONFLICT)

Xã hội Arcana World vận hành trên thế chân vạc ngầm giữa 4 thế lực lớn, trực tiếp tạo ra hệ thống **Nhiệm Vụ Nhánh Đối Nghịch (Branching Faction Quests)** — `PRESERVED`:

```
                             [ BIẾN CỐ DỊ THƯỜNG BÙNG PHÁT ]
                                            │
         ┌──────────────────────────────────┴──────────────────────────────────┐
         ▼                                                                     ▼
[ TUYẾN HỢP PHÁP: HỘI THỢ SĂN ]                               [ TUYẾN NGẦM: THE VEIL / SYNDICATE ]
• Giao tại: Bảng Nhiệm Vụ Điện Tử (`bulletin_board`)          • Giao tại: Đài Radio Ngầm / NPC Hẻm Tối
• Mục tiêu: Phong tỏa, tiêu hủy mầm bệnh, bảo vệ dân         • Mục tiêu: Đánh cắp mẫu sống, bắt sống dị thú
• Phần thưởng: Tiền ₳ chuẩn + Điểm Uy Tín Công Dân            • Phần thưởng: Tiền ₳ gấp 3× + Cổ vật/Bản vẽ cấm
• Đặc quyền: Giảm phí rèn/thuế đô thị, mở kho trang bị Hội    • Đặc quyền: Mua thuốc tẩy tủy ngầm, mở Chợ Đen
```

### 4.1. Hội Thợ Săn Đô Thị (The Hunter Association — Phe Hợp Pháp)
- **Bản chất:** Tổ chức bán quân sự được chính quyền đô thị ủy quyền quản lý trật tự siêu nhiên.
- **Trụ sở:** Tòa nhà bê tông kính hiện đại tại các đô thị/làng lớn, có cây ATM (`arcana_terminal`), bảng nhiệm vụ điện tử và sân tập hình nhân.
- **Hệ thống Cấp bậc:** Thợ săn được cấp huy hiệu từ **Rank D (Tập sự) $\rightarrow$ Rank C $\rightarrow$ Rank B $\rightarrow$ Rank A $\rightarrow$ Rank S (Huyền thoại)** (`hunter_badge_rank_d` đến `rank_s`).

### 4.2. Hội Kín The Veil (The Veil Society — Thế Giới Ngầm)
- **Bản chất:** Mạng lưới phản kháng và buôn lậu hoạt động dưới các ga tàu điện ngầm bị phong tỏa (`Sealed Metro Station`) và cống ngầm thành phố.
- **Tôn chỉ:** Phá vỡ sự kiểm duyệt thông tin của chính quyền, thu thập cổ vật từ Vết Nứt sâu và giao dịch các bí thuật bị cấm.
- **Nhận diện:** Mặt nạ vô diện (`faceless_shadow_mask`), Áo măng-tô hắc ảnh (`veil_shadow_trenchcoat`) và Bản hợp đồng máu (`underground_blood_contract`).

### 4.3. Tập Đoàn Nghiên Cứu Cực Đoan (Radical Research Syndicates)
- **Bản chất:** Các tập đoàn công nghệ sinh học và vũ khí tư nhân (*Apex Biotech*, *Aether Dynamics*).
- **Hoạt động:** Xây dựng các **Trạm Nghiên Cứu Ngầm (`Derelict Research Station`)**, cấy ghép vi mạch điều khiển thần kinh (`neural_control_implant`) lên quái vật và phát triển Súng Lục Ray Điện (`syndicate_experimental_rail_pistol`).

### 4.4. Mạng Lưới Chợ Đen & Môi Giới Độc Lập (Neutral Brokers & Black Market)
- **Bản chất:** Tầng lớp trung gian vận hành các tiệm cầm đồ ngụy trang, chỉ mở cửa cho người có Đồng Xu Buôn Lậu (`black_market_smuggler_coin`). Cung cấp Thị Thực Giả Mạo (`forged_travel_visa`) để vượt rào laser an ninh và Bộ Giải Mã Radio (`black_market_decryptor`).

### 4.5. Kịch Bản Xung Đột Nhiệm Vụ Điển Hình — `PRESERVED`
1. **Kịch bản 1 — Sự Cố Trạm Nghiên Cứu Ngầm Số 04:**
   - *Nhánh Hội Thợ Săn:* Nhận lệnh đặt thuốc nổ tiêu hủy hoàn toàn buồng ủ sinh học tầng 3 để ngăn dịch bệnh phát tán $\rightarrow$ Nhận `800 ₳` + `+50 Uy Tín Hội Thợ Săn`.
   - *Nhánh The Veil:* Đột nhập bằng Thẻ Từ Tầng 3 (`security_keycard_lvl3`), ngắt hệ thống làm lạnh và đánh cắp Mẫu Bào Tử Dị Biến Sống (`live_pathogen_vial`) mang về chợ đen $\rightarrow$ Nhận `2.500 ₳` + `+50 Uy Tín The Veil` + Bản vẽ công nghệ cấm.
2. **Kịch bản 2 — Thổ Quái Đột Biến Chặn Đường Giao Thương:**
   - *Nhánh Hội Thợ Săn:* Hạ gục con quái vật, thu hồi Con Dấu Khế Ước (`bounty_contract_seal`) nộp tại ATM.
   - *Nhánh Syndicate:* Dùng Súng Phóng Lưới Điện (`hunter_restraint_net_launcher`) và Dây Thừng Khế Ước bắt sống mẫu vật giao cho phòng thí nghiệm $\rightarrow$ Nhận thù lao gấp 3 lần và Huyết Thanh Đột Biến (`chaos_mutation_serum`).

### 4.6. Ma Trận Đặc Tả Toàn Diện 4 Đại Thế Lực (Comprehensive 4-Faction Specification Matrix) — `LOCKED`

| Tiêu Chí Đặc Tả | 1. Hội Thợ Săn Đô Thị<br>(`hunter_association`) | 2. Hội Kín The Veil<br>(`the_veil_society`) | 3. Tập Đoàn Nghiên Cứu Cực Đoan<br>(`research_syndicates`) | 4. Mạng Lưới Chợ Đen & Môi Giới<br>(`neutral_brokers`) |
| :--- | :--- | :--- | :--- | :--- |
| **Mục tiêu công khai** | Bảo vệ an ninh đô thị, kiểm soát Vết Nứt, cấp phép Thợ Săn và duy trì trật tự xã hội. | Phơi bày sự thật bị che giấu về Đại Vết Nứt, giải phóng tri thức ma pháp khỏi sự độc quyền. | Phát triển y sinh học, năng lượng sạch Magitech và vũ khí phòng vệ thế hệ mới cho nhân loại. | Cung cấp dịch vụ thương mại tự do, thẩm định cổ vật và kết nối cung-cầu không hỏi nguồn gốc. |
| **Mục tiêu bí mật** | Duy trì thế độc quyền kiểm soát các mỏ quặng cấp cao và giữ bí mật hồ sơ *Project Ouroboros* để tránh sụp đổ chế độ. | Thu thập đủ Cổ Vật Hỗn Mang để mở cánh cổng tiến hóa tự do ngoài tầm kiểm soát của chính phủ. | Vũ khí hóa **Linh Thú (`Spirit Beast`)** và quái vật dị biến, thương mại hóa cấy ghép thần kinh và độc chiếm lõi Vết Nứt Cấp 5. | Thao túng tỷ giá vật tư chiến lược giữa cả 3 phe để thu siêu lợi nhuận bất kể phe nào thắng thế. |
| **Tài nguyên kiểm soát** | Hệ thống ATM (`arcana_terminal`), Viện Thức Tỉnh (`resonance_chamber`), giấy phép Rank D–S, kho trang bị tiêu chuẩn. | Đường hầm `Sealed Metro Station`, bản vẽ bùa chú cổ, thuốc tẩy tủy ngầm, thông tin mật của các trạm nghiên cứu. | `Derelict Research Station`, công nghệ phụ gia Magitech cao cấp, `neural_control_implant`, huyết thanh đột biến. | Cửa hàng ngầm, `black_market_smuggler_coin`, `forged_travel_visa`, `black_market_decryptor`, giấy ân xá danh tiếng. |
| **Phương thức tuyển mộ** | Đăng ký công khai qua thẻ `arcana_id_card` tại quầy tiếp tân Trụ sở Hội và thăng hạng qua điểm cống hiến hợp đồng. | Tiếp cận bí mật các Thợ Săn từng đọc tài liệu cấm hoặc giải mã tín hiệu từ Đài Radio Ngầm. | Thuê mướn lính đánh thuê qua hợp đồng bảo mật doanh nghiệp trả lương ₳ cực cao không cần danh tính. | Mời giao dịch khi người chơi sở hữu `black_market_smuggler_coin` hoặc có hàng hiếm cần tiêu thụ. |
| **Quan hệ với 3 phe kia** | • **Đối đầu:** The Veil.<br>• **Hợp tác bề nổi / Nghi kỵ ngầm:** Syndicate.<br>• **Làm ngơ có kiểm soát:** Chợ Đen. | • **Thù địch trực diện:** Hội Thợ Săn & Syndicate.<br>• **Cộng sinh mật thiết:** Chợ Đen (kênh tiêu thụ hàng). | • **Lợi dụng tài trợ:** Hội Thợ Săn.<br>• **Truy quét / Bịt đầu mối:** The Veil.<br>• **Khách hàng lớn:** Chợ Đen. | • **Trung lập thực dụng:** Giao dịch với cả Hội Thợ Săn, The Veil và Syndicate miễn thanh toán đủ ₳. |
| **Điều cấm kỵ (Không bao giờ làm)** | Không bao giờ công khai tàn sát dân thường hoặc xóa bỏ hoàn toàn quyền truy cập ATM/Viện Thức Tỉnh của người chơi. | Không bao giờ giao nộp thành viên mạng lưới cho chính quyền hoặc bán đứng vị trí hầm trú ẩn dân nghèo. | Không bao giờ công bố miễn phí công nghệ lõi hoặc chấp nhận thua lỗ tài chính vì lý do đạo đức. | Không bao giờ phá vỡ cam kết bảo mật danh tính khách hàng hoặc tham gia chiến tranh ý thức hệ. |
| **Phản ứng khi Hợp tác / Phản bội** | • **Hợp tác:** Giảm thuế giao dịch, giảm phí rèn/thức tỉnh, mở kho nhu yếu phẩm.<br>• **Phản bội:** Tăng phí dịch vụ hành chính, khóa hợp đồng Rank cao cho đến khi nộp phạt chuộc lỗi. | • **Hợp tác:** Mở lối tắt tàu điện ngầm, bán nguyên liệu dị biến hiếm.<br>• **Phản bội:** Cử sát thủ Ám hệ phục kích ngoài vùng hoang dã, đóng cửa sạp ngầm. | • **Hợp tác:** Cấp quyền mua đạn dược/phụ gia Magitech thử nghiệm.<br>• **Phản bội:** Kích hoạt Drone an ninh và lính đánh thuê truy sát quanh các trạm nghiên cứu. | • **Hợp tác:** Giảm giá dịch vụ tẩy trắng hồ sơ và mở đấu giá vật phẩm hiếm.<br>• **Phản bội:** Tăng giá gấp đôi cho đến khi thanh toán phí bồi thường hợp đồng. |

---

## 5. HỆ THỐNG DANH TIẾNG PHE PHÁI & KHUNG NHIỆM VỤ (FACTION STANDING & QUEST FRAMEWORK)

### 5.1. Hệ Thống Danh Tiếng Phe Phái (`Faction Standing`: `-1000` đến `+3000`) & Bảo Toàn Nội Dung Cốt Lõi — `FINAL` / `LOCKED`
Mỗi nhân vật lưu trữ điểm danh tiếng độc lập trên `ArcanaPlayerComponent` cho 4 phe trong dải cứng **`[-1000, +3000]`** (Khởi điểm mặc định khi tạo nhân vật: `0` — Trung Lập):

| Bậc Danh Tiếng (Standing Tier) | Dải Điểm (`FINAL`) | Quyền Lợi & Hệ Quả Trong Gameplay (`STARTING_VALUE` Cho Các Hệ Số Kinh Tế) |
| :--- | :---: | :--- |
| **1. Truy Nã Đặc Biệt (`HUNTED`)** | `-1000` đến `-500` | Không thể nhận nhiệm vụ thường của phe đó; phí dịch vụ liên quan tăng `+50%`; có xác suất `15%` gặp đội tuần tra/truy sát của phe đó tại các vùng hoang dã ngoài đô thị (CD tối thiểu `30 phút` giữa 2 lần chạm trán). |
| **2. Bất Tín Nhiệm (`HOSTILE`)** | `-499` đến `-100` | Bị từ chối truy cập cửa hàng chuyên biệt của phe; phí dịch vụ tăng `+25%`; chỉ mở nhiệm vụ Chuộc Lỗi / Nộp Phạt. |
| **3. Trung Lập (`NEUTRAL`)** | `-99` đến `+299` | Trạng thái khởi đầu. Sử dụng bình thường mọi dịch vụ công cộng cơ bản (ATM, Viện Thức Tỉnh, Bảng nhiệm vụ Rank D, Thợ rèn cơ bản). |
| **4. Thân Thiện (`FRIENDLY`)** | `+300` đến `+999` | Mở khóa chuỗi nhiệm vụ Phe Cấp Trung (Rank C–B); giảm `5%` phí dịch vụ/giao dịch tại NPC thuộc phe. |
| **5. Tín Nhiệm Cao (`HONORED`)** | `+1000` đến `+1999` | Mở khóa chuỗi nhiệm vụ Phe Cấp Cao (Rank A); giảm `10%` phí dịch vụ; mở quyền mua vật tư tiêu hao chuyên dụng và bản vẽ chế tạo tầm trung. |
| **6. Tuyệt Đối Tín Nhiệm (`EXALTED`)** | `+2000` đến `+3000` | Mở khóa nhiệm vụ Tối Thượng của phe (Rank S); giảm `15%` phí dịch vụ; nhận danh hiệu, trang phục/ngoại trang đặc trưng và quyền mua sớm một số khuôn đúc/phụ gia (vẫn có thể tìm thấy qua khám phá hầm ngục). |

#### Quy Tắc Bảo Toàn Nội Dung Cốt Lõi & Cam Kết Shared Power Budget (`IMP-013` / `P2 Guarantee`)
1. **Không bao giờ khóa cứng nội dung cốt lõi (Zero Hard-Lock Guarantee):**
   - Dù điểm Standing với bất kỳ phe nào xuống `-1000`, người chơi **vẫn luôn sử dụng được**: Cây ATM (`arcana_terminal`), Buồng Thức Tỉnh Cộng Hưởng (`resonance_chamber`), Đột Phá Cảnh Giới, các cổng Vết Nứt (Rift Tier 1–5) và toàn bộ dây chuyền máy móc Magitech.
   - **Cơ chế Chuộc Lỗi & Ân Xá (`Amnesty & Redemption Mechanism`):** Người chơi bị điểm âm có thể đưa Standing về mốc `0 (NEUTRAL)` bất kỳ lúc nào thông qua 1 trong 2 con đường:
     1. Nộp **Giấy Ân Xá Số Hóa / Lệnh Xóa Hồ Sơ** mua tại Mạng Lưới Chợ Đen (`neutral_brokers`) hoặc quầy tự động của ATM với chi phí `1.500 ₳` (có CD `24 giờ` trong game).
     2. Hoàn thành nhiệm vụ công ích lặp lại (`quest_redemption_supply_delivery`) giao nộp khoáng sản/vật tư cơ bản.
2. **Cam kết không phá vỡ Shared Power Budget:**
   - Phần thưởng từ Faction Standing chỉ mang lại **lợi thế kinh tế (giảm phí ₳), tiện ích tiếp cận sớm (mua bản vẽ thay vì phải tự tìm trong hầm ngục), vật phẩm tiêu hao đúng chuẩn hoặc ngoại trang**.
   - **Nghiêm cấm:** Không một mức Danh tiếng Phe phái nào được phép cộng thêm `%` sát thương vĩnh viễn, cộng thêm ô kỹ năng, vượt trần `40%` Mana Cost Reduction hay độc quyền duy nhất một vũ khí/phụ gia cuối game mà người chơi trung lập không thể kiếm được từ Boss/Dungeon.

### 5.2. Khung Thiết Kế Nhiệm Vụ Chuẩn Hóa (`Quest Framework Schema`) — `LOCKED`
Mọi nhiệm vụ trong `arcanaworld` được định nghĩa theo cấu trúc dữ liệu chuẩn (`JSON` dưới `data/arcanaworld/quests/<quest_id>.json`):

```json
{
  "quest_id": "arcanaworld:quest_station04_containment",
  "title_key": "quest.arcanaworld.station04_containment.title",
  "quest_type": "MORAL_CHOICE",
  "giver": {
    "type": "BLOCK_OR_NPC",
    "id": "arcanaworld:bulletin_board_terminal",
    "faction": "hunter_association"
  },
  "prerequisites": {
    "min_core_realm": 2,
    "min_faction_standing": { "hunter_association": 0 },
    "completed_quests": ["arcanaworld:quest_intro_awakening"]
  },
  "objectives": [
    {
      "objective_id": "locate_station_core",
      "type": "VISIT_STRUCTURE_OR_INTERACT",
      "target": "arcanaworld:derelict_research_station",
      "required_count": 1
    },
    {
      "objective_id": "destroy_or_extract_pathogen",
      "type": "BRANCH_DECISION",
      "branches": ["branch_hunter_destroy", "branch_veil_extract"]
    }
  ],
  "completion_condition": "ALL_OBJECTIVES_AND_ONE_BRANCH_RESOLVED",
  "rewards": {
    "branch_hunter_destroy": {
      "credits": 800,
      "faction_standing": { "hunter_association": 50, "the_veil_society": -25 },
      "items": [{ "id": "arcanaworld:condensation_seal_pill", "count": 1 }]
    },
    "branch_veil_extract": {
      "credits": 2500,
      "faction_standing": { "the_veil_society": 50, "hunter_association": -35 },
      "items": [{ "id": "arcanaworld:instant_mana_capsule", "count": 3 }]
    }
  },
  "fail_state": {
    "conditions": ["QUEST_ITEM_DESTROYED", "ABANDONED_BY_PLAYER"],
    "penalty": "NONE_CAN_RETRY_AFTER_COOLDOWN"
  },
  "repeatability": {
    "mode": "ONCE_PER_CHARACTER",
    "cooldown_ticks": 0
  }
}
```

#### Năm Loại Nhiệm Vụ Chuẩn (5 Core Quest Archetypes)
1. **`INVESTIGATION` (Điều tra hiện trường):** Khám phá các cấu trúc dị biến, thu thập nhật ký nghiên cứu/hộp đen và quét tần số Mạch Nguyên.
2. **`BOUNTY_HUNT` (Săn bắt & Thanh trừng):** Tiêu diệt quái vật đột biến, thu hồi `bounty_contract_seal` hoặc bắt sống mẫu vật bằng `hunter_restraint_net_launcher`.
3. **`EXTRACTION_GATHER` (Khai thác & Thu thập):** Đào quặng nguyên tố ở tầng độ cao đặc thù, tinh chế hợp kim/đan dược qua máy Magitech.
4. **`CONTAINMENT_DEFENSE` (Phong tỏa & Bảo vệ trạm):** Bảo vệ cột thu lôi, trạm đo đạc hoặc người sống sót trước các đợt quái vật tràn ra từ Vết Nứt nhỏ.
5. **`MORAL_CHOICE` (Xung đột Lựa chọn Phe phái):** Một sự kiện có 2 hướng giải quyết đối lập (Hội Thợ Săn vs. The Veil / Syndicate) với phần thưởng và biến động Standing khác nhau.

### 5.3. Bảng 6 Chuỗi Nhiệm Vụ Giới Thiệu Từng Hệ Thống Lớn (6 System Onboarding Quest Chains) — `LOCKED`

| STT | Quest Chain ID (`arcanaworld:`) | Tên Chuỗi Nhiệm Vụ | Hệ Thống Cốt Lõi Được Dẫn Dắt | Nơi Nhận / Điều Kiện Mở | Mục Tiêu Thực Thi Chính | Phần Thưởng Hoàn Thành (`STARTING_VALUE`) |
| :-: | :--- | :--- | :--- | :--- | :--- | :--- |
| **01** | `chain_01_citizen_awakening` | **Đăng Ký Công Dân & Khai Mở Linh Hải** | Thẻ `arcana_id_card`, ATM (`arcana_terminal`), Core Realm 1 & Hệ Ma Pháp đầu tiên. | Tự động kích hoạt khi vào thế giới hoặc tại Trụ sở Hội Thợ Săn gần nhất. | Kích hoạt `arcana_id_card`, rút tiền khởi nghiệp tại ATM, dùng `meridian_opening_pill` đạt Core Realm 1 và thi triển thử Skill 1. | `300 ₳` + `5× instant_mana_capsule` + Mở khóa Bảng Nhiệm Vụ Rank D. |
| **02** | `chain_02_elemental_geology` | **Địa Chất Dị Biến & Dây Chuyền Magitech** | 5 Quặng Nguyên Tố, Bộ 3 Máy Magitech (`Smelter`, `Densifier`, `Centrifuge`) & Pylon. | Đạt Core Realm 1; nhận từ NPC Kỹ Sư Hội hoặc Bảng Nhiệm Vụ. | Đào ít nhất 2 loại quặng nguyên tố, lắp đặt `mana_pylon_node` và vận hành `induction_smelter` đúc thỏi hợp kim đầu tiên. | `500 ₳` + `1× module_speed` + Sổ tay Địa chất Mạch Nguyên. |
| **03** | `chain_03_forging_and_infusion` | **Lò Rèn Cộng Hưởng & Phụ Gia Magitech** | **28 Vũ khí (10 Archetypes)**, **17 Công cụ sinh tồn**, Đe Magitech & **38 Phụ gia Magitech (7 nhóm)**. | Hoàn thành `chain_02`; gặp NPC Thợ Rèn tại đô thị. | Rèn 1 vũ khí thuộc 1 trong 10 Archetype và khảm 1 Phụ gia Magitech lên trang bị. | `600 ₳` + Nguyên liệu sửa chữa + Mở khóa công thức phụ gia bậc trung. |
| **04** | `chain_04_multi_school_resonance`| **Tần Số Sóng Não & Đa Hệ Cộng Hưởng** | Viện Thức Tỉnh (`resonance_chamber`), Vòng Chọn Hệ (`Radial Wheel`) & 4 Kiến trúc Nội tại (A/B/C/D). | Đạt Core Realm 2; gặp Viện Trưởng tại `Elemental Awakening Institute`. | Khảo sát `resonance_chamber`, thực hành chuyển đổi hệ trên `Radial Wheel` hoặc thử nghiệm chuyển Stance nội tại. | `800 ₳` + Phiếu giảm `20%` phí thức tỉnh hệ thứ 2 đầu tiên + `condensation_seal_pill`. |
| **05** | `chain_05_spirit_beast_pact` | **Khế Ước Sinh Linh & Nghề Nghiệp Chuyên Môn**| Hệ thống **Linh Thú (`Spirit Beast`)** (Thuần hóa, 3 Vai trò, Tiến hóa) & 4 Nghề nghiệp. | Đạt Core Realm 2; gặp NPC Huấn Luyện Sư / Thương Nhân 3-Tab. | Chọn 1 Nghề chuyên môn, làm suy yếu và thuần hóa thành công **Linh Thú (`Spirit Beast`)** đầu tiên, thử lệnh `Follow`/`Assist`. | `750 ₳` + Thức ăn chăm sóc Linh Thú + Điểm kinh nghiệm Nghề khởi đầu. |
| **06** | `chain_06_rift_breach_protocol` | **Giao Thức Phong Tỏa Vết Nứt & Độ Kiếp** | Đột Phá Lôi Kiếp (Core Realm 4), `Corrupted Trial Chambers` & Đấu Trường Đại Trùm Vết Nứt. | Đạt Core Realm 3 (mở đủ 3 Skill + 1 Ultimate). | Chinh phục 1 cấu trúc dị biến, vượt qua thử thách Đột Phá và tiến vào Vết Nứt Cấp 1–2 hạ gục Boss. | `2.000 ₳` + Huy hiệu Thợ Săn Rank B + Vật liệu chế tạo trang bị cấp cao. |

---

## 6. HƯỚNG DẪN THỂ HIỆN LORE TRONG GAME (LORE DELIVERY REGISTRY) — `LOCKED`

Lore trong Arcana World không truyền tải qua các đoạn hội thoại dài dòng ép người chơi đứng đọc, mà được phân tán tự nhiên vào môi trường sống thông qua **Danh Mục Phân Phối Lore (`Lore Delivery Registry`)** dưới đây:

| Lore ID (`arcanaworld:`) | Loại Phương Tiện (Medium) | Tiêu Đề Hiển Thị | Vị Trí Xuất Hiện Dự Kiến (Worldgen / NPC / Loot) | Tóm Tắt Nội Dung & Liên Kết Cơ Chế Gameplay |
| :--- | :---: | :--- | :--- | :--- |
| `lore_doc_citizen_handbook` | Sách Hướng Dẫn Điện Tử | *Sổ Tay Công Dân & Luật Quản Lý Mạch Nguyên* | Cấp sẵn khi khởi tạo nhân vật cùng `arcana_id_card` hoặc mua tại ATM (`10 ₳`). | Giải thích lịch sử công khai của Đại Vết Nứt, cách hoạt động của 3 trục tu luyện (Core Realm, Elemental Realm, Mastery) và quy định xếp hạng Rank D–S. |
| `lore_log_ouroboros_01` | Hồ Sơ Nghiên Cứu Mật | *Biên Bản Khoan Sâu Tầng -64m: Dự Án Ouroboros* | Rương bảo mật trong `Derelict Research Station` (Tầng hầm sâu). | Hé lộ việc liên minh khoa học đã phát hiện áp suất chiều không gian ở tầng Bedrock trước khi Đại Vết Nứt xảy ra, đặt nền móng cho Lớp Kiến Thức 1. |
| `lore_log_bio_specimen_09` | Băng Ghi Âm / Nhật Ký | *Nhật Ký Cấy Ghép Thần Kinh Mẫu Vật Số 09* | Bàn thí nghiệm vỡ trong `Derelict Research Station` & `Corrupted Trial Chambers`. | Mô tả quá trình *Apex Biotech* dùng `neural_control_implant` lên **Linh Thú (`Spirit Beast`)** hoang dã và cảnh báo về điểm yếu nguyên tố của Boss trong vùng. |
| `lore_sign_metro_quarantine`| Biển Báo Môi Trường | *Lệnh Phong Tỏa Vĩnh Viễn Ga Ngầm Tuyến 04* | Cổng vào `Sealed Metro Station` và các bức tường chắn bê tông. | Giải thích vì sao ga tàu bị Hội Thợ Săn hàn kín sau vụ rò rỉ độc tố và ký hiệu mật của Hội Kín *The Veil* vẽ đè bên dưới biển báo. |
| `lore_radio_veil_broadcast`| Tín Hiệu Đài Radio Ngầm | *Tần Số Đen 108.4 MHz — Lời Nhắn Từ Vô Diện* | Phát ra từ khối Radio cũ trong hẻm tối đô thị hoặc khi dùng `black_market_decryptor`. | Tố cáo sự câu kết giữa Syndicate và một số quan chức Hội Thợ Săn, đồng thời chỉ điểm tọa độ các nhiệm vụ nhánh đối nghịch. |
| `lore_manual_magitech_triad`| Bản Vẽ Kỹ Thuật | *Giáo Trình Nhiệt Động Lực Học Mạch Nguyên* | Kệ sách trong Trụ sở Hội Thợ Săn, Viện Thức Tỉnh và xưởng Thợ Rèn. | Giải thích vì sao lò nung thường không thể tinh luyện quặng nguyên tố và hướng dẫn lắp đặt `mana_pylon_node` cùng bộ 3 máy Magitech. |
| `lore_npc_institute_director`| Hội Thoại NPC | *Hội Thoại Viện Trưởng Viện Thức Tỉnh Cộng Hưởng* | NPC tại `Elemental Awakening Institute` cạnh `resonance_chamber`. | Giải thích cơ chế sóng não của Cảnh Giới Nguyên Tố, lý do đa số người chỉ có 1 hệ bẩm sinh và rủi ro Gánh Nặng Đa Hệ khi mở hệ thứ 2–5. |
| `lore_tablet_primal_chaos` | Bia Đá / Hộp Đen Cổ Vật | *Dữ Liệu Phân Rã Từ Chân Trời Sự Kiện* | Phần thưởng khám phá tại Vết Nứt Cấp 4–5 (`Rift Boss Arena`). | Giải mã mối liên hệ giữa Hỗn Mang Nguyên Thủy, Không Gian, Thời Gian và nguồn gốc thực sự của 17 hệ ma pháp. |

---

## 7. LIÊN KẾT PHỤ THUỘC CHÉO (CROSS-DOCUMENT DEPENDENCIES)

- **Tổng mục lục, Lộ trình 8 Phase & Quy chuẩn toàn dự án:** Xem file nguồn chính thức `./00_MASTER_INDEX.md`.
- **Hệ thống Tiền tệ ₳, Uy tín, Kinh tế Mana & Tiến trình 3 Trục:** Xem file nguồn chính thức `./02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md`.
- **Cấu trúc 17 Hệ Ma Pháp, 17 Nội tại & 68 Kỹ năng chủ động:** Xem file nguồn chính thức `./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md`.
- **28 Vũ khí (10 Archetypes), 17 Công cụ sinh tồn & 38 Phụ gia Magitech (7 nhóm):** Xem file nguồn chính thức `./04_WEAPONS_TOOLS_FORGING_ENCHANTING.md`.
- **216 Vật phẩm (`001`–`216`), Thẻ từ, Huy hiệu & Mẫu vật cấm:** Xem file nguồn chính thức `./05_MATERIALS_AND_ITEM_CATALOG.md`.
- **19 Khối máy móc/chức năng & 5 Mô-đun nâng cấp máy:** Xem file nguồn chính thức `./06_BLOCKS_AND_MAGITECH_MACHINES.md`.
- **Công trình Trụ sở Hội Thợ Săn, Viện Thức Tỉnh & Trạm Nghiên Cứu:** Xem file nguồn chính thức `./07_STRUCTURES_AND_WORLDGEN.md`.
- **Quái vật, Đại Trùm & Hệ thống Linh Thú (`Spirit Beast`):** Xem file nguồn chính thức `./08_ENTITIES_MOBS_AND_BEAST_TAMING.md`.
- **Giao diện NPC 3-Tab & 4 Nghề nghiệp chuyên môn:** Xem file nguồn chính thức `./09_PROFESSIONS_AND_SKILL_TREES.md`.

---

## 8. NHẬT KÝ THAY ĐỔI (CHANGE LOG)
- **v2.2.0 (`IMPLEMENTATION READY BASELINE`):** Tách bạch 3 trạng thái (`Design Status`, `Parameter Status`, `Implementation Status`); bổ sung Bảng Timeline Lịch Sử 5 Thời Kỳ, Quy luật Vũ trụ học của Mạch Nguyên & Ma trận Kiến thức 3 Lớp, Ma trận Đặc tả Toàn diện 4 Đại Thế Lực, Hệ thống Danh tiếng Phe phái (`Faction Standing` `-1000` đến `+3000`) kèm cơ chế Ân xá bảo toàn nội dung cốt lõi, `Quest Framework Schema` cùng 6 Chuỗi Nhiệm vụ Giới thiệu Hệ thống và `Lore Delivery Registry`; đồng bộ toàn bộ đường dẫn tương đối và con số chuẩn toàn cục.
- **v2.0.0:** Hợp nhất toàn diện Lore từ `GAMEPLAY_LORE_AND_SYSTEMS_REWORK.md.docx` và `01_GAME_LORE_AND_WORLD_SETTING.md` (V1.0); khôi phục hệ thống Xung Đột Nhiệm Vụ Hai Phe; bổ sung giải thích Lore cho 5 Quặng cơ bản, Máy móc Magitech và Viện Thức Tỉnh Cộng Hưởng.

