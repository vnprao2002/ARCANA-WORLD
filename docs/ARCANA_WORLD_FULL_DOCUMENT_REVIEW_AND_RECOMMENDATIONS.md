# ARCANA WORLD — ĐỀ XUẤT RÀ SOÁT & CẢI TIẾN TOÀN BỘ BỘ TÀI LIỆU

**Nguồn rà soát:** `integrated_rework`  
**Phạm vi:** 16 file Markdown trong thư mục `integrated_rework/` (và bản đồng bộ 1:1 tại `docs/`)  
**Mục tiêu:** Đưa bộ tài liệu từ mức đặc tả thiết kế sang mức baseline đủ rõ để AI/kỹ sư triển khai mà không phải tự quyết định những chi tiết quan trọng.  
**Trạng thái thực thi (`2026-11-18` — Phiên bản `v2.2.0`):** **`100% COMPLETED & STATIC_VALIDATED`** — Toàn bộ các mục **P0 (`A-01`..`A-10`)**, **P1** và **P2** (gồm cả 6 JSON Schemas tại `./schemas/` và trình kiểm chứng tự động `./scripts/validate_docs.py`) đã được triển khai và đồng bộ trên cả 16 file.

> Đây là tài liệu đề xuất, không tự động ghi đè hay thay thế các file gốc. Những quyết định đã khóa (`LOCKED`) được xem là baseline; đề xuất bên dưới ưu tiên làm rõ, kiểm chứng và đồng bộ chúng. Chỉ thay đổi quyết định đã khóa khi có lý do cụ thể và được chủ dự án chấp thuận.

---

# 1. Kết luận tổng thể

Bộ tài liệu đã có nền tảng khá tốt: phân chia hệ thống rõ, có SSOT, có Decision Log, có Test Matrix, có roadmap 8 Phase và đã bắt đầu nghĩ đến server authority, persistence, hiệu năng và an toàn worldgen.

Tuy nhiên, hiện tại bộ tài liệu vẫn có một khoảng cách giữa **“đã đặc tả trên giấy”** và **“đã đủ điều kiện triển khai/đã được kiểm chứng trong game”**. Những việc quan trọng nhất cần làm tiếp:

1. **Chuẩn hóa dữ liệu gốc:** một nguồn duy nhất cho số lượng, ID, chỉ số, recipe, biome, structure và trạng thái quyết định.
2. **Tách trạng thái thiết kế khỏi trạng thái triển khai:** `LOCKED` không đồng nghĩa với `IMPLEMENTED`; `DOCUMENT PASS` không đồng nghĩa với `GAME TEST PASS`.
3. **Bổ sung các trường hợp biên:** chết, logout, crash, đổi dimension, chunk unload, multiplayer, người chơi mới vào server, cập nhật phiên bản và dữ liệu cũ.
4. **Đưa mọi hệ thống về dạng có thể kiểm thử:** điều kiện đầu vào, hành động, kết quả mong đợi, trường hợp thất bại và tiêu chí định lượng.
5. **Giảm mơ hồ trong hướng dẫn AI:** chỉ rõ file nào là SSOT, phần nào là tham khảo, giá trị nào là final, starting value hay TBD.

## 1.1. Các vấn đề ưu tiên cao đã phát hiện

| ID | Vấn đề | File liên quan | Hướng xử lý |
|---|---|---|---|
| A-01 | Số vũ khí không đồng nhất: File 04 ghi 28, trong khi File 00 và `SYSTEM_ARCHITECTURE` vẫn có chỗ ghi 27; Decision Log cũng cần kiểm tra cùng chuẩn | 00, 04, Decision Log, Architecture, Audit, Validation | Chốt 28 (19 + 9) hoặc số thực tế khác; cập nhật toàn bộ bản đồ, bảng và báo cáo |
| A-02 | `SYSTEM_ARCHITECTURE` còn ghi dải/ID quặng Ember cũ, không khớp với File 00/05/07/10 | 00, 05, 07, 10, Architecture | Lấy File 05 làm SSOT cho ore ID và generation range; đồng bộ Architecture |
| A-03 | Quy tắc bão hòa vật phẩm hồi Mana có mô tả không đồng nhất giữa đặc tả và báo cáo Phase | 02, 11, Validation | Chọn một cửa sổ thời gian, số lần dùng và hệ số hồi; ghi thành bảng ví dụ |
| A-04 | Cooldown Manual Stance có chỗ ghi 6–8 giây, báo cáo kiểm toán/validation còn ghi 4–6 giây | 03, 11, Audit, Validation | Chốt quy tắc chung hoặc xác định rõ ngoại lệ từng nội tại; sửa mọi báo cáo |
| A-05 | Thuật ngữ `Pet` còn sót trong một số tiêu đề và bảng kiểm thử | 08, 11, Architecture, Audit, Validation | Chuẩn hóa thành `Linh Thú` / `Spirit Beast`; giữ nguyên technical ID nếu đã được dùng trong code |
| A-06 | Validation ghi PASS cho nhiều tiêu chí và 8 Phase nhưng chưa phân biệt kiểm tra tài liệu với kiểm thử runtime | Validation, Audit, Master Index | Tách `DOC_CHECK`, `STATIC_CHECK`, `GAME_TEST`, `MULTIPLAYER_TEST`; chỉ ghi PASS khi có bằng chứng tương ứng |
| A-07 | `TBD` vẫn tồn tại nhưng một số trang tổng quan dùng trạng thái `LOCKED & CONFIRMED` quá rộng | 00, 02, Decision Log, Architecture | Đánh trạng thái theo từng mục, không gắn một trạng thái chung cho toàn file |
| A-08 | Đường dẫn `file:///D:/...` trong Master Index chỉ đúng trên một máy | 00 | Đổi thành đường dẫn tương đối trong repo |
| A-09 | Bản đồ SSOT ở Architecture có mô tả số lượng vật phẩm/vũ khí cũ so với các file chuyên ngành | 00, 04, 05, Architecture | Đồng bộ mọi con số tổng hợp từ dữ liệu SSOT |
| A-10 | Chưa có một bộ schema/máy kiểm tra tự động được mô tả rõ để bắt lỗi ID, số lượng và liên kết | 00, 05, Architecture, Audit | Bổ sung quy trình validation tự động trước mỗi lần phát hành tài liệu |

---

# 2. Đề xuất theo từng file

## 00_MASTER_INDEX.md — Tổng mục lục và lộ trình

**Đánh giá:** Đúng vai trò trung tâm, nhưng đang chứa quá nhiều số liệu tổng hợp có thể lệch khỏi file SSOT. Đây phải là bản đồ dẫn đường, không nên trở thành một bản sao thứ hai của toàn bộ thông số.

### Nên cải thiện

1. **Tạo bảng trạng thái từng file và từng hệ thống**
   - `DRAFT`: đang soạn.
   - `REVIEW`: đang rà soát.
   - `LOCKED`: quyết định thiết kế đã khóa.
   - `IMPLEMENTED`: đã có trong mã nguồn.
   - `TESTED`: đã qua test được chỉ định.
   - `RELEASED`: đã được xác nhận trong bản phát hành.
   - Không dùng `CONFIRMED` thay thế cho tất cả các trạng thái trên.

2. **Sửa mọi con số tổng hợp theo SSOT**
   - Vũ khí: đồng bộ 28 hay con số cuối cùng được chốt.
   - Vật phẩm: lấy tổng item ID thực tế từ File 05.
   - Máy móc/khối chức năng: phân biệt block, item đặt block và machine.
   - Biome/structure/entity: thống nhất cách đếm, tránh tính dimension như biome.

3. **Thay đường dẫn tuyệt đối**
   - Dùng `./00_MASTER_INDEX.md`, `./03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md` hoặc đường dẫn tương đối theo repo.
   - Không dùng `file:///D:/...`, vì AI hoặc cộng tác viên trên máy khác không mở được.

