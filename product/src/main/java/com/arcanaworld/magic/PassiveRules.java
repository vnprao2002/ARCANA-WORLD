package com.arcanaworld.magic;

import com.arcanaworld.progression.SchoolMastery;
import java.util.*;

/** Pure reducers for the innate contracts. Hit/target facts are validated by the server adapter, not the client. */
public final class PassiveRules {
    private static final int LIGHTNING_STEP=25;
    private static final int LIGHTNING_DELAY=120;
    private static final int CHAOS_DELAY=100;
    private static final int CHRONO_WINDOW=160;

    public record Target(UUID id,boolean valid,boolean hostile,boolean ally,boolean dummy,boolean invulnerable,
            boolean wet,boolean biological,boolean poisonImmune){
        public boolean combatEligible(){return valid&&hostile&&!ally&&!dummy&&!invulnerable;}
    }
    public sealed interface Effect permits Burn,Poison,Slow,Push,DamageArc,Heal,Shield,Reduction,KnockbackReduction,Rescue,CooldownRefund{}
    public record Burn(UUID target,double dps,int ticks)implements Effect{}
    public record Poison(UUID target,double dps,int ticks)implements Effect{}
    public record Slow(UUID target,double fraction,int ticks)implements Effect{}
    public record Push(UUID target,double meters)implements Effect{}
    /** Recenter on primary, but never strike primary. Visibility, nearest order and valid secondary targets are checked by the adapter. */
    public record DamageArc(UUID primary,double damage,double radius,int maxTargets)implements Effect{}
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
    public record Horizontal(double x,double z){}
    public record PoisonMemory(UUID firstCast,long expiresAt,long cooldownEnd){
        public PoisonMemory{
            if(expiresAt<0||cooldownEnd<0||(firstCast==null)!=(expiresAt==0))
                throw new IllegalArgumentException("Invalid poison mark");
        }
        public static PoisonMemory fresh(){return new PoisonMemory(null,0,0);}
        public boolean live(long now){return now<expiresAt||now<cooldownEnd;}
    }
    public record PoisonOutcome(PoisonMemory state,boolean dot,boolean marked){}
    private PassiveRules(){}

    public static Modifiers modifiers(MagicSchool school,PassiveState state){
        return new Modifiers(1,school==MagicSchool.WIND?1.15:1,
            school==MagicSchool.METAL&&!state.alternate()?.08:0,
            movementBonus(school,state,true),
            school==MagicSchool.METAL&&state.alternate()?.06:0,
            school==MagicSchool.GRAVITY&&!state.alternate()?.30:0,
            school==MagicSchool.SHADOW&&!state.alternate()?.80:1,1,0);
    }
    public static double movementBonus(MagicSchool school,PassiveState state,boolean onGround){
        if(!onGround)return 0;
        if(school==MagicSchool.METAL&&!state.alternate())return -.05;
        return school==MagicSchool.GRAVITY?(state.alternate()?.08:-.05):0;
    }
    public static boolean blocksBurn(MagicSchool school){return school==MagicSchool.WATER;}
    public static double spatialManaReduction(MagicSchool activeSchool,boolean spellTeleports){return activeSchool==MagicSchool.SPATIAL&&spellTeleports?.05:0;}

    /** Steer the result of vanilla horizontal air input, without multiplying speed, fall velocity or pre-existing motion. */
    public static Horizontal steerAir(double beforeX,double beforeZ,double vanillaX,double vanillaZ){
        var unchanged=new Horizontal(vanillaX,vanillaZ);
        double before=Math.hypot(beforeX,beforeZ), speed=Math.hypot(vanillaX,vanillaZ);
        if(!Double.isFinite(before)||!Double.isFinite(speed)||before<1.0e-6||speed<1.0e-6)return unchanged;
        double turn=Math.atan2(beforeX*vanillaZ-beforeZ*vanillaX,beforeX*vanillaX+beforeZ*vanillaZ);
        // No extra steering for a straight acceleration or an exact on-axis reversal.
        if(Math.abs(turn)<1.0e-7||Math.abs(turn)>=Math.PI-1.0e-7)return unchanged;
        // Rotate the vanilla result by at most the 15% increment, preserving its speed.
        double extra=turn*.15;
        double cos=Math.cos(extra), sin=Math.sin(extra);
        return new Horizontal(vanillaX*cos-vanillaZ*sin,vanillaX*sin+vanillaZ*cos);
    }

    public static double ambushBonus(PassiveState state,long now,boolean eligible,double baseDamage){
        if(now<0||!Double.isFinite(baseDamage)||baseDamage<0)throw new IllegalArgumentException("Invalid ambush hit");
        return eligible&&state.alternate()&&now>=state.cooldownEnd()?Math.min(3,baseDamage*.10):0;
    }
    /** Caller applies only to the cast's first eligible real single-target HP loss. */
    public static PassiveState confirmAmbush(PassiveState state,long now){
        return state.alternate()&&now>=state.cooldownEnd()?state.cooldown(now+240):state;
    }

