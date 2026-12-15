package com.arcanaworld.skill;

import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Immutable skill metadata shared by the skill library, HUD and gameplay handlers. */
public record ArcanaSkill(
        Identifier id,
        Identifier schoolId,
        String category,
        int tier,
        String rarity,
        Text name,
        Text description,
        int defaultSlot,
        boolean unlocked,
        int manaCost,
        int cooldownTicks,
        String behaviorKey,
        int castTimeTicks,
        int requiredRealm,
        int requiredSchoolMastery,
        int heatGain,
        int heatCost,
        int minimumHeat,
        int maxTargets
) {
    public boolean isFire() {
        return schoolId.getPath().equals("fire");
    }

    public boolean isWater() {
        return schoolId.getPath().equals("water");
    }
}
