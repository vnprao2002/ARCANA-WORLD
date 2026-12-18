# Remake roadmap

Management map for the original R0–R9 scope. Origin: `REMAKE_PLAN_R0_R9_ORIGINAL.md` (Downloads original, hash in evidence). Owner decisions and Technical Contract resolve conflicts; this document does not silently approve every original draft choice.

## Dependencies, ID scope and acceptance

| Stage | Spec8-phase mapping | Exact scope / denominator | Exit requirement and rollback |
|---|---|---|---|
| R0 baseline |1 | Entire baseline manifest2186files; source/assets/spec/evidence; rights inventory | Verify archive and manifest; no deletion authority. Restore into a separate location from baseline tag/ZIP |
| R1 reconciliation/contracts |1 | File00–11 +4 governance docs; REC register; cast/state/network contracts | Owner decisions synchronized, unresolved scoped gates explicit; do not call all design accepted. Restore documentation checkpoint |
| R2 clean runtime |2 | Catalog17 schools/68 skills/17 passives; player persistence; cast lifecycle; passive A/B/C/D fixtures; current Last Stand and Phoenix adapters | Framework+build+runtime evidence; normal dedicated server and2realclients; restart/recovery evidence. Missing skill handlers remain explicit. Store/world snapshot needed for rollback |
| R3 first playable loop |2–3 | **One** school, one weapon, one enemy, one reward, onboarding/NPC/mana/unlock/cooldown/HUD; exact selected IDs must be approved in stage manifest before code | Normal controls→combat→reward→save→continue, no debug-command dependency. Sample validates loop only; no216-item/68-skill completion |
| R4 five mechanics |3 | `fire_spark_slash`, `water_jet_needle`, `earth_bulwark_wall`, `wind_slipstream_dash`, `fire_meteor_cataclysm` | Typed selection/execution/geometry/timeline/events; authorized fixture for Core3+Elemental4 Meteor; cancel/no double spend; second client observes |
| R5 presentation |— (supports3/8) | Same five skill IDs plus their essential telegraphs/HUD dependencies | Real-event VFX, motion/alignment/lifecycle; particle/server/mesh/frame metrics separate;150/400 and one50%OR throttle. Revert callbacks+render resources as one set |
| R6 magic/equipment |3–5 | Remaining63active IDs; all17passive IDs/reactions; all28weapon IDs; equipment/infusion scope from matrix, **all38infusions** acrossR6/R7 | Per-ID behavior/assets/VFX/MP acceptance; reuse only after review. No fallback/placeholder. Exact batch manifest before code |
| R7 production/survival |4–6 | All216item acquisition requirements (includes weapons/tools/armor/modules, do not add them again);17tools;10armor groups/19listed protective item IDs;19functionalblocks;5modules;38infusion forge/apply/remove recipes;4professions/36perks/economy | Full state machines/automation/unload/restart/transactions perID, not one sample machine. Keep inventory+store snapshot before schema or recipe changes |
| R8 world/encounters |6–7 |7ore families/11ore block variants;8Overworld biomes+1arena biome; dimension;12combat entities incl2worldbosses/3beasts; structure/master table and4Vanilla modifications; NPC/quest/loot IDs not yet fully allocated remain explicit gates | Per-ID worldgen/encounter/AI/reward/ownership/arena recovery + seed evidence. No invented IDs to close denominator; preserve union of designed content |
| R9 release/legacy removal |8 | Entire accepted content matrix, release artifact,10spec release gates | No required placeholder/unmapped content; actual MP/soak/performance; dynamic consumer audit and exact deletion manifest before any removal. Baseline/assets/world backups retained |

R2 instruments cost from the start. Official total budget<=3.50ms/tick at20players+100machines cannot be certified from an empty foundation; workload execution depends on the actual content later. The acceptance register must show this dependency, never generate a fake machine benchmark to close it.

Current R2 status: four passive samples are implemented and exercised with actual Minecraft entities. Phoenix SAVE-XFILE is repaired at frozen c45ff70 and passes23coordinated-journal scenarios plus2runtime fault probes; Full R2 remains PENDING. Owner explicitly defers EULA and actual two-development-client transport validation; paid-account purchase is not a prerequisite for the prepared offline development route. Full20-player/100-machine performance and production machine/reward transactions remain later-content dependencies. Current Owner steering permits a conditional R3 readiness review while preserving those gates. That foundation-only checkpoint did not implement R3. Later OAD-UI-01/OAD-ONBOARDING-01 and checkpoint335b1e5 authorize/implement its scoped first loop; no acceptance or content scope is waived. Frequent transaction consumers still need measured IO/throughput review.

## Expansion work packages — scheduling proposal, not a new scope decision

