# First playable content manifest

> Current scoped precedence (2026-12-17): OAD-AWAKENING-01 supersedes older Fire-only **production default** language below. Canonical random awakening awaits the missing school-selection decision; no automatic Fire/Spark grant to other schools, reroll or reset is approved. Prior loan/training/reward contracts and explicitly isolated Fire regression fixtures remain traceable. This note changes no implementation or gameplay parameter.

Base170d186; current branch `remake/r2-foundation` (interface work originated on `codex/first-playable-interface`; checkpoint335b1e5). Owner permits conditional R3 entry; Full R2 remains PENDING. **Custom content IDs and scoped onboarding are OWNER_APPROVED (OAD-ONBOARDING-01).** The attached Conditional R3 Implementation prompt explicitly requires ID approval before gameplay code. Shared UI components, sprites and a read-only skill-library preview are independently authorized.

## Revised custom-content proposal — supersedes rejected Vanilla-first selection

Owner rejected the Vanilla-first IDs below. **They are not approved gameplay scope.** Owner approved Fire-only onboarding for R3, the official permanent Spark Slash core handler/icon/basic VFX, preserving R4 five-skill acceptance, leaving awakening/cost/burden TBD and stance unbound. Owner has now explicitly approved the following custom IDs and simultaneous gameplay/asset production.

| Responsibility | Official proposed ID | Canonical constraints | Approval |
|---|---|---|---|
| School / active | `arcanaworld:fire`, `arcanaworld:fire_spark_slash` |14mana,1.2sCD,4cast ticks,4m,8HP,max3targets; protected JSON unchanged | OWNER_APPROVED_SCOPE |
| Weapon | `arcanaworld:arcana_spear` |File05 item195/File04 #20;T2;7.5Dmg/1.35attacks·s/4.5m;+25%anti-charge,−20%inside1.8m | OWNER_APPROVED |
| Enemy | `arcanaworld:caustic_spider` |File08;56HP/2armor/6.5Dmg/speed0.34;wall climb/leap6m;acid10m,−15%armor/−40%speed3.5s;Fire140%,Poison20% | OWNER_APPROVED |
| Primary reward | `arcanaworld:raw_verdant` |File05 item010;File08 spider loot50%; keep other canonical drops (extract35%/string/25Poison-or-PlantEXP) tracked, not silently discarded | OWNER_APPROVED |
| NPC | `arcanaworld:arcana_npc`, role `registration_official` |Existing registry identity/source; new independent model/texture/onboarding handler; no legacy NPC engine | OWNER_APPROVED |

Why this combination: the spear is one of the earliest custom combat weapons; the spider is weak to Fire and its leap exercises the spear's official anti-charge mechanic. This uses actual mod identities and complete custom visual assets, not renamed Vanilla substitutes. Geometry/renderer/AI APIs may reuse suitable Vanilla technical primitives.

Approved scoped access (OAD-ONBOARDING-01): the canonical spear recipe depends on T2 forging content outside R3. Approved **one-time registration training loan of one arcana_spear**, retaining its canonical stats/recipe, only for this onboarding scope. Approved registration NPC near new-world spawn and a player-started training encounter using the real caustic_spider; do not mark its natural biome/worldgen complete. These availability rules are now Owner-approved for the tutorial scope only. Exact acid projectile damage/cooldown, attack-state timings, weapon durability is650 (File04§3.5 Tier2); loot quantities/routing are now Owner-approved; remaining exact behavior timings must be read from authoritative definitions; never copy unreviewed legacy defaults.

Asset production scope: own editable spear model+32px texture; own spider geometry/128px texture/walk/leap/acid animations; own registrar humanoid geometry/128px texture/idle/walk/interact; own reward sprite under a new unprotected production path; own Spark Slash16px icon and slash/trail textures; shared GUI atlas/HUD. Existing protected files are not overwritten. AI attempts every asset; no Owner Blockbench assignment is currently justified.

## Approved decisions and remaining gates

Owner has approved conditional R3 entry; Fire-only onboarding; the permanent canonical Spark Slash core handler, custom icon and basic VFX; no multi-school/resonance; unresolved awakening/cost/burden remain TBD; stance unbound and Hold G preserved. OAD-ONBOARDING-01 additionally approves the custom IDs, scoped loan/encounter access, loan restrictions and exactly-once canonical loot/nature-EXP receipt rules.

The previous Vanilla-first selection was rejected and is superseded. It is not current scope and its old approval requests are closed. Vanilla technical APIs and test fixtures remain permitted; iron sword, Zombie, rotten flesh and villager are not R3 content acceptance substitutes.

Implementation gates: full server-enforced loan lifecycle and cross-file recovery, official spider AI/combat/loot, safe registrar placement, actual asset integration, development-client screenshots and normal-controls gameplay validation. Resolve remaining canonical behavior details before enabling them. Canonical additional spider drops and EXP are not silently removed. New official content must ship logic and assets together; no temporary weakened or renamed substitutes.

## Independently authorized UI work

Modern Magitech Pixel Art / Vanilla Plus theme; 66-region 256x256 atlas, logical-pixel layouts, Minecraft font and additive English/Vietnamese localization. Skill-library preview is read-only, labeled preview and cannot grant skills, mana, items or progression. HUD renders only actual received owner-state. See GUI_DESIGN_SYSTEM.md and GUI_SCREEN_MANIFEST.md for source paths, integration and runtime limitations.

Acceptance dimensions stay separate: design approval, build, UI runtime, gameplay loop, multiplayer and full content. No debug command as the main loop. R3 is not COMPLETE while gameplay decisions or runtime gates remain open.

## Loot and loan acceptance

See OAD-ONBOARDING-01 in the Decision Log. Extract is official item154/T3 and requires its own pixel sprite. The approved loan cannot be handed out until server restrictions and durable grant/revoke consistency have evidence. Asset creation alone does not close any gameplay gate.

## Current implementation and acceptance

Own content and normal-input registration/combat/reward/restart path have candidate implementations and one actual development-client validation. See ONBOARDING_SPEC.md for the permanent contract, GUI_SCREEN_MANIFEST.md for screenshot scope and ASSET_QUALITY_REVIEW.md for defects. This is not full content or art acceptance. Loan/reward abrupt-crash coverage, final motion/transform/localization review and the intermittent handshake investigation remain open. Dedicated multiplayer remains Owner-deferred; all current authored assets remain ART_REVIEW_PENDING.
