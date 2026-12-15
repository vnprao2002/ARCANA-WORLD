# Arcana World VFX — Particle Budget Contract

## Policy

| Skill class | Locked hard cap | High/Ultra target | Low-FPS or >4-Ultimate effective cap |
|---|---:|---:|---:|
| Normal | 150 | 150 | 75 |
| Ultimate | 400 | 400 | 200 |

The throttle is evaluated once as:

```text
throttle = (client FPS > 0 && client FPS < 45)
           OR simultaneous exploding Ultimates > 4
```

If both conditions are true, the 50% reduction is applied once, not twice.

## Accounting semantics

Each `VfxParticleBudget` tracks:

- authoritative visual instance ID;
- Normal/Ultimate class;
- locked hard cap;
- current effective quality/distance allowance;
- requested particles;
- granted allocation;
- emitted particles;
- rejected particles;
- outstanding reservations;
- released unused reservations;
- remaining budget and remaining allocation;
- whether the combined throttle was active.

Runtime diagnostics expose the same counters per active lifecycle instance. The accounting invariant is:

```text
granted = emitted + outstanding + released
emitted <= effective allowance <= locked hard cap
```

`requested` and `rejected` are demand diagnostics and are not included in the conservation equation. The Phase 2.1 cosmetic preview did exercise one live lifecycle instance per capture, but the procedural geometry path requested/emitted zero particles. It therefore validates lifecycle diagnostics and policy refresh only; it does not provide a global runtime particle measurement.

`request()` remains a compatibility API for synchronous callers. New deferred callers should use `reserve()`, `emit(reservation, amount)`, and `release(reservation)` so one emitter cannot consume another emitter's reservation. `tryEmit()` is the preferred operation for immediate Minecraft particle APIs.

The budget is dynamic. `VfxLifecycleManager` refreshes each active instance every render frame using current FPS, concurrent exploding Ultimate count, quality preset, and distance LOD. The object is not recreated, emitted history is not reset, and the hard cap remains immutable. If a policy reduction makes existing reservations too large, unused capacity is reclaimed; an emitter can never spend above the new allowance. If the allowance later increases, only the remaining lifetime allowance is available.

Semantics that are intentionally explicit:

- FPS `0` means unavailable measurement and does not activate the low-FPS branch.
- `45 FPS` is not throttled; only values strictly below `45` are.
- Integer reduction uses `Math.round(target * 0.5)`, so Low Normal `45` becomes `23` when throttled.
- Distance reduction is cosmetic and is applied once to the current allowance; it never raises the hard cap.

Sequential phases and multiple emitters must share the same budget object. New budget creation for a new event is currently limited by the existing packet identity semantics; the missing unique cast correlation is documented in `VFX_ARCHITECTURE.md`.

## Audited paths

| Path | Phase 1 status |
|---|---|
| Legacy client Fire direct `world.addParticle` accents | Integrated through `addBudgetedParticle` |
| Canonical cluster renderers | No direct particle API found; procedural geometry remains budget-diagnostic ready |
| `WaterClientVfxRenderer` direct client particles | No direct `addParticle` path found in audit |
| `UniversalCinematicVfxRenderer` direct client particles | No direct `addParticle` path found in audit |
| Server `ServerWorld.spawnParticles` in Fire/Water gameplay helpers | Explicitly unaccounted client-procedural path; preserved for compatibility and later audit |

## Phase 1.1 server-particle boundary audit

The server particle calls were classified rather than migrated automatically:

| Path | Classification | Duplicate risk |
|---|---|---|
| `FireVfx.impact` / `mark` | Vanilla gameplay feedback and legacy spell accents | Can coexist with the client procedural impact; retained until runtime comparison establishes whether a visual duplicate is perceptible |
| `WaterVfx.cast`, `travel`, `impact`, `active` | Vanilla water feedback; travel is server-emitted per event | Potential additive cost beside client ribbons; no client procedural budget claim is made |
| `ArcanaServerState.tickBurns` | Authoritative status feedback on burning targets | Not a skill-instance particle budget; retained for status readability |
| `ArcanaBossEntity` / `ArcanaEliteMobEntity` | Boss/beast/world feedback | Outside the five-skill client procedural slice; boss telegraph protection remains separate |

The audit found no safe basis for removing these calls without runtime observation. The project therefore reports three separate channels: client procedural particles, server-emitted vanilla particles, and custom mesh/render submissions.

Phase 2.1 therefore does not claim a global particle total or a performance pass. Those values require an authoritative skill scene and a controlled profiler capture.

