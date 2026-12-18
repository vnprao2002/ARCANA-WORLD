# Remake document conflict register

Base6edfb34; current decisions OAD-R2-02/03/04 recorded2026-12-15. Resolved design does not imply runtime acceptance. No original document deleted. Open items block only their stated feature/stage; never choose gameplay from two genuinely conflicting approved clauses.

| ID | FileSection | ConflictingValues | Authority | Impact | Resolution | OwnerApprovalStatus |
| --- | --- | --- | --- | --- | --- | --- |
| AUDIT-CHILD-01 | CreatureContentRegistry.java:12; SpellPresentationRegistry.java:11–18 vs completion matrix | Registered acid projectile and particle/sound IDs had no independent tracking rows | Actual source identities; File08 Caustic Spider attack; approved Spark Slash composition | Untracked implementation assets/behavior/acceptance | Add separately classified technical children; never count them as extra catalog mobs/skills/items; per-ID verification remains pending | RESOLVED_TRACKING; no new lore/content approval inferred |
| AUDIT-CAP-01 | FireSparkSlashHandler.java:26–34 vs File03 §7.2 | Initial suspicion of missing16-target limit was too broad: spec requires a bounded spatial query and sorted N<=16, and this handler already filters geometry then limits3 | Exact File03 §7.2 MaxTargetsPerAoEScan wording | No confirmed target-count violation; expand(5) broad-phase box may do unnecessary work | WITHDRAW the missing-cap claim; review tighter prism AABB/profile in mechanics validation without changing nearest3 selection | CAP_SUSPICION_WITHDRAWN; bounding-box optimization remains unmeasured |
| AUDIT-LOD-01 | SpellVisualClient.java:57–61/77–82 vs File03 §7.2 | Lowering per-instance allowance150→75 alone does not halve an emission pattern totaling38; geometry LOD and particle density are separate | File03 §7.2 and OAD-VFX-01 | FPS/preset runtime behavior may not match density intent | Verify emission density independently of cap; fix in bounded presentation work without applying a second allowance throttle | OPEN_PRESENTATION_VALIDATION |
| AUDIT-CURRENT-01 | R2_OPEN_GATES.md lines5/19/38/46; SKILL_EXECUTION_SPEC.md line7; FIRST_PLAYABLE_CONTENT_MANIFEST.md line3 | Current-labelled text still says R3 not started/0 handlers/no clients/old branch vs implementation and native witness | OAD-UI-01, OAD-ONBOARDING-01; checkpoints335b1e5/550eb04 and source/evidence | Agents could repeat foundation work or misread current acceptance | Correct current statuses to1 handler/67 unsupported, partial conditional R3, one-client witness; retain original measurements as historical; art/crash/MP gates stay open | RESOLVED_REPORTING_ONLY; no gameplay change |
| ART-TOOL-01 | implementation_plan/06_ASSET_CREATION_PLAN.md §1 lines24–29 vs current Owner asset instructions | Old plan bans Python/PIL PNG authoring; Owner explicitly requests editable scripted pixel art/model JSON and PNG+Java+Minecraft VFX | Current Owner instruction > superseded implementation plan, per Master Index | Tool selection and honest provenance | Scripted original pixel assets permitted; keep old plan unchanged/reference-only; technical and art acceptance independent | RESOLVED_BY_EXPLICIT_OWNER_INSTRUCTION; no new approval inferred |
| DOC-01 | Downloads REMAKE_PLAN_R0_R9.md vs repo6edfb34 | Original R0–R9 absent in Git; download says DRAFT | Owner task + original hash | Agents could follow old12-phase plan | Import byte-identical original; functional roadmap with explicit overrides | CLOSED_PROVENANCE; no blanket draft approval |
| DOC-02 | docs/ vs docs/integrated_rework/16MDpairs | Two copies; whether divergent unknown before this audit | R1A canonical/mirror policy | Two competing authorities | Compare bytes/SHA/NFC text; keep mirrors, no deletion | CLOSED_CHECK;16pairs identical |
| DOC-03 | Architecture§6 / implementation_plan05 schema220 vs TC05 schema221 | Old migration/aliases vs fresh-world remake | OAD-R1A-08 + TC05 | Destructive legacy-save writes if wrong contract applied | Current technical specs221; old migration prose reference-only; keep stable save key | RESOLVED_SCOPED_OVERRIDE |
| DOC-04 | implementation_plan/05_FULL_IMPLEMENTATION_ROADMAP.md§1 vs File11PartXII vs downloadedR0–R9 | 12phases0–11 vs8specphases vs10managementstages | Original roadmap mapping + Owner current scope | Wrong sequencing/deletion/acceptance | Keep historical plans; use dependency table, no scope cuts | RESOLVED_MANAGEMENT_MAPPING |
| DOC-05 | File02§6.2;03§2.1;04§5.3C5;Architecture§4.2;TC06 | LastStand fatal source vs nonfatal threshold shield | OAD-R2-02 | Wrong rescue/consumption and abuse | Typed shield; remove LastStand from fatal chain; update all active specs | OWNER_APPROVED; integration tests recorded separately |
| DOC-06 | File04title/§5.3;File11§6.3;legacyroadmap | 35headline vs38unique listedIDs: A5+B8+C5+D5+E5+F5+G5 | OAD-R2-03 | Three features might be silently cut | Retain38; update counts/schema/validators; per-ID metadata/test requirement | OWNER_APPROVED; full38effects not implemented |
| DOC-07 | OriginalroadmapD2/§5 vs TC02 and protectedJSON | Rewrite68target_type immediately vs preserve until reviewed conversion | TC02 + Owner no protectedJSON edits | Overloaded selection/geometry; bulkmechanical rewrite | Six-axis contract; keep68JSON byte-stable; rejectUNMAPPED | RESOLVED_CONTRACT; per-skillmappingR4/R6OPEN |
| DOC-08 | Originalroadmap§2 vs Owner acceptance taxonomy | UNIT_TESTED=STATIC/BUILD vs independent evidence states | Current Owner request§6 | Tests incorrectly certify content | Independent design/framework/content/build/runtime/MP/full acceptance | RESOLVED_GOVERNANCE |
| DOC-09 | implementation_plan/03_DOCUMENT_CLEANUP_PLAN.md§3/§6 | DELETE_SUPERSEDED113files and20mirrors vs preserveoriginal/protected | Current Owner no-delete instruction | Loss of provenance/assets | Mark old deletion directives reference-only; no deletion this audit | OWNER_INSTRUCTION_APPLIED |
| DOC-10 | File01§5.3chain02 reward vs File05item212 | speed_upgrade_module vs module_speed | File05 authoritative itemregistry; R1A IDpolicy | Undefined reward ID | Correct example reward to module_speed; do not create alias/newitem | CORRECTED_BY_EXISTING_AUTHORITY |
| DOC-11 | File01questschema giver vs File06§3.0 | arcanaworld:bulletin_board vs bulletin_board_terminal | File06 registered block contract | Undefined questgiver reference | Normalize schema example to bulletin_board_terminal | CORRECTED_BY_EXISTING_AUTHORITY |
| DOC-12 | File07§4headline and§4.1 technicaltable vs roadmap14structures | 10custom+4modified vs12technicalrows includingriftgate/arenachamber | File07 preserves both scopes; Owner no contentcut | Wrong denominator/new-registrycount | Keep union12technicalIDs+4modifications; distinguish2infrastructure entries; classify per-ID beforeR8acceptance | NO_CONTENT_REMOVED; semantic classification trackedR8 |
| DOC-13 | File04§3.6 vs roadmap10armor | 10groups vs19protectiveitemIDs including1shield | File04 grouping + File05 identities | Doublecount or assume40armorpieces | Record10groups/19listedIDs; itemsubtypes not additive | RESOLVED_COUNT_UNIT; no change to items |
| DOC-14 | File05§2 ore families vs blocktable/R2registry | 7orefamilies/11blockvariants vs5plainregisteredblocks | File05 technicaltable | Registration mistaken for completeorecontent | Track11IDs; current5reuse only compatibility, not full oreacceptance | IMPLEMENTATION_GAP_R7/R8 |
| DOC-15 | File10§2.4 / R1A REC11/30 | Seed benchmark PASS-style rows vs absentrunartifacts | Evidence taxonomy + R1A evidencegate | False biomecoveragevalidation | Keep PENDING until actual10seed sweep; no infer10.8% from11.5%regiongate | OPEN_EVIDENCE; no Owner numeric choice invented |
| DOC-16 | Architecture§8.2 / docs validators | Text saysall216/38/19/12/9definedinJSON vs actualmostly68skills+legacyloot/worldgen | Actualresources + independentcontentmatrix | False implementationcoverage | Restate data-driven requirement in future tense; trackmissingdata perID | CORRECTED_CLAIM; contentpending |
| DOC-17 | R2report performance counters vs Architecture§7.2 | END_SERVER_TICK foundationmean/max vs totalmod<=3.50ms/tick20players100machines | TC09 + Architecturebudget | False full-loadperformancePASS | BLOCKED fullworkload; collectseparatecallback/IO/CPU/GPUcosts | OPEN_DEPENDENCY; no fakeworkload |
| DOC-18 | R2tests nonfatalArmorDoesNotRescue vs actualfixture | Setabsorption20 withdefaultmaxabsorption0; oldassert onlyabs<20 | Mapped1.21.1 + correctedRuntimeGameTest | OldPASS didnotproveabsorption consumed | Setmaxabsorptioncapacity; assertHPunchanged andexactabsorption15 | TEST_CORRECTED; currentresult required |
| DOC-19 | TC05 vs initialPersistentState.save/loadbehavior | Strictread butVanillamanager canswallow; noquarantine/atomicmodsave | TC05 persistencecontract | Silentdefaults/savefailure/data loss | Strictcustomload; quarantinecopy; forcedtemp+backup+atomicreplace; dirtyonfailure; coordinated Phoenix journal now tested | IMPLEMENTED; PHOENIX_RUNTIME_SCOPE_VALIDATED_c45ff70; see DOC-27 |
| DOC-20 | TC04 vs initialhello/readywiring | ACKcheckedprotocol/session only; nofreshleaseforreload/dimension | TC04session/revision authority | Staleready/intents afterworldorrevisionchange | Connectionlease boundrevision/dimension;invalidatebeforeACK; negativeunittests | IMPLEMENTED; actual2clientsOPEN |
| DOC-21 | Newruntimepackage/resource names vs OAD-R2-04 | com.arcanaworld.remake and arcanaworld-r2-identities.json | OAD-R2-04 | Temporaryarchitecturepersists | 22explicitmoves bydomain; fixedimports/mixin/Fabric/build; stableidentityexemptions | OWNER_APPROVED_REFACTOR; currentbuild required |
| DOC-22 | File04chaosarmor§3.6 vs LastStandshield | Setbonus35%reduction3s90sCD and notsametickLastStand; orderingnotdefined | File04 + OAD-R2-02 nonfatalcontract | Futuretwoeffectcoordination ambiguous | Do not addChaossetbehaviorinR2; requiretypedsetandprioritycontractbeforeR6 | OPEN_R6; no inventedpriority |
| DOC-23 | Recipes/NPC/quests/professions catalog prose vs exhaustiveIDrequest | Full namedbehavior butnotallstabledefinitionIDs/formulas allocated | DomainSSOT + Owner fullcontentrule | Unknown denominator cannot claim100% | TrackactualIDsandSPECreferences; allocateexactIDs/contracts beforecontentacceptance | OPEN_DESIGN_COMPLETENESS; not silently fabricated |
| DOC-24 | Assetreuse plans/license/tooling vs actualassetfiles | MITtoolinglicense vs UNVERIFIEDtextures/models; matchingfilename vs validgeometry/rights | R0provenance + Ownerassetpolicy | Wrongreleaseasset/reassignallworktoOwner | Candidatesonly, per-filehash/UV/rigreview; AIproductionfirst; conditionalOwnercards | OPEN_RIGHTS/QUALITY; no assetoverwrites |
| DOC-25 | R1BTBD02/arena/beast gates vs labelsR1ACompleted | Awakeningcost/probability/burden/manualbinding;bleedout/wipe/insurance/rewards/recallunknown | R1Bscopedgates + Owner decisions | Unapprovedconstants accidentallycoded | KeepconfigTBD/progressiongateR3 andarenabeastgateR8; HoldGalreadyclosed | OPEN_SCOPED; do not reopenclosedPhoenix/taming/dualbeast |
| DOC-26 | OriginalR2passivegate vs earlierPlayerStateStore/tests | EarlierTypeAidentityonly vs requiredA/B/C/D five-boundary runtime samples | OriginalroadmapR2 + TC09/PAS01 | Catalog/typecoverage mistaken for completepassiveframework | PassiveService now implements Fire/Gravity/Ice/Lightning samples; current acceptance evidence records actual entity effects, reload and restart; full17effectsR6 separate | SAMPLE_IMPLEMENTED; EMBEDDED_RUNTIME_EVIDENCE; REAL_CLIENT_LIFECYCLE_OPEN |
| DOC-27 | TC05 cross-file consistency vs historical8ac4f3c abrupt crash checkpoints | Historical inventory-first/mod-first mismatches vs required consistent Phoenix consumption/ICD | TC05 + Owner no loss/duplication; transactions evidence at frozen c45ff70 | Lost item or restored consumed item across independently saved files | PREPARED/COMMITTED/APPLIED journal; exact image validation; save fences;23/23requirements+2real fault probes; old negative artifacts retained | TECHNICAL_REPAIR_RUNTIME_VALIDATED_TESTED_SCOPE; multiplayer OWNER_DEFERRED; no gameplay decision reopened |
| DOC-28 | ENDtick mean vs total persistence/tick performance | Historical max164.702ms with no JFR; synchronous journal callbacks outside ENDtick | Architecture<=3.50ms/tick workload + Owner evidence policy | Low mean mistaken for total-budget acceptance or a controlled A/B improvement | Per-channel mean/p95/p99/max and JFR; report43.855ms mean/63.144ms max transaction sample; no causal claim for old spike; full workload deferred | MEASURED_LIMITATION_OPEN; no dummy20player/100machine benchmark |

