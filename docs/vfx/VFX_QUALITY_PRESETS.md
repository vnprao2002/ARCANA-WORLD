# Arcana World VFX — Client Quality Presets

The settings are cosmetic and persisted at `config/arcanaworld-vfx.properties` under the active Minecraft run directory. Missing, malformed, or unwritable configuration falls back safely to High in memory.

| Preset | Normal target | Ultimate target | Geometry | Trail | Decorative distance | Ambient |
|---|---:|---:|---:|---:|---:|---:|
| Low | 45 | 120 | 0.55 | 0.55 | 0.55 | 0.55 |
| Medium | 90 | 240 | 0.75 | 0.75 | 0.75 | 0.75 |
| High | 150 | 400 | 1.00 | 1.00 | 1.00 | 1.00 |
| Ultra | 150 | 400 | 1.25 | 1.25 | 1.15 | 1.15 |

High is the default. Ultra increases geometry/material detail without exceeding the locked particle caps.

Additional persisted preferences:

- `camera_shake=true|false`
- `reduced_flash=true|false`

`BossTelegraphRenderer` is not routed through this decorative particle budget. Essential telegraph geometry must remain available at Low quality.

