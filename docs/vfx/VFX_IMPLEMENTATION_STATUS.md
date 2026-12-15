# Arcana World VFX — Implementation Status

## Status legend

| Status | Meaning |
|---|---|
| `STATIC_PRESENT` | Code or data is present and was inspected statically |
| `STATIC_GAP` | Required structural capability was not found or is incomplete |
| `RUNTIME_PENDING` | Requires actual Minecraft execution evidence |
| `BUILD_VALIDATED` | The relevant Gradle source/test task completed successfully |
| `RUNTIME_PARTIAL` | A real Minecraft run produced limited evidence, but not a complete acceptance gate |
| `BLOCKED_OFFLINE` | Historical status: validation could not run because a required dependency was unavailable offline |

## Current status

| Area | Status | Evidence / next action |
|---|---|---|
| Canonical 68 skill data | `STATIC_PRESENT` | 68 unique JSON IDs under `data/arcanaworld/skills` |
| 68 skill renderer registrations | `STATIC_PRESENT` | 68 `reg("...")` entries in Cluster 1–4 |
| Automated 68-skill coverage contract | `BUILD_VALIDATED` | `VfxCanonicalCoverageIntegrationTest` validates canonical JSON, gameplay IDs, renderer IDs, duplicates, orphans, and count invariants |
| Five-beat choreography | `STATIC_PRESENT` | Lifecycle phases and per-skill renderers exist, but timing semantics need runtime review |
| Server-authoritative VFX event | `STATIC_PRESENT` | `FireVfxPayload` registered as `s2c_spawn_procedural_vfx` |
| Compact position/direction/radius/duration contract | `STATIC_PRESENT` | Payload exposes canonical aliases `vfxId`, `origin`, and `dir` |
| Rejected/interrupted cast suppression | `STATIC_GAP` | Needs dedicated regression tests around server rejection and interruption paths |
| Normal/Ultimate particle budgets | `BUILD_VALIDATED` | `VfxParticleBudget` provides shared per-instance allocation/emission accounting; lifecycle creates one budget per accepted event |
| FPS <45 reduction | `BUILD_VALIDATED` | `VfxBudgetPolicy` applies one 50% reduction below 45 FPS |
| >4 simultaneous Ultimate reduction | `BUILD_VALIDATED` | `VfxBudgetPolicy` applies the same single throttle when more than four exploding Ultimates are active |
| Distance culling and LOD | `STATIC_PRESENT` | Full/medium/cull distances exist in `VfxPerformanceConfig` |
| Low/Medium/High/Ultra user presets | `BUILD_VALIDATED` | `VfxQualityPreset` and persisted `arcanaworld-vfx.properties` configuration are implemented |
| Boss telegraph readability | `STATIC_PRESENT` | Dedicated `BossTelegraphRenderer` path exists outside ordinary particle LOD |
| Passive VFX synchronization | `STATIC_GAP` | Passive gameplay definitions are canonical; visual sync coverage needs implementation audit |
| Weapon VFX coverage | `STATIC_GAP` | 28 weapon definitions exist; event/render coverage is not complete in this audit |
| Dedicated server isolation | `STATIC_PRESENT` | Split client source set and client entrypoint are configured |
| Main/test build | `BUILD_VALIDATED` | Gradle `test`, `compileClientJava`, and full `build` completed successfully; latest suite is 177 tests |
| Client source compilation | `BUILD_VALIDATED` | Gradle `compileClientJava` completed successfully, including the Phase 2 renderer and reload-listener changes |
| Motion verification | `RUNTIME_PENDING` | Requires Minecraft client capture and frame inspection |
| Multiplayer verification | `RUNTIME_PENDING` | Requires two-client or server/client runtime evidence |

## Phase 2.1 runtime validation status

| Area | Status | Evidence / next action |
|---|---|---|
| Legacy reservation regression | `BUILD_VALIDATED` | Defect reproduced before fix; full/ordered/partial legacy reservation tests now pass |
| Renderer-reference identity | `BUILD_VALIDATED` | Canonical `skill.id == vfxId`; shared/swapped negative fixtures pass |
| Real client launch and resource load | `RUNTIME_PARTIAL` | Minecraft 1.21.1 session loaded 56 mods, 68 skills, an integrated world, and saved five preview files |
| Five-skill cosmetic capture | `RUNTIME_PARTIAL` | PNGs exist and each final snapshot had one active synthetic cosmetic instance; not authoritative gameplay |
| Motion and visual acceptance | `RUNTIME_PENDING` | Requires authoritative frame sequence and camera review |
| Performance baseline | `RUNTIME_PENDING` | Requires controlled profiler dataset; logged FPS is not a benchmark |
| Multiplayer validation | `RUNTIME_PENDING` | Requires dedicated server and two clients |
| Universal cast correlation | `BLOCKED` | Current packet contract lacks a unique token for every cast; see `VFX_DDP_CAST_CORRELATION.md` |

## Phase 1.1 hardening status

