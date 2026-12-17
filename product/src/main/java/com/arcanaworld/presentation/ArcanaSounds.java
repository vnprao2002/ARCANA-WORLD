package com.arcanaworld.presentation;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class ArcanaSounds {
    public static SoundEvent SPARK_RELEASE, SPARK_IMPACT, MANA_DEPLETED, SPIDER_ATTACK;
    public static SoundEvent VORTEX_RELEASE, SERPENT_GATHER, SERPENT_RELEASE, SERPENT_IMPACT, METEOR_GATHER, METEOR_FALL, METEOR_IMPACT;
    private static SoundEvent register(String name) {
        Identifier id=Identifier.of("arcanaworld",name);
        return Registry.register(Registries.SOUND_EVENT,id,SoundEvent.of(id));
    }
    public static void register() {
        SPARK_RELEASE=register("skill.fire.spark_slash");
        SPARK_IMPACT=register("skill.fire.spark_slash.impact");
        VORTEX_RELEASE=register("skill.fire.vortex_release");
        SERPENT_GATHER=register("skill.fire.serpent_gather");
        SERPENT_RELEASE=register("skill.fire.serpent_release");
        SERPENT_IMPACT=register("skill.fire.serpent_impact");
        METEOR_GATHER=register("skill.fire.meteor_gather");
        METEOR_FALL=register("skill.fire.meteor_fall");
        METEOR_IMPACT=register("skill.fire.meteor_impact");
        MANA_DEPLETED=register("ui.mana_depleted");
        SPIDER_ATTACK=register("entity.caustic_spider.attack");
    }
}
