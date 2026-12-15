# Arcana World VFX — Phase 2 Vertical Slice Plan

Phase 1.1 hardens the foundation and Phase 2 source work refines exactly these five canonical skills. No runtime or motion validation is claimed yet.

| Skill | Canonical timing | Foundation checks |
|---|---:|---|
| `arcanaworld:fire_spark_slash` | 4 ticks / 200 ms | `SOURCE_REFINED`: layered crescent core/edge, directional ember shards, budget path |
| `arcanaworld:water_jet_needle` | 2 ticks / 100 ms | `SOURCE_REFINED`: pressure ribbons, tapered needles, secondary droplets |
| `arcanaworld:earth_bulwark_wall` | 4 ticks / 200 ms | `SOURCE_REFINED`: rising slabs, local footprint, ground fracture accents |
| `arcanaworld:wind_slipstream_dash` | 0 ticks / instant | `SOURCE_REFINED`: immediate curved wake ribbons; no artificial hold |
| `arcanaworld:fire_meteor_cataclysm` | 30 ticks / 1.5 s | `SOURCE_REFINED`: faceted meteor, descent trails, telegraph, impact debris |

## Source implementation contract

- All five skills reuse the existing `Cluster1FundamentalVfx` registrations and `VfxLifecycleManager`.
- Geometry is cosmetic and does not create blocks, projectiles, collision, damage, or new targets.
- The renderer receives server-authored origin, direction, radius, phase, and duration. No unrepresented impact confirmation is invented.
- `fire_meteor_cataclysm` remains capped by the Ultimate budget and keeps the ground telegraph independent from decorative particle reduction.
- The current packet does not expose a full movement path or explicit cancellation token; attachment/interruption limitations remain documented until runtime evidence or a locked packet extension exists.

## Runtime checklist

- [ ] Visual timing matches canonical cast ticks.
- [ ] Telegraph shape and radius match gameplay data.
- [ ] First-person attachment is readable.
- [ ] Third-person attachment is readable.
- [ ] Interrupted/rejected cast does not show a false impact.
- [ ] Duplicate packets do not double-render.
- [ ] Budget diagnostics show shared accounting across phases.
- [ ] Low quality preserves essential telegraph geometry.
- [ ] Resource reload and world change release instances.
- [ ] Two clients observe the same authoritative event.
- [ ] No gameplay value changes occur.

Until these checks are run in Minecraft, the vertical slice remains `PREPARED / RUNTIME_PENDING`.

