package com.arcanaworld.progression;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Server-confirmed event reduction. No client intent, victim count or school EXP is an award. */
public final class MasteryAwards {
    public enum Source { HOSTILE_HIT, ELEMENTAL_REACTION, DUMMY }
    public record Snapshot(SchoolMastery mastery, Map<UUID, Integer> castReceipts,
                           long dummyDay, long dummyBudgetMilli, long dummyUsedMilli) {
        public Snapshot {
            castReceipts = Map.copyOf(castReceipts);
            if (mastery == null || dummyDay < -1 || dummyBudgetMilli < 0 || dummyUsedMilli < 0
                    || dummyUsedMilli > dummyBudgetMilli) throw new IllegalArgumentException("Invalid Mastery snapshot");
            for (int bits : castReceipts.values())
                if (bits < 1 || bits > 7 || ((bits & 4) != 0 && (bits & 3) != 0))
                    throw new IllegalArgumentException("Invalid cast receipt");
        }
    }
    private Snapshot state;
    public MasteryAwards(SchoolMastery mastery) { this(new Snapshot(mastery, Map.of(), -1, 0, 0)); }
    public MasteryAwards(Snapshot snapshot) { state = snapshot; }
    public Snapshot snapshot() { return state; }

    /** Caller must establish applied hit/hostility or valid reaction on the server first. */
    public long confirm(UUID serverCastId, String school, Source source, boolean eligible, long overworldTick, boolean tea) {
        if (serverCastId == null || source == null || overworldTick < 0) throw new IllegalArgumentException("Invalid event");
        if (!state.mastery.school().equals(school)) throw new IllegalArgumentException("Wrong-school award");
        if (!eligible || state.mastery.level() == 1000) return 0;
        int bit = switch (source) { case HOSTILE_HIT -> 1; case ELEMENTAL_REACTION -> 2; case DUMMY -> 4; };
        int prior = state.castReceipts.getOrDefault(serverCastId, 0);
        if ((prior & bit) != 0 || (source == Source.DUMMY ? prior != 0 : (prior & 4) != 0)) return 0;
        var tuning = MasteryBalance.CURRENT;
        long award = switch (source) {
            case HOSTILE_HIT -> tuning.hostileHitMilli();
            case ELEMENTAL_REACTION -> tuning.reactionMilli();
            case DUMMY -> tuning.dummyMilli();
        };
        if (tea) award = award * 125 / 100; // File05 item058: one +25% modifier, never stacked cups.
        long day = state.dummyDay, budget = state.dummyBudgetMilli, used = state.dummyUsedMilli;
        if (source == Source.DUMMY) {
            long currentDay = overworldTick / 24000;
            if (currentDay > day) {
                day = currentDay;
                budget = SchoolMastery.thresholdMilli(state.mastery.level()) / 1000 / 20 * 1000;
                used = 0;
            }
            award = Math.min(award, budget - used);
            used += award;
        }
        var receipts = new HashMap<>(state.castReceipts);
        receipts.put(serverCastId, prior | bit);
        state = new Snapshot(state.mastery.addApprovedExperience(award), receipts, day, budget, used);
        return award;
    }
}
