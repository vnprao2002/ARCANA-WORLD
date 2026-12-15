# Arcana World VFX — Phase 1.1 Foundation Hardening

**Status:** `SOURCE_HARDENED / RUNTIME_VALIDATION_PENDING`

Latest gate result: `177 tests / 36 suites / 0 failures / 0 errors`; full Gradle `build` also completed successfully.

Phase 1.1 closes the integration gaps found in the Phase 1 review without creating a second VFX engine.

## Implemented hardening

| Area | Implementation | Evidence |
|---|---|---|
| Dynamic budget | `VfxParticleBudget.updatePolicy(...)` mutates the active context in place | Pure regression tests cover FPS, Ultimate count, quality, distance, and recovery |
| Reservation accounting | Owned `reserve`, `emit(reservation, amount)`, `release`, and `cancel` APIs | Partial emission and policy-shrink tests |
| Shrink safety | Unused reservations are reclaimed when allowance falls; emitted history is never reset | `policyReductionReclaimsOutstandingReservations` |
| Coverage classification | Exact school set plus 3 Normal + 1 Ultimate per school | Negative fixtures for two/no Ultimate cases |
| VFX reference validation | Each `vfxId` must be present in the actual renderer ID set | Missing-reference fixture |
| Identifier validation | Full `arcanaworld:path` syntax and namespace are required | Invalid namespace/identifier fixture |
| Resource reload | Canonical and legacy VFX buffers are cleared by a client resource reload listener | Client source compilation; runtime reload evidence pending |
| Server boundary | Fire, Water, status, boss, and world particle paths classified separately | `VFX_PARTICLE_BUDGET.md` |

## Policy semantics

- Throttle remains `FPS < 45 OR simultaneous exploding Ultimates > 4`.
- Both conditions apply one 50% reduction, never two reductions.
- FPS `0` means unavailable and does not enter the low-FPS branch.
- `45 FPS` is not throttled.
- Odd reductions use `Math.round`, so `45 * 0.5` becomes `23`.
- Distance LOD can reduce decorative allowance but never raises a hard cap.

## Remaining integration limitations

The packet contract has a cast `instanceId` in many server paths, but default events can still use a source-based fallback. It does not expose a universal cancellation token or complete movement path. The lifecycle manager therefore preserves existing phase/position semantics and does not invent authoritative cancellation or hit confirmation.

Server-emitted vanilla particles are not counted as client procedural particles. This is intentional until runtime captures can determine whether a given event is visually duplicated and measure its separate cost.

## Gate

The Phase 1.1 source gate is the successful completion of:

```text
gradle test compileClientJava --rerun-tasks
```

This gate validates source, policy, and client compilation. It does not prove Minecraft runtime, motion, or multiplayer behavior.
