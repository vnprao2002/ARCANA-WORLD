package com.arcanaworld.progression;

import java.util.Map;
import java.util.HashMap;

/** Independent of Core Realm and Elemental Realm/EXP. EXP uses persistent integer milli-units. */
public record SchoolMastery(String school, int level, long experienceMilli, Map<Integer, Branch> choices) {
    public enum Branch { OFFENSIVE, MANA_EFFICIENCY, CONTROL, UTILITY }
    public SchoolMastery {
        if (school == null || !school.matches("arcanaworld:[a-z_]+") || level < 1 || level > 1000
                || experienceMilli < 0 || experienceMilli >= thresholdMilli(level))
            throw new IllegalArgumentException("Invalid school Mastery");
        choices = Map.copyOf(choices);
        for (var choice : choices.entrySet())
            if ((choice.getKey() != 250 && choice.getKey() != 500 && choice.getKey() != 750)
                    || choice.getKey() > level) throw new IllegalArgumentException("Mastery milestone not unlocked");
    }
    public static long thresholdMilli(int level) {
        if (level < 1 || level > 1000) throw new IllegalArgumentException("Invalid Mastery level");
        return (long) Math.floor(25 + .15 * Math.pow(level, 1.35)) * 1000;
    }
    /** Server calls only after reward eligibility/deduplication; never accepts client EXP. */
    public SchoolMastery addApprovedExperience(long milli) {
        if (milli < 0) throw new IllegalArgumentException("Negative Mastery award");
        if (level == 1000) return this;
        long total = Math.addExact(experienceMilli, milli);
        int next = level;
        while (next < 1000 && total >= thresholdMilli(next)) { total -= thresholdMilli(next); next++; }
        if (next == 1000) total = 0;
        return new SchoolMastery(school, next, total, choices);
    }
    public SchoolMastery choose(int milestone, Branch branch) {
        if (choices.containsKey(milestone)) throw new IllegalStateException("Use paid respec to replace a choice");
        var next = new HashMap<>(choices); next.put(milestone, branch);
        return new SchoolMastery(school, level, experienceMilli, next);
    }
    public long manaChoices() { return choices.values().stream().filter(branch -> branch == Branch.MANA_EFFICIENCY).count(); }
    public double damageBonus() { return .20 * level / 1000.0; }
    /** OAD-MASTERY-01 delegated STARTING_VALUE; total Mastery contribution remains <=20%. */
    public double manaReduction() {
        var tuning = MasteryBalance.CURRENT;
        return Math.min(.20, tuning.baselineManaShare() * level / 1000.0 + tuning.specializationManaShare() * manaChoices() / 3.0);
    }
}
