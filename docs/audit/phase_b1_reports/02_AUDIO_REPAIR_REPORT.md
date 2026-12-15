# 02 — AUDIO REPAIR REPORT (`PHASE B1`)

## 1. `assets/arcanaworld/sounds.json` Repair
- **Before:** All 73 entries omitted `"type": "event"` and pointed to broken slash-separated `.ogg` paths (e.g., `minecraft:block/fire/ambient`, `minecraft:ui/button/click`), causing silent failures in Minecraft `1.21.1`.
- **After:** Preserved all **73 `arcanaworld:*` event IDs** (`68` `skill.<school>.<stage>` + `3` UI + `2` Boss), updated every sound entry to `"type": "event"` referencing genuine dot-separated Minecraft `1.21.1` `SoundEvents` identifiers (e.g., `minecraft:block.fire.ambient`, `minecraft:entity.blaze.shoot`, `minecraft:entity.generic.explode`, `minecraft:ui.button.click`, `minecraft:block.bell.use`).
- **Programmatic Validation:** `ArcanaDataLoadersTest.testSoundsJsonUsesValidMinecraft1211SoundEvents()` inspected `net.minecraft.sound.SoundEvents.class.getDeclaredFields()` and verified **73/73 entries** have `"type": "event"` and map to real Minecraft `1.21.1` `SoundEvents` fields (**PASS**).

## 2. Server-Authoritative Playback Fixes
- **Restored `WINDUP` stage (`ArcanaServerState.java:254-256`):** Added `ArcanaSoundManager.playStage(player.getServerWorld(), prepPos, skill.schoolId().getPath(), ArcanaSoundEvents.SoundStage.WINDUP, 0.85f)` at the existing `"prepare"` dispatch when `skill.castTimeTicks() > 0`. Zero changes to cast time, cooldown, mana, or damage.
- **Unified 4 bypassed skills (`ArcanaUniversalSkillEngine.java:63, 77, 92`):** Replaced raw vanilla `world.playSound(...)` calls in `wind_slipstream_dash`, `lightning_flash_step`, `light_purifying_bloom`, and `spatial_swap_matrix` with `ArcanaSoundManager.playStage(world, player.getPos(), school, SoundStage.CAST, ...)`. No duplicate audio playback introduced.
- **Note on `TRAVEL` stage:** No separate projectile-travel tick loop exists for canonical skills in `ArcanaUniversalSkillEngine`; `TRAVEL` sound events remain registered and valid in `sounds.json` for future projectile delivery hooks without inventing new gameplay loops.
