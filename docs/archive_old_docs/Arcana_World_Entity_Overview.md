# Arcana World -- Entity 3D & Animation Overview

> **Scope:** This document summarizes the creature entities discussed
> for Arcana World. It covers entity models, animations, and supporting
> VFX only. **Weapons, tools, items, and other inventory assets are
> excluded.**

## 1. Entity summary

  -----------------------------------------------------------------------
  Entity            Concept           Visual identity   Animations
  ----------------- ----------------- ----------------- -----------------
  **Black Hound**   Large magical     Deep indigo-blue  Idle, Walk, Run,
                    dark wolf / boss  fur, massive      Attack, Death
                    creature          spiky mane,       
                                      golden eyes, red  
                                      forehead gem,     
                                      golden energy     
                                      markings, long    
                                      curved tail       

  **Ice Hound**     Large magical ice Pale-blue and     Idle, Walk, Run,
                    wolf / boss       white fur,        Attack, Death
                    creature          dark-blue         
                                      shadows, cyan     
                                      eyes, forehead    
                                      ice crystal,      
                                      crystalline mane  
                                      and spine, icy    
                                      tail              

  **Stone Golem**   Ancient, massive  Broad block-built Idle, Walk,
                    stone guardian    body, layered     Ground Slam,
                                      gray/brown rock   Healing, Death
                                      armor, moss,      
                                      glowing amber     
                                      runes and energy  
                                      cracks            

  **Black Bone      Elite undead      Black and         Idle, Walk, Run,
  Warrior**         skeletal knight   charcoal armor,   Sword Attack,
                                      exposed bone      Shield Block,
                                      details, purple   Death
                                      eyes and energy   
                                      cracks, spiked    
                                      helmet, sword and 
                                      shield            
  -----------------------------------------------------------------------

------------------------------------------------------------------------

## 2. Entity details and VFX requirements

### 2.1 Black Hound

**Description**

A colossal, aggressive wolf-like magical creature. Its body is covered
in layered deep-indigo and dark-blue voxel fur. It has a thick spiky
mane, glowing golden eyes, a red gem embedded in its forehead, golden
magical markings, powerful claws, and a long upward-curving tail.

**Animations** - **Idle:** Heavy breathing, subtle head movement,
occasional ear twitch, slow tail sway, pulsing eyes and forehead gem. -
**Walk:** Four-legged alternating gait, body bob, natural tail movement
and grounded foot placement. - **Run:** Fast quadrupedal stride,
forward-leaning body, dynamic tail and secondary mane movement. -
**Attack:** Lower its body, pull its head back, open its jaws, raise a
forepaw, lunge and bite or claw the target. - **Death:** Collapse onto
its side; head, legs and tail settle into a stable defeated pose.

**VFX to combine** - **Idle:** Small golden motes, subtle golden aura,
pulsing glow from eyes and forehead gem. - **Walk:** Small dust or
ground-impact particles from footsteps. - **Run:** Short golden energy
trail and stronger footstep particles. - **Attack:** Golden claw trails,
bite-impact burst, short-range energy sparks. - **Death:** Optional
fading golden particles and dimming of the forehead gem.

**Implementation notes** - Use the entity model and animation system for
body, jaw, legs, and tail movement. - Use Java particles for floating
motes, trails, and impact effects. - Use emissive rendering or an
appropriate glow layer for the eyes, gem, and markings.

------------------------------------------------------------------------

### 2.2 Ice Hound

**Description**

A massive ice-element wolf with pale-blue and white voxel fur, dark-blue
shadow layers, glowing cyan eyes, a bright forehead crystal, and sharp
ice formations across its mane, back, shoulders, and tail. It should
feel like a powerful frozen-region boss.

**Animations** - **Idle:** Gentle breathing, subtle head movement, ear
twitch, slow tail sway, pulsing cyan eyes and forehead crystal. -
**Walk:** Heavy four-legged gait with grounded paws and subtle body
movement. - **Run:** Fast quadrupedal movement, forward-leaning posture,
dynamic tail and secondary crystal/mane movement. - **Attack:** Lower
its body, open its jaw, raise a forepaw, lunge and strike with claws or
bite. - **Death:** Collapse onto its side, with small ice fragments
falling from the body.

