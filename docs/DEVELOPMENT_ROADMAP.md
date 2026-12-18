# ARCANA WORLD — Unified architecture and development roadmap

> Current task — 2026-12-18: Owner authorized VFX and UI/GUI refinement on main 992e5bd in the isolated codex/presentation-refinement checkout. Previous gameplay implementation pause and unresolved review findings remain separate. Grouped muted native-framebuffer inspection completed (91 captures); assemble PASS; test JAR is product/build/libs/arcanaworld-0.1.0.jar. No commit/push.


> PAUSED BY OWNER — 2026-12-18. Owner requested a GitHub checkpoint and work report.
> Do not resume implementation or testing until instructed. This request authorizes this
> checkpoint commit/push only; it is not approval of unfinished code or continuing pushes.
> Read the paused checkpoint below before continuing; do not restart intake/audit.

Status: OWNER APPROVED / PAUSED FOR GITHUB CHECKPOINT — 2026-12-18. Design intake is finished
with explicit open questions. Architecture, roadmap A–G and A1 scope are approved by
OAD-DEVELOPMENT-01; production has started in `product/`. Acceptance gates remain independent.

## Basis, coverage and decision boundary

Goal: implement the full ARCANA WORLD product for Minecraft Java1.21.1 / Fabric / Java21,
namespace arcanaworld, through complete playable loops with gameplay and art produced together.
Owner's new-development instruction replaces former Remake sequencing and checkpoint workflow.
All current design content was read directly from D:/rpg-mod/docs. No GitHub, git show,
archive, removed contract or old commit supplied design content. Prior reading was continued,
not restarted. Current branch observed earlier: remake/r2-foundation; observed HEAD
8e24a7bd2d8b53fd2d3f07806089ab99d20dd6a0. The branch name does not determine product scope.

Coverage: all16 primary Markdown documents, all19 VFX Markdown documents, the existing validator
and7 unique schemas read;7 second schema copies were hash-compared, not counted as new designs.
Files07–10 were read in contiguous bounded chunks; all tables, formulas, exceptions and tests
were included. Both historical integrated reports and all remaining17 VFX documents were then
read completely. Prior truncated reads were recovered in earlier task records. No unreadable
current source remains identified. Referenced missing captures/contracts are unavailable evidence,
not unread current design files. Understanding is UNDERSTOOD_WITH_OPEN_QUESTIONS where listed
below; no implementation/runtime/art VERIFIED promotion is implied. No requirement to implement
future content or inspect deleted evidence remains as a condition for ending this intake.

Acceptance of this preparation: domain authorities identified, source roles distinguished,
dependencies mapped, material gaps explicit, architecture/whole-product roadmap/concurrent asset
strategy/Owner questions/first implementation batch supplied. This preparation is complete for
review, not a declaration that every gameplay decision is complete or that the mod is complete.

## 1. Authority, scope and document corrections

Use File00 section3.2 and File11 section0.2's existing domain authority map. Explicit Owner
decisions in DESIGN_DECISION_LOG override conflicting older text in their stated scope.
Detailed domain values override overview summaries; existing implementation never overrides them.

| Authority in docs/integrated_rework | Responsibility and lookup |
|---|---|
| 00_MASTER_INDEX | glossary, ID rules, global build benchmarks; old sequencing is historical |
| 01_GAME_LORE_AND_WORLD_SETTING | public modern magic/cosmic horror,4 factions, reputation,6 onboarding chains,8 lore delivery entries and quest framework |
| 02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP | mana,3 progression axes, awakening, cultivation/anti-AFK, respec/death/recovery |
| 03_MAGIC_SCHOOLS_AND_SKILL_CATALOG | exact school/skill/passive tables,6 reactions,11 status rows, cast/hit/interruption/lifecycle requirements |
| 04_WEAPONS_TOOLS_FORGING_ENCHANTING | weapons/tools/armor/38 infusions, global caps, repair and anvil contracts |
| 05_MATERIALS_AND_ITEM_CATALOG | item IDs, acquisition/recipes/consumables/aliases and ore geology |
| 06_BLOCKS_AND_MAGITECH_MACHINES | block dimensions/palettes/slots, machines, modules, pylon/cultivation/agriculture |
| 07_STRUCTURES_AND_WORLDGEN | structure/pool/loot identities,4 modified Vanilla structures,10 custom structures,4 landmarks, rifts and arena sessions |
| 08_ENTITIES_MOBS_AND_BEAST_TAMING | entity/boss AI, resistance/CC,3 Spirit Beasts, taming/commands/ownership/budget |
| 09_PROFESSIONS_AND_SKILL_TREES |4 professions/36 perks, NPC3-tab services, prices/anti-arbitrage |
| 10_BIOMES_CATALOG |8 Overworld biomes plus arena biome, worldgen coverage/placement, hazards/ambience |
| 11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES | IMP decisions, prohibitions, test requirements and allowed temporary parameter gates |
| SYSTEM_ARCHITECTURE | technical separation, network/persistence/lifecycle and performance constraints |
| DESIGN_DECISION_LOG | approved overrides and outstanding decisions; retain supersession history |

DOCUMENT_AUDIT and DOCUMENT_VALIDATION_REPORT are historical reconciliation/evidence reports.
Their test requirements remain useful; historical PASS, zero-conflict, complete-recipe and biome
benchmark claims do not establish current correctness. VFX implementation/phase/evidence/coverage
reports are also historical. VFX_ART_DIRECTION, PARTICLE_BUDGET and QUALITY_PRESETS provide visual
requirements; runtime QA/test/performance documents provide methods and evidence boundaries.
VFX_ARCHITECTURE describes an old implementation candidate, not compulsory reuse of its classes.

Full baseline scope is17 schools/68 active skills/17 passives,28 weapons/17 survival tools,
10 armor/protection groupings (not necessarily10 four-piece suits),38 infusions,216 catalog
items including19 functional BlockItems,5 modules,6 elite/structure mobs,1 mini-boss,2 world
bosses and3 Spirit Beasts,4 professions/36 perks,10 custom structures,4 modified Vanilla
structures,4 natural landmarks, riftsT1–T5,8 Overworld biomes and1 arena biome/dimension pair.
These are defined catalog baselines, not an exhaustive final registry or art count: boss adds,
NPC roles, lore, vegetation and referenced missing content below must also be covered.

Proposed reference cleanup, after approval: replace dead normative links to docs/remake with
this proposal's accepted technical sections or the actual domain SSOT and decision entries.
Keep historical evidence links visibly marked unavailable/historical; do not recreate their
files. Delete the root-mirror synchronization rule, obsolete phase entry gates and old report
requirements from active workflow. Retain original decisions and historical reports. Do not
bulk-remove a paragraph containing both a dead link and an approved gameplay rule. New gameplay
decisions go into the existing decision log; precise values remain in their domain document.

### Approved schema source and runtime serialization

Canonical editable schemas: docs/schemas/. Validator already reads that directory; it serves
all domains. Seven identical integrated_rework/schemas copies had no independent contract;
approved consolidation is now implemented after hash comparison and verified backup.
No generated mirrors, symlink dependency or bidirectional sync is used. Existing schema IDs
remain stable; `skill_definition.schema.json` is the new runtime slash contract, distinct from
the older catalog representation in `skill.schema.json`.

Authority for skill behavior is File03 sections3.4/5/7 plus approved IMP decisions, not the
standalone schema or VFX coverage export. Schema reconciliation is a technical correction;
it must preserve all68 behaviors, oriented hitboxes, exact timing and interrupted-cast semantics.

| Difference | Proposed runtime contract / action |
|---|---|
| school versus school_id | use school_id referencing the canonical school registry; map File03's school field losslessly |
| cast_time_ticks versus cast_ticks | use cast_ticks integer; preserve exact File03 per-ID timings |
| cooldown_ticks versus cooldown_seconds | use cooldown_ticks integer; convert seconds by20 only when exactly representable; reject ambiguous input |
| effect duration_ticks versus duration_seconds | use duration_ticks integer with explicit units; do not round silently |
| INSTANT_SLASH versus INSTANT | separate cast archetype from per-skill executor/presentation variant; generic INSTANT must not erase the slash executor |
| ORIENTED_BOX versus SELF/LINE_BOX | support explicit oriented-box shape/dimensions/anchor; SELF alone is not a hitbox |
| detailed pre-impact interrupt rule versus short enum | represent cancellation phase, refund and cooldown policy explicitly; preserve File03 section7 rules |
| vfx_fire_spark_arc versus skill-equals-vfx report | retain explicit cosmetic references with a documented resolver/alias where needed; historical equality is not gameplay authority or permission to rename an ID |

Select these names once for new data, document the import mapping and validate representative
examples plus every authored definition. Keep external save/network IDs unchanged. Existing
runtime JSON is assessed against SSOT before importing, not promoted because an old validator
accepted it. Do not rewrite the official gameplay table to fit old JSON.

Schema purposes also differ: infusion_catalog is38-entry review metadata, while File04 section5.4
EnchantDefinition is executable effect/compatibility data. Item catalog-record schema differs
from File05's runtime ItemDefinition. Keep metadata schemas for their own input; add only the
runtime schemas actually needed by each implementation batch. A catalog schema must not be
claimed to validate the runtime loader. The biome schema currently validates a subset of the21
specified fields; schema presence is not complete domain validation.

### Existing validator update proposal

Keep docs/integrated_rework/scripts/validate_docs.py. Remove root mirror requirements and
sync/copy behavior, including --sync; validate the16 documents where they actually live and
canonical docs/schemas only. Check normative links in current integrated/VFX sources; report
unavailable historical evidence separately. Do not reinterpret missing evidence as a revoked
Owner decision. Fix header detection structurally rather than assuming a20-line header window.
Validate Draft2020-12 schemas and actual input objects for their declared purpose. Compare
exact registry IDs by registry kind (a Block and its BlockItem may share a path); ordinals or
headlines do not prove unique identity coverage. Add dependency/recipe checks only when actual
recipes exist. Print counts/scope and failures truthfully; do not award runtime or art PASS.

