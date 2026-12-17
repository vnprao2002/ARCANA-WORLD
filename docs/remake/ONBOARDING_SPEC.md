# Registration and training contract

> Current scoped precedence (2026-12-17): OAD-AWAKENING-01 supersedes older Fire-only **production default** language below. Canonical random awakening awaits the missing school-selection decision; no automatic Fire/Spark grant to other schools, reroll or reset is approved. Prior loan/training/reward contracts and explicitly isolated Fire regression fixtures remain traceable. This note changes no implementation or gameplay parameter.

Authority: Owner decisions OAD-ONBOARDING-01, the canonical catalogs and the art gate OAD-ART-01. This contract describes the bounded first-playable access path; it does not replace final awakening, forging, worldgen, quests or progression. R3 and Full R2 acceptance remain PENDING.

## Content and ordinary entrypoints

Use official `arcanaworld:arcana_npc` in role `registration_official`, `arcana_spear`, `caustic_spider`, `raw_verdant`, `caustic_mushroom_extract`, Fire and `fire_spark_slash`. String is genuine canonical Vanilla loot, not a placeholder. All other player-facing content uses original ARCANA geometry/textures/UI. Registration is normal entity interaction and server-validated GUI intents; no debug grant is the gameplay loop.

The registrar appears on existing safe ground near spawn after a ready player connects. Its stable world-derived UUID prevents ordinary restart/reload duplication. Do not construct terrain, spawn an unsolicited attacker or change collision for appearance. The registrar's own model, coat, badge, texture and UI remain subject to art review.

Fire-only onboarding is a content limit, not a single-school architecture. Unknown Awakening/Cost/Burden choices remain TBD. Multi-school/resonance stay disabled; Fire has no stance binding; Hold G retains its approved meaning. The permanent Spark Slash handler uses the canonical catalog: 14 mana, four-tick windup, 24-tick cooldown, 8 Fire HP, oriented 1.5x1.5x4 volume and at most three targets. Hit, mana and cooldown decisions stay server-owned. Art never adds cast delay or creates hitboxes.

## State and loan

`NEW → READY → ACTIVE → COMPLETED`; ACTIVE may fail to FAILED and be retried with the same loan. READY/ACTIVE/FAILED may cancel to terminal CANCELLED. Completion and cancellation never reset through death, dimension change, reconnect or restart. At most one active encounter belongs to a player.

Registration issues exactly one official Arcana Spear with a typed owner/loan/purpose component. It has no real-time expiry, belongs to the registered borrower and is usable only during this tutorial. It cannot transfer, drop, enter a container, sell, trade, craft, salvage, enchant, infuse or upgrade. Restrictions are enforced server-side; GUI-only prevention is insufficient. Borrowed wear is suppressed; ordinary legally owned spears retain canonical durability and all normal behavior. Add a localized borrowed-equipment tooltip.

Death/reconnect/restart retain the same loan identity, never another issue. Completion/cancellation revoke only the exact matching loan, preserving ordinary spears and unrelated inventory. An absent or duplicated expected loan is an integrity error, not permission to grant a replacement. Inventory/ledger recovery must fail closed and preserve originals when ambiguous.

## Encounter and reward

The player explicitly starts a real Caustic Spider. Preserve canonical health, resistance, movement, leap, acid, target and attack contracts. The tutorial tag scopes ownership, lifecycle and reward eligibility; it is not a weakened alternate monster ID. Natural spiders and their eventual spawning remain separate roadmap dependencies.

Failure awards no loot, EXP or progression. Outsiders cannot farm the training spider. Failure, cancellation, completion, death, leaving, dimension transition and reload clean up the active encounter. A stale entity/death event must never fail or reward a newer encounter.

First victory completes training regardless of drop rolls or EXP eligibility. Roll independently: one Raw Verdant at 50%, one Caustic Mushroom Extract at 35%; one String at 100%. A unique persistent receipt records the result once. Completed training cannot restart to farm another receipt.

The receipt holds **25 total** Poison/Plant EXP, not 25 each. One awakened eligible school receives the full amount; if both are awakened, the player chooses exactly one. With neither, hold the receipt indefinitely. Never credit Fire, auto-awaken a school or add a timeout. Fire-only R3 stores this EXP pending; it does not implement future Poison/Plant progression to consume it.

## Durability boundary

Loan issue, revocation/completion and item delivery use the existing durable journal over Vanilla playerdata and mod state. PREPARED stores checksummed before/after images; COMMITTED is the durable decision; APPLIED follows participant writes. Recovery before commit may abort only when before-images match; committed recovery replays the after-images idempotently. No asynchronous durability shortcut is introduced.

This is not a world-wide atomic transaction. Entity/chunk saves are not participants; training entities reconcile against the owner ledger/encounter identity. Preserve unrelated inventory changes and fence ambiguous recovery. The original Phoenix crash matrix does **not** certify these new loan/reward adapters. Frozen-revision abrupt-crash, save-failure, repeated-replay and cross-file tests for each adapter remain required before full acceptance.

## Evidence and outstanding gates

One real development client plus an integrated server completed registration, three accepted Spark Slash releases, victory, loot delivery, pending25 EXP and restart with the same NPC UUID/no loan/no repeated String. Evidence: `gui-evidence/playable_normal_entrypoints/`. Input was automated through normal GUI/network/keyboard callbacks; it does not prove a human physical-keyboard session, dedicated TCP transport, two-client privacy or official authentication. Earlier failed combat and intermittent handshake-timeout attempts remain recorded.

The current unit/GameTest evidence is separately reported in ASSET_QUALITY_REVIEW.md and the runtime logs. GameTest embedded players are fixtures, not two real clients. Final art, localized layouts, motion/transforms, resource reload, loan/reward crash consistency and the intermittent handshake investigation remain open. Dedicated multiplayer stays Owner-deferred while EULA is false. Full-load performance awaits its real content dependencies.


## Next durability verification scope

The bounded hybrid VFX pass is recorded in ASSET_QUALITY_REVIEW.md; return to the following P0 adapters before full first-playable acceptance. The existing Phoenix crash controller is Phoenix-specific and must not be cited as proof for them. Freeze/hash source and artifact before each crash matrix; use fresh disposable worlds only. These checks are PLANNED, not executed by the VFX run.

| Adapter | Required before/after invariants | Required crash/recovery probes |
| --- | --- | --- |
| tutorial_loan_issue | Unregistered/no loan before commit; registered/exactly one typed owned loan after commit; normal owned spear and unrelated slots unchanged | Every journal/participant durable boundary; crash during recovery; repeated replay; full inventory; save failure |
| encounter completion / cancellation revocation | Revoke only matching loan; committed completion keeps one unique receipt and its original rolls/pending25 EXP; cancellation never creates rewards | Before/after commit and each participant write; stale encounter death; restart/chunk-entity reconciliation; duplicate completion |
| tutorial_loot_delivery | Before: undelivered receipt/no new items; after: delivered receipt and exactly its recorded item quantities; no duplicate EXP or String | Inventory-first/mod-state-first interruption; recovery interruption; repeated replay; unrelated slot changes; no capacity; corrupt journal/fenced saves |
| death / respawn handover | Exactly the same loan identity in the authoritative replacement player; no loss, duplicate issue or ordinary-spear revocation | Termination around player replacement/save; reconnect/dimension/reload and repeated death; verify persisted inventory against ledger |

Keep ambiguous state fail-closed and preserve original files. Entity/chunk files are outside the inventory/ledger transaction; record that limit explicitly. Dedicated multiplayer remains Owner-deferred while EULA is false.
