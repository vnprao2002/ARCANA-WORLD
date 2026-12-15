package com.arcanaworld.client.input;

import com.arcanaworld.client.ArcanaClientState;
import com.arcanaworld.network.CastSkillPayload;
import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.CastTargetContext;
import com.arcanaworld.skill.SkillRegistry;
import com.arcanaworld.skill.SkillTuning;
import com.arcanaworld.sound.ArcanaSoundEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Client skill input handler with Hold-to-Preview AoE Indicator & Release-to-Cast.
 * Ray/Projectile skills cast immediately on press; all other skills display an active
 * 3D targeting preview while the key is held and cast when the key is released.
 */
public final class SkillInputHandler {
    private static int activePreviewSlot = -1;
    private static ArcanaSkill activePreviewSkill = null;

    private SkillInputHandler() {
    }

    public static ArcanaSkill activePreviewSkill() {
        return activePreviewSkill;
    }

    public static int activePreviewSlot() {
        return activePreviewSlot;
    }

    public static boolean isInstantRayOrProjectile(ArcanaSkill skill) {
        if (skill == null) {
            return true;
        }
        return switch (skill.behaviorKey()) {
            case "fire_projectile_single", "fire_projectile_precision",
                 "fire_projectile_volley", "fire_mark_detonate",
                 "water_projectile", "water_projectile_pierce", "water_projectile_splash",
                 "water_crescent_wave", "water_dragon_trajectory", "earth_projectile" -> true;
            default -> false;
        };
    }

    public static void beginHoldOrCast(MinecraftClient client, int slot) {
        if (client.player == null) {
            return;
        }
        ArcanaClientState state = ArcanaClientState.get();
        if (!state.isRegistered()) {
            client.player.sendMessage(Text.literal("§c[Arcana] Channeling failed: You must formally register with an organization before casting magic."), true);
            return;
        }
        if (!com.arcanaworld.component.DualGateValidator.isSlotUnlockedByCoreRealm(slot, state.getCoreRealm())) {
            client.player.sendMessage(Text.literal("§c[Arcana] Slot " + (slot + 1) + " is locked by Dual-Gate (higher Core Realm required)."), true);
            return;
        }
        if (slot == com.arcanaworld.component.DualGateValidator.WEAPON_SKILL_SLOT) {
            activateWeaponSpecial(client);
            return;
        }
        ArcanaSkill skill = state.loadout().get(slot);
        if (skill == null) {
            client.player.sendMessage(Text.translatable("message.arcanaworld.skill_empty"), true);
            return;
        }
        if (isEarlyLawOfFlameRelease(skill)) {
            activate(client, slot);
            return;
        }
        if (!canActivate(client, skill, true)) {
            return;
        }
        if (isInstantRayOrProjectile(skill)) {
            activate(client, slot);
        } else {
            activePreviewSlot = slot;
            activePreviewSkill = skill;
        }
    }

    public static void releaseHold(MinecraftClient client, int slot) {
        if (activePreviewSlot == slot && activePreviewSkill != null) {
            activePreviewSlot = -1;
            activePreviewSkill = null;
            activate(client, slot);
        }
    }

    public static void cancelHold() {
        activePreviewSlot = -1;
        activePreviewSkill = null;
    }

    /**
     * Computes the exact world-space ground target position for a ground-targeted skill on the client,
     * matching both the 3D hold-preview renderer and the server's ground targeting logic.
     */
    public static Vec3d computeClientGroundTarget(MinecraftClient client, ArcanaSkill skill, Vec3d playerPos, Vec3d flatLook) {
        if (client.player == null || client.world == null) return playerPos;
        return com.arcanaworld.skill.SkillGeometry.groundTarget(client.player, skill,
                client.player.getRotationVec(1.0f)).orElse(null);
    }
    private static boolean isEarlyLawOfFlameRelease(ArcanaSkill skill) {
        return skill != null
                && "fire_heat_control_release".equals(skill.behaviorKey())
                && ArcanaClientState.get().hasActiveBuff("law_of_flame");
    }

