package com.arcanaworld.magic;

import com.arcanaworld.mana.ManaCost;
import com.arcanaworld.progression.SchoolMastery;

/** Server snapshot also supplies truthful derived values to skill UI. No hidden level-one default. */
public record EffectiveSkill(SkillDefinition definition, SchoolMastery mastery, int manaCost, double damage) {
    public static EffectiveSkill resolve(SkillDefinition skill, SchoolMastery mastery, double otherManaReduction) {
        if (!skill.school().equals(mastery.school())) throw new IllegalArgumentException("Wrong-school Mastery");
        if (!Double.isFinite(otherManaReduction) || otherManaReduction < 0)
            throw new IllegalArgumentException("Invalid external reduction");
        return new EffectiveSkill(skill, mastery, ManaCost.effective(skill.manaCost(),
                Math.min(skill.masteryManaMaxReduction(), mastery.manaReduction()) + otherManaReduction),
                skill.damage() * (1 + skill.masteryDamageMaxBonus() * mastery.level() / 1000.0));
    }
}
