# ARCANA WORLD — PHASE A: FULL SSOT, CODE, ASSET & VFX COMPLIANCE AUDIT

**Audit Mode:** `STRICTLY READ-ONLY` *(Zero files modified, created, renamed, or deleted inside `D:\rpg-mod`)*  
**Repository Root:** `D:\rpg-mod` *(Note: `git status` confirms `D:\rpg-mod` is **not** a Git repository)*  
**Official SSOT Entry Point:** `D:\rpg-mod\docs\integrated_rework\00_MASTER_INDEX.md` (`v2.2.0 — Implementation-Ready Baseline`)  
**Target Platform:** Minecraft Java Edition `1.21.1` · Fabric · Java `21` · Namespace `arcanaworld`  
**Static Doc Validator Observed Output (`python docs/scripts/validate_docs.py`):** `100% STATIC_PASS` (`16/16` SSOT files, `6/6` JSON Schemas, `216/216` Item IDs, `17` Schools, `17` Passives, `68` Active Skills, `28` Weapons, `17` Tools, `35` Infusions, `0` broken links, `0` P0 contradictions reported by script).

---

## 1. VERIFICATION STATUS SUMMARY (CONFIRMED VS UNVERIFIED)

| Validation Tier | Current Status | Verifiable Evidence |
| :--- | :---: | :--- |
| **`DOC_VALIDATED`** | **PARTIAL / CONFLICTS FOUND** | Internal SSOT drift on Boss CC immunity (`00_MASTER_INDEX.md:147` vs `03_MAGIC...:90,387,461`) and Schema drift (`03_MAGIC...:99-135` vs `schemas/skill.schema.json`); major drift in `docs/implementation_plan/10_REFERENCE_BENCHMARK_AND_POLISH_PLAN.md`. |
| **`STATIC_VALIDATED`** | **PASS (Docs Script Only)** | `python docs/scripts/validate_docs.py` exited `0` (`100% STATIC_PASS`), but it does **not** audit `src/` Java code, `data/arcanaworld/skills/*.json`, `sounds.json`, or `docs/implementation_plan/`. |
| **`BUILD_VALIDATED`** | **NOT RUN IN PHASE A** | Read-only audit did not execute `./gradlew build` or `./gradlew test`. Historical build claims in `10_REFERENCE_BENCHMARK_AND_POLISH_PLAN.md` are treated as unverified. |
| **`RUNTIME_VALIDATED`** | **NOT VERIFIED** | No real server/client gameplay execution or GameTest verification performed in Phase A. `VisualQaRunner` injects synthetic client payloads rather than executing real combat. |
| **`MULTIPLAYER_VALIDATED`** | **NOT VERIFIED** | No dedicated-server / multi-client test evidence exists. |
| **`VISUAL` (Owner Approval)** | **NOT APPROVED** | Visual quality belongs solely to the project owner; audit confirms severe generic/recolored VFX and icon template reuse. |

---

## 2. CONFIRMED DOCUMENTATION & GOVERNANCE VIOLATIONS

### 2.1. Drift Between SSOT (`docs/integrated_rework/`) and `docs/implementation_plan/`
1. **`fire_meteor_cataclysm` Parameter & Status Drift (`P0`)**:
   - `docs/implementation_plan/10_REFERENCE_BENCHMARK_AND_POLISH_PLAN.md:47-63` lists `mana_cost: 115`, `cooldown_seconds: 38.0`, `range_meters: 24.0`, `base_damage: 28.0`, `max_targets: 12`, `tier: 4`, `parameter_status: "FINAL"`.
   - **SSOT (`docs/integrated_rework/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md:6,69,185-188`)** specifies `fire` is School Tier 1, `mana_cost = 170`, `cooldown = 55.0s`, `range = 30.0m`, `base_damage = 38.0 Fire` (+ `3.5/s` for `5.0s`), `max_targets = 16`, and balance numbers are **`STARTING_VALUE`** (not `FINAL`).
2. **Self-Contradictory Status & Unverified Completion Claims (`P0`)**:
   - `10_REFERENCE_BENCHMARK_AND_POLISH_PLAN.md:5` claims `PLANNING / REFERENCE DOCS ONLY (Chưa chỉnh sửa mã nguồn)`, yet Section 6 (`L189-194`) marks `OPT-P1`, `OPT-P2`, `OPT-P3` as `DONE` and `OPT-P4` as `CORE DONE` without Deliverable Contract evidence, violating `11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md:1173-1176,1337`.
