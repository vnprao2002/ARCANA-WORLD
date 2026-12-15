# ARCANA WORLD — ĐẶC TẢ KỸ THUẬT KHỐI CHỨC NĂNG, MÁY MÓC MAGITECH & DÂY CHUYỀN SẢN XUẤT
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Chuẩn thiết kế:** Blueprint Restructuring Version 1.0

---

## 1. DÂY CHUYỀN SẢN XUẤT CÔNG NGHIỆP MAGITECH (PRODUCTION CHAINS)

Các máy móc trong Arcana World không hoạt động đơn lẻ mà liên kết chặt chẽ thành một dây chuyền luyện kim và chế tạo tuần hoàn:

```
┌────────────────────────────────────────────────────────────────────────┐
│               DÂY CHUYỀN LUYỆN KIM & CHẾ TẠO TRANG BỊ CAO CẤP          │
│                                                                        │
│  [ QUẶNG NGUYÊN TỐ THÔ ] ──> [ LÒ NUNG CẢM ỨNG (Induction Smelter) ]   │
│  (Raw Ember, Aquamarine...)  • Đốt bằng Than Linh Hồn hoặc Cột Dẫn Ma  │
│                              • Làm mát bằng Cryo Coolant Canister      │
│                                      │                                 │
│                                      ▼ Thỏi Hợp Kim Nóng Đỏ Rực        │
│  [ MÁY ÉP TINH THỂ (Densifier) ] <───┴───> [ ĐE THỦY LỰC (Anvil) ]     │
│  • Pít-tông thủy lực 50.000 psi             • Đập búa nhịp điệu (QTE)  │
│  • Ép Tấm Kim Loại (Dense Plate)            • Nạp Phụ Gia Quý          │
│  • Dập Viên Nén Mana Cấp Tốc                • RÈN ENCHANT ĐỘC QUYỀN    │
│                                                     │                  │
│                                                     ▼ Vũ khí hoàn thiện│
│                           [ MÁY LY TÂM HÓA DƯỢC (Centrifuge) ]         │
│                           • Tách chiết dung môi xúc tác                │
│                           • THÁO GỠ ENCHANT THU HỒI PHỤ GIA VẸN NGUYÊN │
└────────────────────────────────────────────────────────────────────────┘
```

---

## 2. QUY CHUẨN KỸ THUẬT VẬT LÝ & KIỂM THỰC SERVER (SERVER VALIDATION)

1. **Server-Authoritative Physics:** Toàn bộ nhiệt độ lò nung, pít-tông dập, thời gian thiền định và sát thương từ rào laser đều do Server tính toán. Client chỉ nhận packet đồng bộ hiệu ứng hạt và âm thanh 3D.
2. **Kích thước hình học chuẩn:** Tọa độ va chạm tính theo đơn vị block chuẩn Minecraft Java 1.21.1.
3. **Chống Bug Dupe & Quá Tải:** Các khối chứa đồ và máy nung có cơ chế khóa slot khi đang trong chu trình gia công; người chơi ngắt kết nối không làm nhân bản vật phẩm.

---

## 3. CHI TIẾT 19 KHỐI CÔNG NĂNG & MÁY MÓC ĐÔ THỊ

---

### NHÓM I: MÁY MÓC CÔNG NGHIỆP MAGITECH & LUYỆN KIM

#### 1. Lò Luyện Cảm Ứng Magitech — `arcanaworld:induction_smelter`
- **Kích Thước Không Gian:** $1 \times 1 \times 1$ khối (Model 3D Blockbench cuộn cảm ứng xoay).
- **Thông Số Vật Lý Minecraft:**
  - *Độ cứng:* 5.0 (Cần Cuốc Sắt trở lên).
  - *Kháng nổ:* 1200.0 (Chống nổ TNT hoàn toàn).
  - *Mức phát sáng:* Tắt: 0; **Khi nung: Cấp 14 (Sáng rực cam đỏ)**.