4. **Thêm “Start Here for Implementers”**
   - AI phải đọc theo thứ tự nào.
   - File nào là SSOT cho từng nhóm.
   - Khi hai file mâu thuẫn thì phải báo lỗi, không tự chọn ngẫu nhiên.
   - Sau khi đọc xong, AI phải xuất dependency plan trước khi code.

5. **Thêm bảng phạm vi Phase**
   - Mỗi Phase có đầu vào, file được phép sửa, đầu ra, test bắt buộc và điều kiện dừng.
   - Phase sau không được bắt đầu nếu Phase trước chưa đạt acceptance criteria.

6. **Thêm quy tắc phát hành**
   - Mỗi lần thay đổi phải tăng version.
   - Có ngày cập nhật, người/agent cập nhật, lý do và danh sách file bị ảnh hưởng.
   - Không đánh dấu toàn bộ bộ tài liệu “đồng bộ 100%” nếu chưa chạy kiểm tra chéo.

### Nên giữ
- Vai trò Master Index.
- Roadmap 8 Phase.
- Nguyên tắc Vanilla-First và Shared Power Budget.

---

## 01_GAME_LORE_AND_WORLD_SETTING.md — Lore và thế giới quan

**Đánh giá:** Ý tưởng Public Modern Magic kết hợp Modern Cosmic Horror có bản sắc tốt. Rủi ro chính là lore mới dừng ở mô tả bối cảnh, chưa đủ chuyển thành nội dung người chơi trải nghiệm.

### Nên cải thiện

1. **Tạo timeline lịch sử có mốc rõ**
   - Trước Đại Vết Nứt.
   - Thời điểm Đại Vết Nứt.
   - Giai đoạn phát hiện Mạch Nguyên.
   - Giai đoạn ma pháp được thể chế hóa.
   - Thời kỳ hiện tại của gameplay.
   - Mỗi mốc có sự kiện, phe liên quan và hậu quả còn tồn tại trong thế giới.

2. **Làm rõ quy luật của Mạch Nguyên**
   - Mạch Nguyên là nguồn năng lượng, vật chất, sinh thể hay một hiện tượng không gian?
   - Vì sao quặng, máy móc, thức tỉnh và Vết Nứt cùng liên quan đến nó?
   - Khai thác quá mức gây hậu quả gì?
   - Có thể tái tạo hay chỉ khai thác hữu hạn?
   - Phần nào là sự thật đã biết, phần nào là giả thuyết trong lore?

3. **Tách kiến thức của thế giới thành ba lớp**
   - Sự thật nền của vũ trụ.
   - Điều các tổ chức tin là đúng.
   - Điều người chơi được biết ở từng giai đoạn.
   Điều này giúp giữ bí ẩn cosmic horror mà không tạo mâu thuẫn lore.

4. **Đặc tả bốn phe bằng ma trận**
   - Mục tiêu công khai.
   - Mục tiêu bí mật.
   - Tài nguyên họ kiểm soát.
   - Phương pháp tuyển mộ.
   - Quan hệ với ba phe còn lại.
   - Những hành động họ không bao giờ làm.
   - Phản ứng khi người chơi hợp tác hoặc chống đối.

5. **Biến xung đột phe thành gameplay**
   - Danh tiếng/standing của người chơi.
   - Điều kiện mở khóa nhiệm vụ.
   - Hậu quả khi phản bội hoặc làm nhiệm vụ cho phe đối lập.
   - Cách tránh khóa người chơi khỏi nội dung cốt lõi.
   - Phần thưởng độc quyền không được tạo ra chênh lệch sức mạnh không kiểm soát.

6. **Bổ sung quest framework**
   - Quest ID, giver, prerequisites, objective, completion condition, reward, fail state, repeatability.
   - Nhiệm vụ điều tra, săn bắt, thu thập, hộ tống và lựa chọn đạo đức.
   - Có ít nhất một chuỗi nhiệm vụ giới thiệu từng hệ thống chính.

7. **Bổ sung hướng dẫn thể hiện lore**
   - NPC dialogue, sách, hồ sơ nghiên cứu, biển báo, vật phẩm lore, cấu trúc môi trường.
   - Mỗi nội dung lore nên có ID và vị trí xuất hiện dự kiến.

### Nên giữ
- Ma pháp công khai trong xã hội hiện đại.
- Tông kinh dị công nghệ/sinh học.
- Bốn phe và xung đột lợi ích.

---

## 02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md — Core gameplay, Mana và tiến trình

**Đánh giá:** Ba trục tiến trình độc lập là nền tảng tốt. Đây là file có ảnh hưởng dây chuyền lớn nhất đến cân bằng, nên cần làm rõ các công thức và trường hợp biên trước khi code.

### Nên cải thiện

1. **Viết bảng tiến trình cho từng trục**
   - Điều kiện tăng cấp.
   - Nguồn XP.
   - Công thức XP.
   - Giới hạn cấp.
   - Phần thưởng.
   - Điều kiện mở khóa.
   - Có mất tiến trình khi chết hay không.
   - Có thể reset/respec hay không.

2. **Làm rõ tương quan giữa Core Realm, Elemental Realm và Mastery**
   - Trục nào mở khóa kỹ năng?
   - Trục nào tăng trần Mana?
   - Trục nào tăng sát thương?
   - Có yêu cầu cấp tối thiểu chéo không?
   - Người chơi chuyên sâu một hệ có bị yếu hơn quá nhiều so với người chơi đa hệ không?

3. **Đặc tả công thức Mana hoàn chỉnh**
   - Base Max Mana.
   - Mana theo Core Realm.
   - Mana cost của kỹ năng.
   - Cost reduction theo nguồn.
   - Thứ tự áp dụng modifier.
   - Làm tròn số.
   - Trần giảm 40% áp dụng trước hay sau các modifier đặc biệt.
   - Kỹ năng không đủ Mana xử lý thế nào.

4. **Chốt một quy tắc bão hòa consumable duy nhất**
   - Định nghĩa rõ cửa sổ thời gian.
   - Đếm theo người chơi hay theo loại vật phẩm.
   - Khi đổi dimension, chết, logout hoặc server restart thì bộ đếm ra sao.
   - Có áp dụng cho mọi vật phẩm Mana hay chỉ `instant_mana_capsule`.
   - Thêm bảng ví dụ dùng 1–5 viên liên tiếp.

5. **Định nghĩa chính xác trạng thái combat/OOC**
   - Sự kiện nào đưa người chơi vào combat?
   - Bao lâu sau khi nhận/gây sát thương mới trở lại OOC?
   - Sát thương môi trường, độc, mob đồng minh, projectile và boss arena được tính thế nào?
   - Máy Pylon/Mat/Incense có cộng dồn hay chỉ lấy nguồn cao nhất?

6. **Làm rõ thức tỉnh đa hệ**
   - Điều kiện mở khóa từng slot.
   - Chi phí thức tỉnh bổ sung.
   - Có thể đổi hệ đã thức tỉnh không?
   - Giới hạn 5 hệ là vĩnh viễn hay có thể tăng qua nội dung endgame?
   - Quy tắc khi người chơi chưa chọn hệ hoặc dữ liệu bị thiếu.

7. **Đặc tả Radial Wheel và thao tác**
   - Phím mặc định.
   - Cách chọn bằng chuột/bàn phím/tay cầm.
   - Có pause game không.
   - Hành vi khi đang cưỡi, bơi, dùng item hoặc mở GUI.
   - Đồng bộ lựa chọn giữa client và server.

8. **Anti-AFK/tu luyện**
   - Xác định hoạt động hợp lệ.
   - Có diminishing return hay giới hạn XP theo thời gian.
   - Không thưởng XP chỉ vì giữ phím hoặc chạy macro.
   - Có thông báo khi người chơi không đủ điều kiện.
   - Không tạo vòng lặp tiêu thụ tài nguyên tự động vô hạn.