**VFX to combine** - **Idle:** Floating snow, tiny cyan crystal
particles, low frost mist around the paws. - **Walk:** Small snow puffs
and ice fragments at each footstep. - **Run:** Frost trail, stronger
snow spray, occasional ice particles kicked backward. - **Attack:** Cyan
energy burst, sharp ice shards around the claws, frost impact and a
short freezing effect. - **Death:** Scattering ice fragments, fading
frost mist, and a brief cold particle release.

**Implementation notes** - Keep the ice crystals as distinct model parts
where they need secondary movement. - Use Java particles for snow,
frost, shards, and impact bursts. - Use emissive rendering for cyan
eyes, forehead crystal, and magical markings. - Avoid making every
attack effect a generic blue explosion; use shard-shaped particles for
the ice identity.

------------------------------------------------------------------------

### 2.3 Stone Golem

**Description**

A gigantic ancient guardian assembled from irregular stone blocks. It
has a broad torso, massive shoulders, thick arms and legs, layered rock
armor, patches of moss, glowing amber eyes, and golden runes or energy
cracks. Its movements should communicate immense weight.

**Animations** - **Idle:** Slow heavy breathing, slight shoulder and
head adjustments, gentle rune pulsing, subtle movement of floating rock
fragments. - **Walk:** Slow, heavy steps; alternating legs and opposite
arms; strong body weight shift and clear foot contact. - **Ground
Slam:** Bend the knees, raise one massive arm, pause, slam the fist into
the ground, recoil, hold the impact pose, then return to idle. -
**Healing:** Lower the head, bring the arms toward the chest, illuminate
runes, draw stone fragments toward damaged areas, then return to idle. -
**Death:** Lose energy, drop the head, buckle the knees, collapse
heavily onto its side, scatter small stone fragments, and remain in a
stable fallen pose.

**VFX to combine** - **Idle:** Slowly pulsing amber runes, subtle dust,
occasional small floating rock fragments. - **Walk:** Dust puffs, small
stone particles, and ground-impact particles at each footstep. -
**Ground Slam:** - A circular shockwave expands outward from the fist's
impact point along the ground. - Stone debris and dust clouds burst
outward. - Ground-crack visuals appear around the impact area. - A brief
amber energy ring can accompany the shockwave. - Apply radial damage and
knockback in Java, based on the shockwave's expanding radius. -
**Healing:** Golden particles orbit the body; energy flows through
cracks; loose stone fragments converge toward damaged areas; a brief
amber aura surrounds the golem. - **Death:** Stone chips scatter, dust
rises, and the amber runes gradually extinguish.

**Implementation notes** - No run animation is required. - The Ground
Slam shockwave must be a Java gameplay/VFX system, not just a model
animation. Track its expanding radius over time and calculate
damage/knockback against nearby entities. - Synchronize the shockwave
start with the exact fist-impact keyframe. - Healing visuals should be
synchronized with actual Java healing logic. - Keep the death pose
stable and prevent AI movement after death begins.

------------------------------------------------------------------------

### 2.4 Black Bone Warrior

**Description**

An elite undead humanoid knight with a dark skeletal skull, glowing
purple eyes, a spiked crown-like helmet, black and charcoal armor,
bone-colored plates, purple magical cracks, and ragged dark-purple
cloth. It carries a dark sword in its right hand and a skull-emblem
shield in its left hand.

**Animations** - **Idle:** Guard stance, subtle breathing, small head
movement, pulsing purple eyes and energy cracks, slight cape and cloth
movement. - **Walk:** Armored walking cycle; sword stays in the right
hand and shield stays in the left. - **Run:** Forward-leaning armored
running cycle, dynamic legs and cape, shield held defensively. - **Sword
Attack:** Pull the sword back, raise it, perform a strong diagonal or
forward slash, then return to combat stance. - **Shield Block:** Raise
the shield in front of the torso, brace the legs, recoil slightly from
impact, hold briefly, then return to guard. - **Death -- Void
Dissolution:** Purple energy flickers; cracks spread; armor and bone
pieces detach; sword and shield dissolve; the body disappears into black
and purple particles; a final void burst fades away.