| Area | Status | Evidence / next action |
|---|---|---|
| Dynamic active-instance budget | `BUILD_VALIDATED` | In-place policy refresh preserves emitted history and reclaims unused reservations on shrink |
| Reservation ownership/release | `BUILD_VALIDATED` | Pure tests cover partial emission, cancellation, policy shrink, and repeated allocation |
| Per-school coverage classification | `BUILD_VALIDATED` | Exact 17-school contract with `3 Normal + 1 Ultimate` per school |
| VFX reference validation | `BUILD_VALIDATED` | Each canonical `vfxId` must exist in the actual renderer ID set |
| Server particle boundary | `STATIC_PRESENT` | Fire/Water/status/boss paths classified in `VFX_PARTICLE_BUDGET.md`; runtime duplicate-cost measurement pending |
| Resource reload cleanup | `BUILD_VALIDATED` | Client reload listener clears canonical and legacy VFX buffers; Minecraft reload runtime proof pending |

## Phase 2 vertical slice source status

The five selected canonical renderers now have distinct procedural compositions in `Cluster1FundamentalVfx`:

| Skill | Source status | Runtime status |
|---|---|---|
| `fire_spark_slash` | `SOURCE_REFINED` — layered Ignited Crescent | `RUNTIME_PENDING` |
| `water_jet_needle` | `SOURCE_REFINED` — Hydraulic Needle Array | `RUNTIME_PENDING` |
| `earth_bulwark_wall` | `SOURCE_REFINED` — Tectonic Bulwark slabs/fractures | `RUNTIME_PENDING` |
| `wind_slipstream_dash` | `SOURCE_REFINED` — Aerodynamic Slipstream ribbons | `RUNTIME_PENDING` |
| `fire_meteor_cataclysm` | `SOURCE_REFINED` — Atmospheric Cataclysm meteor/impact composition | `RUNTIME_PENDING` |

## Phase 1 consolidation notes

Phase 1 extends the existing `VfxLifecycleManager`, `VfxPerformanceConfig`, payload routing, cluster renderers, and QA runner. It does not add a parallel manager or replace the 68 registrations.

The client procedural Fire accent path is budgeted through the shared accounting helper. Server-side vanilla `ServerWorld.spawnParticles` calls remain an explicit integration boundary because they are emitted by the server particle system rather than the client procedural emitter. They must be measured separately before being folded into a global cross-channel budget.

The current packet contract also does not provide a globally unique cast identifier for every event. Duplicate suppression therefore uses the supplied non-zero instance ID when available, with conservative skill/phase/position matching. Runtime validation must confirm that this does not suppress legitimate rapid repeats.

## Canonical passive inventory

| Type | Passive IDs |
|---|---|
| A — Always Active | `fire_ember_affinity`, `wind_lightness`, `poison_toxic_affinity`, `spatial_stability` |
| B — Manual Stance | `metal_guard_assault`, `shadow_veil_assault`, `sound_resonance_modes`, `gravity_polarity` |
| C — Conditional Reaction | `water_tidal_response`, `earth_stone_anchor`, `plant_living_bark`, `ice_frost_reaction`, `light_last_bastion`, `blood_sanguine_instinct` |
| D — Accumulation | `lightning_voltage_reservoir`, `chrono_temporal_rhythm`, `chaos_entropy_cycle` |

## Canonical weapon inventory for the next audit batch

The SSOT contains 28 weapons across 10 archetypes. The following IDs are the complete inventory; their individual event coverage remains a Phase 0 follow-up rather than a claim of implementation completeness.

Complete unique ID set: `toxic_needle_blowpipe`, `hunter_officer_saber`, `tidal_edge`, `gale_chakram`, `botanical_thorn_whip`, `hunter_restraint_net_launcher`, `cryo_scythe`, `shadow_stiletto`, `terran_sledgehammer`, `radiant_smite_mace`, `syndicate_experimental_rail_pistol`, `plasma_energy_revolver`, `sound_resonance_tuning_blade`, `flamebound_sword`, `spatial_severance_katana`, `lightning_lance`, `darkflame_blade`, `chaos_reaper_greatsword`, `necromantic_bone_staff`, `arcana_spear`, `arcana_halberd`, `dual_daggers`, `impact_gauntlets`, `arcana_crossbow`, `repeater_crossbow`, `arcane_rifle`, `arcane_focus`, `arcane_scattergun`.

| Archetype | Weapon IDs |
|---|---|
| Fast Combo | `hunter_officer_saber`, `shadow_stiletto`, `dual_daggers` |
| Heavy Impact | `terran_sledgehammer`, `radiant_smite_mace`, `flamebound_sword`, `darkflame_blade`, `chaos_reaper_greatsword`, `arcana_halberd`, `impact_gauntlets` |
| Reach & Zoning | `tidal_edge`, `lightning_lance`, `arcana_spear`, `arcana_halberd` |
| Ranged Precision | `toxic_needle_blowpipe`, `syndicate_experimental_rail_pistol`, `arcana_crossbow`, `arcane_rifle` |
| Ranged Burst | `gale_chakram`, `plasma_energy_revolver`, `repeater_crossbow`, `arcane_scattergun` |
| Defensive Counter | `sound_resonance_tuning_blade`, `impact_gauntlets` |
| Mobility | `hunter_officer_saber`, `gale_chakram`, `shadow_stiletto`, `spatial_severance_katana`, `dual_daggers` |
| Crowd Control | `botanical_thorn_whip`, `cryo_scythe`, `chaos_reaper_greatsword`, `arcane_scattergun` |
| Utility / Capture | `toxic_needle_blowpipe`, `hunter_restraint_net_launcher`, `botanical_thorn_whip` |
| Spell Catalyst | `necromantic_bone_staff`, `arcane_focus` |

Some weapons intentionally appear under primary and secondary archetypes; the inventory count is 28 unique IDs, not the number of table memberships.

