# Arcana World VFX — Phase 2.1 Runtime Validation

## Gate status

**`PHASE_2_1A_BUILD_VALIDATED` — `RUNTIME_PARTIAL` / `MOTION_PENDING`**

Phase 2.1A foundation hardening is build-validated. A real Minecraft client session also completed the developer-only VisualQA launch and captured the five-skill cosmetic preview. This is not evidence of authoritative gameplay, motion continuity, performance profiling, or multiplayer synchronization.

## 2.1A regression and build evidence

The legacy reservation defect was reproduced before the fix with:

```text
gradle test --tests com.arcanaworld.vfx.VfxBudgetPolicyTest.legacyReservationCanBeFullyEmitted --rerun-tasks
```

The focused test failed with `IndexOutOfBoundsException` in the legacy reservation path. The fix makes `emitInternal()` the single reservation-removal owner and adds regression coverage for full, ordered, and cross-reservation partial emission.

The VFX mapping contract was also strengthened: every canonical skill must have an existing renderer reference, and `skill.id == vfxId`. Shared and swapped renderer-reference fixtures are rejected.

Final validation commands:

```text
gradle test compileClientJava --rerun-tasks
gradle build --rerun-tasks
```

Result: `BUILD SUCCESSFUL`; 177 tests, 0 failures, 0 errors, across 36 suites.

## Runtime session evidence

Command used:

```text
gradle runClient --no-daemon -Parcanaworld_visualqa=true -Parcanaworld_visualqa_verticalslice=true -Parcanaworld_visualqa_out=qa_runtime/vertical_slice
```

Observed in `run/logs/latest.log`:

- Minecraft 1.21.1 and Fabric Loader 0.16.5 started with 56 loaded mods.
- Arcana data loading reported 68 skill definitions.
- VisualQA auto-launched `New World`; an integrated server started and the local player logged in.
- The resource manager completed its reload path.
- Five PNG files were saved by the real client process.
- The run exited successfully with `BUILD SUCCESSFUL`.

The preview path injects local cosmetic payloads. It does not activate normal gameplay skills, assert server hitboxes, or establish a client-to-client observation. All five capture diagnostics reported `mode=cosmetic_preview` and `active=1` with a distinct preview instance at capture time. The procedural geometry path requested zero particles in these snapshots, so no global particle-cost conclusion is drawn. The observed FPS values were 19/4/4/4/13 in this environment and are not a benchmark.

## Current gate results

| Gate | Status | Evidence or blocker |
|---|---|---|
| Reservation regression | `BUILD_VALIDATED` | Reproduced failure, fixed, and covered by tests |
| 68-skill mapping equality | `BUILD_VALIDATED` | Positive integration plus shared/swapped negative fixtures |
| Client launch and resource load | `RUNTIME_PARTIAL` | Real client log and integrated-world startup |
| Five preview artifacts | `RUNTIME_PARTIAL` | Five PNGs saved with one active cosmetic instance each; cosmetic-only |
| Authoritative skill activation | `RUNTIME_PENDING` | No gameplay cast capture yet |
| Motion verification | `RUNTIME_PENDING` | No frame sequence or recording |
| Telegraph/hitbox alignment | `RUNTIME_PENDING` | No authoritative target scene |
| Particle/frame-time profiling | `PENDING` | No profiler or draw-call/frame-time dataset |
| Dedicated server + two clients | `PENDING` | Not run |
| Cast-level correlation | `BLOCKED` | Current packet contract lacks a universal unique cast token; see `VFX_DDP_CAST_CORRELATION.md` |

## Runtime warnings recorded, not silently treated as passes

The session logged missing data-fixer registrations for Arcana entities, missing machine-model textures, and a shader sampler warning for `Sampler2`. These are runtime-quality findings for follow-up and do not invalidate the build, but they prevent treating the session as a clean release baseline.

## Next validation gate

Run an authoritative five-skill scene with normal skill controls, record frame sequences rather than single stills, collect client and server timing, then repeat from a dedicated server with two clients. Until that evidence exists, Phase 2 remains source-refined and runtime-partial.
