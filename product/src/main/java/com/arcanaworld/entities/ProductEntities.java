package com.arcanaworld.entities;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.world.Heightmap;
import net.minecraft.entity.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ProductEntities {
    public static final EntityType<ArcanaNpcEntity> ARCANA_NPC=Registry.register(Registries.ENTITY_TYPE,Identifier.of("arcanaworld","arcana_npc"),
        EntityType.Builder.create(ArcanaNpcEntity::new,SpawnGroup.MISC).dimensions(.6f,1.8f).build("arcanaworld:arcana_npc"));
    public static final EntityType<CausticSpiderEntity> CAUSTIC_SPIDER=Registry.register(Registries.ENTITY_TYPE,Identifier.of("arcanaworld","caustic_spider"),
        FabricEntityTypeBuilder.<CausticSpiderEntity>createMob().spawnGroup(SpawnGroup.MONSTER).entityFactory(CausticSpiderEntity::new)
            .dimensions(EntityDimensions.fixed(EntityType.SPIDER.getWidth(),EntityType.SPIDER.getHeight()))
            .spawnRestriction(SpawnLocationTypes.ON_GROUND,Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,HostileEntity::canSpawnInDark).build());
    public static final EntityType<CausticAcidProjectile> CAUSTIC_ACID_PROJECTILE=Registry.register(Registries.ENTITY_TYPE,Identifier.of("arcanaworld","caustic_acid_projectile"),
        EntityType.Builder.<CausticAcidProjectile>create(CausticAcidProjectile::new,SpawnGroup.MISC).dimensions(.25f,.25f).build("arcanaworld:caustic_acid_projectile"));
    public static void register(){FabricDefaultAttributeRegistry.register(CAUSTIC_SPIDER,CausticSpiderEntity.attributes());FabricDefaultAttributeRegistry.register(ARCANA_NPC,ArcanaNpcEntity.attributes());}
}
