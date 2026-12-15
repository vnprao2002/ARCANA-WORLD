# Runtime validation runbook

Full R2 Acceptance is pending. This procedure distinguishes embedded GameTests, an actual dedicated server, two actual rendered Minecraft clients and performance workload. Record revision/JDK/OS/CPU/RAM/GPU/render distance/mods, runID, commands, logs/XML/video, expected/actual and SHA-256. Never publish account tokens or world/player personal data.

## Automated foundation checks

Use Java21 and the project Gradle wrapper:

```powershell
./gradlew.bat build runRuntimeGameTest -Parcanaworld_gametest=true --offline --no-daemon
python docs/scripts/validate_docs.py
python docs/remake/scripts/audit_remake.py
python docs/remake/scripts/validate_governance.py
```

GameTest uses `run-runtime-gametest`, report `reports/runtime-gametest-results.xml`. Add `-Parcanaworld_validation_run=passive_verified` for the isolated current fixture world; run twice without editing source to test the process-restart witness. Copy logs/XML after each run before the next overwrites them. A new run name creates a fresh world; do not delete/reuse important worlds. It includes embedded players and is **not multiplayer acceptance**. `ValidationConnections` supplies a test-only ACK through the validated server intent boundary; embedded teleport completion is explicit. Neither is a real client. Release JAR must exclude all GameTest/recovery classes, entrypoints and resources. Source hashes and protected-baseline comparison belong to the same final source revision.

## Dedicated server and two actual clients — BLOCKED here

Current environment capture:15.95GiB RAM/about2.99GiB free, Java21, no two actual rendered clients. A normal dedicated launch was attempted after GameTests: Minecraft stopped at `run-runtime-server/eula.txt` with `eula=false`. The Gradle task returned0, but no listening server or multiplayer session was established. Evidence: `reaudit-evidence/acceptance/dedicated-launch.log` and `environment.json`. No account credentials were inspected and no EULA was accepted automatically. The two-client scene is **BLOCKED_ENVIRONMENT**, not PASS; free memory alone is not proof two clients cannot run.

On a machine with adequate available memory, create a separate fresh test world. Run:

```powershell
./gradlew.bat runServer -Parcanaworld_runtime=remake --no-daemon
```

Normal server files live in `run-runtime-server`. Owner handles Minecraft's EULA step and server setup. Use the same built mod on **two actual Minecraft1.21.1/Fabric clients**, both with JVM argument `-Darcanaworld.runtime=remake`; allocate separate client directories and identities. Keep the server restricted to your test network. Do not substitute fake players, bots or a second GameTest entity for a rendered client.

| Test | Actual procedure | Expected / evidence |
|---|---|---|
| MP-HELLO |Both clients join the dedicated server; inspect log/client state |Same process session/current revision/dimension; two separate leases;68publicIDs each; ready owner state; no legacy callback registration |
| MP-RECONNECT |Disconnect/rejoin clientA whileB stays |A clears old state/catalog/window; new lease; ICD/mana not reset;B unchanged |
| MP-DIMENSION |MoveA to another dimension using test operator setup, return |Owned resources/reservations cleaned; fresh lease/ACK; no old-dimension events or stale owner HUD |
| MP-RELOAD |`/reload` while both connected; repeat with one invalid test datapack definition |Valid whole revision publishes and both re-ACK; invalid candidate rejects whole publish, retains old snapshot. Never edit protected68JSON to create the fixture |
| MP-STALE |Use a dev-only protocol test client/tool to replay previous session/lease/revision intents |Rejected before state mutation; no cast/resource spend. Normal release client currently has no intent-debug UI; this test needs that controlled harness, not invented evidence |
| MP-PRIVACY |Give A/B different school/loadout/mana in the disposable world; record decoded owner-state traffic at both clients |Each sees only its own private state; public catalog excludes private player fields. Redact personal identifiers from evidence |
| MP-ORDER |Controlled dev client replays and reorders bounded intents/events; record sequence and resulting store state before/after |Duplicate or stale events do not spend twice or roll back owner state. The controlled client tool and real transport recording remain prerequisites; unit coverage does not close this row |
| MP-CAST-REJECT |Send a valid leased request for an unmapped skill, then repeat under cooldown/stale revision with the dev client |Explicit rejection and no reservation/mana/cooldown mutation attributable to a rejected request. Future accepted-production-skill checks wait for R4 |
| MP-RESCUE |Typed Last Stand armor, Phoenix in inventory/main/offhand; A takes controlled ordinary and fatal damage whileB observes |Threshold crossing only; correct shield absorption/expiry/ICD; Light→Phoenix→Totem→Death; downstream unconsumed; two-sided logs/video |
| MP-SKILL |Observe actual R4 handler effect onB after handlers exist |**DEPENDENCY_BLOCKED:** no current production handler; never inject a cosmetic impact and call gameplay passed |