- **Bảng Màu (Palette):** Thép xám `#2B2D42`, Viền đồng thau `#C98A4C`, Lõi nhiệt `#FF3E00`.
- **Thông Số Vận Hành Kỹ Thuật:**
  - *Năng lượng tiêu thụ:* 20 Mana/giây (nhận không dây từ Cột Dẫn Ma) HOẶC 1 viên Than Linh Hồn đốt được 80 giây.
  - *Dung dịch làm mát:* 1 bình Cryo Coolant (`cryo_coolant_canister`) duy trì 20 chu trình nung liên tục.
  - *Cơ chế nung đỏ rực:* Đạt ngưỡng **1200°C – 1500°C** trong 8 giây. Khi đạt ngưỡng, lò phát tiếng rít cơ khí `minecraft:block.blastfurnace.fire_crackle`, phôi kim loại phát sáng vệt hạt `lava` và `flame` sẵn sàng đưa sang Bàn Rèn.

#### 2. Đe Cơ Khí Thủy Lực — `arcanaworld:magitech_anvil`
- **Kích Thước Không Gian:** $1 \times 1 \times 1$ khối.
- **Thông Số Vật Lý Minecraft:**
  - *Độ cứng:* 6.0. Kháng nổ: 2000.0. Mức phát sáng: Cấp 4.
  - *Tính chất rơi:* **Có trọng lực rơi tự do**: Rơi từ trên cao xuống gây tối đa 40 sát thương đè bẹp quái vật.
- **Bảng Màu:** Thép đen `#1A1A24`, Pít-tông crom `#E2E8F0`, Đèn LED xanh neon `#00F0FF`.
- **Cơ Chế Rèn Đập Búa (Hammering Workflow):**
  - Đặt vũ khí nóng đỏ lên bề mặt đe (Chuột Phải). Thả tối đa 3 phụ gia vào khay bên hông.
  - Cầm Búa Rèn gõ chuột phải: Minigame con trỏ nhịp điệu hiển thị 3D trên bề mặt đe.
  - Đập trúng Vùng Xanh (Perfect Strike) 3 - 5 lần: Khóa vĩnh viễn Enchant Độc Quyền và tăng 15% độ bền tối đa.

#### 3. Máy Ép Tinh Thể Thủy Lực — `arcanaworld:hydraulic_densifier`
- **Kích Thước Không Gian:** $1 \times 2 \times 1$ khối (Cao 2 khối).
- **Thông Số Vật Lý:** Độ cứng: 4.5. Kháng nổ: 800.0. Phát sáng: Cấp 6.
- **Bảng Màu:** Xanh quân đội `#3A5A40`, Thép xám `#4A4E69`, Dầu áp suất `#F4A261`.
- **Chu Trình Ép:**
  - *Input:* 4 Mảnh Quặng Thô + 1 Hợp Chất Nhựa Polymer.
  - *Thời gian nén:* 80 ticks (4.0 giây). Tiêu thụ: 15 Mana/giây.
  - *Output:* 1 Tấm Kim Loại Nén (`terran_dense_plate`) hoặc dập 4 Viên Nén Mana Cấp Tốc.

#### 4. Máy Ly Tâm Hóa Dược Ma Pháp — `arcanaworld:alchemical_centrifuge`
- **Kích Thước Không Gian:** $1 \times 1 \times 1$ khối (Lồng kính trong suốt quay tốc độ cao).
- **Thông Số:** Độ cứng: 3.5. Kháng nổ: 300.0. Phát sáng: Cấp 8 tím huỳnh quang.
- **Bảng Màu:** Trắng lab `#F8F9FA`, Kính thạch anh `#E0FBFC`, Ống nghiệm tím `#9D4EDD`.
- **Quy Trình Tách Chiết & Tháo Gỡ Enchant:**
  - *Tháo Gỡ Phụ Gia:* Đặt vũ khí đã enchant + 1 Dung Môi Xúc Tác (`alchemical_catalyst_solvent`). Sau 10 giây quay ly tâm, phụ gia rèn (Vảy rồng, Tinh thạch) được bóc tách nguyên vẹn trả về túi đồ người chơi mà không làm hỏng vũ khí.

---

### NHÓM II: HẠ TẦNG DỊCH VỤ ĐÔ THỊ, AN NINH & NÔNG NGHIỆP

