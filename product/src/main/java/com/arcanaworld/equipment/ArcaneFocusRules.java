package com.arcanaworld.equipment;

import com.arcanaworld.mana.ManaCost;

/** One slot-gated focus profile per accepted cast. No ownership or school eligibility is conferred. */
public final class ArcaneFocusRules {
    public static final double MANA_REDUCTION=.08;
    public static final double PROJECTILE_MULTIPLIER=1.10;
    public static final double MELEE_PENALTY=.10;
    public static final int TIER_THREE_DURABILITY=1200;
    public static final double DAMAGED_MELEE_MULTIPLIER=.25;

    public enum CastFocus {
        NONE(0,1),
        MAIN_HAND(MANA_REDUCTION,PROJECTILE_MULTIPLIER);

        private final double manaReduction,projectileMultiplier;
        CastFocus(double manaReduction,double projectileMultiplier){
            this.manaReduction=manaReduction;
            this.projectileMultiplier=projectileMultiplier;
        }
        public int manaCost(int base,double otherReduction){
            return ManaCost.effective(base,otherReduction+manaReduction);
        }
        public double projectileSpeed(double baseline){
            if(!Double.isFinite(baseline)||baseline<=0)throw new IllegalArgumentException("Invalid projectile speed");
            return baseline*projectileMultiplier;
        }
    }

    private ArcaneFocusRules(){}

    /** Only the main hand is eligible; offhand/backpack copies cannot add or duplicate the modifier. */
    public static CastFocus snapshot(boolean mainHandFocus,int damage,int maxDamage){
        return mainHandFocus&&!damaged(damage,maxDamage)?CastFocus.MAIN_HAND:CastFocus.NONE;
    }

    public static boolean damaged(int damage,int maxDamage){
        return maxDamage<2||damage>=maxDamage-1;
    }

    /** Values are damage used, not durability left. Never ask vanilla to break the stack. */
    public static int damageAfterOrdinaryHit(int damage,int maxDamage,int rolledWear){
        if(damage<0||maxDamage<2)throw new IllegalArgumentException("Invalid focus durability");
        int remainingFloor=maxDamage-1;
        return Math.min(remainingFloor,Math.min(damage,remainingFloor)+Math.clamp(rolledWear,0,1));
    }
}
