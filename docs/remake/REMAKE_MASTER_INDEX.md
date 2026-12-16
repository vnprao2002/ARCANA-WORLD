# Remake master index

Audit base: `remake/r2-foundation` / `6edfb34`; user date2026-12-15, Asia/Bangkok. **Full R2 Acceptance remains open.** That historical audit alone authorized no R3 work. Later explicit Owner decisions OAD-UI-01 and OAD-ONBOARDING-01 authorize conditional first-playable implementation; OAD-ART-01 requires independent art review. No merge/main rewrite, force push, legacy deletion or protected asset/skill JSON overwrite is authorized.

## Authority and document roles

| Source | Role and conflict rule |
|---|---|
| Latest explicit Owner decisions | Authority for their exact subject; OAD-R2-02 supersedes Last Stand in OAD-R1A-06; OAD-R2-03 preserves38 infusions; OAD-R2-04 functional naming |
| `docs/integrated_rework/DESIGN_DECISION_LOG.md` | Traceable Owner decisions; missing implementation evidence is not a design decision |
| `TECHNICAL_CONTRACT.md` and domain specs below | Current remake technical contracts; scoped overrides of legacy schema/protocol/wiring |
| `REMAKE_ROADMAP.md` | Current management/dependency map; original phase scope preserved, no new content cut |
| `docs/integrated_rework/00..11`, Architecture | Domain design authority, subject to explicit Owner/technical overrides; unresolved cross-domain conflicts block the affected feature |
| `docs/00..11`, matching four governance files | Mirrors, not a second authority. Byte/hash/text comparisons in evidence |
| `docs/implementation_plan/**` | Superseded for remake ordering, migration, deletion and acceptance; reference-only for content/asset candidates |
| R0/R1A/R1B/R2 reports; old audit/validation/VFX reports | Historical evidence at the stated revision. Never instructions to restore schema220, consume Last Stand as rescue, delete mirrors, or infer current acceptance |
| Downloaded original roadmap | Preserved byte-for-byte as `REMAKE_PLAN_R0_R9_ORIGINAL.md`; original DRAFT label remains. Decisions in it are proposals unless separately approved |
| Attached review/screenshots | Reference-only analysis/art examples; no asset identity, ownership or runtime acceptance inferred |

When two approved designs genuinely conflict, register both clauses and obtain a decision. Do not rank file numbers to choose gameplay. Domain authority: File05 item IDs;03 skills/passives;04 equipment/infusions;06 functional blocks;07 arena/structures;08 beasts/entities;09 perks;10 biomes;02 mana/death. Registry IDs and display labels are different identities.

## Start points

| Subject | Current document |
|---|---|
| Roadmap and stage acceptance | [REMAKE_ROADMAP.md](REMAKE_ROADMAP.md) |
| Technical contract | [TECHNICAL_CONTRACT.md](TECHNICAL_CONTRACT.md) |
| Player state | [PLAYER_STATE_SPEC.md](PLAYER_STATE_SPEC.md) |
| Persistence/recovery | [PERSISTENCE_AND_RECOVERY_SPEC.md](PERSISTENCE_AND_RECOVERY_SPEC.md) |
| Cast and missing handlers | [SKILL_EXECUTION_SPEC.md](SKILL_EXECUTION_SPEC.md) |
| Protocol/lifecycle | [NETWORK_PROTOCOL_SPEC.md](NETWORK_PROTOCOL_SPEC.md) |
| Naming | [NAMING_AND_PROJECT_STRUCTURE_STANDARD.md](NAMING_AND_PROJECT_STRUCTURE_STANDARD.md) |
| Conflicts | [REMAKE_DOCUMENT_CONFLICT_REGISTER.md](REMAKE_DOCUMENT_CONFLICT_REGISTER.md) |
| Every content ID / independent states | [REMAKE_CONTENT_COMPLETION_MATRIX.md](REMAKE_CONTENT_COMPLETION_MATRIX.md) |
| Asset candidates, missing work and rights | [REMAKE_ASSET_MASTER_MANIFEST.md](REMAKE_ASSET_MASTER_MANIFEST.md) |
| Actual/conditional Owner modeling work | [OWNER_BLOCKBENCH_TASKS.md](OWNER_BLOCKBENCH_TASKS.md) |
| Audit, tests, limitations and rollback | [R0_R2_REAUDIT_REPORT.md](R0_R2_REAUDIT_REPORT.md) |
| Owner runtime procedure | [RUNTIME_VALIDATION_RUNBOOK.md](RUNTIME_VALIDATION_RUNBOOK.md) |
| Current acceptance gates | [R2_OPEN_GATES.md](R2_OPEN_GATES.md) |