## Carry-forward of the complete R1A reconciliation table

Historical findings and authority remain traceable below. CLOSED decisions are not reopened. For Last Stand, newOAD-R2-02 takes precedence over olderfour-source text; R0 asset/seed/openarena gates continue. R1A OWNER_COMPLETION and DecisionLog determine approval when this earlier table records a preapproval status.

| ID | FileSectionAndValues | Authority | ImpactAndAction | RecordedStatus | Approval | Source |
| --- | --- | --- | --- | --- | --- | --- |
| REC-01 | Index ghi vũ khí 109–127, tool 128–136; File 05 §3.7 item109 là ember_pickaxe, item128 là terran_sledgehammer | Bỏ dải số sai trong Index, IMP-007 và rule11. Giữ mục tiêu 28 weapons/17 tools, tra bằng registry ID | R1B phải đối chiếu tập ID 04↔05↔registry, không chỉ tổng đếm | CORRECTED | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:21 |
| REC-02 | File02 §Death step3 item141; Architecture §4.2 item093; File05 §3 item175 Phoenix, item141 armor | Catalog05: Phoenix item175; sửa hai reference, không thay heal/consumption | Item/UI/docs cross-link; REC-05/28 vẫn chặn cơ chế cứu mạng | CORRECTED | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:22 |
| REC-03 | File08 §5 taming/commands: tether073, whistle075; Catalog05:078/086 | Sửa reference theo catalog; không sửa taming duration | Beast/item consumer R8; REC-29 riêng | CORRECTED | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:23 |
| REC-04 | File05 item077 +50HP/+35Dmg; Decision IMP-016 supersedes; File08 §5.4 +20/+15 | Áp dụng +20% Max HP/+15% Base Dmg vào item077, giữ giá trị cũ trong đoạn lịch sử rõ ngữ cảnh | Beast evolution tests khi R8; chưa sửa runtime | CORRECTED | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:24 |
| REC-05 | Architecture §4.2 Phoenix25%; File05 item175 và §anti-exploit30% | Owner duyệt 30% theo catalog nhạy cân bằng, nhưng theo OAD-R1A-01 | Lifesaving/item contract R1B/R2/R7 | OWNER_APPROVED | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:25 |
| REC-06 | File08 §5.4 collar5m; File05 item0856m | Owner duyệt 5m theo beast behavior SSOT; giữ 15HP/min, nonstack | Aura footprint, item text, PET tests | OWNER_APPROVED | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:26 |
| REC-07 | File02 death insurance200₳; File05/06 terminal500₳ | Owner duyệt 500₳ mỗi death được bảo hiểm; cần định nghĩa atomic debit/không đủ tiền | Economy/death transaction R3/R7 | OWNER_APPROVED | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:27 |
| REC-08 | Index glossary/08 §5.4–5.5 ghi71+; File09 §4.4/registry perk36 ghiLv100 | Owner duyệt Lv100 theo perk registry09; 71+ chỉ là bậc nghề, chưa đồng nghĩa đã mở perk | Profession unlock, beast summon, tooltip | OWNER_APPROVED | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:28 |
| REC-09 | File02 §radial R/Alt; Decision TBD-02-04 đã owner-approved HoldG | Sửa File02 HoldG, giữ Skill2=R. Stance V chỉ là default tạm có thể rebind, không tự chốt V/X | Input/UI R1B/R3; stance final Phase8 | CORRECTED | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:29 |
| REC-10 | File02 §death co-op observer/không re-entry; File07 arena §an toàn cho teammate revive1lần/3.5s/35%mana/40%HP | Owner duyệt phân biệt DOWNED→revive tại chỗ và DEAD→observer/no-reentry. Tài liệu hiện gọi cả hai là chết nên theo OAD-R1A-05, các policy phụ được theo dõi riêng | Arena states/death penalties/reward eligibility R1B/R8 | OWNER_APPROVED | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:30 |
| REC-11 | File10 §2.4 seed table ghi PASS; không tìm thấy runner/raw dataset qua inventory tên file và evidence hiện có | Hạ bảng thành UNVERIFIED, giữ số lịch sử truy vết. Không chứng nhận coverage10.8%. Thêm cảnh báo finite-sample/hash | R8 cần runner, revision, seed, sample definition, raw coverage; owner chốt mục tiêu đo | EVIDENCE_PENDING | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:31 |
| REC-12 | Index §roadmap Phase2 passive/3 mana; Validation Report §phase matrix đặt mana ởPhase5 | Index §roadmap là implementation reference; matrix cũ được bao phủ bởi notice reconciliation. Bảng mapping bên dưới có hiệu lực cho kế hoạch remake | R1B viết lại matrix phụ thuộc, không coi lịch sử Phase report là gate thực thi | RESOLVED_CONTRACT | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:32 |
| REC-13 | Hai school registries; code magic Water/Ice TypeD; File03 §2 và IMP-004 TypeC | Thiết kế khóa A4/B4/C6/D3 được giữ; code sửa R2, không phải thay spec | Mọi import registry, passive/unlock/UI phải chuyển cùng module | RESOLVED_CONTRACT | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:33 |
| REC-14 | JSON target_type phân bố36/21/4/3/3/1, không diễn tả rõ behavior | R1B tách selection, execution, shape, timeline, presentation; R4 migrate5 mẫu | Definition schema/loader/handler/UI/VFX | R1B | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:34 |
| REC-15 | Canonical data Ultimate dùng SKYFALL chung; File03 mô tả nhiều cast archetype | Theo từng skill File03 là baseline; chưa có quyết định supersedes để thống nhất SKYFALL. Lập mapping17 skill ở R1B | Không rewrite hàng loạt JSON R1A; R4/R6 từng đợt | RESOLVED_CONTRACT | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:35 |
| REC-16 | FireSpark JSON SELF, INSTANT, cast_ticks4; File03 example ORIENTED_BOX | Shape theo spec; INSTANT vs4tick phải định nghĩa cast-time và presentation riêng | R1B schema invariants; R4 server hit-volume tests | R1B | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:36 |
| REC-17 | Spec networking5 trường; actual phase/entity/instance bổ sung | R1B versioned contract: castId server sinh, event sequence, world/session, limits | Architecture+Decision+schema+network tests cùng đợt | R1B | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:37 |
| REC-18 | instanceId source UUID/projectile UUID/0 | Không dùng player UUID như castId; eventId và projectileId khác castId | Duplicate/cancel/late event/zone lifetime; R2/R4 | R1B | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:38 |
| REC-19 | PerformanceBaseline36/49/49/49/48; latestlog19/4/4/4/13 | Log cuối R0 snapshot xác nhận dãy sau. Sửa baseline bằng run label hồi tố; dãy trước historical-unlinked | Không gọi benchmark, không xóa log; gắn hash manifest R0 | CORRECTED | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:39 |
| REC-20 | Universal execute dash teleport/AoE đích; wall/needle chưa handler riêng | R4 yêu cầu movement/collision/placement/projectile thật, event stream từ kết quả server | 5-skill behavior fixtures và hai-client test | TRACKED R4 | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:40 |
| REC-21 | Decision TBD01..03 có defaults | 0.001 innate5; awakening_costs JSON optionA; burden[1,1.5,2,2.5,3]. Đây là STARTING_VALUE, không FINAL | Config ranges/sum probabilities; economy finalPhase6, balancePhase3/8 | RESOLVED_CONTRACT | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:41 |
| REC-22 | File kế hoạch ghi đã nhận bỏ save support; chưa có user approval | Owner duyệt fresh-world development; giữ save cũ như fixtures. Chính sách phát hành/migration cần owner | Persistence schema, alias và protocol là quyết định riêng | OWNER_APPROVED | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:42 |
| REC-23 | UNIT_TESTED bị gộp STATIC/BUILD trong draft | Giữ trục design, implementation, evidence độc lập; mỗi check NotRun/Pass/Fail/Blocked | R1B chuẩn metadata; build pass không kéo theo unit/runtime pass | RESOLVED_CONTRACT | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:43 |
| REC-24 | Asset toolingMIT, modAllRightsReserved, per-file unknown | Giữ UNVERIFIED asset manifest; không suy quyền từ thư mục hoặc mod metadata | R6–R9 chỉ release asset xác định quyền | TRACKED RELEASE_GATE | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:44 |
| REC-25 | VisualQaRunner trong client production source | R2/R5 harness; R9 artifact gate đảm bảo không chứa activation preview không chủ đích | Dev source/package config và inspection packaged jar | TRACKED R2/R9 | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:45 |
| REC-26 | Loader catch từng JSON lỗi rồi publish partial | R1B fail-atomic snapshot + report invalid/duplicate IDs; policy giữ snapshot trước | R2 reload negative tests, authoritative snapshot | R1B | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:46 |
| REC-27 | Fatal injectionHEAD kiểm tra health<=raw amount | Cần đúng final-damage stage với armor/absorption/totem; không xác nhận chỉ từ pure resolver | R2 integration/GameTest; không sửa mixin R1A | TRACKED R2 | KEEP_EXISTING_OWNER_DECISIONS; see OAD links; no reopening | docs/remake/R1A_RECONCILIATION.md:47 |

