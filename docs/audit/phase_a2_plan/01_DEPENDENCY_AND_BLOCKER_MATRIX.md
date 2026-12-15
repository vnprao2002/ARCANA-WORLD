# ARCANA WORLD — PHASE A.2: DEPENDENCY & BLOCKER MATRIX

**Mode:** `STRICTLY READ-ONLY PLANNING` *(Zero files modified in `D:\rpg-mod`; zero Git commands; Phase A & A.1 reports preserved)*  
**Baseline Backup Preserved:** `D:\rpg-mod-backups\ArcanaWorld_Pre_PhaseA1_20261121_093350.zip` (`SHA-256: 72B1B5F50FEC9B567A65C5C5A39E8E8DE95F61062DD1CCB26AAAF8892778A955`)  
**Mandatory Entry Rule:** Every future implementation phase (`B1`, `B2`, `B3`, `C1`, `C2`, `D`) requires a **new verified external ZIP backup + SHA-256 manifest** in `D:\rpg-mod-backups\` before modifying any file.

---

## 1. Dependency Graph (Phases & Owner Gates)

```mermaid
flowchart TD
    G0["Pre-Phase Verified ZIP Backup (No Git)"] --> B1["Phase B1: Audio, Localization & HUD Binding Fixes (Unblocked)"]
    G0 --> B2["Phase B2: Server Gameplay, Weapon Special & Legacy Isolation (Unblocked)"]
    B1 --> C1["Phase C1: VFX Render Infrastructure & Legacy Renderer Retirement (Unblocked)"]
    B2 --> C1
    DA["OWNER GATE: DECISION A (Skill JSON Schema)"] --> B3["Phase B3: Data-Driven 68-Skill Wiring & Parameter Parity"]
    DB["OWNER GATE: DECISION B (Boss Diminishing CC)"] --> B3
    B2 --> B3
    C1 --> C2["Phase C2: 68 Skill VFX & Icon Craft Overhaul (Owner Visual Gate)"]
    B3 --> D["Phase D: Full BUILD, RUNTIME & MULTIPLAYER Verification"]
    C2 --> D
```

---

## 2. Independently Actionable Workstreams (UNBLOCKED — Ready Upon Owner Approval)

| Workstream | Target Phase | Evidence (Phase A / A.1) | Why Unblocked |
| :--- | :---: | :--- | :--- |
| **Broken `sounds.json` vanilla `.ogg` paths + unused `WINDUP`/`TRAVEL` stages** | **`Phase B1`** | `PHASE_A_COMPLIANCE_AUDIT.md §3.4` | Pure bug fix; no schema, Boss CC, or TBD dependency. |
| **48 missing `vi_vn.json` keys + hardcoded HUD/Wheel strings & keybind labels** | **`Phase B1`** | `PHASE_A_COMPLIANCE_AUDIT.md §5` | Uses already-approved `DECISION C` (`Hold G`) & existing `KeyBinding.getBoundKeyLocalizedText()`. |
| **`WeaponSpecialEngine` Mana cost, valid-weapon gate, 10-Archetype classification & safety checks** | **`Phase B2`** | `PHASE_A_COMPLIANCE_AUDIT.md §3.4`, `04_WEAPONS...:125-135` | SSOT File `04` is `LOCKED`; independent of Skill JSON schema (`DECISION A`). |
| **Server Mastery Damage Bonus (`+20%`), Mana Efficiency reduction (`<=40%`), PvP `0.75x`, dash/range parity** | **`Phase B2`** | `PHASE_A_COMPLIANCE_AUDIT.md §3.1-3.2`, `03_MAGIC...:58-93` | SSOT File `03` formulas are `LOCKED` (`IMP-006`, `IMP-013`). |
| **Retiring prohibited `Heat`/`WaterFlow` mechanics, 16 legacy tick loops, and 49 legacy skills (with safe save migration)** | **`Phase B2`** | `PHASE_A_COMPLIANCE_AUDIT.md §3.3`, `03_MAGIC...:146` | SSOT explicitly forbids Heat Meter (`LOCKED`). |
| **Retiring 3 obsolete client VFX renderers (`FireClientVfxRenderer`, `WaterClientVfxRenderer`, `UniversalCinematicVfxRenderer`), dead HUD stubs, and `renderWindTyphoonVortex` bug** | **`Phase C1`** | `PHASE_A_COMPLIANCE_AUDIT.md §4.1-4.2` | Infrastructure cleanup; unblocks clean textured multi-stage VFX pipeline. |
| **Removing prohibited Python asset generator (`tools/generate_water_icons.py`) & orphaned textures** | **`Phase C1`** | `PHASE_A_COMPLIANCE_AUDIT.md §4.3` | Enforces owner prohibition on Python image generation & `07_SKILL_VFX...:153-160`. |

---

## 3. Decision-Blocked Workstreams (MUST REMAIN FROZEN UNTIL OWNER DECIDES)

| Workstream | Blocking Gate | Exact Blocker Details |
| :--- | :---: | :--- |
| **Wiring `SkillDefinition` JSONs into runtime execution & fixing 68 JSON metadata (`cast_type`, `target_type`, `parameter_status`, flat vs nested path, 8 vs 9 roles)** | **`DECISION A`** (`CONF-01`) | Owner must choose `schemas/skill.schema.json` vs `03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md §3.4`. |
| **Reconciling Boss Diminishing CC (`8.0s` / 4-step vs `10.0s` / 3-step) & `GlobalCombatCapValidator` Damage Reduction cap (`60%` vs `75%`)** | **`DECISION B`** (`CONF-02`) | Owner must choose `00_MASTER_INDEX.md:147` vs `03_MAGIC...:90,387,461`. |
| **Dedicated `s2c_spawn_procedural_vfx` vs `FireVfxPayload` & `c2s_trigger_weapon_special` vs `CastSkillPayload` slot 4** | **`CONF-04` / `CONF-05`** | Owner must confirm whether to keep existing channels or migrate to `SYSTEM_ARCHITECTURE.md:172,177` packet IDs. |
| **Innate 5-school chance, `resonance_chamber` fees, 3–5 school EXP burden, Manual Stance default key (`V` vs `X`)** | **`TBD-02-01..04`** | Remain `CONFIG DEFAULT / TBD` per `DESIGN_DECISION_LOG.md:59-64`. |
| **Final 68 Skill VFX artistic overhaul & 68 handcrafted/distinct Skill Icons** | **Owner Visual Approval** | Visual quality acceptance belongs solely to the project owner; requires iterative visual review. |
