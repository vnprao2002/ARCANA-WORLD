# Arcana World — Water Magic Implementation

## Scope

Water school is now represented by all 24 behavior keys in the Water school design document. The implementation keeps gameplay server-authoritative and reuses the existing cast-target snapshot, cooldown, mana, VFX payload, and skill-loadout pipeline.

## Runtime model

- `SkillRegistry` contains the 24 Water entries, tier/cost/cooldown metadata, tuning, and compatibility lookup for the former `water_bolt` prototype ID.
- `WaterSkillEngine` owns the behavior dispatch. Projectile, dash, cone, wave, ground-zone, barrier, counter, ultimate and law variants use distinct handlers instead of falling into one generic explosion.
- `WaterVfx` adds splash/bubble/water-column accents on the server. `FireClientVfxRenderer` now has a water-only sequence using the vanilla water texture as a translucent 3D material; no fire texture is used for Water.
- Ground-targeted Water skills lock the server-resolved target at cast confirmation. They do not follow a moving caster or use the caster's feet as a permanent anchor.

## Flow and statuses

Flow is a server value from 0–100, persisted with the player record and synchronized to the client HUD. Successful Water casts add Flow; `Torrential Overload` consumes up to 100 Flow and expands its radius/damage. After a short idle window Flow decays one point every two seconds. Soaked behavior is represented by a short Slowness + Weakness package and is refreshed by Water hits. Defensive and sanctuary skills use vanilla resistance, water breathing, absorption and regeneration effects.

## Asset policy

The 21 available Water skill icons are used only in the skill-library UI. The three missing icons are listed in `WATER_VFX_ASSET_MANIFEST.md`; gameplay does not silently substitute another skill's icon. VFX is procedural/native until dedicated Water VFX PNGs are authored.

## Verification

`gradlew.bat build` completed successfully after the Water implementation. Runtime VFX quality and multiplayer packet behavior still need an in-game play-through.
