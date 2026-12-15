# 08 — NEXT PHASE READINESS ASSESSMENT

## 1. Phase A.1 Status Classification

| Category | Items |
| :--- | :--- |
| **Completed & Verified** | Baseline inventory & SHA-256 hashes (`06`), static keybind conflict check (`Hold G` already bound in Java with zero Vanilla/mod conflicts, `05`), Boss CC runtime & consumer audit (`04`), Schema consumer & migration impact audit (`03`), SSOT conflict register (`02`), read-only `validate_docs.py` (`100% STATIC_PASS`, `07`). |
| **Completed (Not Runtime-Verified)** | Static verification of `RadialSchoolWheelScreen` hold/release/non-pausing code (`RUNTIME_VALIDATED` requires live Minecraft test). |
| **Pending Owner Approval** | (1) **Gate 1 Backup Strategy** (`git init` baseline commit vs external zip backup outside `D:\rpg-mod`); (2) **Gate 2 File-Level Plan** to apply `DECISION C` doc reconciliation (`DESIGN_DECISION_LOG.md`, `11_DESIGN_...md`, `10_REFERENCE_...md`) + optional missing `key.arcanaworld.radial_school_wheel` lang entry. |
| **BLOCKED** | `DECISION A` (Skill JSON Schema & runtime datapack wiring); `DECISION B` (Boss Diminishing CC Immunity); `TBD-02-01..03` & Manual Stance half of `TBD-02-04`. |
| **Not Started** | Phase B (server/audio/weapon/legacy remediation), VFX & icon rework, live Runtime/Multiplayer QA. |

---

## 2. Recommended Safe Implementation Order (Once Gates Unblock)
1. **Step 1 — Establish Rollback Baseline (Gate 1):** Execute owner-approved backup/Git baseline.
2. **Step 2 — Complete Phase A.1 Doc Reconciliation (Gate 2):** Apply approved `DECISION C` (`Hold G`) doc updates + optional lang key, re-run `validate_docs.py`.
3. **Step 3 — Resolve Blocked Owner Decisions (`DECISION A` & `DECISION B`):** Owner chooses Schema standard (`skill.schema.json` vs Doc 03 §3.4) and Boss CC standard (`8.0s` vs `10.0s`).
4. **Step 4 — Safe P0 Runtime/Data Fixes (Non-VFX):** Fix broken vanilla `.ogg` paths in `sounds.json`, wire `SkillDefinition` into runtime execution (post-`DECISION A`), fix `WeaponSpecialEngine` mana/item/archetype gates, isolate/retire legacy `Heat`/`Flow` & obsolete renderers, and verify with `BUILD` + `RUNTIME` + `MULTIPLAYER` tests.
5. **Step 5 — VFX & Icon Redesign Phase:** Replace untextured/recolored VFX templates & reused procedural icons under owner visual review.