9. **Bổ sung death/recovery rules**
   - Mana khi chết.
   - Vật phẩm rơi và bảo toàn inventory.
   - Realm/XP có mất không.
   - Hồi sinh trong Rift Arena.
   - Tương tác với Totem, nội tại cứu mạng và vật phẩm hồi sinh.

### Nên giữ
- Ba trục tiến trình.
- Trần Mana Cost Reduction 40%.
- Trần OOC Regen +150%.
- Vanilla-first gameplay loop.

---

## 03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md — 17 hệ ma pháp và 68 kỹ năng

**Đánh giá:** Đây là phần có giá trị thiết kế lớn nhất. Bốn kiến trúc nội tại đã tạo khác biệt tốt. Khối lượng 68 kỹ năng khiến việc chuẩn hóa schema và kiểm thử trở nên đặc biệt quan trọng.

### Nên cải thiện

1. **Tạo một schema thống nhất cho cả 68 kỹ năng**
   Mỗi kỹ năng phải có:
   - `skill_id`, school, tier, role.
   - Cast type, target type, range.
   - Mana cost, cooldown, cast time.
   - Base damage/heal/shield.
   - Duration, radius, projectile speed.
   - Status effects và stacking rule.
   - Interrupt condition.
   - PvE/PvP behavior nếu có.
   - Client VFX/SFX và server gameplay behavior.
   - Scaling source và hard cap.

2. **Định nghĩa từ điển Role**
   - Damage, Burst, Sustain, Mobility, Control, Defense, Utility, Summon.
   - Một kỹ năng có thể có primary role và secondary role.
   - Mỗi role có ngân sách sức mạnh tương ứng.
   - Không cho kỹ năng có quá nhiều vai trò mạnh cùng lúc mà không trả giá.

3. **Chuẩn hóa Tier**
   - Tier không tự động nhân sát thương.
   - Cần ghi Tier ảnh hưởng đến độ phức tạp, điều kiện mở khóa, phạm vi hiệu ứng hay tính chiến thuật nào.
   - Đảm bảo kỹ năng Tier cao không chỉ là phiên bản có nhiều sát thương hơn.
   - Có bảng so sánh ngân sách sức mạnh giữa các Tier.

4. **Làm rõ tương tác nguyên tố**
   - Wet + Lightning.
   - Wet + Ice.
   - Burn + Plant.
   - Poison + Blood.
   - Gravity + Projectile.
   - Sound + Shield/Armor.
   - Các hiệu ứng có cộng dồn, thay thế hay triệt tiêu nhau?
   - Có giới hạn số reaction trên một mục tiêu trong một khoảng thời gian không?

5. **Bổ sung status effect registry**
   - ID, duration, amplifier, stacking, refresh, immunity, cleanse, source.
   - Phân biệt effect của vanilla với effect của mod.
   - Boss resistance và diminishing CC phải đọc từ cùng một hệ thống.

6. **Đặc tả cast mechanism**
   - Cast time, channeling, charge, projectile, instant, placement, zone, beam, stance.
   - Mỗi cơ chế cần có interrupt/cancel rule.
   - Khi người chơi bị đánh, đổi dimension, chết hoặc mất kết nối thì xử lý ra sao.
   - Không để các kỹ năng chỉ khác VFX nhưng cùng cách chơi.

7. **Kiểm tra lại Manual Stance**
   - Chốt cooldown chung hay cooldown riêng.
   - Làm rõ stance có thể đổi khi đang cast không.
   - Stance có tồn tại sau khi đổi hệ, chết, logout hay không.
   - Có animation/feedback rõ cho người chơi khác.
   - Kiểm tra xung đột phím V với keybind của mod khác.

8. **Bổ sung giới hạn hiệu ứng theo server**
   - Projectile tối đa mỗi người chơi.
   - AoE tối đa mỗi tick.
   - Số mục tiêu tối đa.
   - Giới hạn entity/block affected.
   - Throttle particle phía client.
   - Không cho client quyết định sát thương hoặc trạng thái mục tiêu.

9. **Bổ sung bảng kiểm thử kỹ năng**
   - Đủ Mana/thiếu Mana.
   - Mục tiêu miễn nhiễm.
   - Mục tiêu chết giữa lúc cast.
   - Chunk unload.
   - Đổi dimension.
   - Multiplayer và latency.
   - Boss có CC resistance.
   - Nhiều người cùng kích hoạt reaction.

10. **Kiểm tra tính công bằng giữa 17 hệ**
    - Mỗi hệ cần điểm mạnh, điểm yếu, counterplay.
    - Không để hệ có mobility + damage + control + defense cùng vượt trội.
    - Có benchmark theo cùng một tình huống chiến đấu, không chỉ so damage dummy.

### Nên giữ
- 17 hệ, 68 kỹ năng.
- 4 kiểu nội tại A/B/C/D.
- Mastery không giảm ICD nội tại.
- Bỏ Tier Damage Multiplier mặc định.

---

## 04_WEAPONS_TOOLS_FORGING_ENCHANTING.md — Vũ khí, công cụ và Enchant

**Đánh giá:** Archetype giúp vũ khí có bản sắc. Hybrid Vanilla + Magitech là hướng phù hợp với Vanilla-first. Cần làm rõ hơn vai trò vũ khí khi người chơi đã có 3 kỹ năng thường và 1 Ultimate.

### Nên cải thiện

1. **Chốt tổng số và danh sách vũ khí**
   - File hiện ghi 28 vũ khí (19 cũ + 9 mới).
   - Cập nhật Master Index, Architecture, Decision Log và báo cáo.
   - Mỗi item có ID duy nhất, archetype, recipe, tier, durability và repair material.

2. **Định nghĩa combat profile cho từng archetype**
   - Tốc độ đánh.
   - Reach.
   - Damage per hit.
   - DPS mục tiêu.
   - Knockback.
   - Recovery/endlag.
   - Stamina/Mana cost nếu có.
   - Độ hiệu quả khi đánh mob đơn và nhóm mob.
   - Vai trò PvE và utility.

3. **Làm rõ vũ khí bổ trợ hay thay thế ma pháp**
   - Xác định vũ khí là nguồn sát thương chính, công cụ mở combo hay phương án tiết kiệm Mana.
   - Kỹ năng vũ khí không được làm 17 hệ ma pháp mất giá trị.
   - Không yêu cầu người chơi phải dùng một vũ khí cụ thể mới chơi hiệu quả.

4. **Chuẩn hóa kỹ năng riêng của vũ khí**
   - Cooldown.
   - Điều kiện kích hoạt.
   - Mana/resource cost.
   - Server authority.
   - Quy tắc khi đổi vũ khí giữa lúc đang kích hoạt.
   - Có dùng chung cooldown với ma pháp không.

5. **Bổ sung durability/repair/economy**
   - Độ bền theo loại vũ khí.
   - Mức hao mòn theo hành động.
   - Repair cost.
   - Material sink ở endgame.
   - `eternal_temper` phải có giới hạn và không biến durability thành vô hạn trên thực tế.

6. **Hoàn thiện 17 công cụ**
   - Block reach.
   - Số block tối đa.
   - Kiểm tra claim/protection.
   - Fortune/Silk Touch interaction.
   - Tool durability cost.
   - Undo/rollback nếu thao tác bị gián đoạn.
   - Không phá block không được phép hoặc block có block entity ngoài phạm vi hỗ trợ.

7. **Enchant compatibility phải có quy tắc máy đọc được**
   - Mỗi enchant có slot group.
   - Max level.
   - Mutually exclusive list.
   - Stacking behavior.
   - Item tags hợp lệ.
   - Công thức xác định kết quả khi áp dụng nhiều enchant.

8. **Bổ sung tương thích với enchant Vanilla**
   - Xác định enchant Vanilla nào giữ nguyên.
   - Enchant nào bị chặn với Magitech.
   - Xử lý item đã enchant trước khi cài mod/cập nhật mod.
   - Không xóa enchant của người chơi khi nâng version.

