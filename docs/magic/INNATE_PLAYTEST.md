# Innate mechanics: first product implementation
This pass brings **Water Mantle, Frost Recoil and Bark Bud** into the isolated
`product/` build. The catalog still contains 17 schools and 68 cast skills.
The shipped Water passive registry ID is unchanged; its runtime architecture is
now `ALWAYS` and its previous Tidal Response push/slow has been removed.
No new input, save fields or packets are added. The other revised innates
and the independent Yin/Yang proposal are not part of this pass.

| School | Behaviour | Check in a disposable world |
| --- | --- | --- |
| Water | Refuses ignition and the ARCANA Burn ledger entry; switching to Water clears an existing Burn. Direct fire damage, lava and explosions are unchanged. A short extinguish cue is limited to once every two seconds. | Take a direct Fire spell with Burn attached, walk in lava, stand in a flame block, then switch out of Water. With Water selected the initial hit still hurts, but no subsequent Burn pulses apply. |
| Ice | A damaging melee hit within three blocks applies 15% Chill for 1.5 seconds to the attacker, on a nine-second internal cooldown. | Let a zombie land consecutive hits, compare a skeleton arrow, and repeat after nine seconds. Frost appears at the melee attacker only after it receives Chill. |
| Plant | A nonfatal enemy hit crossing from above 35% into the threshold creates a 6% max HP shield lasting four seconds. 40-second internal cooldown. Switching away removes the shield, not the cooldown. | Cross the threshold using several attacks. The triggering hit is not reversed; the next hit can consume the shield. Staying under the threshold, periodic damage and lethal damage never activate it. |

The grimoire describes the three changed mechanics. Visual hooks use small vanilla
particles in this pass; the custom rune/audio assets and 1P/3P visual acceptance
are separate work. Do not infer results from Java unit tests alone.
