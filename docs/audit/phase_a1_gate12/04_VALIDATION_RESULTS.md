# 04 — VALIDATION RESULTS (POST-GATE 2)

| Validation Category | Status | Verifiable Evidence |
| :--- | :---: | :--- |
| **`GATE 1 — ZIP BACKUP`** | **`PASS`** | `D:\rpg-mod-backups\ArcanaWorld_Pre_PhaseA1_20261121_093350.zip` (`9,814` files, `testzip() == None`, temp extraction verified `9,814` files & 15 critical hashes). |
| **`STATIC_VALIDATED` (Docs)** | **`PASS`** | `python docs/scripts/validate_docs.py` exited `0` (`100% STATIC_PASS`: 16/16 SSOT files, 6/6 schemas, 216/216 items, 0 broken links, 0 P0 contradictions, `docs/integrated_rework/ <-> docs/ 1:1 synchronized`). |
| **`STATIC_VALIDATED` (Lang JSON)** | **`PASS`** | Python `json.load()` confirmed valid UTF-8 JSON for `en_us.json` (`520` keys) and `vi_vn.json` (`472` keys), with `key.arcanaworld.radial_school_wheel` verified in both. |
| **`STATIC_VALIDATED` (Mirrors & Controls)** | **`PASS`** | SHA-256 parity confirmed for both mirrored SSOT doc pairs; control files (`ArcanaWorldClient.java`, `GlobalCombatCapValidator.java`, `skill.schema.json`) confirmed 100% unchanged. |
| **`DOC_VALIDATED`** | **PARTIAL (`DECISION C` RESOLVED; `A`/`B` BLOCKED)** | `CONF-03` (Radial Wheel `Hold G`) reconciled across SSOT & plans; `CONF-01` (Schema) and `CONF-02` (Boss CC) remain explicitly `BLOCKED`. |
| **`BUILD_VALIDATED`** | **`NOT RUN`** | No Java source files were modified; Gradle build/test was not executed in this step. |
| **`RUNTIME_VALIDATED`** | **`NOT RUN`** | Not executed in this step. |
| **`MULTIPLAYER_VALIDATED`** | **`NOT RUN`** | Not executed in this step. |
| **`OWNER VISUAL APPROVAL`** | **`PENDING`** | Belongs solely to the project owner. |
