package com.arcanaworld.combat;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.tag.DamageTypeTags;

/** After armor/effects → mod resistance → tether → custom shields → native absorption → HP. */
public final class DamageLayers {
    private DamageLayers(){}
    public static float afterEffects(LivingEntity target,DamageSource source,float amount){
        if(target.getWorld().isClient||amount<=0||source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY))return amount;
        double reduction=CombatConditions.amount(target,CombatConditions.Kind.RESISTANCE)+com.arcanaworld.magic.SpellPassives.physicalResistance(target,source)
            +com.arcanaworld.magic.SpellPassives.braceReduction(target,source,amount);
        double projectile=source.isIn(DamageTypeTags.IS_PROJECTILE)?CombatConditions.amount(target,CombatConditions.Kind.PROJECTILE_RESISTANCE):0;
        if(reduction+projectile>0&&!source.isIn(DamageTypeTags.BYPASSES_RESISTANCE)){
            var effect=target.getStatusEffect(StatusEffects.RESISTANCE);double nativeReduction=effect==null?0:Math.min(1,.2*(effect.getAmplifier()+1));
            if(nativeReduction<1){
                double combined=CombatCaps.damageResistance(nativeReduction,reduction,projectile);
                if(projectile>0&&combined>CombatCaps.damageResistance(nativeReduction,reduction))
                    com.arcanaworld.magic.SpellRuntime.soundBarrierMitigated(target,source);
                amount*= (float)((1-combined)/(1-nativeReduction));
            }
        }
        amount=com.arcanaworld.magic.SpellLinks.redirect(target,source,amount);
        return CombatConditions.shield(target,amount,source);
    }
    public static float equivalentAbsorption(float actual,DamageSource source){return source instanceof SpellDamage spell&&!source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)?(float)(actual/spell.absorptionMultiplier()):actual;}
    public static float remainingAbsorption(LivingEntity target,float proposed,DamageSource source){
        if(!(source instanceof SpellDamage spell)||source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY))return proposed;
        float actual=target.getAbsorptionAmount();return Math.max(0,actual-(float)((actual-proposed)*spell.absorptionMultiplier()));
    }
}
