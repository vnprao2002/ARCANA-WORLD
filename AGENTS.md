# Mandatory Development Rules

## Documentation First

- Always consult authoritative project documentation before designing, planning, implementing, modifying, refactoring, creating assets, testing, or validating a feature.
- Project documentation and approved Owner decisions define intended behavior. Existing implementation is evidence of current behavior, not automatically design truth.
- Read all applicable requirements, formulas, units, limits, exceptions, dependencies, and acceptance criteria before editing production code or assets.
- Begin with [the Master Index](docs/remake/REMAKE_MASTER_INDEX.md) and its existing authority map. Follow its scoped authority rules; do not create a competing hierarchy or infer authority from modification dates.
- Read the applicable domain specification in `docs/integrated_rework/`, the functional contracts in `docs/remake/`, [Owner decisions](docs/integrated_rework/DESIGN_DECISION_LOG.md), and [open conflicts](docs/remake/REMAKE_DOCUMENT_CONFLICT_REGISTER.md). Root design documents are mirrors, not independent authorities.

## No Speculation

- Never invent gameplay rules, balance values, registry identities, visual requirements, or architectural contracts to make implementation work.
- Before asking the Owner, search the Master Index, domain specification, technical contract, decision log, scoped overrides, conflict register, related sources, and relevant Git history. Do not ask questions already answered there or reopen approved decisions.
- If a material decision remains undefined or contradictory after that search, record both sources and request Owner clarification. Complete independent authorized work before collecting unresolved questions.
- Ordinary implementation details may be decided autonomously when they comply with approved contracts. Future-stage dependencies do not authorize early implementation.
- Historical and archived instructions are evidence of their original context; they cannot silently override current approved requirements.

## Requirement Traceability

- Before each task, record a short reviewable trace: goal, domain/IDs, authoritative file and section, MUST/MUST_NOT clauses, formulas/parameters, Owner decisions, dependencies, current source, open conflicts, and acceptance criteria.
- Every material implementation change must trace to a requirement or approved decision. Recheck relevant source sections and whether they changed since review; rereading the whole corpus for every task is unnecessary.
- Classify discrepancies as IMPLEMENTATION_DEFECT, OUTDATED_DOCUMENTATION, APPROVED_OVERRIDE, INCOMPLETE_IMPLEMENTATION, UNRESOLVED_DESIGN_CONFLICT, or MISSING_EVIDENCE.
- Never modify documentation merely to justify incorrect implementation. Keep summaries linked to original requirements; do not drop exceptions or units.

## Asset Development

- Read content specifications and art direction, not only the asset manifest, before creating any asset.
- Use concept-first production for items, equipment, blocks, machines, entities, GUI/HUD, animation, VFX, audio, and world content. Check silhouette, materials/palette, resolution/texel density, dimensions, hitbox/collision, UV, pivots/bones, animation, states, sound, and in-game presentation as applicable.
- Technical validity does not imply artistic acceptance. A proposed concept is not Owner-approved art. Do not substitute Vanilla placeholders for required original assets.
- AI must attempt suitable original production or verified reuse before assigning OWNER_BLOCKBENCH_REQUIRED. Follow the existing asset manifest and handoff requirements; preserve editable sources and provenance.

## Context Continuity and Documentation Coverage

- At session start or after context compaction: inspect applicable AGENTS.md files, branch/HEAD and working tree, Master Index, [project status](docs/remake/PROJECT_AUDIT.md), relevant decisions/conflicts, and the latest repository checkpoint. Conversation memory and summaries are not authoritative sources.
- Persist verified knowledge, task traces, source hashes, evidence revisions, unresolved work, and exact continuation points in existing repository records. Preserve existing unrelated changes.
- Continue the current intake from [reading coverage](docs/remake/reaudit-evidence/document-source-review/reading-progress.json); do not restart verified reading unnecessarily.
- Track DISCOVERED, READ_COMPLETE, UNDERSTOOD, CROSS_REFERENCED, SOURCE_CHECKED, CONFLICT_FOUND, OWNER_DECISION_REQUIRED, and VERIFIED separately as applicable. Reading does not automatically establish understanding or verification. Retained legacy coverage labels need an explicit mapping, not an automatic upgrade.
- Inventory, hashes, headings, extraction, search matches, and successful validators do not prove complete semantic reading. Record unreadable files and causes. Review tables row by row and inspect relevant design images/diagrams.
- Design understanding uses UNREAD, PARTIALLY_READ, UNDERSTOOD, UNDERSTOOD_WITH_OPEN_QUESTIONS and CONFLICT_FOUND independently of implementation and acceptance. VERIFIED, runtime tests, completed assets and implementation are not prerequisites for understanding a design. Preserve historical evidence dimensions without automatically promoting them.
- Finite design intake ends when readable design sources have been read, domain authorities and ID lookup references are recorded, and omissions/conflicts/open decisions are explicit. Raw test logs, captures and future-phase implementation/art validation are deferred to the applicable phase; record that reason rather than require their acceptance to finish reading. Do not trace Git per future ID unless resolving a material conflict.
- The 2026-12-17 design intake is ready for Owner review with open questions recorded in the conflict register. Production remains on hold until that review. Missing school-selection weights block that awakening decision, not independent R2/R3 work. The 981 content and 659 asset rows are reviewed inventory snapshots with explicit omissions, not an exhaustive final catalog claim.
- Future sessions read the relevant task requirements and changed sources; do not restart the whole documentation corpus or reopen settled Owner decisions.
- Do not stop merely to await another “continue” after a progress report. If context or environment prevents completion, persist exact coverage and limitations without claiming completion.

## Governance and Git

- Preserve approved R0–R9 scope, phase boundaries, outstanding acceptance gates, stable registry/save/network identities, namespace, and protected resources. Do not silently resolve material design conflicts.
- Follow [functional naming and project structure](docs/remake/NAMING_AND_PROJECT_STRUCTURE_STANDARD.md); phases are management milestones, not permanent source/package architecture.
- Keep historical evidence and original documents traceable. Do not delete legacy, original documents, or overwrite protected resources without applicable authorization.
- Work on the authorized branch. Never merge main or force push without explicit authorization. Stage only reviewed task files; do not bulk-stage a dirty workspace.
- Documentation checkpoints may be committed and pushed on the current branch under the Owner's existing authorization. Include tested revision, exact changed files, limitations, and rollback instructions. Revert specific commits when appropriate; do not erase unrelated work.

## Validation and Acceptance

- Validate against documented acceptance criteria using existing validators/generators. Add checks only where needed; do not build another documentation framework.
- Keep design, framework, content, build, runtime, multiplayer, performance, art, and full acceptance independent. Never extrapolate test passes to untested content or use old-revision evidence indiscriminately.
- Record evidence source/revision, environment, command/scene, expected/actual result, and artifact hashes as applicable. Actual two-client multiplayer is distinct from GameTests, simulated players, or authentication testing.
- Do not accept EULA on the Owner's behalf. Respect the current multiplayer/environment deferrals and retain open gates.
- Never declare documentation, implementation, or acceptance complete while applicable required coverage is missing. A final intake report must distinguish discovered/read/reconciled coverage, unreadable sources, domain/requirement traces, resolved/open conflicts, implementation/asset gaps, changes, HEAD, and pending work.