## Central project problem register — 2026-12-16

This section extends this existing register to architecture, evidence, production and art. It is the single problem register for the current audit; DOC/REC entries above remain authoritative for their conflicts. No production fixes are performed here. Severity describes impact, not an instruction to implement later phases now. No new P0 data-loss incident has been confirmed; untested respawn crash remains a high-impact validation gap (SYS-01).

### SYS-01 — P1 — 19/19 không thuộc HEAD cuối

- System: Evidence / recovery.
- Evidence: `docs/remake/reaudit-evidence/transactions/onboarding_20261216_a/matrix-summary.json:2; src/main/java/com/arcanaworld/runtime/ArcanaRuntime.java JOIN callback`.
- Cause / confidence: CONFIRMED: matrix frozen550eb04; c3aaa28 đổi arrival/lifecycle sau đó. Chưa có bằng chứng lỗi dữ liệu mới.
- Affected scope / IDs: onboarding loan/reward/respawn.
- Proposed remediation: Lập impact map theo diff; chạy lại case bị ảnh hưởng, có login thật sau recovery và crash quanh respawn.
- Dependency: Đóng băng revision; world disposable.
- Stage: R3 reliability trước full acceptance.
- Acceptance: Source/artifact hash trùng revision cuối; inventory/ledger đúng sau replay và arrival.
- Owner decision: Không; kiểm thử kỹ thuật.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-02 — P1 — Governance validation không chạy hết

