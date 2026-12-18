package com.arcanaworld.combat;

import java.util.*;

/** Explicit server-authored pulse quotas: one hit/target/pulse, not one hit for every visual shard. */
public final class CastHitLedger {
    private final UUID cast;
    private final int[] quotas;
    private final List<Set<UUID>> hits;
    public CastHitLedger(UUID cast,int... quotas){
        this.cast=Objects.requireNonNull(cast);this.quotas=quotas.clone();
        if(quotas.length<1||quotas.length>100)throw new IllegalArgumentException("Invalid pulse schedule");
        var sets=new ArrayList<Set<UUID>>();for(int quota:quotas){if(quota<1||quota>16)throw new IllegalArgumentException("Pulse cap must be1..16");sets.add(new HashSet<>());}hits=List.copyOf(sets);
    }
    public UUID cast(){return cast;}
    public boolean claim(int pulse,UUID target){
        Objects.requireNonNull(target);if(pulse<0||pulse>=quotas.length)throw new IllegalArgumentException("Unscheduled spell pulse");
        var seen=hits.get(pulse);if(seen.size()>=quotas[pulse])return false;return seen.add(target);
    }
    public int hitCount(int pulse){return hits.get(pulse).size();}
}
