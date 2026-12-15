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

GameTest uses `run-runtime-gametest`, report `reports/runtime-gametest-results.xml`. It includes embedded players and is **not multiplayer acceptance**. Release JAR must not contain RuntimeGameTest/CrashProbe/validation test mod. Source hashes and protected-baseline comparison belong to the same final source revision.

## Dedicated server and two actual clients — BLOCKED here

Environment check observed16GiB total RAM with about2.5GiB available before test JVMs, no two Minecraft client processes, and no configured normal validation-server EULA. No account credentials were inspected and no EULA was accepted automatically. The normal dedicated two-client scene has not been executed.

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
| MP-RESCUE |Typed Last Stand armor, Phoenix in inventory/main/offhand; A takes controlled ordinary and fatal damage whileB observes |Threshold crossing only; correct shield absorption/expiry/ICD; Light→Phoenix→Totem→Death; downstream unconsumed; two-sided logs/video |
| MP-SKILL |Observe actual R4 handler effect onB after handlers exist |**DEPENDENCY_BLOCKED:** no current production handler; never inject a cosmetic impact and call gameplay passed |

Typed armor setup may be given by an operator in a **test world**, e.g. `/give @s minecraft:leather_chestplate[arcanaworld:applied_infusions=["arcanaworld:last_stand"]]`. Confirm actual command parsing in the target build; this runbook command itself is not execution evidence. Do not add debug bypass to normal progression.

## Process restart, crash and save recovery

1. Save a snapshot of all test-world files. Trigger Last Stand and Phoenix, create an insurance receipt fixture through a controlled harness; record logical tick/ICDs/items/credits/receipt sequence. `/save-all flush`, stop, restart normally. Verify source deadlines and IDs, no consumption/debit replay.
2. On a **disposable copied world only**, repeat separate abrupt-server termination windows before prepared save, during replace, after replace and between mod-store and Vanilla playerdata saves. Use exact captured PID; never terminate all Java processes. Preserve all candidates/logs.
3. Test unreadable/truncated/future-schema/invalid-field NBT copies. Startup must fail closed with original+quarantine preserved; no silent defaults. Test disk-denial/full-disk using a controlled filesystem fixture; dirty state and error must remain visible.
4. Rehearse manual recovery according to Persistence and Recovery Spec. Compare inventory/ICD/receipt to detect lost/duplicated state. One-file atomic replacement or a helper-process halt cannot certify the complete Minecraft cross-file transaction.

Existing GameTests test real NBT decoding/quarantine/save failure, not the entire above crash matrix. All unexecuted rows stay NOT_RUN/BLOCKED.

## Official workload benchmark — BLOCKED by unavailable full content

Official budget from Architecture§7.2: total mod cost<=3.50ms/tick at20players+100actualmachines. Use a dedicated server with all measured machine state machines implemented; report machine IDs, counts, processing states, inventories/power, player positions/actions, active projectiles/zones and chunk loading. Include warm-up, sustained sample interval, profiler capture and mean/p50/p95/p99/max, server MSPT/TPS and GC. Fix hardware/JVM/scene/revision and repeat baseline/refined under the same conditions. Duration/percentile pass policy beyond the written spec must be stated as test protocol, not invented locked gameplay.

The current foundation counter covers only its END_SERVER_TICK section; damage/network/reload/save and future machines are not all included. It cannot certify the total budget. Client FPS/frame time, server particles, client particles and mesh submissions are separate channels. 100dummy blocks or loops are not100implementedmachines; do not close this gate with simulated work.
