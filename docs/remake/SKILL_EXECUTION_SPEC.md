# Skill execution specification

Technical Contract TC-01..04/08 is the basis. `data/ContentCatalog` owns immutable17/68/17identity snapshots; `magic/SkillContract` separates selection, execution, hit geometry, gameplay timeline, cast presentation and visuals. Exact identity manifests are `content_identities.json` and `infusion_catalog.json`; they do not approve legacy geometry or every mechanic.

One `magic/CastService` validates intent, loadout, active/awakened school, dual unlock gate, CC, cooldown and resources on the server thread. Reserve before windup; revalidate before release; commit once; release cancellation reservation without spend. Active casts pin their definition revision through resource cleanup. Child projectile/zone/temp-block ownership is per cast and shared against per-player caps12/2/24; projectile TTL<=100ticks. Skill-specific AoE selection must enforce16targets per scan when handlers are introduced.

Current production execution handlers: **0**. Unsupported skills reject explicitly without mana/cooldown/impact. Do not route them into universal/legacy AoE. Framework fixtures register handlers only inside tests. Shape, collision, damage units and channel rules require explicit per-skill definitions and behavior tests in R4/R6.

R4 is exactly five IDs in Remake Roadmap. Meteor fixture may prepare Core3+Elemental4 through test setup and must call the actual cast service; that is not a debug command in normal progression. R6 must implement all remaining63active skills, all17passives/reactions and all specified equipment effects, not treat these five as completed content for the rest.
