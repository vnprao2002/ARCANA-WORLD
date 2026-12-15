# Arcana World VFX — Phase 2 Art Direction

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
