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
        com.arcanaworld.magic.SpellPassives.beforeEnemyDamage(target,source);
        double reduction=CombatConditions.amount(target,CombatConditions.Kind.RESISTANCE)+com.arcanaworld.magic.SpellPassives.physicalResistance(target,source);
        if(source.isIn(DamageTypeTags.IS_PROJECTILE))reduction+=CombatConditions.amount(target,CombatConditions.Kind.PROJECTILE_RESISTANCE);
        if(reduction>0&&!source.isIn(DamageTypeTags.BYPASSES_RESISTANCE)){
            var effect=target.getStatusEffect(StatusEffects.RESISTANCE);double nativeReduction=effect==null?0:Math.min(1,.2*(effect.getAmplifier()+1));
            if(nativeReduction<1)amount*= (float)((1-CombatCaps.damageResistance(nativeReduction,reduction))/(1-nativeReduction));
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
