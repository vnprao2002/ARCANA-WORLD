package com.arcanaworld.server;

import com.arcanaworld.skill.ArcanaSkill;
import com.arcanaworld.skill.SkillRegistry;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Collection;

/** Guard reflect, counter windows, and Thermal Edge melee imbuement — invoked from the damage mixin. */
public final class FireCombatHooks {
    private FireCombatHooks() {
    }

    public static float modifyDamage(LivingEntity victim, DamageSource source, float amount) {
        if (amount <= 0) {
            return amount;
        }
        // 1. Outgoing melee attack from a player with Thermal Edge active:
        //    - Imbues weapon with fire (+25% melee damage, ignites target, applies Burn III)
        //    - If weapon already has Fire Aspect / Flame enchantment, amplifies burn to Tier V + bonus true fire damage
        if (source.getAttacker() instanceof ServerPlayerEntity attacker
                && victim != attacker
                && source.isOf(net.minecraft.entity.damage.DamageTypes.PLAYER_ATTACK)
                && ArcanaServerState.hasWeaponBuff(attacker)) {
            int fireEnchLevel = getFireEnchantLevel(attacker.getMainHandStack());
            if (fireEnchLevel > 0) {
                amount *= 1.35f + (0.10f * fireEnchLevel);
                victim.setOnFireFor(8 + fireEnchLevel * 4);
                ArcanaServerState.applyBurn(attacker, victim, Math.min(6, 4 + fireEnchLevel));
            } else {
                amount *= 1.25f;
                victim.setOnFireFor(5);
                ArcanaServerState.applyBurn(attacker, victim, 3);
            }
            ArcanaServerState.sendVfx(attacker, SkillRegistry.THERMAL_EDGE, "impact",
                    victim.getPos().add(0, victim.getHeight() * 0.5, 0),
                    attacker.getRotationVec(1.0f), 1.9f, 16, victim.getId());
        }

        // 2. Incoming damage on a player with Guard / Mantle / Counter Window active
        if (!(victim instanceof ServerPlayerEntity player)) {
            return amount;
        }
        Collection<ArcanaServerState.GuardState> guards = ArcanaServerState.activeGuards(player);
        float totalReduction = 0.0f;
        for (ArcanaServerState.GuardState g : guards) {
            totalReduction += g.damageReduction();
        }
        if (totalReduction > 0.0f) {
            // Bounded additive cap at 60% damage reduction when stacking Flame Guard + Inferno Mantle
            amount *= 1.0f - Math.min(0.60f, totalReduction);
        }

        ArcanaServerState.CounterWindow counter = ArcanaServerState.counterWindow(player);
        if (counter != null) {
            amount *= 0.8f;
        }
        if (counter != null && amount > 0 && source.getAttacker() instanceof LivingEntity attacker) {
            ArcanaServerState.clearCounter(player);
            FireSkillEngine.triggerCounterBurst(player, counter.skill(), player.getPos());
            if (!com.arcanaworld.skill.SkillGeometry.inSphere(attacker.getPos().subtract(player.getPos()),
                    SkillRegistry.tuning(counter.skill()).radius())) {
                FireSkillEngine.applyHit(player, counter.skill(), attacker,
                        SkillRegistry.tuning(counter.skill()).damageHearts(), false);
            }
        } else if (!guards.isEmpty() && amount > 0 && source.getAttacker() instanceof LivingEntity attacker) {
            // Trigger reflection from the strongest active guard that still has reflection charges
            ArcanaServerState.GuardState bestReflect = null;
            for (ArcanaServerState.GuardState g : guards) {
                if (g.reflectsRemaining() > 0) {
                    if (bestReflect == null || g.skill().tier() > bestReflect.skill().tier()) {
                        bestReflect = g;
                    }
                }
            }
            if (bestReflect != null) {
                bestReflect.consumeReflect();
                ArcanaSkill reflectSkill = bestReflect.skill();
                float reflectDamage = SkillRegistry.tuning(reflectSkill).damageHearts();
                FireSkillEngine.applyHit(player, reflectSkill, attacker, reflectDamage, false);
                attacker.setOnFireFor(4);
                ArcanaServerState.sendVfx(player, reflectSkill, "impact",
                        attacker.getPos().add(0, attacker.getHeight() * 0.5, 0),
                        attacker.getPos().subtract(player.getPos()).normalize(),
                        reflectSkill.tier() >= 5 ? 2.4f : 1.7f, 16, attacker.getId());
            }
        }
        return Math.max(0, amount);
    }

    private static int getFireEnchantLevel(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        ItemEnchantmentsComponent enchantments = stack.getEnchantments();
        int maxLevel = 0;
        for (RegistryEntry<Enchantment> entry : enchantments.getEnchantments()) {
            if (entry.matchesKey(Enchantments.FIRE_ASPECT) || entry.matchesKey(Enchantments.FLAME)) {
                maxLevel = Math.max(maxLevel, enchantments.getLevel(entry));
            }
        }
        return maxLevel;
    }
}