9. **Đặc tả Magitech Anvil**
   - Input/output slots.
   - Recipe validation.
   - XP/material cost.
   - Thất bại có mất nguyên liệu không.
   - Có hỗ trợ automation không.
   - Server xử lý giao dịch nguyên tử để tránh duplication.

### Nên giữ
- 10 archetype.
- 17 công cụ sinh tồn.
- Hybrid Enchanting.
- Giới hạn 3 khe Magitech nếu đây là quyết định đã khóa.

---

## 05_MATERIALS_AND_ITEM_CATALOG.md — 216 vật phẩm và dependency matrix

**Đánh giá:** Có danh mục lớn và ma trận phụ thuộc là điểm mạnh. Đây cũng là nơi dễ phát sinh lỗi nhất nếu ID, recipe và nguồn rơi được nhập thủ công ở nhiều nơi.

### Nên cải thiện

1. **Tạo bảng dữ liệu máy đọc được**
   - Mỗi item một record.
   - `id`, display name, category, rarity, stack size, max durability.
   - source, recipe, output, usage, progression gate.
   - tags, tooltip, model, texture, loot table.
   - Không dùng tên hiển thị làm khóa định danh.

2. **Kiểm tra toàn bộ ID**
   - Trùng ID.
   - ID có trong recipe nhưng không có item.
   - Item không có nguồn thu thập/crafting.
   - Item không có công dụng.
   - Recipe tạo vòng lặp.
   - Item chỉ được dùng trong một recipe không thể tiếp cận ở progression hiện tại.

3. **Bổ sung kinh tế đầu vào/đầu ra**
   - Chi phí trung bình để tạo từng item.
   - Số lượng cần cho một lần craft.
   - Nguồn farm chính.
   - Tốc độ sản xuất dự kiến.
   - Có thể farm AFK không.
   - Có tạo vòng lặp sinh tài nguyên vô hạn không.

4. **Phân loại vật phẩm theo vòng đời**
   - Early game.
   - Mid game.
   - Late game.
   - Endgame.
   - Quest-only.
   - Boss-exclusive.
   - Cosmetic/collection.
   - Deprecated/legacy.

5. **Đặc tả item tiêu hao**
   - Cooldown.
   - Stack behavior.
   - Combat restriction.
   - Saturation rule.
   - Death/logout behavior.
   - Có thể dùng trong offhand không.
   - Có thể tự động dùng bằng dispenser/hopper không.

6. **Kiểm tra vật phẩm có thể phá cân bằng**
   - Instant Mana.
   - Max Mana permanent food.
   - Spell vamp.
   - Phoenix/rebirth item.
   - Unbreakable replacement.
   - Boss drop độc quyền.
   - Mọi vật phẩm tăng chỉ số vĩnh viễn cần có cap hoặc diminishing return.

7. **Chuẩn hóa item dependency matrix**
   - Mỗi item phải có nguồn vào và nơi tiêu thụ.
   - Ghi rõ nguồn là mining, mob drop, boss drop, structure loot, quest hay crafting.
   - Xác định item nào là bottleneck có chủ đích.
   - Không kết luận “khép kín” nếu chưa chạy graph validation.

8. **Bổ sung migration cho item cũ**
   - ID đổi tên.
   - Item bị loại bỏ.
   - Recipe thay đổi.
   - Item trong inventory/chest/player data khi nâng phiên bản.
   - Có fallback item hoặc conversion recipe không.

9. **Tách data khỏi văn bản**
   - Markdown dùng để giải thích.
   - JSON/JSON5/CSV hoặc định dạng phù hợp làm dữ liệu triển khai.
   - Từ dữ liệu đó có thể sinh bảng Markdown để tránh sai lệch thủ công.

### Nên giữ
- 216 item catalog.
- Ma trận dependency 14 cột.
- ID namespace `arcanaworld`.

---

## 06_BLOCKS_AND_MAGITECH_MACHINES.md — Máy móc Magitech

**Đánh giá:** Có dây chuyền sản xuất và mô-đun nâng cấp, nhưng cần đặc tả máy như một hệ thống có input/output, năng lượng, trạng thái, automation và giới hạn server.

### Nên cải thiện

1. **Dùng một schema chung cho 19 máy/khối chức năng**
   - Block ID.
   - Block entity hay block thường.
   - Input slots, output slots.
   - Energy/Mana cost.
   - Processing time.
   - Capacity.
   - Upgrade slots.
   - Redstone behavior.
   - Hopper behavior.
   - GUI.
   - Persistence.
   - Chunk unload behavior.

2. **Định nghĩa state machine của máy**
   - IDLE.
   - RUNNING.
   - PAUSED_NO_POWER.
   - PAUSED_NO_INPUT.
   - OUTPUT_BLOCKED.
   - OVERHEATED.
   - DISABLED.
   - ERROR.
   - Quy định chuyển trạng thái và feedback cho người chơi.

3. **Đặc tả automation**
   - Hopper input/output side.
   - Redstone enable/disable.
   - Comparator output.
   - Sided inventory.
   - Filter/tag.
   - Chống hopper loop.
   - Chống item duplication khi chunk unload hoặc server restart.

4. **Làm rõ 5 module nâng cấp**
   - Module nào được gắn vào máy nào.
   - Mỗi máy tối đa bao nhiêu module.
   - Có thể gắn trùng loại không.
   - Thứ tự xử lý modifier.
   - Speed không được tăng throughput vượt giới hạn an toàn.
   - Automation không tự tạo nguyên liệu.

5. **Chuẩn hóa Mana/Pylon**
   - Tách rõ bán kính cấp điện máy và bán kính buff người chơi.
   - Quy tắc nhiều Pylon chồng vùng.
   - Đường truyền qua block/chiều cao/chunk boundary.
   - Người chơi trong vùng khi Pylon bị phá.
   - OOC regen chỉ áp dụng đúng trạng thái.

6. **Meditation Mat và Incense**
   - Xác định buff có cộng dồn không.
   - Điều kiện người chơi phải đứng/ngồi yên.
   - Có bị hủy khi nhận sát thương không.
   - Có thể dùng nhiều Mat/Incense không.
   - Giới hạn XP theo thời gian để tránh AFK farm.

7. **Sprinkler**
   - Làm rõ cách chọn tối đa 16 cây.
   - Thứ tự ưu tiên cây.
   - Chunk unload.
   - Cây không hợp lệ.
   - Crop growth stage.
   - Server tick budget.
   - Không tác động đến randomTickSpeed toàn cục.

8. **Bổ sung machine test**
   - Save/load.
   - Chunk unload/reload.
   - Server restart.
   - Hopper automation.
   - Redstone spam.
   - Full output inventory.
   - Nhiều máy cùng hoạt động.
   - Người chơi không có quyền truy cập.

### Nên giữ
- Magitech Production Triad.
- 5 Upgrade Modules.
- Local crop scheduling.
- Tách bán kính Pylon.

---

## 07_STRUCTURES_AND_WORLDGEN.md — Cấu trúc, dungeon, Rift và Boss Arena

**Đánh giá:** Có phân nhóm structure và đã chú ý an toàn phiên đấu. Cần biến đặc tả worldgen thành quy tắc sinh thế giới có thể tái lập, không phá địa hình vanilla và không gây lỗi multiplayer.

### Nên cải thiện

1. **Tạo bảng registry cho mọi structure**
   - Structure ID.
   - Structure set.
   - Biome tag hợp lệ.
   - Dimension.
   - Placement type.
   - Spacing/separation/salt.
   - Y range.
   - Terrain adaptation.
   - Loot table.
   - Mob spawn.
   - Jigsaw pool nếu có.

2. **Phân biệt structure, structure set, template pool và dimension**
   - Dùng thuật ngữ đúng theo Minecraft 1.21.1.
   - Mỗi ID có một định nghĩa.
   - Không để dimension ID bị dùng nhầm làm biome ID hoặc structure ID.

