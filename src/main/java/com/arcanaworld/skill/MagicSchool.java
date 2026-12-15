package com.arcanaworld.skill;

import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Stable design metadata for a magic school. Rarity is classification, not power. */
public record MagicSchool(
        Identifier id,
        Text name,
        String group,
        String rarity,
        boolean rollable,
        String iconPath
) {
    public Text groupText() {
        return Text.translatable("arcanaworld.school_group." + group);
    }

    public Text rarityText() {
        return Text.translatable("arcanaworld.rarity." + rarity);
    }
}
