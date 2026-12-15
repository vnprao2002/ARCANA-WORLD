# R2 — Foundation implementation và validation

> **Historical checkpoint:** Nội dung gốc ghi trạng thái tại revision của báo cáo; OAD-R2-02 thay thế Last Stand trong chuỗi cứu mạng. Trạng thái hiện hành và gate xem `REMAKE_MASTER_INDEX.md`, `R0_R2_REAUDIT_REPORT.md`; không dùng báo cáo cũ làm lệnh triển khai.

Ngày2026-12-15. Branch `remake/r2-foundation`, parentR1B `ca66b3e`. Status **BUILD_VALIDATED / FOUNDATION_RUNTIME_VALIDATED / FULL_R2_ACCEPTANCE_PENDING**. Không triển khaiR3/R4 và không đánh dấu toàn bộR2 hoàn tất khi các gate dưới còn mở.

## Pre-implementation và reuse

Manifest: `R2_PRE_IMPLEMENTATION.md`; authority R1B TC01..10 và OAD01..08. Package mới `com.arcanaworld.remake`; defaultlegacy giữ nguyên, remake profile early-return ở cả common/cliententrypoint. Legacydamage/inventorymixins bỏ qua khi remake active. Không registerlegacyengine,legacyserverstate,legacycastpayload,legacyVFXcallback trong remake.

Reuse đã inspect: `ManaEconomyManager` là công thức thuần; `DualGateValidator` là slot/elemental math; `ArcanaOreRegistry` chỉ đăng ký block/item cần cho configured-feature references; `ArcanaStatusEffects` chỉ định danh status cho CC. Năm raworeitems được đăng ký đúngID để lootJSON nạp hợp lệ. Không gọi `ArcanaItemRegistry`, legacyAI hay legacyonboarding để lấp phần thiếu.

## Đã triển khai

| Phần | Code | Phạm vi chứng minh |
|---|---|---|
| R2A catalog | ContentCatalog + arcanaworld-r2-identities.json | Immutable17schools/68skills/17passives; exactidentity manifest,Water/IceC; duplicate/orphan/missing/invalid reject; atomic publish,last-valid giữ nguyên |
| Six-axis contract | SkillContract | Selection/execution/geometry/timeline/presentation/visuals độc lập; legacymetadata là UNMAPPED/REVIEW_REQUIRED; không tự cấp GenericAoE |
| R2B state | PlayerStore + RemakeState | One service writer,schema221,logicaltickpersisted,cooldowns,mana,capsulewindow,stance/charge,loadout/progression; invalidexistingstore không tự tạo defaultđèsave |
| R2C policies | PlayerStore + RescuePolicy | Manareservations,capshelper,saturation600ticks,stanceCD,Ctrigger,Dcharges,deathreset chọnlọc,ordinarydeathreceipt/debit500idempotent |
| Live rescue boundary | LivingEntityDamageMixin + RemakeBootstrap | HooktryUseTotem sauarmor/absorption; Light10%→Phoenix30%→VanillaTotem trong các nguồn đã tích hợp; LastStand gated; grace200ticks chặn rescue tiếp,không chặn damage |
| R2D cast | CastService + OwnedResources | Session/cast/event IDs,deduprequest,reserve/revalidate/release/cancel,pinnedrevision; caps12projectile/2zone/24tempblocks/player,projectileTTL100ticks,cleanupidempotent |
| Network | RemakeMessage + RemakeClient | Version1/session/revision handshake,bounded2048chars/flatC2S messages,serverthreadvalidation/rate,school/stance intents; chunked68-IDpubliccatalog,ownerstate mana>=1delta,scoped eventwire; mismatchedclienttimeout |
| Presentation event policy | EventWindow | Bounded seen/tombstones,session/dimension/TTL,distinct out-of-order one-shot impacts |
| Lifecycle/metrics | RemakeBootstrap | Join/disconnect/death/dimension/stop wiring; newworldguard; foundation tickmetrics |
| Runtime harness | src/gametest | Separatetestmod,realMinecraftserver,6GameTests gồm Phoenix; not releasejar |

All68 rawskillJSON giữ nguyên. Identity/tuning audit không chứng minh per-skill mechanics đúng. Zero productionexecutionhandlers: request đúngschool nhưng chưamap trả `UNMAPPED_EXECUTION_R4_REQUIRED`, không tiêu mana/cooldown hoặc gọi enginecũ. Testhandler chỉ tồn tại trong unittests để exercise lifecycle; không có fakeimpact trong liveprofile. OAD-R2-01 đã chốt Phoenix eligible main inventory/hai tay; runtime exact-ID scan và consume1 chỉ tại successful fatal resolution.

Ordinarydeathreceipt core chưa nối economy/deathpenalty/UI củaR3. Passive framework có state/policies và Lightlivehook; đầy đủ17passiveeffects/reaction/chargeproc/decayChiTiết phải theo các đợtR6, không tính là đã đủ17nộitại. LastStand cần typedinfusioncomponent và giải quyết threshold-vs-fatal contract,không nhận diện bằng itemdisplayname. Phoenix tích hợp theo OAD-R2-01. VFXeventtransport/renderer hookup đầy đủ thuộcR4/R5; hiện chưarender newevents.

