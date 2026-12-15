# R0–R2 completion audit and governance report

Ngày2026-12-15, Asia/Bangkok. Base: `remake/r2-foundation` / `6edfb34`.
**R2 FOUNDATION HARDENED; FULL_R2_ACCEPTANCE_PENDING.** Không triển khai R3,
merge main, force push, xóa legacy, sửa protected asset/68skillJSON hoặc xóa tài liệu gốc.

## Tiếp nối kiểm chứng sau895e446

Phần này cập nhật tình trạng hiện tại; các bảng209unit/12GameTests và các gate ở phần audit trước bên dưới là lịch sử tại895e446. Bằng chứng mới tách ở `reaudit-evidence/acceptance/`, không ghi đè kết quả cũ.

- Build thành công; **213/213 unit tests,43suites**. Hai Minecraft GameTest server processes chạy **20/20 mỗi lần** trên world `passive_verified`; log lần một SEEDED, lần hai RESTORED cho bốn nội tại. Actor nhúng và ACK/teleport completion riêng của fixture không chứng minh multiplayer thật.
- Fire A, Gravity B, Ice C, Lightning D có effect runtime và lifecycle riêng; dùng store writer hiện có, không gọi passive engine legacy. Thử actual damage/attributes/expiry/ICD/decay, chết, dimension callback, datapack reload và restart. Mọi hàng content vẫn NOT_ACCEPTED; không triển khai17effects hay production68skillhandlers. Chi tiết giới hạn ở PLAYER_STATE_SPEC.
- Bốn world crash riêng đã bị dừng đột ngột bằng đúng PID Minecraft JVM, rồi restart kiểm tra NBT. Prepared/committed có snapshot nhất quán; **inventory_saved và mod_saved lệch inventory với ICD/receipt**. Đây là FAIL_OBSERVED của SAVE-XFILE, không phải PASS vì harness đọc được kết quả. Quarantine/backup probe được phục hồi có kiểm soát; không tự sửa world thật.
- Multiplayer2client thật vẫn BLOCKED_ENVIRONMENT. Dedicated launch và hướng dẫn Owner ở RUNTIME_VALIDATION_RUNBOOK; không dùng fake ACK để đóng gate. Full20players/100machines chờ nội dung R7/R8; rendering/network thực chưa đo; persistence IO latency chưa đo riêng. ENDtick mean/max chỉ là phần foundation, không xác nhận<=3.50ms/tick toàn mod.
- Conflict DOC-27 ghi lỗi cross-file mới. Owner Decisions không bị mở lại, scope R0–R9 và17/68/17/216/38 giữ nguyên. Không yêu cầu Owner làm thêm asset, không xóa legacy, không đổi protected resource hay identity.

**Full R2 Acceptance: PENDING.** Việc tiếp theo trong R2 là thiết kế và kiểm chứng durable coordinated recovery cho SAVE-XFILE, cùng kiểm thử2client thật. Không chuyển lỗi này thành dependency R7 để mở R3.

Đường dẫn file thay đổi và hash chính xác: `reaudit-evidence/acceptance/changed-files.csv`, `source-hashes.csv`, `artifact-hashes.csv`; kết quả tổng hợp `results.json`. Rollback bằng revert cả checkpoint source và evidence tương ứng trên nhánh review, không reset-hard workspace; hoặc checkout895e446 tại vị trí riêng. Trước rollback runtime, stop server và giữ toàn bộ world/inventory/modstate/backup/quarantine; không trộn inventory mới với modstate cũ. Không xóa các world crash để che lỗi đã quan sát. Main và protected assets không cần thay đổi để rollback lần này.

## Đánh giá R0–R2

| Stage | Đánh giá | Giới hạn |
|---|---|---|
| R0 | Kiểm lại manifest/ZIP2186entries và các mốc Git | ZIP cùng ổ đĩa không phải backup chống hỏng ổ; world saves không nằm trong baseline |
| R1A | Giữ27finding gốc,8Owner decisions và các follow-up;16mirrorpairs đối chiếu cả base/current | Reconciliation hoàn tất không có nghĩa mọi TBD hay runtime gate đã đóng |
| R1B | Hợp đồng authority/clock/cast/world mới được giữ; đặc tả lâu dài chuyển sang tên chức năng | R1B phasedoc là snapshot lịch sử, không được áp lại schema220/four-source rescue |
| R2 | Tách runtime legacy; thêm typed shield, strict save/quarantine/atomic replace, connection lease | Production skill handlers=0; real2client/fullcrash/fullworkload chưa nghiệm thu |

