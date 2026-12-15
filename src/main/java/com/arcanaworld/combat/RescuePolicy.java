package com.arcanaworld.combat;
import com.arcanaworld.player.PlayerStateStore;
import java.util.*;

/** Pure final-health-damage policy; platform hook and Phoenix eligibility remain explicit integration gates. */
public final class RescuePolicy {
    public enum Source { NONE, LIGHT, PHOENIX, TOTEM }
    public static Source resolve(PlayerStateStore store,UUID player,double health,double finalHealthDamage,boolean bypass,
                                 boolean phoenixEligible,boolean vanillaTotemEligible){
        if(!Double.isFinite(health)||!Double.isFinite(finalHealthDamage)||health<=0||finalHealthDamage<0)throw new IllegalArgumentException();
        if(bypass||finalHealthDamage<health||!store.ready(player,"rescue:grace"))return Source.NONE;
        Source source=Source.NONE;
        if(store.view(player).activeSchool().equals("arcanaworld:light")&&store.ready(player,"rescue:light"))source=Source.LIGHT;
        else if(phoenixEligible&&store.ready(player,"rescue:phoenix"))source=Source.PHOENIX;
        else if(vanillaTotemEligible)source=Source.TOTEM;
        // Selection only. Caller must atomically consume/apply the selected source then acknowledge success.
        return source;
    }
    public static void succeeded(PlayerStateStore store,UUID player,Source source){
        if(source==Source.NONE)throw new IllegalArgumentException();
        store.cooldown(player,"rescue:grace",200);
        switch(source){case LIGHT->store.cooldown(player,"rescue:light",18000);
            case PHOENIX->store.cooldown(player,"rescue:phoenix",18000);default->{}}
    }
    private RescuePolicy(){}
}
