package com.arcanaworld.data;

import com.google.gson.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/** Built-in sample definitions. Numeric defaults remain the official starting values. */
public record PassiveParameters(Fire fire,Gravity gravity,Ice ice,Lightning lightning) {
    public record Fire(double damagePerSecond,int durationTicks) {}
    public record Gravity(double anchorSpeed,double orbitSpeed,double knockbackMultiplier,int stanceCooldownTicks) {}
    public record Ice(double slowFraction,int durationTicks,int cooldownTicks) {}
    public record Lightning(int normalCharge,int ultimateCharge,int capacity,double damage,int targets,double radius,int cooldownTicks,int decayDelayTicks,int decayPerSecond) {}
    private static final PassiveParameters CURRENT=load();
    public static PassiveParameters current(){return CURRENT;}
    private static PassiveParameters load(){
        try(var in=PassiveParameters.class.getResourceAsStream("/passive_effects.json")){
            if(in==null)throw new IllegalStateException("Missing passive sample definitions");
            return parse(JsonParser.parseReader(new InputStreamReader(in,StandardCharsets.UTF_8)).getAsJsonObject());
        }catch(java.io.IOException e){throw new IllegalStateException(e);}
    }
    public static PassiveParameters parse(JsonObject root){
        if(!root.keySet().equals(Set.of("arcanaworld:fire_ember_affinity","arcanaworld:gravity_polarity","arcanaworld:ice_frost_reaction","arcanaworld:lightning_voltage_reservoir")))throw new IllegalArgumentException("Exactly four sample definitions required");
        var f=root.getAsJsonObject("arcanaworld:fire_ember_affinity");var g=root.getAsJsonObject("arcanaworld:gravity_polarity");var i=root.getAsJsonObject("arcanaworld:ice_frost_reaction");var l=root.getAsJsonObject("arcanaworld:lightning_voltage_reservoir");
        return new PassiveParameters(new Fire(n(f,"damage_per_second",.01,100),integer(f,"duration_ticks",20,100)),
            new Gravity(n(g,"anchor_speed",-.35,0),n(g,"orbit_speed",0,.35),n(g,"knockback_multiplier",0,1),integer(g,"stance_cooldown_ticks",140,140)),
            new Ice(n(i,"slow_fraction",0,.75),integer(i,"duration_ticks",1,100),integer(i,"cooldown_ticks",1,18000)),
            new Lightning(integer(l,"normal_charge",1,100),integer(l,"ultimate_charge",1,100),integer(l,"capacity",100,100),n(l,"damage",.01,100),integer(l,"targets",1,3),n(l,"radius",.1,4),integer(l,"cooldown_ticks",1,18000),integer(l,"decay_delay_ticks",1,1200),integer(l,"decay_per_second",1,100)));
    }
    private static double n(JsonObject j,String key,double min,double max){return ContentCatalog.number(j,key,min,max);}
    private static int integer(JsonObject j,String key,int min,int max){return ContentCatalog.integer(j,key,min,max);}
}
