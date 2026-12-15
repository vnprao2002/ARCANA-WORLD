# Skill overhaul — implementation and verification record

## Scope and evidence

Minecraft 1.21.1, Yarn 1.21.1+build.3, Fabric Loader 0.16.5, Fabric API 0.116.17, Java 21, Loom 1.7.4.
There are 26 registered skills, of which 24 are Fire. The 28-school registry is not a registry of implemented skills. The school DOCX catalogs describe future content; this change does not add hundreds of unregistered skills or rename existing IDs.

Sources inspected include the registry/tuning, cast context, input, network codecs, server tick state, damage hooks, client mesh renderer, README/build settings, GDD/loadout/mana/art guidance and the skill master catalog, implementation roadmap, balance, similarity, asset and playtest documents. Several historic GDD links point to a Fire catalog absent from this checkout. The current Fire implementation MD and fire.md.docx describe the old renderer rather than the new requested visual direction. The latest user request supersedes their fixed 2.25 radius overlay and circle-heavy visual descriptions. The whole historical DOCX collection has not received a line-by-line editorial reconciliation.

## Architecture and original faults

Client hold/release sends aim to the server. The server captures an immutable cast context, schedules timed states, applies damage, and sends compact VFX events. Client procedural geometry uses existing PNG textures and vanilla particle accents. No new dependency or save schema is introduced.

Confirmed faults: ground selection ignored aim pitch and accepted client positions using only horizontal distance; missing ground fell back to air. Area queries accepted bounding-box corners. Cone checks ignored the second perpendicular axis. Serpent spawned at eye height. All areas shared one scale, while projectile reach was unscaled. Solar pulses started during charge and tick zones lost their final pulse. Final Ember's delayed damage branch bypassed Heat spending. Counter could hit its attacker twice. Firewall spent both crossing charges on consecutive ticks. Non-Fire foundation skills were refused by server and not sent by client. VFX layer builders shared the same native allocator; travel deduplication merged nearby projectiles and area-end deleted effects instantly.

## Audit of every registered skill

All Fire rows receive the tier damage overlay and applicable range scaling. “Retained” means the authored mechanic/mesh is reused, not a claim of new artwork or in-game verification.

| Skill | Element / tier | Original issue | Change / retained identity |
|---|---|---|---|
| Fire Bolt | Fire 1 | Hand offset without aim convergence; round explosion finish | Hand-to-target launch; compact directional flame splash; retain flame core/trail |
| Ember Needle | Fire 1 | Inconsistent tier bonus; short abrupt finish | Tier-1 damage; narrow gathering and puncture sparks; retain piercing lance |
| Ember Step | Fire 1 | Unscaled dash reach | 8-block intended dash, existing collision stepping/contact/trail; retain departure/travel/arrival |
| Flame Breath | Fire 1 | Eye-origin first event; unbounded vertical hit region; oversized visual cone | Hand origin; 3D cone and line-of-sight filter; turbulent streams use tuning dimensions |
| Blazing Burst | Fire 2 | Generic dome and circle | Aim-ground anchor; expanding flame front and embers |
| Flame Guard | Fire 2 | Fixed shared multiplier; sudden visual cutoff | Tier-2 reflect; retain orbiting shields; shared lifetime fade |
| Thermal Edge | Fire 2 | Orbiting swords unrelated to held weapon; bonus applied to spell damage | Hand-adjacent blade flame; restrict melee hook to PLAYER_ATTACK; retain enchant interactions |
| Ember Volley | Fire 2 | Nearby bolts merged visually | Separate projectile instance IDs; 35-block reach; three-spark charge and compact impacts |
| Inferno Impact | Fire 3 | Square damage query; generic blast | Circular hit filter; aim-ground anchor; uneven rising flame vents |
| Ember Snare | Fire 3 | Square trigger; only one victim despite target cap | Circular trigger and bounded captured targets; retain binding cage |
| Molten Core | Fire 3 | Mark visuals removed globally on any impact | Localized mark removal, converged hand launch, compact single-target finish; retain mark/detonation |
| Cinder Reversal | Fire 3 | Attacker hit by both area and direct counter | Direct fallback only outside area; retain reactive stance and counter burst |
| Flame Domain | Fire 4 | Decorative circles dominate; final pulse skipped | Ground fire field, immutable target, restored final pulse and fade-out |
| Flame Serpent | Fire 4 | Eye launch; nearby players' trails merged | Hand launch, aim convergence, owner-keyed trail tracking; retain articulated Blockbench serpent |
| Falling Ember | Fire 4 | Fixed radius; incomplete dimension checks | Tier radius/placement range; dimension cancellation; retain descending meteor and debris |
| Firewall | Fire 4 | Two charges consumed while standing in wall | Entry/re-entry tracking; aim-ground placement; flame wall matches width/height; linear aftermath |
| Blazing Afterimage | Fire 5 | Unscaled movement and burst radius | Tier reach/radius; retain departure clone, dash trail and delayed burst |
| Infernal Ring | Fire 5 | Nominal cast range zero; pulse endpoint missed | Explicit placement range; anchored flame perimeter/pulses; final pulse restored |
| Inferno Mantle | Fire 5 | Generic damage scaling; visual cutoff | Tier-5 reflection; retain first/third-person armor mesh; lifetime fade |
| Thermal Overload | Fire 5 | Always centered on caster | Aimed ground anchor; heat-driven damage retained; surging heat vents |
| Solar Core | Fire 6 | Damage before preparation finished | Zone starts after 30-tick charge; four pulses; rising sun and flame prominences instead of armillary circles |
| Infernal Prison | Fire 6 | Fixed radius; final pulse skipped | Tier radius, restored pulse; retain cage, chains and escape-gate silhouette |
| Final Ember | Fire 6 | Delayed path skipped Heat charge | Spend Heat on authoritative impact; retain implosion/supernova/debris with lifetime fade |
| Law of Flame | Fire 6 | Caster-foot placement, cross-dimension release risk, excessive mandalas | Captured ground anchor and dimension guard; controlled flame field and outward release |
| Water Bolt | Water 1 | Client-only resource feedback; no execution/tuning | Server projectile; liquid spindle/droplets/splash, extinguish and push on hit |
| Stone Spike | Earth 1 | No execution/tuning despite selectable entry | Ground-targeted delayed spike hit; rising stone geometry, fragments and fade |

