# ARCANA WORLD — PHASE A.2: PHASED REMEDIATION ARCHITECTURE & ROADMAP

**Mode:** `STRICTLY READ-ONLY PLANNING` *(No Phase B execution; no edits to `D:\rpg-mod`; no Git)*

---

## Standard Pre-Phase Rollback Protocol (Mandatory for EVERY Phase)
Before editing any file in a phase:
1. Generate a new external ZIP backup at `D:\rpg-mod-backups\ArcanaWorld_Pre_<Phase>_YYYYMMDD_HHMMSS.zip` (excluding only `.gradle/`, `build/`, `bin/`, `logs/`, `__pycache__/`, `run/logs/`, `run/crash-reports/`, `run/downloads/`).
2. Generate full SHA-256 manifest, run `testzip()`, and verify extraction into a separate temp directory (then delete temp dir).
3. **Rollback procedure:** If any phase fails build/test or causes regression, stop, preserve broken state for inspection if needed, and restore affected paths cleanly from the verified pre-phase ZIP backup.

---

## Phase B1 — Audio Pipeline, Localization Parity & Client HUD Binding Cleanup (`UNBLOCKED`)
- **Goal:** Make all 73 registered audio events actually play in Minecraft `1.21.1`, achieve `en_us`/`vi_vn` translation parity, and eliminate hardcoded HUD/Wheel strings & keybind labels.
- **Exact Affected Files:**
  - `src/main/resources/assets/arcanaworld/sounds.json` (fix broken vanilla `.ogg` paths by using `"type": "event"` referencing valid `minecraft:*` `SoundEvent` IDs).
  - `src/main/java/com/arcanaworld/server/ArcanaUniversalSkillEngine.java` (route the 4 bypassed skills at `L63-65, 79, 94` through `ArcanaSoundManager`; wire `WINDUP`/`TRAVEL` hooks where applicable).
  - `src/client/java/com/arcanaworld/client/hud/ArcanaHudOverlay.java` (replace hardcoded `SLOT_KEYS` with `KeyBinding.getBoundKeyLocalizedText()`; replace hardcoded `"NONE"`, `"COMBAT"`, `"OOC"`, `"WPN"`, `"LCK"` with translatable keys; add held weapon icon & cooldown indicator for Slot 5).
  - `src/client/java/com/arcanaworld/client/hud/RadialSchoolWheelScreen.java` (replace hardcoded `Text.literal` with translatable keys; render school emblem textures `textures/gui/progression/schools/<school>.png`).
  - `src/main/resources/assets/arcanaworld/lang/en_us.json` & `vi_vn.json` (add 48 missing `vi_vn` keys + new HUD/Wheel keys).
  - `src/test/java/com/arcanaworld/data/ArcanaDataLoadersTest.java` (add unit test asserting `"type": "event"` / valid sound definitions & 100% `en_us` ↔ `vi_vn` key parity).
- **Dependencies:** Gate 1 ZIP backup (`PASS`). **Independent of `DECISION A` & `DECISION B`.**
- **Risks:** Typo in a vanilla `SoundEvent` ID in `sounds.json` causes silent audio; missing `vi_vn` key breaks parity test.
- **Acceptance Criteria:** `sounds.json` uses valid event references; `en_us.json` and `vi_vn.json` have identical key sets; `ArcanaHudOverlay` dynamically reflects rebinded keys.
- **Required Validation:** `STATIC_VALIDATED` (`validate_docs.py` + JSON check) · `BUILD_VALIDATED` (`./gradlew test build`) · `RUNTIME_VALIDATED` (in-game `runClient` audio playback & key rebind check) · `MULTIPLAYER_VALIDATED` (`N/A` for client-only HUD; server sound broadcast checked in Phase D).

---

