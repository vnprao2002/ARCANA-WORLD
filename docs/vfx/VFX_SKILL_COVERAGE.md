# Arcana World VFX — Canonical Skill Coverage

**Source:** `src/main/resources/data/arcanaworld/skills/*.json` and `docs/integrated_rework/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md`  
**Static result:** 68 JSON definitions, 68 unique IDs, 51 normal skills, 17 Ultimates  
**Phase 1.1 validator result:** exact 17 canonical school IDs, 3 Normal + 1 Ultimate per school, valid `arcanaworld:` identifiers, and each `vfxId` checked against the actual renderer registration set  
**Runtime result:** pending runtime and motion verification

The table below is generated from the canonical JSON fields. `VFX ID` currently equals the canonical skill ID in all 68 definitions. `Static status` means the matching per-skill renderer registration was found in the client cluster registry; it does not mean the effect has been runtime-verified.

| Skill ID | School | Class | Role | Cast | Target | Cast ticks | Range | Max targets | VFX ID | Static status |
|---|---|---|---|---|---|---:|---:|---:|---|---|
| `blood_boiling_surge` | blood | Normal | CONTROL | GROUND_ERUPTION | GROUND_TARGET | 10 | 14 | 8 | `arcanaworld:blood_boiling_surge` | MAPPED |
| `blood_crimson_dragon` | blood | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 24 | 24 | 16 | `arcanaworld:blood_crimson_dragon` | MAPPED |
| `blood_spike_lance` | blood | Normal | SINGLE_TARGET_CADENCE | INSTANT | LINE_BOX | 4 | 18 | 2 | `arcanaworld:blood_spike_lance` | MAPPED |
| `blood_tether_curse` | blood | Normal | CONTROL | INSTANT | SPHERE_AOE | 6 | 12 | 1 | `arcanaworld:blood_tether_curse` | MAPPED |
| `chaos_entropy_bolt` | chaos | Normal | SINGLE_TARGET_CADENCE | INSTANT | SPHERE_AOE | 4 | 20 | 3 | `arcanaworld:chaos_entropy_bolt` | MAPPED |
| `chaos_entropy_nova` | chaos | Normal | BURST | INSTANT | SPHERE_AOE | 12 | 18 | 12 | `arcanaworld:chaos_entropy_nova` | MAPPED |
| `chaos_genesis_collapse` | chaos | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 35 | 26 | 16 | `arcanaworld:chaos_genesis_collapse` | MAPPED |
| `chaos_rift_trap` | chaos | Normal | CONTROL | INSTANT | GROUND_TARGET | 8 | 14 | 6 | `arcanaworld:chaos_rift_trap` | MAPPED |
| `chrono_absolute_stasis` | chrono | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 30 | 15 | 16 | `arcanaworld:chrono_absolute_stasis` | MAPPED |
| `chrono_deceleration_zone` | chrono | Normal | CONTROL | INSTANT | SPHERE_AOE | 6 | 14 | 10 | `arcanaworld:chrono_deceleration_zone` | MAPPED |
| `chrono_paradox_reversal` | chrono | Normal | BURST | INSTANT | SPHERE_AOE | 8 | 16 | 6 | `arcanaworld:chrono_paradox_reversal` | MAPPED |
| `chrono_velocity_arrow` | chrono | Normal | SINGLE_TARGET_CADENCE | INSTANT | SPHERE_AOE | 6 | 26 | 2 | `arcanaworld:chrono_velocity_arrow` | MAPPED |
| `earth_bulwark_wall` | earth | Normal | DEFENSE_BARRIER | INSTANT | GROUND_TARGET | 4 | 4 | 6 | `arcanaworld:earth_bulwark_wall` | MAPPED |
| `earth_continental_fracture` | earth | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 20 | 14 | 16 | `arcanaworld:earth_continental_fracture` | MAPPED |
| `earth_pebble_burst` | earth | Normal | SINGLE_TARGET_CADENCE | GROUND_ERUPTION | GROUND_TARGET | 5 | 14 | 2 | `arcanaworld:earth_pebble_burst` | MAPPED |
| `earth_spike_line` | earth | Normal | BURST | INSTANT | LINE_BOX | 8 | 15 | 8 | `arcanaworld:earth_spike_line` | MAPPED |
| `fire_meteor_cataclysm` | fire | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 30 | 30 | 16 | `arcanaworld:fire_meteor_cataclysm` | MAPPED |
| `fire_serpent_surge` | fire | Normal | BURST | INSTANT | SPHERE_AOE | 8 | 22 | 8 | `arcanaworld:fire_serpent_surge` | MAPPED |
| `fire_spark_slash` | fire | Normal | SINGLE_TARGET_CADENCE | INSTANT | SELF | 4 | 4 | 3 | `arcanaworld:fire_spark_slash` | MAPPED |
| `fire_thermal_vortex` | fire | Normal | CONTROL | INSTANT | SPHERE_AOE | 10 | 8 | 8 | `arcanaworld:fire_thermal_vortex` | MAPPED |
| `gravity_event_horizon` | gravity | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 26 | 24 | 16 | `arcanaworld:gravity_event_horizon` | MAPPED |
| `gravity_pulse_blast` | gravity | Normal | SINGLE_TARGET_CADENCE | INSTANT | SPHERE_AOE | 3 | 8 | 5 | `arcanaworld:gravity_pulse_blast` | MAPPED |
| `gravity_singularity_pull` | gravity | Normal | CONTROL | INSTANT | SPHERE_AOE | 10 | 18 | 12 | `arcanaworld:gravity_singularity_pull` | MAPPED |
| `gravity_zero_field` | gravity | Normal | SUMMON_ZONE | INSTANT | CYLINDER_ZONE | 6 | 14 | 8 | `arcanaworld:gravity_zero_field` | MAPPED |
| `ice_absolute_zero` | ice | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 25 | 12 | 16 | `arcanaworld:ice_absolute_zero` | MAPPED |
| `ice_blizzard_nova` | ice | Normal | BURST | SUSPENSION | SPHERE_AOE | 10 | 16 | 8 | `arcanaworld:ice_blizzard_nova` | MAPPED |
| `ice_glacial_wall` | ice | Normal | DEFENSE_BARRIER | INSTANT | SELF | 5 | 4 | 5 | `arcanaworld:ice_glacial_wall` | MAPPED |
| `ice_shard_flurry` | ice | Normal | SINGLE_TARGET_CADENCE | MULTI_POINT | SPHERE_AOE | 4 | 18 | 3 | `arcanaworld:ice_shard_flurry` | MAPPED |
| `light_beam_lance` | light | Normal | SINGLE_TARGET_CADENCE | INSTANT | LINE_BOX | 2 | 24 | 4 | `arcanaworld:light_beam_lance` | MAPPED |
| `light_divine_retribution` | light | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 24 | 25 | 16 | `arcanaworld:light_divine_retribution` | MAPPED |
| `light_purifying_bloom` | light | Normal | UTILITY | INSTANT | SPHERE_AOE | 6 | 6 | 6 | `arcanaworld:light_purifying_bloom` | MAPPED |
| `light_solar_flare` | light | Normal | CONTROL | INSTANT | SPHERE_AOE | 10 | 16 | 10 | `arcanaworld:light_solar_flare` | MAPPED |
| `lightning_flash_step` | lightning | Normal | MOBILITY | INSTANT | SPHERE_AOE | 0 | 11 | 4 | `arcanaworld:lightning_flash_step` | MAPPED |
| `lightning_jolt` | lightning | Normal | SINGLE_TARGET_CADENCE | CHAIN | SPHERE_AOE | 2 | 18 | 3 | `arcanaworld:lightning_jolt` | MAPPED |
| `lightning_pylon_array` | lightning | Normal | SUMMON_ZONE | INSTANT | CYLINDER_ZONE | 8 | 14 | 8 | `arcanaworld:lightning_pylon_array` | MAPPED |
| `lightning_thunder_lance` | lightning | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 24 | 28 | 16 | `arcanaworld:lightning_thunder_lance` | MAPPED |
| `metal_colossus_aegis` | metal | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 20 | 10 | 16 | `arcanaworld:metal_colossus_aegis` | MAPPED |
| `metal_magnetic_grasp` | metal | Normal | CONTROL | INSTANT | SPHERE_AOE | 6 | 10 | 5 | `arcanaworld:metal_magnetic_grasp` | MAPPED |
| `metal_shrapnel_needle` | metal | Normal | SINGLE_TARGET_CADENCE | INSTANT | SPHERE_AOE | 3 | 20 | 2 | `arcanaworld:metal_shrapnel_needle` | MAPPED |
| `metal_sword_storm` | metal | Normal | BURST | INSTANT | SPHERE_AOE | 8 | 16 | 10 | `arcanaworld:metal_sword_storm` | MAPPED |
| `plant_bramble_patch` | plant | Normal | SUMMON_ZONE | INSTANT | CYLINDER_ZONE | 8 | 14 | 10 | `arcanaworld:plant_bramble_patch` | MAPPED |
| `plant_grasping_roots` | plant | Normal | CONTROL | MULTI_POINT | SPHERE_AOE | 5 | 12 | 4 | `arcanaworld:plant_grasping_roots` | MAPPED |
| `plant_primeval_grove` | plant | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 22 | 14 | 16 | `arcanaworld:plant_primeval_grove` | MAPPED |
| `plant_thorn_dart` | plant | Normal | SINGLE_TARGET_CADENCE | INSTANT | SPHERE_AOE | 3 | 16 | 1 | `arcanaworld:plant_thorn_dart` | MAPPED |
| `poison_acid_spit` | poison | Normal | SINGLE_TARGET_CADENCE | INSTANT | SPHERE_AOE | 3 | 16 | 3 | `arcanaworld:poison_acid_spit` | MAPPED |
| `poison_epidemic_burst` | poison | Normal | BURST | CHAIN | SPHERE_AOE | 8 | 15 | 6 | `arcanaworld:poison_epidemic_burst` | MAPPED |
| `poison_miasma_veil` | poison | Normal | CONTROL | INSTANT | SPHERE_AOE | 6 | 12 | 8 | `arcanaworld:poison_miasma_veil` | MAPPED |
| `poison_plague_deluge` | poison | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 24 | 24 | 16 | `arcanaworld:poison_plague_deluge` | MAPPED |
| `shadow_dagger_strike` | shadow | Normal | SINGLE_TARGET_CADENCE | INSTANT | SPHERE_AOE | 2 | 15 | 2 | `arcanaworld:shadow_dagger_strike` | MAPPED |
| `shadow_eclipse_annihilation` | shadow | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 20 | 14 | 16 | `arcanaworld:shadow_eclipse_annihilation` | MAPPED |
| `shadow_grave_grasp` | shadow | Normal | CONTROL | INSTANT | SPHERE_AOE | 6 | 12 | 6 | `arcanaworld:shadow_grave_grasp` | MAPPED |
| `shadow_mirage_slash` | shadow | Normal | BURST | MULTI_POINT | SPHERE_AOE | 8 | 14 | 6 | `arcanaworld:shadow_mirage_slash` | MAPPED |
| `sound_barrier_wall` | sound | Normal | DEFENSE_BARRIER | INSTANT | SELF | 4 | 3.5 | 6 | `arcanaworld:sound_barrier_wall` | MAPPED |
| `sound_cacophony_ruin` | sound | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 22 | 14 | 16 | `arcanaworld:sound_cacophony_ruin` | MAPPED |
| `sound_resonance_shatter` | sound | Normal | BURST | INSTANT | SPHERE_AOE | 8 | 16 | 8 | `arcanaworld:sound_resonance_shatter` | MAPPED |
| `sound_ripple_dart` | sound | Normal | SINGLE_TARGET_CADENCE | INSTANT | CONE | 2 | 12 | 4 | `arcanaworld:sound_ripple_dart` | MAPPED |
| `spatial_gate_barrage` | spatial | Normal | BURST | MULTI_POINT | SPHERE_AOE | 10 | 20 | 8 | `arcanaworld:spatial_gate_barrage` | MAPPED |
| `spatial_reality_severance` | spatial | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 28 | 22 | 16 | `arcanaworld:spatial_reality_severance` | MAPPED |
| `spatial_rift_blade` | spatial | Normal | SINGLE_TARGET_CADENCE | INSTANT | SPHERE_AOE | 3 | 16 | 3 | `arcanaworld:spatial_rift_blade` | MAPPED |
| `spatial_swap_matrix` | spatial | Normal | MOBILITY | INSTANT | SPHERE_AOE | 4 | 20 | 2 | `arcanaworld:spatial_swap_matrix` | MAPPED |
| `water_bubble_prison` | water | Normal | CONTROL | INSTANT | SPHERE_AOE | 6 | 12 | 1 | `arcanaworld:water_bubble_prison` | MAPPED |
| `water_jet_needle` | water | Normal | SINGLE_TARGET_CADENCE | SEQUENTIAL | SPHERE_AOE | 2 | 20 | 6 | `arcanaworld:water_jet_needle` | MAPPED |
| `water_leviathan_maelstrom` | water | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 25 | 24 | 16 | `arcanaworld:water_leviathan_maelstrom` | MAPPED |
| `water_tidal_wave` | water | Normal | BURST | INSTANT | LINE_BOX | 12 | 16 | 10 | `arcanaworld:water_tidal_wave` | MAPPED |
| `wind_razor_blade` | wind | Normal | SINGLE_TARGET_CADENCE | INSTANT | SPHERE_AOE | 2 | 18 | 3 | `arcanaworld:wind_razor_blade` | MAPPED |
| `wind_slipstream_dash` | wind | Normal | MOBILITY | INSTANT | SPHERE_AOE | 0 | 10 | 4 | `arcanaworld:wind_slipstream_dash` | MAPPED |
| `wind_typhoon_vortex` | wind | Normal | BURST | RECURSIVE | SPHERE_AOE | 6 | 16 | 10 | `arcanaworld:wind_typhoon_vortex` | MAPPED |
| `wind_vacuum_tempest` | wind | Ult | ULTIMATE | SKYFALL | GROUND_TARGET | 18 | 12 | 16 | `arcanaworld:wind_vacuum_tempest` | MAPPED |

## Coverage interpretation

- `MAPPED` = canonical JSON ID has a matching renderer registration in the four cluster classes and the VFX reference validator can resolve the canonical `vfxId` against that registration set.
- `RUNTIME_PENDING` = no Minecraft motion capture or multiplayer observation has been performed in this audit.
- The VFX ID values are cosmetic references. They do not authorize new gameplay, damage, hitbox, target, or timing behavior.

