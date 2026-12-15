# R2 — Open integration gates

## Current tracker after completion audit

**Full R2 Acceptance: PENDING. R3 has not started.** Specs use functional names linked in `REMAKE_MASTER_INDEX.md`. The earlier table below is historical and superseded for current status. Current observations and source hashes are in `reaudit-evidence/acceptance/`; the earlier209-test evidence remains historical.

| Gate | Current state | Evidence / next action |
|---|---|---|
| REC-31 Last Stand design | OWNER_APPROVED_CLOSED | OAD-R2-02: nonfatal threshold shield; Light→Phoenix→Totem→Death |
| Last Stand typed adapter | UNIT_AND_RUNTIME_GAMETEST_VALIDATED | Separate shield absorption, persistent player ICD; no full forging acceptance |
| Phoenix slots | OWNER_APPROVED_CLOSED | OAD-R2-01: main inventory/either hand; source ICD900s |
| Infusion count | OWNER_APPROVED_CLOSED | OAD-R2-03:38uniqueIDs; metadata/slot cost validated, not38effect implementations |
| Functional naming | REFACTORED_WITH_IDENTITY_EXEMPTIONS |22explicitmoves; save/network/registry IDs unchanged; protected assets not renamed |
| MP-R2 | BLOCKED_ENVIRONMENT | Need normal dedicated server +2actualclients; GameTests do not qualify |
| NET-R2 | UNIT_VALIDATED / REAL_CLIENTS_BLOCKED | Lease invalidation implemented; actual reload/reconnect/dimension scene and R4shape/effects remain |
| SAVE-R2 / SAVE-XFILE | FAIL_OBSERVED / R2_BLOCKER | Actual abrupt Minecraft JVM termination: inventory-first loses charm without ICD; mod-first restores charm with committed ICD/receipt. Durable coordinated recovery required before acceptance |
| Recovery rehearsal | CONTROLLED_PROBE_VALIDATED / LIVE_RECOVERY_NOT_RUN | Prepared file, readable backup, corrupt-original quarantine and explicit isolated backup restoration tested; no automatic ambiguous cross-file repair |
| PERF-R2 | BLOCKED_CONTENT_DEPENDENCY | No20players/100actualmachines; foundation ENDtick metrics do not cover total mod cost |
| SKILL-MAP | R4/R6_DEPENDENCY | Zero production handlers; all unsupported skills rejected |
| PAS-R2 sample implementation | FRAMEWORK_SAMPLES_IMPLEMENTED / EMBEDDED_RUNTIME_VALIDATED | Fire A, Gravity B, Ice C, Lightning D; actual entity damage/attributes/decay, reload and death; see current XML. This is not all17content or real-client lifecycle acceptance |
| PAS-R2 transport lifecycle | BLOCKED_REAL_CLIENTS | Embedded actor ACK and explicit teleport completion cannot prove reconnect, ordering or privacy over real transport |
| CONFIG | R3_DESIGN_GATES | Awakening probability/cost/burden and manual binding; HoldG already settled |
| ARENA/BEAST/SEED | R8_GATES | Insurance scope, bleedout/wipe/rewards, recall safety, real seed evidence |
| Asset rights/quality | PER_ID_REUSE_AND_RELEASE_GATE | File/geometry candidates are not rights/art approval |
| Full content IDs | DESIGN_COMPLETENESS_GATE | Recipe/NPC/quest IDs not fully allocated; SPEC references remain explicit |

## Current measured evidence

Build and213unit tests/43suites pass. Two separate Minecraft GameTest boots each pass20/20; four-passive witness is SEEDED at logical tick1238 then RESTORED at1270 with different process sessions. These are embedded actors, not two rendered clients. Release JAR excludes test/recovery harnesses. Protected baseline validation checks1625files unchanged, including514production asset files and68skillJSON.

| Performance channel | Observation | Acceptance |
|---|---|---|
| Foundation ENDtick, boot1 |1239samples, mean0.908ms, max164.702ms | PARTIAL_MEASURED, not total mod budget |
| Foundation ENDtick, boot2 |374samples, mean0.481ms, max46.299ms | PARTIAL_MEASURED, not total mod budget |
| Official20players/100actualmachines | No qualifying scene; R7/R8 content dependencies | DEFERRED_DEPENDENCY / NOT_ACCEPTED |
| Client rendering | No actual clients/frame capture | NOT_RUN |
| Real network cost/order/privacy | Dedicated launch stopped at EULA; no two-client transport | BLOCKED_ENVIRONMENT |
| Persistence IO | Crash outcomes/quarantine/backup observed; no isolated latency sampling | CORRECTNESS_FAIL_XFILE / LATENCY_NOT_MEASURED |

`runServer` returning0 after the EULA message is not server readiness. Owner setup and all unexecuted multiplayer scenarios are in RUNTIME_VALIDATION_RUNBOOK. Source/artifact hashes, changed-file list and crash observations are in `reaudit-evidence/acceptance/`. Full R2 remains PENDING; the snapshot failures need technical repair, not a new gameplay balance decision.

## Historical tracker at6edfb34 — superseded by the table above

Các quyết định cha OAD-R1A01..08 và OAD-R2-01 không bị mở lại. Bảng này chỉ ghi những phần chưa đủ điều kiện nghiệm thu.

| Gate | Evidence / nguồn | Chặn | Bước tiếp theo |
|---|---|---|---|
| REC-31 LAST-STAND-TRIGGER | File04 infusionC5: dưới20%HP→shield15%MaxHP/4s/ICD180s; rescuechain đặt source2 tại fatal boundary | LastStandliveintegration R2C | Owner chốt shieldthreshold và fatal-survival relationship; typedinfusioncomponent trước cấp effect |
| MP-R2 | GameTestembeddedplayers khác2clients thật | FullR2acceptance | Dedicatedserver+2clients handshake/reload/reconnect/dimension |
| NET-R2 | Hello/boundedintent/publiccatalog/stateDelta/eventmetadata đã có wire; chưa2clientvalidation,renderergeometry chưamap | FullR2Dacceptance | Exercise realclients/reload/reconnect và shape/eventhandlerR4 |
| SAVE-R2 | Logicaltick JSON/NBTroundtrip và TestServer loadsave; chưa systematiccrash/corruptionrecovery | FullR2Bacceptance | Processrestarttest+củngcốquarantine/savefailurefixture |
| SKILL-MAP | Raw68JSON giữnguyên,UNMAPPEDexecution | R4/R6skillacceptance | Review5mechanisms rồi63; rejectmissinghandler |
| CONFIG-R2 | Awakening/burden chưa onboardingreader; configlegacy có tênTBDkhôngđúngbaseline | R3 | Dùngconfig/JSONđúngDecisionLog,khôngcopylegacydefaults |
| PERF-R2 | Foundationtickcounters cómẫu,max cóthể>3.50ms; tải20/100chưa có | Performanceacceptance | Đo workloadđúng vàframe metrics; khônginfer từmean/harness |
| PHX-SLOT | Owner duyệt inventory/hands OAD-R2-01 | Đãđóngthiếtkế | Runtime6tests xácnhận cụthể,khôngscanarmor/accessory |
| ARENA/BEAST | R1Btimeout/wipe/insurance/reward/recall | R8 | Quyếtđịnh theo contract trước code |

LastStand không được suy ra thành giữ1HP chỉ vì legacyresolver làm vậy. Khi chưa chốt, remake không cấp LastStand qua displayname và không claim đủ4nguồn live. Phoenix hiện hợp lệ maininventory/offhand,consume1successful only; giữ cooldownriêng900s/grace200ticks.
