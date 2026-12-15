# Arcana World VFX — Performance Baseline

## Status

**`PENDING` — `PERFORMANCE_PROFILED` has not been achieved.**

The Phase 2.1 client run proved that the mod can launch and save preview images. It did not collect a controlled frame-time, draw-call, particle-counter, or server-tick dataset. The logged FPS values (36, 49, 49, 49, 48) are capture-time diagnostics and must not be reported as a benchmark.

## Channels to measure separately

1. Client procedural particles allocated through `VfxParticleBudget`.
2. Server-emitted vanilla particles from gameplay helpers.
3. Procedural meshes, ribbons, trails, and other custom render submissions.
4. Draw calls, frame time, and GPU/CPU cost when a profiler is available.

Do not add these channels together without defining the measurement method. The server particle boundary remains intentionally separate in `VFX_PARTICLE_BUDGET.md`.

## Proposed baseline protocol

For each quality preset and each scenario: 15 seconds warmup, 30 seconds measured capture, three repetitions, fixed seed/scene/camera, and a recorded client/server configuration. Record median and p95 frame time, FPS, active VFX, client procedural particle requests/grants/emits/rejections, server particle counts when observable, draw calls, and server TPS/MSPT.

Required scenarios are one normal skill, one Ultimate, four simultaneous Ultimates, five simultaneous Ultimates, and a mixed five-skill sequence. Repeat at 60-FPS-capable, sub-45-FPS, Low, Medium, High, and Ultra conditions where reproducible.

No numeric pass threshold is awarded until those measurements are captured. The locked policy caps remain 150 Normal and 400 Ultimate, with one 50% throttle when FPS is below 45 or more than four Ultimates are exploding.
