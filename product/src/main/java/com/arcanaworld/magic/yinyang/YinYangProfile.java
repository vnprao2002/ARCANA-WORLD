package com.arcanaworld.magic.yinyang;

import java.util.Objects;

/** Optional development-school state, persisted in the existing atomic player record. */
public record YinYangProfile(YinYangRules.State state,long revision){
    public YinYangProfile {
        Objects.requireNonNull(state);
        if(revision<1)throw new IllegalArgumentException("Invalid form revision");
    }
    public static YinYangProfile fresh(){return new YinYangProfile(YinYangRules.State.fresh(),1);}
    public boolean accepts(long observed){return revision==observed;}
    public YinYangProfile cast(YinYangRules.State next){
        if(next.form()!=state.form())throw new IllegalArgumentException("Cast cannot change form");
        return new YinYangProfile(next,revision);
    }
    public YinYangProfile shift(YinYangRules.State next){
        if(next.form()==state.form())throw new IllegalArgumentException("Expected another form");
        return new YinYangProfile(next,Math.incrementExact(revision));
    }
    public YinYangProfile death(){return new YinYangProfile(state.resetForm(),Math.incrementExact(revision));}
    public YinYangProfile restoreSlot(int slot,long expected,long previous){
        if(state.slotReadyAt(slot)!=expected)return this;
        return cast(state.starting(slot,previous));
    }
}
