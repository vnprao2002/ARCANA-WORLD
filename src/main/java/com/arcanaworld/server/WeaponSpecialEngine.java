package com.arcanaworld.server;

import com.arcanaworld.component.DualGateValidator;
import com.arcanaworld.sound.ArcanaSoundEvents;
import com.arcanaworld.sound.ArcanaSoundManager;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * OPT-P4 Server-Authoritative Slot 5 Weapon Special Engine.
 * Supports all 10 SSOT Weapon Archetypes (28 Weapons) gated by Core Realm >= 4.
 */
public final class WeaponSpecialEngine {

    public enum WeaponArchetype {
        FAST_COMBO(2.8, 4.5f, 80),
        HEAVY_IMPACT(3.2, 9.0f, 140),
        REACH_ZONING(4.4, 6.0f, 100),
        RANGED_PRECISION(18.0, 8.5f, 120),
        RANGED_BURST(10.0, 5.5f, 110),
        DEFENSIVE_COUNTER(3.0, 5.0f, 120),
        MOBILITY(3.5, 4.5f, 100),
        CROWD_CONTROL(5.0, 4.0f, 140),
        UTILITY_CAPTURE(6.0, 2.0f, 120),
        SPELL_CATALYST(8.0, 5.0f, 100);

        public final double reachMeters;
        public final float baseDamage;
        public final int cooldownTicks;

        WeaponArchetype(double reachMeters, float baseDamage, int cooldownTicks) {
            this.reachMeters = reachMeters;
            this.baseDamage = baseDamage;
            this.cooldownTicks = cooldownTicks;
        }
    }

    private static final Map<UUID, Long> COOLDOWN_UNTIL_TICK = new ConcurrentHashMap<>();

    private WeaponSpecialEngine() {}

    /** Resolves an item ID path into one of the 10 canonical Weapon Archetypes. */
    public static WeaponArchetype resolveArchetype(String itemPath) {
        if (itemPath == null || itemPath.isBlank()) {
            return WeaponArchetype.FAST_COMBO;
        }
        String p = itemPath.toLowerCase(Locale.ROOT);
        if (p.contains("greatsword") || p.contains("hammer") || p.contains("maul") || p.contains("axe")) {
            return WeaponArchetype.HEAVY_IMPACT;
        }
        if (p.contains("spear") || p.contains("halberd") || p.contains("lance") || p.contains("glaive")) {
            return WeaponArchetype.REACH_ZONING;
        }
        if (p.contains("rifle") || p.contains("sniper") || p.contains("longbow")) {
            return WeaponArchetype.RANGED_PRECISION;
        }
        if (p.contains("shotgun") || p.contains("repeater") || p.contains("blaster")) {
            return WeaponArchetype.RANGED_BURST;
        }
        if (p.contains("shield") || p.contains("aegis") || p.contains("buckler")) {
            return WeaponArchetype.DEFENSIVE_COUNTER;
        }
        if (p.contains("chakram") || p.contains("scythe") || p.contains("dash") || p.contains("rapier")) {
            return WeaponArchetype.MOBILITY;
        }
        if (p.contains("whip") || p.contains("flail") || p.contains("graviton")) {
            return WeaponArchetype.CROWD_CONTROL;
        }
        if (p.contains("net") || p.contains("snare") || p.contains("tamer")) {
            return WeaponArchetype.UTILITY_CAPTURE;
        }
        if (p.contains("staff") || p.contains("wand") || p.contains("catalyst") || p.contains("tuning_blade")) {
            return WeaponArchetype.SPELL_CATALYST;
        }
        return WeaponArchetype.FAST_COMBO;
    }

    public static boolean triggerWeaponSpecial(ServerPlayerEntity player, int coreRealm) {
        if (player == null) {
            return false;
        }
        if (!DualGateValidator.isSlotUnlockedByCoreRealm(DualGateValidator.WEAPON_SKILL_SLOT, coreRealm)) {
            player.sendMessage(Text.literal("§c[Arcana] Slot 5 Weapon Special requires Core Realm 4."), true);
            return false;
        }
        ServerWorld world = player.getServerWorld();
        long now = world.getTime();
        long readyAt = COOLDOWN_UNTIL_TICK.getOrDefault(player.getUuid(), 0L);
        if (now < readyAt) {
            long remSec = ((readyAt - now) + 19) / 20;
            player.sendMessage(Text.literal("§e[Arcana] Weapon Special on cooldown (" + remSec + "s)."), true);
            return false;
        }

        ItemStack held = player.getMainHandStack();
        Identifier itemId = Registries.ITEM.getId(held.getItem());
        WeaponArchetype archetype = resolveArchetype(itemId.getPath());

        COOLDOWN_UNTIL_TICK.put(player.getUuid(), now + archetype.cooldownTicks);
        Vec3d origin = player.getEyePos();
        Vec3d look = player.getRotationVec(1.0f).normalize();
        Vec3d center = origin.add(look.multiply(Math.min(6.0, archetype.reachMeters * 0.7)));

        List<LivingEntity> targets = world.getEntitiesByClass(
                LivingEntity.class,
                Box.of(center, archetype.reachMeters * 2.0, 3.0, archetype.reachMeters * 2.0),
                e -> e.isAlive() && e != player
        ).stream()
                .sorted(Comparator.comparingDouble(e -> e.squaredDistanceTo(center)))
                .limit(6)
                .toList();

        for (LivingEntity target : targets) {
            target.damage(player.getDamageSources().playerAttack(player), archetype.baseDamage);
            if (archetype == WeaponArchetype.CROWD_CONTROL || archetype == WeaponArchetype.HEAVY_IMPACT) {
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 1));
            }
        }

        if (archetype == WeaponArchetype.DEFENSIVE_COUNTER) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 30, 1));
        } else if (archetype == WeaponArchetype.MOBILITY) {
            Vec3d dash = player.getVelocity().add(look.multiply(0.85));
            player.setVelocity(dash.x, Math.max(0.15, dash.y), dash.z);
            player.velocityModified = true;
        }

        ArcanaSoundManager.playStage(world, player.getPos(), "metal", ArcanaSoundEvents.SoundStage.CAST, 1.0f);
        if (!targets.isEmpty()) {
            ArcanaSoundManager.playStage(world, center, "metal", ArcanaSoundEvents.SoundStage.IMPACT, 1.05f);
        }
        return true;
    }

    public static void clearCooldown(UUID playerId) {
        if (playerId != null) {
            COOLDOWN_UNTIL_TICK.remove(playerId);
        }
    }
}
