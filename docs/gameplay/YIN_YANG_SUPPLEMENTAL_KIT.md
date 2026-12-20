# Âm/Dương: hệ bổ sung (đặc tả triển khai thử)

Không phải Âm Thanh, Ám, Quang hay đổi tên hệ cũ. Không sửa 17 hệ/68 kỹ năng File 03. Hai dạng dùng 4 ô đang có; V là phím nội tại đổi dạng, vẫn gán lại qua Controls. Học một ô mở cả hai dạng của ô đó. Dùng đúng điều kiện Core và Nguyên Tố của SpellSpec cho ô 1–4. Mốc T4 là độ phức tạp, không phải hệ số sát thương. Không cộng chí mạng, miễn đòn hay hoàn Mana khi đổi.

| Ô | Chi phí, niệm, hồi chung | Âm (mặc định) | Dương |
|---|---|---|---|
| 1 | 16 Mana; 6 tick; 2 giây | **Nguyệt Châm** (yin_yang_nguyet_cham): tia 12m × 0,4m dừng ở vật cản; một địch, 6 sát thương, chậm 20% / 16 tick. | **Dương Phách** (yin_yang_duong_phach): nêm 10m × 0,8m bị cắt ở vật cản; một địch, 8 sát thương, không chậm. |
| 2 | 44 Mana; 10 tick; 8 giây | **Màn Khuyết** (yin_yang_man_khuyet): dải 5m × 3m đặt trong 10m, sống 40 tick; tối đa 4 địch được nhận hiệu ứng mỗi lần dùng, mỗi địch 4 sát thương một lần khi đứng trong vùng và chậm 15% khi trong vùng; bỏ chậm khi rời. Vào lại có thể bị chậm, không bị đánh lần hai; địch thứ năm không nhận cả hai hiệu ứng. Không chặn lối hoặc đạn. | **Triều Dương** (yin_yang_trieu_duong): quạt 80° dài 6,5m, tối đa 4 địch, mỗi địch 13 sát thương và bị đẩy ngang tối đa 1,2m theo va chạm. Không chậm và không để vùng. |
| 3 | 70 Mana; 12 tick; 15 giây | **Hồi Nguyệt** (yin_yang_hoi_nguyet): lùi tối đa 5m qua các bước hợp lệ, không sát thương, mồi kéo hay miễn đòn. Không qua tường/chunk chưa tải. | **Xuyên Nhật** (yin_yang_xuyen_nhat): lao tối đa 5m, quét rộng 1,4m trên phần đường đã đi; tối đa 3 địch, mỗi địch một hit 17 sát thương. Không choáng/khiên/miễn đòn. |
| 4 | 165 Mana; 28 tick; 55 giây | **Tàng Nguyệt** (yin_yang_tang_nguyet): vùng bán kính 5,5m đặt trong 12m; tối đa 8 địch; 28 sát thương ở một xung hạ màn duy nhất. Trường kéo nhẹ tối đa 0,09m mỗi tick trong 30 tick và chậm 20% trong vùng. Không kéo boss hoặc đối tượng miễn khống chế, không trói cứng. | **Nhật Môn** (yin_yang_nhat_mon): nón 66° dài 9m, báo hướng từ windup; tối đa 8 địch, một hit 46 sát thương. Không hút, choáng, khiên hoặc hồi máu. |

## Hướng thi triển của Âm/Dương

Server khóa hướng ngang lúc nhận chiêu. Khi ngắm thẳng đứng, lấy hướng
quay ngang lúc nhận; sau đó quay camera không xoay Màn Khuyết hay quạt
Nhật Môn đã khóa. Nguyệt Châm vẫn dùng hướng tia 3D ban đầu. Tàng Nguyệt
vẫn là hình tròn, không đổi tầm, chi phí hay hiệu lực.

