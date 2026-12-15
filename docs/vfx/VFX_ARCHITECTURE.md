# Arcana World VFX — Consolidated Foundation Architecture

## Runtime flow

```text
Server gameplay event
        |
        v
FireVfxPayload (existing packet ID)
        |
        v
ArcanaWorldClient routing
        |
        +--> VfxLifecycleManager --> canonical cluster renderer
        |        |
        |        +--> VfxParticleBudget
        |        +--> distance/FPS geometry LOD
        |        +--> duplicate/event/world cleanup
        |
        +--> legacy Fire/Water/Universal fallback paths
                 |
                 +--> direct legacy particle accents use VfxParticleBudget where audited
```

## Preserved components

- `VfxLifecycleManager` remains the single canonical lifecycle owner.
- `VfxPerformanceConfig` remains the LOD/configuration owner and now also exposes quality settings.
- `VfxRenderUtils` and the four cluster renderer classes remain unchanged as the primary procedural geometry library.
- `FireVfxPayload` and packet ID `arcanaworld:s2c_spawn_procedural_vfx` remain compatible.
- `BossTelegraphRenderer` remains outside ordinary decorative particle throttling.
- `VisualQaRunner` remains the developer-only preview path.
- `FireClientVfxRenderer`, `WaterClientVfxRenderer`, and `UniversalCinematicVfxRenderer` remain fallback/legacy paths; no large refactor was attempted before regression protection.

## Integration boundary

`VfxParticleBudget` is created once per lifecycle visual instance and refreshed in place every render frame with the current quality/FPS/Ultimate-count/distance policy. All future emitters attached to that instance must use its context. Existing server-side `ServerWorld.spawnParticles(...)` calls are authoritative vanilla-particle packets and are not silently reclassified as client procedural particles; they remain a separately measured channel documented in `VFX_PARTICLE_BUDGET.md`.

Resource reload and disconnect clear the canonical lifecycle list plus the legacy Fire, Water, Universal, and boss telegraph buffers. The reload listener also reloads cosmetic VFX configuration without changing gameplay data or packet contracts.

The current packet metadata does not provide a unique cast ID for every default event. Most normal server events use a source-derived fallback, while projectile paths can use an explicit projectile ID. The foundation preserves this contract and avoids adding a packet field. The unresolved cast-level accounting decision is recorded in `VFX_DDP_CAST_CORRELATION.md`.

`VisualQaRunner` is a cosmetic-only developer preview and may inject local payloads for the five-skill vertical slice. Its capture proves client launch, resource loading, routing reachability, and file output only; it is not an authoritative cast, hitbox, motion, performance, or multiplayer test.

