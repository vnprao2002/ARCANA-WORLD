package com.arcanaworld.magic;
import com.arcanaworld.mana.ManaCost;
/** Server-owned explicit Fire fixture. No constructor grants a school to a player. */
public final class CastState {
    public enum Result { STARTED, INSUFFICIENT_MANA, COOLDOWN, ALREADY_CASTING }
    private int mana;
    private long readyAt;
    private long impactAt = -1;
    public CastState(int mana) {
        if (mana < 0) throw new IllegalArgumentException("Negative mana");
        this.mana = mana;
    }
    public CastState(int mana, long readyAt) {
        this(mana);
        if (readyAt < 0) throw new IllegalArgumentException("Negative cooldown");
        this.readyAt = readyAt;
    }
    public long impactAt() { return impactAt; }
    public Result begin(EffectiveSkill effective, long now) {
        SkillDefinition skill = effective.definition();
        long horizon = Math.max(skill.cooldownTicks(), skill.castTicks());
        if (now < 0 || now > Long.MAX_VALUE - horizon) throw new IllegalArgumentException("Invalid clock");
        if (impactAt >= 0) return Result.ALREADY_CASTING;
        if (now < readyAt) return Result.COOLDOWN;
        int cost = effective.manaCost();
        if (mana < cost) return Result.INSUFFICIENT_MANA;
        mana -= cost;
        readyAt = now + skill.cooldownTicks();
        impactAt = now + skill.castTicks();
        return Result.STARTED;
    }
    /** Caller processes once each server tick; stale/canceled state cannot emit an impact. */
    public boolean takeImpact(long tick) {
        if (tick < 0) throw new IllegalArgumentException("Invalid clock");
        if (impactAt < 0 || tick < impactAt) return false;
        impactAt = -1; return true;
    }
    public void cancel() { impactAt = -1; }
    /** File03 §7.1 Instant: hard CC before impact gives a 1.5s cooldown, no extra hit. */
    public void interrupt(long now) {
        if (now < 0 || now > Long.MAX_VALUE - 30) throw new IllegalArgumentException("Invalid clock");
        if (impactAt > now) { impactAt = -1; readyAt = now + 30; }
    }
    public int mana() { return mana; }
    public long readyAt() { return readyAt; }
}
