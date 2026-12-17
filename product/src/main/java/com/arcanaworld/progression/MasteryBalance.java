package com.arcanaworld.progression;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** OAD-MASTERY-01 STARTING_VALUE tuning, independently editable from per-skill base statistics. */
public record MasteryBalance(double baselineManaShare, double specializationManaShare,
                            long hostileHitMilli, long reactionMilli, long dummyMilli) {
    public static final MasteryBalance CURRENT = load();
    public MasteryBalance {
        if (!Double.isFinite(baselineManaShare) || !Double.isFinite(specializationManaShare)
                || baselineManaShare < 0 || specializationManaShare < 0
                || baselineManaShare + specializationManaShare > .20
                || hostileHitMilli <= 0 || reactionMilli <= 0 || dummyMilli <= 0)
            throw new IllegalArgumentException("Invalid Mastery balance/global cap");
    }
    private static MasteryBalance load() {
        try (var stream = MasteryBalance.class.getResourceAsStream("/data/arcanaworld/progression/mastery_balance.json")) {
            if (stream == null) throw new IllegalStateException("Missing Mastery balance resource");
            return new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), MasteryBalance.class);
        } catch (java.io.IOException error) { throw new IllegalStateException(error); }
    }
}
