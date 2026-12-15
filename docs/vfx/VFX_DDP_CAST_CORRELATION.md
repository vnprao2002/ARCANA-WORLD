# Design Decision Proposal — VFX Cast Correlation

**Status:** `OPEN / NO PROTOCOL CHANGE IN PHASE 2.1`

## Observed contract

`FireVfxPayload.instanceId` is encoded in the existing packet. `ArcanaServerState.sendVfx(...)` uses:

- an explicit projectile UUID low bits for projectile spawn/update/impact events;
- a source player UUID low bits for the default overload;
- `0` only when the source is unavailable.

The default value is therefore a source identity fallback, not a universally unique cast identity. The client lifecycle manager currently creates one budget per accepted visual event. It does not claim cast-level budget sharing when multiple events only share a source-derived ID.

## Five-skill implications

| Skill | Current event identity evidence | Cast-level budget conclusion |
|---|---|---|
| `fire_spark_slash` | Generic single impact event | One visual event is accounted; universal cast correlation is not proven |
| `water_jet_needle` | Generic dispatch path does not expose a dedicated cast token in the reviewed code | Shared budget across multiple rays cannot be guaranteed by the current packet |
| `earth_bulwark_wall` | Area-start/area-end events use the source fallback unless an explicit ID is supplied | Lifecycle correlation is conservative, not a cast-level guarantee |
| `wind_slipstream_dash` | One `dash` event with source entity ID | One event is accounted; movement path is not carried in the payload |
| `fire_meteor_cataclysm` | Generic Ultimate event plus source fallback | One event is accounted; preparation/impact correlation requires runtime confirmation |

## Options

1. Keep the current packet and treat every accepted event as a visual instance. This preserves compatibility but cannot prove a single budget across multi-event casts.
2. Add a dedicated cast correlation field and explicit event identity semantics. This would require a compatibility decision, codec/version review, server dispatch migration, and multiplayer regression coverage.
3. Derive client correlation from `(source, skill, tick)` heuristics. Rejected for authoritative accounting because legitimate rapid casts and network jitter can collide.

## Recommendation

Keep the current packet unchanged during Phase 2.1. Mark Water sequential shared-budget and interruption guarantees as `RUNTIME_PENDING`/`BLOCKED` where the actual event stream cannot distinguish casts. Prepare a protocol extension only after runtime logs demonstrate a real ambiguity and the design is approved.

This document prevents the source implementation from silently treating a player identity or visual event identity as a globally unique authoritative cast ID.
