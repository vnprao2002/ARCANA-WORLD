# 01 — OWNER DECISION REGISTER (PHASE A.1)

**Project:** ArcanaWorld (`D:\rpg-mod`)  
**Phase:** `Phase A.1` — SSOT Conflict Isolation, Approved Keybind Resolution & Baseline Protection  
**Repository Modification Status:** `NONE` *(Stopped at Gate 1 — Baseline Safety; zero files modified in `D:\rpg-mod`)*

---

## 1. Phase A.1 Owner Decisions

| Decision ID | Topic | Owner Decision | Status | Authorized Scope | Blocked / Forbidden Actions |
| :--- | :--- | :--- | :---: | :--- | :--- |
| **`DECISION A`** | Skill JSON Schema (`03_MAGIC...` vs `schemas/skill.schema.json`) | **No option selected** | **`BLOCKED — OWNER DECISION PENDING`** | Read-only documentation of both definitions, consumer audit, and migration impact analysis (`03_SCHEMA_COMPATIBILITY_IMPACT_ANALYSIS.md`). | Modifying either schema, editing the 68 skill JSON files, converting units (`cooldown_seconds` ↔ `cooldown_ticks`), renaming fields, or altering role enums. |
| **`DECISION B`** | Boss Diminishing CC Immunity (`00_MASTER_INDEX.md` vs `03_MAGIC...`) | **No option selected** | **`BLOCKED — OWNER DECISION PENDING`** | Read-only preservation of both definitions, current runtime audit, and impact analysis (`04_BOSS_CC_IMPACT_ANALYSIS.md`). | Changing `GlobalCombatCapValidator`, CC tiers, immunity duration (`8.0s` vs `10.0s`), combat balance, or unit tests. |
| **`DECISION C`** | Radial School Wheel Default Keybind (`TBD-02-04` partial) | **Radial School Wheel = `Hold G`**; Skill 2 (`R`) must NOT be reassigned | **`OWNER APPROVED`** *(Doc reconciliation & optional localization pending Gate 1 baseline protection + Gate 2 file-level approval)* | Inspect keybind registration & conflicts (`05_RADIAL_WHEEL_KEYBIND_VERIFICATION.md`); prepare exact file-level doc update plan without redesigning the wheel or HUD. | Redesigning Radial Wheel UI, modifying unrelated HUD behavior, reassigning Skill 2 (`R`), or editing repo files before Gate 1 rollback baseline is approved. |

---

## 2. Other Unresolved Owner TBD Gates (Unchanged)

Per `docs/integrated_rework/DESIGN_DECISION_LOG.md:59-64`:
- **`TBD-02-01`** (Innate 5-school awakening chance: `0.1%` vs `0.0%`) — **`UNRESOLVED / UNCHANGED`**
- **`TBD-02-02`** (`resonance_chamber` awakening fee & materials for schools 2–5) — **`UNRESOLVED / UNCHANGED`**
- **`TBD-02-03`** (Multi-school EXP burden for 3–5 schools) — **`UNRESOLVED / UNCHANGED`**
- **`TBD-02-04` (Manual Stance Toggle half):** Radial Wheel default is now owner-approved as **`Hold G`** (`DECISION C`), while Manual Stance Toggle (`V` vs `X`) remains untouched at current default `Press V` unless separately changed by owner.
