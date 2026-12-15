# R1A — Sổ đối soát baseline Arcana World

> **Historical checkpoint:** Nội dung gốc ghi trạng thái tại revision của báo cáo; OAD-R2-02 thay thế Last Stand trong chuỗi cứu mạng. Trạng thái hiện hành và gate xem `REMAKE_MASTER_INDEX.md`, `R0_R2_REAUDIT_REPORT.md`; không dùng báo cáo cũ làm lệnh triển khai.

Ngày: **2026-12-15 (Asia/Bangkok)**. Baseline đối chiếu: tag `r0-baseline-2026-12-15`, commit `b7ccb36`; bàn giao R0 `1efee0b`.

## Kết quả và thẩm quyền

**R1A_COMPLETED_WITH_TRACKED_GATES**. Chủ dự án đã duyệt tám quyết định ngày 2026-12-15; đã đồng bộ canonical/mirror. Những chi tiết gameplay phụ chưa chốt và evidence chưa chạy tiếp tục mở ở R1B/R8, không bị coi là đã PASS.

Nguồn thiết kế hiện hành: `docs/integrated_rework/`; `docs/` là bản mirror của 16 tài liệu chính. Decision Log có supersedes rõ được ưu tiên cho quyết định tương ứng. File 05 sở hữu catalog/registry ID và số thứ tự; File 03 sở hữu skill/passive; File 08 sở hữu cơ chế thú; File 09 sở hữu điều kiện perk; File 02 sở hữu mana/death; File 07 sở hữu arena. Nếu hai chủ đề giao nhau và mâu thuẫn thật thì không dùng thứ tự file để tự chọn gameplay.

Các nhãn lịch sử LOCKED, FINAL, DOC_PASS và 100% STATIC_PASS không tự giải quyết xung đột. Banner R1A trong các file được sửa dẫn tới sổ này. Không coi đề xuất trong REMAKE_PLAN tải về là phê duyệt của chủ dự án.

Trạng thái: `CORRECTED` = sửa tài liệu theo authority rõ; `RESOLVED_CONTRACT` = đủ căn cứ thiết kế nhưng còn implementation task; `WAIT_OWNER` = cần quyết định gameplay/phạm vi; `R1B` = thiết kế contract kỹ thuật; `EVIDENCE_PENDING` = thiếu phép đo; `TRACKED` = giao đúng giai đoạn với gate rõ. Tất cả các hàng đều có owner thực hiện là agent ở giai đoạn ghi nhận; WAIT_OWNER do chủ dự án duyệt.

## Sổ 27 mục từ R0