Typed armor setup may be given by an operator in a **test world**, e.g. `/give @s minecraft:leather_chestplate[arcanaworld:applied_infusions=["arcanaworld:last_stand"]]`. Confirm actual command parsing in the target build; this runbook command itself is not execution evidence. Do not add debug bypass to normal progression.

## Process restart, crash and save recovery

1. Save a snapshot of all test-world files. Trigger Last Stand and Phoenix, create an insurance receipt fixture through a controlled harness; record logical tick/ICDs/items/credits/receipt sequence. `/save-all flush`, stop, restart normally. Verify source deadlines and IDs, no consumption/debit replay.
2. On a **disposable copied world only**, repeat separate abrupt-server termination windows before prepared save, during replace, after replace and between mod-store and Vanilla playerdata saves. Use exact captured PID; never terminate all Java processes. Preserve all candidates/logs.
3. Test unreadable/truncated/future-schema/invalid-field NBT copies. Startup must fail closed with original+quarantine preserved; no silent defaults. Test disk-denial/full-disk using a controlled filesystem fixture; dirty state and error must remain visible.
4. Rehearse manual recovery according to Persistence and Recovery Spec. Compare inventory/ICD/receipt to detect lost/duplicated state. One-file atomic replacement or a helper-process halt cannot certify the complete Minecraft cross-file transaction.

### Automated disposable crash rehearsal

Run each scenario with a unique fresh RunId, using the repository script:

```powershell
./docs/remake/scripts/Invoke-RecoveryValidation.ps1 -Scenario prepared -RunId recovery_review
./docs/remake/scripts/Invoke-RecoveryValidation.ps1 -Scenario inventory_saved -RunId recovery_review
./docs/remake/scripts/Invoke-RecoveryValidation.ps1 -Scenario mod_saved -RunId recovery_review
./docs/remake/scripts/Invoke-RecoveryValidation.ps1 -Scenario committed -RunId recovery_review
```

The script confines worlds to `run-recovery-validation/<run>/<scenario>`, refuses existing worlds and verifies the checkpoint PID is the Minecraft dev-launch Java process before force termination. It never targets all Java processes. It restarts verification automatically and writes checkpoint/result/log/XML under `reaudit-evidence/acceptance/<run>/<scenario>`. Recovery validation is opt-in and absent from release. It uses embedded actors and a dev-only Vanilla player-save invoker; its receipt fixture is not insurance/reward gameplay.

The executed `acceptance_storage` run reproduced **two cross-file inconsistencies**, despite verification tasks successfully reporting the observations. A passing observation test is not a passing consistency requirement. Read PERSISTENCE_AND_RECOVERY_SPEC for the four outcomes. Prepared-file recovery includes quarantine and explicit backup restoration into an isolated probe. Hardware power-loss, real-client crash consumption and production reward transactions remain unverified. Full R2 remains PENDING until SAVE-XFILE is repaired and the matrix rerun.

## Official workload benchmark — BLOCKED by unavailable full content

Official budget from Architecture§7.2: total mod cost<=3.50ms/tick at20players+100actualmachines. Use a dedicated server with all measured machine state machines implemented; report machine IDs, counts, processing states, inventories/power, player positions/actions, active projectiles/zones and chunk loading. Include warm-up, sustained sample interval, profiler capture and mean/p50/p95/p99/max, server MSPT/TPS and GC. Fix hardware/JVM/scene/revision and repeat baseline/refined under the same conditions. Duration/percentile pass policy beyond the written spec must be stated as test protocol, not invented locked gameplay.

The current foundation counter covers only its END_SERVER_TICK section; damage/network/reload/save and future machines are not all included. It cannot certify the total budget. Client FPS/frame time, server particles, client particles and mesh submissions are separate channels. 100dummy blocks or loops are not100implementedmachines; do not close this gate with simulated work.
