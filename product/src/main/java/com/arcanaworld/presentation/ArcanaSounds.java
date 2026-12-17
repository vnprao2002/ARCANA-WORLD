package com.arcanaworld.presentation;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class ArcanaSounds {
    public static SoundEvent SPARK_RELEASE, SPARK_IMPACT, MANA_DEPLETED, SPIDER_ATTACK;
    private static SoundEvent register(String name) {
        Identifier id=Identifier.of("arcanaworld",name);
        return Registry.register(Registries.SOUND_EVENT,id,SoundEvent.of(id));
    }
    public static void register() {
        SPARK_RELEASE=register("skill.fire.spark_slash");
        SPARK_IMPACT=register("skill.fire.spark_slash.impact");
        MANA_DEPLETED=register("ui.mana_depleted");
        SPIDER_ATTACK=register("entity.caustic_spider.attack");
    }
}