- System: Audit tooling.
- Evidence: `docs/remake/scripts/validate_governance.py:35; src/main/java/com/arcanaworld/entity/CausticSpiderEntity.java byte4406`.
- Cause / confidence: CONFIRMED: UnicodeDecodeError byte0xA7. Không được dùng exit code của lệnh sau để gọi toàn batch PASS.
- Affected scope / IDs: toàn bộ validation/manifest generation.
- Proposed remediation: Sau duyệt kế hoạch, chuẩn hóa encoding file có kiểm tra diff giữ nguyên hành vi; mỗi command giữ exit code riêng.
- Dependency: Không đổi protected file.
- Stage: Trước checkpoint nghiệm thu mới.
- Acceptance: Strict UTF-8 đọc tất cả Java; governance chạy hết và trả0; source behavior không đổi.
- Owner decision: Không.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-03 — P1 — Matrix không phản ánh implementation

- System: Tracking.
- Evidence: `docs/remake/scripts/audit_remake.py:66,178,192; docs/remake/reaudit-evidence/content-completion.csv`.
- Cause / confidence: CONFIRMED: mọi active skill mặc định UNMAPPED; không override gameplay Spark; generator hiện còn vướng encoding.
- Affected scope / IDs: fire_spark_slash, arcana_spear, caustic_spider, arcana_npc và child IDs.
- Proposed remediation: Dùng state override có source/evidence/revision cho từng ID, giữ status chưa nghiệm thu; thêm check drift registry→matrix.
- Dependency: SYS-02.
- Stage: Audit / documentation.
- Acceptance: Matrix giữ đủ catalog; Spark IMPLEMENTED_PARTIAL,67 UNMAPPED; technical child không tăng số catalog mob/item.
- Owner decision: Không.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-04 — P1 — 8 accepted cast và8 release nhưng4 key pulses

- System: Input / evidence.
- Evidence: `docs/remake/reaudit-evidence/project_audit_20261216/composite_client/playable-validation.json; src/interfacevalidation/java/com/arcanaworld/validation/FirstPlayableClientValidation.java:63; src/client/java/com/arcanaworld/client/mixin/MinecraftClientInputMixin.java:16`.
- Cause / confidence: UNVERIFIED CAUSE: mixin cũ là no-op, không chứng minh duplicate legacy. Diagnostic counts chưa correlate request/cast IDs.
- Affected scope / IDs: cast input, test conclusions.
- Proposed remediation: Trace input→requestId→castId→eventId; phân biệt input ngoài harness, duplicate observer và duplicate execution. Chỉ sửa khi tái hiện.
- Dependency: Một bounded diagnostic run sau audit.
- Stage: R3 reliability.
- Acceptance: Mỗi accepted request giải thích được nguồn input, đúng một spend/release; ghi cả rejected requests.
- Owner decision: Không.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-05 — P1 — Contract sáu trục chưa nối vào execution registry

- System: Skill architecture.
- Evidence: `src/main/java/com/arcanaworld/data/ContentCatalog.java:12; src/main/java/com/arcanaworld/magic/SkillContract.java:29; src/main/java/com/arcanaworld/magic/CastService.java:65`.
- Cause / confidence: CONFIRMED: Skill.contract trả legacyAudit UNMAPPED; register handler chưa requireExecutable. Đây là extension gap, không phải68skill đã sai gameplay.
- Affected scope / IDs: 68skills, đặc biệt5R4.
- Proposed remediation: Khi mở R4, map đúng5 contract canonical, validate khi đăng ký; giữ67 unmapped đến đúng giai đoạn; không rewrite protectedJSON hàng loạt.
- Dependency: Spec mapping per-ID.
- Stage: R4 trước cơ chế thứ2.
- Acceptance: 5 contract có selection/geometry/timeline/handler thật, unsupported fail rõ; reload không xuất catalog nửa hợp lệ.
- Owner decision: Chỉ nếu phát hiện design conflict mới.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-06 — P1 — API hit chỉ dùng release đồng bộ

- System: Cast events.
- Evidence: `src/main/java/com/arcanaworld/magic/CastService.java:51,98,105`.
- Cause / confidence: CONFIRMED: confirmedVisualHit tìm RELEASE còn trong queue; sau drain sẽ throw; sequence START0/RELEASE1/END2, chưa API impact bất đồng bộ.
- Affected scope / IDs: Water needle/Meteor/zone/channel tương lai.
- Proposed remediation: Mở event emitter theo cast với sequence monotonic, unique IMPACT; giữ resource owner đến terminal. Không thêm cơ chế tương lai trong R3.
- Dependency: SYS-05; R4 authorization.
- Stage: R4.
- Acceptance: Sequential hit sau drain/reload/disconnect đúng ownership, dedup và terminal; không replay damage.
- Owner decision: Không, giữ scopeR4.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-07 — P1 — Lightning discharge chưa giữ attacker

- System: Damage attribution.
- Evidence: `src/main/java/com/arcanaworld/magic/PassiveService.java:74; src/main/java/com/arcanaworld/player/RegistrationService.java:85`.
- Cause / confidence: CONFIRMED static: lightningBolt() không truyền caster; Burn đã sửa attacker. Reward consequence cho Lightning chưa runtime-test, chưa bật trongR3.
- Affected scope / IDs: lightning_voltage_reservoir; future kill credit/PvP.
- Proposed remediation: Định nghĩa damage provenance xuyên direct/projectile/DoT; test damage type và owner cùng lúc; không thêm summon/Poison sớm.
- Dependency: Damage-source contract.
- Stage: Trước mở rộng passiveR6; review frameworkR2.
- Acceptance: Discharge giữ đúng nguồn và mitigation; đúng killer/owner, không tăng charge hồi quy.
- Owner decision: Không.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-08 — P1 — Journal đồng bộ chụp toàn mod state

