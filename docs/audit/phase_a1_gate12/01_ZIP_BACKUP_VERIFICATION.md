# 01 — ZIP BACKUP VERIFICATION (`GATE 1 — PASS`)

**No-Git Policy Honored:** Zero Git commands executed; no `.git` directory or `.gitignore` created or modified.

| Field | Verified Value |
| :--- | :--- |
| **Backup Archive Path** | `D:\rpg-mod-backups\ArcanaWorld_Pre_PhaseA1_20261121_093350.zip` |
| **Archive Size** | `112,293,349` bytes (~`107.09 MiB`) |
| **Archive SHA-256** | `72B1B5F50FEC9B567A65C5C5A39E8E8DE95F61062DD1CCB26AAAF8892778A955` |
| **Backed-Up File Count** | `9,814` files (`238,401,721` uncompressed bytes) |
| **Excluded Regenerable Caches** | `.gradle/`, `build/`, `bin/`, `logs/`, `__pycache__/`, `run/logs/`, `run/crash-reports/`, `run/downloads/` |
| **Full File-Level SHA-256 Manifest** | `C:\Users\User\.gemini\antigravity\brain\932dde16-1241-4a50-827a-0fa1d5b062cd\phase_a1_gate12\full_backup_sha256_manifest.txt` |
| **ZIP CRC Integrity (`testzip()`)** | `PASS` (`None` — 0 corrupt members) |
| **Temp Extraction Test** | `PASS` — extracted all `9,814` files to separate temp folder `D:\rpg-mod-backups\_verify_extract_20261121_093350`, verified 15 critical project files hash-identical to `D:\rpg-mod`, then deleted temp folder only. Live project untouched during backup & verification. |
| **Gate 1 Verdict** | **`PASS`** |
