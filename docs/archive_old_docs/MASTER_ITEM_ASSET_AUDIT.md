# Master Item Catalog — Asset Audit

## Audit result

The source catalog contains 194 entries across 13 groups. The repository contains 161 2D item files under `assets/texture/items`, five block texture files, and 25 folders under `assets/texture/3d`. Filename matching was performed against catalog IDs; JPEG-only files are not packaged as Minecraft item textures without a deliberate conversion step.

## Implemented catalog entries

98 catalog entries have a matching PNG source asset, an item registration, and an item model JSON. The following water/utility entries are representative examples:

| Catalog ID | Source asset | Runtime status |
|---|---|---|
| `abyssal_fishing_rod` | `assets/texture/items/abyssal_fishing_rod.png` | registered |
| `aquatic_scuba_wetsuit` | `assets/texture/items/aquatic_scuba_wetsuit.png` | registered |
| `hydro_hoe_auto_irrigate` | `assets/texture/items/hydro_hoe_auto_irrigate.png` | registered |
| `mana_sponge_talisman` | `assets/texture/items/mana_sponge_talisman.png` | registered |
| `purifying_holy_water_flask` | `assets/texture/items/purifying_holy_water_flask.png` | registered |
| `tranquil_water_pendant` | `assets/texture/items/tranquil_water_pendant.png` | registered |
| `tidal_edge` | `assets/texture/items/tidal_edge.png` | registered |
| `oxygen_bubble_gum` | `assets/texture/items/oxygen_bubble_gum.png` | registered |
| `diving_rebreather_helmet` | `assets/texture/items/diving_rebreather_helmet.png` | registered |

All 98 packaged copies live under `src/main/resources/assets/arcanaworld/textures/item/` and their models under `src/main/resources/assets/arcanaworld/models/item/`. Registration is in `ArcanaItemRegistry`.

## Not registered yet

The remaining catalog entries are intentionally left as audit-only records until their gameplay contracts, recipes, block/entity behavior, or valid PNG/Blockbench asset are confirmed. This avoids registering placeholder items that appear complete but have no server behavior.

## Classification rules

- **READY_2D_ITEM:** matching PNG under `assets/texture/items`, no summon/model-only dependency.
- **READY_3D:** matching Blockbench model under `assets/texture/3d`; requires an explicit item/entity renderer and is not auto-registered.
- **READY_BLOCK_TEXTURE:** matching block texture; requires a block registry entry and blockstate/model JSON.
- **SKIP_JPEG_ONLY:** source is `.jpg`/alternate concept art; no silent conversion.
- **SKIP_UNMAPPED:** no exact catalog ID/asset match.
- **SKIP_SUMMON_MODEL:** model represents a creature or VFX entity rather than an inventory item.
