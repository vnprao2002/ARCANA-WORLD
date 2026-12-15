# Persistence and recovery specification

Authoritative remake contract, subject to TC-05 and the evidence gates below. Stable save key: `arcanaworld_r2`; schema221. Java/domain renaming does not rename this identity.

## Read and write boundary

`PlayerPersistentState.loadStrict` reads compressed NBT with64MiB limit, validates outer data/schema/clock/player records, and refuses invalid existing state. It copies a failed file to a UUID-suffixed quarantine sibling and preserves the original in place. It never silently loads defaults or auto-restores a potentially stale backup. If a quarantine copy itself fails, the original load still fails closed with the copy error attached.

Save serializes a complete candidate, writes a unique sibling, forces file bytes to storage, preserves previous committed bytes as `.bak`, and uses atomic same-directory replacement. Unsupported atomic move/save I/O failure is visible and keeps dirty state. Do not replace this with truncate-in-place or clear dirty before success.

This is **one-file atomic replacement**, not a transaction over Vanilla playerdata, inventory, chunks and the mod store. Directory metadata durability and hardware power-loss behavior are not certified by `force(true)`. An abrupt crash before a successful save can lose unsaved ticks; do not promise zero-loss or exactly-once item consumption.

## Recovery procedure

Stop the affected test server. Copy the entire world outside the working copy. Preserve current/quarantine/backup bytes and SHA-256 plus log/revision. Determine which candidate is valid using the schema validator in a separate test directory; compare its logical clock, player UUIDs, source ICDs and transaction receipts. Owner chooses the recovery point; replace only while stopped and retain all originals. Never merge an older mod store with newer Vanilla inventory and call it a verified transaction. Restart on the same revision, verify no reset/duplicate debit/item, then record evidence.

Tests cover file replacement/backup, injected failure, quarantine preservation, real helper-process halt before replace, JSON/NBT roundtrips and Minecraft save-failure dirty flag. Helper-process crash is not a Minecraft-server crash test. Real two-client state, cross-file consume+ICD crash windows, power-loss/filesystem behavior and manual recovery rehearsal remain separate gates in the runtime runbook.
