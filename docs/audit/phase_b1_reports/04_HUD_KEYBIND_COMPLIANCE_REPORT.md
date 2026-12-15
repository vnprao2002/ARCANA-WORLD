# 04 — HUD & KEYBIND COMPLIANCE REPORT (`PHASE B1`)

## 1. Changes Implemented
- **`ArcanaHudOverlay.java`:**
  - Removed hardcoded `SLOT_KEYS = {"Q", "R", "F", "Z", "C"}` and added `slotKeyLabel(int slotIndex)` reading `ArcanaWorldClient.KEY_SLOT_1..5.getBoundKeyLocalizedText().getString()` so user-rebound keys update immediately on the HUD.
  - Replaced hardcoded `"NONE"`, `"OOC"`, `"COMBAT %ss"`, `"WPN"`, `"LCK"`, and raw `school.toUpperCase()` with `Text.translatable(...)` (`arcanaworld.school.<school>`, `hud.arcanaworld.*`).
  - Widened Mana/Passive bar slightly (`114` → `128px`) solely so Vietnamese strings (`NGOÀI CHIẾN`, `CHIẾN ĐẤU`) fit cleanly without colliding with the school label.
- **`RadialSchoolWheelScreen.java`:**
  - Replaced hardcoded `"Arcana School Wheel"`, `"SCHOOL"`, `"No Awakened Schools"`, and raw `schoolId.toUpperCase()` with `Text.translatable("gui.arcanaworld.radial_wheel.*")` and `Text.translatable("arcanaworld.school.<school>")`.
  - Dynamically sized node box width (`Math.max(..., lw + 12)`) so localized Vietnamese school names never overflow their boxes.
  - Preserved `shouldPause() == false` and `Hold G` (`KEY_RADIAL_WHEEL`) hold-to-open / release-to-confirm semantics.

## 2. Preserved Unchanged
- `ArcanaWorldClient.java` untouched (SHA-256 identical): `KEY_RADIAL_WHEEL = Hold G`, `KEY_SLOT_2 = R`, `KEY_TOGGLE_STANCE = V`.
- `SkillInputHandler.java` untouched.

## 3. Deferred Items (Not Invented in Phase B1)
- **Radial Wheel School Emblems & Slot 5 Weapon Icon HUD Enhancement:** Deferred to Phase C/D because exact HUD widget sprite geometry/fallback rules are not yet finalized in SSOT.
