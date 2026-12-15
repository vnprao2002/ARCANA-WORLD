# Naming and project structure standard

Owner authority: **OAD-R2-04**, 2026-12-15. Applies to all future work and to the current functional refactor. Milestones measure progress; they do not define product architecture.

## Names and ownership

| Kind | Required convention | Example |
|---|---|---|
| Java class/interface/enum | PascalCase, responsibility or domain | PlayerStateStore, InfusionCatalog |
| Method/field | camelCase | absorbLastStand, activeSchool |
| Constant | UPPER_SNAKE_CASE | SCHEMA, APPLIED |
| Package | lowercase, actual domain | player, magic, infusion, network, data |
| Registry/resource path | lowercase_snake_case, Minecraft rules | content_identities.json |
| Technical Markdown | UPPER_SNAKE_CASE, subject | NETWORK_PROTOCOL_SPEC.md |
| Unit/GameTest class | SubjectTest / BehaviorGameTest | LastStandTest, RuntimeGameTest |

Do not use R0–R9, PhaseN, new/temp/final_v2/manager2/fixed/updated as production names. Do not create empty packages. Keep one authoritative writer and entrypoint; a rename does not justify another manager or duplicate runtime.

R0–R9 is allowed in historical reports, progress trackers, evidence directories, Git branches/tags. Existing `docs/implementation_plan/phase_1/` is historical evidence, not active architecture. Original external roadmap is preserved as evidence. Existing legacy `Cluster1...` classes remain candidates: audit their responsibility when migrating consumers; no blind rename/delete of protected or unused code.

## Current functional layout

| Package | Current responsibility |
|---|---|
| data | immutable content/infusion catalogs, atomic file replacement |
| player | player state writer, persistent NBT adapter |
| magic | cast lifecycle, execution contract, owned resources |
| infusion | typed applied infusion component, Last Stand shield policy |
| combat | fatal rescue selection only |
| network | bounded messages, handshake lease, event deduplication |
| runtime | composition root for the mutually exclusive remake profile |
| client | protocol snapshot receiver |
| mixin | explicitly verified Minecraft damage boundaries |
| validation (test sources only) | foundation regression and runtime GameTests |

Other existing domains stay where they are until their consumers are audited. `runtime` is a composition responsibility, not a phase package. The `remake` JVM profile denotes runtime selection during transition, not a new copy for each milestone.

## Identity preservation and refactor gate

Never rename a registry ID, namespace, persistent key, packet ID or protected asset merely to improve spelling. Explicit exemptions: `arcanaworld_r2` save key, `r2_message_s2c`, `r2_message_c2s`, reload listener `r2_content`, development test mod `arcanaworld_r2_tests`, operator command `arcanar2`. These are compatibility identities; changing them needs a separate contract/decision. The associated Java/resource filenames no longer carry R2.

Use an exact old→new manifest, inspect imports, fully qualified strings, resource lookups, mixins, Fabric entrypoints, build tasks and document links. Prefer `git mv` for tracked files. Reject a destination outside the workspace. Preserve historical documents with a provenance banner; long-lived specs use subject names and link historical evidence. Rollback must restore the whole dependency set, never only a class filename.

Current moves and deferred/exempt findings are in `reaudit-evidence/naming-moves.csv` and `naming-audit.csv`. Build, unit tests, GameTests and static checks are required after a refactor. A successful rename is not content acceptance.
