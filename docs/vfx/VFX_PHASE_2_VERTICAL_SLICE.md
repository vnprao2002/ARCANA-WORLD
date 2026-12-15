# Arcana World VFX — Phase 2 Five-Skill Vertical Slice

**Source status:** `PHASE_2_SOURCE_IMPLEMENTED`  
**Runtime status:** `RUNTIME_AND_MOTION_PENDING`

Phase 2 refines exactly five existing canonical renderer registrations. The remaining 63 skills are intentionally unchanged.

## Shared implementation contract

- Existing `VfxLifecycleManager` and `Cluster1FundamentalVfx` are reused.
- Server-authoritative `FireVfxPayload` remains the event source.
- Geometry is cosmetic: no new gameplay projectile, block, collision, target, damage, or timing is introduced.
- All active instances receive the shared dynamic budget context.
- Essential telegraphs remain mesh geometry and are not treated as decorative particle-only output.
- A Minecraft client capture now exists for the developer-only cosmetic preview. It proves launch/resource loading and file output only; authoritative gameplay, motion, hitbox, performance, and multiplayer claims remain pending. See `VFX_PHASE_2_1_RUNTIME_VALIDATION.md` and `VFX_RUNTIME_EVIDENCE_INDEX.md`.

## Per-skill implementation records

### `arcanaworld:fire_spark_slash`

- Existing renderer: `Cluster1FundamentalVfx.renderFireSparkSlash`.
- Primary silhouette: layered three-dimensional Ignited Crescent.
- Motion: eased directional sweep, expanding reach, then cooling ember shards.
- Materials: dark red combustion shell, yellow-orange core, darker trailing edge.
- Gameplay alignment: uses payload direction and existing radius/origin; no melee range change.
- Quality fallback: segment count and ember count follow existing LOD.
- Runtime evidence: pending first/third-person capture and hitbox alignment.

### `arcanaworld:water_jet_needle`

- Existing renderer: `Cluster1FundamentalVfx.renderWaterJetNeedle`.
- Primary silhouette: three narrow Hydraulic Needle Array streams.
- Motion: pressure ribbons converge and release forward; tapered tips and small secondary droplets decay with the event.
- Materials: cyan liquid ribbon, pale high-pressure core, translucent droplet accents.
- Gameplay alignment: uses server direction and event duration; does not create projectile entities or target impacts.
- Quality fallback: three lanes remain bounded and geometry is LOD-scaled by the lifecycle manager.
- Runtime evidence: pending sequential-event ordering and shared-budget capture.

### `arcanaworld:earth_bulwark_wall`

- Existing renderer: `Cluster1FundamentalVfx.renderEarthBulwarkWall`.
- Primary silhouette: five angular Tectonic Bulwark slabs.
- Motion: eased ground rise, stable wall phase, bounded fade; local footprint ring and fractures remain cosmetic.
- Materials: matte mineral browns with restrained contrast and no full-surface emissive treatment.
- Gameplay alignment: footprint is derived from payload radius and direction; no temporary gameplay blocks or collision are created.
- Quality fallback: slab count remains fixed for readable barrier silhouette; segments and fracture detail are LOD-scaled.
- Runtime evidence: pending placement and expiration comparison against the authoritative barrier.

### `arcanaworld:wind_slipstream_dash`

- Existing renderer: `Cluster1FundamentalVfx.renderWindSlipstreamDash`.
- Primary silhouette: curved Aerodynamic Slipstream wake ribbons.
- Motion: immediate release, interpolated curved streaks, accelerated taper and short residual fade.
- Materials: pale mint airflow with a brighter narrow core.
- Gameplay alignment: follows payload direction and does not add anticipation, distance, or an invented movement path.
- Quality fallback: ribbon count and geometry remain bounded by LOD.
- Runtime evidence: pending movement attachment and teleport/world-change cleanup capture.

### `arcanaworld:fire_meteor_cataclysm`

- Existing renderer: `Cluster1FundamentalVfx.renderFireMeteorCataclysm`.
- Primary silhouette: faceted Atmospheric Cataclysm meteor with directional descent trails.
- Motion: persistent ground telegraph, quadratic skyfall, localized impact shockwave, cooling debris.
- Materials: dark fragmented exterior, hot orange core, controlled red-orange aftermath.
- Gameplay alignment: uses existing radius and event duration; no additional impact targets or damage are implied.
- Quality fallback: telegraph remains readable while decorative detail scales; Ultimate budget remains capped at `400` before adaptive reduction.
- Runtime evidence: pending one/four/five-Ultimate stress capture and telegraph footprint comparison.

## Evidence boundary

`compileClientJava` proves that the renderer source integrates with the Fabric client source set. It does not prove motion continuity, depth behavior, visual attachment, server synchronization, or performance. Those checks remain in the runtime checklist and must be recorded from actual Minecraft sessions.
