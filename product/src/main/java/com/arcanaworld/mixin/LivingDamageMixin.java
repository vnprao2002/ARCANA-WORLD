package com.arcanaworld.mixin;

import com.arcanaworld.equipment.ArcaneFocusContent;
import com.arcanaworld.equipment.SpearCombat;
import com.arcanaworld.combat.ElementalResistance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Applies weapon-specific input damage before the normal armor/damage path. */
@Mixin(LivingEntity.class)
abstract class LivingDamageMixin {
    @ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float arcanaworld$scaleWeaponDamage(float amount, DamageSource source, float originalAmount) {
        var target=(LivingEntity)(Object)this;
        float melee=ArcaneFocusContent.scaleDamagedMelee(source,SpearCombat.scaleDamage(target,source,amount));
        return ElementalResistance.scale(target,source,com.arcanaworld.magic.SpellPassives.fallDamage(target,source,melee));
    }
}
