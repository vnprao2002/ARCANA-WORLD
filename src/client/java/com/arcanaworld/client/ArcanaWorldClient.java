package com.arcanaworld.client;
import com.arcanaworld.runtime.ArcanaRuntime;

import com.arcanaworld.ArcanaWorld;
import com.arcanaworld.client.gui.ArcanaHubScreen;
import com.arcanaworld.client.gui.ArcanaProgressionScreen;
import com.arcanaworld.client.gui.SkillSelectionScreen;
import com.arcanaworld.client.gui.CultivationScreen;
import com.arcanaworld.client.hud.ArcanaHudOverlay;
import com.arcanaworld.client.hud.RadialSchoolWheelScreen;
import com.arcanaworld.client.input.SkillInputHandler;
import com.arcanaworld.network.ArcanaStatePayload;
import com.arcanaworld.network.BossTelegraphS2CPayload;
import com.arcanaworld.network.FireVfxPayload;
import com.arcanaworld.network.SyncProgressionS2CPayload;
import com.arcanaworld.network.TogglePassiveStancePayload;
import com.arcanaworld.client.vfx.FireClientVfxRenderer;
import com.arcanaworld.client.vfx.WaterClientVfxRenderer;
import com.arcanaworld.client.vfx.core.VfxPerformanceConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class ArcanaWorldClient implements ClientModInitializer {
    public static final String CATEGORY = "category.arcanaworld";
    public static KeyBinding OPEN_PROGRESSION;
    public static KeyBinding KEY_SLOT_1;
    public static KeyBinding KEY_SLOT_2;
    public static KeyBinding KEY_SLOT_3;
    public static KeyBinding KEY_SLOT_4;
    public static KeyBinding KEY_SLOT_5;
    public static KeyBinding KEY_TOGGLE_STANCE;
    public static KeyBinding KEY_RADIAL_WHEEL;

    @Override
    public void onInitializeClient() {
        if (com.arcanaworld.runtime.ArcanaRuntime.enabled()) {
            RuntimeProtocolClient.initialize();
            com.arcanaworld.client.gui.InterfaceClient.initialize();
            com.arcanaworld.client.vfx.SpellVisualClient.initialize();
            com.arcanaworld.client.render.CombatItemModels.initialize();
            com.arcanaworld.client.render.CreatureRenderers.initialize();
            com.arcanaworld.client.gui.CombatControls.initialize();
            return;
        }
        VfxPerformanceConfig.load(MinecraftClient.getInstance());
        OPEN_PROGRESSION = registerKey("key.arcanaworld.open_progression", GLFW.GLFW_KEY_H);
        // Defaults per 09_IMPLEMENTATION_TASK_TRACKER.md TASK-P11-01 / TBD-02-04:
        // Q, R, F, Z = spell slots 1-4; C = weapon arcana; V = manual stance toggle.
        KEY_SLOT_1 = registerKey("key.arcanaworld.slot_1", GLFW.GLFW_KEY_Q);
        KEY_SLOT_2 = registerKey("key.arcanaworld.slot_2", GLFW.GLFW_KEY_R);
        KEY_SLOT_3 = registerKey("key.arcanaworld.slot_3", GLFW.GLFW_KEY_F);
        KEY_SLOT_4 = registerKey("key.arcanaworld.slot_4", GLFW.GLFW_KEY_Z);
        KEY_SLOT_5 = registerKey("key.arcanaworld.slot_5", GLFW.GLFW_KEY_C);
        KEY_TOGGLE_STANCE = registerKey("key.arcanaworld.toggle_passive_stance", GLFW.GLFW_KEY_V);
        KEY_RADIAL_WHEEL = registerKey("key.arcanaworld.radial_school_wheel", GLFW.GLFW_KEY_G);

        ClientPlayNetworking.registerGlobalReceiver(SyncProgressionS2CPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    ArcanaClientState.get().applyProgressionSync(payload);
                    if (context.client().currentScreen instanceof ArcanaProgressionScreen) {
                        context.client().setScreen(new ArcanaProgressionScreen());
                    }
                }));

        ClientPlayNetworking.registerGlobalReceiver(com.arcanaworld.network.OpenOrganizationNpcS2CPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    context.client().setScreen(new com.arcanaworld.client.gui.ArcanaOrganizationNpcScreen(payload));
                }));

        ClientPlayNetworking.registerGlobalReceiver(ArcanaStatePayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    ArcanaClientState state = ArcanaClientState.get();
                    state.applyServerSync(payload);
                    FireClientVfxRenderer.syncActiveBuffs(payload.activeBuffIds());
                }));
        ClientPlayNetworking.registerGlobalReceiver(FireVfxPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    if (context.client().world != null) {
                        long now = context.client().world.getTime();
                        if (com.arcanaworld.client.vfx.core.VfxLifecycleManager.accept(payload, now)) {
                            return;
                        }
                        var skill = com.arcanaworld.skill.SkillRegistry.get(payload.skillId());
                        String behavior = skill != null ? skill.behaviorKey() : null;
                        if (behavior != null && behavior.startsWith("universal_")) {
                            // All 68 canonical SSOT skills use the shared cinematic pipeline
                            // until per-skill renderers are registered in Phase 4.
                            com.arcanaworld.client.vfx.UniversalCinematicVfxRenderer.accept(payload, now);
                        } else if (skill != null && skill.isWater()) {
                            WaterClientVfxRenderer.accept(payload, now);
                        } else if (skill != null && !skill.isFire()) {
                            com.arcanaworld.client.vfx.UniversalCinematicVfxRenderer.accept(payload, now);
                        } else {
                            FireClientVfxRenderer.accept(payload, now);
                        }
                    }
                }));
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                client.execute(() -> {
                    if (!ArcanaClientState.get().loadout().toIdList().stream().allMatch(String::isEmpty)) {
                        ArcanaClientState.get().sendLoadoutToServer();
                    }
                }));
        ClientPlayNetworking.registerGlobalReceiver(BossTelegraphS2CPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    if (context.client().world != null) {
                        com.arcanaworld.client.vfx.BossTelegraphRenderer.accept(
                                payload, context.client().world.getTime());
                    }
                }));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                client.execute(() -> {
                    ArcanaClientState.get().resetOnDisconnect();
                    com.arcanaworld.client.vfx.core.VfxLifecycleManager.clearAll();
                    FireClientVfxRenderer.clear();
                    WaterClientVfxRenderer.clear();
                    com.arcanaworld.client.vfx.UniversalCinematicVfxRenderer.clear();
                    com.arcanaworld.client.vfx.BossTelegraphRenderer.clear();
                }));
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(
                new SimpleSynchronousResourceReloadListener() {
                    @Override
                    public Identifier getFabricId() {
                        return Identifier.of(ArcanaWorld.MOD_ID, "vfx_lifecycle_cleanup");
                    }

                    @Override
                    public void reload(ResourceManager manager) {
                        VfxPerformanceConfig.reload(MinecraftClient.getInstance());
                        com.arcanaworld.client.vfx.core.VfxLifecycleManager.clearAll();
                        FireClientVfxRenderer.clear();
                        WaterClientVfxRenderer.clear();
                        com.arcanaworld.client.vfx.UniversalCinematicVfxRenderer.clear();
                        com.arcanaworld.client.vfx.BossTelegraphRenderer.clear();
                    }
                });
        WorldRenderEvents.AFTER_ENTITIES.register(com.arcanaworld.client.vfx.core.VfxLifecycleManager::render);
        WorldRenderEvents.AFTER_ENTITIES.register(FireClientVfxRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(WaterClientVfxRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(com.arcanaworld.client.vfx.UniversalCinematicVfxRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(com.arcanaworld.client.vfx.BossTelegraphRenderer::render);

        // OPT-P2 Combat HUD Overlay (replaces legacy Heat/Flow HUD)
        HudRenderCallback.EVENT.register(ArcanaHudOverlay::render);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && client.world != null) {
                ArcanaClientState.get().tick();
            }
            com.arcanaworld.client.vfx.core.SkillCastPoseFeedback.tick(client);
            com.arcanaworld.client.qa.VisualQaRunner.tick(client);
            handleInput(client);
        });
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                com.arcanaworld.entity.ArcanaEntityRegistry.ARCANA_NPC,
                com.arcanaworld.client.render.ArcanaNpcRenderer::new
        );
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                com.arcanaworld.entity.ArcanaEntityRegistry.EMBER_ZOMBIE,
                com.arcanaworld.client.render.ArcanaMobRenderer::new
        );
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                com.arcanaworld.entity.ArcanaEntityRegistry.STORM_SKELETON,
                com.arcanaworld.client.render.ArcanaMobRenderer::new
        );
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                com.arcanaworld.entity.ArcanaEntityRegistry.CAUSTIC_SPIDER,
                com.arcanaworld.client.render.ArcanaMobRenderer::new
        );
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                com.arcanaworld.entity.ArcanaEntityRegistry.TERRAN_HUSK,
                com.arcanaworld.client.render.ArcanaMobRenderer::new
        );
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                com.arcanaworld.entity.ArcanaEntityRegistry.VOID_STALKER,
                com.arcanaworld.client.render.ArcanaBossRenderer::new
        );
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                com.arcanaworld.entity.ArcanaEntityRegistry.FLAME_SERPENT_SOVEREIGN,
                com.arcanaworld.client.render.ArcanaBossRenderer::new
        );
        net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(
                com.arcanaworld.entity.ArcanaEntityRegistry.ENTROPY_SOVEREIGN,
                com.arcanaworld.client.render.ArcanaBossRenderer::new
        );

        com.arcanaworld.item.ArcanaIdCardItem.CLIENT_OPENER = stack ->
                MinecraftClient.getInstance().setScreen(new com.arcanaworld.client.gui.ArcanaIdCardScreen(stack));

        com.arcanaworld.client.vfx.schools.CanonicalSkillVfxRegistry.registerAll();

        ArcanaWorld.LOGGER.info("Arcana World client foundation initialized");
    }

    private static KeyBinding registerKey(String translationKey, int keyCode) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                translationKey,
                InputUtil.Type.KEYSYM,
                keyCode,
                CATEGORY
        ));
    }

    private static void handleInput(MinecraftClient client) {
        if (OPEN_PROGRESSION != null && OPEN_PROGRESSION.wasPressed()) {
            if (client.currentScreen == null) {
                SkillInputHandler.cancelHold();
                client.setScreen(new ArcanaProgressionScreen());
            }
        }

        if (client.currentScreen == null && client.player != null) {
            if (KEY_SLOT_1 != null && KEY_SLOT_1.wasPressed()) {
                SkillInputHandler.beginHoldOrCast(client, 0);
            } else if (KEY_SLOT_1 != null && !KEY_SLOT_1.isPressed() && SkillInputHandler.activePreviewSlot() == 0) {
                SkillInputHandler.releaseHold(client, 0);
            }

            if (KEY_SLOT_2 != null && KEY_SLOT_2.wasPressed()) {
                SkillInputHandler.beginHoldOrCast(client, 1);
            } else if (KEY_SLOT_2 != null && !KEY_SLOT_2.isPressed() && SkillInputHandler.activePreviewSlot() == 1) {
                SkillInputHandler.releaseHold(client, 1);
            }

            if (KEY_SLOT_3 != null && KEY_SLOT_3.wasPressed()) {
                SkillInputHandler.beginHoldOrCast(client, 2);
            } else if (KEY_SLOT_3 != null && !KEY_SLOT_3.isPressed() && SkillInputHandler.activePreviewSlot() == 2) {
                SkillInputHandler.releaseHold(client, 2);
            }

            if (KEY_SLOT_4 != null && KEY_SLOT_4.wasPressed()) {
                SkillInputHandler.beginHoldOrCast(client, 3);
            } else if (KEY_SLOT_4 != null && !KEY_SLOT_4.isPressed() && SkillInputHandler.activePreviewSlot() == 3) {
                SkillInputHandler.releaseHold(client, 3);
            }

            if (KEY_SLOT_5 != null && KEY_SLOT_5.wasPressed()) {
                SkillInputHandler.beginHoldOrCast(client, 4);
            } else if (KEY_SLOT_5 != null && !KEY_SLOT_5.isPressed() && SkillInputHandler.activePreviewSlot() == 4) {
                SkillInputHandler.releaseHold(client, 4);
            }

            if (KEY_TOGGLE_STANCE != null && KEY_TOGGLE_STANCE.wasPressed()
                    && ClientPlayNetworking.canSend(TogglePassiveStancePayload.ID)) {
                ClientPlayNetworking.send(new TogglePassiveStancePayload((byte) 1));
            }

            if (KEY_RADIAL_WHEEL != null && KEY_RADIAL_WHEEL.isPressed()
                    && ArcanaClientState.get().isRegistered()) {
                SkillInputHandler.cancelHold();
                client.setScreen(new RadialSchoolWheelScreen());
            }
        }
    }
}
