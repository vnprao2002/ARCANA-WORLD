package com.arcanaworld.combat;

import java.util.UUID;

/** Delayed damage snapshot with once-only settlement, including early detonation on target death. */
public final class DamageEcho {
    public enum Ceiling { TOTAL, STORED_BONUS }
    public record Snapshot(UUID cast,UUID target,long expiresAt,double base,double fraction,double cap,Ceiling ceiling,double received,boolean settled){
        public Snapshot{
            if(cast==null||target==null||expiresAt<0||!Double.isFinite(base)||base<0||!Double.isFinite(fraction)||fraction<0||fraction>1
                    ||!Double.isFinite(cap)||cap<0||ceiling==null||!Double.isFinite(received)||received<0)throw new IllegalArgumentException("Invalid damage echo");
        }
    }
    private Snapshot state;
    public DamageEcho(Snapshot state){this.state=java.util.Objects.requireNonNull(state);}
    public Snapshot snapshot(){return state;}
    public void damageReceived(double appliedHealthDamage,boolean echoDamage){
        if(!Double.isFinite(appliedHealthDamage)||appliedHealthDamage<0)throw new IllegalArgumentException("Invalid applied damage");
        if(!echoDamage&&!state.settled){double relevantLimit=state.fraction==0?0:state.cap/state.fraction;
            state=new Snapshot(state.cast,state.target,state.expiresAt,state.base,state.fraction,state.cap,state.ceiling,
                Math.min(relevantLimit,state.received+Math.min(appliedHealthDamage,relevantLimit)),false);}
    }
    public java.util.OptionalDouble detonate(long now,boolean targetDead){
        if(now<0)throw new IllegalArgumentException("Invalid clock");
        if(state.settled||(!targetDead&&now<state.expiresAt))return java.util.OptionalDouble.empty();
        double bonus=state.received*state.fraction;
        double amount=state.ceiling==Ceiling.TOTAL?Math.min(state.cap,state.base+bonus):state.base+Math.min(state.cap,bonus);
        state=new Snapshot(state.cast,state.target,state.expiresAt,state.base,state.fraction,state.cap,state.ceiling,state.received,true);
        return java.util.OptionalDouble.of(amount);
    }
}