Kiểm Màn Khuyết trên đất phẳng: giữ ngắm thẳng xuống khi quay về hướng A
rồi thả phím. Xoay 90° trong lúc niệm và xoay thêm khi vùng đã hiện.
Dải 5×3 và hiệu ứng trên mob phải giữ hướng A; đặt một mob tại đầu cạnh
dài và một mob ngoài cạnh ngắn để phát hiện chiều bị đảo. Với Nhật Môn,
ngắm dọc ở hướng A rồi quay sang B ngay trong lúc niệm: đường báo và
quạt phát phải cùng hướng A. Thử thêm Nguyệt Châm bắn xuống từ cao để
chắc tia không bị ép ngang.

## Cân bằng
Âm lấy vị trí/đường lui, không thắng burst; Dương có áp lực trực diện nhưng không tự cấp an toàn. LOS, va chạm, loại đồng đội/thú của mình và PvP theo luật hiện hành. Test tốc độ ra đòn, DPS, trần mục tiêu, khả năng thoát vùng, boss, PvP theo scale chung. Nếu tường cắt đường, chỉ đường đi thật có collision/damage. Màn/Tàng dùng lease theo cast và dọn khi rời/chết/chuyển chiều/hủy. Không đặt block thật; Tàng chỉ hạ màn nếu instance còn hợp lệ. Đây là số khởi điểm, chưa cân trong game.

V chỉ hợp lệ khi sống, không spectator, đang chọn Âm/Dương, không cast/channelling và không hard CC. V hồi 8 giây/160 tick, không kích hoạt chiêu/tiêu Mana. Mặc định Âm khi mở hoặc sau chết/đổi hệ; relog/chuyển chiều giữ dạng nếu vẫn chọn. Bốn ô có bốn deadline logic; Ultimate dùng đúng một deadline 55 giây. Commit Mana/deadline một lần khi chấp nhận, trước phát effect; từ chối/hủy không tự xóa hay đổi deadline. Mỗi cast giữ immutable dạng, skill ID, aim/đích đã xác minh. V tăng revision dạng; client gửi intent stale bị từ chối chứ không dùng nhầm chiêu. Không nhận damage/Mana/CD do client khai.

## Bản thử vận hành trong Minecraft

Phần này là code thử Java/Fabric. Chưa đổi thuật toán thức tỉnh, bảng 17 hệ/68
chiêu, ID cũ hoặc Mastery. Bộ Âm/Dương không xuất hiện trong hồ sơ survival
chính và không ghi EXP vào hệ khác.

1. Chạy từ gốc repo: `./product/tools/run_client.ps1 -YinYangTest -AudioBackend default`.
   Với Gradle trực tiếp dùng `-p product runClient -ParcanaYinYangTest`.
2. Tạo **world thường mới**, bật lệnh và dùng `/arcana_fixture yin_yang`.
   Lệnh chỉ khi bật development fixture và cờ riêng. Từ chối ghi đè hồ sơ
   canonical, kể cả hồ sơ fixture hệ cũ. Gọi lại lệnh không xóa hồi chiêu.
   Hồ sơ thử mở C6, bốn ô của cả hai dạng, Mana 3.000; không phải cân bằng mở hệ.
3. Gán ô chưa có phím trong Controls; R mặc định là ô 2, V là đổi thế, X hủy
   ngắm. G mở sổ Âm/Dương trong hồ sơ này. Trang đang không sử dụng chỉ xem
   mô tả; không đổi dạng từ sổ. Thanh kỹ năng giữ bốn ô cộng một nội tại.
4. Giữ chiêu đặt vùng để xem dấu, thả để chốt. Màn Khuyết và Tàng Nguyệt
   dùng cùng bộ dò điểm/nền với các hệ cũ; ký hiệu đỏ không gửi yêu cầu.
   Nếu vị trí hợp lệ lúc nhận nhưng không còn hợp lệ lúc phát, hoàn phần
   Mana đã giữ và trả lại mốc hồi của ô đó. Tia/quạt thi triển hợp lệ mà
   không trúng vẫn tốn Mana. Di chuyển cần đứng đất, không lướt qua mép vực,
   tường hay chunk chưa nạp. Không bypass Rooted/Grounded.
