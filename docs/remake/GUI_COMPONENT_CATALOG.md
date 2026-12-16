# GUI component catalog

The generated [UV table](gui-evidence/sprite_coordinates.csv) is the exact coordinate source. The atlas contains 66 non-overlapping regions; not every sprite already has a complete interactive widget.

| Component | Atlas regions | Current integration |
|---|---|---|
| Panel / title | panel, title | Nine-slice theme and preview |
| Button | button_normal/hover/pressed/disabled, secondary_* | Primary purple vs steel secondary; native PressableWidget, focus border and narration |
| Close control | close_normal/hover/pressed/disabled | Sprites available; preview currently uses a text button |
| Tab | tab_normal/hover/selected/disabled | Individual school glyph tabs; gold selection, native tooltip/narration |
| Slot | slot, slot_selected, slot_locked | Actual owner loadout representation plus read-only catalog slots; no container semantics |
| Cooldown | cooldown_overlay | Actual owner deadline mask/count in CombatHud |
| Keycap | keybind | Sprite only |
| Progress | progress_track, progress_danger/mana/success/primary/selected | Actual mana HUD; cursor-driven component demonstration is not gameplay |
| Checkbox | checkbox_off/on/disabled_off/disabled_on | QA sprite only; no Components tab in the player-facing catalog |
| Scrollbar | scroll_track/thumb/hover | Detail panel clips and scrolls; school selector pages separately |
| Tooltip | tooltip | Frame sprite available; native text tooltip used |
| Separator | separator | Sprite available |
| Navigation | arrow_up/down/left/right | Sprites available; catalog currently uses text arrows |
| Focus | focus_ring | Sprite available; widget draws a focus border |

Run `python scripts/assets/build_interface_atlas.py` from the repository root. The generator refuses protected baseline output paths and checks atlas overlaps and bounds. Keep language keys and UV identifiers stable when changing appearance. Do not label the collection a complete widget framework: sliders, handled containers, drag behavior and game-specific screens remain future integration work.

School glyphs: school_fire through school_chaos are distinct original 12px shapes, not recolored circles. arcana_crest and mana_glyph provide common brand/resource motifs. Current visual acceptance remains open.
