# R2 — Pre-implementation manifest

> **Historical checkpoint:** Nội dung gốc ghi trạng thái tại revision của báo cáo; OAD-R2-02 thay thế Last Stand trong chuỗi cứu mạng. Trạng thái hiện hành và gate xem `REMAKE_MASTER_INDEX.md`, `R0_R2_REAUDIT_REPORT.md`; không dùng báo cáo cũ làm lệnh triển khai.

Authority: R1B TC01..10; OAD-R1A01..08. R2 triển khai foundation, không triển khai5skill handlers thuộcR4 hoặc policyPhoenix-slot/arena/beast còn gated.

Architecture choice: profile `remake` chạy qua bootstrap riêng và early-return cả client/common entrypoints; profile `legacy` giữ baseline hiện có. Mỗi process chỉ chạy một profile; không fallback giữa hai engine. Default legacy được giữ cho world hiện tại; dùng `-Parcanaworld_runtime=remake` cho world testR2. Legacy mixin damage/inventory bỏ qua khi remake active. Không xóa consumer legacy trước migrationR4/R6.

Write scope: `com.arcanaworld.remake` core catalog/snapshot, playerstore,policy,cast,eventwindow; Fabric persistent-state/reload/network/bootstrap adapter; client remake handshake/status; entrypoint routing/mixin guards; Gradle profile propagation; unit/integrationtests; R2docs. PayloadIDs: `arcanaworld:r2_message_s2c`, `arcanaworld:r2_message_c2s`; persistent key `arcanaworld_r2`,schema221. Gameplay contentIDs không thêm/xóa: dùng68JSON hiện có làm identity/tuning input và17passiveIDs từFile03. Unmapped behavior được đánh dấu explicitly; không suy ra GenericAoE từ legacy target_type.

Tests: snapshot exactcounts/immutability/duplicate/missing/invalid fail-atomic; passive taxonomy; playerstore roundtrip/restart clock/corrupt-save/no fallback; mana reservations/cancel/release; passive cooldown; final damage rescue policy/no consumption; duplicate/stale event; lifecyclecleanup; platform handshake/newworldguard; dedicatedsmoke khi môi trường cho phép. FullGradle test+compileClientJava+build sau tích hợp.

Reuse decision: chỉ dùng mana formula helper thuần đã inspect; không dùng legacyPlayerState/SkillRegistry/engine/renderer trong remake bootstrap. Persistence mới không đọc/ghi alias/save cũ; rawlegacy68JSON bất biến. R2catalog chưa chứng nhận timing/geometry68skill; execution/presentation mapping chi tiết là gateR4/R6.

Rollback: checkpointR1Bca66b3e; branchremake/r2-foundation; worldtest riêng. Không ghi oldworld; không pushworld/credentials/cache/assettooling/node_modules. GitHub push approved bởi user; remote accessibility đang kiểm tra độc lập.
