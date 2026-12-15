# ARCANA WORLD — HỆ THỐNG TÀI LIỆU ĐẶC TẢ GAME TOÀN DIỆN (MASTER INDEX)
**Phiên bản mục tiêu:** Minecraft Java Edition 1.21.1 · Fabric · Java 21  
**Namespace chính thức:** `arcanaworld`  
**Chuẩn thiết kế:** Blueprint Restructuring Version 1.0 (OFFICIAL ACTIVE SPECIFICATION)

---

## 1. LỜI MỞ ĐẦU & TỔNG QUAN KIẾN TRÚC MỚI

Bộ tài liệu này đại diện cho kiến trúc thiết kế chuẩn mực đã được tái cấu trúc theo **Design Restructuring Blueprint Version 1.0** của dự án **Arcana World**:
- **Cân Bằng Toàn Cục (Shared Power Budget):** Không một hệ thống nào (Kỹ năng, Cảnh giới, Vũ khí, Enchant, Nghề nghiệp) được phép cung cấp sức mạnh áp đảo. Mọi tiến trình đều phục vụ cho trải nghiệm sinh tồn có chiều sâu.
- **Bốn Kiến Trúc Nội Tại:** Thay thế cơ chế ép buộc 2 thái cực bằng 4 kiến trúc linh hoạt: Type A (Pure Passive), Type B (Conditional Passive), Type C (Active Passive), Type D (Dual Stance).
- **Ba Trục Tiến Trình Độc Lập:** Phân định ranh giới tuyệt đối giữa **Linh Hải Bản Thể (Core Realm)**, **Cảnh Giới Nguyên Tố (Elemental Realm)**, và **Độ Thông Thạo Kỹ Năng (School Mastery)**.
- **Mastery Có Giới Hạn (Bounded Scaling):** Công thức sát thương khống chế mức trần $+20\%$ tại Lv 1000, phân bổ phần thưởng vào Hiệu Suất Mana, Độ Kiểm Soát và Nhánh Chuyên Môn Hóa.
- **Quy Tắc Trần Cứng Toàn Cục:** Giảm Hồi Chiêu tối đa 35%, Xuyên Giáp tối đa 40%, Kháng Sát Thương tối đa 75%, Boss có cơ chế kháng khống chế liên tục (Diminishing CC).

