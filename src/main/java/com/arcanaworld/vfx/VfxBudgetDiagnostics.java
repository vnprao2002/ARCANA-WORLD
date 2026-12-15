package com.arcanaworld.vfx;

/** Immutable diagnostics snapshot for one authoritative visual instance. */
public record VfxBudgetDiagnostics(
        long instanceId,
        VfxSkillClass skillClass,
        int hardCap,
        int effectiveBudget,
        int requestedParticles,
        int grantedParticles,
        int emittedParticles,
        int rejectedParticles,
        int outstandingReservations,
        int releasedParticles,
        float cosmeticScale,
        boolean throttled
) {
    public int remainingBudget() {
        return Math.max(0, effectiveBudget - emittedParticles);
    }

    public int remainingAllocation() {
        return Math.max(0, effectiveBudget - emittedParticles - outstandingReservations);
    }
}
