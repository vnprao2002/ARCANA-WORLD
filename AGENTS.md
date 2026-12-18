# ARCANA WORLD development rules

## Current project mandate

The Owner started a new development effort on 2026-12-17. Target Minecraft Java
1.21.1, Fabric, Java 21, namespace `arcanaworld`. Do not resume the former
Remake/R0-R9 roadmap, checkpoints, trackers, or approval workflow. Do not restore
Owner-deleted documents. Existing code, assets, tests and reports are candidates
and historical evidence; they are not an automatically approved foundation.

## Documentation first

- Start with `docs/integrated_rework/00_MASTER_INDEX.md`, its domain authority map,
  `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md`,
  `SYSTEM_ARCHITECTURE.md`, and `DESIGN_DECISION_LOG.md`.
- Current design sources are `docs/integrated_rework/`, `docs/vfx/`, and
  `docs/schemas/`. Use docs/schemas as the sole canonical schema source. Never run a sync that restores deleted documents.
- Explicit Owner decisions override conflicting earlier text in their scope.
  Use the domain SSOT for detailed values. Treat old audit/validation reports as
  history. Missing references do not cancel surviving gameplay decisions.
- Read all existing design documents before the initial architecture/roadmap is
  finalized or gameplay code is written. Thereafter reread only task-relevant
  sections and changed sources, including formulas, units, IDs, exceptions,
  dependencies, visual requirements, and acceptance criteria.
- Before a task, record a short trace in the main roadmap or task description:
  goal, SSOT sections, decisions, affected IDs, constraints, tests and open issues.
  Do not duplicate balance tables into management documents.

## Decisions and implementation

- Search current SSOT, decision log, dependencies and related evidence before
  asking the Owner. Do not use Git history or legacy projects to supplement design;
  do not restore deleted authority or audit every ID's history.
- Never invent gameplay, probabilities, rewards, costs, caps, progression or
  registry identities. Use deterministic derivations with recorded grounds and
  STARTING_VALUE only where expressly permitted. Preserve unresolved TBDs.
- Questions must name files/sections, existing rules, the exact missing decision,
  blocked work, feasible options and impacts. Continue independent work.
- Ordinary technical choices are autonomous. Use function/domain names, cohesive
  modules and data-driven balance. Do not name permanent code after milestones.
- Check linked mechanics for each feature: Mastery, progression gates, modifier
  stacking, lifecycle, persistence, anti-exploit and UI as applicable. Base behavior
  alone is not the full contract. OAD-MASTERY-01 records delegated balancing scope.
- Keep gameplay server-authoritative; clients send intent and render feedback.
  Validate networking. Persist state reliably across death, reconnect, dimension
  change, chunk unload and restart; prevent duplication and repeated settlement.
- Preserve approved design, registry/save/network identities and required Vanilla
  behavior. Never use current implementation as a substitute for the specification.

## Assets, verification and continuity

- Produce original custom assets with editable sources and provenance. Read content
  and visual specifications first; present concepts where art direction needs
  approval. Vanilla placeholders cannot satisfy custom-content acceptance.
- Asset existence/build success does not establish art acceptance. Inspect actual
  game appearance/motion; never fabricate screenshots or runtime evidence.
- Test the affected scope before claiming completion. Keep design understanding,
  implementation, build, runtime, actual multiplayer, visuals and performance
  separate. Old PASS results do not validate new implementation. Do not accept EULA.
- While dedicated-server EULA is unresolved, do not use test flags that force its
  check true. Normal singleplayer tests remain independent of actual multiplayer.
- Maintain this file, one `docs/DEVELOPMENT_ROADMAP.md`, the existing decision log,
  and necessary test evidence. Add a unified content tracker only if needed.
- Record reading coverage and exact continuation in the roadmap while intake is
  unfinished. Inventory/hash/search output is not semantic reading. Mark truncated
  reads partial. End intake once all current design sources are read and understood,
  domain authorities/dependencies are mapped, and gaps/conflicts are explicit;
  future runtime/art acceptance is not an intake requirement.
- No endless audits, tracker updates or polish loops. Bound production batches,
  test them and advance the playable loop without substituting samples for scope.
- Owner correction: prioritize completing cohesive gameplay/content logic groups
  before grouped validation. Do not relaunch Minecraft after every small change.
  All game tests must be muted in the game/process; preserve system audio settings.
- Owner clarification — 2026-12-18: groups mean the complete skill system/catalog,
  complete item catalog and complete block catalog. Mob production is grouped into
  ordinary mobs, mini-bosses and bosses, each covering its current design scope.
  A single skill, mob, encounter or small cross-domain slice is not a group.
  Finish the large group's logic and linked mechanics before grouped validation.
  Stop the Spider/loan/NPC/training-reward slice as the active task; preserve its
  unfinished work and prioritize the full skill group.
- The listed groups are examples, not an exhaustive scope. Apply this production
  rule to ALL current design domains, including core game rules, progression,
  structures, biomes/worldgen, economy, professions, Spirit Beasts, quests/NPC
  services, UI and related systems. Define substantial complete domain groups
  from the approved design and dependency graph, finish their linked logic, then
  validate the group. Do not narrow the product to the Owner's example list or
  require the whole product to be finished before any group can be validated.

## Repository safety and initial approval gate

- Full-product instruction: make real source/resource/asset changes. Tests may be
  written and light compile/static checks may catch foundation errors during
  development; full acceptance/runtime campaigns wait for the complete large group.

- Inspect Git status, branch/HEAD and applicable AGENTS files before changes.
  Preserve unrelated edits, Owner deletions, untracked files, sources, assets and
  saves. Never delete old implementation without a precise scope, recoverable
  backup and Owner approval. Never force push, erase history or merge main.
- The initial deliverable is a complete design intake, source/asset reuse assessment,
  proposed architecture and new dependency-driven roadmap for Owner approval.
  Owner approval is recorded below; proceed with the authorized scope. Each roadmap stage must define
  scope/features, dependencies, deliverables, assets, exit criteria and tests.

## Owner approval — 2026-12-17
- Architecture, roadmap A–G and A1 scope/acceptance are approved; proceed with implementation.
- Use current D:/rpg-mod/docs as design authority. Reusing old code, architecture or assets
  requires a stated rationale and separate Owner approval. Preserve old data.
- docs/schemas is the sole schema source; consolidation, validator and obsolete-reference
  cleanup are authorized. Back up duplicates before removal.
- No fixed asset-iteration limit. Author original assets and inspect actual Minecraft results.
- Q1–Q8 gameplay values remain open; ask only for imminent dependencies and proceed elsewhere.
- Fire is an explicit A1 test fixture, never a default innate school.
- Record environment-limited multiplayer as BLOCKED_ENVIRONMENT. No commit/push.

