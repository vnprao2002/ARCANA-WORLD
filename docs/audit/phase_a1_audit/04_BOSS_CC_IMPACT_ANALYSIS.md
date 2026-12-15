# 04 — BOSS CC IMPACT ANALYSIS (`DECISION B — BLOCKED`)

**Status:** `BLOCKED — OWNER DECISION PENDING` *(Zero combat code, constants, or tests modified)*

---

## 1. Competing SSOT Definitions

| Source | Diminishing CC Sequence | Immunity Trigger & Duration |
| :--- | :--- | :--- |
| **`docs/integrated_rework/00_MASTER_INDEX.md:147`** | `100%` (1st) → `50%` (2nd) → **Unstoppable** (3rd+) | **`10.0s` (`200 ticks`)** after 2nd CC |
| **`docs/integrated_rework/03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md:90,387,461`** | `100%` (1st) → `50%` (2nd) → `25%` (3rd) → **Immunity** (4th+) | **`8.0s` (`160 ticks`)** after 3rd CC |

---

## 2. Verified Current Runtime Implementation

Inspected directly in `D:\rpg-mod\src\main\java\com\arcanaworld\combat\GlobalCombatCapValidator.java` (`L20-90`):
- **Active rule:** Matches **Doc 03 (`100% -> 50% -> 25% -> 8.0s / 160 ticks`)**:
  - `CC_IMMUNITY_DURATION_TICKS = 160` (`L24`)
  - `evaluateBossCcFactor(UUID bossUuid, long currentTick)` (`L50-80`):
    - `case 1 -> 1.00f` (`L71`)
    - `case 2 -> 0.50f` (`L72`)
    - `case 3 -> 0.25f` (`L73`)
    - `default -> immuneUntilTick = currentTick + 160; yield 0.0f` (`L74-78`)
  - Reset window: `160 ticks` since `lastCcTick` (`L63-65`).
- **Additional observational finding (DO NOT MODIFY in Phase A.1):** `GlobalCombatCapValidator.java:22` sets `MAX_DAMAGE_REDUCTION = 0.60f` (`60%`), whereas `00_MASTER_INDEX.md:145` & `04_WEAPONS_TOOLS_FORGING_ENCHANTING.md:32` specify `Damage Resistance Ceiling = 75%`.

---

## 3. Affected Components & Tests

| File | Line(s) | Coupling to Boss CC |
| :--- | :---: | :--- |
| `src/main/java/com/arcanaworld/combat/GlobalCombatCapValidator.java` | `L13-17, L24, L50-80` | Core state machine & `CC_IMMUNITY_DURATION_TICKS`. |
| `src/main/java/com/arcanaworld/server/ArcanaUniversalSkillEngine.java` | `L32, L143-146` | Calls `GlobalCombatCapValidator.evaluateBossCcFactor(...)` when applying CC to `ArcanaBossEntity`. |
| `src/main/java/com/arcanaworld/magic/ElementalReactionManager.java` | `L124-125` | Calls `GlobalCombatCapValidator.evaluateBossCcFactor(...)` for boss reaction CC scaling. |
| `src/test/java/com/arcanaworld/combat/GlobalCombatCapValidatorTest.java` | `L38-69` | Explicitly asserts `1.00f -> 0.50f -> 0.25f -> 0.00f` for `160 ticks` and reset at `180 ticks`. |

**Impact Summary:**
- Selecting **Doc 03 (`100% -> 50% -> 25% -> 8.0s`)** requires **doc-only** reconciliation in `00_MASTER_INDEX.md:147` (zero code/test changes).
- Selecting **Master Index (`100% -> 50% -> Unstoppable 10.0s`)** requires updating `03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md`, `GlobalCombatCapValidator.java`, and `GlobalCombatCapValidatorTest.java`.
