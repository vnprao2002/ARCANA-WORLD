# Arcana World — R0: baseline và kiểm kê

> **Historical checkpoint:** Nội dung gốc ghi trạng thái tại revision của báo cáo; OAD-R2-02 thay thế Last Stand trong chuỗi cứu mạng. Trạng thái hiện hành và gate xem `REMAKE_MASTER_INDEX.md`, `R0_R2_REAUDIT_REPORT.md`; không dùng báo cáo cũ làm lệnh triển khai.

Ngày làm việc: **2026-12-15, Asia/Bangkok**. Run ID: `R0-2026-12-15-01`.

## Phạm vi và trạng thái

R0 bảo toàn trạng thái trước remake, kiểm kê và phân loại ứng viên tái sử dụng. R0 không phê duyệt thay đổi thiết kế, bỏ hỗ trợ save, thay packet hay xóa legacy. Code gameplay, JSON nội dung và SSOT được giữ nguyên trong lượt này.

Baseline máy đọc được và bản ZIP nằm ở `baselines/R0-2026-12-15-01/`. ZIP chứa source, docs trước R0, asset nguồn/archive/staging, build configuration, tools và evidence hiện có. Script kiểm tra SHA-256 của từng entry trong ZIP với manifest. Báo cáo R0 và công cụ tạo baseline được quản lý riêng, không đưa vào ZIP để tránh tự tham chiếu.

Kết quả capture: **2.186 file**, **149 Java**, **68 skill definitions**. SHA-256 ZIP: `047410B2CE6AE9C861572779937853329244F84A729DF7C63AE42677D21D0772`. Kiểm tra mọi entry thành công. Tổng file asset roots trước lọc lớn hơn snapshot vì có dependency `node_modules` được loại trừ; manifest ghi chính xác phạm vi đã bảo toàn.

Đây là baseline cục bộ trong cùng ổ đĩa, chưa phải backup độc lập khỏi sự cố ổ đĩa. World saves không nằm trong snapshot; chưa có thao tác sửa world nào được thực hiện.

## Kết quả kiểm kê

- Main Java: 78 file; client Java: 35 file; test Java: 36 file.
- Source/resources: 750 file tại thời điểm kiểm kê ban đầu.
- Asset roots: `assets` 4.346 file (~92,72 MiB), `assets_archive` 4.128 (~50,13 MiB), `assets_staging` 105 (~4,59 MiB).
- Skill definitions: 68, phân bổ `SPHERE_AOE=36`, `GROUND_TARGET=21`, `LINE_BOX=4`, `CYLINDER_ZONE=3`, `SELF=3`, `CONE=1`.
- Data roots hiện có: skills, loot_table, worldgen. Số ID không đại diện số tính năng đã runtime-validated.
- Sáu machine registrations là block thường; không có bằng chứng sáu máy đã có processing state machine.
- `tools/` chứa ba generator nhưng bị `.gitignore` hiện hành bỏ qua.
- Không có Git repository tại lúc bắt đầu R0; xem `R0_VERSION_CONTROL.md` để biết kết quả thiết lập.

Các số liệu per-file và hash chính xác được lưu ở `files.csv`, `java.csv`, `skills.csv`, `roots.csv`, `assets.csv`, `internal-imports.csv`, `duplicate-content.csv`. Các bản trùng hash chỉ là ứng viên đối soát, không phải lệnh xóa.

## Evidence và kiểm chứng

Build/test XML, runtime logs và năm ảnh cosmetic preview được giữ trong ZIP theo đường dẫn gốc. `summary.json` ghi tổng suite lịch sử. Không chạy build, unit tests hay Minecraft mới ở R0; kết quả cũ không được nâng thành chứng nhận hiện tại.

Các test coverage dựa trên ID/source regex xác nhận cấu trúc. Chúng không xác nhận đủ cơ chế projectile, wall, dash hay multiplayer. Tổng 177 tests trong lịch sử là toàn dự án, không riêng VFX.

Các dãy FPS trong tài liệu VFX thuộc những lần chạy khác nhau nhưng thiếu run identity đồng bộ. R1 phải gắn từng số đo vào log/run cụ thể; không chọn một dãy làm benchmark. Cosmetic preview chưa chứng minh motion, hitbox, authoritative cast hoặc multiplayer.

## Kết luận R0

Mọi nhóm có quyết định ứng viên và điều kiện tái sử dụng trong `R0_DISPOSITION.md`; quyền sở hữu runtime hiện tại trong `R0_RUNTIME_MAP.md`; vấn đề cần giải quyết trong `R1_RECONCILIATION_BACKLOG.md`.

R0 đủ để bắt đầu R1A đối soát. Chưa đủ để duyệt kiến trúc cuối, đưa asset chưa xác định quyền vào release hoặc xóa bất kỳ nhóm legacy nào. Review ngữ nghĩa từng class/asset được thực hiện khi chuyển module, có consumer manifest và test gate tương ứng.

## Hợp đồng bàn giao

1. Nguồn đối chiếu: Master Index, Architecture, Decision Log, File 03 trong `docs/integrated_rework`, các báo cáo VFX, entrypoints và code/data đang dùng. Không coi nhãn LOCKED hoặc DOC_PASS là bằng chứng không còn mâu thuẫn.
2. Kế hoạch: capture có hash; inventory source/assets/evidence; xác định owner và triage; thiết lập mốc version control.
3. Thực hiện: chỉ thêm tài liệu và công cụ R0 cùng metadata version control nếu thành công.
4. Build: không chạy mới; bảo toàn artifacts cũ.
5. Test: kiểm tra tính toàn vẹn ZIP; không nhận runtime/multiplayer PASS.
6. Changed files: toàn bộ bổ sung trong `docs/remake/`; metadata Git nếu được thiết lập. Không sửa source/resource/SSOT cũ.
7. Rủi ro: provenance chưa hoàn tất, snapshot cục bộ, spec xung đột, evidence cũ, dependency graph chỉ là static inventory.
8. Readiness: R1A có thể bắt đầu; implementation R2 chưa mở.
