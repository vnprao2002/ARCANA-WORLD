# 06 — BASELINE PROTECTION REPORT (`GATE 1 — BLOCKER TRIGGERED`)

## 1. Version-Control & Rollback Status
- `Test-Path D:\rpg-mod\.git` → **`False`**
- `Test-Path D:\.git` → **`False`**
- **Result:** Neither `D:\rpg-mod` nor its parent directory `D:\` is version-controlled. **No safe automated rollback baseline exists.**
- **Gate 1 Action Taken:** Stopped before editing **any** file in `D:\rpg-mod` (zero files created, modified, deleted, or initialized).

---

## 2. Repository Inventory (`D:\rpg-mod`, Pre-Change)

| Directory | File Count |
| :--- | :---: |
| `src\main\java` | `71` |
| `src\client\java` | `35` |
| `src\test\java` | `32` |
| `src\main\resources` | `601` |
| `docs\integrated_rework` | `23` |
| `docs\implementation_plan` | `20` |
| `tools` | `3` |

---

## 3. Pre-Change SHA-256 Hashes (In-Scope Files)

| File (Relative to `D:\rpg-mod`) | SHA-256 Hash |
| :--- | :--- |
| `docs\integrated_rework\00_MASTER_INDEX.md` | `B2FF977A74FCD7831B8922D5080554C60075BC8E2F772742068F190F1146EFEF` |
| `docs\integrated_rework\11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md` | `F7D5813AFDECD2AF9CAC95B1E1F09A7060FC4F3D5B005962AE6BE842586F1B73` |
| `docs\integrated_rework\SYSTEM_ARCHITECTURE.md` | `DEEC986BE9C93737B1AED7A7F4C0AD981D22AC85E400D1129398E8BBF2E95EB2` |
| `docs\integrated_rework\03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md` | `30EEF9A257C65F3401D97B07B8EAE782F78670B9A8DC519688BA4BDBE5359D02` |
| `docs\integrated_rework\DESIGN_DECISION_LOG.md` | `83178249D83ABD0EBBEBBD12E59532A6B0510B19E057A9B274FDF415150E880E` |
| `docs\integrated_rework\schemas\skill.schema.json` | `B27A3301AD1628ECA5B8141C73D9630CC65457F9A2E7EDB8423923B3082E9B00` |
| `docs\implementation_plan\10_REFERENCE_BENCHMARK_AND_POLISH_PLAN.md` | `D71E8454E4B557DB5224F2826299CD7021B5F4682CBD7815664F542F6032A3AB` |
| `src\client\java\com\arcanaworld\client\ArcanaWorldClient.java` | `31BB16377AC5A205A795FA26B131F0370A4A28049756AD5BDB80D0D185B3995A` |
| `src\client\java\com\arcanaworld\client\hud\RadialSchoolWheelScreen.java` | `2D70FAA9422A4987FA266A9D535C21C02CD5042E92F93605F468A0F6FF0D903A` |
| `src\client\java\com\arcanaworld\client\hud\ArcanaHudOverlay.java` | `B7B47D22E3F455D671C1B554527451D8350AFBE922523D12BFD6B4F24A5BF458` |
| `src\client\java\com\arcanaworld\client\input\SkillInputHandler.java` | `452AF6DFF8067015917FE64C06FC124D39C1429ECFCC81123CA79D9E6C967EE4` |
| `src\main\java\com\arcanaworld\combat\GlobalCombatCapValidator.java` | `289B19F226A3D49945CF20CDF76A6619CC3B14515E3E31D6E873CF79E4E09373` |
| `src\main\java\com\arcanaworld\skill\SkillDefinition.java` | `05744BBA64A10934CA396E884906AF733C8B4C774B0B853628CE9D0A9F149A62` |
| `src\main\java\com\arcanaworld\data\ArcanaDataLoaders.java` | `983CEFAC48FA37A94EADC2658681C9095954E2487D924AF5DE6C011BBF1B9BD0` |

---

## 4. Proposed Safe Backup / Version-Control Strategies (Awaiting Owner Approval)
1. **Option 1 (Recommended): Initialize Local Git Baseline in `D:\rpg-mod`**
   - Run `git init`, add a clean `.gitignore` (excluding `build/`, `.gradle/`, `run/`), and create an initial baseline commit `"chore: pre-remediation baseline snapshot"` before any edits. Enables instant `git diff` and file-level rollback.
2. **Option 2: External Archive Backup Outside `D:\rpg-mod`**
   - Copy `src/`, `docs/`, `tools/`, `build.gradle`, `gradle.properties` to an external timestamped archive (e.g. `D:\rpg-mod-backups\baseline-2026-11-21.zip`) outside `D:\rpg-mod` without touching repository metadata.