Toàn bộ tài liệu cũ trước đây đã được lưu trữ an toàn tuyệt đối tại:  
📁 [archive_old_docs/](file:///D:/rpg-mod/docs/archive_old_docs) (để tra cứu lịch sử bất kỳ lúc nào).

---

## 2. CHỈ MỤC CÁC TÀI LIỆU THÀNH PHẦN (DOCUMENTATION SITEMAP)

| Thứ tự | Tên File Tài Liệu | Nội Dung Trọng Tâm Theo Chuẩn Blueprint 1.0 |
| :---: | :--- | :--- |
| **01** | [01_GAME_LORE_AND_WORLD_SETTING.md](file:///D:/rpg-mod/docs/01_GAME_LORE_AND_WORLD_SETTING.md) | Bối cảnh Modern Supernatural RPG, sự kiện Đại Vết Nứt, nguồn gốc Mạch Nguyên, cơ sở sinh học của Thức Tỉnh Nguyên Tố, mối quan hệ giữa Hỗn Mang - Không Gian - Thời Gian, 4 Đại Thế Lực. |
| **02** | [02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md](file:///D:/rpg-mod/docs/02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md) | Triết lý Vanilla-First Sandbox, Vòng lặp 4 giai đoạn, **3 Trục Tiến Trình Độc Lập**, Phân biệt hồi phục Mana Trong vs Ngoài Giao Tranh, 4 Phương thức tu luyện thực tế, Cơ chế chống treo máy (Anti-AFK), Thử thách Lôi Kiếp & Tâm Ma, Loại bỏ ô Chiêu Cuối thứ 2 tự động. |
| **03** | [03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md](file:///D:/rpg-mod/docs/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md) | **17 Hệ Ma Pháp & 68 Kỹ Năng Chuẩn:**<br>• Phân bổ 4 Kiến Trúc Nội Tại (Pure, Conditional, Active Passive, Dual Stance) cho 17 hệ.<br>• Công thức Bounded Mastery Scaling (Lv 1 - 1000).<br>• Bảng đặc tả 17 trường thông số cho từng kỹ năng.<br>• Bảng màu Palette (Hex codes), Hitbox khối, thời gian Cast Ticks, 15 Cơ Chế Cast 3D. |
| **04** | [04_WEAPONS_TOOLS_FORGING_ENCHANTING.md](file:///D:/rpg-mod/docs/04_WEAPONS_TOOLS_FORGING_ENCHANTING.md) | **Kho Vũ Khí, Dụng Cụ, Áo Giáp & Rèn Đúc Đa Dạng:**<br>• Tách bạch giữa phong cách vũ khí vật lý/công nghệ và năng lực siêu nhiên ma pháp.<br>• 16 vũ khí chiến đấu, 10 bộ giáp, 9 công cụ sinh tồn ma hóa.<br>• Skill Độc Quyền Vũ Khí Tier 5-6 (`Shift + Chuột Phải`).<br>• Ngân sách cân bằng toàn cục (Caps: CDR 35%, Xuyên giáp 40%, Kháng 75%).<br>• Hệ thống Enchant 4 nhóm không dùng sách và cơ chế chuyển hóa kiếm Netherite Vanilla lên Tier 6. |
| **05** | [05_MATERIALS_AND_ITEM_CATALOG.md](file:///D:/rpg-mod/docs/05_MATERIALS_AND_ITEM_CATALOG.md) | **Danh Mục 194 Vật Phẩm Quy Chuẩn:** Tách biệt Đan Dược Đột Phá vs Dược phẩm hồi phục thường; Phân loại Hồi Mana tức thì vs Hồi từ từ; Giới hạn cứng Canh Dưỡng Thể 10 bát toàn game; Phân loại Tier 1 - 6 cho Quặng, Hợp kim, Linh kiện, Dược liệu, Curios. |
| **06** | [06_BLOCKS_AND_MAGITECH_MACHINES.md](file:///D:/rpg-mod/docs/06_BLOCKS_AND_MAGITECH_MACHINES.md) | **Dây Chuyền Sản Xuất & Đặc Tả Kỹ Thuật Khối:** Dây chuyền luyện kim khép kín (Lò Nung $\rightarrow$ Máy Ép $\rightarrow$ Đe Thủy Lực $\rightarrow$ Máy Ly Tâm tháo gỡ enchant). Chi tiết 19 khối với Bounding Box, Độ cứng, Kháng nổ, Mức phát sáng (Light Level 0-15), Trọng lực rơi, Mã màu Hex, Âm thanh và Quy tắc kiểm thực Server. |
| **07** | [07_STRUCTURES_AND_WORLDGEN.md](file:///D:/rpg-mod/docs/07_STRUCTURES_AND_WORLDGEN.md) | **Cấu Trúc Thế Giới Theo Bậc Tiến Trình:** Vết Nứt Rift Tier 1 - 5, Địa điểm tu luyện nguyên tố chuyên biệt (Họng phun nham thạch, Khe vực sâu đáy biển, Đền thờ đỉnh núi cao), Corrupted Trial Chambers 1.21.1, Trạm nghiên cứu 3 tầng khóa từ. |
| **08** | [08_ENTITIES_MOBS_AND_BEAST_TAMING.md](file:///D:/rpg-mod/docs/08_ENTITIES_MOBS_AND_BEAST_TAMING.md) | **Thực Thể Dị Biến, Trùm & Linh Thú:** Bảng quy chuẩn kháng tính vật lý & tương khắc nguyên tố; Cơ chế kháng khống chế liên tục của Boss (Diminishing CC); Mini-Boss Hư Không Đồ Tể; World Boss Hắc Hỏa Cự Xà (Blockbench 3D 3 phase); Thuần dưỡng linh thú bằng Dây Thừng Tinh Giới, Giáp thú & Thuốc tiến hóa. |
| **09** | [09_PROFESSIONS_AND_SKILL_TREES.md](file:///D:/rpg-mod/docs/09_PROFESSIONS_AND_SKILL_TREES.md) | **4 Đại Nghề (Thợ Rèn, Dược Sĩ, Kỹ Sư, Thợ Săn):** Cây kỹ năng 3 bậc tập trung vào hiệu suất tài nguyên và tiện ích thay vì lạm phát sát thương; Giải pháp cân bằng hoàn hảo giữa Chơi Đơn (Thuê NPC Arthur, Elena...) và Chơi Mạng (Kinh tế phân công lao động giữa người chơi). |

---

## 3. LỘ TRÌNH THI CÔNG CODE (FABRIC 1.21.1 · JAVA 21)

1. **Giai Đoạn 1 — Kiến Trúc Cốt Lõi:** Triển khai 4 Kiến trúc Nội Tại, Tách biệt Core Realm và Elemental Realm, Áp dụng công thức Bounded Mastery và các mức trần toàn cục (CDR 35%, Armor Pen 40%).
2. **Giai Đoạn 2 — Chuyển Đổi Kỹ Năng:** Chuyển đổi 17 nội tại và chuẩn hóa 68 kỹ năng kích hoạt theo bảng 17 trường thông số; tích hợp 15 cơ chế Cast 3D.
3. **Giai Đoạn 3 — Cơ Chế Tu Luyện:** Xây dựng hệ thống tu luyện môi trường, thực chiến, thiền định (có suy giảm hiệu suất và chống AFK), các thử thách đột phá Lôi Kiếp và Tâm Ma.
4. **Giai Đoạn 4 — Tích Hợp Hệ Thống Chéo:** Liên kết dây chuyền máy móc Magitech, rèn đúc nạp phụ gia enchant, chuyển hóa vũ khí Vanilla, quái vật và Boss Vết Nứt.
5. **Giai Đoạn 5 — Cân Bằng & Tối Ưu Hóa:** Kiểm thử nền kinh tế Mana, cân bằng multiplayer, tối ưu hóa hiệu năng render hạt và âm thanh 3D positional.
