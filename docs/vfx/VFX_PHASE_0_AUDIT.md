# Arcana World VFX — Phase 0 Repository Audit

**Baseline:** Arcana World v2.2.0 · Minecraft 1.21.1 · Fabric · Java 21  
**Audit scope:** repository, canonical skill data, client VFX pipeline, network payloads, passive and weapon SSOT  
**Status:** `DOC_VALIDATED` / `STATIC_REVIEWED` / `BUILD_BLOCKED_OFFLINE` / `RUNTIME_PENDING`

## 1. Executive result

The repository already contains a reusable client-side VFX foundation and a renderer registration for all 68 canonical active skills. Phase 0 therefore identifies a consolidation and validation task, not a greenfield renderer rewrite.

Current verified facts:

- 68 canonical skill JSON files exist under `src/main/resources/data/arcanaworld/skills/`, with 68 unique `skill_id` values.
- `CanonicalSchoolSkills` registers the same 68 gameplay IDs into `SkillRegistry`.
- Four school-cluster renderers register exactly 68 per-skill renderers into `VfxLifecycleManager`.
- `FireVfxPayload` is registered as the S2C procedural VFX packet and carries the documented position, direction, radius, and duration fields plus phase/entity/instance metadata.
- Client-only VFX is registered from `ArcanaWorldClient`; the dedicated server path does not initialize client renderers.
- `VfxLifecycleManager` applies an active-effect cap, distance culling, FPS-aware LOD, interpolation through `tickDelta`, and disconnect cleanup.
- Boss telegraphs are a separate renderer and are intentionally outside ordinary particle LOD.

The prompt's requested 68-skill coverage is therefore structurally present, but it is not yet `RUNTIME_VALIDATED` or `MOTION_VERIFIED` in this audit.

## 2. Authority and constraints

The authoritative documents remain unchanged:

- `docs/integrated_rework/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md` — 17 schools, 68 skills, 17 passives, cast/target data, elemental reactions, and hard effect limits.
- `docs/integrated_rework/SYSTEM_ARCHITECTURE.md` — server-authoritative ownership and the `s2c_spawn_procedural_vfx` contract.
- `docs/integrated_rework/04_WEAPONS_TOOLS_FORGING_ENCHANTING.md` — 28 weapons and 10 archetypes.
- `docs/integrated_rework/11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` — locked implementation rules and decision gates.

Locked limits carried into VFX work:

| Constraint | Value | Audit interpretation |
|---|---:|---|
| Normal-skill particles | 150 | Must be accounted for globally per skill instance, not per emitter |
| Ultimate particles | 400 | Same global accounting rule |
| Adaptive throttle | 50% below 45 FPS or with >4 simultaneous Ultimates | Existing code has FPS LOD; concurrent-Ultimate counting still needs explicit validation |
| Gameplay projectiles/player | 12 | VFX must not create decorative gameplay projectiles |
| Projectile lifetime | 100 ticks | Ongoing trails must follow authoritative projectile lifecycle |
| AoE targets | 16, or lower skill cap | VFX must not imply more affected targets |
| Active gameplay zones/player | 2 | Cosmetic instances cannot be used to bypass this gameplay rule |
| Temporary blocks/player | 24 | VFX must not create temporary blocks |

## 3. Existing implementation map

| Responsibility | Existing implementation | Phase 0 finding |
|---|---|---|
| S2C event | `src/main/java/com/arcanaworld/network/FireVfxPayload.java` | Compact event packet exists; current class name is legacy-oriented but the packet ID is canonical |
| Server dispatch | `ArcanaServerState.sendVfx(...)` | Server owns event timing and broadcasts by distance |
| Client routing | `ArcanaWorldClient` | Routes canonical renderers first, then legacy/school fallbacks |
| Effect lifecycle | `VfxLifecycleManager` | Shared active-instance list, renderer registry, cap, culling, interpolation, reset |
| Performance policy | `VfxPerformanceConfig` | FPS threshold and distance LOD exist; no user-facing quality preset yet |
| Procedural primitives | `VfxRenderUtils` and cluster renderers | Reusable rings, beams, prisms, pillars, ribbons, slash arcs, and related primitives exist |
| Skill coverage | `Cluster1FundamentalVfx` through `Cluster4ApexVfx` | 68 `reg("...")` entries statically present |
| Fire legacy renderer | `FireClientVfxRenderer` | Large legacy/specialized renderer; refactor boundary should be planned before further expansion |
| Water legacy renderer | `WaterClientVfxRenderer` | Separate event path still exists beside the canonical lifecycle manager |
| Generic fallback | `UniversalCinematicVfxRenderer` | Useful fallback, but must not be treated as proof of distinctive per-skill motion |
| Boss telegraph | `BossTelegraphRenderer` | Separate essential-readability path exists |
| QA preview | `VisualQaRunner` | Local client-side preview injection exists; runtime evidence has not been collected here |

