# R0 — Bản đồ runtime, state và tham chiếu

> **Historical checkpoint:** Nội dung gốc ghi trạng thái tại revision của báo cáo; OAD-R2-02 thay thế Last Stand trong chuỗi cứu mạng. Trạng thái hiện hành và gate xem `REMAKE_MASTER_INDEX.md`, `R0_R2_REAUDIT_REPORT.md`; không dùng báo cáo cũ làm lệnh triển khai.

## Các đường đang hoạt động

| Entry | Đường gọi/state hiện tại | Đích chuyển đổi và điều kiện gỡ |
|---|---|---|
| `fabric.mod.json` main | `ArcanaWorld.onInitialize` đăng ký content, payload, reload, lifecycle, tick | Bootstrap chỉ đăng ký từng module một lần |
| Cast C2S | `ArcanaWorld` → `ArcanaServerState` → pending cast/release → Universal hoặc Fire engine | Một cast service; không có fallback legacy sau chuyển |
| Canonical gameplay | `behaviorKey` bắt đầu `universal_` → `ArcanaUniversalSkillEngine` | Handler theo cơ chế, test geometry/timing thật |
| Legacy gameplay | Fire/Water/stone-spike routing → `FireSkillEngine` và helpers | Trích primitive đạt yêu cầu, gỡ consumer cùng đợt |
| END_SERVER_TICK | `ArcanaServerState.tick` và các state collections | Tách owner cast/projectile/area/progression; không nhân đôi scheduler |
| Progression | `ArcanaPersistentData.SavedPlayerRecord`; repository tạo snapshot chuyển tiếp | Một storage contract; quyết định save migration tại R1 |
| C2S loadout/school/stance/cultivation/NPC | Entrypoint → server state/services | Kiểm tra authority, rate limit và writer của từng trường |
| Fatal damage | `LivingEntityDamageMixin` HEAD → lifesaving resolver; modify-damage → Fire hooks | Review thời điểm xét fatal với damage cuối cùng, armor/absorption/totem; chưa kết luận correctness từ test resolver |
| Skill JSON reload | `ArcanaDataLoaders` → parse → `SkillRegistry.applyLoadedDefinitions` | Snapshot chỉ publish khi toàn bộ contract hợp lệ |
| VFX S2C | Canonical lifecycle nhận trước và return; nếu không nhận mới Fire/Water/Universal fallback | Một dispatcher và event identity, giữ explicit unsupported result |
| World render | Canonical + Fire + Water + Universal + boss callbacks | Từng buffer phải có owner; không suy ra render trùng chỉ từ nhiều callback |
| Client state/HUD | State/progression payloads → `ArcanaClientState` → HUD/screens | Snapshot có quyền sở hữu rõ; kiểm tra UI đang import school registry nào |
| Resource reload/disconnect | Clear nhiều canonical/legacy buffers | Một lifecycle contract, kiểm thử world/session change |
| Join/respawn/stop | ServerState save/sync; PersistentData; ID-card inventory copy | Kiểm thử giữ progression/ICD/cooldown và side effects |
| Dimension change | Entrypoint hiện gọi sync state/progression | Chưa chứng minh cleanup channel/projectile chỉ từ callback này |
| Debug/QA | Commands và `VisualQaRunner` có trong source production | Tách activation/capture khỏi release sau khi có harness |

## Các mô hình chồng nhau cần kiểm tra consumer

- Hai `MagicSchoolRegistry`: catalog legacy trong `skill/` và 17-school model trong `magic/`.
- Static skill/tuning trong Java và loaded JSON snapshot cùng xuất hiện trong `SkillRegistry`.
- Persistent record, runtime PlayerState, progression snapshot và client state có mục đích khác nhau; phải lập bảng trường/writer khi chuyển, không mặc định mọi bản sao đều là bug.
- VFX canonical/fallback và vanilla particle server là các kênh khác nhau; cần event trace để nhận diện duplicate thật.

## Phạm vi quét tham chiếu

`internal-imports.csv` liệt kê import nội bộ của toàn bộ Java trong src; đây không phải call graph đầy đủ. Các entrypoint, mixin config, payload registrations, reload và render callbacks đã được đối chiếu trực tiếp.

References JSON/resource IDs, chuỗi behavior và các lệnh summon/give là dependency động. Trước mỗi lần xóa phải tìm cả tên class, ID namespaced, translation key, recipe/loot/model/texture reference và generator output. Không có reference tĩnh chưa đủ chứng minh file có thể xóa. Embedded third-party tooling có thể có runtime riêng; không nhập nó vào dependency graph mod chỉ vì cùng thư mục assets.