**VFX to combine** - **Idle:** Small purple motes, subtle dark aura, eye
glow. - **Walk/Run:** Small dark-purple particles; optional brief
footstep dust. - **Sword Attack:** Purple slash arc, energy trail,
impact sparks. - **Shield Block:** Purple impact flash, sparks, short
defensive energy ripple. - **Death:** Black smoke, purple fragments,
dissolving bone/armor particles, inward spiral, final void burst.

**Implementation notes** - Sword and shield should be separate model
groups attached to the right and left hand pivots. - Verify that both
weapons follow their hands without clipping through the body. - The
death animation must not leave a corpse. After the dissolve animation,
Java should mark the entity as dead and remove it from the world. - Use
Java particles for the void effect; do not rely on a static transparent
texture alone.

------------------------------------------------------------------------

## 3. Shared technical recommendations

### Model and animation

-   Build each creature as a true 3D Minecraft-style voxel entity, not a
    flat sprite or item model.
-   Use Blockbench groups/bones with correctly positioned pivots.
-   Keep animated parts separate: head, jaw, limbs, tail, armor,
    crystals, cloth, and held equipment as applicable.
-   Create real keyframes for every animation. An animation name without
    keyframes is not a completed animation.
-   Test front, side, back, and three-quarter views.
-   Check for geometry clipping, detached parts, and incorrect pivots
    during animation.

### Suggested animation technology

-   **Blockbench:** Model construction, hierarchy, pivots, and animation
    authoring.
-   **GeckoLib (recommended where compatible):** Entity animation clips,
    controllers, and animation triggers.
-   **Java entity logic:** AI, movement, attack timing, damage, healing,
    death state, and animation triggering.
-   **Java particle/rendering code:** Element-specific VFX and effects
    that need to move, expand, fade, or interact with the world.

### Animation state and gameplay synchronization

-   Idle and movement animations should loop.
-   Attack, block, healing, and death animations should generally play
    once.
-   Trigger VFX at the matching animation keyframe or gameplay event.
-   Do not let AI movement interrupt attack, healing, or death
    animations unless intentionally designed.
-   Death must be a terminal state: prevent further AI actions and
    prevent the entity from returning to idle.
-   For attacks with an area effect, calculate gameplay damage and
    knockback in Java; visual particles alone must not determine damage.

------------------------------------------------------------------------

## 4. VFX implementation checklist

  ------------------------------------------------------------------------
  Entity                  VFX to implement        Main responsibility
  ----------------------- ----------------------- ------------------------
  Black Hound             Golden aura, floating   Java particles +
                          motes, claw trails,     emissive rendering
                          bite impact             

  Ice Hound               Snow, frost mist, ice   Java particles +
                          shards, frost trail,    emissive rendering
                          cyan bursts             

  Stone Golem             Dust, stone debris,     Java particles + Java
                          expanding ground        gameplay logic
                          shockwave, amber runes, 
                          healing fragments       

  Black Bone Warrior      Purple slash, shield    Java particles +
                          impact, black smoke,    animation-synchronized
                          void dissolution        rendering
  ------------------------------------------------------------------------

## 5. Recommended production order

1.  **Stone Golem:** Establish large humanoid/monster-scale rigging,
    heavy movement, ground impact, and healing effects.
2.  **Black Bone Warrior:** Establish humanoid combat rigging, held
    equipment pivots, attack/block timing, and dissolution.
3.  **Black Hound:** Establish quadruped rigging, tail articulation,
    bite/claw attacks, and golden energy effects.
4.  **Ice Hound:** Reuse the quadruped rigging approach where practical,
    but create its own model, textures, animations, and ice-specific
    VFX.

> Reusing a rigging approach does not mean reusing the same finished
> model or animations. Each entity should retain its own silhouette,
> identity, timing, and elemental effects.

------------------------------------------------------------------------

## 6. Scope exclusions

This document covers **entities only**: - Black Hound - Ice Hound -
Stone Golem - Black Bone Warrior

It does not cover weapons as standalone items, tools, inventory icons,
or other equipment assets. The sword and shield are included only as
equipment attached to the Black Bone Warrior entity.
