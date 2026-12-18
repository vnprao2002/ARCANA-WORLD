package com.arcanaworld;
import com.arcanaworld.runtime.ArcanaRuntime;

import net.fabricmc.api.ModInitializer;
import com.arcanaworld.network.BossTelegraphS2CPayload;
import com.arcanaworld.network.CastSkillPayload;
import com.arcanaworld.network.ArcanaStatePayload;
import com.arcanaworld.network.CultivationActionPayload;
import com.arcanaworld.network.FireVfxPayload;
import com.arcanaworld.network.PacketRateLimiter;
import com.arcanaworld.network.TogglePassiveStancePayload;
import com.arcanaworld.network.SelectActiveSchoolC2SPayload;
import com.arcanaworld.network.SyncProgressionS2CPayload;
import com.arcanaworld.network.UpdateLoadoutPayload;
import com.arcanaworld.server.ArcanaServerState;
import com.arcanaworld.server.ArcanaPersistentData;
import com.arcanaworld.content.ArcanaItemRegistry;
import com.arcanaworld.content.ArcanaOreRegistry;
import com.arcanaworld.content.ArcanaCreativeTab;
import com.arcanaworld.content.ArcanaMachineRegistry;
import com.arcanaworld.config.ArcanaServerConfig;
import com.arcanaworld.config.ArcanaDebugCommand;
import com.arcanaworld.data.ArcanaDataLoaders;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.resource.ResourceType;
import com.arcanaworld.world.ArcanaOreWorldgen;
import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.SkillRegistry;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.command.CommandManager;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import java.util.Collection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Common entrypoint for content registration, networking and server skill execution. */
public final class ArcanaWorld implements ModInitializer {
    public static final String MOD_ID = "arcanaworld";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        if (com.arcanaworld.runtime.ArcanaRuntime.enabled()) {
            com.arcanaworld.runtime.ArcanaRuntime.initialize();
            return;
        }
        ArcanaServerConfig.load(java.nio.file.Paths.get("config", "arcanaworld", "server.json"));
        ArcanaDebugCommand.register();
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(ArcanaDataLoaders.INSTANCE);
        ArcanaItemRegistry.registerAll();
        ArcanaOreRegistry.registerAll();
        ArcanaMachineRegistry.registerAll();
        com.arcanaworld.sound.ArcanaSoundEvents.registerAll();
        ArcanaCreativeTab.registerAll();
        com.arcanaworld.entity.ArcanaEntityRegistry.registerAll();
        com.arcanaworld.registry.ArcanaStatusEffects.initialize();
        ArcanaOreWorldgen.register();
        PayloadTypeRegistry.playC2S().register(CastSkillPayload.ID, CastSkillPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(UpdateLoadoutPayload.ID, UpdateLoadoutPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(CultivationActionPayload.ID, CultivationActionPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SelectActiveSchoolC2SPayload.ID, SelectActiveSchoolC2SPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(TogglePassiveStancePayload.ID, TogglePassiveStancePayload.CODEC);
        PayloadTypeRegistry.playC2S().register(com.arcanaworld.network.NpcDiagnosisC2SPayload.ID, com.arcanaworld.network.NpcDiagnosisC2SPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(com.arcanaworld.network.NpcRegisterC2SPayload.ID, com.arcanaworld.network.NpcRegisterC2SPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ArcanaStatePayload.ID, ArcanaStatePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(FireVfxPayload.ID, FireVfxPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(BossTelegraphS2CPayload.ID, BossTelegraphS2CPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncProgressionS2CPayload.ID, SyncProgressionS2CPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(com.arcanaworld.network.OpenOrganizationNpcS2CPayload.ID, com.arcanaworld.network.OpenOrganizationNpcS2CPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(com.arcanaworld.network.NpcDiagnosisC2SPayload.ID, (payload, context) ->
                context.server().execute(() -> ArcanaServerState.handleNpcDiagnosis(context.player(), payload.entityId())));
        ServerPlayNetworking.registerGlobalReceiver(com.arcanaworld.network.NpcRegisterC2SPayload.ID, (payload, context) ->
                context.server().execute(() -> ArcanaServerState.handleNpcRegister(context.player(), payload.entityId())));

        ServerPlayNetworking.registerGlobalReceiver(SelectActiveSchoolC2SPayload.ID, (payload, context) ->
                context.server().execute(() -> ArcanaServerState.handleSelectActiveSchool(context.player(), payload.schoolId())));

        ServerPlayNetworking.registerGlobalReceiver(CastSkillPayload.ID, (payload, context) ->
                context.server().execute(() -> {
                    if (!PacketRateLimiter.checkPacketAllowed(context.player().getUuid(), "c2s_cast_active_skill")) {
                        return;
                    }
                    if (payload.slotIndex() == com.arcanaworld.component.DualGateValidator.WEAPON_SKILL_SLOT) {
                        var rec = ArcanaPersistentData.get(context.server()).getOrCreateRecord(context.player().getUuid());
                        var snap = com.arcanaworld.component.PlayerProgressionRepository.createSnapshotFromRecord(
                                context.player().getUuid(), rec);
                        int coreRealm = context.player().isCreative() ? 7 : snap.getCoreRealm();
                        com.arcanaworld.server.WeaponSpecialEngine.triggerWeaponSpecial(context.player(), coreRealm);
                        return;
                    }
                    ArcanaSkill skill = ArcanaServerState.skillInSlot(context.player(), payload.slotIndex());
                    ArcanaServerState.tryCast(
                            context.player(), skill, payload.aimDir(), payload.moveDir(),
                            payload.hasTargetPos(), payload.targetPos());
                }));
        ServerPlayNetworking.registerGlobalReceiver(TogglePassiveStancePayload.ID, (payload, context) ->
                context.server().execute(() ->
                        ArcanaServerState.handleTogglePassiveStance(context.player(), payload.requestFlag())));
        ServerPlayNetworking.registerGlobalReceiver(UpdateLoadoutPayload.ID, (payload, context) ->
                context.server().execute(() -> ArcanaServerState.updatePlayerLoadout(context.player(), payload.slotSkillIds())));
        ServerPlayNetworking.registerGlobalReceiver(CultivationActionPayload.ID, (payload, context) ->
                context.server().execute(() -> ArcanaServerState.handleCultivationAction(context.player(), payload.action())));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                server.execute(() -> ArcanaServerState.onPlayerJoin(handler.getPlayer())));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ArcanaServerState.savePlayerState(handler.getPlayer());
            ArcanaServerState.onPlayerDisconnect(handler.getPlayer().getUuid());
            com.arcanaworld.network.PacketRateLimiter.onPlayerDisconnect(handler.getPlayer().getUuid());
        });
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            ArcanaPersistentData data = ArcanaPersistentData.get(server);
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                ArcanaServerState.savePlayerState(player);
            }
            data.markDirty();
        });
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            if (!alive) {
                for (int i = 0; i < oldPlayer.getInventory().size(); i++) {
                    net.minecraft.item.ItemStack stack = oldPlayer.getInventory().getStack(i);
                    if (!stack.isEmpty() && stack.getItem() instanceof com.arcanaworld.item.ArcanaIdCardItem) {
                        newPlayer.getInventory().setStack(i, stack.copy());
                    }
                }
            }
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) ->
                ArcanaServerState.onPlayerRespawn(oldPlayer, newPlayer, alive));
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
            ArcanaServerState.syncState(player);
            ArcanaServerState.sendProgressionSync(player, true, "Dimension sync", 0);
        });

        ServerTickEvents.END_SERVER_TICK.register(ArcanaServerState::tick);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("arcana")
                        .then(CommandManager.literal("mana")
                                .executes(context -> restoreManaSelf(context))
                                .then(CommandManager.argument("targets", EntityArgumentType.players())
                                        .requires(source -> source.hasPermissionLevel(2))
                                        .executes(ArcanaWorld::restoreManaTargets))
                                .then(CommandManager.argument("max_mana", IntegerArgumentType.integer(1, 1_000_000))
                                        .executes(context -> setManaSelf(context))
                                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                                .requires(source -> source.hasPermissionLevel(2))
                                                .executes(ArcanaWorld::setManaTargets))))
                        .then(CommandManager.literal("fullmana")
                                .executes(context -> restoreManaSelf(context))
                                .then(CommandManager.argument("targets", EntityArgumentType.players())
                                        .requires(source -> source.hasPermissionLevel(2))
                                        .executes(ArcanaWorld::restoreManaTargets)))
                        .then(CommandManager.literal("maxmana")
                                .then(CommandManager.argument("max_mana", IntegerArgumentType.integer(1, 1_000_000))
                                        .executes(context -> setManaSelf(context))
                                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                                .requires(source -> source.hasPermissionLevel(2))
                                                .executes(ArcanaWorld::setManaTargets))))
                        .then(CommandManager.literal("heat")
                                .then(CommandManager.argument("heat", IntegerArgumentType.integer(0, 100))
                                        .executes(context -> setHeatSelf(context))
                                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                                .requires(source -> source.hasPermissionLevel(2))
                                                .executes(ArcanaWorld::setHeatTargets))))
                        .then(CommandManager.literal("addheat")
                                .then(CommandManager.argument("amount", IntegerArgumentType.integer(-100, 100))
                                        .executes(context -> addHeatSelf(context))
                                        .then(CommandManager.argument("targets", EntityArgumentType.players())
                                                .requires(source -> source.hasPermissionLevel(2))
                                                .executes(ArcanaWorld::addHeatTargets))))
                        .then(CommandManager.literal("cooldowns")
                                .executes(context -> resetCooldownsSelf(context))
                                .then(CommandManager.argument("targets", EntityArgumentType.players())
                                        .requires(source -> source.hasPermissionLevel(2))
                                        .executes(ArcanaWorld::resetCooldownsTargets)))
                        .then(CommandManager.literal("resetcooldowns")
                                .executes(context -> resetCooldownsSelf(context))
                                .then(CommandManager.argument("targets", EntityArgumentType.players())
                                        .requires(source -> source.hasPermissionLevel(2))
                                        .executes(ArcanaWorld::resetCooldownsTargets)))
                        .then(CommandManager.literal("realm")
                                .then(CommandManager.argument("realm_index", IntegerArgumentType.integer(0, 7))
                                        .executes(context -> setRealmSelf(context))))));
        LOGGER.info("Arcana World foundation initialized with Fire skill server handlers");
    }

    private static int restoreManaSelf(CommandContext<ServerCommandSource> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        ArcanaServerState.restoreMana(player);
        player.sendMessage(net.minecraft.text.Text.translatable("message.arcanaworld.mana_restored"), true);
        return 1;
    }

    private static int restoreManaTargets(CommandContext<ServerCommandSource> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(context, "targets");
        for (ServerPlayerEntity player : targets) {
            ArcanaServerState.restoreMana(player);
            player.sendMessage(net.minecraft.text.Text.translatable("message.arcanaworld.mana_restored"), true);
        }
        return targets.size();
    }

    private static int setManaSelf(CommandContext<ServerCommandSource> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        int maxMana = IntegerArgumentType.getInteger(context, "max_mana");
        ArcanaServerState.setMaxMana(player, maxMana);
        player.sendMessage(net.minecraft.text.Text.translatable("message.arcanaworld.mana_capacity_set", maxMana), true);
        return 1;
    }

    private static int setManaTargets(CommandContext<ServerCommandSource> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        int maxMana = IntegerArgumentType.getInteger(context, "max_mana");
        Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(context, "targets");
        for (ServerPlayerEntity player : targets) {
            ArcanaServerState.setMaxMana(player, maxMana);
            player.sendMessage(net.minecraft.text.Text.translatable("message.arcanaworld.mana_capacity_set", maxMana), true);
        }
        return targets.size();
    }

    private static int resetCooldownsSelf(CommandContext<ServerCommandSource> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        ArcanaServerState.resetCooldowns(player);
        player.sendMessage(net.minecraft.text.Text.translatable("message.arcanaworld.cooldowns_reset"), true);
        return 1;
    }

    private static int setHeatSelf(CommandContext<ServerCommandSource> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        int heat = IntegerArgumentType.getInteger(context, "heat");
        ArcanaServerState.setHeat(player, heat);
        player.sendMessage(net.minecraft.text.Text.translatable("message.arcanaworld.heat_set", heat), true);
        return 1;
    }

    private static int setHeatTargets(CommandContext<ServerCommandSource> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        int heat = IntegerArgumentType.getInteger(context, "heat");
        Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(context, "targets");
        for (ServerPlayerEntity player : targets) {
            ArcanaServerState.setHeat(player, heat);
            player.sendMessage(net.minecraft.text.Text.translatable("message.arcanaworld.heat_set", heat), true);
        }
        return targets.size();
    }

    private static int addHeatSelf(CommandContext<ServerCommandSource> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        int amount = IntegerArgumentType.getInteger(context, "amount");
        ArcanaServerState.addHeat(player, amount);
        player.sendMessage(net.minecraft.text.Text.translatable("message.arcanaworld.heat_added", amount), true);
        return 1;
    }

    private static int addHeatTargets(CommandContext<ServerCommandSource> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        int amount = IntegerArgumentType.getInteger(context, "amount");
        Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(context, "targets");
        for (ServerPlayerEntity player : targets) {
            ArcanaServerState.addHeat(player, amount);
            player.sendMessage(net.minecraft.text.Text.translatable("message.arcanaworld.heat_added", amount), true);
        }
        return targets.size();
    }

    private static int resetCooldownsTargets(CommandContext<ServerCommandSource> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(context, "targets");
        for (ServerPlayerEntity player : targets) {
            ArcanaServerState.resetCooldowns(player);
            player.sendMessage(net.minecraft.text.Text.translatable("message.arcanaworld.cooldowns_reset"), true);
        }
        return targets.size();
    }

    private static int setRealmSelf(CommandContext<ServerCommandSource> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        int realm = IntegerArgumentType.getInteger(context, "realm_index");
        ArcanaServerState.setRealm(player, realm, 1.0f);
        player.sendMessage(net.minecraft.text.Text.translatable("message.arcanaworld.breakthrough_success", realm + 1), true);
        return 1;
    }
}
