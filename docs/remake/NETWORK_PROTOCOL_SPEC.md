# Network protocol specification

Remake protocol1; namespace/save/network IDs remain unchanged by naming refactor. `network/RuntimeMessage` bounds2048characters before JSON processing; C2S accepts flat intents, no client entity-target list. The server thread owns state changes and rate limiting. No legacy payload fallback.

Hello carries process session UUID, snapshot revision, dimension, logical tick and a fresh per-connection lease UUID. Client ACK must match protocol/session/lease/revision/dimension. A reload, dimension transition or reconnect issues a new lease and invalidates readiness. Other intents must carry current session/lease/revision; the server validates the actual current dimension. Missing/invalid contract disconnects; timeout200ticks. Reload does not change the process session identity.

Server sends68 public skill identities in bounded chunks; no execution authority is granted by the catalog. Owner mana/state deltas and same-dimension events follow readiness. Client disconnect/hello clears old catalog/event window/state before receiving current snapshot. Persistent active-effect join snapshots and renderer shape/attachment metadata still depend on actual R4 effects; no synthetic gameplay is introduced to fake a transport test.

Cast ID=(processSession,counter); skillId selects definition; eventId deduplicates exact events; sequence orders per-cast lifecycle. Reordered unique one-shot impacts are not discarded solely because their sequence is older than transform updates. Terminal tombstones prevent late START revival; TTL and maximum entries bound memory.

Unit-level lease/session/order tests are not real-client acceptance. Dedicated server+two actual Minecraft clients must exercise ACK/reload/reconnect/dimension/invalid old lease and observe logs/state. See Runtime Validation Runbook. The current bounded metadata wire does not yet satisfy full geometry/persistent-effect production acceptance.
