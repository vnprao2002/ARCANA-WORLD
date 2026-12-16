package com.arcanaworld.registry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

/** Presentation identities only. Server sends cast events; particle simulation stays on the client. */
public final class SpellPresentationRegistry {
    public static final SimpleParticleType SPARK_SLASH=FabricParticleTypes.simple(false);
    public static final SimpleParticleType SPARK_SLASH_HIT=FabricParticleTypes.simple(false);
    public static final SoundEvent SPARK_SLASH_SOUND=SoundEvent.of(Identifier.of("arcanaworld","skill.spark_slash"));
    public static void register(){
        Registry.register(Registries.PARTICLE_TYPE,Identifier.of("arcanaworld","spark_slash"),SPARK_SLASH);
        Registry.register(Registries.PARTICLE_TYPE,Identifier.of("arcanaworld","spark_slash_hit"),SPARK_SLASH_HIT);
        Registry.register(Registries.SOUND_EVENT,SPARK_SLASH_SOUND.getId(),SPARK_SLASH_SOUND);
    }
    private SpellPresentationRegistry(){}
}