Required fixtures: deleted root mirrors do not fail; missing current authority/schema fails;
broken normative link, duplicate same-registry ID and schema-invalid definition fail;
missing historical capture is reported separately; valid converted tick/shape examples pass;
unknown executor/reference fails. No new documentation framework or restored files.
Previous actual validator execution returned exit1 with16 missing-mirror errors. It has not
been modified or rerun in this continuation; no PASS is claimed for the proposed correction.

## 2. Proposed unified system architecture

Use a modular monolith in one Fabric mod with separate common/server and client source sets.
Packages follow domain responsibility, not roadmap stages. Avoid a generalized ECS, plugin
framework or universal scripting language until content establishes a real need.

| Module under com.arcanaworld | Owns | Boundary / primary source |
|---|---|---|
| registry, data | stable identities, typed definitions/codecs, reload validation, reference resolution | immutable validated catalog snapshots;00/03–10/ARCH |
| player, progression, mana | persistent player state,3 axes, awakening, combat tag, saturation, cultivation | no rendering or arbitrary item generation;02 |
| combat | damage/healing pipeline, resistance/caps, rescue/shields, CC, threat | one application path for skills/weapons/beasts;03/04/08 |
| magic | passive lifecycle and typed cast executors, target/zone/projectile/reaction state | composition of proven primitives with distinct per-ID behavior;03 |
| equipment, infusion | archetypes/combo/reload/parry, durability/repair, compatibility | typed ItemStack components;04/05 |
| machine | industrial FSM, pylon graph/supply, modules, anvil QTE, local agriculture | separate service/container/multiblock behaviors;06 |
| entity, spiritbeast | AI/telegraphs/phases, taming/roster/commands/evolution | persistent UUID ownership;08 |
| economy, profession, quest | credit ledger, transactions, stock, perks, standing, branching/lore receipts | NPCs call these services;01/05/09 |
| worldgen, arena | biome/features/structures, hazards, session/return/loot ledgers | separate biome/dimension IDs, constrained chunk tickets;07/10 |
| persistence, transaction | codecs, revisions, save adapters, durable operation recovery | domain-specific operations use a small shared recovery protocol;ARCH/approved decisions |
| network | bounded intent payloads, rate/range/state checks, delta snapshots, correlated events | server thread owns mutations;ARCH and domain checks |
| client input/ui/render/animation/vfx/audio | controls, screens/HUD, meshes/materials/rigs/sound, accessibility/LOD | consumes server state; cannot award rewards or confirm hits |
| datagen, test support | recipes/tags/loot, validators and disposable scenarios | never starts as product content or forces a school in production |

Server flow: intent → decode/bounds/rate checks → resolve current catalog/action → validate
player/session/ownership/range/loaded chunks → domain operation → commit state/resources →
state delta and confirmed presentation events. No client damage, mana cost, loot roll or QTE
success is trusted. Section-specific distances (for example NPC8m versus ARCH6m) are reconciled
by domain authority, with tests at the exact boundary; do not apply one universal range.

Definitions and state are separate. Reload parses and validates a complete new catalog before
atomic publication; failed reload retains the previous valid snapshot and identifies the error.
Active operations retain a definition revision or end safely under their documented lifecycle;
reload cannot create duplicate output or reset cooldown. Registry creation remains startup-bound.

Combat keeps separate layers for damage resolution, typed nonfatal shields, Vanilla absorption,
HP and fatal rescue. Preserve OAD-R2-02's order and Light→Phoenix→Vanilla Totem→Death, independent
ICDs, persisted logical time, and non-invulnerability grace. Death, dimension, logout and
restart transitions are explicit per domain; one generic reset must not erase ICDs/receipts.
School/passive suspension, cast interruption, weapon swapping and Beast recall are distinct.

Persistence proposal: retain schema221 as the surviving explicit approved new-world contract;
220 declarations are legacy references. Preserve existing worlds/aliases and unknown recoverable
data. Current effort prioritizes new worlds per OAD-R1A-08; do not claim old-save migration is
implemented or force world conversion. Persist cooldowns against a server logical clock; world
night/day edits and dimension-local clocks must not reset them.

Exactly-once outcomes across inventory/player/world state need durable operation IDs, validated
preconditions, a persisted prepare record, idempotent target settlement and recovery on load.
Scope this to money/trade/rewards/loans/anvil/machine/arena operations that cross persistence
boundaries. A synchronized Java block or same-tick setChanged call alone is insufficient crash
evidence. Never delete a corrupt record or mint a replacement reward silently.

Presentation proposal: one client VFX lifecycle owner with reusable geometric/material primitives
and explicit per-ID composition; no parallel school engines. A cast needs a server-generated
correlation token plus phase/event sequence and cancel/end/confirmed-hit semantics. Preserve
existing packet IDs; any incompatible payload extension requires an explicit versioned handshake
and rejection of mismatched peers, approved as part of implementation scope before codec changes.
Do not use player UUID or client tick heuristics as universal cast identity. Predict only benign
input/cast feedback; confirmed damage and loot visuals follow server outcomes. Sequential rays,
travel, impact and aftermath share one lifetime budget. Late join syncs persistent effects only.

Performance follows ARCH section7: event-driven/cached links and bounded schedules, not global
entity scans. Keep skill target/projectile/zone/temp-block limits from03 and per-ID lower caps.
The prohibition on machine chunk loading does not cancel08 section4.4's active arena5x5-chunk
lease; release those tickets when the session ends. Profile the documented20-player/100-machine
workload against3.50ms/tick only when actual content exists. Client particle channels, server
particles and custom meshes/draw calls are measured separately. Preserve essential telegraphs
at every quality; apply the single OR-based50% throttle, not twice.

### Reuse decision

OAD-DEVELOPMENT-01 supersedes the initial candidate-reuse proposal. Build a new isolated
product under `product/`, with domain packages and common/client separation. No legacy code,
architecture or asset is selected for reuse. A proposed reuse requires its exact scope,
rationale and separate Owner approval before import. Preserve all old sources/assets/saves;
no cutover or deletion is authorized. Existing reports do not validate the new implementation.

## 3. New roadmap by playable dependencies

Stages below are Owner-approved product milestones. Independent authoring and lower-risk work
can run together; an unresolved feature does not freeze the whole project. Each content batch
lists exact SSOT IDs before implementation. Samples test architecture, never complete a catalog.
No calendar dates are promised before measured batch throughput and art review.

### Current production order — Owner correction, 2026-12-18

This supersedes small content slices and the previous Spider/loan/NPC/training-reward
continuation. A–G remain product dependency/acceptance milestones; production now covers
large domains. Pull full skill implementation ahead of the previous staged school-kit
expansion. Preserve unfinished code without continuing that slice or claiming acceptance.

Owner's skill/item/block/mob list is illustrative, not an exhaustive product backlog.
The same large-group rule applies across ALL current design domains and their linked
mechanics. The table below is a production grouping guide, not a replacement for the
complete A–G scope or domain authority map. Sequence groups by actual prerequisites;
complete a substantial domain group before its validation, without waiting for the whole
product or reverting to single-feature test loops. Full skills remain the current priority;
implement prerequisite game rules as part of that work rather than treating skills in isolation.

| Large group | Complete logic scope before grouped validation |
|---|---|
| Skills — active priority | All17 schools,68 active skills and17 passives; shared cast archetypes, targeting/hit geometry, projectiles/zones/summons as specified,6 reactions and11 status rules; Mastery/branches, school/Core gates, Mana/cooldown/interrupts, PvE/PvP modifiers/caps, networking, lifecycle/persistence and skill UI state. Per-ID SSOT behavior is mandatory; registration or generic fallback does not complete a skill. |
| Items | Entire current Files04/05 catalog and related authorities: real effects, equipment/durability, acquisition/recipes, ownership/transfer and persistence; not the spear/material sample. |
| Blocks | Entire current File06 scope and related authorities: behavior, machines/recipes, inventory/process/energy, automation, break/unload/restart and dependencies; not one block. |
| Ordinary mobs | All current SSOT content in this category, with AI, attacks, resistances, spawn/despawn, loot/progression and lifecycle; not Spider alone. Preserve canonical categories/values. |
| Mini-bosses | All current specified mini-boss content, encounter/telegraph/combat/reward and recovery rules. Do not invent missing IDs or definitions. |
| Bosses | All current specified bosses, phases/abilities/control rules, arenas, ownership, settlement and recovery dependencies. |
| Core game rules and progression | Current survival/combat rules, awakening and separate Core/School/Mastery progression, modifiers/status interactions, death/recovery, authoritative multiplayer and durable state; related decisions remain explicit. |
| Structures | Complete current structure/landmark and Vanilla-modification scope, templates/pools, placement/exclusions, encounters, loot, access/progression and persistence dependencies. |
| Biomes and worldgen | Complete current biome scope, terrain/features/ores/vegetation, climate/hazards, spawn and structure integration, dimension/new-chunk constraints; do not replace this with one demonstration biome. |
| Economy, crafting and professions | Current currency/trade/services, recipes/forging/infusion/repair and profession/perk rules, transactions and exploit prevention, grouped by functional dependencies. |
| Spirit Beasts | Current taming/ownership, commands/roster, combat/gear/evolution and lifecycle/recovery scope, with required progression/UI integration. |
| Other designed systems and presentation | Current quests/NPC services, rifts/arenas/co-op, UI/HUD and asset/animation/VFX/audio systems retain their complete approved scope. Define substantial groups by dependencies, not one sample; separate art and technical acceptance. |

Active task trace: complete File03 catalog and §§3–7, File02 Mastery/progression/Mana,
File11 applicable IMP rules, current schemas/VFX, OAD-CAST-01 and OAD-MASTERY-01. Affected
IDs are the complete canonical skill/school/passive sets. Reread relevant sections only.
Execution trace — full-product instruction 2026-12-18: implement in product only; first
replace the single-skill assumption with the complete typed catalog, dual progression gates,
archetype lifecycle, shared status/reaction and passive state. Sources: File03 §§2–7,
File02 §§3–5, File04 §2, File08 §2.2 and latest scoped Owner decisions. Add canonical internal
catalog serialization under docs/schemas without changing existing packets or saved IDs.
Produce original per-skill icon sources/exports with the catalog. Light compile/static checks
are authorized during development; full runtime acceptance waits for the complete group.
Implement the full group and linked mechanics first; produce original presentation alongside
logic without repeated single-effect polish. No per-skill acceptance loop or Minecraft launch.
After group completion, run a grouped validation campaign subdivided by schools/mechanics;
repair/recheck concrete failures within that campaign. Keep decision-blocked/incomplete skills
explicit and continue independent implementation; do not claim a partial group complete.
Mute game tests, preserve system audio, and separate implementation/build/runtime/multiplayer/
art/performance evidence. No legacy reuse/deletion, EULA acceptance or commit/push authorized.

