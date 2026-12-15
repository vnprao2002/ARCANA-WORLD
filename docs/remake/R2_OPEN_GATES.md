# R2 — Open integration gates

## Current tracker after completion audit

**Full R2 Acceptance: OPEN. R3 has not started.** Specs use functional names linked in `REMAKE_MASTER_INDEX.md`. The earlier table below is historical and superseded for current status.

| Gate | Current state | Evidence / next action |
|---|---|---|
| REC-31 Last Stand design | OWNER_APPROVED_CLOSED | OAD-R2-02: nonfatal threshold shield; Light→Phoenix→Totem→Death |
| Last Stand typed adapter | UNIT_AND_RUNTIME_GAMETEST_VALIDATED | Separate shield absorption, persistent player ICD; no full forging acceptance |
| Phoenix slots | OWNER_APPROVED_CLOSED | OAD-R2-01: main inventory/either hand; source ICD900s |
| Infusion count | OWNER_APPROVED_CLOSED | OAD-R2-03:38uniqueIDs; metadata/slot cost validated, not38effect implementations |
| Functional naming | REFACTORED_WITH_IDENTITY_EXEMPTIONS |22explicitmoves; save/network/registry IDs unchanged; protected assets not renamed |
| MP-R2 | BLOCKED_ENVIRONMENT | Need normal dedicated server +2actualclients; GameTests do not qualify |
| NET-R2 | UNIT_VALIDATED / REAL_CLIENTS_BLOCKED | Lease invalidation implemented; actual reload/reconnect/dimension scene and R4shape/effects remain |
| SAVE-R2 | PARTIAL_RUNTIME_VALIDATION | NBT/quarantine/save failure, atomic-file crash helper and process restart witness; full Minecraft crash/cross-file inventory consistency still OPEN |
| Recovery rehearsal | NOT_RUN | Copied-world manual recovery and failed-storage procedure in runbook |
| PERF-R2 | BLOCKED_CONTENT_DEPENDENCY | No20players/100actualmachines; foundation ENDtick metrics do not cover total mod cost |
| SKILL-MAP | R4/R6_DEPENDENCY | Zero production handlers; all unsupported skills rejected |
| PAS-R2 | OPEN_IMPLEMENTATION_AND_RUNTIME | Type A currently has identity, not a functioning effect fixture; B/C/D policy tests and Light live hook do not prove the complete five-step passive lifecycle or one runtime sample per type |
| CONFIG | R3_DESIGN_GATES | Awakening probability/cost/burden and manual binding; HoldG already settled |
| ARENA/BEAST/SEED | R8_GATES | Insurance scope, bleedout/wipe/rewards, recall safety, real seed evidence |
| Asset rights/quality | PER_ID_REUSE_AND_RELEASE_GATE | File/geometry candidates are not rights/art approval |
| Full content IDs | DESIGN_COMPLETENESS_GATE | Recipe/NPC/quest IDs not fully allocated; SPEC references remain explicit |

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