## Phase B2 — Server Gameplay Parity, Weapon Special Remediation & Legacy Isolation (`UNBLOCKED`)
- **Goal:** Bring server combat execution into strict SSOT compliance without touching `DECISION A` (schema) or `DECISION B` (Boss CC).
- **Exact Affected Files:**
  - `src/main/java/com/arcanaworld/server/ArcanaServerState.java` (pass real Mastery Mana Efficiency + Spatial `-5%` capped at `40%` into `ManaEconomyManager.calculateEffectiveManaCost`; remove active `Heat`/`WaterFlow` gates and 16 legacy Fire/Water tick loops while preserving non-destructive NBT migration in `ArcanaDataMigration.java`).
  - `src/main/java/com/arcanaworld/server/ArcanaUniversalSkillEngine.java` (apply Mastery Damage Bonus `+20%` max & PvP `0.75x`; fix `wind_slipstream_dash` `10.0m`, `lightning_flash_step` `11.0m`, fallback range truncation at `L51`, and `tier == 4` ultimate check).
  - `src/main/java/com/arcanaworld/skill/CanonicalSchoolSkills.java` (fix 3 confirmed mismatches vs Doc 03: `earth_bulwark_wall` `3.0m`, `wind_typhoon_vortex` `11.0 + DoT`, `chrono_paradox_reversal` `12.0 + echo`).
  - `src/main/java/com/arcanaworld/skill/SkillRegistry.java`, `FireSkillEngine.java`, `WaterSkillEngine.java` (remove 49 obsolete Fire/Water/Earth skills from active registry while keeping `LEGACY_ID_ALIASES` for save compatibility; retire `FireSkillEngine`/`WaterSkillEngine` dispatch).
  - `src/main/java/com/arcanaworld/server/WeaponSpecialEngine.java` (enforce Mana cost per Doc 04 `L128`, require valid Arcana weapon instead of bare hands/`minecraft:air`, fix explicit 28-weapon → 10-Archetype mapping table, persist cooldown on player state, add alive/spectator/Hard-CC/combat-tag checks, map archetype-appropriate SFX).
  - `src/client/java/com/arcanaworld/client/ArcanaClientState.java` & `SkillInputHandler.java` (remove client-side `Heat`/`WaterFlow` & `LawOfFlame` gate checks).
  - Affected unit tests (`FireSkillSystemTest.java`, `OptP3AndP4Test.java`, new `ServerGameplayComplianceTest.java`).
- **Dependencies:** Phase B1 (or parallel with separate ZIP). **Does NOT touch `GlobalCombatCapValidator` (`DECISION B`) or `SkillDefinition` schema (`DECISION A`).**
- **Risks:** Existing unit tests (`FireSkillSystemTest`) that reference legacy Fire/Water skill IDs will need updating to test canonical skills + legacy save migration aliases.
- **Acceptance Criteria:** Zero `Heat`/`WaterFlow` runtime logic; all 28 weapons map accurately to 10 Archetypes with Mana & Core Realm 4 enforcement; Mastery/PvP/Mana-efficiency caps verified by unit tests.
- **Required Validation:** `BUILD_VALIDATED` (`./gradlew test build`, 0 failures) · `RUNTIME_VALIDATED` (cast skills in survival/creative, verify Mana deduction, cooldowns, Slot 5 bare-hand rejection) · `MULTIPLAYER_VALIDATED` (2-client PvP `0.75x` & save/reload persistence).

---

## Phase B3 — Schema Unification, Data-Driven 68-Skill Wiring & Boss CC Reconciliation (`BLOCKED`)
- **Hard Entry Gates:** **BLOCKED until Owner approves `DECISION A` (Skill JSON Schema), `DECISION B` (Boss Diminishing CC Immunity), and `CONF-04`/`CONF-05` (Networking Contracts).**
- **Exact Affected Files (Conditional on Owner Choices):**
  - *Under `DECISION A`:* `docs/integrated_rework/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md` OR `docs/integrated_rework/schemas/skill.schema.json` (+ `docs/` mirror), all 68 files in `src/main/resources/data/arcanaworld/skills/**`, `SkillDefinition.java`, `ArcanaDataLoaders.java`, `SkillRegistry.java`, `ArcanaServerState.java`, `ArcanaUniversalSkillEngine.java` (wire `SkillRegistry.getDefinition()` into live combat execution so `/reload` actually updates gameplay within server caps).
  - *Under `DECISION B`:* `docs/integrated_rework/00_MASTER_INDEX.md` OR `docs/integrated_rework/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md` (+ `docs/` mirror), and (only if `10.0s` selected) `GlobalCombatCapValidator.java` & `GlobalCombatCapValidatorTest.java`.
  - *Under `CONF-04`/`CONF-05`:* `SYSTEM_ARCHITECTURE.md`, `FireVfxPayload.java` / `CastSkillPayload.java` (or new `c2s_trigger_weapon_special` packet).
- **Risks:** Datapack `/reload` hot-swapping mid-cast could cause NPE if not using atomic immutable snapshots (`AtomicReference` already present in `SkillRegistry`).
- **Acceptance Criteria:** Editing a skill JSON and running `/reload` visibly updates clamped runtime skill behavior; 0 doc/schema/Boss-CC contradictions remaining.
- **Required Validation:** `DOC_VALIDATED` · `STATIC_VALIDATED` (`validate_docs.py`) · `BUILD_VALIDATED` · `RUNTIME_VALIDATED` (`/reload` live test + Boss CC test) · `MULTIPLAYER_VALIDATED` (server-to-client sync on `/reload`).

---