| Stage / player outcome | Features and scope | Dependencies | Deliverables and concurrent assets | Exit / tests |
|---|---|---|---|---|
| A. Reliable product kernel and interactive content proof | isolated boot, canonical schema/loaders, player state/logical clock, intent validation, transaction recovery; controlled test scene | approve this architecture and batch; no unresolved awakening needed for explicit test fixtures | runnable client+dedicated server, typed domain boundaries; shared UI concept, spear/spider/material/Spark candidates with editable sources | build, negative data tests, deterministic mana/cooldown tests, restart/crash recovery, actual cast feedback, first/third-person review; no product awakening claim |
| B. Citizen survival and first progression loop | actual onboarding/ID/credit/quests, innate awakening, whole basic-school kits, cultivation/C1–C2,6 elite/structure mob behaviors as encountered, T1 rift loop, NPC3-tab essentials | A; awakening/start-state decisions; exact introductory acquisition route | playable start→register→awaken→fight/mine→quest/reward→save/rejoin; basic weapons/tools/material/ore art, NPC uniforms/UI, movement/cast/hit/death animation and sound | fresh-player route without commands; no forced Fire; reject/cancel/no-mana cases, once-only loot/EXP, safe natural spawns, affected multiplayer and art checks |
| C. Working settlement and workshop loop |3 industrial machines/pylon/anvil, repair/infusion engine,19 functional blocks by dependencies,5 modules, currency/services/profession fundamentals, cultivation infrastructure | A/B economy and acquisition; machine conflict answers before affected modules | mine/buy inputs→refine→forge/infuse→repair→sell/quest; machine models/GUI/animation/LED/audio states, equipment silhouettes | MC/WPN relevant matrices, hopper/protection/chunk/removal/crash tests, no recipe bootstrap deadlock, no arbitrage or idle drain |
| D. Exploration and advanced progression | all8 Overworld biomes,10 custom structures/4 Vanilla modifications/4 landmarks, hazards/counters, remaining school kits to17/68/17, weapons/tools/armor to28/17/10, complete216 catalog acquisition | B/C; missing content/acquisition and worldgen measurement decisions | C3–C5 exploration loops, dungeons/keycards/lore/factions, expanded equipment/UI/world ambience and full per-skill VFX/SFX/animation | exact per-ID coverage plus actual behavior; WG multi-seed/no-collision/new-chunk tests, all skill archetypes/caps/interrupts, no unreachable required item |
| E. Spirit Beast and professional specialization | all3 beasts, taming/6-roster/7 commands/2 gear slots/evolution/dual mode; all4 professions and36 perks, specialist NPC services/late recipes | A/C ownership and economy, D habitats; beast-gear conflict answers | tame→train→equip→evolve→recover loop, original base/evolved models/rigs/motions/commands/icons/audio | PET/PROF matrices, ownership/crash/reconnect/dimension cases, no recall healing, correct1.35x and nonstack aura; inspect locomotion and combat readability |
| F. Complete rift endgame | T2 waves/T3 mini-boss/T4–T5 bosses, arena instances/co-op/downed/return/loot, C4–C6 trials/gear and full38 infusion execution | A–E relevant combat/content, arena/trial decisions | complete survival→city→workshop→dungeon→boss→endgame loop; boss/add models/rigs/phase/telegraph/arena/audio, party UI | WG/PET/rescue/reward/death/crash matrices, phase clamps/leases/no-double-loot, actual solo and2–4-client fights, art review per boss |
| G. Product integration and release | complete all defined/reference-approved content, localization/accessibility, balance/performance and compatibility scope | all feature exits and Owner decisions | distributable mod, editable asset sources/provenance, actual evidence bundle and known limitations | current static/build/datagen, all applicable runtime/multiplayer/art gates,10-seed coverage9.5–12%, documented load3.50ms/tick, no critical/high issue; no historical PASS substitution |

D/E content work can overlap after their shared prerequisites. Boss concepts/rig research and
structure layouts begin during B/C, without prematurely implementing mechanics or claiming
acceptance. A stage cannot be closed by metadata registration, generic fallback art or one test
per system. At each batch finish update one unified per-ID progress table only if now needed;
record design/implemented/build/runtime/multiplayer/art/performance as independent dimensions.

## 4. Gameplay, UI and asset production strategy

Use Public Modern Magic + Modern Cosmic Horror, Minecraft voxel readability, and the surviving
Owner-approved Modern Magitech Pixel Art / Vanilla Plus interface direction. The deleted
GUI_DESIGN_SYSTEM has no recoverable authority: propose a new shared interface concept sheet
for approval at A; do not claim its absent pixel dimensions, colors or layouts were approved.
File06 machine palettes/dimensions and VFX art silhouettes remain explicit current requirements.

Every playable batch has a common definition of done across these parallel outputs:

| Workstream | Production path | Acceptance |
|---|---|---|
| Gameplay/data | exact IDs/SSOT trace→typed definitions→server actions/lifecycle→tests | documented formula/conditions/edge cases, no hidden balance defaults |
| UI/HUD | wireframe of real player task→shared pixel kit→localized screens/tooltips/state feedback | readable at GUI scales, keyboard/remap, HoldG non-pausing, retain Vanilla HUD, no misleading success |
| 2D | concept/silhouette/palette→editable layered/vector source→pixel export/atlas | legibility in inventory/hand/world, no Vanilla placeholder acceptance, provenance |
| 3D | functional silhouette/dimensions/collision→editable bbmodel→UV/material→in-game pose | scale/hand attachment, faces/UV/texel consistency, no invisible geometry or stolen texture |
| Animation | state diagram→bones/pivots→idle/move/attack/cast/hit/death/use loops→blend/interruption | exact authoritative hit/phase timing; no animation granting invulnerability or extra range |
| VFX | per-ID silhouette/motion/material→hybrid PNG/mesh/particle composition→LOD | confirmed hits, correct footprint/timing, shared150/400 lifetime caps, protected telegraphs |
| Sound | cue list→original editable recording/synthesis→mix/loop→game export | clear warning/action/impact distinctions, distance/category/volume, no invented audio evidence |
| Structures/world | floor plan/encounters/lore→editable template/pools→placement/hazards→seed inspection | collision/exclusion bounds, navigability, intended Vanilla materials retained, loot progression reachable |

Asset pipeline: concept review first, functional export validation second, real Minecraft image
and motion inspection third, Owner art decision independently. Produce source+export+provenance
alongside the feature; do not defer all art to the release stage. A shared atlas does not prove
that each icon/effect exists. Base and evolved beasts, boss adds, NPC roles and machine states
must appear in the asset scope. There is no fixed revision limit: improve against actual in-game
results and record remaining art feedback while advancing independent work. A failed tool capability gets
an exact Blockbench handoff; it does not justify automatic delegation or a Vanilla substitute.

Test evidence records actual revision (including dirty-file hashes if uncommitted), environment,
scene/seed, command, expected/actual outcome and artifacts. Cosmetic preview is separate from
server-cast footage; actual two-client observation is separate from GameTests. Profile one/four/
five Ultimates with warmup/repetitions per VFX_PERFORMANCE_BASELINE. Missing environment access
is recorded as NOT_RUN/BLOCKED, not PASS. Do not accept EULA on the Owner's behalf.


## 5. Reconciliation, remaining design issues and Owner decisions

The following are resolved by existing authority, not questions to reopen:

| Discrepancy | Resolution for the proposed implementation |
|---|---|
|35 versus38 infusions | OAD-R2-03 and04 section5.3 retain all38 |
| Last Stand in fatal rescue / Phoenix slots | OAD-R2-02/R2-01 are explicit; preserve them |
| Boss CC in03 versus08 |08 section2.2 owns Boss CC: first100%, second50%, third triggers10s Unstoppable; synchronize03/overviews, keep mechanic Stagger separate |
| chaos_sovereign_avatar in05 versus entropy_sovereign |08 sections3.1/4.3 defines entity identity; use entropy_sovereign for the T5 drop source; do not register an invented second boss or alias without need |
| Wrong catalog numbers in07 loot tables | follow registry IDs and05, not ordinals; correct documentation references |
| NPC transaction6m in ARCH versus8m in09 |09 section5.3 owns service interaction, use8m; retain separate limits for other actions |
| schema220 versus221 | surviving explicit schema221 header/approved new-world direction supersedes legacy220 declaration |
| Guaranteed Trial loot summary versus detailed table |07 section4.3 is the detailed loot definition; do not turn every weighted entry into100% merely from section3.1 summary |
| Biome10.8% claimed proven |10 section2.3 correction and2.4 UNVERIFIED control interpretation; require measurement, never claim hash probability proves a finite-area ceiling |
| Fire-only onboarding | OAD-AWAKENING-01 supersedes it for product; retain approved tutorial transactions/receipts and use Fire only in explicit test fixtures |
| machine bootstrap |09 sections2.3/5.1/5.2 provides NPC trade/refining/service access and07 supplies settlements; no free-machine/new-recipe workaround is authorized. Exact missing offers still require completion before the workshop loop |

Open issues are scoped below. Questions are collected once; independent A work proceeds after
proposal approval. Recommended alternatives are proposals, not approved gameplay or hidden defaults.

