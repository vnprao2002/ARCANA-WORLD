# 05 — REMAINING BLOCKERS (STOPPING BEFORE PHASE B)

## 1. Decisions Remaining `BLOCKED` (Owner Decision Required)
1. **`DECISION A` — Skill JSON Schema (`CONF-01`):**
   - `03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md:81-135` (`school`, `cast_time_ticks`, `cooldown_ticks`, flat paths, 8 roles) vs `schemas/skill.schema.json` (`school_id`, `cast_ticks`, `cooldown_seconds`, nested paths, 9 roles including `"ULTIMATE"`).
   - Blocks wiring `SkillDefinition` datapacks into runtime combat and normalizing the 68 skill JSONs.
2. **`DECISION B` — Boss Diminishing CC Immunity (`CONF-02`):**
   - `00_MASTER_INDEX.md:147` (`100% -> 50% -> Unstoppable 10.0s`) vs `03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md:90,387,461` (`100% -> 50% -> 25% -> 8.0s` — matches current `GlobalCombatCapValidator.java`).
3. **Unresolved `TBD` Gates (Unchanged):**
   - `TBD-02-01` (Innate 5-school awakening chance)
   - `TBD-02-02` (`resonance_chamber` awakening fee & materials)
   - `TBD-02-03` (3–5 school EXP burden)
   - Manual Stance Toggle portion of `TBD-02-04` (`Press V` vs `Press X`)

## 2. Phase B / Future Scope (Not Started — Requires Explicit Owner Authorization)
- Fixing broken vanilla `.ogg` paths in `assets/arcanaworld/sounds.json`.
- Remediating `WeaponSpecialEngine` (mana cost, item/archetype validation, persisted cooldown, safety checks).
- Retiring/isolating legacy Fire/Water engines, `Heat`/`WaterFlow`, and 3 obsolete client VFX renderers.
- Replacing untextured/recolored VFX templates and reused procedural icons under owner visual review.
- Running full `BUILD_VALIDATED`, `RUNTIME_VALIDATED`, and `MULTIPLAYER_VALIDATED` test suites.