## Phase C1 — VFX Infrastructure Upgrade & Obsolete Renderer/Asset Cleanup (`UNBLOCKED`)
- **Goal:** Upgrade `VfxLifecycleManager` from flat untextured `RenderLayer.getLightning()` to a multi-layered textured + particle + phase-aware (`WINDUP` / `CAST` / `IMPACT` / `AFTERMATH`) rendering pipeline, and retire obsolete renderers and prohibited tools.
- **Exact Affected Files:**
  - `src/client/java/com/arcanaworld/client/ArcanaWorldClient.java` (unregister `FireClientVfxRenderer`, `WaterClientVfxRenderer`, `UniversalCinematicVfxRenderer` from `WorldRenderEvents.AFTER_ENTITIES` and packet receivers).
  - Retire/remove obsolete files: `FireClientVfxRenderer.java`, `WaterClientVfxRenderer.java`, `UniversalCinematicVfxRenderer.java`, `ManaHudRenderer.java`, `SkillBarRenderer.java`, `tools/generate_water_icons.py`, and 45 orphaned legacy icons / 30 unreferenced VFX PNGs (only after ZIP backup verification).
  - `src/client/java/com/arcanaworld/client/vfx/core/VfxLifecycleManager.java` & `VfxRenderUtils.java` (add textured additive/translucent `RenderLayer` support, `fx.phase()` multi-stage lifecycle, client particle budget throttle `150/Normal`, `400/Ult`, `-50%` when `FPS < 45` per Doc 03 `L421`, and wire easing curves + `drawSlashRibbonTrail`).
  - `src/client/java/com/arcanaworld/client/vfx/schools/Cluster1FundamentalVfx.java` (fix `renderWindTyphoonVortex` unused `ang` bug at `L254-257`).
- **Dependencies:** Phase B1 & B2 recommended first (so no legacy Fire/Water skills still expect `FireClientVfxRenderer`).
- **Risks:** Shader/Iris compatibility if custom `RenderLayer` states aren't restored cleanly; FPS drops if particle caps aren't enforced.
- **Acceptance Criteria:** Single unified `VfxLifecycleManager` pipeline; 0 legacy renderers registered; 0 Python image generators in repo; `VfxRenderUtils` easing & textured quads verified in client render.
- **Required Validation:** `BUILD_VALIDATED` · `RUNTIME_VALIDATED` (FPS & render-state check in `runClient`).

---

## Phase C2 — 68 Skill VFX & Icon Craft Overhaul (`GATED ON PHASE C1 + OWNER VISUAL APPROVAL`)
- **Goal:** Replace the 40+ generic/recolored 1–2 primitive VFX recipes and 32/68 reused procedural icon primitives with genuinely distinct, school-authentic visual identities (normal skills crisp/responsive; 17 Ultimates multi-stage cinematic with buildup, climax, impact, and aftermath).
- **Exact Affected Files:**
  - `src/client/java/com/arcanaworld/client/vfx/schools/Cluster1FundamentalVfx.java` .. `Cluster4ApexVfx.java` (17 schools, batched by cluster: Cluster 1 Fundamental → Cluster 2 Intermediate → Cluster 3 Mutated → Cluster 4 Apex, with Owner Visual Review after each cluster!).
  - `src/main/resources/assets/arcanaworld/textures/vfx/<school>/` (textured rings, ribbons, runes, decals generated strictly via compliant non-Python workflow).
  - `src/main/resources/assets/arcanaworld/textures/gui/skills/<school>/<skill_id>.png` (68 unique Transparent Silhouette icons with zero duplicated templates, approved by owner).
- **Dependencies:** Phase C1 complete; **Owner Visual Approval required per cluster** (4 schools/cluster) before advancing to the next cluster.
- **Risks:** High visual-design iteration cost if all 68 skills are built without intermediate owner review; mitigated by cluster-by-cluster visual gates.
- **Acceptance Criteria:** Zero recolored clone templates across the 68 skills; every Ultimate exhibits multi-stage progression (`windup → climax → impact → aftermath`); all 68 icons pass owner visual inspection at `16×16` and `24×24`.
- **Required Validation:** `BUILD_VALIDATED` · `RUNTIME_VALIDATED` (live capture via real server casts, NOT synthetic `VisualQaRunner` mocks) · **`OWNER VISUAL APPROVAL`**.

---

## Phase D — Full Runtime, Multiplayer & Performance QA (`FINAL RELEASE GATE`)
- **Goal:** Independently prove `BUILD_VALIDATED`, `RUNTIME_VALIDATED`, and `MULTIPLAYER_VALIDATED` with real server/client evidence (retiring synthetic mock seeding in `VisualQaRunner`).
- **Exact Affected Files:**
  - `src/client/java/com/arcanaworld/client/qa/VisualQaRunner.java` (convert to real server-authoritative cast testing or remove from production build).
  - Dedicated server & GameTest suites covering `MANA-TEST-01..04`, `PAS-TEST-01..10`, `WPN-TEST-01..08`, `MC-TEST-01..08`, persistence across save/reload, and tick budget `<= 3.50 ms/tick`.
- **Dependencies:** Phases B1, B2, B3, C1, C2 complete.
- **Required Validation:** `DOC_VALIDATED` · `STATIC_VALIDATED` · `BUILD_VALIDATED` · `RUNTIME_VALIDATED` · `MULTIPLAYER_VALIDATED` · `OWNER VISUAL APPROVAL`.