- System: Persistence throughput.
- Evidence: `src/main/java/com/arcanaworld/transaction/PlayerInventoryTransaction.java:23; src/main/java/com/arcanaworld/transaction/TransactionJournal.java:86; docs/remake/PERSISTENCE_AND_RECOVERY_SPEC.md Current validation`.
- Cause / confidence: CONFIRMED architecture; historical samples43.855ms mean/63.144max và các run khác cao hơn; chưa có causalCPU/IO profile đủ.
- Affected scope / IDs: Phoenix/onboarding; future machine/economy/crafting.
- Proposed remediation: Giữ tính đúng hiện tại; đo byte/state-size, serialization/fsync/tick; thiết kế participant/granularity/backpressure trước consumer tần suất cao. Không đổi async tùy tiện.
- Dependency: Thực workload và adapter boundaries.
- Stage: R2 limitation; R7 adoption gate.
- Acceptance: mean/p95/p99/max đủ mẫu; không nhân đôi/mất dữ liệu dưới backpressure; không dùng20player giả.
- Owner decision: Không cho profiling; architecture proposal cần review.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-09 — P1 — Owner decision vẫn còn prose trái trong spec

- System: Document authority.
- Evidence: `docs/integrated_rework/11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md:905; DESIGN_DECISION_LOG OAD-R1A dual-beast Lv100`.
- Cause / confidence: CONFIRMED: câu Song Thú Lv71+ còn trong nội dung, dù precedence note nói Lv100.
- Affected scope / IDs: stalker_t3_dual_spirit_beast.
- Proposed remediation: Đồng bộ dòng hoạt động và mirror theo quyết định đã có, giữ lịch sử gắn DEPRECATED; không hỏi lại Lv100.
- Dependency: Mirror check.
- Stage: Trước R8; documentation next batch.
- Acceptance: Không còn active unlock71+; historical tier71+ không bị xóa nhầm.
- Owner decision: Không; đã duyệt.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-10 — P2 — Chuỗi cứu mạng4bước còn trong summary

- System: Document terminology.
- Evidence: `docs/integrated_rework/00_MASTER_INDEX.md:103; docs/integrated_rework/11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md:1247`.
- Cause / confidence: CONFIRMED ambiguous label: có thể đếm Death như bước4, nhưng dễ bị hiểu thành4nguồn cũ. Không có quyết định cân bằng mới.
- Affected scope / IDs: fatal chain documentation.
- Proposed remediation: Dùng rõ3nguồn Light→Phoenix→Totem→Death, LastStand là shield; giữ lịch sử được đánh dấu.
- Dependency: OAD-R2-02.
- Stage: Documentation.
- Acceptance: Không summary mơ hồ dẫn phục hồi LastStand fatal.
- Owner decision: Không.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-11 — P2 — Mặc định vẫn khởi động legacy

- System: Profile / distribution.
- Evidence: `src/main/java/com/arcanaworld/runtime/ArcanaRuntime.java:38; build.gradle:31; README.md:14`.
- Cause / confidence: CONFIRMED intentional profile boundary; README stale0handler. Không có bằng chứng cả hai entrypoint cùng chạy trong remake.
- Affected scope / IDs: dev launch/release artifact.
- Proposed remediation: Ghi rõ profile cho từng evidence/package; packaged fresh-world smoke trước R9; không xóa legacy trong audit.
- Dependency: Release packaging plan.
- Stage: Documentation now / R9.
- Acceptance: Người thử biết profile; artifact thực thi đúng intended runtime; QA source không lọt release.
- Owner decision: Quyết định chuyển default khi release, chưa cần ngay.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-12 — P1 — Công thức có nhưng modifier consumer chưa nối đủ

- System: Progression/mana extension.
- Evidence: `src/main/java/com/arcanaworld/magic/CastService.java:79; src/main/java/com/arcanaworld/player/PlayerStateStore.java:35; docs/integrated_rework/02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md §3/4`.
- Cause / confidence: CONFIRMED cost reductions=0,regen bonus=0; mastery field không phải progression engine hoàn chỉnh. R3 realm1 là phạm vi duyệt.
- Affected scope / IDs: mastery/equipment/infra/profession/mana.
- Proposed remediation: Nối source contributions và cap tại một writer khi consumer đến phase; data provenance cho damage/cost/UI; không tạo defaultTBD.
- Dependency: R6/R7 actual equipment/progression.
- Stage: R6/R7.
- Acceptance: Mastery/gear/buff dùng đúng trường, không doublecap/stack; UI khớpserver.
- Owner decision: Chỉ TBD chưa khóa.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-13 — P1 — Bốn sample đang nằm chung switch/service

- System: Passive extension.
- Evidence: `src/main/java/com/arcanaworld/magic/PassiveService.java; src/main/java/com/arcanaworld/player/PlayerStateStore.java:94`.
- Cause / confidence: CONFIRMED: Fire/Gravity/Ice/Lightning riêng; generic otherD capacity3 không phải toàn bộ chrono/chaos design.
- Affected scope / IDs: 17passives.
- Proposed remediation: Giữ lifecycle/state writer; thêm strategy theoID khi batch mở, cấm dùng generic sample làm effect cuối.
- Dependency: R6 per-ID contracts.
- Stage: R6.
- Acceptance: 17 effect/lifecycle/interaction tests riêng; samples không được gán full acceptance.
- Owner decision: Không.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-14 — P2 — Registered status không đồng nghĩa hành vi đầy đủ

- System: Status effect framework.
- Evidence: `src/main/java/com/arcanaworld/registry/ArcanaStatusEffects.java:36; src/main/java/com/arcanaworld/entity/CausticAcidProjectile.java:26`.
- Cause / confidence: CONFIRMED: nhiều SimpleArcanaEffect chỉ marker; acid có modifiers; Burn doPassiveService xử lý.
- Affected scope / IDs: 11statuses/reactions.
- Proposed remediation: Lập owner/apply/tick/expiry/stack/damage-source contract theo status; không đăng ký lại hay nối legacy engine.
- Dependency: R4/R6 mechanics.
- Stage: R4/R6.
- Acceptance: Mỗi status có consumer/test; duplicate tick không doubleDoT; không claimPoison/summon đã có.
- Owner decision: Nếu rule chưa định nghĩa.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-15 — P2 — Spark sweep sai mặt phẳng

- System: R3 art.
- Evidence: `src/main/java/com/arcanaworld/vfx/SlashSweepGeometry.java; src/client/java/com/arcanaworld/client/vfx/SpellVisualClient.java; composite_client/spark_slash_first_middle.png`.
- Cause / confidence: CONFIRMED image + geometry: lateral/vertical plane, contrary desired horizontalXZ. Không phải thiếuparticle.
- Affected scope / IDs: fire_spark_slash.
- Proposed remediation: Giữ nguyên trong audit; sau review sửa orientation/origin/animation một vòng bounded, không tăngdamage/range.
- Dependency: Audit plan review.
- Stage: R3 art gate.
- Acceptance: First+F5 cùngrevision rõhorizontal weapon-linked sweep; Ownerreview; no billboarding/gameplaychange.
- Owner decision: Owner art verdict; không cần balance mới.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-16 — P2 — Concept đến sau asset pass đầu

- System: Art process.
- Evidence: `art_source/concepts/first_playable_design_brief.md:3; scripts/assets/build_first_playable_assets.py:126; docs/remake/ASSET_QUALITY_REVIEW.md Defect classification`.
- Cause / confidence: CONFIRMED chronology từ brief; generator vật liệu/bones kỹ thuật không đo silhouette/weight. Không kết luận công cụ không đủ khả năng.
- Affected scope / IDs: mọi nhómasset.
- Proposed remediation: Brief theoID→silhouette/material→editable source→technical→in-game→Owner art; fail rõ trước mass generation.
- Dependency: Per-ID acceptance card.
- Stage: R3–R9.
- Acceptance: Không tự ART_ACCEPTED từ file/build; mỗi review có lỗi/ảnh/góc/chuyển động/revision.
- Owner decision: Duyệt mỹ thuật, không mặc định Owner dựng.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-17 — P2 — Vũ khí/spider/NPC/GUI chưa art accepted

