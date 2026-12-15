# 03 — LOCALIZATION PARITY REPORT (`PHASE B1`)

## 1. Key-Set Comparison Summary

| Metric | Before Phase B1 | After Phase B1 |
| :--- | :---: | :---: |
| `en_us.json` total keys | `520` | **`528`** (`+8` HUD/Wheel keys) |
| `vi_vn.json` total keys | `472` | **`528`** (`+48` missing Water skill keys + `+8` HUD/Wheel keys) |
| Keys in `en_us` missing from `vi_vn` | `48` | **`0`** |
| Keys in `vi_vn` missing from `en_us` | `0` | **`0`** |
| Duplicate JSON keys | `0` | **`0`** |

## 2. Keys Added
- **48 missing Vietnamese translations added to `vi_vn.json`:** All 24 legacy Water skill titles + descriptions (`abyssal_maelstrom`, `abyssal_ring`, `aqua_domain`, `aqua_whip`, `cascade_deluge`, `deluge_cataclysm`, `fluid_afterimage`, `geyser_burst`, `hydro_snare`, `hydro_sphere`, `law_of_water`, `liquid_armor`, `ocean_heart`, `purifying_mist`, `reversal_current`, `ripple_stride`, `tide_surge`, `torrent_blade`, `torrential_overload`, `vapor_wall`, `water_dragon_coil`, `water_jet`, `water_mirror`, `whirlpool_trap`).
- **8 new HUD & Radial Wheel keys added to both `en_us.json` & `vi_vn.json`:**
  - `hud.arcanaworld.school_none`, `hud.arcanaworld.status_ooc`, `hud.arcanaworld.status_combat`, `hud.arcanaworld.slot_weapon`, `hud.arcanaworld.slot_locked`
  - `gui.arcanaworld.radial_wheel.title`, `gui.arcanaworld.radial_wheel.center_default`, `gui.arcanaworld.radial_wheel.empty`
- **Validation:** Verified by `ArcanaDataLoadersTest.testLocalizationParityBetweenEnUsAndViVn()` (**PASS**).
