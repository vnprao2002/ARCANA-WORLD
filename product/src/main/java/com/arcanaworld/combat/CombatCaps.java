package com.arcanaworld.combat;

/** File04 §2: combine contributions once, then clamp at the shared domain boundary. */
public final class CombatCaps {
    private CombatCaps(){}
    public static double sum(double cap,double... contributions){double total=0;for(double value:contributions){
        if(!Double.isFinite(value)||value<0)throw new IllegalArgumentException("Invalid modifier");total+=value;
    }return Math.min(cap,total);}
    public static double armorPenetration(double... values){return sum(.40,values);}
    public static double damageResistance(double... values){return sum(.75,values);}
    public static int cooldown(int base,double... reductions){
        if(base<1)throw new IllegalArgumentException("Cooldown must be positive");
        return Math.max(1,(int)Math.ceil(base*(1-sum(.35,reductions))));
    }
}
