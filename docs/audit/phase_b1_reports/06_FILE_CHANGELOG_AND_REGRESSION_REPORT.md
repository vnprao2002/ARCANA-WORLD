# 06 — FILE CHANGELOG AND REGRESSION REPORT (`PHASE B1`)

## 1. Exact Changed Files (8 Files Total)

| File (Relative to `D:\rpg-mod`) | Reason | Post-B1 SHA-256 |
| :--- | :--- | :--- |
| `src\main\resources\assets\arcanaworld\sounds.json` | Repaired all 73 entries to `"type": "event"` with valid Minecraft `1.21.1` `SoundEvents` IDs. | `52351E7564D12216E86D5FB89E609E369A2CBEB930366D1A39A064BB6EA83A3F` |
| `src\main\resources\assets\arcanaworld\lang\en_us.json` | Added 8 HUD & Radial Wheel localization keys (`520` → `528` keys). | `E1CE1902D870471F25F05086FC01807177E04F880104927C0D35BCA5B42F99CD` |
| `src\main\resources\assets\arcanaworld\lang\vi_vn.json` | Added 48 missing Water skill translations + 8 HUD/Wheel keys (`472` → `528` keys; 100% parity). | `B62B7B103B754A15B250D2663E7BDF5914BA3EB10BAAD758CA34A5D9E7FD1118` |
| `src\main\java\com\arcanaworld\server\ArcanaServerState.java` | Restored server-authoritative `SoundStage.WINDUP` playback at existing `"prepare"` dispatch (`L254-256`). | `0D47F760E92728490C69EC0CA9134BD56E2CD965C1F6DE35E56E17F8C35F829D` |
| `src\main\java\com\arcanaworld\server\ArcanaUniversalSkillEngine.java` | Unified 4 bypassed skills (`wind_slipstream_dash`, `lightning_flash_step`, `light_purifying_bloom`, `spatial_swap_matrix`) through `ArcanaSoundManager.playStage(...)`. | `074960EDFF38E12759AE7CB42A47D330A5D2A6FB16DE1E107BF8ECDAEDEE6591` |
| `src\client\java\com\arcanaworld\client\hud\ArcanaHudOverlay.java` | Replaced hardcoded keybind strings with `KeyBinding.getBoundKeyLocalizedText()` and hardcoded HUD strings with `Text.translatable(...)`. | `9268B2CF580977A8B6DA36BF6E3B4A0B6D3BD8934868DA36091378C75EB64010` |
| `src\client\java\com\arcanaworld\client\hud\RadialSchoolWheelScreen.java` | Replaced hardcoded wheel text & raw school IDs with `Text.translatable(...)`; dynamic node width for Vietnamese text. | `95C6E0BA7FDEB8FD2CB0ABFF4083A37F295C5932D951DD6431E5A7D6DB5DAF79` |
| `src\test\java\com\arcanaworld\data\ArcanaDataLoadersTest.java` | Added programmatic `SoundEvents` 1.21.1 validation test + EN/VI localization parity test. | `C7E8C3EA86FD2C245AE1EB55A6526E77F421A7BB860237CC4C3EBFF59886F5F1` |

## 2. Untouched Prohibited / Control Files Verified
- `ArcanaWorldClient.java` (`31BB16377AC5A205A795FA26B131F0370A4A28049756AD5BDB80D0D185B3995A`) — **UNCHANGED**
- `GlobalCombatCapValidator.java` (`289B19F226A3D49945CF20CDF76A6619CC3B14515E3E31D6E873CF79E4E09373`) — **UNCHANGED** (`DECISION B` untouched)
- `docs/integrated_rework/schemas/skill.schema.json` (`B27A3301AD1628ECA5B8141C73D9630CC65457F9A2E7EDB8423923B3082E9B00`) — **UNCHANGED** (`DECISION A` untouched)
- Zero modifications to skill JSONs, `CanonicalSchoolSkills.java`, `WeaponSpecialEngine.java`, legacy Fire/Water engines, VFX renderers, skill icons, or networking packets.
- Zero unit-test regressions (`143/143` tests passing).