3. **Keybind Contradictions (`P1`)**:
   - `10_REFERENCE_BENCHMARK_AND_POLISH_PLAN.md:106` assigns Skill 2 to `R/E`, colliding with its own Sections 1.1 & 3.3 (`L23,126-127`) assigning Radial Wheel to `Hold R` (`TBD-02-04` Opt A), while `L192` assigns Radial Wheel to `Hold G` (`TBD-02-04` Opt B). `TBD-02-04` remains unresolved in `DESIGN_DECISION_LOG.md:64`.
4. **Networking Contract Drift (`P1`)**:
   - `SYSTEM_ARCHITECTURE.md:177` defines `s2c_spawn_procedural_vfx` with 5 fields; `07_SKILL_VFX_IMPLEMENTATION_PLAN.md:112-120` defines 8 fields; actual codebase uses `FireVfxPayload` (`arcanaworld:fire_vfx`).
   - `SYSTEM_ARCHITECTURE.md:172` defines dedicated `c2s_trigger_weapon_special`; `10_REFERENCE_BENCHMARK_AND_POLISH_PLAN.md:194` & `ArcanaWorld.java:89-96` instead overload `CastSkillPayload` (`slotIndex == 4`).

### 2.2. Internal SSOT Drifts (Require Owner Clarification Before Modification)
1. **Skill JSON Schema vs Doc 03 §3.4**:
   - `03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md:96-135` specifies flat path `data/arcanaworld/skills/<skill_id>.json`, fields `school`, `cast_time_ticks`, `cooldown_ticks`, and an **8-Role Dictionary** (`L81-93`).
   - `docs/integrated_rework/schemas/skill.schema.json:6-178` requires `school_id`, `cast_ticks`, `cooldown_seconds`, and adds a 9th role `"ULTIMATE"` (`L70`).
2. **Boss Diminishing CC Immunity**:
   - `00_MASTER_INDEX.md:147` states `100% -> 50% -> Unstoppable 10.0s`.
   - `03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md:90,387,461` states `100% -> 50% -> 25% -> Miễn nhiễm 8.0s`.
3. **Unresolved `TBD` Decision Gates (`DESIGN_DECISION_LOG.md:59-64`)**: `TBD-02-01` (5-school innate chance), `TBD-02-02` (`resonance_chamber` awakening fee), `TBD-02-03` (3–5 school EXP burden), `TBD-02-04` (Radial Wheel & Stance default keybinds).

---

## 3. CONFIRMED 68 CANONICAL SKILLS, DATAPACK & SERVER CODE VIOLATIONS

### 3.1. Parameter & Metadata Mismatches vs `03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md`
All 68 canonical skill IDs exist in both `CanonicalSchoolSkills.java` (`L30-129`) and `src/main/resources/data/arcanaworld/skills/<school>/*.json` (0 Java-vs-JSON numeric discrepancies), **however**:
1. **`earth_bulwark_wall` range:** SSOT `L206` = `3.0m`; Java (`L43`) & JSON = **`4.0m`**.
2. **`wind_typhoon_vortex` baseDamage:** SSOT `L217` = `11.0 + 2.5/s x 4.0s`; Java (`L50`) & JSON = **`16.0`**.
3. **`chrono_paradox_reversal` baseDamage:** SSOT `L349` = `12.0 + 25% dmg taken in 4s (cap 24.0)`; Java (`L122`) & JSON = **`20.0`**.
4. **Runtime dash distance hardcode (`ArcanaUniversalSkillEngine.java:58-59`):** `wind_slipstream_dash` = `8.5m` (SSOT `L216` = `10.0m`); `lightning_flash_step` = `10.0m` (SSOT `L240` = `11.0m`).
5. **Fallback target range cap (`ArcanaUniversalSkillEngine.java:51`):** `Math.min(14.0, tuning.castRange())` truncates 15m–30m skills when `confirmedTarget` is null.
6. **Collapsed JSON metadata (`data/arcanaworld/skills/**/*.json`):** All 17 Ultimates are forced to `"cast_type": "SKYFALL"` + `"target_type": "GROUND_TARGET"` (contradicting Doc 03 §5 `Summoning`, `Constellation`, `Invisible`, `Organic`, `Suspension`), and all 68 files declare `"parameter_status": "FINAL"` (contradicting Doc 03 `L6` `STARTING_VALUE`).