#### 5. Cây ATM Ma Pháp Đô Thị — `arcanaworld:arcana_terminal`
- **Kích Thước:** $1 \times 2 \times 1$ khối (Kiosk đứng).
- **Thông Số:** Kháng nổ 3600.0 (Bất hoại trong thành phố). Phát sáng: Cấp 11.
- **Bảng Màu:** Xanh sẫm đô thị `#1D3557`, Viền màn hình `#A8DADC`, Chữ ₳ vàng kim `#E63946`.
- **Giao Diện Giao Dịch (3 Tabs):**
  - *Tab 1:* Nạp/Rút tiền mặt (Đồng 1₳, Thỏi bạc 100₳, Thỏi vàng 10.000₳).
  - *Tab 2:* Nộp Con Dấu Khế Ước Thợ Săn đổi điểm danh tiếng và nhận thưởng.
  - *Tab 3:* Mua bảo hiểm rủi ro tử nạn.

#### 6. Cột Trụ Dẫn Ma Đô Thị — `arcanaworld:mana_pylon_node`
- **Kích Thước:** $1 \times 3 \times 1$ khối (Trụ cao 3 khối).
- **Thông Số:** Phát sáng: **Cấp 13 (Chiếu sáng khoảng sân rộng 20m)**.
- **Bảng Màu:** Đồng khinh lôi `#E0A96D`, Viên ngọc đỉnh xanh ngọc bích `#00F5D4`.
- **Mạng Lưới Năng Lượng Không Dây (Wireless Energy Buffer):**
  - Bán kính phát sóng: **24 khối dạng hình cầu**.
  - Cung cấp điện năng cho toàn bộ Lò Luyện, Máy Ép và Cột Rào Laser trong căn cứ mà không cần dây dẫn. Lưu trữ đệm tối đa 10.000 Mana.

#### 7. Cột Rào Laser An Ninh — `arcanaworld:security_laser_barrier`
- **Kích Thước:** $1 \times 1 \times 1$ khối.
- **Thông Số:** Phát sáng cấp 12.
- **Cơ Chế:** Đặt 2 cột thẳng hàng cách nhau tối đa 12 khối. Tạo bức tường laser đỏ rực giật điện 15 sát thương/giây lên quái vật. Người chơi mang Thẻ Căn Cước hoặc Thị Thực Giả Mạo (`forged_travel_visa`) đi qua sẽ tự động tắt laser 3s.

#### 8. Bảng Thông Tin Nhiệm Vụ Điện Tử — `arcanaworld:bulletin_board_terminal`
- **Kích Thước:** $2 \times 1 \times 1$ khối gắn phẳng trên tường. Phát sáng cấp 9.
- **Tương Tác:** Nhận hợp đồng tuần tra, săn quái hàng ngày từ Hội Thợ Săn.

#### 9. Đài Thu Phát Sóng Vô Tuyến Ngầm — `arcanaworld:underground_radio_transceiver`
- **Kích Thước:** $1 \times 1 \times 1$ khối kèm ăng-ten dài 1.5m.
- **Tương Tác:** Dò tần số radio mật (104.5 MHz) để kích hoạt sự kiện thả hòm tiếp tế chợ đen rơi dù từ trực thăng.

#### 10. Vòi Phun Nước Ma Pháp Tự Động — `arcanaworld:magitech_sprinkler`
- **Kích Thước:** $1 \times 1 \times 1$ khối.
- **Cơ Chế Nông Nghiệp:** Duy trì trạng thái đất ngậm nước cho toàn bộ ruộng diện tích **$9 \times 9$ khối** xung quanh; tăng 200% tốc độ lớn của cây trồng biến dị.

---

### NHÓM III: KHỐI TU LUYỆN, TRẬN PHÁP & LINH THÚ

