package com.arcanaworld.magic;

import java.util.*;

/** Archetype lifecycle shared by per-ID executors. Released effects are independently owned. */
public final class CastLifecycle {
    public enum Mode { INSTANT, SEQUENTIAL, GROUND, SKYFALL, TRANSFORMING, ZONE }
    public enum Cause { HARD_CC, SOUND_INTERRUPT, DEATH, DIMENSION, DISCONNECT, SCHOOL_SWITCH, STORAGE_UNAVAILABLE }
    public enum Phase { STARTUP, EMITTING, COMPLETE, CANCELLED }
    public record Interrupt(boolean cancelled,double manaRefund,long cooldownEnd,boolean cancelUnfired,boolean discardOwnedEffects){}
    private final UUID id;
    private final SpellSpec spell;
    private final Mode mode;
    private final int paidMana;
    private final long startedAt,releaseAt;
    private long readyAt;
    private Phase phase=Phase.STARTUP;
    private int emitted;
    public CastLifecycle(UUID id,SpellSpec spell,Mode mode,int paidMana,long now,int effectiveCooldown){
        this.id=Objects.requireNonNull(id);this.spell=Objects.requireNonNull(spell);this.mode=Objects.requireNonNull(mode);
        if(paidMana<0||now<0||effectiveCooldown<1)throw new IllegalArgumentException("Invalid cast");
        this.paidMana=paidMana;startedAt=now;releaseAt=Math.addExact(now,spell.castTicks());readyAt=Math.addExact(now,effectiveCooldown);
    }
    public UUID id(){return id;}
    public Phase phase(){return phase;}
    public Mode mode(){return mode;}
    public long readyAt(){return readyAt;}
    public long releaseAt(){return releaseAt;}
    public void finishEmission(){if(phase==Phase.EMITTING)phase=Phase.COMPLETE;}
    public boolean release(long now){if(phase!=Phase.STARTUP||now<releaseAt)return false;phase=Phase.EMITTING;return true;}
    public boolean nextEmission(long now,int total){
        if(total<1||total>12)throw new IllegalArgumentException("Invalid emission count");
        if(phase!=Phase.EMITTING||emitted>=total||now<releaseAt+2L*emitted)return false;
        emitted++;if(emitted==total)phase=Phase.COMPLETE;return true;
    }
    public Interrupt interrupt(Cause cause,long now){
        if(now<startedAt)throw new IllegalArgumentException("Clock moved backwards");
        boolean lifecycle=cause==Cause.DEATH||cause==Cause.DIMENSION||cause==Cause.DISCONNECT;
        boolean cleanup=cause==Cause.DIMENSION||cause==Cause.DISCONNECT||(cause==Cause.DEATH&&mode==Mode.ZONE);
        if(phase==Phase.CANCELLED||phase==Phase.COMPLETE)return new Interrupt(false,0,readyAt,false,cleanup);
        // The admission save may already be durable. There is no refund or cooldown rewrite
        // against uncertain storage, and no reason to undo already-released independent effects.
        if(cause==Cause.STORAGE_UNAVAILABLE){
            phase=Phase.CANCELLED;
            return new Interrupt(true,0,readyAt,true,false);
        }
        boolean startup=phase==Phase.STARTUP;
        if(!lifecycle&&!startup&&mode!=Mode.SEQUENTIAL)return new Interrupt(false,0,readyAt,false,false);
        double refund=0;
        if(mode==Mode.SKYFALL&&startup&&(cause==Cause.HARD_CC||cause==Cause.DEATH)&&2*(now-startedAt)<spell.castTicks()){
            refund=paidMana*.50;readyAt=startedAt+(long)Math.ceil((readyAt-startedAt)*.30);
        }else if(mode==Mode.INSTANT&&startup&&(cause==Cause.HARD_CC||cause==Cause.SOUND_INTERRUPT))readyAt=Math.addExact(now,30);
        phase=Phase.CANCELLED;return new Interrupt(true,refund,readyAt,true,cleanup);
    }
}