| Question | Sources searched and existing rule | Exact missing decision / feasible options and impact | Blocks |
|---|---|---|---|
| Q1. Innate school selection |02 section5.1 gives number-of-schools probabilities;03 section3.1 defines4 rarity tiers; DECISION OAD-AWAKENING-01 explicitly says weights missing; no distribution in remaining current docs | Approve per-tier weights plus within-tier selection, or per-school weights; specify weighted sampling without replacement and whether any school requires a world/progression restriction. Uniform weights would erase rarity and are not assumed. Supply the actual weights; suggested numerical weights are intentionally not fabricated | B production awakening; not explicit test fixtures |
| Q2. First Core Realm transition |02 sections3.1/3.4 use1..6 and describe progress/catalysts for next levels;01 section5.3 and05 item059 describe pill attaining C1 from Mortal | Start atC1 with pill grantingC2, or add an explicit pre-C1 state and map each pill/trial to its destination. The latter changes the stated saved range and must be explicit. Confirm starting mana/skill entitlement for that route | B fresh-player/catalyst flow; kernel can represent uninitialized state without granting gameplay |
| Q3. Missing catalog content |07 sections3.2/4.3 reference miasma_stalker, blueprint_mana_pylon, sound_dampening_fiber, blueprint_tier5_weapons;08 section4.2 defines ember_serpent_add60HP without a complete entity row;10 section4 references plant/fire beasts, toxic slimes, deep-sea creatures/vegetation/arena stone without exact entries | For each, confirm descriptive use/alias to an existing canonical ID or approve a new exact ID with role, acquisition/loot/stats/assets. Recommendation: preserve all described content, resolve descriptions explicitly and author missing rows; do not delete loot or create placeholder registries to keep216/12 totals | dependent dungeon loot/spawns and F adds; no blanket blocker |
| Q4. Arena death/reward policy | DECISION OAD-R1A-05;07 section6.3 explicitly leaves TBD-ARENA-TIMEOUT/WIPE, preserves120s disconnect,1 revive/3.5s/35%mana/40%HP and no re-entry forDEAD | Specify DOWNED bleedout duration; all-non-ALIVE wipe behavior; interruption conditions besides damage; disconnect forDOWNED; actual-death/insurance settlement; support/tank qualification against5% damage and disconnected/observer loot entitlement. Immediate wipe versus remaining bleedout gives different rescue opportunities. Recommend retain explicit rules and select one coherent policy; do not invent timers/eligibility | F co-op acceptance; solo/recovery scaffolding independent |
| Q5. Industrial heat and automation semantics |06 section5.2 heat0.625/mix and threshold45 imply72 batches forSpeed+Cooling, but table says45; section4.1 preserves progress underRedstone while diagram returnsIDLE; automation surcharge text is active-push-only versus presence formula | Choose heat accumulator threshold (allow72) or strict45 completed-cycle ceiling; choose surcharge only while pushing or all running ticks; confirm Redstone resume from preserved progress (recommended by state table). These affect throughput/energy, not just class design | C affected module combinations |
| Q6. Spirit Beast equipment effects |05 items076/080/081/082/084 versus08 section5.4: collar15s/50%HP vs6s; barding20%projectile/explosion vs30%BossAoE; horn4damage/4sICD vs3.5 without specifiedICD; dye35%detect/sneak15min vs40%retarget; venomDoT/heal-reduction vsarmor reduction | Select each effect contract or explicitly approve a combination with caps/ICDs. Both domain sources describe gameplay, so neither is silently merged. Recommendation:08 owns beast execution, but adopt it only with an explicit harmonized per-item row preserving intended item role | E equipment; taming/base roster independent |
| Q7. Detailed progression/interaction parameters |02 section6.1 names specialized/environmental/meditation activities but lacks complete per-actionEXP;02/05 trial descriptions lack full wave/enemy/timeout contracts;04 section5.5 namesQTE windows but no base window schedule;09 gives anti-AFK modifiers without an exhaustive recipeEXP table | Approve bounded task-specific tables for actionEXP, breakthrough trials andQTE timings before those actions are implemented. Use existing allowed STARTING_VALUE/config options where exact values are stated; choose actual remaining values with Owner, not defaults invented from old code. Authoring these tables may be reviewed by feature batch, not a second corpus audit | related B/C/F features only |
| Q8. Pylon and mandatory acquisition details |06 section3.0 gives10000 buffer/120Mana/s delivery and core insertion but does not fully define recharge amount/renewable rate;05 machine recipes form self-dependencies;09 permits NPC input purchases and services | Define core→Mana recharge and consumption; approve exact starter NPC offers/service outputs needed to reach the first machines with current recipes. Options: specified paid NPC refining/parts access (recommended within existing services) or an approved alternate initial recipe. No infinite Mana/free machine is implied by the buffer | C self-sufficient workshop |

Further unresolved details retained for the relevant batch, rather than blocking A: exact resonance
materials/fees and3–5-school burden underTBD-02-02/03; Manual Stance default underTBD-02-04;
innate five-school final chance underTBD-02-01. The decision log expressly permits temporary
config values for specified options; this does not fill school weights or exact missing IDs.
HoldG and Skill2=R are already settled. Review temporary options at B/D, not before kernel work.

Other implementation corrections needing no new gameplay decision: report header/link assumptions;
metadata/runtime schema separation; domain-based class names; bounded packet validation; preservation
of timestamps; field naming/unit conversion; rollback/idempotency design. Art direction approval
is requested on concrete concept sheets in A, not as a speculative questionnaire now.

Worldgen engineering issue: retain12% ceiling and9.5–12% release sample range. Define the8192-square
sample half-open [-4096,4096),512x512 chunk centers to remove the inclusive-endpoint ambiguity.
Implement deterministic selection, climate filters and anti-clustering, then measure all10 documented
seeds. If it cannot meet the approved target, submit a measured algorithm/coverage tradeoff; do not
raise the cap or invent a second worldgen authority. Missing hyperbox numeric bounds marked
STARTING_VALUE can be authored only within explicit allowed design limits, recording their status.
Umbral ore's light-condition wording remains a discrepancy against File11 section9.3's prohibition
on light-level worldgen; use biome/geology/Y for placement under that higher rule and preserve
ambient darkness as presentation. Do not reinterpret this as a general mob-light prohibition.

## 6. Approved first implementation batch

Batch A1: reliable kernel plus one controlled combat/transaction loop. This is a reusable product
foundation tested in a disposable scene, not replacement product onboarding and not completion ofA–G.

Exact content scope: existing IDs arcanaworld:fire, fire_ember_affinity, fire_spark_slash,
arcana_spear, caustic_spider, raw_verdant, caustic_mushroom_extract and arcana_npc with the
registration_official role; minecraft:string is the explicitly approved loot ingredient.
Component/network identities already defined are preserved; any new identity is listed in the
implementation plan before registration, never guessed here. Other school/player profiles are
explicit test fixtures only and cannot change real player schools or grant Fire automatically.

Implement: one selected bootstrap path; typed player schema/logical clock; mana/combat tag and
one4-tick oriented slash executor/passive; spear's documented reach/close/anti-charge rules;
spider's wall/pounce/acid behavior; a debug-only disposable scene; server intents/rate limits;
real UI state/reject feedback; durable reward/loan receipt recovery where used by the encounter.
Retain OAD-ONBOARDING training restrictions and pending natureEXP routing. Training remains
optional and interaction-started. No forced spawn progression, school reroll or future resonance
cost is added. Natural-spider and tutorial-spider reward policies stay separate.

OAD-CAST-01 fixes release-time geometry shared with animation/VFX. OAD-MASTERY-01 makes
school-specific Mastery mandatory in A1: distinct school Mastery level/EXP/milestone choices,
effective damage/Mana, server-confirmed gain and replay protection, dummy daily budget,
persistent recovery and read-only skill UI state. School/Elemental EXP and Core EXP stay separate.
Owner delegated Mana/EXP balancing only; chosen STARTING_VALUE rules are in the decision log
and current File02 §3.3. No assumed extra cooldown, ICD, reach or box-size bonus.

Production artifacts: compileable common/client source sets, exact JSON/schema mapping and
negative fixtures, newly authored source and original editable spear/spider/NPC
models and materials/icons, slash PNG/mesh composition, attack/move/cast/hit/death animations,
cast/impact/spider/UI sound cues, one GUI/HUD concept sheet and localized messages. Start with
reviewing available editable candidates against these requirements; do not discard them or claim
they pass. No deletion/cutover of old source/assets/saves is included.

| Acceptance test / scene | Concrete expected outcome |
|---|---|
| Boot/build | Java21 build and client compilation succeed; dedicated server loads without client classes; datagen task either runs or is added for the actual produced resources, with result recorded |
| Canonical data | required definitions load; duplicateIDs/unknown school/invalid oriented-box dimensions/unit mismatch fail with file+field; failed reload leaves last valid catalog active |
| Mana/cast boundary | canonical14Mana slash at10Mana rejects without debit/CD/charge/hit; at sufficient mana applies canonical cost/cooldown/range/3-target cap from03, with exactly4-tick startup and server-confirmed hit |
| Mastery and related mechanics | test school-specific levels1/250/500/750/1000, unlocked choices and combined reductions under40%; damage uses File03 formula; retain canonical CD/startup/box/target cap; distinguish base from derived values in UI |
| Mastery progression/recovery | server-confirmed gains once per cast/event, no extra AoE-victim EXP; missed/failed casts0; dummy5% frozen daily budget with tea consuming same cap; persist fractional EXP, receipts and daily accounting across reload/restart/death/dimension; never credit nature School EXP as Mastery |
| Cancel/repeat | death/dimension/disconnect/hardCC before impact produce no late hit; forged/rapid requests cannot bypass cooldown; legitimate consecutive casts have different correlated instances |
| Weapon | spear4.5m reach,20% close penalty below1.8m and25% anti-charge bonus only under documented condition; no client supplied damage accepted; undefined anti-charge classifier is submitted before using a guessed threshold |
| Creature | spider56HP/6.5damage baseline, wall climbing,6m pounce,10m acid and documented armor/slow durations; death settles at most once |
| Tutorial/reward | one owned encounter; retry only after failure; no failed-attempt rewards; independent1raw_verdant50% /1extract35% /1string100% rolls; exactly25 natureEXP once, durable pending receipt when neither school exists |
| Crash/recovery | interrupt operation at prepare, target mutation and commit; restart restores one owned loan, one reward/receipt and correct inventory, with no duplicated debit/grant; ordinary owned spear untouched |
| Lifecycle | ICDs/receipts/ownership survive reconnect/restart/dimension; dead/expired references cleaned; loan restrictions and revocation match the approved decision |
| Client presentation | actual first/third-person motion shows oriented slash/spear/spider/NPC at correct scale/timing; rejected cast has no confirmed impact; no orphan effects after unload/reload; Low preserves essential warnings |
| Multiplayer | two real clients observe the same cast; outsider cannot claim training loot/control loan; disconnect/replay cannot duplicate outcome. If environment/EULA prevents it, report NOT_RUN and keep batch multiplayer gate open |
| Performance/art | record representative tick/frame/budget measurements without extrapolating to20players/100machines; custom assets require separate visual review, not build-derived ART_ACCEPTED |

