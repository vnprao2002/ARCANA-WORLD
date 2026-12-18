package com.arcanaworld.mixin;

import com.arcanaworld.equipment.SpearCombat;
import com.arcanaworld.combat.ElementalResistance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Changes only spear melee input damage; the normal armor/damage path remains authoritative. */
@Mixin(LivingEntity.class)
abstract class LivingDamageMixin {
    @ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float arcanaworld$scaleSpearDamage(float amount, DamageSource source, float originalAmount) {
        var target=(LivingEntity)(Object)this;
        return ElementalResistance.scale(target,source,com.arcanaworld.magic.SpellPassives.fallDamage(target,source,SpearCombat.scaleDamage(target,source,amount)));
    }
}