Máy đọc toàn bộ Markdown trong cây docs, lưu hash, normalized hash, số dòng và vai trò.
Review ngữ nghĩa tập trung vào authority, bảng catalog, hợp đồng, Owner decisions,
evidence, schema/migration và dependency. Đây không phải chứng minh mọi câu trong
toàn bộ lore/gameplay đã hết mâu thuẫn. Counts chính xác ở `reaudit-evidence/audit-summary.json`;
diff16spec từ base ở `spec-semantic-review.diff`. Mirror giống từng byte không có semantic
difference; normalization không được dùng để bỏ qua thay đổi gameplay.

## Quyết định đã chốt và thay đổi roadmap

**OAD-R2-02:** Last Stand chỉ cấp shield sau damage crossing>=20% xuống<20%MaxHP
và vẫn sống:15%MaxHP/4s/ICD180s. Typed component trên giáp; không stack/refresh/reset
ICD do unequip/dimension/reconnect/restart. Không cứu chí tử/giữ1HP. Fatal chain:
Light→Phoenix→Vanilla Totem→Death.

**OAD-R2-03:** Giữ đủ38infusionIDs, sửa tổng35 cũ; không loại3ID. Mỗi ID có metadata,
slot cost và test requirement; chưa tuyên bố38effect implementations.
**OAD-R2-04:** Đặt tên theo chức năng/domain. Thực hiện22pathmoves, cập nhật imports,
mixins, Fabric entrypoint, build và resource lookup. Giữ stable gameplay/network/save identities.

Hai reference có authority rõ được sửa ở File01: `speed_upgrade_module`→`module_speed`;
quest schema giver `bulletin_board`→`bulletin_board_terminal`. Architecture chuyển câu
khẳng định mọi JSON đã có thành yêu cầu data-driven, không tạo dummy definitions để khớp câu cũ.

`REMAKE_DOCUMENT_CONFLICT_REGISTER.md` ghi26finding mới/re-audit và27findingR1A gốc,
kèm file/section, giá trị, authority, ảnh hưởng, cách xử lý và approval. Đây không phải53conflict
đang mở. REC28..30 về rescue/arena/seed và REC31LastStand được nối tới TC/OAD/gate mới;
không bị bỏ qua vì bảng gốc có27hàng.

Master roadmap gốc được tìm trong Downloads và bảo toàn byte-for-byte; chưa có trong Gitbase.
`REMAKE_ROADMAP.md` ánh xạ R0–R9↔8phase spec, giữ scope. Old12-phase plan chỉ là reference
cho nội dung, không còn authority về deletion/schema/migration/order. R4 vẫn5skill; R6 phải
hoàn thiện63skill còn lại cùng17passives/reactions và equipment. R7/R8 phải hoàn thiện catalog,
không dùng một máy/mob mẫu làm toàn bộ denominator. Bảy batch2–3schools là đề xuất lịch,
ước lượng6–8vòng review, không phải cam kết thời gian.

Đơn vị đếm được tách:216items đã bao gồm28weapons/17tools/19protective IDs/
19functional block items/5modules.10armor groups không phải40items.7ore families có11block
variants;8Overworld biomes+1arena biome;12combat entities đã bao gồm2worldbosses/3beasts.
File07technical table có12structure IDs kể cả rift/arena infrastructure; headline14 còn đếm
4modified Vanilla. Giữ toàn bộ union. Các recipe/NPC/quest/profession chưa đủ stable IDs
dùng planning references, không tự đặt registry ID rồi tuyên bố100%complete.

## Content và asset

`REMAKE_CONTENT_COMPLETION_MATRIX.md` và CSV có từng ID với tám trạng thái độc lập:
design, registry, data, gameplay, asset, integration, test, acceptance. Framework và full content
là hai trạng thái riêng. `SPEC:` là planning reference, không phải approved registry ID.

`REMAKE_ASSET_MASTER_MANIFEST.md` và CSV ghi file/hash/dimensions/archive candidates,
output, phase, phân công AI và rights/quality. Toàn514production asset files được scan;
0missing local model/texture references trong phạm vi checks, **không** phải art/rights acceptance.
157model/animation candidate files ở production/assets/archive/staging được parse/hash.
Không suy black_hound/ice_hound/stone_golem thành model Linh Thú chính thức.

`OWNER_BLOCKBENCH_TASKS.md` có0mandatory handoff đã được chứng minh và6conditional cards
với đầy đủ ID/phase/texture/model/geometry/UV/pivot/bones/animation/output/acceptance/dependency/
priority. AI giữ2D/cuboid3D; rig phức tạp chỉ chuyển Owner sau bằng chứng AI attempt không đạt.
Không làm asset R3–R9 trong lượt củng cố R2 này và không ghi đè protected assets.

## Thay đổi code và kiểm chứng

Domain layout: data/catalog+atomic file; player/state+persistence; magic/cast+resources;
infusion/component+LastStand; combat/rescue; network/message+lease+dedup; runtime/composition;
client/protocol; mixin/damage stage. Naming exceptions về compatibility được liệt kê rõ.