    public static Optional<PassiveState> toggle(MagicSchool school,PassiveState state,SchoolMastery mastery,long now,
            boolean alive,boolean castingOrChanneling,boolean hardControlled){
        if(now<0||!school.id().equals(mastery.school()))throw new IllegalArgumentException("Invalid stance context");
        if(school==MagicSchool.SOUND||school.passiveType()!=MagicSchool.PassiveType.STANCE||!alive||castingOrChanneling
                ||hardControlled||now<state.stanceCooldownEnd())return Optional.empty();
        int cooldown=switch(school){case METAL->120;case GRAVITY->140;case SHADOW->160;default->throw new IllegalStateException();};
        if(mastery.choices().get(750)==SchoolMastery.Branch.UTILITY)cooldown-=20;
        return Optional.of(new PassiveState(state.cooldownEnd(),Math.addExact(now,cooldown),!state.alternate(),state.charge(),state.outOfCombatSince(),state.lastDecay(),state.entropyCycle()));
    }

    /** Caster/target scoped. Runtime calls once per qualified direct cast and retains only live entries. */
    public static PoisonOutcome poisonHit(PoisonMemory state,UUID cast,long now){
        Objects.requireNonNull(state);Objects.requireNonNull(cast);
        if(now<0)throw new IllegalArgumentException("Invalid poison clock");
        if(now<state.cooldownEnd())return new PoisonOutcome(state,false,false);
        if(now<state.expiresAt()){
            if(cast.equals(state.firstCast()))return new PoisonOutcome(state,false,false);
            return new PoisonOutcome(new PoisonMemory(null,0,now+100),true,false);
        }
        return new PoisonOutcome(new PoisonMemory(cast,now+80,0),false,true);
    }

    /** First target in the server-ordered direct damage facts is the primary eligible recipient. */
    public static Outcome onConfirmedHit(MagicSchool school,PassiveState state,SpellSpec spell,List<Target> targets,
            long now,double health,double maxHealth,boolean firstQualifiedHitForCast){
        if(spell.school()!=school||now<0||!Double.isFinite(health)||!Double.isFinite(maxHealth)||health<0||maxHealth<=0)
            throw new IllegalArgumentException("Invalid passive hit");
        if(!firstQualifiedHitForCast)return new Outcome(state,List.of());
        var target=targets.stream().filter(Target::combatEligible).findFirst().orElse(null);
        if(target==null)return new Outcome(state,List.of());
        if(school==MagicSchool.FIRE)return new Outcome(state,List.of(new Burn(target.id(),1,40)));
        if(now<state.cooldownEnd())return new Outcome(state,List.of());
        if(school==MagicSchool.BLOOD&&health>0&&health<=maxHealth*.30){
            double hp=Math.min(2,maxHealth*.35-health);
            if(hp>0)return new Outcome(state,List.of(new Heal(hp)));
        }
        if(school==MagicSchool.LIGHTNING){
            state=decay(school,state,now,false,now);
            // Preserve the full nấc (not fractional points from legacy 15/20/35-value casts).
            int charge=(Math.min(75,state.charge())/LIGHTNING_STEP+1)*LIGHTNING_STEP;
            state=recordAccumulationHit(state,now,charge==100?0:charge);
            if(charge==100)return new Outcome(state.cooldown(now+240),List.of(new DamageArc(target.id(),3,4,2)));
        }
        if(school==MagicSchool.CHAOS){
            state=decay(school,state,now,false,now);
            int charge=Math.min(2,state.charge())+1;
            state=recordAccumulationHit(state,now,charge==3?0:charge);
            if(charge==3){
                Effect effect=switch(state.entropyCycle()){
                    case 0->new DamageArc(target.id(),3,2.5,2);
                    case 1->new Push(target.id(),1.25);
                    default->new Shield(maxHealth*.05,50);
                };
                return new Outcome(state.cooldown(now+320).advanceEntropy(),List.of(effect));
            }
        }
        return new Outcome(state,List.of());
    }

    private static PassiveState recordAccumulationHit(PassiveState state,long now,int charge){
        return new PassiveState(state.cooldownEnd(),state.stanceCooldownEnd(),state.alternate(),charge,now,now,state.entropyCycle());
    }
    /** Do not charge the ICD for rejected/immune healing or a no-op health update. */
    public static PassiveState confirmBloodHeal(PassiveState state,long now,double beforeHp,double afterHp){
        if(now<0||!Double.isFinite(beforeHp)||!Double.isFinite(afterHp))throw new IllegalArgumentException("Invalid heal result");
        return afterHp>beforeHp&&now>=state.cooldownEnd()?state.cooldown(now+400):state;
    }
    public static Outcome earthBrace(PassiveState state,long now,long groundedForTicks,boolean eligible){
        if(now<0||groundedForTicks<0)throw new IllegalArgumentException("Invalid brace context");
        if(!eligible||now<state.cooldownEnd()||groundedForTicks<30)return new Outcome(state,List.of());
        // Zero ticks means scoped to the triggering hit, never a temporary attribute buff.
        return new Outcome(state.cooldown(now+240),List.of(new Reduction(.15,0),new KnockbackReduction(.30,0)));
    }