| ID | Nguồn và phát hiện | Authority / cách giải quyết | Consumer và gate | Trạng thái |
|---|---|---|---|---|
| REC-01 | Index ghi vũ khí 109–127, tool 128–136; File 05 §3.7 item109 là ember_pickaxe, item128 là terran_sledgehammer | Bỏ dải số sai trong Index, IMP-007 và rule11. Giữ mục tiêu 28 weapons/17 tools, tra bằng registry ID | R1B phải đối chiếu tập ID 04↔05↔registry, không chỉ tổng đếm | CORRECTED |
| REC-02 | File02 §Death step3 item141; Architecture §4.2 item093; File05 §3 item175 Phoenix, item141 armor | Catalog05: Phoenix item175; sửa hai reference, không thay heal/consumption | Item/UI/docs cross-link; REC-05/28 vẫn chặn cơ chế cứu mạng | CORRECTED |
| REC-03 | File08 §5 taming/commands: tether073, whistle075; Catalog05:078/086 | Sửa reference theo catalog; không sửa taming duration | Beast/item consumer R8; REC-29 riêng | CORRECTED |
| REC-04 | File05 item077 +50HP/+35Dmg; Decision IMP-016 supersedes; File08 §5.4 +20/+15 | Áp dụng +20% Max HP/+15% Base Dmg vào item077, giữ giá trị cũ trong đoạn lịch sử rõ ngữ cảnh | Beast evolution tests khi R8; chưa sửa runtime | CORRECTED |
| REC-05 | Architecture §4.2 Phoenix25%; File05 item175 và §anti-exploit30% | Owner duyệt 30% theo catalog nhạy cân bằng, nhưng theo OAD-R1A-01 | Lifesaving/item contract R1B/R2/R7 | OWNER_APPROVED |
| REC-06 | File08 §5.4 collar5m; File05 item0856m | Owner duyệt 5m theo beast behavior SSOT; giữ 15HP/min, nonstack | Aura footprint, item text, PET tests | OWNER_APPROVED |
| REC-07 | File02 death insurance200₳; File05/06 terminal500₳ | Owner duyệt 500₳ mỗi death được bảo hiểm; cần định nghĩa atomic debit/không đủ tiền | Economy/death transaction R3/R7 | OWNER_APPROVED |
| REC-08 | Index glossary/08 §5.4–5.5 ghi71+; File09 §4.4/registry perk36 ghiLv100 | Owner duyệt Lv100 theo perk registry09; 71+ chỉ là bậc nghề, chưa đồng nghĩa đã mở perk | Profession unlock, beast summon, tooltip | OWNER_APPROVED |
| REC-09 | File02 §radial R/Alt; Decision TBD-02-04 đã owner-approved HoldG | Sửa File02 HoldG, giữ Skill2=R. Stance V chỉ là default tạm có thể rebind, không tự chốt V/X | Input/UI R1B/R3; stance final Phase8 | CORRECTED |
| REC-10 | File02 §death co-op observer/không re-entry; File07 arena §an toàn cho teammate revive1lần/3.5s/35%mana/40%HP | Owner duyệt phân biệt DOWNED→revive tại chỗ và DEAD→observer/no-reentry. Tài liệu hiện gọi cả hai là chết nên theo OAD-R1A-05, các policy phụ được theo dõi riêng | Arena states/death penalties/reward eligibility R1B/R8 | OWNER_APPROVED |
| REC-11 | File10 §2.4 seed table ghi PASS; không tìm thấy runner/raw dataset qua inventory tên file và evidence hiện có | Hạ bảng thành UNVERIFIED, giữ số lịch sử truy vết. Không chứng nhận coverage10.8%. Thêm cảnh báo finite-sample/hash | R8 cần runner, revision, seed, sample definition, raw coverage; owner chốt mục tiêu đo | EVIDENCE_PENDING |
| REC-12 | Index §roadmap Phase2 passive/3 mana; Validation Report §phase matrix đặt mana ởPhase5 | Index §roadmap là implementation reference; matrix cũ được bao phủ bởi notice reconciliation. Bảng mapping bên dưới có hiệu lực cho kế hoạch remake | R1B viết lại matrix phụ thuộc, không coi lịch sử Phase report là gate thực thi | RESOLVED_CONTRACT |
| REC-13 | Hai school registries; code magic Water/Ice TypeD; File03 §2 và IMP-004 TypeC | Thiết kế khóa A4/B4/C6/D3 được giữ; code sửa R2, không phải thay spec | Mọi import registry, passive/unlock/UI phải chuyển cùng module | RESOLVED_CONTRACT |
| REC-14 | JSON target_type phân bố36/21/4/3/3/1, không diễn tả rõ behavior | R1B tách selection, execution, shape, timeline, presentation; R4 migrate5 mẫu | Definition schema/loader/handler/UI/VFX | R1B |
| REC-15 | Canonical data Ultimate dùng SKYFALL chung; File03 mô tả nhiều cast archetype | Theo từng skill File03 là baseline; chưa có quyết định supersedes để thống nhất SKYFALL. Lập mapping17 skill ở R1B | Không rewrite hàng loạt JSON R1A; R4/R6 từng đợt | RESOLVED_CONTRACT |
| REC-16 | FireSpark JSON SELF, INSTANT, cast_ticks4; File03 example ORIENTED_BOX | Shape theo spec; INSTANT vs4tick phải định nghĩa cast-time và presentation riêng | R1B schema invariants; R4 server hit-volume tests | R1B |
| REC-17 | Spec networking5 trường; actual phase/entity/instance bổ sung | R1B versioned contract: castId server sinh, event sequence, world/session, limits | Architecture+Decision+schema+network tests cùng đợt | R1B |
| REC-18 | instanceId source UUID/projectile UUID/0 | Không dùng player UUID như castId; eventId và projectileId khác castId | Duplicate/cancel/late event/zone lifetime; R2/R4 | R1B |
| REC-19 | PerformanceBaseline36/49/49/49/48; latestlog19/4/4/4/13 | Log cuối R0 snapshot xác nhận dãy sau. Sửa baseline bằng run label hồi tố; dãy trước historical-unlinked | Không gọi benchmark, không xóa log; gắn hash manifest R0 | CORRECTED |
| REC-20 | Universal execute dash teleport/AoE đích; wall/needle chưa handler riêng | R4 yêu cầu movement/collision/placement/projectile thật, event stream từ kết quả server | 5-skill behavior fixtures và hai-client test | TRACKED R4 |
| REC-21 | Decision TBD01..03 có defaults | 0.001 innate5; awakening_costs JSON optionA; burden[1,1.5,2,2.5,3]. Đây là STARTING_VALUE, không FINAL | Config ranges/sum probabilities; economy finalPhase6, balancePhase3/8 | RESOLVED_CONTRACT |
| REC-22 | File kế hoạch ghi đã nhận bỏ save support; chưa có user approval | Owner duyệt fresh-world development; giữ save cũ như fixtures. Chính sách phát hành/migration cần owner | Persistence schema, alias và protocol là quyết định riêng | OWNER_APPROVED |
| REC-23 | UNIT_TESTED bị gộp STATIC/BUILD trong draft | Giữ trục design, implementation, evidence độc lập; mỗi check NotRun/Pass/Fail/Blocked | R1B chuẩn metadata; build pass không kéo theo unit/runtime pass | RESOLVED_CONTRACT |
| REC-24 | Asset toolingMIT, modAllRightsReserved, per-file unknown | Giữ UNVERIFIED asset manifest; không suy quyền từ thư mục hoặc mod metadata | R6–R9 chỉ release asset xác định quyền | TRACKED RELEASE_GATE |
| REC-25 | VisualQaRunner trong client production source | R2/R5 harness; R9 artifact gate đảm bảo không chứa activation preview không chủ đích | Dev source/package config và inspection packaged jar | TRACKED R2/R9 |
| REC-26 | Loader catch từng JSON lỗi rồi publish partial | R1B fail-atomic snapshot + report invalid/duplicate IDs; policy giữ snapshot trước | R2 reload negative tests, authoritative snapshot | R1B |
| REC-27 | Fatal injectionHEAD kiểm tra health<=raw amount | Cần đúng final-damage stage với armor/absorption/totem; không xác nhận chỉ từ pure resolver | R2 integration/GameTest; không sửa mixin R1A | TRACKED R2 |