- System: R3 asset review.
- Evidence: `docs/remake/ASSET_QUALITY_REVIEW.md; art_source/concepts/first_playable_design_brief.md; gui-evidence/interface_refined`.
- Cause / confidence: CONFIRMED pending/rejected review; chưa kiểm tra đủmọigóc/motion trên finalrevision.
- Affected scope / IDs: arcana_spear,caustic_spider,arcana_npc,raw_verdant,caustic_mushroom_extract,GUI/HUD.
- Proposed remediation: Bảng kỹ thuật và mỹ thuật từngID; tốiđa2vòng có mục tiêu đề xuất, sau đó pending/handoff cóbằngchứng.
- Dependency: Owner plan review.
- Stage: R3 review / later batch.
- Acceptance: Không asset rough được gánrelease; hitbox giữ nguyên; source/UV/rig và actualcaptures đủ.
- Owner decision: Owner final art.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-18 — P2 — Định dạng hợp lệ chưa chứng minh chuyển động/âm thanh tốt

- System: Animation/audio.
- Evidence: `src/client/java/com/arcanaworld/client/render/AuthoredCreatureModel.java:62; art_source/audio/spark_slash.wav; scripts/assets/validate_authored_assets.py`.
- Cause / confidence: CONFIRMED animation là rotation-key interpolation; chưa đủ evidence clip/contact/weight/audio audition. Không mặc định hỗ trợ skeletal format ngoài customJSON.
- Affected scope / IDs: spider/NPC/cast/audio, futureboss/beast.
- Proposed remediation: Chỉ bổ sung channel cần cho asset cụthể; kiểm clip idle/walk/attack/hurt/death và spatialaudio trongclient; không đổi systemvolume.
- Dependency: Native capture; modelrequirements.
- Stage: R3/R5/R8.
- Acceptance: Không footslide/clipping sai mục tiêu; audio sync/attenuation/mix đã nghe thật.
- Owner decision: Owner review khi candidate đủ.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-19 — P1 — Wire hiện phục vụ loop, chưa đủ future persistent effects

- System: Network scaling.
- Evidence: `src/main/java/com/arcanaworld/network/RuntimeMessage.java:10; src/main/java/com/arcanaworld/runtime/ArcanaRuntime.java event transport; docs/remake/NETWORK_PROTOCOL_SPEC.md`.
- Cause / confidence: CONFIRMED 2048char JSON; events gửi mọi readyplayer cùngdimension; chưa joinsnapshot persistent effects. Không tự tăngpacketlimit.
- Affected scope / IDs: R4 effects/R8 encounters.
- Proposed remediation: Typed boundedshape/event metadata theo contract; tracking relevance; testlatejoin/lease/privacy trước reuse; giữ IDs.
- Dependency: SYS-06; actual2clients.
- Stage: R4/R5.
- Acceptance: Packet bounds measured; observer sees valideffects only; stalelease/orderreject; ownerstateprivate.
- Owner decision: Không nếu contract giữ; wireversion proposal nếu thay.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-20 — P1 — Dedicated hai client chưa kiểm

- System: Environment gate.
- Evidence: `docs/remake/R2_OPEN_GATES.md; run-runtime-server/eula.txt`.
- Cause / confidence: OWNER_DEFERRED: EULA chưa chấp nhận. Một integratedclient không thay cho2clients.
- Affected scope / IDs: R2/R3 network acceptance.
- Proposed remediation: Giữ cấuhìnhdevA/B; Owner tựEULA khi muốn, rồi chạy exactrunbook; không yêu cầu Premium.
- Dependency: Owner EULA/environment.
- Stage: R2 full gate retained.
- Acceptance: Actualdedicated+2developmentclients handshake/reconnect/reload/privacy/recovery cólogs.
- Owner decision: Có: EULA doOwner, hiện đãdefer.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-21 — P2 — Một vòng chơi không phải toàn catalog

- System: Full content coverage.
- Evidence: `docs/remake/REMAKE_ROADMAP.md Dependencies; docs/remake/reaudit-evidence/content-completion.csv`.
- Cause / confidence: CONFIRMED:67skills unmapped,37infusions chưaliveeffects; full216acquisition chưacó. Không phải missingR3blocker.
- Affected scope / IDs: R6/R7/R8 allIDs.
- Proposed remediation: Batch exactID giữtoànbộcatalog; mỗiID design/data/gameplay/asset/integration/test/art/playerexperience.
- Dependency: 5mechanics gate rồi content batches.
- Stage: R6–R9.
- Acceptance: Không catalog omissions; allrequiredID accepted cuốiR9; không cộngtrùngsubtypes.
- Owner decision: Không cắt scope.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-22 — P2 — Recipe/quest/NPC/arena một sốID/rule chưa khóa

- System: Design completeness.
- Evidence: `docs/remake/REMAKE_DOCUMENT_CONFLICT_REGISTER.md DOC-22/23/25; docs/remake/TECHNICAL_CONTRACT.md TC-06`.
- Cause / confidence: CONFIRMED open design gates, không tự sáng tạo để đủ tổng.
- Affected scope / IDs: recipes/professions/arena/beasts/chaosarmor.
- Proposed remediation: Trình decisions đúngphase; giữ SPEC references tách registryIDs; không mởlại decisionsđãduyệt.
- Dependency: Domain SSOT review.
- Stage: R6/R7/R8.
- Acceptance: Mỗifeature cóschema/formula/edgecases/ID đượcchấpnhận trướccode.
- Owner decision: Có khi tớifeature.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-23 — P2 — Candidate tồn tại chưa chứng minh phù hợp/quyền dùng

- System: Asset reuse rights.
- Evidence: `docs/remake/OWNER_BLOCKBENCH_TASKS.md; docs/remake/REMAKE_ASSET_MASTER_MANIFEST.md; R0 provenance`.
- Cause / confidence: CONFIRMED unverified legacy candidates; MITtooling không cấpquyềnmodel/texture.
- Affected scope / IDs: archive/staging assets; finalrelease.
- Proposed remediation: Review source/license/geometry/UV/rig/identity từngfile trướcreuse; AI sảnxuất nếu khôngfit; không chuyểnallOwner.
- Dependency: R0 rightsrecords.
- Stage: Trước dùngasset / R9 release.
- Acceptance: Mọiassetrelease cóprovenance và rights; mappings khôngdựa tênfile.
- Owner decision: Chỉ quyềnnguồn thiếu/arthandoff cóbằngchứng.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-24 — P2 — Báo cáo lịch sử và hiện hành xen kẽ

- System: Evidence workflow.
- Evidence: `docs/remake/TECHNICAL_CONTRACT.md Current acceptance evidence boundaries; docs/remake/ONBOARDING_SPEC.md Next durability verification scope; docs/remake/ASSET_QUALITY_REVIEW.md Rollback`.
- Cause / confidence: CONFIRMED có noR3/zero-handler/uncommitted/planned rồi amendment phía dưới. Precedence giải quyết nhưng ngườiđọc dễ lấy nhầm.
- Affected scope / IDs: toàn bộgovernance.
- Proposed remediation: Currentstatus ngắn đầu tài liệu + lịch sử córevision; generatorkhông ghiđè findings mới; một centralregister.
- Dependency: SYS-03.
- Stage: Documentation nextbatch.
- Acceptance: Tra HEAD/testrevision/gate trong1entrypoint; không phủnhận historicalnegativeevidence.
- Owner decision: Không.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-25 — P1 — Coverage mục tiêu chưa có chứng cứ