3. **Bổ sung chống sinh đè/chồng cấu trúc**
   - Khoảng cách giữa dungeon.
   - Tránh spawn trong ocean/void/biome không hợp lệ.
   - Tránh cắt xuyên village/stronghold/trial chamber quan trọng.
   - Có xử lý địa hình dốc, hang và mặt nước.

4. **Đặc tả loot**
   - Loot table ID.
   - Pool/roll.
   - Weight.
   - Guaranteed item.
   - Progression gate.
   - Anti-farm/respawn behavior.
   - Không để boss/structure tạo nguồn tài nguyên vô hạn.

5. **Boss Arena session lifecycle**
   - Session ID.
   - Owner/party.
   - ReturnAnchor.
   - Boss lock.
   - Completion lock.
   - Timeout.
   - Cleanup.
   - Server restart recovery.
   - Disconnect/reconnect.
   - Người chơi chết khi đồng đội vẫn đang chiến đấu.
   - Hai party không được dùng chung một instance nếu thiết kế yêu cầu tách biệt.

6. **Định nghĩa rõ chế độ solo/co-op**
   - Party size tối đa.
   - Boss scaling.
   - Loot distribution.
   - Người vào sau có được nhận thưởng không.
   - Disconnect có làm boss reset không.
   - Chống người chơi ngoài party can thiệp.

7. **Bổ sung kiểm thử worldgen theo seed**
   - Nhiều seed độc lập.
   - Nhiều loại địa hình.
   - Biome biên.
   - Chunk border.
   - Nether/End nếu có tích hợp.
   - World đã tạo trước khi cài mod.
   - World upgrade từ phiên bản mod cũ.

### Nên giữ
- Tách Dimension ID và Biome ID.
- Boss Arena Safety.
- Các nhóm structure Vanilla/custom/Rift.

---

## 08_ENTITIES_MOBS_AND_BEAST_TAMING.md — Mob, Boss và hệ thống Linh Thú

**Đánh giá:** Boss nhiều phase và hệ thống Linh Thú có tiềm năng tạo gameplay endgame. Cần làm rõ AI, threat, scaling và quyền điều khiển trong multiplayer.

### Nên cải thiện

1. **Chuẩn hóa entity schema**
   - Entity ID.
   - Health, armor, damage.
   - Movement speed.
   - Follow range.
   - Knockback resistance.
   - Spawn conditions.
   - Loot table.
   - Elemental resistance.
   - Status immunity.
   - Despawn rule.
   - Persistence.
   - Targeting rule.

2. **Đặc tả AI theo state machine**
   - Idle.
   - Patrol.
   - Alert.
   - Chase.
   - Attack.
   - Ability.
   - Stagger.
   - Retreat/phase transition.
   - Death.
   - Mỗi state có điều kiện vào/ra và cooldown.

3. **Boss Phase phải có trigger rõ**
   - HP threshold hoặc event trigger.
   - Thời gian chuyển phase.
   - Có miễn nhiễm sát thương trong lúc chuyển phase không.
   - Attack pattern.
   - Telegraph/warning.
   - Counterplay.
   - Điều kiện reset.
   - Xử lý boss bị kéo khỏi arena hoặc chunk unload.

4. **Chuẩn hóa kháng nguyên tố**
   - Resistance multiplier.
   - Immunity.
   - Vulnerability.
   - Status effect resistance.
   - CC diminishing return.
   - Thời gian reset diminishing return.
   - Không để boss miễn nhiễm quá nhiều khiến một hệ mất hoàn toàn tác dụng.

5. **Linh Thú: chuẩn hóa thuật ngữ và vòng đời**
   - Dùng `Linh Thú` / `Spirit Beast`, không dùng `Pet` trong tiêu đề người dùng.
   - Tách thuần hóa, sở hữu, triệu hồi, thu hồi, hồi sinh và tiến hóa.
   - Xác định Linh Thú chết có mất vĩnh viễn không.
   - Cách hồi phục và thời gian hồi phục.
   - Giới hạn số Linh Thú sở hữu và số Linh Thú hoạt động.

6. **Đặc tả lệnh điều khiển Linh Thú**
   - Follow.
   - Stay.
   - Guard.
   - Assist.
   - Passive.
   - Target selection.
   - Recall.
   - Behavior khi chủ nhân đổi dimension/chết/logout.
   - Quyền sở hữu và chống người khác điều khiển.

7. **Song Thú**
   - Làm rõ ngân sách 1.35x được phân bổ thế nào theo vai trò.
   - Cách tính nếu hai Linh Thú cùng vai trò.
   - Một Linh Thú chết/không triệu hồi thì ngân sách còn lại xử lý ra sao.
   - Không cộng dồn hai kỹ năng khống chế vượt giới hạn.
   - Test với nhiều người chơi cùng triệu hồi.

8. **Thuần hóa**
   - Điều kiện HP.
   - Thời gian channel.
   - Tỉ lệ thành công.
   - Kháng thuần hóa.
   - Giới hạn thử lại.
   - Tương tác khi mob bị người khác đánh.
   - Không cho capture boss/elite nếu chưa được cho phép.

9. **Bổ sung test multiplayer**
   - Owner disconnect.
   - Owner chết.
   - Dimension change.
   - Server restart.
   - Linh Thú bị kẹt địa hình.
   - Hai người cùng cố thuần hóa.
   - Đạt giới hạn entity.

### Nên giữ
- Ba vai trò Linh Thú.
- Tách Evolution/Profession/Gear.
- Ngân sách Song Thú 1.35x nếu đã được chốt.

---

## 09_PROFESSIONS_AND_SKILL_TREES.md — Nghề nghiệp và cây kỹ năng

**Đánh giá:** Bốn nghề có phạm vi khác nhau và hướng tránh cộng thẳng combat stat là hợp lý. Cần bảo đảm nghề tạo ra chuyên môn có giá trị mà không biến thành điều kiện bắt buộc.

### Nên cải thiện

1. **Đặc tả vòng đời nghề**
   - Người chơi chọn một nghề hay có thể học tất cả?
   - Có thể đổi nghề không?
   - Chi phí đổi nghề.
   - Có mất cấp/perk không.
   - Có giới hạn respec không.
   - Nghề có bị khóa theo phe hay quest không.

2. **Làm rõ XP nghề**
   - Hành động nào tạo XP.
   - XP theo số lượng hay chất lượng.
   - Diminishing return.
   - Chống AFK.
   - Giới hạn XP theo ngày/tuần nếu cần.
   - Công thức level 1–100.

3. **Định nghĩa từng perk theo schema**
   - Unlock level.
   - Effect.
   - Cap.
   - Conditions.
   - Cooldown.
   - Stack rule.
   - Interaction với item/machine/skill.
   - Tooltip.
   - Test case.

4. **Bảo đảm nghề không khóa nội dung**
   - Người không có Blacksmith vẫn có đường sửa/chế tạo cơ bản.
   - Người không có Apothecary vẫn có nguồn thuốc.
   - Người không có Engineer vẫn sử dụng được máy cơ bản.
   - Rift Stalker không độc quyền toàn bộ nội dung Linh Thú.
   - Nghề tạo lợi thế chuyên môn, không tạo độc quyền bắt buộc.

5. **Kinh tế người chơi**
   - NPC mua/bán theo bảng giá nào.
   - Có giá động hay cố định.
   - Chống exploit mua rẻ bán đắt.
   - Giới hạn giao dịch.
   - Hỗ trợ server economy và multiplayer.
   - Có sink tiền tệ để tránh lạm phát không.

6. **NPC 3-tab**
   - Tab nào có chức năng gì.
   - Mở/đóng GUI.
   - Giao dịch atomic.
   - NPC bị tấn công hoặc chunk unload.
   - Nhiều người dùng cùng NPC.
   - Quyền truy cập và chống exploit packet.

7. **Bổ sung build nghề mẫu**
   - Ví dụ người chơi solo.
   - Người chuyên sản xuất.
   - Người chuyên khám phá.
   - Người chuyên Linh Thú.
   - Chứng minh không có một nghề luôn tối ưu.