## 4. Compatibility report

The declared build baseline is internally aligned with the requested project target:

- Minecraft `1.21.1`
- Yarn mappings `1.21.1+build.3`
- Fabric Loader `0.16.5`
- Fabric API `0.116.17+1.21.1`
- Fabric Loom `1.7.4`
- Java release `21`

The repository's actual declared Fabric API is newer than the prompt's minimum baseline (`>=0.102.0+1.21.1`) and remains on the same Minecraft line. No optional rendering dependency (Iris, Sodium, GeckoLib, Three.js, WebGL, or browser runtime) is declared in `build.gradle`.

Build check performed:

```text
gradle 8.10.2 --offline test
RESULT: BLOCKED before project compilation because net.fabricmc:fabric-loom:1.7.4 was not available in the offline cache.
```

The Gradle wrapper's network download was also blocked by the execution environment. This is an environment/dependency-cache blocker, not evidence of a source compilation failure.

## 5. Phase 0 blockers and risks

1. Runtime motion verification has not been performed; no screenshots, recordings, profiling numbers, or multiplayer evidence are claimed.
2. The canonical renderer registry exists, but there is no automated test yet that compares the 68 JSON IDs against the 68 client registrations.
3. The existing `VfxPerformanceConfig` implements FPS/distance scaling but does not yet expose the proposed Low/Medium/High/Ultra client preset contract.
4. Particle accounting is not represented as a first-class per-instance budget in the inspected lifecycle API.
5. The prompt's `SkillVfxS2CPayload` naming differs from the existing `FireVfxPayload`; the packet ID and field aliases are already canonical, so renaming requires a compatibility decision rather than a silent change.
6. Passive visual synchronization and weapon-event coverage were not found as complete, independently validated VFX systems in the Phase 0 inspection.
7. The design catalog contains `STARTING_VALUE` gameplay numbers. VFX must consume them for alignment but must not promote them to new locked constants.

## 6. Proposed vertical slice

Validate five existing canonical skills before any further expansion:

| Skill | Why it is representative | Required evidence |
|---|---|---|
| `arcanaworld:fire_spark_slash` | Instant self-oriented slash; shortest timeline | Buildup/impact/cleanup and first/third-person attachment |
| `arcanaworld:water_jet_needle` | Sequential multi-ray event | Server event ordering, projectile-like trail, no false hit |
| `arcanaworld:earth_bulwark_wall` | Ground-targeted defensive geometry | Telegraph footprint, wall alignment, bounded lifetime |
| `arcanaworld:wind_slipstream_dash` | Instant mobility effect | Entity attachment/interpolation and cleanup on movement |
| `arcanaworld:fire_meteor_cataclysm` | Ultimate skyfall/cinematic event | 400-particle cap, telegraph-to-impact timing, concurrent-Ultimate throttle |

Acceptance criteria for the vertical slice:

- Every effect is triggered only by the authoritative S2C event.
- Rejected/interrupted casts do not display a successful impact.
- Telegraph geometry uses the canonical range/shape data.
- No active effect survives its authoritative end event, disconnect, dimension change, or resource reload.
- Low-detail fallback preserves essential danger/readability.
- Runtime and multiplayer claims are made only after actual client/server evidence exists.

## 7. Recommended next implementation batch

The next safe batch is a small validation layer, not a new renderer family:

1. Add a static coverage test comparing the 68 skill JSON IDs, `CanonicalSchoolSkills`, and `CanonicalSkillVfxRegistry` registrations.
2. Add an explicit per-instance particle-budget abstraction with normal/ultimate caps and the >4-Ultimate throttle input.
3. Add a client-side quality preset model without changing locked gameplay values.
4. Run the five-skill vertical slice in Minecraft and capture motion/performance evidence.
5. Only after those checks pass, refactor the large Fire renderer and retire duplicate routing paths incrementally.

