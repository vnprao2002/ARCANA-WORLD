# ARCANA WORLD product interface

Scope: the isolated `product/` Fabric build. The root legacy UI and its resources are not the running entry point for this work. The latest Owner HUD layout directions override the earlier centered-row proposal. Original Obsidian/Amethyst components share machined stone, muted gold edge highlights, violet selection, cyan Mana, native Minecraft font and pixel glyphs. No UI pixels from the reference mods are used.

## Open it

1. Open a disposable world with `product/tools/run_client.ps1` from the repository root.
2. **J** opens Character, Cultivation, Journal, World and HUD settings. The vanilla **E** inventory remains the real editable container. Use the vanilla Controls menu to remap J, Hold G or the separate Skill Book binding.
3. Hold **G**, point at an awakened school and release, or click a school. Esc cancels. Your server still validates switching. With no awakened school, the wheel displays that state.
4. Find Skills and the complete read-only Grimoire under Cultivation. Find Buy, Sell, Terminal, Contracts, Workshop, Professions, Spirit Beasts and Party under World → Directory. Standard tab focus, mouse wheel and Page Up/Down are available.
5. For an NPC interaction check in the disposable world, use an existing registration official or, with cheats, `/summon arcanaworld:arcana_npc`. Right-click it; the server opens the official's own window. The default build does not turn on training placement, automatic rewards or encounters. The existing `arcanaworld.developmentTraining` opt-in is unchanged; start/cancel remain disabled without it. The current server's eligible Nature receipt claim actions remain available in chat.

## Wiring inventory

| Surface | Live | Explicit preview / deferred |
| --- | --- | --- |
| Vanilla HUD | Hearts, hunger, armor/air, XP, nine-slot hotbar, effect rows and boss bars remain Minecraft's. ARCANA's existing effect icons render there natively. | No duplicate player portrait, RPG HP, RPG level, effects or vanilla controls. |
| Spell HUD | Four contextual compact icons left of the hotbar, thin Mana, cooldown/locked/dry indications, confirmed hit marker and a small progress bar under the crosshair during windup only. Narrow scale moves the strip above the lower HUD instead of over vanilla; left off-hand space is reserved. | No passive visuals, spell values, key defaults or skill execution changed by the UI. |
| Exploration HUD | Optional terrain minimap reads only loaded client columns, north up; optional text compass yields to boss bars; minimap yields to the sidebar and sits beneath vanilla effect rows. Active training objective is a compact text line, not a fabricated quest. HUD toggles persist per client. | No entity radar, shared map, planner, custom scoreboard or unconnected quest tracker. |
| Character / ID | Real player portrait in the window, Core Realm, active school, synchronized Mana, current equipment with native tooltips. Open Inventory uses Minecraft. | No fabricated citizen ID, registration, credit or fake inventory widgets. Equipment display is read-only. |
| Cultivation / Skills | Separate Core Realm, Elemental Realm + real Elemental EXP, Mastery level and progress, real unlocked slots with keybinds and cooldown. The packaged Grimoire browses 68 canonical skills across 17 schools and labels those values as baseline, not server stats. | No Core XP value, no click-to-meditate, breakthrough, unlock mutation, automatic weapon slot or mastery respec. |
| NPC / Journal | Real interaction opens a UI. Development training start/cancel reuse the existing server-validated commands; real status and delivery state are synchronized. | Production registration/diagnosis/organization membership and full quest journal are not connected. |
| Shop / currency | Sell tab reads the player's actual bag without moving it. | Buy/sell, credit balance, exchange, redemption and insurance require server services. No offers, prices, or confirmation buttons pretend otherwise. |
| Workshop | Four station diagrams follow File 06, with per-slot tooltips and no draggable slots. | No block-entity containers, power progress, fake items or machine commands; real handled screens await real machines. |
| World services | Named, browsable entry points for contracts, professions, beasts and party. | Service previews do not grant contracts/perks, tame pets, or start multiplayer instances. |

## UI acceptance checklist

- Test scaled views around 214×120, 427×240, 640×360 and full screen. Confirm the left-side strip, high-scale fallback, readable tabs, scrolling and access to Done. Equip something in the left off-hand, view effects and boss bars, run F1 and F3, and open chat/containers to check the overlay yields.
- Idle at full Mana outside combat: no spell strip by default. Cast in the isolated fixture: the compact row appears; the center bar is gone after the windup or after interruption. XP and equipment are not restyled. Toggle Always show skills, then restart.
- Use both English and Vietnamese; use Tab/Shift+Tab, Enter, Esc, Page Up/Down, and mouse-wheel scroll. Unawakened must not be represented as awakened. Advance the Grimoire through all 17 schools and compare equipped vs baseline Mana.
- Move and change dimension with the minimap enabled. Unknown columns are dark until received. Neither the minimap nor the journal should imply hidden mobs, loot, or quests. Verify scoreboard and vanilla effect placement.
- Right-click an official in the test world, open Sell, hover items, and confirm the real inventory and credits do not change. Open each directory page and verify unconnected features say so. When the pre-existing training feature is enabled, only a current valid official session accepts start/cancel. No automatic test requires an existing save.
- Compilation, layout unit tests, sprite inspection and asset coverage are not Minecraft framebuffer acceptance. Capture from the actual `product` run before signing off visual quality.

## Presentation refinement

The shared Obsidian/Amethyst frame now has a restrained header wash, inset reading surface and stronger separation of sections. Cards, meters and button focus use the same border and color language; the two skill books use school-colored card edges. Original 24px school crests are generated from editable geometry in `product/tools/author_arcana_gui.py`. The window can use more space on larger scaled displays while retaining clipping, scroll and the native font. The spell strip retains its original placement relative to Vanilla and reads locked/casting/dry/cooldown state from the server. A cooldown curtain uses a percentage only if the server supplies its denominator; otherwise the displayed countdown remains authoritative.

The current main also contains real Core EXP synchronization and the opt-in progression breakthrough screen; the older wiring table above predates PR #3. Those actions remain subject to `ProgressionTest` and its server/world checks. This visual refinement adds no new progression actions or services.

### Spell targeting and passive socket

Owner approved hold, release and a separate cancel key. For timed point spells hold the bound skill key, release to send normal aim, or press X (remappable) while held to cancel. Instant abilities keep immediate dispatch. Opening a screen or losing focus drops pending input. Cyan indicates the local estimate, amber the range limit and red an obstruction such as an overhead collider. Warnings are advisory. Server ray tests and release rules remain authoritative. The secondary preview during startup is descriptive only.

The separate passive socket uses school type, server charges, stance I/II and remaining ICD. Sound displays its activation key without a fictitious stance. Run tools/author_hybrid.py after regenerating the base GUI and icon sources. The dedicated passive silhouettes supersede the initial skill-one fallback.

### Magitech presentation
The wide spell HUD puts the passive medallion between three normal skills and the crowned Ultimate. The compact layout retains four active slots followed by the medallion. Both read the same server snapshot. The skill book shows Mastery-scaled nominal damage before target modifiers. Smaller windows use the scrollable book. G continues to open the non-pausing school wheel. The display settings affect local presentation only. No click-to-cast mode or change to wall anchoring is included.
