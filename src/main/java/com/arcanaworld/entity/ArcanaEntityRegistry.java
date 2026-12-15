package com.arcanaworld.entity;

import com.arcanaworld.ArcanaWorld;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ArcanaEntityRegistry {

    public static final EntityType<ArcanaNpcEntity> ARCANA_NPC = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(ArcanaWorld.MOD_ID, "arcana_npc"),
            EntityType.Builder.create(ArcanaNpcEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.6f, 1.8f)
                    .build("arcanaworld:arcana_npc")
    );

    // --- 4 Canonical Elite Mutants & Structure Mobs (Section 3) ---
    public static final EntityType<ArcanaEliteMobEntity> EMBER_ZOMBIE = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(ArcanaWorld.MOD_ID, "ember_zombie"),
            EntityType.Builder.<ArcanaEliteMobEntity>create((t, w) -> new ArcanaEliteMobEntity(t, w, ArcanaEliteMobEntity.Variant.EMBER_ZOMBIE), SpawnGroup.MONSTER)
                    .dimensions(0.65f, 1.95f)
                    .makeFireImmune()
                    .build("arcanaworld:ember_zombie")
    );

    public static final EntityType<ArcanaEliteMobEntity> STORM_SKELETON = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(ArcanaWorld.MOD_ID, "storm_skeleton"),
            EntityType.Builder.<ArcanaEliteMobEntity>create((t, w) -> new ArcanaEliteMobEntity(t, w, ArcanaEliteMobEntity.Variant.STORM_SKELETON), SpawnGroup.MONSTER)
                    .dimensions(0.65f, 1.99f)
                    .build("arcanaworld:storm_skeleton")
    );

    public static final EntityType<ArcanaEliteMobEntity> CAUSTIC_SPIDER = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(ArcanaWorld.MOD_ID, "caustic_spider"),
            EntityType.Builder.<ArcanaEliteMobEntity>create((t, w) -> new ArcanaEliteMobEntity(t, w, ArcanaEliteMobEntity.Variant.CAUSTIC_SPIDER), SpawnGroup.MONSTER)
                    .dimensions(1.4f, 0.9f)
                    .build("arcanaworld:caustic_spider")
    );

    public static final EntityType<ArcanaEliteMobEntity> TERRAN_HUSK = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(ArcanaWorld.MOD_ID, "terran_husk"),
            EntityType.Builder.<ArcanaEliteMobEntity>create((t, w) -> new ArcanaEliteMobEntity(t, w, ArcanaEliteMobEntity.Variant.TERRAN_HUSK), SpawnGroup.MONSTER)
                    .dimensions(0.75f, 2.05f)
                    .build("arcanaworld:terran_husk")
    );

    // --- Mini-Boss & 3-Phase World Bosses (Section 4) ---
    public static final EntityType<ArcanaBossEntity> VOID_STALKER = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(ArcanaWorld.MOD_ID, "void_stalker"),
            EntityType.Builder.<ArcanaBossEntity>create((t, w) -> new ArcanaBossEntity(t, w, ArcanaBossEntity.BossType.VOID_STALKER), SpawnGroup.MONSTER)
                    .dimensions(0.9f, 2.6f)
                    .build("arcanaworld:void_stalker")
    );

    public static final EntityType<ArcanaBossEntity> FLAME_SERPENT_SOVEREIGN = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(ArcanaWorld.MOD_ID, "flame_serpent_sovereign"),
            EntityType.Builder.<ArcanaBossEntity>create((t, w) -> new ArcanaBossEntity(t, w, ArcanaBossEntity.BossType.FLAME_SERPENT_SOVEREIGN), SpawnGroup.MONSTER)
                    .dimensions(1.6f, 3.2f)
                    .makeFireImmune()
                    .build("arcanaworld:flame_serpent_sovereign")
    );

    public static final EntityType<ArcanaBossEntity> ENTROPY_SOVEREIGN = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(ArcanaWorld.MOD_ID, "entropy_sovereign"),
            EntityType.Builder.<ArcanaBossEntity>create((t, w) -> new ArcanaBossEntity(t, w, ArcanaBossEntity.BossType.ENTROPY_SOVEREIGN), SpawnGroup.MONSTER)
                    .dimensions(1.4f, 3.0f)
                    .build("arcanaworld:entropy_sovereign")
    );

    private static final java.util.List<net.minecraft.item.Item> SPAWN_EGGS = new java.util.ArrayList<>();

    private ArcanaEntityRegistry() {}

    public static java.util.List<net.minecraft.item.Item> spawnEggs() {
        return java.util.Collections.unmodifiableList(SPAWN_EGGS);
    }

    private static void registerSpawnEgg(String id, EntityType<? extends net.minecraft.entity.mob.MobEntity> type, int primaryColor, int secondaryColor) {
        net.minecraft.item.Item egg = Registry.register(
                Registries.ITEM,
                Identifier.of(ArcanaWorld.MOD_ID, id),
                new net.minecraft.item.SpawnEggItem(type, primaryColor, secondaryColor, new net.minecraft.item.Item.Settings())
        );
        SPAWN_EGGS.add(egg);
    }

    public static void registerAll() {
        FabricDefaultAttributeRegistry.register(ARCANA_NPC, ArcanaNpcEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(EMBER_ZOMBIE, ArcanaEliteMobEntity.createEmberZombieAttributes());
        FabricDefaultAttributeRegistry.register(STORM_SKELETON, ArcanaEliteMobEntity.createStormSkeletonAttributes());
        FabricDefaultAttributeRegistry.register(CAUSTIC_SPIDER, ArcanaEliteMobEntity.createCausticSpiderAttributes());
        FabricDefaultAttributeRegistry.register(TERRAN_HUSK, ArcanaEliteMobEntity.createTerranHuskAttributes());
        FabricDefaultAttributeRegistry.register(VOID_STALKER, ArcanaBossEntity.createVoidStalkerAttributes());
        FabricDefaultAttributeRegistry.register(FLAME_SERPENT_SOVEREIGN, ArcanaBossEntity.createFlameSerpentAttributes());
        FabricDefaultAttributeRegistry.register(ENTROPY_SOVEREIGN, ArcanaBossEntity.createEntropySovereignAttributes());

        registerSpawnEgg("ember_zombie_spawn_egg", EMBER_ZOMBIE, 0x3D1C0E, 0xFF6600);
        registerSpawnEgg("storm_skeleton_spawn_egg", STORM_SKELETON, 0x263547, 0x33D6FF);
        registerSpawnEgg("caustic_spider_spawn_egg", CAUSTIC_SPIDER, 0x1E331A, 0x7CFF3A);
        registerSpawnEgg("terran_husk_spawn_egg", TERRAN_HUSK, 0x5C4A38, 0xB89B74);
        registerSpawnEgg("void_stalker_spawn_egg", VOID_STALKER, 0x190A2E, 0xB23BFF);
        registerSpawnEgg("flame_serpent_sovereign_spawn_egg", FLAME_SERPENT_SOVEREIGN, 0x2B0909, 0x00D2FF);
        registerSpawnEgg("entropy_sovereign_spawn_egg", ENTROPY_SOVEREIGN, 0x14061F, 0xFF2E93);
    }
}
