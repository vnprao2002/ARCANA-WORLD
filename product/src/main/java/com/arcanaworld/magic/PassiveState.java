package com.arcanaworld.magic;

/** Persisted per school. Death/school changes reset mode/charge without erasing ICDs. */
public record PassiveState(long cooldownEnd,long stanceCooldownEnd,boolean alternate,int charge,long outOfCombatSince,long lastDecay,int entropyCycle){
    public PassiveState{if(cooldownEnd<0||stanceCooldownEnd<0||charge<0||charge>100||outOfCombatSince< -1||lastDecay<0||entropyCycle<0||entropyCycle>2)throw new IllegalArgumentException("Invalid passive state");}
    public static PassiveState fresh(){return new PassiveState(0,0,false,0,-1,0,0);}
    public PassiveState cooldown(long end){return new PassiveState(end,stanceCooldownEnd,alternate,charge,outOfCombatSince,lastDecay,entropyCycle);}
    public PassiveState charge(int next){return new PassiveState(cooldownEnd,stanceCooldownEnd,alternate,next,outOfCombatSince,lastDecay,entropyCycle);}
    public PassiveState resetStance(){return new PassiveState(cooldownEnd,stanceCooldownEnd,false,charge,outOfCombatSince,lastDecay,entropyCycle);}
    public PassiveState death(){return new PassiveState(cooldownEnd,stanceCooldownEnd,false,0,-1,lastDecay,entropyCycle);}
    public PassiveState advanceEntropy(){return new PassiveState(cooldownEnd,stanceCooldownEnd,alternate,charge,outOfCombatSince,lastDecay,(entropyCycle+1)%3);}
}
