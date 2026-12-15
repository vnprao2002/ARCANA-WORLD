# Persistence and recovery specification

Authoritative remake contract, subject to TC-05 and the evidence gates below. Stable save key: `arcanaworld_r2`; schema221. Java/domain renaming does not rename this identity.

## Read and write boundary

`PlayerPersistentState.loadStrict` reads compressed NBT with64MiB limit, validates outer data/schema/clock/player records, and refuses invalid existing state. It copies a failed file to a UUID-suffixed quarantine sibling and preserves the original in place. It never silently loads defaults or auto-restores a potentially stale backup. If a quarantine copy itself fails, the original load still fails closed with the copy error attached.

Save serializes a complete candidate, writes a unique sibling, forces file bytes to storage, preserves previous committed bytes as `.bak`, and uses atomic same-directory replacement. Unsupported atomic move/save I/O failure is visible and keeps dirty state. Do not replace this with truncate-in-place or clear dirty before success.

This is **one-file atomic replacement**, not a transaction over Vanilla playerdata, inventory, chunks and the mod store. Directory metadata durability and hardware power-loss behavior are not certified by `force(true)`. An abrupt crash before a successful save can lose unsaved ticks; do not promise zero-loss or exactly-once item consumption.

## Recovery procedure

### Coordinated journal protocol

Root cause is independently durable Vanilla playerdata and mod state, not save order. A narrow world-local journal is chosen over an external database or append-log service: one server thread already serializes these operations; two exact file images suffice for Phoenix. No new dependency, registry identity or state-schema change is required. Future adapters may supply other explicitly allowed file participants; those gameplay systems are not implemented here.

Each unique transaction UUID records owner/kind, relative participant paths, absent-or-exact before images and exact after images with SHA-256. PREPARED is forced and atomically published before any participant mutation. A separate forced COMMITTED decision is the commit point; after that recovery must roll forward. Targets are atomically replaced, then a forced APPLIED receipt permits normal gameplay to continue. APPLIED receipts never replay old snapshots over later inventory changes. PREPARED without a decision aborts only when all targets still match before images. COMMITTED replay accepts only before/after bytes and prevalidates every participant before changing any. Unknown bytes, corrupt journal, conflicting pending records or failed repair stop recovery with originals preserved/quarantined, never default or heuristic slot-based consumption.

Online operations run synchronously on the server thread; no other gameplay mutation may interleave between preparation and APPLIED. A storage failure fences normal player/mod saves and requests server shutdown, so a subsequent autosave cannot overwrite a pending journal with unrelated bytes. Recovery runs before remake state is loaded and before players join. Replaying writes after-images, never decrements an item or debits a receipt again. This is restart consistency under abrupt JVM termination on the tested filesystem, not a claim of hardware power-loss atomicity, directory-metadata durability or transactions over chunks/entities. Completed receipt retention and operational compaction must remain explicit; no background writer is introduced.

| Durable state at interruption | Permitted recovery | Invariant |
|---|---|---|
| No published record / only uncommitted prepared temporary file | Load previous home files; preserve orphan for inspection | No participant has been written by this transaction |
| PREPARED | Abort only if every participant exactly matches its before image | No successful rescue consumption/ICD is claimed |
| COMMITTED, zero/one/two target replacements | Validate all files first, then install each after image and publish APPLIED | Exactly one consumed charm and original900s/200tick deadlines in one defined result |
| Crash during replay | Repeat the same before/after validation and roll forward | No slot decrement, receipt reapplication or second debit occurs during replay |
| APPLIED / ABORTED | Validate journal integrity; never replay old images | Later unrelated inventory changes remain intact |
| Unknown bytes, bad checksum/version/identity, unsafe path or overlapping unresolved participants | Stop recovery; preserve originals and quarantine journal copy where possible | No heuristic merge, default state or automatic stale backup restoration |

Current participants are deliberately restricted to `playerdata/<owner UUID>.dat` and `data/arcanaworld_r2.dat`; relative paths and symlink ancestors are checked. Journal version1 is independent of persistent schema221. Each image is bounded64MiB and checksummed; the journal record is checksummed as well. APPLIED receipts retain UUID/owner/kind/target hashes without after-image replay. Recovery ignores `.bak`/prepared temporary files as authorities; it does not auto-promote them. Journal/backup retention is local evidence that must be managed explicitly, not silently deleted on startup.

`TransactionJournal.execute` creates a unique operation UUID. Business intent deduplication belongs to the caller (Phoenix eligibility/ICD, existing receipt sequence, later validated network intents); journal replay idempotency is not a promise that two distinct business requests are the same transaction. Future crafting/machine/trade/quest/insurance/infusion adapters must supply approved ownership, intent/receipt rules and participant boundaries. This implementation does not transact chunk inventories, distributed servers or unimplemented gameplay systems.

Exact before/after matching is intentionally conservative: offline edits or unrelated writes while a transaction is pending cause fail-closed recovery, not an inventory overwrite. Ordinary gameplay is released only after APPLIED. The protocol cannot invent missing journals for inconsistent test worlds created by8ac4f3c; preserve those negative fixtures and use fresh worlds for acceptance. Validated mod NBT loading remains strict; full Vanilla playerdata corruption/recovery semantics outside the transaction boundary are not certified by this protocol.

