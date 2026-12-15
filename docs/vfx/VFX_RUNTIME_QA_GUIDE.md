# Arcana World VFX — Runtime QA Guide

## Developer preview capture

From `D:\rpg-mod`:

```text
gradle runClient --no-daemon -Parcanaworld_visualqa=true -Parcanaworld_visualqa_verticalslice=true -Parcanaworld_visualqa_out=qa_runtime/vertical_slice
```

The output is resolved below the Minecraft run directory, normally:
`D:\rpg-mod\run\qa_runtime\vertical_slice`.

For the standard harness without the five-skill sequence:

```text
gradle runClient --no-daemon -Parcanaworld_visualqa=true
```

The harness is a cosmetic developer preview. It is useful for checking that the client launches, resources load, routing is reachable, and capture files can be written. It is not an authoritative gameplay test.

## Authoritative runtime procedure

1. Build the current mod and start a dedicated `runServer` instance.
2. Connect one development client and create a controlled flat test scene.
3. Activate each canonical skill through the normal gameplay controls; do not use synthetic preview payloads for this gate.
4. Capture a frame sequence covering buildup, telegraph, impact, and aftermath. For instant or sustained skills, record the compressed/looped phase behavior actually used.
5. Repeat with a second client observing the same scene.
6. Repeat interruption, death, dimension change, disconnect, resource reload, and repeated-cast cases.

The current `ArcanaDebugCommand` does not provide a generic authoritative cast command. Do not substitute a debug payload for a real gameplay cast when validating server timing, hitboxes, or multiplayer synchronization.

## Required capture record

For every scenario record Minecraft/mod/loader/API versions, graphics preset, client count, seed and scene, skill ID, cast ticks, camera mode, FPS, median and p95 frame time, active VFX count, client procedural particles, server-emitted particles, draw calls when available, server TPS/MSPT, and the exact observation.

Use `VfxLifecycleManager.activeDiagnostics()` and the VisualQA diagnostic log only as instrumentation. A zero active count at a still capture is not evidence that a preceding animation was correct.

## Five-skill sequence

| Skill | Required runtime observation |
|---|---|
| `fire_spark_slash` | Directional crescent attachment and impact timing |
| `water_jet_needle` | Sequential event ordering, travel continuity, and shared accounting |
| `earth_bulwark_wall` | Authoritative placement, footprint, and expiry |
| `wind_slipstream_dash` | Movement attachment, interpolation, and cleanup |
| `fire_meteor_cataclysm` | Telegraph, skyfall, impact, 400-particle cap, and Ultimate throttle |

Keep cosmetic preview evidence and authoritative gameplay evidence in separate folders and reports.