- System: Worldgen evidence.
- Evidence: `docs/integrated_rework/10_BIOMES_CATALOG.md:68,70,84,98`.
- Cause / confidence: CONFIRMED docs claim luôn<=12% nhưng finitehashgate không tự chứngminh; bảngseed UNVERIFIED.
- Affected scope / IDs: 8Overworld/arena biome; ore/worldgen.
- Proposed remediation: Giữ bounds/mục tiêu và run definition; actualseed sweep tạiR8, không dùngtỷlệprobability thaymeasurement.
- Dependency: Actualworldgencontent.
- Stage: R8/R9.
- Acceptance: Seeds/revision/rawdataset và boundarydefinition; report FAIL nếu vượt; không bịaPASS.
- Owner decision: Nếu cần thay target sau đo.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-26 — P1 — Receipt retention/recovery scan tăng theo sốtransaction

- System: Storage operations.
- Evidence: `src/main/java/com/arcanaworld/transaction/TransactionJournal.java:100; docs/remake/PERSISTENCE_AND_RECOVERY_SPEC.md journal retention`.
- Cause / confidence: CONFIRMED lists and parses everyjson including completed receipts; chưa policycompaction tựđộng. Impactlatency theo dữliệu lớn chưađo.
- Affected scope / IDs: futureeconomy/machines/worldlongevity.
- Proposed remediation: Đo restore-time/diskgrowth; retention/compaction proposal preservingdedup/audit trướcconsumerfrequent; không xóa records hiệncó.
- Dependency: SYS-08.
- Stage: R7/R9.
- Acceptance: Recovery bounded theo yêu cầu vận hành và vẫnidempotent; compaction crash-tested.
- Owner decision: Review retentionpolicy trướcdelete.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-27 — P2 — Tutorial eligibility không thay full-world entity contract

- System: Entity extensibility.
- Evidence: `src/main/java/com/arcanaworld/entity/CausticSpiderEntity.java:110; src/main/java/com/arcanaworld/player/RegistrationService.java:85; docs/integrated_rework/08_ENTITIES_MOBS_AND_BEAST_TAMING.md §3.1`.
- Cause / confidence: CONFIRMED current targetfilter ServerPlayerEntity; summons/nonplayerattribution chưaimplemented. Không gán lỗi cho hệsummon chưa mở.
- Affected scope / IDs: caustic_spider/naturalmobs/beasts.
- Proposed remediation: R3 testownedtraining; R8 kiểm naturalspawn, allies/neutral/aggro/loot và fullentityrules, reuse components khôngduplicateentityID.
- Dependency: R8 summon/worldcontent.
- Stage: R3 scoped / R8 full.
- Acceptance: Trainingantifarm khôngrò sangnatural; entitybehavior đúngcanonical với targets thực.
- Owner decision: Nếu targetrule mâu thuẫn.
- Status: OPEN_AUDIT; implementation paused pending review.

### SYS-28 — P2 — Composition root đang gom nhiều trách nhiệm

- System: Architecture composition.
- Evidence: `src/main/java/com/arcanaworld/runtime/ArcanaRuntime.java; src/main/java/com/arcanaworld/player/PlayerStateStore.java`.
- Cause / confidence: CONFIRMED root chứaregistration/wire/rescue/tick/lifecycle,store chứaprogression/mana/infusion/receipts. Chưa bằngchứng cầnrewrite.
- Affected scope / IDs: extensionR4–R8.
- Proposed remediation: Giữonewriter; tách transport/eventserializer và domainpolicy tại consumer mới, không tạo manager song song/emptyframework.
- Dependency: Actualnewconsumer.
- Stage: R4–R8.
- Acceptance: Mỗi mutation cóowner; callbacks khởi tạo1lần; không copy logiclegacy.
- Owner decision: Không.
- Status: OPEN_AUDIT; implementation paused pending review.

## Current follow-up evidence - 2026-12-16

- OAD-AUDIT-01 supersedes implementation-paused status for authorized R2/R3 work; future-phase findings remain deferred.
- SYS-02: encoding repaired only in a comment (invalid byte at offset4406 replaced by UTF-8 section sign). Scoped governance completed with zero errors, 16 matching mirrors and 1625 unchanged protected files before subsequent document synchronization. Revalidate at the final checkpoint.
- SYS-03 correction: ContentStatus overrides already exist and are applied by audit_remake.py. Withdraw the no-Spark-override claim above. Stale generated output, blocked refresh and obsolete asset/test references explain the observed drift. Four ribbon frame paths and per-ID scoped evidence replace obsolete references; regenerated output retains catalog denominators. Registry-to-matrix regression still needs verification.
- SYS-04: instrumented owner-only request/result correlation and optional real-client diagnostic trace; cause remains unverified until the new client run. No gameplay fix claimed.


## Original-source reconciliation observations - 2026-12-16

These observations supplement existing conflicts; cross-reference existing owner resolutions before creating a new decision gate. Full corpus review remains IN_PROGRESS.

| Source and section | Conflicting values / references | Authority and impact | Resolution / Owner status |
|---|---|---|---|
| File05 section4.2 Phoenix vs OAD-R2-01/02 | Old LastStand rescue stage; eligible slots still pending | Explicit Owner decisions supersede row; affects rescue integration | Corrected both mirrors; no new approval needed |
| File05 item076 vs File08 section5.4 | Phylactery50%HP/15s vs spirit6s | File08 entity/equipment behavior SSOT, File05 item identity; inspect existing decision trail | Pending full authority reconciliation; do not implement guessed blend |
| File05 items081/084 vs File08 section5.4 | Horn4damage/ICD4s vs3.5; fangPoison1/s3s+heal-15% vsarmor-10% | Shared item/entity effect contract must be made explicit | Pending reconciliation; no new Owner approval requested yet |
| File07 section4.3 vs File05 full catalog | blueprint_mana_pylon, blueprint_tier5_weapons, sound_dampening_fiber absent from216IDs; multiple obsolete ordinal numbers | RegistryID beats ordinal; cannot cut designed references simply to match count | Preserve sources; trace original catalogs before changing membership |
| File09 section2.2 | floor(50+15L+1.2L^2) atL99=13296, example13298 | Formula vs illustrative number; progression consumer is future scope | Resolved arithmetic only: L99=13296; sums L1..29=18229, L1..69=173921, L1..99=473180. Both mirrors synchronized; formula and STARTING_VALUE unchanged; playtime estimate remains unmeasured |
| File09 section5.3 | Buyback35%-50% rule vs20/60 and30/90 examples (33.33%) | Economy safety and exact prices may conflict | Keep unresolved until domain/decision review; no hidden price default |
| File10 section4.2 | primeval terrainY[-20,45] vs worldgen[-20,40]; deepslate terrain[-60,-10] vs worldgen[-60,-15] | Distinguish terrain shape from biome sampling bounds before calling contradiction | Semantic clarification pending; do not equate terrain and placement automatically |

### Archived sources: historical differences are not new Owner decisions

- `docs/vfx/VFX_DDP_CAST_CORRELATION.md` and the Phase2.1 reports: universal cast token absent in the historical payload. Current TC-04/07 define remake cast/session/event identity. Resolution: preserve historical failure/evidence; apply current contract only to remake consumers. No new protocol or gameplay approval required for this classification.
- `docs/archive_old_docs/skills/ASSET_MANIFEST*.docx`: old task-level no-asset instruction and64x64 proposed icons. Resolution: historical reference, superseded for current production by explicit Owner asset/UI decisions; do not execute archived instructions as current requests.
- Archived balance/interaction/school DOCX: T1-T6 progression,24skills/school, Heat/Flow/Density, target caps up to64 and2.25 area scale differ from current17schools/68skills/global caps. Resolution: historical design, not a mandate to restore legacy handlers or add its IDs to the current catalog. Preserve visual references and provenance; no scope cut inferred.
- Archived `water.md.docx` skill24 and `earth.md.docx` skill24 show `(6 + resource*0.24)*3` alongside a stated maximum30hearts at resource100; the formula gives90. Resolution: record historical arithmetic inconsistency; neither number becomes a current skill parameter. No Owner probability question while full-source tracing remains pending.