Seven candidate batches cover17schools without dropping an ID: (fire,water,earth), (wind,plant,lightning), (ice,metal,poison), (light,shadow,sound), (blood,gravity), (spatial,chrono), (chaos). R4 skills are regression references; do not count them again among63remaining. Each batch includes its skills/passive/reactions/equipment-event/VFX tests. Estimate6–8batch review cycles, not calendar promises; actual capacity follows the five-skill measurements.

Production should proceed ore/acquisition→recipe→full processing machine→durable inventory/unload→power/pylon→modules→forging/infusions→professions/economy. World scope follows explicit design IDs and the content manifest, not a headline14structures misread as14new registry IDs. The technical table's rift/arena infrastructure stays tracked even if excluded from a headline count.

## Changes to original draft that have authority

World-new scope is OAD-R1A-08; protected68legacyJSON stay unchanged until a separately approved per-skill conversion; six independent contract axes supersede the draft's overloaded target_type shortcut. OAD-R2-02 removes Last Stand from fatal priority. OAD-R2-03 corrects35→38, preserving all designed infusions. OAD-R2-04 moves product naming to domains. Evidence states in Master Index replace the draft equation UNIT_TESTED=STATIC/BUILD. No R3 work starts merely because R2 compile/tests pass.

## Conditional first-playable authorization

OAD-UI-01 now permits R3 under preserved R2 gates. Owner rejected Vanilla content substitutes and approved canonical Spark Slash core in R3, Fire-only onboarding, and simultaneous production assets. R4 retains all five skills; R6 retains remaining content. Custom weapon/enemy/reward/NPC IDs and scoped acquisition are Owner-approved (OAD-ONBOARDING-01); implementation gates remain in FIRST_PLAYABLE_CONTENT_MANIFEST.md. Shared GUI production follows GUI_DESIGN_SYSTEM.md; it does not change R0–R9 scope or count as accepted gameplay.

## First-playable implementation checkpoint

The approved custom-ID loop has passed two actual one-client/integrated-server normal-input runs through registration, combat, reward and world restart. These are bounded loop witnesses, not full R3 acceptance. Shared GUI now has separate cards/details/school tabs and an independent ArtStatus gate; current assets remain ART_REVIEW_PENDING. No R4–R9 implementation is opened by this checkpoint. Remaining loan/reward abrupt-crash tests, intermittent handshake investigation, full semantic art audit and final motion/transform review stay explicit. See ONBOARDING_SPEC.md and ASSET_QUALITY_REVIEW.md.

## Bounded presentation production

OAD-VFX-01 requires one bounded correction/verification pass for Spark Slash using PNG + Java + complementary Minecraft effects, then a return to R3 gameplay/durability gates. Do not repeatedly iterate camera fixtures to perfect one skill. Minor art remains ART_REVIEW_PENDING. Extend shared components only when another skill needs them. R4 retains five mechanics; R5 handles presentation refinement; R6 retains the remaining63 active skills and full catalog obligations. No new phase or content cut.


## Current bounded production batch — 2026-12-16

Scope is the existing R3 custom-ID loop: fire/fire_spark_slash; arcana_spear; caustic_spider and its technical acid projectile; raw_verdant/caustic_mushroom_extract plus canonical Vanilla String; arcana_npc/registration_official; shared registration/library/HUD. No new school/weapon/mob or R4 handler is authorized by this batch.

1. Audit source/doc authority and correct current-versus-historical status conflicts. Retain complete catalog matrices; technical children do not inflate denominators.
2. Freeze onboarding crash fixture/source. Test four adapters at PREPARED, inventory-first, mod-state-first and APPLIED; add recovery interruption, injected save failure and corrupt-journal preservation. These are technical embedded actors, not actual multiplayer.
3. Review remaining first-playable death/reconnect/dimension/reload/lease/loan-integrity checks and the unresolved source/art gaps; do not close them by extrapolation.
4. Keep the Owner-rejected Spark Slash main silhouette ART_REVIEW_PENDING. Correct it in one bounded presentation pass after technical blockers, preserving stats and particle limits; native complete-motion evidence and Owner art review are independent.
5. Stop this batch at a documented R3 readiness review. Do not open R4 until authorized; later production packages retain all catalog IDs and require explicit per-ID gameplay/assets/integration/tests/art acceptance.

Current mandatory Owner Blockbench handoffs:0; six later candidates remain conditional. Two-client validation stays Owner-deferred; official20-player/100-machine performance awaits real later content. This is a sequencing correction, not a new framework phase or a scope cut.

## Current Owner audit pause — 2026-12-16

The latest comprehensive-audit directive supersedes the instruction to immediately run another bounded polish pass. Preserve current production code/assets; audit and checkpoint only until Owner reviews PROJECT_AUDIT.md and the central SYS register. Workstream order A/B/C/D/E in that report is a proposal, not implementation approval or a scope change. R4 is not opened. Full R2/R3 remain PENDING.
