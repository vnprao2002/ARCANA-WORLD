# ARCANA WORLD — PHASE B1.R: RUNTIME ACCEPTANCE & REGRESSION VERIFICATION REPORT

**Mode:** `TEST-ONLY / NO SOURCE MODIFICATIONS` *(Zero Java/resource/doc edits; zero Git commands; no Phase B2 execution)*  
**Environment:** Minecraft Java Edition `1.21.1` · Fabric Loader `0.16.5` · Fabric API `0.116.17+1.21.1` · Java `21`  
**Command Executed:** `.\gradlew runClient --no-daemon` (with existing `-Darcanaworld.visualqa=true`) → Exit `0` (`BUILD SUCCESSFUL in 1m 14s`)  
**Log Source:** `C:\Users\User\.gemini\antigravity\brain\932dde16-1241-4a50-827a-0fa1d5b062cd\.system_generated\steps\3676\output.txt`  
**Captured Screenshots:** `C:\Users\User\.gemini\antigravity\brain\932dde16-1241-4a50-827a-0fa1d5b062cd\phase_b1r_runtime\screenshots\`

---

## 1. Runtime Test Matrix

| # | Required Test | Verdict | Verifiable Evidence / Notes |
| :-: | :--- | :---: | :--- |
| **1** | Launch Minecraft `1.21.1` client via Gradle dev env | **`PASS`** | Launched cleanly (`Fabric Loader 0.16.5`, 56 mods including `arcanaworld 0.1.0`), loaded world `New World`, loaded `68 skill definitions` (`L154`), exited cleanly (`Exit 0`). |
| **2a** | `sounds.json` runtime load & event resolution in SoundEngine | **`PASS`** | `Sound engine started` (`L135`) with **ZERO** `Missing sound for event: arcanaworld:*` or `Unable to play empty soundEvent` warnings in the entire runtime log. |
| **2b** | Audible `WINDUP`, `CAST`, `IMPACT` playback through real skill casts | **`PENDING_OWNER_TEST`** | Automated VisualQA does not record audio output or invoke live combat casts; requires human ear verification in-game (see Checklist §3). |
| **3** | No duplicate audio or playback on invalid/cancelled cast | **`PENDING_OWNER_TEST`** | Requires interactive cast cancellation / invalid-cast testing in-game (see Checklist §3). |
| **4** | HUD key labels reflect user key rebindings | **`PASS`** | Proven live in `05_combat_hud_and_cast_bar.png`: `run/options.txt` contained user-rebound keys `Z / X / C / V / B`, and `ArcanaHudOverlay` dynamically rendered **`Z`, `X`, `C`, `V`, `B`** on Slots 1–5 instead of hardcoded `Q/R/F/Z/C`. |
| **5** | Radial School Wheel `Hold G`, release-to-confirm, non-pausing | **`PENDING_OWNER_TEST`** | Non-pausing render over live world observed in `04_radial_school_wheel.png`, but physical `Hold G` + mouse-hover + release-to-confirm switching requires live interactive input (see Checklist §3). |
| **6** | EN & VI HUD / Radial Wheel localization & missing-key check | **`FAIL`** *(Defect Found)* | **HUD (`05_combat_hud_and_cast_bar.png`):** `Hỏa`, `NGOÀI CHIẾN`, `VK`, `Hỏa Ngục Thiên Thạch (0.9s)` rendered cleanly with zero overflow.<br>**Radial Wheel (`04_radial_school_wheel.png`):** `Hỏa`, `Thủy`, `Lôi` translated cleanly, **BUT `chrono` and `gravity` rendered as raw keys `arcanaworld.school.chrono` and `arcanaworld.school.gravity`**, causing `arcanaworld.school.gravity` to collide visually with `Lôi`.<br>**Root Cause (verified read-only in `en_us.json:78-105`):** 4 of the 17 canonical schools (`blood`, `gravity`, `spatial`, `chrono`) are missing `arcanaworld.school.<id>` keys in **both** `en_us.json` and `vi_vn.json` (only legacy `ancestral_blood`/`space` existed). English runtime switch also `PENDING_OWNER_TEST`. |
| **7** | Mana, cooldown, skill activation & combat unchanged from pre-B1 | **`PENDING_OWNER_TEST`** | Static SHA-256 confirmed zero gameplay formula edits, but live combat feel requires manual in-game check (see Checklist §3). |
| **8** | Dedicated server + 2-client server-authoritative sound broadcast | **`MULTIPLAYER_NOT_RUN`** | No dedicated server + 2-client environment available in this single-client test session. |

---

## 2. Failed & Blocked Cases

### Confirmed Runtime Failure (Must Fix Before Full B1 Acceptance)
- **Case #6 (`RadialSchoolWheelScreen` & `ArcanaHudOverlay` canonical school localization):**
  - Missing in BOTH `en_us.json` and `vi_vn.json`:
    1. `arcanaworld.school.blood` (`Blood` / `Huyết`)
    2. `arcanaworld.school.gravity` (`Gravity` / `Trọng Lực`)
    3. `arcanaworld.school.spatial` (`Spatial` / `Không Gian`)
    4. `arcanaworld.school.chrono` (`Chrono` / `Thời Gian`)
  - Because both files lacked these 4 keys identically, static parity (`en == vi`) passed, and only **live runtime visual inspection (`04_radial_school_wheel.png`)** caught the defect.

### Preserved Blockers
- `DECISION A` (Skill JSON Schema), `DECISION B` (Boss CC Immunity), `TBD-02-01..03`, and the Manual Stance portion of `TBD-02-04` remain `BLOCKED`.
- `MULTIPLAYER_NOT_RUN`.

---

## 3. Concise Manual Owner Test Checklist (`PENDING_OWNER_TEST`)
1. **Audio (Cases #2b & #3):** Cast a cast-time skill (e.g. Fire Slot 4 `fire_meteor_cataclysm`) and verify distinct `WINDUP` → `CAST` → `IMPACT` sounds with no double-fire; cast `wind_slipstream_dash` / `light_purifying_bloom`; swap hotbar slot mid-cast and verify cast-interrupt sound without lingering cast audio.
2. **Radial Wheel (`Hold G`, Case #5):** Hold `G`, move mouse to another awakened school, release `G` — verify world does not pause, active school switches cleanly, and `ui.wheel_select` plays.
3. **Key Rebind & Language Toggle (Cases #4 & #6):** In Controls, rebind Slot 1 and confirm HUD updates immediately; toggle Language between English (`en_us`) and Vietnamese (`vi_vn`) and inspect HUD & Wheel labels.
4. **Gameplay Regression (Case #7):** Verify Mana deduction, cooldown sweeps, and skill damage match pre-B1 behavior.

---

## 4. Phase B1 Runtime Acceptance Recommendation
- **Recommendation:** **`HOLD B1 SIGN-OFF — APPLY MINIMAL PHASE B1.1 HOTFIX`**
  - Authorize a tiny, 3-file hotfix adding the 4 missing canonical school keys (`arcanaworld.school.blood`, `gravity`, `spatial`, `chrono`) to `en_us.json` and `vi_vn.json` + an assertion in `ArcanaDataLoadersTest` checking all 17 canonical `arcanaworld.school.<id>` keys.
  - Re-verify `04_radial_school_wheel.png` cleanly, then proceed to **Phase B2** upon owner authorization.
