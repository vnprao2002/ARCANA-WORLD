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

