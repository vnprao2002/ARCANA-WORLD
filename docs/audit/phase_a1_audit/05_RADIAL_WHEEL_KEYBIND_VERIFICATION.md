# 05 — RADIAL WHEEL KEYBIND VERIFICATION (`DECISION C — OWNER APPROVED: HOLD G`)

**Owner Decision:** **Radial School Wheel = `Hold G`** (Skill 2 remains `R`).  
**Edit Status:** `NO FILES MODIFIED YET` *(Stopped at Gate 1 — Baseline Safety & Gate 2 — File-Level Approval)*

---

## 1. Current ArcanaWorld Keybinding Inventory (`ArcanaWorldClient.java:43-52`)

| KeyBinding Field | Translation Key | Bound Default Key | Vanilla 1.21.1 Conflict? | ArcanaWorld Conflict? |
| :--- | :--- | :---: | :--- | :---: |
| `OPEN_PROGRESSION` | `key.arcanaworld.open_progression` | `H` | None | None |
| `KEY_SLOT_1` | `key.arcanaworld.slot_1` | `Q` | Drop Item (pre-existing) | None |
| `KEY_SLOT_2` | `key.arcanaworld.slot_2` | **`R`** | None | **None (Preserved)** |
| `KEY_SLOT_3` | `key.arcanaworld.slot_3` | `F` | Swap Offhand (pre-existing) | None |
| `KEY_SLOT_4` | `key.arcanaworld.slot_4` | `Z` | None | None |
| `KEY_SLOT_5` | `key.arcanaworld.slot_5` | `C` | None | None |
| `KEY_TOGGLE_STANCE` | `key.arcanaworld.toggle_passive_stance` | `V` | None | None |
| **`KEY_RADIAL_WHEEL`** | **`key.arcanaworld.radial_school_wheel`** | **`G` (`GLFW_KEY_G`)** | **None (Unbound in Vanilla 1.21.1)** | **None** |

---

## 2. Static Behavior Verification (Code Inspection Only)

- **Registration:** `ArcanaWorldClient.java:52` already registers `KEY_RADIAL_WHEEL = registerKey("key.arcanaworld.radial_school_wheel", GLFW.GLFW_KEY_G);` via `KeyBindingHelper.registerKeyBinding` (freely rebindable in Controls).
- **Hold-to-Open:** `ArcanaWorldClient.java:225-229` opens `new RadialSchoolWheelScreen()` while `KEY_RADIAL_WHEEL.isPressed()` and `client.currentScreen == null && ArcanaClientState.get().isRegistered()`.
- **Release-to-Confirm & Close:** `RadialSchoolWheelScreen.java:51-61` checks `!ArcanaWorldClient.KEY_RADIAL_WHEEL.isPressed()` in `tick()` and calls `confirmAndClose()`, sending `requestSelectActiveSchool(selected)` if a different awakened school slice is hovered.
- **Non-Pausing:** `RadialSchoolWheelScreen.java:139-141` overrides `shouldPause() { return false; }`.
- **Conclusion:** Working Java implementation **already uses `Hold G`** and preserves Skill 2 (`R`) — **no Java code rewrite is required**.
- **Limitation:** Static inspection **cannot prove** runtime hold/release behavior in Minecraft (`RUNTIME_VALIDATED` remains `NOT RUN`).

---

## 3. Exact File-Level Reconciliation Plan (Pending Gate 1 Backup + Gate 2 Approval)

| File | Exact Planned Change | Scope |
| :--- | :--- | :--- |
| `docs/integrated_rework/DESIGN_DECISION_LOG.md` (`L64`) & `docs/DESIGN_DECISION_LOG.md` (`L64`) | Record `DECISION C` (`Hold G` approved for Radial School Wheel; Skill 2 stays `R`; Manual Stance Toggle half of `TBD-02-04` remains unchanged). | Doc governance |
| `docs/integrated_rework/11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` (`TBD-02-04` row) & `docs/11_DESIGN_...md` | Synchronize `TBD-02-04` Radial Wheel default to `Hold G (OWNER APPROVED)` so `validate_docs.py` `integrated_rework/ <-> docs/` 1:1 sync stays `STATIC_PASS`. | Doc governance |
| `docs/implementation_plan/10_REFERENCE_BENCHMARK_AND_POLISH_PLAN.md` (`L23, L106, L126-127, L192`) | Fix contradictory `Hold R` references to `Hold G` and remove conflicting `R/E: S2` label so Skill 2 = `R` and Radial Wheel = `Hold G` are consistent. | Doc reconciliation |
| `src/main/resources/assets/arcanaworld/lang/en_us.json` & `vi_vn.json` *(Optional — requires explicit authorization)* | Add missing translation key `"key.arcanaworld.radial_school_wheel"` (`"Radial School Wheel"` / `"Vòng Chọn Trường Phái"`) so Controls screen shows readable text. | Resource localization only |
