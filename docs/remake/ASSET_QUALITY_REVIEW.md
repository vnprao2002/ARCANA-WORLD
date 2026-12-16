# Asset quality review

## Current finding

The initial assets prove resource loading and rendering, not production art quality. Owner review rejected their appearance. No asset in this review is ART_ACCEPTED. Existing lore, equipment, creature, world and GUI specifications remain authoritative; this review records evidence and defects rather than replacing those specifications.

The full-text index includes the integrated design set, current functional contracts, manifests and visual policies; exact counts, hashes and excerpts are in the evidence files. This is automated indexing, **not an exhaustive semantic audit**. See `reaudit-evidence/asset-document-inventory.json` for source hashes and `asset-design-clauses.csv` for section/line/excerpt records. Semantic review of the remaining design text and archived reference documents is still IN_PROGRESS. Counts change when the source documents change.

## Source clauses and their application

Paths below are relative to the repository root; line references refer to the indexed revision, whose hashes are retained in the evidence inventory.

| Group | Source / section / lines | Constraint and present finding |
|---|---|---|
| Global setting, NPC identity, architecture | `docs/integrated_rework/01_GAME_LORE_AND_WORLD_SETTING.md`, §2.1–2.2, lines 33–44 | Public modern magic and industrial/biological cosmic horror. A generic medieval frame or robot-looking biological spider is a poor fit. The current gray coat identifies an official only weakly. |
| Weapon silhouette and use | `docs/integrated_rework/05_MATERIALS_AND_ITEM_CATALOG.md`, §3.10, line 402; File04 equipment contract | Arcana Spear is the T2 reach/zoning weapon, not a new Fire-exclusive variant. Sharpen the head, distinguish cage/core/grip and check every item transform without changing reach, damage or durability. |
| Materials and extract | `docs/integrated_rework/05_MATERIALS_AND_ITEM_CATALOG.md`, §3 and §5, raw_verdant row line 461; extract row line 226 | Each ID needs its own readable sprite and material language. Existing original sprites load, but facets and glass/liquid separation still need art review. The extract canonical model reference had been missing and was repaired; that was a technical defect, not proof of good art. |
| Mob, boss and spirit-beast shape and motion | `docs/integrated_rework/08_ENTITIES_MOBS_AND_BEAST_TAMING.md`, §3 table line 56, §3.1 line 69, §3.2 lines 82 onward; `docs/remake/OWNER_BLOCKBENCH_TASKS.md`, escalation rule and conditional work cards | Spider biology, eight legs, jaws and acid ability must be readable. Current articulated model remains too mechanical. Boss/beast cards already require pivots, UV, role silhouette, animation and actual phase alignment; those requirements were not absent. They must be applied per ID when its roadmap stage opens. |
| Blocks, machines and modules | `docs/integrated_rework/06_BLOCKS_AND_MAGITECH_MACHINES.md`, §3.0 line 61, §3.1 line 89, §4 line 183 onward | Functional faces, ports and operating states must follow actual machine contracts. A gray box with glowing lines is insufficient. No future machine production or benchmark acceptance is inferred from current UI work. |
| Structures and arenas | `docs/integrated_rework/07_STRUCTURES_AND_WORLDGEN.md`, §1 lines 21 onward and §2 lines 31 onward | Urban structures, dungeons, landmarks and arenas are distinct categories. Their art cannot change collision, grief protection or arena lifecycle. No global fantasy template substitutes for their lore/material requirements. |
| Biomes and vegetation | `docs/integrated_rework/10_BIOMES_CATALOG.md`, §3 lines 116 onward and §4 lines 139 onward | Biome environment fields and ore geology remain authoritative. Per-biome palette/vegetation/architecture review is required in the world stage, not early completion from a generated texture. |
| Skills, passive icons and VFX | `docs/integrated_rework/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md`, §3 Fire table and server-effect limits line 429; `docs/vfx/VFX_ART_DIRECTION.md`, silhouette table and universal quality contract | Spark Slash must read as a tapered directional fire blade. The initial repeated billboard emitter did not meet motion/orientation quality. It has now been replaced with one aim-oriented crescent; actual motion validation remains open. Existing budget and essential telegraph rules remain binding. |
| GUI, HUD and slot semantics | `docs/integrated_rework/02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md`, progression table line 131 and §5.2 line 243 onward; `docs/remake/GUI_DESIGN_SYSTEM.md`, visual language and boundaries | Four spell slots plus the weapon slot; Hold G remains the school wheel. Current R3 does not unlock or implement future skills. Shared atlas, distinguishable tabs/cards/actions, localized labels and compact mana/cooldown presentation are required. Reference concepts do not authorize minimaps, enemy levels or changed keys. |
| Profession/NPC/economy surfaces | `docs/integrated_rework/09_PROFESSIONS_AND_SKILL_TREES.md`, NPC/GUI sections; indexed exact clauses | Preserve domain-specific services and profession gates. Current registration is the approved first-playable access path; it is not acceptance of all NPC tabs, professions or economy. |

