# 05 — BUILD AND RUNTIME VALIDATION (`PHASE B1`)

**Overall Phase B1 Validation Classification:** **`BUILD_VALIDATED / RUNTIME_PENDING`**

| Category | Status | Exact Command / Evidence |
| :--- | :---: | :--- |
| **`STATIC_VALIDATED` (Docs)** | **`PASS`** | `python docs/scripts/validate_docs.py` → Exit `0` (`100% STATIC_PASS`: 16/16 SSOT files, 6/6 schemas, 216/216 items, 0 broken links, 0 P0 contradictions, `docs/integrated_rework/ <-> docs/ 1:1 synchronized`). |
| **`STATIC_VALIDATED` (JSON / Audio / Lang)** | **`PASS`** | `ArcanaDataLoadersTest.testSoundsJsonUsesValidMinecraft1211SoundEvents()` (73/73 `"type": "event"` verified against `SoundEvents.class` fields) & `testLocalizationParityBetweenEnUsAndViVn()` (`528 == 528` keys, 0 duplicates). |
| **`BUILD_VALIDATED`** | **`PASS`** | `.\gradlew test build --no-daemon` → Exit `0` (`BUILD SUCCESSFUL in 38s`; `compileJava`, `compileClientJava`, `compileTestJava`, `test` — all **143 unit tests passed**, `0` failures, `remapJar` + `build` succeeded). |
| **`RUNTIME_VALIDATED`** | **`NOT RUN`** | Live Minecraft client (`runClient`) interactive audio playback, live key rebind UI test, Hold G wheel test, and EN/VI language switching were not executed in this step. |
| **`MULTIPLAYER_VALIDATED`** | **`NOT RUN`** | No dedicated server + 2-client sound broadcast test executed. |
| **`OWNER VISUAL APPROVAL`** | **`PENDING`** | Requires owner inspection in-game. |