## Phát hiện bổ sung

| ID | Nguồn / xung đột | Khuyến nghị cụ thể | Owner / gate |
|---|---|---|---|
| REC-28 | File05 item175 và anti-exploit: tất cả rescue dùng chung900s; File02 §rescue và Architecture §4.2: grace10s, Light900s/LastStand180s/Phoenix900s/Totem | Giữ priority4 bước và grace200ticks; cooldown nguồn riêng, không khóa tất cả nguồn900s. Phoenix tiêu hao1 bùa theo catalog; cần owner duyệt consumption và lock semantics | OWNER_APPROVED OAD-R1A-01/06; Phoenix slot vẫn TBD |
| REC-29 | File05 item078 channel3.0s; File08 §5.2 channel2.5s, perk1.5s; File05 whistle128block recall khác commands24m/36m trong08 | Đề xuất taming2.5s/1.5s theo behavior08. Phân biệt command range với recall range; recall128m chưa được xác nhận là tương đương command | OWNER_APPROVED OAD-R1A-07 timing; recall policy còn gate R8 |
| REC-30 | Worldgen table sample[-4096,+4096],262144chunk columns; inclusive endpoints/chunk enumeration chưa rõ, thuật toán anti-clustering không chứng minh coverage10.8% | R8 định nghĩa mẫu half-open/coordinate sampling; trần12% vẫn là yêu cầu thiết kế,10.8% là mục tiêu chưa nghiệm chứng. Không tự thay threshold115 | EVIDENCE_PENDING; owner chốt statistical acceptance trước R8 |

