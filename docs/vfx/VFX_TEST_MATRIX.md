# Arcana World VFX — Test Matrix

This is the validation plan. `PENDING` means no result is claimed until the test is actually run in the appropriate environment.

| ID | Test | Current status |
|---|---|---|
| VFX-TEST-01 | All 68 active skills have valid VFX mappings | `BUILD_VALIDATED`; `VfxCanonicalCoverageIntegrationTest` passes |
| VFX-TEST-02 | All 17 passives reflect authoritative state | `PENDING` |
| VFX-TEST-03 | Normal skill particle cap is respected | `BUILD_VALIDATED` for pure accounting policy; runtime emission audit pending |
| VFX-TEST-04 | Ultimate particle cap is respected | `BUILD_VALIDATED` for pure accounting policy; runtime emission audit pending |
| VFX-TEST-05 | Adaptive throttling covers FPS <45 and >4 Ultimates | `BUILD_VALIDATED` for combined policy/no-double-throttle and dynamic active-instance tests; runtime load evidence pending |
| VFX-TEST-06 | Interrupted casts do not produce false impacts | `PENDING` |
| VFX-TEST-07 | Telegraph geometry matches gameplay hitboxes | `PENDING` |
| VFX-TEST-08 | Projectile trails follow authoritative movement | `PENDING` |
| VFX-TEST-09 | Effects expire and release resources | `BUILD_VALIDATED` for lifecycle cleanup paths; runtime proof pending |
| VFX-TEST-10 | Death and dimension transitions clean up effects | `PARTIAL`; disconnect cleanup found, broader lifecycle pending |
| VFX-TEST-11 | Dedicated server loads without client-only errors | `BUILD_VALIDATED` for source-set separation and main/test build; dedicated-server runtime pending |
| VFX-TEST-12 | Multiple clients observe synchronized effects | `PENDING` |
| VFX-TEST-13 | Shader-disabled fallback remains functional | `PENDING` |
| VFX-TEST-14 | Compatible optional shader integration works | `N/A` until an approved optional integration exists |
| VFX-TEST-15 | Crowded combat respects global rendering budgets | `PENDING` |
| VFX-TEST-16 | Low graphics quality preserves essential telegraphs | `BUILD_VALIDATED` for preset model and telegraph protection path; visual runtime pending |
| VFX-TEST-17 | First-person and third-person attachments are correct | `PENDING` |
| VFX-TEST-18 | Resource reload does not leak rendering resources | `BUILD_VALIDATED` for reload listener and buffer cleanup path; runtime proof pending |
| VFX-TEST-19 | Boss phase visuals match authoritative transitions | `PENDING` |
| VFX-TEST-20 | VFX does not change gameplay balance | `BUILD_VALIDATED` by client-only budget/preset separation; runtime regression pending |

## Phase 1.1 regression coverage

| Check | Status | Evidence |
|---|---|---|
| 60 FPS → 30 FPS during active instance | `BUILD_VALIDATED` | Budget shrinks in place, emitted count is preserved, decorative emission stops when exhausted |
| 30 FPS → 60 FPS recovery | `BUILD_VALIDATED` | Remaining lifetime allowance becomes available without resetting history |
| Four → five → four exploding Ultimates | `BUILD_VALIDATED` | Single OR throttle policy is exercised at both boundaries |
| HIGH ↔ LOW during active instance | `BUILD_VALIDATED` | Quality policy updates the same context |
| Reservation partial emit/release | `BUILD_VALIDATED` | Owned reservation tests prevent cross-emitter consumption |
| Per-school `3 Normal + 1 Ultimate` | `BUILD_VALIDATED` | Negative classification fixtures fail as expected |
| VFX reference existence | `BUILD_VALIDATED` | Missing renderer reference fixture fails as expected |
| Server particle boundary | `STATIC_PRESENT` | Paths classified; duplicate visual cost requires runtime capture |

## Phase 2.1 runtime gate

| Check | Status | Evidence |
|---|---|---|
| Legacy reservation full/ordered/partial emission | `BUILD_VALIDATED` | Regression reproducer failed before fix; 177-test build now passes |
| Canonical renderer reference equals skill ID | `BUILD_VALIDATED` | Shared and swapped reference fixtures are rejected |
| Real client launch and resource load | `RUNTIME_PARTIAL` | Client, integrated world, resource load, and five saved preview files observed |
| Five-skill cosmetic preview artifacts | `RUNTIME_PARTIAL` | Five PNGs saved under `run/qa_runtime/vertical_slice`; not authoritative gameplay |
| Motion verification | `RUNTIME_PENDING` | No frame sequence or recording |
| Telegraph/hitbox alignment | `RUNTIME_PENDING` | No gameplay target scene |
| Particle and frame-time profiling | `PENDING` | No controlled profiler dataset |
| Dedicated server and two-client observation | `PENDING` | Not run |
| Cast-level shared accounting for multi-event skills | `BLOCKED` | Universal cast identity is not present in the current packet contract |

## Phase 2 source-only checks

The five selected renderers are source-refined and compile through `compileClientJava`. Silhouette, timing, telegraph, first/third-person attachment, and multiplayer checks remain `RUNTIME_PENDING` until Minecraft captures exist.

## Phase 1 automated evidence

The following commands completed successfully after Fabric Loom `1.7.4` was resolved from the configured repositories:

```text
gradle test compileClientJava --rerun-tasks
gradle build --rerun-tasks
BUILD SUCCESSFUL
```

Latest result: `177 tests` across `36 suites`, with `0 failures` and `0 errors`.

The automated coverage suite includes positive canonical data validation and negative cases for missing IDs, orphan IDs, duplicates, invalid IDs, and school/count contract violations. Budget tests cover hard caps, shared emitter allocation, repeated phases, combined throttle behavior, and the no-double-throttle rule.

These are source-level and pure-policy results. They do not constitute Minecraft runtime, motion, multiplayer, frame-time, or particle-counter evidence.

## Required evidence format

For each runtime test, record the Minecraft version, mod build, loader/API versions, graphics settings, client count, seed/scene, FPS, median and p95 frame time, active VFX count, particle count, draw-call count when available, server TPS/MSPT, and the exact pass/fail observation. Do not infer or fabricate measurements.

