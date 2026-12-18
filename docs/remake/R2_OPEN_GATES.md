# R2 — Open integration gates

## Current tracker after completion audit

**Full R2 Acceptance: PENDING. Conditional R3 is implemented in part, not accepted.** Specs use functional names linked in `REMAKE_MASTER_INDEX.md`. The earlier table below is historical and superseded for current status. Current observations and source hashes are in `reaudit-evidence/acceptance/`; the earlier209-test evidence remains historical.

| Gate | Current state | Evidence / next action |
|---|---|---|
| REC-31 Last Stand design | OWNER_APPROVED_CLOSED | OAD-R2-02: nonfatal threshold shield; Light→Phoenix→Totem→Death |
| Last Stand typed adapter | UNIT_AND_RUNTIME_GAMETEST_VALIDATED | Separate shield absorption, persistent player ICD; no full forging acceptance |
| Phoenix slots | OWNER_APPROVED_CLOSED | OAD-R2-01: main inventory/either hand; source ICD900s |
| Infusion count | OWNER_APPROVED_CLOSED | OAD-R2-03:38uniqueIDs; metadata/slot cost validated, not38effect implementations |
| Functional naming | REFACTORED_WITH_IDENTITY_EXEMPTIONS |22explicitmoves; save/network/registry IDs unchanged; protected assets not renamed |
| MP-R2 | OWNER_DEFERRED_ENVIRONMENT | EULA explicitly deferred; two isolated offline Fabric dev clients and probe prepared. No Premium purchase required; gameplay/transport/authentication remain distinct |
| NET-R2 | UNIT_VALIDATED / REAL_CLIENTS_BLOCKED | Lease invalidation implemented; actual reload/reconnect/dimension scene and R4shape/effects remain |
| SAVE-R2 / SAVE-XFILE | PHOENIX_RUNTIME_VALIDATED_TESTED_SCOPE | Frozen c45ff70:23/23scenarios plus2runtime fault probes; precise before/after validation, durable commit, idempotent replay, write fences. No global world/power-loss atomicity claim |
| Recovery rehearsal | DISPOSABLE_RUNTIME_VALIDATED / LIVE_WORLD_NOT_RUN | Crash/replay interruption, corrupt journal, ambiguous inventory, actual readonly filesystem failure and successful retry; originals preserved. No important Owner world used |
| PERF-R2 | PARTIAL_MEASURED / FULL_WORKLOAD_DEFERRED | Journal/recovery/IO and phase percentiles + JFR captured; synchronous transaction stalls measured. No20players/100actualmachines; ENDtick is not total cost |
| SKILL-MAP | R4/R6_DEPENDENCY | One authorized production Spark Slash handler; other67 unsupported skills rejected. Five-mechanism/full catalog acceptance remains R4/R6 |
| PAS-R2 sample implementation | FRAMEWORK_SAMPLES_IMPLEMENTED / EMBEDDED_RUNTIME_VALIDATED | Fire A, Gravity B, Ice C, Lightning D; actual entity damage/attributes/decay, reload and death; see current XML. This is not all17content or real-client lifecycle acceptance |
| PAS-R2 transport lifecycle | BLOCKED_REAL_CLIENTS | Embedded actor ACK and explicit teleport completion cannot prove reconnect, ordering or privacy over real transport |
| CONFIG | R3_DESIGN_GATES | Awakening probability/cost/burden and manual binding; HoldG already settled |
| ARENA/BEAST/SEED | R8_GATES | Insurance scope, bleedout/wipe/rewards, recall safety, real seed evidence |
| Asset rights/quality | PER_ID_REUSE_AND_RELEASE_GATE | File/geometry candidates are not rights/art approval |
| Full content IDs | DESIGN_COMPLETENESS_GATE | Recipe/NPC/quest IDs not fully allocated; SPEC references remain explicit |

## Historical foundation measurements at170d186 — retained evidence

Build and220unit tests/44suites pass. Two final Minecraft GameTest boots each pass22/22; four-passive witness is SEEDED at logical tick1238 then RESTORED at1272. These are embedded actors, not two rendered clients.23coordinated-journal scenarios and2additional real filesystem/ambiguity probes pass at frozen c45ff70. Release JAR excludes test/recovery/protocol-probe harnesses. Protected baseline validation checks1625files, including514production asset files and68skillJSON; see latest governance evidence for exact preservation results.

