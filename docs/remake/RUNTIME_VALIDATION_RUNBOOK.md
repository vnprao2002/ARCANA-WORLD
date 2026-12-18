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

### Local development clients without Premium accounts

Owner has requested Fabric development clients rather than paid-account prerequisites. `runValidationClientA` and `runValidationClientB` use actual rendered Minecraft clients, separate `run-runtime-client/a` and `/b`, distinct offline identities ArcanaTestA/B, and1GiB maximum heap each. Their verified1.21.1 `--quickPlayMultiplayer` argument connects to127.0.0.1:25565. The normal development server is configured locally with `server-ip=127.0.0.1`, `online-mode=false`, maximum2players,1.5GiB heap, view6/simulation4 and a fresh `transaction_validation` world. Never expose this unauthenticated test server to a public network. These identities do not validate Microsoft/Mojang account authentication.

Fabric documents the development launch route in [Launching the Game](https://docs.fabricmc.net/develop/getting-started/launching-the-game) and configuration in [Loom Options](https://docs.fabricmc.net/develop/loom/options). Current online docs also describe newer property-based APIs; this project retains its tested Loom1.7.4 DSL and Minecraft1.21.1. The custom configurations and probe JAR compile, but two rendered client processes have not been launched or accepted here.

Owner must personally handle `run-runtime-server/eula.txt`; the launcher refuses `eula=false`. No EULA agreement is implied by this request. After that, use:

```powershell
./gradlew.bat remapProtocolProbeJar --offline --no-daemon
./docs/remake/scripts/Prepare-DevelopmentMultiplayer.ps1
./docs/remake/scripts/Start-DevelopmentMultiplayer.ps1
```

The launcher checks6GiB available RAM as an operational guard for three Minecraft JVMs plus bounded Gradle overhead, starts the dedicated server, waits for its listening socket, then launches clients sequentially until each produces real owner-local S2C traffic. A socket/log alone is not scenario acceptance. Stop via the dedicated server console, disconnect/close each client normally, and retain all three logs; do not kill unrelated Java processes.

Current Owner response explicitly leaves EULA unresolved and multiplayer BLOCKED. No Premium purchase is required for this development route. Preparation does not accept EULA, launch clients, or certify gameplay/transport. Official account authentication stays a separate NOT_VALIDATED channel.

The optional client-only `arcanaworld_protocol_probe` test mod is separate from the release JAR (`build/libs/*-protocol-probe.jar`); development launches enable it with `-Parcanaworld_protocol_probe=true`. `/awprobe state` prints received owner-state and catalog count; `/awprobe remember` retains the current contract; after `/reload`, dimension change or reconnect, `/awprobe stale` replays that old contract and should be rejected. `/awprobe reject` sends a bounded real cast request to slot0; an empty/unmapped slot must reject without spend. No accepted production skill is implied. Received packets are logged locally with `[OWNER-LOCAL-S2C]`; compare A/B captures for privacy and redact lease/session identifiers before sharing publicly. Event-order/cooldown scenarios still need matching server state evidence and future accepted handlers; do not invent an impact event to close them.

For Phoenix, operator gives A several charms (they are nonstackable), records slots and unrelated item counts, then applies fatal generic damage. Verify exactly one consumed and30%HP, reconnect/save/restart without resetting the900s source deadline or200tick grace. Repeat with B observing and with A/B independent. Test Light/Totem ordering separately where the approved state fixture exists. This is gameplay plus real transport under offline development identities, not official account validation. If EULA, RAM, assets/native libraries or a rendered client fail, retain BLOCKED_ENVIRONMENT with actual logs. Full R2 remains PENDING; later R3 readiness must be reviewed explicitly with preserved environmental/dependency gates, never inferred from these commands.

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

The historical `acceptance_storage` run reproduced **two cross-file inconsistencies**, despite observation tests returning successfully. Those negative artifacts remain unchanged. Frozen c45ff70 subsequently passes23/23 actual requirement scenarios plus2runtime negative probes; current evidence is `reaudit-evidence/transactions/`. Read PERSISTENCE_AND_RECOVERY_SPEC for the protocol and precise limits. Hardware power-loss, real-client crash consumption and production reward transactions remain unverified. Full R2 remains PENDING.

The current controller requires source/build committed before every fresh run and stores revision/source hashes, artifact hashes, exact PID/checkpoint and expected/actual. Scenario names also accept the boundary names enumerated in `summarize_transaction_validation.py`; use a new RunId for a new matrix. Recovery-prefixed cases crash a second time during startup replay. `corrupt_journal` requires a rejected startup and preserved originals, not exit0. `save_failure` injects a participant write failure and verifies save fences/restart. The runner's negative-exit bookkeeping was corrected after the frozen run; the recorded c45ff70 matrix includes the separately executed final save-failure case, without changing runtime source.

Additional probes are reproducible with `Invoke-RecoveryFaultProbe.ps1 -Scenario ambiguous_inventory` or `readonly_inventory` after the source `journal_frozen/after_commit` fixture exists and is stopped. They copy only disposable test worlds, never an important world. The readonly probe must produce an actual filesystem error, preserve every original hash, then complete recovery after the restriction is removed. An injection that does not trigger the expected error is not PASS.

For profiling, `LatencyMetrics` retains at most4096samples/channel; counts and per-process mean/p95/p99/max are captured in `profile/latency-channels.csv`. Raw `profile/server.jfr` and `analysis.json` distinguish GC/native samples from exact timers. Regenerate derived JSON with `analyze_transaction_profile.py`; the large intermediate `jfr-events.json` is intentionally ignored. Timers include rare synchronous commit costs outside ENDtick. The old164.702ms spike has no old JFR and remains causally undetermined; smaller new-run maxima are not a controlled baseline/refined A/B claim. Full workload and client/render/network channels remain separately unaccepted.

## Official workload benchmark — BLOCKED by unavailable full content

Official budget from Architecture§7.2: total mod cost<=3.50ms/tick at20players+100actualmachines. Use a dedicated server with all measured machine state machines implemented; report machine IDs, counts, processing states, inventories/power, player positions/actions, active projectiles/zones and chunk loading. Include warm-up, sustained sample interval, profiler capture and mean/p50/p95/p99/max, server MSPT/TPS and GC. Fix hardware/JVM/scene/revision and repeat baseline/refined under the same conditions. Duration/percentile pass policy beyond the written spec must be stated as test protocol, not invented locked gameplay.

The current foundation counter covers only its END_SERVER_TICK section; damage/network/reload/save and future machines are not all included. It cannot certify the total budget. Client FPS/frame time, server particles, client particles and mesh submissions are separate channels. 100dummy blocks or loops are not100implementedmachines; do not close this gate with simulated work.
