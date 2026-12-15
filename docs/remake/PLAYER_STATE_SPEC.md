# Player state specification

Current remake authority: Technical Contract TC-05, OAD-R2-02. Writer: `player/PlayerStateStore`; persistence adapter: `player/PlayerPersistentState`. A view copies collections; a serializer does not become another writer. Existing legacy state is not initialized in the remake profile.

State groups: Core/Elemental/Mastery progression, awakened/active school, loadout, mana/reservations, skill/source cooldowns, stance/charge, capsule window, combat timer, credits/death receipt, Last Stand shield/deadline. Runtime reservations/casts are never resumed after a process restart. Service boundaries for future professions/arena/beasts are not claimed implemented.

Schema221, protocol1 and content-definition version are independent. Persist logical clock with deadlines; `/time set` and dimension time do not change cooldowns; server offline time does not advance them. Disconnect/dimension/school switch clears appropriate transient cast state. Normal death resets normal-skill cooldowns and transient stance/charge/capsule window as specified, preserves rescue and Last Stand ICDs, clears shield and restores50%base mana.

Last Stand uses `infusion:last_stand` ICD, shield amount and expiry in player state, not on an item. Unequip cannot reset ICD; an existing shield is retained until consumed/expired. Optional Last Stand fields default0 when loading schema221 created before OAD-R2-02; fields present must be finite/nonnegative. This narrow additive compatibility does not permit old-world/schema220 migration.

Ordinary-death core receipt stores monotonic sequence, cost and insured result; duplicate last receipt replays without a second debit. Actual economy/death-penalty/UI integration and a transaction spanning Vanilla inventory are not complete. Do not label the HashMap receipt exactly-once crash-safe across independent files.
