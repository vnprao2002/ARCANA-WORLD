package com.arcanaworld;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** New product entrypoint; never delegates to the legacy mod. */
public final class ArcanaWorld implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("arcanaworld");
    @Override public void onInitialize() {
        com.arcanaworld.equipment.ProductComponents.register();
        com.arcanaworld.equipment.ProductItems.register();
        com.arcanaworld.equipment.ArcaneFocusContent.register();
        com.arcanaworld.equipment.ConstructionWand.register();
        com.arcanaworld.progression.CultivationContent.register(com.arcanaworld.progression.CultivationRuntime::meditate);
        com.arcanaworld.equipment.SpearCombat.register();
        com.arcanaworld.magic.SkillResources.register();
        com.arcanaworld.combat.ControlEffects.register();
        com.arcanaworld.combat.AcidEffects.register();
        com.arcanaworld.presentation.ArcanaSounds.register();
        com.arcanaworld.entities.ProductEntities.register();
        com.arcanaworld.worldgen.CultivationOreSources.register();
        com.arcanaworld.magic.SpellRuntime.register();
        com.arcanaworld.player.ArcanaServer.register();
        com.arcanaworld.progression.CultivationRuntime.register();
        com.arcanaworld.combat.EntityCombatStatuses.register();
        com.arcanaworld.combat.CombatConditions.register();
        com.arcanaworld.magic.SpellPassives.register();
        com.arcanaworld.combat.CombatControlActions.register();
        com.arcanaworld.progression.NatureRewardDelivery.register();
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playS2C().register(
            com.arcanaworld.network.OpenOfficialPayload.ID,com.arcanaworld.network.OpenOfficialPayload.CODEC);
        // Unfinished training remains preserved but must not auto-place unrendered NPCs in skill work.
        if(Boolean.getBoolean("arcanaworld.developmentTraining")){
            com.arcanaworld.training.TrainingCoordinator.register();
            com.arcanaworld.training.OfficialInteraction.register();
        }
        if(Boolean.getBoolean("arcanaworld.developmentTraining")
                ||Boolean.getBoolean(com.arcanaworld.progression.CultivationRuntime.PLAYTEST_FLAG))
            com.arcanaworld.training.OfficialPlacement.register();
        LOGGER.info("ARCANA WORLD product bootstrap; no innate school is granted");
    }
}