Shield absorption ở PlayerEntity.applyDamage override: sau armor/effects, trước Vanilla
absorption/health/fatal. Shield riêng không ghi đè potion/Totem absorption. Grant xét HP sau
applyDamage nonfatal, trước rescue. Typed catalog giữ38identities; chưa triển khai37effects khác
hoặc forge/apply/remove gameplay R6/R7.

Persistence dùng strict load, quarantine copy, forced prepared file, backup và atomic replace;
save lỗi giữ dirty và báo rõ. Helper process Runtime.halt kiểm crash trước replace, không phải
kill Minecraft. One-file atomicity không cam kết transaction cùng Vanilla inventory/chunks.
Lease bị invalidate trước reload/dimension/reconnect ACK; stale intent không được mutate.

Full build gồm compileClientJava; **209unit tests/41suites,0failures/0errors**. Minecraft suite
**12GameTests**. Artifact cuối, source hash, code commit và hai-boot witness nằm ở
`reaudit-evidence/runtime-results.json` và các log/XML. Không dùng177/196/6 lịch sử làm kết quả mới.

Refactor từng phát hiện thiếu visibility/import sau chuyển package; đã sửa và chạy lại.
Coexist-absorption test phát hiện fixture cũ đặt absorption khi max absorption còn0, nên PASS cũ
không chứng minh mitigation. Đã sửa fixture và assert chính xác HP/absorption. Lượt thất bại
không được tính PASS. Embedded mock-player API còn deprecation warning; không gọi là real-client test.

Hai tiến trình Minecraft test server liên tiếp dùng cùng world để seed/restore ICD witness và
logical clock. Đây là graceful restart của test server, không phải full-server crash hay regular
two-client acceptance. Evidence đối chiếu deadline giữ nguyên, clock tiếp tục và session đổi.

Static checks gồm16MD+7schema mirror pairs,38uniqueinfusions/216catalog IDs, naming,
baseline ZIP/protected hashes, release JAR không chứa test harness, `git diff --check`.
Validator cũ đã bỏ nhãn100%/0P0contradictions vượt phạm vi; pass chỉ chứng nhận các assertions hiện có.

## Gate chưa đóng và quyết định tiếp theo

| Gate | Trạng thái / việc cần làm |
|---|---|
| Dedicated server+2actualclients | BLOCKED_ENVIRONMENT; RAM/server setup/EULA do Owner thực hiện theo runbook |
| Network end to end | BLOCKED_REAL_CLIENTS; reload/reconnect/dimension/stale lease; shape/effect snapshots phụ thuộc R4 |
| Full Minecraft crash/recovery | PARTIAL_ONLY; abrupt kill windows/cross-file inventory+ICD/receipt và manual recovery chưa đo |
| Official performance | BLOCKED_CONTENT_DEPENDENCY;20players/100actual machines chưa có; ENDtick counter không phải tổng mod cost |
| Skill/content |0productionhandlers; noR3implementation; acceptance theo từng ID còn mở |
| Passive framework sample gate | Type A chưa có effect fixture; chưa đủ trace five-step lifecycle/runtime sample cho cả A/B/C/D; PAS-R2 còn OPEN, tách khỏi17effectR6 |
| Product decisions | Awakening probability/cost/burden/manual binding; arena insurance/bleedout/wipe/rewards; beast recall; Chaos armor/LastStand coordination trước R6 |
| Rights/art/full IDs | Asset rights/quality, recipe/NPC/quest definitions và seed artifacts còn mở |

Không cần Owner duyệt lại các OAD đã chốt. Các TBD khác chỉ cần chốt trước feature/stage tương ứng;
audit không tự đưa hằng số mới vào config để coi là đã giải quyết.

## Changed files và rollback

Exact paths: `reaudit-evidence/changed-files.csv`;22moves: `naming-moves.csv`. Chỉ source/tests/
build/docs/schema+catalog metadata được stage; không world/cache/credentials/rawarchives/ZIPbaseline.
Không merge main hay force push; giữ các thay đổi trên nhánh R2 hiện tại.

Giữ checkpoint/audit commit, tạo checkout phụ ở6edfb34 hoặc revert toàn bộ audit commit trên
nhánh review; không reset-hard/xóa workspace. Naming rollback phải gồm imports/resource/entrypoint/
build cùng nhau. Asset/raw68JSON không cần rollback vì hash không đổi. Additive LastStand fields
vẫn schema221; giữ whole-world snapshot riêng. Không mở world mới đã ghi bằng legacy rồi gọi là
migration được duyệt. Manual recovery luôn copy world/quarantine/backup trước, giữ mọi bản gốc.

Readiness: review foundation hardening và tiếp tục đóng R2 gates; **chưa Full R2 Acceptance, chưa R3**.