## Defect classification

| Classification | Evidence / action |
|---|---|
| Existing requirement not met | Concept/silhouette/material review was not established before the initial scripted model pass. VFX motion, item transforms and creature animation are not fully validated. The new brief explicitly records that chronology instead of retroactively claiming compliance. |
| Implemented, quality inadequate | Shared atlas and rendering work, but flat frames, long purple buttons and small icons looked like developer tooling. Original custom models load but are too crude to close art acceptance. |
| Missing specificity | The manifests lacked an independent art state, per-ID defects and required evidence. Add ArtStatus/ArtIssues/ArtEvidence, with explicit reviews rather than promotions from build/test results. |
| Documentation drift | GUI screen manifest still said NPC implementation/IDs were waiting for approval and that screenshots were unavailable. The old component tab mixed widget QA with the player-facing catalog. Correct these statements and separate the QA surface. |
| Gameplay conflict | No new gameplay decision is made by this review. Owner-approved loan/loot/Fire scope stands. Full cross-document gameplay reconciliation must remain in the conflict register; this art index cannot close it. |
| Owner decision | Final visual review of revised assets is pending. No new balance choice or compulsory Blockbench assignment is currently justified. |

## Iteration and evidence

Before: `gui-evidence/art_before/provenance.json` retains hashes and original modification timestamps for 15 files, including genuine Minecraft framebuffer captures. The associated gameplay run is FAIL_COMBAT. Do not mix older successful-looking frames with that run or interpret Gradle exit 0 as gameplay PASS.

Candidate changes: split school selector/cards/detail panel; scrollable details for small viewports; five drawn slots; neutral secondary actions; distinct school glyphs; metal/brass frame corners; compact owner-state mana and in-slot cooldown HUD; sharpened spear head/core and display transforms; splayed spider knees/venom sacs; split official coat tails, pouch and reader. Original editable source remains in the asset generators and `art_source/models`. The visual brief is `art_source/concepts/first_playable_design_brief.md`.

The first revised real-client capture sweep completed nine cases: GUI scales 1/2/3/4/Auto, 854x480 scale 2 and three baked asset inspection screens. Those screens are genuine Minecraft renders but are not world AI, first-person transforms or motion validation. Later edits require another capture sweep. The spider still looks too mechanical and the inventory spear still reads too small; both remain defects, not closed tasks.

## Open acceptance work

