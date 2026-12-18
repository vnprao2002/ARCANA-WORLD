package com.arcanaworld.progression;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Cultivation arithmetic from File 02 §3.4. Core, elemental and Mastery
 * progression are independent. This class neither decides how a citizen enters
 * C1 (roadmap Q2) nor grants source EXP, consumes items or starts trials (Q7).
 */
public final class CultivationRules {
    public static final int CORE_MAX_LEVEL = 6;
    public static final int ELEMENTAL_MAX_STAGE = 4;
    public static final long MILLI_PER_EXP = 1_000;

    private static final BigDecimal CORE_RATE = new BigDecimal("2.8");
    private static final BigDecimal ELEMENTAL_RATE = new BigDecimal("2.5");

    private CultivationRules() {}

    public enum Axis { CORE, ELEMENTAL }

    /** Scope of server-verified awards, not a policy for activity amounts or proof. */
    public enum Source {
        MEDITATION(Axis.CORE),
        FACTION_QUEST(Axis.CORE),
        RIFT_CLEAR(Axis.CORE),
        CORE_ABSORPTION(Axis.CORE),
        HOSTILE_KILL(Axis.CORE),
        MATCHED_ENVIRONMENT(Axis.ELEMENTAL),
        SAME_SCHOOL_CAST(Axis.ELEMENTAL),
        MATCHED_CRYSTAL(Axis.ELEMENTAL);

        private final Axis axis;
        Source(Axis axis) { this.axis = axis; }
        public Axis axis() { return axis; }
    }

    /** The amount that did not fit is observable but neither carried nor granted by this kernel. */
    public record Award(long progressMilli, long acceptedMilli, long excessMilli) {}

    /** Threshold for C1→C2 through C5→C6; at C6 there is no next ordinary level. */
    public static long coreThresholdMilli(int level) {
        checkStage(level, CORE_MAX_LEVEL, Axis.CORE);
        return floorToMilli(BigDecimal.valueOf(1_000).multiply(CORE_RATE.pow(level - 1)));
    }

    /** Threshold for B1→B2 through B3→B4 using explicit, already normalized factors. */
    public static long elementalThresholdMilli(int stage, BigDecimal burden, BigDecimal synergy) {
        checkStage(stage, ELEMENTAL_MAX_STAGE, Axis.ELEMENTAL);
        return floorToMilli(BigDecimal.valueOf(800).multiply(ELEMENTAL_RATE.pow(stage - 1))
            .multiply(factor(burden)).multiply(factor(synergy)));
    }

    public static long elementalThresholdMilli(int stage, double burden, double synergy) {
        if (!Double.isFinite(burden) || !Double.isFinite(synergy)) {
            throw new IllegalArgumentException("Cultivation factors must be finite");
        }
        return elementalThresholdMilli(stage, BigDecimal.valueOf(burden), BigDecimal.valueOf(synergy));
    }

    private static void checkStage(int stage, int terminal, Axis axis) {
        if (stage < 1 || stage >= terminal) {
            throw new IllegalArgumentException("No next threshold for " + axis + " stage " + stage);
        }
    }

    private static BigDecimal factor(BigDecimal factor) {
        // Bound input representation, not the game's as-yet undecided balance tables.
        if (factor == null || factor.signum() <= 0 || factor.precision() > 64
            || factor.scale() > 64 || factor.scale() < -64) {
            throw new IllegalArgumentException("Cultivation factors must be explicit, positive decimals");
        }
        return factor;
    }

    private static long floorToMilli(BigDecimal exp) {
        try {
            long wholeExp = exp.setScale(0, RoundingMode.FLOOR).longValueExact();
            if (wholeExp <= 0) {
                throw new IllegalArgumentException("Cultivation threshold rounds to zero");
            }
            return Math.multiplyExact(wholeExp, MILLI_PER_EXP);
        } catch (ArithmeticException overflow) {
            throw new IllegalArgumentException("Cultivation threshold exceeds persisted milli-EXP range", overflow);
        }
    }

    public static Award award(Source source, Axis destination, long storedMilli, long offeredMilli, long thresholdMilli) {
        if (Objects.requireNonNull(source).axis() != Objects.requireNonNull(destination)) {
            throw new IllegalArgumentException("Cultivation award cannot cross progression axes");
        }
        return award(storedMilli, offeredMilli, thresholdMilli);
    }

    /** Cap new EXP at the current threshold without an overflowing addition or a silent historical XP loss. */
    public static Award award(long storedMilli, long offeredMilli, long thresholdMilli) {
        checkAmounts(storedMilli, thresholdMilli);
        if (offeredMilli < 0) {
            throw new IllegalArgumentException("Negative cultivation award");
        }
        long headroom = storedMilli >= thresholdMilli ? 0 : thresholdMilli - storedMilli;
        long accepted = Math.min(offeredMilli, headroom);
        return new Award(storedMilli + accepted, accepted, offeredMilli - accepted);
    }

    /** Readiness is not advancement; the authority must atomically validate and apply the transaction. */
    public static boolean canAdvance(long storedMilli, long thresholdMilli,
            boolean catalystVerified, boolean otherRequirementsVerified) {
        checkAmounts(storedMilli, thresholdMilli);
        return storedMilli >= thresholdMilli && catalystVerified && otherRequirementsVerified;
    }

    private static void checkAmounts(long storedMilli, long thresholdMilli) {
        if (storedMilli < 0 || thresholdMilli <= 0) {
            throw new IllegalArgumentException("Invalid cultivation progress or threshold");
        }
    }

    /** Caller supplies finalized insurance coverage for this actual death, not a client preference. */
    public static long coreAfterDeath(long storedMilli, boolean insured) {
        return progressAfterDeath(storedMilli, insured, 10);
    }

    public static long elementalAfterDeath(long storedMilli, boolean insured) {
        return progressAfterDeath(storedMilli, insured, 20);
    }

    private static long progressAfterDeath(long storedMilli, boolean insured, int lossDenominator) {
        if (storedMilli < 0) {
            throw new IllegalArgumentException("Negative cultivation progress");
        }
        // Round the loss down to the saved milli-EXP unit, and never mutate a level or Mastery.
        return insured ? storedMilli : storedMilli - storedMilli / lossDenominator;
    }
}
