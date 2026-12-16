# Skill execution specification

Technical Contract TC-01..04/08 is the basis. `data/ContentCatalog` owns immutable17/68/17identity snapshots; `magic/SkillContract` separates selection, execution, hit geometry, gameplay timeline, cast presentation and visuals. Exact identity manifests are `content_identities.json` and `infusion_catalog.json`; they do not approve legacy geometry or every mechanic.

One `magic/CastService` validates intent, loadout, active/awakened school, dual unlock gate, CC, cooldown and resources on the server thread. Reserve before windup; revalidate before release; commit once; release cancellation reservation without spend. Active casts pin their definition revision through resource cleanup. Child projectile/zone/temp-block ownership is per cast and shared against per-player caps12/2/24; projectile TTL<=100ticks. Skill-specific AoE selection must enforce16targets per scan when handlers are introduced.

Current production execution handlers: **1**, `arcanaworld:fire_spark_slash`, authorized for the conditional first playable. The historical foundation checkpoint had zero handlers. The other67 unsupported skills reject explicitly without mana/cooldown/impact; do not route them into universal/legacy AoE. Framework fixtures are test-only. Shape, collision, damage units and channel rules still require explicit per-skill definitions and behavior tests in R4/R6.

R4 is exactly five IDs in Remake Roadmap. Meteor fixture may prepare Core3+Elemental4 through test setup and must call the actual cast service; that is not a debug command in normal progression. R6 must implement all remaining63active skills, all17passives/reactions and all specified equipment effects, not treat these five as completed content for the rest.

## First-playable implementation amendment

OAD-UI-01 and OAD-ONBOARDING-01 authorize conditional R3, one official Spark Slash handler and the custom-content manifest; earlier no-R3/zero-handler statements describe historical foundation scope. Spark Slash preserves normalized accepted aim through windup, uses an oriented1.5x1.5x4 prism,8Fire damage,max3,14mana/4ticks/24tick cooldown and the owned passive damage path. Current build/unit evidence is not runtime hitbox acceptance. All other production skill handlers remain unmapped. Typed loan/reward identity and durable inventory+ledger settlement are required before tutorial grant/reward activation. Current Full R2 and first-playable acceptance remain PENDING.
