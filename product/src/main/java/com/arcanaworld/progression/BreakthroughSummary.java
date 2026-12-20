package com.arcanaworld.progression;

/** Server snapshot text policy. The command, not this readout, authorizes advancement. */
public record BreakthroughSummary(int current,int next,State state) {
    public enum State { DATA_UNAVAILABLE, MAX_RANK, TEST_OFF, LATER_RANK, NEED_AWAKENING, NEED_XP, NEED_CATALYST, WAIT_CONDITIONS, READY }

    public static BreakthroughSummary describe(int rank,int cap,boolean playtest,boolean stepEnabled,
            boolean awakened,long xp,long goal,boolean catalyst,boolean official,boolean available){
        if(rank<1||rank>cap)return new BreakthroughSummary(0,0,State.DATA_UNAVAILABLE);
        if(rank==cap)return new BreakthroughSummary(rank,0,State.MAX_RANK);
        var state=!playtest?State.TEST_OFF:!stepEnabled?State.LATER_RANK:!awakened?State.NEED_AWAKENING
            :goal<=0||xp<0?State.DATA_UNAVAILABLE:xp<goal?State.NEED_XP
            :!catalyst&&!official?State.NEED_CATALYST:available?State.READY:State.WAIT_CONDITIONS;
        return new BreakthroughSummary(rank,rank+1,state);
    }
}
