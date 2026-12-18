# Arcana World — VFX Art Direction

Arcana World combines public modern magic, Magitech geometry, cosmic instability, and Minecraft's voxel readability. The vertical slice uses silhouette and motion identity first; color is secondary.

| Skill | Silhouette language | Motion signature | Material language | Readability rule |
|---|---|---|---|---|
| Fire Spark Slash | Tapered crescent blade | Fast directional sweep | Hot core, dark combustion edge | Never collapse into a circular blast |
| Water Jet Needle | Three narrow pressure needles | Sequential-looking forward release from authoritative events | Cyan liquid ribbons and droplets | Keep forward direction obvious |
| Earth Bulwark Wall | Heavy angular slabs | Ground compression and rise | Matte mineral faces, restrained dust/fracture accents | Barrier footprint must remain legible |
| Wind Slipstream Dash | Curved tapered wake ribbons | Immediate acceleration and dissipating wake | Pale mint airflow with bright core | No forced anticipation or full-screen wash |
| Fire Meteor Cataclysm | Faceted meteor and localized shockwave | Telegraph → descent → impact → cooling debris | Molten core, dark shell, controlled ember aftermath | Telegraph remains readable under throttle |

## Universal quality contract

Every selected effect has a primary 3D silhouette, a focal point, controlled secondary geometry, a bounded aftermath, and a quality-dependent decorative path. The five silhouettes intentionally do not reuse the same complete shape or motion signature.

## Five-beat application

The renderers use the five-beat language where the existing payload duration supports it. Short and instant events compress the sequence. No renderer adds server cast time, invented anticipation, or unconfirmed impact behavior.

## Minecraft-native constraints

- Procedural vertex geometry uses the existing `VfxRenderUtils` primitives.
- No Three.js, WebGL, mandatory shader, Iris, Sodium, or GeckoLib dependency is introduced.
- Additive/emissive-looking color is used only as a vertex-color approximation; HDR bloom is not assumed.
- Geometry is cosmetic and never creates gameplay blocks or collision surfaces.
- Low quality reduces decorative detail while preserving essential telegraph geometry.
- Grayscale silhouette inspection and runtime frame review remain pending evidence tasks.

## Shared interface art direction

GUI/HUD uses the surviving Modern Magitech Pixel Art / Vanilla Plus direction and the [approved production roadmap and current art constraints](../DEVELOPMENT_ROADMAP.md). The former GUI_DESIGN_SYSTEM is unavailable; its absent layout details are not inferred. VFX and GUI production accompany gameplay from the first playable onward. A shared atlas is not proof of a skill icon, effect motion or complete content asset acceptance.

## Production quality evidence

### Bounded hybrid skill production

Current Owner direction combines authored PNG material/sprite animation, Java world-space geometry/timing, and complementary Minecraft embers, smoke and audio. File03 §performance (line429 in the reviewed revision) specifies client particle/mesh calculation and the150/400 caps; it does not contain an exact three-part quotation. Archived PNG guidelines §6 explain image-versus-behavior responsibilities and remain reference-only.

Spark Slash uses a moving flame ribbon with a colored32x16 material, a bright core, eight release embers/two smoke, and a four-frame16x16 impact sprite only at server-confirmed applied hits. One existing instance budget covers all layers:1+8+2+3*(1+6+2)=38 particles at most. The0.22 half-width is bounded inside the authoritative oriented footprint; cosmetic material data does not supply damage, mana, cooldown, cast time or hit detection. This is one reusable slash composition, not a new parallel VFX manager or implementation of every proposed effect family.

Perform one correction/verification pass for obvious silhouette and motion defects, then return to gameplay acceptance work. Minor presentation issues stay ART_REVIEW_PENDING for review/R5; they do not justify repeated camera-fixture iterations. R4 still validates five mechanics and R6 refines/completes the remaining63 active skills. Framework validation and content/art acceptance remain independent.

The [approved production roadmap](../DEVELOPMENT_ROADMAP.md) defines the current cross-domain concept/material/authoring/geometry/UV/animation/runtime/art-review gate; the removed asset manifest is not restored or treated as a current source. VFX build or event coverage never implies ART_ACCEPTED. Previous effect implementation descriptions above are historical candidates, not selected new-product components; OAD-DEVELOPMENT-01 requires separate approval before legacy reuse. New product work follows roadmap A–G rather than former R phases and has no fixed art-iteration cap.


## Product presentation refinement — 2026-12-18

Owner requested improving the current main product VFX and GUI. The original product family renderers keep their individual silhouettes, authoritative positions and lifetimes. Their shared strokes now use a dim edge, saturated crossed facets, a narrow pale ridge and tapered ends. The existing low-detail path omits the outer/ridge layers and added impact fragments. Fire uses the same material strokes and differently lit head/meteor facets. New accents are small school-colored mesh fragments rendered only during an existing server-confirmed IMPACT; no added particle emitters, collision, camera shake or bloom dependency.

Original UI source is `product/tools/author_arcana_gui.py`: revised machined borders, subdued button gradients, cyan Mana material and 17 authored pixel school crests. Shared client frame/card/button/progress components carry this palette through the dashboard, services, cultivation, skill book, Grimoire, wheel and spell HUD. No registry, balance, save or network identity changes are part of this pass.

Visual evidence must come from the actual product client. Optional development-only `-ParcanaPresentationCapture` creates a new disposable normal singleplayer world and saves unaltered framebuffer images of real screens and C2S cast requests. It neither injects local spell events nor asserts art, multiplayer or performance acceptance. It never opens existing worlds or bypasses EULA. Screenshots and their actual review findings belong in the roadmap's short completion note.

### Hybrid spell cues

SpellPerformance composites original eight-frame school materials with existing authoritative world meshes, a bounded burst of native accents and third-person arm gestures. UltimateForms supplies additional camera-relative volumes. Gestures use shared motifs selected per school and slot. Cosmetic effects never settle damage. The texture source is product/tools/author_hybrid.py (Pillow). The 17 mono finale mixes use product/tools/author_ultimate_mix.py (NumPy and FFmpeg) with the authored product cues as stems. No third-party reference pixels or sound samples are included. -ParcanaMotionStudy selects a muted developer capture of the UI, local preview geometry and Ultimate sequences in a disposable world. The preview sample does not exercise physical key presses.

### Magitech overlay
The existing spell receiver dispatches confirmed events to the school meshes and the additional textured layer. The secondary layer decorates the event position and does not determine attack boundaries. The per-school finale cues remain in use. The local camera response and screen flash can be disabled in the wide skill book. Artwork sources are under product/tools/magitech. Run the Python generators there to stage exports under product/build/magitech. The effects generator uses soundfile. Only copy the intended art outputs, as the staged manifests cover a smaller set than the game. The Magitech icons supersede the earlier GUI glyph exports.
