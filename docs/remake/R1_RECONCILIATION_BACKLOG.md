# R0 bàn giao — R1A reconciliation backlog

> **Historical checkpoint:** Nội dung gốc ghi trạng thái tại revision của báo cáo; OAD-R2-02 thay thế Last Stand trong chuỗi cứu mạng. Trạng thái hiện hành và gate xem `REMAKE_MASTER_INDEX.md`, `R0_R2_REAUDIT_REPORT.md`; không dùng báo cáo cũ làm lệnh triển khai.

> Đã triage R1A ngày 2026-12-15. Xem [sổ đối soát và trạng thái hiện hành](R1A_RECONCILIATION.md); bảng R0 bên dưới giữ nguyên làm lịch sử đầu vào. Không tiếp tục coi mọi mục là OPEN sau triage.

Tất cả OPEN trừ khi cột hành động dẫn tới quyết định đã tồn tại cần đồng bộ. Các phát hiện từ review tài liệu trước được giữ để đối chiếu từng đoạn, không tự chọn giá trị mới.

| ID | Chủ đề / nguồn | Hành động và phạm vi ảnh hưởng |
|---|---|---|
| REC-01 | Số thứ tự vũ khí/công cụ 00/11 vs 05 | Dùng registry ID làm khóa; kiểm chứng item catalog và mọi cross-link |
| REC-02 | Phoenix item 141/093/175 | Đối chiếu File 02/05/Architecture; không dùng số thứ tự như registry ID |
| REC-03 | Tether 073/078; whistle 075/086 | File 05 vs 08; sửa references sau xác nhận catalog |
| REC-04 | Evolution +50/+35 vs +20/+15 | Decision Log IMP-016 đã ghi supersedes; kiểm tra và đồng bộ 05/08/11 |
| REC-05 | Phoenix heal 25/30% | Xác định SSOT và quyết định thiết kế; ảnh hưởng rescue/item test |
| REC-06 | Collar radius 5/6 m | File 05/08; giữ cap 15 HP/min, giải quyết radius riêng |
| REC-07 | Life insurance 200/500 credits | File 02/05/06; ảnh hưởng economy/transaction |
| REC-08 | Dual-beast unlock 71+/100 | File 00/08/09; phân biệt perk unlock và capstone |
| REC-09 | Radial R/Alt vs Hold G | Decision Log đã phê duyệt Hold G; Manual Stance vẫn TBD |
| REC-10 | Arena co-op death | Phân biệt teammate revive tại chỗ với respawn/re-entry; 02/07 |
| REC-11 | Seed sweep PASS / 10,8% | Tìm evidence; nếu thiếu gắn NOT RUN/UNVERIFIED. Hash threshold không bảo đảm hard cap cho mọi finite sample |
| REC-12 | Roadmap trong Index vs Validation Report | Chọn roadmap Index làm reference đề xuất; đồng bộ mapping R0–R9 |
| REC-13 | Hai school registry; Water/Ice Type D | File 03 quy định Type C; lập đầy đủ consumer map |
| REC-14 | JSON selection/shape/behavior lẫn nhau | Chốt schema R1B, chuyển 5 mẫu R4 trước, không rewrite 68 JSON cùng lúc |
| REC-15 | Ultimate cast archetype/presentation | Đối chiếu từng skill với File 03; SKYFALL chung chưa được duyệt làm thiết kế mới |
| REC-16 | Spark Slash SELF; cast INSTANT nhưng cast_ticks=4 | Phân biệt cast presentation và gameplay timeline; schema phải định nghĩa invariants |
| REC-17 | Spec payload vs phase/entity/instance thực tế | Thiết kế castId/sequence/session; version compatibility riêng save policy |
| REC-18 | Source UUID / projectile UUID / zero instanceId | Chốt cast/event/projectile/zone identities; không dùng player UUID làm castId |
| REC-19 | FPS evidence khác run | Giữ log/ảnh đã snapshot; gắn run identity, không gọi benchmark |
| REC-20 | Dash/wall/needle qua generic engine | Viết hợp đồng behavior trước renderer; test hit path/placement/projectile |
| REC-21 | TBD-02-01..03 | Config/JSON defaults theo Decision Log, ghi owner và gate cuối |
| REC-22 | Save/protocol scope | Chưa có owner approval bỏ save migration; không coi đề xuất trong file tải về là quyết định |
| REC-23 | Evidence vocabulary | Tách design/implementation/verification; build != unit tests |
| REC-24 | Asset provenance | Tool MIT chỉ áp dụng phạm vi xác định; per-asset rights chưa xác minh |
| REC-25 | Production/debug packaging | VisualQA/debug generator và fake payload activation cần gate artifact release |
| REC-26 | Reload snapshot | Loader hiện skip lỗi từng file rồi publish tập còn lại; xác định fail-atomic contract |
| REC-27 | Lifesaving HEAD injection | Xác minh final-damage ordering/absorption/totem, không suy correctness từ resolver đơn lẻ |

R1A output bắt buộc: mỗi conflict có source section, source authority, đề xuất, affected consumers, decision owner, evidence, trạng thái. Được giữ TBD không chặn nếu có default/config/gate rõ ràng. R1B cập nhật Architecture/Decision Log/schema/test plan cùng đợt; R0 không tự sửa SSOT.
