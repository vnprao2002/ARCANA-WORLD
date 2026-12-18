package com.arcanaworld.progression;

import com.arcanaworld.persistence.MasteryStore;
import java.io.IOException;
import java.util.UUID;

/** Server service publishes the candidate only after durable save; no client-facing mutator. */
public final class PersistentMastery {
    private final MasteryStore store;
    private MasteryAwards.Snapshot state;
    public PersistentMastery(MasteryStore store, SchoolMastery initial) throws IOException {
        this.store = store; state = store.load(initial);
    }
    public synchronized MasteryAwards.Snapshot snapshot() { return state; }
    public synchronized long confirm(UUID cast, String school, MasteryAwards.Source source,
                                     boolean eligible, long overworldTick, boolean tea) throws IOException {
        var candidate = new MasteryAwards(state);
        long award = candidate.confirm(cast, school, source, eligible, overworldTick, tea);
        if (!candidate.snapshot().equals(state)) {
            store.save(candidate.snapshot());
            state = candidate.snapshot();
        }
        return award;
    }
}
