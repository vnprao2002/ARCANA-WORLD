# Summon / Creature Model Exclusions

The following `assets/texture/3d` folders are excluded from item registration because they represent creatures, summons, or skill VFX rather than inventory items:

- `black-bone-warrior`
- `black-hound`
- `Flame Serpent`
- `ice-hound`
- `stone-golem`

`blockbench-mcp` is a tool/project folder and is also excluded. The remaining 3D folders are treated as `READY_3D` candidates only; they are not automatically registered as flat items because a Blockbench model needs an intentional renderer/model pipeline.