## Validation

Build validation: `gradle build --rerun-tasks`, tiếp theo `gradle build runR2GameTest -Parcanaworld_r2_gametest=true --no-daemon --offline` sau bổ sung protocol/Phoenix. Suite hiện tại:196tests/37suites/0failures/0errors (19R2tests mới +177tests cũ được chạy lại). Có compileClientJava trongfullbuild. Không dùng177historical thay cho kết quả mới.

Lệnh runtime: `gradle runR2GameTest -Parcanaworld_r2_gametest=true --no-daemon`. Sáu GameTest: persistentstateNBTroundtrip; nonfatalabsorption khôngrescue; Light trướcPhoenix/Totem và grace vẫnchết; VanillaTotemconsumption/effects; Phoenixinventoryconsumeone; Phoenixoffhand. Kết quả cuối và hashes lưu bằng `scripts/Capture-R2Evidence.ps1` tại `r2-evidence/`.

Hook được chọn sau inspect localmappedMinecraft1.21.1 bytecode: LivingEntity.damage gọiapplyDamage,kiểmtraisDead rồitryUseTotem; applyDamage chạyarmor,modifyAppliedDamage,absorption trướcsetHealth. Không tiếp tục dùng legacyrawdamageHEADrescue trong remake. Runtime tests xác nhận behavior tại boundary này.

Các lần harness đầu phát hiện testmodclasspath,missingoreID,reportpath và spawnprotection; đã sửa và chạy lại. Grace test phân biệt Totem bị consume với Totem rơi do actualdeath; không coi inventoryempty sau death là consumption. DevelopmentmockplayerAPI códeprecationwarning; không được gọi là realclientMPtest.

## Gate còn lại

Bằng chứng cuối được thu tại `r2-evidence/summary.json` cho source commit
`6bee0d8dc136de7e3ce7a5cb6b10461f5d133bca`: build thành công, 196 unit tests
và 6 Minecraft GameTests đều pass. Đối chiếu SHA-256 của 1.111 file asset và
skill JSON được bảo vệ: không có thay đổi. Release JAR không chứa test harness.
Đây là bằng chứng foundation; chưa xác nhận multiplayer hoặc hiệu năng đầy tải.

1. Dedicatedserver+hai client thật: handshake/reconnect/dimension/reload/eventobservation chưa nghiệm thu multiplayer.
2. Phoenixslot đã duyệt và nối live. LastStand còn gate: typed infusioncomponent chưa tích hợp; File04 mô tả HP<20%→shield15%MaxHP/4s khác fatal-prioritychain. Không suy ra custom1HPrescue từ legacycode. Cần chốt giao điểm threshold/shield/fatal trước triển khai nguồn này.
3. Wholeprocessrestart/crash/corruptNBT phục hồi chưa soaktest; JSON/NBTroundtrip và logicalclock tests không thay thếcrashtest.
4. Publiccatalog/ownerstate delta/eventmetadata đã có transport; renderergeometry và real2clienthandshake/reload/reconnect chưa nghiệm thu. Không đánh dấu protocolend-to-endaccepted; HUD/UI thuộcR3.
5. Detailed68mechanism/17Ultimate mapping cònR4/R6; currentcatalog làauditidentity/tuning,không xác nhận mọi legacyenum/timing đúng.
6. Tham sốawakening/burden đọcconfig và gameplayonboarding integration chưa làmR3; configTBD cũ không được tái dùng ngầm.
7. Performance20players/100machines<=3.50ms/tick chưa đo; harness mean/max và startup warnings không phải benchmark. Không cóclientframetimeGPUprofile.
8. Các gatearena/beast/assetrights/seed evidence từR1B giữ nguyên,không bị đóng bởi buildpass.

## Publish/rollback

PrivateGitHub: `vnprao2002/ARCANA-WORLD`. Main đã push `ca66b3e` và tagR0. R2push vào nhánhriêng sauchecks; không forcepush/merge main. Chỉsource,resourcescầnthiết,buildscript,tests,docs/evidenceđượcstage; không uploadworldsave,cache,credentials,rawassetsarchive hoặc ZIPbaseline.

Rollback code vềparentR1B; dùngprofilelegacy cho worldcũ. Remake chỉdùngnewworld/run-r2-*; không sửaoldsave,migrationaliases hay68JSON. Nếusave221 đãđượcghi,giữworldtest riêng; không mởworldremake bằnglegacy nhưmột migrationđượcduyệt.

## Next readiness

Có thể reviewfoundation để tiếp tụcR2 integration gates; chưađủđánh dấuR2fullyaccepted hoặc chuyểnthẳngR3 nhưđãđủmultiplayer. Changedfilesmanifest lấy từcommitdiff và evidencecollector; khôngxóa bấtkỳlegacyfile nào.
