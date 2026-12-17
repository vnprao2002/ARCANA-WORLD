package com.arcanaworld.magic;

import com.arcanaworld.progression.SchoolMastery;
import java.util.*;

/** File03 §§2/4 reducers. Inputs are server-qualified facts, never C2S-provided amounts. */
public final class PassiveRules {
    public record Target(UUID id,boolean valid,boolean hostile,boolean ally,boolean dummy,boolean invulnerable,
            boolean wet,boolean biological,boolean poisonImmune){
        public boolean combatEligible(){return valid&&hostile&&!ally&&!dummy&&!invulnerable;}
    }
    public sealed interface Effect permits Burn,Poison,Slow,Push,DamageArc,Heal,Shield,Reduction,KnockbackReduction,Rescue,CooldownRefund{}
    public record Burn(UUID target,double dps,int ticks)implements Effect{}
    public record Poison(UUID target,double dps,int ticks)implements Effect{}
    public record Slow(UUID target,double fraction,int ticks)implements Effect{}
    public record Push(UUID target,double meters)implements Effect{}
    public record DamageArc(double damage,double radius,int maxTargets)implements Effect{}
    public record Heal(double hp)implements Effect{}
    public record Shield(double hp,int ticks)implements Effect{}
    public record Reduction(double fraction,int ticks)implements Effect{}
    public record KnockbackReduction(double fraction,int ticks)implements Effect{}
    public record Rescue(double retainedHealth,int graceTicks)implements Effect{}
    public record CooldownRefund(int ticks)implements Effect{}
    public record Outcome(PassiveState state,List<Effect> effects){public Outcome{effects=List.copyOf(effects);}}
    public record Modifiers(double fallDamageMultiplier,double airControlMultiplier,double physicalResistance,
            double moveSpeedBonus,double armorPenetration,double knockbackResistance,double detectionRangeMultiplier,
            double soundControlMultiplier,double echoRadius){}
    private PassiveRules(){}
    public static Modifiers modifiers(MagicSchool school,PassiveState state){
        return new Modifiers(school==MagicSchool.WIND?.85:1,school==MagicSchool.WIND?1.15:1,
            school==MagicSchool.METAL&&!state.alternate()?.08:0,
            school==MagicSchool.METAL&&!state.alternate()?-.05:school==MagicSchool.GRAVITY?(state.alternate()?.08:-.05):0,
            school==MagicSchool.METAL&&state.alternate()?.05:0,
            school==MagicSchool.GRAVITY&&!state.alternate()?.30:0,
            school==MagicSchool.SHADOW&&!state.alternate()?.80:1,
            school==MagicSchool.SOUND&&state.alternate()?1.15:1,
            school==MagicSchool.SOUND&&!state.alternate()?12:0);
    }
    public static double spatialManaReduction(MagicSchool activeSchool,boolean spellTeleports){return activeSchool==MagicSchool.SPATIAL&&spellTeleports?.05:0;}
    public static double ambushMultiplier(MagicSchool activeSchool,PassiveState state,boolean undetectedFirstAttack){
        return activeSchool==MagicSchool.SHADOW&&state.alternate()&&undetectedFirstAttack?1.12:1;
    }
    public static Optional<PassiveState> toggle(MagicSchool school,PassiveState state,SchoolMastery mastery,long now,
            boolean alive,boolean castingOrChanneling,boolean hardControlled){
        if(now<0||!school.id().equals(mastery.school()))throw new IllegalArgumentException("Invalid stance context");
        if(school.passiveType()!=MagicSchool.PassiveType.STANCE||!alive||castingOrChanneling||hardControlled||now<state.stanceCooldownEnd())return Optional.empty();
        int cooldown=switch(school){case METAL,SOUND->120;case GRAVITY->140;case SHADOW->160;default->throw new IllegalStateException();};
        if(mastery.choices().get(750)==SchoolMastery.Branch.UTILITY)cooldown-=20;
        return Optional.of(new PassiveState(state.cooldownEnd(),Math.addExact(now,cooldown),!state.alternate(),state.charge(),state.outOfCombatSince(),state.lastDecay(),state.entropyCycle()));
    }
    public static Outcome onConfirmedHit(MagicSchool school,PassiveState state,SpellSpec spell,List<Target> targets,
            long now,double health,double maxHealth,boolean firstQualifiedHitForCast){
        if(spell.school()!=school||now<0||!Double.isFinite(health)||!Double.isFinite(maxHealth)||health<0||maxHealth<=0)throw new IllegalArgumentException("Invalid passive hit");
        var effects=new ArrayList<Effect>();var valid=targets.stream().filter(t->t.valid&&!t.ally&&!t.invulnerable).toList();
        if(school==MagicSchool.FIRE)for(var target:valid)effects.add(new Burn(target.id,1,40));
        if(school==MagicSchool.POISON)for(var target:valid)if(target.biological&&!target.poisonImmune)effects.add(new Poison(target.id,.5,60));
        boolean eligible=targets.stream().anyMatch(Target::combatEligible);
        if(!eligible||!firstQualifiedHitForCast)return new Outcome(state,effects);
        if(school==MagicSchool.WATER&&now>=state.cooldownEnd()){
            var wet=targets.stream().filter(Target::combatEligible).filter(Target::wet).limit(4).toList();
            if(!wet.isEmpty()){for(var target:wet){effects.add(new Push(target.id,1.5));effects.add(new Slow(target.id,.20,30));}state=state.cooldown(now+160);}
        }
        if(school==MagicSchool.BLOOD&&health<maxHealth*.30&&now>=state.cooldownEnd()){
            effects.add(new Heal(2));state=state.cooldown(now+400);
        }
        if(school==MagicSchool.LIGHTNING){
            int gain=spell.ultimate()?35:spell.id().equals("arcanaworld:lightning_flash_step")?15:20;
            state=state.charge(Math.min(100,state.charge()+gain));
            if(state.charge()==100&&now>=state.cooldownEnd()){
                effects.add(new DamageArc(4,4,3));state=state.charge(0).cooldown(now+280);
            }
        }
        if(school==MagicSchool.CHAOS){state=state.charge(Math.min(3,state.charge()+1));
            if(state.charge()==3&&now>=state.cooldownEnd()){
                switch(MagicBalance.CURRENT.entropyOrder().get(state.entropyCycle())){
                    case EXPLOSION->effects.add(new DamageArc(4,2.5,16));
                    case PUSH->effects.add(new Push(targets.stream().filter(Target::combatEligible).findFirst().orElseThrow().id,1.5));
                    case SHIELD->effects.add(new Shield(maxHealth*.04,50));
                }
                state=state.charge(0).cooldown(now+320).advanceEntropy();
            }}
        return new Outcome(state,effects);
    }
    public static Outcome onEnemyDamage(MagicSchool school,PassiveState state,long now,double before,double after,double maxHealth,
            long groundedForTicks,boolean defendingSkillActive,boolean melee,UUID attacker){
        var effects=new ArrayList<Effect>();if(now<state.cooldownEnd())return new Outcome(state,effects);
        if(school==MagicSchool.EARTH&&groundedForTicks>=30&&!defendingSkillActive){
            effects.add(new Reduction(.12,50));effects.add(new KnockbackReduction(.30,50));state=state.cooldown(now+280);
        }else if(school==MagicSchool.ICE&&melee&&attacker!=null){effects.add(new Slow(attacker,.10,30));state=state.cooldown(now+160);}
        else if(school==MagicSchool.PLANT&&after>0&&before>=maxHealth*.35&&after<maxHealth*.35){
            effects.add(new Shield(maxHealth*.05,80));state=state.cooldown(now+900);
        }
        return new Outcome(state,effects);
    }
    public static Outcome fatalLight(MagicSchool school,PassiveState state,long now,double maxHealth,boolean combatDamage,boolean bypassRescue){
        if(school!=MagicSchool.LIGHT||now<state.cooldownEnd()||!combatDamage||bypassRescue)return new Outcome(state,List.of());
        return new Outcome(state.cooldown(now+18000),List.of(new Rescue(maxHealth*.10,200)));
    }
    /** Called for a valid in-combat Chrono cast, never an unconfirmed client intent/dummy cast. */
    public static Outcome chronoCast(PassiveState state,SpellSpec spell,boolean combatEligible,int effectiveCooldown){
        if(spell.school()!=MagicSchool.CHRONO)throw new IllegalArgumentException("Wrong school");
        if(!combatEligible)return new Outcome(state,List.of());
        if(state.charge()==3&&!spell.ultimate()){
            int floor=(int)Math.ceil(spell.cooldownTicks()*.65);
            int refund=Math.max(0,Math.min(Math.min(40,spell.cooldownTicks()/10),effectiveCooldown-floor));
            return new Outcome(state.charge(0),List.of(new CooldownRefund(refund)));
        }
        return new Outcome(state.charge(Math.min(3,state.charge()+1)),List.of());
    }
    /** Lightning5/s is File03; Chrono/Entropy1/s are delegated STARTING_VALUE. */
    public static PassiveState decay(MagicSchool school,PassiveState state,long now,boolean activeAndInCombat,long inactivityStartedAt){
        if(now<0||inactivityStartedAt<0||inactivityStartedAt>now)throw new IllegalArgumentException("Invalid decay clock");
        if(school.passiveType()!=MagicSchool.PassiveType.ACCUMULATION)return state;
        if(activeAndInCombat)return new PassiveState(state.cooldownEnd(),state.stanceCooldownEnd(),state.alternate(),state.charge(),-1,now,state.entropyCycle());
        long since=state.outOfCombatSince()<0?inactivityStartedAt:state.outOfCombatSince();
        long from=Math.max(since+MagicBalance.CURRENT.accumulationDecayDelayTicks(),state.lastDecay());long steps=Math.max(0,(now-from)/20);
        int rate=school==MagicSchool.LIGHTNING?5:school==MagicSchool.CHRONO?MagicBalance.CURRENT.chronoDecayPerSecond():MagicBalance.CURRENT.entropyDecayPerSecond();
        return new PassiveState(state.cooldownEnd(),state.stanceCooldownEnd(),state.alternate(),(int)Math.max(0,state.charge()-rate*steps),since,steps>0?from+steps*20:state.lastDecay(),state.entropyCycle());
    }
}
