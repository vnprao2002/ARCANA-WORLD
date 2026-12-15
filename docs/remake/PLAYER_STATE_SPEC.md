# Player state specification

Current remake authority: Technical Contract TC-05, OAD-R2-02. Writer: `player/PlayerStateStore`; persistence adapter: `player/PlayerPersistentState`. A view copies collections; a serializer does not become another writer. Existing legacy state is not initialized in the remake profile.

State groups: Core/Elemental/Mastery progression, awakened/active school, loadout, mana/reservations, skill/source cooldowns, stance/charge, capsule window, combat timer, credits/death receipt, Last Stand shield/deadline. Runtime reservations/casts are never resumed after a process restart. Service boundaries for future professions/arena/beasts are not claimed implemented.

Schema221, protocol1 and content-definition version are independent. Persist logical clock with deadlines; `/time set` and dimension time do not change cooldowns; server offline time does not advance them. Disconnect/dimension/school switch clears appropriate transient cast state. Normal death resets normal-skill cooldowns and transient stance/charge/capsule window as specified, preserves rescue and Last Stand ICDs, clears shield and restores50%base mana.

Last Stand uses `infusion:last_stand` ICD, shield amount and expiry in player state, not on an item. Unequip cannot reset ICD; an existing shield is retained until consumed/expired. Optional Last Stand fields default0 when loading schema221 created before OAD-R2-02; fields present must be finite/nonnegative. This narrow additive compatibility does not permit old-world/schema220 migration.

Ordinary-death core receipt stores monotonic sequence, cost and insured result; duplicate last receipt replays without a second debit. Actual economy/death-penalty/UI integration and a transaction spanning Vanilla inventory are not complete. Do not label the HashMap receipt exactly-once crash-safe across independent files.

## Representative passive runtime

`magic/PassiveService` owns activation, suspension, resumption, reset and tick cleanup. It uses the single PlayerStateStore writer, not the legacy passive handler. Only four representative effects are implemented: Fire A, Gravity B, Ice C and Lightning D. Light remains the existing rescue adapter. This is not acceptance of all seventeen passives.

Built-in `passive_effects.json` is parsed and range-checked by `PassiveParameters` at startup. It contains the canonical starting values: Fire 1 HP/s for 40 ticks, Gravity Anchor speed -5%/knockback multiplier 0.70 and Orbit speed +8% with 140-tick stance cooldown, Ice melee reaction slow 10% for 30 ticks with 160-tick ICD, Lightning +20/+35 charge, capacity100, discharge4HP/up to3hostiles/4m/280-tick ICD and out-of-combat decay5/s after100ticks. These definitions are not live-retuned by datapack reload.

Accepted cast ownership and successful actual entity damage precede Fire/Lightning effects. Lightning charge is credited once per accepted cast, including across reload while released children remain owned; neutral targets, invulnerable targets and unowned casts do not generate charge. Ice reacts to direct melee damage, not indirect magic. Gravity modifies actual movement and knockback attributes. Transient burn/chill timers belong to this service and are removed on source cleanup; persistent deadlines are player state.

Join resumes persisted stance/charge; disconnect, dimension transition, reload and server stop remove transient effects without resetting source ICDs. Activation/school switch selects one passive and resets transient stance/charge; actual death resets stance/charge and preserves passive ICDs. Process restart restores stored fields, not ongoing casts or target debuffs. The current tests use embedded Minecraft actors and a test-only lease ACK; they do not prove real network reconnect or two-client ordering. Full content must still implement documented progression utility, boss diminishing CC, elemental interactions and presentation per ID before acceptance.