- Finish semantic review of all indexed documents and archived art references, then resolve actual conflicts through the existing conflict register.
- Review the original editable silhouette sheet and brief, then complete per-ID silhouette/material review before further geometry production.
- Complete Spark Slash directional motion and verified attack/cast/hurt/death animation; inspect actual movement and ground contact.
- Capture final English/Vietnamese scale/layout/input/reload cases and actual first/third-person weapon transforms.
- The normal onboarding/reward/integrated-server restart path passed in one actual development client (three accepted casts). Complete the separate loan/reward crash matrix on a frozen source/artifact revision. Existing Phoenix crash results do not automatically certify these adapters.
- Keep dedicated multiplayer Owner-deferred while EULA is false; full-load performance remains dependent on later content. Full R2 and R3 acceptance remain PENDING.

## Rollback

Use the art-before provenance to compare appearance. Revert the isolated atlas, authored geometry/texture/source and client presentation changes together with matching generated UV coordinates; do not restore an old atlas against new Java coordinates. Keep unrelated persistence fixes and approved gameplay decisions. No protected asset, registry ID, save key or wire ID has been renamed for appearance. Do not delete pre-existing asset/archive/staging folders. The current work is uncommitted; no main merge or force push is performed by this iteration.

## Subsequent technical findings

An actual first-person frame exposed spear material stripes and detached blade shoulders. Root causes: item UV coordinates had incorrectly used the 32px sheet scale instead of Minecraft normalized 0..16, and the shoulder rotation pivot was too high. Both were corrected; the final hand-transform pass still needs fresh captures. Item-name translation keys were also missing and were added through the additive language pack, preserving protected main language files.

The normal-input run in gui-evidence/playable_normal_entrypoints validated first victory, loot receipt, pending25 nature EXP, exact loan revocation, stable NPC UUID and the same inventory after integrated-server restart. One earlier handshake timeout remains an intermittent failure under investigation; a later successful connection does not prove a fix. Dedicated multiplayer and crash consistency are separate gates.

## Localized capture follow-up

The eleven-case real-client sweep now includes Vietnamese after a client resource reload and an 854x480/scale2 detail-scroll capture. Retained images and hashes: gui-evidence/interface_refined/. These establish that the revised panels render and scroll in the observed cases; keyboard/narration, all transforms, movement quality and Owner art acceptance remain separate. The source index is refreshed separately; use its current hash/line records rather than the earlier headline counts.

## Transport diagnosis during the art playtest

The intermittent JOIN failure was reproduced with an exact timeline: the client processed HELLO only after the original200tick server deadline had disconnected it. The initial world-load wait is now a separate bounded technical parameter (1200ticks); revalidation remains200ticks and exact ACK is still mandatory. See NETWORK_PROTOCOL_SPEC.md. This fix requires a fresh runtime witness; it does not certify multiplayer.

## Performance interpretation

Observed low-load playtests still include large instrumented wall-time spikes (for example263.77ms attributed to the state section and234.50ms to the combined transport/onboarding section). These are not a20-player/100-machine benchmark or proof of an algorithmic cause; JVM pauses and scheduling need separate profiling. Instrumentation now splits foundation_onboarding from foundation_transport so rare durable loan/reward work is not reported as network cost. No claim is made that synchronous transaction latency is suitable for future high-frequency crafting/machines/economy.

## Bounded Spark Slash correction and production pacing

The previous stationary cutout was rejected as a stamped image; the following thin ribbon was also insufficient as Fire presentation. One hybrid pass now adds colored flame material, greater bounded width, embers/light smoke, and a short authored impact animation at server-confirmed applied hits. All emitters share one existing cast budget (maximum38 emitted particles). Gameplay values remain unchanged. Status: ART_REVIEW_PENDING, not production art acceptance.

Earlier F5 front/rear capture attempts include occluded/incomplete frames and a wrong-perspective rejection; they must not be cited as motion PASS. A successful build or synthetic geometry test does not replace real-client motion review. Stop repeated camera-fixture polishing after this pass and resume onboarding loan/reward crash and lifecycle gates. Dedicated multiplayer remains Owner-deferred/EULA-blocked; full R2 and R3 acceptance stay pending. Per-ID completion remains in the existing content/asset matrices; no additional skill or effect-family coverage is implied.