#### 11. Bồ Đoàn Thiền Định Ngưng Thần — `arcanaworld:cultivation_meditation_mat`
- **Kích Thước:** $1 \times 0.2 \times 1$ khối (Tấm nệm mỏng 0.2m bước lên mượt mà).
- **Thông Số:** Phát sáng cấp 5 (chỉ thêu bát quái lân quang nhạt).
- **Bảng Màu:** Lụa trắng ngà `#FDFBF7`, Viền tơ vàng `#D4AF37`, Hoa văn ngọc `#2A9D8F`.
- **Cơ Chế Thiền Định & Giới Hạn Suy Giảm:**
  - Chuột phải ngồi thiền: Tốc độ hồi Mana tăng +200%, tích lũy kinh nghiệm Mastery hệ đang chọn.
  - **Cơ chế chống treo máy:** Sau 5 phút thiền định liên tục, hiệu suất bắt đầu giảm 50% và chạm đáy sau 8 phút để chống AFK.

#### 12. Tụ Linh Trận Đài — `arcanaworld:gathering_qi_beacon`
- **Kích Thước:** $2 \times 1 \times 2$ khối (Đài đá hoa cương tròn).
- **Thông Số:** Phát sáng cấp 12, chiếu cột sáng mờ cao 30m.
- **Trận Pháp:** Hút Mạch Nguyên tạo vùng buff bán kính 16 khối: **Giảm 25% tiêu hao Mana** cho mọi người chơi đứng trong đài.

#### 13. Cổng Gia Tốc Tu Luyện — `arcanaworld:cultivation_acceleration_gate`
- **Kích Thước:** $3 \times 4 \times 1$ khối (Cổng vòm thạch anh).
- **Tương Tác:** Bước xuyên qua cổng vòm giúp thanh tẩy toàn bộ kinh mạch, giải trừ trạng thái Kiệt Sức Ma Pháp sau khi xả cạn năng lượng.

#### 14. Buồng Tái Cấu Trúc Cộng Hưởng — `arcanaworld:resonance_chamber`
- **Kích Thước:** $1 \times 2 \times 1$ khối (Khoang nhộng thủy tinh trong suốt).
- **Tương Tác:** Bước vào trong nhộng và uống `meridian_cleansing_serum` để xóa bỏ 1 hệ phụ đang học trong 8 giây mà không làm tụt cấp Linh Hải.

#### 15. Buồng Ngủ Đông Linh Thú — `arcanaworld:beast_stasis_pod`
- **Kích Thước:** $2 \times 2 \times 2$ khối. Hạt khói lạnh rỉ ra từ khe nắp.
- **Tương Tác:** Lưu giữ thú cưng khi không mang theo, tự động hồi máu và giải trừ toàn bộ vết thương nhiễm độc.

#### 16. Hòm Phong Ấn Dị Vật — `arcanaworld:anomaly_containment_vault`
- **Kích Thước:** $1 \times 1 \times 1$ khối (Rương bọc thép chì dày 10cm, dán 4 đạo bùa).
- **Thông Số:** Độ cứng: 10.0. Kháng nổ: 5000.0.
- **Công Năng:** Nơi duy nhất lưu trữ an toàn Mẫu Bào Tử Sống (`live_pathogen_vial`) mà không bị rò rỉ khí độc ra căn cứ.

#### 17. Hình Nhân Luyện Võ Cường Hóa — `arcanaworld:spirit_training_dummy`
- **Kích Thước:** $1 \times 2 \times 1$ khối. Máu: Vô hạn.
- **Chức Năng:** Hiển thị sát thương nhảy số thời gian thực và đo chỉ số DPS trung bình trong 5 giây gần nhất. Bấm Shift + Chuột Phải bằng tay không để thu hồi.

#### 18. Két Âm Tường Ngụy Trang — `arcanaworld:camouflaged_wall_safe`
- **Kích Thước:** $1 \times 1 \times 1$ khối.
- **Ngụy Trang:** Ngoại hình mô phỏng y hệt khối Đá Mịn hoặc Gỗ Sồi. Chỉ chủ nhân đặt khối mới có thể mở két sắt 18 ô bên trong.

#### 19. Kính Thạch Anh Cường Lực — `arcanaworld:reinforced_quartz_glass`
- **Kích Thước:** $1 \times 1 \times 1$ khối.
- **Thông Số:** Trong suốt 100%, kháng nổ 1200.0 (chống nổ Creeper/pháo ma pháp), tự động liền mạch khi đặt kề nhau.
