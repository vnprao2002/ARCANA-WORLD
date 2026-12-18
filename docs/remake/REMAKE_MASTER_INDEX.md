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

## Archived skill and VFX authority boundaries

The complete19-document `docs/vfx/` set has been semantically read during original-source reconciliation. Phase0/1/1.1/2/2.1 reports describe the legacy renderer registry and their stated historical revisions. Their177-test result and five cosmetic stills do not certify the current remake. `VFX_DDP_CAST_CORRELATION.md` records the old payload limitation; it does not override current remake cast identity in TC-04 and TC-07. Conversely, the newer contract does not retroactively validate old packets or recordings.

The archived DOCX asset, interaction, balance and similarity families describe28schools and24skills per school. Their cumulative versions were compared by extracted text, including every changed/removed clause; identical body text is not a new design revision merely because DOCX binary hashes differ. The historical instruction to create no assets belongs to its original task and does not supersede the later Owner-approved production workflow. PNG textures plus procedural Java mesh, motion, particles and sound are reusable techniques; archived IDs, Heat/Flow/Density rules, area multipliers and target caps are not current gameplay defaults.

The full corpus review remains **IN_PROGRESS**. Exact read coverage and hashes are in `reaudit-evidence/document-source-review/reading-progress.json`; unreviewed files remain explicitly pending. Do not infer current awakening probabilities from the old five-rarity grouping or treat a prototype table as an approved four-Tier distribution.

## Finite design intake closure — 2026-12-17

This section supersedes the older IN_PROGRESS statements **only for design knowledge intake**, under the Owner's Documentation Review Scope Correction. It does not close implementation, art, evidence review or Full R2/R3 acceptance. Design understanding, implementation status and acceptance status are independent. UNDERSTOOD_WITH_OPEN_QUESTIONS is a valid intake outcome; VERIFIED is not its prerequisite.

Coverage retained from checkpoint `2c09a3c`: all 158 Markdown and 57 archived DOCX documents in the reading ledger have full-text reading evidence. Seven root JSON schemas were read; integrated schema mirrors share identical bytes. DOCX review includes tables, retained text and changed/removed clauses; container inspection found no embedded media or auxiliary text parts omitted from extraction. Markdown diagrams/tables were read as source; no embedded design-image references were found. The 155 documentation PNG captures are runtime/art evidence, not additional unread original design specifications. Existing per-document hashes and notes remain in the reading ledger.

All 981 Content Matrix and 659 Asset Manifest rows were read. They are lookup inventories, not 981 implemented contents or 659 accepted assets. Missing ranged structure/loot identities and additional lore/quest references are explicitly recorded; those omissions preclude calling the manifest exhaustive, but do not prevent understanding the source clauses. Generic art proposals do not override specific domain dimensions, palettes, rigs or animation requirements.

| Design domain | Authoritative lookup and scoped dependencies | Understanding / remaining questions |
|---|---|---|
| Lore, modern society, factions, NPC roles, quests, lore documents | File01 sections4–6; File09 services; Owner awakening/onboarding decisions | UNDERSTOOD_WITH_OPEN_QUESTIONS: some planning/quest references have no allocated production identity; tutorial is not the mandatory product loop |
| Progression, awakening, mana, death | File02; File03 sections3–5; File11; DDL; PLAYER_STATE_SPEC / TECHNICAL_CONTRACT | UNDERSTOOD_WITH_OPEN_QUESTIONS: current school-selection weights absent; retain TBD awakening/cost/burden and manual-stance decisions without defaults |
| Skills, passives, combat, cast lifecycle | File03; SKILL_EXECUTION_SPEC; TC-04/07; DDL | UNDERSTOOD_WITH_OPEN_QUESTIONS: 68 canonical requirement traces retained; boss CC and overlapping shields need scoped decisions before affected implementation |
| Items, equipment, infusions, geology | File05 identity/individual clauses; File04 behavior; File08 beast equipment; File09 economy | CONFLICT_FOUND: beast equipment effects, spatial-shard source, boss-source naming; 38 infusion identities preserved |
| Machines, recipes, modules | File06 technical tables/FSM; File05 materials; File07 acquisition; File09 services | CONFLICT_FOUND: heat counter units and module interaction; no new bootstrap recipes invented |
| Entities, beasts, bosses | File08 stat/behavior/loot/taming/equipment tables; File07 encounters; DDL | UNDERSTOOD_WITH_OPEN_QUESTIONS: boss child/reference identities, equipment conflicts, recall safety; natural spawning remains later scope |
| Structures, arena, loot, biomes | File07 sections3–7; File10 sampling/21-field tables; File05 geology; File11 | CONFLICT_FOUND: vault/blackbox references and source omissions; arena reward/timeout, seed proof and biome placement validation remain separate |
| Professions, perks, economy | File09 progression/formulas/36 perks/services; File01 factions; File05 identities | CONFLICT_FOUND: buyback examples vs percentage rule; corrected arithmetic does not change progression formula |
| Persistence, transactions, networking, lifecycle | Functional specs in this index, Technical Contract, current Owner decisions | UNDERSTOOD: journal participant boundaries, idempotency/fail-closed recovery, session/cast ownership; real-client and later workload evidence remain open acceptance gates |
| Art, models, animation, VFX, sound, GUI/HUD, world assets | Domain visual clauses; GUI_DESIGN_SYSTEM; VFX_ART_DIRECTION; asset manifest and ASSET_QUALITY_REVIEW; explicit Owner art decisions | UNDERSTOOD_WITH_OPEN_QUESTIONS: per-ID concepts/UV/rig/audio and art approval belong to production batches; PNG + world-space mesh + supporting particles/audio, not camera-stamped slash |
| Historical archive, implementation plans, VFX reports | Original revision only; current scoped contracts and Owner decisions supersede old proposals | UNDERSTOOD: techniques/provenance may be reused; old 28-school, 24-skill, five-rarity, schema/timeline/deletion instructions are not current design defaults |

Raw XML/log/JFR/ZIP/PNG test artifacts, capture provenance not yet correlated, helper scripts and asset-quality status metadata are explicitly deferred to affected evidence/implementation tasks. Their existence or unread portions do not establish new design authority. No unreadable original design source is recorded. This closes the finite **design intake**, not an exhaustive audit of every byte of generated evidence.

Next: Owner review, then a bounded R2/R3 task reading only its applicable sources. Do not reopen R4 or treat old Fire-only production language as current: OAD-AWAKENING-01 supersedes that default while preserving approved loan/reward/recovery contracts and isolated regression fixtures. School-count probabilities and school-selection weights are different decisions.