Before coding A1: record the exact files to add/edit, candidate reuse decisions, the confirmed
component/payload IDs and affected test IDs in this document. Kernel/data/asset concept work does
not need Q1–Q8 resolved. Before activating uncertain anti-charge thresholds or other missing
A1 gameplay detail, get its bounded answer rather than silently adopting existing code.

A1 exit: affected functional/build/runtime gates pass, art review result explicit and actual
multiplayer result recorded independently. If environment blocks a gate, demonstrate the runnable
partial outcome and continue independent work without calling it fully accepted. Next batch
broadens cast primitives/remaining basic schools and real citizen awakening onceQ1/Q2 are answered.

## Owner approval and active implementation

Owner approved architecture, roadmap A–G, concurrent production and A1 scope on 2026-12-17;
OAD-DEVELOPMENT-01 records the mandatory adjustments. Q1–Q8 remain open except explicitly scoped
subsequent answers. Do not ask for another plan approval. Fire remains an opt-in test fixture.
No commit/push. Work is on `remake/r2-foundation`, base HEAD
`8e24a7bd2d8b53fd2d3f07806089ab99d20dd6a0`; preserve unrelated dirty files and Owner deletions.

Task trace: new product kernel and spear behavior. Sources: File02 §4.1 mana cost;
File03 Fire/Spark Slash entries; File04 §3.3 item195 and §4 tier2 durability; File05 item195;
OAD-DEVELOPMENT-01 and OAD-SPEAR-01. MUST keep canonical costs/units, server-only attack intent,
target-specific +25%, <1.8m -20%, 4.5m reach, no extra stun/cancellation, no default Fire grant.
Dependencies: new Fabric/Java21 bootstrap; AI must explicitly begin/end a charge or pounce.
Implementation files: `product/src/main/java/com/arcanaworld/{combat,equipment,mana,magic,persistence}`,
new main/client entrypoints, mod/mixin descriptors and original resources under `product/`.
Registry item remains `arcanaworld:arcana_spear`; new technical attribute modifier identity
`arcanaworld:spear_reach` is an equipment modifier, not a new gameplay/content ID or packet.
Resource reload listener `arcanaworld:skills` loads File03-derived JSON only; it grants no school.
Attack-window tokens are transient UUIDs; they are not persistent registry identities.
Acceptance: both attack kinds, exact window boundaries, wrong target, interrupt, stale AI-stop
callback and absence of intent; build and real runtime hit behavior are separate gates.

Documentation consolidation implemented: all seven duplicate pairs were SHA256-identical before
removal; `docs/schemas` is canonical. Backup `build/documentation-backup/schemas-before-consolidation-20261217.zip`
SHA256 `E98B0802D1DEB12CC179B4A42710387A6CDD3B3ACCF2278227D6F2210BAC5C38`.
Current integrated/VFX consumers point to current sources. Historical unavailable Remake
contracts supply no new requirements. Validator no longer requires or recreates sixteen deleted
mirrors. Scoped validator (seven original catalog schemas plus the runtime slash schema) and four
regression tests pass; this does not prove semantic completeness
or full JSON Schema runtime-data compliance. No external jsonschema package is available here.

New `product/` is written independently; no legacy implementation or asset import. Implemented
so far: bootstrap, pure mana/cast contracts, shared server Charge/Pounce window and spear damage
hook, ordinary-hit spear wear, append-only durable operation journal, typed slash catalog and
atomic publication after reload validation. Slash input is generated directly from File03 §3.4
by `product/tools/import_skill_spec.py`: only field aliases and parameter-status metadata change.
Wrong-school/duplicate-ID/type/unit/geometry failures retain the previous valid catalog.
Art: original spear model/texture/editable bbmodel, UI/HUD/spear/spider/official concept sheet,
32x16 ribbon, four-frame 16x16 impact material and four synthesized mono PCM audio sources.
No Vorbis encoder found on PATH or in checked Python audio modules; sound registration/export
is pending. These are partial A1 deliverables; they do not substitute for spider/NPC rigs or animation.
The journal is not an atomic inventory/reward protocol; the pure cast is not yet the networked
oriented-hitbox executor. Spear tier2 ordinary wear is implemented; automatic tier3+ broken-state
protection does not apply without eternal_temper (File04 §3.5). In-game combat gates remain open.
No art acceptance is implied by generated files or concepts.

Latest product `test build` passed: twenty-two Java tests, zero failures (attack state3, cast3,
contracts4, catalog3, Mastery/geometry6, Mastery persistence3). A dependency error `package com.google.gson does not exist` in test compile
was fixed by declaring the provided Gson compile/test dependency. No old test result is used.
One mistakenly root-scoped build was aborted after compileJava; it is not product evidence and
did not launch legacy gameplay. All subsequent Gradle commands use explicit `-p D:/rpg-mod/product`.
Client loaded Fabric/bootstrap/resources, but computer-use list_apps/list_windows returned no
Minecraft window; no in-world visual or hit evidence. The later client log records
`Failed to get padding: 0x88890004`, `Audio device was lost!`, and
`java.lang.IllegalStateException: Failed to open OpenAL device`; client was stopped.
Dedicated server loaded the new entrypoint and stopped at EULA (`eula=false`); initial missing
server.properties generated normal defaults, not a running-world PASS. Multiplayer:
BLOCKED_ENVIRONMENT. Runtime combat/performance: NOT_RUN. Art: ART_REVIEW_PENDING.

Current Mastery/geometry implementation: `combat/OrientedBox` uses horizontal separating-axis
intersection after a tight AABB broadphase; `CastRelease` freezes the server transform and limits
target claims. `EffectiveSkill` requires an explicit matching-school Mastery profile, reads skill
scaling caps, and supplies derived stats plus Mastery to future UI. `SchoolMastery` retains
level/milli-EXP/choices and threshold-based automatic advancement. `MasteryAwards` records
per-cast hit/reaction/dummy receipts and frozen daily budget. `PersistentMastery` publishes only
after `MasteryStore` forces and atomically replaces a schema221 checksummed snapshot; write
failure leaves the in-memory committed state unchanged, damaged input is retained. New tests
exercise reopen/replay, fractional tea gain, daily rollback and failed-write/corrupt-input paths.
These are pure/service tests, not proof of Minecraft entity lifecycle integration or power-loss
behavior of the physical drive. No old player save has been opened or migrated. Receipt retention
and per-cast snapshot-write cost need profiling/compaction before broad multiplayer acceptance.
Balance tuning is `product/src/main/resources/data/arcanaworld/progression/mastery_balance.json`,
loaded at startup; no live-tuning reload is claimed. Other perk effects, player allocation UI,
Core/Elemental dual-gate and actual hostile-hit eligibility still need their game integration.

Continuation: no Owner answers remain pending for the submitted hitbox/Mastery questions.
Next wire `CastState` → release-time `CastRelease` → bounded nearest-target scan/damage/Burn,
with actual server actor gates and source-specific modifiers; feed one release snapshot to
confirmed animation/VFX and HUD including Mastery. Award via `PersistentMastery` only from
confirmed eligible server events. Then connect AI windows to pounce, full player lifecycle,
owned encounter and loan/inventory settlement. Mastery service files are not a substitute for
the aggregate inventory transaction protocol; runtime scene, actual multiplayer, art and
performance gates remain open. Use only task-relevant current docs; do not restart intake.
Pounce/acid AI cadence and motion parameters still need their scoped design review before AI
activation; do not invent missing balance values or retrieve removed contracts. Produce spider/NPC
rig/animations and audio export alongside mechanics. No repeated intake or further plan approval.
Rollback only the exact new-product files and reviewed documentation hunks if needed; preserve
Owner changes. Duplicate-schema rollback is available from the named backup, but do not reinstate
dual authorities as a normal workflow. No commit/push has been performed.
## Current source fingerprints