### Nên giữ
- Bốn nghề.
- Cây kỹ năng ba bậc.
- Hướng utility/production/care thay vì tăng raw combat stat.

---

## 10_BIOMES_CATALOG.md — Biome và địa chất

**Đánh giá:** Đã có giới hạn coverage và tích hợp Vanilla. Cần kiểm tra thuật toán bằng dữ liệu thực nghiệm, tránh chỉ chứng minh bằng công thức trên giấy.

### Nên cải thiện

1. **Làm rõ định nghĩa coverage**
   - Tính theo diện tích bề mặt hay toàn bộ thể tích chunk?
   - Tính trong vùng đo bao nhiêu block/chunk?
   - Tính theo biome source hay biome thực tế sau generation?
   - Biome underground có được tính vào 12% không?
   - Biome arena có nằm trong giới hạn không?

2. **Định nghĩa chính xác thuật toán**
   - Region Hash Gate.
   - Multi-Noise parameters.
   - Hyperbox bounds.
   - Priority khi nhiều biome cùng match.
   - Fallback biome.
   - Seed determinism.
   - Biome transition behavior.

3. **Bổ sung kiểm chứng bằng seed sweep**
   - Chạy nhiều seed.
   - Đo tỷ lệ biome trong vùng lớn.
   - Đo phân bố theo từng climate zone.
   - Đo khoảng cách giữa các biome.
   - Ghi kết quả min/median/max, không chỉ một con số 10.8%.

4. **Đặc tả 21 trường của mỗi biome**
   - Mỗi trường phải có kiểu dữ liệu, đơn vị, giá trị hợp lệ và ý nghĩa.
   - Trường nào là worldgen input, trường nào chỉ là mô tả.
   - Không dùng một bảng vừa làm lore vừa làm thông số code.

5. **Địa chất/quặng**
   - File 05 là SSOT cho ore ID và range.
   - File 10 chỉ mô tả biome/geology modifier.
   - Làm rõ exposed ore có thay thế deep ore hay là feature độc lập.
   - Kiểm tra ore không spawn trong biome sai hoặc vượt Y range.

6. **Tích hợp Vanilla**
   - Không làm mất biome Vanilla.
   - Kiểm tra village/structure placement.
   - Kiểm tra climate continuity.
   - Tránh biome dị biến tạo thành mảng quá nhỏ hoặc quá lớn.
   - Không làm thay đổi worldgen đã tạo trong world cũ ngoài phạm vi cho phép.

7. **Bổ sung visual identity**
   - Palette block.
   - Foliage/water/sky color.
   - Ambient sound.
   - Fog.
   - Particle.
   - Mob spawn.
   - Landmark.
   - Tài nguyên đặc trưng.
   - Điểm gameplay khiến biome đáng khám phá.

### Nên giữ
- Tích hợp trực tiếp vào biome Vanilla.
- Mục tiêu giới hạn diện tích dị biến.
- Phân bố quặng dựa trên địa chất/độ cao/biome.

---

## 11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md — Đặc tả cải tiến và quy tắc triển khai

**Đánh giá:** Đây là tài liệu có quyền định hướng lớn nhất, nhưng hiện vừa là design spec, vừa là implementation guide, vừa là test plan. Cần tránh việc các file chuyên ngành và File 11 cùng chứa hai phiên bản thông số khác nhau.

### Nên cải thiện

1. **Chuyển thành tài liệu quyết định và quy tắc**
   - File 11 ghi quyết định, rationale, phạm vi tác động và tiêu chí nghiệm thu.
   - File 02–10 giữ thông số chuyên ngành.
   - Không copy toàn bộ bảng thông số sang File 11 nếu không cần thiết.

2. **Mỗi IMP cần có trạng thái rõ**
   - `PROPOSED`, `APPROVED`, `LOCKED`, `IMPLEMENTED`, `VERIFIED`, `DEPRECATED`.
   - Người phê duyệt/ngày phê duyệt nếu dự án có quản lý version.
   - Danh sách file bị ảnh hưởng.
   - Test ID liên quan.

3. **Tách thông số final và starting value**
   - `FINAL`: đã khóa.
   - `STARTING_VALUE`: dùng để prototype, phải test.
   - `TBD`: chưa được quyết định.
   - `EXAMPLE`: chỉ minh họa.
   - Không cho AI tự nâng `STARTING_VALUE` thành `FINAL`.

4. **Thêm Decision Gate cho các TBD**
   - Điều kiện cần để quyết định.
   - Phương án A/B.
   - Tác động đến gameplay/code.
   - Đề xuất mặc định.
   - Người có quyền chốt.
   - Không cho AI tự lấp TBD.

5. **Chuẩn hóa thuật ngữ**
   - `Linh Thú` / `Spirit Beast`.
   - Không dùng `Pet` trong tiêu đề và văn bản người dùng.
   - Giữ technical identifiers đã phát hành để tránh phá compatibility.

6. **Làm rõ Power Budget**
   - Ngân sách là damage, effective health, uptime, control hay tổng hợp?
   - Đo trong khoảng thời gian nào?
   - So sánh solo/party/boss/normal mob.
   - Công thức phân bổ 1.35x cho Song Thú phải có ví dụ số.

7. **Bổ sung Implementation Contract**
   - AI phải đọc những file nào.
   - Trước khi code phải xuất danh sách class/registry/data cần tạo.
   - Không đổi ID đã khóa.
   - Không tự tạo tính năng ngoài scope.
   - Không đánh dấu hoàn thành khi chưa chạy test.
   - Báo rõ file thay đổi và test log.

8. **Tách Test Plan khỏi Test Result**
   - Test Matrix là kế hoạch.
   - Test Result cần build version, environment, seed, số người chơi, log và kết quả.
   - Không dùng từ PASS nếu chưa có bằng chứng chạy test.

9. **Thêm quy trình thay đổi**
   - Một thay đổi phải cập nhật SSOT trước.
   - Cập nhật file phụ thuộc.
   - Chạy validator.
   - Cập nhật Decision Log/Audit/Validation.
   - Tăng version.

### Nên giữ
- 20 IMP.
- Shared Power Budget.
- Các quy tắc cấm AI tự ý thay đổi.
- Roadmap 8 Phase.

---

## DESIGN_DECISION_LOG.md — Nhật ký quyết định

**Đánh giá:** Cần thiết để ngăn AI tự diễn giải. Cần trở thành nhật ký quyết định có thể truy vết, không chỉ là bảng tổng hợp trạng thái hiện tại.

### Nên cải thiện

1. Mỗi quyết định có:
   - ID.
   - Ngày.
   - Trạng thái.
   - Vấn đề gốc.
   - Các phương án đã cân nhắc.
   - Quyết định cuối.
   - Lý do.
   - Hệ quả tích cực/tiêu cực.
   - File SSOT.
   - File phụ thuộc.
   - Test ID.
   - Quyết định thay thế nếu có.

2. **Tách quyết định và đề xuất**
   - Không đưa một giá trị đề xuất vào bảng quyết định đã khóa.
   - Gắn `TBD` rõ ràng.
   - Không ghi `LOCKED` nếu chưa có lựa chọn cuối.

3. **Giải quyết các mục TBD**
   - Mỗi TBD cần owner, tác động và thời điểm cần quyết định.
   - Nếu chưa cần quyết định để code Phase hiện tại, ghi rõ phase nào bị chặn.

4. **Thêm Supersedes**
   - Khi quyết định mới thay quyết định cũ, giữ lịch sử.
   - Không xóa quyết định cũ mà không để dấu vết.

5. **Thêm consistency check**
   - Số lượng vũ khí.
   - Ore ID/range.
   - Mana consumable saturation.
   - Stance cooldown.
   - Thuật ngữ Linh Thú.
   - Trạng thái các Phase.

---

## DOCUMENT_AUDIT.md — Báo cáo kiểm toán tài liệu

