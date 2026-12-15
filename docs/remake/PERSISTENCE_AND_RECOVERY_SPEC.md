# Persistence and recovery specification

Authoritative remake contract, subject to TC-05 and the evidence gates below. Stable save key: `arcanaworld_r2`; schema221. Java/domain renaming does not rename this identity.

## Read and write boundary

`PlayerPersistentState.loadStrict` reads compressed NBT with64MiB limit, validates outer data/schema/clock/player records, and refuses invalid existing state. It copies a failed file to a UUID-suffixed quarantine sibling and preserves the original in place. It never silently loads defaults or auto-restores a potentially stale backup. If a quarantine copy itself fails, the original load still fails closed with the copy error attached.

Save serializes a complete candidate, writes a unique sibling, forces file bytes to storage, preserves previous committed bytes as `.bak`, and uses atomic same-directory replacement. Unsupported atomic move/save I/O failure is visible and keeps dirty state. Do not replace this with truncate-in-place or clear dirty before success.

This is **one-file atomic replacement**, not a transaction over Vanilla playerdata, inventory, chunks and the mod store. Directory metadata durability and hardware power-loss behavior are not certified by `force(true)`. An abrupt crash before a successful save can lose unsaved ticks; do not promise zero-loss or exactly-once item consumption.

## Recovery procedure

### Coordinated journal design (implementation under validation)

Root cause is independently durable Vanilla playerdata and mod state, not save order. A narrow world-local journal is chosen over an external database or append-log service: one server thread already serializes these operations; two exact file images suffice for Phoenix. No new dependency, registry identity or state-schema change is required. Future adapters may supply other explicitly allowed file participants; those gameplay systems are not implemented here.

Each unique transaction UUID records owner/kind, relative participant paths, absent-or-exact before images and exact after images with SHA-256. PREPARED is forced and atomically published before any participant mutation. A separate forced COMMITTED decision is the commit point; after that recovery must roll forward. Targets are atomically replaced, then a forced APPLIED receipt permits normal gameplay to continue. APPLIED receipts never replay old snapshots over later inventory changes. PREPARED without a decision aborts only when all targets still match before images. COMMITTED replay accepts only before/after bytes and prevalidates every participant before changing any. Unknown bytes, corrupt journal, conflicting pending records or failed repair stop recovery with originals preserved/quarantined, never default or heuristic slot-based consumption.

Online operations run synchronously on the server thread; no other gameplay mutation may interleave between preparation and APPLIED. A storage failure fences normal player/mod saves and requests server shutdown, so a subsequent autosave cannot overwrite a pending journal with unrelated bytes. Recovery runs before remake state is loaded and before players join. Replaying writes after-images, never decrements an item or debits a receipt again. This is restart consistency under abrupt JVM termination on the tested filesystem, not a claim of hardware power-loss atomicity, directory-metadata durability or transactions over chunks/entities. Completed receipt retention and operational compaction must remain explicit; no background writer is introduced.

Stop the affected test server. Copy the entire world outside the working copy. Preserve current/quarantine/backup bytes and SHA-256 plus log/revision. Determine which candidate is valid using the schema validator in a separate test directory; compare its logical clock, player UUIDs, source ICDs and transaction receipts. Owner chooses the recovery point; replace only while stopped and retain all originals. Never merge an older mod store with newer Vanilla inventory and call it a verified transaction. Restart on the same revision, verify no reset/duplicate debit/item, then record evidence.

Tests cover file replacement/backup, injected failure, quarantine preservation, real helper-process halt before replace, JSON/NBT roundtrips and Minecraft save-failure dirty flag. The helper-process crash evidence at895e446 was limited; the subsequent actual Minecraft JVM crash observations are below. Real two-client state and hardware power-loss/filesystem behavior remain separate unverified gates.

## Observed abrupt Minecraft-server crash windows

Current evidence: `reaudit-evidence/acceptance/acceptance_storage/`. A dev-only recovery mod saves actual Vanilla player NBT and the mod NBT on disposable worlds. An external controller force-terminates the exact Minecraft JVM at a recorded checkpoint and starts another process to inspect recovery. Actors are embedded GameTest players; this does not certify real-client transport. Credits/death receipt are a storage fixture, not implemented insurance/reward gameplay.

| Checkpoint | Recovered Phoenix charms / ICD | Credits | Result |
|---|---|---|---|
| Prepared mod temporary file, before replace | 1 / absent | 750 | Previous committed state retained; one orphan prepared file; backup readable |
| Vanilla inventory saved, mod state not saved | 0 / absent | 750 | **FAIL_OBSERVED:** consumed charm with old cooldown/receipt state |
| Mod state saved, Vanilla inventory not saved | 1 / active | 250 | **FAIL_OBSERVED:** consumed charm restored with new cooldown/receipt state |
| Both files saved | 0 / active | 250 | Consistent at this checkpoint; receipt replay did not debit twice |

Prepared-case verification also preserves a corrupt original in quarantine and explicitly restores a backup into an isolated probe, then validates it. This is a controlled rehearsal, not automatic repair of the live save. Existing bad-run artifacts are retained separately and excluded from successful scenario counts.

Provenance limit: these crash observations were collected before the final passive configuration extraction, without per-crash whole-tree source hashes. Final source hashes belong to the later build/two passive GameTest boots; they do not certify that every earlier crash JVM ran the final complete tree. The observed inconsistencies remain actionable failures; the repaired protocol must be tested again on a frozen revision.

**SAVE-XFILE remains an R2 blocker.** Before closing it, implement and review a durable coordination/recovery protocol covering inventory changes, cooldown commits and receipt identity. It must define transaction preparation/commit, interruption at each write, replay/idempotency and ambiguous-state handling. A second independent atomic file or a reordered save alone cannot solve both observed windows. Keep strict failure/quarantine; do not silently choose newer/older candidates or overwrite ambiguity with defaults. Re-run all four checkpoints plus real-client consumption after the fix. R7/R8 may extend transactions to machines/rewards; they cannot retroactively certify the failed Phoenix foundation boundary.