| Performance channel | Observation | Acceptance |
|---|---|---|
| Foundation ENDtick, final boot1 |1239samples; mean0.148ms/p95 0.368/p99 1.354/max19.624 | PARTIAL_MEASURED, not total mod budget |
| Foundation ENDtick, final boot2 |376samples; mean0.213ms/p95 0.516/p99 3.407/max6.935 | PARTIAL_MEASURED, not total mod budget |
| Transaction total, final boot1 |7samples; mean43.855ms/p95,p99,max63.144 | MEASURED_SERVER_THREAD_STALL; outside ENDtick counter |
| Journal write, final boot1 |21samples; mean9.713ms/p95 17.632/p99,max17.922 | MEASURED_IO_COST, small scene |
| Official20players/100actualmachines | No qualifying scene; R7/R8 content dependencies | DEFERRED_DEPENDENCY / NOT_ACCEPTED |
| Client rendering at170d186 | No actual clients/frame capture at that historical checkpoint | HISTORICAL_NOT_RUN; later single-client evidence below |
| Real network cost/order/privacy | Dedicated launch stopped at EULA; no two-client transport | BLOCKED_ENVIRONMENT |
| Persistence IO/recovery | Per-process/channel mean,p95,p99,max; raw JFR; real filesystem rejection and retry | PHOENIX_CORRECTNESS_VALIDATED / PERFORMANCE_NOT_FULLY_ACCEPTED |

`runServer` returning0 after an EULA message is not readiness. Owner has explicitly kept EULA unresolved; multiplayer remains blocked by that operational decision, not a requirement to buy accounts. Current evidence is `reaudit-evidence/transactions/`; earlier `acceptance/` artifacts remain historical. The historical164.702ms spike has no matching old JFR, so its cause is UNDETERMINED. New JFR captures GC/native file-force samples without proving the old cause or a controlled A/B improvement. Full R2 remains PENDING.

## Conditional R3 readiness assessment

The observed Phoenix consistency blocker is repaired and validated within the documented scope. Under current Owner steering, environmental two-client deferral and unavailable R7/R8 workload need not stop all development indefinitely. R3 may be reviewed as CONDITIONAL_FOUNDATION_READY once its exact ID manifest/first-loop scope is settled, with all unverified transport/performance gates carried forward. Conditional R3 is now partially implemented under OAD-UI-01/OAD-ONBOARDING-01; it is not FULL_R2_ACCEPTANCE or full first-playable acceptance. Frequent transaction consumers require IO/throughput review before implementation; the current synchronous Phoenix path is not a machine/crafting benchmark.

## Current first-playable evidence and carried gates — 2026-12-16

Checkpoint335b1e5 contains the approved custom-ID gameplay/assets/shared UI. Checkpoint550eb04 adds onboarding crash probes; probe existence is not a PASS.237unit tests/49suites and27Minecraft GameTests passed; one real development client plus integrated server passed a normal-input loop and graceful world reload. See gui-evidence/slash_hybrid/provenance.json. This does not validate two clients, dedicated transport, abrupt crash or final art.

| Gate | Current state | Next action |
| --- | --- | --- |
| Loan issue/revoke/completion | CRASH_VALIDATION_IN_PROGRESS | Separate frozen-JVM before/after participant and recovery probes; exact typed loan/ordinary-spear preservation |
| Onboarding loot/EXP receipt | CRASH_VALIDATION_IN_PROGRESS | Exact inventory quantities, unique receipt, pending25 EXP and idempotent replay |
| Spark Slash main silhouette | ART_REVIEW_PENDING / OWNER_REJECTED_CURRENT_COMPOSITION | Replace short ribbon-window composition with coherent flame crescent in a bounded future correction; do not increase particle count or gameplay bounds |
| Single-client lifecycle | PARTIAL_OBSERVED | Loop/reopen witnessed; death/dimension/reload/crash remain independently scoped |
| MP / full workload | OWNER_DEFERRED / DEPENDENCY_DEFERRED | Existing EULA decision and actual R7/R8 workloads unchanged |

The38-particle figure is this composition's emission maximum, not the canonical per-skill cap150. Green acid status particles are produced by CausticAcidProjectile's corrosion effect (source line26); SpellVisualClient does not emit heart/green status particles. Keep legitimate combat feedback and evaluate the main silhouette separately. Full R2 and R3 acceptance remain PENDING.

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
