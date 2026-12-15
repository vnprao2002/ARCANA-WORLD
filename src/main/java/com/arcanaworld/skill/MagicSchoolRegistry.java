package com.arcanaworld.skill;

import com.arcanaworld.ArcanaWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The school index mirrors the design document so the library can grow without
 * changing its screen layout. Empty schools are intentional until their skills
 * are authored in the skill catalog.
 */
public final class MagicSchoolRegistry {
    private static final Map<Identifier, MagicSchool> SCHOOLS = new LinkedHashMap<>();

    public static final MagicSchool FIRE = register("fire", "common", "common", true, "fire");
    public static final MagicSchool WATER = register("water", "common", "common", true, "water");
    public static final MagicSchool EARTH = register("earth", "common", "common", true, "earth");
    public static final MagicSchool PLANT = register("plant", "common", "common", true, "plant");
    public static final MagicSchool WIND = register("wind", "common", "common", true, "wind");

    public static final MagicSchool ICE = register("ice", "uncommon", "uncommon", true, "ice");
    public static final MagicSchool METAL = register("metal", "uncommon", "uncommon", true, "metal");
    public static final MagicSchool SOUND = register("sound", "uncommon", "uncommon", true, "sound");
    public static final MagicSchool POISON = register("poison", "uncommon", "uncommon", true, "poison");
    public static final MagicSchool HEALING = register("healing", "uncommon", "uncommon", true, "healing");

    public static final MagicSchool LIGHTNING = register("lightning", "rare", "rare", true, "lightning");
    public static final MagicSchool LIGHT = register("light", "rare", "rare", true, "light");
    public static final MagicSchool SHADOW = register("shadow", "rare", "rare", true, "shadow");
    public static final MagicSchool MIND = register("mind", "rare", "rare", true, "mind");
    public static final MagicSchool BLESSING = register("blessing", "rare", "rare", true, "blessing");

    public static final MagicSchool SPACE = register("space", "very_rare", "very_rare", true, "space");
    public static final MagicSchool WRAITH = register("wraith", "very_rare", "very_rare", true, "wraith");
    public static final MagicSchool MUTATION = register("mutation", "very_rare", "very_rare", true, "mutation");
    public static final MagicSchool PRIMORDIAL = register("primordial", "ultra_rare", "ultra_rare", true, "primordial");
    public static final MagicSchool VOID = register("void", "ultra_rare", "ultra_rare", true, "void");

    public static final MagicSchool SUMMONING = register("summoning", "special", "special", false, "summoning");
    public static final MagicSchool CHAOS = register("chaos", "special", "special", false, "chaos");
    public static final MagicSchool LAW = register("law", "special", "special", false, "law");
    public static final MagicSchool LIFE_DEATH = register("life_death", "special", "special", false, "life_death");
    public static final MagicSchool FATE = register("fate", "special", "special", false, "fate");
    public static final MagicSchool ABSOLUTE_VOID = register("absolute_void", "special", "special", false, "absolute_void");
    public static final MagicSchool ANCESTRAL_BLOOD = register("ancestral_blood", "special", "special", false, "ancestral_blood");
    public static final MagicSchool ASTRAL = register("astral", "special", "special", false, "astral");

    private MagicSchoolRegistry() {
    }

    private static MagicSchool register(String path, String group, String rarity, boolean rollable, String iconPath) {
        Identifier id = Identifier.of(ArcanaWorld.MOD_ID, path);
        MagicSchool school = new MagicSchool(
                id,
                Text.translatable("arcanaworld.school." + path),
                group,
                rarity,
                rollable,
                iconPath
        );
        SCHOOLS.put(id, school);
        return school;
    }

    public static MagicSchool get(Identifier id) {
        return SCHOOLS.get(id);
    }

    public static List<MagicSchool> all() {
        return Collections.unmodifiableList(new ArrayList<>(SCHOOLS.values()));
    }
}