Historical intake fingerprints below record the inspected pre-implementation revision, not
current hashes or semantic verification. Removed duplicate schema paths remain historical evidence.
- `docs/integrated_rework/00_MASTER_INDEX.md` — `af9405b40f60da99978f6296e0def2b8ef59471ae1c9d662cb0777195bb274de`
- `docs/integrated_rework/01_GAME_LORE_AND_WORLD_SETTING.md` — `77fcb0d1ffbcc7803e6277405e836ce1625aa83aaf159a5c4fd859429a3dd067`
- `docs/integrated_rework/02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md` — `7a5afb34616bba78fac6e9e6aeb067ac5aeb1b6d1c130c5cf70583bd3e0bb0f6`
- `docs/integrated_rework/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md` — `d3e6bc864cfd50085f16af2a7a756ce957ca464694c9d770e305a04e124e8544`
- `docs/integrated_rework/04_WEAPONS_TOOLS_FORGING_ENCHANTING.md` — `a9aaea67d21aabae911f141ca00f27261e19a5fd8b2c2765c1720b7209ae6246`
- `docs/integrated_rework/05_MATERIALS_AND_ITEM_CATALOG.md` — `487ba76bb18d22c27f2e91d3e988b9e09aef6199cce59a004e24754c4c0f9f23`
- `docs/integrated_rework/06_BLOCKS_AND_MAGITECH_MACHINES.md` — `b76bcb565c3a1edec5aa457d9d3213733c88e7505a17699df9a7dc922b980b14`
- `docs/integrated_rework/07_STRUCTURES_AND_WORLDGEN.md` — `dc1091a51dad3bceaaa88cc86bad7781b4ef27965afa01b234546e968b92c817`
- `docs/integrated_rework/08_ENTITIES_MOBS_AND_BEAST_TAMING.md` — `80acc72377037bf55f12623dba7e39c21c9d488393126c6a849b4fe728d7c3c6`
- `docs/integrated_rework/09_PROFESSIONS_AND_SKILL_TREES.md` — `ccbf5f43562a6916674c6867b3a9b7647dbc4352075a05ee84d2bbb4a418ade9`
- `docs/integrated_rework/10_BIOMES_CATALOG.md` — `774b72001e7e80faffd77cbf185b2baf159dae70a676f9bccd23d06e05ed2ca1`
- `docs/integrated_rework/11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` — `9ad318a16c7d5398e0261b925cb9294e150c1e40d0f6584733d32e437f57e177`
- `docs/integrated_rework/DESIGN_DECISION_LOG.md` — `d1b478e0b5a37de9232bd9dbbef142deb7647020dd04e9b9be353f8ea009203d`
- `docs/integrated_rework/DOCUMENT_AUDIT.md` — `0263a6862c5012ac94d0e9ded86964d8bf26f2d30863ee687691d819520329b9`
- `docs/integrated_rework/DOCUMENT_VALIDATION_REPORT.md` — `97ee408e95fb64cce0a040a1a1c1c1379a31f4f73822936677c3c25836ad4947`
- `docs/integrated_rework/schemas/biome.schema.json` — `254423d9d8f0ef37625cd9d16459a747d9054e30360aff94be1a90477e9e0528`
- `docs/integrated_rework/schemas/entity.schema.json` — `0ccf520252875262d491f5d5b9efc454a470f578d5c4d062e1aaefaa9d020fc3`
- `docs/integrated_rework/schemas/infusion_catalog.schema.json` — `2acc2b99a1af506c4067c4a2bbdbceb593a141550ede4a96ebb2d13e4850537f`
- `docs/integrated_rework/schemas/item.schema.json` — `846ba34de4f87c72577f020737497a8322a928ffdc8454f370a02d389188eb09`
- `docs/integrated_rework/schemas/machine.schema.json` — `84947d5fd0f48854732f0a3db84e6670c2295d6661baa9d60a136888dd8ff5d2`
- `docs/integrated_rework/schemas/skill.schema.json` — `b27a3301ad1628eca5b8141c73d9630cc65457f9a2e7edb8423923b3082e9b00`
- `docs/integrated_rework/schemas/structure.schema.json` — `a40eb5b5d523437e2760b0f4d92bad8beee97ea834b1d84685ce9dee58a630ff`
- `docs/integrated_rework/scripts/validate_docs.py` — `fda8591d107bf41401fa43fcbf9f9594f873d4cffac6b6b977872e0ecc61b1e3`
- `docs/integrated_rework/SYSTEM_ARCHITECTURE.md` — `c1b54d830b11979112cfd08f7e1795182911d967ef11e67096a9bbafb27171cd`
- `docs/schemas/biome.schema.json` — `254423d9d8f0ef37625cd9d16459a747d9054e30360aff94be1a90477e9e0528`
- `docs/schemas/entity.schema.json` — `0ccf520252875262d491f5d5b9efc454a470f578d5c4d062e1aaefaa9d020fc3`
- `docs/schemas/infusion_catalog.schema.json` — `2acc2b99a1af506c4067c4a2bbdbceb593a141550ede4a96ebb2d13e4850537f`
- `docs/schemas/item.schema.json` — `846ba34de4f87c72577f020737497a8322a928ffdc8454f370a02d389188eb09`
- `docs/schemas/machine.schema.json` — `84947d5fd0f48854732f0a3db84e6670c2295d6661baa9d60a136888dd8ff5d2`
- `docs/schemas/skill.schema.json` — `b27a3301ad1628eca5b8141c73d9630cc65457f9a2e7edb8423923b3082e9b00`
- `docs/schemas/structure.schema.json` — `a40eb5b5d523437e2760b0f4d92bad8beee97ea834b1d84685ce9dee58a630ff`
- `docs/vfx/VFX_ARCHITECTURE.md` — `4c8d005116f76115c8836f1f857a86199e696cdcfcb949c44e1d635bbf3b44fa`
- `docs/vfx/VFX_ART_DIRECTION.md` — `7048bad1fa5419ad410a5584a4aec196b2b193d9f21598a2ad71dfef75126980`
- `docs/vfx/VFX_DDP_CAST_CORRELATION.md` — `9990b2812551fab75710fd5d9f26e5c754d9d6b46acce78ad4dd62ee6a3a9848`
- `docs/vfx/VFX_IMPLEMENTATION_STATUS.md` — `48bd5923ec41ceda50d4dbbb101a32073809ad73665018752d3d95c1ad8ad51f`
- `docs/vfx/VFX_MULTIPLAYER_VALIDATION.md` — `ea4bbf8658e43168148bab3b7b6e4242b9dc6f3464af95655c2b4dd496e55b97`
- `docs/vfx/VFX_PARTICLE_BUDGET.md` — `0b3a8f5eb86613aff62db6381835d2c6ea3284df33a7dc5d087108458a9f726c`
- `docs/vfx/VFX_PERFORMANCE_BASELINE.md` — `2ecaa827d41f984e14a6fdd044d449c145b1d2830021beefda14e88b29eb288a`
- `docs/vfx/VFX_PHASE_0_AUDIT.md` — `b4ebcc2fe200f1465ccc258d74f84431aa3c7b1edd206d9fffb173a90eb501c1`
- `docs/vfx/VFX_PHASE_1_1_HARDENING.md` — `84d6fe8dbe8f46294c76459c670f7d0b98c16072fd1f83285d723d51fb860184`
- `docs/vfx/VFX_PHASE_1_IMPLEMENTATION.md` — `24360e890925f0cacd21b4ec8a9f90d2325a53d7d6a59684daffc8305a771931`
- `docs/vfx/VFX_PHASE_2_1_RUNTIME_VALIDATION.md` — `67bb006fd4e9de8096401455959d97e2e8019be4032ad04ca642efa7ed272be1`
- `docs/vfx/VFX_PHASE_2_VERTICAL_SLICE.md` — `3442d3ba92413d30eb341b9e53477581e8d1bfbd1ec8b16b9c0427f7fd6418e0`
- `docs/vfx/VFX_QUALITY_PRESETS.md` — `b3e4f8a889a4b41627616eea4994334dd538dadbbd2a8b58b4ba92db6a540a27`
- `docs/vfx/VFX_RUNTIME_EVIDENCE_INDEX.md` — `d110f872de62a08785aa2670cdd75a6311f9dd58e954aa0dce1251d48347bac4`
- `docs/vfx/VFX_RUNTIME_QA_GUIDE.md` — `20dd890c28cfbfbe07f5beff06cd51e04978b1630053130734e7ae794cf43a45`
- `docs/vfx/VFX_SKILL_COVERAGE.md` — `2eddb9296ad4a34e5a5c000d576e3507ebb2ef7ed36cedf63910bad835734f4c`
- `docs/vfx/VFX_TEST_MATRIX.md` — `50b35abbda603934fad2d002e7158a2acef3ee7a5bdc19fd49edd1819f60b9b9`
- `docs/vfx/VFX_VERTICAL_SLICE_PLAN.md` — `6b1bb9ec3c7cd2a3459f0139ba7b00ae15219aa63910512c4ce5eb0a57863339`
- `docs/vfx/VFX_VISUAL_ACCEPTANCE_REPORT.md` — `768f4919e968ddb6b412fcc7d9cbddbdcd117ae06297e01761cd903aff710e10`


## Paused implementation checkpoint — 2026-12-18

Latest work since the previous light compile is UNCOMPILED / NOT_RUNTIME_VERIFIED. It adds
68 numeric per-ID spell programs (author_spell_programs.py), a full-catalog cast path via
SpellRuntime/SpellCast/SpellShapes, scheduled ownership/projectiles/zones via SpellTasks,
reaction/damage/status application in SpellCombat, persistent cast attribution for DoT,
SpellProgress receipts, SpellAilments, attached SpellLinks for Paradox/Epidemic/Tether,
CombatConditions, damage-layer helpers/mixins and native SpellPassives. ArcanaServer.cast
now delegates to the new runtime; the old Spark-only path remains preserved but unused.
OAD-SPELL-EXECUTION-01 records the latest Owner approvals. TemporaryConstructBlock/Entity/
Constructs add the approved technical construct and a prepare-before-mutation undo journal.

Presentation boundary: new SpellVisualPayload/SpellVisuals send UUID-correlated snapshots,
but the NEW payload still has NO client receiver/renderer. Do not claim68 VFX. Existing
Spark VFX/assets remain present; they are not yet connected to the new cast stream. The67
other skills still need actual renderer/motion/material/audio work. The previously authored
68 skill/17 passive/11 status icons are UI assets, not world VFX or art acceptance.

Known unfinished integration/correctness work at pause:
- Register the new Living/PlayerDamageLayers, PassiveDamageEvents and PlayerAirControl
  mixins; current mixin descriptor does not list them. Finish native shield/rescue wiring.
- Run ONE light compile repair pass for the new code (no test/game loop at pause). Resolve
  any SDK/import errors before claiming compilation. The earlier compile PASS below is old.
- Correct timed damage/CC edge cases: Tether's70-tick fractional tail; Fire DoT final refresh;
  repeated Freeze/control on secondary pulses; repeated Boss DR in continuous fields;
  Grounded cleanup when leaving/ending the field; pull strength must apply per tick.
- Prevent stale/offline caster objects from recreating an online session or overwriting
  offline Mastery settlement. Wire Chrono's charge/refund and full Mastery/perk integration.
- Batch temporary-construct journal flushes (do not fsync on unrelated chunk unloads),
  verify cast ownership during undo, protection, FIFO24 and crash/chunk recovery.
- Complete exact per-ID collision/geometry and mobility constraints, unique68 VFX/SFX/
  animations/materials and full-group acceptance. Numeric data/dispatch are not proof of
  complete behaviors. No new runtime, multiplayer, art or performance results exist.

