package com.arcanaworld.combat;

/** Shield-only amplification and capped mitigation; health damage never inherits shield multipliers. */
public final class DamageBudget {
    public record Absorption(double shieldSpent,double healthDamage){}
    private DamageBudget(){}
    public static double scaled(double base,double masteryBonus,double allowedMultiplier){
        if(!Double.isFinite(base)||base<0||!Double.isFinite(masteryBonus)||masteryBonus<0||masteryBonus>.20
            ||!Double.isFinite(allowedMultiplier)||allowedMultiplier<0)throw new IllegalArgumentException("Invalid damage budget");
        return base*(1+masteryBonus)*allowedMultiplier;
    }
    public static Absorption shield(double damage,double shield,double shieldMultiplier){
        if(!Double.isFinite(damage)||damage<0||!Double.isFinite(shield)||shield<0||!Double.isFinite(shieldMultiplier)||shieldMultiplier<1)
            throw new IllegalArgumentException("Invalid absorption budget");
        double spent=Math.min(shield,damage*shieldMultiplier);
        return new Absorption(spent,Math.max(0,damage-spent/shieldMultiplier));
    }
    public static double mitigated(double damage,double resistance,double armorPenetration,double armor,double toughness){
        if(!Double.isFinite(damage)||damage<0||!Double.isFinite(armor)||armor<0||!Double.isFinite(toughness)||toughness<0)
            throw new IllegalArgumentException("Invalid mitigation");
        double effectiveArmor=armor*(1-CombatCaps.armorPenetration(armorPenetration));
        double absorbed=Math.clamp(effectiveArmor-damage/(2+toughness/4),effectiveArmor*.2,20)/25;
        return damage*(1-absorbed)*(1-CombatCaps.damageResistance(resistance));
    }
}