### Implementation-plan source reconciliation - 2026-12-17

| Source / section | Difference and impact | Authority / handling | Approval status |
|---|---|---|---|
| implementation_plan/02 sections2.4,3.2,5; 06 sections1.2-1.3,5 | Historical Python ban, mandatory64px icons, dog-to-panther/wolf model mappings and archive moves | Later explicit Owner decisions permit script-authored production assets, require16px UI icons and per-ID art review. Candidate reuse is not ART_ACCEPTED. Preserve originals; do not rename protected assets or execute old migration instructions. | No new approval required to classify as superseded proposal; no asset changes made |
| implementation_plan/07 sections2.3,3.1,6.2,8.1 | Mandatory8layers for every skill; world-time cooldown; fixed110degree Spark sweep; proposed reuse of serpent for Blood | Current functional contracts and Owner horizontal world-space slash direction govern remake consumers. Eight-layer composition and110degrees are historical presentation proposals, not new damage geometry. Blood model reuse explicitly awaited approval in source. | Blood reuse remains unapproved; no new manager or gameplay values selected |
| implementation_plan/06 sections2.3,4.1 | Claims75 missing items but groups overlap existing122 and six machines under a five-item heading; claims7ores+5deepslate while table actually lists four additional deepslate variants | Historical aggregate arithmetic is not catalog membership authority. Use unique registry IDs in current manifest; do not add or remove IDs to force totals. | Recorded; current manifests still require full review |
| implementation_plan/05 Phase2 (read portion) | LastStand in fatal rescue chain, Phoenix25percent/ordinal093, schema220 and world-time cooldown | Superseded by Owner OAD-R2-01/02 and current persistence/player contracts: defensive LastStand; Light->Phoenix->Totem->Death; Phoenix30percent; logical clock. Keep historical body for provenance. | Existing decisions; not reopened |
| audit phase_a1/phase_a2 Owner registers and implementation_plan/05 Phase3 | BossCC100/50 then10s vs100/50/25 then8s; historical roadmap itself mixes8s immunity and10s Unstoppable | Old audit explicitly left DecisionB pending. Do not silently choose one because a later implementation plan repeats it. Cross-reference existing domain conflict before implementation. | Unresolved source conflict; no question until source review completes |

These classifications do not complete the full-corpus audit. Asset existence, palette counts and cube counts do not prove art acceptance, provenance/licensing or current runtime quality. No archived deletion instruction was executed.

## Design intake conclusion and grouped questions — 2026-12-17

The finite intake is complete with open questions under OAD-DOC-SCOPE-01. Older instructions to postpone every question until raw runtime/log/art verification finishes are superseded. No approval, implementation or numerical resolution is implied below. Original clauses remain intact; current Owner decisions continue to control their exact scope.

| Key / priority / phase | Sources and conflicting or missing requirement | Authority / impact | Handling and Owner status |
|---|---|---|---|
| DESIGN-AWAKENING / current R3 | File02 section5.1 school-count probabilities; File03 section3.1 current17 schools/four tiers; archived GDD sections13–15 five rarity groups/20 rollable schools | OAD-AWAKENING-01 requires random catalog awakening; no approved mapping of archived weights to current catalog found in canonical docs, all DOCX families, decisions or available history | OWNER_DECISION_REQUIRED: define school-selection distribution/weights. Do not substitute uniform code behavior, infer weights from count probabilities, reroll players or grant Fire by default. This is the immediate product-awakening design gate, not a global R2/R3 blocker |
| DESIGN-SPATIAL-DROP / R8 | File05 spatial_shard row (line465 at intake): MiniBoss25%; File08 Void Stalker drop row (line108):100% | Shared acquisition/loot design; neither file number nor current code resolves whether these are distinct sources | CONFLICT_FOUND; Owner clarification before affected loot production. May be additive sources, so do not delete either or force a shared percentage |
| DESIGN-VAULT-SOURCES / R8 | File07 section3 overview guarantees key/blueprint/mold; detailed section4.3 uses weighted pools. File05 blackbox source floor3 vs File07 detailed guaranteed floor2 | Encounter/reward sources conflict or have different scopes not explicitly reconciled | OPEN_QUESTION; preserve weighted values as weights, not percentages; resolve guarantee scope/floor before affected implementation |
| DESIGN-MACHINE-HEAT / R7 | File06 FSM heatCycles +=1, thresholds20/45; module heat formula1.25/0.625 per batch; Speed+Efficiency lookup16 cycles | Machine counter unit, heat accumulation and cooling interaction undefined across clauses | OWNER_DECISION_REQUIRED at machine batch; no hard-coded blended formula; current R3 independent |
| DESIGN-BOSS-SOURCE / R8 | File05 chaos_sovereign_avatar drop source vs File08 entropy_sovereign canonical boss | No approved identity alias located; baseline history does not prove equivalence | OPEN_QUESTION; no silent alias/rename or13th master mob created |
| DESIGN-BEAST-EQUIPMENT / R8 | File05 items076/081/084 vs File08 section5.4: phylactery50%HP/15s vs spirit6s; horn4 damage/ICD4s vs3.5; fang poison+healing reduction vs armor reduction | Shared behavioral contract remains inconsistent | OWNER_DECISION_REQUIRED before affected content; do not blend values. Whistle24/36 command targeting,128 recall and capsule recall are different operations, not a reopened numeric decision; safety remains existing TBD |
| DESIGN-ECONOMY / R7 | File09 section5.3 buyback35–50% vs20/60 and30/90 examples (33.33%) | Rule and exact-price example conflict; corrected EXP arithmetic is separate | OPEN_QUESTION before price implementation; no inferred price default |
| DESIGN-COMBAT / affected boss/armor batch | Existing register: boss CC100/50 then10s vs100/50/25 then8s; same-tick Chaos armor/LastStand interaction | Prior DecisionB remains unresolved; approved defensive Last Stand and fatal chain are settled | Carry existing questions, no new shield/rescue balance decision or reopening Light→Phoenix→Totem→Death |
| DESIGN-ARENA-BEAST / R8 | Existing TBD-INS-ARENA, ARENA-TIMEOUT/WIPE, ARENA-REWARD, BEAST-RECALL | Arena insurance/reward/timeout and safe recall need their scoped contract | Defer decisions to affected batch; not reasons to re-audit whole corpus or block independent R2/R3 |
| DESIGN-IDENTITY-LOOKUP / documentation, later content | File07 sections4.2–4.3 explicit ranges omit17 identities from generated matrix; File01 section6 names8 lore docs, section4.6 references quest_redemption_supply_delivery; File08 boss child ember_serpent_add; File07 miasma_stalker reference | Matrix is not exhaustive final catalog. Preserve explicit source references; child/planning/reference IDs are not additional master count assertions | OUTDATED_DOCUMENTATION / OPEN_QUESTION only for ambiguous aliases/allocation. Reading ledger records omitted IDs and source; generator expansion and production identity allocation remain bounded future work. Do not cut source content to fit981 rows |

**Phase-deferred checks, not missing design understanding:** actual two-client/EULA testing; revised-source crash matrix; save/network workload profiling; ore data/fortune/silk predicates and natural acquisition; per-ID runtime handlers; per-ID concept/material/UV/rig/animation/audio and Owner art review. Generic child rows can lag existing parent evidence; do not convert them to accepted content automatically. Terrain shape Y bounds and biome sampling bounds are distinct unless the specific implementation contract makes them identical.

Known cross-source resolutions retained: historical taming <=15% proposal is superseded by current matching <25% clauses; old VFX cast/timeline and64px mandatory icon proposals are historical; Owner-approved38 infusions, Phoenix/LastStand, loan/receipt/loot and Hold G are not reopened. Lore/quest detail lacking an exact reward/identity is recorded as undefined, not fabricated.
