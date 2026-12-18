# R0 — Version control và rollback

> **Historical checkpoint:** Nội dung gốc ghi trạng thái tại revision của báo cáo; OAD-R2-02 thay thế Last Stand trong chuỗi cứu mạng. Trạng thái hiện hành và gate xem `REMAKE_MASTER_INDEX.md`, `R0_R2_REAUDIT_REPORT.md`; không dùng báo cáo cũ làm lệnh triển khai.

## Mốc bảo toàn

Run baseline: `R0-2026-12-15-01`. Trước khi R0 bắt đầu, `git rev-parse --show-toplevel` trả về không có repository.

`baselines/R0-2026-12-15-01/baseline.zip` là snapshot source/spec/assets/tools/evidence trước R0; `files.csv` ghi hash per-file. `baseline.zip.sha256` ghi hash archive. Script tự mở ZIP và xác minh mọi entry.

Không coi hash manifest là bản backup nếu không còn ZIP. Không xóa snapshot khi dọn cache. World saves, dependencies/cache, IDE settings và build binaries không nằm trong phạm vi khôi phục này.

## Quy tắc Git

Kết quả thực tế: đã tạo branch `remake/r0-baseline`, root commit `b7ccb36` và tag `r0-baseline-2026-12-15`. Origin: `https://github.com/vnprao2002/ARCANA-WORLD.git`, lấy từ ảnh người dùng cung cấp. Chưa push hoặc kiểm tra remote qua mạng. Baseline commit gồm 1.028 file; asset nguồn ngoài src được bảo toàn trong ZIP thay vì stage thư mục có tooling/dependency lồng nhau.

Không có Git author identity cấu hình sẵn trong môi trường thực thi; commit baseline dùng identity kỹ thuật theo từng lệnh `Arcana World R0 <r0@localhost>`, không sửa global user config. Sandbox gặp ownership mismatch; lệnh dùng `-c safe.directory=D:/rpg-mod` theo từng invocation, không đặt ngoại lệ toàn cục.

Nếu khởi tạo thành công, branch `remake/r0-baseline`, tag `r0-baseline-2026-12-15` là mốc R0. Commit chỉ stage allowlist source/docs/Gradle/root config, inventory và ba tools generator; không stage world save, user account data hoặc thư mục asset tooling lồng nhau. ZIP được giữ ngoài Git index do kích thước và đã có hash trong manifest. Không push remote.

Nếu không thể tạo metadata Git do quyền môi trường, báo cáo rõ thay vì ghi tag đã có. Snapshot ZIP vẫn bảo toàn phạm vi liệt kê, nhưng chưa cung cấp lịch sử branch/commit.

## Cách quay lại khi triển khai sau này

1. Giữ current work trước khi checkout revision khác; không dùng reset hard hoặc xóa workspace.
2. Tạo checkout/worktree khôi phục từ tag nếu Git sẵn có.
3. Với archive, giải nén vào thư mục phục hồi riêng, kiểm tra hash và so diff trước khi chuyển file trở lại.
4. Asset/archive/staging lấy từ ZIP nếu chưa version hóa trực tiếp.
5. Với save đã đổi schema, phục hồi snapshot world riêng; Git không tự quay lại dữ liệu save.

Trước mỗi R tiếp theo cần checkpoint code + schema + save thử nghiệm + evidence run riêng. R0 chưa thay schema và chưa ghi world.
