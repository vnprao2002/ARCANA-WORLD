# GUI design system

> Current scoped precedence (2026-12-17): OAD-AWAKENING-01 supersedes older Fire-only **production default** language below. Canonical random awakening awaits the missing school-selection decision; no automatic Fire/Spark grant to other schools, reroll or reset is approved. Prior loan/training/reward contracts and explicitly isolated Fire regression fixtures remain traceable. This note changes no implementation or gameplay parameter.

## Authority and scope

Owner approved Modern Magitech Pixel Art / Vanilla Plus for ARCANA-WORLD. This is the lasting UI specification; phase reports are evidence only. Custom first-playable IDs and their bounded onboarding are Owner-approved in OAD-ONBOARDING-01; appearance is subject to OAD-ART-01 and remains unaccepted. Full R2 acceptance remains PENDING.

## Visual language

| Meaning | Color |
|---|---|
| Background | #171B24 |
| Panel | #292F3B |
| Structural border | #515B6A |
| Primary action | #9575CD |
| Selected | #D5B35C |
| Success | #65B879 |
| Warning / HP | #CF5C5C |
| Mana | #4BAACD |
| Disabled | #777D87 |

Use square silhouettes, restrained stone/metal borders, pixel highlights and the Minecraft font. Selection also needs a border; disabled actions must actually reject interaction. Never bake localized text into PNGs. No glow, smoothing, concept-image cropping or high-resolution painting as production sprites. Purple is reserved for primary actions. Secondary actions use steel, school tabs use individual glyphs, content cards use recessed frames and selection uses brass. Corners have machined brackets and directional pixel highlights rather than a generic flat outline. Color alone must not communicate state.

Logical panel sizes are 176x166, 256x192 and 320x200; the two-column library uses up to 420x272 and clamps to the available viewport; these are preferred sizes, not minimum viewport requirements. Slots are 18x18, item/skill icons 16x16, buttons 18–20 high, spacing multiples of 4 or 8. Use available scaled window dimensions, not framebuffer dimensions. Clamp panels with an 8-pixel margin, paginate overflowing lists, and provide a compact fallback. Do not require a GUI Scale change to reach controls.

## Boundaries

`InterfaceTheme` draws atlas regions; `InterfaceLayout` calculates bounds; `InterfaceButton` owns interaction; screens bind translated view data. HUD reads the current server owner-state snapshot. Render callbacks perform no disk IO, journal work, gameplay mutations or networking writes. Actual skill execution remains server authoritative. Unreceived mana must not be displayed as invented defaults. A catalog preview is not a loadout, unlock flow or functioning skill.

Use native handled-screen slot semantics for future inventories; the preview's drawn slots have no container behavior. Preserve Hold G and existing gameplay bindings. The library binding is initially unbound. Do not assign unresolved V/X stance defaults. Additive UI translations use an always-enabled builtin resource pack; protected main language files stay byte-identical.

## Production and validation

Source: `scripts/assets/build_interface_atlas.py`. Output: `assets/arcanaworld/textures/gui/interface_widgets.png`, 256x256 RGBA; metadata disables blur. Region data: `assets/arcanaworld/gui/interface_regions.json`; generated Java coordinates and CSV must agree. Nearest-neighbor 2x/3x/4x previews are design artifacts, never Minecraft screenshots. Original procedural geometry uses no external image inputs; final visual approval remains open.

Build validation, runtime appearance, keyboard accessibility, localization, reload and multiplayer are separate evidence states. Runtime checks must cover GUI Scale 1/2/3/4/Auto where the framebuffer supports them, small window, 1080p, high resolution, English/Vietnamese, Tab/Shift+Tab/Enter/Escape, tooltip clipping, resource reload and real owner-state HUD. Opening the title-screen preview cannot prove combat, mana spending or content acceptance.

See [component catalog](GUI_COMPONENT_CATALOG.md), [screen manifest](GUI_SCREEN_MANIFEST.md), and [first-playable decisions](FIRST_PLAYABLE_CONTENT_MANIFEST.md).

## Library and combat presentation

The library separates a 17-school visual selector, four canonical skill cards in tier order, a right detail panel and five loadout positions. Only server-issued public metadata supplies mana, cooldown, damage, range and windup; disconnected preview shows `--`. Details scroll inside a clipped panel at small GUI sizes. Browsing a school grants nothing. Equip remains disabled in this read-only surface; R3 onboarding supplies the actual server-owned Spark Slash loadout. Future content is not marked implemented by this selector. There is no player-facing Components tab. Widget QA belongs in the optional development validation source set.

CombatHud owns the single compact mana/skill display above the Vanilla combat HUD. Four spell positions plus one reserved weapon position are shown; unavailable positions stay locked. Actual server cooldown deadlines determine the in-slot mask/count. The first skill's configured key is shown when ready. Repeated cooldown rejection is not sent to the center actionbar as presentation spam. Do not change the server rejection, key contract, hotbar, health, hunger, armor, air or XP behavior.

## Art acceptance

ArtStatus in the asset/content manifests is independent of technical status. The current shared GUI is ART_REVIEW_PENDING. Actual framebuffer captures demonstrate rendering; they do not certify typography, contrast, localized clipping, accessibility, motion or final Owner art approval. Use the existing asset manifest's global production gate and ASSET_QUALITY_REVIEW.md. Reference UI concepts do not authorize enemy levels, minimaps, progression changes, altered keys or copying another mod's assets.
