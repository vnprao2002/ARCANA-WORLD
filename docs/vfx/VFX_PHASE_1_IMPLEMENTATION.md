# Arcana World VFX — Phase 1 Foundation Consolidation

**Status:** `PHASE_1.1_HARDENED`  
**Build status:** `BUILD_VALIDATED`  
**Runtime status:** `RUNTIME_PENDING`  
**Latest automated result:** `177 tests / 36 suites / 0 failures / 0 errors`  
**Scope:** foundation consolidation only; no Phase 2 visual redesign

## Executive summary

Phase 1 extends the existing VFX foundation without creating a second lifecycle manager or replacing the 68 renderer registrations.

Implemented in this batch:

- Pure Java particle-budget policy and per-instance accounting.
- Dynamic policy refresh during an active instance without replacing its accounting context.
- Owned reservations with partial emission, cancellation/release, and shrink-time reclamation.
- Normal cap `150`, Ultimate cap `400`.
- One combined throttle condition for `FPS < 45 || simultaneous exploding Ultimates > 4`.
- Four cosmetic quality presets with persisted client properties.
- Lifecycle-owned budget creation, duplicate-event suppression, world replacement cleanup, and budget diagnostics.
- Automated canonical coverage validation and negative validator tests.
- Per-school classification validation: exact 17 schools, `3 Normal + 1 Ultimate` each.
- Exact Minecraft identifier and VFX-reference-to-renderer validation.
- Direct client-side legacy Fire particle accents now pass through the shared budget helper.
- Visual QA capture logging for active budget diagnostics.
- Resource-reload cleanup for canonical, Fire, Water, Universal, and boss telegraph state.

Not yet complete:

- Runtime motion and multiplayer evidence.
- Server-side vanilla `spawnParticles` paths remain outside the client procedural budget and are documented as an integration boundary.
- Passive and weapon VFX event coverage remains a later audit batch.

## Modified implementation files

| File | Change |
|---|---|
| `src/main/java/com/arcanaworld/vfx/VfxSkillClass.java` | Normal/Ultimate budget classification |
| `src/main/java/com/arcanaworld/vfx/VfxQualityPreset.java` | Low/Medium/High/Ultra cosmetic targets |
| `src/main/java/com/arcanaworld/vfx/VfxBudgetPolicy.java` | Locked caps and combined throttle policy |
| `src/main/java/com/arcanaworld/vfx/VfxParticleBudget.java` | Dynamic policy, owned reservation, release, and emission accounting |
| `src/main/java/com/arcanaworld/vfx/VfxBudgetDiagnostics.java` | Immutable diagnostics snapshot |
| `src/main/java/com/arcanaworld/vfx/VfxCoverageValidator.java` | Per-school coverage, identifier, and VFX-reference validation |
| `src/client/java/.../VfxPerformanceConfig.java` | Preset persistence, quality accessors, budget integration |
| `src/client/java/.../VfxLifecycleManager.java` | Budget refresh, duplicate protection, world cleanup, diagnostics |
| `src/client/java/.../FireClientVfxRenderer.java` | Legacy direct particle accents budgeted |
| `src/client/java/.../ArcanaWorldClient.java` | Loads settings and clears VFX state on disconnect/resource reload |
| `src/client/java/.../VisualQaRunner.java` | Logs VFX budget diagnostics per capture |

## Validation commands

```text
gradle test compileClientJava --rerun-tasks
BUILD SUCCESSFUL

gradle build --rerun-tasks
BUILD SUCCESSFUL
```

The Gradle wrapper initially failed offline because Loom was not resolvable from the restricted cache. With approved access to the configured repositories, Fabric Loom `1.7.4` resolved and the source/test/client tasks passed. No runtime or motion result is implied by these commands.