## Balance

| Tier | Direct damage multiplier | Reach/radius multiplier |
|---|---:|---:|
| 1 | 1.5 | 2.0 |
| 2 | 1.8 | 2.5 |
| 3 | 2.1 | 3.0 |
| 4 | 2.4 | 3.5 |
| 5 | 2.7 | 4.0 |
| 6 | 3.0 | 5.0 |

These replace the old overlay; they do not multiply already boosted values. Damage is multiplied once in applyHit, with the authored precision and Law modifiers retained. Burn remains a separate status budget. Buff dimensions, projectile speed, wall height/thickness, target caps, mana and cooldown are not multiplied. Law radius is 6 × 5 = 30 blocks, replacing the old special 32. Infernal Ring and Thermal Overload receive explicit 6-block placement baselines because their former placement range was zero. Water/Stone had no historical damage/range tuning: provisional values are documented in the registry, not claimed as a measured multiplier over nonexistent data. Thermal Edge continues its existing percentage melee enhancement rather than multiplying the whole weapon attack by a spell coefficient.

## Important changed files

- `src/main/java/com/arcanaworld/skill/SkillGeometry.java`: shared hand, aim, ground and geometry routines.
- `FireBalance.java`, `SkillRegistry.java`, `CastTargetContext.java`: six-tier tuning and targeting classification.
- `src/main/java/com/arcanaworld/server/FireSkillEngine.java`, `FireSkillSupport.java`, `ArcanaServerState.java`, `FireCombatHooks.java`, `FireVfx.java`: authoritative behavior, timings, resources, collision and elemental accents.
- `src/main/java/com/arcanaworld/network/FireVfxPayload.java`: instance key. Client and server must both use this build; the packet wire format changed.
- `src/client/java/com/arcanaworld/client/input/SkillInputHandler.java`: shared ground preview and send both foundation skills.
- `src/client/java/com/arcanaworld/client/vfx/FireClientVfxRenderer.java`: flame choreography, elemental sequences, independent layer allocators, event identities, fade and distance culling.
- `src/test/java/com/arcanaworld/FireSkillSystemTest.java`, `SkillGeometryTest.java`: balance, geometry and catalog checks.

## Verification and remaining acceptance work

`gradlew.bat build` succeeded, including main/client compilation, JUnit tests, jar remapping and packaging. Tests cover sphere corners, cone vertical bounds, invalid vectors, six-tier coefficients, registered tuning and existing loadout/catalog invariants. These are not multiplayer simulation or visual acceptance tests.

The renderer uses existing art; no new PNGs or character animations were generated. No true framebuffer heat-refraction shader was added. Remaining manual acceptance: all 26 skills in first/third person, left-handed poses, flying/void/slabs, two simultaneous casters, death/disconnect, moving targets, TPS/FPS under repeated ultimates, texture appearance and visual damage-boundary agreement. Stone/Water tuning is provisional. Runtime results are reported separately; do not interpret a successful build as proof of polished or fully verified gameplay.
