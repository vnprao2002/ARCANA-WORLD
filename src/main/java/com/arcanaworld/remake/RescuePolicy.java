package com.arcanaworld.remake;
import java.util.*;

/** Pure final-health-damage policy; platform hook and Phoenix eligibility remain explicit integration gates. */
public final class RescuePolicy {
    public enum Source { NONE, LIGHT, LAST_STAND, PHOENIX, TOTEM }
    public static Source resolve(PlayerStore store,UUID player,double health,double finalHealthDamage,boolean bypass,
                                 boolean lastStand,boolean phoenixEligible,boolean vanillaTotemEligible){
        if(!Double.isFinite(health)||!Double.isFinite(finalHealthDamage)||health<=0||finalHealthDamage<0)throw new IllegalArgumentException();
        if(bypass||finalHealthDamage<health||!store.ready(player,"rescue:grace"))return Source.NONE;
        Source source=Source.NONE;
        if(store.view(player).activeSchool().equals("arcanaworld:light")&&store.ready(player,"rescue:light"))source=Source.LIGHT;
        else if(lastStand&&store.ready(player,"rescue:last_stand"))source=Source.LAST_STAND;
        else if(phoenixEligible&&store.ready(player,"rescue:phoenix"))source=Source.PHOENIX;
        else if(vanillaTotemEligible)source=Source.TOTEM;
        // Selection only. Caller must atomically consume/apply the selected source then acknowledge success.
        return source;
    }
    public static void succeeded(PlayerStore store,UUID player,Source source){
        if(source==Source.NONE)throw new IllegalArgumentException();
        store.cooldown(player,"rescue:grace",200);
        switch(source){case LIGHT->store.cooldown(player,"rescue:light",18000);case LAST_STAND->store.cooldown(player,"rescue:last_stand",3600);
            case PHOENIX->store.cooldown(player,"rescue:phoenix",18000);default->{}}
    }
    private RescuePolicy(){}
}