**Đánh giá:** Hữu ích nhưng nên phân biệt rõ kiểm toán nội dung với kiểm chứng triển khai. Audit không nên kết luận một cơ chế “đúng” chỉ vì hai file cùng ghi một giá trị.

### Nên cải thiện

1. Mỗi phát hiện có:
   - Finding ID.
   - Severity.
   - File/section/line.
   - Mô tả vấn đề.
   - Bằng chứng.
   - SSOT được dùng để đối chiếu.
   - Hành động sửa.
   - Trạng thái.
   - Người/agent xử lý.

2. **Phân loại lỗi**
   - `CONTRADICTION`: hai nguồn mâu thuẫn.
   - `MISSING_SPEC`: thiếu đặc tả.
   - `ORPHAN_ID`: ID không có định nghĩa.
   - `UNUSED_CONTENT`: nội dung không có nơi sử dụng.
   - `IMPLEMENTATION_RISK`: có nguy cơ lỗi runtime.
   - `BALANCE_RISK`: nguy cơ mất cân bằng.
   - `UNVERIFIED_CLAIM`: kết luận chưa có bằng chứng.

3. **Không chỉ kiểm tra sự trùng khớp**
   - Hai file có thể cùng ghi một thông số sai.
   - Audit phải kiểm tra đúng SSOT và trạng thái quyết định.

4. **Tạo bảng issue tracking**
   - Open.
   - In Progress.
   - Resolved.
   - Verified.
   - Deferred.
   - Mỗi issue phải có cách xác nhận đã sửa.

5. **Bổ sung audit tự động**
   - Trích ID từ Markdown.
   - Kiểm tra ID trùng.
   - Kiểm tra link nội bộ.
   - Kiểm tra tổng số item/weapon/biome.
   - Kiểm tra các giá trị quan trọng xuất hiện ở nhiều file.

---

## DOCUMENT_VALIDATION_REPORT.md — Báo cáo kiểm chứng

**Đánh giá:** Cần chỉnh cách dùng từ PASS. Báo cáo hiện có nguy cơ khiến người đọc hiểu rằng hệ thống đã chạy và hoạt động trong game.

### Nên cải thiện

1. **Tách 4 tầng validation**
   - `DOC_VALIDATED`: nội dung tài liệu nhất quán.
   - `STATIC_VALIDATED`: ID/schema/recipe/config đã qua validator.
   - `BUILD_VALIDATED`: project compile thành công.
   - `RUNTIME_VALIDATED`: đã chạy trong Minecraft.
   - `MULTIPLAYER_VALIDATED`: đã thử với server và nhiều client.

2. **Mỗi kết quả PASS phải có bằng chứng**
   - Build number/commit hash.
   - Minecraft/Fabric/Java version.
   - Test ID.
   - Seed.
   - Số người chơi.
   - Log hoặc đường dẫn artifact.
   - Ngày chạy.

3. **Phase Report không được giả định Phase đã thực thi**
   - Nếu mới là kế hoạch, trạng thái là `NOT STARTED` hoặc `PLANNED`.
   - Nếu AI đã sửa file nhưng chưa chạy game, ghi `IMPLEMENTED — NOT RUNTIME TESTED`.
   - Chỉ ghi PASS đúng tầng đã kiểm chứng.

4. **Thêm test result schema**
   - Test ID.
   - Preconditions.
   - Steps.
   - Expected.
   - Actual.
   - Pass/Fail.
   - Evidence.
   - Known issue.

5. **Bổ sung regression test**
   - Mỗi lần sửa Mana phải test lại kỹ năng, Pylon, máy tu luyện và consumable.
   - Mỗi lần sửa item phải test recipe, loot và dependency.
   - Mỗi lần sửa worldgen phải test seed mới và world cũ.

6. **Thêm Release Gate**
   - Không release nếu còn lỗi Critical/High.
   - Không release nếu registry ID bị trùng.
   - Không release nếu save migration chưa test.
   - Không release nếu multiplayer authority chưa kiểm tra.

---

## SYSTEM_ARCHITECTURE.md — Kiến trúc hệ thống và kỹ thuật Fabric

**Đánh giá:** Đã có phân tầng và một số manager/framework cụ thể. Đây là file cần được nâng từ sơ đồ khái niệm lên kiến trúc kỹ thuật đủ để triển khai.

### Nên cải thiện

1. **Sửa ngay mọi thông số tổng hợp sai**
   - Vũ khí 27/28.
   - Ember ore ID và Y range.
   - Tổng item.
   - Các thuật ngữ Pet/Linh Thú.
   - Mọi nội dung phải lấy từ SSOT tương ứng.

2. **Bổ sung package/module structure**
   - `registry`
   - `data`
   - `magic`
   - `combat`
   - `mana`
   - `entity`
   - `spiritbeast`
   - `machine`
   - `worldgen`
   - `network`
   - `component`
   - `client`
   - `datagen`
   - `config`
   Đây là gợi ý tổ chức; cần khớp với cấu trúc repo thực tế trước khi áp dụng.

3. **Định nghĩa trách nhiệm class**
   - Manager nào sở hữu state.
   - Handler nào chỉ xử lý event.
   - Service nào chứa business logic.
   - Registry nào đăng ký content.
   - Không để một class xử lý cả networking, combat, persistence và GUI.

4. **Đặc tả luồng client/server**
   - Client gửi intent nào.
   - Server validate điều kiện nào.
   - Server thay đổi state nào.
   - Server gửi packet đồng bộ gì.
   - Client chỉ render UI/VFX, không quyết định damage/loot/ownership.

5. **Networking contract**
   - Packet ID.
   - Direction.
   - Payload schema.
   - Validation.
   - Rate limit.
   - Version compatibility.
   - Hành vi khi packet lỗi hoặc client gửi dữ liệu giả.

6. **Persistence contract**
   - Player data.
   - Entity data.
   - Block entity data.
   - World saved data.
   - Boss session.
   - Spirit Beast ownership.
   - Version migration.
   - Default value khi đọc dữ liệu cũ/thiếu/corrupt.

7. **Đặc tả event lifecycle**
   - Player join/quit/death/respawn.
   - Dimension change.
   - Server start/stop.
   - Chunk load/unload.
   - Entity load/unload.
   - Block entity tick.
   - Đảm bảo listener không đăng ký trùng và task không bị rò rỉ.

8. **Đặc tả performance budget**
   - Tick budget cho machine.
   - Entity AI.
   - Projectile.
   - AoE scan.
   - Crop scheduler.
   - Packet rate.
   - Particle chỉ ở client.
   - Có profiling procedure và ngưỡng cảnh báo.

9. **Thêm error handling và logging**
   - Log level.
   - Error code.
   - Context ID.
   - Không spam log mỗi tick.
   - Có debug mode.
   - Có cách tái hiện bug.

10. **Thêm data-driven pipeline**
    - Skill definitions.
    - Item definitions.
    - Recipes.
    - Loot tables.
    - Mob attributes.
    - Config values.
    - Schema validation.
    - Reload behavior.
    - Không hardcode cùng một chỉ số ở nhiều class.

11. **Thêm compatibility và migration**
    - Fabric API version.
    - Dependency list.
    - Mod ID/version.
    - Config migration.
    - Save compatibility.
    - Behavior khi mod dependency thiếu.

### Nên giữ
- Server authority.
- SSOT matrix.
- Tách client presentation và gameplay authority.
- Lưu trữ dữ liệu người chơi có phiên bản.

---

# 3. Các cải tiến xuyên suốt toàn bộ dự án

## 3.1. Tạo bộ dữ liệu chuẩn duy nhất

Nên có một thư mục dữ liệu chuẩn, ví dụ:

```text
docs/
  integrated_rework/
  schemas/
  generated/

src/main/resources/data/arcanaworld/
  skills/
  recipes/
  loot_tables/
  tags/
  worldgen/
```

Không bắt buộc dùng đúng cấu trúc trên nếu repo đã có quy ước riêng. Mục tiêu là:
- Dữ liệu có schema.
- ID không nhập lại tùy tiện.
- Markdown là tài liệu giải thích.
- Có thể tự động sinh bảng catalog từ dữ liệu chuẩn.
- Validator có thể phát hiện lỗi trước khi build.