### 3.2. Dead / Disconnected Data-Driven `SkillDefinition` Layer (`P0`)
- `ArcanaDataLoaders.java:64-76` loads all 68 JSON files into `SkillRegistry.LOADED_DEFINITIONS` (`SkillRegistry.java:25,360-366`), **but `SkillRegistry.getDefinition()` (`L369`) and `SkillRegistry.allDefinitions()` (`L376`) have ZERO callers anywhere in `src/`**.
- Runtime execution in `ArcanaServerState.java` (`L134-304`) and `ArcanaUniversalSkillEngine.java` (`L40-124`) exclusively reads hardcoded static maps from `CanonicalSchoolSkills`. Editing or `/reload`-ing skill JSONs has **zero runtime effect**.
- Furthermore, `ArcanaServerState.java:211` passes hardcoded `0.0` to `ManaEconomyManager.calculateEffectiveManaCost(skill.manaCost(), 0.0)` (ignoring Mastery Mana Efficiency & Spatial passive), and `ArcanaUniversalSkillEngine.java:54,135` applies raw `baseDamage` without Mastery Damage Bonus (`+20%` max) or PvP `0.75x` scaling.

### 3.3. Legacy Implementations Still Active (`P0` / `P1`)
1. **49 Legacy Skills Still Registered (`SkillRegistry.java:28-250`):** 24 legacy Fire skills (tiers 1–6), 24 legacy Water skills (tiers 1–6), and 1 legacy Earth skill (`STONE_SPIKE`) remain statically registered alongside the 68 canonical skills.
2. **Legacy Engines Still Wired (`ArcanaServerState.java:295-296`):** `FireSkillEngine.java` (`L19-352`) and `WaterSkillEngine.java` (`L19-238`) remain live, applying legacy `FireBalance` multipliers and mutating `heat` / `waterFlow`.
3. **Prohibited `Heat` & `WaterFlow` Mechanics Active (`P0` vs Doc 03 `L146`):** `ArcanaServerState.java` still ticks, persists, syncs, and validates `heat` and `waterFlow` (`L46-78, 104-123, 192-269, 581-661, 1073-1074, 1778-1816`), plus ticks 16 legacy Fire/Water runtime maps every server tick.
4. **Legacy `tier >= 6` Check:** `ArcanaUniversalSkillEngine.java:48` checks `skill.tier() >= 6 || skill.category().startsWith("ultimate")`.

### 3.4. `WeaponSpecialEngine.java` & `sounds.json` Violations (`P0` / `P1`)
- **`WeaponSpecialEngine.java` vs `04_WEAPONS_TOOLS_FORGING_ENCHANTING.md:125-135`:**
  - Deducts **0 Mana** (`L94-149`); works bare-handed (`minecraft:air`) or with any vanilla block because unmatched items default to `FAST_COMBO` (`L59-92`).
  - Misclassifies SSOT weapons (`gale_chakram` -> `MOBILITY` instead of `Ranged Burst`; `impact_gauntlets`, `arcane_focus`, `hunter_officer_saber` fall through to `FAST_COMBO`).
  - Volatile in-memory cooldown `ConcurrentHashMap` (`L54`, not persisted), missing alive/spectator/Hard-CC/combat-tag checks, and hardcodes `"metal"` SFX for all 10 archetypes (`L144,146`).
- **`assets/arcanaworld/sounds.json` (`P0` Broken Audio Paths):**
  - Entries omit `"type": "event"` and reference non-existent vanilla `.ogg` paths (e.g., `minecraft:block/fire/ambient` `L6`, `minecraft:block/stone/break1` `L86`, `minecraft:entity/lightning_bolt/thunder` `L216`, `minecraft:block/glass/break1` `L256`, `minecraft:ui/button/click` `L694`, `minecraft:block/bell/use` `L712`), which silently fail in Minecraft `1.21.1`.
  - `SoundStage.WINDUP` and `SoundStage.TRAVEL` are never played anywhere; `ArcanaUniversalSkillEngine.java:63-65,79,94` bypasses `ArcanaSoundManager` for 4 skills.

---

## 4. CONFIRMED CLIENT VFX, RENDERER & ASSET-GENERATION VIOLATIONS

### 4.1. Obsolete Renderers Still Registered (`ArcanaWorldClient.java`)
- `WorldRenderEvents.AFTER_ENTITIES` (`L114-118`) still registers **3 obsolete renderers** alongside `VfxLifecycleManager::render`:
  - `FireClientVfxRenderer::render` (`L115`, 4,117 lines, 1 MB `BufferAllocator` at `L111`)
  - `WaterClientVfxRenderer::render` (`L116`, 224 lines, 256 KB `BufferAllocator` at `L39`)
  - `UniversalCinematicVfxRenderer::render` (`L117`, 246 lines)