    public static Outcome onEnemyDamage(MagicSchool school,PassiveState state,long now,double before,double after,double maxHealth,
            long groundedForTicks,boolean defendingSkillActive,boolean melee,UUID attacker){
        if(school==MagicSchool.EARTH)return earthBrace(state,now,groundedForTicks,before>after&&!defendingSkillActive);
        if(now<state.cooldownEnd()||after>=before)return new Outcome(state,List.of());
        if(school==MagicSchool.ICE&&melee&&attacker!=null)return new Outcome(state.cooldown(now+180),List.of(new Slow(attacker,.15,30)));
        if(school==MagicSchool.PLANT&&after>0&&before>maxHealth*.35&&after<=maxHealth*.35)
            return new Outcome(state.cooldown(now+800),List.of(new Shield(maxHealth*.06,80)));
        return new Outcome(state,List.of());
    }
    public static Outcome fatalLight(MagicSchool school,PassiveState state,long now,double maxHealth,boolean combatDamage,boolean bypassRescue){
        if(school!=MagicSchool.LIGHT||now<state.cooldownEnd()||!combatDamage||bypassRescue)return new Outcome(state,List.of());
        return new Outcome(state.cooldown(now+18000),List.of(new Rescue(Math.max(1,maxHealth*.10),200)));
    }

    /** Chrono uses the unused stance deadline and decay cursor as its window deadline and first slot.
     * It keeps the persisted format and exposes ordinary counts (zero/one/two) to the client. */
    public static Outcome chronoCast(PassiveState state,SpellSpec spell,boolean combatEligible,long now,int effectiveCooldown){
        if(spell.school()!=MagicSchool.CHRONO||now<0||effectiveCooldown<1)throw new IllegalArgumentException("Invalid Chrono context");
        state=expireChrono(state,now);
        if(!combatEligible||spell.ultimate()||now<state.cooldownEnd())return new Outcome(state,List.of());
        if(state.charge()==2){
            int floor=(int)Math.ceil(spell.cooldownTicks()*.65);
            int refund=Math.max(0,Math.min(Math.min(40,spell.cooldownTicks()/10),effectiveCooldown-floor));
            return new Outcome(chronoWindow(state,0,0,0).cooldown(now+300),List.of(new CooldownRefund(refund)));
        }
        if(state.charge()==1){
            if(state.lastDecay()==spell.slot())return new Outcome(state,List.of());
            return new Outcome(chronoWindow(state,2,now+CHRONO_WINDOW,0),List.of());
        }
        return new Outcome(chronoWindow(state,1,now+CHRONO_WINDOW,spell.slot()),List.of());
    }
    private static PassiveState chronoWindow(PassiveState s,int charge,long expiresAt,int firstSlot){
        return new PassiveState(s.cooldownEnd(),expiresAt,false,charge,-1,firstSlot,s.entropyCycle());
    }
    private static PassiveState expireChrono(PassiveState s,long now){
        if(s.charge()==0)return s;
        return s.charge()>2||now>=s.stanceCooldownEnd()||s.charge()==1&&(s.lastDecay()<1||s.lastDecay()>3)
            ?chronoWindow(s,0,0,0):s;
    }

    /** Decay tracks the last eligible hit, not unrelated combat. The legacy combat/idle arguments are retained for adapter compatibility. */
    public static PassiveState decay(MagicSchool school,PassiveState state,long now,boolean activeAndInCombat,long inactivityStartedAt){
        if(now<0||inactivityStartedAt<0||inactivityStartedAt>now)throw new IllegalArgumentException("Invalid decay clock");
        if(school==MagicSchool.CHRONO)return expireChrono(state,now);
        if(state.charge()==0||school!=MagicSchool.LIGHTNING&&school!=MagicSchool.CHAOS)return state;
        long since=state.outOfCombatSince()<0?Math.min(state.lastDecay(),now):state.outOfCombatSince();
        long delay=school==MagicSchool.LIGHTNING?LIGHTNING_DELAY:CHAOS_DELAY;
        long from=Math.max(since+delay,state.lastDecay()), steps=Math.max(0,(now-from)/20);
        if(steps==0)return state;
        int rate=school==MagicSchool.LIGHTNING?LIGHTNING_STEP:1;
        int charge=(int)Math.max(0,state.charge()-rate*Math.min(steps,100));
        return new PassiveState(state.cooldownEnd(),state.stanceCooldownEnd(),state.alternate(),charge,since,from+steps*20,state.entropyCycle());
    }
}