Training auto-placement/interaction is now guarded by arcanaworld.developmentTraining;
it is off by default. Paused training sources and registry/save identities are preserved.
Spell armor now reads the unrounded armor attribute. No Minecraft/EULA/save manipulation,
global audit, legacy import or full test run was performed during this continuation.
Resume from these exact implementation gaps after Owner resumes work. Do not use the old
Spark acceptance report to validate this new pipeline.

### Earlier foundation state (before the uncompiled continuation)

Continuation trace: connect ALL68 numeric per-ID programs to native cast execution and
per-ID VFX/SFX, using File03 §§2–7, File02 §§3–5, File04 §2, File08 §2.2 and current VFX art/
budget contracts. OAD-SPELL-EXECUTION-01 resolves the latest imminent details. No single-skill
acceptance loop. Preserve original identities; isolate paused training auto-placement.

Full-product source implementation has started in product; the training slice remains paused.
Current code: complete typed17/68/17 catalog imported directly from File03, strict reload
validation and dual unlock gates; shared cast lifecycle/refund and pulse-hit receipts; bounded
box/sphere/cylinder/cone targeting;11 native status registrations with entity persistence/control
hooks; six reaction reducers;17-school passive reducers and saved stance/charge/ICD state;
school/stance packet validation and delta-only player sync; school/Mastery/skill interface.
SpellDamage and its armor adapter preserve normal armor handling while allowing scheduled
multi-hit pulses instead of dropping them to Vanilla hurt frames. ProjectileFlight implements
linear motion, lifetime/unloaded-chunk safeguards and the specified gravity/time interactions.
OAD-MAGIC-BALANCE-01 is approved; its scoped STARTING_VALUE choices live in magic/balance.json.

Important boundary: this is PARTIAL LOGIC, not a completed magic group. The catalog's per-ID
geometry/damage/behavior text is preserved, not yet converted into all numeric executable
programs. Only the existing Spark executor remains connected to the cast bridge; other IDs
explicitly reject before debit instead of falling back to Spark. The passive/reaction reducers,
projectile primitive and specialized BloodTether/DamageEcho helpers are not all connected to
Minecraft effects. Old Pending/CastState and the old Burn map still need migration into the
shared pipeline. Owner-bound projectile/zone/temp-block budgets, temporary-block undo, every
distinct executor, full fatal-chain integration, tracking-player stance visuals and full-group
Mastery branch behavior remain unfinished. BloodTether cap scope and DamageEcho ceiling scope
must be selected from their explicit policies when resolved from SSOT; do not silently pick one.
Other unspecified per-skill geometry/PvP/branch behavior remains explicit until its implementation
requires a decision; the latest delegation covers only the parameters named in that decision.

Assets produced:68 original active icons,17 passive compositions and11 status compositions,
editable pixel-vector JSON plus PNG, with provenance in product/art_source/magic_icons.
Vietnamese/English labels and a skill interface consume server-owned state. All art is candidate;
this does not establish VFX/models/animation/audio completion or Minecraft visual acceptance.
MagicMechanicsTest has10 prepared group-mechanics cases, not68-skill acceptance. Light compile
checks are permitted by the full-product instruction; no full test task or Minecraft run was
started. No runtime/multiplayer/art/performance PASS is inferred. No EULA acceptance or commit/push.
Latest light check: Gradle8.10.2 -p D:/rpg-mod/product --no-daemon compileJava compileClientJava
compileTestJava PASS (Java21). This compiled main/client and test sources; it did NOT run test,
build or runClient. Fixed a compile boundary by making ProjectileFlight's vector independent
of Minecraft; no Minecraft dependencies were added to the unit-test classpath.

Known integration follow-ups: use the unrounded native armor attribute when composing Acid
and SpellDamage penetration, rather than losing fractions through getArmor's integer input.
The paused training/NPC hooks are still present in ArcanaWorld; isolate their automatic
placement before any skill-group runtime launch, without deleting their code or touching IDs/
saves. No NPC/spider renderer acceptance exists. Do not let that paused slice become a new
implementation detour or a prerequisite art batch for the full skill work.

Continue with numeric per-ID executable definitions and the native projectile/zone/temporary-
block adapters using these primitives, then connect all passive/reaction/persistence/UI effects.
Do not restart design intake, create another generic framework, resume training or validate one
skill at a time. Preserve the full skill-group target and proceed into remaining product groups
by dependencies after the actual group implementation and focused acceptance campaign.

## Historical implementation evidence — 2026-12-17

Owner workflow correction: stop per-change Minecraft relaunches. The 2026-12-18 production
order above defines large domain/catalog groups, not a small cross-domain combat slice.
All future test launches are muted (null audio backend + in-game master volume0), never system
volume changes. Current focus is the full skill group. Combat/training work below is paused
historical work-in-progress, not the next task or current validation target.

The cast bridge now ran in a real client/integrated singleplayer server:17 grouped checks
passed, including four-tick startup, three targets, Mastery-scaled damage,20-intent burst,
miss/Freeze/death/dimension/disconnect/world-reopen. Original OGG/Vorbis cues were exported
and loaded with DirectSound; no OpenAL failure in that run. This is not two-client acceptance.
Latest prior evidence is product/build/runtime/client-integration.json and real screenshots
under product/run-client/screenshots. Later mute/workflow edits are not validated yet.

Paused slice trace: File08 §§3.1–3.2, File05 items010/154, OAD-SPEAR-01 and OAD-ONBOARDING-01.
Exact entities/items:caustic_spider, arcana_npc, raw_verdant, caustic_mushroom_extract, arcana_spear.
Technical acid-projectile identity:arcanaworld:caustic_acid_projectile. Ordinary attack24 ticks,
Typed loan component identity:arcanaworld:training_loan; native player-inventory receipt key:
arcanaworld:inventory_receipts. Both are new-product technical storage contracts; borrowed and
owned weapons keep the same canonical arcana_spear item ID. Deferred training Mastery is only
settled on victory; failure discards unearned attempt awards, preserving previously earned Mastery.
special telegraph16 ticks, pounce cooldown160 ticks and acid cooldown240 ticks are selected
within File08 §3.2's explicit20–30 /12–20 /160–320 tick ranges. Keep them data-driven.
Pounce motion uses native jump/gravity physics to reach a locked target within6m. Acid has no
invented direct damage: only the specified15% armor reduction and40% slow for70 ticks.
No worldgen/natural spawn distribution or awakening weights are invented. New content remains
WORK_IN_PROGRESS/NOT_VALIDATED until the grouped gate; registry presence is not completion.

Continuation after Owner's testing correction: implemented new-product Caustic Spider FSM,
shared pounce intent, acid debuff/projectile, materials and natural loot definitions; added
typed loan policies, native inventory receipts/save confirmation, training state/reward
settlement, optional official interaction and persistent placement. Victory rolls persist
before delivery; training-only Mastery waits for victory; failures discard unearned awards.
Prepared encounters persist dimension/anchor/UUID and wait for native entity loading before
spawn recovery. ACTIVE missing/unloaded creatures are never blindly respawned. Native inventory
confirmation compares both receipt and inventory NBT, rather than trusting a void save call.
None of these additions has been compiled or tested yet. Earlier cast-bridge PASS is historical
evidence only for that earlier implementation. No Minecraft run since the workflow correction.
Mute now also applies to development-client ticks, alongside the launcher's null backend.

This slice is PAUSED by the 2026-12-18 clarification. Preserve its unfinished code; do not
continue recovery cleanup, entity art, translations or validation for this slice now. Offline/
unloaded encounter recovery and inventory/reward/loan acceptance remain unresolved. Resume
with the full skill group above, not another Spark-only pass. No art/multiplayer/performance
acceptance claimed; canonical catalog IDs alone do not establish implemented behavior.

Active task trace (Minecraft integration): File02 §§3,4.1–4.2,6/death; File03 §3.4,
Fire/Burn and §7; SYSTEM_ARCHITECTURE §§5–7; OAD-CAST-01/OAD-MASTERY-01. Implement server
intent→durable mana/CD→four-tick release snapshot→bounded oriented scan→damage/Burn→Mastery;
sync derived skill/Mastery state to a custom HUD. Preserve no automatic Fire awakening,
dual gates, ten cast intents/second, ten-tick failure throttle, cancel on lifecycle/hard CC.
Files: new player state/store/runtime, networking, client HUD/world renderer and dev launcher
under product; entrypoint/mixin wiring and affected tests. No legacy import.
Existing packet IDs c2s_cast_active_skill / s2c_sync_player_arcana retain their declared fields.
Additive technical ID arcanaworld:s2c_cast_release carries UUID cast/caster, dimension and frozen
box/hit positions; it does not rename/change the existing five-field procedural-VFX packet.
This implements OAD-CAST-01 without source-UUID-as-cast-ID heuristics. Runtime profile is schema221
under the current world's arcanaworld/players; no legacy save migration. Add an opt-in fixture
command, not production awakening. OpenAL selection is process-local; null backend, if needed,
permits gameplay testing but never establishes sound acceptance. EULA remains untouched.

Command: Gradle8.10.2 -p D:/rpg-mod/product test build; Java21;22 Java tests with0 failures.
Scoped document validator and4 regression tests PASS. No actual multiplayer, in-world combat,
Mastery lifecycle or art acceptance is inferred. Dedicated EULA remains false; client OpenAL
error and missing targetable window remain environment limitations. Generated wrapper is new
from Gradle task, not copied from the old project. No commit/push or old save mutation.

- product/build/libs/arcanaworld-0.1.0.jar: 4082fe49a5a13b5c4fc438e6d3596d83ad747af6df35e6946597e042cbc20a23
- docs/integrated_rework/02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md: 2e84d62f729ff64748c807b08b0d7bd9f19824e984db7999e51cef829665c1bd
- docs/integrated_rework/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md: d0087431c26c851f4a8df7425026f77df8b2dac541987356725240fc4574cf8b
- docs/integrated_rework/04_WEAPONS_TOOLS_FORGING_ENCHANTING.md: 7370efd55b47e26f87f9a44733ee4f0ff95f8908ff91e7231f07f1ec7c4db53a
- docs/integrated_rework/DESIGN_DECISION_LOG.md: 2ad757cdaeda0130583eb5af77f73bad6d25adbd8812c5c96e9aaa6365ee971a
- product/src/main/resources/data/arcanaworld/progression/mastery_balance.json: fee1bb89b1f6e59631dce94a50896fd6d1fc11fa09ab979a1edc4c50b87cc0a3

