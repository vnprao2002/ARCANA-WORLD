package com.arcanaworld.mixin;

import com.arcanaworld.combat.*;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

/** Adjust only this spell's armor argument; never mutate or synchronize the victim's armor equipment. */
@Mixin(LivingEntity.class)
abstract class SpellArmorMixin {
    @ModifyArg(method="applyArmorToDamage",at=@At(value="INVOKE",target="Lnet/minecraft/entity/DamageUtil;getDamageLeft(Lnet/minecraft/entity/LivingEntity;FLnet/minecraft/entity/damage/DamageSource;FF)F"),index=3)
    private float arcanaworld$spellArmor(float armor,@Local(argsOnly=true) DamageSource source){
        if(!(source instanceof SpellDamage spell))return armor;
        var self=(LivingEntity)(Object)this;double corrosion=0;
        var effect=self.getStatusEffect(ControlEffects.entry(StatusKey.ACID_CORROSION));
        if(effect!=null)corrosion=Math.min(.15,(effect.getAmplifier()+1)/100d);
        double combined=CombatCaps.armorPenetration(corrosion,spell.armorPenetration());
        // Native armor already includes Acid's attribute modifier; add the remaining reduction once.
        double preciseArmor=self.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ARMOR);
        return (float)(preciseArmor*(1-combined)/(1-corrosion));
    }
}
