package com.arcanaworld.presentation;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class ArcanaSounds {
    public static SoundEvent SPARK_RELEASE, SPARK_IMPACT, MANA_DEPLETED, SPIDER_ATTACK;
    public static SoundEvent VORTEX_RELEASE, SERPENT_GATHER, SERPENT_RELEASE, SERPENT_IMPACT, METEOR_GATHER, METEOR_FALL, METEOR_IMPACT;
    public static SoundEvent NEEDLE_WATER, PRISON_WATER, WAVE_WATER, LEVIATHAN_WATER;
    public static SoundEvent FLURRY_ICE, WALL_ICE, NOVA_ICE, ZERO_ICE, SHATTER_ICE;
    public static SoundEvent JOLT_LTG, STEP_LTG, PYLON_LTG, THUNDER_LTG;
    public static SoundEvent PEBBLE_EARTH, WALL_EARTH, SPIKES_EARTH, FRACTURE_EARTH;
    public static SoundEvent RAZOR_WIND, DASH_WIND, TYPHOON_WIND, TEMPEST_WIND;
    public static SoundEvent DART_PLANT, ROOT_PLANT, BRAMBLE_PLANT, GROVE_PLANT, LIFE_PLANT;
    public static SoundEvent CAST_GENERIC, SKILL_IMPACT, ULTIMATE_CHARGE, ULTIMATE_RELEASE, STANCE_TOGGLE;
    private static SoundEvent register(String name) {
        Identifier id=Identifier.of("arcanaworld",name);
        return Registry.register(Registries.SOUND_EVENT,id,SoundEvent.of(id));
    }
    public static void register() {
        AdvancedSpellSounds.register();
        SPARK_RELEASE=register("skill.fire.spark_slash");
        SPARK_IMPACT=register("skill.fire.spark_slash.impact");
        VORTEX_RELEASE=register("skill.fire.vortex_release");
        SERPENT_GATHER=register("skill.fire.serpent_gather");
        SERPENT_RELEASE=register("skill.fire.serpent_release");
        SERPENT_IMPACT=register("skill.fire.serpent_impact");
        METEOR_GATHER=register("skill.fire.meteor_gather");
        METEOR_FALL=register("skill.fire.meteor_fall");
        METEOR_IMPACT=register("skill.fire.meteor_impact");
        NEEDLE_WATER=register("skill.water.needle");
        PRISON_WATER=register("skill.water.prison");
        WAVE_WATER=register("skill.water.wave");
        LEVIATHAN_WATER=register("skill.water.leviathan");
        FLURRY_ICE=register("skill.ice.flurry");
        WALL_ICE=register("skill.ice.wall");
        NOVA_ICE=register("skill.ice.nova");
        ZERO_ICE=register("skill.ice.zero");
        SHATTER_ICE=register("skill.ice.shatter");
        JOLT_LTG=register("skill.lightning.jolt");
        STEP_LTG=register("skill.lightning.step");
        PYLON_LTG=register("skill.lightning.pylon");
        THUNDER_LTG=register("skill.lightning.thunder");
        PEBBLE_EARTH=register("skill.earth.pebble");
        WALL_EARTH=register("skill.earth.wall");
        SPIKES_EARTH=register("skill.earth.spikes");
        FRACTURE_EARTH=register("skill.earth.fracture");
        RAZOR_WIND=register("skill.wind.razor");
        DASH_WIND=register("skill.wind.dash");
        TYPHOON_WIND=register("skill.wind.typhoon");
        TEMPEST_WIND=register("skill.wind.tempest");
        DART_PLANT=register("skill.plant.dart");
        ROOT_PLANT=register("skill.plant.root");
        BRAMBLE_PLANT=register("skill.plant.bramble");
        GROVE_PLANT=register("skill.plant.grove");
        LIFE_PLANT=register("skill.plant.life");
        CAST_GENERIC=register("skill.common.cast");
        SKILL_IMPACT=register("skill.common.impact");
        ULTIMATE_CHARGE=register("skill.ultimate.charge");
        ULTIMATE_RELEASE=register("skill.ultimate.release");
        STANCE_TOGGLE=register("passive.stance.toggle");
        MANA_DEPLETED=register("ui.mana_depleted");
        SPIDER_ATTACK=register("entity.caustic_spider.attack");
    }
}
