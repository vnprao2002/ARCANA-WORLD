# Water VFX / Icon Asset Manifest

## Skill icons present

`src/main/resources/assets/arcanaworld/textures/gui/skills/water/` contains:

`abyssal_maelstrom`, `abyssal_ring`, `aqua_domain`, `aqua_whip`, `cascade_deluge`, `deluge_cataclysm`, `fluid_afterimage`, `geyser_burst`, `hydro_sphere`, `law_of_water`, `liquid_armor`, `ocean_heart`, `reversal_current`, `ripple_stride`, `tide_surge`, `torrent_blade`, `vapor_wall`, `water_dragon_coil`, `water_jet`, `water_mirror`, `whirlpool_trap`.

## Missing icon assets

- `purifying_mist.png`
- `hydro_snare.png`
- `torrential_overload.png`

These are documented as missing rather than copied from an unrelated skill. The skill library can still display the existing neutral placeholder for those entries.

## VFX materials

- Server accents: `ParticleTypes.SPLASH`, `BUBBLE`, `BUBBLE_COLUMN_UP`, and `FALLING_WATER`.
- Client material: vanilla `textures/block/water_still.png` for translucent tubes, spheres, rings, pillars and droplets.
- The atlas at `docs/skills/Aquatic Magic VFX Sprite Atlas.png` is reference art only. It is not used as a runtime sprite sheet and is not cropped or sliced.