Full per-document paths, SHA-256, normalized hashes, lines and classification: `reaudit-evidence/document-inventory.csv`. Sixteen mirror pairs: `mirror-comparison.csv`. Catalog/subtype totals are not additive. The matrix tracks unknown recipe/NPC/quest IDs as planning references, not invented approved registry IDs.

## Evidence states

`DESIGN_VALIDATED`, `FRAMEWORK_VALIDATED`, `CONTENT_IMPLEMENTED`, `BUILD_VALIDATED`, `RUNTIME_VALIDATED`, `MULTIPLAYER_VALIDATED`, `FULL_ACCEPTANCE` are separate dimensions. Static/compile/unit tests are distinct checks; a renderer/JSON/PNG file does not make its content implemented. Performance is a separate gate. No percentage can turn a sample into all-content acceptance.

Evidence must include revision/source hashes, command/scene, environment, expected/actual, run identity and artifact hash. Historical177/196 tests and6 GameTests remain historical; new totals are recorded for this exact revision. Two actual clients are required for multiplayer, never embedded GameTest players.

Evidence through895e446 remains at `reaudit-evidence/runtime-results.json`. Subsequent passive/recovery work through8ac4f3c is recorded under `reaudit-evidence/acceptance/`; do not apply old209/12 totals to newer source. Four embedded runtime samples do not make all17passives accepted. That historical cross-file crash matrix observed failures; current repair evidence is described below.

Latest coordinated-recovery evidence is `reaudit-evidence/transactions/`: frozen c45ff70,23/23scenario requirements,2additional real runtime fault probes,220unit tests/44suites and22/22GameTests in each of two final boots. This supersedes the earlier Phoenix cross-file failure status; negative8ac4f3c artifacts remain preserved. Full R2 still PENDING: Owner-deferred EULA/two-client validation and unaccepted official full-workload performance are explicit gates. See R2_OPEN_GATES for conditional R3 readiness, not automatic stage completion.

## Current Owner scope amendment

OAD-UI-01 authorizes conditional R3 work; the introductory no-R3 statement describes the older audit scope. It is superseded only for this explicit authorization. Full R2 remains PENDING. See FIRST_PLAYABLE_CONTENT_MANIFEST.md for approved and pending IDs; GUI_DESIGN_SYSTEM.md, GUI_COMPONENT_CATALOG.md and GUI_SCREEN_MANIFEST.md own the lasting UI contracts.

## Current functional onboarding and art evidence

ONBOARDING_SPEC.md is the durable contract for the Owner-approved registration/loan/encounter/receipt path. GUI_DESIGN_SYSTEM.md governs shared visual language; GUI_SCREEN_MANIFEST.md records actual capture scope. The existing asset/content manifests carry independent ArtStatus; ASSET_QUALITY_REVIEW.md records defects and source clauses, not a replacement art authority. The automated document clause index is not a completed semantic audit. Current full acceptance remains pending.

## Current project audit and development pause

Owner directive2026-12-16 pauses local polish/new implementation/R4 pending review. [PROJECT_AUDIT.md](PROJECT_AUDIT.md) is the current cross-domain assessment, not a replacement technical specification. The existing [conflict register](REMAKE_DOCUMENT_CONFLICT_REGISTER.md) now also owns SYS-01..28 project problems. Full semantic/art coverage remains explicitly open; file indexing is not approval. Historical reports below retain their own revision scope.