- `ClientPlayConnectionEvents.DISCONNECT` (`L108-113`) does **not** clear any of those 3 legacy renderers.
- Dead HUD stubs `ManaHudRenderer.java` (`L10-17`) and `SkillBarRenderer.java` (`L10-17`) remain in `src/client/`.

### 4.2. Generic / Recolored Untextured VFX Across All 68 Skills (`P0`)
- `VfxLifecycleManager.java:104` binds **only `RenderLayer.getLightning()`** (flat untextured colored quads). Zero textures, zero particles, zero camera/environmental effects, and zero `fx.phase()` multi-stage branching exist across `Cluster1FundamentalVfx.java`..`Cluster4ApexVfx.java`.
- **0 external callers** exist for the easing curves (`easeOutCubic`, `easeInBack`, `easeOutExpo`, `easeInOutSine`) and `drawSlashRibbonTrail` in `VfxRenderUtils.java:181-221` — all 68 skills use linear `p` / `1.0f - p`.
- **40+ of 68 skills reuse identical 1–2 primitive recolored templates** (e.g., 6 single-prism projectiles, 5 two-ring stacks, 4 counter-rotating tilted rings, 4 single slash arcs, 4 flat beam ribbons, 3 radial beam ribbons, 3 falling-prism+ring ultimates).
- **Confirmed rendering bug:** `Cluster1FundamentalVfx.java:254-257` (`renderWindTyphoonVortex`) computes `ang` and never uses it, drawing 4 identical overlapping pillars at `(0, 0.1, 0)`.

### 4.3. Asset-Generation Compliance & Orphaned Textures (`P0` / `P1`)
- **Prohibited Python asset generator present in repo:** `D:\rpg-mod\tools\generate_water_icons.py` (Python/PIL procedural generator for legacy 64×64 Water icons) violates the owner's prohibition against Python image generation and `07_SKILL_VFX_IMPLEMENTATION_PLAN.md:153-160`.
- **Procedural icon reuse in `tools/GenerateCanonicalAssets.java` (`L92-179`):** **32 of 68 canonical icons (47.1%)** reuse 14 shared palette-recolored shape primitives (`drawSingleSpear` ×4, `drawBurstCore` ×3, `drawSpiralVortex` ×3, plus 11 pairs of duplicates), producing tiny 131–668 byte programmatic shapes rather than distinct handcrafted icons.
- **Orphaned / unreferenced textures:**
  - `textures/gui/skills/`: 113 PNGs = 68 canonical + **45 legacy/orphaned** icons (`24` fire, `21` water).
  - `textures/vfx/`: 62 PNGs = 32 legacy fire/water + **30 completely unreferenced** `ring.png`/`ribbon.png` files across the other 15 schools (0 code references).

---

## 5. CONFIRMED CLIENT HUD, UI, QA & LOCALIZATION VIOLATIONS

1. **`ArcanaHudOverlay.java`:** Hardcodes keybind strings `SLOT_KEYS = {"Q", "R", "F", "Z", "C"}` (`L24, L136`) instead of `KeyBinding.getBoundKeyLocalizedText()`, hardcodes untranslated `"NONE"`, `"COMBAT"`, `"OOC"`, `"WPN"`, `"LCK"` (`L57-61, L129`), and renders no weapon icon or cooldown sweep on Slot 5.
2. **`RadialSchoolWheelScreen.java`:** Hardcodes untranslated strings (`L26, L101, L106, L132`) and draws plain text rectangles (`L129-135`) without school emblem textures.
3. **Legacy `Heat`/`Flow` & Law-of-Flame Remnants on Client:** `ArcanaClientState.java` (`L39-41, 91-92, 181-187, 227-230, 255-260, 278-289, 454-455`) and `SkillInputHandler.java` (`L40-45, 71, 108-112, 140-149, 169, 197`) still retain and enforce legacy Fire/Water Heat/Flow gates and hardcoded `Text.literal(...)` messages.
4. **Translation Gaps:** `key.arcanaworld.radial_school_wheel` (`ArcanaWorldClient.java:52`) is missing from both `en_us.json` and `vi_vn.json`; `vi_vn.json` (471 keys) is missing **48 keys** present in `en_us.json` (519 keys).
5. **`VisualQaRunner.java`:** Only captures 7 of 17 schools' ultimates by injecting synthetic `FireVfxPayload` (`L243`) and mocking `ArcanaClientState` (`L217-233`), which does **not** prove server-authoritative casting, mana economy, cooldowns, or multiplayer synchronization.

---

## 6. STOP CONDITION

Phase A read-only compliance audit is complete. No files in `D:\rpg-mod` have been modified. Standing by for project owner review and explicit authorization before planning or implementing any remediation phase.