    private static boolean canActivate(MinecraftClient client, ArcanaSkill skill, boolean notify) {
        if (isEarlyLawOfFlameRelease(skill)) {
            return true;
        }
        ArcanaClientState state = ArcanaClientState.get();
        boolean creative = client.player.isCreative();
        if (state.isOnCooldown(skill)) {
            if (notify) {
                client.player.sendMessage(
                        Text.translatable("message.arcanaworld.skill_cooldown", (state.cooldownRemaining(skill) + 19) / 20),
                        true
                );
            }
            return false;
        }
        if (!creative && !state.canPay(skill)) {
            state.triggerLowManaFlash();
            client.player.playSound(ArcanaSoundEvents.UI_MANA_DEPLETED, 0.7f, 0.9f);
            if (notify) {
                client.player.sendMessage(
                        Text.translatable("message.arcanaworld.mana_insufficient", skill.manaCost()),
                        true
                );
            }
            return false;
        }
        int requiredHeat = Math.max(skill.minimumHeat(), skill.heatCost());
        if (!creative && state.heat() < requiredHeat) {
            if (notify) {
                client.player.sendMessage(
                        Text.translatable("message.arcanaworld.heat_insufficient", requiredHeat),
                        true
                );
            }
            return false;
        }
        return true;
    }

    public static void activate(MinecraftClient client, int slot) {
        if (client.player == null) {
            return;
        }

        ArcanaSkill skill = ArcanaClientState.get().loadout().get(slot);
        if (skill == null) {
            client.player.sendMessage(Text.translatable("message.arcanaworld.skill_empty"), true);
            return;
        }
        if (!canActivate(client, skill, true)) {
            return;
        }

        ArcanaClientState state = ArcanaClientState.get();
        boolean creative = client.player.isCreative();
        boolean earlyLawRelease = isEarlyLawOfFlameRelease(skill);

        if (skill != null) {
            if (ClientPlayNetworking.canSend(CastSkillPayload.ID)) {
                Vec3d lookVec = client.player.getRotationVec(1.0f);
                Vec3d flatLook = new Vec3d(lookVec.x, 0, lookVec.z);
                if (flatLook.lengthSquared() < 1.0E-4) {
                    flatLook = new Vec3d(0, 0, 1);
                } else {
                    flatLook = flatLook.normalize();
                }
                Vec3d flatRight = new Vec3d(-flatLook.z, 0, flatLook.x);
                float fwd = client.player.input != null ? client.player.input.movementForward : 0f;
                float side = client.player.input != null ? client.player.input.movementSideways : 0f;
                Vec3d moveVec = flatLook.multiply(fwd).add(flatRight.multiply(side));
                if (moveVec.lengthSquared() > 0.01) {
                    moveVec = moveVec.normalize();
                } else {
                    moveVec = flatLook;
                }
                boolean hasGroundTarget = CastTargetContext.isGroundTargetedSkill(skill);
                Vec3d targetPos = hasGroundTarget
                        ? computeClientGroundTarget(client, skill, client.player.getPos(), flatLook)
                        : Vec3d.ZERO;
                if (targetPos == null) {
                    client.player.sendMessage(Text.literal("No solid ground at the aimed location."), true);
                    return;
                }
                if (earlyLawRelease || !"fire_heat_control_release".equals(skill.behaviorKey())) state.startCooldown(skill);
                state.triggerCombatState();
                com.arcanaworld.client.vfx.core.SkillCastPoseFeedback.beginCast(skill);
                if (skill.castTimeTicks() > 0) {
                    state.startCastBar(skill);
                }
                ClientPlayNetworking.send(new CastSkillPayload(slot, lookVec, moveVec, hasGroundTarget, targetPos));
            } else {
                client.player.sendMessage(Text.translatable("message.arcanaworld.skill_server_unavailable"), true);
            }
        }
        client.player.sendMessage(Text.translatable("message.arcanaworld.skill_used", skill.name()), true);
    }

    private static void activateWeaponSpecial(MinecraftClient client) {
        if (client.player == null) {
            return;
        }
        if (ClientPlayNetworking.canSend(CastSkillPayload.ID)) {
            Vec3d lookVec = client.player.getRotationVec(1.0f);
            ArcanaClientState.get().triggerCombatState();
            ClientPlayNetworking.send(new CastSkillPayload(
                    com.arcanaworld.component.DualGateValidator.WEAPON_SKILL_SLOT,
                    lookVec, lookVec, false, Vec3d.ZERO));
        } else {
            client.player.sendMessage(Text.translatable("message.arcanaworld.skill_server_unavailable"), true);
        }
    }
}
