package com.arcanaworld.combat;

import java.util.*;

/** Server-clock status reduction. Snapshot includes shared reaction ICD and next DoT pulse. */
public final class StatusLedger {
    public record Effect(long appliedAt,long expiresAt,long nextPulse,long pulseFrom,double potency,UUID owner,String skill,UUID cast){
        public Effect{if(appliedAt<0||expiresAt<appliedAt||nextPulse<appliedAt||pulseFrom<appliedAt||!Double.isFinite(potency)||potency<0||skill==null)throw new IllegalArgumentException("Invalid effect");}
    }
    public record Snapshot(Map<StatusKey,Effect> effects,long reactionReadyAt,BossControl bossControl){
        public Snapshot{effects=Map.copyOf(effects);if(reactionReadyAt<0||bossControl==null)throw new IllegalArgumentException("Invalid status ledger");}
    }
    public record Pulse(StatusKey status,double amount,UUID owner,String skill,UUID cast){}
    private Snapshot state;
    public StatusLedger(){this(new Snapshot(Map.of(),0,BossControl.fresh()));}
    public StatusLedger(Snapshot saved){state=Objects.requireNonNull(saved);}
    public Snapshot snapshot(){return state;}
    public void restore(Snapshot snapshot){state=Objects.requireNonNull(snapshot);}
    public Effect get(StatusKey key,long now){var effect=state.effects.get(key);return effect!=null&&effect.expiresAt>now?effect:null;}
    public boolean has(StatusKey key,long now){return get(key,now)!=null;}
    public void remove(StatusKey key){var next=new EnumMap<StatusKey,Effect>(StatusKey.class);next.putAll(state.effects);next.remove(key);replace(next);}
    public void shorten(StatusKey key,int ticks,long now){
        if(ticks<0)throw new IllegalArgumentException("Negative shortening");var effect=get(key,now);if(effect==null)return;
        long expires=Math.max(now,effect.expiresAt-ticks);var next=new EnumMap<StatusKey,Effect>(StatusKey.class);next.putAll(state.effects);
        next.put(key,new Effect(effect.appliedAt,expires,effect.nextPulse,effect.pulseFrom,effect.potency,effect.owner,effect.skill,effect.cast));replace(next);
    }
    public int apply(StatusKey key,long now,int duration,double potency,UUID owner,String skill,
            BossControl.Rank rank,boolean phaseTransition,boolean bloodImmune){
        return applySpell(key,now,duration,potency,owner,skill,null,rank,phaseTransition,bloodImmune);
    }
    public int applySpell(StatusKey key,long now,int duration,double potency,UUID owner,String skill,UUID cast,
            BossControl.Rank rank,boolean phaseTransition,boolean bloodImmune){
        if(now<0||duration<0||!Double.isFinite(potency)||potency<0)throw new IllegalArgumentException("Invalid status application");
        if(key==StatusKey.BLEEDING&&bloodImmune)return 0;
        if(key.diminishing()){
            var resolution=state.bossControl.apply(now,duration,rank,phaseTransition);duration=resolution.durationTicks();
            state=new Snapshot(state.effects,state.reactionReadyAt,resolution.state());
        }
        if(duration==0)return 0;
        // A light ember proc must not shorten or prolong a stronger existing burn.
        if(key==StatusKey.BURN){
            var existing=get(key,now);
            if(existing!=null&&existing.potency()>potency)return (int)Math.min(Integer.MAX_VALUE,existing.expiresAt()-now);
        }
        // Wet/fire cancellation is not itself a reaction and does not consume the reaction ICD.
        if(key==StatusKey.WET)remove(StatusKey.BURN);
        if(key==StatusKey.BURN){remove(StatusKey.WET);remove(StatusKey.CHILL);}
        if(key==StatusKey.ACID_CORROSION)potency=Math.min(.15,potency);
        var old=get(key,now);long pulse=old==null?Math.addExact(now,Math.min(20,duration)):old.nextPulse;
        UUID creditedOwner=old!=null&&old.potency>potency?old.owner:owner;
        String creditedSkill=old!=null&&old.potency>potency?old.skill:skill;
        var next=new EnumMap<StatusKey,Effect>(StatusKey.class);next.putAll(state.effects);
        next.put(key,new Effect(old==null?now:old.appliedAt,Math.addExact(now,duration),pulse,old==null?now:old.pulseFrom,old==null?potency:Math.max(old.potency,potency),creditedOwner,creditedSkill,old!=null&&old.potency>potency?old.cast:cast));replace(next);
        return duration;
    }
    public boolean claimReaction(long now){
        if(now<0)throw new IllegalArgumentException("Negative clock");if(now<state.reactionReadyAt)return false;
        state=new Snapshot(state.effects,Math.addExact(now,60),state.bossControl);return true;
    }
    /** Called on active ledgers only; no world-wide scans. Do not settle catch-up damage on login. */
    public List<Pulse> tick(long now,boolean fullHealth,boolean submergedOrWet,boolean inGravityZone){
        var next=new EnumMap<StatusKey,Effect>(StatusKey.class);var pulses=new ArrayList<Pulse>();
        for(var entry:state.effects.entrySet()){
            var key=entry.getKey();var effect=entry.getValue();
            if((key==StatusKey.BLEEDING&&fullHealth)||(key==StatusKey.BURN&&submergedOrWet)||(key==StatusKey.GROUNDED&&!inGravityZone))continue;
            if(now>effect.expiresAt)continue;
            if(key.periodic()&&now>=effect.nextPulse){
                int interval=(int)Math.min(20,now-effect.pulseFrom);
                if(interval>0)pulses.add(new Pulse(key,effect.potency*interval/20d,effect.owner,effect.skill,effect.cast));
                long nextPulse=Math.min(Math.addExact(now,20),effect.expiresAt);
                if(nextPulse<=now)continue;
                effect=new Effect(effect.appliedAt,effect.expiresAt,nextPulse,now,effect.potency,effect.owner,effect.skill,effect.cast);
            }
            if(effect.expiresAt>now)next.put(key,effect);
        }
        replace(next);return List.copyOf(pulses);
    }
    private void replace(Map<StatusKey,Effect> effects){state=new Snapshot(effects,state.reactionReadyAt,state.bossControl);}
}
