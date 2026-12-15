# 03 — SCHEMA COMPATIBILITY IMPACT ANALYSIS (`DECISION A — BLOCKED`)

**Status:** `BLOCKED — OWNER DECISION PENDING` *(Zero schema or JSON files modified)*

---

## 1. Competing Definitions

| Dimension | Definition 1: `03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md` (§3.4, `L81-135`) | Definition 2: `schemas/skill.schema.json` (`L6-178`) & Current JSONs |
| :--- | :--- | :--- |
| **Datapack Path** | Flat: `data/arcanaworld/skills/<skill_id>.json` (`L96`) | Nested: `data/arcanaworld/skills/<school>/<skill_id>.json` |
| **School Field** | `school` | `school_id` (`arcanaworld:<school>`) |
| **Time Units** | `cast_time_ticks` (int), `cooldown_ticks` (int) | `cast_ticks` (int), `cooldown_seconds` (number `0.5..120.0`) |
| **Role Dictionary** | **8 Roles** (`L81-93`, no `ULTIMATE` role) | **9 Roles** (adds `"ULTIMATE"` at `L70`) |
| **Extra Gameplay Blocks** | `hitbox_dimensions`, `damage_type`, `pve_pvp_modifier`, `scaling`, `vfx_sfx` | `status_effects[]` (`duration_seconds`, `amplifier`), optional `presentation` |
| **Interrupt Rule Enum** | `"CANCEL_ON_HARD_CC_OR_DEATH_BEFORE_IMPACT_TICK"` | `"NONE"`, `"CANCEL_ON_HARD_CC"`, `"CANCEL_ON_DAMAGE_OR_CC"` |

---

## 2. Verified Current Consumers in `D:\rpg-mod`

Direct recursive search across `src/` confirms:
1. **`src/main/java/com/arcanaworld/skill/SkillDefinition.java` (`L13-182`):** Parses Definition 2 (`skill.schema.json`).
2. **`src/main/java/com/arcanaworld/data/ArcanaDataLoaders.java` (`L64-76`):** Loads `skills/**/*.json` via `SkillDefinition.fromJson(...)` and calls `SkillRegistry.applyLoadedDefinitions(...)`.
3. **`src/main/java/com/arcanaworld/skill/SkillRegistry.java` (`L25, L359-376`):** Stores `LOADED_DEFINITIONS` and exposes `getDefinition(Identifier)` and `allDefinitions()`.
4. **`src/test/java/com/arcanaworld/data/ArcanaDataLoadersTest.java` (`L54-86`):** Unit-tests parsing all 68 nested JSONs and `clampToCaps()`.
5. **Runtime Combat Consumers (`ArcanaServerState.java`, `ArcanaUniversalSkillEngine.java`):** **ZERO (`0`) consumers.** Runtime execution exclusively reads static `ArcanaSkill` + `SkillTuning` from `CanonicalSchoolSkills.java`.

---

## 3. Migration Impact & Risk Matrix

| If Owner Chooses... | Required Changes | Risk Level |
| :--- | :--- | :---: |
| **Option 1: Standardize on `schemas/skill.schema.json` (Definition 2)** | Update Doc 03 §3.4 (`L81-135`) to match `skill.schema.json`; correct `parameter_status` (`STARTING_VALUE`), `cast_type`, `target_type`, and 3 numeric mismatches across 68 JSONs; wire `SkillRegistry.getDefinition()` into `ArcanaServerState` & `ArcanaUniversalSkillEngine`. | **LOW** *(Matches existing `validate_docs.py` schema & Java loader; avoids rewriting 68 file paths)* |
| **Option 2: Standardize on Doc 03 §3.4 (Definition 1)** | Rewrite `docs/integrated_rework/schemas/skill.schema.json` (and `docs/schemas/skill.schema.json`), flatten all 68 JSON file paths, convert `cooldown_seconds` → `cooldown_ticks`, rename `school_id`/`cast_ticks`, remap 17 `"ULTIMATE"` roles to the 8-role dictionary, rewrite `SkillDefinition.java` & `ArcanaDataLoadersTest.java`. | **HIGH** *(Breaks existing JSON schema validator & requires full migration of 68 files + loader + tests)* |

**Blocked Downstream Tasks:** Wiring `/reload` datapacks into runtime combat, fixing collapsed `cast_type`/`target_type`/`parameter_status` in the 68 JSONs, and removing hardcoded `CanonicalSchoolSkills` tuning duplication.