5. Thử từng cặp ô, rồi dùng Ultimate Âm, chờ hết niệm, đổi Dương và thử
   Ultimate trước khi hết 55 giây. Sau khi đăng nhập lại và chuyển chiều,
   dạng và mốc hồi còn nguyên; chết trở về Âm nhưng không xóa hồi.
   Thử đặt hộp/tường vào điểm giữa lúc niệm để kiểm hoàn dự trữ, và thử
   đổi dạng khi đang niệm hoặc bị khống chế. Đánh mob, đồng đội và boss để
   xác nhận mục tiêu/giới hạn; so góc nhìn 1P/F5 với âm thanh bật.

Lưu dạng, revision và bốn mốc hồi cùng bản ghi Mana hiện hành; không mở
file lưu thứ hai và không sửa schema đọc bản cũ. Không dùng các key hồi của
17 hệ cho pilot. Đổi dạng không chuyển vị trí hoặc thay hiệu ứng đã phát;
trường tồn tại độc lập theo cast đến lúc kết thúc, chết, thoát hoặc đổi chiều.
Từng chiêu có icon pixel riêng; server phát hạt Minecraft theo hình thật,
không dùng web/Canvas. Đây chưa phải bản hoàn thiện hoạt ảnh tay/nhân vật
và chưa đo cân bằng PvP trong game.

Thông số vận hành của pilot: PvP dùng hệ số 0,65; niệm bị ngắt bởi hard CC
hoặc Âm Thanh giữ phí và hồi như đã chốt. Việc không thể đặt điểm hoặc không
dịch chuyển được chút nào được xử lý riêng bằng hoàn dự trữ. Các thay đổi
này chỉ áp dụng Âm/Dương, không thay luật ngắt của 17 hệ cũ.

### NPC dịch vụ không chiếm ô mục tiêu

Quan đăng ký không phải mục tiêu chiến đấu. Nguyệt Châm bỏ qua NPC khi
chọn thực thể đầu tiên trên đường tia; tường vẫn chặn chiêu. Tàng Nguyệt
và Màn Khuyết không tính NPC vào giới hạn mục tiêu, gây chậm hay kéo NPC.
Quy tắc chọn mục tiêu của 17 hệ gốc cũng bỏ qua vai trò NPC này. Đây không
phải thay đổi va chạm, luật PvP, hay quyền tìm mục tiêu xuyên tường.

Khi test trong world riêng, triệu hồi Quan Đăng Ký bằng
`/summon arcanaworld:arcana_npc ~ ~ ~`. Trên địa hình thoáng, đặt NPC trước
một mob rồi dùng Nguyệt Châm; mob phải nhận đòn. Chèn tường vào giữa tia
và mob rồi thử lại: mob không được nhận đòn. Đặt Tàng Nguyệt chồng lên cả
hai: mob hợp lệ chịu hiệu ứng, NPC giữ nguyên vị trí và vẫn mở được hội thoại.

### Ranh giới xung hạ màn của Tàng Nguyệt

Vành hạt END_ROD giữ bán kính 5,5 block từ lúc niệm đến xung hạ màn,
cùng bán kính ngang dùng để chọn mục tiêu; chỉ cụm hạt ở tâm báo kết thúc.
Không đổi sát thương, số mục tiêu, thời lượng hay điều kiện đường nhìn.
Vành báo tầm ngang, không đảm bảo mọi mục tiêu trong vành sẽ bị trúng.

Trên nền phẳng, dùng hai mob hợp lệ (không quá giới hạn mục tiêu). Kiểm tra
ở góc nhìn thứ nhất và F5: ngay trước xung cuối, đặt một mob quanh mốc
4,6–5 block từ tâm, và giữ toàn bộ hộp va chạm của mob còn lại ngoài vành.
Mob trong vành có đường nhìn rõ nhận sát thương; mob ngoài không nhận.
Quan sát vị trí ở tick hạ màn, không dùng vị trí lúc bắt đầu vì trường có kéo.