## 3.2. Tạo thuật ngữ chuẩn (Glossary)

Tối thiểu cần thống nhất:
- Core Realm / Linh Hải Bản Thể.
- Elemental Realm / Cảnh Giới Nguyên Tố.
- School Mastery / Thông Thạo Hệ.
- Passive / Nội tại.
- Manual Stance / Thế chủ động.
- Rift / Vết Nứt.
- Spirit Beast / Linh Thú.
- Magitech Infusion / Phụ Gia Magitech.
- Combat / OOC.
- Dimension / Biome / Structure / Structure Set.

Mỗi thuật ngữ có một tên ưu tiên, tên tiếng Anh và định nghĩa. Không dùng nhiều từ khác nhau cho cùng một cơ chế.

## 3.3. Tạo ID convention

Quy tắc đề xuất:
- ID kỹ thuật luôn lowercase `snake_case`.
- Namespace luôn `arcanaworld`.
- Không tái sử dụng ID đã phát hành cho nội dung khác.
- ID bị deprecated phải có mapping.
- Display name có thể thay đổi, ID không đổi tùy tiện.

## 3.4. Tạo bảng cân bằng toàn cục

Các hệ thống cần được đo trên cùng một chuẩn:
- Damage per second.
- Burst damage.
- Effective health.
- Healing per second.
- Crowd-control uptime.
- Mobility uptime.
- Mana cost per minute.
- Resource cost per minute.
- Boss clear time.
- Survival rate.
- Utility value.

Không chỉ cân bằng từng kỹ năng riêng lẻ; phải cân bằng build tổng hợp gồm ma pháp + vũ khí + enchant + nghề + Linh Thú + vật phẩm.

## 3.5. Quy trình làm việc với AI triển khai

Mỗi Phase nên bắt buộc AI nộp:

1. **Pre-implementation report:** file đã đọc, SSOT, các quyết định áp dụng, dependency.
2. **Implementation plan:** class/file/registry/data sẽ thêm hoặc sửa.
3. **Implementation:** code và dữ liệu.
4. **Build report:** lệnh build, kết quả và lỗi.
5. **Test report:** test đã chạy, test chưa chạy, kết quả và log.
6. **Changed files:** danh sách file thay đổi.
7. **Known issues:** vấn đề còn tồn tại.
8. **Next phase readiness:** đủ điều kiện chuyển Phase hay chưa.

AI không được ghi `PASS` cho test chưa chạy, không được tự giải quyết TBD, không được tự đổi ID hoặc thông số LOCKED.

---

# 4. Thứ tự ưu tiên đề xuất (Đã hoàn tất 100% tại bản `v2.2.0`)

## P0 — Phải sửa trước khi giao AI triển khai

- [x] Đồng bộ số vũ khí (**28 Vũ khí thuộc 10 Archetypes**) và mọi số tổng hợp (**216 Vật phẩm**, **19 Máy móc/Khối chức năng**, **35 Phụ gia Magitech**).
- [x] Sửa Ember Ore ID/range trong Architecture (`arcanaworld:ore_ember_deep` ở $Y = -64 \rightarrow -16$ và `arcanaworld:ore_ember_barrens_exposed` ở $Y = -16 \rightarrow +40$).
- [x] Chốt quy tắc Mana consumable saturation (Cửa sổ `30.0s`, `CD: 6.0s`: Viên 1–2 hồi `100%` = `60 Mana`, Viên 3–4 hồi `50%` = `30 Mana`, Viên 5+ hồi `25%` = `15 Mana`).
- [x] Chốt Stance cooldown (`6.0s–8.0s`: `metal` `6s`, `sound` `6s`, `gravity` `7s`, `shadow` `8s`) và cập nhật báo cáo.
- [x] Chuẩn hóa thuật ngữ **`Linh Thú` (`Spirit Beast`)** và **`Chế Độ Song Thú` (`Dual Spirit Beast Mode`)**.
- [x] Sửa các tuyên bố PASS chưa có bằng chứng runtime (Tách 5 tầng: `DOC_VALIDATED`, `STATIC_VALIDATED`, `BUILD_VALIDATED`, `RUNTIME_VALIDATED`, `MULTIPLAYER_VALIDATED`).
- [x] Phân loại chính xác `FINAL (LOCKED)` / `STARTING_VALUE` / `TBD` (kèm Decision Gate cho `TBD-02-01`..`04`).
- [x] Sửa đường dẫn tuyệt đối trong Master Index và toàn bộ tài liệu sang đường dẫn tương đối chuẩn repo (`./...`).

## P1 — Nên hoàn thiện trước khi code hệ thống tương ứng

- [x] Schema chung cho 68 kỹ năng (`./schemas/skill.schema.json` & File `03`).
- [x] Schema cho 216 vật phẩm và recipe (`./schemas/item.schema.json` & Bảng đầy đủ `001`–`216` trong File `05`).
- [x] State machine 8 bước cho máy móc (`./schemas/machine.schema.json` & File `06`).
- [x] AI state machine 9 bước cho mob/boss (`./schemas/entity.schema.json` & File `08`).
- [x] Linh Thú lifecycle, 7 lệnh điều khiển và multiplayer ownership (File `08`).
- [x] Worldgen registry/placement/seed tests (`./schemas/structure.schema.json`, `./schemas/biome.schema.json`, File `07` & File `10`).
- [x] Nghề nghiệp XP/perk schema (36 Perks)/respec & non-mandatory Solo guarantee (File `09`).
- [x] Networking (`CustomPayload` C2S/S2C) và persistence contract (`schema_version: 220` trong `SYSTEM_ARCHITECTURE.md`).

## P2 — Nâng chất lượng và khả năng mở rộng

- [x] Quest framework và faction reputation (`-1000..+3000` trong File `01`).
- [x] Glossary & ID Convention (`00_MASTER_INDEX.md` Mục 4 & 5.1).
- [x] Data-driven pipeline (`SYSTEM_ARCHITECTURE.md` Mục 8.2 & `./schemas/*.schema.json`).
- [x] Automated documentation validator (`./scripts/validate_docs.py`).
- [x] Global build balance benchmark (`00_MASTER_INDEX.md` Mục 5.2).
- [x] Performance profiling budget (`<= 3.50 ms/tick` trong `SYSTEM_ARCHITECTURE.md` Mục 7.2).
- [x] Save migration and backward compatibility suite (File `05` Mục 6 & `SYSTEM_ARCHITECTURE.md` Mục 6.3).

---

# 5. Đề xuất định nghĩa “Baseline sẵn sàng triển khai”

Chỉ nên đánh dấu bộ tài liệu là `IMPLEMENTATION READY` khi đáp ứng tất cả điều kiện:

1. Không còn mâu thuẫn P0.
2. Mỗi nhóm dữ liệu có một SSOT rõ ràng.
3. Không có ID trùng hoặc ID tham chiếu không tồn tại.
4. Mọi thông số ảnh hưởng gameplay được gắn `FINAL`, `STARTING_VALUE` hoặc `TBD`.
5. TBD có owner và không bị AI tự quyết định.
6. Mọi hệ thống có input, output, state, failure behavior và persistence rule.
7. Có acceptance criteria và test cases.
8. Có quy tắc client/server.
9. Có quy tắc save migration.
10. Báo cáo validation phản ánh đúng mức độ kiểm chứng thực tế.

**Kết luận:** Không cần viết lại toàn bộ Arcana World từ đầu. Hướng tốt nhất là giữ cấu trúc và những quyết định thiết kế đang có, sửa các mâu thuẫn P0, sau đó bổ sung schema và các trường hợp biên theo từng hệ thống. Như vậy sẽ giảm nguy cơ AI tự sáng tạo thêm luật, đồng thời không làm mất những ý tưởng tốt đã được thống nhất.
