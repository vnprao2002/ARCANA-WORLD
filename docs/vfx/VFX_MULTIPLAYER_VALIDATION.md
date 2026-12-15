# Arcana World VFX — Multiplayer Validation

## Status

**`PENDING`**. The available runtime evidence is one integrated singleplayer client/server session. No dedicated server with two clients was run, so multiplayer synchronization is not validated.

## Required scenarios

- Two clients observe each of the five vertical-slice skills from first- and third-person views.
- The observing client joins after an effect starts and after it ends.
- Rapid repeated casts do not suppress legitimate events or duplicate one cast.
- Water sequential events remain associated with the correct cast.
- Wind movement and world/dimension changes do not leave trails behind.
- Disconnect, death, resource reload, and server restart clear cosmetic state.
- One, four, and five simultaneous Ultimates are observed by both clients.

Record server TPS/MSPT, client FPS/frame time, packet/event identifiers, active lifecycle instances, and any observer divergence. A cosmetic preview or integrated-world login cannot substitute for this evidence.

The cast-correlation limitation is documented in `VFX_DDP_CAST_CORRELATION.md`; no packet protocol change is claimed in Phase 2.1.