## Mapping và phụ thuộc bắt buộc

| Remake | Phase Index | Nội dung gate |
|---|---|---|
| R0/R1 | 1 | Inventory, reconciliation, authority, contract |
| R2 | 2 + nền3 | Persistence, passive A/B/C/D, mana caps40%/OOC+150%/saturation30s/combat160ticks, lifesaving4 nguồn, metrics |
| R3 | Một phần2–4/6 | Survival1 hệ,1weapon,1enemy,resource→recipe→reward→save; gameplay bình thường |
| R4 | Một phần3 | Fixture bốn hệ/năm kỹ năng; Ultimate state hợp lệ, gọi cast service và network validation thật |
| R5 | Xuyên Phase | Motion/presentation/profiling; làm nối tiếp từng skill R4 rồi stress tổng hợp |
| R6 | Hoàn thiện2–4 | Magic/passive/reactions/equipment theo đợt; không bỏ passive/weapon VFX |
| R7 | 4–6 | Tools/armor/infusion/machines/profession/economy |
| R8 | 6–7 | World/arena/boss/beast; seed evidence |
| R9 | 8 | Integration/compatibility/release theo phạm vi duyệt |

Ngân sách3.50ms/tick là gate cho workload20players/100machines, không được kết luận từ empty-server smoke test. Instrumentation bắt đầu R2. Particle150/400 và single50%throttle được giữ; geometry/draw cost là metric riêng. Save/protocol, cast/session/arena identity phải tách biệt. Không kéo legacy fallback vào runtime mới để lấp handler thiếu.

## Đề nghị duyệt để đóng R1A

Các đề xuất gốc đã được owner duyệt thành OAD-R1A-01..08; xem Decision Log. Bảng lịch sử các nguồn xung đột vẫn giữ để truy vết, nội dung Owner Approved có precedence.

Save policy đã duyệt: ưu tiên world mới, không yêu cầu migration trong remake, giữ saves/aliases/baseline/assets; chưa cam kết old-save release compatibility và không gộp với protocol compatibility.

Đợt đối soát R1A hoàn tất với các gate chuyển tiếp rõ ràng; tiếp tục R1B theo yêu cầu owner. Không nâng EVIDENCE_PENDING thành PASS.

## Kiểm chứng và giới hạn

R1A chỉ sửa documentation và validation tooling. Báo cáo validator cũ chỉ chứng nhận checks mà script thực hiện; nó chủ yếu kiểm tra existence/link/keywords/sync, không chứng minh mọi con số, công thức, roadmap và cross-reference đúng. Không chạy build/runtime/multiplayer mới. Evidence historical được bảo toàn trong baselineR0. Những câu lịch sử vẫn lưu trong changelog không ghi đè precedence của sổ này.

Kiểm tra mới `scripts/Validate-R1A.ps1`: **23 checks, 0 failures**; gồm 16 mirror checks, reference/evolution/evidence checks và bảo vệ hash source/resource/assets/tool/build. Evidence có `r1a-evidence/checks.json`, `summary.json`, `source-quotes.csv` (đường dẫn, số dòng, nguyên văn để đọc chéo). Đây không phải 23 gameplay tests.

Validator hiện hữu `python docs/scripts/validate_docs.py` cũng thoát 0. Dòng output cũ “0 P0 contradictions” vượt quá phạm vi semantic checks của script; kết quả exit 0 chỉ chứng nhận các checks đang cài đặt. Không dùng dòng đó để đóng WAIT_OWNER trong sổ này. `git diff --check` đạt; diff source/build configuration rỗng.

Sau owner approval: 6 CORRECTED,5 RESOLVED_CONTRACT,5 R1B,4 TRACKED,2 EVIDENCE_PENDING,8 OWNER_APPROVED. Các TBD phụ không bị đóng theo status của quyết định cha.
