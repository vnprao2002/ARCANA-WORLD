package com.arcanaworld.registry;
import com.arcanaworld.entity.*;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.*;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;

/** Production entity identities, independent of legacy variant registration and future natural spawning. */
public final class CreatureContentRegistry {
    public static final EntityType<CausticSpiderEntity> CAUSTIC_SPIDER=EntityType.Builder.<CausticSpiderEntity>create(CausticSpiderEntity::new,SpawnGroup.MONSTER).dimensions(1.4f,.9f).build("arcanaworld:caustic_spider");
    public static final EntityType<CausticAcidProjectile> ACID_BUBBLE=EntityType.Builder.<CausticAcidProjectile>create(CausticAcidProjectile::new,SpawnGroup.MISC).dimensions(.25f,.25f).trackingTickInterval(1).build("arcanaworld:caustic_acid_bubble");
    public static final EntityType<RegistrationOfficialEntity> ARCANA_NPC=EntityType.Builder.<RegistrationOfficialEntity>create(RegistrationOfficialEntity::new,SpawnGroup.MISC).dimensions(.6f,1.8f).build("arcanaworld:arcana_npc");
    public static void register(){
        Registry.register(Registries.ENTITY_TYPE,Identifier.of("arcanaworld","caustic_spider"),CAUSTIC_SPIDER);
        Registry.register(Registries.ENTITY_TYPE,Identifier.of("arcanaworld","caustic_acid_bubble"),ACID_BUBBLE);
        Registry.register(Registries.ENTITY_TYPE,Identifier.of("arcanaworld","arcana_npc"),ARCANA_NPC);
        FabricDefaultAttributeRegistry.register(CAUSTIC_SPIDER,CausticSpiderEntity.attributes());
    }
    private CreatureContentRegistry(){}
}