### Current validation and limits

Frozen runtime `c45ff70a5a8692e18243d5c4fc6665211d145524`:23/23 scenario requirements pass on disposable worlds, including all four original windows, before/after journal decisions, each participant replacement, interruption during replay, repeated replay, corrupt journal and participant save failure. Every scenario records source SHA-256, artifact hashes, checkpoint/PID, expected/actual and logs; `reaudit-evidence/transactions/crash-matrix.csv` also reads actual ICD/grace deadlines from mod NBT and checks actual participant order. Both inventory-first and mod-first were exercised. Multiple valid nonstackable charms and a moved source slot retain unrelated diamonds.

Two additional Minecraft startup probes reject an externally modified pending inventory and an actual readonly-file replacement failure while preserving all original bytes. After removing the filesystem restriction, recovery completes without another consumption.22/22 GameTests in each of two final boots cover independent players, consecutive receipt-storage transactions and no duplicate debit;220/220unit tests/44suites pass. Receipt fixtures remain storage tests, not implemented insurance/reward gameplay. Source and executable evidence, raw JFR and per-process latency distributions are under `reaudit-evidence/transactions/`.

**Phoenix SAVE-XFILE: RUNTIME_VALIDATED within this tested scope. Full R2: PENDING.** NTFS atomic file replacement plus forced bytes and recoverable coordination are tested against JVM termination, not hardware power loss or guaranteed directory-entry persistence. Physical full-drive/power-failure testing was not performed; injected write failure, real filesystem rejection and fail-closed retry were exercised. Completed receipts/backups require explicit retention management; no silent cleanup or promotion of stale backups occurs.

Synchronous durability is a deliberate bounded Phoenix implementation, not a throughput claim for future crafting/machines. Final profile boot1 measures7transactions: mean43.855ms, p95/p99/max63.144ms; journal21writes mean9.713ms/max17.922ms. These callbacks run outside the measured foundation ENDtick section and can stall the server thread. The official<=3.50ms/tick20-player/100-machine workload remains unaccepted; later frequent transaction adapters need throughput/backpressure/partitioning review before reuse at scale. Do not reinterpret the low ENDtick mean as total mod cost.

Stop the affected test server. Copy the entire world outside the working copy. Preserve current/quarantine/backup bytes and SHA-256 plus log/revision. Determine which candidate is valid using the schema validator in a separate test directory; compare its logical clock, player UUIDs, source ICDs and transaction receipts. Owner chooses the recovery point; replace only while stopped and retain all originals. Never merge an older mod store with newer Vanilla inventory and call it a verified transaction. Restart on the same revision, verify no reset/duplicate debit/item, then record evidence.

Tests cover file replacement/backup, injected failure, quarantine preservation, real helper-process halt before replace, JSON/NBT roundtrips and Minecraft save-failure dirty flag. The helper-process crash evidence at895e446 was limited; the subsequent actual Minecraft JVM crash observations are below. Real two-client state and hardware power-loss/filesystem behavior remain separate unverified gates.

## Historical abrupt Minecraft-server crash windows before the journal

Current evidence: `reaudit-evidence/acceptance/acceptance_storage/`. A dev-only recovery mod saves actual Vanilla player NBT and the mod NBT on disposable worlds. An external controller force-terminates the exact Minecraft JVM at a recorded checkpoint and starts another process to inspect recovery. Actors are embedded GameTest players; this does not certify real-client transport. Credits/death receipt are a storage fixture, not implemented insurance/reward gameplay.

| Checkpoint | Recovered Phoenix charms / ICD | Credits | Result |
|---|---|---|---|
| Prepared mod temporary file, before replace | 1 / absent | 750 | Previous committed state retained; one orphan prepared file; backup readable |
| Vanilla inventory saved, mod state not saved | 0 / absent | 750 | **FAIL_OBSERVED:** consumed charm with old cooldown/receipt state |
| Mod state saved, Vanilla inventory not saved | 1 / active | 250 | **FAIL_OBSERVED:** consumed charm restored with new cooldown/receipt state |
| Both files saved | 0 / active | 250 | Consistent at this checkpoint; receipt replay did not debit twice |

Prepared-case verification also preserves a corrupt original in quarantine and explicitly restores a backup into an isolated probe, then validates it. This is a controlled rehearsal, not automatic repair of the live save. Existing bad-run artifacts are retained separately and excluded from successful scenario counts.

Provenance limit: these crash observations were collected before the final passive configuration extraction, without per-crash whole-tree source hashes. Final source hashes belong to the later build/two passive GameTest boots; they do not certify that every earlier crash JVM ran the final complete tree. The observed inconsistencies remain actionable failures; the repaired protocol must be tested again on a frozen revision.

This historical SAVE-XFILE failure is superseded by the coordinated protocol and current validation above; the original artifacts remain negative evidence. Actual two-client Phoenix consumption/reconnect still belongs to the open multiplayer gate. R7/R8 may extend transactions to machines/rewards but must validate their own participants and cannot infer acceptance from Phoenix.
