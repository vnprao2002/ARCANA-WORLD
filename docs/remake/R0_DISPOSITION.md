# R0 — Quyết định ứng viên theo subsystem

> **Historical checkpoint:** Nội dung gốc ghi trạng thái tại revision của báo cáo; OAD-R2-02 thay thế Last Stand trong chuỗi cứu mạng. Trạng thái hiện hành và gate xem `REMAKE_MASTER_INDEX.md`, `R0_R2_REAUDIT_REPORT.md`; không dùng báo cáo cũ làm lệnh triển khai.

Mọi quyết định dưới đây là đề xuất chuyển đổi, không phải phê duyệt xóa. Không thành phần nào được giữ chỉ vì compile hoặc dài.

| Nhóm | Quyết định ứng viên | Lý do / điều kiện trước chuyển |
|---|---|---|
| Build, wrapper, source sets | Giữ có kiểm định | Java path đang tuyệt đối theo máy; kiểm tra reproducibility ở R2 |
| `ArcanaWorld`, client entrypoint | Viết lại phần wiring | Registration/lifecycle owner rõ ràng |
| Hai school registries | Hợp nhất | Sửa taxonomy và toàn bộ consumer UI/passive/unlock |
| Static skill catalog/tuning | Thay; alias migration có điều kiện | Bỏ catalog legacy khỏi runtime mới |
| 68 JSON/SkillDefinition | Chuyển theo đợt | Schema phân biệt selection, behavior, shape, timeline, presentation |
| Data loader/migration | Trích xuất | Reject snapshot lỗi; collision ID/schema validation; policy save chưa duyệt |
| ServerState/Universal engine | Thay cấu trúc | Generic AoE không đủ cho các cơ chế chuyên biệt |
| Fire/Water engine/support/block policy | Trích xuất | Chỉ primitive đúng hợp đồng, không mang state global theo |
| Progression/PersistentData/repository | Review + chuyển storage | Snapshot adapter không phải writer canonical; kiểm tra mọi field |
| Mana/saturation/combat tracker/caps | Ưu tiên tái sử dụng | Đúng công thức, clock, caller và lifecycle |
| Passive/reactions/lifesaving | Trích xuất + audit tích hợp | Water/Ice Type C; event ordering, one-source fatal rescue |
| Networking/rate limit/codecs | Trích xuất | Authority, bounds, version/session/cast/event contract |
| WeaponSpecialEngine | Review/viết lại hành vi | Không dùng heuristic item-name thay archetype definition |
| Item/ore/creative registries | Tái tạo từ manifest | Phân biệt item đăng ký với cơ chế/recipe hoạt động |
| Machines | Giữ model ứng viên, xây hành vi | Sáu block tĩnh chưa phải máy có processing |
| Worldgen | Review/trích xuất | Seed sample và vùng khí hậu phải có số đo |
| NPC/elite/boss | Review asset và AI riêng | State machine, authority, telegraph và encounter test |
| Spirit beast/arena/professions | Inventory thiếu consumer/hành vi → backlog | Data class/spec chưa chứng minh feature end-to-end |
| UI/HUD/input | Giữ utility, refactor screens | Một model school, snapshot, keybinding quyết định rõ |
| VFX lifecycle | Giữ vai trò, audit implementation | Cast/session/sequence/cancel và buffer lifetime |
| VFX budget/diagnostics | Trích thuật toán có test | Cap particle và metric geometry riêng |
| 5 renderer refined | Ứng viên ưu tiên | Acceptance lại theo geometry/server events thật |
| 63 renderer khác | Kho ứng viên | Review theo từng đợt R6 |
| Fire/Water/Universal renderer | Cô lập rồi archive theo module | Gỡ callback ngay khi hết consumer, không chờ R9 |
| Sound manager/events | Review/trích xuất | ID audio, license, timing và resource coverage |
| Mixin damage/inventory/input | Review bắt buộc | Injection ordering và interaction Vanilla/mod khác |
| Test suite | Giữ theo requirement | Phân biệt static ID, unit behavior, integration và runtime |
| VisualQA/debug | Dev tooling | Không dùng payload preview để chứng nhận gameplay |
| `tools/` generators | Giữ có manifest | Bị ignore; cần version hóa tool và input/output |
| docs/integrated_rework | Baseline để reconciliation | Có xung đột; không coi label PASS là đã sạch |
| docs root/implementation_plan/audit/vfx | Lưu chứng cứ và mapping | Chọn một bộ active; giữ provenance lịch sử |
| assets / staging / archive | Review từng file | Hash duplicates không chứng minh vô dụng; nguồn và quyền chưa rõ |
| build/bin/cache/root snippets | Ứng viên dọn sau | Bảo toàn evidence và kiểm tra consumer trước |
| run/world saves | Giữ nguyên | Không nằm trong code rollback; chưa duyệt bỏ save support |

## Asset provenance

`assets.csv` liệt kê từng file cùng hash, đánh dấu UNVERIFIED thay vì suy đoán quyền sở hữu. Hai bản `blockbench-mcp/LICENSE` được tìm thấy trong assets và archive; README nhận diện tooling Blockbench MCP và giấy phép MIT. Phạm vi giấy phép của tooling không tự mở rộng sang mọi model/texture/audio khác.

`fabric.mod.json` khai báo All Rights Reserved. Không thấy LICENSE dự án tại root trong lượt inventory, dù build có cấu hình lấy file LICENSE. Đây là mục đối soát phát hành, không phải kết luận quyền pháp lý.

## Manifest xóa

**R0: không có file bị xóa hoặc di chuyển.** Khi chuyển module, lập danh sách exact paths + consumer đã gỡ + references động đã quét + snapshot khôi phục + verification gate. Cấm xóa đệ quy theo tên root như assets_archive hoặc run.