## Product skill conformance and Owner playtest checkpoint

Continuation on `codex/skill-doc-conformance-20261218` from `a2aff57`, with the original checkpoint and `main` unchanged. Authority: File 03 §2, §3.2, §5–§9; File 02 §6.2; OAD-SPELL-EXECUTION-01; VFX art direction. No new registry, packet, or save IDs.

- Static audit: 17 schools / 68 unique active IDs and 60 execution labels; all dispatch, and all 68 cast-times, Mana costs and cooldowns match File 03. This is not 68 behavioral passes. The 17 passives/Mastery rules were reviewed separately from active coverage.
- Resolved this batch: independent Meteor descent and collision-triggered impact; contact-only Glacial Wall damage without replacing occupied cells; Pylon Grid entry Slow; Crimson Dragon lateral displacement; Sword Storm repeats during the existing three-second window without increasing its 11 secondary damage. Sword Storm quick pulses use a 20-tick STARTING_VALUE spacing. Meteor fall starts one authored blast radius above its marked point, using the existing base projectile speed (STARTING_VALUE). Light's existing persisted passive now runs at the native pre-Totem lethal check; the complete Phoenix and Vanilla chain remains unverified.
- Original product Java VFX + drawn textures + bounded Minecraft particles: Meteor, Glacial Wall, Pylon Grid, Crimson Dragon and Sword Storm only. The four temporary construct styles have original block textures and model references. No blanket fallback is counted as art; neither screen art nor all other skill effects are claimed complete.
- Verification: Java 21 compiled the product's main and client sources directly with remapped Minecraft 1.21.1 and Fabric API; 44 product JUnit tests passed. Verified deterministic regeneration of five VFX textures and four temporary block textures. Gradle/Loom assembly, Mixin application, actual gameplay, motion, art, multiplayer and performance are not verified by these checks. No game was launched.

### Owner's singleplayer check (new disposable world)

Use the separate branch. From `product/`, use JDK 21 and `gradlew.bat runClient` (development fixtures enabled there). In a fresh test world with cheats enabled, use `/arcana_fixture school fire` (or `ice`, `lightning`, `blood`, `metal`, `light`, or any other school ID without the namespace). It grants all four slots **only** in an explicit development fixture and refuses existing non-fixture progression. Bind the cast keys in Controls and use normal inputs. Do not use this fixture to certify awakening/economy.

| School | Observe through normal cast input |
| --- | --- |
| Fire | Telegraph → distinguishable meteor descent → one impact → bounded burned terrain. Interrupt during windup and repeat under a roof / near unloaded terrain. |
| Ice | Damage only on legal wall contact, no block placed through occupied targets or protected containers; original terrain returns. |
| Lightning | Enter grid from outside, leave and re-enter. Check the Slow boundary separately from periodic damage and visual grid footprint. |
| Blood | Cast down the center between two foes; both should move sideways away from the sweep line. Check one fixed heal on a valid hit. |
| Metal | First hit, three rotating damage pulses, no damage after expiry; keep the approved total damage. |
| Light | A combat-lethal hit returns 10% max HP, not invulnerability. Confirm the ICD survives relog and that other rescue sources are not consumed on the successful Light hit; Void and kill bypass it. |

Keep the full group gate open: remaining per-ID corner cases (e.g. Entropy Bolt's transformation, Colossus sequencing), unverified Mastery choice/respec and cross-source rescue integration, and the other active skills' native VFX/SFX/art and runtime behavior. Do not merge based on this checkpoint alone.

### Owner playtest follow-up: HUD and Fire release feedback

The owner reproduced an invisible cast and an unreadable HUD in a real product singleplayer session. The logs show a Fire fixture and inbound spell-visual packets; they do not show an exception during those casts or prove a mob took damage. The client lacked renderers for the three normal Fire skills, and the old HUD displayed a single Spark Slash cooldown even when the player pressed a different slot.

This follow-up displays all four server-confirmed slots, their icons, key labels, lock state, Mana/cooldown and a short result for windup, release, rejection or interruption. The independent reticle marker requires a server-confirmed target hit. Added original Java + custom textures + bounded native accents for Spark Slash, Thermal Vortex and Serpent Surge, and aligned the existing Meteor channel with those cues. The skill book uses the same live data. No balancing, IDs, save schema or default keyboard bindings changed.

Re-test on the dedicated product worktree: grant the Fire fixture, bind the missing slots in Controls, then use slot 2 (default R) aimed at nearby ground; look for the Vortex ring and the slot's own timer. Try Spark facing a mob within four blocks and then facing empty space: visually release both times, but the hit marker only appears on a confirmed hit. Compare Serpent impact and Meteor warning; open Skill Interface at a small window size. Build evidence: direct Java 21 compile of all 121 main/client files and 44 existing unit tests. No local Minecraft run of this follow-up; remaining schools do not all have native authored effects.

### Owner visual references: GUI kit and canonical Fire silhouettes

The GUI board provides art direction, not literal texture pixels or new gameplay. The original 12-sprite Obsidian/Amethyst GUI kit uses a restrained gold bevel, violet selection, a separate crest, and native nine-slice sizing. The current HUD and Skill Book use it; character, machine, NPC and world screens can reuse it but are not implemented by that asset change.

The Fire showcase provides windup, travel and impact cues for the existing catalog. Spark Slash uses the hot crescent plus a separate confirmed-hit flash. Thermal Vortex uses the visible rune footprint and rotating flame columns. Serpent Surge keeps its native projectile and ring burst: the reference's bolt and dash streak are treated as movement/impact styling, not new spells or player mobility. Meteor Cataclysm keeps the server warning → fall → impact sequence, adding authored runes and pillars. Stronger Burns retain their source and expiry when a weaker Ember proc lands. No IDs, damage values, costs, cooldowns, or hitboxes changed.

Evidence: Java 21 type-checked 122 server/client source files against Minecraft 1.21.1 and Fabric; 45 product JUnit tests passed, including the stronger-Burn deadline. Asset previews are PNG sheets, not screenshots or visual approval. The Owner's in-game check is still required for motion, visibility and alignment.

## Presentation refinement — Owner request 2026-12-18

Goal: improve the full skill family rendering and the shared product GUI/HUD on main 992e5bd.
SSOT: current D:/rpg-mod/docs File03 §§5/7, File11 presentation constraints, VFX_ART_DIRECTION, VFX_PARTICLE_BUDGET and VFX_QUALITY_PRESETS. Preserve school silhouettes, server release/impact transforms, essential telegraphs, all gameplay values/IDs, vanilla HUD and actual synchronized progression. Explicit Owner request authorizes improving current main product sources and original asset authoring. Prior gameplay review findings remain open and outside this visual change.

Deliver: layered material strokes with low-detail fallback, bounded school-specific impact accents, original UI sprites/crests, refined shared frame/buttons/cards, readable live skill rows, HUD and wheel. Verify client compilation, authored sprite outputs and one grouped muted Minecraft inspection; keep runtime/art/multiplayer/performance evidence distinct. No EULA, legacy reuse, commit or push.

Presentation evidence: client compilation PASS; 10 scoped HUD layout/catalog/presentation resource tests PASS. Native normal-singleplayer run completed scene 74 (6 UI scenes + 68 C2S cast requests), saved 91 original framebuffer PNGs under `product/run-client/screenshots/presentation-*.png`, and shut down with all dimensions saved. OpenAL reports No Output. No new render/effect exceptions appeared; pre-existing missing data-fixer/model/sound warnings remain. Inspected Character, live skill book, Grimoire, services, breakthrough and representative Fire/Water/Lightning/Metal frames. The common styling renders and original school crest loads. Fixed third-person timing misses or obscures some short/remote effects and a Vanilla tutorial toast obscures part of some captures; request count is NOT proof of 68 successful hits or full animation/art acceptance. Manual navigation, Vietnamese/narrow viewport coverage, actual multiplayer and performance acceptance remain pending. Windows UI tools both returned Transport closed; native framebuffer capture provided real images without local VFX injection. Earlier baseline test failure (5 AffinityPoisonTest classpath errors) remains outside this change. No gameplay fixes or balance changes were made.

Packaging: Java21 `assemble` PASS (remapJar/remapSourcesJar completed); distributable `product/build/libs/arcanaworld-0.1.0.jar` is 1,386,424 bytes. `git diff --check` PASS. Source remains uncommitted on codex/presentation-refinement at C:/Users/User/.codex/worktrees/review-main/rpg-mod. No push; original D:/rpg-mod workspace and prior test saves preserved. Desktop attach retry also returned Transport closed, so use the explicit worktree path.

### Voxel Anime Fantasy presentation
File03 sections 4-6, VFX art direction and Owner brief: 68 spells, 17 innates, server-driven cues, passive HUD, pixel UI and targeting. Preserve cast timing and combat. Group validation via HUD tests, client build and muted Minecraft motion samples. Owner approved hold/release for timed point spells and a non-Esc cancel key. X is remappable. 110 native screenshots (motion-*.png) from one muted integrated session cover UI, a local aim sample and timed cast samples including 17 Ultimates. OpenAL No Output, shutdown clean. After inspection corrected unbound labels and camera occlusion, added solid forms, accents and new final mixes. These changes supersede the previous packaging note. Final in-game appearance, physical input, audio, multiplayer and performance remain unaccepted. Owner requested publication to main.

### Magitech integration on main
Owner requested UI, authored art and VFX from the local checkpoint only. Keep main hold/release, X cancel and existing wall placement. File03 skills and passives, VFX art and particle constraints apply. Preserve the current cast, targeting, progression and per-school sound paths. Compare client packaging, HUD/layout and catalog checks plus grouped muted integrated-world captures. Manual keys, multiplayer, audio mix and art signoff remain separate.