## Canonical display names

Fire skill names in the protected Vietnamese language file differ editorially from File03 §3 (lines190–197). The new library uses additive interface-specific keys for the four canonical Fire names; protected language bytes and registry IDs remain unchanged. The newly added extract item key uses File05 item154 / line226: Caustic Spore Extract / Độc Dược Bào Tử Ăn Mòn. Other schools have not received a complete localization audit and remain outside current content acceptance.


## Hybrid pass verification — 2026-12-16

Evidence and hashes: gui-evidence/slash_hybrid/provenance.json. Build passed;237 unit tests in49 suites and27 Minecraft GameTests passed with zero failures. One real Fabric development client/integrated server used native F5 once (THIRD_PERSON_BACK), registered, cast twice with two server-confirmed hit lists, completed training, received canonical rolls (this run:0 Verdant/0 extract/1 String), retained25 pending nature EXP, and reopened the same disposable world with no loan/no repeated loot and one same-UUID official. This is not dedicated/two-client/crash validation.

Only early(age0.08) and late(age3.70) frames of the same cast were captured. Both were inspected: the textured blade changes world position, with embers visible; the avatar occludes part of its silhouette. The missing middle frame was not copied from an older run. Full motion/art acceptance remains pending. No additional camera-polish run is scheduled for this correction.

Low-load IO still needs investigation:3 transaction samples averaged95.72ms, maximum127.76ms; foundation end-tick maximum114.68ms. These are observations under development instrumentation, not official workload compliance or an established root cause. Preserve durability guarantees when profiling.

Rollback: retain current evidence and uncommitted source snapshot; revert only the bounded slash material/particle/event-hit additions using reviewed file diffs, restoring the pre-change implementation from a saved patch or branch checkpoint. Do not reset the whole worktree, restore protected content wholesale, erase unrelated R3 changes, or run old persistence code against important saves. Use disposable worlds. Current work is uncommitted; source/artifact hashes, rather than HEAD alone, identify this witness.


## Owner rejection of the primary flame silhouette — 2026-12-16

The latest Owner review rejects the main composition, not merely its particle density. Retain ART_REVIEW_PENDING with verdict OWNER_REJECTED_MAIN_SILHOUETTE; the technical hybrid witness is preserved but is not positive art acceptance. SpellVisualClient renders only a short head/tail window of SlashSweepGeometry (.35 of the trajectory), with a mostly forward-running path. Combined with rear-camera avatar occlusion this leaves fragments instead of a clear continuous flame blade. No source change is made during the frozen crash matrix.

Required bounded correction: a coherent tapered crescent mesh with a white-yellow core, orange-red flame body and sharp broken tips; authored animated flame material; directional sweep synchronized to the existing server release/native weapon swing. Keep particles subordinate, max150 canonical normal budget, current cast/hit volume and gameplay timing. A38-emission composition is not a global skill budget. The camera must not orient the mesh; an isolated unobstructed cast and a combat sequence must distinguish the primary shape from target/attacker status feedback. An isolated test does not replace the normal gameplay witness.

Source provenance: File03 §7.2 line429 supplies client particle/mesh and150/400 rules; archived arcana_world_2d_png_asset_guidelines.md §6 lines138–149 explains PNG versus behavior and remains reference-only; current Owner instructions explicitly require the hybrid method. No exact historical three-part quotation was found. CausticAcidProjectile.java line26 applies corrosion with default visible status particles; SpellVisualClient's emission path contains no heart/green status emitter. Do not remove legitimate status/damage feedback merely to beautify a capture. Native heart-particle call-site attribution has not been re-traced in this pass.

Production stop rule: finish current loan/reward crash investigation first; do one scoped silhouette correction at the presentation gate, verify a complete motion sequence and retain unresolved art issues explicitly. Do not claim this asset release-ready or turn the requested correction into another VFX engine. No Owner Blockbench escalation is justified by this renderer composition problem.
